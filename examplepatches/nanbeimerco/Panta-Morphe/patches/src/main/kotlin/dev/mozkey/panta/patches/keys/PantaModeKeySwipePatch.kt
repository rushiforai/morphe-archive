package dev.mozkey.panta.patches.keys

import com.akshaykadam.pixelboard.patches.gboard.shared.asSequence
import com.akshaykadam.pixelboard.patches.gboard.shared.childElements
import com.akshaykadam.pixelboard.patches.gboard.shared.elements
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Constants.PANTA_FULL_RELEASES
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val DIGIT = "tri_state_digit"
private const val QUESTION_MARK = "panta_question_mark"

/** Where a press on Gboard's three-state key (あa1) goes, to where the page before it is. */
private val BACK = mapOf(
    "alphabet" to DIGIT,  // on あ: a press goes to a, back is 1
    DIGIT to "prime",  // on a
    "prime" to "alphabet",  // on 1
)

/**
 * A swipe to the left on the あa1 key goes back by one (a → あ → 1 → a), so that each page is one
 * touch away from the others. A swipe to the right does what a press does, for a finger that slips.
 * Gboard's own keys do the rest: the same action types make its Backspace delete a word.
 */
internal val pantaModeKeySwipeResourcePatch = resourcePatch(
    description = "Go back by one with a swipe to the left on the three-state key.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        // The file's name differs from release to release; what it holds does not.
        val keys = get("res").resolve("xml").listFiles { f -> f.extension == "xml" }.orEmpty()
            .filter { it.readText().contains("data=\"$DIGIT\"") }
            .sumOf { file ->
                document("res/xml/${file.name}").use { keys ->
                    addModeKeySwipes(keys).also { if (it > 0) nameQuestionMarks(keys) }
                }
            }
        if (keys > 0) {
            document("res/values/strings.xml").use { strings ->
                val mark = strings.createElement("string")
                mark.setAttribute("name", QUESTION_MARK)
                mark.setAttribute("translatable", "false")
                mark.textContent = "?"  // not escaped: the patcher keeps the backslash
                strings.documentElement.appendChild(mark)
            }
        }
        if (packageMetadata.versionName in PANTA_FULL_RELEASES) {
            check(keys == BACK.size) { "Gboard's three-state key: $keys keys found, not ${BACK.size}" }
        }
    }
}

/**
 * In a file that a patch changes, the patcher takes every value that begins with ? for a theme's
 * attribute (? becomes ?attr/), and no escape comes out as a plain ? again. One of the keys in this
 * file types a ?: it gets it from a string, as other keys of Gboard's get theirs.
 */
internal fun nameQuestionMarks(document: Document): Int {
    val values = document.getElementsByTagName("*").elements()
        .flatMap { it.attributes.asSequence() }
        .filter { it.nodeValue.startsWith("?") && !it.nodeValue.contains("/") }
        .toList()
    values.forEach {
        check(it.nodeValue == "?") { "${it.nodeName}=\"${it.nodeValue}\" would be taken for a theme's attribute" }
        it.nodeValue = "@string/$QUESTION_MARK"
    }
    return values.size
}

/** Returns how many keys got the swipes: the three of the three-state key, or none. */
internal fun addModeKeySwipes(document: Document): Int {
    val softkeys = document.getElementsByTagName("softkey").elements().toList()
    val a = softkeys.indexOfFirst { it.pressTarget() == DIGIT }
    if (a < 0) return 0
    // Gboard has two more keys to a and あ, without a page of digits (three-state off): left as they are.
    val keys = softkeys.drop(a).take(BACK.size)
    if (keys.map { it.pressTarget() }.toSet() != BACK.keys) return 0
    keys.forEach { key ->
        // 16dp, as for the flicks of the 12 keys. Without it Gboard waits for 320dp; HIGH is 8dp.
        key.setAttribute("slide_sensitivity", "NORMAL")
        val press = key.childElements("action").single()
        val next = press.getAttribute("data")
        listOf("SLIDE_RIGHT" to next, "SLIDE_LEFT" to BACK.getValue(next)).forEach { (type, target) ->
            val slide = press.cloneNode(true) as Element
            slide.setAttribute("type", type)
            slide.setAttribute("data", target)
            key.insertBefore(slide, press.nextSibling)
        }
    }
    return keys.size
}

/** The page a key goes to, if that is all it does. */
private fun Element.pressTarget(): String? = childElements("action").singleOrNull()
    ?.takeIf { it.getAttribute("type") == "PRESS" && it.getAttribute("keycode") == "SWITCH_KEYBOARD" }
    ?.getAttribute("data")
