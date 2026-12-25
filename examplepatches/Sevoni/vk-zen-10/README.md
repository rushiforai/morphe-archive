# VK 10 Patches — форк VK-Zen

Патчи Morphe для Android-клиента ВКонтакте **10.0** (`com.vkontakte.android`, versionCode 62293).

> **Это форк [VK-Zen](https://github.com/PerfLite/VK-Zen)** — набора патчей Morphe для ВКонтакте от [PerfLite](https://github.com/PerfLite).
> Оригинальные патчи, идеи и значительная часть кода принадлежат автору VK-Zen и участникам проекта.
> Этот репозиторий — неофициальный форк, портированный на VK 10.0; он не связан с PerfLite, VK или командой Morphe.

## Чем этот форк отличается от VK-Zen

Патчи VK-Zen 1.2.4 портированы на обфускацию и API VK 10.0 (fingerprints, сигнатуры и хуки обновлены под `versionCode 62293`), а также:

- **Исправлено зависание загрузки файлов** через системный проводник (DocumentsUI / SAF):
  - тела upload-запросов пишутся потоково до EOF (64 КБ буфер) вместо чтения по `InputStream.available()`;
  - корректно определяется размер `content://` файлов;
  - для upload-запросов обходится путь Knet/Cronet с HTTP/2, запросы идут через OkHttp по HTTP/1.1;
  - не добавляется `Connection: close`, из-за которого upload-фронтенд VK отклоняет multipart с `no_file_no_tmp_dir`.
- **Возвращено имя приложения `VK`** (клон ставится как `com.vkontakte.android.morphe`).
- **Возвращено полное меню «Сервисы»** — показываются все оригинальные сервисы VK, а не урезанный набор.
- **Убраны промо- и инфо-баннеры над списком чатов** (баннеры дней рождения, промо-ссылки и midscreen-баннеры).
- Сохранены возможности VK-Zen: блокировка рекламы в ленте, клипах, видео и музыке, отключение телеметрии, фоновое воспроизведение и офлайн-кэш музыки, выбор качества видео, исправление push-уведомлений, обход проверок подписи/VPN, кастомизация нижней панели вкладок и раздел настроек.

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
3. Выбери исходный APK ВКонтакте **10.0** (`com.vkontakte.android`, versionCode 62293) и запусти применение патчей.
4. Установи собранный APK. Если патч `Clone app` включён, приложение встанет рядом с официальным VK под именем **VK**.

## Список патчей

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/Sevoni/vk-zen-10/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**17 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**VKontakte**](PATCHES.md#vkontakte-comvkontakteandroid) | 17 | `10.0` | [`com.vkontakte.android`](https://play.google.com/store/apps/details?id=com.vkontakte.android) |
<!-- PATCHES_END -->

## Сборка

Требования: JDK 21, Android SDK (`ANDROID_HOME` или `sdk.dir` в `local.properties`).

```bash
# Сборка бандла патчей (.mpp) -> patches/build/libs/patches-*.mpp
./gradlew :patches:buildAndroid

# Локальная сборка пропатченного APK:
# положи исходный APK VK 10.0 в корень репозитория как vk.apk
./gradlew :patches:patchVk
# результат: vk-patched.apk в корне репозитория
```

Пути можно переопределить: `-PinputApk=путь/к/vk.apk -PoutputApk=путь/к/результату.apk`.

## Примечания

- **Аудио файлы (`.m4a`, `.mp3` и т. п.)** ВК может отклонять при загрузке в документы с ошибкой сервера `wrong_music_file` — это ограничение самого ВК на музыку, а не проблема патча. Обычные файлы (`.txt`, `.pdf`, изображения, архивы и т. д.) загружаются.
- Скорость загрузки зависит от серверов ВК (`pu.vk.com` / `pu.r.vk.com`): возможны задержки ответа и периодические `504`/`500` со стороны бэкенда ВК.
- Патчи распространяются как `.mpp`-бандл Morphe; готовый патченный APK в релиз не входит.

## Благодарности

- **[PerfLite / VK-Zen](https://github.com/PerfLite/VK-Zen)** — оригинальный проект и патчи, на которых основан этот форк.
- **[Morphe](https://github.com/MorpheApp)** — патчер и шаблон проекта.

## Лицензия

GPL-3.0 — см. [LICENSE](LICENSE). Условия исходного проекта VK-Zen и уведомление Morphe сохранены в [NOTICE](NOTICE).
