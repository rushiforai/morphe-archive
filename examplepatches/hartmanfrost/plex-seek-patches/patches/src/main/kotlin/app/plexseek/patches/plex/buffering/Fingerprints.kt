package app.plexseek.patches.plex.buffering

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * `LoadControl.shouldContinueLoading(Parameters)` of Plex's own load controls.
 *
 * Plex ships two of them with the same shape: one for the legacy player (`tv.plex.video`)
 * and one for the "next" player (`tv.plex.video.next`). Both log this line, and nothing
 * else in the app does, so the fingerprint is matched with `matchAll()` and every match
 * identifies one load control class.
 */
internal object PlexLoadControlShouldContinueLoadingFingerprint : Fingerprint(
    returnType = "Z",
    // The obfuscated media3 `LoadControl.Parameters`.
    parameters = listOf("L"),
    filters = listOf(
        string("[LoadControl] Target buffer size reached with less than 500ms of buffered media.")
    )
)

/**
 * The media source factory of the "next" player, where the tier of the native demuxer cache
 * is chosen from the memory class of the device and stored in the cache configuration.
 */
internal object DemuxCacheTierFingerprint : Fingerprint(
    filters = listOf(
        string("[DemuxCache] Tier ")
    )
)

/** Size of the buffer that carries network data from Java into the native demuxer, in bytes. */
internal const val STOCK_IO_CHUNK_BYTES = 0x2000

/**
 * Constructors and read loops of the JNI binding classes that allocate or clamp to the
 * transfer buffer. The class names are kept by R8 because native code registers on them.
 */
internal object IoChunkBindingFingerprint : Fingerprint(
    filters = listOf(
        literal(STOCK_IO_CHUNK_BYTES)
    ),
    custom = { _, classDef ->
        classDef.type.endsWith("/ffmpeg/bindings/DemuxerBinding;") ||
            classDef.type.endsWith("/ffmpeg/bindings/DemuxerSourceBinding;")
    }
)

/**
 * `Extractor.read()` of the "next" player's FFmpeg extractor: asks native code how many bytes
 * it wants, clamps that to the transfer buffer and reads them from the data source.
 */
internal object IoChunkExtractorReadFingerprint : Fingerprint(
    filters = listOf(
        methodCall(name = "requiredSize", returnType = "I"),
        literal(STOCK_IO_CHUNK_BYTES)
    ),
    custom = { _, classDef ->
        !classDef.type.contains("/ffmpeg/bindings/")
    }
)
