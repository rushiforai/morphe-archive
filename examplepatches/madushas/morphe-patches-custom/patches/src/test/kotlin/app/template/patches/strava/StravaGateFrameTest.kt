package app.template.patches.strava

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertTrue
import org.junit.Test
import app.template.patches.strava.shared.*
import app.template.patches.strava.upsell.*

/**
 * Register-frame regression for the NEW methods the Strava patches add.
 *
 * A method the patch creates has to declare its own frame, and dex counts
 * locals and parameters together. A frame that is too small does not fail the
 * build: the patch applies cleanly, the app installs, and ART rejects the
 * class the first time the method is loaded — "tried to get class from
 * non-reference register v0 (type=Conflict)" — so the defect ships as a crash
 * in the app instead of a patch error.
 *
 * The celebration detail sheet's `show()` override shipped exactly that way:
 * three parameters in a three-register frame, so the gate's v0/v1/v2 writes
 * landed on the receiver and the arguments.
 */
class StravaGateFrameTest {

    private val sheetType =
        "Lcom/strava/celebrations/view/CelebrationBottomSheetDialogFragment;"

    @Test
    fun `celebration show method declares a frame with room for its gate scratch registers`() {
        val method = buildCelebrationShowMethod(sheetType)
        val implementation = requireNotNull(method.implementation) {
            "the celebration show method has no implementation"
        }

        // `this` counts as a parameter in the dex frame.
        val parameterCount = method.parameters.size + 1
        val scratchRegisters = maxLocalRegisterUsed(CELEBRATION_SHOW_SMALI)

        assertTrue(
            "the gate writes v0..v${scratchRegisters - 1} but the method frame has " +
                "${implementation.registerCount} registers for $parameterCount parameters " +
                "and $scratchRegisters locals: the gate would overwrite the receiver " +
                "or an argument",
            implementation.registerCount >= parameterCount + scratchRegisters,
        )
    }

    @Test
    fun `celebration show method never overwrites its own parameters`() {
        val destinations = destinationRegisters(CELEBRATION_SHOW_SMALI)

        assertTrue(
            "the gate writes parameter registers, which are the receiver and the " +
                "arguments of the original call: $destinations",
            destinations.none { it.startsWith("p") },
        )
    }

    @Test
    fun `celebration show method passes the untouched receiver and arguments to super`() {
        assertTrue(
            "the gate must call the original implementation with the untouched " +
                "parameters, not with the scratch registers",
            CELEBRATION_SHOW_SMALI.contains(
                "invoke-super {p0, p1, p2}, " +
                    "Lcom/strava/celebrations/view/Hilt_CelebrationBottomSheetDialogFragment;->show",
            ),
        )
    }

    /**
     * The shared gates are injected into methods that already exist, so their
     * frame is the app's, not the patch's.
     *
     * The gate writes v0, v1 and v2. A target method with no locals of its
     * own has its receiver and arguments living in exactly those registers,
     * and the gate would overwrite them — the same VerifyError as the
     * celebration sheet, but at a site the patch never creates. The guard
     * turns that into a patch-time failure.
     */
    @Test
    fun `the shared gate refuses a target method without room for its scratch registers`() {
        // Three declared parameters plus `this` and no locals: v0, v1 and v2
        // are the receiver and the arguments.
        val tooSmall = methodWithFrame(
            declaredParameterCount = 3,
            localCount = 0,
        )

        val failure = runCatching {
            tooSmall.addVoidReturnPrefGate("morphe.hide.test")
        }.exceptionOrNull()

        assertTrue(
            "the gate must refuse a method whose frame has no locals, but it " +
                "produced: $failure",
            failure is PatchException,
        )
    }

    @Test
    fun `the shared gate accepts a target method with room for its scratch registers`() {
        val enoughRoom = methodWithFrame(
            declaredParameterCount = 3,
            localCount = GATE_SCRATCH_REGISTER_COUNT,
        )

        enoughRoom.addVoidReturnPrefGate("morphe.hide.test")

        assertTrue(
            "the gate was not injected",
            requireNotNull(enoughRoom.implementation).instructions.isNotEmpty(),
        )
    }

    /** A method with the given frame, so the guard can be exercised. */
    private fun methodWithFrame(
        declaredParameterCount: Int,
        localCount: Int,
    ): MutableMethod {
        val parameters = (0 until declaredParameterCount).map {
            ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)
        }
        return ImmutableMethod(
            "Lcom/strava/test/FrameTarget;",
            "target",
            parameters,
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            // dex counts locals and parameters together, and `this` is a
            // parameter of an instance method.
            MutableMethodImplementation(
                declaredParameterCount + 1 + localCount,
            ),
        ).toMutable().apply {
            // The gate anchors its "show" label on the original first
            // instruction, so the method needs a body.
            addInstructions(0, "return-void")
        }
    }

    /** Number of distinct `vN` registers the smali touches, counting from zero. */
    private fun maxLocalRegisterUsed(smali: String): Int {
        val registers = GateControlFlowAnalysis(smali).instructions
            .flatMap { instruction -> LOCAL_REGISTER.findAll(instruction.text).map { it.value } }
            .map { it.removePrefix("v").toInt() }
        return if (registers.isEmpty()) 0 else registers.max() + 1
    }

    /** The registers the smali assigns to. */
    private fun destinationRegisters(smali: String): List<String> =
        GateControlFlowAnalysis(smali).instructions
            .filter { instruction -> instruction.opcode in DESTINATION_OPCODES }
            .mapNotNull { instruction -> instruction.operands.firstOrNull() }

    private companion object {
        val LOCAL_REGISTER = Regex("\\bv\\d+")

        /**
         * Opcodes whose first operand is the destination register.
         *
         * The celebration gate only needs the ones it actually uses; a wider
         * list would be a maintenance burden without adding coverage here.
         */
        val DESTINATION_OPCODES = setOf(
            "move",
            "move-result",
            "move-result-object",
            "move-result-wide",
            "const/4",
            "const/16",
            "const/32",
            "const/high16",
            "const-wide/16",
            "const-wide/32",
            "const-wide/high16",
            "const-string",
            "const-class",
            "new-instance",
            "new-array",
            "array-length",
            "instance-of",
        )
    }
}
