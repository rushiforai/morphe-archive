package semicoloncolonel.mobilestream.patches.whitehouse.misc

import app.morphe.patcher.patch.rawResourcePatch
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle
import semicoloncolonel.mobilestream.patches.whitehouse.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// White House 47.7.8 — Skip launch video.
//
// The app is React Native, and its screens are Hermes bytecode (version 96)
// in assets/index.android.bundle. At launch, RootLayout reads "hasSeenIntro"
// from storage, and an unnamed callback then sets the intro state to
// (value !== "true"), hides the splash screen, and starts OneSignal. While
// that state is true, IntroVideo plays the intro clip over the app.
//
// That callback is the only unnamed function that both hides the splash
// screen and starts OneSignal. Its comparison, "StrictNeq r1, r3, r1", is
// replaced with "LoadConstFalse r1" twice (the same four bytes), so the intro
// state is always false. The splash screen and OneSignal steps are unchanged.
//
// 47.8.1 moved to bytecode version 99, which renumbers the opcodes and compares
// other registers: "StrictNeq r1, r3, r4".
// ─────────────────────────────────────────────────────────────────────────────

private const val STRICT_NEQ_V96 = 17
private const val LOAD_CONST_FALSE_V96 = 121
private const val STRICT_NEQ_V99 = 25
private const val LOAD_CONST_FALSE_V99 = 150

@Suppress("unused")
val skipLaunchVideoPatch = rawResourcePatch(
    name = "Skip launch video",
    description = "Skips the intro clip that plays when the app opens.",
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        val v99 = bundle.version == 99
        val strictNeq = (if (v99) STRICT_NEQ_V99 else STRICT_NEQ_V96).toByte()
        val loadConstFalse = (if (v99) LOAD_CONST_FALSE_V99 else LOAD_CONST_FALSE_V96).toByte()
        bundle.replaceInstructions(
            name = "",
            using = listOf("hideAsync", "initializeOneSignal"),
            forVersion = if (v99) 99 else 96,
            find = byteArrayOf(strictNeq, 1, 3, if (v99) 4 else 1),
            replace = byteArrayOf(loadConstFalse, 1, loadConstFalse, 1),
        )
        file.writeBytes(bundle.toByteArray())
    }
}
