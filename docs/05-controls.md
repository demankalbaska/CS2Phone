# 5. Controls: touch, virtual mouse, gamepad

CS2 knows nothing about touchscreens. Winlator converts touches into mouse/keyboard events inside the container. That is not enough for CS2 — you want a gamepad or an external mouse/keyboard.

## 5.1 Winlator built-in controls

In the `CS2` container open **Input Controls** (controller icon on the side panel) and add **Touchscreen** or **Virtual Gamepad**:

| Element | Recommended for CS2 |
|---|---|
| Pointer | enabled (finger movement = mouse movement) |
| Left click | tap on the right half or a dedicated button |
| Right click | dedicated button (scope) |
| Keyboard | W A S D, R, E, Ctrl, Shift, Space, Tab, B, 1–4 |
| Mouse wheel | scroll up/down buttons to cycle weapons |

With that many keys, touch controls in CS2 are only usable for:
- navigating menus/settings;
- aim practice without movement;
- casual bot matches.

## 5.2 Bluetooth gamepad (easiest without extra hardware)

Winlator sees a gamepad as XInput (Xbox-compatible); CS2 has controller support.

1. Pair the gamepad with the phone (Bluetooth).
2. Winlator → container `CS2` → Edit → **Input Controls** → add **Controller** / confirm the gamepad is detected as XInput.
3. In CS2 → Settings → **Controller**:
   - Enable Controller: **Yes**
   - left stick — movement, right stick — aim
   - A — jump, B — crouch, X — reload, Y — switch weapon

A gamepad lacks mouse precision but lets you play properly: move, jump, shoot.

## 5.3 USB/Bluetooth mouse + keyboard (most precise)

Android supports HID mice and keyboards over USB-C (OTG) or Bluetooth.

- Connect them — they work inside Winlator as regular devices.
- Winlator → container `CS2` → Edit → **Input Controls** → disable Touchscreen (so touches do not move the aim).
- In CS2: tune sensitivity (`sensitivity 2.0` as a start; Settings → Mouse or console).

This is closest to a PC feel: 60 fps at 960×540 with a mouse plays fine.

## 5.4 Combined layout (common in the Winlator community)

- Left half of the screen — virtual joystick for movement (WASD).
- Right half — aim/look via touch mouse.
- Dedicated buttons: jump, crouch, reload, use, walk.
- In CS2 → Settings → Mouse: drop sensitivity to 1.2–1.6 — touch input is coarse.

## 5.5 autoexec lines per controller type

- Gamepad: `joystick_enabled 1`, `sensitivity 2.0` (mouse unused).
- Touch mouse: `sensitivity 1.4`, `zoom_sensitivity_ratio 0.8`.
- BT/USB mouse: `sensitivity 2.0`, `zoom_sensitivity_ratio 1.0`, `m_rawinput 1`.

## 5.6 Small notes

- Orientation: the CS2 window is landscape; Winlator rotates automatically.
- The Winlator on-screen keyboard covers the bottom of a `-windowed` game — type console commands when the game is not focused.
- If touches click the wrong spot — check that Pointer and Virtual Gamepad are not stacked on top of each other in Input Controls.
