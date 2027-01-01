# 2. Installing Winlator 11.3 and creating a container

## 2.1 Install Winlator

1. On the phone open [github.com/brunodev85/winlator/releases](https://github.com/brunodev85/winlator/releases/latest) → download **`Winlator_11.3.apk`** (≈150 MB, sha256 `5593adf02d807874fed7a734bdc90b9bbbdd85aae1f4403c38369f17799630dc`).
2. Open the APK in Files → allow installs from this source (HyperOS/MIUI: *Settings → Privacy protection → Special permissions → Install unknown apps → Files → Allow*; stock Android: *Settings → Apps → Special app access → Install unknown apps*).
3. First launch: Winlator unpacks its assets (1–3 min) → desktop with shortcuts such as File Manager.

If official Winlator 11.3 is unstable on your phone, try **Winlator Cmod** (github.com/coffincolors/winlator) or **Winlator Bionic** — same container settings, field names may differ slightly. CS2Phone finds any of them automatically.

## 2.2 Create the `CS2` container

In Winlator: **`+`** (new container) → name **`CS2`** → settings tabs:

### General / Display
| Field | Value | Why |
|---|---|---|
| Screen size | **960×540** first (later 1280×720 if fps holds) | the single biggest performance lever |
| Screen DPI | 240 | Wine UI scale |
| Resolution scale | 100% | |

### Graphics driver
| GPU family | First choice | Fallbacks |
|---|---|---|
| Snapdragon / Adreno | **Turnip (Vulkan)** | **Vortek** → **VirGL** |
| MediaTek Dimensity / Exynos (Mali) | **Vortek** if listed for your GPU | **VirGL** (Turnip is Adreno-only) |
| Unknown | Try **Vortek**, then **Turnip**, then **VirGL** | pick the first that reaches the desktop |

### DirectX
| Field | Value |
|---|---|
| DX Wrapper | **DXVK** |
| DXVK version | bundled with 11.3 (2.x) — do not change on first run |

VKD3D (DX12) is not needed — CS2 uses DirectX 11. If the container cannot start with DXVK on a Mali GPU, test Gladio only to confirm the container works; CS2 will be very slow there.

### Advanced (Box64)
| Field | Value |
|---|---|
| Box64 preset | **Performance** |
| If CS2 crashes during start | **Stability** (slower, no crashes) |
| Box64 version | bundled |
| Environment variables | `DXVK_HUD=fps,ram` — only to see the DXVK FPS counter; remove once stable |

Optional manual Box64 env for the container:
```
BOX64_DYNAREC_BIGBLOCK=2
BOX64_DYNAREC_STRONGMEM=1
BOX64_DYNAREC_SAFEFLAGS=0
BOX64_DYNAREC_FASTNAN=1
BOX64_DYNAREC_FASTROUND=1
```
If it crashes, drop `STRONGMEM`/`SAFEFLAGS` and use the Stability preset.

### Audio
| Field | Value |
|---|---|
| Driver | ALSA |
| Latency | 40 ms (crackle/stutter → 70 ms) |

### Drive
| Field | Value |
|---|---|
| Drive `D:` | any phone folder, e.g. `Download` — lets you reach installers downloaded in the browser |

Press **Create**. The container appears in the list as `CS2`.

## 2.3 Verify the container

Run the container (three dots → Run). You should see a virtual Windows desktop with This PC, File Manager, Start. Black screen → close it, Edit → Graphics driver → Vortek → Save → run again. Still black → VirGL.
