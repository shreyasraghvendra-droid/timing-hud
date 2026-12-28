package dev.timinghud.mixin;

import dev.timinghud.TimingHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes mouse buttons. Never cancels or changes the event. */
@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void timinghud$observe(long window, MouseInput input, int action, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (action != GLFW.GLFW_PRESS || window != client.getWindow().getHandle()
                || !TimingHud.isPlaying(client)) return;

        // Physical buttons, so LMB and RMB stay accurate if attack/use are rebound.
        if (input.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            TimingHud.LEFT.press(System.nanoTime());
        } else if (input.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            TimingHud.RIGHT.press(System.nanoTime());
        }
    }
}
