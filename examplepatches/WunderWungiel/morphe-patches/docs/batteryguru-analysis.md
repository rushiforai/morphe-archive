# Battery Guru analysis

## Supported build
- `com.paget96.batteryguru` 2.5.1.6 (751), Android 12L / API 32+. The patch changes only DEX code, so all four ABIs are supported.
- Original with all ABIs (120-480 dpi): APKM, SHA-256 `1686013d6aacccddc540aebe8c5f44ff76f3489e5ef28fef37e4fa64fcff56b3`.
- Original with all ABIs (160-640 dpi): APKM, SHA-256 `117cf262f4a27d579388c3f00eca9bbca80471bacf805320732de04c291e94f1`. It has the same DEX files and needs only API 24. API 32 is declared because the 120-480 dpi archive needs it.

## Unlock premium
One R8-renamed class in `classes2.dex` handles billing. It builds the list of weekly, monthly and yearly subscriptions in its constructor, which is how the patch finds it. Its only `(Boolean)V` method posts the Premium state to a LiveData, for subscriptions and for passes earned with rewarded ads. The screens, the ad gate and the always-on display observe it, and the ad gate also saves it as `last_known_subscribed`, which nothing reads. The rewarded pass preferences are only read through the billing class, for the pass cards on the dashboard and the Premium screen.

The patch makes that method always post true and calls it from the constructor. The second part is needed because the app publishes nothing when billing never connects and there is no rewarded pass. Purchases and stored preferences of the billing class stay as they are.

The app has no local signature check that blocks a re-signed build. It does send a hash of its signing certificate when it registers the device at `batterymentor.com/api/devices`, so the server can tell that it was re-signed.

`libCrashGuard.so` looks like a crash handler: its names are about POSIX signals and it has no signature strings. It was not disassembled.

## Updating
1. `BillingConstructorFingerprint` still finds the billing class, and that class still has one `(Boolean)V` method, which posts the state that the screens observe.
2. Nothing else writes that LiveData, and no feature reads the pass preferences or the subscription state around it.

## Not tested
- Everything on a device: Premium screens and features, ads, the always-on display, startup without Play services, and what still works after re-signing (purchases, Google sign-in). ARMv7, x86 and x86_64 have never run on a device.
