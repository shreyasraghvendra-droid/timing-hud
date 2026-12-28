# Timing HUD (Fabric, Minecraft Java 1.21.11)

## Build
Needs JDK 21 and Gradle 9.2 or newer. In this folder:

    gradle build

The mod is `build/libs/timinghud-1.0.0.jar` (not the `-sources` jar).
Put it in `.minecraft/mods` with Fabric Loader and Fabric API.

## Use
H toggles the HUD (rebind under Options > Controls > Key Binds). F1 hides it too.

- last: time between your two latest presses in that row
- avg: mean of the last 20 intervals
- CPS: presses in the past second (keystrokes per second for Move and Hotbar)

Gaps over 2 seconds, or across a menu, are not counted.

## Limits
- Minecraft receives input once per frame, so timing precision is about one
  frame (about 17 ms at 60 FPS).
- Move and Hotbar cover keyboard bindings only, not mouse-bound keys or the
  scroll wheel.
- Nothing is sent, logged, cancelled or generated. Check a server's mod rules
  before using it there.
