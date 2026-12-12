package app.morphe.extension.shared.patches.avatar

/** Which Google account Photos is showing. */
internal sealed interface ActiveAccount {
    /** Not known yet. */
    data object Unknown : ActiveAccount

    /** "Use without an account". */
    data object SignedOut : ActiveAccount

    data class Email(val email: String) : ActiveAccount
}

private val emailPattern = Regex("[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", RegexOption.IGNORE_CASE)
private val nonAlphanumeric = Regex("[^a-z0-9]")
private val signedOutDescriptionPhrases = listOf("without an account", "no account", "signed out")
private val signedOutToolbarPhrases = signedOutDescriptionPhrases + "use without"

internal fun extractEmail(text: CharSequence?): String? = text?.let { emailPattern.find(it)?.value }

/** Equal emails ignoring case, or both signed out; [ActiveAccount.Unknown] matches nothing. */
internal fun ActiveAccount.isSameAs(other: ActiveAccount): Boolean =
    when (this) {
        ActiveAccount.Unknown -> false
        ActiveAccount.SignedOut -> other == ActiveAccount.SignedOut
        is ActiveAccount.Email ->
            other is ActiveAccount.Email && email.equals(other.email, ignoreCase = true)
    }

internal fun sameEmail(first: String, second: String): Boolean =
    first.equals(second, ignoreCase = true)

/** Photos' own `accounts` prefs: key -1 means signed out, a key >= 0 names the account. */
internal fun nativeAccount(activeKey: Int, accountName: String?): ActiveAccount {
    val name = accountName?.trim()?.takeIf { it.isNotEmpty() }
    return when {
        activeKey == -1 -> ActiveAccount.SignedOut
        activeKey >= 0 && name != null -> ActiveAccount.Email(name)
        else -> ActiveAccount.Unknown
    }
}

/**
 * The account a view's content description names: an email, a signed-out phrase, or a registered
 * account whose name or user part (letters and digits only) it contains.
 */
internal fun accountInDescription(
    description: CharSequence,
    accountNames: List<String>,
): ActiveAccount {
    val email = extractEmail(description)
    val lower = description.toString().lowercase()
    return when {
        email != null -> ActiveAccount.Email(email)
        signedOutDescriptionPhrases.any { it in lower } -> ActiveAccount.SignedOut
        else ->
            accountNames.firstOrNull { mentionsAccount(lower, it) }?.let { ActiveAccount.Email(it) }
                ?: ActiveAccount.Unknown
    }
}

/** The first of [accountNames] that [text] contains, ignoring case. */
internal fun accountMentionedIn(text: String, accountNames: List<String>): String? {
    val lower = text.lowercase()
    return accountNames.firstOrNull { it.lowercase() in lower }
}

internal fun isSignedOutToolbarDescription(description: CharSequence): Boolean {
    val lower = description.toString().lowercase()
    return signedOutToolbarPhrases.any { it in lower }
}

internal fun isSignedOutRowText(text: CharSequence?): Boolean =
    text?.toString()?.lowercase()?.contains("without an account") == true

private fun mentionsAccount(lowerDescription: String, accountName: String): Boolean {
    val name = accountName.lowercase()
    val user = name.substringBefore('@').takeIf { name.indexOf('@') > 0 } ?: name
    // A user part with no letters or digits is empty here and so matches any description.
    return name in lowerDescription ||
        user.replace(nonAlphanumeric, "") in lowerDescription.replace(nonAlphanumeric, "")
}
