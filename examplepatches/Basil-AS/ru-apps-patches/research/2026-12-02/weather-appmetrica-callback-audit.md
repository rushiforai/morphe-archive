# Weather 26.11.32: проверка гипотезы о потерянном callback AppMetrica

**Исторический статический снимок.** В [последующем контроле переподписи](weather-resigning-startup.md) блокер воспроизведён без патчей, Morphe rebuild и Музыки. Конкретный механизм не установлен; остальные шесть подготовленных кандидатов не запускались. Ниже сохранены исходные статические наблюдения для указанных APK, без переноса на них чужого runtime-результата.

**Прямая гипотеза «патч аналитики заглушил callback и из-за этого Splash ждёт бесконечно» не подтверждена проверенным кодом.** В существующем beta3 APK 36 проверенных методов activation, запроса, callback и конкретной цепочки ожидания имеют те же канонические SHA-256, что и в оригинале. Косвенное влияние `dataSendingEnabled=false` на работу SDK остаётся непроверенным.

Это статический read-only разбор уже существующих файлов, без запуска, сборки или изменения APK. Полные дескрипторы, fingerprints и индексы инструкций сохранены в [машиночитаемом отчёте](weather-appmetrica-callback-audit.json).

## Точные входы

| Файл | SHA-256 |
|---|---|
| `ru.yandex.weatherplugin-26.11.32.apk`, versionCode `260110032` | `3688b6b119e4e9e380f2cc7e00b3092e89d37328c19d4ab605baa902d57d9fbf` |
| `ru.yandex.weatherplugin-26.11.32-beta3.apk` | `9614ec413a1bd0d40822333cb8a237835b1cfceeeb7b55b408215f710a4521e2` |

Проверенный APK создан локальным bundle `afb8920d59b423ad8b725071f79e801cb52792930ec1f06292fd624c47b4f475` из source commit `31284f954a57913df07caa4dc8f55b91aa314b57`. Выбраны шесть патчей, перечисленных в JSON; статус и ограничения общего статического прогона см. в [сводке APK](apk-build-validation.md). Зависание в отдельном CI runtime-прогоне наблюдалось у другого файла: SHA-256 `a9538d820742c6c4b6586f0fb7b9d429a5cb55f7eed90f3649a665c2ee1e9f90`, bundle `59eedb477f341caafca7f62da508c7dc67f892355a50e7f048afe178fc136b1c`. Этот CI APK данным аудитом не скачивался и не сравнивался. Его наблюдения зафиксированы отдельно в [runtime-отчёте](yandex-original-patched-api36.json); fingerprints ниже относятся к локальному файлу `9614…`.

## Что реально изменено

Из 207 изменённых методов 185 находятся в пространстве имён AppMetrica:

| Изменение | Методов |
|---|---:|
| Возврат из `report*` / `sendEventsBuffer` | 170 |
| Аргумент `setDataSendingEnabled` принудительно `false` | 8 |
| `dataSendingEnabled=false` перед выходом из config constructor | 6 |
| Сетевой helper, затронутый отдельным VPN-патчем | 1 |

`AppMetrica.activate`, `activateReporter`, `requestStartupParams`, оба deferred-deeplink API и синхронные `getUuid`/`getDeviceId` не заглушены. Это проверено по фактическому original/patched DEX, а не только по тексту [патча](../../patches/src/main/kotlin/app/privacy/patches/analytics/jl4ctuk/DisableAnalyticsDependency.kt).

## Найденное ожидание и его вызывающий код

`Lujp.a(Lzw4;)` действительно создаёт continuation `Luo2`, оборачивает его в `Lhdq`, вызывает `AppMetrica.requestStartupParams` и приостанавливает coroutine. Однако дальнейший разбор показывает существенные ограничения этой гипотезы:

1. `Lhdq.onReceive` при активной continuation вызывает `resumeWith` с результатом; `onRequestError` делает то же с ошибкой. Оба обработчика целиком сохранены.
2. Цепочка запроса проходит через неизменённые `AppMetrica.requestStartupParams`, `M1.a(...)`, runnable `A1.run()` и SDK callback dispatch `ep.a(Bundle, StartupParamsCallback)`.
3. `Lsjr.b()` получает текущие `getUuid`/`getDeviceId`, формирует `Ltlq`, запускает `Lp2r → Lduq → Lujp` в отдельном coroutine scope и **сразу возвращает** текущий `Ltlq`. Здесь нет ожидания завершения job перед возвратом вызывающему коду.
4. В `Lp2r.invokeSuspend` запрос дополнительно передаётся timeout wrapper `Lslm.c` с литералом `30000`. Wrapper создаёт timeout coroutine и возвращает `null` при собственном timeout. Этот статический факт не является измерением фактического времени ожидания.

Две интеграции Varioqub также вызывают `requestStartupParams`. Их четыре обработчика успешного ответа/ошибки сохранены: они пересылают результат через `AdapterIdentifiersCallback.onSuccess` или `onError`. Всего прямых callers `requestStartupParams` пять: эти два адаптера, `Lujp.a` и два внутренних адаптера AppMetrica `U0`.

## Проверка реальных startup tasks

После определения startup barrier дополнительно разобраны три связанные с аналитикой задачи приложения:

| Задача | Что делает исходный код | Что установлено |
|---|---|---|
| `InitMetrica`, `Lm3b.a → Lvud.g` | Вызывает `AppMetricaYandex.initialize`, затем `AppMetricaYandex.requestStartupParams` с `Lpvd`; после запроса продолжает собственную инициализацию | Оба `Lpvd` callback только формируют и записывают диагностические сообщения. Они не меняют startup completion flow и не возобновляют continuation. Прямого ожидания их ответа в вызывающем коде нет. |
| `InitVarioqub`, `Lq3b.a` | Вызывает void `Varioqub.init` и возвращает `Unit` | Entry point не передаёт continuation в SDK и не содержит ожидания его callback. Возможное внутреннее блокирование неизменённого `init` этим не исключено. |
| `SetUserIdInMetrica`, `Laej.a` | Ждёт первый элемент account flow; `Llb1.b/a` читают и записывают сохранённый ID через `Lbfj`, затем вызывается `AppMetricaYandex.setUserInfo` | Найденные suspend-точки относятся к account flow и хранилищу. После вызова `setUserInfo` возвращается `Unit`; callback SDK здесь не ожидается. |

Эти entry points, `Lvud.g`, оба `Llb1` helper, Yandex-специфичные facade и `Lpvd` callbacks также включены в проверку **36/36 неизменённых канонических методов**. Равенство тела `initialize` или `init` не означает отсутствия блокировки внутри SDK при изменённых настройках; такую более широкую гипотезу статический разбор не доказал и не опроверг.

## Что из этого следует

В проверенной цепочке нет удаления activation, запроса или callback. Найденный app-owned запрос идентификаторов выполняется в фоне; прямую зависимость выхода со Splash от его завершения этот разбор не установил. Нельзя объявить потерянный callback причиной наблюдаемого зависания на основании наличия SDK или одного suspend-вызова.

Одновременно патч меняет настройки SDK: `dataSendingEnabled` становится `false`. Одинаковый код callback не доказывает одинаковое поведение всей инициализации при другом значении настройки. Для проверки этого отдельного предположения нужен контролируемый runtime-вариант, отделяющий подпись/manifest от патча аналитики. Этот отчёт не утверждает, что AppMetrica полностью исключена из причин, что все динамические пути проверены или что запуск Погоды исправлен.
