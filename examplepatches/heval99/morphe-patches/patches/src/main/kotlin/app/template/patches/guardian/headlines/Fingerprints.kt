package app.template.patches.guardian.headlines

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** A model of the app's news API. The classes and their fields keep their names; the methods do not. */
internal fun mapi(name: String) = "Lcom/gu/mobile/mapi/models/v0/$name;"

/** `new FailedCollection(id, exception)`: what a collection that could not be loaded becomes. */
internal fun Instruction.isFailedCollectionInit(): Boolean = opcode == Opcode.INVOKE_DIRECT &&
    ((this as ReferenceInstruction).reference as MethodReference).let {
        it.name == "<init>" && it.parameterTypes.joinToString("") == "Ljava/lang/String;Ljava/lang/Exception;"
    }

// GetMapiCollectionsLinear: loads the collections of a front one by one and turns each into what the front shows.
internal object CollectionsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        val code = method.implementation?.instructions
        code != null && code.any {
            it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == mapi("Collection")
        } && code.any { it.isFailedCollectionInit() }
    },
)
