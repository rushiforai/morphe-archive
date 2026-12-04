// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.layout.hidegfycatpreviews

import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CURSOR = "Landroid/database/Cursor;"
private const val IS_EMPTY = "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z"

@Suppress("unused")
val hideGfycatPreviewsPatch =
    patch(
        name = "Hide Gfycat link previews",
        description = "Hides the blank previews of Gfycat links in comments and posts. Gfycat shut down in 2023.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)

        execute {
            // The app's own rule for a Gfycat link is what sends one to Gfycat's dead hosts, so it is the patch's rule.
            val isGfycatMethod = IsGfycatFingerprint.matchSingle().originalMethod
            val isGfycat = "${isGfycatMethod.definingClass}->${isGfycatMethod.name}(Ljava/lang/String;)Z"
            val edits =
                listOf(
                    commentPreviewEdit(isGfycatMethod, isGfycat),
                    postMediaEdit(isGfycatMethod, isGfycat),
                    adapterTypeEdit(isGfycat),
                ) + modelEdits(isGfycat)
            edits.forEach { it.apply() }
        }
    }

/** Skips the preview the app adds after a Gfycat link in comments and posts, loaded from its dead image server. */
private fun commentPreviewEdit(
    isGfycatMethod: MethodReference,
    isGfycat: String,
): Edit {
    val method = LinkPreviewFingerprint(isGfycatMethod).matchSingle().method
    val code = method.instructions
    // The last test before the preview: link.contains("tenor.com") turns it on. Then `if-eqz preview, :skip`.
    val tenor = code.indices.singleOrNull { code[it].string == "tenor.com" }
        ?: throw PatchException("Expected one \"tenor.com\" literal in ${method.name}")
    val contains = code.getOrNull(tenor + 1)
    val containsReference = contains?.getReference<MethodReference>()
    if (contains?.opcode != Opcode.INVOKE_VIRTUAL || containsReference?.name != "contains" || containsReference.definingClass != "Ljava/lang/String;") {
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
    val skip = (code[decision] as BuilderOffsetInstruction).target.location.instruction
        ?: throw PatchException("The preview decision in ${method.name} has no target")
    val next = decision + 1
    // The preview: new nb.d(link, index), built right after the decision.
    val builds = (next until minOf(next + 8, code.size)).any {
        val reference = code[it].getReference<MethodReference>()
        code[it].opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
            reference.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/Integer;")
    }
    if (!builds) throw PatchException("The preview decision in ${method.name} doesn't build a preview")
    if (code[next].location.labels.isNotEmpty()) throw PatchException("A branch lands after the preview decision in ${method.name}")
    if (preview > 255 || link > 15) throw PatchException("The preview decision's registers are out of range in ${method.name}")

    // A Gfycat link's preview can only fail: skip it, leaving the decision false as the app would.
    return Edit(1) {
        method.addInstructionsWithLabels(
            next,
            """
                invoke-static { v$link }, $isGfycat
                move-result v$preview
                xor-int/lit8 v$preview, v$preview, 0x1
                if-eqz v$preview, :no_preview
            """,
            ExternalLabel("no_preview", skip),
        )
    }
}

/**
 * Parses a Gfycat link post as a plain link (3), as the app parses any other link: with Reddit's own preview it gets
 * type 9 and shows that, without one it shows the link. As a video (4) it would show a dead poster or the link as its
 * image, and Enhanced autoplay would ask the image server for it.
 */
private fun postMediaEdit(
    isGfycatMethod: MethodReference,
    isGfycat: String,
): Edit {
    val media = PostMediaFingerprint(isGfycatMethod).matchSingle().method
    val code = media.instructions
    // The JSON, then its type: p1, a register above v15 once the method has 16 locals.
    val registers = media.implementation?.registerCount ?: 0
    if (registers - 4 < 2 || registers - 3 > 255) throw PatchException("${media.name} has no room for the type check")
    // The method starts by copying the JSON into v0 and the type into v1, so both are free before that.
    val (first, second) = code.take(2).also { if (it.size < 2) throw PatchException("${media.name} has no code") }
    if (first.opcode != Opcode.MOVE_OBJECT_FROM16 || (first as TwoRegisterInstruction).registerA != 0 ||
        first.registerB != registers - 4 ||
        second.opcode != Opcode.MOVE_FROM16 || (second as TwoRegisterInstruction).registerA != 1 ||
        second.registerB != registers - 3
    ) {
        throw PatchException("${media.name} doesn't start by copying its parameters into v0 and v1")
    }
    if (first.location.labels.isNotEmpty()) throw PatchException("${media.name} starts at a label")

    // The raw "url", as Reddit sent it: the app decodes entities and strips direction marks before its own check, which
    // can't move a link's host.
    return Edit(1) {
        media.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                const-string v1, "url"
                invoke-virtual { v0, v1 }, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                invoke-static { v0 }, $isGfycat
                move-result v0
                if-eqz v0, :parse
                const/4 v0, 0x3
                move/from16 p1, v0
            """,
            ExternalLabel("parse", first),
        )
    }
}

/**
 * Corrects the holder the post list picks for a Gfycat post saved before the patch, which a refresh doesn't rewrite:
 * type 9 when its saved preview is an independent one, else 3.
 */
private fun adapterTypeEdit(isGfycat: String): Edit {
    val adapter = PostAdapterTypeFingerprint.matchSingle().method
    val code = adapter.instructions
    // cursor = getCursor(); column = "sync_type"; index = cursor.getColumnIndex(column); type = getCursor().getInt(index)
    val name = code.indices.singleOrNull { code[it].string == "sync_type" }
        ?: throw PatchException("Expected one \"sync_type\" literal in ${adapter.name}")
    val read = (name - 2..name + 4).map { code.getOrNull(it) ?: throw PatchException("${adapter.name} reads sync_type at its edge") }
    val (getCursor, cursorRead, column, getIndex, indexRead) = read
    val (getType, typeRead) = read.drop(5)
    val cursorGetter = getCursor.getReference<MethodReference>()
    val self = adapter.implementation!!.registerCount - 2
    val cursor = (cursorRead as? OneRegisterInstruction)?.registerA
    val scratch = (column as OneRegisterInstruction).registerA
    val type = (typeRead as? OneRegisterInstruction)?.registerA
    if (getCursor.opcode != Opcode.INVOKE_VIRTUAL || (getCursor as FiveRegisterInstruction).registerCount != 1 ||
        getCursor.registerC != self || cursorGetter?.definingClass != adapter.definingClass || cursorGetter.returnType != CURSOR ||
        cursorGetter.parameterTypes.isNotEmpty() || cursorRead.opcode != Opcode.MOVE_RESULT_OBJECT ||
        !getIndex.isCursorCall("getColumnIndex", cursor, scratch) || indexRead.opcode != Opcode.MOVE_RESULT ||
        getType.opcode != Opcode.INVOKE_INTERFACE || getType.getReference<MethodReference>()?.name != "getInt" ||
        typeRead.opcode != Opcode.MOVE_RESULT || type == null || cursor == null
    ) {
        throw PatchException("${adapter.name} doesn't read sync_type from its cursor as expected")
    }
    if (setOf(type, cursor, scratch, self).size != 4 || listOf(type, cursor, scratch, self).any { it > 15 }) {
        throw PatchException("${adapter.name} has no free low registers for the type check")
    }
    // The hook goes after the type is read and uses the cursor's and the column name's registers. The check below only
    // shows that the next instruction naming each of them, in order, writes it: true of Sync 23033, not a flow proof.
    val after = name + 5
    val resume = code.getOrNull(after) ?: throw PatchException("${adapter.name} ends after reading sync_type")
    if (resume.location.labels.isNotEmpty()) throw PatchException("A branch lands after ${adapter.name} reads sync_type")
    for (register in listOf(cursor, scratch)) {
        val use = code.drop(after).firstOrNull { register in it.registers() }
        if (use != null && !use.writes(register)) throw PatchException("${adapter.name} reads v$register after sync_type")
    }
    val getter = "${cursorGetter.definingClass}->${cursorGetter.name}()$CURSOR"

    return Edit(1) {
        adapter.addInstructionsWithLabels(
            after,
            """
                const/4 v$cursor, 0x4
                if-eq v$type, v$cursor, :check
                const/16 v$cursor, 0x9
                if-ne v$type, v$cursor, :done
                :check
                invoke-virtual { p0 }, $getter
                move-result-object v$cursor
                const-string v$scratch, "raw_url"
                invoke-interface { v$cursor, v$scratch }, $CURSOR->getColumnIndex(Ljava/lang/String;)I
                move-result v$scratch
                if-ltz v$scratch, :done
                invoke-interface { v$cursor, v$scratch }, $CURSOR->getString(I)Ljava/lang/String;
                move-result-object v$scratch
                invoke-static { v$scratch }, $isGfycat
                move-result v$scratch
                if-eqz v$scratch, :done
                const/4 v$type, 0x3
                const-string v$scratch, "preview_url"
                invoke-interface { v$cursor, v$scratch }, $CURSOR->getColumnIndex(Ljava/lang/String;)I
                move-result v$scratch
                if-ltz v$scratch, :done
                invoke-interface { v$cursor, v$scratch }, $CURSOR->getString(I)Ljava/lang/String;
                move-result-object v$cursor
                invoke-static { v$cursor }, $IS_EMPTY
                move-result v$scratch
                if-nez v$scratch, :done
                invoke-static { v$cursor }, $isGfycat
                move-result v$scratch
                if-nez v$scratch, :done
                const/16 v$type, 0x9
            """,
            ExternalLabel("done", resume),
        )
    }
}

/**
 * Corrects the post model of a Gfycat post saved before the patch, which its card and cached comment threads read: its
 * type as in [adapterTypeEdit], and no preview where the saved one is the link itself or the app's thumbs.gfycat.com
 * poster.
 */
private fun modelEdits(isGfycat: String): List<Edit> {
    val description = PostModelFingerprint.matchSingle()
    val model = description.classDef
    val rawUrl = description.method.fieldAfter(", raw_url=", model)
    val syncType = description.method.fieldAfter(", sync_type=", model)
    val previewUrl = description.method.fieldAfter(", preview_url=", model)
    if (rawUrl.type != "Ljava/lang/String;" || previewUrl.type != "Ljava/lang/String;" || syncType.type != "I" ||
        rawUrl.name == previewUrl.name
    ) {
        throw PatchException("The post model's fields have unexpected types")
    }
    val typeGetter = model.methods.getter(syncType)
    val previewGetter = model.methods.getter(previewUrl)
    val raw = "${rawUrl.definingClass}->${rawUrl.name}:${rawUrl.type}"
    val preview = "${previewUrl.definingClass}->${previewUrl.name}:${previewUrl.type}"

    return listOf(
        Edit(1) {
            typeGetter.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $raw
                    invoke-static { v0 }, $isGfycat
                    move-result v0
                    if-eqz v0, :stock
                    iget-object v0, p0, $preview
                    invoke-static { v0 }, $IS_EMPTY
                    move-result v0
                    if-nez v0, :plain
                    iget-object v0, p0, $preview
                    invoke-static { v0 }, $isGfycat
                    move-result v0
                    if-nez v0, :plain
                    const/16 v0, 0x9
                    return v0
                    :plain
                    const/4 v0, 0x3
                    return v0
                """,
                ExternalLabel("stock", typeGetter.instructions.first()),
            )
        },
        Edit(1) {
            previewGetter.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $raw
                    invoke-static { v0 }, $isGfycat
                    move-result v0
                    if-eqz v0, :stock
                    iget-object v0, p0, $preview
                    invoke-static { v0 }, $isGfycat
                    move-result v0
                    if-eqz v0, :stock
                    const/4 v0, 0x0
                    return-object v0
                """,
                ExternalLabel("stock", previewGetter.instructions.first()),
            )
        },
    )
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

/** The one getter of [field]: `iget` it from `this`, return it, with a local to spare and `this` below v16. */
private fun Iterable<MutableMethod>.getter(field: FieldReference): MutableMethod {
    val getters = filter { method ->
        val code = method.instructions
        val registers = method.implementation?.registerCount ?: 0
        !method.hasFlags(AccessFlags.STATIC) && method.parameterTypes.isEmpty() && method.returnType == field.type &&
            code.size == 2 && code[0].opcode in setOf(Opcode.IGET, Opcode.IGET_OBJECT) &&
            code[0].getReference<FieldReference>().let { it?.name == field.name && it.definingClass == field.definingClass } &&
            (code[0] as TwoRegisterInstruction).registerB == registers - 1 && registers in 2..16 &&
            code[1].opcode in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT) &&
            (code[1] as OneRegisterInstruction).registerA == (code[0] as TwoRegisterInstruction).registerA &&
            code[0].location.labels.isEmpty()
    }
    return getters.singleOrNull() ?: throw PatchException("Expected one getter of the post model's ${field.name}, found ${getters.size}")
}

/** Whether the instruction is `cursor.name(argument)` on a `Cursor`. */
private fun Instruction.isCursorCall(
    name: String,
    cursor: Int?,
    argument: Int,
) = opcode == Opcode.INVOKE_INTERFACE && getReference<MethodReference>()?.let { it.name == name && it.definingClass == CURSOR } == true &&
    (this as FiveRegisterInstruction).registerCount == 2 && registerC == cursor && registerD == argument

/** The registers the instruction names. */
private fun Instruction.registers(): Set<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).toSet()
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toSet()
    is ThreeRegisterInstruction -> setOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> setOf(registerA, registerB)
    is OneRegisterInstruction -> setOf(registerA)
    else -> emptySet()
}

/** Whether the instruction only writes [register]: a constant or a result put there. */
private fun Instruction.writes(register: Int) = this is OneRegisterInstruction && registerA == register &&
    opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
