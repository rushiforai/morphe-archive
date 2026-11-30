# Changelog

Оверлей-бандл: версія — це базова версія апстріму ([southstar21-patches](https://github.com/southstar21dev/southstar21-patches)), не реліз цього репозиторію. Публікації немає: `bundle-latest` і `patches-bundle.json` видалено 2026-11-29.

## 2026-11-30 — Tactile feedback: перший патч

* Новий патч **Tactile feedback** (`spotify/haptics/HapticsPatch.kt` + `extension/spotify/haptics/HapticsExtension.java`): замінює стокові ледь відчутні тактильні відгуки Spotify (обидва реалізатори LocalHapticFeedback у Compose, `Lp/d2z;->a(I)V` і `Lp/zdq1;->a(I)V`) на амплітудні хвилі для LRA-моторів: різкий атака, щільне тіло, швидкий спад.
* Однаковий відгук усюди (список дій не розрізняється) — свідомо: єдиний hook на всі виклики, мінімум ін'єкцій.
* Опції в Morphe: **Haptic pattern** (Tactile / Bloom / Double tap) і **Vibration strength** (Soft / Standard / Strong).
* Бандл тепер містить **тільки наш патч**: upstream використовується лише як тулчейн, його вихідні коди видаляються (`scripts/prepare-upstream.sh`), attribution переписана на цей репозиторій; sanity-check у CI падає, якщо в бандлі не рівно `Tactile feedback`.
* Публікація — тільки manual dispatch; після злиття цього PR реліз `bundle-latest` переопубліковано.

## 2026-11-29 — Метадані публікації: повне видалення

* `patches-bundle.json` видалено з кореня репозиторію: Morphe більше не отримує жодних метаданів про бандл із цього репозиторію.
* Publish-джоба з `.github/workflows/build-mpp.yml` прибрана, permission `contents: write` скасовано; CI більше нічого не публікує — лишився лише smoke-build апстрім-бандла з порожнім оверлеєм (артефакт `mpp-smoke`, 14 днів).
* Реліз `bundle-latest` (build 110, `patches.mpp`) видалено разом із тегом: він заявляв непрацюючий Lyrics blur, а також чужі патчі апстріму (Instagram / YouTube Music / Spotify) від імені цього репозиторію.
* Репозиторій тимчасово не є patch source для Morphe; публікацію буде відновлено окремим PR разом із патчем тактильного відгуку.

## 2026-11-29 — Lyrics blur: повне видалення

* Видалено патч **Lyrics blur** цілком (код, extension, документація, згадки в CI): ніколи не був підтверджений на пристрої, підхід не дав результату за прийнятний час. Репозиторій прибрано до стану «чистого оверлею».
* Наступна мета репозиторію — патч тактильного відгуку (вібрації на кнопки), на стадії дослідження.

## [1.5.0](https://github.com/RoToR003/lyrics-blur-spotify/releases/tag/bundle-latest) (2026-11-27) — історія

* **Spotify:** Lyrics blur — розмиття неактивних рядків лірис (Android 12+) поверх апстрім-бандла (база v1.5.0). Підтримка Spotify 9.2.4.2644. **Ніколи не був підтверджений на пристрої. Видалено 2026-11-29.**
