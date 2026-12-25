// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.imgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.AlbumParser
import app.edbfi.extension.rifisfun.bindings.Imgur
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.addMethod
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.patch
import app.reseam.patch.replace

private const val PARSE_PROTO = "(Ljava/io/InputStream;)Ljava/lang/Object;"

// The interface method AlbumParser declares, which the task gains.
private const val PARSE_METHOD = "parseImgurAlbum"

val fixImgur = patch(RifPatchStrings.imgur) {
    description(RifPatchStrings.imgurDescription)
    compatibleWith(rifIsFun)
    val clientId = stringOption(
        "imgurClientId",
        RifPatchStrings.imgurImgurclientid,
        RifPatchStrings.imgurImgurclientidDescription,
        default = ImgurOptions.RIF_DEFAULT_CLIENT_ID,
        required = true,
    )

    execute {
        val id = ImgurOptions.clientId(options[clientId])
        val task = klass(RifMembers.PARSE_ALBUM.owner)
        val background = RifMembers.TASK_BACKGROUND.target()
        check(task.classDef.method(background.name, background.proto) == null) { "The Imgur album task already has its own background method" }
        check(task.classDef.method(PARSE_METHOD, PARSE_PROTO) == null) { "The Imgur album task already has $PARSE_METHOD" }

        Imgur.clientId.implement { returnValue(string(id)) }
        // The task skips the engine's request: the album comes from Imgur's API and goes to the task's own parser.
        task.classDef.addInterface(AlbumParser.descriptor)
        check(bytecode.findClass(AlbumParser.descriptor)?.method(PARSE_METHOD, PARSE_PROTO) != null) { "AlbumParser no longer declares $PARSE_METHOD" }
        task.addMethod(PARSE_METHOD, PARSE_PROTO) {
            returnValue(thisObject.call(RifMembers.PARSE_ALBUM.target(), param(0)))
        }
        task.addMethod(background.name, background.proto, accessFlags = AccessFlags.PROTECTED or AccessFlags.VARARGS) {
            returnValue(Imgur.album(thisObject, thisObject.call(RifMembers.TASK_URI.target())))
        }
        RifMembers.ALBUM_COVERS.forEach { cover -> cover.target().replace { returnValue(Imgur.cover(param(0))) } }
    }
}
