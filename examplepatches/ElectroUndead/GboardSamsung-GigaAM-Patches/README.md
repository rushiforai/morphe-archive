# GboardSamsung GigaAM Patches (Morphe)

Единый форк [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) с офлайн-диктовкой **GigaAM-Dev**, облачными провайдерами ASR, внешним офлайн-словарём **YDIC**, звуками **iOS**, эмодзи **iOS** и доработками **Liquid Glass** — всё в одном источнике для **Morphe Manager**.

<p align="center">
  <a href="https://morphe.software/add-source?github=ElectroUndead/GboardSamsung-GigaAM-Patches"><img src="https://img.shields.io/badge/Morphe-Add%20Source%20(1%20Tap)-00b4d8?style=for-the-badge" alt="Add Source to Morphe"></a>
  <a href="https://github.com/ElectroUndead/GboardSamsung-GigaAM-Patches/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/GboardSamsung-GigaAM-Patches?style=for-the-badge&color=4caf50" alt="Latest Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/GboardSamsung-GigaAM-Patches?style=for-the-badge" alt="License"></a>
</p>

## Установка через Morphe Manager

1. **[Нажмите здесь, чтобы добавить источник в Morphe в 1 тап](https://morphe.software/add-source?github=ElectroUndead/GboardSamsung-GigaAM-Patches)**
   или добавьте URL манифеста вручную (*Настройки → Источники патчей → Добавить*):
   ```text
   https://raw.githubusercontent.com/ElectroUndead/GboardSamsung-GigaAM-Patches/main/patches-bundle.json
   ```
2. Выберите установочный файл **Gboard `18.8.3` (`arm64-v8a`)** в Morphe Manager.
3. Отметьте нужные патчи (все основные включены по умолчанию, отдельные патчи вроде **iOS Emoji** или **iOS Keyboard Sounds** можно включать и выключать по желанию) и соберите APK.

## Что добавлено поверх GboardSamsung (`v4.26.0`)

### Голосовой ввод (`GigaAM-Dev & Cloud Voice`)
- **Офлайн-распознавание `GigaAM-Dev`** (`alesha-pro/GigaAM-Dev-GGUF`) на базе нативного `transcribe.cpp` (`arm64-v8a`).
- **Скачивание модели прямо из настроек** с HuggingFace: `GigaAM-Dev-Q8_0.gguf` (255 МБ) или `GigaAM-Dev-10K-Q8_0.gguf` (255 МБ).
- **Общая папка моделей `/sdcard/GigaAM/`** (с фолбэком в приватную папку приложения).
- **Динамическая модалка диктовки GigaAM:** живая шкала уровня микрофона, таймер активной записи, кнопки «Пауза» / «Продолжить» с вставкой всех частей одним текстом, «Готово» / «Отмена» и защита от дублей.
- **Облачные провайдеры диктовки по API-ключу:**
  - **ElevenLabs** (`scribe_v2`)
  - **Deepgram** (`nova-3`)
  - **Groq** (`whisper-large-v3-turbo`)
- **Голос по правой части пробела:** удерживайте правый край пробела, пока говорите; отпустили — текст вставился. Плюс опция скрытия микрофона в шапке клавиатуры.
- **История диктовок и автокопирование:** последние 100 фраз в настройках и автоматическое копирование каждой распознанной фразы в буфер.
- **Длинные записи:** чанковая транскрибация длинного аудио.
- **Резервная копия настроек и ключей в JSON** (экспорт/импорт).

### Внешний офлайн-словарь (`YDIC`)
- Подсказки и предсказание следующего слова (биграммы/триграммы) поверх панели кандидатов Gboard.
- Отдельный тумблер, статус словаря и выбор `.ydic`-файла в настройках голоса.
- Удаление словаря больше не возвращает `/sdcard/Download`-файл; статус подсказывает, как выбрать словарь заново.

### Звуки iOS (`iOS Keyboard Sounds` — отдельный патч)
- Вшивает готовый пак звуков клавиатуры iOS (`key.mp3`, `back.mp3`, `function.mp3`) прямо в APK.
- Автоматически появляется в списке *Настройки патчей → Звуки клавиш* без ручного импорта `.zip`.

### Эмодзи iOS (`iOS Emoji` — отдельный патч)
- Вшивает `AppleColorEmoji.ttf` и заменяет отрисовку эмодзи в пикере, попапах, клавишах и подсказках Gboard на эмодзи Apple, не затрагивая обычный текст.

### Доработки Liquid Glass
- **Совместимость Liquid Glass + Keys Cafe:** оба эффекта работают одновременно без взаимного отключения и без поломки шейдера.
- **Плотная сетка клавиш:** тумблер в настройках Liquid Glass для компактных зазоров (`0.75dp × 1.0dp`) и скруглений.

### Дополнительные исправления
- **Кнопка очистки буфера обмена:** удаляет все элементы, включая закреплённые и служебные, и сразу обновляет список без повторного открытия панели.

### Все возможности апстрима `vortexnode/GboardSamsung`
Полностью сохранены все фичи `GboardSamsung v4.26.0`: Liquid Glass и Keys Cafe, Frosted Glass, переключатель палитр эмодзи в верхней панели для приложений, просмотр Emoji Kitchen, компактная лупа у курсора, обновлённые экраны «Что нового», история версий, «О программе» и «Поддержать», а также исправления #71, #76, #78, #80, #81, #83, #84.

## Локальная сборка

```powershell
# 1. Собрать единый .mpp
.\gradlew.bat :patches:buildAndroid

# 2. Собрать и подписать готовый APK в один проход
.\scripts\build-apk.ps1
```

## Авторы и благодарности
- **ElectroUndead** — форк, голосовой движок `GigaAM-Dev`, облачные провайдеры (ElevenLabs / Deepgram / Groq), внешний офлайн-словарь YDIC, патчи `iOS Keyboard Sounds` и `iOS Emoji`, доработки Liquid Glass — [Boosty](https://boosty.to/electroundead)
- **vortexnode** — апстрим-патчи [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung)
- **Jason Wu** — оригинальный автор патчей GboardSamsung
