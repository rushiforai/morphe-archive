package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

// On Gboard 18.8.1 the old LatinApp.applyPreferenceValues (LatinApp.d) target is gone:
// the Application is now HiltLatinApp, whose chain is HiltLatinApp -> Lihe -> Lihq -> Laavk ->
// Lafdy -> Application. Laavk.onCreate() is the earliest override in that chain with a usable
// register frame (11 registers, no parameters), so the crash reporter installs its handler there.
fun applyPreferenceValuesFingerprint() = Fingerprint(
    definingClass = "Laavk;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal fun MutableMethod.callAtAppStart(descriptor: String) {
    val registerCount = this.assertRegisterCount(
        APPLY_PREFERENCES_REGISTER_COUNT,
        APPLY_PREFERENCES,
    )
    check(parameterTypes.isEmpty()) {
        "$APPLY_PREFERENCES takes $parameterTypes, expected no parameters"
    }
    check(!AccessFlags.STATIC.isSet(accessFlags)) {
        "$APPLY_PREFERENCES became static"
    }

    val receiver = registerCount - APPLY_PREFERENCES_PARAMETER_WORDS
    check(receiver < PACKED_INVOKE_REGISTER_LIMIT) {
        "p0 of $APPLY_PREFERENCES is v$receiver, which a 35c invoke cannot address"
    }

    addInstructions(0, "invoke-static { p0 }, $descriptor")
}

private fun MutableMethod.assertRegisterCount(expected: Int, label: String): Int {
    val actual = this.implementation?.registerCount ?: error("No implementation in $label")
    check(actual == expected) { "$label register count $actual != $expected" }
    return actual
}

private const val APPLY_PREFERENCES = "Laavk;->onCreate()V"
private const val APPLY_PREFERENCES_REGISTER_COUNT = 11
private const val APPLY_PREFERENCES_PARAMETER_WORDS = 1
private const val PACKED_INVOKE_REGISTER_LIMIT = 16