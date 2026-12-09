// patches/src/main/kotlin/app/zaxor/patches/pinterest/ads/PinterestAdsAndFeedPatches.kt
// Kotlin / Morphe Patcher 2.7 / Promoted Pins, Ad Views & Shopping Pin Neutralizer for Pinterest X0R
// Portions derived from SouBryan/pinterest-morphed & SysAdminDoc/HushPinterest (GPL-3.0).

package app.zaxor.patches.pinterest.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.zaxor.patches.shared.isParamIntact
import app.zaxor.patches.pinterest.settings.pinterestSettingsMenuPatch
import app.zaxor.patches.pinterest.shared.PinterestConstants.CATEGORY_ADS
import app.zaxor.patches.pinterest.shared.PinterestConstants.CATEGORY_FEED
import app.zaxor.patches.pinterest.shared.PinterestConstants.COMPATIBILITY_PINTEREST
import app.zaxor.patches.pinterest.shared.PinterestConstants.HOOKS_CLASS
import app.zaxor.patches.pinterest.shared.PinterestFeatureId
import app.zaxor.patches.pinterest.shared.hookPinReturnBool
import app.zaxor.patches.pinterest.shared.hookPinReturnBoxedBool
import app.zaxor.patches.pinterest.shared.hookPinReturnObj
import app.zaxor.patches.pinterest.shared.markPinterestFeatureApplied
import app.zaxor.patches.pinterest.shared.matchesSerializedGetter
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private val AD_INDICATOR_JSON_NAMES = setOf(
    "is_promoted", "is_promoted_pin", "is_promoted_carousel_pin", "is_promoted_video",
    "is_downstream_promotion", "is_sponsored", "is_sponsored_content", "is_third_party_ad",
    "is_native", "is_native_content", "is_eligible_for_in_content_ads",
    "is_ad_closeup_rp", "is_ad_closeup_ui", "is_ads_only", "is_ads_only_profile",
    "promoted_is_auto_assembled", "promoted_is_catalog_carousel_ad", "promoted_is_congruency_enabled",
    "promoted_is_lead_ad", "promoted_is_max_video", "promoted_is_opaque_onetap_enabled",
    "promoted_is_personalized", "promoted_is_quiz", "promoted_is_showcase",
)

private val SHOPPING_JSON_NAMES = setOf(
    "is_shopping_pin", "is_shoppable", "is_product_pin", "is_shopping_ad",
    "is_buyable_pin", "is_buyable", "buyable_product", "shopping_flags", "product_metadata",
)

private val AD_VIEW_CLASSES = listOf(
    "Lcom/pinterest/featurelibrary/textads/TextAdView;",
    "Lcom/pinterest/activity/pin/view/modules/LegacyPromotedCloseupActionButtonModule;",
    "Lcom/pinterest/feature/board/detail/header/view/lego/BoardSponsoredCuratorView;",
    "Lcom/pinterest/feature/pin/closeup/view/PromotedPinCloseupFloatingActionBarModule;",
)

// 1. Hide Promoted Pins (Zero-R8 Gson @SerializedName neutralizer)
@Suppress("unused")
val pinterestHidePromotedPinsPatch = patch(
    name = "Hide promoted pins",
    description = "Live-toggleable zero-R8 Gson @SerializedName neutralizer for promoted pins, shopping-carousel ads, native ads, and ad_data payloads (GPL-3.0 credit: SouBryan/pinterest-morphed).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_ADS)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.HIDE_PROMOTED_PINS)
        var patched = 0

        Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { method, classDef ->
                val insns = method.implementation?.instructions?.toList()
                insns?.size == 2 && insns[0].opcode == Opcode.IGET_BOOLEAN && insns[1].opcode == Opcode.RETURN &&
                    classDef.matchesSerializedGetter(insns, "Z", AD_INDICATOR_JSON_NAMES)
            },
        ).matchAllOrNull()?.forEach { match ->
            if (hookPinReturnBool(match.method, "filterPromotedBool")) patched++
        }

        Fingerprint(
            returnType = "Ljava/lang/Boolean;",
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { method, classDef ->
                val insns = method.implementation?.instructions?.toList()
                insns?.size == 2 && insns[0].opcode == Opcode.IGET_OBJECT && insns[1].opcode == Opcode.RETURN_OBJECT &&
                    classDef.matchesSerializedGetter(insns, "Ljava/lang/Boolean;", AD_INDICATOR_JSON_NAMES)
            },
        ).matchAllOrNull()?.forEach { match ->
            if (hookPinReturnBoxedBool(match.method, "filterPromotedBoxedBool")) patched++
        }

        Fingerprint(
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { method, classDef ->
                val rt = method.returnType
                val insns = method.implementation?.instructions?.toList()
                rt.startsWith("L") && rt.endsWith(";") &&
                    insns?.size == 2 && insns[0].opcode == Opcode.IGET_OBJECT && insns[1].opcode == Opcode.RETURN_OBJECT &&
                    classDef.matchesSerializedGetter(insns, rt, setOf("ad_data"))
            },
        ).matchAllOrNull()?.forEach { match ->
            if (hookPinReturnObj(match.method, "filterAdDataObj")) patched++
        }

        if (patched == 0) {
            throw PatchException("Pinterest: Could not locate @SerializedName promoted-pin getters.")
        }
    }
}

// 2. Hide Ad Views (Collapse ad-specific view classes to View.GONE)
@Suppress("unused")
val pinterestHideAdViewsPatch = patch(
    name = "Hide ad views",
    description = "Live-toggleably collapses Pinterest's ad-specific views (TextAdView, promoted closeup bars, board sponsor headers) to View.GONE on construction (GPL-3.0 credit: SouBryan/pinterest-morphed).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_ADS)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.HIDE_AD_VIEWS)
        var patched = 0
        for (cls in AD_VIEW_CLASSES) {
            val m = Fingerprint(
                definingClass = cls,
                name = "<init>",
                returnType = "V",
                parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            ).methodOrNull ?: continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            if (!m.isParamIntact(0)) continue
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (retIdx < 0) continue
            m.addInstructions(
                retIdx,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->collapseAdViewIfEnabled(Landroid/view/View;)V",
            )
            patched++
        }
        if (patched == 0) {
            throw PatchException("Pinterest: Could not locate ad-view constructors.")
        }
    }
}

// 3. Hide Shopping & Product Pins (Zero-R8 Gson @SerializedName neutralizer)
@Suppress("unused")
val pinterestHideShoppingPinsPatch = patch(
    name = "Hide shopping & product pins",
    description = "Live-toggleable zero-R8 neutralizer for shopping, buyable, and product pin flags across Pinterest feeds (GPL-3.0 credit: SysAdminDoc/HushPinterest).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_FEED)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.HIDE_SHOPPING_PINS)
        var patched = 0

        Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { method, classDef ->
                val insns = method.implementation?.instructions?.toList()
                insns?.size == 2 && insns[0].opcode == Opcode.IGET_BOOLEAN && insns[1].opcode == Opcode.RETURN &&
                    classDef.matchesSerializedGetter(insns, "Z", SHOPPING_JSON_NAMES)
            },
        ).matchAllOrNull()?.forEach { match ->
            if (hookPinReturnBool(match.method, "filterShoppingBool")) patched++
        }

        Fingerprint(
            returnType = "Ljava/lang/Boolean;",
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { method, classDef ->
                val insns = method.implementation?.instructions?.toList()
                insns?.size == 2 && insns[0].opcode == Opcode.IGET_OBJECT && insns[1].opcode == Opcode.RETURN_OBJECT &&
                    classDef.matchesSerializedGetter(insns, "Ljava/lang/Boolean;", SHOPPING_JSON_NAMES)
            },
        ).matchAllOrNull()?.forEach { match ->
            if (hookPinReturnBoxedBool(match.method, "filterShoppingBoxedBool")) patched++
        }

        Fingerprint(
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { method, classDef ->
                val rt = method.returnType
                val insns = method.implementation?.instructions?.toList()
                rt.startsWith("L") && rt.endsWith(";") && rt != "Ljava/lang/Boolean;" &&
                    insns?.size == 2 && insns[0].opcode == Opcode.IGET_OBJECT && insns[1].opcode == Opcode.RETURN_OBJECT &&
                    classDef.matchesSerializedGetter(insns, rt, SHOPPING_JSON_NAMES)
            },
        ).matchAllOrNull()?.forEach { match ->
            if (hookPinReturnObj(match.method, "filterShoppingObj")) patched++
        }

        if (patched == 0) {
            throw PatchException("Pinterest: Could not locate @SerializedName shopping-pin getters.")
        }
    }
}
