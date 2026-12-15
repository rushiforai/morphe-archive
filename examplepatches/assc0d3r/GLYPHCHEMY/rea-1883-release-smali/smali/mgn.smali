.class public final Lmgn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgu;


# instance fields
.field private final synthetic $cid:I

.field public final a:Ljava/lang/Object;

.field public b:Ljava/lang/Object;

.field private final c:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Ljava/util/concurrent/Executor;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lmgn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p3, Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p3}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p3, p0, Lmgn;->a:Ljava/lang/Object;

    .line 12
    .line 13
    iput-object p1, p0, Lmgn;->c:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    iput-object p2, p0, Lmgn;->b:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget v0, p0, Lmgn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v2, p0, Lmgn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v3, 0x1

    .line 9
    monitor-enter v2

    .line 10
    if-eq v0, v3, :cond_0

    .line 11
    .line 12
    :try_start_0
    iput-object v1, p0, Lmgn;->b:Ljava/lang/Object;

    .line 13
    .line 14
    monitor-exit v2

    .line 15
    goto :goto_2

    .line 16
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    throw p0

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    :try_start_1
    iput-object v1, p0, Lmgn;->b:Ljava/lang/Object;

    .line 21
    .line 22
    monitor-exit v2

    .line 23
    goto :goto_2

    .line 24
    :goto_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 25
    throw p0

    .line 26
    :catchall_1
    move-exception p0

    .line 27
    goto :goto_1

    .line 28
    :cond_1
    iget-object v0, p0, Lmgn;->a:Ljava/lang/Object;

    .line 29
    .line 30
    monitor-enter v0

    .line 31
    :try_start_2
    iput-object v1, p0, Lmgn;->b:Ljava/lang/Object;

    .line 32
    .line 33
    monitor-exit v0

    .line 34
    :goto_2
    return-void

    .line 35
    :goto_3
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 36
    throw p0

    .line 37
    :catchall_2
    move-exception p0

    .line 38
    goto :goto_3
.end method

.method public final b(Lmgt;)V
    .locals 4

    .line 1
    iget v0, p0, Lmgn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq v0, v1, :cond_1

    .line 8
    .line 9
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_5

    .line 14
    .line 15
    iget-object v0, p0, Lmgn;->a:Ljava/lang/Object;

    .line 16
    .line 17
    monitor-enter v0

    .line 18
    :try_start_0
    iget-object v1, p0, Lmgn;->b:Ljava/lang/Object;

    .line 19
    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    monitor-exit v0

    .line 23
    goto :goto_3

    .line 24
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    iget-object v0, p0, Lmgn;->c:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    new-instance v1, Lmgh;

    .line 28
    .line 29
    const/4 v3, 0x4

    .line 30
    invoke-direct {v1, p0, p1, v3, v2}, Lmgh;-><init>(Lmgn;Lmgt;I[C)V

    .line 31
    .line 32
    .line 33
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 34
    .line 35
    .line 36
    goto :goto_3

    .line 37
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 38
    throw p0

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object v0, p0, Lmgn;->a:Ljava/lang/Object;

    .line 42
    .line 43
    monitor-enter v0

    .line 44
    :try_start_2
    iget-object v1, p0, Lmgn;->b:Ljava/lang/Object;

    .line 45
    .line 46
    if-nez v1, :cond_2

    .line 47
    .line 48
    monitor-exit v0

    .line 49
    goto :goto_3

    .line 50
    :cond_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 51
    iget-object v0, p0, Lmgn;->c:Ljava/util/concurrent/Executor;

    .line 52
    .line 53
    new-instance v1, Lmgh;

    .line 54
    .line 55
    const/4 v3, 0x2

    .line 56
    invoke-direct {v1, p0, p1, v3, v2}, Lmgh;-><init>(Lmgn;Lmgt;I[B)V

    .line 57
    .line 58
    .line 59
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 60
    .line 61
    .line 62
    goto :goto_3

    .line 63
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 64
    throw p0

    .line 65
    :catchall_1
    move-exception p0

    .line 66
    goto :goto_1

    .line 67
    :cond_3
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-nez v0, :cond_5

    .line 72
    .line 73
    move-object v0, p1

    .line 74
    check-cast v0, Lmgy;

    .line 75
    .line 76
    iget-boolean v0, v0, Lmgy;->c:Z

    .line 77
    .line 78
    if-nez v0, :cond_5

    .line 79
    .line 80
    iget-object v0, p0, Lmgn;->a:Ljava/lang/Object;

    .line 81
    .line 82
    monitor-enter v0

    .line 83
    :try_start_4
    iget-object v1, p0, Lmgn;->b:Ljava/lang/Object;

    .line 84
    .line 85
    if-nez v1, :cond_4

    .line 86
    .line 87
    monitor-exit v0

    .line 88
    goto :goto_3

    .line 89
    :cond_4
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 90
    iget-object v0, p0, Lmgn;->c:Ljava/util/concurrent/Executor;

    .line 91
    .line 92
    new-instance v1, Lmgh;

    .line 93
    .line 94
    const/4 v2, 0x3

    .line 95
    invoke-direct {v1, p0, p1, v2}, Lmgh;-><init>(Lmgn;Lmgt;I)V

    .line 96
    .line 97
    .line 98
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 99
    .line 100
    .line 101
    goto :goto_3

    .line 102
    :goto_2
    :try_start_5
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 103
    throw p0

    .line 104
    :catchall_2
    move-exception p0

    .line 105
    goto :goto_2

    .line 106
    :cond_5
    :goto_3
    return-void
.end method
