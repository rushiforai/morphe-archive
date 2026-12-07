# Calm

Calm's Android client, `com.calm.android`. This bundle supports **7.6.1**
(versionCode `4120485`), tested from the arm64 APKM
(`base.apk` + `arm64-v8a` + `xxhdpi`/`xxxhdpi` splits); the patched code lives in the base
APK's `classes5.dex`. The app declares `minSdkVersion 29`.

Sources: `patches/src/main/kotlin/dev/hyzor/patches/calm/`.

## How the app decides premium

### One subscription object

`com.calm.android.data.subscription.Subscription` is the entitlement model. It is a Gson
model with a `valid: Boolean` field, and `getValid()` is the single boolean every premium
consumer reads — the player, home tabs, upsell screens, billing refresh, analytics and the
account-deletion flow.

`com.calm.android.data.repository.UserRepository` owns the cached copy:

- `getCurrentSubscription()` reads `Hawk.get("subscription", new Subscription())`.
- `saveSubscription(Subscription, boolean)` writes it back and posts `UserChangedEvent`.
- `refreshSubscription()` calls `getMe`, parses `User.subscription` and saves it.
- `isSubscribed()` and `getHasValidSubscription()` are one-line
  `getCurrentSubscription().getValid()` delegations.

6.102 also had a separate `com.calm.android.api.SubscriptionRefreshResponse` DTO with its own
`getValid()`; 7.6.1 deleted it and refreshes through the same `Subscription` model. Patching
`Subscription.getValid()` therefore covers the refresh path as well.

`PresentedExperience` (`B2B`/`D2C`) is a routing/experience marker derived from the
subscription type, not an entitlement gate.

### Free-access sessions

`com.calm.android.data.repository.ProgramRepository` limits how many sessions of a free guide
can be played:

- `isGuideInFreeAccessLimit(Guide)` returns true only for a free, non-timer guide that has not
  overridden the limit and when `userRepository.isSubscribed()` is false.
- `isFreeAccessSessionLocked(String guideId, boolean isLocked)` emits `true` when the guide is
  in the free limit and more than two free sessions were counted; otherwise it emits the
  caller's `isLocked` argument.

`SessionPlayerViewModel.shouldShowBanner()` and the player route through these, so returning
`false`/`Single.just(false)` is what makes premium videos play instead of opening the upsell.

### Pack/feed cards

The home feed is server-driven. Each `PackItem` carries a server-set `unlocked` flag
(`PackItem.isUnlocked()`), and `com.calm.android.packs.utils.ActionDataBuilder` copies it into
`ActionData.Builder.setIsLocked(...)`. `ActionData.Builder.build()` calls
`resolveLockedContent()`, which rewrites a locked tap's `screen` to `Screen.Upsell` (or
`SleepUpsell`) and its type to `Screen`.

The premium upsell cards ("Special Offer", and the "Unlock everything with Calm Premium" variant
the upstream patch targeted) are `PackCell.DisplayStyle.BannerPromo` cells built by
`PackViewHolderFactory`. 7.6.1 turned the factory into an abstract base with a
`DispatchingPackViewHolderFactory` subclass that first asks a provider registry; only the plan,
daily-calm tile and core-loop styles have providers, so `BannerPromo` falls through to the base
factory.

The distinguishing field is the cell's `PackItem` URL: the upsell cards use
`calm://upsell?context=special_offer`, while the subscriber-only "Set a Bedtime Reminder" is
also a `BannerPromo` but uses a `Deeplink.BedtimeReminder` URI. `PackItem.getUpsellLocationName()`
is null on the Special Offer and `PackItem.getType()` is `Url` for both, so the URL is the only
reliable discriminator found in 7.6.1.

## What the patch changes

`Unlock Premium` (`calm/premium/CalmPremiumPatch.kt`):

| # | Class | Method | Effect |
|---|---|---|---|
| 1 | `Subscription` | `getValid()Z` | returns `true`; root entitlement flag |
| 2 | `UserRepository` | `isSubscribed()Z` | returns `true` |
| 3 | `UserRepository` | `getHasValidSubscription()Z` | returns `true` |
| 4 | `ProgramRepository` | `isGuideInFreeAccessLimit(Guide)Z` | returns `false` |
| 5 | `ProgramRepository` | `isFreeAccessSessionLocked(String, Z)Single` | returns `Single.just(false)` |
| 6 | `BannerPromoViewHolder` | `onBindView(PackCell)` | if the cell's `PackItem` URL starts with `calm://upsell`, hides the row and collapses it to zero height; the Bedtime Reminder stays visible |
| 7 | `PackItem` | `isUnlocked()Z` | returns `true` |
| 8 | `ActionData` | `isLocked()Z` | returns `false` |

Layer 6 runs after the original bind (so the holder's `getPackCell()` is populated), checks the
cell's `PackItem` URL, then sets the item view `GONE` and gives it a zero-height layout params.
The check cannot run at the start of `onBindView`: an early return leaves `getPackCell()` null
and crashes `PacksAdapter.onViewAttachedToWindow`. The injected code uses `v0`/`v1`, the two
locals in the `.registers 4` / `.ins 2` frame.

## Port notes

### 6.102 → 7.6.1

- **Repository packages moved.** `com.calm.android.core.data.repositories.UserRepository` and
  `ProgramRepository` are now `com.calm.android.data.repository.*`. The 6.x descriptors in the
  upstream patch do not resolve at all in 7.6.1.
- **`SubscriptionRefreshResponse` is gone.** `getValid()Z` now exists only on `Subscription`
  (and on unrelated Compose anchor classes, which the fingerprint excludes by class). The
  upstream patch's second layer was dropped; `refreshSubscription()` parses `Subscription`
  directly.
- **`PackViewHolderFactory.getViewHolder` gained a parameter** — it is now
  `(LayoutInflater, DisplayStyle parentDisplayStyle, DisplayStyle displayStyle, Function3,
  Function1)`, and it returns `PackCellViewHolder<? extends PackCellViewModel>`. The factory
  no longer holds a `userRepository` field; it holds a `PackCellDependenciesBundle` and the
  subscription comes from `bundle.getUserRepository()`.
- **The generated bindings moved** from `com.calm.android.packs.databinding` to
  `com.calm.android.packs.impl.databinding`, so the blank binding is
  `PackCellBlankBinding` in the `impl` package.
- **The upsell hook ended up on `BannerPromoViewHolder.onBindView`, not the factory.** The
  obvious factory injection is a trap:
  - 7.6.1's packed-switch jumps directly to `new-instance BannerPromoViewHolder`, so
    instructions inserted before the allocation are skipped and the card stays unchanged.
  - Returning early from `onBindView` leaves `getPackCell()` null; `PacksAdapter` reads it in
    `onViewAttachedToWindow` and NPEs.
  - The final hook runs after the original bind, matches the cell's `PackItem` URL
    (`calm://upsell?context=special_offer`), sets the item view `GONE`, and installs a
    zero-height `LayoutParams`. The layout params can be null at bind time.
  - `const/4` cannot encode 8 (`View.GONE`); use `const/16`, or the assembler drops the write
    and the verifier rejects `setVisibility`.
- **`UpsellManager.tryPresentUpsell` is not the right gate for this card.**
  `ModalActivity.addUpsellFragment` renders a template directly when
  `ScreenBundle.Upsell.getRedirectedFrom() != null`, before it calls the manager. A
  `tryPresentUpsell` → `AlreadySubscribed` hook was implemented and tested; it compiled and the
  method was patched, but the card still opened the paywall through the direct path, so it was
  reverted. Hiding the BannerPromo cell at bind time is the working approach.

### Re-resolving for a future build

Start with `python3 tools/verify_fingerprints.py <apk>`; the `Calm` rows pin the class/method
signatures. If `BannerPromoViewHolder.onBindView` moves again, re-check `.registers`/`.ins`
and whether `getPackCell()` is populated before the check. If `Subscription` is replaced by a
different entitlement model, start from `Subscription.getValid()` callers (`grep` the
decompiled tree for `getValid()`), not from the class name.

## Known issues and limits

- **Client-side only.** Every change is local. Server-side entitlement checks, signed media
  URLs or account flags are untouched; if the server refuses a stream, no local patch changes
  that.
- **Sign-in is still required for the normal app experience.** 7.6.1's onboarding ends at an
  account wall ("Create a free account to continue"); "Explore the app" on the recommendation
  screen reaches the home feed without an account, but most playback and profile surfaces
  expect a signed-in user. The patch does not create accounts or bypass authentication.
- **`ActionData.Builder.resolveLockedContent()` is not itself patched.** Forcing
  `PackItem.isUnlocked()` and `UserRepository.isSubscribed()` makes the builder compute
  `isLocked=false` on the normal pack-item paths, and
  `isFreeAccessSessionLocked()` now returns false for guide taps. A path that passes an
  explicit `isLocked=true` (for example an upsell card's own route) can still rewrite its
  screen to `Screen.Upsell`; that is the intended upsell behaviour, not a content lock.
- **`ActionData.isLocked` is a field getter.** The patch changes the getter; the constructor
  still stores the builder's value. Do not expect the field itself to read false in a
  debugger.
- **The upsell hide is URL-based.** It matches `BannerPromo` cells whose `PackItem` URL starts
  with `calm://upsell`. If the server changes the scheme/context or ships a different display
  style, the card can reappear. `PackItem.getUpsellLocationName()` is null on the Special Offer
  and `PackItem.getType()` is `Url` for both it and the Bedtime Reminder, so neither is a usable
  discriminator.
- **Daily Move video is server-side.** Tapping it opens `VideoPlayerActivity`, which requests
  `https://content.calm.com/m3u8/calm/…/1686164049729.m3u8` and receives **HTTP 401**; the
  player stays at `00:00 / 00:00`. A local subscription override cannot fix a CDN/entitlement
  refusal.

## First-run onboarding

Cold start lands on `OnboardingActivity` — a personalisation/recommendation flow that ends at
an account wall (**"Create a free account to continue"**). An account is not needed to reach
the app: choose **Explore the app** on the recommendation screen and the flow continues into
`MainActivity`, where Home, Sleep and Discover all render their feeds.

The verification record used the signed-in path: with a free account signed in, cold start goes
Splash → `MainActivity`. Sign-in is what the account wall gates; the premium patch does not and
cannot change it.

FILL: the screens and button labels between cold start and the **Explore the app** choice were
not recorded step by step on 7.6.1. The next clean install should pin the screen titles and the
tap order here.

## Verification

Build and apply (2026-12-02):

```text
./gradlew :patches:buildAndroid
morphe patch --patches patches/build/libs/patches-1.16.0-dev.1.mpp \
  --exclusive -e "Unlock Premium" --validate ...
```

- Morphe Desktop 2.5.0 / patcher 2.6.0, bundle `1.16.0-dev.1` (development build).
- Input: `.tmp/calm/7.6.1/in/com.calm.android_7.6.1-4120485_1arch_2dpi_…_apkmirror.com.apkm`
  (APKM, arm64-v8a, 480/640 dpi).
- Result: `success: true`, `appliedPatches: ["Unlock Premium"]`, 0 failed, 6 classes made
  mutable. `--validate` passed for all eight fingerprints.
- Output signer: `CN=Morphe`, certificate SHA-256
  `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a` (the project key).
- Installed on `emulator-5554` (Android 16 / API 36, `sdk_gphone64_x86_64`; the image exposes
  `arm64-v8a` in `ro.product.cpu.abilist`, so the arm64 APK runs).
- Cold start reached `OnboardingActivity`; the free "Explore the app" path reached
  `MainActivity` with no fatal exception.
- Static: `dexdump` of the patched `classes11.dex` confirms `getValid`/`isSubscribed`/
  `getHasValidSubscription`/`isUnlocked` return 1, `isGuideInFreeAccessLimit`/`isLocked`
  return 0, `isFreeAccessSessionLocked` emits `Single.just(false)`, and
  `BannerPromoViewHolder.onBindView` contains the `calm://upsell` check and the zero-height
  collapse.
- Signed-in run (the account's real plan is an expired 2018 gift subscription):
  - Cold start after login: Splash → `MainActivity`, login persisted, no fatal exception or
    `VerifyError` in `logcat`.
  - Home, Sleep and Discover: the “Special Offer” upsell card is gone from all three feeds.
    The home feed jumps from the weekday strip straight to “Popular on Calm”; Discover shows
    search, the “Shift by Calm” content promo and Today's Dailies; Sleep still shows the
    subscriber-only “Set a Bedtime Reminder” card, so the hide is content-aware.
  - `A Christmas Carol` (premium sleep story): opens and plays in the full player
    (`1:45 / 29:42`), with no lock, paywall, or in-player free-access banner.
  - `Daily Calm` (guide/session): opens and plays (`0:49 / 10:20`), with no lock or upsell.
  - The subscriber-only “Set a Bedtime Reminder” `BannerPromo` is present on the Sleep tab,
    which independently confirms `UserRepository.isSubscribed()` is returning true.
  - `Daily Move`: opens `VideoPlayerActivity`; ExoPlayer requests the `content.calm.com` m3u8
    and gets HTTP 401, leaving the player at `00:00 / 00:00`. This is the server-side limit
    documented above, not a local gate.

Not exercised: the three-session free-access counter (would need three completed sessions),
purchase/restore and manage-subscription mutations, family/B2B plans, Daily Move playback
(server 401), and TV/wear layouts.
