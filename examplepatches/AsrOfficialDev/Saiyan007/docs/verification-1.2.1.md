# Saiyan007 1.2.1 verification

Built with the repository's `build-local.ps1`, targeting Morphe Patcher **2.1.0**.
All patches were applied using Morphe Desktop **1.20.0** with `--validate`.

## Supplied app versions

| App | Package | Version / code | Minimum Android API | Input |
| --- | --- | --- | --- | --- |
| Shima | `com.piyush.island` | `0.7.0` / `18` | 32 | XAPK: base and MDPI split |
| Shima | `com.piyush.island` | `0.4.0` / `7` | 32 | XAPK: base and MDPI split |
| SevenGrid | `app.sevengrid` | `1.5.2` / `80` | 24 | XAPK: base, ARM64, and MDPI splits |
| Sensu | `com.piyush.pie` | `0.1.1` / `3` | 32 | APK |

## Results

### Shima 0.7.0 (18)

- Patch application succeeded and produced a standalone APK with valid Android
  APK v2 signature (`com.piyush.island` `0.7.0` / `18`, min API `32`).
- Preserved **3,834** DEX classes and **20,969** method signatures.
- Exactly **18** method bodies changed:
  - Pro initialization (`Li\u0342;-><init>(Landroid/content/Context;)V`): cleared
    both the unpurchased (`4096`) and stale-confirmation (`65536`) initial state
    writes to `0`.
  - Pro refresh (`Li\u0342;->a\u0302(I)V`): forced state argument to `0`.
  - **12** inline feature/integrity gates: replaced each join-point `or-int` /
    `or-int/2addr` with `const/16 ..., 0`.
  - **4** installer-source methods (`5` lookups) updated to `com.android.vending`.
- All **2,817** referenced resource paths resolve in the rebuilt APK.

### Regression checks

- **Shima 0.4.0 (7)**: applied `Saiyan007` (4 installer-source lookups, Pro
  initialization, Pro refresh, and 6 local feature gates).
- **SevenGrid 1.5.2 (80)**: applied `SevenGrid Pro` (3 installer-source lookups,
  Pro setter, customer-info mapper, 2 state literals, and Hermes SHA-1 footer).
- **Sensu 0.1.1 (3)**: applied `Sensu Pro` (2 installer-source lookups,
  observable product set, and 34 feature gates across 11 methods).
- Bundle `Saiyan007-1.2.1.mpp` passed JVM and Android DEX entry-point checks.

## Device status

On-device installation and runtime UI testing are pending.
