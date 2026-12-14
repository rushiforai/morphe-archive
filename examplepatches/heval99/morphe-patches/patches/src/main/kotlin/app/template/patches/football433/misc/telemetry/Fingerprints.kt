package app.template.patches.football433.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val METHOD_CALL = "Lio/flutter/plugin/common/MethodCall;"

// UXCam's public SDK class keeps its name and its static API (startWithConfiguration,
// addVerificationListener, ...).
internal const val UXCAM = "Lcom/uxcam/UXCam;"

// Airship keeps its config builder; getAnalyticsEnabled() is the Kotlin getter the
// AirshipConfigOptions constructor reads into the public analyticsEnabled field.
internal const val AIRSHIP_CONFIG_BUILDER = "Lcom/urbanairship/AirshipConfigOptions\$Builder;"

// Plugin classes are R8-renamed (2.3.548: l3/z for flutter_branch_sdk), so they are found by the
// method-channel strings they read and by shape.

// flutter_branch_sdk's readers of the Dart "branchAttributionLevel" argument: init and
// setConsumerProtectionAttributionLevel (2.3.548: l3/z.Z and l3/z.P; since 2.3.674 both are
// inlined into the plugin's onMethodCall, g7/j). Both pass the string to
// BranchAttributionLevel.valueOf and then to Branch's setConsumerProtectionAttributionLevel.
internal object BranchAttributionLevelFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        string("FlutterBranchSDK", StringComparisonType.CONTAINS),
        string("branchAttributionLevel", StringComparisonType.CONTAINS),
    ),
    custom = { method, _ ->
        method.implementation != null && method.parameterTypes.firstOrNull()?.toString() == METHOD_CALL
    },
)

// Branch's BranchAttributionLevel.valueOf after R8 enum unboxing (2.3.674: io/flutter/view/j.w):
// a static (String)I that maps "FULL" / "REDUCED" / "MINIMAL" / "NONE" to the unboxed ordinal and
// otherwise throws with the enum's own "No enum constant ..." message.
internal object BranchAttributionLevelValueOfFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        string("No enum constant io.branch.referral.Defines.BranchAttributionLevel.", StringComparisonType.STARTS_WITH),
        string("NONE"),
    ),
    // Static (public static synthetic here); the patch calls it by its static signature.
    custom = { method, _ -> method.implementation != null && AccessFlags.STATIC.isSet(method.accessFlags) },
)
