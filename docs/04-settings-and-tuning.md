# 4. Налаштування CS2, розгін fps, autoexec

## 4.1 Налаштування відео в CS2 (перший запуск)

Settings → **Video**:

| Параметр | Значення | Чому |
|---|---|---|
| Display Mode | Fullscreen Windowed (або Windowed) | стабільніше у Wine |
| Aspect Ratio | Widescreen 16:9 | |
| Resolution | **960×540** або **1024×576** | головний важіль fps; DXVK малює вчетверо менше пікселів, ніж 1080p |
| Refresh Rate | 60 Hz | стеля Box64+DXVK |
| Boost Player Contrast | Disabled | економить пост-обробку |
| V-Sync | Disabled | менше затримка; розриви можливі, але fps дорожчий |
| NVIDIA Reflex | Disabled | не для Adreno |
| Advanced Video: Global Shadow Quality | **Low** | найважче місце |
| Model / Texture Detail | Low | |
| Texture Filtering | Bilinear | |
| Shader Detail | Low | |
| Particle Detail | Low | |
| Ambient Occlusion | Disabled | |
| High Dynamic Range | Performance / Disabled | |
| FidelityFX Super Resolution | **Disabled** (або Performance, якщо є) | на Adreno краще пряме зниження роздільності |

**Audio**: Settings → Audio → Music volume 0 (менше навантаження на ALSA/Wine).

## 4.2 Пресети fps

### Стабільно (перший тиждень)
- Контейнер: 960×540, Turnip, DXVK, Box64 **Stability** (якщо Performance падає)
- CS2: 960×540, все Low, `fps_max 60`
- Очікування: 25–45 fps

### Баланс
- Контейнер: 1024×576, Turnip, DXVK, Box64 **Performance**
- CS2: 1024×576, Low
- Очікування: 35–55 fps

### Максимум
- Контейнер: 1280×720, Turnip, DXVK, Box64 Performance + кастомні env-змінні (нижче)
- CS2: 1280×720, Low, FSR Performance якщо доступний
- Очікування: 40–60 fps у простих сценах, просід під дим/коктейлі

### Box64 env (Advanced → Environment variables контейнера)
```
BOX64_DYNAREC_BIGBLOCK=2
BOX64_DYNAREC_STRONGMEM=1
BOX64_DYNAREC_SAFEFLAGS=0
BOX64_DYNAREC_FASTNAN=1
BOX64_DYNAREC_FASTROUND=1
```
Якщо падає — прибери `STRONGMEM`/`SAFEFLAGS`, поверни пресет Stability.

## 4.3 Ярлик CS2

Winlator → Shortcuts → твій CS2 → Edit:

| Поле | Значення |
|---|---|
| Params | `-novid -console -w 1024 -h 576 -windowed +fps_max 60` |
| Force Fullscreen | ON |
| Virtual Desktop | OFF |
| Startup Selection | Normal |

Замінюй `1024 576` на `960 540` або `1280 720` під обраний пресет — і тут, і в `autoexec.cfg` (`fps_max` лишай 60).

## 4.4 autoexec.cfg

Файл лежить у репо: `config/autoexec.cfg`. У CS2Phone натисни **«В Downloads»** — з'явиться `Downloads/CS2Phone/autoexec.cfg`. Поклади його в контейнері за шляхом:

```
C:\Program Files (x86)\Steam\steamapps\common\Counter-Strike Global Offensive\game\csgo\cfg\autoexec.cfg
```

(через Winlator File Manager: `D:` = телефон, тому `Download/CS2Phone/autoexec.cfg` → копіювати в `C:\...\game\csgo\cfg\`).

Що всередині:
- `fps_max 60`, `engine_no_focus_sleep 0`, `cl_showfps 1`
- вимкнені телеметрії HUD (менше малювання)
- радар під 6.8" екран
- хрест, що читається після стиснення кадру
- `sensitivity 2.0`, `viewmodel_fov 60`

Запуск autoexec: у CS2 відкрий консоль (`-console` увімкнено) → `exec autoexec`. Щоб виконувався автоматично, додай до параметрів ярлика `+exec autoexec`.

## 4.5 Моніторинг температури і throttling

Android душить частоту CPU при перегріві: thermal-статус `severe` (3) — уже просід fps, `critical` (4) — різке падіння. Застосунок CS2Phone показує:
- **плитки** на головному екрані: температура батареї, thermal, вільна RAM, вільне місце;
- **плаваючий монітор** поверх Winlator: `41.2°C  87%+  3.1 GB` і другий рядок `thermal: light  hr 0.42  free 312 GB`.

Практика:
- Зніми чохол, не тримай телефон під подушкою/ковдрою.
- Не грай під час заряджання на швидкій зарядці — телефон гріється подвійно. Заряджай між матчами до 60–80%.
- Якщо `thermal: severe` тримається — знизь роздільність на щабель (1024×576 → 960×540) або зроби паузу 3–5 хвилин.
- `hr` (thermal headroom) падає до 0 — телефон на межі; `hr` біля 0.4–0.8 — запас ще є.

## 4.6 RAM

CS2 у Wine займає ~4–6 ГБ, Android + Winlator — ~4–5 ГБ. На 12 ГБ влазить, але:
- перед грою закрий Chrome і важкі застосунки (у CS2Phone плитка **ВІЛЬНО RAM** має показувати ≥ 4–5 ГБ);
- у Winlator Advanced можна вимкнути зайві сервіси контейнера, якщо є.
