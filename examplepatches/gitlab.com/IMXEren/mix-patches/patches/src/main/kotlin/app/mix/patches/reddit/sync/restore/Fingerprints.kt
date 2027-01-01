/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.restore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object CommentsResponseFingerprint : Fingerprint(
    returnType = "Lcom/android/volley/Response;",
    parameters = listOf("Lcom/android/volley/NetworkResponse;"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthCommentsRequest.java" },
)

internal object MoreCommentsResponseFingerprint : Fingerprint(
    returnType = "Lcom/android/volley/Response;",
    parameters = listOf("Lcom/android/volley/NetworkResponse;"),
    custom = { _, classDef -> classDef.sourceFile == "OAuthCommentsMoreRequest.java" },
)

internal object VideoViewFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("https://ap.syncforreddit.com/image?url=redgifs-"),
    custom = { _, classDef -> classDef.sourceFile == "SimpleExoPlayerTextureView.java" },
)

internal object CardPreviewFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.sourceFile == "AbstractPostPreviewView.java" &&
                method.implementation?.instructions?.any {
                    val reference = it.getReference<MethodReference>()
                    reference?.definingClass ==
                            "Lcom/laurencedawson/reddit_sync/ui/views/images/CustomImageView;" &&
                            reference.name == "r" && reference.returnType == "V"
                } == true
    },
)

internal object ImageIntentFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("url_content", "url_preview", "source_width"),
    custom = { method, classDef ->
        classDef.sourceFile == "AbstractImageActivity.java" &&
                method.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Intent;"
    },
)

internal object MediaSourceFingerprint : Fingerprint(
    returnType = "Lcom/google/android/exoplayer2/source/MediaSource;",
    parameters = listOf("Ljava/lang/String;"),
    custom = { _, classDef -> classDef.sourceFile == "ExoplayerUtils.java" },
)
