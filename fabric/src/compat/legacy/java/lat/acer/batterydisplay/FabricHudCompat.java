package lat.acer.batterydisplay;

import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Minecraft 26.1-26.3: two-argument HUD callbacks. */
final class FabricHudCompat {
    private FabricHudCompat() {
    }

    static void registerBatteryHud(Identifier id, Consumer<GuiGraphicsExtractor> render) {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id,
                (graphics, deltaTracker) -> render.accept(graphics));
    }
}
