package app.eviepatches.patches.backup

import app.eviepatches.shared.EVIE_EXTENSION
import app.eviepatches.shared.evieBackupManifestPatch
import app.eviepatches.shared.evieBackupCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val localBackupPatch = bytecodePatch(
    name = "Local backup and restore",
    description = "Replaces retired Google Drive backup with ZIP export/import through Android's file picker. Requires Android 11+.",
    default = false,
) {
    category("Backup")
    compatibleWith(evieBackupCompatibility)
    dependsOn(evieExtensionPatch, evieBackupManifestPatch)
    execute {
        val fragment = mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/settings/BackupRestoreSettingsFragment;",
        )
        val onCreate = fragment.methods.single { it.name == "onCreate" }
        val initIndex = onCreate.implementation!!.instructions.indexOfFirst {
            it is ReferenceInstruction && it.reference.toString() ==
                "Lcom/voxel/simplesearchlauncher/model/managers/BackupRestoreManager;->init(Landroidx/fragment/app/FragmentActivity;)V"
        }
        check(initIndex >= 0) { "Evie's original Drive initialization was not found." }
        onCreate.replaceInstruction(initIndex, "nop")
        fragment.methods.single { it.name == "onCreateView" }.addInstructions(
            0,
            """
                invoke-static {p1}, $EVIE_EXTENSION->backupView(Landroid/view/LayoutInflater;)Landroid/view/View;
                move-result-object v0
                return-object v0
            """,
        )
        fragment.methods.single { it.name == "onViewCreated" }.addInstructions(0, "return-void")
        fragment.methods.single { it.name == "onDetach" }.addInstructions(
            0,
            """
                invoke-super {p0}, Landroidx/fragment/app/Fragment;->onDetach()V
                return-void
            """,
        )
    }
}
