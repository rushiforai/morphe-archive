package dev.syrup.tekelsilen.patches.vodafone.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.addInstructionsBeforeReturn
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val POSTPAID_USAGE =
    "Lcom/vodafone/selfservis/feature/squad/care/ui/remainingusagepanel/postpaid/RemainingUseComponent;"

private const val HOME_FRAGMENT = "Lqx/u;"

@Suppress("unused")
val usageOnHomePatch =
    bytecodePatch(
        name = "Remaining usage on home screen",
        description = "Shows the full \"Kalan Kullanımlarım\" page on the home screen: the tariff card above the bill " +
            "and the add-on packages below it. Only for postpaid lines.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("usage_on_home")

            // The home screen of postpaid lines makes its usage card visible as soon as it is created.
            val (create, index) = mutableClassDefBy(HOME_FRAGMENT).methods.firstNotNullOfOrNull { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
                instructions.zipWithNext().indexOfFirst { (get, call) ->
                    get.opcode == Opcode.IGET_OBJECT &&
                        ((get as ReferenceInstruction).reference as FieldReference).type == POSTPAID_USAGE &&
                        ((call as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setVisibility"
                }.takeIf { it >= 0 }?.let { method to it }
            } ?: throw PatchException("The home screen does not show the usage card")
            val card = create.getInstruction<TwoRegisterInstruction>(index).registerA
            create.addInstructions(
                index + 2,
                "invoke-static { v$card }, Ldev/syrup/tekelsilen/extension/HomeUsage;->onHomeCreated(Landroid/view/View;)V",
            )

            // Called with the usage data each time the home screen loads or refreshes.
            methodOf(POSTPAID_USAGE, "c").addInstructionsBeforeReturn(
                "invoke-static/range { p0 .. p0 }, " +
                    "Ldev/syrup/tekelsilen/extension/HomeUsage;->onUsageLoaded(Landroid/view/View;)V",
            )
        }
    }
