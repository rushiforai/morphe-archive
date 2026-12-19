package app.template.patches.parsec

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PARSEC
import java.nio.ByteBuffer
import java.nio.ByteOrder

private val classLoader = object {}.javaClass.classLoader

private const val LIB = "lib/arm64-v8a/libmain.so"

val videoFreezeFixPatch = rawResourcePatch(
    name = "Video freeze fix",
    description = "Fixes the video-only freeze where a stream works for a few seconds and then stops updating while input keeps working. Replaces the AMediaCodec dequeue calls in libmain.so with a draining loop. Verified on Parsec 3.150.097.05 (arm64-v8a).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PARSEC)

    execute {
        val target = get(LIB, false)
        if (!target.exists()) {
            throw PatchException("APK has no $LIB. This fix is arm64-v8a only.")
        }

        // Same version guards as patch_parsec.py in JEF1056/parsec-android-freeze-fix:
        // these exact instructions only exist at these offsets in 3.150.097.05 arm64.
        val original = target.readBytes()
        val buf = ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN)
        buf.position(0x16B888)
        val insn0 = buf.int
        val insn1 = buf.int
        buf.position(0x16B904)
        val chk = buf.int
        if (insn0 != 0x92800001.toInt() || insn1 != 0x94030F39.toInt() || chk != 0xB7F80500.toInt()) {
            throw PatchException("libmain.so does not match Parsec 3.150.097.05 (arm64-v8a). Nothing was changed.")
        }

        // Pre-patched libmain.so, built by the same patch_parsec.py pipeline as the
        // standalone APK releases. Replaces the archive entry in place.
        val patched = classLoader.getResourceAsStream("libmain-freeze-fix.so")!!.readBytes()
        target.writeBytes(patched)
    }
}