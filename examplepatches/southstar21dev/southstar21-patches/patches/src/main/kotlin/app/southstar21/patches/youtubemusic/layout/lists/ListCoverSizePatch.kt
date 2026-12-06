package app.southstar21.patches.youtubemusic.layout.lists

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.markYouTubeMusicPatchIncluded
import app.southstar21.patches.youtubemusic.misc.extension.requireGmsCoreSupport
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/lists/ListCoverSizePatch;"

/**
 * The binders of song rows (music_two_column_item, one class per kind of list) have a method
 * that picks the cover's size for rows in carousels: given the row's data, one of four
 * dimensions. That tells them apart from other presenters.
 */
private fun isCoverSizeMethod(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "I" || method.parameterTypes.size != 1) return false
    if (!AccessFlags.PRIVATE.isSet(method.accessFlags) || !AccessFlags.FINAL.isSet(method.accessFlags)) return false
    if (!method.parameterTypes[0].toString().startsWith("L")) return false
    // Presenters get many dependencies.
    if (classDef.methods.none { it.name == "<init>" && it.parameterTypes.size >= 15 }) return false
    val calls = method.implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)
    } ?: return false
    return calls.count { it.name == "getDimensionPixelSize" && it.definingClass == "Landroid/content/res/Resources;" } == 4 &&
        calls.all { it.definingClass == "Landroid/content/res/Resources;" || it.definingClass == "Landroid/content/Context;" || it.definingClass == "La;" }
}

@Suppress("unused")
val youTubeMusicListCoverSizePatch = bytecodePatch(
    name = "List cover size",
    description = "Makes the covers on the left of songs in playlists bigger, and in the other lists built the " +
        "same way, like the library's. Pick the size in the southstar21 Patches menu in the top bar. " +
        "Requires Morphe Patches with GmsCore support, applied together in Expert mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        val binders = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { isCoverSizeMethod(it, classDef) }) binders += classDef
        }
        if (binders.isEmpty()) throw PatchException("Couldn't find the song rows' binders")

        // Once a binder has filled in a row (its bridge method taking the row's data as an
        // Object), the extension sizes the row's cover. Rows in lists keep their layout's size
        // otherwise, so there's no size to change before then.
        binders.forEach { classDef ->
            val mutable = mutableClassDefBy(classDef)
            val view = mutable.methods.singleOrNull {
                it.parameterTypes.isEmpty() && it.returnType == "Landroid/view/View;" &&
                    AccessFlags.PUBLIC.isSet(it.accessFlags)
            } ?: throw PatchException("Couldn't find ${classDef.type}'s view")
            val bind = mutable.methods.singleOrNull {
                it.returnType == "V" && it.parameterTypes.size == 2 &&
                    it.parameterTypes[1] == "Ljava/lang/Object;" && AccessFlags.SYNTHETIC.isSet(it.accessFlags)
            } ?: throw PatchException("Couldn't find how ${classDef.type} fills in its row")
            bind.apply {
                instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                    .reversed().forEach { index ->
                        // The return is replaced in place, so the branches to it run this too.
                        replaceInstruction(index, "move-object/from16 v0, p0")
                        addInstructions(
                            index + 1,
                            """
                                invoke-virtual { v0 }, $view
                                move-result-object v0
                                invoke-static { v0 }, $EXTENSION_CLASS->onRowBound(Landroid/view/View;)V
                                return-void
                            """,
                        )
                    }
            }
        }

        markYouTubeMusicPatchIncluded(EXTENSION_CLASS)
    }

    // Stops the build without Morphe Patches' GmsCore support (see requireGmsCoreSupport).
    finalize {
        requireGmsCoreSupport()
    }
}
