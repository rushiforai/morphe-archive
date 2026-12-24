package arpit.morphe.patches.hybridcalisthenics.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.hybridcalisthenics.shared.Constants.COMPATIBILITY_HYBRIDCALISTHENICS
import arpit.morphe.patches.hybridcalisthenics.shared.disableExpoUpdatesPatch
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"

/** Hermes bytecode version shipped by Hybrid Calisthenics 3.49.0. */
private const val HERMES_VERSION = 99

private val HERMES_MAGIC = byteArrayOf(
    0xC6.toByte(), 0x1F, 0xBC.toByte(), 0x03,
    0xC1.toByte(), 0x03, 0x19, 0x1F,
)

/**
 * Stock bundle identity for Hybrid Calisthenics 3.49.0 (250420322).
 *
 * The size and SHA-1 are the verified values of the embedded bundle (13,591,480 bytes;
 * the last 20 bytes are the Hermes SHA-1 trailer over the preceding bytes). Any other
 * bundle fails the patch before a single byte is rewritten, so an unexpected build can
 * never be corrupted.
 */
private const val EXPECTED_BUNDLE_SIZE = 13_591_480
private const val EXPECTED_STOCK_SHA1 = "8c373c97d266504b5f61761236dc62e1d9808335"

private const val HEADER_SIZE = 128
private const val HEADER_FIELDS_OFFSET = 32
private const val SMALL_FUNCTION_HEADER_SIZE = 12
private const val LARGE_FUNCTION_HEADER_SIZE = 16
private const val HASH_SIZE = 20

// Header fields at offset 32 (u32 LE) for the verified v99 layout.
private const val EXPECTED_FUNCTION_COUNT = 50_120
private const val EXPECTED_STRING_KIND_COUNT = 5
private const val EXPECTED_IDENTIFIER_COUNT = 36_395
private const val EXPECTED_STRING_COUNT = 84_841
private const val EXPECTED_OVERFLOW_STRING_COUNT = 1_102
private const val EXPECTED_STRING_STORAGE_SIZE = 3_286_240

private const val SMALL_STRING_OFFSET_MASK = 0x7FFFFF
private const val OVERFLOW_LENGTH = 0xFF
private const val SMALL_FUNCTION_OFFSET_MASK = 0x1FFFFFF
private const val SMALL_FUNCTION_BYTECODE_SIZE_MASK = 0x3FFF
private const val OVERFLOWED_FLAG = 0x20

private const val GET_BY_ID = 0x45
private const val LOAD_CONST_TRUE = 0x95
private const val GET_BY_ID_SIZE = 6
private const val LOAD_CONST_TRUE_SIZE = 2

/**
 * Property reads rewritten to constant `true`, with the verified 3.49.0 site counts.
 *
 * - `isPremium` (string id 60871 in 3.49.0) is read by 28 `GetById` instructions across
 *   the app, including `useHasPremium` (#19468), `useTrainingMode` consumers,
 *   `useProgrammePicker`, `useGuidedUsedUp`, `useWorkoutChoices`, `lockedOut`,
 *   `needsUnlock`, `WorkoutFinished`, health-sync helpers and the programme/movement
 *   content flags.
 * - `hasEbook` (string id 39902 in 3.49.0) is read by one `GetById` in `useHasEbook`
 *   (#19470), the ebook screen gate.
 *
 * The ids are resolved from the bundle string table at patch time, never hardcoded.
 */
private val PROPERTIES_TO_UNLOCK = listOf(
    "isPremium" to 28,
    "hasEbook" to 1,
)

/**
 * Unlocks Hybrid Calisthenics Premium.
 *
 * Hybrid Calisthenics is a React Native + Expo app: the premium gate lives in
 * `useHasPremium()` (Hermes function #19468) and the shared `isPremium` property of the
 * app's tRPC `api.user.getUser` response, which all premium screens read. The DEX holds
 * only the React Native shell and native SDKs. This patch rewrites every verified
 * `GetById ... "isPremium"` instruction in `assets/index.android.bundle` (Hermes HBC
 * v99) into `LoadConstTrue`, plus the single `GetById ... "hasEbook"` site so the ebook
 * screen gate agrees.
 *
 * How the bundle is patched:
 * - Validates the HBC v99 magic, version, expected file size/header counts and the
 *   stock SHA-1 trailer (in 3.49.0 both the computed digest and stored trailer equal
 *   [EXPECTED_STOCK_SHA1]) before touching any byte.
 * - Resolves `"isPremium"` / `"hasEbook"` through the small/overflow string table
 *   (verified ids 60871 / 39902; any id > 0xFFFF is rejected because it would need a
 *   long `GetById` variant).
 * - Scans the bytecode ranges of all 50,120 function headers (12-byte v99 small headers,
 *   including the overflowed large headers pointed to by the `functionName << 24 |
 *   offset` field) for `GetById` (`0x45 <dst> <obj> <cache> <u16 stringId>`). Requires
 *   exactly 28 `isPremium` and exactly 1 `hasEbook` sites inside function bodies.
 * - Replaces each 6-byte instruction with `95 <dst> 95 <dst> 95 <dst>` (three
 *   `LoadConstTrue` instructions of the same destination register), preserving every
 *   offset and the total size. A `GetById` that returns the property value is thus
 *   replaced by a constant `true` value in the same register.
 * - Recomputes the trailing 20-byte SHA-1 over the patched bytes; the 20-byte header
 *   `sourceHash` at offset 12 is left untouched (it is over the original JS source).
 *
 * The patch depends on [disableExpoUpdatesPatch]: the app checks for OTA updates on
 * every launch against `https://u.expo.dev/bbe56338-1a8d-46d8-a06f-e2e365609533` for
 * runtime version 3.49.0, which could otherwise replace the patched embedded bundle.
 *
 * Limits: the app's tRPC backend still owns the account's `isPremium` state and can
 * return free-tier data or reject premium endpoints; purchase/restore sync sends the
 * RevenueCat user id to the server, which resolves the real entitlement. The
 * RevenueCat UI consistency patch only affects RevenueCat-driven screens. Forcing the
 * content-flag `isPremium` sites also shows cosmetic PRO badges on programme/movement
 * metadata.
 */
@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock Hybrid Calisthenics Premium",
    description = "Unlocks Hybrid Calisthenics Premium by rewriting every verified " +
        "`isPremium` property read (and the `hasEbook` read) in the Hermes bytecode " +
        "bundle to constant true and refreshing the bundle's SHA-1 trailer. The stock " +
        "bundle is verified before patching. Expo OTA updates are disabled so a " +
        "downloaded bundle cannot overwrite the patched one. Server-side account state " +
        "and purchases are not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HYBRIDCALISTHENICS)

    // The bundle rewrite is pointless if Expo updates can replace it on the next launch.
    dependsOn(disableExpoUpdatesPatch)

    execute {
        val bundle = get(BUNDLE_PATH)
        if (!bundle.exists()) {
            throw PatchException("$BUNDLE_PATH not found in the base APK.")
        }

        val bytes = bundle.readBytes()
        val hermes = HermesBundle(bytes)
        hermes.verifyStock()
        for ((property, expectedSites) in PROPERTIES_TO_UNLOCK) {
            hermes.unlockBooleanProperty(property, expectedSites)
        }
        hermes.updateTrailingHash()
        bundle.writeBytes(bytes)
    }
}

/**
 * Reader/rewriter for the Hermes bytecode container checked into 3.49.0 (v99).
 *
 * Layout verified against the 3.49.0 bundle:
 * 128-byte header; `functionCount` 12-byte small function headers (overflowed entries
 * point to a 16+-byte large header via `(functionName << 24) | offset`); string-kind
 * table; identifier hashes; small string table; overflow string table; string storage;
 * ...; 20-byte trailing SHA-1 trailer.
 *
 * v99 small/large function header fields used here:
 * - small word0 bits 0..24 = bytecode offset, bits 25..26 = loop depth after 5-bit param
 *   count; word1 bits 0..13 = bytecode size, bits 14..21 = function name, bits 22..26 =
 *   register counts; byte 11 bit 5 = overflowed flag.
 * - large header: u32 offset at +0, u32 bytecode size at +12 (v98+ layout: offset,
 *   paramCount, loopDepth, bytecodeSizeInBytes, ...).
 *
 * String table entries: bit0 = UTF-16 flag, bits 1..23 = offset, bits 24..31 = length;
 * length `0xFF` means the offset field indexes the 8-byte (offset, length) overflow
 * table.
 */
private class HermesBundle(private val bytes: ByteArray) {
    private var functionCount = 0
    private var stringKindCount = 0
    private var identifierCount = 0
    private var stringCount = 0
    private var overflowStringCount = 0
    private var stringStorageSize = 0
    private var stringTableOffset = 0
    private var overflowStringTableOffset = 0
    private var stringStorageOffset = 0

    private val bytecodeRanges: List<BytecodeRange> by lazy { collectBytecodeRanges() }

    fun verifyStock() {
        if (bytes.size != EXPECTED_BUNDLE_SIZE) {
            throw PatchException(
                "Unsupported Hybrid Calisthenics bundle: expected $EXPECTED_BUNDLE_SIZE " +
                    "bytes for 3.49.0 (250420322), found ${bytes.size}."
            )
        }
        if (bytes.size < HEADER_SIZE + HASH_SIZE) {
            throw PatchException("Hybrid Calisthenics bundle is too small to be Hermes bytecode.")
        }
        for (index in HERMES_MAGIC.indices) {
            if (bytes[index] != HERMES_MAGIC[index]) {
                throw PatchException("Hybrid Calisthenics bundle is not Hermes bytecode (bad magic).")
            }
        }
        val version = bytes.readUInt32(8)
        if (version != HERMES_VERSION) {
            throw PatchException(
                "Unsupported Hybrid Calisthenics Hermes bytecode version: $version " +
                    "(expected $HERMES_VERSION for 3.49.0)."
            )
        }
        val fileLength = bytes.readUInt32(HEADER_FIELDS_OFFSET)
        if (fileLength != bytes.size) {
            throw PatchException(
                "Hybrid Calisthenics bundle length mismatch: header declares $fileLength " +
                    "bytes, file has ${bytes.size}."
            )
        }

        functionCount = bytes.readUInt32(HEADER_FIELDS_OFFSET + 2 * 4)
        stringKindCount = bytes.readUInt32(HEADER_FIELDS_OFFSET + 3 * 4)
        identifierCount = bytes.readUInt32(HEADER_FIELDS_OFFSET + 4 * 4)
        stringCount = bytes.readUInt32(HEADER_FIELDS_OFFSET + 5 * 4)
        overflowStringCount = bytes.readUInt32(HEADER_FIELDS_OFFSET + 6 * 4)
        stringStorageSize = bytes.readUInt32(HEADER_FIELDS_OFFSET + 7 * 4)

        requireHeaderField("functionCount", functionCount, EXPECTED_FUNCTION_COUNT)
        requireHeaderField("stringKindCount", stringKindCount, EXPECTED_STRING_KIND_COUNT)
        requireHeaderField("identifierCount", identifierCount, EXPECTED_IDENTIFIER_COUNT)
        requireHeaderField("stringCount", stringCount, EXPECTED_STRING_COUNT)
        requireHeaderField("overflowStringCount", overflowStringCount, EXPECTED_OVERFLOW_STRING_COUNT)
        requireHeaderField("stringStorageSize", stringStorageSize, EXPECTED_STRING_STORAGE_SIZE)

        val kindsOffset = HEADER_SIZE.toLong() + functionCount.toLong() * SMALL_FUNCTION_HEADER_SIZE
        val identifierOffset = kindsOffset + stringKindCount.toLong() * 4
        val stringsOffset = identifierOffset + identifierCount.toLong() * 4
        val overflowOffset = stringsOffset + stringCount.toLong() * 4
        val storageOffset = overflowOffset + overflowStringCount.toLong() * 8
        if (storageOffset + stringStorageSize > bytes.size - HASH_SIZE) {
            throw PatchException(
                "Hybrid Calisthenics bundle tables extend past the end of the file: " +
                    "string storage ends at ${storageOffset + stringStorageSize}, file data " +
                    "ends at ${bytes.size - HASH_SIZE}."
            )
        }
        stringTableOffset = stringsOffset.toInt()
        overflowStringTableOffset = overflowOffset.toInt()
        stringStorageOffset = storageOffset.toInt()

        val storedTrailer = bytes.copyOfRange(bytes.size - HASH_SIZE, bytes.size)
        val computedDigest = sha1OfPrefix(bytes, bytes.size - HASH_SIZE)
        if (!computedDigest.contentEquals(storedTrailer)) {
            throw PatchException(
                "Hybrid Calisthenics bundle SHA-1 trailer mismatch: stored " +
                    "${storedTrailer.toHex()}, computed ${computedDigest.toHex()}. " +
                    "Refusing to patch a corrupt or unexpected bundle."
            )
        }
        val computedHex = computedDigest.toHex()
        if (computedHex != EXPECTED_STOCK_SHA1) {
            throw PatchException(
                "Unsupported Hybrid Calisthenics bundle: expected stock SHA-1 " +
                    "$EXPECTED_STOCK_SHA1 for 3.49.0 (250420322), found $computedHex. " +
                    "Refusing to patch an unexpected or already-modified bundle."
            )
        }
    }

    /**
     * Rewrites every verified `GetById` read of [property] to a constant `true`.
     *
     * The destination register is carried over to three 2-byte `LoadConstTrue`
     * instructions filling the original 6-byte `GetById` slot: the last write leaves the
     * destination holding boolean `true`.
     */
    fun unlockBooleanProperty(property: String, expectedSites: Int) {
        val ids = stringIds(property)
        if (ids.size != 1) {
            throw PatchException(
                "Expected exactly one '$property' entry in the Hybrid Calisthenics string " +
                    "table, found ${ids.size}."
            )
        }
        val stringId = ids.single()
        if (stringId > 0xFFFF) {
            throw PatchException(
                "Hybrid Calisthenics '$property' string id $stringId does not fit in the " +
                    "16-bit GetById operand; this build likely uses GetByIdLong and is not supported."
            )
        }

        val sites = findGetByIdSites(stringId)
        if (sites.size != expectedSites) {
            throw PatchException(
                "Expected exactly $expectedSites GetById '$property' sites in the Hybrid " +
                    "Calisthenics bundle (string id $stringId), found ${sites.size}. " +
                    "Refusing to patch an unexpected bundle."
            )
        }

        for (site in sites) {
            if ((bytes[site].toInt() and 0xFF) != GET_BY_ID ||
                bytes.readUInt16(site + 4) != stringId
            ) {
                throw PatchException(
                    "Hybrid Calisthenics '$property' site validation failed at " +
                        "0x${site.toString(16)}."
                )
            }
            val destination = bytes[site + 1].toInt() and 0xFF
            var offset = 0
            while (offset < GET_BY_ID_SIZE) {
                bytes[site + offset] = LOAD_CONST_TRUE.toByte()
                bytes[site + offset + 1] = destination.toByte()
                offset += LOAD_CONST_TRUE_SIZE
            }
        }
    }

    /** Recomputes and writes the trailing 20-byte SHA-1 over the bundle body. */
    fun updateTrailingHash() {
        sha1OfPrefix(bytes, bytes.size - HASH_SIZE).copyInto(bytes, bytes.size - HASH_SIZE)
    }

    private fun requireHeaderField(name: String, actual: Int, expected: Int) {
        if (actual != expected) {
            throw PatchException(
                "Unsupported Hybrid Calisthenics bundle: header $name is $actual, expected " +
                    "$expected for 3.49.0 (250420322)."
            )
        }
    }

    /** Returns every string-table index whose contents equal [value]. */
    private fun stringIds(value: String): List<Int> {
        val target = value.toByteArray(Charsets.UTF_8)
        if (target.any { (it.toInt() and 0xFF) > 0x7F }) {
            throw PatchException("Unsupported non-ASCII string lookup '$value'.")
        }
        val ids = ArrayList<Int>()
        for (index in 0 until stringCount) {
            val raw = bytes.readUInt32(stringTableOffset + index * 4)
            val isUtf16 = (raw and 1) != 0
            var offset = ((raw ushr 1) and SMALL_STRING_OFFSET_MASK).toLong()
            var length = ((raw ushr 24) and 0xFF).toLong()
            if (length == OVERFLOW_LENGTH.toLong()) {
                if (offset >= overflowStringCount) continue
                val entryOffset = overflowStringTableOffset + offset.toInt() * 8
                offset = bytes.readUInt32(entryOffset).toLong() and 0xFFFFFFFFL
                length = bytes.readUInt32(entryOffset + 4).toLong() and 0xFFFFFFFFL
            }
            if (length != target.size.toLong()) continue
            if (isUtf16) {
                if (offset * 2 + length * 2 > stringStorageSize) continue
                val start = stringStorageOffset + offset.toInt() * 2
                var matches = true
                for (position in target.indices) {
                    if (bytes.readUInt16(start + position * 2) != (target[position].toInt() and 0xFF)) {
                        matches = false
                        break
                    }
                }
                if (matches) ids += index
            } else {
                if (offset + length > stringStorageSize) continue
                val start = stringStorageOffset + offset.toInt()
                var matches = true
                for (position in target.indices) {
                    if (bytes[start + position] != target[position]) {
                        matches = false
                        break
                    }
                }
                if (matches) ids += index
            }
        }
        return ids
    }

    /** Scans function bytecode ranges for `GetById` whose u16 string id is [stringId]. */
    private fun findGetByIdSites(stringId: Int): List<Int> {
        val sites = LinkedHashSet<Int>()
        for (range in bytecodeRanges) {
            var position = range.start
            val lastStart = range.end - GET_BY_ID_SIZE
            while (position <= lastStart) {
                if ((bytes[position].toInt() and 0xFF) == GET_BY_ID &&
                    bytes.readUInt16(position + 4) == stringId
                ) {
                    sites += position
                }
                position++
            }
        }
        return sites.toList()
    }

    /**
     * Builds the unique bytecode ranges of all functions, decoding overflowed headers.
     *
     * Identical ranges are folded because Hermes can share one bytecode body between
     * deduplicated function headers.
     */
    private fun collectBytecodeRanges(): List<BytecodeRange> {
        val ranges = LinkedHashSet<BytecodeRange>()
        for (functionId in 0 until functionCount) {
            val entryOffset = HEADER_SIZE + functionId * SMALL_FUNCTION_HEADER_SIZE
            val word0 = bytes.readUInt32(entryOffset)
            val word1 = bytes.readUInt32(entryOffset + 4)
            val overflowed = (bytes[entryOffset + 11].toInt() and OVERFLOWED_FLAG) != 0
            val offset: Int
            val size: Int
            if (overflowed) {
                val functionName = (word1 ushr 14) and 0xFF
                val largeHeaderOffset =
                    (functionName shl 24) or (word0 and SMALL_FUNCTION_OFFSET_MASK)
                if (largeHeaderOffset < 0 ||
                    largeHeaderOffset.toLong() + LARGE_FUNCTION_HEADER_SIZE > bytes.size
                ) {
                    throw PatchException(
                        "Hybrid Calisthenics function #$functionId has an out-of-range " +
                            "overflow header at 0x${largeHeaderOffset.toString(16)}."
                    )
                }
                offset = bytes.readUInt32(largeHeaderOffset)
                size = bytes.readUInt32(largeHeaderOffset + 12)
            } else {
                offset = word0 and SMALL_FUNCTION_OFFSET_MASK
                size = word1 and SMALL_FUNCTION_BYTECODE_SIZE_MASK
            }
            if (offset < 0 || size < 0 ||
                offset.toLong() + size.toLong() > bytes.size - HASH_SIZE
            ) {
                throw PatchException(
                    "Hybrid Calisthenics function #$functionId has an out-of-range bytecode " +
                        "range (offset 0x${offset.toString(16)}, size $size)."
                )
            }
            if (size > 0) ranges += BytecodeRange(offset, offset + size)
        }
        return ranges.toList()
    }
}

private data class BytecodeRange(val start: Int, val end: Int)

private fun sha1OfPrefix(bytes: ByteArray, length: Int): ByteArray =
    MessageDigest.getInstance("SHA-1").also { it.update(bytes, 0, length) }.digest()

private fun ByteArray.readUInt16(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8)

private fun ByteArray.readUInt32(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)

private fun ByteArray.toHex(): String = joinToString("") { byte ->
    (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
}
