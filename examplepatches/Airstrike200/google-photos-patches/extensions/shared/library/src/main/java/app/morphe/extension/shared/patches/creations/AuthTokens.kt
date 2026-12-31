package app.morphe.extension.shared.patches.creations

import android.accounts.Account
import android.accounts.AccountManager
import android.content.Context
import android.os.Bundle
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.GmsCoreSupportPatch
import java.util.concurrent.TimeUnit

/** OAuth tokens for Google Photos media downloads, from the account Photos has active. */
internal object AuthTokens {
    private const val TIMEOUT_SECONDS = 4L
    private const val NO_ACTIVE_ACCOUNT = -99
    private const val GOOGLE_ACCOUNT = "com.google"
    private val accountTypes
        get() = listOf(GmsCoreSupportPatch.accountType(), GOOGLE_ACCOUNT)

    private val SCOPES =
        listOf(
            "oauth2:https://www.googleapis.com/auth/photos",
            "oauth2:https://www.googleapis.com/auth/photos.image.readonly",
            "oauth2:openid https://www.googleapis.com/auth/mobileapps.native " +
                "https://www.googleapis.com/auth/photos.native",
        )

    fun get(context: Context?, preferredAccountName: String?): String? {
        val ctx = context ?: CreationContext.application() ?: return null
        return runCatching { fetch(ctx, preferredAccountName) }
            .onFailure { Logger.printInfo { "Failed getting auth token: $it" } }
            .getOrNull()
    }

    fun invalidate(context: Context?, token: String?) {
        val ctx = context ?: CreationContext.application()
        if (token.isNullOrEmpty() || ctx == null) {
            return
        }
        runCatching {
            val manager = AccountManager.get(ctx)
            accountTypes.forEach { manager.invalidateAuthToken(it, token) }
        }
    }

    private fun fetch(context: Context, preferredAccountName: String?): String? {
        val manager = AccountManager.get(context)
        val accounts =
            accountTypes
                .asSequence()
                .map { type -> manager.getAccountsByType(type).toList() }
                .firstOrNull { it.isNotEmpty() }
                .orEmpty()
        val active =
            preferredAccountName?.takeIf { it.isNotBlank() } ?: photosActiveAccount(context)
        val options = Bundle()
        options.putString("androidPackageName", context.packageName)
        return AccountChoice.accountsToTry(accounts, { account -> account.name }, active)
            .asSequence()
            .flatMap { account -> SCOPES.asSequence().map { scope -> account to scope } }
            .firstNotNullOfOrNull { (account, scope) -> token(manager, account, scope, options) }
            ?.also { Logger.printDebug { "Acquired media auth token" } }
    }

    private fun token(
        manager: AccountManager,
        account: Account,
        scope: String,
        options: Bundle,
    ): String? =
        runCatching {
                manager
                    .getAuthToken(account, scope, options, false, null, null)
                    .getResult(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    ?.getString(AccountManager.KEY_AUTHTOKEN)
                    ?.takeIf { it.isNotEmpty() }
            }
            .getOrNull()

    private fun photosActiveAccount(context: Context): String? =
        runCatching {
                val accounts = context.getSharedPreferences("accounts", Context.MODE_PRIVATE)
                val key = accounts.getInt("key.active-account-key", NO_ACTIVE_ACCOUNT)
                if (key >= 0) accounts.getString("$key.account_name", null) else null
            }
            .getOrNull()
}
