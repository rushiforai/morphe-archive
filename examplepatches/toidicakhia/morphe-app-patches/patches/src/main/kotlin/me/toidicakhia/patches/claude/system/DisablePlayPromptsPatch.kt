/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.system

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY

/**
 * Records a Play update-info result into the update state holder
 * (available version + staleness + required flag). The flexible-update
 * prompt UI observes that state, so dropping the record keeps the
 * prompt from ever becoming eligible. Pure setter — safe to no-op.
 */
private object RecordUpdateInfoFingerprint : Fingerprint(
    definingClass = "Lg80/b0;",
    name = "K",
    parameters = listOf(
        "Lp05/b;",
        "Z",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Play in-app review client (relocated): `B()` is requestReviewFlow,
 * returning a Task<ReviewInfo>. The stock failure path already returns a
 * failed task when Play services are unavailable, which callers handle;
 * the patch makes every request take that path.
 */
private object PlayReviewRequestFingerprint : Fingerprint(definingClass = "Lp12/p;", name = "B",
    parameters = emptyList(), returnType = "Lo85/m;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), strings = listOf("requestInAppReview (%s)"))

private fun reviewFailureSmali(): String =
    """
        new-instance v0, Lcom/google/android/play/core/review/ReviewException;
        const/4 v1, -0x1
        invoke-direct {v0, v1}, Lcom/google/android/play/core/review/ReviewException;-><init>(I)V
        invoke-static {v0}, Lo85/q;->G(Ljava/lang/Exception;)Lo85/m;
        move-result-object v0
        return-object v0
    """.trimIndent()

@Suppress("unused")
val claudeDisablePlayPromptsPatch = patch(
    name = "Disable Play prompts",
    description = "Stops the flexible in-app update prompt and the Play in-app " + "review prompt from appearing.",
    default = false,
) {
    compatibleWith(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY)

    execute {
        RecordUpdateInfoFingerprint.match().method.returnEarly()
        PlayReviewRequestFingerprint.match().method.addInstructions(0, reviewFailureSmali())
    }
}
