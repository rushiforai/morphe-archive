package app.mapsvoice.patches

// Recognition of Maps' navigation TTS provider factory, ported from fangkampanat/google-maps-automotive-patches
// (NavigationTtsPatch.kt, "Navigation speech", GPLv3). Only the voice-choice hook is used here:
//
// Maps keeps two voices for spoken directions, the head unit's text-to-speech engine (local) and Google's online voice,
// and its server settings choose local only, online only, or both. Where the factory branches on that choice,
// VoiceEngine.mapsChoice returns "local only" while another engine is chosen, so the chosen engine speaks every prompt.
//
// The choice is recognized by what it does (the setting's default, its "local only" and "online only" branches, and
// that "local only" creates the device voice alone), not by an exact instruction layout, so it works with Maps 26.11
// as well as the 26.36-26.43 layouts. Anything else fails the patch rather than change the wrong code.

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
    val local = creations.first()

    // The setting (R8 writes it a little differently from one Maps version to the next, so it is checked by what it
    // does, not instruction by instruction): move-result raw, const/4 one = 1, if-nez raw, move raw = one,
    // add-int/lit8 raw raw -1, then (with nothing writing raw in between) if-eqz raw -> local only and
    // if-eq raw one -> online only.
    val dec = (gate until local).firstOrNull { i ->
        h[i].opcode == Opcode.ADD_INT_LIT8 && (h[i] as NarrowLiteralInstruction).narrowLiteral == -1 &&
            h[i].regs().let { it.size == 2 && it[0] == it[1] }
    }
    require(dec != null && dec >= gate + 4, factory, "voice choice decrement")
    val choice = h[dec!!].regs()[0]
    require(h[dec - 1].opcode == Opcode.MOVE && h[dec - 2].opcode == Opcode.IF_NEZ &&
        h[dec - 3].opcode == Opcode.CONST_4 && (h[dec - 3] as NarrowLiteralInstruction).narrowLiteral == 1 &&
        h[dec - 2].regs() == listOf(choice) && h[dec - 1].regs() == listOf(choice, h[dec - 3].regs().single()) &&
        h.target(dec - 2) == dec, factory, "voice choice default")
    val one = h[dec - 3].regs().single()
    fun writes(i: Instruction, r: Int) = i.opcode.setsRegister() && (i as? OneRegisterInstruction)?.registerA == r
    val choiceAt = (dec + 1 until local).firstOrNull { h[it] is OffsetInstruction }
    require(choiceAt != null && h[choiceAt].opcode == Opcode.IF_EQZ && h[choiceAt].regs() == listOf(choice) &&
        (dec + 1 until choiceAt).none { writes(h[it], choice) || writes(h[it], one) } &&
        h[choiceAt + 1].opcode == Opcode.IF_EQ && h[choiceAt + 1].regs() == listOf(choice, one),
        factory, "voice choice branches")
    // "Local only" goes straight to creating the device voice alone.
    val localOnly = h.target(choiceAt!!)
    require(h[localOnly].call()?.same(h[local].call()) == true && localOnly > local, factory, "local-only branch")
    require((dec + 1..choiceAt).none { h.branchesTo(it) }, factory, "no branch lands on the voice choice")

    val call = if (choice < 16) "invoke-static { v$choice }" else "invoke-static/range { v$choice .. v$choice }"
    val move = if (choice < 256) "move-result v$choice" else throw PatchException("Voice choice register v$choice too high")
    mutableClassDefBy(ownerType).methods.first {
        it.name == factory.name && it.parameterTypes.isEmpty() && it.returnType == "V"
    }.addInstructions(choiceAt, "$call, $voiceEngineClass->mapsChoice(I)I\n$move")
    return "$factory at $choiceAt"
}

private fun mutableClassDefBy(type: String) = app.morphe.patcher.patch.mutableClassDefBy(type)
