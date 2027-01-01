WINLATOR CONTAINER PRESET (generic ARM64 Android phone)
Reference/test device: Redmi Note 13 Pro 5G (Snapdragon 7s Gen 2, Adreno 710, 12 GB RAM, 512 GB storage)

Works on any ARM64 phone with Android 10+ and 8+ GB RAM; GPU family decides the driver path.

New container: Winlator 11.3 (brunodev85) or Winlator Cmod — name it CS2.
Then Winlator -> Containers -> three dots on CS2 -> Edit.

GENERAL / DISPLAY
  Screen size            960 x 540   (first run; 1280 x 720 only if fps allows)
  Screen DPI             240
  Resolution scale       100%

GRAPHICS DRIVER
  Snapdragon / Adreno    Turnip (Vulkan)
    black screen         Vortek (in Winlator 11.3)
    still black          VirGL (almost everything works, but slower)
  MediaTek / Exynos (Mali)
    first try            Vortek if Winlator offers it for your GPU
    otherwise            VirGL (Turnip is Adreno-only)
  Not sure              try each in this order until the desktop appears

DIRECTX
  DX Wrapper             DXVK (CS2 draws DirectX 11 -> Vulkan)
  DXVK version           build inside Winlator 11.3 (Version Manager already has 2.x)
  VKD3D                  not needed (that is for DX12)

ADVANCED
  Box64 preset           Performance
    crashes on start     Stability
  Box64 version          bundled with Winlator 11.3
  Environment variables  DXVK_HUD=fps,ram   (while tuning; remove afterwards)

AUDIO
  Driver                 ALSA
  Latency                40 ms  (crackle -> 70 ms)

SHORTCUT CS2 (Shortcuts -> Add)
  Exe                    steam.exe   (to install Steam inside the container)
  After signing in       Library -> Counter-Strike 2 -> Install (67 GB)
  Second shortcut        cs2.exe -> Params: -novid -console -w 1024 -h 576 -windowed +fps_max 60
  Force Fullscreen       ON
  Virtual Desktop        OFF

DO NOT TOUCH ON FIRST RUN
  Do not change Box64 version or DXVK version — verify the baseline first.
  Wine libraries (wine-mono, wine-gecko) are installed by Winlator itself.

EXPECTATIONS
  Snapdragon 8-series / Adreno flagships: ~30-60 fps at 960x540-1024x576 with low settings.
  Reference Redmi Note 13 Pro 5G (Snapdragon 7s Gen 2 / Adreno 710): lower, often 15-35 fps;
  use 960x540, low settings and measure before pushing resolution up.

VAC: official CS2 matchmaking (VAC) does not pass under Wine/Box64.
Play offline with bots, non-VAC community servers, or aim practice.
