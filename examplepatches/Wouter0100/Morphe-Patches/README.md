# Wouter0100 Morphe patches

Personal [Morphe](https://github.com/MorpheApp) patches.

## Patches

| App | Patch | What it does |
|---|---|---|
| Donetick (`com.donetick.app`) | Client certificate (mTLS) | Presents a client certificate from the Android credential storage when the server requires mutual TLS. |

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/Wouter0100/Morphe-Patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Donetick**](PATCHES.md#donetick-comdonetickapp) | 1 | `1.2.81` | [`com.donetick.app`](https://play.google.com/store/apps/details?id=com.donetick.app) |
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

## Development

Builds need a GitHub token with `read:packages`, because the Morphe Gradle plugin comes from GitHub Packages.

- Local: put `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`, then run `./gradlew :patches:buildAndroid`.
  The bundle is written to `patches/build/libs/patches-*.mpp`.
- CI: `release.yml` builds on every push and creates a release for `feat:` and `fix:` commits
  (pre-releases on `dev`, stable releases on `main`).

Use semantic commit messages (`feat:`, `fix:`, `chore:`).

## License

GPLv3, see [LICENSE](LICENSE) and [NOTICE](NOTICE).
