# 3. Steam and CS2 inside the container

Goal: install Steam into the `CS2` container, sign in, and install Counter-Strike 2 (~67 GB) on the phone's storage.

## 3.1 Storage needed

| Item | GB |
|---|---|
| Steam + container Wine prefix | ~4 |
| Counter-Strike 2 (compressed download, ~67 GB unpacked) | ~70 |
| Headroom for shaders, updates, snapshots | ~10 |
| **Total free space before starting** | **~85 GB** |

Check the **"FREE STORAGE"** tile in CS2Phone: it should read ≥ 85 GB.

## 3.2 Download SteamSetup.exe

1. In the phone browser open [store.steampowered.com/about](https://store.steampowered.com/about/) → **Install Steam** → saves `SteamSetup.exe` to `Download/`.
2. The `CS2` container must see `Download`: drive `D:` points to a phone folder (see [02-install-winlator.md](02-install-winlator.md), Drive).

## 3.3 Install Steam

1. Winlator → container `CS2` → **Run** (virtual desktop).
2. Open **File Manager** → `D:\` → `SteamSetup.exe`.
3. Steam installer: default path `C:\Program Files (x86)\Steam` — keep it.
4. Tick "Run Steam", or launch `C:\Program Files (x86)\Steam\steam.exe` from the desktop shortcut.

### Signing in

- Type login/password in the Steam window (Winlator on-screen keyboard, or a Bluetooth keyboard — faster).
- **Steam Guard** code arrives on your phone/email — enter it.
- If the login window does not render, choose "Enter code manually".

### Common Steam-under-Wine issues

| Symptom | Fix |
|---|---|
| Steam window is black / not drawing | Add `-no-cef-sandbox` (or `-cef-disable-gpu`) to the `steam.exe` shortcut params; make sure DXVK is active |
| Endless "Connecting Steam account" | Close Steam, restart the container; check phone clock/date |
| Steam updates then crashes | Steam → Settings → Interface → disable "Enable GPU accelerated rendering in web views" |
| Want a bigger Steam window | Shortcut params `-w 1024 -h 576 -windowed` |

## 3.4 Install Counter-Strike 2

1. Steam → **Library** → **Counter-Strike 2** → **Install**.
2. Disk: `C:` (or whichever has room). Downloading 67 GB over Wi-Fi takes hours.
3. **Do not launch the game from Steam the first time** — create a dedicated shortcut with the right arguments first (below).

Game path inside the container:
```
C:\Program Files (x86)\Steam\steamapps\common\Counter-Strike Global Offensive\game\cs2.exe
```
(current CS2 executable is `game\cs2.exe`; older guides say `csgo.exe` — point the shortcut at the actual executable).

## 3.5 First CS2 launch

1. Winlator → **Shortcuts** → **Add** → select `...\game\cs2.exe`.
2. **Params** (copy from CS2Phone, "Copy" button):
   ```
   -novid -console -w 1024 -h 576 -windowed +fps_max 60
   ```
3. **Force Fullscreen**: ON. **Virtual Desktop**: OFF.
4. Launch the shortcut. First start takes 1–3 minutes: Box64 compiles blocks, DXVK builds its shader cache. The screen may flash black a few times — normal.
5. In the CS2 main menu open **Settings → Video** and set everything low (see [04-settings-and-tuning.md](04-settings-and-tuning.md)).

## 3.6 VAC and online play

- **Official matchmaking and Premier (VAC Secure) do not work under Wine/Box64** — the client fails VAC attestation. Do not try to bypass it; that risks an account ban.
- What works:
  - **Practice with bots / Offline with bots** — training, aim practice, bot matches.
  - **Community servers** without VAC (check the server name/tag; `sv_pure 0` servers usually work).
  - **Workshop maps** (requires Steam download — works).
- CS2 may require a Steam login even for offline play — keep Steam signed in inside the container.

## 3.7 Game updates

When CS2 updates, Steam pulls the new build inside the container. After a large update the first launch is slow again (new DXVK shader cache). If the game stops starting after an update — see [07-troubleshooting.md](07-troubleshooting.md).
