package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AGC_ACTION = "com.google.android.apps.photos.action.SECURE_REVIEW"
private const val ANDROID_ACTION = "android.provider.action.REVIEW_SECURE"

@Suppress("unused")
val lockScreenGalleryPatch = patch(
    name = "Open photos from the lock screen",
    description = "Opens the photos just taken while the phone is locked. AGC asked for a gallery in a way that Google Photos doesn't answer.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        method("Lfsh;", "g", "Z", "Z", "Z", "[J").apply {
            val index = instructions.indexOfFirst { it.getReference<StringReference>()?.string == AGC_ACTION }
            val register = (instructions[index] as OneRegisterInstruction).registerA
            replaceInstruction(index, "const-string v$register, \"$ANDROID_ACTION\"")
        }
    }
}
