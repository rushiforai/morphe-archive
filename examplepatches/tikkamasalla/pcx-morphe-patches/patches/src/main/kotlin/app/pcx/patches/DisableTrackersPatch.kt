package app.pcx.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

/** Manifest providers that start an SDK before Application.onCreate: they stay declared (the Facebook consent code of the app crashes without its SDK init), their onCreate does nothing while "Block trackers" is on. */
private val INIT_PROVIDERS = listOf(
    "Lcom/facebook/internal/FacebookInitProvider;",
    "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
)

/** Application-level meta-data switches: Firebase Analytics + Performance deactivated for good (the app's consent code can only flip "enabled"), Facebook SDK auto features off. */
private val TRACKER_META = listOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "com.facebook.sdk.AutoInitEnabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

private val trackersManifestPatch = resourcePatch(description = "Switches Firebase Analytics, Firebase Performance and the Facebook SDK's automatic features off in the manifest (fixed at install time, not covered by the Mod settings switch).") {
    compatibleWith(COMPATIBILITY_PCX)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val metas = app.getElementsByTagName("meta-data")
            for ((name, value) in TRACKER_META) {
                for (i in metas.length - 1 downTo 0) {
                    val m = metas.item(i) as Element
                    if (m.getAttribute("android:name") == name) m.parentNode.removeChild(m)
                }
                val meta = doc.createElement("meta-data")
                meta.setAttribute("android:name", name)
                meta.setAttribute("android:value", value)
                app.appendChild(meta)
            }
        }
    }
}

private fun trackerFingerprint(cls: String, name: String, returnType: String? = null, params: List<String>? = null) = Fingerprint(
    definingClass = cls,
    name = name,
    returnType = returnType,
    parameters = params,
)

/** AppsFlyer: Application.onCreate -> AppsFlyerLib.init(devKey, null, app). */
private val AppsFlyerInitFingerprint = trackerFingerprint("Lcom/loblaw/appsflyer/impl/c;", "a", "V", emptyList())

/** Medallia: Application.onCreate -> InitMedalliaUseCase.invoke() launches the SDK init. */
private val MedalliaInitFingerprint = trackerFingerprint("Lcom/loblaw/domain/medallia/usecases/a;", "a", "V", emptyList())

/** IsMedalliaFormAvailableUseCase.isMedalliaFormAvailable(flag): gate for every Medallia feedback button and survey. */
private val MedalliaFormAvailableFingerprint = Fingerprint(
    definingClass = "Lcom/loblaw/domain/medallia/usecases/d;",
    name = "a",
    returnType = "Ljava/lang/Object;",
)

/** MainActivity.updateFacebookTrackingStatus(consent): turns the Facebook SDK's auto-init/auto-log on and builds the AppEventsLogger. */
private val FacebookTrackingFingerprint = Fingerprint(
    definingClass = "Lcom/loblaw/common/view/MainActivity\$observeViewModel\$2;",
    name = "invoke",
    returnType = "V",
    parameters = listOf("Z"),
)

/** The MainActivity method that subscribes to AppsFlyer deep links and starts the SDK. */
private val AppsFlyerStartFingerprint = Fingerprint(
    definingClass = "Lcom/loblaw/common/view/MainActivity;",
    custom = { m: Method, _: ClassDef -> m.instructionList().any { it.methodRef()?.let { r -> r.definingClass == "Lcom/appsflyer/AppsFlyerLib;" && r.name == "start" } == true } },
)

@Suppress("unused")
val disableTrackersPatch = bytecodePatch(
    name = "Disable trackers",
    description = "Stops AppsFlyer, Medallia, the Facebook SDK, Firebase Analytics, Firebase Performance and Google Mobile Ads from starting. " +
        "MoEngage (push), Firebase Messaging, Remote Config, Crashlytics, LaunchDarkly, Akamai, Forter and SQLCipher are left as they are.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(trackersManifestPatch)
    extendWith("extensions/pcxprefs.mpe")

    execute {
        // The Mod settings switch "Block trackers" (PcxPrefs.trackers(), read at startup; default on) guards every hook below: off = the app's own code runs.
        val on = "Lapp/pcx/ext/PcxPrefs;->trackers()Z"
        // AppsFlyer: no init, no start, no deep-link subscription (nothing is ever sent, no OneLink deep links)
        AppsFlyerInitFingerprint.method.guardWithSetting(on, "return-void")
        val main = AppsFlyerStartFingerprint.method
        var nopped = 0
        main.instructionList().forEachIndexed { i, ins ->
            val r = ins.methodRef() ?: return@forEachIndexed
            if (r.definingClass == "Lcom/appsflyer/AppsFlyerLib;" && (r.name == "start" || r.name == "subscribeForDeepLink")) {
                val call = ins as FiveRegisterInstruction
                val wrapper = if (r.name == "start") "afStart" else "afSubscribe"
                main.replaceInstruction(i, "invoke-static { v${call.registerC}, v${call.registerD} }, Lapp/pcx/ext/PcxTrackers;->$wrapper(Ljava/lang/Object;Ljava/lang/Object;)V")
                nopped++
            }
        }
        if (nopped != 2) throw PatchException("AppsFlyer: expected start + subscribeForDeepLink in ${main.name}, found $nopped")

        // Medallia: no SDK init, and every feedback entry point (button, checkout survey, pass cancellation survey) reports "no form available"
        MedalliaInitFingerprint.method.guardWithSetting(on, "return-void")
        MedalliaFormAvailableFingerprint.method.guardWithSetting(
            on,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )

        // Facebook: the consent handler no longer builds the app-event logger or switches auto-init/auto-log on
        FacebookTrackingFingerprint.method.guardWithSetting(on, "return-void")

        // Facebook and Google Mobile Ads: their init providers (declared in the manifest, run before Application.onCreate) answer "created" without starting the SDK
        for (cls in INIT_PROVIDERS) {
            Fingerprint(definingClass = cls, name = "onCreate", returnType = "Z", parameters = emptyList())
                .method.guardWithSetting(on, "const/4 v0, 0x1\nreturn v0")
        }
    }
}
