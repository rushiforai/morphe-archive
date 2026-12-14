// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.loadmore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/** Loads a "load more comments": loadMore(context, owner, threadKey, more, listener). */
internal object LoadMoreFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/data/ThreadManager;",
    name = "loadMore",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/Object;",
        "Lcom/onelouder/baconreader/data/ThreadKey;",
        "Lcom/onelouder/baconreader/reddit/More;",
        "Lcom/onelouder/baconreader/connectivity/Tasks\$OnCompleteListener;",
    ),
)

/** POST api/morechildren: getMoreChildren(context, linkId, sort, children, listener). */
internal object GetMoreChildrenFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/reddit/RedditApi;",
    name = "getMoreChildren",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Lcom/onelouder/baconreader/connectivity/Tasks\$OnCompleteListener;",
    ),
)

/**
 * Sets the "load more comments" row's text, "load more comments (<count> replies)", or "continue this thread" 10
 * levels deep: this.textView.setText(text).
 */
internal object MoreHolderUpdateViewFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/MoreHolder;",
    name = "updateView",
    returnType = "V",
    filters = listOf(
        fieldAccess(name = "textView", opcode = Opcode.IGET_OBJECT),
        methodCall(name = "setText", opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterWithin(2)),
    ),
)
