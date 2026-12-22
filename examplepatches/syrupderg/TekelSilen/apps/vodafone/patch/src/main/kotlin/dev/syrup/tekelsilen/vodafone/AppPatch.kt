package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.App
import dev.syrup.tekelsilen.extension.bindings.Links

/** Lets extensions use the app where no screen is at hand, such as for its texts. */
internal val appContext = patch {
    compatibleWith(VODAFONE)

    execute {
        appStart.after { App.started(thisObject) }
        log.info("App: ${appStart.descriptor} hands the app to the extensions.")
    }
}

/** Lets extensions open the app's own links. */
internal val appLinks = patch {
    compatibleWith(VODAFONE)

    execute {
        // The app's link router is obfuscated, so the extension reaches it through this function.
        Links.open.implement {
            call(openDeeplink, param(0), param(1), nullObject)
            returnVoid()
        }
        log.info("Links: extensions open app links with ${openDeeplink.descriptor}.")
    }
}
