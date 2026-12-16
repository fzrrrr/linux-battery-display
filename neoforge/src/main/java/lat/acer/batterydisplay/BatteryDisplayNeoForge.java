package lat.acer.batterydisplay;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge entry point. All shared behavior lives in {@link BatteryDisplayClient}. */
@Mod(value = "batterydisplay", dist = Dist.CLIENT)
public final class BatteryDisplayNeoForge {
    private static final Identifier BATTERY_LAYER =
            Identifier.fromNamespaceAndPath("batterydisplay", "battery");

    public BatteryDisplayNeoForge(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::registerKeyMappings);
        NeoForgeHudCompat.registerBatteryHud(modBus, BATTERY_LAYER, BatteryDisplayClient::render);

        // Adds the vanilla-style config button to the mod list entry.
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) ->
                        new BatteryDisplayConfigScreen(parent, BatteryDisplayClient.config()));

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
                event -> BatteryDisplayClient.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientStoppingEvent.class,
                event -> BatteryDisplayClient.shutdown());
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        // Unbound by default so it cannot conflict; players assign it under Controls.
        var category = new KeyMapping.Category(
                Identifier.fromNamespaceAndPath("batterydisplay", "main"));
        event.registerCategory(category);
        var toggleKey = new KeyMapping("key.batterydisplay.toggle",
                InputConstants.UNKNOWN.getValue(), category);
        event.register(toggleKey);

        BatteryDisplayClient.init(FMLPaths.CONFIGDIR.get(), toggleKey);
    }
}
