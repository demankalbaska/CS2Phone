# 1. How it runs: Box64, Wine, DXVK, Vulkan

## 1.1 Why CS2 does not run as-is

CS2 is a Windows x86-64 program using DirectX 11. An Android phone is ARM64 with a mobile GPU under Vulkan (Adreno on Snapdragon, Mali on MediaTek/Exynos, Xclipse on Exynos). Three translators bridge the gap:

```
cs2.exe (x86-64, DirectX 11)
   │
   ├─ Wine  ──────────► fakes Windows APIs (files, registry, windows, threads)
   │     └─ Box64 ────► translates x86-64 instructions to ARM64 at runtime (JIT)
   │
   └─ DXVK ───────────► translates Direct3D 11 calls to Vulkan
         └─ driver ───► Turnip (Adreno) / Vortek or VirGL (other GPUs) / vendor Vulkan
```

- **Winlator** — the Android app that packages all of this into a *container* (Wine prefix + settings). Inside the container there is a normal `C:\`, `Program Files`, registry.
- **Box64** — x86-64 → ARM64 JIT. It knows nothing about CS2, it just executes instructions. Heavy loops lose 3–10× performance — that is why 960×540 on a phone can look like 1080p on a PC, and why 60 fps is the ceiling.
- **DXVK** — `d3d11.dll` / `dxgi.dll` replacements. CS2 draws DirectX 11 → DXVK → Vulkan commands.
- **Graphics drivers in Winlator 11.3**:
  - **Turnip** — Mesa's open-source Vulkan driver for **Adreno** (Snapdragon). Not for Mali.
  - **Vortek** — Winlator 11's own Vulkan layer; the alternative to Turnip when Turnip fails to render.
  - **VirGL** — virtualized OpenGL; works almost everywhere, but is slower.
  - **Gladio** — simplified Direct3D layer mainly for older games; CS2 on it is very slow.

## 1.2 What this means for CS2 on a phone

| Fact | Consequence |
|---|---|
| Box64 translates every x86-64 instruction | CPU-heavy parts of CS2 (smoke physics, bot logic, hit registration) are the main bottleneck, not the GPU |
| DXVK + Vulkan on a mobile GPU | 960×540–1024×576 low settings is the comfort zone; 1080p is not worth trying |
| Mid-range vs flagship SoC | Adreno 710 (Snapdragon 7s Gen 2) is a mid-range GPU: same Turnip driver path as flagship Adreno, lower clocks and fewer cores → lower fps |
| GPU family matters | Adreno has Turnip; Mali relies on Vortek/VirGL and is usually slower — set expectations accordingly |
| VAC is a kernel/signed client environment | attestation fails under Wine → official matchmaking is unavailable |
| Heat | 10–15 minutes of play warms the phone; Android thermal throttling lowers clocks — the CS2Phone monitor shows this live |
| RAM | CS2 under Wine uses ~4–6 GB; 8 GB phones are tight, 12 GB is comfortable. Close Chrome and heavy apps before playing |

## 1.3 Device baseline

The app and guides are written for **any ARM64 Android phone (Android 10+, 8+ GB RAM, ~85 GB free storage)**. The reference test device is a **Redmi Note 13 Pro 5G** (Qualcomm Snapdragon 7s Gen 2, Adreno 710, 12 GB RAM / 512 GB storage, Android 14/HyperOS). It is a Snapdragon/Adreno device like the 8-series flagships, so it follows the Turnip path; the difference is raw performance — a 7-series mid-range chip delivers lower frame rates in CS2 than a flagship.

## 1.4 What Winlator 11.3 adds over older builds

- **Vortek** and **Gladio** fallback graphics/DirectX layers, improved Turnip.
- **Native screen size** option for containers.
- Fixed Bluetooth audio latency, `install Box64 from file`, more stable DXVK swapchain.
- Shortcuts with custom launch arguments (what CS2 needs).
