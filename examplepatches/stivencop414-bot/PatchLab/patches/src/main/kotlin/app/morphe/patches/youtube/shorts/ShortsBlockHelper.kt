package app.morphe.patches.youtube.shorts

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val SHORTS_BLOCK_HELPER_DESCRIPTOR = "Lapp/patchlab/shorts/ShortsBlockHelper;"

private val SHORTS_BLOCK_HELPER_SMALI = """
.class public final Lapp/patchlab/shorts/ShortsBlockHelper;
.super Ljava/lang/Object;
.source "ShortsBlockHelper.java"


# static fields
.field private static final SHORTS_PATTERNS:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 4
    const-string v0, "shorts_video_cell"

    const-string v1, "reel_shelf"

    const-string v2, "shorts_shelf"

    const-string v3, "shorts_lockup_"

    const-string v4, "reels_channel_pivot"

    filled-new-array {v2, v3, v0, v1, v4}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/patchlab/shorts/ShortsBlockHelper;->SHORTS_PATTERNS:[Ljava/lang/String;

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static isShortsLithoComponent(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideShorts()Z

    move-result v0

    if-nez v0, :cond_enabled

    return v0

    :cond_enabled
    .line 30
    invoke-static {p0}, Lapp/patchlab/shorts/ShortsBlockHelper;->matches(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_15

    invoke-static {p1}, Lapp/patchlab/shorts/ShortsBlockHelper;->matchesBuilder(Ljava/lang/StringBuilder;)Z

    move-result p0

    if-nez p0, :cond_15

    invoke-static {p2}, Lapp/patchlab/shorts/ShortsBlockHelper;->matches(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_13

    goto :goto_15

    :cond_13
    const/4 p0, 0x0

    goto :goto_16

    :cond_15
    :goto_15
    const/4 p0, 0x1

    :goto_16
    return p0
.end method

.method private static matches(Ljava/lang/String;)Z
    .locals 5

    .line 14
    const/4 v0, 0x0

    if-eqz p0, :cond_20

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    const/16 v2, 0xa

    if-ge v1, v2, :cond_c

    goto :goto_20

    .line 15
    :cond_c
    sget-object v1, Lapp/patchlab/shorts/ShortsBlockHelper;->SHORTS_PATTERNS:[Ljava/lang/String;

    array-length v2, v1

    move v3, v0

    :goto_10
    if-ge v3, v2, :cond_1f

    aget-object v4, v1, v3

    .line 16
    invoke-virtual {p0, v4}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v4

    if-ltz v4, :cond_1c

    const/4 p0, 0x1

    return p0

    .line 15
    :cond_1c
    add-int/lit8 v3, v3, 0x1

    goto :goto_10

    .line 18
    :cond_1f
    return v0

    .line 14
    :cond_20
    :goto_20
    return v0
.end method

.method private static matchesBuilder(Ljava/lang/StringBuilder;)Z
    .locals 5

    .line 22
    const/4 v0, 0x0

    if-eqz p0, :cond_20

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->length()I

    move-result v1

    const/16 v2, 0xa

    if-ge v1, v2, :cond_c

    goto :goto_20

    .line 23
    :cond_c
    sget-object v1, Lapp/patchlab/shorts/ShortsBlockHelper;->SHORTS_PATTERNS:[Ljava/lang/String;

    array-length v2, v1

    move v3, v0

    :goto_10
    if-ge v3, v2, :cond_1f

    aget-object v4, v1, v3

    .line 24
    invoke-virtual {p0, v4}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v4

    if-ltz v4, :cond_1c

    const/4 p0, 0x1

    return p0

    .line 23
    :cond_1c
    add-int/lit8 v3, v3, 0x1

    goto :goto_10

    .line 26
    :cond_1f
    return v0

    .line 22
    :cond_20
    :goto_20
    return v0
.end method
""".trimIndent()

internal fun shortsBlockHelperDex(): InputStream =
    assembleSmaliClassesToDex(SHORTS_BLOCK_HELPER_SMALI)
