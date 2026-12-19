/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val inlineMessageTranslatorPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INLINE_MESSAGE_TRANSLATOR, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.INLINE_MESSAGE_TRANSLATOR)
        enableMessageMenuContributor("isTranslatorPatchApplied")
        attachZaxorSettings("attachInlineTranslator")
    }
}
