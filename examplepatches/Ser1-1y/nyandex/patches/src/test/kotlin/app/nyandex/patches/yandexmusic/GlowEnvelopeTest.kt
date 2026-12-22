/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic

import java.io.File
import java.lang.reflect.Method
import java.net.URLClassLoader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.tools.ToolProvider
import kotlin.io.path.createTempDirectory
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Unit tests of the cover glow's beat follower, compiled from the extension module source. */
class GlowEnvelopeTest {
    private val envelopeClass: Class<*> by lazy { compile() }

    private fun method(name: String, vararg types: Class<*>): Method =
        envelopeClass.getDeclaredMethod(name, *types).also { it.isAccessible = true }

    private inner class Envelope(val rate: Int = RATE, channels: Int = 2) {
        val instance: Any = envelopeClass.getDeclaredConstructor().also { it.isAccessible = true }.newInstance()

        init {
            method("configure", Int::class.java, Int::class.java).invoke(instance, rate, channels)
        }

        fun write(pcm: ByteBuffer) {
            method("write", ByteBuffer::class.java, Int::class.java, Int::class.java)
                .invoke(instance, pcm, pcm.position(), pcm.remaining())
        }

        fun skip(bytes: Long) {
            method("skip", Long::class.java).invoke(instance, bytes)
        }

        /** Follow up to [ms] of the stream; whether the level there is known. */
        fun at(ms: Int): Boolean =
            method("advance", Long::class.java).invoke(instance, ms.toLong() * rate / 1000) as Boolean

        fun pulse(blocksAgo: Int = 0): Float = method("pulse", Int::class.java).invoke(instance, blocksAgo) as Float

        fun body(): Float = method("body").invoke(instance) as Float

        /** The pulse at each of [times] (ms), followed in order. */
        fun pulses(times: IntProgression): List<Float> = times.map { at(it); pulse() }
    }

    /** Kick drums at [bpm] over a constant hiss and tone, the first kick at 0 ms. */
    private fun kicks(seconds: Double, bpm: Double, gain: Double, rate: Int = RATE): FloatArray {
        val random = Random(1)
        val period = 60.0 / bpm
        return FloatArray((rate * seconds).toInt()) { i ->
            val t = i.toDouble() / rate
            val since = t % period
            val kick = exp(-since / 0.06) * sin(2 * PI * 60 * since)
            val pad = 0.15 * (random.nextDouble() * 2 - 1) + 0.15 * sin(2 * PI * 440 * t)
            (gain * (0.8 * kick + pad)).toFloat()
        }
    }

    private fun tone(seconds: Double, hz: Double, gain: Double) =
        FloatArray((RATE * seconds).toInt()) { i -> (gain * sin(2 * PI * hz * i / RATE)).toFloat() }

    /** 16-bit little-endian PCM, as the player writes it, at [offset] bytes into the buffer. */
    private fun pcm(samples: FloatArray, channels: Int = 2, offset: Int = 0): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(offset + samples.size * 2 * channels).order(ByteOrder.LITTLE_ENDIAN)
        buffer.position(offset)
        samples.forEach { value ->
            val sample = (value.coerceIn(-1f, 1f) * 32767).toInt().toShort()
            repeat(channels) { buffer.putShort(sample) }
        }
        buffer.position(offset)
        return buffer
    }

    @Test
    fun `the pulse jumps on each beat and fades before the next`() {
        val envelope = Envelope()
        envelope.write(pcm(kicks(6.0, 120.0, 1.0)))
        // Beats every 500 ms; look at three of them after the follower has settled.
        for (beat in listOf(4000, 4500, 5000)) {
            val before = envelope.pulses(beat - 60..beat - 10 step 10)
            val after = envelope.pulses(beat + 10..beat + 30 step 10)
            assertTrue(before.all { it < 0.25f }, "Pulse before the beat at $beat: $before")
            assertTrue(after.max() > 0.8f, "Pulse after the beat at $beat: $after")
        }
    }

    @Test
    fun `the attack is fast and the release slow`() {
        val envelope = Envelope()
        envelope.write(pcm(kicks(6.0, 120.0, 1.0)))
        envelope.at(3990)
        envelope.at(4010)
        assertTrue(envelope.pulse() > 0.6f, "Not up 10 ms after the beat: ${envelope.pulse()}")
        envelope.at(4100)
        val later = envelope.pulse()
        assertTrue(later in 0.45f..0.8f, "100 ms after the beat: $later")
        envelope.at(4400)
        assertTrue(envelope.pulse() < 0.25f, "400 ms after the beat: ${envelope.pulse()}")
    }

    @Test
    fun `quiet and loud music pulse alike`() {
        val loud = Envelope().apply { write(pcm(kicks(6.0, 120.0, 1.0))) }
        val quiet = Envelope().apply { write(pcm(kicks(6.0, 120.0, 0.1))) }
        val times = 4000..4490 step 10
        loud.pulses(times).zip(quiet.pulses(times)).forEach { (a, b) ->
            assertTrue(kotlin.math.abs(a - b) < 0.1f, "Loud $a, quiet $b")
        }
    }

    @Test
    fun `a steady sound does not pulse`() {
        val envelope = Envelope()
        envelope.write(pcm(tone(4.0, 100.0, 0.5)))
        envelope.at(2000)
        assertTrue(envelope.pulse() < 0.02f, "Pulse of a steady tone: ${envelope.pulse()}")
        assertTrue(envelope.body() > 0.9f, "Body of a steady tone: ${envelope.body()}")
        envelope.at(3500)
        assertTrue(envelope.pulse() < 0.02f, "Pulse of a steady tone: ${envelope.pulse()}")
    }

    @Test
    fun `silence does not pulse`() {
        val envelope = Envelope()
        envelope.write(pcm(FloatArray(RATE * 2)))
        assertTrue(envelope.at(1500))
        assertEquals(0f, envelope.pulse())
        assertEquals(0f, envelope.body())
    }

    @Test
    fun `stereo and mono give the same pulse`() {
        val samples = kicks(5.0, 100.0, 0.7)
        val stereo = Envelope(channels = 2).apply { write(pcm(samples, 2)) }
        val mono = Envelope(channels = 1).apply { write(pcm(samples, 1)) }
        val times = 3000..4500 step 10
        stereo.pulses(times).zip(mono.pulses(times)).forEach { (a, b) ->
            assertTrue(kotlin.math.abs(a - b) < 0.02f, "Stereo $a, mono $b")
        }
    }

    @Test
    fun `sound written in pieces and at an offset is the same`() {
        val samples = kicks(5.0, 120.0, 0.8)
        val whole = Envelope().apply { write(pcm(samples)) }
        val pieces = Envelope()
        // Pieces of 1000 frames, each at a different place in its buffer.
        samples.toList().chunked(1000).forEachIndexed { index, chunk ->
            pieces.write(pcm(chunk.toFloatArray(), offset = 6 * (index % 5)))
        }
        val times = 3000..4000 step 10
        whole.pulses(times).zip(pieces.pulses(times)).forEach { (a, b) -> assertEquals(a, b, 1e-4f) }
    }

    @Test
    fun `skipped sound is unknown and the pulse fades`() {
        val envelope = Envelope()
        val first = kicks(3.0, 120.0, 1.0)
        envelope.write(pcm(first))
        // 1 s nobody looked at, then sound again.
        envelope.skip(RATE * 4L)
        envelope.write(pcm(kicks(3.0, 120.0, 1.0)))
        assertTrue(envelope.at(2510))
        val beat = envelope.pulse()
        assertTrue(beat > 0.6f, "Pulse on the last measured beat: $beat")
        assertFalse(envelope.at(3300), "A skipped block is known")
        assertTrue(envelope.pulse() < beat * 0.2f, "The pulse does not fade: ${envelope.pulse()}")
        // The sound after the gap is measured again, from the right place: beats at 4000 + 500 n.
        envelope.at(5490)
        val beforeBeat = envelope.pulse()
        assertTrue(envelope.at(5510))
        assertTrue(envelope.pulse() > 0.6f && beforeBeat < 0.25f, "After the gap: $beforeBeat, ${envelope.pulse()}")
    }

    @Test
    fun `a seek starts over without waiting for the level`() {
        val envelope = Envelope()
        envelope.write(pcm(kicks(20.0, 120.0, 1.0)))
        envelope.at(2000)
        // Jump ahead 15 s, just after a beat: the follower warms up on the blocks before it.
        envelope.at(17010)
        assertTrue(envelope.pulse() > 0.6f, "Pulse right after the seek: ${envelope.pulse()}")
        // And back again.
        envelope.at(3010)
        assertTrue(envelope.pulse() > 0.6f, "Pulse after seeking back: ${envelope.pulse()}")
    }

    @Test
    fun `older pulses are kept for the outer rings`() {
        val envelope = Envelope()
        envelope.write(pcm(kicks(6.0, 120.0, 1.0)))
        envelope.at(3990)
        envelope.at(4000)
        envelope.at(4060)
        // The beat is in the block that starts at 4000 ms, six blocks ago; the one before it is still dark.
        assertTrue(envelope.pulse(7) < 0.3f, "Seven blocks ago: ${envelope.pulse(7)}")
        assertTrue(envelope.pulse(6) > 0.6f, "Six blocks ago: ${envelope.pulse(6)}")
        assertTrue(envelope.pulse(0) > 0.6f, "Now: ${envelope.pulse(0)}")
    }

    @Test
    fun `a new stream forgets the old one`() {
        val envelope = Envelope()
        envelope.write(pcm(kicks(3.0, 120.0, 1.0)))
        envelope.at(2010)
        assertTrue(envelope.pulse() > 0.6f)
        method("configure", Int::class.java, Int::class.java).invoke(envelope.instance, 48000, 2)
        assertFalse(envelope.at(2010), "The old stream is still known")
    }

    private fun compile(): Class<*> {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "extensions/cover-glow").isDirectory }
        val source = File(
            root,
            "extensions/cover-glow/src/main/java/app/nyandex/extension/yandexmusic/glow/GlowEnvelope.java",
        )
        val output = createTempDirectory("glow-envelope").toFile()
        val result = ToolProvider.getSystemJavaCompiler()
            .run(null, null, null, "-encoding", "UTF-8", "-d", output.path, "--release", "17", source.path)
        assertEquals(0, result, "GlowEnvelope.java did not compile")
        return URLClassLoader(arrayOf(output.toURI().toURL()), javaClass.classLoader)
            .loadClass("app.nyandex.extension.yandexmusic.glow.GlowEnvelope")
    }

    private companion object {
        const val RATE = 44100
    }
}
