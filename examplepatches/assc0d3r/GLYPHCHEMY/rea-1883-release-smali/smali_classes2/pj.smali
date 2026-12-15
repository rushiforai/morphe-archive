.class public final Lpj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laqf;


# instance fields
.field public final a:Lxl;

.field public final b:Lpn;

.field public final c:Laalt;

.field private final d:Laqd;

.field private final e:Lapz;

.field private final f:Ljava/lang/String;

.field private g:Lapt;

.field private final h:I

.field private i:Lasv;

.field private final j:Ladbd;


# direct methods
.method public constructor <init>(Lsl;Lxl;Laqd;Lapz;Laalt;Lpn;)V
    .locals 1

    .line 1
    const-string v0, "useCaseManager"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "cameraInfo"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "cameraController"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "threads"

    .line 17
    .line 18
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "cameraStateAdapter"

    .line 22
    .line 23
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p2, p0, Lpj;->a:Lxl;

    .line 30
    .line 31
    iput-object p3, p0, Lpj;->d:Laqd;

    .line 32
    .line 33
    iput-object p4, p0, Lpj;->e:Lapz;

    .line 34
    .line 35
    iput-object p5, p0, Lpj;->c:Laalt;

    .line 36
    .line 37
    iput-object p6, p0, Lpj;->b:Lpn;

    .line 38
    .line 39
    iget-object p1, p1, Lsl;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p1, Ljava/lang/String;

    .line 42
    .line 43
    iput-object p1, p0, Lpj;->f:Ljava/lang/String;

    .line 44
    .line 45
    sget-object p2, Lapw;->a:Lapt;

    .line 46
    .line 47
    iput-object p2, p0, Lpj;->g:Lapt;

    .line 48
    .line 49
    sget-object p2, Lpk;->a:Ladbe;

    .line 50
    .line 51
    invoke-virtual {p2}, Ladbe;->c()I

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    iput p2, p0, Lpj;->h:I

    .line 56
    .line 57
    sget-object p2, Ladbh;->a:Ladbh;

    .line 58
    .line 59
    new-instance p3, Ladbd;

    .line 60
    .line 61
    const/4 p4, 0x0

    .line 62
    invoke-direct {p3, p4, p2}, Ladbd;-><init>(ZLacyz;)V

    .line 63
    .line 64
    .line 65
    iput-object p3, p0, Lpj;->j:Ladbd;

    .line 66
    .line 67
    const-string p2, "CXCP"

    .line 68
    .line 69
    const/4 p3, 0x3

    .line 70
    invoke-static {p2, p3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    if-eqz p2, :cond_0

    .line 75
    .line 76
    invoke-static {p1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    :cond_0
    return-void
.end method


# virtual methods
.method public final synthetic a()Laks;
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->d:Laqd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Lapt;
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->g:Lapt;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lapz;
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->e:Lapz;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Laqd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->d:Laqd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e()Lasb;
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->b:Lpn;

    .line 2
    .line 3
    iget-object p0, p0, Lpn;->b:Larx;

    .line 4
    .line 5
    return-object p0
.end method

.method public final f()Lycb;
    .locals 4

    .line 1
    new-instance v0, Lpi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p0, v1, v2}, Lpi;-><init>(Lpj;Lacvx;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lpj;->c:Laalt;

    .line 9
    .line 10
    iget-object p0, p0, Laalt;->c:Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v3, 0x3

    .line 13
    invoke-static {p0, v1, v2, v0, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Ljz;->H(Ladds;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final g(Ljava/util/Collection;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    invoke-static {p1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lxl;->e(Ljava/util/List;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final h(Ljava/util/Collection;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    invoke-static {p1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lxl;->f(Ljava/util/List;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final i()V
    .locals 5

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
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lpj;->j:Ladbd;

    .line 14
    .line 15
    invoke-virtual {v0}, Ladbd;->b()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object v0, p0, Lpj;->c:Laalt;

    .line 22
    .line 23
    new-instance v2, Lpi;

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    const/4 v4, 0x0

    .line 27
    invoke-direct {v2, p0, v4, v3, v4}, Lpi;-><init>(Lpj;Lacvx;I[B)V

    .line 28
    .line 29
    .line 30
    iget-object p0, v0, Laalt;->c:Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    invoke-static {p0, v4, v0, v2, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method

.method public final j(Lans;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lxl;->g:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v1, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lxl;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    monitor-exit v0

    .line 21
    throw p0
.end method

.method public final k(Lans;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lxl;->g:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v1, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lxl;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    monitor-exit v0

    .line 21
    throw p0
.end method

.method public final l(Lans;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lxl;->f:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v1, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, v1}, Lxl;->g(Ljava/util/Set;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    monitor-exit v0

    .line 21
    throw p0
.end method

.method public final m(Lans;)V
    .locals 2

    .line 1
    const-string v0, "useCase"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "useCase"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 12
    .line 13
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 14
    .line 15
    monitor-enter v0

    .line 16
    :try_start_0
    iget-object v1, p0, Lxl;->f:Ljava/util/Set;

    .line 17
    .line 18
    invoke-interface {v1, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0}, Lxl;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    .line 27
    :cond_0
    monitor-exit v0

    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    monitor-exit v0

    .line 31
    throw p0
.end method

.method public final n(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iput-boolean p1, p0, Lxl;->h:Z

    .line 7
    .line 8
    invoke-virtual {p0}, Lxl;->j()Lwr;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lwr;->c(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    monitor-exit v0

    .line 21
    throw p0
.end method

.method public final o(Lapt;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lpj;->g:Lapt;

    .line 2
    .line 3
    invoke-interface {p1}, Lapt;->b()Lasv;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p1, p0, Lpj;->i:Lasv;

    .line 8
    .line 9
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 10
    .line 11
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v0

    .line 14
    :try_start_0
    iput-object p1, p0, Lxl;->e:Lasv;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    return-void

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    monitor-exit v0

    .line 20
    throw p0
.end method

.method public final p(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iput-boolean p1, p0, Lxl;->j:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    return-void

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    monitor-exit v0

    .line 12
    throw p0
.end method

.method public final q(Laqz;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iput-object p1, p0, Lxl;->m:Laqz;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    return-void

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    monitor-exit v0

    .line 12
    throw p0
.end method

.method public final synthetic r()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic s()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->P(Laqf;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final t()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpj;->j:Ladbd;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladbd;->a()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "CameraInternalAdapter<"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lpj;->f:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {v1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 v1, 0x28

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    iget p0, p0, Lpj;->h:I

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const-string p0, ")>"

    .line 28
    .line 29
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method public final u()Lycb;
    .locals 2

    .line 1
    iget-object p0, p0, Lpj;->a:Lxl;

    .line 2
    .line 3
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lxl;->p:Ladby;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-object v1, p0, Lxl;->p:Ladby;

    .line 10
    .line 11
    iget-object p0, p0, Lxl;->l:Ljava/util/Set;

    .line 12
    .line 13
    sget-object p0, Lactx;->a:Lactx;

    .line 14
    .line 15
    invoke-static {p0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 16
    .line 17
    .line 18
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    monitor-exit v0

    .line 20
    const-string v0, "Deferred.asListenableFuture"

    .line 21
    .line 22
    invoke-static {p0, v0}, Ljz;->C(Ladco;Ljava/lang/Object;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p0}, Laux;->a(Lycb;)Laux;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance v0, Lalx;

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    invoke-direct {v0, v1}, Lalx;-><init>(I)V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-static {p0, v0, v1}, Laus;->q(Lycb;Loo;Ljava/util/concurrent/Executor;)Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {p0}, Laus;->p(Lycb;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const-string v0, "nonCancellationPropagating(...)"

    .line 49
    .line 50
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    return-object p0

    .line 54
    :catchall_0
    move-exception p0

    .line 55
    monitor-exit v0

    .line 56
    throw p0
.end method
