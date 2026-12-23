// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.layout.hidegfycatpreviews

import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GFYCAT = "$EXTENSION/Gfycat;"
private const val CURSOR = "Landroid/database/Cursor;"
private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val hideGfycatPreviewsPatch =
    patch(
        name = "Hide Gfycat link previews",
        description = "Hides the blank previews of Gfycat links in comments and posts. Gfycat shut down in 2023.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            // The app's own rule for a Gfycat link is what sends one to Gfycat's dead hosts, so it is the patch's rule.
            val isGfycat = IsGfycatFingerprint.matchSingle().originalMethod
            val edits =
                listOf(
                    extensionCheckEdit(isGfycat),
                    commentPreviewEdit(isGfycat),
                    postMediaEdit(isGfycat),
                    adapterTypeEdit(),
                ) + modelEdits()
            edits.forEach { it.apply() }
        }
    }

/** Makes the extension's check call the app's own. */
private fun extensionCheckEdit(isGfycat: MethodReference): Edit {
    val check = ExtensionIsGfycatFingerprint.matchSingle().method
    return Edit(1) {
        check.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, ${isGfycat.definingClass}->${isGfycat.name}($STRING)Z
                move-result v0
                return v0
            """,
        )
    }
}

/** Skips the preview the app adds after a Gfycat link in comments and posts, loaded from its dead image server. */
private fun commentPreviewEdit(isGfycat: MethodReference): Edit {
    val method = LinkPreviewFingerprint(isGfycat).matchSingle().method
    val code = method.instructions
    // The last test before the preview: link.contains("tenor.com") turns it on. Then `if-eqz preview, :skip`.
    val tenor = code.indices.singleOrNull { code[it].string == "tenor.com" }
        ?: throw PatchException("Expected one \"tenor.com\" literal in ${method.name}")
    val contains = code.getOrNull(tenor + 1)
    val containsReference = contains?.getReference<MethodReference>()
    if (contains?.opcode != Opcode.INVOKE_VIRTUAL || containsReference?.name != "contains" || containsReference.definingClass != STRING) {
        throw PatchException("The \"tenor.com\" literal isn't tested with String.contains in ${method.name}")
    }
    val link = (contains as FiveRegisterInstruction).registerC
    val tenorRead = code.getOrNull(tenor + 2)
    if (tenorRead?.opcode != Opcode.MOVE_RESULT) throw PatchException("The \"tenor.com\" test's result isn't read in ${method.name}")
    val tenorResult = (tenorRead as OneRegisterInstruction).registerA
    val decision = (tenor + 3 until code.size).firstOrNull {
        code[it].opcode == Opcode.IF_EQZ && (code[it] as OneRegisterInstruction).registerA != tenorResult
    } ?: throw PatchException("No preview decision follows the \"tenor.com\" test in ${method.name}")
    val preview = (code[decision] as OneRegisterInstruction).registerA
    // The preview: new nb.d(link, index), built right after the decision.
    val builds = (decision + 1 until minOf(decision + 9, code.size)).any {
        val reference = code[it].getReference<MethodReference>()
        code[it].opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
            reference.parameterTypes.map { type -> type.toString() } == listOf(STRING, "Ljava/lang/Integer;")
    }
    if (!builds) throw PatchException("The preview decision in ${method.name} doesn't build a preview")
    if (preview > 15 || link > 15) throw PatchException("The preview decision's registers are out of range in ${method.name}")

    // Every branch to the decision has to ask too.
    return Edit(1) {
        method.addInstructionsAtControlFlowLabel(
            decision,
            """
                invoke-static { v$link, v$preview }, $GFYCAT->showsPreview(${STRING}Z)Z
                move-result v$preview
            """,
        )
    }
}

/**
 * Parses a Gfycat link post as a plain link (3), as the app parses any other link: with Reddit's own preview it gets
 * type 9 and shows that, without one it shows the link. As a video (4) it would show a dead poster or the link as its
 * image, and Enhanced autoplay would ask the image server for it.
 */
private fun postMediaEdit(isGfycat: MethodReference): Edit {
    val media = PostMediaFingerprint(isGfycat).matchSingle().method
    // The JSON, then its type, in the first two of four parameter registers.
    if ((media.implementation?.registerCount ?: 0) !in 4..258) throw PatchException("${media.name} keeps its type out of reach of a result")
    return Edit(1) {
        media.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $GFYCAT->parsedType(Lorg/json/JSONObject;I)I
                move-result p1
            """,
        )
    }
}

/**
 * Corrects the holder the post list picks for a Gfycat post saved before the patch, which a refresh doesn't rewrite:
 * the extension reads the row's type in place of `cursor.getInt(column)`, with the call's own registers.
 */
private fun adapterTypeEdit(): Edit {
    val adapter = PostAdapterTypeFingerprint.matchSingle().method
    val code = adapter.instructions
    // index = cursor.getColumnIndex("sync_type"); type = cursor.getInt(index)
    val name = code.indices.singleOrNull { code[it].string == "sync_type" }
        ?: throw PatchException("Expected one \"sync_type\" literal in ${adapter.name}")
    val column = (code.getOrNull(name + 2) as? OneRegisterInstruction)?.registerA
    val read = code.getOrNull(name + 3)
    if (code.getOrNull(name + 1)?.isCursorCall("getColumnIndex", (code[name] as OneRegisterInstruction).registerA) != true ||
        code[name + 2].opcode != Opcode.MOVE_RESULT || read?.isCursorCall("getInt", column) != true
    ) {
        throw PatchException("${adapter.name} doesn't read sync_type from its cursor as expected")
    }
    val cursor = (read as FiveRegisterInstruction).registerC
    return Edit(1) { adapter.replaceInstruction(name + 3, "invoke-static { v$cursor, v$column }, $GFYCAT->rowType(${CURSOR}I)I") }
}

/**
 * Corrects the type and preview of the post model of a Gfycat post saved before the patch, which its card and cached
 * comment threads read. The runtime's `GfycatPreviews` holds the rules.
 */
private fun modelEdits(): List<Edit> {
    val description = PostModelFingerprint.matchSingle()
    val model = description.classDef
    val rawUrl = description.method.fieldAfter(", raw_url=", model)
    val syncType = description.method.fieldAfter(", sync_type=", model)
    val previewUrl = description.method.fieldAfter(", preview_url=", model)
    if (rawUrl.type != STRING || previewUrl.type != STRING || syncType.type != "I" || rawUrl.name == previewUrl.name) {
        throw PatchException("The post model's fields have unexpected types")
    }
    val typeGetter = model.methods.getter(syncType)
    val previewGetter = model.methods.getter(previewUrl)

    // Each getter is `iget v0, p0`, `return v0`. The hook goes between them, with p0 copied to v1 and v2 and v3 free.
    return listOf(
        typeGetter.afterRead(
            """
                iget-object v2, v1, ${rawUrl.smali()}
                iget-object v3, v1, ${previewUrl.smali()}
                invoke-static { v0, v2, v3 }, $GFYCAT->type(I$STRING$STRING)I
                move-result v0
            """,
        ),
        previewGetter.afterRead(
            """
                iget v2, v1, ${syncType.smali()}
                iget-object v3, v1, ${rawUrl.smali()}
                invoke-static { v2, v3, v0 }, $GFYCAT->preview(I$STRING$STRING)$STRING
                move-result-object v0
            """,
        ),
    )
}

private fun FieldReference.smali() = "$definingClass->$name:$type"

/** Adds [smali] after a getter's read, with two more registers. */
private fun MutableMethod.afterRead(smali: String) = Edit(1) {
    val (wider, read) = addFreeRegisters(2)
    wider.addInstructions(read + 1, smali)
}

/** The field `toString` appends after the literal [label]: `const-string`, `append`, then the field's read. */
private fun MutableMethod.fieldAfter(
    label: String,
    model: ClassDef,
): FieldReference {
    val code = instructions
    val index = code.indices.singleOrNull { code[it].string == label }
        ?: throw PatchException("Expected one \"$label\" literal in the post model's $name")
    val append = code.getOrNull(index + 1)?.getReference<MethodReference>()
    val read = code.getOrNull(index + 2)
    val field = read?.getReference<FieldReference>()
    if (append?.name != "append" || field == null || field.definingClass != model.type ||
        read.opcode !in setOf(Opcode.IGET, Opcode.IGET_OBJECT) || model.fields.none { it.name == field.name && it.type == field.type }
    ) {
        throw PatchException("The post model's $name doesn't read a field after \"$label\"")
    }
    return field
}

/** The one getter of [field]: it reads the field from `this`, v1, into v0 and returns it. */
private fun Iterable<MutableMethod>.getter(field: FieldReference): MutableMethod {
    val getters = filter { method ->
        val code = method.instructions
        !method.hasFlags(AccessFlags.STATIC) && method.parameterTypes.isEmpty() && method.returnType == field.type &&
            method.implementation?.registerCount == 2 && code.size == 2 &&
            code[0].opcode in setOf(Opcode.IGET, Opcode.IGET_OBJECT) && (code[0] as TwoRegisterInstruction).registerA == 0 &&
            code[0].getReference<FieldReference>().let { it?.name == field.name && it.definingClass == field.definingClass } &&
            code[1].opcode in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT)
    }
    return getters.singleOrNull() ?: throw PatchException("Expected one getter of the post model's ${field.name}, found ${getters.size}")
}

/** Whether the instruction is `cursor.name(argument)` on a `Cursor`. */
private fun Instruction.isCursorCall(
    name: String,
    argument: Int?,
) = opcode == Opcode.INVOKE_INTERFACE && getReference<MethodReference>()?.let { it.name == name && it.definingClass == CURSOR } == true &&
    (this as FiveRegisterInstruction).registerCount == 2 && registerD == argument
