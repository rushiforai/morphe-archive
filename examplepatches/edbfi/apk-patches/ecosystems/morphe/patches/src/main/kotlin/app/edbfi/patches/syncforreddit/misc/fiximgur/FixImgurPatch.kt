// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.fiximgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.layout.fixpostthumbnails.ThumbnailFingerprint
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionSwitch
import app.edbfi.patches.syncforreddit.misc.imageclient.imageClientHookPatch
import app.edbfi.patches.syncforreddit.misc.volley.volleyHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.smali.ExternalLabel

// RedReader's public Imgur client ID. The app's own has no quota left (429).
private const val DEFAULT_CLIENT_ID = "c3713d9e7674477"

@Suppress("unused")
val fixImgurPatch =
    patch(
        name = "Fix Imgur",
        description = "Fixes Imgur albums failing to open, album previews in comments and posts staying blank, and Imgur uploads failing.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyHookPatch, imageClientHookPatch)

        val clientId by stringOption(
            key = "Imgur client ID",
            default = DEFAULT_CLIENT_ID,
            description = "The Imgur API client ID to load albums and upload images with. The default is RedReader's.",
            required = true,
        ) { ImgurOptions.clientIdProblem(it) == null }

        execute {
            imgurRequestFingerprints.forEach { it.matchSingle() }
            // Newer Imgur links put a title before the ID (/a/funny-cat-AbC1234), which the app would cut to "funny".
            val idMethod = ImgurIdFingerprint.matchSingle().method
            if ((idMethod.implementation?.registerCount ?: 0) > 16) throw PatchException("${idMethod.name} has too many registers")
            val setClientId = ClientIdOptionFingerprint.matchSingle().method.returnEarlyEdit(ImgurOptions.clientId(clientId!!))
            // A post that links an album and got no thumbnail from Reddit takes the album's cover.
            val thumbnail = ThumbnailFingerprint.matchSingle().method
            if ((thumbnail.implementation?.registerCount ?: 0) < 2) throw PatchException("${thumbnail.name} has no local register")
            val enable = extensionSwitch("Imgur")

            setClientId.apply()
            idMethod.addInstructions(
                0,
                """
                    invoke-static { p0 }, $EXTENSION/Imgur;->withoutTitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p0
                """,
            )
            thumbnail.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION/Imgur;->postThumbnail(Lorg/json/JSONObject;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :stock
                    return-object v0
                """,
                ExternalLabel("stock", thumbnail.getInstruction(0)),
            )
            enable.apply()
        }
    }
