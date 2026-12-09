package app.msgpatches.patches.messenger.ads.promotions

import app.morphe.patcher.patch.bytecodePatch
import app.msgpatches.patches.messenger.shared.EXTENSION_CLASSES
import app.msgpatches.patches.messenger.shared.disablePluginGates
import app.msgpatches.patches.messenger.shared.holdsString
import app.msgpatches.patches.messenger.shared.mutableMethodOf
import app.msgpatches.patches.messenger.shared.returnEarlyVoid
import app.msgpatches.patches.messenger.shared.singleOrPatchException
import app.msgpatches.patches.shared.Constants.COMPATIBILITY_MESSENGER
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Hide inbox and thread promotions"
private const val MUSE_PROMO_FETCH = "MarketplaceInboxMusePromoFetch"

@Suppress("unused")
val hidePromotionsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides quick-promotion banners in Messenger's thread list and thread view, growth " +
        "promotion units, Active Now and storage upsell banners, ad creation prompts, and Marketplace promos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)

    execute {
        disablePluginGates(
            PATCH,
            "com.facebook.messaging.quickpromotion.plugins.threadlist.QuickpromotionThreadlistKillSwitch",
            "com.facebook.messaging.quickpromotion.plugins.threadlistmsys.QuickpromotionThreadlistmsysKillSwitch",
            "com.facebook.messaging.quickpromotion.plugins.threadview.QuickpromotionThreadviewKillSwitch",
            "com.facebook.messaging.quickpromotion.plugins.threadviewmsys.QuickpromotionThreadviewmsysKillSwitch",
            "com.facebook.messaging.friending.plugins.growthpromotioninboxunit.FriendingGrowthpromotioninboxunitKillSwitch",
            "com.facebook.messaging.inbox2.activenow.upsell.plugins.banner.Inbox2ActivenowUpsellBannerKillSwitch",
            "com.facebook.messaging.storagemanagement.upsells.plugins.upsellbanner.StoragemanagementUpsellsUpsellbannerKillSwitch",
            "com.facebook.messaging.business.plugins.adcreation.BusinessAdcreationKillSwitch",
            "com.facebook.messaging.marketplace.plugins.marketplacefolder.threadlistqp.MarketplaceThreadlistQuickPromotionItemSupplierImplementation",
        )

        val musePromoFetchers = mutableListOf<Method>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_CLASSES)) return@classDefForEach
            for (method in classDef.methods) {
                if (method.returnType == "V" && method.parameterTypes.isEmpty() && holdsString(method, MUSE_PROMO_FETCH)) {
                    musePromoFetchers += method
                }
            }
        }
        val fetcher = musePromoFetchers.singleOrPatchException("$PATCH ($MUSE_PROMO_FETCH)")
        mutableMethodOf(fetcher).returnEarlyVoid()
    }
}
