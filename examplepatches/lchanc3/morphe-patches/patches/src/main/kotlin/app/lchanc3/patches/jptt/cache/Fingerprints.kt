package app.lchanc3.patches.jptt.cache

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/*
 * From 3.9.8 on, Fresco is obfuscated and none of these classes keeps its name,
 * so each is found by a constant or a message of Fresco's own, which R8 leaves.
 */

/** Fresco's default of 40 MiB for the image disk cache, set in the builder's constructor. */
internal const val DEFAULT_DISK_CACHE_SIZE = 41943040L

/** `DiskCacheConfig.Builder`'s constructor, which stores that default in a long of its own. */
internal object DiskCacheConfigBuilderFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        literal(DEFAULT_DISK_CACHE_SIZE),
        fieldAccess(
            definingClass = "this",
            type = "J",
            opcode = Opcode.IPUT_WIDE,
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * `DefaultEncodedMemoryCacheParamsSupplier.get()`: Fresco's sizes for its cache
 * of encoded images, asked for again every few minutes. It builds a
 * `MemoryCacheParams(int, int, int, int, int, long)` with an eviction queue of an
 * eighth of the cache; the bitmap cache's supplier, the only other one, does not
 * divide by eight.
 */
internal object EncodedMemoryCacheParamsFingerprint : Fingerprint(
    returnType = "L",
    parameters = emptyList(),
    filters = listOf(
        literal(8, listOf(Opcode.DIV_INT_LIT8)),
        methodCall(name = "<init>", parameters = listOf("I", "I", "I", "I", "I", "J")),
    ),
)

/**
 * The constructor of `LruCountingMemoryCache`, which each of Fresco's memory
 * caches is, found by the message it fails with when its params supplier has
 * none. It stores the supplier in a field and asks it for the first params.
 */
internal object CountingMemoryCacheConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("mMemoryCacheParamsSupplier returned null"),
)
