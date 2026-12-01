/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.belote.shared.il2cpp.Arm64
import app.smtgpm.patches.belote.shared.il2cpp.Il2Cpp
import app.smtgpm.patches.belote.shared.il2cpp.Resolution
import app.smtgpm.patches.belote.shared.il2cpp.TargetException
import app.smtgpm.patches.belote.shared.il2cpp.Targets
import java.io.File
import java.io.RandomAccessFile
import java.util.Base64
import java.util.logging.Logger

/*
 * The game logic is Unity IL2CPP code compiled into libil2cpp.so. The native patches find what
 * they change by name (resources/belote/targets.txt): method addresses come from the IL2CPP
 * metadata, instruction edits from small code patterns. Nothing is tied to one game version;
 * if a target cannot be found, the patch that needs it stops with the reason. See docs/belote.md.
 */

private const val LIBRARY = "lib/arm64-v8a/libil2cpp.so"
private const val METADATA = "assets/bin/Data/Managed/Metadata/global-metadata.dat"

private val logger = Logger.getLogger("BelotePatches")

/** Resolved targets of the build being patched (one patching session at a time). */
private var resolution: Resolution? = null

private fun ResourcePatchContext.file(path: String, what: String): File =
    get(path).takeIf(File::isFile) ?: throw PatchException("$what is missing. Use the full APKM with the arm64-v8a split.")

private fun ResourcePatchContext.library() = file(LIBRARY, "The arm64-v8a split (libil2cpp.so)")

private fun targets(): Resolution = resolution ?: throw PatchException("Belote.com targets were not resolved")

/** Resolves every target of targets.txt once, before any native patch writes. */
internal val resolveTargetsPatch = rawResourcePatch {
    execute {
        if (packageMetadata.packageName != PACKAGE_NAME) throw PatchException("Not Belote.com")
        val il2cpp = try {
            Il2Cpp(library().readBytes(), file(METADATA, "global-metadata.dat").readBytes())
        } catch (e: TargetException) {
            throw PatchException("Cannot read the game code: ${e.message}")
        }
        resolution = Targets.resolve(il2cpp).also {
            logger.info(
                "Belote.com ${packageMetadata.versionName}: IL2CPP metadata v${il2cpp.meta.version}, " +
                    "${it.values.size} targets, ${it.edits.values.sumOf { e -> e.size }} edits, ${it.errors.size} not found",
            )
            it.errors.forEach { (id, reason) -> logger.warning("Target $id not found: $reason") }
        }
    }
}

private fun checked(block: () -> Unit) = try {
    block()
} catch (e: TargetException) {
    throw PatchException(e.message ?: "Belote.com target error")
}

private fun RandomAccessFile.word(va: Long, elfToOffset: (Long) -> Long): Int {
    seek(elfToOffset(va))
    val b = ByteArray(4).also(::readFully)
    return (b[0].toInt() and 0xff) or ((b[1].toInt() and 0xff) shl 8) or
        ((b[2].toInt() and 0xff) shl 16) or ((b[3].toInt() and 0xff) shl 24)
}

private fun RandomAccessFile.write(va: Long, bytes: ByteArray, elfToOffset: (Long) -> Long) {
    seek(elfToOffset(va))
    write(bytes)
}

private fun le32(w: Int) = ByteArray(4) { (w shr (8 * it)).toByte() }

/** File offset of a virtual address in the executable segment (re-read from the ELF header). */
private fun ResourcePatchContext.offsetOf(): (Long) -> Long {
    val header = RandomAccessFile(library(), "r").use { f -> ByteArray(minOf(f.length(), 0x10000L).toInt()).also(f::readFully) }
    val bb = java.nio.ByteBuffer.wrap(header).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    val phoff = bb.getLong(0x20).toInt()
    val size = bb.getShort(0x36).toInt() and 0xffff
    val count = bb.getShort(0x38).toInt() and 0xffff
    val loads = (0 until count).map { phoff + it * size }.filter { bb.getInt(it) == 1 }
        .map { Triple(bb.getLong(it + 16), bb.getLong(it + 8), bb.getLong(it + 32)) }
    return { va ->
        loads.firstOrNull { va >= it.first && va < it.first + it.third }?.let { va - it.first + it.second }
            ?: throw PatchException("Address 0x${va.toString(16)} is outside libil2cpp.so")
    }
}

/** Applies one edit group of targets.txt, checking every original instruction first. */
internal fun ResourcePatchContext.applyEditGroup(group: String) {
    val r = targets()
    checked { r.require(listOf(group)) }
    val edits = r.edits[group].orEmpty()
    if (edits.isEmpty()) throw PatchException("No instructions to change for $group")
    val offset = offsetOf()
    RandomAccessFile(library(), "rw").use { file ->
        for (e in edits) {
            val actual = file.word(e.address, offset)
            if (actual != e.original && actual != e.patched) {
                throw PatchException("Unexpected instruction at 0x${e.address.toString(16)}")
            }
        }
        for (e in edits) file.write(e.address, le32(e.patched), offset)
    }
}

/**
 * Writes the hook payload (native/belote, NativeData.kt) over the never-called method of the
 * "cave" target and fills belote_table: addresses relative to their slot, offsets as numbers.
 */
internal val nativeHookPayloadPatch = rawResourcePatch {
    dependsOn(resolveTargetsPatch)

    execute {
        val r = targets()
        checked { r.require(NativeData.TABLE + "payload") }
        val payload = Base64.getDecoder().decode(NativeData.PAYLOAD_BASE64)
        val cave = r.values.getValue("payload")
        val base = (cave + 7) and 7L.inv() // belote_table is 8-byte aligned in the payload
        if (base + payload.size > cave + r.caveSize) throw PatchException("Payload does not fit the cave")

        val tableVa = base + NativeData.TABLE_OFFSET
        NativeData.TABLE.forEachIndexed { i, id ->
            val slot = tableVa + 8L * i
            val value = r.values.getValue(id)
            val stored = when (r.kinds[id]) {
                "field", "const" -> value
                else -> value - slot // methods, exports, flags: relative to the slot
            }
            for (b in 0 until 8) payload[(NativeData.TABLE_OFFSET + 8 * i) + b] = (stored shr (8 * b)).toByte()
        }
        val offset = offsetOf()
        RandomAccessFile(library(), "rw").use { it.write(base, payload, offset) }
        payloadBase = base
    }
}

/** Where the payload was written in this session. */
private var payloadBase: Long? = null

/**
 * Hooks the given targets: writes each trampoline (the method's first instruction, then a branch
 * back to its second) and replaces that first instruction with a branch to hook_<id>.
 */
internal fun ResourcePatchContext.installHooks(ids: List<String>) {
    val r = targets()
    checked { r.require(ids) }
    val base = payloadBase ?: throw PatchException("Hook payload was not installed")
    val offset = offsetOf()
    RandomAccessFile(library(), "rw").use { file ->
        for (id in ids) {
            val (hookOffset, trampolineOffset) = NativeData.HOOKS[id] ?: throw PatchException("No hook function for $id")
            val target = r.values.getValue(id)
            val trampoline = base + trampolineOffset
            val first = file.word(target, offset)
            if (Arm64.isPcRelative(first)) throw PatchException("$id is already patched or not hookable")
            file.write(trampoline, le32(first) + le32(Arm64.encodeB(trampoline + 4, target + 4)), offset)
            file.write(target, le32(Arm64.encodeB(target, base + hookOffset)), offset)
        }
    }
}
