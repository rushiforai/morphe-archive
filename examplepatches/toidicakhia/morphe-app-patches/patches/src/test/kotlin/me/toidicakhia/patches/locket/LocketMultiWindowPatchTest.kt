// patches/src/test/kotlin/me/toidicakhia/patches/locket/LocketMultiWindowPatchTest.kt
package me.toidicakhia.patches.locket

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import me.toidicakhia.patches.locket.fixes.applyMultiWindowToManifest
import me.toidicakhia.patches.locket.fixes.isValidMultiWindowOrientation
import me.toidicakhia.patches.locket.fixes.locketMultiWindowPatch
import me.toidicakhia.patches.locket.fixes.mergeMultiWindowConfigChanges
import org.w3c.dom.Document
import org.w3c.dom.Element

class LocketMultiWindowPatchTest {

    private fun parseXml(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    private fun activities(doc: Document, tag: String = "activity"): List<Element> =
        (0 until doc.getElementsByTagName(tag).length)
            .map { doc.getElementsByTagName(tag).item(it) as Element }

    @Test
    fun `configures MainActivity for multi-window while keeping portrait and preserving existing configChanges`() {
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
            </manifest>
            """.trimIndent(),
        )

        assertTrue(applyMultiWindowToManifest(manifest, "portrait"))

        val app = manifest.getElementsByTagName("application").item(0) as Element
        assertEquals("true", app.getAttribute("android:resizeableActivity"))

        val (main, share) = activities(manifest)
        assertEquals("true", main.getAttribute("android:resizeableActivity"))
        assertEquals("portrait", main.getAttribute("android:screenOrientation"))
        assertEquals("", main.getAttribute("android:maxAspectRatio"))
        assertEquals("", main.getAttribute("android:minAspectRatio"))
        assertEquals("keyboardHidden|uiMode|screenSize|smallestScreenSize|screenLayout|orientation|density|fontScale",
            main.getAttribute("android:configChanges"))
        // Picture-in-Picture stays untouched: this patch is split-screen/freeform only.
        assertEquals("", main.getAttribute("android:supportsPictureInPicture"))

        // Other activities become resizeable but keep their own orientation lock.
        assertEquals("true", share.getAttribute("android:resizeableActivity"))
        assertEquals("portrait", share.getAttribute("android:screenOrientation"))

        // Re-applying is idempotent: no duplicated configChanges flags.
        assertTrue(applyMultiWindowToManifest(manifest, "portrait"))
        assertEquals("keyboardHidden|uiMode|screenSize|smallestScreenSize|screenLayout|orientation|density|fontScale",
            main.getAttribute("android:configChanges"))
    }

    @Test
    fun `supports all three orientation modes portrait sensorPortrait and unspecified`() {
        for (mode in listOf("portrait", "sensorPortrait", "unspecified")) {
            val manifest = parseXml(
                """<manifest><application>
                    <activity android:name=".MainActivity" android:screenOrientation="portrait"/>
                </application></manifest>""",
            )

            assertTrue(applyMultiWindowToManifest(manifest, mode))
            val main = activities(manifest).single()
            assertEquals(mode, main.getAttribute("android:screenOrientation"))
            assertEquals("true", main.getAttribute("android:resizeableActivity"))
            assertEquals("screenSize|smallestScreenSize|screenLayout|orientation|density|fontScale",
                main.getAttribute("android:configChanges"))
        }
    }

    @Test
    fun `trims padded orientation passed to applyMultiWindowToManifest`() {
        val manifest = parseXml(
            """<manifest><application>
                <activity android:name=".MainActivity" android:screenOrientation="locked"/>
            </application></manifest>""",
        )

        assertTrue(applyMultiWindowToManifest(manifest, " portrait "))
        val main = activities(manifest).single()
        assertEquals("portrait", main.getAttribute("android:screenOrientation"))
        assertEquals("true", main.getAttribute("android:resizeableActivity"))
    }

    @Test
    fun `activity-alias targeting MainActivity only gets resizeableActivity and not activity-only attributes`() {
        val manifest = parseXml(
            """<manifest><application>
                <activity android:name="com.locket.app.MainActivity" android:screenOrientation="locked"/>
                <activity-alias android:name=".MainAlias"
                    android:targetActivity="com.locket.app.MainActivity"
                    android:screenOrientation="locked"
                    android:maxAspectRatio="2.4"
                    android:minAspectRatio="0.5"
                    android:configChanges="uiMode"/>
            </application></manifest>""",
        )

        assertTrue(applyMultiWindowToManifest(manifest, "portrait"))
        val main = activities(manifest).single()
        assertEquals("true", main.getAttribute("android:resizeableActivity"))
        assertEquals("portrait", main.getAttribute("android:screenOrientation"))
        assertEquals("screenSize|smallestScreenSize|screenLayout|orientation|density|fontScale",
            main.getAttribute("android:configChanges"))

        val alias = activities(manifest, "activity-alias").single()
        assertEquals("true", alias.getAttribute("android:resizeableActivity"))
        assertEquals("locked", alias.getAttribute("android:screenOrientation"))
        assertEquals("2.4", alias.getAttribute("android:maxAspectRatio"))
        assertEquals("0.5", alias.getAttribute("android:minAspectRatio"))
        assertEquals("uiMode", alias.getAttribute("android:configChanges"))

        val aliasOnlyManifest = parseXml(
            """<manifest><application>
                <activity android:name=".OtherActivity"/>
                <activity-alias android:name=".MainAlias"
                    android:targetActivity="com.locket.app.MainActivity"/>
            </application></manifest>""",
        )
        assertFalse(applyMultiWindowToManifest(aliasOnlyManifest, "portrait"))
    }

    @Test
    fun `returns false when there is no MainActivity and rejects bad orientations`() {
        val manifest = parseXml(
            """<manifest><application><activity android:name=".OtherActivity"/></application></manifest>""",
        )
        assertFalse(applyMultiWindowToManifest(manifest, "portrait"))
        assertFailsWith<IllegalArgumentException> {
            applyMultiWindowToManifest(manifest, "landscape")
        }
    }

    @Test
    fun `mergeMultiWindowConfigChanges unions flags including density and fontScale and deduplicates`() {
        assertEquals("screenSize|smallestScreenSize|screenLayout|orientation|density|fontScale",
            mergeMultiWindowConfigChanges(null))
        assertEquals("screenSize|smallestScreenSize|screenLayout|orientation|density|fontScale",
            mergeMultiWindowConfigChanges(""))
        assertEquals("orientation|screenSize|density|smallestScreenSize|screenLayout|fontScale",
            mergeMultiWindowConfigChanges(" orientation | screenSize | density "))
    }

    @Test
    fun `patch metadata exposes the orientation option with portrait default and all three valid modes`() {
        assertEquals("Allow multi-window mode", locketMultiWindowPatch.name)
        assertEquals(LocketCategories.SYSTEM, locketMultiWindowPatch.category)
        assertTrue(
            locketMultiWindowPatch.compatibility?.any { it.packageName == "com.locket.Locket" } == true,
            "Patch must target Locket",
        )
        @Suppress("UNCHECKED_CAST")
        val option = locketMultiWindowPatch.options["orientationMode"]
            as app.morphe.patcher.patch.Option<String>
        assertEquals("portrait", option.default)
        assertEquals(
            mapOf(
                "Keep portrait (Recommended)" to "portrait",
                "Sensor portrait (allows upside-down)" to "sensorPortrait",
                "Follow system Auto-Rotate (landscape)" to "unspecified",
            ),
            option.values,
        )
        assertTrue(isValidMultiWindowOrientation("portrait"))
        assertTrue(isValidMultiWindowOrientation(" portrait "))
        assertTrue(isValidMultiWindowOrientation("sensorPortrait"))
        assertTrue(isValidMultiWindowOrientation(" unspecified "))
        assertFalse(isValidMultiWindowOrientation("landscape"))
        assertFalse(isValidMultiWindowOrientation(null))
        try {
            for (mode in listOf("portrait", "sensorPortrait", "unspecified")) {
                option.value = mode
                assertEquals(mode, option.value)
            }
            assertFailsWith<app.morphe.patcher.patch.OptionException.ValueValidationException> {
                option.value = "landscape"
            }
        } finally {
            option.reset()
        }
    }
}
