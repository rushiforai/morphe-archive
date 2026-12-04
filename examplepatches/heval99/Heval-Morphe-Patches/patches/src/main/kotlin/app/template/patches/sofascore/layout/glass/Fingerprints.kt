package app.template.patches.sofascore.layout.glass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

// The floating bottom bar is a Compose pill (the content of DynamicBottomNavigation). Both composables
// are found by a string literal only R8 cannot rename; their class and method names rotate.

/** The pill: shadow, `surface_P` background, clip, then the tab row ("tab_bar_favorites" is a test tag). */
internal object GlassPillFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(string("tab_bar_favorites")),
)

/** The round first-tab button next to the pill ("specialHighlight" is the tag of its 2dp indicator). */
internal object GlassButtonFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(string("specialHighlight")),
)
