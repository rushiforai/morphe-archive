package hooman.morphe.patches.swiftkey.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
// This is the extra layer on top of Disable telemetry: that patch clears the manifest flags,
// disables Adjust's lifecycle provider component, and removes the single Adjust.initSdk call
// site. Here the SDK entry points themselves return immediately, so no other call path (a
// later initSdk call, the provider being loaded some other way, Crashlytics asking its
// collection arbiter after a setEnabled) can start tracking or reporting either.

// Adjust ships unobfuscated, so its public entry point is a stable match.
private object AdjustInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

// The provider auto-starts Adjust's lifecycle tracking before any app code runs.
private object AdjustProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/SystemLifecycleContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList(),
)

// Crashlytics' data collection arbiter: every report and upload asks it whether collection is
// on. Its debug log names the manifest flag, which survives obfuscation. In 9.13.19.3 the
// string lives in the ()Z arbiter itself; in 9.13.21.4 it moved to the (Z)V setter and the
// arbiter became a sibling ()Z method in the same class, so match by string only and pick
// the method to stub in execute{}.
private object CrashlyticsCollectionEnabledFingerprint : Fingerprint(
    strings = listOf("firebase_crashlytics_collection_enabled manifest flag"),
)

// Registers taken by a parameter list, plus p0 for `this` on instance methods. Long and double
// take two registers each.
private fun parameterRegisterCount(isStatic: Boolean, parameters: List<String>) =
    (if (isStatic) 0 else 1) + parameters.sumOf { if (it == "J" || it == "D") 2 else 1 }

@Suppress("unused")
val disableTrackingPatch = bytecodePatch(
    name = "Отключить отслеживание",
    description = "Отключает атрибуцию Adjust и отчёты Firebase Crashlytics. Дополняет патч «Отключить телеметрию»: точки входа Adjust и Crashlytics сами возвращаются сразу, поэтому запустить их не сможет никакой путь кода.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        fun falseReturnRegister(method: MutableMethod): String {
            val implementation = method.implementation
                ?: throw PatchException("SwiftKey: ${method.definingClass}->${method.name} has no implementation to stub.")
            val parameters = method.parameterTypes.map(CharSequence::toString)
            val parameterRegisters = parameterRegisterCount(
                AccessFlags.STATIC.isSet(method.accessFlags),
                parameters,
            )
            // Prefer a scratch local; fall back to the last parameter register when the method
            // has no locals (same trick Disable telemetry uses for its upload stubs).
            return if (implementation.registerCount > parameterRegisters) "v0" else "p${parameterRegisters - 1}"
        }

        fun returnFalse(method: MutableMethod) {
            val register = falseReturnRegister(method)
            method.addInstructions(
                0,
                """
                    const/4 $register, 0x0
                    return $register
                """,
            )
        }

        // Adjust.initSdk is the only way the app starts Adjust; without it no events are sent.
        AdjustInitSdkFingerprint.method.addInstructions(0, "return-void")

        // The provider still loads, but no longer registers Adjust's lifecycle callbacks.
        returnFalse(AdjustProviderOnCreateFingerprint.method)

        // Microsoft already opts out of Firebase Analytics in the manifest, but not Crashlytics;
        // the manifest flag alone is not the whole story, so the arbiter itself says no.
        val crashlyticsStringMethod = CrashlyticsCollectionEnabledFingerprint.method
        if (crashlyticsStringMethod.returnType == "Z" && crashlyticsStringMethod.parameterTypes.isEmpty()) {
            // 9.13.19.3 shape: the string is inside the ()Z arbiter itself.
            returnFalse(crashlyticsStringMethod)
        } else {
            // 9.13.21.4 shape: the string is in the (Z)V setter; the arbiter is the unique
            // PUBLIC no-arg ()Z method with an implementation in the same class.
            val definingClass = crashlyticsStringMethod.definingClass
            val arbiterSignature = classDefBy(definingClass).methods.filter {
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" &&
                    it.parameterTypes.isEmpty() &&
                    it.implementation != null
            }.singleOrNull()?.toString()
                ?: throw PatchException("SwiftKey: Crashlytics collection arbiter was not unique in $definingClass.")
            returnFalse(mutableClassDefBy(definingClass).methods.single { it.toString() == arbiterSignature })
        }
    }
}
