package dev.timinghud.mixin;

import dev.timinghud.TimingHud;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes movement and hotbar keys. Never cancels or changes the event. */
@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void timinghud$observe(long window, int action, KeyInput input, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        // GLFW_PRESS only: held-key repeats are ignored.
        if (action != GLFW.GLFW_PRESS || window != client.getWindow().getHandle()
                || !TimingHud.isPlaying(client)) return;

        GameOptions o = client.options;
        KeyBinding[] movement = {o.forwardKey, o.backKey, o.leftKey, o.rightKey,
                o.jumpKey, o.sneakKey, o.sprintKey};
        for (KeyBinding key : movement) {
            if (key.matchesKey(input)) {
                TimingHud.MOVE.press(System.nanoTime());
                break;
            }
        }
        for (KeyBinding key : o.hotbarKeys) {
            if (key.matchesKey(input)) {
                TimingHud.HOTBAR.press(System.nanoTime());
                break;
            }
        }
    }
}
