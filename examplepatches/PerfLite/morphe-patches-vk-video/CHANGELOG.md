# Changelog

## [1.2.0] - 2026-12-25

### Нововведения
- **Поддержка VK Видео 2.4:** Добавлена поддержка `com.vk.vkvideo` версии `2.4` (`versionCode=59229`, `minSdk=28`) рядом с `1.168`. Все 11 патчей успешно проверены и собираются без ошибок.
- **Оформление и релизы:** Обновлён баннер (прозрачный фон, поддержка светлой и тёмной темы, анимация снега и гирлянды) и добавлен GitHub Actions workflow (`release.yml`), автоматически собирающий `.mpp` и публикующий описание релиза из `CHANGELOG.md` на русском языке.

### Известные особенности
- В VK Видео `2.4` файлы `res/drawable/ic_launcher_background.xml` и `res/drawable/ic_launcher_foreground.xml` отсутствуют — патч `App icon colors` оставляет слои иконки без изменений с предупреждением.

## [1.1.0] - 2026-10-30

### Нововведения
- **Video banner ad-block:** Блокировка нижнего рекламного баннера на странице видео (`VideoAdBannerRepositoryImpl.kt`).
- **Feed ad-block:** Блокировка нативных рекламных карточек MyTarget в ленте рекомендаций (`PostDisplayItemsBuilder.kt`).
- **Remote source:** Добавлен `patches-bundle.json` для подключения репозитория в Morphe Manager.
