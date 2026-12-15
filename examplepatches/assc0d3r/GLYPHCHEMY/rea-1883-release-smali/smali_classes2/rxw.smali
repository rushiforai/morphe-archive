.class public final Lrxw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:J

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;JLjava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;I)V
    .locals 0

    .line 19
    iput p6, p0, Lrxw;->$cid:I

    iput-wide p2, p0, Lrxw;->a:J

    iput-object p4, p0, Lrxw;->d:Ljava/lang/Object;

    iput-object p5, p0, Lrxw;->c:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lrxw;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmwu;Lycb;JLjava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p6, p0, Lrxw;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lrxw;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-wide p3, p0, Lrxw;->a:J

    .line 6
    .line 7
    iput-object p5, p0, Lrxw;->d:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lrxw;->b:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lrxy;Llua;Lqhw;JI)V
    .locals 0

    .line 18
    iput p6, p0, Lrxw;->$cid:I

    iput-object p2, p0, Lrxw;->b:Ljava/lang/Object;

    iput-object p3, p0, Lrxw;->c:Ljava/lang/Object;

    iput-wide p4, p0, Lrxw;->a:J

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lrxw;->d:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 11

    .line 1
    iget v0, p0, Lrxw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-eq v0, v2, :cond_0

    .line 8
    .line 9
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    const-string v4, "updateSerializedProto failed."

    .line 16
    .line 17
    const-string v5, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache$2"

    .line 18
    .line 19
    const-string v6, "onFailure"

    .line 20
    .line 21
    const/16 v7, 0x290

    .line 22
    .line 23
    const-string v8, "UserFeatureCache.java"

    .line 24
    .line 25
    move-object v9, p1

    .line 26
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lrxw;->d:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 32
    .line 33
    invoke-virtual {p1, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lrxw;->c:Ljava/lang/Object;

    .line 37
    .line 38
    move-object p0, p1

    .line 39
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 42
    .line 43
    .line 44
    monitor-enter p1

    .line 45
    :try_start_0
    invoke-virtual {p1}, Ljava/lang/Object;->notify()V

    .line 46
    .line 47
    .line 48
    monitor-exit p1

    .line 49
    goto :goto_1

    .line 50
    :goto_0
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    throw p0

    .line 52
    :catchall_0
    move-exception v0

    .line 53
    move-object p0, v0

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    iget-object p1, p0, Lrxw;->b:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p1, Lmwu;

    .line 58
    .line 59
    iget-object v0, p1, Lmwu;->k:Lycb;

    .line 60
    .line 61
    iget-object p0, p0, Lrxw;->c:Ljava/lang/Object;

    .line 62
    .line 63
    if-ne p0, v0, :cond_2

    .line 64
    .line 65
    invoke-virtual {p1}, Lmwu;->l()V

    .line 66
    .line 67
    .line 68
    invoke-static {p1}, Lmwu;->o(Lmwu;)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_1
    move-object v9, p1

    .line 73
    sget-object p1, Lrxy;->a:Lxhg;

    .line 74
    .line 75
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    iget-object p1, p0, Lrxw;->d:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p1, Lrxy;

    .line 82
    .line 83
    const-string v4, "Materializer [%s] failed to fetch the next example batch."

    .line 84
    .line 85
    iget-object v5, p1, Lrxy;->b:Ljava/lang/String;

    .line 86
    .line 87
    const-string v6, "com/google/android/libraries/inputmethod/trainingcache/consumer/materializermanager/MaterializerIterator$1"

    .line 88
    .line 89
    const-string v7, "onFailure"

    .line 90
    .line 91
    const/16 v8, 0x57

    .line 92
    .line 93
    move-object v10, v9

    .line 94
    const-string v9, "MaterializerIterator.java"

    .line 95
    .line 96
    invoke-static/range {v3 .. v10}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 97
    .line 98
    .line 99
    move-object v9, v10

    .line 100
    const/4 v0, 0x2

    .line 101
    new-array v0, v0, [Ljava/lang/Object;

    .line 102
    .line 103
    aput-object v5, v0, v1

    .line 104
    .line 105
    aput-object v9, v0, v2

    .line 106
    .line 107
    const-string v1, "Failed to fetch next example batch for collection %s with error: %s"

    .line 108
    .line 109
    invoke-static {v1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    iget-object p0, p0, Lrxw;->b:Ljava/lang/Object;

    .line 114
    .line 115
    const/16 v1, 0x8

    .line 116
    .line 117
    invoke-interface {p0, v1, v0}, Llua;->a(ILjava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p1}, Lrxy;->close()V

    .line 121
    .line 122
    .line 123
    :cond_2
    :goto_1
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget v0, p0, Lrxw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-wide v2, p0, Lrxw;->a:J

    .line 9
    .line 10
    iget-object v0, p0, Lrxw;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, [B

    .line 13
    .line 14
    check-cast v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 15
    .line 16
    invoke-virtual {v0, v2, v3, p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l(J[B)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lrxw;->d:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 22
    .line 23
    invoke-virtual {p1, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lrxw;->c:Ljava/lang/Object;

    .line 27
    .line 28
    move-object p0, v0

    .line 29
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 30
    .line 31
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 32
    .line 33
    .line 34
    monitor-enter v0

    .line 35
    :try_start_0
    invoke-virtual {v0}, Ljava/lang/Object;->notify()V

    .line 36
    .line 37
    .line 38
    monitor-exit v0

    .line 39
    goto :goto_2

    .line 40
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    throw p0

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget-object v0, p0, Lrxw;->b:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p1, Ljava/lang/Integer;

    .line 47
    .line 48
    check-cast v0, Lmwu;

    .line 49
    .line 50
    iget-object v1, v0, Lmwu;->k:Lycb;

    .line 51
    .line 52
    iget-object v2, p0, Lrxw;->c:Ljava/lang/Object;

    .line 53
    .line 54
    if-ne v2, v1, :cond_5

    .line 55
    .line 56
    invoke-static {v0}, Lmwu;->o(Lmwu;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    iput p1, v0, Lmwu;->l:I

    .line 64
    .line 65
    iget-wide v1, p0, Lrxw;->a:J

    .line 66
    .line 67
    int-to-long v3, p1

    .line 68
    cmp-long p1, v3, v1

    .line 69
    .line 70
    if-ltz p1, :cond_1

    .line 71
    .line 72
    iget-object p0, p0, Lrxw;->d:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 75
    .line 76
    .line 77
    :cond_1
    iget-object p0, v0, Lmwu;->h:Lmws;

    .line 78
    .line 79
    if-nez p0, :cond_5

    .line 80
    .line 81
    invoke-virtual {v0}, Lmwu;->l()V

    .line 82
    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_2
    check-cast p1, Lwyx;

    .line 86
    .line 87
    if-eqz p1, :cond_3

    .line 88
    .line 89
    iget-object v0, p0, Lrxw;->d:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast v0, Lrxy;

    .line 92
    .line 93
    iget-object v0, v0, Lrxy;->e:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 94
    .line 95
    invoke-virtual {v0, p1}, Lj$/util/concurrent/ConcurrentLinkedQueue;->addAll(Ljava/util/Collection;)Z

    .line 96
    .line 97
    .line 98
    :cond_3
    iget-object p1, p0, Lrxw;->d:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p1, Lrxy;

    .line 101
    .line 102
    iget-object v0, p1, Lrxy;->e:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 103
    .line 104
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->poll()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    check-cast v0, Lryf;

    .line 109
    .line 110
    iget-object v2, p0, Lrxw;->b:Ljava/lang/Object;

    .line 111
    .line 112
    if-eqz v0, :cond_4

    .line 113
    .line 114
    iget-object v3, v0, Lryf;->b:Ljava/lang/Object;

    .line 115
    .line 116
    iget-object v0, v0, Lryf;->c:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast v0, [B

    .line 119
    .line 120
    check-cast v3, [B

    .line 121
    .line 122
    invoke-interface {v2, v0, v3}, Llua;->b([B[B)V

    .line 123
    .line 124
    .line 125
    iget-object v0, p0, Lrxw;->c:Ljava/lang/Object;

    .line 126
    .line 127
    sget-object v2, Lsbl;->n:Lsbl;

    .line 128
    .line 129
    iget-object p1, p1, Lrxy;->b:Ljava/lang/String;

    .line 130
    .line 131
    new-array v1, v1, [Ljava/lang/Object;

    .line 132
    .line 133
    const/4 v3, 0x0

    .line 134
    aput-object p1, v1, v3

    .line 135
    .line 136
    invoke-interface {v0, v2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_4
    const/4 p1, 0x0

    .line 141
    invoke-interface {v2, p1, p1}, Llua;->b([B[B)V

    .line 142
    .line 143
    .line 144
    :goto_1
    iget-object p1, p0, Lrxw;->c:Ljava/lang/Object;

    .line 145
    .line 146
    sget-object v0, Lsbq;->a:Lsbq;

    .line 147
    .line 148
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 153
    .line 154
    .line 155
    move-result-wide v1

    .line 156
    iget-wide v3, p0, Lrxw;->a:J

    .line 157
    .line 158
    sub-long/2addr v1, v3

    .line 159
    invoke-interface {p1, v0, v1, v2}, Lqhw;->p(Lqif;J)V

    .line 160
    .line 161
    .line 162
    :cond_5
    :goto_2
    return-void
.end method
