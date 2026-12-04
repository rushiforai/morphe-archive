package arpit.morphe.patches.hevy.shared

import app.morphe.patcher.patch.Compatibility

/**
 * No `targets`: the patch resolves its anchor at patch time from the bundle's own string
 * table, so it is offered for every Hevy version and fails loudly instead of silently
 * mis-patching when the JS shape it needs is gone.
 */
val COMPATIBILITY_HEVY = Compatibility(
    name = "Hevy",
    packageName = "com.hevy",
    appIconColor = 0x101012,
)
