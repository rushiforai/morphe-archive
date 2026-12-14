# Adrianoowo's Morphe Patches

Custom [Morphe](https://morphe.software/) patches for various Android apps.

## Add to Morphe

- **One-click add:** https://morphe.software/add-source?github=Adrianoowo/morphe-patches
- **Manual repository URL (Morphe Manager / Morphe Desktop):**
  ```
  https://github.com/Adrianoowo/morphe-patches
  ```

## Included Patches

### Creative (`com.creative.apps.creative`)

- **Tested version:** `2.11.08` (`versionCode: 21108`, `minSdk: 29`)

| Patch | Description | Default |
| --- | --- | --- |
| **Force enable ANC controls** | Bypasses faulty in-ear/TWS checks blocking ANC controls (e.g. Aurvana Ace 3) and always sends ANC mode commands on slider release. | Yes |
| **Allow single-earbud controls** | Removes "Both Earbuds Required" restrictions on Equalizer, Super X-Fi, and Mimi so controls work with one earbud or out-of-sync TWS state. | Yes |
| **Bypass Sound Personalization sign-in** | Allows using Mimi Sound Personalization without signing in to a Creative account by using the built-in anonymous Mimi profile. | Yes |
| **Disable sign-in prompt** | Prevents the Creative app from automatically launching the sign-in screen on startup while keeping manual sign-in available. | Yes |
| **Disable update dialogs** | Disables recurring app update and firmware update popup prompts while keeping manual firmware checks working. | Yes |
| **Disable telemetry and analytics** | Disables Creative event tracking, screen view logging, and background analytics network uploads. | Yes |
| **Enable app data backup** | Enables Android app data backup in `AndroidManifest.xml` so custom EQ presets and settings can be backed up. | Yes |

## Adding Patches for More Apps

Each target app lives under its own package in `patches/src/main/kotlin/app/adrianoowo/patches/<app>/` (with universal patches under `all/`), sharing common `Constants.kt` / `Fingerprints.kt` definitions per app.

## Building from Source

```bash
./gradlew :patches:buildAndroid
```

On Windows:

```powershell
.\gradlew.bat :patches:buildAndroid
```

The compiled patch bundle is output to `patches/build/libs/`.

## License

This project is licensed under the [GPLv3](LICENSE).
