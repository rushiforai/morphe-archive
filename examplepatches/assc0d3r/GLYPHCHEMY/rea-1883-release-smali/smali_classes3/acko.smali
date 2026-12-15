.class final Lacko;
.super Lachy;
.source "PG"


# instance fields
.field final h:Labzq;

.field final i:Lacce;

.field final j:Labyz;

.field final synthetic k:Lackp;

.field private final l:J

.field private m:Z

.field private n:Z


# direct methods
.method public constructor <init>(Lackp;Labzq;Lacce;Labyz;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacko;->k:Lackp;

    .line 5
    .line 6
    iget-object p1, p1, Lackp;->c:Lacks;

    .line 7
    .line 8
    invoke-virtual {p1, p4}, Lacks;->h(Labyz;)Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object p1, p1, Lacks;->k:Lackq;

    .line 13
    .line 14
    iget-object v1, p4, Labyz;->b:Labzr;

    .line 15
    .line 16
    invoke-direct {p0, v0, p1, v1}, Lachy;-><init>(Ljava/util/concurrent/Executor;Ljava/util/concurrent/ScheduledExecutorService;Labzr;)V

    .line 17
    .line 18
    .line 19
    iput-object p2, p0, Lacko;->h:Labzq;

    .line 20
    .line 21
    iput-object p3, p0, Lacko;->i:Lacce;

    .line 22
    .line 23
    iput-object p4, p0, Lacko;->j:Labyz;

    .line 24
    .line 25
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 26
    .line 27
    .line 28
    move-result-wide p1

    .line 29
    iput-wide p1, p0, Lacko;->l:J

    .line 30
    .line 31
    return-void
.end method

.method private final declared-synchronized D()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lacko;->n:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput-boolean v0, p0, Lacko;->n:Z

    .line 8
    .line 9
    iget-boolean v0, p0, Lacko;->m:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lacko;->j:Labyz;

    .line 14
    .line 15
    iget-object v0, v0, Labyz;->d:Ljava/util/List;

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lzwz;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    monitor-exit p0

    .line 35
    return-void

    .line 36
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 37
    throw v0

    .line 38
    :catchall_0
    move-exception v0

    .line 39
    goto :goto_1
.end method


# virtual methods
.method public final declared-synchronized B()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lacko;->n:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-boolean v0, p0, Lacko;->m:Z

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput-boolean v0, p0, Lacko;->m:Z

    .line 12
    .line 13
    iget-object v0, p0, Lacko;->j:Labyz;

    .line 14
    .line 15
    iget-object v0, v0, Labyz;->d:Ljava/util/List;

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lzwz;

    .line 32
    .line 33
    iget-boolean v1, p0, Lacko;->n:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    if-nez v1, :cond_0

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    monitor-exit p0

    .line 39
    return-void

    .line 40
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    throw v0

    .line 42
    :catchall_0
    move-exception v0

    .line 43
    goto :goto_1
.end method

.method final C()V
    .locals 8

    .line 1
    invoke-direct {p0}, Lacko;->D()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lacko;->h:Labzq;

    .line 5
    .line 6
    invoke-virtual {v0}, Labzq;->a()Labzq;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    :try_start_0
    iget-object v1, p0, Lacko;->j:Labyz;

    .line 11
    .line 12
    sget-object v2, Labzf;->f:Labyy;

    .line 13
    .line 14
    iget-object v3, p0, Lacko;->k:Lackp;

    .line 15
    .line 16
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 17
    .line 18
    .line 19
    move-result-wide v4

    .line 20
    iget-wide v6, p0, Lacko;->l:J

    .line 21
    .line 22
    sub-long/2addr v4, v6

    .line 23
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {v1, v2, v4}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget-object v2, p0, Lacko;->i:Lacce;

    .line 32
    .line 33
    invoke-virtual {v3, v2, v1}, Lackp;->d(Lacce;Labyz;)Lzwz;

    .line 34
    .line 35
    .line 36
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 37
    iget-object v2, p0, Lacko;->h:Labzq;

    .line 38
    .line 39
    invoke-virtual {v2, v0}, Labzq;->c(Labzq;)V

    .line 40
    .line 41
    .line 42
    monitor-enter p0

    .line 43
    :try_start_1
    iget-object v0, p0, Lachy;->g:Lzwz;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    monitor-exit p0

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    invoke-super {p0, v1}, Lachy;->z(Lzwz;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Lachy;->f:Lachx;

    .line 54
    .line 55
    if-nez v0, :cond_1

    .line 56
    .line 57
    iput-object v2, p0, Lachy;->e:Ljava/util/List;

    .line 58
    .line 59
    const/4 v0, 0x1

    .line 60
    iput-boolean v0, p0, Lachy;->d:Z

    .line 61
    .line 62
    monitor-exit p0

    .line 63
    goto :goto_0

    .line 64
    :cond_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 65
    invoke-super {p0, v0}, Lachy;->A(Lzwz;)V

    .line 66
    .line 67
    .line 68
    iget-object v0, p0, Lachy;->c:Labzq;

    .line 69
    .line 70
    new-instance v2, Lachs;

    .line 71
    .line 72
    invoke-direct {v2, p0, v0}, Lachs;-><init>(Lachy;Labzq;)V

    .line 73
    .line 74
    .line 75
    :goto_0
    iget-object v0, p0, Lacko;->k:Lackp;

    .line 76
    .line 77
    if-nez v2, :cond_2

    .line 78
    .line 79
    new-instance v1, Lackb;

    .line 80
    .line 81
    const/4 v2, 0x5

    .line 82
    invoke-direct {v1, p0, v2}, Lackb;-><init>(Lacko;I)V

    .line 83
    .line 84
    .line 85
    iget-object p0, v0, Lackp;->c:Lacks;

    .line 86
    .line 87
    iget-object p0, p0, Lacks;->n:Lacdm;

    .line 88
    .line 89
    invoke-virtual {p0, v1}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 90
    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_2
    iget-object v1, p0, Lacko;->j:Labyz;

    .line 94
    .line 95
    iget-object v0, v0, Lackp;->c:Lacks;

    .line 96
    .line 97
    invoke-virtual {v0, v1}, Lacks;->h(Labyz;)Ljava/util/concurrent/Executor;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    new-instance v1, Lachu;

    .line 102
    .line 103
    const/16 v3, 0xf

    .line 104
    .line 105
    invoke-direct {v1, p0, v2, v3}, Lachu;-><init>(Lacko;Ljava/lang/Runnable;I)V

    .line 106
    .line 107
    .line 108
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 109
    .line 110
    .line 111
    :goto_1
    return-void

    .line 112
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 113
    throw v0

    .line 114
    :catchall_0
    move-exception v0

    .line 115
    goto :goto_2

    .line 116
    :catchall_1
    move-exception v1

    .line 117
    iget-object p0, p0, Lacko;->h:Labzq;

    .line 118
    .line 119
    invoke-virtual {p0, v0}, Labzq;->c(Labzq;)V

    .line 120
    .line 121
    .line 122
    throw v1
.end method

.method protected final k()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lacko;->D()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lackb;

    .line 5
    .line 6
    const/4 v1, 0x5

    .line 7
    invoke-direct {v0, p0, v1}, Lackb;-><init>(Lacko;I)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lacko;->k:Lackp;

    .line 11
    .line 12
    iget-object p0, p0, Lackp;->c:Lacks;

    .line 13
    .line 14
    iget-object p0, p0, Lacks;->n:Lacdm;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
