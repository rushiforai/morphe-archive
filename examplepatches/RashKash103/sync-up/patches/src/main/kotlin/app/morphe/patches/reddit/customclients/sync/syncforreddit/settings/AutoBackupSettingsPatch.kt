package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val CATEGORY_INFO = "$PREFERENCES.CategoryInfoHeaderPreference"
private const val DIVIDER = "$PREFERENCES.custom.DividerPreference"
private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"
private const val LIST = "$PREFERENCES.defaults.SyncListPreference"

/** The section these follow, which is Sync's own backup to a file: this automates that one. */
private const val AFTER = "Backup and restore"

/**
 * Adds the automatic backup rows to Sync's Backup screen.
 *
 * <p><b>Sync's own kinds of row, and nothing drawn by hand.</b> The switch is a
 * `SyncCheckBoxPreference` and the two lists are `SyncListPreference`s, so each persists itself
 * into the same settings file every other row on the screen writes to, draws with the app's own
 * colours, and is read back with the app's own defaults. The only thing the extension writes is
 * the switch's summary, which has to say when the last backup was written.
 *
 * <p><b>In a section of its own, as a sibling rather than a child.</b> Sync hides whole
 * categories of its own on some screens in tablet mode, so a row added inside one of them can
 * simply be gone on a foldable.
 *
 * <p><b>The two lists follow the switch through `android:dependency`.</b> That only keys off a
 * checkbox, which is exactly what the switch is, so no code is needed to grey them out.
 */
internal val autoBackupSettingsPatch = resourcePatch(
    description = "Adds the automatic backup rows to the Backup screen.",
) {
    execute {
        // One page for everything about backups. The S3 patch adds its own headings to the same
        // page, so the automatic backup and the bucket it sends to are found together.
        GatheredSettings.gather(
            "Backups",
            "Back up your settings on their own, and choose where they go",
            ours = listOf("sync_up_backup_"),
            asScreen = true,
            icon = "outline_backup_24",
            section = "Automatic backups",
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

            array(
                "sync_up_backup_every_entries",
                listOf("Every day", "Every week", "Every two weeks", "Every month"),
            )
            array("sync_up_backup_every_values", listOf("1", "7", "14", "30"))

            // Keeping every one of them is the default, because the folder is the reader's own
            // and a backup nobody asked to be deleted should not be.
            array(
                "sync_up_backup_keep_entries",
                listOf("Keep them all", "Keep the last 10", "Keep the last 25", "Keep the last 50"),
            )
            array("sync_up_backup_keep_values", listOf("0", "10", "25", "50"))
        }

        document("res/xml/cat_backup.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as? Element
                ?: throw PatchException("The Backup settings screen is not a screen")

            val category = document.createElement("PreferenceCategory")

            val header = document.createElement(CATEGORY_HEADER)
            header.setAttribute("app:categoryTitle", "Automatic backups")
            category.appendChild(header)

            val about = document.createElement(CATEGORY_INFO)
            about.setAttribute(
                "app:categoryInfoTitle",
                "Writes the same backup the button above writes, into the same folder, without " +
                    "being asked. If that folder is one your cloud app keeps in step, the " +
                    "backup leaves this device with it.\n",
            )
            category.appendChild(about)

            fun add(tag: String, icon: String, attributes: Map<String, String>) {
                val preference = document.createElement(tag)
                attributes.forEach { (name, value) -> preference.setAttribute(name, value) }
                // An icon is a decoration: where the shrinker left a stub of that name, the row
                // goes without one rather than taking the screen down when it is opened.
                drawableNamed(icon)?.let { preference.setAttribute("android:icon", it) }
                category.appendChild(preference)
            }

            add(
                CHECK_BOX,
                "outline_backup_24",
                mapOf(
                    "android:key" to "sync_up_backup_auto",
                    "android:title" to "Back up automatically",
                    // Written again as the screen loads, with the state and the last backup.
                    // This is what shows if that never runs.
                    "android:summary" to
                        "Back up on its own as well as when you tap Backup now",
                    "android:defaultValue" to "false",
                ),
            )
            add(
                LIST,
                "outline_access_time_24",
                mapOf(
                    "android:key" to "sync_up_backup_every",
                    "android:title" to "How often",
                    "android:entries" to "@array/sync_up_backup_every_entries",
                    "android:entryValues" to "@array/sync_up_backup_every_values",
                    "android:defaultValue" to "7",
                    "android:summary" to "%s",
                    "android:dependency" to "sync_up_backup_auto",
                ),
            )
            add(
                LIST,
                "outline_delete_24",
                mapOf(
                    "android:key" to "sync_up_backup_keep",
                    "android:title" to "How many to keep",
                    "android:entries" to "@array/sync_up_backup_keep_entries",
                    "android:entryValues" to "@array/sync_up_backup_keep_values",
                    "android:defaultValue" to "0",
                    "android:summary" to "%s",
                    "android:dependency" to "sync_up_backup_auto",
                ),
            )

            val divider = document.createElement(DIVIDER)

            // After Sync's own backup section, which is what this automates. Left at the end of
            // the screen rather than insisted on where that section is not where this expects.
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val syncsOwn = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == AFTER }
                ?.parentNode as? Element

            if (syncsOwn == null) {
                screen.appendChild(divider)
                screen.appendChild(category)
            } else {
                // The divider first, so the two end up in that order after the insertions.
                screen.insertBefore(category, syncsOwn.nextSibling)
                screen.insertBefore(divider, category)
            }
        }
    }
}
