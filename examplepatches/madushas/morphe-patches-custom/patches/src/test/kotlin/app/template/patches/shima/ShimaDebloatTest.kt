package app.template.patches.shima

import app.template.patches.shima.debloat.applyShimaDebloatManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Debloat anchors for Shima+ 0.7.0: dead legacy permissions are removed only
 * when their maxSdkVersion is below the supported minimum, and inert background
 * components are disabled rather than deleted.
 */
class ShimaDebloatTest {

    private fun manifest(body: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
            ByteArrayInputStream(
                """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    $body
                </manifest>
                """.trimIndent().toByteArray(),
            ),
        )

    private fun Document.names(tag: String): List<String> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it).attributes.getNamedItem("android:name").nodeValue }
    }

    @Test
    fun `removes dead legacy permissions and disables inert components`() {
        val document = manifest(
            """
            <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
            <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
            <uses-permission android:name="android.permission.BLUETOOTH" android:maxSdkVersion="30" />
            <uses-permission android:name="android.permission.INTERNET" />
            <uses-permission android:name="android.permission.CAMERA" />
            <application>
                <service android:name="com.google.android.datatransport.runtime.backends.TransportBackendDiscovery" />
                <service android:name="com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService" />
                <receiver android:name="com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver" />
                <receiver android:name="androidx.profileinstaller.ProfileInstallReceiver" android:exported="true" />
                <service android:name="com.piyush.island.reliability.KeepAliveService" />
            </application>
            """,
        )

        val result = applyShimaDebloatManifest(document, minSdk = 32)

        assertEquals(
            listOf(
                "android.permission.BLUETOOTH",
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE",
            ),
            result.removedPermissions,
        )
        assertEquals(4, result.disabledComponents.size)
        assertTrue(document.names("uses-permission").contains("android.permission.INTERNET"))
        assertTrue(document.names("uses-permission").contains("android.permission.CAMERA"))
        assertTrue(document.names("service").contains("com.piyush.island.reliability.KeepAliveService"))
        val profileReceiver = document.getElementsByTagName("receiver").let { nodes ->
            (0 until nodes.length).map { nodes.item(it) }
                .first { it.attributes.getNamedItem("android:name").nodeValue.endsWith("ProfileInstallReceiver") }
        }
        assertEquals("false", profileReceiver.attributes.getNamedItem("android:enabled").nodeValue)
    }

    @Test
    fun `keeps a legacy permission when it is not capped below the supported sdk`() {
        val document = manifest(
            """
            <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
            <application />
            """,
        )

        val result = applyShimaDebloatManifest(document, minSdk = 32)

        assertTrue(result.removedPermissions.isEmpty())
        assertTrue(document.names("uses-permission").contains("android.permission.WRITE_EXTERNAL_STORAGE"))
    }

    @Test
    fun `nothing is removed when the cap is not below the supported sdk`() {
        val document = manifest(
            """
            <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
            <uses-permission android:name="android.permission.BLUETOOTH" android:maxSdkVersion="30" />
            <application />
            """,
        )

        val result = applyShimaDebloatManifest(document, minSdk = 28)

        assertTrue(result.removedPermissions.isEmpty())
        assertTrue(result.disabledComponents.isEmpty())
        assertFalse(document.names("uses-permission").isEmpty())
    }
}
