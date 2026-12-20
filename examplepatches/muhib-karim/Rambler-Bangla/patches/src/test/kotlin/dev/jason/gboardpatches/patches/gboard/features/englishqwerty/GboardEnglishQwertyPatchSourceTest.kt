package dev.jason.gboardpatches.patches.gboard.features.englishqwerty

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEnglishQwertyPatchSourceTest {
    @Test
    fun softKeyPatchUses1853ActionModelAndOnlyTheTargetEnglishKeyIds() {
        val source = readSoftKeySource()
        listOf(
            "SoftKeyDef;->f:I", "SoftKeyDef;->i:Lwns;",
            "SoftKeyDef;->g(Lqae;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;",
            "ActionDef;->f:Lwns;", "Lqbc;->e:Ljava/lang/Object;", "Lqaf;->a:Lqae;",
            "Lqaf;->t([Ljava/lang/String;)V", "Lqaf;->s(ILqbb;Ljava/lang/Object;)V",
            "Lqaf;->c()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;",
            "Lqcv;->k(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V",
            "Lqcv;->t(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V",
            "Lqcv;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;",
        ).forEach { assertTrue(source.contains(it)) }

        val admittedIds = Regex("""(?m)^\s*(0x[0-9a-f]+) -> :sswitch_0$""").findAll(source).map { it.groupValues[1] }.toSet()
        assertEquals(TARGET_ENGLISH_QWERTY_KEY_IDS, admittedIds)
        listOf("0x7f0b19aa", "0x7f0b1899").forEach { assertFalse(admittedIds.contains(it)) }
        listOf("Loaa;", "Lnzv;", "Lnxi;", "Lnxj;", "Lnxl;", "Lnye;", "0x7f0b0607").forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun softKeyPatchPreservesDisabledAndExistingNativeSlideUpMetadata() {
        val source = readSoftKeySource()
        listOf(
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED",
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA",
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_GET_CACHED_PATCHED_METADATA",
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_CACHE_PATCHED_METADATA",
            "sget-object v0, Lqae;->c:Lqae;",
            "invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g(Lqae;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;",
        ).forEach { assertTrue(source.contains(it)) }
        listOf("->markPatchedMetadata(Ljava/lang/Object;)V", "jasondevStripSlideUpAction", "Ljava/util/EnumMap;->remove")
            .forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun softKeyCacheRunsAfterEnabledAndNativeGuardsAndBeforeCloning() {
        val body = Regex("""(?:private|internal) val PATCH_INCOMING_METADATA_BODY = \"\"\"(.*?)\"\"\"""", setOf(RegexOption.DOT_MATCHES_ALL))
            .find(readSoftKeySource())?.groupValues?.get(1) ?: error("PATCH_INCOMING_METADATA_BODY body not found")
        val indices = listOf(
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED",
            "invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g(Lqae;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;",
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_GET_CACHED_PATCHED_METADATA",
            "new-instance v4, Lqcv;",
            "ENGLISH_UPPERCASE_TOGGLE_RUNTIME_CACHE_PATCHED_METADATA",
        ).map(body::indexOf)
        assertTrue(indices.first() >= 0 && indices.zipWithNext().all { (a, b) -> a < b })
        assertTrue(body.contains("check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"))
        assertTrue(body.contains(":catch_0\n    return-object p1"))
    }

    @Test
    fun softKeyPatchOnlyBuildsAsciiCaseToggleWithoutEnglishHintOrSlideDown() {
        val source = readSoftKeySource()
        listOf("jasondevToggleAsciiCase", "sget-object v6, Lqae;->c:Lqae;").forEach { assertTrue(source.contains(it)) }
        listOf("jasondevResolveEnglishSlideDown", "jasondevSyncSyntheticEnglishHint", "jasondevSyncEnglishHintView", "Lqae;->d:Lqae;", "slidedown_data")
            .forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun softKeyPatchFailsClosedAndReturnsOriginalMetadataOnRuntimeError() {
        val source = readSoftKeySource()
        listOf(".catch Ljava/lang/Throwable;", ":catch_0", ":cond_return_original", "return-object p1")
            .forEach { assertTrue(source.contains(it)) }
    }

    @Test
    fun softKeyContributionDelegatesOrderingToTheFamilyComposer() {
        val source = readSoftKeySource()
        assertTrue(source.contains("GboardSoftKeyFamilyFeature.ENGLISH_QWERTY") && source.contains("gboardSoftKeyFamilyFeaturePatch"))
        assertFalse(source.contains("topRowDelegateCallIndex") || source.contains("mutableMethod.addInstructions"))
    }

    private fun readSoftKeySource() =
        repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/englishqwerty/GboardEnglishQwertySoftKeyPatch.kt")

    private companion object {
        val TARGET_ENGLISH_QWERTY_KEY_IDS = setOf(
            "0x7f0b198e", "0x7f0b1877", "0x7f0b19fe", "0x7f0b18a5", "0x7f0b1905", "0x7f0b1813", "0x7f0b1992", "0x7f0b1878",
            "0x7f0b19c5", "0x7f0b1886", "0x7f0b1a06", "0x7f0b18a9", "0x7f0b19e6", "0x7f0b1890", "0x7f0b1934", "0x7f0b1838",
            "0x7f0b1971", "0x7f0b1860", "0x7f0b1987", "0x7f0b1875", "0x7f0b18d4", "0x7f0b17f7", "0x7f0b199d", "0x7f0b187d",
            "0x7f0b18f7", "0x7f0b180f", "0x7f0b191b", "0x7f0b1826", "0x7f0b191f", "0x7f0b1828", "0x7f0b192e", "0x7f0b1833",
            "0x7f0b1945", "0x7f0b1849", "0x7f0b1949", "0x7f0b184b", "0x7f0b1951", "0x7f0b184f", "0x7f0b1a0d", "0x7f0b18ad",
            "0x7f0b1a03", "0x7f0b18a8", "0x7f0b18e9", "0x7f0b1808", "0x7f0b19fb", "0x7f0b18a3", "0x7f0b18e4", "0x7f0b1806",
            "0x7f0b1965", "0x7f0b1857", "0x7f0b195e", "0x7f0b1853",
        )
    }
}
