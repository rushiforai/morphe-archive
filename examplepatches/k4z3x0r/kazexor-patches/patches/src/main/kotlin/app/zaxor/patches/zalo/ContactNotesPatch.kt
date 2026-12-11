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

internal val contactNotesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CONTACT_NOTES, selfReportedHook = true)
        installSharedConversationMenuHook(PatchId.CONTACT_NOTES)
        enableConversationMenuContributor("isContactNotesPatchApplied")
        registerChatInfoRowFeature(PatchId.CONTACT_NOTES, CONTACT_NOTES)
        attachZaxorSettings("attachContactNotes")
    }
}
