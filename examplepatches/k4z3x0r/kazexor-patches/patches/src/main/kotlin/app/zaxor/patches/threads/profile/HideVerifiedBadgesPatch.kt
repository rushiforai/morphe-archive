/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.profile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.parameterRegister
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide verified badges"
private const val BADGE_HOOK = "$EXTENSION_PACKAGE/profile/VerifiedBadges;"
private const val SHOW_BADGE = "$BADGE_HOOK->show(Z)Z"
private const val SUPPRESS_INLINE_ID = "$BADGE_HOOK->shouldSuppressInlineId(Ljava/lang/String;)Z"

/**
 * Jetpack Compose `InlineTextContentKt.appendInlineContent(AnnotatedString.Builder, String id, String alternateText)`.
 * Every Threads verified-badge inline text renderer (feed headers, replies, profiles, inline mentions)
 * calls this with `id = "verified_badge"`.
 */
internal object AppendInlineContentFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("androidx.compose.foundation.text.inlineContent"),
        string("alternateText can't be an empty string."),
    ),
)

/**
 * UI-only verified badge suppression:
 * 1. Gates Compose `InlineTextContentKt.appendInlineContent` when `id == "verified_badge"`, cleanly
 *    covering all Compose badge call sites with zero false-positive parameter hooks.
 * 2. Gates array-based verified username builders (e.g. multi-author headers reading `iget-boolean`
 *    into a placeholder glyph alongside `"verified_badge"`).
 * Leaves `User.isVerified()` completely untouched so feed post filters keep working accurately.
 */
@Suppress("unused")
val hideVerifiedBadgesPatch = bytecodePatch(
    name = PATCH,
    description = "Hides verified checkmark badges next to usernames in feeds and posts (UI-only, leaves feed filters intact). " +
        "Starts off. Turn it on in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideVerifiedBadges")

        // 1. Universal Jetpack Compose appendInlineContent(Builder, id, alternateText) gate
        val appendInline = AppendInlineContentFingerprint.method
        appendInline.requireLocals(PATCH, 1)
        val idReg = appendInline.parameterRegister(1)
        appendInline.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { $idReg .. $idReg }, $SUPPRESS_INLINE_ID
                move-result v0
                if-eqz v0, :proceed
                return-void
            """,
            ExternalLabel("proceed", appendInline.getInstruction(0)),
        )

        // 2. Multi-author AnnotatedString builders reading boolean verified field from an array of entries
        val fieldReadTargets = mutableListOf<Pair<Method, Int>>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (m.parameterTypes.none { it.toString().startsWith("[L") }) continue
                val insns = impl.instructions.toList()
                val hasVerifiedTag = insns.any {
                    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                        it.getReference<StringReference>()?.string == "verified_badge"
                }
                if (!hasVerifiedTag) continue
                val igetBools = insns.indices.filter { insns[it].opcode == Opcode.IGET_BOOLEAN }
                if (igetBools.size != 1) continue
                val igetIdx = igetBools.single()
                val ins = insns[igetIdx] as TwoRegisterInstruction
                if (ins.registerA > 255) {
                    throw PatchException("$PATCH: iget-boolean register v${ins.registerA} exceeds 8-bit move-result bound in ${m.definingClass}->${m.name}")
                }
                if (isBranchTarget(insns, igetIdx + 1)) {
                    throw PatchException("$PATCH: instruction ${igetIdx + 1} after iget-boolean is a branch target in ${m.definingClass}->${m.name}")
                }
                fieldReadTargets += m to igetIdx
            }
        }

        for ((method, igetIdx) in fieldReadTargets) {
            val mutable = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
            val ins = mutable.implementation!!.instructions.toList()[igetIdx] as TwoRegisterInstruction
            val reg = ins.registerA
            mutable.addInstructions(
                igetIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $SHOW_BADGE
                    move-result v$reg
                """,
            )
        }

        enableStatus("hideVerifiedBadges")
    }
}

private fun isBranchTarget(
    insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    targetIdx: Int,
): Boolean {
    if (targetIdx !in insns.indices) return false
    val offsets = IntArray(insns.size)
    var cur = 0
    for (i in insns.indices) {
        offsets[i] = cur
        cur += insns[i].codeUnits
    }
    val targetOff = offsets[targetIdx]
    return insns.indices.any { i ->
        val ins = insns[i]
        ins is OffsetInstruction && (offsets[i] + ins.codeOffset) == targetOff
    }
}
