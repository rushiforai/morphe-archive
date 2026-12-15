.class public final synthetic Lfew;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/media/MediaPlayer$OnPreparedListener;


# instance fields
.field public final synthetic a:[Z

.field public final synthetic b:[Z

.field public final synthetic c:Landroid/view/TextureView;

.field public final synthetic d:[Z


# direct methods
.method public synthetic constructor <init>([Z[ZLandroid/view/TextureView;[Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfew;->a:[Z

    .line 5
    .line 6
    iput-object p2, p0, Lfew;->b:[Z

    .line 7
    .line 8
    iput-object p3, p0, Lfew;->c:Landroid/view/TextureView;

    .line 9
    .line 10
    iput-object p4, p0, Lfew;->d:[Z

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final onPrepared(Landroid/media/MediaPlayer;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lfew;->b:[Z

    .line 2
    .line 3
    iget-object v1, p0, Lfew;->d:[Z

    .line 4
    .line 5
    iget-object v2, p0, Lfew;->a:[Z

    .line 6
    .line 7
    iget-object p0, p0, Lfew;->c:Landroid/view/TextureView;

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    aget-boolean v2, v2, v3

    .line 11
    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    :try_start_0
    invoke-virtual {p1, v2}, Landroid/media/MediaPlayer;->setLooping(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1, v2}, Landroid/media/MediaPlayer;->seekTo(I)V

    .line 19
    .line 20
    .line 21
    aput-boolean v2, v0, v3

    .line 22
    .line 23
    invoke-static {p0, p1}, Lffh;->a(Landroid/view/TextureView;Landroid/media/MediaPlayer;)V

    .line 24
    .line 25
    .line 26
    aget-boolean p0, v1, v3

    .line 27
    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1}, Landroid/media/MediaPlayer;->start()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :catch_0
    move-exception v0

    .line 35
    move-object p0, v0

    .line 36
    move-object v6, p0

    .line 37
    sget-object p0, Lffh;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const/16 v4, 0x100

    .line 44
    .line 45
    const-string v5, "SignboardDownloadDialog.java"

    .line 46
    .line 47
    const-string v1, "MediaPlayer in invalid state"

    .line 48
    .line 49
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog"

    .line 50
    .line 51
    const-string v3, "maybeShow"

    .line 52
    .line 53
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 54
    .line 55
    .line 56
    :cond_0
    :goto_0
    return-void
.end method
