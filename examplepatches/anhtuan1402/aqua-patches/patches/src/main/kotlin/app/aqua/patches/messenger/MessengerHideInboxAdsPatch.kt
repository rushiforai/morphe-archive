package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object MessagingAdsQpBannerKillSwitchFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("messaging.business.adcreation.quickpromotion.MessagingAdsQuickPromotionBanner"),
    ),
)

private object QuickPromotionBannerShowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Ljava/lang/Class;"),
    filters = listOf(
        string("maybeShowQuickPromotionBanner"),
    ),
)

private object InboxPromoSupplierKillSwitchesFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ ->
        val strs = method.implementation?.instructions
            ?.mapNotNull {
                ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                    ?.string
            }
            ?.toSet() ?: emptySet()
        strs.any {
            it == "messaging.friending.growthpromotioninboxunit.itemsupplier.GrowthPromotionUnitInboxItemSupplierImplementation" ||
                it == "messaging.friending.inboxunit.itemsupplier.PeopleYouMayKnowItemSupplierImplementation" ||
                it == "messaging.friending.inboxthreadlistend.itemsupplier.PYMKThreadListEndItemSupplier" ||
                it == "messaging.communitymessaging.suggestedcommunitychats.suggestedcommunitychatitemsupplier.SuggestedCommunityChatItemSupplierImplementation" ||
                it == "messaging.marketplace.marketplacefolder.threadlistqp.MarketplaceThreadlistQuickPromotionItemSupplierImplementation" ||
                it == "messaging.catchup.inboxbanner.itemsupplier.CatchUpBannerItemSupplierImplementation"
        }
    },
)

private object InboxItemListProcessorFingerprint : Fingerprint(
    returnType = "Lcom/google/common/collect/ImmutableList;",
    filters = listOf(
        string("messaging.inbox.itemlistprocessor.ItemListProcessorInterfaceSpec"),
        string("processItems"),
    ),
)

@Suppress("unused")
val messengerHideInboxAdsPatch = patch(
    name = "Hide inbox ads and promos",
    description = "Hide Messenger Inbox ads, sponsored units, quick promotion banners, PYMK cards, " +
        "and suggested community clutter (toggleable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        val guardReturnFalse = """
            invoke-static {}, $MESSENGER_CLEAN_UI->hideInboxAds()Z
            move-result v0
            if-eqz v0, :aqua_continue
            const/4 v0, 0x0
            return v0
            :aqua_continue
            nop
        """.trimIndent()

        // 1. Disable MessagingAdsQuickPromotionBanner killswitch.
        check(MessagingAdsQpBannerKillSwitchFingerprint.matchAll(1..1).size == 1)
        MessagingAdsQpBannerKillSwitchFingerprint.method.addInstructions(0, guardReturnFalse)

        // 2. Guard maybeShowQuickPromotionBanner(View, Class).
        check(QuickPromotionBannerShowFingerprint.matchAll(1..1).size == 1)
        QuickPromotionBannerShowFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_CLEAN_UI->hideInboxAds()Z
                move-result v0
                if-eqz v0, :aqua_continue
                return-void
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 3. Suppress Inbox promotional / PYMK / Catch-Up / Marketplace QP / Suggested Community suppliers.
        val promoMatches = InboxPromoSupplierKillSwitchesFingerprint.matchAll()
        check(promoMatches.isNotEmpty()) { "Could not locate Inbox promo supplier killswitches" }
        promoMatches.forEach { match ->
            match.method.addInstructions(0, guardReturnFalse)
        }

        // 4. Filter any remaining Sponsored / InboxAd items passing through every Inbox item processor pipeline.
        val processorMatches = InboxItemListProcessorFingerprint.matchAll(1..20)
        var hookedProcessors = 0
        processorMatches.forEach { match ->
            val processItems = match.method
            val listParamIndex = processItems.parameterTypes.indexOfFirst {
                it == "Lcom/google/common/collect/ImmutableList;"
            }
            if (listParamIndex < 0) return@forEach
            val isStatic = (processItems.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.STATIC.value) != 0
            val pReg = "p${if (isStatic) listParamIndex else listParamIndex + 1}"
            processItems.addInstructions(
                0,
                """
                    invoke-static/range {$pReg .. $pReg}, $MESSENGER_CLEAN_UI->filterInboxItems(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Lcom/google/common/collect/ImmutableList;
                    move-object/from16 $pReg, v0
                """.trimIndent(),
            )
            hookedProcessors++
        }
        check(hookedProcessors > 0) { "No ImmutableList parameter found in any InboxItemListProcessor.processItems" }

        attachMessengerSettings("attachInboxAds")
    }
}
