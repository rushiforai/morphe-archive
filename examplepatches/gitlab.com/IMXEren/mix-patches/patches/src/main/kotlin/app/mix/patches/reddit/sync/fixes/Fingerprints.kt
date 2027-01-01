/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/** Sync's startup device report, which reads the install source without an API-level check. */
internal object InstallSourceReportFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("hmm detected", "installing_package"),
)

/** The Sync Ultra settings screen, which reads the install source the same way. */
internal object UltraStatusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("Invalid purchase token detected", "install_status"),
)

internal object OAuthRateDateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("x-ratelimit-reset", "x-ratelimit-remaining", "EEE, dd MMM yyyy HH:mm:ss zzz"),
)

internal object GlideDecodeFromFetcherFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Ljava/lang/Object;", "L"),
    custom = { _, clazz -> clazz.sourceFile == "DecodeJob.java" },
)

internal object SavedPostSortFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Landroid/util/Pair;",
    strings = listOf("sort_2", "sort=Rising"),
)

internal object CommentResponseFingerprint : Fingerprint(
    name = "parseNetworkResponse",
    strings = listOf("\"errors\": []", "No error returned", "Error parsing comment"),
    custom = { _, clazz -> clazz.sourceFile == "OAuthCommentRequest.java" },
)

internal object CommentErrorNotificationFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Z"),
    strings = listOf("Error submitting", " comment", "Retry"),
    custom = { _, clazz -> clazz.sourceFile == "OAuthCommentRequest.java" },
)

internal object OpenLinkFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    strings = listOf("Opening link: ", "Link title: "),
    custom = { _, clazz -> clazz.sourceFile == "LinkHelper.java" },
)

internal object OpenProfileFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("Opening profile link: "),
    custom = { _, clazz -> clazz.sourceFile == "LinkHandler.java" },
)
