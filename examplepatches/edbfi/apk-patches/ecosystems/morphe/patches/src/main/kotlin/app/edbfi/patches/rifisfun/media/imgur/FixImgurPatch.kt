// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.media.imgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.addToClass
import app.edbfi.patches.shared.catalogOption
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.extensionMethod
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.find
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.newMethod
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.smali
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags

private val IMGUR = facade("Imgur")
private val ALBUM_PARSER = facade("AlbumParser")

@Suppress("unused")
val fixImgurPatch =
    catalogPatch(Catalog.IMGUR) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        val clientId by catalogOption(Catalog.IMGUR_IMGURCLIENTID, ImgurOptions.RIF_DEFAULT_CLIENT_ID) { ImgurOptions.clientIdProblem(it) == null }

        execute {
            // The album viewer: a task of the request engine, which sends to the proxy URL it was built with. A new
            // background method in the task skips the send and returns what the extension loads and has it parse.
            loadAlbum()
            // The thumbnail loader's cover lookups take the link in p1 and return the thumbnail URL.
            for (cover in RifMembers.ALBUM_COVERS) {
                cover.mutable().replaceBody(
                    """
                        invoke-static { p1 }, ${IMGUR["cover"]}
                        move-result-object p1
                        return-object p1
                    """,
                )
            }
            fillStandIn(IMGUR.method("clientId"), ImgurOptions.clientId(clientId!!))
        }
    }

/**
 * Gives the album task a background method that asks the extension for the album, in place of the engine's, which sends
 * the request, and a public call of its own protected parser, through which the extension has it read the album.
 */
private fun loadAlbum() {
    val task = RifMembers.PARSE_ALBUM.owner
    val parse = extensionMethod("${ALBUM_PARSER.type}->parseImgurAlbum(Ljava/io/InputStream;)Ljava/lang/Object;", AccessFlags.PUBLIC, AccessFlags.ABSTRACT)
    newMethod(
        task,
        RifMembers.TASK_BACKGROUND.find().name,
        listOf("[Ljava/lang/Void;"),
        "Ljava/lang/Object;",
        AccessFlags.PROTECTED.value or AccessFlags.VARARGS.value,
        locals = 1,
        """
            invoke-virtual { p0 }, ${RifMembers.TASK_URI.smali()}
            move-result-object v0
            invoke-static { p0, v0 }, ${IMGUR["album"]}
            move-result-object v0
            return-object v0
        """,
    ).addToClass()
    newMethod(
        task,
        parse.name,
        parse.parameterTypes.map { it.toString() },
        parse.returnType,
        AccessFlags.PUBLIC.value,
        locals = 0,
        """
            invoke-virtual { p0, p1 }, ${RifMembers.PARSE_ALBUM.smali()}
            move-result-object p0
            return-object p0
        """,
    ).addToClass()
    mutableClassDefBy(task).interfaces.add(ALBUM_PARSER.type)
}
