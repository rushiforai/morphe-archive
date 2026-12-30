package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.lock

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"
private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"
private const val LIST = "$PREFERENCES.defaults.SyncListPreference"

/** Adds the PIN rows to the Locks category Sync's own account lock already sits in. */
internal val pinLockSettingsPatch = resourcePatch(
    description = "Adds the PIN rows to the Security settings.",
) {
    execute {
        GatheredSettings.gather(
            "Lock",
            "A PIN or a fingerprint before the app opens",
            ours = listOf("sync_up_pin", "sync_up_lock_"),
            icon = "outline_lock_24",
        )

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element

            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
                resources.appendChild(array)
            }

            array("sync_up_lock_mode_entries", listOf("Ask for both", "Ask for either"))
            array("sync_up_lock_mode_values", listOf("both", "either"))
        }

        document("res/xml/cat_security.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val locks = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Locks" }
                ?.parentNode as? Element
                ?: throw PatchException("No Locks category in the security settings")

            // The icon is a decoration: where the app has no real drawing of that name, the
            // row goes without one rather than the patch failing over it.
            fun add(tag: String, icon: String, attributes: Map<String, String>) {
                val preference = document.createElement(tag)
                attributes.forEach { (name, value) -> preference.setAttribute(name, value) }
                drawableNamed(icon)?.let { preference.setAttribute("android:icon", it) }
                locks.appendChild(preference)
            }

            add(
                ROW,
                // Beside the two locks of Sync's own, which both carry one.
                "baseline_lock_24",
                mapOf(
                    "android:key" to "sync_up_pin",
                    "android:title" to "Lock this account with a PIN",
                    // Replaced as the screen loads with whether one is actually set.
                    "android:summary" to
                            "Asked for when this account is opened, beside any fingerprint",
                ),
            )
            add(
                CHECK_BOX,
                "outline_screen_lock_portrait_24",
                mapOf(
                    "android:key" to "sync_up_pin_start",
                    "android:title" to "Ask for the PIN whenever Sync opens",
                    "android:summary" to "Not only when this account is opened",
                    "android:defaultValue" to "false",
                ),
            )
            add(
                LIST,
                "outline_lock_24",
                mapOf(
                    "android:key" to "sync_up_lock_mode",
                    "android:title" to "When a PIN and a fingerprint are both set",
                    "android:entries" to "@array/sync_up_lock_mode_entries",
                    "android:entryValues" to "@array/sync_up_lock_mode_values",
                    "android:defaultValue" to "both",
                    "android:summary" to "%s",
                ),
            )
        }
    }
}
