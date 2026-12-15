/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The Instant-item finder and hook from HushGram's Save Instants patch.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.classesLoadingString
import com.android.tools.smali.dexlib2.iface.Method

internal const val SAVE_INSTANTS_PATCH = "Save Instants"
internal const val SAVE_INSTANTS_HOOK =
    "$EXTENSION_PACKAGE/InstantsVault;->noteMedia(Ljava/lang/Object;)V"

/** Finds the Instant data class by its media constructor and the view modes used in its hash. */
internal fun BytecodePatchContext.findInstantItemType(media: String): String {
    fun candidates(mode: String) = classesLoadingString(mode).filter { candidate ->
        candidate.fields.any { it.type == media } && candidate.methods.any { it.isInstantConstructor(media) } &&
            candidate.methods.any { it.name == "hashCode" && it.parameterTypes.isEmpty() && it.returnType == "I" }
    }
    val replayable = candidates("REPLAYABLE").mapTo(HashSet()) { it.type }
    val matches = candidates("ONCE").filter { it.type in replayable }.ifEmpty { candidates("NUX_VIDEO") }

    return matches.singleOrNull()?.type
        ?: throw PatchException("$SAVE_INSTANTS_PATCH: expected one Instant item class, found ${matches.size}")
}

private fun Method.isInstantConstructor(media: String) =
    name == "<init>" && parameterTypes.firstOrNull()?.toString() == media && implementation != null

/** Prepares the hook that hands the Instant constructor's first argument to the extension. */
internal fun BytecodePatchContext.instantItemHook(itemType: String, media: String): () -> Unit {
    val constructors = mutableClassDefBy(itemType).methods.filter { it.isInstantConstructor(media) }
    if (constructors.size != 1) {
        throw PatchException(
            "$SAVE_INSTANTS_PATCH: expected one $itemType constructor taking $media first, found ${constructors.size}",
        )
    }

    val constructor = constructors.single()
    return { constructor.addInstruction(0, "invoke-static/range { p1 .. p1 }, $SAVE_INSTANTS_HOOK") }
}
