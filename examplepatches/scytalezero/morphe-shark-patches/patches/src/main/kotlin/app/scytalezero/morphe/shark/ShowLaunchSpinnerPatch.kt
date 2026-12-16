package app.scytalezero.morphe.shark

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/** Preserves launch callbacks while replacing the artwork with a loading spinner. */
val showLaunchSpinnerPatch = patch(
    name = "Show launch spinner",
    description = "Replaces SharkClean's launch artwork with a centered loading spinner while startup continues.",
    default = true,
) {
    compatibleWith(Constants.SHARKCLEAN)

    execute {
        resourceXml("res/values/styles.xml").use { styles ->
            styles.resource("LaunchTheme")
                .elementByAttribute("name", "android:windowBackground")
                .text = "@color/white"
        }

        resourceXml("res/layout/activity_launch.xml").use { layout ->
            listOf("activity_splash_logo", "leftStripe", "centerStripe", "rightStripe", "robot").forEach { id ->
                layout.elementByAttribute("android:id", "@id/$id")
                    .setAttribute("android:visibility", "invisible")
            }
            // Keep the existing launch view and animator listeners intact. This view is
            // independent of the shortened robot animation and stays visible until navigation.
            layout.root.appendChild("ProgressBar") {
                setAttribute("android:layout_width", "48dp")
                setAttribute("android:layout_height", "48dp")
                setAttribute("android:indeterminate", "true")
                setAttribute("app:layout_constraintTop_toTopOf", "parent")
                setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
                setAttribute("app:layout_constraintLeft_toLeftOf", "parent")
                setAttribute("app:layout_constraintRight_toRightOf", "parent")
            }
        }
    }
}
