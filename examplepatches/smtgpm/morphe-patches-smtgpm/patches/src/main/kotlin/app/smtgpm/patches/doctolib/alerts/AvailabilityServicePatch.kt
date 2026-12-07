/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.alerts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.smtgpm.patches.doctolib.shared.Constants.COMPATIBILITY_DOCTOLIB
import org.w3c.dom.Element

private const val SERVICE = "app.smtgpm.extension.doctolib.AvailabilityService"

/** SHA-256 of the signing certificate of the Doctolib alerts companion app as built by smtgpm. */
private const val ALERTS_APP_CERTIFICATE =
    "1632e84510592bb7d404ad26305d7c1529477b7d2a2e91b6538785720dc4dcfe"

private val availabilityServiceManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val service = document.createElement("service")
            service.setAttribute("android:name", SERVICE)
            // Callers are checked by signing certificate in the service itself.
            service.setAttribute("android:exported", "true")
            application.appendChild(service)
        }
    }
}

/**
 * Adds AvailabilityService, which a companion app (Doctolib alerts) binds to in order to check
 * for free appointment slots while Doctolib is closed. The service runs the same read-only
 * requests as the app's search screen (search, profile booking info, availabilities) from a
 * hidden WebView on www.doctolib.fr or www.doctolib.de, with the app's cookies. Only apps
 * signed with one of the certificates of the option are served.
 */
@Suppress("unused")
val availabilityServicePatch = bytecodePatch(
    name = "Availability service",
    description = "Automatic alerts when an appointment becomes available: lets the Doctolib alerts " +
        "companion app (https://github.com/smtgpm/doctolib-alerts) check the practitioners you pick for free " +
        "slots through Doctolib, in the background, and notify you. Install that app to use it. " +
        "The checks use your Doctolib session: unknown whether this can affect your account, use at your own risk.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DOCTOLIB)

    dependsOn(availabilityServiceManifestPatch)

    extendWith("extensions/extension.mpe")

    val certificates by stringOption(
        key = "allowedCertificates",
        default = ALERTS_APP_CERTIFICATE,
        values = mapOf("Doctolib alerts, from its GitHub releases" to ALERTS_APP_CERTIFICATE),
        title = "Companion app certificates",
        description = "Which apps may use the service, by signing certificate. Keep the default for " +
            "the Doctolib alerts app from https://github.com/smtgpm/doctolib-alerts/releases. Only if " +
            "you build that app yourself: the SHA-256 digests (hex, comma separated) of your certificates.",
        required = true,
    )

    execute {
        val digests = certificates!!.split(',').map { it.trim().lowercase().replace(":", "") }
            .filter { it.isNotEmpty() }
        if (digests.isEmpty() || digests.any { !it.matches(Regex("[0-9a-f]{64}")) }) {
            throw PatchException("Companion app certificates: expected SHA-256 digests, got $certificates")
        }

        mutableClassDefBy("Lapp/smtgpm/extension/doctolib/AvailabilityService;").methods
            .firstOrNull { it.name == "allowedCertificates" }
            ?.addInstructions(
                0,
                """
                    const-string v0, "${digests.joinToString(",")}"
                    return-object v0
                """,
            )
            ?: throw PatchException("AvailabilityService.allowedCertificates not found")
    }
}
