<div align="center">

# Samsung Health Morphe Patches

**Dex-only Morphe patches for Samsung Health on Knox-tripped Samsung phones (warranty bit 0x1). Patch on-device with Morphe Manager: no PC, no root, no custom keystore.**

[![Release](https://img.shields.io/github/v/release/bigyank/morphe-patches-samsung?style=for-the-badge&logo=github)](https://github.com/bigyank/morphe-patches-samsung/releases/latest)
[![Morphe](https://img.shields.io/badge/Morphe-Patches-8B5CF6?style=for-the-badge)](https://morphe.software)

</div>

---

## Add to Morphe

<div align="center">

### [Add Samsung Health Patches to Morphe Manager](https://morphe.software/add-source?github=bigyank/morphe-patches-samsung)

</div>

Open on the phone that runs Morphe Manager. The link adds this patch source automatically.

**Manual add:** Morphe Manager → patch sources **+** → **Remote** → paste:

```
https://github.com/bigyank/morphe-patches-samsung
```

> [!NOTE]
> Patches are **dex-only** (bytecode). No apktool, PC, or Termux scripts. Morphe rewrites DEX on-device. Samsung Health is ~300–340 MB; set **Process runtime** to **1280 MB** before patching ([Quick start](#quick-start)).

---

## Who this is for

- Samsung phone with **Knox tripped** (0x1) from a past root or unlock
- **Unrooted** today: [KnoxPatch](https://github.com/salvogiangri/KnoxPatch) / LSPosed is not an option
- Stock Samsung Health shows Knox or integrity errors, or login fails after patching

---

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.8.0](https://github.com/bigyank/morphe-patches-samsung/releases/tag/v1.8.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;6 patches total
<details open>
<summary>📦 Samsung Health&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**🎯 Supported versions:**

| 7.1.4.003 | 7.00.6.011 | 7.00.0.107 | 6.32.0.001 | 6.31.3.013 |
| :---: | :---: | :---: | :---: | :---: |

🧪 **Any other build** (experimental): Unconfirmed build — not verified to work. Try it and please report back.

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass Samsung Account provider checks](#bypass-samsung-account-provider-checks) | Replaces com.osp.app.signin with com.notsamsung.dummy in dex and disables Samsung Account's signature-checked provider lookups, so login works on a re-signed build. |  |
| [Disable Knox integrity checks](#disable-knox-integrity-checks) | Bypass Knox, root, warranty bit, and SAK checks so Samsung Health runs on Knox-tripped devices (0x1) without root. |  |
| [Disable Samsung diagnostics](#disable-samsung-diagnostics) | Stops Samsung analytics and diagnostic telemetry from leaving the device: null-routes the Samsung Analytics (di.atlas.samsung.com) collector and no-ops the DiagMonAgent report writers. Events are no longer uploaded. No-ops on builds without these telemetry anchors. |  |
| [Health data sharing on non-Samsung phones](#health-data-sharing-on-non-samsung-phones) | Lets Health data sharing open on non-Samsung phones: the sharing screens' device-maker checks read as Samsung while every other maker check is untouched, and Samsung's country check stays. No-op on Samsung phones and on builds where the sharing checks are absent or shaped differently. |  |
| [Hide home promotion panel](#hide-home-promotion-panel) | Removes the Discover+ advertising card from the home screen by replicating the app's own offline early-exit in the promotion load path. No-ops on builds without the promotion package. |  |
| [Return to Health after browser sign-in](#return-to-health-after-browser-sign-in) | After you sign in through the browser tab, Health stays behind the tab until you close it. Brings Health back to the front as soon as the browser hands the result back, dismissing the tab. No-ops on builds where the sign-in hand-off is shaped differently. |  |

</details>

<!-- PATCHES_END -->

All patches default **on**. Target a [supported Health version](#patches); latest is **7.1.4.003** (also 7.00.6.011, 7.00.0.107, 6.32.0.001, 6.31.3.013).

Any other build can be patched through the 🧪 **experimental** target. Every patch is anchored on stable SDK names or string constants: a scan that finds nothing skips itself, and a Knox or login fingerprint that no longer matches fails that patch loudly rather than patching blindly — so an unlisted version either patches cleanly or tells you it could not. It is still unverified, so please report how it goes.

---

## Quick start

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest).
2. [Add this patch source](#add-to-morphe).
3. Morphe Manager → **Settings** → **Advanced** → **Process runtime** → enable, set **1280 MB**.
4. Get a Samsung Health APK ([APKMirror](https://www.apkmirror.com/apk/samsung-electronics-co-ltd/s-health/) or extract from your phone).
5. Enable all patches and run patch.
6. Uninstall stock Samsung Health (signature mismatch), then install the patched APK.

Morphe's default keystore is enough; no custom JKS. Login and sync work on Knox 0x1 with that key.

Galaxy Store builds may differ from APKMirror:

```bash
adb shell dumpsys package com.sec.android.app.shealth | grep versionName
```

If your version is missing from the patch table, Morphe offers it as an 🧪 experimental target (unverified — see above). Open an issue with the version string so it can be verified and listed.

---

## How the patches work

<details>
<summary><b>Disable Knox integrity checks</b>: SDK stubs + content-scanned OOBE gates</summary>

<br>

| Layer | What it does |
| :--- | :--- |
| **SDK fingerprints** | Stubs 16 stable Knox/SAK methods (`KnoxAdapter`, `IcccAdapter`, `KnoxControl`, `SakChecker`, etc.) to return safe values |
| **OOBE dex scan** | Finds Knox popup launchers, `HomeAppCloseActivity` warranty-bit checks, and `KnoxHandlerViewModel` flags by string/type patterns (obfuscated class names change every release) |
| **Root file scan** | Stubs static `(File)Z` methods containing the Kotlin synthetic string `$this$isRooted` |

Same logic as [SamsungAppsPatcher](https://github.com/bigyank/SamsungAppsPatcher) `apply_shealth_knox_bypass.py`, ported to Morphe bytecode. See [AUDIT.md](./AUDIT.md).

</details>

<details>
<summary><b>Bypass Samsung Account provider checks</b>: login without a custom signing cert</summary>

<br>

Samsung Health calls Samsung Account's `AccountManagerProvider`, which checks the APK signing certificate against an allowlist. Patched builds hit `SignatureInfoDbHelper … mismatched` in logcat.

The string replacement makes Health behave as it does on a phone without the Samsung Account app: it signs in through the browser instead of asking that app, which rejects a re-signed Health. That allowlist lives in the account app and is separate from Knox, so the Knox bypass does not make this step redundant.

| Layer | What it does |
| :--- | :--- |
| **Provider gates** | Stubs the `isAccountProviderSupported` / `getSupportAccountManagerProvider` methods so the provider path reports as unsupported |
| **Fetch stub** | Null-stubs the account-ID fetches (6.x `getSamsungAccountId`, 7.x `SamsungAccountDataSourceImpl`), so the app gets no account ID from Samsung Account's provider |
| **String replacement** | Every `com.osp.app.signin` const-string and static field default → `com.notsamsung.dummy` |

Sync-adapter XML may still reference `com.osp.app.signin`; runtime provider calls are what block login.

</details>

<details>
<summary><b>Disable Samsung diagnostics</b>: null-routed analytics, silenced DiagMon writers</summary>

<br>

Samsung Health bundles Samsung's analytics SDK (the `di.atlas.samsung.com` collector) and the DiagMonAgent diagnostic reporter. Both are anchored on stable strings, not on obfuscated names, and skip builds that no longer carry them.

| Layer | What it does |
| :--- | :--- |
| **Samsung Analytics** | Appends `.invalid` (a reserved TLD that never resolves) to every collector host const-string, so uploads fail DNS and go nowhere; the SDK already tolerates a dead network |
| **DiagMonAgent** | Prepends `return-void` to the void methods that write to the `com.sec.android.log.diagmonagent` provider (property/setting registration, send-result reports). Constructors are left alone |

Desktop-verified on 7.1.4.003; on-device confirmation is pending — please report if anything behaves oddly. Adapted from [smortthings](https://github.com/neoKushan/smortthings).

</details>

<details>
<summary><b>Health data sharing on non-Samsung phones</b>: per-screen maker checks read Samsung</summary>

<br>

Each Health data-sharing screen (the sharing tile, the deep link, the set-up flow) first asks the app-wide "is this a Samsung device" check and hides itself otherwise. The patch finds those screens by their log line (`isHealthSharingAvailable: Not Samsung Device`) and rewrites only the results of that check inside them — the app-wide check itself is untouched, so nothing else changes and nothing tells Samsung's servers the phone is a Samsung. Samsung's account-country check stays, so server-side rules still apply.

On a Samsung phone this changes nothing (the check already passes), which is why it ships default-on. A screen whose shape differs on a new build is skipped rather than failing the patch run. Desktop-verified on 7.1.4.003, 7.00.6.011 and 7.00.0.107 (5 maker results each); on 6.32.0.001 and 6.31.3.013 the sharing checks are shaped differently and the patch skips itself; real-account sharing on a non-Samsung phone is untested here — please report. Adapted from [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches).

</details>

<details>
<summary><b>Return to Health after browser sign-in</b>: the browser tab closes itself when sign-in completes</summary>

<br>

The account patch sends sign-in through the browser. Samsung's sign-in SDK opens the Samsung Account page in a browser tab (Chrome or Samsung Internet) that sits in Health's own task, on top of the sign-in screen. When the page is done it redirects to `sasdk://samsunghealthhybridweb/login`, which Android hands to Health's `ResponseReceiverActivity`. That activity only passes the result to the sign-in screen and finishes: nothing closes the tab or brings Health forward, so Health completes the login *behind* the browser and only shows it once the tab is closed. The account package rename plays no part in this — the redirect address is a literal and every class on the path is Health's own.

| Layer | What it does |
| :--- | :--- |
| **Re-front** | After the redirect receiver hands the result to the waiting sign-in screen, it starts that screen on itself with `CLEAR_TOP \| SINGLE_TOP` and finishes. Everything stacked above the screen — the browser tab and the receiver — is dismissed; the screen resumes and closes itself once the sign-in completes |

Every name on that path is obfuscated per build, so the patch reads the shapes from the bytecode (the callback slot from the receiver's own dispatch, the callback function from the screen that registers it, and its public accessor for the captured screen) and skips itself with a log line if any of them differ.

Device-verified on 7.1.4.003 (Knox 0x1): after you sign in through the browser tab, the tab closes and Health comes back on its own. It takes effect on **7.1.4.003 only**: on the four older supported builds (7.00.6.011 down to 6.31.3.013) the sign-in hand-off is shaped differently, so the patch skips itself there and the tab stays open as before.

</details>

---

## Troubleshooting

### Morphe stuck looping / out of memory

1. Force-stop Morphe Manager.
2. Set process runtime to **1280 MB** ([Quick start](#quick-start)).
3. Close other apps before patching.
4. Use the [latest release](https://github.com/bigyank/morphe-patches-samsung/releases/latest). Builds before v1.0.11 decoded resources and could OOM-loop on device.

### Login still fails

- All patches must be enabled.
- Logcat: search `AccountManagerProvider` / `SignatureInfoDbHelper`. Those lines mean the account patch did not apply; update to the [latest release](https://github.com/bigyank/morphe-patches-samsung/releases/latest).
- Uninstall stock Health before installing the patched APK.

### "This browser is not supported" during sign-in

The patch deliberately breaks Health's direct line to the Samsung account app
(its provider rejects re-signed APKs), so sign-in runs through Health's web
fallback. Samsung's sign-in SDK only issues a valid web-login token when the
device has a browser app it whitelists — **stable Google Chrome** or **Samsung
Internet**. Without one, the fallback page rejects *any* browser with "this
browser is not supported", no matter how new it is. Firefox forks, Brave,
Edge and Chrome Beta/Dev are **not** on Samsung's list.

**Fix (confirmed working):** install stock **Google Chrome** from the Play
Store and update **Android System WebView**, then retry the Health sign-in.

> [!NOTE]
> Health used to finish the login behind the browser tab and only show it
> once you closed the tab. **Return to Health after browser sign-in** brings
> Health back as soon as the browser hands over the result and dismisses the
> tab (v1.8.0+, Health 7.1.4.003 only — on older builds the tab still stays
> open). If it still stays open on the latest release with 7.1.4.003, please
> report it.

---

## Important notes

- Turn off auto-update for Samsung Health after install.
- Cloud restore from Samsung account may hang on Knox 0x1; cancel and use local data.
- Galaxy Wearable / Fit 3: band sync often works with stock Wearable plus patched Health.
- Knox stays tripped at the system level; this repo only fixes the Health app.

> [!WARNING]
> Do not re-enable manifest/resource patching for the account bypass. It OOMs on ~300 MB Health APKs during on-device patching.

---

## Related projects

| Project | Notes |
| :--- | :--- |
| [SamsungAppsPatcher](https://github.com/bigyank/SamsungAppsPatcher) | PC apktool predecessor; Galaxy Wearable and watch plugin patches |
| [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) | Patching guide, FAQ, troubleshooting |
| [Awesome for Morphe](https://nvbangg.github.io/awesome-for-morphe) | Curated Morphe patch index |
| [jadx-morphe](https://github.com/hoo-dles/jadx-morphe) | JADX plugin for fingerprint work on new Health builds |

Gap analysis vs SamsungAppsPatcher: [AUDIT.md](./AUDIT.md).

---

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

---

## Building

Java 21 only — the Morphe patcher (2.9.0) comes from Maven Central, no token needed.

```bash
./gradlew :patches:buildAndroid generatePatchesList
```

Output: `patches/build/libs/patches-*.mpp`

---

## License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Not affiliated with Samsung or Morphe.
