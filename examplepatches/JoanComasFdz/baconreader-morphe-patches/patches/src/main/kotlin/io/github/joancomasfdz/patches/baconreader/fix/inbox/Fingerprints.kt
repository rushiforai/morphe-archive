// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.inbox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall

/** "Mark read" / "Mark unread" of an inbox item. */
internal object SetPostStatusFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxHelper;",
    name = "setPostStatus",
    returnType = "V",
)

/** Shows the menu of an inbox item: Utils.getAlertBuilder(context), then builder.setAdapter(menu, listener). */
internal object InboxMenuFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxHelper;",
    name = "onOpen",
    returnType = "V",
    filters = listOf(
        methodCall(name = "getAlertBuilder"),
        methodCall(name = "setAdapter", location = MatchAfterWithin(6)),
    ),
)

/**
 * A page of the inbox arrives: items.addAll(page), into the list the inbox empties on each new load (opening it, a tab
 * change, Refresh); then, on the "All" tab, MessageManager.receiveInbox(page, true) sets the envelope.
 */
internal object InboxReceiveFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxAdapter\$1;",
    name = "onComplete",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/reddit/Listing;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "addAll"),
        methodCall(definingClass = "Lcom/onelouder/baconreader/data/MessageManager;", name = "receiveInbox"),
    ),
)
