package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.links

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Where Sync turns the raw text of a body into what it draws. Everything comes through here: a
 * post, a comment, a message, a wiki page and a restored comment, which is what makes it the one
 * place an address has to be mended.
 */
internal val buildBodyFromMarkdownFingerprint = Fingerprint(
    definingClass = "Ld7/f;",
    name = "r",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "Ljava/lang/String;",
)
