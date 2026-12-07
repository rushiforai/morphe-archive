// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/RemovePlayServicesDialogPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Suppress Google Play Services missing/outdated error dialogs
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val removePlayServicesDialogPatch = patch(
    name = "Hide Play Services missing dialog",
    description = "Suppresses Google Play Services availability error dialogs and notifications on Huawei and de-Googled devices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.REMOVE_PLAY_SERVICES_DIALOG)

        val gmsAvail = "Lcom/google/android/gms/common/GoogleApiAvailability;"

        listOf(
            listOf("Landroid/app/Activity;", "I", "I"),
            listOf("Landroid/app/Activity;", "I", "I", "Landroid/content/DialogInterface\$OnCancelListener;"),
            listOf("Landroid/app/Activity;", "I", "Landroidx/activity/result/ActivityResultLauncher;", "Landroid/content/DialogInterface\$OnCancelListener;"),
        ).forEach { params ->
            exactMethodOrNull(
                gmsAvail,
                name = "showErrorDialogFragment",
                returnType = "Z",
                parameters = params,
            )?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $RUNTIME_CLASS->shouldSuppressPlayServicesDialog()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_keep_gms_dialog
                            const/4 v0, 0x0
                            return v0
                            :zaxor_sc_keep_gms_dialog
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        listOf(
            listOf("Landroid/app/Activity;", "I", "I"),
            listOf("Landroid/app/Activity;", "I", "I", "Landroid/content/DialogInterface\$OnCancelListener;"),
            listOf("Landroidx/fragment/app/Fragment;", "I", "I"),
            listOf("Landroidx/fragment/app/Fragment;", "I", "I", "Landroid/content/DialogInterface\$OnCancelListener;"),
        ).forEach { params ->
            exactMethodOrNull(
                gmsAvail,
                name = "getErrorDialog",
                returnType = "Landroid/app/Dialog;",
                parameters = params,
            )?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $RUNTIME_CLASS->shouldSuppressPlayServicesDialog()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_keep_gms_error_dialog
                            const/4 v0, 0x0
                            return-object v0
                            :zaxor_sc_keep_gms_error_dialog
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        listOf(
            listOf("Landroid/content/Context;", "I"),
            listOf("Landroid/content/Context;", "Lcom/google/android/gms/common/ConnectionResult;"),
        ).forEach { params ->
            exactMethodOrNull(
                gmsAvail,
                name = "showErrorNotification",
                returnType = "V",
                parameters = params,
            )?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $RUNTIME_CLASS->shouldSuppressPlayServicesDialog()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_keep_gms_notif
                            return-void
                            :zaxor_sc_keep_gms_notif
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
