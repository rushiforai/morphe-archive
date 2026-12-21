package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.smartlauncher.shared.addBridge
import app.mrcool.patches.smartlauncher.shared.references
import app.mrcool.patches.smartlauncher.smartLauncher032UiPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/mrcool/extension/smartlauncher/HiddenApps;"
private const val DRAWER_PANEL = "Lginlemon/flower/panels/drawer/DrawerPanel;"
private const val GET_APP = "Law9;->I()Lginlemon/flower/App;"
private const val IS_ENABLED = "$EXTENSION->isEnabled(Landroid/content/Context;)Z"
private const val LIST = "Ljava/util/List;"
private const val FILTER_NAME = "filterSection032"
private const val FILTER_SECTION = "$EXTENSION->$FILTER_NAME($LIST)$LIST"
private const val LEGACY_FILTER_SECTION =
    "$EXTENSION->$FILTER_NAME(Landroid/content/Context;$LIST)$LIST"
private const val ATTACH_TITLE = "$EXTENSION->attachTitle032(Landroid/view/View;)V"
private const val OPEN_HIDDEN_APPS = "$DRAWER_PANEL->W()V"
private const val INSTALL_TOGGLE = "$EXTENSION->installToggle(Landroid/app/Activity;)V"

@Suppress("unused")
val hideHiddenAppsPatch = smartLauncher032UiPatch(
    name = "True app hiding",
    description = "Adds a switch under Manage hidden apps. While enabled, the App page menu entry is hidden and a 2-second hold on the All apps title opens Hidden apps.",
) {
    val sectionItems = "Ll29;->a:Ljava/util/List;"

    execute {
        // The three-dot button normally opens the native quick settings sheet.
        AppPageQuickSettingsFingerprint.apply {
            if (method.instructions.any { it.references(IS_ENABLED) }) return@apply
            val actionIndex = method.instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "ginlemon.flower.action_show_hidden_apps"
            }
            val addIndex = actionIndex + 2
            val addRow = method.instructions.getOrNull(addIndex) as? ReferenceInstruction
            if (actionIndex < 0 ||
                addRow?.reference.toString() != "Ljava/util/LinkedList;->add(Ljava/lang/Object;)Z"
            ) {
                throw PatchException("Hidden apps row not found in the quick settings sheet")
            }
            val scratch = (method.instructions[actionIndex] as OneRegisterInstruction).registerA
            method.addInstructionsWithLabels(
                addIndex,
                """
                    invoke-static {}, $GET_APP
                    move-result-object v$scratch
                    invoke-static {v$scratch}, $IS_ENABLED
                    move-result v$scratch
                    if-nez v$scratch, :skip_row
                """.trimIndent(),
                ExternalLabel("skip_row", method.instructions[addIndex + 1])
            )
        }

        // Morphe retains the extension class from an already-patched APK.
        val hiddenApps = mutableClassDefBy(EXTENSION)
        if (hiddenApps.methods.none { it.toString() == FILTER_SECTION }) {
            if (hiddenApps.methods.none { it.toString() == LEGACY_FILTER_SECTION }) {
                throw PatchException("Hidden apps list filter not found")
            }
            hiddenApps.addBridge(
                FILTER_NAME, listOf(LIST), LIST, 2,
                """
                    invoke-static {}, $GET_APP
                    move-result-object v0
                    if-eqz v0, :original_items
                    invoke-static {v0, p0}, $LEGACY_FILTER_SECTION
                    move-result-object p0
                    :original_items
                    return-object p0
                """.trimIndent(),
                isStatic = true
            )
        }

        // Compose caches the stock menu models in a StateFlow. Filter each rendered section.
        // The result goes back into the list register the stock read just filled, so the
        // injection needs no scratch register of its own.
        for (fingerprint in listOf(ComposePopupFingerprint, ComposeMenuSectionFingerprint)) {
            fingerprint.apply {
                val sectionIndex = method.instructions.indexOfFirst {
                    it.opcode == Opcode.IGET_OBJECT && it.references(sectionItems)
                }
                if (sectionIndex < 0) throw PatchException("Compose menu section not found")
                val listRegister = (method.instructions[sectionIndex] as TwoRegisterInstruction).registerA
                val insertionIndex = sectionIndex + 1
                val instructions = method.instructions

                // Older builds used a second register for the context. In the popup that
                // register is part of a live long, so remove the entire old hook.
                if (instructions.getOrNull(insertionIndex + 2)?.references(LEGACY_FILTER_SECTION) == true) {
                    if (!instructions[insertionIndex].references(GET_APP) ||
                        instructions[insertionIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT ||
                        instructions.getOrNull(insertionIndex + 3)?.opcode != Opcode.MOVE_RESULT_OBJECT
                    ) {
                        throw PatchException("Unexpected existing Hidden apps menu hook")
                    }
                    method.removeInstructions(insertionIndex, 4)
                }
                if (method.instructions.getOrNull(insertionIndex)?.references(FILTER_SECTION) == true) return@apply

                method.addInstructions(
                    insertionIndex,
                    """
                        invoke-static {v$listRegister}, $FILTER_SECTION
                        move-result-object v$listRegister
                    """.trimIndent()
                )
            }
        }

        // The category bar keeps its stock long-press menu (add, rename, remove),
        // which is also Pro-gated and must not be replaced by the hidden apps
        // gesture. Hidden apps opens from the drawer title only.

        // The title is available as soon as the drawer view has been added.
        DrawerPanelFingerprint.apply {
            if (method.instructions.any { it.references(ATTACH_TITLE) }) return@apply
            val addDrawerIndex = method.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() == "Landroid/view/ViewGroup;->addView(Landroid/view/View;)V"
            }
            if (addDrawerIndex < 0) throw PatchException("Drawer view not found")
            method.addInstructions(
                addDrawerIndex + 1,
                "invoke-static {p0}, $ATTACH_TITLE"
            )
        }

        // Use the real drawer action so its PIN and eligibility checks still run.
        OpenHiddenAppsFingerprint.apply {
            if (method.instructions.any { it.references(OPEN_HIDDEN_APPS) }) return@apply
            method.addInstructions(
                method.instructions.size - 1,
                """
                    check-cast p0, $DRAWER_PANEL
                    invoke-virtual {p0}, $OPEN_HIDDEN_APPS
                """.trimIndent()
            )
        }

        // Add the persistent toggle to the Manage hidden apps screen.
        HiddenAppsActivityFingerprint.apply {
            if (method.instructions.any { it.references(INSTALL_TOGGLE) }) return@apply
            method.addInstructions(
                method.instructions.size - 1,
                "invoke-static {p0}, $INSTALL_TOGGLE"
            )
        }
    }
}
