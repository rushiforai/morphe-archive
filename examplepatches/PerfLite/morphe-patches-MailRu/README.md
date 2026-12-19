<div align="center">

<img src="assets/banner.svg" alt="Mail.ru Patches" width="100%">

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/morphe-patches-MailRu?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/morphe-patches-MailRu?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/morphe-patches-MailRu?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/morphe-patches-MailRu?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/morphe-patches-MailRu/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://github.com/PerfLite/morphe-patches-MailRu/releases/latest"><b>⬇️ Скачать</b></a> ·
  <a href="https://github.com/PerfLite/morphe-patches-MailRu/releases">📦 Все релизы</a>
</p>

</div>

## ⬇️ Скачать

| Файл | Описание | Ссылка |
|---|---|---|
| `patches-1.0.0.mpp` | Бандл патчей Morphe для Почты Mail.ru | [Скачать](https://github.com/PerfLite/morphe-patches-MailRu/releases/latest/download/patches-1.0.0.mpp) |

> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/morphe-patches-MailRu/releases)

---

Источник патчей [Morphe](https://morphe.software/) для приложения **Почта Mail.ru** (`ru.mail.mailapp`).

## Возможности

- **Отключение рекламы:** Отключает рекламные баннеры в списке писем (`kotlett`), нижний рекламный блок (`AdFloor`), полноэкранную рекламу и блоки MyTarget (`Appwall`).
- **Скрытие лишних вкладок:** Убирает вкладки «Облако», «Календарь» и «Сервисы» на нижней панели, оставляя только «Почта» и «Аккаунт».
- **Скрытие панели Нейропочты:** Скрывает верхнюю выдвижную панель «Ваша нейропочта» с виджетами над списком писем.

## Установка

Добавьте ссылку на репозиторий в **Morphe** в качестве источника патчей (Настройки → Источники → Добавить):

```
https://github.com/PerfLite/morphe-patches-MailRu
```

> Целевое приложение: Почта Mail.ru `15.120.1.157682` (`157682`), `minSdk 26`.

## Сборка

```
./gradlew :patches:buildAndroid
```

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE).

<p align="right"><a href="#top">↑ Наверх</a></p>
