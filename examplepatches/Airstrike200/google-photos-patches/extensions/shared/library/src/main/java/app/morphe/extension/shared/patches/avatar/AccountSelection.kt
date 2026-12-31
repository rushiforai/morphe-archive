package app.morphe.extension.shared.patches.avatar

import android.accounts.Account
import android.accounts.AccountManager
import android.content.Context
import android.content.SharedPreferences
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.GmsCoreSupportPatch

/** The account the avatars are drawn for, and where Photos and Morphe store the choice. */
internal object AccountSelection {
    /** The key in Photos' `accounts` prefs that holds the active account's index. */
    const val NATIVE_ACTIVE_KEY = "key.active-account-key"
    const val NATIVE_PREFS = "accounts"

    private const val MORPHE_PREFS = "morphe_account_prefs"
    private const val KEY_SELECTED_INDEX = "selected_account_index"
    // Morphe's stored index for "use without an account"; read back only through stored().
    private const val SIGNED_OUT_INDEX = -1

    @Volatile var active: ActiveAccount = ActiveAccount.Unknown

    /** The GmsCore accounts, in the order Morphe stores their index. */
    fun accounts(context: Context): List<Account> =
        AccountManager.get(context)
            .getAccountsByType(GmsCoreSupportPatch.accountType())
            .toList()

    fun find(context: Context, email: String): Account? =
        accounts(context).firstOrNull { sameEmail(it.name, email) }

    /** Photos' own active account, from its `accounts` prefs. */
    fun native(context: Context): ActiveAccount =
        runCatching { nativeFrom(context.getSharedPreferences(NATIVE_PREFS, Context.MODE_PRIVATE)) }
            .getOrDefault(ActiveAccount.Unknown)

    fun nativeFrom(prefs: SharedPreferences): ActiveAccount {
        if (!prefs.contains(NATIVE_ACTIVE_KEY)) {
            return ActiveAccount.Unknown
        }
        val key = prefs.getInt(NATIVE_ACTIVE_KEY, 0)
        val name = if (key >= 0) prefs.getString("$key.account_name", null) else null
        return nativeAccount(key, name)
    }

    /** Photos' own choice first; Morphe's stored index while Photos has not written one. */
    fun restore(context: Context) {
        runCatching {
                val restored =
                    native(context).takeUnless { it == ActiveAccount.Unknown } ?: stored(context)
                if (restored != ActiveAccount.Unknown) {
                    active = restored
                    Logger.printInfo { "Restored active account: $restored" }
                }
            }
            .onFailure { Logger.printException({ "Could not restore selected account" }, it) }
    }

    fun persist(context: Context, account: ActiveAccount) {
        runCatching {
                val index =
                    when (account) {
                        ActiveAccount.Unknown -> null
                        ActiveAccount.SignedOut -> SIGNED_OUT_INDEX
                        is ActiveAccount.Email ->
                            accounts(context)
                                .indexOfFirst { sameEmail(it.name, account.email) }
                                .takeIf { it >= 0 }
                    }
                if (index != null) {
                    morphePrefs(context).edit().putInt(KEY_SELECTED_INDEX, index).apply()
                }
            }
            .onFailure { Logger.printException({ "Could not persist account selection" }, it) }
    }

    private fun stored(context: Context): ActiveAccount {
        val prefs = morphePrefs(context)
        if (!prefs.contains(KEY_SELECTED_INDEX)) {
            return ActiveAccount.Unknown
        }
        val index = prefs.getInt(KEY_SELECTED_INDEX, SIGNED_OUT_INDEX)
        return when {
            index == SIGNED_OUT_INDEX -> ActiveAccount.SignedOut
            index >= 0 ->
                accounts(context).getOrNull(index)?.let { ActiveAccount.Email(it.name) }
                    ?: ActiveAccount.Unknown
            else -> ActiveAccount.Unknown
        }
    }

    private fun morphePrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(MORPHE_PREFS, Context.MODE_PRIVATE)
}
