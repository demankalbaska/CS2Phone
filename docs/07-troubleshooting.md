# 7. Troubleshooting

## 7.1 Winlator does not start / container fails to create

| Symptom | Cause | Fix |
|---|---|---|
| Winlator crashes at launch | OEM battery manager kills/unstable build | Settings → Apps → Winlator → Battery → "No restrictions"; try Winlator Cmod or Bionic |
| "Error: couldn't extract ..." | Low storage or interrupted download | Check ≥ 85 GB free; re-download APK (sha256 below) |
| Black screen after Run | Graphics driver does not work on this GPU | Edit → Graphics driver → **Vortek** → Save → Run; still black → **VirGL**. On Mali (Dimensity/Exynos) Turnip is not available — use Vortek or VirGL |
| Container dies after 1–2 min | Thermal throttling / memory | Take the case off, close Chrome, check the **Monitor** |
| Winlator runs but is very slow | Software GPU path (VirGL) or weak SoC | Lower resolution to 960×540, Box64 Stability, close background apps |

sha256 `Winlator_11.3.apk`: `5593adf02d807874fed7a734bdc90b9bbbdd85aae1f4403c38369f17799630dc`.

## 7.2 Steam

| Symptom | Fix |
|---|---|
| Steam window is black | Add `-no-cef-sandbox` to the `steam.exe` shortcut params; check DXVK is active |
| Endless "Connecting Steam account" | Close the container completely, restart; check phone clock; disable VPN |
| Steam refuses to install CS2 | Check free space on `C:` in the container; Steam → Settings → Downloads → Storage |
| `steamwebhelper` error | Add `-cef-disable-gpu` to `steam.exe` params |
| Forgot password / Steam Guard | Use backup codes or sign in from another device |

## 7.3 CS2 does not start

| Symptom | Fix |
|---|---|
| Black window, then exits | Launch `cs2.exe` from the shortcut (not from Steam); add `-console -novid`; read the console output |
| Crashes in `CreateDevice` / D3D11 | Change graphics driver: Turnip → Vortek → VirGL; or switch DXVK version |
| `Failed to load steam.dll` | Launch through Steam, or make sure the shortcut points to `game\cs2.exe` inside the game folder |
| Stuck on "Loading resources" | Check internet inside the container; Steam → Library → right-click CS2 → Properties → Verify integrity of game files |
| Exits after 10–20 min | Overheat (watch the Monitor) or Box64: switch Performance → Stability |
| Very slow (10–15 fps) | 1280×720 → 960×540; disable FSR; make sure the game is `-windowed`; close Chrome; on Mali/Dimensity expect lower numbers |
| VAC / "Secure" servers reject | Expected: VAC under Wine/Box64 is unavailable. Play offline / community servers |
| Black or missing textures | Stale DXVK cache: delete `.../steamapps/shadercache` and restart |

## 7.4 Audio

| Symptom | Fix |
|---|---|
| Crackle / stutter | ALSA latency 40 → 70 ms in the container; close background apps |
| No sound at all | Audio driver ALSA/PulseAudio; restart the container; check the device in CS2 Audio settings |
| Sound only in headphones | Switch the output in Winlator Audio or Android |

## 7.5 Controls

| Symptom | Fix |
|---|---|
| Mouse does not move the aim | Input Controls → enable Pointer/Relative Mouse; in CS2 `m_rawinput 1` |
| Cursor leaves the window | Force Fullscreen ON or Capture Mouse in container settings |
| Gamepad not detected | Input Controls → check XInput; connect the gamepad before starting the container |
| Touch buttons cover the HUD | Drag elements in the Input Controls editor or shrink them |

## 7.6 CS2Phone

| Symptom | Fix |
|---|---|
| "Grant Display over other apps" keeps appearing | Settings → Apps → CS2Phone → Display over other apps → ON; return to the app |
| Monitor disappears when switching to Winlator | Settings → Battery → CS2Phone → "No restrictions"; the notification must stay in the shade |
| Button says "Download Winlator" instead of "Launch" | Winlator not installed or package name is unusual; open the releases page, install, restart CS2Phone |
| Tiles show "—" | Battery/sensors have not delivered the first value yet — wait 2 s, restart the app |
| APK won't install | Unknown sources not allowed for Files (HyperOS/MIUI) or APK is unsigned — build/download from Releases |
| Config cards are empty | Built without assets — rebuild with `scripts/build-apk.ps1` (packs `config/`) |

## 7.7 Diagnostics

- Winlator container → Edit → Advanced → enable `WINEDEBUG=+err` (turn off afterwards); logs in the shortcut console.
- `DXVK_HUD=fps,ram` in container Environment variables — DXVK FPS/RAM overlay.
- `CS2Phone` shows temperature/thermal/RAM/disk — if fps drops mid-match, check `Monitor` first: `thermal: severe` means throttling, not a settings issue.
- Verifying CS2 files in Steam is the first thing to do after a crash.
