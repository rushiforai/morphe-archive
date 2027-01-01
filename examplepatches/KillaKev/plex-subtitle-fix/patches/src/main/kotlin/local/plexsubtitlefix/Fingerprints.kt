package local.plexsubtitlefix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Constructor of the buffer Plex's newer player uses to hand demuxed data, including the whole
 * ASS header with its embedded fonts, from native code to Java.
 */
object SharedOutputBufferConstructorFingerprint : Fingerprint(
    definingClass = "Ltv/plex/video/next/exoplayer/ffmpeg/io/SharedOutputBuffer;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/nio/ByteBuffer;",
            name = "allocateDirect",
        ),
    ),
)