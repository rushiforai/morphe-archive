# Morphe Custom Patches

Патчи говнокод или же вайбкод, автор дебил, Обама обезьяна. Если что-то перестало работать, отправляйте issue. Ставится в [Morphe Manager](https://github.com/MorpheApp/morphe-manager) как дополнительный источник рядом с официальным `morphe-patches`.

## Что внутри

### Keyword content filter (Enhanced)
Исправленный фильтр по ключевым словам из ReVanced/Morphe:
- Починена работа с кириллицей и регулярными выражениями.
- Фильтрация видео на страницах каналов.
- Проверка субтитров с выбором языка и таймкодами в описании.
- Пауза Shorts при совпадении ключевых слов в субтитрах и пропуск Shorts по ключевым словам.
- Защита от нейрослопа: скрытие и пропуск роликов с меткой ИИ.
- Журнал срабатываний с карточками видео, комментариями и выбором полей при экспорте.

### Voice Over Translation (Yandex)
Закадровый перевод видео через Яндекс. Вынесен в отдельный неймспейс (`yandex_vot`), со встроенным VoT из Morphe не конфликтует.

## Установка

1. В Morphe Manager должен стоять официальный `morphe-patches`.
2. Добавьте этот репозиторий в источники патчей.
3. Отметьте нужные патчи при сборке YouTube.

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/sk1nnnny/morphe-patche/releases/tag/v1.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;2 patches total
<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Keyword content filter (Enhanced)](#keyword-content-filter-enhanced) | Upgrades the Morphe keyword content filter with visible-text protobuf extraction, Regex, AND ('&') operator, case-insensitive matching, channel filtering, subtitle keyword scanner, and debug mode. |  |
| [Voice Over Translation (Yandex)](#voice-over-translation-yandex) | Adds an option to enable Yandex voice-over translation of video audio tracks. Requires a Morphe Patches version with add-on support. |  |

</details>

<!-- PATCHES_END -->

## Credits

- Yandex VoT: [Jav1x](https://github.com/Jav1x), [anddea](https://github.com/anddea)
- Base: [Morphe Patches](https://github.com/MorpheApp/morphe-patches), [Morphe Manager](https://github.com/MorpheApp/morphe-manager)

## License

GNU General Public License v3.0
