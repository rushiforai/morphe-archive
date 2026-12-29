package me.toidicakhia.patches.locket

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import me.toidicakhia.patches.locket.captions.locketInstagramCaptionPatch
import me.toidicakhia.patches.locket.captions.locketMapLocationCaptionPatch

class LocketSocialCaptionsPatchTest {
    private val source = File(
        "src/main/kotlin/me/toidicakhia/patches/locket/captions/LocketSocialCaptionsPatch.kt",
    ).readText()

    @Test fun `separate default-on Morphe patches supply independent in-app off switches`() {
        assertEquals("Map location caption", locketMapLocationCaptionPatch.name)
        assertEquals("Instagram branded caption", locketInstagramCaptionPatch.name)
        assertTrue(locketMapLocationCaptionPatch.default)
        assertTrue(locketInstagramCaptionPatch.default)
        assertTrue(source.contains("dependsOn(locketCustomCaptionsPatch)"))
        assertTrue(source.contains("extendWith(\"extensions/extension.mpe\")"))
        assertTrue(source.contains("markMapLocationCaptionPatchApplied()V"))
        assertTrue(source.contains("markInstagramCaptionPatchApplied()V"))
    }

    @Test fun `native collector captures actual list register before invoking either public host`() {
        assertTrue(source.contains("LocketSendCaptionSectionsCollectorFingerprint.matchSingle().method.apply"))
        assertTrue(source.contains("it.opcode == Opcode.CHECK_CAST"))
        assertTrue(source.contains("== \"Ljava/util/List;\""))
        assertTrue(source.contains("instructions[cast] as OneRegisterInstruction"))
        assertTrue(source.contains("cast + 1"))
        assertTrue(source.contains("addMapLocationCaptions"))
        assertTrue(source.contains("addInstagramCaptions"))
        assertTrue(source.contains("(Ljava/lang/Object;)Ljava/lang/Object;"))
        assertTrue(source.contains("move-result-object v\$sections"))
        assertFalse(source.contains("iput-object"))
        assertFalse(source.contains("overwrites"))
        assertFalse(source.contains("IGST/StoryShare"))
        assertFalse(source.indexOf("addInstructions") > source.indexOf("val sections"))
    }

    @Test fun `only the actual static-content transport is claimed`() {
        assertFalse(source.contains("native map card"))
        assertFalse(source.contains("native Instagram card"))
        val helper = File(
            "../extensions/extension/src/main/java/me/toidicakhia/extension/locket/captions/social",
        ).listFiles()!!.filter { it.extension == "java" }.joinToString("\n") { it.readText() }
        assertTrue(helper.contains("\"static_content\""))
        assertTrue(helper.contains("\"caption\""))
        assertTrue(helper.contains("jo9"))
        assertTrue(helper.contains("MAP_LOCATION_CAPTION = new FeatureBoolSetting("))
        assertTrue(helper.contains("INSTAGRAM_CAPTION = new FeatureBoolSetting("))
        assertFalse(helper.contains("HttpURLConnection"))
        assertFalse(helper.contains("OkHttp"))
        assertFalse(helper.contains("Spotify"))
        assertFalse(helper.contains("starSignIcon"))
        assertFalse(helper.contains("nativeInstagram"))
    }
}
