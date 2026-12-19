package app.template.patches.tv2nyheder.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TV2NYHEDER
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.isInvoke
import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.neuterAdHooks
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// TV 2 Nyheder serves display ads through Google Ad Manager: banners through AdManagerAdView.loadAd
// (Le fa; helper), native slots through AdLoader.loadAd and full-screen slots through
// InterstitialAd.load. Prebid Mobile only supplies bids; the bundled Gemius AdOcean SDK is never
// instantiated (no BillboardAd/FullScreenAd callers). MobileAds.initialize is left alone on
// purpose: the app calls it in NyhedscenterApplication.onCreate and the SDK statics keep working,
// while no load below ever requests an ad.
// Video prerolls are IMA ads that media3 inserts when a media item carries an ad tag and the
// factory has an ads-loader provider. The app never uses server-side insertion (no "ssai" source
// factory, no IMA stream requests), so all video ads go through that one client-side path.
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes display and video ads.",
) {
    compatibleWith(COMPATIBILITY_TV2NYHEDER)

    execute {
        // 1. Display ads: every GMA load entry point returns at once.
        neuterAdHooks(GMA_LOAD_HOOKS)

        // 2. Video ads: in createMediaSource the factory's ads-loader provider reads as null, so media3
        //    takes its own "no ad support configured" branch and plays the content source alone. The
        //    provider is the factory field read in the ads tail (after the "no ad tag" return) that is
        //    dereferenced before the "no AdsLoader" log; the other factory field read there is the ad
        //    view, which is only used once the ads source is built.
        val create = MediaSourceFactoryCreateFingerprint.method
        val insns = create.implementation!!.instructions.toList()
        val noLoader = insns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NO_ADS_LOADER_LOG
        }
        val tailStart = (noLoader - 1 downTo 0).firstOrNull { insns[it].opcode == Opcode.RETURN_OBJECT }
            ?: throw PatchException("Disable ads: ${create.definingClass}->${create.name} has no content return before the ads tail")
        fun Instruction.usesAsObject(register: Int) = when (this) {
            is FiveRegisterInstruction -> registerCount > 0 && registerC == register &&
                opcode.isInvoke
            is RegisterRangeInstruction -> registerCount > 0 && startRegister == register
            is TwoRegisterInstruction -> opcode == Opcode.IGET_OBJECT && registerB == register
            else -> false
        }
        val factoryReads = (tailStart + 1 until noLoader).filter { i ->
            val field = (insns[i] as? ReferenceInstruction)?.reference as? FieldReference
            insns[i].opcode == Opcode.IGET_OBJECT && field?.definingClass == create.definingClass
        }
        val providerRead = factoryReads.singleOrNull { i ->
            val register = (insns[i] as TwoRegisterInstruction).registerA
            (i + 1 until noLoader).any { j -> insns[j].usesAsObject(register) }
        } ?: throw PatchException(
            "Disable ads: expected one dereferenced factory field read in the ads tail of " +
                "${create.definingClass}->${create.name}, found ${factoryReads.size} factory reads"
        )
        val register = (insns[providerRead] as TwoRegisterInstruction).registerA
        create.requireNoBranchTargetAt(providerRead + 1, "Disable ads: ads-loader provider null")
        create.addInstructionChecked(
            providerRead + 1,
            if (register < 16) "const/4 v$register, 0x0" else "const/16 v$register, 0x0",
        )
    }
}
