# vaas1k Morphe Patches

Единый бандл патчей Morphe от vaas1k. Объединяет и заменяет прежние отдельные репозитории:
- `vaas1k/morphe-patches-youtube`
- `vaas1k/morphe-patches-vk-video`
- `vaas1k/VK-Zen`

## Подключение в Morphe Manager

URL источника патчей:

```text
https://raw.githubusercontent.com/vaas1k/morphe-patches/main/patches-bundle.json
```

> **YouTube:** патчи для YouTube работают как аддон поверх официального бандла [`MorpheApp/morphe-patches`](https://github.com/MorpheApp/morphe-patches) — подключайте оба источника.

## Поддерживаемые приложения

| Приложение | Пакет | Основные возможности |
| :--- | :--- | :--- |
| YouTube (add-on) | `com.google.android.youtube` | Gemini Ask (кнопка в плеере), Expand Read More (раскрытие описаний и комментариев) |
| VK Видео | `com.vk.vkvideo` | Блокировка рекламы (лента, плеер, баннер), безлимитный фон, выбор качества, Expand Read More, отключение телеметрии, обход VPN-детекта и антитампера, клонирование, цвета иконки |
| VK Видео Android TV | `com.vk.tv` | Блокировка рекламы (прероллы/мидроллы/построллы, Vitrina live, баннер на паузе, snackbar подписки), обход VPN-regex, MyTracker, Tracer, клонирование, перекраска `tv_banner` |
| VK Zen (ВКонтакте) | `com.vkontakte.android` | Блокировка рекламы (лента, клипы, мессенджер, видео, баннеры, аудио), настройка навигации, офлайн-кеш и фоновая музыка, пуши, Expand Read More, качество видео, обход VPN/телеметрии/антитампера, клонирование, цвета иконки |

## Сборка

```bash
./gradlew :patches:buildAndroid :patches:generatePatchesList --no-daemon
```

Готовый бандл создаётся в `patches/build/libs/patches-<version>.mpp`, список патчей обновляется в `patches-list.json`.

<!-- AV_SCAN_START -->
[![Jotti AV: 0/14 угроз](https://img.shields.io/badge/Jotti%20AV-0%2F14%20%D1%83%D0%B3%D1%80%D0%BE%D0%B7-brightgreen?style=flat-square)](https://virusscan.jotti.org/ru-RU/filescanjob/w4l11hs31x)

| Файл | Релиз | Результат | Дата проверки | SHA-256 | Отчёт |
|---|---|---|---|---|---|
| `patches-1.0.1.mpp` | `v1.0.1` | Чисто (`0/14` угроз) | 30 декабря 2026 г. в 14:59:00 GMT+1 | `dbc04f34548464df2a3d8b40ee2b62f70f12960f3bd3fff7b5fc766e12c21004` | [Открыть отчёт на Jotti ↗](https://virusscan.jotti.org/ru-RU/filescanjob/w4l11hs31x) |

<details>
<summary>Подробные результаты (14 антивирусов)</summary>

| Антивирус | Базы | Вердикт |
|---|---|---|
| Avast | 30 дек. 2026 г. | Чисто |
| BitDefender | 30 дек. 2026 г. | Чисто |
| ClamAV | 30 дек. 2026 г. | Чисто |
| Cyren | 30 дек. 2026 г. | Чисто |
| Dr. Web | 30 дек. 2026 г. | Чисто |
| eScan | 30 дек. 2026 г. | Чисто |
| Fortinet | 30 дек. 2026 г. | Чисто |
| G DATA | 30 дек. 2026 г. | Чисто |
| Ikarus | 30 дек. 2026 г. | Чисто |
| K7 AV | 30 дек. 2026 г. | Чисто |
| Kaspersky | 30 дек. 2026 г. | Чисто |
| Trend Micro | 30 дек. 2026 г. | Чисто |
| VBA32 | 30 дек. 2026 г. | Чисто |
| ZXCore | 30 дек. 2026 г. | Чисто |

</details>
<!-- AV_SCAN_END -->
