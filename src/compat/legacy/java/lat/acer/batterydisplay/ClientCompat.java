package lat.acer.batterydisplay;

import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/** Minecraft 26.1-26.3: two-argument HUD callbacks, RenderPipelines blits, SoundEvent constants. */
final class ClientCompat {
    private ClientCompat() {
    }

    static void registerHudBefore(Identifier before, Identifier id,
            Consumer<GuiGraphicsExtractor> render) {
        HudElementRegistry.attachElementBefore(before, id,
                (graphics, deltaTracker) -> render.accept(graphics));
    }

    static void blit(GuiGraphicsExtractor graphics, Identifier texture,
            int x, int y, float u, float v, int width, int height,
            int textureWidth, int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v,
                width, height, textureWidth, textureHeight);
    }

    static void playBell(Minecraft client) {
        client.getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL, 1.0F));
    }
}
