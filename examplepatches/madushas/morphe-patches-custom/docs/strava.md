# Strava patches

**App:** Strava (`com.strava`) · targets **480.15 / 485.12 / 486.9 / 486.11 / 490.15** ·
XAPK / APKS split bundle (arm64-v8a only; no x86_64 libs → cannot run on an x86_64
emulator unless it also has an arm64-v8a image and the ABI split is included).

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Unlock Premium** | ✅ | Rewrites `SubscriptionDetail.<init>` to force `isPremium=true`, far-future expiry and `state=PAID`, and forces the three `StravaProductAccess` gate statics. Also re-enables password login after OTP. |
| **Remove upsells & promos** | ✅ | Modular-UI upsells (upsell-shape predicate), subscription bottom-sheet upsells (one chokepoint), and the dedicated upsell screens. See below. |
| **Remove telemetry** | ✅ | GA4 + first-party Room analytics + Mapbox telemetry. |
| **Extra settings screen / resources** | ✅ | Native-style in-app screen (accent, upsell toggles, touch lock, share-overlay unlock). |
| **AMOLED dark theme**, **Custom app name** | ✅ | Theme/branding resources. |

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
