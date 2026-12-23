/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.translate

import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import com.reandroid.apk.ApkModule
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** The Translator app can only be found and connected to when Telegram's manifest names it. */
class TranslatorVisibilityTest {
    @Rule @JvmField val temporary = TemporaryFolder()

    @Test fun `an app that names nothing gains the one package and no permission`() {
        val manifest = patch("")
        assertEquals(listOf(TRANSLATOR_APP), packages(manifest))
        assertEquals(1, manifest.getElementsByTagName("queries").length)
        assertEquals(0, manifest.getElementsByTagName("uses-permission").length)
    }

    @Test fun `what the app already names stays`() {
        val manifest = patch("<queries><package android:name=\"org.example.stock\" /><intent><action android:name=\"org.example.ACTION\" /></intent></queries>")
        assertEquals(listOf("org.example.stock", TRANSLATOR_APP), packages(manifest))
        assertEquals(1, manifest.getElementsByTagName("intent").length)
        assertEquals(1, manifest.getElementsByTagName("queries").length)
    }

    @Test fun `an app that names it already gets nothing twice`() {
        assertEquals(listOf(TRANSLATOR_APP), packages(patch("<queries><package android:name=\"$TRANSLATOR_APP\" /></queries>")))
    }

    @Test fun `two lists refuse and change nothing`() {
        val failure = assertThrows(PatchException::class.java) { patch("<queries/><queries/>") }
        assertTrue(failure.message.orEmpty(), "ambiguous package-visibility" in failure.message.orEmpty())
    }

    private fun packages(manifest: Document): List<String> {
        val found = manifest.getElementsByTagName("package")
        return (0 until found.length).map { found.item(it) as Element }.onEach { assertEquals("queries", it.parentNode.nodeName) }
            .map { it.getAttribute("android:name") }
    }

    private fun patch(queries: String): Document {
        val work = temporary.newFolder()
        val apk = File(work, "input.apk")
        ApkModule().use { module ->
            module.setManifest(AndroidManifestBlock.empty().apply {
                setPackageName("org.telegram.messenger.web")
                setVersionName("13.4.6")
                setVersionCode(74219)
            })
            module.writeApk(apk)
        }
        val config = PatcherConfig(apkFile = apk, temporaryFilesPath = File(work, "patcher"))
        ResourcePatchContext::class.java.getConstructor(PatcherConfig::class.java).newInstance(config).use { context ->
            val manifest = context["AndroidManifest.xml"]
            manifest.parentFile.mkdirs()
            manifest.writeText("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"org.telegram.messenger.web\">$queries<application /></manifest>")
            translatorVisibilityPatch.execute(context)
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifest)
        }
    }
}
