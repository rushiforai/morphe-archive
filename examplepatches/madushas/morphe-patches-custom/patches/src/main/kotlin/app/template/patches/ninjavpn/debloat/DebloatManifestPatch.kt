package app.template.patches.ninjavpn.debloat

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import org.w3c.dom.Element

/**
 * Dead infrastructure pulled in transitively by AdMob / Play Core:
 *
 *  - `androidx.work` — Ninja VPN never references `WorkManager` (no startup provider is
 *    declared either, so it is not even initialized); the components are inert.
 *  - `androidx.room.MultiInstanceInvalidationService` — Room is only present for
 *    WorkManager's database; the app's own store is a `SQLiteOpenHelper`.
 *  - `androidx.work.impl.diagnostics.DiagnosticsReceiver` — an exported debug receiver.
 *
 * Disabling manifest components keeps the classes in the dex (no structural risk) while
 * removing the process entry points.
 */
internal val NINJA_DEBLOAT_COMPONENTS = listOf(
    "androidx.work.impl.background.systemalarm.SystemAlarmService",
    "androidx.work.impl.background.systemjob.SystemJobService",
    "androidx.work.impl.foreground.SystemForegroundService",
    "androidx.work.impl.utils.ForceStopRunnable\$BroadcastReceiver",
    "androidx.work.impl.background.systemalarm.ConstraintProxy\$BatteryChargingProxy",
    "androidx.work.impl.background.systemalarm.ConstraintProxy\$BatteryNotLowProxy",
    "androidx.work.impl.background.systemalarm.ConstraintProxy\$StorageNotLowProxy",
    "androidx.work.impl.background.systemalarm.ConstraintProxy\$NetworkStateProxy",
    "androidx.work.impl.background.systemalarm.RescheduleReceiver",
    "androidx.work.impl.background.systemalarm.ConstraintProxyUpdateReceiver",
    "androidx.work.impl.diagnostics.DiagnosticsReceiver",
    "androidx.room.MultiInstanceInvalidationService",
)

/** Disables dead WorkManager / Room / diagnostics components in the manifest. */
@Suppress("unused")
val ninjaDebloatManifestPatch = resourcePatch(
    name = "Debloat manifest",
    description = "Disables the unused WorkManager, Room multi-instance and diagnostics " +
        "components that Ninja VPN ships transitively through AdMob / Play Core. Keeps the " +
        "VPN, billing and Firebase components the app actually uses.",
    default = true,
) {
    category("Debloat")
    compatibleWith(NINJAVPN_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use(::applyNinjaDebloatManifest)
    }
}

/** Idempotent manifest cleanup shared with the unit tests. */
internal fun applyNinjaDebloatManifest(document: org.w3c.dom.Document) {
    val elements = document.getElementsByTagName("*")
    val disabled = mutableSetOf<String>()
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        val name = element.getAttribute("android:name")
        if (name !in NINJA_DEBLOAT_COMPONENTS) continue
        element.setAttribute("android:enabled", "false")
        if (element.getAttribute("android:exported").isNotEmpty()) {
            element.setAttribute("android:exported", "false")
        }
        disabled += name
    }
    val missing = NINJA_DEBLOAT_COMPONENTS.filterNot { it in disabled }
    if (missing.isNotEmpty()) {
        throw PatchException(
            "Debloat manifest: components not found: " + missing.joinToString(", "),
        )
    }
}
