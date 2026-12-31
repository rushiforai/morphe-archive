package io.github.kvmy666.gboardplus.extension.vault

/**
 * Pure decision for the text vault: given a clipboard event, what text (if any) to store.
 *
 * For a clip whose description carries an image MIME type the only safe source is
 * `ClipData.Item.text`. `coerceToText` on an image item returns the `content://` URI, which
 * must never become a text-vault row. For every other clip `coerceToText` is the right
 * source. Empty results store nothing.
 */
object ClipboardTextPolicy {
    @JvmStatic
    fun textToStore(hasImageMime: Boolean, itemText: String?, coercedText: String?): String? {
        val text = if (hasImageMime) itemText else coercedText
        return if (text.isNullOrEmpty()) null else text
    }
}
