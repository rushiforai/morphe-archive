package app.template.patches.browser.volumekeys

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.Constants.COMPATIBILITY_LEMUR_BROWSER
import app.template.patches.shared.addInstructionsChecked

internal const val VOLUME_KEY_SCROLL = "Lapp/template/extension/volumekeys/VolumeKeyScroll;"

/** The browser window of Brave and Lemur (Chromium) and of Firefox (Fenix); both are manifest names. */
internal val BROWSER_ACTIVITIES = setOf(
    "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
    "Lorg/mozilla/fenix/HomeActivity;",
)

// An Android override, so its name and shape are stable. Every key press in the window passes here first.
internal object BrowserDispatchKeyEventFingerprint : Fingerprint(
    name = "dispatchKeyEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
    custom = { method, classDef -> classDef.type in BROWSER_ACTIVITIES && method.implementation != null },
)

@Suppress("unused")
val scrollWithVolumeKeysPatch = bytecodePatch(
    name = "Scroll with volume keys",
    description = "Scrolls the page with the volume keys while no sound is playing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE, COMPATIBILITY_LEMUR_BROWSER, COMPATIBILITY_FIREFOX)

    extendWith("extensions/volumekeys.mpe")

    execute {
        // The app goes on with the page key as if it had been pressed; every other event comes back as it was.
        BrowserDispatchKeyEventFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-static/range { p0 .. p1 }, $VOLUME_KEY_SCROLL->translate(Landroid/app/Activity;Landroid/view/KeyEvent;)Landroid/view/KeyEvent;
                move-result-object p1
            """,
        )
    }
}
