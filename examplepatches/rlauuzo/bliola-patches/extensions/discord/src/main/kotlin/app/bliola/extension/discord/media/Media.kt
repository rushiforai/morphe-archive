// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Media")

package app.bliola.extension.discord.media

import app.bliola.extension.discord.premium.LocalNitro
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.MediaPicker
import app.reseam.discord.phoenix.host.MediaTranscoder
import app.reseam.discord.phoenix.host.event.Described
import app.reseam.discord.phoenix.host.event.Transcode
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

private const val MB = 1024 * 1024

// Phoenix's numbers: its best preset, and the range of its other bitrates.
private const val BEST_SIDE = 1080
private const val BEST_BITRATE = 7_000_000L
private const val LEAST_BITRATE = 300_000L
private const val MOST_AUDIO_BITRATE = 128_000L

private const val HEIC_QUALITY = 0.95
private val ORIGINAL_TYPES = setOf("image/jpeg", "image/png", "image/gif", "image/webp")

private data class Dimensions(val width: Int, val height: Int)

private class Decoded(val original: ByteArray?, val size: Dimensions? = null)

// Phoenix holds a video's shorter side and bitrate to one of five presets and passes Java the result. This puts in its
// best preset by Phoenix's own math: no more than the video has, in its proportions, with even sides. A video that
// could then pass the upload limit keeps the preset Phoenix picked. Java falls back to a size the phone can encode.
fun betterVideoQuality(switch: Switch) {
    LocalNitro.ensureTracking()
    switch.gated {
        Host.edit(MediaTranscoder.TranscodeVideo) { video ->
            val source = video.metadata
            val bitrate = source.bit_rate.toLong().coerceIn(LEAST_BITRATE, BEST_BITRATE)
            val size = (bitrate + MOST_AUDIO_BITRATE) * source.duration_ms / 8000
            // An encoder can overshoot its bitrate, so a fifth of the limit stays free.
            if (size !in 1..uploadLimit() / 5 * 4) return@edit
            val scale = minOf(1.0, BEST_SIDE / minOf(source.width, source.height))
            video.config.width = evenSide(source.width * scale)
            video.config.height = evenSide(source.height * scale)
            video.config.bitrate = bitrate
        }
    }
}

private fun evenSide(side: Double) = side.roundToInt().let { it + it % 2 }

// Phoenix uploads what Java's transcode hands back. A video within the account's upload limit is handed back as it
// is, and a larger one goes on to Java. The patch registers this after betterVideoQuality, so a video that goes on
// keeps the best preset when that switch is on.
fun uploadOriginalVideos(switch: Switch) {
    LocalNitro.ensureTracking()
    val describing = ConcurrentHashMap.newKeySet<Int>()
    // Ungated so a video Phoenix cancels after the switch turns off is still dropped.
    Phoenix.ungated { Host.edit(MediaTranscoder.Cancel) { describing -= it.id } }
    switch.gated {
        Host.take(MediaTranscoder.TranscodeVideo) { video ->
            describing += video.id
            val describe = { id: Int -> MediaPicker.Describe(id, listOf(video.file)) }
            Host.request(MediaPicker.Describe, Described, Described::id, describe) { described ->
                if (!describing.remove(video.id)) return@request
                // Discord leaves out a file whose size its provider doesn't tell.
                val size = described.files.singleOrNull()?.size
                if (size != null && size in 1..uploadLimit()) {
                    Host.send(Transcode(id = video.id, handle = video.file, size = size))
                } else {
                    Host.call(MediaTranscoder.TranscodeVideo, video)
                }
            }
            true
        }
    }
}

// Phoenix converts an image by decoding it, then asking Java to encode it as a JPEG at a size and
// quality Phoenix picks. At full size, an image of a type Discord shows, such as JPEG or PNG, gets its
// own bytes back in place of that JPEG. Any other image, such as HEIC, gets quality 0.95. A smaller
// size, as for an avatar or emoji, keeps what Phoenix asked for, and so does an image over the account's
// upload limit, which Discord encodes to fit.
fun betterImageQuality(switch: Switch) {
    LocalNitro.ensureTracking()
    val decoded = ConcurrentHashMap<Int, Decoded>()
    // Every lifecycle hook runs ungated so disabled requests are always evicted and never leak or swap later.
    Phoenix.ungated {
        Host.edit(MediaTranscoder.DecodeImage) {
            if (!switch.enabled || it.payload.size > uploadLimit()) {
                decoded -= it.id
                return@edit
            }
            val type = it.contentType.substringBefore(';').trim().lowercase(Locale.ROOT)
            decoded[it.id] = Decoded(if (type in ORIGINAL_TYPES) it.payload else null)
        }
        Host.edit(MediaTranscoder.EncodeImage) { encode ->
            if (!switch.enabled) {
                decoded -= encode.id
                return@edit
            }
            val image = decoded[encode.id] ?: return@edit
            val size = image.size ?: return@edit
            if (encode.width < size.width || encode.height < size.height) {
                decoded -= encode.id
            } else if (image.original == null) {
                decoded -= encode.id
                encode.quality = HEIC_QUALITY
            }
        }
        Host.edit(MediaTranscoder.Cancel) { decoded -= it.id }
        // The decode answers with the image's size, the encode with only its bytes.
        Host.onEvent(Transcode) { reply ->
            if (!switch.enabled) {
                decoded -= reply.id
                return@onEvent
            }
            val width = reply.width
            val height = reply.height
            if (width != null && height != null) {
                decoded.computeIfPresent(reply.id) { _, image -> Decoded(image.original, Dimensions(width, height)) }
            } else {
                decoded.remove(reply.id)?.original?.let { if (reply.error == null) reply.payload = it }
            }
        }
    }
}

// Discord's media proxy answers for a video with a still of it when its link asks for an image format.
private val PROXIED_VIDEO = Regex("""^https://(media|images-ext-\d+)\.discordapp\.net/[^?#]*\.(mp4|webm|mov)(\?|$)""", RegexOption.IGNORE_CASE)

/**
 * Shows a still of each video that Discord draws as an image. Its GIF picker does so with a favorite video, whose place
 * stays empty otherwise.
 */
fun showStillsOfVideos() = Views.edit(view { kind("image"); has({ node: View -> node.uri?.contains(PROXIED_VIDEO) == true }, true) }) {
    val link = uri!!
    if ("format=" !in link) uri = link + (if ('?' in link) "&" else "?") + "format=webp"
}

// The least each plan may upload. Discord raises Nitro's limit to 1 GB account by account.
private fun uploadLimit(): Int = when {
    LocalNitro.hasFullNitro() -> 500 * MB
    LocalNitro.hasAnyNitro() -> 50 * MB
    else -> 20 * MB
}
