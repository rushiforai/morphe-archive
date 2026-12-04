# Сборка и проверки

Текущий совместимый профиль: JDK 21, Gradle wrapper 9.8.0, Morphe Gradle plugin 1.3.4,
Morphe Patcher 1.15.1. Обновление major-версии Patcher требует отдельной проверки и не является условием этой beta.
Android SDK нужен для extension module. Доступ к Morphe GitHub Packages требует `read:packages`:
`GITHUB_ACTOR`/`GITHUB_TOKEN` или `gpr.user`/`gpr.key` в приватной Gradle-конфигурации.

```bash
python -m unittest discover -s scripts -p 'test_*.py' -v
./gradlew --no-daemon -Pkotlin.incremental=false :patches:test :patches:buildAndroid :patches:generatePatchesList
python .github/scripts/generate_patches_readme.py Basil-AS/ru-apps-patches beta patches-list.json README.md
```

Результат: `patches/build/libs/patches-1.5.0-beta.3.mpp`. CI сохраняет bundle, публичные metadata и JVM test reports
для проверки до релиза. Эти артефакты не включают исходные/патченые APK.

`patches-list.json` и каталог README генерируются из текущего собранного bundle. Патчи имеют уникальные IDs;
одноимённые реализации не объединяются, совместимость выводится отдельно для каждого патча.

## Проверка исходных APK

```bash
python scripts/verify_rustore_downloads.py --matrix research/ru_apps_expansion.tsv --downloads /path/to/private-apks --strict --aapt2 /path/to/aapt2 --apksigner /path/to/apksigner
```

Валидатор проверяет ZIP/CRC, SHA-256, реальный AndroidManifest, package/versionCode/split/ABI, а при заданном apksigner —
подписи частей (`--strict` требует apksigner). `info.json` используется для сверки с источником и не заменяет APK manifest. Отсутствие aapt2 — ошибка
проверки. Историческая TSV-матрица октября не является списком текущих доступных версий.

## Выпуск beta

После review и CI исходники попадают в main. Его успешный push CI сохраняет `patch-bundle-${SHA}`.
Этот артефакт скачивается для проверки APK; сохраняются run ID, artifact ID и SHA-256 `.mpp`.
Ветка dev синхронизируется с исходниками до обновления feed. Только после проверки готового набора
ветка beta переводится на тот же source commit. Release workflow выбирает единственный успешный
main CI для точного SHA и скачивает его immutable artifact ID — повторной сборки нет.
Отсутствие или неоднозначность подходящего артефакта останавливает публикацию.
Публикуется только версия `X.Y.Z-beta.N` с `prerelease=true` и `make_latest=false`.
Опубликованный номер не переиспользуется для других байтов. Metadata dev/beta обновляются после публикации;
main feed сохраняет архивную запись с предупреждением. Автоматического stable-релиза нет.

Поле `created_at` берётся из UTC-времени source commit, но сериализуется без суффикса
`Z`/offset: Morphe читает его через `LocalDateTime.parse`. Контракт проверяется тем же
Java-парсером в regression suite; некорректный формат может скрыть beta и вернуть main feed.

Номер beta меняется явно в `gradle.properties`. Прежний semantic-release pipeline отключён; `.releaserc` оставлен
в dry-run режиме, чтобы случайный старый вызов не создал stable release. Результаты APK/runtime проверок обновляются
в [одной текущей сводке](beta-status.md).
