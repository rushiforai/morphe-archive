package app.noam.patches.bump.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.methodsWithString
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.returnEarly
import app.noam.patches.bump.shared.Found
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.stringReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val CLOSED_ADDRESS = "https://127.0.0.1:1"

private fun Instruction.isAmplitudeAddress(): Boolean {
    val string = stringReference ?: return false
    if (!string.startsWith("https://")) return false
    val host = string.removePrefix("https://").substringBefore('/').substringBefore(':')
    return host == "amplitude.com" || host.endsWith(".amplitude.com")
}

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

private val trackersResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val permissions = document.getElementsByTagName("uses-permission")
            (0 until permissions.length).map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS }
                .forEach { manifest.removeChild(it) }

            // Firebase's own switches: no automatic Analytics events and no advertising id.
            val application = document.getElementsByTagName("application").item(0) as Element
            val metaData = document.getElementsByTagName("meta-data")
            val switches = mapOf(
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
                "google_analytics_automatic_screen_reporting_enabled" to "false",
            )
            switches.forEach { (name, value) ->
                val existing = (0 until metaData.length).map { metaData.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:name") == name }
                (existing ?: document.createElement("meta-data").also { application.appendChild(it) }).apply {
                    setAttributeNS(ANDROID_NAMESPACE, "android:name", name)
                    setAttributeNS(ANDROID_NAMESPACE, "android:value", value)
                }
            }
        }
    }
}

/** The app's own wrapper around a tracker: every void method of the class it lives in does nothing. */
private fun app.morphe.patcher.patch.BytecodePatchContext.silenceClass(type: String) {
    mutableClassDefBy(type).methods
        .filter { it.returnType == "V" && it.name != "<init>" && it.name != "<clinit>" && AccessFlags.ABSTRACT.isSet(it.accessFlags).not() }
        .forEach { it.returnEarly() }
}

@Suppress("unused")
val trackersPatch = bytecodePatch(
    name = "Disable analytics and trackers",
    description = "Stops Amplitude, AppsFlyer, Firebase Analytics and Sentry crash reports from sending what you do in the app, " +
        "and removes the advertising id permissions.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, trackersResourcePatch)

    execute {
        // Amplitude: its upload plugin drops every event before storing it.
        val amplitude = methodsWithString("Event is invalid for missing information like userId and deviceId. Dropping event: ")
            .filter { it.type == "Lcom/amplitude/core/platform/plugins/AmplitudeDestination;" }
        if (amplitude.size != 1) throw PatchException("Expected one Amplitude event method, found ${amplitude.size}")
        mutable(amplitude.single()).returnEarly()

        // Amplitude's other requests (Session Replay settings, diagnostics, and events as a fallback) go
        // nowhere: every amplitude.com address points at a closed local port.
        var addresses = 0
        findMethods { _, _, code -> code.any { it.isAmplitudeAddress() } }.forEach { found ->
            val method = mutable(found)
            method.code().withIndex().filter { (_, instruction) -> instruction.isAmplitudeAddress() }.forEach { (index, instruction) ->
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const-string v$register, \"$CLOSED_ADDRESS\"")
                addresses++
            }
        }
        if (addresses == 0) throw PatchException("No Amplitude addresses found")

        // AppsFlyer: Bump's wrapper is the class that calls AppsFlyerLib.start().
        val appsFlyer = findMethods { classDef, _, code ->
            !classDef.type.startsWith("Lcom/appsflyer/") && code.any {
                it.methodReference?.let { ref -> ref.definingClass == "Lcom/appsflyer/AppsFlyerLib;" && ref.name == "start" } == true
            }
        }.map(Found::type).distinct()
        if (appsFlyer.size != 1) throw PatchException("Expected one AppsFlyer wrapper, found $appsFlyer")
        silenceClass(appsFlyer.single())

        // Firebase Analytics: Bump's wrapper checks its event names in its constructor.
        val firebase = methodsWithString("Firebase event names must be less than 40 characters long: ").map(Found::type).distinct()
        if (firebase.size != 1) throw PatchException("Expected one Firebase Analytics wrapper, found $firebase")
        silenceClass(firebase.single())

        // Sentry: SentryAndroid.init() has its own way out for the NDK crash process ("Skipping SentryAndroid.init
        // ..."), behind a few checks that each jump to the real init when they fail. A jump in front of the first
        // check goes straight to the way out.
        val skipMessage = "Skipping SentryAndroid.init in the NDK crash service process."
        val sentry = methodsWithString(skipMessage).singleOrNull() ?: throw PatchException("SentryAndroid.init not found")
        mutable(sentry).apply {
            val code = code()
            val addresses = IntArray(code.size + 1)
            code.forEachIndexed { i, instruction -> addresses[i + 1] = addresses[i] + instruction.codeUnits }
            fun target(i: Int) = addresses[i] + (code[i] as OffsetInstruction).codeOffset
            val message = code.indexOfFirst { it.stringReference == skipMessage }
            val last = (message - 1 downTo maxOf(0, message - 3)).firstOrNull { code[it].opcode.name.startsWith("if-") }
                ?: throw PatchException("No check before Sentry's way out")
            if ((last + 1 until message).any { code[it].opcode != Opcode.SGET_OBJECT && code[it].opcode != Opcode.CONST_STRING }) {
                throw PatchException("Unexpected code before Sentry's way out")
            }
            val init = target(last)
            val first = (maxOf(0, message - 20) until message).first { code[it].opcode.name.startsWith("if-") && target(it) == init }
            addInstructionsWithLabels(first, "goto :noam_sentry_out", ExternalLabel("noam_sentry_out", getInstruction(last + 1)))
        }
    }
}
