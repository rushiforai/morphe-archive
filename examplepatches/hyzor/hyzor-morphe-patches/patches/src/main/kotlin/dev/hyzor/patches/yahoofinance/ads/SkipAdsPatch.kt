/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0,
 * re-resolved for Yahoo Finance 26.25.1 (versionCode 1360107857).
 */

package dev.hyzor.patches.yahoofinance.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.COMPOSER
import dev.hyzor.patches.yahoofinance.shared.Constants.FUNCTION0
import dev.hyzor.patches.yahoofinance.shared.Constants.FUNCTION1
import dev.hyzor.patches.yahoofinance.shared.Constants.MODIFIER
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import dev.hyzor.patches.yahoofinance.shared.composablesByShape
import dev.hyzor.patches.yahoofinance.shared.methodByShape
import dev.hyzor.patches.yahoofinance.shared.offFlags
import dev.hyzor.patches.yahoofinance.shared.onArticlePageFinished
import dev.hyzor.patches.yahoofinance.shared.parameterRegisterCount
import dev.hyzor.patches.yahoofinance.shared.yahoofinanceExtensionPatch

// ─────────────────────────────────────────────────────────────────────────────
// Yahoo Finance 26.25.1 — Skip ads.
//
// Every ad slot (the Home pencil, the Markets and quote page slots, Key Stats,
// More News, the Inception and React Native slots, and the Taboola stream ads)
// gets its ad from the Sponsored Moments SDK's fetcher. R8 renames its classes
// and the letters shift between releases, so it and the composables below are
// found by package, method name, and signature (methodByShape):
//
//   a(listener, String, callback)
//                    a slot asks for an ad and waits. It now gets an ad error
//                    (100, the code the SDK uses for a failed Taboola fetch)
//                    at once, so the slot shows its empty state.
//   h(String, callback), i(String, int, callback), v(String, callback), m(String, callback)
//                    the GAM and Taboola requests, "is an ad ready" and the
//                    cache serve. In 26.24.1 and later their names share
//                    signatures with other fetcher methods, so the code is
//                    checked too: GAM waits for GAM_AD_REQUEST, Taboola calls
//                    the Taboola request builder, and the cache logs
//                    "Cache serve".
//
// Video: the Video 2.0 pencil ad is turned off in VideoKitAdsConfig, Yahoo's
// video player (SapiMediaItemProviderConfig) is told the ads opt-out is on, so
// it sends dnt=true and no device ID, and its ad-break addresses point at an
// address that does not resolve. The flag inceptionQspNewsListAds reads as off,
// so More News on quote pages has no ad rows.
//
// A failed ad still leaves its row in the Home news list ("Your latest"): a
// card labelled AD with nothing in it. The composables that draw that row now
// return before drawing, and so does the Google Ad Manager slot in the same
// list and its 300x250 placeholder.
//
// The other ad slots draw a pulsing placeholder while they wait for an ad, and
// some keep waiting. Their composables now return before drawing: the Inception
// ad slot (300x250 and banner slots on Home, News, and quote pages), and the
// Home pencil ad.
//
// The quote page (Summary, News, Analysis, and Financials tabs) is a list of
// modules, and each module's c(Context, state) returns the row it draws, or
// null when the user has Yahoo Finance Plus without ads. Its ad slots are the
// top center ad and the pencil ads below the chart and on the other tabs. Both
// c methods now return null, so the slots are never added. R8 renames these
// classes, so they are found by the QuoteTabElement value their constructors
// pass: TOP_CENTER_AD for the top center ad module, and SUMMARY_PENCIL_AD for
// the pencil ad module's subclass.
//
// The quote page's News tab is a news stream with ad positions in it. The
// stream ad loader gives users of Yahoo Finance Plus without ads an empty
// result, which adds no row; it now gives that result to everyone. The empty
// result is the first ads model class the loader creates.
//
// The same stream has Sponsored Moments ad rows (a class in stream/model with
// s(FrameLayout, ad view) and v(Context, FrameLayout, Pair)). s with no ad view
// collapses the row to nothing, which is how the app handles a missing ad. s
// now always runs with no ad view, and v calls it instead of drawing the
// placeholder.
//
// With the ad gone, the 45dp spacer above "Your most actives" left a wide empty
// band, so it is tightened to 12dp. This is purely cosmetic and best-effort:
// the spacer's value and the class holding it drift between releases, so a miss
// is skipped rather than failing the patch.
//
// Articles are finance.yahoo.com pages in a WebView, with their own ad slots.
// When a Yahoo page finishes loading, ArticleCleanup.hideAds adds a style that
// hides every element Yahoo marks as an ad container, with the space it keeps.
//
// The ad-free entitlement of Yahoo Finance Plus is not touched.
// ─────────────────────────────────────────────────────────────────────────────

// The Sponsored Moments fetcher package, and the obfuscated packages whose
// classes appear in the signatures below (any class directly in each).
private const val FETCHER = "Lcom/oath/mobile/ads/sponsoredmoments/fetcher/"
private const val AD_MODELS = "Lcom/oath/mobile/ads/sponsoredmoments/models/"
private const val AD_UTILS = "Lcom/oath/mobile/ads/sponsoredmoments/utils/"
private const val TABOOLA_ADAPTER = "Lcom/oath/mobile/ads/sponsoredmoments/adsServiceAdapter/taboola/"
private const val NO_ADS_URL = "https://video-api.invalid/"

private val STREAM_AD_ROW_PARAMETERS =
    listOf(NEWS_MODEL, NEWS_MODEL, FUNCTION0, FUNCTION0, FUNCTION0, MODIFIER, COMPOSER)

/** Whether [method]'s code has an instruction whose reference passes [test]. */
private fun Method.references(test: (Any) -> Boolean) = implementation?.instructions?.any {
    it is ReferenceInstruction && test(it.reference)
} == true

/**
 * The Google Ad Manager request: it waits for AdRequestUtilsType.GAM_AD_REQUEST.
 * R8 renames the enum in 26.25.1 (utils/d), so it is matched by its package.
 */
private fun Method.readsGamRequestType() = references {
    it is FieldReference && it.name == "GAM_AD_REQUEST" && it.definingClass.startsWith(AD_UTILS)
}

/** The Taboola request: it calls the method that builds the Taboola ad request. */
private fun Method.buildsTaboolaRequest() = references {
    it is MethodReference && it.returnType.startsWith(TABOOLA_ADAPTER)
}

/** The stream ad card: it embeds the ad's view (AndroidView). The row around it does not. */
private fun Method.embedsAndroidView() = references {
    it is MethodReference && it.definingClass.startsWith("Landroidx/compose/ui/viewinterop/")
}

/** The Google Ad Manager slot's 300x250 placeholder. */
private fun Method.drawsAdPlaceholder() = references {
    it is StringReference && it.string == "Sponsored Moments Ad placeholder"
}

/** The ad cache: it logs a cache serve. Its caller has the same signature. */
private fun Method.servesFromCache() = references {
    it is StringReference && it.string.startsWith("Cache serve")
}

private fun MutableMethod.requireParameterRegisters(role: String, vararg parameterIndexes: Int) {
    val implementation = implementation ?: throw PatchException("$role has no code")
    val firstParameter = implementation.registerCount - parameterRegisterCount()
    parameterIndexes.forEach { index ->
        val register = firstParameter + index
        if (register > 15) {
            throw PatchException("$role: p$index is v$register, past the 4-bit invoke limit; re-resolve the hook")
        }
    }
}

private fun MutableMethod.requireLocalRegister(role: String) {
    val implementation = implementation ?: throw PatchException("$role has no code")
    if (implementation.registerCount <= parameterRegisterCount()) {
        throw PatchException("$role has no local register for v0; re-resolve the hook")
    }
}

/** Whether [type] is a class directly in this package. */
private fun String.fitsDirectly(type: String) = type.startsWith(this) && type.indexOf('/', length) < 0

/** The one class directly in quote/model whose constructor reads QuoteTabElement.[element]. */
private fun classUsingQuoteElement(element: String): ClassDef {
    val matches = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!QUOTE_MODEL.fitsDirectly(classDef.type)) return@classDefForEach
        val reads = classDef.methods.any { method ->
            method.name == "<init>" &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.SGET_OBJECT &&
                        ((instruction as ReferenceInstruction).reference as FieldReference).let {
                            it.definingClass == QUOTE_TAB_ELEMENT && it.name == element
                        }
                } == true
        }
        if (reads) matches += classDef
    }
    return matches.singleOrNull()
        ?: throw PatchException("QuoteTabElement.$element: expected 1 module, found ${matches.size}")
}

@Suppress("unused")
val skipAdsPatch = patch(
    name = "Skip ads",
    description = "Removes the ads on Home, Markets, quote pages, and news, and the ads in videos.",
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(yahoofinanceExtensionPatch, spoofCertificateHeaderPatch)

    execute {
        val awaitAd = methodByShape(FETCHER, null, listOf(FETCHER, "Ljava/lang/String;", FETCHER), "V")
        // The injected call uses p1 as the listener, so a must be an instance method.
        if (AccessFlags.STATIC.isSet(awaitAd.accessFlags)) throw PatchException("Sponsored Moments a() is static")
        awaitAd.requireParameterRegisters("Sponsored Moments a()", 1)
        awaitAd.requireLocalRegister("Sponsored Moments a()")
        val listener = awaitAd.parameterTypes.first().toString()
        awaitAd.addInstructions(
            0,
            """
                const/16 v0, 0x64
                invoke-interface { p1, v0 }, $listener->a(I)V
                return-void
            """,
        )
        methodByShape(FETCHER, null, listOf("Ljava/lang/String;", FETCHER), "V") { it.readsGamRequestType() }
            .addInstructions(0, "return-void")
        methodByShape(FETCHER, null, listOf("Ljava/lang/String;", "I", FETCHER), "V") { it.buildsTaboolaRequest() }
            .addInstructions(0, "return-void")
        methodByShape(FETCHER, null, listOf("Ljava/lang/String;", FETCHER), "Z").addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        methodByShape(FETCHER, null, listOf("Ljava/lang/String;", FETCHER), AD_MODELS) { it.servesFromCache() }
            .addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )

        VideoKitAdsConfigFingerprint.method.addInstructions(0, "const/4 p3, 0x0")
        AdsOptOutFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        listOf(AdBreaksEndpointFingerprint, AdsEndpointFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    const-string v0, "$NO_ADS_URL"
                    return-object v0
                """,
            )
        }

        // The Home news list's stream ad row and card. In 26.25.1 the small function
        // between them takes a modifier too, so it matches as a third.
        val streamAds = composablesByShape(NEWS_COMPOSE, STREAM_AD_ROW_PARAMETERS, 2..3)
        if (streamAds.none { it.embedsAndroidView() }) throw PatchException("Stream ad card not found")

        // The Inception ad slot, and its 300x250 and banner slots.
        val inceptionAds = composablesByShape(
            INCEPTION_COMPOSE,
            listOf(INCEPTION_COMPOSE, INCEPTION, FUNCTION0, MODIFIER, COMPOSABLE_LAMBDA, COMPOSER),
            1..1,
        ) + composablesByShape(
            INCEPTION_COMPOSE,
            listOf(INCEPTION, FUNCTION1, FUNCTION0, FUNCTION0, MODIFIER, COMPOSER),
            2..2,
        )

        (
            streamAds + inceptionAds + listOf(
                // The Home pencil ad.
                methodByShape(PENCIL_AD, null, listOf(FUNCTION1, FUNCTION0, FUNCTION0, HOME_AD, COMPOSER, "I"), "V"),
                methodByShape(
                    PENCIL_AD,
                    null,
                    listOf(FUNCTION1, FUNCTION0, FUNCTION0, MODIFIER, HOME_AD, COMPOSER, "I"),
                    "V",
                ),
                // The Google Ad Manager row in the Home news list, and its placeholder.
                methodByShape(
                    NEWS_COMPOSE,
                    null,
                    listOf(NEWS_MODEL, FUNCTION0, FUNCTION0, FUNCTION0, MODIFIER, "Z", COMPOSER, "I", "I"),
                    "V",
                ),
                methodByShape(NEWS_COMPOSE, null, listOf(COMPOSER, "I"), "V") { it.drawsAdPlaceholder() },
            )
            ).forEach { it.addInstructions(0, "return-void") }

        // The quote page's ad modules: the top center ad module, and the pencil ad module
        // that SUMMARY_PENCIL_AD's class extends.
        val topCenterAdModule = classUsingQuoteElement("TOP_CENTER_AD").type
        val pencilAdModule: String = classUsingQuoteElement("SUMMARY_PENCIL_AD").superclass
            ?.takeIf { QUOTE_MODEL.fitsDirectly(it) }
            ?: throw PatchException("Pencil ad module not found")
        // Both modules can extend a shared ad module (LegacyQuoteAdModule), which has the c
        // method, so each module's c is looked up through its superclasses, and the shared one
        // is patched once.
        listOf(topCenterAdModule, pencilAdModule).map { module ->
            generateSequence(mutableClassDefBy(module)) { classDef ->
                classDef.superclass?.takeIf { QUOTE_MODEL.fitsDirectly(it) }?.let { mutableClassDefBy(it) }
            }.firstNotNullOfOrNull { classDef ->
                classDef.methods.singleOrNull { method ->
                    method.name == "c" &&
                        method.implementation != null &&
                        method.parameterTypes.map { it.toString() }.let {
                            it.size == 2 && it[0] == "Landroid/content/Context;" && QUOTE_MODEL.fitsDirectly(it[1])
                        }
                }
            } ?: throw PatchException("$module: row builder not found")
        }.distinct().forEach { buildRow ->
            buildRow.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }

        // The stream ad loader answers every ad position with its empty result. It is found by
        // its signature alone.
        methodByShape("${FINANCE}ads/", null, listOf("I"), STREAM_AD_MODELS).apply {
            val noAd = implementation!!.instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.NEW_INSTANCE) return@firstNotNullOfOrNull null
                ((instruction as ReferenceInstruction).reference as TypeReference).type
                    .takeIf { STREAM_AD_MODELS.fitsDirectly(it) }
            } ?: throw PatchException("Stream ad loader: empty result not found")
            val noAdClass = classDefByOrNull(noAd)
                ?: throw PatchException("Stream ad loader: empty result $noAd not found")
            if (noAdClass.methods.none { it.name == "<init>" && it.parameterTypes.isEmpty() }) {
                throw PatchException("Stream ad loader: empty result $noAd has no zero-argument constructor")
            }
            addInstructions(
                0,
                """
                    new-instance v0, $noAd
                    invoke-direct { v0 }, $noAd-><init>()V
                    return-object v0
                """,
            )
        }

        // The Sponsored Moments rows in the quote News tab collapse instead of waiting for an
        // ad.
        val placeholder = methodByShape(
            "${FINANCE}stream/model/",
            null,
            listOf("Landroid/content/Context;", FRAME_LAYOUT, "Lkotlin/Pair;"),
            "V",
        )
        val showAd = mutableClassDefBy(placeholder.definingClass).methods.singleOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() }.let {
                    it.size == 2 && it[0] == FRAME_LAYOUT && SM_UI.fitsDirectly(it[1])
                }
        } ?: throw PatchException("Sponsored Moments stream row: ad view method not found")
        showAd.requireParameterRegisters("Sponsored Moments stream ad view", 2)
        placeholder.requireParameterRegisters("Sponsored Moments stream row", 0, 2)
        placeholder.requireLocalRegister("Sponsored Moments stream row")
        showAd.addInstructions(0, "const/4 p2, 0x0")
        placeholder.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual { p0, p2, v0 }, ${showAd.definingClass}->${showAd.name}($FRAME_LAYOUT${showAd.parameterTypes[1]})V
                return-void
            """,
        )

        // Best-effort: the 45dp band only exists on releases that have not already tightened
        // it, so a miss here is skipped rather than failing the patch.
        MostActivesHeaderFingerprint.methodOrNull?.apply {
            val index = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.CONST_HIGH16 && (it as NarrowLiteralInstruction).narrowLiteral == HEADER_SPACER
            }
            if (index < 0) return@apply
            val register = (implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
            replaceInstruction(index, "const/high16 v$register, $TIGHT_SPACER")
        }

        offFlags("adsOff")
        onArticlePageFinished("hideAds")
    }
}
