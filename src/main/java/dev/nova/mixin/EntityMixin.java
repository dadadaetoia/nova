package dev.nova.mixin;

import dev.nova.Nova;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void nova$expand(CallbackInfoReturnable<Float> cir) {
        Entity self = (Entity) (Object) this;
        if (Nova.HITBOX.on && self instanceof LivingEntity && self.getEntityWorld().isClient()
                && self != MinecraftClient.getInstance().player) {
            cir.setReturnValue(cir.getReturnValueF() + Nova.hitboxSize);
        }
    }
}
