/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private object ChatListInterceptTouchFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/widget/recyclerview/SwipeItemListView;",
    name = "onInterceptTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

private object ChatListTouchFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/widget/recyclerview/SwipeItemListView;",
    name = "onTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

internal val autoHideKeyboardPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.AUTO_HIDE_KEYBOARD_ON_SCROLL)
        check(ChatListInterceptTouchFingerprint.matchAll(1..1).size == 1)
        check(ChatListTouchFingerprint.matchAll(1..1).size == 1)
        val intercept = ChatListInterceptTouchFingerprint.method
        val touch = ChatListTouchFingerprint.method
        for (method in listOf(intercept, touch)) {
            method.addInstruction(
                0,
                "invoke-static/range {p0 .. p1}, $CHAT_OPTIONS->onChatListTouch(Landroid/view/View;Landroid/view/MotionEvent;)V",
            )
        }
        registerHooks(PatchId.AUTO_HIDE_KEYBOARD_ON_SCROLL, intercept, touch)
        attachZaxorSettings("attachAutoHideKeyboard")
    }
}
