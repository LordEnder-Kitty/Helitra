package net.enderkitty.mixin;

import net.enderkitty.Helitra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ElytraAnimationState;
import net.minecraft.world.entity.LivingEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(ElytraAnimationState.class)
public class ElytraEntityModelMixin {
    @Shadow @Final private LivingEntity entity;
    @Shadow private float rotZ;
    
    @Redirect(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/ElytraAnimationState;rotZ:F", opcode = Opcodes.PUTFIELD))
    private void helicopter(ElytraAnimationState instance, float value) {
        if (Helitra.HELICOPTER_ENABLED) {
            float l = (float) (-Math.PI / 12);
            if (this.entity.isFallFlying()) {
                float tickDelta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                l = Mth.abs((float) (-Math.PI * 2.0 / 9.0) - this.entity.walkAnimation.speed() * this.entity.walkAnimation.position(tickDelta));
            } else if (this.entity.isCrouching()) {
                l = (float) (-Math.PI / 4);
            }
            
            this.rotZ = this.rotZ + (l - this.rotZ) * 0.1f;
        } else {
            this.rotZ = value;
        }
    }
}
