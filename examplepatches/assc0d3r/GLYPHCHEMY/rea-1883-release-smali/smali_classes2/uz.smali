.class public final Luz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwu;


# instance fields
.field public volatile a:Lxg;

.field private final b:Lactd;

.field private final c:Ljava/lang/Object;

.field private final d:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final e:Laalt;


# direct methods
.method public constructor <init>(Lactd;Laalt;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Luz;->b:Lactd;

    .line 10
    .line 11
    iput-object p2, p0, Luz;->e:Laalt;

    .line 12
    .line 13
    new-instance p1, Ljava/lang/Object;

    .line 14
    .line 15
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Luz;->c:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 21
    .line 22
    const/4 p2, 0x0

    .line 23
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Luz;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final a()Lxg;
    .locals 3

    .line 1
    iget-object v0, p0, Luz;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Luz;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-nez v2, :cond_2

    .line 11
    .line 12
    iget-object v2, p0, Luz;->a:Lxg;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    :try_start_1
    iget-object v2, p0, Luz;->b:Lactd;

    .line 19
    .line 20
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Lxg;

    .line 25
    .line 26
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-nez v1, :cond_1

    .line 31
    .line 32
    iput-object v2, p0, Luz;->a:Lxg;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    .line 34
    monitor-exit v0

    .line 35
    const-string p0, "synchronized(...)"

    .line 36
    .line 37
    invoke-static {v2, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    :goto_0
    return-object v2

    .line 41
    :cond_1
    :try_start_2
    invoke-virtual {v2}, Lxg;->i()V

    .line 42
    .line 43
    .line 44
    new-instance p0, Ljava/util/concurrent/CancellationException;

    .line 45
    .line 46
    const-string v1, "UseCaseCameraRequestControl closed during initialization"

    .line 47
    .line 48
    invoke-direct {p0, v1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    new-instance p0, Ljava/util/concurrent/CancellationException;

    .line 53
    .line 54
    const-string v1, "UseCaseCameraRequestControl is closed"

    .line 55
    .line 56
    invoke-direct {p0, v1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 60
    :catchall_0
    move-exception p0

    .line 61
    monitor-exit v0

    .line 62
    throw p0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget-object v0, p0, Luz;->a:Lxg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lwu;->b(Lacvx;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 11
    .line 12
    iget-object v0, v0, Laalt;->e:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-static {v0}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-instance v1, Lpi;

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    const/4 v3, 0x4

    .line 22
    invoke-direct {v1, p0, v2, v3}, Lpi;-><init>(Luz;Lacvx;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0, v1, p1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    return-object p0
.end method

.method public final c(Ljava/util/List;III)Ljava/util/List;
    .locals 9

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Luz;->a:Lxg;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, p1, p2, p3, p4}, Lwu;->c(Ljava/util/List;III)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_1

    .line 14
    :cond_0
    iget-object v1, p0, Luz;->e:Laalt;

    .line 15
    .line 16
    iget-object v1, v1, Laalt;->b:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v2, Lur;

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    move-object v3, p0

    .line 22
    move-object v5, p1

    .line 23
    move v6, p2

    .line 24
    move v7, p3

    .line 25
    move v8, p4

    .line 26
    invoke-direct/range {v2 .. v8}, Lur;-><init>(Luz;Lacvx;Ljava/util/List;III)V

    .line 27
    .line 28
    .line 29
    const/4 p0, 0x0

    .line 30
    const/4 p1, 0x0

    .line 31
    const/4 p2, 0x3

    .line 32
    invoke-static {v1, p0, p1, v2, p2}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 33
    .line 34
    .line 35
    move-result-object p3

    .line 36
    new-instance p4, Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-direct {p4, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 39
    .line 40
    .line 41
    move v2, p1

    .line 42
    :goto_0
    if-ge v2, v0, :cond_1

    .line 43
    .line 44
    new-instance v3, Lus;

    .line 45
    .line 46
    invoke-direct {v3, p3, v2, p0, p1}, Lus;-><init>(Ladco;ILacvx;I)V

    .line 47
    .line 48
    .line 49
    invoke-static {v1, p0, p1, v3, p2}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-virtual {p4, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    add-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    move-object p0, p4

    .line 60
    :goto_1
    return-object p0
.end method

.method public final d(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ladco;
    .locals 7

    .line 1
    iget-object v0, p0, Luz;->a:Lxg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1, p2, p3}, Lwu;->d(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ladco;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 11
    .line 12
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v1, Luq;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    move-object v2, p0

    .line 18
    move-object v4, p1

    .line 19
    move-object v5, p2

    .line 20
    move-object v6, p3

    .line 21
    invoke-direct/range {v1 .. v6}, Luq;-><init>(Luz;Lacvx;Ljava/util/List;Ljava/util/List;Ljava/util/List;)V

    .line 22
    .line 23
    .line 24
    const/4 p0, 0x0

    .line 25
    const/4 p1, 0x1

    .line 26
    invoke-static {v0, p0, p1, v1, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method

.method public final e(Ljava/util/List;Lwt;)Ladco;
    .locals 7

    .line 1
    const-string v0, "keys"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Luz;->a:Lxg;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-interface {v0, p1, p2}, Lwu;->e(Ljava/util/List;Lwt;)Ladco;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 16
    .line 17
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 18
    .line 19
    new-instance v1, Lafs;

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    const/4 v6, 0x1

    .line 23
    move-object v2, p0

    .line 24
    move-object v4, p1

    .line 25
    move-object v5, p2

    .line 26
    invoke-direct/range {v1 .. v6}, Lafs;-><init>(Luz;Lacvx;Ljava/util/List;Lwt;I)V

    .line 27
    .line 28
    .line 29
    const/4 p0, 0x0

    .line 30
    const/4 p1, 0x1

    .line 31
    invoke-static {v0, p0, p1, v1, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    return-object p0
.end method

.method public final f(Ljava/util/Map;Lwt;Laqy;)Ladco;
    .locals 7

    .line 1
    const-string v0, "values"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "optionPriority"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Luz;->a:Lxg;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {v0, p1, p2, p3}, Lwu;->f(Ljava/util/Map;Lwt;Laqy;)Ladco;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 21
    .line 22
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance v1, Lut;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    move-object v2, p0

    .line 28
    move-object v4, p1

    .line 29
    move-object v5, p2

    .line 30
    move-object v6, p3

    .line 31
    invoke-direct/range {v1 .. v6}, Lut;-><init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;)V

    .line 32
    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    const/4 p1, 0x1

    .line 36
    invoke-static {v0, p0, p1, v1, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method

.method public final g(Laqz;Ljava/util/Map;Ljava/util/Set;)Ladco;
    .locals 7

    .line 1
    const-string v0, "tags"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "listeners"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Luz;->a:Lxg;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {v0, p1, p2, p3}, Lwu;->g(Laqz;Ljava/util/Map;Ljava/util/Set;)Ladco;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 21
    .line 22
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance v1, Lux;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    move-object v2, p0

    .line 28
    move-object v4, p1

    .line 29
    move-object v5, p2

    .line 30
    move-object v6, p3

    .line 31
    invoke-direct/range {v1 .. v6}, Lux;-><init>(Luz;Lacvx;Laqz;Ljava/util/Map;Ljava/util/Set;)V

    .line 32
    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    const/4 p1, 0x1

    .line 36
    invoke-static {v0, p0, p1, v1, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method

.method public final h(ZLjava/util/Collection;)Ladco;
    .locals 3

    .line 1
    iget-object v0, p0, Luz;->a:Lxg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1, p2}, Lwu;->h(ZLjava/util/Collection;)Ladco;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 11
    .line 12
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v1, Luy;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-direct {v1, p0, v2, p1, p2}, Luy;-><init>(Luz;Lacvx;ZLjava/util/Collection;)V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    invoke-static {v0, v2, p0, v1, p0}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_0
    return-object p0
.end method

.method public final i()V
    .locals 4

    .line 1
    iget-object v0, p0, Luz;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Luz;->e:Laalt;

    .line 11
    .line 12
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v2, Lvj;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-direct {v2, v3, p0, v1}, Lvj;-><init>(Lacvx;Luz;I)V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x3

    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-static {v0, v3, v1, v2, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final j(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;
    .locals 12

    .line 1
    move-object/from16 v6, p4

    .line 2
    .line 3
    const-string v0, "optionPriority"

    .line 4
    .line 5
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Luz;->a:Lxg;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-interface {v0, p1, p2, p3, v6}, Lwu;->j(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_1

    .line 17
    :cond_0
    const/4 v9, 0x1

    .line 18
    if-eqz v6, :cond_1

    .line 19
    .line 20
    const/4 v0, 0x4

    .line 21
    move v10, v0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    move v10, v9

    .line 24
    :goto_0
    iget-object v0, p0, Luz;->e:Laalt;

    .line 25
    .line 26
    iget-object v11, v0, Laalt;->b:Ljava/lang/Object;

    .line 27
    .line 28
    new-instance v0, Luw;

    .line 29
    .line 30
    const/4 v7, 0x1

    .line 31
    const/4 v8, 0x0

    .line 32
    const/4 v2, 0x0

    .line 33
    move-object v1, p0

    .line 34
    move-object v3, p1

    .line 35
    move-object v4, p2

    .line 36
    move-object v5, p3

    .line 37
    invoke-direct/range {v0 .. v8}, Luw;-><init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;Lahe;I[B)V

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x0

    .line 41
    invoke-static {v11, p0, v10, v0, v9}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_1
    return-object p0
.end method

.method public final k(ILahe;)Ladco;
    .locals 5

    .line 1
    iget-object v0, p0, Luz;->a:Lxg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1, p2}, Lwu;->k(ILahe;)Ladco;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    const/4 v0, 0x1

    .line 11
    if-eqz p2, :cond_1

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    move v1, v0

    .line 16
    :goto_0
    iget-object v2, p0, Luz;->e:Laalt;

    .line 17
    .line 18
    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance v3, Luu;

    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-direct {v3, p0, v4, p1, p2}, Luu;-><init>(Luz;Lacvx;ILahe;)V

    .line 24
    .line 25
    .line 26
    invoke-static {v2, v4, v1, v3, v0}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_1
    return-object p0
.end method

.method public final l(Lahe;)Ladco;
    .locals 5

    .line 1
    iget-object v0, p0, Luz;->a:Lxg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lwu;->l(Lahe;)Ladco;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    const/4 v0, 0x1

    .line 11
    if-eqz p1, :cond_1

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    move v1, v0

    .line 16
    :goto_0
    iget-object v2, p0, Luz;->e:Laalt;

    .line 17
    .line 18
    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance v3, Luv;

    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-direct {v3, p0, v4, p1}, Luv;-><init>(Luz;Lacvx;Lahe;)V

    .line 24
    .line 25
    .line 26
    invoke-static {v2, v4, v1, v3, v0}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_1
    return-object p0
.end method

.method public final m(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;
    .locals 11

    .line 1
    const-string v0, "optionPriority"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Luz;->a:Lxg;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-interface {v0, p1, p2, p3, p4}, Lwu;->m(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    goto :goto_1

    .line 15
    :cond_0
    const/4 v0, 0x1

    .line 16
    if-eqz p4, :cond_1

    .line 17
    .line 18
    const/4 v1, 0x4

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    move v1, v0

    .line 21
    :goto_0
    iget-object v2, p0, Luz;->e:Laalt;

    .line 22
    .line 23
    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    .line 24
    .line 25
    new-instance v3, Luw;

    .line 26
    .line 27
    const/4 v5, 0x0

    .line 28
    const/4 v10, 0x0

    .line 29
    move-object v4, p0

    .line 30
    move-object v6, p1

    .line 31
    move-object v7, p2

    .line 32
    move-object v8, p3

    .line 33
    move-object v9, p4

    .line 34
    invoke-direct/range {v3 .. v10}, Luw;-><init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;Lahe;I)V

    .line 35
    .line 36
    .line 37
    const/4 p0, 0x0

    .line 38
    invoke-static {v2, p0, v1, v3, v0}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_1
    return-object p0
.end method
