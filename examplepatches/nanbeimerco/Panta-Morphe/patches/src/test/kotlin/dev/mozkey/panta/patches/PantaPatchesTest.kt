package dev.mozkey.panta.patches

import dev.mozkey.panta.patches.branding.rebrandLabelText
import dev.mozkey.panta.patches.keys.addModeKeySwipes
import dev.mozkey.panta.patches.keys.nameQuestionMarks
import dev.mozkey.panta.patches.settings.MOZKEY_SETTINGS_ACTIVITY_CLASS
import dev.mozkey.panta.patches.settings.MOZKEY_SETTINGS_ENTRY_KEY
import dev.mozkey.panta.patches.settings.MOZKEY_TUTORIAL_ACTIVITY_CLASS
import dev.mozkey.panta.patches.settings.applyFitSettings
import dev.mozkey.panta.patches.settings.applyGlassSettings
import dev.mozkey.panta.patches.settings.applyMozkeySettings
import dev.mozkey.panta.patches.theme.GLASS_ACCENTS
import dev.mozkey.panta.patches.theme.GLASS_THEMES
import dev.mozkey.panta.patches.theme.glassMetadata
import dev.mozkey.panta.patches.theme.glassSheet
import dev.mozkey.panta.patches.theme.glassThemeName
import dev.mozkey.panta.patches.theme.registerScienceThemeInArrays
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.xml.sax.InputSource

class PantaPatchesTest {
    private fun parseXml(xml: String): Document {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }
        return factory.newDocumentBuilder().parse(InputSource(StringReader(xml)))
    }

    @Test
    fun `publishes Panta patches, all on but Offline Mode`() {
        val names = pantaPublishedPatches.map { it.name }.toSet()
        assertEquals(
            setOf("Mozkey Japanese Engine", "Panta Science Theme", "Panta Branding", "Panta Offline Mode"),
            names,
        )
        assertTrue(pantaPublishedPatches.filter { it.name != "Panta Offline Mode" }.all { it.default })
        assertTrue(!pantaOfflinePatch.default)
    }

    @Test
    fun `removeInternetPermission drops INTERNET and keeps the others`() {
        val manifest = parseXml(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="x">
                <uses-permission android:name="android.permission.INTERNET" />
                <uses-permission android:name="android.permission.VIBRATE" />
                <application />
            </manifest>
            """.trimIndent(),
        )
        assertEquals(1, dev.mozkey.panta.patches.offline.removeInternetPermission(manifest))
        val perms = manifest.getElementsByTagName("uses-permission")
        assertEquals(1, perms.length)
        assertEquals(
            "android.permission.VIBRATE",
            (perms.item(0) as org.w3c.dom.Element).getAttributeNS("http://schemas.android.com/apk/res/android", "name"),
        )
    }

    @Test
    fun `addModeKeySwipes goes back with a swipe to the left on the three-state key only`() {
        fun key(id: String, to: String) = """<softkey id="@id/$id">
            <action data="$to" keycode="SWITCH_KEYBOARD" type="PRESS" /><icon value="@drawable/$id" /></softkey>"""
        val doc = parseXml(
            "<softkeys><softkey_list>" + key("symbol", "rich_symbol") + key("a", "tri_state_digit") +
                key("one", "prime") + key("kana", "alphabet") + key("two_state_a", "alphabet") +
                key("two_state_kana", "prime") + "</softkey_list></softkeys>",
        )
        assertEquals(3, addModeKeySwipes(doc))
        val keys = doc.getElementsByTagName("softkey")
        val sensitivity = (0 until keys.length).map { (keys.item(it) as org.w3c.dom.Element).getAttribute("slide_sensitivity") }
        assertEquals(listOf("", "NORMAL", "NORMAL", "NORMAL", "", ""), sensitivity)
        val targets = (0 until keys.length).associate { i ->
            val key = keys.item(i) as org.w3c.dom.Element
            val actions = key.getElementsByTagName("action")
            key.getAttribute("id").removePrefix("@id/") to (0 until actions.length).associate { j ->
                val action = actions.item(j) as org.w3c.dom.Element
                assertEquals("SWITCH_KEYBOARD", action.getAttribute("keycode"))
                action.getAttribute("type") to action.getAttribute("data")
            }
        }
        fun swipes(next: String, back: String) = mapOf("PRESS" to next, "SLIDE_RIGHT" to next, "SLIDE_LEFT" to back)
        assertEquals(swipes("alphabet", "tri_state_digit"), targets["kana"])
        assertEquals(swipes("tri_state_digit", "prime"), targets["a"])
        assertEquals(swipes("prime", "alphabet"), targets["one"])
        listOf("symbol", "two_state_a", "two_state_kana").forEach { assertEquals(setOf("PRESS"), targets[it]!!.keys) }
        // Done once: a key that has its swipes is left as it is.
        assertEquals(0, addModeKeySwipes(doc))
    }

    @Test
    fun `nameQuestionMarks keeps a key's question mark from the patcher`() {
        val doc = parseXml(
            """<softkeys><softkey data="?" id="@id/a"/><softkey data="~" layout="?attr/b"/></softkeys>""",
        )
        assertEquals(1, nameQuestionMarks(doc))
        val keys = doc.getElementsByTagName("softkey")
        fun value(i: Int, name: String) = (keys.item(i) as org.w3c.dom.Element).getAttribute(name)
        assertEquals("@string/panta_question_mark", value(0, "data"))
        assertEquals("~", value(1, "data"))
        assertEquals("?attr/b", value(1, "layout"))
        // Anything longer has no string to come from: the build stops instead of a key going wrong.
        assertTrue(runCatching { nameQuestionMarks(parseXml("""<softkey data="?!"/>""")) }.isFailure)
    }

    @Test
    fun `applyMozkeySettings registers activity and inserts entry after PixelBoard Advanced settings`() {
        val manifest = parseXml(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="dev.mozkey.panta.gboard">
                <application android:label="Panta" />
            </manifest>
            """.trimIndent(),
        )
        val settingsXml = """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory>
                    <com.google.android.libraries.inputmethod.settings.widget.HeaderPreference
                        android:key="gboard_patches_entry"
                        android:title="Advanced settings">
                        <intent android:action="android.intent.action.MAIN"
                            android:targetPackage="dev.mozkey.panta.gboard"
                            android:targetClass="com.akshaykadam.pixelboard.extension.settings.GboardPatchesSettingsActivity" />
                    </com.google.android.libraries.inputmethod.settings.widget.HeaderPreference>
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val settingsDoc = parseXml(settingsXml)
        val legacyDoc = parseXml(settingsXml)

        applyMozkeySettings(manifest, listOf(settingsDoc, legacyDoc))

        val activities = manifest.getElementsByTagName("activity")
        assertEquals(2, activities.length)
        val actEl = activities.item(0) as org.w3c.dom.Element
        val tutorial = activities.item(1) as org.w3c.dom.Element
        assertEquals(MOZKEY_TUTORIAL_ACTIVITY_CLASS, tutorial.getAttributeNS("http://schemas.android.com/apk/res/android", "name"))
        assertEquals(MOZKEY_SETTINGS_ACTIVITY_CLASS, actEl.getAttributeNS("http://schemas.android.com/apk/res/android", "name"))

        listOf(settingsDoc, legacyDoc).forEach { doc ->
            val headers = doc.getElementsByTagName("com.google.android.libraries.inputmethod.settings.widget.HeaderPreference")
            assertEquals(2, headers.length)
            val second = headers.item(1) as org.w3c.dom.Element
            assertEquals(MOZKEY_SETTINGS_ENTRY_KEY, second.getAttributeNS("http://schemas.android.com/apk/res/android", "key"))
            val intent = second.getElementsByTagName("intent").item(0) as org.w3c.dom.Element
            assertEquals("dev.mozkey.panta.gboard", intent.getAttributeNS("http://schemas.android.com/apk/res/android", "targetPackage"))
            assertEquals(MOZKEY_SETTINGS_ACTIVITY_CLASS, intent.getAttributeNS("http://schemas.android.com/apk/res/android", "targetClass"))
        }
    }

    @Test
    fun `applyGlassSettings registers its screen for this app only`() {
        val android = "http://schemas.android.com/apk/res/android"
        val manifest = parseXml("""<manifest xmlns:android="$android"><application /></manifest>""")

        applyGlassSettings(manifest)

        val activities = manifest.getElementsByTagName("activity")
        assertEquals(1, activities.length)
        val activity = activities.item(0) as org.w3c.dom.Element
        assertEquals("dev.mozkey.bridge.GlassActivity", activity.getAttributeNS(android, "name"))
        assertEquals("false", activity.getAttributeNS(android, "exported"))
    }

    @Test
    fun `glass themes have the letters the keyboard knows`() {
        val source = listOf("..", ".").map { java.io.File(it, "extensions/panta-extension/src/main/java/dev/mozkey/bridge/Glass.java") }
            .first { it.isFile }.readText()
        fun list(name: String) = Regex("""$name = \{([^}]*)}""").find(source)!!.groupValues[1].split(",").map { it.trim().trim('"') }
        assertEquals(list("LETTERS"), GLASS_THEMES.map { it.name })
        assertEquals(list("LETTER_INKS"), GLASS_THEMES.map { "0x%08X".format(it.ink) })
        assertEquals(list("ACCENTS"), GLASS_ACCENTS.map { it.name })
        // The app asks for "<letters>.binarypb" with the first accent, else "<letters>_<accent>.binarypb".
        assertEquals("navy", glassThemeName(GLASS_THEMES[2], GLASS_ACCENTS[0]))
        assertEquals("navy_red", glassThemeName(GLASS_THEMES[2], GLASS_ACCENTS[1]))
    }

    @Test
    fun `glass themes name style sheets that are written or are Gboard's`() {
        val gboards = setOf(
            "color_common", "color_label_black", "color_label_white", "color_expression_light",
            "color_expression_dark", "color_rules", "color_rules_border",
        )
        GLASS_THEMES.forEach { theme -> GLASS_ACCENTS.forEach { accent ->
            val names = Regex("style_sheet_([a-z_]+)\\.binarypb")
                .findAll(String(glassMetadata(theme, accent), Charsets.ISO_8859_1)).map { it.groupValues[1] }.toList()
            assertEquals(8, names.size)
            assertEquals(emptyList<String>(), names - gboards - setOf("glass_${theme.name}", "glass_${theme.name}_border",
                "glass_accent_${accent.name}_${if (theme.darkLetters) "light" else "dark"}"))
            // A rule for the keyboard's ground: colour 0, written as {3: {1: 0}}.
            val sheet = String(glassSheet(theme), Charsets.ISO_8859_1)
            assertEquals(true, sheet.contains(".keyboard-body-area"))
            assertEquals(true, sheet.contains("\u0010\u0001\u001a\u0002\u0008\u0000"))
        } }
    }

    @Test
    fun `applyFitSettings registers its screen and inserts the entry after theme`() {
        val android = "http://schemas.android.com/apk/res/android"
        val manifest = parseXml(
            """
            <manifest xmlns:android="$android" package="dev.mozkey.panta.gboard">
                <application android:label="Panta" />
            </manifest>
            """.trimIndent(),
        )
        val tag = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
        val keys = listOf("languages", "preferences", "theme", "correction")
        val docs = List(2) {
            parseXml(
                """<PreferenceScreen xmlns:android="$android"><androidx.preference.PreferenceCategory>""" +
                    keys.joinToString("") { "<$tag android:key=\"$it\" />" } +
                    "</androidx.preference.PreferenceCategory></PreferenceScreen>",
            )
        }

        applyFitSettings(manifest, docs)

        val activities = manifest.getElementsByTagName("activity")
        assertEquals(1, activities.length)
        val activity = activities.item(0) as org.w3c.dom.Element
        assertEquals("dev.mozkey.bridge.FitActivity", activity.getAttributeNS(android, "name"))
        assertEquals("false", activity.getAttributeNS(android, "exported"))
        docs.forEach { doc ->
            val entries = doc.getElementsByTagName(tag)
            val found = (0 until entries.length).map { (entries.item(it) as org.w3c.dom.Element).getAttributeNS(android, "key") }
            assertEquals(listOf("languages", "preferences", "theme", "panta_fit", "correction"), found)
            assertEquals(
                "dev.mozkey.bridge.FitSettingsFragment",
                (entries.item(3) as org.w3c.dom.Element).getAttributeNS(android, "fragment"),
            )
        }
    }

    @Test
    fun `registerScienceThemeInArrays appends spec to list array and spec+title to pair array`() {
        val arraysDoc = parseXml(
            """
            <resources>
                <string-array name="color_theme_list">
                    <item>assets:theme_package_metadata_color_red.binarypb</item>
                    <item>assets:theme_package_metadata_color_blue.binarypb</item>
                </string-array>
                <string-array name="color_theme_pairs">
                    <item>assets:theme_package_metadata_color_red.binarypb</item>
                    <item>@string/red_title</item>
                    <item>assets:theme_package_metadata_color_blue.binarypb</item>
                    <item>@string/blue_title</item>
                </string-array>
            </resources>
            """.trimIndent(),
        )
        val updated = registerScienceThemeInArrays(
            arraysDoc,
            mapOf("red_title" to "Red", "blue_title" to "Blue"),
        )
        assertEquals(2, updated)

        val arrays = arraysDoc.getElementsByTagName("string-array")
        val listItems = (arrays.item(0) as org.w3c.dom.Element).getElementsByTagName("item")
        assertEquals(2 + 5, listItems.length)
        assertEquals("@string/mozkey_theme_spec", listItems.item(2).textContent)
        assertEquals("@string/mozkey_theme_spec_ink", listItems.item(6).textContent)

        val pairItems = (arrays.item(1) as org.w3c.dom.Element).getElementsByTagName("item")
        assertEquals(4 + 2 * 5, pairItems.length)
        assertEquals("@string/mozkey_theme_spec", pairItems.item(4).textContent)
        assertEquals("@string/mozkey_theme_title", pairItems.item(5).textContent)
        assertEquals("@string/mozkey_theme_spec_light", pairItems.item(6).textContent)
        assertEquals("@string/mozkey_theme_title_light", pairItems.item(7).textContent)
    }

    @Test
    fun `rebrandLabelText rebrands PixelBoard variants cleanly`() {
        assertEquals("Panta Settings", rebrandLabelText("PixelBoard Settings"))
        assertEquals("Panta", rebrandLabelText("PixelBoard Mozkey"))
        assertNull(rebrandLabelText("日本語入力"))
        assertNotNull(rebrandLabelText("PixelBoard Spell Checker"))
        assertEquals(
            "<string name=\"x\">文字から文字へ指を滑らせる</string>",
            rebrandLabelText("<string name=\"x\">文字から文字へ指を滑らせる（日本語キーボードでは適用されません）</string>"),
        )
        assertNull(rebrandLabelText("入力中に語句を自動修正します（日本語キーボードでは適用されません）"))
    }
}
