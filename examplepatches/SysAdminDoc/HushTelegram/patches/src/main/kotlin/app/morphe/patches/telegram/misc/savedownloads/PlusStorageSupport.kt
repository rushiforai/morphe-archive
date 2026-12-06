/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val STORAGE_PLUS_ROWS = "$STORAGE_FOLDER->plusRowsHidden(I)Z"

/** Plus Messenger's row fields for Use external main folder, Use Telegram data path and Move files now. */
private val PLUS_STORAGE_ROWS = setOf("useExternalStorageRow", "useTelegramDataPathRow", "migrateFilesRow")
/** The preference behind Use external main folder, which Plus turns off at startup when its build check says so. */
private const val PLUS_STORAGE_PREFERENCE = "useExternalStorage"

/** One place Plus reads its build check for the storage rows: the method and the check's move-result. */
internal class PlusStorageSite(val owner: String, val method: Method, val answer: Int)

/**
 * Plus Messenger's storage folder rows, or [missing], why they stay hidden. [gate] is Plus's build
 * check, the static method each site calls.
 */
internal class PlusStoragePlan(val sites: List<PlusStorageSite>, val gate: String?, val missing: String?) {
    /** Each site's answer goes past the extension before Plus branches on it, on the app's methods or on what [into] makes of them. */
    fun apply(context: BytecodePatchContext, into: (MutableMethod) -> MutableMethod = { it }) {
        for ((key, group) in sites.groupBy { it.owner to it.method.toString() }) {
            val owner = context.tgMutableClassDefBy(key.first)
            val stock = group.first().method
            val method = into(owner.methods.single {
                it.name == stock.name && it.parameterTypes.map(Any::toString) == stock.parameterTypes.map(Any::toString) &&
                    it.returnType == stock.returnType
            })
            // From the last site up, so the earlier indexes still hold.
            for (site in group.sortedByDescending { it.answer }) {
                val register = method.controlBody()[site.answer].namedRegisters().single()
                method.addInstructions(site.answer + 1, """
                    invoke-static/range {v$register .. v$register}, $STORAGE_PLUS_ROWS
                    move-result v$register
                """)
            }
        }
    }

    /** The same inserts on copies, so a smali problem refuses before the app is touched. */
    fun rehearse(context: BytecodePatchContext) = apply(context) { MutableMethod(ImmutableMethod.of(it)) }

    companion object {
        fun missing(why: String) = PlusStoragePlan(emptyList(), null, why)
    }
}

internal fun BytecodePatchContext.requirePlusStorageRuntime() {
    controlHook(STORAGE_FOLDER, "plusRowsHidden", listOf("I"), "Z")
}

/** A static `()Z` call whose answer the next instruction takes and the one after branches on, reached only from that move. */
private fun gateAt(body: List<Instruction>, flow: ControlFlow, at: Int): Triple<String, Int, Int>? {
    val call = body[at].call() ?: return null
    if (body[at].opcode != Opcode.INVOKE_STATIC || call.parameterTypes.isNotEmpty() || call.returnType != "Z") return null
    val move = body.getOrNull(at + 1) ?: return null
    val branch = body.getOrNull(at + 2) ?: return null
    if (move.opcode != Opcode.MOVE_RESULT || (branch.opcode != Opcode.IF_NEZ && branch.opcode != Opcode.IF_EQZ)) return null
    if (branch.namedRegisters() != move.namedRegisters()) return null
    // Nothing may land between the answer and its branch, or the hook would be skipped on that path.
    if (flow.normal.indices.any { from -> from != at + 1 && at + 2 in flow.normal[from] } || flow.exceptional.any { at + 2 in it }) return null
    val target = flow.normal[at + 2].singleOrNull { it != at + 3 } ?: return null
    return Triple(call.toString(), at + 1, target)
}

private fun Instruction.rowName(): String? = controlField()?.name?.takeIf { it in PLUS_STORAGE_ROWS }
private fun Instruction.rowString(): String? = controlString()?.takeIf { it in PLUS_STORAGE_ROWS }

/**
 * Plus Messenger keeps Use external main folder, Use Telegram data path and Move files now (Plus
 * Settings > Shared Media) behind one build check, which answers yes for its Play build: installed
 * by the Play Store, or any APK whose version code ends in 0 or 7, the one APKMirror carries among
 * them (#125, #7). Its beta APK keeps them. The check reads the same at seven places, and each one
 * gets the switch's say:
 *
 * - the settings screen sets each row's position to -1 when the check says yes (three rows),
 * - its settings search leaves out the first two rows the same way,
 * - the method the screen runs after Use external main folder changes, which counts the files Move
 *   files now would move, returns early,
 * - and at startup Plus turns its useExternalStorage preference off when All files access is off
 *   or the check says yes, which would undo the first row on every launch.
 *
 * Nothing else reading the check changes. Null when the app has no such rows, as Telegram doesn't.
 */
internal fun BytecodePatchContext.resolvePlusStorageRows(): PlusStoragePlan? {
    val screens = mutableListOf<ClassDef>()
    forEachClassMentioning(Mention.member("useExternalStorageRow")) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        if (cls.fields.any { it.name == "useExternalStorageRow" && it.type == "I" }) screens += cls
    }
    val screen = screens.singleOrNull() ?: return if (screens.isEmpty()) null
        else PlusStoragePlan.missing("Plus's storage rows are in ${screens.size} classes")
    val sites = mutableListOf<Pair<String, PlusStorageSite>>()

    // The rows: the check's yes jumps to `move vX, -1` and the row's iput right after it.
    val rows = mutableListOf<String>()
    var refresh: String? = null
    for (method in screen.methods) {
        val body = method.controlBody()
        if (body.isEmpty()) continue
        val flow = ControlFlow.of(method)
        for (at in body.indices) {
            val (gate, answer, target) = gateAt(body, flow, at) ?: continue
            if (body[at + 2].opcode != Opcode.IF_NEZ) continue
            val row = body.getOrNull(target + 1)?.takeIf { body[target].opcode == Opcode.MOVE && it.opcode == Opcode.IPUT }?.rowName() ?: continue
            rows += row
            sites += gate to PlusStorageSite(screen.type, method, answer)
        }
        // The screen's change handler: Use external main folder's row redrawn, then the count of files to move.
        for (at in 0 until body.size - 1) {
            if (body[at].opcode != Opcode.IGET || body[at].controlField()?.name != "useExternalStorageRow") continue
            val next = (at + 1..minOf(at + 3, body.size - 1)).map { body[it].call() }.firstOrNull {
                it != null && it.definingClass == screen.type && it.parameterTypes.isEmpty() && it.returnType == "V"
            } ?: continue
            if (refresh == null || refresh == next.name) refresh = next.name else return PlusStoragePlan.missing("Plus's file move count changed")
        }
    }
    if (rows.sorted() != PLUS_STORAGE_ROWS.sorted()) return PlusStoragePlan.missing("Plus's storage rows changed (${rows.size} places)")

    // The count of files to move, which skips itself when the check says yes.
    val counter = screen.methods.filter { it.name == refresh && it.parameterTypes.isEmpty() && it.returnType == "V" }
    val counts = counter.flatMap { method ->
        val body = method.controlBody()
        val flow = ControlFlow.of(method)
        body.indices.mapNotNull { at -> gateAt(body, flow, at)?.let { (gate, answer, _) -> gate to PlusStorageSite(screen.type, method, answer) } }
    }
    if (counter.size != 1 || counts.size != 1) return PlusStoragePlan.missing("Plus's file move count changed")
    sites += counts

    // The settings search: an entry built only when the check says no, naming the row it opens.
    var search = 0
    forEachClassMentioning(Mention.string("useExternalStorageRow")) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/") || cls.type == screen.type) return@forEachClassMentioning
        for (method in cls.methods) {
            val body = method.controlBody()
            if (body.isEmpty()) continue
            val flow = ControlFlow.of(method)
            for (at in body.indices) {
                val (gate, answer, target) = gateAt(body, flow, at) ?: continue
                if (body[at + 2].opcode != Opcode.IF_NEZ || target <= at + 3) continue
                if ((at + 3 until target).none { body[it].rowString() != null }) continue
                search++
                sites += gate to PlusStorageSite(cls.type, method, answer)
            }
        }
    }
    if (search !in 1..PLUS_STORAGE_ROWS.size) return PlusStoragePlan.missing("Plus's settings search for its storage rows changed ($search places)")

    // Startup: no All files access, or the check, turns the preference off.
    var startup = 0
    forEachClassMentioning(Mention.string(PLUS_STORAGE_PREFERENCE) and Mention.reference(STORAGE_MANAGER_CHECK)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (method in cls.methods) {
            val body = method.controlBody()
            if (body.isEmpty()) continue
            val flow = ControlFlow.of(method)
            for (at in body.indices) {
                val (gate, answer, _) = gateAt(body, flow, at) ?: continue
                val window = (maxOf(0, at - 4) until at).toList()
                if (window.none { body[it].controlRef() == STORAGE_MANAGER_CHECK } || window.none { body[it].controlString() == PLUS_STORAGE_PREFERENCE }) continue
                startup++
                sites += gate to PlusStorageSite(cls.type, method, answer)
            }
        }
    }
    if (startup != 1) return PlusStoragePlan.missing("Plus's storage folder check at startup changed ($startup places)")

    val gate = sites.map { it.first }.toSet().singleOrNull() ?: return PlusStoragePlan.missing("Plus's storage rows answer to different checks")
    return PlusStoragePlan(sites.map { it.second }, gate, null)
}
