package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardShiftDeletePatchRegistryTest {
    @Test
    fun shiftDeleteIsAnIndependentDefaultEnabledPublicPatch() {
        assertEquals("Shift + Backspace Forward Delete", gboardShiftDeletePatch.name)
        assertTrue(gboardShiftDeletePatch.default)
        assertTrue(
            gboardShiftDeletePatch.description.orEmpty().contains(
                "Giữ Shift rồi nhấn Backspace để xóa ký tự sau con trỏ, giống phím Delete trên bàn phím máy tính.",
            ),
        )
        assertTrue(
            gboardShiftDeletePatch.description.orEmpty().contains(
                "Hold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.",
            ),
        )
        assertEquals(
            setOf("shift_backspace_forward_delete.dispatch"),
            GboardTargetAdmission.admittedContributionIdsByFeature["shift_backspace_forward_delete"],
        )
    }
}
