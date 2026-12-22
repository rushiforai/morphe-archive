# 0.7.16 SwiftKey 9.13.21.4 (2026-12-21, локальная сборка на проверку владельцу — не опубликована)

- **Kirhe только парными раскладками**: убраны одиночные `Kirhe (RU)`, `Kirhe RU (стрелки)`, `Kirhe (EN)` и `Kirhe EN (arrows)`, из-за которых нижний ряд «прыгал» при переключении `En`/`Ru`. Остались две пары: обычная `Kirhe (RU+EN)` + `Kirhe (EN+RU)` и со стрелками `Kirhe RU+EN (стрелки)` + `Kirhe EN+RU (arrows)`. Всего кастомных раскладок: **25** (15 русских + 10 английских).

# 0.7.15 SwiftKey 9.13.21.4 (2026-12-21)

- **Кнопка `En` / `Ru` в раскладках `Kirhe`**: исправлено переключение языка в 4 раскладках (`Kirhe (RU+EN)`, `Kirhe RU+EN (стрелки)`, `Kirhe (EN+RU)`, `Kirhe EN+RU (стрелки)`). Ранее кнопка была привязана к пустому обработчику `Loc0/b1;->w` (no-op); теперь вызывает нативное действие `LANGUAGE_NEXT` (`-3`).
- **Уменьшенные цифры `0–9`**: после группового расчёта размеров `Ls70/x;->t(...)` цифры `0–9` аккуратно масштабируются коэффициентом `0.78` через `Lvc0/k;->g(...)` (работает и с водяными знаками подсказок, и без них). Соседняя клавиша `-` в `Kirhe` остаётся в общей группе `Lsd0/h` и сохраняет нормальный размер.
- **Новый патч «Исправление пробелов тире и дефиса»** (`PunctuationSpacingPatch`, включён по умолчанию): обновляет `res/raw/punctuation_default.json` (а также `extra-symbols.zip`) так, что дефис `-` приклеивается к словам без пробелов (удаляя автопробел через `BACKSPACE`), а длинное `—` и среднее `–` тире окружаются одиночным пробелом с обеих сторон без двойного пробела.
- Всего публичных патчей в бандле: **25** (10 включены по умолчанию).
- Все 24/24 (`standalone`) и 25/25 (`clone`) патчей прошли `--validate --bytecode-mode FULL` на `SwiftKey 9.13.21.4` (`80.3 МБ` каждый, `arm64-v8a`, без Whisper, `fx_*` и `resources.arsc` `STORED`); поведение проверено вживую на эмуляторе MuMu (Android 15).

# 0.7.14 SwiftKey 9.13.21.4 & Beta 9.13.22.5 (2026-12-18)

- Удалён легаси-мод **«Цифровая панель 123 (типографика, ударение, BB-коды)»** (`ChykSymbolsPatch`, `ChykSymbolsRuntime`, `chyk-symbols.zip` и тумблер в «Настройки мода»): в бандле осталось 24 публичных патча, возвращена чистая работа штатных вариантов панели `123` (Вверху / Слева / Справа) без конфликта с кастомными раскладками.

# 0.7.11-beta.1 SwiftKey Beta 9.13.22.5 (2026-12-18, ветка `beta`)

- Адаптированы все 25 патчей под **Microsoft SwiftKey Beta 9.13.22.5** (`com.touchtype.swiftkey.beta`) в отдельной ветке `beta` и опубликован пререлиз `v0.7.11-beta.1` с отдельным удалённым источником Morphe (`beta/patches-bundle.json`).
- На Redmi Note 7 проверены русский интерфейс, свайп по пробелу, «Звук и вибрация», все экраны модов и живая диктовка на обоих движках (ONNX v4 и GGUF) и в обоих режимах (Стриминг и После остановки); `logcat` чист.
- Рефакторинг репозитория: служебные документы (`POST.md`, `RELEASE.md`, `VALIDATION.md`) перенесены в `docs/`, проверочные `.java`-скрипты — в `scripts/verify/`, удалены устаревшие доки апстрима (`ARABIC_LAYOUT.md`, `UPSTREAM_README.md`), в `README.md` и `THIRD_PARTY_NOTICES.md` добавлено явное авторство моделей `GigaAM v4 (ONNX)` (`Dmitriy-yiu`) и `GigaAM-Dev (GGUF)` (`alesha-pro`).

# 0.7.11 SwiftKey 9.13.21.4 (2026-12-18)

- Исправлен патч **«English (US) по умолчанию»** (`DefaultLanguagesPatch`): убрана принудительная вставка штатной русской раскладки `RUSSIAN_WIN`, из-за которой при выборе любой кастомной или компактной русской раскладки (`Kirhe`, `Jazzuri`, `Kureichyk` и др.) в свайп по пробелу насильно добавлялась лишняя третья раскладка.
- Все 25 патчей прошли `--validate` в Morphe CLI; на Redmi Note 7 проверен свайп по пробелу с кастомными раскладками (лишняя `RUSSIAN_WIN` исчезла), раздел «Звук и вибрация» и чистота `logcat`.

# 0.7.10 SwiftKey 9.13.21.4 (2026-12-17)

- Обновлены метаданные манифеста `.mpp` для Morphe Manager:
  - **Name:** `SwiftKey GigaAM Offline Voice & Mods`
  - **Author:** `ElectroUndead (based on M1zir, gusruben, Tanh, kureichyk)`
  - **Description:** актуальное описание всех возможностей бандла (GigaAM ONNX/GGUF/Ukrainian, 29 раскладок, 67 тем, панель 123 с BB-кодами, звук iOS).
- Актуализированы ссылки, версии и инструкция подключения удалённого источника Morphe (`raw`-URL на `patches-bundle.json`) в `README.md`.
- Все 25 патчей прошли `--validate` в Morphe CLI.

# 0.7.9 SwiftKey 9.13.21.4 (2026-12-17)

- В патч **«Дополнительные темы клавиатуры»** (`ExtraThemesPatch`) добавлена новая плотная чёрная глянцевая тема **`Black Glossy Tight`** (почти нулевой зазор между клавишами, серебристый верхний блик, тонкая светлая обводка, чёрный фон) — всего **67 дополнительных тем** (90 в `themelist.json`). Тема размещена в самом начале списка **Темы → Ваши** сразу после `Fluent Adaptive`.
- Все 25 патчей прошли `--validate` в Morphe CLI; на Redmi Note 7 проверены живая отрисовка **`Black Glossy Tight`** и стабильность работы без ошибок в `logcat`.

# 0.7.8 SwiftKey 9.13.21.4 (2026-12-17)

- В патче **«Голосовой ввод GigaAM v4 без сети»** (`GigaAmVoiceInputPatch`) автоматически вырезается стоковая 153 МБ модель Whisper Microsoft (`assets/ggml-small-q4_1.bin`), которая не используется при работе GigaAM — размер пропатченного APK уменьшился вдвое (~с 278 МБ до ~134 МБ).
- Предыдущая ветка под SwiftKey 9.13.19.3 (`v0.6.0`, 21 патч) вынесена в ветку `legacy/swiftkey-9.13.19.3`.
- Все 25 патчей прошли `--validate` в Morphe CLI; на Redmi Note 7 проверена живая работа клавиатуры, диктовки GigaAM и раздела «Звук и вибрация» без ошибок в `logcat`.

# 0.7.7 SwiftKey 9.13.21.4 (2026-12-17)

- Добавлен опциональный патч **«Цифровая панель 123 (типографика, ударение, BB-коды)»** (`ChykSymbolsPatch`) с живым тумблером в **«Настройки мода»** (выключен по умолчанию — не меняет штатную панель `123`, пока пользователь сам не включит):
  - Цифровая панель `123` (как для режима «Цифровой блок» с цифрами по центру, так и для «Вверху (ряд цифр)»): кнопка **неразрывного пробела** (узкий ` ` по нажатию, обычный ` ` по долгому нажатию), **знак ударе́ния** (`́`) по долгому нажатию на `.`, полный набор тире/минусов (`− _ – — ¯`), кавычек (`„ “ ” ’`) и валют (`₽ ₴ £ €`).
  - Дополнительная панель `¿↔`: **шаблоны BB-кодов** (`[b]`, `[s]`, `[quote]`, `[spoiler]`, `[offtop]`, `[color=red]` + закрывающие/доп. теги по долгому нажатию), штрихи `′` / `″`, стрелки, `Tab`, `℃`/`℉`, `†`/`‡`.
- Всего публичных патчей в бандле: **25**. Все 25 патчей прошли `--validate` в Morphe CLI; на Redmi Note 7 проверены тумблер в «Настройки мода», живые панели `123` и `¿↔` с BB-кодами без ошибок в `logcat`.

# 0.7.6 SwiftKey 9.13.21.4 (2026-12-17)

- Патч **«Кастомные раскладки (Tanh / Kirhe / стрелки у пробела)»** переведён на родные бинарные файлы 9.x из мода **`Tanh` (4PDA)** и расширен с 12 до **29 раскладок** (17 русских + 12 английских):
  - Добавлены **`Kirhe (RU)`**, **`Kirhe (EN)`**, а также **15 вариантов со стрелками курсора `<` и `>` по бокам от пробела**: `Русская (стрелки)`, `Русская компактная (стрелки)`, `Kirhe RU+EN (стрелки)` (с рядом `1–0 -`, английскими символами по зажатию и отдельной кнопкой `En`), `Kirhe RU (стрелки)`, `Jazzuri (стрелки)`, `Kureichyk 9 кл. (стрелки)`, `Llerik 8 кл. (стрелки)`, `4-рядная RU (стрелки)`, `С рядом символов RU (стрелки)`, `QWERTY (arrows)`, `Kirhe EN+RU (arrows)`, `Kirhe EN (arrows)`, `Kureichyk EN (arrows)`, `Llerik EN (arrows)`, `Symbols Row EN (arrows)`.
  - Исправлен `KeyType` кнопки `En`/`Ru` в 12 файлах `Kirhe` (`0x1C` → `0x09` `LayoutSwitchingKey`), устраняющий вылет `Resources$NotFoundException: No LayoutId defined for this Key` на SwiftKey 9.13.21.4.
- Проверена совместимость пака объёмных/глянцевых тем из мода `Tanh` (`black_stone`, `al_carbon_fiber_2`, `leather`, `xperia_darkness`, `Darkness_Transparent` и др.) — все 65 тем уже включены в патч **«Дополнительные темы клавиатуры»** (включён по умолчанию).
- Все 24 патча прошли `--validate` в Morphe CLI; на Redmi Note 7 проверена живая работа `Kirhe RU+EN (стрелки)` с кнопкой `En`, стрелками `<` `>` у пробела и разделом «Звук и вибрация» без ошибок в `logcat`.

# 0.7.5 SwiftKey 9.13.21.4 (2026-12-17)

- Добавлен опциональный патч **«Кастомные раскладки (Jazzuri, Llerik, Kureichyk, Kirhe и др.)»** — 12 раскладок (7 русских: `Jazzuri`, `Kureichyk (9 кл.)`, `Llerik (8 кл., 4 ряда)`, `4-рядная (RU)`, `Kirhe (RU+EN)`, `С рядом символов (RU)`, `Компьютерная (PC RU)`; 5 английских: `Kureichyk (EN)`, `Llerik (EN)`, `Kirhe (EN+RU)`, `Symbols Row (EN)`, `Full PC (EN)`), портированных из 4PDA-мода `SwiftKey 7.1.6.30` в бинарный формат `9.13.21.4`. Все раскладки добавляются **отдельными пунктами** в меню выбора раскладок SwiftKey, не заменяя штатные.
- Добавлен опциональный патч **«Звук клавиш iOS»** (заменяет профиль «Блип» в *Звук и вибрация*, звуки из мода `mihz` `9.10.21.15` на 4PDA).
- Исправлена установка APK, собранного напрямую в мобильном **Morphe Manager**: `GigaAmVoiceInputPatch` теперь выставляет `android:extractNativeLibs="true"` в `AndroidManifest.xml`, что устраняет ошибку `INSTALL_FAILED_INVALID_APK: Failed to extract native libraries, res=-2`.
- Всего публичных патчей в бандле: **24**. Все 24 патча прошли `--validate` в Morphe CLI; на Redmi проверены прямая установка из Morphe, меню всех 7 русских кастомных раскладок, живая отрисовка `Llerik` и «Звук и вибрация».

# 0.7.4 SwiftKey 9.13.21.4 (2026-12-17)

- Исправлена вставка текста в режиме «После остановки» при запуске диктовки через кастомную кнопку микрофона на панели инструментов (`onResults` теперь коммитит финальный результат).
- Ветка `swiftkey-9.13.21.4` влита в `main`: `patches-bundle.json` и `patches-list.json` в `main` теперь указывают на `v0.7.4-gigaam-mods` под SwiftKey 9.13.21.4 (устранена ошибка патча «Ввод двумя пальцами» в мобильном Morphe Manager из-за старого бандла 0.6.0 в `main`).
- Проверена сборка в мобильном Morphe Manager на устройстве (включая режим эксперта с «Ввод двумя пальцами»), а также живая работа на Redmi Note 7 и Vivo V2419A.

# 0.7.3 SwiftKey 9.13.21.4 (2026-12-17)

- Устранены дубли текста в режиме «Стриминг» для всех движков (ONNX v4, GGUF, Ukrainian): атомарная замена промежуточного фрагмента в `InputConnection` без конфликта с `partialResults` SwiftKey.
- Добавлено **автопереключение на украинский по раскладке клавиатуры** (включено по умолчанию в настройках GigaAM): при свайпе пробела на «Українська» и наличии скачанной украинской модели автоматически используется `GigaAM Ukrainian`, при возврате на Русский/English — основной движок.

# 0.7.2 SwiftKey 9.13.21.4 (2026-12-17)

- Добавлен третий офлайн-движок — **GigaAM Ukrainian (ONNX CTC int8)** на базе [asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr) (MIT) / [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM); перепакованная ONNX int8 модель выложена на Hugging Face ([ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8](https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8)) и скачивается прямо из настроек GigaAM.
- Исправлен перехват нажатия кастомной кнопки микрофона на панели инструментов и повторный запуск диктовки подряд в режиме «После остановки».
- Готовые APK переведены на тонкий формат (slim, `arm64-v8a`, ~170 МБ без вшитой GGUF-модели) со stored `lib/*.so`, `resources.arsc` и `res/raw/fx_*`.

# 0.7.1 SwiftKey 9.13.21.4 (2026-12-17)

- Версия бандла поднята автоматически: релиз v0.7.1-gigaam-mods заменяет v0.7.0, устаревшие ассеты и релизы удалены, чтобы не оставалось старых сборок.
- Исправлена перепаковка `-fixed` APK: все записи, которые в стоке лежат без сжатия (stored), теперь так и упаковываются, включая звуки клавиш `res/raw/fx_*`. Из-за сжатых звуков раздел «Звук и вибрация» вылетал при открытии (`Resources$NotFoundException` на `fx_modern_standard.wav`).
- В бандле 22 публичных патча: добавлен «English (US) по умолчанию» (на телефоне с русским языком рядом включаются English (US) и полная Русская раскладка, текущей остаётся Русская (Компактная); убрать можно в настройках, обратно не возвращается).
- Slim-сборки APK те же по составу (только arm64-v8a, без встроенной GGUF-модели), размер около 177 МБ из-за упаковки stored-записей как в стоке.

# 0.7.0 SwiftKey 9.13.21.4 (2026-12-17)

- Весь бандл (21 публичный патч) адаптирован под SwiftKey **9.13.21.4** на отдельной ветке `swiftkey-9.13.21.4`. Цель совместимости — только 9.13.21.4; бандл 0.6.0 под 9.13.19.3 остался на релизной ветке `release/swiftkey-mods-2026-12-16`.
- 21.4 принесла рефакторинги стока и переименования R8: клавиатурный вид теперь получает тему через геттер `getCurrentTheme()`, рисуется через интерфейс `Lxc0/i;`, геометрия ключа — поле `a` у `Loc0/w0;`; тач-события обёрнуты в холдер `La0/d;`; панель инструментов переименовала рендер `g` → `e`, у тумблера появился ленивый конструктор на 12 параметров с шестью `Supplier`; модель буфера обмена расширена (shortcut, clipImageData, type, origin, time, id, isSyncFailed, entities); диспетчер телеметрии перешёл на `Lii0/a;.onEvent` → `Lhi0/k;.b`.
- Патчи переведены на структурные фингерпринты (строки, сигнатуры, формы инструкций) вместо зашитых обфусцированных имён: вход в панель инструментов по строке `toolbarPanel` + клик на кнопку; резолвер голосового сервиса по сигнатуре `(PackageManager) → ComponentName`; MSAL — по строке и ближайшим `new-instance`/`instance-of`; история буфера — по `toString` модели и форме ссылок в expiry/compareTo; арабская раскладка 123 — по строкам `<clinit>` и поиску класса-чойзера по обращению к полю enum'а; телеметрия — по вызову `(GenericRecord) → void`, загрузкам — по числу параметров, Unit-синглтон выводится из самого метода; Crashlytics — по строке манифест-флага с поиском соседнего `()Z`; закреплённый буфер сверху — полный перенос на кластер `Lw90/*`, `Lx90/*`, `Ls90/i;`, `Lea0/b;`.
- Morphe с `--validate`: все 21 патч применяются к оригинальному 9.13.21.4. Живая проверка на Redmi — см. VALIDATION.md (раздел бандла 0.7.0).

# Дополнения к 0.6.0 (2026-12-16)

- Полностью русский интерфейс: все строки расширений и названия патчей переведены на русский; названия бандла 0.5.0 → 0.6.0, файл теперь `swiftkey-clipboard-patches-0.6.0.mpp`. Проверено на Redmi Note 7 и Vivo V2419A.
- Экспорт логов: кнопка «Экспорт логов» в разделе «Отладка» экрана настроек мода; заголовок панели инструментов переведён на русский во всех локалях.
- Вход в Microsoft без проверки браузера (по умолчанию включён): обход локальной проверки браузера MSAL в SwiftKey. Живо проверено на Redmi на обычном пакете `com.touchtype.swiftkey` (аккаунт подхватился, бэкап в OneDrive прошёл). На клоне вход не работает принципиально: сервер Microsoft отклоняет запрос до ввода пароля, потому что redirect_uri не зарегистрирован для пакета клона.
- 66 дополнительных тем клавиатуры (патч по умолчанию включён): набор тем распаковывается из `themes.zip` в assets. Живо проверено на Redmi и Vivo (применились темы Blue и Hidden Gems).
- Дополнительные символы на раскладках (см. вечерний раздел ниже). Итого на момент этого дополнения публичных патчей 20 до добавления символов и 21 после.

# Обновление от 2026-12-16 (вечер)

- Добавлен патч «Дополнительные символы на раскладках» (по умолчанию выключен): дополнительные символы по долгому нажатию на русской и английской раскладках без перехода на цифро-символьную панель. Файлы раскладок взяты из пробной сборки автора M@D--->M@X на 4PDA (на базе M1zir v0.5.0); на Redmi живо проверена русская раскладка (С → «, П → —).
- Всего публичных патчей теперь 21. Готовые APK пересобраны и включают патч дополнительных символов.
- SwiftKey 9.13.21.4 на момент этого раздела не поддерживалась; перенос сделан позже в бандле 0.7.0 (см. верхний раздел).

# 0.6.0 SwiftKey mods (2026-12-16)

- Портированы патчи из gusruben/swiftkey-mods под Morphe и SwiftKey 9.13.19.3: Hide space bar branding (структурная адаптация), Disable tracking (слой поверх Disable telemetry), Enable backups (модели GigaAM исключены из бэкапа), Install alongside original (клон), Mods settings screen.
- Ранее в этом релизе: Capital I toggle, Rainbow swipe trail, Key press ripple, Watermark key hints, Two-finger swipe (Nintype).
- `patches-bundle.json` указывает на релиз v0.6.0-gigaam-mods; на момент этого раздела бандл содержал 18 публичных патчей (позже добавлены вход в Microsoft без проверки браузера, 66 тем и дополнительные символы — итого 21).
- Проверено на Redmi Note 7 на каждой стадии, включая чистую установку с нуля; JVM-тесты 18/18.

# Документация и источник Morphe (2026-12-16)

- Добавлены простая инструкция установки и отдельное описание моделей.
- Техническая сборка вынесена из README в docs/BUILDING.md.
- Исправлены ссылки Morphe на существующий релиз этого репозитория.
- Генератор каталога поддерживает тег релиза с суффиксом, например v0.5.0-gigaam.
- Эта правка не меняет поведение диктовки и не выпускает новый APK.

# 0.5.0 Keep pinned clipboard items at top (2026-12-09)

- Add an optional patch that keeps pinned clips above new copies in SwiftKey.
- Group existing pins on load and move unpinned clips back to the regular list.
- Allow manual reordering within each group.

# 0.4.0 Mac clipboard sync (2026-11-24)

- Add the optional Mac clipboard sync patch for SyncClipboard on macOS.
- Text copied on the phone goes to the Mac in the background. Text copied on the Mac reaches the phone when the keyboard opens.
- HTTPS with a pinned certificate key and a password. Works over Wi-Fi or Tailscale.
- Clips Android marks as sensitive are not sent.
- Add Mac setup and pairing QR scripts in scripts/mac.
- Experimental: Android device validation pending.

# 0.3.1 — Correct Arabic legacy variant (2026-11-11)

- Fix the restored variant: SwiftKey has two layouts with the same Arabic 123 - Legacy label.
- Select the arrangement ending the middle row with ط, with و as the third bottom-row letter and no dedicated ؤ key.
- Keep ؤ available on long-press and preserve the native key maps.
- Add binary key-map assertions for standard, compact and PC modes to distinguish primary keys from alternatives.
- When updating from v0.3.0, reselect Arabic 123 - Legacy in Languages.

# 0.3.0 — Arabic 123 legacy layout (2026-11-11)

- Add the separately selectable Restore Arabic 123 legacy layout patch.
- Expose the built-in legacy choice when Arabic 123 is available; preserve defaults and modern layouts.
- Add emitted-DEX tests for Arabic packs, repeated reads, existing legacy selections and other languages.
- Retain clipboard history and all three upstream patches.
- Experimental: Android device validation pending.

# 0.2.0 — Custom clipboard fork (2026-11-10)

- Add Keep clipboard history forever for SwiftKey 9.13.19.3.
- Fix clipboard timestamp comparison overflow for long-lived history.
- Add emitted-DEX verification and own-source publishing configuration.
- Retain the three existing patches and upstream licensing.
- Experimental: Android device validation pending.

# Changelog

## [0.1.1](https://github.com/murilosimao/swiftkey-patch/releases/tag/v0.1.1) (2026-11-09)

- Route the keyboard's native Reorder items button to the variable-count editor.
- Clarify the shortcut count and removal instructions in the editor.
- Regression checks for reducing six shortcuts to two and for the emitted native entry hook.

## [0.1.0](https://github.com/murilosimao/swiftkey-patch/releases/tag/v0.1.0) (2026-11-09)

Initial experimental release for SwiftKey 9.13.19.3.

- Local toolbar editor with shortcut selection, ordering and native layout.
- Adapted Hooman's automatic cloud sign-in prompt and telemetry patches.
- JVM tests, emitted DEX checks and local APK packaging validation.

The keyboard has not yet been validated on a physical Android device.
