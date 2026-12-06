<div align="center">

# SoundCloud Russian

Патчи для SoundCloud (`com.soundcloud.android`): русский язык, главная в Android Auto, удаление рекламы и трекинга, AMOLED-тема, панель Liquid Glass, таймер сна и клиентское кеширование Go.

Сделано для [Morphe](https://morphe.software) (Morphe Manager и Morphe CLI), подписано криптографически с помощью MorpheSig1 (Ed25519).

[![Добавить в Morphe](https://img.shields.io/badge/Добавить%20в%20Morphe-источник-FF5500?style=for-the-badge)](https://morphe.software/add-source?github=2kshoka/morphe-patches)

[![Релиз](https://img.shields.io/github/v/release/2kshoka/morphe-patches?include_prereleases&style=for-the-badge&color=FF5500)](https://github.com/2kshoka/morphe-patches/releases)
[![Скачиваний](https://img.shields.io/github/downloads/2kshoka/morphe-patches/total?style=for-the-badge&color=FF5500)](https://github.com/2kshoka/morphe-patches/releases)
[![Сборка](https://img.shields.io/github/actions/workflow/status/2kshoka/morphe-patches/release.yml?style=for-the-badge&label=сборка)](https://github.com/2kshoka/morphe-patches/actions/workflows/release.yml)
[![Звёзды](https://img.shields.io/github/stars/2kshoka/morphe-patches?style=for-the-badge&color=FF5500)](https://github.com/2kshoka/morphe-patches/stargazers)

[![SoundCloud](https://img.shields.io/badge/SoundCloud-2026.12.03-FF5500?style=for-the-badge&logo=soundcloud&logoColor=white)](#целевое-приложение)
[![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#целевое-приложение)
[![Лицензия](https://img.shields.io/github/license/2kshoka/morphe-patches?style=for-the-badge&label=лицензия)](LICENSE)
[![Подпись](https://img.shields.io/badge/релизы-подписаны%20Ed25519-2EA44F?style=for-the-badge)](morphe-signing.pub)
[![Issues](https://img.shields.io/github/issues/2kshoka/morphe-patches?style=for-the-badge)](https://github.com/2kshoka/morphe-patches/issues)

[Установка](#установка) · [Целевое приложение](#целевое-приложение) · [Патчи](#патчи) · [Описание](#описание-патчей) · [Сборка](#сборка-из-исходников) · [Благодарности](#благодарности) · [English](README.md)

</div>

---

## Установка

1. Установи [Morphe Manager](https://morphe.software).
2. Добавь этот репозиторий как источник. Нажми кнопку **Добавить в Morphe** выше или открой в Morphe Manager **Settings → Sources** и добавь `https://github.com/2kshoka/morphe-patches`.
3. Скачай подходящий APKM SoundCloud (см. [Целевое приложение](#целевое-приложение)).
4. Выбери SoundCloud в Morphe Manager, отметь нужные патчи и запусти патчинг.

## Целевое приложение

| Приложение | Пакет | Формат | Версия | Код версии | Min SDK |
|---|---|---|---|---|---|
| SoundCloud | `com.soundcloud.android` | `APKM` | `2026.12.03-release` | `384050` | `29` (Android 10+) |

Подходят официальные сборки SoundCloud APKM с той же версией и номером сборки, подписанные сертификатом `aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2`.

## Патчи

Всего 11 патчей: 9 включены по умолчанию, 2 (Hide Cast icon и Hide Message icon) включаются вручную. В Morphe Manager названия патчей показываются на английском, здесь они тоже оставлены как есть.

Эта таблица обновляется вручную. Актуальный автоматически собираемый список находится в [английском README](README.md#patches).

| Патч | Что делает | По умолчанию |
|---|---|:---:|
| [AMOLED dark theme](#amoled-dark-theme) | Делает тёмные поверхности, нижнюю панель и подвал мини-плеера чисто чёрными (#000000) для AMOLED-экранов, оранжевые акценты SoundCloud остаются. | да |
| [Disable analytics](#disable-analytics) | Не даёт `TrackingHandler` SoundCloud сохранять и отправлять события аналитики. Остальные SDK трекинга и онлайн-сервисы продолжают работать. | да |
| [Disable consent popup](#disable-consent-popup) | Использует встроенный в SoundCloud пустой контроллер согласия и пропускает окно OneTrust. Согласие не даёт и трекинг не отключает, для этого есть Disable analytics. | да |
| [Enable SoundCloud Go](#enable-soundcloud-go) | Включает клиентские флаги Go+ и офлайн-кеширование треков и плейлистов в стандартном качестве (SQ). Стриминг и загрузки в высоком качестве (HQ / 256 kbps AAC) не работают, потому что права на качество проверяются на сервере. | да |
| [Hide Cast icon](#hide-cast-icon) | Прячет кнопку Cast в меню тулбара и в отдельных media route view. | нет |
| [Hide Message icon](#hide-message-icon) | Прячет иконку личных сообщений в заголовках профилей и в верхней панели. | нет |
| [Home in Android Auto](#home-in-android-auto) | Заполняет вкладку Home в машине обложками с главной телефона через уже вошедший в приложении аккаунт. Треки, миксы и артисты играют, плейлисты и альбомы открываются. Публикует реальную очередь воспроизведения для Up next с выбором элемента. Если главная телефона не загрузилась, возвращается оригинальная автомобильная Home. | да |
| [Liquid glass tab bar](#liquid-glass-tab-bar) | Заменяет нижнюю навигацию и мини-плеер SoundCloud одной панелью Liquid Glass на всю ширину: размытие фона в реальном времени, преломление и RGB-дисперсия. | да |
| [Remove ads and upsells](#remove-ads-and-upsells) | Не даёт SoundCloud запрашивать аудио- и баннерную рекламу и скрывает предложения Go. Тариф, функции и права аккаунта не меняются. | да |
| [Russian language](#russian-language) | Добавляет русские ресурсы интерфейса и известные подписи, приходящие с сервера, не трогает названия контента и включает русский в выборе языка приложения. | да |
| [Sleep timer in track menu](#sleep-timer-in-track-menu) | Добавляет в меню трека настраиваемый таймер сна с круговым выбором времени, сохранёнными пресетами и кнопками запуска, остановки и продления. | да |

## Описание патчей

### Russian language

- Добавляет больше 2 783 переведённых строк и 64 правила множественного числа (`res/values-ru/`).
- Добавляет **Русский язык** в **Basic settings → Language** SoundCloud через язык приложения Android 13+ (`res/xml/locales_config.xml`), а при русском системном языке переключается сам.
- Переводит распознанные подписи Discover и Search, заголовки, баннеры, фильтры, вкладки и системные префиксы плейлистов (`Liked By`), которые приходят с сервера. Названия треков, пользовательских плейлистов, имена артистов, жанры и поисковые запросы остаются как есть.

### Home in Android Auto

- Заполняет вкладку **Home** в Android Auto обложками с главной телефона через твой аккаунт. Треки, миксы и артисты играют, плейлисты и альбомы открываются.
- Передаёт текущую очередь (Up next) в MediaSession с выбором элемента.
- Если фид не загрузился, показывается оригинальная автомобильная Home.

### Liquid glass tab bar

- Заменяет нижнюю навигацию и мини-плеер одной панелью Liquid Glass на всю ширину.
- Размытие фона в реальном времени, преломление и RGB-дисперсия.

### Sleep timer in track menu

- Добавляет в меню трека таймер сна с круговым выбором времени и сохранёнными пресетами.
- Запуск, остановка и продление одним нажатием.

### AMOLED dark theme

- Делает чисто чёрными (`#000000`) фоны тёмной темы, `BottomTabBarRestyle`, диалоги и подвал мини-плеера (`bth_footer_shape`).
- Оранжевые акценты SoundCloud остаются.

### Remove ads and upsells

- Отключает клиентские переключатели запроса аудио- и баннерной рекламы (`getShouldRequestAds`, `isMonetizableAdGeo`, `AdPlacementConfiguration`) и скрывает предложения Go и Go+.
- Тариф и права аккаунта не меняются.

### Disable analytics

- Не даёт `TrackingHandler` сохранять и отправлять события трекинга. Сообщения остановки воркера сохранены, чтобы не было утечек `Looper`.
- Другие SDK трекинга и онлайн-сервисы продолжают работать.

### Disable consent popup

- Направляет запрос согласия OneTrust во встроенный пустой контроллер SoundCloud.
- Согласие не даёт и трекинг не отключает. Для этого используй Disable analytics.

### Enable SoundCloud Go

- Принудительно включает клиентские флаги `offline_sync`, `no_audio_ads` и `hq_audio` (`GoFeatures`) и показывает статус Go+ (`UserConsumerPlan`, `Tier.HIGH`), за счёт чего открывается встроенный интерфейс офлайн-кеширования треков и плейлистов.

> [!WARNING]
> Стриминг и загрузки в высоком качестве с этим патчем не работают.
>
> Патч меняет только клиентские флаги. Работает: значок Go+, обход экрана с предложением подписки и офлайн-кеширование в стандартном качестве (`sq`) через встроенное хранилище SoundCloud. Уровни качества потока и ссылки на HQ-аудио проверяются на сервере, поэтому выбор "High" в настройках стриминга или загрузки на бесплатном аккаунте всё равно даёт потоки стандартного качества (`sq`).

### Hide Cast icon

Включается вручную. Прячет кнопку Google Cast в меню тулбара и в `ThemeableMediaRouteButton`.

### Hide Message icon

Включается вручную. Прячет иконку личных сообщений в заголовках профилей пользователей и артистов (`ProfileHeaderKt`, `HeaderWidgetKt`) и в верхней панели (`TitleBarInboxController`, `TitleBarInboxView`).

---

## Сборка из исходников

Нужны JDK 21 и Android SDK (через `ANDROID_HOME` или `local.properties`).

```bash
./gradlew :extensions:soundcloud:testDebugUnitTest :patches:generatePatchesList
```

Готовый `.mpp` окажется в `patches/build/libs/patches-<version>.mpp`.

Релизы, теги Git, `patches-bundle.json`, `patches-list.json` и `CHANGELOG.md` создаёт GitHub Actions (`.github/workflows/release.yml`). Пуш в `main` даёт стабильный релиз, пуш в `Experimental` даёт пререлиз.

## Отказ от ответственности

Проект сделан в образовательных целях и для личной совместимости.

- Не связан с SoundCloud и проектом Morphe и не одобрен ими.
- Предоставляется как есть, без каких-либо гарантий. Используй на свой риск.
- Готовые пропатченные APK здесь не распространяются. Применяй `.mpp` к своему легально полученному APKM через Morphe.

## Благодарности

Бандл объединяет и развивает открытый код из этих проектов:

| Проект | Что взято |
|---|---|
| [JohninNL/nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches) | Home in Android Auto, Disable analytics, Disable consent popup, Remove ads and upsells, архитектура extension bridge |
| [qwocdat/soundcloud](https://github.com/qwocdat/soundcloud) | Физика Liquid Glass |
| [lootdev78/psylos-morphe-patches](https://github.com/lootdev78/psylos-morphe-patches) | Hide Cast icon |
| [V4n1X/morphe-patches](https://github.com/V4n1X/morphe-patches) | AMOLED dark theme, базовые переопределения Enable SoundCloud Go+ |
| Hoo-dles, kondratjev | Исходная логика патчей SoundCloud, унаследованная через апстрим-репозитории |
| [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) | API патчера и инструменты релизов Morphe |

## Лицензия

GNU General Public License v3.0 (GPLv3). См. [`LICENSE`](LICENSE) и [`NOTICE`](NOTICE), где есть ограничения на использование названия Morphe по разделу 7c GPLv3 и уведомления апстрима.
