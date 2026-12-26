package app.morphe.patches.youtube.ads

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val ADS_BLOCK_HELPER_DESCRIPTOR = "Lapp/patchlab/ads/AdsBlockHelper;"

private val ADS_BLOCK_HELPER_SMALI = """
.class public final Lapp/patchlab/ads/AdsBlockHelper;
.super Ljava/lang/Object;


# static fields
.field private static final AD_PATTERNS:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 52

    const-string v0, "ads_video_with_context"

    const-string v1, "ads_with_context"

    const-string v2, "carousel_ad"

    const-string v3, "brand_video_"

    const-string v4, "brand_interaction"

    const-string v5, "watch_metadata_app_promo"

    const-string v6, "product_carousel"

    const-string v7, "product_shelf"

    const-string v8, "product_item"

    const-string v9, "featured_product"

    const-string v10, "shopping_"

    const-string v11, "merchandise_"

    const-string v12, "statement_banner"

    const-string v13, "banner_text_icon"

    const-string v14, "paid_content_overlay"

    const-string v15, "offer_module_root"

    const-string v16, "browsy_bar"

    const-string v17, "reel_player_disclosure.e"

    const-string v18, "shorts_disclosures.e"

    const-string v19, "ad_image_layout"

    const-string v20, "video_display_"

    const-string v21, "_button_group_layout"

    const-string v22, "_buttoned_layout"

    const-string v23, "_buttoned_short_"

    const-string v24, "text_search_ad"

    const-string v25, "search_ads_"

    const-string v26, "promoted_"

    const-string v27, "compact_promoted_"

    const-string v28, "sparkles_ad"

    const-string v29, "_ad_badge"

    const-string v30, "sponsored_badge"

    const-string v31, "ad_lockup"

    const-string v32, "ad_card"

    const-string v33, "feed_ad"

    const-string v34, "in_feed_ad"

    const-string v35, "infeed_"

    const-string v36, "below_player_"

    const-string v37, "ad_companion"

    const-string v38, "companion_ad"

    const-string v39, "masthead"

    const-string v40, "EgliaWd5b29kbGU"

    const-string v41, "inline_injection_entrypoint_layout"

    const-string v42, "compact_ypc_offer"

    const-string v43, "premium_upsell"

    const-string v44, "mealbar_promo"

    const-string v45, "_ad_with_"

    const-string v46, "_ad_slot"

    const-string v47, "active_view_display_container"

    const-string v48, "landscape_image_wide_button_layout"

    const-string v49, "full_width_square_image_layout"

    const-string v50, "full_width_portrait_image_layout"

    const-string v51, "full_width_landscape_image_layout"

    filled-new-array/range {v0 .. v51}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/patchlab/ads/AdsBlockHelper;->AD_PATTERNS:[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static isFullscreenInterstitialAd([B)Z
    .locals 8

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v0

    if-nez v0, :cond_ads_fs

    return v0

    :cond_ads_fs
    const/4 v0, 0x0

    if-nez p0, :cond_0

    return v0

    :cond_0
    nop

    const-string v1, "_interstitial"

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v2

    array-length v3, p0

    sub-int/2addr v3, v2

    move v4, v0

    :goto_0
    if-gt v4, v3, :cond_3

    move v5, v0

    :goto_1
    if-ge v5, v2, :cond_1

    add-int v6, v4, v5

    aget-byte v6, p0, v6

    and-int/lit16 v6, v6, 0xff

    invoke-virtual {v1, v5}, Ljava/lang/String;->charAt(I)C

    move-result v7

    if-ne v6, v7, :cond_1

    add-int/lit8 v5, v5, 0x1

    goto :goto_1

    :cond_1
    if-ne v5, v2, :cond_2

    const/4 p0, 0x1

    return p0

    :cond_2
    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    :cond_3
    return v0
.end method

.method private static maybeMatchesAdPattern(Ljava/lang/String;)Z
    .locals 2

    const/4 v0, 0x1

    const-string v1, "ad"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_1

    return v0

    :cond_1
    const-string v1, "pro"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_2

    return v0

    :cond_2
    const-string v1, "but"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_3

    return v0

    :cond_3
    const-string v1, "dis"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_4

    return v0

    :cond_4
    const-string v1, "ful"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_5

    return v0

    :cond_5
    const-string v1, "sho"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_6

    return v0

    :cond_6
    const-string v1, "mer"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_7

    return v0

    :cond_7
    const-string v1, "ban"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_8

    return v0

    :cond_8
    const-string v1, "pai"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_9

    return v0

    :cond_9
    const-string v1, "off"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_10

    return v0

    :cond_10
    const-string v1, "bro"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_11

    return v0

    :cond_11
    const-string v1, "inf"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_12

    return v0

    :cond_12
    const-string v1, "bel"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_13

    return v0

    :cond_13
    const-string v1, "bra"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_14

    return v0

    :cond_14
    const-string v1, "inl"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_15

    return v0

    :cond_15
    const-string v1, "pre"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_16

    return v0

    :cond_16
    const-string v1, "Egl"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_17

    return v0

    :cond_17
    const/4 v0, 0x0

    return v0
.end method

.method private static maybeMatchesAdPatternBuilder(Ljava/lang/StringBuilder;)Z
    .locals 2

    const/4 v0, 0x1

    const-string v1, "ad"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_1

    return v0

    :cond_1
    const-string v1, "pro"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_2

    return v0

    :cond_2
    const-string v1, "but"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_3

    return v0

    :cond_3
    const-string v1, "dis"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_4

    return v0

    :cond_4
    const-string v1, "ful"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_5

    return v0

    :cond_5
    const-string v1, "sho"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_6

    return v0

    :cond_6
    const-string v1, "mer"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_7

    return v0

    :cond_7
    const-string v1, "ban"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_8

    return v0

    :cond_8
    const-string v1, "pai"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_9

    return v0

    :cond_9
    const-string v1, "off"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_10

    return v0

    :cond_10
    const-string v1, "bro"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_11

    return v0

    :cond_11
    const-string v1, "inf"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_12

    return v0

    :cond_12
    const-string v1, "bel"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_13

    return v0

    :cond_13
    const-string v1, "bra"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_14

    return v0

    :cond_14
    const-string v1, "inl"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_15

    return v0

    :cond_15
    const-string v1, "pre"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_16

    return v0

    :cond_16
    const-string v1, "Egl"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-ltz v1, :cond_17

    return v0

    :cond_17
    const/4 v0, 0x0

    return v0
.end method

.method public static isSponsoredLithoComponent(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
    .locals 6

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v0

    if-nez v0, :cond_ads_litho

    return v0

    :cond_ads_litho
    sget-object v0, Lapp/patchlab/ads/AdsBlockHelper;->AD_PATTERNS:[Ljava/lang/String;

    const/4 v1, 0x7

    const/4 v2, 0x0

    const/4 v3, 0x1

    if-eqz p0, :cond_1

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v4

    if-lt v4, v1, :cond_1

    invoke-static {p0}, Lapp/patchlab/ads/AdsBlockHelper;->maybeMatchesAdPattern(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_1

    move v4, v2

    :goto_0
    array-length v5, v0

    if-ge v4, v5, :cond_1

    aget-object v5, v0, v4

    invoke-virtual {p0, v5}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v5

    if-ltz v5, :cond_0

    return v3

    :cond_0
    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    :cond_1
    if-eqz p1, :cond_3

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->length()I

    move-result p0

    if-lt p0, v1, :cond_3

    invoke-static {p1}, Lapp/patchlab/ads/AdsBlockHelper;->maybeMatchesAdPatternBuilder(Ljava/lang/StringBuilder;)Z

    move-result p0

    if-eqz p0, :cond_3

    move p0, v2

    :goto_1
    array-length v4, v0

    if-ge p0, v4, :cond_3

    aget-object v4, v0, p0

    invoke-virtual {p1, v4}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v4

    if-ltz v4, :cond_2

    return v3

    :cond_2
    add-int/lit8 p0, p0, 0x1

    goto :goto_1

    :cond_3
    if-eqz p2, :cond_5

    invoke-virtual {p2}, Ljava/lang/String;->length()I

    move-result p0

    if-lt p0, v1, :cond_5

    invoke-static {p2}, Lapp/patchlab/ads/AdsBlockHelper;->maybeMatchesAdPattern(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_5

    move p0, v2

    :goto_2
    array-length p1, v0

    if-ge p0, p1, :cond_5

    aget-object p1, v0, p0

    invoke-virtual {p2, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result p1

    if-ltz p1, :cond_4

    return v3

    :cond_4
    add-int/lit8 p0, p0, 0x1

    goto :goto_2

    :cond_5
    return v2
.end method

.method public static shouldHideEngagementPanel(Ljava/lang/String;)Z
    .locals 2

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v0

    if-nez v0, :cond_ads_ep

    return v0

    :cond_ads_ep
    const/4 v0, 0x0

    if-nez p0, :cond_0

    return v0

    :cond_0
    const-string v1, "PAproduct"

    invoke-virtual {p0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "PAshopping"

    invoke-virtual {p0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "shopping_panel_for_entry_point"

    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_2

    :cond_1
    const/4 v0, 0x1

    :cond_2
    return v0
.end method

.method public static allowAdsBool(Z)Z
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v0

    if-eqz v0, :cond_allow

    const/4 v0, 0x0

    return v0

    :cond_allow
    return p0
.end method

.method public static filterSlotCount(I)I
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v0

    if-eqz v0, :cond_allow

    const/4 v0, 0x0

    return v0

    :cond_allow
    return p0
.end method
""".trimIndent()

internal fun adsBlockHelperDex(): InputStream =
    assembleSmaliClassesToDex(ADS_BLOCK_HELPER_SMALI)
