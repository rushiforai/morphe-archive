/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The Instant-item finder and hook from the Save Instants patch, moved out of HushGram's fork
 * unchanged apart from the patch name.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.classesLoadingString
import app.morphe.patches.instagram.misc.extension.requireLocals
import com.android.tools.smali.dexlib2.iface.ClassDef

internal const val SAVE_INSTANTS_PATCH = "Save Instants"
internal const val SAVE_INSTANTS_HOOK =
    "$EXTENSION_PACKAGE/InstantsVault;->noteMedia(Ljava/lang/Object;)V"

/** Finds Instagram's per-Instant item class by the view modes shared with Piko's original fingerprint. */
internal fun BytecodePatchContext.findInstantItemType(): String {
    val candidates = HashSet<ClassDef>()
    for (marker in listOf("NUX_VIDEO", "ONCE", "PERMANENT", "REPLAYABLE")) {
        val holders = classesLoadingString(marker).map { it.type }
        if (candidates.isEmpty()) candidates.addAll(holders.mapNotNull { classDefByOrNull(it) })
        else candidates.retainAll { it.type in holders }
    }

    var matches = candidates.filter { classDef ->
        classDef.methods.any { method ->
            method.name == "hashCode" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "I"
        }
    }.map { it.type }

    if (matches.isEmpty()) {
        matches = classesLoadingString("NUX_VIDEO").map { it.type }.filter { type ->
            classDefByOrNull(type)?.fields?.any { field ->
                field.type == MEDIA
            } == true
        }.filter { type ->
            classDefByOrNull(type)?.methods?.any { method ->
                method.name == "hashCode" && method.parameterTypes.isEmpty() && method.returnType == "I"
            } == true
        }
    }

    return matches.singleOrNull()
        ?: throw PatchException("$SAVE_INSTANTS_PATCH: expected one Instant item class, found ${matches.size}")
}

/** Hooks the Instant item's constructor, handing its first Media argument to the extension. */
internal fun BytecodePatchContext.hookInstantItem(itemType: String) {
    val constructors = mutableClassDefBy(itemType).methods.filter {
        it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == MEDIA
    }
    if (constructors.size != 1) {
        throw PatchException(
            "$SAVE_INSTANTS_PATCH: expected one $itemType constructor taking $MEDIA first, found ${constructors.size}",
        )
    }

    val constructor = constructors.single()
    constructor.requireLocals(SAVE_INSTANTS_PATCH, 2)
    constructor.addInstruction(0, "invoke-static/range { p1 .. p1 }, $SAVE_INSTANTS_HOOK")
}