package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun BytecodePatchContext.patchNativeHomeStartup(version: String) {
    patchNativeBoardIdDecode(version)
    if (version != "0.8.10.242 dev") return

    // The stock parser returns a fresh default for null or empty input. Reuse its null path.
    val extras = mutableClassDefBy("Lo/KeJ8\$read;").methods.single {
        it.name == "b" && it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "Lo/KeJ19;"
    }
    val parse = extras.implementation!!
    check(parse.registerCount == 3 && parse.instructions.first().opcode == Opcode.IF_EQZ)
    extras.addInstructionsWithLabels(0, """
        if-eqz p0, :native_parse
        invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
        move-result v0
        if-eqz v0, :native_parse
        const/4 p0, 0x0
        :native_parse
        nop
    """.trimIndent())

    // These two HOME paths immediately discard non-favorites from SI31.c().
    // Select on the same native rating before materializing the board and its extra data.
    val snapshot = mutableClassDefBy("Lo/SI31;")
    val map = snapshot.fields.single { it.name == "c" && it.type == "Ljava/util/HashMap;" }
    val convert = "Lo/hLn2;->d(Lo/KeJ8;)Lo/KeJGNk;"
    val allBoards = snapshot.methods.single { it.name == "c" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;" }
    check(allBoards.implementation!!.instructions.any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference).toString() == convert
    })
    val favorites = MutableMethod(ImmutableMethod(
        snapshot.type, "haiagaruFavoriteBoards", emptyList(), "Ljava/util/List;",
        0x1011, emptySet(), emptySet(),
        ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList())
    ))
    favorites.addInstructionsWithLabels(0, """
        new-instance v0, Ljava/util/ArrayList;
        invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
        iget-object v1, p0, $map
        invoke-virtual {v1}, Ljava/util/HashMap;->values()Ljava/util/Collection;
        move-result-object v1
        invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;
        move-result-object v1
        :next
        invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
        move-result v2
        if-eqz v2, :done
        invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
        move-result-object v2
        check-cast v2, Lo/KeJ8;
        invoke-virtual {v2}, Lo/KeJ8;->getRating()I
        move-result v3
        if-lez v3, :next
        invoke-static {v2}, $convert
        move-result-object v2
        invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        goto :next
        :done
        return-object v0
    """.trimIndent())
    snapshot.methods.add(favorites)

    val builder = mutableClassDefBy("Lo/ModuleInstallRequestBuilder;").methods.single {
        it.name == "d" && it.returnType == "Lo/SafeParcelableClass;" && it.parameterTypes.size == 6
    }
    val heading = mutableClassDefBy("Ljp/syoboi/a2chMate/ui/home/HomeViewModel\$8\$2;").methods.single {
        it.name == "invokeSuspend"
    }
    for (method in listOf(builder, heading)) {
        val code = method.implementation!!.instructions.toList()
        val index = code.indices.single { i ->
            code[i].opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                (code[i] as? ReferenceInstruction)?.reference.toString() == allBoards.toString() &&
                code.drop(i + 1).take(22).windowed(2).any { (read, branch) ->
                    val field = (read as? ReferenceInstruction)?.reference as? FieldReference
                    field?.definingClass == "Lo/KeJGNk;" && field.name == "e" &&
                        branch.opcode == Opcode.IF_LEZ
                }
        }
        val receiver = (code[index] as RegisterRangeInstruction).startRegister
        method.replaceInstruction(index, "invoke-virtual/range {v$receiver .. v$receiver}, $favorites")
    }
}

// The three board-ID factories use UTF-8 form decoding for persisted board identifiers.
// Delegate to the original decoder for non-ASCII escapes and malformed input.
private fun BytecodePatchContext.patchNativeBoardIdDecode(version: String) {
    val (owner, factoryName, decoder) = when (version) {
        "0.8.10.191 dev" -> Triple(
            "Ljp/syoboi/a2chMate/client/BBSUrlInfo\$BoardID;", "a", "Lo/r0ExternalSyntheticLambda45;->c",
        )
        "0.8.10.226 dev" -> Triple(
            "Ljp/syoboi/a2chMate/client/BoardID;", "e", "Lo/XoV;->d",
        )
        "0.8.10.242 dev" -> Triple(
            "Ljp/syoboi/a2chMate/client/BoardID\$RemoteActionCompatParcelizer;", "a", "Lo/zzbun;->e",
        )
        else -> return
    }
    val type = mutableClassDefBy(owner)
    val string = "Ljava/lang/String;"
    val factory = type.methods.single {
        it.name == factoryName && it.parameterTypes == listOf(string, string) &&
            it.returnType.startsWith("Ljp/syoboi/a2chMate/client/") && it.returnType.endsWith("BoardID;")
    }
    val decode = "$decoder($string)$string"
    val code = factory.implementation!!.instructions.toList()
    val index = code.indices.single {
        code[it].opcode == Opcode.INVOKE_STATIC &&
            (code[it] as? ReferenceInstruction)?.reference.toString() == decode &&
            code.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }
    val fast = MutableMethod(ImmutableMethod(
        owner, "haiagaruDecodeBoardId", listOf(ImmutableMethodParameter(string, emptySet(), null)),
        string, 0x100a, emptySet(), emptySet(),
        ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList())
    ))
    fast.addInstructionsWithLabels(0, """
        invoke-static {p0}, Lapp/morphe/extension/chmate/NativeBoardId;->decodeAscii(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        if-nez v0, :decoded
        invoke-static {p0}, $decode
        move-result-object v0
        :decoded
        return-object v0
    """.trimIndent())
    type.methods.add(fast)

    val source = code[index] as FiveRegisterInstruction
    check(source.registerCount == 1)
    factory.replaceInstruction(index, "invoke-static {v${source.registerC}}, $fast")
}
