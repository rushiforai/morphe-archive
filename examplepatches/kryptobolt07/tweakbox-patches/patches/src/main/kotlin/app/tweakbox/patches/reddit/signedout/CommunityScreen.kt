package app.tweakbox.patches.reddit.signedout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode

private const val SUBREDDIT = "Lcom/reddit/domain/model/Subreddit;"
private const val PAGER = "Lcom/reddit/screens/pager/v2/SubredditPagerV2Screen;"
private const val COMMUNITY = "Lapp/tweakbox/extension/reddit/SignedOutCommunity;"

private object CommunityPagerFingerprint : Fingerprint(
    definingClass = PAGER, name = "<init>", parameters = listOf("Landroid/os/Bundle;"),
)

private object CommunityNameFingerprint : Fingerprint(
    definingClass = PAGER, parameters = emptyList(), returnType = "Ljava/lang/String;",
    strings = listOf("subreddit_name"),
)

private object CommunityVisitWarningFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screens/pager/v2/SubredditPagerViewModel;",
    strings = listOf("nsfwAlertDelegate"),
    filters = listOf(
        methodCall(parameters = emptyList(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        methodCall(definingClass = SUBREDDIT, name = "getOver18", location = MatchAfterImmediately()),
        methodCall(definingClass = SUBREDDIT, name = "getHasBeenVisited"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        // Morphe's "Remove subreddit dialog" rewrites the visit flag before this branch.
        opcode(Opcode.IF_NEZ, location = MatchAfterWithin(8)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal fun wireCommunityScreen() {
    wireVisitNotice()
    wireCommunitySearch()
    // Community loads can start before BaseScreen.onAttach.
    CommunityPagerFingerprint.match().method.addInstruction(
        1, "invoke-static {p0, p1}, $COMMUNITY->created(Ljava/lang/Object;Landroid/os/Bundle;)V",
    )
    val name = CommunityNameFingerprint.match().method
    replaceSignedOutBridge(COMMUNITY, "screenName", 0) {
        """
            check-cast p0, $PAGER
            invoke-virtual {p0}, $name
            move-result-object p0
            return-object p0
        """
    }
}

// The decision consumes both the account preference and the first-visit flag.
// Adjust only the branch, never the model, history, media setting or age policy.
private fun wireVisitNotice() {
    val match = CommunityVisitWarningFingerprint.match()
    val steps = match.instructionMatches
    val preference = steps[1].instruction.registersUsed.first()
    val subreddit = steps[3].instruction.registersUsed.first()
    val visited = steps[5].instruction.registersUsed.first()
    val scratch = match.method.findFreeRegister(steps[3].index)
    check(scratch !in listOf(preference, subreddit, visited))
    match.method.addInstruction(steps[5].index, "or-int/2addr v$visited, v$scratch")
    match.method.addInstructions(steps[3].index, """
        iget-object v$scratch, p0, ${steps[6].fieldReference}
        invoke-static {v$scratch, v$subreddit, v$preference}, $COMMUNITY->skipVisitNotice(Ljava/lang/Object;Ljava/lang/Object;Z)Z
        move-result v$scratch
    """)
    replaceSignedOutBridge(COMMUNITY, "displayName", 0) {
        """
            check-cast p0, $SUBREDDIT
            invoke-virtual {p0}, $SUBREDDIT->getDisplayName()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """
    }
}
