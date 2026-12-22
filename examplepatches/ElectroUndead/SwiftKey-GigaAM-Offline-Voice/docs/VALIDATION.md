# Validation

> Разделы ниже описывают историю проверок. Текущая приёмка бандлов **0.7.16** (25 патчей, SwiftKey 9.13.21.4) и **0.7.16-beta.1** (25 патчей, SwiftKey Beta 9.13.22.5) суммирована в верхнем разделе; предыдущие приёмки (`0.7.15`, `0.7.11`, `0.7.10`, `0.7.1`, `0.6.0`) сохранены ниже.

## Текущий бандл 0.7.16 / 0.7.16-beta.1 (2026-12-21, SwiftKey 9.13.21.4 и Beta 9.13.22.5)

Изменение 0.7.16 относительно 0.7.15: в Kirhe остались только парные раскладки — обычная пара RU+EN/EN+RU и пара со стрелками у пробела; четыре одиночные раскладки Kirhe удалены (всего 25 кастомных раскладок: RU15 + EN10). Отдельная пара со стрелками справа вверху у цифр (бывшая 0.7.17) отменена владельцем и не публиковалась.

- Morphe `--validate --bytecode-mode FULL`: main **24/24** (`com.touchtype.swiftkey`) и **25/25** (`com.touchtype.swiftkey.modded`) на стоковом 9.13.21.4; beta **24/24** (`com.touchtype.swiftkey.beta`) на стоковой бете 9.13.22.5 (APKMirror-бандл, склеены только base + arm64 + en/ru + xxhdpi: 44,7 МБ, `res/raw-*/lp.zip` ровно en+ru), `failed=0`.
- JVM-тесты расширения и генерация каталога: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain` — пройдены (main и beta-worktree).
- Состав собранных APK: только `arm64-v8a`, `resources.arsc` и все 13 `res/raw/fx_*` без сжатия (`ZIP_STORED`), `.so` сжаты (`DEFLATED`), модель `assets/ggml-small-q4_1.bin` отсутствует, подпись тем же ключом (`5b9cb820...`). Размеры: main standalone/clone по 95042199 Б, beta 98683401 Б; `.mpp` main 59673689 Б, beta 59677114 Б.
- Живая проверка на эмуляторе MuMu (обе сборки — main standalone и beta):
  - `Kirhe RU+EN` по умолчанию: кнопка `En` переключает на английскую раскладку с английским нижним рядом без прыжков, обратно по `Ru` — тоже; цифры `0–9` уменьшены, `-` в норме;
  - раздел **«Звук и вибрация»** открывается без ошибок; `logcat`: `Registered 25 custom layouts`, `Resolved 25/25`, `AndroidRuntime:E` чист (только служебный SIGSEGV uiautomator);
  - Vivo в этом прогоне не перезапускалась (установка блокируется подтверждением OriginOS на экране); для main установка и открытие настроек на Vivo подтверждены в раунде 0.7.15.
- Не проверялось в этом прогоне: живая голосовая диктовка GigaAM (ONNX/GGUF, код диктовки в 0.7.16 не менялся; полностью прогнана в 0.7.15 на Vivo). Стоковый баннер «Включенные языки: Русский» оставлен как есть (появляется один раз до нажатия OK/смены языков, подавления нет).

## Бандл 0.7.15-gigaam-mods (2026-12-21, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` (0.7.15, см. ниже как историю). Актуальная приёмка — раздел 0.7.16 выше.

- Morphe `--validate --bytecode-mode FULL` на компактном оригинальном APK 9.13.21.4 (`base` + `arm64-v8a` + `ru`/`en`/`uk` + `xxhdpi`/`xxxhdpi`, без `Camera` и лишних `LanguagesBundled`): **24/24** (`com.touchtype.swiftkey`) и **25/25** (`com.touchtype.swiftkey.modded`), `failed=0`.
- JVM-тесты расширения и генерация каталога: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain` — пройдены.
- Состав обоих собранных APK (`80.3 МБ` каждый): только `arm64-v8a`, `resources.arsc` и все 13 `res/raw/fx_*` без сжатия (`ZIP_STORED`), `.so` сжаты (`DEFLATED`, `extractNativeLibs=true`), модель `assets/ggml-small-q4_1.bin` отсутствует, `res/raw/punctuation_default.json` содержит правила для `-`, `—` и `–`, подпись тем же ключом (`5b9cb820...`).
- Живая проверка на эмуляторе MuMu (Android 15, `1440x3120`):
  - кнопка `En` / `Ru` переключает `Kirhe RU+EN (стрелки)` ↔ `Kirhe EN+RU (arrows)` в обе стороны;
  - цифры `0–9` уменьшены (`0.78`), клавиша `-` в `Kirhe` рендерится корректно как при включённых, так и при выключенных водяных знаках подсказок;
  - ввод в поле `Попробуйте свои настройки` дал точную строку `'hi-a hi-a hi — hi — hi – hi'` (дефис без пробелов и со снятием автопробела, тире `—` и `–` с одиночным пробелом с обеих сторон без удвоения);
  - раздел **«Звук и вибрация»** открывается без ошибок; `clone` (`com.touchtype.swiftkey.modded`) стартует рядом с оригиналом; `logcat` (`AndroidRuntime:E`) чист.
- Не проверялось в этом прогоне: физическое устройство Vivo (отключено владельцем), живая голосовая диктовка GigaAM (ONNX/GGUF, код диктовки не менялся), ветка `beta`.

## Бандл 0.7.11-gigaam-mods (2026-12-18, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` на оригинальном APK 9.13.21.4: все **24/24** (обычный пакет `com.touchtype.swiftkey`) и **25/25** (клон `com.touchtype.swiftkey.modded`) патчей применяются без ошибок (`failed=0`).
- JVM-тесты расширения и генерация каталога: `gradlew.bat buildAndroid :extensions:swiftkey:test generatePatchesList --console=plain` — пройдены.
- Состав обоих собранных APK (`v0.7.11`, 100,5 МБ каждый): только `arm64-v8a`, `libsherpa-onnx-jni.so` и `libtranscribe_jni.so` на месте, стоковая модель `assets/ggml-small-q4_1.bin` вырезана (`hasWhisper=0`), все 13 `res/raw/fx_*` и `resources.arsc` без сжатия (`ZIP_STORED`), подпись тем же ключом (`5b9cb820...`).
- Живая проверка на Redmi Note 7: клон `SwiftKey-GigaAM-9.13.21.4-mods-0.7.11-clone-signed.apk` встал поверх `0.7.9` с тем же ключом; свайп по пробелу при выбранных `Kirhe (RU+EN)` и `Kureichyk (EN)` переключает строго 2 раскладки по кругу без лишней штатной `RUSSIAN_WIN`; раздел **«Звук и вибрация»** открывается без ошибок (`Профиль звука` доступен); `logcat` (`AndroidRuntime:E`) чист.

## Бандл 0.7.10-gigaam-mods (2026-12-17, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` на оригинальном APK 9.13.21.4: все **25/25** патчей применяются без ошибок (`failed=0`).
- JVM-тесты расширения: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain` — пройдены.
- Состав собранных APK (`0.7.9` обычный и клон, ~100,5 МБ): только `arm64-v8a`, `libsherpa-onnx-jni.so` и `libtranscribe_jni.so` на месте, стоковая модель `assets/ggml-small-q4_1.bin` вырезана (`hasWhisper=0`), все `res/raw/fx_*` без сжатия (`ZIP_STORED`), в `assets/themes/` добавлена 67-я тема `black_glossy_tight` (130 файлов, запись в `themelist.json`).
- Манифест `.mpp` (`0.7.10`): `Name: SwiftKey GigaAM Offline Voice & Mods`, `Author: ElectroUndead (based on M1zir, gusruben, Tanh, kureichyk)`, `Version: 0.7.10`. Удалённый источник `raw.githubusercontent.com/.../patches-bundle.json` проверен на Redmi Note 7 и Vivo (Morphe Manager успешно загрузил `0.7.10`).
- Живая проверка на Redmi Note 7: клон `0.7.9` встал поверх `0.7.8` с тем же ключом, тема **`Black Glossy Tight`** выбрана и отрисовывается чисто, 29 кастомных раскладок (`Kirhe`, `Llerik` и др.) и панель `123` с BB-кодами работают, раздел **«Звук и вибрация»** открывается без ошибок, `logcat` (`AndroidRuntime:E`) чист.

## Бандл 0.7.1-gigaam-mods (2026-12-17, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` на оригинальном APK 9.13.21.4: все 21 патч применяются (прогон со всеми включёнными патчами); дефолтный набор — 8/8 применяется в прогоне по умолчанию. Включение патчей по именам (`-e` + `--exclusive`) надёжнее индексов `--ei`: внутренний порядок бандла в Morphe не совпадает с порядком `patches-list.json`.
- Каталог `patches-list.json` из собранного MPP содержит 21 публичный патч под SwiftKey 9.13.21.4; 8 патчей включены по умолчанию. Цель совместимости бандла — только 9.13.21.4.
- JVM-тесты расширения: команда `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain`.
- Живая проверка на Redmi Note 7 (Android 15, USB): выполнена 2026-12-17 на дефолтной сборке (8 патчей, обычный пакет). Печать с клавиатуры работает (текст виден в поле заметки Google Keep); экран настроек GigaAM открывается, обе модели установлены из сохранённых данных приложения, переключатели движка (ONNX/GGUF) и режима (стриминг/«После остановки») работают в обе стороны; голосовая панель открывается и слушает (индикатор микрофона, «Говорите сейчас»/«Слушаю...»). Диктовка прогнана агентом через TTS того же телефона (громкоговоритель → микрофон): в стриминге ONNX и в режиме «После остановки» GGUF распознанные фрагменты дошли до поля ввода — обе ветки вставки (стриминг и stop-путь) работают; точность источника низкая из-за акустической петли одного устройства, живую речь человека нужно подтвердить отдельно. Редактор панели инструментов открывает наш экран настроек, панель буфера открывается, экран тем открывается, экран аккаунта показывает существующую сессию Microsoft и бэкап OneDrive (свежий вход в этом прогоне не выполнялся). В языках присутствует «Арабский 123 (традиционный)»: раскладка выбрана и отрисовалась вживую; после проверки арабский язык удалён — настройки пользователя возвращены. `logcat` чист (нет FATAL EXCEPTION и исключений AndroidRuntime). Клавиатура по умолчанию после проверки возвращена на GboardSamsung. Отдельным прогоном на том же Redmi проверена сборка со всеми 20 патчами (без клона, обычный пакет): дополнительные символы работают живо на русской раскладке (длинное нажатие «с» открывает ряд « " », слайд вставляет ««», на «п» — вариант тире) и на английской (добавлена временно: длинное нажатие «c» открывает тот же ряд; e/a показывают стоковые альтернативы) — английский язык после проверки удалён, остался только русский. Закреплённое из буфера работает живо: скопированы слова another/party/we, карточка another закреплена через меню «Закрепить», после нового копирования («угу») закреплённая карточка с бейджем закрепа осталась первой в панели. Экран «Настройки мода» открывается со всеми тумблерами (радужный след, рябь, водяные знаки, заглавная I, ввод двумя пальцами, журнал отладки). Клон `com.touchtype.swiftkey.modded` установлен рядом с обычным пакетом: оба пакета сосуществуют, клавиатура клона включается и печатает (символ вставлен в поле заметки). `logcat` в этом прогоне чист (только служебные строки uiautomator). Клавиатура по умолчанию после всех прогонов возвращена на GboardSamsung, `stay_on_while_plugged_in` сброшен в 0.
- Регрессия 9.13.19.3 на этой ветке не тестировалась: APK 19.3 на машине не найден, цель ветки — только 21.4. Бандл 0.6.0 под 19.3 остался на релизной ветке.

## Бандл 0.6.0-gigaam-mods (2026-12-16, SwiftKey 9.13.19.3)

- Каталог `patches-list.json` из собранного MPP содержит 21 публичный патч под SwiftKey 9.13.19.3; 8 патчей включены по умолчанию.
- JVM-тесты расширения: 18/18 (см. раздел 0.6.0 в CHANGELOG); команда `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain`.
- Каталог, полученный из собранного MPP, совпал с сохранённым `patches-list.json` (проверяется `git diff --exit-code -- patches-list.json`).
- Русский интерфейс и экспорт логов: проверено живо на Redmi Note 7 и Vivo V2419A (кнопка «Экспорт логов» создаёт файл лога).
- Вход в Microsoft без проверки браузера: живо проверено на Redmi на обычном пакете `com.touchtype.swiftkey` — диалог ошибки браузера исчез, аккаунт подхватился, бэкап в OneDrive прошёл. На клоне (`com.touchtype.swiftkey.modded`) сервер Microsoft отклонил запрос до ввода пароля (redirect_uri не зарегистрирован) — это ограничение сервера, а не патча.
- 66 тем: живо проверено на Redmi и Vivo (применились темы Blue и Hidden Gems).
- Дополнительные символы: файлы патча сверены скриптом с донором байт-в-байт (568/568 раскладок совпали); живо на Redmi проверена русская раскладка (С открывает ряд «», П вставляет —). Английская раскладка включена в набор, но живо не проверялась.
- x86/x86_64 сборки: проверены только по составу (собраны, библиотек GigaAM нет по дизайну); на эмуляторе не гонялись.
- Диктовка GigaAM: обе модели (ONNX и GGUF) и оба режима (стриминг и «После остановки») проверялись при разработке на Redmi с проверкой появления текста в поле ввода; повторный прогон нужен для каждой новой сборки.

## Version 0.4.0 (2026-11-24)

Added the optional **Mac clipboard sync** patch, using the same original SwiftKey
9.13.19.3 ARM64 APK and pinned tools listed below.

- All six patches applied in one pass with `--validate --bytecode-mode FULL`. The APK
  rebuilt and signed.
- `VerifyPatchedApk.java` now checks that `KeyboardService.onCreate`, `onDestroy`,
  `onWindowShown` and `onWindowHidden` each start with the matching
  `MacClipboardSync` call, and that `onCreate` passes the service itself.
- The combined output passed 394 clipboard behavior assertions, 380 layout behavior
  assertions with 144 structural and resource checks, and the toolbar and telemetry verifier.
- The manifest holds the private settings activity, and the home settings screen
  holds its entry.
- The compiled `MacClipboardClient` and `MacClipboardPairing` ran on a JVM against
  SyncClipboard 3.3.4 on a Mac over Tailscale. A sent clip reached the Mac
  clipboard, and a fetch returned it with the same hash. An unreachable first
  address fell back to the second in 3 seconds, and later requests took about
  120 ms. A wrong key pin, a wrong password and a malformed pairing code were refused.

Not yet tested on a phone: the clipboard listener, polling while the keyboard is
shown, the Keystore-encrypted pairing file and the settings screen.

## Version 0.3.1 — 2026-11-11

Corrected the Arabic legacy variant after the user's device screenshots showed
that v0.3.0 exposed a different layout with the same visible name. The intended
variant is `ARABIC_3_WESTERN`, not `ARABIC_WESTERN`.

- Layout-only and all-five-patch APKs rebuilt and signed with strict fingerprints.
- Each output passed 380 layout behavior assertions and 144 structural/resource
  checks. New checks decode the binary key maps and assert the letter arrangement
  in standard, compact and PC modes: middle row ends in ط, the third bottom-row
  letter is و, and there is no dedicated ؤ key. Long-press ؤ is preserved.
- A negative fixture confirms the modern variant has a dedicated ؤ key.
- The new verifier rejects the actual incorrect v0.3.0 APK output.
- The combined output also passed 394 clipboard behavior assertions and the
  upstream toolbar/telemetry verifier.
- Previous tests checked chooser behavior and unchanged resources but did not
  establish which of the two identically labeled layouts the user intended.
  The new key-level checks address that gap.

Physical-device confirmation of the corrected arrangement is still pending.
Users updating from v0.3.0 must reselect Arabic 123 - Legacy in Languages.

## Version 0.3.0 — 2026-11-11

Added **Restore Arabic 123 legacy layout** as a fifth selectable patch, using the
same original SwiftKey 9.13.19.3 ARM64 APK and pinned tools listed below.

- Arabic patch alone: strict fingerprint validation, APK rebuild and signing passed.
- All five patches together: strict validation, rebuild and signing passed.
- Actual emitted layout DEX: 295 behavior assertions and 111 structural/resource
  checks passed on each output. Covers all four Arabic model configurations,
  existing legacy entries, default selection, other languages, repeated reads,
  immutable results and unchanged stored pack data.
- Combined output: all 394 clipboard behavior assertions and the upstream
  toolbar/telemetry DEX verifier passed again.
- Repatching the restored-layout APK is rejected without producing an APK.
- Original Arabic legacy key-map resource files are unchanged; native layout enum,
  selection and persistence code are preserved.

See [Arabic layout evidence and reproduction](docs/ARABIC_LAYOUT.md). The tests
execute a limited model of the emitted DEX, not Android ART. No attached Android
device was available. Actual chooser/preview, typing, long-press characters,
symbols, compact/PC variants and selection after restart still need device tests.

## Version 0.2.0 — 2026-11-10

## Verified input and tools

- Upstream: murilosimao/swiftkey-patch v0.1.1,
  commit `2d6d054b387d5b39a8d35d35d335a478a542306b`.
- APK: Microsoft's public `SwiftKey-9.13.19.3.zip`, ARM64 member
  `SwiftKey-9.13.19.3-1236467760-market-release-arm64-v8a.apk`.
- Original APK SHA-256:
  `8963433d9a3a06b794c51e06fc26505ffd13f1e1b07dff210cbcb1821f96f542`.
- Official download: https://assets.swiftkey.com/files/SwiftKey-9.13.19.3.zip
- Version listing: https://support.microsoft.com/en-us/swiftkey-keyboard/for-microsoft-swiftkey-commercial-partners
- Morphe Desktop 2.1.1 / Patcher 2.3.0; R8 9.5.29; Gradle 9.7.1;
  Kotlin 2.4.21; JDK 21; Android SDK 36.
- Build/analysis host: Linux ARM64. No attached Android device.

## Implementation evidence

`Lu90/v;->b(J)Z` is the local clipboard age predicate. It converts one hour to
milliseconds and tests the entry's timestamp, pinned flag, and auto-added flag.
The patch prepends a false return. It does not change timestamps or set entries
to pinned.

The save-time predicate in `Lnh0/c;->invoke` combines explicit deletion with age
expiry. It and the surrounding `Lu90/l;->b` / `Lu90/o;->j` cleanup/save path are
unchanged, preserving deletion while removing the age condition's effect.
Local storage uses an ArrayList and `sk_clipboard.json`; the inspected add,
load, save, and clipboard adapter paths do not impose a fixed local count cap.

`Lu90/v;->compareTo(Object)I` originally narrowed the timestamp subtraction to
32 bits. This can reverse chronological order for entries about 25 days apart.
Two instructions are replaced by `cmp-long` and `nop`; pinned-first branches
stay intact.

## Completed checks

| Check | Result |
|---|---|
| Build Android MPP and generated catalog | Passed |
| Apply clipboard patch alone to original APK, strict fingerprint validation | Passed |
| Rebuild and sign clipboard-only APK | Passed |
| Apply all four selectable patches to original APK, strict validation | Passed |
| Rebuild and sign combined APK | Passed |
| Inspect/exercise emitted DEX using VerifyClipboardPatch.java | 394 behavior assertions passed on each output |
| Exact expiry and ordering edits | Passed |
| Deletion, pin/unpin, save and load methods unchanged | Passed |
| Original 30-day sorting overflow reproduced; patched result corrected | Passed |
| Upstream emitted-Dex toolbar/telemetry verifier on combined output | Passed |
| Reapplying clipboard patch to already modified APK | Correctly rejected; no output APK |
| Upstream ToolbarSelectionTest | 6 tests passed |
| Upstream ToolbarSettingsActivityTest | 8 tests could not run: Robolectric native runtime unsupported on Linux ARM64 |

The 394 behavior assertions execute the actual output instructions using a small
limited DEX interpreter. They cover pinned/unpinned entries, auto-added/manual
entries, one-hour/day/month/year timestamps, long integer extremes, ordering,
and reproduction of the stock comparator bug. This is an execution-model check,
**not execution on Android ART**. Unsupported instructions cause failure.

Full upstream test invocation attempted 14 tests: 6 passed and the other 8 failed
during test-environment setup with:
`The Robolectric native runtime is not supported on Linux (aarch64)`.
The six pure-JVM tests were also rerun successfully on their own.
The unrelated toolbar UI tests remain a validation limitation.

## Reproduce

After building and obtaining the same original APK:

```sh
./scripts/patch.sh /path/to/original.apk
```

For all four patches, omit `--exclusive --enable` when invoking Desktop manually,
then run both `scripts/VerifyClipboardPatch.java original.apk combined.apk`
and the upstream `scripts/VerifyPatchedApk.java combined.apk` with the Desktop JAR
on the Java classpath. Use `--validate --bytecode-mode FULL`.

## Device acceptance checks still required

1. Import the MPP in Morphe Manager on Android and apply only the clipboard patch
   to an original 9.13.19.3 APK.
2. Enable Remember copied items; copy several distinct text clips without pinning.
3. After more than 60 minutes, copy another clip, close/reopen the keyboard and
   app, then restart the phone. Confirm older clips remain and can be pasted.
4. Copy more than 100 distinct clips. Confirm old clips remain after restart.
5. Delete an old clip; reopen/restart and confirm it stays deleted.
6. Pin/unpin clips, verify pinned-first behavior, and exercise search/edit.
7. Test month-old entries and a realistically large history for latency.
8. If using cloud sync or images, test those separately; neither is an unlimited
   archive promised by this patch.

Real-device retention, Android Manager loading, performance at very large counts,
and other CPU APK variants have not been validated. Original APKs, decompiled
app code, test APKs, and signing keys are excluded from the source distribution.
