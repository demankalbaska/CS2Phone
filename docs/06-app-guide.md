# 6. The CS2Phone app: monitor and configs

CS2Phone is a small Android app (Java, framework-only, ~30 KB) that keeps everything around CS2 on a phone within reach.

## 6.1 Installation

- Ready APK — in the repository **Releases** (`CS2Phone-1.1.1.apk`).
- Or build it yourself: see [README](../README.md) → "Building from source".
- Open the APK in Files → allow installs from unknown sources (HyperOS/MIUI: *Settings → Privacy protection → Special permissions → Install unknown apps*).

Requested permissions:
| Permission | Purpose |
|---|---|
| `QUERY_ALL_PACKAGES` | find the installed Winlator (Cmod, Bionic, GameHub) |
| `SYSTEM_ALERT_WINDOW` | floating monitor over the game |
| `FOREGROUND_SERVICE` / `SPECIAL_USE` | monitor survives when CS2Phone is backgrounded |
| `POST_NOTIFICATIONS` | foreground-service notification (Android 13+) |

## 6.2 Main screen

```
CS2Phone
Redmi Note 13 Pro 5G · Android 14 · 12.0 GB RAM
┌──────────────┬──────────────┐
│ BATTERY      │ THERMAL      │
│ 38.5 °C +    │ none         │
├──────────────┼──────────────┤
│ FREE RAM     │ FREE STORAGE │
│ 7.2 GB       │ 312 GB       │
└──────────────┴──────────────┘
[ ▶ Launch Winlator ]
[ Monitor over game ]
...
```

- Refreshes every 2 s while the screen is active.
- **THERMAL** colors: green (`none`/`light`), orange (`severe`, 3), red (`critical`, 4+).
- The launch button finds the installed Winlator automatically (`com.winlator`, `com.winlator.cmod`, `com.winlator.bionic`, `com.gamehub`, or any package containing `winlator`/`gamehub`). If none is found it opens the Winlator releases page.

## 6.3 Floating monitor

Button **"Monitor over game"**:
1. The first time, the app asks for the **"Display over other apps"** permission → enable it → return → tap again.
2. A chip appears:

```
41.2°C  87%+  3.1 GB
thermal: light  hr 0.42  free 312 GB
```

- **Drag** — press and drag with a finger anywhere on screen.
- **Tap** (without dragging) — collapse/expand the second line.
- Survives backgrounding CS2Phone and switching to Winlator. A persistent "CS2Phone · Monitor" notification stays in the shade.
- The main-screen button changes to **"Stop monitor"** while the service runs.
- Second-line colors: grey — all fine, orange — `severe`, red — `critical`/`emergency`.

Reading it:
- `hr` (thermal headroom, API 30+): 1.0 is a cool phone, < 0.3 means throttling is about to start.
- `87%+` — charging; consider unplugging (extra heat) if fps drops.
- `3.1 GB` — free RAM; under 2 GB close background apps, CS2 may be killed.

## 6.4 Config cards on the main screen

Three cards, showing the contents of the `config/` files from the repository (bundled into the APK as assets):

1. **WINLATOR CONTAINER — PRESET** (`winlator-preset.md`) — "Copy".
2. **CS2 LAUNCH OPTIONS (SHORTCUT)** (`launch-options.txt` + the line `-novid -console -w 1024 -h 576 -windowed +fps_max 60`) — "Copy" / "Save" → `Downloads/CS2Phone/cs2-launch-args.txt`.
3. **autoexec.cfg** — "Copy" / "To Downloads" → `Downloads/CS2Phone/autoexec.cfg`.

- "Copy" puts the text on the clipboard → paste in Winlator (long-press → Paste).
- "Save" / "To Downloads" writes a file via MediaStore into `Downloads/CS2Phone/` — no storage permission needed.
- Card text is selectable with a finger (long-press to select parts manually).

## 6.5 Building from source

Requirements: JDK 17 + Android SDK build-tools 35.0.0 + platform android-35 (or just `android.jar`), Python 3. No Gradle — plain `aapt2` / `javac` / `d8` / `apksigner`.

```powershell
.\scripts\build-apk.ps1
# → dist\CS2Phone-1.1.1.apk
```

The script looks for the SDK in `%ANDROID_HOME%`, `%ANDROID_SDK_ROOT%`, `%LOCALAPPDATA%\Android\Sdk`, `C:\Android\sdk`; JDK from `JAVA_HOME` or PATH. CI does the same on Linux via `scripts/build-apk.sh`.
