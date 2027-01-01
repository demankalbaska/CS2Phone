# CS2Phone

**CS2 на самому Poco F7 — без ПК.** Гра крутиться на залізі телефона: Winlator (Wine + Box64) виконує x86-64 CS2, DXVK перекладає DirectX 11 у Vulkan, Turnip веде це на Adreno 825.

Цей репозиторій — «штучка» навколо цього: Android-застосунок **CS2Phone**, який перевіряє телефон перед матчем, запускає Winlator, тримає поверх гри монітор температури/пам'яті/thermal-статусу і тримає під рукою готові конфіги CS2 (пресет контейнера, параметри запуску, `autoexec.cfg`).

```
┌────────────────────── Poco F7 (Snapdragon 8s Gen 4, 12 ГБ RAM) ──────────────────────┐
│  CS2.exe (x86-64)                                                                    │
│     │  DirectX 11                                                                     │
│     ▼                                                                                 │
│  DXVK  ──►  Vulkan  ──►  Turnip (Mesa)  ──►  Adreno 825                              │
│     ▲                                                                                 │
│  Wine ──► Box64 (x86-64 → ARM64)                                                     │
│  Winlator 11.3 (Android-застосунок, контейнер)                                       │
└───────────────────────────────────────────────────────────────────────────────────────┘
        ▲ запускає / моніторить
  CS2Phone APK: статус · кнопка «Запустити Winlator» · плаваючий монітор · конфіги
```

---

## Що вміє застосунок CS2Phone

| Екран | Що робить |
|---|---|
| Статус (оновлення кожні 2 с) | температура батареї °C, thermal-статус Android (none → shutdown), вільна RAM, вільне місце на диску |
| **▶ Запустити Winlator** | знаходить встановлений Winlator (звичайний, Cmod, Bionic або GameHub) і відкриває його; якщо не знайдено — відкриває сторінку завантаження |
| **Монітор поверх гри** | плаваюча плашка поверх Winlator: `41.2°C  87%+  3.1 GB` / `thermal: light  hr 0.42  free 312 GB`. Перетягується пальцем, тап — згорнути. Працює як foreground service, не вмирає при згортанні CS2Phone |
| Контейнер Winlator | пресет під Poco F7: Turnip, DXVK, Box64 Performance, 1280×720, ALSA 40 ms — кнопка «Скопіювати» |
| Параметри запуску CS2 | `-novid -console -w 1024 -h 576 -windowed +fps_max 60` — копіювати / зберегти в Downloads |
| `autoexec.cfg` | `fps_max 60`, чистий HUD, радар і хрест під маленький екран — копіювати / зберегти в `Downloads/CS2Phone/` |

Застосунок — чистий Android framework (Java, без AndroidX, Gradle і сторонніх бібліотек), ~30 КБ APK, дозволи: overlay, foreground service, notifications, список застосунків.

---

## Швидкий старт

### 1. Поставити Winlator 11.3

APK: [github.com/brunodev85/winlator/releases](https://github.com/brunodev85/winlator/releases/latest) → `Winlator_11.3.apk`.
Дозволь у HyperOS встановлення з невідомих джерел, відкрий Winlator один раз — він розпакує контейнери.

### 2. Поставити CS2Phone APK

Готовий APK лежить у **Releases** репозиторію (`CS2Phone-1.0.0.apk`) або в **Actions → останній запуск → Artifacts**.
Або збери сам: `.\scripts\build-apk.ps1` → `dist\CS2Phone-1.0.0.apk`.

### 3. Створити контейнер

Відкрий CS2Phone → розділ **«Контейнер Winlator — пресет під Poco F7»** → скопіюй.
Winlator → `+` (новий контейнер, назва `CS2`) → встав значення:

- Screen size **1280×720** (перший запуск — 960×540), DPI 240
- Graphics driver **Turnip (Vulkan)**; чорний екран → **Vortek**; і він не завівся → VirGL
- DX Wrapper **DXVK**
- Advanced → Box64 preset **Performance**; краш на старті → **Stability**
- Audio **ALSA**, latency 40 ms

### 4. Поставити Steam і CS2 всередину контейнера

Детально: [docs/03-steam-and-cs2.md](docs/03-steam-and-cs2.md). Коротко:
1. У контейнері `CS2` запусти `SteamSetup.exe` (завантажується з store.steampowered.com у браузері телефона → `Download/`), залогінься (потрібен Steam Guard).
2. Бібліотека → Counter-Strike 2 → Встановити (**67 ГБ**, потрібно ~75 ГБ вільного місця).
3. Перший запуск — довгий: компіляція шейдерів і прогрів DXVK.

### 5. Ярлик CS2 + гра

Winlator → Shortcuts → Add → `cs2.exe` → Params: встав з CS2Phone (`-novid -console -w 1024 -h 576 -windowed +fps_max 60`) → Force Fullscreen ON → Virtual Desktop OFF.

Далі щоразу: **CS2Phone → «Запустити Winlator» → «Монітор поверх гри» → ярлик CS2**.

`autoexec.cfg`: у CS2Phone натисни **«В Downloads»** → файл у `Downloads/CS2Phone/autoexec.cfg` → Winlator-провідником поклади у `...\Counter-Strike Global Offensive\game\csgo\cfg\autoexec.cfg` (шлях у [docs/04-settings-and-tuning.md](docs/04-settings-and-tuning.md)).

---

## Реалістичні очікування на Poco F7

| Параметр | Реальність |
|---|---|
| Роздільна здатність | 960×540 … 1280×720, низькі/середні налаштування |
| Швидкість | орієнтовно **30–60 fps** у бою на 960×540–1024×576; очікуй просідів під дим/коктейлі |
| Час входу в матч | 1–3 хв на прогрів, перший запуск після оновлення — довший |
| **Офіційний матчмейкінг (VAC)** | **не працює** під Wine/Box64: VAC не проходить перевірку. Грай офлайн з бото́м, на спільнотних серверах без VAC, в aim-практиці |
| Керування | тач-контролери Winlator + віртуальна миша; геймпад/мишка по Bluetooth — краще |
| Нагрів | корпус гріється, тримай чохол знятим; «Монітор» покаже thermal-статус |

Це не повноцінна заміна ПК для рейтингу — це CS2, який працює на самому телефоні.

---

## Збірка з вихідників

Потрібно: **JDK 17**, **Android SDK** (`build-tools;35.0.0` + `platforms;android-35`), **Python 3**. Gradle не потрібен — збірка йде напряму інструментами SDK:

```
aapt2 compile → aapt2 link (+ assets з config/) → javac → d8 → merge classes.dex → zipalign → apksigner
```

```powershell
.\scripts\build-apk.ps1
# APK: dist\CS2Phone-1.0.0.apk (підписаний debug-ключем, ставиться на телефон)
```

Скрипт шукає SDK у `ANDROID_HOME`, `ANDROID_SDK_ROOT`, `%LOCALAPPDATA%\Android\Sdk`, `C:\Android\sdk`. JDK — у `JAVA_HOME` або `javac`/`keytool`/`java` з `PATH`. Debug-keystore генерується один раз у `keystore\debug.keystore` (в `.gitignore`).

Linux/CI: `bash scripts/build-apk.sh` — той самий конвеєр (`.github/workflows/android.yml` ставить SDK, збирає APK на кожен push, а на тег `v*` публікує GitHub Release з `CS2Phone-<версія>.apk`).

## Структура

```
CS2Phone/
├─ app/src/main/                     # Android-застосунок (Java, framework-only, без Gradle)
│  ├─ AndroidManifest.xml
│  ├─ java/com/cs2phone/app/
│  │  ├─ MainActivity.java           # статус, запуск Winlator, конфіги, копіювання/збереження
│  │  ├─ DeviceProbe.java            # батарея, thermal, RAM, диск
│  │  └─ OverlayService.java         # плаваючий монітор поверх Winlator
│  └─ res/                           # іконка, тема, кольори
├─ config/                           # єдине джерело конфігів; пакується в APK як assets
│  ├─ winlator-preset.md             # пресет контейнера під Poco F7
│  ├─ launch-args.txt                # один рядок параметрів CS2 для ярлика
│  ├─ launch-options.txt             # розбір параметрів
│  └─ autoexec.cfg                   # налаштування CS2 під телефон
├─ scripts/
│  ├─ build-apk.ps1                  # збірка на Windows
│  ├─ build-apk.sh                   # збірка на Linux/CI
│  └─ merge_dex.py                   # вкладає classes.dex в APK
├─ docs/                             # інструкції українською
├─ .github/workflows/android.yml     # CI: APK на push + Release на тег v*
├─ README.md · LICENSE · .gitignore
```

## Документація

1. [Як воно працює: Box64, Wine, DXVK, Turnip](docs/01-how-it-runs.md)
2. [Встановлення Winlator 11.3 і створення контейнера](docs/02-install-winlator.md)
3. [Steam і CS2 всередині контейнера](docs/03-steam-and-cs2.md)
4. [Налаштування, пресети, розгін fps, autoexec](docs/04-settings-and-tuning.md)
5. [Керування: тач, віртуальна миша, геймпад](docs/05-controls.md)
6. [Застосунок CS2Phone: монітор і конфіги](docs/06-app-guide.md)
7. [Усунення проблем](docs/07-troubleshooting.md)

## Ліцензія

MIT — див. [LICENSE](LICENSE). Counter-Strike, Steam — торгові марки Valve Corporation; Winlator — brunodev85; проєкт не афілійований з Valve чи Winlator.
