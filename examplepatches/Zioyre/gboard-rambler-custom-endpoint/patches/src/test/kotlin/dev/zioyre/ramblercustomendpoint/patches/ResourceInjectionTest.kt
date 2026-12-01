package dev.zioyre.ramblercustomendpoint.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class ResourceInjectionTest {
    private fun parse(xml: String): Document = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
    }.newDocumentBuilder().parse(InputSource(StringReader(xml.trimIndent())))

    @Test
    fun manifestActivityIsNonExportedExplicitAndIdempotentNextToRamblerEnhancements() {
        val manifest = parse(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin">
                <application>
                    <activity android:name="dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity" android:exported="false">
                        <intent-filter><action android:name="dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"/></intent-filter>
                    </activity>
                </application>
            </manifest>
            """,
        )
        ResourceInjection.registerSettingsActivity(manifest)
        ResourceInjection.registerSettingsActivity(manifest)
        val activities = manifest.documentElement.childElements("application").single().childElements("activity")
        assertEquals(2, activities.size)
        val ours = activities.single { it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS }
        assertEquals("false", ours.androidAttr("exported"))
        val actions = ours.childElements("intent-filter").single().childElements("action")
        assertEquals(listOf(OPEN_SETTINGS_ACTION), actions.map { it.androidAttr("name") })
        assertEquals(
            "android.intent.category.DEFAULT",
            ours.childElements("intent-filter").single().childElements("category").single().androidAttr("name"),
        )
    }

    @Test
    fun jetsonVoiceEntrySitsAboveHelpAndFeedbackAndBesideRamblerEnhancements() {
        val screen = parse(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <Preference android:key="rambler_dictionary"/>
                <androidx.preference.PreferenceCategory android:key="rambler_enh_cat_instructions"/>
                <androidx.preference.PreferenceCategory android:key="rambler_enh_cat_enhancements"/>
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="pref_key_jetson_feedback"/>
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
            """,
        )
        ResourceInjection.injectJetsonVoiceEntry(screen)
        ResourceInjection.injectJetsonVoiceEntry(screen)
        val top = screen.documentElement.childElements()
        val keys = top.map { it.androidAttr("key") }
        assertEquals(
            listOf("rambler_dictionary", "rambler_enh_cat_instructions", "rambler_enh_cat_enhancements",
                PREF_KEY_CATEGORY, null),
            keys,
        )
        val category = top.single { it.androidAttr("key") == PREF_KEY_CATEGORY }
        assertEquals("androidx.preference.PreferenceCategory", category.tagName)
        val pref = category.childElements("Preference").single()
        assertEquals(PREF_KEY_ENTRY, pref.androidAttr("key"))
        assertEquals("false", pref.androidAttr("persistent"))
        assertEquals(OPEN_SETTINGS_ACTION, pref.childElements("intent").single().androidAttr("action"))
    }

    @Test
    fun jetsonVoiceEntryIsAppendedWhenNoCategoryExists() {
        val screen = parse(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <Preference android:key="a"/>
            </PreferenceScreen>
            """,
        )
        ResourceInjection.injectJetsonVoiceEntry(screen)
        val last = screen.documentElement.childElements().last()
        assertEquals(PREF_KEY_CATEGORY, last.androidAttr("key"))
    }

    @Test
    fun voiceScreensGetOneEntryEach() {
        val screen = parse(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <PreferenceCategory/>
                <PreferenceCategory><Preference android:key="rambler_enhancements_entry"/></PreferenceCategory>
            </PreferenceScreen>
            """,
        )
        ResourceInjection.injectVoiceEntry(screen)
        ResourceInjection.injectVoiceEntry(screen)
        val ours = screen.documentElement.childElements().filter { it.androidAttr("key") == PREF_KEY_VOICE_CATEGORY }
        assertEquals(1, ours.size)
        assertEquals("PreferenceCategory", ours.single().tagName)
        assertTrue(screen.hasKey("rambler_enhancements_entry"))
    }

    @Test
    fun stringsAreAddedOnceAndExistingNamesArePreserved() {
        val strings = parse(
            """
            <resources><string name="rce_entry_title">Kept</string><string name="other">x</string></resources>
            """,
        )
        ResourceInjection.ensureStrings(strings)
        ResourceInjection.ensureStrings(strings)
        val all = strings.documentElement.childElements("string")
        assertEquals(4, all.size)
        assertEquals("Kept", all.first { it.getAttribute("name") == STRING_ENTRY_TITLE }.textContent)
        val names = all.map { it.getAttribute("name") }
        assertEquals(names.toSet().size, names.size)
    }
}
