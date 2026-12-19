package app.template.patches.yousee.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Mixpanel and the app's own Nielsen wrapper are found through library strings and library API
// calls; the R8 names of the Mixpanel classes change between builds.

internal const val NIELSEN_APP_SDK = "Lcom/nielsen/app/sdk/AppSdk;"

// Mixpanel PersistentIdentity.readOptOutFlag(token): loads "opt_out_<token>" from its preferences
// into the cached opt-out Boolean. MixpanelAPI.hasOptedOutTracking() is its only caller.
internal object MixpanelOptOutReaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Cannot read opt out flag from sharedPreferences.", "opt_out_"),
)

// The app's Nielsen wrapper constructor: the only constructor outside the Nielsen SDK that builds
// an AppSdk (com.nielsen.app.sdk.AppSdk keeps its name; it is the SDK's public entry point).
internal object NielsenWrapperConstructorFingerprint : Fingerprint(
    returnType = "V",
    name = "<init>",
    custom = { method, classDef ->
        !classDef.type.startsWith("Lcom/nielsen/") &&
            method.implementation?.instructions?.any { insn ->
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                call != null && call.definingClass == NIELSEN_APP_SDK && call.name == "<init>"
            } == true
    },
)
