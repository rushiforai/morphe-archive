/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.timecontrol

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.indexOfFirstOrThrow
import app.zaxor.patches.chess.shared.indexOfLast
import app.zaxor.patches.chess.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TIME_CONTROLS = "${Constants.EXTENSION_PACKAGE}/timecontrol/TimeControls;"

private val CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

@Suppress("unused")
val shortTimeControlsPatch = patch(
    name = "Time controls under a minute",
    description = "The custom time slider goes below one minute: 10, 15, 20, 30 and 45 seconds, " +
        "with or without increment, the way the website allows. Labels read \"30 sec\" and \"0:30+1\".",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("shortTimeControlsPatched")

        // The setter: slider stop -> minutes, instead of max(stop, 1). It lives in a shared
        // synthetic lambda (one switch case).
        val setterClass = classDefByOrNull { classDef ->
            classDef.methods.any { method ->
                val instructions = method.implementation?.instructions ?: return@any false
                instructions.any {
                    it.opcode == Opcode.INVOKE_STATIC && (it as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == "Ljava/lang/Math;" && reference.name == "max"
                    }
                } && instructions.any {
                    (it as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == "Lcom/chess/entities/GameTime;" &&
                            reference.name == "copy\$default"
                    }
                }
            }
        }
        (setterClass?.let { classDef ->
            mutableClassDefBy(classDef).methods.single { method ->
                val instructions = method.implementation?.instructions ?: return@single false
                instructions.any {
                    it.opcode == Opcode.INVOKE_STATIC && (it as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == "Ljava/lang/Math;" && reference.name == "max"
                    }
                } && instructions.any {
                    (it as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == "Lcom/chess/entities/GameTime;" &&
                            reference.name == "copy\$default"
                    }
                }
            }
        } ?: throw PatchException("The minutes setter was not found")).apply {
            val maxIndex = indexOfFirstOrThrow(description = "Math.max") {
                it.opcode == Opcode.INVOKE_STATIC &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Ljava/lang/Math;" && ref.name == "max"
                    }
            }
            val positionRegister = getInstruction<FiveRegisterInstruction>(maxIndex).registerC
            val toFloatIndex = indexOfFirstOrThrow(maxIndex, "int-to-float") { it.opcode == Opcode.INT_TO_FLOAT }
            val minutesRegister = getInstruction<TwoRegisterInstruction>(toFloatIndex).registerA
            // invoke max, move-result, int-to-float -> one call returning the float minutes.
            removeInstructions(maxIndex, toFloatIndex - maxIndex + 1)
            addInstructions(
                maxIndex,
                """
                    invoke-static { v$positionRegister }, $TIME_CONTROLS->minutesForPosition(I)F
                    move-result v$minutesRegister
                """,
            )
        }

        // The custom time row: the shared stepper (i) and the minutes row (b) in gamesetup.
        // The composable file was renamed g -> i in 4.10.27 and i -> f in 4.10.33 (same
        // methods, same shapes; 4.10.33 gave the name i to a composable class of its own).
        val gamesetup = mutableClassDefBy("Lcom/chess/features/gamesetup/compose/f;")
        // 1) The slider range: 0..max -> sliderMin()..max for the minutes stepper (max 120).
        val stepper = gamesetup.methods.single {
            it.name == "i" && it.returnType == "V" && it.parameterTypes.size == 7
        }
        stepper.apply {
            val code = instructions.toList()
            // The floating-point range type is obfuscated and moved in 4.10.27 (vk0 -> cl0);
            // its <init>(float, float) is the stable shape, and this method has exactly one.
            val rangeIndex = code.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.name == "<init>" &&
                            reference.parameterTypes.map(CharSequence::toString) == listOf("F", "F")
                    }
            }
            if (rangeIndex < 0) throw PatchException("The time slider range was not found")
            val range = getInstruction<FiveRegisterInstruction>(rangeIndex)
            // The receiver is registerC; the two float arguments follow it.
            val minFloat = range.registerD
            val maxFloat = range.registerE
            val toFloatMin = indexOfLast(rangeIndex) {
                it.opcode == Opcode.INT_TO_FLOAT && (it as OneRegisterInstruction).registerA == minFloat
            }
            val toFloatMax = indexOfLast(rangeIndex) {
                it.opcode == Opcode.INT_TO_FLOAT && (it as OneRegisterInstruction).registerA == maxFloat
            }
            if (toFloatMin < 0 || toFloatMax < 0) throw PatchException("The time slider bounds were not found")
            val minInt = getInstruction<TwoRegisterInstruction>(toFloatMin).registerB
            val minConst = indexOfLast(toFloatMin) {
                it.opcode in CONSTANTS && (it as OneRegisterInstruction).registerA == minInt
            }
            if (minConst < 0) throw PatchException("The time slider minimum was not found")
            // The floor replaces the slider's minimum constant outright, with no guard: the
            // `if-ne p2, vNN` this hook used to carry cannot assemble. if-ne is 22t (four-bit
            // registers) and this method's p2 sits above v15, so smali prints
            // "[8,20] ... v15" and emits nothing — and honouring the guard would have been
            // wrong anyway, because the instruction it was meant to skip is the minimum.
            removeInstructions(minConst, 1)
            addInstructions(
                minConst,
                """
                    invoke-static { }, $TIME_CONTROLS->sliderMin()I
                    move-result v$minInt
                """,
            )
        }

        // 2) The minutes row: show the slider position and the sub-minute label.
        val minutesRow = gamesetup.methods.single {
            it.name == "b" && it.returnType == "V" && it.parameterTypes.size == 4
        }
        minutesRow.apply {
            val code = instructions.toList()
            val callIndex = code.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == gamesetup.type &&
                            reference.name == "i" && reference.parameterTypes.size == 7
                    }
            }
            if (callIndex < 0) throw PatchException("The minutes row was not found")
            val call = getInstruction<RegisterRangeInstruction>(callIndex)
            val first = call.startRegister
            val label = "v${first + 1}"
            // The minutes value is read from the row's GameTime just before the call.
            val valueIndex = code.take(callIndex).indexOfLast { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is MethodReference && reference.definingClass == "Lcom/chess/entities/GameTime;" &&
                            reference.name == "getMinPerGame"
                    }
            }
            if (valueIndex < 0) throw PatchException("The time row's minutes were not found")
            val receiver = getInstruction<FiveRegisterInstruction>(valueIndex).registerC
            addInstructions(
                valueIndex,
                """
                    invoke-static { $label, v$receiver }, $TIME_CONTROLS->sliderLabel(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object $label
                """,
            )
            replaceInstruction(
                valueIndex + 2,
                "invoke-static { v$receiver }, $TIME_CONTROLS->sliderPosition(Ljava/lang/Object;)I",
            )
        }

        // "0:30+1" where the app would print "0+1".
        CompactLabelFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $TIME_CONTROLS->compactLabel(Ljava/lang/Object;Landroid/content/Context;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :morphe_app_label
                    return-object v0
                """,
                ExternalLabel("morphe_app_label", getInstruction(0)),
            )
        }
    }
}
