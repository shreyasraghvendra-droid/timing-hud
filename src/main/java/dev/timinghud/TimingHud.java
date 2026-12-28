package dev.timinghud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class TimingHud implements ClientModInitializer {
    public static final IntervalTracker LEFT = new IntervalTracker();
    public static final IntervalTracker RIGHT = new IntervalTracker();
    public static final IntervalTracker MOVE = new IntervalTracker();
    public static final IntervalTracker HOTBAR = new IntervalTracker();

    private static boolean visible = true;

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.timinghud.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
                KeyBinding.Category.create(Identifier.of("timinghud", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) visible = !visible;
            if (!isPlaying(client)) {
                LEFT.interrupt();
                RIGHT.interrupt();
                MOVE.interrupt();
                HOTBAR.interrupt();
            }
        });

        HudElementRegistry.addLast(Identifier.of("timinghud", "overlay"),
                (context, tickCounter) -> render(context));
    }

    public static boolean isPlaying(MinecraftClient client) {
        return client.player != null && client.currentScreen == null;
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!visible || client.options.hudHidden) return;

        long now = System.nanoTime();
        context.fill(4, 4, 160, 58, 0x90000000);
        row(context, client, 8, "", "last", "avg", "CPS", 0xFFAAAAAA);
        stats(context, client, 18, "LMB", LEFT, now);
        stats(context, client, 28, "RMB", RIGHT, now);
        stats(context, client, 38, "Move", MOVE, now);
        stats(context, client, 48, "Hotbar", HOTBAR, now);
    }

    private static void stats(DrawContext context, MinecraftClient client, int y,
                              String name, IntervalTracker t, long now) {
        row(context, client, y, name, ms(t.lastMs()), ms(t.averageMs()),
                Integer.toString(t.perSecond(now)), 0xFFFFFFFF);
    }

    private static void row(DrawContext context, MinecraftClient client, int y,
                            String name, String last, String avg, String cps, int color) {
        context.drawTextWithShadow(client.textRenderer, name, 8, y, color);
        context.drawTextWithShadow(client.textRenderer, last, 52, y, color);
        context.drawTextWithShadow(client.textRenderer, avg, 96, y, color);
        context.drawTextWithShadow(client.textRenderer, cps, 140, y, color);
    }

    private static String ms(double value) {
        return value < 0 ? "-" : String.format(Locale.ROOT, "%.0fms", value);
    }
}
