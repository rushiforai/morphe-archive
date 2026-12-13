package app.drbushytop.patches.relay.subreddits

import app.drbushytop.patches.relay.Relay
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val REDDIT_API_CLASS = "Lreddit/news/oauth/reddit/RedditApi;"
private const val NSFW_SUGGESTIONS_CLASS = "Lapp/drbushytop/extension/relay/NsfwSubredditSuggestions;"

/**
 * `AutoCompleteManager#L(CharSequence)`: asks Reddit for subreddit suggestions for the text typed
 * in the subreddit search box, with `RedditApi#getAutoCompleteSubredditsV2(query, includeOver18,
 * includeProfiles, limit, typeaheadActive)`. includeOver18 is Relay's "Show NSFW content" setting.
 */
internal object SubredditSuggestionsRequestFingerprint : Fingerprint(
    definingClass = "Lreddit/news/subscriptions/autocomplete/AutoCompleteManager;",
    returnType = "Lrx/Observable;",
    parameters = listOf("Ljava/lang/CharSequence;"),
    filters = listOf(
        methodCall(definingClass = REDDIT_API_CLASS, name = "getAutoCompleteSubredditsV2"),
    ),
)

@Suppress("unused")
val showNsfwSubredditSuggestionsPatch = bytecodePatch(
    name = "Show NSFW subreddit suggestions",
    description = "Adds NSFW subreddits to the suggestions in the subreddit search box when Relay's " +
        "\"Show NSFW content\" setting is on. Reddit's suggestions now leave them out until the typed " +
        "text reads as NSFW, so they only showed up after a few letters, if at all. Relay now also runs " +
        "Reddit's full subreddit search, which still finds them, and adds the NSFW subreddits whose " +
        "names start with the typed text. Suggestions are then ordered by subscribers.",
    default = true,
) {
    compatibleWith(*Relay.compatibility)
    extendWith(Relay.EXTENSION)

    execute {
        SubredditSuggestionsRequestFingerprint.method.apply {
            val index = SubredditSuggestionsRequestFingerprint.instructionMatches.last().index
            // The receiver and five arguments need a register range. They are passed on
            // unchanged, and move-result-object after the call keeps taking the Observable.
            val call = getInstruction(index) as? RegisterRangeInstruction
            if (call == null || call.registerCount != 6) {
                throw PatchException("Unexpected getAutoCompleteSubredditsV2 call")
            }
            replaceInstruction(
                index,
                "invoke-static/range { v${call.startRegister} .. v${call.startRegister + 5} }, " +
                    "$NSFW_SUGGESTIONS_CLASS->getAutoCompleteSubredditsV2(" +
                    "${REDDIT_API_CLASS}Ljava/lang/String;ZZIZ)Lrx/Observable;",
            )
        }
    }
}
