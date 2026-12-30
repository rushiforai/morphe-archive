<div align="center">

# Gboard ASR Standalone

**Чистый модульный набор Morphe-патчей для Gboard без форка GboardSamsung: офлайн GigaAM GGUF и TinyASR, облачная диктовка, словарь YDIC, язык по приложениям, iOS Emoji и звуки клавиш.**

[English](README.md) · **Русский**

<p>
  <a href="https://github.com/ElectroUndead/Gboard-ASR-Standalone/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/Gboard-ASR-Standalone?style=flat-square&label=release&color=00ACC1" alt="Последний релиз" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Поддержать-Boosty-F15F2C?style=flat-square" alt="Boosty" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/Gboard-ASR-Standalone?style=flat-square&color=green" alt="GPL-3.0" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR-Standalone&amp;name=Gboard%20ASR%20Standalone"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

</div>

---

**Gboard ASR Standalone** это независимый набор Morphe-патчей (`arm64-v8a`), в котором нет кода `GboardSamsung`.

Работает без root-прав в трёх вариантах:

1. **Напрямую на стоковый Gboard** (`com.google.android.inputmethod.latin`, стабильный или Beta). Если нужен отдельный клон рядом со штатным Gboard, включите патч **Standalone Package Rename** (`gboardasr.com.google.android.inputmethod.latin`).
2. **Вместе с официальным [`vortexnode/GboardSamsung`](https://github.com/vortexnode/GboardSamsung) в один проход:** включите **Экспертный режим (Expert Mode)** в Morphe Manager и отметьте патчи из обоих источников сразу.
3. **Вторым проходом поверх уже пропатченного APK `GboardSamsung`** (`gboardsamsung.com.google.android.inputmethod.latin`), без Экспертного режима.

## Установка через Morphe Manager

Нажмите кнопку ниже, чтобы добавить источник **Gboard ASR Standalone** в **Morphe Manager** в один клик:

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR-Standalone&amp;name=Gboard%20ASR%20Standalone"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Или добавьте короткую ссылку на репозиторий вручную в **Morphe Manager** (*Источники -> «+» -> URL источника*):

```text
https://github.com/ElectroUndead/Gboard-ASR-Standalone
```

### Бета-канал (`dev`) по этой же ссылке

Отдельная ссылка не нужна: откройте карточку источника **Gboard ASR Standalone** в Morphe Manager и включите тумблер **Предрелизные патчи (Pre-release patches)**, чтобы переключиться с `main` на тестовую ветку `dev` (с бета-функциями, например живым редактором панели диктовки).

## Включённые патчи (`9`)

Каждый патч независим и включается отдельно в Morphe Manager:

| Патч | По умолчанию | Что добавляет |
| :--- | :---: | :--- |
| **GigaAM-Dev & Cloud Voice** | Вкл | Офлайн-распознавание `GigaAM` GGUF (`GigaAM-Dev`, `Multilingual v2`), лёгкий `TinyASR` и облачные движки (`ElevenLabs Scribe v2`, `Deepgram Nova-3`, `Groq Whisper v3 Turbo`), стриминг, история диктовок и JSON-бэкап. В опции `offline_engines` (`all`, `gigaam`, `tinyasr`, `none`) можно выбрать нужные движки и уменьшить вес APK. |
| **Voice Spacebar Trigger** | Вкл | Удержание правой части пробела для голосовой диктовки и опция скрытия штатной кнопки микрофона в верхней панели. |
| **External YDIC Dictionary** | Вкл | Внешний офлайн-словарь `.ydic` с подсказками по префиксу/опечаткам и следующему слову, скрытием штатных подсказок и автозаменой по пробелу. |
| **Per-app keyboard language** | Вкл | Запоминает и автоматически включает выбранный язык Gboard для каждого установленного приложения. |
| **iOS Emoji** | Вкл | Встраивает шрифт `AppleColorEmoji.ttf` и включает эмодзи в стиле iOS с переключателем в настройках. |
| **iOS Keyboard Sounds** | Вкл | Встраивает набор звуков iOS (`key`, `back`, `function`). Работает автономно на стоковом Gboard, а в паре с `vortexnode/GboardSamsung` автоматически распаковывает набор `iOS` в «Кастомные звуки клавиш». |
| **Disable telemetry & federated learning** | Вкл | Отключает флаги телеметрии и федеративного обучения при запуске Gboard. |
| **Remove promotional banners** | Вкл | Скрывает встроенные промо-баннеры внутри клавиатуры. |
| **Standalone Package Rename** | Выкл | Смена имени пакета (`gboardasr.com.google.android.inputmethod.latin`) и названия приложения (`Gboard ASR`) для установки клоном без `GboardSamsung`. При сборке вместе с `GboardSamsung` оставляйте выключенным. |

Все настройки открываются прямо в настройках Gboard в пункте **Gboard ASR Patches**.

## Локальная сборка

Нужны JDK 17+, Android SDK и переменные `GITHUB_ACTOR` / `GITHUB_TOKEN` (для Morphe GitHub Packages).

```bash
./gradlew :extensions:voice:test :patches:test :patches:buildAndroid :patches:generatePatchesList
```

Готовый файл собирается в `patches/build/libs/gboard-asr-standalone-<version>.mpp`.

## Благодарности и лицензия

- Совместимо с **[Morphe Patcher / Morphe Manager](https://github.com/MorpheApp/morphe-patcher)** (подробнее в [NOTICE](NOTICE)).
- Офлайн-движки речи на базе **[GigaAM-Dev-GGUF](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF)** (`transcribe.cpp` / `ggml`) и **TinyASR**.
- Совместимо с официальными патчами **[vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung)** в Экспертном режиме и в два прохода (код `GboardSamsung` в этот репозиторий не включён).
- Если нужен единый бандл, где патчи `GboardSamsung` уже встроены, используйте **[ElectroUndead/Gboard-ASR](https://github.com/ElectroUndead/Gboard-ASR)**.

Лицензия [GPL-3.0](LICENSE). Поддержать проект можно на [Boosty](https://boosty.to/electroundead).
