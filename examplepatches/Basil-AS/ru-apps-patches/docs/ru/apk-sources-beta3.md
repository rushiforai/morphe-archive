# Оригинальные APK нового набора beta.3

Для обновления ссылок используйте [готовые клиенты RuStore и Google Play](apk-download-clients.md).
Версию и полный состав файлов из нового ответа магазина нужно сверять с профилем; совпадение имени приложения недостаточно.

Проверка metadata магазина: **2 декабря 2026 года**. Версии и SHA-256 предоставленных файлов опубликованы в [инвентаризации](../../research/2026-12-02/apk-inventory.json.gz). APK в GitHub не хранятся.

Ссылки получены из официального RuStore API для ARM64/русской локали. **Совпадение metadata и размера не доказывает совпадение байтов CDN с вложением.** Для недостающих частей МТС и Сбера файлы действительно загружены; их SHA-256 записан в [полном реестре источников](../../research/2026-12-02/official-sources.json). Для остальных ссылок проверку тела файла по ожидаемому хешу необходимо выполнять при скачивании.

| Приложение | Версия / versionCode | Официальные файлы |
|---|---|---|
| 2ГИС | 7.32.0.641.22 / 282010641 | [APK](https://static.rustore.ru/2026/11/25/ff/3758c4ac-1030-46ea-b9d5-81172c09b82b.apk) |
| МегаФон | 4.71.0 / 42400552 | [APK](https://static.rustore.ru/2026/11/23/65/7f30f716-caa6-4e0e-9aa0-fb17dabcc42e.apk) |
| Мой МТС | 6.81 / 150810035 | [base](https://static.rustore.ru/2026/11/24/c7/dfab460f-6417-4c3f-a4aa-cb505c88fe95.apk) · [config.arm64_v8a](https://static.rustore.ru/2026/11/24/c7/e0b8a54f-d283-4d66-b624-9200296f9c6b.apk) · [config.xxxhdpi](https://static.rustore.ru/2026/11/24/c7/ff0ad3ed-f06e-4130-9b9f-3e6f70f092d7.apk) · [config.ru](https://static.rustore.ru/2026/11/24/c7/9e6ba1c6-4cf0-4055-ab97-8634faf4d355.apk) |
| Mir Pay | 1.66.5.350 / 415 | [APK](https://static.rustore.ru/2026/11/18/c0/f35bedf2-ddff-4d64-8d37-67b41daaf7dd.apk) |
| Ozon | 19.45.0 / 2733 | [часть 1](https://static.rustore.ru/2026/11/20/ec/b0f76eae-3d63-4258-adc6-95201f502572.apk) · [часть 2](https://static.rustore.ru/2026/11/20/ec/5eb6bf06-1599-464a-90c9-77f2b514ddd3.apk) · [часть 3](https://static.rustore.ru/2026/11/20/ec/22ad13e2-0472-406e-a21d-79fe5c37efb0.apk) |
| Ozon Банк | 19.45.0 / 16030356 | [APK](https://static.rustore.ru/2026/11/18/a1/688095f3-d1a1-4482-8c15-31edae4a2704.apk) |
| Госуслуги | 28.0.1.9934-rustore / 9934 | [часть 1](https://static.rustore.ru/2026/10/30/a2/ea3d3999-b546-42c9-9ae3-a14442aec80b.apk) · [часть 2](https://static.rustore.ru/2026/10/30/a2/aa176c7f-41de-4530-adf6-0b1c098c4d04.apk) |
| Сбербанк | 17.15.0 / 2026062517 | [base](https://static.rustore.ru/2026/11/13/e4/6503d7e9-0ebb-4d4d-8c39-71bd4d283091.apk) · [config.arm64_v8a](https://static.rustore.ru/2026/11/13/e4/35c7ea1b-33fc-4a92-b348-b7a75754a9bf.apk) |
| ВТБ | 20.22.0.3 / 2090141620 | [APK](https://static.rustore.ru/2026/11/21/a7/75ee2d04-edc2-4cc6-b1f2-88f5c0a662f0.apk) |
| Яндекс Почта | 9.33.0 / 127238 | [APK](https://static.rustore.ru/2026/11/13/6a/a5f518e3-711a-4627-aaad-278190f7fc6d.apk) |
| Яндекс Музыка | 2026.11.3 #173.1rur / 24026582 | [APK](https://static.rustore.ru/2026/11/27/ac/2bf54aba-29a8-4a86-84b6-11020fbc92cc.apk) |
| Яндекс Электрички | 3.75.0 / 35000067 | [APK](https://static.rustore.ru/2026/11/30/e1/811e3f2a-dbba-427c-8d77-21429449e87e.apk) |
| Яндекс Go | 5.98.6 / 30128766 | [APK](https://static.rustore.ru/2026/11/9/zz/cdf81b73-cd8c-4dbe-b7bc-efb1ee2db3ab.apk) |
| Яндекс Погода | 26.11.32 / 260110032 | [APK](https://static.rustore.ru/2026/11/27/9c/4a148488-2082-42f6-8bff-7ff15c1146ca.apk) |
| Яндекс Карты | 31.1.5 / 739740290 | [APK](https://static.rustore.ru/2026/11/12/d8/1df93b0e-bf20-45b4-a9c0-8ee0e1848148.apk) |

Для старой Погоды **25.8.20 / 250080020** исследовано пользовательское вложение; проверенная публичная ссылка на те же байты не найдена. Текущая 26.11.32 имеет отдельный профиль.

Скачивайте полный комплект split APK одной версии, с одинаковым сертификатом. Config split с библиотеками ARM64 не заменяет base APK. Если магазин изменил версию, не применяйте неподходящий профиль через `--force`.

Исходники предыдущих десяти приложений, включая AliExpress: [список beta.2](apk-sources.md).
