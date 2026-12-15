package app.zdrgon.patches.imagesearchclassic.shared

object Strings {
    const val UNLOCK_PREMIUM_NAME = "Unlock Premium"
    const val UNLOCK_PREMIUM_DESCRIPTION =
        "Unlocks premium: no ads, plus the premium themes, bulk download and advanced similar search. " +
            "Works offline, no subscription needed."
    const val UNLOCK_PREMIUM_LIB_PATH = "lib/arm64-v8a/libapp.so"
    const val UNLOCK_PREMIUM_READER_APPLY_LABEL = "premium reader (apply premium callback)"
    const val UNLOCK_PREMIUM_READER_WIDGET_LOCKED_LABEL = "premium reader (widget locked variant)"
    const val UNLOCK_PREMIUM_READER_WIDGET_VALUE_A_LABEL = "premium reader (widget value A)"
    const val UNLOCK_PREMIUM_READER_WIDGET_VALUE_B_LABEL = "premium reader (widget value B)"
    const val UNLOCK_PREMIUM_READER_PAYWALL_LABEL = "premium reader (paywall)"
    const val UNLOCK_PREMIUM_CONTROLLER_BOOL_LABEL = "premium controller bool initializer"
    const val UNLOCK_PREMIUM_CONTROLLER_BOOL_RESTORE_LABEL = "premium controller bool restore"
    const val UNLOCK_PREMIUM_NOTIFIER_LABEL = "premium notifier initializer"

    fun unlockPremiumLibNotFound(libPath: String): String =
        "Unlock Premium: $libPath not found. This patch targets the arm64 split of " +
            "Image Search Classic 1.1.6; apply it to the XAPK so the arm64 split is included."

    fun unlockPremiumSignatureMismatch(name: String, libPath: String, count: Int): String =
        "Unlock Premium: expected 1 match for $name in $libPath, found $count. " +
            "This patch only supports Image Search Classic 1.1.6. Aborting safely."

    fun unlockPremiumSiteForced(name: String, offset: Int): String =
        "Image Search Classic: $name forced at file offset $offset."
}
