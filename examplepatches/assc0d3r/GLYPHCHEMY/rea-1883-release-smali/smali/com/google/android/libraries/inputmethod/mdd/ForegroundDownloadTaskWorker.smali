.class public final Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;
.super Lcom/google/android/libraries/inputmethod/work/ImeListenableWorker;
.source "PG"


# static fields
.field public static final d:Lxhg;


# instance fields
.field private final e:Lqbo;

.field private f:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V
    .locals 1

    .line 1
    const-string v0, "foreground_download_work"

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/work/ImeListenableWorker;-><init>(Landroid/content/Context;Landroidx/work/WorkerParameters;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Lqbo;->a(Landroid/content/Context;)Lqbo;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->e:Lqbo;

    .line 11
    .line 12
    return-void
.end method

.method public static k(Landroid/content/Context;)V
    .locals 4

    .line 1
    new-instance v0, Landroid/app/NotificationChannel;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const v2, 0x7f1407a4

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const/4 v3, 0x2

    .line 15
    invoke-direct {v0, v1, v2, v3}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

    .line 16
    .line 17
    .line 18
    const-string v1, "notification"

    .line 19
    .line 20
    invoke-virtual {p0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Landroid/app/NotificationManager;

    .line 25
    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->d:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x5f

    .line 10
    .line 11
    const-string v2, "ForegroundDownloadTaskWorker.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker"

    .line 14
    .line 15
    const-string v4, "getForegroundInfoAsync"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lcvx;->a:Landroid/content/Context;

    .line 27
    .line 28
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->k(Landroid/content/Context;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lcvx;->a:Landroid/content/Context;

    .line 32
    .line 33
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const v1, 0x7f1407a5

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v2, Lbjz;

    .line 49
    .line 50
    invoke-direct {v2, p0, v1}, Lbjz;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    const v1, 0x7f0805eb

    .line 54
    .line 55
    .line 56
    invoke-virtual {v2, v1}, Lbjz;->i(I)V

    .line 57
    .line 58
    .line 59
    invoke-static {p0}, Lpjh;->aN(Landroid/content/Context;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-virtual {v2, p0}, Lbjz;->f(Ljava/lang/CharSequence;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2, v0}, Lbjz;->e(Ljava/lang/CharSequence;)V

    .line 67
    .line 68
    .line 69
    const/4 p0, 0x0

    .line 70
    const/4 v0, 0x1

    .line 71
    invoke-virtual {v2, p0, p0, v0}, Lbjz;->h(IIZ)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v2}, Lbjz;->a()Landroid/app/Notification;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 79
    .line 80
    const/16 v3, 0x22

    .line 81
    .line 82
    if-lt v2, v3, :cond_0

    .line 83
    .line 84
    new-instance p0, Lcvp;

    .line 85
    .line 86
    const/16 v2, 0x800

    .line 87
    .line 88
    invoke-direct {p0, v0, v1, v2}, Lcvp;-><init>(ILandroid/app/Notification;I)V

    .line 89
    .line 90
    .line 91
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :cond_0
    new-instance v2, Lcvp;

    .line 97
    .line 98
    invoke-direct {v2, v0, v1, p0}, Lcvp;-><init>(ILandroid/app/Notification;I)V

    .line 99
    .line 100
    .line 101
    invoke-static {v2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    :goto_0
    return-object p0
.end method

.method public final c()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->e:Lqbo;

    .line 2
    .line 3
    sget-object v1, Lqbo;->b:Lqbp;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lqbo;->h(Lqbp;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->f:Lycb;

    .line 10
    .line 11
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance v0, Loxp;

    .line 16
    .line 17
    const/16 v1, 0xf

    .line 18
    .line 19
    invoke-direct {v0, v1}, Loxp;-><init>(I)V

    .line 20
    .line 21
    .line 22
    sget-object v1, Lyav;->a:Lyav;

    .line 23
    .line 24
    const-class v2, Ljava/util/concurrent/CancellationException;

    .line 25
    .line 26
    invoke-virtual {p0, v2, v0, v1}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance v0, Loxp;

    .line 31
    .line 32
    const/16 v2, 0x10

    .line 33
    .line 34
    invoke-direct {v0, v2}, Loxp;-><init>(I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0, v0, v1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method public final d()V
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->f:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    sget-object v1, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->d:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lxhd;

    .line 18
    .line 19
    const/16 v2, 0x56

    .line 20
    .line 21
    const-string v3, "ForegroundDownloadTaskWorker.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker"

    .line 24
    .line 25
    const-string v5, "onStopped"

    .line 26
    .line 27
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lxhd;

    .line 32
    .line 33
    const-string v2, "pausing foreground download because work stop"

    .line 34
    .line 35
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->e:Lqbo;

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    const/4 v2, 0x0

    .line 42
    invoke-virtual {p0, v1, v2, v1}, Lqbo;->o(ZZZ)V

    .line 43
    .line 44
    .line 45
    invoke-interface {v0, v2}, Lycb;->cancel(Z)Z

    .line 46
    .line 47
    .line 48
    :cond_0
    return-void
.end method
