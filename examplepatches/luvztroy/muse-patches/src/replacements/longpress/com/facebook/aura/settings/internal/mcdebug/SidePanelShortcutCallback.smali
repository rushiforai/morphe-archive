# Muse 21 (21.0.0.16.138, versionCode 1062601689) long-press.
# Obfuscated mappings verified against the stock APK: Lambda base LX/7xy,
# navigator LX/18m (navigate = Aew(ZLX/3Vm;)V, resolver LX/004.A0f),
# header enum LX/16n (SidePanel = A03), composer LX/2qv, modifier LX/2Ug,
# combinedClickable LX/2XN.A00 / clickable LX/2XN.A01.
.class public final Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
.super LX/7xy;
.source ""
.implements Lkotlin/jvm/functions/Function0;
.annotation system Ldalvik/annotation/Signature;
    value = {
        "LX/7xy;",
        "Lkotlin/jvm/functions/Function0<",
        "Lkotlin/Unit;",
        ">;"
    }
.end annotation
.field private final originalTap:Lkotlin/jvm/functions/Function0;
.field private final navigator:LX/18m;
.method public constructor <init>(Lkotlin/jvm/functions/Function0;LX/18m;)V
    .locals 1
    iput-object p1, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->originalTap:Lkotlin/jvm/functions/Function0;
    iput-object p2, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:LX/18m;
    const/4 v0, 0x0
    invoke-direct {p0, v0}, LX/7xy;-><init>(I)V
    return-void
.end method
.method public static maybeWrap(LX/16n;Lkotlin/jvm/functions/Function0;LX/2qv;)Lkotlin/jvm/functions/Function0;
    .locals 2
    sget-object v0, LX/16n;->A03:LX/16n;
    if-ne p0, v0, :return_original
    invoke-static {p2}, LX/004;->A0f(LX/2qv;)LX/18m;
    move-result-object v0
    new-instance v1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-direct {v1, p1, v0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;-><init>(Lkotlin/jvm/functions/Function0;LX/18m;)V
    return-object v1
    :return_original
    return-object p1
.end method
.method public static maybeCombinedClickable(LX/2XK;LX/2PN;LX/2Ug;LX/476;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)LX/2Ug;
    .locals 9
    instance-of v0, p5, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    if-eqz v0, :return_clickable
    check-cast p5, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    new-instance v6, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;
    invoke-direct {v6, p5}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;-><init>(Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;)V
    move-object/from16 v0, p0
    move-object/from16 v1, p1
    move-object/from16 v2, p2
    move-object/from16 v3, p3
    move-object/from16 v4, p4
    const/4 v5, 0x0
    move-object/from16 v7, p5
    move/from16 v8, p6
    invoke-static/range {v0 .. v8}, LX/2XN;->A00(LX/2XK;LX/2PN;LX/2Ug;LX/476;Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Z)LX/2Ug;
    move-result-object v0
    return-object v0
    :return_clickable
    invoke-static/range {p0 .. p6}, LX/2XN;->A01(LX/2XK;LX/2PN;LX/2Ug;LX/476;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)LX/2Ug;
    move-result-object v0
    return-object v0
.end method
.method public bridge synthetic invoke()Ljava/lang/Object;
    .locals 0
    invoke-virtual {p0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->invoke()V
    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    return-object p0
.end method
.method public final invoke()V
    .locals 1
    iget-object v0, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->originalTap:Lkotlin/jvm/functions/Function0;
    invoke-interface {v0}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;
    move-result-object v0
    return-void
.end method
.method public final openInternalSettings()V
    .locals 3
    sget-object v0, Lcom/facebook/aura/navigation/key/InternalSettingsPage;->A0H:Lcom/facebook/aura/navigation/key/InternalSettingsPage;
    new-instance v1, Lcom/facebook/aura/navigation/key/AuraInternalSettingsScreenKey;
    invoke-direct {v1, v0}, Lcom/facebook/aura/navigation/key/AuraInternalSettingsScreenKey;-><init>(Lcom/facebook/aura/navigation/key/InternalSettingsPage;)V
    iget-object v0, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:LX/18m;
    const/4 v2, 0x0
    invoke-interface {v0, v2, v1}, LX/18m;->Aew(ZLX/3Vm;)V
    return-void
.end method
