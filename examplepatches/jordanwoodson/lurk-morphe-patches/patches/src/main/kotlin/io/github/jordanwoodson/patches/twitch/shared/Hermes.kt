package io.github.jordanwoodson.patches.twitch.shared

import io.github.jordanwoodson.patches.shared.hermes.HermesFormat
import io.github.jordanwoodson.patches.shared.hermes.digest
import io.github.jordanwoodson.patches.shared.hermes.hexBytes
import io.github.jordanwoodson.patches.shared.hermes.toHex
import io.github.jordanwoodson.patches.shared.hermes.HermesBundle as SharedHermesBundle

/**
 * Twitch's React Native bundle: Hermes Static v99, and the one file with [SOURCE_SHA256]. Finding code,
 * the equal-length edits, their safety checks and the manifest are patches/shared/hermes/HermesBundle.kt,
 * which Kick's bundle uses too; this names Twitch's version and bundle and keeps the names the Twitch
 * patches import.
 *
 * Twitch alone has one edit that is not equal-length: the separately compiled delayed-moderation
 * predicate is appended once, with explicit header/branch/exception relocation (HermesPredicate.kt) and
 * exact off restoration.
 */
internal class HermesBundle(input: ByteArray, compiledPredicate: Boolean = false) : SharedHermesBundle(
    input,
    HermesFormat.V99,
    app = "Twitch",
    manifestFormat = 2,
    // The compiled predicate is a small file of its own, built with the bundle, not Twitch's.
    sourceSha256 = if (compiledPredicate) null else SOURCE_SHA256,
    unrecognized = "unrecognized bundle: the supported Twitch version's has SHA-256 $SOURCE_SHA256",
) {
    internal var delayedAppend: DelayedAppend? = null
        private set

    init {
        if (compiledPredicate) ensure(bytes.size <= 65536, "oversized compiled predicate")
    }

    internal fun predicateHeader(function: HermesFunction): ByteArray {
        ensure(function.largeHeader, "compiled predicate needs an exception header")
        return bytes.copyOfRange(function.headerOffset, function.headerOffset + format.largeHeaderSize)
    }

    internal fun predicateExceptions(function: HermesFunction): List<IntArray> {
        ensure(function.largeHeader && function.flags and 8 != 0, "compiled predicate has no catch table")
        return exceptionHandlers(function).also { ensure(it.size in 1..4, "unexpected predicate catch count") }
    }

    /** The only supported append: the guarded delayed-moderation predicate, preserving its function ID. */
    internal fun appendDelayed(function: HermesFunction, body: ByteArray, header: ByteArray, exceptions: List<IntArray>) {
        ensure(delayedAppend == null && body.size in 1..1024 && header.size == format.largeHeaderSize, "invalid/duplicate predicate append")
        val start = align(bytes.size - 20)
        val fullHeader = align(start + body.size)
        val table = align(fullHeader + header.size)
        val end = table + 4 + exceptions.size * 12
        val tail = ByteArray(end - (bytes.size - 20))
        body.copyInto(tail, start - (bytes.size - 20))
        val actualHeader = header.copyOf()
        actualHeader.put32(0,start)
        actualHeader.put32(12,body.size)
        actualHeader.put32(16,stringId(function.name))
        val flags = header.size - 1 // The header's last byte.
        actualHeader[flags] = (actualHeader[flags].toInt() and 0x10.inv()).toByte() // No donor debug-table references.
        actualHeader.copyInto(tail,fullHeader - (bytes.size - 20))
        tail.put32(table - (bytes.size - 20),exceptions.size)
        exceptions.forEachIndexed { i, entry -> entry.forEachIndexed { j, value ->
            tail.put32(table - (bytes.size - 20) + 4 + i * 12 + j * 4,value)
        } }
        val compact = ByteArray(12)
        compact.put32(0,fullHeader and 0xffffff)
        compact.put32(4,((fullHeader ushr 24) and 255) shl 14)
        compact[11] = 0x20
        val at = 128 + function.id * 12
        delayedAppend = DelayedAppend(at,bytes.copyOfRange(at,at+12),compact,tail,bytes.size)
    }

    /** The file the patched APK ships: the equal-length edits, then the appended predicate when there is one. */
    override fun preview(): ByteArray = previewEqualLength().let { equal ->
        val append = delayedAppend ?: return@let equal
        val result = equal.copyOf(append.originalLength + append.tail.size)
        append.tail.copyInto(result,append.originalLength - 20)
        append.replacementHeader.copyInto(result,append.headerOffset)
        result.put32(32,result.size)
        digest("SHA-1", result.copyOfRange(0,result.size-20)).copyInto(result,result.size-20)
        result
    }

    /** What Morphe's hermesPatch produces from [replacements], before the append. */
    fun previewEqualLength(): ByteArray = super.preview()

    override fun manifestTail(): String = delayedAppend?.let {
        ",\"append\":{\"key\":\"chat_show_deleted\",\"default\":true,\"originalLength\":${it.originalLength}," +
            "\"headerOffset\":${it.headerOffset},\"originalHeader\":\"${it.originalHeader.toHex()}\"," +
            "\"replacementHeader\":\"${it.replacementHeader.toHex()}\",\"tail\":\"${it.tail.toHex()}\"}"
    } ?: ""

    companion object {
        /** The bundle of the supported Twitch version. bin/hermes-pin rewrites it; the tests read it from here. */
        const val SOURCE_SHA256 = "ce846caec3b3f45cbef5323c4afa6d6a1c5caf1be3f346777a53e23ab13aabe5"
    }
}

/**
 * The shared bundle's Metro registration scan, `metroModule(exports, direct)`, for the usual Twitch case:
 * a module found by the exports its factory writes directly.
 */
internal fun HermesBundle.metroModule(exports: List<String>): Int = metroModule(exports, direct = true)

/* The shared classes under the names the Twitch patches and probes use. */
internal typealias HermesFunction = io.github.jordanwoodson.patches.shared.hermes.HermesFunction
internal typealias HermesEdit = io.github.jordanwoodson.patches.shared.hermes.HermesEdit
internal typealias HermesInstruction = io.github.jordanwoodson.patches.shared.hermes.HermesInstruction
internal typealias HermesMatch = io.github.jordanwoodson.patches.shared.hermes.HermesMatch
internal typealias HermesOp = io.github.jordanwoodson.patches.shared.hermes.HermesOp

internal data class DelayedAppend(val headerOffset: Int, val originalHeader: ByteArray,
    val replacementHeader: ByteArray, val tail: ByteArray, val originalLength: Int)

internal fun ByteArray.put32(offset: Int, value: Int) {
    for (i in 0..3) this[offset+i] = (value ushr (8*i)).toByte()
}

internal fun hex(value: String): ByteArray = hexBytes(value, "Twitch")
