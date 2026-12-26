package dev.vantix.mixin;

import dev.vantix.Module;
import dev.vantix.Targets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void vantix$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Module.GLOW.enabled && Targets.allowed() && Targets.isMob(entity)) cir.setReturnValue(true);
    }
}
