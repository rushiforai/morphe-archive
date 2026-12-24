// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.fiximgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.rifisfun.misc.extension.extensionPatch
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.addToClass
import app.edbfi.patches.shared.extensionMethod
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.newMethod
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.smali
import app.edbfi.patches.shared.string
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val IMGUR = "$EXTENSION/Imgur;"
private const val ALBUM_PARSER = "$EXTENSION/AlbumParser;"

@Suppress("unused")
val fixImgurPatch =
    patch(
        name = "Fix Imgur",
        description = "Fixes Imgur albums and album thumbnails failing to load, and links with a title in them.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        val clientId by stringOption(
            key = "Imgur client ID",
            default = ImgurOptions.RIF_DEFAULT_CLIENT_ID,
            description = "The Imgur API client ID to load albums with. The default is the app's own.",
            required = true,
        ) { ImgurOptions.clientIdProblem(it) == null }

        execute {
            // The album viewer: a task of the request engine, which sends to the proxy URL it was built with. A new
            // background method in the task skips the send and returns what the extension loads and has it parse.
            val send = SendFingerprint.matchSingle().originalMethod
            val engine = send.definingClass
            val parser = AlbumParserFingerprint.matchSingle().originalMethod
            val task = parser.definingClass
            val proxyUrl = ProxyAlbumUrlFingerprint.matchSingle().originalMethod
            // The task is an inner class of the viewer's model, which builds the proxy URL. This relies on R8 keeping
            // the `Outer$Inner` form of inner class names, an obfuscation detail: should that change, this fails here.
            if (!task.startsWith(proxyUrl.definingClass.removeSuffix(";") + "$")) {
                throw PatchException("The album parser $task isn't in the class of the proxy URL, ${proxyUrl.definingClass}")
            }
            if (!extendsClass(task, engine)) throw PatchException("$task doesn't extend the request engine $engine")
            val background = BackgroundFingerprint(engine, send.name).matchSingle().originalMethod
            val requestUri = RequestUriFingerprint(engine).matchSingle().originalMethod

            // The thumbnail loader's cover lookups take the link in p1 and return the thumbnail URL.
            val covers = coverMethods().map { method ->
                method.replaceBody(
                    """
                        invoke-static { p1 }, $IMGUR->cover(Landroid/net/Uri;)Ljava/lang/String;
                        move-result-object p1
                        return-object p1
                    """,
                )
            }
            val edits = covers + loadAlbum(task, background, requestUri, parser) +
                fillStandIn("$IMGUR->clientId()Ljava/lang/String;", ImgurOptions.clientId(clientId!!))

            edits.forEach { it.apply() }
        }
    }

/** Whether [type] is [ancestor] or extends it. */
private fun extendsClass(
    type: String,
    ancestor: String,
): Boolean {
    var current: String? = type
    while (current != null) {
        if (current == ancestor) return true
        current = classDefByOrNull(current)?.superclass
    }
    return false
}

/**
 * The album and gallery cover lookups, which must be the only two matches of [CoverFingerprint], in one class, and only
 * one of them for galleries.
 */
private fun coverMethods(): List<MutableMethod> {
    val found = CoverFingerprint.matchAllOrNull().orEmpty()
    val gallery = found.filter { match -> match.originalMethod.implementation?.instructions?.any { it.string == "gallery" } == true }
    if (found.size != 2 || gallery.size != 1 || found.map { it.originalMethod.definingClass }.distinct().size != 1) {
        throw PatchException("Expected the album and gallery cover lookups in one class, found ${found.map { "${it.originalMethod.definingClass}->${it.originalMethod.name}" }}")
    }
    return found.map { it.method }
}

/**
 * Gives the album [task] a background method that asks the extension for the album, in place of the engine's, which
 * sends the request, and a public call of its own protected [parser], through which the extension has it read the album.
 */
private fun loadAlbum(
    task: String,
    background: MethodReference,
    requestUri: MethodReference,
    parser: MethodReference,
): List<Edit> {
    val parse = extensionMethod("$ALBUM_PARSER->parseImgurAlbum(Ljava/io/InputStream;)Ljava/lang/Object;", AccessFlags.PUBLIC, AccessFlags.ABSTRACT)
    val method = newMethod(
        task,
        background.name,
        listOf("[Ljava/lang/Void;"),
        "Ljava/lang/Object;",
        AccessFlags.PROTECTED.value or AccessFlags.VARARGS.value,
        locals = 1,
        """
            invoke-virtual { p0 }, ${requestUri.smali()}
            move-result-object v0
            invoke-static { p0, v0 }, $IMGUR->album(Ljava/lang/Object;Landroid/net/Uri;)Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """,
    )
    val bridge = newMethod(
        task,
        parse.name,
        parse.parameterTypes.map { it.toString() },
        parse.returnType,
        AccessFlags.PUBLIC.value,
        locals = 0,
        """
            invoke-virtual { p0, p1 }, ${parser.smali()}
            move-result-object p0
            return-object p0
        """,
    )
    return listOf(method.addToClass(), bridge.addToClass(), Edit { mutableClassDefBy(task).interfaces.add(ALBUM_PARSER) })
}
