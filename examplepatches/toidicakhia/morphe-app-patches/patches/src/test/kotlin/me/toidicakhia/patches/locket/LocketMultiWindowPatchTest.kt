// patches/src/test/kotlin/me/toidicakhia/patches/locket/LocketMultiWindowPatchTest.kt
package me.toidicakhia.patches.locket

import me.toidicakhia.patches.locket.fixes.applyMultiWindowToManifest
import me.toidicakhia.patches.locket.fixes.isValidMultiWindowOrientation
import me.toidicakhia.patches.locket.fixes.locketMultiWindowPatch
import me.toidicakhia.patches.locket.fixes.mergeMultiWindowConfigChanges
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketMultiWindowPatchTest {

    private fun parseXml(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    private fun activities(doc: Document, tag: String = "activity"): List<Element> =
        (0 until doc.getElementsByTagName(tag).length)
            .map { doc.getElementsByTagName(tag).item(it) as Element }

    @Test
    fun `unlocks MainActivity for multi-window and preserves existing configChanges`() {
        val manifest = parseXml(
            """<manifest package="com.locket.Locket">
                <application android:resizeableActivity="false">
                    <activity android:name="com.locket.app.MainActivity"
                        android:screenOrientation="portrait"
                        android:resizeableActivity="false"
                        android:maxAspectRatio="2.4"
                        android:minAspectRatio="0.5"
                        android:configChanges="keyboardHidden|uiMode"/>
                    <activity android:name=".ShareActivity" android:screenOrientation="portrait"/>
                </application>
            </manifest>""".trimIndent(),
        )

        assertTrue(applyMultiWindowToManifest(manifest, "unspecified"))

        val app = manifest.getElementsByTagName("application").item(0) as Element
        assertEquals("true", app.getAttribute("android:resizeableActivity"))

        val (main, share) = activities(manifest)
        assertEquals("true", main.getAttribute("android:resizeableActivity"))
        assertEquals("unspecified", main.getAttribute("android:screenOrientation"))
        assertEquals("", main.getAttribute("android:maxAspectRatio"))
        assertEquals("", main.getAttribute("android:minAspectRatio"))
        assertEquals(
            "keyboardHidden|uiMode|screenSize|smallestScreenSize|screenLayout|orientation",
            main.getAttribute("android:configChanges"),
        )
        // Picture-in-Picture stays untouched: this patch is split-screen/freeform only.
        assertEquals("", main.getAttribute("android:supportsPictureInPicture"))

        // Other activities become resizeable but keep their own orientation lock.
        assertEquals("true", share.getAttribute("android:resizeableActivity"))
        assertEquals("portrait", share.getAttribute("android:screenOrientation"))

        // Re-applying is idempotent: no duplicated configChanges flags.
        assertTrue(applyMultiWindowToManifest(manifest, "unspecified"))
        assertEquals(
            "keyboardHidden|uiMode|screenSize|smallestScreenSize|screenLayout|orientation",
            main.getAttribute("android:configChanges"),
        )
    }

    @Test
    fun `sensorPortrait keeps the portrait lock while still allowing split-screen`() {
        val manifest = parseXml(
            """<manifest><application>
                <activity android:name=".MainActivity" android:screenOrientation="portrait"/>
            </application></manifest>""",
        )

        assertTrue(applyMultiWindowToManifest(manifest, "sensorPortrait"))
        val main = activities(manifest).single()
        assertEquals("sensorPortrait", main.getAttribute("android:screenOrientation"))
        assertEquals(
            "screenSize|smallestScreenSize|screenLayout|orientation",
            main.getAttribute("android:configChanges"),
        )
    }

    @Test
    fun `activity-alias targeting MainActivity is unlocked too`() {
        val manifest = parseXml(
            """<manifest><application>
                <activity android:name=".OtherActivity"/>
                <activity-alias android:name=".MainAlias"
                    android:targetActivity="com.locket.app.MainActivity"
                    android:screenOrientation="locked"/>
            </application></manifest>""",
        )

        assertTrue(applyMultiWindowToManifest(manifest, "unspecified"))
        val alias = activities(manifest, "activity-alias").single()
        assertEquals("true", alias.getAttribute("android:resizeableActivity"))
        assertEquals("unspecified", alias.getAttribute("android:screenOrientation"))
    }

    @Test
    fun `returns false when there is no MainActivity and rejects bad orientations`() {
        val manifest = parseXml(
            """<manifest><application><activity android:name=".OtherActivity"/></application></manifest>""",
        )
        assertFalse(applyMultiWindowToManifest(manifest, "unspecified"))
        assertFailsWith<IllegalArgumentException> {
            applyMultiWindowToManifest(manifest, "landscape")
        }
    }

    @Test
    fun `mergeMultiWindowConfigChanges unions flags and deduplicates`() {
        assertEquals(
            "screenSize|smallestScreenSize|screenLayout|orientation",
            mergeMultiWindowConfigChanges(null),
        )
        assertEquals(
            "screenSize|smallestScreenSize|screenLayout|orientation",
            mergeMultiWindowConfigChanges(""),
        )
        assertEquals(
            "orientation|screenSize|smallestScreenSize|screenLayout",
            mergeMultiWindowConfigChanges(" orientation | screenSize "),
        )
    }

    @Test
    fun `patch metadata exposes the orientation option with a safe default`() {
        assertEquals("Allow multi-window mode", locketMultiWindowPatch.name)
        assertEquals(LocketCategories.SYSTEM, locketMultiWindowPatch.category)
        assertTrue(
            locketMultiWindowPatch.compatibility?.any { it.packageName == "com.locket.Locket" } == true,
            "Patch must target Locket",
        )
        @Suppress("UNCHECKED_CAST")
        val option = locketMultiWindowPatch.options["orientationMode"]
            as app.morphe.patcher.patch.Option<String>
        assertEquals("unspecified", option.default)
        assertTrue(isValidMultiWindowOrientation("sensorPortrait"))
        assertTrue(isValidMultiWindowOrientation(" unspecified "))
        assertFalse(isValidMultiWindowOrientation("landscape"))
        assertFalse(isValidMultiWindowOrientation(null))
        try {
            option.value = "sensorPortrait"
            assertEquals("sensorPortrait", option.value)
            assertFailsWith<app.morphe.patcher.patch.OptionException.ValueValidationException> {
                option.value = "landscape"
            }
        } finally {
            option.reset()
        }
    }
}
