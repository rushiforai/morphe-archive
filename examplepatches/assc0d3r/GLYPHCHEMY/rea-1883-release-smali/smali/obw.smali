.class public final Lobw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final b:Lobw;

.field private static final c:Lxhg;


# instance fields
.field private final d:Ljava/util/Set;

.field private final e:Ljava/util/Set;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/dumpable/DumpableObjectManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lobw;->c:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x4

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lobw;->a:Lj$/time/Duration;

    .line 16
    .line 17
    new-instance v0, Lobw;

    .line 18
    .line 19
    invoke-direct {v0}, Lobw;-><init>()V

    .line 20
    .line 21
    .line 22
    sput-object v0, Lobw;->b:Lobw;

    .line 23
    .line 24
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/WeakHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    invoke-static {v0}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lobw;->d:Ljava/util/Set;

    .line 14
    .line 15
    new-instance v0, Ljava/util/HashSet;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lobw;->e:Ljava/util/Set;

    .line 21
    .line 22
    return-void
.end method

.method private static e(Landroid/util/Printer;Landroid/util/Printer;Lobz;Lj$/time/Instant;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p0, p2}, Lobx;->b(Landroid/util/Printer;Lobz;)V

    .line 2
    .line 3
    .line 4
    invoke-interface {p1, p4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 5
    .line 6
    .line 7
    invoke-static {p0, p2, p3}, Lobx;->a(Landroid/util/Printer;Lobz;Lj$/time/Instant;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method private static f(Ljava/util/List;Lj$/time/Duration;)V
    .locals 7

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Lobu;

    .line 25
    .line 26
    iget-object v1, v1, Lobu;->b:Lycb;

    .line 27
    .line 28
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    :try_start_0
    invoke-static {v0}, Lxku;->ao(Ljava/lang/Iterable;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 41
    .line 42
    check-cast p0, Lxzq;

    .line 43
    .line 44
    invoke-virtual {p0, v0, v1, p1}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0

    .line 45
    .line 46
    .line 47
    goto :goto_2

    .line 48
    :catch_0
    move-exception v0

    .line 49
    goto :goto_1

    .line 50
    :catch_1
    move-exception v0

    .line 51
    goto :goto_1

    .line 52
    :catch_2
    move-exception v0

    .line 53
    :goto_1
    move-object p0, v0

    .line 54
    move-object v6, p0

    .line 55
    sget-object p0, Lobw;->c:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/16 v4, 0x11b

    .line 62
    .line 63
    const-string v5, "DumpableObjectManager.java"

    .line 64
    .line 65
    const-string v1, "Failed to get background dumps"

    .line 66
    .line 67
    const-string v2, "com/google/android/libraries/inputmethod/dumpable/DumpableObjectManager"

    .line 68
    .line 69
    const-string v3, "waitForFutures"

    .line 70
    .line 71
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    :goto_2
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(Lobz;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lobw;->d:Ljava/util/Set;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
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

.method public final declared-synchronized b(Ljava/util/function/Supplier;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lobw;->e:Ljava/util/Set;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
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

.method public final declared-synchronized c(Lobz;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lobw;->d:Ljava/util/Set;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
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

.method public final d(Loby;Landroid/util/Printer;Lyce;Lj$/time/Duration;)V
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    monitor-enter p0

    .line 12
    :try_start_0
    new-instance v4, Ljava/util/ArrayList;

    .line 13
    .line 14
    iget-object v5, v1, Lobw;->d:Ljava/util/Set;

    .line 15
    .line 16
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 17
    .line 18
    .line 19
    iget-object v5, v1, Lobw;->e:Ljava/util/Set;

    .line 20
    .line 21
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v6

    .line 29
    if-eqz v6, :cond_0

    .line 30
    .line 31
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    invoke-static {v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Supplier;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    invoke-static {v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    check-cast v6, Lobz;

    .line 44
    .line 45
    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    new-instance v1, Lnve;

    .line 51
    .line 52
    const/4 v5, 0x7

    .line 53
    invoke-direct {v1, v5}, Lnve;-><init>(I)V

    .line 54
    .line 55
    .line 56
    invoke-static {v1}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-static {v4, v1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 61
    .line 62
    .line 63
    new-instance v1, Ljava/util/ArrayList;

    .line 64
    .line 65
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 66
    .line 67
    .line 68
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 69
    .line 70
    .line 71
    move-result v5

    .line 72
    const/4 v6, 0x0

    .line 73
    move v7, v6

    .line 74
    :goto_1
    if-ge v7, v5, :cond_2

    .line 75
    .line 76
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v8

    .line 80
    check-cast v8, Lobz;

    .line 81
    .line 82
    invoke-interface {v8}, Lobz;->supportDumpOnWorkerThread()Z

    .line 83
    .line 84
    .line 85
    move-result v9

    .line 86
    if-eqz v9, :cond_1

    .line 87
    .line 88
    new-instance v9, Lobu;

    .line 89
    .line 90
    new-instance v10, Lkfv;

    .line 91
    .line 92
    const/16 v11, 0x9

    .line 93
    .line 94
    const/4 v12, 0x0

    .line 95
    invoke-direct {v10, v0, v8, v11, v12}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 96
    .line 97
    .line 98
    move-object/from16 v11, p3

    .line 99
    .line 100
    invoke-interface {v11, v10}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 101
    .line 102
    .line 103
    move-result-object v10

    .line 104
    invoke-direct {v9, v8, v10}, Lobu;-><init>(Lobz;Lycb;)V

    .line 105
    .line 106
    .line 107
    invoke-interface {v1, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    :cond_1
    add-int/lit8 v7, v7, 0x1

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_2
    new-instance v5, Loca;

    .line 114
    .line 115
    invoke-direct {v5, v2}, Loca;-><init>(Landroid/util/Printer;)V

    .line 116
    .line 117
    .line 118
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 119
    .line 120
    .line 121
    move-result v7

    .line 122
    move v8, v6

    .line 123
    move v9, v8

    .line 124
    move v10, v9

    .line 125
    :goto_2
    if-ge v8, v7, :cond_5

    .line 126
    .line 127
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v11

    .line 131
    check-cast v11, Lobz;

    .line 132
    .line 133
    invoke-interface {v11}, Lobz;->supportDumpOnWorkerThread()Z

    .line 134
    .line 135
    .line 136
    move-result v12

    .line 137
    if-nez v12, :cond_4

    .line 138
    .line 139
    invoke-static {v0, v2, v5, v11}, Lobx;->d(Loby;Landroid/util/Printer;Landroid/util/Printer;Lobz;)Z

    .line 140
    .line 141
    .line 142
    move-result v11

    .line 143
    if-eqz v11, :cond_3

    .line 144
    .line 145
    add-int/lit8 v10, v10, 0x1

    .line 146
    .line 147
    goto :goto_3

    .line 148
    :cond_3
    add-int/lit8 v9, v9, 0x1

    .line 149
    .line 150
    :cond_4
    :goto_3
    add-int/lit8 v8, v8, 0x1

    .line 151
    .line 152
    goto :goto_2

    .line 153
    :cond_5
    move-object/from16 v8, p4

    .line 154
    .line 155
    invoke-static {v1, v8}, Lobw;->f(Ljava/util/List;Lj$/time/Duration;)V

    .line 156
    .line 157
    .line 158
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 159
    .line 160
    .line 161
    move-result v4

    .line 162
    move v7, v6

    .line 163
    :goto_4
    const/4 v0, 0x1

    .line 164
    if-ge v7, v4, :cond_9

    .line 165
    .line 166
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v8

    .line 170
    check-cast v8, Lobu;

    .line 171
    .line 172
    iget-object v11, v8, Lobu;->a:Lobz;

    .line 173
    .line 174
    iget-object v8, v8, Lobu;->b:Lycb;

    .line 175
    .line 176
    invoke-interface {v8}, Lycb;->isDone()Z

    .line 177
    .line 178
    .line 179
    move-result v12

    .line 180
    const-string v19, "DumpableObjectManager.java"

    .line 181
    .line 182
    if-eqz v12, :cond_7

    .line 183
    .line 184
    :try_start_1
    invoke-static {v8}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    check-cast v0, Lobt;

    .line 189
    .line 190
    iget-object v8, v0, Lobt;->a:Ljava/lang/String;

    .line 191
    .line 192
    invoke-interface {v2, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    iget-boolean v0, v0, Lobt;->b:Z
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 196
    .line 197
    if-eqz v0, :cond_8

    .line 198
    .line 199
    add-int/lit8 v10, v10, 0x1

    .line 200
    .line 201
    goto :goto_6

    .line 202
    :catch_0
    move-exception v0

    .line 203
    goto :goto_5

    .line 204
    :catch_1
    move-exception v0

    .line 205
    :goto_5
    move-object/from16 v20, v0

    .line 206
    .line 207
    add-int/lit8 v9, v9, 0x1

    .line 208
    .line 209
    sget-object v0, Lobw;->c:Lxhg;

    .line 210
    .line 211
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 212
    .line 213
    .line 214
    move-result-object v13

    .line 215
    invoke-interface {v11}, Lobz;->getDumpableTag()Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v15

    .line 219
    const-string v16, "com/google/android/libraries/inputmethod/dumpable/DumpableObjectManager"

    .line 220
    .line 221
    const-string v17, "dump"

    .line 222
    .line 223
    const-string v14, "Failed to dump %s in background"

    .line 224
    .line 225
    const/16 v18, 0xb4

    .line 226
    .line 227
    invoke-static/range {v13 .. v20}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual/range {v20 .. v20}, Ljava/lang/Exception;->getCause()Ljava/lang/Throwable;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    if-eqz v0, :cond_6

    .line 235
    .line 236
    invoke-virtual/range {v20 .. v20}, Ljava/lang/Exception;->getCause()Ljava/lang/Throwable;

    .line 237
    .line 238
    .line 239
    move-result-object v20

    .line 240
    :cond_6
    invoke-static/range {v20 .. v20}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    const-string v8, "Background dump failed: "

    .line 249
    .line 250
    invoke-virtual {v8, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    invoke-static {v2, v5, v11, v3, v0}, Lobw;->e(Landroid/util/Printer;Landroid/util/Printer;Lobz;Lj$/time/Instant;Ljava/lang/String;)V

    .line 255
    .line 256
    .line 257
    goto :goto_6

    .line 258
    :cond_7
    move-object/from16 v12, v19

    .line 259
    .line 260
    invoke-interface {v8, v0}, Lycb;->cancel(Z)Z

    .line 261
    .line 262
    .line 263
    sget-object v0, Lobw;->c:Lxhg;

    .line 264
    .line 265
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    check-cast v0, Lxhd;

    .line 270
    .line 271
    const-string v8, "com/google/android/libraries/inputmethod/dumpable/DumpableObjectManager"

    .line 272
    .line 273
    const-string v13, "dump"

    .line 274
    .line 275
    const/16 v14, 0xc0

    .line 276
    .line 277
    invoke-interface {v0, v8, v13, v14, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Lxhd;

    .line 282
    .line 283
    invoke-interface {v11}, Lobz;->getDumpableTag()Ljava/lang/String;

    .line 284
    .line 285
    .line 286
    move-result-object v8

    .line 287
    const-string v12, "Timed out waiting for %s to dump in background"

    .line 288
    .line 289
    invoke-interface {v0, v12, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    const-string v0, "Background dump timed out"

    .line 293
    .line 294
    invoke-static {v2, v5, v11, v3, v0}, Lobw;->e(Landroid/util/Printer;Landroid/util/Printer;Lobz;Lj$/time/Instant;Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    :cond_8
    add-int/lit8 v9, v9, 0x1

    .line 298
    .line 299
    :goto_6
    add-int/lit8 v7, v7, 0x1

    .line 300
    .line 301
    goto/16 :goto_4

    .line 302
    .line 303
    :cond_9
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    const/4 v5, 0x4

    .line 308
    new-array v5, v5, [Ljava/lang/Object;

    .line 309
    .line 310
    aput-object v4, v5, v6

    .line 311
    .line 312
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 313
    .line 314
    .line 315
    move-result-object v4

    .line 316
    aput-object v4, v5, v0

    .line 317
    .line 318
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 319
    .line 320
    .line 321
    move-result v0

    .line 322
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    const/4 v1, 0x2

    .line 327
    aput-object v0, v5, v1

    .line 328
    .line 329
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    invoke-static {v3, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 334
    .line 335
    .line 336
    move-result-object v0

    .line 337
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 338
    .line 339
    .line 340
    move-result-wide v0

    .line 341
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    const/4 v1, 0x3

    .line 346
    aput-object v0, v5, v1

    .line 347
    .line 348
    const-string v0, "Dumped objects: %d, failures: %d, (background: %d), duration: %dms\n"

    .line 349
    .line 350
    invoke-static {v2, v0, v5}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 351
    .line 352
    .line 353
    return-void

    .line 354
    :goto_7
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 355
    throw v0

    .line 356
    :catchall_0
    move-exception v0

    .line 357
    goto :goto_7
.end method
