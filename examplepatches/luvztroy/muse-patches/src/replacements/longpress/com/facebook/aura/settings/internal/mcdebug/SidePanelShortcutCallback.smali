# Muse 21 (21.0.0.28.138, versionCode 1062601821) long-press.
# Obfuscated mappings verified against the stock APK: Lambda base LX/7rn,
# navigator LX/15o (navigate = AeY(ZLX/Ct1;)V, resolver LX/004.A0e),
# header enum LX/15d (SidePanel = A03), composer LX/3FT, modifier LX/3du,
# combinedClickable LX/2So.A00 / clickable LX/2So.A01.
.class public final Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
.super LX/7rn;
.source ""
.implements Lkotlin/jvm/functions/Function0;
.annotation system Ldalvik/annotation/Signature;
    value = {
        "LX/7rn;",
        "Lkotlin/jvm/functions/Function0<",
        "Lkotlin/Unit;",
        ">;"
    }
.end annotation
.field private final originalTap:Lkotlin/jvm/functions/Function0;
.field private final navigator:LX/15o;
.method public constructor <init>(Lkotlin/jvm/functions/Function0;LX/15o;)V
    .locals 1
    iput-object p1, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->originalTap:Lkotlin/jvm/functions/Function0;
    iput-object p2, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:LX/15o;
    const/4 v0, 0x0
    invoke-direct {p0, v0}, LX/7rn;-><init>(I)V
    return-void
.end method
.method public static maybeWrap(LX/15d;Lkotlin/jvm/functions/Function0;LX/3FT;)Lkotlin/jvm/functions/Function0;
    .locals 2
    sget-object v0, LX/15d;->A03:LX/15d;
    if-ne p0, v0, :return_original
    invoke-static {p2}, LX/004;->A0e(LX/3FT;)LX/15o;
    move-result-object v0
    new-instance v1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-direct {v1, p1, v0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;-><init>(Lkotlin/jvm/functions/Function0;LX/15o;)V
    return-object v1
    :return_original
    return-object p1
.end method
.method public static maybeCombinedClickable(LX/36X;LX/3b3;LX/3du;LX/3aQ;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)LX/3du;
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
    invoke-static/range {v0 .. v8}, LX/2So;->A00(LX/36X;LX/3b3;LX/3du;LX/3aQ;Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Z)LX/3du;
    move-result-object v0
    return-object v0
    :return_clickable
    invoke-static/range {p0 .. p6}, LX/2So;->A01(LX/36X;LX/3b3;LX/3du;LX/3aQ;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)LX/3du;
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
    iget-object v0, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:LX/15o;
    const/4 v2, 0x0
    invoke-interface {v0, v2, v1}, LX/15o;->AeY(ZLX/Ct1;)V
    return-void
.end method
