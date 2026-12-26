package app.morphe.patches.youtube.layout

import app.morphe.util.assembleSmaliClassesToDex
import java.io.InputStream

internal const val BOTTOM_BAR_HELPER_DESCRIPTOR = "Lapp/patchlab/layout/BottomBarHelper;"

private val BOTTOM_BAR_HELPER_SMALI = """
.class public final Lapp/patchlab/layout/BottomBarHelper;
.super Ljava/lang/Object;
.source "BottomBarHelper.java"


# static fields
.field private static final LAST_BROWSE_ID:Ljava/lang/ThreadLocal;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ThreadLocal<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private static final LAST_TAB_LABEL:Ljava/lang/ThreadLocal;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/ThreadLocal<",
            "Ljava/lang/CharSequence;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 8
    new-instance v0, Ljava/lang/ThreadLocal;

    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    sput-object v0, Lapp/patchlab/layout/BottomBarHelper;->LAST_BROWSE_ID:Ljava/lang/ThreadLocal;

    new-instance v0, Ljava/lang/ThreadLocal;

    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    sput-object v0, Lapp/patchlab/layout/BottomBarHelper;->LAST_TAB_LABEL:Ljava/lang/ThreadLocal;

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static applyPivotTabVisibility(Landroid/view/View;Ljava/lang/CharSequence;)V
    .locals 4

    .line 17
    sget-object v0, Lapp/patchlab/layout/BottomBarHelper;->LAST_BROWSE_ID:Ljava/lang/ThreadLocal;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    .line 18
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->remove()V

    .line 19
    if-nez p0, :cond_e

    return-void

    .line 20
    :cond_e
    nop

    .line 21
    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideShortsTab()Z

    move-result v0

    const/4 v2, 0x1

    if-eqz v0, :cond_32

    .line 22
    const-string v0, "FEshorts"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_30

    if-eqz p1, :cond_32

    .line 23
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v0

    const-string v3, "Shorts"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_32

    .line 24
    :cond_30
    move v0, v2

    goto :goto_33

    .line 27
    :cond_32
    const/4 v0, 0x0

    :goto_33
    if-nez v0, :cond_66

    invoke-static {}, Lapp/patchlab/settings/PatchLabPrefs;->isHideCreateButton()Z

    move-result v3

    if-eqz v3, :cond_66

    .line 28
    const-string v3, "FEuploads"

    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_65

    if-eqz p1, :cond_66

    .line 29
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    const-string v3, "Crear"

    invoke-virtual {v3, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_65

    .line 30
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    const-string v1, "Create"

    invoke-virtual {v1, p1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result p1

    if-eqz p1, :cond_66

    .line 31
    :cond_65
    goto :goto_67

    .line 34
    :cond_66
    move v2, v0

    :goto_67
    if-eqz v2, :cond_6e

    .line 35
    const/16 p1, 0x8

    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 37
    :cond_6e
    return-void
.end method

.method public static recordBrowseId(Ljava/lang/String;)V
    .locals 1

    .line 13
    sget-object v0, Lapp/patchlab/layout/BottomBarHelper;->LAST_BROWSE_ID:Ljava/lang/ThreadLocal;

    invoke-virtual {v0, p0}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 14
    return-void
.end method

.method public static recordTabLabel(Ljava/lang/CharSequence;)V
    .locals 1

    sget-object v0, Lapp/patchlab/layout/BottomBarHelper;->LAST_TAB_LABEL:Ljava/lang/ThreadLocal;

    invoke-virtual {v0, p0}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    return-void
.end method

.method public static applyPendingTabVisibility(Landroid/view/View;)V
    .locals 2

    sget-object v0, Lapp/patchlab/layout/BottomBarHelper;->LAST_TAB_LABEL:Ljava/lang/ThreadLocal;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/CharSequence;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->remove()V

    invoke-static {p0, v1}, Lapp/patchlab/layout/BottomBarHelper;->applyPivotTabVisibility(Landroid/view/View;Ljava/lang/CharSequence;)V

    return-void
.end method
""".trimIndent()

internal fun bottomBarHelperDex(): InputStream =
    assembleSmaliClassesToDex(BOTTOM_BAR_HELPER_SMALI)
