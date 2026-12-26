/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

private const val STUDIO_CHAT_ROOT = "Lapp/zaxor/extension/zalo/settings/Studio;"

/** Identity only: no alarms, notification receivers, or composer edits. */
internal val chatRootIdentityPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        val (presenter, getter) = ZaloChatViewAnchor.resolvePresenterConvIdGetter("ChatRootIdentity")
        // These existing stubs also serve DraftShelf and reminder consumers.
        bakeStringStub(MESSAGE_REMINDERS, "bakedChatPresenterField", presenter.name)
        bakeStringStub(MESSAGE_REMINDERS, "bakedPresenterConvIdMethod", getter.name)
        ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p0 .. p1}, $STUDIO_CHAT_ROOT->chat(Ljava/lang/Object;Landroid/view/View;)V",
            verifyP1Untouched = true,
            matchSameMethodSuper = true,
        )
    }
}
