.class public final synthetic Lfev;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/media/MediaPlayer$OnErrorListener;


# instance fields
.field public final synthetic a:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfev;->a:Ljava/lang/Runnable;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onError(Landroid/media/MediaPlayer;II)Z
    .locals 4

    .line 1
    sget-object p1, Lffh;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0xee

    .line 10
    .line 11
    const-string v1, "SignboardDownloadDialog.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog"

    .line 14
    .line 15
    const-string v3, "maybeShow"

    .line 16
    .line 17
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lxhd;

    .line 22
    .line 23
    const-string v0, "MediaPlayer error: what = %d, extra = %d"

    .line 24
    .line 25
    invoke-interface {p1, v0, p2, p3}, Lxhd;->z(Ljava/lang/String;II)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lfev;->a:Ljava/lang/Runnable;

    .line 29
    .line 30
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 31
    .line 32
    .line 33
    const/4 p0, 0x1

    .line 34
    return p0
.end method
