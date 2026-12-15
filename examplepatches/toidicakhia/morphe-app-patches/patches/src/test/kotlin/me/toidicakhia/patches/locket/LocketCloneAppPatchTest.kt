package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import me.toidicakhia.patches.locket.fixes.cloneLocketManifest
import me.toidicakhia.patches.locket.fixes.locketCloneAppPatch
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class LocketCloneAppPatchTest {
    @Test
    @Suppress("UNCHECKED_CAST")
    fun `cloning is opt-in and requires a distinct package and literal app name`() {
        val patch = locketCloneAppPatch
        assertFalse(patch.default)
        assertEquals("com.locket.Locket", patch.compatibility?.single()?.packageName)
        val id = patch.options["packageName"] as Option<String>
        val label = patch.options["appName"] as Option<String>
        assertEquals("com.locket.Locket.morphe", id.default)
        assertEquals("Locket Clone", label.default)
        try {
            id.value = "org.example.Work_2"
            label.value = "Locket Công việc"
            for (invalid in listOf("com.locket.Locket", "single", "com..app", "com.2", "bad.id!", "a." + "x".repeat(222))) {
                assertFailsWith<OptionException.ValueValidationException> { id.value = invalid }
            }
            for (invalid in listOf(" ", "@string/app_name", "?attr/name", "a\nb")) {
                assertFailsWith<OptionException.ValueValidationException> { label.value = invalid }
            }
        } finally {
            id.reset()
            label.reset()
        }
    }

    @Test
    fun `isolates providers and icons without changing real classes or external links`() {
        val original = "com.locket.Locket"
        val permission = "DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        val authorities = listOf("androidx-startup", "photos", "cropper.fileprovider")
        val xml = """
            <manifest package="$original">
                <permission android:name="$original.$permission" android:protectionLevel="signature"/>
                <uses-permission android:name="$original.$permission"/>
                <uses-permission android:name="android.permission.CAMERA"/>
                <application android:label="@string/app_name">
                    ${authorities.joinToString("") { """<provider android:authorities="$original.$it"/>""" }}
                    <activity-alias android:name="$original.MainActivity" android:targetActivity="com.locket.app.MainActivity"/>
                    <activity-alias android:name="$original.MainActivityDefault" android:enabled="false"/>
                    <activity-alias android:name="$original.MainActivityFlatBlue" android:enabled="false"/>
                    <activity-alias android:name="$original.AppEntry"/>
                    <receiver android:name="$original.Widget"/>
                    <activity android:name="com.locket.app.MainActivity"><intent-filter>
                        <data android:scheme="$original" android:host="spotify-login-callback"/>
                    </intent-filter></activity>
                </application>
            </manifest>
        """.trimIndent()
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        fun attr(tag: String, key: String, index: Int = 0) =
            (doc.getElementsByTagName(tag).item(index) as Element).getAttribute("android:$key")

        cloneLocketManifest(doc, "org.example.work", "Work & Life")
        assertEquals("org.example.work", doc.documentElement.getAttribute("package"))
        assertEquals("Work & Life", attr("application", "label"))
        authorities.forEachIndexed { i, suffix -> assertEquals("org.example.work.$suffix", attr("provider", "authorities", i)) }
        assertEquals("org.example.work.$permission", attr("permission", "name"))
        assertEquals("signature", attr("permission", "protectionLevel"))
        assertEquals("org.example.work.$permission", attr("uses-permission", "name"))
        assertEquals("android.permission.CAMERA", attr("uses-permission", "name", 1))
        for (i in 0..2) assertEquals("Work & Life", attr("activity-alias", "label", i))
        assertEquals("$original.MainActivity", attr("activity-alias", "name"))
        assertEquals("com.locket.app.MainActivity", attr("activity-alias", "targetActivity"))
        assertEquals("org.example.work.MainActivityDefault", attr("activity-alias", "name", 1))
        assertEquals("org.example.work.MainActivityFlatBlue", attr("activity-alias", "name", 2))
        assertEquals("false", attr("activity-alias", "enabled", 2))
        assertEquals("$original.AppEntry", attr("activity-alias", "name", 3))
        assertEquals("$original.Widget", attr("receiver", "name"))
        assertEquals(original, attr("data", "scheme"))
    }
}
