/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val messageShieldPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    // Both hooks operate on local view hierarchies.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.MESSAGE_SHIELD)
        val messagesView = ZaloMessagesViewAnchor.hookCreateViewReturns(MESSAGE_SHIELD, "attachInbox")
        val chatView = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p1 .. p1}, $MESSAGE_SHIELD->attachChat(Landroid/view/View;)V",
            verifyP1Untouched = true,
        )
        registerHooks(PatchId.MESSAGE_SHIELD, messagesView, chatView)
        attachZaxorSettings("attachMessageShield")
    }
}
