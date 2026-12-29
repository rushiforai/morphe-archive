# Opera compatibility and open issues

**[v1.6.1](https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases/tag/v1.6.1) remains the stable release.** The [tagged catalog](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.6.1/patches-list.json) lists patch targets. Check [v1.7.0 candidate results](v1.7.0-testing.md) separately. The custom v14 APK follows a separate release track.

The [merged v1.7.0 candidate tests](v1.7.0-testing.md#27-december-follow-up-translated-android-11-navigation) confirmed local page execution and storage retention after restart for stock and patched Mini 99.8 and 99.9 on Android 11 with ARMv7 translation. Stock GX 3.3.19 also passed. Patched GX reached its welcome activity. Its navigation result and the Android 16 comparison are still unconfirmed.

For Beta 105, keep native library stripping off and [check the export](check-opera.md). The [v1.6.1 workaround](v1.6.1-testing.md) addresses loss of the ARMv7 engine. Phone startup remains unresolved. For [repeated trust prompts](https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/14), distinguish a first upgrade from a pre-v1.6.1 key from a repeat prompt after trusting the current key. Verify the [fingerprint](release-signing.md) before accepting an update.

## Release and source verification

[v1.5.0 checks](v1.5.0-testing.md) cover the new 1DM routing and offline filter tools. The public key changed. The catalog retains the v1.4.1 limits. That version restricts ten optional changes to Stable 105.1 APK and Beta 105.1 APKM. The catalog comparison covered all 28 entries. Device results below are from earlier runs. No new native ARM verification is claimed.

The [v1.3.1 release](https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases/tag/v1.3.1) still contains the original five assets. The bundle, sources and Javadoc match the [tagged checksums](https://github.com/maniesh-NR/Vogelkop-MorphePatches/blob/v1.3.1/SHA256SUMS.txt).

[PR #5](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/5) and [PR #6](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/6) are now on main. The [integrated build](https://github.com/maniesh-NR/Vogelkop-MorphePatches/actions/runs/51020331364) reproduced the tracked catalog with a stale bundle present. The startup inheritance, DOM, register-type and updater reference checks passed. Updater checks covered six assertions. Two observations describe deferred changes.

## Startup reports

- [#1 · Force close](https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/1) needs the browser variant, version and Android version to narrow down the failure.
- [#4 · Broken startup](https://github.com/maniesh-NR/Vogelkop-MorphePatches/issues/4) was reproduced on Opera Stable 103.3.5234.91185 on Android 16. OperaApplication could not extend a final SignatureHookApp. With the corrected extension and nine applicable patches, the app stayed in the foreground at the welcome screen for 35 seconds. Post-onboarding behavior was outside that test.

If you encounter either problem, add the relevant version and patch details to the matching issue. A log is optional. Please do not upload a full logcat, a browser profile or a private download link.

## Experimental builds

[PR #8](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/8) merged selected patches on newer APKs. These results apply only to those builds on disposable ARM Android environments. The Android 16 startup test above used a different version.

| Variant and version | Android 12 | Android 15 |
|---|---|---|
| Stable 105.1.5290.92006 | Stock and patched builds crashed at the same native location | Launched and rendered an HTTPS page |
| Beta 105.1.5290.91889 | Native crash | Launched and rendered an HTTPS page |
| Mini 99.8.2254.3041 | Local browsing worked after restart. Live HTTPS failed | Local browsing worked after restart. Live HTTPS failed |
| GX 3.3.19 | Launched and rendered an HTTPS page | Launched and rendered an HTTPS page |

The network test allowed only example.org over HTTPS. Mini showed a connection error. A stock comparison on a network that supports Mini's usual transport is still needed. The Android 12 crashes also need a physical-device comparison.

In the [22 December Android 15 run](https://github.com/maniesh-NR/Vogelkop-MorphePatches/actions/runs/51021966995), all three pinned direct APKs passed their checksum, patch application and installation checks. Stable and GX executed a local page, stored a unique value, then returned the same value after a force-stop and relaunch. Mini showed the Android compatibility warning followed by onboarding. The test could not distinguish the license and optional data prompts reliably, so it stopped before navigation. This run did not retest the Beta split set. The earlier Mini results above are from a separate run.

All four browsers showed ad blocking enabled in successful test sessions. That check alone cannot establish which requests are blocked. On the corrected Mini build, all six optional data-sharing switches were off without manual changes after accepting the mandatory terms. Earlier experimental builds could enable sharing during that step. Avoid testing wallet-related options on any profile with funds or wallet access.

## External downloads

[PR #10](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/10) adds an optional per-site manager for public files. The [Android 16 run](https://github.com/maniesh-NR/Vogelkop-MorphePatches/actions/runs/50881600620) tested Stable 103 with nine existing patches plus external downloads and Stable 105 with external downloads alone. Both saved locally when ADM was absent, handed off two distinct ZIP links to a controlled receiver and restored Opera after reset.

## Codespaces follow-up (22 December 2026)

Mini 99.8.2254.3041 passed cold and warm local navigation on Android 11 (ARMv7 translation) after onboarding. A unique localStorage value survived a force-stop and relaunch. Beta 105.1.5290.91889 was patched, signed and installed with all 47 splits, but the ARM build refused to run on the x86 host. The emulator did not support a native ARM64 guest. The previous ARM Android 15 test remains the latest successful Beta navigation result.

The v1.4.0 download DEX (SHA-256 `a5132c604d3efbad57c7af0d63381b8fe124ad6bdcb70433ac796477c87dfe88`) was loaded by a disposable test activity on Android 16. The actual 1DM 21.0 (30271) client offered two aliases. Choosing 1DM launched UrlHandlerDownloader. After first-run setup, both fixture ZIPs transferred, contained the expected payload and appeared exactly once. The manager preference survived a process restart. Stable 103 crashed in libopera.so and Stable 105 refused the x86 host, so direct Opera-to-1DM remains unverified. ADM compatibility is inferred only. The maintainer accepted these limitations for v1.4.1; fresh native ARM tests remain follow-up work.
