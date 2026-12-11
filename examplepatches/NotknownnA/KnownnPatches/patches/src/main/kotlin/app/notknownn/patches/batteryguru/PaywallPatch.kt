package app.notknownn.patches.batteryguru

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU

@Suppress("unused")
val paywallPatch = patch(
    name = "Hide premium glyph",
    description = "Removes the premium diamond glyph from the top bar.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        // Path-based and id-independent. The <vector> wrapper is kept so the id still resolves.
        resourceXml("res/drawable/ic_premium.xml").use { drawable ->
            drawable.elements("path").toList().forEach { it.remove() }
        }
    }
}
