package lat.acer.batterydisplay;

import java.util.function.Consumer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Minecraft 26.1-26.3: GuiLayer with a two-argument render callback. */
final class NeoForgeHudCompat {
    private NeoForgeHudCompat() {
    }

    static void registerBatteryHud(IEventBus modBus, Identifier id,
            Consumer<GuiGraphicsExtractor> render) {
        modBus.addListener(RegisterGuiLayersEvent.class, event ->
                event.registerBelow(VanillaGuiLayers.CHAT, id,
                        (graphics, deltaTracker) -> render.accept(graphics)));
    }
}
