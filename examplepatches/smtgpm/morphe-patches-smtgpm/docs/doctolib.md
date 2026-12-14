# Doctolib patches: technical notes

Tested: **Doctolib 5.21.0 (versionCode 324585)**, package `fr.doctolib.www`, first written for
5.19.0 (323696). Input is the [APKMirror](https://www.apkmirror.com/apk/doctolib/doctolib-prise-de-rendez-vous-en-ligne/doctolib-your-health-partner-5-21-0-release/) `.apkm` bundle.
For a new Doctolib version, follow [UPDATING-doctolib.md](UPDATING-doctolib.md).

| Item | Value |
|---|---|
| Signer certificate SHA-256 | `199ac4b1f681746506fe907826fb4294c71f7daef5372dd03ba67ce01c4cd083` |
| Engine | React Native (new architecture) + Expo; the JavaScript is Hermes bytecode (`assets/index.android.bundle`, 19 MB) |
| Over-the-air updates | Expo Updates, `https://www.doctolib.fr/mobile-ota-server/manifest/patient` (checked on launch: `NEVER`, but the JS can ask) |
| Certificate pinning | `res/xml/network_security_config.xml` pins the Doctolib domains, so a proxy cannot read the traffic |
| Integrity checks | None found (`libsigner.so` belongs to Adjust) |

The interface and the feature logic are JavaScript, so patches work on the Java side only: the
React Native modules of the SDKs (kept by name), the OkHttp client of React Native's networking,
and react-native-webview.

## Network

- The JavaScript code's requests (`fetch`, Expo's fetch included) all go through the client of
  `OkHttpClientProvider.createClientBuilder()`. Seen at startup: `/ping`, `/session/extend`,
  `/patient_mobile_app/configuration_api/v2/configuration` (`feature_switches`) and
  `/feature-flags/patient-mobile-app/ofrep/v1/evaluate/flags` (OpenFeature remote evaluation,
  A/B experiments).
- The **search screens are a WebView of the doctolib.fr site** (`RNCWebView`). The search runs
  `POST /patient-health-search/api/v1/hcp/search?page=0` and, for each result,
  `GET /search/availabilities.json?telehealth=…&limit=3&start_date_time=…&visit_motive_id=…&agenda_ids=…&practice_ids=…`.
  The page also loads a bot sensor that posts to `api.doctolib.fr/nr_insert_…`.
- Sign-in is native: `com.doctolibappsauth.DoctolibAppsAuthModule` (Keycloak OIDC with a device
  key, `getAuthToken` for the JS side).

## Patches

| Patch | Source | How | Tested |
|---|---|---|---|
| Disable analytics and tracking | `doctolib/misc/privacy/DisableTrackingPatch.kt` | `Adjust.initSdk` returns at once. `DdSdk.initialize` (Datadog RUM), every promise method of `RNSentryModule` (Sentry, `initNativeSdk` and `captureEnvelope` included) and of `ScreebReactNativeModule` resolve their promise with null and return. The auto-start providers/receivers of Adjust, Datadog, Screeb and Sentry and the advertising ID permissions are removed. Network hook: requests of the JS code and of the WebViews to `events-logs.doctolib.*` (in-house events), `metrics.doctolib.*`, Adjust, Sentry, Datadog (and its browser agent), Screeb and common web trackers get an empty 204. Firebase Messaging and Didomi stay. | Emulator: app starts, search works. Original contacts `app.eu.adjust.com` and `metrics.doctolib.fr`, patched does not (TCP sockets of the app's UID). WebView: `t.screeb.app/tag.js` and `datadog-rum-v4.js` blocked. |
| Disable AI features | `doctolib/misc/ai/DisableAiFeaturesPatch.kt` | Network hook on the configuration response: in `feature_switches`, every boolean whose key starts with `ai_`, contains `_ai_`/`assistant`, or sits in such a group (`ai_chat_entrypoints`…), is set to false (`…_disabled` keys are left alone). | Emulator, signed out: 5 switches were true (`ai_chat_article_fab_enabled`, `ai_chat_journey_fab_enabled`, `ai_chat_starters_vertical_layout_enabled`, `ai_chat_consent_on_submit_enabled`, `ai_chat_welcome_empty_state_enabled`), all false after. Not tested signed in. |
| Refuse cookies and consent | `doctolib/misc/consent/RefuseConsentPatch.kt` | The notice is Didomi's native one, started by the JS through `DidomiModule.initialize` then `setupUI`. Right after `Didomi.initialize`, a ready callback (registered before the notice's) calls `setUserDisagreeToAll()` when `shouldConsentBeCollected()`, through reflection (`ConsentRefusal`). | Emulator, fresh data: no notice, logcat `DoctolibConsent: Refused all purposes and vendors (changed: true)`, no banner in the search WebView. Privacy settings screen not checked (needs sign-in). |
| Disable over-the-air updates | `doctolib/misc/updates/DisableOtaUpdatesPatch.kt` | `expo.modules.updates.ENABLED` = false, so the bundled JavaScript always runs. | Manifest checked; app runs on its bundled JS. |
| Allow Doctolib assistant | `doctolib/alerts/AvailabilityServicePatch.kt` | Adds an exported bound service `app.smtgpm.extension.doctolib.AvailabilityService` that runs a small set of Doctolib's own search requests in a hidden WebView on `www.doctolib.fr` or `www.doctolib.de` (the companion picks the site), with the app's cookies, for the companion app [doctolib-alerts](https://github.com/smtgpm/doctolib-alerts). Option `allowedCertificates`: SHA-256 digests of the signing certificates allowed to call it (default: the companion's `alerts.keystore`). | Emulator: companion app finds slots by search and by practitioner, also with Doctolib force-stopped (the service starts Doctolib's process). |
| Log network requests (off by default) | `doctolib/misc/debugging/LogNetworkRequestsPatch.kt` | Logs every JS request with bodies, and every WebView request URL, to logcat (tag `DoctolibNetwork`). Contains personal and health data. | Used for the notes above. |

The shared hook is `doctolib/shared/NetworkHooksPatch.kt` (OkHttp interceptor via
`OkHttpClientProvider.createClientBuilder()`, and a `shouldInterceptRequest` added to
`RNCWebViewClient`, which has none) with the extension class
`app.smtgpm.extension.doctolib.NetworkHooks`. Each patch turns on its switch in that class.

## Allow Doctolib assistant

Protocol (`Messenger`): the client sends `what=1` with a Bundle `id` (int), `method` (`GET`/`POST`),
`path`, `body` (POST JSON). The service answers `what=2` with `id`, `status` and `body`, or `error`.
The caller is checked by `Message.sendingUid`: one of its packages must be signed by a certificate
listed in the `allowedCertificates` option. Only these paths are allowed (no `..`, no `//`):

| Path | Use |
|---|---|
| `POST /patient-health-search/api/v1/hcp/search?page=N` | `keyword` is a specialty slug (`medecin-generaliste`) or free text. Body `{"keyword":"dermatologue","location":{"gpsPoint":{"lat":…,"lng":…}},"filters":{}}`. 20 results per page, closest first (`location.distanceInMeters`), each with `matchedVisitMotive{visitMotiveId, name, agendaIds, allowNewPatients}` and `references.practiceId`; `total` counts all results. `onlineBooking.telehealth` means the profile offers video visits: the search page still asks availabilities with `telehealth=false`. Answers 206. The `availabilitiesBefore` filter returned nothing in tests, so it is not used. |
| `GET /search/availabilities.json?telehealth=false&limit=7&start_date_time=yyyy-MM-ddTHH:mm:ss+01:00&visit_motive_id=…&agenda_ids=a-b&practice_ids=p` | `availabilities[{date, slots[]}]`, `total`, `next_slot`. The seconds of `start_date_time` are required (HTTP 400 otherwise). |
| `GET /online_booking/api/slot_selection_funnel/v1/info.json?profile_slug=…&locale=fr` | `data.profile`, `visit_motives`, `agendas` (`practice_id`, `visit_motive_ids`, `booking_disabled`), `places`. |
| `GET /patient-health-search/api/v1/filters` | Allowed, not used yet. |
| `POST /patient-health-search/api/v1/autocomplete` | Body `{"query":"medecin gen"}`. `searchEntries[{slug, name, kind: SPECIALITY}]` and `profiles[{name, firstName, title, speciality, city, link, type}]`. |
| `GET /patient_app/place_autocomplete.json?query=…` | `[{place_id, label, address, city, types}]` (Google place ids). |
| `GET /patient_app/search_doctors.json?speciality=SLUG&country=France&place_id=…` (the `country` value makes no difference) | `{"path": "/search?keyword=…&location=SLUG[&latitude=…&longitude=…]"}`: coordinates only for a street address. |
| `GET /search?keyword=…&location=SLUG` | Search page (HTML); for a city, postal code or street it embeds the place (`"slug":"…"`, then `"gpsPoint":{"lat":…,"lng":…}`), which gives the coordinates. |

The same paths work on `www.doctolib.de`, but each site has its own practitioners (a Berlin search
on doctolib.fr finds none, a German profile answers 410), so a request carries `site` (`fr`, the
default, or `de`) and the service keeps one hidden page per site. The WebView loads
`https://www.doctolib.fr/robots.txt` (or `.de`) once, then runs each request as a `fetch()`
from that page; images, media and tracking hosts are blocked. It is destroyed when the last
client unbinds. Doctolib opens `www.doctolib.fr` links itself, so a notification can open a
profile in the app with a `VIEW` intent restricted to `fr.doctolib.www`.

## Testing

The patched split APK installs on an x86_64 Android 14 emulator (ARM translation) with `-gpu swiftshader_indirect`. The
emulator's own `-tcpdump` and `network capture` do not see app traffic; poll `/proc/net/tcp6` for
the app's UID instead, or use "Log network requests".
