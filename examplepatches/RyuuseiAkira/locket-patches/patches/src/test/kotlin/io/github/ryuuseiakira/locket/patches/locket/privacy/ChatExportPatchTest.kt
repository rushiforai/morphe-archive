// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ChatExportPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ChatExportPatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChatExportPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and options are configured properly`() {
        assertEquals("Chat conversation export", chatExportPatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, chatExportPatch.category)
        assertTrue(chatExportPatch.default)
        assertEquals("com.locket.Locket", chatExportPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in chatExportPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in chatExportPatch.dependencies)

        assertEquals(setOf("defaultFormat"), chatExportPatch.options.keys)
        val formatOpt = chatExportPatch.options["defaultFormat"] as Option<String>
        assertEquals("txt", formatOpt.default)
        assertEquals(setOf("txt", "json"), formatOpt.values?.values?.toSet())
        assertTrue(formatOpt.validator(formatOpt, "txt"))
        assertTrue(formatOpt.validator(formatOpt, "json"))
        assertFalse(formatOpt.validator(formatOpt, "csv"))
        assertFalse(formatOpt.validator(formatOpt, ""))
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature and LocketPatchOption registry`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("chat_export", PatchFeatureId.CHAT_EXPORT)
        assertEquals("chat_export_format", PatchOptionId.CHAT_EXPORT_FORMAT)

        assertTrue(featureJava.contains("CHAT_EXPORT("))
        assertTrue(featureJava.contains("\"chat_export\""))
        assertTrue(featureJava.contains("\"lp_chat_export\""))
        assertTrue(featureJava.contains("\"Chat conversation export\""))

        assertTrue(optionJava.contains("CHAT_EXPORT_FORMAT("))
        assertTrue(optionJava.contains("\"chat_export_format\""))
        assertTrue(optionJava.contains("\"lp_opt_chat_export_format\""))
    }

    @Test
    fun `ChatExport relocates ConversationsProvider snapshot and CommandChannel cleanly on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.FriendDirectorySync,
                HermesMutation.ChatExport,
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertTrue(
            result.appliedSites.size >= 4,
            "Expected CommandChannel + FriendDirectorySync + ChatExport Hermes sites (got ${result.appliedSites.size}).",
        )

        val patchedDoc = HbcDocument.parse(result.bytes)
        for (site in result.appliedSites.distinctBy { it.functionIndex }) {
            val meta = patchedDoc.readFunctionMeta(site.functionIndex)
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            HbcValidator.validateFunction(patchedDoc, code, meta.frameSize, meta.highestReadCacheIndex)
        }
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "extensions/extension/src/main/java").isDirectory) {
                    return dir
                }
                val nested = File(dir, "locket-patches")
                if (File(nested, "extensions/extension/src/main/java").isDirectory) {
                    return nested
                }
            }
            dir = dir?.parentFile
        }
        return null
    }
}
