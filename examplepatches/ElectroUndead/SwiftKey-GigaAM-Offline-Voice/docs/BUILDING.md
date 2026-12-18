# Сборка для разработчиков

## Требования

- JDK 21;
- Python 3.11 или новее;
- `curl`;
- Android SDK с `platforms;android-36`;
- Morphe Desktop 2.1.1 и R8 9.5.29. Скрипт `scripts/bootstrap.py` скачивает их сам и проверяет SHA-256.

Укажи путь к JDK в `JAVA_HOME`, а к Android SDK в `ANDROID_HOME`. Команды запускаются из корня репозитория.

## Собрать `.mpp`

Linux/macOS:

```sh
./scripts/build.sh
```

Windows PowerShell:

```powershell
python scripts/bootstrap.py
.\gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain
```

Готовый файл появится здесь:

```text
patches/build/libs/swiftkey-clipboard-patches-0.7.11.mpp
```

## Пропатчить оригинальный APK

Для локальной проверки нужен оригинальный standalone APK SwiftKey 9.13.21.4. Команда ниже применяет патчи, включённые по умолчанию, в том числе GigaAM:

```sh
java -Xmx8g -jar tools/morphe-desktop-2.1.1-all.jar patch \
  --patches patches/build/libs/swiftkey-clipboard-patches-0.7.11.mpp \
  --validate --bytecode-mode FULL \
  --out artifacts/patched-swiftkey-gigaam.apk \
  /path/to/SwiftKey-9.13.21.4.apk
```

На машине сборки Morphe нужен запас по куче: с `-Xmx3g` он падал с нехваткой памяти при записи dex и оставлял устаревший `result.json`. Для диагностики всех патчей добавляй `--ei 0..20` (все индексы), `--continue-on-error` и `--result-file <файл>`; итоговый результат читай из result-файла, а не из консоли (кириллица в логе может искажаться кодировкой).

Перед запуском создай папку `artifacts`. Команда записана для Linux/macOS; в PowerShell используй одну строку или обратный апостроф для переноса строк.

Скрипт `scripts/patch.sh` предназначен только для проверки **Keep clipboard history forever** и исключает остальные патчи. Для сборки с GigaAM используй команду выше.

Не применяй патч повторно к уже изменённому APK: каждый запуск должен начинаться с оригинального файла. Для обновления установленной модификации сохраняй ключ подписи.

При ручной подготовке APK для современных Android файлы `.so` и `resources.arsc` нужно упаковать без сжатия, выполнить выравнивание `zipalign -P 16 -f 4`, а затем подписать APK через `apksigner`. Это обязательно и для результата Morphe: его выходной APK может упаковать часть `.so` со сжатием, а в манифесте стока `extractNativeLibs=false` — такой APK отклоняется при установке (`INSTALL_FAILED_INVALID_APK: Failed to extract native libraries`). Если установка падает так, перепаковать APK с `.so` и `resources.arsc` без сжатия (stored), выровнять `zipalign -P 16 -f 4` и переподписать `apksigner` сохранённым ключом; этим ключом подписан и распространяемый `-fixed.apk` сборки 0.7.1.

## Флаг `--striplibs` и зависимости D8

- Флаг Morphe `--striplibs` трактуется как список ABI, которые нужно **оставить**, а не вырезать. Обратное понимание даёт сборку только с чужой ABI вместо целевой. После сборки проверяй состав zip по ABI: внутри должен остаться именно целевой набор нативных библиотек.
- Отдельные x86/x86_64 APK собирай этим флагом только как варианты без GigaAM: нативные библиотеки sherpa/transcribe есть только под arm64, поэтому GigaAM на x86/x86_64 работать не будет.
- Обязательно включай `kotlin-stdlib` в `swiftkey.mpe` для D8, иначе при работе движка `sherpa-onnx` возникнет `NoClassDefFoundError` на `kotlin.jvm.internal.Intrinsics`. Перед компиляцией через D8 проверь список зависимостей патча.

## Что проверяет сборка

- компиляцию Kotlin и Java-кода;
- упаковку `.mpp`;
- JVM-тесты расширения;
- генерацию каталога `patches-list.json` из собранного бандла.

Текущий каталог содержит **25 публичных патчей** под SwiftKey 9.13.21.4.

Чтобы проверить, что сохранённый каталог совпадает с результатом сборки, выполни `git diff --exit-code -- patches-list.json`.

Живую проверку на Android нужно выполнять отдельно: установить APK, открыть Google Keep, проверить обе модели и оба режима диктовки, затем посмотреть `logcat`.
