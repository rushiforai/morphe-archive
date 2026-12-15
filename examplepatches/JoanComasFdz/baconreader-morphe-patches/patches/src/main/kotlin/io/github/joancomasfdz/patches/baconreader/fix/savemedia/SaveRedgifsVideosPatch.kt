// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.savemedia

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.joancomasfdz.patches.baconreader.fix.redgifs.fixRedgifsApiPatch
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/savemedia/SaveRedgifsVideosPatch;"
private const val LINK_CLASS = "Lcom/onelouder/baconreader/reddit/Link;"

// BaconReader saves only the Gfycat videos it once knew: each check of "Save" matches gfycat.com, so a RedGIFs
// post's "Save" only saves it to the Reddit profile, and its video is never downloaded. RedGIFs' API, which the app
// asks for the video, needs "Fix Redgifs API".
@Suppress("unused")
val saveRedgifsVideosPatch = bytecodePatch(
    name = "Save RedGIFs videos",
    description = "Adds \"Save to Device\" to RedGIFs videos, which BaconReader only saved to the Reddit profile, " +
        "and saves their HD video under RedGIFs' own name.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch, fixRedgifsApiPatch)

    execute {
        // "Save" in the browser's menu, which plays the video, and in the post's bar.
        ImageHelperCanSaveToDeviceFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->isVideoPage(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // "Where do you want to save?" instead of saving to the profile at once.
        SaveImageCanSaveOnDeviceFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $SAVE_IMAGE_CLASS->link:$LINK_CLASS
                    invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->isVideoLink($LINK_CLASS)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // RedGIFs' own name, unless a name was already chosen, such as after "already exists".
        SaveImageGetFileNameFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $SAVE_IMAGE_CLASS->fileName:Ljava/lang/String;
                    if-nez v0, :original
                    iget-object v0, p0, $SAVE_IMAGE_CLASS->link:$LINK_CLASS
                    invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->fileName($LINK_CLASS)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :original
                    iput-object v0, p0, $SAVE_IMAGE_CLASS->fileName:Ljava/lang/String;
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // The service saves it as a video: it looks it up, then downloads it.
        SaveImageServiceIsVideoFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->isVideoLink($LINK_CLASS)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // The lookup, on the service's thread. When it fails, the service reports that the content can't be
        // downloaded instead of that it was.
        SaveImageServiceGetLinkFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $SAVE_IMAGE_SERVICE_CLASS->completeFile:Landroidx/documentfile/provider/DocumentFile;
                    invoke-static { p0, p1, v0 }, $EXTENSION_CLASS_DESCRIPTOR->lookUp(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :original
                    const/4 v0, 0x0
                    iput-boolean v0, p0, $SAVE_IMAGE_SERVICE_CLASS->canDownload:Z
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
