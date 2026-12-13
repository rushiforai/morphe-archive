package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Adapted from SysAdminDoc/HushTelegram KeepTimedMediaHooks:
 * 14d96695a38e4beccb52732b4ceadb496e920dd1 and 13.4 retarget bb9f3c00421205d466b55b79ad1f50d280c53764.
 * Telegram Android/Web 13.4.6 descriptors are pinned to the 74211/74219 name tables.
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
    // These are narrowly scoped cancellation hooks, not viewer hooks:
    // Eb(MessageObject, boolean) creates/schedules the timed-media expiry callback;
    // Db(MessageObject) marks view-once media expired and schedules its removal;
    // z3(MessageObject) immediately deletes the message row from messages_v2.
    // Returning only from these three side-effect methods leaves SecretMediaViewer's
    // actual open/render path untouched for retained messages.
    m.addInstructions(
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

internal fun installTelegramTimedMediaRetentionHooks(android: Boolean) {
    val msg = if (android) "Ls07;" else "Lw07;"
    val controller = if (android) "Lx87;" else "Ld97;"
    val markPlayed = "z3"
    val track = if (android) "trackAndroid1346" else "trackWeb1346"
    val keep = if (android) "keepStoredAndroid1346" else "keepStoredWeb1346"
    // The viewer open/render path remains stock. The exact timer, view-once
    // expiry, and local message-delete callbacks are selectively bypassed for retained media.

    val openedFp = Fingerprint(custom = { m, _ ->
        val callsOpeningMarks =
            hasMethodCall(m, controller, "x3", listOf("J", "I", "J"), "V") &&
                hasMethodCall(m, controller, "y3",
                    listOf("J", "I", "Lorg/telegram/tgnet/TLRPC\$InputChannel;", "I", "J", "Z"), "V")
        m.parameterTypes.map { it.toString() } == listOf(msg, "Z") &&
            m.returnType.startsWith("L") && m.accessFlags and 0x8 == 0 &&
            callsOpeningMarks && hasMethodCall(m, msg, "l4", emptyList(), "Z")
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

    val openedMatches = requireNotNull(openedFp.matchAllOrNull()) { "timed-media opening method not found" }
    require(openedMatches.size == 1) { "Expected one timed-media opening method, found ${openedMatches.size}" }
    val opened = openedMatches.single().method
    val expirerMatches = requireNotNull(expirerFp.matchAllOrNull()) { "view-once expiry method not found" }
    require(expirerMatches.size == 1) { "Expected one view-once expiry method, found ${expirerMatches.size}" }
    val expirer = expirerMatches.single().method
    val playedMatches = requireNotNull(playedFp.matchAllOrNull()) { "markMessageContentAsRead method not found" }
    require(playedMatches.size == 1) { "Expected one markMessageContentAsRead method, found ${playedMatches.size}" }
    val played = playedMatches.single().method
    val emptyMatches = requireNotNull(emptyFp.matchAllOrNull()) { "expired-media storage runnable not found" }
    require(emptyMatches.size == 1) { "Expected one expired-media storage runnable, found ${emptyMatches.size}" }
    val empty = emptyMatches.single().method

    require(opened.parameterTypes.count { it.toString() == msg } == 1)
    require(expirer.parameterTypes.count { it.toString() == msg } == 1)
    require(played.parameterTypes.count { it.toString() == msg } == 1)

    // Retain only the exact Telegram 13.4.6 destructive expiry/read callbacks.
    // The viewer open/render methods remain stock; only timer creation, view-once
    // expiry/removal, and the immediate messages_v2 delete are skipped for tracked IDs.
    val record = track
    injectEntry(opened, opened.parameterTypes.indexOfFirst { it.toString() == msg }, record, true)
    injectEntry(expirer, expirer.parameterTypes.indexOfFirst { it.toString() == msg }, record, true)
    injectEntry(played, played.parameterTypes.indexOfFirst { it.toString() == msg }, record, false)
    injectStorageCleanup(empty, "$TIMED_MEDIA_RUNTIME->$keep(Ljava/lang/Object;)Z")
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


    require(field.name == "c") {
        "13.4.6 expired-media runnable dialog-id field changed from c:J to ${field.name}:${field.type}"
    }
    val idsField = body.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IGET_OBJECT &&
            reference?.definingClass == m.definingClass &&
            reference.name == "d" && reference.type == "Ljava/util/ArrayList;"
    }
    require(idsField) {
        "13.4.6 expired-media runnable no longer stores the message-ID list in d:ArrayList"
    }
    


    require(localCount(m) >= 1) { "13.4.6 storage cleanup has no scratch register" }
    val first = m.getInstruction(start)
    m.addInstructions(
        start,
        """
            move-object/from16 v0, p0
            invoke-static {v0}, $keepRef
            move-result v0
            if-eqz v0, :morphe_timed_media_stock
            return-void
        """.trimIndent(),
        ExternalLabel("morphe_timed_media_stock", first),
    )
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

