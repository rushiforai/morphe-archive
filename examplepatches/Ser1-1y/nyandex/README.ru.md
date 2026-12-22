[English](README.md) | **Русский**

# Nyandex

[![Всего скачиваний](https://img.shields.io/github/downloads/Ser1-1y/nyandex/total?label=%D1%81%D0%BA%D0%B0%D1%87%D0%B8%D0%B2%D0%B0%D0%BD%D0%B8%D1%8F)](https://github.com/Ser1-1y/nyandex/releases)
[![Скачивания последнего релиза](https://img.shields.io/github/downloads/Ser1-1y/nyandex/latest/total?label=%D0%BF%D0%BE%D1%81%D0%BB%D0%B5%D0%B4%D0%BD%D0%B8%D0%B9%20%D1%80%D0%B5%D0%BB%D0%B8%D0%B7)](https://github.com/Ser1-1y/nyandex/releases/latest)

> [!WARNING]
> **Nyandex является полным вайбкодом.** Весь код написан ИИ.

Патчи для Яндекс Музыки и Яндекс Клавиатуры на базе [Morphe](https://morphe.software).

Яндекс Музыка:
- Возврат незацензурированных треков с помощью F_ckCensor
- Вкладка со всеми удалёнными и изменёнными песнями (включается в настройках)
- Тексты песен из LRCLIB
- Тема Material You
- Скрываемые вкладки нижней панели
- Тактильный отклик
- Discord RPC
- Пульсация обложки под бит
- Страница настроек в самом приложении
- Вырез телеметрии

Яндекс Клавиатура:
- Вырез телеметрии
- Настраиваемое отключение онлайн-функций
- Скрытие промо
- Удаление скачанных тем

Nyandex не связан ни с Яндексом, ни с Morphe.

## Как пользоваться

Добавьте патчи в Morphe Manager как источник:

<a href="https://morphe.software/add-source?github=Ser1-1y/nyandex">
  <img src=".github/assets/add-to-morphe.svg" alt="Добавить в Morphe" height="48">
</a>

- Не выключайте **Подменить подпись приложения**.
  Без него вход через Яндекс ID не работает.
- После патчинга в Музыке появятся настройки Nyandex:
  **Настройки → Nyandex → Настройки Nyandex**.

### Поддерживаемые версии

| Приложение | Версии |
|---|---|
| Яндекс Музыка (`ru.yandex.music`) | `2026.11.1 #171gpr`, `2026.11.2 #172.1gpr`, `2026.12.1 #176gpr` |
| Яндекс Клавиатура (`ru.yandex.androidkeyboard`) | `132.6`, `132.9` |

Проверялось только на этих версиях.

## Патчи

<!-- PATCHES_START EXPANDED -->
> **[v1.18.0](https://github.com/Ser1-1y/nyandex/releases/tag/v1.18.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;Патчей: **34** · Приложений: **2**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Подробнее](PATCHES.md)

| # | Приложение | Патчи | Версия | Пакет |
|---|---|---|---|---|
| 1 | [**Yandex Keyboard**](PATCHES.md#yandex-keyboard-ruyandexandroidkeyboard) | 15 | `132.6`, `132.9` | [`ru.yandex.androidkeyboard`](https://play.google.com/store/apps/details?id=ru.yandex.androidkeyboard) |
| 2 | [**Yandex Music**](PATCHES.md#yandex-music-ruyandexmusic) | 19 | `2026.11.1 #171gpr`, `2026.11.2 #172.1gpr`, `2026.12.1 #176gpr` | [`ru.yandex.music`](https://play.google.com/store/apps/details?id=ru.yandex.music) |
<!-- PATCHES_END -->

## Примечания

- **Тексты песен**: берутся из [LRCLIB](https://lrclib.net), бесплатной базы, которую пополняют слушатели.
- **F_ckCensor**: подставляет звук и названия цензурированных треков и возвращает удалённые по списку [F_ckCensor](https://github.com/S4YN3X/F_ckCensor); подменённые треки отмечены восьмиугольником или, если применён патч брендинга, логотипом Nyandex.
- **Вкладка «Цензура»**: кнопка в нижней панели со всеми песнями из этого списка. Включается в Настройки → Nyandex → Настройки Nyandex → Нижняя панель, нужен и патч «Скрыть вкладки нижней панели».
- **Чистые ссылки**: убирают из ссылок «Поделиться» и «Скопировать ссылку» метки `utm_*` и `ref_id`.
- **Monet**: тема для Android 12+.
- **Скрытие вкладок** нижней панели настраивается в Настройки → Nyandex → Настройки Nyandex.
- **Скрытие промо**, предложений Плюса и баннеров настраивается там же.
- **Тактильный отклик**: добавляет короткую вибрацию при нажатии кнопок. Настраивается в настройках Nyandex.

### Яндекс Клавиатура

- **Онлайн-функции**: при включении всех патчей клавиатура вообще не обращается к сети, так как приложение теряет разрешение на интернет.
- **Удаление тем**: позволяет удалить случайно скачанные темы.

## Сборка

Нужны JDK 17 или новее и Android SDK (`ANDROID_HOME`).

```bash
./gradlew :patches:buildAndroid
```

### Тесты

```bash
YM_APK=/path/to/stock/base.apk ./gradlew :patches:test --rerun
YK_APK=/path/to/keyboard/base.apk ./gradlew :patches:test --tests '*YandexKeyboardPatchApplyTest*' --rerun
```

## Лицензия

GPLv3, см. [LICENSE](LICENSE). Собрано на основе
[шаблона патчей Morphe](https://github.com/MorpheApp/morphe-patches-template); об ограничении на
использование названия Morphe см. [NOTICE](NOTICE). Патч «Подменить подпись приложения» использует
подмену подписи из библиотеки патчей Morphe.
