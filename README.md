# CS2Phone

**Counter-Strike 2 on the phone itself — no PC, no streaming.** Winlator (Wine + Box64) runs x86-64 CS2 on the phone's own ARM64 chip, DXVK translates DirectX 11 to Vulkan, and the graphics driver talks to the phone's GPU.

This repo is the toolkit around that: the **CS2Phone** Android app, which checks the phone before a match, launches Winlator, keeps a floating temperature/memory/thermal monitor on top of the game, and bundles ready-to-paste CS2 configs (container preset, launch options, `autoexec.cfg`).

```
┌────────────────────── Android phone (ARM64, 8+ GB RAM) ─────────────────────────────┐
│  cs2.exe (x86-64)                                                                    │
│     │  DirectX 11                                                                     │
│     ▼                                                                                 │
│  DXVK  ──►  Vulkan  ──►  GPU driver (Turnip on Adreno, Vortek/VirGL on other GPUs)  │
│     ▲                                                                                 │
│  Wine ──► Box64 (x86-64 → ARM64)                                                     │
│  Winlator 11.3 (Android app, container)                                              │
└───────────────────────────────────────────────────────────────────────────────────────┘
        ▲ launches / monitors
  CS2Phone APK: status tiles · "Launch Winlator" button · floating monitor · configs
```

**Works on any reasonably modern ARM64 Android phone** (Android 10+, 8+ GB RAM recommended, ~85 GB free storage). It is not tied to one model. The current reference/test device is a **Redmi Note 13 Pro 5G** (Qualcomm Snapdragon 7s Gen 2, Adreno 710, 12 GB RAM / 512 GB storage). It is a Snapdragon/Adreno device, so it uses the same Turnip graphics path as 8-series flagships; 7-series mid-range silicon simply delivers lower frame rates than flagship chips.

---

## What the CS2Phone app does

| Screen | What it does |
|---|---|
| Status (refreshes every 2 s) | battery temperature °C, Android thermal status (none → shutdown), free RAM, free storage |
| **▶ Launch Winlator** | finds whichever Winlator build is installed (official, Cmod, Bionic, GameHub) and opens it; if none is found, opens the download page |
| **Monitor over game** | floating chip drawn over Winlator: `41.2°C  87%+  3.1 GB` / `thermal: light  hr 0.42  free 312 GB`. Drag to move, tap to collapse. Runs as a foreground service, survives switching away from CS2Phone |
| Winlator container | clean preset: graphics driver choices per GPU, DXVK, Box64 preset, 960×540/1280×720, ALSA — **Copy** button |
| CS2 launch options | `-novid -console -w 1024 -h 576 -windowed +fps_max 60` — copy or save to Downloads |
| `autoexec.cfg` | `fps_max 60`, clean HUD, radar and crosshair sized for a phone screen — copy or save to `Downloads/CS2Phone/` |

The app is pure Android framework (Java, no AndroidX, no Gradle, no third-party libraries), ~30 KB APK. Permissions: overlay, foreground service, notifications, package list (to find Winlator).

---

## Quick start

### 1. Install Winlator 11.3

APK: [github.com/brunodev85/winlator/releases](https://github.com/brunodev85/winlator/releases/latest) → `Winlator_11.3.apk`.
Allow installing from unknown sources (HyperOS/MIUI: *Settings → Privacy protection → Special permissions → Install unknown apps*), open Winlator once — it unpacks its container assets.

If official Winlator 11.3 is unstable on your GPU, try **Winlator Cmod** (github.com/coffincolors/winlator) or **Winlator Bionic** — CS2Phone detects those too.

### 2. Install the CS2Phone APK

Grab `CS2Phone-1.1.1.apk` from **Releases**, or from **Actions → latest run → Artifacts**.
Or build it yourself: `.\scripts\build-apk.ps1` → `dist\CS2Phone-1.1.1.apk`.

### 3. Create a container

Open CS2Phone → section **"WINLATOR CONTAINER — PRESET"** → **Copy**.
Winlator → `+` (new container, name it `CS2`) → paste values:

- Screen size **960×540** for the first try (1280×720 later if it holds), DPI 240
- Graphics driver: **Adreno/Snapdragon** → **Turnip (Vulkan)**; black screen → **Vortek** → **VirGL**.
  **MediaTek/Exynos (Mali)** → start with **Vortek** if Winlator lists it for your GPU, otherwise **VirGL**; Turnip is Adreno-only
- DX Wrapper **DXVK** (falls back to Gladio/WineD3D only if DXVK cannot start — expect much lower fps)
- Advanced → Box64 preset **Performance**; crashes on start → **Stability**
- Audio **ALSA**, latency 40 ms

### 4. Install Steam and CS2 inside the container

Full walkthrough: [docs/03-steam-and-cs2.md](docs/03-steam-and-cs2.md). Short version:
1. Inside the `CS2` container run `SteamSetup.exe` (download it in the phone browser → `Download/`), sign in (Steam Guard required).
2. Library → Counter-Strike 2 → Install (**67 GB**; keep ~85 GB free).
3. First launch is slow: shader compilation and DXVK warm-up.

### 5. CS2 shortcut and play

Winlator → Shortcuts → Add → `cs2.exe` → Params: paste from CS2Phone (`-novid -console -w 1024 -h 576 -windowed +fps_max 60`) → Force Fullscreen ON → Virtual Desktop OFF.

Every session after that: **CS2Phone → Launch Winlator → Monitor over game → CS2 shortcut**.

`autoexec.cfg`: tap **"To Downloads"** in CS2Phone → file lands in `Downloads/CS2Phone/autoexec.cfg` → copy it in Winlator's file manager to `...\Counter-Strike Global Offensive\game\csgo\cfg\autoexec.cfg` (paths in [docs/04-settings-and-tuning.md](docs/04-settings-and-tuning.md)).

---

## Realistic expectations

| Item | Reality |
|---|---|
| Resolution | 960×540 … 1024×576 is the sweet spot; 1280×720 only on strong GPUs/CPU presets |
| Speed | flagship Snapdragon 8-series/Adreno: roughly **30–60 fps** in combat at 960×540–1024×576 (dips under smoke/Molotov); mid-range chips such as Snapdragon 7s Gen 2 / Adreno 710 (the reference Redmi Note 13 Pro 5G): expect lower, often **15–35 fps** at 960×540 — tune settings per [docs/04-settings-and-tuning.md](docs/04-settings-and-tuning.md) |
| Match join time | 1–3 min warm-up; first launch after a game update is longer |
| **Official matchmaking (VAC)** | **does not work** under Wine/Box64: VAC attestation fails. Play offline with bots, non-VAC community servers, aim practice |
| Controls | Winlator touch layouts / virtual mouse; a Bluetooth or USB gamepad/mouse+keyboard is much better |
| Heat | the phone gets warm; take the case off, watch `Monitor` thermal status |
| Storage | ~85 GB free before starting (CS2 ~67 GB + Steam prefix + shader cache) |

This is not a full replacement for a gaming PC for ranked play — it is CS2 running on the phone itself.

---

## Building from source

Requirements: **JDK 17**, **Android SDK** (`build-tools;35.0.0` + `platforms;android-35`), **Python 3**. No Gradle — the build calls SDK tools directly:

```
aapt2 compile → aapt2 link (+ config/ as assets) → javac → d8 → merge classes.dex → zipalign → apksigner
```

```powershell
.\scripts\build-apk.ps1
# APK: dist\CS2Phone-1.1.1.apk (debug-signed, installable on the phone)
```

The script looks for the SDK in `ANDROID_HOME`, `ANDROID_SDK_ROOT`, `%LOCALAPPDATA%\Android\Sdk`, `C:\Android\sdk`. JDK is taken from `JAVA_HOME` or `javac`/`keytool`/`java` on `PATH`. A debug keystore is generated once at `keystore\debug.keystore` (gitignored).

Linux/CI: `bash scripts/build-apk.sh` — same pipeline; `.github/workflows/android.yml` installs the SDK, builds an APK on every push, and on a `v*` tag publishes a GitHub Release with `CS2Phone-<version>.apk`.

## Repository layout

```
CS2Phone/
├─ app/src/main/                     # Android app (Java, framework-only, no Gradle)
│  ├─ AndroidManifest.xml
│  ├─ java/com/cs2phone/app/
│  │  ├─ MainActivity.java           # status tiles, launch Winlator, configs, copy/save
│  │  ├─ DeviceProbe.java            # battery, thermal, RAM, storage
│  │  └─ OverlayService.java         # floating monitor over Winlator
│  └─ res/                           # icon, theme, colors
├─ config/                           # single source of configs; packed into the APK as assets
│  ├─ winlator-preset.md             # container preset by GPU family
│  ├─ launch-args.txt                # one-line CS2 shortcut params
│  ├─ launch-options.txt             # explanation of each param
│  └─ autoexec.cfg                   # CS2 settings for a phone screen
├─ scripts/
│  ├─ build-apk.ps1                  # Windows build
│  ├─ build-apk.sh                   # Linux/CI build
│  └─ merge_dex.py                   # packs classes.dex into the APK
├─ docs/                             # English guides
├─ .github/workflows/android.yml     # CI: APK on push + Release on tag v*
├─ README.md · LICENSE · .gitignore
```

## Documentation

1. [How it runs: Box64, Wine, DXVK, Vulkan/Turnip/VirGL](docs/01-how-it-runs.md)
2. [Installing Winlator 11.3 and creating a container](docs/02-install-winlator.md)
3. [Steam and CS2 inside the container](docs/03-steam-and-cs2.md)
4. [Video settings, fps tuning, autoexec](docs/04-settings-and-tuning.md)
5. [Controls: touch, virtual mouse, gamepad](docs/05-controls.md)
6. [The CS2Phone app: monitor and configs](docs/06-app-guide.md)
7. [Troubleshooting](docs/07-troubleshooting.md)

## License

MIT — see [LICENSE](LICENSE). Counter-Strike and Steam are trademarks of Valve Corporation; Winlator is by brunodev85; this project is not affiliated with Valve or Winlator.
