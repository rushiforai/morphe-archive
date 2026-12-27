# Battery Guru analysis

## Supported build
- `com.paget96.batteryguru` 2.5.1.5 (750), Android 12L / API 32+. The patch changes only DEX code. ARM64 and ARMv7 are declared, as no other ABI split was analyzed.
- Original with ARM64 and English only: XAPK, SHA-256 `36c050f184fd3e77d1bc4c3ac715fd1acf81ae2b8f7114a54d348ad53d400dc8`.
- Original with ARM64, ARMv7 and the other languages: APKS, SHA-256 `79ad21667f26373769b67c58c5549cdf87787cda4cfd9305b4e113bd12f60d73`. It has the same DEX files and needs only API 29. API 32 is declared because the XAPK needs it.

## Unlock premium
One R8-renamed class in `classes2.dex` handles billing. It builds the list of weekly, monthly and yearly subscriptions in its constructor, which is how the patch finds it. Its only `(Boolean)V` method posts the Premium state to a LiveData, for subscriptions and for passes earned with rewarded ads. The screens, the ad gate and the always-on display observe it, and the ad gate also saves it as `last_known_subscribed`, which nothing reads. The rewarded pass preferences are only read through the billing class, for the pass cards on the dashboard and the Premium screen.

The patch makes that method always post true and calls it from the constructor. The second part is needed because the app publishes nothing when billing never connects and there is no rewarded pass. Purchases and stored preferences of the billing class stay as they are.

The app has no local signature check that blocks a re-signed build. It does send a hash of its signing certificate when it registers the device at `batterymentor.com/api/devices`, so the server can tell that it was re-signed.

`libCrashGuard.so` looks like a crash handler: its names are about POSIX signals and it has no signature strings. It was not disassembled.

## Updating
1. `BillingConstructorFingerprint` still finds the billing class, and that class still has one `(Boolean)V` method, which posts the state that the screens observe.
2. Nothing else writes that LiveData, and no feature reads the pass preferences or the subscription state around it.

## Not tested
- Everything on a device: Premium screens and features, ads, the always-on display, startup without Play services, and what still works after re-signing (purchases, Google sign-in).
