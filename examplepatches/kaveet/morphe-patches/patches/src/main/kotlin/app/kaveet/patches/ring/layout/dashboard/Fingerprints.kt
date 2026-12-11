package app.kaveet.patches.ring.layout.dashboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * `CompositeAdapter.f(sections)` shows the dashboard. Each section is a list of items keyed by item class,
 * such as `ShortcutsItem` or `PromoItem`, and every section of the dashboard is updated through it.
 */
internal object SubmitDashboardSectionsFingerprint : Fingerprint(
    definingClass = "Lcom/ringapp/maindashboard/util/CompositeAdapter;",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
    filters = listOf(
        methodCall(name = "submitList"),
    )
)
