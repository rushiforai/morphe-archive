<div align="center">

<img src="patches/src/main/resources/gboard/appicon/ic_gboardsamsung_dark.png" width="96" height="96" alt="Gboard ASR" />

# Gboard ASR

**Офлайн и облачный голосовой ввод (GigaAM, TinyASR, ElevenLabs, Deepgram, Groq) + словарь Яндекса (YDIC) + все патчи GboardSamsung**

[English](README.md) · **Русский**

<p>
  <a href="https://github.com/ElectroUndead/Gboard-ASR/releases/latest"><img src="https://img.shields.io/github/v/release/ElectroUndead/Gboard-ASR?style=flat-square&label=release&color=00ACC1" alt="Последний релиз" /></a>
  <a href="https://boosty.to/electroundead"><img src="https://img.shields.io/badge/Поддержать-Boosty-F15F2C?style=flat-square" alt="Boosty" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ElectroUndead/Gboard-ASR?style=flat-square&color=green" alt="GPL-3.0" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

</div>

---

**Gboard ASR** это набор Morphe патчей для Gboard (`18.8.3`, `arm64-v8a`), который добавляет быстрое офлайн и облачное распознавание речи, внешний офлайн словарь YDIC и полный набор доработок `GboardSamsung` в стиле Samsung One UI и Keys Cafe. Работает без root прав.

## Установка через Morphe Manager

Нажмите кнопку ниже, чтобы добавить источник **Gboard ASR** в **Morphe Manager** в один клик (для бета-канала `dev` включите тумблер **Предрелизные патчи** в карточке источника):

<p>
  <a href="https://morphe.software/add-source?github=ElectroUndead/Gboard-ASR&amp;name=Gboard%20ASR"><img src="https://img.shields.io/badge/ADD%20TO%20MORPHE-1--TAP%20INSTALL-1a73e8?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Add to Morphe — 1-Tap Install" /></a>
</p>

Или добавьте этот источник вручную в **Morphe Manager**, чтобы пропатчить свой APK файл Gboard:

```text
https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json
```

Собранные бандлы патчей `.mpp` приложены к каждому [релизу на GitHub](https://github.com/ElectroUndead/Gboard-ASR/releases). Готовые APK в этом репозитории не размещаются.

| Режим сборки | Имя пакета | Как устанавливается |
| :--- | :--- | :--- |
| **Клон (с патчем Package Rename)** | `gboardasr.com.google.android.inputmethod.latin` | Ставится рядом с обычным Gboard как отдельная клавиатура **Gboard ASR**. |
| **Standalone (без Package Rename)** | `com.google.android.inputmethod.latin` | Сохраняет штатное имя пакета (требует предварительного удаления обычного Gboard). |

### Модульный конструктор патчей Gboard ASR (добавлено поверх GboardSamsung)

Все патчи Gboard ASR разделены на независимые модули и не зависят от патчей GboardSamsung, поэтому их можно комбинировать как угодно или ставить прямо на чистый Gboard:
- **`GigaAM-Dev & Cloud Voice`**: офлайн и облачный голосовой ввод; опция `offline_engines` позволяет выбрать, какие движки вшить в APK (`GigaAM + TinyASR`, только `GigaAM`, только `TinyASR` или `Cloud only` без нативных `.so`).
- **`Voice Spacebar Trigger`**: диктовка удержанием правого края пробела и скрытие штатного микрофона в шапке.
- **`External YDIC Dictionary`**: офлайн словарь `.ydic` с подсказками и автозаменой (работает независимо от голоса).
- **`Per-app keyboard language`**: автоматическое переключение на выбранный язык клавиатуры отдельно для каждого приложения.
- **`iOS Emoji`**: отображение эмодзи Apple Color Emoji в пикере, клавишах и подсказках (переключается в настройках).
- **`iOS Keyboard Sounds`**: встроенный пак звуков iOS (работает и с Samsung Custom Key Sounds, и отдельно на чистом Gboard).
- **`Disable telemetry & federated learning`** и **`Remove promotional banners`**: отключение телеметрии / фонового обучения и удаление промо баннеров внутри Gboard.
- **`Standalone Package Rename`** (выключен по умолчанию): клонирование чистого Gboard без патчей GboardSamsung.

---

## Голосовой ввод, словарь и дополнения

Настраивается в разделе **Настройки Gboard ASR -> Gboard ASR Patches** (показываются только установленные модули):

### Офлайн распознавание речи (работает без интернета)
Модели скачиваются прямо из настроек клавиатуры, чтобы сам APK оставался лёгким:
- **GigaAM Multilingual v2 (GGUF, 21 язык + автоопределение, сама ставит знаки препинания и заглавные буквы):**
  - `Q4_K_M` (~445 МБ): лучший выбор для большинства телефонов, быстро работает и экономит оперативную память.
  - `Q8_0` (~795 МБ): максимальная точность, подходит для телефонов с 12+ ГБ ОЗУ.
  - Языки: автоопределение, русский, английский, казахский, кыргызский, узбекский, белорусский, таджикский, туркменский, азербайджанский, армянский, грузинский, башкирский, татарский, немецкий, французский, испанский, итальянский, нидерландский, польский, португальский, румынский.
- **GigaAM-Dev и GigaAM-Dev 10K (GGUF):** офлайн модели под русский язык на базе `transcribe.cpp`.
- **TinyASR (~32 МБ):** очень лёгкий и быстрый офлайн движок с выводом текста прямо во время речи. Есть 14 языковых пакетов (RU/EN/UK, UZ латиница и кириллица, KK/KY, TR/AZ и другие).
- **Общая папка `/sdcard/GigaAM`:** скачанные модели сохраняются на телефоне и не пропадают при переустановке или обновлении клавиатуры.

### Облачные провайдеры (по своим API ключам)
- **ElevenLabs Scribe v2**, **Deepgram Nova-3** и **Groq Whisper v3 Turbo**.
- Встроенная проверка соединения (пинг) для всех добавленных ключей.
- В любой момент можно переключиться обратно на штатный голос Google.

### Управление диктовкой и удобства
- **Два режима диктовки:** **По кнопке «Готово»** (удобнее для крупной `Multilingual v2` и облачных сервисов) и **Стриминг** (текст печатается по ходу речи: `-> В поле` без дублирования фраз или `-> В окно` предпросмотра).
- **Чувствительность микрофона (`Высокая` / `Авто` / `Низкая`):** адаптивный детектор речи и безопасное усиление для тихих микрофонов (тишину не усиливает, чтобы модели не додумывали слова).
- **Диктовка по правому краю пробела:** зажмите правую часть пробела и говорите, отпустите, и текст сразу вставится.
- **Плитка GigaAM в панели инструментов:** короткое нажатие открывает полные настройки, удержание открывает быстрое меню смены режима и движка.
- Можно скрыть стандартный значок микрофона в шапке, включить автокопирование каждой фразы в буфер обмена, смотреть историю диктовок и сохранять все настройки и ключи в JSON файл.
- Вырезаны назойливые промо баннеры и телеметрия внутри Gboard.

### Внешний офлайн словарь Яндекса (YDIC)
- Подсказки слов и автозамена опечаток по пробелу из большого русского словаря `yandex_max_ru.ydic` (~52 МБ). Чтобы отменить замену, достаточно нажать Backspace.
- Можно скрыть стандартные подсказки Gboard, пока активен словарь YDIC (ярлыки верхней панели при этом не пропадают).
- **Как подключить:** скачайте `yandex_max_ru.ydic` в папку `/sdcard/GigaAM/` или `/sdcard/Download/` (клавиатура найдёт его сама) либо выберите вручную через **Gboard ASR Patches -> Дополнения и словарь -> Выбрать .ydic**.

---

## Возможности GboardSamsung (One UI и Keys Cafe)

Настраивается в разделе **Настройки Gboard ASR -> Патчи**:

- **Эффекты и звуки в стиле Keys Cafe:** 8 эффектов подсветки фона и 6 эффектов подсветки клавиш со своими цветами (работают и вместе с Liquid Glass), встроенные звуки в стиле iOS, импорт любых `.zip` паков со звуками, повтор звука и вибрации при удержании `Delete` и 6 плавных анимаций подсказок.
- **Жесты пробела Samsung и 2D курсор:** свайп по пробелу для переключения языков (3 режима), удержание пробела для 2D курсора во все стороны с затемняющей вуалью (во встроенном переводчике работает без затемнения), поиск выделенного текста в браузере с выбором браузера и отключаемые шевроны `< Русский >`.
- **Темы и внешний вид:** чистая чёрная AMOLED тема (`#000000` до самого низа экрана) с сохранением акцентов Material You, матовое стекло (Frosted Glass и Liquid Glass) с живым размытием и опцией плотной сетки клавиш, импорт ZIP тем (в том числе из Rboard), форма клавиш, скругление панели, размер эмодзи, разделённая клавиатура, от 3 до 8 иконок на верхней панели с круглыми подложками и скрытие клавиатуры свайпом вниз.
- **Буфер обмена как в Samsung:** сохраняет скопированный текст цельным блоком (не режет сообщение на отдельные карточки со ссылками и телефонами), плавная очистка в один тап с мгновенным обновлением списка, плавающий Backspace прямо в буфере и увеличенный лимит хранения.
- **Полезные инструменты:** текстовые ярлыки с учётом регистра, клавиша Enter вместо отправки в чатах WhatsApp, кнопка автозаполнения паролей (Bitwarden, Google, Samsung Pass), калькулятор прямо в строке подсказок, быстрые действия по долгому нажатию, режим инкогнито, инструменты письма ИИ, проверка грамматики, Bluetooth микрофон, полный бэкап настроек и общий сброс всех патчей в один тап.

---

## Сборка из исходников

```powershell
# Собрать единый бандл патчей Morphe (.mpp)
.\gradlew.bat :patches:buildAndroid

# Прогнать тесты голосового модуля
.\gradlew.bat :extensions:voice:test

# Пропатчить и подписать APK локально
powershell -ExecutionPolicy Bypass -File .\scripts\build-apk.ps1
```

---

## Автор и поддержка

Автор мода GigaAM / Gboard ASR: **ElectroUndead**

- **Репозиторий GitHub:** https://github.com/ElectroUndead/Gboard-ASR
- **Профиль GitHub:** https://github.com/ElectroUndead
- **Boosty:** https://boosty.to/electroundead
- **Профиль на 4PDA:** https://4pda.to/forum/index.php?showuser=1951052

## Благодарности и лицензия

- Основано на проектах [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) и [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches).
- Офлайн модели речи работают на базе [GigaAM](https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf), `transcribe.cpp` и [TelegramMessenger/TinyASR](https://huggingface.co/TelegramMessenger/TinyASR).
- Распространяется по лицензии [GPL-3.0](LICENSE).
