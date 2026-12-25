# Calm

Calm's Android client, `com.calm.android`. This bundle supports **7.8**
(versionCode `4120490`), tested from the APKPure arm64 XAPK (`com.calm.android.apk` +
`config.arm64_v8a` + `config.xxxhdpi` splits); the app declares `minSdkVersion 29` and
targets SDK 36. In the stock APK the patched code lives in `classes.dex` (subscription,
repositories, pack models) and `classes2.dex` (pack holders).

Sources: `patches/src/main/kotlin/dev/hyzor/patches/calm/`.

## How the app decides premium

### One subscription object

`com.calm.android.data.subscription.Subscription` is the entitlement model. It is a Gson
model with a `valid: Boolean` field, and `getValid()` is the single boolean every premium
consumer reads — the player, home tabs, upsell screens, billing refresh, analytics and the
account-deletion flow.

7.8 renamed the repository that owns the cached copy to the obfuscated `Lt5g;` (the
`"UserRepository"` log tag is still in the class):

- `u()` is the cached `Subscription` getter: lazily loads it from Hawk under the
  `"subscription"` key into the volatile `j` field.
- `F(Subscription, boolean)` is the former `saveSubscription(...)`: writes Hawk back and
  posts `UserChangedEvent` through `C(User, Subscription)`.
- `B()` is the former `isSubscribed()`: a one-line `u().getValid()` delegation. Pack
  cells (`PackCellDependenciesBundle.getUserRepository()` now returns `Lt5g;`), the player
  and the free-access gate all read it.
- `A()` is a trial-eligibility composite — true when the user has never had a free trial,
  has no valid subscription, is not in a billing retry and has no purchase history — so it
  is a trial-eligibility gate, not a `getHasValidSubscription()` delegation. Forcing
  `getValid()` already flips it.

6.102 also had a separate `com.calm.android.api.SubscriptionRefreshResponse` DTO with its own
`getValid()`; 7.6.1 deleted it and refreshes through the same `Subscription` model. Patching
`Subscription.getValid()` therefore covers the refresh path as well.

`PresentedExperience` (`B2B`/`D2C`) is a routing/experience marker derived from the
subscription type, not an entitlement gate.

### Free-access sessions

`Lttb;` is the 7.8 `ProgramRepository` successor (its `"ProgramRepository"` log tag
survived and `PackCellDependenciesBundle.getProgramRepository()` returns it). Its `I(Guide)`
is the former `isGuideInFreeAccessLimit(Guide)`: it returns true only for a free, non-timer
guide that has not overridden the limit and when `m.B()` (its `Lt5g;` field) is false.

7.6.1's second gate, `isFreeAccessSessionLocked(String, boolean)` returning
`Single<Boolean>`, no longer exists as one method. The player view model (`Lamd;`) owns that
flow: after the usual player setup it calls `D0.I(guide)` (its `Lttb;` field) and passes the
result to `G(Z)`; `G(false)` hides the in-player banner, and `G(true)` recounts completed
sessions for the guide (progress 1, or duration ≥ 60 for soundscapes/timers) and shows the
"free content access" banner while the count is ≤ 2. Forcing `I(Guide)` to false therefore
stops both the banner and the session lock, which is why this patch needs one hook fewer
than 7.6.1.

### Pack/feed cards

The home feed is server-driven. Each `PackItem` carries a server-set `unlocked` flag
(`PackItem.isUnlocked()`), and the pack-cell view model base (`Ldka;`) computes
`c = packCell.isUnlocked() || bundle.getUserRepository().B()` at construction.

`ActionData.Builder` copies the lock into `ActionData`, whose `build()` rewrites a locked
tap's screen to the upsell.

The premium upsell cards ("Special Offer", and the "Unlock everything with Calm Premium"
variant the upstream patch targeted) are `PackCell.DisplayStyle.BannerPromo` cells. In 7.8
the factory successor `Lg44;` switches on the display-style ordinal map; case 10 inflates
`pack_cell_banner_promo` and constructs `Ljt0;`, the `BannerPromoViewHolder` successor.
`Ljt0;->x(PackCell)` (the former `onBindView`) creates the `Lit0;` cell view model
(`Ldka;` subclass), installs it through `Laka;->y(Ldka;)V` into `Laka;->R0`, binds the
generated `Lija;`/`Ljja;` view binding, and sets the click listener. `Laka;` is the
`PackCellViewHolder` successor; it extends `Lec8;` and bottoms out at `Lpac;`, the bundled
ViewHolder copy whose `d` field is the item view.

The distinguishing field is the cell's `PackItem` URL: the upsell cards use
`calm://upsell?context=special_offer`, while the subscriber-only "Set a Bedtime Reminder" is
also a `BannerPromo` but uses a `Deeplink.BedtimeReminder` URI. `PackItem.getUpsellLocationName()`
is null on the Special Offer and `PackItem.getType()` is `Url` for both, so the URL is the only
reliable discriminator found in 7.6.1, and it still discriminates in 7.8 (the Bedtime
Reminder card renders while the Special Offer does not; see Verification).

## What the patch changes

`Unlock Premium` (`calm/premium/CalmPremiumPatch.kt`):

| # | Class | Method | Effect |
|---|---|---|---|
| 1 | `Subscription` | `getValid()Z` | returns `true`; root entitlement flag |
| 2 | `Lt5g;` (UserRepository successor) | `B()Z` | returns `true` |
| 3 | `Lttb;` (ProgramRepository successor) | `I(Guide)Z` | returns `false`; free-access limit and session lock gate |
| 4 | `Ljt0;` (BannerPromoViewHolder successor) | `x(PackCell)V` | if the cell's `PackItem` URL starts with `calm://upsell`, hides the row and collapses it to zero height; the Bedtime Reminder stays visible |
| 5 | `PackItem` | `isUnlocked()Z` | returns `true` |
| 6 | `ActionData` | `isLocked()Z` | returns `false` |

Layer 4 runs after the original bind (so the holder's current view model is installed),
reads the cell from that view model (`Laka;->R0`, whose `a` field is the `PackCell`), checks
the `PackItem` URL, then sets the item view (`Lpac;->d`) `GONE` and gives it a zero-height
layout params. The check cannot run at the start of `x`: an early return leaves the view
model unset, and the adapter reads it when the row attaches. The bind method's tail holds a
monitor/catchall block *after* its `return-void` in code order, so the patch finds the
single `RETURN_VOID` by opcode instead of counting from the end of the instruction list. The
injected code uses `v0`/`v1`, two of the four locals in the `.locals 4` frame; the `PackCell`
parameter register is dead by the tail (overwritten with the binding view), which is why the
cell comes from the view model.

## Port notes

### 7.7.2 → 7.8

- **Both repositories were R8-renamed again.** `Lz3f;` → `Lt5g;` is still the
  `"UserRepository"` class: identical bodies (`u()` reads Hawk `"subscription"`, `B()` is
  `u().getValid()`, `A()` is the trial-eligibility composite) and
  `PackCellDependenciesBundle.getUserRepository()` returns it. `Lsza;` → `Lttb;` is the
  `"ProgramRepository"` class; `I(Guide)` has the same program/override/free/timer/`B()`
  body against its `m:Lt5g;` field, and `PackCellDependenciesBundle.getProgramRepository()`
  returns it. The player view model that owns the session recount is `Lamd;` (`D0:Lttb;`,
  calls `I(guide)` then `G(Z)`). Re-derive both from the log tags and the bundle's return
  types when they move again.
- **The pack holder chain was renamed again and the bind method changed name.** Factory
  `Lmt3;` → `Lg44;`; BannerPromo holder `Lzp0;` → `Ljt0;` with `onBindView`'s successor now
  `x(PackCell)` (was `w`); cell view model installer `Lit9;->x(Lkt9;)V` →
  `Laka;->y(Ldka;)V` storing into `Laka;->R0`; cell view model base `Lkt9;` → `Ldka;` (its
  `a` field is still the `PackCell`); item view `Lhfb;->d` → `Lpac;->d` (inherited through
  `Ljt0` → `Laka` → `Lec8` → `Lpac`). The bind still has `.locals 4` and a single normal
  `RETURN_VOID` with the monitor/catchall after it, so the opcode search and the
  `calm://upsell` hide need only the new field descriptors.
- **The tested container is an XAPK, not an APKM.** APKMirror returned HTTP 403 to the
  update checker, and the APKPure 7.8 download is an XAPK (`com.calm.android.apk` +
  `config.arm64_v8a.apk` + `config.xxxhdpi.apk`). `Compatibility.apkFileType` is now
  `ApkFileType.XAPK`; target is `7.8` / versionCode `4120490`, `minSdk = 29` (the manifest
  still reads 29 while targetSdk is 36).
- **Onboarding changed.** A clean 7.8 install now goes from the personalisation questions
  straight to the account wall; there was no "Explore the app" option on the question or
  account screens in this round. See First-run onboarding.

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
  `com.calm.android.packs.impl`, so the blank binding is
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
`isFreeAccessLimitOverridden()` check), not from the class names; `PackCellDependenciesBundle`'s
`getUserRepository()` / `getProgramRepository()` return types are the quickest check. If the
BannerPromo bind moves again, follow the `pack_cell_banner_promo` layout inflation in the
factory to its holder class, re-check `.locals`/`.ins` and whether the cell view model is
installed before the check. If `Subscription` is replaced by a different entitlement model,
start from `Subscription.getValid()` callers (`grep` the decompiled tree for `getValid()`), not
from the class name.

## Known issues and limits

- **Client-side only.** Every change is local. Server-side entitlement checks, signed media
  URLs or account flags are untouched; if the server refuses a stream, no local patch changes
  that.
- **Sign-in is required for the normal app experience.** 7.8's onboarding ends at an account
  wall ("Create a free account to continue"); no "Explore the app" path was present in the
  7.8 round. The patch does not create accounts or bypass authentication.
- **`ActionData.Builder.resolveLockedContent()` is not itself patched.** Forcing
  `PackItem.isUnlocked()` and `Lt5g;->B()` makes the builder compute
  `isLocked=false` on the normal pack-item paths, and `Lttb;->I(Guide)` now returns false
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
  refusal. (Recorded on 7.6.1; the 7.7.2 and 7.8 rounds did not re-exercise it — the video
  path is untouched by the patch.)

## First-run onboarding

Cold start on a clean 7.8 install shows the notification permission prompt ("Allow Calm to
send you notifications?" — Allow / Don't allow), then the personalisation flow:

1. "What brings you to Calm?" — Reduce Stress / Improve Performance / Better Sleep / Increase
   Happiness / Develop Gratitude / Reduce Anxiety / Build Self Esteem; **Continue**.
2. "How often do you have trouble sleeping?" — Occasionally / Frequently / Every night /
   **Skip for now**.
3. Account wall: "Create a free account to continue" — Continue with Email / Facebook / Apple /
   Google and "Have an account? Log in". No "Explore the app" option appeared on the 7.8
   questions or account wall. The operator signs in on the device; the app then opens
   `MainActivity` (Home).

First opening of the Sleep tab presents a "Sleep Playlists" bottom sheet ("Listen Now" /
"Maybe later"); BACK dismisses it and shows the Sleep feed with the "Set a Bedtime Reminder"
card at the top. Sign-in is what the account wall gates; the premium patch does not and cannot
change it.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, *Unlock Premium* depends on it.
Checked statically on 7.8 (2026-12-24): the default patch set applies with `--validate` and the
stock SHA-1 is in the patched DEX. Whether this app's API key is restricted, and push delivery
itself, were not tested.

## Verification

### 7.8 (2026-12-23)

```text
python3 tools/verify_fingerprints.py .tmp/calm/7.8/in/calm-relaxation-app-7-8.xapk
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :patches:buildAndroid
morphe patch --patches patches/build/libs/patches-1.23.0.mpp \
  --exclusive -e "Unlock Premium" --validate ...
```

- `verify_fingerprints.py`: all six Calm rows resolve on the stock 7.8 XAPK.
- Morphe Desktop/CLI v2.8.0, local bundle `patches-1.23.0.mpp` (Patcher-Version 2.9.0).
- Input: `.tmp/calm/7.8/in/calm-relaxation-app-7-8.xapk` (APKPure XAPK,
  `com.calm.android.apk` + `config.arm64_v8a.apk` + `config.xxxhdpi.apk`, versionCode
  `4120490`, minSdk 29, targetSdk 36; APKMirror gave HTTP 403 to the update checker).
- Result: `success: true`, `appliedPatches: ["Unlock Premium"]`, 0 failed, `Changed 6 of
  23489 classes to mutable`, no `minSdk` ERROR. `--validate` passed for all six
  fingerprints.
- Output signer: certificate SHA-256
  `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a` (the project key).
- Installed with `adb install` on the physical **Pixel 9** (`tokay`, Android 17 / API 37,
  serial `48050DLAQ007ZS`; clean install — Calm was not installed before). App left
  installed, with data, after the round.
- Cold start / onboarding: notification permission prompt denied; "What brings you to Calm?"
  → Better Sleep → Continue; "How often do you have trouble sleeping?" → Skip for now; account
  wall "Create a free account to continue". Operator signed in on the phone; app opened
  `MainActivity`. No fatal exception or `VerifyError` in `logcat`.
- Home: the weekday strip goes straight to “Popular on Calm” — no “Special Offer” card; after
  scrolling the feed shows Shift Your State, Recently Played and Your Favorites, with no
  upsell.
- Sleep: the subscriber-only “Set a Bedtime Reminder” `BannerPromo` card **is** present at
  the top (so `UserRepository.isSubscribed()`/`getValid()` is true), with no Special Offer
  card; Featured fills the rest of the feed (`screenshots/08-sleep-tab.png`).
- Discover: search, the “Today's Dailies” row (Today's Calm Puzzle, Daily Calm “Confidence”)
  and Top Sleep Stories This Week render; no Special Offer card.
- `Wonder` (premium sleep story, Matthew McConaughey): opened directly into the full player
  from Sleep → Recently Played and played (`0:03 / 29:08`), no lock, paywall or in-player
  banner (`screenshots/10-wonder-open.png`; controls auto-hid in `11-wonder-playing.png`).
- `Daily Calm` ("Confidence", guide/session): opened from Discover and played
  (`0:04 / 10:10`, then `0:24 / 10:10`) with no lock and no free-access banner
  (`screenshots/15-daily-calm.png`, `16-daily-calm-playing.png`) — the `Lttb;->I(Guide)` path.
- Static: `apktool` smali dump of the patched APK confirms `Subscription.getValid`,
  `Lt5g;->B` and `PackItem.isUnlocked` return 1, `Lttb;->I` and `ActionData.isLocked` return
  0, and `Ljt0;->x` contains the `calm://upsell` check reading `Laka;->R0` → `Ldka;->a`
  (`PackCell`) and hiding `Lpac;->d` before its single `return-void`, with the
  monitor/catchall intact.
- Media: playback volume was kept low (5/25) on the phone; playback was paused and the app
  left signed in on the phone afterwards.

Not exercised: the three-session counter end to end (the gate is forced false, so the count
never runs), Daily Move playback (server-side 401 path, unchanged and not re-checked),
purchase/restore and manage-subscription mutations, family/B2B plans, and TV/wear/tablet
layouts.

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
