package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.locket.camera.locketMomentDraftsPatch
import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LocketMomentDraftsPatchTest {

    private fun readFingerprintProp(fingerprint: Fingerprint, getterName: String): Any? {
        val method = Fingerprint::class.java.declaredMethods.firstOrNull {
            it.parameterCount == 0 && (it.name == getterName || it.name.startsWith("$getterName\$"))
        } ?: error("No getter matching $getterName on ${Fingerprint::class.java.name}")
        method.isAccessible = true
        return method.invoke(fingerprint)
    }

    @Test
    fun `patch metadata targets Locket camera category and is enabled by default`() {
        assertEquals("Moment drafts", locketMomentDraftsPatch.name)
        assertTrue(locketMomentDraftsPatch.default)
        assertEquals(LocketCategories.CAMERA, locketMomentDraftsPatch.category)
        assertTrue(
            locketMomentDraftsPatch.compatibility?.contains(Constants.LOCKET_COMPATIBILITY) == true,
            "Patch must be compatible with LOCKET_COMPATIBILITY"
        )
        assertTrue(
            locketCameraControlsPatch in locketMomentDraftsPatch.dependencies,
            "Moment drafts must depend on locketCameraControlsPatch"
        )
    }

    @Test
    fun `capture view-model init fingerprint matches Locket 2_5_1 pm2 ctor`() {
        assertEquals(
            "Lpm2;",
            readFingerprintProp(LocketCaptureViewModelInitFingerprint, "getDefiningClass")
        )
        assertEquals(
            "<init>",
            readFingerprintProp(LocketCaptureViewModelInitFingerprint, "getName")
        )
        assertEquals(
            listOf("Lwn4;", "Lvo0;", "Lf32;", "Lmc4;", "Ls62;"),
            readFingerprintProp(LocketCaptureViewModelInitFingerprint, "getParameters")
        )
        assertEquals(
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            readFingerprintProp(LocketCaptureViewModelInitFingerprint, "getAccessFlags")
        )
        // Morphe Fingerprint normalizes returnType == "V" to null when AccessFlags.CONSTRUCTOR is set.
        assertNull(readFingerprintProp(LocketCaptureViewModelInitFingerprint, "getReturnType"))
    }

    @Test
    fun `main activity onResume fingerprint targets MainActivity onResume for draft overlay attach`() {
        assertEquals(
            "Lcom/locket/app/MainActivity;",
            readFingerprintProp(LocketMainActivityOnResumeFingerprint, "getDefiningClass")
        )
        assertEquals(
            "onResume",
            readFingerprintProp(LocketMainActivityOnResumeFingerprint, "getName")
        )
        assertEquals(
            emptyList<String>(),
            readFingerprintProp(LocketMainActivityOnResumeFingerprint, "getParameters")
        )
        assertEquals(
            "V",
            readFingerprintProp(LocketMainActivityOnResumeFingerprint, "getReturnType")
        )
        assertEquals(
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            readFingerprintProp(LocketMainActivityOnResumeFingerprint, "getAccessFlags")
        )
    }

    @Test
    fun `camera control visibility fingerprint targets Locket 2_5_1 x02 visibility hook`() {
        assertEquals(
            "Lx02;",
            readFingerprintProp(LocketCameraControlVisibilityFingerprint, "getDefiningClass")
        )
        assertEquals(
            "a",
            readFingerprintProp(LocketCameraControlVisibilityFingerprint, "getName")
        )
        assertEquals(
            listOf("Z", "Lm3a;", "Z", "Lmb3;", "Lyn6;", "I", "I"),
            readFingerprintProp(LocketCameraControlVisibilityFingerprint, "getParameters")
        )
        assertEquals(
            "V",
            readFingerprintProp(LocketCameraControlVisibilityFingerprint, "getReturnType")
        )
        assertEquals(
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            readFingerprintProp(LocketCameraControlVisibilityFingerprint, "getAccessFlags")
        )
    }
}
