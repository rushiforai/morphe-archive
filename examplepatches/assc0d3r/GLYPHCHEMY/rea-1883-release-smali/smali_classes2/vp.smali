.class public final Lvp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public final a:Lwb;

.field public final b:Ljava/lang/Object;

.field public volatile c:Lwu;

.field public volatile d:Z

.field public volatile e:Z

.field public final f:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final g:Lcdr;

.field public final h:Ljava/util/concurrent/atomic/AtomicInteger;

.field public i:Ladco;

.field public j:Ladby;

.field private final k:Lzk;

.field private final l:Lup;

.field private final m:Z

.field private final n:Laalt;


# direct methods
.method public constructor <init>(Lzk;Lwb;Laalt;Lup;)V
    .locals 1

    .line 1
    const-string v0, "state3AControl"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "threads"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "comboRequestListener"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lvp;->k:Lzk;

    .line 20
    .line 21
    iput-object p2, p0, Lvp;->a:Lwb;

    .line 22
    .line 23
    iput-object p3, p0, Lvp;->n:Laalt;

    .line 24
    .line 25
    iput-object p4, p0, Lvp;->l:Lup;

    .line 26
    .line 27
    new-instance p2, Ljava/lang/Object;

    .line 28
    .line 29
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p2, p0, Lvp;->b:Ljava/lang/Object;

    .line 33
    .line 34
    const/4 p2, 0x0

    .line 35
    if-eqz p1, :cond_0

    .line 36
    .line 37
    sget-object p3, Lzk;->a:Lzj;

    .line 38
    .line 39
    invoke-virtual {p3, p1}, Lzj;->b(Lzk;)Z

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    const/4 p3, 0x1

    .line 44
    if-eq p1, p3, :cond_1

    .line 45
    .line 46
    :cond_0
    move p3, p2

    .line 47
    :cond_1
    iput-boolean p3, p0, Lvp;->m:Z

    .line 48
    .line 49
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 50
    .line 51
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 52
    .line 53
    .line 54
    iput-object p1, p0, Lvp;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 55
    .line 56
    new-instance p1, Lcdr;

    .line 57
    .line 58
    const/4 p2, -0x1

    .line 59
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-direct {p1, v0}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    iput-object p1, p0, Lvp;->g:Lcdr;

    .line 67
    .line 68
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 69
    .line 70
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 71
    .line 72
    .line 73
    iput-object p1, p0, Lvp;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 74
    .line 75
    if-eqz p3, :cond_2

    .line 76
    .line 77
    new-instance p1, Lvn;

    .line 78
    .line 79
    invoke-direct {p1, p0}, Lvn;-><init>(Lvp;)V

    .line 80
    .line 81
    .line 82
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    const-string p2, "directExecutor(...)"

    .line 87
    .line 88
    invoke-static {p0, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p4, p1, p0}, Lup;->o(Labc;Ljava/util/concurrent/Executor;)V

    .line 92
    .line 93
    .line 94
    :cond_2
    return-void
.end method


# virtual methods
.method public final c()I
    .locals 4

    .line 1
    iget-object v0, p0, Lvp;->a:Lwb;

    .line 2
    .line 3
    iget-object v1, v0, Lwb;->b:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    iget v2, v0, Lwb;->f:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 7
    .line 8
    monitor-exit v1

    .line 9
    iget-object v1, v0, Lwb;->b:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v1

    .line 12
    :try_start_1
    iget-boolean v3, v0, Lwb;->h:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    .line 14
    monitor-exit v1

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {v0, v2, v3, v1}, Lwb;->c(IZLjava/lang/Integer;)I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    iget-object p0, p0, Lvp;->k:Lzk;

    .line 21
    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    invoke-static {p0, v0}, La;->bH(Lzk;I)I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    :cond_0
    return v0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    monitor-exit v1

    .line 31
    throw p0

    .line 32
    :catchall_1
    move-exception p0

    .line 33
    monitor-exit v1

    .line 34
    throw p0
.end method

.method public final d(Ljava/util/List;)V
    .locals 4

    .line 1
    const-string v0, "useCases"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lvp;->m:Z

    .line 7
    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 17
    .line 18
    invoke-static {p1}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iput-object p1, p0, Lvp;->i:Ladco;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object v0, p0, Lvp;->n:Laalt;

    .line 26
    .line 27
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance v1, Lqk;

    .line 30
    .line 31
    const/4 v2, 0x2

    .line 32
    const/4 v3, 0x0

    .line 33
    invoke-direct {v1, p0, p1, v3, v2}, Lqk;-><init>(Lvp;Ljava/util/List;Lacvx;I)V

    .line 34
    .line 35
    .line 36
    const/4 p1, 0x3

    .line 37
    const/4 v2, 0x0

    .line 38
    invoke-static {v0, v3, v2, v1, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iput-object p1, p0, Lvp;->i:Ladco;

    .line 43
    .line 44
    :cond_1
    :goto_0
    return-void
.end method

.method public final dq()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lvp;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 8
    .line 9
    .line 10
    iput-boolean v2, p0, Lvp;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    monitor-exit v0

    .line 13
    invoke-virtual {p0}, Lvp;->e()V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    invoke-virtual {p0, v2, v0}, Lvp;->j(ZZ)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    monitor-exit v0

    .line 23
    throw p0
.end method

.method public final dr(Lwu;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lvp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lvp;->c:Lwu;

    .line 5
    .line 6
    iget-boolean v1, p0, Lvp;->d:Z

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    move v1, v2

    .line 15
    move p1, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {p0, v3}, Lvp;->g(I)Z

    .line 18
    .line 19
    .line 20
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    move v1, v3

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    move p1, v3

    .line 24
    move v1, p1

    .line 25
    :goto_0
    monitor-exit v0

    .line 26
    if-eqz p1, :cond_2

    .line 27
    .line 28
    invoke-virtual {p0}, Lvp;->f()V

    .line 29
    .line 30
    .line 31
    :cond_2
    if-eqz v1, :cond_3

    .line 32
    .line 33
    invoke-virtual {p0, v2, v3}, Lvp;->j(ZZ)V

    .line 34
    .line 35
    .line 36
    :cond_3
    return-void

    .line 37
    :catchall_0
    move-exception p0

    .line 38
    monitor-exit v0

    .line 39
    throw p0
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvp;->j:Ladby;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v1, Lakk;

    .line 6
    .line 7
    const-string v2, "There is a new enableLowLightBoost being set"

    .line 8
    .line 9
    invoke-direct {v1, v2}, Lakk;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    iput-object v0, p0, Lvp;->j:Ladby;

    .line 17
    .line 18
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    new-instance v0, Lms;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, v1}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Laus;->i(Ljava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final g(I)Z
    .locals 2

    .line 1
    iget-boolean v0, p0, Lvp;->e:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v0, -0x1

    .line 7
    if-ne p1, v0, :cond_0

    .line 8
    .line 9
    move p1, v1

    .line 10
    :cond_0
    iget-object p0, p0, Lvp;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-eq p0, p1, :cond_1

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    :cond_1
    return v1
.end method

.method public final h(Lahe;)Ladco;
    .locals 2

    .line 1
    iget-object v0, p0, Lvp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lvp;->m:Z

    .line 5
    .line 6
    if-eqz v1, :cond_2

    .line 7
    .line 8
    iget-boolean v1, p0, Lvp;->d:Z

    .line 9
    .line 10
    if-eqz v1, :cond_2

    .line 11
    .line 12
    iget-object v1, p0, Lvp;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    iput-boolean v1, p0, Lvp;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v1, 0x0

    .line 25
    :goto_0
    monitor-exit v0

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Lvp;->a:Lwb;

    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    invoke-virtual {p0, v0, p1}, Lwb;->g(Ljava/lang/Integer;Lahe;)Ladco;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_1

    .line 36
    :cond_1
    sget-object p0, Lactx;->a:Lactx;

    .line 37
    .line 38
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_1

    .line 43
    :cond_2
    :try_start_1
    sget-object p0, Lactx;->a:Lactx;

    .line 44
    .line 45
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 46
    .line 47
    .line 48
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 49
    monitor-exit v0

    .line 50
    :goto_1
    return-object p0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    monitor-exit v0

    .line 53
    throw p0
.end method

.method public final i(Lahe;)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lvp;->m:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lactx;->a:Lactx;

    .line 6
    .line 7
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object v0, p0, Lvp;->b:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v0

    .line 14
    :try_start_0
    iget-object v1, p0, Lvp;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 15
    .line 16
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const/4 v3, 0x0

    .line 21
    if-gtz v2, :cond_1

    .line 22
    .line 23
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 24
    .line 25
    .line 26
    iput-boolean v3, p0, Lvp;->e:Z

    .line 27
    .line 28
    iget-boolean v3, p0, Lvp;->d:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    .line 30
    :cond_1
    monitor-exit v0

    .line 31
    if-eqz v3, :cond_2

    .line 32
    .line 33
    iget-object p0, p0, Lvp;->a:Lwb;

    .line 34
    .line 35
    const/4 v0, 0x6

    .line 36
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-virtual {p0, v0, p1}, Lwb;->g(Ljava/lang/Integer;Lahe;)Ladco;

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    sget-object p0, Lactx;->a:Lactx;

    .line 45
    .line 46
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 47
    .line 48
    .line 49
    :goto_0
    return-void

    .line 50
    :catchall_0
    move-exception p0

    .line 51
    monitor-exit v0

    .line 52
    throw p0
.end method

.method public final j(ZZ)V
    .locals 8

    .line 1
    const-string v0, "CXCP"

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    new-instance v5, Ladby;

    .line 8
    .line 9
    invoke-direct {v5}, Ladby;-><init>()V

    .line 10
    .line 11
    .line 12
    iget-boolean v0, p0, Lvp;->m:Z

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 17
    .line 18
    const-string p1, "Low Light Boost is not supported!"

    .line 19
    .line 20
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v5, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v0, p0, Lvp;->n:Laalt;

    .line 28
    .line 29
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance v2, Lvo;

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    move-object v4, p0

    .line 35
    move v6, p1

    .line 36
    move v7, p2

    .line 37
    invoke-direct/range {v2 .. v7}, Lvo;-><init>(Lacvx;Lvp;Ladby;ZZ)V

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x0

    .line 41
    const/4 p1, 0x0

    .line 42
    invoke-static {v0, p0, p1, v2, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 43
    .line 44
    .line 45
    :goto_0
    return-void
.end method
