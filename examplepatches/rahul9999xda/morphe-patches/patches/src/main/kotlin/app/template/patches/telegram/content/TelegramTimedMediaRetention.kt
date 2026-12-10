package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.BitSet

/*
 * Adapted from SysAdminDoc/HushTelegram KeepTimedMediaHooks:
 * 14d96695a38e4beccb52732b4ceadb496e920dd1 and 13.4 retarget bb9f3c00421205d466b55b79ad1f50d280c53764.
 * Android/Web 13.4.4 descriptors are pinned to upstream 74071/74079 name tables.
 * The control-flow/register-liveness analysis is adapted from SysAdminDoc RegisterLiveness.kt,
 * including commit e35f2cbedb59b94bd041b60ca14a990b63ba36f0.
 */
private const val TIMED_MEDIA_QUERY =
    "SELECT data, mid, date, uid, custom_params FROM messages_v2 WHERE mid IN ("
private const val TIMED_MEDIA_RUNTIME =
    "Lapp/template/extension/telegram/TelegramAntiDisappearingRuntime;"

private fun hasMethodCall(m: Method, owner: String, name: String, params: List<String>, result: String) =
    m.implementation?.instructions?.any { i ->
        val r = (i as? ReferenceInstruction)?.reference as? MethodReference
        r?.definingClass == owner && r.name == name &&
            r.parameterTypes.map { it.toString() } == params && r.returnType == result
    } == true

private fun hasForceExpiredWrite(m: Method, owner: String) =
    m.implementation?.instructions?.any { i ->
        val r = (i as? ReferenceInstruction)?.reference as? FieldReference
        i.opcode == Opcode.IPUT_BOOLEAN && r?.definingClass == owner && r.name == "I0" && r.type == "Z"
    } == true

private fun width(t: String) = if (t == "J" || t == "D") 2 else 1
private fun paramRegister(m: Method, index: Int): String =
    "p${(if (m.accessFlags and 0x8 == 0) 1 else 0) + m.parameterTypes.take(index).sumOf { width(it.toString()) }}"
private fun localCount(m: Method): Int =
    m.implementation!!.registerCount - (if (m.accessFlags and 0x8 == 0) 1 else 0) -
        m.parameterTypes.sumOf { width(it.toString()) }

private fun injectEntry(m: MutableMethod, parameter: Int, helper: String, objectReturn: Boolean) {
    require(m.implementation != null && m.implementation!!.instructions.isNotEmpty())
    require(localCount(m) >= 1) { "Timed-media target ${m.definingClass}->${m.name} has no scratch register" }
    val first = m.getInstruction(0)
    val result = if (objectReturn) "const/4 v0, 0x0\nreturn-object v0" else "return-void"
    m.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, ${paramRegister(m, parameter)}
            invoke-static {v0}, $TIMED_MEDIA_RUNTIME->$helper(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :morphe_timed_media_stock
            $result
        """.trimIndent(),
        ExternalLabel("morphe_timed_media_stock", first),
    )
}

context(_: BytecodePatchContext)
internal fun installTelegramTimedMediaRetentionHooks(android: Boolean) {
    val msg = if (android) "Lzz6;" else "Le07;"
    val controller = if (android) "Le87;" else "Ll87;"
    val markOpened = if (android) "x3" else "y3"
    val markPlayed = if (android) "y3" else "z3"
    val hold = if (android) "holdAndroid" else "holdWeb"
    val keep = if (android) "keepStoredAndroid" else "keepStoredWeb"

    val openedFp = Fingerprint(custom = { m, _ ->
        m.parameterTypes.map { it.toString() } == listOf(msg, "Z") &&
            m.returnType.startsWith("L") && m.accessFlags and 0x8 == 0 &&
            hasMethodCall(m, controller, markOpened,
                listOf("J", "I", "Lorg/telegram/tgnet/TLRPC\$InputChannel;", "I", "J", "Z"), "V") &&
            hasMethodCall(m, msg, "l4", emptyList(), "Z")
    })
    val expirerFp = Fingerprint(custom = { m, _ ->
        m.parameterTypes.count { it.toString() == msg } == 1 && m.returnType.startsWith("L") &&
            hasMethodCall(m, controller, "T", listOf("I", "J"), "J") && hasForceExpiredWrite(m, msg)
    })
    val playedFp = Fingerprint(definingClass = controller, name = markPlayed, returnType = "V", parameters = listOf(msg))
    val emptyFp = Fingerprint(name = "run", returnType = "V", parameters = emptyList(), custom = { m, _ ->
        val ins = m.implementation?.instructions?.toList().orEmpty()
        m.accessFlags and 0x8 == 0 &&
            ins.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == TIMED_MEDIA_QUERY } &&
            ins.any {
                val f = (it as? ReferenceInstruction)?.reference as? FieldReference
                it.opcode == Opcode.IGET_WIDE && f?.definingClass == m.definingClass && f.type == "J"
            }
    })

    val openedMatches = requireNotNull(openedFp.matchAllOrNull()) { "13.4.4 timed-media opening method not found" }
    require(openedMatches.size == 1) { "Expected one timed-media opening method, found ${openedMatches.size}" }
    val opened = openedMatches.single().method
    val expirerMatches = requireNotNull(expirerFp.matchAllOrNull()) { "13.4.4 view-once expiry method not found" }
    require(expirerMatches.size == 1) { "Expected one view-once expiry method, found ${expirerMatches.size}" }
    val expirer = expirerMatches.single().method
    val playedMatches = requireNotNull(playedFp.matchAllOrNull()) { "13.4.4 markMessageContentAsRead method not found" }
    require(playedMatches.size == 1) { "Expected one markMessageContentAsRead method, found ${playedMatches.size}" }
    val played = playedMatches.single().method
    val emptyMatches = requireNotNull(emptyFp.matchAllOrNull()) { "13.4.4 expired-media storage runnable not found" }
    require(emptyMatches.size == 1) { "Expected one expired-media storage runnable, found ${emptyMatches.size}" }
    val empty = emptyMatches.single().method

    require(opened.parameterTypes.count { it.toString() == msg } == 1)
    require(expirer.parameterTypes.count { it.toString() == msg } == 1)
    require(played.parameterTypes.count { it.toString() == msg } == 1)

    injectEntry(opened, opened.parameterTypes.indexOfFirst { it.toString() == msg }, hold, true)
    injectEntry(expirer, expirer.parameterTypes.indexOfFirst { it.toString() == msg }, hold, true)
    injectEntry(played, played.parameterTypes.indexOfFirst { it.toString() == msg }, hold, false)
    injectStorageCleanup(empty, "$TIMED_MEDIA_RUNTIME->$keep(J)Z")
}

private fun injectStorageCleanup(m: MutableMethod, keepRef: String) {
    require(m.parameterTypes.isEmpty() && m.accessFlags and 0x8 == 0) { "Storage target is no longer instance run()V" }
    val body = m.implementation!!.instructions.toList()
    val queries = body.indices.filter {
        ((body[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == TIMED_MEDIA_QUERY
    }
    val switches = body.indices.filter { body[it].opcode == Opcode.PACKED_SWITCH || body[it].opcode == Opcode.SPARSE_SWITCH }
    require(queries.size == 1) { "Expected one expired-media SQL query, found ${queries.size}" }
    require(switches.size == 1) { "Expected one expired-media switch, found ${switches.size}" }

    val flow = TimedFlow.of(m)
    val query = queries.single()
    val switch = switches.single()
    val start = flow.normal[switch].filter { it in (switch + 1)..query }.maxOrNull()
        ?: error("Expired-media SQL query is not a switch arm")
    require((start until query).all { body[it] !is OffsetInstruction && body[it].opcode.canContinue() } &&
        body.indices.none { from ->
            from !in start until query && (flow.normal[from] + flow.exceptional[from]).any { it in (start + 1)..query }
        }) { "Expired-media cleanup arm is no longer straight-line code" }

    val fields = body.mapNotNull { i ->
        val f = (i as? ReferenceInstruction)?.reference as? FieldReference
        f?.takeIf { i.opcode == Opcode.IGET_WIDE && it.definingClass == m.definingClass && it.type == "J" }
    }.distinctBy { it.toString() }
    require(fields.size == 1) { "Expected one runnable-owned long chat-id field, found ${fields.size}" }
    val field = fields.single()
    val fieldRef = "${field.definingClass}->${field.name}:J"

    val liveness = TimedLiveness.of(m)
    val live = liveness.liveInto(start).toMutableSet()
    if (start > 0) flow.exceptional[start - 1].forEach { live += liveness.liveInto(it) }
    val locals = m.implementation!!.registerCount - 1
    val free = (0 until minOf(locals, 16)).filter { it !in live }
    val pair = free.firstOrNull { it + 1 in free }
    val holder = free.firstOrNull { pair != null && it != pair && it != pair + 1 }

    val chosenPair: Int
    val chosenHolder: Int
    val load: String
    if (pair != null && holder != null) {
        chosenPair = pair
        chosenHolder = holder
        load = "move-object/from16 v$holder, p0\niget-wide v$pair, v$holder, $fieldRef"
    } else {
        val held = heldChatId(m, switch, start, fieldRef, flow)
        val answer = (0 until minOf(locals, 256)).firstOrNull { it !in live && it != held && it != held?.plus(1) }
        require(held != null && answer != null) { "No safe chat-id pair/result register at storage cleanup" }
        chosenPair = held
        chosenHolder = answer
        load = ""
    }
    val first = m.getInstruction(start)
    m.addInstructionsWithLabels(
        start,
        """
            $load
            invoke-static/range {v$chosenPair .. v${chosenPair + 1}}, $keepRef
            move-result v$chosenHolder
            if-eqz v$chosenHolder, :morphe_timed_media_stock
            return-void
        """.trimIndent(),
        ExternalLabel("morphe_timed_media_stock", first),
    )
}

private fun heldChatId(m: MutableMethod, switch: Int, start: Int, fieldRef: String, flow: TimedFlow): Int? {
    val body = flow.instructions
    if ((0 until switch).any { body[it] is OffsetInstruction || !body[it].opcode.canContinue() || flow.exceptional[it].isNotEmpty() }) return null
    if (body.indices.any { from -> from != switch && start in flow.normal[from] + flow.exceptional[from] }) return null
    val self = m.implementation!!.registerCount - 1
    fun writes(at: Int, register: Int): Boolean {
        val i = body[at]
        if (!i.opcode.setsRegister()) return false
        val dest = i.namedRegisters().firstOrNull()
        return dest == register || (i.opcode.setsWideRegister() && dest == register - 1)
    }
    val reads = (0 until switch).filter { at ->
        val f = (body[at] as? ReferenceInstruction)?.reference as? FieldReference
        body[at].opcode == Opcode.IGET_WIDE && f?.toString() == fieldRef
    }
    val at = reads.singleOrNull() ?: return null
    val regs = body[at].namedRegisters()
    if (regs.size < 2) return null
    val pair = regs[0]
    val holder = regs[1]
    val copied = (at - 1 downTo 0).firstOrNull { writes(it, holder) }
    val isThis = holder == self && copied == null
    val isCopy = copied != null &&
        body[copied].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
        body[copied].namedRegisters() == listOf(holder, self) &&
        (copied + 1 until at).none { writes(it, self) }
    if (!isThis && !isCopy) return null
    if ((at + 1..switch).any { writes(it, pair) || writes(it, pair + 1) }) return null
    return pair
}

private fun Instruction.namedRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private class TimedFlow private constructor(
    val instructions: List<Instruction>,
    val normal: Array<List<Int>>,
    val exceptional: Array<List<Int>>,
) {
    companion object {
        private val payloads = setOf(Opcode.PACKED_SWITCH_PAYLOAD, Opcode.SPARSE_SWITCH_PAYLOAD, Opcode.ARRAY_PAYLOAD)
        private val switches = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)
        fun of(m: Method): TimedFlow {
            val impl = requireNotNull(m.implementation)
            val ins = impl.instructions.toList()
            val count = ins.size
            val addresses = IntArray(count + 1)
            val indexAt = HashMap<Int, Int>(count * 2)
            for (i in 0 until count) {
                indexAt[addresses[i]] = i
                addresses[i + 1] = addresses[i] + ins[i].codeUnits
            }
            fun target(from: Int, offset: Int) =
                indexAt[addresses[from] + offset] ?: error("Timed-media branch lands between instructions")
            val normal = Array(count) { mutableListOf<Int>() }
            for (i in 0 until count) {
                val instruction = ins[i]
                val opcode = instruction.opcode
                val out = normal[i]
                when {
                    opcode in payloads -> Unit
                    opcode in switches -> {
                        val payload = ins[target(i, (instruction as OffsetInstruction).codeOffset)] as SwitchPayload
                        payload.switchElements.forEach { out += target(i, it.offset) }
                        if (i + 1 < count) out += i + 1
                    }
                    opcode == Opcode.FILL_ARRAY_DATA -> if (i + 1 < count) out += i + 1
                    instruction is OffsetInstruction -> {
                        out += target(i, instruction.codeOffset)
                        if (opcode.canContinue() && i + 1 < count) out += i + 1
                    }
                    opcode.canContinue() -> if (i + 1 < count) out += i + 1
                }
            }
            val exceptional = Array(count) { mutableListOf<Int>() }
            impl.tryBlocks.forEach { block ->
                val start = block.startCodeAddress
                val end = start + block.codeUnitCount
                val handlers = block.exceptionHandlers.map {
                    indexAt[it.handlerCodeAddress] ?: error("Timed-media handler lands between instructions")
                }
                for (i in 0 until count) if (addresses[i] >= start && addresses[i] < end) exceptional[i] += handlers
            }
            return TimedFlow(ins, Array(count) { normal[it] }, Array(count) { exceptional[it] })
        }
    }
}

private class TimedLiveness private constructor(private val liveIn: Array<BitSet>) {
    fun liveInto(index: Int): Set<Int> {
        val result = mutableSetOf<Int>()
        var register = liveIn[index].nextSetBit(0)
        while (register >= 0) {
            result += register
            register = liveIn[index].nextSetBit(register + 1)
        }
        return result
    }
    companion object {
        fun of(m: Method): TimedLiveness {
            val flow = TimedFlow.of(m)
            val count = flow.instructions.size
            val use = Array(count) { BitSet() }
            val def = Array(count) { BitSet() }
            for (i in 0 until count) {
                val ins = flow.instructions[i]
                val opcode = ins.opcode
                val name = opcode.name.lowercase()
                val wide = "wide" in name || "long" in name || "double" in name
                val twoAddress = name.endsWith("/2addr") || name.endsWith("_2addr")
                val plainWrite = opcode.setsRegister() && !twoAddress && opcode != Opcode.CHECK_CAST
                ins.namedRegisters().forEachIndexed { position, register ->
                    if (position == 0 && opcode.setsRegister()) {
                        def[i].set(register)
                        if (opcode.setsWideRegister()) def[i].set(register + 1)
                        if (plainWrite) return@forEachIndexed
                    }
                    use[i].set(register)
                    if (wide) use[i].set(register + 1)
                }
            }
            val live = Array(count) { BitSet() }
            var changed = true
            while (changed) {
                changed = false
                for (i in count - 1 downTo 0) {
                    val next = BitSet()
                    flow.normal[i].forEach { next.or(live[it]) }
                    next.andNot(def[i])
                    flow.exceptional[i].forEach { next.or(live[it]) }
                    next.or(use[i])
                    if (next != live[i]) {
                        live[i] = next
                        changed = true
                    }
                }
            }
            return TimedLiveness(live)
        }
    }
}
