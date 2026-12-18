package arpit.morphe.patches.obdeleven.shared

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

const val SUBSCRIPTION_TYPE = "Lcom/voltasit/obdeleven/domain/models/SubscriptionType;"

/**
 * True for the companion mapper `SubscriptionType.fromValue(String)`.
 *
 * Shape, in both OBDeleven builds:
 *
 * ```smali
 * .method public static a(Ljava/lang/String;)Lcom/voltasit/obdeleven/domain/models/SubscriptionType;
 *     ... invoke-virtual {v3}, SubscriptionType->b()Ljava/lang/String;   # getValue()
 *     ... invoke-static {v4, p0}, Lkotlin/jvm/internal/i;->a(...)Z        # value == input
 *     ... sget-object p0, SubscriptionType->c:...                        # fallback = None
 * ```
 *
 * The class that hosts it is *not* stable: in 0.108.0 the companion is the real inner class
 * `SubscriptionType$a`, in 2.18.0 R8 hoisted it to a top-level `defpackage/ba3`. So the method is
 * recognised by shape only — return type, the lone `String` parameter, and a body that both reads
 * `getValue()` off a constant and compares it with `Intrinsics.areEqual`/`i.a`.
 *
 * `SubscriptionType.valueOf(String)` has the same signature and is the only other candidate; it
 * delegates to `Enum.valueOf` and reads no instance field, so the body check excludes it.
 */
private fun Method.isSubscriptionMapper(): Boolean {
    if (returnType != SUBSCRIPTION_TYPE) return false
    if (parameterTypes.size != 1 || parameterTypes[0] != "Ljava/lang/String;") return false

    val called = implementation?.instructions
        ?.filterIsInstance<ReferenceInstruction>()
        ?.mapNotNull { it.reference as? MethodReference }
        ?: return false

    val readsValue = called.any {
        it.definingClass == SUBSCRIPTION_TYPE && it.returnType == "Ljava/lang/String;" &&
            it.parameterTypes.isEmpty()
    }
    val compares = called.any {
        it.definingClass.startsWith("Lkotlin/jvm/internal/") && it.returnType == "Z" &&
            it.parameterTypes.size == 2 && !it.definingClass.contains("Reflection")
    }
    return readsValue && compares
}

/**
 * Matches `SubscriptionType.fromValue(String)` in either OBDeleven build.
 */
val SubscriptionTypeFromValueFingerprint = Fingerprint(
    returnType = SUBSCRIPTION_TYPE,
    parameters = listOf("Ljava/lang/String;"),
    custom = { method, _ -> method.isSubscriptionMapper() },
)
