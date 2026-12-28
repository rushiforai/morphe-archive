package app.showshin.patches.chesscom.misc.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.w3c.dom.Element

private const val TELEMETRY = "${Constants.EXTENSION_PACKAGE}/misc/Telemetry;"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private val MANIFEST_OPT_OUTS = linkedMapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/** Official Firebase and Meta SDK opt-out meta-data flags; leaves FCM push and Remote Config untouched. */
private val telemetryResourcePatch = patch(
    description = "Disables Firebase Analytics/Performance/Crashlytics and Facebook AppEvents collection in the manifest.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application element")
            val existing = mutableMapOf<String, Element>()
            val nodes = application.getElementsByTagName("meta-data")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val name = el.getAttributeNS(ANDROID_NAMESPACE, "name")
                    .ifEmpty { el.getAttribute("android:name") }
                if (name.isNotEmpty()) existing[name] = el
            }
            MANIFEST_OPT_OUTS.forEach { (name, value) ->
                val node = existing[name] ?: document.createElement("meta-data").also {
                    it.setAttributeNS(ANDROID_NAMESPACE, "android:name", name)
                    application.appendChild(it)
                }
                node.setAttributeNS(ANDROID_NAMESPACE, "android:value", value)
            }
        }
    }
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Blocks background tracking and analytics SDKs (AppsFlyer, Facebook AppEvents, " +
        "Firebase Analytics/Performance/Crashlytics, and navigation tracking) to save battery and " +
        "reduce background network usage while keeping push notifications working.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, telemetryResourcePatch)

    execute {
        markFeaturePatched("telemetryPatched")

        var hooked = 0

        // 1. AppsFlyer concrete implementation (subclass of AppsFlyerLib): skip start() and logEvent().
        val appsFlyerImpls = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.superclass == "Lcom/appsflyer/AppsFlyerLib;") {
                appsFlyerImpls.add(classDef)
            }
        }
        for (impl in appsFlyerImpls) {
            val mutable = mutableClassDefBy(impl)
            for (method in mutable.methods) {
                if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                if ((method.name == "start" || method.name == "logEvent") && method.returnType == "V") {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $TELEMETRY->blocked()Z
                            move-result v0
                            if-eqz v0, :morphe_allow_af
                            return-void
                        """,
                        ExternalLabel("morphe_allow_af", method.getInstruction(0)),
                    )
                    hooked++
                }
            }
        }

        // 2. Firebase Crashlytics: drop recordException and force collection off when blocked.
        mutableClassDefByOrNull("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;")?.let { crashlytics ->
            for (method in crashlytics.methods) {
                if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                val params = method.parameterTypes.map(CharSequence::toString)
                when {
                    method.name == "recordException" && method.returnType == "V" -> {
                        method.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static { }, $TELEMETRY->blocked()Z
                                move-result v0
                                if-eqz v0, :morphe_allow_cr
                                return-void
                            """,
                            ExternalLabel("morphe_allow_cr", method.getInstruction(0)),
                        )
                        hooked++
                    }
                    method.name == "setCrashlyticsCollectionEnabled" && params == listOf("Z") -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static { p1 }, $TELEMETRY->allowCollection(Z)Z
                                move-result p1
                            """,
                        )
                        hooked++
                    }
                    method.name == "setCrashlyticsCollectionEnabled" && params == listOf("Ljava/lang/Boolean;") -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static { p1 }, $TELEMETRY->allowCollectionObj(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                                move-result-object p1
                            """,
                        )
                        hooked++
                    }
                }
            }
        }

        // 3. Chess.com's NavigationTrackingDispatcher: skip initializing background screen-tracking flow.
        mutableClassDefByOrNull("Lcom/chess/analytics/NavigationTrackingDispatcher;")?.let { nav ->
            nav.methods.singleOrNull {
                !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                    it.name != "<init>" && it.name != "<clinit>" &&
                    it.returnType == "V" && it.parameterTypes.isEmpty()
            }?.let { initMethod ->
                initMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $TELEMETRY->blocked()Z
                        move-result v0
                        if-eqz v0, :morphe_allow_nav
                        return-void
                    """,
                    ExternalLabel("morphe_allow_nav", initMethod.getInstruction(0)),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("No telemetry hooks matched in this Chess.com build")
        }
    }
}
