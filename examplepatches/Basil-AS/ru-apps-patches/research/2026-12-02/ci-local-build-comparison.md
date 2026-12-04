# Штатный CI и standalone candidate: сравнение содержимого

Для commit `31284f954a57913df07caa4dc8f55b91aa314b57`
[штатный CI](https://github.com/Basil-AS/ru-apps-patches/actions/runs/46950481161)
успешно выполнил **103 JVM и 36 Python тестов**. Его artifact скачан и сверен
с GitHub digest. Сравнение с ранее собранным standalone candidate проведено
без изменения исходных MPP и без запуска APK.

Машинная сводка: [ci-local-build-comparison.json](ci-local-build-comparison.json).

| Объект | Результат |
|---|---|
| MPP из CI | SHA `59eedb477f341caafca7f62da508c7dc67f892355a50e7f048afe178fc136b1c` |
| Standalone candidate | SHA `afb8920d59b423ad8b725071f79e801cb52792930ec1f06292fd624c47b4f475` |
| Каталог патчей | Побайтово одинаков; SHA `7986b503923b2a7af09768653916a2e75d13defca67a6bda59225eafc7c4bc7e` |
| `extensions/extension.mpe` | Побайтово одинаков; SHA `58ade6cbf4926702ff44548c2db1949a825e18f6b7acea60b71a24a1f8b69823` |
| `extensions/privacy.mpe` | Побайтово одинаков; SHA `d9ff4fae8199b5613e8f536fd569058952a80ed719da6f5104d140b1ff5dc0d6` |
| DEX methods | 2787 в каждом: изменённых, добавленных и удалённых — **0** |

## DEX и JVM

Оба `classes.dex` имеют длину 814 156 байт. За пределами 24 checksum/signature
bytes различается ровно один байт по смещению 680243: строка Kotlin module
metadata содержит `app.template:patches` в Gradle CI и `app.template_patches`
в предыдущем standalone builder. После замены этой строки и пересчёта
checksum в памяти DEX полностью совпадают. Независимый `ApkMethodDiff` также
не обнаружил различий инструкций, регистров, references, branches и try/catch.

В сырых JVM class files 19 из 388 совпадают, 369 различаются. Это отдельно
проверено через ASM: после нормализации module metadata и удаления debug
attributes совпадают 387 classes. Оставшийся `RemoveOzonAdsPatchKt` совпадает
после дополнительного исключения JVM `NOP`. Различия debug/local-variable
таблиц, их constant-pool ordering и NOP не следует путать с разными DEX
инструкциями; исходные class files при исследовании не заменялись.

В `scripts/local_build.py` main `-module-name` исправлен на точную Gradle
строку `app.template:patches`. Новая компиляция после этой однострочной правки
ещё не выполнялась. Сравнение выше относится именно к указанным двум SHA.

## Почему SHA всего MPP различаются

В CI архиве 504 entries, в standalone — 423; дополнительные 81 entry являются
директориями. Файлов, отсутствующих в одном из результатов, нет. Различаются
ZIP timestamps/metadata, manifest timestamp и дополнительные standalone
provenance fields. Поэтому доказанное совпадение исполняемого DEX, extensions
и каталога не означает побайтовую идентичность архивов или проверку работы
приложений на Android.

CI bundle artifact ID: `15642343889`, ZIP SHA:
`7dacdbee9f71542d2cc52da86a90a028a92a0c076bac0b3a919c0fe25f2b0bb0`.
JVM results artifact ID: `15642718396`, ZIP SHA:
`d8df047a67ccd3cffac9df251a2e7ec9d924c68772c4d8483e38bba1170dfffa`.
Это CI artifacts для конкретного source commit, а не публикация нового релиза.
