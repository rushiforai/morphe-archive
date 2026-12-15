package app.template.patches.fotmob.misc.promotions

import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.fotmob.controls.hevalNullConfigObject
import app.template.patches.fotmob.remoteconfig.RemoteConfigBooleanFingerprint
import app.template.patches.fotmob.remoteconfig.remoteConfigOverridesPatch
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val DISABLE_PLUS_PROMO_POPUP = HevalFeature(
    id = "fotmob.disable_plus_promo_popup",
    calm = true,
    name = "Disable FotMob+ promo popup",
    description = "Disables the FotMob+ promo popup.",
    category = FotMobControlsCategory.POPUPS,
)

internal const val PLUS_EXPIRE_SHEET_KEY = "fotmobplus_show_expire_sheet"

// A Patch settings feature (2026-11-03): on by default, like the always-on patch it replaced; off,
// the Remote Config reader runs its stock code. Since 2026-12-14 (245) the same switch also forces the
// "fotmobplus_show_expire_sheet" Remote Config boolean false (RemoteConfigRules, through the shared
// getter hook): the resubscribe sheet for lapsed subscribers then takes its stock "not enabled" exit.
@Suppress("unused")
val disablePlusPromoPopupPatch = fotMobControls.featurePatch(
    DISABLE_PLUS_PROMO_POPUP,
    dependencies = setOf(remoteConfigOverridesPatch),
) {
    // The resubscribe check must still read the key through the hooked boolean getter, else the rule
    // would force nothing.
    val getter = RemoteConfigBooleanFingerprint.method
    val sheet = PlusExpireSheetFingerprint.method.instructions.toList()
    val keyAt = sheet.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == PLUS_EXPIRE_SHEET_KEY }
    val readsKey = keyAt >= 0 && sheet.drop(keyAt + 1).take(3).any { insn ->
        insn.opcode == Opcode.INVOKE_STATIC && ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
            it.definingClass == getter.definingClass && it.name == getter.name && it.returnType == "Z"
        } == true
    }
    if (!readsKey) throw PatchException("FotMob resubscribe sheet: \"$PLUS_EXPIRE_SHEET_KEY\" is not read through the Remote Config boolean getter")
    classDefBy("Lapp/template/extension/fotmob/RemoteConfigRules;")

    // No promo config, as when Remote Config sends none: the eligibility check answers false and
    // the RevenueCat experiment attribute is skipped. Both readers are inlined in 243, so the
    // cast result is nulled at each of the two sites.
    listOf(PlusPromoAttributeFingerprint.method, PlusPromoEligibilityFingerprint.method).forEach { reader ->
        if (reader.implementation == null) {
            throw PatchException("FotMob PlusPromoConfig reader ${reader.name} has no implementation")
        }
        reader.hevalNullConfigObject(DISABLE_PLUS_PROMO_POPUP.id, PLUS_PROMO_CONFIG)
    }
}
