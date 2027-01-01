# Русский музыкальный архив для Spotify на Android

Патч для [Morphe](https://morphe.software). Когда в Spotify играет песня, которая есть в [Русском музыкальном архиве](https://russianmusicarchive.xyz), включается запись из архива. Пауза и переключение песен работают как обычно. Бесплатно и без регистрации.

Для компьютера есть [отдельное расширение](https://github.com/ReduxHubDev/spicetify-russian-music-archive).

## Установка по шагам

Нужен Android 9 или новее и примерно 1 ГБ свободного места. Займёт около 10 минут. На iPhone это не работает.

> **Важно.** Обычный Spotify придётся удалить. Плейлисты и лайки останутся: они хранятся в аккаунте. Скачанные песни нужно будет скачать заново. Проверьте, что помните почту и пароль от Spotify.

### 1. Установите Morphe

Откройте на телефоне сайт [morphe.software](https://morphe.software), скачайте приложение и установите его. Если телефон спросит, можно ли устанавливать приложения из браузера, разрешите.

### 2. Добавьте архив в Morphe

Нажмите на телефоне: **[Добавить архив](https://morphe.software/add-source?github=ReduxHubDev/morphe-russian-music-archive)**. Откроется Morphe, в нём нажмите **«Добавить»**.

<img src="images/1-add.webp" alt="Morphe спрашивает, добавить ли источник" width="300">

Если вместо Morphe открылся сайт, зайдите в Morphe в раздел «Источники» и добавьте источник с адресом:

```
https://github.com/ReduxHubDev/morphe-russian-music-archive
```

### 3. Скачайте Spotify нужной версии

Нужна версия **9.2.4.2644**, не самая новая. [Найдите её на APKMirror](https://www.apkmirror.com/?post_type=app_release&searchtype=apk&s=spotify+9.2.4.2644), выберите вариант с пометкой **BUNDLE** и нажмите **Download APK Bundle**. Файл закончится на `.apkm`.

Открывать и устанавливать его не нужно, просто дождитесь загрузки.

### 4. Выберите Spotify в Morphe

Откройте Morphe и нажмите на **Spotify**.

<img src="images/2-spotify.webp" alt="Список приложений в Morphe, Spotify четвёртый" width="300">

На вопрос про APK ответьте **«Нет, он у меня уже есть»**. Откройте папку «Загрузки» и нажмите на скачанный файл. Morphe всё сделает сам за пару минут, не закрывайте его.

<img src="images/3-file.webp" alt="Вопрос про APK, нужна нижняя кнопка" width="300">

### 5. Удалите обычный Spotify

Сверните Morphe, нажмите и подержите иконку Spotify и удалите его. Иначе телефон откажется ставить новый.

### 6. Нажмите «Установить»

Вернитесь в Morphe и нажмите зелёную кнопку **«Установить»**. Если телефон попросит разрешение, нажмите «Настройки», включите переключатель для Morphe и вернитесь назад.

<img src="images/4-install.webp" alt="Готовый Spotify, зелёная кнопка «Установить»" width="300">

### 7. Войдите и проверьте

Откройте Spotify, войдите в аккаунт и включите «Девочка с каре» МУККА. Первые секунды звучит обычный Spotify, потом включается запись из архива.

## Настройки

Нажмите и подержите иконку Spotify, затем выберите **«Настройки архива»**. Пункт появится после первого запуска Spotify.

<img src="images/5-menu.webp" alt="Пункт «Настройки архива» в меню иконки" width="300"> <img src="images/6-settings.webp" alt="Окно настроек архива" width="300">

Здесь можно выключить подмену, подменять только песни, проверенные на цензуру, изменить громкость архива и выбрать сервер.

## Как обновить

Когда выйдет новая версия, Spotify сам об этом скажет. Поставить её сам он не может, это делает Morphe:

1. Откройте Morphe и нажмите на **Spotify**.
2. Нажмите **«Сохранённая копия»**: Morphe помнит файл с прошлого раза. Если такой кнопки нет, ответьте **«Нет, он у меня уже есть»** и выберите файл `.apkm` из шага 3.
3. Нажмите **«Установить»**.

Удалять Spotify не нужно, вход сохранится. Из Google Play такой Spotify не обновляйте: подмена пропадёт.

## Если не получилось

**Телефон пишет «Приложение не установлено».** Чаще всего на телефоне остался обычный Spotify. Удалите его и снова нажмите «Установить» в Morphe.

**Morphe пишет, что версия не подходит.** Скачался не тот файл. Нужна именно 9.2.4.2644 из шага 3.

**Играет обычная версия песни.** Такой песни может не быть в архиве. Проверьте на «Девочка с каре». Если и там обычная, посмотрите в настройках архива, включена ли подмена. С VPN попробуйте сервер «Глобальный».

**Как вернуть обычный Spotify.** Удалите Spotify и установите его заново из Google Play.

## Вместе с патчами Spicetify

Можно собрать один Spotify с этим патчем и [патчами Spicetify](https://github.com/spicetify/morphe-patches). В Morphe включите Настройки → «Режим эксперта», добавьте оба источника и при сборке отметьте «Russian Music Archive» вручную. Настройки архива тогда есть и в Spotify: Настройки → Spicetify → Русский музыкальный архив.

## Что проверено

Проверено на Pixel 9 с Android 17 и Spotify 9.2.4.2644. Патч не привязан к версии Spotify, но другие версии не проверялись. Bluetooth и Spotify Connect тоже не проверялись. Если что-то не работает, напишите в [Issues](https://github.com/ReduxHubDev/morphe-russian-music-archive/issues).

## Что отправляется

Артист, название и длина песни, чтобы найти её в архиве. Архив не записывает эти запросы в журнал. Раз в день патч узнаёт на GitHub, вышла ли новая версия. Данные аккаунта Spotify он не отправляет.

## Сборка

Нужны Android Studio, Android SDK (platform 36, build-tools 37.0.0) и jar [morphe-desktop](https://github.com/MorpheApp/morphe-desktop/releases).

```sh
MORPHE_JAR=путь/к/morphe-desktop-all.jar bash build.sh
```

Лицензия GPLv3. Это отдельный проект, не связанный с Morphe, Spicetify и Spotify. Готовый Spotify здесь не публикуется.

## English

A patch for use with [Morphe](https://morphe.software) that plays recordings from the [Russian Music Archive](https://russianmusicarchive.xyz) when the same song plays in Spotify for Android, so you hear the version that was not cut. [Add it to Morphe](https://morphe.software/add-source?github=ReduxHubDev/morphe-russian-music-archive). It sends only the artist, title and duration of the current song.
