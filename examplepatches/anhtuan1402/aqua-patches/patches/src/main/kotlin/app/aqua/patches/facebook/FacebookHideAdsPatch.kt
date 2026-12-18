package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal object FbAddNewEdgeToCollectionFingerprint : Fingerprint(
    name = "addNewEdgeToCollection",
    returnType = "Z",
    parameters = listOf(
        "Lcom/google/common/collect/ImmutableList\$Builder;",
        "Lcom/facebook/graphql/model/GraphQLFeedUnitEdge;",
        "L",
    ),
)

internal fun ensureFacebookFeedEdgeFilterHook() {
    check(FbAddNewEdgeToCollectionFingerprint.matchAll(1..1).size == 1)
    val method = FbAddNewEdgeToCollectionFingerprint.method
    val callSig = "$FB_FEED->shouldDropFeedEdge(Ljava/lang/Object;)Z"
    if (method.implementation!!.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() == callSig
        }
    ) return

    method.addInstructions(
        0,
        """
            invoke-static {p2}, $callSig
            move-result v0
            if-eqz v0, :aqua_keep_edge
            const/4 v0, 0x0
            return v0
            :aqua_keep_edge
            nop
        """.trimIndent(),
    )
}

@Suppress("unused")
val facebookHideAdsPatch = patch(
    name = "Hide Facebook ads, suggestions & Reels",
    description = "Filters Sponsored posts, Multi-Ads, People You May Know, Suggested Pages, Feed Reels/Stories, and provides Friends-only Focus Mode in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("hideAdsRegistered")
        ensureFacebookFeedEdgeFilterHook()
    }
}
