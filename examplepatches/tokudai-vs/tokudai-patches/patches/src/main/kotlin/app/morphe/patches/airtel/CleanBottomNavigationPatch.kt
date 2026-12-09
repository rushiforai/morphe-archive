/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

@Suppress("unused")
val cleanBottomNavigationPatch = patch(
    name = "Clean bottom navigation",
    description = "Removes Finance (pay/money) and Shop tabs from the Airtel bottom navigation bar.",
) {
    compatibleWith(airtelCompatibility)
    dependsOn(layoutSanitizerPatch)

    execute {
        AirtelLayoutSanitizer.cleanBottomNav = true

        val homeViewModelClass = mutableClassDefBy("Lcom/myairtelapp/home/viewmodels/HomeActivityViewModel;")

        val getBottomNavOrderMethod = homeViewModelClass.methods.firstOrNull {
            it.name == "getBottomNavOrder" &&
                it.returnType == "Ljava/util/List;" &&
                it.parameters.isEmpty()
        } ?: throw PatchException(
            "Could not find method: Lcom/myairtelapp/home/viewmodels/HomeActivityViewModel;" +
                "->getBottomNavOrder()Ljava/util/List;",
        )

        getBottomNavOrderMethod.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                const/4 v1, 0x2
                invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V
                const-string v1, "manage"
                invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                const-string v1, "help"
                invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                return-object v0
            """.trimIndent(),
        )

        val getOrderedIconsMethod = homeViewModelClass.methods.firstOrNull {
            it.name == "getBottomNavigationOrderedIcons" &&
                it.returnType == "[Lcom/myairtelapp/data/dto/newHome/Details;" &&
                it.parameterTypes == listOf("Z")
        } ?: throw PatchException(
            "Could not find method: Lcom/myairtelapp/home/viewmodels/HomeActivityViewModel;" +
                "->getBottomNavigationOrderedIcons(Z)[Lcom/myairtelapp/data/dto/newHome/Details;",
        )

        val returnIndices = getOrderedIconsMethod.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
            .reversed()

        if (returnIndices.isEmpty()) {
            throw PatchException(
                "No return-object instructions found in " +
                    "HomeActivityViewModel;->getBottomNavigationOrderedIcons(Z)",
            )
        }

        returnIndices.forEach { (idx, reg) ->
            // Insert move-result/return after idx, then replace idx so branches targeting return-object stay wrapped.
            getOrderedIconsMethod.addInstructions(
                idx + 1,
                """
                    move-result-object v$reg
                    return-object v$reg
                """.trimIndent(),
            )
            getOrderedIconsMethod.replaceInstruction(
                idx,
                "invoke-static/range {v$reg .. v$reg}, " +
                    "Lapp/morphe/airtel/LayoutSanitizer;->filterBottomNavDetails(" +
                    "[Lcom/myairtelapp/data/dto/newHome/Details;)" +
                    "[Lcom/myairtelapp/data/dto/newHome/Details;",
            )
        }
    }
}
