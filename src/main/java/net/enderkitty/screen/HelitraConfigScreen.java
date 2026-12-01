package net.enderkitty.screen;

import net.enderkitty.Helitra;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

@Environment(value = EnvType.CLIENT)
public class HelitraConfigScreen extends Screen {
    public static final Component TITLE = Component.translatable("config.helitra.title");
    private static final Identifier DOGGO_BACKGROUND = Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "config/doggo_background");
    private static final WidgetSprites MUTE_TEXTURES = new WidgetSprites(
            Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "widget/mute"),
            Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "widget/mute_disabled"),
            Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "widget/mute_highlighted")
    );
    private static final WidgetSprites MUTED_TEXTURES = new WidgetSprites(
            Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "widget/muted"),
            Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "widget/muted_disabled"),
            Identifier.fromNamespaceAndPath(Helitra.MOD_ID, "widget/muted_highlighted")
    );
    private final HelitraConfigSoundInstance SOUND_INSTANCE = new HelitraConfigSoundInstance(
            Helitra.ITEM_ELYTRA_HELICOPTER.location(), SoundSource.MASTER, 1, 1, SoundInstance.createUnseededRandom(),
            SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
    private final @Nullable Screen parent;
    private int rotationTick = 0;
    private boolean isSoundPlaying = false;
    
    public HelitraConfigScreen(@Nullable Screen parent) {
        super(TITLE);
        this.parent = parent;
    }
    
    @Override
    protected void init() {
        super.init();
        
        CycleButton<Boolean> helicopter = CycleButton.onOffBuilder(Helitra.HELICOPTER_ENABLED)
                .create(this.width / 2 - 60, this.height / 2 - 22, 120, 20, Component.translatable("config.helitra.option.helicopter"), (_, value) -> {
                    Helitra.HELICOPTER_ENABLED = value;
                    Helitra.saveConfig(Helitra.HELICOPTER_ENABLED, Helitra.SOUNDS_ENABLED);
                });
        CycleButton<Boolean> sounds = CycleButton.onOffBuilder(Helitra.SOUNDS_ENABLED)
                .create(this.width / 2 - 60, this.height / 2 + 2, 120, 20, Component.translatable("config.helitra.option.sounds"), (_, value) -> {
                    Helitra.SOUNDS_ENABLED = value;
                    Helitra.saveConfig(Helitra.HELICOPTER_ENABLED, Helitra.SOUNDS_ENABLED);
                });
        
        Button done = Button.builder(CommonComponents.GUI_DONE, _ -> this.onClose()).pos(this.width / 2 + 4, this.height - 28).build();
        Button refreshConfig = Button.builder(Component.translatable("config.helitra.footer.refreshConfig"), _ -> {
                    Helitra.loadConfig();
                    this.refresh();
                })
                .pos(this.width / 2 - 154, this.height - 28).build();
        Button mute = new ImageButton(10, 10, 20, 20, Helitra.MUTED ? MUTED_TEXTURES : MUTE_TEXTURES, _ -> {
            Helitra.MUTED = !Helitra.MUTED;
            this.refresh();
        });
        mute.setTooltip(Tooltip.create(Component.translatable("config.helitra.mute.tooltip")));
        
        this.addRenderableWidget(helicopter);
        this.addRenderableWidget(sounds);
        this.addRenderableWidget(done);
        this.addRenderableWidget(refreshConfig);
        this.addRenderableWidget(mute);
        
        if (this.minecraft.isLocalServer()) {
            mute.active = false;
        } else {
            if (!isSoundPlaying && !Helitra.MUTED) {
                this.minecraft.getSoundManager().play(SOUND_INSTANCE);
                this.isSoundPlaying = true;
            }
        }
    }
    
    @Override
    public void tick() {
        rotationTick++;
    }
    
    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        
        graphics.centeredText(this.font, TITLE, this.width / 2, 10, 0xFFFFFFFF);
        graphics.outline(this.width / 2 - 70, this.height / 2 - 32, 140, 64, 0xFFFFFFFF);
        
        this.drawSpinningElytra(graphics, this.width / 4, this.height / 2, (float) this.height / 99f, rotationTick);
        this.drawSpinningElytra(graphics, (this.width / 4) * 3, this.height / 2, (float) this.height / 96f, rotationTick);
    }
    
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, DOGGO_BACKGROUND, 0, 0, this.width, this.height);
        this.extractBlurredBackground(graphics);
        this.extractMenuBackground(graphics);
    }
    
    @Override
    public void onClose() {
        SOUND_INSTANCE.setDone();
        this.isSoundPlaying = false;
        this.minecraft.gui.setScreen(this.parent);
    }
    
    private void refresh() {
        SOUND_INSTANCE.setDone();
        this.isSoundPlaying = false;
        this.minecraft.gui.setScreen(new HelitraConfigScreen(this.parent));
    }
    
    private void drawSpinningElytra(GuiGraphicsExtractor graphics, int x, int y, float scale, float rotate) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 8f, y + 8f);
        graphics.pose().rotate(rotate);
        graphics.pose().scale(scale, scale);
        try {
            graphics.item(new ItemStack(Items.ELYTRA, 1), -8, -8);
        } catch (NullPointerException e) {}
        graphics.pose().popMatrix();
    }
    
    private static class HelitraConfigSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
        private boolean done;
        
        public HelitraConfigSoundInstance(Identifier id, SoundSource category, float volume, float pitch, RandomSource random,
                                          SoundInstance.Attenuation attenuationType, double x, double y, double z, boolean relative) {
            super(id, category, random);
            
            this.volume = volume;
            this.pitch = pitch;
            this.x = x;
            this.y = y;
            this.z = z;
            this.attenuation = attenuationType;
            this.relative = relative;
            
            this.looping = true;
            this.delay = 0;
        }
        
        @Override
        public boolean isStopped() {
            return this.done;
        }
        public final void setDone() {
            this.done = true;
            this.looping = false;
        }
        
        @Override
        public void tick() {}
    }
}
