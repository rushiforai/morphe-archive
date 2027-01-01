package me.toidicakhia.patches.proxyman

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY

private const val LIST_BUILDER = "Lgd/a;"

@Suppress("unused")
val proxymanHideRatePromptPatch = patch(
    name = "Hide rate prompt",
    description = "Removes the \"Enjoy using Proxyman?\" rating row from the More tab.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val rateRows = ProxymanRateRowsFingerprint.match().method
        val stringIndex = rateRows.indexOfStringConstant("Enjoy using Proxyman?")
        if (stringIndex < 0) {
            throw PatchException("Rate prompt row string not found")
        }
        val listBuilderIndex = rateRows.findMethodCallAfter(stringIndex, LIST_BUILDER, "z")
        if (listBuilderIndex < 0) {
            throw PatchException("Rate prompt row list builder not found")
        }
        val moveResultIndex = rateRows.requireMoveResultAfter(listBuilderIndex)
        rateRows.addInstructions(
            moveResultIndex + 1,
            """
                invoke-static {v0}, $PROXYMAN_RUNTIME->filterRateRows(Ljava/util/List;)Ljava/util/List;
                move-result-object v0
            """.trimIndent(),
        )
    }
}
