package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.smartlauncher.shared.addBridge
import app.mrcool.patches.smartlauncher.shared.references
import app.mrcool.patches.smartlauncher.smartLauncherUiPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/mrcool/extension/smartlauncher/HiddenApps;"
private const val DRAWER_PANEL = "Lginlemon/flower/panels/drawer/DrawerPanel;"
private const val GET_APP = "Lzz9;->L()Lginlemon/flower/App;"
private const val IS_ENABLED = "$EXTENSION->isEnabled(Landroid/content/Context;)Z"
private const val LIST = "Ljava/util/List;"
private const val FILTER_NAME = "filterSection"
private const val FILTER_SECTION = "$EXTENSION->$FILTER_NAME($LIST)$LIST"
private const val FILTER_WITH_CONTEXT =
    "$EXTENSION->$FILTER_NAME(Landroid/content/Context;$LIST)$LIST"
private const val ATTACH_TITLE = "$EXTENSION->attachTitle(Landroid/view/View;)V"
private const val OPEN_HIDDEN_APPS = "$DRAWER_PANEL->W()V"
private const val INSTALL_TOGGLE = "$EXTENSION->installToggle(Landroid/app/Activity;)V"

@Suppress("unused")
val hideHiddenAppsPatch = smartLauncherUiPatch(
    name = "True app hiding",
    description = "Adds a switch under Manage hidden apps. While enabled, the App page menu entry is hidden and a 2-second hold on the All apps title opens Hidden apps.",
) {
    val sectionItems = "La69;->a:Ljava/util/List;"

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

        // Resolve the app inside the bridge so Compose only needs the list register.
        val hiddenApps = mutableClassDefBy(EXTENSION)
        if (hiddenApps.methods.none { it.toString() == FILTER_SECTION }) {
            if (hiddenApps.methods.none { it.toString() == FILTER_WITH_CONTEXT }) {
                throw PatchException("Hidden apps list filter not found")
            }
            hiddenApps.addBridge(
                FILTER_NAME, listOf(LIST), LIST, 2,
                """
                    invoke-static {}, $GET_APP
                    move-result-object v0
                    if-eqz v0, :original_items
                    invoke-static {v0, p0}, $FILTER_WITH_CONTEXT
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
