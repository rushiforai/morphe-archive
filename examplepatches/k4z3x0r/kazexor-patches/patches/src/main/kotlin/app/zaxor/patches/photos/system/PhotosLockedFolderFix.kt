/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosLockedFolderFix.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Structural Locked Folder (Mars) Instant Eligibility Fix

package app.zaxor.patches.photos.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.photosFieldRef
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosStringRef
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.WeakHashMap

/**
 * 100% structural, zero-R8-hardcoding fix ensuring Google Photos' native Locked Folder (Mars)
 * becomes immediately visible in Collections -> More collections -> Locked and Search for any
 * signed-in account (`accountId >= 0`), without blocking on slow `Larvl.COMPLETE` initial library
 * sync or false-positive Work Profile / Dual-App / Knox eligibility rejections.
 */
internal object PhotosLockedFolderFix {

    private const val ANCHOR_MARS_ELIGIBILITY = "com.google.android.apps.photos.mars.flags.eligibility"
    private const val ANCHOR_FULLY_MANAGED = "key_fully_managed"
    private const val ANCHOR_WORK_PROFILE = "key_work_profile"
    private const val ELIGIBLE_ENUM_NAME = "ELIGIBLE"

    private val appliedRuns = WeakHashMap<Any, Boolean>()

    internal fun isMarsEligibilityEvaluatorStrings(strings: Set<String>): Boolean =
        ANCHOR_MARS_ELIGIBILITY in strings &&
            ANCHOR_FULLY_MANAGED in strings &&
            ANCHOR_WORK_PROFILE in strings

    internal fun resolveEligibleEnumFieldFromClinit(
        enumType: String,
        instructions: List<Instruction>,
    ): String? {
        var sawEligible = false
        for (insn in instructions) {
            val s = insn.photosStringRef()
            if (s != null) {
                sawEligible = (s == ELIGIBLE_ENUM_NAME)
            }
            if (sawEligible && insn.opcode == Opcode.SPUT_OBJECT) {
                val fRef = insn.photosFieldRef()
                if (fRef != null && fRef.definingClass == enumType && fRef.type == enumType) {
                    return fRef.name
                }
            }
        }
        return null
    }

    internal fun buildUnlockInstructions(
        acctReg: Int,
        readyReg: Int,
        statusReg: Int,
        statusEnumType: String,
        eligibleFieldName: String,
    ): String? {
        if (acctReg !in 0..15 || readyReg !in 0..15 || statusReg !in 0..15) return null
        return """
            if-ltz v$acctReg, :kazexor_mars_skip_unlock
            const/4 v$readyReg, 0x1
            sget-object v$statusReg, $statusEnumType->$eligibleFieldName:$statusEnumType
            :kazexor_mars_skip_unlock
        """.trimIndent()
    }

    /**
     * Structurally locates the Mars eligibility evaluator and forces `ready = true` +
     * `status = ELIGIBLE` whenever `accountId >= 0` (signed in), preserving signed-out safety.
     */
    fun ensureLockedFolderEligible(): Int {
        synchronized(appliedRuns) {
            if (appliedRuns[packageMetadata] == true) return 0
            appliedRuns[packageMetadata] = true
        }

        var targetClsType: String? = null
        var targetMethodName: String? = null
        var targetParamTypes: List<String>? = null
        var targetReturnType: String? = null

        classDefForEach { cls ->
            if (targetClsType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                if (!m.returnType.startsWith("L")) continue
                val strings = insns.mapNotNull { it.photosStringRef() }.toSet()
                if (isMarsEligibilityEvaluatorStrings(strings)) {
                    targetClsType = cls.type
                    targetMethodName = m.name
                    targetParamTypes = m.parameterTypes.map(CharSequence::toString)
                    targetReturnType = m.returnType
                    return@classDefForEach
                }
            }
        }

        val clsType = targetClsType ?: return 0
        val methodName = targetMethodName ?: return 0
        val paramTypes = targetParamTypes ?: return 0
        val retType = targetReturnType ?: return 0

        val mutCls = mutableClassDefBy(clsType)
        val mutMethod = mutCls.methods.firstOrNull { m ->
            m.name == methodName &&
                m.returnType == retType &&
                m.parameterTypes.map(CharSequence::toString) == paramTypes &&
                m.implementation != null
        } ?: return 0

        val insns = mutMethod.implementation!!.instructions.toList()
        var ctorIdx = -1
        var statusEnumType: String? = null
        var acctReg = -1
        var readyReg = -1
        var statusReg = -1

        for (i in insns.indices) {
            val insn = insns[i]
            if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
            val ref = insn.photosMethodRef() ?: continue
            val ctorParams = ref.parameterTypes.map(CharSequence::toString)
            if (ref.definingClass != retType || ref.name != "<init>" || ctorParams.size != 3) continue
            if (ctorParams[0] != "I" || ctorParams[1] != "Z" || !ctorParams[2].startsWith("L")) continue

            val regs = when (insn) {
                is FiveRegisterInstruction -> Triple(insn.registerD, insn.registerE, insn.registerF)
                is RegisterRangeInstruction -> Triple(
                    insn.startRegister + 1,
                    insn.startRegister + 2,
                    insn.startRegister + 3,
                )
                else -> null
            } ?: continue

            ctorIdx = i
            statusEnumType = ctorParams[2]
            acctReg = regs.first
            readyReg = regs.second
            statusReg = regs.third
            break
        }

        if (ctorIdx < 0 || statusEnumType == null) return 0
        val enumDef = classDefByOrNull(statusEnumType) ?: return 0
        val clinit = enumDef.methods.firstOrNull { it.name == "<clinit>" && it.implementation != null } ?: return 0
        val eligibleField = resolveEligibleEnumFieldFromClinit(
            statusEnumType,
            clinit.implementation!!.instructions.toList(),
        ) ?: return 0

        val smali = buildUnlockInstructions(acctReg, readyReg, statusReg, statusEnumType, eligibleField)
            ?: return 0
        mutMethod.addInstructions(ctorIdx, smali)
        return 1
    }
}
