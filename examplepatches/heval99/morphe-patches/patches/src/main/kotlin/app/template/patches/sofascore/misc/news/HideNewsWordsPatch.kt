package app.template.patches.sofascore.misc.news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.models.writeReader
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.sofascore.controls.SOFASCORE_NEWS_WORDS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.details.requireGetters
import com.android.tools.smali.dexlib2.AccessFlags

private const val MEDIA_POST = "Lcom/sofascore/model/newNetwork/mediaposts/MediaPost;"

/** The parameters of [NewsCardBuilderFingerprint] before the continuation. */
internal val NEWS_CARD_PARAMETERS = listOf(MEDIA_POST, "Lcom/sofascore/model/mvvm/model/Event;", "Z", "Ljava/util/Set;")

/** The readers of NewsWords and the getter each one is rewritten to. */
internal val NEWS_WORD_READERS = mapOf("headline" to "getHeader", "text" to "getDescription")

internal val HIDE_NEWS_WORDS = HevalListFeature(
    id = "sofascore.hide_news_words",
    name = "Hide news with chosen words",
    description = "Hides news with one of your words in the headline or text, from the next refresh.",
    category = SofascoreControlsCategory.FEED,
    icon = "eye_off",
    keywords = "article headline feed keyword block",
    kind = HevalFeatureKind.WORDS,
)

/**
 * Turns one post into the card the app shows (26.12.14: nef.e, a suspend method). It already answers null for a post it
 * cannot show, and all of its callers leave a null card out (docs/app-notes/sofascore.md, 2026-12-27).
 */
internal object NewsCardBuilderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null &&
            method.parameterTypes.size == NEWS_CARD_PARAMETERS.size + 1 &&
            method.parameterTypes.dropLast(1).map(CharSequence::toString) == NEWS_CARD_PARAMETERS
    },
)

// 2026-12-27. The builder is asked once per post and again, with a null post, when a card's own request is back;
// NewsWords only hides on the first call. The spotlight posts have their words in the description, not in the headline.
@Suppress("unused")
val hideNewsWordsPatch = sofascoreControls.featurePatch(
    HIDE_NEWS_WORDS,
    description = "Hides news whose headline or text has one of your words.",
    default = true,
) {
    requireGetters("Hide news with chosen words", mapOf(MEDIA_POST to listOf("getHeader", "getDescription")))
    val builder = NewsCardBuilderFingerprint.method
    for ((reader, getter) in NEWS_WORD_READERS) {
        writeReader(
            SOFASCORE_NEWS_WORDS, reader,
            """
                check-cast p0, $MEDIA_POST
                invoke-virtual { p0 }, $MEDIA_POST->$getter()Ljava/lang/String;
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )
    }
    builder.addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static/range { p1 .. p1 }, $SOFASCORE_NEWS_WORDS->hidden(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stock
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("stock", builder.getInstruction(0)),
    )
}
