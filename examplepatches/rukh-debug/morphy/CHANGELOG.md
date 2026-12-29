# Changelog

## [1.0.2]

- **YouTube Music (`rukhOS Car DJ queue bridge`)**: Added headless Android Auto queue resolution via YouTube Music's Dagger `SingletonComponent` provider. When YouTube Music starts playing directly from Android Auto (`MusicBrowserService` / `BackgroundPlayerService`) without opening the phone app, `CarDjBridge` now lazily resolves `MusicPlaybackQueueOperationsManager` on the main looper so live Now Playing, Up Next, FIFO inserts, and removals work immediately without touching the phone.

## [1.0.1]

- **Waze (`rukhOS Car DJ car-screen alerts`)**: Fixed `VerifyError` crash on Android Auto startup (`AppManager.<init>` register reuse bug where R8 overwrote `p1`/`p2` before `return-void`). Hook now fires immediately after `super()` (`Object.<init>()`) while all constructor parameters retain their verified types.
- **YouTube Music (`rukhOS Car DJ queue bridge`)**: Guarded `setResultCode` / `setResultData` behind `isOrderedBroadcast()` to prevent non-ordered broadcast warning spam during background snapshot polling.

## [1.0.0]

- Initial unified **Morphy** patches bundle for Waze (`5.29.0.0` / `5.28.4.900`) and YouTube Music (`9.35.54`).
- Curated 15 Waze patches (including **Save current spot on Android Auto** and **rukhOS Car DJ car-screen alerts** using Waze's native two-button countdown Android Auto `Alert` card).
- Includes **rukhOS Car DJ queue bridge** for YouTube Music (`9.35.54`) with FIFO front-of-queue insertion, native upcoming-track removal, and live 20-track Now Playing + Up Next snapshots.
