.class final Lffb;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:[Z

.field final synthetic b:[Z

.field final synthetic c:[Z

.field final synthetic d:Landroid/media/MediaPlayer;


# direct methods
.method public constructor <init>(Lffh;[Z[Z[ZLandroid/media/MediaPlayer;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lffb;->a:[Z

    .line 2
    .line 3
    iput-object p3, p0, Lffb;->b:[Z

    .line 4
    .line 5
    iput-object p4, p0, Lffb;->c:[Z

    .line 6
    .line 7
    iput-object p5, p0, Lffb;->d:Landroid/media/MediaPlayer;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 7

    .line 1
    iget-object p1, p0, Lffb;->a:[Z

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    aput-boolean v0, p1, v1

    .line 6
    .line 7
    iget-object p1, p0, Lffb;->b:[Z

    .line 8
    .line 9
    aget-boolean p1, p1, v1

    .line 10
    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lffb;->c:[Z

    .line 14
    .line 15
    aget-boolean p1, p1, v1

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    :try_start_0
    iget-object p0, p0, Lffb;->d:Landroid/media/MediaPlayer;

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/media/MediaPlayer;->start()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :catch_0
    move-exception v0

    .line 26
    move-object p0, v0

    .line 27
    move-object v6, p0

    .line 28
    sget-object p0, Lffh;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const/16 v4, 0x13d

    .line 35
    .line 36
    const-string v5, "SignboardDownloadDialog.java"

    .line 37
    .line 38
    const-string v1, "MediaPlayer in invalid state"

    .line 39
    .line 40
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog$5"

    .line 41
    .line 42
    const-string v3, "onAnimationEnd"

    .line 43
    .line 44
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    :cond_0
    :goto_0
    return-void
.end method
