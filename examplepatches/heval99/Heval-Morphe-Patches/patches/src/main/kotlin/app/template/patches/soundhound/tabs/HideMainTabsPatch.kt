package app.template.patches.soundhound.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_SOUNDHOUND
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Hide main tabs"
internal const val NAVIGATION_ACTIVITY = "Lcom/melodis/midomiMusicIdentifier/appcommon/activity/shared/NavigationActivity;"

internal object ConfigureBottomBarFingerprint : Fingerprint(
    definingClass = NAVIGATION_ACTIVITY,
    name = "configureBottomNavigationView",
    returnType = "V",
    parameters = listOf(),
)

/** A bottom tab "Hide main tabs" can remove: its menu item id and its option. The search tab always stays. */
private class HideableTab(val id: String, key: String, title: String, default: Boolean) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("nav_playlist_collection", "hidePlaylists", "Playlists", default = true),
    HideableTab("nav_history", "hideHistory", "History", default = false),
)

// 2026-12-23: every screen with the bottom bar sets it up in this one method, where stock itself shows or
// hides its developer tab. The chosen items turn invisible right after the bar is found; they stay in the
// menu, so opening their page from elsewhere works as before.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDHOUND)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        val ids = hidden.map { resourceId(ResourceType.ID, it.id).toInt() }

        ConfigureBottomBarFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            fun field(index: Int) = (code[index] as? ReferenceInstruction)?.reference as? FieldReference
            val store = code.indices.singleOrNull { code[it].opcode == Opcode.IPUT_OBJECT && field(it)?.name == "bottomNavigationView" }
                ?: throw PatchException("$PATCH: the bottom bar is not stored exactly once in $definingClass->$name")
            // Right after it stock asks for Config, which overwrites the bar's register; v2 is unused so far.
            val next = (code[store + 1] as? ReferenceInstruction)?.reference as? MethodReference
            val bar = (code[store] as TwoRegisterInstruction).registerA
            if (next?.name != "getInstance" || implementation!!.registerCount != 4 || bar != 0) {
                throw PatchException("$PATCH: the code after the bottom bar's lookup changed in $definingClass->$name")
            }
            requireNoBranchTargetAt(store + 1, "$PATCH (bottom bar)")
            addInstructionsChecked(
                store + 1,
                ids.joinToString("\n") { id ->
                    """
                        iget-object v0, p0, ${field(store)}
                        invoke-virtual {v0}, Lcom/google/android/material/navigation/NavigationBarView;->getMenu()Landroid/view/Menu;
                        move-result-object v0
                        const v2, $id
                        invoke-interface {v0, v2}, Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;
                        move-result-object v0
                        const/4 v2, 0x0
                        invoke-interface {v0, v2}, Landroid/view/MenuItem;->setVisible(Z)Landroid/view/MenuItem;
                    """.trimIndent()
                },
            )
        }
    }
}
