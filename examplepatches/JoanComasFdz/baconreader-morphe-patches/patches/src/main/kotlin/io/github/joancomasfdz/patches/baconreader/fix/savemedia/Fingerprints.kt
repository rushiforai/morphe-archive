// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.savemedia

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val SAVE_IMAGE_SERVICE_CLASS = "Lcom/onelouder/baconreader/imageutils/SaveImageService;"

internal object DownloadToFileFingerprint : Fingerprint(
    definingClass = SAVE_IMAGE_SERVICE_CLASS,
    name = "getSingleFile",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Landroidx/documentfile/provider/DocumentFile;"),
)

/**
 * Downloads into the chosen folder: getSingleFile(url, folder, name), which calls getSingleFile(url, file) and
 * reads its result twice (a first try, then a retry with the full url).
 */
internal object DownloadIntoFolderFingerprint : Fingerprint(
    definingClass = SAVE_IMAGE_SERVICE_CLASS,
    name = "getSingleFile",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroidx/documentfile/provider/DocumentFile;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        downloadToFile(),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        downloadToFile(),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

private fun downloadToFile() = methodCall(
    definingClass = SAVE_IMAGE_SERVICE_CLASS,
    name = "getSingleFile",
    returnType = "Z",
    opcode = Opcode.INVOKE_DIRECT,
)

internal const val SAVE_IMAGE_CLASS = "Lcom/onelouder/baconreader/imageutils/SaveImage;"

/** Whether a link's media can be saved, for "Save" in the browser's menu and in the post's bar. */
internal object ImageHelperCanSaveToDeviceFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/imageutils/ImageHelper;",
    name = "canSaveToDevice",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

/** Whether "Save" asks "Where do you want to save?" instead of saving to the profile at once. */
internal object SaveImageCanSaveOnDeviceFingerprint : Fingerprint(
    definingClass = SAVE_IMAGE_CLASS,
    name = "canSaveOnDevice",
    returnType = "Z",
    parameters = listOf(),
)

/** The saved file's name, decided once: getFileName(), not the static getFileName(url). */
internal object SaveImageGetFileNameFingerprint : Fingerprint(
    definingClass = SAVE_IMAGE_CLASS,
    name = "getFileName",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** isVideo(link): Imgur videos, gfycat.com and Reddit videos. */
internal object SaveImageServiceIsVideoFingerprint : Fingerprint(
    definingClass = SAVE_IMAGE_SERVICE_CLASS,
    name = "isVideo",
    returnType = "Z",
    parameters = listOf("Lcom/onelouder/baconreader/reddit/Link;"),
)

/** getLink(url, folder, name): looks the media up, then downloads it into the folder. */
internal object SaveImageServiceGetLinkFingerprint : Fingerprint(
    definingClass = SAVE_IMAGE_SERVICE_CLASS,
    name = "getLink",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroidx/documentfile/provider/DocumentFile;",
        "Ljava/lang/String;",
    ),
)
