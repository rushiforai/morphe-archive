package dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardAccessPointsMenuPatchTest {
    private val barType = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;"
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val privateFinal = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value

    private fun buildStockBarInitMethod(registerCount: Int = 5): MutableMethod = testMethod(
        barType, "h", emptyList(), "V", publicFinal, registerCount,
        """
            iget-boolean v0, p0, $barType->F:Z
            const/4 v1, 0x1
            if-ne v0, v1, :modern
            return-void
            :modern
            iput-boolean v1, p0, $barType->F:Z
            const v2, 0x7f150009
            const v3, 0x7f150008
            return-void
        """,
    )

    private fun buildStockUpdateListMethod(registerCount: Int = 7): MutableMethod =
        testMethod("Lmwv;", "E", listOf("Ljava/util/List;"), "V", publicFinal, registerCount, "iget-object v0, p0, Lmwv;->j:Lmtb;\nreturn-void")

    @Test
    fun `applyMenu1853BarInit short-circuits AccessPointsBar h in legacy mode and rejects re-patching`() {
        val barInit = buildStockBarInitMethod()
        val updateList = buildStockUpdateListMethod()
        val stockCount = barInit.insnsList().size
        requireMenu1853BarShape(barInit, updateList)
        barInit.applyMenu1853BarInit()

        val insns = barInit.insnsList()
        assertEquals(stockCount + 4, insns.size)
        assertTrue(insns[0].isMethodReference(RuntimeAbiCatalog.abi(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_WANTS_LEGACY).reference))
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(4, (insns[2] as BuilderOffsetInstruction).target.location.index)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)
        assertTrue(insns[4].isFieldReference("$barType->F:Z"))
        assertThrows(IllegalStateException::class.java) { requireMenu1853BarShape(barInit, updateList) }
    }

    @Test
    fun `requireMenu1853BarShape fails closed on register drift or already-hooked controller`() {
        val hookedUpdate = buildStockUpdateListMethod().apply { addInstructions(0, "invoke-direct {p0}, Lmwv;->morpheSyncBarStyle()V") }
        val missingThemeInit = testMethod(barType, "h", emptyList(), "V", publicFinal, 5, "iget-boolean v0, p0, $barType->F:Z\nreturn-void")
        listOf(
            buildStockBarInitMethod(4) to buildStockUpdateListMethod(),
            buildStockBarInitMethod() to buildStockUpdateListMethod(6),
            buildStockBarInitMethod() to hookedUpdate,
            missingThemeInit to buildStockUpdateListMethod(),
        ).forEach { (bar, update) -> assertThrows(IllegalStateException::class.java) { requireMenu1853BarShape(bar, update) } }
    }

    @Test
    fun `bar and controller style sync helpers assemble cleanly with exact drag and visual-order restoration`() {
        val barClass = testMutableClassDef(barType, publicFinal)
        barClass.addHelperMethodIfMissing("morpheSyncMenuStyle", listOf("Z", "Z"), "V", publicFinal, 7, barSyncMenuStyleBody())
        val syncBar = barClass.methods.single { it.name == "morpheSyncMenuStyle" }
        val barInsns = syncBar.insnsList()
        assertEquals(7, syncBar.implementation!!.registerCount)
        assertEquals(Opcode.IF_EQ, barInsns[1].opcode)
        val barCalls = barInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.map { "${it.definingClass}->${it.name}" }.toSet()
        listOf("$barType->ae", "$barType->T", "Lmyh;->h", "Lmyh;->j", "Lmzb;->a", "Landroid/view/ContextThemeWrapper;->setTheme", "$barType->k", "$barType->l", "$barType->m", "$barType->Z", "$barType->q")
            .forEach { assertTrue(it in barCalls) }
        val barLiterals = barInsns.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.toSet()
        assertTrue(0x7f150008 in barLiterals && 0x7f150009 in barLiterals)

        val controllerClass = testMutableClassDef("Lmwv;", publicFinal)
        controllerClass.addHelperMethodIfMissing("morpheSyncBarStyle", emptyList(), "V", privateFinal, 5, controllerSyncBarStyleBody())
        controllerClass.addHelperMethodIfMissing("morpheRefreshMenuBody", emptyList(), "V", privateFinal, 5, menuRefreshBody())
        val syncCtrl = controllerClass.methods.single { it.name == "morpheSyncBarStyle" }
        val ctrlInsns = syncCtrl.insnsList()
        assertTrue("controllerSyncBarStyleBody must invert wantsLegacy() via xor-int/lit8", ctrlInsns.any { it.opcode == Opcode.XOR_INT_LIT8 })
        val ctrlCalls = ctrlInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.map { "${it.definingClass}->${it.name}" }.toSet()
        assertTrue("$barType->morpheSyncMenuStyle" in ctrlCalls && "Lmxb;->L" in ctrlCalls && "Lmwv;->o" in ctrlCalls)

        val refresh = controllerClass.methods.single { it.name == "morpheRefreshMenuBody" }
        val refreshInsns = refresh.insnsList()
        val syncIdx = refreshInsns.indexOfFirst { it.isMethodReference("Lmwv;->morpheSyncBarStyle()V") }
        val rReadIdx = refreshInsns.indexOfFirst { it.isFieldReference("Lmwv;->r:Z") }
        assertTrue("morpheRefreshMenuBody must sync bar style before skipping full-screen keyboard mode", syncIdx in 1 until rReadIdx)
        assertEquals(1, refresh.implementation!!.tryBlocks.size)
    }

    @Test
    fun `helper metadata accepts exception blocks already supplied by newer patcher`() {
        val body = """
            :start
            const/4 v0, 0x0
            :end
            return-void
            .catch Ljava/lang/Throwable; {:start .. :end} :failed
            :failed
            move-exception v0
            throw v0
        """.trimIndent()
        val method = testMethod("Lcom/example/Host;", "safeRefresh", emptyList(), "V", publicFinal, 2, body)
        val impl = method.implementation!!
        if (impl.tryBlocks.isEmpty()) {
            impl.addCatch("Ljava/lang/Throwable;", impl.newLabelForIndex(0), impl.newLabelForIndex(1), impl.newLabelForIndex(2))
        }
        assertEquals(1, impl.tryBlocks.size)

        method.retainHelperExceptionMetadata(body)

        assertEquals(1, impl.tryBlocks.size)
    }
}
