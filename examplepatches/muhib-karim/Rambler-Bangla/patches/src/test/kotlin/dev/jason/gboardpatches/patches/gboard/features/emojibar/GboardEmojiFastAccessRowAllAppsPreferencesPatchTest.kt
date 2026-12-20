package dev.jason.gboardpatches.patches.gboard.features.emojibar

import dev.jason.gboardpatches.patches.gboard.shared.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEmojiFastAccessRowAllAppsPreferencesPatchTest {
    @Test
    fun `happy path inserts switch directly after stock toggle with stock key as dependency`() {
        val doc = parseTestXml(STOCK_SETTING_EXPRESSION_XML)
        applyAllAppsPreference(doc)
        val children = doc.documentElement.childElements("PreferenceCategory").single().childElements().toList()
        assertEquals(3, children.size)
        assertEquals(STOCK_KEY, children[0].testAndroidAttr("key"))
        val injected = children[1]
        assertEquals("SwitchPreferenceCompat", injected.tagName)
        assertEquals("true", injected.testAndroidAttr("persistent"))
        assertEquals(ALL_APPS_PREFERENCE_KEY, injected.testAndroidAttr("key"))
        assertEquals("Show in all apps", injected.testAndroidAttr("title"))
        assertEquals("Show the emoji row in every app, not only Gboard's built-in app list. Takes effect the next time the keyboard opens.", injected.testAndroidAttr("summary"))
        assertEquals("false", injected.testAndroidAttr("defaultValue"))
        assertEquals(STOCK_KEY, injected.testAndroidAttr("dependency"))
        assertEquals("other_emoji_pref", children[2].testAndroidAttr("key"))
    }

    @Test
    fun `reapplying preference patch is idempotent`() {
        val doc = parseTestXml(STOCK_SETTING_EXPRESSION_XML)
        applyAllAppsPreference(doc)
        val afterFirst = doc.documentElement.cloneNode(true)
        applyAllAppsPreference(doc)
        assertTrue("Second application must be a no-op", afterFirst.isEqualNode(doc.documentElement))
        assertEquals(1, doc.countTestAndroidKey(ALL_APPS_PREFERENCE_KEY))
    }

    @Test
    fun `canonical android namespace works with custom XML prefix and ignores non-android decoys`() {
        val doc = parseTestXml(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:a="$ANDROID_NS" xmlns:app="http://schemas.android.com/apk/res-auto">
                <PreferenceCategory>
                    <Preference a:key="decoy_pref" app:key="$ALL_APPS_PREFERENCE_KEY"><extra app:value="enable_fast_access_bar=true" /></Preference>
                    <SwitchPreferenceCompat a:key="$STOCK_KEY" a:title="Emoji fast-access bar"><extra a:name="flag" a:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
                </PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        applyAllAppsPreference(doc)
        val children = doc.documentElement.childElements("PreferenceCategory").single().childElements().toList()
        assertEquals(listOf("decoy_pref", STOCK_KEY, ALL_APPS_PREFERENCE_KEY), children.map { it.testAndroidAttr("key") })
        assertEquals(STOCK_KEY, children[2].testAndroidAttr("dependency"))
    }

    @Test
    fun `wrong-tag existing node is replaced by SwitchPreferenceCompat right after stock toggle`() {
        val doc = parseTestXml(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <Preference android:key="$ALL_APPS_PREFERENCE_KEY" android:title="Stale" />
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$STOCK_KEY"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" />
                </PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        applyAllAppsPreference(doc)
        assertEquals(1, doc.countTestAndroidKey(ALL_APPS_PREFERENCE_KEY))
        assertEquals(1, doc.documentElement.childElements().count())
        val children = doc.documentElement.childElements("PreferenceCategory").single().childElements().toList()
        assertEquals(listOf(STOCK_KEY, ALL_APPS_PREFERENCE_KEY, "other_emoji_pref"), children.map { it.testAndroidAttr("key") })
        assertEquals("SwitchPreferenceCompat", children[1].tagName)
        assertEquals(STOCK_KEY, children[1].testAndroidAttr("dependency"))
    }

    @Test
    fun `duplicate nodes are deduplicated to one SwitchPreferenceCompat after stock toggle`() {
        val doc = parseTestXml(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <Preference android:key="$ALL_APPS_PREFERENCE_KEY" />
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$ALL_APPS_PREFERENCE_KEY" android:title="Old1" />
                    <SwitchPreferenceCompat android:key="$STOCK_KEY"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" />
                    <SwitchPreferenceCompat android:key="$ALL_APPS_PREFERENCE_KEY" android:title="Old2" />
                </PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        applyAllAppsPreference(doc)
        assertEquals(1, doc.countTestAndroidKey(ALL_APPS_PREFERENCE_KEY))
        val children = doc.documentElement.childElements("PreferenceCategory").single().childElements().toList()
        assertEquals(listOf(STOCK_KEY, ALL_APPS_PREFERENCE_KEY, "other_emoji_pref"), children.map { it.testAndroidAttr("key") })
        assertEquals("SwitchPreferenceCompat", children[1].tagName)
        assertEquals("Show in all apps", children[1].testAndroidAttr("title"))
    }

    @Test
    fun `mispositioned existing switch is moved directly after stock toggle`() {
        val doc = parseTestXml(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory>
                    <SwitchPreferenceCompat android:key="$STOCK_KEY"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" />
                    <SwitchPreferenceCompat android:key="$ALL_APPS_PREFERENCE_KEY" />
                </PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        applyAllAppsPreference(doc)
        val children = doc.documentElement.childElements("PreferenceCategory").single().childElements().toList()
        assertEquals(listOf(STOCK_KEY, ALL_APPS_PREFERENCE_KEY, "other_emoji_pref"), children.map { it.testAndroidAttr("key") })
    }

    @Test
    fun `missing flag marker fails closed`() {
        assertFailsClosed("""<PreferenceScreen xmlns:android="$ANDROID_NS"><PreferenceCategory><SwitchPreferenceCompat android:key="$STOCK_KEY" /></PreferenceCategory></PreferenceScreen>""")
    }

    @Test
    fun `duplicate flag markers fail closed`() {
        assertFailsClosed(
            """
            <PreferenceScreen xmlns:android="$ANDROID_NS"><PreferenceCategory>
                <SwitchPreferenceCompat android:key="$STOCK_KEY"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
                <SwitchPreferenceCompat android:key="second_toggle"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
            </PreferenceCategory></PreferenceScreen>
            """.trimIndent(),
        )
    }

    @Test
    fun `unexpected stock toggle tag fails closed`() {
        assertFailsClosed("""<PreferenceScreen xmlns:android="$ANDROID_NS"><PreferenceCategory><Preference android:key="$STOCK_KEY"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></Preference></PreferenceCategory></PreferenceScreen>""")
    }

    @Test
    fun `blank or missing stock toggle key fails closed`() {
        assertFailsClosed("""<PreferenceScreen xmlns:android="$ANDROID_NS"><PreferenceCategory><SwitchPreferenceCompat android:title="No key"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat></PreferenceCategory></PreferenceScreen>""")
    }

    private fun assertFailsClosed(xml: String) {
        assertThrows(IllegalStateException::class.java) { applyAllAppsPreference(parseTestXml("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n$xml")) }
    }

    private companion object {
        const val STOCK_KEY = "@string/APKTOOL_RENAMED_0x7f140949"
        val STOCK_SETTING_EXPRESSION_XML = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="$ANDROID_NS">
                <PreferenceCategory android:title="Emoji">
                    <SwitchPreferenceCompat android:key="$STOCK_KEY" android:title="Emoji fast-access bar"><extra android:name="flag" android:value="enable_fast_access_bar=true" /></SwitchPreferenceCompat>
                    <SwitchPreferenceCompat android:key="other_emoji_pref" android:title="Other" />
                </PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
    }
}
