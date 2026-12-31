# Nuril Patches

[![Release](https://img.shields.io/github/v/release/l-Nuril-l/morphe-patches?label=release)](https://github.com/l-Nuril-l/morphe-patches/releases)
[![License](https://img.shields.io/github/license/l-Nuril-l/morphe-patches)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)](#)

Набор патчей для [Morphe](https://github.com/MorpheApp) от Nuril. Поддерживаются **PC Remote** (`com.monect.portable`, Monect) и **ReWord** (`ru.poas.englishwords`, POAS Apps).

## Патчи

| Патч | Приложение | Версии | Что делает |
|---|---|---|---|
| **Fix Remote Desktop codec crash** | PC Remote | 9.1.4, 9.1.5 | Снижает жёстко заданный `operating-rate` с 1000 до 360, чтобы Remote Desktop не закрывался на устройствах, где кодек не принимает 1000. |
| **Fix Remote Desktop network stalls** | PC Remote | 9.1.5 | Отключает периодический опрос сетевых интерфейсов WebRTC, из-за которого видео замирает на 1–2 секунды. |
| **Unlock Premium** | PC Remote | 9.1.5 | Открывает премиум-функции и убирает рекламу. |
| **Unlock Full Version** | ReWord | 4.5.0 | Открывает полную версию: премиум-функции, снятие лимитов и отключение рекламы. |

## Fix Remote Desktop codec crash

В приложении жёстко задано `MediaFormat.setInteger("operating-rate", 1000)`. На части устройств (например, Qualcomm `msm_vidc` на Android 15 с Xiaomi 12T Pro) кодек отвечает `unsupported OPERATING_RATE 1000, max 960`, из-за чего `MediaCodec` падает с `codec failed to configure: err -12` и Remote Desktop сразу закрывается.

Патч находит все места в `MediaFormat`, где рядом со строкой `"operating-rate"` стоит литерал `1000`, и заменяет его на `360` (запас ниже лимита драйвера 960 для 720p). В 9.1.5 такие места всё ещё есть.

## Fix Remote Desktop network stalls

На некоторых устройствах Qualcomm (Xiaomi 12T Pro, HyperOS, Android 15) процесс `cnd` (Qualcomm CNE) примерно каждые 3,5 секунды удерживает ядровый `rtnl_mutex` до 1,5 секунды, ожидая ответа прошивки (`qdf_wait_single_event`). В это время WebRTC в `network_thread` раз в 2 секунды вызывает `getifaddrs` (`BasicNetworkManager::UpdateNetworksContinually` → `UpdateNetworksOnce`), застревает на `rtnl_mutex` и перестаёт принимать видео по UDP — Remote Desktop замирает на 0,4–1,5 секунды.

Патч заменяет вызов `UpdateNetworksOnce` внутри `UpdateNetworksContinually` на `NOP` в `libjingle_peerconnection_so.so` для `arm64-v8a` и `armeabi-v7a`. Реакция на реальные изменения сети (`OnNetworksChanged`) не затрагивается.

> **Важно:** патч работает с `.so` внутри APK, поэтому применять его нужно к APK с нативными библиотеками (merged APK, собранный из split-APK / APKM). На `base.apk` без библиотек патч завершится понятной ошибкой. Перед заменой проверяются ожидаемые байты для 9.1.5, так что при обновлении приложения патч не испортит библиотеку молча.

## Unlock Premium

В 9.1.5 премиум проверяется методом, который сравнивает `premium_expiration_date` и `reward_premium_expiration` с текущим временем. Патч находит класс по этим строковым ключам и заменяет проверку на `return true`. Результат: `AccountUiState.isPremium` и все премиум-гейты (реклама, лимиты хостов и т.д.) считают премиум активным.

## Unlock Full Version (ReWord)

В ReWord 4.5.0 состояние премиума хранится в `SharedPreferences` (`server_premium_plan` и `bought_product_id`). Патч находит класс премиум-состояния по строке `server_premium_plan` и меняет три места:

- проверка «полная версия активна» (`boolean`) всегда возвращает `true` — снимаются лимиты на слова и картинки, отключается реклама;
- метод текущего тарифа всегда возвращает `FOREVER` — интерфейс и провайдер `premium_status` видят пожизненный премиум;
- маппер фонового обновления статуса всегда отдаёт `(FOREVER, SERVER)`, чтобы после синхронизации интерфейс не возвращался к экрану покупки.

Патч не зависит от имён обфусцированных классов и применяется к базовому APK `ru.poas.englishwords.apk` из XAPK (нативные библиотеки не затрагиваются).

## Совместимость

| Приложение | Пакет | Версия | Патчи |
|---|---|---|---|
| PC Remote (Monect) | `com.monect.portable` | 9.1.4 (154) | Fix Remote Desktop codec crash |
| PC Remote (Monect) | `com.monect.portable` | 9.1.5 (155) | Fix Remote Desktop codec crash, Fix Remote Desktop network stalls, Unlock Premium |
| ReWord (POAS Apps) | `ru.poas.englishwords` | 4.5.0 (480) | Unlock Full Version |

- **Fix Remote Desktop network stalls** проверен на Xiaomi 12T Pro (HyperOS, Android 15) для `arm64-v8a` и `armeabi-v7a`.
- **Unlock Full Version** проверен на Xiaomi 12T Pro (Android 15): `premium_status=forever`, в меню — «Full version is active», рекламный баннер скрыт.
- Поиск в патчах идёт по строкам и инструкциям, а не по именам классов, поэтому патчи не зависят от обфускации и рассчитаны на будущие версии. В Morphe они помечены как экспериментальные — проверяйте после обновления приложения.

## Использование

### Готовый `.mpp`

1. Скачайте `patches-*.mpp` из раздела [**Releases**](https://github.com/l-Nuril-l/morphe-patches/releases).
2. В Morphe Manager откройте **Sources → Add source → выбрать файл** и импортируйте `.mpp`.
3. Выберите **PC Remote** или **ReWord** → нужные патчи → **Patch**.

Для **Fix Remote Desktop network stalls** нужен APK с нативными библиотеками (merged APK из split-APK / APKM): в `base.apk` из раздельной установки `.so` нет.

### Репозиторий как источник

Добавьте в Morphe Manager URL:

```text
https://github.com/l-Nuril-l/morphe-patches
```

## Установка и данные

- **С root (рекомендуется):** Morphe Manager устанавливает пропатченный APK поверх оригинала, данные приложения сохраняются.
- **Без root:** подпись APK меняется, поэтому оригинал придётся удалить. Данные приложения при удалении потеряются — сделайте резервную копию, если она нужна.
- Обновление из Play Store заменит пропатченный APK и сбросит патч — после каждого обновления приложения патч нужно применять заново.

## Сборка

```bash
./gradlew buildAndroid
```

Готовый файл: `patches/build/libs/patches-*.mpp`.

## Примечание по 9.1.5

В официальной 9.1.5 в Remote Desktop появились выбор FPS, кодека (H.264 / AV1) и лимит битрейта. Патч RPD всё ещё меняет жёстко заданный `operating-rate=1000` на `360` и может пригодиться для старых версий и устройств, где кодек не принимает 1000.

## Лицензия

[GPLv3](LICENSE)
