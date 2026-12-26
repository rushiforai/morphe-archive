## [1.1.0](https://github.com/Sevoni/vk-zen-10/compare/v1.0.1...v1.1.0) (2026-12-25)

### ✨ New Features

* adapt patches to VK 10.4, remove upload fixes and add Hide VK Donut ([a92b662](https://github.com/Sevoni/vk-zen-10/commit/a92b662d88d5a2291b222a0d3a1ae3de72ca401c))

### 🐛 Bug Fixes

* limit filename shortening to very long names and verify content length reset ([cc614d8](https://github.com/Sevoni/vk-zen-10/commit/cc614d8781e05274fa87c1c12dc4858be96e592a))
* shorten long multipart filenames and keep HTTP/2 for large uploads ([f1e7d19](https://github.com/Sevoni/vk-zen-10/commit/f1e7d1912c8622c07ce13ebb5c620eaffdeca73d))

# Changelog

## 1.2.0 (2026-12-25)

### ✨ Нововведения

* Добавлен патч **Hide VK Donut** из VK-Zen 1.3.0: скрывает баннеры и карточки VK Donut в профилях и сообществах (`DonutBannerComposeView`, `DonutBannerCompact`, `DonutBannerLego`, `UserProfileDonutBannerViewHolder`, `DonutNewBannerItem`) и убирает вкладки Donut в `CommunityTabSettingMapper` (адаптировано под VK 10.4).

## 1.1.0 (2026-12-25)

### ✨ Нововведения

* Поддержка VKontakte **10.4** (`com.vkontakte.android`, versionCode 63737): все fingerprint'ы и хуки адаптированы под новую обфускацию.
* Обновлён фильтр рекламы в клипах из VK-Zen 1.3.0: проверки `SdkVideoAdInfo`/`SdkOrdAdsInfo`, `MyTargetFacade`, блоков `Shops`/`ExternalNps` и дополнительные хуки на `ClipsOwnerSwipePagerAdapter`, `ClipsLockableAdapter` и `ClipFeedListProducer`.
* Адаптирован выбор качества видео под переименованные методы плеера в 10.4 (`f0`, `E`, `X`/`Y`, `N`).

### 🐛 Исправления

* Удалены патчи исправления отправки файлов (`Fix file upload hang`) и связанный код расширения.
* Исправлены баннеры над списком чатов (`AsyncDiffUtilDelegationAdapter`), `TrapBannerDelegate` и `TrapBottomSheet` для VK 10.4.
* В ленте дополнительно подавляются рекламные элементы в 8-параметрической точке входа `PostDisplayItemsBuilder`.

## 1.0.1 (2026-12-23)

### 🐛 Bug Fixes

* grant issues and pull-requests permissions for semantic-release success hook ([1c66ce0](https://github.com/Sevoni/vk-zen-10/commit/1c66ce07591222bfe1e5eb221e903823d18e43f6))

## 1.0.0 (2026-12-23)

### ✨ New Features

* initial release of VK 10 patches (fork of VK-Zen) ([63f3888](https://github.com/Sevoni/vk-zen-10/commit/63f3888f10008c9eaf210b7f41a486610faccf81))

### 🐛 Bug Fixes

* make gradlew executable and set fork repository URLs ([603e1ce](https://github.com/Sevoni/vk-zen-10/commit/603e1cee67c6da9d17230852eaf6db09d0df2bd8))
