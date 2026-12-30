<p align="center"><img src="branding/readme-boosty-banner-1600x400.png" alt="SwiftKey Reborn" width="100%"></p>

<p align="center">
  <img src="screenshots/icon-reborn.png" width="96" alt="SwiftKey Reborn" />
  &nbsp;&nbsp;
  <img src="screenshots/icon-reborn-beta.png" width="96" alt="SwiftKey Reborn Beta" />
</p>

<p align="center">
  <a href="../README.md">🇬🇧 English</a>
  &nbsp;&nbsp;|&nbsp;&nbsp;
  <strong>🇷🇺 Русский</strong>
</p>

<p align="center">
  <a href="https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/actions/workflows/build.yml"><img src="https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/actions/workflows/build.yml/badge.svg" alt="Build &amp; Test" /></a>
  <a href="https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/SwiftKey-GigaAM-Offline-Voice?color=4F86FF&label=Release" alt="Latest Release" /></a>
  <a href="https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases"><img src="https://img.shields.io/github/downloads/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/total?color=2EA043&label=Downloads" alt="Downloads" /></a>
  <a href="../LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-blue.svg" alt="License GPLv3" /></a>
  <a href="https://t.me/swiftkey_reborn"><img src="https://img.shields.io/badge/Telegram-%40swiftkey__reborn-26A5E4?logo=telegram&logoColor=white" alt="Telegram" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Boosty-Поддержать-F15F2C" alt="Boosty" /></a>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=ElectroUndead/SwiftKey-GigaAM-Offline-Voice&amp;name=SwiftKey%20Reborn"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

# SwiftKey Reborn — Офлайн-голос (GigaAM и TinyASR) и моды

**SwiftKey Reborn** — набор патчей Morphe для Microsoft SwiftKey с офлайн- и облачным голосовым вводом (**GigaAM v4 ONNX**, **GigaAM v4 Dev GGUF**, **GigaAM Multilingual v2 (21 язык, Q4_K_M / Q8_0 / ONNX)**, **Telegram TinyASR**, **GigaAM Ukrainian**, а также **Deepgram / Groq / ElevenLabs** и кнопка **✨ AI**), **встроенной панелью диктовки**, **каталогом 76 тем и 31 раскладки**, **Студией тем (Theme Studio)**, **Студией раскладок (Layout Studio)**, **Зонами жестов**, **Жидким стеклом (Liquid Glass v2)**, **Keys Cafe 60 FPS**, **панелью редактирования текста 5×6**, **бесконечным буфером обмена с бэкапом** и фирменным оформлением **SwiftKey Reborn**.

- **Релиз (ветка `main`, `v0.8.1`)** — для **Microsoft SwiftKey `9.13.21.4`** (`com.touchtype.swiftkey` и клон `com.touchtype.swiftkey.modded`), 27 публичных патчей (`swiftkey-reborn-patches-0.8.1.mpp`).
- **Бета (ветка `beta`, `v0.7.31-beta.23`)** — для **Microsoft SwiftKey Beta `9.13.22.5`** (`com.touchtype.swiftkey.beta`).
- URL репозитория остаётся `ElectroUndead/SwiftKey-GigaAM-Offline-Voice`, чтобы ссылки удалённого источника в Morphe Manager работали без перенастройки.

## Скриншоты и демо

| Жидкое стекло v2 + Keys Cafe (60 FPS) | Встроенная панель диктовки (TinyASR и ✨ AI) |
| :---: | :---: |
| <img src="screenshots/demo-effects.gif" width="380" alt="Жидкое стекло и Keys Cafe 60 FPS" /> | <img src="screenshots/demo-voice-dictation.gif" width="380" alt="Встроенная панель диктовки" /> |

| Студия тем и раскладок | Пакетные PNG-иконки (39 клавиш) | Студия раскладок |
| :---: | :---: | :---: |
| <img src="screenshots/demo-theme-studio.gif" width="230" alt="Студия тем" /> | <img src="screenshots/demo-batch-icons.gif" width="230" alt="Пакетные иконки" /> | <img src="screenshots/demo-layout-studio.gif" width="230" alt="Студия раскладок" /> |

| Настройки мода (Material 3) | Голосовой ввод (GigaAM / TinyASR / Cloud) | Панель диктовки |
| :---: | :---: | :---: |
| <img src="screenshots/mods-settings.png" width="240" alt="Настройки мода" /> | <img src="screenshots/voice-settings.png" width="240" alt="Голосовой ввод" /> | <img src="screenshots/dictation-panel.png" width="240" alt="Панель диктовки" /> |

> **Автор:** ElectroUndead — [github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice](https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice). Основано на [M1zir/swiftkey-clipboard-patches](https://github.com/M1zir/swiftkey-clipboard-patches) и [gusruben/swiftkey-mods](https://github.com/gusruben/swiftkey-mods); раскладки и темы от Tanh и 4PDA. Полный список благодарностей — в [docs/THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Установка

### Готовые компактные APK (~103 МБ)

Скачать готовые сборки (`arm64-v8a`, обычный `com.touchtype.swiftkey` и клон `com.touchtype.swiftkey.modded`, без тяжёлых опциональных `iOS emoji`, `iOS key sounds` и `GigaAM Ukrainian`):

- 📦 **[Яндекс.Диск — Актуальные версии](https://yadi.sk/d/JdJRbO2WQrChTQ)**

> Поверх официального SwiftKey из Google Play обычный APK не встанет (разные подписи) — сначала удалите стоковый SwiftKey либо ставьте **клон** рядом.

### Сборка через Morphe Manager

1. Установите [Morphe Manager](https://morphe.software/).
2. Нажмите кнопку ниже, чтобы добавить источник **SwiftKey Reborn** в Morphe Manager в один клик (для бета-сборок SwiftKey Beta `9.13.22.5` достаточно включить тумблер **Предрелизные патчи** в карточке источника):

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/SwiftKey-GigaAM-Offline-Voice&amp;name=SwiftKey%20Reborn"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Или добавьте удалённый источник вручную (прямая `raw`-ссылка):

| Вариант | Ветка | Ссылка источника для Morphe Manager |
|---|---|---|
| **Релиз `9.13.21.4`** (`com.touchtype.swiftkey`) | `main` | `https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/main/patches-bundle.json` |
| **Бета `9.13.22.5`** (`com.touchtype.swiftkey.beta`) | `beta` | `https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/beta/patches-bundle.json` |

3. Выберите нужные патчи и примените к стоковому APK (**SwiftKey 9.13.21.4** для `main` или склеенному из `.apkm` **SwiftKey Beta 9.13.22.5** для `beta`).
4. После установки откройте **Настройки SwiftKey → Настройки мода → Голосовой ввод GigaAM** и скачайте нужную модель.

Готовые `.mpp` лежат в [GitHub Releases](https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases). Подробная инструкция: [docs/guides/INSTALL.md](guides/INSTALL.md).

## Какой голосовой движок выбрать

| Движок / Модель | Для чего лучше всего | Размер | Языки |
|---|---|---:|---|
| **Telegram TinyASR** | Сверхлёгкий мгновенный офлайн-стриминг с пунктуацией и Silero VAD | ~32–36 МБ / пак | 75 языков (паки `en-ru-uk`, `uz`, `kk-ky`, СНГ и др.) |
| **GigaAM v4 (ONNX)** | Высокоточная повседневная русская и английская речь с пунктуацией | ~247 МБ | Русский, английский |
| **GigaAM v4 Dev (GGUF)** | Код, термины, CLI-команды и смешанная RU + EN речь | ~255 МБ | Русский, английский |
| **GigaAM Multilingual v2** | 21 язык (авто или выбор языка вручную для GGUF), варианты: **Q4_K_M** (~445 МиБ) / **Q8_0** (~795 МиБ) / **ONNX INT8** (~757 МБ) | 445–795 МБ | 21 язык (RU, EN, UZ, KK, KY, BE, DE, FR, ES и др.) |
| **GigaAM Ukrainian (ONNX CTC)** | Офлайн-диктовка на украинском (опциональный патч в `.mpp`) | ~225 МБ | Украинский |
| **Deepgram / Groq / ElevenLabs** | Облачный ASR по вашему API-ключу (+ кнопка `✨ AI` через Groq) | 0 МБ | Мультиязычный (`auto`) |

## Бэкап и перенос между сборками

В **Настройки мода → Бэкап и сброс → Сохранить бэкап (.zip)** можно в пару нажатий сохранить и восстановить (без рута):
- **Темы, текстуры и иконки** (Theme Studio)
- **Раскладки** (Layout Studio)
- **Буфер обмена (история, закреплённые и картинки буфера)** — переносится даже между бетой, релизом и клоном с автоподстройкой путей
- **Настройки мода и голоса** (включая выбранный язык и вариант `Multilingual v2`; облачные API-ключи не сохраняются в архив)

## Как устроен мод

```mermaid
flowchart LR
  Stock["Стоковый SwiftKey APK<br/>(9.13.21.4 / Beta 9.13.22.5)"] --> Morphe["Morphe Patcher<br/>(patches/ + swiftkey.mpe)"]
  Morphe --> Out["Компактный APK<br/>(~103 МБ, arm64-v8a)"]
  Out --> Voice["Голосовые движки<br/>ONNX / GGUF / TinyASR / Cloud + AI"]
  Out --> Studios["Студии и эффекты<br/>Theme Studio · Layout Studio · Liquid Glass · Keys Cafe"]
  Out --> Data["ModBackup (.zip)<br/>Настройки · Голос · Темы · Раскладки · Буфер и фото"]
```

## Документация и поддержка

- Telegram-канал: [@swiftkey_reborn](https://t.me/swiftkey_reborn)

- [Список изменений (CHANGELOG)](../CHANGELOG.md)
- [Инструкция по установке](guides/INSTALL.md) и [Голосовые модели](guides/MODELS.md)
- [Руководство по Студии тем](guides/THEME_STUDIO_GUIDE.md)
- [Сборка для разработчиков](dev/BUILDING.md) и [Лицензии](THIRD_PARTY_NOTICES.md)
- Поддержать разработку на Boosty: [boosty.to/electroundead](https://boosty.to/electroundead)

Проект не является официальным продуктом Microsoft, SwiftKey или Morphe.
