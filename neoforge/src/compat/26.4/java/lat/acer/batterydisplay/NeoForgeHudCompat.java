package lat.acer.batterydisplay;

import java.util.function.Consumer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

/** Minecraft 26.4+: HudLayer with a single-argument render callback. */
final class NeoForgeHudCompat {
    private NeoForgeHudCompat() {
    }

    static void registerBatteryHud(IEventBus modBus, Identifier id,
            Consumer<GuiGraphicsExtractor> render) {
        modBus.addListener(RegisterHudLayersEvent.class, event ->
                event.registerBelow(VanillaHudLayers.CHAT, id,
                        graphics -> render.accept(graphics)));
    }
}
