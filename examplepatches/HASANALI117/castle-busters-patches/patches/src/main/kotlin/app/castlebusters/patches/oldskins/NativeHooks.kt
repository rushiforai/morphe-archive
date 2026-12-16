package app.castlebusters.patches.oldskins

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Puts the old designs' code hooks (built from src/native/oldskins) into the game's
 * libil2cpp.so. The hooks are appended to the library as a segment of their own, which the
 * program header of the library's notes is changed to load: Android's loader has no use for that
 * header. Each hooked method then starts with a branch to its hook.
 *
 * The hook file starts with "CBHK", the number of hooks and the segment's address, followed by one
 * entry per hook: the method's address, the instruction the method starts with, and where in the
 * file its hook is.
 */
internal object NativeHooks {
    private const val PAGE = 0x4000L
    private const val PT_LOAD = 1
    private const val PT_NOTE = 4
    private const val PF_R_X = 5
    private const val EM_AARCH64 = 183

    /** Hooks [lib] with [hooks]; throws IllegalArgumentException, leaving [lib] as it was, if [lib] is not the library they are for. */
    fun apply(lib: File, hooks: ByteArray) {
        val h = ByteBuffer.wrap(hooks).order(ByteOrder.LITTLE_ENDIAN)
        require(hooks.size >= 16 && String(hooks, 0, 4, Charsets.US_ASCII) == "CBHK") { "Not a hook file" }
        val count = h.getInt(4)
        val base = h.getLong(8)

        RandomAccessFile(lib, "rw").use { f ->
            val elf = f.read(0, 64)
            require(elf.getInt(0) == 0x464C457F && elf.get(4).toInt() == 2 && elf.getShort(18).toInt() == EM_AARCH64) {
                "${lib.name} is not a 64-bit ARM library"
            }
            val phoff = elf.getLong(0x20)
            val phentsize = elf.getShort(0x36).toInt() and 0xFFFF
            val phnum = elf.getShort(0x38).toInt() and 0xFFFF
            val loads = ArrayList<LongArray>() // file offset, address, size in the file, size in memory
            var note = -1L
            for (i in 0 until phnum) {
                val at = phoff + i.toLong() * phentsize
                val ph = f.read(at, 56)
                when (ph.getInt(0)) {
                    PT_LOAD -> loads += longArrayOf(ph.getLong(8), ph.getLong(16), ph.getLong(32), ph.getLong(40))
                    PT_NOTE -> if (note < 0) note = at
                }
            }
            require(note >= 0) { "${lib.name} has no notes header, so it is not the library the hooks are for" }
            require(base % PAGE == 0L && loads.all { it[1] + it[3] <= base }) { "${lib.name} is not the library the hooks are for" }

            // Every method is checked before anything is written.
            val branches = List(count) { i ->
                val site = h.getLong(16 + 16 * i)
                val word = h.getInt(24 + 16 * i)
                val hook = base + (h.getInt(28 + 16 * i).toLong() and 0xFFFFFFFFL)
                val load = loads.firstOrNull { site >= it[1] && site + 4 <= it[1] + it[2] }
                    ?: throw IllegalArgumentException("${lib.name} has no code at 0x${site.toString(16)}")
                val offset = load[0] + site - load[1]
                require(f.read(offset, 4).getInt(0) == word) {
                    "${lib.name} is not the library the hooks are for: it differs at 0x${site.toString(16)}"
                }
                val distance = (hook - site) shr 2
                require(distance >= -(1L shl 25) && distance < (1L shl 25)) { "A hook is out of a branch's reach" }
                offset to (0x14000000 or (distance.toInt() and 0x3FFFFFF))
            }

            // The segment starts on a page, as segments are mapped.
            val end = f.length()
            val start = (end + PAGE - 1) / PAGE * PAGE
            f.seek(end)
            f.write(ByteArray((start - end).toInt()))
            f.write(hooks)
            f.seek(note)
            f.write(
                ByteBuffer.allocate(56).order(ByteOrder.LITTLE_ENDIAN)
                    .putInt(PT_LOAD).putInt(PF_R_X)
                    .putLong(start).putLong(base).putLong(base)
                    .putLong(hooks.size.toLong()).putLong(hooks.size.toLong())
                    .putLong(PAGE)
                    .array(),
            )
            for ((offset, branch) in branches) {
                f.seek(offset)
                f.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(branch).array())
            }
        }
    }

    private fun RandomAccessFile.read(at: Long, size: Int): ByteBuffer {
        val bytes = ByteArray(size)
        seek(at)
        readFully(bytes)
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    }
}
