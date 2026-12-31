package io.github.slyakotdev.patches.weathernetwork.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.weathernetwork.misc.weatherNetworkRuntimePatch
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK
import io.github.slyakotdev.patches.weathernetwork.shared.WEATHER_EXTENSION
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.methodIn
import io.github.slyakotdev.patches.weathernetwork.shared.prepend
import io.github.slyakotdev.patches.weathernetwork.shared.resolvePromiseNotPresented
import io.github.slyakotdev.patches.weathernetwork.shared.resolvePromiseNull
import io.github.slyakotdev.patches.weathernetwork.shared.returnBoxedFalse
import io.github.slyakotdev.patches.weathernetwork.shared.returnNull
import io.github.slyakotdev.patches.weathernetwork.shared.returnUnit
import io.github.slyakotdev.patches.weathernetwork.shared.returnVoid

@Suppress("unused")
val hideSubscriptionPatch = patch(
    name = "Hide subscription & paywall",
    description = "Removes the Remove Ads / subscription entry points and blocks RevenueCat paywalls and the " +
        "customer center in The Weather Network 7.18.1.11215 and 8.0.0.12544. In 7.18 the drawer's Remove Ads " +
        "row and ad-free banner are hidden and RevenueCat is not configured. In 8.0 the settings Remove Ads " +
        "row and ad-free callouts are hidden, paywall/customer-center activities close immediately, and the " +
        "React Native paywall methods report NOT_PRESENTED without showing UI. Existing purchases are not " +
        "granted or faked; in 7.18 RevenueCat is disabled, so use Remove ads to keep the ad-free entitlement.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(weatherNetworkRuntimePatch)

    execute {
        if (isWeatherNetwork8()) {
            patchSubscription8()
        } else {
            patchSubscription7()
        }
    }
}

private fun patchSubscription7() {
    // Hide the Remove Ads drawer row and the ad-free Compose callout.
    resourceXml("res/layout/fragment_navigation_drawer.xml").use { layout ->
        val hidden = layout.elements()
            .filter {
                it.attribute("android:id") == "@id/drawer_premium" ||
                    it.attribute("android:id") == "@id/no_ads_callout"
            }
            .toList()
        check(hidden.size == 2) {
            "Expected drawer_premium and no_ads_callout in fragment_navigation_drawer.xml, found ${hidden.size}"
        }
        hidden.forEach { it.setAttribute("android:visibility", "gone") }
    }

    // Paywall activity closes immediately after super.onCreate.
    methodIn(
        "Lcom/pelmorex/android/features/premium/view/PayWallActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
    ).prepend(
        """
            invoke-super {p0, p1}, Ldagger/android/support/DaggerAppCompatActivity;->onCreate(Landroid/os/Bundle;)V
            invoke-virtual {p0}, Lcom/pelmorex/android/features/premium/view/PayWallActivity;->finish()V
            return-void
        """.trimIndent(),
    )

    // RevenueCat interactor: never configure or call the network.
    val revenueCat = "Lvm/a;"
    methodIn(revenueCat, "j", listOf("Landroid/content/Context;"), "V").returnVoid()
    methodIn(revenueCat, "a", listOf("Le90/e;"), "Ljava/lang/Object;").returnBoxedFalse()
    methodIn(revenueCat, "b", listOf("Le90/e;"), "Ljava/lang/Object;").returnNull()
    methodIn(revenueCat, "c", listOf("Ljava/lang/String;", "Le90/e;"), "Ljava/lang/Object;").returnNull()
    methodIn(revenueCat, "f", listOf("Le90/e;"), "Ljava/lang/Object;").returnUnit()
    methodIn(revenueCat, "g", listOf("Le90/e;"), "Ljava/lang/Object;").returnBoxedFalse()
    methodIn(
        revenueCat,
        "k",
        listOf("Ljava/lang/String;", "Le90/e;"),
        "Ljava/lang/Object;",
    ).returnUnit()
}

private fun patchSubscription8() {
    // Mark this patch as selected before the shared runtime watcher starts; only this
    // flag makes PatchUi hide the Settings Remove Ads row and ad-free callouts.
    methodIn(
        "Lcom/pelmorex/gap/MainActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
    ).prepend(
        "invoke-static {}, ${WEATHER_EXTENSION}PatchUi;->enableHideSubscription()V",
    )

    for (activity in listOf(
        "Lcom/revenuecat/purchases/ui/revenuecatui/activity/PaywallActivity;",
        "Lcom/revenuecat/purchases/ui/revenuecatui/customercenter/CustomerCenterActivity;",
    )) {
        methodIn(activity, "onCreate", listOf("Landroid/os/Bundle;"), "V").prepend(
            """
                invoke-super {p0, p1}, Landroidx/activity/j;->onCreate(Landroid/os/Bundle;)V
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent(),
        )
    }

    // React Native paywall bridge: resolve as NOT_PRESENTED without opening the paywall.
    val paywalls = "Lcom/revenuecat/purchases/react/ui/RNPaywallsModule;"
    methodIn(
        paywalls,
        "presentPaywall",
        listOf(
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableMap;",
            "Ljava/lang/Boolean;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableMap;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNotPresented()
    methodIn(
        paywalls,
        "presentPaywallIfNeeded",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableMap;",
            "Z",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableMap;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNotPresented()

    // React Native customer-center bridge: resolve without opening it.
    methodIn(
        "Lcom/revenuecat/purchases/react/ui/RNCustomerCenterModule;",
        "presentCustomerCenter",
        listOf("Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
}
