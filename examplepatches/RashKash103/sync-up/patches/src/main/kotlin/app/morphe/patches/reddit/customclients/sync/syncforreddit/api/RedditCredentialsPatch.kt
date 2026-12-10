package app.morphe.patches.reddit.customclients.sync.syncforreddit.api

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/api/RedditCredentials;"

private const val NOTICE_TOKEN_METHOD = "noticeToken(Ljava/lang/String;)V"

/**
 * Notes the signed-in account's access token, for anything of ours that has to ask Reddit
 * something outside an okhttp chain.
 *
 * **Reading it off the wire is not enough, and looks as though it is.** An interceptor sees the
 * app's requests and can read their `Authorization` header, which is what the subreddit banner
 * does — but the header it is handed is `Basic <client id>`, from the call that exchanges
 * credentials for a token, and that is the *only* one it ever sees change. Reddit answers a read
 * with it, so a banner is fetched perfectly and nothing looks wrong; a write as the account is
 * refused, since `Basic <client id>` says which app is asking and nothing about who.
 *
 * So the token is taken where the app writes it down instead. It has no name, so it is not
 * offered to a user: it exists only for the patches that depend on it.
 */
val redditCredentialsPatch = bytecodePatch(
    description = "Notes the signed-in account's access token for anything of ours that has to " +
            "ask Reddit something itself.",
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // The method's one parameter is the token, so p0 names it whatever the app does with it
        // afterwards. Injected at the start, where nothing has been written yet.
        authorizationHeaderFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$NOTICE_TOKEN_METHOD",
        )
    }
}
