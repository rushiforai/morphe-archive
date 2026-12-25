package app.hemk651.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MetaCompatibilities {
    private fun target(
        name: String,
        packageName: String,
        color: Int,
        apkFileType: ApkFileType = ApkFileType.APK,
        targets: List<AppTarget> = listOf(AppTarget(version = null))
    ) = Compatibility(
        name = name,
        packageName = packageName,
        apkFileType = apkFileType,
        appIconColor = color,
        targets = targets
    )

    /**
     * Instagram is distributed as split bundles (APKMirror APKM: base plus
     * arch/dpi config splits). The base APK alone carries no native
     * libraries, so patches must prefer the APKM bundle, which keeps the
     * splits (and their `.so` files) with the patched output. A single
     * standalone APK is still accepted.
     *
     * `461.0.0.0.65` is harness-verified (all patches apply and the patched
     * DEX passes dexdump verification; see docs/feature-status.md). The
     * version-agnostic null target stays as the fallback for every other
     * build, newest declared first.
     */
    val INSTAGRAM = target(
        "Instagram",
        "com.instagram.android",
        0xE1306C,
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "461.0.0.0.65"),
            // A null version explicitly declares compatibility with every version.
            AppTarget(version = null)
        )
    )

    val INSTANTS = target("Instagram Instants", "com.instagram.moonshot", 0xE1306C)
}
