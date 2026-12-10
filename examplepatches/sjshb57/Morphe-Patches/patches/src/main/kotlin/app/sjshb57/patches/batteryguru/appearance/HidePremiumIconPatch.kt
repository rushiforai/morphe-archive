package app.sjshb57.patches.batteryguru.appearance

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hidePremiumIconPatch = patch(
    name = "Hide Premium Icon",
    description = "Hides the Premium icon without changing subscription status or click actions.",
    default = true
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Appearance")
    execute {
        resourceXml("res/drawable/ic_premium.xml").use { drawable ->
            check(drawable.root.tag == "vector")
            val paths = drawable.elements("path").toList()
            check(paths.isNotEmpty())
            paths.forEach {
                it.setAttribute("android:fillAlpha", "0.0")
                it.setAttribute("android:strokeAlpha", "0.0")
            }
        }
    }
}
