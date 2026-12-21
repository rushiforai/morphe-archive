<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/logo-dark.png">
  <source media="(prefers-color-scheme: light)" srcset="docs/assets/logo.png">
  <img src="docs/assets/logo.png" alt="GboardSamsung logo" width="92"/>
</picture>

# GboardSamsung

**Лучшее от Google. Эргономика и комфорт Samsung One UI.**

*Сфокусированный набор Morphe-патчей для Gboard без root-прав — объединяет движок ввода и подсказки Google с визуальными эффектами и кастомными звуками в стиле Samsung Keys Cafe, жестами Samsung, чистым AMOLED-чёрным фоном, цельным буфером обмена, текстовыми ярлыками и доработками, которых нет в стоковом Gboard.*

[English](README.md) · **Русский**

<p>
  <a href="https://morphe.software/add-source?github=vortexnode/GboardSamsung"><img src="https://img.shields.io/badge/Add%20to%20Morphe-1--Tap%20Install-1a73e8?style=for-the-badge&logo=android&logoColor=white" alt="Добавить в Morphe: в 1 тап" /></a>
  <a href="#-%D0%BF%D0%BE%D0%B4%D0%B4%D0%B5%D1%80%D0%B6%D0%B0%D1%82%D1%8C-%D0%BF%D1%80%D0%BE%D0%B5%D0%BA%D1%82"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-Boosty%20%E2%80%A2%20USDT%20%E2%80%A2%20BTC-F15F2C?style=for-the-badge&logo=buymeacoffee&logoColor=white" alt="Поддержать автора: Boosty, USDT, BTC" /></a>
  <a href="https://t.me/vortex_node"><img src="https://img.shields.io/badge/Telegram-%40vortex__node-26A5E4?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram: @vortex_node" /></a>
</p>

<details>
<summary>☕ <b>Поддержать автора</b> · Boosty · USDT (TRC20 / TON) · Bitcoin (BTC)</summary>
<br />

| Способ | Адрес / Ссылка |
| :--- | :--- |
| **Boosty (Visa / Mastercard / PayPal / СБП)** | [boosty.to/vortexnode/donate](https://boosty.to/vortexnode/donate) |
| **USDT (TRC20)** | `TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW` |
| **USDT (TON)** | `UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N` |
| **Bitcoin (BTC)** | `17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1` |

</details>

<br />

<p>
  <a href="https://github.com/vortexnode/GboardSamsung/releases/latest"><img src="https://img.shields.io/github/v/release/vortexnode/GboardSamsung?style=flat-square&label=release&color=00ACC1" alt="Последний релиз" /></a>
  <a href="https://github.com/vortexnode/GboardSamsung/releases"><img src="https://img.shields.io/github/downloads/vortexnode/GboardSamsung/total?style=flat-square&label=downloads&color=brightgreen" alt="Скачивания" /></a>
  <a href="https://github.com/vortexnode/GboardSamsung/actions/workflows/ci.yml"><img src="https://github.com/vortexnode/GboardSamsung/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
  <img src="https://img.shields.io/badge/patches-44-blue?style=flat-square" alt="44 патча" />
  <img src="https://img.shields.io/badge/Gboard-18.8.3%20APKM-1428A0?style=flat-square" alt="Целевой Gboard 18.8.3 APKM" />
  <img src="https://img.shields.io/badge/languages-20-6f42c1?style=flat-square" alt="20 языков" />
  <a href="LICENSE"><img src="https://img.shields.io/github/license/vortexnode/GboardSamsung?style=flat-square&color=green" alt="Лицензия GPL-3.0" /></a>
</p>

<br/>

[✨ Эксклюзивы](#-эксклюзивы-gboardsamsung) · [📸 Внешний вид](#-внешний-вид) · [⚖️ Сравнение](#%EF%B8%8F-gboardsamsung-vs-стоковый-gboard) · [⚡ Установка](#-быстрая-установка-через-morphe-manager) · [🧩 Каталог патчей](#-каталог-активных-патчей-42)

</div>

---

## ✨ Эксклюзивы GboardSamsung

Создан на базе [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches), очищен от 13 лишних/тайваньских патчей и дополнен **16 собственными эксклюзивными возможностями**, продуманными для ежедневного комфорта на One UI и современном Android:

<table>
  <tr>
    <td valign="top" width="50%">
      <h4>✨ Визуальные эффекты в стиле Samsung Keys Cafe <code>NEW</code></h4>
      Максимально точный перенос 2-слойного движка на Gboard: <b>8 эффектов подложки</b> под сеткой клавиш и строкой подсказок + <b>6 эффектов цвета клавиши</b> под чёткой буквой, с раздельными палитрами на 4 цвета, визуальным HSV-пикером и живой анимированной студией.
    </td>
    <td valign="top" width="50%">
      <h4>🔊 Кастомные звуки клавиш + Бэкап <code>NEW</code></h4>
      Вдохновлено Samsung Keys Cafe: импорт <code>.zip</code>-паков (раздельные звуки для обычных клавиш, Backspace и функциональных клавиш), свой ползунок громкости, автоотключение штатного звука Gboard и сохранение импортированных звуков в бэкап.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🎞️ 6 стилей анимации подсказок <code>NEW</code></h4>
      Выбирай из <b>6 анимаций в духе Keys Cafe</b> (Мягкая волна, Прыжок, Сжатие, Увеличение, Покачивание, Сдвиг) с живым визуальным превью прямо внутри <b>Плавной анимации подсказок</b>.
    </td>
    <td valign="top" width="50%">
      <h4>🎯 Вуаль «Управление курсором» для 2D-курсора <code>NEW</code></h4>
      Встроена в патч свайпа по пробелу: при удержании пробела затемняет клавиатуру и область под кнопками навигации до самого низа экрана с минималистичной иконкой One UI и надписью на <b>языке текущей активной раскладки</b> (20 языков), а в переводчике Gboard двигает курсор без затемнения.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>⚡ Текстовые ярлыки с учётом регистра</h4>
      Ярлыки в стиле клавиатуры Samsung: кликабельная пилюля-подсказка в верхней полосе, опция автозамены по пробелу с отменой по Backspace, плитка быстрого доступа и полный бэкап.
    </td>
    <td valign="top" width="50%">
      <h4>💬 Клавиша Enter в WhatsApp</h4>
      Показывает клавишу переноса строки (<b>Enter</b>) вместо кнопки отправки в чатах WhatsApp, не затрагивая поиск и другие мессенджеры.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🌍 Локализация на топ-20 мировых языков</h4>
      Раздел <b>Патчи</b> автоматически открывается на системном языке устройства среди <b>20 мировых языков</b> (с откатом на английский, если языка нет в списке), использует ленивую загрузку и ручной выбор.
    </td>
    <td valign="top" width="50%">
      <h4>⌫ Кнопка Backspace в буфере обмена</h4>
      Адаптивная светлая/тёмная плавающая кнопка удаления в стиле Samsung в правом нижнем углу буфера обмена с удержанием (отключается в <b>Буфер обмена → Основные</b>).
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🖤 AMOLED-чёрная тема</h4>
      Чистый чёрный фон <code>#000000</code> для клавиатуры, шапки и нижней панели навигации плюс графитовые клавиши (<code>#141414</code>) в тёмной теме — с полным сохранением акцентов <b>Material You</b>. Не конфликтует с матовым стеклом.
    </td>
    <td valign="top" width="50%">
      <h4>🔇 Отключение звука микрофона Rambler</h4>
      Полностью убирает раздражающий звуковой сигнал начала и окончания голосового ввода микрофона <b>Rambler</b> независимо от громкости и режима звука телефона.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🗑️ Очистка буфера обмена в 1 тап</h4>
      Аккуратная кнопка корзины в шапке буфера обмена (синхронизирована с подложками верхнего тулбара): удаляет все <b>незакреплённые</b> записи одним нажатием, бережно сохраняя все закреплённые.
    </td>
    <td valign="top" width="50%">
      <h4>🚫 Блокировка удержания Enter → одной рукой</h4>
      Убирает случайное включение режима одной руки при долгом нажатии Enter — сам Enter и кнопка режима одной руки в тулбаре работают как обычно.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>⌨️ Жесты пробела Samsung и 2D-курсор</h4>
      Свайп по пробелу в <b>3 режимах</b> (Samsung One UI цикл <code>1→2→3→4</code>, Gboard недавние, Свободный с памятью 5 сек), долгое нажатие для гибридного <b>2D-курсора</b> (влево/вправо/вверх/вниз) и отключаемые шевроны <code>&lt; Русский &gt;</code>.
    </td>
    <td valign="top" width="50%">
      <h4>⚪ Круглые подложки тулбара</h4>
      Адаптивные круглые подложки под 3–8 иконками верхнего тулбара с сохранением оригинальных иконок Google: цветные в Material You и белые/тёмные в системных темах. Отдельный тумблер для круга <code>38dp</code> под кнопкой <code>⊞</code>.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>📋 Буфер обмена Samsung (цельным блоком)</h4>
      Сохраняет скопированный текст одним аккуратным блоком как в клавиатуре Samsung — не даёт Gboard дробить одну запись на отдельные карточки для ссылок, телефонов, дат и адресов.
    </td>
    <td valign="top" width="50%">
      <h4>🔵 Подсветка новых настроек и «Что нового»</h4>
      Бирюзовая точка (<code>•</code>) на главном пункте <b>Патчи</b> пока есть непрочитанные функции + обновлённое окно <b>«Что нового»</b> с живыми анимированными превью, скриншотами и сворачиваемой историей версий.
    </td>
  </tr>
</table>

---

## 📸 Внешний вид

### ✨ v4.22.0 - Кнопка автозаполнения, полная вуаль курсора и ввод в переводчике

<table>
  <tr>
    <td align="center" valign="top" width="33%">
      <img src="docs/assets/preview-autofill-toolbar.jpg" alt="Кнопка автозаполнения на панели" width="260"/><br/>
      <sub><b>Кнопка автозаполнения</b>: вызов сохранённых паролей и ключей доступа (Bitwarden, Google, Samsung Pass) в одно нажатие, даже если системное окно не появляется само (по умолчанию отключена в настройках патчей)</sub>
    </td>
    <td align="center" valign="top" width="33%">
      <img src="docs/assets/preview-spacebar-cursor-veil.jpg" alt="Полная вуаль управления курсором" width="260"/><br/>
      <sub><b>Полная вуаль курсора</b>: затемнение при удержании пробела теперь доходит до самого низа экрана, закрывая и область под кнопками навигации</sub>
    </td>
    <td align="center" valign="top" width="33%">
      <img src="docs/assets/preview-spacebar-translate-cursor.jpg" alt="Управление курсором в переводчике" width="260"/><br/>
      <sub><b>Курсор в переводчике</b>: перемещение курсора пробелом во встроенном переводчике Gboard работает прямо по переводимому тексту без затемнения экрана</sub>
    </td>
  </tr>
</table>

### ✨ v4.20.0 — Эффекты Keys Cafe, кастомные звуки и студия анимаций подсказок

<p align="center">
  <img src="docs/assets/preview-key-effects-ru.gif" alt="Визуальные эффекты нажатия клавиш в стиле Keys Cafe" width="380"/>
</p>

<table>
  <tr>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-key-effects-studio-keyboard.jpg" alt="Студия эффектов — Клавиатура" width="210"/><br/>
      <sub><b>Студия · Клавиатура</b> — 8 живых эффектов подложки + своя палитра</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-key-effects-studio-keycolor.jpg" alt="Студия эффектов — Цвет клавиши" width="210"/><br/>
      <sub><b>Студия · Цвет клавиши</b> — 6 эффектов клавиши под буквой + своя палитра</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-custom-sounds.jpg" alt="Кастомные звуки клавиш" width="210"/><br/>
      <sub><b>Кастомные звуки</b> — импорт .zip-паков, громкость и автоотключение штатного звука</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-smooth-suggestions-studio.jpg" alt="Студия анимации подсказок" width="210"/><br/>
      <sub><b>Анимации подсказок</b> — 6 стилей в духе Keys Cafe с живым превью</sub>
    </td>
  </tr>
</table>

### ⚡ Текстовые ярлыки, Backspace в буфере и полный бэкап (Тёмная / Светлая)

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-text-shortcuts-dark.jpg" alt="Текстовые ярлыки — тёмная" width="205"/>
      <img src="docs/assets/preview-text-shortcuts-light.jpg" alt="Текстовые ярлыки — светлая" width="205"/><br/>
      <sub><b>Текстовые ярлыки</b> — список ярлыков в стиле Samsung (тёмная и светлая темы)</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-text-shortcuts-add-dark.jpg" alt="Добавление ярлыка — тёмная" width="205"/>
      <img src="docs/assets/preview-text-shortcuts-add-light.jpg" alt="Добавление ярлыка — светлая" width="205"/><br/>
      <sub><b>Добавление ярлыка</b> — быстрое создание с учётом регистра (тёмная и светлая темы)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-backspace-dark.jpg" alt="Backspace в буфере — тёмная" width="205"/>
      <img src="docs/assets/preview-clipboard-backspace-light.jpg" alt="Backspace в буфере — светлая" width="205"/><br/>
      <sub><b>Backspace в буфере обмена</b> — адаптивная плавающая кнопка удаления с удержанием</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-backup-result-dark.jpg" alt="Результат бэкапа — тёмная" width="205"/>
      <img src="docs/assets/preview-backup-result-light.jpg" alt="Результат бэкапа — светлая" width="205"/><br/>
      <sub><b>Полный бэкап и восстановление</b> — настройки патчей, звуковые паки, ярлыки, словарь и буфер</sub>
    </td>
  </tr>
</table>

### 🖤 AMOLED-чёрная тема, очистка буфера и круглые подложки тулбара

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-amoled-black.jpg" alt="AMOLED-чёрная тема" width="420"/><br/>
      <sub><b>AMOLED-чёрная тема</b> — чистый <code>#000000</code> до самого низа панели навигации + графитовые клавиши и акценты Material You</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-clear-all.jpg" alt="Очистка буфера в 1 тап" width="420"/><br/>
      <sub><b>Очистка буфера обмена</b> — кнопка корзины в шапке удаляет все незакреплённые записи одним нажатием, сохраняя закреплённые</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-material-you-dark.jpg" alt="Material You Тёмная" width="420"/><br/>
      <sub><b>Material You Тёмная</b> — динамические подложки + ⊞ и микрофон</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-material-you-light.jpg" alt="Material You Светлая" width="420"/><br/>
      <sub><b>Material You Светлая</b> — динамические пастельные подложки + ⊞ и микрофон</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-system-dark.jpg" alt="Системная Тёмная" width="420"/><br/>
      <sub><b>Системная Тёмная</b> — нейтральные тёмные круги в тон микрофону</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-system-light.jpg" alt="Системная Светлая" width="420"/><br/>
      <sub><b>Системная Светлая</b> — чистые белые круги в тон микрофону</sub>
    </td>
  </tr>
</table>

### 📋 Буфер обмена Samsung vs. Стоковый Gboard

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-samsung.jpg" alt="Буфер обмена Samsung" width="420"/><br/>
      <sub><b>Буфер обмена Samsung</b> — сохраняет скопированный текст одним цельным блоком</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-google.jpg" alt="Стоковый Gboard" width="420"/><br/>
      <sub><b>Стоковый Gboard</b> — дробит один скопированный текст на 4 отдельные карточки</sub>
    </td>
  </tr>
</table>

---

## ⚖️ GboardSamsung vs. Стоковый Gboard

| Возможность | **GboardSamsung** | Стоковый Gboard |
| :--- | :---: | :---: |
| **Визуальные эффекты в стиле Keys Cafe (8 подложки + 6 цвета клавиши + HSV)** | ✅ | ❌ |
| **Кастомные звуки клавиш (.zip паки, громкость, авто-мут, бэкап)** | ✅ | ❌ |
| **6 стилей анимации строки подсказок с живой студией** | ✅ | ❌ |
| **Свайп пробела Samsung (3 режима) + 2D-курсор + Вуаль курсора** | ✅ | ❌ |
| **Текстовые ярлыки с учётом регистра (пилюля-подсказка + пробел)** | ✅ | ❌ |
| **Клавиша Enter в WhatsApp (перенос строки вместо отправки)** | ✅ | ❌ |
| **AMOLED-чёрная тема `#000000` (включая навбар и акценты Material You)** | ✅ | ❌ |
| **Буфер обмена Samsung (цельный блок + корзина + плавающий Backspace)** | ✅ | ❌ |
| **Отключение сигнала микрофона Rambler** | ✅ | ❌ |
| **Блокировка удержания Enter → режим одной руки** | ✅ | ❌ |
| **Адаптивные круглые подложки тулбара + круг `⊞`** | ✅ | ❌ |
| **Топ-20 мировых языков + живое окно «Что нового»** | ✅ | ❌ |
| **Отключение обновлений Play Store и автовыбор APKM** | ✅ | ❌ |
| **Проверенные патчи сообщества (AI, Матовое стекло, Калькулятор, Темы и др.)** | ✅ *(33 патча)* | ❌ |

---

## ⚡ Быстрая установка через Morphe Manager

1. **[Нажми сюда, чтобы добавить GboardSamsung в Morphe в 1 тап](https://morphe.software/add-source?github=vortexnode/GboardSamsung)** — или открой [Morphe Manager](https://github.com/MorpheApp/morphe-manager) → **Источники** → **Добавить источник** и вставь:
   ```text
   https://github.com/vortexnode/GboardSamsung
   ```
2. Выбери рекомендуемый стоковый **Gboard `18.8.3` APKM Bundle** (`18.8.3.1022711984-release-arm64-v8a`). **Важно:** при откате Morphe Helper на APKPure скачивается обрезанный одиночный `.apk` без `libdictation_jni.so`, поэтому для работы **расширенного голосового ввода** скачивай `.apkm` бандл вручную с APKMirror (обычный `.apk` тоже патчится, но без расширенного голосового ввода).
3. Отметь нужные патчи (оставь **Package Rename**, чтобы ставить рядом со стоковым Gboard) и нажми **Патчить**.
4. Установи пропатченный APK и включи **GboardSamsung** в **Настройки → Система → Клавиатура**.

> [!TIP]
> **Обновляешься на новый релиз?** Ставь новый APK **поверх уже установленного** без удаления — личный словарь, звуковые паки, ярлыки и все настройки останутся на месте.

> [!NOTE]
> **Совместимость:** Протестировано на **Gboard `18.8.3` APKM Bundle (`18.8.3.1022711984-release-arm64-v8a`)** на Samsung Galaxy S22 / Android 16 / One UI 8. **Root не требуется.**

---

## 🧩 Каталог активных патчей (42)

**9 эксклюзивных патчей GboardSamsung** + **33 отобранных патча сообщества** (дополненных нашими функциями). Раскрой любую категорию:

<details>
<summary><b>✨ Опыт Samsung One UI и Keys Cafe (9 эксклюзивных патчей)</b></summary>

- **Key Press Visual Effects** *(NEW в v4.20.0)* — Вдохновлено Samsung Keys Cafe: 8 эффектов подложки под сеткой клавиш и строкой подсказок + 6 эффектов цвета клавиши под чёткой буквой, с раздельными палитрами на 4 цвета, визуальным HSV-пикером и живой студией.
- **Custom Key Press Sounds** *(NEW в v4.20.0)* — Вдохновлено Samsung Keys Cafe: импорт `.zip`-паков (раздельные звуки для клавиш, Backspace и функциональных клавиш), свой ползунок громкости, автоотключение штатного звука Gboard и сохранение в бэкап.
- **Smooth Suggestion Animations** *(Обновлено в v4.20.0)* — 6 стилей анимации слов в строке прогнозирования в духе Keys Cafe (Мягкая волна, Прыжок, Сжатие, Увеличение, Покачивание, Сдвиг) с живым превью.
- **Samsung Spacebar Gestures** *(Обновлено в v4.20.0)* — Свайп по пробелу в 3 режимах, долгое нажатие для **2D-курсора** с новой **вуалью «Управление курсором»** на языке активной раскладки (20 языков) и отключаемые шевроны `< Русский >`.
- **Text Shortcuts** — Текстовые ярлыки в стиле Samsung с учётом регистра, подсказкой в верхней полосе, автозаменой по пробелу и плиткой в тулбаре.
- **WhatsApp Enter Key** — Клавиша переноса строки (Enter) вместо кнопки отправки в чатах WhatsApp без влияния на поиск в других приложениях.
- **Toolbar Round Chips** — Адаптивные круглые подложки под 3–8 иконками тулбара + отдельный тумблер для кнопки `⊞` (синхронизировано с корзиной буфера обмена).
- **Custom App Icon** — Адаптивная светлая/тёмная иконка GboardSamsung под сквиркл One UI.
- **Disable Play Store updates** — Опциональный патч (`по умолчанию: выкл.`), выставляющий `versionCode 2147483647` для блокировки автообновлений из Play Store.

</details>

<details>
<summary><b>🎨 Темы, внешний вид и макет (12 патчей)</b></summary>

- **Access Points menu style** — Переключение нового и классического стиля меню инструментов.
- **Change emoji size** — Настройка размера эмодзи на клавиатуре.
- **Custom Theme** — Импорт своих ZIP-тем и тем из репозитория Rboard.
- **Emojis, stickers &amp; GIFs Tab Order** — Перестановка нижних вкладок перетаскиванием.
- **Enable split keyboard** — Включение разделённой клавиатуры.
- **Frosted Glass** — Живое размытие фона, прозрачность клавиш, бесшовный навбар и **AMOLED-чёрная тема** (`#000000` до самого низа + графитовые клавиши `#141414` с сохранением акцентов Material You).
- **Key Shape Selection** — Выбор формы клавиш (включая скруглённые/прямоугольные) в настройках темы.
- **Keypress Vibration Intensity Control** — Управление силой вибрации вместо длительности.
- **Rounded Keyboard Panel** — Настройка радиусов скругления панели клавиатуры.
- **Settings Homepage Override** — Переключение нового и старого вида главной настроек Gboard.
- **Top Toolbar Item Count** — Количество иконок на верхней панели (от 3 до 8).
- **Swipe Down to Dismiss Keyboard** — Свайп вниз по подсказкам или тулбару для скрытия клавиатуры.

</details>

<details>
<summary><b>⌨️ Ввод, правка и инструменты клавиатуры (9 патчей)</b></summary>

- **Clipboard Custom Character Limit** — Настройка максимальной длины записи в буфере обмена.
- **Clipboard Enhancements** — **Буфер обмена Samsung** (цельным блоком без дробления), **кнопка очистки незакреплённых** (синхронизирована с тулбаром), **плавающий Backspace в буфере**, расширенный срок хранения, лимит записей, строки превью и время создания.
- **Close Proactive Suggestions** — Кнопка закрытия на проактивных подсказках.
- **Custom Symbols** — Своя вкладка символов по долгому нажатию запятой.
- **Floating Web Search** — Плавающий веб-поиск прямо поверх клавиатуры.
- **Long-Press Editing Shortcuts** — Быстрые действия по долгому нажатию (Выбрать всё, Отменить, Копировать, Вырезать, Вставить, Повторить) + **блокировка режима одной руки по удержанию Enter**.
- **Quick Insert** — Панель быстрой вставки и иконка в тулбаре.
- **Simple Calculator** — Вычисление математических выражений прямо в строке подсказок.
- **Toolbar Editing Buttons** — Кнопки правки текста в меню тулбара.

</details>

<details>
<summary><b>🎙️ Языки, ИИ, подсказки и голос (7 патчей)</b></summary>

- **AI Writing Tools** — Инструменты письма ИИ для всех языков.
- **Advanced Voice Typing** — Расширенный голосовой ввод с автопунктуацией + **отключение писка микрофона Rambler**.
- **Dictionaries &amp; Predictions** — Выбор версий словарей/моделей (включая каталоги Pixel Delight).
- **Enable Inline Autofill Suggestions** — Встроенные подсказки автозаполнения.
- **Grammar Checker** — Проверка грамматики в исправлении текста.
- **Inline Suggestions** — Умный ввод (Smart Compose).
- **`Use Bluetooth Microphone`** — Использование Bluetooth-микрофона при голосовом вводе.

</details>

<details>
<summary><b>🛡️ Упаковка, безопасность и утилиты (5 патчей)</b></summary>

- **Add Gboard Signature Bypass** — Обход проверки подписи Gboard.
- **Backup &amp; Restore** — Полный бэкап и восстановление настроек патчей, импортированных звуковых паков, текстовых ярлыков, личного словаря, закреплённого буфера и настроек Gboard.
- **Developer options** — Локализованные настройки разработчика и редактор флагов.
- **Incognito Mode Toggle** — Кнопка режима инкогнито в тулбаре с контролем буфера обмена.
- **Package Rename** — Своё имя пакета Android (по умолчанию `gboardsamsung.com.google.android.inputmethod.latin`).

</details>

<details>
<summary><b>🧹 Исключённые патчи сообщества (13 убрано)</b></summary>

Чтобы проект оставался чистым и без конфликтующих жестов, следующие 13 патчей из `jasonwu1994/Gboard-patches` намеренно **не включены**:

1. `Enable OCR / Scan Text`
2. `Enable accessibility layout`
3. `Enable cursor trackpad mode` *(заменён на Samsung Spacebar Gestures)*
4. `English QWERTY Up-Flick Uppercase`
5. `FTP Server`
6. `G Logo on Spacebar`
7. `Latin Globe Key Ignore Interval`
8. `Shift + Backspace Forward Delete`
9. `Swipeable Custom Top Row`
10. `Web Clipboard`
11. `Zhuyin Bottom Row Key Sizes` *(только для Тайваня)*
12. `Zhuyin Quick Traditional/Simplified Toggle` *(только для Тайваня)*
13. `Zhuyin Slide Input` *(только для Тайваня)*

</details>

---

## ☕ Поддержать проект

Если **GboardSamsung** делает набор текста удобнее, ты можешь поддержать разработку (также доступно внизу раздела **Патчи → Угостить кофе**):

- **Boosty (Карта / СБП):** [boosty.to/vortexnode/donate](https://boosty.to/vortexnode/donate)
- **USDT (TRC20):** `TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW`
- **USDT (TON):** `UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N`
- **Bitcoin (BTC):** `17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1`

## 🛠️ Сборка и тестирование

```bash
./gradlew :patches:test :extensions:extension:testDebugUnitTest :extensions:calculator:testDebugUnitTest
```

## 📜 Происхождение и лицензия

- **Основа:** форк [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) (Jason Wu).
- **Автор форка:** [vortexnode](https://github.com/vortexnode).
- **Лицензия:** [GNU General Public License v3.0](LICENSE) (см. также [NOTICE](NOTICE)).
