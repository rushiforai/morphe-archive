package app.sjshb57.patches.geometrydash.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanAdvertisingResourcesPatch = patch(
    name = "Clean Advertising Resources",
    description = "Removes selected advertising assets and the AppLovin native crash reporter. May affect SDK initialization.",
    default = false
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO)
    category("Cleanup")

    finalize {
        listOf(
            "assets/ad-viewer/",
            "assets/audience_network/",
            "assets/bm_networks/",
            "assets/iads/",
            "lib/arm64-v8a/libapplovin-native-crash-reporter.so",
        ).forEach { deleteResource(it) }
    }
}
