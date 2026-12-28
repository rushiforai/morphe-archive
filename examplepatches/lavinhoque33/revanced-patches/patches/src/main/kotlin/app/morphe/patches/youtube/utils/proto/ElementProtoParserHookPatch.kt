/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to Morphe contributions.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.patches.youtube.utils.proto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.cloneMutable
import app.morphe.util.findMutableClassOrThrow
import com.android.tools.smali.dexlib2.AccessFlags

private var elementprotoParserInsertIndexStep = 2
private var elementprotoParserInsertIndex = elementprotoParserInsertIndexStep
private lateinit var elementProtoParserMethod: MutableMethod

val elementProtoParserHookPatch = bytecodePatch(
    description = "Hook to modify the proto message class, which can only be accessed through reflection.",
) {
    dependsOn(
        sharedExtensionPatch,
        fixProtoLibraryPatch,
        versionCheckPatch,
    )

    execute {
        elementprotoParserInsertIndex = elementprotoParserInsertIndexStep
        val protoStuffClassDef = protoStuffReflectionFingerprint.match().classDef

        newElementProtoParserFingerprint.match(protoStuffClassDef).let { match ->
            match.method.apply {
                val helperMethod = cloneMutable(name = "patch_parseNewElement")

                match.classDef.methods.add(helperMethod)

                addInstructions(
                    0,
                    """
                        invoke-static { p0 }, $helperMethod
                        move-result-object p0
                        return-object p0
                    """
                )

                elementProtoParserMethod = this
            }
        }
    }

    finalize {
        if (is_21_49_or_greater) {
            // RenderNext never calls the Litho component filter. Filter its root after the element edits.
            val filter = "Lapp/morphe/extension/shared/patches/components/LithoFilterPatch;"
            hookElement("$filter->filterRenderNextRoot([B)[B")
        }
    }
}

/**
 * The static method of the class of the element hook that reads the element of a message and passes it through
 * the hook, such as `ajbv.b(Lasas;)[B` of YouTube 20.05. It is called with the message that holds the element.
 *
 * @return The method, or null if the class has none or more than one.
 */
context(_: BytecodePatchContext)
internal fun elementProtoParserMessageMethod(): MutableMethod? {
    val hookedMethod = elementProtoParserMethod

    return findMutableClassOrThrow(hookedMethod.definingClass).methods.singleOrNull { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "[B" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0] != hookedMethod.parameterTypes[0] &&
                !method.name.startsWith("patch_")
    }
}

fun hookElement(methodDescriptor: String, first: Boolean = false) {
    elementProtoParserMethod.addInstructions(
        if (first) elementprotoParserInsertIndexStep else elementprotoParserInsertIndex,
        """
            invoke-static { p0 }, $methodDescriptor
            move-result-object p0
        """
    )

    elementprotoParserInsertIndex += elementprotoParserInsertIndexStep
}
