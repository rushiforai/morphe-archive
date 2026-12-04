# Beta.3: проверка опубликованного релиза

**Результат: PASS.** Проверены реальные байты всех пяти публичных файлов и обычные URL каналов dev/beta.

- Релиз: [v1.5.0-beta.3](https://github.com/Basil-AS/ru-apps-patches/releases/tag/v1.5.0-beta.3), ID 466886446; prerelease=true, draft=false.
- Workflow: [Beta release 46969610637](https://github.com/Basil-AS/ru-apps-patches/actions/runs/46969610637), job 143780236604, success.
- Tag и source: `2b0da15710a7f6a1b082ded15cc0f24466cee953`.
- Проверенный main CI: [46968823378](https://github.com/Basil-AS/ru-apps-patches/actions/runs/46968823378), artifact 15653793707.
- Ровно пять ожидаемых assets; APK отсутствуют. Все файлы побайтно совпали с финальным main CI, SHA и размеры совпали также с release API. SHA256SUMS проверен.

| Файл | SHA-256 |
|---|---|
| `SHA256SUMS` | `7e178593313d273f87c4fd6bd7f29ab8f1d31c0a48e63049131e471ca39db015` |
| `beta-status.md` | `407fd11eb4719a0ed81d51ca0e2f4db6b22b58c71735eac9ba80cd4468c779d2` |
| `patches-1.5.0-beta.3.mpp` | `864b073d8ddc9a1c0b822eabe64b61318df4bc2cb97da60783b40e7090af710a` |
| `patches-bundle.json` | `76a78cc2d6ea0bcd86291160bfe8a7117b9344a284a1a8769b41a34b69743e6a` |
| `patches-list.json` | `9a46d0042254cc562a0ea4a94718fbd316c5e6fcfcd5583236c819dfb4d60478` |

## Каналы и время

- [dev](https://raw.githubusercontent.com/Basil-AS/ru-apps-patches/dev/patches-bundle.json): HTTP 200 без cache-bust; head `2a935c821dd57f95ac0d823733c00c06811a96bd`; единственный parent `2b0da15710a7f6a1b082ded15cc0f24466cee953`.
- [beta](https://raw.githubusercontent.com/Basil-AS/ru-apps-patches/beta/patches-bundle.json): HTTP 200 без cache-bust; head `b34f3960aca1cb986b21471c78805da3b3acc335`; единственный parent `2b0da15710a7f6a1b082ded15cc0f24466cee953`.

Оба канала побайтно совпали с опубликованным patches-bundle.json: SHA-256 `76a78cc2d6ea0bcd86291160bfe8a7117b9344a284a1a8769b41a34b69743e6a`. Деревья двух feed-коммитов одинаковы: `65fb6d1abac9ea21f4192ec1151e1bdd179fd16a`.

Во всех трёх скачанных JSON поле created_at = `2026-12-02T20:56:02`, без Z/offset. Настоящий Java LocalDateTime.parse с явной интерпретацией UTC при default timezone Pacific/Honolulu вернул `1796244962000` ms. Это ровно timestamp исходного коммита.

Архивный main feed в продвижении не участвовал. Проверка публичного патч-бандла не подтверждает работоспособность приложений; ограничения beta-status сохранены в исходных байтах CI.

Машиночитаемый результат: [beta3-publication-verification.json](beta3-publication-verification.json). Проверка не меняла refs, релиз, issues или код; APK и наборы тестов повторно не запускались.

## Проверенный CI и воспроизводимость диагностики

[Точный протокол main CI](beta3-release-ci-verification.json) фиксирует **63 Python + 103 JVM**, нулевые failures/errors/skipped, SHA двух immutable artifacts и byte-for-byte совпадение снимка beta-status с source commit.

Последующие Yandex startup/coinstall workflows получают публичный MPP beta.3 по закреплённому URL и SHA-256. Это убирает зависимость будущих запусков от временного CI artifact с 30-дневным сроком хранения. Исторические Android-наблюдения использовали CI bundle из `31284` и отдельные временные сертификаты; их исходные hashes и scope сохранены в отчётах. Новая ссылка не превращает старые наблюдения в тестирование нового файла.

Tag и пять опубликованных assets после проверки не заменялись. Обновление диагностической ссылки и добавление этих доказательств — отдельное обслуживание репозитория после релиза.
