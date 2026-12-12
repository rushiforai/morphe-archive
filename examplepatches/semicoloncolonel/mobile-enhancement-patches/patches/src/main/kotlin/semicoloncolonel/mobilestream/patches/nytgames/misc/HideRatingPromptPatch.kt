package semicoloncolonel.mobilestream.patches.nytgames.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.nytgames.shared.Constants

// NYT Games 6.51.0 renames Google Play's review classes, so the shared
// "Hide rating prompt" has no call to match here. The app asks for a rating
// in one place, RatingsManager, after a solved Mini or Midi, on the daily
// congratulations screen, and after a Wordle streak or a Spelling Bee Genius
// rank. That method returns before it asks Play for the review sheet.
internal object ShowRatingPromptFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/games/core/ratings/RatingsManager;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.firstOrNull()?.toString() == "Lcom/nytimes/games/core/ratings/RatingsManager;" &&
            method.parameterTypes.getOrNull(1)?.toString() == "Landroidx/fragment/app/FragmentActivity;"
    },
)

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide rating prompt",
    description = "Stops Google Play's rate-this-app sheet.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        ShowRatingPromptFingerprint.method.addInstruction(0, "return-void")
    }
}
