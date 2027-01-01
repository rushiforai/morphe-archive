/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FORMAT = "Ljava/text/SimpleDateFormat;"
private const val LOCALE = "Ljava/util/Locale;"

/** HTTP dates use English tokens regardless of the device locale. */
@Suppress("unused")
val fixRateLimitDatePatch = patch(
    name = "Fix OAuth rate-limit date parsing",
    description = "Reads Reddit's rate-limit response dates on devices using non-English locales.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val method = OAuthRateDateFingerprint.method
        fun findConstructor() = method.implementation!!.instructions.indexOfFirst {
            it.getReference<MethodReference>()?.let { ref ->
                ref.definingClass == FORMAT && ref.name == "<init>" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            } == true
        }
        val index = findConstructor()
        val constructor = method.implementation!!.instructions[index] as Instruction35c
        method.addInstructions(index, """
            sget-object t0, $LOCALE->ENGLISH:$LOCALE
            invoke-direct {v${constructor.registerC}, v${constructor.registerD}, t0}, $FORMAT-><init>(Ljava/lang/String;$LOCALE)V
        """.trimIndent())
        method.removeInstruction(findConstructor())
    }
}
