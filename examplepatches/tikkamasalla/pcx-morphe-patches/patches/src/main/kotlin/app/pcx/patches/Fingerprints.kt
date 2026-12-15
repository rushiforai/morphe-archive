package app.pcx.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun Method.instructionList(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

internal fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
internal fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

internal const val MOSHI_LIST_ADAPTER = "Lts/m;"
internal const val UI_COMPONENT_ADAPTER = "Lcom/loblaw/sdui/sdk/uicomponent/core/serialization/UiComponentAdapter;"
internal const val GSON_COLLECTION_ADAPTER = "Lcom/google/gson/internal/bind/CollectionTypeAdapterFactory\$Adapter;"
internal const val SPONSORED_CAROUSEL_MODEL = "LHj/a;"

private fun Method.callsAdd(vararg owners: String) = instructionList().any {
    it.methodRef()?.let { r -> r.name == "add" && r.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && r.definingClass in owners } == true
}

/**
 * Moshi's List adapter (ts.m, name R8-obfuscated): fromJson(JsonReader) reads every array element through the element
 * adapter and ArrayList.add()s it. Anchor: class extends Lts/o; (Moshi's "collection()" adapter base) and fromJson
 * contains ArrayList.add. Every List<...> the app parses from JSON, including each tile list, passes through here.
 */
internal object MoshiListFromJsonFingerprint : Fingerprint(
    definingClass = MOSHI_LIST_ADAPTER,
    name = "fromJson",
    returnType = "Ljava/lang/Object;",
    custom = { m: Method, c: ClassDef -> c.superclass == "Lts/o;" && m.callsAdd("Ljava/util/ArrayList;") },
)

/** UiComponentAdapter.fromJson(JsonComponent): parses a component's children recursively and ArrayList.add()s each. */
internal object UiComponentChildrenFingerprint : Fingerprint(
    definingClass = UI_COMPONENT_ADAPTER,
    name = "fromJson",
    custom = { m: Method, _: ClassDef ->
        m.parameterTypes.map(CharSequence::toString) == listOf("${UI_COMPONENT_ADAPTER.dropLast(1)}\$JsonComponent;") && m.callsAdd("Ljava/util/ArrayList;")
    },
)

/** Gson's collection adapter read(): the only method of the class that calls Collection.add. */
internal object GsonCollectionReadFingerprint : Fingerprint(
    definingClass = GSON_COLLECTION_ADAPTER,
    returnType = "Ljava/lang/Object;",
    custom = { m: Method, _: ClassDef -> m.callsAdd("Ljava/util/Collection;") },
)

/** SponsoredCarouselModel(products, ...) constructor (the app's own "no sponsored carousel" value is built with products = EmptyList). */
internal object SponsoredCarouselModelConstructorFingerprint : Fingerprint(
    definingClass = SPONSORED_CAROUSEL_MODEL,
    name = "<init>",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 9 && m.parameterTypes.first() == "Ljava/util/List;" },
)

/** Lazy-column builder lambda of the search start screen: item { Scan Product Barcode row } (Km.j case 0x11) */
internal object SearchScanRowItemFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/sdui/sdk/uicomponent/component/shoppabledisplay/ui/e;",
    name = "invoke",
    custom = { m: Method, _: ClassDef -> SearchScanRow.find(m) != null },
)

internal object SearchScanRow {
    /** Index of the LazyListScope.item(...) call that registers the barcode row, or null. */
    fun find(m: Method): Int? {
        val ins = m.instructionList()
        for (i in 1 until ins.size - 1) {
            val ref = ins[i].methodRef() ?: continue
            if (ref.definingClass != "LKm/j;" || ref.name != "<init>") continue
            val prev = ins[i - 1]
            if (prev.opcode != Opcode.CONST_16 || (prev as NarrowLiteralInstruction).narrowLiteral != 0x11) continue
            // new Lq0/d; ...; invoke-static {scope, d}, LL2/A;->n(...)
            for (j in i + 1 until minOf(ins.size, i + 10)) {
                val r = ins[j].methodRef() ?: continue
                if (ins[j].opcode == Opcode.INVOKE_STATIC && r.definingClass == "LL2/A;" && r.name == "n") return j
            }
        }
        return null
    }
}

/** Search toolbar text-change observer: toolbar.getBinding().b (barcode LDImageButton).setVisibility(visible ? 0 : 8) */
internal object SearchBarcodeVisibilityFingerprint : Fingerprint(
    definingClass = "LUn/c;",
    custom = { m: Method, _: ClassDef -> SearchBarcodeVisibility.find(m) != null },
)

internal object SearchBarcodeVisibility {
    /** Index of the setVisibility() call right after the barcode button field read. */
    fun find(m: Method): Int? {
        val ins = m.instructionList()
        for (i in ins.indices) {
            val f = ins[i].fieldRef() ?: continue
            if (f.definingClass != "Lig/c;" || f.name != "b" || f.type != "Lcom/loblaw/common/ui/widget/LDImageButton;") continue
            for (j in i + 1 until minOf(ins.size, i + 6)) {
                val r = ins[j].methodRef() ?: continue
                if (r.name == "setVisibility" && r.definingClass == "Landroid/view/View;") return j
            }
        }
        return null
    }
}

internal const val PAGE_PROVIDER = "Lcom/loblaw/sduipage/provider/d;"

/** sduipage.provider.d.c(PageLayout, String): builds a page's zone lists from the server layout (every SDUI page). */
internal object PageProviderBuildFingerprint : Fingerprint(
    definingClass = PAGE_PROVIDER, name = "c",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 2 && m.parameterTypes[1] == "Ljava/lang/String;" },
)

/** sduipage.provider.d.d(List): appends/refreshes components of the main zone. */
internal object PageProviderAppendFingerprint : Fingerprint(
    definingClass = PAGE_PROVIDER, name = "d",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") },
)

/** sduipage.provider.d.a(List): static, dedups a zone's components into a persistent list (ArrayList.add per kept one). */
internal object PageProviderDedupFingerprint : Fingerprint(
    definingClass = PAGE_PROVIDER, name = "a",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") },
)

/**
 * rapid.view.b case 18: the Compose lambda that draws the barcode icon (painter 0x7f0803dd, contentDescription
 * string and_searchbar_barcode_acc_label 0x7f1403b5) in the search RESULTS bar.
 */
internal object ResultsBarBarcodeIconFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/rapid/view/b;", name = "invoke",
    custom = { m: Method, _: ClassDef ->
        m.instructionList().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f1403b5 }
    },
)

/** HomePageContentViewModel.executePageRequest coroutine body: the only place the Home view model gives the provider a server layout. */
internal object HomeExecutePageRequestFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/home/viewmodels/HomePageContentViewModel\$executePageRequest\$1;",
    name = "invokeSuspend",
)

/** cartcheckout.viewmodel.l: builds the cart's item list; adds a UiComponent(SHOPPABLE_DISPLAY, "NEXT_GEN_ON_CART") ad slot (F) before the sponsored carousel. */
internal object CartNextGenAdFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/cartcheckout/viewmodel/l;",
    custom = { m: Method, _: ClassDef ->
        m.instructionList().any { (it as? ReferenceInstruction)?.reference.let { r -> r is com.android.tools.smali.dexlib2.iface.reference.StringReference && r.string == "NEXT_GEN_ON_CART" } }
    },
)

/**
 * The search RESULTS bar row (a case of the synthetic Compose lambda productcarouselcard.ui.c.invoke) ends with
 * IconButton(onClick = scan, content = search.screen.a.a /* the barcode icon */). Hiding only the icon leaves the 48dp button
 * clickable, so the whole IconButton call (LL9/a;->h) is dropped instead.
 */
internal object ResultsBarBarcodeButtonFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/sdui/sdk/uicomponent/component/productcarouselcard/ui/c;", name = "invoke",
    custom = { m: Method, _: ClassDef -> ResultsBarBarcodeButton.find(m) != null },
)

internal object ResultsBarBarcodeButton {
    /** Index of the IconButton call that follows the read of the barcode icon lambda (a static field of search.screen.a), or null. */
    fun find(m: Method): Int? {
        val ins = m.instructionList()
        for (i in ins.indices) {
            val f = ins[i].fieldRef() ?: continue
            if (f.definingClass != "Lcom/loblaw/search/screen/a;") continue
            for (j in i + 1 until minOf(ins.size, i + 40)) {
                val r = ins[j].methodRef() ?: continue
                if (r.definingClass == "LL9/a;" && r.name == "h") return j
            }
        }
        return null
    }
}

/**
 * CartViewModel.nextGenDataDeferred lambda (compose cart): fetches the "cartReview" ad (a NextGenAdModel) that the cart
 * LazyColumn renders after the items as the sponsored card (Nestle "Your Holiday Ritual"). Returning null makes the
 * ke.E.shoppableDisplayData null check skip the item (no card, no gap, no ad request).
 */
internal object CartNextGenCardFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/cartcheckout/view/CartViewModel\$nextGenDataDeferred\$1;",
    name = "invokeSuspend",
)

/** flow { } body of GroceryPdpViewModel.initWith's fetchSduiSponsoredCarousels: SDUI slug request whose O(components) the product page's combineLatest waits for. */
internal object PdpSponsoredCarouselsFlowFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/pdp/viewmodels/GroceryPdpViewModel\$initWith\$fetchSduiSponsoredCarousels\$1\$1;",
    name = "invokeSuspend",
)
