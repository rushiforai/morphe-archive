package app.eviepatches.patches.appearance

import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.eviepatches.shared.evieFolderRenderingPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val folderColourPatch = bytecodePatch(
    name = "Folder icon colour",
    description = "Adds folder-background colour, opacity and independent size controls with closed- and open-folder previews.",
    default = false,
) {
    category("Appearance")
    compatibleWith(evieCompatibility)
    dependsOn(evieExtensionPatch, evieFolderRenderingPatch)
    execute {
        mutableClassDefBy("Lcom/voxel/launcher3/FolderIcon;").methods.single {
            it.name == "dispatchDraw"
        }.addInstructions(0, "invoke-static {p0}, Lapp/eviepatches/extension/FolderRendering;->prepare(Landroid/view/View;)V")
        val method = mutableClassDefBy("Lcom/voxel/launcher3/FolderIcon;").methods.single {
            it.name == "fromXml" && it.parameterTypes.size == 7
        }
        val index = method.implementation!!.instructions.indexOfFirst {
            it is ReferenceInstruction && it.reference.toString() == "Landroid/widget/ImageView;->setImageResource(I)V"
        }
        check(index >= 0) { "Evie's folder background initialization was not found." }
        val instruction = method.implementation!!.instructions.elementAt(index) as FiveRegisterInstruction
        method.replaceInstruction(
            index,
            "invoke-static {v${instruction.registerC}, v${instruction.registerD}}, " +
                "Lapp/eviepatches/extension/FolderAppearance;->background(Landroid/widget/ImageView;I)V",
        )
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/FolderSettingsFragment;").methods.single {
            it.name == "onViewCreated"
        }.addInstructions(
            0,
            "invoke-static {p0, p1}, Lapp/eviepatches/extension/FolderAppearance;->settings(Ljava/lang/Object;Landroid/view/View;)V",
        )
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/FolderSettingsFragment;").methods.single {
            it.name == "updateFolderShapeText"
        }.addInstructions(0, "invoke-static {p0}, Lapp/eviepatches/extension/FolderAppearance;->refresh(Ljava/lang/Object;)V")
    }
}
