package app.pcx.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val PCX_REV = "Lapp/pcx/rev/PcxRev;"

/**
 * PDP view model y.n(IGroceryProductDetails, ...): builds the product page's item list (title item K, image/headline item C) from the
 * product details object. Every delivery of the details to the page passes through here.
 */
internal object PdpItemsBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/pdp/viewmodels/y;",
    name = "n",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.firstOrNull() == "Lcom/loblaw/pdp/interfaces/IGroceryProductDetails;" },
)

/** The product page fragment's onViewCreated(View, Bundle): the root view (CoordinatorLayout) of the page. */
internal object PdpViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/pcx/pdp/PcxProductDetailsViewController;",
    name = "onViewCreated",
)

/** ProductTileDetails primary constructor (the Moshi adapter and copy() call it; the synthetic default-args one delegates to it). */
internal object ProductTileConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/sdui/sdk/uicomponent/data/ProductTileDetails;",
    name = "<init>",
    custom = { m: Method, _: ClassDef ->
        val p = m.parameterTypes.map(CharSequence::toString)
        p.size > 30 && p.none { it == "Lkotlin/jvm/internal/DefaultConstructorMarker;" } && p[1] == "Ljava/lang/String;" && p[3] == "Ljava/lang/String;" &&
            p.count { it == "Lcom/loblaw/sdui/sdk/uicomponent/data/ProductTileDetails\$Ratings;" } == 1
    },
)

/**
 * The product page's summary view holder (title + price card, layout view_holder_product_summary_tile): constructor (View itemView,
 * accessibility order, onNavigateToPcoEnrolment, onClickNbrf). The extension adds its rating row under the title there.
 */
internal object ProductSummaryHolderFingerprint : Fingerprint(
    definingClass = "LBm/u;",
    name = "<init>",
    custom = { m: Method, _: ClassDef ->
        val p = m.parameterTypes.map(CharSequence::toString)
        p.size == 4 && p[0] == "Landroid/view/View;" && p[2] == "Lkotlin/jvm/functions/Function0;" && p[3] == "Lkotlin/jvm/functions/Function0;"
    },
)
