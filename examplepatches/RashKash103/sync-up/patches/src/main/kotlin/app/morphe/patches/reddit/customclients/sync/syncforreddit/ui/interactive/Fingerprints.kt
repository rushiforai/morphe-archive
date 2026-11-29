package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.interactive

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Where a post is turned into the row the app stores, and the one place a body is built.
 *
 * The same method the poll patch hooks, for the same reason: it is where a body exists as text
 * before anything is drawn from it.
 */
internal val buildPostBodyFingerprint = Fingerprint(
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
    strings = listOf("selftext_processed"),
    custom = { _, classDef -> classDef.sourceFile == "PostParserHelper.java" },
)
