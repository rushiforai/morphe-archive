package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Google's client parameters: groups of settings from Google's server, one message class per group, that turn Maps'
// features on or off.
// 1. recordGoogleFlags, part of the core patch: the problem report lists the switches that are on. Every feature reads
//    its group through one holder class (qfu in 26.11.300005.E), whose getter loads the group once, puts it in a
//    volatile field and returns that field from then on. The patch passes the loaded message to GoogleFlags.loaded.
// 2. FlagRead: the read of one switch, for the patches that turn a hidden feature on.
// Required: a missing anchor, an ambiguity or an unknown layout fails the patch.

private const val GOOGLE_FLAGS = "Lapp/morphe/extension/mapsautomotive/patches/GoogleFlags;"
private const val MAP_GET = "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;"
private const val MAP_PUT = "Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
private val googleFlagsLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.GoogleFlagsPatch")

private fun unread(message: String): Nothing = throw PatchException("Google's switches: $message")

private fun Method.flagCode(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun Instruction.flagField() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun FieldReference.flagKey() = "$definingClass->$name:$type"

internal fun BytecodePatchContext.recordGoogleFlags() {
    requireExtensionMethod(GOOGLE_FLAGS, "loaded", listOf("Ljava/lang/Object;"), "V")
    val loads = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        val kept = classDef.fields.filter { AccessFlags.VOLATILE.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
            .map { "${classDef.type}->${it.name}:${it.type}" }.toSet()
        if (kept.isEmpty()) return@classDefForEach
        classDef.methods.filter { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") }.forEach { method ->
            val code = method.flagCode()
            if (code.none { memberKey(it) == MAP_GET } || code.none { memberKey(it) == MAP_PUT } ||
                code.none { it.opcode == Opcode.MONITOR_ENTER }
            ) {
                return@forEach
            }
            code.forEachIndexed { index, instruction ->
                val field = instruction.takeIf { it.opcode == Opcode.IPUT_OBJECT }?.flagField() ?: return@forEachIndexed
                if (field.type == method.returnType && field.flagKey() in kept) loads += method to index
            }
        }
    }
    val (load, index) = loads.singleOrNull() ?: unread("expected one holder that loads a group, found ${loads.joinToString { "${it.first}" }}")
    val messages = load.returnType
    if (classDefByOrNull(messages)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } != true) unread("$messages is not an interface")
    val code = load.flagCode()
    if (index + 1 in jumpTargets(load, code)) unread("a jump leads behind the load in $load")
    val register = (code[index] as TwoRegisterInstruction).registerA
    mutableMethodOf(load).addInstructions(
        index + 1,
        "invoke-static/range { v$register .. v$register }, $GOOGLE_FLAGS->loaded(Ljava/lang/Object;)V",
    )
    googleFlagsLogger.info("Google's switches: the groups loaded in $load go through GoogleFlags.loaded")
}

/** One read of a switch: [method] reads [field] at [index]. */
internal class FlagRead(val method: Method, val index: Int, val field: FieldReference)

/** The one switch [method] reads: a boolean of a message, right after the cast to its class. Null when there is none. */
internal fun flagReadOf(method: Method): FlagRead? {
    val code = method.flagCode()
    val index = code.indices.filter { code[it].opcode == Opcode.IGET_BOOLEAN }.singleOrNull() ?: return null
    return flagReadAt(method, code, index)
}

internal fun flagReadAt(method: Method, code: List<Instruction>, index: Int): FlagRead? {
    val field = code[index].takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.flagField() ?: return null
    val cast = code.getOrNull(index - 1)?.takeIf { it.opcode == Opcode.CHECK_CAST } ?: return null
    val type = ((cast as ReferenceInstruction).reference as TypeReference).type
    val message = (code[index] as TwoRegisterInstruction).registerB
    return if (type == field.definingClass && (cast as OneRegisterInstruction).registerA == message) FlagRead(method, index, field) else null
}

/**
 * Passes each switch through its [hooks] method, (Z)Z: "class;->method". Everything is checked before a method changes:
 * Maps must read each switch only once, and no jump may lead behind the read.
 */
internal fun BytecodePatchContext.passFlagReads(feature: String, hooks: Map<FlagRead, String>) {
    val keys = hooks.keys.map { it.field.flagKey() }
    if (keys.toSet().size != keys.size) throw PatchException("$feature: the same switch twice: $keys")
    val messages = hooks.keys.map { it.field.definingClass }.toSet()
    val uses = mutableMapOf<String, Int>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                val key = instruction.flagField()?.takeIf { it.definingClass in messages }?.flagKey()
                if (key != null && key in keys) uses[key] = (uses[key] ?: 0) + 1
            }
        }
    }
    keys.forEach { if (uses[it] != 1) throw PatchException("$feature: expected one read of $it, found ${uses[it] ?: 0}") }
    hooks.keys.forEach { read ->
        if (read.index + 1 in jumpTargets(read.method, read.method.flagCode())) {
            throw PatchException("$feature: a jump leads behind the read of ${read.field.flagKey()} in ${read.method}")
        }
    }
    hooks.forEach { (read, hook) ->
        val register = (read.method.flagCode()[read.index] as TwoRegisterInstruction).registerA
        mutableMethodOf(read.method).addInstructions(
            read.index + 1,
            """
                invoke-static/range { v$register .. v$register }, $hook(Z)Z
                move-result v$register
            """.trimIndent(),
        )
        googleFlagsLogger.info("$feature: ${read.field.flagKey()} in ${read.method} goes through $hook")
    }
}
