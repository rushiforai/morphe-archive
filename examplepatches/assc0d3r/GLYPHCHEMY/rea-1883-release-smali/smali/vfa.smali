.class public final Lvfa;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lvev;

.field public static final g:Lybg;


# instance fields
.field public final b:Lvcz;

.field public final c:Ljava/lang/String;

.field public final d:Ljava/lang/String;

.field public final e:Z

.field public final f:Lvff;

.field private volatile h:Lvft;

.field private final i:Lxaf;

.field private final j:Lvfu;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lybg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lybg;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lvfa;->g:Lybg;

    .line 8
    .line 9
    new-instance v0, Lvev;

    .line 10
    .line 11
    new-instance v1, Lrhm;

    .line 12
    .line 13
    const/16 v2, 0x13

    .line 14
    .line 15
    invoke-direct {v1, v2}, Lrhm;-><init>(I)V

    .line 16
    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    sget-object v3, Lxej;->a:Lxej;

    .line 20
    .line 21
    invoke-direct {v0, v1, v2, v3}, Lvev;-><init>(Lwqz;ZLxaf;)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lvfa;->a:Lvev;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Lvcz;Lvev;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvfa;->b:Lvcz;

    .line 5
    .line 6
    iget-object v0, p1, Lvcz;->c:Landroid/content/Context;

    .line 7
    .line 8
    invoke-virtual {p2, v0}, Lvev;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lvfa;->c:Ljava/lang/String;

    .line 13
    .line 14
    const-string v1, ""

    .line 15
    .line 16
    iput-object v1, p0, Lvfa;->d:Ljava/lang/String;

    .line 17
    .line 18
    iget-boolean v2, p2, Lvev;->a:Z

    .line 19
    .line 20
    iput-boolean v2, p0, Lvfa;->e:Z

    .line 21
    .line 22
    iget-boolean v3, p2, Lvev;->b:Z

    .line 23
    .line 24
    iget-object p2, p2, Lvev;->c:Lxaf;

    .line 25
    .line 26
    iput-object p2, p0, Lvfa;->i:Lxaf;

    .line 27
    .line 28
    const/4 p2, 0x0

    .line 29
    iput-object p2, p0, Lvfa;->h:Lvft;

    .line 30
    .line 31
    new-instance v3, Lvff;

    .line 32
    .line 33
    invoke-direct {v3, p2}, Lvff;-><init>([B)V

    .line 34
    .line 35
    .line 36
    iput-object v3, p0, Lvfa;->f:Lvff;

    .line 37
    .line 38
    new-instance p2, Lvfu;

    .line 39
    .line 40
    invoke-direct {p2, p1, v0, v1, v2}, Lvfu;-><init>(Lvcz;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 41
    .line 42
    .line 43
    iput-object p2, p0, Lvfa;->j:Lvfu;

    .line 44
    .line 45
    return-void
.end method


# virtual methods
.method public final a()Lvft;
    .locals 15

    .line 1
    iget-object v0, p0, Lvfa;->h:Lvft;

    .line 2
    .line 3
    if-nez v0, :cond_f

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lvfa;->h:Lvft;

    .line 7
    .line 8
    if-nez v0, :cond_e

    .line 9
    .line 10
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskWrites()Landroid/os/StrictMode$ThreadPolicy;

    .line 11
    .line 12
    .line 13
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 14
    :try_start_1
    iget-object v1, p0, Lvfa;->j:Lvfu;

    .line 15
    .line 16
    invoke-virtual {v1}, Lvfu;->a()Lvft;

    .line 17
    .line 18
    .line 19
    move-result-object v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    :try_start_2
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, v1, Lvft;->e:Ljava/lang/Object;

    .line 24
    .line 25
    move-object v2, v0

    .line 26
    check-cast v2, Lvfs;

    .line 27
    .line 28
    iget v2, v2, Lvfs;->c:I

    .line 29
    .line 30
    add-int/lit8 v2, v2, -0x2

    .line 31
    .line 32
    const/16 v3, 0xf

    .line 33
    .line 34
    if-eq v2, v3, :cond_d

    .line 35
    .line 36
    const/16 v4, 0x10

    .line 37
    .line 38
    if-eq v2, v4, :cond_d

    .line 39
    .line 40
    iget-object v2, p0, Lvfa;->b:Lvcz;

    .line 41
    .line 42
    iget-object v4, v2, Lvcz;->f:Lvfx;

    .line 43
    .line 44
    iget-object v5, v4, Lvfx;->c:Landroid/content/Context;

    .line 45
    .line 46
    invoke-static {v5}, Lmpr;->e(Landroid/content/Context;)Z

    .line 47
    .line 48
    .line 49
    move-result v5

    .line 50
    const/4 v6, 0x0

    .line 51
    const/4 v7, 0x1

    .line 52
    if-eqz v5, :cond_1

    .line 53
    .line 54
    invoke-virtual {v4}, Lvfx;->a()Lvdx;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    iget-wide v8, v5, Lvdx;->g:J

    .line 59
    .line 60
    sget-object v5, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 61
    .line 62
    const-wide/32 v10, 0x5265c00

    .line 63
    .line 64
    .line 65
    add-long/2addr v8, v10

    .line 66
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 67
    .line 68
    .line 69
    move-result-wide v10

    .line 70
    cmp-long v5, v8, v10

    .line 71
    .line 72
    if-gez v5, :cond_1

    .line 73
    .line 74
    invoke-virtual {v4}, Lvfx;->a()Lvdx;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    iget-wide v8, v5, Lvdx;->g:J

    .line 79
    .line 80
    const-wide/16 v10, 0x0

    .line 81
    .line 82
    cmp-long v8, v8, v10

    .line 83
    .line 84
    if-nez v8, :cond_0

    .line 85
    .line 86
    iget v5, v5, Lvdx;->c:I

    .line 87
    .line 88
    and-int/2addr v5, v7

    .line 89
    if-nez v5, :cond_0

    .line 90
    .line 91
    move v5, v7

    .line 92
    goto :goto_0

    .line 93
    :cond_0
    move v5, v6

    .line 94
    :goto_0
    xor-int/2addr v5, v7

    .line 95
    invoke-virtual {v4, v5}, Lvfx;->d(Z)Lycb;

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_1
    sget-object v4, Lybx;->a:Lycb;

    .line 100
    .line 101
    :goto_1
    invoke-virtual {v1}, Lvft;->a()Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-eqz v4, :cond_2

    .line 106
    .line 107
    iget-object v4, v1, Lvft;->b:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v4, Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 112
    .line 113
    .line 114
    move-result v4

    .line 115
    if-eqz v4, :cond_2

    .line 116
    .line 117
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    new-instance v2, Lutr;

    .line 122
    .line 123
    const/4 v3, 0x5

    .line 124
    invoke-direct {v2, p0, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    .line 125
    .line 126
    .line 127
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 128
    .line 129
    .line 130
    sget-object v1, Lvfv;->a:Lvfv;

    .line 131
    .line 132
    new-instance v2, Lvft;

    .line 133
    .line 134
    check-cast v0, Lvfs;

    .line 135
    .line 136
    invoke-direct {v2, v1, v0}, Lvft;-><init>(Lvfv;Lvfs;)V

    .line 137
    .line 138
    .line 139
    move-object v1, v2

    .line 140
    goto/16 :goto_8

    .line 141
    .line 142
    :cond_2
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    new-instance v4, Lutr;

    .line 147
    .line 148
    const/4 v5, 0x6

    .line 149
    invoke-direct {v4, p0, v5}, Lutr;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    invoke-interface {v0, v4}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 153
    .line 154
    .line 155
    iget-object v0, v2, Lvcz;->i:Lvet;

    .line 156
    .line 157
    iget-object v4, v1, Lvft;->c:Ljava/lang/Object;

    .line 158
    .line 159
    iget-object v5, p0, Lvfa;->i:Lxaf;

    .line 160
    .line 161
    iget-object v8, p0, Lvfa;->c:Ljava/lang/String;

    .line 162
    .line 163
    invoke-interface {v5}, Ljava/util/Set;->isEmpty()Z

    .line 164
    .line 165
    .line 166
    move-result v9

    .line 167
    if-nez v9, :cond_3

    .line 168
    .line 169
    iget-object v9, v0, Lvet;->a:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast v9, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 172
    .line 173
    invoke-virtual {v9, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 174
    .line 175
    .line 176
    move-result v9

    .line 177
    if-nez v9, :cond_3

    .line 178
    .line 179
    invoke-static {}, Llhc;->a()Llhc;

    .line 180
    .line 181
    .line 182
    move-result-object v9

    .line 183
    new-instance v10, Lzww;

    .line 184
    .line 185
    invoke-direct {v10, v0}, Lzww;-><init>(Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    iget-object v9, v9, Llhc;->a:Ljava/lang/Object;

    .line 189
    .line 190
    invoke-interface {v9, v6, v10}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    :cond_3
    check-cast v4, Laawg;

    .line 194
    .line 195
    invoke-virtual {v4}, Laawg;->A()[B

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    iget-object v9, v0, Lvet;->c:Ljava/lang/Object;

    .line 200
    .line 201
    new-instance v10, Ljsh;

    .line 202
    .line 203
    invoke-direct {v10, v4, v3}, Ljsh;-><init>(Ljava/lang/Object;I)V

    .line 204
    .line 205
    .line 206
    invoke-static {v9, v8, v10}, Lj$/util/concurrent/ConcurrentMap$-EL;->compute(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    if-eqz v5, :cond_a

    .line 218
    .line 219
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v5

    .line 223
    check-cast v5, Ljava/lang/String;

    .line 224
    .line 225
    iget-object v9, v0, Lvet;->e:Ljava/lang/Object;

    .line 226
    .line 227
    new-instance v10, Ljava/util/concurrent/atomic/AtomicReference;

    .line 228
    .line 229
    new-instance v11, Lves;

    .line 230
    .line 231
    invoke-direct {v11, v8, v4}, Lves;-><init>(Ljava/lang/String;[B)V

    .line 232
    .line 233
    .line 234
    invoke-direct {v10, v11}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 235
    .line 236
    .line 237
    invoke-interface {v9, v5, v10}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v5

    .line 241
    check-cast v5, Ljava/util/concurrent/atomic/AtomicReference;

    .line 242
    .line 243
    if-eqz v5, :cond_9

    .line 244
    .line 245
    :goto_3
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v9

    .line 249
    instance-of v10, v9, Lves;

    .line 250
    .line 251
    if-eqz v10, :cond_6

    .line 252
    .line 253
    move-object v10, v9

    .line 254
    check-cast v10, Lves;

    .line 255
    .line 256
    iget-object v11, v10, Lves;->a:Ljava/lang/String;

    .line 257
    .line 258
    invoke-virtual {v8, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    move-result v12

    .line 262
    if-eqz v12, :cond_4

    .line 263
    .line 264
    invoke-virtual {v10, v4}, Lves;->b([B)V

    .line 265
    .line 266
    .line 267
    goto :goto_6

    .line 268
    :cond_4
    new-instance v12, Lves;

    .line 269
    .line 270
    invoke-direct {v12, v8, v4}, Lves;-><init>(Ljava/lang/String;[B)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v8, v11}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 274
    .line 275
    .line 276
    move-result v11

    .line 277
    const/4 v13, 0x2

    .line 278
    if-gez v11, :cond_5

    .line 279
    .line 280
    new-array v11, v13, [Lves;

    .line 281
    .line 282
    aput-object v12, v11, v6

    .line 283
    .line 284
    aput-object v10, v11, v7

    .line 285
    .line 286
    goto :goto_5

    .line 287
    :cond_5
    new-array v11, v13, [Lves;

    .line 288
    .line 289
    aput-object v10, v11, v6

    .line 290
    .line 291
    aput-object v12, v11, v7

    .line 292
    .line 293
    goto :goto_5

    .line 294
    :cond_6
    move-object v10, v9

    .line 295
    check-cast v10, [Lves;

    .line 296
    .line 297
    invoke-static {v10, v8}, Ljava/util/Arrays;->binarySearch([Ljava/lang/Object;Ljava/lang/Object;)I

    .line 298
    .line 299
    .line 300
    move-result v11

    .line 301
    if-ltz v11, :cond_7

    .line 302
    .line 303
    aget-object v5, v10, v11

    .line 304
    .line 305
    invoke-virtual {v5, v4}, Lves;->b([B)V

    .line 306
    .line 307
    .line 308
    goto :goto_6

    .line 309
    :cond_7
    not-int v11, v11

    .line 310
    array-length v12, v10

    .line 311
    add-int/lit8 v13, v12, 0x1

    .line 312
    .line 313
    sub-int/2addr v12, v11

    .line 314
    if-nez v12, :cond_8

    .line 315
    .line 316
    invoke-static {v10, v13}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object v10

    .line 320
    check-cast v10, [Lves;

    .line 321
    .line 322
    goto :goto_4

    .line 323
    :cond_8
    new-array v13, v13, [Lves;

    .line 324
    .line 325
    invoke-static {v10, v6, v13, v6, v11}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 326
    .line 327
    .line 328
    add-int/lit8 v14, v11, 0x1

    .line 329
    .line 330
    invoke-static {v10, v11, v13, v14, v12}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 331
    .line 332
    .line 333
    move-object v10, v13

    .line 334
    :goto_4
    new-instance v12, Lves;

    .line 335
    .line 336
    invoke-direct {v12, v8, v4}, Lves;-><init>(Ljava/lang/String;[B)V

    .line 337
    .line 338
    .line 339
    aput-object v12, v10, v11

    .line 340
    .line 341
    move-object v11, v10

    .line 342
    :goto_5
    invoke-static {v5, v9, v11}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    move-result v9

    .line 346
    if-nez v9, :cond_9

    .line 347
    .line 348
    goto :goto_3

    .line 349
    :cond_9
    :goto_6
    goto/16 :goto_2

    .line 350
    .line 351
    :cond_a
    iget-object v0, p0, Lvfa;->d:Ljava/lang/String;

    .line 352
    .line 353
    const-string v3, ""

    .line 354
    .line 355
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 356
    .line 357
    .line 358
    move-result v0

    .line 359
    if-nez v0, :cond_b

    .line 360
    .line 361
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    new-instance v3, Lqvl;

    .line 366
    .line 367
    const/16 v4, 0x11

    .line 368
    .line 369
    invoke-direct {v3, p0, v4}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 370
    .line 371
    .line 372
    invoke-interface {v0, v3}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 373
    .line 374
    .line 375
    :cond_b
    iget-object v0, p0, Lvfa;->j:Lvfu;

    .line 376
    .line 377
    iget-object v3, v0, Lvfu;->a:Lvcz;

    .line 378
    .line 379
    iget-object v3, v3, Lvcz;->f:Lvfx;

    .line 380
    .line 381
    iget-boolean v0, v0, Lvfu;->d:Z

    .line 382
    .line 383
    sget-object v4, Lyqc;->d:Lyqc;

    .line 384
    .line 385
    if-eqz v0, :cond_c

    .line 386
    .line 387
    invoke-virtual {v3}, Lvfx;->b()Lvdy;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    iget-boolean v3, v0, Lvdy;->e:Z

    .line 392
    .line 393
    if-eqz v3, :cond_d

    .line 394
    .line 395
    new-instance v3, Laaxn;

    .line 396
    .line 397
    iget-object v5, v0, Lvdy;->i:Laaxl;

    .line 398
    .line 399
    sget-object v6, Lvdy;->a:Laaxm;

    .line 400
    .line 401
    invoke-direct {v3, v5, v6}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 402
    .line 403
    .line 404
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 405
    .line 406
    .line 407
    move-result v3

    .line 408
    if-eqz v3, :cond_d

    .line 409
    .line 410
    iget-boolean v0, v0, Lvdy;->n:Z

    .line 411
    .line 412
    if-nez v0, :cond_d

    .line 413
    .line 414
    goto :goto_7

    .line 415
    :cond_c
    invoke-virtual {v3}, Lvfx;->a()Lvdx;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    iget-boolean v3, v0, Lvdx;->e:Z

    .line 420
    .line 421
    if-eqz v3, :cond_d

    .line 422
    .line 423
    new-instance v3, Laaxn;

    .line 424
    .line 425
    iget-object v5, v0, Lvdx;->j:Laaxl;

    .line 426
    .line 427
    sget-object v6, Lvdx;->a:Laaxm;

    .line 428
    .line 429
    invoke-direct {v3, v5, v6}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 430
    .line 431
    .line 432
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 433
    .line 434
    .line 435
    move-result v3

    .line 436
    if-eqz v3, :cond_d

    .line 437
    .line 438
    iget-boolean v0, v0, Lvdx;->o:Z

    .line 439
    .line 440
    if-nez v0, :cond_d

    .line 441
    .line 442
    :goto_7
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 443
    .line 444
    .line 445
    move-result-object v0

    .line 446
    new-instance v2, Lutr;

    .line 447
    .line 448
    const/4 v3, 0x7

    .line 449
    invoke-direct {v2, p0, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    .line 450
    .line 451
    .line 452
    invoke-interface {v0, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 453
    .line 454
    .line 455
    :cond_d
    :goto_8
    iput-object v1, p0, Lvfa;->h:Lvft;

    .line 456
    .line 457
    move-object v0, v1

    .line 458
    :cond_e
    monitor-exit p0

    .line 459
    goto :goto_a

    .line 460
    :catchall_0
    move-exception v1

    .line 461
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 462
    .line 463
    .line 464
    throw v1

    .line 465
    :goto_9
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 466
    throw v0

    .line 467
    :catchall_1
    move-exception v0

    .line 468
    goto :goto_9

    .line 469
    :cond_f
    :goto_a
    return-object v0
.end method

.method public final b()V
    .locals 6

    .line 1
    iget-object v0, p0, Lvfa;->j:Lvfu;

    .line 2
    .line 3
    iget-object v1, p0, Lvfa;->d:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lvfu;->c(Ljava/lang/String;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    new-instance v2, Lubi;

    .line 13
    .line 14
    const/16 v3, 0x10

    .line 15
    .line 16
    invoke-direct {v2, v0, v3}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lvfa;->b:Lvcz;

    .line 20
    .line 21
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    new-instance v4, Lxzz;

    .line 26
    .line 27
    invoke-direct {v4, v1, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 28
    .line 29
    .line 30
    invoke-static {v3, v4}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-interface {v1, v4, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 35
    .line 36
    .line 37
    new-instance v2, Luzi;

    .line 38
    .line 39
    const/4 v3, 0x5

    .line 40
    const/4 v5, 0x0

    .line 41
    invoke-direct {v2, p0, v1, v3, v5}, Luzi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-interface {v4, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public final synthetic c(Lycb;)V
    .locals 4

    .line 1
    :try_start_0
    invoke-interface {p1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, "Future was expected to be done: %s"

    .line 6
    .line 7
    invoke-static {v0, v1, p1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    invoke-static {p1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lvfv;

    .line 15
    .line 16
    new-instance v0, Lvfs;

    .line 17
    .line 18
    const/4 v1, 0x2

    .line 19
    const/4 v2, 0x0

    .line 20
    const/4 v3, 0x6

    .line 21
    invoke-direct {v0, v3, v1, v2}, Lvfs;-><init>(IIZ)V

    .line 22
    .line 23
    .line 24
    new-instance v1, Lvft;

    .line 25
    .line 26
    invoke-direct {v1, p1, v0}, Lvft;-><init>(Lvfv;Lvfs;)V

    .line 27
    .line 28
    .line 29
    monitor-enter p0
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 30
    :try_start_1
    iget-object p1, p0, Lvfa;->h:Lvft;

    .line 31
    .line 32
    if-nez p1, :cond_1

    .line 33
    .line 34
    monitor-enter p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 35
    :try_start_2
    iget-object p1, p0, Lvfa;->h:Lvft;

    .line 36
    .line 37
    if-nez p1, :cond_0

    .line 38
    .line 39
    iput-object v1, p0, Lvfa;->h:Lvft;

    .line 40
    .line 41
    iget-object p1, p0, Lvfa;->f:Lvff;

    .line 42
    .line 43
    sget-object v0, Lvff;->a:Ljava/util/concurrent/atomic/AtomicIntegerFieldUpdater;

    .line 44
    .line 45
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicIntegerFieldUpdater;->incrementAndGet(Ljava/lang/Object;)I

    .line 46
    .line 47
    .line 48
    monitor-exit p0

    .line 49
    const/4 p1, 0x1

    .line 50
    goto :goto_2

    .line 51
    :cond_0
    monitor-exit p0

    .line 52
    goto :goto_1

    .line 53
    :goto_0
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 54
    :try_start_3
    throw p1

    .line 55
    :catchall_0
    move-exception p1

    .line 56
    goto :goto_0

    .line 57
    :cond_1
    :goto_1
    iget-object p1, p1, Lvft;->d:Ljava/lang/Object;

    .line 58
    .line 59
    iget-object v0, v1, Lvft;->d:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-static {p1, v0}, Lwcs;->X(Ljava/util/Map;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    :goto_2
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 66
    if-nez p1, :cond_2

    .line 67
    .line 68
    :try_start_4
    iget-object p1, p0, Lvfa;->b:Lvcz;

    .line 69
    .line 70
    iget-object p1, p1, Lvcz;->d:Lwsj;

    .line 71
    .line 72
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Lvfk;

    .line 77
    .line 78
    if-eqz p1, :cond_2

    .line 79
    .line 80
    invoke-virtual {p1}, Lvfk;->a()V
    :try_end_4
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_0

    .line 81
    .line 82
    .line 83
    goto :goto_5

    .line 84
    :goto_3
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 85
    :try_start_6
    throw p1
    :try_end_6
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_0

    .line 86
    :catchall_1
    move-exception p1

    .line 87
    goto :goto_3

    .line 88
    :catch_0
    move-exception p1

    .line 89
    goto :goto_4

    .line 90
    :catch_1
    move-exception p1

    .line 91
    :goto_4
    invoke-virtual {p1}, Ljava/lang/Exception;->getCause()Ljava/lang/Throwable;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    instance-of v0, v0, Ljava/lang/SecurityException;

    .line 96
    .line 97
    if-nez v0, :cond_2

    .line 98
    .line 99
    iget-object p0, p0, Lvfa;->c:Ljava/lang/String;

    .line 100
    .line 101
    new-instance v0, Ljava/lang/StringBuilder;

    .line 102
    .line 103
    const-string v1, "Unable to update local snapshot for "

    .line 104
    .line 105
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    const-string p0, ", may result in stale flags."

    .line 112
    .line 113
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    const-string v0, "FlagStore"

    .line 121
    .line 122
    invoke-static {v0, p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 123
    .line 124
    .line 125
    :cond_2
    :goto_5
    return-void
.end method

.method public final d()V
    .locals 10

    .line 1
    invoke-virtual {p0}, Lvfa;->a()Lvft;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lvft;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v2, p0, Lvfa;->b:Lvcz;

    .line 8
    .line 9
    iget-object v3, v2, Lvcz;->f:Lvfx;

    .line 10
    .line 11
    iget-boolean v4, p0, Lvfa;->e:Z

    .line 12
    .line 13
    invoke-virtual {v3, v4}, Lvfx;->c(Z)Lvfp;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    iget-boolean v4, v3, Lvfp;->j:Z

    .line 18
    .line 19
    if-eqz v4, :cond_3

    .line 20
    .line 21
    move-object v4, v1

    .line 22
    check-cast v4, Ljava/lang/String;

    .line 23
    .line 24
    invoke-static {v4}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-eqz v5, :cond_0

    .line 29
    .line 30
    iget-boolean v5, v3, Lvfp;->i:Z

    .line 31
    .line 32
    if-nez v5, :cond_0

    .line 33
    .line 34
    sget-object p0, Lybx;->a:Lycb;

    .line 35
    .line 36
    return-void

    .line 37
    :cond_0
    sget-object v5, Lvdi;->a:Lvdi;

    .line 38
    .line 39
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    iget-object v6, v0, Lvft;->e:Ljava/lang/Object;

    .line 44
    .line 45
    sget-object v7, Lvdh;->a:Lvdh;

    .line 46
    .line 47
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-virtual {v7}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v8, Lvdh;

    .line 57
    .line 58
    check-cast v6, Lvfs;

    .line 59
    .line 60
    iget v9, v6, Lvfs;->b:I

    .line 61
    .line 62
    add-int/lit8 v9, v9, -0x2

    .line 63
    .line 64
    iput v9, v8, Lvdh;->c:I

    .line 65
    .line 66
    iget v9, v8, Lvdh;->b:I

    .line 67
    .line 68
    or-int/lit8 v9, v9, 0x1

    .line 69
    .line 70
    iput v9, v8, Lvdh;->b:I

    .line 71
    .line 72
    invoke-virtual {v7}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast v8, Lvdh;

    .line 78
    .line 79
    iget v6, v6, Lvfs;->c:I

    .line 80
    .line 81
    add-int/lit8 v6, v6, -0x2

    .line 82
    .line 83
    iput v6, v8, Lvdh;->d:I

    .line 84
    .line 85
    iget v6, v8, Lvdh;->b:I

    .line 86
    .line 87
    or-int/lit8 v6, v6, 0x2

    .line 88
    .line 89
    iput v6, v8, Lvdh;->b:I

    .line 90
    .line 91
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    check-cast v6, Lvdh;

    .line 96
    .line 97
    invoke-virtual {v5}, Laawz;->O()V

    .line 98
    .line 99
    .line 100
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 101
    .line 102
    check-cast v7, Lvdi;

    .line 103
    .line 104
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    iput-object v6, v7, Lvdi;->d:Lvdh;

    .line 108
    .line 109
    iget v6, v7, Lvdi;->b:I

    .line 110
    .line 111
    or-int/lit8 v6, v6, 0x2

    .line 112
    .line 113
    iput v6, v7, Lvdi;->b:I

    .line 114
    .line 115
    invoke-static {v4}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 116
    .line 117
    .line 118
    move-result v6

    .line 119
    if-nez v6, :cond_1

    .line 120
    .line 121
    invoke-virtual {v5}, Laawz;->O()V

    .line 122
    .line 123
    .line 124
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 125
    .line 126
    check-cast v6, Lvdi;

    .line 127
    .line 128
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    iget v1, v6, Lvdi;->b:I

    .line 132
    .line 133
    or-int/lit8 v1, v1, 0x1

    .line 134
    .line 135
    iput v1, v6, Lvdi;->b:I

    .line 136
    .line 137
    iput-object v4, v6, Lvdi;->c:Ljava/lang/String;

    .line 138
    .line 139
    :cond_1
    iget-boolean v1, v3, Lvfp;->i:Z

    .line 140
    .line 141
    if-eqz v1, :cond_2

    .line 142
    .line 143
    iget-object v1, p0, Lvfa;->c:Ljava/lang/String;

    .line 144
    .line 145
    invoke-virtual {v5}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast v3, Lvdi;

    .line 151
    .line 152
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    iget v4, v3, Lvdi;->b:I

    .line 156
    .line 157
    or-int/lit8 v4, v4, 0x4

    .line 158
    .line 159
    iput v4, v3, Lvdi;->b:I

    .line 160
    .line 161
    iput-object v1, v3, Lvdi;->e:Ljava/lang/String;

    .line 162
    .line 163
    :cond_2
    invoke-virtual {v2}, Lvcz;->e()Lucg;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 168
    .line 169
    .line 170
    move-result-object v3

    .line 171
    check-cast v3, Lvdi;

    .line 172
    .line 173
    iget-object v1, v1, Lucg;->a:Ljava/lang/Object;

    .line 174
    .line 175
    move-object v4, v1

    .line 176
    check-cast v4, Lmfb;

    .line 177
    .line 178
    invoke-virtual {v4, v3}, Lmfb;->b(Lvdi;)Lmgt;

    .line 179
    .line 180
    .line 181
    move-result-object v4

    .line 182
    sget-object v5, Lyav;->a:Lyav;

    .line 183
    .line 184
    new-instance v6, Lmey;

    .line 185
    .line 186
    check-cast v1, Lljl;

    .line 187
    .line 188
    const/4 v7, 0x0

    .line 189
    invoke-direct {v6, v1, v3, v7}, Lmey;-><init>(Lljl;Ljava/lang/Object;I)V

    .line 190
    .line 191
    .line 192
    invoke-virtual {v4, v5, v6}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    invoke-static {v1}, Lucg;->l(Lmgt;)Lycb;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    goto :goto_0

    .line 201
    :cond_3
    check-cast v1, Ljava/lang/String;

    .line 202
    .line 203
    invoke-static {v1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    if-eqz v3, :cond_4

    .line 208
    .line 209
    sget-object p0, Lybx;->a:Lycb;

    .line 210
    .line 211
    goto :goto_1

    .line 212
    :cond_4
    invoke-virtual {v2}, Lvcz;->e()Lucg;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    invoke-virtual {v3, v1}, Lucg;->k(Ljava/lang/String;)Lycb;

    .line 217
    .line 218
    .line 219
    move-result-object v1

    .line 220
    :goto_0
    new-instance v3, Lubf;

    .line 221
    .line 222
    const/4 v4, 0x7

    .line 223
    invoke-direct {v3, p0, v0, v4}, Lubf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    new-instance v0, Lxzg;

    .line 231
    .line 232
    const-class v2, Lvdl;

    .line 233
    .line 234
    invoke-direct {v0, v1, v2, v3}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 235
    .line 236
    .line 237
    invoke-static {p0, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    invoke-interface {v1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 242
    .line 243
    .line 244
    :goto_1
    return-void
.end method
