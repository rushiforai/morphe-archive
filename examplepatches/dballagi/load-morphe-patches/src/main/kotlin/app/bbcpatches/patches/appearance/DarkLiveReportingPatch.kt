package app.bbcpatches.patches.appearance

import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.enableLiveFeature
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val darkLiveReportingPatch = bytecodePatch(
    name = "Dark live reporting",
    description = "Makes BBC live-reporting webpages follow the app's light or dark theme.",
    default = false,
) {
    category("Appearance")
    compatibleWith(bbcCompatibility)
    enableLiveFeature("themeEnabled")
}
