/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.feed.spoilers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Auto-reveal spoiler text"
private const val SPOILER_HOOK = "$EXTENSION_PACKAGE/feed/SpoilerReveal;"
private val IS_SPOILER_MEDIA_HASH = "is_spoiler_media".hashCode()

internal object AddSpoilerAnnotationFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("SpanUtil::addSpoilerAnnotation")),
)

@Suppress("unused")
val autoRevealSpoilersPatch = bytecodePatch(
    name = PATCH,
    description = "Automatically reveals both hidden spoiler text and blurred spoiler photos/videos in feeds, posts, " +
        "and replies without requiring a tap (leaves your own drafts untouched). Starts off in Threads X0R settings > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("autoRevealSpoilers")

        // 1. Text spoiler spans (SpanUtil::addSpoilerAnnotation)
        val method = AddSpoilerAnnotationFingerprint.method
        method.requireLocals(PATCH, 1)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SPOILER_HOOK->shouldAutoReveal()Z
                move-result v0
                if-eqz v0, :keep_spoiler
                return-void
            """,
            ExternalLabel("keep_spoiler", method.getInstruction(0)),
        )

        // 2A. Pando TreeJNI is_spoiler_media getters (e.g. LX/1j7;->DYF()Ljava/lang/Boolean;)
        val pandoMediaSpoilerGetters = mutableListOf<Method>()
        // 2B. GraphQLData direct hash reads of is_spoiler_media (excluding DraftsPreviewRepository)
        val graphqlMediaSpoilerReads = mutableListOf<Triple<String, Method, List<Pair<Int, String>>>>()

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_ROOT) || cd.type.contains("DraftsPreviewRepository")) return@classDefForEach
            for (m in cd.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Ljava/lang/Boolean;" &&
                    insns.size <= 12 &&
                    insns.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == IS_SPOILER_MEDIA_HASH } &&
                    insns.any { it.getReference<MethodReference>()?.name == "getOptionalBooleanValueByHashCode" }
                ) {
                    pandoMediaSpoilerGetters += m
                    continue
                }
                val hits = mutableListOf<Pair<Int, String>>()
                for (i in 0 until insns.size - 2) {
                    val lit = insns[i] as? NarrowLiteralInstruction ?: continue
                    if (lit.narrowLiteral != IS_SPOILER_MEDIA_HASH) continue
                    val hashReg = (insns[i] as? OneRegisterInstruction)?.registerA ?: continue
                    val call = insns[i + 1]
                    if (call.opcode != Opcode.INVOKE_INTERFACE && call.opcode != Opcode.INVOKE_INTERFACE_RANGE) continue
                    val ref = call.getReference<MethodReference>() ?: continue
                    if (ref.parameterTypes.size != 1 || ref.parameterTypes[0].toString() != "I") continue
                    val argReg = when (call) {
                        is FiveRegisterInstruction -> if (call.registerCount == 2) call.registerD else -1
                        is RegisterRangeInstruction -> if (call.registerCount == 2) call.startRegister + 1 else -1
                        else -> -1
                    }
                    if (argReg != hashReg) continue
                    val move = insns[i + 2]
                    val destReg = (move as? OneRegisterInstruction)?.registerA ?: continue
                    if (destReg > 255) continue
                    if (isBranchTarget(insns, i + 3)) continue
                    when {
                        ref.returnType == "Z" && move.opcode == Opcode.MOVE_RESULT -> {
                            hits += (i + 3) to """
                                invoke-static/range { v$destReg .. v$destReg }, $SPOILER_HOOK->revealMediaFlag(Z)Z
                                move-result v$destReg
                            """.trimIndent()
                        }
                        ref.returnType == "Ljava/lang/Boolean;" && move.opcode == Opcode.MOVE_RESULT_OBJECT -> {
                            hits += (i + 3) to """
                                invoke-static/range { v$destReg .. v$destReg }, $SPOILER_HOOK->revealMediaFlagObj(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                                move-result-object v$destReg
                            """.trimIndent()
                        }
                    }
                }
                if (hits.isNotEmpty()) {
                    graphqlMediaSpoilerReads += Triple(cd.type, m, hits)
                }
            }
        }

        for (getter in pandoMediaSpoilerGetters) {
            val mutable = mutableClassDefBy(getter.definingClass).findMutableMethodOf(getter)
            mutable.requireLocals(PATCH, 1)
            mutable.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $SPOILER_HOOK->shouldAutoReveal()Z
                    move-result v0
                    if-eqz v0, :keep_media_spoiler
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """,
                ExternalLabel("keep_media_spoiler", mutable.getInstruction(0)),
            )
        }

        for ((cls, m, hits) in graphqlMediaSpoilerReads) {
            val mutable = mutableClassDefBy(cls).findMutableMethodOf(m)
            for ((insertIdx, smali) in hits.sortedByDescending { it.first }) {
                mutable.addInstructions(insertIdx, smali)
            }
        }

        enableStatus("autoRevealSpoilers")
    }
}

private fun isBranchTarget(insns: List<Instruction>, targetIdx: Int): Boolean {
    if (targetIdx < 0 || targetIdx >= insns.size) return false
    val offsets = IntArray(insns.size)
    var cur = 0
    for (i in insns.indices) {
        offsets[i] = cur
        cur += insns[i].codeUnits
    }
    val targetOffset = offsets[targetIdx]
    for (i in insns.indices) {
        val ins = insns[i]
        if (ins is OffsetInstruction && offsets[i] + ins.codeOffset == targetOffset) return true
    }
    return false
}
