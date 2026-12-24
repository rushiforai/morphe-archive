package semicoloncolonel.mobilestream.patches.foxnews.privacy

import semicoloncolonel.mobilestream.patches.shared.privacy.gatedAnalyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.foxnews.shared.Constants
import semicoloncolonel.mobilestream.patches.foxnews.shared.calls
import semicoloncolonel.mobilestream.patches.foxnews.shared.loadsString
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.misc.returnUnitSmali
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// Fox News starts each analytics SDK from its own androidx.startup
// initializer, and keeps their names. Adobe, Chartbeat, comScore, Nielsen,
// Fox's Pyxis ad telemetry, and Firebase Analytics never start. AppsFlyer and
// the app-launch event of Fox's XID ad-ID graph are stopped at their wrappers.
// Fox News keeps OkHttp's public names, so both shared blocking layers apply as
// well. 5.55.0 still has every one of these trackers, but renames the wrappers'
// methods and leaves only the Object-returning create() on each initializer.
//
// Not touched: crash reporting, Braze (it also delivers push), Optimizely
// feature flags, Fox and TV-provider sign-in, comments, podcasts, or video.
// ─────────────────────────────────────────────────────────────────────────────

private const val INITIALIZERS = "Lcom/foxnews/android/initializer/"

private val TRACKER_INITIALIZERS = listOf(
    "Adobe", "Chartbeat", "Comscore", "Nielsen", "PyxisAnalytics", "FirebaseAnalytics",
)

private const val APPSFLYER_WRAPPER = "Lcom/foxnews/analytics/appsflyer/AppsFlyerWrapper;"
private const val XID_PACKAGE = "Lcom/foxnews/xid/"
private const val XID_CLIENT = "${XID_PACKAGE}XidClient;"

internal object StartAppsFlyerFingerprint : Fingerprint(
    definingClass = APPSFLYER_WRAPPER,
    parameters = listOf(),
    returnType = "V",
    custom = { method, _ -> method.calls("Lcom/appsflyer/AppsFlyerLib;", "start") },
)

internal object XidTrackAppLaunchFingerprint : Fingerprint(
    definingClass = XID_CLIENT,
    name = "trackAppLaunch",
    returnType = "V",
)

// 5.55.0 inlines trackAppLaunch into FoxApplication.onCreate. What it did is
// stopped in the two methods it called: the one that sends the launch event,
// and the one that hands the XID to the ad SDK.
internal object XidSendAppLaunchFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.startsWith(XID_PACKAGE) &&
            method.calls("${XID_PACKAGE}XidEventTracker\$sendAppLaunchEvent\$1;", "<init>")
    },
)

internal object XidInitAdKitFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.loadsString("XID already initialized for app instance. Skipping.")
    },
)

/** Makes the initializer's create() return at once, without starting its SDK. */
private fun BytecodePatchContext.disableInitializer(name: String) {
    val type = "$INITIALIZERS${name}Initializer;"
    val creates = mutableClassDefByOrNull(type)?.methods?.filter { method ->
        method.name == "create" && method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;")
    } ?: throw PatchException("$type was not found")
    // Older versions have create(): void and a bridge that calls it. 5.55.0 has
    // only the one that returns an Object, which is Unit.
    val create = creates.firstOrNull { it.returnType == "V" }
        ?: creates.firstOrNull { it.returnType == "Ljava/lang/Object;" }
        ?: throw PatchException("$type has no create method")
    create.returnEarly(if (create.returnType == "V") "return-void" else returnUnitSmali())
}

@Suppress("unused")
val blockAnalyticsPatch: BytecodePatch = bytecodePatch(
    name = "Block Fox News analytics & tracking",
    description = "Blocks the tracking you choose in the patch options.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(optOutOfDataSalePatch)

    dependsOn(gatedAnalyticsKillSwitchesPatch { isOptionOn(blockAnalyticsPatch, "analytics") })

    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "analytics",
        default = false,
        title = "Analytics and tracking services",
        description = "Stops the app's analytics, ad measurement, and marketing services.",
    )
    booleanOption(
        key = "dataSale",
        default = true,
        title = "Opt out of data sale & sharing",
        description = "Starts the app opted out of the sale and sharing of your data.",
    )

    execute {
        if (!isOptionOn(blockAnalyticsPatch, "analytics")) return@execute
        TRACKER_INITIALIZERS.forEach { disableInitializer(it) }

        val xidHooks = if (classDefByOrNull(XID_CLIENT) != null) {
            listOf(XidTrackAppLaunchFingerprint)
        } else {
            listOf(XidSendAppLaunchFingerprint, XidInitAdKitFingerprint)
        }
        (xidHooks + StartAppsFlyerFingerprint).forEach { it.method.returnEarly("return-void") }

        blockTrackers()
    }
}
