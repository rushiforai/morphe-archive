package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.rich

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Where a body's HTML is read into the builder that draws it.
 *
 * Every body the app draws comes through here — a post, a comment, and the shortened preview
 * under a feed row — which is what makes it the one place worth hooking. The builder's own
 * finishing method is *not*, despite looking like the obvious choice: a post's body never reaches
 * it, because the view is handed the builder itself rather than the text built out of it.
 *
 * Matched on the file name, which this build keeps, together with the shape of the call — and on
 * the TagSoup property the parse sets, which is what makes it the method holding the parse rather
 * than merely one with the same signature. Patcheddit's *Fix broken markdown links* wraps this
 * method: the body moves into a private `morpheOriginal_a_0` and `a` becomes three instructions
 * calling it. Where that runs first, a match on the shape alone finds the wrapper, which holds no
 * parse, and the patch fails (issue #74). Following the string finds the body wherever it is, and
 * the wrapper still calls it, so the hook is reached either way round. No access flags, for the
 * same reason: the moved body is `private static`, and flags are compared exactly.
 */
internal val parseBodyHtmlFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Loc/c;", "Lnc/a;", "Ljava/lang/String;"),
    strings = listOf("http://www.ccil.org/~cowan/tagsoup/properties/schema"),
    custom = { _, classDef -> classDef.sourceFile == "SyncHtmlParser.java" },
)

/**
 * Where a post is turned into the row the app stores, which is also where the shortened
 * plain-text copy of its body is made for the row under a feed.
 *
 * That copy is taken from the built HTML with the tags stripped and is never parsed again, so a
 * marker left in it is drawn to the reader as written.
 */
internal val storePostFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "I",
        "Lorg/json/JSONObject;",
        "Ljava/util/ArrayList;",
        "I",
        "Z",
        "Z",
        "Ljava/lang/String;",
    ),
    strings = listOf("selftext_processed_preview"),
    custom = { _, classDef -> classDef.sourceFile == "PostParserHelper.java" },
)
