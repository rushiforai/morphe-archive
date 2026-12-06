# Muse 18 (18.0.0.14.161, versionCode 1062301956) adaptation of the 1.2.2 hatchdebug helper.
# Diffs vs 1.2.2: Lambda base LX/9V4 -> LX/Dzu, Unit LX/9dE -> Lkotlin/Unit (INSTANCE),
# Semantics identical to 1.2.2 (incl. maybeKeepDefaultTap testing the SECOND arg, and the
# dead second parameter). Verified on the real 18 APK: resolvers, combinedClickableWithDebounce,
# InternalSettingsPage.MAIN, AuraInternalSettingsScreenKey(InternalSettingsPage),
# AuraNavigator.navigate(AuraNavKey;Z) all present with these exact descriptors.
.class public final Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;
.super LX/Dzu;
.source ""
# interfaces
.implements Lkotlin/jvm/functions/Function0;
# annotations
.annotation system Ldalvik/annotation/Signature;
    value = {
        "LX/Dzu;",
        "Lkotlin/jvm/functions/Function0<",
        "Lkotlin/Unit;",
        ">;"
    }
.end annotation
# instance fields
.field private final callback:Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
# direct methods
.method public constructor <init>(Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;)V
    .locals 1
    iput-object p1, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;->callback:Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    const/4 v0, 0x0
    invoke-direct {p0, v0}, LX/Dzu;-><init>(I)V
    return-void
.end method
# virtual methods
.method public bridge synthetic invoke()Ljava/lang/Object;
    .locals 0
    invoke-virtual {p0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;->invoke()V
    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    return-object p0
.end method
.method public final invoke()V
    .locals 1
    iget-object v0, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;->callback:Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-virtual {v0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->openInternalSettings()V
    return-void
.end method
