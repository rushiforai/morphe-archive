package app.morphe.patches.xphero

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.xphero.shared.Constants.XP_HERO

@Suppress("unused")
val xpHeroSkipAllAdsPatch = rawResourcePatch(
    name = "XP Hero | Skip All Ads",
    description = "Experimental: auto-grants rewarded video ad rewards immediately without playing ads, and disables interstitial and banner ads.",
    default = false,
) {
    compatibleWith(XP_HERO)

    execute {
        val arm64 = get(XP135NativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${XP135NativeEditor.ARM64}" }
        val patched = XP135NativeEditor.skipAllAds29Arm64(arm64.readBytes())
        arm64.writeBytes(patched)
    }
}
