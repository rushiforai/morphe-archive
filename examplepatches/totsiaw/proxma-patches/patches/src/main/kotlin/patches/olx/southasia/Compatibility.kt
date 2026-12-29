package patches.olx.southasia

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * OLX India (`com.olx.southasia`) — a different codebase from `com.olx.pk`, not a rename.
 *
 * Deliberately a sibling of `patches.olx.COMPATIBILITY_OLX` rather than a widening of it: the
 * Pakistan entry must keep rejecting this app (its `version = "18.8.0"` / `minSdk = 32` targets
 * describe that build only).
 *
 * Values verified against the APK handed over in totsiaw/proxma-patches#24 (comment #4),
 * sha256 `4e1dd7c1ce53cc9b256278d8ebaba8b49edecb5ae1fad85664ae3146dfd729c6`, 37,350,722 bytes:
 *
 * ```
 * $ aapt dump badging olx-southasia-20.07.001.apk
 * package: name='com.olx.southasia' versionCode='20007001' versionName='20.07.001'
 * sdkVersion:'23'
 * targetSdkVersion:'35'
 * application: label='OLX India'
 * ```
 *
 * 20.12.005 (totsiaw/proxma-patches#83) is a Play split bundle, base + config.arm64_v8a +
 * config.mdpi + config.tvdpi:
 *
 * ```
 * $ aapt2 dump badging base.apk
 * package: name='com.olx.southasia' versionCode='20012005' versionName='20.12.005'
 * sdkVersion:'29'
 * targetSdkVersion:'36'
 * $ aapt2 dump xmltree --file AndroidManifest.xml base.apk
 * A: android:requiredSplitTypes="base__abi,base__density"
 * ```
 *
 * The base declares `requiredSplitTypes` and `com.android.vending.splits.required`, so a patched
 * base APK installed on its own fails with INSTALL_FAILED_MISSING_SPLIT. `APKM` tells Morphe
 * Manager to fetch the bundle and merge the splits before patching (the inDrive fix, issue 73).
 * `APKM` rather than `APKM_REQUIRED`: 20.07.001 shipped as a single universal APK, and a
 * pre-merged APK must stay accepted.
 */
internal val COMPATIBILITY_OLX_SOUTHASIA = Compatibility(
    name = "OLX India",
    packageName = "com.olx.southasia",
    apkFileType = ApkFileType.APKM,
    // OLX brand teal, justified from this build rather than copied off the .pk entry:
    // color/adpv_unselected_tab_text_color = #cc002f34, color/abundance_bar_color = #33002f34.
    appIconColor = 0x002F34,
    // emptySet() = accept any signing key, so Manager lists an installed OLX India as patchable.
    signatures = emptySet(),
    targets = listOf(
        AppTarget(
            // base.apk `sdkVersion: '29'`.
            version = "20.12.005",
            minSdk = 29,
        ),
        AppTarget(
            // minSdk is this APK's own `sdkVersion: '23'` — not the 32 of the .pk build.
            version = "20.07.001",
            minSdk = 23,
        ),
    ),
)
