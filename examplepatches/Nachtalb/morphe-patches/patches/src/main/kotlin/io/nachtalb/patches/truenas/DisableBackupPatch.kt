package io.nachtalb.patches.truenas

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val BACKUP_DOMAINS = listOf("root", "file", "database", "sharedpref", "external")

@Suppress("unused")
val disableBackupPatch = resourcePatch(
    name = "Disable backup",
    description = "Keeps the app data, including the saved API key, out of cloud backups, " +
        "device-to-device transfers and adb backups.",
) {
    compatibleWith(COMPATIBILITY_TRUENAS_COMPANION)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:allowBackup", "false")
        }

        // allowBackup does not stop device-to-device transfers on Android 12+, only these rules do.
        document("res/xml/data_extraction_rules.xml").use { document ->
            val rules = document.documentElement
            while (rules.hasChildNodes()) rules.removeChild(rules.firstChild)

            listOf("cloud-backup", "device-transfer").forEach { section ->
                val element = document.createElement(section)
                BACKUP_DOMAINS.forEach { domain ->
                    element.appendChild(
                        document.createElement("exclude").apply {
                            setAttribute("domain", domain)
                            setAttribute("path", ".")
                        },
                    )
                }
                rules.appendChild(element)
            }
        }
    }
}
