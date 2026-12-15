.class final Lffa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/TextureView$SurfaceTextureListener;


# instance fields
.field final synthetic a:[Z

.field final synthetic b:Landroid/media/MediaPlayer;

.field final synthetic c:Landroid/view/TextureView;


# direct methods
.method public constructor <init>(Lffh;[ZLandroid/media/MediaPlayer;Landroid/view/TextureView;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lffa;->a:[Z

    .line 2
    .line 3
    iput-object p3, p0, Lffa;->b:Landroid/media/MediaPlayer;

    .line 4
    .line 5
    iput-object p4, p0, Lffa;->c:Landroid/view/TextureView;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final onSurfaceTextureAvailable(Landroid/graphics/SurfaceTexture;II)V
    .locals 7

    .line 1
    iget-object p2, p0, Lffa;->a:[Z

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    aget-boolean p2, p2, p3

    .line 5
    .line 6
    if-nez p2, :cond_0

    .line 7
    .line 8
    :try_start_0
    iget-object p2, p0, Lffa;->b:Landroid/media/MediaPlayer;

    .line 9
    .line 10
    new-instance p3, Landroid/view/Surface;

    .line 11
    .line 12
    invoke-direct {p3, p1}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p2, p3}, Landroid/media/MediaPlayer;->setSurface(Landroid/view/Surface;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lffa;->c:Landroid/view/TextureView;

    .line 19
    .line 20
    invoke-static {p0, p2}, Lffh;->a(Landroid/view/TextureView;Landroid/media/MediaPlayer;)V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :catch_0
    move-exception v0

    .line 25
    move-object p0, v0

    .line 26
    move-object v6, p0

    .line 27
    sget-object p0, Lffh;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    const/16 v4, 0xc7

    .line 34
    .line 35
    const-string v5, "SignboardDownloadDialog.java"

    .line 36
    .line 37
    const-string v1, "MediaPlayer in invalid state"

    .line 38
    .line 39
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog$4"

    .line 40
    .line 41
    const-string v3, "onSurfaceTextureAvailable"

    .line 42
    .line 43
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    :goto_0
    return-void
.end method

.method public final onSurfaceTextureDestroyed(Landroid/graphics/SurfaceTexture;)Z
    .locals 7

    .line 1
    iget-object p1, p0, Lffa;->a:[Z

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    aget-boolean p1, p1, v0

    .line 5
    .line 6
    if-nez p1, :cond_0

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lffa;->b:Landroid/media/MediaPlayer;

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    invoke-virtual {p0, p1}, Landroid/media/MediaPlayer;->setSurface(Landroid/view/Surface;)V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :catch_0
    move-exception v0

    .line 16
    move-object p0, v0

    .line 17
    move-object v6, p0

    .line 18
    sget-object p0, Lffh;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/16 v4, 0xda

    .line 25
    .line 26
    const-string v5, "SignboardDownloadDialog.java"

    .line 27
    .line 28
    const-string v1, "MediaPlayer in invalid state"

    .line 29
    .line 30
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog$4"

    .line 31
    .line 32
    const-string v3, "onSurfaceTextureDestroyed"

    .line 33
    .line 34
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    :goto_0
    const/4 p0, 0x1

    .line 38
    return p0
.end method

.method public final onSurfaceTextureSizeChanged(Landroid/graphics/SurfaceTexture;II)V
    .locals 0

    .line 1
    iget-object p1, p0, Lffa;->a:[Z

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    aget-boolean p1, p1, p2

    .line 5
    .line 6
    if-nez p1, :cond_0

    .line 7
    .line 8
    iget-object p1, p0, Lffa;->c:Landroid/view/TextureView;

    .line 9
    .line 10
    iget-object p0, p0, Lffa;->b:Landroid/media/MediaPlayer;

    .line 11
    .line 12
    invoke-static {p1, p0}, Lffh;->a(Landroid/view/TextureView;Landroid/media/MediaPlayer;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final onSurfaceTextureUpdated(Landroid/graphics/SurfaceTexture;)V
    .locals 0

    .line 1
    return-void
.end method
