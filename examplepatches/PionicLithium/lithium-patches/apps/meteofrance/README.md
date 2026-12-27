# Météo-France 8.8.0

**Package** `fr.meteo` · **Test device** unrooted Pixel 8 · **Scope** startup, weather screens and ad removal

Lithium starts the app with its built-in no-op ad services and lets the splash screen continue without loading an app-open ad. The compatibility patches also restore the app's dependency injection, Compose UI, data loading and browser links.

## Choose the input and patches

The tested setup used [sjshb57's Pairip-Patches](https://github.com/sjshb57/Pairip-Patches) v1.12.3 separately. Lithium no longer includes its experimental PairIP patch. The original Play base was used for offline matching tests only.

| Starting point | Lithium selection |
| --- | --- |
| 8.8.0 prepared with the external prerequisite and no Lithium fixes | All eight defaults. This combination needs an end-to-end device test. |
| Earlier 8.8.0 build with the original application, MainActivity, Firebase and CCT fixes | Select the six rows marked **Apply** below. This was the device test path. |
| Already running the current fixes | No update is needed for this cleanup. For a new build, start from a saved input. |

The lifecycle patches accept the earlier superclass-only stubs. The two DataTransport fixes replace individual field reads that are already gone from the earlier four-fix build. Applying those fixes twice can cause a fingerprint mismatch.

## Patch reference

| Patch | Purpose | Earlier four-fix build |
| --- | --- | --- |
| Fix Météo-France application startup | Initialize Koin, screens, Android services and the no-op ad module. | Apply |
| Fix Météo-France MainActivity lifecycle | Restore the launch intent, Compose content, navigation, consent strings, weather data and browser headers. | Apply |
| Fix Météo-France Firebase startup | Restore the DataTransport event store's empty-string default. | Already present |
| Fix Météo-France CCT destination initialization | Repair DataTransport destination initialization. | Already present |
| Fix Météo-France ART profile filenames | Restore the filename used by AndroidX profile checks. | Apply |
| Fix Météo-France Crashlytics session filename | Restore the session file prefix. | Apply |
| Fix Météo-France Room database creation | Restore the Room schema query and WorkManager table and column names. | Apply |
| Skip startup app-open ad | Continue through the normal ad dismissal path. | Apply |

Keep **application startup** and **Skip startup app-open ad** together. The no-op service never reports a loaded ad, so waiting for that callback can stall the splash screen.

## Verification

The following checks passed on the Pixel 8 during development.

- The app progressed past onboarding and consent. The user's consent choice was preserved.
- Searching for Paris and selecting Paris (75116) loaded current conditions, wind, hourly temperatures, rain and vigilance. Two cold starts returned to the forecast.
- No app-open ad or banner appeared in the inspected forecast areas. The VigiEau card is a separate app feature.
- **Actualités → Vigilance météo** opened the Météo-France article in a Firefox Custom Tab. Back returned to Actualités.

All eight patches matched the original base APK offline. The six-patch test on the earlier build produced the same unsigned APK before and after the repository cleanup.

## Limits and bug reports

Only 8.8.0 is targeted. The patches depend on version-specific class names and method bodies. Firebase Sessions and Crashlytics still log nonfatal errors. Longer-term refreshes, the 15-day tab, widgets, notifications, permission flows and other browsers need more coverage. The ad checks covered visible UI only.

For a bug report, include the app and patch versions, starting APK, selected patches, reproduction steps and a short relevant stack trace. Remove tokens, personal locations and other sensitive data before sharing logs.
