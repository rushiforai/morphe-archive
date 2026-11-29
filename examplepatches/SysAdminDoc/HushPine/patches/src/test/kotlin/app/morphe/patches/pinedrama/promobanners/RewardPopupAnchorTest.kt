package app.morphe.patches.pinedrama.promobanners

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * The reward task card ("You have completed 10% of the task...", Claim) and the coin toast come
 * from the touchpoint system but never pass the pendant filter's getters (#13). Each is drawn
 * by one static method that takes its model, and the patch asks the switch first thing there.
 */
class RewardPopupAnchorTest {
    private val controls = "Lapp/morphe/extension/pinedrama/featurecontrols/FeatureControls;"

    @Test
    fun `each declared build draws the reward card and the coin toast from one method each`() {
        Fixtures.forEachDeclared { apk ->
            val pushes = mutableListOf<Method>()
            val toasts = mutableListOf<Method>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) {
                    for (method in classDef.methods) {
                        if (RewardPushDisplayFingerprint.takes(method, classDef)) pushes += method
                        if (RewardToastDisplayFingerprint.takes(method, classDef)) toasts += method
                    }
                }
            }
            assertEquals("the reward card display: ${pushes.map(::id)}", 1, pushes.size)
            assertEquals("the coin toast display: ${toasts.map(::id)}", 1, toasts.size)
            assertAsksFirst(pushes.single(), IN_APP_PUSH_DESCRIPTOR)
            assertAsksFirst(toasts.single(), FEED_INCENTIVE_TOAST_DESCRIPTOR)
        }
    }

    @Test
    fun `the card display asks about its card before drawing and an instance lookalike is left alone`() {
        val parameters = listOf("Landroid/app/Activity;", IN_APP_PUSH_DESCRIPTOR)
        assertFalse(isRewardPushDisplay(display(parameters, static = false)))
        assertFalse(isRewardPushDisplay(display(listOf(IN_APP_PUSH_DESCRIPTOR), static = true)))
        assertFalse(isRewardToastDisplay(display(listOf(FEED_INCENTIVE_TOAST_DESCRIPTOR), static = false)))
        assertAsksFirst(display(parameters, static = true), IN_APP_PUSH_DESCRIPTOR)
        assertAsksFirst(display(listOf(FEED_INCENTIVE_TOAST_DESCRIPTOR), static = true), FEED_INCENTIVE_TOAST_DESCRIPTOR)
    }

    /** The hook on a copy of [method]: a call with the model's register, then return or carry on. */
    private fun assertAsksFirst(method: Method, model: String) {
        val before = method.implementation!!.instructions.map { it.opcode }
        val hooked = MutableMethod(method)
        hooked.skipRewardPopup(model)
        val after = hooked.implementation!!.instructions.toList()
        assertEquals(
            "${id(method)}: the guard",
            listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.NOP),
            after.take(5).map { it.opcode },
        )
        val call = after[0].getReference<MethodReference>()!!
        assertEquals(controls, call.definingClass)
        assertEquals("hideRewardPopup", call.name)
        // The model is each method's last parameter, an object, so it sits in the top register.
        val call35c = after[0] as FiveRegisterInstruction
        assertEquals(1, call35c.registerCount)
        assertEquals("${id(method)}: the model register", method.implementation!!.registerCount - 1, call35c.registerC)
        assertEquals(0, (after[1] as OneRegisterInstruction).registerA)
        assertEquals(before, after.drop(5).map { it.opcode })
    }

    private fun display(parameters: List<String>, static: Boolean) = ImmutableMethod(
        "LX/RewardPopups;",
        "show",
        parameters.map { ImmutableMethodParameter(it, null, null) },
        "V",
        AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0),
        null,
        null,
        ImmutableMethodImplementation(
            parameters.size + 1 + (if (static) 0 else 1),
            listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
            null,
            null,
        ),
    )

    private fun id(method: Method) = "${method.definingClass}->${method.name}${method.parameterTypes}"
}
