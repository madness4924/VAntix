package dev.vantix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

final class KillAura {
    private static LivingEntity target;

    static LivingEntity target() {
        return target;
    }

    static void tick(MinecraftClient mc) {
        target = null;
        if (!Module.KILL_AURA.enabled || !Targets.allowed() || mc.currentScreen != null
                || !mc.isWindowFocused() || mc.interactionManager == null) return;
        ClientPlayerEntity player = mc.player;
        if (!player.isAlive() || player.isSpectator() || player.isUsingItem()) return;

        double range = Module.KILL_AURA.settings.get(0).get();
        double halfFov = Module.KILL_AURA.settings.get(1).get() / 2.0;
        boolean passive = Module.KILL_AURA.settings.get(3).get() > 0.5;
        Vec3d eye = player.getEyePos();
        double best = Double.MAX_VALUE;
        float[] bestAngles = null;

        for (Entity e : mc.world.getEntities()) {
            if (!Targets.isMob(e) || !(e instanceof LivingEntity living)) continue;
            if (!passive && !(e instanceof Monster)) continue;
            if (e instanceof TameableEntity pet && pet.isTamed()) continue;
            Box box = e.getBoundingBox();
            Vec3d closest = new Vec3d(
                    MathHelper.clamp(eye.x, box.minX, box.maxX),
                    MathHelper.clamp(eye.y, box.minY, box.maxY),
                    MathHelper.clamp(eye.z, box.minZ, box.maxZ));
            double dist = eye.distanceTo(closest);
            if (dist > range || !player.canSee(e)) continue;
            Vec3d center = box.getCenter();
            float[] angles = GameMath.anglesTo(center.x - eye.x, center.y - eye.y, center.z - eye.z);
            if (Math.abs(GameMath.wrapDegrees(angles[0] - player.getYaw())) > halfFov) continue;
            if (dist < best) {
                best = dist;
                target = living;
                bestAngles = angles;
            }
        }
        if (target == null) return;

        float step = (float) Module.KILL_AURA.settings.get(2).get();
        player.setYaw(GameMath.approach(player.getYaw(), bestAngles[0], step));
        player.setPitch(MathHelper.clamp(GameMath.approach(player.getPitch(), bestAngles[1], step), -90, 90));

        boolean aimed = Math.abs(GameMath.wrapDegrees(bestAngles[0] - player.getYaw())) < 10
                && Math.abs(bestAngles[1] - player.getPitch()) < 15;
        if (aimed && player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            mc.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
        }
    }
}
