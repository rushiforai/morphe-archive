# Netflix X0R — Real-Device & Non-Root Verification Report (30 Modular Patches · Wave X / Y / Z)

## Verification Summary

| Metric | Recorded Result |
| :--- | :--- |
| Target Application | Netflix (`com.netflix.mediaclient`) |
| Verified Baseline | `9.95.0 build 3 74836` (`netflix.apks`) |
| Modular Patch Catalog | **30** Morphe Studio & Feature Patches (**71** internal modules, **70** live switches, Smart Recommended Defaults) |
| Native Launch Guard | Clean-room W^X 16 KB BTI/PAC `libkxguard.so` (`native/kxguard/`, `3/3 PT_LOAD 16384`, zero `RWX` pages, **Widevine L1 + Dolby Vision** intact) |
| Wave X / Y / Z Additions | External `.srt/.vtt` & Dual Subtitles, Live X0R Cinema Stats HUD (1-tap `[✕]` dismiss), 382 Hidden Genres, 5-Band Hardware Cinema EQ Studio, OLED Cinema Clock, Bluetooth/Gamepad Key Mapper, Watch Wrapped Report, 2026 Home Feed Guard (Podcasts/Vertical Clips/Deduplicator/Blacklist), Native `[CC/SDH]` Cue Cleaner + Xiaomi HyperOS Anti-Dim + OLED HDR Soft Gray / Warm Cream, Anti-Spoiler Episode Blur & Synopsis Guard, Auto-Title `⭐ IMDb · Fansub` Details Fragment Chip, Auto-Pause on Screen Off, Compose SeekBar Tap-Guard, 1-Tap Force SDR, and 1-Tap Stuck-Load Soft Reload |
| JVM Unit & Sync Tests | **PASS** — `:extensions:netflix:test` (`66/66`, incl. `NetflixWaveXTest`, `NetflixWaveYTest`, `NetflixWaveZTest`) + `:patches:test` (`NetflixExtensionSyncTest` + `PatchNameOriginalityTest`, `0` raw reflection violations) |
| Android API 26 Compliance | **PASS** — `:patches:checkAndroidApi` (`AnimalSniffer` API 26, `0` violations) |
| DEX Bytecode Verification | **PASS** — `dexdump -c` `8/8` DEX files verified (`0` VerifyErrors) |
| Physical Device Verified | Xiaomi 12T Pro (`49d8c506`, `22081212G`, Android 15 / API 35, HyperOS, `arm64-v8a`, **100% Non-Root**) |

## Authenticated Live Physical-Device Verification Matrix (`49d8c506`)

| Verified Flow | Status | Recorded Hardware Evidence |
| :--- | :---: | :--- |
| ART Verification & Cold Launch | **PASS** | `cmd package compile -m verify -f com.netflix.mediaclient` `Success`; `libkxguard.so` armed (`8/8` hooks, `W^X=RX-only`, blocking `sessions.bugsnag.com`); `0` fatal crashes/ANRs. |
| Aurora X0R v5.1 Hub & Diagnostics | **PASS** | `NetflixSettingsActivity` live (`9.95.0 • 120Hz`, `Master Pause OFF`); `Khám Bệnh Hook & CrashGuard (100/100)` dialog live; all 7/7 Wave Z cards & Quick Actions Studio dialogs (`Phụ đề ngoài SRT`, `Tra IMDb / SubDL`, `🎛 5-Band EQ` + `Anime OST`, `Cấu hình từng phim` + `Wrapped`) verified live. |
| 382 Hidden Genre Catalog & IMDb Lookup | **PASS** | `HiddenCategoriesActivity` rendered `382/382`, live search `"kinh di"` filtered to `41/382`, live `IMDb` button opened `NetflixMediaLookup` cleanly. |
| 1-Tap Stuck-Load Soft Reload (`🔄 Reload Netflix`) | **PASS** | Fixed `libkxguard.so` `SIGKILL` interception via `Runtime.halt(0)` + Android 15 `startActivities([root, sacrificeTop])`: `PID 23807` exited cleanly (`00:01:34.113`) → AMS respawned fresh `PID 24091` (`00:01:34.134`, `+21ms`), `FATAL_COUNT=0`. |
| Authenticated Movie/Series Details (`9.95.0` Fragment Host) | **PASS** | Home Feed spotless (`no false IMDb chip`); opening `Ngọn lửa vương triều` attached `⭐ IMDb · Fansub` chip live at `[817,138][1172,221]`, tapping auto-filled `EditText='Ngọn lửa vương triều'` with zero typing, and pressing Back to Home auto-removed the chip (`True`). |
| Anti-Spoiler Episode Guard & 1-Tap Reveal | **PASS** | On `Gia vị tình yêu` & `Ngọn lửa vương triều`, Episode 1 remained unmasked while `5/5` unwatched episodes were masked (`🙈 Đã ẩn mô tả chống spoil • Chạm để xem`); 1-tap reveal restored original synopsis text immediately. |
| Authenticated Widevine L1 Playback (`PlayerActivity`) | **PASS** | `X0R HUD` & `SurfaceFlinger` verified live **`WV L1 [HEVC/DV HDR/DV]`** (`1920x1080` `secure: 1`, `Device/Device` hardware overlay, `frameNumber: 3425`, `120Hz`), `dim_gray` HDR Soft Gray subtitle style, `+6 dB` boost & `5-Band EQ [3,1,2,4,5]` fired live in logcat (`DRM_ERRORS=0`, `FATAL_COUNT=0`). |
| In-Player X0R Toolbox (`🔇 Lọc [CC/SDH]` & `☀ Ép SDR`) | **PASS** | Opened live from floating `X0R` pill during streaming playback; toggled `● 🔇 Lọc [CC/SDH]`, `● ☀ Ép SDR (Tắt HDR)`, and `📊 Stats HUD` live with `0` crashes. |
| Compose SeekBar Tap-to-Seek Guard | **PASS** | Stationary 72%-track tap on Jetpack Compose `playerSeekbar` at `(1850, 984)` produced zero jump (`00:06 → 00:11 → 00:15` vs pre-fix `51:37 → 26:11`). |

## Detailed Checkpoints

- [`engineering/2026-12-11-netflix-waveX-verified.md`](../../engineering/2026-12-11-netflix-waveX-verified.md)
- [`engineering/2026-12-11-netflix-waveY-verified.md`](../../engineering/2026-12-11-netflix-waveY-verified.md)
- [`engineering/2026-12-11-netflix-waveZ-2026-feedback-verified.md`](../../engineering/2026-12-11-netflix-waveZ-2026-feedback-verified.md)
