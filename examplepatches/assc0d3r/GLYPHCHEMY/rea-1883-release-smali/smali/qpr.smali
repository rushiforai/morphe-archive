.class public abstract Lqpr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final e:Lwze;


# instance fields
.field final b:Ljava/util/concurrent/Executor;

.field public final c:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final d:Lj$/util/concurrent/ConcurrentLinkedQueue;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/notificationcenter/NotificationQueue"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqpr;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lwza;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sget-object v1, Lnqi;->b:Lnqi;

    .line 16
    .line 17
    invoke-static {v0, v1}, Lqpr;->g(Lwza;Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    sget-object v1, Lnqi;->a:Lnqi;

    .line 21
    .line 22
    invoke-static {v0, v1}, Lqpr;->g(Lwza;Ljava/util/concurrent/Executor;)V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sput-object v0, Lqpr;->e:Lwze;

    .line 31
    .line 32
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 5
    .line 6
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqpr;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 10
    .line 11
    iput-object p1, p0, Lqpr;->b:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    invoke-static {p1}, Lnqa;->h(Ljava/util/concurrent/Executor;)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p1, 0x0

    .line 27
    :goto_0
    iput-object p1, p0, Lqpr;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 28
    .line 29
    return-void
.end method

.method public static d(Ljava/util/concurrent/Executor;Z)Lqpr;
    .locals 1

    .line 1
    sget-object v0, Lqpr;->e:Lwze;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqpr;

    .line 8
    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    new-instance v0, Lqpq;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lqpq;-><init>(Ljava/util/concurrent/Executor;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance v0, Lqpn;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Lqpr;-><init>(Ljava/util/concurrent/Executor;)V

    .line 22
    .line 23
    .line 24
    :cond_1
    :goto_0
    return-object v0
.end method

.method private static g(Lwza;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    new-instance v0, Lqpq;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lqpq;-><init>(Ljava/util/concurrent/Executor;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public abstract a(Ljava/lang/Class;Lqpl;)V
.end method

.method public abstract b(Ljava/lang/Class;Lqph;Lqpl;Lrig;)V
.end method

.method public c(Lvpu;)V
    .locals 0

    .line 1
    const-string p0, "NotificationQueue.onTuplePopped"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final e()V
    .locals 6

    .line 1
    :goto_0
    const-string v0, "NotificationQueue.popQueue"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lqpr;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 7
    .line 8
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->poll()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lvpu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 15
    .line 16
    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lqpr;->c(Lvpu;)V

    .line 20
    .line 21
    .line 22
    iget-object v1, v0, Lvpu;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v1, Lrig;

    .line 25
    .line 26
    iget-object v1, v1, Lrig;->c:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 29
    .line 30
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    invoke-virtual {v0}, Lvpu;->e()Lqph;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    :try_start_1
    sget-object v2, Lqpm;->a:Lqpi;

    .line 43
    .line 44
    if-ne v1, v2, :cond_0

    .line 45
    .line 46
    iget-object v1, v0, Lvpu;->d:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object v2, v0, Lvpu;->b:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast v2, Ljava/lang/Class;

    .line 51
    .line 52
    invoke-interface {v1, v2}, Lqpl;->ei(Ljava/lang/Class;)V

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_0
    iget-object v2, v0, Lvpu;->d:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-interface {v2, v1}, Lqpl;->ej(Lqph;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :catch_0
    move-exception v1

    .line 63
    sget-object v2, Lqpr;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    check-cast v2, Lxhd;

    .line 70
    .line 71
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lxhd;

    .line 76
    .line 77
    const/16 v2, 0xe4

    .line 78
    .line 79
    const-string v3, "NotificationQueue.java"

    .line 80
    .line 81
    const-string v4, "com/google/android/libraries/inputmethod/notificationcenter/NotificationQueue"

    .line 82
    .line 83
    const-string v5, "notifyPendingNotificationsOnExecutor"

    .line 84
    .line 85
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    check-cast v1, Lxhd;

    .line 90
    .line 91
    iget-object v0, v0, Lvpu;->d:Ljava/lang/Object;

    .line 92
    .line 93
    const-string v2, "Failed to notify %s"

    .line 94
    .line 95
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    :cond_1
    :goto_1
    goto :goto_0

    .line 99
    :cond_2
    return-void

    .line 100
    :catchall_0
    move-exception p0

    .line 101
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 102
    .line 103
    .line 104
    throw p0
.end method

.method public final f()V
    .locals 5

    .line 1
    const-string v0, "NotificationQueue.notifyQueue"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lqpr;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 7
    .line 8
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lqpr;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    const/4 v2, 0x1

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->compareAndSet(II)Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-nez v3, :cond_0

    .line 25
    .line 26
    iget-object v3, p0, Lqpr;->b:Ljava/util/concurrent/Executor;

    .line 27
    .line 28
    sget-object v4, Lnqi;->a:Lnqi;

    .line 29
    .line 30
    if-ne v3, v4, :cond_1

    .line 31
    .line 32
    invoke-static {}, La;->ak()Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-eqz v3, :cond_1

    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 39
    .line 40
    .line 41
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    if-ne v0, v2, :cond_1

    .line 43
    .line 44
    :cond_0
    :try_start_1
    iget-object v0, p0, Lqpr;->b:Ljava/util/concurrent/Executor;

    .line 45
    .line 46
    new-instance v3, Lptg;

    .line 47
    .line 48
    const/16 v4, 0x13

    .line 49
    .line 50
    invoke-direct {v3, p0, v4}, Lptg;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-interface {v0, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Error; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    .line 55
    .line 56
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :catch_0
    move-exception v0

    .line 61
    goto :goto_0

    .line 62
    :catch_1
    move-exception v0

    .line 63
    :goto_0
    :try_start_2
    iget-object p0, p0, Lqpr;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 64
    .line 65
    if-eqz p0, :cond_2

    .line 66
    .line 67
    invoke-virtual {p0, v2, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->compareAndSet(II)Z

    .line 68
    .line 69
    .line 70
    :cond_2
    throw v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 71
    :catchall_0
    move-exception p0

    .line 72
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 73
    .line 74
    .line 75
    throw p0
.end method
