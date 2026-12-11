package app.kaveet.patches.ring.layout.neighbors

import app.kaveet.patches.ring.shared.Constants.COMPATIBILITY_RING
import app.kaveet.patches.ring.shared.hideSidebarItems
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** Sidebar entries for the Neighbors feed and its related screens. */
private val hiddenMenuTypes = listOf("NEIGHBORS", "COMMUNITY", "INVITE_NEIGHBORS")

/** Replaces the `move-result` of the matched boolean with a constant. */
private fun Fingerprint.overrideBooleanResult(filterIndex: Int, value: Boolean) {
    val index = instructionMatches[filterIndex].index
    val register = method.getInstruction<OneRegisterInstruction>(index).registerA
    method.replaceInstruction(index, "const/4 v$register, ${if (value) "0x1" else "0x0"}")
}

@Suppress("unused")
val hideNeighborsPatch = patch(
    name = "Hide Neighbors",
    description = "Hides Neighbors from the dashboard, sidebar and toolbar.",
) {
    compatibleWith(COMPATIBILITY_RING)

    execute {
        // Dashboard tile: take the app's own "moved to For You" path, which resolves the tile as hidden.
        NeighborsShortcutStateFingerprint.overrideBooleanResult(filterIndex = 1, value = true)

        // Toolbar: treat Invite Neighbors as disabled, so the app shows ActionMenuItem.Hidden instead.
        InviteNeighborsActionFingerprint.overrideBooleanResult(filterIndex = 1, value = false)

        // Sidebar: drop the Neighbors entries.
        hideSidebarItems(hiddenMenuTypes, labelSuffix = "neighbors")
    }
}
