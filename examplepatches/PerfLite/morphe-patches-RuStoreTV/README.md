<div align="center">

<img src="assets/banner.svg" alt="RuStore TV Patches" width="100%">

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/morphe-patches-RuStoreTV?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/morphe-patches-RuStoreTV?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/morphe-patches-RuStoreTV?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/morphe-patches-RuStoreTV?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/morphe-patches-RuStoreTV/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://github.com/PerfLite/morphe-patches-RuStoreTV/releases/latest"><b>⬇️ Скачать</b></a> ·
  <a href="https://github.com/PerfLite/morphe-patches-RuStoreTV/releases">📦 Все релизы</a>
</p>

</div>

## ⬇️ Скачать

| Файл | Описание | Ссылка |
|---|---|---|
| `patches-1.0.0.mpp` | Бандл патчей Morphe для RuStore TV | [Скачать](https://github.com/PerfLite/morphe-patches-RuStoreTV/releases/latest/download/patches-1.0.0.mpp) |

> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/morphe-patches-RuStoreTV/releases)

---

Источник патчей [Morphe](https://morphe.software/) для приложения **RuStore TV** (`ru.vk.store.tv`).

## Возможности

- **Сортировка по обновлениям:** Поднимает приложения с доступным обновлением в начало списка на витрине, затем установленные и остальные.
- **Бейдж «Обновление» на карточке:** Показывает «Обновление» вместо «Установлено» на витрине для приложений, у которых есть обновление.
- **Отключение рекламы и промо:** Убирает рекламу, промо-блоки и стартовый экран «Установите сразу».
- **Отключение аналитики и трекинга:** Вырезает MyTracker, Tracer, AltCraft, телеметрию и подменяет идентификатор устройства на нулевой UUID.

> ⚠️ При патчинге на смартфоне для 32-битного Android TV (`armeabi-v7a`) отключите «Удаление библиотек» в настройках Morphe Manager.

## Установка

Добавьте ссылку на репозиторий в **Morphe** в качестве источника патчей (Настройки → Источники → Добавить):

```
https://github.com/PerfLite/morphe-patches-RuStoreTV
```

> Целевое приложение: RuStore TV `1.117.0.3` (`1117003`), `minSdk 26`.

## Сборка

```
./gradlew :patches:buildAndroid
```

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE).

<p align="right"><a href="#top">↑ Наверх</a></p>
