# Muse 21 MC Debug menu helper. Only called from the
# surgically patched LX/0Ht builder / LX/17a click handler.
.class public final Lcom/facebook/aura/settings/internal/mcdebug/JsonMenuHelper;
.super Ljava/lang/Object;
.source ""
.method private constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method
.method private static makeItem(ILjava/lang/String;)LX/0Ql;
    .locals 17
    new-instance v0, LX/0Ql;
    move/from16 v1, p0
    move-object/from16 v2, p1
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/4 v6, 0x0
    const/4 v7, 0x0
    const/4 v8, 0x0
    const/4 v9, 0x0
    const/4 v10, 0x1
    const/4 v11, 0x0
    sget-object v12, LX/2Uh;->A00:LX/2Um;
    const/4 v13, 0x1
    const/4 v14, 0x1
    const/4 v15, 0x0
    const/16 v16, 0x0
    invoke-direct/range {v0 .. v16}, LX/0Ql;-><init>(ILjava/lang/String;Ljava/lang/String;LX/2Y1;LX/3FC;LX/2Y1;ZZZZZLX/2Uh;IILX/2Y1;Ljava/lang/String;)V
    return-object v0
.end method
.method public static addItems([LX/0Ql;)[LX/0Ql;
    .locals 5
    array-length v0, p0
    add-int/lit8 v1, v0, 0x2
    new-array v2, v1, [LX/0Ql;
    const/4 v3, 0x0
    invoke-static {p0, v3, v2, v3, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
    const/4 v3, 0x4
    const-string v4, "Export modified flags"
    invoke-static {v3, v4}, Lcom/facebook/aura/settings/internal/mcdebug/JsonMenuHelper;->makeItem(ILjava/lang/String;)LX/0Ql;
    move-result-object v3
    aput-object v3, v2, v0
    add-int/lit8 v0, v0, 0x1
    const/4 v3, 0x5
    const-string v4, "Import flags"
    invoke-static {v3, v4}, Lcom/facebook/aura/settings/internal/mcdebug/JsonMenuHelper;->makeItem(ILjava/lang/String;)LX/0Ql;
    move-result-object v3
    aput-object v3, v2, v0
    return-object v2
.end method
.method public static handleClick(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 1
    const/4 v0, 0x4
    if-eq p0, v0, :export
    const/4 v0, 0x5
    if-eq p0, v0, :import
    const/4 v0, 0x0
    return-object v0
    :export
    check-cast p1, Landroid/content/Context;
    invoke-static {p1}, Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge;->exportOverrides(Landroid/content/Context;)V
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    return-object v0
    :import
    check-cast p1, Landroid/content/Context;
    invoke-static {p1}, Lcom/facebook/aura/settings/internal/mcdebug/AuraMCDebugJsonBridge;->importOverrides(Landroid/content/Context;)V
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
    return-object v0
.end method
