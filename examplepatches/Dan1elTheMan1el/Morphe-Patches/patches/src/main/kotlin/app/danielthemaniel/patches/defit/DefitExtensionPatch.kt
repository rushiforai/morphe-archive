package app.danielthemaniel.patches.defit

import app.morphe.patcher.patch.bytecodePatch

/**
 * Merges the shared DeFit extension dex (app.danielthemaniel.patches.defit.extension.*).
 *
 * Both Session Distance Notification and Auto Stop After Distance depend on
 * this, so the extension is merged exactly once no matter which combination of
 * those patches is selected.
 */
internal val defitExtensionPatch = bytecodePatch {
    extendWith("extensions/defit.dex")
}
