package app.brokenn.patches.oxford.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ENTITLEMENTS_CALLBACK =
    "Lcom/qonversion/android/sdk/listeners/QonversionEntitlementsCallback;"

internal object EntitlementsCallbackFingerprint : Fingerprint(
    name = "onSuccess",
    parameters = listOf("Ljava/util/Map;"),
    returnType = "V",
    custom = { method, classDef ->
        val implementsCallback = classDef.interfaces.any { it == ENTITLEMENTS_CALLBACK }
        var hasConverter = false
        var hasForward = false
        if (implementsCallback) {
            method.implementation?.instructions?.forEach { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                if (reference == null) return@forEach
                if (instruction.opcode == Opcode.INVOKE_STATIC &&
                    reference.returnType == "Ljava/util/LinkedHashMap;"
                ) {
                    hasConverter = true
                }
                if (instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    reference.name == "onSuccess" &&
                    reference.parameterTypes == listOf("Ljava/util/Map;")
                ) {
                    hasForward = true
                }
            }
        }
        implementsCallback && hasConverter && hasForward
    },
)
