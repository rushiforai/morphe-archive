package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods

/** Sets up Vodafone's own library, which treats every other package name as a test version of the app. */
internal val setUpLibrary =
    method("setUpLibrary") {
        strings(VODAFONE)
        calls { name("setIsProductionEnvironment") }
    }

/** Vodafone's remote configuration. */
private val config = klass("com.vodafone.selfservis.core.model.general.config.Config")

/** The parts of the remote configuration that tell which app version is required or recommended. */
internal val updateRules =
    listOf("getAndroidUpdate", "getVersionInfo2", "getFixForceUpdate")
        .associateWith { getter -> config.methods { name(getter) } }

/** Asks to update when logging in. Its function parameter is what "remind me later" does. */
internal val askToUpdate = method("askToUpdate") { strings(":onay:uyari") }
