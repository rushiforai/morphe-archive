package dev.electroundead.gboardvoice.patches

import java.io.StringReader
import java.nio.file.Files
import java.nio.file.Path
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.InputSource

class VoiceModularPatchesContractTest {

    @Test
    fun `offline engine selection partitions native libraries cleanly`() {
        assertEquals(OfflineEngineSelection.ALL, OfflineEngineSelection.fromOptionOrNull("all"))
        assertEquals(OfflineEngineSelection.GIGAAM, OfflineEngineSelection.fromOptionOrNull("GIGAAM"))
        assertEquals(OfflineEngineSelection.TINYASR, OfflineEngineSelection.fromOptionOrNull("tinyasr"))
        assertEquals(OfflineEngineSelection.NONE, OfflineEngineSelection.fromOptionOrNull("none"))
        assertNull(OfflineEngineSelection.fromOptionOrNull("invalid"))

        assertEquals(13, OfflineEngineSelection.ALL.libraries.size)
        assertTrue("libsilero_ort_jni.so" in OfflineEngineSelection.ALL.libraries)
        assertTrue("libespeak_jni.so" in OfflineEngineSelection.ALL.libraries)
        assertTrue("libonnxruntime.so" in OfflineEngineSelection.ALL.libraries)
        assertTrue(OfflineEngineSelection.ALL.hasGigaAm)
        assertTrue(OfflineEngineSelection.ALL.hasTinyAsr)

        assertEquals(12, OfflineEngineSelection.GIGAAM.libraries.size)
        assertTrue("libgboard_transcribe.so" in OfflineEngineSelection.GIGAAM.libraries)
        assertTrue("libc++_shared.so" in OfflineEngineSelection.GIGAAM.libraries)
        assertTrue("libsilero_ort_jni.so" in OfflineEngineSelection.GIGAAM.libraries)
        assertFalse("libgboard_tinyasr.so" in OfflineEngineSelection.GIGAAM.libraries)
        assertTrue(OfflineEngineSelection.GIGAAM.hasGigaAm)
        assertFalse(OfflineEngineSelection.GIGAAM.hasTinyAsr)

        assertEquals(7, OfflineEngineSelection.TINYASR.libraries.size)
        assertTrue("libgboard_tinyasr.so" in OfflineEngineSelection.TINYASR.libraries)
        assertTrue("libsilero_ort_jni.so" in OfflineEngineSelection.TINYASR.libraries)
        assertFalse(OfflineEngineSelection.TINYASR.hasGigaAm)
        assertTrue(OfflineEngineSelection.TINYASR.hasTinyAsr)

        assertTrue(OfflineEngineSelection.NONE.libraries.isEmpty())
        assertFalse(OfflineEngineSelection.NONE.hasGigaAm)
        assertFalse(OfflineEngineSelection.NONE.hasTinyAsr)
    }

    @Test
    fun `public modular patches expose expected defaults and options`() {
        assertTrue(gboardVoiceInputPatch.default)
        assertTrue(gboardVoiceSpacebarPatch.default)
        assertTrue(gboardYandexDictPatch.default)
        assertTrue(perAppKeyboardLanguagePatch.default)
        assertTrue(gboardIosEmojiPatch.default)
        assertTrue(gboardIosSoundsPatch.default)
        assertTrue(gboardDisableTelemetryPatch.default)
        assertTrue(gboardRemovePromoBannersPatch.default)
        assertFalse(
            "Standalone Package Rename must default to false to avoid duplicating GboardSamsung's Package Rename",
            gboardStandalonePackageRenamePatch.default,
        )

        val engineOption = gboardVoiceInputPatch.options["offline_engines"]
        assertNotNull("GigaAM-Dev & Cloud Voice must expose offline_engines option", engineOption)
        assertEquals("all", engineOption.default)
        assertEquals(
            setOf("all", "gigaam", "tinyasr", "none"),
            engineOption.values?.values?.toSet(),
        )

        assertNotNull(gboardStandalonePackageRenamePatch.options["package_name"])
        assertNotNull(gboardStandalonePackageRenamePatch.options["app_display_name"])
        assertFalse(
            "Voice patch should no longer own package_name override directly",
            "package_name" in gboardVoiceInputPatch.options,
        )
    }

    @Test
    fun `all 61 public patches are grouped into Gboard ASR first and GboardSamsung second`() {
        val asrPatches = listOf(
            gboardVoiceInputPatch,
            gboardVoiceSpacebarPatch,
            gboardYandexDictPatch,
            perAppKeyboardLanguagePatch,
            gboardIosEmojiPatch,
            gboardIosSoundsPatch,
            gboardDisableTelemetryPatch,
            gboardRemovePromoBannersPatch,
            gboardStandalonePackageRenamePatch,
        )
        assertEquals(9, asrPatches.size)
        asrPatches.forEach { patch ->
            assertEquals("Expected Gboard ASR category on ${patch.name}", "Gboard ASR", patch.category)
        }

        val samsungPatches = dev.jason.gboardpatches.patches.gboard.registry.GboardPublishedPatchCatalog.morpheRegistrations
        assertEquals(52, samsungPatches.size)
        samsungPatches.forEach { patch ->
            assertEquals("Expected GboardSamsung category on ${patch.name}", "GboardSamsung", patch.category)
        }

        assertTrue(
            "Gboard ASR category must sort before GboardSamsung in Morphe Manager",
            "Gboard ASR".lowercase() < "GboardSamsung".lowercase(),
        )
    }

    @Test
    fun `standalone package rename rewrites manifest and settings intents idempotently`() {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val manifestXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="com.google.android.inputmethod.latin">
                <permission android:name="com.google.android.inputmethod.latin.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"/>
                <application android:label="Gboard">
                    <provider android:authorities="com.google.android.inputmethod.latin.fileprovider"/>
                    <meta-data android:name="com.google.android.gms.phenotype.registration.xml:com.google.android.inputmethod.latin" android:value="x"/>
                </application>
            </manifest>
        """.trimIndent()
        val manifestDoc = factory.newDocumentBuilder().parse(InputSource(StringReader(manifestXml)))
        renameManifestPackage(
            manifestDoc,
            "gboardasr.com.google.android.inputmethod.latin",
            "Gboard ASR",
        )
        // Re-running with same package must remain idempotent.
        renameManifestPackage(
            manifestDoc,
            "gboardasr.com.google.android.inputmethod.latin",
            "Gboard ASR",
        )
        assertEquals(
            "gboardasr.com.google.android.inputmethod.latin",
            manifestDoc.documentElement.getAttribute("package"),
        )
        val app = manifestDoc.documentElement.childElements("application").first()
        assertEquals("Gboard ASR", app.androidAttribute("label"))
        val provider = app.childElements("provider").first()
        assertEquals(
            "gboardasr.com.google.android.inputmethod.latin.fileprovider",
            provider.androidAttribute("authorities"),
        )

        val settingsXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <com.google.android.libraries.inputmethod.settings.widget.HeaderPreference android:key="gboard_voice_entry">
                    <intent android:action="android.intent.action.MAIN"
                        android:targetPackage="com.google.android.inputmethod.latin"
                        android:targetClass="dev.electroundead.gboardvoice.VoiceSettingsActivity"/>
                </com.google.android.libraries.inputmethod.settings.widget.HeaderPreference>
            </PreferenceScreen>
        """.trimIndent()
        val settingsDoc = factory.newDocumentBuilder().parse(InputSource(StringReader(settingsXml)))
        rewriteSettingsIntentTargetPackage(
            settingsDoc,
            "com.google.android.inputmethod.latin",
            "gboardasr.com.google.android.inputmethod.latin",
        )
        val intent = settingsDoc.documentElement.getElementsByTagName("intent").elements().first()
        assertEquals(
            "gboardasr.com.google.android.inputmethod.latin",
            intent.androidAttribute("targetPackage"),
        )
    }

    @Test
    fun `shared settings hub uses Gboard ASR Patches entry title`() {
        val entryFile = Path.of("src/main/kotlin/dev/electroundead/gboardvoice/patches/VoiceSettingsEntryPatch.kt")
        val content = Files.readString(entryFile)
        assertTrue(content.contains("private const val SETTINGS_ENTRY_TITLE = \"Gboard ASR Patches\""))
    }

    @Test
    fun `voice patches have zero Samsung package imports and zero 18_8_3 obfuscated class hardcodes`() {
        val patchesDir = Path.of("src/main/kotlin/dev/electroundead/gboardvoice/patches")
        assertTrue("Expected directory $patchesDir to exist", Files.isDirectory(patchesDir))

        val forbiddenPatterns = listOf(
            "import dev.jason.gboardpatches." to "Samsung package import",
            "\"Lpki;\"" to "hardcoded Gboard 18.8.3 InputMethodService class Lpki;",
            "\"Labnj;\"" to "hardcoded Gboard 18.8.3 MicrophoneInputStream class Labnj;",
            "\"Lojj;\"" to "hardcoded Gboard 18.8.3 voice launch parameter class Lojj;",
        )

        Files.list(patchesDir).use { stream ->
            stream.filter { it.toString().endsWith(".kt") }.forEach { file ->
                val content = Files.readString(file)
                for ((needle, reason) in forbiddenPatterns) {
                    assertFalse(
                        "${file.fileName} must not contain $reason ($needle)",
                        content.contains(needle),
                    )
                }
            }
        }
    }
}
