package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

private const val GENERAL_MODEL = "com.vodafone.selfservis.core.model.general"
private const val DETAILED_PACKAGE = "$GENERAL_MODEL.DetailedPackageInfo"

/** The small usage card of the home screen of postpaid lines. */
internal val usageCard =
    klass("com.vodafone.selfservis.feature.squad.care.ui.remainingusagepanel.postpaid.RemainingUseComponent")

/** Gives the usage card its usages, each time the home screen loads or refreshes. */
internal val usageLoaded =
    method("usageLoaded") {
        inClass(usageCard)
        params("$GENERAL_MODEL.GetPackageListWithDetail", "java.lang.Boolean", LIST)
    }

/** One bar of the tariff card of the "Kalan Kullanımlarım" page: what is left, the total, and more. */
internal val usageBar =
    classTarget("usageBar") {
        method("usageBarToString") { stringsStartingWith("UsageSummaryUiModel(remainingText=") }.method.classDef
    }

/** Creates a bar from a package that the server sent. */
internal val createUsageBar =
    method("createUsageBar") {
        params(DETAILED_PACKAGE, Type.String)
        returns(usageBar.descriptor)
    }

private val progressMetricsToString =
    method("progressMetricsToString") { stringsStartingWith("RemainingUsageProgressMetrics(progress=") }

/** The sizes of the fill of a bar of the "Kalan Kullanımlarım" page. */
private val progressMetrics = classTarget("progressMetrics") { progressMetricsToString.method.classDef }

/** The share of the bar that is filled, which is the share left. */
internal val fillProgress =
    progressMetricsToString.point {
        string("RemainingUsageProgressMetrics(progress=")
        then(within = 3) { field { type(Type.Float) } }
    }.field("fillProgress")

/** Draws the fill of a bar, a gradient that ends in the app's red. */
internal val usageFill = method("usageFill") { hasParam(progressMetrics.descriptor) }

/** The content of a bar: it measures the fill and draws it, with a glow color it is created with. */
internal val usageFillContent =
    classTarget("usageFillContent") {
        method("usageFillContentInvoke") {
            calls(usageFill)
            calls(progressMetrics.method("<init>"))
        }.method.classDef
    }
