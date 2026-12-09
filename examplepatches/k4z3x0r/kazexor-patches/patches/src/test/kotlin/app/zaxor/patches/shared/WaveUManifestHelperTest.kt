// patches/src/test/kotlin/app/zaxor/patches/shared/WaveUManifestHelperTest.kt
package app.zaxor.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WaveUManifestHelperTest {

    private fun parseXml(xml: String): Document {
        val dbf = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = false }
        return dbf.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
    }

    private fun countSchemeFilters(doc: Document, scheme: String): Int {
        var count = 0
        val dataNodes = doc.getElementsByTagName("data")
        for (i in 0 until dataNodes.length) {
            val el = dataNodes.item(i) as Element
            if (el.getAttribute("android:scheme") == scheme && el.getAttribute("android:host") == "settings") {
                count++
            }
        }
        return count
    }

    @Test
    fun `attaches single non-browsable filter to direct launcher activity and registers unexported hub`() {
        val doc = parseXml(
            """
            <manifest package="com.example.direct">
              <application>
                <activity android:name=".MainActivity" android:exported="true">
                  <intent-filter>
                    <action android:name="android.intent.action.MAIN" />
                    <category android:name="android.intent.category.LAUNCHER" />
                  </intent-filter>
                </activity>
                <activity android:name=".OtherActivity" android:exported="false" />
              </application>
            </manifest>
            """.trimIndent(),
        )

        attachVerifiedSettingsHubManifest(doc, "zaxor-direct", "app.zaxor.extension.DirectSettingsActivity")
        // Verify idempotency on second invocation
        attachVerifiedSettingsHubManifest(doc, "zaxor-direct", "app.zaxor.extension.DirectSettingsActivity")

        assertEquals(1, countSchemeFilters(doc, "zaxor-direct"))

        val categories = doc.getElementsByTagName("category")
        for (i in 0 until categories.length) {
            val name = (categories.item(i) as Element).getAttribute("android:name")
            assertFalse(name.contains("BROWSABLE"), "Deep link must never expose CATEGORY_BROWSABLE")
        }

        val acts = doc.getElementsByTagName("activity")
        var settingsEl: Element? = null
        for (i in 0 until acts.length) {
            val el = acts.item(i) as Element
            if (el.getAttribute("android:name") == "app.zaxor.extension.DirectSettingsActivity") {
                settingsEl = el
            }
        }
        assertTrue(settingsEl != null, "Settings activity must be registered")
        assertEquals("false", settingsEl.getAttribute("android:exported"))
    }

    @Test
    fun `attaches filter onto enabled activity-alias without mutating unexported target activity`() {
        val doc = parseXml(
            """
            <manifest package="com.duolingo">
              <application>
                <activity android:name="com.duolingo.app.LoginActivity" />
                <activity-alias
                    android:name="com.duolingo.app.StreakIconAlias"
                    android:enabled="false"
                    android:exported="true"
                    android:targetActivity="com.duolingo.app.LoginActivity">
                  <intent-filter>
                    <action android:name="android.intent.action.MAIN" />
                    <category android:name="android.intent.category.LAUNCHER" />
                  </intent-filter>
                </activity-alias>
                <activity-alias
                    android:name="com.duolingo.app.DefaultLauncherAlias"
                    android:enabled="true"
                    android:exported="true"
                    android:targetActivity="com.duolingo.app.LoginActivity">
                  <intent-filter>
                    <action android:name="android.intent.action.MAIN" />
                    <category android:name="android.intent.category.LAUNCHER" />
                  </intent-filter>
                </activity-alias>
              </application>
            </manifest>
            """.trimIndent(),
        )

        attachVerifiedSettingsHubManifest(doc, "zaxor-duolingo", "app.zaxor.extension.duolingo.DuolingoSettingsActivity")

        assertEquals(1, countSchemeFilters(doc, "zaxor-duolingo"))

        // Target <activity> must remain untouched (no new intent-filter and no widened android:exported)
        val loginAct = doc.getElementsByTagName("activity").item(0) as Element
        assertEquals(0, loginAct.getElementsByTagName("intent-filter").length)
        assertFalse(loginAct.hasAttribute("android:exported"))

        // Enabled launcher <activity-alias> receives the deep link and retains explicit android:exported
        val aliases = doc.getElementsByTagName("activity-alias")
        val disabledAlias = aliases.item(0) as Element
        val enabledAlias = aliases.item(1) as Element
        assertEquals(1, disabledAlias.getElementsByTagName("intent-filter").length)
        assertEquals(2, enabledAlias.getElementsByTagName("intent-filter").length)
        assertEquals("true", enabledAlias.getAttribute("android:exported"))
    }

    @Test
    fun `sets explicit android exported false when launcher omits exported attribute`() {
        val doc = parseXml(
            """
            <manifest package="com.example.legacy">
              <application>
                <activity android:name=".LegacyMain">
                  <intent-filter>
                    <action android:name="android.intent.action.MAIN" />
                    <category android:name="android.intent.category.LEANBACK_LAUNCHER" />
                  </intent-filter>
                </activity>
              </application>
            </manifest>
            """.trimIndent(),
        )

        attachVerifiedSettingsHubManifest(doc, "zaxor-legacy", "app.zaxor.extension.LegacySettingsActivity")

        val mainAct = doc.getElementsByTagName("activity").item(0) as Element
        assertEquals("false", mainAct.getAttribute("android:exported"))
        assertEquals(1, countSchemeFilters(doc, "zaxor-legacy"))
    }
}
