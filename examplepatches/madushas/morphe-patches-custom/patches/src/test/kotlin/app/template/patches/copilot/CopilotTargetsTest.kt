package app.template.patches.copilot

import app.template.patches.copilot.upsells.copilotHideUpsellsPatch
import app.template.patches.copilot.onboarding.copilotSkipOnboardingPatch
import app.template.patches.copilot.debug.copilotDeveloperSettingsPatch
import app.template.patches.copilot.login.copilotGoogleSignInPatch
import app.template.patches.copilot.privacy.COPILOT_AD_PERMISSIONS
import app.template.patches.copilot.privacy.applyCopilotAdPermissions
import app.template.patches.copilot.settings.copilotMorpheSettingsPatch
import app.template.patches.copilot.updates.copilotDisableUpdatePromptsPatch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class CopilotTargetsTest {
    @Test
    fun `Copilot is a separate Office hub compatibility identity`() {
        assertEquals("Microsoft Copilot", COPILOT_COMPATIBILITY.name)
        assertEquals("com.microsoft.office.officehubrow", COPILOT_COMPATIBILITY.packageName)
        val target = COPILOT_COMPATIBILITY.targets.single()
        assertEquals("16.0.20813.20018", target.version)
        assertEquals(45629894, target.versionCodes.orEmpty().values.single())
        assertEquals(33, target.minSdk)
        assertEquals(
            setOf("1fb4de760f40f30e66d308518a1bd9d14ef1411bffa9d6762876b602661d54ed"),
            COPILOT_COMPATIBILITY.signatures,
        )
    }

    @Test
    fun `update prompts patch is registered for Copilot`() {
        assertEquals("Disable update prompts", copilotDisableUpdatePromptsPatch.name)
        assertEquals(true, copilotDisableUpdatePromptsPatch.default)
    }

    @Test
    fun `optional quality of life and debug patches are registered for Copilot`() {
        assertEquals("Hide upgrade nudges", copilotHideUpsellsPatch.name)
        assertEquals(false, copilotHideUpsellsPatch.default)
        assertEquals("Skip Copilot onboarding", copilotSkipOnboardingPatch.name)
        assertEquals(false, copilotSkipOnboardingPatch.default)
        assertEquals("Show hidden developer settings", copilotDeveloperSettingsPatch.name)
        assertEquals(false, copilotDeveloperSettingsPatch.default)
        assertEquals("Google Sign-In support", copilotGoogleSignInPatch.name)
        assertEquals(true, copilotGoogleSignInPatch.default)
    }

    @Test
    fun `Morphe settings patch is registered for Copilot`() {
        assertNotNull(copilotMorpheSettingsPatch)
        assertEquals("Morphe settings", copilotMorpheSettingsPatch.name)
        assertEquals(true, copilotMorpheSettingsPatch.default)
    }

    @Test
    fun `ad permissions are stripped without touching other permissions`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.microsoft.office.officehubrow">
                <uses-permission android:name="com.google.android.gms.permission.AD_ID" />
                <uses-permission android:name="com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE" />
                <uses-permission android:name="android.permission.INTERNET" />
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))
        applyCopilotAdPermissions(document)
        val left = (0 until document.getElementsByTagName("uses-permission").length)
            .map { (document.getElementsByTagName("uses-permission").item(it) as Element).getAttribute("android:name") }
            .toSet()
        assertEquals(setOf("android.permission.INTERNET"), left)
        assertTrue(COPILOT_AD_PERMISSIONS.none { it in left })
        assertFalse(document.getElementsByTagName("application").item(0).hasChildNodes())
    }
}
