# Snapchat+ entitlement — findings and server-side gate (SnapTweaks 3.22.4, Snapchat 14.33.1.0)

## Conclusion

Snapchat+ entitlement is **server-side-gated** in Snapchat 14.33.1.0. The client-side state hook introduced in SnapTweaks 3.16.0 fires on the real Valdi provider path and flips the local `isSubscribed` value, but an on/off A/B test produced **pixel-identical UI** on the Plus-aware chat-wallpaper preview screen (mean absolute RGB difference `0.0` below the status bar, diff bounding box `None`) and identical accessibility text sets on the Plus management page and wallpaper picker. No usable Snapchat+ feature unlock was observed.

The shipped workaround is **visual only**: a local `Snapchat+` badge on the profile (`Prefs.SNAPCHAT_PLUS_SPOOF`, profile card / native profile row) plus the client state flag (`Prefs.SNAP_PLUS_ENTITLEMENT`, diagnostic, default off). Server-gated Plus content and controls remain locked because the server does not return an entitled account state.

## Decompiled code path (14.33.1.0)

1. `defpackage/pi51.java` (chat-wallpaper category some) builds the Valdi preview context:

   ```java
   si71 si71Var = new si71(
       e3dVar.a(),
       x4a1.d(((dx01) ((ubk) eu30Var.d).get()).a()),
       new m20((INavigator) this.I, 13),
       new s1j0(eu30Var, 24, (CompositeDisposable) this.X));
   ```

   `si71` (`com.snap.modules.chat_wallpapers` context) exposes `isSnapchatPlusObservable: BridgeObservable<Boolean>`.

2. `dx01.a()` produces `ObservableMap(vx01.c, eux0.q0)`; `eux0.apply` case 11 returns the subscribed flag of `x7j0`:

   ```java
   case 11:
       return Boolean.valueOf(((x7j0) obj).b);
   ```

3. `defpackage/x7j0.java` is `PlusSubscriptionState`; its constructor computes field `b` (`subscribed`) from `mw01.a != lw01.a`:

   ```java
   boolean z2 = lw01Var != lw01Var2;
   this.b = z2;
   ```

4. `defpackage/nmg0.java` is the Valdi `SubscriptionInfo(isSubscribed=..., canShowSwipeToNotify=false)` record built in `fpq.m(...)` / `mmg0` for Valdi views; its `isSubscribed` is field `a`.

5. `com/snap/plus/lib/common/ComposerLocalSubscriptionStore.java` holds the subscription state source of truth:

   ```java
   private final BehaviorSubject<SubscriptionInfo> subscriptionSubject = BehaviorSubject.c4();
   ```

   and the constructor subscribes to the upstream subscription observable (`vx01Var.c`) through `ObservableMap(observable, hl8.w0)` and its store update handler. The server response feeds `vx01.c`; the local store merely mirrors it into `BehaviorSubject` consumers.

## What SnapTweaks hooks

`patches/.../hollowify/PlusSpoofPatch.kt` (default-on patch `Snapchat+ state spoof`, applied in 3.22.4 — 12 patches applied, 0 failed):

- `x7j0.<init>(Lmw01;)V` tail → `Hooks.onPlusStateBuilt(state)`; when `Prefs.SNAP_PLUS_ENTITLEMENT` is on, forces field `b = true` and logs once:
  `SnapTweaksPlus: x7j0 PlusSubscriptionState forced subscribed (isSnapchatPlusObservable=true)`
- `nmg0.<init>(Z,I)V` tail → `Hooks.onSubscriptionInfoBuilt(info)`; when enabled, forces field `a = true` and logs once:
  `SnapTweaksPlus: SubscriptionInfo isSubscribed forced true`
- Dex verification of the hook (from the patched APK, classes12.dex):

  ```
  0008: iput-boolean v1, v0, Lnmg0;.a:Z
  000a: invoke-static/range {v0}, Lfr/josselinonduty/snapchat/Hooks;.onSubscriptionInfoBuilt:(Ljava/lang/Object;)V
  000d: return-void
  ```

Runtime switch: **Auto & Score → Snapchat+ state spoof (client)** (`SNAP_PLUS_ENTITLEMENT`, default `false`).

## On-device A/B evidence (SM-S948B R5GL454L0GM)

- **3.16.0** (with toggle on, clean logcat):
  - Navigated own profile → `Snapchat+` page (`Member since 15 October 2026`, `Get Snapchat Platinum`, `Memories storage 0GB of 250GB`, `1 Buddy Passes available`, `Comic Bitmoji`, `Custom app themes`, `Chat wallpapers`, `Snapchat+ badge`) → `Chat wallpapers` → `Finnbar` chat → `Select wallpaper`.
  - Logcat: `12-16 06:29:21.663 26843 26874 I SnapTweaksPlus: x7j0 PlusSubscriptionState forced subscribed (isSnapchatPlusObservable=true)`.
  - Wallpaper picker opened (66 text nodes: Best Friends / Recents / named chats), no FATAL.
- **3.16.0 toggle OFF vs ON comparison** (same navigation):
  - Plus management page text sets: **115 vs 115 nodes, zero diff**.
  - Wallpaper picker after selecting a chat: **85 vs 85 nodes, zero diff**.
  - Log fired only with toggle ON; no `SnapTweaksPlus` line with toggle OFF.
- **3.20.0** (same hook, clean 3.20.0 install):
  - Profile → Snapchat+ → Chat wallpapers → chat preview → **Preview wallpaper** (snowflake wallpaper with Blur / Remix / Confirm).
  - ON vs OFF full screenshots below status bar: **mean abs RGB diff `[0.0, 0.0, 0.0]`, diff bounding box `None`** (see `snapchat-research/analysis/pw.png` for ON and `snapchat-research/analysis/preview_off.png` for OFF).
  - Toggle count verified `31/344 → 32/344` on enable and restored after disable.
- **3.22.4 status:** the dump artifacts and screenshots above remain in `snapchat-research/analysis/`; `analysis/px1.xml`, `po3.xml`, `pwon2.xml`, `pwoff2.xml`, `pw.png`, `preview_off.png`.

## Why the client hook cannot unlock Plus UI

`isSnapchatPlusObservable` is only a presentation flag consumed by the Valdi chat-wallpaper preview context (`si71`); the premium content/eligibility decisions and the authoritative subscription state come from the server response (`vx01.c` → `ComposerLocalSubscriptionStore`). Forcing `x7j0.b` true in the client does not make the server return entitled content or unlock server-checked features. A real Plus unlock would require an account with an active server-issued Snapchat+ entitlement (purchase/subscription state) — not something a client-side flag can fabricate.

## Status of the runtime feature

- `Snapchat+ badge spoof` (visual gold badge on profile/pill) — shipped and live-verified.
- `Snapchat+ state spoof (client)` — shipped as a **diagnostic** pref; verified it fires and changes the local Valdi flag, but **does not unlock any usable Plus feature** in testing. Default off.
- No credential, token, payment or subscription bypass is included.
