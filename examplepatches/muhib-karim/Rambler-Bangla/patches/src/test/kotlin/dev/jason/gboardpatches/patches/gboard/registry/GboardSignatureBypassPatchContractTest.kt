package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.signaturebypass.gboardSignatureBypassBytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardSignatureBypassPatchContractTest {
    @Test
    fun `public patch stays one exact 1853 registry entry`() {
        assertGboardPublicPatch(gboardSignatureBypassPatch, "Add Gboard Signature Bypass", listOf(gboardSignatureBypassBytecodePatch), SIGNATURE_BYPASS_DESCRIPTION, emptyOptions = true)
        assertPublishedInventoryRow("Add Gboard Signature Bypass", SIGNATURE_BYPASS_DESCRIPTION)
    }

    @Test
    fun `production source uses only canonical1853 sfr normal return patch`() {
        val source = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/signaturebypass/GboardSignatureBypassBytecodePatch.kt", false)
        listOf("Lsfr;", "Lses;->b:Z", "findGboardSignatureBypassTargetOrThrow", "applyGboardSignatureBypass").forEach { assertTrue(source.contains(it)) }
        listOf("Lrpv;", "Lrox;", "Lqvi;", "Lpuo;", "17.0.10", "addInstructions(0, SIGNATURE_BYPASS_DELEGATE)", "SIGNATURE_BYPASS_DELEGATE", "Ljava/lang/String;->equals", "contains(\"com.google.android.inputmethod.latin\")")
            .forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun `signature bypass uses reviewed1853 exact helper without flag factory`() {
        val profile = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json")
        assertEquals("18.5.4", profile.get("target_version").asString)
        val bindings = profile.getAsJsonObject("bindings")
        val sig = bindings.getAsJsonObject("signature_check")
        assertEquals("method", sig.get("kind").asString)
        assertEquals("Lsfr;", sig.get("class_type").asString)
        assertEquals("a", sig.get("method_name").asString)
        assertEquals(listOf("Landroid/content/Context;", "Ljava/lang/String;"), sig.getAsJsonArray("parameter_types").map { it.asString })
        assertEquals("Z", sig.get("return_type").asString)
        assertFalse(bindings.has("flag_factory"))
    }

    private companion object {
        const val SIGNATURE_BYPASS_DESCRIPTION =
            "攔截 Gboard 的簽章白名單檢查並強制通過\nBypass Gboard signature whitelist checks and force them to pass."
    }
}
