/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.truecaller.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.truecaller.patches.shared.Constants.COMPATIBILITY_TRUECALLER
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The list Truecaller hands to `contact-upload4`: one entry per phonebook row (`tc_id`, the number in `data1`, and the
 * aggregated contact id). It is a static `a(Cursor)` returning `ArrayList`, built by reading exactly those three
 * columns, which identifies it in every release (p5b in 26.47.6).
 *
 * Returning an empty list means the upload carries nothing: the app keeps working on its local index, Truecaller just
 * never receives the phonebook. Lookup by number still works — that request carries the number the user asked for,
 * not the whole address book.
 */
private val contactUploadList = Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Landroid/database/Cursor;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("aggregated_contact_id", "tc_id"),
)

@Suppress("unused")
val stopContactUploadPatch = bytecodePatch(
    name = "Stop contact upload (Truecaller)",
    description = "Keeps your phonebook on the phone: the contact list is emptied before upload, so none of your " +
        "address book reaches Truecaller.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)

    execute {
        contactUploadList.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                return-object v0
            """,
        )
    }
}
