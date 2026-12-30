package app.template.patches.mp3tagger.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MP3TAGGER
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Inserts a return-void in front of the const-string that names [unit], so that case of the load
// runnable ends before it builds or sends the ad request.
private fun MutableMethod.endBefore(unit: String) {
    val at = implementation!!.instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == unit
    }
    if (at < 0) throw PatchException("Disable ads: $definingClass->$name has no \"$unit\"")
    addInstructionsAtControlFlowLabelChecked(at, "return-void")
}

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads, also the ones you can watch for batch credits.",
) {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    execute {
        // The next-generation ads SDK throws when it is used before MobileAds.initialize, so the
        // start is cut together with every load: nothing in the app reaches the SDK afterwards.

        // 1. The ads-free state answers true: the banner is never built and the consent form and
        // SDK start that wait behind it are skipped.
        AdsFreeFingerprint.method.returnEarly(true)

        // 2. The SDK start returns at once (the rewarded loader would otherwise start it).
        AdsStartFingerprint.method.returnEarly()

        // 3. The consent step returns at once, so opening the batch screen no longer shows the
        // consent request. Its Runnable argument only continues into the cut rewarded load, so
        // nothing waits for it.
        AdsConsentFingerprint.method.returnEarly()

        // 4. Banner and rewarded loads end before the ad request. The rewarded helper's two state
        // flags start false and only a finished load sets one, so they stay at that "not ready"
        // state; batch credits then come from Enable Premium or the shop instead.
        BannerLoadFingerprint.method.endBefore(BANNER_UNIT)
        RewardedLoadFingerprint.method.endBefore(REWARDED_UNIT)
    }
}
