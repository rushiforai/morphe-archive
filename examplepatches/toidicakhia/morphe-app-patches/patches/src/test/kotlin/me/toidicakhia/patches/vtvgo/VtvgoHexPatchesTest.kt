package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VtvgoHexPatchesTest {
    @Test
    fun `hex patch pattern and replacement constants preserve ASCII byte lengths`() {
        assertEquals(PRODUCT_AD_ENDPOINT.toByteArray(Charsets.US_ASCII).size,
            BLOCKED_PRODUCT_AD_ENDPOINT.toByteArray(Charsets.US_ASCII).size)
        assertEquals(21, PRODUCT_AD_ENDPOINT.toByteArray(Charsets.US_ASCII).size)
        assertEquals(SENTRY_HOST.toByteArray(Charsets.US_ASCII).size,
            INVALID_SENTRY_HOST.toByteArray(Charsets.US_ASCII).size)
        assertEquals(21, SENTRY_HOST.toByteArray(Charsets.US_ASCII).size)
        assertTrue(INVALID_SENTRY_HOST.endsWith(".invalid"))
    }

    @Test
    fun `patchLibappHexFiles replaces patterns in place across existing ABI binaries`() {
        val tempRoot = Files.createTempDirectory("vtvgo-hex-test-").toFile()
        try {
            val arm64 = File(tempRoot, "lib/arm64-v8a/libapp.so").apply {
                parentFile.mkdirs()
                writeBytes(
                    "prefix|$PRODUCT_AD_ENDPOINT|mid|$SENTRY_HOST|suffix"
                        .toByteArray(Charsets.US_ASCII),
                )
            }
            val originalSize = arm64.length()

            val adCount = patchLibappHexFiles(ABI_PATHS, PRODUCT_AD_ENDPOINT,
                BLOCKED_PRODUCT_AD_ENDPOINT, "VTVGo product-ad endpoint") { path -> File(tempRoot, path) }
            val sentryCount = patchLibappHexFiles(ABI_PATHS, SENTRY_HOST,
                INVALID_SENTRY_HOST, "VTVGo Sentry DSN host") { path -> File(tempRoot, path) }

            assertEquals(1, adCount)
            assertEquals(1, sentryCount)
            assertEquals(originalSize, arm64.length())
            val patchedText = arm64.readBytes().toString(Charsets.US_ASCII)
            assertFalse(patchedText.contains(PRODUCT_AD_ENDPOINT))
            assertTrue(patchedText.contains(BLOCKED_PRODUCT_AD_ENDPOINT))
            assertFalse(patchedText.contains(SENTRY_HOST))
            assertTrue(patchedText.contains(INVALID_SENTRY_HOST))
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `patchLibappHexFiles rejects mismatched lengths, missing ABIs, and missing patterns`() {
        val tempRoot = Files.createTempDirectory("vtvgo-hex-err-").toFile()
        try {
            assertFailsWith<IllegalArgumentException> {
                patchLibappHexFiles(ABI_PATHS, "short", "much-longer", "mismatch test") { path -> File(tempRoot, path) }
            }

            assertFailsWith<PatchException> {
                patchLibappHexFiles(ABI_PATHS, PRODUCT_AD_ENDPOINT,
                    BLOCKED_PRODUCT_AD_ENDPOINT, "VTVGo product-ad endpoint") { path -> File(tempRoot, path) }
            }

            File(tempRoot, "lib/arm64-v8a/libapp.so").apply {
                parentFile.mkdirs()
                writeBytes("no-target-literal-here".toByteArray(Charsets.US_ASCII))
            }
            assertFailsWith<PatchException> {
                patchLibappHexFiles(ABI_PATHS, PRODUCT_AD_ENDPOINT,
                    BLOCKED_PRODUCT_AD_ENDPOINT, "VTVGo product-ad endpoint") { path -> File(tempRoot, path) }
            }
        } finally {
            tempRoot.deleteRecursively()
        }
    }
}
