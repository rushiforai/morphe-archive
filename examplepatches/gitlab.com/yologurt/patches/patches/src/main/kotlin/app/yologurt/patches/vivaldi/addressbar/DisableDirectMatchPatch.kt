package app.yologurt.patches.vivaldi.addressbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val PREFERENCES_BRIDGE_CLASS = "Lorg/vivaldi/browser/preferences/VivaldiPreferencesBridge;"
private const val DIRECT_MATCH_BRIDGE_CLASS = "Lorg/vivaldi/browser/common/DirectMatchBridge;"
private const val JNI_CLASS = "LJ/N;"
private const val DISABLE_METHOD = "patch_disableDirectMatch"

/**
 * Called when the "Enable Direct Match" switch in the address bar settings changes.
 * It saves the new value with a native call, then updates the "Prioritize Direct Match" switch.
 */
internal object DirectMatchSwitchChangedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;", "Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = JNI_CLASS, name = "VJOZ"),
        string("address_bar_search_direct_match_boosted", MatchAfterWithin(5)),
    )
)

@Suppress("unused")
val disableDirectMatchPatch = patch(
    name = "Disable Direct Match",
    description = "Turns off the sponsored Direct Match suggestions in the address bar, and keeps them off.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    execute {
        // Find the native call that saves the setting, and the number that selects it.
        val (saveCall, settingNumber, bridgeField) = DirectMatchSwitchChangedFingerprint.let {
            val method = it.originalMethod
            val callIndex = it.instructionMatches.first().index
            val instructions = method.implementation!!.instructions.toList()
            val call = instructions[callIndex] as FiveRegisterInstruction
            val callReference = (call as ReferenceInstruction).reference

            // The first argument is the setting number, the next two hold the native pointer.
            val numberRegister = call.registerC
            val pointerRegister = call.registerD
            var number: Long? = null
            var field: FieldReference? = null
            for (index in callIndex - 1 downTo maxOf(0, callIndex - 6)) {
                val instruction = instructions[index]
                val register = (instruction as? OneRegisterInstruction)?.registerA
                if (number == null && register == numberRegister && instruction is WideLiteralInstruction) {
                    number = instruction.wideLiteral
                }
                if (field == null && register == pointerRegister && instruction.opcode == Opcode.IGET_WIDE) {
                    field = (instruction as ReferenceInstruction).reference as FieldReference
                }
            }
            Triple(
                callReference,
                number ?: throw PatchException("Could not find the Direct Match setting number"),
                field ?: throw PatchException("Could not find the preferences bridge pointer"),
            )
        }

        if (bridgeField.definingClass != PREFERENCES_BRIDGE_CLASS) {
            throw PatchException("Unexpected preferences class ${bridgeField.definingClass}")
        }

        // A method that sets "Enable Direct Match" to off, the same way the settings switch does.
        val directMatchBridge = mutableClassDefBy(DIRECT_MATCH_BRIDGE_CLASS)
        directMatchBridge.methods.add(
            ImmutableMethod(
                DIRECT_MATCH_BRIDGE_CLASS,
                DISABLE_METHOD,
                null,
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(5),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        new-instance v0, $PREFERENCES_BRIDGE_CLASS
                        invoke-direct { v0 }, $PREFERENCES_BRIDGE_CLASS-><init>()V
                        iget-wide v1, v0, $bridgeField
                        const/16 v3, $settingNumber
                        const/4 v4, 0x0
                        invoke-static { v3, v1, v2, v0, v4 }, $saveCall
                        return-void
                    """
                )
            }
        )

        // Run it whenever Vivaldi sets up Direct Match, such as when the Speed Dial start page
        // opens. That only happens after the browser has fully started.
        val constructor = directMatchBridge.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Could not find the Direct Match constructor")
        val returnIndex = constructor.implementation!!.instructions.indexOfLast {
            it.opcode == Opcode.RETURN_VOID
        }
        constructor.addInstructions(
            returnIndex,
            "invoke-static { }, $DIRECT_MATCH_BRIDGE_CLASS->$DISABLE_METHOD()V"
        )
    }
}
