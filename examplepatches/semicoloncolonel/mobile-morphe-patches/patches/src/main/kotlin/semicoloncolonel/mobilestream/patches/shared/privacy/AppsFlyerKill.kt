package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

// ─────────────────────────────────────────────────────────────────────────────
// AppsFlyer kill, on top of the host blocklist.
//
// The shared TrackerBlocker already blocks appsflyer.com / appsflyersdk.com at
// the network layer, so AppsFlyer cannot upload. This also stops it starting, so
// it never begins its session / collection loop on device.
//
// AppsFlyerLib is an abstract class; the concrete singleton is an obfuscated
// subclass (e.g. com.appsflyer.internal.AFa1uSDK / AFb1vSDK) whose name changes
// per build, so it is matched by superclass. Every start overload returns
// early: start(Context), start(Context, String), and start(Context, String,
// AppsFlyerRequestListener), and the newer start() and
// start(AppsFlyerRequestListener) that The Weather Channel 16.31.0's SDK
// declares instead. Bumble and Bumble For Friends call only start(Context)
// today; covering every overload keeps a later build that switches overloads
// from slipping through. Every logEvent overload returns early too, because
// logEvent uploads in-app events even when start never ran (The Weather
// Channel 16.31.0 logs events this way). init(...) is left intact because
// callers chain on its returned instance. A missing AppsFlyer is a no-op, so
// this never fails a build.
// ─────────────────────────────────────────────────────────────────────────────

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val KILLED_METHODS = setOf("start", "logEvent")

internal object AppsFlyerStartFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.superclass == APPSFLYER_LIB && method.name == "start"
    }
)

internal fun BytecodePatchContext.killAppsFlyer() {
    if (AppsFlyerStartFingerprint.methodOrNull == null) return
    AppsFlyerStartFingerprint.classDef.methods
        .filter { it.name in KILLED_METHODS && it.returnType == "V" && it.implementation != null }
        .forEach { it.addInstructions(0, "return-void") }
}
