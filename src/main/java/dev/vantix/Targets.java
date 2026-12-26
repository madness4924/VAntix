package dev.vantix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;

/** Single gate for everything that reveals or attacks entities. */
public final class Targets {
    public static boolean allowed() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player != null && mc.world != null && mc.isInSingleplayer();
    }

    public static boolean isMob(Entity e) {
        return e instanceof MobEntity mob && mob.isAlive() && !mob.isRemoved();
    }

    public static int color(Entity e) {
        return e instanceof Monster ? 0xFFFF4D6D : 0xFF4DFFB0;
    }
}
