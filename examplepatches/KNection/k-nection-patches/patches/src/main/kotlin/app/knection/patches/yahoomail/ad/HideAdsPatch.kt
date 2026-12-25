package app.knection.patches.yahoomail.ad

import app.knection.patches.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Stops the ad SDKs in Yahoo Mail from loading or showing ads, " +
        "so ads in the inbox, in messages and full screen ads are not shown.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    val extraAdPackages by stringOption(
        key = "extraAdPackages",
        default = null,
        title = "More ad packages",
        description = "Optional. More packages to block, separated by commas, such as " +
            "com.yahoo.mail.flux.ads. Use this when the \"Find ad code\" patch or jadx shows " +
            "that Yahoo Mail loads ads from a package this patch does not know yet.",
    )

    execute {
        val logger = Logger.getLogger("HideAdsPatch")
        val packages = DEFAULT_AD_SDK_PACKAGES + parsePackages(extraAdPackages)

        requireRealApp()

        // Yahoo's own ad SDK, which loads the ads in the inbox and in messages.
        val dispatcher = findAdDispatcher()
        val dispatcherBlocked = dispatcher != null && blockAdDispatcher(dispatcher)
        if (dispatcherBlocked) {
            logger.info("Blocked all Yahoo ad requests (Google and Taboola): ${dispatcher.smaliSignature}")
        } else {
            logger.warning(
                "Could not block Yahoo's own ad requests in this version of Yahoo Mail, " +
                    "so most ads will probably still show. The patch needs an update."
            )
        }

        // Ads the mail app loads without that SDK.
        val taboolaClient = findTaboolaClient()
        if (taboolaClient != null && blockTaboolaClient(taboolaClient)) {
            logger.info("Blocked the inbox ads that look like emails: ${taboolaClient.smaliSignature}")
        } else {
            logger.warning("Could not block the inbox ads that look like emails. The patch needs an update.")
        }

        val searchAds = findSearchAds()
        if (searchAds != null && blockSearchAds(searchAds)) {
            logger.info("Blocked the ads in mail search: ${searchAds.smaliSignature}")
        } else {
            logger.warning("Could not block the ads in mail search. The patch needs an update.")
        }

        val giftGuidesBanner = findGiftGuidesBanner()
        if (giftGuidesBanner != null && blockGiftGuidesBanner(giftGuidesBanner)) {
            logger.info("Blocked the gift guides banner: ${giftGuidesBanner.smaliSignature}")
        } else {
            logger.warning("Could not block the gift guides banner. The patch needs an update.")
        }

        val adMethods = findAdMethods(packages)
        var changed = 0

        adMethods.forEach { adMethod ->
            val method = mutableClassDefBy(adMethod.classType).methods.first {
                it.name == adMethod.name &&
                    it.returnType == adMethod.returnType &&
                    it.parameterTypes.map { type -> type.toString() } == adMethod.parameterTypes
            }

            // Return straight away, so the ad is never requested or shown.
            // The ad slot then stays empty, the same as when the ad server has no ad to give.
            val smali = when (adMethod.returnType) {
                "V" -> "return-void"
                // "false" means no ad was loaded or shown.
                "Z" -> if ((method.implementation?.registerCount ?: 0) > 0) {
                    """
                        const/4 v0, 0x0
                        return v0
                    """
                } else {
                    null
                }
                // Methods that return an object are left alone, because returning null
                // could crash code in the app that expects an object.
                else -> null
            }

            if (smali == null) {
                logger.fine("Skipped (return type): ${adMethod.smaliSignature}")
                return@forEach
            }

            method.addInstructions(0, smali)
            changed++
            logger.info("Blocked: ${adMethod.smaliSignature}")
        }

        if (changed == 0 && !dispatcherBlocked) {
            throw PatchException(
                "Found no ad code to block in this version of Yahoo Mail. " +
                    "Run the \"Find ad code (debug)\" patch to see where it loads ads, " +
                    "then add that package to the \"More ad packages\" option."
            )
        }

        logger.info("Hide ads: blocked $changed ad methods.")
    }
}
