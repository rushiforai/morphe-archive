package app.morphe.extension.shared.patches.storyfonts

import java.util.Locale

/** Which slant of a family a catalog file covers. */
internal enum class FontSlant {
    ANY,
    ITALIC,
    UPRIGHT,
}

/** A story font from Google Fonts' downloadable CDN (fonts.gstatic.com/s/a/directory.xml). */
internal data class CatalogFont(
    val familyKey: String,
    val slant: FontSlant,
    val fileName: String,
    val url: String,
)

/** Photos' system fonts that ship on every device, used until a story font is on disk. */
internal enum class SystemFont(val uri: String) {
    ROBOTO("file:///system/fonts/Roboto-Regular.ttf"),
    NOTO_SERIF("file:///system/fonts/NotoSerif-Italic.ttf"),
}

/** Where a Skottie story is being drawn. */
internal enum class RenderTarget {
    THUMB,
    STORY,
}

/** A Skottie text layer's font descriptor (bgwh): family name, weight and italic flag. */
internal data class FontRequest(val family: String?, val weight: Int, val italic: Boolean)

/** How a font query from a story is answered. */
internal sealed interface FontPlan {
    /** Google Sans: [preferred], then the bundled Bold and Medium, then Roboto. */
    data class GoogleSans(val preferred: String) : FontPlan

    /** A catalog font, downloaded on demand, with [interim] shown until it is on disk. */
    data class Catalog(val font: CatalogFont, val interim: SystemFont) : FontPlan

    /** Any other serif: DM Serif when downloaded, else Noto Serif. */
    data class Serif(val fileName: String) : FontPlan

    data class System(val font: SystemFont) : FontPlan
}

internal object FontCatalog {
    const val TEXT_REGULAR = "Google_Sans_Text-Regular.ttf"
    const val TEXT_MEDIUM = "Google_Sans_Text-Medium.ttf"
    const val TEXT_BOLD = "Google_Sans_Text-Bold.ttf"
    private const val DISPLAY_REGULAR = "Google_Sans_Display_Regular.ttf"
    private const val DISPLAY_BOLD = "Google_Sans_Display_Bold.ttf"
    private const val SERIF_ITALIC = "DM_Serif_Display_Italic.ttf"
    private const val SERIF_REGULAR = "DM_Serif_Display_Regular.ttf"
    private const val BOLD_WEIGHT = 600
    private const val MEDIUM_WEIGHT = 500
    private const val CDN = "https://fonts.gstatic.com/s/a/"

    /** Google Sans Text, bundled in the extension's assets so stories render offline. */
    val BUNDLED = listOf(TEXT_BOLD, TEXT_MEDIUM, TEXT_REGULAR)

    private val GOOGLE_SANS_NAMES =
        listOf("google sans", "googlesans", "google-sans", "product sans")
    private val BOLD_HINTS =
        listOf("bold", "weight=700", "weight=800", "weight=900", ":700", ":800")
    private val MEDIUM_HINTS = listOf("medium", "weight=500", "weight=600", ":500", ":600")
    private val DISPLAY_BOLD_HINTS = listOf("bold", "700", "800", "900")
    private val ITALIC_HINTS = listOf("italic", "i=1")
    private val HEADLINE_NAMES = listOf("google_sans", "google-sans", "googlesans")

    private val FONTS =
        listOf(
            font(
                "google sans regular",
                TEXT_REGULAR,
                "f6be6c46e5e0da69aa6783a21cffc9b7430ebf267e52c9825c1eed97837e7272",
            ),
            font(
                "google sans medium",
                TEXT_MEDIUM,
                "c46bd11814b10b6fa2d0d9e5ceba40726f0ac5f4ec4b9c91baac653fe7983395",
            ),
            font(
                "google sans bold",
                TEXT_BOLD,
                "8563195a251e954da2f7b777134ef1475b7f309b07e06ee2422886e2ff595f09",
            ),
            font(
                "google sans display regular",
                DISPLAY_REGULAR,
                "47abdc5008abb090fb80537f50f31d791281eac4aac16da34b9cd7f289ed224b",
            ),
            font(
                "google sans display bold",
                DISPLAY_BOLD,
                "f54c0f55aab7bd5423198db56b6d62c08a6546b1550f138ef331c0cf60588908",
            ),
            font(
                "dm serif",
                SERIF_ITALIC,
                "fe24375d0d73b90fae5e0a7785b66f8ddd2bcdcde9c158d3a18e2474a3247dfc",
                FontSlant.ITALIC,
            ),
            font(
                "dm serif",
                SERIF_REGULAR,
                "fc1fbdc15a55aed5cd062b1714e00fc5273739476643f0b1f16b567f491660ba",
                FontSlant.UPRIGHT,
            ),
            font(
                "biorhyme",
                "BioRhyme_Bold.ttf",
                "1b4cd7dd9cf59404e36b9eec0b59f7f7fad19a0fa7fafb43a92b50b6dc5fa769",
            ),
            font(
                "sarina",
                "Sarina_Regular.ttf",
                "ccc4eef9941094e91bef1121c17517cb37e71c58b3e06c87cc8655ed9338178d",
            ),
            font(
                "press start",
                "Press_Start_2P.ttf",
                "8e9e854f71aebd3bb8342321d0cc92cabf68e27354dd7a90e806bce895da8dca",
            ),
            font(
                "caveat",
                "Caveat.ttf",
                "ac665d4d97c82c756445bad1caa60e33982c9a0a4f717fc973992f57d3e8ebc8",
            ),
            font(
                "handlee",
                "Handlee.ttf",
                "e92b00d221f9645dddf0e69149a6981b6a9520417d3a7709a9b1e705b673be86",
            ),
            font(
                "montserrat",
                "Montserrat.ttf",
                "e3bb63f2cd246ff159b0841c2bd55d0914291a93487340cfa27574cc8d1861dd",
            ),
            font(
                "oswald",
                "Oswald.ttf",
                "681ce58086b45449b1c6896b52a8177b593e845cc2b8651cab2cd7d061727d2b",
            ),
            font(
                "playfair",
                "Playfair_Display.ttf",
                "b2a339c2754c92469aa3e100e4f2b97e9361f529f8be3659c7a5fca455a3d53e",
            ),
        )

    private val BY_FILE_NAME = FONTS.associateBy { it.fileName }

    /** The CDN entry that provides [fileName], or null for a file no catalog font has. */
    fun byFileName(fileName: String): CatalogFont? = BY_FILE_NAME[fileName]

    /** The font file for a Skottie text layer; carousel thumbnails get the bold cut. */
    fun fileForRender(request: FontRequest, target: RenderTarget): String {
        val emphasised = target == RenderTarget.THUMB || request.weight >= BOLD_WEIGHT
        val family = request.family?.lowercase(Locale.ROOT)
        return when {
            family == null -> textFile(emphasised)
            isGoogleSans(family) -> googleSansForRender(family, request.weight, emphasised)
            else ->
                catalogMatch(family, request.italic)?.fileName
                    ?: serifFile(family, request.italic)
                    ?: textFile(emphasised)
        }
    }

    fun planForQuery(query: String): FontPlan {
        val lower = query.lowercase(Locale.ROOT)
        val italic = ITALIC_HINTS.any(lower::contains)
        val interim = if (isSerif(lower)) SystemFont.NOTO_SERIF else SystemFont.ROBOTO
        if (isGoogleSans(lower)) {
            return FontPlan.GoogleSans(googleSansForQuery(lower))
        }
        return catalogMatch(lower, italic)?.let { FontPlan.Catalog(it, interim) }
            ?: serifFile(lower, italic)?.let(FontPlan::Serif)
            ?: FontPlan.System(SystemFont.ROBOTO)
    }

    fun fallbackForQuery(query: String?): SystemFont {
        val serif = query != null && isSerif(query.lowercase(Locale.ROOT))
        return if (serif) SystemFont.NOTO_SERIF else SystemFont.ROBOTO
    }

    private fun googleSansForRender(family: String, weight: Int, emphasised: Boolean): String =
        when {
            family.contains("display") ->
                if (weight >= BOLD_WEIGHT) DISPLAY_BOLD else DISPLAY_REGULAR
            emphasised -> TEXT_BOLD
            weight >= MEDIUM_WEIGHT -> TEXT_MEDIUM
            else -> TEXT_REGULAR
        }

    // Story headlines ask for a bare "google_sans" resource; Photos draws them in the bold cut.
    private fun googleSansForQuery(lower: String): String =
        when {
            lower.contains("display") ->
                if (DISPLAY_BOLD_HINTS.any(lower::contains)) DISPLAY_BOLD else DISPLAY_REGULAR
            BOLD_HINTS.any(lower::contains) -> TEXT_BOLD
            MEDIUM_HINTS.any(lower::contains) -> TEXT_MEDIUM
            HEADLINE_NAMES.any(lower::contains) && !lower.contains("regular") -> TEXT_BOLD
            else -> TEXT_REGULAR
        }

    private fun catalogMatch(lower: String, italic: Boolean): CatalogFont? =
        FONTS.firstOrNull { font ->
            lower.contains(font.familyKey) &&
                when (font.slant) {
                    FontSlant.ANY -> true
                    FontSlant.ITALIC -> italic
                    FontSlant.UPRIGHT -> !italic
                }
        }

    private fun serifFile(lower: String, italic: Boolean): String? =
        if (isSerif(lower)) (if (italic) SERIF_ITALIC else SERIF_REGULAR) else null

    private fun textFile(emphasised: Boolean): String = if (emphasised) TEXT_BOLD else TEXT_MEDIUM

    private fun isGoogleSans(lower: String): Boolean = GOOGLE_SANS_NAMES.any(lower::contains)

    private fun isSerif(lower: String): Boolean = lower.contains("serif")

    private fun font(
        key: String,
        fileName: String,
        hash: String,
        slant: FontSlant = FontSlant.ANY,
    ) = CatalogFont(key, slant, fileName, "$CDN$hash.ttf")
}
