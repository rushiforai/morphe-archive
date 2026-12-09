# Météo-France (`fr.meteo`)

## Patch

`Skip startup full-screen ads` attempts to skip selected Google Mobile Ads
app-open and interstitial display calls. Banner and native ad views are not
modified. Interstitials at other points in the app may also be skipped if they
use the same SDK methods.

## Compatibility

- Android package: `fr.meteo`
- Declared target version: `8.8.0`
- Verification: **experimental; not verified against the actual APK/DEX**

The patch currently matches documented SDK method signatures, not a confirmed
Météo-France call site. If the patch reports that no supported `show()` call was
found, inspect the exact stock APK with JADX/apktool and update the method
fingerprints. Do not remove the failure check just to make the patch appear to
succeed.

After applying, test startup, weather data, location, notifications, widgets,
and navigation. Reinstall the official APK to revert.

This patch is unofficial and is not affiliated with Météo-France, MorpheApp, or
Google.
