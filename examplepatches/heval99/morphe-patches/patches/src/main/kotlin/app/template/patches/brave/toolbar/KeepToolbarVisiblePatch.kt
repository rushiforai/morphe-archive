package app.template.patches.brave.toolbar

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.brave.userscripts.ApplicationOnCreateFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsChecked

@Suppress("unused")
val keepToolbarVisiblePatch = bytecodePatch(
    name = "Keep toolbar visible",
    description = "Stops the toolbars from hiding while you scroll, so \"Auto-hide toolbar with accessibility services\" has no effect.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    dependsOn(browserControlsHookPatch)

    execute {
        // The shared constraints hook maps BOTH (hide on scroll) to SHOWN once this is switched on at app
        // start, before any tab exists. HIDDEN (HTML5 video fullscreen) and SHOWN stay as they are, and
        // "Fullscreen mode", while it is on, takes precedence.
        ApplicationOnCreateFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static {}, $BROWSER_CONTROLS->enableKeepToolbarVisible()V",
        )
    }
}
