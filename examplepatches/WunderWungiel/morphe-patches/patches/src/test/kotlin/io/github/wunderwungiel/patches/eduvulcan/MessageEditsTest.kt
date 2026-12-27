package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.io.ByteArrayInputStream
import kotlin.test.*

class MessageEditsTest {
    @Test
    fun `reject an unknown library`() {
        assertFailsWith<PatchException> { MessageEdits.apply(ByteArray(64)) }
    }

    @Test
    fun `integration - change only the message paths and the local Messages edits`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        val patched = MessageEdits.apply(original)
        assertEquals(original.size, patched.size)
        val code = listOf(
            0xaa4bcc until 0xaa4bd0, // Messages tab lock
            0xce8908 until 0xce890c, // mailbox filter
            0x8b4dc0 until 0x8b4dc8, // message sync worker
            0x869cb4 until 0x869cb8, // Messages widget refresh
            0x85a934 until 0x85a938, // Messages widget action
            0x120b978 until 0x120b97c, // Messages data sync
            0xe0d110 until 0xe0d114, // Messages dashboard lock
            0xe4b074 until 0xe4b078, // Message notification details
            0xeed238 until 0xeed23c, // Messages widget selector tap
            0x129e930 until 0x129e954, // Widget selector code in executable segment padding
            0xd0 until 0xe0, // Extend executable segment for added native code
            0x12a02f8 until 0x12a0300, // Extend text section for added native code
            0x126ac80 until 0x126ac84, // Message push deep link
            0xe41ff4 until 0xe41ffc, // name in the Deleted list
        )
        val paths = listOf(0x790d6, 0x823e0, 0x8dd26, 0xba73b, 0x11145b, 0x124cd2, 0x130345, 0x131abb, 0x13ccb1)
        for (at in paths) {
            assertEquals("mobile/", String(original, at, 7, Charsets.US_ASCII))
            assertEquals("webmsg/", String(patched, at, 7, Charsets.US_ASCII))
        }
        val allowed = code + paths.map { it until it + 6 }
        assertTrue(original.indices.filter { original[it] != patched[it] }.all { at -> allowed.any { at in it } })
        val text = String(patched, Charsets.ISO_8859_1)
        for (path in listOf("mobile/message", "mobile/addressbook")) assertFalse(text.contains(path))
        // Registration, logout, Add access and external resources still clear the WebView cookies.
        for (at in listOf(0xe81044, 0x8d4a78, 0xcf9c70, 0xe1a7ec)) {
            assertContentEquals(original.copyOfRange(at, at + 4), patched.copyOfRange(at, at + 4))
        }
        // The subscription predicates themselves keep their original code.
        assertContentEquals(original.copyOfRange(0xfa87e8, 0xfa8e20), patched.copyOfRange(0xfa87e8, 0xfa8e20))
        assertFailsWith<PatchException> { MessageEdits.apply(patched) }
    }

    @Test
    fun `integration - the app declares the Cronet members the wrapper implements`() {
        val dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(EduVulcanArchive.read("classes.dex")))
        for (type in listOf(org.chromium.net.CronetEngine::class.java, org.chromium.net.UrlRequest::class.java,
            org.chromium.net.UrlRequest.Builder::class.java, org.chromium.net.UrlResponseInfo::class.java, org.chromium.net.UploadDataSink::class.java)) {
            val declared = dex.classes.single { it.type == "L${type.name.replace('.', '/')};" }
            assertEquals(type.methods.filter { java.lang.reflect.Modifier.isAbstract(it.modifiers) }.map { it.name }.sorted(),
                declared.methods.filter { it.accessFlags and 0x400 != 0 }.map { it.name }.sorted(), type.name)
        }
    }
}
