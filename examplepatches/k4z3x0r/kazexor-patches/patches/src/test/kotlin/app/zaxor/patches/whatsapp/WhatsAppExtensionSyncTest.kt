// patches/src/test/kotlin/app/zaxor/patches/whatsapp/WhatsAppExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, zero-R8 & non-root policy tests for WhatsApp X0R

package app.zaxor.patches.whatsapp

import app.zaxor.patches.whatsapp.media.whatsappContactNotesVaultPatch
import app.zaxor.patches.whatsapp.media.whatsappHdMediaQualityPatch
import app.zaxor.patches.whatsapp.media.whatsappQuickReplyTemplatesPatch
import app.zaxor.patches.whatsapp.media.whatsappRemoveMetaAiPatch
import app.zaxor.patches.whatsapp.media.whatsappSuppressSoftwareExpiredPatch
import app.zaxor.patches.whatsapp.privacy.whatsappBlockFalcoTelemetryPatch
import app.zaxor.patches.whatsapp.privacy.whatsappFreezeLastSeenPatch
import app.zaxor.patches.whatsapp.privacy.whatsappHideReadReceiptsPatch
import app.zaxor.patches.whatsapp.privacy.whatsappHideTypingIndicatorPatch
import app.zaxor.patches.whatsapp.privacy.whatsappKeepDeletedMessagesPatch
import app.zaxor.patches.whatsapp.privacy.whatsappPrivacyRecentsShieldPatch
import app.zaxor.patches.whatsapp.privacy.whatsappSanitizeSharingLinksPatch
import app.zaxor.patches.whatsapp.settings.whatsappSettingsMenuPatch
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants
import app.zaxor.patches.whatsapp.system.whatsappAmoledThemePatch
import app.zaxor.patches.whatsapp.system.whatsappChangePackageNamePatch
import app.zaxor.patches.whatsapp.system.whatsappCrashHandlerLogsPatch
import app.zaxor.patches.whatsapp.system.whatsappCustomAppNamePatch
import app.zaxor.patches.whatsapp.system.whatsappDoubleBackExitPatch
import app.zaxor.patches.whatsapp.system.whatsappEnableLocalBackupPatch
import app.zaxor.patches.whatsapp.system.whatsappFloatingSettingsPillPatch
import app.zaxor.patches.whatsapp.system.whatsappHighRefreshRatePatch
import app.zaxor.patches.whatsapp.system.whatsappKeepScreenOnPatch
import app.zaxor.patches.whatsapp.system.whatsappMicrogCompatPatch
import app.zaxor.patches.whatsapp.system.whatsappScreenComfortDimmerPatch
import app.zaxor.patches.whatsapp.wavev.whatsappCleanSharedUrlsPatch
import app.zaxor.patches.whatsapp.wavev.whatsappConfirmStatusPostPatch
import app.zaxor.patches.whatsapp.wavev.whatsappConfirmVoiceVideoCallPatch
import app.zaxor.patches.whatsapp.wavev.whatsappDoubleBackExitGuardPatch
import app.zaxor.patches.whatsapp.wavev.whatsappHeadphoneUnplugAutopausePatch
import app.zaxor.patches.whatsapp.wavev.whatsappHideChannelsClutterPatch
import app.zaxor.patches.whatsapp.wavev.whatsappHideMetaAiEntryPatch
import app.zaxor.patches.whatsapp.wavev.whatsappHighContrastTimestampsPatch
import app.zaxor.patches.whatsapp.wavev.whatsappKeepScreenOnCallsPatch
import app.zaxor.patches.whatsapp.wavev.whatsappLocalQuickReplyTemplatesPatch
import app.zaxor.patches.whatsapp.wavev.whatsappStripUploadExifPatch
import app.zaxor.patches.whatsapp.wavev.whatsappThermalScrollGovernorPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WhatsAppExtensionSyncTest {

    private val allPatches = listOf(
        whatsappSettingsMenuPatch,
        whatsappHideReadReceiptsPatch,
        whatsappHideTypingIndicatorPatch,
        whatsappFreezeLastSeenPatch,
        whatsappKeepDeletedMessagesPatch,
        whatsappBlockFalcoTelemetryPatch,
        whatsappSanitizeSharingLinksPatch,
        whatsappPrivacyRecentsShieldPatch,
        whatsappRemoveMetaAiPatch,
        whatsappHdMediaQualityPatch,
        whatsappSuppressSoftwareExpiredPatch,
        whatsappQuickReplyTemplatesPatch,
        whatsappContactNotesVaultPatch,
        whatsappAmoledThemePatch,
        whatsappScreenComfortDimmerPatch,
        whatsappHighRefreshRatePatch,
        whatsappKeepScreenOnPatch,
        whatsappMicrogCompatPatch,
        whatsappEnableLocalBackupPatch,
        whatsappDoubleBackExitPatch,
        whatsappFloatingSettingsPillPatch,
        whatsappCrashHandlerLogsPatch,
        whatsappCustomAppNamePatch,
        whatsappChangePackageNamePatch,
        // Wave V UX, Safety Guards, Privacy Hygiene & Accessibility (12)
        whatsappConfirmVoiceVideoCallPatch,
        whatsappConfirmStatusPostPatch,
        whatsappHideChannelsClutterPatch,
        whatsappHideMetaAiEntryPatch,
        whatsappCleanSharedUrlsPatch,
        whatsappHighContrastTimestampsPatch,
        whatsappKeepScreenOnCallsPatch,
        whatsappHeadphoneUnplugAutopausePatch,
        whatsappStripUploadExifPatch,
        whatsappLocalQuickReplyTemplatesPatch,
        whatsappDoubleBackExitGuardPatch,
        whatsappThermalScrollGovernorPatch,
    )

    private val optInPatches = setOf(
        whatsappHideTypingIndicatorPatch,
        whatsappFreezeLastSeenPatch,
        whatsappPrivacyRecentsShieldPatch,
        whatsappKeepScreenOnPatch,
        whatsappCustomAppNamePatch,
        whatsappChangePackageNamePatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/whatsapp").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every WhatsApp patch has valid metadata, defaults, and verified official signature`() {
        assertEquals(36, allPatches.size)
        assertEquals(36, allPatches.mapNotNull { it.name }.toSet().size)
        for (p in allPatches) {
            assertFalse(p.name.isNullOrBlank())
            assertFalse(p.description.isNullOrBlank())
            if (p in optInPatches) assertFalse(p.default, "Opt-in patch ${p.name} must default OFF")
            else assertTrue(p.default, "Core patch ${p.name} must default ON")
            val compat = p.compatibility?.singleOrNull()
            assertNotNull(compat)
            assertEquals(WhatsAppConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(compat.signatures?.contains(WhatsAppConstants.WHATSAPP_SIGNATURE_SHA256) == true)
        }
    }

    @Test
    fun `Kotlin WhatsAppFeatureId stays 1-to-1 with Java WhatsAppPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/whatsapp")
        val extRoot = File(repoRoot, "extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp")

        val featureJava = File(extRoot, "WhatsAppPatchFeature.java").readText()
        val enumRe = Regex("""[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""", RegexOption.DOT_MATCHES_ALL)
        val javaIds = enumRe.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(35, javaIds.size)

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRe = Regex("""markWhatsAppFeatureApplied\(WhatsAppFeatureId\.([A-Z0-9_]+)\)""")
        val marked = markRe.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(35, marked.size)
    }

    @Test
    fun `WhatsApp suite is strictly non-root, zero ViewOnce bypass, zero R8 descriptors`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/whatsapp"),
            File(repoRoot, "extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp"),
        )
        val forbidden = listOf(
            "org.lsposed", "HiddenApiBypass", "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"", "SYSTEM_ALERT_WINDOW", "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES", "MANAGE_EXTERNAL_STORAGE", "de.robv.android.xposed",
            "ViewOnceUnlock", "AntiViewOnce",
        )
        val r8Re = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbidden) assertFalse(text.contains(tok), "Forbidden token '$tok' in ${f.name}")
                assertEquals(null, r8Re.find(text)?.value, "Hardcoded R8 descriptor in ${f.name}")
            }
        }
    }
}
