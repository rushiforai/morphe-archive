<div align="center">

<img src="assets/banner.svg" alt="VK Video TV Morphe Patches" width="100%">

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/morphe-patches-vk-video-tv?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/morphe-patches-vk-video-tv?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/morphe-patches-vk-video-tv?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/morphe-patches-vk-video-tv?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/morphe-patches-vk-video-tv/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://github.com/PerfLite/morphe-patches-vk-video-tv/releases/latest"><b>⬇️ Скачать</b></a> ·
  <a href="https://github.com/PerfLite/morphe-patches-vk-video-tv/releases">📦 Все релизы</a>
</p>

</div>

## ⬇️ Скачать

| Файл | Описание | Ссылка |
|---|---|---|
| `patches-1.1.0.mpp` | Бандл патчей Morphe для VK Видео TV (`com.vk.tv`) | [Скачать](https://github.com/PerfLite/morphe-patches-vk-video-tv/releases/latest/download/patches-1.1.0.mpp) |

> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/morphe-patches-vk-video-tv/releases)

---

## Описание

Патчи Morphe для официального Android TV-приложения **VK Видео (`com.vk.tv`)** — блокировка видеорекламы и отключение телеметрии. Проверено на живом Android TV (`armeabi-v7a`, версия `2.44`): вход в аккаунт, перемотка, качество и воспроизведение без рекламы работают стабильно.

### Возможности

- **Блокировка видеорекламы (`Disable TV video ads`):** Отключение pre-roll, mid-roll и post-roll вставок в плеере через `TvPlayerAdsDelegate.kt`.
- **Блокировка данных и оверлея рекламы (`Disable instream ad data & overlay`):** Принудительный возврат `false` для `InstreamAd.canPlay()` и `InstreamAd.autoplayPreroll()`, а также отключение привязки рекламного оверлея `VideoAdLayout.bind(...)`.
- **Отключение автоплея превью (`Disable TV preview autoplay`):** Плитки на главном экране и в каталоге остаются статичными без автозапуска трейлеров (`TvVideoResource`).
- **Отключение наг-скрина входа (`Disable TV auth nag-screen`):** Глушит автоматические экраны с предложением входа при запуске и в каталоге, сохраняя ручной вход из профиля.
- **Поддержка внешней клавиатуры (`Enable external keyboard in TV search`):** Проброс символов, `Backspace` и `Enter` с аппаратной USB/Bluetooth-клавиатуры в поиск (`TvSearchView`).
- **Приватность и телеметрия (`Disable TV telemetry`):** Отключение отправки событий в `VkMainTracker` и логирования/выгрузки в `OneLog` / `OneLogImpl`.

### Установка

Добавьте репозиторий в Morphe Manager как удалённый источник:

```
https://github.com/PerfLite/morphe-patches-vk-video-tv
```

Либо вручную:
1. Скачайте `patches-1.1.0.mpp` со страницы [Релизы](https://github.com/PerfLite/morphe-patches-vk-video-tv/releases/latest).
2. Примените патчи к исходному APK/APKS **VK Видео TV (`com.vk.tv`, рекомендуется версия `2.44`)**.
3. Перед первой установкой удалите оригинальный `com.vk.tv` с телевизора (из-за другой подписи) и установите пропатченный APK через флешку, Send Files to TV или ADB:

```powershell
adb connect <IP_ТЕЛЕВИЗОРА>:5555
adb -s <IP_ТЕЛЕВИЗОРА>:5555 uninstall com.vk.tv
adb -s <IP_ТЕЛЕВИЗОРА>:5555 install -r vk-video-tv-morphe.apk
```

### Сборка

Требуется JDK 21 и GitHub-токен с правом `read:packages` (`gh auth refresh -s read:packages`):

```powershell
$env:GITHUB_ACTOR = (gh api user --jq .login)
$env:GITHUB_TOKEN = (gh auth token)

# Сборка JAR с патчами
.\gradlew.bat :patches:jar

# Или мерж .apks, патчинг и подпись напрямую -> vk-video-tv-morphe.apk
.\gradlew.bat :patches:patchVkVideo
```

### Лицензия

GPL-3.0 — см. [LICENSE](LICENSE).

<p align="right"><a href="#-скачать">↑ Наверх</a></p>
