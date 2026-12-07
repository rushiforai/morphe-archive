# Surfline (`com.surfline.android`)

## Target Info
- **Package**: `com.surfline.android`
- **Target Version**: `13.3.2`
- **Bundle Type**: `.apkm` (multi-split bundle: `base.apk` + `split_config.arm64_v8a.apk` + density + locale splits)

## How the Patch Works
Surfline validates 16-day forecasts and Smart Cam insights **server-side** via your account's OAuth token (`services.surfline.com`), so spoofing the global Premium tier causes the server to reject forecast requests (`days=16`).

Instead, **Ad-Free & Premium Cams** patches only camera and ad gates in `EntitlementsManager` (`Lw53;` in v13.3.2):
1. **`AdFreeCamAccessFingerprint`** (`Lw53;#h` in v13.3.2): returns `true`, removing pre-roll video ads on live surf cams.
2. **`FeatureAccessFingerprint`** (`Lw53;#g` in v13.3.2): returns `true` for `CAMS`, `PREMIUM_CAMS`, and `FORECAST_CAMS` (unlocking Premium-only cameras) and returns `false` for `HOME_SUPERHEADER_AD`, `HOME_BANNER_AD`, `BRAND_PARTNERS_FOOTER`, `CAM_PREVIEW_PAYWALL`, and `FREEMIUM_FORECASTER_CONTENT_PAYWALL`, while leaving forecast day counts and server-gated entitlements untouched so 5-day forecasts and spot data load normally.
3. **`extractNativeLibsPatch`**: sets `android:extractNativeLibs="true"` in `AndroidManifest.xml` for 16 KB page-size device compatibility.

## Local Patch & Install
```bash
# Drop the .apkm into apps/surfline/apks/ (or pass --input /path/to/surfline.apkm)
./scripts/patch-app.sh surfline --install
```

## Updating for a New Surfline Version
1. Update `TARGET_VERSION` in `patches/src/main/kotlin/app/surfline/patches/shared/Constants.kt`.
2. Run `./scripts/patch-app.sh surfline --input /path/to/new_surfline.apkm` — both fingerprints match unobfuscated log strings and enum names (`Enum.name()`), so they survive R8 renaming.
