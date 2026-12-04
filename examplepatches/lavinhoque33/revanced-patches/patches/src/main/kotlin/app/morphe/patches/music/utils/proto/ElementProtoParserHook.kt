/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-02.
 */

package app.morphe.patches.music.utils.proto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.cloneMutable

private const val INSERT_INDEX_STEP = 2

private var insertIndex = INSERT_INDEX_STEP
private var elementProtoParserMethod: MutableMethod? = null

/** The patching run the parser was hooked in, so a later run in the same process hooks its own app again. */
private var hookedContext: BytecodePatchContext? = null

/**
 * Hooks the parser of the proto elements of the app, so extension code can read and change the
 * bytes of an element before the app builds it. The class is only reachable through reflection,
 * so [app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch] has to be a dependency of
 * the patch that calls this.
 *
 * @return Whether the parser was found. A patch that needs the hook warns when it was not, since
 *         an app version without it must still finish patching.
 */
internal fun BytecodePatchContext.hookElementProtoParser(): Boolean {
    if (hookedContext === this) {
        return elementProtoParserMethod != null
    }
    hookedContext = this
    elementProtoParserMethod = null

    val parserMatch = runCatching {
        val protoStuffClassDef = ProtoStuffReflectionFingerprint.match().classDef
        NewElementProtoParserFingerprint.match(protoStuffClassDef)
    }.getOrNull() ?: return false

    parserMatch.method.apply {
        // The method has too few registers to call the extension, so its code moves to a copy
        // and the original calls the copy with the hooks placed in front of it.
        val helperMethod = cloneMutable(name = "patch_parseNewElement")

        parserMatch.classDef.methods.add(helperMethod)

        addInstructions(
            0,
            """
                invoke-static { p0 }, $helperMethod
                move-result-object p0
                return-object p0
            """
        )

        insertIndex = INSERT_INDEX_STEP
        elementProtoParserMethod = this
    }

    return true
}

/**
 * Calls the extension method with the bytes of every element, and uses the bytes it returns.
 * [hookElementProtoParser] has to have returned true.
 *
 * @param methodDescriptor Extension method with the signature `byte[] method(byte[])`.
 */
internal fun hookElement(methodDescriptor: String) {
    elementProtoParserMethod!!.addInstructions(
        insertIndex,
        """
            invoke-static { p0 }, $methodDescriptor
            move-result-object p0
        """
    )

    insertIndex += INSERT_INDEX_STEP
}
