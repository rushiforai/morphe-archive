package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val LOOKUP =
    "Lme/toidicakhia/extension/locket/friends/LocketUsernameLookup;"

/**
 * Locket's `getUserByUsername` callable is App Check gated. On a modified
 * build Play Integrity cannot issue a token, so the stock callable sends the
 * request without `X-Firebase-AppCheck` and the server answers 401. The
 * public profile page and `fetchUserV2` do not require App Check, so this
 * patch resolves the same username through those two paths and returns the
 * stock callable's response shape.
 *
 * The hook only runs when the Functions dispatcher has no App Check token;
 * a genuine build keeps using the original callable. It does not make the
 * write endpoints (add friend, username change, uploads) pass App Check.
 */
@Suppress("unused")
val locketUsernameLookupPatch = bytecodePatch(
    name = "Bypass Play Integrity for username search",
    description = "When App Check is unavailable, resolves username search through " +
        "Locket's public profile page and fetchUserV2 instead of the gated search " +
        "callable. Search results still appear on modified builds; adding the friend " +
        "still uses the normal App Check protected endpoint.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    extendWith("extensions/extension.mpe")

    execute {
        LocketFunctionsCallFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-virtual {p3}, LCd/q;->a()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :morphe_locket_username_original
                invoke-virtual {p3}, LCd/q;->b()Ljava/lang/String;
                move-result-object v0
                invoke-static {p1, p2, v0}, $LOOKUP->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Lcom/google/android/gms/tasks/Task;
                move-result-object v0
                if-eqz v0, :morphe_locket_username_original
                return-object v0
                :morphe_locket_username_original
            """.trimIndent()
        )
    }
}
