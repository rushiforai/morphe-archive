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

    .line 18
    if-eqz p0, :cond_34

    const/4 v0, 0x3

    if-ne p1, v0, :cond_6

    goto :goto_34

    .line 19
    :cond_6
    const-string v1, "player_overlay_creator_endscreen"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_15

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideEndscreen()Z

    move-result v1

    if-eqz v1, :cond_15

    .line 20
    return v0

    .line 22
    :cond_15
    const-string v1, "player_overlay_featured_channel_watermark"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_24

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideWatermark()Z

    move-result v1

    if-eqz v1, :cond_24

    .line 23
    return v0

    .line 25
    :cond_24
    const-string v1, "player_overlay_player_autonav_endscreen"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_33

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isDisableAutoplay()Z

    move-result p0

    if-eqz p0, :cond_33

    .line 26
    return v0

    .line 28
    :cond_33
    return p1

    .line 18
    :cond_34
    :goto_34
    return p1
.end method
""".trimIndent()

internal fun playerEnhancementsHelperDex(): InputStream =
    assembleSmaliClassesToDex(PLAYER_ENHANCEMENTS_HELPER_SMALI)
