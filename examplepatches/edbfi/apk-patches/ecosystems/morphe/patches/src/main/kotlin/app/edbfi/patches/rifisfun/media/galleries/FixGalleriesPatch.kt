// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.media.galleries

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.smali
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

private val GALLERIES = facade("Galleries")

@Suppress("unused")
val fixGalleriesPatch =
    catalogPatch(Catalog.GALLERIES) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            for (url in listOf(RifMembers.GALLERY_URL, RifMembers.VIDEO_URL, RifMembers.THINGS_URL)) url.mutable().requestPage()
            val taskUri = "invoke-virtual { p0 }, ${RifMembers.TASK_URI.smali()}\nmove-result-object v0"
            RifMembers.PARSE_GALLERY.mutable().readPage("galleryListing", taskUri)
            RifMembers.PARSE_VIDEO.mutable().readPage("listing", taskUri)
            RifMembers.PARSE_THINGS.mutable().readPage("listing", "iget-object v0, p0, ${RifMembers.LOADER_URI.smali()}")
        }
    }

/** Makes the method that builds a request's URI build the one of the post's page. */
private fun MutableMethod.requestPage() {
    val result = only("built URI", methodCall(definingClass = "Landroid/net/Uri\$Builder;", name = "build"), opcode(Opcode.MOVE_RESULT_OBJECT)) + 1
    pass(result + 1, "v${registers(result).first()}", GALLERIES.method("pageUri"))
}

/** Hands the parser what the extension's [listing] makes of the reply. [readUri] puts the request's URI in v0. */
private fun MutableMethod.readPage(
    listing: String,
    readUri: String,
) = insert(
    0,
    """
        $readUri
        invoke-static { p1, v0 }, ${GALLERIES[listing]}
        move-result-object p1
    """,
    locals = 1,
)
