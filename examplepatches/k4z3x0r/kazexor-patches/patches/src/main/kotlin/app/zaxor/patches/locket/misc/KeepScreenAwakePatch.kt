// patches/src/main/kotlin/app/zaxor/patches/locket/misc/KeepScreenAwakePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live toggle to keep screen awake while Locket is open

package app.zaxor.patches.locket.misc

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Applies `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` on `MainActivity` whenever enabled in
 * Zaxor Locket Settings so the screen never dims during framing, self-timer countdowns, or chats.
 */
@Suppress("unused")
val keepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Prevents the screen from dimming or sleeping while Locket is open (ideal for framing shots, self-timers, or reading History). [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_SCREEN_AWAKE)
    }
}
