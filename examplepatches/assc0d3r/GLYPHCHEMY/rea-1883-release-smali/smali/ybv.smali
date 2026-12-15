.class public Lybv;
.super Lxzq;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lxzq;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static v(Lycb;)Lybv;
    .locals 1

    .line 1
    instance-of v0, p0, Lybv;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lybv;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Lybj;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lybj;-><init>(Lycb;)V

    .line 11
    .line 12
    .line 13
    move-object p0, v0

    .line 14
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;
    .locals 1

    .line 1
    sget v0, Lxzi;->d:I

    .line 2
    .line 3
    new-instance v0, Lxzh;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, p2}, Lxzh;-><init>(Lycb;Ljava/lang/Class;Lwqz;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p3, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p0, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public final u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;
    .locals 1

    .line 1
    sget v0, Lxzi;->d:I

    .line 2
    .line 3
    new-instance v0, Lxzg;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, p2}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p3, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p0, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public final w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;
    .locals 1

    .line 1
    sget v0, Lyab;->c:I

    .line 2
    .line 3
    new-instance v0, Lyaa;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p2, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p0, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public final x(Lyah;Ljava/util/concurrent/Executor;)Lybv;
    .locals 1

    .line 1
    sget v0, Lyab;->c:I

    .line 2
    .line 3
    new-instance v0, Lxzz;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p2, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p0, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public final y(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lybv;
    .locals 2

    .line 1
    invoke-static {p1}, Lxku;->ad(Lj$/time/Duration;)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    sget-object p1, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 6
    .line 7
    invoke-virtual {p0, v0, v1, p1, p2}, Lybv;->z(JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lybv;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final z(JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lybv;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2, p3, p4}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Lybv;

    .line 6
    .line 7
    return-object p0
.end method
