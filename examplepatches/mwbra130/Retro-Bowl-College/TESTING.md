# Patch testing and compatibility

Use these descriptions consistently in pull requests and release notes:

- **Build only:** the patch bundle compiles. Runtime behavior has not been verified.
- **Emulator tested:** the patch was installed and exercised on the stated Android emulator and Android version.
- **Device tested:** the patch was installed and exercised on the stated physical device and Android version.
- **Not tested:** no build or runtime verification was completed.

A successful Gradle build does not prove that a patch works in the target app. App updates can change behavior even when the patch still compiles.

When reporting test results, state the exact app version, Morphe patcher version, bundle version, Android version, and device/emulator model. Do not describe a patch as device-tested unless it was actually tested on a physical device.
