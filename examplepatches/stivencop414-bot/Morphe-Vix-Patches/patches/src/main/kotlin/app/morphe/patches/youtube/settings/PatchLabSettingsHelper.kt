package app.morphe.patches.youtube.settings

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val PATCHLAB_PREFS_DESCRIPTOR = "Lapp/patchlab/settings/PatchLabPrefs;"
internal const val PATCHLAB_MENU_DESCRIPTOR = "Lapp/patchlab/settings/PatchLabMenu;"

private val PATCHLAB_PREFS_SMALI = """
.class public final Lapp/patchlab/settings/PatchLabPrefs;
.super Ljava/lang/Object;
.source "PatchLabPrefs.java"


# static fields
.field private static volatile appContext:Landroid/content/Context;

# The custom Litho filters, one text a line, read from the preferences once.
.field private static volatile customFilters:[Ljava/lang/String;

# Spanish text -> English, built on first use.
.field private static volatile englishText:Ljava/util/HashMap;

.field private static volatile prefs:Landroid/content/SharedPreferences;


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static ensurePrefs()Landroid/content/SharedPreferences;
    .locals 5

    .line 25
    sget-object v0, Lapp/patchlab/settings/PatchLabPrefs;->prefs:Landroid/content/SharedPreferences;

    .line 26
    if-eqz v0, :cond_5

    return-object v0

    .line 28
    :cond_5
    const/4 v0, 0x0

    :try_start_6
    const-string v1, "android.app.ActivityThread"

    invoke-static {v1}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v1

    .line 29
    const-string v2, "currentApplication"

    const/4 v3, 0x0

    new-array v4, v3, [Ljava/lang/Class;

    invoke-virtual {v1, v2, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v1

    new-array v2, v3, [Ljava/lang/Object;

    invoke-virtual {v1, v0, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/Application;

    .line 30
    if-eqz v1, :cond_26

    .line 31
    invoke-static {v1}, Lapp/patchlab/settings/PatchLabPrefs;->init(Landroid/content/Context;)V

    .line 32
    sget-object v0, Lapp/patchlab/settings/PatchLabPrefs;->prefs:Landroid/content/SharedPreferences;

    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_25

    return-object v0

    .line 34
    :catchall_25
    move-exception v1

    :cond_26
    nop

    .line 35
    return-object v0
.end method

.method public static init(Landroid/content/Context;)V
    .locals 2

    .line 15
    if-nez p0, :cond_3

    return-void

    .line 16
    :cond_3
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object v0

    .line 17
    if-nez v0, :cond_a

    goto :goto_b

    :cond_a
    move-object p0, v0

    .line 18
    :goto_b
    sput-object p0, Lapp/patchlab/settings/PatchLabPrefs;->appContext:Landroid/content/Context;

    .line 19
    sget-object v0, Lapp/patchlab/settings/PatchLabPrefs;->prefs:Landroid/content/SharedPreferences;

    if-nez v0, :cond_1a

    .line 20
    const-string v0, "patchlab_prefs"

    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    sput-object p0, Lapp/patchlab/settings/PatchLabPrefs;->prefs:Landroid/content/SharedPreferences;

    .line 22
    :cond_1a
    return-void
.end method

.method public static isBlockAds()Z
    .locals 2

    .line 50
    const-string v0, "block_ads"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isBypassRedirect()Z
    .locals 2

    .line 69
    const-string v0, "bypass_redirect"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isCleanShareLinks()Z
    .locals 2

    .line 57
    const-string v0, "clean_share_links"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isDisableAutoplay()Z
    .locals 2

    .line 68
    const-string v0, "disable_autoplay"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isEnabled(Ljava/lang/String;Z)Z
    .locals 1

    .line 39
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    .line 40
    if-eqz v0, :cond_a

    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1

    :cond_a
    return p1
.end method

.method public static isHideCast()Z
    .locals 2

    .line 54
    const-string v0, "hide_cast"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideCinematic()Z
    .locals 2

    .line 55
    const-string v0, "hide_cinematic"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideCreateButton()Z
    .locals 2

    .line 64
    const-string v0, "hide_create_button"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideEndscreen()Z
    .locals 2

    .line 66
    const-string v0, "hide_endscreen"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideLiveChat()Z
    .locals 2

    .line 53
    const-string v0, "hide_live_chat"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHidePromos()Z
    .locals 2

    .line 52
    const-string v0, "hide_promos"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideShorts()Z
    .locals 2

    .line 51
    const-string v0, "hide_shorts"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideShortsTab()Z
    .locals 2

    .line 63
    const-string v0, "hide_shorts_tab"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isHideWatermark()Z
    .locals 2

    .line 67
    const-string v0, "hide_watermark"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isLoopVideo()Z
    .locals 2

    .line 65
    const-string v0, "loop_video"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isPremiumHeaderLogo()Z
    .locals 2

    .line 59
    const-string v0, "premium_header_logo"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static isSpoofStreams()Z
    .locals 2

    .line 56
    const-string v0, "spoof_streams"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public static maybeForcePremiumLogo(Z)Z
    .locals 2

    .line 61
    const-string v0, "premium_header_logo"

    const/4 v1, 0x1

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result v0

    if-eqz v0, :cond_a

    move p0, v1

    :cond_a
    return p0
.end method

.method public static setEnabled(Ljava/lang/String;Z)V
    .locals 1

    .line 44
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    .line 45
    if-eqz v0, :cond_11

    .line 46
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${"$"}Editor;

    move-result-object v0

    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences${"$"}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${"$"}Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences${"$"}Editor;->apply()V

    .line 48
    :cond_11
    return-void
.end method

.method public static visBlockAds(I)I
    .locals 1

    .line 71
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isBlockAds()Z

    move-result v0

    if-eqz v0, :cond_8

    const/16 p0, 0x8

    :cond_8
    return p0
.end method

.method public static visHideCast(I)I
    .locals 1

    .line 72
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideCast()Z

    move-result v0

    if-eqz v0, :cond_8

    const/16 p0, 0x8

    :cond_8
    return p0
.end method

.method public static visHideCinematic(I)I
    .locals 1

    .line 73
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideCinematic()Z

    move-result v0

    if-eqz v0, :cond_8

    const/16 p0, 0x8

    :cond_8
    return p0
.end method

.method public static visHideLiveChat(I)I
    .locals 1

    .line 74
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideLiveChat()Z

    move-result v0

    if-eqz v0, :cond_8

    const/16 p0, 0x8

    :cond_8
    return p0
.end method

.method public static visHidePromos(I)I
    .locals 1

    .line 75
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHidePromos()Z

    move-result v0

    if-eqz v0, :cond_8

    const/16 p0, 0x8

    :cond_8
    return p0
.end method

.method public static visHideShorts(I)I
    .locals 1

    .line 76
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideShorts()Z

    move-result v0

    if-eqz v0, :cond_8

    const/16 p0, 0x8

    :cond_8
    return p0
.end method

.method public static getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    if-eqz v0, :no_prefs

    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    :no_prefs
    return-object p1
.end method

.method public static setString(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    if-eqz v0, :no_prefs

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${"$"}Editor;

    move-result-object v0

    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences${"$"}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${"$"}Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences${"$"}Editor;->apply()V

    :no_prefs
    return-void
.end method

.method public static getInt(Ljava/lang/String;I)I
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    if-eqz v0, :no_prefs

    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p1

    :no_prefs
    return p1
.end method

.method public static setInt(Ljava/lang/String;I)V
    .locals 1

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    if-eqz v0, :no_prefs

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${"$"}Editor;

    move-result-object v0

    invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences${"$"}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${"$"}Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences${"$"}Editor;->apply()V

    :no_prefs
    return-void
.end method

# The client the stream spoofing tries first: 0 automatic, 1 VisionOS, 2 Android Creator, 3 Android VR, 4 iOS.
.method public static getSpoofClient()I
    .locals 2

    const-string v0, "spoof_client"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public static spoofClientLabel(I)Ljava/lang/String;
    .locals 1

    packed-switch p0, :client_labels

    const-string v0, "Autom\u00e1tico"

    invoke-static {v0}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    return-object v0

    :label_visionos
    const-string v0, "VisionOS"

    return-object v0

    :label_creator
    const-string v0, "Android Creator"

    return-object v0

    :label_vr
    const-string v0, "Android VR"

    return-object v0

    :label_ios
    const-string v0, "iOS"

    return-object v0

    :client_labels
    .packed-switch 0x1
        :label_visionos
        :label_creator
        :label_vr
        :label_ios
    .end packed-switch
.end method

# The non-empty trimmed lines of the text.
.method private static parseFilters(Ljava/lang/String;)[Ljava/lang/String;
    .locals 6

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    if-eqz p0, :filters_parsed

    const-string v1, "\n"

    invoke-virtual {p0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v1

    array-length v2, v1

    const/4 v3, 0x0

    :next_line
    if-ge v3, v2, :filters_parsed

    aget-object v4, v1, v3

    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    move-result v5

    if-nez v5, :skip_line

    invoke-virtual {v0, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :skip_line
    add-int/lit8 v3, v3, 0x1

    goto :next_line

    :filters_parsed
    const/4 v1, 0x0

    new-array v1, v1, [Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    move-result-object v0

    check-cast v0, [Ljava/lang/String;

    return-object v0
.end method

.method private static getCustomFilters()[Ljava/lang/String;
    .locals 2

    sget-object v0, Lapp/patchlab/settings/PatchLabPrefs;->customFilters:[Ljava/lang/String;

    if-nez v0, :filters_loaded

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->ensurePrefs()Landroid/content/SharedPreferences;

    move-result-object v0

    if-nez v0, :load_filters

    # Not readable yet: try again on the next call.
    const/4 v0, 0x0

    new-array v0, v0, [Ljava/lang/String;

    return-object v0

    :load_filters
    const-string v0, "custom_filters"

    const-string v1, ""

    invoke-static {v0, v1}, Lapp/patchlab/settings/PatchLabPrefs;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lapp/patchlab/settings/PatchLabPrefs;->parseFilters(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/patchlab/settings/PatchLabPrefs;->customFilters:[Ljava/lang/String;

    :filters_loaded
    return-object v0
.end method

.method public static setCustomFilters(Ljava/lang/String;)V
    .locals 1

    const-string v0, "custom_filters"

    invoke-static {v0, p0}, Lapp/patchlab/settings/PatchLabPrefs;->setString(Ljava/lang/String;Ljava/lang/String;)V

    invoke-static {p0}, Lapp/patchlab/settings/PatchLabPrefs;->parseFilters(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/patchlab/settings/PatchLabPrefs;->customFilters:[Ljava/lang/String;

    return-void
.end method

# Litho filter predicate: whether the identifier or the path of a component contains a custom filter text.
.method public static matchesCustomFilter(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
    .locals 5

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->getCustomFilters()[Ljava/lang/String;

    move-result-object v0

    array-length v1, v0

    if-eqz v1, :no_match

    const/4 v2, 0x0

    :next_filter
    if-ge v2, v1, :no_match

    aget-object v3, v0, v2

    if-eqz p0, :check_path

    invoke-virtual {p0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :match

    :check_path
    if-eqz p1, :skip_filter

    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->indexOf(Ljava/lang/String;)I

    move-result v4

    if-ltz v4, :skip_filter

    :match
    const/4 v0, 0x1

    return v0

    :skip_filter
    add-int/lit8 v2, v2, 0x1

    goto :next_filter

    :no_match
    const/4 v0, 0x0

    return v0
.end method

# The English text of a Spanish text when the device language is not Spanish, otherwise the text.
.method public static tr(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    if-eqz p0, :keep_text

    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    move-result-object v0

    const-string v1, "es"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :keep_text

    sget-object v0, Lapp/patchlab/settings/PatchLabPrefs;->englishText:Ljava/util/HashMap;

    if-nez v0, :look_up

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->buildEnglishText()Ljava/util/HashMap;

    move-result-object v0

    sput-object v0, Lapp/patchlab/settings/PatchLabPrefs;->englishText:Ljava/util/HashMap;

    :look_up
    invoke-virtual {v0, p0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    if-eqz v0, :keep_text

    return-object v0

    :keep_text
    return-object p0
.end method

.method private static buildEnglishText()Ljava/util/HashMap;
    .locals 3

    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    const-string v1, "Apariencia y navegaci\u00f3n"

    const-string v2, "Appearance and navigation"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Reproductor"

    const-string v2, "Player"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Anuncios, interfaz y privacidad"

    const-string v2, "Ads, interface and privacy"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Logo YouTube Premium"

    const-string v2, "YouTube Premium logo"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Muestra el logo de YouTube Premium en la barra superior"

    const-string v2, "Shows the YouTube Premium logo in the top bar"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar pesta\u00f1a Shorts"

    const-string v2, "Hide Shorts tab"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta el acceso a Shorts en la barra inferior"

    const-string v2, "Hides the Shorts button in the bottom bar"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar bot\u00f3n Crear (+)"

    const-string v2, "Hide Create (+) button"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta el bot\u00f3n \'+\' central en la barra inferior"

    const-string v2, "Hides the center \'+\' button in the bottom bar"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar Shorts en el feed"

    const-string v2, "Hide Shorts in the feed"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta estantes de Shorts y botones en listas"

    const-string v2, "Hides Shorts shelves and buttons in lists"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar fondo cinem\u00e1tico"

    const-string v2, "Hide ambient mode"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta el desenfoque ambiental detr\u00e1s del reproductor"

    const-string v2, "Hides the ambient glow behind the player"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Repetir v\u00eddeo en bucle"

    const-string v2, "Loop video"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Reinicia autom\u00e1ticamente el v\u00eddeo al llegar al final"

    const-string v2, "Restarts the video when it ends"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar tarjetas finales"

    const-string v2, "Hide end screen cards"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta v\u00eddeos sugeridos y canales al terminar"

    const-string v2, "Hides suggested videos and channels at the end"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar marca de agua"

    const-string v2, "Hide watermark"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta el logo flotante del canal en el reproductor"

    const-string v2, "Hides the channel watermark in the player"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Desactivar reproducci\u00f3n autom\u00e1tica"

    const-string v2, "Disable autoplay"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Evita la cuenta regresiva hacia el siguiente v\u00eddeo"

    const-string v2, "Stops the countdown to the next video"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Spoof de transmisi\u00f3n"

    const-string v2, "Spoof video streams"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Usa clientes alternativos para evitar cortes y errores de stream"

    const-string v2, "Uses other clients to avoid playback stops and stream errors"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Cliente preferido"

    const-string v2, "Preferred client"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Autom\u00e1tico"

    const-string v2, "Automatic"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Saltar patrocinadores"

    const-string v2, "Skip sponsors"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Omite autom\u00e1ticamente segmentos patrocinados en v\u00eddeos"

    const-string v2, "Skips sponsored segments in videos"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Saltar autopromoci\u00f3n"

    const-string v2, "Skip self-promotion"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Omite promociones de productos o redes propias"

    const-string v2, "Skips promotion of the creator\'s own products or channels"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Recordatorios de interacci\u00f3n"

    const-string v2, "Interaction reminders"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Omite avisos de \'suscr\u00edbete\', like o campanita"

    const-string v2, "Skips reminders to subscribe, like or turn on notifications"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Saltar intros, outros y relleno"

    const-string v2, "Skip intros, outros and filler"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Omite intros, cr\u00e9ditos finales, avances y tangentes"

    const-string v2, "Skips intros, end credits, previews and tangents"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Saltar secci\u00f3n no musical"

    const-string v2, "Skip non-music sections"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Omite partes habladas o silencios en v\u00eddeos musicales"

    const-string v2, "Skips talking and silence in music videos"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Mostrar aviso al saltar"

    const-string v2, "Show a message when skipping"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Muestra qu\u00e9 categor\u00eda omiti\u00f3 SponsorBlock"

    const-string v2, "Shows which category SponsorBlock skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Bloquear anuncios"

    const-string v2, "Block ads"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta anuncios en v\u00eddeo, feed, compras y banners"

    const-string v2, "Hides ads in videos, the feed, shopping and banners"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar promos y encuestas"

    const-string v2, "Hide promos and surveys"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta banners de Premium, tutoriales y encuestas"

    const-string v2, "Hides Premium banners, tutorials and surveys"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar chat en vivo"

    const-string v2, "Hide live chat"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta la lista y avisos del chat en directos"

    const-string v2, "Hides the chat and its messages in live streams"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Ocultar bot\u00f3n de Cast"

    const-string v2, "Hide Cast button"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta el bot\u00f3n de enviar a TV o Chromecast"

    const-string v2, "Hides the button to cast to a TV or Chromecast"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Limpiar enlaces al compartir"

    const-string v2, "Clean shared links"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Quita par\u00e1metros de rastreo (si, pp, feature, utm_*) al compartir"

    const-string v2, "Removes tracking parameters (si, pp, feature, utm_*) from shared links"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Saltar aviso youtube.com/redirect"

    const-string v2, "Skip the youtube.com/redirect page"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Abre enlaces externos directamente sin pantalla intermedia"

    const-string v2, "Opens external links directly, without the warning page"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Filtros personalizados"

    const-string v2, "Custom filters"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta componentes cuya ruta contiene un texto que elijas"

    const-string v2, "Hides components whose path contains a text you choose"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Oculta los componentes cuya ruta contiene alguno de estos textos, uno por l\u00ednea. Aplica al recargar."

    const-string v2, "Hides the components whose path contains one of these texts, one per line. Applies after a reload."

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Un texto por l\u00ednea, p. ej. chip_bar"

    const-string v2, "One text per line, for example chip_bar"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Guardar"

    const-string v2, "Save"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Cancelar"

    const-string v2, "Cancel"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Cerrar"

    const-string v2, "Close"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock, bucle, anuncios y enlaces aplican al instante. Logo, barra inferior, chat o Cast aplican al reiniciar o recargar."

    const-string v2, "SponsorBlock, loop, ads and links apply at once. Logo, bottom bar, chat and Cast apply after a restart or reload."

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: segmento omitido"

    const-string v2, "SponsorBlock: segment skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: relleno omitido"

    const-string v2, "SponsorBlock: filler skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: secci\u00f3n no musical omitida"

    const-string v2, "SponsorBlock: non-music section skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: avance omitido"

    const-string v2, "SponsorBlock: preview skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: outro omitida"

    const-string v2, "SponsorBlock: outro skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: intro omitida"

    const-string v2, "SponsorBlock: intro skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: recordatorio omitido"

    const-string v2, "SponsorBlock: reminder skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: autopromoci\u00f3n omitida"

    const-string v2, "SponsorBlock: self-promotion skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "SponsorBlock: patrocinador omitido"

    const-string v2, "SponsorBlock: sponsor skipped"

    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-object v0
.end method
""".trimIndent()

private val PATCHLAB_MENU_SMALI = """
.class public final Lapp/patchlab/settings/PatchLabMenu;
.super Ljava/lang/Object;
.source "PatchLabMenu.java"

# interfaces
.implements Landroid/widget/CompoundButton${"$"}OnCheckedChangeListener;

.implements Landroid/view/View${"$"}OnClickListener;


# static fields
.field private static final INSTANCE:Lapp/patchlab/settings/PatchLabMenu;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 16
    new-instance v0, Lapp/patchlab/settings/PatchLabMenu;

    invoke-direct {v0}, Lapp/patchlab/settings/PatchLabMenu;-><init>()V

    sput-object v0, Lapp/patchlab/settings/PatchLabMenu;->INSTANCE:Lapp/patchlab/settings/PatchLabMenu;

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static addHeader(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Z)V
    .locals 2

    invoke-static/range {p2 .. p2}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    .line 34
    new-instance v0, Landroid/widget/TextView;

    invoke-direct {v0, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 35
    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 36
    const/high16 p2, 0x41500000

    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setTextSize(F)V

    .line 37
    const/4 p2, 0x0

    const/4 v1, 0x1

    invoke-virtual {v0, p2, v1}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    .line 38
    if-eqz p3, :cond_17

    const-string p2, "#3EA6FF"

    goto :goto_19

    :cond_17
    const-string p2, "#065FD4"

    :goto_19
    invoke-static {p2}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    move-result p2

    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setTextColor(I)V

    .line 39
    const/16 p2, 0xe

    invoke-static {p0, p2}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result p2

    const/4 p3, 0x4

    invoke-static {p0, p3}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result p0

    const/4 p3, 0x0

    invoke-virtual {v0, p3, p2, p3, p0}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 40
    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 41
    return-void
.end method

.method private static addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V
    .locals 6

    invoke-static/range {p3 .. p3}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p3

    invoke-static/range {p4 .. p4}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p4

    .line 51
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 52
    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 53
    const/16 v2, 0x10

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 54
    const/16 v2, 0x8

    invoke-static {p0, v2}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v2

    .line 55
    invoke-virtual {v0, v1, v2, v1, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 57
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 58
    const/4 v3, 0x1

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 59
    new-instance v3, Landroid/widget/LinearLayout${"$"}LayoutParams;

    const/4 v4, -0x2

    const/high16 v5, 0x3f800000

    invoke-direct {v3, v1, v4, v5}, Landroid/widget/LinearLayout${"$"}LayoutParams;-><init>(IIF)V

    .line 61
    const/16 v1, 0xc

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v1

    iput v1, v3, Landroid/widget/LinearLayout${"$"}LayoutParams;->rightMargin:I

    .line 62
    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup${"$"}LayoutParams;)V

    .line 64
    new-instance v1, Landroid/widget/TextView;

    invoke-direct {v1, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 65
    invoke-virtual {v1, p3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 66
    const/high16 p3, 0x41700000

    invoke-virtual {v1, p3}, Landroid/widget/TextView;->setTextSize(F)V

    .line 67
    if-eqz p6, :cond_45

    const-string p3, "#F1F1F1"

    goto :goto_47

    :cond_45
    const-string p3, "#0F0F0F"

    :goto_47
    invoke-static {p3}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    move-result p3

    invoke-virtual {v1, p3}, Landroid/widget/TextView;->setTextColor(I)V

    .line 68
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 70
    new-instance p3, Landroid/widget/TextView;

    invoke-direct {p3, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 71
    invoke-virtual {p3, p4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 72
    const/high16 p4, 0x41400000

    invoke-virtual {p3, p4}, Landroid/widget/TextView;->setTextSize(F)V

    .line 73
    if-eqz p6, :cond_63

    const-string p4, "#AAAAAA"

    goto :goto_65

    :cond_63
    const-string p4, "#606060"

    :goto_65
    invoke-static {p4}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    move-result p4

    invoke-virtual {p3, p4}, Landroid/widget/TextView;->setTextColor(I)V

    .line 74
    invoke-virtual {v2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 76
    new-instance p3, Landroid/widget/Switch;

    invoke-direct {p3, p0}, Landroid/widget/Switch;-><init>(Landroid/content/Context;)V

    .line 77
    invoke-static {p2, p5}, Lapp/patchlab/settings/PatchLabPrefs;->isEnabled(Ljava/lang/String;Z)Z

    move-result p0

    invoke-virtual {p3, p0}, Landroid/widget/Switch;->setChecked(Z)V

    .line 78
    invoke-virtual {p3, p2}, Landroid/widget/Switch;->setTag(Ljava/lang/Object;)V

    .line 79
    sget-object p0, Lapp/patchlab/settings/PatchLabMenu;->INSTANCE:Lapp/patchlab/settings/PatchLabMenu;

    invoke-virtual {p3, p0}, Landroid/widget/Switch;->setOnCheckedChangeListener(Landroid/widget/CompoundButton${"$"}OnCheckedChangeListener;)V

    .line 81
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 82
    invoke-virtual {v0, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 83
    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 84
    return-void
.end method

.method private static dp(Landroid/content/Context;I)I
    .locals 0

    .line 29
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p0

    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object p0

    iget p0, p0, Landroid/util/DisplayMetrics;->density:F

    .line 30
    int-to-float p1, p1

    mul-float/2addr p1, p0

    const/high16 p0, 0x3f000000    # 0.5f

    add-float/2addr p1, p0

    float-to-int p0, p1

    return p0
.end method

.method public static show(Landroid/content/Context;)V
    .locals 12

    .line 87
    if-nez p0, :cond_3

    return-void

    .line 88
    :cond_3
    invoke-static {p0}, Lapp/patchlab/settings/PatchLabPrefs;->init(Landroid/content/Context;)V

    .line 89
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v0

    iget v0, v0, Landroid/content/res/Configuration;->uiMode:I

    and-int/lit8 v0, v0, 0x30

    const/16 v1, 0x20

    const/4 v2, 0x1

    const/4 v3, 0x0

    if-ne v0, v1, :cond_1a

    move v0, v2

    goto :goto_1b

    :cond_1a
    move v0, v3

    .line 92
    :goto_1b
    new-instance v1, Landroid/widget/ScrollView;

    invoke-direct {v1, p0}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 93
    new-instance v11, Landroid/widget/LinearLayout;

    invoke-direct {v11, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 94
    invoke-virtual {v11, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 95
    const/16 v2, 0x14

    invoke-static {p0, v2}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v2

    .line 96
    const/16 v4, 0x8

    invoke-static {p0, v4}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v4

    .line 97
    invoke-virtual {v11, v2, v4, v2, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 99
    const-string v2, "Apariencia y navegaci\u00f3n"

    invoke-static {p0, v11, v2, v0}, Lapp/patchlab/settings/PatchLabMenu;->addHeader(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Z)V

    .line 100
    const-string v6, "premium_header_logo"

    const-string v7, "Logo YouTube Premium"

    const-string v8, "Muestra el logo de YouTube Premium en la barra superior"

    const/4 v9, 0x1

    move-object v4, p0

    move-object v5, v11

    move v10, v0

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    const-string v6, "custom_filters"

    const-string v7, "Filtros personalizados"

    const-string v8, "Oculta componentes cuya ruta contiene un texto que elijas"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addAction(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    # Tapping the row moves to the next client. Its summary is the current one.
    const-string v6, "spoof_client"

    const-string v7, "Cliente preferido"

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->getSpoofClient()I

    move-result v8

    invoke-static {v8}, Lapp/patchlab/settings/PatchLabPrefs;->spoofClientLabel(I)Ljava/lang/String;

    move-result-object v8

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addAction(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 102
    const-string v6, "hide_shorts_tab"

    const-string v7, "Ocultar pesta\u00f1a Shorts"

    const-string v8, "Oculta el acceso a Shorts en la barra inferior"

    const/4 v9, 0x0

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 104
    const-string v6, "hide_create_button"

    const-string v7, "Ocultar bot\u00f3n Crear (+)"

    const-string v8, "Oculta el bot\u00f3n \'+\' central en la barra inferior"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 106
    const-string v6, "hide_shorts"

    const-string v7, "Ocultar Shorts en el feed"

    const-string v8, "Oculta estantes de Shorts y botones en listas"

    const/4 v9, 0x1

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 108
    const-string v6, "hide_cinematic"

    const-string v7, "Ocultar fondo cinem\u00e1tico"

    const-string v8, "Oculta el desenfoque ambiental detr\u00e1s del reproductor"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 111
    const-string v2, "Reproductor"

    invoke-static {p0, v11, v2, v0}, Lapp/patchlab/settings/PatchLabMenu;->addHeader(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Z)V

    .line 112
    const-string v6, "loop_video"

    const-string v7, "Repetir v\u00eddeo en bucle"

    const-string v8, "Reinicia autom\u00e1ticamente el v\u00eddeo al llegar al final"

    const/4 v9, 0x0

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 114
    const-string v6, "hide_endscreen"

    const-string v7, "Ocultar tarjetas finales"

    const-string v8, "Oculta v\u00eddeos sugeridos y canales al terminar"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 116
    const-string v6, "hide_watermark"

    const-string v7, "Ocultar marca de agua"

    const-string v8, "Oculta el logo flotante del canal en el reproductor"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 118
    const-string v6, "disable_autoplay"

    const-string v7, "Desactivar reproducci\u00f3n autom\u00e1tica"

    const-string v8, "Evita la cuenta regresiva hacia el siguiente v\u00eddeo"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 120
    const-string v6, "spoof_streams"

    const-string v7, "Spoof de transmisi\u00f3n"

    const-string v8, "Usa clientes alternativos para evitar cortes y errores de stream"

    const/4 v9, 0x1

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 123
    const-string v2, "SponsorBlock"

    invoke-static {p0, v11, v2, v0}, Lapp/patchlab/settings/PatchLabMenu;->addHeader(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Z)V

    .line 124
    const-string v6, "sb_enabled"

    const-string v7, "Saltar patrocinadores"

    const-string v8, "Omite autom\u00e1ticamente segmentos patrocinados en v\u00eddeos"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 126
    const-string v6, "sb_selfpromo"

    const-string v7, "Saltar autopromoci\u00f3n"

    const-string v8, "Omite promociones de productos o redes propias"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 128
    const-string v6, "sb_interaction"

    const-string v7, "Recordatorios de interacci\u00f3n"

    const-string v8, "Omite avisos de \'suscr\u00edbete\', like o campanita"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 130
    const-string v6, "sb_intro_outro"

    const-string v7, "Saltar intros, outros y relleno"

    const-string v8, "Omite intros, cr\u00e9ditos finales, avances y tangentes"

    const/4 v9, 0x0

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 132
    const-string v6, "sb_music_offtopic"

    const-string v7, "Saltar secci\u00f3n no musical"

    const-string v8, "Omite partes habladas o silencios en v\u00eddeos musicales"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 134
    const-string v6, "sb_toast"

    const-string v7, "Mostrar aviso al saltar"

    const-string v8, "Muestra qu\u00e9 categor\u00eda omiti\u00f3 SponsorBlock"

    const/4 v9, 0x1

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 137
    const-string v2, "Anuncios, interfaz y privacidad"

    invoke-static {p0, v11, v2, v0}, Lapp/patchlab/settings/PatchLabMenu;->addHeader(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Z)V

    .line 138
    const-string v6, "block_ads"

    const-string v7, "Bloquear anuncios"

    const-string v8, "Oculta anuncios en v\u00eddeo, feed, compras y banners"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 140
    const-string v6, "hide_promos"

    const-string v7, "Ocultar promos y encuestas"

    const-string v8, "Oculta banners de Premium, tutoriales y encuestas"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 142
    const-string v6, "hide_live_chat"

    const-string v7, "Ocultar chat en vivo"

    const-string v8, "Oculta la lista y avisos del chat en directos"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 144
    const-string v6, "hide_cast"

    const-string v7, "Ocultar bot\u00f3n de Cast"

    const-string v8, "Oculta el bot\u00f3n de enviar a TV o Chromecast"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 146
    const-string v6, "clean_share_links"

    const-string v7, "Limpiar enlaces al compartir"

    const-string v8, "Quita par\u00e1metros de rastreo (si, pp, feature, utm_*) al compartir"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 148
    const-string v6, "bypass_redirect"

    const-string v7, "Saltar aviso youtube.com/redirect"

    const-string v8, "Abre enlaces externos directamente sin pantalla intermedia"

    invoke-static/range {v4 .. v10}, Lapp/patchlab/settings/PatchLabMenu;->addToggle(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 151
    new-instance v2, Landroid/widget/TextView;

    invoke-direct {v2, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 152
    const-string v4, "SponsorBlock, bucle, anuncios y enlaces aplican al instante. Logo, barra inferior, chat o Cast aplican al reiniciar o recargar."

    invoke-static {v4}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 153
    const/high16 v4, 0x41380000

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setTextSize(F)V

    .line 154
    if-eqz v0, :cond_12f

    const-string v0, "#888888"

    goto :goto_131

    :cond_12f
    const-string v0, "#707070"

    :goto_131
    invoke-static {v0}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    move-result v0

    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setTextColor(I)V

    .line 155
    const/16 v0, 0xc

    invoke-static {p0, v0}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v0

    const/4 v4, 0x4

    invoke-static {p0, v4}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v4

    invoke-virtual {v2, v3, v0, v3, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 156
    invoke-virtual {v11, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 158
    invoke-virtual {v1, v11}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 159
    new-instance v0, Landroid/app/AlertDialog${"$"}Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog${"$"}Builder;-><init>(Landroid/content/Context;)V

    .line 160
    const-string p0, "PatchLab"

    invoke-virtual {v0, p0}, Landroid/app/AlertDialog${"$"}Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog${"$"}Builder;

    move-result-object p0

    .line 161
    invoke-virtual {p0, v1}, Landroid/app/AlertDialog${"$"}Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog${"$"}Builder;

    move-result-object p0

    .line 162
    const-string v0, "Cerrar"

    invoke-static {v0}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/app/AlertDialog${"$"}Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${"$"}OnClickListener;)Landroid/app/AlertDialog${"$"}Builder;

    move-result-object p0

    .line 163
    invoke-virtual {p0}, Landroid/app/AlertDialog${"$"}Builder;->show()Landroid/app/AlertDialog;

    .line 164
    return-void
.end method


.method private static addAction(Landroid/content/Context;Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)V
    .locals 4

    # Called like addToggle: p5, the default value of a toggle, is not used.
    invoke-static/range {p3 .. p3}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p3

    invoke-static/range {p4 .. p4}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p4

    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v1, 0x8

    invoke-static {p0, v1}, Lapp/patchlab/settings/PatchLabMenu;->dp(Landroid/content/Context;I)I

    move-result v1

    const/4 v2, 0x0

    invoke-virtual {v0, v2, v1, v2, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    invoke-virtual {v0, p2}, Landroid/widget/LinearLayout;->setTag(Ljava/lang/Object;)V

    sget-object v1, Lapp/patchlab/settings/PatchLabMenu;->INSTANCE:Lapp/patchlab/settings/PatchLabMenu;

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View${"$"}OnClickListener;)V

    new-instance v1, Landroid/widget/TextView;

    invoke-direct {v1, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v1, p3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/high16 v2, 0x41700000    # 15.0f

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextSize(F)V

    if-eqz p6, :light_title

    const-string v2, "#F1F1F1"

    goto :title_color

    :light_title
    const-string v2, "#0F0F0F"

    :title_color
    invoke-static {v2}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    move-result v2

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextColor(I)V

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v1, Landroid/widget/TextView;

    invoke-direct {v1, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v1, p4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/high16 v2, 0x41400000    # 12.0f

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextSize(F)V

    if-eqz p6, :light_summary

    const-string v2, "#AAAAAA"

    goto :summary_color

    :light_summary
    const-string v2, "#606060"

    :summary_color
    invoke-static {v2}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    move-result v2

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextColor(I)V

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method public onClick(Landroid/view/View;)V
    .locals 3

    invoke-virtual {p1}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v0

    const-string v1, "spoof_client"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :not_spoof_client

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->getSpoofClient()I

    move-result v0

    add-int/lit8 v0, v0, 0x1

    const/4 v1, 0x5

    rem-int/2addr v0, v1

    const-string v1, "spoof_client"

    invoke-static {v1, v0}, Lapp/patchlab/settings/PatchLabPrefs;->setInt(Ljava/lang/String;I)V

    instance-of v1, p1, Landroid/widget/LinearLayout;

    if-eqz v1, :clicked

    check-cast p1, Landroid/widget/LinearLayout;

    const/4 v1, 0x1

    invoke-virtual {p1, v1}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    move-result-object v1

    instance-of v2, v1, Landroid/widget/TextView;

    if-eqz v2, :clicked

    check-cast v1, Landroid/widget/TextView;

    invoke-static {v0}, Lapp/patchlab/settings/PatchLabPrefs;->spoofClientLabel(I)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    :clicked
    return-void

    :not_spoof_client
    const-string v1, "custom_filters"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :clicked

    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v0

    invoke-static {v0}, Lapp/patchlab/settings/CustomFilterDialog;->show(Landroid/content/Context;)V

    return-void
.end method

# virtual methods
.method public onCheckedChanged(Landroid/widget/CompoundButton;Z)V
    .locals 1

    .line 22
    invoke-virtual {p1}, Landroid/widget/CompoundButton;->getTag()Ljava/lang/Object;

    move-result-object p1

    .line 23
    instance-of v0, p1, Ljava/lang/String;

    if-eqz v0, :cond_d

    .line 24
    check-cast p1, Ljava/lang/String;

    invoke-static {p1, p2}, Lapp/patchlab/settings/PatchLabPrefs;->setEnabled(Ljava/lang/String;Z)V

    .line 26
    :cond_d
    return-void
.end method
""".trimIndent()

private val CUSTOM_FILTER_DIALOG_SMALI = """
.class public final Lapp/patchlab/settings/CustomFilterDialog;
.super Ljava/lang/Object;
.source "CustomFilterDialog.java"

.implements Landroid/content/DialogInterface${"$"}OnClickListener;


.field private final input:Landroid/widget/EditText;


.method private constructor <init>(Landroid/widget/EditText;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/patchlab/settings/CustomFilterDialog;->input:Landroid/widget/EditText;

    return-void
.end method

.method public static show(Landroid/content/Context;)V
    .locals 5

    new-instance v0, Landroid/widget/EditText;

    invoke-direct {v0, p0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v1, "custom_filters"

    const-string v2, ""

    invoke-static {v1, v2}, Lapp/patchlab/settings/PatchLabPrefs;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "Un texto por l\u00ednea, p. ej. chip_bar"

    invoke-static {v1}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    const/4 v1, 0x3

    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setMinLines(I)V

    # Text, several lines, no suggestions.
    const v1, 0xa0001

    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setInputType(I)V

    new-instance v1, Landroid/app/AlertDialog${"$"}Builder;

    invoke-direct {v1, p0}, Landroid/app/AlertDialog${"$"}Builder;-><init>(Landroid/content/Context;)V

    const-string v2, "Filtros personalizados"

    invoke-static {v2}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog${"$"}Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog${"$"}Builder;

    const-string v2, "Oculta los componentes cuya ruta contiene alguno de estos textos, uno por l\u00ednea. Aplica al recargar."

    invoke-static {v2}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog${"$"}Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog${"$"}Builder;

    invoke-virtual {v1, v0}, Landroid/app/AlertDialog${"$"}Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog${"$"}Builder;

    new-instance v2, Lapp/patchlab/settings/CustomFilterDialog;

    invoke-direct {v2, v0}, Lapp/patchlab/settings/CustomFilterDialog;-><init>(Landroid/widget/EditText;)V

    const-string v3, "Guardar"

    invoke-static {v3}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3, v2}, Landroid/app/AlertDialog${"$"}Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${"$"}OnClickListener;)Landroid/app/AlertDialog${"$"}Builder;

    const-string v3, "Cancelar"

    invoke-static {v3}, Lapp/patchlab/settings/PatchLabPrefs;->tr(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const/4 v4, 0x0

    invoke-virtual {v1, v3, v4}, Landroid/app/AlertDialog${"$"}Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${"$"}OnClickListener;)Landroid/app/AlertDialog${"$"}Builder;

    invoke-virtual {v1}, Landroid/app/AlertDialog${"$"}Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method public onClick(Landroid/content/DialogInterface;I)V
    .locals 1

    iget-object v0, p0, Lapp/patchlab/settings/CustomFilterDialog;->input:Landroid/widget/EditText;

    invoke-virtual {v0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lapp/patchlab/settings/PatchLabPrefs;->setCustomFilters(Ljava/lang/String;)V

    return-void
.end method
""".trimIndent()

internal fun patchLabSettingsDex(): InputStream =
    assembleSmaliClassesToDex(PATCHLAB_PREFS_SMALI, PATCHLAB_MENU_SMALI, CUSTOM_FILTER_DIALOG_SMALI)
