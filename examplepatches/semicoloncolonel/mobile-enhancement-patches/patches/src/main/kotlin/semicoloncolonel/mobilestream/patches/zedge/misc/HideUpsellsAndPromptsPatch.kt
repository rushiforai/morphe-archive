package semicoloncolonel.mobilestream.patches.zedge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.zedge.pairip.disablePairipVmCheckPatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Hide upsells and prompts (Zedge 9.46.1).
//
// Zedge+ paywall pop-ups: Zedge's server sends "paywall triggers" that open
// the Zedge+ paywall on their own, for example right after onboarding. The
// class that processes them logs "Trying to process paywall trigger=" and is
// started from MainApplication; it is never started. Opening Zedge+ yourself
// (from My Zedge, a premium item, or the AI generator) still works.
//
// Zedge+ button and card: the "+" button next to the credits counter in the
// top bar (menu_item_zedge_plus), and the "View Offer" Zedge+ card at the top
// of My Zedge, in both its plain and animated variants (the composables tagged
// "viewOfferButton"). Zedge shows both to every account without Zedge+.
//
// Rating prompt: Zedge queues its own "ReviewPrompt" sheet in the in-app
// overlay queue (logged as "[InAppOverlay] Enqueuing: "). That one entry is
// dropped. It does not use Google Play's review sheet.
//
// Marketing messages: the marketingAutomationEnabled flag fetches in-app
// marketing campaigns, and cleverTapEnabled starts CleverTap, which sends
// marketing pushes and in-app messages. Both are forced off.
//
// Promotional cards: the sweepstakesFakeDoorEnabled and
// influencerFakeDoorEnabled flags add a sweepstakes offer and an influencer
// promotion. Both are forced off.
//
// None of this unlocks anything. Premium items, credits, Zedge+, and the
// paywall you open yourself are untouched.
// ─────────────────────────────────────────────────────────────────────────────

private const val FLAGS = "Lnet/zedge/config/mapper/FeatureFlagsMapper\$Flags;"
private const val MAIN_APPLICATION = "Lnet/zedge/android/MainApplication;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"

private val PaywallTriggerFingerprint = Fingerprint(
    strings = listOf("Trying to process paywall trigger="),
)

private val OverlayQueueFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("[InAppOverlay] Enqueuing: "),
)

private val MARKETING_FLAGS = listOf("getMarketingAutomationEnabled", "getCleverTapEnabled")
private val PROMOTION_FLAGS = listOf("getSweepstakesFakeDoorEnabled", "getInfluencerFakeDoorEnabled")

private const val COMPOSER = "Landroidx/compose/runtime/Composer;"

private fun drawsOfferCard(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    if (method.returnType != "V" || method.parameterTypes.none { it.toString() == COMPOSER }) return false
    return method.implementation?.instructions?.any {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == "viewOfferButton"
    } == true
}

@Suppress("unused")
val hideUpsellsAndPromptsPatch = bytecodePatch(
    name = "Hide upsells and prompts",
    description = "Hides the Zedge Plus pop-ups, button, and card, the rating prompt, and marketing messages. " +
        "Choose them in the patch options. Does not unlock paid content.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    // The app cannot run without the Pairip bypass.
    dependsOn(disablePairipVmCheckPatch)

    val paywalls by booleanOption(
        key = "paywalls",
        default = true,
        title = "Zedge Plus pop-ups",
        description = "The Zedge Plus paywall that opens on its own, such as after onboarding.",
    )
    val plusButton by booleanOption(
        key = "plusButton",
        default = true,
        title = "Zedge Plus button and card",
        description = "The Zedge Plus button next to the credits counter, and the Zedge Plus card in My Zedge.",
    )
    val rating by booleanOption(
        key = "rating",
        default = true,
        title = "Rating prompt",
        description = "Zedge's prompt that asks you to rate the app.",
    )
    val marketing by booleanOption(
        key = "marketing",
        default = true,
        title = "Marketing messages",
        description = "In-app marketing messages and CleverTap marketing notifications.",
    )
    val promotions by booleanOption(
        key = "promotions",
        default = true,
        title = "Promotions",
        description = "The sweepstakes and influencer promotions.",
    )

    execute {
        if (paywalls == true) {
            val type = PaywallTriggerFingerprint.classDef.type
            val start = mutableClassDefBy(type).methods.singleOrNull {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(MAIN_APPLICATION)
            } ?: throw PatchException("No start method in the paywall trigger class $type")
            start.addInstructions(0, "return-void")
        }

        if (plusButton == true) {
            val id = resourceId(ResourceType.ID, "menu_item_zedge_plus").toInt()
            fun usesId(method: com.android.tools.smali.dexlib2.iface.Method) =
                method.implementation?.instructions?.any {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == id
                } == true

            val owners = mutableListOf<String>()
            classDefForEach { classDef -> if (classDef.methods.any(::usesId)) owners += classDef.type }

            var patched = 0
            owners.forEach { type ->
                mutableClassDefBy(type).methods.filter(::usesId).forEach { mutable ->
                    val list = mutable.instructions
                    val literal = list.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == id }
                    val setVisible = (literal until list.size).firstOrNull { i ->
                        val ref = (list[i] as? ReferenceInstruction)?.reference as? MethodReference
                        list[i].opcode == Opcode.INVOKE_INTERFACE &&
                            ref?.definingClass == MENU_ITEM && ref.name == "setVisible"
                    } ?: return@forEach
                    // setVisible(item, visible): force the visible argument to false.
                    val visible = (list[setVisible] as FiveRegisterInstruction).registerD
                    mutable.addInstruction(setVisible, "const/16 v$visible, 0x0")
                    patched++
                }
            }
            if (patched == 0) throw PatchException("Found no Zedge Plus button to hide")

            // The My Zedge card: return before the composable draws anything.
            val cards = mutableListOf<String>()
            classDefForEach { classDef ->
                if (classDef.methods.any(::drawsOfferCard)) cards += classDef.type
            }
            var hidden = 0
            cards.forEach { type ->
                mutableClassDefBy(type).methods.filter(::drawsOfferCard).forEach {
                    it.addInstructions(0, "return-void")
                    hidden++
                }
            }
            if (hidden == 0) throw PatchException("Found no Zedge Plus card to hide")
        }

        if (rating == true) {
            OverlayQueueFingerprint.method.apply {
                val entry = parameterTypes.single().toString()
                val tag = classDefBy(entry).fields.first {
                    it.type == "Ljava/lang/String;" && !AccessFlags.STATIC.isSet(it.accessFlags)
                }
                addInstructionsWithLabels(
                    0,
                    """
                        iget-object v0, p1, $entry->${tag.name}:Ljava/lang/String;
                        const-string v1, "ReviewPrompt"
                        invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :zedge_keep_overlay
                        return-void
                    """,
                    ExternalLabel("zedge_keep_overlay", getInstruction(0)),
                )
            }
        }

        val flagsOff = buildList {
            if (marketing == true) addAll(MARKETING_FLAGS)
            if (promotions == true) addAll(PROMOTION_FLAGS)
        }
        if (flagsOff.isNotEmpty()) {
            val flags = mutableClassDefBy(FLAGS)
            flagsOff.forEach { getter ->
                flags.methods.singleOrNull { it.name == getter && it.returnType == "Z" && it.parameterTypes.isEmpty() }
                    ?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                    ?: throw PatchException("$FLAGS has no $getter")
            }
        }
    }
}
