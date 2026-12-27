package patches.mtisland

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_MT_CAPSULE = Compatibility(
    name = "Material Capsule",
    packageName = "com.pryshedko.mtisland",
    // The Play release is a split bundle (base + config.arm64_v8a / config.armeabi_v7a + language
    // and density splits for 20.9); Morphe merges the splits before patching, so an XAPK or a
    // plain merged APK both work.
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xFF0045, // Material Capsule crimson
    // emptySet() = accept any signing key, so Manager lists an installed Material Capsule as patchable.
    signatures = emptySet(),
    targets = listOf(
        // 20.9 (versionCode 209, minSdk 32): verified against the Play-signed 43-split XAPK
        // (material-capsule-20-9.xapk, sha256 f6d37973f30355d8dbefefbe55d3aec96f981d4fc48ff599ff72d3409f56f253).
        // R8 names rotated since 20.8 (store g32, flow lambda c32, collector u13, billing x30);
        // every anchor is a shape or string literal, so the patch code is unchanged between them.
        AppTarget(
            version = "20.9",
            versionCode = 209,
            minSdk = 32,
        ),
        // 20.8 (versionCode 208, minSdk 32): verified against the Play-signed 4-split XAPK
        // (Material_Capsule__Island-Style.xapk, sha256 cb77527ea59c762ae5cbfcc3e0ed5b4cdd636350688e206e221bce5bc7635881).
        // R8 names here: store t22, flow lambda p22, collector s03, billing u30.
        AppTarget(
            version = "20.8",
            versionCode = 208,
            minSdk = 32,
        ),
    ),
)
