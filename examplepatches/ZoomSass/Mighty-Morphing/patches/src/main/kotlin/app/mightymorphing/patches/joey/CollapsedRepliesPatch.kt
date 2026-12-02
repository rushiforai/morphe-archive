package app.mightymorphing.patches.joey

import app.mightymorphing.patches.shared.Constants.JOEY
import app.mightymorphing.patches.shared.insertAt
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MORE = "Lapp/mightymorphing/extension/joey/MoreComments;"
private const val TRACE = "Lapp/mightymorphing/extension/joey/ApiTrace;"

@Suppress("unused")
val commentLoadingFixesPatch = bytecodePatch(
    name = "Comment loading fixes",
    description = "Loads replies that stay hidden when Reddit will not open them. Based on the Patcheddit fix. " +
        "Also has two options, off by default, in Joey Settings - Morphe Settings: Wait out rate limit (when Reddit says " +
        "you've made too many requests, Joey shows how long to wait and stops retrying until then) and Load comments for " +
        "current post only (neighbouring posts load when you swipe to them). Not needed if you use Log in with your own client ID.",
) {
    compatibleWith(JOEY)

    // Brings in the extension, and the hooks behind the two options above. The options are switched off until
    // they are turned on in Morphe Settings.
    dependsOn(problemReportPatch, rateLimitHooksPatch)

    execute {
        val request = MoreChildrenRequestFingerprint.method

        // Counts and timings for Report a problem: log the end of every network call, before Joey hands the reply back.
        val last = request.instructions.lastIndex
        val lastReturn = request.instructions[last]
        if (lastReturn.opcode == Opcode.RETURN_OBJECT) {
            val reg = (lastReturn as OneRegisterInstruction).registerA
            request.insertAt(
                last,
                """
                invoke-static {p1, v$reg}, $TRACE->httpEnd(Ljava/lang/Object;Ljava/lang/Object;)V
                """,
            )
        }

        request.insertAt(
            0,
            """
            invoke-static {p1}, $TRACE->httpBegin(Ljava/lang/Object;)V
            invoke-static {p0, p1}, $MORE->rewrite(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :collapsed_replies_joey
            invoke-static {p1, v0}, $TRACE->httpHandled(Ljava/lang/Object;Ljava/lang/Object;)V
            check-cast v0, Lnet/dean/jraw/http/m;
            return-object v0
            """,
            ExternalLabel("collapsed_replies_joey", request.instructions[0]),
        )

        // Counts for Report a problem: Joey's own request entry. Start, normal end, and every throw.
        val client = ClientExecuteFingerprint.method
        val sites = client.instructions.mapIndexedNotNull { index, instruction ->
            when (instruction.opcode) {
                Opcode.THROW -> index to (instruction as OneRegisterInstruction).registerA
                else -> null
            }
        }
        for ((index, reg) in sites.sortedByDescending { it.first }) {
            client.insertAt(index, "invoke-static {v$reg}, $TRACE->thrown(Ljava/lang/Object;)V")
        }
        client.insertAt(0, "invoke-static {p1}, $TRACE->clientBegin(Ljava/lang/Object;)V")

        // Counts for Report a problem: the login-and-retry wrapper around it. Log every way it gives up.
        val retry = ClientRetryFingerprint.method

        // Normal end of Joey's request entry. The return inside it is a jump target, so hook the caller
        // instead. The call and its move-result sit inside a try block whose handler needs that register
        // to still hold the request, so the hook goes after the block, after the next instruction.
        val superCall = retry.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        if (superCall >= 0 && superCall + 3 < retry.instructions.size) {
            val result = retry.instructions[superCall + 1]
            val afterBlock = retry.instructions[superCall + 2]
            if (result.opcode == Opcode.MOVE_RESULT_OBJECT && afterBlock.opcode == Opcode.IGET_BOOLEAN) {
                val reg = (result as OneRegisterInstruction).registerA
                retry.insertAt(superCall + 3, "invoke-static {v$reg}, $TRACE->clientDone(Ljava/lang/Object;)V")
            }
        }

        val throws = retry.instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode == Opcode.THROW) index to (instruction as OneRegisterInstruction).registerA else null
        }
        for ((index, reg) in throws.sortedByDescending { it.first }) {
            retry.insertAt(index, "invoke-static {v$reg}, $TRACE->giveUp(Ljava/lang/Object;)V")
        }

        // Counts for Report a problem: Joey's reply object. It throws "No Content-Type header was found" (and can fail
        // on bad JSON) with no hook above seeing it, so log the raw status first and every throw out of it.
        val reply = ResponseBuildFingerprint.method
        val replyThrows = reply.instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode == Opcode.THROW) index to (instruction as OneRegisterInstruction).registerA else null
        }
        for ((index, reg) in replyThrows.sortedByDescending { it.first }) {
            reply.insertAt(index, "invoke-static {p$reg}, $TRACE->thrown(Ljava/lang/Object;)V")
        }
        // Constructor has .locals 0, so register N is pN. Arguments are p1..p6: p4 status, p3 headers, p2 body text.
        reply.insertAt(1, "invoke-static {p4, p3, p2}, $TRACE->rawReply(ILjava/lang/Object;Ljava/lang/String;)V")
    }
}
