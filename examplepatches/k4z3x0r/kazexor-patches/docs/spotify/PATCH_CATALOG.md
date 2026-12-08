# Spotify X0R — Complete Patch Catalog (Wave M · 59 Patches)

- **Target Package:** `com.spotify.music`
- **Verified Compatible Versions:** `9.2.6.2785` (`149179431`), `9.2.4.2659` (`148916405`), `9.2.4.2644` (`148916300`), plus version-resilient experimental fallback (`minSdk = 26`, zero hardcoded `Lp/*` descriptors).
- **In-App Control Hub Access (`SpotifySettingsActivity` is non-exported `exported="false"` for security):**
  1. **Floating `X0R` Pill** (draggable emerald button on `SpotifyMainActivity` with live Sleep Timer countdown `X0R · 14m` & A-B loop `X0R · A⇄B` badge; tap = Control Hub, long-press = Sleep Timer).
  2. **Dynamic Launcher Shortcut** (long-press Spotify icon → *Spotify X0R Settings / Cài đặt Spotify X0R* via internal `EXTRA_OPEN_SETTINGS` intent on `SpotifyMainActivity`).
  3. **Internal Deep Link Only:** `zaxor-spotify://settings` is restricted to in-process navigation (`exported="false"`, blocking external cross-app hijacking).

---

## 1. Settings (1 Patch)

| Patch Name | Default | Options | Mechanism & Anchor |
|---|---:|---|---|
| **Settings menu** | ON | `defaultLanguage`: `auto` \| `vi` \| `en` | Hooks concrete `Application.onCreate()` (resolved via manifest superclass walk) and `SpotifyMainActivity.onCreate(Bundle)`, registers translucent deep-link `SpotifySettingsActivity` (`zaxor-spotify://settings`), CrashGuard Safe Mode (3-strike boot guard), Master Pause, localized `ShortcutManager` shortcut, and bilingual Obsidian-Emerald Control Hub. |

## 2. Playback & Audio (19 Patches)

| Patch Name | Default | Toggle Mode | Options / Mechanism |
|---|---:|---|---|
| **Shuffle+ (True random shuffle)** | ON | Live | Options: `replaceShuffleTap` (`false`), `cooldownHours` (`24`). Hooks Cosmos `NativeRouter` holder + branch-safe `NativeRouter.destroy()` (`shutdownHooks=1`) + Now Playing shuffle button; unbiased `SecureRandom` Fisher-Yates with recently-played cooldown. |
| **Shuffle+ from car & external controls** | OFF | Live | Intercepts `SetShufflingContext` command sender (`SpotifyShufflePlus.onShuffleCommand(Z)Z`) for Android Auto / Bluetooth triggers. |
| **Disable Smart Shuffle default** | ON | Restart | Dynamically resolves `smart_shuffle_as_default_for_liked_songs` and `smart_shuffle_as_default_for_playlist` RemoteConfig getters via `hookRemoteConfigBooleanFlag(...)`. |
| **Auto-skip explicit tracks** | OFF | Live | Observes Esperanto `PlayerBridge` track state and skips non-ad tracks with `explicit == true`. |
| **Auto-skip music videos** | OFF | Live | Observes Esperanto `PlayerBridge` track state and skips non-ad items with `mediaType == "video"`. |
| **Trash Bin (Auto-skip songs & artists)** | ON | Live | Local song/artist blocklist with 5-consecutive-skip loop guard and Spicetify Desktop JSON import/export. |
| **Keep Repeat One across track changes** | ON | Live | Detects manual skips while `repeatingTrack` was true and sends `SetRepeatingTrack(true)` via `PlayerBridge`. |
| **Play a random song from Library** | ON | Live | Quick Tool action fetching Library playlists (with Liked Songs fallback) and starting a random track via `ContextPlayer.Play`. |
| **Sleep timer dial & fade-out** | ON | Live | Interactive circular 5–180 min dial, customizable favorites, End of Track mode, +5 min extend, smooth 30s fade-out, and strict `sleep_timer_studio` toggle enforcement across `start`/`startEndOfTrack`/`extend`/`showDialog`/`onPlayerState`/`finishTask`/`fadeTask`/pill long-press + null-activity main-thread `cancelSilently()`. |
| **A-B section loop** | ON | Live | Marks A/B timestamps on active track, polls playback position (450ms), seeks back to A via `ContextPlayer.SeekTo`, auto-clears on track change. |
| **Audio Studio DSP (EQ, Bass & Loudness)** | ON | Live | Hooks `AudioTrack`/`MediaPlayer.getAudioSessionId()` and `AudioManager.generateAudioSessionId()` (7 sites on 9.2.6) and attaches standard Android `Equalizer` (12 studio presets), `BassBoost`, `LoudnessEnhancer`, and Safe Volume Ceiling. |
| **Native song speed menu (Zephyr)** | ON | Restart | Dynamically hooks `android-zephyr` RemoteConfig boolean flags (`enabled`, `track_context_menu_enabled`). |
| **Play along with other apps** | OFF | Live | Hooks every `OnAudioFocusChangeListener.onAudioFocusChange(I)V` implementation (4 classes on 9.2.6), preserving playback alongside games/maps while pausing automatically for `MODE_IN_CALL` / `MODE_IN_COMMUNICATION` / `MODE_RINGTONE`. |
| **Auto-pause on headset disconnect** | ON | Live | Registers `ACTION_AUDIO_BECOMING_NOISY` broadcast receiver (`RECEIVER_NOT_EXPORTED` on Android 13+) calling `pausePlayback`. |
| **Shake phone to skip or pause** | OFF | Live | Foreground-only accelerometer listener (unregistered on `onActivityPaused`), configurable action (`next`/`play_pause`) and sensitivity (`Low`/`Med`/`High`). |
| **Enable Sing-Along vocal removal** | OFF | Restart | Dynamically unlocks native Sing-Along karaoke vocal removal & mask RemoteConfig flags (`enable_vocal_removal`, `enable_vocal_removal_mask_v2`) where supported by track and account. |
| **Queue & playlist power tools** | ON | Restart | Unlocks 7 native queue, playlist history & playback UX RemoteConfig flags (`is_swipe_to_play_next_in_queue_enabled`, `swipe_to_queue_enabled`, `playlist_history_enabled`, `restore_playlist_history_labels_enabled`, `automix_track_order_context_menu_enabled`, `waveform_minimap_immediate_snapping_enabled`, `enable_sortby_recently_played`). |
| **Per-device EQ & audio profiles** | ON | Live | API 26+ `AudioDeviceCallback` (with `ApplicationContext` watcher) auto-saving and switching independent Audio Studio DSP profiles across 5 output routes (`speaker`, `wired`, `bluetooth`, `usb_dac`, `car_hdmi`) without contaminating global fallback keys. |
| **Long-track resume & quick seek** | ON | Live | Auto-saves & auto-resumes playback timestamps for long tracks, DJ mixes & live sets (`5–60 min`, default `10 min`; bounded `60`-entry LRU, `128 KB` JSON cap, strict URI validator) plus interactive `-30s`/`-10s`/`+10s`/`+30s` relative seek studio over Esperanto `ContextPlayer.SeekTo` (never seeks ads). |

## 3. Interface & Themes (21 Patches)

| Patch Name | Default | Toggle Mode | Options / Mechanism |
|---|---:|---|---|
| **Restore Home scroll position** | ON | Live | Hooks `viewDataHoldersSize` restore/serialize, `EvoLoadableResource :: startLoop`, carousel `LinkedHashMap`, and `RecyclerView` `HomeListBridge` to fix blank Home after Back and restore vertical & carousel scroll positions. |
| **Home pull-to-refresh** | ON | Restart | Hooks Spotify's built-in Home `SwipeRefreshLayout` feature flag getter via `SpotifyRuntime.shouldEnableHomePullToRefresh(Z)Z`. |
| **Now Playing scroll lock button** | ON | Live | Option: `scrollViewClass` (default `com.spotify.nowplaying.scroll.view.PeekScrollView`). Adds draggable padlock button blocking vertical `MotionEvent`, 3-arg `onStartNestedScroll`, AND R8-obfuscated 0-local `public final` 4-arg `NestedScrollingParent2.onStartNestedScroll(View, View, int, int)Z` (structurally matched + widened locals on `NestedScrollView.m`/`l` = 4 hooked sites on both 9.2.6 & 9.2.4) while keeping horizontal swipes smooth. |
| **Custom AMOLED & curated dark palettes** | OFF | Patch-time | Options: `themePreset` (`amoled`, `catppuccin`, `nord`, `dracula`, `tokyo`, `ocean`, `aura_olive`), `customBackgroundHex`. Rewrites XML color resources (871 values) and Compose color surfaces. |
| **Dark & AMOLED Now Playing player** | ON | Live | Hooks `OverlayHidingGradientBackgroundView.setColor(I)V` and mini-player `Drawable.setTint(I)V` through live 7-palette selector `SpotifyPlayerTheme`. |
| **Custom app font & UI scale studio** | OFF | Restart | Intercepts ALL 6 native Android font loaders (**22 stock call sites** on both 9.2.6 & 9.2.4: `Font$Builder.<init>` `(Resources,I)`/`(AssetManager,String)`/`(File)`, `Typeface$Builder.<init>` `(AssetManager,String)`/`(File)`/`(String)`, `Typeface$CustomFallbackBuilder.build()` via API 26 verifier-clean `Api29Helper`, `Typeface$Builder.build()`, `Typeface.createFromFile(File/String)`, `Typeface.createFromAsset`, `Resources.getFont`) with sticky multi-font `ThreadLocal<Long>` icon/glyph exclusion (`spoticon`), `Api28Helper` weight/italic preservation, 6 built-in styles, SAF `.ttf`/`.otf` magic-byte import, and Accessibility-safe 85%–135% UI scale. |
| **120Hz / 90Hz high refresh rate** | ON | Live | Selects highest supported `Display.Mode` refresh rate (`preferredDisplayModeId`) on every resumed Activity window. |
| **Hide podcasts & audiobooks shelves** | OFF | Live | Hooks `HomeStructure.sections_` getter preserving `Internal$ProtobufList` via `mutableCopyWithCapacity(int)` with R8-immune `featureType_` (`PodcastHeroCarousel`) + depth-5 `sectionInfo_`/URI scan (preserves mixed music+podcast shelves; strictly spares `BrandAd`/`DisplayAd`/`Sponsored*`/`*Ad`/`spotify:ad:`). |
| **Hide music video shelves on Home** | OFF | Live | R8-immune `HomeStructure.sections_` concrete `featureType_` filter (`WatchFeed`, `VideoCarousel`, `VideoPromo`) via `SpotifyPlayerTheme.filterHomeSections` (strictly spares all ad placements). |
| **Audio-only mode (Disable Canvas & video)** | OFF | Live | Hooks native Canvas & video-first RemoteConfig flags (`canvas_enabled`, `explicit_canvas_enabled`, `enable_video_interceptor_overlay`) to prevent Canvas video downloads natively, paired with `MediaCodec`/`MediaCodecList` video decoder filtering (59 unified media calls across 40 classes). |
| **Minimal data saver (Block cover images)** | OFF | Live | Opt-in live `BitmapFactory`/`ImageDecoder`/`Drawable` decode skipper (preserves `inJustDecodeBounds` measurements). |
| **Screen comfort & OLED night dimmer** | ON | Live | Foreground `FLAG_KEEP_SCREEN_ON`, 1%–60% OLED night brightness dimmer, and non-clickable warm blue-light tint overlay. |
| **Floating X0R quick-access button** | ON | Live | Draggable emerald pill attached to `android.R.id.content` (`SpotifyMainActivity` & non-settings activities) with live Sleep Timer countdown (`X0R · 14m` / `⏰`) and A-B loop (`X0R · A⇄B`) badge updates. |
| **Hide '+ Create' navbar button** | OFF | Restart | Hooks BOTH `create_button_enabled` initial boolean AND wraps the reactive Kotlin `Flow<Boolean>` before `stateIn(...)` via `SpotifyRuntime.wrapCreateButtonFlow` (full superclass interface walk, R8-resilient structural `collect`/`emit` matching, patch-time interface & register-liveness checks — `flowWrapped=true` on both 9.2.6 & 9.2.4), plus native RemoteConfig flags (`create_menu_entry_point_enabled`, `luc_create_menu_enabled`). |
| **Fullscreen Lyrics Comfort & Track Swipe** | ON | Live | Auto-enables `FLAG_KEEP_SCREEN_ON` on `LyricsFullscreenPageActivity` and hooks Spotify's single-property `android-libs-lyrics` RemoteConfig flag `enable_fullscreen_track_change` (`Lp/pt4;->b()Z` on 9.2.6 / `Lp/ys4;->a()Z` on 9.2.4) for native track switching inside fullscreen lyrics. |
| **Hide Concerts & Live Events cards** | OFF | Restart | Declutters concert carousels, event-day banners, and concert share-card nudges via BOTH 3 native `android-libs-concerts-properties` RemoteConfig flags (`enable_carousel_element`, `purchased_event_day_card_enabled`, `reserved_share_card_nudge_enabled`) AND R8-immune `HomeStructure.sections_` `featureType_` (`ConcertCampaign`, `LiveEvent`) live filtering. |
| **Enable native lyrics translation** | ON | Restart | Unlocks Spotify's native lyrics translation, transcript translation & translated-lyrics sharing RemoteConfig flags (`enable_translation`, `enable_transcript_translation`, `enable_translated_lyrics_request_sharing`). |
| **Hide Campfire & social nudges** | OFF | Restart | Declutters Campfire social prompts, share-to-chat upsells & inbox nudges via 5 native RemoteConfig flags (`enable_campfire_in_app_entrypoint`, `enable_campfire_tab`, `enable_share_to_campfire_nudge`, `enable_chat_inbox_nudge`, `enable_activity_feed_nudge`). |
| **Hide Now Playing comments & polls** | OFF | Restart | Hides Now Playing / episode comments & interactive poll cards via 2 native RemoteConfig flags (`enable_comments_section`, `enable_polls_card`). |
| **Hide Clips, Merch & Mini-Chat clutter** | OFF | Restart | Declutters short-form Clips, Merch shelves & Mini-Chat banners via 8 native RemoteConfig flags + R8-immune `HomeStructure.sections_` `featureType_` filtering (`MerchCarousel`, `ArtistMerch`, `ClipsCarousel`, `MusicClips`, `ShortFormVideo`) strictly guarded by `hasEmbeddedAdMarker` so ads/sponsored placements are never hidden. |
| **HD cover art viewer & saver** | ON | Live | Extracts `image_xlarge_url` from Esperanto `ContextPlayerState`, enforces strict SSRF-safe HTTPS allowlist for official Spotify CDNs (`i.scdn.co`, `mosaic.scdn.co`, `*.spotifycdn.com`), two-pass `inJustDecodeBounds` (`<= 8192 px`, `<= 36 MP`) decompression-bomb protection, magic-byte validation (`JPEG`/`PNG`/`WebP`), and zero-permission `MediaStore` `IS_PENDING` gallery saving with atomic cleanup. |

## 4. Privacy & Input (7 Patches)

| Patch Name | Default | Toggle Mode | Mechanism |
|---|---:|---|---|
| **Sanitize sharing & copied links** | ON | Live | 4-layer sanitization (`GenerateUrlResponse` → `ShareResult.<init>`, local share URL builder, 1-instruction `ClipData.newPlainText`, and 29-site Share Sheet `Intent.putExtra(EXTRA_TEXT, ...)` on 9.2.6 / 27 on 9.2.4 preserving `Spanned` when unchanged) stripping `si`, `pi`, `pt`, `utm_*`, `fbclid`, `gclid`, `igshid`, `nd`, `dlsi`, plus one-tap **Copy Clean Track Link** (`buildCanonicalSpotifyUrl`) inside the Stats modal. |
| **Offline local listening statistics** | ON | Live | Tracks plays, listening minutes, peak listening hour, Top 10 tracks/artists 100% locally in `zaxor_spotify_stats` `SharedPreferences`, and offers one-tap **Copy Clean Track Link** for the active track. |
| **Biometric / PIN lock & Recents shield** | OFF | Live | Injects `android.permission.USE_BIOMETRIC`, remains **immune to `Master Pause`** (`isSecurityFeatureActive`), defers `SpotifySettingsDialog` until unlocked (zero-flash), guards both Spotify and `SpotifySettingsActivity` with standard `BiometricPrompt` (`BIOMETRIC_WEAK \| DEVICE_CREDENTIAL` on API 30+) / custom PIN (excluded from JSON backup & preserved across Reset) + optional `FLAG_SECURE` recents privacy shield. |
| **Double-back to exit** | ON | Live | Hooks `SpotifyMainActivity.onBackPressed()` requiring two Back taps within 2 seconds on task root. |
| **Disable haptic feedback** | OFF | Live | 1-instruction replacement across all 33 `View.performHapticFeedback` call sites + window decor `setHapticFeedbackEnabled(false)`. |
| **Long-press volume keys to skip tracks** | OFF | Live | Hooks `SpotifyMainActivity.dispatchKeyEvent(KeyEvent)` mapping foreground Volume Up/Down long-presses to Next/Previous track. |
| **Ear health & high-volume guard** | OFF | Live | Tracks continuous `>= 80%` personal headphone/Bluetooth/USB playback (`15–120 min`, default `45 min`) using explicit transition/quiet-break state flags (resets after `>= 5 min` pause/quiet break), alerts on threshold with 10-min cooldown, and supports optional gentle `-15%` volume step-down (verifying `!isVolumeFixed()` and active headphone route). |

## 5. Car, Widgets & System (6 Patches)

| Patch Name | Default | Toggle Mode | Options / Mechanism |
|---|---:|---|---|
| **Fix third-party launchers widgets** | ON | Live | Hooks both legacy `BIND_APPWIDGET` boolean checks AND R8-inlined `PackageManager.checkPermission("android.permission.BIND_APPWIDGET", pkg)` inside `MediaProvider.openFile` on Spotify 9.2.4+/9.2.6+. |
| **Android Auto support (All car hosts)** | OFF | Patch-time | Opt-in: enables `CarAppBinder.getHostValidator` `allowAll`, MediaBrowser admission, 6 root checks, AA root provider, plus targeted Android 11+ `<queries>` intent visibility (`CarAppService` & `MediaBrowserService`, no broad `QUERY_ALL_PACKAGES`). |
| **Orientation lock & car landscape mode** | OFF | Live | Clears manifest portrait locks AND intercepts programmatic `Activity.setRequestedOrientation(int)` calls (Activity-type verified across 4 sites on 9.2.6, API 26 translucent-Activity `IllegalStateException`-safe) with live Auto / Portrait / Landscape / Full-Sensor control while never clobbering stock orientation when OFF. |
| **Custom launcher app name** | OFF | Patch-time | Option: `appName` (`Spotify X0R`). Updates `<application>` and matching activity/alias `android:label`. |
| **Change package name (Side-by-side install)** | OFF | Patch-time | Options: `packageName` (`com.spotify.music.x0r`), `appName` (`Spotify X0R`). Rewrites manifest package, custom permissions, non-prefixed & `@string/` provider authorities, and launcher label in `finalize`. |
| **Disable Play Store auto-updates** | OFF | Patch-time | Sets `android:versionCode="2147483647"` in `AndroidManifest.xml` while restoring the real stock `versionCode` across all 47 `PackageInfo.versionCode` and `getLongVersionCode()` read sites. |
