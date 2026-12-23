package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

private const val GENERAL_MODEL = "com.vodafone.selfservis.core.model.general"
internal const val DETAILED_PACKAGE = "$GENERAL_MODEL.DetailedPackageInfo"
internal const val USAGES = "$GENERAL_MODEL.GetPackageListWithDetail"

/** The small usage card of the home screen of postpaid lines. */
private val usageCard =
    klass("com.vodafone.selfservis.feature.squad.care.ui.remainingusagepanel.postpaid.RemainingUseComponent")

internal val createUsageCard = usageCard.method("<init>")

/** Gives the usage card its usages, each time the home screen loads or refreshes. Its setter takes no list. */
internal val usageLoaded =
    method("usageLoaded") {
        inClass(usageCard)
        hasParam(LIST)
    }

/** One bar of the tariff card of the "Kalan Kullanımlarım" page: what is left, the total, and more. */
private val usageBar =
    classTarget("usageBar") {
        method("usageBarToString") { stringsStartingWith("UsageSummaryUiModel(remainingText=") }.method.classDef
    }

internal val createBar = usageBar.method("<init>")

/** Creates a bar from a package that the server sent. */
internal val createUsageBar =
    method("createUsageBar") {
        params(DETAILED_PACKAGE, Type.String)
    }

/** The sizes of the fill of a bar of the "Kalan Kullanımlarım" page. */
private val progressMetrics =
    classTarget("progressMetrics") {
        method("progressMetricsToString") { stringsStartingWith("RemainingUsageProgressMetrics(progress=") }
            .method.classDef
    }

/** The look of the fill. Its only long is the color of the glow, which has the color of the bar. */
internal val progressStyle =
    classTarget("progressStyle") {
        method("progressStyleToString") { stringsStartingWith("RemainingUsageProgressStyle(backFillColor=") }
            .method.classDef
    }

/** Draws the fill of a bar, a gradient that ends in the app's red. */
internal val usageFill = method("usageFill") { hasParam(progressMetrics.descriptor) }

/** Creates the gradient of the fill from a list of colors. Other screens use it too. */
internal val createGradient =
    method("createGradient") {
        calledBy(usageFill)
        hasParam(LIST)
    }

/** The constructor that puts a color of Compose, which is a long, into an object that a list can hold. */
internal val boxColor =
    method("boxColor") {
        calledBy(usageFill)
        params(Type.Long)
    }

/** The content of a bar: it measures the fill and draws it, with a glow color it is created with. */
internal val createUsageFillContent =
    classTarget("usageFillContent") {
        method("usageFillContentInvoke") { calls(progressMetrics.method("<init>")) }.method.classDef
    }.method("<init>")
