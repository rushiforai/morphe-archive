# StepsApp analysis

## Supported build
- Package: `com.stepsappgmbh.stepsapp`, version `6.21.1` (version code `448`), ARM64 and ARMv7, Android 12L / API 32+
- Original archive SHA-256: `d20618598a45e2e7bb82ed07435015d86cff64af7e518ae01c6d8f2b8d8c7df1` (base APK: `d10de417e69861b2f6c3ba8400ec7320094c25c342cb0ffc2ee8f12198aec58b`)
- APKPure XAPK: base APK plus three split configuration APKs (ARM64, English and hdpi); target SDK 37.
- Universal archive: APKCube APKS `StepsApp-Step-Counter_6.21.1_apkcube.apks` (SHA-256 `0d5ab2853d807f07d0776d5a2e692c3dbadd18a0bf0511c491fbb33c2bd355ec`) with ARM64, ARMv7, language and density splits. Its DEX files, startup asset and ARM64 libraries are identical to the XAPK's. Its base manifest declares API 29, but the supported minimum stays at API 32.
- ARMv7 libraries: `libpairipcore.so` `27b0d71eb7f943377f094ca920bdd9450f03e9be3af3db594f6e236bb694b5b8`, wrapped toolkit `648dea3b312d7bca1ae5bbff25736ebbe7d721950bbcfd20dce5458d9038f079`. As on ARM64, only the toolkit links `libpairipcore.so`, and the official replacement exports the same JNI functions.
- Profile pins four DEX files, startup asset `assets/aUzqeVOgEWTbZYdx` (393,246 bytes, SHA-256 `ba8b77cd16739048f4cd6f8ad0d5a4cdd2ae3946ac10ff091607f876f218b024`), `libpairipcore.so` and the wrapped RenderScript toolkit. Package, version and build code must match before editing.
- Embedded lifecycle DEX: offset 343,755, 17,116 bytes, SHA-256 `6f86a7ac8c8be7f502aef6a7a4977577bb94f9059991eb832ec9bda50db690b3`; reconnects 11 lifecycle wrappers.
- Restoration uses Cloudy 0.7.1 (ARM64 `c0422aaaceeda2c60585256e3fdfaf3130e90753bb32b02986e753a531bf21a0`, ARMv7 `d79dfb9a96a35199998b442915af93be3ad10cb99040881783875ae5ad4ee667`), removes the 26 VM programs and `libpairipcore.so`, and restores every analyzed ABI in the archive. Libraries for other ABIs are deleted.

## Patches
- **Unlock premium** — unlocks Ultra features with lifetime access. Selected by default: yes.

## Validation
- Verified: `STEPSAPP_TEST_ARCHIVE="$PWD/.work/stepsapp-6.21.1/original.xapk" ./gradlew build generatePatchesList --no-daemon` passed the suite (255 tests, 0 failures; 18 unrelated external-archive tests skipped), including all 7 StepsApp tests and the real-archive integration test. The generated catalog lists only 6.21.1 (448), minSdk 32.
- The startup asset's 32 string-holder tables have 1,456 fields. Every recovered field name matches the new DEX definitions; unique matching selects the 32 value tables. The archive test checks `android.intent.action.VIEW` at `Landroidx/coordinatorlayout/widget/ek/IUZmAn;->EEhNIsC`.
- All 20 protected SDK callbacks were remapped to the new classes and VM assets. The AndroidX Glance package-replacement synthetic lambda `Ls49;->invoke(Ljava/lang/Object;)Ljava/lang/Object;` dispatches cleanup at case 22 (`0x16`); the audio becoming noisy callback still dispatches branch 11 of `Ls1;->run()V`. The unmanaged Glance receiver body now calls `Lsxg;->l(I)V` and `Lmx0;->j(Ljava/lang/String;)V`.
- Premium getters are `Lm9h;->M()Lzsf;` (SubscriptionTier) and `Lm9h;->L()Lvic;` (ProType), reading settings fields `g1` and `h1`. The entitlement writers `Lprc;->b(Lzsf;Lvic;Ldn3;)Ljava/lang/Object;` and `Lwah;->w(Lzsf;Lvic;Ldn3;)Ljava/lang/Object;` preserve their coroutine bodies and completion behavior. This does not create a store purchase or remote entitlement.
- A complete pinned Morphe Desktop run with only `Unlock premium` selected succeeded, applying the hidden restoration dependency and rebuilding the merged APK (`65` classes changed), with no failed patches. The output signed and verified with personal certificate `bc82fb0bbbb0e931e5d38891f7d4f147b331b4c9dc577cc5b906a9a74648e289`, contains no `libpairipcore.so` and no VM program assets, retains nine uncompressed ARM64 libraries, and contains the exact pinned Cloudy 0.7.1 toolkit hash.
- Not verified: ARMv7 has not been run on a device. No ADB device was attached; startup, on-device Premium persistence, physical step counting, widgets, completed exports and background callback behavior remain unverified on 6.21.1.
- Local artifacts (ignored): `.work/stepsapp-6.21.1/premium-unsigned.apk` `8f9363bafab227dcb1e5f6859f61c02edd95a0c9f0e6d2978d58b26c85eb7aea`; `.work/stepsapp-6.21.1/premium-signed.apk` `e31749962d3ace14328c4b52a4c3a20484a6f68874bab322c94ed5b5152a9b90`.

## Testing an update
STEPSAPP_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew test --rerun-tasks
