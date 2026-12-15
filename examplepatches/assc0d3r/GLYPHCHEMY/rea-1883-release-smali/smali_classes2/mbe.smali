.class public final Lmbe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final synthetic b:Lmbf;

.field private c:Z

.field private final d:Llvn;

.field private final e:Landroid/content/ServiceConnection;

.field private final f:Llvp;


# direct methods
.method public constructor <init>(Lmbf;Llvn;Landroid/content/ServiceConnection;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmbe;->b:Lmbf;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-boolean p1, p0, Lmbe;->c:Z

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-direct {v0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lmbe;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    new-instance p1, Llvp;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Llvp;-><init>(Lmbe;)V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lmbe;->f:Llvp;

    .line 25
    .line 26
    iput-object p2, p0, Lmbe;->d:Llvn;

    .line 27
    .line 28
    iput-object p3, p0, Lmbe;->e:Landroid/content/ServiceConnection;

    .line 29
    .line 30
    return-void
.end method

.method private final b()V
    .locals 4

    .line 1
    new-instance v0, Lyco;

    .line 2
    .line 3
    invoke-direct {v0}, Lyco;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lmbe;->b:Lmbf;

    .line 7
    .line 8
    iget-object v2, v1, Lmbf;->m:Lmbc;

    .line 9
    .line 10
    iget-object v2, v2, Lmbc;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    invoke-virtual {v2, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    new-instance v2, Lmbd;

    .line 16
    .line 17
    invoke-direct {v2, p0, v0}, Lmbd;-><init>(Lmbe;Lyco;)V

    .line 18
    .line 19
    .line 20
    iget-object v3, p0, Lmbe;->d:Llvn;

    .line 21
    .line 22
    invoke-interface {v3, v2}, Llvn;->e(Llli;)V

    .line 23
    .line 24
    .line 25
    :try_start_0
    iget-wide v1, v1, Lmbf;->i:J

    .line 26
    .line 27
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 28
    .line 29
    invoke-virtual {v0, v1, v2, v3}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :catch_0
    move-exception v0

    .line 34
    iget-object p0, p0, Lmbe;->b:Lmbf;

    .line 35
    .line 36
    iget-object v1, p0, Lmbf;->c:Luey;

    .line 37
    .line 38
    const-string v2, "Closing iterator failed due to dead process"

    .line 39
    .line 40
    invoke-virtual {v1, v0, v2}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sget-object v0, Lufj;->bK:Lufj;

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :catch_1
    move-exception v0

    .line 50
    iget-object p0, p0, Lmbe;->b:Lmbf;

    .line 51
    .line 52
    iget-wide v1, p0, Lmbf;->i:J

    .line 53
    .line 54
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    const/4 v2, 0x1

    .line 59
    new-array v2, v2, [Ljava/lang/Object;

    .line 60
    .line 61
    const/4 v3, 0x0

    .line 62
    aput-object v1, v2, v3

    .line 63
    .line 64
    iget-object v1, p0, Lmbf;->c:Luey;

    .line 65
    .line 66
    const-string v3, "Closing iterator timed out (%ss)"

    .line 67
    .line 68
    invoke-virtual {v1, v0, v3, v2}, Luey;->k(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    sget-object v0, Lufj;->bL:Lufj;

    .line 72
    .line 73
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :catch_2
    move-exception p0

    .line 78
    new-instance v0, Lycx;

    .line 79
    .line 80
    invoke-direct {v0, p0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 81
    .line 82
    .line 83
    throw v0

    .line 84
    :catch_3
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-virtual {p0}, Ljava/lang/Thread;->interrupt()V

    .line 89
    .line 90
    .line 91
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()Lnyp;
    .locals 7

    .line 1
    new-instance v0, Lyco;

    .line 2
    .line 3
    invoke-direct {v0}, Lyco;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lmbe;->b:Lmbf;

    .line 7
    .line 8
    iget-object v2, v1, Lmbf;->m:Lmbc;

    .line 9
    .line 10
    iget-object v2, v2, Lmbc;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    invoke-virtual {v2, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    iget-object v2, p0, Lmbe;->f:Llvp;

    .line 16
    .line 17
    iput-object v0, v2, Llvp;->d:Lyco;

    .line 18
    .line 19
    iget-object v3, v2, Llvp;->a:Ljava/util/List;

    .line 20
    .line 21
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 22
    .line 23
    .line 24
    iget-object v3, v2, Llvp;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 28
    .line 29
    .line 30
    iget-object v3, v2, Llvp;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 31
    .line 32
    iget-object v5, v2, Llvp;->e:Lmbe;

    .line 33
    .line 34
    iget-object v5, v5, Lmbe;->b:Lmbf;

    .line 35
    .line 36
    iget-object v5, v5, Lmbf;->o:Laalt;

    .line 37
    .line 38
    if-eqz v5, :cond_0

    .line 39
    .line 40
    iget-object v5, v5, Laalt;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v5, Lwsp;

    .line 43
    .line 44
    invoke-virtual {v5}, Lwsp;->a()J

    .line 45
    .line 46
    .line 47
    move-result-wide v5

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    const-wide/16 v5, 0x0

    .line 50
    .line 51
    :goto_0
    invoke-virtual {v3, v5, v6}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 52
    .line 53
    .line 54
    const/16 v3, 0xe

    .line 55
    .line 56
    :try_start_0
    iget-object v5, p0, Lmbe;->d:Llvn;

    .line 57
    .line 58
    iget-object v1, v1, Lmbf;->b:Llty;

    .line 59
    .line 60
    invoke-interface {v1}, Llty;->f()I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    const v6, 0x32000

    .line 65
    .line 66
    .line 67
    invoke-static {v1, v4, v6}, Lxku;->aA(III)I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-gtz v1, :cond_1

    .line 72
    .line 73
    const v1, 0xc800

    .line 74
    .line 75
    .line 76
    :cond_1
    invoke-interface {v5, v2, v1}, Llvn;->f(Llvq;I)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_3

    .line 77
    .line 78
    .line 79
    :try_start_1
    iget-object v1, p0, Lmbe;->b:Lmbf;

    .line 80
    .line 81
    iget-wide v1, v1, Lmbf;->i:J

    .line 82
    .line 83
    sget-object v5, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 84
    .line 85
    invoke-virtual {v0, v1, v2, v5}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Lwrl;
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 90
    .line 91
    iget-object v1, v0, Lwrl;->b:Ljava/lang/Object;

    .line 92
    .line 93
    if-nez v1, :cond_3

    .line 94
    .line 95
    iget-object v0, v0, Lwrl;->a:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast v0, Lnyp;

    .line 98
    .line 99
    if-nez v0, :cond_2

    .line 100
    .line 101
    invoke-virtual {p0}, Lmbe;->close()V

    .line 102
    .line 103
    .line 104
    :cond_2
    return-object v0

    .line 105
    :cond_3
    iget-object v0, p0, Lmbe;->b:Lmbf;

    .line 106
    .line 107
    sget-object v2, Lufj;->bF:Lufj;

    .line 108
    .line 109
    invoke-virtual {v0, v2}, Lmbf;->b(Lufj;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0}, Lmbe;->close()V

    .line 113
    .line 114
    .line 115
    check-cast v1, Lcom/google/android/gms/common/api/Status;

    .line 116
    .line 117
    const-string p0, "onIteratorNextFailure"

    .line 118
    .line 119
    iget-object v0, v0, Lmbf;->f:Ljava/lang/String;

    .line 120
    .line 121
    invoke-static {p0, v0, v1}, Lmbf;->c(Ljava/lang/String;Ljava/lang/String;Lcom/google/android/gms/common/api/Status;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    new-array v0, v4, [Ljava/lang/Object;

    .line 126
    .line 127
    invoke-static {v3, p0, v0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    throw p0

    .line 132
    :catch_0
    iget-object v0, p0, Lmbe;->b:Lmbf;

    .line 133
    .line 134
    sget-object v1, Lufj;->bE:Lufj;

    .line 135
    .line 136
    invoke-virtual {v0, v1}, Lmbf;->b(Lufj;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {p0}, Lmbe;->close()V

    .line 140
    .line 141
    .line 142
    new-array p0, v4, [Ljava/lang/Object;

    .line 143
    .line 144
    const-string v0, "next() failed due to dead process"

    .line 145
    .line 146
    invoke-static {v3, v0, p0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    throw p0

    .line 151
    :catch_1
    iget-object v0, p0, Lmbe;->b:Lmbf;

    .line 152
    .line 153
    sget-object v1, Lufj;->bG:Lufj;

    .line 154
    .line 155
    invoke-virtual {v0, v1}, Lmbf;->b(Lufj;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {p0}, Lmbe;->close()V

    .line 159
    .line 160
    .line 161
    iget-wide v0, v0, Lmbf;->i:J

    .line 162
    .line 163
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    const/4 v0, 0x1

    .line 168
    new-array v0, v0, [Ljava/lang/Object;

    .line 169
    .line 170
    aput-object p0, v0, v4

    .line 171
    .line 172
    const-string p0, "next() timed out (%ss)"

    .line 173
    .line 174
    invoke-static {v3, p0, v0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    throw p0

    .line 179
    :catch_2
    move-exception p0

    .line 180
    new-instance v0, Lycx;

    .line 181
    .line 182
    invoke-direct {v0, p0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 183
    .line 184
    .line 185
    throw v0

    .line 186
    :catch_3
    move-exception v0

    .line 187
    instance-of v1, v0, Landroid/os/DeadObjectException;

    .line 188
    .line 189
    if-eqz v1, :cond_4

    .line 190
    .line 191
    sget-object v1, Lufj;->bE:Lufj;

    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_4
    sget-object v1, Lufj;->bC:Lufj;

    .line 195
    .line 196
    :goto_1
    iget-object v2, p0, Lmbe;->b:Lmbf;

    .line 197
    .line 198
    invoke-virtual {v2, v1}, Lmbf;->b(Lufj;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {p0}, Lmbe;->close()V

    .line 202
    .line 203
    .line 204
    new-array p0, v4, [Ljava/lang/Object;

    .line 205
    .line 206
    const-string v1, "Failed to call next()"

    .line 207
    .line 208
    invoke-static {v3, v0, v1, p0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->c(ILjava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    throw p0
.end method

.method public final close()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lmbe;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lmbe;->c:Z

    .line 7
    .line 8
    iget-object v0, p0, Lmbe;->d:Llvn;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Lmbe;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iget-object v1, p0, Lmbe;->b:Lmbf;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v0, v1, Lmbf;->d:Llug;

    .line 23
    .line 24
    sget-object v2, Lufj;->bq:Lufj;

    .line 25
    .line 26
    iget-object v1, v1, Lmbf;->e:Ljava/lang/String;

    .line 27
    .line 28
    invoke-interface {v0, v2, v1}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object v0, v1, Lmbf;->d:Llug;

    .line 33
    .line 34
    sget-object v2, Lufj;->bp:Lufj;

    .line 35
    .line 36
    iget-object v1, v1, Lmbf;->e:Ljava/lang/String;

    .line 37
    .line 38
    invoke-interface {v0, v2, v1}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    :goto_0
    :try_start_0
    iget-object v0, p0, Lmbe;->b:Lmbf;

    .line 42
    .line 43
    iget-object v1, v0, Lmbf;->d:Llug;

    .line 44
    .line 45
    iget-object v0, v0, Lmbf;->g:Lxxl;

    .line 46
    .line 47
    const/4 v2, 0x4

    .line 48
    invoke-interface {v1, v2, v0}, Llug;->j(ILxxl;)Lmab;

    .line 49
    .line 50
    .line 51
    move-result-object v0
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    :try_start_1
    invoke-direct {p0}, Lmbe;->b()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 53
    .line 54
    .line 55
    :try_start_2
    invoke-virtual {v0}, Lmab;->close()V
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_0

    .line 56
    .line 57
    .line 58
    goto :goto_3

    .line 59
    :catchall_0
    move-exception v1

    .line 60
    :try_start_3
    invoke-virtual {v0}, Lmab;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :catchall_1
    move-exception v0

    .line 65
    :try_start_4
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 66
    .line 67
    .line 68
    :goto_1
    throw v1
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_0

    .line 69
    :catch_0
    move-exception v0

    .line 70
    instance-of v1, v0, Landroid/os/DeadObjectException;

    .line 71
    .line 72
    if-eqz v1, :cond_2

    .line 73
    .line 74
    sget-object v1, Lufj;->bK:Lufj;

    .line 75
    .line 76
    goto :goto_2

    .line 77
    :cond_2
    sget-object v1, Lufj;->bI:Lufj;

    .line 78
    .line 79
    :goto_2
    iget-object v2, p0, Lmbe;->b:Lmbf;

    .line 80
    .line 81
    invoke-virtual {v2, v1}, Lmbf;->b(Lufj;)V

    .line 82
    .line 83
    .line 84
    iget-object v1, v2, Lmbf;->c:Luey;

    .line 85
    .line 86
    const-string v2, "Exception during call to IExampleStoreIterator.close"

    .line 87
    .line 88
    invoke-virtual {v1, v0, v2}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    :goto_3
    iget-object v0, p0, Lmbe;->e:Landroid/content/ServiceConnection;

    .line 92
    .line 93
    if-eqz v0, :cond_3

    .line 94
    .line 95
    iget-object p0, p0, Lmbe;->b:Lmbf;

    .line 96
    .line 97
    iget-object p0, p0, Lmbf;->a:Landroid/content/Context;

    .line 98
    .line 99
    invoke-virtual {p0, v0}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V

    .line 100
    .line 101
    .line 102
    :cond_3
    return-void
.end method
