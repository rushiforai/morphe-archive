package app.zdrgon.patches.pikaspot.shared

object Strings {
    const val APP_NAME = "Pika Spot"

    const val ANCHOR_ANDROID_ID = "android_id"
    const val ANCHOR_TABLET = "tablet"
    const val ANCHOR_PHONE = "phone"
    const val ANCHOR_VIP_STATUS = "vipStatus"
    const val ANCHOR_USER_INGEST = "fmlxdckb48ir"
    const val ANCHOR_LICENSE_SUCCEEDED = "License check succeeded."

    const val FIX_SERVER_NAME = "Fix server connection"
    const val FIX_SERVER_DESCRIPTION = "Fixes the 'Can not connect to server' stop at 30% " +
        "when the app opens. The app works out its login token from the original app " +
        "signature, so a re-signed app gets rejected; this makes it use the original " +
        "signature for that token. Needs the stock Pika! Spot 1.5.2 XAPK."
    const val FIX_SERVER_LOG = "Pika Spot: login token now presents the stock signing certificate."
    const val FIX_SERVER_ERROR = "Pika Spot: SignatureUtils.getSignature call site not found in this version."

    const val UNLOCK_PREMIUM_NAME = "Unlock premium"
    const val UNLOCK_PREMIUM_DESCRIPTION = "Turns on the lifetime Life Member (SVIP) state: " +
        "no ads and every animated theme is free, with no expiry. The VIP screen shows " +
        "Level: SVIP and Status: life member. Needs the stock Pika! Spot 1.5.2 XAPK."
    const val UNLOCK_PREMIUM_LOG_INGEST = "Pika Spot: VIP token ingest pinned to SVIP with a 100-year expiry."
    const val UNLOCK_PREMIUM_LOG_USER = "Pika Spot: user record ingest pinned to SVIP with a 100-year expiry."
    const val UNLOCK_PREMIUM_ERROR = "Pika Spot: userVT2 read not found in the user record ingest."

    const val DISABLE_PAIRIP_NAME = "Disable PairIP license check"
    const val DISABLE_PAIRIP_DESCRIPTION = "Disables PairIP license verification, VM checks, " +
        "and repeated background checks."
    const val DISABLE_PAIRIP_LOG_INITIALIZE = "Pika Spot: PairIP license check disabled " +
        "(LicenseClient.initializeLicenseCheck records FULL_CHECK_OK and returns)."
    const val DISABLE_PAIRIP_LOG_PROCESS_RESPONSE = "Pika Spot: PairIP license verdict handler " +
        "disabled (LicenseClient.processResponse returns immediately)."
    const val DISABLE_PAIRIP_LOG_PAYWALL = "Pika Spot: PairIP paywall launcher disabled " +
        "(LicenseClient.startPaywallActivity returns immediately)."
    const val DISABLE_PAIRIP_LOG_ERROR_DIALOG = "Pika Spot: PairIP error-dialog launcher " +
        "disabled (LicenseClient.startErrorDialogActivity returns immediately)."
}
