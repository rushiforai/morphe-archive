/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.branding

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.nyandex.patches.yandexmusic.misc.fcensor.BADGE_DRAWABLE
import app.nyandex.patches.yandexmusic.misc.fcensor.fcensorPatch
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicNyandexBranding")

/**
 * Generated assets, under `/yandexmusic/branding/` in the patch resources:
 * - the «Яндекс ✳ Музыка» / «Yandex ✳ Music» wordmark as «(N)yandex»: the N in a circle and «yandex»
 *   in YS Display Bold, like the keyboard's title;
 * - the Yandex ID animation with an N in YS Display Bold in the circle instead of Я / Y.
 */
private val ASSETS = listOf(
    "res/drawable/ic_yandex_music_logo_ru.xml",
    "res/drawable/ic_yandex_music_logo_en.xml",
    "res/raw/logo_yandex_animation_ru_light.json",
    "res/raw/logo_yandex_animation_ru_dark.json",
    "res/raw/logo_yandex_animation_en_light.json",
    "res/raw/logo_yandex_animation_en_dark.json",
)

/**
 * The mark of F_ckCensor tracks as the cat face of the wordmark, redrawn for 16dp: larger eyes and N,
 * with the edges on whole pixels of a 3x screen. [fcensorPatch] adds this drawable as an octagon.
 */
private const val FCENSOR_BADGE = "res/drawable/$BADGE_DRAWABLE.xml"

/**
 * Strings that keep the Yandex name: the launcher label, legal text, and text about things
 * outside this app (the website, Kinopoisk, the app on another device, shared links).
 */
private val KEEP = setOf(
    "app_name_full",
    "copyright",
    "cast_picker_easy_login_tv",
    "option_paywall_no_offers_message",
    "pult_picker_connect_offline_ynison_device_music",
    "url_description",
)

private val NAMES = listOf(
    Regex("Яндекс(\\s+)Музык") to "Nyandex$1Музык",
    Regex("Yandex(\\s+)Music") to "Nyandex$1Music",
)

private val STRING = Regex("""(<string name="([^"]+)"[^>]*>)(.*?)(</string>)""", RegexOption.DOT_MATCHES_ALL)

val nyandexBrandingPatch = patch(
    name = "Брендинг Nyandex",
    description = "Заменяет «Яндекс Музыка» на «Nyandex Музыка» в логотипе и текстах приложения, " +
        "а «Я» в логотипе Яндекс ID на «N». Треки F_ckCensor отмечает логотипом Nyandex.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Кастомизация")

    execute {
        ASSETS.forEach(::copyAsset)

        var renamed = 0
        listDecodableFiles("res/values*/strings.xml").forEach { path ->
            val file = resourceFile(path)
            val text = file.readText()
            val updated = STRING.replace(text) { match ->
                val (open, name, value, close) = match.destructured
                if (name in KEEP) return@replace match.value
                val branded = NAMES.fold(value) { acc, (pattern, to) -> pattern.replace(acc, to) }
                if (branded != value) renamed++
                open + branded + close
            }
            if (updated != text) file.writeText(updated)
        }
        if (renamed == 0) throw PatchException("No Yandex Music strings were found to rename")

        logger.info("Replaced the wordmark and the Yandex ID animation, renamed $renamed string(s)")
    }

    // Every patch has executed by now, so the octagon is there whichever of the two patches ran first.
    finalize {
        if (resourceFile(FCENSOR_BADGE, copy = false).isFile) {
            copyAsset(FCENSOR_BADGE)
            logger.info("Replaced the mark of F_ckCensor tracks with the logo")
        }
    }
}

private fun copyAsset(path: String) {
    val replacement = object {}.javaClass.getResourceAsStream("/yandexmusic/branding/$path")
        ?: throw PatchException("Missing branding asset $path")
    replacement.use { input -> resourceFile(path, copy = false).outputStream().use { input.copyTo(it) } }
}
