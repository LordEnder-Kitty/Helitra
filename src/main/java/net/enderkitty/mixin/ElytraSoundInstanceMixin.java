package net.enderkitty.mixin;

import net.enderkitty.HelicopterSoundInstance;
import net.enderkitty.Helitra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(value = EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public class ElytraSoundInstanceMixin {
    
    @Redirect(method = "onSyncedDataUpdated", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundManager;play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;"))
    private SoundEngine.PlayResult sound(SoundManager soundManager, SoundInstance instance) {
        LocalPlayer thisObject = (LocalPlayer)(Object)this;
        soundManager.play(Helitra.SOUNDS_ENABLED ? new HelicopterSoundInstance(thisObject) : new ElytraOnPlayerSoundInstance(thisObject));
        return null;
    }
}
