// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.links.medialinks

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.shared.smali
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode

private val MEDIA_LINKS = facade("MediaLinks")

/**
 * Unwraps the link at the start of the app's in-app link opener (see Fix /s/ links), before the app classifies it.
 * The app's Reddit video player looks a video up through Reddit's API, which finds no video embedded in a comment, so
 * its cache answers a Reddit video link it holds nothing for with the video's playlists. Before a player first sets up
 * such a video, the extension reads its DASH playlist off the main thread, so a video without sound loops like a GIF.
 */
@Suppress("unused")
val fixMediaLinksPatch =
    catalogPatch(Catalog.MEDIALINKS) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // Each player keeps the cache's video, or else starts the app's lookup, and goes on once it has one. A made-up
            // video goes to the extension before the player keeps it: the extension reads its playlist, then calls the
            // player back as the app's lookup does.
            for (member in RifMembers.SET_UP_VIDEO) {
                val setup = member.mutable()
                val result = setup.only("cached video", callOf(RifMembers.CACHED_VIDEO), opcode(Opcode.MOVE_RESULT_OBJECT)) + 1
                val video = setup.registers(result).first()
                // The answer goes in v0, which held only the link's text, for the lookup.
                if (video == 0 || (result + 1 until setup.instructions.size).any { 0 in setup.registers(it) }) throw PatchException("$member still uses v0")
                val describe = MEDIA_LINKS["describe"]
                setup.returnIf(result + 1, locals = 1, "invoke-static { v$video, p4 }, $describe")
            }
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
            fillStandIn(MEDIA_LINKS.method("reload"), RifMembers.VIDEO_LOADED)
            // The lookup keys the link, reads the cache map, gets the key's entry and returns it, and nothing more: a
            // new body does all that in the extension, which also needs the link the key came from.
            RifMembers.CACHED_VIDEO.mutable().replaceBody(
                """
                    invoke-direct { p0, p1 }, ${RifMembers.VIDEO_KEY.smali()}
                    move-result-object v0
                    iget-object v1, p0, ${RifMembers.VIDEO_CACHE.smali()}
                    invoke-static { v1, v0, p1 }, ${MEDIA_LINKS["cachedVideo"]}
                    move-result-object v0
                    return-object v0
                """,
                locals = 2,
            )
        }
    }
