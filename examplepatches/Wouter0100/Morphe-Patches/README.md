# Wouter0100 Morphe patches

Personal [Morphe](https://github.com/MorpheApp) patches.

## Patches

| App | Patch | What it does |
|---|---|---|
| Donetick (`com.donetick.app`) | Client certificate (mTLS) | Presents a client certificate from the Android credential storage when the server requires mutual TLS. |
| Dawarich (`app.dawarich.Dawarich`) | Client certificate (mTLS) | Same, for the Dawarich location tracking app (API, background uploads, map tiles and WebViews). |

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/Wouter0100/Morphe-Patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Dawarich**](PATCHES.md#dawarich-appdawarichdawarich) | 1 | — | [`app.dawarich.Dawarich`](https://play.google.com/store/apps/details?id=app.dawarich.Dawarich) |
| 2 | [**Donetick**](PATCHES.md#donetick-comdonetickapp) | 1 | — | [`com.donetick.app`](https://play.google.com/store/apps/details?id=com.donetick.app) |
<!-- PATCHES_END -->

### Donetick: Client certificate (mTLS)

The Donetick app is a Capacitor app: the UI and all API calls run in a WebView, and the home screen
widgets use `HttpsURLConnection`. Neither answers a client certificate request, so the app cannot reach a
server behind `ssl_verify_client on`.

The patch:

1. Adds `onReceivedClientCertRequest` to `com.getcapacitor.BridgeWebViewClient`. The first time the server
   asks for a certificate, the Android certificate picker opens. The chosen alias is remembered and used
   without a prompt afterwards. If the certificate is removed, the app asks again.
2. Adds a content provider that installs a default `SSLSocketFactory` for `HttpsURLConnection` at process
   start, so the widgets present the same certificate.

Certificates come from the Android KeyChain, so the private key never leaves the system credential storage
and nothing is bundled in the APK.

#### Using it

1. Copy your client certificate as a PKCS#12 file (`.p12`) to the phone.
2. Android: Settings > Security > More security settings > Encryption & credentials > Install a certificate >
   **VPN and app user certificate**. If Android cannot read the file, export it again with legacy
   encryption (`openssl pkcs12 -export -legacy ...`).
3. Patch the Donetick APK with Morphe Manager using this patch bundle, and install it.
   The patched app is signed with a different key, so uninstall the Play Store version first.
4. Open Donetick and pick the certificate when Android asks. Add the widgets again if needed.

#### Limitations

- Google sign-in in the patched app may fail, because the APK is signed with another key. Username and
  password sign-in is not affected.
- To choose another certificate, clear the app's storage or remove the old certificate from Android.
- The patch depends on Capacitor's `BridgeWebViewClient`. If a future Capacitor version handles client
  certificates itself, the patch stops with a clear error instead of patching twice.

### Dawarich: Client certificate (mTLS)

The Dawarich app (tested with 2.8 and 2.9; the patch has no version pin and applies to any version) is a React Native app with some native Kotlin code.
All of its HTTP traffic, including the background `UploadWorker` that posts locations to `/api/v1/points`,
goes through OkHttp, which is obfuscated. OkHttp never answers a client certificate request on its own.

The patch:

1. Replaces OkHttp's `Platform.newSslSocketFactory(X509TrustManager)` (found by its signature and its
   `No System TLS: ` error message) with a socket factory that offers the chosen KeyChain certificate.
   Every OkHttp client in the app gets its socket factory from there: React Native `fetch`, the upload worker,
   MapLibre and Glide. Overrides in `Platform` subclasses are replaced too.
2. Adds `onReceivedClientCertRequest` to the react-native-webview `WebViewClient`, like the Donetick patch.
3. Shows the Android certificate picker when `MainActivity` opens and no certificate was chosen yet, or the
   chosen one was removed, because OkHttp has no way to ask for one.
4. Installs the same `HttpsURLConnection` socket factory as the Donetick patch at process start (Fresco).
5. Skips the Google Play license check (`com.pairip.licensecheck.LicenseClient.checkLicense`), which closes a
   re-signed app. This runs as a dependency of the patch.

#### Using it

1. Install the client certificate in Android as for Donetick (VPN and app user certificate).
2. Patch the Dawarich APK with Morphe Manager. The Play Store version is a split APK bundle, so patch the
   full bundle (for example the installed app, or an APKM/XAPK), not only the base APK.
   Uninstall the Play Store version first, because the patched app is signed with a different key.
3. Open Dawarich and pick the certificate when Android asks. Requests made before you picked it fail once;
   pull to refresh or reopen the app.

#### Limitations

- Google sign-in and in-app purchases (RevenueCat) may fail in the patched app, because the APK is signed with
  another key. Sign-in with email and password, or with an API key on a self-hosted server, is not affected.
- The certificate is offered to any server that asks for one, as with the Donetick patch.
- The picker opens on every start until a certificate is chosen.

## Development

Builds need a GitHub token with `read:packages`, because the Morphe Gradle plugin comes from GitHub Packages.

- Local: put `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`, then run `./gradlew :patches:buildAndroid`.
  The bundle is written to `patches/build/libs/patches-*.mpp`.
- CI: `release.yml` builds on every push and creates a release for `feat:` and `fix:` commits
  (pre-releases on `dev`, stable releases on `main`).

Use semantic commit messages (`feat:`, `fix:`, `chore:`).

## License

GPLv3, see [LICENSE](LICENSE) and [NOTICE](NOTICE).
