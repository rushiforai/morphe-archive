package me.toidicakhia.patches.locket.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val LOOKUP =
    "Lme/toidicakhia/extension/locket/friends/LocketUsernameLookup;"

// The placeholder token the Firebase App Check SDK itself substitutes when
// token exchange fails (base64 of {"error":"UNKNOWN_ERROR"}). Callable
// endpoints that do not enforce App Check accept it; enforced endpoints
// (friend requests, username changes) reject it exactly like the token the
// stock SDK would send after a failed exchange.
private const val PLACEHOLDER_TOKEN = "eyJlcnJvciI6IlVOS05PV05fRVJST1IifQ=="

/**
 * General Play Integrity bypass for modified builds.
 *
 * <p>Every callable first asks the Firebase Functions token provider for an
 * App Check token. On a repackaged build the Play Integrity exchange can
 * never succeed (the verdict reports the Morphe signing certificate), so
 * the stock provider pays a challenge request, an integrity-token request
 * and an exchange POST for every call before falling back to the
 * placeholder token. This patch asks the extension helper first: the helper
 * probes App Check once in the background and, only when no usable token
 * can be issued, answers later calls with the placeholder immediately. A
 * genuine build whose exchange works always takes the stock path.
 *
 * <p>It also resolves `getFriendshipStatus` through the not-gated
 * `fetchUserV2` user object, the same route-around the username-search
 * patch uses. Endpoints the server gates with EnforceAppCheck (sending
 * friend requests, changing username) still reject placeholder tokens;
 * no client-side patch can forge a Google-signed integrity verdict.
 */
@Suppress("unused")
val locketBypassPlayIntegrityPatch = bytecodePatch(
    name = "Bypass Play Integrity",
    description = "Skips the doomed Play Integrity exchange on modified builds by answering " +
        "App Check token requests with the placeholder token, and resolves friendship " +
        "status through fetchUserV2 when no App Check token is available. Server-enforced " +
        "endpoints such as sending friend requests still require a valid verdict.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    extendWith("extensions/extension.mpe")

    execute {
        // Fail fast at the Functions token provider once the build is known
        // to be unable to obtain a real App Check token. The injected block
        // sits before the stock monitor-enter, so the early return holds no
        // lock. The stock provider unwraps the Firebase App Check token
        // holder and returns the raw token String, which is what Firestore's
        // FirestoreCallCredentials and the Functions SDK expect.
        LocketAppCheckTokenFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {}, $LOOKUP->shouldShortCircuitAppCheck()Z
                    move-result v0
                    if-eqz v0, :stock_token
                    const-string v0, "$PLACEHOLDER_TOKEN"
                    invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                    move-result-object v0
                    return-object v0
                    :stock_token
                    nop
                """.trimIndent()
            )
        }

        // p1 = callable name, p2 = serialized JSON payload (contiguous top
        // registers, so the range form works regardless of their indices).
        LocketCallableInvokeFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p2}, $LOOKUP->lookupFriendshipJson(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :stock_friendship
                    return-object v0
                    :stock_friendship
                    nop
                """.trimIndent()
            )
        }
    }
}
