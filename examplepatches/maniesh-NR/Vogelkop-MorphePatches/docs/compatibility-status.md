# Opera compatibility and open issues

Updated 21 December 2026

**[v1.3.1](https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases/tag/v1.3.1) is the latest published Morphe bundle.** The [published patch list](../patches-list.json) identifies target versions. A listed version can still fail during installation or launch. The custom v14 APK is a separate project track.

## Startup reports

- [#1 · Force close](https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/1) needs the browser variant, version and Android version to narrow down the failure.
- [#4 · Broken startup](https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/4) was reproduced on Opera Stable 103.3.5234.91185 on Android 16. OperaApplication could not extend a final SignatureHookApp. With the corrected extension and nine applicable patches, the app stayed in the foreground at the welcome screen for 35 seconds. Post-onboarding behavior was outside that test.

If you encounter either problem, add the relevant version and patch details to the matching issue. A log is optional. Please do not upload a full logcat, a browser profile or a private download link.

## Experimental builds

[Draft PR #8](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/8) tests selected patches on newer APKs. These results apply only to those builds on disposable ARM Android environments. They do not resolve the Android 16 report.

| Variant and version | Android 12 | Android 15 |
|---|---|---|
| Stable 105.1.5290.92006 | Stock and patched builds crashed at the same native location | Launched and rendered an HTTPS page |
| Beta 105.1.5290.91889 | Native crash | Launched and rendered an HTTPS page |
| Mini 99.8.2254.3041 | Local browsing worked after restart. Live HTTPS failed | Local browsing worked after restart. Live HTTPS failed |
| GX 3.3.19 | Launched and rendered an HTTPS page | Launched and rendered an HTTPS page |

The network test allowed only example.org over HTTPS. Mini showed a connection error. A stock comparison on a network that supports Mini's usual transport is still needed. The Android 12 crashes also need a physical-device comparison.

All four browsers showed ad blocking enabled in successful test sessions. That check alone cannot establish which requests are blocked. On the corrected Mini build, all six optional data-sharing switches were off without manual changes after accepting the mandatory terms. Earlier experimental builds could enable sharing during that step. Avoid testing wallet-related options on any profile with funds or wallet access.

## Feature requests

[External download managers (#7)](https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/7) are under consideration. A first version could offer a chooser for public HTTP(S) downloads, keep the built-in downloader as a fallback and avoid forwarding cookies or authorization headers. This feature has not shipped.
