# MobiOffice analysis

## Supported build
- `com.mobisystems.office` 17.0.61953 (61953), Android 12L / API 32+. The patch changes only DEX code, so all four ABIs are supported.
- Original with all ABIs: SHA-256 `764a0922c8202972a41c9d83108617baadf32786a3775102d39631ca80895f1d`.
- Original with only ARM64: SHA-256 `ec01788af285b4c78cdfe263c7667f2cfaafe1d53b8b8cfed65dd47217d1a5f7`. It has the same code and DEX files and needs only API 29. API 32 is declared because the archive with all ABIs needs it.

## Unlock premium
The license code is obfuscated. In 17.0 `Lyve` is the license state (once `SerialNumber2`) and `dad` the pricing plan (`PricingPlan`). `LicenseLevel` keeps its name; its constants are `a` free, `b` pro and `c` premium.

- **Premium flag.** `Lyve.g` is set to true at the start of the constructor, and its nine other writes are removed, so all 110 reads see true. Changing the values written would not be enough: the app skips the write if a loaded license leaves the flag at its default of false.
- **License level.** `LicenseLevel` stores and returns 2 as the old license type. `isLicenseLevelPremium()` returns true.
- **Pricing plan.** `dad.j(LicenseLevel, Map)` returns premium. `dad.e(String)`, the lookup of a single feature, returns `yes`. The handler of license responses reads it too and therefore sets premium after each response.
- **Trial and purchase.** The trial check `Lyve.x()` and `shouldCheckIfPurchased()` return false. `startAddOnsIfPremiumAndFinish()` returns at once.

**`LicenseLevel.a(String)` must keep returning null for null.** `Lyve.U()` uses it to read the internal `testActivation` setting. If it returned premium, the app would replace the stored license with a test license and show a "Test premium set" toast on every load.

## Updating
1. If a fingerprint no longer matches, start from `SerialNumber2Office.isLicenseLevelPremium`. It reads the premium flag and the level of the pricing plan, which leads to both classes.
2. In the patched DEX files, the constructor must be the only place that writes the flag.
3. Check the callers of the pricing plan's lookup, the trial check and the two `GoPremium` checks again.

## Not tested
A phone or emulator: startup, the Premium label, paywalls, PDF, fonts, add-ons, and whether Premium survives a restart.
