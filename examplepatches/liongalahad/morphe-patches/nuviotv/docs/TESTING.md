# Testing

## Layers

1. Unit: extension runtime behavior, settings, storage, subtitle detection and playback contracts.
2. Application: hash the official APK, build `.mpp`, select one patch in exclusive mode, and require all fingerprints to resolve once on all five declared variants: x86, x86_64, universal, arm64-v8a and armeabi-v7a.
3. Inspection: verify initialization provider and metadata in the manifest, the selected patch’s classes and hooks against its inspection manifest.
4. Phone Manager: add the public GitHub source on `Pixel_10`, select one patch, export using the dedicated test key policy, and install the result on the TV target.
5. TV AVD: install/launch on `Television_4K`; collect logcat, screenshot, UI hierarchy, device facts, patch result, input/bundle digests, and the manual checklist.
6. Real Android TV: install, D-pad navigate, check persistence through force-stop/reboot, run Media3 playback/seeking/track changes, and record exact device/version/ABI results.

## Commands

```powershell
.\scripts\build.ps1 -Patch sdh-marking
.\scripts\patch.ps1 -Patch sdh-marking
.\scripts\patch.ps1 -Patch sdh-marking -Abi universal
.\scripts\test.ps1 -Patch sdh-marking -Device tv
.\scripts\test.ps1 -Patch sdh-marking -Device tv -Asset universal
.\scripts\test.ps1 -Patch sdh-marking -Device phone
.\scripts\test.ps1 -Patch sdh-marking -Device real -Serial <adb-serial>
.\scripts\verify-all.ps1
```

`test.ps1` automates preparation and evidence but leaves behavioral checkboxes unchecked. A human must verify actual subtitle rendering and D-pad navigation. Real-device uninstall is never implicit; `-ReplaceOfficial` is required when signatures conflict.

## Validation reports

- [NuvioTV 1.1.1 stable target, emulator results and APK verification](../testing/VALIDATION_1.1.1.md).

These reports distinguish emulator coverage from outstanding physical-TV acceptance.
