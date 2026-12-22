package app.template.patches.copilot

import app.template.patches.copilot.login.copilotGoogleSignInPatch

import app.morphe.patcher.patch.PatchException
import app.template.patches.copilot.debloat.COPILOT_DEBLOAT_COMPONENTS
import app.template.patches.copilot.debloat.applyCopilotDebloatManifest
import app.template.patches.copilot.debloat.copilotDebloatPatch
import app.template.patches.copilot.debug.applyCopilotDeveloperSettingsManifest
import app.template.patches.copilot.debug.copilotDeveloperSettingsPatch
import app.template.patches.copilot.login.COPILOT_ORIGINAL_SHA1_B64
import app.template.patches.copilot.login.copilotFixMicrosoftLoginPatch
import app.template.patches.copilot.privacy.COPILOT_AD_PERMISSIONS
import app.template.patches.copilot.security.copilotBypassCodeTransparencyPatch
import app.template.patches.shared.Constants.COPILOT_ORIGINAL_CERT_B64
import app.template.patches.copilot.settings.applyCopilotSettingsManifest
import app.template.patches.copilot.trackers.applyCopilotTelemetryManifest
import app.template.patches.copilot.trackers.copilotDisableTrackersPatch
import app.template.patches.vpnbygoogle.applyWildlifeSettingsManifest
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class CopilotPrivacyTests {
    private fun parse(xml: String): Document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(ByteArrayInputStream(xml.toByteArray()))

    private fun names(document: Document, tag: String): Set<String> =
        (0 until document.getElementsByTagName(tag).length)
            .map { (document.getElementsByTagName(tag).item(it) as Element).getAttribute("android:name") }
            .toSet()

    private fun elementByTagName(document: Document, tag: String, name: String): Element =
        (0 until document.getElementsByTagName(tag).length)
            .map { document.getElementsByTagName(tag).item(it) as Element }
            .first { it.getAttribute("android:name") == name }

    @Test
    fun `new Copilot patches are registered with expected defaults`() {
        assertEquals("Disable trackers", copilotDisableTrackersPatch.name)
        assertEquals(true, copilotDisableTrackersPatch.default)
        assertEquals("Debloat manifest", copilotDebloatPatch.name)
        assertEquals(true, copilotDebloatPatch.default)
        assertEquals("Show hidden developer settings", copilotDeveloperSettingsPatch.name)
        assertEquals(false, copilotDeveloperSettingsPatch.default)
        assertEquals("Bypass code transparency check", copilotBypassCodeTransparencyPatch.name)
        assertEquals(true, copilotBypassCodeTransparencyPatch.default)
        assertEquals("Fix Microsoft account sign-in", copilotFixMicrosoftLoginPatch.name)
        assertEquals(true, copilotFixMicrosoftLoginPatch.default)
        assertEquals("Rk/ofRcGCDjlkwDBRy1r7wdFk6g=", COPILOT_ORIGINAL_SHA1_B64)
        val cert = java.util.Base64.getDecoder().decode(COPILOT_ORIGINAL_CERT_B64)
        assertEquals(
            "1fb4de760f40f30e66d308518a1bd9d14ef1411bffa9d6762876b602661d54ed",
            java.security.MessageDigest.getInstance("SHA-256").digest(cert).joinToString("") { "%02x".format(it) },
        )
    }

    @Test
    fun `Copilot ad permission cleanup includes Singular preinstall permission`() {
        assertTrue("com.singular.preinstall.READ_PERMISSION_SINGULAR" in COPILOT_AD_PERMISSIONS)
        assertTrue("com.google.android.gms.permission.AD_ID" in COPILOT_AD_PERMISSIONS)
        assertTrue("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE" in COPILOT_AD_PERMISSIONS)
    }

    @Test
    fun `Copilot telemetry manifest disables components and writes opt-outs idempotently`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.microsoft.office.officehubrow">
                <application>
                    <receiver android:name="com.microsoft.office.officemobile.LensSDK.startercards.ContextualNotificationTelemetryReceiver" />
                    <receiver android:name="com.microsoft.designer.core.editor.publish.PublishTelemetryBroadcastReceiver" />
                    <meta-data android:name="firebase_analytics_collection_enabled" android:value="true" />
                    <meta-data android:name="com.microsoft.applications.telemetry.enableAutoUserSession" android:value="true" />
                </application>
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyCopilotTelemetryManifest(document)
        applyCopilotTelemetryManifest(document)
        assertEquals(
            "false",
            elementByTagName(document, "receiver", "com.microsoft.office.officemobile.LensSDK.startercards.ContextualNotificationTelemetryReceiver")
                .getAttribute("android:enabled"),
        )
        assertEquals(
            "false",
            elementByTagName(document, "receiver", "com.microsoft.designer.core.editor.publish.PublishTelemetryBroadcastReceiver")
                .getAttribute("android:enabled"),
        )
        val metadata = (0 until document.getElementsByTagName("meta-data").length)
            .map { document.getElementsByTagName("meta-data").item(it) as Element }
        assertEquals(6, metadata.size)
        assertEquals("false", metadata.first { it.getAttribute("android:name") == "firebase_analytics_collection_enabled" }.getAttribute("android:value"))
        assertEquals("false", metadata.first { it.getAttribute("android:name") == "com.microsoft.applications.telemetry.enableAutoUserSession" }.getAttribute("android:value"))
    }

    @Test
    fun `Copilot debloat manifest disables preview activity idempotently`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.microsoft.office.officehubrow">
                <application>
                    <activity android:name="androidx.compose.ui.tooling.PreviewActivity" android:exported="true" />
                    <activity android:name="com.microsoft.office.officemobile.OfficeMobileActivity" />
                </application>
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyCopilotDebloatManifest(document)
        applyCopilotDebloatManifest(document)
        val preview = elementByTagName(document, "activity", "androidx.compose.ui.tooling.PreviewActivity")
        assertEquals("false", preview.getAttribute("android:enabled"))
        assertEquals("false", preview.getAttribute("android:exported"))
        assertTrue(COPILOT_DEBLOAT_COMPONENTS.isNotEmpty())
    }

    @Test
    fun `Copilot developer settings alias is added once and requires target activity`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.microsoft.office.officehubrow">
                <application>
                    <activity android:name="com.microsoft.office.officemobile.dashboard.settingsHub.FluidDeveloperSettingsActivity" />
                </application>
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyCopilotDeveloperSettingsManifest(document)
        applyCopilotDeveloperSettingsManifest(document)
        val aliases = document.getElementsByTagName("activity-alias")
        assertEquals(1, aliases.length)
        val alias = aliases.item(0) as Element
        assertEquals("com.microsoft.office.officehubrow.morphe.DeveloperSettings", alias.getAttribute("android:name"))
        assertEquals("com.microsoft.office.officemobile.dashboard.settingsHub.FluidDeveloperSettingsActivity", alias.getAttribute("android:targetActivity"))
        assertEquals("true", alias.getAttribute("android:exported"))

        val missing = parse("""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.microsoft.office.officehubrow"><application /></manifest>""")
        assertThrows(PatchException::class.java) { applyCopilotDeveloperSettingsManifest(missing) }
    }

    @Test
    fun `Copilot settings manifest adds Phase AI activity and provider once`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.microsoft.office.officehubrow">
                <application />
            </manifest>
        """.trimIndent()
        val document = parse(xml)
        applyCopilotSettingsManifest(document)
        applyCopilotSettingsManifest(document)
        assertEquals(1, document.getElementsByTagName("provider").length)
        assertEquals(1, document.getElementsByTagName("activity").length)
        assertNotNull(elementByTagName(document, "activity", "app.template.extension.phaseai.copilot.CopilotSettingsActivity"))
    }

    @Test
    fun `Copilot Google Sign-In support patch is registered default on`() {
        assertEquals("Google Sign-In support", copilotGoogleSignInPatch.name)
        assertEquals(true, copilotGoogleSignInPatch.default)
        assertTrue(copilotGoogleSignInPatch.dependencies.isNotEmpty())
    }
}
