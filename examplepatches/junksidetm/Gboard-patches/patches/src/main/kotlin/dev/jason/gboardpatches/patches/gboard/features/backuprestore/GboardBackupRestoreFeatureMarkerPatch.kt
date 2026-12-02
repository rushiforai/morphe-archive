package dev.jason.gboardpatches.patches.gboard.features.backuprestore

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardBackupRestoreFeatureMarkerPatch = resourcePatch(
    description = "Mark the Backup & Restore feature as applied to the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(BACKUP_RESTORE_FEATURE_MARKER)
    }
}

internal const val BACKUP_RESTORE_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.backup_restore"
