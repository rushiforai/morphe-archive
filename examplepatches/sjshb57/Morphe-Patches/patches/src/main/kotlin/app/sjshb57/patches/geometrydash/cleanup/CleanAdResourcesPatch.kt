package app.sjshb57.patches.geometrydash.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanAdResourcesPatch = patch(
    name = "Clean Advertising Resources",
    description = "Removes selected advertising assets and native libraries. May affect SDK initialization.",
    default = true
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Cleanup")

    finalize {
        listOf(
            "assets/ad-viewer/",
            "assets/audience_network/",
            "assets/bm_networks/",
            "assets/iads/",
            "lib/arm64-v8a/libapplovin-native-crash-reporter.so",
            "lib/arm64-v8a/libunitycoherencenative.so",
        ).forEach { deleteResource(it) }
    }
}
