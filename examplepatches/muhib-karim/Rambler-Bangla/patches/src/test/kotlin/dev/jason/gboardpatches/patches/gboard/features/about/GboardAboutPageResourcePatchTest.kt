package dev.jason.gboardpatches.patches.gboard.features.about

import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_AUTHOR
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_AUTHOR_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_REPOSITORY_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_SUPPORT_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_VERSION
import java.nio.charset.StandardCharsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class GboardAboutPageResourcePatchTest {
    private val fullOrder = listOf("gboard_about_patch_version", "gboard_about_author", "gboard_about_app_updates", ABOUT_BUY_ME_A_COFFEE_KEY)
    private val noUpdatesOrder = listOf("gboard_about_patch_version", "gboard_about_author", ABOUT_BUY_ME_A_COFFEE_KEY)

    @Test
    fun `stock about rows stay intact and one ordered Rambler section is appended`() {
        val fixture = fixtureBytes()
        assertEquals(FIXTURE_SHA256, sha256Upper(String(fixture, StandardCharsets.UTF_8).replace("\r\n", "\n").toByteArray(StandardCharsets.UTF_8)))
        val doc = parseTestXml(fixture)
        val stock = doc.documentElement.childElements().toList()
        val origVersion = stock.last().cloneNode(true)
        assertEquals(4, stock.size)
        assertEquals(ABOUT_PREF_CLASS, stock.last().tagName)
        assertEquals(VERSION_KEY, stock.last().testAndroidAttr("key"))

        applyGboardAboutPagePatch(doc)
        val children = doc.documentElement.childElements().toList()
        assertEquals(5, children.size)
        for (i in 0..2) assertTrue(stock[i].isEqualNode(children[i]))
        assertEquals(VERSION_KEY, children[3].testAndroidAttr("key"))
        assertTrue(origVersion.isEqualNode(children[3]))
        assertRamblerCategory(children[4], fullOrder)
        assertFullRows(children[4].childElements().toList(), null)
    }

    @Test
    fun `explicit target package is written to About app updates intent`() {
        val doc = parseTestXml(fixtureBytes()).also { applyGboardAboutPagePatch(it, "com.aidev2024.ramblerbangla") }
        assertUpdatesRow(ramblerCategory(doc).childElements().toList()[2], "com.aidev2024.ramblerbangla")
    }

    @Test
    fun `standalone Gboard build without RamblerEnhancementsActivity omits app updates row`() {
        assertFalse(hasRamblerEnhancementsActivity(parseTestXml("""<manifest xmlns:android="$ANDROID_NS" package="com.aidev2024.ramblerbangla"><application><activity android:name="com.google.android.libraries.inputmethod.launcher.LauncherActivity" /></application></manifest>""")))
        assertTrue(hasRamblerEnhancementsActivity(parseTestXml("""<manifest xmlns:a="$ANDROID_NS" package="com.aidev2024.ramblerbangla"><application><activity a:name="dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity" a:exported="false" /></application></manifest>""")))
        val doc = parseTestXml(fixtureBytes())
        applyGboardAboutPagePatch(doc, "com.aidev2024.ramblerbangla", includeAppUpdates = false)
        assertEquals(5, doc.documentElement.childElements().count())
        assertRamblerCategory(ramblerCategory(doc), noUpdatesOrder)
        assertAboutRow(ramblerCategory(doc).childElements().toList()[2], ABOUT_BUY_ME_A_COFFEE_KEY, "Buy Me a Coffee", "Support Rambler Bangla development", GBOARD_PATCH_SUPPORT_URL)
        assertEquals(0, doc.countTestAndroidKey("gboard_about_app_updates"))
        applyGboardAboutPagePatch(doc, "com.aidev2024.ramblerbangla", includeAppUpdates = true)
        assertRamblerCategory(ramblerCategory(doc), fullOrder)
        applyGboardAboutPagePatch(doc, "com.aidev2024.ramblerbangla", includeAppUpdates = false)
        assertRamblerCategory(ramblerCategory(doc), noUpdatesOrder)
    }

    @Test
    fun `about page transformation is idempotent`() {
        val doc = parseTestXml(fixtureBytes()).also { repeat(2) { _ -> applyGboardAboutPagePatch(it) } }
        val children = doc.documentElement.childElements().toList()
        assertEquals(5, children.size)
        assertEquals(1, children.count { it.testAndroidAttr("key") == ABOUT_RAMBLER_CATEGORY_KEY })
        val category = ramblerCategory(doc)
        assertRamblerCategory(category, fullOrder)
        assertEquals(4, category.childElements().count())
        fullOrder.forEach { assertEquals(1, doc.countTestAndroidKey(it)) }
    }

    @Test
    fun `legacy flat rows from 4015 are moved into the ordered section without duplicates`() {
        val doc = parseTestXml(fixtureBytes()).also { applyGboardAboutPagePatch(it) }
        val screen = doc.documentElement
        val category = ramblerCategory(doc)
        val rows = category.childElements().toList()
        screen.removeChild(category)
        rows.forEach(screen::appendChild)
        applyGboardAboutPagePatch(doc)
        assertEquals(5, screen.childElements().count())
        assertRamblerCategory(ramblerCategory(doc), fullOrder)
        assertEquals(1, doc.countTestAndroidKey(ABOUT_BUY_ME_A_COFFEE_KEY))
    }

    @Test
    fun `authentic v40_15 flat rows with reversed order old metadata and stale intent fields are normalized`() {
        val doc = parseTestXml(fixtureBytes())
        val screen = doc.documentElement
        fun addLegacy(key: String, title: String, summary: String, staleIntent: Boolean = false) {
            val row = doc.createElement(ABOUT_PREF_CLASS).apply {
                setAttributeNS(ANDROID_NS, "android:key", key)
                setAttributeNS(ANDROID_NS, "android:title", title)
                setAttributeNS(ANDROID_NS, "android:summary", summary)
            }
            if (staleIntent) row.appendChild(doc.createElement("intent").apply {
                setAttributeNS(ANDROID_NS, "android:action", "dev.abotmaker.old.ACTION")
                setAttributeNS(ANDROID_NS, "android:targetPackage", "com.old.pkg")
                setAttributeNS(ANDROID_NS, "android:targetClass", "com.old.Activity")
                appendChild(doc.createElement("extra").apply {
                    setAttributeNS(ANDROID_NS, "android:name", "legacy"); setAttributeNS(ANDROID_NS, "android:value", "1")
                })
            })
            screen.appendChild(row)
        }
        addLegacy("gboard_about_author", "Legacy Author", "Old Author Name", staleIntent = true)
        addLegacy("gboard_about_patch_version", "Legacy Version", "40.15.0-old")
        addLegacy(ABOUT_BUY_ME_A_COFFEE_KEY, "Old Donate", "Old summary")
        addLegacy(ABOUT_APP_UPDATES_KEY, "Old Updates", "Old updates summary")
        applyGboardAboutPagePatch(doc, targetPackage = "com.aidev2024.ramblerbangla")
        assertEquals(5, screen.childElements().count())
        ramblerCategory(doc).let { cat -> assertRamblerCategory(cat, fullOrder); assertFullRows(cat.childElements().toList(), "com.aidev2024.ramblerbangla") }
    }

    @Test
    fun `reapplying with null or blank targetPackage removes stale targetPackage attribute`() {
        val doc = parseTestXml(fixtureBytes())
        fun pkgAttr() = ramblerCategory(doc).childElements().toList()[2].childElements("intent").single().testAndroidAttr("targetPackage")
        applyGboardAboutPagePatch(doc, targetPackage = "com.aidev2024.ramblerbangla")
        assertEquals("com.aidev2024.ramblerbangla", pkgAttr())
        applyGboardAboutPagePatch(doc, targetPackage = null); assertEquals(null, pkgAttr())
        applyGboardAboutPagePatch(doc, targetPackage = "com.aidev2024.ramblerbangla")
        applyGboardAboutPagePatch(doc, targetPackage = "   "); assertEquals(null, pkgAttr())
    }

    @Test
    fun `wrong-tag category and duplicate wrong-tag rows are replaced and deduplicated`() {
        val doc = parseTestXml(fixtureBytes())
        val screen = doc.documentElement
        fun pref(tag: String, key: String, title: String? = null) = doc.createElement(tag).apply {
            setAttributeNS(ANDROID_NS, "android:key", key); title?.let { setAttributeNS(ANDROID_NS, "android:title", it) }
        }
        screen.appendChild(pref("Preference", ABOUT_RAMBLER_CATEGORY_KEY, "Wrong Tag"))
        screen.appendChild(pref("Preference", "gboard_about_author", "Stale Wrong Tag Author"))
        screen.appendChild(pref("Preference", "gboard_about_patch_version"))
        screen.appendChild(pref(ABOUT_PREF_CLASS, "gboard_about_patch_version"))
        applyGboardAboutPagePatch(doc)
        assertEquals(5, screen.childElements().count())
        assertRamblerCategory(ramblerCategory(doc), fullOrder)
        (fullOrder + ABOUT_RAMBLER_CATEGORY_KEY).forEach { assertEquals("Expected single element for key $it", 1, doc.countTestAndroidKey(it)) }
    }

    @Test
    fun `non-last version anchor places Rambler category directly after version row`() {
        val doc = parseTestXml(fixtureBytes())
        val screen = doc.documentElement
        screen.appendChild(doc.createElement("Preference").apply {
            setAttributeNS(ANDROID_NS, "android:key", "trailing_stock_row"); setAttributeNS(ANDROID_NS, "android:title", "Trailing Stock")
        })
        applyGboardAboutPagePatch(doc)
        screen.insertBefore(doc.createTextNode("\n    "), ramblerCategory(doc))
        val snapshot = screen.cloneNode(true)
        applyGboardAboutPagePatch(doc)
        val children = screen.childElements().toList()
        assertEquals(6, children.size)
        assertEquals(listOf(VERSION_KEY, ABOUT_RAMBLER_CATEGORY_KEY, "trailing_stock_row"), children.drop(3).map { it.testAndroidAttr("key") })
        assertTrue("Whitespace between version row and category must not churn DOM on reapply", snapshot.isEqualNode(screen))
    }

    @Test
    fun `about page patch declares Gboard target compatibility`() {
        val compat = checkNotNull(gboardAboutPageResourcePatch.compatibility)
        assertEquals(1, compat.size)
        assertTrue(compat.single() === COMPATIBILITY_GBOARD)
    }

    @Test
    fun `morphe sanitized 1853 version key remains the exact insertion anchor`() {
        val doc = parseTestXml(String(fixtureBytes(), StandardCharsets.UTF_8).replace("@string/APKTOOL_RENAMED_", "@string/string_"))
            .also { applyGboardAboutPagePatch(it) }
        val children = doc.documentElement.childElements().toList()
        assertEquals(5, children.size)
        assertEquals("@string/string_0x7f140b30", children[3].testAndroidAttr("key"))
        assertRamblerCategory(children[4], fullOrder)
    }

    @Test
    fun `canonical Android namespace remains valid with another XML prefix`() {
        val doc = parseTestXml(String(fixtureBytes(), StandardCharsets.UTF_8).replace("xmlns:android=", "xmlns:a=").replace("android:", "a:"))
            .also { applyGboardAboutPagePatch(it) }
        val children = doc.documentElement.childElements().toList()
        assertEquals(5, children.size)
        assertEquals(VERSION_KEY, children[3].testAndroidAttr("key"))
        assertRamblerCategory(children[4], fullOrder)
    }

    @Test
    fun `decoy current-version title and historical key cannot steal the 1853 anchor`() {
        val doc = parseTestXml(fixtureBytes())
        val screen = doc.documentElement
        val stockVersion = screen.childElements().last()
        val titleDecoy = doc.createElement("Preference").apply {
            setAttributeNS(ANDROID_NS, "android:key", "unrelated_key"); setAttributeNS(ANDROID_NS, "android:title", "@string/APKTOOL_RENAMED_0x7f140b3a")
        }
        val oldKeyDecoy = doc.createElement(ABOUT_PREF_CLASS).apply {
            setAttributeNS(ANDROID_NS, "android:key", "@string/APKTOOL_RENAMED_0x7f140c23"); setAttributeNS(ANDROID_NS, "android:title", "Morse settings")
        }
        screen.insertBefore(titleDecoy, stockVersion); screen.insertBefore(oldKeyDecoy, stockVersion)
        applyGboardAboutPagePatch(doc)
        val children = screen.childElements().toList()
        assertEquals(7, children.size)
        assertTrue(children[3].isSameNode(titleDecoy) && children[4].isSameNode(oldKeyDecoy) && children[5].isSameNode(stockVersion))
        assertRamblerCategory(children[6], fullOrder)
    }

    @Test
    fun `duplicate exact version keys are rejected before any mutation`() =
        assertRejectedWithoutMutation(parseTestXml(fixtureBytes()).apply { documentElement.appendChild(documentElement.childElements().last().cloneNode(true)) })

    @Test
    fun `version key on another preference class is rejected before any mutation`() {
        val doc = parseTestXml(fixtureBytes())
        val screen = doc.documentElement
        val stockVersion = screen.childElements().last()
        val wrongClass = doc.createElement("Preference").also { el ->
            (0 until stockVersion.attributes.length).map { stockVersion.attributes.item(it) }.forEach { el.setAttributeNS(it.namespaceURI, it.nodeName, it.nodeValue) }
        }
        screen.replaceChild(wrongClass, stockVersion)
        assertRejectedWithoutMutation(doc)
    }

    @Test fun `version key with a non-version title is rejected before any mutation`() = assertRejectedVersionAttr("android:title", "@string/APKTOOL_RENAMED_0x7f140c23")
    @Test fun `historical 1803 key is not an active fallback`() = assertRejectedVersionAttr("android:key", "@string/APKTOOL_RENAMED_0x7f140c23")
    @Test fun `mixed raw and sanitized identities are rejected before any mutation`() = assertRejectedVersionAttr("android:title", "@string/string_0x7f140b3a")

    @Test
    fun `canonical version row metadata is required before mutation`() {
        mapOf("persistent" to "true", "focusable" to "true", "selectable" to "true", "maxLines" to "1").forEach { (k, v) -> assertRejectedVersionAttr("android:$k", v) }
    }

    private fun assertRejectedVersionAttr(qualifiedName: String, value: String) =
        assertRejectedWithoutMutation(parseTestXml(fixtureBytes()).apply { documentElement.childElements().last().setAttributeNS(ANDROID_NS, qualifiedName, value) })

    private fun assertRejectedWithoutMutation(doc: Document) {
        val before = doc.documentElement.cloneNode(true)
        assertThrows(IllegalStateException::class.java) { applyGboardAboutPagePatch(doc) }
        assertTrue("Rejected About input must remain untouched", before.isEqualNode(doc.documentElement))
    }

    private fun assertRamblerCategory(el: Element, expectedKeys: List<String>) {
        assertEquals("androidx.preference.PreferenceCategory", el.tagName)
        assertEquals(ABOUT_RAMBLER_CATEGORY_KEY, el.testAndroidAttr("key"))
        assertEquals(ABOUT_RAMBLER_CATEGORY_TITLE, el.testAndroidAttr("title"))
        assertEquals(expectedKeys, el.childElements().map { it.testAndroidAttr("key") }.toList())
    }

    private fun ramblerCategory(doc: Document) = doc.documentElement.childElements().single { it.testAndroidAttr("key") == ABOUT_RAMBLER_CATEGORY_KEY }

    private fun assertFullRows(rows: List<Element>, targetPackage: String?) {
        assertAboutRow(rows[0], "gboard_about_patch_version", "Patch Version", GBOARD_PATCH_VERSION, GBOARD_PATCH_REPOSITORY_URL)
        assertAboutRow(rows[1], "gboard_about_author", "Author", GBOARD_PATCH_AUTHOR, GBOARD_PATCH_AUTHOR_URL)
        assertUpdatesRow(rows[2], targetPackage)
        assertAboutRow(rows[3], ABOUT_BUY_ME_A_COFFEE_KEY, "Buy Me a Coffee", "Support Rambler Bangla development", GBOARD_PATCH_SUPPORT_URL)
    }

    private fun assertRowMetadata(el: Element, key: String, title: String, summary: String): Element {
        assertEquals(ABOUT_PREF_CLASS, el.tagName)
        assertEquals(key, el.testAndroidAttr("key")); assertEquals(title, el.testAndroidAttr("title")); assertEquals(summary, el.testAndroidAttr("summary"))
        assertEquals("false", el.testAndroidAttr("persistent")); assertEquals("true", el.testAndroidAttr("focusable"))
        assertEquals("true", el.testAndroidAttr("selectable")); assertEquals("100", el.testAndroidAttr("maxLines"))
        return el.childElements("intent").single()
    }

    private fun assertAboutRow(el: Element, key: String, title: String, summary: String, intentUrl: String) =
        assertRowMetadata(el, key, title, summary).let {
            assertEquals("android.intent.action.VIEW", it.testAndroidAttr("action")); assertEquals(intentUrl, it.testAndroidAttr("data"))
            assertEquals(null, it.testAndroidAttr("targetPackage")); assertEquals(null, it.testAndroidAttr("targetClass"))
            assertTrue(it.childElements("extra").toList().isEmpty())
        }

    private fun assertUpdatesRow(el: Element, targetPackage: String?) =
        assertRowMetadata(el, "gboard_about_app_updates", "App updates", "Check GitHub Releases for a newer version").let {
            assertEquals("dev.abotmaker.ramblerenhancements.OPEN_SETTINGS", it.testAndroidAttr("action"))
            assertEquals(targetPackage, it.testAndroidAttr("targetPackage")); assertEquals(ABOUT_APP_UPDATES_TARGET_CLASS, it.testAndroidAttr("targetClass"))
            val extra = it.childElements("extra").single()
            assertEquals("section", extra.testAndroidAttr("name")); assertEquals("updates", extra.testAndroidAttr("value"))
        }

    private fun fixtureBytes() = (CANONICAL_ABOUT_XML.trimIndent() + "\n").toByteArray(StandardCharsets.UTF_8)

    private companion object {
        val CANONICAL_ABOUT_XML = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen android:title="@string/APKTOOL_RENAMED_0x7f140b39" android:key="@string/APKTOOL_RENAMED_0x7f140a69"
              xmlns:android="http://schemas.android.com/apk/res/android">
                <Preference android:persistent="false" android:title="@string/APKTOOL_RENAMED_0x7f140c9e">
                    <intent android:action="android.intent.action.VIEW" android:data="@string/APKTOOL_RENAMED_0x7f1411b6" />
                </Preference>
                <Preference android:persistent="false" android:title="@string/APKTOOL_RENAMED_0x7f140c4d">
                    <intent android:action="android.intent.action.VIEW" android:data="@string/APKTOOL_RENAMED_0x7f140ad7" />
                </Preference>
                <Preference android:persistent="false" android:title="@string/APKTOOL_RENAMED_0x7f140c1c" android:key="@string/APKTOOL_RENAMED_0x7f140a47" android:summary="@string/APKTOOL_RENAMED_0x7f140c1b">
                    <intent android:targetPackage="" android:action="android.intent.action.MAIN" android:targetClass="com.google.android.libraries.social.licenses.LicenseMenuActivity" />
                </Preference>
                <com.google.android.libraries.inputmethod.settings.widget.ExtendedPreference android:persistent="false" android:focusable="false" android:maxLines="100" android:title="@string/APKTOOL_RENAMED_0x7f140b3a" android:selectable="false" android:key="@string/APKTOOL_RENAMED_0x7f140b30" />
            </PreferenceScreen>
        """
        const val FIXTURE_SHA256 = "6789332303973A6D4242BBAFDDD9677DB7E1003615C1E06D8EE40204EF61B927"
        const val VERSION_KEY = "@string/APKTOOL_RENAMED_0x7f140b30"
        const val ABOUT_PREF_CLASS = "com.google.android.libraries.inputmethod.settings.widget.ExtendedPreference"
    }
}
