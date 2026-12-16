package dev.syrup.tekelsilen.patches.vodafone.usage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val USED_AMOUNT = "Ldev/syrup/tekelsilen/extension/UsedAmount;"
private const val PACKAGE = "Lcom/vodafone/selfservis/core/model/general/DetailedPackageInfo;"

/** The remaining and total amount of one bar of the tariff card. */
private const val BAR = "Lr40/f;"

/** The composables of the usage page. */
private const val USAGE_UI = "Ls40/a;"

@Suppress("unused")
val showUsedAmountsPatch =
    bytecodePatch(
        name = "Show used amounts",
        description = "Shows how much internet, minutes and SMS have been used below the bars of the tariff card.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("used_amounts")

            methodOf("Lt40/t;", "q").apply {
                val (index, result) = implementation!!.instructions.withIndex()
                    .last { it.value.opcode == Opcode.RETURN_OBJECT }
                val bar = (result as OneRegisterInstruction).registerA
                addInstructions(index, "invoke-static { p0, v$bar }, $USED_AMOUNT->remember($PACKAGE$BAR)V")
            }

            // Internet, and the minutes and SMS next to each other. Both end with drawing the bar.
            listOf("r", "c0").forEach { name ->
                methodOf(USAGE_UI, name).apply {
                    val instructions = implementation!!.instructions.toList()
                    val drawBar = instructions.indexOfLast {
                        val method = (it as? ReferenceInstruction)?.reference as? MethodReference
                        method?.definingClass == USAGE_UI && method.name == "L"
                    }
                    if (drawBar < 0) throw PatchException("No bar in $USAGE_UI->$name")
                    val composer = (instructions[drawBar] as RegisterRangeInstruction).startRegister + 3
                    val bar = instructions.take(drawBar).last {
                        it.opcode == Opcode.IGET_BOOLEAN &&
                            ((it as ReferenceInstruction).reference as FieldReference).definingClass == BAR
                    } as TwoRegisterInstruction
                    addInstructions(
                        drawBar + 1,
                        "invoke-static { v${bar.registerB}, v$composer }, " +
                            "$USED_AMOUNT->show(${BAR}Landroidx/compose/runtime/o;)V",
                    )
                }
            }
        }
    }
