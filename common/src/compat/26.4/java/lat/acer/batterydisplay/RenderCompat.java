package lat.acer.batterydisplay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/** Minecraft 26.4+ rendering shims: GuiPipeline blits and Holder sound events. */
final class RenderCompat {
    private RenderCompat() {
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
