package app.bitlifemenu.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BITLIFE = Compatibility(
        name = "BitLife - Life Simulator",
        packageName = "com.candywriter.bitlife",
        apkFileType = ApkFileType.APKS,
        // Compatibility requires 0xRRGGBB format: the alpha byte must be 0x00
        // (an 0xFF-prefixed value fails init with "must be 0xRRGGBB format").
        appIconColor = 0x7C3AED,
        targets = listOf(
            // Hook targets verified against the 3.29.0 XAPK (see
            // README.md). "Experimental" because the premium patch
            // hooks the Java billing layer while BitLife verifies
            // entitlement in native code — device confirmation pending.
            AppTarget(
                version = "3.29.0",
                isExperimental = true
            )
        )
    )
}
