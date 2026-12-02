# Patches

> Generated from `patches-list.json` — **v1.10.0** (`main`) · **25 patches** across **10 apps** · back to [README](README.md)

---

<a id="1111-comcloudflareonedotonedotonedotone"></a>

## <img src=".github/assets/apps/com.cloudflare.onedotonedotonedotone.png" alt="" height="24"> 1.1.1.1 (com.cloudflare.onedotonedotonedotone)

**Supported versions:** `6.38.12`

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Disables all Cloudflare telemetry by no-oping the analytics bundle builder and the Firebase event dispatchers. |
| **Disable SSL pinning** | Bypasses OkHttp certificate pinning on Cloudflare API calls to allow TLS traffic inspection. |
| **Spoof WARP+ unlimited UI** | Forces WarpPlusState to UNLIMITED on every AccountData instance by intercepting the primary constructor before the account type field is written. |

---

<a id="ezviz-comezviz"></a>

## <img src=".github/assets/apps/com.ezviz.png" alt="" height="24"> EZVIZ (com.ezviz)

**Supported versions:** `7.6.11.1125`

| Patch | Details |
|---|---|
| **Bypass signature check** | Skips the repack signature hash check in LoadingActivity that closes the app before it can start. |
| **Bypass SSL pinning** | Bypasses EZVIZ certificate pinning and hostname checks so a debugging proxy can read its HTTPS traffic. Also trusts user-installed certificates. Not selected by default. |
| **Remove ads** | Removes banner, splash and hot open-screen ads. |

---

<a id="http-sniffer-comanetcapturemock"></a>

## <img src=".github/assets/apps/com.anetcapture.mock.png" alt="" height="24"> HTTP Sniffer (com.anetcapture.mock)

**Supported versions:** `3.0.6-ad_mob`

| Patch | Details |
|---|---|
| **Unlock VIP** | Forces permanent professional VIP tier, removes ads and upgrade popups, bypasses PairIP. |

---

<a id="locket-widget-comlocketlocket"></a>

## <img src=".github/assets/apps/com.locket.Locket.png" alt="" height="24"> Locket Widget (com.locket.Locket)

**Supported versions:** `1.247.3`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | For TLS debugging: trusts user-installed CA certificates, skips OkHttp certificate pinning and accepts any hostname, so a local proxy can inspect HTTPS traffic. Not selected by default. |
| **Fix reactions in History** | Fixes tapping the reaction icons under History. The History send path builds a reactToMoment payload without from_memory, so the server treats the past moment as a live one and the reaction is not registered for the recipient. Rewrites only the History send generator to send from_memory: true, matching the iOS client and the published SDKs. |
| **Keep Gold badge toggle state local** | Makes the 'Locket Gold badge' toggle work without a subscription. The last on/off position is stored in Locket's local MMKV state file and restored after a restart, instead of being written to Locket's servers, which reject badge changes from unsubscribed accounts. Client-side only: the badge is not stored on Locket's servers. |
| **Spoof Firebase signing certificate** | Sends Locket's original signing-certificate SHA-1 to Firebase Installations, Remote Config, App Check and Auth. Required after repackaging: Morphe re-signs the APK, and Google otherwise rejects the requests with HTTP 403.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Unlock Locket Gold** | Makes the app treat the signed-in account as a Locket Gold subscriber, enabling the Gold-only feature gates and replacing the paywall with subscription management. The runtime switches live in Locket Extra. Client-side only: features validated by Locket's servers still need a real subscription. |

---

<a id="netmonster-czmroczisnetmonster"></a>

## <img src=".github/assets/apps/cz.mroczis.netmonster.png" alt="" height="24"> NetMonster (cz.mroczis.netmonster)

**Supported versions:** `5.4.0`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks all premium features.<br><sub>Options: Google Maps API key</sub> |

---

<a id="proxyman-comproxymanproxymanandroid"></a>

## <img src=".github/assets/apps/com.proxyman.proxymanandroid.png" alt="" height="24"> Proxyman (com.proxyman.proxymanandroid)

**Supported versions:** `1.33.0`

| Patch | Details |
|---|---|
| **Unlock Pro** | Unlocks Pro: unlimited SSL proxying entries, filters, pinning, block/map/rewrite and breakpoint rules, the advanced body editor, Compose entries, Live Update and the widget. Also bypasses the PairIP license check so the repacked app starts. |

---

<a id="terabox-comduboxdrive"></a>

## <img src=".github/assets/apps/com.dubox.drive.png" alt="" height="24"> TeraBox (com.dubox.drive)

**Supported versions:** `4.30.0`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | Skips TeraBox certificate pinning and hostname checks, trusts user-installed certificates and lets the WebView ignore certificate errors, so a proxy can read HTTPS. |

---

<a id="universal-copy-comcamelcorpuniversalcopy"></a>

## <img src=".github/assets/apps/com.camel.corp.universalcopy.png" alt="" height="24"> Universal Copy (com.camel.corp.universalcopy)

**Supported versions:** `7.2.3`

| Patch | Details |
|---|---|
| **Unlock Plus** | Unlocks Universal Copy Plus: removes ads, upgrade prompts and the Internet permission, and bypasses the PairIP license check so the patched app starts. |

---

<a id="vtvgo-vnvtvvtvgo"></a>

## <img src=".github/assets/apps/vn.vtv.vtvgo.png" alt="" height="24"> VTVGo (vn.vtv.vtvgo)

**Supported versions:** `12.12.01`

| Patch | Details |
|---|---|
| **Block product ad banners** | Points the product-ad API endpoint at a non-existent path so in-app ad banners are not loaded. Best effort: ads embedded in content responses are not affected. |
| **Disable analytics / telemetry** | Disables Firebase Analytics, Crashlytics and Performance, stops Sentry uploads and turns off Facebook app events. The firebase_data_collection_default_enabled flag also prevents the SDKs from re-enabling collection. |
| **Remove ad ID permissions** | Removes the advertising ID, Privacy Sandbox ad-services and Play install-referrer permissions. Device identification used for device management is left untouched. |
| **Remove calendar permissions** | Removes calendar read/write permissions. Programme reminders will no longer work. |
| **Remove video ads** | Removes VTVGo pre-roll, mid-roll, welcome TVC and other VAST/IMA ads by rejecting ad requests before playback starts. |
| **Trust user certificates** | Adds user-installed CA certificates to the network security config so native traffic can be inspected with a debugging proxy. Flutter's Dart HTTP stack keeps its own trust store. |
| **Unlock 1080p quality** | Makes the app's own FullHD (1080p) entry selectable on accounts without the premium quality package. VTV live channels use the paid master playlist (1080p, 720p, 480p and 360p) while keeping 720p as the default. Picking FullHD pins playback to the 1080p rendition. The button and menu stay Flutter-rendered; only the quality and premium sheet are handled natively. |

---

<a id="wedj-compioneerdjwedj"></a>

## <img src=".github/assets/apps/com.pioneerdj.WeDJ.png" alt="" height="24"> WeDJ (com.pioneerdj.WeDJ)

**Supported versions:** `1.1.4.5` (Requires Android 13+.)

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Stops WeDJ's Mobylog tracking client from uploading playback, device-connection and startup app-check events. |
| **Unlock unlimited playback** | Makes WeDJ treat the "Unlock Unlimited Playback" in-app purchase as owned. The free-version limit that stops playback after loading a few tracks is removed and the purchase entry disappears from the track browser. Client-side only: the Play Store transaction itself is not simulated. |
