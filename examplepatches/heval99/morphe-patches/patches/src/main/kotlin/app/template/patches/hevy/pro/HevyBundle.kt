package app.template.patches.hevy.pro

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import java.security.MessageDigest

internal const val HEVY_BUNDLE = "assets/index.android.bundle"
private const val SHA1_FOOTER_SIZE = 20

/**
 * Changes the app's script: [edits] gives new bytes by file offset, each as long as what it replaces. Every patch goes
 * through here, and each one reads the file as the patch before it left it, so they add up in any combination.
 *
 * The last 20 bytes are a SHA-1 of everything before them. Hermes does not seem to check it at load, but it is recomputed
 * so the bundle stays self-consistent for anything that does.
 */
internal fun ResourcePatchContext.editHevyBundle(edits: (HermesBytecode) -> Map<Int, ByteArray>) {
    val bundle = get(HEVY_BUNDLE)
    if (!bundle.exists()) {
        throw PatchException(
            "$HEVY_BUNDLE not found. The Hermes bundle lives in the base split: patch a " +
                "merged APK (APKEditor m) rather than a single split.",
        )
    }
    val bytes = bundle.readBytes()
    edits(HermesBytecode(bytes)).forEach { (offset, code) -> code.copyInto(bytes, destinationOffset = offset) }
    val footer = bytes.size - SHA1_FOOTER_SIZE
    MessageDigest.getInstance("SHA-1").digest(bytes.copyOfRange(0, footer)).copyInto(bytes, destinationOffset = footer)
    bundle.writeBytes(bytes)
}

/** The one function called [name]. */
internal fun HermesBytecode.functionNamed(name: String): HermesBytecode.Function {
    val ids = stringIds(name).toSet()
    val matches = functions.filter { it.nameId in ids }
    val function = matches.singleOrNull()
        ?: throw PatchException("Expected exactly one Hermes function \"$name\", found ${matches.map { "#${it.id}" }}")
    requireOwnCode(function, name)
    return function
}

/** Hermes can share one body between functions; rewriting it would change the others too. */
internal fun HermesBytecode.requireOwnCode(function: HermesBytecode.Function, what: String) {
    if (functions.count { it.offset == function.offset } != 1) {
        throw PatchException("$what #${function.id} shares its bytecode with another function")
    }
}

/** The new functions below are written in v99 instructions only. */
internal fun HermesBytecode.requireVersion99() {
    if (version != 99) throw PatchException("This patch knows Hermes bytecode version 99 only, the app has $version")
}

/** The id of [value] as an instruction holds it (little-endian, [width] bytes). */
internal fun HermesBytecode.operand(value: String, width: Int): String {
    val id = stringIds(value).singleOrNull() ?: throw PatchException("Expected exactly one \"$value\" in the Hermes string table")
    if (width < 4 && id ushr (8 * width) != 0) throw PatchException("\"$value\" has string id $id, more than $width bytes")
    return (0 until width).joinToString(" ") { "%02x".format((id ushr (8 * it)) and 0xFF) }
}

/** The offsets inside [function] where its code reads like [pattern]: hex bytes, `??` for any. */
internal fun HermesBytecode.find(function: HermesBytecode.Function, pattern: String): List<Int> {
    val wanted = pattern.trim().split(Regex("\\s+")).map { if (it == "??") null else it.toInt(16) }
    return (0..function.bytecodeSize - wanted.size).filter { at ->
        wanted.indices.all { i -> wanted[i] == null || wanted[i] == (bytes[function.offset + at + i].toInt() and 0xFF) }
    }
}

/** The property names [function] reads: GetById dst, object, cache u8, name u16 (0x45) or u32 (0x46), in v99. */
internal fun HermesBytecode.namesRead(function: HermesBytecode.Function): List<String> {
    val names = mutableListOf<String>()
    fun byte(at: Int) = bytes[function.offset + at].toInt() and 0xFF
    var at = 0
    while (at + 6 <= function.bytecodeSize) {
        val width = when (byte(at)) { 0x45 -> 2; 0x46 -> 4; else -> 0 }
        val name = if (width == 0 || at + 4 + width > function.bytecodeSize || byte(at + 1) >= function.frameSize || byte(at + 2) >= function.frameSize) {
            null
        } else {
            stringOrNull((0 until width).fold(0) { id, i -> id or (byte(at + 4 + i) shl (8 * i)) })
        }
        if (name != null) names += name
        at += if (name != null) 4 + width else 1
    }
    return names
}

internal fun hex(code: String): ByteArray = code.trim().split(Regex("\\s+")).map { it.toInt(16).toByte() }.toByteArray()
