package app.knection.patches.yahoomail.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Yahoo's ad SDK sends every ad request, both Google Ad Manager and Taboola, through one method:
 *
 *     void dispatch(String adUnit, AdsServiceAdapter adapter) {
 *         try {
 *             adapter.fetch();
 *             return;
 *         } catch (Exception e) {
 *             message = "Ad fetch process fail for " + adUnit + " with error " + e;
 *         }
 *         adapter.onError(adapter instanceof GamAdapter ? GAM_ERROR : TABOOLA_ERROR, message);
 *     }
 *
 * All names in it are obfuscated, but the log text is not, so the method is found by that text.
 *
 * Yahoo publishes several builds of each version, for different Android versions. The method is
 * static in some and not in others, and uses its registers differently.
 */
private const val DISPATCHER_TEXT = "Ad fetch process fail for "

private const val YAHOO_AD_SDK_PACKAGE = "Lcom/oath/mobile/ads/"

/** Error text given to the app. The app also puts it in the ad error events it logs to Yahoo's analytics. */
private const val BLOCKED_MESSAGE = "blocked"

/** Where the dispatcher's own "ad failed to load" code starts, and the register it reads the message from. */
private class FailurePath(val startIndex: Int, val messageRegister: Int)

private fun Instruction.hasString(text: String) =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == text

private fun Method.isAdDispatcher() =
    returnType == "V" &&
        parameterTypes.size == 2 &&
        parameterTypes[0].toString() == "Ljava/lang/String;" &&
        implementation?.instructions?.any { it.hasString(DISPATCHER_TEXT) } == true

/** Finds the ad dispatcher, or null if this version of the app does not have exactly one. */
internal fun findAdDispatcher(): AdMethod? {
    val found = mutableListOf<AdMethod>()

    classDefForEach { classDef ->
        if (!classDef.type.startsWith(YAHOO_AD_SDK_PACKAGE)) return@classDefForEach

        classDef.methods.forEach { method ->
            if (method.isAdDispatcher()) {
                found += AdMethod(
                    classType = classDef.type,
                    name = method.name,
                    parameterTypes = method.parameterTypes.map { it.toString() },
                    returnType = method.returnType,
                )
            }
        }
    }

    return found.singleOrNull()
}

/** The only instructions expected between the start of the failure path and the call to onError. */
private val FAILURE_PATH_OPCODES = setOf(
    Opcode.INSTANCE_OF,
    Opcode.IF_EQZ,
    Opcode.IF_NEZ,
    Opcode.SGET_OBJECT,
    Opcode.GOTO,
)

/**
 * Checks that the code after the log text still looks as described above.
 * Jumping into code that has changed could crash the app, so anything unexpected gives null.
 */
private fun Method.findFailurePath(): FailurePath? {
    val code = implementation ?: return null
    val instructions = code.instructions.toList()

    // The adapter is the last parameter, and parameters are always in the last registers.
    val adapterRegister = code.registerCount - 1

    val textIndex = instructions.indexOfFirst { it.hasString(DISPATCHER_TEXT) }
    if (textIndex < 0) return null

    // adapter instanceof GamAdapter
    val startIndex = (textIndex until instructions.size).firstOrNull { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.INSTANCE_OF &&
            (instruction as TwoRegisterInstruction).registerB == adapterRegister
    } ?: return null

    // adapter.onError(error, message)
    val errorCallIndex = (startIndex until instructions.size).firstOrNull { index ->
        instructions[index].opcode == Opcode.INVOKE_INTERFACE
    } ?: return null
    val errorCall = instructions[errorCallIndex]

    // Anything else in between could read a register that is not set when jumping here.
    if (instructions.subList(startIndex, errorCallIndex).any { it.opcode !in FAILURE_PATH_OPCODES }) return null

    val target = (errorCall as ReferenceInstruction).reference as? MethodReference ?: return null
    val registers = errorCall as FiveRegisterInstruction

    if (target.returnType != "V" ||
        target.parameterTypes.size != 2 ||
        target.parameterTypes[1].toString() != "Ljava/lang/String;" ||
        registers.registerC != adapterRegister ||
        registers.registerE == adapterRegister ||
        registers.registerE == registers.registerD
    ) return null

    return FailurePath(startIndex, registers.registerE)
}

/**
 * Makes the dispatcher report "ad failed to load" for every request, without sending it.
 * The app then does what it does when the ad server has no ad to give.
 *
 * Returns false, with nothing changed, if the method does not look as expected.
 */
internal fun blockAdDispatcher(dispatcher: AdMethod): Boolean {
    val method = mutableClassDefBy(dispatcher.classType).methods.first {
        it.name == dispatcher.name &&
            it.returnType == dispatcher.returnType &&
            it.parameterTypes.map { type -> type.toString() } == dispatcher.parameterTypes
    }

    val failurePath = method.findFailurePath() ?: return false

    method.addInstructions(
        0,
        """
            const-string v${failurePath.messageRegister}, "$BLOCKED_MESSAGE"
            goto :ad_failed
        """,
        ExternalLabel("ad_failed", method.implementation!!.instructions[failurePath.startIndex]),
    )

    return true
}
