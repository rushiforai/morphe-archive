package dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val JAPANESE_STRINGS_XML = "res/values-ja/strings.xml"

/** Japanese summary of Gboard's "Glide typing" setting, which says that it does not apply to Japanese keyboards. */
internal const val STOCK_GLIDE_SUMMARY_JA = "文字から文字へ指を滑らせる（日本語キーボードでは適用されません）"
internal const val PATCHED_GLIDE_SUMMARY_JA = "文字から文字へ指を滑らせる"

/** Removes the "not applied to Japanese keyboards" note, since this patch brings glide typing to them. */
internal val gboardJapaneseQwertyGlideSummaryPatch = resourcePatch(
    description = "移除滑行輸入設定說明中「不適用於日文鍵盤」的日文註記。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        document(JAPANESE_STRINGS_XML).use { strings ->
            applyGboardJapaneseGlideSummaryPatch(strings)
        }
    }
}

/**
 * Rewrites the one string whose text is [STOCK_GLIDE_SUMMARY_JA]. Resource names are obfuscated, so the
 * string is found by its text. Returns false, leaving the document unchanged, when it is absent or not unique.
 */
internal fun applyGboardJapaneseGlideSummaryPatch(strings: Document): Boolean {
    val nodes = strings.documentElement.getElementsByTagName("string")
    val matches = (0 until nodes.length)
        .map { index -> nodes.item(index) as Element }
        .filter { element -> element.textContent == STOCK_GLIDE_SUMMARY_JA }
    if (matches.size != 1) {
        return false
    }
    matches.single().textContent = PATCHED_GLIDE_SUMMARY_JA
    return true
}
