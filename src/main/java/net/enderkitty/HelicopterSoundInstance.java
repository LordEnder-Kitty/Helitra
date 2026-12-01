package net.enderkitty;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class HelicopterSoundInstance extends AbstractTickableSoundInstance {
    private final LocalPlayer player;
    private int tickCount;
    
    public HelicopterSoundInstance(LocalPlayer player) {
        super(Helitra.ITEM_ELYTRA_HELICOPTER, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.2F;
    }
    
    @Override
    public void tick() {
        this.tickCount++;
        if (!this.player.isRemoved() && (this.tickCount <= 20 || this.player.isFallFlying())) {
            this.x = (float)this.player.getX();
            this.y = (float)this.player.getY();
            this.z = (float)this.player.getZ();
            float f = (float)this.player.getDeltaMovement().lengthSqr();
            if ((double)f >= 1.0E-7) {
                this.volume = Mth.clamp(f / 4.0F, 0.2F, 1.0F);
            } else {
                this.volume = 0.0F;
            }
            
            if (this.tickCount < 20) {
                this.volume = 0.0F;
            } else if (this.tickCount < 40) {
                this.volume = this.volume * ((float)(this.tickCount - 20) / 20.0F);
            }
            
            if (this.volume > 0.8F) {
                this.pitch = 1.0F + (this.volume - 0.8F);
            } else {
                this.pitch = 1.0F;
            }
        } else {
            this.stop();
        }
    }
}
