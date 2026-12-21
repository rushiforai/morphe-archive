// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import android.content.Context
import android.os.Build
import android.util.Log
import android.view.textclassifier.TextClassificationManager
import android.view.textclassifier.TextLanguage
import app.bliola.extension.discord.settings.application
import app.reseam.discord.phoenix.ui.Views
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.json.JSONArray

private const val MAX_TEXTS = 1000
private const val MAX_REQUEST_LENGTH = 5_000
private const val MAX_PAUSE_DOUBLINGS = 5
private const val TIMEOUT_MS = 8_000
private const val MIN_CONFIDENCE = 0.5f

// Google's codes for the languages Android names differently.
private val GOOGLE_CODES = mapOf("fil" to "tl", "he" to "iw", "in" to "id", "ji" to "yi", "jv" to "jw", "nb" to "no", "nn" to "no")
private val TRADITIONAL_CHINESE_REGIONS = setOf("HK", "MO", "TW")

/** What became of a text to translate. */
internal sealed interface Translation {
    data object Pending : Translation

    /** The text is in the phone's language already, or reads the same in it. */
    data object Unneeded : Translation

    /** Google did not answer. The text is asked for again after a while if it is still on screen. */
    data object Failed : Translation

    /** [text] in the phone's language, translated from language [from]. */
    data class Done(val from: String, val text: String) : Translation
}

/**
 * Translates texts into the phone's language. Ask for a text whenever it is drawn: the first time it goes to Google,
 * together with the others drawn at that moment, one request at a time, and the views are drawn again once the answer
 * is in. After a failure nothing is sent for [pauseMs], and twice as long after each further one.
 */
internal class Translator(
    private val detect: (text: String) -> String? = ::detectedLanguage,
    private val translate: (texts: List<String>, to: String) -> List<Translation.Done> = ::googleTranslate,
    private val pauseMs: Long = 30_000,
    private val gatherMs: Long = 100
) {
    private val worker = Executors.newSingleThreadScheduledExecutor { task -> Thread(task, "bliola-translate").apply { isDaemon = true } }
    private val known = latest<String, Translation>(MAX_TEXTS)

    // Holds the texts of a request until it is answered, so a send is due or running exactly while this is not empty.
    private val waiting = LinkedHashSet<String>()
    private var failures = 0
    private var paused = false

    @Synchronized
    operator fun get(text: String): Translation {
        known[text]?.let { return it }
        if (paused) return Translation.Failed
        if (waiting.isEmpty()) sendSoon()
        waiting += text
        known[text] = Translation.Pending
        return Translation.Pending
    }

    private fun sendSoon() {
        worker.schedule(::send, gatherMs, TimeUnit.MILLISECONDS)
    }

    private fun send() {
        val texts = synchronized(this) {
            var length = 0
            waiting.takeWhile { text -> (length == 0 || length + text.length <= MAX_REQUEST_LENGTH).also { length += text.length } }
        }
        try {
            val to = googleLanguage(Locale.getDefault())
            // A text the phone itself finds to be in its language is never sent.
            val (own, foreign) = texts.partition { text -> detect(text)?.let { isSameLanguage(it, to) } == true }
            val answers = if (foreign.isEmpty()) emptyList() else translate(foreign, to)
            check(answers.size == foreign.size) { "${answers.size} translations of ${foreign.size} texts" }
            synchronized(this) {
                own.forEach { known[it] = Translation.Unneeded }
                foreign.zip(answers) { text, answer ->
                    known[text] = if (isSameLanguage(answer.from, to) || answer.text.equals(text, ignoreCase = true)) Translation.Unneeded else answer
                }
                if (foreign.isNotEmpty()) failures = 0
                waiting.removeAll(texts)
                if (waiting.isNotEmpty()) sendSoon()
            }
        } catch (e: Exception) {
            synchronized(this) {
                known.values.removeAll { it == Translation.Pending }
                waiting.clear()
                paused = true
                worker.schedule(::resume, pauseMs shl failures, TimeUnit.MILLISECONDS)
                failures = minOf(failures + 1, MAX_PAUSE_DOUBLINGS)
            }
            Log.w("Bliola", "cannot translate", e)
        }
        Views.refresh()
    }

    private fun resume() {
        synchronized(this) { paused = false }
        Views.refresh()
    }
}

/** The language Android's own text classifier finds [text] is in, or null when it is unsure and before Android 10. */
private fun detectedLanguage(text: String): String? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    val manager = application.getSystemService(Context.TEXT_CLASSIFICATION_SERVICE) as? TextClassificationManager ?: return null
    val languages = manager.textClassifier.detectLanguage(TextLanguage.Request.Builder(text).build())
    if (languages.localeHypothesisCount == 0) return null
    val likeliest = languages.getLocale(0)
    return likeliest.toLanguageTag().takeIf { languages.getConfidenceScore(likeliest) >= MIN_CONFIDENCE }
}

/** Google's code for the language of [locale]. */
internal fun googleLanguage(locale: Locale): String = when (val language = locale.language) {
    "zh" -> if (locale.script == "Hant" || locale.country in TRADITIONAL_CHINESE_REGIONS) "zh-TW" else "zh-CN"
    else -> GOOGLE_CODES[language] ?: language
}

// Both Chinese scripts count as one language.
private fun isSameLanguage(tag: String, google: String) =
    googleLanguage(Locale.forLanguageTag(tag)).substringBefore('-') == google.substringBefore('-')

/** Asks Google Translate's keyless web endpoint, which gets the texts and the language to translate them to. */
private fun googleTranslate(texts: List<String>, to: String): List<Translation.Done> {
    val connection = URL("https://translate.googleapis.com/translate_a/t?client=gtx&sl=auto&tl=$to").openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        // Android's own User-Agent names the phone's model.
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        connection.doOutput = true
        val form = texts.joinToString("&") { "q=" + URLEncoder.encode(it, "UTF-8") }
        connection.outputStream.use { it.write(form.toByteArray()) }
        return googleAnswer(connection.inputStream.bufferedReader().use { it.readText() })
    } finally {
        connection.disconnect()
    }
}

/** Google's answer holds a pair for each text: its translation and the language it was in. */
internal fun googleAnswer(body: String): List<Translation.Done> {
    val answers = JSONArray(body)
    return (0 until answers.length()).map(answers::getJSONArray).map { Translation.Done(from = it.getString(1), text = it.getString(0)) }
}
