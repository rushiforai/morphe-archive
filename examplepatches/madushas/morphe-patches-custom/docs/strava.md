# Strava patches

**App:** Strava (`com.strava`) · targets **486.9 / 486.11 / 490.15 / 494.14** · XAPK /
APKS split bundle (arm64-v8a only; no x86_64 libs → cannot run on an x86_64 emulator unless
it also has an arm64-v8a image and the ABI split is included).

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Unlock Premium** | ✅ | Rewrites `SubscriptionDetail.<init>` to force `isPremium=true`, far-future expiry and `state=PAID`, and forces the three `StravaProductAccess` gate statics. Also re-enables password login after OTP. |
| **Remove upsells & promos** | ✅ | Modular-UI upsells (upsell-shape predicate), subscription bottom-sheet upsells (one chokepoint), and the dedicated upsell screens. See below. |
| **Google Sign-In support** | ✅ | Classic `SignInHubActivity` Google sign-in through MicroG/GmsCore: original certificate `0B2B63B14D04BD13FC14C75AADC1B1FA0E446337`, package visibility, account permissions and GoogleApiAvailability success. Requires an installed MicroG/gmsCore fork with a signed-in account. |
| **Remove telemetry** | ✅ | GA4 + first-party Room analytics + Mapbox telemetry. |
| **Extra settings screen / resources** | ✅ | Native-style in-app screen (accent, upsell toggles, touch lock, share-overlay unlock). The recording-screen touch lock dims the whole screen with a dark scrim while locked so the lock state and **Tap to unlock** pill are unmistakable. |
| **AMOLED dark theme**, **Custom app name** | ✅ | Theme/branding resources. |


## Google Sign-In (494.14, 2026-12-20)

Strava 494.14 uses classic Play Services Sign-In (`SignInHubActivity`), building
`GoogleSignInOptions` with `idTokenRequested=true` and `serverAuthRequested=true` for
server client id `541588808765.apps.googleusercontent.com`, then posting both tokens to
`LoginApi.googleLogin`. After Morphe re-signing, real GMS validates the package and
signing certificate out-of-process and rejects the new identity. The shared GmsCore
patch supplies MicroG identity metadata (`SPOOFED_PACKAGE_NAME`,
`SPOOFED_PACKAGE_SIGNATURE`), package visibility, account permissions and action/package
DEX rewrites; `GoogleSignInPatch.kt` also makes the public
`GoogleApiAvailability.isGooglePlayServicesAvailable(Context)` and `(Context, I)`
overloads return `SUCCESS` so the classic flow can open MicroG's account picker.
Strava's server still validates the Google ID token and server auth code, and MicroG
must return both.

## Location fix: MicroG-namespaced fused-location action (2026-12-22)

**Symptom (494.14, after the 1.3.x Google Sign-In/MicroG support):** the map rendered
tiles but Strava never received a location and a run recorded 0 distance.

**Evidence:** logcat showed the location client binding to the Google literal on the
MicroG package, which MicroG-RE does not declare:

```
W ActivityManager: Unable to start service Intent { act=com.google.android.location.internal.GoogleLocationManagerService.START pkg=app.revanced.android.gms } not found
W GmsClient: unable to connect to service: com.google.android.location.internal.GoogleLocationManagerService.START on app.revanced.android.gms
E Mapbox: [common\DeviceLocationProvider]: Failed to start: qa2: 17: API: LocationServices.API is not available on this device. Connection failed with: ConnectionResult{statusCode=API_UNAVAILABLE}
```

MicroG-RE's manifest declares only its namespaced action
(`app.revanced.android.location.internal.GoogleLocationManagerService.START`), while the
Play Services client bundled in Strava hardcodes Google's literal. The GmsCore patch
rewrote the package but not this action, so the intent could not resolve. Official
MicroG and stock GMS keep the Google literal, which is why the rewrite is limited to
fork vendors (`app.*`) in `gmsLocationManagerActionReplacement`.

**Device verification (Strava 494.14, ZTE Z2473, Android 15, MicroG-RE 7.6.2):** after
the shared-patch fix, no `GmsClient`/`API_UNAVAILABLE` errors; MicroG registered a
high-accuracy GPS request and a mock-GPS walk recorded 0.13 km, the Mapbox map rendered
and suggested routes appeared under "From your location".

## MicroG 8 runtime location permission prerequisite (2026-12-28)

Switching the default vendor to `app.morphe.android.gms` (Morphe MicroG 8.0) routes Strava's
fused-location client to the namespaced action
`app.morphe.android.location.internal.GoogleLocationManagerService.START`, which MicroG 8
declares. A second, host-side failure mode remains on Android 14+: if MicroG 8 itself has not
been granted `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, and
`ACCESS_BACKGROUND_LOCATION`, its `LocationManager.ensurePermissions()` tries to start its
non-exported `AskPermissionActivity` from the bound service, Android blocks the background
activity launch, and Strava stays on "Acquiring GPS" with no prompt. The host app cannot grant
another package's runtime permissions, so the shared GmsCore extension detects a
location-using host whose MicroG package lacks those grants and shows a one-time dialog with
an **Open MicroG settings** shortcut. The lifecycle hook is armed from the manifest-registered
`GmsCoreInitProvider` before any Activity, so the notice no longer depends on Strava's
transient `SplashActivity` still being resumed. The stock-GMS exclusion is built at runtime
because the GmsCore bytecode patch rewrites `com.google.android.gms` string constants to the
selected MicroG vendor; embedding that literal in the extension turned the guard into a
vendor-vs-vendor check and silently disabled the notice for `app.morphe.android.gms`. Granting
Location (and "Allow all the time" for background recording) to MicroG fixes acquisition.
MicroG RE 7.6.2 with pre-granted permissions is unaffected.

## The upsell leak (v4, 2026-11-11) — root cause and fix

The v3 gate only removed a **fixed list of five** module types and, crucially,
**defaulted to SHOW for any type it did not recognise**. Strava then added more
upsell types, which is exactly the "still leaking upsells" symptom. Two separate
delivery systems are involved:

**1. Modular UI (converter-driven).** Types flow through `hts.a(GenericLayoutModule)`;
returning `null` there drops the module. Types proven present in 486.x that the
old list missed:

```
toolbar-upsell                              yis-2026-upsell-card-generic
best-efforts-peek-upsell-chart              yis-2026-upsell-card-legendary
sub-android-year-in-sport-2026-upsell-*     yis-2026-upsell-card-rare
year-in-sport-2026-upsell-android           achieve--instant-workouts--runna-banner--android
```

**Fix:** the gate now uses an **upsell-shape predicate** instead of a list —
`type.contains("upsell")` plus the explicit names that are not "upsell"-named
(`sub-preview-banner`, `subscriber-feature-header`, `recap-progress-entrypoint`,
`yis-2026`, `year-in-sport-2026`, `runna-banner`). Any future server-added upsell
type is covered without a code change; the per-type `morphe.hide.<type>` pref still
overrides, and now derives its default from the predicate.

**2. Non-modular surfaces (the part v3 never covered).** Verified by audit: only
`ActivityReplayUpsellCardConverter` and `DataPeekUpsellConverter` implement
`createModule(GenericLayoutModule,…)`, so the yis/toolbar/best-efforts types do
**not** pass through `hts.a`. Their surfaces are:

- **Subscription bottom-sheet upsells** ("Unlock our best training tools" half-sheets).
  Every one is shown by the single method
  `ww4.a(FragmentManager, SubscriptionsUpsellLocation)V`, which maps a location to a
  `BottomSheetUpsell` enum and starts `BottomSheetUpsellDialogFragment`. **Fix:** gate
  `ww4.a` → `return-void` (one chokepoint for the whole family), pref
  `morphe.hide.upsell_sheets`.
- **Dedicated upsell screens** (activities): `subscriptionsyearinsport.upsell.
  YearInSportUpsellActivity` (the seasonal YIS-2026 campaign), `subscriptionsdatapeek.
  BestEffortsDataPeekUpsellActivity`, `subscriptionsdeviceconnect.
  DeviceConnectUpsellActivity`. **Fix:** inject `finish()` after `super.onCreate`
  (the same proven pattern as the celebration gate), pref `morphe.hide.upsell_screens`.

Both new switches are in **Extra Settings → Hide upsells & promos**.

Deliberately left visible: the legitimate subscribe/checkout flow and the benign
"Manage subscription" row.

## Verification

- **Static, both targets (486.11 and 486.9):** patch applies with `failedPatches: []`;
  patch-time log confirms `subscription bottom-sheet upsell gate wired (ww4.a)` and
  `upsell screen gates wired (3 activities)`.
- **Re-decoded the patched 486.11 dex:** `hts.a` contains the predicate (all six
  substring/equals checks); `ww4.a` begins with the gate; all three upsell activities
  contain `morphe.hide.upsell_screens` + `Activity→finish()`.
- **Device (RootEmu, 486.9 with the ABI split):** installs, launches to
  `com.strava/.authorization.view.welcomeCarouselActivity.WelcomeCarouselActivity`,
  process alive, **0 `FATAL EXCEPTION` / `VerifyError`**.

### Known-untouched surfaces (parked, not hidden)

These are upsell-adjacent but were not gated in v4 (each needs a runtime check or a
riskier anchor): `FlyoverUpsellBanner.Content` (a `@Composable` — early return is
unsafe for Compose), `RoutesRepositoryImpl.fetchSuggestedRoutesForUpsell-0E7RQCE`
(a suspend fun — needs a coroutine-park idiom), the `dorado` promo engine
(`FullscreenPromoFragment` / `PromoDialogFragment` — may be legitimate marketing),
`MapsBottomSheet$Modal$Upsell`, and `monthlystats` `UpsellData`.

## Independent 490.15 audit (2026-12-08)

The older notes above are hypotheses and historical evidence, not a current coverage
claim. This pass re-read the 490.15 smali at
`~/dev/sandbox/strava_patch/recon/490.15/apktool` and the current patch/extension
sources. No patch code has been changed yet.

### Corrections to the old recon

- **490.15 is a current target**, even though the header and most of this document
  previously stopped at 486.x. The current `StravaTargets` already carries 490.15
  fingerprints (including the Snowplow `wff.a(Lhxu;)V` emitter accept).
- **`dfp` is not a DoubleClick/native-ad SDK class.** It wraps a modular entry;
  `dfp.a()` checks whether its only module is `l0j`, whose own type is
  `full-screen-notice` (`smali_classes5/l0j.smali:71-84`). Do not add an ad-block
  patch based on the obfuscated class name or the old "DFP/native-ad slot" note.
- **First-party Strava events are already cut off at the Snowplow emitter.** The
  direct 490.15 chain is `vo50 -> uo50 -> sp90 -> pp90`, and `pp90` holds the same
  `wff` emitter that `RemoveTelemetryPatch` no-ops (`pp90.smali:39,79,193`;
  `wff.smali:625` is the accept method). Event objects may still be constructed,
  but the old claim that an independent first-party network sender necessarily
  remains active is not supported by this chain. No second blind network kill is
  proposed without a capture proving a separate uploader.
- `docs/strava.md` is not the only stale settings description:
  `StravaExtraSettingsActivity` KDoc advertises a Theme mode selector, but
  `onCreate` only builds upsells, recording, accent and About sections. There is no
  theme-mode control in the Java implementation. The old ordinal mapping is still
  confirmed by `smali/xtc.smali:42-206` (`0=dark`, `1=light`, `2=system`), but a new
  control must be implemented or the stale KDoc corrected.

### Ready patch candidates (static anchors verified)

| Priority | Candidate | Exact 490.15 anchor and safe form | Boundary / default |
|---|---|---|---|
| P1 | **Hide Flyover upsell banner** | `smali_classes5/com/strava/flyover/p.smali:864-895`: the `r$p` branch calls `FlyoverUpsellBanner.setDataModel()` and then makes the view visible. Gate this **call site**, set the view `GONE` and return when `morphe.hide.flyover-upsell` is true. Do **not** early-return `FlyoverUpsellBanner.Content` and do not touch Compose groups. | Client-rendered promotional UI; runtime toggle, default hide. Restore `VISIBLE` on the show path. |
| P1 | **Hide Monthly Stats upsell card** | `smali_classes6/z2b0.smali:73-803` is the dedicated `UpsellData` ViewHolder `onBindView`. Add a pref gate that sets `getItemView()` `GONE` and returns; on the show path set it `VISIBLE` before the original body. This avoids both the data parser and Compose/coroutine edits. `k4u.smali:228-249` independently confirms the `monthly-stats-upsell` registration. | Server-supplied promo content, locally suppressed; runtime toggle, default hide. |
| P2 | **Optional Dorado promo-dialog suppression** | `PromoDialogFragment` has no `show()` override. Add `show(FragmentManager,String)` with a pref check and `invoke-super DialogFragment.show()` on the allowed path. Virtual dispatch covers both `FeedListFragment.smali:1261-1269` and `segments/locallegends/j.smali:1671-1677`, plus `FullscreenPromoFragment` through inheritance. | Dorado is also used for non-subscription feature/local-legend promos. Separate **default-show** experiment until content is classified; do not fold silently into ad blocking. |
| P3 | **Open built-in experiment controls internally** | `AndroidManifest.xml:2051` declares non-exported `com.strava.featureswitchtools.ManageFeatureSwitchActivity` with `StravaPreferenceTheme`. An explicit in-app Intent from Extra Settings can expose it without exporting `SuperUserToolsActivity`. | Power-user, default-off entry. Do not expose staging/proxy/deep-link switches; the current SuperUser export option remains a separate debug-only surface. |

### Needs device A/B or a better anchor — not ready to ship

- **`MapsBottomSheet$Modal$Upsell$PinDrop`.** `ss4.invoke` passes the sealed upsell
  object to `mapstab/g.Y0()` and check-casts the result to `x`. Returning `null` or
  substituting the generic `Transparent.Empty` at that call site would break the
  cast. The safe target is the upsell sheet's own view construction/binding, or a
  type-correct call-site rewrite. Do not use the obvious null return.
- **`RoutesRepositoryImpl.fetchSuggestedRoutesForUpsell`.** `lfx.smali:2182-2194`
  calls it only when `SubscriptionAccessSnapshot.isPremium()` is false, so the
  default Unlock Premium build already prevents this fetch. A separate patch is
  only useful for people running Remove upsells without Unlock Premium. It needs a
  successful empty-result path or an upstream UI gate, not a nullable suspend return.
- **`MonthlyTotalsData.isSubscriber()`.** This is a separate payload boolean read
  once at `u4u.smali:277`, not the `SubscriptionDetail` value rewritten by Unlock
  Premium. An optional getter-true experiment could test the monthly-stats UI, but
  it is not evidence of missing server data or a general entitlement bypass. Keep
  it out of the main unlock until a free-account A/B identifies the visible effect.
- **`SegmentLeaderboard.isPremium()`.** This is a property of an individual
  leaderboard payload, not proven to be the viewer's entitlement. `xkd.smali:95-243`
  uses it together with `hasQuery()` to choose navigation data. Forcing every
  leaderboard premium could change navigation semantics; no patch is justified by
  the name alone.

### Bug found during the audit (fix before expanding the feature)

`StravaTouchLock.detach()` (`extensions/.../StravaTouchLock.java:176-190`) removes
**every** `FrameLayout` with `View.NO_ID` directly under the DecorView. That can
remove unrelated framework/app children when an activity resumes. Tag the shield
and pill containers with a private `morphe_record_touch_lock` tag (or a dedicated
ID) and detach only those tagged children. The current broad cleanup is not safe
to treat as harmless just because the observed recording screen happened to work.

### Rejected / already covered

- No extra `dfp` ad patch: the class-name hypothesis was false (above).
- No additional Snowplow/first-party sender no-op: the current emitter gate already
  reaches the chain (above).
- No generic "all `isSubscriber`/`isPremium` getters true" patch: several fields
  describe other users, content or navigation state rather than the local account.
  Each remaining candidate needs its own consumer evidence.
- `SharingCarouselItem$Local.isLocked()` is already patched by the share-overlay
  option. `ServerShareable.isSubscriberOnly()` also feeds remote item state through
  `ji2`, whose subscription argument comes from the existing subscription snapshot;
  do not force the content flag globally.

## 494.14 re-anchor (2026-12-18)

Store version 494.14 (versionCode 12401045, split XAPK, decoded at
`~/dev/work/audit/strava-494.14/apktool`). Anchors were re-resolved against the
decoded tree; the obfuscated names below are the 494.14 session's.

### Re-anchored targets (all verified in the 494.14 decode)

| Anchor | 486.x | 490.15 | 494.14 |
|---|---|---|---|
| Modular upsell dispatcher | `Lhts;` | `Lq0u;` | `Lduu;->a(GenericLayoutModule)Module` |
| Modular ViewHolder `bindView` | `Ldss;` | `Lmzt;` | `Lzsu;->bindView(Module;Lbvg;)V` |
| Subscription bottom-sheet upsell | `Lww4;` | `Lh95;` | `Lla5;->a(FragmentManager;SubscriptionsUpsellLocation)V` |
| Feature-switch read | `Lcdh;` | `Lcdh;` | `Ljoh;->d(Lgoh;)Z` |
| RaceBannerRepository | `Lahb;` | `Lnyb;` | `Lcom/strava/performancepredictions/data/RaceBannerRepositoryImpl;->getSuggestedRaces(Lz5c;)Obj` |
| Snowplow emitter accept | `Lzwe;` | `Lwff;` | `Lbpf;->a(Lerv;)V` ("Emitter paused.") |
| Analytics DAO insert | `Lwy0;` | `Lxa1;` | `Lhc1;->c(Lyc1;)V` |
| Settings Subscriptions renderer | `Lpr5;` | `Lm46;` | `Lbu50;->e(Function0;c$b$a;Ldou;Composer;I)V` |
| Settings Subscriptions header | `Le130;` | `Loi40;` | `Lbu50;->i(I;Ldou;Composer;String)V` |
| Settings section caller | `Lb130;` | `Lki40;` | `Lgt50;->invoke(Object,Object,Object)Object` |
| Predictions Rive card | `Lfg60;` | `Lw080;` | `Lse90;->c(Ldou;Composer;I)V` ("Performance Predictions") |
| Module-data logger flag | `Lpss;` | `Lyzt;` | `Lltu;->a:Z` |
| COROUTINE_SUSPENDED enum | `Lcmb;` | `Lc4c;` | `Lqbc;->a` |
| `StravaApplication.onCreate` | — | — | unchanged |

Class-path anchors re-verified unchanged in 494.14: the three dedicated upsell
activities, both celebration activities + `Hilt_CelebrationBottomSheetDialogFragment`,
`SuperUserToolsActivity`, `SubscriptionDetail` (same private ctor shape), the three
`StravaProductAccess` gate statics, `SettingsFragment`, `SharingCarouselItem$Local`,
all five telemetry manifest components and all 34 internal-tools activities.

The four converter-level gates keep their non-obfuscated class paths, with
`createModule(GenericLayoutModule, …, Lduu;)Module` (three parameters, the third is
the dispatcher type).

### Deliberately NOT re-anchored: the maps data-peek renderer

490.15's `mapsRenderer` (`Lrl60;`/`Lh680;.d(I,node,Composer,Function0,Z)V`) was an
inline Compose card. In 494.14 that card is gone — `maps_data_peek_title` /
`maps_data_peek_subtitle` ship in `res/values/strings.xml` but no class references
them — and the data peek moved into the view-based suggested-routes bottom sheet
(`com/strava/mapstab/view/bottomSheets/u`, fed by
`com/strava/subscriptions/ui/datapeek/`). There is no single-method renderer left to
gate, and gating the presenter or the shared sheet behavior would hide legitimate
route browsing, so the anchor stays 490.15-only. On 494.14+ the missing legacy
renderer is skipped with a patch-log note instead of aborting the default patch run;
the server-driven modular dispatcher gate (the main upsell protection, including the
data-peek-upsell converter that now lives in
`com/strava/subscriptionsdatapeek/modularui/.../DataPeekUpsellConverter`) still
applies, so 494.14 default patching completes.

### Feature-switch overrides: types are now derived, not hardcoded

The override wrapper was pinned to `Lcdh;`/`Ladh;` (486.x + 490.15). 494.14 renames
both (`Ljoh;`/`Lgoh;`). The patch now derives the manager class, the switch interface
and the manager's SharedPreferences field from the resolved read method
(`FeatureSwitchOverridesPatch.resolveFeatureSwitchWrapperTypes`) and fails closed with
a re-audit message if the shape changes (no prefs field, several prefs fields, no
switch parameter). The generated smali is byte-identical for 486.x/490.15.

### Regression fixed: duplicate Strava patches

Merge `7ecad69` re-added the pre-refactor flat patch files on top of the modular
set, so the bundle shipped 6 duplicated Strava patches (two "AMOLED dark theme", two
"Unlock Premium", …). The second copy hard-failed the whole patch run on any version
(the AMOLED patch throws when the colors are already remapped). The stale flat files
are deleted; the bundle again carries one copy of each of the 12 Strava patches.

### Verification (494.14)

- `./gradlew :patches:test :patches:check` — 156 tests green, including the new
  `StravaTargets49414Test` (anchor catalogue) and
  `FeatureSwitchOverridesWrapperTest` (type derivation + wrapper smali compile for
  both the 490.15 and the 494.14 type sets).
- `generatePatchesList` — all 12 Strava patches list 494.14 / versionCode 12401045.
- `buildAndroid` → `patches-1.1.0.mpp`.
- morphe-desktop on the fixture (with `--continue-on-error`): applied AMOLED dark
  theme, Feature switch overrides (`Ljoh;.d(Lgoh;)Z wrapped`), Feature switches
  panel, Morphe Settings resources + screen (accent, share-overlay unlock,
  SettingsFragment wrapper, 20 brand literals), Remove telemetry (5 manifest
  components, 2 ad permissions) and Unlock Premium; Skipping-disabled: Custom app
  name, Extract native libraries, internal tools (all default-off); failed-closed:
  Remove upsells & promos (maps data-peek renderer, above).
- Patched-APK decode confirms: `SubscriptionDetail.<init>` forces
  `isPremium=true` + 2099 expiry + `SubscriptionState.PAID`; the Snowplow accept
  (`Lbpf;->a`) and the analytics DAO insert (`Lhc1;->c`) are `return-void`; the
  modular dispatcher (`Lduu;`) carries the full gate (33 string constants = type +
  name rule sets); `Ljoh;` is renamed `d$morphe` with the wrapper in front; 59
  `values-night` surface colors remapped to the black ladder.
- No device install: 494.14 is paid and the user's phone is in active use.

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Strava 490.15

Fixture: `Strava 490.15` (`com.strava`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 66, 1 match: 4, 2+ matches: 1, renamed-name anchors: 19</summary>

| Fingerprint | Matches | Renamed-name anchor | Anchor kind |
|---|---:|---|---|
| `Fingerprint(definingClass=LE4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LF4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LG4/a;, name=c, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LH4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LI4/c;, name=b, returnType=Ljava/util/Map;, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LI4/c;, name=c, returnType=Z, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/ActivityLifecycleCallback;, name=b, returnType=V, parameters=[Landroid/app/Application;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/network/api/CtApi;, name=h, returnType=Ljava/lang/String;, parameters=[Z])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/react/CleverTapRnAPI;, name=a, returnType=V, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/facebook/appevents/AppEventQueue;, name=h, returnType=V, parameters=[Lcom/facebook/appevents/AccessTokenAppIdPair;, Lcom/facebook` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/facebook/internal/FetchedAppSettingsManager;, name=i, returnType=V, parameters=[Landroid/content/Context;, Ljava/lang/String;, Lj` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/application/FirebaseUserUpdater;, name=a, returnType=V, parameters=[Lcom/skillshare/skillshareapi/api/model` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/util/analytics/mixpanel/MixpanelTracker;, name=a, returnType=V, parameters=[Lcom/skillshare/Skillshare/util` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/toyberman/RNSslPinningModule$2;, name=c, returnType=V, parameters=[Lcom/facebook/react/bridge/WritableMap;, Ljava/lang/String;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lio/sentry/android/core/SentryAndroid;, name=b, returnType=V, parameters=[Landroid/content/Context;, Lio/sentry/android/core/AndroidLo` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=a2, returnType=V, parameters=[Z])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=c2, returnType=V, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/CustomCertificatePinner;, name=d, returnType=V, parameters=[[Ljava/security/cert/X509Certificate;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lpa1;, name=a, returnType=V, parameters=[Ljava/lang/String;, Ljava/util/Map;])` | 0 | yes | renamed-name |
| `EntitlementInfosMapperFingerprint` | 0 | no | class-name |
| `ExpoFetchTextResponseFingerprint` | 0 | no | behavioural/other |
| `ExpoUpdatesEnabledFingerprint` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 0 | no | strings |
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#4)` | 0 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/learnium/RNDeviceInfo/RNDeviceModule;, name=isEmulatorSync, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/nike/mpe/capability/design/implementation/internal/DefaultDesignManager;, name=useDarkMode, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/singular/sdk/Singular;, name=init, returnType=Z, parameters=[Landroid/content/Context;, Lcom/singular/sdk/SingularConfig;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/VideoMetadata;, name=isLocked, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/user/AppUser;, name=isMember, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/sslpublickeypinning/SslPublicKeyPinningModule;, name=initializeCertificatePinner, returnType=V, parameters=[Lcom/facebook/react/b` | 0 | no | class-name |
| `Fingerprint(definingClass=Ljd1;, name=onCreate, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=A1, returnType=V, parameters=[I])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=B1, returnType=V, parameters=[I, Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=Z1, returnType=V, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=isSSLPinningBypassed, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=performComprehensiveSecurityCheck, returnType=Z, parameters=[Landroid/content/Con` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=verifyAppSignature, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityValidator;, name=isSecure, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/utils/NativeUtilsModule;, name=verifyInstallerId, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/App;, name=attachBaseContext, returnType=V, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/HomeActivity;, name=onCreate, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/tweak/TweaksActivity$a;, name=onSharedPreferenceChanged, returnType=V, parameters=[Landroid/content/SharedPreferences;, Ljava` | 0 | no | class-name |
| `Fingerprint(filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(filters=[StringFilter]) (#2)` | 0 | no | filters |
| `Fingerprint(name=invoke, returnType=Ljava/lang/Object;, parameters=[], strings=[visitPopupDate, visitPopupCount])` | 0 | no | strings |
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 0 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/lang/String;, parameters=[Ljava/lang/String;, Ljavax/crypto/SecretKey;], filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Ljava/lang/String;, strings=[securityLevel])` | 0 | no | strings |
| `Fingerprint(returnType=V, filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=V, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Z, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(strings=[edef8ba9-79d6-4ace-a3c8-27dcd51d21ed])` | 0 | no | strings |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 12 | no | behavioural/other |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[This should never happen., MetadataValueReader, com.google.android.gms])` | 1 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[com.google.android.gms.version, com.google.app.id])` | 1 | no | strings |
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 1 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 66, 1 match: 4, 2+ matches: 1, renamed-name anchors: 19

</details>
