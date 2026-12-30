package app.template.patches.ccleaner.ads

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_CCLEANER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.neuterAdHooks
import app.template.patches.shared.misc.ads.neutraliseMobileAdsStatics
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Leaves the block with the maker's other apps out of the Tools tab. The app puts its sections into an array and
 * lists only the ones that are not null, so that slot stays empty.
 */
private fun BytecodePatchContext.dropToolsPromo() = ToolsSectionsFingerprint.method.apply {
    val code = implementation!!.instructions.toList()
    fun fail(what: String): Nothing = throw PatchException("Disable ads: $what in $definingClass->$name")
    val made = code.indices.singleOrNull {
        code[it].opcode == Opcode.NEW_INSTANCE && ((code[it] as ReferenceInstruction).reference as TypeReference).type == TOOLS_PROMO_SECTION
    } ?: fail("the promo section is not made once")
    val section = (code[made] as OneRegisterInstruction).registerA
    val store = (made until code.size).filter {
        code[it].opcode == Opcode.APUT_OBJECT && (code[it] as OneRegisterInstruction).registerA == section
    }.singleOrNull() ?: fail("the promo section is not stored once")
    val sections = (code[store] as TwoRegisterInstruction).registerB
    val list = code[store + 1]
    val filter = (list as? ReferenceInstruction)?.reference as? MethodReference
    if (filter == null || list.opcode != Opcode.INVOKE_STATIC || (list as FiveRegisterInstruction).registerC != sections ||
        filter.parameterTypes.map(CharSequence::toString) != listOf("[Ljava/lang/Object;")
    ) {
        fail("the sections are not listed right after the promo section is stored")
    }
    // filterNotNull: the element is tested before it is added.
    val body = classDefBy(filter.definingClass).methods.single {
        it.name == filter.name && it.returnType == filter.returnType &&
            it.parameterTypes.map(CharSequence::toString) == filter.parameterTypes.map(CharSequence::toString)
    }.implementation!!.instructions.toList()
    val read = body.indexOfFirst { it.opcode == Opcode.AGET_OBJECT }
    if (read < 0 || body[read + 1].opcode != Opcode.IF_EQZ ||
        (body[read + 1] as OneRegisterInstruction).registerA != (body[read] as OneRegisterInstruction).registerA
    ) {
        fail("empty sections are not left out")
    }
    requireNoBranchTargetAt(store, "Disable ads (promo section)")
    removeInstruction(store)
}

/** Both upgrade buttons of the home toolbar stay hidden, as before the app has read the licence. The licence is untouched. */
private fun BytecodePatchContext.dropToolbarUpgradeButtons() = ToolbarButtonsFingerprint.method.apply {
    val make = ToolbarButtonsFingerprint.instructionMatches.last().index
    val state = getInstruction<FiveRegisterInstruction>(make)
    requireNoBranchTargetAt(make, "Disable ads (toolbar buttons)")
    addInstructionsChecked(
        make,
        """
            const/4 v${state.registerD}, 0x0
            const/4 v${state.registerE}, 0x0
        """,
    )
}

/**
 * CCleaner serves its ads through Google Mobile Ads: the cleaner's `BaseAdService` and the home
 * feed's `AdMobDataSource` both initialize GMA and load banners, interstitials, rewarded and
 * native ads. The AppLovin MAX, Meta Audience Network, IronSource, Unity, Vungle, Mintegral,
 * Pangle and InMobi classes in the dex are mediation adapters that only run if GMA asks for them,
 * so blocking GMA covers them all.
 *
 * The app's own `BaseAdService.areAdsAllowed()` is forced false (that is the path a Pro user
 * already takes, so ad slots collapse instead of loading), `MobileAds.initialize` and every other
 * MobileAds static are no-oped (rule 9: the app calls setAppVolume), and every GMA load entry
 * point returns at once. The Tools tab loses its block with the maker's other apps, and the home
 * toolbar its upgrade button. Firebase-style
 * ad event logging is handled by Disable telemetry.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Disables ads.",
) {
    compatibleWith(COMPATIBILITY_CCLEANER)

    execute {
        AdsAllowedFingerprint.method.returnEarly(false)
        neutraliseMobileAdsStatics("initialize")
        neuterAdHooks(GMA_LOAD_HOOKS)
        dropToolsPromo()
        dropToolbarUpgradeButtons()
    }
}
