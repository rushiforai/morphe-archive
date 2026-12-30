// Based on JoFSlash/morphe-patches (GPL-3.0), https://github.com/JoFSlash/morphe-patches:
// patches/src/main/kotlin/app/jofslash/patches/listonic/premium/HidePremiumOffersPatch.kt,
// patches/src/main/kotlin/app/jofslash/patches/listonic/rewards/HideBroccoliCoinsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored on 9.27.1, split into separate patches,
// checked instruction helpers.

package app.template.patches.listonic.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.listonic.shared.ProfileCarouselFingerprint
import app.template.patches.listonic.shared.composableFingerprint
import app.template.patches.listonic.shared.dropAddsOfConstant
import app.template.patches.listonic.shared.hideComposable
import app.template.patches.listonic.shared.profileCardEnum
import app.template.patches.shared.Constants.COMPATIBILITY_LISTONIC
import app.template.patches.shared.addInstructionChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// PremiumPromotionData(setId, category, texts, end time) is one sale campaign ("Black Friday sale!
// -50%"). Its data-class toString keeps the text; more than one class builds it, so all are candidates.
internal object PromotionDataToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("PremiumPromotionData(setId="),
)

// The promotion repository tags the user as a "FlashSaleUser" for the sale prices (more than one
// class uses the text).
internal object FlashSaleUserFingerprint : Fingerprint(
    strings = listOf("FlashSaleUser"),
)

// The lists screen's top-bar Premium badge ("Buy premium -50%"), found through its toString.
internal object PremiumBadgeToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("PremiumBadge(state="),
)

// The profile's "Discover Premium benefits" section and the settings' PREMIUM section.
internal val ProfilePremiumBenefitsFingerprint =
    composableFingerprint("com.l.shared.ui.user.profile.PremiumBenefits (ProfileScreenContent.kt:")
internal val SettingsPremiumSectionFingerprint =
    composableFingerprint("com.l.shared.ui.settings.settings.PremiumSection (SettingsScreen.kt:")

// The Broccoli coins button with the coin count in the top bars of the lists and of each list.
internal val BroccoliCoinsButtonFingerprint =
    composableFingerprint("com.l.shared.ui.rewards.components.BroccoliCoinsNavButton (BroccoliCoinsCountBadge.kt:")

@Suppress("unused")
val hidePremiumOffersPatch = bytecodePatch(
    name = "Hide Premium offers",
    description = "Hides Premium sales on the lists screen, such as Black Friday offers.",
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        val promotionData = PromotionDataToStringFingerprint.matchAllOrNull().orEmpty().map { it.classDef.type }.toSet()
        val repositories = FlashSaleUserFingerprint.matchAllOrNull().orEmpty().map { it.classDef.type }.toSet()
        if (promotionData.isEmpty() || repositories.isEmpty()) {
            throw PatchException("Hide Premium offers: promotion data $promotionData or repository $repositories not found")
        }

        // The coroutine step that hands the current campaign (or null when there is none) to the
        // screens is created with (campaign, repository, continuation). It starts with no campaign.
        fun isEmitter(method: Method) =
            method.name == "<init>" && method.parameterTypes.size == 3 &&
                method.parameterTypes[0].toString() in promotionData &&
                method.parameterTypes[1].toString() in repositories
        val emitters = mutableListOf<String>()
        classDefForEach { classDef -> if (classDef.methods.any(::isEmitter)) emitters += classDef.type }
        if (emitters.size != 1) throw PatchException("Hide Premium offers: expected one campaign emitter, found $emitters")
        mutableClassDefBy(emitters.single()).methods.single(::isEmitter).addInstructionChecked(0, "const/4 p1, 0x0")
    }
}

@Suppress("unused")
val hidePremiumButtonsPatch = bytecodePatch(
    name = "Hide Premium buttons",
    description = "Hides the Premium button at the top and the Premium parts of your profile and the settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // 1. The lists screen's top-bar icons are built as a list [PremiumBadge(state), Rewards]: the
        // add of each new badge (the add whose argument is the badge's register) becomes a nop.
        val badge = PremiumBadgeToStringFingerprint.classDef.type
        fun Method.newsBadge() = implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == badge
        } == true
        val builders = mutableListOf<String>()
        classDefForEach { classDef -> if (classDef.type != badge && classDef.methods.any { it.newsBadge() }) builders += classDef.type }
        var dropped = 0
        builders.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.newsBadge() }.forEach { method ->
                val insns = method.implementation!!.instructions.toList()
                insns.forEachIndexed { index, insn ->
                    if (insn.opcode != Opcode.NEW_INSTANCE || ((insn as ReferenceInstruction).reference as TypeReference).type != badge) return@forEachIndexed
                    val register = (insn as OneRegisterInstruction).registerA
                    // Only up to the next write of the badge register (the same register then
                    // carries the Rewards icon to its own add, which stays).
                    val end = (index + 1..minOf(index + 15, insns.lastIndex)).firstOrNull {
                        insns[it].opcode.setsRegister() && (insns[it] as? OneRegisterInstruction)?.registerA == register
                    } ?: minOf(index + 15, insns.lastIndex)
                    val add = (index + 1..end).firstOrNull {
                        val call = insns[it] as? Instruction35c ?: return@firstOrNull false
                        val ref = call.reference as? MethodReference ?: return@firstOrNull false
                        (call.opcode == Opcode.INVOKE_VIRTUAL || call.opcode == Opcode.INVOKE_INTERFACE) &&
                            ref.name == "add" && ref.parameterTypes.size == 1 && call.registerCount == 2 && call.registerD == register
                    } ?: return@forEachIndexed
                    method.replaceInstruction(add, "nop")
                    if (insns.getOrNull(add + 1)?.opcode == Opcode.MOVE_RESULT) method.replaceInstruction(add + 1, "nop")
                    dropped++
                }
            }
        }
        if (dropped == 0) throw PatchException("Hide Premium buttons: no list add of the Premium badge found")

        // 2. The profile's "Remove ads, Upgrade now!" card is left out of the card row.
        ProfileCarouselFingerprint.method.apply { dropAddsOfConstant(profileCardEnum(), "Premium") }

        // 3. The profile's Premium benefits and the settings' PREMIUM section draw nothing.
        ProfilePremiumBenefitsFingerprint.hideComposable("Hide Premium buttons (profile benefits)")
        SettingsPremiumSectionFingerprint.hideComposable("Hide Premium buttons (settings section)")
    }
}

@Suppress("unused")
val hideBroccoliCoinsPatch = bytecodePatch(
    name = "Hide Broccoli coins",
    description = "Hides the Broccoli coins button and the coins card.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // The top-bar coins button draws nothing, and the profile's coins card is left out of the row.
        BroccoliCoinsButtonFingerprint.hideComposable("Hide Broccoli coins (top bar button)")
        ProfileCarouselFingerprint.method.apply { dropAddsOfConstant(profileCardEnum(), "Rewards") }
    }
}
