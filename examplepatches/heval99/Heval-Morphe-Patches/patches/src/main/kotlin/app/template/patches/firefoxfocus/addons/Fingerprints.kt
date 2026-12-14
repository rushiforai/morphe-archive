package app.template.patches.firefoxfocus.addons

import app.morphe.patcher.Fingerprint

internal const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/template/extension/firefoxfocus/FocusAddons;"

internal const val WEB_EXTENSION_CONTROLLER = "Lorg/mozilla/geckoview/WebExtensionController;"
internal const val PROMPT_DELEGATE = "Lorg/mozilla/geckoview/WebExtensionController\$PromptDelegate;"
internal const val WEB_EXTENSION_ACTION = "Lorg/mozilla/geckoview/WebExtension\$Action;"
internal const val GECKO_RESULT = "Lorg/mozilla/geckoview/GeckoResult;"
internal const val FOCUS_APPLICATION = "Lorg/mozilla/focus/FocusApplication;"
internal const val BROWSER_MENU = "Lorg/mozilla/focus/menu/browser/BrowserMenu;"
internal const val MENU_MIDDLEWARE = "Lorg/mozilla/focus/menu/MenuMiddleware;"
internal const val MENU_ITEM_TAPPED = "Lorg/mozilla/focus/menu/MenuItemTapped;"
internal const val SYMBOLS_CLASS_DESCRIPTOR = "Lapp/template/extension/firefoxfocus/FocusSymbols;"

// Focus's own classes (org.mozilla.focus.*) and GeckoView (org.mozilla.geckoview.**, kept by its
// consumer rules) keep their names, so they are stable anchors. Since 162.0 R8 renames most
// Android Components classes (mozilla.components.*): nothing here names one of them; the patch
// resolves them from Focus code and Kotlin data-class toString() labels (FocusSymbols.kt).

// WebExtensionController.setPromptDelegate(PromptDelegate): Android Components' GeckoEngine
// registers its prompt delegate here from FocusApplication.onCreate (WebExtensionSupport.initialize).
object SetPromptDelegateFingerprint : Fingerprint(
    definingClass = WEB_EXTENSION_CONTROLLER,
    name = "setPromptDelegate",
    returnType = "V",
    parameters = listOf(PROMPT_DELEGATE),
)

object FocusApplicationOnCreateFingerprint : Fingerprint(
    definingClass = FOCUS_APPLICATION,
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

// BrowserMenu.menuGroupsFor(BrowserState, Drawable): builds the groups of Focus's Compose browser
// menu (159 replaced Android Components' WebExtensionBrowserMenuBuilder with it), for the first
// state and on every BrowserState change. 162.0 renames BrowserState (Ljg0;), so only the count
// and the Drawable are pinned; R8 narrows the List return type (ArrayList since 159). The
// synthetic access$menuGroupsFor bridge has another name and three parameters.
object BrowserMenuGroupsFingerprint : Fingerprint(
    definingClass = BROWSER_MENU,
    name = "menuGroupsFor",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            method.parameterTypes[1].toString() == "Landroid/graphics/drawable/Drawable;" &&
            (method.returnType == "Ljava/util/ArrayList;" || method.returnType == "Ljava/util/List;") &&
            method.implementation != null
    },
)

// WebExtensionState.toString(): Android Components' data class, renamed by R8 in 162.0 (Lwx8;),
// keeps its Kotlin toString labels. The labels name its fields (FocusSymbols.kt).
object WebExtensionStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("WebExtensionState(id="),
)

// MenuMiddleware.invoke(Store, Function1, MenuAction): the browser menu's middleware, which sees
// every tap (MenuItemTapped) first. 159.0.1 keeps only the erased Function3 bridge
// (Object, Object, Object)Object, so the parameter types are not pinned, only their count.
object MenuMiddlewareInvokeFingerprint : Fingerprint(
    definingClass = MENU_MIDDLEWARE,
    name = "invoke",
    custom = { method, _ -> method.parameterTypes.size == 3 && method.implementation != null },
)

// WebExtension$Action.openPopup(GeckoResult<GeckoSession>, String popupUri): both popup paths end
// here (the action click's onTogglePopup and the controller's OpenPopup message).
object ActionOpenPopupFingerprint : Fingerprint(
    definingClass = WEB_EXTENSION_ACTION,
    name = "openPopup",
    returnType = "V",
    parameters = listOf(GECKO_RESULT, "Ljava/lang/String;"),
)
