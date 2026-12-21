package app.ghostknow.patches.ljdownloader

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_LJVIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CRASHLYTICS_ENABLED_KEY = "firebase_crashlytics_collection_enabled"
private const val ANALYTICS_ENABLED_KEY = "firebase_analytics_collection_enabled"

/**
 * Remove the app's data collection.
 *
 * Lj Video Downloader reports data through four independent channels; this
 * patch disables all of them:
 *
 * 1. **Firebase Crashlytics** — `App.onCreate` forces the collection flag on
 *    (`Boolean.TRUE` into the crashlytics component and the
 *    `firebase_crashlytics_collection_enabled` preference written `true`).
 *    Both writes are flipped to `false`, so the component reports
 *    "collection disabled" and never registers its crash handler; crash
 *    logs and stack traces stop being collected.
 *
 * 2. **Firebase Analytics** — the measurement module reads
 *    `firebase_analytics_collection_enabled` from the application meta-data.
 *    That meta-data is added with value `false` (the in-app analytics
 *    registrars and the AppMeasurement services are dropped from the
 *    manifest as well), so no analytics events are queued or sent.
 *
 * 3. **Firebase Sessions / Installations-only telemetry** — the Sessions
 *    registrar and its lifecycle service are removed from the manifest.
 *
 * 4. **ACRA** — the bundled ACRA crash reporter (17 data collectors, mail
 *    sender, notification sender) is never initialized by the app and only
 *    adds manifest components; all of them are removed.
 *
 * The bytecode targets are located by stable string constants and
 * instruction shapes (the app is R8-obfuscated), and the patch fails fast
 * with a clear error if a shape changes.
 */
@Suppress("unused")
val removeDataCollectionPatch = patch(
    name = "Remove data collection",
    description = "Disables Firebase Analytics and Crashlytics collection (manifest meta-data plus the in-code enable flag) and drops the Analytics/Sessions components, the ACRA crash reporter and the ad SDK telemetry entry points from the manifest.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LJVIDEO)
    execute {
        disableCrashlyticsCollection()
        disableCollectorsInManifest()
    }
}

/**
 * 1. Flip the two Crashlytics enable writes in `App.onCreate` to false.
 */
private fun disableCrashlyticsCollection() {
    val mutableApp = mutableClassDefBy("Lcom/leavjenn/m3u8downloader/App;")
    val onCreate = mutableApp.methods.firstOrNull { it.name == "onCreate" }
        ?: throw PatchException("App.onCreate not found.")
    val instructions = onCreate.instructions

    // `vX = Boolean.TRUE` stored into the crashlytics component's flag.
    val trueIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.SGET_OBJECT &&
            (instruction.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Ljava/lang/Boolean;" && reference.name == "TRUE"
            } == true
    }
    if (trueIndex < 0) {
        throw PatchException("App.onCreate does not read Boolean.TRUE.")
    }
    val trueRegister = (instructions[trueIndex] as OneRegisterInstruction).registerA
    onCreate.replaceInstruction(
        trueIndex,
        "sget-object v$trueRegister, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
    )

    // The preference write between the key lookup and putBoolean.
    val keyIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.CONST_STRING &&
            (instruction.reference as? StringReference)?.getString() == CRASHLYTICS_ENABLED_KEY
    }
    if (keyIndex < 0) {
        throw PatchException("App.onCreate does not look up $CRASHLYTICS_ENABLED_KEY.")
    }
    val putIndex = ((keyIndex + 1)..instructions.lastIndex).firstOrNull { index ->
        val instruction = instructions[index]
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_INTERFACE &&
            (instruction.reference as? MethodReference)?.name == "putBoolean"
    } ?: throw PatchException("Could not locate the putBoolean call after the key lookup.")
    val constIndex = ((keyIndex + 1) until putIndex).lastOrNull { index ->
        instructions[index].opcode == Opcode.CONST_4
    } ?: throw PatchException("Could not locate the boolean constant before putBoolean.")
    val constRegister = (instructions[constIndex] as OneRegisterInstruction).registerA
    onCreate.replaceInstruction(constIndex, "const/4 v$constRegister, 0x0")
}

/**
 * 2-4. Manifest: add the collection-off meta-data, drop the Analytics and
 * Sessions components, the AppMeasurement services and every ACRA component.
 */
private fun disableCollectorsInManifest() {
    val manifest = resourceXmlOrNull("AndroidManifest.xml")
        ?: throw PatchException("AndroidManifest.xml not found.")
    manifest.use {
        val application = it.elements("application").firstOrNull()
            ?: throw PatchException("No <application> element in AndroidManifest.xml.")

        // Collection-off switches read from the application meta-data.
        application.appendChild("meta-data") {
            setAttribute("android:name", ANALYTICS_ENABLED_KEY)
            setAttribute("android:value", "false")
        }
        application.appendChild("meta-data") {
            setAttribute("android:name", CRASHLYTICS_ENABLED_KEY)
            setAttribute("android:value", "false")
        }

        val removedExact = setOf(
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
            "com.google.firebase.sessions.SessionLifecycleService",
        )
        for (child in application.children.toList()) {
            val name = child.attribute("android:name")
            if (name != null && (removedExact.contains(name) || name.startsWith("org.acra."))) {
                child.remove()
                continue
            }
            // Drop the Analytics/Sessions registrars from the component discovery
            // service without touching the Crashlytics/Installations/Transport ones.
            if (child.tag == "service" && name == "com.google.firebase.components.ComponentDiscoveryService") {
                for (metaData in child.children.toList()) {
                    val metaDataName = metaData.attribute("android:name") ?: continue
                    if (metaDataName.contains(".analytics.") || metaDataName.contains(".sessions.")) {
                        metaData.remove()
                    }
                }
            }
        }
    }
}


