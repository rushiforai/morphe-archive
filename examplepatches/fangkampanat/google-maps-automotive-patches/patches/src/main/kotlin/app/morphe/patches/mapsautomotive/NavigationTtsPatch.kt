package app.morphe.patches.mapsautomotive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Maps' TTS cache keeps two voices for spoken directions: the head unit's text-to-speech engine (local) and Google's
// online voice. Its server settings choose the local voice only, the online voice only, or both, and while the online
// voice is on, only a prompt the online voice made counts as ready. Where the online voice fails (one BYD Atto 3),
// nothing is ready and Maps falls back to short canned prompts without street names.
// While the navigation_speech switch is on, NavigationSpeech changes two choices:
// - the factory: where Maps would make the online voice only, it makes both, as Maps' own "both" choice does; "local
//   only" stays as it is;
// - the readiness check: a prompt the local voice made counts as ready while the online voice's last result was a
//   failure. The online voice reports each prompt through the completion listener the factory gives it; the
//   listener's result method passes its success flag to NavigationSpeech.onlineResult first.
// So where the online voice works, prompts stay Maps' own (no mixed voices). Maps still takes the online voice's
// prompt first when it has one. Required: every anchor matches one known form.
private const val NAVIGATION_SPEECH_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/NavigationSpeech;"

@Suppress("unused")
val navigationSpeechPatch = bytecodePatch(
    name = "Navigation speech",
    description = "Lets Maps use the head unit's text-to-speech voice for spoken directions when Google's online voice " +
        "has none ready, so you hear street names instead of short canned prompts.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(NAVIGATION_SPEECH_CLASS, "bothVoices", listOf("I"), "Z")
        requireExtensionMethod(NAVIGATION_SPEECH_CLASS, "localReady", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Z")
        requireExtensionMethod(NAVIGATION_SPEECH_CLASS, "onlineResult", listOf("Z"), "V")
        patchNavigationTts()
        IncludedFeatures.features += "navigation_speech"
    }
}

private fun Instruction.invokeRegisters(): List<Int>? = when (this) {
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> null
}

private fun Instruction.call() = getReference<MethodReference>()
private fun Instruction.field() = getReference<FieldReference>()
private fun Instruction.regs(): List<Int> = invokeRegisters() ?: when (this) {
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}
// Opcode.name is dexlib's lowercase smali mnemonic, not Java Enum.name().
private fun List<Instruction>.shape(expected: String) = map { it.opcode.toString() } == expected.trim().split(Regex("\\s+"))
private fun List<Instruction>.target(index: Int): Int {
    val offset = take(index).sumOf { it.codeUnits } + (this[index] as OffsetInstruction).codeOffset
    var position = 0
    forEachIndexed { i, instruction -> if (position == offset) return i; position += instruction.codeUnits }
    throw PatchException("Invalid TTS branch target: index=$index; code offset=$offset; instructions=${size}")
}

/** Failure-only context; successful matches retain the same layout and value-flow guards. */
private class TtsLayout(
    private val method: Method,
    private val code: List<Instruction>,
    private val inspected: IntRange = code.indices,
) {
    fun target(index: Int): Int = try {
        code.target(index)
    } catch (error: PatchException) {
        fail(error.message ?: "Invalid TTS branch target")
    }

    fun require(value: Boolean, reason: String, related: TtsLayout? = null) {
        if (value) return
        fail(reason, related)
    }

    private fun fail(reason: String, related: TtsLayout? = null): Nothing = throw PatchException(
        "Unrecognized navigation TTS layout: $reason; ${details()}" +
            (related?.let { "; related: ${it.details()}" } ?: ""),
    )

    private fun details(): String {
        val implementation = method.implementation!!
        val details = inspected.filter { it in code.indices }.joinToString("; ") { index ->
            val instruction = code[index]
            buildString {
                append("$index:${instruction.opcode} regs=${instruction.regs()}")
                instruction.getReference<com.android.tools.smali.dexlib2.iface.reference.Reference>()
                    ?.let { append(" ref=$it") }
                (instruction as? NarrowLiteralInstruction)?.let { append(" literal=${it.narrowLiteral}") }
                (instruction as? OffsetInstruction)?.let { append(" branchOffset=${it.codeOffset}") }
            }
        }
        return "method=$method; registerCount=${implementation.registerCount}; " +
            "tryBlocks=${implementation.tryBlocks.size}; instructions=${code.size}; inspected=$inspected; $details"
    }
}
private fun MethodReference.same(other: MethodReference?) = other != null &&
    definingClass == other.definingClass && name == other.name && returnType == other.returnType && parameterTypes == other.parameterTypes

/**
 * The provider block: from the read of Maps' setting to the store of the provider pair. Indices are relative to its start:
 * 0 local only (at 35), 1 online only (at 30), else the flags decide: both (at 22) or, past the local creation, online
 * only (at 25).
 */
private const val PROVIDER_SHAPE = """
    INVOKE_INTERFACE MOVE_RESULT_OBJECT IGET INVOKE_STATIC MOVE_RESULT CONST_4 IF_NEZ MOVE ADD_INT_LIT8 CONST_4 IF_EQZ IF_EQ
    INVOKE_INTERFACE MOVE_RESULT_OBJECT IGET_OBJECT IF_EQZ IGET_BOOLEAN IF_EQZ IGET_BOOLEAN IF_NEZ IGET_BOOLEAN IF_NEZ
    INVOKE_VIRTUAL MOVE_RESULT_OBJECT GOTO MOVE_OBJECT
    IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT GOTO
    IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT MOVE_OBJECT GOTO
    INVOKE_VIRTUAL MOVE_RESULT_OBJECT MOVE_OBJECT
    NEW_INSTANCE INVOKE_DIRECT IPUT_OBJECT"""

/** [choiceAt] is the branch to the local-only creation, which tests [choice] (Maps' setting minus one). */
private class TtsProviderBlock(val fieldAt: Int, val onlineAt: Int, val merge: Int, val choiceAt: Int, val choice: Int)

/** Checks every operand, branch and live register of the provider block. Class-level checks stay with the caller. */
private fun recognizeTtsProviderBlock(factory: Method, h: List<Instruction>, gate: Int, create: Int, pairAt: Int): TtsProviderBlock {
    val layout = TtsLayout(factory, h, gate - 1..pairAt + 1)
    layout.require(create == gate + 22 && pairAt == gate + 39 && h.subList(gate, pairAt + 2).shape(PROVIDER_SHAPE),
        "provider block")
    fun at(index: Int) = h[gate + index]
    fun regs(index: Int) = at(index).regs()
    val localFactory = at(22).call() ?: throw PatchException("Missing local provider factory")
    val local = regs(22)
    val online = regs(27)
    val localResult = regs(23).single()
    val onlineResult = regs(28).single()
    val none = regs(9).single()
    layout.require(localFactory.parameterTypes.size == 2 && localFactory.returnType.startsWith("L") &&
        localFactory.same(at(35).call()) && at(27).call()?.same(at(31).call()) == true && local.size == 3 && online.size == 5 &&
        (at(9) as NarrowLiteralInstruction).narrowLiteral == 0 && local[1] == none &&
        online[0] == local[0] && online[2] == local[2] && regs(35) == listOf(local[0], online[1], local[2]) &&
        regs(26) == listOf(online[4], local[0]) && at(30).field() == at(26).field() && regs(30).getOrNull(1) == local[0] &&
        regs(31) == online.take(4) + regs(30).first() &&
        regs(25) == listOf(localResult, none) && regs(33) == listOf(localResult, none) && regs(36) == listOf(localResult) &&
        regs(32) == listOf(onlineResult) && regs(37) == listOf(onlineResult, none) &&
        regs(39) == listOf(regs(38).single(), localResult, onlineResult),
        "provider operands")
    // The part that the hook skips must not write what both creations read.
    val live = local + online.take(4)
    layout.require((10 until 22).map(::at).filter { it.opcode.setsRegister() }.none {
        (it as OneRegisterInstruction).registerA in live || it.opcode.setsWideRegister()
    }, "provider live registers")
    val targets = mapOf(6 to 8, 10 to 35, 11 to 30, 15 to 20, 17 to 20, 19 to 25, 21 to 25, 24 to 26, 29 to 38, 34 to 38)
    layout.require(targets.all { (from, to) -> layout.target(gate + from) == gate + to }, "provider branch relationships")
    // The setting: move-result (raw), const/4 one = 1, if-nez raw, move raw = one, add-int/lit8 raw -1, if-eqz raw
    // (local only), if-eq raw one (online only).
    val choice = regs(10).single()
    val one = regs(5).single()
    layout.require(regs(4) == listOf(choice) && (at(5) as NarrowLiteralInstruction).narrowLiteral == 1 && one != choice &&
        none != choice && regs(6) == listOf(choice) && regs(7) == listOf(choice, one) && regs(8) == listOf(choice, choice) &&
        (at(8) as NarrowLiteralInstruction).narrowLiteral == -1 && regs(11) == listOf(choice, one),
        "provider choice register")
    return TtsProviderBlock(fieldAt = gate + 26, onlineAt = gate + 27, merge = gate + 38, choiceAt = gate + 10, choice = choice)
}

/** Every register an instruction names, the third of a three-register instruction included. */
private fun Instruction.namedRegisters(): List<Int> = when (this) {
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    else -> regs()
}

/**
 * A local register that no instruction from [from] on names, for a value the hook at [from] writes and reads only
 * there; null when there is none. Wide values after [from] are refused, since a pair's second register goes unnamed.
 */
private fun freeRegister(method: Method, code: List<Instruction>, from: Int, layout: TtsLayout): Int {
    val tail = code.drop(from)
    layout.require(tail.none { Regex("wide|long|double").containsMatchIn(it.opcode.toString()) }, "no wide values after the hook")
    val parameters = method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val named = tail.flatMap { it.namedRegisters() }.toSet()
    val free = (0 until method.implementation!!.registerCount - parameters).firstOrNull { it !in named }
    layout.require(free != null, "a free register for the hook")
    return free!!
}

/** Whether a branch in [code] lands on [index], which would skip code inserted there. */
private fun List<Instruction>.branchesTo(index: Int): Boolean = indices.any { i ->
    this[i] is OffsetInstruction && this[i].opcode != Opcode.PACKED_SWITCH && this[i].opcode != Opcode.SPARSE_SWITCH &&
        this[i].opcode != Opcode.FILL_ARRAY_DATA && target(i) == index
}

/** Keep Maps' synthesis, fallback and lookup order; change only which voices it makes and which prompts are ready. */
internal fun BytecodePatchContext.patchNavigationTts() {
    val factory = uniqueMapsHook(Fingerprint(
        returnType = "V", parameters = emptyList(), strings = listOf("tts-temp"),
        custom = { method, _ -> AccessFlags.PRIVATE.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any {
                it.call()?.toString() == "Landroid/app/Application;->getDir(Ljava/lang/String;I)Ljava/io/File;"
            } == true },
    ), "navigation TTS provider factory")
    val owner = mutableClassDefBy(factory.definingClass)
    val h = factory.implementation!!.instructions.toList()
    val gate = h.indices.singleOrNull {
        h[it].call()?.toString() == "Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V"
    }?.plus(1) ?: throw PatchException("Missing unique TTS cache initialization")
    // Find the two-provider cache by its constructor/store, then derive both creation branches.
    val pairAt = h.indices.singleOrNull { index -> index > gate && h[index].call()?.let {
        it.name == "<init>" && it.parameterTypes.size == 2 &&
            it.parameterTypes[0] == it.parameterTypes[1] &&
            h.getOrNull(index + 1)?.opcode == Opcode.IPUT_OBJECT &&
            h[index + 1].field()?.definingClass == owner.type &&
            h[index + 1].field()?.type == it.definingClass
    } == true } ?: throw PatchException("Missing unique TTS provider pair/store")
    val pairConstructor = h[pairAt].call()!!
    val providerType = pairConstructor.parameterTypes[0].toString()
    val creations = (gate until pairAt).filter { h[it].opcode == Opcode.INVOKE_VIRTUAL &&
        h[it].call()?.let { call -> call.parameterTypes.size == 2 &&
            classDefByOrNull(call.returnType)?.interfaces?.contains(providerType) == true } == true }
    if (creations.size != 2) throw PatchException("Missing unique TTS local creation branches")
    // The local voice's creation on the both-voices path (no completion listener), where the hook jumps.
    val create = creations.first()
    val factoryLayout = TtsLayout(factory, h, gate - 1..pairAt + 1)
    val block = recognizeTtsProviderBlock(factory, h, gate, create, pairAt)
    val localFactory = h[create].call()!!
    val fieldAt = block.fieldAt
    val onlineAt = block.onlineAt
    val merge = block.merge
    factoryLayout.require(pairConstructor.name == "<init>" && pairConstructor.parameterTypes.size == 2 &&
        pairConstructor.parameterTypes[0] == pairConstructor.parameterTypes[1], "provider pair")
    factoryLayout.require(classDefBy(localFactory.returnType).interfaces.contains(providerType), "local provider interface")
    val cacheField = h[pairAt + 1].field()!!
    factoryLayout.require(cacheField.definingClass == owner.type && cacheField.type == pairConstructor.definingClass &&
        h[merge].getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type == pairConstructor.definingClass &&
        h[pairAt + 1].regs() == listOf(h[merge].regs().single(), factory.implementation!!.registerCount - 1) &&
        h[fieldAt].field()?.definingClass == localFactory.definingClass &&
        h[onlineAt].call()?.let { call -> call.definingClass == localFactory.definingClass &&
            call.parameterTypes.map { it.toString() } == localFactory.parameterTypes.map { it.toString() } +
                listOf(h[gate].call()!!.definingClass, h[fieldAt].field()!!.type) &&
            classDefBy(call.returnType).interfaces.contains(providerType) } == true,
        "cached provider pair")
    val choiceAt = block.choiceAt
    factoryLayout.require(!h.branchesTo(choiceAt), "no branch lands on the voice choice")
    val factoryFree = freeRegister(factory, h, choiceAt, factoryLayout)

    // The prompt type: the one method of the cache that reads a file with File.canRead() returns it.
    val resolver = owner.methods.singleOrNull { method ->
        method.parameterTypes.size == 1 && method.returnType.startsWith("L") &&
            method.implementation?.instructions?.count { it.call()?.toString() == "Ljava/io/File;->canRead()Z" } == 1
    } ?: throw PatchException("Missing unique navigation audio resolver")

    val ready = owner.methods.singleOrNull { method ->
        method.returnType == "Z" && method.parameterTypes.size == 1 && method.implementation?.instructions?.any {
            it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == resolver.returnType
        } == true
    } ?: throw PatchException("Missing unique navigation audio readiness check")
    val f = ready.implementation!!.instructions.toList()
    val readyLayout = TtsLayout(ready, f)
    // The true and false returns are merged: if-ne skips the shared move of true into v0.
    readyLayout.require(ready.implementation!!.registerCount == 5 && ready.implementation!!.tryBlocks.isEmpty() && f.shape("""
        INVOKE_VIRTUAL MOVE_RESULT_OBJECT CONST_4 IF_EQZ INVOKE_DIRECT MOVE_RESULT CONST_4 IF_EQZ
        INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ SGET_OBJECT CHECK_CAST IGET_OBJECT IF_NE MOVE RETURN
    """), "audio readiness")
    val resolveRequest = owner.methods.single { f[0].call()!!.same(it) }
    val requestBody = resolveRequest.implementation!!.instructions.toList()
    TtsLayout(resolveRequest, requestBody).require(requestBody.shape("IGET_OBJECT INVOKE_DIRECT MOVE_RESULT_OBJECT RETURN_OBJECT") &&
        resolver.same(requestBody[1].call()) && f[1].regs() == listOf(4) && f[3].regs() == listOf(4) &&
        f[2].regs() == listOf(0) && (f[2] as NarrowLiteralInstruction).narrowLiteral == 0 &&
        f[6].regs() == listOf(2) && (f[6] as NarrowLiteralInstruction).narrowLiteral == 1 &&
        f[11].regs() == listOf(3) && f[11].field()?.type == f[13].field()?.type &&
        f[13].field()?.definingClass == resolver.returnType && f[13].regs() == listOf(4, 4) &&
        f[14].regs() == listOf(4, 3) && readyLayout.target(14) == 16 &&
        // Absent alert and tag mismatch return v0 (false); the other paths reach 15, which moves true into v0.
        readyLayout.target(3) == 16 && readyLayout.target(7) == 15 && readyLayout.target(10) == 15 &&
        f[7].regs() == f[5].regs() && f[10].regs() == f[9].regs() &&
        f[15].regs() == listOf(0, 2) && f[16].regs() == listOf(0) &&
        f.indices.filter { f[it].opcode.setsRegister() &&
            (f[it] as? OneRegisterInstruction)?.registerA.let { it == 0 || it == 2 } } == listOf(2, 6, 15),
        "readiness result flow", readyLayout)
    // The tag check: the prompt's voice (v4) against the online voice (v3); "ready" is where true is returned.
    val tagCheck = 14
    val readyAt = 15
    readyLayout.require(!f.branchesTo(tagCheck), "no branch lands on the voice tag check")
    val readyFree = freeRegister(ready, f, tagCheck, readyLayout)

    // The completion listener: created before the cache (new-instance into the online creation's second argument, not
    // written again before the gate) and the local creation's first parameter type. Its result method takes the
    // resolver's request type and two flags; it starts with if-eqz on the first flag, and the path for true tells the
    // cache that the prompt is done (check-cast to the cache, a call of its (request)V method, return).
    val listenerRegister = h[onlineAt].regs()[1]
    val listenerNew = (gate - 1 downTo 0).firstOrNull { h[it].opcode.setsRegister() &&
        (h[it] as? OneRegisterInstruction)?.registerA == listenerRegister }
    val listenerType = listenerNew?.let { h[it].getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type }
    factoryLayout.require(listenerNew != null && h[listenerNew].opcode == Opcode.NEW_INSTANCE && listenerType != null &&
        localFactory.parameterTypes[0].toString() == listenerType, "completion listener")
    val requestType = resolver.parameterTypes[0].toString()
    val results = classDefBy(listenerType!!).methods.filter { method ->
        method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.map { it.toString() } == listOf(requestType, "Z", "Z")
    }
    if (results.size != 1) throw PatchException("Expected one result method ($requestType, Z, Z) in $listenerType, found ${results.size}")
    val result = results.single()
    val r = result.implementation?.instructions?.toList() ?: throw PatchException("No code in $result")
    val resultLayout = TtsLayout(result, r, 0..minOf(r.size - 1, 8))
    val okRegister = result.implementation!!.registerCount - 2
    resultLayout.require(r.isNotEmpty() && r[0].opcode == Opcode.IF_EQZ && r[0].regs() == listOf(okRegister) &&
        !r.branchesTo(0) && r.target(0).let { failure ->
            failure > 1 && r.subList(1, failure).let { done ->
                done.any { it.opcode == Opcode.CHECK_CAST &&
                    it.getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type == owner.type } &&
                    done.any { it.call()?.let { call -> call.definingClass == owner.type && call.returnType == "V" &&
                        call.parameterTypes.map { p -> p.toString() } == listOf(requestType) } == true } &&
                    done.last().opcode == Opcode.RETURN_VOID
            }
        }, "result method: success first")

    // All discovery and guards finish before mutation. Synchronization, callbacks and cleanup stay as they are.
    mutableClassDefBy(listenerType).methods.single { result.same(it) }.addInstructions(0,
        "invoke-static/range { v$okRegister .. v$okRegister }, $NAVIGATION_SPEECH_CLASS->onlineResult(Z)V")
    factory.addInstructionsWithLabels(choiceAt, """
        invoke-static { v${block.choice} }, $NAVIGATION_SPEECH_CLASS->bothVoices(I)Z
        move-result v$factoryFree
        if-nez v$factoryFree, :both
    """.trimIndent(), ExternalLabel("both", factory.getInstruction(create)))
    ready.addInstructionsWithLabels(tagCheck, """
        invoke-static { v4, v3 }, $NAVIGATION_SPEECH_CLASS->localReady(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v$readyFree
        if-nez v$readyFree, :ready
    """.trimIndent(), ExternalLabel("ready", ready.getInstruction(readyAt)))
    Logger.getLogger("app.morphe.patches.mapsautomotive.NavigationTtsPatch").info(
        "Navigation speech: factory=$factory; choice v${block.choice} at $choiceAt, both " +
            "voices at $create (v$factoryFree); ready=$ready at $tagCheck, true at $readyAt (v$readyFree); " +
            "online results=$result (v$okRegister)",
    )
}
