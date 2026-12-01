package net.enderkitty.mixin;

import net.enderkitty.Helitra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.ElytraFlightController;
import net.minecraft.util.math.MathHelper;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(ElytraFlightController.class)
public class ElytraEntityModelMixin {
    @Shadow @Final private LivingEntity entity;
    @Shadow private float leftWingRoll;
    
    @Redirect(method = "update", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/mob/ElytraFlightController;leftWingRoll:F", opcode = Opcodes.PUTFIELD))
    private void helicopter(ElytraFlightController instance, float value) {
        if (Helitra.HELICOPTER_ENABLED) {
            float l = (float) (-Math.PI / 12);
            if (this.entity.isGliding()) {
                float tickDelta = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
                l = MathHelper.abs((float) (-Math.PI * 2.0 / 9.0) - this.entity.limbAnimator.getSpeed() * this.entity.limbAnimator.getAnimationProgress(tickDelta));
            } else if (this.entity.isInSneakingPose()) {
                l = (float) (-Math.PI / 4);
            }
            
            this.leftWingRoll = this.leftWingRoll + (l - this.leftWingRoll) * 0.1f;
        } else {
            this.leftWingRoll = value;
        }
    }
}
