<div align="center">

<img src="assets/banner.svg" alt="RuStore Patches" width="100%">

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/morphe-patches-RuStore?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/morphe-patches-RuStore?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/morphe-patches-RuStore?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/morphe-patches-RuStore?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/morphe-patches-RuStore/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://github.com/PerfLite/morphe-patches-RuStore/releases/latest"><b>⬇️ Скачать</b></a> ·
  <a href="https://github.com/PerfLite/morphe-patches-RuStore/releases">📦 Все релизы</a>
</p>

</div>

## ⬇️ Скачать

| Файл | Описание | Ссылка |
|---|---|---|
| `patches-1.0.0.mpp` | Бандл патчей Morphe для RuStore | [Скачать](https://github.com/PerfLite/morphe-patches-RuStore/releases/latest/download/patches-1.0.0.mpp) |

> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/morphe-patches-RuStore/releases)

---

Источник патчей [Morphe](https://morphe.software/) для приложения **RuStore** (`ru.vk.store`).

## Возможности

- **Отключение рекламы:** Отключает рекламные блоки и баннеры, фичи рекламы и сбор Advertising ID.
- **Скрытие промо и онбординга:** Убирает промо-блоки, SDUI-промо, In-App уведомления, NPS-опросы, запросы оценок и экраны онбординга.
- **Скрытие окна входа:** Отключает навязчивое предложение авторизоваться при скачивании и обновлении приложений.
- **Отключение аналитики и трекинга:** Вырезает AppMetrica, MyTracker, Tracer, Omicron, AltCraft, Radar, метрики VK Push и подменяет идентификатор устройства на нулевой UUID.
- **Отключение сканера Касперского:** Отключает периодическую проверку и фоновый воркер `KasperskyScannerWorker`.
- **Исключение приложений Google Play:** Помечает приложения из Google Play (`com.android.vending`) как недоступные для перезаписи из RuStore.
- **Скрытие историй *(опционально)*:** Отключает In-App Stories.
- **Скрытие игровых функций *(опционально)*:** Скрывает игровой центр и веб-игры.

## Установка

Добавьте ссылку на репозиторий в **Morphe** в качестве источника патчей (Настройки → Источники → Добавить):

```
https://github.com/PerfLite/morphe-patches-RuStore
```

> Целевое приложение: RuStore `1.117.1.0` (`1117100`), `minSdk 26`.

## Сборка

```
./gradlew :patches:buildAndroid
```

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE).

<p align="right"><a href="#top">↑ Наверх</a></p>
