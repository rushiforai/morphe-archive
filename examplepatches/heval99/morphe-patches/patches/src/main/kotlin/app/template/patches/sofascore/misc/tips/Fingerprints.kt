package app.template.patches.sofascore.misc.tips

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// "Make Never Miss your home tab?" check (hf9.B in 26.11.30): static boolean(Context) that answers true
// when the home tab is not the feed yet, PRIMARY_TAB_PROMPT_DISMISSED is false and the feed was opened at
// least three times (NUMBER_OF_FEED_OPENINGS). Its two callers show the prompt only on true. It is the
// only method holding both preference keys.
object FeedPrimaryTabPromptFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        string("PRIMARY_TAB_PROMPT_DISMISSED", StringComparisonType.EQUALS),
        string("NUMBER_OF_FEED_OPENINGS", StringComparisonType.EQUALS),
    ),
)
