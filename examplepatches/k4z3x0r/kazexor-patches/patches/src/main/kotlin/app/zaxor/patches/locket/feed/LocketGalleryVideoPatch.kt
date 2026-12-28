/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_FEED_GOLD
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import app.zaxor.patches.shared.isParamIntactBefore
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GALLERY = "Lapp/zaxor/extension/locket/LocketGalleryVideo;"
private const val FILE = "Ljava/io/File;"

private fun Method.body() = implementation?.instructions?.toList().orEmpty()

private fun Method.strings() = body().mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}

private fun Method.calls() = body().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

/** The one host method matching [match], as a mutable method. */
private fun BytecodePatchContext.hostMethod(what: String, match: (Method) -> Boolean): MutableMethod {
    val found = mutableListOf<Method>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lapp/zaxor/")) found += cls.methods.filter(match)
    }
    check(found.size == 1) { "Expected one Locket $what, found ${found.size}" }
    val target = found.single()
    return mutableClassDefBy(target.definingClass).methods.single {
        it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == target.returnType
    }
}

/** Singletons of their own class stored straight into a new request, in the order they are assigned. */
private fun Method.requestTypes(): List<FieldReference> = body().zipWithNext().mapNotNull { (load, store) ->
    val singleton = (load as? ReferenceInstruction)?.reference as? FieldReference
    val field = (store as? ReferenceInstruction)?.reference as? FieldReference
    singleton.takeIf {
        load.opcode == Opcode.SGET_OBJECT && store.opcode == Opcode.IPUT_OBJECT &&
            it != null && it.type == it.definingClass && field?.definingClass == returnType
    }
}

/** A request builder narrows one new object from images-and-video to images only. */
private fun Method.isPickRequestBuilder() = parameterTypes.isEmpty() &&
    AccessFlags.STATIC.isSet(accessFlags) && requestTypes().map { it.type }.distinct().size == 2 &&
    body().any { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == returnType }

internal fun MutableMethod.reportPickTypes(processor: String) {
    val body = instructions.toList()
    // The builder assigns images-and-video first, then narrows the request to images only.
    val types = requestTypes()
    check(types.map { it.type }.distinct().size == 2) { "Unexpected Locket pick request types" }
    val end = body.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    val result = (body[end] as OneRegisterInstruction).registerA
    val free = if (result == 0) 1 else 0
    val name = processor.removePrefix("L").removeSuffix(";").replace('/', '.')
    addInstructions(
        end,
        """
            sget-object v$free, ${types.first().definingClass}->${types.first().name}:${types.first().type}
            invoke-static {v$free}, $GALLERY->videoType(Ljava/lang/Object;)V
            const-string v$free, "$name"
            invoke-static {v$free}, $GALLERY->processorClass(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/** Hooks the camera screen's use of [builder], right after the request exists. */
internal fun MutableMethod.widenPickRequest(builder: MethodReference) {
    val call = instructions.indexOfFirst {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == builder.definingClass && ref.name == builder.name &&
            ref.returnType == builder.returnType && ref.parameterTypes.isEmpty()
    }
    check(call >= 0 && instructions.elementAt(call + 1).opcode == Opcode.MOVE_RESULT_OBJECT) {
        "Unexpected Locket camera pick code"
    }
    val register = (instructions.elementAt(call + 1) as OneRegisterInstruction).registerA
    check(isParamIntactBefore(0, call)) { "The Locket camera coroutine is out of reach" }
    addInstructions(
        call + 2,
        """
            invoke-static/range {p0 .. p0}, $GALLERY->cameraScope(Ljava/lang/Object;)V
            invoke-static/range {v$register .. v$register}, $GALLERY->allowVideo(Ljava/lang/Object;)V
        """.trimIndent(),
    )
}

/** The library import copies the picked stream; ours answers a video with its poster frame. */
internal fun MutableMethod.redirectImportStream() {
    val body = instructions.toList()
    val marker = body.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "library.pending"
    }
    val open = (marker + 1..body.lastIndex).firstOrNull {
        val ref = (body[it] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Landroid/content/ContentResolver;" && ref.name == "openInputStream"
    }
    check(marker >= 0 && open != null && body[open].opcode == Opcode.INVOKE_VIRTUAL) { "Unexpected Locket import code" }
    val call = body[open] as FiveRegisterInstruction
    replaceInstruction(
        open,
        "invoke-static {v${call.registerC}, v${call.registerD}}, $GALLERY->openPicked(" +
            "Landroid/content/ContentResolver;Landroid/net/Uri;)Ljava/io/InputStream;",
    )
}

@Suppress("unused")
val locketGalleryVideoPatch = bytecodePatch(
    name = "Locket Gallery Video Upload",
    description = "Send a library video or Motion Photo as a Locket video of up to 10 seconds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        val encoder = hostMethod("video encoder") { method ->
            val types = method.parameterTypes.map { it.toString() }
            types.size == 6 && types.subList(0, 5) == listOf(FILE, FILE, FILE, "I", "Z") &&
                method.returnType == "Ljava/lang/Object;"
        }
        // The extension creates one of these to receive the encoder's result.
        val continuation = mutableClassDefBy(encoder.parameterTypes.last().toString())
        continuation.setAccessFlags(continuation.accessFlags and AccessFlags.ABSTRACT.value.inv())

        val builder = hostMethod("pick request builder") { it.isPickRequestBuilder() }
        builder.reportPickTypes(encoder.definingClass)

        val commit = hostMethod("draft commit") {
            it.parameterTypes.size == 2 && it.strings().containsAll(listOf("capture.pending.jpg", "manifest.pending"))
        }
        commit.addInstructions(0, "invoke-static/range {p1 .. p1}, $GALLERY->beforeCommit(Ljava/lang/Object;)V")

        hostMethod("library import") { "library.pending" in it.strings() }.redirectImportStream()

        var cameraModel: String? = null
        classDefForEach { cls ->
            cls.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.size == 5 &&
                    it.parameterTypes.first().toString() == commit.definingClass
            }?.let {
                check(cameraModel == null) { "Several Locket camera models" }
                cameraModel = cls.type
            }
        }
        val model = checkNotNull(cameraModel) { "Missing Locket camera model" }
        val constructor = mutableClassDefBy(model).methods.single {
            it.name == "<init>" && it.parameterTypes.size == 5
        }
        constructor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.asReversed().forEach {
                check(constructor.isParamIntactBefore(0, it)) { "The Locket camera model is out of reach" }
                constructor.addInstructions(it, "invoke-static/range {p0 .. p0}, $GALLERY->cameraModel(Ljava/lang/Object;)V")
            }

        hostMethod("camera library launch") { method ->
            method.calls().any {
                it.definingClass == builder.definingClass && it.name == builder.name &&
                    it.returnType == builder.returnType && it.parameterTypes.isEmpty()
            } && method.body().any {
                val ref = (it as? ReferenceInstruction)?.reference
                (ref as? FieldReference)?.definingClass == model || (ref as? MethodReference)?.definingClass == model
            }
        }.widenPickRequest(builder)

        markLocketFeatureApplied(LocketFeatureId.GALLERY_VIDEO)
    }
}
