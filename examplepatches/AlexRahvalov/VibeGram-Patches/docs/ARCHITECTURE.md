# Архитектура системы патчей VibeGram

Техническая карта модулей, точек перехвата (`13.4.6`, build `74211`) и релизного конвейера. Актуальные статусы проверок фиксируются в [CONTEXT.md](./CONTEXT.md).

## Структура репозитория

- `patches/` — Kotlin-определения патчей Morphe (`app.vibegram.patches.*`), собираемые в `patches-<version>.mpp`:
  - `settings/VibeGramSettingsPatch.kt` — интеграция входа в `SettingsActivity` (`Lh7a`) и упаковка `extensions/extension.mpe`;
  - `theme/AmoledThemePatch.kt` — перехват цветовых ключей `Theme` (`Lhjb`), карточек настроек (`Lz39`), AMOLED-подложки чатов (`Lid7`, `Lhjb`), чёрного окна запуска (`LaunchActivity.onCreate` → `VibeGramAmoledTheme.applyDarkSplashWindow`) и ресурсов `Theme.TMessages.Start` (`styles.xml` / `values-night/styles.xml` / `values-night-v29/styles.xml` / `values-v31/styles.xml`) для системного сплеш-экрана Android 12–16;
  - `privacy/GhostModePatch.kt` — фильтр исходящих запросов (`ConnectionsManager.sendRequestInternal`), отложенная отправка (`Lh4a.q0`, `Lvr1.za`), вывод реального времени последней активности (`Ln76.d0`, `ProfileActivity.o4` с динамическим поиском `R.string.Online` без зашитого ID) и мгновенное восстановление статуса «в сети» при отключении (`Lx87` `G2`/`H2`/`E2` + `TL_account.updateStatus(offline=false)`);
  - `privacy/GhostModeIndicatorPatch.kt` — независимый патч живого индикатора `👻` в «Чатах» (`Lgf3.createView`/`onResume`/`y5`, `Lcc3.p`), «Контактах» (`ContactsActivity`), «Настройках» (`Lh7a.m0`/`onResume`) и собственном «Профиле» (`ProfileActivity.o4`/`onResume`, второй слот `Lnha.j`); зависит от `Ghost Mode`, чтобы поломка UI-хуков не затрагивала приватность;
  - `chats/HideSponsoredMessagesPatch.kt` — отключение рекламы в каналах, видео и ленте (`Lx87.J2`, `Lx87.N1`, `VideoAds.load`, `Lni7.F1`);
  - `chats/UnlockContentRestrictionsPatch.kt` — снятие `noforwards` (`Lx87.E2`, `Lx87.m2`, `Lx87.Q2`) и точечный обход `FLAG_SECURE` для защищённых чатов/каналов/медиа (`Lci1.run`, `Lzl8.run`, `Lab1.run`, `Luyb.J0`) с сохранением `FLAG_SECURE` на экране код-пароля (`LaunchActivity.c1` / `Lcx5`) и в секретных чатах (`EncryptedChat != null`);
  - `chats/HideStoriesPatch.kt` — скрытие панели и колец историй (`Lp1b.H/I/J/K/G/L/P/D`, `Lg2b.r`, пропуск отрисовки колец/бейджей/сегментов в `Lg2b.j/k/m` и подавление флагов полки `Lgf3.M`/`H0` в `Lgf3.E5`);
  - `chats/AntiDeletePatch.kt` — сохранение удалённых сообщений в обычных чатах и каналах (`Lx87.Y3`, `Lnb7.R0` с пропуском `mid <= 0` для секретных чатов), очистка уже удалённых на сервере ID перед отправкой `TL_*_deleteMessages` (`Lx87.Z`, защита от `MESSAGE_ID_INVALID`) и нативный значок `🗑` в `Lf92.X2` (`T9`/`P9`/`Q9`, `Lhjb.T2`);
  - `chats/EditHistoryPatch.kt` — сохранение локальных версий текста сообщений при новых/изменённых обновлениях (`Lx87.Y3`), записи в БД при фоновой синхронизации/push/`getDifference` (`Lnb7.m1`) и отображении (`Lf92.X2`), кнопка запроса режима батареи «Без ограничений» (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`), опциональный фоновый `VibeGramKeepAliveService` (`specialUse`, по умолчанию выключен), пункт «История» / «History» в контекстном меню сообщения (`Lvr1.Y5` сразу после `Lvr1.I6(Ls07; icons, items, options)V`, обработка в `Lvr1.Ta`) и нативный экран прошлых версий `VibeGramEditHistoryScreen`;
  - `auth/CustomApiCredentialsPatch.kt` — локальные опции `api_id` / `api_hash` при патчинге (`default = false`);
  - `buildcheck/BuildCheckPatch.kt` — диагностический no-op патч (`default = false`).
- `extensions/extension/` — Java-расширение (`extensions/extension.mpe`):
  - `app.vibegram.extension.settings.*` — реестр категорий и секций (`VibeGramSettingsRegistry`), динамическая локализация `EN/RU` (`VibeGramStrings`), хранилище `SharedPreferences` с пропуском изолированных процессов (`VibeGramSettingsStore`), экспорт и импорт настроек в JSON со строгим белым списком ключей и проверкой типов (`VibeGramSettingsBackup`, `VibeGramBackupCoordinator`), безопасная диагностика без ПДн (`VibeGramDiagnostics`), логгер `VibeGramLog` (тег `VibeGram`, только точка отказа и имя класса исключения) и `VibeGramGhostBadgeDrawable`;
  - экраны настроек (`VibeGramSettingsScreen`, `VibeGramPrivacyGroupScreen`, `VibeGramChatsGroupScreen`, `VibeGramAppearanceGroupScreen`, `VibeGramAboutGroupScreen`), наследующие `UniversalFragment` (`Ls4c` → `org.telegram.ui.ActionBar.e`);
  - рантайм-контроллеры (`VibeGramLocale`, `VibeGramAmoledTheme`, `VibeGramGhostMode`, `VibeGramGhostBadge`, `VibeGramSponsoredMessages`, `VibeGramContentRestrictions`, `VibeGramHideStories`, `VibeGramAntiDelete` + `VibeGramAntiDeleteStore`, `VibeGramEditHistory` + `VibeGramEditHistoryScreen` + `VibeGramEditHistoryStore`).
- `stubs/telegram-api/` — `compileOnly`-заглушки Telegram `13.4.6 (74211)` (не попадают в DEX расширения).
- `extensions/proguard-rules.pro` — `-dontobfuscate` и `-keep` для всех точек входа расширения.
- `scripts/verify_mpp.py` — CI-проверка `.mpp` (манифест, версия, 0 утечек заглушек — список классов берётся из `stubs/telegram-api`, 0 коллизий коротких имён классов, генерация `patches-list.json`).
- `scripts/lint_extension.py` — CI-проверка расширения: широкий `catch` обязан писать в `VibeGramLog` или пробрасывать исключение; юнит-тесты скриптов лежат в `scripts/test_*.py`.

## Навигация и контракты настроек

1. **Уровень 1 (`VibeGramSettingsScreen`):** категории в фиксированном порядке (`Режим призрака` → `Контент` → `Оформление` → `О патче`) с динамическими подзаголовками и единой подписью о мгновенном применении.
2. **Уровень 2 (`VibeGramSettingsGroupScreen`):** переходы через `presentFragment(...)` на стандартном стеке Telegram; порядок секций внутри категорий задаётся декларативно числовым `order` в `VibeGramSettingsSection` без привязки к ID модулей в реестре.
3. **Изоляция модулей:** каждый патч инициализируется в `ApplicationLoader.onCreate()` (`Lorg/telegram/messenger/a;`) и регистрирует свой модуль, секции, `ResetListener` и `DiagnosticProvider`. Отключение отдельного патча при патчинге автоматически убирает его элементы и диагностику без поломки остальных.

## Сборка, верификация и релизы (CI-only)

- **`.github/workflows/build-mpp.yml`:** запускается на push/PR в `main` и `dev` (кроме `docs/**` и релизных JSON/CHANGELOG), использует `concurrency`, пиннинг actions по commit SHA, собирает `:patches:buildAndroid`, проверяет `.mpp` через `verify_mpp.py` и загружает артефакт с `SHA256SUMS`.
- **`.github/workflows/release.yml`:** разделён на `build` (`contents: read`) и `publish` (`contents: write`), использует `concurrency` по каналу, запрещает произвольный `source_ref` (`dev` собирается только из `dev`, `stable` — только из `main`), создаёт GitHub Release в статусе draft, пушит `patches-bundle.json` / `patches-list.json` / `CHANGELOG.md`, снимает draft (или удаляет его при ошибке push) и после `stable` автоматически синхронизирует `main` в `dev`.

## Лицензия

Код репозитория распространяется по `GPL-3.0-only`; сторонние зависимости могут иметь собственные лицензии. Telegram, Morphe и их товарные знаки не входят в лицензию репозитория.
