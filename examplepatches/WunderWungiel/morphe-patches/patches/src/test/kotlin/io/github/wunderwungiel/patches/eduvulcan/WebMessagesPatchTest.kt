package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.nio.file.Path
import kotlin.test.*
import org.junit.jupiter.api.io.TempDir

class WebMessagesPatchTest {
    @Test
    fun `patch metadata is selected by default and restricted to the analyzed build`() {
        assertEquals("Load messages from the web portal", webMessagesPatch.name)
        assertEquals("Loads messages through the web portal so they work without a subscription. Requires saving the portal login in the app.",
            webMessagesPatch.description)
        assertTrue(webMessagesPatch.default)
        val compatibility = webMessagesPatch.compatibility!!.single()
        assertEquals("pl.edu.vulcan.hebe.ce", compatibility.packageName)
        assertEquals("eduVULCAN", compatibility.name)
        val target = compatibility.targets.single()
        assertEquals("26.09.02 (G)", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 1042), target.versionCodes)
        assertEquals(29, target.minSdk)
        assertFalse(target.isExperimental)
        assertNull(target.description)
    }

    @Test
    fun `compatibility accepts only the analyzed eduVULCAN metadata`() {
        fun metadata(packageName: String, version: String, code: String): PackageMetadata =
            PackageMetadata::class.java.declaredConstructors.single()
                .newInstance(packageName, version, code, null) as PackageMetadata

        EduVulcanBuild.validate(metadata("pl.edu.vulcan.hebe.ce", "26.09.02 (G)", "1042"))
        for ((packageName, version, code) in listOf(
            Triple("pl.edu.vulcan.hebe.ce.test", "26.09.02 (G)", "1042"),
            Triple("pl.edu.vulcan.hebe.ce", "26.09.02", "1042"),
            Triple("pl.edu.vulcan.hebe.ce", "26.09.02 (G)", "1043"),
        )) {
            assertFailsWith<PatchException> { EduVulcanBuild.validate(metadata(packageName, version, code)) }
        }
    }

    @Test
    fun `reject missing and modified inputs`(@TempDir directory: Path) {
        val file = directory.resolve("input").toFile()
        assertFailsWith<PatchException> { EduVulcanBuild.validateDex("classes.dex", file) }
        assertFailsWith<PatchException> { EduVulcanBuild.patchNative(file) { it } }
        file.writeBytes(byteArrayOf(1))
        for (path in listOf("classes.dex", "classes2.dex")) {
            assertFailsWith<PatchException> { EduVulcanBuild.validateDex(path, file) }
        }
        assertFailsWith<PatchException> { EduVulcanBuild.patchNative(file, MessageEdits::apply) }
        assertContentEquals(byteArrayOf(1), file.readBytes())
    }

    @Test
    fun `standard bundle includes the production runtime without compile-only stubs`() {
        val runtime = javaClass.getResourceAsStream("/extensions/eduvulcan/runtime.rve")
            ?.use { it.readBytes() } ?: fail("The standard bundle is missing extensions/eduvulcan/runtime.rve")
        val classes = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), runtime.inputStream()).classes.map { it.type }.toSet()
        for (expected in listOf(
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/WebMessages;",
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/MessagesEngine;",
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/MessagesClient;",
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/CredentialStore;",
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/SecretBox;",
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/LoginDialog;",
            "Lio/github/wunderwungiel/patches/eduvulcan/runtime/WidgetLifetime;",
            "Lcom/google/gson/JsonParser;",
            "Lorg/jsoup/Jsoup;",
        )) assertTrue(expected in classes, "Missing runtime class $expected")
        for (forbidden in listOf(
            "Lorg/chromium/net/CronetEngine;",
            "Landroid/app/Activity;",
            "Lpl/edu/vulcan/MainActivity;",
        )) assertFalse(forbidden in classes, "Unexpected bundled class $forbidden")
    }
}
