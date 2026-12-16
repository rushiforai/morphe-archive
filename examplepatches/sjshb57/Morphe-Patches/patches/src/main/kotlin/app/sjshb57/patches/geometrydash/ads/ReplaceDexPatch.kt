package app.sjshb57.patches.geometrydash.ads

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.sjshb57.patches.shared.compat.AppCompatibilities

private val clearOriginalClassesPatch = patch {
    execute {
        removeClasses { true }
    }
}

@Suppress("unused")
val replaceDexPatch = patch(
    name = "Replace Dex",
    description = "Replaces all original DEX files with a clean ad-free DEX.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Ads")
    dependsOn(clearOriginalClassesPatch)
    extendWith("extensions/geometrydash/classes.dex")

    execute {
        val mainActivityDescriptor = "L${REPLACEMENT_MAIN_ACTIVITY.replace('.', '/')};"
        check(classDefByOrNull(mainActivityDescriptor) != null) {
            "Missing replacement class: $mainActivityDescriptor"
        }
    }
}
