/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.ultra

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object UltraHelperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("UltraHelper")
)

internal object SyncUltraSubTypeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Sync Ultra Monthly", "Sync Ultra Yearly", "Sync Ultra lifetime")
)

internal object UltraLifetimeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("ultra_lifetime")
)

internal object CommentHolderBindFingerprint : Fingerprint(
    strings = listOf("+", "[Filtered]")
)

internal object CommentHolderOnProfileClickedFingerprint : Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;",
    name = "onProfileClicked",
    parameters = listOf("Landroid/view/View;"),
    returnType = "V"
)

internal object CommentHolderTFingerprint : Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;",
    name = "T",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE)
)

internal object CommentSwipeActionProfileFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "ReplyTouchHelperCallback.java" },
    parameters = listOf("L", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE)
)

internal object CommentSwipeActionDrawFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "ReplyTouchHelperCallback.java" },

    parameters = listOf("Landroid/graphics/Canvas;", "Landroidx/recyclerview/widget/RecyclerView;", "Landroidx/recyclerview/widget/RecyclerView\$c0;", "F", "F", "I", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

internal object RestoreCommentParseNetworkResponseFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "RestoreCommentRequest.java" },
    name = "parseNetworkResponse",
    parameters = listOf("Lcom/android/volley/NetworkResponse;"),
    returnType = "Lcom/android/volley/Response;"
)

internal object CommentMoreMenuFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("[removed]", "[deleted]", "Restore comment"),
    custom = { _, classDef -> classDef.sourceFile == "CommentMoreDialogBottomSheet.java" }
)
