<h1 align="center">🧩 Дзен — Morphe Patches by «Айфона нет»</h1>

<p align="center"><strong>Набор патчей для <a href="https://morphe.software">Morphe</a> для приложения «Дзен».</strong></p>

<!-- BADGES_START -->
<p align="center">
  <a href="https://github.com/gomelbelarus/zen-morphe-patches/releases/latest"><img src="https://img.shields.io/github/v/release/gomelbelarus/zen-morphe-patches?label=RELEASE&style=flat-square&color=D4A72C" alt="Latest release"></a>
  <img src="https://img.shields.io/github/downloads/gomelbelarus/zen-morphe-patches/latest/total?label=DOWNLOADS&style=flat-square&color=2F80ED" alt="Downloads">
  <img src="https://img.shields.io/github/last-commit/gomelbelarus/zen-morphe-patches?label=UPDATED&style=flat-square&color=42B85A" alt="Updated">
</p>

<p align="center">
  <a href="https://github.com/gomelbelarus/zen-morphe-patches/stargazers"><img src="https://img.shields.io/github/stars/gomelbelarus/zen-morphe-patches?label=STARS&style=flat-square&color=D4A72C" alt="Stars"></a>
  <img src="https://img.shields.io/badge/PATCHES-9-D05A9B?style=flat-square" alt="Patches">
  <img src="https://img.shields.io/badge/STATUS-EXPERIMENTAL-E5534B?style=flat-square" alt="Experimental">
</p>

<p align="center">
  <a href="https://github.com/gomelbelarus/zen-morphe-patches/actions/workflows/release.yml"><img src="https://img.shields.io/github/actions/workflow/status/gomelbelarus/zen-morphe-patches/release.yml?label=BUILD&style=flat-square" alt="Build status"></a>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=gomelbelarus/zen-morphe-patches"><img src="https://img.shields.io/badge/MORPHE-ADD%20THIS%20SOURCE-18AEEB?style=flat-square" alt="Add this source to Morphe"></a>
</p>
<!-- BADGES_END -->

## ❓ About

Набор патчей для **Дзен** (`ru.zen.android`) под Morphe
(morphe-patcher 2.8.2, gradle-плагин `app.morphe.patches` 2.1.2). База — **Дзен 26.12.0 (311076676)**, также проверено на 26.11.2 (310275130).
Приложение удалено из Google Play, поэтому APK нужно брать из другого источника.

Состоит из **9 патчей**: 6 функциональных (реклама, заглушки рекламы под видео, аналитика,
рекламный ID, «Платные подписки», заставка AntiSplash) и 3 очистных (Clean, Draeable clean, Ultra zip). Все места в коде находятся
**фингерпринтами** (по строкам, именам исходных файлов и сигнатурам), а не по обфусцированным
именам вроде `PP/i` или `HC/n`, поэтому патчи переживут обновления при небольших изменениях кода.

> [!WARNING]
> **Версии 1.x — experimental.** Все патчи помечены как экспериментальные: в Morphe Manager
> у них значок «Экспериментальный». Патчи применяются без ошибок, а результат проверен
> разбором APK. Однако на устройстве сборка ещё не обкатана.

**Автор:** Айфона нет · [профиль на 4PDA](https://4pda.to/forum/index.php?showuser=1696789) · Telegram: [@DroidModded](https://t.me/DroidModded)

## 🚀 How to use

Нажмите кнопку **ADD THIS SOURCE** выше, чтобы добавить эти патчи в Morphe.

Или вручную добавьте адрес репозитория как источник патчей в Morphe:

```text
https://github.com/gomelbelarus/zen-morphe-patches
```

<a href="https://morphe.software/add-source?github=gomelbelarus/zen-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Morphe Manager сам скачивает последний релиз (`patches-*.mpp`) и сообщает об обновлениях.
Новые релизы собираются автоматически через GitHub Actions (`release.yml`) при каждом коммите
`feat:` или `fix:` в ветку `main`. Коммиты в ветку `dev` дают пре-релизы (`-dev.N`).

### 🔏 Подпись релизов

Каждый релиз `patches-*.mpp` подписан ключом Ed25519. Публичный ключ — [`morphe-signing.pub`](morphe-signing.pub):
`CcI1ttOGg8FsmWnCThfzyUMuacg7ZB8T64eIGnDC9Lg=`. Morphe Manager откажется устанавливать подменённый или изменённый файл.

## 🩹 Patches list

> [v1.2.2](https://github.com/gomelbelarus/zen-morphe-patches/releases/tag/v1.2.2) · `main` · **9 patches** · [Full details](PATCHES.md)

<details>
<summary><strong>Дзен</strong> · 9 patches</summary>

🎯 **Supported versions:**

`26.12.0` (experimental) · `26.11.2` (experimental)

---

| 💊 Patch | 📜 Description |
| --- | --- |
| **AntiSplash** | Убирает заставку с анимацией (видео `splash_low_res.mp4` / анимация логотипа), которая появляется при запуске после выгрузки приложения из памяти, и искусственную задержку «длительность анимации + 1,5 с». Лента открывается сразу после загрузки приложения; пока оно загружается, виден только статичный фон окна. Видео заставки (~0,85 МБ) удаляется из APK. |
| **Clean** | Удаляет из APK папку `kotlin/`, **папку `assets/dexopt/`** (baseline-профиль ART, вместе с `assets/art-profile/`), библиотеки `lib/x86` и `lib/x86_64`, неиспользуемые `libtrhook2.so` и `libxhook.so` (их JNI привязан к классу профайлера Systrace, который R8 уже вырезал), служебные файлы в корне (`*.properties`, `*.proto`, `DebugProbesKt.bin`, `kotlin-tooling-metadata.json`) и в `META-INF` (139 файлов: `*.version` библиотек androidx, лицензии, `version-control-info.textproto`, `verification.properties`; `META-INF/services` не трогается), **переводы на все языки, кроме русского и английского** (81 языковая конфигурация: `values-uk`, `values-kk`, `values-de`, `drawable-uk` … и псевдолокаль `en-rXC`; `resources.arsc` 5,3 → 2,7 МБ), все ресурсы `monetization_ads_*` (на 26.12.0 — 168 файлов + 176 записей values во всех языках). Также убирает из манифеста компоненты SDK Яндекс Рекламы: `AdActivity`, `YandexAdsInitializeProvider`, `IntegrationInspectorActivity`, `DebugPanelFileProvider`. Автоматически включает **Remove ads**. |
| **Disable analytics** | Отключает отправку статистики AppMetrica (Яндекс) и трекер myTracker (VK). |
| **Draeable clean** | Удаляет дубликаты графики разных плотностей (`ldpi`…`xxxhdpi`) в `drawable*`/`mipmap*` и оставляет `xxhdpi` (если `xxhdpi` нет — самый чёткий вариант). Векторы, `anydpi`, `nodpi` и ресурсы без плотности не трогаются. −1084 файла (~7,8 МБ). |
| **Hide paid subscriptions** | Убирает пункт «Платные подписки» из экрана настроек. |
| **Remove VideoADS** | Убирает пустые серые блоки-заглушки рекламы (скелетоны «реклама загружается»: серое превью, аватар и строки текста) под видео на экране просмотра и в лентах. Рекламное место (`AD_LOADING` / `AD_MT_LOADING`) сразу удаляется из списка штатным способом приложения, а если всё же успело появиться — вместо скелетона рисуется пустая полоска. |
| **Remove ads** | Убирает рекламу: карточки в ленте и статьях, баннеры, межстраничную и видеорекламу (pre/mid-roll). Загрузка рекламы Яндекса (`loadAd`) отключена, запросы к рекламным сетям не отправляются. **Реклама Яндекса на веб-страницах внутри приложения** (m.dzen.ru во встроенном браузере, вкладка «Главное», лонгриды, виджеты — в т. ч. полноэкранная `adfox_fullscreen`): во всех `WebViewClient` приложения запросы к РСЯ (`yandex.ru/ads/system/context.js`, `an.yandex.ru`, `yabs`), ADFOX, VK Рекламе, туннелям антиадблока и рекламной статистике получают пустой ответ, а рекламные карточки веб-ленты (`card-rtb`) и их серые заглушки скрываются CSS. |
| **Remove advertising ID permission** | Удаляет из `AndroidManifest.xml` разрешение `com.google.android.gms.permission.AD_ID` и разрешения Privacy Sandbox (`ACCESS_ADSERVICES_*`). |
| **Ultra zip** | Сжимает нативные библиотеки (`.so`) в APK вместо хранения без сжатия: `android:extractNativeLibs="true"`, при установке Android распакует их сам. −~3 МБ. |

</details>

> Размер APK: оригинал **58,2 МБ** → со всеми патчами **41,1 МБ**.

## 🛠 Building the `.mpp`

Нужны JDK 21+ и GitHub-токен (classic PAT с правом `read:packages`), потому что плагин Morphe
лежит в GitHub Packages.

1. Добавьте в `~/.gradle/gradle.properties`:
   ```properties
   gpr.user=ВАШ_GITHUB_ЛОГИН
   gpr.key=ghp_ВАШ_ТОКЕН
   ```
   Можно вместо этого задать переменные окружения `GITHUB_ACTOR` / `GITHUB_TOKEN`.
2. Соберите:
   ```bash
   ./gradlew buildAndroid generatePatchesList
   ```
3. Готовый файл: `patches/build/libs/patches-*.mpp`.

## 📲 Applying

* **Morphe Manager:** «Источники патчей» → добавить источник (кнопка выше) или локальный файл `.mpp` →
  выбрать APK «Дзен» → включить нужные патчи → Patch.
* **Morphe CLI:**
  ```bash
  java -jar morphe-desktop-all.jar patch -p patches-*.mpp zen.apk
  ```

Все патчи включены по умолчанию, и любой можно выключить отдельно.

## ⚠️ Known issues

* Если после обновления «Дзен» патч падает с `PatchException` или с ошибкой фингерпринта,
  значит, код в этом месте изменился. Пришлите новый smali — поправлю.
* Проверено: Дзен **26.12.0 (311076676)** и **26.11.2 (310275130)**, пакет `ru.zen.android`.
  Применились все **9 патчей**, а изменения в dex, манифесте и ресурсах сверены вручную.
  26.12.0: 57,0 МБ → 40,0 МБ со всеми патчами.
* Патчи **Clean**, **Draeable clean** и **Ultra zip** — очистные. Файлы данных в `okhttp3/` и `org/` патч
  **Clean** не трогает (удаляется только `NOTICE`): там список публичных суффиксов доменов OkHttp и данные парсера Markdown,
  без них возможны сбои в сети и при показе текста.
* `assets/dexopt/` (baseline-профиль) патчер Morphe создаёт заново для пропатченных dex уже
  после всех патчей, поэтому **Clean** подменяет готовый профиль пустым сразу после его создания.
  Без профиля первый запуск после установки чуть медленнее, дальше ART компилирует код сам.
  Если в новой версии Morphe это перестанет работать, патч не упадёт: профиль просто останется в APK.
* Lottie-анимации в `assets/` (`popup.json`, `stars_*.json`, `confetti.json` …) и данные
  `io/`, `phone-metadata/` (номера телефонов) приложение использует, поэтому они не удаляются.
* `res/raw/monetization_ads_keep.xml` (468 байт, правила `tools:keep`) API патчера удалить не даёт.
  На работу приложения файл не влияет.
* **Ultra zip:** `resources.arsc` обязан храниться несжатым (иначе Android 11+ не установит APK),
  а уровень сжатия задаёт сам патчер. Сжатые `.so` при установке распаковываются, поэтому
  на устройстве приложение займёт примерно на 4 МБ больше. Это плата за меньший APK.
* **Clean / языки:** остаются русский (ресурсы по умолчанию и `values-ru`) и английский
  (`values-en`, `en-rGB`, `en-rAU`, `en-rCA`, `en-rIN`). При любом другом языке системы приложение
  открывается на русском. Английского перевода интерфейса «Дзен» в самом приложении почти нет:
  на английском будут только системные элементы и строки библиотек, как и в оригинале.
* **Morphe CLI:** удаление `values-*` срабатывает, только если рабочая папка (`-t`) указана
  абсолютным путём. С относительным путём патчер 2.8.2 молча пропускает удалённые values-файлы.
  В Morphe Manager всё работает как надо.
* **AntiSplash:** системную заставку Android 12+ (значок приложения на тёмном фоне) отключить
  нельзя — её рисует сама система до запуска приложения. Патч убирает именно анимированную
  заставку приложения и ожидание её окончания.
* Пропатченный APK подписывается ключом Morphe Manager. Если «Дзен» уже установлен с подписью
  оригинала, его нужно сначала удалить.
