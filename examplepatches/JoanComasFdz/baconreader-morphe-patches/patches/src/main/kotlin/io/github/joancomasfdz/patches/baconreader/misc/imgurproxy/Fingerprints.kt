// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.misc.imgurproxy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val HTTP_WRAPPER_CLASS_DESCRIPTOR = "Lcom/onelouder/baconreader/imagecache/HttpWrapper;"

private fun openConnection() = methodCall(definingClass = "Ljava/net/URL;", name = "openConnection")

/** Glide loads every image the app and the patches show. */
internal object GlideConnectionFactoryBuildFingerprint : Fingerprint(
    definingClass = "Lcom/bumptech/glide/load/data/HttpUrlFetcher\$DefaultHttpUrlConnectionFactory;",
    name = "build",
    filters = listOf(openConnection()),
)

/** "Save" in a post's menu and in the image viewer. */
internal object SaveImageServiceGetSingleFileFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/imageutils/SaveImageService;",
    name = "getSingleFile",
    returnType = "Z",
    filters = listOf(openConnection()),
)

internal object DownloadImageDownloadFromUrlFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/imageutils/DownloadImage;",
    name = "DownloadFromUrl",
    filters = listOf(openConnection()),
)

/** The app's older image cache opens the URL here. */
internal object HttpWrapperOpenConnectionFingerprint : Fingerprint(
    definingClass = HTTP_WRAPPER_CLASS_DESCRIPTOR,
    name = "openConnection",
    parameters = listOf("Ljava/lang/String;", "I", "I"),
    filters = listOf(openConnection()),
)

/** The app's older image cache opens each redirect here. */
internal object HttpWrapperGetResponseCodeFingerprint : Fingerprint(
    definingClass = HTTP_WRAPPER_CLASS_DESCRIPTOR,
    name = "getResponseCode",
    filters = listOf(openConnection()),
)

/** When Glide can't load a post's image, the app downloads it again with OkHttp. */
internal object GlideListenerLoadFailedFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/PostMediaHandler\$4;",
    name = "onLoadFailed",
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = "Lokhttp3/Request\$Builder;",
            name = "url",
            parameters = listOf("Ljava/lang/String;"),
        ),
    ),
)
