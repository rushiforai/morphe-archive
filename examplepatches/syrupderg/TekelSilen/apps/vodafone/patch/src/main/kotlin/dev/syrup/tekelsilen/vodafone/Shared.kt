package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.Settings

internal val VODAFONE = "com.vodafone.selfservis"("21.3.1")

internal const val VIEW = "android.view.View"
internal const val LIST = "java.util.List"
internal const val GONE = 8

private const val TEALIUM_MODEL = "com.vodafone.selfservis.core.analytics.tealium.model"

// Responses of the remote commands that decide which promotions are shown.
internal const val HOME_RESPONSE = "$TEALIUM_MODEL.HomePageTealiumItemResponse"
internal const val FIXED_HOME_RESPONSE = "$TEALIUM_MODEL.FixedHomePagePayload"
internal const val IN_APP_RESPONSE = "$TEALIUM_MODEL.InAppPopUpResponse"
internal const val BUSINESS_HOME_RESPONSE =
    "com.vodafone.selfservis.feature.squad.vbu.model.analytics.VbuHomePageTealiumItemResponse"

internal const val POSTPAID_BILL =
    "com.vodafone.selfservis.core.ui.growth.postpaid.lastinvoicelarge.LastInvoiceLargeComponent"
internal const val SUPER_APP_CATEGORIES =
    "com.vodafone.selfservis.core.ui.dashboard.superAppHomeCategory.SuperAppHomeCategory"

/** The only method with this name in a class whose name is not obfuscated. */
internal fun methodOf(className: String, name: String): MethodTarget = klass(className).method(name)

/** Adds a switch to the settings page. */
internal fun offerSwitch(switch: String) = Settings.offerAll.target.before { Settings.offer(string(switch)) }

/** Adds code that only runs in the app while the switch is on. */
internal fun CodeScope.whenOn(switch: String, block: CodeScope.() -> Unit) =
    whenTrue(Settings.isOn(string(switch)), block)

/** Makes a void method do nothing while the switch is on. */
internal fun MethodTarget.disable(switch: String) = before { whenOn(switch) { returnVoid() } }

/** Makes nullable getters report that the server sent nothing, while the switch is on. */
internal fun returnNull(className: String, vararg getters: String, switch: String) =
    getters.forEach { getter -> methodOf(className, getter).before { whenOn(switch) { returnNull() } } }

/** Overrides View.setVisibility so a view stays gone no matter what the app asks for, while the switch is on. */
internal fun keepGone(viewClass: String, switch: String) {
    val view = klass(viewClass)
    check(view.classDef.method("setVisibility", "(I)V") == null) { "$viewClass already has a method setVisibility" }
    view.addMethod("setVisibility", "(I)V") {
        whenOn(switch) { param(0).assign(int(GONE)) }
        thisObject.callSuper(view.classDef.superclass!!, "setVisibility", "(I)V", param(0))
        returnVoid()
    }
}

internal fun ValueRef.hide(scope: CodeScope) = callVirtual(VIEW, "setVisibility", "(I)V", scope.int(GONE))
