// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/misc/KeepScreenAwakePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live toggle to keep screen awake while Locket is open
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (MainActivity FLAG_KEEP_SCREEN_ON live toggle concept)

package io.github.ryuuseiakira.locket.patches.locket.misc

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `LocketLifecycle.onActivityResumed` / `LocketLifecycle.applyKeepScreenAwake(Activity)`.
 * Mechanism: Applies or clears `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` on `MainActivity`
 * whenever enabled so the screen never dims during framing, self-timer countdowns, or chats.
 * Constraint: Live toggleable in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val keepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Prevents the screen from dimming or sleeping while Locket is open (ideal for framing shots, self-timers, or reading History). [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_SCREEN_AWAKE)
    }
}
