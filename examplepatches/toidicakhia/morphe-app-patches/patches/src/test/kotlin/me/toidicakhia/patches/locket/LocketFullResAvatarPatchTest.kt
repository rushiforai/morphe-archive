package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import me.toidicakhia.patches.locket.ui.locketFullResAvatarPatch
import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketFullResAvatarPatchTest {

    private fun readFingerprintProp(fingerprint: Fingerprint, getterName: String): Any? {
        val method = Fingerprint::class.java.declaredMethods.firstOrNull {
            it.parameterCount == 0 && (it.name == getterName || it.name.startsWith("$getterName\$"))
        } ?: error("No getter matching $getterName on ${Fingerprint::class.java.name}")
        method.isAccessible = true
        return method.invoke(fingerprint)
    }

    @Test
    fun `patch metadata targets Locket appearance category and is enabled by default`() {
        assertEquals("Full-res avatar viewer & save", locketFullResAvatarPatch.name)
        assertTrue(locketFullResAvatarPatch.default)
        assertEquals(LocketCategories.APPEARANCE, locketFullResAvatarPatch.category)
        assertTrue(
            locketFullResAvatarPatch.compatibility?.contains(Constants.LOCKET_COMPATIBILITY) == true,
            "Patch must be compatible with LOCKET_COMPATIBILITY"
        )
    }

    @Test
    fun `avatar composable fingerprint matches Locket 2_5_1 ud7_k signature`() {
        assertEquals("Lud7;", readFingerprintProp(LocketAvatarComposableFingerprint, "getDefiningClass"))
        assertEquals("k", readFingerprintProp(LocketAvatarComposableFingerprint, "getName"))
        assertEquals(
            listOf(
                "Ljava/lang/String;",
                "F",
                "J",
                "Lm3a;",
                "F",
                "Ljava/util/List;",
                "F",
                "La76;",
                "J",
                "Lgm6;",
                "Lyn6;",
                "I",
                "I"
            ),
            readFingerprintProp(LocketAvatarComposableFingerprint, "getParameters")
        )
        assertEquals("V", readFingerprintProp(LocketAvatarComposableFingerprint, "getReturnType"))
    }

    @Test
    fun `remote image composable fingerprint matches Locket 2_5_1 xu9_e signature`() {
        assertEquals("Lxu9;", readFingerprintProp(LocketRemoteImageComposableFingerprint, "getDefiningClass"))
        assertEquals("e", readFingerprintProp(LocketRemoteImageComposableFingerprint, "getName"))
        assertEquals(
            listOf(
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Lm3a;",
                "Lkotlin/jvm/functions/Function0;",
                "Z",
                "Lqk3;",
                "I",
                "Z",
                "Ljava/lang/Integer;",
                "Lkotlin/jvm/functions/Function0;",
                "Z",
                "Ls08;",
                "Lyn6;",
                "I",
                "I",
                "I"
            ),
            readFingerprintProp(LocketRemoteImageComposableFingerprint, "getParameters")
        )
        assertEquals("V", readFingerprintProp(LocketRemoteImageComposableFingerprint, "getReturnType"))
    }
}
