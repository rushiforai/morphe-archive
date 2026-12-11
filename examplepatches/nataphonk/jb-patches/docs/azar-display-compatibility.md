# Azar default-display false positive

## Observed failure

The test device is a Xiaomi 12 Pro (zeus, model 2201122G) running a custom Android 16 ROM. Its display 0 is INTERNAL, named `Built-in Screen`, and has `FLAG_PRESENTATION` (8). No active MediaProjection session was reported during the diagnosis.

Azar 7.16.0 (3050, arm64-v8a) displayed `invite_match_recording_unavailable_popup`. Its mirroring detector scans `DisplayManager.getDisplays()` and tests `Display.getFlags() & 8`. The existing model-specific exception skips displays matching the default display's name. The remotely configured exception list omitted this phone model.

Appending the model to local preferences did not resolve the user's test: startup restored the list. This repository therefore patches the display scan directly instead of continually rewriting preferences.

## Scope

The patch adds a `getDisplayId() == 0` guard before the existing flags test and jumps to the existing next-display loop instruction. It reuses the existing scratch register. External displays and the rest of this detector retain their original logic; other recording checks are untouched.

The fingerprint uses platform API calls and instruction structure, not obfuscated application class names. It must resolve uniquely. It intentionally fails on unsupported layouts rather than silently skipping the patch.

## Validation

- Official Morphe Patcher 2.8.2, using Morphe Desktop 2.6.3: `--validate` resolves one method, patches successfully, and rebuilds one changed class out of 38,190.
- App target metadata matches version 7.16.0, code 3050, arm64-v8a, minimum SDK 32.
- Actual-APK regression check confirms the inserted guard, reused registers, existing next-display destination, and preservation of original instruction sequence and non-branch operands.
- Signed test APK passes `apksigner verify`.
- On-device mount and actual process APK hash verified. KernelSU initially removed the mount in the app namespace; an Azar-only module-unmount exemption fixed visibility without granting root. After the user confirmed success, the version-guarded mount module was enabled at boot; reboot behavior is not yet tested. Successful patch visibility alone is not an end-to-end test.
- The user confirmed that the previously failing action works with the patch. No video match was initiated automatically.

Stock Xiaomi ROM behavior has not been established. The results do not prove that every affected device has this exact cause or that this patch removes every recording warning.

## Distribution

Distribute source and the patch bundle only. Do not commit APKs, preferences, account information, or private keys. A community directory submission should describe the verified target and remaining limits, rather than promise compatibility with untested versions.
