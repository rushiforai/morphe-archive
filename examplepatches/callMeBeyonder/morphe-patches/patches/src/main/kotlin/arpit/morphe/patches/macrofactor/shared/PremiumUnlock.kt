package arpit.morphe.patches.macrofactor.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Hooks every production `CustomerInfo` parse path (online, offline and cached) because
 * all of them funnel into RevenueCat's 5-arg `buildCustomerInfo` overload, and rewrites
 * the subscriber JSON before the SDK reads it.
 *
 * Resolution is shape-first (R8 renames RevenueCat on newer builds), falling back to the
 * RevenueCat name for MacroFactor diet 5.8.11 / pre-1.5.0 builds — not a Workouts 1.5.0 path.
 * `invoke-static` writes no registers, so injecting at index 0 is safe either way:
 * - obfuscated builds: `sf9.b(...)`, `public static`, `.registers 22`; the JSONObject body
 *   is `p0` (= v17), so 35c `invoke-static { p0 }` cannot encode it and `/range` is required;
 * - older builds: instance method, the JSONObject body is `p1`.
 *
 * @param extensionClass descriptor of the extension class exposing
 * `updateCustomerInfo(Lorg/json/JSONObject;)V`.
 */
internal fun BytecodePatchContext.injectCustomerInfoHook(extensionClass: String) {
    val customerInfoBuilder = BuildCustomerInfoShapeFingerprint.matchOrNull()?.method
        ?: BuildCustomerInfoFingerprint.matchOrNull()?.method
        ?: throw PatchException("CustomerInfo factory method not found")

    val jsonRegister = if (AccessFlags.STATIC.isSet(customerInfoBuilder.accessFlags)) "p0" else "p1"

    customerInfoBuilder.addInstructions(
        0,
        """
            invoke-static/range { $jsonRegister .. $jsonRegister }, ${extensionClass}->updateCustomerInfo(Lorg/json/JSONObject;)V
        """
    )
}
