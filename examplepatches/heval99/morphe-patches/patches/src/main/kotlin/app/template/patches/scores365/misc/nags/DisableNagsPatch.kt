package app.template.patches.scores365.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Popup types whose "may this popup show" gate answers false (constants of the popup type enum). The last three
 * (2026-12-23) are the "follow this team" sheets after opening its pages and the "turn on notifications" promo.
 */
internal val SCORES365_NAG_POPUPS = listOf(
    "RateUs", "TournamentPromotion", "EncourageOnboarding", "FollowPopup", "FollowEntityByUserBehaviour", "NotificationPromoNotification",
)

/** Names that only the popup type enum's <clinit> holds together (R8-renamed, wff in 15.0.4). */
private val POPUP_TYPE_NAMES = SCORES365_NAG_POPUPS + listOf("UpdateApp", "MyScoresSortingSwitch")

internal const val SORTING_POPUP_SHOWN = "my_scores_sorting_switch_popup_shown"

/** const-string/jumbo too: 365Scores' dex has more than 65536 strings. */
private val CONST_STRINGS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)

/**
 * The dashboard's popup decision (15.0.4: k35.j(ghc, tig)V): one branch per popup, in priority
 * order, each asking the shared gate first and ending in return-void when it shows its popup.
 */
internal object DashboardPopupDecisionFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("MIN_DAYS_RATE_US_MSG", "WIZARD_POPUP_ACTIVATION", "EncourageMe", SORTING_POPUP_SHOWN),
)

private fun ClassDef.isPopupTypeEnum() = superclass == "Ljava/lang/Enum;" && methods.any { method ->
    method.name == "<clinit>" && method.implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }?.toSet()?.containsAll(POPUP_TYPE_NAMES) == true
}

/** The enum constant field each name is stored in: `const-string NAME` ... the next `sput-object`. */
private fun ClassDef.constantFields(): Map<String, String> {
    val insns = methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
    val fields = mutableMapOf<String, String>()
    var pending: String? = null
    for (insn in insns) {
        val ref = (insn as? ReferenceInstruction)?.reference
        if (insn.opcode in CONST_STRINGS) pending = (ref as StringReference).string
        if (insn.opcode == Opcode.SPUT_OBJECT && (ref as FieldReference).type == type && pending != null) {
            fields[pending] = ref.name
            pending = null
        }
    }
    return fields
}

// Rate us (in-app review or the 365Scores rate screen), the tournament promotion screen, the
// "encourage selections" onboarding wizard and the my-scores sorting A/B popup. The UpdateApp
// branch of the same method is left alone: it is Play's in-app update, which the
// shipped "Disable update prompts" does not touch either.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Stops the rating, tournament, follow, notification and onboarding pop-ups.",
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    execute {
        // 1. The popup type enum and its constants' fields.
        val enums = classDefByStrings("TournamentPromotion").filter { it.isPopupTypeEnum() }
        val popupType = enums.singleOrNull()
            ?: throw PatchException("Disable nags: expected one popup type enum, found ${enums.map { it.type }}")
        val fields = popupType.constantFields()
        val nagFields = SCORES365_NAG_POPUPS.map { name ->
            fields[name] ?: throw PatchException("Disable nags: ${popupType.type} has no $name constant")
        }

        // 2. The shared gate: the one static (popupType, ...)Z the decision method asks before each popup.
        val decision = DashboardPopupDecisionFingerprint.method
        val gates = decision.instructions.mapNotNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                insn.opcode == Opcode.INVOKE_STATIC && it.returnType == "Z" &&
                    it.parameterTypes.firstOrNull()?.toString() == popupType.type
            }
        }.distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}" }
        val gateRef = gates.singleOrNull()
            ?: throw PatchException("Disable nags: expected one popup gate in the decision method, found ${gates.size}")
        val gate = mutableClassDefBy(gateRef.definingClass).methods.singleOrNull {
            it.name == gateRef.name && it.returnType == "Z" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == gateRef.parameterTypes.map(CharSequence::toString)
        } ?: throw PatchException("Disable nags: gate ${gateRef.definingClass}->${gateRef.name} not found")
        val locals = gate.implementation!!.registerCount - gateRef.parameterTypes.size
        if (locals < 1) throw PatchException("Disable nags: the popup gate has no local register")
        if (locals > 15) throw PatchException("Disable nags: the popup gate's p0 (v$locals) is out of 4-bit range")
        gate.requireNoBranchTargetAt(0, "popup gate")

        // 3. The sorting popup has no gate call: its branch is skipped when the "already shown" flag is
        // set, so the flag reads as set (the flag itself is not written).
        val decisionInsns = decision.instructions.toList()
        val keyAt = decisionInsns.withIndex().filter { (_, insn) ->
            insn.opcode in CONST_STRINGS && ((insn as ReferenceInstruction).reference as StringReference).string == SORTING_POPUP_SHOWN
        }.map { it.index }.singleOrNull() ?: throw PatchException("Disable nags: \"$SORTING_POPUP_SHOWN\" is not read once")
        val readAt = (keyAt + 1..minOf(decisionInsns.lastIndex, keyAt + 3)).firstOrNull { index ->
            val ref = (decisionInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/content/SharedPreferences;" && ref.name == "getBoolean"
        } ?: throw PatchException("Disable nags: \"$SORTING_POPUP_SHOWN\" is not read with SharedPreferences.getBoolean")
        val shown = decisionInsns.getOrNull(readAt + 1)
        if (shown?.opcode != Opcode.MOVE_RESULT) throw PatchException("Disable nags: the sorting flag is not moved")
        val shownRegister = (shown as OneRegisterInstruction).registerA
        if (shownRegister >= 16) throw PatchException("Disable nags: the sorting flag is in v$shownRegister, out of 4-bit range")
        decision.requireNoBranchTargetAt(readAt + 2, "sorting popup flag")

        // Edits. The gate: a nag type answers false at once; any other type runs the stock gate.
        val checks = nagFields.joinToString("\n") { field ->
            "sget-object v0, ${popupType.type}->$field:${popupType.type}\nif-eq p0, v0, :nag"
        }
        gate.addInstructionsWithLabelsChecked(
            0,
            """
                $checks
                goto :stock
                :nag
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("stock", gate.getInstruction(0)),
        )

        decision.addInstructionsChecked(readAt + 2, "const/4 v$shownRegister, 0x1")
    }
}
