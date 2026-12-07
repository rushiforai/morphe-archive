package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import hdgenie.patches.homedepot.Constants.HOME_DEPOT

private const val BOTTOM_BAR = "Lcom/thehomedepot/apphost/navigation/THDBottomNavigationBarKt;"

/**
 * Every screen draws the bottom bar with the one function THDBottomNavigationBar. It returns at
 * once here, so the bar is never drawn. Home is reached with the house button of the fast item and
 * search pages, or with the back button.
 */
@Suppress("unused")
val hideBottomBarPatch = patch(
    name = "Hide bottom bar",
    description = "Removes the bottom bar (Home and Cart) completely. " +
        "The fast item and search pages have a Home button at the top instead.",
) {
    compatibleWith(HOME_DEPOT)

    execute {
        val bars = mutableClassDefByOrNull(BOTTOM_BAR)?.methods
            ?.filter { it.name == "THDBottomNavigationBar" && it.returnType == "V" }
            .orEmpty()
        if (bars.isEmpty()) throw PatchException("THDBottomNavigationBar was not found")

        bars.forEach { it.addInstructions(0, "return-void") }
    }
}
