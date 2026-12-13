# Calm

Calm's Android client, `com.calm.android`. This bundle supports **7.7.2**
(versionCode `4120489`), tested from the arm64 APKM
(`base.apk` + `arm64-v8a` + `xxhdpi`/`xxxhdpi` splits); the app declares
`minSdkVersion 29`. In the stock APK the patched code lives in `classes.dex`
(subscription, repositories, pack models) and `classes2.dex` (pack holders).

Sources: `patches/src/main/kotlin/dev/hyzor/patches/calm/`.

## How the app decides premium

### One subscription object

`com.calm.android.data.subscription.Subscription` is the entitlement model. It is a Gson
model with a `valid: Boolean` field, and `getValid()` is the single boolean every premium
consumer reads — the player, home tabs, upsell screens, billing refresh, analytics and the
account-deletion flow.

7.7.2 renamed the repository that owns the cached copy to the obfuscated `Lz3f;` (the
`"UserRepository"` log tag is still in the class):

- `u()` is the former `getCurrentSubscription()`: lazily loads the cached `Subscription`
  from Hawk under the `"subscription"` key into the volatile `i` field.
- `F(Subscription, boolean)` is the former `saveSubscription(...)`: writes Hawk back and
  posts `UserChangedEvent` through `C(User, Subscription)`.
- `B()` is the former `isSubscribed()`: a one-line `u().getValid()` delegation. Pack
  cells (`PackCellDependenciesBundle.getUserRepository()` now returns `Lz3f;`), the player
  and the free-access gate all read it.
- `A()` only *looks* like 7.6.1's second helper. It is a composite — true when the user
  has never had a free trial, has no valid subscription, is not in a billing retry and
  has no purchase history — so it is a trial-eligibility gate, not a
  `getHasValidSubscription()` delegation. Forcing `getValid()` already flips it.

6.102 also had a separate `com.calm.android.api.SubscriptionRefreshResponse` DTO with its own
`getValid()`; 7.6.1 deleted it and refreshes through the same `Subscription` model. Patching
`Subscription.getValid()` therefore covers the refresh path as well.

`PresentedExperience` (`B2B`/`D2C`) is a routing/experience marker derived from the
subscription type, not an entitlement gate.

### Free-access sessions

`Lsza;` is the 7.7.2 `ProgramRepository` successor (its `"ProgramRepository"` log tag
survived; it implements only the empty `Ltza;` marker). Its `I(Guide)` is the former
`isGuideInFreeAccessLimit(Guide)`: it returns true only for a free, non-timer guide that
has not overridden the limit and when `l.B()` (its `Lz3f;` field) is false.

7.6.1's second gate, `isFreeAccessSessionLocked(String, boolean)` returning
`Single<Boolean>`, no longer exists as one method. The player view model (`Lcpc;`) now
owns that flow: after the usual player setup it calls `G(x0.I(guide))`; `G(false)` hides
the in-player banner, and `G(true)` recounts completed sessions for the guide (progress 1,
or duration ≥ 60 for soundscapes/timers) and shows the "free content access" banner while
the count is ≤ 2. Forcing `I(Guide)` to false therefore stops both the banner and the
session lock, which is why this patch needs one hook fewer than 7.6.1.

### Pack/feed cards

The home feed is server-driven. Each `PackItem` carries a server-set `unlocked` flag
(`PackItem.isUnlocked()`), and the pack-cell view model base (`Lkt9;`) computes
`c = packCell.isUnlocked() || bundle.getUserRepository().B()` at construction.

`ActionData.Builder` copies the lock into `ActionData`, whose `build()` rewrites a locked
tap's screen to the upsell.

The premium upsell cards ("Special Offer", and the "Unlock everything with Calm Premium" variant
the upstream patch targeted) are `PackCell.DisplayStyle.BannerPromo` cells. In 7.7.2 the
factory successor `Lmt3;` switches on the display-style ordinal map; case 10 inflates
`pack_cell_banner_promo` and constructs `Lzp0;`, the `BannerPromoViewHolder` successor.
`Lzp0;->w(PackCell)` (the former `onBindView`) installs an `Lyp0;` view model through
`Lit9;->x(Lkt9;)V`, binds, and sets the click listener. `Lit9;` is the
`PackCellViewHolder` successor and bottoms out at `Lhfb;`, a bundled ViewHolder copy
whose `d` field is the item view.

The distinguishing field is the cell's `PackItem` URL: the upsell cards use
`calm://upsell?context=special_offer`, while the subscriber-only "Set a Bedtime Reminder" is
also a `BannerPromo` but uses a `Deeplink.BedtimeReminder` URI. `PackItem.getUpsellLocationName()`
is null on the Special Offer and `PackItem.getType()` is `Url` for both, so the URL is the only
reliable discriminator found in 7.6.1, and it still discriminates in 7.7.2 (the Bedtime
Reminder card renders while the Special Offer does not; see Verification).

## What the patch changes

`Unlock Premium` (`calm/premium/CalmPremiumPatch.kt`):

| # | Class | Method | Effect |
|---|---|---|---|
| 1 | `Subscription` | `getValid()Z` | returns `true`; root entitlement flag |
| 2 | `Lz3f;` (UserRepository successor) | `B()Z` | returns `true` |
| 3 | `Lsza;` (ProgramRepository successor) | `I(Guide)Z` | returns `false`; free-access limit and session lock gate |
| 4 | `Lzp0;` (BannerPromoViewHolder successor) | `w(PackCell)V` | if the cell's `PackItem` URL starts with `calm://upsell`, hides the row and collapses it to zero height; the Bedtime Reminder stays visible |
| 5 | `PackItem` | `isUnlocked()Z` | returns `true` |
| 6 | `ActionData` | `isLocked()Z` | returns `false` |

Layer 4 runs after the original bind (so the holder's current view model is installed),
reads the cell from that view model (`Lit9;->L0`, whose `a` field is the `PackCell`),
checks the `PackItem` URL, then sets the item view (`Lhfb;->d`) `GONE` and gives it a
zero-height layout params. The check cannot run at the start of `w`: an early return
leaves the view model unset, and the adapter reads it when the row attaches. The bind
method's tail holds a monitor/catchall block *after* its `return-void` in code order, so
the patch finds the single `RETURN_VOID` by opcode instead of counting from the end of
the instruction list. The injected code uses `v0`/`v1`, two of the four locals in the
`.locals 4` frame; the `PackCell` parameter register is dead by the tail (overwritten
with the binding view), which is why the cell comes from the view model.

## Port notes

### 7.6.1 → 7.7.2

- **Both repositories were R8-renamed.** `com.calm.android.data.repository.UserRepository`
  and `ProgramRepository` are gone as descriptors. Their successors are `Lz3f;` and
  `Lsza;` in `defpackage`: method names are one-letter ids (`u`/`B`, `I`), but the class
  bodies, the Hawk keys and even the `"UserRepository"`/`"ProgramRepository"` log tags
  survived, which is how the successors were identified. The fingerprints therefore
  anchor on bodies (calls to `u()`/`getValid()`, `getProgram()`/
  `isFreeAccessLimitOverridden()`/`B()`), not on the old names. Expect the ids to move
  again on the next release; re-derive them from the log tags and the
  `getUserRepository()` return type (`Lz3f;` in `PackCellDependenciesBundle`).
- **`getHasValidSubscription()` was deleted, `isFreeAccessSessionLocked(String, Z)Single`
  was split.** `Lz3f;` keeps only the one pure delegation (`B()`); `A()` is a
  trial-eligibility composite. The session lock moved into the player view model
  (`Lcpc;->G(Z)` plus a session recount), gated on `Lsza;->I(Guide)` — one hook covers
  both, so the patch drops from eight hooks (7.6.1) to six.
- **The pack holder layer was renamed too.** `PackViewHolderFactory` →
  `Lmt3;` (case 10 still constructs the BannerPromo holder, still behind the packed
  switch — the factory-injection trap from 7.6.1 still applies), `BannerPromoViewHolder`
  → `Lzp0;` with `onBindView` → `w(PackCell)`, `PackCellViewHolder` → `Lit9;` over the
  bundled `Lhfb;` ViewHolder copy (item view is its `d` field, not
  `RecyclerView$ViewHolder.itemView`), cell view models now sit in `Lkt9;` subclasses
  (`Lyp0;` for BannerPromo). The bind method gained a monitor block whose catchall sits
  after the `return-void`, so tail insertion must search by opcode.
- **`minSdkVersion` reads 29, whatever apktool says.** `apktool.yml` reports 27 for
  7.7.2's `base.apk`, but `aapt2 dump badging` on every split (and Morphe's merged
  manifest) say 29. Declaring 27 makes Morphe print an `ERROR` line. Trust aapt2/Morphe.

### 6.102 → 7.6.1

- **Repository packages moved.** `com.calm.android.core.data.repositories.UserRepository` and
  `ProgramRepository` are now `com.calm.android.data.repository.*` (and, in 7.7.2,
  `Lz3f;`/`Lsza;`). The 6.x descriptors in the upstream patch do not resolve at all in 7.6.1.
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
signatures. If the repositories are renamed again, find them from the `UserRepository` /
`ProgramRepository` log tags and bodies (Hawk `"subscription"` load, `getValid()` delegation,
`isFreeAccessLimitOverridden()` check), not from the class names. If the BannerPromo bind
moves again, re-check `.locals`/`.ins` and whether the cell view model is installed before
the check. If `Subscription` is replaced by a different entitlement model, start from
`Subscription.getValid()` callers (`grep` the decompiled tree for `getValid()`), not from
the class name.

## Known issues and limits

- **Client-side only.** Every change is local. Server-side entitlement checks, signed media
  URLs or account flags are untouched; if the server refuses a stream, no local patch changes
  that.
- **Sign-in is still required for the normal app experience.** 7.6.1's onboarding ends at an
  account wall ("Create a free account to continue"); "Explore the app" on the recommendation
  screen reaches the home feed without an account, but most playback and profile surfaces
  expect a signed-in user. The patch does not create accounts or bypass authentication.
- **`ActionData.Builder.resolveLockedContent()` is not itself patched.** Forcing
  `PackItem.isUnlocked()` and `Lz3f;->B()` makes the builder compute
  `isLocked=false` on the normal pack-item paths, and `Lsza;->I(Guide)` now returns false
  for guide taps. A path that passes an explicit `isLocked=true` (for example an upsell
  card's own route) can still rewrite its screen to `Screen.Upsell`; that is the intended
  upsell behaviour, not a content lock.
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
  refusal. (Recorded on 7.6.1; the 7.7.2 round did not re-exercise it — the video path is
  untouched by the patch.)

## First-run onboarding

Cold start lands on `OnboardingActivity` — a personalisation/recommendation flow that ends at
an account wall (**"Create a free account to continue"**). An account is not needed to reach
the app: choose **Explore the app** on the recommendation screen and the flow continues into
`MainActivity`, where Home, Sleep and Discover all render their feeds.

The verification records used the signed-in path: with a free account signed in, cold start goes
Splash → `MainActivity`. Sign-in is what the account wall gates; the premium patch does not and
cannot change it.

FILL: the screens and button labels between cold start and the **Explore the app** choice were
not recorded step by step on 7.6.1, and the 7.7.2 round was an in-place update over the
signed-in 7.6.1 install (cold start went straight to `MainActivity`), so the tap path is
still unrecorded for 7.7.2. The next clean install should pin the screen titles and the
tap order here.

## Verification

### 7.7.2 (2026-12-12)

```text
python3 tools/verify_fingerprints.py .tmp/calm/7.7.2/in/com.calm.android_7.7.2-4120489_….apkm
./gradlew :patches:buildAndroid
morphe patch --patches patches/build/libs/patches-1.22.2.mpp \
  --exclusive -e "Unlock Premium" --validate ...
```

- `verify_fingerprints.py`: all six Calm rows resolve on the stock 7.7.2 APKM.
- Morphe Desktop v2.6.3 / patcher 2.8.2 (CLI-embedded), local bundle `patches-1.22.2.mpp`.
- Input: `.tmp/calm/7.7.2/in/com.calm.android_7.7.2-4120489_1arch_2dpi_…_apkmirror.com.apkm`
  (APKM, arm64-v8a, 480/640 dpi).
- Result: `success: true`, `appliedPatches: ["Unlock Premium"]`, 0 failed, 6 classes made
  mutable, no `minSdk` ERROR (target declares 29; see Port notes). `--validate` passed.
- Output signer: certificate SHA-256
  `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a` (the project key).
- Installed with `adb install -r` over the signed-in 7.6.1 build on `emulator-5554`
  (Android 16 / API 36, `sdk_gphone64_x86_64`; the image exposes `arm64-v8a` in
  `ro.product.cpu.abilist`, so the arm64 APK runs).
- Cold start reached `MainActivity` directly (login persisted across the update); no fatal
  exception or `VerifyError` in `logcat`.
- Home: the weekday strip goes straight to “Popular on Calm” — no “Special Offer” card, also
  after scrolling the feed (Today's Dailies, Recently Played, Your Favorites follow).
- Sleep: the subscriber-only “Set a Bedtime Reminder” `BannerPromo` card **is** present above
  Featured, with no Special Offer card — the hide is URL-discriminating and
  `Lz3f;->B()`/`getValid()` returning true is what surfaces a subscriber-only card.
- Discover: search, the “Shift by Calm” content promo and Today's Dailies render; no
  Special Offer card.
- `Wonder` (premium sleep story, Matthew McConaughey): opens in the full player and plays
  (`0:04 / 29:08`), no lock, paywall or in-player banner.
- `Daily Calm` (“The Race”, guide/session): opens and plays (`0:05 / 10:10`) with no
  free-access banner — the `Lsza;->I(Guide)` path.
- Static: `dexdump` of the patched dex (the six rewritten classes) confirms
  `getValid`/`Lz3f;->B`/`PackItem.isUnlocked` return 1, `Lsza;->I`/`ActionData.isLocked`
  return 0, and `Lzp0;->w` contains the `calm://upsell` check inserted before its single
  `return-void`, after `setOnClickListener`, with the monitor/catchall intact.

Not exercised: clean-install onboarding tap path (in-place update round; see First-run
onboarding), the three-session counter end to end (the gate is forced false, so the count
never runs), Daily Move playback (server-side 401 path, unchanged and not re-checked),
purchase/restore and manage-subscription mutations, family/B2B plans, and TV/wear layouts.

### 7.6.1 (2026-12-02)

Build and apply:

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
