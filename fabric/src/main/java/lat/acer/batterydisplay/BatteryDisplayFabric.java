package lat.acer.batterydisplay;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** Fabric entry point. All shared behavior lives in {@link BatteryDisplayClient}. */
public final class BatteryDisplayFabric implements ClientModInitializer {
    private static final Identifier BATTERY_LAYER =
            Identifier.fromNamespaceAndPath("batterydisplay", "battery");

    @Override
    public void onInitializeClient() {
        // Unbound by default so it cannot conflict; players assign it under Controls.
        var category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("batterydisplay", "main"));
        // The (name, keysym, category) constructor exists on every supported version; the
        // InputConstants.Type enum it would otherwise need was renamed in 26.3.
        var toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.batterydisplay.toggle", InputConstants.UNKNOWN.getValue(), category));

        BatteryDisplayClient.init(FabricLoader.getInstance().getConfigDir(), toggleKey);
        ClientTickEvents.END_CLIENT_TICK.register(BatteryDisplayClient::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> BatteryDisplayClient.shutdown());

        // Inherit vanilla's hide-HUD (F1) behavior from the chat layer.
        FabricHudCompat.registerBatteryHud(BATTERY_LAYER, BatteryDisplayClient::render);
    }
}
