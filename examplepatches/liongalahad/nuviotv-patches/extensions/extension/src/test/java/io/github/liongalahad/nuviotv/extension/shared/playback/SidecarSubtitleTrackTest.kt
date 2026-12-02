package io.github.liongalahad.nuviotv.extension.shared.playback

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SidecarSubtitleTrackTest {
    private val uri = Uri.parse("content://storage/document/opaque-4711")

    private fun track(subtitle: String, video: String = "Film.mp4", onlySidecar: Boolean = false) =
        SidecarSubtitleTrack.configuration(uri, video, subtitle, onlySidecar)

    @Test
    fun `file labels drive track language including regional and accessibility suffixes`() {
        val examples = mapOf(
            "Film.eng.srt" to "en", "Film.SPA.2.srt" to "es", "English.srt" to "en",
            "Film [French].srt" to "fr", "Film.zh-Hant-TW.srt" to "zh-Hant-TW",
            "Film.pt_BR-SDH.srt" to "pt-BR", "Film.es-419.srt" to "es-419",
            "Film (Brazilian Portuguese).srt" to "pt-BR",
            "Film.eng-full.srt" to "en", "Film.hi.srt" to "hi",
            "Some release.English.forced.srt" to "en"
        )
        examples.forEach { (filename, language) ->
            val result = track(filename)
            assertEquals(filename, language, result.language)
            assertEquals(filename, result.label)
            assertEquals(uri, result.uri)
        }
    }

    @Test
    fun `a filename with a language-like title word remains untagged`() {
        assertNull(track("It.Follows.srt", "It Follows.mp4").language)
        assertNull(track("It.srt", "IT.mkv").language)
        assertNull(track("A day in Rome.srt").language)
        assertNull(track("Café.In.srt", "Cafe\u0301 In.mp4").language)
        assertNull(SidecarLanguage.languageTag("en-zz"))
    }

    @Test
    fun `unknown default forced and hearing impaired use distinct flags`() {
        val untagged = track("Captions.srt", onlySidecar = true)
        assertEquals(0, untagged.selectionFlags)
        assertEquals(LocalSidecarSelection.TRACK_ID_PREFIX + uri.hashCode().toUInt().toString(16), untagged.id)
        assertNull(track("Captions.srt").id)
        assertNull(track("Film.fr.srt", onlySidecar = true).id)
        val forced = track("Film.forced.srt", onlySidecar = true)
        assertEquals(C.SELECTION_FLAG_FORCED, forced.selectionFlags)
        assertNull(forced.id)
        for (filename in listOf("Film.en-hi.srt", "Film.eng.HI.srt", "Film.en_SDH.srt", "Film.en.cc.srt")) {
            assertEquals(filename, "en", track(filename).language)
            assertEquals(filename, C.ROLE_FLAG_CAPTION, track(filename).roleFlags)
        }
        assertEquals(0, track("Film.hi.srt").roleFlags)
        assertEquals(0, track("Forced.Entry.srt", "Forced Entry.mp4").selectionFlags)
    }

    @Test
    fun `opaque provider URI uses the display name for each supported text format`() {
        val formats = mapOf(
            "SRT" to MimeTypes.APPLICATION_SUBRIP, "vtt" to MimeTypes.TEXT_VTT,
            "webvtt" to MimeTypes.TEXT_VTT, "ass" to MimeTypes.TEXT_SSA,
            "SSA" to MimeTypes.TEXT_SSA, "ttml" to MimeTypes.APPLICATION_TTML,
            "dfxp" to MimeTypes.APPLICATION_TTML
        )
        formats.forEach { (extension, mime) -> assertEquals(mime, track("Film.es.$extension").mimeType) }
    }
}
