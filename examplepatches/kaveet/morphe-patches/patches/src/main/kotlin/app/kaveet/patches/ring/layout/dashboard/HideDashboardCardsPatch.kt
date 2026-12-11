package app.kaveet.patches.ring.layout.dashboard

import app.kaveet.patches.ring.shared.Constants.COMPATIBILITY_RING
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/kaveet/extension/ring/HideDashboardCardsPatch;"

@Suppress("unused")
val hideDashboardCardsPatch = patch(
    name = "Hide dashboard cards",
    description = "Hides the shortcut tiles, in-app messages and promotions on the dashboard.",
) {
    compatibleWith(COMPATIBILITY_RING)

    extendWith("extensions/extension.mpe")

    execute {
        SubmitDashboardSectionsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->filterSections(Ljava/util/Map;)Ljava/util/Map;
                move-result-object p1
            """
        )
    }
}
