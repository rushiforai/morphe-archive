package app.template.patches.flatequalizer.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FLATEQUALIZER
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads.",
) {
    compatibleWith(COMPATIBILITY_FLATEQUALIZER)

    execute {
        // MobileAds.initialize and the AppLovin start stay untouched: PremiumHelper's startup waits
        // for the GMA init callback, so no-opping it could suspend the splash forever (rule 9 too).
        // Ads are cut one level higher, where PremiumHelper decides whether a type may load.

        // 1. No ad type is allowed. The banner loader throws its "forbidden" error (its caller in
        // the banner view catches it and shows nothing), the interstitial and rewarded loads
        // return, and the interstitial show reports "forbidden" to its listener, so no SDK load is
        // ever started.
        AllowedAdTypeFingerprint.method.returnEarly(false)

        // 2. The banner slot collapses to no height, as it does for premium users.
        BannerMinHeightFingerprint.method.returnEarly(0)

        // 3. The banner view takes the premium branch of its flow collector (hide the view, stop the
        // shimmer), so no empty shimmer strip stays on screen: the Boolean it receives is forced true.
        val collector = BannerVisibilityCollectorFingerprint.method
        val insns = collector.implementation!!.instructions.toList()
        val reads = insns.indices.filter {
            val call = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Ljava/lang/Boolean;" && call.name == "booleanValue"
        }
        if (reads.size != 1 || insns.getOrNull(reads[0] + 1)?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Disable ads: expected one Boolean.booleanValue() read followed by move-result in the banner collector")
        }
        val flag = (insns[reads[0] + 1] as OneRegisterInstruction).registerA
        collector.addInstructionsChecked(reads[0] + 2, "const/16 v$flag, 0x1")

        // 4. The splash no longer waits for a first interstitial that will never load. The wait helper
        // (the (long, continuation) call right after the "Ad-fraud: Waiting for Interstitial Ad" log)
        // is the shared full-screen-ad wait, not splash-only; it now returns null at once, which is
        // the value its callers already get on timeout (the splash only records the timeout in the
        // startup stats). Its other caller, the interstitial show path, is built only after the
        // ad-type gate, so it is unreachable with step 1.
        val splash = SplashInterstitialWaitFingerprint.method
        val splashInsns = splash.implementation!!.instructions.toList()
        val logAt = splashInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string ==
                "Ad-fraud: Waiting for Interstitial Ad"
        }
        val waitCall = splashInsns.drop(logAt + 1).mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.firstOrNull {
            it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 2 && it.parameterTypes[0] == "J"
        } ?: throw PatchException("Disable ads: the splash interstitial wait call was not found")
        val wait = mutableClassDefBy(waitCall.definingClass).methods.singleOrNull {
            it.name == waitCall.name && it.returnType == waitCall.returnType && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == waitCall.parameterTypes.map(CharSequence::toString)
        } ?: throw PatchException("Disable ads: ${waitCall.definingClass}->${waitCall.name} is not a single concrete method")
        wait.addInstructionsChecked(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
