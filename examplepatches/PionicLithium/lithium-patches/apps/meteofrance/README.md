# Météo-France 8.8.0

**Package** `fr.meteo` · **Test device** unrooted Pixel 8 · **Scope** startup, weather screens and ad removal

Lithium starts the app with its built-in no-op ad services and lets the splash screen continue without loading an app-open ad. The compatibility patches also restore the app's dependency injection, Compose UI, data loading and browser links.

## Choose the input and patches

The tested setup used [sjshb57's Pairip-Patches](https://github.com/sjshb57/Pairip-Patches) v1.12.3 separately. The original Play base was used for offline matching tests only.

In Morphe Manager 2.13.0, use **Expert mode** to combine two patch sources in one run. Simple mode uses a single source. Review the selected patches for both sources before patching, especially when reusing a saved selection.

| Starting point | Lithium selection |
| --- | --- |
| 8.8.0 prepared with the external prerequisite and no Lithium fixes | All eight defaults. Add humidity if desired. |
| Earlier 8.8.0 build with the original application, MainActivity, Firebase and CCT fixes | Select the six rows marked **Apply** below. Add humidity if desired. |
| Already using Lithium 2.0.0 | Start again from the saved input APK and use the matching selection above. |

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
| Skip startup app-open ad | Go directly to Home when the app reaches the ad phase. | Apply |
| Show relative humidity | Add current and hourly estimates from Open-Meteo. | Optional |

Keep **Skip startup app-open ad** selected when using **Fix Météo-France application startup**. The patches are independent and both default to enabled. The no-op service never reports a loaded ad. Without the splash patch the app can wait for a 10.7-second timeout. The old dismissal callback had its own 750 ms delay. The new path skips both and keeps the initial animation, consent and location checks.

## Relative humidity

Enable **Show relative humidity** in Morphe Manager to add a percentage below the current temperature and under the selected hour’s wind and precipitation details. The patch is off by default. It requires no account or API key for personal, non-commercial use.

| Current conditions | Selected hour |
| --- | --- |
| ![Humidity above wind with the source to the right](screenshots/current.png) | ![Humidity below the weather details with the source underneath](screenshots/hourly.png) |

Tap **Open-Meteo** beside or below the percentage to visit the data provider.

The [Open-Meteo Météo-France API](https://open-meteo.com/en/docs/meteofrance-api) provides modeled relative humidity at two metres above ground. Current values are estimates. Hourly values match the selected time by Unix timestamp, within the four-day window requested by the patch. If a value is missing or the service is unavailable, the row stays hidden. The daily summary and 15-day tab are unchanged.

**Privacy.** When a supported card opens, the extension sends its latitude and longitude rounded to two decimal places to Open-Meteo over HTTPS. This can include a location selected by GPS. The service receives the device’s IP address and may log coordinates. The extension requests no additional location permission. It caches results in memory for 15 minutes per point and does not send Météo-France credentials. See [Open-Meteo’s terms and privacy policy](https://open-meteo.com/en/terms) for usage limits and logging.

Humidity data by [Open-Meteo](https://open-meteo.com/), using Météo-France models. Data are rounded to whole percentages and displayed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).

## Verification

The optional patch was tested in a separate Pixel 8 installation with Paris selected. The humidity value and source link fit on current and hourly cards, including an hour with wind, gusts, rain risk and UV. Switching hours updated the percentage and row spacing.

All nine patches matched the original base APK offline. With humidity disabled, the unsigned output matched the build with just the eight default patches byte for byte.

Earlier Pixel 8 checks covered the following flows.

- The app progressed past onboarding and consent. The user's consent choice was preserved.
- Searching for Paris and selecting Paris (75116) loaded current conditions, wind, hourly temperatures, rain and vigilance. Two cold starts returned to the forecast.
- No app-open ad or banner appeared in the inspected forecast areas. The VigiEau card is a separate app feature.
- **Actualités → Vigilance météo** opened the Météo-France article in a Firefox Custom Tab. Back returned to Actualités.

## Limits and bug reports

Only 8.8.0 is targeted. The patches depend on version-specific class names and method bodies. Firebase Sessions and Crashlytics still log nonfatal errors. Longer-term refreshes, the 15-day tab, widgets, notifications, permission flows and other browsers need more coverage. The ad checks covered visible UI only.

For a bug report, include the app and patch versions, starting APK, selected patches, reproduction steps and a short relevant stack trace. Remove tokens, personal locations and other sensitive data before sharing logs.
