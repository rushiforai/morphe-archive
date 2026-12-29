package app.template.patches.skillshare

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.template.patches.shared.Constants.SKILLSHARE_COMPATIBILITY
import app.template.patches.skillshare.trackers.skillshareDisableTrackersPatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillshareTargetsTest {
    @Test
    fun `compatibility targets the analyzed Skillshare builds`() {
        assertEquals("com.skillshare.Skillshare", SKILLSHARE_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APK, SKILLSHARE_COMPATIBILITY.apkFileType)
        val targets = SKILLSHARE_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(setOf("5.4.81", "5.5.0"), targets.keys)
        val target = targets.getValue("5.5.0")
        assertTrue(target.versionCodes.orEmpty().containsValue(7711))
        assertEquals(23, target.minSdk)
        assertEquals(
            "da27959206fe1efefc8cbeb8922f6ff3a88f615135e663afef9fdfd82b83aaf4",
            SKILLSHARE_COMPATIBILITY.signatures.orEmpty().single(),
        )
        assertTrue(targets.getValue("5.4.81").versionCodes.orEmpty().containsValue(7706))
        assertEquals(21, targets.getValue("5.4.81").minSdk)
    }

    @Test
    fun `entitlement and tracker anchors keep their verified descriptors`() {
        assertFingerprint(isMemberBoolean, "Lcom/skillshare/skillshareapi/api/models/user/AppUser;", "isMember", "Z")
        assertFingerprint(isLockedBoolean, "Lcom/skillshare/skillshareapi/api/models/VideoMetadata;", "isLocked", "Z")
        assertFingerprint(
            singularInit,
            "Lcom/singular/sdk/Singular;",
            "init",
            "Z",
            listOf("Landroid/content/Context;", "Lcom/singular/sdk/SingularConfig;"),
        )
        assertFingerprint(
            appEventSink,
            "Lcom/skillshare/Skillshare/util/analytics/mixpanel/MixpanelTracker;",
            "a",
            "V",
            listOf("Lcom/skillshare/Skillshare/util/analytics/mixpanel/MixpanelEvent;"),
        )
        assertFingerprint(
            crashlyticsUserKeys,
            "Lcom/skillshare/Skillshare/application/FirebaseUserUpdater;",
            "a",
            "V",
            listOf("Lcom/skillshare/skillshareapi/api/models/user/AppUser;"),
        )
    }

    @Test
    fun `tracker patch treats the removed Sentry anchor as optional`() {
        val source = sourceFile(
            "patches/src/main/kotlin/app/template/patches/skillshare/trackers/DisableTrackersPatch.kt",
        ).readText()
        assertTrue(source.contains("sentryInit.optionalMethodCompat"))
        assertFalse(source.contains("sentryInit.method.returnVoid"))
        assertEquals("Disable trackers", skillshareDisableTrackersPatch.name)
        assertTrue(skillshareDisableTrackersPatch.default)
    }

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        owner: String,
        name: String,
        returnType: String,
        parameters: List<String> = emptyList(),
    ) {
        val description = fingerprint.toString()
        assertTrue(description.contains(owner))
        assertTrue(description.contains("name=$name"))
        assertTrue(description.contains(returnType))
        parameters.forEach { assertTrue(description.contains(it)) }
    }

    private fun sourceFile(relative: String): java.io.File {
        var dir: java.io.File? = java.io.File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            val candidate = java.io.File(dir, relative)
            if (candidate.isFile) return candidate
            dir = dir.parentFile
        }
        return java.io.File(relative)
    }
}
