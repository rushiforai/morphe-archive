package app.zdrgon.patches.divtracker.shared

object Strings {
    const val APP_NAME = "Dividend Tracker: Stock Market"
    const val BYPASS_PAIRIP_NAME = "Bypass PairIP license check"
    const val BYPASS_PAIRIP_DESCRIPTION = "Stops the app checking its Play Store licence, " +
        "so the patched app can open. It does not unlock premium by itself."
    const val BYPASS_PAIRIP_LOG_INITIALIZE = "DivTracker: PairIP license check bypassed " +
        "(LicenseClient.initializeLicenseCheck records FULL_CHECK_OK and returns)."
    const val BYPASS_PAIRIP_LOG_PROCESS_RESPONSE = "DivTracker: PairIP license verdict handler " +
        "disabled (LicenseClient.processResponse returns immediately)."
    const val BYPASS_PAIRIP_LOG_PAYWALL = "DivTracker: PairIP paywall launcher disabled " +
        "(LicenseClient.startPaywallActivity returns immediately)."
    const val BYPASS_PAIRIP_LOG_ERROR_DIALOG = "DivTracker: PairIP error-dialog launcher disabled " +
        "(LicenseClient.startErrorDialogActivity returns immediately)."
    const val UNLOCK_PREMIUM_NAME = "Unlock Premium"
    const val UNLOCK_PREMIUM_DESCRIPTION = "Forces the premium funnel to always report the " +
        "Premium level, so on-device premium surfaces unlock (dashboard premium cards and " +
        "charts, position details, automatic backup). The paywall may still show as not " +
        "subscribed, and premium data served by the backend may still be refused for a free " +
        "account, because the server tier itself is unchanged."
    const val UNLOCK_PREMIUM_LOG_PINNED = "DivTracker: premium funnel pinned to Premium " +
        "(LA4/b.f now loads the Premium level instead of Basic)."
    fun basicLoadError(count: Int): String =
        "DivTracker: Unlock Premium expected exactly one Basic level load in LA4/b.f, " +
            "but found $count. The funnel has changed; refusing to patch."
    const val SHOW_MANAGED_SUBSCRIPTION_NAME = "Show managed subscription in paywall"
    const val SHOW_MANAGED_SUBSCRIPTION_DESCRIPTION = "Makes the paywall report the subscription as active instead of offering a new purchase: the button reads MANAGE PLAN or RENEW IN GOOGLE PLAY with the Your subscription is active recap, and tapping it opens the Play Store manage-subscriptions page instead of starting a purchase. It does not create a real subscription, and it does not change the trial banner or the Settings row subtitle."
    const val SHOW_MANAGED_SUBSCRIPTION_LOG_FORCED = "DivTracker: paywall CTA forced to the managed-subscription branch (LC5/b.emit now always takes the subscribed CTA path)."
    const val PAYWALL_CTA_LOAD_NOT_FOUND = "DivTracker: Show managed subscription in paywall expected the renewMillis load (LG4/i.b) before the paywall CTA branch in LC5/b.emit, but did not find it close enough. The paywall has changed; refusing to patch."
    const val PAYWALL_CTA_INSERT_NOT_FOUND = "DivTracker: Show managed subscription in paywall expected a move-object right after the renewMillis load in LC5/b.emit, but found something else. The paywall has changed; refusing to patch."
    fun paywallCtaAnchorError(count: Int): String =
        "DivTracker: Show managed subscription in paywall expected exactly one subscribed CTA branch in LC5/b.emit, " +
            "but found $count. The paywall has changed; refusing to patch."
    const val SHOW_OWNED_PREMIUM_PLAN_NAME = "Show owned Premium plan in paywall"
    const val SHOW_OWNED_PREMIUM_PLAN_DESCRIPTION = "Makes the paywall present Premium Yearly as the plan already owned, the way it does for a real Premium Yearly subscriber: the Premium trial banner and the limited-time offer card go away, and the Premium Yearly card loses its RECOMMENDED badge and struck-through original price and shows as the current plan instead. It is display only, it does not create a real subscription, and no renew date is shown because the account has none."
    const val SHOW_OWNED_PREMIUM_PLAN_LOG_FORCED = "DivTracker: paywall owned plan forced to Premium Yearly where no owned tier was derived (LC5/b.emit ownedTier and ownedPeriod now report the Premium Yearly plan)."
    const val PAYWALL_OWNED_PLAN_DERIVATION_NOT_FOUND = "DivTracker: Show owned Premium plan in paywall expected the owned tier and owned period derivations before the paywall toggle computation in LC5/b.emit, but did not find them. The paywall has changed; refusing to patch."
    fun paywallOwnedPlanAnchorError(count: Int): String =
        "DivTracker: Show owned Premium plan in paywall expected exactly one owned-plan anchor in LC5/b.emit, " +
            "but found $count. The paywall has changed; refusing to patch."
}
