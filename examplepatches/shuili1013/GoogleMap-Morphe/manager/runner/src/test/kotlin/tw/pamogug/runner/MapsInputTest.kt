package tw.pamogug.runner

import tw.pamogug.core.ApkInfo
import tw.pamogug.core.SupportedMaps
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MapsInputTest {
    private val google = MapsInput.GOOGLE_CERTIFICATES.toList()
    private val supported = listOf(SupportedMaps("26.49.01.1032234246", 1068917329))
    private val good = ApkInfo("com.google.android.apps.maps", "26.49.01.1032234246", 1068917329, google, true)

    @Test fun `takes the supported build from Google`() = assertNull(MapsInput.problemOf(good, supported))

    @Test fun `takes either certificate alone and in upper case`() {
        assertNull(MapsInput.problemOf(good.copy(signerSha256 = listOf(google[0])), supported))
        assertNull(MapsInput.problemOf(good.copy(signerSha256 = listOf(google[1].uppercase())), supported))
    }

    @Test fun `refuses another app`() =
        assertEquals(InputProblem.NotMaps("com.example"), MapsInput.problemOf(good.copy(packageName = "com.example"), supported))

    @Test fun `refuses an unsigned, re-signed or additionally signed file`() {
        for (signers in listOf(emptyList(), listOf("00".repeat(32)), google + "00".repeat(32)))
            assertEquals(InputProblem.NotGoogleSigned, MapsInput.problemOf(good.copy(signerSha256 = signers), supported))
    }

    @Test fun `refuses another version or another build of the same version`() {
        assertEquals(InputProblem.WrongVersion("26.44", supported), MapsInput.problemOf(good.copy(versionName = "26.44"), supported))
        assertEquals(InputProblem.WrongVersion(good.versionName, supported), MapsInput.problemOf(good.copy(versionCode = 1), supported))
    }

    @Test fun `takes what the patches do not restrict`() {
        assertNull(MapsInput.problemOf(good.copy(versionName = "1"), emptyList()))
        assertNull(MapsInput.problemOf(good.copy(versionCode = 1), listOf(SupportedMaps(good.versionName, 0))))
    }

    @Test fun `finds the native code of split and plain packages`() {
        val split = zip("base.apk", "split_config.arm64_v8a.apk", "split_config.x86_64.apk", "split_config.xxhdpi.apk")
        assertEquals("arm64-v8a", MapsInput.abiFor(split, listOf("arm64-v8a")))
        assertEquals("x86_64", MapsInput.abiFor(split, listOf("x86_64", "arm64-v8a")))
        assertNull(MapsInput.abiFor(split, listOf("x86")))
        assertEquals("arm64-v8a", MapsInput.abiFor(zip("lib/arm64-v8a/libmaps.so"), listOf("x86_64", "arm64-v8a")))
    }

    @Test fun `finds none in a base APK alone`() = assertNull(MapsInput.abiFor(zip("AndroidManifest.xml", "classes.dex"), listOf("arm64-v8a")))

    private fun zip(vararg names: String): File = File.createTempFile("input", ".apk").apply {
        deleteOnExit()
        ZipOutputStream(outputStream()).use { zip -> names.forEach { zip.putNextEntry(ZipEntry(it)); zip.closeEntry() } }
    }
}
