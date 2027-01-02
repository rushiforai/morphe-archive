package me.toidicakhia.patches.zalo

import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.ZALO_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.ZALO_COMPATIBILITY

class ZaloPatchesTest {

    private val allPatches: List<Patch> = listOf(
        zaloBypassSignatureCheckPatch,
        zaloDisableTelemetryPatch,
        zaloRemoveAdIdPermissionsPatch,
        zaloDisableRootDetectionPatch,
        zaloDisableForceUpdatePatch,
    )

    @Test
    fun `compatibility targets Zalo 26_12_02_r1 for XAPK and APKS bundles`() {
        listOf(ZALO_COMPATIBILITY, ZALO_APKS_COMPATIBILITY).forEach { compat ->
            assertEquals("Zalo", compat.name)
            assertEquals("com.zing.zalo", compat.packageName)
            assertEquals(setOf("d86efe151e09bf4ca8440cb3bfa0a81be2544f70c78587daf0266dfca2fa25df"), compat.signatures)
            val target = compat.targets.single()
            assertEquals("26.12.02.r1", target.version)
            assertTrue(assertNotNull(target.versionCodes).values.all { it == 261202911 })
            assertEquals(24, target.minSdk)
        }
        assertEquals(ApkFileType.XAPK, ZALO_COMPATIBILITY.apkFileType)
        assertEquals(ApkFileType.APKS, ZALO_APKS_COMPATIBILITY.apkFileType)
    }

    @Test
    fun `zalo patches are default-on and target Zalo`() {
        assertEquals(
            listOf(
                "Bypass signature check",
                "Disable analytics / telemetry",
                "Remove ad ID permissions",
                "Disable root detection",
                "Disable force update",
            ),
            allPatches.mapNotNull { it.name },
        )
        allPatches.forEach { patch ->
            assertNotNull(patch.description)
            val compat = assertNotNull(patch.compatibility)
            assertTrue(compat.any { it.packageName == "com.zing.zalo" }, "Expected ${patch.name} to target Zalo")
            assertTrue(patch.default, "Expected ${patch.name} to be on by default")
        }
    }

    @Test
    fun `telemetry metadata disables Firebase collection while keeping messaging out of scope`() {
        assertEquals("false", ZALO_TELEMETRY_META_DATA["firebase_data_collection_default_enabled"])
        assertEquals("false", ZALO_TELEMETRY_META_DATA["firebase_analytics_collection_enabled"])
        assertEquals("false", ZALO_TELEMETRY_META_DATA["firebase_crashlytics_collection_enabled"])
        assertEquals("false", ZALO_TELEMETRY_META_DATA["firebase_performance_collection_enabled"])
        assertEquals("true", ZALO_TELEMETRY_META_DATA["firebase_performance_collection_deactivated"])
        assertEquals("false", ZALO_TELEMETRY_META_DATA["firebase_sessions_enabled"])
        val description = zaloDisableTelemetryPatch.description.orEmpty()
        assertTrue(description.contains("Crashlytics"))
        assertTrue(description.contains("FCM"))
    }

    @Test
    fun `arm64 native patches rewrite the verification and exit helpers`() {
        val original = fakeNative(0x37c34, zaloNativePatches("arm64-v8a"))
        val patched = applyZaloNativePatches(original, "arm64-v8a")

        assertTrue(patched.copyOfRange(0x36960, 0x36968).contentEquals("00008052c0035fd6".hex()))
        assertTrue(patched.copyOfRange(0x36f24, 0x36f2c).contentEquals("20008052c0035fd6".hex()))
        assertTrue(patched.copyOfRange(0x37c2c, 0x37c30).contentEquals("c0035fd6".hex()))
        assertEquals(0, patched[0x36968].toInt())
        assertEquals(0, patched[0x37c30].toInt())
    }

    @Test
    fun `armv7 native patches rewrite the verification and exit helpers`() {
        val original = fakeNative(0x23d00, zaloNativePatches("armeabi-v7a"))
        val patched = applyZaloNativePatches(original, "armeabi-v7a")

        assertTrue(patched.copyOfRange(0x230c4, 0x230c8).contentEquals("00207047".hex()))
        assertTrue(patched.copyOfRange(0x234ac, 0x234b0).contentEquals("01207047".hex()))
        assertTrue(patched.copyOfRange(0x23ce0, 0x23ce2).contentEquals("7047".hex()))
        assertEquals(0, patched[0x23ce2].toInt())
    }

    @Test
    fun `native patcher rejects unexpected bytes and unknown builds`() {
        assertFailsWith<PatchException> {
            applyZaloNativePatches(ByteArray(0x37c34), "arm64-v8a")
        }
        assertFailsWith<PatchException> {
            applyZaloNativePatches(ByteArray(0x23d00), "armeabi-v7a")
        }
        assertFailsWith<PatchException> {
            patchZaloNativeUtils(ByteArray(16), "arm64-v8a")
        }
        assertFailsWith<PatchException> {
            patchZaloNativeUtils(ByteArray(16), "x86_64")
        }
    }

    private fun fakeNative(size: Int, patches: List<NativePatch>): ByteArray {
        val data = ByteArray(size)
        for (patch in patches) {
            System.arraycopy(patch.expected, 0, data, patch.offset, patch.expected.size)
        }
        return data
    }

    private fun String.hex(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
