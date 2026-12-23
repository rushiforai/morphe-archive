package app.tdortman.patches.twitter.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER
import com.android.tools.smali.dexlib2.Opcode

/**
 * Constructor of the root component that reads the feature flag gating the kept-screen stack host.
 */
internal object RootComponentKeepScreenFieldFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("android_xlite_shared_element_lean_flights_keep_screen_enabled"),
        methodCall(name = "getBoolean", returnType = "Z"),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, type = "Z"),
    ),
)

/**
 * Root stack composable that builds the transition spec for root navigation animations.
 */
internal object RootStackContentFingerprint : Fingerprint(
    filters = listOf(
        string("returnsSharedElement"),
        string("composerFabBounds"),
        string("onComposerFabHiddenChanged"),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE),
    ),
)

@Suppress("unused")
val keepPreviousScreenPatch = patch(
    name = "Keep previous screen composed",
    description = "Keeps the previous screen composed in the background so going back " +
        "does not rebuild it from scratch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    execute {
        val keepScreenField =
            RootComponentKeepScreenFieldFingerprint.instructionMatches.last().fieldReference

        // Force the root component's keep-screen getter to true so the root stack uses its
        // built-in kept-screen host instead of disposing the previous screen after each push.
        Fingerprint(
            classFingerprint = RootComponentKeepScreenFieldFingerprint,
            returnType = "Z",
            parameters = listOf(),
            filters = listOf(
                fieldAccess(
                    opcode = Opcode.IGET_BOOLEAN,
                    definingClass = keepScreenField.definingClass,
                    name = keepScreenField.name,
                    type = "Z",
                ),
            ),
        ).method.returnEarly(true)

        // The kept-screen host only retains the previous screen when the transition spec opts in
        // (by default only for shared-element and post-zoom transitions). Opt in for all pushes.
        val transitionSpecClass =
            RootStackContentFingerprint.instructionMatches.last().methodReference.returnType

        Fingerprint(
            definingClass = transitionSpecClass,
            returnType = "Z",
            parameters = listOf(),
            filters = listOf(
                opcode(Opcode.SGET_OBJECT),
                opcode(Opcode.INSTANCE_OF),
                fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
            ),
        ).method.returnEarly(true)
    }
}
