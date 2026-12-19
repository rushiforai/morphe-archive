package app.packpatches.patches.deliveries.category

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val sortCategoriesPatch = patch(
    name = "Sort categories alphabetically",
    description = "Sorts the category list in alphabetical order, with accented letters next to their letter.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        CategoryCompareFingerprint.method.apply {
            val index = instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/String;->compareToIgnoreCase(Ljava/lang/String;)I"
            }
            val call = getInstruction(index) as FiveRegisterInstruction
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "Lapp/packpatches/extension/deliveries/CategorySortPatch;->compare(Ljava/lang/String;Ljava/lang/String;)I"
            )
        }
    }
}
