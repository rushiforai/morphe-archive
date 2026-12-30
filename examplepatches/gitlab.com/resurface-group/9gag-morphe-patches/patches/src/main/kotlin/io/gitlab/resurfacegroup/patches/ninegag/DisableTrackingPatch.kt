package io.gitlab.resurfacegroup.patches.ninegag

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val NAME = "android:name"
private const val PIWIK_OPT_OUT = "tracker.optout"

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

private object ConsentToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Consented(performanceCookieEnabled="),
)

/**
 * The consent state every tracker of the app follows: Firebase Analytics and Performance, and Mixpanel.
 * The last parameter is whether GDPR applies, the others are the consents.
 */
private object ConsentFingerprint : Fingerprint(
    classFingerprint = ConsentToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = List(6) { "Ljava/lang/Boolean;" },
)

/** Mixpanel sends a request to delete the profile when it is turned off, on every start of the app. */
private object SendMixpanelQueueFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Not flushing data to Mixpanel because the device is not connected to the internet."),
)

/**
 * Without the consent the app still sends one event to Mixpanel per start,
 * with the device model, the Android version and the country. Returns whether it was sent.
 */
private object SendAnonymousSessionFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("anonymous session event sent, code="),
)

/** 9GAG's own log server, which ignores the consent. */
private object SendRemoteLogFingerprint : Fingerprint(
    definingClass = "Lcom/under9/android/lib/rlogger/RLogger;",
    name = "send",
    returnType = "V",
)

/** 9GAG's own Piwik server, which ignores the consent. */
private object PiwikTrackerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("piwik.optout", PIWIK_OPT_OUT),
)

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Turns off Firebase Analytics, Mixpanel, Piwik, the remote log and crash reports, " +
        "and removes the access to the advertising ID.",
) {
    compatibleWith(NINEGAG)

    execute {
        ConsentFingerprint.method.addInstructions(
            0,
            (1..5).joinToString("\n") { "sget-object p$it, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;" },
        )

        SendMixpanelQueueFingerprint.method.returnEarly()
        SendRemoteLogFingerprint.method.returnEarly()
        SendAnonymousSessionFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )

        PiwikTrackerFingerprint.method.apply {
            val optOutKeyIndex = PiwikTrackerFingerprint.stringMatches.first { it.string == PIWIK_OPT_OUT }.index
            val optOutFieldIndex = instructions.withIndex()
                .first { (index, instruction) -> index > optOutKeyIndex && instruction.opcode == Opcode.IPUT_BOOLEAN }.index
            val register = (instructions[optOutFieldIndex] as TwoRegisterInstruction).registerA
            addInstruction(optOutFieldIndex, "const/16 v$register, 0x1")
        }

        document("AndroidManifest.xml").use { manifest ->
            val permissions = manifest.getElementsByTagName("uses-permission")
            List(permissions.length) { permissions.item(it) as Element }
                .filter { it.getAttribute(NAME) in AD_PERMISSIONS }
                .forEach { it.parentNode.removeChild(it) }

            manifest.getElementsByTagName("application").item(0).appendChild(
                manifest.createElement("meta-data").apply {
                    setAttribute(NAME, "firebase_crashlytics_collection_enabled")
                    setAttribute("android:value", "false")
                },
            )
        }
    }
}
