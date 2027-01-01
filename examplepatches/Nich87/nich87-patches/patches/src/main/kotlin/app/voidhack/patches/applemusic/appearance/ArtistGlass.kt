package app.voidhack.patches.applemusic.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.resource.ResourceType.DRAWABLE
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private class ArtistActions(parameters: List<String>) : Fingerprint(
    parameters = parameters,
    returnType = "V",
    filters = listOf(
        resourceLiteral(DRAWABLE, "artist_headerbutton_info"),
        resourceLiteral(DRAWABLE, "artist_headerbutton_play"),
    ),
)

private object ArtistPage : Fingerprint(
    name = "invoke",
    strings = listOf("canvas"),
    filters = listOf(methodCall(name = "getArtworkBGColor")),
)

private object ArtistBackground : Fingerprint(strings = listOf("concert_details_background"))

internal fun BytecodePatchContext.patchArtistActions() {
    val tablet = ArtistActions(listOf("J", "L", "L", "I")).method
    val phone = ArtistActions(listOf("L", "L", "Z", "J", "L", "L", "L", "Z", "Z", "L", "I")).method
    val model = classDefBy(tablet.parameterTypes[1].toString())
    val composer = tablet.parameterTypes[2].toString()
    val haze = phone.parameterTypes[1].toString()
    check(phone.parameterTypes[9] == composer && tablet.implementation!!.registerCount >= 17)
    val fields = model.methods.single { it.name == "<init>" && it.parameterTypes.size == 15 }
        .implementation!!.instructions.filter { it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }.toList()
    val clicks = fields.filter { it.type == phone.parameterTypes[4] }
    val flags = fields.filter { it.type == "Z" }
    check(clicks.size == 4 && flags.size == 3)

    val header = mutableClassDefBy(tablet.definingClass).methods.single { method ->
        method.parameterTypes.firstOrNull() == model.type && method.implementation?.instructions?.any {
            (it as? ReferenceInstruction)?.reference == tablet
        } == true
    }
    val code = header.instructions.toList()
    val color = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.parameterTypes == listOf(composer) && it.returnType == "J" }
    val read = classDefBy(color.definingClass).methods.single { it == color }.implementation!!.instructions
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.parameterTypes == listOf(composer) && it.returnType.startsWith("L") }
    // The artwork colors are a CompositionLocal scoped to this artist, shared by both headers.
    val colors = mutableClassDefBy(read.returnType)
    val field = ImmutableField(colors.type, "glassArtistHaze", haze, AccessFlags.PUBLIC.value, null, null, null).toMutable()
    colors.fields.add(field)
    val button = classDefBy(phone.definingClass).methods.single {
        it.parameterTypes.firstOrNull() == haze && it.parameterTypes.getOrNull(1) == phone.parameterTypes[4]
    }
    val enabled = button.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.parameterTypes == listOf(composer) && it.returnType == "Z" }
    patchArtistBackground(read, field, enabled)

    // Use the phone row with the tablet's callbacks, favorite state and action availability.
    tablet.addInstructionsWithLabels(0, """
        move-object/from16 v10, p3
        invoke-static {v10}, $read
        move-result-object v1
        if-eqz v1, :native
        iget-object v1, v1, $field
        if-eqz v1, :native
        move-object/from16 v0, p2
        iget-object v5, v0, ${clicks[0]}
        iget-object v6, v0, ${clicks[1]}
        iget-object v7, v0, ${clicks[2]}
        if-eqz v5, :native
        if-eqz v6, :native
        if-eqz v7, :native
        iget-boolean v2, v0, ${flags[0]}
        move-wide/from16 v3, p0
        iget-boolean v8, v0, ${flags[1]}
        iget-boolean v9, v0, ${flags[2]}
        const/4 v0, 0x0
        const/4 v11, 0x0
        invoke-static/range {v0 .. v11}, $phone
        return-void
    """, ExternalLabel("native", tablet.getInstruction(0)))

    // The static header otherwise gives the concert link its own empty HazeState.
    val remember = code.indices.single {
        ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == haze
    }
    check(code[remember + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    val state = (code[remember + 1] as OneRegisterInstruction).registerA
    val scratch = (code[remember + 2] as OneRegisterInstruction).registerA
    val composerReg = (code[remember] as FiveRegisterInstruction).registerC
    check(code[remember + 2].opcode in listOf(Opcode.SGET_OBJECT, Opcode.CONST_HIGH16) && scratch < 16)
    header.addInstructionsWithLabels(remember + 2, """
        invoke-static {v$composerReg}, $read
        move-result-object v$scratch
        if-eqz v$scratch, :original
        iget-object v$scratch, v$scratch, $field
        if-eqz v$scratch, :original
        move-object/from16 v$state, v$scratch
    """, ExternalLabel("original", header.getInstruction(remember + 2)))
}

private fun BytecodePatchContext.patchArtistBackground(
    read: MethodReference, field: FieldReference, enabled: MethodReference,
) {
    val composer = read.parameterTypes.single().toString()
    val page = ArtistPage.method
    val background = ArtistBackground.method
    val body = page.instructions.toList()
    val calls = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference == background }
    check(calls.size == 2)
    val source = body.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.parameterTypes == listOf(it.returnType, field.type, "F", "I") }
    val modifier = source.returnType
    val empty = body.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .single { it.type.startsWith(modifier.dropLast(1) + "\$") && it.definingClass == it.type }
    val layout = body.indices.single { body[it].opcode == Opcode.IGET_BOOLEAN && body[it - 1].opcode == Opcode.CHECK_CAST }
    val tablet = (body[layout] as TwoRegisterInstruction).registerA

    // Both layouts need a source for static artwork. Only tablet headers need the colors bridge.
    val stateField = body.drop(calls.last()).filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }.single { it.type == field.type }
    val owner = mutableClassDefBy(page.definingClass)
    owner.addPlayerMethod("glassArtistBackdrop", listOf("Z", composer), modifier, 7, """
        const/4 v0, 0x0
        sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v2, 0x21
        if-lt v1, v2, :done
        invoke-static {p2}, $enabled
        move-result v1
        if-eqz v1, :done
        iget-object v1, p0, $stateField
        if-eqz p1, :source
        invoke-static {p2}, $read
        move-result-object v2
        if-eqz v2, :done
        iput-object v1, v2, $field
        :source
        sget-object v0, $empty
        const/high16 v2, -0x40800000
        const/4 v3, 0x0
        invoke-static {v0, v1, v2, v3}, $source
        move-result-object v0
        :done
        return-object v0
    """)
    val start = (body[calls.first()] as RegisterRangeInstruction).startRegister
    val cm = start + background.parameterTypes.indexOf(composer)
    val mod = start + background.parameterTypes.indexOf(modifier)
    check(background.parameterTypes.take(2) == listOf("I", "I") && cm > start + 1 && mod > start + 1)
    check(calls.all { it > layout && (body[it] as RegisterRangeInstruction).startRegister == start })
    // The lambda copied its receiver and composer to locals. Reuse p1 for either artwork branch.
    check((body[0] as TwoRegisterInstruction).registerA == 0 && (body[1] as TwoRegisterInstruction).registerA == cm)
    for (index in calls.reversed()) {
        page.addInstructionsWithLabels(index, """
            if-eqz p1, :original
            move-object/from16 v$mod, p1
            const/4 v${start + 1}, 0x0
        """, ExternalLabel("original", page.getInstruction(index)))
    }
    page.addInstructions(layout + 1, """
        invoke-virtual {v0, v$tablet, v$cm}, ${owner.type}->glassArtistBackdrop(Z$composer)$modifier
        move-result-object p1
    """)
}
