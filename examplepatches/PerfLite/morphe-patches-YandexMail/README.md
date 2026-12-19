<div align="center">

<img src="assets/banner.svg" alt="Yandex Mail Patches" width="100%">

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/morphe-patches-YandexMail?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/morphe-patches-YandexMail?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/morphe-patches-YandexMail?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/morphe-patches-YandexMail?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/morphe-patches-YandexMail/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://github.com/PerfLite/morphe-patches-YandexMail/releases/latest"><b>⬇️ Скачать</b></a> ·
  <a href="https://github.com/PerfLite/morphe-patches-YandexMail/releases">📦 Все релизы</a>
</p>

</div>

## ⬇️ Скачать

| Файл | Описание | Ссылка |
|---|---|---|
| `patches-1.0.0.mpp` | Бандл патчей Morphe для Яндекс Почты | [Скачать](https://github.com/PerfLite/morphe-patches-YandexMail/releases/latest/download/patches-1.0.0.mpp) |

> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/morphe-patches-YandexMail/releases)

---

Источник патчей [Morphe](https://morphe.software/) для приложения **Яндекс Почта** (`ru.yandex.mail`).

## Возможности

- **Отключение рекламы:** Отключает рекламные баннеры, нижний рекламный блок и нативную рекламу в списке писем.
- **Отключение промо-баннеров и апселов Яндекс 360:** Отключает всплывающие промо-окна Promozavr, промо-баннеры, верхнюю ленту Stories, подсказки в списке писем и баннер оплаты Яндекс 360.
- **Скрытие лишних вкладок:** Убирает вкладки «Календарь», «Алиса Про» и «Ещё» из нижней панели, оставляя только «Почта» и «Профиль».
- **Обход проверки подписи:** Отключает проверку подписи APK в Yandex Passport SDK и переключает тип аккаунта для входа без конфликта с другими приложениями Яндекса.
- **Исправление конфликта разрешений Яндекса:** Удаляет общее разрешение `com.yandex.permission.READ_CREDENTIALS` и меняет `passport_account_type` на `ru.yandex.mail.pass`, позволяя устанавливать пропатченную Почту рядом с другими приложениями Яндекса.

## Установка

Добавьте ссылку на репозиторий в **Morphe** (`v2.12.0-dev.4` или новее) в качестве источника патчей (Настройки → Источники → Добавить):

```
https://github.com/PerfLite/morphe-patches-YandexMail
```

> Целевое приложение: Яндекс Почта `9.35.1` (`128759`), `minSdk 32`.

## Сборка

```
./gradlew :patches:buildAndroid
```

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE).

<p align="right"><a href="#top">↑ Наверх</a></p>
