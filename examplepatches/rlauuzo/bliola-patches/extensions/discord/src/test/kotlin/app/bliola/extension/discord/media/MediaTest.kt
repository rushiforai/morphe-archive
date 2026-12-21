// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.media

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.premium.LocalNitro
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.MediaPicker
import app.reseam.discord.phoenix.host.MediaTranscoder
import app.reseam.discord.phoenix.host.event.Described
import app.reseam.discord.phoenix.host.event.Transcode
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.BeforeClass

class MediaTest {
    private fun decode(id: Int, contentType: String, payload: ByteArray) {
        val decode = MediaTranscoder.DecodeImage(id, contentType, payload = payload)
        Host.invoke(FakeDiscord.phoenixCall(MediaTranscoder.DecodeImage, decode))
    }

    private fun encode(id: Int, width: Int, height: Int, quality: Double): Double {
        observedEncodeQuality = null
        Host.invoke(FakeDiscord.phoenixCall(MediaTranscoder.EncodeImage, MediaTranscoder.EncodeImage(id, width, height, quality)))
        return assertNotNull(observedEncodeQuality)
    }

    private fun cancel(id: Int) {
        Host.invoke(FakeDiscord.phoenixCall(MediaTranscoder.Cancel, MediaTranscoder.Cancel(id)))
    }

    private fun deliverTranscode(event: Transcode): Transcode {
        var frame: ByteArray? = null
        observedTranscode = null
        Phoenix.connect(enqueue = { frame = it }, call = { })
        Host.send(event)
        FakeDiscord.deliver(assertNotNull(frame))
        return assertNotNull(observedTranscode)
    }

    private fun videoTranscode(id: Int): MediaTranscoder.TranscodeVideo {
        val config = MediaTranscoder.TranscodeVideo.Config(1280, 720, 30.0, 0, "low", 1_000_000L, 2, false, false, false, 1)
        val metadata = MediaTranscoder.TranscodeVideo.Metadata(1280.0, 720.0, 5000L, 1_000_000.0, "mp4", 30.0, false, 0)
        return MediaTranscoder.TranscodeVideo(id, VIDEO, "video/mp4", config, metadata)
    }

    /** The quality Java gets for [frame], a transcode call it was sent. */
    private fun transcodeQuality(frame: ByteArray): String {
        observedTranscodeQuality = null
        Host.invoke(frame.copyOf().also { it[8] = 1 })
        return assertNotNull(observedTranscodeQuality)
    }

    /**
     * Uploads a video of [size] bytes with original videos on, with Java telling its size, or leaving the file out
     * when [size] is null. Phoenix cancels the upload while Java describes it when [cancelled]. Returns the transcode
     * Phoenix gets back without Java, or null, and the transcode call Java gets, or null.
     */
    private fun uploadVideo(id: Int, size: Long?, cancelled: Boolean = false): Pair<Transcode?, ByteArray?> {
        val toPhoenix = mutableListOf<ByteArray>()
        val toJava = mutableListOf<ByteArray>()
        val call = FakeDiscord.phoenixCall(MediaTranscoder.TranscodeVideo, videoTranscode(id))
        val cancel = FakeDiscord.phoenixCall(MediaTranscoder.Cancel, MediaTranscoder.Cancel(id))
        Phoenix.connect(enqueue = { toPhoenix += it }, call = { toJava += it })
        assertNull(Host.invoke(call))

        observedDescribe = null
        Host.invoke(toJava.removeAt(0).also { it[8] = 1 })
        val describe = assertNotNull(observedDescribe)
        assertEquals(listOf(VIDEO), describe.handles)
        if (cancelled) assertNotNull(Host.invoke(cancel))
        val files = listOfNotNull(size?.let { Described.File(VIDEO, "a.mp4", "video/mp4", it, null, null, null, null) })
        Host.send(Described(describe.id, files))
        assertNull(FakeDiscord.deliver(toPhoenix.removeAt(0)), "Phoenix got Kotlin's own answer")

        val transcode = toPhoenix.singleOrNull()?.let { frame ->
            observedTranscode = null
            FakeDiscord.deliver(frame)
            assertNotNull(observedTranscode)
        }
        return transcode to toJava.singleOrNull()
    }

    @Test
    fun `sets video transcoding quality to high only when better video quality is enabled`() {
        fun supportQuality(): String {
            observedSupportQuality = null
            val config = MediaTranscoder.VideoEncodingSupport.Config(
                1280, 720, 30.0, 0, "low", 1_000_000L, 2, false, false, false, 1
            )
            Host.invoke(FakeDiscord.phoenixCall(MediaTranscoder.VideoEncodingSupport, MediaTranscoder.VideoEncodingSupport(config)))
            return assertNotNull(observedSupportQuality)
        }

        assertEquals("low", transcodeQuality(FakeDiscord.phoenixCall(MediaTranscoder.TranscodeVideo, videoTranscode(1))))
        assertEquals("low", supportQuality())

        board.set(videoQualitySwitch, true)
        try {
            assertEquals("high", transcodeQuality(FakeDiscord.phoenixCall(MediaTranscoder.TranscodeVideo, videoTranscode(1))))
            assertEquals("high", supportQuality())
        } finally {
            board.set(videoQualitySwitch, false)
        }
    }

    @Test
    fun `uploads a video within the upload limit as it is and transcodes a larger one at high quality`() {
        board.set(originalVideosSwitch, true)
        board.set(videoQualitySwitch, true)
        try {
            val limit = 20L * 1024 * 1024
            val (original, unchanged) = uploadVideo(50, limit)
            assertNull(unchanged)
            assertEquals(50, assertNotNull(original).id)
            assertEquals(VIDEO, original.handle)
            assertEquals(limit, original.size)

            val (none, transcode) = uploadVideo(51, limit + 1)
            assertNull(none)
            // With both off, Java's side sees the quality the forwarded call carries.
            board.set(videoQualitySwitch, false)
            board.set(originalVideosSwitch, false)
            assertEquals("high", transcodeQuality(assertNotNull(transcode)))
        } finally {
            board.set(videoQualitySwitch, false)
            board.set(originalVideosSwitch, false)
        }
    }

    @Test
    fun `sends a video of unknown or invalid size on to Java and drops a cancelled one`() {
        board.set(originalVideosSwitch, true)
        try {
            listOf(null, 0L, -1L).forEachIndexed { index, size ->
                val (original, transcode) = uploadVideo(60 + index, size)
                assertNull(original, "Phoenix got the original of a video of size $size")
                assertNotNull(transcode, "Java did not get a video of size $size")
            }

            assertEquals(null to null, uploadVideo(63, 20L * 1024 * 1024 + 1, cancelled = true))
            assertEquals(null to null, uploadVideo(64, 1, cancelled = true))
        } finally {
            board.set(originalVideosSwitch, false)
        }
    }

    @Test
    fun `returns original bytes for full-size JPEG, PNG, GIF, WebP, and parameterized MIME types`() {
        val reencoded = "reencoded-jpeg".toByteArray()
        val types = listOf("image/jpeg", "image/png", "image/gif", "image/webp", "IMAGE/PNG; charset=binary")

        board.set(imageQualitySwitch, true)
        try {
            types.forEachIndexed { index, type ->
                val id = 10 + index
                val original = "original-$type".toByteArray()
                decode(id, type, original)
                deliverTranscode(Transcode(id = id, width = 1000, height = 800))
                assertEquals(0.8, encode(id, 1000, 800, 0.8))
                val result = deliverTranscode(Transcode(id = id, payload = reencoded))
                assertContentEquals(original, result.payload, "Expected original bytes for $type")
            }
        } finally {
            board.set(imageQualitySwitch, false)
        }
    }

    @Test
    fun `keeps Discord's encode for an image over the account's upload limit`() {
        val original = ByteArray(20 * 1024 * 1024 + 1)
        val fitted = "fits-the-limit".toByteArray()

        board.set(imageQualitySwitch, true)
        try {
            decode(40, "image/png", original)
            deliverTranscode(Transcode(id = 40, width = 4000, height = 3000))
            assertEquals(0.6, encode(40, 4000, 3000, 0.6))
            assertContentEquals(fitted, deliverTranscode(Transcode(id = 40, payload = fitted)).payload)

            // Nitro Basic's limit of 50 MB and Nitro's of 500 MB both fit the image.
            listOf(41 to 3, 42 to 2).forEach { (id, premiumType) ->
                FakeDiscord.received("READY", """{"user":{"id":"1","premium_type":$premiumType}}""")
                decode(id, "image/png", original)
                deliverTranscode(Transcode(id = id, width = 4000, height = 3000))
                assertEquals(0.6, encode(id, 4000, 3000, 0.6))
                assertContentEquals(original, deliverTranscode(Transcode(id = id, payload = fitted)).payload)
            }
        } finally {
            board.set(imageQualitySwitch, false)
            LocalNitro.resetForTest()
        }
    }

    @Test
    fun `raises encode quality to 0_95 for full-size HEIC uploads and leaves downscaled HEIC alone`() {
        val heicBytes = "raw-heic".toByteArray()
        val jpegBytes = "high-quality-jpeg".toByteArray()

        board.set(imageQualitySwitch, true)
        try {
            decode(20, "image/heic", heicBytes)
            deliverTranscode(Transcode(id = 20, width = 2000, height = 1500))
            assertEquals(0.95, encode(20, 2000, 1500, 0.75))
            val result = deliverTranscode(Transcode(id = 20, payload = jpegBytes))
            assertContentEquals(jpegBytes, result.payload)

            // Downscaled HEIC keeps Phoenix's requested quality.
            decode(21, "image/heic", heicBytes)
            deliverTranscode(Transcode(id = 21, width = 2000, height = 1500))
            assertEquals(0.75, encode(21, 512, 384, 0.75))
            assertContentEquals(jpegBytes, deliverTranscode(Transcode(id = 21, payload = jpegBytes)).payload)
        } finally {
            board.set(imageQualitySwitch, false)
        }
    }

    @Test
    fun `leaves resized images, cancelled uploads, errors, and mid-upload switch-offs untouched`() {
        val original = "full-image".toByteArray()
        val resized = "small-avatar".toByteArray()

        board.set(imageQualitySwitch, true)
        try {
            // Downscaled image (e.g. avatar) keeps Phoenix's encode quality and resized output.
            decode(30, "image/jpeg", original)
            deliverTranscode(Transcode(id = 30, width = 1000, height = 1000))
            assertEquals(0.8, encode(30, 256, 256, 0.8))
            assertContentEquals(resized, deliverTranscode(Transcode(id = 30, payload = resized)).payload)

            // Cancelled upload forgets original bytes.
            decode(31, "image/webp", original)
            deliverTranscode(Transcode(id = 31, width = 500, height = 500))
            cancel(31)
            assertContentEquals(resized, deliverTranscode(Transcode(id = 31, payload = resized)).payload)

            // Failed decode removes tracked entry so a reused id cannot inherit it.
            decode(32, "image/png", original)
            deliverTranscode(Transcode(id = 32, error = "corrupt"))
            assertContentEquals(resized, deliverTranscode(Transcode(id = 32, payload = resized)).payload)

            // Failed encode does not swap payload.
            decode(33, "image/gif", original)
            deliverTranscode(Transcode(id = 33, width = 500, height = 500))
            encode(33, 500, 500, 0.8)
            val failed = deliverTranscode(Transcode(id = 33, error = "oom", payload = byteArrayOf()))
            assertEquals(0, failed.payload.size)

            // Turning the switch off mid-upload drops tracked bytes and does not swap even if turned back on.
            decode(34, "image/png", original)
            board.set(imageQualitySwitch, false)
            deliverTranscode(Transcode(id = 34, width = 500, height = 500))
            board.set(imageQualitySwitch, true)
            encode(34, 500, 500, 0.8)
            assertContentEquals(resized, deliverTranscode(Transcode(id = 34, payload = resized)).payload)

            // Encoding at a smaller size while disabled also evicts the tracked entry even if re-enabled before reply.
            decode(35, "image/png", original)
            deliverTranscode(Transcode(id = 35, width = 1000, height = 1000))
            board.set(imageQualitySwitch, false)
            assertEquals(0.8, encode(35, 256, 256, 0.8))
            board.set(imageQualitySwitch, true)
            assertContentEquals(resized, deliverTranscode(Transcode(id = 35, payload = resized)).payload)
        } finally {
            board.set(imageQualitySwitch, false)
        }
    }

    /** The link Discord gets for a view of [kind] with [link]. */
    private fun drawnLink(link: String, kind: String = "image"): WireValue? {
        val drawn = ViewBatch.props(render(node(kind, "uri" to wire(link))))
        return drawn.values.single()["uri"]
    }

    @Test
    fun `shows a still of a video that Discord draws as an image, and leaves every other link`() {
        val video = "https://media.discordapp.net/attachments/1/2/clip.mp4"
        val external = "https://images-ext-1.discordapp.net/external/hash/https/example.com/clip.webm"
        assertEquals(wire("$video?ex=1&hm=2&format=webp"), drawnLink("$video?ex=1&hm=2"))
        assertEquals(wire("$external?format=webp"), drawnLink(external))

        val photo = "https://media.discordapp.net/attachments/1/2/photo.png?ex=1"
        for (link in listOf("$video?ex=1&format=png", photo, "https://example.com/clip.mp4")) assertEquals(wire(link), drawnLink(link))
        assertEquals(wire("$video?ex=1"), drawnLink("$video?ex=1", kind = "player"))
    }

    companion object {
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var videoQualitySwitch: Switch
        private lateinit var originalVideosSwitch: Switch
        private lateinit var imageQualitySwitch: Switch
        private var observedTranscodeQuality: String? = null
        private var observedSupportQuality: String? = null
        private var observedEncodeQuality: Double? = null
        private var observedTranscode: Transcode? = null
        private var observedDescribe: MediaPicker.Describe? = null
        private const val VIDEO = "/tmp/a.mp4"

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            videoQualitySwitch = board.add("betterVideoQuality", "Media", "Better video quality", "", default = false, Applies.AT_ONCE)
                .also(::betterVideoQuality)
            originalVideosSwitch = board.add("uploadOriginalVideos", "Media", "Upload original videos", "", default = false, Applies.AT_ONCE)
                .also(::uploadOriginalVideos)
            imageQualitySwitch = board.add("betterImageQuality", "Media", "Better image quality", "", default = false, Applies.AT_ONCE)
                .also(::betterImageQuality)
            showStillsOfVideos()
            Host.on(MediaTranscoder.TranscodeVideo) {
                observedTranscodeQuality = it.config.quality
                true
            }
            Host.on(MediaTranscoder.VideoEncodingSupport) {
                observedSupportQuality = it.config.quality
                true
            }
            Host.on(MediaTranscoder.EncodeImage) {
                observedEncodeQuality = it.quality
                true
            }
            Host.onEvent(Transcode) { observedTranscode = it }
            Host.on(MediaPicker.Describe) {
                observedDescribe = it
                true
            }
        }
    }
}
