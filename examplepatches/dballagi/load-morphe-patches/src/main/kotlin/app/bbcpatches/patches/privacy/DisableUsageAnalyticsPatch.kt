package app.bbcpatches.patches.privacy

import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.bbcExtensionPatch
import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.BbcBundleEdit
import app.bbcpatches.shared.rewriteBbcBundle
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

internal val usageAnalyticsEdits = listOf(
    // Reuse Optimizely's own disabled-dispatch completion, including its callback.
    // The leading LoadParam keeps the replacement on whole instruction boundaries.
    BbcBundleEdit(0x8472BD, "4102020000008901018903023702000344050100a4",
        "89010193000102b50f85118901026e010100027600"),
)

internal fun disableOptimizelyReporting(input: ByteArray): ByteArray =
    rewriteBbcBundle(input, usageAnalyticsEdits)

private val analyticsBundlePatch = rawResourcePatch {
    execute {
        val bundle = get(BBC_BUNDLE)
        check(bundle.isFile) { "$BBC_BUNDLE not found. Select the complete BBC APKM or its base APK." }
        bundle.writeBytes(disableOptimizelyReporting(bundle.readBytes()))
    }
}

private val analyticsResourcesPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { xml ->
            val flags = mapOf(
                "firebase_analytics_collection_enabled" to false,
                "firebase_analytics_collection_deactivated" to true,
                "google_analytics_adid_collection_enabled" to false,
                "google_analytics_ssaid_collection_enabled" to false,
                "google_analytics_automatic_screen_reporting_enabled" to false,
                "google_analytics_default_allow_analytics_storage" to false,
                "google_analytics_default_allow_ad_storage" to false,
                "google_analytics_default_allow_ad_user_data" to false,
                "google_analytics_default_allow_ad_personalization_signals" to false,
            ).toMutableMap()
            val metadata = xml.getElementsByTagName("meta-data")
            for (index in 0 until metadata.length) {
                val entry = metadata.item(index) as Element
                val name = entry.getAttributeNS(ANDROID, "name")
                flags.remove(name)?.let { enabled ->
                    entry.setAttributeNS(ANDROID, "android:value", enabled.toString())
                }
            }
            check(flags.isEmpty()) { "BBC Firebase Analytics metadata missing: ${flags.keys}" }
        }
    }
}

internal const val ANDROID = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val disableUsageAnalyticsPatch = bytecodePatch(
    name = "Disable usage analytics",
    description = "Disables Echo/ATI, Comscore, Chartbeat, Firebase Analytics/Crashlytics, Airship analytics, Permutive profiling and Optimizely events while retaining playback, sign-in, push and feature configuration.",
    default = false,
) {
    category("Privacy")
    compatibleWith(bbcCompatibility)
    dependsOn(bbcExtensionPatch, analyticsResourcesPatch, analyticsBundlePatch)
    execute {
        val analytics = mutableClassDefBy("Lcom/mobile/analytics/AnalyticsManager;")
        analytics.methods.single {
            it.name == "initialiseEcho" && it.parameterTypes.firstOrNull() == "Ljava/util/HashMap;"
        }.addInstructions(0, """
            invoke-static/range {p1 .. p1}, Lapp/bbcpatches/extension/BbcAnalyticsPrivacy;->configureEcho(Ljava/util/Map;)V
        """)
        for (name in listOf("trackViewEvent", "trackUserAction")) {
            analytics.methods.single { it.name == name && it.returnType == "V" }
                .addInstructions(0, "return-void")
        }
        mutableClassDefBy("Luk/co/bbc/echo/EchoClient;").methods.single {
            it.name == "enable" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(0, "return-void")
        val echoConfig = mutableClassDefBy("Luk/co/bbc/echo/remote/RemoteConfigManager;")
        // This is Echo's measurement configuration, not Firebase or app feature flags.
        for (name in listOf("runFetchConfigSchedule", "fetchConfig")) {
            echoConfig.methods.single { it.name == name && it.returnType == "V" }
                .addInstructions(0, "return-void")
        }
        mutableClassDefBy("Lcom/mobile/MainApplication;").methods.single {
            it.name == "initComscore" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(0, "return-void")
        val chartbeat = mutableClassDefBy("Lcom/mobile/chartbeat/Chartbeat;")
        for (name in listOf("setupTracker", "stopTracker", "userLeftView", "trackView")) {
            chartbeat.methods.single { it.name == name && it.returnType == "V" }
                .addInstructions(0, "return-void")
        }
        mutableClassDefBy("Lcom/chartbeat/androidsdk/Tracker;").methods.single {
            it.name == "userInteracted" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(0, "return-void")

        // RNFirebase's startup provider overrides the manifest's Crashlytics opt-out.
        val crashlytics = mutableClassDefBy("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;")
        crashlytics.methods.single {
            it.name == "isAutomaticDataCollectionEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.addInstructions(0, """
            const/4 v0, 0x0
            return v0
        """)
        crashlytics.methods.single {
            it.name == "setCrashlyticsDataCollectionEnabled" &&
                it.parameterTypes == listOf("Ljava/lang/Boolean;") && it.returnType == "V"
        }.addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
        mutableClassDefBy("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;").methods.single {
            it.name == "sendUnsentReports" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(0, "return-void")

        val feature = "Lcom/urbanairship/PrivacyManager\$Feature;"
        val enabledFeatures = mutableClassDefBy("Lcom/urbanairship/PrivacyManager;").methods.single {
            it.name == "getEnabledFeatures" && it.parameterTypes.isEmpty() && it.returnType == feature
        }
        val implementation = requireNotNull(enabledFeatures.implementation)
        check(implementation.registerCount == 3 &&
            implementation.instructions.last().opcode == Opcode.RETURN_OBJECT) {
            "Unexpected Airship privacy getter implementation."
        }
        enabledFeatures.addInstructions(implementation.instructions.size - 1, """
            sget-object v1, $feature->ANALYTICS:$feature
            invoke-virtual {v0, v1}, $feature->subtracting${'$'}urbanairship_core_release($feature)$feature
            move-result-object v0
        """)

        val permutive = mutableClassDefBy("Lcom/mobile/permutive/PermutiveModule;")
        permutive.methods.single { it.name == "startSDK" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            .addInstructions(0, "return-void")
        for (name in listOf(
            "initialise", "updateIdentity", "createPageTracker", "videoEventTracker",
            "videoLoadPlayTracker", "videoProgressTracker", "videoAdEventTracker",
            "videoAdPlayClickEventTracker", "videoAdProgressEventTracker", "getCohorts",
        )) {
            val method = permutive.methods.single {
                it.name == name && it.returnType == "V" &&
                    it.parameterTypes.lastOrNull() == "Lcom/facebook/react/bridge/Promise;"
            }
            check(requireNotNull(method.implementation).registerCount - method.parameterTypes.size - 1 >= 2) {
                "Not enough local registers in Permutive $name."
            }
            val value = if (name == "getCohorts") """
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;
                move-result-object v1
            """ else """const-string v1, "Permutive disabled by Load patches." """
            method.addInstructions(0, """
                move-object/from16 v0, p${method.parameterTypes.size}
                $value
                invoke-interface/range {v0 .. v1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """)
        }
    }
}
