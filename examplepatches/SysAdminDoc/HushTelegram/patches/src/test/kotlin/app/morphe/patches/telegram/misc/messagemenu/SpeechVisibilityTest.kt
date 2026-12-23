/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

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

/** Read as text (#124) can only find the phone's offline recognizer when the app names the service it looks for. */
class SpeechVisibilityTest {
    @Rule @JvmField val temporary = TemporaryFolder()

    @Test fun `an app that names nothing gains the recognizer's service and no permission`() {
        val manifest = patch("")
        assertEquals(listOf(RECOGNITION_SERVICE), actions(manifest))
        assertEquals(1, manifest.getElementsByTagName("queries").length)
        assertEquals(0, manifest.getElementsByTagName("uses-permission").length)
    }

    @Test fun `what the app already names stays`() {
        val manifest = patch("<queries><package android:name=\"org.example.stock\" /><intent><action android:name=\"org.example.ACTION\" /></intent></queries>")
        assertEquals(listOf("org.example.ACTION", RECOGNITION_SERVICE), actions(manifest))
        assertEquals("org.example.stock", (manifest.getElementsByTagName("package").item(0) as Element).getAttribute("android:name"))
        assertEquals(1, manifest.getElementsByTagName("queries").length)
    }

    @Test fun `an app that names it already gets nothing twice`() {
        val named = "<queries><intent><action android:name=\"$RECOGNITION_SERVICE\" /></intent></queries>"
        assertEquals(listOf(RECOGNITION_SERVICE), actions(patch(named)))
    }

    @Test fun `two lists refuse and change nothing`() {
        val failure = assertThrows(PatchException::class.java) { patch("<queries/><queries/>") }
        assertTrue(failure.message.orEmpty(), "ambiguous package-visibility" in failure.message.orEmpty())
    }

    private fun actions(manifest: Document): List<String> {
        val found = manifest.getElementsByTagName("action")
        return (0 until found.length).map { (found.item(it) as Element) }.onEach { action ->
            assertEquals("intent", action.parentNode.nodeName)
            assertEquals("queries", action.parentNode.parentNode.nodeName)
        }.map { it.getAttribute("android:name") }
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
            speechVisibilityPatch.execute(context)
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifest)
        }
    }
}
