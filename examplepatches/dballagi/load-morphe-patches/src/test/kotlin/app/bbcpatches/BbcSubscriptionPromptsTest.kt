package app.bbcpatches

import app.bbcpatches.patches.content.removeAds
import app.bbcpatches.patches.content.hideSubscriptionPrompts
import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.LIVE_EXTENSION
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

class BbcSubscriptionPromptsTest {
    @TempDir
    lateinit var workDir: File

    private val apk = File("apks/bbcnews/base.apk")

    private fun readBundle(file: File): ByteArray = ZipFile(file).use { zip ->
        zip.getInputStream(zip.getEntry(BBC_BUNDLE) ?: error("$BBC_BUNDLE missing from $file"))
            .use { it.readBytes() }
    }

    private fun dexClass(file: File, type: String): ClassDef {
        val container = DexFileFactory.loadDexContainer(file, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            container.getEntry(entry)!!.dexFile.classes.firstOrNull { it.type == type }?.let { return it }
        }
        error("$type missing from $file")
    }

    private fun assertWebViewFeatures(output: File, ads: Boolean, theme: Boolean) {
        val extension = dexClass(output, LIVE_EXTENSION)
        for ((method, enabled) in listOf("adsEnabled" to ads, "themeEnabled" to theme)) {
            val stub = extension.methods.single { it.name == method }
            val literal = stub.implementation!!.instructions.first() as NarrowLiteralInstruction
            assertEquals(if (enabled) 1 else 0, literal.narrowLiteral, method)
        }
        for ((type, method, hook) in listOf(
            Triple("Lcom/reactnativecommunity/webview/RNCWebViewClient;", "onPageFinished", "onPageFinished"),
            Triple("Lcom/mobile/piano/PianoComposer;", "setCustomVariable", "onThemeVariable"),
        )) {
            val original = dexClass(apk, type).methods.single { it.name == method }.implementation!!.instructions.toList()
            val patched = dexClass(output, type).methods.single { it.name == method }.implementation!!.instructions.toList()
            assertEquals("$LIVE_EXTENSION->$hook", (patched.first() as ReferenceInstruction).reference.toString().substringBefore('('))
            assertEquals(
                original.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                patched.drop(1).map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                "Existing $method behavior changed",
            )
        }
        ZipFile(output).use { zip ->
            val script = zip.getEntry("assets/bbc-patches/live-webview.js")
            assertTrue(script != null, "Live-page script asset missing")
            assertArrayEquals(
                File("src/main/resources/bbc-live-webview.js").readBytes(),
                zip.getInputStream(script).use { it.readBytes() },
            )
        }
    }

    private fun assertTemplateEffectDisabled(stock: ByteArray, patched: ByteArray) {
        assertEquals(stock.size, patched.size)
        // Independently located in the original Hermes disassembly: the only PIANO_TEMPLATE
        // listener effect. Its existing early return is LoadConstUndefined r0; Ret r0.
        val effect = 0xA7BBEB
        assertArrayEquals(byteArrayOf(0x34, 0x02, 0x00), stock.copyOfRange(effect, effect + 3))
        assertArrayEquals(byteArrayOf(0xAE.toByte(), 0x11, 0x00), patched.copyOfRange(effect, effect + 3))
        assertArrayEquals(
            byteArrayOf(0x93.toByte(), 0x00, 0x76, 0x00),
            patched.copyOfRange(effect + 0x11, effect + 0x15),
        )
        val footer = stock.size - 20
        assertArrayEquals(stock.copyOfRange(0, effect), patched.copyOfRange(0, effect))
        assertArrayEquals(stock.copyOfRange(effect + 3, footer), patched.copyOfRange(effect + 3, footer))
        assertArrayEquals(
            MessageDigest.getInstance("SHA-1").digest(patched.copyOfRange(0, footer)),
            patched.copyOfRange(footer, patched.size),
        )
    }

    @Test
    fun `rewrite preserves everything outside the effect and checksum`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        assertTemplateEffectDisabled(stock, hideSubscriptionPrompts(stock))
        assertArrayEquals(original, stock)
    }

    @Test
    fun `rewrite rejects changed and truncated bundles without modifying input`() {
        val changed = readBundle(apk).also { it[8] = 96 }
        val original = changed.copyOf()
        assertThrows(PatchException::class.java) { hideSubscriptionPrompts(changed) }
        assertArrayEquals(original, changed)
        assertThrows(PatchException::class.java) { hideSubscriptionPrompts(byteArrayOf()) }
    }

    private fun updateChecksum(bundle: ByteArray) {
        val footer = bundle.size - 20
        MessageDigest.getInstance("SHA-1").digest(bundle.copyOfRange(0, footer))
            .copyInto(bundle, footer)
    }

    private fun assertAdsRemoved(stock: ByteArray, patched: ByteArray) {
        val expected = stock.copyOf()
        // Article dictionary: advertisement's component becomes undefined (r0).
        "5a180000".hexToByteArray().copyInto(expected, 0x679989)
        // Null returns precede all hooks, requests, native views and layout wrappers.
        for (offset in listOf(0x86D32D, 0x8BBD54, 0x8C18F7)) {
            "940076000000".hexToByteArray().copyInto(expected, offset)
        }
        "93007600000000".hexToByteArray().copyInto(expected, 0x84B833)
        "94007600000000".hexToByteArray().copyInto(expected, 0xA340BA)
        updateChecksum(expected)
        assertArrayEquals(expected, patched, "Unexpected changes outside the six ad sites and checksum")
    }

    @Test
    fun `ads rewrite removes components and wrappers without changing other content`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        assertAdsRemoved(stock, removeAds(stock))
        assertArrayEquals(original, stock)
    }

    @Test
    fun `patches compose in either order and are idempotent`() {
        val stock = readBundle(apk)
        val promptsOnly = hideSubscriptionPrompts(stock)
        val adsOnly = removeAds(stock)
        val combined = removeAds(promptsOnly)
        assertAdsRemoved(promptsOnly, combined)
        assertTemplateEffectDisabled(adsOnly, combined)
        assertArrayEquals(combined, hideSubscriptionPrompts(adsOnly))
        assertArrayEquals(combined, removeAds(combined))
        assertArrayEquals(combined, hideSubscriptionPrompts(combined))
        assertArrayEquals(promptsOnly, hideSubscriptionPrompts(promptsOnly))
        assertArrayEquals(adsOnly, removeAds(adsOnly))
    }

    @Test
    fun `composition rejects corruption and partial ad rewrites even with a valid checksum`() {
        val combined = removeAds(hideSubscriptionPrompts(readBundle(apk)))
        val unknownInstruction = combined.copyOf().also {
            it[0x8C18F7 + 4] = 1
            updateChecksum(it)
        }
        val changedContent = combined.copyOf().also {
            it[0x1000] = (it[0x1000].toInt() xor 1).toByte()
            updateChecksum(it)
        }
        val partialPatch = readBundle(apk).also {
            it[0x67998B] = 0
            updateChecksum(it)
        }
        val badChecksum = combined.copyOf().also {
            it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
        }
        for (invalid in listOf(unknownInstruction, changedContent, partialPatch, badChecksum, byteArrayOf())) {
            val original = invalid.copyOf()
            assertThrows(PatchException::class.java) { removeAds(invalid) }
            assertThrows(PatchException::class.java) { hideSubscriptionPrompts(invalid) }
            assertArrayEquals(original, invalid)
        }
    }

    @Test
    fun `BBC-only bundle emits all three independent patches and their combination`() {
        val stock = readBundle(apk)
        val bundle = File(requireNotNull(System.getProperty("bbc.patches.bundle")) {
            "Run integration tests through build-patches.ps1."
        })
        val prompts = "Hide subscription prompts"
        val ads = "Remove ads"
        val theme = "Dark live reporting"
        for ((index, selection) in listOf(setOf(prompts), setOf(ads), setOf(theme), setOf(prompts, ads, theme)).withIndex()) {
            val exported = loadPatchesFromJar(setOf(bundle)).filter {
                it.compatibility?.any { app -> app.packageName == "bbc.mobile.news.ww" } == true
            }
            assertEquals(setOf(prompts, ads, theme), exported.map { it.name }.toSet())
            assertEquals(3, exported.size)
            assertTrue(exported.all { it.compatibility!!.single().packageName == "bbc.mobile.news.ww" })
            val selected = exported.filter { it.name in selection }.toSet()
            assertEquals(selection.size, selected.size)
            val output = workDir.resolve("patched-$index-unsigned.apk")
            Patcher(PatcherConfig(apk, workDir.resolve("out-$index"), validate = true)).use { patcher ->
                assertEquals("bbc.mobile.news.ww", patcher.context.packageMetadata.packageName)
                assertEquals("2026.10.0", patcher.context.packageMetadata.versionName)
                assertEquals("10007113", patcher.context.packageMetadata.versionCode)
                patcher += selected
                val results = runBlocking { patcher.invoke().toList() }
                assertEquals(selected.size, results.size)
                results.forEach { assertNull(it.exception) }
                val result = patcher.get()
                apk.copyTo(output)
                result.applyTo(output)
            }
            val patched = readBundle(output)
            when (selection) {
                setOf(prompts) -> assertTemplateEffectDisabled(stock, patched)
                setOf(ads) -> assertAdsRemoved(stock, patched)
                setOf(theme) -> assertArrayEquals(stock, patched)
                else -> {
                    assertAdsRemoved(hideSubscriptionPrompts(stock), patched)
                    assertTemplateEffectDisabled(removeAds(stock), patched)
                }
            }
            if (ads in selection || theme in selection) {
                assertWebViewFeatures(output, ads in selection, theme in selection)
            }
        }
    }
}
