package app.template.patches.bing.trackers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.template.patches.shared.Constants.BING_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class BingTargetsTest {
    @Test
    fun `compatibility targets the analyzed Bing build`() {
        assertEquals("com.microsoft.bing", BING_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, BING_COMPATIBILITY.apkFileType)
        val target = BING_COMPATIBILITY.targets.first { it.version == "34.7.441218006" }
        assertEquals(2, BING_COMPATIBILITY.targets.size)
        assertEquals("34.7.441218006", target.version)
        assertEquals(30, target.minSdk)
        assertEquals(
            441218006,
            target.versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertTrue(BING_COMPATIBILITY.signatures.orEmpty().isNotEmpty())
    }

    @Test
    fun `Microsoft telemetry sink keeps its exact descriptor`() {
        assertFingerprint(
            microsoftTelemetrySink,
            "Lcom/microsoft/applications/telemetry/core/Logger;",
            "sendRecord",
            "V",
            listOf(
                "Lcom/microsoft/applications/telemetry/datamodels/Record;",
                "Lcom/microsoft/applications/telemetry/EventPriority;",
            ),
        )
    }

    @Test
    fun `Adjust initialization event and sharing sinks are covered`() {
        assertFingerprint(
            adjustInitialization,
            "Lcom/adjust/sdk/Adjust;",
            "initSdk",
            "V",
            listOf("Lcom/adjust/sdk/AdjustConfig;"),
        )
        assertFingerprint(
            adjustEventSink,
            "Lcom/adjust/sdk/Adjust;",
            "trackEvent",
            "V",
            listOf("Lcom/adjust/sdk/AdjustEvent;"),
        )
        assertFingerprint(
            adjustThirdPartySharingSink,
            "Lcom/adjust/sdk/Adjust;",
            "trackThirdPartySharing",
            "V",
            listOf("Lcom/adjust/sdk/AdjustThirdPartySharing;"),
        )
    }

    @Test
    fun `manifest privacy transform is idempotent and removes advertising permission`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="com.google.android.gms.permission.AD_ID" />
                <application>
                    <receiver android:name="com.adjust.sdk.AdjustReferrerReceiver" />
                    <meta-data android:name="firebase_analytics_collection_deactivated" android:value="false" />
                    <meta-data android:name="firebase_analytics_collection_deactivated" android:value="false" />
                    <meta-data android:name="firebase_crashlytics_collection_enabled" android:value="true" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyBingManifestPrivacy(document)
        applyBingManifestPrivacy(document)

        val metadata = document.getElementsByTagName("meta-data")
        val deactivated = (0 until metadata.length)
            .map { metadata.item(it) as Element }
            .filter { it.getAttribute("android:name") == "firebase_analytics_collection_deactivated" }
        assertEquals(1, deactivated.size)
        assertEquals("true", deactivated.single().getAttribute("android:value"))

        val crashlytics = (0 until metadata.length)
            .map { metadata.item(it) as Element }
            .filter { it.getAttribute("android:name") == "firebase_crashlytics_collection_enabled" }
        assertEquals(1, crashlytics.size)
        assertEquals("false", crashlytics.single().getAttribute("android:value"))
        assertEquals(0, document.getElementsByTagName("uses-permission").length)
        assertEquals(
            "false",
            (document.getElementsByTagName("receiver").item(0) as Element)
                .getAttribute("android:enabled"),
        )
    }

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        definingClass: String,
        name: String,
        returnType: String,
        parameters: List<String>,
    ) {
        val description = fingerprint.toString()
        assertTrue(description.contains(definingClass))
        assertTrue(description.contains(name))
        assertTrue(description.contains(returnType))
        parameters.forEach { assertTrue(description.contains(it)) }
    }
}
