package app.crack.patches.packagename

import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The package name Crack has on the Play Store, which its servers and SDK dashboards expect. */
private const val CRACK_PACKAGE_NAME = "com.wrtn.character"

/**
 * react-native-device-info's constants, where `getBundleId()` in JavaScript reads `bundleId`. Crack's
 * WebView bridge answers web pages' `getServiceName` with it: "crack" only when the package name
 * contains `com.wrtn.character`, otherwise null.
 */
internal object DeviceInfoConstantsFingerprint : Fingerprint(
    definingClass = "Lcom/learnium/RNDeviceInfo/RNDeviceModule;",
    name = "getConstants",
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
)

/**
 * The app context of Salut, Wrtn's analytics SDK, sent with every event to event-gateway.wrtn.ai. The
 * method also looks up the app's version with the package name, after it puts the name in the map.
 */
internal object SalutContextFingerprint : Fingerprint(
    definingClass = "Lio/wrtn/salut/reactnative/module/RNContextProviderModule;",
    name = "getTypedExportedConstants",
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
)

/** Channel Talk (Crack's support chat) sends "<package name>/<version>" in a header of every request. */
internal object ChannelTalkHostAppFingerprint : Fingerprint(
    definingClass = "Lio/channel/plugin/android/network/interceptor/UserAgentInterceptor;",
    name = "getHostAppHeader",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** The same header in the older Channel Talk SDK that Crack also ships, built in a synthetic lambda. */
internal object LegacyChannelTalkHostAppFingerprint : Fingerprint(
    definingClass = "Lcom/zoyi/channel/plugin/android/network/UserAgentInterceptor;",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

/** Airbridge's app info, whose package name goes into the app section of every Airbridge event. */
internal object AirbridgePackageNameFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Failed to get package name"),
)

/** Firebase Installations opens every request with an `X-Android-Package` header. */
internal object FirebaseInstallationsConnectionFingerprint : Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    strings = listOf("X-Android-Package", "x-firebase-client"),
)

/** Index of the instruction that takes the result of the method's first `Context.getPackageName()` call. */
private fun MutableMethod.firstPackageNameResult(): Int {
    val call = instructions.indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            reference?.name == "getPackageName" &&
            reference.parameterTypes.isEmpty() &&
            reference.returnType == "Ljava/lang/String;"
    }
    if (call < 0 || getInstruction(call + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("$definingClass->$name does not read the package name")
    }
    return call + 1
}

/** Replaces the result of the method's first `getPackageName()` call with Crack's package name. */
private fun MutableMethod.reportCrackPackageName(): Int {
    val result = firstPackageNameResult()
    val register = getInstruction<OneRegisterInstruction>(result).registerA
    addInstruction(result + 1, "const-string v$register, \"$CRACK_PACKAGE_NAME\"")
    return result
}

/**
 * Makes Crack report `com.wrtn.character` as its package name to servers, whatever package it is
 * installed as. Each site replaces only the value that is sent: Android still resolves the app's
 * resources, package info, intents, and providers with its real package name.
 *
 * Crack's own API and purchase verification do not send the package name. These do:
 * - WebView pages ask Crack's bridge for its service name, derived from react-native-device-info's
 *   `bundleId`.
 * - Salut (event-gateway.wrtn.ai), Airbridge, Channel Talk, and Firebase Installations put it in
 *   request bodies or headers.
 *
 * Google Play services, Play Billing, and Google Sign-In identify the app by its real package through
 * Android itself, so no patch can change what they see.
 */
@Suppress("unused")
val spoofPackageNamePatch = patch(
    name = "Spoof package name",
    description = "Reports com.wrtn.character to servers even when installed under another package name.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        listOf(
            DeviceInfoConstantsFingerprint,
            ChannelTalkHostAppFingerprint,
            LegacyChannelTalkHostAppFingerprint,
            FirebaseInstallationsConnectionFingerprint,
        ).forEach { it.method.reportCrackPackageName() }

        // Salut puts the name in its map, then looks up its version with it, so read the real name
        // again after the put.
        SalutContextFingerprint.method.apply {
            val result = reportCrackPackageName()
            val context = getInstruction<FiveRegisterInstruction>(result - 1).registerC
            val register = getInstruction<OneRegisterInstruction>(result).registerA
            val put = instructions.withIndex().indexOfFirst { (index, instruction) ->
                index > result && instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).name == "put"
            }
            if (put < 0) throw PatchException("Salut's app context does not put the package name in a map")
            addInstructions(
                put + 1,
                """
                    invoke-virtual { v$context }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }

        AirbridgePackageNameFingerprint.method.returnEarly(CRACK_PACKAGE_NAME)
    }
}
