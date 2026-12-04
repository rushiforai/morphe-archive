# Получение оригиналов через существующие клиенты магазинов

Для загрузки используются проекты владельца: [RuStore Downloader](https://github.com/Basil-AS/rustore-downloader)
и [Google Play Downloader](https://github.com/Basil-AS/google-play-downloader).
Отдельная реализация протоколов магазинов в `ru-apps-patches` не добавляется.

## RuStore

Готовый Python CLI: [scripts/rustore-download.py](https://github.com/Basil-AS/rustore-downloader/blob/main/scripts/rustore-download.py).
Нужны Python 3.9+ и curl. Пример вызова из checkout этого проекта:

```bash
python3 scripts/rustore-download.py ru.aliexpress.buyer --output ./original-apks
python3 scripts/rustore-download.py --file packages.txt --output ./original-apks
```

CLI сохраняет все записи `downloadUrls`, проверяет ZIP/CRC и поддерживает возобновление,
повторные попытки и обновление истёкших ссылок. Это этап загрузки; package, фактические версии,
SHA-256 и сертификаты APK проверяются отдельно до патчинга.

API base: `https://rustore-downloader.basil-as.workers.dev/api`. Сначала используется точный
package name и карточка `applicationData/overallInfo/{package}`. Если карточка недоступна,
можно искать через `applicationData/apps`; результат должен совпасть по полному `packageName`.
Не подставляйте похожее приложение и не придумывайте `appId`.

Полученный `appId` передаётся в существующий v2 download-link с нужными ABI, SDK, density,
locale и `withoutSplits=false`. Штатный v1 fallback требует того же подтверждённого `appId`.
Сохранённая история версий не доказывает доступность старого APK для скачивания.

## Google Play

Используются `GooglePlayClient` и `PlayTransport` из исходного проекта. Его актуальная
ветка при этой проверке — **`master`**. Пример выполнения готового диагностического CLI:

```bash
git clone https://github.com/Basil-AS/google-play-downloader.git
cd google-play-downloader
PACKAGE=ru.aliexpress.buyer PLAY_COUNTRY=RU node scripts/resolve-live.mjs
```

Этот скрипт проверяет delivery и ZIP-префикс через HTTP Range, но **не сохраняет полный APK**.
Для полной загрузки штатный `GooglePlayClient.resolve` возвращает `delivery.base`,
`delivery.splits` и `delivery.additional`; каждый требуемый файл обрабатывается через
существующий `PlayTransport.downloadUrl`. Нельзя сохранять только `base`, не изучив
полный результат delivery. Авторизация и Protobuf обрабатываются исходным клиентом.

## Проверки перед патчингом

Оригиналы сохраняются без изменений в приватном каталоге. Для каждого файла фиксируются
источник и время получения, package, versionName, versionCode, split name, ABI, размер,
SHA-256 и сертификат. У всех частей набора должны совпадать package, versionCode и signer;
состав сверяется с полученным delivery, а не только с именами файлов.

Повторное скачивание не заменяет проверенный файл автоматически: новая версия магазина
требует нового профиля и анализа. Кэш и Range должны привязываться к идентичности файла,
чтобы после обновления download URL не склеить разные версии. В публичные исследования
не попадают auth headers, cookies, токены и ссылки с учётными параметрами.

Строгий сборочный путь проекта описан в [инструкции](build.md), его результаты —
в [сводке 26 APK](../../research/2026-12-02/apk-build-validation.md).
Наличие карточки и успешный health API не заменяют получение и проверку полного файла.

## Наблюдение 2 декабря 2026 года

При проверке AliExpress RuStore вернул 404 карточки, а поиск не дал точного пакета.
Google Play `details` вернул versionCode **855**; штатная проверка скачивания получила
HTTP **403**, поэтому свежий split-набор через эти API не объявлен полученным.
Проверенные оригиналы 8.93.5.3726643 / 855 сохранены.
Точные upstream commit, SHA клиентов и результаты:
[протокол интеграции](../../research/2026-12-02/store-api-integration.md).
