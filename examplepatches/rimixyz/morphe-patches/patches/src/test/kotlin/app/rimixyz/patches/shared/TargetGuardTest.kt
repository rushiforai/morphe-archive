package app.rimixyz.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TargetGuardTest {

    @Test
    fun `accepts exact package version and versionCode match`() {
        assertDoesNotThrow {
            verifyTargetMetadata(
                compatibility = Constants.COMPATIBILITY_POCOLAUNCHER,
                packageName = "com.mi.android.globallauncher",
                versionName = "RELEASE-7.50.06.2599-10091027",
                versionCode = "750062599",
            )
        }
    }

    @Test
    fun `rejects wrong package name with clear diagnostic message`() {
        val error = assertThrows(IllegalStateException::class.java) {
            verifyTargetMetadata(
                compatibility = Constants.COMPATIBILITY_HABITNOW,
                packageName = "com.other.app",
                versionName = "2.5.5",
                versionCode = "229",
            )
        }

        assertTrue(error.message!!.contains("HabitNow"))
        assertTrue(error.message!!.contains("com.other.app"))
        assertTrue(error.message!!.contains("com.habitnow"))
    }

    @Test
    fun `rejects mismatched version name`() {
        val error = assertThrows(IllegalStateException::class.java) {
            verifyTargetMetadata(
                compatibility = Constants.COMPATIBILITY_XRECORDER,
                packageName = "videoeditor.videorecorder.screenrecorder",
                versionName = "2.5.7.0",
                versionCode = "2561002",
            )
        }

        assertTrue(error.message!!.contains("XRecorder"))
        assertTrue(error.message!!.contains("2.5.7.0"))
        assertTrue(error.message!!.contains("2.5.6.1"))
    }

    @Test
    fun `rejects mismatched version code when versionCode is pinned`() {
        val error = assertThrows(IllegalStateException::class.java) {
            verifyTargetMetadata(
                compatibility = Constants.COMPATIBILITY_NOTISAVE,
                packageName = "com.tenqube.notisave",
                versionName = "274.1.3.2",
                versionCode = "999",
            )
        }

        assertTrue(error.message!!.contains("Notisave"))
        assertTrue(error.message!!.contains("versionCode=999"))
        assertTrue(error.message!!.contains("versionCode=316"))
    }

    @Test
    fun `accepts any versionCode when compatibility target does not pin versionCode`() {
        val unpinnedCompat = Compatibility(
            name = "Unpinned App",
            packageName = "com.example.unpinned",
            apkFileType = ApkFileType.APKS,
            targets = listOf(AppTarget(version = "3.1.6988")),
        )

        assertDoesNotThrow {
            verifyTargetMetadata(
                compatibility = unpinnedCompat,
                packageName = "com.example.unpinned",
                versionName = "3.1.6988",
                versionCode = "123456",
            )
        }
    }

    @Test
    fun `supports multi-target compatibility and rejects cross-paired version and versionCode`() {
        val multiTarget = Compatibility(
            name = "Demo App",
            packageName = "com.example.demo",
            apkFileType = ApkFileType.APK,
            targets = listOf(
                AppTarget(version = "1.0.0", versionCode = 100),
                AppTarget(version = "2.0.0", versionCode = 200),
            )
        )

        assertDoesNotThrow {
            verifyTargetMetadata(multiTarget, "com.example.demo", "2.0.0", "200")
        }

        assertThrows(IllegalStateException::class.java) {
            verifyTargetMetadata(multiTarget, "com.example.demo", "1.0.0", "200")
        }
    }

    @Test
    fun `accepts any version when target leaves version unspecified but still verifies package`() {
        val anyVersionCompat = Compatibility(
            name = "Any Version App",
            packageName = "com.example.any",
            targets = listOf(AppTarget(version = null)),
        )

        assertDoesNotThrow {
            verifyTargetMetadata(anyVersionCompat, "com.example.any", "9.9.9", "999")
        }

        assertThrows(IllegalStateException::class.java) {
            verifyTargetMetadata(anyVersionCompat, "com.example.other", "9.9.9", "999")
        }
    }
}
