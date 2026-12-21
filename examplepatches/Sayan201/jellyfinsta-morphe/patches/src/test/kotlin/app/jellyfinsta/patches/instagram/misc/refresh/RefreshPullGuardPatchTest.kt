/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.refresh

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RefreshPullGuardPatchTest {
    private fun instanceMethod(
        definingClass: String,
        name: String,
        params: List<String>,
        returnType: String = "V",
        registers: Int = 6,
        body: String,
    ) = MutableMethod(
        ImmutableMethod(
            definingClass,
            name,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    ).apply { addInstructions(0, body) }

    @Test
    fun `finds assigned object field matching owner and type`() {
        val method = instanceMethod(
            definingClass = "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;",
            name = "setSourceIdentifier",
            params = listOf("Ljava/lang/String;"),
            registers = 4,
            body = """
                iput-object p1, p0, Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;->A0R:Ljava/lang/String;
                return-void
            """.trimIndent(),
        )

        val field = findAssignedField(
            method,
            "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;",
            "Ljava/lang/String;",
        )
        assertEquals("A0R", field.name)
        assertEquals("Ljava/lang/String;", field.type)
    }

    @Test
    fun `finds zero-arg void interface call for refresh listener`() {
        val method = instanceMethod(
            definingClass = "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;",
            name = "GNo",
            params = listOf("LX/06qD;"),
            registers = 6,
            body = """
                iget-object v0, p0, Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;->A0A:LX/0BaS;
                invoke-interface {v0}, LX/0BaS;->G9y()V
                return-void
            """.trimIndent(),
        )

        val pair = findZeroArgVoidInterfaceCall(method, "LX/0BaS;")
        assertNotNull(pair)
        assertEquals(1, pair.first)
        assertEquals("G9y", pair.second.name)
    }

    @Test
    fun `installs refreshable intercept hook before listener call`() {
        val method = instanceMethod(
            definingClass = "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;",
            name = "GNo",
            params = listOf("LX/06qD;"),
            registers = 6,
            body = """
                iget-object v0, p0, Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;->A0A:LX/0BaS;
                invoke-interface {v0}, LX/0BaS;->G9y()V
                return-void
            """.trimIndent(),
        )

        installRefreshInterceptHook(method, 1, "interceptRefreshablePull", 4)
        val hasHook = method.implementation!!.instructions.any { instr ->
            instr.opcode == Opcode.INVOKE_STATIC &&
                (instr as? ReferenceInstruction)?.reference?.let { it as? MethodReference }?.let {
                    it.definingClass == "Lapp/jellyfinsta/extension/instagram/patches/refresh/RefreshPullGuard;" &&
                        it.name == "interceptRefreshablePull"
                } == true
        }
        assertTrue(hasHook)
    }

    @Test
    fun `installs swipe refresh intercept hook reading view field before listener call`() {
        val method = instanceMethod(
            definingClass = "LX/06Gf;",
            name = "onAnimationEnd",
            params = listOf("Landroid/view/animation/Animation;"),
            registers = 6,
            body = """
                iget-object v0, p0, LX/06Gf;->A00:LX/07F7;
                iget-object v1, v0, LX/07F7;->A0E:LX/0Nft;
                invoke-interface {v1}, LX/0Nft;->G9y()V
                return-void
            """.trimIndent(),
        )
        val viewField: FieldReference = ImmutableFieldReference("LX/06Gf;", "A00", "LX/07F7;")

        installSwipeRefreshInterceptHook(method, 2, viewField)
        val instrs = method.implementation!!.instructions.toList()
        assertTrue(instrs.any { it.opcode == Opcode.IGET_OBJECT && (it as ReferenceInstruction).reference == viewField })
        assertTrue(
            instrs.any { instr ->
                instr.opcode == Opcode.INVOKE_STATIC &&
                    (instr as? ReferenceInstruction)?.reference?.let { it as? MethodReference }?.let {
                        it.name == "interceptSwipeRefreshPull"
                    } == true
            },
        )
    }

    @Test
    fun `installs sourceId and listener invoke bridges`() {
        val sourceBridge = MutableMethod(
            ImmutableMethod(
                "Lapp/jellyfinsta/extension/instagram/patches/refresh/RefreshPullGuard;",
                "getRefreshSourceId",
                listOf(ImmutableMethodParameter("Landroid/view/View;", emptySet(), null)),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
            ),
        ).apply { addInstructions(0, "const/4 v0, 0x0\nreturn-object v0") }

        val sourceField = ImmutableFieldReference(
            "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;",
            "A0R",
            "Ljava/lang/String;",
        )
        installSourceIdBridge(sourceBridge, sourceField)
        val firstSource = sourceBridge.implementation!!.instructions.first()
        assertEquals(Opcode.CHECK_CAST, firstSource.opcode)

        val listenerBridge = MutableMethod(
            ImmutableMethod(
                "Lapp/jellyfinsta/extension/instagram/patches/refresh/RefreshPullGuard;",
                "invokeRefreshableListener",
                listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
            ),
        ).apply { addInstructions(0, "return-void") }

        val listenerRef = ImmutableMethodReference("LX/0BaS;", "G9y", emptyList(), "V")
        installListenerInvokeBridge(listenerBridge, listenerRef)
        assertTrue(
            listenerBridge.implementation!!.instructions.any {
                it.opcode == Opcode.INVOKE_INTERFACE && (it as ReferenceInstruction).reference == listenerRef
            },
        )
    }

    @Test
    fun `installs tab item touch guard hook at entry`() {
        val method = instanceMethod(
            definingClass = "LX/01vN;",
            name = "onTouch",
            params = listOf("Landroid/view/View;", "Landroid/view/MotionEvent;"),
            returnType = "Z",
            registers = 6,
            body = "const/4 v0, 0x0\nreturn v0",
        )

        installTabItemTouchGuardHook(method)
        assertTrue(
            method.implementation!!.instructions.any { instr ->
                instr.opcode == Opcode.INVOKE_STATIC &&
                    (instr as? ReferenceInstruction)?.reference?.let { it as? MethodReference }?.let {
                        it.name == "onTabChildTouch"
                    } == true
            },
        )
    }

    @Test
    fun `installs refreshable listener record hook at entry`() {
        val method = instanceMethod(
            definingClass = "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;",
            name = "setListener",
            params = listOf("LX/0BaS;"),
            registers = 4,
            body = "return-void",
        )

        installRefreshableRecordHook(method)
        assertTrue(
            method.implementation!!.instructions.any { instr ->
                instr.opcode == Opcode.INVOKE_STATIC &&
                    (instr as? ReferenceInstruction)?.reference?.let { it as? MethodReference }?.let {
                        it.name == "recordRefreshableListener"
                    } == true
            },
        )
    }

    @Test
    fun `installs swipe refresh wrap hook at entry`() {
        val method = instanceMethod(
            definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;",
            name = "setOnRefreshListener",
            params = listOf("LX/0Nft;"),
            registers = 4,
            body = """
                iput-object p1, p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->A0E:LX/0Nft;
                return-void
            """.trimIndent(),
        )

        installSwipeRefreshWrapHook(method, "LX/0Nft;")
        val instrs = method.implementation!!.instructions.toList()
        assertTrue(
            instrs.any { instr ->
                instr.opcode == Opcode.INVOKE_STATIC &&
                    (instr as? ReferenceInstruction)?.reference?.let { it as? MethodReference }?.let {
                        it.name == "wrapSwipeRefreshListener"
                    } == true
            },
        )
        assertTrue(instrs.any { it.opcode == Opcode.CONST_CLASS })
        assertTrue(instrs.any { it.opcode == Opcode.CHECK_CAST })
    }
}
