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
  <img src="https://img.shields.io/badge/PATCHES-12-D05A9B?style=flat-square" alt="Patches">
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
(morphe-patcher 2.8.2, gradle-плагин `app.morphe.patches` 2.1.2). База — **Plus Messenger 13.4.4.0**.

Состоит из **12 патчей**: 6 переориентировано на якоря сборки 13.4.4.0,
ещё 4 — очистные, созданные с нуля, и 2 новых — имя приложения и язык.
Все места в коде находятся
**фингерпринтами** (по TL-классам, строкам и сигнатурам), а не по обфусцированным именам
вроде `co8`/`qq8`, поэтому патчи переживут обновления при небольших изменениях кода.

**Автор:** Айфона нет · [профиль на 4PDA](https://4pda.to/forum/index.php?showuser=1696789) · Telegram: [@DroidModded](https://t.me/DroidModded)

## 🚀 How to use

Сначала **скачайте и установите Morphe Manager** — это приложение, в котором будут
применяться патчи:

- Скачайте Morphe Manager с [morphe.software](https://morphe.software) (или из
  [Google Play](https://play.google.com/store/apps/details?id=app.morphe.patcher)
  / F-Droid) и установите на устройство.
- Запустите Morphe Manager и разрешите ему доступ к хранилищу патчей.

После этого добавьте этот репозиторий как источник патчей. Нажмите кнопку
**ADD THIS SOURCE** выше, чтобы добавить эти патчи в Morphe.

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

<!-- PATCHES_START -->
> **[v2.7.0](https://github.com/gomelbelarus/plusmessenger-morphe-patches/releases/tag/v2.7.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**12 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Plus Messenger**](PATCHES.md#plus-messenger-orgtelegramplus) | 12 | `13.4.6.0` | [`org.telegram.plus`](https://play.google.com/store/apps/details?id=org.telegram.plus) |
<!-- PATCHES_END -->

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
* Проверено: Plus Messenger **13.4.4.0**, пакет `org.telegram.plus`.
  Применились все **12 патчей**, а изменения в dex, манифесте и ресурсах сверены вручную.
* Патчи **Clean AndroidManifest**, **Replace resources**, **Compress graphics** и
  **Clean resources** — очистные и идут в конце списка.
* «Clean resources»: без `okhttp3/publicsuffixes.gz` не работает разбор cookie в okhttp
  (приложение cookie не использует), а без `car-app-api.level` может не работать Android Auto.
  `assets/dexopt/` (baseline-профиль) новые версии патчера Morphe создают заново для пропатченных
  dex уже после всех патчей, поэтому в таких сборках он может остаться. Это ускоряет первый
  запуск и не мешает работе.
* Пропатченный APK подписывается ключом `plus-signing.keystore`. Для обновлений подписывайте
  тем же ключом, иначе придётся снова удалять приложение.
