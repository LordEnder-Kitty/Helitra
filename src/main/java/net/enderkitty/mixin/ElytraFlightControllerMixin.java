package net.enderkitty.mixin;

import net.enderkitty.Helitra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.ElytraEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ElytraEntityModel.class)
public class ElytraFlightControllerMixin {
    @Shadow @Final
    private ModelPart leftWing;
    @Shadow @Final
    private ModelPart rightWing;
    
    @Redirect(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/ModelPart;roll:F", opcode = Opcodes.PUTFIELD, ordinal = 1))
    private void rightWingRoll(ModelPart rightWing, float value) {
        if (Helitra.HELICOPTER_ENABLED) {
            AbstractClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null && player.isGliding()) rightWing.roll = this.leftWing.roll + 180;
            else rightWing.roll = value;
        } else {
            rightWing.roll = value;
        }
    }
    
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At(value = "TAIL"))
    private void xPivot(BipedEntityRenderState bipedEntityRenderState, CallbackInfo ci) {
        if (Helitra.HELICOPTER_ENABLED) {
            AbstractClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null && player.isGliding()) {
                this.leftWing.originX = 0;
            } else {
                this.leftWing.originX = 5.0f;
            }
        } else {
            this.leftWing.originX = 5.0f;
        }
        this.rightWing.originX = -this.leftWing.originX;
    }
}
