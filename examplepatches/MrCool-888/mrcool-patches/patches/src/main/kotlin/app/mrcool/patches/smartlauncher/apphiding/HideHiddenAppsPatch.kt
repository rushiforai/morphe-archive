package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.smartlauncher.shared.signature.disableSignatureCheckPatch
import app.mrcool.patches.smartlauncher.shared.smartLauncherExtensionPatch
import app.mrcool.patches.smartlauncher.smartLauncher
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/mrcool/extension/smartlauncher/HiddenApps;"
private const val CATEGORY_BAR = "Lginlemon/flower/panels/drawer/category/CategoryLayout;"
private const val DRAWER_PANEL = "Lginlemon/flower/panels/drawer/DrawerPanel;"

@Suppress("unused")
val hideHiddenAppsPatch = bytecodePatch(
    name = "True app hiding",
    description = "Adds a switch under Manage hidden apps. While enabled, the App page menu entry is hidden and a 2-second hold on a category button or the All apps title opens Hidden apps."
) {
    compatibleWith(smartLauncher)
    dependsOn(smartLauncherExtensionPatch, disableSignatureCheckPatch)

    execute {
        // The three-dot button normally opens the native quick settings sheet.
        AppPageQuickSettingsFingerprint.apply {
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
                    invoke-static {}, Lqz1;->y()Lginlemon/flower/App;
                    move-result-object v$scratch
                    invoke-static {v$scratch}, $EXTENSION->isEnabled(Landroid/content/Context;)Z
                    move-result v$scratch
                    if-nez v$scratch, :skip_row
                """.trimIndent(),
                ExternalLabel("skip_row", method.instructions[addIndex + 1])
            )
        }

        // Compose caches the stock menu models in a StateFlow. Filter each rendered section.
        for ((fingerprint, contextRegister) in listOf(ComposePopupFingerprint to 14, ComposeMenuSectionFingerprint to 3)) {
            fingerprint.apply {
                val sectionIndex = method.instructions.indexOfFirst {
                    it.opcode == Opcode.IGET_OBJECT &&
                        (it as ReferenceInstruction).reference.toString() == "Lru8;->a:Ljava/util/List;"
                }
                if (sectionIndex < 0) throw PatchException("Compose menu section not found")
                val listRegister = (method.instructions[sectionIndex] as TwoRegisterInstruction).registerA
                method.addInstructions(
                    sectionIndex + 1,
                    """
                        invoke-static {}, Lqz1;->y()Lginlemon/flower/App;
                        move-result-object v$contextRegister
                        invoke-static {v$contextRegister, v$listRegister}, $EXTENSION->filterSection(Landroid/content/Context;Ljava/util/List;)Ljava/util/List;
                        move-result-object v$listRegister
                    """.trimIndent()
                )
            }
        }

        // Keep the category bar's own hit testing and cancellation of taps and drags.
        CategoryBarTouchFingerprint.apply {
            val timeoutIndex = method.instructions.indexOfFirst {
                it.opcode == Opcode.SGET &&
                    (it as ReferenceInstruction).reference.toString() == "$CATEGORY_BAR->R:I"
            }
            if (timeoutIndex < 0) throw PatchException("Category hold timeout not found")
            val delay = (method.instructions[timeoutIndex] as OneRegisterInstruction).registerA
            method.addInstructions(
                timeoutIndex + 1,
                """
                    invoke-static {p0, v$delay}, $EXTENSION->categoryHoldMillis(Landroid/view/View;I)I
                    move-result v$delay
                """.trimIndent()
            )
        }

        CategoryHoldFingerprint.apply {
            val categoryCastIndex = method.instructions.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST &&
                    (it as ReferenceInstruction).reference.toString() == CATEGORY_BAR
            }
            if (categoryCastIndex < 0) throw PatchException("Category hold callback not found")
            val bar = (method.instructions[categoryCastIndex] as OneRegisterInstruction).registerA
            method.addInstructionsWithLabels(
                categoryCastIndex + 1,
                """
                    invoke-static {v$bar}, $EXTENSION->canOpenFromHold(Landroid/view/View;)Z
                    move-result v2
                    if-eqz v2, :stock
                    invoke-virtual {v$bar}, $CATEGORY_BAR->n()$DRAWER_PANEL
                    move-result-object v2
                    invoke-static {v2}, $EXTENSION->openDrawer(Landroid/view/View;)V
                    return-void
                """.trimIndent(),
                ExternalLabel("stock", method.instructions[categoryCastIndex + 1])
            )
        }

        // The title is available as soon as the drawer view has been added.
        DrawerPanelFingerprint.apply {
            val addDrawerIndex = method.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() == "Landroid/view/ViewGroup;->addView(Landroid/view/View;)V"
            }
            if (addDrawerIndex < 0) throw PatchException("Drawer view not found")
            method.addInstructions(
                addDrawerIndex + 1,
                "invoke-static {p0}, $EXTENSION->attachTitle(Landroid/view/View;)V"
            )
        }

        // Use the real drawer action so its PIN and eligibility checks still run.
        OpenHiddenAppsFingerprint.apply {
            method.addInstructions(
                method.instructions.size - 1,
                """
                    check-cast p0, $DRAWER_PANEL
                    invoke-virtual {p0}, $DRAWER_PANEL->W()V
                """.trimIndent()
            )
        }

        // Add the persistent toggle to the Manage hidden apps screen.
        HiddenAppsActivityFingerprint.apply {
            method.addInstructions(
                method.instructions.size - 1,
                "invoke-static {p0}, $EXTENSION->installToggle(Landroid/app/Activity;)V"
            )
        }
    }
}
