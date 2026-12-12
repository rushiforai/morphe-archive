package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo

/** The Photos accounts on this device, and which one Photos has active. */
internal object AccountDiscovery {
    private const val MAX_ACCOUNTS = 10
    private const val ACCOUNTS_PREFS = "accounts"
    private val DB_FILE = Regex("""gphotos(\d+)\.db""")

    // Photos' own active account first, then its backup account, then the toolkit's last pick.
    private val ACTIVE_ACCOUNT_PREFS =
        listOf(
            ACCOUNTS_PREFS to "key.active-account-key",
            "photos.backup.backup_prefs" to "backup_prefs_account_id",
            "morphe_account_prefs" to "selected_account_index",
        )

    fun available(context: Context): List<AccountInfo> =
        fromPrefs(context).ifEmpty { fromFiles(context) }

    fun active(context: Context): AccountInfo? {
        val accounts = available(context)
        return ACTIVE_ACCOUNT_PREFS.firstNotNullOfOrNull { (prefs, key) ->
            val id =
                runCatching {
                        context.getSharedPreferences(prefs, Context.MODE_PRIVATE).getInt(key, -1)
                    }
                    .getOrDefault(-1)
            accounts.firstOrNull { id >= 0 && it.accountId == id }
        } ?: accounts.firstOrNull()
    }

    private fun fromPrefs(context: Context): List<AccountInfo> =
        runCatching {
                val prefs = context.getSharedPreferences(ACCOUNTS_PREFS, Context.MODE_PRIVATE)
                (0 until MAX_ACCOUNTS).mapNotNull { i ->
                    val name = prefs.getString("$i.account_name", null)
                    val db = PhotosDb.accountFile(context, i)
                    if (name != null && db.exists()) {
                        AccountInfo(i, name, db.absolutePath, prefs.getString("$i.gaia_id", ""))
                    } else {
                        null
                    }
                }
            }
            .onFailure { Logger.printException({ "Error discovering accounts" }, it) }
            .getOrDefault(emptyList())

    private fun fromFiles(context: Context): List<AccountInfo> {
        val dir = PhotosDb.accountFile(context, 1).parentFile ?: return emptyList()
        return dir.listFiles().orEmpty().mapNotNull { file ->
            DB_FILE.matchEntire(file.name)?.groupValues?.get(1)?.toIntOrNull()?.let { id ->
                AccountInfo(id, "Account $id", file.absolutePath, "")
            }
        }
    }
}
