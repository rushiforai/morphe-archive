package io.github.sabopura.violatv.layout

import app.morphe.patcher.patch.resourcePatch
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Registry
import org.w3c.dom.Element

private const val WATCH_JOB = "io.github.sabopura.violatv.watch.WatchJob"
private const val DIGEST = "io.github.sabopura.violatv.ui.DigestActivity"

/**
 * Declares the job that looks at the favorite channels while the app is closed. Twitch's WorkManager is shrunk out
 * of reach (its classes change names each version), so ViolaTV asks Android's JobScheduler itself, which needs a
 * JobService of its own: unexported, and bound only by the system (BIND_JOB_SERVICE). It runs nothing until the
 * feature's switch schedules it. The morning digest's card is a screen of its own, unexported (only its notification
 * opens it), in a task of its own that stays out of the recent apps. Gate G9 matches the added elements against these
 * records.
 */
internal val watchManifestPatch = resourcePatch {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val service = manifest.createElement("service")
            service.setAttribute("android:name", WATCH_JOB)
            service.setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            service.setAttribute("android:exported", "false")
            application.appendChild(service)
            Ledger.record(Injection(Registry.watch.id, "Manifest", "+service: $WATCH_JOB"))
            val card = manifest.createElement("activity")
            card.setAttribute("android:name", DIGEST)
            card.setAttribute("android:exported", "false")
            card.setAttribute("android:taskAffinity", "")
            card.setAttribute("android:excludeFromRecents", "true")
            application.appendChild(card)
            Ledger.record(Injection(Registry.watch.id, "Manifest", "+activity: $DIGEST"))
        }
    }
}
