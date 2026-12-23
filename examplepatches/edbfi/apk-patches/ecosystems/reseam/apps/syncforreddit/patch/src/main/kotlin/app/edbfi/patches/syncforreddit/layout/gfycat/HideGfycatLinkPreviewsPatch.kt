// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.layout.gfycat

import app.edbfi.extension.syncforreddit.gfycat.bindings.Gfycat
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.FieldTarget
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.fieldRef
import app.reseam.patch.dex.invokeRegisters
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.opcode
import app.reseam.patch.dex.regA
import app.reseam.patch.dex.regB
import app.reseam.patch.dex.ref
import app.reseam.patch.dex.stringValue
import app.reseam.patch.fieldTarget
import app.reseam.patch.method
import app.reseam.patch.methodTarget
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo
import app.reseam.patch.replace
import app.reseam.patch.types.Instruction
import app.reseam.patch.types.MethodRef

private const val STRING_BUILDER = "Ljava/lang/StringBuilder;"
private const val JSON_OBJECT = "Lorg/json/JSONObject;"
private const val CURSOR = "Landroid/database/Cursor;"

private val linkHost = method("Link host parser") {
    params(Type.String)
    returns(Type.String)
    flags(AccessFlags.STATIC)
    strings("www.")
    calls(MethodRef("Ljava/net/URI;", "create", "(Ljava/lang/String;)Ljava/net/URI;"))
    calls(MethodRef("Ljava/net/URI;", "getHost", "()Ljava/lang/String;"))
}

// Stock's own test for a Gfycat link, which sends it to the dead hosts: a host ending in gfycat.com, other than the
// site's four homepage forms.
private val isGfycatLink = method("Gfycat link classifier") {
    params(Type.String)
    returns(Type.Boolean)
    strings("gfycat.com", "http://gfycat.com/", "https://gfycat.com/")
    calls(linkHost)
}

private val redditPreview = method("Reddit post preview selection") {
    flags(AccessFlags.PRIVATE or AccessFlags.STATIC)
    strings("There was only one preview so lets use the source!", "url", "width", "height")
}

private val postMedia = method("Post media parser") {
    params(JSON_OBJECT, Type.Int, Type.Int, Type.Int)
    strings("https://thumbs.gfycat.com/", "-poster.jpg", "USING YOUTUBE")
    calls(isGfycatLink)
    calls(redditPreview)
}

private val postListType = method("Vertical post adapter item type") {
    params(Type.Int)
    returns(Type.Int)
    custom { !isStatic }
    strings("sync_type", "Unsupported type: ")
    calls(MethodRef(CURSOR, "moveToPosition", "(I)Z"))
    calls(MethodRef(CURSOR, "getInt", "(I)I"))
}

private val commentLink = method("Comment link renderer") {
    strings("tenor.com", ".jpeg", "Is user link: ")
    calls(isGfycatLink)
}

private val postDescription = method("Post model field labels") {
    name("toString")
    params()
    returns(Type.String)
    custom { !isStatic }
    strings("Post{id=", ", sync_type=", ", raw_url=", ", thumbnail=", ", preview_url=")
}

private fun Instruction.isAppend(type: String) =
    (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
        methodRef == MethodRef(STRING_BUILDER, "append", "($type)$STRING_BUILDER")

private fun postField(label: String, read: Opcode, type: String) = fieldTarget("Post $label field") {
    val model = postDescription.method
    val instructions = model.instructions
    val labels = instructions.indices.filter { instructions[it].stringValue == ", $label=" }
    check(labels.size == 1) { "Post $label field: expected one label, found ${labels.size}" }
    val index = labels.single()
    val expected = "Post $label field: expected contiguous label append, $read from this, and value append"
    check(index + 3 < instructions.size) { expected }
    val (labelLoad, labelAppend, fieldRead, valueAppend) = instructions.subList(index, index + 4)
    val labelRegister = labelLoad.regA
    val builderRegister = labelAppend.invokeRegisters?.firstOrNull()
    val field = fieldRead.fieldRef
    val valueRegister = fieldRead.regA
    val thisRegister = model.registersSize - model.insSize
    check(
        labelRegister != null && builderRegister != null && valueRegister != null &&
            (labelLoad.opcode == Opcode.CONST_STRING || labelLoad.opcode == Opcode.CONST_STRING_JUMBO) &&
            builderRegister != labelRegister && builderRegister != valueRegister && builderRegister != thisRegister &&
            labelAppend.isAppend(Type.String) && labelAppend.invokeRegisters == listOf(builderRegister, labelRegister) &&
            fieldRead.opcode == read && fieldRead.regB == thisRegister &&
            field != null && field.definingClass == model.owner && field.fieldType == type &&
            model.classDef.instanceFields.any { it.ref == field } &&
            valueAppend.isAppend(type) && valueAppend.invokeRegisters == listOf(builderRegister, valueRegister),
    ) { expected }
    field
}

private val rawUrl = postField("raw_url", Opcode.IGET_OBJECT, Type.String)
private val syncType = postField("sync_type", Opcode.IGET, Type.Int)
private val previewUrl = postField("preview_url", Opcode.IGET_OBJECT, Type.String)

private fun postGetter(label: String, read: Opcode, returnOpcode: Opcode, field: FieldTarget) =
    methodTarget("Post $label getter") {
        val ref = field.ref
        val matches = postDescription.method.classDef.methods.filter { method ->
            !method.isStatic && method.parameterTypes.isEmpty() && method.returnType == ref.fieldType &&
                method.instructions.let { instructions ->
                    instructions.size == 2 && instructions[0].opcode == read && instructions[0].fieldRef == ref &&
                        instructions[0].regB == method.registersSize - method.insSize &&
                        instructions[1].opcode == returnOpcode && instructions[1].regA == instructions[0].regA
                }
        }
        check(matches.size == 1) { "Post $label getter: expected one method, found ${matches.size}" }
        matches.single()
    }

private val postType = postGetter("sync_type", Opcode.IGET, Opcode.RETURN, syncType)
private val postPreview = postGetter("preview_url", Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT, previewUrl)

val hideGfycatLinkPreviews = patch(SyncPatchStrings.hideGfycatLinkPreviews) {
    description(SyncPatchStrings.hideGfycatLinkPreviewsDescription)
    compatibleWith(syncForReddit)

    execute {
        val commentPreviewBranch = commentLink.points {
            invokeVirtual { owner(Type.String); name("contains") }
            argument(1) { string("tenor.com") }
        }.single().captureArgumentAs("url", 0)
            .next {
                resultOf(Type.Boolean)
                then { opcode(Opcode.IF_EQZ) }
                then { opcode(Opcode.MOVE) }
                then { opcode(Opcode.IF_EQZ) }
            }
            .captureAs("showPreview", Type.Boolean)

        // Resolve all targets before editing.
        commentPreviewBranch.index
        postMedia.method

        // `cursor.getInt(cursor.getColumnIndex("sync_type"))`: the extension reads the row's type instead.
        val rowType = postListType.points("Vertical post adapter cursor type read") {
            invokeInterface { owner(CURSOR); name("getColumnIndex"); params(Type.String); returns(Type.Int) }
            argument(1) { string("sync_type") }
            then { resultOf(Type.Int) }
            then {
                invokeInterface { owner(CURSOR); name("getInt"); params(Type.Int); returns(Type.Int) }
                argument(1) { resultOf(Type.Int) }
            }
        }.single()
        rowType.index

        check(setOf(rawUrl.ref, syncType.ref, previewUrl.ref).size == 3) {
            "Post model labels must refer to distinct fields"
        }
        postType.method
        postPreview.method

        Gfycat.isGfycat.implement { returnValue(call(isGfycatLink, param(0))) }

        // Sync's plain link path keeps an independent Reddit preview as type 9, or shows the bare link as type 3.
        postMedia.before { param(1).assign(Gfycat.parsedType(param(0), param(1))) }
        commentPreviewBranch.before {
            capture("showPreview").assign(Gfycat.showsPreview(capture("url"), capture("showPreview")))
        }

        // The vertical adapter reads the saved type instead of calling the model getter.
        // Correct its choice of holder for posts Sync saved before the patch without rewriting them.
        rowType.redirectTo(Gfycat.rowType)
        // A post's model reads the same saved row: the card reads its type and preview from it, and cached comment
        // threads can supply it without going through the media parser.
        postType.replace {
            returnValue(Gfycat.type(thisObject.field(syncType), thisObject.field(rawUrl), thisObject.field(previewUrl)))
        }
        postPreview.replace {
            returnValue(Gfycat.preview(thisObject.field(syncType), thisObject.field(rawUrl), thisObject.field(previewUrl)))
        }
    }
}
