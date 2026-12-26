package dev.vantix.mixin;

import dev.vantix.Module;
import dev.vantix.Targets;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class EntityMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void vantix$color(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (self.getWorld().isClient && Module.GLOW.enabled && Targets.allowed() && Targets.isMob(self)) {
            cir.setReturnValue(Targets.color(self) & 0xFFFFFF);
        }
    }
}
