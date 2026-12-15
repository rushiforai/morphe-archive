package app.pcx.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val SDUI_D = "Lcom/loblaw/sdui/sdk/uicomponent/core/D;"

/** MainActivity.u(boolean): inflates the drawer's ViewStub on first use (ViewStub.inflate()). */
internal object DrawerInflateFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/common/view/MainActivity;", name = "u",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 1 && m.parameterTypes[0] == "Z" && m.instructionList().any { it.methodRef()?.let { r -> r.definingClass == "Landroid/view/ViewStub;" && r.name == "inflate" } == true } },
)

/** PcxCoreBaseFragment.J(view, id, navIndex): binds one bottom navigation tab (findViewById + click listener), once per screen that shows the bar. */
internal object NavTabBindFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/common/android/navigation/l;", name = "J",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 3 && m.parameterTypes[0] == "Landroid/view/View;" && m.parameterTypes[1] == "I" },
)

/** Bm.c.invoke: Compose lambdas of the product page holders; case 1 draws the SDUI carousel list (Related Items, Bestsellers, Recently Viewed) with D.h(component, ...). */
internal object PdpCarouselListFingerprint : Fingerprint(
    definingClass = "LBm/c;", name = "invoke",
    custom = { m: Method, _: ClassDef ->
        m.instructionList().any { it.fieldRef()?.let { f -> f.definingClass == "LBm/e;" && f.type == SDUI_D } == true } &&
            m.instructionList().any { it.methodRef()?.let { r -> r.definingClass == SDUI_D && r.name == "h" } == true }
    },
)

/** pdp.viewmodels.y.n(productDetails, ...): builds the product page's rows (image, title, description, nutrition, disclaimer, specifications...). */
internal object PdpItemsFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/pdp/viewmodels/y;", name = "n",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 14 && m.parameterTypes[0] == "Lcom/loblaw/pdp/interfaces/IGroceryProductDetails;" },
)

/**
 * The data classes that carry the category pages' notice text in a field "disclaimerText": its getter (R8 renamed it) is the only method that reads the field and returns a String.
 * BrowseL2Data feeds the listing's headline component, ProductGridData the grid header, HeadlineData the headline component itself.
 */
internal fun disclaimerGetter(cls: String) = Fingerprint(
    definingClass = cls, returnType = "Ljava/lang/String;",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.isEmpty() && m.instructionList().any { it.fieldRef()?.name == "disclaimerText" } },
)

internal val DISCLAIMER_GETTERS = listOf(
    "Lcom/loblaw/sdui/sdk/uicomponent/component/browsel2/data/BrowseL2Data;",
    "Lcom/loblaw/sdui/sdk/uicomponent/component/producttilegrid/data/ProductGridData;",
    "Lcom/loblaw/sdui/sdk/uicomponent/component/headline/data/HeadlineData;",
).map { disclaimerGetter(it) }
