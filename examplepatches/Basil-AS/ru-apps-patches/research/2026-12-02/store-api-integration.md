# Проверка готовых клиентов RuStore и Google Play

**Клиенты переиспользованы без изменения их исходников и без повторной реализации протокола. Полный свежий комплект AliExpress через них в этой проверке не получен.** Проверенный набор `ru.aliexpress.buyer` версии `8.93.5.3726643` / `855` сохранён; исходные APK не заменялись. Полные APK повторно не скачивались.

Машинное доказательство: [store-api-integration.json](store-api-integration.json). Оно содержит закреплённые upstream commit и SHA файлов клиентов, параметры запросов, санитарные результаты и идентификаторы прежних входов. Данные авторизации и ссылки выдачи APK в отчёт не включены.

## Фактический результат

| Источник | Наблюдение | Что подтверждено |
|---|---|---|
| RuStore | `overallInfo/ru.aliexpress.buyer` → HTTP 404. Поиск работает, но полного совпадения пакета не дал. | Подтверждённый `appId` не получен; v2 и fallback v1 не были вызваны с выдуманным ID. |
| Google Play: штатный CLI | Worker health успешен, `authMode=direct-google`; resolve дошёл до ссылки APK, запрос `Range: bytes=0-3` → HTTP 403. | Доступность транспорта и прохождение resolve; ZIP-префикс и получение APK не подтверждены. |
| Google Play: metadata-only resolve | Основная сессия: `availabilityRestriction=2`; альтернативная anonymous auth: HTTP 502. | Отдельная неуспешная попытка разрешения выдачи. |
| Google Play: metadata-only details | Вернул `ru.aliexpress.buyer`, `versionCode=855`, `availabilityRestriction=2`. | Код версии совпадает с проверенным исходным набором; состав свежих splits не сравнен. |

Это отдельные запросы. Успешный health и доступная карточка приложения не означают, что CDN выдаёт APK. Ответ HTTP 403 не обходили: после него выполнялись только запросы metadata штатными методами. Транспорты и исходники клиентов для обхода ответа не менялись.

## RuStore

Использован [Python CLI из `Basil-AS/rustore-downloader`](https://github.com/Basil-AS/rustore-downloader/blob/f435e6af7acf0ac3e45f7d5849a8d9cda8e0fc3e/scripts/rustore-download.py), именно его `request(api, path, data)`. Формы поиска и fallback сверены с неизменёнными `api-patch.js` и `js/actions.js` того же upstream commit.

Запрос по package name вернул первую страницу из 12 записей без точного совпадения. Дополнительный поиск `AliExpress` с pageSize 100 вернул все 92 записи своей выдачи; `ru.aliexpress.buyer` среди них отсутствовал. Найденные приложения отслеживания посылок и промокодов не подменяют целевой пакет. Прямое чтение его страницы каталога из среды также вернуло 404. Это наблюдение конкретного транспорта и окружения, а не утверждение о полном исчезновении AliExpress из RuStore.

Для v2 был подготовлен запрошенный профиль: `arm64-v8a`, SDK 36, density 420, `ru_RU/en_US`, `withoutSplits=false`. Поскольку `appId` не подтверждён, профиль не отправлялся в download endpoint. Штатный v1 fallback требует того же `appId` и тела `{appId, firstInstall:true}`; он также отмечен как не выполненный. Статус 404 карточки не приписывается непроверенным download endpoints.

## Google Play

Запущен неизменённый [scripts/resolve-live.mjs](https://github.com/Basil-AS/google-play-downloader/blob/be50ac6c9a9f7f271d5b17d5ed1d67cd889b3a9a/scripts/resolve-live.mjs) вместе с тремя зависимостями из того же commit: `api-patch.js`, `js/play-client.js`, `js/runtime-fixes.js`. Фактический ref — `master`, не `main`.

Штатная команда из корня upstream checkout:

```bash
PACKAGE=ru.aliexpress.buyer PLAY_COUNTRY=RU node scripts/resolve-live.mjs
```

Её неизменённый профиль — ARM64, SDK 35, density 420, страна RU, locale `ru-RU`. Поэтому это не идентичный запрошенному RuStore SDK 36 профиль. Скрипт запрашивает четыре начальных байта APK и отменяет чтение после проверки ZIP magic; в данном запуске до проверки magic дело не дошло из-за HTTP 403.

Для уточнения metadata отдельно вызваны уже существующие `GooglePlayClient.resolve` и `GooglePlayClient.details` через небольшой диагностический адаптер с теми же тремя исходными клиентами. HTTP/protobuf протокол в адаптере не реализован. `details` вернул код 855; новая версия в этом ответе не обнаружена. Равенство файлов или полнота прежнего split-комплекта из одного versionCode не следует.

## Закреплённые исходники

| Репозиторий / ref | Файл | SHA-256 |
|---|---|---|
| `Basil-AS/google-play-downloader` / `master` | `api-patch.js` | `b720b50c5720096303a4540d50080c55e776951b1dc32bceed23ec2b08ad33ee` |
| `Basil-AS/google-play-downloader` / `master` | `js/play-client.js` | `baded78c136a084130850b4c00e93e30fcafe7f920d027a19080dc8cca180404` |
| `Basil-AS/google-play-downloader` / `master` | `js/runtime-fixes.js` | `ce222f66f47f8ae12d5768269b3596e157762e8c6bacd3fba065c1bcd22a9420` |
| `Basil-AS/google-play-downloader` / `master` | `scripts/resolve-live.mjs` | `d7b21ccdd7ac147418e6d2c3c7159a5e1f728325ff9ad956bb0ddcb1ce643904` |
| `Basil-AS/rustore-downloader` / `main` | `api-patch.js` | `0b00d4369abf6f16ea4b831afaaec0c4c3bcc38619a1e5a1a940ec84b3f9dd49` |
| `Basil-AS/rustore-downloader` / `main` | `js/actions.js` | `0545fea1c0fe89c47ccd78adcde43e94ee877199fddc47a31e362cd7b5e3833f` |
| `Basil-AS/rustore-downloader` / `main` | `scripts/rustore-download.py` | `fad6d8c2e91308093fb05ed44b5f8e801f29d948e9ba8884764b80ed5cfa0571` |

RuStore commit: `f435e6af7acf0ac3e45f7d5849a8d9cda8e0fc3e`. Google Play commit: `be50ac6c9a9f7f271d5b17d5ed1d67cd889b3a9a`. Все исходные файлы после проверок снова сверены с сохранёнными SHA. Проверки выполнены 2 декабря 2026 года; в JSON сохранено время UTC диагностических записей. Это отметки диагностических скриптов, а не время сервера; несколько поисковых запросов имеют общую отметку завершения группы.

Уже проверенные APK, патчи и Git refs не изменялись. Эти результаты не устанавливают причину падения AliExpress и не объявляют диагностические сборки исправлением.
