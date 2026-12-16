package lat.acer.batterydisplay;

import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/** Minecraft 26.4+: single-argument HUD callbacks, GuiPipeline blits, Holder sound events. */
final class ClientCompat {
    private ClientCompat() {
    }

    static void registerHudBefore(Identifier before, Identifier id,
            Consumer<GuiGraphicsExtractor> render) {
        HudElementRegistry.attachElementBefore(before, id,
                graphics -> render.accept(graphics));
    }

    static void blit(GuiGraphicsExtractor graphics, Identifier texture,
            int x, int y, float u, float v, int width, int height,
            int textureWidth, int textureHeight) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v,
                width, height, textureWidth, textureHeight);
    }

    static void playBell(Minecraft client) {
        client.getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL));
    }
}
