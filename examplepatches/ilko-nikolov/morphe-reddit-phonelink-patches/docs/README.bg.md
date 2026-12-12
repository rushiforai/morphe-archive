# Morphe Reddit Phone Link Patches (Български)

[![Target App](https://img.shields.io/badge/Reddit-com.reddit.frontpage-FF4500?style=flat-square)](https://github.com/ilko-nikolov/morphe-reddit-phonelink-patches)
[![Morphe](https://img.shields.io/badge/Morphe-Patcher%202.8.2+-0078D4?style=flat-square)](https://morphe.software)
[![Reddit versions](https://img.shields.io/badge/Reddit%20versions-any-2EA043?style=flat-square)](#включени-пачове-и-съвместимост-с-версиите)
[![License: GPLv3](https://img.shields.io/badge/license-GPLv3-blue?style=flat-square)](../LICENSE)

[English README](../README.md) | [Техническа документация (AGENTS.md)](../AGENTS.md)

Оправя Android нотификациите на Reddit, които Microsoft Link to Windows тихо изпуска, така че да пристигат в Windows 11 Phone Link като реални Windows банери.

Този лек [Morphe](https://morphe.software) пакет (`.mpp`) променя само счупените флагове на нотификациите в Reddit и се комбинира чисто с официалните Morphe Patches (`2.5.0+`) през Expert Mode в Morphe Manager. В комбинация с [win11-phonelink-open-in-browser](https://github.com/ilko-nikolov/win11-phonelink-open-in-browser) кликът върху банера отваря Reddit директно в браузъра по подразбиране на Windows.

> [!NOTE]
> Код, написан от ИИ: този проект (reverse engineering, Kotlin пачовете, GitHub Actions автоматизациите и документацията) е написан от изкуствен интелект, разработен и доработен с Gemini 4 Neon (Extra High), под човешко насочване и проверен на реален Android телефон и Windows 11 компютър.

## Какъв проблем решава

Дори когато Reddit е настроен на "Feeds + banners" в Microsoft Phone Link, единичните Reddit нотификации изобщо не стигат до Windows, а групираните често не показват Windows банер. Причините са две:

1. Безусловен `FLAG_GROUP_SUMMARY`: push composer-ът на Reddit за Android вика `setGroup(commentId)` и винаги слага `setGroupSummary(true)` дори при една-единствена нотификация без child записи (`originalFlags=AUTO_CANCEL|GROUP_SUMMARY`). Link to Windows на телефона филтрира `GROUP_SUMMARY` контейнерите, за да не дублира групирани известия, и така спира единичните Reddit известия още на телефона.
2. Приоритет на канала под прага на Windows: Reddit създава основния си канал `notifications` с `IMPORTANCE_DEFAULT` (`3`). Windows Phone Link (`PhoneExperienceHost.dll`) изисква `importance >= 4` (`IMPORTANCE_HIGH`), за да покаже Windows банер; всичко с `importance <= 3` остава само във feed-а на Phone Link без банер (`reason: "NotImportant"`).

| Поведение | Стандартен Reddit за Android | С Morphe Reddit Phone Link Patches |
| :--- | :--- | :--- |
| Флагове на единична Reddit нотификация | `AUTO_CANCEL\|GROUP_SUMMARY` (спира се от Link to Windows) | `AUTO_CANCEL` (изпраща се веднага към Windows) |
| Канал `notifications` (при чиста инсталация) | `IMPORTANCE_DEFAULT` (`3`, без Windows банер) | `IMPORTANCE_HIGH` (`4`, Windows банерите работят) |
| Комбиниране с официални Morphe Patches (`2.5.0+`) | Неприложимо | Да, през Expert Mode в Morphe Manager |
| Бъдещи версии на Reddit | Неприложимо | Поддържат се автоматично (`AppTarget(version = null)`) |

## Бърз старт

### Вариант 1: Директно като GitHub източник в Morphe Manager (препоръчително)

1. Отвори Morphe Manager на телефона и включи Expert Mode в настройките (нужен е за комбиниране на повече от един patch източник).
2. Добави това хранилище като източник:
   - Отвори директния линк от телефона: https://morphe.software/add-source?github=ilko-nikolov/morphe-reddit-phonelink-patches
   - Или добави ръчно `https://github.com/ilko-nikolov/morphe-reddit-phonelink-patches` в Morphe Manager -> Patch sources.
3. Пачни `com.reddit.frontpage` със стоковия Reddit APK/APKM: остави си обичайните пачове от официалния Morphe Patches и провери да са включени `Fix Phone Link notifications` (и `High-importance notifications channel`) от този източник.
4. Инсталирай/обнови приложението. Morphe Manager го подписва със съществуващия ти ключ, затова логинът ти в Reddit се запазва.

### Вариант 2: Локален `.mpp` файл

1. Изтегли `patches-1.0.0.mpp` от [GitHub Releases](https://github.com/ilko-nikolov/morphe-reddit-phonelink-patches/releases).
2. В Morphe Manager (Expert Mode) -> Patch sources -> Add local file -> избери `.mpp` файла.
3. Избери пачовете му заедно с официалните Morphe Patches при пачване на Reddit.

> [!IMPORTANT]
> Бележка за вече инсталиран Reddit: Android заключва приоритета на канала при първото му създаване. Ако Reddit вече е бил инсталиран преди пача, отвори Android Settings -> Apps -> Reddit -> Notifications -> `Notifications` и включи "Banner" (Банер / плаващи известия), за да вдигне Android `mImportance` на `4`.

---

## Включени пачове и съвместимост с версиите

<details>
<summary>Списък на пачовете и защо работят при нови версии</summary>

| Име на пача | По подразбиране | Какво променя |
| :--- | :--- | :--- |
| `Fix Phone Link notifications` | Включен | Подава твърдо `false` (`0`) на `android.app.Notification$Builder.setGroupSummary(boolean)` вътре в `NotificationCompatBuilder.build()`. |
| `High-importance notifications channel` | Включен | Сменя приоритета при създаване на канала `"notifications"` в `android.app.NotificationChannel.<init>` от `3` на `4` (`IMPORTANCE_HIGH`). |

Защо пакетът издържа на ъпдейти на Reddit:

- `Constants.kt` декларира `AppTarget(version = null)` без заключване по подпис, така че Morphe Manager приема всяка версия на `com.reddit.frontpage` без предупреждения.
- И двата fingerprint-а не зависят от обфускирани от R8 имена на класове, методи или полета. Търсят само стабилни системни Android API сигнатури (`Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;` и `"notifications"` + `Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V`).
- Докато Reddit изгражда нотификациите през `NotificationCompat.Builder` и пази името на канала `"notifications"`, новите версии на приложението продължават да се пачват без нужда от обновяване на пакета.

</details>

<details>
<summary>Локално компилиране и проверка</summary>

Изисквания: JDK 17 или JDK 21 (не е нужен Android SDK, тъй като няма Android extension модул).

```powershell
# Windows
.\gradlew.bat :patches:buildAndroid --no-daemon
```

```bash
# Linux / macOS
./gradlew :patches:buildAndroid --no-daemon
```

Готовият пакет се записва в `patches/build/libs/patches-1.0.0.mpp` (`Patcher-Version: 2.8.2`, съвместим с Morphe Manager `2.10.2+` и `morphe-desktop`).

По желание можеш да провериш пача на сухо върху Reddit APK с `morphe-desktop`:

```powershell
java -jar morphe-desktop-all.jar list-patches --patches patches\build\libs\patches-1.0.0.mpp -p -v -x
java -jar morphe-desktop-all.jar patch --patches patches\build\libs\patches-1.0.0.mpp --out test-patched.apk reddit-base.apk
```

</details>

## Как работи под капака

<details>
<summary>Схема на потока и проверените промени в Dalvik bytecode</summary>

```mermaid
flowchart LR
    Composer["Reddit Push Composer (слага setGroupSummary(true))"] --> Builder["NotificationCompatBuilder.build()"]
    Builder -->|"Пачнато: const/4 vX, 0x0"| API["Notification.Builder.setGroupSummary(false)"]
    API -->|"flags=AUTO_CANCEL, importance=4"| LTW["Link to Windows (Android)"]
    LTW -->|"Изпраща към компютъра"| PL["Windows 11 Phone Link банер"]
    PL -->|"С допълнителния C плъгин"| Browser["Браузър по подразбиране на Windows"]
```

Проверено върху `com.reddit.frontpage` `2026.40.0`:

1. `Fix Phone Link notifications` пачва единственото извикване на `Notification$Builder.setGroupSummary(Z)` в `NotificationCompatBuilder.build()`:
   ```smali
   # Преди:
   iget-boolean v4, p0, L...;->mGroupSummary:Z
   invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;

   # След:
   const/4 v4, 0x0
   invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;
   ```
2. `High-importance notifications channel` пачва `RedditNotificationManagerFacade$createNotificationChannels$1`:
   ```smali
   # Преди:
   const/4 v4, 0x3
   const-string v5, "notifications"
   invoke-direct {v2, v5, v3, v4}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

   # След:
   const/4 v4, 0x3
   const-string v5, "notifications"
   const/4 v4, 0x4
   invoke-direct {v2, v5, v3, v4}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V
   ```

Виж [AGENTS.md](../AGENTS.md) за правилата при регистрите, диагностиката през ADB/ETW и стъпките при нов release.

</details>

## Лиценз

Лицензирано под [GNU General Public License v3.0](../LICENSE).
