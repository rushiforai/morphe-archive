<h1 align="center">🧩 Plus Messenger — Morphe Patches by «Айфона нет»</h1>

<p align="center"><strong>Набор патчей для <a href="https://morphe.software">Morphe</a> для приложения Plus Messenger.</strong></p>

<!-- BADGES_START -->
<p align="center">
  <a href="https://github.com/gomelbelarus/plusmessenger-morphe-patches/releases/latest"><img src="https://img.shields.io/github/v/release/gomelbelarus/plusmessenger-morphe-patches?label=RELEASE&style=flat-square&color=D4A72C" alt="Latest release"></a>
  <img src="https://img.shields.io/github/downloads/gomelbelarus/plusmessenger-morphe-patches/latest/total?label=DOWNLOADS&style=flat-square&color=2F80ED" alt="Downloads">
  <img src="https://img.shields.io/github/last-commit/gomelbelarus/plusmessenger-morphe-patches?label=UPDATED&style=flat-square&color=42B85A" alt="Updated">
</p>

<p align="center">
  <a href="https://github.com/gomelbelarus/plusmessenger-morphe-patches/stargazers"><img src="https://img.shields.io/github/stars/gomelbelarus/plusmessenger-morphe-patches?label=STARS&style=flat-square&color=D4A72C" alt="Stars"></a>
  <img src="https://img.shields.io/badge/PATCHES-15-D05A9B?style=flat-square" alt="Patches">
</p>

<p align="center">
  <a href="https://github.com/gomelbelarus/plusmessenger-morphe-patches/actions/workflows/release.yml"><img src="https://img.shields.io/github/actions/workflow/status/gomelbelarus/plusmessenger-morphe-patches/release.yml?label=BUILD&style=flat-square" alt="Build status"></a>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=gomelbelarus/plusmessenger-morphe-patches"><img src="https://img.shields.io/badge/MORPHE-ADD%20THIS%20SOURCE-18AEEB?style=flat-square" alt="Add this source to Morphe"></a>
</p>
<!-- BADGES_END -->

## ❓ About

Набор патчей для **Plus Messenger** (`org.telegram.plus`) под Morphe
(morphe-patcher 2.8.2, gradle-плагин `app.morphe.patches` 2.1.2). База — **Plus Messenger 13.4.3.0 (22791)**.

Состоит из **14 патчей**: 9 переориентировано на якоря сборки 13.4.3.0,
ещё 4 — очистные, созданные с нуля, и 2 новых — имя приложения и язык.
Все места в коде находятся
**фингерпринтами** (по TL-классам, строкам и сигнатурам), а не по обфусцированным именам
вроде `co8`/`qq8`, поэтому патчи переживут обновления при небольших изменениях кода.

**Автор:** Айфона нет · [профиль на 4PDA](https://4pda.to/forum/index.php?showuser=1696789) · Telegram: [@DroidModded](https://t.me/DroidModded)

## 🚀 How to use

Нажмите кнопку **ADD THIS SOURCE** выше, чтобы добавить эти патчи в Morphe.

Или вручную добавите адрес репозитория как источник патчей в Morphe:

```text
https://github.com/gomelbelarus/plusmessenger-morphe-patches
```

<a href="https://morphe.software/add-source?github=gomelbelarus/plusmessenger-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Morphe Manager сам скачивает последний релиз (`patches-*.mpp`) и сообщает об обновлениях.
Новые релизы собираются автоматически через GitHub Actions (`release.yml`) при каждом коммите
`feat:` или `fix:` в ветку `main`.

### 🔏 Подпись релизов

Каждый релиз `patches-*.mpp` подписан ключом Ed25519. Публичный ключ — [`morphe-signing.pub`](morphe-signing.pub):
`EeRy3tCmVvdonSS3DHyNDkPV4lTJpCkCbk4AZdfGKSVj0=`. Morphe Manager откажется устанавливать подменённый или изменённый файл.

## 🩹 Patches list

> [v2.4.0](https://github.com/gomelbelarus/plusmessenger-morphe-patches/releases/tag/v2.4.0) · `main` · **15 patches**

<details>
<summary><strong>Plus Messenger</strong> · 15 patches</summary>

🎯 **Supported versions:**

`13.4.3.0`

---

| 💊 Patch | 📜 Description |
| --- | --- |
| **01 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer, как в MT Manager): хэш подписи всегда сравнивается с пустой строкой, «IsClone: True» никогда не появляется. Выполняется самым первым. |
| **02 Anti-delete** | Вечное анти-удаление: удалённые собеседником сообщения остаются в чате с пометкой «удалено · ». Пометка имеет **серый фон** (`BackgroundColorSpan 0xFFCCCCCC`), поэтому видна на красных темах. Лимит 3000 ID. Автор smali-патча: **EgorKon, 4PDA**. |
| **03 Anti-disappearing media** | Сохраняет секретные медиа (фото/видео с таймером) в устройстве после просмотра: callback уничтожения при закрытии проигрывателя пропускается для секретных сообщений. |
| **04 Anti-screenshot** | Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSystemUiVisibility) и прекращает отправку уведомлений об снимке автору сообщения. |
| **05 App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml. |
| **06 Bypass channel restrictions** | Отключает ограничения каналов и чатов: restriction_reason пусто, sensitive-поля всегда доступны, окно запрета открытия чата не показывается, проверка открытия всегда успешна. |
| **07 Bypass content restrictions** | Убирает ограничения запрета пересылки (no-forwards): предикаты isChatNoForwards, isUserNoForwards и чтения Message.noforwards фиксируются в false. |
| **08 Clean AndroidManifest** | Убирает рекламные разрешения (`AD_ID`, `ACCESS_ADSERVICES_*`), библиотеку `android.ext.adservices` и меняет API-ключ Google в манифесте. |
| **09 Clean resources** | Удаляет из APK папки `kotlin/`, `com/`, `fabric/`, `META-INF/`, `okhttp3/`, `org/`, `assets/dexopt/` и служебные файлы. Удаляет конфигурацию рекламных сервисов `gma_ad_services_config`. **Объединён с брендингом:** ссылка поддержки → `t.me/DroidModded`, подсказка цвета в редакторе темы → синий `FF2196F3`, домашняя реклама тем отключена. |
| **10 Compress graphics** | Сжимает APK: удаляет дубликаты drawable/mipmap других плотностей, оставляет только `xxhdpi` (если `xxhdpi` нет — один ближайший вариант). |
| **11 Remove VideoAds** | Комментирует вызовы VideoAds.load() и VideoAds.show() — видео-реклама не загружается и не показывается. |
| **12 Remove ads** | Отключает все источники рекламы: sponsored-сообщения, промо-загрузку, рекламу в ленте/поиске и видео-рекламу. |
| **13 Replace resources** | Заменяет ресурсы файлами из `Resources.zip`: иконки (`mipmap-*`), drawable, `colors.xml`, `assets/localization_ru.bin` и `assets/audience_network.dex`. Лишние варианты тех же ресурсов удаляются. |
| **14 Ukrainian to Russian language** | При выбранном украинском языке загружает русский словарь: localization_uk.bin заменяется на localization_ru.bin в mgk.a(Locale). |
| **15 Premium (local)** | Локальный премиум: поле TLRPC$User.premium фиксируется в true, локальный флаг блокировки премиум (premiumLocked) никогда не записывается — аккаунт считается премиумом без подключения к реальным премиум-сервисам. |

</details>

> Брендинг-патчи **Support link → DroidModded**, **Theme editor blue color** и **Remove themes house ad**
> применяются, но объединены в **«Clean resources»** — отдельных патчей и категорий за ними нет.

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

* **Morphe Manager:** «Источники патчей» → добавить локальный файл `.mpp` → выбрать APK
  Plus Messenger → включить нужные патчи → Patch.
* **Morphe CLI:**
  ```bash
  java -jar morphe-desktop-all.jar patch -p patches-*.mpp plus-messenger.apk
  ```

Все патчи включены по умолчанию, и любой можно выключить отдельно.

## 🧩 Helper dex

`patches/src/main/resources/extensions/plus-helpers.dex` собран из
`patches/src/main/smali/AntiDeleteHelper.smali` (дословно из txt EgorKon, с серым фоном в
`colorDeleted`) и `SecureHelper.smali`. Чтобы пересобрать его после правок:
```bash
java -cp morphe-desktop-all.jar com.android.tools.smali.smali.Main assemble \
  -o plus-helpers.dex AntiDeleteHelper.smali SecureHelper.smali
```

## ⚠️ Known issues

* Если после обновления Plus Messenger патч падает с `PatchException` или с ошибкой фингерпринта,
  значит, код в этом месте изменился. Пришлите новый smali — поправлю.
* Проверено: Plus Messenger **13.4.3.0 (22791)**, пакет `org.telegram.plus`.
  Применились все **14 патчей**, а изменения в dex, манифесте и ресурсах сверены вручную.
* Патчи **Clean AndroidManifest**, **Replace resources**, **Compress graphics** и
  **Clean resources** — очистные и идут в конце списка.
* «Clean resources»: без `okhttp3/publicsuffixes.gz` не работает разбор cookie в okhttp
  (приложение cookie не использует), а без `car-app-api.level` может не работать Android Auto.
  `assets/dexopt/` (baseline-профиль) новые версии патчера Morphe создают заново для пропатченных
  dex уже после всех патчей, поэтому в таких сборках он может остаться. Это ускоряет первый
  запуск и не мешает работе.
* Пропатченный APK подписывается ключом `plus-signing.keystore`. Для обновлений подписывайте
  тем же ключом, иначе придётся снова удалять приложение.
