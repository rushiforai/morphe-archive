package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val TILE = "Lcom/loblaw/sdui/sdk/uicomponent/data/ProductTileDetails;"
private const val UI_COMPONENT = "Lcom/loblaw/sdui/sdk/uicomponent/core/models/UiComponent;"
private const val UI_DATA = "Lcom/loblaw/sdui/sdk/uicomponent/core/models/UiComponentData;"
private const val API_PRODUCT = "Lol/B0;"
private const val HELPER_NAME = "pcxAdd"
private const val HELPER = "$MOSHI_LIST_ADAPTER->$HELPER_NAME(Ljava/util/Collection;Ljava/lang/Object;)Z"

private const val D = "Lcom/loblaw/sdui/sdk/uicomponent/"
private val SPONSORED_COMPONENTS = listOf(
    // data class, getter return type (Z or Boolean)
    "${D}data/BrandSpotlightData;" to "Z",
    "${D}data/ShoppableDisplayData;" to "Z",
    "${D}data/IabBannerData;" to "Z",
    "${D}component/nativedisplay/data/NativeDisplayData;" to "Ljava/lang/Boolean;",
    "${D}component/promotile/data/MediaPromoTileData;" to "Ljava/lang/Boolean;",
)

/** Adds-to-collection filter: returns false (element dropped) for sponsored tiles, API products and ad components. */
private fun helperSmali(): String {
    val components = SPONSORED_COMPONENTS.withIndex().joinToString("\n") { (i, p) ->
        val (cls, type) = p
        val unbox = if (type == "Z") "" else """
            if-eqz v0, :add
            invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
            move-result v0
        """
        """
            :c$i
            instance-of v0, v1, $cls
            if-eqz v0, :c${i + 1}
            check-cast v1, $cls
            invoke-virtual {v1}, $cls->getIsSponsored()$type
            move-result${if (type == "Z") "" else "-object"} v0
            $unbox
            if-nez v0, :drop
            goto :add
        """
    }
    return """
        invoke-static {}, Lapp/pcx/ext/PcxPrefs;->sponsored()Z
        move-result v0
        if-eqz v0, :add
        instance-of v0, p1, $TILE
        if-eqz v0, :not_tile
        move-object v1, p1
        check-cast v1, $TILE
        iget-boolean v0, v1, $TILE->A:Z
        if-nez v0, :drop
        iget-boolean v0, v1, $TILE->B:Z
        if-nez v0, :drop
        iget-object v0, v1, $TILE->D:Lcom/loblaw/sdui/sdk/uicomponent/data/SponsoredCreativeAnalytics;
        if-nez v0, :drop
        goto :add
        :not_tile
        instance-of v0, p1, $API_PRODUCT
        if-eqz v0, :not_api
        move-object v1, p1
        check-cast v1, $API_PRODUCT
        invoke-virtual {v1}, $API_PRODUCT->z()Ljava/lang/Boolean;
        move-result-object v0
        if-eqz v0, :api_creative
        invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
        move-result v0
        if-nez v0, :drop
        :api_creative
        invoke-virtual {v1}, $API_PRODUCT->A()Lol/J0;
        move-result-object v0
        if-nez v0, :drop
        goto :add
        :not_api
        instance-of v0, p1, $UI_COMPONENT
        if-eqz v0, :add
        invoke-static {p1}, Lapp/pcx/ext/PcxFilter;->dropAd(Ljava/lang/Object;)Z
        move-result v0
        if-nez v0, :drop
        move-object v1, p1
        check-cast v1, $UI_COMPONENT
        invoke-virtual {v1}, $UI_COMPONENT->getData()$UI_DATA
        move-result-object v1
        $components
        :c${SPONSORED_COMPONENTS.size}
        goto :add
        :add
        invoke-interface {p0, p1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
        move-result v0
        return v0
        :drop
        invoke-static {p0}, Lapp/pcx/ext/PcxFilter;->dropped(Ljava/util/Collection;)V
        const/4 v0, 0x0
        return v0
    """
}

@Suppress("unused")
val hideSponsoredPatch = bytecodePatch(
    name = "Hide sponsored listings",
    description = "Removes sponsored products, sponsored brand banners and sponsored carousels at the JSON/model layer, so " +
        "the grids close up without empty slots.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/extension.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        // 1. helper: static boolean pcxAdd(Collection, Object), added to the Moshi list adapter class.
        val moshi = MoshiListFromJsonFingerprint.method
        val moshiClass = mutableClassDefBy(MOSHI_LIST_ADAPTER)
        moshiClass.methods.add(
            ImmutableMethod(
                MOSHI_LIST_ADAPTER, HELPER_NAME,
                listOf(ImmutableMethodParameter("Ljava/util/Collection;", null, null), ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
                "Z", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(8),
            ).toMutable().apply { addInstructionsWithLabels(0, helperSmali()) },
        )

        // 2. each collector: swap the add() call for the filter
        fun redirectAdd(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, owner: String, invoke: String) {
            val idx = method.instructionList().indexOfFirst { it.methodRef()?.let { r -> r.name == "add" && r.definingClass == owner } == true }
            if (idx < 0) throw PatchException("no $owner->add in ${method.definingClass}->${method.name}")
            val ins = method.instructionList()[idx] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            method.replaceInstruction(idx, "invoke-static { v${ins.registerC}, v${ins.registerD} }, $HELPER")
        }
        redirectAdd(moshi, "Ljava/util/ArrayList;", "list")
        redirectAdd(UiComponentChildrenFingerprint.method, "Ljava/util/ArrayList;", "children")
        redirectAdd(GsonCollectionReadFingerprint.method, "Ljava/util/Collection;", "gson")

        // 3. SponsoredCarouselModel(products, ..., mask): always build the app's own "empty" value
        //    (products = EmptyList, every other argument defaulted, mask 0x3fe) -> no carousel on PDP/cart/CMS pages.
        SponsoredCarouselModelConstructorFingerprint.method.guardWithSetting(
            "Lapp/pcx/ext/PcxPrefs;->sponsored()Z",
            """
                sget-object p1, Lkotlin/collections/EmptyList;->a:Lkotlin/collections/EmptyList;
                const/16 p9, 0x3fe
            """,
        )

        // 4. compose cart: the sponsored card after the items (NextGenAdModel "cartReview") is never fetched, so it is never shown
        CartNextGenCardFingerprint.method.guardWithSetting(
            "Lapp/pcx/ext/PcxPrefs;->sponsored()Z",
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // 5. product page: the page waits (combineLatest in GroceryPdpViewModel.initWith) for the SDUI request of the "my-pcx-product-details-page"
        //    slug, which only brings the sponsored carousel and the Related / Bestsellers / Recently viewed carousels. When none of them is wanted, the
        //    flow fails at once and its own catch emits the app's empty value O(null), so the page renders without that request.
        PdpSponsoredCarouselsFlowFingerprint.method.guardWithSetting(
            "Lapp/pcx/ext/PcxPrefs;->sponsored()Z",
            listOf("pcx_related", "pcx_bestsellers", "pcx_recent").joinToString("") { key ->
                """
                    const-string v0, "$key"
                    invoke-static {v0}, Lapp/pcx/ext/PcxPrefs;->get(Ljava/lang/String;)Z
                    move-result v0
                    if-nez v0, :pcx_stock
                """
            } + """
                new-instance v0, Ljava/lang/IllegalStateException;
                invoke-direct {v0}, Ljava/lang/IllegalStateException;-><init>()V
                throw v0
            """,
        )
    }
}
