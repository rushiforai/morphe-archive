/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val customSystemMessagePillPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CUSTOM_SYSTEM_MESSAGE_PILL)

        val binding = ZaloChatViewAnchor.resolvePresenterConvIdGetter("CustomSystemMessagePillPatch")
        bakeStringStub(CUSTOM_SYSTEM_MESSAGE_PILL, "bakedPresenterFieldName", binding.presenterField.name)
        bakeStringStub(CUSTOM_SYSTEM_MESSAGE_PILL, "bakedConvIdMethodName", binding.convIdGetter.name)

        val chatView = ZaloChatViewAnchor.hookAfterSuper(
            "invoke-static {p0, p1}, $CUSTOM_SYSTEM_MESSAGE_PILL->attachToChatView(Ljava/lang/Object;Landroid/view/View;)V",
            verifyP1Untouched = true,
        )

        registerHooks(PatchId.CUSTOM_SYSTEM_MESSAGE_PILL, chatView)
        attachZaxorSettings("attachCustomSystemMessagePill")
    }
}
