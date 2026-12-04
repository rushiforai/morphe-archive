# APK-корпус от 2 декабря 2026 года

**Статус: beta, статический аудит; готовность к установке и запуску не выводится из успешной компиляции патча.** Проверены все 19 присланных файлов. Это 15 пакетов и 16 сочетаний package/versionCode, потому что Погода представлена двумя версиями. Для МТС и Сбера дополнительно получены официальные недостающие части точной версии.

## Идентичность и комплектность

Полные SHA-256, сертификаты, manifest, permissions, components, SDK metadata, DEX и native entries находятся в [apk-inventory.json](apk-inventory.json.gz). Метаданные SDK, которые могли содержать ключи, представлены типом и SHA-256; произвольные значения не публикуются. Исходные APK и ключи подписи в репозиторий не добавляются.

| Пакет | Версия / versionCode | min / target SDK | Исходный комплект | DEX base | ABI полного комплекта |
|---|---|---|---|---:|---|
| `ru.dublgis.dgismobile` | 7.32.0.641.22 / `282010641` | 28 / 37 | base | 4 | arm64-v8a, armeabi-v7a |
| `ru.megafon.mlk` | 4.71.0 / `42400552` | 23 / 36 | base | 6 | arm64-v8a, armeabi, armeabi-v7a, mips, x86, x86_64 |
| `ru.mts.mymts` | 6.81 / `150810035` | 24 / 36 | config.arm64_v8a → дополнен из RuStore | 25 | arm64-v8a |
| `ru.nspk.mirpay` | 1.66.5.350 / `415` | 24 / 35 | base | 4 | arm64-v8a, armeabi-v7a, x86, x86_64 |
| `ru.ozon.app.android` | 19.45.0 / `2733` | 26 / 36 | config.arm64_v8a, config.xxxhdpi, base | 14 | arm64-v8a |
| `ru.ozon.fintech.finance` | 19.45.0 / `16030356` | 26 / 36 | base | 4 | arm64-v8a, armeabi-v7a |
| `ru.rostel` | 28.0.1.9934-rustore / `9934` | 26 / 35 | config.arm64_v8a, base | 10 | arm64-v8a |
| `ru.sberbankmobile` | 17.15.0 / `2026062517` | 26 / 36 | config.arm64_v8a → дополнен из RuStore | 15 | arm64-v8a |
| `ru.vtb24.mobilebanking.android` | 20.22.0.3 / `2090141620` | 26 / 37 | base | 13 | arm64-v8a, armeabi-v7a |
| `ru.yandex.mail` | 9.33.0 / `127238` | 26 / 36 | base | 7 | arm64-v8a, armeabi-v7a, x86, x86_64 |
| `ru.yandex.music` | 2026.11.3 #173.1rur / `24026582` | 24 / 36 | base | 7 | arm64-v8a, armeabi-v7a, x86, x86_64 |
| `ru.yandex.rasp` | 3.75.0 / `35000067` | 24 / 36 | base | 11 | arm64-v8a, armeabi-v7a, x86, x86_64 |
| `ru.yandex.taxi` | 5.98.6 / `30128766` | 29 / 36 | base | 19 | arm64-v8a |
| `ru.yandex.weatherplugin` | 25.8.20 / `250080020` | 26 / 35 | base | 3 | arm64-v8a, armeabi-v7a, x86, x86_64 |
| `ru.yandex.weatherplugin` | 26.11.32 / `260110032` | 26 / 36 | base | 4 | arm64-v8a, armeabi-v7a, x86, x86_64 |
| `ru.yandex.yandexmaps` | 31.1.5 / `739740290` | 26 / 36 | base | 16 | arm64-v8a, armeabi-v7a, x86_64 |

Суффиксы файлов `-2` и `-3` не означают повторную копию. Ozon содержит base, ARM64 и xxxhdpi; Госуслуги — base и ARM64. Присланные МТС и Сбер содержали **только ARM64 split, без DEX**. Анализ их бизнес-логики по этим двум файлам был бы вымышленным.

Через официальный RuStore API дополнительно скачаны: МТС — base, ARM64, xxxhdpi и ru; Сбер — base и ARM64. VersionCode и извлечённый certificate SHA совпадают во всех частях. Скачанные ARM64-файлы побайтово совпали с присланными: МТС `bedc85e9f26da033ce0cab1a541342cad1632271dae894e49ceee59f42249087`, Сбер `30c8b0adb06e517e31a0fe7dcce9c7fb54b3315b1d79990dd91d6f1bf95b13e3`. Поэтому новые base сопоставлены с конкретными пользовательскими частями, а не с похожим названием версии.

Все проверенные ZIP прошли CRC. Проверены ELF headers 606 native entries (включая повторно скачанные splits): ELF class/e_machine соответствуют ABI-каталогу, расхождений нет. Наличие ARM64 доказано для каждого полного набора; это не доказывает, что конкретный вылет вызван архитектурой, и не заменяет проверку загрузки native-библиотек на устройстве. Сертификат, извлечённый из APK, и успешно проверенная подпись — разные статусы: поле `signature_verified` не заполняется положительно без отдельного apksig-прогона.

## Источники и воспроизводимость

[official-sources.json](official-sources.json) содержит официальные страницы, versionId, запросы API и полученные URL. Для 15 текущих пакетов RuStore вернул точную актуальную версию корпуса; старый Weather 25.8.20 существует здесь как пользовательский файл, официальный historical URL не подтверждён. У URL, для которых тело не скачивалось заново, указано только совпадение metadata/размера, а не проверенный remote SHA. CI должен сверять тело с SHA конкретного входного APK.

Обнаружена особенность доставки: заголовок `ruStoreVerCode=1111003` возвращал `static-m` ZIP и HTTP 503; официальный endpoint с `ruStoreVerCode=1000000` вернул `static.rustore.ru` APK. Последние действительно скачаны для Сбера и МТС. Расширение файла и размер из ответа не подменяют проверку AndroidManifest и сертификата.

Инвентаризация воспроизводится `scripts/apk_corpus_inventory.py` (Androguard); DEX references, SDK prefixes, точные call sites и выбранные тела методов — `scripts/java/ApkCorpusScan.java` (dexlib2). [corpus-evidence.json](corpus-evidence.json.gz) привязывает каждую запись к SHA исходного base APK. Счётчик вызовов `hasTransport` включает все аргументы, а не только VPN. Наличие SDK или API reference не является доказательством запуска, сетевой передачи или вредоносности.

## Профили патчей

[patch-profiles.json](patch-profiles.json) описывает все 16 входных наборов и отдельные профили. Общая база: `Disable AppsFlyer`, `Disable analytics libraries`, `Spoof VPN status`, `Spoof VPN telemetry field`. Поля applicability различают реальную найденную точку изменения, отсутствие SDK и ожидаемый безопасный no-op. Эффективные совпадения value-flow matcher должны быть подтверждены журналом применения; в этом исследовании не выдаются за результат запуска приложения.

AppsFlyer concrete `start(Context, String, AppsFlyerRequestListener)` подтверждён в 2GIS, МТС, Ozon, Ozon Bank и Яндекс Музыке. В остальных приложениях без AppsFlyer он является no-op. **В Яндекс Картах 31.1.5 SDK изменил API**: теперь `start()` и `start(com.appsflyer.share.attribution.AppsFlyerRequestListener)`. Старый matcher отклонял эту форму; для расширения отдельно исследованы delegate и callback-контракт.

Эта несовместимость устранена отдельной точной веткой `Disable AppsFlyer`:
для Maps 31.1.5 / 739740290 и SDK 7.0.1.386 проверяются восемь полных методов,
затем изменяется только нормальный boolean return внутреннего stopped-state
getter. Его исходные чтения, state/parity writes и throw branch сохраняются.
`init`, оба `start`, session-ready проверки и queued request listener не
заглушаются. В проверенном stopped-request path SDK сам вызывает
`AppsFlyerRequestListener.onError(11, ...)` перед штатным отказом отправки;
патч не выдумывает success callback. Доказательства:
[maps-appsflyer7.json](maps-appsflyer7.json.gz). Это точное расширение, а не
разрешение патчить все будущие AppsFlyer 7 сборки. Старый legacy start-stub остаётся
отдельным поведением; перенос этого нового state-profile на другие APK требует
их собственного анализа.

Полные сигнатуры marker facades и concrete implementations записаны в
[sdk-entrypoints.json](sdk-entrypoints.json.gz); воспроизводящий read-only инструмент —
`scripts/java/ApkSdkEntryPoints.java`. Его API-shape evidence отличает отсутствие
SDK от присутствующего SDK с новой несовместимой сигнатурой.

Общие VPN guards меняют значение только для VPN-аргументов Android API и доказанных boolean sinks. Маршруты, DNS, interface enumeration и callbacks не удаляются. Это не покрывает серверное определение по IP, reflection, native-код и собственные сериализаторы. Ozon `x-ad-params` — пример найденного обходного пути, для которого нужен отдельный точный патч.

## Ozon 19.45.0 / 2733

Base SHA: `21e88d4f4f9220e0a42272d5c79a39d5bb394e995afa141949373d4d6e5400d5`.
В base 146 700 классов, 754 034 метода; 2 675 методов native. Найдены AppsFlyer,
Firebase Messaging, Huawei, Sentry, RuStore и RootBeer. Google Ads identifier
classes не означают наличие Google-рекламных баннеров: данный корпус содержит
прямые Advertising ID вызовы, но не распознанные SDK `loadAd`/`show`.

Новый `Disable Ozon 19.45 ad mappers` ограничен четырьмя классами в
`ru/ozon/app/android/ads/widgets`: `AdvBannerV4PlainViewMapper`,
`AdvBannerV4PlainSingleViewMapper`, `AdvPageStayViewMapper`,
`AdvVideoBannerV2NewViewMapper`. Их `canMap(Object):boolean` различают конкретные
рекламные DTO, design type и число элементов. Патч исполняет исходные проверки и
getters, затем меняет только семь конечных boolean результатов на false.
Каждый метод полностью привязан к operands/branches/try boundaries SHA; все
четыре проверяются до первой мутации. [Тела методов и хэши](ozon-ad-mappers.json).

Проверен и потребитель `canMap`, поскольку отказ mapper сам по себе ещё не
доказывает допустимость пропуска DTO. Все четыре класса через обычные и overlay
base-классы реализуют `Lby2/a;`. Единственный вызов этого interface `canMap`
находится в `Lfv2/h;->b(...)`: результат false возвращает цикл к следующему
mapper, а выбранные mapper собираются в `ArrayList`. При отсутствии совпадений
список задач пуст. `Lfv2/e;->a(ArrayList)` выполняет `invokeAll` и обходит только
реально вернувшиеся futures; для пустого списка `Future.get()` не вызывается.
`Lkotlin/collections/v;->S(Iterable)` возвращает новый пустой `ArrayList`.
Внешний `Lfv2/h;->a(...)` возвращает этот результат после исходных metrics
callbacks, а `Lfv2/d;->e(...)` объединяет списки через `addAll` и создаёт
`Ljv2/d;`. В этой цепочке нет требования `first()`/`get(0)` или исключения из-за
отсутствия mapper. Это статическое доказательство штатного пустого результата,
а не испытание интерфейса. Полная иерархия, операнды, переходы и SHA каждого
потребителя: [ozon-ad-consumer-proof.json](ozon-ad-consumer-proof.json).

Старый большой `Remove Ozon ads` использует другие checkout/layout/fingerprint
пути. Сам факт, что некоторые старые имена ещё существуют, не доказывает
безопасность его вставок и регистров. Его compatibility на эту версию не
расширена. Новый патч не является доказанным удалением каждой рекламной поверхности;
после сборки нужны home feed, карточка товара, корзина и оформление заказа.

AppsFlyer `AFi1wSDK.valueOf()` сравнивает активный interface name с `tun0` через
обфусцированный `Intrinsics` alias. Это конкретный дополнительный путь к обычному
`NetworkCapabilities` detector. Отдельно `Lpg3/d;->a()` собирает `x-ad-params`:
`vpn`, `noVpn`, `scoped`, `pHost`, `pPort`, `dns`. `scoped` происходит из списка
`NetworkInterface.getName()`. Base64 не устраняет эту информацию. Отключение
`TRANSPORT_VPN` само по себе не закрывает такой serializer. Профиль предусматривает
точечный `Mask Ozon scoped interface telemetry`; исходный serializer возвращает
null для пустого списка, поэтому подменять его произвольной строкой нельзя.

В manifest есть `QUERY_ALL_PACKAGES`, контакты, камера, микрофон, location и phone
state. Из наличия permission не выводится, что его можно удалить без нарушения
функции. Network security XML запрещает cleartext в base-config, но разрешает
его для операторских mobile-ID доменов и одного staging домена Ozon. Эти правила
не меняются ради скрытия VPN. TLS/подпись/платёжные проверки не заменяются заглушками.

## Ozon Банк 19.45.0 / 16030356

SHA: `0c04223fd4b158a12a163e057af20a9356cedc3e979fbece162ef1ad3f7bc0e1`.
30270 классов, 313 native методов. Есть AppsFlyer, Sentry, Huawei, RuStore,
RootBeer; AppMetrica/MyTracker marker classes не найдены. Таким образом,
`Disable analytics libraries` здесь прежде всего выставляет manifest collection
flags, а фактическую AppsFlyer-точку закрывает другой патч.

`NetworkInfoProvider.isVpnConnected()` и typed Android network API видны в DEX.
Собственный header builder `Lru/cbdc/u6;->a()` по смыслу совпадает с Ozon:
собирает VPN status, interface names, proxy и DNS в `x-ad-params`. Профиль включает
тот же узкий scoped serializer patch с независимым hash для банковского APK.
Нормальная работа с сетью и исходное перечисление интерфейсов сохраняются.

Старые app-specific VPN/WebView и promo JS patches не получают новую версию
автоматически. В них важны порядок применения, конкретные инструкции и live
registers; наличие похожего метода не подтверждает безопасность. Нет основания
объявлять банковские promo surfaces удалёнными. Проверки логина, перевода,
биометрии, банковских ссылок и пушей требуют отдельного runtime результата.

## 2GIS 7.32.0.641.22 / 282010641

SHA: `28f62a3a2dfd55d516a6920e56c25899475f52b6539346f44882699d20261626`.
44506 DEX-классов, 525 native методов. Найдены собственные интеграции:
`AppsFlyerProvider.startAppsFlyer()` → `AppsFlyerLib.init/start`,
`AppsFlyerProvider.trackEvent()` → `logEvent`,
`MyTrackerProvider.trackEvent()` → `MyTracker.trackEvent`. Это прямые call sites
из app code, более сильное свидетельство интеграции, чем строка с названием SDK.
Runtime отправка не наблюдалась.

Два независимых interface detectors: `DeviceState.hasVpnNetworkInterface()`
проверяет `isUp`, получает имя и вызывает `isVpnInterfaceName`; AppsFlyer
`AFi1sSDK.getCurrencyIso4217Code()` сравнивает имя с `tun0`. Для app-specific
патча выделены полные методы и fingerprints; чтение всех интерфейсов не удаляется.

Реклама на карте не сводится к стороннему рекламному SDK. `libv4android.so`
содержит 348534384 байта ARM64-кода, advertising RTTI/query fields и строки
`Disable ads.` / `Enable ads.`. В [native evidence](dgis-native-ad-evidence.json)
зафиксированы SHA и точные offsets. Строки показывают наличие функциональности,
но не доказывают, какая команда или ветвь безопасно выключает карту-рекламу.
В просмотренных Java advertising gates найден обычный
`qsdk.AdvertisementInfo.isLimitAdTrackingEnabled()`; он является tracking flag,
а не подтверждённым выключателем map pins. Его не выдают за ad-block patch.
Произвольная замена native instructions, строк или всех объектов «рекламы» не сделана.

Manifest содержит background location, голос, контакты и Bluetooth scan/connect.
Часть этих capabilities относится к навигационному приложению; их необходимый
минимум нельзя доказать без сценариев. Network config доверяет system и packaged
anchors; user CA указан внутри debug-overrides. Это не означает, что release
автоматически доверяет пользовательским сертификатам. Для проверки результата
нужны карта, поиск организаций, route guidance, offline data и реальные рекламные pins.

## Госуслуги 28.0.1.9934-rustore / 9934

Base SHA: `a19d6cc2e248aa021fc296aeefc3e9b3bec7c7b83877f78d58fec719df8aef03`.
Base + ARM64 являются разными частями одного комплекта. 129420 классов, 3741
native методов. Есть AppMetrica, Firebase analytics/crash/messaging, Huawei,
Sentry и RuStore. `YandexMetricaInitializer.create(Context)` вызывает
`AppMetrica.activate`; app-specific reporting wrappers вызывают `reportEvent`
и `reportError`. Инициализатор сохранён: отключение отправки не должно оставлять
ожидающий SDK объект неинициализированным.

Видимые `NetworkInterface` вызовы принадлежат Chromium loopback connectivity
проверке; это не достаточное основание заменять её результат. Typed VPN guards
применяются отдельно к NetworkCapabilities. Network security XML содержит
system + packaged anchors и список cleartext exception domains, включая
certificate/CRL endpoints. Такие исключения не подменяют доказательство утечки
трафика; перехват/изменение TLS не используется как способ патчинга.

Камера, microphone/location/phone capabilities и native crypto присутствуют.
Ни рекламного rendering gate, ни безопасной основы для массового удаления
подсистем этого APK не подтверждено. Статический результат ограничен аналитикой
и доказанными VPN paths; логин, документы, подписи и биометрия пока runtime-unverified.

## Mir Pay 1.66.5.350 / 415

SHA: `ba6e6de864a7847628a22d25cf845ae608d83f6b543e8d3bdcd7633e81f8964e`.
Самый существенный предел корпуса: в открытом DEX всего 2069 классов, из которых
2044 — AppMetrica. Manifest Application —
`com.ekassir.mirpay.app.ProtectedMirApplication`; его `attachBaseContext`
вызывает `System.loadLibrary("gp")`. Упакованы `libgp`, `libalgorithm0`…`4`,
SQLCipher и другие native entries. Это прямое свидетельство того, что видимый DEX
не представляет всю рабочую логику приложения.

В manifest уже стоят false для Firebase analytics/messaging auto-init и Huawei
push auto-init. Дополнительные Android Advertising ID permissions присутствуют;
единственный видимый capability call не доказывает покрытие детекта в защищённом
ядре. Статическое отключение AppMetrica не доказывает, что переподписанный APK
пройдёт native проверки или что NFC/payment продолжит работать. Заявления
«Mir Pay исправлен» без установки, запуска и допустимой проверки платёжного
сценария отсутствуют. Причину конкретного прежнего вылета из этого APK установить
невозможно без соответствующего crash log.

## Сбер 17.15.0 / 2026062517

Официально дополненный base SHA:
`bb37ab97d43d1081c41ee38f96b1ceb64a2d3c81bb05aa7562f434c1512cd350`.
149022 классов. Набор включает Google/Firebase фасады, Huawei, RuStore, Kaspersky
компоненты; AppMetrica/MyTracker/AppsFlyer public marker classes в этой версии
не найдены. Профиль не считает `Disable AppsFlyer` реальным изменением, если SDK
отсутствует. Из счётчиков SDK нельзя вывести, что всё telemetry уже отключено:
есть обфусцированные app modules и native код.

В `Lnwl/a;->x()Z` обнаружен точный tunnel detector: `getByName("tun0")`, null check,
`isUp`, возврат true только при активном интерфейсе. Можно изменить единственную
константу успешного результата, сохранив вызовы, exception behavior и null branch.
Это отдельный подтверждённый случай; остальные interface calls связаны также
с fingerprint/IP/Kaspersky утилитами и не выключаются по одному названию API.

`Disable Kaspersky SDK` раньше не имел compatibility declaration вообще и
выглядел универсальным. Ошибка исправлена: теперь он ограничен ранее заявленным
Сбером. Новая версия содержит 10 manifest components под соответствующими
prefixes, включая 4 activity. Отключить activity без анализа вызывающего меню
означает создать возможный ActivityNotFoundException, поэтому только наличие
тех же prefixes не стало основанием включить этот патч для 17.15.0. Антивирусный
экран, фоновые service/receiver и их callers требуют совместного изменения.

## ВТБ 20.22.0.3 / 2090141620

SHA: `e95e8196ad0b6f011f1aad4aa93af995b7591b3280305164591d06590764bd4b`.
157934 DEX-класса, 1937 native методов и 603 manifest components. AppMetrica
обёртка `Lru/vtb/a/br2;` вызывает activate, reportEvent, reportUserProfile и
reportError. Huawei/RuStore компоненты также присутствуют; они не считаются
рекламой целиком, поскольку включают push/login/services.

`ru/mobilesdk/session/a.h(Context,boolean)` перечисляет interface names,
сравнивает `lo`/`dummy`; другой метод сопоставляет имя без учёта регистра.
Участие в сборе сетевых параметров подтверждено, но эти сравнения сами по себе
не доказывают VPN predicate. Их глобальное отключение могло изменить выбор IP.
Профиль использует типизированные VPN API guards и точные telemetry sinks.

Network security XML содержит packaged/system anchors, cleartext exceptions
для PKI/CA доменов и отдельный trust-anchor для одного backend. Native
`ru/x509/digirub/Crypto` загружает `digirub`; криптографический протокол не
переписывался. Успех входа, перевода, цифрового рубля и биометрии нельзя вывести
из успешной обработки DEX. Рекламный UI gate в этом проходе не подтверждён.

## Мой МТС 6.81 / 150810035

Официально дополненный base SHA:
`7966cdb67731c5740f2507f2eae33af141a47cdb3772ea3873bd6e0d52047f18`.
25 DEX и 224859 классов; требуется полный base+ARM64+xxxhdpi+ru набор,
выбранный официальным API для заданной конфигурации устройства. Одна исходная
`-2.apk` часть не могла содержать проанализированные app calls.

AppsFlyer вызывается `AppsFlayerManagerImpl.d/h`; AppMetrica активируется в
`MtsService.initYandexAnalytics()`, события/profile отправляют собственные
analytics senders. Видимый AppsFlyer `AFh1dSDK.AFInAppEventType()` сравнивает
активное имя с `tun0` через стандартный `Intrinsics.areEqual`, который покрывается
общим matcher при доказанном value-flow.

Не все 19 interface API references являются VPN. Есть сбор IP для secure WebView
confirmation, transfer abroad и 3DS, network GraphQL error diagnostics, SSO и
analytics. Нельзя заменить getNetworkInterfaces() пустым результатом повсюду,
не рискуя подтверждением платежа. Manifest разрешает cleartext, и его
network-security base-config также содержит `cleartextTrafficPermitted=true`.
Это проверенный параметр сборки, а не наблюдение конкретной незашифрованной передачи.
Рекламные/партнёрские блоки не удалены массово без отдельной render-boundary проверки.

## МегаФон 4.71.0 / 42400552

SHA: `0df610c3e4905d550fe9b6782a53fe1aa067e1220a14c42ae9402015b73f7bea`.
29646 классов и 14 native методов. `ru/feature/tracker/storage/gateway/Tracker`
вызывает AppMetrica.activate/reportError и MyTracker.trackEvent/trackLoginEvent.
Эти интеграции имеют реальные app-origin callers. AppsFlyer не найден.

Есть 7 NetworkCapabilities calls; interface-name enumeration в отслеживаемых
API не обнаружена. Это не основание объявлять отсутствие других видов детекта.
Manifest запрашивает camera, microphone, contacts, location и phone state;
native card scanner присутствует. Вопреки `usesCleartextTraffic=true` в manifest,
разрешённый network-security resource содержит **base-config cleartext=false**:
по одному manifest flag делать вывод о политике нельзя. User CA находится
в debug-overrides; packaged/system anchors — в обычном base-config.

Новая версия включается в общий privacy/VPN профиль после проверки сборки.
Доказанного app-specific рекламного gate и подтверждённого запуска на устройстве
в данном исследовании нет.

## Что остаётся проверять на устройстве

Для каждого результата нужны package/versionCode/ABI исходника, exact profile,
SHA подписанного результата, установка, cold start и короткий функциональный
сценарий. Для приложения с логином отдельно проверяются callback completion,
пуши/deep links и восстановление сессии. Для карты — позиционирование, маршрут,
offline map и рекламный слой; для банков/Госуслуг — соответствующие защищённые
операции без подмены security protocol. Сеть и native protection не считаются
исправленными по одному факту существования класса или строки.

Yandex Weather, Mail, Maps и прочие Yandex приложения подробно разобраны в
соседнем исследовании Yandex; AliExpress и отделение merge/re-sign от patch
crash — в [aliexpress-crash.md](aliexpress-crash.md). Машинные inventory и call-site
evidence охватывают все присланные файлы и все 16 доступных base/version pairs.

