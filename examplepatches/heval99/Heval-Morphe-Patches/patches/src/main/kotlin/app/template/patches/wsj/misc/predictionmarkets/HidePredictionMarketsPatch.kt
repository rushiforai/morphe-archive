package app.template.patches.wsj.misc.predictionmarkets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WSJ

// StoryCardsFeatureFlags (kept data class) carries the remote "PolymarketTopStories" flag into the
// story card mappers. Its getter is the only reader of the field outside the data-class plumbing
// (equals, hashCode, toString, copy, component32); StoryCardMappersKt.getStoryCardContentData and
// hasResolvableCardContent use it to build or keep the Polymarket odds on top-story cards.
internal object PolymarketTopStoriesEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/dowjones/storycard/models/StoryCardsFeatureFlags;",
    name = "isPolymarketTopStoriesEnabled",
    returnType = "Z",
    parameters = listOf(),
)

/** The flag reads as off everywhere, so the cards take the app's own no-Polymarket path. */
@Suppress("unused")
val hidePredictionMarketsPatch = bytecodePatch(
    name = "Hide prediction markets",
    description = "Removes prediction market odds from story cards.",
) {
    compatibleWith(COMPATIBILITY_WSJ)

    execute {
        PolymarketTopStoriesEnabledFingerprint.method.returnEarly(false)
    }
}
