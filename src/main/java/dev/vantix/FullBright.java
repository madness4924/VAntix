package dev.vantix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side night vision. Only the instance added here is ever removed. */
final class FullBright {
    private static StatusEffectInstance applied;

    static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            applied = null;
            return;
        }
        StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (Module.FULLBRIGHT.enabled && Targets.allowed()) {
            if (current == null) {
                applied = new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                        StatusEffectInstance.INFINITE, 0, false, false, false);
                mc.player.addStatusEffect(applied);
            }
        } else if (applied != null) {
            if (current == applied) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            applied = null;
        }
    }
}
