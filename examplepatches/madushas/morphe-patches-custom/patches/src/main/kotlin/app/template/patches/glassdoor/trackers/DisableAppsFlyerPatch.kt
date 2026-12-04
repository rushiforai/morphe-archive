package app.template.patches.glassdoor.trackers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.GLASSDOOR_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.requireProgress




/**
 * Turns off AppsFlyer, Glassdoor's install-attribution and event analytics SDK.
 *
 * `AppsFlyerLib` is an abstract facade; the real implementation is the final class
 * `com.appsflyer.internal.AFa1uSDK` (the only class extending `AppsFlyerLib`). The app's
 * wrappers (`hy0`, `f8`, `ut0`, `k76`) call `AppsFlyerLib.getInstance()` and then
 * `start(...)` / `logEvent(...)` through it.
 *
 * This patch no-ops the concrete `start(...)` (×3 overloads — the SDK bootstrap that
 * registers the install and starts the attribution/analytics pipeline) and `logEvent(...)`
 * (×2 overloads — every analytics event) on `AFa1uSDK`. The getters the app also uses
 * (`getAppsFlyerUID`, `getHostPrefix`) keep returning their (now default) values so no
 * caller NPEs, and RudderStack's AppsFlyer integration sends nothing because the SDK is
 * never started.
 */
@Suppress("unused")
val glassdoorDisableAppsFlyerPatch = patch(
    name = "Disable AppsFlyer",
    description = "No-ops AppsFlyer's start() and logEvent() entry points, so no install " +
        "attribution or analytics events are sent.",
    default = true,
) {
    compatibleWith(GLASSDOOR_COMPATIBILITY)
    category("Privacy")

    execute {
        val cls = mutableClassDefByOrNull("Lcom/appsflyer/internal/AFa1uSDK;")

        fun noOp(m: MutableMethod?) {
            if (m == null) return
            m.clearBody()
            m.addInstructions(0, "return-void")
        }

        // Fail closed on a missing class too: the compat targets are version-pinned, so a
        // Glassdoor build we support must contain AppsFlyer. A silent skip here would ship
        // a build whose "Disable trackers" patch did nothing at all.
        val methods = cls?.methods
            ?: throw PatchException(
                "Glassdoor Disable trackers: AppsFlyer class Lcom/appsflyer/internal/AFa1uSDK; " +
                    "not found — re-audit (fail-closed).",
            )
        var matched = 0
        var noOped = 0
        for (m in methods) {
            if (m.returnType == "V" && (m.name == "start" || m.name == "logEvent")) {
                matched++
                noOp(m)
                noOped++
            }
        }
        // Fail-closed: the AppsFlyer class was found and its entry points matched, but
        // nothing was no-oped → the anchor moved and tracking would still be live.
        requireProgress(matched, noOped, "AppsFlyer start()/logEvent()")
    }
}
