package app.yair.patches.mysudo.backup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import app.yair.patches.mysudo.shared.EXTENSION
import app.yair.patches.mysudo.shared.sharedExtensionPatch

/** Settings > Backup & Import/Export. */
object BackupSettingsCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/features/backup/settings/BackupSettingsFragment;",
    name = "onViewCreated",
)

/** "Welcome back": asks for the recovery password when there is a backup but no account. */
object PasswordScreenCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/features/backup/welcomeback/WelcomeBackFragment;",
    name = "onViewCreated",
)

@Suppress("unused")
val backupFilePatch = patch(
    name = "Backup to a file",
    description = "Saves your encrypted account backup to any file or folder you choose, without Google Drive, and " +
        "restores it after a reinstall. You need your recovery password to restore.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    dependsOn(sharedExtensionPatch)

    execute {
        BackupSettingsCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION/BackupFile;->addSaveRow(Landroid/view/View;)V",
        )
        PasswordScreenCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION/BackupFile;->addToPasswordScreen(Landroid/view/View;)V",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", "app.yair.extension.mysudo.BackupFileActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|uiMode")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            }
        }
    }
}
