package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanApkFilesPatch = patch(
    name = "Clean APK Files",
    description = "Removes selected auxiliary files from the APK root. May affect some features.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC, AppCompatibilities.WEIBO_INTL, AppCompatibilities.NEAT_READER, AppCompatibilities.BATTERY_GURU, AppCompatibilities.VOMIC, AppCompatibilities.PIXEL_STUDIO, AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Cleanup")

    finalize {
        val auxiliaryFiles = setOf(
            "androidsupportmultidexversion.txt",
            "DebugProbesKt.bin",
            "kotlin-tooling-metadata.json",
            "stamp-cert-sha256",
        )
        val metadataPattern = Regex("""[^/]+\.(?:proto|properties)""")
        listApkEntries().filter { it in auxiliaryFiles || metadataPattern.matches(it) }
            .forEach { deleteResource(it) }
    }
}
