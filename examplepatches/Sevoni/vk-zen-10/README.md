# VK 10 Patches — форк VK-Zen

Патчи Morphe для Android-клиента ВКонтакте **10.4** (`com.vkontakte.android`, versionCode 63737).

> **Это форк [VK-Zen](https://github.com/PerfLite/VK-Zen)** — набора патчей Morphe для ВКонтакте от [PerfLite](https://github.com/PerfLite).
> Оригинальные патчи, идеи и значительная часть кода принадлежат автору VK-Zen и участникам проекта.
> Этот репозиторий — неофициальный форк, портированный на VK 10.4; он не связан с PerfLite, VK или командой Morphe.

## Чем этот форк отличается от VK-Zen

Патчи VK-Zen (включая исправления из версии 1.3.0) портированы на обфускацию и API VK 10.4 (fingerprints, сигнатуры и хуки обновлены под `versionCode 63737`), а также:

- **Возвращено имя приложения `VK`** (клон ставится как `com.vkontakte.android.morphe`).
- **Возвращено полное меню «Сервисы»** — показываются все оригинальные сервисы VK, а не урезанный набор.
- **Убраны промо- и инфо-баннеры над списком чатов** (баннеры дней рождения, промо-ссылки и midscreen-баннеры).
- **Добавлен `Hide VK Donut`** из VK-Zen 1.3.0 — скрывает баннеры/карточки VK Donut в профилях и сообществах и убирает вкладки Donut из настроек вкладок сообщества.
- **Обновлён фильтр рекламы в клипах** из VK-Zen 1.3.0: проверка `SdkVideoAdInfo`/`SdkOrdAdsInfo`, `MyTargetFacade`, блоков `Shops`/`ExternalNps` и дополнительные хуки на адаптер и продюсер ленты.
- **Адаптирован выбор качества видео**: учтены переименованные в 10.4 методы плеера (`f0`, `E`, `X`/`Y`, `N`) и добавлено применение качества после загрузки списка треков.
- Сохранены возможности VK-Zen: блокировка рекламы в ленте, клипах, видео и музыке, отключение телеметрии, фоновое воспроизведение и офлайн-кэш музыки, выбор качества видео, исправление push-уведомлений, обход проверок подписи/VPN, кастомизация нижней панели вкладок и раздел настроек.
- Патчи исправления отправки файлов (`Fix file upload hang`) удалены.

## Установка

### Через Morphe Manager

Добавь этот репозиторий как источник патчей в Morphe Manager:

```
https://github.com/Sevoni/vk-zen-10
```

Или нажми кнопку:

<a href="https://morphe.software/add-source?github=Sevoni/vk-zen-10">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Вручную

1. Скачай `patches-<версия>.mpp` со страницы **Releases**.
2. Импортируй `.mpp` в Morphe Manager.
3. Выбери исходный APK ВКонтакте **10.4** (`com.vkontakte.android`, versionCode 63737) и запусти применение патчей.
4. Установи собранный APK. Если патч `Clone app` включён, приложение встанет рядом с официальным VK под именем **VK**.

## Список патчей

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/Sevoni/vk-zen-10/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**17 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**VKontakte**](PATCHES.md#vkontakte-comvkontakteandroid) | 17 | `10.4` | [`com.vkontakte.android`](https://play.google.com/store/apps/details?id=com.vkontakte.android) |
<!-- PATCHES_END -->

## Сборка

Требования: JDK 21, Android SDK (`ANDROID_HOME` или `sdk.dir` в `local.properties`).

```bash
# Сборка бандла патчей (.mpp) -> patches/build/libs/patches-*.mpp
./gradlew :patches:buildAndroid

# Локальная сборка пропатченного APK:
# положи исходный APK VK 10.4 в корень репозитория как vk.apk
./gradlew :patches:patchVk
# результат: vk-patched.apk в корне репозитория
```

Пути можно переопределить: `-PinputApk=путь/к/vk.apk -PoutputApk=путь/к/результату.apk`.

## Примечания

- Совместимость: VK **10.4** (`com.vkontakte.android`, versionCode 63737). На других версиях VK fingerprints могут не находиться.
- Патчи распространяются как `.mpp`-бандл Morphe; готовый патченный APK в релиз не входит.
- Патч `Clone app` ставит клон как `com.vkontakte.android.morphe` с именем `VK`, поэтому его можно установить рядом с официальным приложением.

## Благодарности

- **[PerfLite / VK-Zen](https://github.com/PerfLite/VK-Zen)** — оригинальный проект и патчи, на которых основан этот форк.
- **[Morphe](https://github.com/MorpheApp)** — патчер и шаблон проекта.

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE). Условия исходного проекта VK-Zen и уведомление Morphe сохранены в [NOTICE](NOTICE).
