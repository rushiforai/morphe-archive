# Исследование APK и точные beta-профили — 2026-12-02

**Итоговый статический корпус: 26 наборов package/versionCode, 25 пакетов,
43 уникальных исходных APK и 26 подписанных результатов с `static_pass`.**
Подтверждена сохранность файлов и структуры в описанной области проверки.
Рабочие экраны, авторизация, платежи, push и поведение с VPN требуют отдельных испытаний.

Новый набор начался с 19 пользовательских вложений: 15 пакетов, 16 версий.
МТС и Сбер были присланы только как ARM64 config splits. Точные недостающие base/configs
получены из официального RuStore; повторно скачанные ARM64 файлы совпали с присланными по SHA.
Полные новые комплекты содержат 23 уникальных файла. К ним добавлены 10 прежних наборов
из 20 исходных файлов. Две версии Погоды учтены отдельно.

## Подтверждённый итог beta.3

| Область | Результат |
|---|---|
| Полный не-DEX payload | 249 199 исходных ZIP entries; 19 538/19 538 дополнительных файлов SDK сохранены, необъяснённых изменений нет |
| Native | 1069 entries `lib/<ABI>/*.so` сохранены побайтово |
| Ресурсы | 228 532 res/assets entries сохранены относительно patch input; ART profiles учтены отдельно |
| Merge и DEX | 8 проверок значений ARSC для split merge; 0 удалённых исходных DEX-методов |
| Происхождение | 15 standalone `31284` + 10 CI `31284` + 1 новый Пэй CI `6716` |
| Проверки кода | 103 JVM и 63 Python PASS на CI `74dd3a6b`; предыдущий `7252394` с 56 Python сохранён как история |

[Общая сводка 26 сборок](apk-build-validation.md) и [машинный отчёт](apk-build-validation.json)
содержат точные input/output SHA, profiles, signer, bundle/source и validator provenance.
[Аудит новых 16 APK](apk-payload-audit.md) и [прежних 10 APK](previous-apk-payload-audit.md)
проверяют весь учитываемый ZIP payload, включая корневые SDK resources и `META-INF/services`.
Исходные методы не удалены; полная семантическая идентичность финального `resources.arsc`
и успешная проверка Android runtime verifier этим результатом не заявляются.

На API 36 прошли пять [контролей совместной установки Погоды и оригинальной Музыки](yandex-install-conflict.md).
В [прямом сравнении](yandex-original-patched-api36.json) оригинал дошёл до `ContainerActivity`
и экрана первого запуска, а патченный контроль 60 секунд оставался на `SplashActivity`.
Оба процесса были живы, crash buffers успешно очищены/прочитаны и остались пустыми.
Последующий [контроль без Музыки](weather-resigning-startup.md) воспроизвёл тот же стартовый
блокер уже на переподписанном оригинале, без патчей и Morphe rebuild. Оригинал достиг
`ContainerActivity`; все 5104 несигнатурных ZIP entries переподписанного APK, включая 155
SDK entries в `META-INF`, совпали. Конкретный SDK, проверка сертификата или ответ сервера
причиной не установлены. Матрица остановилась после двух наблюдений; остальные шесть
подготовленных кандидатов не запускались. Рабочая модифицированная Погода не заявляется.
[AppsFlyer no-op proof](weather-appsflyer-callback-audit.md) исключает конкретную гипотезу
подавленного этим патчем callback в Погоде. AliExpress на realme остаётся нерешённым:
[Android CI](android-ci-diagnosis.md) ограничен падением самого оригинала в native translation.

## Где находятся результаты

| Материал | Что он доказывает |
|---|---|
| [apk-build-validation.md](apk-build-validation.md) | Все 26 актуальных сборок, 43 исходника, точные profiles и происхождение 15+10+1 |
| [previous-patch-profiles.json](previous-patch-profiles.json) | Профили прежних десяти наборов, включая новый Пэй |
| [apk-inventory.json](apk-inventory.json.gz) | Каждый входной файл: SHA, размер, package/version/code, split, SDK levels, manifest, permissions/components, DEX/native SHA, ELF ABI, извлечённые сертификаты и отдельное поле signature verification |
| [corpus.md](corpus.md) | Детальный разбор Ozon, Ozon Bank, 2GIS, Госуслуг, Mir Pay, Сбера, ВТБ, МТС и МегаФона; ограничения безопасного патчинга |
| [corpus-evidence.json](corpus-evidence.json.gz) | SDK presence и точные caller/callee references для всех 16 base APK, выбранные тела методов, native loader sites, привязка к SHA |
| [sdk-entrypoints.json](sdk-entrypoints.json.gz) | Реальные SDK facade/implementation signatures; различие отсутствующего SDK и SDK с изменённым API |
| [network-security.json](network-security.json) | Декодированные Android network-security XML девяти приложений; manifest flag не подменяет итоговый resource config |
| [official-sources.json](official-sources.json) | Первичные RuStore URLs/versionId, metadata и явно отмеченная проверка скачанного тела; APK здесь не размещаются |
| [patch-profiles.json](patch-profiles.json) | Все 16 конкретных beta-профилей без локальных путей и ключей |
| [yandex-ads.md](yandex-ads.md) | Сравнение старой и новой Погоды, переносимые и непереносимые рекламные механизмы |
| [yandex-mail-maps.md](yandex-mail-maps.md) | Точные рекламные boundaries Почты/Карт; подписка и рекламная конфигурация разграничены |
| [yandex-install-conflict.md](yandex-install-conflict.md) | Подтверждённая причина конфликта custom permission при переподписи; ограниченный способ устранения |
| [app-vpn-extensions.md](app-vpn-extensions.md) | App-specific interface paths и Ozon `x-ad-params`, пропускаемые одними только typed Android guards |
| [ozon-ad-consumer-proof.json](ozon-ad-consumer-proof.json) | Потребитель четырёх Ozon ad mappers: отказ `canMap` приводит к штатному пустому результату, а не к требованию первого mapper |
| [android-ci-diagnosis.md](android-ci-diagnosis.md) | Реальные API 30/36 install/launch observations: исходный AliExpress также падает в среде native translation |
| [ci-local-build-comparison.md](ci-local-build-comparison.md) | Сравнение CI и standalone MPP: 2787 DEX методов без различий, совпадающие catalogue и extensions; отдельные metadata/ZIP отличия |
| [apk-payload-audit.md](apk-payload-audit.md) | Полный не-DEX payload всех 16 APK, включая ранее не охваченные SDK resources и META-INF/services |
| [previous-apk-payload-audit.md](previous-apk-payload-audit.md) | Полный не-DEX payload прежних 10 APK, включая пересобранный Пэй |
| [resource-string-decoding.md](resource-string-decoding.md) | Строгое сопоставление UTF-8/парной CESU-8 формы строк; исправление false positive Whoosh |
| [yandex-coinstallation-api36.json](yandex-coinstallation-api36.json) | Пять реальных controls совместной установки и отдельное ограниченное наблюдение Splash |
| [weather-resigning-startup.md](weather-resigning-startup.md) | Последний runtime-контроль: оригинал без Музыки достигает Container, переподписанный оригинал без патчей остаётся на Splash |
| [weather-resigning-startup-api36.json](weather-resigning-startup-api36.json) | Точный sanitized отчёт двух выполненных наблюдений и подготовки восьми кандидатов |
| [weather-resigning-startup-provenance.json](weather-resigning-startup-provenance.json) | CI run/job/commits, artifact SHA, точные input/output SHA и границы причинного вывода |
| [weather-resigning-packaging-audit.json](weather-resigning-packaging-audit.json) | Сохранность compressed bytes/flags и 16 KiB native alignment у отдельного локального контроля; это другой APK, не CI runtime-файл |
| [weather-appsflyer-callback-audit.md](weather-appsflyer-callback-audit.md) | Исторический статический снимок: AppsFlyer отсутствует, выбранный патч завершился no-op |
| [aliexpress-crash.md](aliexpress-crash.md) | Отдельный анализ AliExpress: исходные splits, merge/re-sign/patch layers и воспроизводимость вылета |

Исследовательские JSON не содержат APK, private keystore, паролей или локальных
абсолютных путей. SDK metadata с возможными application keys хранится как тип
значения и SHA; наличие такой записи не считается наблюдением сетевой отправки.

## Результат по каждому новому набору

«Базовый профиль» ниже означает `Disable AppsFlyer`, `Disable analytics libraries`,
`Spoof VPN status`, `Spoof VPN telemetry field`. Некоторые его части могут быть
безопасным no-op: поле applicability в JSON указывает найденные реальные точки.
Список выбранных патчей не является итогом runtime теста.

| Приложение / versionCode | Конкретное изменение поверх базового профиля | Существенная граница результата |
|---|---|---|
| 2GIS **7.32.0.641.22** / `282010641` | Два точных interface detectors: собственный `DeviceState` и AppsFlyer alias | Реальная map-реклама находится также в native core; подтверждённого универсального выключателя pins нет |
| МегаФон **4.71.0** / `42400552` | Базовый профиль; AppMetrica/MyTracker подтверждены app-origin callers | AppsFlyer отсутствует; рекламный UI gate отдельно не подтверждён |
| Мой МТС **6.81** / `150810035` | Восстановлен полный base+ARM64+xxxhdpi+ru; AppsFlyer/AppMetrica и общий tunnel-name matcher | IP/network enumeration используется также в SSO, WebView confirmation и 3DS; не удаляется повсюду |
| Mir Pay **1.66.5.350** / `415` | Видимый AppMetrica и Java network path; Firebase flags частично уже false в исходнике | 2044 из 2069 видимых классов — AppMetrica; `ProtectedMirApplication` загружает `libgp`. Переподпись, native checks и платежи не доказаны |
| Ozon **19.45.0** / `2733` | 4 ad-mapper predicates, AppsFlyer tunnel comparison, точный `scoped` header sink | Старый широкий ad/checkout patch на эту версию не распространён; checkout и все рекламные поверхности требуют runtime проверки |
| Ozon Bank **19.45.0** / `16030356` | `scoped` serialization в `x-ad-params` | Нет AppMetrica/MyTracker facades; общие analytics flags не равны удалению собственных telemetry modules или promo UI |
| Госуслуги **28.0.1.9934-rustore** / `9934` | Базовый профиль с сохранением AppMetrica activation | Криптография, документы, авторизация и native paths не проверяются существованием SDK-классов |
| Сбер **17.15.0** / `2026062517` | Получен base; exact `getByName("tun0")` detector | AppsFlyer/AppMetrica/MyTracker marker classes отсутствуют; есть Firebase flags и собственные/нативные подсистемы. Kaspersky UI removal на новую версию не включён |
| ВТБ **20.22.0.3** / `2090141620` | Базовый профиль; AppMetrica wrapper подтверждён | Нет доказанного рекламного UI gate; crypto, biometrics и цифровой рубль не подвергаются общим заглушкам |
| Яндекс Почта **9.33.0** / `127238` | `Disable Yandex Mail ad availability`; credential permission fix | Использованы конечные ad-availability результаты, не IAP entitlement; account/SSO требуют проверки |
| Яндекс Музыка **2026.11.3 #173.1rur** / `24026582` | Базовый профиль; credential permission fix | Подписка/платный контент не меняются; отдельное рекламное правило этой версии не заявлено |
| Яндекс Электрички **3.75.0** / `35000067` | Базовый профиль; credential permission fix | Наличие Yandex Ads SDK не доказывает безопасный общий ad gate |
| Яндекс Go **5.98.6** / `30128766` | Базовый профиль; credential permission fix | AppMetrica/Adjust/Yandex Ads presence не означает, что весь SDK можно безопасно удалить; заказ поездки не проверен |
| Яндекс Погода **25.8.20** / `250080020` | `Disable Yandex Weather ads`; credential permission fix | Старый пользовательский вход; официальный исторический download URL не подтверждён |
| Яндекс Погода **26.11.32** / `260110032` | Точный современный профиль `Disable Yandex Weather ads`; credential permission fix | Startup-блокер воспроизведён уже на переподписанном оригинале без патчей; рабочий модифицированный APK и отсутствие рекламы не подтверждены |
| Яндекс Карты **31.1.5** / `739740290` | `Disable Yandex Maps advert layers`; exact AppsFlyer 7 stopped-state path; credential permission fix | Три обычных ad-layer flags, не все баннеры; AppMetrica/native/серверная логика остаётся отдельной областью проверки |

### AppsFlyer: исправлена несовместимость нового API

В пяти новых APK подтверждена прежняя concrete signature
`start(Context, String, AppsFlyerRequestListener)`. В Картах 31.1.5 SDK 7.0.1.386
использует другой listener package и два overload: `start()` / `start(listener)`.
Старый patch должен был отклонить эту форму, а не молча объявить успех.

Новое точное расширение сохраняет `init`, session-ready checks, session state,
queued requests и callback paths. По восьми method fingerprints подтверждён
внутренний stopped-state getter. Меняется только его нормальный результат;
исходные state/parity writes и throw path остаются. SDK самостоятельно выдаёт
`onError(11, ...)` в проверенном stopped-request path. Подмена успешного callback
не производится. Это подробно зафиксировано в
[maps-appsflyer7.json](maps-appsflyer7.json.gz), а не обобщено на произвольные SDK 7.

### Аналитика и функциональные SDK

Присутствие Firebase/Huawei/RuStore не означает, что весь namespace относится
к рекламе. Push, авторизация, установка и аналитика используют разные API.
В Сбере, Ozon и Ozon Bank отсутствие AppMetrica/MyTracker означает, что общий
analytics patch не выключает их несуществующие facades; остаются manifest
collection flags и другие отдельно подтверждённые SDK. Mir Pay содержит
видимый AppMetrica вокруг защищённого приложения: исследовать его полностью
только Java-инструментом невозможно.

### Установка Яндекса рядом с оригинальными приложениями

В восьми версиях семи Yandex-пакетов, включая Пэй 0.248.2, проверена собственная декларация
`com.yandex.permission.READ_CREDENTIALS` с `signature` protection level.
После переподписи этот общий permission name может конфликтовать с уже
установленным оригинальным приложением. `Fix Yandex credential permission conflict`
удаляет только точную собственную декларацию. Запрашиваемое permission и
component/provider access gates сохраняются. Новая подпись не приобретает
права оригинальной и не получает обещание работающего межприложенного SSO.
Требование удалять Метро не используется как способ обхода конфликта.
Пэй пересобран с CI bundle `6716`, permission fix и проверками payload; актуальный SHA
зафиксирован в [общем отчёте](apk-build-validation.md). Пять controls на API 36
подтвердили установку Погоды рядом с Музыкой, а остальные сочетания требуют отдельных проверок.

## Проверки сборочного пути

`scripts/build_apk_corpus.py` принимает explicit input SHA/size/certificate и
конкретные имена патчей; не использует force-version. Он отдельно проверяет
исходные подписи, согласованность split identity, полноту merge payload,
точное выполнение выбранного набора, подпись результата, manifest changes,
DEX checksums, сохранность native и ресурсов, отсутствие удалённых исходных
методов. Runtime/account/payment/VPN-network flags остаются false до реального
соответствующего испытания. Повторный запуск не переиспользует static verdict
от другой версии самого валидатора. SHA валидатора фиксируется один раз при
загрузке процесса, чтобы правка файла во время долгой сборки не изменила
идентичность уже исполняемого кода в отчёте.

Отдельно сохраняются исходные полные manifest attributes двух ключей:
`firebase_data_collection_default_enabled` и
`firebase_messaging_auto_init_enabled`. Сравнение учитывает отсутствие записи,
resource reference и явное значение. Это закрывает найденную регрессию общей
Firebase collection policy, от которой FCM может наследовать auto-init;
подробности в [firebase-push-regression.md](firebase-push-regression.md).

В реальном pipeline probe на Mir Pay с beta.2 bundle применены только
`Spoof VPN status` и `Disable Firebase telemetry`. Установлено:

- Morphe 2.6.0 выдаёт ожидаемую JSON schema `success`, `appliedPatches`,
  `failedPatches`, `stepResults`; проверенный файл не имел BOM.
- Сохранены все 38 native entries и 3213 исходных res/assets entries.
- Morphe добавляет `assets/art-profile/baseline.prof`. Этот точный ART profile
  теперь учитывается отдельно с SHA; иначе валидатор ошибочно отвергал корректный
  результат как посторонний изменённый asset.
- Method diff: 8553 → 8559 методов, 1 изменён, 6 добавлены, 0 удалены. Это
  проверка структурного поведения pipeline, не пользовательский beta.3 artifact
  и не доказательство запуска Mir Pay.
- При разборе Java helper output учитываются реально встречающиеся VM warnings
  перед JSON. Для summary требуется ровно одна JSON-record.
- Validator разрешает удаление только ожидаемой credential declaration при
  выбранном патче; удаление без этого патча и изменение другой declaration
  проверено и отклоняется.

Для четырёх новых split-наборов (МТС, Ozon, Госуслуги, Сбер) пересечений native/res/assets
paths между частями не обнаружено. Контроль исходных частей относительно merged
APK нужен отдельно от сравнения merged → patched, иначе ошибка merge могла бы
стать незаметной «нормой» для дальнейших проверок.

Для split merge дополнительно сравниваются типизированные значения
`resources.arsc` с полным configuration identity, включая locale script/variant.
Разрешены только удаление `splits0`, реально связанного с исходным manifest
`com.android.vending.splits`, и соответствующий `res/xml/splits0.xml`, если
merger удалил эту manifest-запись. Иные исчезнувшие, добавленные или изменённые
значения отклоняются. Реальный Сбер merge probe дал 43 184 → 43 183
конфигурации: conflicts/changed/added = 0, пропал только этот индекс splits.
Все native и остальные res/assets сохранили байты; проверка отклонила
искусственное удаление другой native library и другого resource entry.
Итоговый корпус включает восемь split merges: четыре новых и четыре из прежнего набора.
Для Whoosh исправлено декодирование строк без разрешения иных значений;
[точное доказательство StringPool](resource-string-decoding.md).

## Как читать уровень готовности

Входная идентичность, статическое доказательство, применение патча, валидная
подпись, установка, cold start и функциональный сценарий — разные результаты.
Публичный отчёт сборки должен приводить SHA исходников/результата и exact profile;
отдельный runtime отчёт — Android/ABI/способ установки и сценарий. Работу входа,
маршрута, покупки, пушей или оплаты нельзя устанавливать по отсутствию DEX ошибок.

APK и ключи в этот каталог не помещаются. Для самостоятельного получения
исходников публикуются официальные ссылки и ожидаемые версии/SHA. Идеи,
несовпадающие fingerprints, ошибки установки и crash logs следует связывать
с конкретным package/versionCode и набором патчей в Issues проекта.

## Полные машинные доказательства

Большие таблицы сохранены без потерь в `.json.gz`; это обычный gzip с исходным JSON, не сокращённая выборка. [Контрольные суммы](compressed-evidence.json) указаны отдельно для архива и распакованного JSON. Пример чтения: `json.load(gzip.open("apk-inventory.json.gz", "rt"))`. Разбор по приложениям доступен также в читаемом [corpus.md](corpus.md).

## Дополнительные проверки

- [Опубликованная beta.3: пять файлов совпали с main CI, dev/beta feeds проверены](beta3-publication-verification.md).
- [Финальный main CI релиза: 103 JVM / 63 Python и точное происхождение](beta3-release-ci-verification.json).
- [Последний runtime-контроль Погоды: блокер уже после переподписи](weather-resigning-startup.md).
- [CI startup-диагностики: 103 JVM, 63 Python, commit 74dd3a6b](beta3-startup-ci-verification.json).
- [Погода: потребители рекламных условий и стартовый барьер](weather-ad-gates-consumer-audit.md).
- [Погода: сохранность AppMetrica callbacks](weather-appmetrica-callback-audit.md).
- [Погода: сравнение 43 539 конфигураций ресурсов](weather-final-resource-comparison.json).
- [AliExpress: сохранность payload при контрольной переподписи](aliexpress-resigning-payload-proof.json).
- [Исторический CI 7252394: 103 JVM, 56 Python, точные артефакты и дата metadata](beta3-feature-ci-verification.json).
- [Готовые API-клиенты RuStore и Google Play: проверенные ответы и ограничения](store-api-integration.md).
- [Morphe: исправление beta feed и возврата к 1.4.0](morphe-beta-feed.md).
- [Firebase и сохранение push consent](firebase-push-regression.md).
- [Штатный CI и сопоставление локального toolchain](ci-local-build-comparison.md).
- [AliExpress: диагностика установки и запуска на API 30/36](android-ci-diagnosis.md).
- [Профили повторной сборки предыдущих десяти приложений](previous-patch-profiles.json).

## Предыдущие десять наборов и публичная граница

Авито, Т-Банк, Whoosh, VK Видео, Пэй, Звук, Альфа-Банк, AliExpress, Билайн и Wildberries
пересобраны с актуальными явными профилями; все десять прошли static и полный payload audit.
VK Видео использует только четыре общих патча: native bypass не выбран, native bytes сохранены.
Яндекс Пэй в итоговых доказательствах — только новая сборка `6716` с исправлением permission.
Исторические receipts не переименованы в результат нового release bundle.

Публичный prerelease ограничен пятью файлами: `.mpp`, `patches-list.json`, `patches-bundle.json`,
`beta-status.md`, `SHA256SUMS`. Эти исследования и исходный код доступны в репозитории; APK,
ключи и необезличенные логи в публичные artifacts не включаются. Идеи и конкретные проблемы
принимаются в [Issues](https://github.com/Basil-AS/ru-apps-patches/issues).
