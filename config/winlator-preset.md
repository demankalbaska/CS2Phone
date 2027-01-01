ПРЕСЕТ КОНТЕЙНЕРА WINLATOR ДЛЯ POCO F7 (Snapdragon 8s Gen 4 · Adreno 825 · 12 GB RAM)

Новий контейнер: Winlator 11.3 (brunodev85) або Winlator Cmod — назви його CS2.
Далі — Winlator -> Containers -> три крапки на CS2 -> Edit.

GENERAL / DISPLAY
  Screen size            1280 x 720   (перший запуск — 960 x 540)
  Screen DPI             240
  Resolution scale       100%

GRAPHICS DRIVER
  Graphics driver        Turnip (Vulkan)
  Якщо чорний екран     Vortek (є в Winlator 11.3)
  Якщо і Vortek чорний  VirGL (працює майже все, але повільно)

DIRECTX
  DX Wrapper             DXVK (CS2 малює через DirectX 11 -> Vulkan)
  DXVK version           збірка всередині Winlator 11.3 (Version Manager уже має 2.x)
  VKD3D                  не потрібен (це для DX12)

ADVANCED
  Box64 preset           Performance
  Якщо падає на старті   Stability
  Box64 version          вбудований у Winlator 11.3
  Environment variables  DXVK_HUD=fps,ram   (на час налаштування; прибери після)

AUDIO
  Driver                 ALSA
  Latency                40 ms  (тріск -> 70 ms)

SHORTCUT CS2 (Shortcuts -> Add)
  Exe                    steam.exe   (запуск Steam у контейнері)
  Після входу в Steam    бібліотека -> Counter-Strike 2 -> Install (67 GB)
  Другий ярлик           cs2.exe -> Params: -novid -console -w 1024 -h 576 -windowed +fps_max 60
  Force Fullscreen       ON
  Virtual Desktop        OFF

ЩО НЕ ЧІПАТИ В ПЕРШИЙ ЗАПУСК
  не міняй Box64 version і DXVK version — спочатку перевір базовий набір.
  Бібліотеки Wine (wine-mono, wine-gecko) Winlator ставить сам.

VAC: офіційний матчмейкінг CS2 (VAC) під Wine/Box64 не проходить перевірку.
Грай офлайн з ботами, на спільнотних серверах без VAC, в aim-практиці.
