package app.morphe.patches.yahoofantasy.misc.clone

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.all.misc.clone.applyGetPackageName
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.patches.yahoofantasy.shared.Constants.YAHOO_FANTASY_PACKAGE_NAME
import org.w3c.dom.Element

/**
 * Android gives each account type to the one app that declares it. The original app declares
 * Yahoo's, so when both are installed the clone cannot add Yahoo accounts and sign-in crashes.
 * The clone gets its own type, which still starts with the original so Yahoo's checks accept it.
 */
private val accountTypeResourcePatch = resourcePatch {
    execute {
        document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val string = strings.item(i) as Element
                if (string.getAttribute("name") == "account_type") {
                    string.textContent = string.textContent + ".morphe"
                }
            }
        }
    }
}

/**
 * Yahoo's sign-in code registers the app with Yahoo's servers using the app's package name, and finds
 * the signed statement for that registration (a raw resource) with it. Both belong to the original
 * package name, so a cloned app, which has another package name, cannot sign in.
 */
@Suppress("unused")
val clonedAppSignInPatch = bytecodePatch(
    name = "Support cloned app sign-in",
    description = "Lets an app cloned with \"Clone app\" sign in: Yahoo's sign-in code is given the original package name, and accounts get a type of their own.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(accountTypeResourcePatch)

    execute {
        applyGetPackageName(
            YAHOO_FANTASY_PACKAGE_NAME,
            "Lcom/oath/mobile/platform/phoenix/core/ClientRegistration;",
        )
    }
}
