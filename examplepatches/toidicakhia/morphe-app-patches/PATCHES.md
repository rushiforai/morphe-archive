# Patches

> Generated from `patches-list.json` — **v1.12.0** (`main`) · **37 patches** across **10 apps** · back to [README](README.md)

---

<a id="1111-comcloudflareonedotonedotonedotone"></a>

## <img src=".github/assets/apps/com.cloudflare.onedotonedotonedotone.png" alt="" height="24"> 1.1.1.1 (com.cloudflare.onedotonedotonedotone)

**Supported versions:** `6.38.12`

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Disables Cloudflare analytics and Firebase event logging. |
| **Disable SSL pinning** | Bypasses OkHttp certificate pinning for TLS inspection. |
| **Spoof WARP+ unlimited UI** | Shows every account as WARP+ unlimited. |

---

<a id="ezviz-comezviz"></a>

## <img src=".github/assets/apps/com.ezviz.png" alt="" height="24"> EZVIZ (com.ezviz)

**Supported versions:** `7.6.11.1125`

| Patch | Details |
|---|---|
| **Bypass signature check** | Skips the signature check that closes the repacked app on startup. |
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user-installed certificates for TLS inspection. |
| **Remove ads** | Removes banner, splash and app-open ads. |

---

<a id="http-sniffer-comanetcapturemock"></a>

## <img src=".github/assets/apps/com.anetcapture.mock.png" alt="" height="24"> HTTP Sniffer (com.anetcapture.mock)

**Supported versions:** `3.0.6-ad_mob`

| Patch | Details |
|---|---|
| **Unlock VIP** | Unlocks permanent VIP, removes ads and upgrade prompts, and bypasses PairIP. |

---

<a id="locket-widget-comlocketlocket"></a>

## <img src=".github/assets/apps/com.locket.Locket.png" alt="" height="24"> Locket Widget (com.locket.Locket)

**Supported versions:** `1.247.3`

| Patch | Details |
|---|---|
| **Avoid duplicate camera capture** | Only falls back to a full photo when the camera has no snapshot frame, so a failed snapshot save cannot start a second capture. |
| **Bypass SSL pinning** | Trusts user certificates and disables pinning and hostname checks for TLS inspection. |
| **Cap camera photo resolution** | Caps Locket's default camera photo output at 1440x1920 instead of the sensor's full resolution. An explicit camera-config resolution still wins. |
| **Default to back camera** | Starts the camera with the rear lens when Locket opens. A Locket Extra switch can start with the front camera instead. |
| **Disable all telemetry** | Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, Amplitude and Locket telemetry. A Locket Extra switch can turn the SDKs back on. |
| **Disable History ads** | Forces Locket's History feed ads off. A Locket Extra switch can allow them again. |
| **Enable unsend message** | Shows Undo Send for your own chat messages within Locket's 24-hour window. A Locket Extra switch can turn it off. Experimental: the server must accept the unsend. |
| **Faster camera shutter** | Adds a Locket Extra switch between fast preview-frame capture and a full photo. The switch overrides Remote Config camera flags; fast capture may miss focus/exposure and loses HDR or low-light quality. |
| **Faster photo fallback** | Uses speed-first capture and a Locket Extra JPEG-quality setting when Locket's camera config omits the photo tuning, so its validation fallback does not run the slower balanced pipeline. |
| **Fix reactions in History** | Makes reactions on History moments register on the server. |
| **Keep Gold badge toggle state local** | Stores the Gold badge toggle locally so it works without a subscription. |
| **Microphone toggle** | Adds a mic button to Locket's camera view. Tap it to record the next video with or without sound. |
| **Non-blocking camera overrides** | Stops Locket's camera configuration from blocking the JavaScript thread. |
| **Record video** | Shows Locket's video camera mode and records up to 60-second clips with audio without Locket Gold. A Locket Extra switch can turn it off. |
| **Skip redundant video crop** | Copies a recorded video that already matches the crop size instead of re-encoding it with Media3 Transformer. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Unlock Locket Gold** | Treats the account as a Locket Gold subscriber and removes the paywall. |
| **Unsend any message** | Shows Undo Send for your own chat messages even after Locket's 24-hour window. This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. Experimental: the server may still refuse older messages. |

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
| **Unlock Pro** | Unlocks all Pro features and bypasses the PairIP license check. |

---

<a id="terabox-comduboxdrive"></a>

## <img src=".github/assets/apps/com.dubox.drive.png" alt="" height="24"> TeraBox (com.dubox.drive)

**Supported versions:** `4.30.0`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user certificates for TLS inspection. |

---

<a id="universal-copy-comcamelcorpuniversalcopy"></a>

## <img src=".github/assets/apps/com.camel.corp.universalcopy.png" alt="" height="24"> Universal Copy (com.camel.corp.universalcopy)

**Supported versions:** `7.2.3`

| Patch | Details |
|---|---|
| **Unlock Plus** | Unlocks Plus, removes ads and the Internet permission, and bypasses PairIP. |

---

<a id="vtvgo-vnvtvvtvgo"></a>

## <img src=".github/assets/apps/vn.vtv.vtvgo.png" alt="" height="24"> VTVGo (vn.vtv.vtvgo)

**Supported versions:** `12.12.01`

| Patch | Details |
|---|---|
| **Block product ad banners** | Points the product-ad API at a missing endpoint. Ads in content responses are not affected. |
| **Disable analytics / telemetry** | Disables Firebase, Sentry and Facebook analytics and telemetry. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove calendar permissions** | Removes calendar permissions. Programme reminders will no longer work. |
| **Remove video ads** | Removes pre-roll, mid-roll and welcome video ads. |
| **Trust user certificates** | Trusts user-installed certificates for native traffic; Flutter keeps its own trust store. |
| **Unlock 1080p quality** | Unlocks the app's FullHD (1080p) quality option without the premium package. |

---

<a id="wedj-compioneerdjwedj"></a>

## <img src=".github/assets/apps/com.pioneerdj.WeDJ.png" alt="" height="24"> WeDJ (com.pioneerdj.WeDJ)

**Supported versions:** `1.1.4.5` (Requires Android 13+.)

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Stops WeDJ's Mobylog tracker from uploading usage events. |
| **Unlock unlimited playback** | Unlocks Unlimited Playback and removes the free-version track limit. |
