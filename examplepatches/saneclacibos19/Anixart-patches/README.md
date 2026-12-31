# 🎬 Anixart patches

Смотрите аниме без рекламы и отвлекающих факторов. 🍿

Патч-пакет создан **Error404rt** на базе Morphe Patches.

[🇷🇺 Русский](README.md) | [🇬🇧 English](README.en.md)

[![Add to Morphe](https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge)](https://morphe.software/add-source?github=saneclacibos19/Anixart-patches)

## 🩹 Патчи

<!-- PATCHES_START EXPANDED -->
> **[v2.4.0](https://github.com/saneclacibos19/Anixart-patches/releases/tag/v2.4.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;3 patches total
<details open>
<summary>📦 Anixart&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 11.3 | 11.1 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Always show other sources](#always-show-other-sources) | Всегда показывает кнопку «Искать другие варианты» в результатах поиска источников. |  |
| [Remove ads](#remove-ads) | Смотрите аниме без отвлекающих баннеров рекламы. | • Баннерная реклама<br>• Межстраничная реклама<br>• Реклама перед Kodik |
| [Remove telemetry](#remove-telemetry) | Отключает сбор аналитики и телеметрии: AppMetrica, Firebase Analytics, телеметрию просмотров и инициализацию рекламного SDK. |  |

</details>

<!-- PATCHES_END -->

### Always show other sources

Патч добавляет кнопку «Искать другие варианты» к результатам поиска, даже когда приложение показывает только официальные сервисы. Кнопка запускает штатный поиск. Патч не меняет сетевые настройки и не гарантирует доступность видео у конкретного источника.

### Remove telemetry

Синхронизация истории просмотров и отметок о просмотренных сериях остаётся включённой.

Патч отключает сбор аналитики и телеметрии: инициализацию и отправку событий AppMetrica, регистрацию Firebase Analytics, собственную телеметрию просмотров Anixart и инициализацию рекламного SDK Яндекс. Push-уведомления продолжают работать через Firebase Cloud Messaging и AppMetrica Push (для доставки push сервисам передаётся токен устройства).

## 📱 Совместимость

- **Актуальный релиз:** v2.3.0
- **Версия:** 11.1
- **Патчи:** Always show other sources, Remove ads, Remove telemetry

Для Anixart 10.5 используйте предыдущий релиз [v2.1.1](https://github.com/saneclacibos19/Anixart-patches/releases/tag/v2.1.1), для Anixart 10.0 — [v1.0.0](https://github.com/Error404rt/Anixart-patches/releases/tag/v1.0.0).

## 🚀 Установка

1. Установите оригинальный **Anixart 11.1**.
2. Откройте Morphe Manager.
3. Нажмите [Open in Morphe](https://morphe.software/add-source?github=saneclacibos19/Anixart-patches) или добавьте вручную https://github.com/saneclacibos19/Anixart-patches.
4. Проверьте, что выбраны **Always show other sources**, **Remove ads** и **Remove telemetry**.
5. Соберите и установите пропатченное приложение.

## 🛠️ Разработка

Проект использует Morphe Patches Template и собирается через GitHub Actions.

Локальная сборка MPP:

```bash
./gradlew buildAndroid
```

Готовый файл появляется в patches/build/libs/patches-*.mpp.

## 📜 License

GPLv3.

**Anixart patches**

Maintained by [Error404rt](https://github.com/Error404rt).
