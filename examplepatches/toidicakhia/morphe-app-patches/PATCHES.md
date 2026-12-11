# Patches

> Generated from `patches-list.json` — **v1.14.2** (`main`) · **70 patches** across **11 apps** · back to [README](README.md)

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

**Supported versions:** `2.2.0` (Requires Android 8.1+.)

| Patch | Details |
|---|---|
| **Bypass Play Integrity** | Skips the doomed Play Integrity exchange on modified builds by answering App Check token requests with the placeholder token, and resolves friendship status through fetchUserV2 when no App Check token is available. Server-enforced endpoints such as sending friend requests still require a valid verdict. |
| **Bypass Play Integrity for username search** | When App Check is unavailable, resolves username search through Locket's public profile page and fetchUserV2 instead of the gated search callable. Search results still appear on modified builds; adding the friend still uses the normal App Check protected endpoint. |
| **Bypass SSL pinning** | Trusts user certificates and disables pinning and hostname checks for TLS inspection. |
| **Camera brightness boost** | Raises screen brightness to full while Locket is open (selfie fill-light / QR helper). A Locket Extra switch controls it. |
| **Camera grid overlay** | Draws a rule-of-thirds composition grid over the camera viewfinder. A Locket Extra switch controls it. |
| **Camera zoom picker** | Shows Locket's camera zoom button on every device. Tapping it cycles through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera reports), wrapping back to the first ratio after the highest; pinch-to-zoom still works continuously. |
| **Cap camera photo resolution** | Caps Locket's default camera photo output at 1440x1920 instead of the sensor's full resolution. An explicit camera-config resolution still wins. |
| **Clamp camera zoom to hardware range** | Clamps every camera zoom request to the active lens's reported minimum and maximum so an out-of-range level cannot freeze the preview. |
| **Custom font** | Replaces Locket's text with a system font chosen in Locket Extra. Applies after restart. |
| **Default quick reaction** | Chooses which emoji appears first in the quick-reaction row. Applies after restart. |
| **Default to back camera** | Starts the camera with the rear lens when Locket opens. A Locket Extra switch can start with the front camera instead. |
| **Disable all telemetry** | Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, Amplitude and Locket telemetry. A Locket Extra switch can turn the SDKs back on. |
| **Disable History ads** | Forces Locket's History feed ads off. A Locket Extra switch can allow them again. |
| **Enable unsend message** | Shows Undo Send for your own chat messages within Locket's 24-hour window. A Locket Extra switch can turn it off. Experimental: the server must accept the unsend. |
| **Extra caption presets** | Adds decorative caption cards with emoji, gradient colours and text colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker. |
| **Faster camera shutter** | Adds a Locket Extra switch between fast preview-frame capture and a full photo. The switch overrides Remote Config camera flags; fast capture may miss focus/exposure and loses HDR or low-light quality. |
| **Faster photo fallback** | Uses speed-first capture and a Locket Extra JPEG-quality setting when Locket's camera config omits the photo tuning, so its validation fallback does not run the slower balanced pipeline. |
| **Fix reactions in History** | Adds the from_memory flag to reactions sent from History so they register for the recipient. |
| **Force-silent shutter** | Silences the camera shutter sound, including regions where Android forces the click (for example Japan and Korea). |
| **Ghost mode for chat** | Stops Locket from telling the other person that you read their chat messages. Your own unread state still updates. Applies after restart. |
| **Ghost mode for Lockets** | Stops Locket from reporting that you viewed a friend's Locket. The sender will not see a new view. Applies after restart. |
| **Gold colour** | Changes the Gold theme accent to another colour from Locket's own palette.<br><sub>Options: Gold colour</sub> |
| **Keep deleted Lockets** | Keeps Moments that are already cached in History after they are deleted. Deleted media that was not cached may not load. |
| **Keep Gold badge toggle state local** | Stores the Gold badge toggle locally so it works without a subscription. |
| **Keep holiday captions** | Keeps holiday and other dated Remote Config captions available outside their date window. Applies after restart. |
| **Keep screen awake** | Keeps the screen on while Locket is open. A Locket Extra switch can turn it off. |
| **Keep unsent messages** | Keeps the cached text of a chat message after the sender unsends it. The sender still sees the message removed. |
| **Microphone toggle** | Adds a mic button to the top-right of Locket's camera preview in video mode. Tap it to record the next video with or without sound. |
| **Mirror front camera** | Mirrors the front camera preview and photo. Turn off to keep the unmirrored camera. Applies after restart. |
| **Music caption** | Brings back the Now Playing caption card on Android. Applies after restart. |
| **QR code scanner** | Enables Locket's built-in QR scanner and profile QR share sheet. Scan a Locket invite QR from the camera to add that friend. Applies after restart. |
| **Record video** | Shows Locket's video camera mode and records up to 60-second clips with audio without Locket Gold. A Locket Extra switch can turn it off and a slider sets the video bitrate. |
| **Remove share watermarks** | Strips Locket overlays when sharing images. A Locket Extra switch can turn it off. |
| **Screenshot privacy** | Lets you screenshot and screen-record Locket. Clears FLAG_SECURE and disables Sentry screenshot capture. Live switch. |
| **Show email login** | Keeps the email sign-in and sign-up options visible even when Locket's Remote Config selects a phone-only login screen. Applies after restart. |
| **Show usernames in friend lists** | Shows a person's username under their name in search results and friend suggestions, so the right account is easier to pick. |
| **Skip redundant video crop** | Copies a video that already matches the crop size instead of re-encoding it, and caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit.<br><sub>Options: Video size</sub> |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Unlimited captions** | Raises the Moment caption character limit from 200 to 1000 and the multi-line limit from 4 to 100 lines. |
| **Unlock Locket Gold** | Treats the account as a Locket Gold subscriber and removes the paywall. |
| **Unmute video playback** | Plays Locket videos with sound instead of muting them. |
| **Unsend any message** | Shows Undo Send for your own chat messages even after Locket's 24-hour window. This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. Experimental: the server may still refuse older messages. |
| **Upload size debug** | Shows the size of the file being uploaded as a toast and in logcat. Useful for checking photo/video compression before sending. |
| **Upload videos from camera roll** | Lets Locket's gallery button pick videos and sends them through the recorded-video crop, preview and upload pipeline. |
| **Widget refresh interval** | Changes how often the home-screen widget polls for new Lockets.<br><sub>Options: Refresh interval (minutes)</sub> |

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

---

<a id="wifi-master-comhalowifikeywifilocating"></a>

## <img src=".github/assets/apps/com.halo.wifikey.wifilocating.png" alt="" height="24"> WiFi Master (com.halo.wifikey.wifilocating)

**Supported versions:** `5.6.7`

| Patch | Details |
|---|---|
| **Bypass signature check** | Skips the signature check that closes the repacked app on startup. |
| **Bypass SSL pinning** | Bypasses OkHttp certificate pinning, trusts user-installed certificates and auto-proceeds on WebView SSL errors for TLS inspection. |
| **Disable analytics / telemetry** | Disables the app's analytics agent and Firebase data collection. |
| **Remove ads** | Removes splash, interstitial, banner and native ads, including ads triggered from WebView pages. |
| **Spoof purchase success** | Reports a successful purchase to the WebView pay page without going through Google Play billing. The entitlement is verified by the app's server, so VIP access may not persist between launches. |
