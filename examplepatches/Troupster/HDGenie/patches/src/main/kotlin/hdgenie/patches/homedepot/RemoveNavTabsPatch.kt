package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import hdgenie.patches.homedepot.Constants.EXTENSION
import hdgenie.patches.homedepot.Constants.HOME_DEPOT
import hdgenie.patches.homedepot.Constants.NAV_BAR

private const val NAV_CONFIG = "Lcom/thehomedepot/apphost/navigation/BottomNavConfig;"

/**
 * The bottom bar is built by BottomNavConfig.getBottomNavItems, one BottomNavItem per tab. The
 * list is passed through NavBar.keepTabs before it is returned, which drops the Shop, Pro Xtra
 * (account) and Store Mode tabs. Home and Cart stay.
 */
@Suppress("unused")
val removeNavTabsPatch = patch(
    name = "Remove Shop, Pro Xtra and Store Mode tabs",
    description = "Removes the Shop, Pro Xtra (account) and Store Mode buttons from the bottom bar.",
) {
    compatibleWith(HOME_DEPOT)

    extendWith(EXTENSION)

    execute {
        val method = mutableClassDefByOrNull(NAV_CONFIG)?.methods?.singleOrNull { it.name == "getBottomNavItems" }
            ?: throw PatchException("BottomNavConfig.getBottomNavItems was not found")

        val instructions = method.implementation!!.instructions.toList()
        // From the last return to the first, so the indexes of the earlier ones stay valid.
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }.reversed()
        if (returns.isEmpty()) throw PatchException("getBottomNavItems has no return")

        for (index in returns) {
            val register = (instructions[index] as OneRegisterInstruction).registerA
            method.addInstructions(
                index,
                """
                    invoke-static/range { v$register .. v$register }, $NAV_BAR->keepTabs(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$register
                """.trimIndent(),
            )
        }
    }
}
