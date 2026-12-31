package dev.jason.gboardpatches.patches.gboard.shared.accesspoint

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardAccessPointContributionsPatchTest {
    private val panelType = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;"
    private val reconcileDescriptor = "$panelType->o()V"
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

    @Test
    fun `setItems reconciles panel layout on every exit including early branch and is idempotent`() {
        val method = testMethod(
            panelType,
            "m",
            listOf("Ljava/util/List;"),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            4,
            "if-eqz p1, :done\ninvoke-direct {p0}, $panelType->h()V\n:done\nreturn-void",
        )

        method.applyAccessPointsPanelReconcileAfterListChange()

        val once = method.insnsList()
        assertEquals(1, once.count { it.isMethodReference(reconcileDescriptor) })
        val callIdx = once.indexOfFirst { it.isMethodReference(reconcileDescriptor) }
        assertEquals(Opcode.RETURN_VOID, once[callIdx + 1].opcode)
        val branch = once[0] as OffsetInstruction
        var addr = 0
        val addrs = once.map { ins -> addr.also { addr += ins.codeUnits } }
        assertEquals(addrs[callIdx], addrs[0] + branch.codeOffset)

        method.applyAccessPointsPanelReconcileAfterListChange()
        assertEquals(once.map { it.semanticShape() }, method.insnsList().map { it.semanticShape() })
    }

    @Test
    fun `clear reconciles panel layout before return and is idempotent`() {
        val method = testMethod(
            panelType,
            "l",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            3,
            "iget-object v0, p0, $panelType->a:Ljava/util/List;\nreturn-void",
        )

        method.applyAccessPointsPanelReconcileAfterListChange()

        val once = method.insnsList()
        assertEquals(1, once.count { it.isMethodReference(reconcileDescriptor) })
        val callIdx = once.indexOfFirst { it.isMethodReference(reconcileDescriptor) }
        assertEquals(Opcode.RETURN_VOID, once[callIdx + 1].opcode)

        method.applyAccessPointsPanelReconcileAfterListChange()
        assertEquals(once.map { it.semanticShape() }, method.insnsList().map { it.semanticShape() })
    }
}
