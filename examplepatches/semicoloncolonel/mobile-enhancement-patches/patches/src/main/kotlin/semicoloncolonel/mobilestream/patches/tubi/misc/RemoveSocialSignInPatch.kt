package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// Tubi 10.43.1's only social sign-in is "Continue with Google" (classic
// GoogleSignIn). One composable draws the button and owns its launcher, and
// all seven sign-in and sign-up screens call it, so returning before it
// composes removes it everywhere. The Facebook and Amazon SDKs in the app are
// not used for sign-in. R8 renames the composable (p39.a in 10.43.1); its
// test tag literal is stable. Tubi 10.49.1 added a button style enum (from
// AuthPrimaryButton.kt) after the Boolean, so the parameter list is matched
// by its stable start and end, with or without that one extra parameter.
// Tubi 10.50.1 moved the button into its own composable, which that one and the
// sign-up screen both call, and which takes (enabled, onClick, modifier,
// loading, style, onShown). Either shape matches, so the one with the test tag
// is always the one that is removed.
private val BUTTON_START = listOf(
    "Landroidx/compose/ui/Modifier;",
    "Lkotlin/jvm/functions/Function1;",
    "Z",
)
private val SPLIT_BUTTON_START = listOf(
    "Z",
    "Lkotlin/jvm/functions/Function0;",
    "Landroidx/compose/ui/Modifier;",
    "Z",
)

internal object GoogleSignInButtonFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("google_sign_in_button"),
    custom = { method, _ ->
        val types = method.parameterTypes.map { it.toString() }
        val start = ((types.size == 7 || types.size == 8) && types.take(3) == BUTTON_START) ||
            (types.size == 9 && types.take(4) == SPLIT_BUTTON_START)
        start &&
            types.takeLast(4) == listOf(
                "Lkotlin/jvm/functions/Function0;",
                "Landroidx/compose/runtime/Composer;",
                "I",
                "I",
            )
    },
)

@Suppress("unused")
val removeSocialSignInPatch = bytecodePatch(
    name = "Remove social sign-in",
    description = "Removes the Continue with Google sign-in option.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        GoogleSignInButtonFingerprint.method.addInstructions(0, "return-void")
    }
}
