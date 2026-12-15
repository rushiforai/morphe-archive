.class public final Lacnd;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Z

.field public c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmqo;

    .line 5
    .line 6
    invoke-direct {v0}, Lmqo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lacnd;->a:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lacnd;->a:Ljava/lang/Object;

    return-void
.end method

.method public static bridge synthetic e(Lacnd;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/concurrent/Future;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lacnd;->b:Z

    .line 3
    .line 4
    iget-object p0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 5
    .line 6
    return-object p0
.end method

.method final b(Ljava/util/concurrent/Future;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lacnd;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lacnd;->b:Z

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    iput-object p1, p0, Lacnd;->c:Ljava/lang/Object;

    .line 9
    .line 10
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    invoke-interface {p1, p0}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_1
    return-void

    .line 18
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    throw p0

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    goto :goto_0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lacnd;->c()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lacnd;->b:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lacnd;->b:Z

    .line 10
    .line 11
    const-string p0, "floating_keyboard_dock_hint_tooltip"

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final declared-synchronized f(Lmqo;)V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lacnd;->a:Ljava/lang/Object;

    .line 3
    .line 4
    move-object v1, v0

    .line 5
    check-cast v1, Lmqo;

    .line 6
    .line 7
    iget v1, v1, Lmqo;->c:I

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    move-object v1, v0

    .line 12
    check-cast v1, Lmqo;

    .line 13
    .line 14
    iget v1, v1, Lmqo;->b:I

    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    iget v1, p1, Lmqo;->b:I

    .line 19
    .line 20
    iget v2, p1, Lmqo;->c:I

    .line 21
    .line 22
    move-object v3, v0

    .line 23
    check-cast v3, Lmqo;

    .line 24
    .line 25
    invoke-virtual {v3, v1, v2}, Lmqo;->b(II)V

    .line 26
    .line 27
    .line 28
    :cond_0
    move-object v1, v0

    .line 29
    check-cast v1, Lmqo;

    .line 30
    .line 31
    iget v1, v1, Lmqo;->c:I

    .line 32
    .line 33
    iget v2, p1, Lmqo;->c:I

    .line 34
    .line 35
    if-ne v1, v2, :cond_1

    .line 36
    .line 37
    move-object v1, v0

    .line 38
    check-cast v1, Lmqo;

    .line 39
    .line 40
    iget v1, v1, Lmqo;->b:I

    .line 41
    .line 42
    iget v2, p1, Lmqo;->b:I

    .line 43
    .line 44
    if-eq v1, v2, :cond_2

    .line 45
    .line 46
    :cond_1
    sget-object v1, Lhij;->g:Lxhg;

    .line 47
    .line 48
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    check-cast v1, Lxhd;

    .line 53
    .line 54
    const-string v2, "com/google/android/apps/inputmethod/libs/handwriting/recognition/AbstractHandwritingRecognizerWrapper$RecognitionState"

    .line 55
    .line 56
    const-string v3, "addStrokes"

    .line 57
    .line 58
    const-string v4, "AbstractHandwritingRecognizerWrapper.java"

    .line 59
    .line 60
    const/16 v5, 0x152

    .line 61
    .line 62
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    check-cast v1, Lxhd;

    .line 67
    .line 68
    move-object v2, v0

    .line 69
    check-cast v2, Lmqo;

    .line 70
    .line 71
    iget v2, v2, Lmqo;->b:I

    .line 72
    .line 73
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    move-object v2, v0

    .line 78
    check-cast v2, Lmqo;

    .line 79
    .line 80
    iget v2, v2, Lmqo;->c:I

    .line 81
    .line 82
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    iget v2, p1, Lmqo;->b:I

    .line 87
    .line 88
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    iget v2, p1, Lmqo;->c:I

    .line 93
    .line 94
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 95
    .line 96
    .line 97
    move-result-object v6

    .line 98
    const-string v2, "Current writing guide does not agree with writing guide of new strokes: (%d, %d) != (%d, %d)"

    .line 99
    .line 100
    invoke-interface/range {v1 .. v6}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    :cond_2
    check-cast v0, Lmqo;

    .line 104
    .line 105
    invoke-virtual {v0, p1}, Lmqo;->addAll(Ljava/util/Collection;)Z

    .line 106
    .line 107
    .line 108
    const/4 p1, 0x1

    .line 109
    iput-boolean p1, p0, Lacnd;->b:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 110
    .line 111
    monitor-exit p0

    .line 112
    return-void

    .line 113
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 114
    throw p1

    .line 115
    :catchall_0
    move-exception v0

    .line 116
    move-object p1, v0

    .line 117
    goto :goto_0
.end method

.method public final declared-synchronized g()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast v0, Lzzx;

    .line 7
    .line 8
    iget-object v0, v0, Lzzx;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Lzzx;

    .line 21
    .line 22
    iget-object v0, v0, Lzzx;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 25
    .line 26
    const/4 v1, 0x1

    .line 27
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 28
    .line 29
    .line 30
    :cond_0
    const/4 v0, 0x0

    .line 31
    iput-boolean v0, p0, Lacnd;->b:Z

    .line 32
    .line 33
    iget-object v1, p0, Lacnd;->a:Ljava/lang/Object;

    .line 34
    .line 35
    move-object v2, v1

    .line 36
    check-cast v2, Lmqo;

    .line 37
    .line 38
    invoke-virtual {v2}, Lmqo;->clear()V

    .line 39
    .line 40
    .line 41
    check-cast v1, Lmqo;

    .line 42
    .line 43
    invoke-virtual {v1, v0, v0}, Lmqo;->b(II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    .line 46
    monitor-exit p0

    .line 47
    return-void

    .line 48
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 49
    throw v0

    .line 50
    :catchall_0
    move-exception v0

    .line 51
    goto :goto_0
.end method

.method public final declared-synchronized h(Ljava/lang/String;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lacnd;->a:Ljava/lang/Object;

    .line 3
    .line 4
    check-cast v0, Lmqo;

    .line 5
    .line 6
    iput-object p1, v0, Lmqo;->e:Ljava/lang/String;

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    iput-boolean p1, p0, Lacnd;->b:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw p1

    .line 15
    :catchall_0
    move-exception p1

    .line 16
    goto :goto_0
.end method

.method public final declared-synchronized i()Lzzx;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lacnd;->b:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lacnd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    move-object v1, v0

    .line 9
    check-cast v1, Lmqo;

    .line 10
    .line 11
    invoke-virtual {v1}, Lmqo;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    new-instance v1, Lzzx;

    .line 18
    .line 19
    check-cast v0, Lmqo;

    .line 20
    .line 21
    invoke-direct {v1, v0}, Lzzx;-><init>(Lmqo;)V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lacnd;->c:Ljava/lang/Object;

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-boolean v0, p0, Lacnd;->b:Z

    .line 28
    .line 29
    move-object v0, v1

    .line 30
    check-cast v0, Lzzx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    monitor-exit p0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    monitor-exit p0

    .line 35
    const/4 v1, 0x0

    .line 36
    :goto_0
    return-object v1

    .line 37
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 38
    throw v0

    .line 39
    :catchall_0
    move-exception v0

    .line 40
    goto :goto_1
.end method
