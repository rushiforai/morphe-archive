package app.larptok.patches.tools

import app.larptok.patches.hub.larptokHubPatch
import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.larptok.patches.shared.addInstructionsAtControlFlowLabel
import app.larptok.patches.shared.guardAtEntry
import app.larptok.patches.shared.larptokCorePatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val AD_SKIPPER = "Lapp/larptok/extension/tools/AdSkipper;"
private const val FEED_ITEM_LIST = "Lcom/ss/android/ugc/aweme/feed/model/FeedItemList;"
private const val FOLLOW_FEED_LIST = "Lcom/ss/android/ugc/aweme/follow/presenter/FollowFeedList;"
private const val AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"

/**
 * Every list of For You videos crosses this real-named getter before anything reads it, the
 * fresh response as well as cached and restored ones. (Hook point as in Metra's Feed filter.)
 */
private object FeedItemListGetItemsFingerprint : Fingerprint(
    definingClass = FEED_ITEM_LIST,
    name = "getItems",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

/** The same for the Following feed. No access flags: they differ between builds. */
private object FollowFeedListGetItemsFingerprint : Fingerprint(
    definingClass = FOLLOW_FEED_LIST,
    name = "getItems",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

/**
 * The mid-roll ad component's splice: given the video on screen and an ad, it puts the ad in
 * the video's place in the pager, after every list above went by. Static, five parameters
 * (video, ad, flag, component, adapter) and the ad show event; the name changes every build.
 */
private object MidAdReplaceFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/feed/platform/panel/midad/MidAdComponent;",
    returnType = "V",
    strings = listOf(string("midroll_ads_show", StringComparisonType.CONTAINS)),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 5 &&
            method.parameterTypes[0].toString() == AWEME &&
            method.parameterTypes[1].toString() == AWEME &&
            method.parameterTypes[2].toString() == "Z"
    },
)

@Suppress("unused")
val adSkipperPatch = bytecodePatch(
    name = "Ad skipper",
    description = "Takes ads out of the For You and Following feeds before they are shown, so " +
        "the next video simply follows. Switch it in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // The list is filtered in place before the getter hands it out.
        FeedItemListGetItemsFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $AD_SKIPPER->filterFeed(Ljava/lang/Object;)V",
        )

        FollowFeedListGetItemsFingerprint.method.let { method ->
            method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .asReversed()
                .forEach { index ->
                    method.addInstructionsAtControlFlowLabel(
                        index,
                        "invoke-static/range {p0 .. p0}, $AD_SKIPPER->filterFollow(Ljava/lang/Object;)V",
                    )
                }
        }

        // The ad is the second parameter; leaving before the adapter is touched keeps the video.
        MidAdReplaceFingerprint.method.guardAtEntry(
            "Ad skipper",
            "invoke-static/range {p1 .. p1}, $AD_SKIPPER->dropMidAd(Ljava/lang/Object;)Z",
            "return-void",
        )
    }
}
