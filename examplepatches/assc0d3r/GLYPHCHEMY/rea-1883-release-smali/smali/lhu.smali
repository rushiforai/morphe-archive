.class public final Llhu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic b:I

.field private static final c:Lcom/google/android/gms/common/api/Status;


# instance fields
.field public final a:Llhq;

.field private final d:Ljava/util/concurrent/locks/ReadWriteLock;

.field private volatile e:Landroid/os/Handler;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "Batch event failed."

    .line 7
    .line 8
    invoke-direct {v0, v1, v3, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Llhu;->c:Lcom/google/android/gms/common/api/Status;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Llhq;

    .line 5
    .line 6
    invoke-direct {v0}, Llhq;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Llhu;->a:Llhq;

    .line 10
    .line 11
    new-instance v0, Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Llhu;->d:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 17
    .line 18
    return-void
.end method

.method private static e(Ljava/util/List;)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    check-cast p0, Llhr;

    .line 7
    .line 8
    iget-boolean p0, p0, Llhr;->c:Z

    .line 9
    .line 10
    return p0
.end method


# virtual methods
.method public final a(Llhi;)Landroid/os/Handler;
    .locals 2

    .line 1
    iget-object p1, p1, Llmj;->b:Landroid/os/Looper;

    .line 2
    .line 3
    iget-object v0, p0, Llhu;->e:Landroid/os/Handler;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    if-eq v1, p1, :cond_3

    .line 12
    .line 13
    :cond_0
    monitor-enter p0

    .line 14
    :try_start_0
    iget-object v0, p0, Llhu;->e:Landroid/os/Handler;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    if-eq v1, p1, :cond_2

    .line 23
    .line 24
    :cond_1
    new-instance v0, Lmbs;

    .line 25
    .line 26
    invoke-direct {v0, p1}, Lmbs;-><init>(Landroid/os/Looper;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Llhu;->e:Landroid/os/Handler;

    .line 30
    .line 31
    :cond_2
    monitor-exit p0

    .line 32
    :cond_3
    return-object v0

    .line 33
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    throw p1

    .line 35
    :catchall_0
    move-exception p1

    .line 36
    goto :goto_0
.end method

.method public final b(Ljava/util/concurrent/atomic/AtomicBoolean;Landroid/os/Handler;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/String;Llhi;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 3
    .line 4
    .line 5
    move-result p1

    .line 6
    if-nez p1, :cond_1

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    invoke-virtual {p3, p1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Ljava/lang/Runnable;

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p2, p1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    invoke-virtual {p0, p5, p4}, Llhu;->c(Llhi;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-object p0, p5, Llmj;->a:Landroid/content/Context;

    .line 25
    .line 26
    const/16 p1, 0x407

    .line 27
    .line 28
    invoke-static {p0, p4, p1}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method

.method public final c(Llhi;Ljava/lang/String;)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v6, p1

    .line 4
    .line 5
    move-object/from16 v5, p2

    .line 6
    .line 7
    iget-object v0, v1, Llhu;->d:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/concurrent/locks/ReadWriteLock;->readLock()Ljava/util/concurrent/locks/Lock;

    .line 10
    .line 11
    .line 12
    move-result-object v7

    .line 13
    invoke-interface {v7}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 14
    .line 15
    .line 16
    :goto_0
    :try_start_0
    iget-object v0, v1, Llhu;->a:Llhq;

    .line 17
    .line 18
    iget-object v2, v6, Llmj;->a:Landroid/content/Context;

    .line 19
    .line 20
    new-instance v8, Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 23
    .line 24
    .line 25
    sget-object v3, Labvq;->a:Labvq;

    .line 26
    .line 27
    iget-object v3, v3, Labvq;->b:Labvr;

    .line 28
    .line 29
    sget-object v3, Labvr;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 30
    .line 31
    const/4 v4, 0x5

    .line 32
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    if-nez v3, :cond_0

    .line 37
    .line 38
    sget-object v3, Labvr;->a:Lvfc;

    .line 39
    .line 40
    const-string v9, "45735492"

    .line 41
    .line 42
    const-wide/32 v10, 0x80000

    .line 43
    .line 44
    .line 45
    invoke-virtual {v3, v4, v9, v10, v11}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    :cond_0
    check-cast v3, Lvem;

    .line 50
    .line 51
    invoke-virtual {v3, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 52
    .line 53
    .line 54
    move-result-wide v3

    .line 55
    iget-object v9, v0, Llhq;->a:Ljava/lang/Object;

    .line 56
    .line 57
    monitor-enter v9
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 58
    :try_start_1
    iget-object v10, v0, Llhq;->c:Ljava/util/Queue;

    .line 59
    .line 60
    invoke-interface {v10}, Ljava/util/Queue;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result v11

    .line 64
    const/4 v12, 0x1

    .line 65
    if-nez v11, :cond_2

    .line 66
    .line 67
    invoke-interface {v10}, Ljava/util/Queue;->remove()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    check-cast v0, Llhr;

    .line 72
    .line 73
    invoke-interface {v10}, Ljava/util/Queue;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    if-eqz v3, :cond_1

    .line 78
    .line 79
    new-instance v3, Llhr;

    .line 80
    .line 81
    iget-object v4, v0, Llhr;->a:Llgy;

    .line 82
    .line 83
    iget-object v0, v0, Llhr;->b:Llkm;

    .line 84
    .line 85
    invoke-direct {v3, v4, v0, v12, v12}, Llhr;-><init>(Llgy;Llkm;ZZ)V

    .line 86
    .line 87
    .line 88
    move-object v0, v3

    .line 89
    :cond_1
    invoke-interface {v8, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    monitor-exit v9

    .line 93
    goto :goto_2

    .line 94
    :cond_2
    const-wide/16 v10, 0x0

    .line 95
    .line 96
    :goto_1
    iget-object v13, v0, Llhq;->b:Ljava/util/Queue;

    .line 97
    .line 98
    invoke-interface {v13}, Ljava/util/Queue;->isEmpty()Z

    .line 99
    .line 100
    .line 101
    move-result v14

    .line 102
    if-nez v14, :cond_4

    .line 103
    .line 104
    invoke-interface {v13}, Ljava/util/Queue;->element()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v14

    .line 108
    check-cast v14, Llhr;

    .line 109
    .line 110
    iget-object v14, v14, Llhr;->a:Llgy;

    .line 111
    .line 112
    iget-object v14, v14, Llgy;->b:[B

    .line 113
    .line 114
    array-length v14, v14

    .line 115
    int-to-long v14, v14

    .line 116
    add-long/2addr v10, v14

    .line 117
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 118
    .line 119
    .line 120
    move-result v14

    .line 121
    if-nez v14, :cond_3

    .line 122
    .line 123
    cmp-long v14, v10, v3

    .line 124
    .line 125
    if-gtz v14, :cond_4

    .line 126
    .line 127
    :cond_3
    invoke-interface {v13}, Ljava/util/Queue;->remove()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v13

    .line 131
    check-cast v13, Llhr;

    .line 132
    .line 133
    invoke-interface {v8, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    goto :goto_1

    .line 137
    :cond_4
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    if-eqz v3, :cond_5

    .line 142
    .line 143
    invoke-virtual {v0}, Llhq;->b()V

    .line 144
    .line 145
    .line 146
    :cond_5
    monitor-exit v9
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 147
    :goto_2
    :try_start_2
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 148
    .line 149
    .line 150
    move-result v0

    .line 151
    if-nez v0, :cond_13

    .line 152
    .line 153
    invoke-static {v8}, Llhu;->e(Ljava/util/List;)Z

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    const/4 v9, 0x0

    .line 158
    if-eqz v0, :cond_6

    .line 159
    .line 160
    invoke-interface {v8, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    check-cast v0, Llhr;

    .line 165
    .line 166
    iget-object v0, v0, Llhr;->a:Llgy;

    .line 167
    .line 168
    iget-object v0, v0, Llgy;->a:Llhp;

    .line 169
    .line 170
    invoke-static {v0}, Lotv;->z(Llhp;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    const/16 v3, 0x40a

    .line 175
    .line 176
    invoke-static {v2, v0, v3}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 177
    .line 178
    .line 179
    goto :goto_4

    .line 180
    :cond_6
    const/16 v0, 0x402

    .line 181
    .line 182
    invoke-static {v2, v5, v0}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 183
    .line 184
    .line 185
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 190
    .line 191
    .line 192
    move-result v3

    .line 193
    if-eqz v3, :cond_7

    .line 194
    .line 195
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v3

    .line 199
    check-cast v3, Llhr;

    .line 200
    .line 201
    iget-object v3, v3, Llhr;->a:Llgy;

    .line 202
    .line 203
    iget-object v3, v3, Llgy;->a:Llhp;

    .line 204
    .line 205
    invoke-static {v3}, Lotv;->z(Llhp;)Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v3

    .line 209
    const/16 v4, 0x403

    .line 210
    .line 211
    invoke-static {v2, v3, v4}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 212
    .line 213
    .line 214
    goto :goto_3

    .line 215
    :cond_7
    :goto_4
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    invoke-static {v0}, Lwyx;->f(I)Lwys;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    invoke-static {v0}, Lwyx;->f(I)Lwys;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    invoke-static {v0}, Lwyx;->f(I)Lwys;

    .line 228
    .line 229
    .line 230
    move-result-object v10

    .line 231
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 232
    .line 233
    .line 234
    move-result-object v0

    .line 235
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 236
    .line 237
    .line 238
    move-result v4

    .line 239
    if-eqz v4, :cond_8

    .line 240
    .line 241
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    check-cast v4, Llhr;

    .line 246
    .line 247
    iget-object v11, v4, Llhr;->b:Llkm;

    .line 248
    .line 249
    invoke-virtual {v2, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 250
    .line 251
    .line 252
    iget-object v4, v4, Llhr;->a:Llgy;

    .line 253
    .line 254
    iget-object v11, v4, Llgy;->a:Llhp;

    .line 255
    .line 256
    invoke-virtual {v3, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v10, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    goto :goto_5

    .line 263
    :cond_8
    new-instance v0, Llhs;

    .line 264
    .line 265
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 266
    .line 267
    .line 268
    move-result-object v2

    .line 269
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 270
    .line 271
    .line 272
    move-result-object v3

    .line 273
    invoke-static {v8}, Llhu;->e(Ljava/util/List;)Z

    .line 274
    .line 275
    .line 276
    move-result v4

    .line 277
    invoke-direct/range {v0 .. v6}, Llhs;-><init>(Llhu;Lwyx;Lwyx;ZLjava/lang/String;Llhi;)V

    .line 278
    .line 279
    .line 280
    invoke-static {}, Llhm;->b()Llhm;

    .line 281
    .line 282
    .line 283
    move-result-object v2

    .line 284
    invoke-virtual {v2}, Llhm;->a()Llhe;

    .line 285
    .line 286
    .line 287
    move-result-object v2

    .line 288
    new-instance v3, Llfy;

    .line 289
    .line 290
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    .line 291
    .line 292
    .line 293
    move-result-object v4

    .line 294
    invoke-direct {v3, v4, v2}, Llfy;-><init>(Ljava/util/List;Llhe;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 295
    .line 296
    .line 297
    :try_start_3
    invoke-virtual {v6}, Llmj;->u()Landroid/os/IInterface;

    .line 298
    .line 299
    .line 300
    move-result-object v4

    .line 301
    check-cast v4, Llhl;

    .line 302
    .line 303
    invoke-virtual {v4}, Lemk;->a()Landroid/os/Parcel;

    .line 304
    .line 305
    .line 306
    move-result-object v10

    .line 307
    invoke-static {v10, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 308
    .line 309
    .line 310
    invoke-static {v10, v3}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 311
    .line 312
    .line 313
    const/16 v3, 0x9

    .line 314
    .line 315
    invoke-virtual {v4, v3, v10}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 316
    .line 317
    .line 318
    iget-object v13, v0, Llhs;->f:Llhu;

    .line 319
    .line 320
    iget-object v14, v0, Llhs;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 321
    .line 322
    iget-object v15, v0, Llhs;->e:Landroid/os/Handler;

    .line 323
    .line 324
    iget-object v3, v0, Llhs;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 325
    .line 326
    iget-object v4, v0, Llhs;->c:Ljava/lang/String;

    .line 327
    .line 328
    iget-object v0, v0, Llhs;->d:Llhi;

    .line 329
    .line 330
    move-object/from16 v18, v0

    .line 331
    .line 332
    move-object/from16 v16, v3

    .line 333
    .line 334
    move-object/from16 v17, v4

    .line 335
    .line 336
    invoke-virtual/range {v13 .. v18}, Llhu;->d(Ljava/util/concurrent/atomic/AtomicBoolean;Landroid/os/Handler;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/String;Llhi;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 337
    .line 338
    .line 339
    goto/16 :goto_b

    .line 340
    .line 341
    :catchall_0
    move-exception v0

    .line 342
    :try_start_4
    invoke-static {v8}, Llhu;->e(Ljava/util/List;)Z

    .line 343
    .line 344
    .line 345
    move-result v3

    .line 346
    if-eqz v3, :cond_b

    .line 347
    .line 348
    invoke-interface {v8, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object v3

    .line 352
    check-cast v3, Llhr;

    .line 353
    .line 354
    iget-object v3, v3, Llhr;->a:Llgy;

    .line 355
    .line 356
    iget-object v3, v3, Llgy;->a:Llhp;

    .line 357
    .line 358
    invoke-static {v3}, Lotv;->z(Llhp;)Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    iget-object v4, v6, Llmj;->a:Landroid/content/Context;

    .line 363
    .line 364
    const/16 v10, 0x40c

    .line 365
    .line 366
    invoke-static {v4, v3, v10}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 367
    .line 368
    .line 369
    instance-of v10, v0, Landroid/os/TransactionTooLargeException;

    .line 370
    .line 371
    if-eqz v10, :cond_9

    .line 372
    .line 373
    const-string v10, "BatchingLogger"

    .line 374
    .line 375
    const-string v11, "Failed retry call to logBatchedEvents with TransactionTooLargeException"

    .line 376
    .line 377
    invoke-static {v10, v11, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 378
    .line 379
    .line 380
    const/16 v0, 0x40d

    .line 381
    .line 382
    invoke-static {v4, v3, v0}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 383
    .line 384
    .line 385
    goto :goto_7

    .line 386
    :cond_9
    instance-of v10, v0, Landroid/os/DeadObjectException;

    .line 387
    .line 388
    if-eqz v10, :cond_a

    .line 389
    .line 390
    invoke-virtual {v6}, Llmj;->I()V

    .line 391
    .line 392
    .line 393
    const-string v10, "BatchingLogger"

    .line 394
    .line 395
    const-string v11, "Failed retry call to logBatchedEvents with DeadObjectException"

    .line 396
    .line 397
    invoke-static {v10, v11, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 398
    .line 399
    .line 400
    const/16 v0, 0x412

    .line 401
    .line 402
    invoke-static {v4, v3, v0}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 403
    .line 404
    .line 405
    goto :goto_7

    .line 406
    :cond_a
    const-string v3, "BatchingLogger"

    .line 407
    .line 408
    const-string v4, "Failed retry call to logBatchedEvents"

    .line 409
    .line 410
    invoke-static {v3, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 411
    .line 412
    .line 413
    goto :goto_7

    .line 414
    :cond_b
    iget-object v3, v6, Llmj;->a:Landroid/content/Context;

    .line 415
    .line 416
    const/16 v4, 0x408

    .line 417
    .line 418
    invoke-static {v3, v5, v4}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 419
    .line 420
    .line 421
    new-instance v4, Ljava/lang/StringBuilder;

    .line 422
    .line 423
    const-string v10, "Failed call to logBatchedEvents"

    .line 424
    .line 425
    invoke-direct {v4, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 426
    .line 427
    .line 428
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 429
    .line 430
    .line 431
    move-result v10

    .line 432
    if-ne v10, v12, :cond_c

    .line 433
    .line 434
    const-string v10, ", single event"

    .line 435
    .line 436
    invoke-virtual {v4, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 437
    .line 438
    .line 439
    const/16 v10, 0x413

    .line 440
    .line 441
    invoke-static {v3, v5, v10}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 442
    .line 443
    .line 444
    :cond_c
    instance-of v10, v0, Landroid/os/TransactionTooLargeException;

    .line 445
    .line 446
    if-eqz v10, :cond_d

    .line 447
    .line 448
    const-string v10, ", TransactionTooLargeException"

    .line 449
    .line 450
    invoke-virtual {v4, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 451
    .line 452
    .line 453
    const/16 v10, 0x409

    .line 454
    .line 455
    invoke-static {v3, v5, v10}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 456
    .line 457
    .line 458
    goto :goto_6

    .line 459
    :cond_d
    instance-of v10, v0, Landroid/os/DeadObjectException;

    .line 460
    .line 461
    if-eqz v10, :cond_e

    .line 462
    .line 463
    invoke-virtual {v6}, Llmj;->I()V

    .line 464
    .line 465
    .line 466
    const-string v10, ", DeadObjectException"

    .line 467
    .line 468
    invoke-virtual {v4, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 469
    .line 470
    .line 471
    const/16 v10, 0x411

    .line 472
    .line 473
    invoke-static {v3, v5, v10}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 474
    .line 475
    .line 476
    :cond_e
    :goto_6
    const-string v3, "BatchingLogger"

    .line 477
    .line 478
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 479
    .line 480
    .line 481
    move-result-object v4

    .line 482
    invoke-static {v3, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 483
    .line 484
    .line 485
    :goto_7
    iget-object v0, v2, Llhe;->a:Ljava/util/List;

    .line 486
    .line 487
    if-eqz v0, :cond_f

    .line 488
    .line 489
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 490
    .line 491
    .line 492
    move-result-object v0

    .line 493
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 494
    .line 495
    .line 496
    move-result v2

    .line 497
    if-eqz v2, :cond_f

    .line 498
    .line 499
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object v2

    .line 503
    check-cast v2, Llhn;

    .line 504
    .line 505
    invoke-static {}, Llhm;->b()Llhm;

    .line 506
    .line 507
    .line 508
    move-result-object v3

    .line 509
    invoke-virtual {v3, v2}, Llhm;->c(Llhn;)V

    .line 510
    .line 511
    .line 512
    goto :goto_8

    .line 513
    :cond_f
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 514
    .line 515
    .line 516
    move-result v0

    .line 517
    if-le v0, v12, :cond_11

    .line 518
    .line 519
    iget-object v0, v1, Llhu;->a:Llhq;

    .line 520
    .line 521
    iget-object v2, v0, Llhq;->a:Ljava/lang/Object;

    .line 522
    .line 523
    monitor-enter v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 524
    :try_start_5
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 525
    .line 526
    .line 527
    move-result-object v3

    .line 528
    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 529
    .line 530
    .line 531
    move-result v4

    .line 532
    if-eqz v4, :cond_10

    .line 533
    .line 534
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object v4

    .line 538
    check-cast v4, Llhr;

    .line 539
    .line 540
    iget-object v8, v0, Llhq;->c:Ljava/util/Queue;

    .line 541
    .line 542
    new-instance v10, Llhr;

    .line 543
    .line 544
    iget-object v11, v4, Llhr;->a:Llgy;

    .line 545
    .line 546
    iget-object v4, v4, Llhr;->b:Llkm;

    .line 547
    .line 548
    invoke-direct {v10, v11, v4, v12, v9}, Llhr;-><init>(Llgy;Llkm;ZZ)V

    .line 549
    .line 550
    .line 551
    invoke-interface {v8, v10}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 552
    .line 553
    .line 554
    goto :goto_9

    .line 555
    :cond_10
    iput-boolean v12, v0, Llhq;->d:Z

    .line 556
    .line 557
    monitor-exit v2

    .line 558
    goto :goto_c

    .line 559
    :goto_a
    monitor-exit v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 560
    :try_start_6
    throw v0

    .line 561
    :catchall_1
    move-exception v0

    .line 562
    goto :goto_a

    .line 563
    :cond_11
    invoke-interface {v8, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    check-cast v0, Llhr;

    .line 568
    .line 569
    iget-object v2, v0, Llhr;->b:Llkm;

    .line 570
    .line 571
    sget-object v3, Llhu;->c:Lcom/google/android/gms/common/api/Status;

    .line 572
    .line 573
    invoke-interface {v2, v3}, Llkm;->g(Lcom/google/android/gms/common/api/Status;)V

    .line 574
    .line 575
    .line 576
    iget-boolean v2, v0, Llhr;->c:Z

    .line 577
    .line 578
    if-eqz v2, :cond_12

    .line 579
    .line 580
    iget-boolean v0, v0, Llhr;->d:Z
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 581
    .line 582
    if-eqz v0, :cond_15

    .line 583
    .line 584
    :cond_12
    :try_start_7
    new-instance v0, Llht;

    .line 585
    .line 586
    invoke-direct {v0, v1, v5, v6}, Llht;-><init>(Llhu;Ljava/lang/String;Llhi;)V

    .line 587
    .line 588
    .line 589
    invoke-virtual {v6}, Llmj;->u()Landroid/os/IInterface;

    .line 590
    .line 591
    .line 592
    move-result-object v2

    .line 593
    check-cast v2, Llhl;

    .line 594
    .line 595
    invoke-static {}, Llhm;->b()Llhm;

    .line 596
    .line 597
    .line 598
    move-result-object v3

    .line 599
    invoke-virtual {v3}, Llhm;->a()Llhe;

    .line 600
    .line 601
    .line 602
    move-result-object v3

    .line 603
    invoke-virtual {v2}, Lemk;->a()Landroid/os/Parcel;

    .line 604
    .line 605
    .line 606
    move-result-object v4

    .line 607
    invoke-static {v4, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 608
    .line 609
    .line 610
    invoke-static {v4, v3}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 611
    .line 612
    .line 613
    const/16 v3, 0x8

    .line 614
    .line 615
    invoke-virtual {v2, v3, v4}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 616
    .line 617
    .line 618
    iget-object v8, v0, Llht;->f:Llhu;

    .line 619
    .line 620
    iget-object v9, v0, Llht;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 621
    .line 622
    iget-object v10, v0, Llht;->e:Landroid/os/Handler;

    .line 623
    .line 624
    iget-object v11, v0, Llht;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 625
    .line 626
    iget-object v12, v0, Llht;->c:Ljava/lang/String;

    .line 627
    .line 628
    iget-object v13, v0, Llht;->d:Llhi;

    .line 629
    .line 630
    invoke-virtual/range {v8 .. v13}, Llhu;->d(Ljava/util/concurrent/atomic/AtomicBoolean;Landroid/os/Handler;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/String;Llhi;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 631
    .line 632
    .line 633
    :cond_13
    :goto_b
    invoke-interface {v7}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 634
    .line 635
    .line 636
    return-void

    .line 637
    :catchall_2
    move-exception v0

    .line 638
    :try_start_8
    instance-of v2, v0, Landroid/os/DeadObjectException;

    .line 639
    .line 640
    if-eqz v2, :cond_14

    .line 641
    .line 642
    invoke-virtual {v6}, Llmj;->I()V

    .line 643
    .line 644
    .line 645
    :cond_14
    const-string v2, "BatchingLogger"

    .line 646
    .line 647
    const-string v3, "Failed to deliver funnel logs in separate logError IPC."

    .line 648
    .line 649
    invoke-static {v2, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 650
    .line 651
    .line 652
    :cond_15
    :goto_c
    goto/16 :goto_0

    .line 653
    .line 654
    :goto_d
    :try_start_9
    monitor-exit v9
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 655
    :try_start_a
    throw v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 656
    :catchall_3
    move-exception v0

    .line 657
    goto :goto_d

    .line 658
    :catchall_4
    move-exception v0

    .line 659
    :try_start_b
    iget-object v1, v1, Llhu;->a:Llhq;

    .line 660
    .line 661
    invoke-virtual {v1}, Llhq;->b()V

    .line 662
    .line 663
    .line 664
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 665
    :catchall_5
    move-exception v0

    .line 666
    invoke-interface {v7}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 667
    .line 668
    .line 669
    throw v0
.end method

.method public final d(Ljava/util/concurrent/atomic/AtomicBoolean;Landroid/os/Handler;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/String;Llhi;)V
    .locals 6

    .line 1
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    new-instance v0, Lhpa;

    .line 8
    .line 9
    const/16 v5, 0x9

    .line 10
    .line 11
    move-object v1, p0

    .line 12
    move-object v2, p1

    .line 13
    move-object v3, p4

    .line 14
    move-object v4, p5

    .line 15
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Llhu;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/lang/String;Llhi;I)V

    .line 16
    .line 17
    .line 18
    iget-object p0, v4, Llmj;->a:Landroid/content/Context;

    .line 19
    .line 20
    sget-object p1, Labvq;->a:Labvq;

    .line 21
    .line 22
    iget-object p1, p1, Labvq;->b:Labvr;

    .line 23
    .line 24
    sget-object p1, Labvr;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 25
    .line 26
    const/4 p4, 0x0

    .line 27
    invoke-virtual {p1, p4}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    if-nez p1, :cond_0

    .line 32
    .line 33
    sget-object p1, Labvr;->a:Lvfc;

    .line 34
    .line 35
    const-wide/16 v3, 0x3e8

    .line 36
    .line 37
    const-string p5, "45816556"

    .line 38
    .line 39
    invoke-virtual {p1, p4, p5, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    :cond_0
    check-cast p1, Lvem;

    .line 44
    .line 45
    invoke-virtual {p1, p0}, Lvem;->k(Landroid/content/Context;)J

    .line 46
    .line 47
    .line 48
    move-result-wide p0

    .line 49
    invoke-virtual {p2, v0, p0, p1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 50
    .line 51
    .line 52
    invoke-virtual {p3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    if-nez p0, :cond_1

    .line 57
    .line 58
    const/4 p4, 0x1

    .line 59
    :cond_1
    const-string p0, "Timeout should only be started once."

    .line 60
    .line 61
    invoke-static {p4, p0}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-eqz p0, :cond_2

    .line 69
    .line 70
    invoke-virtual {p2, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 71
    .line 72
    .line 73
    const/4 p0, 0x0

    .line 74
    invoke-virtual {p3, p0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    :cond_2
    return-void
.end method
