# 4. CS2 settings, fps tuning, autoexec

## 4.1 In-game video settings (first launch)

Settings → **Video**:

| Setting | Value | Why |
|---|---|---|
| Display Mode | Fullscreen Windowed (or Windowed) | more stable under Wine |
| Aspect Ratio | Widescreen 16:9 | |
| Resolution | **960×540** first, **1024×576** if fps holds | the main fps lever; DXVK draws 4× fewer pixels than 1080p |
| Refresh Rate | 60 Hz | Box64 + DXVK ceiling |
| Boost Player Contrast | Disabled | saves post-processing |
| V-Sync | Disabled | lower latency; screen tearing is possible but fps is worth more |
| NVIDIA Reflex | Disabled | not for mobile GPUs |
| Advanced: Global Shadow Quality | **Low** | heaviest setting |
| Model / Texture Detail | Low | |
| Texture Filtering | Bilinear | |
| Shader Detail | Low | |
| Particle Detail | Low | |
| Ambient Occlusion | Disabled | |
| High Dynamic Range | Performance / Disabled | |
| FidelityFX Super Resolution | **Disabled** (or Performance if available) | on mobile GPUs direct resolution scaling is usually better |

**Audio**: Settings → Audio → Music volume 0 (less ALSA/Wine audio work).

## 4.2 FPS presets

### Stable (first week)
- Container: 960×540, DXVK, Box64 **Stability** if Performance crashes
- CS2: 960×540, everything Low, `fps_max 60`
- Expected: 15–45 fps depending on SoC (mid-range Adreno 710 / Snapdragon 7s Gen 2 on the lower end, flagship Adreno 8-series higher)

### Balanced
- Container: 1024×576, DXVK, Box64 **Performance**
- CS2: 1024×576, Low
- Expected: 25–55 fps

### Maximum (flagship Snapdragon/Adreno)
- Container: 1280×720, Turnip, DXVK, Box64 Performance + custom env below
- CS2: 1280×720, Low, FSR Performance if available
- Expected: 40–60 fps in simple scenes, dips under smoke/Molotov

### Box64 env (container Advanced → Environment variables)
```
BOX64_DYNAREC_BIGBLOCK=2
BOX64_DYNAREC_STRONGMEM=1
BOX64_DYNAREC_SAFEFLAGS=0
BOX64_DYNAREC_FASTNAN=1
BOX64_DYNAREC_FASTROUND=1
```
Crashes? Remove `STRONGMEM`/`SAFEFLAGS` and switch to Stability.

## 4.3 CS2 shortcut

Winlator → Shortcuts → your CS2 shortcut → Edit:

| Field | Value |
|---|---|
| Params | `-novid -console -w 1024 -h 576 -windowed +fps_max 60` |
| Force Fullscreen | ON |
| Virtual Desktop | OFF |

Change `1024 576` to `960 540` or `1280 720` for your preset — both here and in `autoexec.cfg` (`fps_max` stays 60).

## 4.4 autoexec.cfg

Source file: `config/autoexec.cfg`. In CS2Phone tap **"To Downloads"** → `Downloads/CS2Phone/autoexec.cfg`. Copy it inside the container to:

```
C:\Program Files (x86)\Steam\steamapps\common\Counter-Strike Global Offensive\game\csgo\cfg\autoexec.cfg
```

(Winlator File Manager: `D:` is the phone, so `Download/CS2Phone/autoexec.cfg` → copy into `C:\...\game\csgo\cfg\`).

Contents:
- `fps_max 60`, `engine_no_focus_sleep 0`, `cl_showfps 1`
- HUD telemetry off (less per-frame drawing)
- radar sized for a ~6.7" screen
- crosshair that stays readable after stream compression
- `sensitivity 2.0`, `viewmodel_fov 60`

Run it in-game: open the console (`-console` enabled) → `exec autoexec`. To load automatically, add `+exec autoexec` to the shortcut params.

## 4.5 Temperature and throttling

Android throttles CPU clocks when the phone overheats: thermal status `severe` (3) already means fps drops, `critical` (4) is a hard drop. CS2Phone shows:
- **tiles** on the main screen: battery temperature, thermal, free RAM, free storage;
- **floating monitor** over Winlator: `41.2°C  87%+  3.1 GB` and a second line `thermal: light  hr 0.42  free 312 GB`.

Practical rules:
- Take the case off; do not play under a pillow or blanket.
- Do not play while fast-charging — the phone heats twice as fast. Charge between matches to 60–80%.
- If `thermal: severe` persists, drop one resolution step (1024×576 → 960×540) or take a 3–5 minute break.
- `hr` (thermal headroom): 1.0 is cool, approaching 0 means throttling is imminent.

## 4.6 RAM

CS2 under Wine uses ~4–6 GB; Android + Winlator ~4–5 GB. 12 GB is comfortable, 8 GB is tight:
- close Chrome and heavy apps before playing (CS2Phone **FREE RAM** ≥ 4–5 GB on 12 GB phones, as much as possible on 8 GB phones);
- in Winlator Advanced disable unneeded container services if available.
