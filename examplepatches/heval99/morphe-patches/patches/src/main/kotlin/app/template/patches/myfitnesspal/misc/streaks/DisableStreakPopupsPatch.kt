package app.template.patches.myfitnesspal.misc.streaks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYFITNESSPAL
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val MFP_PENDING_STREAK = listOf("pending_streak_celebration_count", "pending_streak_celebration_kind")

// Saves which celebration waits to be shown (oew.g); its class holds the celebration's state.
internal object SavePendingStreakFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = MFP_PENDING_STREAK,
)

/** The method that makes a celebration the shown one: it saves it with [save], then sets the state under a lock. */
internal fun Method.showsStreak(save: Method) = name != save.name && returnType == "V" &&
    parameterTypes.map(CharSequence::toString) == save.parameterTypes.map(CharSequence::toString) &&
    implementation?.instructions?.toList().orEmpty().let { code ->
        code.any { it.opcode == Opcode.MONITOR_ENTER } &&
            code.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.run { definingClass == save.definingClass && name == save.name } == true }
    }

// 2026-12-23, 26.50.0: the streak itself is counted elsewhere and goes on.
@Suppress("unused")
val disableStreakPopupsPatch = bytecodePatch(
    name = "Disable streak popups",
    description = "Removes the streak celebration popups.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYFITNESSPAL)

    execute {
        val save = SavePendingStreakFingerprint.method
        val show = mutableClassDefBy(save.definingClass).methods.singleOrNull { it.showsStreak(save) }
            ?: throw PatchException("Disable streak popups: no single method shows a celebration in ${save.definingClass}")
        show.returnEarly()
    }
}
