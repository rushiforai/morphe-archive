# Transit

[Back to the collection](../../README.md)

Package: `com.thetransitapp.droid`

Patch: **Unlock Royale**

## Supported version

Transit **6.4.0**, version code **5129148**. This patch requires Android **12L / API 32** or later.

All three fingerprints and the Application startup layout were checked against the five supplied DEX files. Transit's initialization code contains both the version name and build number. The new APK manifest was not supplied, so its declared minimum SDK was not reverified. The patch retains its API 32 minimum.

Only this Transit version is supported. Each update replaces the previous compatibility target.

Use an original APK matching this version. Morphe can also accept a complete split bundle for the same app version. Select **Ben's Morphe Patches → Unlock Royale** in Manager.

## What changes

- The Royale subscription status getter reports active.
- The patch forces the result of the specific `activate_royale_subscription` check to true, selecting the app's existing active-status path instead of the RevenueCat lookup. It derives the destination register from the matched instruction.
- The patch writes the Maps key directly into the APK manifest.

These changes affect local membership checks. They do not purchase a subscription, change server-side entitlements, or guarantee every online feature. Device testing, including map rendering, is still required.

## Google Maps

Leave **Google Maps API key** blank to use the bundled key. A compatible custom key takes precedence. Remove the separate Transit Maps add-on before patching the original APK again. Clearing the cache and force stopping the app cannot change the installed manifest.

The default key is public in the bundle. Both the default and any custom key are readable in the resulting APK. Google Maps must authorize the app package and its actual signing certificate. The patch no longer intercepts package queries or changes cached application metadata.

If the map stays blank, check Android logs for Google Maps authorization errors. Redact keys before sharing logs.

## Attribution

Adapted from the [Transit patch and TransitHelper in rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches/tree/92c0fca0ae103a419c7fc61f9c5b8b38b7d6b82a/patches/src/main/kotlin/app/template/patches/thetransit), with updates for 6.4.0 and Morphe Patcher 2.8.2. The previous helper used [LSPosed AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass).

See the repository's [license](../../LICENSE) and [notices](../../NOTICE).
