// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.layout.hidegfycatpreviews

import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.insertOnEveryPath
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.parameterList
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.smali
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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
                    fillStandIn(
                        "$GFYCAT->isGfycat($STRING)Z",
                        locals = 0,
                        """
                            invoke-static { p0 }, ${isGfycat.smali()}
                            move-result p0
                            return p0
                        """,
                    ),
                    commentPreviewEdit(isGfycat),
                    postMediaEdit(isGfycat),
                    adapterTypeEdit(),
                ) + modelEdits()
            edits.forEach { it.apply() }
        }
    }

/** Skips the preview the app adds after a Gfycat link in comments and posts, loaded from its dead image server. */
private fun commentPreviewEdit(isGfycat: MethodReference): Edit {
    val method = LinkPreviewFingerprint(isGfycat).matchSingle().method
    val code = method.instructions
    // The last test before the preview: link.contains("tenor.com") turns it on. Then `if-eqz preview, :skip`.
    val tenor = code.indices.filter { code[it].string == "tenor.com" }.one("\"tenor.com\" literal in ${method.name}")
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
        code[it].opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" && reference.parameterList == "${STRING}Ljava/lang/Integer;"
    }
    if (!builds) throw PatchException("The preview decision in ${method.name} doesn't build a preview")

    // Every branch to the decision has to ask too.
    return method.insertOnEveryPath(
        decision,
        """
            invoke-static { v$link, v$preview }, $GFYCAT->showsPreview(${STRING}Z)Z
            move-result v$preview
        """,
    )
}

/**
 * Parses a Gfycat link post as a plain link (3), as the app parses any other link: with Reddit's own preview it gets
 * type 9 and shows that, without one it shows the link. As a video (4) it would show a dead poster or the link as its
 * image, and Enhanced autoplay would ask the image server for it.
 */
private fun postMediaEdit(isGfycat: MethodReference): Edit = PostMediaFingerprint(isGfycat).matchSingle().method.insert(
    0,
    // The JSON, then its type.
    """
        invoke-static/range { p0 .. p1 }, $GFYCAT->parsedType(Lorg/json/JSONObject;I)I
        move-result p1
    """,
)

/**
 * Corrects the holder the post list picks for a Gfycat post saved before the patch, which a refresh doesn't rewrite:
 * the extension reads the row's type in place of `cursor.getInt(column)`, with the call's own registers.
 */
private fun adapterTypeEdit(): Edit {
    val adapter = PostAdapterTypeFingerprint.matchSingle().method
    val code = adapter.instructions
    // index = cursor.getColumnIndex("sync_type"); type = cursor.getInt(index)
    val name = code.indices.filter { code[it].string == "sync_type" }.one("\"sync_type\" literal in ${adapter.name}")
    val column = (code.getOrNull(name + 2) as? OneRegisterInstruction)?.registerA
    val read = code.getOrNull(name + 3)
    if (code.getOrNull(name + 1)?.isCursorCall("getColumnIndex", (code[name] as OneRegisterInstruction).registerA) != true ||
        code[name + 2].opcode != Opcode.MOVE_RESULT || read?.isCursorCall("getInt", column) != true
    ) {
        throw PatchException("${adapter.name} doesn't read sync_type from its cursor as expected")
    }
    val cursor = (read as FiveRegisterInstruction).registerC
    return adapter.replace(name + 3, "invoke-static { v$cursor, v$column }, $GFYCAT->rowType(${CURSOR}I)I")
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

    val read = """
        iget v0, p0, ${syncType.smali()}
        iget-object v1, p0, ${rawUrl.smali()}
        iget-object v2, p0, ${previewUrl.smali()}
    """
    return listOf(
        typeGetter.replaceBody("$read\ninvoke-static { v0, v1, v2 }, $GFYCAT->type(I$STRING$STRING)I\nmove-result v0\nreturn v0", locals = 3),
        previewGetter.replaceBody(
            "$read\ninvoke-static { v0, v1, v2 }, $GFYCAT->preview(I$STRING$STRING)$STRING\nmove-result-object v0\nreturn-object v0",
            locals = 3,
        ),
    )
}

/** The field `toString` appends after the literal [label]: `const-string`, `append`, then the field's read. */
private fun MutableMethod.fieldAfter(
    label: String,
    model: ClassDef,
): FieldReference {
    val code = instructions
    val index = code.indices.filter { code[it].string == label }.one("\"$label\" literal in the post model's $name")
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

/** The one getter of [field], which only returns it. */
private fun Iterable<MutableMethod>.getter(field: FieldReference): MutableMethod {
    val getters = filter { method ->
        val code = method.instructions
        !method.hasFlags(AccessFlags.STATIC) && method.parameterTypes.isEmpty() && method.returnType == field.type &&
            code.size == 2 && code[0].opcode in setOf(Opcode.IGET, Opcode.IGET_OBJECT) &&
            code[0].getReference<FieldReference>().let { it?.name == field.name && it.definingClass == field.definingClass } &&
            code[1].opcode in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT)
    }
    return getters.one("getter of the post model's ${field.name}")
}

/** Whether the instruction is `cursor.name(argument)` on a `Cursor`. */
private fun Instruction.isCursorCall(
    name: String,
    argument: Int?,
) = opcode == Opcode.INVOKE_INTERFACE && getReference<MethodReference>()?.let { it.name == name && it.definingClass == CURSOR } == true &&
    (this as FiveRegisterInstruction).registerCount == 2 && registerD == argument
