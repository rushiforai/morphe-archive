# AliExpress 8.93.5.3726643 / 855: исследование сообщения о падении

## Состояние

Получено сообщение о вылете ранее выданного APK beta.2. Причина пока не установлена:
статический анализ не воспроизводит Android runtime, поведение WebView, загрузчика
native-библиотек и серверных компонентов. Версия не считается проверенной на
устройстве или исправленной только на основании успешной сборки и подписи.

Исследуется `ru.aliexpress.buyer`, `versionName=8.93.5.3726643`, `versionCode=855`,
ARM64. Базовый APK и оба configuration split восстановлены из ранее предоставленных
файлов. Их SHA-256 совпадают с [исходным реестром](../../docs/ru/beta-apk-inputs.json).
Отдельно восстановлены выданные APK beta.1 и beta.2. Новая загрузка из магазина
в этой сравнительной проверке не использована.

Полные идентификаторы входных/выходных файлов, сертификаты, списки изменённых методов
и их канонические SHA-256 находятся в
[`aliexpress-static-evidence.json`](aliexpress-static-evidence.json).
Исходные APK, закрытый ключ и декомпилированный код приложения в репозиторий не входят.

## Сообщение с реального устройства: Android 16

Пользователь дополнительно сообщил параметры воспроизводимого сбоя:

| Параметр | Наблюдение пользователя |
|---|---|
| Устройство | realme GT Neo5, `RMX3709RU` |
| Android / сборка | Android 16, `RMX3709_16.0.5.1310(EX01)` |
| Тип завершения | Native `SIGSEGV`, `SEGV_MAPERR`, обращение к `NULL` |
| Повторяемость | Сбой повторяется примерно через 25 секунд; точная привязка интервала к старту процесса отдельно не измерялась |
| Java exception | В переданных сведениях Java `FATAL EXCEPTION` не указан |

Позднее пользователь передал доступный фрагмент crash buffer. Ниже записаны его
поля и сообщения, без восстановления отсутствующих строк:

| Поле crash buffer | Значение |
|---|---|
| Timestamp строки `libc` | `12-02 22:10:55.872`; часовой пояс в самом фрагменте не указан |
| Signal / code | `11 (SIGSEGV)` / `1 (SEGV_MAPERR)` |
| Fault address | `0x0` |
| PID / TID | `19665` / `19834` |
| Подписи процесса / потока | `liexpress.buyer` / `iexpress.ru/...`, как переданы пользователем |
| PC, backtrace, faulting library | В доступном фрагменте отсутствуют |

После строки fatal signal присутствуют ошибки получения crash dump:
`waitpid failed ... while detaching: No child processes`, сообщение
`crash_dump.cpp:404` о неудачном `waitpid`, `unexpected dump type
kDebuggerdAnyIntercept`, `failed to get crash output`, ошибка ответа
`DumpRequest: No message of desired type` и `failed to connect to tombstoned`.
Фрагмент подтверждает native-сбой и проблему получения диагностического отчёта.
Эти сообщения не содержат адреса аварийной инструкции и не устанавливают, почему
процесс обратился к `0x0`. Тег `libc` у сообщения также не называет библиотеку,
в которой возникла ошибка. Для определения вызывающего кода нужны регистры и
backtrace; примеры такого разбора приведены в
[документации AOSP](https://source.android.com/docs/core/tests/debug/native-crash).

Это уточняет приоритет диагностики: нужны native tombstone, faulting thread, PC/backtrace и соответствие библиотеке/сборке, а не только Java logcat. По одному `SIGSEGV` нельзя назначить причиной переподпись, VPN-патч, AppMetrica, разрядность или упаковку. Точное имя APK и его SHA-256 необходимо сопоставить с этим наблюдением.

Контроль на Android 11/API 30 с ARM64 native bridge может отделить эффект подписи и слияния в своей среде, но не подтверждает исправление native-сбоя на указанном Android 16. При появлении работоспособного baseline окно наблюдения должно покрывать как минимум 60 секунд после готовности процесса; короткое выживание в первые несколько секунд недостаточно.

## Воспроизводимость упаковки

Morphe Desktop `2.6.0` и его штатный ApkMerger повторно объединили три исходных APK.

| Режим | SHA-256 объединённого входа |
|---|---|
| `validateModules=true`, `validateResDir=false` | `5399b2cf06f2adff380ef6057d49d38ae867af14e73f7d7c5d5a993eddb1e196` |
| `validateModules=true`, `validateResDir=true` | `2e3ce02dab571cb963e176ad36ec517c98143db716ae90423bae7fe84a2dcb4a` |

Первый вариант побайтово совпал с объединённым входом, использованным при выпуске
beta.2. Для контрольного запуска требуется именно этот вариант; одинакового номера
версии недостаточно для воспроизведения исследуемого артефакта.

Выданный beta.2 APK имеет SHA-256
`9849a1ebf0bdb7ec41256fc1545f73852e180c7515c171b46cce4e9183884afc`.
Сертификат beta.1 и beta.2 одинаков и отличается от оригинального сертификата.
Это учитывается отдельным контрольным вариантом с одной переподписью.

## Manifest, ZIP, ресурсы и native-код

- Сохранены все 18 файлов `lib/arm64-v8a/*.so`; их SHA-256 совпадают с исходным ABI split.
  Среди них 16 ELF-библиотек и два SDK payload/marker, подробнее ниже.
- `extractNativeLibs=true` был задан в оригинале и сохранён. Native-файлы были и
  остались сжатыми в ZIP; отсутствие их ZIP-выравнивания на 4/16 КБ в таком режиме
  само по себе не является доказательством ошибки упаковки.
- Атрибуты `application` и наборы activities/providers/services/receivers совпали.
  Из корневого manifest убраны `requiredSplitTypes` и `splitTypes` при сборке одного APK.
- Объединение исходных `assets/`, `lib/`, `res/` содержит 4 443 записи без конфликтов
  одинаковых имён с разными байтами. В beta.2 удалён служебный `res/xml/splits0.xml`,
  добавлен `assets/art-profile/baseline.prof`, переписаны два dexopt baseline profile.
  Все остальные содержательные ZIP-записи этих каталогов побайтово сохранены.
- Семантическое сравнение ARSC: 20 920 исходных конфигураций ресурсов и 20 919
  итоговых. Удалена только запись `splits0`; неожиданных изменений, добавлений
  или конфликтов значений не обнаружено. Идентификаторы оставшихся ресурсов сохранены.

При проверке ARSC необходимо учитывать `localeScript`, `localeVariant` и расширение
конфигурации. Стандартное сравнение `ARSCResTableConfig` в используемом androguard
не включает эти поля. Без их добавления разные узбекские конфигурации сливаются
в один ключ, что даёт ложные различия после перестановки таблицы. В этой проверке
полный ключ конфигурации задан до построения словаря ресурсов.

Эти результаты ограничивают круг возможных причин. Они не подтверждают правильную
загрузку native-кода на конкретном устройстве или успешную обработку ART profiles.

## ELF-проверка после сообщения об Android 16

Дополнительно прочитаны ELF headers, program headers и GNU BuildId из `PT_NOTE`.
Полные значения и отдельные SHA-256 исходника/кандидата сохранены в
[`aliexpress-native-elf-evidence.json`](aliexpress-native-elf-evidence.json).

| Проверка | Результат исходного ARM64 split и beta.2 |
|---|---|
| Файлы `lib/arm64-v8a/*.so` | 18; отсутствующих, дополнительных и изменённых файлов нет |
| ELF class / machine | Все 16 ELF имеют 64-битный формат и `EM_AARCH64=183` |
| LOAD alignment | 15 ELF имеют `p_align=16384`; `libAPSE_5.0.6.so` — `65536` |
| Соответствие смещений LOAD | Во всех сегментах `p_vaddr % 16384 == p_offset % 16384` |
| Остальные два файла | `libsgmain.so` начинается с ZIP magic; `libsgmainso.version.so` — 16-байтовый marker. Оба присутствуют в оригинале с теми же байтами |

GNU `readelf` 2.44 независимо подтвердил массивы LOAD alignment всех 16 ELF и
BuildId 15 из них. Для исходного `libsgmainso-6.7.260105.so` обычное чтение notes
через section headers завершается ошибкой структуры секций; наш инструмент читает
notes через program headers. Этот файл побайтово сохранён из оригинала, поэтому
такое сообщение `readelf` не является новым дефектом патча.

Android 16 поддерживает режим совместимости для некоторых приложений с 4-КБ ELF
на устройствах с 16-КБ страницами. Версия Android сама по себе не определяет
размер страницы устройства; его проверяют командой `adb shell getconf PAGE_SIZE`.
См. официальные документы об [изменениях Android 16](https://developer.android.com/about/versions/16/behavior-changes-all)
и [размере страниц](https://developer.android.com/guide/practices/page-sizes).

У этих 16 ELF уже есть требуемое структурное выравнивание на 16 КБ, а сжатые файлы
извлекаются благодаря исходному `extractNativeLibs=true`. Простая гипотеза о
подмене ARM64 на 32-битные библиотеки или потере 16-КБ ELF alignment не
подтверждается. Это не проверяет код внутри native-библиотек, их динамическую
инициализацию, самопроверки или обращения к памяти. Для найденного `SIGSEGV`
по-прежнему нужны PC/backtrace и имя библиотеки; BuildId из evidence поможет
сопоставить стек с конкретным входным файлом.

## Файлы комплекта и форма split-установки — разные проверки

Сохранение файлов внутри объединённого APK не сохраняет сведения Android об
отдельно установленных split APK. По
[контракту ApplicationInfo](https://developer.android.com/reference/android/content/pm/ApplicationInfo)
`sourceDir` указывает на base APK, а `splitSourceDirs` и `splitNames` могут быть
`null`, когда отдельных splits нет. Поэтому гипотезу о потерянных файлах следует
отличать от зависимости кода от формы установки.

В исходном DEX найдены **51 метод и 69 прямых ссылок**, относящихся к выбранным
операциям: 30 вызовов загрузки native-библиотек, 13 чтений APK/native-путей,
два чтения split-полей, девять обращений к созданию WebView/его package и
15 вызовов `CookieManager.getInstance()`. Все 51 метода имеют одинаковые полные
канонические SHA-256 в исходнике и beta.2. Точных обращений к `getSplitNames`,
`createContextForSplit`, `splitPublicSourceDirs` и выбранных строк reflection
не найдено. Это проверка прямых DEX-ссылок; native, динамически собранные имена и
загружаемый код ею не покрываются.

Полные дескрипторы, fingerprints, индексы инструкций, границы try/handler и
короткие подтверждающие фрагменты находятся в
[`aliexpress-installation-evidence.json`](aliexpress-installation-evidence.json).

### Обработка `splitNames`

`Ls8e;->i(Context, boolean)` читает `PackageInfo.splitNames`. При `null` он создаёт
пустой `ArrayList`; прямого разыменования отсутствующего массива в этой ветке нет.
Его caller `Ls8e;->j(Context, boolean)` связывает этот код с Google Play
SplitCompat и перехватывает `Exception`, пишет сообщение об ошибке установки
дополнительных splits и возвращает `false`. Оба метода сохранены в beta.2.

Fingerprint метода, читающего `splitNames`:
`96af270dd87559eba24eae3aaff1be97a5c4699aff19baaaca037122e654ac0c`.

### Извлечение SDK native-библиотеки и `splitSourceDirs`

Метод `com.alibaba.wireless.security.framework.e.a(String, String, File, String,
boolean)` сначала проверяет имеющиеся файлы и пробует извлечение из переданного
APK-пути. Если это не удалось, он вызывает тот же ZIP helper для
`ApplicationInfo.sourceDir`. Только после неуспеха этого шага код переходит к
`splitSourceDirs`.

ZIP helper ищет записи `lib/<ABI>/<имя файла>` для списка `armeabi`,
`armeabi-v7a`, `x86`, `arm64-v8a`, `x86_64`. Caller формирует имя native plugin как
`libsg<plugin>so-<version>.so`. В оригинальном ARM64 split, объединённом входе и
beta.2 одинаковы все три SG payload-файла, включая
`lib/arm64-v8a/libsgmainso-6.7.260105.so`. Это непустая ZIP-запись по пути,
который соответствует проверенному шаблону поиска.

Статические условия неуспешного извлечения включают отсутствие подходящей записи,
пустую/непринятую запись, ошибку чтения ZIP, записи временного файла, несовпадение
размера или неудачный `renameTo`. Успешность записи в каталог приложения на
реальном устройстве этой проверкой не наблюдалась.

Есть конкретная зависимость fallback от формы установки: после неуспеха
`sourceDir`-извлечения код выполняет `array-length` для `splitSourceDirs` без
промежуточной проверки на `null`. Но эта инструкция находится внутри catch-all
области. При завершении обработчика исключения метод возвращает `false`.
Fingerprint полного метода:
`f7a10c0719998d9d51044dae81f83f909e3a8baa17499705c548ca4cf53d564b`.

Прямой caller проверяет возвращённое значение. В ветке `false` он создаёт
Java `SecException(107)`, выполняет cleanup и перебрасывает исключение.
Прямого native-вызова с нулевым указателем в этой ветке не обнаружено.
Восемь исследованных методов loader/helper/caller имеют одинаковые fingerprints
до и после патчинга.

Это полезная диагностическая гипотеза, но не доказанная причина сбоя. В коде есть
поиск в base APK до обращения к splits, а нужные предоставленные SG-файлы находятся
и в объединённом APK. Поэтому неизменённый DEX не доказывает, что такой APK
обязательно должен отвергаться. Не установлено, выполнялся ли fallback на realme,
какое имя файла запрашивалось в этот момент и как ошибка могла дойти до наблюдаемого
`SIGSEGV`. Наличие SDK или `SecException` также не доказывает anti-tamper причину.

### WebView

Неизменённый `AEApp.G()` непосредственно вызывает `CookieManager.getInstance()`
при инициализации. Неизменённый `com.aliexpress.aer.core.cookie.a.b(Context)`
проверяет WebView package и содержит ранее описанные ветви Java-завершения процесса.
Идентичность установленного WebView provider — отдельное свойство среды; Android
предоставляет для его определения
[`getCurrentWebViewPackage()`](https://developer.android.com/reference/android/webkit/WebView).
Наличие этих вызовов не подтверждает исправность native-инициализации WebView на
устройстве. Имеющийся пользовательский crash fragment не позволяет назначить
WebView причиной падения.

## Полный методный diff оригинала и beta.2

Каноническая форма учитывает флаги метода, число регистров, opcode, регистры,
разрешённые ссылки, литералы, цели переходов и границы try/handler. Прямые цели
переходов представлены индексами инструкций, switch payload сохраняет относительные
смещения. Форма не включает debug-информацию и аннотации. Все методы базового APK сопоставлены по полным DEX
дескрипторам; configuration split не содержат DEX.

| Категория | Количество |
|---|---:|
| Методы оригинала | 323 128 |
| Методы beta.2 | 323 134 |
| Изменённые существующие методы | 123 |
| Добавленные методы | 6 |
| Удалённые методы | 0 |
| Изменения telemetry entrypoints с ранним возвратом | 99 |
| AppMetrica setters, аргумент `false` | 5 |
| AppMetrica config constructors, gate перед возвратом | 5 |
| Методы с typed NetworkCapabilities guards | 14 |

Последние четыре строки делят 123 изменённых метода по фактическому преобразованию.
В 14 VPN-методах находятся 29 замен вызовов: 25 `hasTransport` и 4 `hasCapability`.
Один такой метод расположен внутри AppMetrica, поэтому группировка только по имени
SDK-пакета не совпадает с группировкой по применённому патчу.

Добавлены пять методов `VpnMask` и конструктор пустого generated `R`. Прямого
изменения кода инициализации `AliExpressApp`, `AEApp`, `BaseInitApplication`,
загрузчиков WebView или SecurityGuard этим профилем не обнаружено.

Внутри приложения подтверждены собственные VPN API-проверки:

- `ru.aliexpress.buyer.aer.vpn.core.VpnDetector.d(ConnectivityManager, Network)`;
- `VpnDetector$isVpnConnectedFlow$1$a.onCapabilitiesChanged(Network, NetworkCapabilities)`.

Их вызовы `hasTransport(4)` обработаны. В AliExpress не найдено доказанных `Map.put`
VPN-сценариев, подходящих типизированному telemetry matcher; этот патч не переписал
такие записи. Изменения остальных NetworkCapabilities-вызовов сохраняют исходное
поведение Android для аргументов, отличных от VPN-констант.

## Подтверждённые условия завершения процесса

Статически найдены следующие ветви. Они присутствовали до патчинга и не были
изменены в beta.2. Наличие ветви не означает, что именно она выполнилась на устройстве.

| Метод | Наблюдаемое условие / действие |
|---|---|
| `com.aliexpress.module.launcher.BaseInitApplication.D()` | `getResources()==null` → `Process.killProcess(myPid())` |
| `com.aliexpress.aer.core.cookie.a.b(Context)` | Отсутствие пакета WebView → обработка ошибки и `System.exit(0)` |
| Тот же метод | `MissingWebViewPackageException` и некоторые другие ошибки CookieManager → завершение процесса |
| `yla.r()` | Неинициализированный context внутри image-loader singleton → `Process.killProcess(myPid())` |

В составе есть SecurityGuard и native-библиотеки `libsgmain*`, `libsigner`, `libverify`.
Это основание включить переподпись в контрольную матрицу, но не доказательство
anti-tamper причины конкретного вылета. Произвольный обход этих механизмов до
локализации ошибки не добавлялся.

## Контрольная матрица запуска

У всех вариантов должен быть одинаковый чистый профиль Android и одинаковые
WebView, сеть, разрешения и момент наблюдения. Аккаунт и платёжные данные для
проверки начального запуска не нужны.

| Вариант | Что отделяет |
|---|---|
| Оригинальные три split APK, оригинальная подпись | Поддержку исходного приложения тестовым окружением |
| Те же три split APK, только тестовая подпись | Реакцию приложения на переподпись |
| Объединённый APK без патчей, тестовая подпись | Последствия объединения split-комплекта |
| Выданный beta.2 APK | Последствия выбранного набора патчей |

Если оригинал не запускается в выбранном окружении, его сбой нельзя использовать
как доказательство дефекта патчей. Если отличаются только патченные варианты,
следующий шаг — разделить privacy и VPN, затем конкретные изменения внутри
сработавшей группы. Для каждого запуска нужны `am start`, состояние процесса,
AndroidRuntime/crash buffer и фактический экран; одного exit code команды установки
недостаточно.

Результат пользовательского запуска связывается с SHA-256 APK, моделью устройства,
Android, WebView и конкретным действием. До получения воспроизводимого stack trace
или контролируемого differential результата эта проблема остаётся открытой.

### Полученный CI-контроль на API 30 и API 36

В CI все четыре варианта установились, включая исходные splits с оригинальной
vendor-подписью. Однако стабильного исходного baseline нет: оригинал также
завершается native `SIGSEGV / SEGV_ACCERR` в потоке `ubw_thread`. На API 36 в
backtrace присутствуют `libndk_translation.so`, `libnative_bridge_vdso.so` и
`libsgmainso-6.7.260105.so` при ARM64-трансляции в x86_64 эмуляторе.

Это ограничивает применимость данного окружения и не позволяет изолировать
регрессию патча или слияния. CI-сбой нельзя отождествлять с пользовательским
`SEGV_MAPERR` по адресу `0x0` на realme: отличается среда, signal code и имеющиеся
диагностические данные. В patched case запускался именно beta.2, а не beta.3.
Публичный разбор и источники результатов —
[`android-ci-diagnosis.md`](android-ci-diagnosis.md) и
[`android-ci-diagnosis.json`](android-ci-diagnosis.json).

## Воспроизведение статической части

Методный diff и поиск startup sites доступны как независимые read-only инструменты:

```bash
java -m jdk.compiler/com.sun.tools.javac.Main \
  -cp morphe-desktop-2.6.0-all.jar -d audit-classes \
  scripts/java/ApkMethodDiff.java scripts/java/ApkStartupSites.java
java -Xmx2g -cp morphe-desktop-2.6.0-all.jar:audit-classes \
  ApkMethodDiff original-base.apk beta-vpn.apk method-diff.jsonl
java -Xmx1g -cp morphe-desktop-2.6.0-all.jar:audit-classes \
  ApkStartupSites original-base.apk > startup-sites.jsonl
```

Сравнение resource table воспроизводит `scripts/compare_apk_resources.py`.
Проверенная зависимость — `androguard==4.1.4`; скрипт корректирует идентичность
конфигураций только внутри своего процесса и не меняет установленную библиотеку:

```bash
python scripts/compare_apk_resources.py \
  --original original-base.apk original-arm64.apk original-xxxhdpi.apk \
  --patched beta-vpn.apk --output resource-comparison.json
```

Native ELF-аудит использует только стандартную библиотеку Python и не исполняет
код APK:

```bash
python scripts/audit_native_elf.py original-arm64.apk \
  --compare beta-vpn.apk --output native-elf-evidence.json
```

Прямые DEX-ссылки и fingerprints выбранных методов можно получить без изменения
APK. Оба helper используют `ApkMethodDiff` из примера выше:

```bash
java -m jdk.compiler/com.sun.tools.javac.Main \
  -cp morphe-desktop-2.6.0-all.jar:audit-classes -d audit-classes \
  scripts/java/ApkInstallationSites.java scripts/java/ApkMethodContexts.java
java -Xmx768m -cp morphe-desktop-2.6.0-all.jar:audit-classes \
  ApkInstallationSites original-base.apk > installation-sites.jsonl
java -Xmx768m -cp morphe-desktop-2.6.0-all.jar:audit-classes \
  ApkMethodContexts original-base.apk 'Ls8e;->i(Landroid/content/Context;Z)V' \
  > selected-methods.jsonl
```

По умолчанию эти два инструмента выводят дескрипторы, ссылки и hashes. Флаг
`--private-details` добавляет полный канонический код и предназначен для локального
анализа: такой вывод может включать встроенные в приложение конфигурационные строки.

Полный локальный diff может содержать декодированные фрагменты приложения. В
публичном evidence сохранены дескрипторы, типы преобразований и хеши, без такого
вывода и без APK.
