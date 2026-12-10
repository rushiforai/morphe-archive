package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.util.drawableNamed
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"

private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val CATEGORY_INFO = "$PREFERENCES.CategoryInfoHeaderPreference"
private const val DIVIDER = "$PREFERENCES.custom.DividerPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"
private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"

/** The section these follow, which is the automatic backup they send onwards. */
private const val AFTER = "Automatic backups"

/**
 * Adds the S3 rows to Sync's Backup screen.
 *
 * <p><b>The connection rows are plain rows that persist nothing.</b> What they hold is kept in a
 * file of our own by the extension, never in the settings file Sync writes into a backup — a
 * backup carrying the key to the bucket it is stored in would hand that key to everyone it was
 * ever shared with. The one switch is a `SyncCheckBoxPreference`, because whether an account's
 * automatic backups are sent here is that account's setting and is safe to travel.
 *
 * <p><b>Two sections of their own, as siblings rather than children</b>, for the same reason as
 * the automatic backup's: Sync hides whole categories of its own on some screens in tablet mode.
 *
 * <p><b>No `android:dependency` anywhere.</b> The gathered Sync Up screen copies rows by key,
 * and a dependency on a row that is not on the same screen takes the screen down. Which rows
 * apply is said in code instead.
 */
internal val s3BackupSettingsPatch = resourcePatch(
    description = "Adds the S3 backup rows to the Backup screen.",
) {
    dependsOn(autoBackupSettingsPatch)

    execute {
        // Onto the one page for backups that the automatic backup declares, under two headings
        // of its own: where backups go, and what is done with them there.
        GatheredSettings.gather(
            "Backups",
            ours = listOf(
                "sync_up_s3_help", "sync_up_s3_endpoint", "sync_up_s3_region",
                "sync_up_s3_bucket", "sync_up_s3_folder", "sync_up_s3_path_style",
                "sync_up_s3_access_key", "sync_up_s3_secret_key", "sync_up_s3_passphrase",
                "sync_up_s3_test",
            ),
            asScreen = true,
            section = "S3 storage",
        )
        GatheredSettings.gather(
            "Backups",
            ours = listOf("sync_up_s3_auto", "sync_up_s3_backup_now", "sync_up_s3_restore"),
            asScreen = true,
            section = "Backups in S3",
        )

        document("res/xml/cat_backup.xml").use { document ->
            val screen = document.getElementsByTagName("PreferenceScreen").item(0) as? Element
                ?: throw PatchException("The Backup settings screen is not a screen")

            val storage = category(
                document,
                "S3 storage",
                "Where backups are sent: a bucket in Amazon S3, Cloudflare R2, Backblaze B2, a " +
                    "Garage server you run, or anything else that speaks S3. Nothing here is " +
                    "written into a backup.\n",
            )
            fun row(into: Element, key: String, title: String, summary: String, icon: String) {
                val preference = document.createElement(ROW)
                preference.setAttribute("android:key", key)
                preference.setAttribute("android:title", title)
                // Written again as the screen loads, with what is actually set. This is what
                // shows if that never runs.
                preference.setAttribute("android:summary", summary)
                preference.setAttribute("android:persistent", "false")
                drawableNamed(icon)?.let { preference.setAttribute("android:icon", it) }
                into.appendChild(preference)
            }

            row(storage, "sync_up_s3_help", "How to set this up",
                "Step by step for Garage, Amazon S3, Cloudflare R2, Backblaze B2, and others.",
                "outline_info_24")
            row(storage, "sync_up_s3_endpoint", "Endpoint", "Not set.", "outline_dns_24")
            row(storage, "sync_up_s3_region", "Region", "us-east-1 (the default)",
                "outline_web_24")
            row(storage, "sync_up_s3_bucket", "Bucket", "Not set.", "outline_cloud_24")
            row(storage, "sync_up_s3_folder", "Folder in the bucket", "sync-up (the default)",
                "outline_folder_24")
            row(storage, "sync_up_s3_path_style", "Path-style addressing",
                "Off. The bucket is named in the host name, as Amazon S3 expects.",
                "outline_swap_horiz_24")
            row(storage, "sync_up_s3_access_key", "Access key ID", "Not set.",
                "outline_account_circle_24")
            row(storage, "sync_up_s3_secret_key", "Secret access key", "Not set.",
                "outline_lock_24")
            row(storage, "sync_up_s3_passphrase", "Encryption passphrase",
                "Not set, so backups are sent unencrypted.", "outline_shield")
            row(storage, "sync_up_s3_test", "Test the connection",
                "Checks that the bucket can be reached with these keys.",
                "outline_check_circle_24")

            val backups = category(document, "Backups in S3", null)

            val auto = document.createElement(CHECK_BOX)
            auto.setAttribute("android:key", "sync_up_s3_auto")
            auto.setAttribute("android:title", "Send automatically")
            auto.setAttribute("android:summary", "Each automatic backup is sent here as well.")
            auto.setAttribute("android:defaultValue", "false")
            drawableNamed("outline_history_24")?.let { auto.setAttribute("android:icon", it) }
            backups.appendChild(auto)

            row(backups, "sync_up_s3_backup_now", "Back up to S3 now",
                "Sends a backup of this account's settings to the bucket.", "outline_backup_24")
            row(backups, "sync_up_s3_restore", "Restore from S3",
                "Choose a backup in the bucket and restore it.", "outline_cloud_download_24")

            // After the automatic backup, which these send onwards. Left at the end of the
            // screen rather than insisted on where that section is not where this expects.
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val after = (0 until headers.length)
                .map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == AFTER }
                ?.parentNode as? Element

            val first = document.createElement(DIVIDER)
            val second = document.createElement(DIVIDER)
            if (after == null) {
                listOf(first, storage, second, backups).forEach { screen.appendChild(it) }
            } else {
                val next = after.nextSibling
                listOf(first, storage, second, backups).forEach { screen.insertBefore(it, next) }
            }
        }
    }
}

private fun category(document: Document, title: String, about: String?): Element {
    val category = document.createElement("PreferenceCategory")
    val header = document.createElement(CATEGORY_HEADER)
    header.setAttribute("app:categoryTitle", title)
    category.appendChild(header)
    if (about != null) {
        val info = document.createElement(CATEGORY_INFO)
        info.setAttribute("app:categoryInfoTitle", about)
        category.appendChild(info)
    }
    return category
}
