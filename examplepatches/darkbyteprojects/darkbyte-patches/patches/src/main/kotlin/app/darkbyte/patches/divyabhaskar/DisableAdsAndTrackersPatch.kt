package app.darkbyte.patches.divyabhaskar

import app.darkbyte.patches.shared.Constants.DIVYABHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch

private val disableFloaterNativeAdPatch = patch {
    execute {
        FloaterNativeAdControllerShowFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        val loadMethod = BannerAdManagerLoadFingerprint.method
        val insns = loadMethod.implementation!!.instructions
        for ((index, insn) in insns.withIndex()) {
            if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL &&
                insn is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
            ) {
                val ref = insn.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                if (ref?.name == "loadAd" &&
                    ref.definingClass == "Lcom/google/android/libraries/ads/mobile/sdk/banner/AdView;"
                ) {
                    loadMethod.replaceInstruction(index, "nop")
                    break
                }
            }
        }
    }
}

private val disableFirebaseAnalyticsPatch = patch {
    execute {
        FirebaseLogEventTaskFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        FirebaseUserIdTaskFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val disableFirebaseCrashlyticsPatch = patch {
    execute {
        CrashlyticsFe2AsyncInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        CrashlyticsFe2SyncInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val disableBhaskarServerTrackingPatch = patch {
    execute {
        BhaskarAnalyticsTrackFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        BhaskarAnalyticsIdentifyFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        NonDbTrackingFetchFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """
        )
    }
}

private val disableThirdPartyAndAppTrackersPatch = patch {
    execute {
        FacebookSdkFullyInitializeFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        FacebookSdkAutoInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        ComscoreAnalyticsStartFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        MixpanelFlushFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        AppEventTrackerFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

@Suppress("unused")
val disableFirebaseTrackingPatch = patch(
    name = "Disable ads and trackers",
    description = "Disables Firebase Analytics and Crashlytics, Mixpanel, Comscore, Facebook SDK, Bhaskar tracking, app event telemetry, and banner/AdManager ad loading.",
    default = true
) {
    compatibleWith(DIVYABHASKAR_COMPATIBILITY)

    dependsOn(disableFirebaseAnalyticsPatch)
    dependsOn(disableFirebaseCrashlyticsPatch)
    dependsOn(disableBhaskarServerTrackingPatch)
    dependsOn(disableThirdPartyAndAppTrackersPatch)
    dependsOn(disableFloaterNativeAdPatch)
}