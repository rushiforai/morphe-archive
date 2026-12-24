package app.morphe.extension.shared.patches.creations

internal object AccountChoice {
    /**
     * The accounts whose tokens may be used: those named [activeName], or the only account when no
     * account is active. Never another signed-in account's credentials.
     */
    fun <T> accountsToTry(accounts: List<T>, nameOf: (T) -> String?, activeName: String?): List<T> =
        if (activeName == null) {
            accounts.takeIf { it.size == 1 }.orEmpty()
        } else {
            accounts.filter { account ->
                nameOf(account).equals(activeName.trim(), ignoreCase = true)
            }
        }
}
