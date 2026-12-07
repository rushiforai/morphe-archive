package app.notknownn.patches.fing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.notknownn.patches.fing.Constants.COMPATIBILITY_FING
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val fingTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables analytics, Crashlytics collection and user profiling.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FING)

    execute {
        // yg/c.a(Z)V - force the incoming collection flag to false. The rest of the method must
        // still run so the in-memory state holder and the shared pref are updated consistently;
        // do not return early here.
        CrashlyticsCollectionFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x0"
        )

        // MainActivity.onCreate(Bundle) - null the static analytics facade Lfn/t;->a.
        // Insert the const right before the sput-object that stores the getInstance result,
        // using the register from the preceding move-result-object, so null is stored instead
        // of the FirebaseAnalytics singleton.
        val moveResult = FirebaseAnalyticsInitFingerprint.instructionMatches[1]
        val store = FirebaseAnalyticsInitFingerprint.instructionMatches[2]
        val analyticsRegister = moveResult.getInstruction<OneRegisterInstruction>().registerA

        // const/4 only encodes v0-v15, so fall back to const/16 if drift ever moves the register.
        val zeroInstruction = if (analyticsRegister <= 0xF) {
            "const/4 v$analyticsRegister, 0x0"
        } else {
            "const/16 v$analyticsRegister, 0x0"
        }

        FirebaseAnalyticsInitFingerprint.method.addInstructions(
            store.index,
            zeroInstruction
        )

        // ll/c.a(Z)V - never submit the "fing:user-profiler" payload. Returning early here is safe
        // because the method only builds and dispatches the profiling event.
        UserProfilerFingerprint.method.addInstructions(
            0,
            "return-void"
        )
    }
}
