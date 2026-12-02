package id.ikuradachi.patches.crunchyroll.performance

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val DONOR_UI_FONT_PATH = "res/font/dmsans_regular.ttf"
private const val BENTO_LOTTIE_PATH = "res/raw/bento_hime_animation.json"
private const val OTPELF_JS_PATH = "res/raw/otpelf.js"
private const val COVER_BACKGROUND_XML_PATH = "res/drawable/cover_background.xml"

private const val MINIMAL_LOTTIE_JSON = """{"v":"5.0.0","fr":30,"ip":0,"op":1,"w":1,"h":1,"layers":[]}"""
private const val MINIMAL_SHAPE_XML =
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<shape xmlns:android=\"http://schemas.android.com/apk/res/android\" />\n"

// Valid 1x1 transparent RGBA PNG (68 bytes).
private val MINIMAL_TRANSPARENT_PNG = byteArrayOf(
    0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
    0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
    0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
    0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, 0xC4.toByte(),
    0x89.toByte(), 0x00, 0x00, 0x00, 0x0B, 0x49, 0x44, 0x41,
    0x54, 0x78, 0xDA.toByte(), 0x63, 0x60, 0x00, 0x02, 0x00,
    0x00, 0x05, 0x00, 0x01, 0xE9.toByte(), 0xFA.toByte(), 0xDC.toByte(), 0xD8.toByte(),
    0x00, 0x00, 0x00, 0x00, 0x49, 0x45, 0x4E, 0x44,
    0xAE.toByte(), 0x42, 0x60, 0x82.toByte(),
)

private val DEAD_IMAGE_DRAWABLE_FILENAMES = setOf(
    "geofence_background.png",
    "settings_membership_hime.webp",
    "profile_header_bg_default.webp",
    "tablet_landscape_background.webp",
    "tablet_portrait_background.webp",
)

private val MINIMAL_MP4_BYTES: ByteArray by lazy { buildMinimalBlackMp4() }

private fun mp4Box(type: String, payload: ByteArray): ByteArray {
    require(type.length == 4) { "MP4 box type must be 4 chars: $type" }
    val buffer = ByteBuffer.allocate(8 + payload.size).order(ByteOrder.BIG_ENDIAN)
    buffer.putInt(8 + payload.size)
    for (ch in type) buffer.put(ch.code.toByte())
    buffer.put(payload)
    return buffer.array()
}

private fun mp4FullBox(type: String, version: Int, flags: Int, payload: ByteArray): ByteArray {
    val fullPayload = ByteBuffer.allocate(4 + payload.size).order(ByteOrder.BIG_ENDIAN)
    fullPayload.putInt((version shl 24) or (flags and 0x00FFFFFF))
    fullPayload.put(payload)
    return mp4Box(type, fullPayload.array())
}

private fun concatBytes(vararg chunks: ByteArray): ByteArray {
    val out = ByteArrayOutputStream(chunks.sumOf { it.size })
    for (chunk in chunks) out.write(chunk)
    return out.toByteArray()
}

/**
 * Builds a self-contained 16x16 1-frame H.264 Baseline MP4 (I_PCM black macroblock)
 * so ExoPlayer opens and completes playback cleanly if animated splash is not skipped.
 */
private fun buildMinimalBlackMp4(): ByteArray {
    val sps = byteArrayOf(0x67, 0x42, 0xC0.toByte(), 0x0A, 0xFB.toByte(), 0x88.toByte())
    val pps = byteArrayOf(0x68, 0xCE.toByte(), 0x38, 0x80.toByte())
    val idrHeader = byteArrayOf(0x65, 0x88.toByte(), 0x84.toByte(), 0x08, 0xD0.toByte())
    val idrSample = ByteArray(idrHeader.size + 256 + 128 + 1)
    System.arraycopy(idrHeader, 0, idrSample, 0, idrHeader.size)
    idrSample.fill(0x10, idrHeader.size, idrHeader.size + 256)
    idrSample.fill(0x80.toByte(), idrHeader.size + 256, idrHeader.size + 384)
    idrSample[idrSample.lastIndex] = 0x80.toByte()

    val avccPayload = ByteBuffer.allocate(11 + sps.size + pps.size).order(ByteOrder.BIG_ENDIAN)
        .put(1).put(sps[1]).put(sps[2]).put(sps[3]).put(0xFF.toByte()).put(0xE1.toByte())
        .putShort(sps.size.toShort()).put(sps)
        .put(1).putShort(pps.size.toShort()).put(pps)
        .array()
    val avcc = mp4Box("avcC", avccPayload)

    val avc1Header = ByteBuffer.allocate(78).order(ByteOrder.BIG_ENDIAN)
    avc1Header.position(6)
    avc1Header.putShort(1) // data_reference_index
    avc1Header.position(24)
    avc1Header.putShort(16) // width
    avc1Header.putShort(16) // height
    avc1Header.putInt(0x00480000) // horizresolution
    avc1Header.putInt(0x00480000) // vertresolution
    avc1Header.position(40)
    avc1Header.putShort(1) // frame_count
    avc1Header.position(74)
    avc1Header.putShort(24) // depth
    avc1Header.putShort((-1).toShort()) // pre_defined
    val avc1 = mp4Box("avc1", concatBytes(avc1Header.array(), avcc))

    val stsd = mp4FullBox(
        "stsd",
        0,
        0,
        concatBytes(ByteBuffer.allocate(4).order(ByteOrder.BIG_ENDIAN).putInt(1).array(), avc1),
    )
    val stts = mp4FullBox(
        "stts",
        0,
        0,
        ByteBuffer.allocate(12).order(ByteOrder.BIG_ENDIAN).putInt(1).putInt(1).putInt(1).array(),
    )
    val stsc = mp4FullBox(
        "stsc",
        0,
        0,
        ByteBuffer.allocate(16).order(ByteOrder.BIG_ENDIAN).putInt(1).putInt(1).putInt(1).putInt(1).array(),
    )
    val mdatSample = ByteBuffer.allocate(4 + idrSample.size).order(ByteOrder.BIG_ENDIAN)
        .putInt(idrSample.size)
        .put(idrSample)
        .array()
    val stsz = mp4FullBox(
        "stsz",
        0,
        0,
        ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN).putInt(mdatSample.size).putInt(1).array(),
    )
    val stss = mp4FullBox(
        "stss",
        0,
        0,
        ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN).putInt(1).putInt(1).array(),
    )

    val identityMatrix = intArrayOf(
        0x00010000, 0, 0,
        0, 0x00010000, 0,
        0, 0, 0x40000000,
    )

    fun buildMoov(stcoOffset: Int): ByteArray {
        val stco = mp4FullBox(
            "stco",
            0,
            0,
            ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN).putInt(1).putInt(stcoOffset).array(),
        )
        val stbl = mp4Box("stbl", concatBytes(stsd, stts, stsc, stsz, stco, stss))
        val url = mp4FullBox("url ", 0, 1, ByteArray(0))
        val dref = mp4FullBox(
            "dref",
            0,
            0,
            concatBytes(ByteBuffer.allocate(4).order(ByteOrder.BIG_ENDIAN).putInt(1).array(), url),
        )
        val dinf = mp4Box("dinf", dref)
        val vmhd = mp4FullBox("vmhd", 0, 1, ByteArray(8))
        val minf = mp4Box("minf", concatBytes(vmhd, dinf, stbl))

        val hdlrPayload = ByteBuffer.allocate(33).order(ByteOrder.BIG_ENDIAN)
        hdlrPayload.position(4)
        for (ch in "vide") hdlrPayload.put(ch.code.toByte())
        hdlrPayload.position(20)
        for (ch in "VideoHandler") hdlrPayload.put(ch.code.toByte())
        hdlrPayload.put(0)
        val hdlr = mp4FullBox("hdlr", 0, 0, hdlrPayload.array())

        val mdhd = mp4FullBox(
            "mdhd",
            0,
            0,
            ByteBuffer.allocate(20).order(ByteOrder.BIG_ENDIAN)
                .putInt(0).putInt(0).putInt(1000).putInt(1)
                .putShort(0x55C4.toShort()).putShort(0)
                .array(),
        )
        val mdia = mp4Box("mdia", concatBytes(mdhd, hdlr, minf))

        val tkhdPayload = ByteBuffer.allocate(80).order(ByteOrder.BIG_ENDIAN)
        tkhdPayload.position(8)
        tkhdPayload.putInt(1) // track_ID
        tkhdPayload.position(16)
        tkhdPayload.putInt(1) // duration
        tkhdPayload.position(36)
        for (m in identityMatrix) tkhdPayload.putInt(m)
        tkhdPayload.putInt(16 shl 16)
        tkhdPayload.putInt(16 shl 16)
        val tkhd = mp4FullBox("tkhd", 0, 3, tkhdPayload.array())
        val trak = mp4Box("trak", concatBytes(tkhd, mdia))

        val mvhdPayload = ByteBuffer.allocate(96).order(ByteOrder.BIG_ENDIAN)
        mvhdPayload.position(8)
        mvhdPayload.putInt(1000) // timescale
        mvhdPayload.putInt(1) // duration
        mvhdPayload.putInt(0x00010000) // rate
        mvhdPayload.putShort(0x0100) // volume
        mvhdPayload.position(32)
        for (m in identityMatrix) mvhdPayload.putInt(m)
        mvhdPayload.position(92)
        mvhdPayload.putInt(2) // next_track_ID
        val mvhd = mp4FullBox("mvhd", 0, 0, mvhdPayload.array())

        return mp4Box("moov", concatBytes(mvhd, trak))
    }

    val ftypPayload = ByteBuffer.allocate(24).order(ByteOrder.BIG_ENDIAN)
    for (ch in "isom") ftypPayload.put(ch.code.toByte())
    ftypPayload.putInt(0x200)
    for (ch in "isomiso2avc1mp41") ftypPayload.put(ch.code.toByte())
    val ftyp = mp4Box("ftyp", ftypPayload.array())

    val moovSize = buildMoov(0).size
    val mdatDataOffset = ftyp.size + moovSize + 8
    val moov = buildMoov(mdatDataOffset)
    val mdat = mp4Box("mdat", mdatSample)

    return concatBytes(ftyp, moov, mdat)
}

@Suppress("unused")
val shrinkBloatedResourcesPatch = resourcePatch(
    name = "Shrink bloated resources",
    description = "Replaces oversized Korean/Chinese UI font files, dead Arc animations, unused drawables, and conditional splash/checkout assets with minimal valid stubs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Performance")

    val shrinkLocaleCjkFonts = booleanOption(
        key = "shrinkLocaleCjkFonts",
        default = true,
        title = "Shrink Korean & Traditional Chinese UI fonts",
        description = "Replaces bundled Noto Sans KR and TC font files (23.8 MiB compressed) with the app's compact DM Sans font so Korean and Traditional Chinese locales fall back to system CJK fonts without crashing Compose.",
    )
    val shrinkDeadRawAndDrawables = booleanOption(
        key = "shrinkDeadRawAndDrawables",
        default = true,
        title = "Shrink dead Arc animations & unused drawables",
        description = "Replaces unreferenced Arc animations (21 files) and unused drawables (6 files) with minimal valid placeholders.",
    )
    val shrinkAnimatedSplashVideos = booleanOption(
        key = "shrinkAnimatedSplashVideos",
        default = true,
        title = "Shrink animated splash videos",
        description = "Replaces the 3 animated splash MP4 files with a minimal 1-frame silent black MP4.",
    )
    val shrinkCheckoutAssets = booleanOption(
        key = "shrinkCheckoutAssets",
        default = true,
        title = "Shrink checkout-only raw assets",
        description = "Replaces Bento checkout success Lottie JSON with a minimal valid empty Lottie and clears RazorPay OTP autofill script.",
    )

    execute {
        // Target 3: Locale-specific Noto Sans KR/TC UI fonts -> valid compact TTF donor
        if (shrinkLocaleCjkFonts.value == true) {
            val fontEntries = listApkEntries("res/font/")
            if (DONOR_UI_FONT_PATH in fontEntries) {
                val donorFontBytes = get(DONOR_UI_FONT_PATH, copy = true).readBytes()
                fontEntries
                    .asSequence()
                    .filter { path ->
                        path.endsWith(".ttf") && (
                            path.startsWith("res/font/notosans_kr_") ||
                                path.startsWith("res/font/notosans_tc_")
                            )
                    }
                    .forEach { path ->
                        get(path, copy = true).writeBytes(donorFontBytes)
                    }
            }
        }

        // Target 4 & Target 5: Dead Arc animations + dead drawables
        if (shrinkDeadRawAndDrawables.value == true) {
            listApkEntries("res/raw/")
                .asSequence()
                .filter { it.startsWith("res/raw/arc_animation_") && it.endsWith(".json") }
                .forEach { path ->
                    get(path, copy = true).writeText("{}")
                }

            val drawableEntries = listApkEntries("res/drawable")
            for (path in drawableEntries) {
                val fileName = path.substringAfterLast('/')
                if (fileName in DEAD_IMAGE_DRAWABLE_FILENAMES) {
                    get(path, copy = true).writeBytes(MINIMAL_TRANSPARENT_PNG)
                } else if (path == COVER_BACKGROUND_XML_PATH) {
                    get(path, copy = true).writeText(MINIMAL_SHAPE_XML)
                }
            }
        }

        // Target 7: Conditional splash MP4s and checkout-only raw assets
        val rawEntries = if (shrinkAnimatedSplashVideos.value == true || shrinkCheckoutAssets.value == true) {
            listApkEntries("res/raw/").toSet()
        } else {
            emptySet()
        }

        if (shrinkAnimatedSplashVideos.value == true) {
            rawEntries
                .asSequence()
                .filter { it.startsWith("res/raw/animated_splash") && it.endsWith(".mp4") }
                .forEach { path ->
                    get(path, copy = true).writeBytes(MINIMAL_MP4_BYTES)
                }
        }

        if (shrinkCheckoutAssets.value == true) {
            if (BENTO_LOTTIE_PATH in rawEntries) {
                get(BENTO_LOTTIE_PATH, copy = true).writeText(MINIMAL_LOTTIE_JSON)
            }
            if (OTPELF_JS_PATH in rawEntries) {
                get(OTPELF_JS_PATH, copy = true).writeText("")
            }
        }
    }
}
