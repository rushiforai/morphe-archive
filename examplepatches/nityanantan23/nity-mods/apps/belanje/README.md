> This app is included in [Nity Mods](../../README.md). Use the combined source for new installations.

# Nity Mods for Belanje

Experimental Morphe patch for **Belanje 5.7.0 (151)**.

The 0.2 beta replaces the standalone QR dialog with controls inside Belanje's React Native screens and adds **More → Nity Mods**.

## Select patches in Morphe

Beta.5 exposes seven separate patch checkboxes. All are selected by default; uncheck the optional features you do not want before patching.

| Patch | Required patches |
| --- | --- |
| Nity Mods menu | None |
| DuitNow QR storage | Nity Mods menu |
| Payment reminder QR | DuitNow QR storage, Nity Mods menu |
| Bill split QR controls | DuitNow QR storage, Nity Mods menu |
| Personal premium flags | Nity Mods menu |
| Business premium flags | Nity Mods menu |
| Remove local plan limits | Nity Mods menu |

Dependencies are included automatically. Unselected optional features cannot be enabled by the in-app settings switch. Only selected feature menus appear under More → Nity Mods. Personal and Business are independent; enabling one preserves any existing paid access to the other. The limits patch is separate from both plan flags.

## Menus

- **DuitNow QR:** upload, preview, change or remove a saved bank/e-wallet QR.
- **Payment reminders:** show/hide inline QR controls and choose the attachment default.
- **Bill splits:** show/hide the QR shortcut. The existing WhatsApp sharing behavior stays unchanged.
- **Local premium flags:** enabled by default as requested; can be turned off. This changes client-side feature gates only. It does not create a subscription or grant server-enforced quotas or permissions.
- **About Nity Mods:** version, compatibility and test status.

[Full feature catalog and possible additions](FEATURES.md).

## Install this beta

Repository: `https://github.com/nityanantan23/nity-mods`

Enable **pre-release** for this patch source in Morphe Manager to use the dev branch's beta metadata. Stable remains v0.1.0; the itemized patches are on the beta/dev source. The beta MPP can also be loaded manually in Morphe Desktop.

Use the original supported APK, not a previously patched APK. The supplied file is a split-install base and requires the matching ABI/density APKs. No full installer or original APK is distributed here.

## Compatibility

- Original bundle SHA-256: `39583ecec5b86d9433aed9158f0261d17435d5d19ae8a2932a10000e5df91158`.
- Android 7/API 24 or newer for the native helper; compatible Morphe Patcher 2.8.2+ required.
- The patch disables downloaded Expo JavaScript updates so they cannot replace the embedded changes.
- English and Malay More-section anchors are supported.

The beta.3 startup fix has been confirmed on a phone; beta.5 selection combinations still need phone confirmation. Actual rendering, gallery selection, dark mode, accessibility and attachment handling need testing on a device. The compiled UI delta is exact-build-specific and rejects a different app bundle.

## Build

Requirements: Python 3.9+, JDK 21+, Android SDK platform/build-tools, javac and jar.

```sh
python3 scripts/build_mpp.py --out nity-mods-0.2.0-beta.5.mpp
node tests/ui.test.cjs
```

The public Morphe Desktop JAR and Gson dependency are checksum-pinned. Kotlin is supplied by the Gradle 9.9.3 distribution. GitHub Packages credentials are not required.

The generated `nity-ui.delta.gz` contains copy/edit instructions, new UI code and changed bytecode metadata, rather than the full original app bundle. Source UI edits require regenerating this delta from the original APK before building:

```sh
python3 -m venv .local/hermes-env
.local/hermes-env/bin/pip install hermes-dec==0.1.8
.local/hermes-env/bin/python scripts/prepare_ui_delta.py /path/to/original/Belanje.apk
```

The optional Apktool builder is retained from the first release but generates the old reminder-only patch. Use the MPP build for Nity Mods.

## Validation

- Java/native helper, Kotlin patch and Android DEX compilation.
- UI tree tests for menu placement, reminder insertion, unchanged bill-split WhatsApp handler and premium-toggle behavior.
- Independent Personal/Business plan selection, preserved existing paid access, and all 64 optional feature combinations.
- Independent Hermes parser verifies the string tables, relocated function offsets, branches and footer hash.
- Six original function bodies change: More, reminder composer, bill-split sheet, local plan hook, local limits hook and reminder share handler.
- Official Morphe patch application checked against the supplied original base APK.

## License

GPL-3.0; see LICENSE and NOTICE. Third-party experimental patch, not an official Belanje or Morphe release. No personal QR image, bank details or original APK is included.

### Startup regression test

Beta.3 fixes unsafe register allocation in the earlier UI injector. New locals are placed before the original registers so outgoing function arguments and VM metadata keep their correct positions.

With `hermes-dec==0.1.8` and Hermes v0.13.0 (HBC96) built from upstream commit `4b3bf912cc0f705b51b71ce1a5b8bd79b93a451b`:

```sh
python tests/hermes_registers.py /path/to/hermes /path/to/hermesc
```

This executes a compiled fixture through the production injector and checks calls with five arguments, return values, exceptions, and cached initialization. The previous register layout reproduces a runtime TypeError; the corrected layout passes. This is a Hermes VM regression test, not Android device validation.
