package io.github.sabopura.violatv

import app.morphe.patcher.patch.resourcePatch
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.registry.Registry
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY = "io.github.sabopura.violatv.ui.SettingsActivity"
private const val SETTINGS_ENTRY = "io.github.sabopura.violatv.ui.SettingsEntry"
private const val IGNORE_BATTERY_PERMISSION = "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

/**
 * Declares ViolaTV's settings screen. The activity stays unexported; an exported alias answers
 * APPLICATION_PREFERENCES, which Android's app info page shows as "Additional settings in the app",
 * so another app can open the screen but pass it nothing. Every element added is recorded, and gate
 * G9 fails on any manifest change the ledger does not hold.
 */
internal val settingsScreenPatch = resourcePatch {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            application.appendChild(manifest.element("activity", "android:name" to SETTINGS_ACTIVITY, "android:exported" to "false"))
            val alias = manifest.element("activity-alias", "android:name" to SETTINGS_ENTRY,
                "android:targetActivity" to SETTINGS_ACTIVITY, "android:exported" to "true")
            val filter = manifest.element("intent-filter")
            filter.appendChild(manifest.element("action", "android:name" to "android.intent.action.APPLICATION_PREFERENCES"))
            filter.appendChild(manifest.element("category", "android:name" to "android.intent.category.DEFAULT"))
            alias.appendChild(filter)
            application.appendChild(alias)
            for ((tag, name) in listOf("activity" to SETTINGS_ACTIVITY, "activity-alias" to SETTINGS_ENTRY)) {
                Ledger.record(Injection(Registry.settingsScreen.id, "Manifest", "+$tag: $name"))
            }
            val permissions = manifest.getElementsByTagName("uses-permission")
            val alreadyDeclared = (0 until permissions.length).any { index ->
                (permissions.item(index) as? Element)?.getAttribute("android:name") == IGNORE_BATTERY_PERMISSION
            }
            if (!alreadyDeclared) {
                manifest.documentElement.appendChild(manifest.element("uses-permission", "android:name" to IGNORE_BATTERY_PERMISSION))
                Ledger.record(Injection(Registry.notificationCheck.id, "Manifest", "+uses-permission: $IGNORE_BATTERY_PERMISSION"))
            }
        }
    }
}

private fun Document.element(tag: String, vararg attributes: Pair<String, String>): Element =
    createElement(tag).apply { attributes.forEach { (name, value) -> setAttribute(name, value) } }
