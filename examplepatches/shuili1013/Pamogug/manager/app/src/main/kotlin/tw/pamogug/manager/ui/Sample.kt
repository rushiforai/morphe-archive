package tw.pamogug.manager.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * The sounds the patched Maps makes, to be heard beforehand. A copy of tone() in
 * patch/extensions/maps/src/main/java/tw/maps/SpeedCameraAlerts.java, which this app cannot use directly.
 */
enum class Sample(private val hertz: List<Int>, private val noteMs: Int, private val gapMs: Int) {
    CAMERA(listOf(1319, 1760), 160, 40),
    TOO_FAST(listOf(2093, 1568, 2093, 1568, 2093, 1568), 100, 30),
    ENFORCEMENT(listOf(784, 784, 784), 110, 70),
    ENTERED(listOf(880, 1319), 260, 0),
    PASSED(listOf(1319, 880), 260, 0);

    internal fun pcm(): ShortArray {
        val lead = RATE * 150 / 1000
        val note = RATE * noteMs / 1000
        val gap = RATE * gapMs / 1000
        val rise = RATE * 6 / 1000
        val out = ShortArray(lead + hertz.size * (note + gap))
        hertz.forEachIndexed { n, tone ->
            val w = 2 * PI * tone / RATE
            for (i in 0 until note) {
                val loud = min(1.0, i / rise.toDouble()) * exp(-4.0 * i / note)
                val wave = (sin(w * i) + 0.25 * sin(2 * w * i)) / 1.25
                out[lead + n * (note + gap) + i] = (wave * loud * 0.7 * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }

    /** Returns when it has been played. Uses the volume of navigation voices, as in Maps. */
    suspend fun play() {
        val pcm = pcm()
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
            )
            .setAudioFormat(
                AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build(),
            )
            .setBufferSizeInBytes(pcm.size * 2).setTransferMode(AudioTrack.MODE_STATIC).build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(pcm.size * 1000L / RATE + 100)
        } finally {
            track.release()
        }
    }

    internal companion object {
        const val RATE = 44100
    }
}
