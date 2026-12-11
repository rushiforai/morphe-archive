package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.japaneseconversion.gboardJapaneseConversionAssetsPatch
import dev.jason.gboardpatches.patches.gboard.shared.THIRD_PARTY_NOTICES_ASSET_PATH
import dev.jason.gboardpatches.patches.gboard.shared.THIRD_PARTY_NOTICES_RESOURCE_PATH
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardThirdPartyNoticesPatch
import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardThirdPartyNoticesTest {
    @Test
    fun patchesThatBundleThirdPartyCodeOrModelsPullTheNotices() {
        assertTrue(gboardPatchesExtensionCarrierPatch.dependencies.contains(gboardThirdPartyNoticesPatch))
        assertTrue(gboardJapaneseConversionAssetsPatch.dependencies.contains(gboardThirdPartyNoticesPatch))
        assertEquals("assets/gboard_patches/THIRD_PARTY_NOTICES.txt", THIRD_PARTY_NOTICES_ASSET_PATH)
    }

    @Test
    fun builtBundleCarriesNoticeAndFullLicenseTexts() {
        val bundle = System.getProperty("gboard.test.mpp")
            ?.let(Path::of)
            ?: throw AssertionError("Gradle did not provide the built MPP path")
        check(Files.isRegularFile(bundle)) { "Built MPP does not exist: $bundle" }
        val notices = JarFile(bundle.toFile()).use { jar ->
            val entry = jar.getJarEntry(THIRD_PARTY_NOTICES_RESOURCE_PATH)
                ?: throw AssertionError("$THIRD_PARTY_NOTICES_RESOURCE_PATH is missing from the MPP")
            jar.getInputStream(entry).use { input -> input.readBytes().toString(Charsets.UTF_8) }
        }
        listOf(
            "sumire-glide",
            "zenz-v3.2-xsmall",
            "https://creativecommons.org/licenses/by-sa/4.0/",
            "Copyright (c) 2023-2026 The ggml authors",
            "Copyright (c) 2017-2026 Fabrice Bellard",
            "Apache License\n                           Version 2.0, January 2004",
            "Permission is hereby granted, free of charge",
            "GNU GENERAL PUBLIC LICENSE",
        ).forEach { expected ->
            assertTrue("Third-party notices lack \"$expected\"", notices.contains(expected))
        }
    }
}
