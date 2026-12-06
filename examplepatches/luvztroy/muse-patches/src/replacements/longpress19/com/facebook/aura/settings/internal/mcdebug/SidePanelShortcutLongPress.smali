# Muse 19 (19.0.0.18.147, versionCode 1062401822) adaptation of longpress18.
.class public final Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;
.super LX/HVS;
.source ""
.implements Lkotlin/jvm/functions/Function0;
.annotation system Ldalvik/annotation/Signature;
    value = {
        "LX/HVS;",
        "Lkotlin/jvm/functions/Function0<",
        "Lkotlin/Unit;",
        ">;"
    }
.end annotation
.field private final callback:Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
.method public constructor <init>(Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;)V
    .locals 1
    iput-object p1, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;->callback:Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    const/4 v0, 0x0
    invoke-direct {p0, v0}, LX/HVS;-><init>(I)V
    return-void
.end method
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
