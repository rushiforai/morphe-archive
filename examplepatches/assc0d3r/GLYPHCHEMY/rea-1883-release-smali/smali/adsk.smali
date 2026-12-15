.class public final Ladsk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field private b:I

.field private c:Ljava/util/concurrent/ExecutorService;

.field private final d:Ljava/util/ArrayDeque;

.field private final e:Ljava/util/ArrayDeque;

.field private final f:Ljava/util/ArrayDeque;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x40

    .line 5
    .line 6
    iput v0, p0, Ladsk;->b:I

    .line 7
    .line 8
    const/4 v0, 0x5

    .line 9
    iput v0, p0, Ladsk;->a:I

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayDeque;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ladsk;->d:Ljava/util/ArrayDeque;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayDeque;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Ladsk;->e:Ljava/util/ArrayDeque;

    .line 24
    .line 25
    new-instance v0, Ljava/util/ArrayDeque;

    .line 26
    .line 27
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Ladsk;->f:Ljava/util/ArrayDeque;

    .line 31
    .line 32
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/ExecutorService;)V
    .locals 0

    .line 33
    invoke-direct {p0}, Ladsk;-><init>()V

    iput-object p1, p0, Ladsk;->c:Ljava/util/concurrent/ExecutorService;

    return-void
.end method


# virtual methods
.method public final declared-synchronized a()I
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Ladsk;->b:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final declared-synchronized b()Ljava/util/concurrent/ExecutorService;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ladsk;->c:Ljava/util/concurrent/ExecutorService;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Ljava/util/concurrent/ThreadPoolExecutor;

    .line 7
    .line 8
    sget-object v5, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 9
    .line 10
    new-instance v6, Ljava/util/concurrent/SynchronousQueue;

    .line 11
    .line 12
    invoke-direct {v6}, Ljava/util/concurrent/SynchronousQueue;-><init>()V

    .line 13
    .line 14
    .line 15
    sget-object v1, Ladtq;->b:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v7, Ladtp;

    .line 22
    .line 23
    const-string v2, " Dispatcher"

    .line 24
    .line 25
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    const/4 v2, 0x0

    .line 30
    invoke-direct {v7, v1, v2}, Ladtp;-><init>(Ljava/lang/String;Z)V

    .line 31
    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    const v2, 0x7fffffff

    .line 35
    .line 36
    .line 37
    const-wide/16 v3, 0x3c

    .line 38
    .line 39
    invoke-direct/range {v0 .. v7}, Ljava/util/concurrent/ThreadPoolExecutor;-><init>(IIJLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/BlockingQueue;Ljava/util/concurrent/ThreadFactory;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Ladsk;->c:Ljava/util/concurrent/ExecutorService;

    .line 43
    .line 44
    :cond_0
    iget-object v0, p0, Ladsk;->c:Ljava/util/concurrent/ExecutorService;

    .line 45
    .line 46
    if-nez v0, :cond_1

    .line 47
    .line 48
    invoke-static {}, Lacyo;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 49
    .line 50
    .line 51
    :cond_1
    monitor-exit p0

    .line 52
    return-object v0

    .line 53
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    throw v0

    .line 55
    :catchall_0
    move-exception v0

    .line 56
    goto :goto_0
.end method

.method public final c(Ladus;Laduv;Ladus;)V
    .locals 7

    .line 1
    sget-object v0, Ladtq;->a:Ljava/util/TimeZone;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladsk;->b()Ljava/util/concurrent/ExecutorService;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/concurrent/ExecutorService;->isShutdown()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    monitor-enter p0

    .line 12
    if-eqz p2, :cond_0

    .line 13
    .line 14
    :try_start_0
    iget-object v1, p0, Ladsk;->f:Ljava/util/ArrayDeque;

    .line 15
    .line 16
    invoke-virtual {v1, p2}, Ljava/util/ArrayDeque;->remove(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    const-string p1, "Call wasn\'t in-flight!"

    .line 23
    .line 24
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 25
    .line 26
    invoke-direct {p2, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p2

    .line 30
    :cond_0
    if-eqz p3, :cond_1

    .line 31
    .line 32
    iget-object v1, p3, Ladus;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 35
    .line 36
    .line 37
    iget-object v1, p0, Ladsk;->e:Ljava/util/ArrayDeque;

    .line 38
    .line 39
    invoke-virtual {v1, p3}, Ljava/util/ArrayDeque;->remove(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-nez v1, :cond_1

    .line 44
    .line 45
    const-string p1, "Call wasn\'t in-flight!"

    .line 46
    .line 47
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    invoke-direct {p2, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p2

    .line 53
    :cond_1
    const/4 v1, 0x0

    .line 54
    if-eqz p1, :cond_5

    .line 55
    .line 56
    iget-object v2, p0, Ladsk;->d:Ljava/util/ArrayDeque;

    .line 57
    .line 58
    invoke-virtual {v2, p1}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1}, Ladus;->a()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    iget-object v4, p0, Ladsk;->e:Ljava/util/ArrayDeque;

    .line 66
    .line 67
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object v4

    .line 71
    const-string v5, "iterator(...)"

    .line 72
    .line 73
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result v5

    .line 80
    if-eqz v5, :cond_2

    .line 81
    .line 82
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v5

    .line 86
    check-cast v5, Ladus;

    .line 87
    .line 88
    invoke-virtual {v5}, Ladus;->a()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    invoke-static {v6, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    if-nez v6, :cond_4

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_2
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    const-string v4, "iterator(...)"

    .line 104
    .line 105
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 109
    .line 110
    .line 111
    move-result v4

    .line 112
    if-eqz v4, :cond_3

    .line 113
    .line 114
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v4

    .line 118
    move-object v5, v4

    .line 119
    check-cast v5, Ladus;

    .line 120
    .line 121
    invoke-virtual {v5}, Ladus;->a()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    invoke-static {v4, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    if-nez v4, :cond_4

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_3
    move-object v5, v1

    .line 133
    :cond_4
    if-eqz v5, :cond_5

    .line 134
    .line 135
    iget-object v2, v5, Ladus;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 136
    .line 137
    iput-object v2, p1, Ladus;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 138
    .line 139
    :cond_5
    if-nez p2, :cond_6

    .line 140
    .line 141
    if-eqz p3, :cond_8

    .line 142
    .line 143
    :cond_6
    if-nez v0, :cond_7

    .line 144
    .line 145
    iget-object p2, p0, Ladsk;->e:Ljava/util/ArrayDeque;

    .line 146
    .line 147
    invoke-virtual {p2}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 148
    .line 149
    .line 150
    move-result p2

    .line 151
    if-eqz p2, :cond_8

    .line 152
    .line 153
    :cond_7
    iget-object p2, p0, Ladsk;->f:Ljava/util/ArrayDeque;

    .line 154
    .line 155
    invoke-virtual {p2}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 156
    .line 157
    .line 158
    :cond_8
    if-eqz v0, :cond_9

    .line 159
    .line 160
    iget-object p2, p0, Ladsk;->d:Ljava/util/ArrayDeque;

    .line 161
    .line 162
    invoke-static {p2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 163
    .line 164
    .line 165
    move-result-object p3

    .line 166
    invoke-virtual {p2}, Ljava/util/ArrayDeque;->clear()V

    .line 167
    .line 168
    .line 169
    if-nez p3, :cond_c

    .line 170
    .line 171
    const-string p2, "callsToExecute"

    .line 172
    .line 173
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    goto :goto_3

    .line 177
    :cond_9
    new-instance p3, Ljava/util/ArrayList;

    .line 178
    .line 179
    invoke-direct {p3}, Ljava/util/ArrayList;-><init>()V

    .line 180
    .line 181
    .line 182
    iget-object p2, p0, Ladsk;->d:Ljava/util/ArrayDeque;

    .line 183
    .line 184
    invoke-virtual {p2}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    .line 185
    .line 186
    .line 187
    move-result-object p2

    .line 188
    const-string v2, "iterator(...)"

    .line 189
    .line 190
    invoke-static {p2, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    if-eqz v2, :cond_c

    .line 198
    .line 199
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    check-cast v2, Ladus;

    .line 204
    .line 205
    iget-object v3, p0, Ladsk;->e:Ljava/util/ArrayDeque;

    .line 206
    .line 207
    invoke-virtual {v3}, Ljava/util/ArrayDeque;->size()I

    .line 208
    .line 209
    .line 210
    move-result v4

    .line 211
    iget v5, p0, Ladsk;->b:I

    .line 212
    .line 213
    if-ge v4, v5, :cond_c

    .line 214
    .line 215
    iget-object v4, v2, Ladus;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 216
    .line 217
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 218
    .line 219
    .line 220
    move-result v4

    .line 221
    iget v5, p0, Ladsk;->a:I

    .line 222
    .line 223
    if-ge v4, v5, :cond_b

    .line 224
    .line 225
    invoke-interface {p2}, Ljava/util/Iterator;->remove()V

    .line 226
    .line 227
    .line 228
    iget-object v4, v2, Ladus;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 229
    .line 230
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 231
    .line 232
    .line 233
    if-nez v2, :cond_a

    .line 234
    .line 235
    invoke-static {}, Lacyo;->g()V

    .line 236
    .line 237
    .line 238
    :cond_a
    invoke-interface {p3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 239
    .line 240
    .line 241
    invoke-virtual {v3, v2}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 242
    .line 243
    .line 244
    :cond_b
    goto :goto_2

    .line 245
    :cond_c
    :goto_3
    monitor-exit p0

    .line 246
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 247
    .line 248
    .line 249
    move-result p2

    .line 250
    const/4 v2, 0x1

    .line 251
    const/4 v3, 0x0

    .line 252
    move v4, v3

    .line 253
    :goto_4
    if-ge v4, p2, :cond_f

    .line 254
    .line 255
    invoke-interface {p3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v5

    .line 259
    check-cast v5, Ladus;

    .line 260
    .line 261
    if-ne v5, p1, :cond_d

    .line 262
    .line 263
    move v2, v3

    .line 264
    goto :goto_5

    .line 265
    :cond_d
    iget-object v6, v5, Ladus;->b:Laduv;

    .line 266
    .line 267
    iget-object v6, v6, Laduv;->c:Ladso;

    .line 268
    .line 269
    :goto_5
    if-eqz v0, :cond_e

    .line 270
    .line 271
    invoke-virtual {v5, v1}, Ladus;->c(Ljava/util/concurrent/RejectedExecutionException;)V

    .line 272
    .line 273
    .line 274
    goto :goto_6

    .line 275
    :cond_e
    invoke-virtual {p0}, Ladsk;->b()Ljava/util/concurrent/ExecutorService;

    .line 276
    .line 277
    .line 278
    move-result-object v6

    .line 279
    invoke-virtual {v5, v6}, Ladus;->b(Ljava/util/concurrent/ExecutorService;)V

    .line 280
    .line 281
    .line 282
    :goto_6
    add-int/lit8 v4, v4, 0x1

    .line 283
    .line 284
    goto :goto_4

    .line 285
    :cond_f
    if-eqz v2, :cond_10

    .line 286
    .line 287
    if-eqz p1, :cond_10

    .line 288
    .line 289
    iget-object p0, p1, Ladus;->b:Laduv;

    .line 290
    .line 291
    iget-object p0, p0, Laduv;->c:Ladso;

    .line 292
    .line 293
    :cond_10
    return-void

    .line 294
    :catchall_0
    move-exception p1

    .line 295
    monitor-exit p0

    .line 296
    throw p1
.end method

.method public final declared-synchronized d(Laduv;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ladsk;->f:Ljava/util/ArrayDeque;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z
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
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method
