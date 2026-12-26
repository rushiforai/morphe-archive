package app.morphe.patches.youtube.layout

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val PLAYABLES_BLOCK_HELPER_DESCRIPTOR = "Lapp/patchlab/layout/PlayablesBlockHelper;"

private val PLAYABLES_BLOCK_HELPER_SMALI = """
.class public final Lapp/patchlab/layout/PlayablesBlockHelper;
.super Ljava/lang/Object;


# static fields
.field private static final PLAYABLES_PATTERNS:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    const-string v0, "mini_app_destination"

    const-string v1, "mini_app_shelf"

    const-string v2, "mini_app_card"

    const-string v3, "mini_app_lockup"

    const-string v4, "playables_shelf"

    const-string v5, "playables_lockup"

    filled-new-array/range {v0 .. v5}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/patchlab/layout/PlayablesBlockHelper;->PLAYABLES_PATTERNS:[Ljava/lang/String;

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static isPlayablesLithoComponent(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHidePlayables()Z

    move-result v0

    if-nez v0, :cond_enabled

    return v0

    :cond_enabled
    invoke-static {p0}, Lapp/patchlab/layout/PlayablesBlockHelper;->matches(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_hit

    invoke-static {p1}, Lapp/patchlab/layout/PlayablesBlockHelper;->matchesBuilder(Ljava/lang/StringBuilder;)Z

    move-result p0

    if-nez p0, :cond_hit

    invoke-static {p2}, Lapp/patchlab/layout/PlayablesBlockHelper;->matches(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_miss

    :cond_hit
    const/4 p0, 0x1

    return p0

    :cond_miss
    const/4 p0, 0x0

    return p0
.end method

.method public static shouldHidePlayablesPanel(Ljava/lang/String;)Z
    .locals 2

    const/4 v0, 0x0

    if-eqz p0, :cond_ret

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHidePlayables()Z

    move-result v1

    if-nez v1, :cond_check

    return v0

    :cond_check
    const-string v1, "PAmini_app_play_next_panel"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_hit

    const-string v1, "FEmini_app_destination"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_ret

    :cond_hit
    const/4 v0, 0x1

    :cond_ret
    return v0
.end method

.method private static matches(Ljava/lang/String;)Z
    .locals 5

    const/4 v0, 0x0

    if-eqz p0, :cond_ret

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    const/16 v2, 0xd

    if-ge v1, v2, :cond_scan

    return v0

    :cond_scan
    const-string v1, "mini_app_"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-gez v1, :cond_loop

    const-string v1, "playables_"

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-gez v1, :cond_loop

    return v0

    :cond_loop
    sget-object v1, Lapp/patchlab/layout/PlayablesBlockHelper;->PLAYABLES_PATTERNS:[Ljava/lang/String;

    array-length v2, v1

    move v3, v0

    :goto_0
    if-ge v3, v2, :cond_ret

    aget-object v4, v1, v3

    invoke-virtual {p0, v4}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v4

    if-ltz v4, :cond_next

    const/4 p0, 0x1

    return p0

    :cond_next
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_ret
    return v0
.end method

.method private static matchesBuilder(Ljava/lang/StringBuilder;)Z
    .locals 5

    const/4 v0, 0x0

    if-eqz p0, :cond_ret

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->length()I

    move-result v1

    const/16 v2, 0xd

    if-ge v1, v2, :cond_scan

    return v0

    :cond_scan
    const-string v1, "mini_app_"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-gez v1, :cond_loop

    const-string v1, "playables_"

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v1

    if-gez v1, :cond_loop

    return v0

    :cond_loop
    sget-object v1, Lapp/patchlab/layout/PlayablesBlockHelper;->PLAYABLES_PATTERNS:[Ljava/lang/String;

    array-length v2, v1

    move v3, v0

    :goto_0
    if-ge v3, v2, :cond_ret

    aget-object v4, v1, v3

    invoke-virtual {p0, v4}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v4

    if-ltz v4, :cond_next

    const/4 p0, 0x1

    return p0

    :cond_next
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_ret
    return v0
.end method
""".trimIndent()

internal fun playablesBlockHelperDex(): InputStream =
    assembleSmaliClassesToDex(PLAYABLES_BLOCK_HELPER_SMALI)
