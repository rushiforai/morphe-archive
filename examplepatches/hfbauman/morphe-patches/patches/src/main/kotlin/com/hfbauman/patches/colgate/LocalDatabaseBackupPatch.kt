package com.hfbauman.patches.colgate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import com.hfbauman.patches.colgate.ColgateConstants.COMPATIBILITY_COLGATE_CONNECT
import org.w3c.dom.Element

private const val DB_MANAGER_CLASS = "Lcom/hfbauman/morphe/extension/colgate/OfflineDbManager;"

private val renameGetMyDataStringPatch = resourcePatch {
    execute {
        document("res/values/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val node = strings.item(i)
                if (node !is Element) continue
                val name = node.getAttribute("name")
                if (name == "settings_section_account_getMyData_title" || name == "settings_get_my_data") {
                    node.textContent = "Backup & restore local data"
                }
            }
        }
    }
}

@Suppress("unused")
val localDatabaseBackupPatch = patch(
    name = "Local database backup & restore",
    description = "Replaces 'Email me my data' in Settings with a local .zip backup & restore picker, and automatically mirrors databases to Android/data/<pkg>/files/backup/.",
    default = true
) {
    compatibleWith(COMPATIBILITY_COLGATE_CONNECT)

    dependsOn(renameGetMyDataStringPatch)

    extendWith("extensions/colgate.mpe")

    execute {
        // 1. Auto-restore from files/restore/ before Room opens & auto-mirror to files/backup/
        AppDelegateOnCreateFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/kolibree/android/app/b;->d:Lcom/kolibree/android/app/a;
                invoke-static {v0}, $DB_MANAGER_CLASS->onAppCreate(Landroid/app/Application;)V
            """
        )

        // 2. Replace Settings -> "Email me my data" click so it skips the network call and opens our dialog directly
        SettingsGetMyDataClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $DB_MANAGER_CLASS->showBackupRestoreDialogOnCurrentActivity()V
                return-void
            """
        )

        // 3. Show our local Export (.zip) / Restore (.zip) picker dialog in SettingsActivity
        SettingsShowGetMyDataDialogFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $DB_MANAGER_CLASS->showBackupRestoreDialog(Landroid/app/Activity;)V
                return-void
            """
        )
    }
}
