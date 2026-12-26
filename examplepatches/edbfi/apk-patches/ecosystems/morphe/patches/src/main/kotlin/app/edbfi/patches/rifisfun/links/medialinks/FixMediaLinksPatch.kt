// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.links.medialinks

import app.edbfi.behaviour.app.AppMethod
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.addToClass
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.find
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.newMethod
import app.edbfi.patches.shared.smali
import com.android.tools.smali.dexlib2.AccessFlags

private val MEDIA_LINKS = facade("MediaLinks")

/**
 * Unwraps the link at the start of the app's in-app link opener (see Fix /s/ links), before the app classifies it.
 * The app's Reddit video player looks a video up through Reddit's API, which finds no video embedded in a comment: the
 * extension answers that lookup from the video's DASH playlist instead, on the same background thread.
 */
@Suppress("unused")
val fixMediaLinksPatch =
    catalogPatch(Catalog.MEDIALINKS) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // The URL is p0, which may be above v15.
            RifMembers.OPEN_LINK.mutable().insert(
                0,
                """
                    invoke-static/range { p0 .. p0 }, ${MEDIA_LINKS["unwrap"]}
                    move-result-object v0
                    move-object/from16 p0, v0
                """,
                locals = 1,
            )
            loadVideo(RifMembers.PARSE_HOSTED_VIDEO, "invoke-virtual { p0 }, ${RifMembers.TASK_URI.smali()}\nmove-result-object v0")
            loadVideo(RifMembers.PARSE_VIDEO, "iget-object v0, p0, ${RifMembers.VIDEO_LINK.smali()}")
        }
    }

/**
 * Gives the lookup task that has the parser [parse] a background method that asks the extension for the video, and goes on
 * with the engine's, which asks Reddit, for a link that isn't one. [readLink] puts the task's link in v0.
 */
private fun loadVideo(
    parse: AppMethod,
    readLink: String,
) = newMethod(
    parse.find().definingClass,
    RifMembers.TASK_BACKGROUND.find().name,
    listOf("[Ljava/lang/Void;"),
    "Ljava/lang/Object;",
    AccessFlags.PROTECTED.value or AccessFlags.VARARGS.value,
    locals = 1,
    """
        $readLink
        invoke-static { v0 }, ${MEDIA_LINKS["load"]}
        move-result-object v0
        if-nez v0, :loaded
        invoke-super { p0, p1 }, ${RifMembers.TASK_BACKGROUND.smali()}
        move-result-object v0
        :loaded
        return-object v0
    """,
).addToClass()
