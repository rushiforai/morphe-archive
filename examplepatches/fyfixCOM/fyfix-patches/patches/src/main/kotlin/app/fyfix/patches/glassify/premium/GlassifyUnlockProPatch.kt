package app.fyfix.patches.glassify.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.glassify.shared.Constants.COMPATIBILITY_GLASSIFY

private val PRO_GETTERS = setOf(
    "isProUser",
    "isAppInProMode",
    "isExclusiveWidgetUnlocked"
)

/**
 * Unlocks every Pro feature.
 *
 * Glassify keeps its Pro state in a single model class, `Lvv4;` ("SecureModel"),
 * and the whole app reads it through three getters: `isProUser()`,
 * `isAppInProMode()` and `isExclusiveWidgetUnlocked(int)`. A bytecode scan of the
 * shipped APK shows the backing field is never read directly outside the model
 * itself, so returning `true` from those three getters flips every gate in the
 * app at once — widgets, services and the Compose UI — without touching any
 * billing code.
 */
@Suppress("unused")
val glassifyUnlockProPatch = bytecodePatch(
    name = "Glassify Unlock Pro",
    description = "Unlocks every Pro feature: app-wide Pro mode, all Pro widgets " +
        "and the exclusive widgets.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GLASSIFY)

    execute {
        // Only boolean getters are forced, so no patched method can end up with
        // a mismatched return type.
        runCatching {
            mutableClassDefBy("Lvv4;").methods
                .filter { method ->
                    method.name in PRO_GETTERS && method.returnType == "Z"
                }
                .forEach { method ->
                    method.returnEarly(true)
                }
        }
    }
}
