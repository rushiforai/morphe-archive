package app.morphe.patches.youtube.player

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val PLAYER_ENHANCEMENTS_HELPER_DESCRIPTOR = "Lapp/patchlab/player/PlayerEnhancementsHelper;"

private val PLAYER_ENHANCEMENTS_HELPER_SMALI = """
.class public final Lapp/patchlab/player/PlayerEnhancementsHelper;
.super Ljava/lang/Object;
.source "PlayerEnhancementsHelper.java"


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static filterAutoplayEndscreen(Z)Z
    .locals 1

    .line 14
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isDisableAutoplay()Z

    move-result v0

    if-eqz v0, :cond_7

    const/4 p0, 0x0

    :cond_7
    return p0
.end method

.method public static filterCreatorEndscreen(Z)Z
    .locals 1

    .line 10
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideEndscreen()Z

    move-result v0

    if-eqz v0, :cond_7

    const/4 p0, 0x0

    :cond_7
    return p0
.end method

.method public static filterOverlayState(Ljava/lang/String;I)I
    .locals 2

    if-eqz p0, :ret

    const/4 v0, 0x3

    if-ne p1, v0, :check_endscreen

    goto :ret

    :check_endscreen
    const-string v1, "player_overlay_creator_endscreen"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_watermark

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideEndscreen()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_watermark
    const-string v1, "player_overlay_featured_channel_watermark"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_autonav

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideWatermark()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_autonav
    const-string v1, "player_overlay_player_autonav_endscreen"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_suggested

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isDisableAutoplay()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_suggested
    const-string v1, "player_overlay_suggested_actions"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_info_teaser

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideSuggestedActions()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_info_teaser
    const-string v1, "player_overlay_info_card_teaser"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :do_info_cards

    const-string v1, "player_overlay_player_info_card_drawer"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_reaction_anim

    :do_info_cards
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideInfoCards()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_reaction_anim
    const-string v1, "player_overlay_timed_reaction_animation"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :do_reactions

    const-string v1, "player_overlay_timed_reaction_live"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_seek_edu

    :do_reactions
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideTimedReactions()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_seek_edu
    const-string v1, "player_overlay_player_seek_edu"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :do_player_edu

    const-string v1, "player_overlay_speedmaster_edu"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_paid

    :do_player_edu
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHidePlayerEdu()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_paid
    const-string v1, "player_overlay_paid_content"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :do_paid

    const-string v1, "player_overlay_pip_paid_product_badge"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_comment_teaser

    :do_paid
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHidePaidPromoOverlay()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_comment_teaser
    const-string v1, "player_overlay_comment_teaser"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_product

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideCommentTeaser()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_product
    const-string v1, "player_overlay_product_in_video"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :check_survey

    const-string v1, "remove_ads"

    invoke-static {v1}, Lapp/patchlab/settings/PatchLabPrefs;->isPatchInstalled(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :ret

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :check_survey
    const-string v1, "player_overlay_survey"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :ret

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHidePromos()Z

    move-result v1

    if-eqz v1, :check_survey_ads

    return v0

    :check_survey_ads
    const-string v1, "remove_ads"

    invoke-static {v1}, Lapp/patchlab/settings/PatchLabPrefs;->isPatchInstalled(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :ret

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v1

    if-eqz v1, :ret

    return v0

    :ret
    return p1
.end method
""".trimIndent()

internal fun playerEnhancementsHelperDex(): InputStream =
    assembleSmaliClassesToDex(PLAYER_ENHANCEMENTS_HELPER_SMALI)
