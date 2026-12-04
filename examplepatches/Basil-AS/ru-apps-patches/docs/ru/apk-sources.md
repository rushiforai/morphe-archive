# Оригинальные APK профиля beta.2

[Получение файлов через готовые клиенты RuStore и Google Play](apk-download-clients.md), включая границы доступности AliExpress.

Новый набор: [источники beta.3](apk-sources-beta3.md).

Набор **1.5.0-beta.2**, проверено **2 декабря 2026 года**: 20 исходных файлов десяти приложений.
Ссылки ниже ведут на публичный CDN RuStore. В GitHub APK не хранятся.

Для первых девяти приложений сохранены исходные доказательства beta.1: metadata магазина
совпали с versionName/versionCode приложенных файлов; все 19 ссылок ответили HTTP 200 на HEAD
с ожидаемым размером. **Байты этих 19 CDN-файлов повторно не скачивались.** Их SHA-256 в
[beta-apk-inputs.json](beta-apk-inputs.json) относятся к предоставленным APK; побайтное совпадение
с CDN этим не установлено.

**Wildberries 7.9.1000-rustore / 61101 скачан отдельно из официального RuStore.** Прежнее вложение
осталось недоступным. Новый оригинал получен по указанной ниже ссылке; из него прочитаны manifest
и ABI, проверены ZIP CRC и APK-подпись v2 без ошибок. Размер — **387 948 704 байта**;
SHA-256 — `d71eb22b122a60badef7faa188a63ed33fd667e40bf344b681af838160199948`.
Этот результат не доказывает совпадение с байтами недоступного вложения.

После скачивания сверьте хеш и versionCode по [beta-apk-inputs.json](beta-apk-inputs.json).
Источник может удалить или обновить файл.

Для split-набора скачивайте **все** перечисленные части. Base APK сам по себе не является полным приложением.
ARM64-наборы предназначены для arm64-v8a. Объединение выполняется средствами Morphe до патчинга;
запуск и пользовательские сценарии требуют проверки на Android. См. [статус beta](beta-status.md).

| Приложение | Версия / versionCode | Оригинальные файлы |
|---|---|---|
| Avito | 238.5 / 3653 | [APK](https://static.rustore.ru/2026/11/24/ad/de15847d-62ab-4ff0-972f-d81b7c07173f.apk) |
| Т-Банк | 8.7.1 / 13463 | [APK](https://static.rustore.ru/2026/11/23/31/1a3fd5f8-b330-4a19-9c67-a61ea27d4fbc.apk) |
| Whoosh | 4.3.0 / 428360 | [config.arm64_v8a](https://static.rustore.ru/2026/11/23/41/2749defc-74a8-49e4-8d1e-e0e342d27aa2.apk) · [config.xxxhdpi](https://static.rustore.ru/2026/11/23/41/87fa3010-ed82-4003-9566-2273fcb35e76.apk) · [config.ru](https://static.rustore.ru/2026/11/23/41/4986076d-2402-42bf-bd43-d0cccaa9dadf.apk) · [base](https://static.rustore.ru/2026/11/23/41/618b79c6-3273-4bbb-a7b4-dc7e88c6e636.apk) |
| VK Видео | 2.0 / 57450 | [config.arm64_v8a](https://static.rustore.ru/2026/12/1/5f/20d36df5-9063-4067-b042-e4c9fa08518e.apk) · [config.xxxhdpi](https://static.rustore.ru/2026/12/1/5f/cfd3e9de-396a-4faa-a15f-ffb848c1f334.apk) · [config.ru](https://static.rustore.ru/2026/12/1/5f/9303d4e6-4fff-4c57-8650-09b2909276fe.apk) · [base](https://static.rustore.ru/2026/12/1/5f/57225fe9-a70c-4933-ba1b-49d8dfd2e3ac.apk) |
| Яндекс Пэй | 0.248.2 / 12255 | [APK](https://static.rustore.ru/2026/11/20/a1/30fa5347-72dd-49c4-a322-bc53e0eee1a3.apk) |
| Звук | 4.121.0rs / 512100181 | [APK](https://static.rustore.ru/2026/11/20/4c/250c498e-cbd4-4404-9ffe-fa19f0309177.apk) |
| Альфа-Банк | 12.63.37 / 2042633700 | [APK](https://static.rustore.ru/2026/11/30/1e/8de925fc-463c-42ca-b300-96e997e0beda.apk) |
| AliExpress Россия | 8.93.5.3726643 / 855 | [config.arm64_v8a](https://static.rustore.ru/2026/11/30/47/aa0c0518-1069-4a6d-8144-66e6b3101f4c.apk) · [config.xxxhdpi](https://static.rustore.ru/2026/11/30/47/28929f83-4dea-4c0b-9a59-453b71ad1146.apk) · [base](https://static.rustore.ru/2026/11/30/47/32301884-afaf-437a-8ceb-7cc906125555.apk) |
| Билайн | 5.52.5 / 4419 | [config.arm64_v8a](https://static.rustore.ru/2026/12/1/82/1d5f3121-5e19-41d6-9e94-117afdf80463.apk) · [config.xxxhdpi](https://static.rustore.ru/2026/12/1/82/339bac7c-8768-4651-a4bb-c1eda3d79c72.apk) · [base](https://static.rustore.ru/2026/12/1/82/1acf59ef-9b94-4a7a-a256-ff37e3ff8d4c.apk) |
| Wildberries | 7.9.1000-rustore / 61101 | [APK](https://static.rustore.ru/2026/12/1/57/4a557c23-7f09-46b7-bee1-9f9a75091e68.apk) — отдельная проверенная загрузка |

Источник metadata: публичный RuStore API; логика запроса сверена с исходниками
[rustore-downloader](https://github.com/Basil-AS/rustore-downloader/tree/ffb55d3a10be6e4570049a3e83bcdfa45d67f9a7).
Ответный upstream hash из 16 шестнадцатеричных символов сохранён отдельно: его алгоритм не установлен,
поэтому он не подменяет SHA-256. Ссылки не содержат параметров авторизации, подписи или срока доступа.
