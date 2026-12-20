.class public final Ldev/filmcraft/extension/spotify/nativebridge/MornyeListMenuProvider;
.super Ljava/lang/Object;
.implements Lp/hhn;

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public static providers(Ljava/util/List;)Ljava/util/List;
    .locals 3
    :try_start
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
    new-instance v1, Ldev/filmcraft/extension/spotify/nativebridge/MornyeListMenuProvider;
    invoke-direct {v1}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeListMenuProvider;-><init>()V
    const/4 v2, 0x0
    invoke-virtual {v0, v2, v1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
    return-object v0
    :try_end
    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :failed

    :failed
    move-exception v0
    const-string v1, "FilmCraftMornye"
    const-string v2, "Could not add Mornye list menu provider"
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    return-object p0
.end method

.method public final a(Lp/t4l0;Lp/y6s;)Lp/wj40;
    .locals 3
    invoke-static {p1}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeListMenuProvider;->item(Lp/t4l0;)Lp/ygn;
    move-result-object v0
    new-instance v1, Lp/mft;
    const/16 v2, 0x1b
    invoke-direct {v1, v0, v2}, Lp/mft;-><init>(Ljava/lang/Object;B)V
    return-object v1
.end method

.method public final b(Lp/t4l0;Lp/k7s;Lp/dnn;)Ljava/lang/Object;
    .locals 1
    invoke-static {p1}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeListMenuProvider;->item(Lp/t4l0;)Lp/ygn;
    move-result-object v0
    return-object v0
.end method

.method private static item(Lp/t4l0;)Lp/ygn;
    .locals 4
    :try_start
    iget-object v0, p0, Lp/t4l0;->a:Ljava/lang/String;
    invoke-static {v0}, Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;->listItem(Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v1
    if-eqz v1, :none
    const/4 v2, 0x2
    sget-object v3, Lp/t5z;->c:Lp/t5z;
    invoke-static {v1, v0, v2, v3}, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuBridge;->item([Ljava/lang/String;Ljava/lang/Object;ILp/ldz;)Lp/ygn;
    move-result-object v0
    return-object v0
    :try_end
    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :failed

    :none
    const/4 v0, 0x0
    return-object v0

    :failed
    move-exception v0
    const-string v1, "FilmCraftMornye"
    const-string v2, "Could not build Mornye list menu item"
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    const/4 v0, 0x0
    return-object v0
.end method
