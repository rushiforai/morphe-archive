package app.worldboxmenu.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_WORLD_BOX = Compatibility(
        name = "WorldBox - Sandbox God Sim",
        packageName = "com.mkarpenko.worldbox",
        apkFileType = ApkFileType.APKS,
        // Compatibility requires 0xRRGGBB format: the alpha byte must be 0x00
        // (an 0xFF-prefixed value fails init with "must be 0xRRGGBB format").
        appIconColor = 0x10B981,
        targets = listOf(
            // Hook targets verified against the 0.51.4 (725) APKM bundle.
            // "Experimental" because the premium patch fakes ownership at the
            // Java billing layer while WorldBox's entitlement check is native
            // C# — device confirmation pending.
            AppTarget(
                version = "0.51.4",
                isExperimental = true
            )
        )
    )
}
