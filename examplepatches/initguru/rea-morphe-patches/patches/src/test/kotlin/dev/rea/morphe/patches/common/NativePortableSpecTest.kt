package dev.rea.morphe.patches.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class NativePortableSpecTest {
    @Test
    fun `bundled Store native portable v2 spec loads with four ABI sites and maps to elf jobs`() {
        val stream = checkNotNull(javaClass.classLoader.getResourceAsStream(STORE_NATIVE_SPEC))
        val spec = stream.use { decodeLocatorV2(parseJsonSpecObject(it, STORE_NATIVE_SPEC), STORE_NATIVE_SPEC) }

        assertEquals(2, spec.schemaVersion)
        assertEquals("com.skhy.store", spec.packageName)
        assertEquals("store-stock", spec.signerPolicyId)
        assertEquals(SpecMode.PORTABLE, spec.mode)
        assertEquals(setOf("1.26.0"), spec.knownVersions)
        assertTrue(spec.dex.isEmpty())

        val expected = listOf(
            "lib/arm64-v8a/libsecurity-checker-lib.so" to NativePortableSiteSpec(
                "arm64-y-cs", "Java_com_skhy_common_util_Y_cs", "ff4305d1", "c0035fd6", "returnImmediate",
            ),
            "lib/armeabi-v7a/libsecurity-checker-lib.so" to NativePortableSiteSpec(
                "armeabi-v7a-y-cs", "Java_com_skhy_common_util_Y_cs", "f0b5", "7047", "returnImmediate",
            ),
            "lib/x86/libsecurity-checker-lib.so" to NativePortableSiteSpec(
                "x86-y-cs", "Java_com_skhy_common_util_Y_cs", "55", "c3", "returnImmediate",
            ),
            "lib/x86_64/libsecurity-checker-lib.so" to NativePortableSiteSpec(
                "x86_64-y-cs", "Java_com_skhy_common_util_Y_cs", "55", "c3", "returnImmediate",
            ),
        )
        assertEquals(expected, spec.native.map { it.entry to it.sites.single() })

        val allIds = spec.native.flatMap { it.sites }.map { it.id }
        assertEquals(4, allIds.toSet().size)
        assertEquals(allIds.size, allIds.toSet().size)
        assertTrue(allIds.none { it in spec.dex.flatMap { dex -> dex.targets.map { target -> target.id } } })

        val jobs = spec.toPatchJobs()
        assertEquals(4, jobs.size)
        assertTrue(jobs.all { it is ElfPatchJob })
        for ((job, entry) in jobs.zip(expected)) {
            val elfJob = job as ElfPatchJob
            val (entryName, site) = entry
            assertEquals(entryName, elfJob.entry)
            assertEquals(
                listOf(ElfSymbolSiteSpec(site.id, site.symbol, site.originalHex, site.replacementHex, site.form)),
                elfJob.sites,
            )
        }
    }

    @Test
    fun `bundled Store native portable subset contains only the ABI-established Y_cs return site`() {
        val text = checkNotNull(javaClass.classLoader.getResourceAsStream(STORE_NATIVE_SPEC))
            .use { it.readBytes().toString(Charsets.UTF_8) }
        for (excluded in listOf("ZY_secure", "JNI_OnLoad", "security_check_body", "libzwfeyyadt")) {
            assertFalse(text.contains(excluded), "native portable subset must omit $excluded")
        }
        assertEquals(4, Regex("\"symbol\"\\s*:\\s*\"Java_com_skhy_common_util_Y_cs\"").findAll(text).count())
    }

    private companion object {
        const val STORE_NATIVE_SPEC = "portable/store_native_v2_1_26_0.json"
    }
}
