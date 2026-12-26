package app.dieroboter.patches.mediainfo

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.Document
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_MEDIAINFO
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.Element
import org.w3c.dom.Node

/** The two strings that brand the Preferences category as a premium section. */
private val PREMIUM_STRINGS = setOf("premium_title", "premium_summary")

/**
 * Every values file that defines the premium strings in 26.12: the default
 * file plus 38 locale overrides. The device locale selects the override
 * (English renders premium_summary as "Premium subscribers features", not
 * the default text), so blanking only the default file leaves the header
 * visible on any device whose locale has its own definition.
 */
private val PREMIUM_STRING_FILES = listOf(
    "res/values/strings.xml",
    "res/values-ar/strings.xml",
    "res/values-be/strings.xml",
    "res/values-bg/strings.xml",
    "res/values-ca/strings.xml",
    "res/values-cs/strings.xml",
    "res/values-da/strings.xml",
    "res/values-de/strings.xml",
    "res/values-el/strings.xml",
    "res/values-en/strings.xml",
    "res/values-es/strings.xml",
    "res/values-eu/strings.xml",
    "res/values-fa/strings.xml",
    "res/values-fr/strings.xml",
    "res/values-gl/strings.xml",
    "res/values-hr/strings.xml",
    "res/values-hu/strings.xml",
    "res/values-hy/strings.xml",
    "res/values-id/strings.xml",
    "res/values-it/strings.xml",
    "res/values-ja/strings.xml",
    "res/values-ka/strings.xml",
    "res/values-ko/strings.xml",
    "res/values-lt/strings.xml",
    "res/values-nl/strings.xml",
    "res/values-pl/strings.xml",
    "res/values-pt/strings.xml",
    "res/values-pt-rBR/strings.xml",
    "res/values-ro/strings.xml",
    "res/values-ru/strings.xml",
    "res/values-sk/strings.xml",
    "res/values-sq/strings.xml",
    "res/values-sv/strings.xml",
    "res/values-th/strings.xml",
    "res/values-tr/strings.xml",
    "res/values-uk/strings.xml",
    "res/values-zh-rCN/strings.xml",
    "res/values-zh-rHK/strings.xml",
    "res/values-zh-rTW/strings.xml"
)

/**
 * Finds every premium string defined in [document], without mutating
 * anything: the caller validates the per-key counts first, so a failed
 * anchor check cannot write a partially blanked file back on close.
 */
private fun findPremiumStrings(document: Document): List<Element> {
    val nodes = document.getElementsByTagName("string")
    return (0 until nodes.length)
        .map { nodes.item(it) as Element }
        .filter { it.getAttribute("name") in PREMIUM_STRINGS }
}

/**
 * Remove premium references (MediaInfo 26.12).
 *
 * Two user-visible premium surfaces exist, and both are plain resources:
 *
 * - The main screen's overflow menu (res/menu/menu_main.xml) holds three
 *   items; the middle one, @id/action_subscribe, is the Subscribe /
 *   Manage subscription entry and the only route into SubscribeActivity.
 *   This patch rewrites the menu without it. Removal is safe: the only
 *   code that touches the item is the menu updater (i80), which observes
 *   the billing manager's state holders and swaps the item's title and
 *   visibility - and it null-checks every findItem result before use, so
 *   it tolerates the item's absence. SubscribeActivity stays in the APK,
 *   unreachable.
 * - The Preferences screen (res/xml/fragment_settings.xml) groups
 *   Language, Translate reports and Dark mode under a PreferenceCategory
 *   titled by the strings premium_title ("Premium") and premium_summary
 *   ("Exclusive features for premium subscribers" by default, "Premium
 *   subscribers features" in the English override). The patch unwraps
 *   the category: its three child preferences are promoted to direct
 *   children of the PreferenceScreen, in order, and the category element
 *   is deleted. (Blanking the title alone left the category's section
 *   spacing behind as an empty gap above the settings.) The category
 *   carries nothing but the title and summary - no key, no other
 *   attributes - and the settings fragment looks its preferences up by
 *   their own keys, which works at any depth, so nothing misses it.
 *   Both strings are also blanked in every values file that defines
 *   them - the default file and all 38 locale overrides - so no premium
 *   wording survives anywhere the strings might still be resolved.
 *
 * The menu edit is guarded: exactly one @id/action_subscribe item must
 * be found and removed, or the patch fails loudly instead of editing an
 * unexpected file. The other items are left as parsed, so a future menu
 * addition survives instead of being wiped by a hardcoded rewrite.
 */
@Suppress("unused")
val removePremiumReferencesPatch = resourcePatch(
    name = "Remove premium references",
    description = "Removes the visible premium branding: the Subscribe / Manage " +
        "subscription entry is deleted from the main screen's menu, and the Premium " +
        "section over the Preferences settings is removed outright (its settings " +
        "move up into the plain list). The settings themselves stay, and the " +
        "subscribe screen remains in the app but is no longer reachable.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MEDIAINFO)

    execute {
        // Validate every anchor (settings category, menu item, premium
        // strings) before mutating any file, so a failed check cannot
        // leave earlier files already rewritten.
        // Unwrap the Premium category in the Preferences screen: promote its
        // child preferences into the screen, then delete the category, so no
        // empty section header (or its spacing) remains above them.
        val settingsPath = "res/xml/fragment_settings.xml"
        val settingsFile = get(settingsPath)
        val settingsDoc = DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(settingsFile)
        val categories = settingsDoc.getElementsByTagName("PreferenceCategory")
        if (categories.length != 1) {
            throw PatchException(
                "MediaInfo anchor failed: expected exactly 1 PreferenceCategory in " +
                    "$settingsPath, found ${categories.length}."
            )
        }
        val category = categories.item(0) as Element
        // The category must be the premium one, identified by its title
        // attribute on the parsed element, not by text anywhere in the
        // file. Queried by namespace URI, not the literal android: prefix.
        val categoryTitle = category.getAttributeNS(
            "http://schemas.android.com/apk/res/android", "title"
        )
        if (categoryTitle != "@string/premium_title") {
            throw PatchException(
                "MediaInfo anchor failed: PreferenceCategory in $settingsPath " +
                    "has title \"$categoryTitle\" " +
                    "(expected @string/premium_title)."
            )
        }
        val screen = category.parentNode
            ?: throw PatchException("MediaInfo anchor failed: premium category has no parent.")
        val promoted = mutableListOf<Node>()
        for (i in 0 until category.childNodes.length) {
            val child = category.childNodes.item(i)
            if (child is Element) promoted += child
        }
        if (promoted.size != 3) {
            throw PatchException(
                "MediaInfo anchor failed: expected 3 preferences inside the premium " +
                    "category, found ${promoted.size}."
            )
        }
        // Delete the subscription entry from the main menu, leaving every
        // other item and attribute as parsed.
        val menuPath = "res/menu/menu_main.xml"
        val menuFile = get(menuPath)
        val menuDoc = DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(menuFile)
        val menuItems = menuDoc.getElementsByTagName("item")
        val subscribeItems = mutableListOf<Node>()
        for (i in 0 until menuItems.length) {
            val element = menuItems.item(i) as Element
            val itemId = element.getAttributeNS(
                "http://schemas.android.com/apk/res/android", "id"
            )
            if (itemId == "@id/action_subscribe") {
                subscribeItems += element
            }
        }
        if (subscribeItems.size != 1) {
            throw PatchException(
                "MediaInfo anchor failed: expected exactly 1 @id/action_subscribe " +
                    "item in $menuPath, found ${subscribeItems.size}."
            )
        }
        // Blank the Preferences category's premium title and summary in the
        // default values file (the anchor: both strings must be there) and
        // in every locale override that defines its own text. Open and
        // validate every file first, holding the documents open, so a
        // locale that fails to parse cannot leave earlier files already
        // blanked and written back on close.
        val defaultFile = PREMIUM_STRING_FILES.first()
        val stringDocuments = mutableListOf<Document>()
        try {
            val blankTargets = mutableListOf<Element>()
            val defaultDocument = document(defaultFile)
            stringDocuments += defaultDocument
            val premiumStrings = findPremiumStrings(defaultDocument)
            // Per-key counts, so a duplicate of one key cannot mask a
            // missing other key. Validated before any mutation.
            val counts = PREMIUM_STRINGS.associateWith { key ->
                premiumStrings.count { it.getAttribute("name") == key }
            }
            if (!PREMIUM_STRINGS.all { counts[it] == 1 }) {
                throw PatchException(
                    "MediaInfo anchor failed: expected each premium string " +
                        "exactly once in $defaultFile, found $counts."
                )
            }
            blankTargets += premiumStrings
            for (path in PREMIUM_STRING_FILES.drop(1)) {
                // Locale not present in this build's decoded resources:
                // nothing to blank. A present file that fails to parse
                // still throws, before anything is mutated.
                if (get(path).exists()) {
                    val localeDocument = document(path)
                    stringDocuments += localeDocument
                    blankTargets += findPremiumStrings(localeDocument)
                }
            }
            blankTargets.forEach { it.textContent = "" }
        } finally {
            // Close every document even if one close fails, so no
            // handle is left open and no blanked file is skipped.
            var firstFailure: Throwable? = null
            for (doc in stringDocuments) {
                try {
                    doc.close()
                } catch (t: Throwable) {
                    if (firstFailure == null) firstFailure = t
                    else firstFailure.addSuppressed(t)
                }
            }
            firstFailure?.let { throw it }
        }

        // insertBefore moves each node out of the category, keeping order.
        for (child in promoted) screen.insertBefore(child, category)
        screen.removeChild(category)
        val transformer = TransformerFactory.newInstance().newTransformer()
        transformer.setOutputProperty(OutputKeys.ENCODING, "utf-8")
        settingsFile.outputStream().use { transformer.transform(DOMSource(settingsDoc), StreamResult(it)) }

        subscribeItems.forEach { it.parentNode?.removeChild(it) }
        val menuTransformer = TransformerFactory.newInstance().newTransformer()
        menuTransformer.setOutputProperty(OutputKeys.ENCODING, "utf-8")
        menuFile.outputStream().use {
            menuTransformer.transform(DOMSource(menuDoc), StreamResult(it))
        }
    }
}
