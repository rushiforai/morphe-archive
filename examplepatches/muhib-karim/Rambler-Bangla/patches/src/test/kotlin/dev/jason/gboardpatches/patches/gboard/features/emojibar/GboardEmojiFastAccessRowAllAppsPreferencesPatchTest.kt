package dev.jason.gboardpatches.patches.gboard.features.emojibar

import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.elements
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class GboardEmojiFastAccessRowAllAppsPreferencesPatchTest {
    @Test
    fun `happy path inserts switch directly after stock toggle with stock key as dependency`() {
        val document = parse(STOCK_SETTING_EXPRESSION_XML)

        applyAllAppsPreference(document)

        val category = document.documentElement.childElements("PreferenceCategory").single()
        val children = category.childElements().toList()
        assertEquals(3, children.size)
        assertEquals(STOCK_KEY, androidAttr(children[0], "key"))
        val injected = children[1]
        assertEquals("SwitchPreferenceCompat", injected.tagName)
        assertEquals("true", androidAttr(injected, "persistent"))
        assertEquals(ALL_APPS_PREFERENCE_KEY, androidAttr(injected, "key"))
        assertEquals("Show in all apps", androidAttr(injected, "title"))
        assertEquals(
            "Show the emoji row in every app, not only Gboard's built-in app list. " +
                "Takes effect the next time the keyboard opens.",
            androidAttr(injected, "summary"),
        )
        assertEquals("false", androidAttr(injected, "defaultValue"))
        assertEquals(STOCK_KEY, androidAttr(injected, "dependency"))
        assertEquals("other_emoji_pref", androidAttr(children[2], "key"))
    }

    @Test
    fun `reapplying preference patch is idempotent`() {
        val document = parse(STOCK_SETTING_EXPRESSION_XML)

        applyAllAppsPreference(document)
        val afterFirst = document.documentElement.cloneNode(true)
        applyAllAppsPreference(document)

        assertTrue("Second application must be a no-op", afterFirst.isEqualNode(document.documentElement))
        assertEquals(1, countKey(document, ALL_APPS_PREFERENCE_KEY))
    }

    @Test
    fun `canonical android namespace works with custom XML prefix and ignores non-android decoys`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:a="$ANDROID_NS" xmlns:app="http://schemas.android.com/apk/res-auto">
                <PreferenceCategory>
                    <Preference a:key="decoy_pref" app:key="$ALL_APPS_PREFERENCE_KEY">
                        <extra app:value="enable_fast_access_bar=true" />
                    </Preference>
                    <SwitchPreferenceCompat a:key="$STOCK_KEY" a:title="Emoji fast-access bar">
                        <extra a:name="flag" a:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        applyAllAppsPreference(document)

        val category = document.documentElement.childElements("PreferenceCategory").single()
        val children = category.childElements().toList()
        assertEquals(3, children.size)
        assertEquals("decoy_pref", androidAttr(children[0], "key"))
        assertEquals(STOCK_KEY, androidAttr(children[1], "key"))
        assertEquals(ALL_APPS_PREFERENCE_KEY, androidAttr(children[2], "key"))
        assertEquals(STOCK_KEY, androidAttr(children[2], "dependency"))
    }

    @Test
    fun `wrong-tag existing node is replaced by SwitchPreferenceCompat right after stock toggle`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <Preference android:key="$ALL_APPS_PREFERENCE_KEY" android:title="Stale" />
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$STOCK_KEY">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" />
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        applyAllAppsPreference(document)

        assertEquals(1, countKey(document, ALL_APPS_PREFERENCE_KEY))
        assertEquals(1, document.documentElement.childElements().count())
        val children = document.documentElement.childElements("PreferenceCategory").single()
            .childElements().toList()
        assertEquals(listOf(STOCK_KEY, ALL_APPS_PREFERENCE_KEY, "other_emoji_pref"), children.map { androidAttr(it, "key") })
        assertEquals("SwitchPreferenceCompat", children[1].tagName)
        assertEquals(STOCK_KEY, androidAttr(children[1], "dependency"))
    }

    @Test
    fun `duplicate nodes are deduplicated to one SwitchPreferenceCompat after stock toggle`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <Preference android:key="$ALL_APPS_PREFERENCE_KEY" />
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$ALL_APPS_PREFERENCE_KEY" android:title="Old1" />
                    <SwitchPreferenceCompat android:key="$STOCK_KEY">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" />
                    <SwitchPreferenceCompat android:key="$ALL_APPS_PREFERENCE_KEY" android:title="Old2" />
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        applyAllAppsPreference(document)

        assertEquals(1, countKey(document, ALL_APPS_PREFERENCE_KEY))
        val children = document.documentElement.childElements("PreferenceCategory").single()
            .childElements().toList()
        assertEquals(
            listOf(STOCK_KEY, ALL_APPS_PREFERENCE_KEY, "other_emoji_pref"),
            children.map { androidAttr(it, "key") },
        )
        assertEquals("SwitchPreferenceCompat", children[1].tagName)
        assertEquals("Show in all apps", androidAttr(children[1], "title"))
    }

    @Test
    fun `mispositioned existing switch is moved directly after stock toggle`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$STOCK_KEY">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" />
                    <SwitchPreferenceCompat android:key="$ALL_APPS_PREFERENCE_KEY" />
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        applyAllAppsPreference(document)

        val children = document.documentElement.childElements("PreferenceCategory").single()
            .childElements().toList()
        assertEquals(
            listOf(STOCK_KEY, ALL_APPS_PREFERENCE_KEY, "other_emoji_pref"),
            children.map { androidAttr(it, "key") },
        )
    }

    @Test
    fun `missing flag marker fails closed`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$STOCK_KEY" />
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        assertThrows(IllegalStateException::class.java) { applyAllAppsPreference(document) }
    }

    @Test
    fun `duplicate flag markers fail closed`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$STOCK_KEY">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="second_toggle">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        assertThrows(IllegalStateException::class.java) { applyAllAppsPreference(document) }
    }

    @Test
    fun `unexpected stock toggle tag fails closed`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory>
                    <Preference android:key="$STOCK_KEY">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </Preference>
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        assertThrows(IllegalStateException::class.java) { applyAllAppsPreference(document) }
    }

    @Test
    fun `blank or missing stock toggle key fails closed`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:title="No key">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val document = parse(xml)

        assertThrows(IllegalStateException::class.java) { applyAllAppsPreference(document) }
    }

    private fun countKey(document: Document, key: String): Int =
        document.documentElement.getElementsByTagName("*").elements()
            .count { element -> androidAttr(element, "key") == key }

    private fun androidAttr(element: Element, localName: String): String? =
        element.getAttributeNS(ANDROID_NS, localName).takeIf { it.isNotBlank() }
            ?: element.getAttribute("android:$localName").takeIf { it.isNotBlank() }

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray(StandardCharsets.UTF_8)))

    private companion object {
        const val STOCK_KEY = "@string/APKTOOL_RENAMED_0x7f140949"
        val STOCK_SETTING_EXPRESSION_XML = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory android:title="Emoji">
                    <SwitchPreferenceCompat android:key="$STOCK_KEY" android:title="Emoji fast-access bar">
                        <extra android:name="flag" android:value="enable_fast_access_bar=true" />
                    </SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" android:title="Other" />
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
    }
}
