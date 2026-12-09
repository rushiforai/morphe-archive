package semicoloncolonel.mobilestream.patches.libby.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.libby.shared.Constants

// Libby 9.6.0. The reader is a web page, and it already turns pages on the left
// and right arrow keys. Activity_Main sends the volume buttons there while a
// title is open. Audiobooks are left alone: the open book answers whether it is
// one, and that check is found by its "audiobook" string because R8 renames it.
// Nothing on libbyapp.com is changed.

private const val APP = "Lcom/overdrive/mobile/android/nautilus/NautilusApp;"
private const val TURNER = "Lsemicoloncolonel/mobilestream/extension/libby/VolumePageTurner;"

internal object MainKeyDownFingerprint : Fingerprint(
    definingClass = "Lcom/overdrive/mobile/android/nautilus/ui/Activity_Main;",
    name = "onKeyDown",
    parameters = listOf("I", "Landroid/view/KeyEvent;"),
    returnType = "Z",
)

@Suppress("unused")
val volumePageTurnPatch = bytecodePatch(
    name = "Volume buttons turn pages",
    description = "Turns pages with the volume buttons while reading. Audiobooks keep the normal volume buttons.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val app = classDefBy(APP)
        val instance = app.fields.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == APP }
            ?: throw PatchException("Libby: application instance field not found")

        // The application field holding the open book, with its isAudiobook().
        val (book, isAudiobook) = app.fields
            .filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            .mapNotNull { field ->
                classDefByOrNull(field.type)?.methods?.singleOrNull { method ->
                    method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                        method.implementation?.instructions?.any {
                            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "audiobook"
                        } == true
                }?.let { field to it }
            }
            .singleOrNull()
            ?: throw PatchException("Libby: open book audiobook check not found")

        val onKeyDown = MainKeyDownFingerprint.method
        onKeyDown.addInstructionsWithLabels(
            0,
            """
                sget-object v0, $APP->${instance.name}:$APP
                iget-object v0, v0, $APP->${book.name}:${book.type}
                if-eqz v0, :no_book
                invoke-virtual { v0 }, ${book.type}->${isAudiobook.name}()Z
                move-result v1
                goto :turn
                :no_book
                const/4 v1, 0x0
                :turn
                invoke-static { p0, p1, p2, v1 }, $TURNER->onKeyDown(Landroid/app/Activity;ILandroid/view/KeyEvent;Z)Z
                move-result v0
                if-eqz v0, :original
                return v0
            """,
            ExternalLabel("original", onKeyDown.getInstruction(0)),
        )
    }
}
