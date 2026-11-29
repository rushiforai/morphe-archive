package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.polls

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Where a post is turned into the row the app stores, and the one place the body is built.
 *
 * Matched on the file name, which this build keeps, together with the whole shape of the call:
 * the class holds a second parser of nearly the same signature that walks a listing and hands
 * each child to this one.
 */
internal val postParserFingerprint = Fingerprint(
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
