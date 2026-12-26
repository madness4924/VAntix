package dev.vantix;

import dev.vantix.mixin.GameRendererInvoker;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

final class Hud {
    static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        TextRenderer font = mc.textRenderer;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (Targets.allowed()) world(ctx, mc, font, counter.getTickProgress(true), w, h);
        if (Module.WATERMARK.enabled) watermark(ctx, font);
        if (Module.ARRAY_LIST.enabled) arrayList(ctx, font, w);
        if (Module.INFO.enabled) info(ctx, mc, font, h);
        if (Module.RADAR.enabled && Targets.allowed()) radar(ctx, mc);
        if (Module.TARGET_HUD.enabled) targetHud(ctx, font, w, h);
        if (Module.CROSSHAIR.enabled) crosshair(ctx, w, h);
    }

    private static void world(DrawContext ctx, MinecraftClient mc, TextRenderer font, float tick, int w, int h) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d eye = camera.getPos();
        double fov = ((GameRendererInvoker) mc.gameRenderer).vantix$getFov(camera, tick, true);
        double limit = Module.ESP.settings.get(0).get();

        for (Entity e : mc.world.getEntities()) {
            boolean mob = Targets.isMob(e);
            boolean item = Module.ITEM_ESP.enabled && e instanceof ItemEntity;
            if (!mob && !item) continue;
            double distance = mc.player.distanceTo(e);
            if (distance > limit) continue;

            Vec3d pos = e.getLerpedPos(tick);
            Box box = e.getBoundingBox().offset(pos.subtract(e.getPos()));
            double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
            boolean visible = true;
            for (int i = 0; i < 8 && visible; i++) {
                double[] s = GameMath.project(
                        ((i & 1) == 0 ? box.minX : box.maxX) - eye.x,
                        ((i & 2) == 0 ? box.minY : box.maxY) - eye.y,
                        ((i & 4) == 0 ? box.minZ : box.maxZ) - eye.z,
                        camera.getYaw(), camera.getPitch(), fov, w, h);
                if (s == null) {
                    visible = false;
                    break;
                }
                minX = Math.min(minX, s[0]);
                maxX = Math.max(maxX, s[0]);
                minY = Math.min(minY, s[1]);
                maxY = Math.max(maxY, s[1]);
            }
            if (!visible || maxX < 0 || minX > w || maxY < 0 || minY > h) continue;

            int x1 = (int) minX, y1 = (int) minY, x2 = (int) maxX, y2 = (int) maxY;
            int color = item ? 0xFFFFD166 : Targets.color(e);
            if (item) {
                if (e instanceof ItemEntity drop) {
                    centered(ctx, font, drop.getStack().getName().getString() + " x" + drop.getStack().getCount(),
                            (x1 + x2) / 2, y1 - 10, color);
                }
                continue;
            }
            LivingEntity living = (LivingEntity) e;
            if (Module.ESP.enabled) {
                corners(ctx, x1, y1, x2, y2, color);
                float ratio = Math.max(0, Math.min(1, living.getHealth() / Math.max(1, living.getMaxHealth())));
                ctx.fill(x1 - 4, y1, x1 - 2, y2, 0xB0000000);
                ctx.fill(x1 - 4, y2 - (int) ((y2 - y1) * ratio), x1 - 2, y2, healthColor(ratio));
            }
            if (Module.NAMETAGS.enabled) {
                String text = String.format(Locale.ROOT, "%s %.0f HP %.0fm",
                        e.getName().getString(), living.getHealth(), distance);
                centered(ctx, font, text, (x1 + x2) / 2, y1 - 11, Theme.TEXT);
            }
            if (Module.TRACERS.enabled) line(ctx, w / 2.0, h, (x1 + x2) / 2.0, y2, color);
        }
    }

    private static void centered(DrawContext ctx, TextRenderer font, String text, int cx, int y, int color) {
        int half = font.getWidth(text) / 2;
        ctx.fill(cx - half - 2, y - 1, cx + half + 2, y + 9, 0x90000000);
        ctx.drawTextWithShadow(font, text, cx - half, y, color);
    }

    private static void corners(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int lx = Math.max(2, (x2 - x1) / 4), ly = Math.max(2, (y2 - y1) / 4);
        ctx.fill(x1, y1, x1 + lx, y1 + 1, color);
        ctx.fill(x1, y1, x1 + 1, y1 + ly, color);
        ctx.fill(x2 - lx, y1, x2, y1 + 1, color);
        ctx.fill(x2 - 1, y1, x2, y1 + ly, color);
        ctx.fill(x1, y2 - 1, x1 + lx, y2, color);
        ctx.fill(x1, y2 - ly, x1 + 1, y2, color);
        ctx.fill(x2 - lx, y2 - 1, x2, y2, color);
        ctx.fill(x2 - 1, y2 - ly, x2, y2, color);
    }

    private static void line(DrawContext ctx, double x1, double y1, double x2, double y2, int color) {
        int length = (int) Math.min(4000, Math.hypot(x2 - x1, y2 - y1));
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) x1, (float) y1);
        ctx.getMatrices().rotate((float) Math.atan2(y2 - y1, x2 - x1));
        ctx.fill(0, 0, length, 1, color);
        ctx.getMatrices().popMatrix();
    }

    private static void watermark(DrawContext ctx, TextRenderer font) {
        String name = "VAntix";
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(6, 6);
        ctx.getMatrices().scale(2, 2);
        ctx.fill(-2, -2, font.getWidth(name) + 3, 10, Theme.PANEL);
        int x = 0;
        for (int i = 0; i < name.length(); i++) {
            String c = name.substring(i, i + 1);
            ctx.drawTextWithShadow(font, c, x, 0, Theme.accent(i));
            x += font.getWidth(c);
        }
        ctx.fill(-2, 10, font.getWidth(name) + 3, 11, Theme.accent(0));
        ctx.getMatrices().popMatrix();
    }

    private static void arrayList(DrawContext ctx, TextRenderer font, int w) {
        List<Module> on = Arrays.stream(Module.values())
                .filter(m -> m.enabled && m.category != Module.Category.HUD)
                .sorted(Comparator.comparingInt((Module m) -> font.getWidth(m.title)).reversed())
                .toList();
        int y = 4;
        for (int i = 0; i < on.size(); i++) {
            int x = w - font.getWidth(on.get(i).title) - 6;
            ctx.fill(x - 3, y - 1, w, y + 10, Theme.PANEL);
            ctx.fill(w - 2, y - 1, w, y + 10, Theme.accent(i));
            ctx.drawTextWithShadow(font, on.get(i).title, x, y, Theme.accent(i));
            y += 11;
        }
    }

    private static void info(DrawContext ctx, MinecraftClient mc, TextRenderer font, int h) {
        String xyz = String.format(Locale.ROOT, "XYZ %.1f %.1f %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ());
        String fps = "FPS " + mc.getCurrentFps() + "  " + mc.player.getHorizontalFacing().asString();
        ctx.drawTextWithShadow(font, xyz, 4, h - 22, Theme.TEXT);
        ctx.drawTextWithShadow(font, fps, 4, h - 11, Theme.accent(2));
    }

    private static void radar(DrawContext ctx, MinecraftClient mc) {
        int size = 80, x = 6, y = 32, cx = x + size / 2, cy = y + size / 2;
        double range = Module.RADAR.settings.get(0).get();
        ctx.fill(x, y, x + size, y + size, Theme.PANEL);
        ctx.fill(cx, y, cx + 1, y + size, 0x40FFFFFF);
        ctx.fill(x, cy, x + size, cy + 1, 0x40FFFFFF);
        ctx.fill(x, y, x + size, y + 1, Theme.accent(0));
        for (Entity e : mc.world.getEntities()) {
            if (!Targets.isMob(e)) continue;
            double[] r = GameMath.radar(e.getX() - mc.player.getX(), e.getZ() - mc.player.getZ(), mc.player.getYaw());
            if (Math.abs(r[0]) >= range || Math.abs(r[1]) >= range) continue;
            int px = cx + (int) (r[0] / range * (size / 2 - 2));
            int py = cy - (int) (r[1] / range * (size / 2 - 2));
            ctx.fill(px - 1, py - 1, px + 2, py + 2, Targets.color(e));
        }
        ctx.fill(cx - 1, cy - 1, cx + 2, cy + 2, Theme.TEXT);
    }

    private static void targetHud(DrawContext ctx, TextRenderer font, int w, int h) {
        LivingEntity t = KillAura.target();
        if (t == null || !t.isAlive()) return;
        int x = w / 2 + 16, y = h / 2 + 16;
        float ratio = Math.max(0, Math.min(1, t.getHealth() / Math.max(1, t.getMaxHealth())));
        ctx.fill(x, y, x + 130, y + 34, Theme.PANEL);
        ctx.fill(x, y, x + 2, y + 34, Theme.accent(0));
        ctx.drawTextWithShadow(font, t.getName().getString(), x + 7, y + 5, Theme.TEXT);
        ctx.drawTextWithShadow(font, String.format(Locale.ROOT, "%.1f HP", t.getHealth()), x + 7, y + 16, Theme.DIM);
        ctx.fill(x + 7, y + 28, x + 123, y + 31, Theme.ROW);
        ctx.fill(x + 7, y + 28, x + 7 + (int) (116 * ratio), y + 31, healthColor(ratio));
    }

    private static int healthColor(float ratio) {
        return 0xFF000000 | (int) (255 * (1 - ratio)) << 16 | (int) (255 * ratio) << 8 | 0x40;
    }

    private static void crosshair(DrawContext ctx, int w, int h) {
        int cx = w / 2, cy = h / 2, c = Theme.accent(0);
        ctx.fill(cx - 7, cy, cx - 2, cy + 1, c);
        ctx.fill(cx + 3, cy, cx + 8, cy + 1, c);
        ctx.fill(cx, cy - 7, cx + 1, cy - 2, c);
        ctx.fill(cx, cy + 3, cx + 1, cy + 8, c);
    }
}
