<div align="center">

<img src="assets/banner.svg" alt="Zona Patches" width="100%">

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/morphe-patches-zona?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/morphe-patches-zona?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/morphe-patches-zona?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/morphe-patches-zona?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/morphe-patches-zona/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://github.com/PerfLite/morphe-patches-zona/releases/latest"><b>⬇️ Скачать</b></a> ·
  <a href="https://github.com/PerfLite/morphe-patches-zona/releases">📦 Все релизы</a>
</p>

</div>

## ⬇️ Скачать

| Файл | Описание | Ссылка |
|---|---|---|
| `patches-1.3.2.mpp` | Бандл патчей Morphe для FreeZona World | [Скачать](https://github.com/PerfLite/morphe-patches-zona/releases/latest/download/patches-1.3.2.mpp) |

> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/morphe-patches-zona/releases)

---

Источник патчей [Morphe](https://morphe.software/) для приложения **FreeZona World** (`free.zona`).

## Возможности

- **Автоповорот в ландшафт (Force landscape player):** Автоматически переключает плеер в альбомную ориентацию при старте воспроизведения фильма или сериала.
- **Приоритет качества (Preferred quality priority):** Запускает видео в качестве из настройки «Предпочитаемое качество» вместо последнего выбранного вручную, сохраняет озвучку и ожидает загрузки потоков высокого качества перед переключением на более низкое.
- **Фильтр озвучек (Voiceover filter):** Фильтрует аудиодорожки/озвучки по предпочитаемым (в порядке приоритета) и исключённым ключевым словам при автовоспроизведении.
- **Установка отдельным приложением (Install as a separate app):** Устанавливает пропатченную версию рядом с оригиналом под собственным именем пакета, позволяя оригиналу обновляться самостоятельно.
- **Видеобуфер (Video buffer):** Увеличивает буфер ExoPlayer (10 минут минимум, 20 минут максимум) для стабильного воспроизведения без подгрузок и заиканий.
- **Отключение аналитики (Disable analytics):** Вырезает трекинг событий, телеметрию ClickHouse, отчёты о сбоях и AppMetrica SDK для приватности и экономии батареи.
- **Отключение обновлений (Disable updates):** Отключает встроенную проверку обновлений, скачивание APK и запросы на установку обновления.
- **AMOLED тема (AMOLED theme):** Заменяет тёмно-серые фоны приложения на чисто чёрный (`#000000`) с опцией затемнения карточек и контейнеров.
- **Жесты в плеере (Player gestures):** Вертикальные свайпы слева/справа меняют яркость и громкость, горизонтальный свайп снизу перематывает видео на `±N` секунд (по умолчанию `15`, диапазон `5–60`).

## Установка

Добавьте ссылку на репозиторий в **Morphe** в качестве источника патчей (Настройки → Источники → Добавить):

```
https://github.com/PerfLite/morphe-patches-zona
```

> Целевое приложение: FreeZona World `3.0.75` (1075) / `3.0.76` (1076) / `3.0.77` (1077) / `3.0.78` (1078) / `3.0.79` (1079) / `3.0.80` (1080) / `3.0.82` (1082), доступно в [julay123/mobi.zona](https://github.com/julay123/mobi.zona/releases/latest).

## Сборка

```
./gradlew :patches:buildAndroid
```

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE).

<p align="right"><a href="#top">↑ Наверх</a></p>
