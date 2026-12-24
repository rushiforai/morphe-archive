package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "extensions/pressreader.mpe"
private const val LAYOUT = "Lapp/x70ny0/extension/pressreader/Layout;"
private const val PDF_DOCUMENT = "Lep/odyssey/PdfDocument;"

// The native renderer returns true but leaves a white bitmap for some print PDFs. Slice
// callers have their own fallback, so treat a blank slice as a failure. Whole-page callers
// such as the article page preview have no fallback, so fill those from the issue pages zip.

@Suppress("unused")
val fixPdfFallbackPatch = patch(
    name = "Keep page image when PDF render is blank",
    description = "Falls back to the downloaded page image when the native PDF renderer " +
        "returns an empty white page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JN, COMPATIBILITY_OJOGO)

    extendWith(EXTENSION)

    execute {
        // Right after the native render call returns, hand the bitmap and the native result to the
        // extension, which decides whether the page is usable or needs the downloaded image.
        fun patchRender(target: MutableMethod, callName: String, inject: String) {
            val call = target.indexOfOnly("$callName call") { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.name == callName
            }
            val result = (call + 1 until target.instructions.size)
                .firstOrNull { target.instructions[it].opcode == Opcode.MOVE_RESULT }
                ?: throw PatchException("No render result after $callName")
            target.addInstructions(result + 1, inject.trimIndent())
        }

        patchRender(
            method(PDF_DOCUMENT, "renderPageToBitmapWithBackground", "Z", "Landroid/graphics/Bitmap;", "I", "F", "F", "I"),
            "renderPageWithBackground",
            """
                invoke-static { p0, v2, p2, p1 }, $LAYOUT->pdfPageFallback(Ljava/lang/Object;Landroid/graphics/Bitmap;IZ)Z
                move-result p1
            """,
        )

        patchRender(
            method(PDF_DOCUMENT, "renderPageSliceToBitmapWithBackground", "Z", "Landroid/graphics/Bitmap;", "I", "I", "I", "I", "I", "F", "F", "I"),
            "renderSliceWithBackground",
            """
                invoke-static { p1, v0 }, $LAYOUT->pdfRenderUseful(Landroid/graphics/Bitmap;Z)Z
                move-result v0
            """,
        )

        patchRender(
            method(PDF_DOCUMENT, "renderPageSliceToBitmap", "Z", "Landroid/graphics/Bitmap;", "I", "I", "I", "I", "I", "F", "F"),
            "renderSlice",
            """
                invoke-static { p1, v0 }, $LAYOUT->pdfRenderUseful(Landroid/graphics/Bitmap;Z)Z
                move-result v0
            """,
        )
    }
}
