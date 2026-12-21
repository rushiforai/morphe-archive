package app.jellyfinsta.patches.instagram.misc.reels

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ForceVideoSeekbarPatchTest {
    private fun compileMethod(
        definingClass: String,
        name: String,
        params: List<String>,
        returnType: String,
        isStatic: Boolean,
        registers: Int,
        body: String,
    ): MutableMethod {
        val access = if (isStatic) AccessFlags.PUBLIC.value or AccessFlags.STATIC.value else AccessFlags.PUBLIC.value
        val immutable = ImmutableMethod(
            definingClass,
            name,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            access,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        )
        return MutableMethod(immutable).apply { addInstructions(0, body.trimIndent()) }
    }

    @Test
    fun `installForceBooleanReturnHook guards duration checks with shouldForceSeekbar`() {
        val gate = compileMethod(
            definingClass = "Lfixture/ScrubberGate;",
            name = "isTooShort",
            params = listOf("Lcom/instagram/common/session/UserSession;", "J", "Z"),
            returnType = "Z",
            isStatic = true,
            registers = 6,
            body = """
                const/4 v0, 0x1
                return v0
            """,
        )
        installForceBooleanReturnHook(gate, returnTrue = false)
        val insns = gate.implementation!!.instructions.toList()
        val calls = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "shouldForceSeekbar" })
        assertTrue(insns.any { it.opcode == Opcode.RETURN })
    }

    @Test
    fun `installScrubberBinderAudioGuardBypass overrides session boolean guard before requireViewById`() {
        val binder = compileMethod(
            definingClass = "Lfixture/ScrubberBinder;",
            name = "invoke",
            params = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;",
            isStatic = false,
            registers = 6,
            body = """
                invoke-static {v2}, Lfixture/AudioGuard;->skipScrubber(Lcom/instagram/common/session/UserSession;)Z
                move-result v0
                if-nez v0, :skip
                invoke-virtual {v1, v0}, Landroid/view/View;->requireViewById(I)Landroid/view/View;
                const-string v0, "clips_attached_scrubber_view_tag"
                :skip
                const/4 v0, 0x0
                return-object v0
            """,
        )
        installScrubberBinderAudioGuardBypass(binder)
        val calls = binder.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "shouldForceSeekbar" })
    }

    @Test
    fun `installVideoScrubberGlowDotOnClass adds public synchronized onDraw idempotently`() {
        val seekBarClass = MutableClass(
            ImmutableClassDef(
                "Lcom/instagram/ui/mediaactions/VideoScrubberSeekBar;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                "Landroidx/appcompat/widget/AppCompatSeekBar;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )

        assertTrue(installVideoScrubberGlowDotOnClass(seekBarClass))
        assertFalse(installVideoScrubberGlowDotOnClass(seekBarClass))

        val onDraw = seekBarClass.methods.single { it.name == "onDraw" }
        assertTrue(AccessFlags.PUBLIC.isSet(onDraw.accessFlags))
        assertTrue(AccessFlags.DECLARED_SYNCHRONIZED.isSet(onDraw.accessFlags))
        val calls = onDraw.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "onDraw" && it.definingClass == "Landroidx/appcompat/widget/AppCompatSeekBar;" })
        assertTrue(calls.any { it.name == "drawSeekbarGlowDot" })
    }

    @Test
    fun `installVideoScrubberDockTouchGuardOnClass adds dispatchTouchEvent idempotently`() {
        val seekBarClass = MutableClass(
            ImmutableClassDef(
                "Lcom/instagram/ui/mediaactions/VideoScrubberSeekBar;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                "Landroidx/appcompat/widget/AppCompatSeekBar;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )

        assertTrue(installVideoScrubberDockTouchGuardOnClass(seekBarClass))
        assertFalse(installVideoScrubberDockTouchGuardOnClass(seekBarClass))

        val dispatch = seekBarClass.methods.single { it.name == "dispatchTouchEvent" }
        val calls = dispatch.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "shouldIgnoreDockTouch" })
        assertTrue(calls.any { it.name == "dispatchTouchEvent" && it.definingClass == "Landroidx/appcompat/widget/AppCompatSeekBar;" })
    }

    @Test
    fun `installVideoScrubberDockTouchGuardOnClass hooks existing dispatchTouchEvent at entry`() {
        val existing = compileMethod(
            definingClass = "Lcom/instagram/ui/mediaactions/VideoScrubberSeekBar;",
            name = "dispatchTouchEvent",
            params = listOf("Landroid/view/MotionEvent;"),
            returnType = "Z",
            isStatic = false,
            registers = 4,
            body = """
                invoke-super {v2, v3}, Landroidx/appcompat/widget/AppCompatSeekBar;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
                move-result v0
                return v0
            """,
        )
        val seekBarClass = MutableClass(
            ImmutableClassDef(
                "Lcom/instagram/ui/mediaactions/VideoScrubberSeekBar;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                "Landroidx/appcompat/widget/AppCompatSeekBar;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(existing),
            ),
        )

        assertTrue(installVideoScrubberDockTouchGuardOnClass(seekBarClass))
        assertFalse(installVideoScrubberDockTouchGuardOnClass(seekBarClass))

        val dispatch = seekBarClass.methods.single { it.name == "dispatchTouchEvent" }
        val calls = dispatch.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "shouldIgnoreDockTouch" })
    }
}
