package app.yair.patches.mysudo.clone

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO

private const val ORIGINAL = "com.anonyome.mysudo"
private const val RENAMED = "$ORIGINAL.p"
private const val APP_NAME = "MySudo Patched"

/** Permissions the app defines itself. Android allows only one app to define each name. */
private val OWN_PERMISSIONS = setOf(
    "$ORIGINAL.suite.MYSUDO_IPC",
    "$ORIGINAL.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
)

/** Lets Anonyome's own apps talk to each other. They must have the same signature, which a patched app doesn't. */
private const val OTHER_APPS_SERVICE = "$ORIGINAL.applicationkit.core.data.ipc.MessengerService"
private const val OTHER_APPS_SCHEME = "@string/smc_mysudo_ipc_intent_filter_scheme"

@Suppress("unused")
val installNextToOriginalPatch = patch(
    name = "Install next to the original",
    description = "Renames the app to \"$APP_NAME\", so you can keep the original MySudo. You need the original to " +
        "create an account and to buy or change a plan.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    // Runs after all other patches, which look up the app by its original name.
    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            fun rename(value: String) = RENAMED + value.removePrefix(ORIGINAL)

            manifest.elements("manifest").first().setAttribute("package", RENAMED)

            manifest.elements().forEach { element ->
                when (element.tag) {
                    "permission", "uses-permission" -> {
                        val name = element.attribute("android:name")
                        if (name in OWN_PERMISSIONS) element.setAttribute("android:name", rename(name!!))
                    }

                    "provider" -> {
                        val authority = element.attribute("android:authorities")
                        if (authority?.startsWith("$ORIGINAL.") == true) {
                            element.setAttribute("android:authorities", rename(authority))
                        }
                    }

                    // Stripe and Link return to the app at an address that ends with the app's name.
                    "data" -> if (element.attribute("android:path") == "/$ORIGINAL") {
                        element.setAttribute("android:path", "/$RENAMED")
                    }

                    // Every place that shows the app's name on the phone.
                    "application", "activity", "activity-alias" -> if (element.attribute("android:label") == "@string/app_name") {
                        element.setAttribute("android:label", APP_NAME)
                    }
                }
            }

            manifest.elements("service")
                .filter { it.attribute("android:name") == OTHER_APPS_SERVICE }
                .toList()
                .forEach { it.remove() }
            manifest.elements("data")
                .filter { it.attribute("android:scheme") == OTHER_APPS_SCHEME }
                .mapNotNull { it.parent }
                .toList()
                .forEach { it.remove() }
        }
    }
}
