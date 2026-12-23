# Ninja VPN (`app.ninjavpn.android`)

Morphe patches for **Ninja VPN** 1.4.8: ad/telemetry removal, manifest debloat,
prompt removal and a favourite-server feature. The app is a custom Android VPN
client (WireGuard + Xray) with Play Billing, AdMob and Google Analytics for Firebase.

## Verified target

- **Package:** `app.ninjavpn.android`
- **Version:** 1.4.8, **versionCode 45**
- **SDK:** minSdk **32**, targetSdk **36**, compileSdk **37**
- **Format:** XAPK (`apkFileType = ApkFileType.APKS`) — base APK
  (10.9 MB) + `config.arm64_v8a` (34.4 MB) + `config.en` / `config.zh` /
  `config.hdpi`; 45.4 MB total.
- **Native ABIs:** **arm64-v8a only** (`config.arm64_v8a` carries every `.so`;
  the base APK has none). Pinned as `SupportedAbi.ARM64_V8A to 45`.
- **Base-APK signer (Play app signing, v3):**
  `55be01db516cc19f5dc37163f9908216e1a3b2186e5e2df1c2f6bc72ee571bc2`
  (`CN=Android, OU=Android, O=Google Inc.`). The ABI/locale/density splits use
  the same certificate.
- **DEX:** two files in the base APK, 9,705 + 797 = **10,502 classes** (R8).

The compatibility entry is `NINJAVPN_COMPATIBILITY` in
`patches/src/main/kotlin/app/template/patches/shared/Constants.kt`.

## Stack and architecture

- **UI:** Java/AndroidX (`RecyclerView`, View/DataBinding, AppCompat), Kotlin
  stdlib, Lottie. Single launcher activity `app.ninjavpn.android.app.Dashboard`.
- **VPN engine:** the app's own `VpnService` `app.ninjavpn.android.vpn.VPN`
  (separate `:VPN` process) driving
  - the **WireGuard Go backend** (`com.wireguard.android.backend.GoBackend`,
    `libwg-go.so` + `libwg.so`), and
  - **Xray-core** through gomobile (`libgojni.so`, 30 MB; `libv2ray`,
    `go/libv2ray`; Xray + sing-shadowsocks symbols), with Netty for the
    stealth transport.
  Protocols exposed by the app: `AUTOMATIC`, `WIREGUARD`, `STEALTH`
  (`app.ninjavpn.android.vpn.enums.Protocol`).
- **Edge/control protocol:** the VPN finds an edge at
  `ipv4.ninjavpn.net` / `ipv6.ninjavpn.net` (`Li3;`), derives a session key
  with ECDH `secp256r1` and `Ldt2;->d(sharedSecret, D, G)` (`Lw64;`), and sends AES-GCM request
  envelopes to endpoints named `manifest`, `protect` and `event`.
  - `manifest` returns `datacenters` (`country`, `latency.pref/real`,
    `premium`, `expensive`), a `policy` document and `signals`.
  - `protect` exchanges a Play Integrity token for a server ticket.
  - `event` receives the app's own diagnostics.
- **Local state:** an encrypted SQLite store (`Lnj;` over
  `SQLiteOpenHelper`, key material from `Lv31;` / AndroidKeyStore).
- **Backend identity:** Firebase project `ninja-vpn-android`, storage bucket
  `ninja-vpn-android.firebasestorage.app`.

## Patches

All eight are default-on and target **1.4.8 / versionCode 45 / arm64-v8a** only.

| Patch | Category | What it does |
|---|---|---|
| **Subscription UI only (cosmetic)** | Cosmetic | Shows the local Subscription/Active UI state: `Le6.g()` (`isPremium`, purchase token present) → true, `Premium$Mode.get(Purchase)` → `PREMIUM`, and the `h.f()` upgrade gate → false. Adapted from the community `rushiranpise/morphe-patches` 1.4.7 pattern to the 1.4.8 R8 renames. Does not unlock a paid subscription: purchase tokens, paid datacenters and the Play Integrity `protect` exchange stay server-side. |
| **Remove ads** | Ads | Forces the ad-gate predicate `m11.a()` false and the `Toggle.ADMOB` result in `d3.b()` false, disables the five AdMob manifest components and removes the AD_ID / AdServices permissions and ad meta-data. |
| **Disable trackers** | Trackers | Forces Firebase measurement off (`d03.a()` passes `false`), no-ops the app's own event upload `vj.e(...)`, disables measurement + DataTransport components, applies the documented Firebase opt-out flags and removes the install-referrer permission. |
| **Debloat manifest** | Debloat | Disables the unused WorkManager services/receivers, the diagnostics receiver and `androidx.room.MultiInstanceInvalidationService`. |
| **Disable prompts** | Privacy | Skips the first-run consent view, the Play install-referrer read and the rating sheet by forcing the booleans the app branches on. |
| **Morphe settings** | Settings | Adds a native-styled `Morphe settings` row at the top of Ninja VPN's own settings bottom sheet (`SheetSettings.onViewCreated` → `NinjaSettingsEntry`) and the launcher long-press shortcut, opening `NinjaSettingsActivity`. No FAB is used on Ninja because the native sheet row is the primary entry. |
| **Server favourites & hidden** | Features | Adds star/hide buttons to every native server row, pins favourite servers in saved order and removes hidden servers from the rendered list. Managed from Morphe settings (feature switch, favourites, hidden servers, restore). Only filters/reorders the list. |
| **Hide Pro servers** | Features | Removes servers whose edge manifest entry is `premium=true` (`Country.G`) from the native list. Controlled by the default-on "Hide Pro servers" Morphe switch. Display filter only: it never grants Pro server access. |

## Subscription UI (cosmetic only)

**`Subscription UI only (cosmetic)` shows the local Subscription/Active state, matching
the community `rushiranpise/morphe-patches` approach for 1.4.7. It does not unlock a
paid subscription: the Ninja edge still receives the purchase token and owns the
paid-datacenter flags.**

How the community patch works and how 1.4.8 maps:

- **A — isPremium:** 1.4.7 `Lapp/ninjavpn/android/app/core/c;->f()Z` returns true
  when the premium order-id string is non-null. In 1.4.8 the R8-merged class is
  `Le6;->g()Z` (`C != null`; `Dashboard.y()` sets `h.r = Premium$Mode.PREMIUM`
  when true), and the patch forces it to return true.
- **B — billing mode:** `Lapp/ninjavpn/android/app/revenue/subscription/Premium$Mode;->get(Ltw0;)`
  maps `purchaseState`; unchanged in 1.4.8, the patch returns `PREMIUM`.
- **C — upgrade gate:** 1.4.7 `Lapp/ninjavpn/android/app/k0;->a(Lk0;)Z` opens the
  upgrade sheet when the state is not premium. In 1.4.8 that gate is
  `Lapp/ninjavpn/android/app/h;->f()Z` (it opens `SheetUpgrade`), and the patch
  forces it to return false.

Evidence (1.4.8):

- The only product referenced is the subscription `"premium"` (every purchase-list
  scan compares against that literal, e.g. `Le6;->i(List)` and `Lid;`; `SheetUpgrade`,
  Play Billing **9.1.0**; `com.android.vending.BILLING` is declared).
- `Premium$Mode.get(Purchase)` maps `purchaseState` 1 → `PREMIUM`, 4 → `PENDING`,
  else `UNKNOWN`.
- The purchase token is persisted in the encrypted config store under
  `Config$Tag.PREMIUM` (`Le6;->i(List)`), and `Le6;->g()Z` is literally
  `C != null`. `Dashboard.y()` sets `h.r = PREMIUM` from that check.
- Client-side gates read it: the rewarded ad before connect (`Lh;->a`), the
  premium-server filter (`Lol0;->d`), the subscription row in `SheetSettings`,
  and the session-hours display.
- **The edge also receives it.** `Lw64;->g(...)` puts
  `Objects.toString(e6.C, "none")` into the request as **`premium`**, together
  with `hard` (android_id-derived UUID), `soft` (install UUID), `apksign`
  (signature UUID), `protect` (Play Integrity ticket) and the device model.
- The `manifest` response marks each datacenter `premium`; the app uses that flag
  for the crown/upgrade sheet and for best-server selection. There is a
  server-issued `protect` ticket backed by Play Integrity.

Forcing the client state cannot create a valid purchase token or a server-side
entitlement; the paid datacenter list and the `protect` exchange remain
authoritative. Removing the ad gate (in **Remove ads**) and the prompts is real
client-side value, while **Subscription UI only (cosmetic)** changes only the local
subscription display and upgrade-sheet state.

## Ads

- AdMob application id `ca-app-pub-1492605840403052~9336335515`, one **rewarded**
  unit `ca-app-pub-1492605840403052/9382968948` for `AdConfig$AdArea.CONNECT`
  (`AdConfig$AdType.REWARDED`).
- `Lm11;->a()Z` decides whether the connect flow asks for an ad first (it reads
  `Config$Tag.REWARDS` timestamps); `Ld3;->b()V` preloads when
  `Toggle.ADMOB.enable()`; `Lm40;` / `Lf11;` show the rewarded ad and connect on
  reward.
- The **Remove ads** patch removes the gate and preload, disables `AdActivity`,
  `OutOfContextTestingActivity`, `NotificationHandlerActivity`, `AdService` and
  `MobileAdsInitProvider`, and strips the advertising permissions/meta-data.

## Telemetry and attribution

Present in 1.4.8: **Google Analytics for Firebase** (measurement +
DataTransport + Install Referrer), used by `Dashboard` (`FirebaseAnalytics
.getInstance`, `setMeasurementEnabled(true)`) and the purchase event in `Lej;`.
The app also has its own event uploader `Lvj;->e(String, String, HashMap)` which
queues events locally and posts them to the Ninja edge (`event`); it carries
crash reports, connect reports and render timings.

Not present: Adjust, AppsFlyer, Facebook, Sentry, Amplitude, PostHog, Mixpanel,
Segment, CleverTap, Braze or Crashlytics.

**Disable trackers** forces Firebase measurement off, no-ops `vj.e`, disables
the measurement/DataTransport components, writes the opt-out flags
(`firebase_analytics_collection_enabled=false`,
`…_deactivated=true`, `firebase_data_collection_default_enabled=false`,
`google_analytics_adid_collection_enabled=false`,
`google_analytics_default_allow_ad_personalization_signals=false`,
`google_analytics_automatic_screen_reporting_enabled=false`) and removes the
install-referrer permission. Firebase core stays initialized so the app's
`FirebaseAnalytics.getInstance()` does not throw.

## Manifest, permissions and exported surface

Declared permissions in the stock 1.4.8 manifest (14):

`INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`,
`FOREGROUND_SERVICE_SYSTEM_EXEMPTED`, `QUERY_ALL_PACKAGES`,
`com.google.android.gms.permission.AD_ID`, `ACCESS_ADSERVICES_AD_ID`,
`ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`,
`com.android.vending.BILLING`, `WAKE_LOCK`,
`com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`,
`app.ninjavpn.android.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.

After the ad + tracker patches, AD_ID, the three AdServices permissions and the
install-referrer permission are gone. `QUERY_ALL_PACKAGES` is **kept**: split
tunneling enumerates installed apps (`getInstalledApplications`) and the feature
breaks without it. Billing, notifications, the VPN foreground service and wake
lock are kept.

Stock exported components:

- `app.ninjavpn.android.app.Dashboard` — launcher activity (intended).
- `androidx.work.impl.background.systemjob.SystemJobService` — exported,
  protected by `BIND_JOB_SERVICE` (now disabled by **Debloat manifest**).
- `androidx.work.impl.diagnostics.DiagnosticsReceiver` and
  `androidx.profileinstaller.ProfileInstallReceiver` — exported, protected by
  `DUMP` (the former disabled; the profile installer is kept for baseline
  profiles).

No unprotected exported component was found.

## Protections / anti-tamper

- **Play Integrity** is used in `Lc;` / `La;` (express request, warm-up) to obtain
  the server `protect` ticket; the ticket is verified against a local hash.
- The request envelope also sends the **APK signature UUID** as `apksign`. No
  client-side root, emulator, debugger or anti-tamper gate was found in the app
  code: Play Billing/Play Core verify the *Play Store's* signature, and Play Core
  hashes this app's signature for its own telemetry; neither gates the VPN.
- Consequence: re-signing with a Morphe key breaks the Play Integrity
  `APP_INTEGRITY` verdict for this package. Whether the edge refuses to connect
  a patched client is **not verifiable statically**; this is the main on-device
  risk and is listed under limitations.

## Privacy observations

- The edge request carries several stable identifiers (`hard` derived from
  `Settings.Secure.ANDROID_ID`, `soft` install UUID, `apksign`, manufacturer,
  model, locale) plus the premium/protect tokens and the referrer/rating values.
  This is how the service works; it is documented, not patched.
- AdMob and Firebase Analytics were the only third-party collectors; both are
  neutralised by the ad/tracker patches.
- No cleartext traffic config is present and targetSdk 36 defaults to cleartext
  off. The local Xray socks inbound is loopback-only.

## Native server controls (1.4.8)

The home server list is a plain RecyclerView over `Lapp/ninjavpn/android/app/h;`:

- `Lh;->e()V` rebuilds the rendered `h.c` list as
  `Panel$Type.CARD`, `Country` objects (the best/fastest one followed by
  `Panel$Type.GAPS`), then `Panel$Type.FOOT`, and finally calls `h.u.c()`.
- The row layout is `res/layout/element_vpn_land.xml`; the ViewHolder `Ldt0;`
  binds in `Ldt0;->b(I)V` with `D` = `Country`, `H` = `h`, and the inherited
  `Lzy0;->a` = row root.
- `Lml0;->b(ILjava/lang/String;)V` parses the edge manifest into
  `ArrayList<Country>`; `Country.f` is the ISO code, `Country.G` the
  premium/Pro flag (the row's crown uses it).

Hooks (all fail-open, reflective):

- `NinjaNativeUi.init(Context)` from `NinjaVPN.onCreate` initialises the
  preference store and marks the native-controls feature installed.
- `NinjaNativeUi.onCountryRowBound(holder)` at the end of `dt0.b` adds/reuses
  two 32dp ImageViews (star = `android.R.drawable.btn_star_big_on/off`, hide =
  `ic_menu_close_clear_cancel`) to the row's horizontal content line. They carry
  content descriptions, a native borderless ripple, follow the row text colour,
  and never duplicate on recycled rows (tagged views are reused). The row's own
  click-to-connect is unchanged.
- `NinjaNativeUi.applyList(h)` before `h.u.c()` removes hidden countries and
  pins favourites in saved order after the leading `CARD`/`DASH` markers while
  preserving `GAPS`/`FOOT`.
- `NinjaNativeUi.applyProFilter(h)` before the same notify (a separate patch)
  removes `Country.G == true` entries when its switch is on.
- Toggling a row control persists the choice and posts `h.e()` (fallback:
  adapter `notifyDataSetChanged`) so the list updates immediately.

Morphe settings keys (`NinjaSettings`):

| Key | Type | Default | Stock (pause) | Meaning |
|---|---|---|---|---|
| `ninjavpn_native_server_controls` | Boolean | true | false | master switch for the row star/hide controls |
| `ninjavpn_hide_pro_servers` | Boolean | true | false | hide `Country.G` rows |
| `ninjavpn_favourite_countries` | String | "" | "" | ordered comma-separated ISO codes |
| `ninjavpn_hidden_countries` | String | "" | "" | comma-separated ISO codes |
| `ninjavpn_favourite_country` | String | "" | "" | legacy single favourite, migrated once then cleared |

Favourites and hidden are mutually exclusive per code (hiding removes a favourite
and vice versa). The Morphe page has multi-choice managers, Clear and a Reset action.
Because the toggles use stock=false, **pausing Morphe restores the stock server
list** (all servers shown, no row controls, no pinning).

## Feature seams and ideas

Already in the app: split tunneling (include/exclude, app list, system apps),
DNS preset list, protocol choice, local-network access, latency-sorted servers
with a fastest-first pick, notification with a disconnect action, and VpnService
always-on support (`SUPPORTS_ALWAYS_ON`); the WireGuard backend establishes with
`setBlocking(true)` (a kill-switch-style blocking tunnel).

Implemented here: **native server controls** (star = favourite, hide button = remove from list), multiple ordered favourites, hidden servers, and an optional Pro-server filter. The Morphe settings page manages the feature switches, lists and restore/reset.

Ranked candidates not implemented (would need new UI or on-device work):

1. **Custom DNS** entry (the DNS list is a fixed enum today).
2. **Search/filter/region grouping** in the server list.
3. **Quick Settings tile** for connect/disconnect.
4. **Always-on / kill-switch UI** (currently only the system VPN settings).
5. **Import/export** of VPN settings (only Morphe settings have backup).
6. **Per-network rules** (protocol/DNS per Wi-Fi/cellular).
7. **Ping refresh** button in the server list.
8. **Notification quick reconnect / pause** actions.
9. **Hide premium upsell cards** for users who cannot purchase (cosmetic only).
10. **Remove the Play in-app update nag** (optional).
11. **Disable Play Integrity warm-up** (privacy, but may break `protect`).
12. **Widget** for the current server/status.

## Verification

All commands were run in this worktree (`feat/ninja-native-ui`), static only
(no adb/phone):

- `./gradlew :patches:compileKotlin :patches:compileTestKotlin --no-daemon` → success.
- `NINJAVPN_DECODED=<decoded 1.4.8> ./gradlew :patches:test --tests '*Ninja*' --no-daemon`
  → **17 tests, 0 failures** (the fixture suite now also pins `dt0.b(I)V`,
  `h.e()V`, `zy0.a`, `dt0.D/H` and `Country.G`).
- Full `:patches:test` → **394 tests, 0 failures, 22 skipped** (skips are other
  apps' fixture-gated tests).
- `:extensions:extension:testDebugUnitTest` → **180 tests, 0 failures**, including
  14 `NinjaFavouritesTest` cases (parsing, ordered pinning, marker preservation,
  Pro filtering and composition).
- `./gradlew :patches:generatePatchesList :patches:buildAndroid --no-daemon` →
  success; `patches-1.3.3.mpp` SHA-256
  `abda2dd92a7797521c1992f9f429a69e81075fceab91108ef6cad65438f354dd`.
- `./gradlew :patches:verifyBundle --no-daemon` (separate invocation) →
  `Verified patches-1.3.3.mpp: 217 patches, payloads, catalogue and SHA-256`.
- Static apply (`morphe-desktop.jar patch -p … <xapk>`) → **all eight patches
  applied, 0 failures** (`Debloat manifest`, `Disable prompts`, `Disable
  trackers`, `Hide Pro servers`, `Morphe settings`, `Remove ads`, `Server
  favourites & hidden`, `Subscription UI only (cosmetic)`), output
  `/tmp/opencode/ninja-native-ui/ninja-native-ui-patched.apk` (the CLI merges
  the XAPK into one universal APK), SHA-256
  `45ff83717a9d7c812a09780badc427276a53fc0b41a36c963acbc331f9abe211`,
  signed with the local Morphe key. Patched smali shows
  `NinjaNativeUi.onCountryRowBound(...)` before the `p0` reuse at the tail of `dt0.b`,
  `applyList(...)` then `applyProFilter(...)` before `h.u.c()`,
  `NinjaNativeUi.initPro()` / `init(...)` first in `NinjaVPN.onCreate`, and
  `NinjaFavourites.pin(...)` still before the manifest country `addAll`.

## Device verification (1.4.8, Android 15)

- Installed signed 1.4.8; cold launch to `Dashboard` ~1.3 s, no crash/ANR.
- **Subscription UI (cosmetic):** Dashboard shows the crown badge and settings
  shows **Subscription / Active**; the control build without the patch shows no
  Subscription row and an upgrade chip. Tapping Subscription still opens the
  Play Store, which reports no subscription — the local state is cosmetic and
  does not unlock paid access.
- **Server gating:** free servers connect and tunnel (Austria, Belgium).
  Paid/Pro-marked servers still route to a free datacenter (Argentina/Australia
  requests connected to Singapore), so the edge does not grant paid server
  access from the forced client state.
- No ads, consent or rating prompts observed; Morphe settings shortcut works;
  favourite country pinned first after relaunch.
- Play Integrity did not block the VPN connection itself.

### Native server UI device verification (final build, Android 15)

- `dt0.b(I)V` row hook is injected immediately **before**
  `iget-object p0, p0, Ldt0;->t:Lcs0;` (the bind tail reuses `p0` for the
  `cs0` listener; injecting after it passed the listener instead of the row
  holder and the star/hide controls never rendered). Verified in the decoded
  patched DEX: `onCountryRowBound(p0)` at line 895, `iget-object p0` at 899.
- Every visible country row renders `Favourite XX` and `Hide XX` controls.
- Starring Austria turned the star on (`selected=true`), pinned Austria first,
  and stayed pinned across force-stop/relaunch.
- Hiding Belgium removed its row; `Manage hidden servers` showed
  `BE - Belgium checked=true` and restoring brought the row back.
- `Native server controls` OFF removed all row controls (0 controls), ON
  restored them (19 controls), and the switch persisted across relaunch.
- `Hide Pro servers` default ON hides Argentina/Australia; OFF shows them;
  ON hides them again.
- Row connect click still connected a free server (Austria, `185.9.19.86`) and
  disconnected cleanly; no Ninja crash/ANR/FATAL in logcat.
- Final tested state restored to defaults (Native controls ON, Hide Pro ON, no
  favourites/hidden servers, VPN disconnected). The patched 1.4.8 NinjaVPN app
  stays installed.
- The native star/hide/Pro-filter controls were added after that device run and are
  statically verified only (no phone in this worktree).

## Limitations

- **Subscription UI is cosmetic only:** `Subscription UI only (cosmetic)` forces
  the local subscription state (crown, Subscription/Active, upgrade suppression),
  but the purchase token, paid-datacenter flags and Play Integrity stay
  server-side; paid/Pro-marked servers are not granted by the edge.
- **Play Integrity / re-signing:** the patched APK is signed with a different
  key than the Play install. The `protect` ticket request may fail; this can
  affect connection depending on the edge policy.
- **arm64-only XAPK:** the native libraries are arm64-v8a; an x86_64 emulator
  needs ARM translation.
- The native row hooks read `Country.f` / `Country.G`, `dt0.D`/`dt0.H` and the inherited
  `zy0.a` root by reflection; they are version-pinned to 1.4.8 and fail open (stock
  list/row) if a field moves.
- The Pro filter is display-only: a Pro server hidden by the switch is still
  server-gated when shown, and hiding it does not create any entitlement.
- Native switches are read from shared preferences; the VPN process may keep a
  cached value until it restarts after a change.
- Morphe settings live in SharedPreferences; the VPN process may keep a cached
  value until it restarts after a change.
