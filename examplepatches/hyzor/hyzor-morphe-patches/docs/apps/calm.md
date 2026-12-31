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

The refresh path uses the same `Subscription` model, so patching `getValid()` covers it too.

`PresentedExperience` (`B2B`/`D2C`) is a routing/experience marker derived from the
subscription type, not an entitlement gate.

### Free-access sessions

`Lttb;` is the 7.8 `ProgramRepository` successor (its `"ProgramRepository"` log tag
survived and `PackCellDependenciesBundle.getProgramRepository()` returns it). Its `I(Guide)`
is the former `isGuideInFreeAccessLimit(Guide)`: it returns true only for a free, non-timer
guide that has not overridden the limit and when `m.B()` (its `Lt5g;` field) is false.

The player view model (`Lamd;`) owns the session lock: it calls `D0.I(guide)` (its `Lttb;` field) and passes
the result to `G(Z)`. `G(false)` hides the in-player banner; `G(true)` recounts completed sessions for the
guide (progress 1, or duration ≥ 60 for soundscapes/timers) and shows the "free content access" banner while
the count is ≤ 2. Forcing `I(Guide)` to false therefore stops both the banner and the lock.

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
`calm://upsell?context=special_offer`, while the subscriber-only "Set a Bedtime Reminder" is also a
`BannerPromo` but uses a `Deeplink.BedtimeReminder` URI. `PackItem.getUpsellLocationName()` is null on the
Special Offer and `PackItem.getType()` is `Url` for both, so neither can tell them apart.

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

- **R8 renames the repositories and the pack-holder chain with every release; their bodies survive.** Since
  7.7.2 even the class names are gone, so the fingerprints anchor on bodies. To find them again:
  - The `"UserRepository"` / `"ProgramRepository"` log tags, or the return types of
    `PackCellDependenciesBundle.getUserRepository()` / `getProgramRepository()`.
  - The BannerPromo holder: follow the `pack_cell_banner_promo` layout inflation in the factory. Re-check
    `.locals`/`.ins`, and that the cell view model is installed before the check.
  - If `Subscription` itself is replaced, start from the callers of `getValid()`.
- **Don't hook the factory for the upsell card.** Its packed-switch jumps straight to the `new-instance`, so
  instructions inserted before it are skipped.
- **Don't return early from the bind method.** The adapter reads the view model in `onViewAttachedToWindow`
  and throws a NullPointerException.
- **`const/4` cannot encode 8 (`View.GONE`).** Use `const/16`, or the assembler drops the write and the
  verifier rejects `setVisibility`. The layout params can also be null at bind time.
- **`UpsellManager.tryPresentUpsell` is not the gate for this card.** `ModalActivity.addUpsellFragment`
  renders a template directly when `ScreenBundle.Upsell.getRedirectedFrom() != null`. A hook there was built,
  tested and reverted.
- **`minSdkVersion` is 29, whatever apktool says.** `apktool.yml` reported 27 for 7.7.2, but `aapt2 dump
  badging` and Morphe's merged manifest say 29. Declaring 27 makes Morphe print an `ERROR` line.
- **APKMirror is unusable for Calm.** Every path under its `calm-com/` and `calm-com-inc/`
  developer pages returns a Cloudflare challenge (HTTP 403), so `LISTINGS` has no APKMirror slug;
  the checker and the downloader rely on APKPure, which resolves from the package name.
- **The 7.8 target is an XAPK**, because APKMirror returned HTTP 403 and APKPure ships that format.
  `Compatibility.apkFileType` is `ApkFileType.XAPK`.

## Known issues and limits

- **Client-side only.** Server-side entitlement checks, signed media URLs and account flags are untouched.
- **Sign-in is required.** Onboarding ends at an account wall ("Create a free account to continue"), and the
  patch does not bypass it.
- **`ActionData.Builder.resolveLockedContent()` is not itself patched.** Forcing
  `PackItem.isUnlocked()` and `Lt5g;->B()` makes the builder compute
  `isLocked=false` on the normal pack-item paths, and `Lttb;->I(Guide)` now returns false
  for guide taps. A path that passes an explicit `isLocked=true` (for example an upsell
  card's own route) can still rewrite its screen to `Screen.Upsell`; that is the intended
  upsell behaviour, not a content lock.
- **`ActionData.isLocked` is a field getter.** The patch changes the getter; the constructor
  still stores the builder's value. Do not expect the field itself to read false in a
  debugger.
- **The upsell hide is URL-based.** If the server changes the scheme or ships a different display style, the
  card can reappear.
- **Daily Move video is server-side.** It requests an m3u8 from `content.calm.com` and gets **HTTP 401**, so
  the player stays at `00:00 / 00:00`. Recorded on 7.6.1 and not re-checked since.

## First-run onboarding

Cold start on a clean 7.8 install shows the notification permission prompt ("Allow Calm to
send you notifications?" — Allow / Don't allow), then the personalisation flow:

1. "What brings you to Calm?" — Reduce Stress / Improve Performance / Better Sleep / Increase
   Happiness / Develop Gratitude / Reduce Anxiety / Build Self Esteem; **Continue**.
2. "How often do you have trouble sleeping?" — Occasionally / Frequently / Every night /
   **Skip for now**.
3. Account wall: "Create a free account to continue" — Continue with Email / Facebook / Apple / Google and
   "Have an account? Log in". The operator signs in on the device; the app then opens `MainActivity` (Home).

First opening of the Sleep tab presents a "Sleep Playlists" bottom sheet ("Listen Now" / "Maybe later"); BACK
dismisses it.

## Push registration on a re-signed build

*Unlock Premium* depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). Checked statically on 7.8 (2026-12-24): the stock
SHA-1 is in the patched DEX. Whether the API key is restricted, and push delivery, were not tested.

## Verification

`tools/device_test.py` (2026-12-27, physical Pixel 9, Android 17, 7.8, signed in): every check passes. It covers the
missing upsell cards on Home and Sleep, as far as they show without scrolling, and the subscriber-only **Set a Bedtime
Reminder** card. The unpatched app was not run, because replacing the installed app would erase its data.

7.8, `patches-1.23.0.mpp`, Morphe CLI 2.8.0, applied with `--validate`: 6 of 23,489 classes mutable, no
`ERROR` line, and all six hooks confirmed in the patched APK. Clean install on a physical Pixel 9 (Android 17,
2026-12-23), signed in:

- No fatal exception or `VerifyError`.
- Home, Sleep and Discover show no "Special Offer" card. The subscriber-only "Set a Bedtime Reminder" card is
  present on Sleep, which confirms both the premium state and that the hide is content-aware.
- `Wonder` (premium sleep story) and `Daily Calm` (guide) open and play with no lock, paywall or banner.

Not exercised: the three-session counter (the gate is forced false, so it never runs), Daily Move,
purchase/restore and manage-subscription, family/B2B plans, and TV/wear/tablet layouts.
