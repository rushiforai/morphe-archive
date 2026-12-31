# STATUS — graff-patches (памятка для агентов и разработчиков)

_Обновлено: 2026-12-30. Проверено по ветке `main` (последний коммит `3e159dd`, релиз `v1.0.0` от 2026-11-17)._

## Назначение
Набор патчей для **Morphe** (патчер APK, аналог ReVanced), превращающий **Telegraph Plus by p2021**
(`ir.p2021.telegraph`, форк Telegram на базе Graph Messenger) в **Graff**: без запуска рекламных SDK,
без аналитики, без серверов Graph, без принудительного обновления и диалогов «JOIN US»,
с брендингом Graff (имя, иконка, интро с енотом «by Nott») и отдельным пакетом `ir.finni.graff`.
Пользователь добавляет репозиторий как источник патчей в Morphe Manager и патчит оригинальный APK.

## Стек
- Kotlin, Gradle (Kotlin DSL), плагин `app.morphe.patches` 2.1.1, `morphe-patcher` 2.4.0, smali, gson (только для генератора списка).
- Java 21 и Node LTS в CI; релизы — semantic-release (`.releaserc`, `package.json`).
- Лицензия GPLv3 + `NOTICE` Morphe (нельзя использовать имя «Morphe» как название производной работы).

## Карта файлов
`patches/src/main/kotlin/app/finni/patches/telegraph/`:
- `shared/Constants.kt` — пакеты (`ir.p2021.telegraph` → `ir.finni.graff`), совместимость: 13.0.2.0 (проверено) + любая версия как experimental.
- `shared/ManifestUtils.kt` — помощники для правки манифеста.
- `signature/DisableSignatureCheckPatch.kt` + `Fingerprints.kt` — **обязательный**: отключает самопроверку подписи и скрытую проверку пакета; чинит «MT-decoy» в манифесте (дублирующийся `android:name` у активити, стр. 43–47).
- `analytics/DisableAnalyticsPatch.kt` — AppMetrica/Firebase Analytics.
- `ads/RemoveAdsPatch.kt` — AppLovin MAX / InMobi / AdMob: пропуск init, удаление провайдеров и разрешений AD_ID.
- `network/BlockGraphServersPatch.kt` — URL `*.graphmessenger.com` → `https://127.0.0.1/`.
- `update/RemoveForcedUpdatePatch.kt`, `dialogs/RemoveP2021DialogsPatch.kt`.
- `branding/GraffBrandingPatch.kt` (опции: имя, иконка tailplane/classic/original), `branding/RaccoonIntroPatch.kt`.
- `packagename/ChangePackageNamePatch.kt` — замена пакета в строках кода и манифесте; зависит от патча подписи.
- `patches/src/main/kotlin/util/PatchListGenerator.kt` — генерирует `patches-list.json`.
- Ресурсы: `patches/src/main/resources/graff/icon/{tailplane,classic}/mipmap-*`, `graff/intro/drawable-*`.
- Корень: `patches-list.json`, `patches-bundle.json` (генерируются CI — **не править вручную**), `CHANGELOG.md` (генерируется), `README.md` (блок между `PATCHES_START`/`PATCHES_END` генерирует `.github/scripts/generate_patches_readme.py`).

Всего ~790 строк Kotlin, 9 патчей.

## Сборка
- Локально: `./gradlew buildAndroid` → `patches/build/libs/patches-*.mpp`.
  Нужен GitHub-токен с `read:packages` в `gpr.user`/`gpr.key` (или `GITHUB_ACTOR`/`GITHUB_TOKEN`) — плагин тянется из `maven.pkg.github.com/MorpheApp/registry` (`settings.gradle.kts`, стр. 5–12).
- Проверка: `java -jar morphe-desktop-*-all.jar patch -p patches-*.mpp Telegraph.apk`.
- CI: `.github/workflows/release.yml` — запускается на **каждый push** в любую ветку; на `main` (релиз) и `dev` (prerelease) semantic-release выпускает версию по типу коммита; иначе только проверяет компиляцию. Секрет `MORPHE_SIGNING_KEY`. Последний прогон — успешный.

## Что сделано
- v1.0.0: все 9 патчей, проверены на Telegraph Plus **13.0.2.0** (versionCode 71751, arm64-v8a, оригинальный «Stable» APK p2021).
- Автогенерация README/списка патчей, релизы с attestation.

## Незавершённое / известные проблемы
- Другие версии Telegraph Plus не проверены — помечены experimental (`shared/Constants.kt:22-25`). При выходе новой версии p2021 нужно перепроверить fingerprints и добавить `AppTarget` (коммит типа `bump:` → patch-релиз).
- Автотестов нет; проверка только ручная через Morphe Desktop/CLI.
- TODO/FIXME в коде нет.
- Оригинальный APK не лежит на APKMirror — пользователь берёт его сам.

## Связанные репозитории
- Апстрим-шаблон: MorpheApp (шаблон репозитория патчей; плагин и патчер из их registry).
- Брендинг «by Nott» перекликается с линейкой Notte у Finn013 (Calendar Notte и т. п.) — кодовой связи нет.

## Соглашения / подводные камни
- **Conventional commits обязательны**: `feat:` → minor, `fix:`/`perf:`/`bump:` → patch, `docs:`/`chore:` → без релиза (`.releaserc`).
- Не править `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md` и сгенерированный блок README — их перезаписывает CI.
- Fingerprints строить по стабильным признакам (строки, сигнатуры), **не** по обфусцированным именам — иначе патчи ломаются на каждом билде p2021.
- Патч подписи — зависимость остальных; при отключённом «Change package name» Graff конфликтует с установленным оригиналом (нужно удалить оригинал).
- Группа/пакет кода: `app.finni.patches.telegraph.*`.
