package app.template.patches.addmusic.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ADDMUSIC
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads, also the ones you can watch to unlock something.",
) {
    compatibleWith(COMPATIBILITY_ADDMUSIC)

    execute {
        // 1. The Google SDK never starts. The app's own "initialized" flag stays false, and every preload and
        // show call in the app checks that flag first, so none of them reaches the (renamed) SDK. The return goes in
        // front of the manifest meta-data key read, so it ends the start case before MobileAds.initialize.
        val start = AdsSdkStartFingerprint.method
        val at = start.implementation!!.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ADS_APPLICATION_ID_KEY
        }
        if (at < 0) throw PatchException("Disable ads: ${start.definingClass}->${start.name} has no \"$ADS_APPLICATION_ID_KEY\"")
        start.addInstructionsAtControlFlowLabelChecked(at, "return-void")

        // 2. Banner, native and preload loads are never queued. With the start cut the "run when ready" queue
        // would only collect their runnables (and the activities they hold) in a list nothing drains.
        AdsRunWhenReadyFingerprint.method.returnEarly()

        // 3. Yandex Mobile Ads: no start (the app calls it twice and the library also starts from a manifest
        // provider), and no rewarded request. Nothing waits for the start callbacks (both are empty).
        YandexInitializeFingerprint.method.returnEarly()
        YandexProviderCreateFingerprint.method.returnEarly(true)
        YandexRewardedLoadFingerprint.method.returnEarly()
    }
}
