package lat.acer.batterydisplay;

import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/**
 * Loader-agnostic client controller. Each loader entry point creates the key mapping,
 * calls {@link #init(Path, KeyMapping)} during client setup, and forwards the loader's
 * tick, shutdown, and HUD events here.
 */
public final class BatteryDisplayClient {
    private static final int TEXTURE_SIZE = 16;
    private static final int ICON_WIDTH = 16;
    private static final int ICON_TOP = 4;
    private static final int ICON_HEIGHT = 9;
    private static final int ICON_TEXT_GAP = 3;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int LOW_COLOR = 0xFFFF5555;
    private static final long BLINK_MILLIS = 500;
    private static final int BOLT_SIZE = 6;
    private static final Identifier[] BATTERY_ICONS = createBatteryIcons();
    private static final Identifier BOLT_ICON = Identifier.fromNamespaceAndPath(
            "batterydisplay", "textures/gui/bolt.png");
    private static final SystemToast.SystemToastId WARNING_TOAST = new SystemToast.SystemToastId();

    private static volatile BatteryState batteryState = BatteryState.UNKNOWN;
    private static final LowBatteryTracker LOW_BATTERY = new LowBatteryTracker();
    // Static so the optional Mod Menu / NeoForge config screen edits the same live settings.
    private static BatteryDisplayConfig config;
    private static KeyMapping toggleKey;
    private static ScheduledExecutorService poller;

    private BatteryDisplayClient() {
    }

    public static void init(Path configDir, KeyMapping key) {
        config = BatteryDisplayConfig.load(configDir.resolve("batterydisplay.json"));
        toggleKey = key;

        var reader = new LinuxBatteryReader(Path.of("/sys/class/power_supply"));
        var estimator = new RemainingEstimator();
        poller = Executors.newSingleThreadScheduledExecutor(task -> {
            var thread = new Thread(task, "batterydisplay-reader");
            thread.setDaemon(true);
            return thread;
        });

        // Publish percentage, charging status, and estimate together so a frame sees one reading.
        poller.scheduleWithFixedDelay(() -> batteryState = estimator.smooth(reader.readState()),
                0, 5, TimeUnit.SECONDS);
    }

    public static void shutdown() {
        if (poller != null) {
            poller.shutdownNow();
            poller = null;
        }
    }

    public static void tick(Minecraft client) {
        while (toggleKey.consumeClick()) {
            config.enabled = !config.enabled;
            config.save();
        }

        BatteryState state = batteryState;
        if (!LOW_BATTERY.update(state, config.lowThreshold)) {
            return;
        }
        if (config.warningSound) {
            RenderCompat.playBell(client);
        }
        if (config.warningToast) {
            SystemToast.addOrUpdate(ToastAccess.of(client), WARNING_TOAST,
                    Component.translatable("batterydisplay.toast.low.title"),
                    Component.translatable("batterydisplay.toast.low.body", state.displayText()));
        }
    }

    public static void render(GuiGraphicsExtractor graphics) {
        var client = Minecraft.getInstance();
        BatteryState state = batteryState;
        // No usable battery (e.g. a desktop PC): draw nothing at all.
        if (client.level == null || state.percentage().isEmpty() || hidden(state)) {
            return;
        }

        String text = state.displayText();
        if (config.showTimeRemaining && state.minutesRemaining().isPresent()) {
            text += " · " + state.remainingText();
        }
        int groupWidth = ICON_WIDTH + ICON_TEXT_GAP + client.font.width(text);
        var position = HudLayout.place(config.corner, graphics.guiWidth(), graphics.guiHeight(),
                groupWidth, ICON_HEIGHT, config.margin);
        int x = position.x();
        int y = position.y();

        // Crop the transparent rows: the HUD row follows the visible battery, not its canvas.
        RenderCompat.blit(graphics, BATTERY_ICONS[state.iconIndex()],
                x, y, 0.0F, (float) ICON_TOP,
                ICON_WIDTH, ICON_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
        if (state.charging()) {
            RenderCompat.blit(graphics, BOLT_ICON,
                    x + ICON_WIDTH - BOLT_SIZE, y + ICON_HEIGHT - BOLT_SIZE,
                    0.0F, 0.0F, BOLT_SIZE, BOLT_SIZE, BOLT_SIZE, BOLT_SIZE);
        }
        graphics.text(client.font, text, x + ICON_WIDTH + ICON_TEXT_GAP,
                y, textColor(), true);
    }

    static BatteryDisplayConfig config() {
        return config;
    }

    private static boolean hidden(BatteryState state) {
        if (!config.enabled || (config.hideWhileCharging && state.charging())) {
            return true;
        }
        return state.percentage().isPresent()
                && state.percentage().getAsInt() > config.hideAbovePercent;
    }

    private static int textColor() {
        if (!LOW_BATTERY.isLow()) {
            return TEXT_COLOR;
        }
        return (Util.getMillis() / BLINK_MILLIS) % 2 == 0 ? LOW_COLOR : TEXT_COLOR;
    }

    private static Identifier[] createBatteryIcons() {
        var icons = new Identifier[14];
        for (int index = 0; index < icons.length; index++) {
            String suffix = index < 10 ? "0" + index : Integer.toString(index);
            icons[index] = Identifier.fromNamespaceAndPath(
                    "batterydisplay", "textures/gui/battery_" + suffix + ".png");
        }
        return icons;
    }
}
