package app.template.patches.strava.settings


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import org.w3c.dom.Element

/**
 * Strava ships a complete internal-tool suite — an HTTP network log, an
 * analytics-event cache browser with export, network endpoint/canary overrides,
 * a feature-switch editor, map diagnostics, a 24-locale language switcher and a
 * ~91-entry superuser console — and leaves every one of them non-exported, so
 * nothing outside the app can open them and (for nine of them) a server-driven
 * feature switch decides whether they run at all.
 *
 * This is the manifest half of "Show Strava's internal tools": flip
 * `android:exported` so the screens are reachable with an explicit intent
 * (`adb shell am start -n com.strava/<activity>` or a row in Morphe Settings).
 * The bytecode half ([InternalToolsPatch]) removes the code gate.
 *
 * Exporting an activity does not grant it data or credentials: each screen
 * still needs whatever state it always needed (a login for the athlete-backed
 * ones, a `networkEntryId` extra for the network-log detail, an `activity_id`
 * for the per-activity privacy-zone editor), and the nine code-gated screens
 * still finish() unless the feature switch says otherwise.
 */
internal val internalToolsManifestPatch = resourcePatch(
    name = "Export Strava's internal tools",
    description = "Makes Strava's own debug and diagnostic screens startable from " +
        "outside the app: Network log, Network settings, Analytics cache, Map settings, " +
        "feature switches, language switch and the other internal tools.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        val exported = document("AndroidManifest.xml").use { doc ->
            countExported(doc.getElementsByTagName("application").item(0) as Element, doc)
        }
        patchLog("Internal tools: exported $exported internal activities")
    }
}

/**
 * Flip `android:exported` on every component Strava keeps internal.
 *
 * The list is matched by name, not by position, and a name that is missing is
 * loud on stderr rather than silent — a renamed or removed screen in a new
 * Strava build should show up here.
 */
private fun countExported(application: Element, doc: org.w3c.dom.Document): Int {
    val wanted = setOf(
        // Server-driven feature-switch editor + experiment cohort override.
        "com.strava.featureswitchtools.ManageFeatureSwitchActivity",
        "com.strava.featureswitchtools.experiments.OverrideExperimentCohortActivity",
        // Modular UI + settings debug tools.
        "com.strava.modularframework.tools.DebugToolsActivity",
        "com.strava.superuser.DebugToolsSettingsActivity",
        // Analytics: event cache browser, toasts and DB export.
        "com.strava.superuser.AnalyticsCacheActivity",
        // Runtime locale switch (24 languages) and metering/promotions viewer.
        "com.strava.superuser.ChangeLanguageActivity",
        "com.strava.superuser.metering.ManageMeteringActivity",
        // Server "athlete characteristics" payload viewer.
        "com.strava.superuser.athletecharacteristics.AthleteCharacteristicsSuActivity",
        // Forced subscription-state sheet.
        "com.strava.superuser.subscription.ToggleSubscriptionFragmentActivity",
        // Network log (request/response inspector + share/export).
        "com.strava.nettools.NetworkLogActivity",
        "com.strava.nettools.NetworkLogDetailActivity",
        // Endpoint routing: canaries, staging, sandbox, localhost, language header.
        "com.strava.nettools.NetworkSettingsActivity",
        "com.strava.nettools.canaries.ServiceCanaryConfigurationActivity",
        "com.strava.nettools.canaries.ServiceCanaryListActivity",
        "com.strava.nettools.language.OverrideLanguageHeaderActivity",
        "com.strava.nettools.localhost.LocalhostEndpointOverrideActivity",
        // Map diagnostics: tile cache clear, FPS overlay, search bboxes.
        "com.strava.map.tools.MapSettingsActivity",
        // Billing testers and the subscription superuser launcher.
        "com.strava.billing.superuser.originproducts.OriginProductsTesterActivity",
        "com.strava.billing.superuser.productaccess.ProductAccessSuperUserActivity",
        "com.strava.billing.superuser.skubilling.SkuBillingTesterActivity",
        "com.strava.subscriptionssuperuser.SubscriptionSuperUserToolsActivity",
        "com.strava.subscriptionssuperuser.postcheckout.PostCheckoutOnboardingSuperUserActivity",
        "com.strava.subscriptionssuperuser.rive.SubscriptionsRiveSuperUserActivity",
        "com.strava.subscriptionssuperuser.runna.RunnaCharacteristicsSuperUserActivity",
        "com.strava.subscriptionssuperuser.samsung.SamsungPromotionalSuperUserActivity",
        "com.strava.subscriptionssuperuser.subscriptiondetail.SubscriptionDetailSuperUserActivity",
        "com.strava.subscriptionssuperuser.yearinsport.YearInSportSuperUserActivity",
        // The superuser console itself and its demo/hub screens.
        "com.strava.view.superuser.SuperUserToolsActivity",
        "com.strava.handset.superuser.CollapsingTabsScaffoldDemoActivity",
        "com.strava.widget.superuser.GoalsWidgetSuperUserActivity",
        // Age-assurance and AI-chat debug harnesses.
        "com.strava.ageassurance.debug.AgeSignalsDebugActivity",
        "com.strava.aichat.ui.debug.AiChatDebugActivity",
        // Privacy-zone editors (some are stock-exported; hide-entire-map is not).
        "com.strava.settings.view.privacyzones.HideEntireMapActivity",
        "com.strava.settings.view.privacyzones.LocalHideStartEndActivity",
    )

    var exported = 0
    val nodes = application.getElementsByTagName("activity")
    for (index in 0 until nodes.length) {
        val element = nodes.item(index) as Element
        val name = element.getAttribute("android:name")
        if (name in wanted) {
            element.setAttribute("android:exported", "true")
            exported++
        }
    }

    val missing = wanted.size - exported
    if (missing != 0) {
        patchLog(
            "Internal tools: WARNING $missing of ${wanted.size} internal activities " +
                "were not found in this manifest",
        )
    }

    // Marker the Extra Settings screen reads: the section appears only when this
    // patch is in the build, so a default-off patch stays invisible. A meta-data
    // element is used because a patched dex cannot call an extension class
    // (SESSION-LOG P3), and the value survives signing.
    val marker = doc.createElement("meta-data")
    marker.setAttribute("android:name", MORPHE_INTERNAL_TOOLS_MARKER)
    marker.setAttribute("android:value", "true")
    application.appendChild(marker)

    return exported
}

/** The manifest marker the Morphe Settings screen looks for. */
const val MORPHE_INTERNAL_TOOLS_MARKER = "morphe.strava.internal_tools"