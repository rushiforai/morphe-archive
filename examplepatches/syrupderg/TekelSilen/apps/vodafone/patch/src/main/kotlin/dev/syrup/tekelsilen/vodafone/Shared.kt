package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.ToggleSetting
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.whenEnabled

internal const val VODAFONE = "com.vodafone.selfservis"

internal const val LIST = "java.util.List"
internal const val FUNCTION = "kotlin.jvm.functions.Function0"
private const val GONE = 8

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

internal const val NOTIFY_COUNT = "com.vodafone.selfservis.core.model.data.api.NotifyCount"

/** A field as smali writes it, for patch-time logs. */
internal val FieldTarget.descriptor get() = "$owner->$name:$type"

/** The only method with this name in a class whose name is not obfuscated. */
internal fun methodOf(className: String, name: String): MethodTarget = klass(className).method(name)

/** Several methods of a class whose names are not obfuscated. */
internal fun methodsOf(className: String, vararg names: String): List<MethodTarget> =
    names.map { methodOf(className, it) }

/** Makes nullable getters report that the server sent nothing, while the setting is on. */
internal fun PatchRuntime.returnNull(getters: List<MethodTarget>, setting: ToggleSetting) =
    gate(setting) {
        getters.forEach {
            it.alwaysReturnNull()
            log.info("${setting.key}: ${it.descriptor} returns null.")
        }
    }

/**
 * Overrides View.setVisibility so a view stays gone no matter what the app asks for, while the setting is on.
 * This has to be an added method, because only it can call the superclass.
 */
internal fun PatchRuntime.keepGone(viewClass: String, setting: ToggleSetting) {
    val view = klass(viewClass)
    check(view.classDef.method("setVisibility", "(I)V") == null) { "$viewClass already has a method setVisibility" }
    view.addMethod("setVisibility", "(I)V") {
        whenEnabled(setting) { param(0).assign(int(GONE)) }
        thisObject.callSuper(view.classDef.superclass!!, "setVisibility", "(I)V", param(0))
        returnVoid()
    }
    log.info("${setting.key}: ${view.descriptor} stays gone.")
}

/** The name of an extension class as XML files write it. */
internal fun app.reseam.patch.ExtClass.xmlName() = descriptor.removeSurrounding("L", ";").replace('/', '.')
