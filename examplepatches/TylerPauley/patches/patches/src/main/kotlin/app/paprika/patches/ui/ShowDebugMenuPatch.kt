package app.paprika.patches.ui

import app.morphe.patcher.patch.patch
import app.paprika.patches.shared.Constants
import app.paprika.patches.shared.IlKit

/**
 * `SettingsFragment.OnCreatePreferences` builds the settings list and then hides the
 * "Debug" entry with `FindPreference("Debug").Visible = false;` as the last statement
 * before it returns. The entry is a full debug screen (`DebugFragment`): welcome-flow
 * previews for the Free, Standard and Premium plans, the purchase sheet in both price
 * variants, the sale prompt preview and reset, trial reset, purchase removal, a forced
 * GC, a forced exception and an HTTP failure probe.
 *
 * The final `ldc.i4.0` is flipped to `ldc.i4.1`, so the preference keeps its XML default
 * visibility and the handler that `OnCreatePreferences` already wires up stays intact.
 */
@Suppress("unused")
val showDebugMenuPatch = patch(
    name = "Show hidden debug menu",
    description = "Reveals the hidden Debug entry in Settings.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_PAPRIKA4)

    execute {
        IlKit.patchAssemblies(
            listOf(
                IlKit.lastBooleanArgumentTrue(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Android.Settings",
                    type = "SettingsFragment",
                    method = "OnCreatePreferences",
                ),
            ),
        )
    }
}
