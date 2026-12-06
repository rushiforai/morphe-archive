/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.upload

import app.morphe.patcher.Fingerprint

internal const val LISTENER = "Lcom/android/volley/Response\$Listener;"
internal const val ERROR_LISTENER = "Lcom/android/volley/Response\$ErrorListener;"
internal const val NETWORK_RESPONSE = "Lcom/android/volley/NetworkResponse;"

internal object UploadManagerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/net/Uri;", LISTENER, ERROR_LISTENER),
    custom = { _, classDef -> classDef.sourceFile == "UploadManager.java" },
)

/** The editor's upload dialog, used by comment, message and self-post editors. */
internal object EditorPickerFingerprint : Fingerprint(
    name = "onGalleryButtonClicked",
    custom = { _, classDef -> classDef.sourceFile == "UploadImageDialogFragment.java" },
)

internal const val EDITOR_TITLE = "Upload single image"

internal object EditorTitleFingerprint : Fingerprint(
    name = "getTitle",
    strings = listOf(EDITOR_TITLE),
    custom = { _, classDef -> classDef.sourceFile == "UploadImageDialogFragment.java" },
)

internal object EditorUploadErrorFingerprint : Fingerprint(
    name = "onErrorResponse",
    strings = listOf("Failed to upload image"),
    custom = { _, classDef -> classDef.sourceFile == "UploadImageDialogFragment.java" },
)

internal object SubmitPickerFingerprint : Fingerprint(
    name = "onClick",
    strings = listOf("android.intent.action.GET_CONTENT", "image/png", "image/jpg", "image/jpeg"),
    custom = { _, classDef -> classDef.sourceFile == "SubmitFragment.java" },
)

internal object SubmitResultFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    strings = listOf("Selection cancelled"),
    custom = { _, classDef -> classDef.sourceFile == "SubmitFragment.java" },
)

internal object SubmitUploadErrorFingerprint : Fingerprint(
    strings = listOf("Failed to upload image"),
    custom = { _, classDef -> classDef.sourceFile == "SubmitFragment.java" },
)

internal object SubmitRequestFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("api/submit?validate_on_submit=True"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthSubmitRequest.java" },
)

internal object SubmitResponseFingerprint : Fingerprint(
    name = "parseNetworkResponse",
    parameters = listOf(NETWORK_RESPONSE),
    custom = { _, classDef -> classDef.sourceFile == "OAuthSubmitRequest.java" },
)

internal object CommentRequestFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("thing_id", "text"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthCommentRequest.java" },
)

internal object GalleryRequestFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Ljava/lang/String;", LISTENER, ERROR_LISTENER),
    custom = { _, classDef -> classDef.sourceFile == "OAuthGalleryRequest.java" },
)

internal object GalleryResponseFingerprint : Fingerprint(
    name = "parseNetworkResponse",
    parameters = listOf(NETWORK_RESPONSE),
    custom = { _, classDef -> classDef.sourceFile == "OAuthGalleryRequest.java" },
)

internal object EditPostRequestFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("api/editusertext", "thing_id", "text"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthEditPostRequest.java" },
)
