package arpit.morphe.patches.hevy.premium

import app.morphe.patcher.patch.PatchException

/**
 * Minimal reader for the parts of a Hermes bytecode file (`assets/index.android.bundle`) needed to
 * locate one JS getter without hardcoding string ids or bytecode offsets.
 *
 * Hevy is React Native: the Pro state lives in `HevyProStore` inside the Hermes bundle, so the gate
 * has to be found in bytecode rather than in DEX. Both the string ids and the instruction opcodes
 * move between releases, so this resolves property names through the file's own string table and
 * anchors on instruction *shape* — a `GetById` immediately followed by a `GetById` on its own
 * result — which no opcode number is baked into.
 *
 * The header field offsets used here are shared by HBC v87..v100; only the `SmallFuncHeader` stride
 * moved (16 bytes up to the v98/v99 producers, 12 after), which shifts the string table, so both
 * strides are tried and the one that resolves real strings wins.
 */
internal class HermesBundle(private val bytes: ByteArray) {
    private companion object {
        const val MAGIC = 0x1F1903C103BC1FC6uL
        const val HEADER_SIZE = 128
        const val INVALID_LENGTH = 0xFF

        /** How far past the anchor the rest of the getter's body may sit. */
        const val WINDOW = 512
    }

    /** HBC version, e.g. 96 or 99. Drives the opcode table used to write the override. */
    private val version: Int = u32(8)
    private val functionCount = u32(40)
    private val stringKindCount = u32(44)
    private val identifierCount = u32(48)
    private val stringCount = u32(52)
    private val overflowStringCount = u32(56)
    private val stringStorageSize = u32(60)

    private var smallTableOffset = 0
    private var overflowTableOffset = 0
    private var storageOffset = 0

    init {
        if (bytes.size < HEADER_SIZE) throw PatchException("Hermes bundle is truncated (${bytes.size} bytes).")
        if (u64(0) != MAGIC) throw PatchException("assets/index.android.bundle is not Hermes bytecode.")
    }

    /** String id whose contents equal [value], or null when this layout cannot resolve it. */
    fun stringId(value: String): Int? {
        for (stride in strides()) {
            if (!layout(stride)) continue
            val id = findId(value)
            if (id != null) return id
        }
        return null
    }

    private fun strides(): List<Int> = if (version >= 97) listOf(12, 16) else listOf(16, 12)

    private fun layout(functionHeaderStride: Int): Boolean {
        val small = HEADER_SIZE +
            functionCount.toLong() * functionHeaderStride +
            stringKindCount.toLong() * 4 +
            identifierCount.toLong() * 4
        val overflow = small + stringCount.toLong() * 4
        val storage = overflow + overflowStringCount.toLong() * 8
        if (storage + stringStorageSize.toLong() > bytes.size) return false
        smallTableOffset = small.toInt()
        overflowTableOffset = overflow.toInt()
        storageOffset = storage.toInt()
        return true
    }

    private fun findId(value: String): Int? {
        val target = value.encodeToByteArray()
        if (target.isEmpty()) return null
        for (id in 0 until stringCount) {
            val entry = u32(smallTableOffset + id * 4)
            val isUtf16 = (entry and 1) == 1
            var offset = (entry ushr 1) and 0x7FFFFF
            var length = (entry ushr 24) and 0xFF
            if (length == INVALID_LENGTH) {
                val overflow = overflowTableOffset + offset * 8
                if (overflow + 8 > bytes.size) continue
                offset = u32(overflow)
                length = u32(overflow + 4)
            }
            if (length != target.size) continue
            val start = storageOffset + offset
            val span = if (isUtf16) length * 2 else length
            if (start < 0 || start + span > bytes.size) continue
            var matches = true
            for (i in 0 until length) {
                val at = start + i * (if (isUtf16) 2 else 1)
                if (bytes[at] != target[i] || (isUtf16 && bytes[at + 1] != 0.toByte())) {
                    matches = false
                    break
                }
            }
            if (matches) return id
        }
        return null
    }

    /**
     * The exact v96 prologue the original 3.1.0 patch keyed on, kept as a fallback because that
     * build predates the `lastSuccessfulFetch` half of the getter and cannot be re-derived here.
     * Matched byte-for-byte, and only accepted when it occurs exactly once.
     */
    fun legacyPrologueOffset(): Int? {
        val v96 = intArrayOf(
            0x7C, 0x03, 0x37, 0x00, 0x03, 0x01, 0x66, 0x99, 0x37, 0x00, 0x00, 0x02,
            0xE5, 0xBE, 0x77, 0x01, 0x0E, 0x01, 0x00, 0x01, 0x76, 0x02, 0x76, 0x04,
            0x90, 0x09, 0x01, 0x37, 0x04, 0x00, 0x03, 0x3A,
        ).map { it.toByte() }.toByteArray()
        val first = indexOf(v96, HEADER_SIZE)
        if (first < 0) return null
        return if (indexOf(v96, first + 1) < 0) first else null
    }

    /**
     * Offset of the first instruction of `HevyProStore.get isWithinProOfflineGracePeriod`, found as
     * `GetById this.subscription` followed by `GetById <that>.active_subscription`.
     *
     * Candidates are narrowed to the one whose body (within [WINDOW] bytes) also loads
     * `expires_date`, `lastSuccessfulFetch` and the `isWithinProOfflineGracePeriod` helper: the
     * sibling subscription getters open with the same two property reads and are otherwise
     * indistinguishable at the prologue.
     */
    fun prologueOffset(): Int {
        val subscription = le16(requireId("subscription"))
        val activeSubscription = le16(requireId("active_subscription"))
        val expiresDate = le16(requireId("expires_date"))
        val lastFetch = le16(requireId("lastSuccessfulFetch"))
        val helper = le16(requireId("isWithinProOfflineGracePeriod"))

        // GetById is six bytes wide: opcode, dst, obj, cache index, then the string id. The two
        // anchors are therefore 6 bytes apart and the ids sit at +4 of each instruction.
        val matches = HashMap<Int, Int>()
        var searchFrom = HEADER_SIZE
        while (true) {
            val active = indexOf(activeSubscription, searchFrom)
            if (active < 0) break
            searchFrom = active + 1
            val prologue = active - 10
            if (prologue < HEADER_SIZE) continue
            if (indexOf(subscription, prologue + 4) != prologue + 4) continue
            // Both reads use the same opcode, and the second one takes the register the first one
            // wrote as its object: dst(first) == dst(second) == obj(second).
            if (bytes[prologue + 6] != bytes[prologue]) continue
            if (bytes[prologue + 7] != bytes[prologue + 8]) continue
            if (bytes[prologue + 8] != bytes[prologue + 1]) continue

            val window = minOf(WINDOW, bytes.size - prologue) - 12
            val expires = indexOf(expiresDate, prologue + 12, prologue + 12 + window) - prologue
            val fetch = indexOf(lastFetch, prologue + 12, prologue + 12 + window) - prologue
            val helperAt = indexOf(helper, prologue + 12, prologue + 12 + window) - prologue
            if (expires < 12 || fetch <= expires || helperAt <= fetch) continue
            matches[prologue] = expires + fetch + helperAt
        }

        // Several sibling getters open with the same two reads, and the window can spill into the
        // next function in the bytecode block. The grace getter itself carries all three later
        // strings closest, so the nearest match is the one.
        val best = matches.entries.sortedBy { it.value }
        return when {
            best.isEmpty() -> throw PatchException(
                "Offline-Pro grace getter not found in assets/index.android.bundle: Hevy moved the Pro " +
                    "store. Re-derive the anchor (this.subscription.active_subscription -> expires_date -> " +
                    "lastSuccessfulFetch -> isWithinProOfflineGracePeriod).",
            )
            best.size > 1 && best[0].value == best[1].value -> throw PatchException(
                "Offline-Pro grace getter is ambiguous: candidates at " +
                    best.takeWhile { it.value == best[0].value }
                        .joinToString { "0x${it.key.toString(16)}" } + ".",
            )
            else -> best[0].key
        }
    }

    /** `LoadConstTrue r0; Ret r0`, in the bundle's own HBC encoding. */
    fun returnTrue(): ByteArray {
        val (loadTrue, ret) = when (version) {
            in 87..97 -> 0x78 to 0x5C
            in 98..100 -> 0x95 to 0x76
            else -> throw PatchException(
                "No opcode table for Hermes bytecode v$version: LoadConstTrue/Ret have to be read off a " +
                    "disassembly of this bundle and added to the patch before it can apply.",
            )
        }
        return byteArrayOf(loadTrue.toByte(), 0, ret.toByte(), 0)
    }

    private fun requireId(name: String): Int =
        stringId(name) ?: throw PatchException(
            "String \"$name\" is missing from the Hevy bundle (HBC v$version); the Pro store layout changed.",
        )

    private fun indexOf(pattern: ByteArray, from: Int, until: Int = bytes.size): Int {
        if (pattern.isEmpty()) return -1
        val last = minOf(until, bytes.size) - pattern.size
        var i = maxOf(from, 0)
        while (i <= last) {
            var j = 0
            while (j < pattern.size && bytes[i + j] == pattern[j]) j++
            if (j == pattern.size) return i
            i++
        }
        return -1
    }

    private fun le16(value: Int): ByteArray =
        byteArrayOf((value and 0xFF).toByte(), ((value ushr 8) and 0xFF).toByte())

    private fun u32(offset: Int): Int {
        if (offset < 0 || offset + 4 > bytes.size) {
            throw PatchException("Hermes bundle read out of bounds at $offset.")
        }
        return (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)
    }

    private fun u64(offset: Int): ULong {
        var value = 0uL
        for (i in 7 downTo 0) value = (value shl 8) or (bytes[offset + i].toULong() and 0xFFu)
        return value
    }
}
