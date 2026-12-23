package app.jofslash.patches.steam.reading

import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// React Native calls this when no screen of the app handled the back gesture; it closes the app.
private const val REACT_ACTIVITY = "Lcom/facebook/react/ReactActivity;"

@Suppress("unused")
val backGesturePatch = bytecodePatch(
    name = "Back gesture",
    description = "The back gesture goes back a page on store and community pages, like the arrow at the top " +
            "left, instead of closing the app. On the first page it leaves the app without closing it, so it " +
            "opens where you were.",
    default = true
) {
    category("Reading")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        // Only p0 is free here (the method has no registers of its own), so the extension does all of it.
        methodOf(REACT_ACTIVITY, "invokeDefaultOnBackPressed", emptyList()).addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/jofslash/extension/steam/BackGesture;->onBack(Landroid/app/Activity;)V
                return-void
            """
        )
    }
}
