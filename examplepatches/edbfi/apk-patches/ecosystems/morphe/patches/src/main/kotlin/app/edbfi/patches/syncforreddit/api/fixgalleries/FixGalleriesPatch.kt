// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.fixgalleries

import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val GALLERIES = "$EXTENSION/Galleries;"
private const val RESPONSE = "Lcom/android/volley/NetworkResponse;"

@Suppress("unused")
val fixGalleriesPatch =
    patch(
        name = "Fix galleries",
        description = "Fixes Reddit galleries failing to open.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            val url = GalleryUrlFingerprint.matchSingle().method
            val parser = GalleryParserFingerprint.matchSingle().method
            if (parser.definingClass != url.definingClass) throw PatchException("The gallery's URL and parser are in different classes")
            val end = url.instructions.withIndex().singleOrNull { it.value.opcode == Opcode.RETURN_OBJECT }
                ?: throw PatchException("Expected one return in ${url.name}")
            if (end.value.location.labels.isNotEmpty()) throw PatchException("A branch lands on the return of ${url.name}")
            val result = (end.value as OneRegisterInstruction).registerA

            // Reddit refuses /api/info for every post: Sync asks for the post's page instead.
            url.addInstructions(
                end.index,
                """
                    invoke-static/range { v$result .. v$result }, $GALLERIES->pageUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$result
                """,
            )
            // Before the parser makes its cache entry: the cache then holds the repaired listing.
            parser.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $GALLERIES->read(Lcom/android/volley/Request;$RESPONSE)$RESPONSE
                    move-result-object p1
                """,
            )
        }
    }
