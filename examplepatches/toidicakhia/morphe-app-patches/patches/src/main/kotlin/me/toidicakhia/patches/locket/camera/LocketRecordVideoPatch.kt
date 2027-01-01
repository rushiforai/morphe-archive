/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Record video.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"
private const val RECORD_VIDEO = "Lme/toidicakhia/extension/locket/camera/LocketRecordVideo;"

private val RECORD_WIDE_CONST_OPCODES = setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32,
    Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16)

private val RECORDING_DURATION_REFERENCE = ImmutableMethodReference(SETTINGS, "effectiveRecordingDurationMs",
    listOf("J"), "J")

private fun MutableMethod.applyExtraRecordingDuration(register: Int) {
    val mutableImplementation = implementation
        ?: throw PatchException("Recording duration site has no mutable implementation.")
    val body = instructions.toList()
    val superCallIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("-><init>(") == true
    } ?: throw PatchException("Could not locate the super constructor call.")

    mutableImplementation.addInstruction(superCallIndex + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, register))
    mutableImplementation.addInstruction(
        superCallIndex + 1,
        BuilderInstruction3rc(
            Opcode.INVOKE_STATIC_RANGE, register, 2,
            RECORDING_DURATION_REFERENCE,
        ),
    )
}

@Suppress("unused")
val locketRecordVideoPatch = patch(
    name = "Record video",
    description = "Shows Locket's video camera mode and records clips with audio without " +
        "Locket Gold, up to the maximum recording time chosen in Locket Extra (1-60 seconds, " +
        "default 60). A Locket Extra switch can turn it off and a slider sets the video bitrate.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    dependsOn(locketCameraSettingsPatch)
    dependsOn(locketMicrophonePermissionPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markRecordVideoPatchApplied()V")
        }

        LocketCameraModeSelectorFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 3, "Lsfa;.c")
            addInstructions(
                0,
                """
                    invoke-static {}, $RECORD_VIDEO->shouldHideModePill()Z
                    move-result v0
                    if-eqz v0, :stock_mode_pill
                    move/from16 v0, p1
                    move/from16 v1, p2
                    move-object/from16 v2, p4
                    invoke-static {v0, v1, v2}, $RECORD_VIDEO->onModePillHidden(ZZLkotlin/jvm/functions/Function1;)V
                    return-void
                    :stock_mode_pill
                    nop
                """.trimIndent(),
            )
        }

        LocketFeatureGatesFingerprint.matchSingle().method.apply {
            val returnIndex = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (returnIndex < 0) {
                throw PatchException("Feature-gates builder has no object return.")
            }
            val register = (implementation!!.instructions[returnIndex] as OneRegisterInstruction).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static/range {v$register .. v$register}, $RECORD_VIDEO->enableVideoGates(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, Ljava/util/LinkedHashMap;
                """.trimIndent(),
            )
        }

        val captureStateInit = LocketCaptureStateInitFingerprint.matchSingle().method
        val captureRegisters = captureStateInit.implementation?.registerCount
            ?: throw PatchException("CaptureState constructor has no body.")
        val captureWidths = captureStateInit.parameters.map {
            // 🐉 record-video-patch-baafaf
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val durationRegister = captureRegisters - captureWidths.sum() - 1 +
            captureWidths.subList(0, captureWidths.lastIndex - 1).sum() + 1
        captureStateInit.applyExtraRecordingDuration(durationRegister)

        var patchedBounds = 0
        for (match in LocketRecordingDurationCheckFingerprint.matchAll()) {
            val method = match.method
            val body = method.instructions.toList()
            val setsDuration = body.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Laf5;->z1(J)V") == true
            }
            if (!setsDuration) {
                continue
            }
            for (index in body.indices.reversed()) {
                val instruction = body[index]
                if (instruction.opcode !in RECORD_WIDE_CONST_OPCODES) {
                    continue
                }
                val literalValue = (instruction as? WideLiteralInstruction)?.wideLiteral
                if (literalValue == 10001L) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-wide v$register, 0xea61")
                    patchedBounds++
                }
            }
        }
        if (patchedBounds == 0) {
            throw PatchException("Could not locate the recording duration validation.")
        }

        val triggerMethod = LocketCaptureTriggerDurationCheckFingerprint.matchSingle().method
        val triggerBody = triggerMethod.instructions.toList()
        var patchedTrigger = false
        for (index in triggerBody.indices.reversed()) {
            val instruction = triggerBody[index]
            if (instruction.opcode !in RECORD_WIDE_CONST_OPCODES) {
                continue
            }
            val literalValue = (instruction as? WideLiteralInstruction)?.wideLiteral
            if (literalValue == 10001L) {
                val register = (instruction as OneRegisterInstruction).registerA
                triggerMethod.replaceInstruction(index, "const-wide v$register, 0xea61")
                patchedTrigger = true
            }
        }
        if (!patchedTrigger) {
            throw PatchException("Could not locate the capture trigger duration validation.")
        }

        val goldAccessInit = LocketGoldAccessInitFingerprint.matchSingle().method
        val paramRegisters = goldAccessInit.implementation?.registerCount
            ?: throw PatchException("GoldAccess constructor has no body.")
        val goldWidths = goldAccessInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val standardRegister = paramRegisters - goldWidths.sum() - 1 +
            goldWidths.subList(0, 4).sum() + 1
        val goldRegister = standardRegister + goldWidths[4]
        goldAccessInit.applyExtraRecordingDuration(standardRegister)
        goldAccessInit.applyExtraRecordingDuration(goldRegister)

        LocketGoldAccessFingerprint.matchSingle().method.apply {
            val returnIndex = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (returnIndex < 0) {
                throw PatchException("GoldAccess builder has no object return.")
            }
            val register = (implementation!!.instructions[returnIndex] as OneRegisterInstruction).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static/range {v$register .. v$register}, $RECORD_VIDEO->extendDurations(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, Lds6;
                """.trimIndent(),
            )
        }

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = lastReturnVoidIndex(onCreate, "MainActivity.onCreate")
        onCreate.addInstruction(
            returnIndex,
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16).
            "invoke-static/range {p0 .. p0}, $MICROPHONE->requestIfNeeded(Landroid/app/Activity;)V",
        )
    }
}
