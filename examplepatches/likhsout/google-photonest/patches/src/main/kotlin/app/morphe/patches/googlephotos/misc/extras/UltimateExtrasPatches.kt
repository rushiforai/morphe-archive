package app.morphe.patches.googlephotos.misc.extras

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.googlephotos.misc.gms.HomeActivityOnCreateFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.setExtensionIsPatchIncluded

/**
 * Google Photonest extras — each one is an independently selectable patch.
 *
 * Every extra is stock-first: the matching settings row only appears in the
 * Morphe Settings hub when the patch was applied at patch time, and the
 * runtime toggle inside it defaults to OFF.
 */
@Suppress("unused")
val fullSpeedNetworkPatch = bytecodePatch(
    name = "Full-Speed Background Network",
    description = "Keeps Google Photos at foreground-service priority with optional high-performance Wi-Fi " +
        "and partial wake locks so uploads and downloads keep full throughput while unfocused. " +
        "Supports a time-window scheduler, timed boost, and Wi-Fi/charging guards. Default OFF.",
    default = false,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/network/FullSpeedNetworkManager;",
        )
    }
}

@Suppress("unused")
val backupHealthPatch = bytecodePatch(
    name = "Backup Health & Pipeline Ledger",
    description = "Adds a Backup Health console for failed uploads, a list of local items that have no cloud copy " +
        "with the likely reason and a retry through Photos' own Back up now scheduler (retry needs the Toolkit patch), " +
        "a local pipeline & storage ledger self-check (spoofed profile, GmsCore binding, local/cloud counts, Doze status), " +
        "and the dry-run Storage Rescue Planner with keep-recent-days and RAW/HEIC/video skip rules.",
    default = false,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/backup/health/BackupHealth;",
        )
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/storage/StorageRescueManager;",
        )
        // Backup history: one read-only count while Photos is open. The hook returns at once
        // while Backup Health is off, and reuses the home-screen fingerprint other patches bind.
        HomeActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "Lapp/morphe/extension/shared/patches/backup/health/BackupHistoryStore;->onAppOpened(Landroid/app/Activity;)V",
        )
    }
}

@Suppress("unused")
val libraryPowerPatch = bytecodePatch(
    name = "Library Power",
    description = "Smart Views, date-drift audit and a versioned local library manifest export for the " +
        "on-device photo library.",
    default = false,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/library/LibraryPowerManager;",
        )
    }
}
