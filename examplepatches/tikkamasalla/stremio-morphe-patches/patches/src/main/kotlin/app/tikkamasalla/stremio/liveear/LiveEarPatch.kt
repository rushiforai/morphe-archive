package app.tikkamasalla.stremio.liveear

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.tikkamasalla.stremio.inactive
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.hookEveryReturn
import app.tikkamasalla.stremio.tryHook
import com.android.tools.smali.dexlib2.Opcode

private const val LIVE_EAR = "Lapp/tikkamasalla/stremio/liveear/LiveEar;"
private const val SAMPLE_QUEUE = "Landroidx/media3/exoplayer/source/SampleQueue;"
private const val FORMAT = "Landroidx/media3/common/Format;"
private const val DATA_READER = "Landroidx/media3/common/DataReader;"
private const val PARSABLE = "Landroidx/media3/common/util/ParsableByteArray;"
private const val CRYPTO = "Landroidx/media3/extractor/TrackOutput\$CryptoData;"
private const val EXO_PLAYER_IMPL = "Landroidx/media3/exoplayer/ExoPlayerImpl;"

/** SampleQueue.format(Format): the Format of one queue (audio vs video vs text). */
object LiveEarFormatFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "format",
    parameters = listOf(FORMAT),
    returnType = "V",
)

/** SampleQueue.sampleData(DataReader, int, boolean): returns bytes read. */
object LiveEarDataReaderFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "sampleData",
    parameters = listOf(DATA_READER, "I", "Z"),
    returnType = "I",
)

/** SampleQueue.sampleData(DataReader, int, boolean, int): returns bytes read. */
object LiveEarDataReaderOffsetFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "sampleData",
    parameters = listOf(DATA_READER, "I", "Z", "I"),
    returnType = "I",
)

/** SampleQueue.sampleData(ParsableByteArray, int). */
object LiveEarParsableFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "sampleData",
    parameters = listOf(PARSABLE, "I"),
    returnType = "V",
)

/** SampleQueue.sampleData(ParsableByteArray, int, int). */
object LiveEarParsableOffsetFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "sampleData",
    parameters = listOf(PARSABLE, "I", "I"),
    returnType = "V",
)

/** SampleQueue.sampleMetadata(timeUs, flags, size, offset, cryptoData). */
object LiveEarMetadataFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "sampleMetadata",
    parameters = listOf("J", "I", "I", "I", CRYPTO),
    returnType = "V",
)

/** SampleQueue.release(): end of the queue; the live entry finalizes partial windows here. Optional. */
object LiveEarReleaseFingerprint : Fingerprint(
    definingClass = SAMPLE_QUEUE,
    name = "release",
    parameters = listOf(),
    returnType = "V",
)

/**
 * ExoPlayerImpl.stop(): the only implementation of Player.stop() the app reaches (SimpleExoPlayer.stop
 * and the app's ForwardingPlayer wrapper delegate to it). Posts MSG_STOP; the video decoder is released
 * afterwards on the playback thread (stopInternal -> resetInternal -> Renderer.reset -> releaseCodec).
 */
object LiveEarPlayerStopFingerprint : Fingerprint(
    definingClass = EXO_PLAYER_IMPL,
    name = "stop",
    parameters = listOf(),
    returnType = "V",
)

/**
 * ExoPlayerImpl.release(): the only implementation of Player.release() the app reaches (PlayerFragment
 * .releasePlayer -> StremioPlayer.release -> SimpleExoPlayer.release). Blocks on the playback thread's
 * releaseInternal, which resets the renderers (video MediaCodec released).
 */
object LiveEarPlayerReleaseFingerprint : Fingerprint(
    definingClass = EXO_PLAYER_IMPL,
    name = "release",
    parameters = listOf(),
    returnType = "V",
)

/**
 * Live-ear sample tap (Stremio only): lets the extension copy the player's buffered audio ahead of
 * playback, decode it in the background and store detector features with zero extra download.
 *
 * Every hook is fail-soft per anchor, and every extension entry point swallows any throwable and
 * disables the feature for the session, so playback is unaffected in all cases.
 *
 * Tee choice (why it cannot change what the player reads):
 * - ParsableByteArray overloads: copied AFTER the original runs, from the caller's own buffer
 *   ([newPosition - length, newPosition)), touching no queue state at all.
 * - DataReader overloads: the bytes are consumed as they are read, so they cannot be re-read
 *   afterwards without disturbing the queue's read pointers (SampleQueue.read/peekToBuffer are
 *   read-side and advance state). Instead the DataReader argument is replaced up front with a
 *   forwarding tee (java.lang.reflect.Proxy) that passes every byte, return value, position and
 *   exception through unchanged; all copy code is inside try/catch and any wrap failure keeps
 *   the original reader. The queue therefore observes identical bytes and return codes.
 */
val liveEarPatch = bytecodePatch(
    name = "LiveEar tap",
    description = "Copies the player's buffered audio ahead of playback so the detector can build features with no extra download. Runs only while Fingerprint Lookahead is on.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        tryHook("SampleQueue.format") {
            LiveEarFormatFingerprint.method.addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, $LIVE_EAR->onFormat(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        } ?: inactive("Fingerprint Lookahead: listening during playback")

        // DataReader overloads: replace the reader with the forwarding tee before the body reads it.
        // sampleData(DataReader,int,boolean) is only a bridge: it calls TrackOutput$-CC.$default$sampleData,
        // which calls the 4-arg overload below. Hooking both would wrap the reader twice and copy every
        // byte twice, so only the 4-arg overload is hooked.
        tryHook("SampleQueue.sampleData(DataReader)") {
            LiveEarDataReaderOffsetFingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p1}, $LIVE_EAR->wrapDataReader(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, $DATA_READER
                """.trimIndent(),
            )
        } ?: inactive("Fingerprint Lookahead: listening during playback")

        // ParsableByteArray overloads: copy after the body ran, from the caller's buffer window.
        // Same for sampleData(ParsableByteArray,int): a bridge to the 3-arg overload below.
        // Only the 3-arg overload is hooked, so each byte is copied once.
        tryHook("SampleQueue.sampleData(ParsableByteArray)") {
            // Parsable+offset: stock reuses p3/v3 (2nd int) as SampleDataQueue temp at 0000
            // (iget-object v3), so at every return v3 holds an object, not an int.
            // Reading p3 here caused VerifyError [0x5] v3 SampleDataQueue vs Integer.
            // Fix: read only live regs p0..p2 (this, buffer, 1st int=length, the value
            // stock passes to SampleDataQueue.sampleData(Parsable,I)); ignore dead p3.
            val hooked = hookEveryReturn(LiveEarParsableOffsetFingerprint.method, Opcode.RETURN_VOID) {
                "invoke-static/range {p0 .. p2}, $LIVE_EAR->onSampleData(Ljava/lang/Object;Ljava/lang/Object;I)V"
            }
            if (hooked == 0) throw IllegalStateException("no return-void")
        } ?: inactive("Fingerprint Lookahead: listening during playback")

        tryHook("SampleQueue.sampleMetadata") {
            LiveEarMetadataFingerprint.method.addInstructions(
                0,
                "invoke-static/range {p0 .. p6}, $LIVE_EAR->onSampleMetadata(Ljava/lang/Object;JIIILjava/lang/Object;)V",
            )
        } ?: inactive("Fingerprint Lookahead: listening during playback")

        // Entry of the player's stop and release: the listener's Dolby decoder must be gone before the
        // player tears down its video decoder (one static call, before any original instruction).
        for ((fp, what) in listOf(LiveEarPlayerStopFingerprint to "stop", LiveEarPlayerReleaseFingerprint to "release")) {
            tryHook("ExoPlayerImpl.$what") {
                fp.method.addInstructions(0, "invoke-static {}, $LIVE_EAR->onPlayerStopping()V")
            }
        }

        tryHook("SampleQueue.release") {
            val hooked = hookEveryReturn(LiveEarReleaseFingerprint.method, Opcode.RETURN_VOID) {
                "invoke-static {p0}, $LIVE_EAR->onRelease(Ljava/lang/Object;)V"
            }
            if (hooked == 0) throw IllegalStateException("no return-void")
        }
    }
}
