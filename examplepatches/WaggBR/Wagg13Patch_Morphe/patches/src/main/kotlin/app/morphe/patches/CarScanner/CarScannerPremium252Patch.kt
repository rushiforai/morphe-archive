package app.template.patches.carscanner

import app.morphe.patcher.patch.rawResourcePatch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Arrays

/*
 * Car Scanner 2.2.52 (arm64) premium unlock + anti-tamper neutralization.
 *
 * Ported from santodan-patches (`CarScanner252.java` / `CarScannerAssemblyStore.decodeLz4`),
 * verified on device against the exact APKMirror 2.2.52 arm64 APK. It rewrites the managed
 * `CarScannerMaui.dll` IL inside the XABA assembly store (premium getter + ECU predicate),
 * patches the matching AOT slots, disables the guard's exit scheduler (`libusbtransport.so`)
 * and restores the profile/settings decoder seeds (`libvndctx.so`). Only the managed store and
 * these two native libraries change; nothing in DEX/manifest/resources is touched.
 *
 * Reference: santodan-patches-main docs/CarScanner252.md.
 */

private const val STORE = "lib/arm64-v8a/libassembly-store.so"
private const val AOT = "lib/arm64-v8a/libaot-CarScannerMaui.dll.so"
private const val GUARD = "lib/arm64-v8a/libusbtransport.so"
private const val DECODER = "lib/arm64-v8a/libvndctx.so"

private const val STORE_HASH = "dfbae3589994ffb1bc35ec87ccc0fd91a16c802e2bc0def6122c65fc3ad9756b"
private const val AOT_HASH = "4c2a19e830a21e591264dc967bdefa72eeef7c3e1c71adf3b08378038a825046"
private const val GUARD_HASH = "b44e030155fabfc3ce2617a8ad776706a2b43f872bf6644392bd2b811a756ed4"
private const val DECODER_HASH = "2c68f2179bc348ea18bd7e40ba18fb2c21a1b6d77cb98959387994336f2765c5"
private const val DLL_HASH = "089c2f648244425cc15d4de5bfcc0ab280bd2299282d04bc0bba60ec0572e6b0"

private const val PAYLOAD = 16384
private const val DESCRIPTORS = PAYLOAD + 20 + 5694
private const val TARGET = 192
private const val DLL_BODY = 0x9d98c

private fun buf(b: ByteArray): ByteBuffer = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
private fun i32(b: ByteArray, o: Int): Int = buf(b).getInt(o)
private fun u32(b: ByteArray, o: Int): Long = i32(b, o).toLong() and 0xFFFFFFFFL
private fun i64(b: ByteArray, o: Int): Long = buf(b).getLong(o)
private fun u16(b: ByteArray, o: Int): Int = buf(b).getShort(o).toInt() and 0xFFFF
private fun p32(b: ByteArray, o: Int, v: Long) { buf(b).putInt(o, v.toInt()) }
private fun p64(b: ByteArray, o: Int, v: Long) { buf(b).putLong(o, v) }

private fun sha(b: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }

private fun need(condition: Boolean, message: String) {
    if (!condition) throw IllegalStateException("Car Scanner 2.2.52: $message")
}

private fun decodeLz4(src: ByteArray, position0: Int, end: Int, expected: Int): ByteArray {
    need(expected in 1..(64 * 1024 * 1024), "decoded size")
    val out = ByteArray(expected)
    var pos = position0
    var written = 0
    while (pos < end && written < expected) {
        val token = src[pos++].toInt() and 0xFF
        var literals = token ushr 4
        if (literals == 15) {
            while (true) {
                need(pos < end, "truncated LZ4 literal length")
                val extension = src[pos++].toInt() and 0xFF
                literals += extension
                if (extension != 255) break
            }
        }
        need(literals <= end - pos && literals <= expected - written, "invalid LZ4 literals")
        System.arraycopy(src, pos, out, written, literals)
        pos += literals
        written += literals
        if (written == expected) break
        need(pos + 2 <= end, "truncated LZ4 offset")
        val offset = (src[pos].toInt() and 0xFF) or ((src[pos + 1].toInt() and 0xFF) shl 8)
        pos += 2
        need(offset in 1..written, "invalid LZ4 offset")
        var length = token and 15
        if (length == 15) {
            while (true) {
                need(pos < end, "truncated LZ4 match length")
                val extension = src[pos++].toInt() and 0xFF
                length += extension
                if (extension != 255) break
            }
        }
        length += 4
        need(length <= expected - written, "LZ4 output overflow")
        var j = 0
        while (j < length) {
            out[written + j] = out[written + j - offset]
            j++
        }
        written += length
    }
    need(written == expected && pos == end, "LZ4 length mismatch")
    return out
}

private fun rewriteBoolean(image: ByteArray, body: Int, header: Int, length: Int) {
    need(
        i32(image, body) == header && i32(image, body + 4) == length && i32(image, body + 8) == 0,
        "unexpected managed method body at 0x${body.toString(16)}",
    )
    Arrays.fill(image, body + 12, body + 12 + length, 0.toByte())
    image[body + 12] = 0x17 // ldc.i4.1
    image[body + 13] = 0x2a // ret
}

@Suppress("unused")
val carScannerPremiumPatch = rawResourcePatch(
    name = "Unlock Pro (2.2.52)",
    description = "Enables Car Scanner Pro on 2.2.52 (arm64) and keeps the app working after patching.",
) {
    compatibleWith(CAR_SCANNER_252_COMPATIBILITY)

    execute {
        val storeFile = get(STORE, true)
        val aotFile = get(AOT, true)
        val guardFile = get(GUARD, true)
        val decoderFile = get(DECODER, true)

        val store = storeFile.readBytes()
        val aot = aotFile.readBytes()
        val guard = guardFile.readBytes()
        val decoder = decoderFile.readBytes()

        need(sha(store) == STORE_HASH, "unsupported or already modified assembly store")
        need(sha(aot) == AOT_HASH, "unsupported AOT image")
        need(sha(guard) == GUARD_HASH, "unsupported guard library")
        need(sha(decoder) == DECODER_HASH, "unsupported decoder library")

        // Mono AOT format 187: verify both method slots and their compiled bodies.
        need(u32(aot, 0x19810ac) == 0x97a2e521L && u32(aot, 0x1985f3c) == 0x97b536b1L, "unexpected AOT method entries")
        need(
            u32(aot, 0x23e530) == 0xa9ba7bfdL && u32(aot, 0x23e534) == 0x910003fdL &&
                u32(aot, 0x6d7a00) == 0xa9be7bfdL && u32(aot, 0x6d7a04) == 0x910003fdL,
            "unexpected AOT bodies",
        )
        need(u32(guard, 0x2abf0) == 0xa9bd7bfdL, "unexpected guard exit scheduler")
        need(u32(store, PAYLOAD) == 0x41424158L && u32(store, PAYLOAD + 4) == 0x80010003L, "unexpected XABA format")

        val descriptor = DESCRIPTORS + TARGET * 28
        val start = PAYLOAD + i32(store, descriptor + 4)
        val size = i32(store, descriptor + 8)
        need(start == 9818840 && size == 24113568 && i32(store, descriptor) == TARGET, "unexpected assembly descriptor")
        need(u32(store, start) == 0x5a4c4158L && i32(store, start + 4) == 122, "unexpected XALZ header")

        val image = decodeLz4(store, start + 12, start + size, i32(store, start + 8))
        need(sha(image) == DLL_HASH, "unsupported CarScannerMaui.dll")
        rewriteBoolean(image, DLL_BODY, 0x00043013, 124) // SharedSettings.get_AdsProductPurchased
        rewriteBoolean(image, 0x1adc40, 0x00023013, 115) // OBDDataReader/<>c.<Initialize>b__181_0

        val nativeImage = aot.copyOf()
        for (offset in intArrayOf(0x23e530, 0x6d7a00)) {
            p32(nativeImage, offset, 0x52800020L) // mov w0, #1
            p32(nativeImage, offset + 4, 0xd65f03c0L) // ret
        }

        val nativeGuard = guard.copyOf()
        p32(nativeGuard, 0x2abf0, 0xd65f03c0L) // return before scheduling _exit

        val nativeDecoder = decoder.copyOf()
        need(i32(decoder, 0x25d68) == 0x1a881128 && i32(decoder, 0x23fcc) == 0x1a881128, "unexpected decoder seeds")
        p32(nativeDecoder, 0x25d68, 0x2a0903e8L) // mov w8, w9
        p32(nativeDecoder, 0x23fcc, 0x2a0903e8L)

        // Rebuild the store: replace the XALZ block with the patched plain PE, shift later
        // descriptors, extend the ELF payload section and relocate the section header table.
        val leadingPadding = (-start) and 3
        val imageStart = start + leadingPadding
        val padding = (size - leadingPadding - image.size) and 7
        val delta = leadingPadding + image.size + padding - size
        val result = ByteArray(store.size + delta)
        System.arraycopy(store, 0, result, 0, start)
        System.arraycopy(image, 0, result, imageStart, image.size)
        System.arraycopy(store, start + size, result, imageStart + image.size + padding, store.size - start - size)

        val end = start + size
        for (i in 0 until 219) {
            val d = DESCRIPTORS + i * 28
            for (field in intArrayOf(4, 12, 20)) {
                val offset = i32(store, d + field)
                if (offset != 0 && PAYLOAD + offset >= end) p32(result, d + field, (offset + delta).toLong())
            }
        }
        p32(result, descriptor + 4, (imageStart - PAYLOAD).toLong())
        p32(result, descriptor + 8, image.size.toLong())

        val oldHeaders = i64(store, 40)
        val newHeaders = oldHeaders + delta
        p64(result, 40, newHeaders)
        var payloadSections = 0
        val sectionCount = u16(store, 60)
        for (i in 0 until sectionCount) {
            val original = (oldHeaders + i * 64).toInt()
            val updated = (newHeaders + i * 64).toInt()
            val offset = i64(store, original + 24)
            val length = i64(store, original + 32)
            if (offset == PAYLOAD.toLong()) {
                need(
                    offset + length >= end && i32(store, original + 4) == 1 && i64(store, original + 8) == 0L,
                    "payload must be non-allocated PROGBITS",
                )
                p64(result, updated + 32, length + delta)
                payloadSections++
            } else if (offset >= end) {
                p64(result, updated + 24, offset + delta)
            }
        }
        need(payloadSections == 1, "expected one ELF payload section")
        need(
            (imageStart and 3) == 0 && result[imageStart].toInt() == 'M'.code && result[imageStart + 1].toInt() == 'Z'.code,
            "rebuilt image missing or unaligned",
        )

        storeFile.writeBytes(result)
        aotFile.writeBytes(nativeImage)
        guardFile.writeBytes(nativeGuard)
        decoderFile.writeBytes(nativeDecoder)
    }
}
