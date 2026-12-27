<p align="center">
  <img src="patches/src/main/resources/gboard/appicon/ic_gboardsamsung_dark.png" width="128" height="128" alt="Gboard ASR Icon" />
</p>

<h1 align="center">Gboard ASR</h1>

<p align="center">
  <b>Офлайн и облачное распознавание речи (GigaAM-Dev, ElevenLabs, Deepgram, Groq) + YDIC + все патчи GboardSamsung для Gboard</b><br/>
  <i>Offline &amp; Cloud ASR (GigaAM-Dev, ElevenLabs, Deepgram, Groq) + YDIC + all GboardSamsung patches for Gboard</i>
</p>

---

## Русский

**Gboard ASR** — форк [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) с интегрированным голосовым вводом, офлайн-словарем YDIC и собственным пакетом `gboardasr.com.google.android.inputmethod.latin`.

### Основные возможности
- **Офлайн-диктовка GigaAM-Dev (`transcribe.cpp`):** быстрое локальное распознавание русской речи без интернета, с выбором варианта модели и общей папкой `/sdcard/GigaAM`.
- **Два режима диктовки:** обычная (вывод текста после остановки) и **стриминг** с живым превью в модалке, автопрокруткой и защитой стыков слов.
- **Облачные провайдеры ASR:** **ElevenLabs (`scribe_v2`)**, **Deepgram (`nova-3`)**, **Groq (`whisper-large-v3-turbo`)** — работают через ту же модалку, историю и автокопирование в буфер обмена.
- **Плитка GigaAM в меню инструментов:** короткий тап открывает полные настройки, удержание (500 мс) — быстрое меню переключения режима стриминга и провайдера.
- **Офлайн-словарь YDIC:** подсказки и автокоррекция с возможностью скрытия стоковых подсказок Gboard.
- **Все патчи GboardSamsung (база v4.27.2):** Liquid Glass (с оптимизацией батареи), AMOLED Black, iOS-звуки и эмодзи, вторая панель, жесты пробела, язык по приложениям.

### Готовые APK
Свежие сборки (клон `Gboard ASR` и `Standalone`) лежат в постоянной папке на Яндекс.Диске:
- **Яндекс.Диск:** https://yadi.sk/d/F2cf7L8TA9C_Pg

### Установка патчей через Morphe Manager
Добавьте источник патчей в Morphe Manager:
```text
https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json
```

---

## English

**Gboard ASR** is a fork of [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) integrating offline & cloud speech recognition, the offline YDIC dictionary, and its own clone package (`gboardasr.com.google.android.inputmethod.latin`).

### Key Features
- **Offline GigaAM-Dev (`transcribe.cpp`):** fast local Russian ASR with model variant selection and shared `/sdcard/GigaAM` storage.
- **Two Dictation Modes:** standard (text inserted on stop) and **streaming** with live modal preview, auto-scroll, and seam-word guard.
- **Cloud ASR Providers:** **ElevenLabs (`scribe_v2`)**, **Deepgram (`nova-3`)**, and **Groq (`whisper-large-v3-turbo`)** routed through the same unified dictation modal, history, and clipboard flow.
- **GigaAM Quick-Access Tile:** short tap opens full settings; long-press (500 ms) opens the quick-switch menu for streaming mode and provider.
- **Offline YDIC Dictionary:** suggestions and autocorrect with optional hiding of stock Gboard suggestions.
- **All GboardSamsung Patches (v4.27.2 base):** Liquid Glass (battery optimized), AMOLED Black, iOS sounds & emoji, second toolbar, spacebar gestures, per-app language.

### Prebuilt APKs
Latest verified APKs (`Gboard ASR` clone and `Standalone`) are hosted on Yandex Disk:
- **Yandex Disk:** https://yadi.sk/d/F2cf7L8TA9C_Pg

### Morphe Manager Source
Add this patch source URL in Morphe Manager:
```text
https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json
```

### Upstream Attribution
Based on [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung).
## Active Patch Catalog (35 patches)

<details>
<summary>Language, AI, Suggestions &amp; Voice</summary>

- `GigaAM-Dev & Cloud Voice` — Offline GigaAM-Dev (`transcribe.cpp`), streaming mode, ElevenLabs/Deepgram/Groq cloud ASR, and offline YDIC dictionary.
- `Use Bluetooth Microphone` — Enable Voice typing -> Use Bluetooth microphone.

</details>