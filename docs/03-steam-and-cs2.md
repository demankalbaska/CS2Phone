# 3. Steam і CS2 всередині контейнера

Мета: поставити Steam у контейнер `CS2`, залогінитись і встановити Counter-Strike 2 (~67 ГБ) на диск телефона.

## 3.1 Скільки місця треба

| Що | ГБ |
|---|---|
| Steam + Wine-префікс контейнера | ~4 |
| Counter-Strike 2 (Steam завантажує стиснене, розпаковує ~67 ГБ) | ~70 |
| Запас на шейдери, оновлення, снапшоти | ~10 |
| **Разом вільного місця до старту** | **~85 ГБ** |

У Poco F7 528 ГБ — місця вистачає. Перевір у CS2Phone плитку **«ВІЛЬНО НА ДИСКУ»**: має бути ≥ 85 ГБ.

## 3.2 Завантажити SteamSetup.exe

1. У браузері телефона відкрий [store.steampowered.com/about](https://store.steampowered.com/about/) → **Install Steam** → завантажиться `SteamSetup.exe` у `Download/`.
2. У Winlator контейнер `CS2` має бачити `Download`: у контейнері `D:` вказує на теку телефону (див. [02-install-winlator.md](02-install-winlator.md), Drive).

## 3.3 Поставити Steam

1. Winlator → контейнер `CS2` → **Run** (віртуальний стіл).
2. Відкрий **File Manager** → `D:\` → `SteamSetup.exe`.
3. Інсталятор Steam: шлях за замовчуванням `C:\Program Files (x86)\Steam` — так і лиши.
4. Відміть «Run Steam» або запусти `C:\Program Files (x86)\Steam\steam.exe` з ярлика на столі.

### Вхід в акаунт

- Введи логін/пароль у вікні Steam (екранна клавіатура Winlator: іконка клавіатури на панелі збоку/внизу — або під'єднай Bluetooth-клавіатуру, це швидше).
- **Steam Guard** прийде на телефон/пошту — введи код.
- Якщо вхід не проходить через браузерне вікно, обери «Enter code manually».

### Типові проблеми зі Steam під Wine

| Симптом | Що зробити |
|---|---|
| Вікно Steam чорне / не малюється | У ярлику `steam.exe` увімкни параметр `-no-cef-sandbox` або `-cef-disable-gpu`; перевір, що DXVK активний |
| Нескінченне «Connecting Steam account» | Закрий Steam, перезапусти контейнер; перевір системний час телефону |
| Steam оновлюється і падає | У Steam → Settings → Interface вимкни «Enable GPU accelerated rendering in web views» |
| Хочеш Steam у великому вікні | У параметрах ярлика `-w 1024 -h 576 -windowed` |

## 3.4 Встановити Counter-Strike 2

1. Steam → **Library** → **Counter-Strike 2** → **Install**.
2. Диск: `C:` (або інший, де є місце). Довге завантаження: 67 ГБ через Wi-Fi 5/6 займе кілька годин.
3. **Не запускай гру зі Steam першого разу** — спочатку створи окремий ярлик із правильними параметрами (нижче).

Шлях до гри в контейнері:
```
C:\Program Files (x86)\Steam\steamapps\common\Counter-Strike Global Offensive\game\cs2.exe
```
(у старих збірках `csgo.exe`; у поточному CS2 виконуваний файл — `game\cs2.exe`, ярлик роби саме на нього).

## 3.5 Перший запуск CS2

1. Winlator → **Shortcuts** → **Add** → вибери `...\game\cs2.exe`.
2. **Params** (копіюй з CS2Phone, кнопка «Скопіювати»):
   ```
   -novid -console -w 1024 -h 576 -windowed +fps_max 60
   ```
3. **Force Fullscreen**: ON. **Virtual Desktop**: OFF.
4. Запусти ярлик. Перший старт — 1–3 хвилини: Box64 компілює блоки, DXVK створює кеш шейдерів. Екран може кілька разів блимнути чорним — це нормально.
5. У головному меню CS2 зайди в **Settings → Video** і вистав усе на мінімум (див. [04-settings-and-tuning.md](04-settings-and-tuning.md)).

## 3.6 Про VAC і онлайн

- **Офіційний матчмейкінг і Premier (VAC Secure) під Wine/Box64 не працює** — клієнт не проходить атестацію VAC. Спроба обійти — бан акаунта.
- Що працює:
  - **Practice with bots / Offline with bots** — тренування, aim-практика, бот-матчі.
  - **Community servers** без VAC (перевіряй, що в назві сервера немає «VAC»; сервери з `sv_pure 0` зазвичай ок).
  - **Workshop maps** (потрібне завантаження через Steam — працює).
- CS2 може вимагати вхід у Steam навіть для офлайну — залишай Steam залогіненим у контейнері.

## 3.7 Оновлення гри

Коли CS2 оновився, Steam підтягне нову версію в контейнері. Після великого оновлення перший запуск знову довгий (новий кеш шейдерів DXVK). Якщо гра перестала стартувати після оновлення — перевір [07-troubleshooting.md](07-troubleshooting.md).
