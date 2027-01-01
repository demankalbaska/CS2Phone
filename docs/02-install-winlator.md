# 2. Встановлення Winlator 11.3 і створення контейнера

## 2.1 Поставити Winlator

1. На телефоні відкрий [github.com/brunodev85/winlator/releases](https://github.com/brunodev85/winlator/releases/latest) → завантаж **`Winlator_11.3.apk`** (≈150 МБ, sha256 `5593adf02d807874fed7a734bdc90b9bbbdd85aae1f4403c38369f17799630dc`).
2. Відкрий APK у «Файли» → дозволь встановлення з цього джерела (HyperOS: *Налаштування → Захист приватності → Встановлення невідомих застосунків → Файли → Дозволити*).
3. Перший запуск: Winlator покаже прогрес розпакування (1–3 хв) → робочий стіл із ярликами «File Manager», «Winlator» і т.д.

Альтернативи, якщо офіційний Winlator 11.3 на Adreno 825 поводиться нестабільно: **Winlator Cmod** (github.com/coffincolors/winlator) або **Winlator Bionic** — у них ті самі налаштування контейнера, назви полів можуть трохи відрізнятися. CS2Phone знаходить будь-який із них автоматично.

## 2.2 Створити контейнер `CS2`

У Winlator: кнопка **`+`** (новий контейнер) → ім'я **`CS2`** → вкладки налаштувань:

### General / Display
| Поле | Значення | Чому |
|---|---|---|
| Screen size | **1280×720** (перший запуск — **960×540**) | 720p — найбільше, що варто пробувати; 540p — запас |
| Screen DPI | 240 | масштаб інтерфейсу Wine, не дрібний і не велетенський |
| Resolution scale | 100% | |

### Graphics driver
| Поле | Значення | Якщо не заводиться |
|---|---|---|
| Graphics driver | **Turnip (Vulkan)** | чорний екран → **Vortek** (Winlator 11.3) → **VirGL** (повільно, але працює) |

### DirectX
| Поле | Значення |
|---|---|
| DX Wrapper | **DXVK** |
| DXVK version | вбудована в 11.3 (2.x) — не чіпай у першому запуску |

VKD3D (для DX12) не потрібен — CS2 на DirectX 11.

### Advanced (Box64)
| Поле | Значення |
|---|---|
| Box64 preset | **Performance** |
| Якщо CS2 падає під час старту | **Stability** (повільніше, але без вильотів) |
| Box64 version | вбудована |
| Environment variables | `DXVK_HUD=fps,ram` — лише щоб бачити лічильник FPS DXVK; прибрати, коли гра стабільна |

Якщо захочеш прописати Box64 вручну (Example environment variables контейнера):
```
BOX64_DYNAREC_BIGBLOCK=2
BOX64_DYNAREC_STRONGMEM=1
BOX64_DYNAREC_SAFEFLAGS=0
BOX64_DYNAREC_FASTNAN=1
BOX64_DYNAREC_FASTROUND=1
```

### Audio
| Поле | Значення |
|---|---|
| Driver | ALSA |
| Latency | 40 ms (тріск/заїкання → 70 ms) |

### Drive
| Поле | Значення |
|---|---|
| Drive `D:` | будь-яка тека в телефоні, напр. `Download` — щоб закидати інсталятори з браузера |

Тисни **Create**. Контейнер збережеться у списку як `CS2`.

## 2.3 Перевірка контейнера

Запусти контейнер (три крапки → Run, або кнопка з ярликом) — має відкритися віртуальний Windows-стіл з іконками This PC, File Manager, Start. Якщо чорний екран — закрий, зайди в Edit → Graphics driver → Vortek → Create/Save → запусти знову.
