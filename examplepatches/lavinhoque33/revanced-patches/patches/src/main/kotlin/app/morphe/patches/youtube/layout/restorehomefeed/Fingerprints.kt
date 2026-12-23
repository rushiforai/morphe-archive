/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5992
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.restorehomefeed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.youtube.utils.sectionlist.SectionListControllerFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Shows a feed in a section list, when a page is opened, returned to or refreshed.
 * The flags are if the content is replaced in place, if the content is kept until the feed is added,
 * and if the list already has content.
 */
internal object SectionListShowFeedFingerprint : Fingerprint(
    classFingerprint = SectionListControllerFingerprint,
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "Landroid/os/Bundle;", "Z", "Z", "Z")
)

/**
 * Older versions. Only has the flag if the content is replaced in place.
 */
internal object SectionListShowFeedLegacyFingerprint : Fingerprint(
    classFingerprint = SectionListControllerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L", "L", "Landroid/os/Bundle;", "Z")
)

/**
 * Adds a scrolled in page to a section list. The parameters are the page, how its continuations
 * are used, and the type of the continuation it was loaded with.
 */
internal object SectionListAddPageFingerprint : Fingerprint(
    classFingerprint = SectionListControllerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "I", "L")
)

/**
 * 20.05. Only has the page, and passes it to the method that loads a feed or a page into the list,
 * with the flag that the content is not replaced.
 */
internal object SectionListAddPageLegacyFingerprint : Fingerprint(
    classFingerprint = SectionListControllerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        opcode(Opcode.CONST_4, location = MatchFirst()),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            parameters = listOf("L", "Z"),
            returnType = "V",
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.RETURN_VOID, location = MatchAfterImmediately())
    )
)

/**
 * Loads a feed or a page into a section list, and keeps the page name of its message.
 */
internal object SectionListPageNameFingerprint : Fingerprint(
    classFingerprint = SectionListControllerFingerprint,
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Ljava/lang/String;",
            location = MatchAfterImmediately()
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = "Ljava/lang/String;",
            location = MatchAfterImmediately()
        )
    )
)
