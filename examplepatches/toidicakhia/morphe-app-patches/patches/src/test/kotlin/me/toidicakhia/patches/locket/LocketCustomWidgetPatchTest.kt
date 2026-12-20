package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import me.toidicakhia.patches.locket.widget.locketCustomWidgetPatch
import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketCustomWidgetPatchTest {

    private fun readFingerprintProp(fingerprint: Fingerprint, getterName: String): Any? {
        val method = Fingerprint::class.java.declaredMethods.firstOrNull {
            it.parameterCount == 0 && (it.name == getterName || it.name.startsWith("$getterName\$"))
        } ?: error("No getter matching $getterName on ${Fingerprint::class.java.name}")
        method.isAccessible = true
        return method.invoke(fingerprint)
    }

    @Test
    fun `patch metadata targets Locket widget category and is opt-in`() {
        assertEquals("Custom home screen widget", locketCustomWidgetPatch.name)
        assertFalse(locketCustomWidgetPatch.default)
        assertEquals(LocketCategories.WIDGET, locketCustomWidgetPatch.category)
        assertTrue(
            locketCustomWidgetPatch.compatibility?.contains(Constants.LOCKET_COMPATIBILITY) == true,
            "Patch must be compatible with LOCKET_COMPATIBILITY"
        )
    }

    @Test
    fun `widget render fingerprint matches Locket 2_5_2 urg_j signature`() {
        assertEquals("Lkug;", readFingerprintProp(LocketWidgetRenderFingerprint, "getDefiningClass"))
        assertEquals("j", readFingerprintProp(LocketWidgetRenderFingerprint, "getName"))
        assertEquals(
            listOf(
                "Landroid/os/Bundle;",
                "Lptg;",
                "Lctg;",
                "Landroid/app/PendingIntent;"
            ),
            readFingerprintProp(LocketWidgetRenderFingerprint, "getParameters")
        )
        assertEquals(
            "Landroid/widget/RemoteViews;",
            readFingerprintProp(LocketWidgetRenderFingerprint, "getReturnType")
        )
    }
}
