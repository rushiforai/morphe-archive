package com.feurstagram.patches.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

private const val BLOCK_CLASS = "Lcom/feurstagram/extension/Block;"

// The messages-tab search bar asks one endpoint for everything it shows:
// direct_v2/ranked_recipients/ (and its GraphQL twin xig_direct_ranked_recipients).
// Your chats arrive under show_threads; the global "people you may know" block
// arrives under the max_*_results limits. Zeroing only those limits drops the
// global accounts and leaves thread search working.
//
// Matched by wire literals and parameter shape, never by the obfuscated LX/ name.
internal object RankedRecipientsRestFingerprint : Fingerprint(
    strings = listOf("direct_v2/ranked_recipients/", "max_ig_bus_results", "max_ai_bot_results"),
    custom = { method, _ ->
        method.parameterTypes.firstOrNull() == "Lcom/instagram/common/session/UserSession;" &&
            method.parameterTypes.count { it == "I" } == 4
    },
)

internal object RankedRecipientsGraphqlFingerprint : Fingerprint(
    strings = listOf("xig_direct_ranked_recipients"),
)

/**
 * Drops the global account results from the Direct inbox search bar, gated on the runtime toggle.
 * The limits are rewritten in place at method entry, so nothing changes in the builders' shape.
 */
internal fun BytecodePatchContext.installInboxSearchRecs() {
    // REST builder: the four int parameters are p6..p9 (after UserSession, Boolean,
    // String query, String mode, String poster_id, String a).
    RankedRecipientsRestFingerprint.method.apply {
        addInstructions(0, limitRewrites("p6", "p7", "p8", "p9"))
    }

    // GraphQL builder: String query, String mode, then the four limits as p2..p5.
    RankedRecipientsGraphqlFingerprint.method.apply {
        addInstructions(0, limitRewrites("p2", "p3", "p4", "p5"))
    }
}

private fun limitRewrites(vararg registers: String) = registers.joinToString("\n") {
    "invoke-static { $it }, $BLOCK_CLASS->limitInboxSearchResults(I)I\n" +
        "move-result $it"
}
