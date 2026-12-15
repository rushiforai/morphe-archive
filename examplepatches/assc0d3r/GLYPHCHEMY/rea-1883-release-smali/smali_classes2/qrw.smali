.class public final Lqrw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lmph;

.field public final c:Lycf;

.field public volatile d:Lorm;

.field public final e:Lqro;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/ondevicescam/OnDeviceScamScorer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqrw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqro;Lmph;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqrw;->e:Lqro;

    .line 5
    .line 6
    iput-object p2, p0, Lqrw;->b:Lmph;

    .line 7
    .line 8
    iput-object p3, p0, Lqrw;->c:Lycf;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Lorm;
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqrw;->d:Lorm;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lqrw;->d:Lorm;

    .line 7
    .line 8
    invoke-virtual {v0}, Lorm;->B()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lqrw;->b:Lmph;

    .line 15
    .line 16
    iget-object v1, p0, Lqrw;->e:Lqro;

    .line 17
    .line 18
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sget-object v2, Lqro;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Lxhd;

    .line 29
    .line 30
    const-string v3, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 31
    .line 32
    const-string v4, "initialize"

    .line 33
    .line 34
    const-string v5, "DelegatedPartitionLoader.java"

    .line 35
    .line 36
    const/16 v6, 0x107

    .line 37
    .line 38
    invoke-interface {v2, v3, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lxhd;

    .line 43
    .line 44
    iget-object v3, v1, Lqro;->f:Lqrz;

    .line 45
    .line 46
    const-string v4, "%s: initialize"

    .line 47
    .line 48
    iget-object v3, v3, Lqrz;->a:Ljava/lang/String;

    .line 49
    .line 50
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object v2, v1, Lqro;->c:Lmph;

    .line 54
    .line 55
    invoke-interface {v2}, Lmph;->e()Lj$/time/Instant;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-virtual {v1}, Lqro;->d()Lorm;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    new-instance v4, Lnwe;

    .line 64
    .line 65
    const/16 v5, 0xf

    .line 66
    .line 67
    const/4 v6, 0x0

    .line 68
    invoke-direct {v4, v1, v2, v5, v6}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 69
    .line 70
    .line 71
    new-instance v2, Louh;

    .line 72
    .line 73
    const/4 v5, 0x7

    .line 74
    invoke-direct {v2, v1, v5}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 75
    .line 76
    .line 77
    sget-object v1, Lyav;->a:Lyav;

    .line 78
    .line 79
    invoke-virtual {v3, v4, v2, v1}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 80
    .line 81
    .line 82
    new-instance v2, Lkpu;

    .line 83
    .line 84
    const/16 v4, 0x11

    .line 85
    .line 86
    invoke-direct {v2, p0, v4}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 87
    .line 88
    .line 89
    iget-object v4, p0, Lqrw;->c:Lycf;

    .line 90
    .line 91
    invoke-virtual {v3, v2, v4}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    new-instance v3, Lqbv;

    .line 96
    .line 97
    const/4 v5, 0x4

    .line 98
    invoke-direct {v3, v5}, Lqbv;-><init>(I)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v2, v3, v4}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    new-instance v3, Lnwe;

    .line 106
    .line 107
    const/16 v4, 0x13

    .line 108
    .line 109
    invoke-direct {v3, p0, v0, v4, v6}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 110
    .line 111
    .line 112
    new-instance v0, Lmta;

    .line 113
    .line 114
    const/16 v4, 0x8

    .line 115
    .line 116
    invoke-direct {v0, v4}, Lmta;-><init>(I)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v2, v3, v0, v1}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 120
    .line 121
    .line 122
    iput-object v2, p0, Lqrw;->d:Lorm;

    .line 123
    .line 124
    :cond_1
    iget-object v0, p0, Lqrw;->d:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 125
    .line 126
    monitor-exit p0

    .line 127
    return-object v0

    .line 128
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 129
    throw v0

    .line 130
    :catchall_0
    move-exception v0

    .line 131
    goto :goto_0
.end method

.method public final declared-synchronized b()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqrw;->e:Lqro;

    .line 3
    .line 4
    invoke-virtual {v0}, Lqro;->f()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw v0

    .line 11
    :catchall_0
    move-exception v0

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized close()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lqrw;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/ondevicescam/OnDeviceScamScorer"

    .line 11
    .line 12
    const-string v2, "close"

    .line 13
    .line 14
    const-string v3, "OnDeviceScamScorer.java"

    .line 15
    .line 16
    const/16 v4, 0x5d

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "close"

    .line 25
    .line 26
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lqrw;->e:Lqro;

    .line 30
    .line 31
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 32
    .line 33
    .line 34
    iget-object v0, p0, Lqrw;->d:Lorm;

    .line 35
    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    iget-object v0, p0, Lqrw;->d:Lorm;

    .line 39
    .line 40
    invoke-virtual {v0}, Lorm;->A()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lqrv;

    .line 45
    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    iget-object v1, v0, Lqrv;->a:Lcom/google/research/scam/android/Scorer;

    .line 49
    .line 50
    invoke-static {v1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, v0, Lqrv;->b:Lcom/google/research/scam/android/Partitioner;

    .line 54
    .line 55
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 56
    .line 57
    .line 58
    :cond_0
    iget-object v0, p0, Lqrw;->d:Lorm;

    .line 59
    .line 60
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 61
    .line 62
    .line 63
    const/4 v0, 0x0

    .line 64
    iput-object v0, p0, Lqrw;->d:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 65
    .line 66
    :cond_1
    monitor-exit p0

    .line 67
    return-void

    .line 68
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 69
    throw v0

    .line 70
    :catchall_0
    move-exception v0

    .line 71
    goto :goto_0
.end method
