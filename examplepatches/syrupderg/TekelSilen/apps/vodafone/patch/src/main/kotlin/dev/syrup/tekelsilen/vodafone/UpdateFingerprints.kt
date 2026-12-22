package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.klass
import app.reseam.patch.method

/** Sets up Vodafone's own library, which treats every other package name as a test version of the app. */
internal val setUpLibrary =
    method("setUpLibrary") {
        strings(VODAFONE)
        calls { name("setIsProductionEnvironment") }
    }

/** Vodafone's remote configuration. */
internal val config = klass("com.vodafone.selfservis.core.model.general.config.Config")

/** Asks to update when logging in. Its function parameter is what "remind me later" does. */
internal val askToUpdate = method("askToUpdate") { strings("onClickPositiveButton", ":onay:uyari") }
