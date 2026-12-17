package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun restoreLegacyLyrics() {
    val owner = "LIlIIIIllIlIlIIII;"
    val loader = mutableClassDefBy(owner)
    val legacy = mutableClassDefBy("LIIllIllIllIIlII;")
    val native = legacy.methods.single { it.name == "IllllIlIIlIllIll" && it.parameterTypes.size == 1 }
    check(native.implementation?.instructions?.none {
        (it as? ReferenceInstruction)?.reference.toString().contains("LlIIIIlIlIlIllllI;")
    } == true)
    // Queue entities expose the common track interface used by every instruction in this reader.
    check(legacy.methods.add(MutableMethod(ImmutableMethod(
        legacy.type, "morpheTrackLyrics", listOf(ImmutableMethodParameter("LlIllllllIIIIlll;", emptySet(), null)),
        native.returnType, native.accessFlags, native.annotations, native.hiddenApiRestrictions, native.implementation,
    ))))
    val lines = MutableMethod(ImmutableMethod(
        owner, "morpheLyricsLines", listOf(ImmutableMethodParameter("LIlIIlIIIIllll;", emptySet(), null)),
        "Ljava/util/List;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), ImmutableMethodImplementation(13, emptyList(), emptyList(), emptyList()),
    ))
    lines.addInstructionsWithLabels(0, """
        iget-object v0, p0, LIlIIlIIIIllll;->lIllIIIIlIlllll:Ljava/lang/String;
        if-eqz v0, :plain_text
        new-instance v1, Lorg/json/JSONArray;
        invoke-direct {v1, v0}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V
        new-instance v2, Ljava/util/ArrayList;
        invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
        const/4 v3, 0x0
        :next_line
        invoke-virtual {v1}, Lorg/json/JSONArray;->length()I
        move-result v4
        if-ge v3, v4, :complete
        invoke-virtual {v1, v3}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
        move-result-object v5
        if-eqz v5, :skip_line
        const-string v0, "milliseconds"
        const/4 v4, -0x1
        invoke-virtual {v5, v0, v4}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;I)I
        move-result v0
        if-ltz v0, :skip_line
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v8
        const-string v0, "duration"
        const/4 v4, 0x0
        invoke-virtual {v5, v0, v4}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;I)I
        move-result v0
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v7
        const-string v0, "line"
        const-string v4, ""
        invoke-virtual {v5, v0, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v10
        const-string v0, "lineTranslated"
        const/4 v4, 0x0
        invoke-virtual {v5, v0, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v11
        const-string v9, "LyricsSynchronizedLine"
        new-instance v6, LllIlIIllIlIIllI;
        invoke-direct/range {v6 .. v11}, LllIlIIllIlIIllI;-><init>(Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        new-instance v4, LIIllllllIlIlI;
        invoke-direct {v4, v9, v6}, LIIllllllIlIlI;-><init>(Ljava/lang/String;LllIlIIllIlIIllI;)V
        invoke-virtual {v2, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        :skip_line
        add-int/lit8 v3, v3, 0x1
        goto :next_line
        :complete
        invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z
        move-result v0
        if-nez v0, :plain_text
        return-object v2
        :plain_text
        const/4 v0, 0x0
        return-object v0
        :invalid_sync
        move-exception v0
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    val lineCode = checkNotNull(lines.implementation)
    val handler = lineCode.instructions.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
    lineCode.addCatch("Ljava/lang/Exception;", lineCode.newLabelForIndex(0),
        lineCode.newLabelForIndex(handler), lineCode.newLabelForIndex(handler))
    check(loader.methods.add(lines))
    val fetch = MutableMethod(ImmutableMethod(
        owner, "morpheLoadLyrics", listOf(ImmutableMethodParameter("LlIllllllIIIIlll;", emptySet(), null)),
        "LllIlIllllIIllIl;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), ImmutableMethodImplementation(7, emptyList(), emptyList(), emptyList()),
    ))
    fetch.addInstructions(0, """
        sget-object v0, Ldeezer/android/app/DZMidlet;->lIIlIllllIIIl:Ldeezer/android/app/DZMidlet;
        invoke-static {v0}, LllIIlllIllllIll;->IllllIlIIlIllIll(Landroid/content/Context;)LIlllIllllIIlIlII;
        move-result-object v1
        invoke-interface {v1}, LIlllIllllIIlIlII;->IlIlIIllIlIllll()LIllIIlIlIlIIIIII;
        move-result-object v2
        invoke-interface {v1}, LIlllIllllIIlIlII;->IlIIIlIIIllIIIll()LlIllllIIIIlllIl;
        move-result-object v3
        invoke-static {v0}, LllIIlllIllllIll;->IIIlIIIIllIIlIl(Landroid/content/Context;)LllIIlIlIIllIIll;
        move-result-object v0
        invoke-interface {v0}, LIIIlIIlIIIIIIllI;->IIIIIIIlIllllllI()LIIlIIllIlllIlIII;
        move-result-object v4
        new-instance v5, LIIllIllIllIIlII;
        invoke-direct {v5, v2, v4, v3}, LIIllIllIllIIlII;-><init>(LIllIIlIlIlIIIIII;LIIlIIllIlllIlIII;LlIllllIIIIlllIl;)V
        invoke-virtual {v5, p0}, LIIllIllIllIIlII;->morpheTrackLyrics(LlIllllllIIIIlll;)LllIlIllllIIllIl;
        move-result-object v0
        return-object v0
    """.trimIndent())
    check(loader.methods.add(fetch))
    val load = loader.methods.single { it.name == "IllllIlIIlIllIll" && it.parameterTypes.size == 2 }
    val code = checkNotNull(load.implementation).instructions
    val call = code.indices.single {
        (code[it] as? ReferenceInstruction)?.reference.toString() ==
            "LIIllIllIIIIIIlII;->lllllIIIlIllllI(LIIlIIIlIlllIl;Ljava/lang/String;)LIllll;"
    }
    check(code[call + 2].opcode == Opcode.INVOKE_STATIC &&
        code[call + 8].opcode == Opcode.CONST_16 &&
        code[call + 10].opcode == Opcode.INVOKE_VIRTUAL &&
        code[call + 11].opcode == Opcode.MOVE_RESULT_OBJECT)
    load.replaceInstruction(call, "invoke-static {p1}, $owner->morpheLoadLyrics(LlIllllllIIIIlll;)LllIlIllllIIllIl;")
    // Replace the GraphQL unwrap with the native gateway observable; retain the shared mapper id.
    for (index in call + 2..call + 11) {
        if (index != call + 8) load.replaceInstruction(index, "nop")
    }
    val mapper = mutableClassDefBy("LIIIIlIllIIIll;").methods.single {
        it.name == "IllllIlIIlIllIll" && it.parameterTypes == listOf("Ljava/lang/Object;")
    }
    mapper.addInstructionsWithLabels(0, """
        instance-of v0, p1, LIlIIlIIIIllll;
        if-eqz v0, :original_model
        check-cast p1, LIlIIlIIIIllll;
        new-instance v1, LIllIIlllllllIIII;
        const-string v2, "Lyrics"
        iget-object v3, p1, LIlIIlIIIIllll;->IIIIIIllIlIlIlI:Ljava/lang/String;
        iget-object v4, p1, LIlIIlIIIIllll;->IIlIIlllllllIIll:Ljava/lang/String;
        iget-object v5, p1, LIlIIlIIIIllll;->IlllIlIIlIIIlIl:Ljava/lang/String;
        iget-object v6, p1, LIlIIlIIIIllll;->lIlIIIIllIlIIll:Ljava/lang/String;
        const-string v7, ""
        invoke-direct/range {v1 .. v7}, LIllIIlllllllIIII;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        new-instance v0, LIIIIlllIlIIllIl;
        const-string v2, "Lyrics"
        invoke-static {p1}, $owner->morpheLyricsLines(LIlIIlIIIIllll;)Ljava/util/List;
        move-result-object v3
        invoke-direct {v0, v2, v3, v1}, LIIIIlllIlIIllIl;-><init>(Ljava/lang/String;Ljava/util/List;LIllIIlllllllIIII;)V
        move-object p1, v0
        :original_model
        nop
    """.trimIndent())
}
