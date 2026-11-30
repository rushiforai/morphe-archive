package app.eviepatches.patches.appearance

import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

@Suppress("unused")
val iconSearchPatch = bytecodePatch(
    name = "Fix icon search",
    description = "Fixes icon matching and adds grouped search across all installed icon packs.",
    default = false,
) {
    category("Appearance")
    compatibleWith(evieCompatibility)
    dependsOn(evieExtensionPatch)
    execute {
        val method = mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/appoptions/IconSearchHelper;",
        ).methods.single {
            it.name == "queryList" && it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/util/List;")
        }
        method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, Lapp/eviepatches/extension/IconSearch;->query(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )
        mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/appoptions/ChangeIconFragment;",
        ).methods.single { it.name == "onViewCreated" }.addInstructions(
            0,
            "invoke-static {p0, p1}, Lapp/eviepatches/extension/AllIconSearch;->attach(Ljava/lang/Object;Landroid/view/View;)V",
        )
        val picker = mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/appoptions/IconPickerFragment;",
        ).methods.single { it.name == "onViewCreated" }
        picker.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, Lapp/eviepatches/extension/AllIconSearch;->bind(Ljava/lang/Object;Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :original_picker
                return-void
            """,
            ExternalLabel("original_picker", picker.implementation!!.instructions.first()),
        )
    }
}
