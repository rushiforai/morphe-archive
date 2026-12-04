# Полный аудит ZIP payload новых APK

**Все 16 выходных APK прошли проверку полного не-DEX payload относительно
объединения исходных частей.** Проверены 142 699 исходных entries, включая
11 562 SDK/resource entries, которые предыдущий контроль только `lib/*.so`,
`res/` и `assets/` не охватывал. Все 11 562 дополнительных entries сохранились
побайтово. Сравнение включает `META-INF/services`, `.properties`, `.proto`,
phone-number data и другие корневые SDK resources.

Машинное доказательство: [apk-payload-audit.json](apk-payload-audit.json).
Оно содержит SHA входных APK, каждого результата и build receipt, SHA полного
отсортированного payload index, точные исключённые имена и каждое известное
изменение с исходным/новым SHA. Contents APK, ключи и абсолютные локальные пути
в отчёт не включены.

## Результат по наборам

| Пакет / versionCode | Исходных payload entries | Дополнительных SDK entries | Сохранены SDK entries |
|---|---:|---:|---:|
| `ru.dublgis.dgismobile` / `282010641` | 3363 | 401 | 401 |
| `ru.megafon.mlk` / `42400552` | 5527 | 54 | 54 |
| `ru.mts.mymts` / `150810035` | 14231 | 1358 | 1358 |
| `ru.nspk.mirpay` / `415` | 3540 | 287 | 287 |
| `ru.ozon.app.android` / `2733` | 9992 | 1113 | 1113 |
| `ru.ozon.fintech.finance` / `16030356` | 7571 | 821 | 821 |
| `ru.rostel` / `9934` | 8446 | 1353 | 1353 |
| `ru.sberbankmobile` / `2026062517` | 11047 | 336 | 336 |
| `ru.vtb24.mobilebanking.android` / `2090141620` | 19762 | 1245 | 1245 |
| `ru.yandex.mail` / `127238` | 4453 | 274 | 274 |
| `ru.yandex.music` / `24026582` | 6059 | 299 | 299 |
| `ru.yandex.rasp` / `35000067` | 7391 | 1041 | 1041 |
| `ru.yandex.taxi` / `30128766` | 12717 | 1103 | 1103 |
| `ru.yandex.weatherplugin` / `250080020` | 4567 | 205 | 205 |
| `ru.yandex.weatherplugin` / `260110032` | 5098 | 367 | 367 |
| `ru.yandex.yandexmaps` / `739740290` | 18935 | 1305 | 1305 |

Всего 142 663 исходных entries совпали без изменений; source conflicts и
необъяснённые missing/added/changed entries отсутствуют. Известные изменения
учтены отдельно: 15 добавлений, 30 изменений и
6 удалений.

## Точные границы проверки

Из сравнения исключены только корневые `AndroidManifest.xml`, `resources.arsc`,
`classes*.dex`, `META-INF/MANIFEST.MF` и непосредственные
`META-INF/*.SF`, `*.RSA`, `*.DSA`, `*.EC`. Остальной `META-INF` сохранён в
проверяемом наборе. DEX, manifest и значения resource table требуют своих
проверок; этот отчёт не выдаёт их за результат ZIP payload audit.

Изменения трёх конкретных ART optimization profiles записаны с хешами и
проверенной `pro`/`prm` magic: `assets/art-profile/baseline.prof`,
`assets/dexopt/baseline.prof`, `assets/dexopt/baseline.profm`.
В Яндекс Go исходные два dexopt profiles удалены. Morphe 2.6.0 явно сообщил:
`Leaving out the baseline profile, which has nothing left for the patched DEX files`.
Отчёт сохраняет эту причину и SHA patch log; другие asset paths не исключаются.
Потеря optimization profile не объявляется потерей SDK components, а влияние
на быстродействие здесь не измерялось.

Для четырёх split-комплектов отдельно учтён удалённый `res/xml/splits0.xml`.
Разрешение основано на предыдущем manifest-bound ARSC proof: проверены SHA
его JSON, SHA исходных частей/merged input и отсутствие других ARSC differences.
Одного имени `splits0` для исключения недостаточно.

Проверка потоково читает и хеширует содержимое каждого учитываемого ZIP entry.
Она не изменяет APK, исходники, runner, manifests или ключи и не является Android
runtime тестом. У 15 файлов использован standalone MPP, у ВТБ — CI MPP; точный
bundle SHA каждого результата сохранён. Их DEX/extension сравнение описано в
[ci-local-build-comparison.md](ci-local-build-comparison.md).

## Повторный запуск

```bash
python scripts/audit_apk_payloads.py \
  --inputs /private/build-inputs.json \
  --build-root /private/beta3-build \
  --output /private/apk-payload-audit.json
```

Входной manifest использует тот же `sets[].inputs` формат, что
`scripts/build_apk_corpus.py`. Незавершённые сборки отмечаются `not_ready`;
необъяснённое отличие, конфликт частей или изменение закреплённого SHA не
получают статус pass. Для одного набора можно передать `--only PACKAGE-CODE`.
