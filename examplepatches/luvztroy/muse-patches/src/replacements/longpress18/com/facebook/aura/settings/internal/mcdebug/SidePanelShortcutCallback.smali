# Muse 18 (18.0.0.14.161, versionCode 1062301956) adaptation of the 1.2.2 hatchdebug helper.
# Diffs vs 1.2.2: Lambda base LX/9V4 -> LX/Dzu, Unit LX/9dE -> Lkotlin/Unit (INSTANCE),
# navigator resolver LX/3NK.A0M(LX/2Os;) -> LX/3Rr.A06(LX/2d4;) [A06/A07 are byte-identical
# twins on 18; A06 is the first], composer LX/2Os -> LX/2d4, Modifier LX/2hz -> LX/3C2.
# Semantics identical to 1.2.2 (incl. maybeKeepDefaultTap testing the SECOND arg, and the
# dead second parameter). Verified on the real 18 APK: resolvers, combinedClickableWithDebounce,
# InternalSettingsPage.MAIN, AuraInternalSettingsScreenKey(InternalSettingsPage),
# AuraNavigator.navigate(AuraNavKey;Z) all present with these exact descriptors.
.class public final Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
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
.field private final originalTap:Lkotlin/jvm/functions/Function0;
.field private final navigator:Lcom/facebook/aura/navigation/AuraNavigator;
# direct methods
.method public constructor <init>(Lkotlin/jvm/functions/Function0;Lcom/facebook/aura/navigation/AuraNavigator;)V
    .locals 1
    iput-object p1, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->originalTap:Lkotlin/jvm/functions/Function0;
    iput-object p2, p0, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->navigator:Lcom/facebook/aura/navigation/AuraNavigator;
    const/4 v0, 0x0
    invoke-direct {p0, v0}, LX/Dzu;-><init>(I)V
    return-void
.end method
.method public static maybeWrap(Lcom/facebook/aura/header/view/HeaderLeadingButton;Lkotlin/jvm/functions/Function0;LX/2d4;)Lkotlin/jvm/functions/Function0;
    .locals 2
    sget-object v0, Lcom/facebook/aura/header/view/HeaderLeadingButton;->SidePanel:Lcom/facebook/aura/header/view/HeaderLeadingButton;
    if-ne p0, v0, :return_original
    invoke-static {p2}, LX/3Rr;->A06(LX/2d4;)Lcom/facebook/aura/navigation/AuraNavigator;
    move-result-object v0
    new-instance v1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-direct {v1, p1, v0}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;-><init>(Lkotlin/jvm/functions/Function0;Lcom/facebook/aura/navigation/AuraNavigator;)V
    return-object v1
    :return_original
    return-object p1
.end method
.method public static attachLongPress(LX/3C2;Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;LX/2d4;)LX/3C2;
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
    invoke-static/range {v1 .. v8}, Lcom/facebook/aura/vds/compose/ext/ModifierExtKt;->combinedClickableWithDebounce(LX/3C2;JLkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;LX/2d4;II)LX/3C2;
    move-result-object v0
    return-object v0
.end method
.method public static maybeAttachLongPress(LX/3C2;Lkotlin/jvm/functions/Function0;LX/2d4;)LX/3C2;
    .locals 1
    instance-of v0, p1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    if-eqz v0, :return_original_modifier
    check-cast p1, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;
    invoke-static {p0, p1, p2}, Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;->attachLongPress(LX/3C2;Lcom/facebook/aura/settings/internal/mcdebug/SidePanelShortcutCallback;LX/2d4;)LX/3C2;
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
# virtual methods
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
