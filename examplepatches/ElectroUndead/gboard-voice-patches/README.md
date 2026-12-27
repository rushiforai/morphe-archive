# Gboard GigaAM-Dev & Cloud Voice (Morphe Patches)

Чистый, лёгкий независимый Morphe-источник **только с голосовыми патчами** для Gboard (`arm64-v8a`). Ставится напрямую поверх **стокового Gboard** (стабильного и Beta, `com.google.android.inputmethod.latin`) или поверх уже пропатченного **[vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung)** (`gboardsamsung.com.google.android.inputmethod.latin`).

## Подключение источника в Morphe Manager

Добавьте URL манифеста источника патчей в Morphe Manager (*Источники → «+» → URL источника*):

```text
https://raw.githubusercontent.com/ElectroUndead/gboard-voice-patches/main/patches-bundle.json
```

Или скачайте `.mpp` вручную в разделе [Releases](https://github.com/ElectroUndead/gboard-voice-patches/releases).

## Что внутри (`v1.5.0`)
- **Офлайн-распознавание `GigaAM-Dev`** (`alesha-pro/GigaAM-Dev-GGUF`) на базе нативного `transcribe.cpp` (`arm64-v8a`, сам `.mpp` — ~3.4 МБ).
- **Скачивание модели из настроек** с HuggingFace: `GigaAM-Dev-Q8_0.gguf` (255 МБ) или `GigaAM-Dev-10K-Q8_0.gguf` (255 МБ), общая папка моделей `/sdcard/GigaAM/`.
- **Облачные провайдеры диктовки по API-ключу**:
  - **ElevenLabs** (`scribe_v2`)
  - **Deepgram** (`nova-3`)
  - **Groq** (`whisper-large-v3-turbo`)
- **Проверка соединения (пинг):** встроенная кнопка в настройках тестирует все настроенные облачные ключи и показывает статус и задержку в миллисекундах.
- **Динамическая модалка диктовки:** заголовок всегда показывает реально активный движок (`ElevenLabs`, `Deepgram`, `Groq Whisper`, `GigaAM`), таймер, живая шкала уровня микрофона, пауза/продолжение, кнопки «Готово» и «Отмена», сохранение текста в буфер и историю при скрытии клавиатуры.
- **Потоковая диктовка (стриминг):** живой текст в поле ввода по мере речи (`StreamingTranscriptBuffer`), до 5 минут записи.
- **Голос по правой части пробела:** удерживайте правый край пробела, пока говорите — сверху клавиатуры появляется компактная плашка с таймером и уровнем голоса; отпустили — текст вставился.
- **Обновлённый тёмный интерфейс настроек:** `VoiceSettingsActivity` и все диалоги (включая «Историю диктовок») оформлены в едином тёмном скруглённом стиле Morphe.
- **Внешний офлайн-словарь (YDIC):** подсказки и предсказание следующего слова (биграммы/триграммы) поверх панели кандидатов Gboard с выбором `.ydic`-файла в настройках.
- **Совместимость «Жидкого стекла» и эффектов Keys Cafe** при установке поверх GboardSamsung.
- **Резервная копия настроек и ключей в JSON** (экспорт/импорт).

## Полная сборка со всеми патчами
Если нужен единый пакет сразу со всеми патчами интерфейса GboardSamsung + GigaAM/Cloud ASR — см. [ElectroUndead/Gboard-ASR](https://github.com/ElectroUndead/Gboard-ASR).

## Сборка

```powershell
# 1. Собрать только .mpp
.\gradlew.bat :patches:buildAndroid

# 2. Собрать готовый APK поверх vortexnode/GboardSamsung
.\scripts\build-apk.ps1
```

## Автор и благодарности
- **ElectroUndead** — голосовой движок `GigaAM-Dev`, облачные провайдеры (ElevenLabs / Deepgram / Groq), внешний офлайн-словарь (YDIC), совместимость Liquid Glass + Keys Cafe, управление с пробела и сборка независимого источника — [Boosty](https://boosty.to/electroundead)
- **vortexnode** — апстрим-патчи интерфейса и функций Samsung для Gboard: [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung)
