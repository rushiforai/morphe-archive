package app.mapsvoice.patches

// Recognition of Maps' navigation TTS provider factory, ported from fangkampanat/google-maps-automotive-patches
// (NavigationTtsPatch.kt, "Navigation speech", GPLv3). Only the voice-choice hook is used here:
//
// Maps keeps two voices for spoken directions, the head unit's text-to-speech engine (local) and Google's online voice,
// and its server settings choose local only, online only, or both. Where the factory branches on that choice,
// VoiceEngine.mapsChoice returns "local only" while another engine is chosen, so the chosen engine speaks every prompt.
//
// This changes the same code as fangkampanat's "Navigation speech" patch, so the two can't be used together: that
// patch must be turned off. Required: the factory matches one known form (Maps 26.36-26.43 layouts); otherwise the
// patch fails rather than change the wrong code.

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private fun Instruction.call() = getReference<MethodReference>()
private fun Instruction.field() = getReference<FieldReference>()
private fun Instruction.regs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

// Opcode.name is dexlib's lowercase smali mnemonic, not Java Enum.name().
private fun List<Instruction>.shape(expected: String) =
    map { it.opcode.toString() } == expected.trim().split(Regex("\\s+"))

private fun List<Instruction>.target(index: Int): Int {
    val offset = take(index).sumOf { it.codeUnits } + (this[index] as OffsetInstruction).codeOffset
    var position = 0
    forEachIndexed { i, instruction ->
        if (position == offset) return i
        position += instruction.codeUnits
    }
    throw PatchException("Invalid TTS branch target at $index")
}

private fun List<Instruction>.branchesTo(index: Int): Boolean = indices.any { i ->
    this[i] is OffsetInstruction && this[i].opcode != Opcode.PACKED_SWITCH && this[i].opcode != Opcode.SPARSE_SWITCH &&
        this[i].opcode != Opcode.FILL_ARRAY_DATA && target(i) == index
}

private fun MethodReference.same(other: MethodReference?) = other != null &&
    definingClass == other.definingClass && name == other.name && returnType == other.returnType &&
    parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

private fun require(value: Boolean, method: Method, reason: String) {
    if (!value) {
        throw PatchException(
            "Unrecognized navigation TTS layout in $method: $reason. Maps may have changed; this patch needs an update.",
        )
    }
}

private interface TtsForm {
    val name: String
    val shape: String
}

/** Provider selection [gate, create): mode switch, then the e/c/i flags. Indices are relative to the gate. */
private class SelectionForm(
    override val name: String,
    override val shape: String,
    val modeDefault: Int,
    val toDynamicOnly: Int,
    val toCannedOnly: Int,
    val toFlagI: List<Int>,
    val flagI: Int,
    val skipDynamic: List<Int>,
) : TtsForm

/** Provider creation/merge [create, pairAt + 1]; [result] (relative to create) writes the pair's first argument. */
private class CreationForm(override val name: String, override val shape: String, val result: Int) : TtsForm

private const val SELECTION_HEAD = """
    INVOKE_INTERFACE MOVE_RESULT_OBJECT IGET INVOKE_STATIC MOVE_RESULT CONST_4 IF_NEZ MOVE
    ADD_INT_LIT8 IF_EQZ IF_EQ INVOKE_INTERFACE MOVE_RESULT_OBJECT IGET_OBJECT IF_EQZ
    IGET_BOOLEAN IF_EQZ IGET_BOOLEAN"""
private val selectionForms = listOf(
    SelectionForm("e-flag if-nez", "$SELECTION_HEAD IF_NEZ IGET_BOOLEAN IF_NEZ", modeDefault = 6, toDynamicOnly = 9,
        toCannedOnly = 10, toFlagI = listOf(14, 16), flagI = 19, skipDynamic = listOf(18, 20)),
    SelectionForm("e-flag if-eqz + goto", "$SELECTION_HEAD IF_EQZ GOTO IGET_BOOLEAN IF_NEZ", modeDefault = 6,
        toDynamicOnly = 9, toCannedOnly = 10, toFlagI = listOf(14, 16, 18), flagI = 20, skipDynamic = listOf(19, 21)),
)
private const val CREATION_TAIL = """
    IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT GOTO IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT GOTO
    INVOKE_VIRTUAL MOVE_RESULT_OBJECT MOVE_OBJECT MOVE_OBJECT MOVE_OBJECT NEW_INSTANCE INVOKE_DIRECT IPUT_OBJECT"""
private val creationForms = listOf(
    CreationForm("direct result", "INVOKE_VIRTUAL MOVE_RESULT_OBJECT $CREATION_TAIL", result = 1),
    CreationForm("moved result", "INVOKE_VIRTUAL MOVE_RESULT_OBJECT MOVE_OBJECT $CREATION_TAIL", result = 2),
)

private fun <T : TtsForm> List<Instruction>.form(method: Method, block: String, forms: List<T>, from: Int, until: Int): T {
    val matched = forms.filter { subList(from, until).shape(it.shape) }
    require(matched.size == 1, method, "$block: ${if (matched.isEmpty()) "no" else "ambiguous"} known form")
    return matched.single()
}

/**
 * Finds the factory and Maps' voice choice in it, and makes the choice pass through VoiceEngine.mapsChoice first.
 * Returns the hooked method.
 */
internal fun hookVoiceChoice(voiceEngineClass: String, extensionPrefixes: List<String>): String {
    // The factory: private, ()V, uses the "tts-temp" directory through Application.getDir.
    val factories = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (extensionPrefixes.any { classDef.type.startsWith(it) }) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            if (method.returnType == "V" && method.parameterTypes.isEmpty() && AccessFlags.PRIVATE.isSet(method.accessFlags) &&
                code.any { it.getReference<StringReference>()?.string == "tts-temp" } &&
                code.any { it.call()?.toString() == "Landroid/app/Application;->getDir(Ljava/lang/String;I)Ljava/io/File;" }
            ) factories += classDef.type to method
        }
    }
    val (ownerType, factory) = factories.singleOrNull()
        ?: throw PatchException("Expected one navigation TTS provider factory, found ${factories.size}")
    val h = factory.implementation!!.instructions.toList()

    val gate = h.indices.singleOrNull {
        h[it].call()?.toString() == "Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V"
    }?.plus(1) ?: throw PatchException("Missing unique TTS cache initialization in $factory")
    val pairAt = h.indices.singleOrNull { index ->
        index > gate && h[index].call()?.let {
            it.name == "<init>" && it.parameterTypes.size == 2 && it.parameterTypes[0] == it.parameterTypes[1] &&
                h.getOrNull(index + 1)?.opcode == Opcode.IPUT_OBJECT &&
                h[index + 1].field()?.definingClass == ownerType && h[index + 1].field()?.type == it.definingClass
        } == true
    } ?: throw PatchException("Missing unique TTS provider pair in $factory")
    val providerType = h[pairAt].call()!!.parameterTypes[0].toString()
    val creations = (gate until pairAt).filter {
        h[it].opcode == Opcode.INVOKE_VIRTUAL && h[it].call()?.let { call ->
            call.parameterTypes.size == 2 && classDefByOrNull(call.returnType)?.interfaces?.contains(providerType) == true
        } == true
    }
    require(creations.size == 2, factory, "two provider creations")
    val create = creations.first()

    val selection = h.form(factory, "provider selection", selectionForms, gate, create)
    val creation = h.form(factory, "provider creation", creationForms, create, pairAt + 2)
    val dynamicFactory = h[create].call()!!
    val resultAt = create + creation.result
    val fieldAt = resultAt + 1
    val cannedAt = fieldAt + 1
    val cannedOnly = cannedAt + 4
    val dynamicOnly = cannedOnly + 3
    val merge = pairAt - 1
    val dynamicRegs = h[create].regs()
    val cannedRegs = h[cannedAt].regs()
    require(classDefBy(dynamicFactory.returnType).interfaces.contains(providerType) &&
        dynamicFactory.same(h[dynamicOnly].call()) && dynamicRegs.size == 3 && cannedRegs.size == 5 &&
        h[dynamicOnly].regs() == listOf(dynamicRegs[0], cannedRegs[1], dynamicRegs[2]) &&
        h[cannedOnly].call()?.same(h[cannedAt].call()) == true &&
        h[merge].getReference<TypeReference>()?.type == h[pairAt].call()!!.definingClass,
        factory, "provider operands")
    require(h.target(gate + selection.toDynamicOnly) == dynamicOnly &&
        h.target(gate + selection.toCannedOnly) == cannedOnly - 1 &&
        h.target(gate + selection.modeDefault) == gate + selection.modeDefault + 2 &&
        selection.toFlagI.all { h.target(gate + it) == gate + selection.flagI } &&
        selection.skipDynamic.all { h.target(gate + it) == fieldAt },
        factory, "provider branches")

    // The setting: move-result raw, const/4 one = 1, if-nez raw, move raw = one, add-int/lit8 raw -1,
    // if-eqz raw (local only), if-eq raw one (online only).
    val choiceAt = gate + selection.toDynamicOnly
    val choice = h[choiceAt].regs().single()
    val one = h[gate + 5].regs().single()
    require(h[gate + 4].regs() == listOf(choice) && (h[gate + 5] as NarrowLiteralInstruction).narrowLiteral == 1 &&
        one != choice && h[choiceAt - 1].opcode == Opcode.ADD_INT_LIT8 &&
        h[choiceAt - 1].regs() == listOf(choice, choice) &&
        (h[choiceAt - 1] as NarrowLiteralInstruction).narrowLiteral == -1 &&
        h[gate + selection.toCannedOnly].regs() == listOf(choice, one),
        factory, "voice choice register")
    require(!h.branchesTo(choiceAt), factory, "no branch lands on the voice choice")

    val call = if (choice < 16) "invoke-static { v$choice }" else "invoke-static/range { v$choice .. v$choice }"
    val move = if (choice < 256) "move-result v$choice" else throw PatchException("Voice choice register v$choice too high")
    mutableClassDefBy(ownerType).methods.first {
        it.name == factory.name && it.parameterTypes.isEmpty() && it.returnType == "V"
    }.addInstructions(choiceAt, "$call, $voiceEngineClass->mapsChoice(I)I\n$move")
    return "$factory (${selection.name}; ${creation.name}) at $choiceAt"
}

private fun mutableClassDefBy(type: String) = app.morphe.patcher.patch.mutableClassDefBy(type)
