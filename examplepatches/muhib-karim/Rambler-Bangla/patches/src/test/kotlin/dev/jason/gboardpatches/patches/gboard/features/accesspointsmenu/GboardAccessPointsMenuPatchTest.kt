package dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.jason.gboardpatches.patches.gboard.shared.addHelperMethodIfMissing
import dev.jason.gboardpatches.patches.gboard.shared.isFieldReference
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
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

    private fun buildStockBarInitMethod(registerCount: Int = 5): MutableMethod {
        val method = ImmutableMethod(
            barType,
            "h",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(registerCount),
        ).toMutable()
        method.addInstructions(
            0,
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
            """.trimIndent(),
        )
        return method
    }

    private fun buildStockUpdateListMethod(registerCount: Int = 7): MutableMethod {
        val method = ImmutableMethod(
            "Lmwv;",
            "E",
            listOf(ImmutableMethodParameter("Ljava/util/List;", emptySet(), null)),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(registerCount),
        ).toMutable()
        method.addInstructions(
            0,
            """
                iget-object v0, p0, Lmwv;->j:Lmtb;
                return-void
            """.trimIndent(),
        )
        return method
    }

    private fun emptyClass(type: String): MutableClass = MutableClass(
        ImmutableClassDef(
            type,
            publicFinal,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            emptyList(),
        ),
    )

    @Test
    fun `applyMenu1853BarInit short-circuits AccessPointsBar h in legacy mode and rejects re-patching`() {
        val barInit = buildStockBarInitMethod()
        val updateList = buildStockUpdateListMethod()
        val stockCount = barInit.implementation!!.instructions.size

        requireMenu1853BarShape(barInit, updateList)
        barInit.applyMenu1853BarInit()

        val insns = barInit.implementation!!.instructions
        assertEquals(stockCount + 4, insns.size)
        assertTrue(
            insns[0].isMethodReference(
                RuntimeAbiCatalog.abi(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_WANTS_LEGACY).reference,
            ),
        )
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        val branch = insns[2] as BuilderOffsetInstruction
        assertEquals(4, branch.target.location.index)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)
        assertTrue(insns[4].isFieldReference("$barType->F:Z"))

        assertThrows(IllegalStateException::class.java) {
            requireMenu1853BarShape(barInit, updateList)
        }
    }

    @Test
    fun `requireMenu1853BarShape fails closed on register drift or already-hooked controller`() {
        assertThrows(IllegalStateException::class.java) {
            requireMenu1853BarShape(buildStockBarInitMethod(registerCount = 4), buildStockUpdateListMethod())
        }
        assertThrows(IllegalStateException::class.java) {
            requireMenu1853BarShape(buildStockBarInitMethod(), buildStockUpdateListMethod(registerCount = 6))
        }
        val hookedUpdate = buildStockUpdateListMethod().apply {
            addInstructions(0, "invoke-direct {p0}, Lmwv;->morpheSyncBarStyle()V")
        }
        assertThrows(IllegalStateException::class.java) {
            requireMenu1853BarShape(buildStockBarInitMethod(), hookedUpdate)
        }
        val missingThemeInit = ImmutableMethod(
            barType,
            "h",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-boolean v0, p0, $barType->F:Z
                    return-void
                """.trimIndent(),
            )
        }
        assertThrows(IllegalStateException::class.java) {
            requireMenu1853BarShape(missingThemeInit, buildStockUpdateListMethod())
        }
    }

    @Test
    fun `bar and controller style sync helpers assemble cleanly with exact drag and visual-order restoration`() {
        val barClass = emptyClass(barType)
        barClass.addHelperMethodIfMissing(
            "morpheSyncMenuStyle",
            listOf("Z", "Z"),
            "V",
            publicFinal,
            7,
            barSyncMenuStyleBody(),
        )
        val syncBar = barClass.methods.single { it.name == "morpheSyncMenuStyle" }
        val barInsns = syncBar.implementation!!.instructions
        assertEquals(7, syncBar.implementation!!.registerCount)
        assertEquals(Opcode.IF_EQ, barInsns[1].opcode)
        val barCalls = barInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .map { "${it.definingClass}->${it.name}" }
            .toSet()
        assertTrue("$barType->ae" in barCalls)
        assertTrue("$barType->T" in barCalls)
        assertTrue("Lmyh;->h" in barCalls)
        assertTrue("Lmyh;->j" in barCalls)
        assertTrue("Lmzb;->a" in barCalls)
        assertTrue("Landroid/view/ContextThemeWrapper;->setTheme" in barCalls)
        assertTrue("$barType->k" in barCalls)
        assertTrue("$barType->l" in barCalls)
        assertTrue("$barType->m" in barCalls)
        assertTrue("$barType->Z" in barCalls)
        assertTrue("$barType->q" in barCalls)
        val barLiterals = barInsns.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.toSet()
        assertTrue(0x7f150008 in barLiterals)
        assertTrue(0x7f150009 in barLiterals)

        val controllerClass = emptyClass("Lmwv;")
        controllerClass.addHelperMethodIfMissing(
            "morpheSyncBarStyle",
            emptyList(),
            "V",
            privateFinal,
            5,
            controllerSyncBarStyleBody(),
        )
        controllerClass.addHelperMethodIfMissing(
            "morpheRefreshMenuBody",
            emptyList(),
            "V",
            privateFinal,
            5,
            menuRefreshBody(),
        )
        val syncCtrl = controllerClass.methods.single { it.name == "morpheSyncBarStyle" }
        val ctrlInsns = syncCtrl.implementation!!.instructions
        assertTrue("controllerSyncBarStyleBody must invert wantsLegacy() via xor-int/lit8",
            ctrlInsns.any { it.opcode == Opcode.XOR_INT_LIT8 })
        val ctrlCalls = ctrlInsns
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .map { "${it.definingClass}->${it.name}" }
            .toSet()
        assertTrue("$barType->morpheSyncMenuStyle" in ctrlCalls)
        assertTrue("Lmxb;->L" in ctrlCalls)
        assertTrue("Lmwv;->o" in ctrlCalls)

        val refresh = controllerClass.methods.single { it.name == "morpheRefreshMenuBody" }
        val refreshInsns = refresh.implementation!!.instructions
        val syncIdx = refreshInsns.indexOfFirst { it.isMethodReference("Lmwv;->morpheSyncBarStyle()V") }
        val rReadIdx = refreshInsns.indexOfFirst { it.isFieldReference("Lmwv;->r:Z") }
        assertTrue("morpheRefreshMenuBody must sync bar style before skipping full-screen keyboard mode", syncIdx in 1 until rReadIdx)
        assertEquals(1, refresh.implementation!!.tryBlocks.size)
    }
}
