/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val keepScreenOnInChatPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.KEEP_SCREEN_ON_IN_CHAT)
        val chatView = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p1 .. p1}, $CHAT_OPTIONS->applyKeepScreenOn(Landroid/view/View;)V",
        )
        registerHooks(PatchId.KEEP_SCREEN_ON_IN_CHAT, chatView)
        attachZaxorSettings("attachKeepScreenOnInChat")
    }
}
