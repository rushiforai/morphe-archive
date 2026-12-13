# Muse 20 (20.0.0.10.143, versionCode 1062501698) adaptation of longpress19.
# Navigator resolver LX/003.A0e -> LX/002.A0g (A0g/A0h are byte-identical twins on 20; A0g is the first).
.class public final Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
.super LX/GW4;
.source ""
.implements Lkotlin/jvm/functions/Function0;
.annotation system Ldalvik/annotation/Signature;
    value = {
        "LX/GW4;",
        "Lkotlin/jvm/functions/Function0<",
        "Lkotlin/Unit;",
        ">;"
    }
.end annotation
.field private final originalTap:Lkotlin/jvm/functions/Function0;
.field private final navigator:Lcom/facebook/aura/navigation/AuraNavigator;
.method public constructor <init>(Lkotlin/jvm/functions/Function0;Lcom/facebook/aura/navigation/AuraNavigator;)V
    .locals 1
    iput-object p1, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->originalTap:Lkotlin/jvm/functions/Function0;
    iput-object p2, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:Lcom/facebook/aura/navigation/AuraNavigator;
    const/4 v0, 0x0
    invoke-direct {p0, v0}, LX/GW4;-><init>(I)V
    return-void
.end method
.method public static maybeWrap(Lcom/facebook/aura/header/view/HeaderLeadingButton;Lkotlin/jvm/functions/Function0;LX/6e6;)Lkotlin/jvm/functions/Function0;
    .locals 2
    sget-object v0, Lcom/facebook/aura/header/view/HeaderLeadingButton;->SidePanel:Lcom/facebook/aura/header/view/HeaderLeadingButton;
    if-ne p0, v0, :return_original
    invoke-static {p2}, LX/002;->A0g(LX/6e6;)Lcom/facebook/aura/navigation/AuraNavigator;
    move-result-object v0
    new-instance v1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-direct {v1, p1, v0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;-><init>(Lkotlin/jvm/functions/Function0;Lcom/facebook/aura/navigation/AuraNavigator;)V
    return-object v1
    :return_original
    return-object p1
.end method
.method public static attachLongPress(LX/6Fz;Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;LX/6e6;)LX/6Fz;
    .locals 9
    new-instance v0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;
    invoke-direct {v0, p1}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutLongPress;-><init>(Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;)V
    move-object/from16 v1, p0
    const-wide/16 v2, 0x0
    move-object/from16 v4, p1
    move-object v5, v0
    move-object/from16 v6, p2
    const/4 v7, 0x0
    const/4 v8, 0x0
    invoke-static/range {v1 .. v8}, Lcom/facebook/aura/vds/compose/ext/ModifierExtKt;->combinedClickableWithDebounce(LX/6Fz;JLkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;LX/6e6;II)LX/6Fz;
    move-result-object v0
    return-object v0
.end method
.method public static maybeAttachLongPress(LX/6Fz;Lkotlin/jvm/functions/Function0;LX/6e6;)LX/6Fz;
    .locals 1
    instance-of v0, p1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    if-eqz v0, :return_original_modifier
    check-cast p1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-static {p0, p1, p2}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->attachLongPress(LX/6Fz;Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;LX/6e6;)LX/6Fz;
    move-result-object v0
    return-object v0
    :return_original_modifier
    return-object p0
.end method
.method public static maybeKeepDefaultTap(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)Lkotlin/jvm/functions/Function0;
    .locals 1
    instance-of v0, p1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    if-eqz v0, :return_original_tap
    const/4 v0, 0x0
    return-object v0
    :return_original_tap
    return-object p0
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
    sget-object v0, Lcom/facebook/aura/navigation/key/InternalSettingsPage;->MAIN:Lcom/facebook/aura/navigation/key/InternalSettingsPage;
    new-instance v1, Lcom/facebook/aura/navigation/key/AuraInternalSettingsScreenKey;
    invoke-direct {v1, v0}, Lcom/facebook/aura/navigation/key/AuraInternalSettingsScreenKey;-><init>(Lcom/facebook/aura/navigation/key/InternalSettingsPage;)V
    iget-object v0, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:Lcom/facebook/aura/navigation/AuraNavigator;
    const/4 v2, 0x0
    invoke-interface {v0, v1, v2}, Lcom/facebook/aura/navigation/AuraNavigator;->navigate(Lcom/facebook/aura/navigation/AuraNavKey;Z)V
    return-void
.end method
