.class public final Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;
.super Ljava/lang/Object;
.implements Lp/sn50;

.field private final id:Ljava/lang/String;
.field private final target:Ljava/lang/Object;
# 0 = track menu, 1 = album menu, 2 = list (playlist/liked/album) menu
.field private final menu:I

.method public constructor <init>(Ljava/lang/String;Ljava/lang/Object;I)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;->id:Ljava/lang/String;
    iput-object p2, p0, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;->target:Ljava/lang/Object;
    iput p3, p0, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;->menu:I
    return-void
.end method

.method public invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4
    :try_start
    iget-object v0, p0, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;->id:Ljava/lang/String;
    iget-object v1, p0, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;->target:Ljava/lang/Object;
    iget v2, p0, Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuAction;->menu:I
    if-nez v2, :not_track
    invoke-static {v0, v1}, Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;->onTrackItem(Ljava/lang/String;Ljava/lang/Object;)V
    goto :done
    :not_track
    const/4 v3, 0x1
    if-ne v2, v3, :list_menu
    invoke-static {v0, v1}, Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;->onAlbumItem(Ljava/lang/String;Ljava/lang/Object;)V
    goto :done
    :list_menu
    invoke-static {v0, v1}, Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;->onListItem(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end
    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :failed
    :done
    const/4 v0, 0x0
    return-object v0

    :failed
    move-exception v0
    const-string v1, "FilmCraftMornye"
    const-string v2, "Menu action failed"
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    goto :done
.end method
