# Результаты исследования Morphe

**Дата исследования:** 2026-12-25  
**Метод:** чтение публичных README и документации; исходный код GPL-проектов не копировался.  
**Важно:** это сведения об upstream Morphe, а не подтверждение работающей интеграции VibeGram.

## Подтверждено в публичной документации / исходниках

| Наблюдение | Источник | Статус |
|---|---|---|
| Gradle plugin описывает settings, patches и extension плагины | https://github.com/MorpheApp/morphe-patches-gradle-plugin | Подтверждено в README upstream |
| По умолчанию patches project ожидается в `patches/`, extensions — в `extensions/` | https://github.com/MorpheApp/morphe-patches-gradle-plugin | Подтверждено в README upstream |
| Template собирает MPP Gradle-задачей `buildAndroid` в `patches/build/libs/patches-*.mpp` | https://github.com/MorpheApp/morphe-patches-template | Подтверждено в README upstream |
| Patcher описывает MPP как JAR- или DEX-контейнер, загружает patch classes, применяет их к APK и возвращает изменённые DEX/resources | https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md | Подтверждено в документации upstream |
| Manager принимает remote sources из GitHub/GitLab и локальные MPP | https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md | Подтверждено в документации Manager |
| Локальные sources не обновляются автоматически; remote sources обновляются Manager | https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md | Подтверждено в документации Manager |
| Manager предупреждает, что source определяет содержимое патчинга, и рекомендует доверять только известным источникам | https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md | Подтверждено в документации Manager |
| Template release tooling генерирует patches list и bundle metadata; ручное редактирование generated files не рекомендуется | https://github.com/MorpheApp/morphe-patches-template | Подтверждено в README и release config upstream |
| Пример bundle metadata содержит created_at, description, download_url, signature_download_url, version | https://github.com/MorpheApp/morphe-patches-template/blob/main/patches-bundle.json | Подтверждено в текущем template-файле |

## Наблюдения по Manager CHANGELOG

Upstream CHANGELOG, прочитанный на дату исследования, использует заголовки с Markdown-ссылками на compare и категории вроде `Features` / `Bug Fixes`. Владелец установил для VibeGram отдельный формат `## X.Y.Z (YYYY-MM-DD)` и секции `Added` / `Fixed` / `Changed`.

**Подтверждённый факт об upstream:** в текущем просмотренном файле Manager видны категории `Features` / `Bug Fixes` и заголовки с compare-ссылками. Источник: https://github.com/MorpheApp/morphe-manager/blob/main/CHANGELOG.md

**Гипотеза / не проверено для VibeGram:** формат владельца `## X.Y.Z (YYYY-MM-DD)` с `Added` / `Fixed` / `Changed` может отличаться от формата, который ожидает или корректно отображает конкретная версия Manager. Одного просмотра upstream CHANGELOG недостаточно, чтобы утверждать, что Manager парсит эти категории или требует именно их. Также не проверено, как Manager отображает строки CHANGELOG, bundle description и patch list.

**Следующая проверка:** до первого релиза выбрать конкретную версию Manager и проверить отображение тестового CHANGELOG/bundle на отдельной тестовой сборке, не меняя production-каталог. До такой проверки формат остаётся проектным требованием, а совместимость — не подтверждённой гипотезой.

## Гипотезы / проектные предложения

- Структуру `patches/` и `extensions/` разумно рассматривать как вероятную основу будущего Gradle-проекта, если будет выбран актуальный Morphe plugin. **Гипотеза для VibeGram:** каталоги ещё не созданы.
- Сборка MPP в GitHub Actions представляется возможной, поскольку upstream template использует Gradle task в Actions. **Не проверено для VibeGram:** workflows отсутствуют.
- Подпись MPP может повысить обнаруживаемость подмены bundle, если Manager поддерживает ключ источника. **Не проверено:** signing key не создавался, release не выполнялся.

## Не проверено

- Сборка VibeGram MPP.
- Патчинг любого APK.
- Совместимость Telegram 13.4.6 build 74211 с Morphe Patcher.
- Установка или запуск результата на устройстве.
- Конкретные классы/методы/строки DEX Telegram.
- Точная версия plugin/patcher, которую следует закрепить в VibeGram.
- Совместимость требуемого формата CHANGELOG с установленной версией Manager.
- Фактическая работа подписи и валидации bundle.
- Приватный APK workflow и его политика доступа.

## Ограничения лицензии и атрибуции

Morphe Patches Gradle Plugin README указывает GPL-3.0 с дополнительным условием по Section 7, ограничивающим использование имени Morphe для производных проектов. VibeGram использует отдельное имя; перед распространением производных компонентов требуется самостоятельная проверка лицензий и NOTICE. Код из GPL-репозиториев в этот проект не копировался.

Источник: https://github.com/MorpheApp/morphe-patches-gradle-plugin
