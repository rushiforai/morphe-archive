package app.kaveet.patches.ring.layout.shopdeals

import app.kaveet.patches.ring.shared.Constants.COMPATIBILITY_RING
import app.kaveet.patches.ring.shared.hideSidebarItems
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val ALL_DEALS = "Lcom/ringapp/feature/accessories/business/entities/AllDeals;"
private const val SINGLE_SUBJECT = "Lio/reactivex/subjects/SingleSubject;"

@Suppress("unused")
val hideShopDealsPatch = patch(
    name = "Hide Shop Deals",
    description = "Hides Shop Deals from the toolbar, sidebar and For You feed.",
) {
    compatibleWith(COMPATIBILITY_RING)

    execute {
        // Return an empty AllDeals for the SHOP_DEALS entry point without contacting the server.
        // The app already hides Shop Deals when there are no deals, such as the toolbar button:
        //   if (allDeals.deals.isEmpty()) return Single.just(ActionMenuItem.Hidden)
        // Other entry points, such as accessories compatible with a device, are unchanged.
        GetDealsFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, $ENTRY_POINT->SHOP_DEALS:$ENTRY_POINT
                if-ne p2, t0, :fetch_deals
                new-instance t0, $ALL_DEALS
                new-instance t1, Ljava/util/ArrayList;
                invoke-direct { t1 }, Ljava/util/ArrayList;-><init>()V
                new-instance t2, Ljava/util/ArrayList;
                invoke-direct { t2 }, Ljava/util/ArrayList;-><init>()V
                invoke-direct { t0, t1, t2 }, $ALL_DEALS-><init>(Ljava/util/ArrayList;Ljava/util/List;)V
                invoke-static { }, $SINGLE_SUBJECT->create()$SINGLE_SUBJECT
                move-result-object t1
                invoke-virtual { t1, t0 }, $SINGLE_SUBJECT->onSuccess(Ljava/lang/Object;)V
                return-object t1
                :fetch_deals
                nop
            """
        )

        // The sidebar entry is shown regardless of whether there are deals.
        hideSidebarItems(listOf("SHOP_DEALS"), labelSuffix = "shop_deals")
    }
}
