package net.enderkitty.mixin;

import net.enderkitty.Helitra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ElytraModel.class)
public class ElytraFlightControllerMixin {
    @Shadow @Final
    private ModelPart leftWing;
    @Shadow @Final
    private ModelPart rightWing;
    
    @Redirect(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/geom/ModelPart;zRot:F", opcode = Opcodes.PUTFIELD, ordinal = 1))
    private void rightWingRoll(ModelPart rightWing, float value) {
        if (Helitra.HELICOPTER_ENABLED) {
            AbstractClientPlayer player = Minecraft.getInstance().player;
            if (player != null && player.isFallFlying()) rightWing.zRot = this.leftWing.zRot + 180;
            else rightWing.zRot = value;
        } else {
            rightWing.zRot = value;
        }
    }
    
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "TAIL"))
    private void xPivot(HumanoidRenderState state, CallbackInfo ci) {
        if (Helitra.HELICOPTER_ENABLED) {
            AbstractClientPlayer player = Minecraft.getInstance().player;
            if (player != null && player.isFallFlying()) {
                this.leftWing.x = 0;
            } else {
                this.leftWing.x = 5.0f;
            }
        } else {
            this.leftWing.x = 5.0f;
        }
        this.rightWing.x = -this.leftWing.x;
    }
}
