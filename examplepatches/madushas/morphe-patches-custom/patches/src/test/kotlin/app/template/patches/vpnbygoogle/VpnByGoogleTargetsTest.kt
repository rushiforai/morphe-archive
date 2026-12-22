package app.template.patches.vpnbygoogle

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import app.template.patches.vpnbygoogle.debloat.WILDLIFE_DEBLOAT_COMPONENTS
import app.template.patches.vpnbygoogle.debloat.applyWildlifeDebloatManifest
import app.template.patches.vpnbygoogle.debloat.wildlifeDebloatPatch
import app.template.patches.vpnbygoogle.trackers.applyWildlifeTelemetryManifest
import app.template.patches.vpnbygoogle.trackers.wildlifeDisableTrackersPatch
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class VpnByGoogleTargetsTest {
    private fun parse(xml: String): Document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(ByteArrayInputStream(xml.toByteArray()))

    private fun elementByTagName(document: Document, tag: String, name: String): Element =
        (0 until document.getElementsByTagName(tag).length)
            .map { document.getElementsByTagName(tag).item(it) as Element }
            .first { it.getAttribute("android:name") == name }

    @Test
    fun `VPN by Google compatibility targets the Google-signed APKM`() {
        assertEquals("VPN by Google", WILDLIFE_COMPATIBILITY.name)
        assertEquals("com.google.android.apps.privacy.wildlife", WILDLIFE_COMPATIBILITY.packageName)
        val target = WILDLIFE_COMPATIBILITY.targets.single()
        assertEquals("2026.12.12.1042813214.0-release", target.version)
        assertEquals(133474, target.versionCodes.orEmpty().values.single())
        assertEquals(34, target.minSdk)
        assertEquals(
            setOf("ed0a72103a549f7a43003abd793463ed2053a617b5bfcd77030ce7805c0fd239"),
            WILDLIFE_COMPATIBILITY.signatures,
        )
    }

    @Test
    fun `VPN patches are registered with expected defaults`() {
        assertEquals("Disable trackers", wildlifeDisableTrackersPatch.name)
        assertEquals(true, wildlifeDisableTrackersPatch.default)
        assertEquals("Debloat manifest", wildlifeDebloatPatch.name)
        assertEquals(true, wildlifeDebloatPatch.default)
        assertEquals("Morphe settings", wildlifeMorpheSettingsPatch.name)
        assertEquals(true, wildlifeMorpheSettingsPatch.default)
        assertEquals("Non-Google device compatibility", wildlifeCompatibilityPatch.name)
        assertEquals(true, wildlifeCompatibilityPatch.default)
        assertEquals("Allow client eligibility UI bypass", wildlifeEligibilityUiPatch.name)
        assertEquals(false, wildlifeEligibilityUiPatch.default)
        assertEquals("Google Sign-In support", wildlifeGoogleSignInPatch.name)
        assertEquals(true, wildlifeGoogleSignInPatch.default)
        assertNotNull(wildlifeDisableTrackersPatch)
    }

    @Test
    fun `VPN settings manifest adds activity, provider and launcher alias once`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.apps.privacy.wildlife">
                <uses-feature android:name="com.google.android.feature.PIXEL_2022_EXPERIENCE" android:required="true" />
                <application>
                    <activity android:name="com.google.android.apps.privacy.wildlife.settings.settingsui.compose.MainSettingsComposeActivity" android:exported="true" />
                </application>
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyWildlifeSettingsManifest(document)
        applyWildlifeSettingsManifest(document)
        val feature = document.getElementsByTagName("uses-feature").item(0) as Element
        assertEquals("false", feature.getAttribute("android:required"))
        assertEquals(1, document.getElementsByTagName("provider").length)
        assertEquals(1, document.getElementsByTagName("activity-alias").length)
        assertNotNull(elementByTagName(document, "activity", "app.template.extension.phaseai.wildlife.WildlifeSettingsActivity"))
        val alias = document.getElementsByTagName("activity-alias").item(0) as Element
        assertEquals("com.google.android.apps.privacy.wildlife.settings.settingsui.compose.MainSettingsComposeActivity", alias.getAttribute("android:targetActivity"))
        assertEquals("true", alias.getAttribute("android:exported"))
    }

    @Test
    fun `VPN settings manifest fails closed when the settings target is missing`() {
        val document = parse("""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.apps.privacy.wildlife"><application /></manifest>""")
        assertThrows(PatchException::class.java) { applyWildlifeSettingsManifest(document) }
    }

    @Test
    fun `VPN telemetry manifest disables Lifeboat and HTTP telemetry idempotently`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.apps.privacy.wildlife">
                <application>
                    <receiver android:name="com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver" android:exported="true" />
                    <service android:name="android.net.http.MetaDataHolder" android:enabled="true" android:exported="false">
                        <meta-data android:name="android.net.http.EnableTelemetry" android:value="true" />
                    </service>
                </application>
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyWildlifeTelemetryManifest(document)
        applyWildlifeTelemetryManifest(document)
        val receiver = elementByTagName(document, "receiver", "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver")
        assertEquals("false", receiver.getAttribute("android:enabled"))
        assertEquals("false", receiver.getAttribute("android:exported"))
        val metaDataHolder = elementByTagName(document, "service", "android.net.http.MetaDataHolder")
        assertEquals("false", metaDataHolder.getAttribute("android:enabled"))
        val metaData = elementByTagName(document, "meta-data", "android.net.http.EnableTelemetry")
        assertEquals("false", metaData.getAttribute("android:value"))
    }

    @Test
    fun `VPN debloat manifest disables preview and diagnostic components idempotently`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.apps.privacy.wildlife">
                <application>
                    <activity android:name="androidx.compose.ui.tooling.PreviewActivity" android:exported="true" />
                    <activity android:name="com.google.android.apps.privacy.wildlife.settings.settingsui.compose.FlagsSettingsComposeActivity" />
                    <receiver android:name="com.google.android.libraries.appdoctor.AppDoctorReceiver" android:exported="true" />
                    <receiver android:name="androidx.work.impl.diagnostics.DiagnosticsReceiver" android:exported="true" />
                    <receiver android:name="androidx.remotecallback.ProviderRelayReceiver" />
                    <service android:name="com.google.android.apps.privacy.wildlife.vpn.service.WildlifeVpnManagerService" />
                </application>
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyWildlifeDebloatManifest(document)
        applyWildlifeDebloatManifest(document)
        for (name in WILDLIFE_DEBLOAT_COMPONENTS) {
            val element = (0 until document.getElementsByTagName("*").length)
                .map { document.getElementsByTagName("*").item(it) as Element }
                .first { it.getAttribute("android:name") == name }
            assertEquals("false", element.getAttribute("android:enabled"))
        }
        val vpnService = elementByTagName(document, "service", "com.google.android.apps.privacy.wildlife.vpn.service.WildlifeVpnManagerService")
        assertEquals("", vpnService.getAttribute("android:enabled"))
        assertTrue(WILDLIFE_DEBLOAT_COMPONENTS.contains("com.google.android.apps.privacy.wildlife.settings.settingsui.compose.FlagsSettingsComposeActivity"))
        assertTrue(WILDLIFE_DEBLOAT_COMPONENTS.size >= 5)
    }

    @Test
    fun `VPN Google Sign-In support patch is registered default on`() {
        assertEquals("Google Sign-In support", wildlifeGoogleSignInPatch.name)
        assertEquals(true, wildlifeGoogleSignInPatch.default)
        assertTrue(wildlifeGoogleSignInPatch.dependencies.isNotEmpty())
    }
}
