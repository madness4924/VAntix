package dev.vantix;

import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Left click toggles, right click opens settings, panel headers can be dragged. */
final class ClickGui extends Screen {
    private static final int WIDTH = 110;
    private static final int ROW = 16;
    private static final int[][] POSITIONS = {{30, 50}, {150, 50}, {270, 50}};
    private static Module expanded;
    private int dragged = -1;
    private int grabX;
    private int grabY;
    private Module.Setting sliding;
    private int slideX;

    ClickGui() {
        super(Text.literal("VAntix"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0x60100820, 0xB0081828);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "VAntix", width / 2 - textRenderer.getWidth("VAntix") / 2, 14, Theme.accent(0));
        if (!Targets.allowed()) {
            String note = "ESP, radar, aura and fullbright work in singleplayer only";
            ctx.drawTextWithShadow(textRenderer, note, width / 2 - textRenderer.getWidth(note) / 2, 28, Theme.DIM);
        }
        for (Module.Category category : Module.Category.values()) {
            int x = POSITIONS[category.ordinal()][0];
            int y = POSITIONS[category.ordinal()][1];
            ctx.fill(x, y, x + WIDTH, y + ROW, Theme.PANEL);
            ctx.fill(x, y + ROW - 2, x + WIDTH, y + ROW, Theme.accent(category.ordinal() * 3));
            ctx.drawTextWithShadow(textRenderer, category.name(), x + 5, y + 3, Theme.TEXT);
            y += ROW;
            for (Module m : Module.values()) {
                if (m.category != category) continue;
                boolean hover = inside(mouseX, mouseY, x, y);
                ctx.fill(x, y, x + WIDTH, y + ROW, hover ? 0xE0282840 : Theme.ROW);
                if (m.enabled) ctx.fill(x, y, x + 2, y + ROW, Theme.accent(m.ordinal()));
                ctx.drawTextWithShadow(textRenderer, m.title, x + 7, y + 4, m.enabled ? Theme.accent(m.ordinal()) : Theme.DIM);
                if (!m.settings.isEmpty()) {
                    ctx.drawTextWithShadow(textRenderer, expanded == m ? "-" : "+", x + WIDTH - 10, y + 4, Theme.DIM);
                }
                y += ROW;
                if (expanded != m) continue;
                for (Module.Setting s : m.settings) {
                    ctx.fill(x, y, x + WIDTH, y + ROW, Theme.PANEL);
                    double fraction = (s.get() - s.min) / (s.max - s.min);
                    ctx.fill(x + 3, y + ROW - 3, x + 3 + (int) ((WIDTH - 6) * fraction), y + ROW - 1, Theme.accent(1));
                    String label = String.format(Locale.ROOT, s.step < 1 ? "%s: %.1f" : "%s: %.0f", s.name, s.get());
                    ctx.drawTextWithShadow(textRenderer, label, x + 5, y + 3, Theme.TEXT);
                    y += ROW;
                }
            }
        }
    }

    private static boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + WIDTH && my >= y && my < y + ROW;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Module.Category category : Module.Category.values()) {
            int x = POSITIONS[category.ordinal()][0];
            int y = POSITIONS[category.ordinal()][1];
            if (inside(mx, my, x, y)) {
                dragged = category.ordinal();
                grabX = (int) mx - x;
                grabY = (int) my - y;
                return true;
            }
            y += ROW;
            for (Module m : Module.values()) {
                if (m.category != category) continue;
                if (inside(mx, my, x, y)) {
                    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) m.enabled = !m.enabled;
                    else if (!m.settings.isEmpty()) expanded = expanded == m ? null : m;
                    return true;
                }
                y += ROW;
                if (expanded != m) continue;
                for (Module.Setting s : m.settings) {
                    if (inside(mx, my, x, y)) {
                        sliding = s;
                        slideX = x;
                        slide(mx);
                        return true;
                    }
                    y += ROW;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void slide(double mx) {
        double fraction = Math.max(0, Math.min(1, (mx - slideX - 3) / (WIDTH - 6)));
        sliding.set(sliding.min + (sliding.max - sliding.min) * fraction);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (sliding != null) {
            slide(mx);
            return true;
        }
        if (dragged >= 0) {
            POSITIONS[dragged][0] = Math.max(0, Math.min(width - WIDTH, (int) mx - grabX));
            POSITIONS[dragged][1] = Math.max(0, Math.min(height - ROW, (int) my - grabY));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragged = -1;
        sliding = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
