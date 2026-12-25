package app.morphe.patches.torquelite.ad

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.shared.CallRewrite
import app.morphe.patches.torque.shared.methodReference
import app.morphe.patches.torque.shared.rewriteCalls
import app.morphe.patches.torquelite.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torquelite.misc.extension.MAIN_ACTIVITY
import app.morphe.patches.torquelite.misc.extension.torqueLiteExtensionPatch
import app.morphe.patches.torquelite.shared.Constants.COMPATIBILITY_TORQUE_LITE
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/HideAdsPatch;"
private const val AD_VIEW = "Lcom/google/android/gms/ads/AdView;"

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides the ad banner at the bottom of the screen, and stops loading ads.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_LITE)

    dependsOn(torqueLiteExtensionPatch)

    execute {
        // The banner is added below the dashboard each time the layout is built.
        val added = rewriteCalls(
            listOf(
                CallRewrite(
                    "Landroid/widget/LinearLayout;", "addView", "Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;", "V",
                    "$EXTENSION_CLASS->addView(Landroid/widget/LinearLayout;Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V",
                    inClass = MAIN_ACTIVITY,
                )
            )
        ).values.sum()
        check(added >= 2) { "Ad banner layout changed" }

        // Loading an ad.
        var loads = 0
        mutableClassDefBy(MAIN_ACTIVITY).methods.forEach { method ->
            val instructions = method.implementation?.instructions ?: return@forEach
            instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.methodReference()?.let {
                    it.definingClass == AD_VIEW && it.name == "ˊ" && it.returnType == "V"
                } == true
            }.map { it.index }.forEach { index ->
                method.replaceInstruction(index, "nop")
                loads++
            }
        }
        check(loads >= 2) { "Ad loading changed" }
    }
}
