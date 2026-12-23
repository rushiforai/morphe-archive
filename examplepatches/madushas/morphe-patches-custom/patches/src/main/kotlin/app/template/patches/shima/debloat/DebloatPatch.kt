package app.template.patches.shima.debloat

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.SHIMA_COMPATIBILITY
import app.template.patches.shared.patchLog
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MANIFEST = "AndroidManifest.xml"

/**
 * Legacy permissions capped below Shima's minimum supported SDK.
 *
 * `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` carry `maxSdkVersion=28` and
 * `BLUETOOTH` carries `maxSdkVersion=30`, while minSdk is 32: on every device the
 * app supports they can never be granted. They are removed only when their
 * `maxSdkVersion` is actually below the minimum target SDK; a future build that
 * makes one live is kept and logged instead.
 */
internal val SHIMA_LEGACY_PERMISSIONS = listOf(
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.BLUETOOTH",
)

/**
 * Inert manifest components.
 *
 * Google DataTransport is the telemetry transport pulled in transitively, but
 * 0.7.0 has no producer: nothing references `TransportFactory`/`TransportRuntime`
 * outside the transport package itself. Disabling its backend discovery, job
 * service and alarm receiver removes the background surface without losing a
 * sender (verified on 0.7.0; 0.5.1 has the same four transport classes).
 *
 * `ProfileInstallReceiver` is the exported, `DUMP`-permission shell interface for
 * manually installing baseline profiles. The startup profile install runs from
 * `ProfileInstallerInitializer` through `InitializationProvider`, not this
 * receiver, so disabling it only removes an exported debug entry point.
 */
internal val SHIMA_INERT_COMPONENTS = listOf(
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    "androidx.profileinstaller.ProfileInstallReceiver",
)

internal data class ShimaDebloatResult(
    val removedPermissions: List<String>,
    val disabledComponents: List<String>,
)

/**
 * Applies the debloat edits to a decoded manifest.
 *
 * Pure so the anchors are testable without a full patch run. Components are
 * disabled rather than deleted, keeping every manifest reference resolvable.
 */
internal fun applyShimaDebloatManifest(document: Document, minSdk: Int): ShimaDebloatResult {
    val disabled = mutableListOf<String>()
    for (tag in listOf("provider", "service", "receiver")) {
        val nodes = document.getElementsByTagName(tag)
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as? Element ?: continue
            val name = element.getAttribute("android:name")
            if (name in SHIMA_INERT_COMPONENTS) {
                element.setAttribute("android:enabled", "false")
                disabled += name
            }
        }
    }

    val removed = mutableListOf<String>()
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val element = permissions.item(i) as? Element ?: continue
        val name = element.getAttribute("android:name")
        if (name !in SHIMA_LEGACY_PERMISSIONS) continue
        val maxSdk = element.getAttribute("android:maxSdkVersion").toIntOrNull()
        if (maxSdk != null && maxSdk < minSdk) {
            element.parentNode.removeChild(element)
            removed += name
        } else {
            patchLog("[shimaDebloat] keeping live permission $name (maxSdk=${maxSdk ?: "none"})")
        }
    }

    return ShimaDebloatResult(removed.sorted(), disabled.sorted())
}

/**
 * Removes inert manifest surface from Shima+: permissions that can never be
 * granted on a supported Android version, and background components with no
 * producer or debug-only purpose.
 */
@Suppress("unused")
val shimaDebloatPatch = resourcePatch(
    name = "Debloat",
    description = "Drops storage/Bluetooth permissions capped below minSdk 32 and disables " +
        "the inert Google DataTransport components plus the exported baseline-profile " +
        "install receiver.",
    default = true,
) {
    category("Debloat")
    compatibleWith(SHIMA_COMPATIBILITY)

    execute {
        val minSdk = SHIMA_COMPATIBILITY.targets.mapNotNull { it.minSdk }.minOrNull() ?: 32
        document(MANIFEST).use { doc ->
            val result = applyShimaDebloatManifest(doc, minSdk)
            patchLog(
                "[shimaDebloat] removed permissions=${result.removedPermissions} " +
                    "disabled components=${result.disabledComponents}",
            )
            check(result.removedPermissions.isNotEmpty() || result.disabledComponents.isNotEmpty()) {
                "Shima debloat: no anchor matched in this build. Re-audit."
            }
        }
    }
}
