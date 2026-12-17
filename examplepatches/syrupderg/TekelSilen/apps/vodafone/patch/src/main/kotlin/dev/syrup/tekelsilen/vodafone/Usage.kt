package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.Opcode
import dev.syrup.tekelsilen.extension.bindings.HappyPage
import dev.syrup.tekelsilen.extension.bindings.HomeUsage
import dev.syrup.tekelsilen.extension.bindings.UsedAmount
import dev.syrup.tekelsilen.extension.bindings.WheelCard

// The extension draws with the app's own obfuscated code, so these names only fit the supported version.

private const val POSTPAID_USAGE =
    "com.vodafone.selfservis.feature.squad.care.ui.remainingusagepanel.postpaid.RemainingUseComponent"
private const val HOME_FRAGMENT = "qx.u"

val usageOnHome = patch(PatchStrings.usageOnHome) {
    description(PatchStrings.usageOnHomeDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("usage_on_home")
        // The home screen of postpaid lines makes its usage card visible as soon as it is created.
        klass(HOME_FRAGMENT).methods { accesses { type(POSTPAID_USAGE) } }
            .points("showUsageCard") {
                field { type(POSTPAID_USAGE) }
                then { invokeVirtual { name("setVisibility") } }
            }.single()
            .captureArgumentAs("card", 0)
            .after { HomeUsage.onHomeCreated(capture("card")) }
        // Called with the usage data each time the home screen loads or refreshes.
        methodOf(POSTPAID_USAGE, "c").after { HomeUsage.onUsageLoaded(thisObject) }
    }
}

val wheelOnHome = patch(PatchStrings.wheelOnHome) {
    description(PatchStrings.wheelOnHomeDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("wheel_on_home")
        methodOf(POSTPAID_BILL, "<init>").after { WheelCard.add(thisObject) }
    }
}

/** The remaining and total amount of one bar of the tariff card. */
private const val BAR = "r40.f"

/** The composables of the usage page. */
private const val USAGE_UI = "s40.a"

val showUsedAmounts = patch(PatchStrings.showUsedAmounts) {
    description(PatchStrings.showUsedAmountsDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("used_amounts")
        // Creates a bar from what the server sent.
        methodOf("t40.t", "q").after { whenNotNull(result) { UsedAmount.remember(param(0), result) } }
        // Internet, and the minutes and SMS next to each other. Both end with drawing the bar.
        listOf("r", "c0").forEach { name ->
            methodOf(USAGE_UI, name).points("drawBar") { invokeStatic { owner(USAGE_UI); name("L") } }.single()
                // Whether the amount is unlimited is read from the bar just before.
                .previous { opcode(Opcode.IGET_BOOLEAN); field { owner(BAR) } }.captureArgumentAs("bar", 0)
                .next { invokeStatic { owner(USAGE_UI); name("L") } }.captureArgumentAs("composer", 3)
                .after { UsedAmount.show(capture("bar"), capture("composer")) }
        }
    }
}

private const val WEB_LISTENERS = "com.vodafone.selfservis.core.ui.components.webview"

/** The web client of the screens that show a website, such as Vodafone Happy. */
private val webClient =
    klass("webClient") {
        extends("android.webkit.WebViewClient")
        hasInstanceField("$WEB_LISTENERS.WebClientListener")
        hasInstanceField("$WEB_LISTENERS.UrlLoadingListener")
    }

val skipHappyAnimation = patch(PatchStrings.skipHappyAnimation) {
    description(PatchStrings.skipHappyAnimationDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("skip_happy_animation")
        webClient.method("onPageStarted").before { HappyPage.onPageStarted(param(0), param(1)) }
    }
}
