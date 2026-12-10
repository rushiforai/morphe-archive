// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoToolkitPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for consolidated VideoToolkitPatch and EnableCameraRollVideoUpload

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.gold.locketGoldPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VideoToolkitPatchTest {

    @Test
    fun `patch declares metadata compatibility category options and gold plus spoof dependencies`() {
        assertEquals("Video upload & export toolkit", videoToolkitPatch.name)
        assertTrue(videoToolkitPatch.default)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, videoToolkitPatch.category)
        assertEquals(1, videoToolkitPatch.compatibility?.size)
        assertEquals("com.locket.Locket", videoToolkitPatch.compatibility?.single()?.packageName)
        assertEquals(3, videoToolkitPatch.dependencies.size)
        assertTrue(spoofSignaturePatch in videoToolkitPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in videoToolkitPatch.dependencies)
        assertTrue(locketGoldPatch in videoToolkitPatch.dependencies)

        assertEquals(
            setOf("maxVideoSizeMiB", "defaultVideoSpeed", "muteExportAudio"),
            videoToolkitPatch.options.keys,
        )
        val sizeOption = checkNotNull(videoToolkitPatch.options["maxVideoSizeMiB"])
        assertEquals(512, sizeOption.default)
        assertTrue(sizeOption.required)

        @Suppress("UNCHECKED_CAST")
        val speedOption = checkNotNull(videoToolkitPatch.options["defaultVideoSpeed"] as? Option<String?>)
        assertEquals("1.0", speedOption.default)
        assertFalse(speedOption.required)
        assertEquals(VALID_VIDEO_SPEED_PRESETS, speedOption.values?.values?.toSet())
        val prevSpeed = speedOption.value
        try {
            speedOption.value = null
            assertEquals(null, speedOption.value)
            speedOption.value = "2.0"
            assertEquals("2.0", speedOption.value)
            assertFailsWith<Exception> { speedOption.value = "3.0" }
        } finally {
            speedOption.value = prevSpeed
        }

        val muteOption = checkNotNull(videoToolkitPatch.options["muteExportAudio"])
        assertEquals(false, muteOption.default)
        assertFalse(muteOption.required)
    }

    @Test
    fun `enable camera roll video upload rewrites all three stages and composes cleanly`() {
        val fixture = buildSyntheticVideoBundle()
        val result = HermesPatcher.patch(
            bundle = fixture.bytes,
            mutations = listOf(
                HermesMutation.EnableCameraRollVideoUpload(),
                HermesMutation.FunctionEarlyReturn(
                    functionName = "extraGuard",
                    replacement = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_TRUE, 0, HbcOpcodes.OP_RET, 0),
                ),
            ),
        )

        assertEquals(5, result.appliedSites.size)
        val patched = result.bytes
        assertTrue(patched.size > fixture.bytes.size)
        assertEquals(patched.size.toLong(), HbcTestFixtures.u32Le(patched, 0x20))
        HbcTestFixtures.assertValidSha1Footer(patched)

        // Stage A: MediaTypeOptions.Images rewritten to All.
        val mediaTypeSite = result.appliedSites[0]
        assertEquals(fixture.useCameraRollInitIdx, mediaTypeSite.functionIndex)
        val patchedMediaTypeId = when (mediaTypeSite.byteCount) {
            1 -> patched[mediaTypeSite.patchOffset].toInt() and 0xff
            2 -> HbcTestFixtures.u16Le(patched, mediaTypeSite.patchOffset)
            4 -> HbcTestFixtures.i32Le(patched, mediaTypeSite.patchOffset)
            else -> throw AssertionError("Unexpected operand width ${mediaTypeSite.byteCount}")
        }
        assertEquals(fixture.strId("All"), patchedMediaTypeId)

        // Stage B1: pre-transcode maxFileSizeBytes raised to 512 MiB.
        val maxSizeSite = result.appliedSites[1]
        assertEquals(fixture.openCameraRollIdx, maxSizeSite.functionIndex)
        assertEquals(HermesMutation.DEFAULT_VIDEO_PICKER_MAX_FILE_BYTES, HbcTestFixtures.i32Le(patched, maxSizeSite.patchOffset))

        // Stage B2: openCameraRoll 16-byte in-place replacement uses safe scratch register and bumped read cache.
        val fileTypeSite = result.appliedSites[2]
        assertEquals(16, fileTypeSite.byteCount)
        assertEquals(HbcOpcodes.OP_LOAD_CONST_STRING, patched[fileTypeSite.patchOffset])
        val tagScratch = fileTypeSite.register
        assertEquals(HbcOpcodes.OP_GET_BY_ID_SHORT, patched[fileTypeSite.patchOffset + 4])
        assertEquals(tagScratch, patched[fileTypeSite.patchOffset + 5].toInt() and 0xff)
        assertEquals(fixture.strId("type"), patched[fileTypeSite.patchOffset + 8].toInt() and 0xff)
        assertEquals(HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, patched[fileTypeSite.patchOffset + 9])
        assertEquals(fixture.strId("fileType"), patched[fileTypeSite.patchOffset + 12].toInt() and 0xff)
        val openCamHeaderW3 = HbcTestFixtures.i32Le(patched, HbcDocument.HEADER_SIZE + fixture.openCameraRollIdx * 16 + 12)
        assertEquals(3, (openCamHeaderW3 ushr 8) and 0xff)

        // Stage C: Home onSuccess relocated to 4-byte aligned EOF before SHA-1 footer with frameSize >= 16.
        val onSuccessSite = result.appliedSites[3]
        assertEquals(fixture.onSuccessIdx, onSuccessSite.functionIndex)
        assertEquals(0, onSuccessSite.patchOffset and 3)
        assertTrue(onSuccessSite.patchOffset >= fixture.bytes.size - HbcDocument.SHA1_SIZE)
        assertTrue(onSuccessSite.register >= 16)

        val onSuccessHdrOff = HbcDocument.HEADER_SIZE + fixture.onSuccessIdx * 16
        assertEquals(onSuccessSite.patchOffset, HbcTestFixtures.i32Le(patched, onSuccessHdrOff) and 0x1ffffff)
        assertEquals(onSuccessSite.byteCount, HbcTestFixtures.i32Le(patched, onSuccessHdrOff + 4) and 0x7fff)
        assertEquals(onSuccessSite.register, (HbcTestFixtures.i32Le(patched, onSuccessHdrOff + 8) ushr 25) and 0x7f)

        assertEquals(HbcOpcodes.OP_LOAD_PARAM, patched[onSuccessSite.patchOffset])
        assertEquals(1, patched[onSuccessSite.patchOffset + 2].toInt() and 0xff)

        val extraSite = result.appliedSites[4]
        assertEquals(fixture.extraGuardIdx, extraSite.functionIndex)
        assertNotEquals(0, extraSite.byteCount)
    }

    @Test
    fun `enable camera roll video upload rejects missing anchor string`() {
        val fixture = buildSyntheticVideoBundle(omitString = "Home-onRecordingFinished")
        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(fixture.bytes, HermesMutation.EnableCameraRollVideoUpload())
        }
    }

    @Test
    fun `enable camera roll video upload fails closed when onSuccess carries exception handlers`() {
        val fixture = buildSyntheticVideoBundle(onSuccessFlags = 0x0d)
        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(fixture.bytes, HermesMutation.EnableCameraRollVideoUpload())
        }
    }

    @Test
    fun `enable camera roll video upload fails closed on ambiguous MediaTypeOptions site`() {
        val fixture = buildSyntheticVideoBundle(duplicateStageA = true)
        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(fixture.bytes, HermesMutation.EnableCameraRollVideoUpload())
        }
    }

    @Test
    fun `non positive maxFileSizeBytes fails fast`() {
        assertFailsWith<IllegalArgumentException> {
            HermesMutation.EnableCameraRollVideoUpload(maxFileSizeBytes = 0)
        }
    }

    @Test
    fun `refreshes relocated function offsets when subsequent mutation targets relocated closure in same batch`() {
        val fixture = buildSyntheticVideoBundle()
        val guard = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x00, HbcOpcodes.OP_RET, 0x00)
        val result = HermesPatcher.patch(
            bundle = fixture.bytes,
            mutations = listOf(
                HermesMutation.EnableCameraRollVideoUpload(),
                HermesMutation.FunctionEarlyReturn(
                    functionName = "",
                    replacement = guard,
                    requiredStrings = listOf("MEDIA_PROCESSING", "startLoading"),
                ),
            ),
        )

        val relocSite = result.appliedSites[3]
        val followUpSite = result.appliedSites[4]
        assertEquals(fixture.onSuccessIdx, followUpSite.functionIndex)
        assertEquals(relocSite.patchOffset, followUpSite.patchOffset)
        assertContentEquals(guard, result.bytes.copyOfRange(relocSite.patchOffset, relocSite.patchOffset + guard.size))
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    private class BundleFixture(
        val bytes: ByteArray,
        val stringMap: Map<String, Int>,
        val useCameraRollInitIdx: Int,
        val openCameraRollIdx: Int,
        val onSuccessIdx: Int,
        val extraGuardIdx: Int,
    ) {
        fun strId(value: String): Int = stringMap.getValue(value)
    }

    private fun buildSyntheticVideoBundle(
        omitString: String? = null,
        onSuccessFlags: Int = 0x05,
        duplicateStageA: Boolean = false,
    ): BundleFixture {
        val allStrings = listOf(
            "", "?anon_0_", "Home", "useCameraRoll", "getFileSize", "MediaTypeOptions",
            "Images", "All", "mediaTypes", "requestMediaLibraryPermissionsAsync",
            "launchImageLibraryAsync", "too_large_file_error_message",
            "useCameraRoll - openCameraRoll", "MediaTypes", "cameraRollImage", "type",
            "fileType", "uri", "onSuccess", "reset", "current", "startLoading",
            "HomeCaptureStage", "MEDIA_PROCESSING", "onRecordingFinished",
            "generateCroppedVideo", "Home-onRecordingFinished", "video_recording_error",
            "video", "replace", "file://", "extraGuard",
        ).filter { it != omitString }

        val ids = HashMap<String, Int>(allStrings.size * 2)
        allStrings.forEachIndexed { idx, s -> ids[s] = idx }
        fun id(s: String): Int = ids[s] ?: 0
        fun ByteArrayOutputStream.u16(v: Int) { write(v and 0xff); write((v ushr 8) and 0xff) }
        fun ByteArrayOutputStream.i32(v: Int) {
            write(v and 0xff); write((v ushr 8) and 0xff); write((v ushr 16) and 0xff); write((v ushr 24) and 0xff)
        }

        val useCameraRollInitCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, id("useCameraRoll").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 1, id("getFileSize").toByte(), 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 0, id("MediaTypeOptions").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 3, 1, id("Images").toByte(),
            HbcOpcodes.OP_PUT_BY_ID, 4, 3, 0, id("mediaTypes").toByte(), 0,
            HbcOpcodes.OP_RET, 0,
        )

        val openCameraRollCode = ByteArrayOutputStream().apply {
            for (name in listOf("requestMediaLibraryPermissionsAsync", "launchImageLibraryAsync", "too_large_file_error_message", "useCameraRoll - openCameraRoll")) {
                write(HbcOpcodes.OP_LOAD_CONST_STRING.toInt()); write(0); u16(id(name))
            }
            write(HbcOpcodes.OP_LOAD_CONST_INT.toInt()); write(6); i32(104_857_600)
            write(HbcOpcodes.OP_JGREATER.toInt()); write(6); write(7); write(6)
            write(HbcOpcodes.OP_LOAD_CONST_ZERO.toInt()); write(0)
            write(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT.toInt()); write(9); write(8); write(6)
            write(HbcOpcodes.OP_GET_BY_ID.toInt()); write(9); write(9); write(1); u16(id("MediaTypes"))
            write(HbcOpcodes.OP_GET_BY_ID.toInt()); write(9); write(9); write(2); u16(id("cameraRollImage"))
            write(HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT.toInt()); write(6); write(9); write(id("type"))
            write(HbcOpcodes.OP_GET_BY_ID_SHORT.toInt()); write(9); write(10); write(2); write(id("uri"))
            write(HbcOpcodes.OP_RET.toInt()); write(6)
        }.toByteArray()

        val homeCode = ByteArrayOutputStream().apply {
            write(HbcOpcodes.OP_CREATE_ENVIRONMENT.toInt()); write(11)
            write(HbcOpcodes.OP_CREATE_CLOSURE.toInt()); write(2); write(11); u16(3)
            write(HbcOpcodes.OP_CALL3.toInt()); write(4); write(5); write(6); write(2); write(7)
            write(HbcOpcodes.OP_GET_BY_ID_SHORT.toInt()); write(5); write(6); write(0); write(id("useCameraRoll"))
            write(HbcOpcodes.OP_NEW_OBJECT.toInt()); write(1)
            write(HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT.toInt()); write(1); write(4); write(id("onSuccess"))
            write(HbcOpcodes.OP_CREATE_CLOSURE.toInt()); write(8); write(11); u16(4)
            write(HbcOpcodes.OP_RET.toInt()); write(0)
        }.toByteArray()

        val onSuccessCode = ByteArrayOutputStream().apply {
            write(HbcOpcodes.OP_GET_ENVIRONMENT.toInt()); write(1); write(0)
            write(HbcOpcodes.OP_LOAD_CONST_UNDEFINED.toInt()); write(0)
            write(HbcOpcodes.OP_LOAD_CONST_STRING.toInt()); write(2); u16(id(""))
            write(HbcOpcodes.OP_LOAD_CONST_STRING.toInt()); write(2); u16(id("reset"))
            write(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT.toInt()); write(2); write(1); write(14)
            write(HbcOpcodes.OP_GET_BY_ID_SHORT.toInt()); write(3); write(2); write(1); write(id("current"))
            write(HbcOpcodes.OP_LOAD_CONST_NULL.toInt()); write(2)
            write(HbcOpcodes.OP_JEQUAL.toInt()); write(13); write(3); write(2)
            write(HbcOpcodes.OP_GET_BY_ID_SHORT.toInt()); write(2); write(3); write(2); write(id("startLoading"))
            write(HbcOpcodes.OP_CALL1.toInt()); write(2); write(2); write(3)
            write(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT.toInt()); write(2); write(1); write(65)
            write(HbcOpcodes.OP_GET_ENVIRONMENT.toInt()); write(1); write(1)
            write(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT.toInt()); write(1); write(1); write(29)
            write(HbcOpcodes.OP_GET_BY_ID_SHORT.toInt()); write(1); write(1); write(3); write(id("HomeCaptureStage"))
            write(HbcOpcodes.OP_GET_BY_ID_SHORT.toInt()); write(1); write(1); write(4); write(id("MEDIA_PROCESSING"))
            write(HbcOpcodes.OP_CALL2.toInt()); write(1); write(2); write(0); write(1)
            write(HbcOpcodes.OP_RET.toInt()); write(0)
        }.toByteArray()

        val wrapperCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 1, HbcOpcodes.OP_CREATE_CLOSURE, 2, 1, 5, 0, HbcOpcodes.OP_RET, 2)
        val factoryCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 2,
            HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE, 1, 0, 6, 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 0, 0, 8, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val genWrapperCode = byteArrayOf(HbcOpcodes.OP_CREATE_GENERATOR, 0, 0, 7, 0, HbcOpcodes.OP_RET, 0)
        val genBodyCode = ByteArrayOutputStream().apply {
            write(HbcOpcodes.OP_GET_ENVIRONMENT.toInt()); write(1); write(3)
            for (s in listOf("generateCroppedVideo", "Home-onRecordingFinished", "video_recording_error")) {
                write(HbcOpcodes.OP_LOAD_CONST_STRING.toInt()); write(0); u16(id(s))
            }
            write(HbcOpcodes.OP_RET.toInt()); write(0)
        }.toByteArray()

        val functions = mutableListOf(
            SyntheticFunction(nameId = id(""), code = useCameraRollInitCode, frameSize = 13, readCacheCount = 1, flags = 0x05),
            SyntheticFunction(nameId = id("?anon_0_"), code = openCameraRollCode, frameSize = 20, readCacheCount = 2, flags = 0x06),
            SyntheticFunction(nameId = id("Home"), code = homeCode, frameSize = 20, readCacheCount = 1, flags = 0x05),
            SyntheticFunction(nameId = id(""), code = onSuccessCode, frameSize = 13, readCacheCount = 4, flags = onSuccessFlags),
            SyntheticFunction(nameId = id(""), code = wrapperCode, frameSize = 12, readCacheCount = 1, flags = 0x05),
            SyntheticFunction(nameId = id(""), code = factoryCode, frameSize = 12, readCacheCount = 1, flags = 0x06),
            SyntheticFunction(nameId = id(""), code = genWrapperCode, frameSize = 12, readCacheCount = 1, flags = 0x06),
            SyntheticFunction(nameId = id("?anon_0_"), code = genBodyCode, frameSize = 12, readCacheCount = 1, flags = 0x06),
            SyntheticFunction(nameId = id("onRecordingFinished"), code = byteArrayOf(HbcOpcodes.OP_RET, 0), frameSize = 12, readCacheCount = 1, flags = 0x05),
            SyntheticFunction(nameId = id("extraGuard"), code = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_FALSE, 0, HbcOpcodes.OP_RET, 0), frameSize = 10, readCacheCount = 1, flags = 0x05),
        )
        if (duplicateStageA) {
            functions.add(SyntheticFunction(nameId = id(""), code = useCameraRollInitCode, frameSize = 13, readCacheCount = 1, flags = 0x05))
        }

        return BundleFixture(
            bytes = HbcTestFixtures.buildBundle(strings = allStrings, functions = functions),
            stringMap = ids,
            useCameraRollInitIdx = 0,
            openCameraRollIdx = 1,
            onSuccessIdx = 3,
            extraGuardIdx = 9,
        )
    }
}
