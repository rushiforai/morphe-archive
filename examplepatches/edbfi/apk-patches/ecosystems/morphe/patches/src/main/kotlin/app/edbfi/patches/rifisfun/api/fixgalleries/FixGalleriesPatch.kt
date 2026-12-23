// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.fixgalleries

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.misc.extension.extensionSwitch
import app.edbfi.patches.rifisfun.misc.requesthook.SendFingerprint
import app.edbfi.patches.rifisfun.misc.requesthook.requestHookPatch
import app.edbfi.patches.shared.returnEarlyEdit
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

@Suppress("unused")
val fixGalleriesPatch =
    patch(
        name = "Fix galleries",
        description = "Fixes Reddit galleries and inline Reddit videos failing to load, including gallery images Reddit marks as failed.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(requestHookPatch)

        execute {
            val viewerRequest = galleryViewerRequest().removeSurrounding("L", ";").replace('/', '.')
            val edits = listOf(
                ViewerRequestFingerprint.matchSingle().method.returnEarlyEdit(viewerRequest),
                extensionSwitch("Galleries"),
            )

            edits.forEach { it.apply() }
        }
    }

/**
 * The class of the gallery viewer's request to the engine, by which the extension tells it from the other requests for
 * one post. Fails unless the app's gallery loader still asks `/api/info.json` for the gallery's post by its `t3_` name
 * and parses the reply as a listing of that post, the request and reply the extension's Galleries handler replaces.
 */
private fun galleryViewerRequest(): String {
    val loader = GalleryUrlFingerprint.matchSingle().originalMethod.definingClass
    GalleryPostNameFingerprint(loader).matchSingle()
    val request = GalleryParserFingerprint(loader).matchSingle().originalMethod.definingClass
    val engine = SendFingerprint.matchSingle().originalMethod.definingClass
    if (generateSequence(request) { classDefByOrNull(it)?.superclass }.none { it == engine }) {
        throw PatchException("The gallery request $request doesn't extend the request engine $engine")
    }
    return request
}
