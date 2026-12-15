package app.zdrgon.patches.mantis.shared

object Strings {
    const val APP_NAME = "Mantis Gamepad Pro"
    const val UNLOCK_PREMIUM_NAME = "Unlock Premium"
    const val UNLOCK_PREMIUM_DESCRIPTION = "Forces both local Pro gates to true, so the paywall never blocks a Pro feature and a game launches with Pro Pass without a subscription. The backend purchase verification is never reached for a free account. Unproven until phone-tested."
    const val UNLOCK_PREMIUM_LIB_NOT_FOUND = "Unlock Premium: lib/arm64-v8a/libapp.so not found. This patch targets the arm64 split of Mantis 3.4.9.3; apply it to the APKM so the arm64 split is included."
    const val UNLOCK_PREMIUM_SIGNATURE_MISMATCH = "Unlock Premium: expected 1 match for %s in lib/arm64-v8a/libapp.so, found %s. This patch only supports Mantis 3.4.9.3. Aborting safely."
    const val UNLOCK_PREMIUM_GATE_FORCED = "Mantis: Pro gate forced to true at file offset %s."
    const val UNLOCK_PREMIUM_SYNC_GATE_LABEL = "Pro sync gate (hasProPassPurchaseSync)"
    const val UNLOCK_PREMIUM_ASYNC_GATE_LABEL = "Pro verify gate (hasProPassVerified)"
    const val SHOW_PRO_PROFILE_NAME = "Show Pro profile"
    const val SHOW_PRO_PROFILE_DESCRIPTION = "Shows the Pro badge on the Account profile, matching the Pro state Unlock Premium already forces. The badge reads the purchased product list, which stays empty on a free account, so the profile showed FREE while Pro features worked."
    const val SHOW_PRO_PROFILE_LIB_NOT_FOUND = "Show Pro profile: lib/arm64-v8a/libapp.so not found. This patch targets the arm64 split of Mantis 3.4.9.3; apply it to the APKM so the arm64 split is included."
    const val SHOW_PRO_PROFILE_SIGNATURE_MISMATCH = "Show Pro profile: expected 1 match for %s in lib/arm64-v8a/libapp.so, found %s. This patch only supports Mantis 3.4.9.3. Aborting safely."
    const val SHOW_PRO_PROFILE_FORCED = "Mantis: Account profile badge forced to Pro at file offset %s."
    const val SHOW_PRO_PROFILE_BADGE_LABEL = "Account profile badge (hasAnyPurchaseSync call in user_account_screen)"
}
