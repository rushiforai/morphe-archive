# Локальная сборка кандидата без GitHub Packages token

`scripts/local_build.py` — отдельный диагностический путь сборки из конкретного
Git commit. Он не меняет Gradle-конфигурацию, настройки аккаунта, CI или release
workflow. Полученный MPP предназначен для локального тестирования APK. Публикация
релиза по-прежнему требует артефакт штатного CI для нужного commit.

## Почему существует отдельный путь

В текущем проекте Gradle plugin `app.morphe.patches:1.3.4` и
`app.morphe:morphe-patcher:1.15.1` загружаются из GitHub Packages. Без авторизации
публичные Maven URL этих пакетов отвечают HTTP 401; Gradle не может разрешить
plugin marker. Сам исходный код плагина и официальные release binaries доступны
публично. Этот скрипт собирает исходники напрямую тем же Kotlin compiler и с той
же Patcher API, без поиска или передачи токенов.

Для Patcher API используется официальный `morphe-desktop-1.18.1-all.jar`:
[его version catalogue](https://github.com/MorpheApp/morphe-desktop/blob/v1.18.1/gradle/libs.versions.toml)
указывает `morphe-patcher = "1.15.1"`. JAR используется в classpath компилятора и
тестов; его код не включается в MPP.

## Закреплённый toolchain

Все URL и SHA-256 находятся в `scripts/local_build.lock.json`.

| Компонент | Версия / источник |
|---|---|
| Kotlin compiler | `2.4.10`, Maven Central; соответствует [plugin v1.3.4](https://github.com/MorpheApp/morphe-patches-gradle-plugin/tree/v1.3.4) |
| JVM target | `11`, как в штатном плагине |
| Morphe Patcher API | `1.15.1`, из официального Desktop `1.18.1` |
| Smali / dexlib2 / util | `d92701d947`, публичные JitPack artifacts исходного MorpheApp/smali |
| Kotlin runtime / reflect | `2.4.10`, Maven Central |
| JUnit | Jupiter `5.13.4`, platform console `1.13.4`, Maven Central |
| D8 | `9.1.31`, из официального Google Maven `builder:9.1.0` |
| Android library | `android-36.jar`, официальный `platform-36_r02.zip` |
| DEX target | min API `26`, release mode, с library/classpath inputs |

Остальные прямые Kotlin/Guava/serialization зависимости также закреплены в lock.
Patcher API и оставшиеся зависимости поставляются официальным Desktop fat JAR.
Такой способ не выдаётся за оригинальную Gradle resolution всех транзитивных POM.

## Запуск

Нужны Python 3.12+, JDK 21 с модулем `jdk.compiler`, Git и HTTPS-доступ к публичным
источникам из lock. Python-библиотеки устанавливать не требуется. Рабочая папка и
кеш должны находиться вне репозитория.

```bash
python scripts/local_build.py \
  --repo . \
  --revision FULL_40_CHARACTER_COMMIT_SHA \
  --work-dir ../analysis/local-build
```

Скрипт принимает полный SHA существующего commit и извлекает `git archive`.
Незакоммиченные правки не попадут в сборку. Для общего кеша нескольких запусков
можно передать `--cache-dir /absolute/path/to/deps`; каждый существующий файл
повторно проверяется по SHA-256. Внутри work-dir создаётся отдельная папка запуска.

Последовательность обязательных этапов:

1. Проверка версий в исходниках и пригодности сохранённых extension binaries.
2. Загрузка и проверка публичных зависимостей.
3. Компиляция всех Kotlin main sources в JVM 11 class files.
4. Компиляция Java/Kotlin тестов; выполнение всего существующего JUnit suite и
   Python regression suite. Ошибка останавливает сборку до формирования кандидата.
5. Упаковка собственных classes/resources, затем D8-компиляция в Android DEX.
6. Генерация каталога штатным `util.PatchListGeneratorKt` из полученного MPP.

Нет режима пропуска тестов. Скрипт не выполняет публикацию, push или авторизацию.

## Повторное использование extensions

`extensions/extension.mpe` и `extensions/privacy.mpe` берутся из опубликованного
`patches-1.5.0-beta.2.mpp`, SHA-256:

`4819995d57f73128e3fab83b0b3f68b6addffb1c3c3a3a5a25f96082046d4ebb`.

Это повторное использование готовых файлов, а не их новая компиляция. Перед этим
проверяется точное совпадение набора и Git blob SHA всех 13 файлов `extensions/`
с опубликованным source tree `a0712941a810251697796e5abf4b407e1c771823`.
Хеши обоих MPE проверяются отдельно. Если хотя бы один исходник, manifest или
build-файл изменился, скрипт отказывается собирать кандидат: extensions необходимо
пересобрать обычным toolchain и отдельно обновить доказательства происхождения.

Test doubles Android API, тестовые classes и содержимое dependency JAR не
включаются в MPP. Classpath inputs для D8 также не становятся program inputs.

## Результаты и пределы проверки

В папке `output/` конкретного запуска находятся MPP, `patches-list.json`,
`build-provenance.json`, JUnit XML и журналы JVM/Python проверок. Путь к последнему
успешному результату записывается в `work-dir/latest-output.txt`. При ошибке
сохраняются журнал и `failure.json`; успешный output не создаётся.

Provenance содержит source commit/tree, SHA-256 исходного реестра, скрипта, lock,
зависимостей, extensions и итоговых файлов; версии Java/Python/zlib; число тестов
и экспортированных патчей. Поле `ci_build` всегда `false`. В manifest MPP также
записаны `Build-Method: standalone-public-toolchain` и `Source-Revision`.

Это сборка с закреплёнными зависимостями и проверяемым происхождением. Побайтовое
совпадение результатов между разными JDK, Python/zlib и хостами не заявляется.
Успешные tests, D8 и загрузка каталога не подтверждают запуск приложений, работу
серверов, авторизацию или оплату на устройстве. Статус APK проверяется отдельно.

## Сравнение со штатным CI

Для source commit `31284f954a57913df07caa4dc8f55b91aa314b57` получен
[артефакт штатного CI](https://github.com/Basil-AS/ru-apps-patches/actions/runs/46950481161).
В CI прошли 103 JVM и 36 Python тестов. SHA-256 MPP:

- Gradle CI: `59eedb477f341caafca7f62da508c7dc67f892355a50e7f048afe178fc136b1c`.
- Исследованный standalone кандидат до исправления module name:
  `afb8920d59b423ad8b725071f79e801cb52792930ec1f06292fd624c47b4f475`.

Каталог патчей и оба extension MPE совпали побайтово. Все 2787 DEX методов
совпали по инструкциям, регистрам, ссылкам, переходам и try/catch: изменённых,
добавленных и удалённых методов — 0. В DEX одинаковой длины различался только
один байт строки Kotlin module metadata и зависимые checksum/signature bytes.
Gradle сохраняет `app.template:patches`; предыдущая версия standalone скрипта
передавала `app.template_patches`. Теперь main-компиляция использует точное
имя `app.template:patches`.

Отдельное сравнение всех 388 JVM classes обнаружило различия module metadata,
debug/local-variable таблиц и их constant-pool ordering. После нормализации
module name и удаления debug attributes 387 classes совпали; оставшийся
`RemoveOzonAdsPatchKt` совпал после дополнительного удаления JVM `NOP`.
Исходные MPP при этом не изменялись. Полная побайтовая идентичность архивов не
следует из этого результата: отличаются directory entries, ZIP metadata,
manifest timestamp и standalone provenance fields. Новая сборка после замены
module name должна проверяться отдельно; само изменение параметра ещё не
является результатом такой сборки.
