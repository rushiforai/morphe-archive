/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.imgur

import app.morphe.patcher.Fingerprint

internal object ExternalGalleryUrlFingerprint : Fingerprint(
    strings = listOf("https://images.syncforreddit.com/a/")
)

internal object ExternalImageUrlFingerprint : Fingerprint(
    strings = listOf("https://images.syncforreddit.com/image/")
)

/** Sync's Imgur id cleanup, which keeps the text before the first hyphen of a link's last segment. */
internal object ImgurIdFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("_d", "\\-"),
    custom = { _, classDef -> classDef.sourceFile == "ImgurImageHelper.java" },
)

internal object ImgurGalleryRequestHeadersFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
    custom = { _, classDef -> classDef.sourceFile == "ImgurGalleryRequest.java" },
)

internal object ImgurImageRequestHeadersFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
    custom = { _, classDef -> classDef.sourceFile == "ImgurSingleImageRequest.java" },
)
