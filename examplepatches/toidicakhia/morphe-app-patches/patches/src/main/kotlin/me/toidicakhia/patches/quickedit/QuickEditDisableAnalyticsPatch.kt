package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase normally starts itself through FirebaseInitProvider before Application.onCreate,
 * then loads the component registrars listed under ComponentDiscoveryService
 * (Analytics connector, Crashlytics, Sessions, Installations, DataTransport) and
 * keeps SessionLifecycleService running. The AppMeasurement receiver/services are
 * the legacy Google Analytics 3 components in the same stack. Removing them stops
 * the automatic Firebase bootstrap; QuickEdit's own explicit
 * FirebaseAnalytics.getInstance() call in BaseApplication is also replaced with a
 * null reference so it cannot lazily initialize the Firebase Analytics stack.
 * The analytics helper (Lx4;) holds the returned instance in a static field and
 * checks it for null before every event, so leaving it null is safe.
 */
private val FIREBASE_COMPONENTS = setOf(
    "com.google.firebase.provider.FirebaseInitProvider",
    "com.google.firebase.components.ComponentDiscoveryService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
)

/**
 * Firebase reads these switches before the app can run any code, so the
 * analytics, crash and ad-id collection stays off even though the app's own
 * code never calls setAnalyticsCollectionEnabled(). QuickEdit only logs
 * screen views and file actions through Firebase Analytics; Facebook's
 * automatic event logger picks up app launches on its own.
 */
@Suppress("unused")
val quickEditDisableAnalyticsPatch = patch(name = "Disable analytics / telemetry",
    description = "Removes Firebase initialization and its Analytics, Crashlytics, Sessions and legacy measurement components, skips the app's FirebaseAnalytics.getInstance() call, and disables Firebase/Facebook collection flags.",
    default = true) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")

            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$ANDROID_MANIFEST has no application element")
            val children = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }
            var removed = 0
            for (child in children) {
                val name = child.getAttribute("android:name")
                if (child.tagName in setOf("activity", "activity-alias", "service", "receiver", "provider") &&
                    name in FIREBASE_COMPONENTS
                ) {
                    application.removeChild(child)
                    removed++
                }
            }
            if (removed == 0) {
                throw PatchException("Could not find any Firebase components in $ANDROID_MANIFEST")
            }
        }

        // BaseApplication.onCreate() calls FirebaseAnalytics.getInstance() inside its
        // helper-class lock; keep the try/catch and monitor intact but feed null to the
        // holder so Firebase Analytics never initializes (it would otherwise boot lazily
        // even without FirebaseInitProvider).
        val onCreate = QuickEditTrackerLaunchFingerprint.matchSingle().method
        val instructions = onCreate.implementation?.instructions?.toList()
            ?: throw PatchException("BaseApplication.onCreate has no implementation.")
        val firebaseCallIndex = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC &&
                reference?.definingClass == "Lcom/google/firebase/analytics/FirebaseAnalytics;" &&
                reference.name == "getInstance"
        }
        if (firebaseCallIndex < 0) {
            throw PatchException("BaseApplication.onCreate does not call FirebaseAnalytics.getInstance.")
        }
        val moveResult = instructions.getOrNull(firebaseCallIndex + 1)
        if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected instruction after FirebaseAnalytics.getInstance.")
        }
        val resultRegister = (moveResult as OneRegisterInstruction).registerA
        onCreate.replaceInstruction(firebaseCallIndex, BuilderInstruction10x(Opcode.NOP))
        onCreate.replaceInstruction(
            firebaseCallIndex + 1,
            BuilderInstruction11n(Opcode.CONST_4, resultRegister, 0),
        )
    }
}
