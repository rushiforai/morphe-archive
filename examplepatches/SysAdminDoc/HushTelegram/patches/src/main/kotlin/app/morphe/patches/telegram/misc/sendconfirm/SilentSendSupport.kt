/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val SILENT_SEND = "$EXTENSION_PACKAGE/misc/SilentSend;"
private const val FLAGS = "Landroid/content/SharedPreferences;"
private const val KEY = "Ljava/lang/String;"
private const val SILENT_ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
/** What Telegram puts in front of a chat's ID to name its flag for sending without a sound. */
private const val SILENT_KEY = "silent_"
internal const val FLAG_READ = "$FLAGS->getBoolean(${KEY}Z)Z"
/** The read R8 moved into a helper of its own, which joins the key from its two parts first. */
internal val JOINED_READ = listOf(KEY, "J", FLAGS, "Z")
internal const val SILENT_READ = "$SILENT_SEND->send($FLAGS${KEY}I)Z"
internal const val SILENT_JOINED = "$SILENT_SEND->joined(${KEY}J${FLAGS}I)Z"
internal const val SILENT_BELL = "$SILENT_SEND->bell($FLAGS${KEY}I)Z"

/** What a send stores the flag in: the message itself, a forward's request and a game's. */
internal val SILENT_STORES = listOf(
    "Lorg/telegram/tgnet/TLRPC\$Message;->silent:Z",
    "Lorg/telegram/tgnet/TLRPC\$TL_messages_forwardMessages;->silent:Z",
    "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendMedia;->silent:Z",
)

/** How far after the read its answer is stored. The store is reached through a test and a constant, with a few moves between. */
private const val STORE_WITHIN = 12

/**
 * One read of a chat's flag. The call is held as the instruction itself, since the questions this
 * patch asks go into the chat bar too and move what comes after them.
 */
internal class SilentRead(val method: MutableMethod, val call: Instruction, val hook: String, val store: String)

/**
 * Send without sound: every place a send reads the chat's flag, and the chat bar's read for its
 * bell, or [missing], why this build can't take it and nothing to hook.
 */
internal class SilentSendSite(val reads: List<SilentRead>, val missing: String?) {
    /** The same swaps on copies, so a smali problem refuses before the app is touched. */
    fun rehearse() = each { method, at -> swap(MutableMethod(ImmutableMethod.of(method)), at) }

    fun apply() = each(::swap)

    private fun each(change: (MutableMethod, List<Pair<Int, String>>) -> Unit) {
        for ((method, reads) in reads.groupBy { it.method }) {
            val body = method.controlBody()
            change(method, reads.map { read -> body.indexOfFirst { it === read.call } to read.hook })
        }
    }

    /**
     * Swaps each call for the extension's, with the same registers in the same order and at the same
     * index, so every branch and try block around it stays as Telegram built it.
     */
    private fun swap(target: MutableMethod, reads: List<Pair<Int, String>>) {
        for ((at, hook) in reads) {
            if (at < 0) throw PatchException("a read of the chat's silent flag moved")
            val call = target.controlBody()[at]
            val registers = call.namedRegisters()
            target.replaceInstruction(at, if (call is RegisterRangeInstruction)
                "invoke-static/range {v${registers.first()} .. v${registers.last()}}, $hook"
            else "invoke-static {${registers.joinToString { "v$it" }}}, $hook")
        }
    }
}

/**
 * Telegram keeps "silent_<chat>" in its notification settings and SendMessagesHelper reads it into the
 * message, the forward or the game it's about to send. On 13.4.6 those are one read, one read and
 * three. The send reads the flag once more for its log, a long way from any store, and that one stays.
 * The chat bar reads it into a field of its own, which its bell is drawn from.
 */
internal fun BytecodePatchContext.resolveSilentSend(): SilentSendSite {
    // The extension's side first: a build without it is broken, not a Telegram that changed.
    requireStatusMethod("sendSilently")
    controlHook(SILENT_SEND, "send", listOf(FLAGS, KEY, "I"), "Z")
    controlHook(SILENT_SEND, "joined", listOf(KEY, "J", FLAGS, "I"), "Z")
    controlHook(SILENT_SEND, "bell", listOf(FLAGS, KEY, "I"), "Z")
    return try {
        val sends = silentReads(SEND_HELPER, "Telegram's sender") { it in SILENT_STORES }
        for (store in SILENT_STORES) silentShape(sends.any { it.store == store },
            "nothing stores a chat's silent flag in ${store.substringAfterLast('$').substringBefore(';')} any more")
        val bells = silentReads(SILENT_ENTER_VIEW, "the chat bar") { it.startsWith("$SILENT_ENTER_VIEW->") }
        silentShape(bells.size == 1, "the chat bar's bell is missing or ambiguous (${bells.size})")
        val bell = bells.single()
        silentShape(bell.hook == SILENT_READ, "the chat bar reads its bell's flag another way")
        SilentSendSite(sends + SilentRead(bell.method, bell.call, SILENT_BELL, bell.store), null)
    } catch (unfit: PatchException) {
        SilentSendSite(emptyList(), unfit.message)
    }
}

/** Each read of a chat's flag in [owner] whose answer goes into a field [kept] says yes to. */
private fun BytecodePatchContext.silentReads(owner: String, what: String, kept: (String) -> Boolean): List<SilentRead> {
    val methods = tgMutableClassDefByOrNull(owner)?.methods ?: throw PatchException("$what is missing")
    return methods.flatMap { method ->
        val body = method.controlBody()
        if (body.none { it.controlString() == SILENT_KEY }) emptyList()
        else body.indices.mapNotNull { at ->
            val hook = if (body[at].controlRef() == FLAG_READ) SILENT_READ else if (joinsAndReads(body[at])) SILENT_JOINED else return@mapNotNull null
            val answer = body.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT }?.namedRegisters()?.single() ?: return@mapNotNull null
            // Stored as it is, or tested first and then stored as a constant.
            val used = body.getOrNull(at + 2)?.takeIf {
                it.opcode in listOf(Opcode.IPUT_BOOLEAN, Opcode.IF_NEZ, Opcode.IF_EQZ) && it.namedRegisters().first() == answer
            } ?: return@mapNotNull null
            val near = if (used.opcode == Opcode.IPUT_BOOLEAN) listOf(used) else body.subList(at + 3, minOf(body.size, at + 3 + STORE_WITHIN))
            val store = near.firstOrNull { it.opcode == Opcode.IPUT_BOOLEAN && it.controlField() != null && kept(it.controlRef()!!) }
                ?: return@mapNotNull null
            SilentRead(method, body[at], hook, store.controlRef()!!)
        }
    }
}

/** Whether [call] is R8's helper: static, taking the key's two parts, the flags and the fallback, with one read in it. */
private fun BytecodePatchContext.joinsAndReads(call: Instruction): Boolean {
    if (call.opcode != Opcode.INVOKE_STATIC && call.opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val helper = call.call()?.takeIf { it.returnType == "Z" && it.origParameterTypes == JOINED_READ } ?: return false
    val method = tgClassDefByOrNull(helper.definingClass)?.methods?.singleOrNull {
        it.name == helper.name && it.returnType == "Z" && it.origParameterTypes == JOINED_READ && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: return false
    return method.controlBody().count { it.controlRef() == FLAG_READ } == 1
}

/** Throws [why] as it stands, which the patch's warning quotes. */
private fun silentShape(ok: Boolean, why: String) {
    if (!ok) throw PatchException(why)
}
