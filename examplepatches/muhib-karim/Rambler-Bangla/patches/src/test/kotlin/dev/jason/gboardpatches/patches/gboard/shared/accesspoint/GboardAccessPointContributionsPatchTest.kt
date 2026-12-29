package dev.jason.gboardpatches.patches.gboard.shared.accesspoint

import com.android.tools.smali.dexlib2.AccessFlags
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardAccessPointContributionsPatchTest {
    private val panelType = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;"
    private val runtimeDescriptor = RuntimeAbiCatalog.abi(
        RuntimeCallId.ACCESS_POINT_VISIBILITY_RUNTIME_ON_PANEL_LAYOUT
    ).reference

    @Test
    fun `panel layout delegate hides the edit button before stock reconciliation and is idempotent`() {
        val method = testMethod(
            panelType,
            "o",
            emptyList(),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            4,
            "iget-object v0, p0, $panelType->f:Landroid/view/View;\nreturn-void",
        )

        method.applyAccessPointsPanelLayoutDelegate()

        val once = method.insnsList()
        assertEquals(1, once.count { it.isMethodReference(runtimeDescriptor) })
        assertTrue(once[0].isMethodReference(runtimeDescriptor))
        assertTrue(once.any { it.isFieldReference("$panelType->f:Landroid/view/View;") })

        method.applyAccessPointsPanelLayoutDelegate()
        assertEquals(once.map { it.semanticShape() }, method.insnsList().map { it.semanticShape() })
    }
}
