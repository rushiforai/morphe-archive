.class public final Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuBridge;
.super Ljava/lang/Object;

.method public static track(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
    .locals 1
    const/4 v0, 0x0
    invoke-static {p0, p1, v0}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuBridge;->append(Ljava/util/List;Ljava/lang/Object;I)Ljava/util/List;
    move-result-object v0
    return-object v0
.end method

.method public static album(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
    .locals 1
    const/4 v0, 0x1
    invoke-static {p0, p1, v0}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuBridge;->append(Ljava/util/List;Ljava/lang/Object;I)Ljava/util/List;
    move-result-object v0
    return-object v0
.end method

.method private static append(Ljava/util/List;Ljava/lang/Object;I)Ljava/util/List;
    .locals 5
    :try_start
    if-nez p2, :album_items
    invoke-static {p1}, Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;->trackItems(Ljava/lang/Object;)Ljava/util/List;
    move-result-object v2
    goto :have_items
    :album_items
    invoke-static {p1}, Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;->albumItems(Ljava/lang/Object;)Ljava/util/List;
    move-result-object v2
    :have_items
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z
    move-result v0
    if-nez v0, :unchanged

    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
    sget-object v3, Lp/t5z;->c:Lp/t5z;
    const/4 v4, 0x0

    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v2
    :next_item
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
    move-result v1
    if-eqz v1, :appended
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, [Ljava/lang/String;
    invoke-static {v1, p1, p2, v3}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuBridge;->item([Ljava/lang/String;Ljava/lang/Object;ILp/ldz;)Lp/ygn;
    move-result-object v1
    invoke-virtual {v0, v4, v1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
    add-int/lit8 v4, v4, 0x1
    goto :next_item

    :appended
    return-object v0
    :try_end
    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :failed

    :unchanged
    return-object p0

    :failed
    move-exception v0
    const-string v1, "FilmCraftMornye"
    const-string v2, "Could not append Mornye menu items"
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    return-object p0
.end method

.method public static item([Ljava/lang/String;Ljava/lang/Object;ILp/ldz;)Lp/ygn;
    .locals 13
    const/4 v0, 0x0
    aget-object v9, p0, v0
    const/4 v0, 0x1
    aget-object v8, p0, v0

    new-instance v0, Lp/xgn;
    new-instance v1, Lp/ngn;
    const/4 v2, 0x1
    invoke-direct {v1, v2}, Lp/ngn;-><init>(I)V
    const/4 v2, 0x0
    new-instance v3, Lp/vgn;
    sget-object v6, Lp/pgd1;->Z:Lp/pgd1;
    sget-object v7, Lp/pgd1;->I0:Lp/pgd1;
    invoke-direct {v3, v6, v7}, Lp/vgn;-><init>(Lp/en50;Lp/en50;)V
    new-instance v4, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;
    invoke-direct {v4, v9, p1, p2}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;-><init>(Ljava/lang/String;Ljava/lang/Object;I)V
    const/16 v5, 0x12
    invoke-direct/range {v0 .. v5}, Lp/xgn;-><init>(Lp/bzs1;Lp/wgn;Lp/vgn;Lp/sn50;I)V
    move-object v12, v0

    const-string v3, "filmcraft_mornye_"
    invoke-virtual {v3, v9}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v4
    move-object/from16 v5, p3

    const/4 v6, 0x0
    const/4 v7, 0x0
    const/4 v9, 0x0
    const/4 v10, 0x1
    const/4 v11, 0x0
    new-instance v3, Lp/ygn;
    invoke-direct/range {v3 .. v12}, Lp/ygn;-><init>(Ljava/lang/String;Lp/ldz;Lp/ugn;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/Integer;ZLp/qcc1;Lp/xgn;)V
    return-object v3
.end method
