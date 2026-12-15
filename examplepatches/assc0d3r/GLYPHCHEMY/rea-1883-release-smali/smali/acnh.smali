.class public final Lacnh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lachd;


# instance fields
.field final a:Lacni;

.field public final synthetic b:Lacnk;


# direct methods
.method public constructor <init>(Lacnk;Lacni;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacnh;->b:Lacnk;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lacnh;->a:Lacni;

    .line 10
    .line 11
    return-void
.end method

.method private static final b(Lacca;)Ljava/lang/Integer;
    .locals 1

    .line 1
    sget-object v0, Lacnk;->b:Lacbv;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lacca;->b(Lacbv;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    :try_start_0
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(Ljava/lang/String;)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    goto :goto_0

    .line 16
    :catch_0
    const/4 p0, -0x1

    .line 17
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Lacdg;Lachc;Lacca;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    iget-object v4, v0, Lacnh;->b:Lacnk;

    .line 10
    .line 11
    iget-object v5, v4, Lacnk;->m:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v5

    .line 14
    :try_start_0
    iget-object v6, v4, Lacnk;->r:Lacng;

    .line 15
    .line 16
    iget-object v7, v0, Lacnh;->a:Lacni;

    .line 17
    .line 18
    const/4 v8, 0x1

    .line 19
    iput-boolean v8, v7, Lacni;->b:Z

    .line 20
    .line 21
    iget-object v9, v6, Lacng;->c:Ljava/util/Collection;

    .line 22
    .line 23
    invoke-interface {v9, v7}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v10

    .line 27
    if-eqz v10, :cond_0

    .line 28
    .line 29
    new-instance v10, Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-direct {v10, v9}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v10, v7}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    invoke-static {v10}, Lj$/util/DesugarCollections;->unmodifiableCollection(Ljava/util/Collection;)Ljava/util/Collection;

    .line 38
    .line 39
    .line 40
    move-result-object v11

    .line 41
    new-instance v9, Lacng;

    .line 42
    .line 43
    iget-object v10, v6, Lacng;->b:Ljava/util/List;

    .line 44
    .line 45
    iget-object v12, v6, Lacng;->d:Ljava/util/Collection;

    .line 46
    .line 47
    iget-object v13, v6, Lacng;->f:Lacni;

    .line 48
    .line 49
    iget-boolean v14, v6, Lacng;->g:Z

    .line 50
    .line 51
    iget-boolean v15, v6, Lacng;->a:Z

    .line 52
    .line 53
    iget-boolean v7, v6, Lacng;->h:Z

    .line 54
    .line 55
    iget v6, v6, Lacng;->e:I

    .line 56
    .line 57
    move/from16 v17, v6

    .line 58
    .line 59
    move/from16 v16, v7

    .line 60
    .line 61
    invoke-direct/range {v9 .. v17}, Lacng;-><init>(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;Lacni;ZZZI)V

    .line 62
    .line 63
    .line 64
    move-object v6, v9

    .line 65
    :cond_0
    iput-object v6, v4, Lacnk;->r:Lacng;

    .line 66
    .line 67
    iget-object v4, v4, Lacnk;->q:Lacjj;

    .line 68
    .line 69
    iget-object v6, v1, Lacdg;->o:Lacdd;

    .line 70
    .line 71
    invoke-virtual {v4, v6}, Lacjj;->a(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    monitor-exit v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 75
    iget-object v4, v0, Lacnh;->b:Lacnk;

    .line 76
    .line 77
    iget-object v5, v4, Lacnk;->u:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 78
    .line 79
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    const/high16 v6, -0x80000000

    .line 84
    .line 85
    if-ne v5, v6, :cond_1

    .line 86
    .line 87
    iget-object v1, v4, Lacnk;->h:Ljava/util/concurrent/Executor;

    .line 88
    .line 89
    new-instance v2, Lackb;

    .line 90
    .line 91
    const/16 v3, 0xe

    .line 92
    .line 93
    invoke-direct {v2, v0, v3}, Lackb;-><init>(Lacnh;I)V

    .line 94
    .line 95
    .line 96
    invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :cond_1
    iget-object v5, v0, Lacnh;->a:Lacni;

    .line 101
    .line 102
    iget-boolean v6, v5, Lacni;->c:Z

    .line 103
    .line 104
    if-eqz v6, :cond_2

    .line 105
    .line 106
    invoke-virtual {v4, v5}, Lacnk;->r(Lacni;)V

    .line 107
    .line 108
    .line 109
    iget-object v0, v4, Lacnk;->r:Lacng;

    .line 110
    .line 111
    iget-object v0, v0, Lacng;->f:Lacni;

    .line 112
    .line 113
    if-ne v0, v5, :cond_1d

    .line 114
    .line 115
    invoke-virtual {v4, v1, v2, v3}, Lacnk;->v(Lacdg;Lachc;Lacca;)V

    .line 116
    .line 117
    .line 118
    return-void

    .line 119
    :cond_2
    sget-object v6, Lachc;->d:Lachc;

    .line 120
    .line 121
    if-ne v2, v6, :cond_4

    .line 122
    .line 123
    iget-object v7, v4, Lacnk;->t:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 124
    .line 125
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 126
    .line 127
    .line 128
    move-result v7

    .line 129
    const/16 v9, 0x3e8

    .line 130
    .line 131
    if-le v7, v9, :cond_4

    .line 132
    .line 133
    invoke-virtual {v4, v5}, Lacnk;->r(Lacni;)V

    .line 134
    .line 135
    .line 136
    iget-object v0, v4, Lacnk;->r:Lacng;

    .line 137
    .line 138
    iget-object v0, v0, Lacng;->f:Lacni;

    .line 139
    .line 140
    if-ne v0, v5, :cond_1d

    .line 141
    .line 142
    sget-object v0, Lacdd;->n:Lacdd;

    .line 143
    .line 144
    sget-object v5, Lacjc;->a:Lacbv;

    .line 145
    .line 146
    invoke-virtual {v0}, Lacdd;->a()Lacdg;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    iget-object v5, v1, Lacdg;->p:Ljava/lang/String;

    .line 151
    .line 152
    if-nez v5, :cond_3

    .line 153
    .line 154
    iget-object v5, v1, Lacdg;->o:Lacdd;

    .line 155
    .line 156
    invoke-virtual {v5}, Lacdd;->toString()Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    goto :goto_0

    .line 161
    :cond_3
    iget-object v6, v1, Lacdg;->o:Lacdd;

    .line 162
    .line 163
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v6

    .line 167
    new-instance v7, Ljava/lang/StringBuilder;

    .line 168
    .line 169
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    const-string v6, ": "

    .line 176
    .line 177
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 178
    .line 179
    .line 180
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    :goto_0
    const-string v6, "Too many transparent retries. Might be a bug in gRPC: "

    .line 188
    .line 189
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object v5

    .line 193
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v5

    .line 197
    invoke-virtual {v0, v5}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    iget-object v1, v1, Lacdg;->q:Ljava/lang/Throwable;

    .line 202
    .line 203
    invoke-virtual {v0, v1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    invoke-virtual {v4, v0, v2, v3}, Lacnk;->v(Lacdg;Lachc;Lacca;)V

    .line 208
    .line 209
    .line 210
    return-void

    .line 211
    :cond_4
    iget-object v7, v4, Lacnk;->r:Lacng;

    .line 212
    .line 213
    iget-object v7, v7, Lacng;->f:Lacni;

    .line 214
    .line 215
    if-nez v7, :cond_1c

    .line 216
    .line 217
    const/4 v7, 0x0

    .line 218
    if-eq v2, v6, :cond_1a

    .line 219
    .line 220
    sget-object v6, Lachc;->b:Lachc;

    .line 221
    .line 222
    if-ne v2, v6, :cond_5

    .line 223
    .line 224
    iget-object v6, v4, Lacnk;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 225
    .line 226
    invoke-virtual {v6, v7, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 227
    .line 228
    .line 229
    move-result v6

    .line 230
    if-nez v6, :cond_1a

    .line 231
    .line 232
    :cond_5
    sget-object v6, Lachc;->c:Lachc;

    .line 233
    .line 234
    if-ne v2, v6, :cond_6

    .line 235
    .line 236
    iget-boolean v5, v4, Lacnk;->l:Z

    .line 237
    .line 238
    if-eqz v5, :cond_1c

    .line 239
    .line 240
    invoke-virtual {v4}, Lacnk;->u()V

    .line 241
    .line 242
    .line 243
    goto/16 :goto_c

    .line 244
    .line 245
    :cond_6
    iget-object v6, v4, Lacnk;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 246
    .line 247
    invoke-virtual {v6, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 248
    .line 249
    .line 250
    iget-boolean v6, v4, Lacnk;->l:Z

    .line 251
    .line 252
    if-eqz v6, :cond_12

    .line 253
    .line 254
    invoke-static {v3}, Lacnh;->b(Lacca;)Ljava/lang/Integer;

    .line 255
    .line 256
    .line 257
    move-result-object v4

    .line 258
    iget-object v5, v0, Lacnh;->b:Lacnk;

    .line 259
    .line 260
    iget-object v6, v1, Lacdg;->o:Lacdd;

    .line 261
    .line 262
    iget-object v9, v5, Lacnk;->k:Lacjd;

    .line 263
    .line 264
    iget-object v9, v9, Lacjd;->c:Ljava/util/Set;

    .line 265
    .line 266
    invoke-interface {v9, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    move-result v6

    .line 270
    iget-object v9, v5, Lacnk;->p:Lacnj;

    .line 271
    .line 272
    if-eqz v9, :cond_8

    .line 273
    .line 274
    if-nez v6, :cond_7

    .line 275
    .line 276
    if-eqz v4, :cond_8

    .line 277
    .line 278
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 279
    .line 280
    .line 281
    move-result v10

    .line 282
    if-gez v10, :cond_8

    .line 283
    .line 284
    :cond_7
    invoke-virtual {v9}, Lacnj;->b()Z

    .line 285
    .line 286
    .line 287
    move-result v9

    .line 288
    xor-int/2addr v9, v8

    .line 289
    goto :goto_1

    .line 290
    :cond_8
    move v9, v7

    .line 291
    :goto_1
    if-eqz v6, :cond_9

    .line 292
    .line 293
    if-nez v9, :cond_9

    .line 294
    .line 295
    invoke-virtual {v1}, Lacdg;->g()Z

    .line 296
    .line 297
    .line 298
    move-result v10

    .line 299
    if-nez v10, :cond_9

    .line 300
    .line 301
    if-eqz v4, :cond_9

    .line 302
    .line 303
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 304
    .line 305
    .line 306
    move-result v10

    .line 307
    if-lez v10, :cond_9

    .line 308
    .line 309
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 310
    .line 311
    .line 312
    move-result-object v4

    .line 313
    :cond_9
    if-eqz v6, :cond_a

    .line 314
    .line 315
    if-eqz v9, :cond_b

    .line 316
    .line 317
    :cond_a
    move v8, v7

    .line 318
    :cond_b
    if-eqz v8, :cond_f

    .line 319
    .line 320
    if-eqz v4, :cond_f

    .line 321
    .line 322
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 323
    .line 324
    .line 325
    move-result v6

    .line 326
    if-gez v6, :cond_c

    .line 327
    .line 328
    invoke-virtual {v5}, Lacnk;->u()V

    .line 329
    .line 330
    .line 331
    goto :goto_3

    .line 332
    :cond_c
    iget-object v6, v5, Lacnk;->m:Ljava/lang/Object;

    .line 333
    .line 334
    monitor-enter v6

    .line 335
    :try_start_1
    iget-object v9, v5, Lacnk;->y:Lacnd;

    .line 336
    .line 337
    if-nez v9, :cond_d

    .line 338
    .line 339
    monitor-exit v6

    .line 340
    goto :goto_3

    .line 341
    :cond_d
    invoke-virtual {v9}, Lacnd;->a()Ljava/util/concurrent/Future;

    .line 342
    .line 343
    .line 344
    move-result-object v9

    .line 345
    new-instance v10, Lacnd;

    .line 346
    .line 347
    invoke-direct {v10, v6}, Lacnd;-><init>(Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    iput-object v10, v5, Lacnk;->y:Lacnd;

    .line 351
    .line 352
    monitor-exit v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 353
    if-eqz v9, :cond_e

    .line 354
    .line 355
    invoke-interface {v9, v7}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 356
    .line 357
    .line 358
    :cond_e
    iget-object v6, v5, Lacnk;->i:Ljava/util/concurrent/ScheduledExecutorService;

    .line 359
    .line 360
    new-instance v7, Lacne;

    .line 361
    .line 362
    invoke-direct {v7, v5, v10}, Lacne;-><init>(Lacnk;Lacnd;)V

    .line 363
    .line 364
    .line 365
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 366
    .line 367
    .line 368
    move-result v4

    .line 369
    int-to-long v4, v4

    .line 370
    sget-object v9, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 371
    .line 372
    invoke-interface {v6, v7, v4, v5, v9}, Ljava/util/concurrent/ScheduledExecutorService;->schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;

    .line 373
    .line 374
    .line 375
    move-result-object v4

    .line 376
    invoke-virtual {v10, v4}, Lacnd;->b(Ljava/util/concurrent/Future;)V

    .line 377
    .line 378
    .line 379
    goto :goto_3

    .line 380
    :goto_2
    :try_start_2
    monitor-exit v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 381
    throw v0

    .line 382
    :catchall_0
    move-exception v0

    .line 383
    goto :goto_2

    .line 384
    :cond_f
    :goto_3
    iget-object v4, v0, Lacnh;->b:Lacnk;

    .line 385
    .line 386
    iget-object v6, v4, Lacnk;->m:Ljava/lang/Object;

    .line 387
    .line 388
    monitor-enter v6

    .line 389
    :try_start_3
    iget-object v5, v4, Lacnk;->r:Lacng;

    .line 390
    .line 391
    iget-object v7, v0, Lacnh;->a:Lacni;

    .line 392
    .line 393
    new-instance v9, Ljava/util/ArrayList;

    .line 394
    .line 395
    iget-object v10, v5, Lacng;->d:Ljava/util/Collection;

    .line 396
    .line 397
    invoke-direct {v9, v10}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 398
    .line 399
    .line 400
    invoke-interface {v9, v7}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    invoke-static {v9}, Lj$/util/DesugarCollections;->unmodifiableCollection(Ljava/util/Collection;)Ljava/util/Collection;

    .line 404
    .line 405
    .line 406
    move-result-object v12

    .line 407
    new-instance v9, Lacng;

    .line 408
    .line 409
    iget-object v10, v5, Lacng;->b:Ljava/util/List;

    .line 410
    .line 411
    iget-object v11, v5, Lacng;->c:Ljava/util/Collection;

    .line 412
    .line 413
    iget-object v13, v5, Lacng;->f:Lacni;

    .line 414
    .line 415
    iget-boolean v14, v5, Lacng;->g:Z

    .line 416
    .line 417
    iget-boolean v15, v5, Lacng;->a:Z

    .line 418
    .line 419
    iget-boolean v7, v5, Lacng;->h:Z

    .line 420
    .line 421
    iget v5, v5, Lacng;->e:I

    .line 422
    .line 423
    move/from16 v17, v5

    .line 424
    .line 425
    move/from16 v16, v7

    .line 426
    .line 427
    invoke-direct/range {v9 .. v17}, Lacng;-><init>(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;Lacni;ZZZI)V

    .line 428
    .line 429
    .line 430
    iput-object v9, v4, Lacnk;->r:Lacng;

    .line 431
    .line 432
    if-eqz v8, :cond_11

    .line 433
    .line 434
    iget-object v5, v4, Lacnk;->r:Lacng;

    .line 435
    .line 436
    invoke-virtual {v4, v5}, Lacnk;->w(Lacng;)Z

    .line 437
    .line 438
    .line 439
    move-result v5

    .line 440
    if-nez v5, :cond_10

    .line 441
    .line 442
    iget-object v4, v4, Lacnk;->r:Lacng;

    .line 443
    .line 444
    iget-object v4, v4, Lacng;->d:Ljava/util/Collection;

    .line 445
    .line 446
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 447
    .line 448
    .line 449
    move-result v4

    .line 450
    if-nez v4, :cond_11

    .line 451
    .line 452
    :cond_10
    monitor-exit v6

    .line 453
    return-void

    .line 454
    :cond_11
    monitor-exit v6

    .line 455
    goto/16 :goto_c

    .line 456
    .line 457
    :goto_4
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 458
    throw v0

    .line 459
    :catchall_1
    move-exception v0

    .line 460
    goto :goto_4

    .line 461
    :cond_12
    iget-object v6, v4, Lacnk;->j:Lacnl;

    .line 462
    .line 463
    const-wide/16 v9, 0x0

    .line 464
    .line 465
    if-nez v6, :cond_13

    .line 466
    .line 467
    move v6, v7

    .line 468
    move v15, v8

    .line 469
    goto/16 :goto_8

    .line 470
    .line 471
    :cond_13
    iget-object v11, v1, Lacdg;->o:Lacdd;

    .line 472
    .line 473
    iget-object v12, v6, Lacnl;->f:Ljava/util/Set;

    .line 474
    .line 475
    invoke-interface {v12, v11}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 476
    .line 477
    .line 478
    move-result v11

    .line 479
    invoke-static {v3}, Lacnh;->b(Lacca;)Ljava/lang/Integer;

    .line 480
    .line 481
    .line 482
    move-result-object v12

    .line 483
    iget-object v13, v4, Lacnk;->p:Lacnj;

    .line 484
    .line 485
    if-eqz v13, :cond_15

    .line 486
    .line 487
    if-nez v11, :cond_14

    .line 488
    .line 489
    if-eqz v12, :cond_15

    .line 490
    .line 491
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 492
    .line 493
    .line 494
    move-result v14

    .line 495
    if-gez v14, :cond_15

    .line 496
    .line 497
    :cond_14
    invoke-virtual {v13}, Lacnj;->b()Z

    .line 498
    .line 499
    .line 500
    move-result v13

    .line 501
    xor-int/2addr v13, v8

    .line 502
    goto :goto_5

    .line 503
    :cond_15
    move v13, v7

    .line 504
    :goto_5
    iget v14, v6, Lacnl;->a:I

    .line 505
    .line 506
    iget v15, v5, Lacni;->d:I

    .line 507
    .line 508
    add-int/2addr v15, v8

    .line 509
    if-le v14, v15, :cond_18

    .line 510
    .line 511
    if-nez v13, :cond_18

    .line 512
    .line 513
    if-nez v12, :cond_17

    .line 514
    .line 515
    if-eqz v11, :cond_18

    .line 516
    .line 517
    iget-wide v9, v4, Lacnk;->z:J

    .line 518
    .line 519
    sget-boolean v11, Lacnk;->e:Z

    .line 520
    .line 521
    if-eqz v11, :cond_16

    .line 522
    .line 523
    sget-object v11, Lacnk;->d:Ljava/util/Random;

    .line 524
    .line 525
    invoke-virtual {v11}, Ljava/util/Random;->nextDouble()D

    .line 526
    .line 527
    .line 528
    move-result-wide v11

    .line 529
    const-wide v13, 0x3fd999999999999aL    # 0.4

    .line 530
    .line 531
    .line 532
    .line 533
    .line 534
    mul-double/2addr v11, v13

    .line 535
    const-wide v13, 0x3fe999999999999aL    # 0.8

    .line 536
    .line 537
    .line 538
    .line 539
    .line 540
    add-double/2addr v11, v13

    .line 541
    goto :goto_6

    .line 542
    :cond_16
    sget-object v11, Lacnk;->d:Ljava/util/Random;

    .line 543
    .line 544
    invoke-virtual {v11}, Ljava/util/Random;->nextDouble()D

    .line 545
    .line 546
    .line 547
    move-result-wide v11

    .line 548
    :goto_6
    long-to-double v9, v9

    .line 549
    iget-wide v13, v4, Lacnk;->z:J

    .line 550
    .line 551
    long-to-double v13, v13

    .line 552
    move v15, v8

    .line 553
    move-wide/from16 v16, v9

    .line 554
    .line 555
    iget-wide v8, v6, Lacnl;->d:D

    .line 556
    .line 557
    move-wide/from16 v18, v8

    .line 558
    .line 559
    iget-wide v7, v6, Lacnl;->c:J

    .line 560
    .line 561
    mul-double v13, v13, v18

    .line 562
    .line 563
    double-to-long v9, v13

    .line 564
    invoke-static {v9, v10, v7, v8}, Ljava/lang/Math;->min(JJ)J

    .line 565
    .line 566
    .line 567
    move-result-wide v6

    .line 568
    iput-wide v6, v4, Lacnk;->z:J

    .line 569
    .line 570
    mul-double v9, v16, v11

    .line 571
    .line 572
    double-to-long v6, v9

    .line 573
    move-wide v9, v6

    .line 574
    goto :goto_7

    .line 575
    :cond_17
    move v15, v8

    .line 576
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 577
    .line 578
    .line 579
    move-result v7

    .line 580
    if-ltz v7, :cond_19

    .line 581
    .line 582
    sget-object v7, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 583
    .line 584
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 585
    .line 586
    .line 587
    move-result v8

    .line 588
    int-to-long v8, v8

    .line 589
    invoke-virtual {v7, v8, v9}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 590
    .line 591
    .line 592
    move-result-wide v7

    .line 593
    iget-wide v9, v6, Lacnl;->b:J

    .line 594
    .line 595
    iput-wide v9, v4, Lacnk;->z:J

    .line 596
    .line 597
    move-wide v9, v7

    .line 598
    :goto_7
    move v6, v15

    .line 599
    goto :goto_8

    .line 600
    :cond_18
    move v15, v8

    .line 601
    :cond_19
    const/4 v6, 0x0

    .line 602
    :goto_8
    if-eqz v6, :cond_1c

    .line 603
    .line 604
    iget v1, v5, Lacni;->d:I

    .line 605
    .line 606
    add-int/2addr v1, v15

    .line 607
    const/4 v2, 0x0

    .line 608
    invoke-virtual {v4, v1, v2, v2}, Lacnk;->p(IZZ)Lacni;

    .line 609
    .line 610
    .line 611
    move-result-object v1

    .line 612
    if-eqz v1, :cond_1d

    .line 613
    .line 614
    iget-object v2, v4, Lacnk;->m:Ljava/lang/Object;

    .line 615
    .line 616
    monitor-enter v2

    .line 617
    :try_start_4
    new-instance v3, Lacnd;

    .line 618
    .line 619
    invoke-direct {v3, v2}, Lacnd;-><init>(Ljava/lang/Object;)V

    .line 620
    .line 621
    .line 622
    iput-object v3, v4, Lacnk;->x:Lacnd;

    .line 623
    .line 624
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 625
    iget-object v2, v0, Lacnh;->b:Lacnk;

    .line 626
    .line 627
    new-instance v4, Lwhj;

    .line 628
    .line 629
    const/16 v5, 0xd

    .line 630
    .line 631
    invoke-direct {v4, v0, v3, v1, v5}, Lwhj;-><init>(Lacnh;Lacnd;Lacni;I)V

    .line 632
    .line 633
    .line 634
    iget-object v0, v2, Lacnk;->i:Ljava/util/concurrent/ScheduledExecutorService;

    .line 635
    .line 636
    sget-object v1, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 637
    .line 638
    invoke-interface {v0, v4, v9, v10, v1}, Ljava/util/concurrent/ScheduledExecutorService;->schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    invoke-virtual {v3, v0}, Lacnd;->b(Ljava/util/concurrent/Future;)V

    .line 643
    .line 644
    .line 645
    goto :goto_d

    .line 646
    :goto_9
    :try_start_5
    monitor-exit v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 647
    throw v0

    .line 648
    :catchall_2
    move-exception v0

    .line 649
    goto :goto_9

    .line 650
    :cond_1a
    move v15, v8

    .line 651
    iget-object v1, v0, Lacnh;->b:Lacnk;

    .line 652
    .line 653
    iget-object v2, v0, Lacnh;->a:Lacni;

    .line 654
    .line 655
    iget v3, v2, Lacni;->d:I

    .line 656
    .line 657
    const/4 v4, 0x0

    .line 658
    invoke-virtual {v1, v3, v15, v4}, Lacnk;->p(IZZ)Lacni;

    .line 659
    .line 660
    .line 661
    move-result-object v3

    .line 662
    if-eqz v3, :cond_1d

    .line 663
    .line 664
    iget-boolean v4, v1, Lacnk;->l:Z

    .line 665
    .line 666
    if-eqz v4, :cond_1b

    .line 667
    .line 668
    iget-object v4, v1, Lacnk;->m:Ljava/lang/Object;

    .line 669
    .line 670
    monitor-enter v4

    .line 671
    :try_start_6
    iget-object v5, v1, Lacnk;->r:Lacng;

    .line 672
    .line 673
    new-instance v6, Ljava/util/ArrayList;

    .line 674
    .line 675
    iget-object v7, v5, Lacng;->d:Ljava/util/Collection;

    .line 676
    .line 677
    invoke-direct {v6, v7}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 678
    .line 679
    .line 680
    invoke-interface {v6, v2}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 681
    .line 682
    .line 683
    invoke-interface {v6, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 684
    .line 685
    .line 686
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableCollection(Ljava/util/Collection;)Ljava/util/Collection;

    .line 687
    .line 688
    .line 689
    move-result-object v9

    .line 690
    new-instance v6, Lacng;

    .line 691
    .line 692
    iget-object v7, v5, Lacng;->b:Ljava/util/List;

    .line 693
    .line 694
    iget-object v8, v5, Lacng;->c:Ljava/util/Collection;

    .line 695
    .line 696
    iget-object v10, v5, Lacng;->f:Lacni;

    .line 697
    .line 698
    iget-boolean v11, v5, Lacng;->g:Z

    .line 699
    .line 700
    iget-boolean v12, v5, Lacng;->a:Z

    .line 701
    .line 702
    iget-boolean v13, v5, Lacng;->h:Z

    .line 703
    .line 704
    iget v14, v5, Lacng;->e:I

    .line 705
    .line 706
    invoke-direct/range {v6 .. v14}, Lacng;-><init>(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;Lacni;ZZZI)V

    .line 707
    .line 708
    .line 709
    iput-object v6, v1, Lacnk;->r:Lacng;

    .line 710
    .line 711
    monitor-exit v4

    .line 712
    goto :goto_b

    .line 713
    :goto_a
    monitor-exit v4
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 714
    throw v0

    .line 715
    :catchall_3
    move-exception v0

    .line 716
    goto :goto_a

    .line 717
    :cond_1b
    :goto_b
    iget-object v1, v0, Lacnh;->b:Lacnk;

    .line 718
    .line 719
    new-instance v2, Lachu;

    .line 720
    .line 721
    const/16 v4, 0x13

    .line 722
    .line 723
    invoke-direct {v2, v0, v3, v4}, Lachu;-><init>(Lacnh;Lacni;I)V

    .line 724
    .line 725
    .line 726
    iget-object v0, v1, Lacnk;->g:Ljava/util/concurrent/Executor;

    .line 727
    .line 728
    invoke-interface {v0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 729
    .line 730
    .line 731
    goto :goto_d

    .line 732
    :cond_1c
    :goto_c
    iget-object v4, v0, Lacnh;->b:Lacnk;

    .line 733
    .line 734
    iget-object v0, v0, Lacnh;->a:Lacni;

    .line 735
    .line 736
    invoke-virtual {v4, v0}, Lacnk;->r(Lacni;)V

    .line 737
    .line 738
    .line 739
    iget-object v5, v4, Lacnk;->r:Lacng;

    .line 740
    .line 741
    iget-object v5, v5, Lacng;->f:Lacni;

    .line 742
    .line 743
    if-ne v5, v0, :cond_1d

    .line 744
    .line 745
    invoke-virtual {v4, v1, v2, v3}, Lacnk;->v(Lacdg;Lachc;Lacca;)V

    .line 746
    .line 747
    .line 748
    :cond_1d
    :goto_d
    return-void

    .line 749
    :goto_e
    :try_start_7
    monitor-exit v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 750
    throw v0

    .line 751
    :catchall_4
    move-exception v0

    .line 752
    goto :goto_e
.end method

.method public final c(Lacca;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lacnh;->a:Lacni;

    .line 2
    .line 3
    iget v1, v0, Lacni;->d:I

    .line 4
    .line 5
    if-lez v1, :cond_0

    .line 6
    .line 7
    sget-object v2, Lacnk;->a:Lacbv;

    .line 8
    .line 9
    invoke-virtual {p1, v2}, Lacca;->d(Lacbv;)V

    .line 10
    .line 11
    .line 12
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {p1, v2, v1}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v1, p0, Lacnh;->b:Lacnk;

    .line 20
    .line 21
    invoke-virtual {v1, v0}, Lacnk;->r(Lacni;)V

    .line 22
    .line 23
    .line 24
    iget-object v2, v1, Lacnk;->r:Lacng;

    .line 25
    .line 26
    iget-object v2, v2, Lacng;->f:Lacni;

    .line 27
    .line 28
    if-ne v2, v0, :cond_2

    .line 29
    .line 30
    iget-object v0, v1, Lacnk;->p:Lacnj;

    .line 31
    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    :goto_0
    iget-object v2, v0, Lacnj;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 35
    .line 36
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    iget v4, v0, Lacnj;->a:I

    .line 41
    .line 42
    if-eq v3, v4, :cond_1

    .line 43
    .line 44
    iget v5, v0, Lacnj;->c:I

    .line 45
    .line 46
    add-int/2addr v5, v3

    .line 47
    invoke-static {v5, v4}, Ljava/lang/Math;->min(II)I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    invoke-virtual {v2, v3, v4}, Ljava/util/concurrent/atomic/AtomicInteger;->compareAndSet(II)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    if-nez v2, :cond_1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    iget-object v0, v1, Lacnk;->h:Ljava/util/concurrent/Executor;

    .line 59
    .line 60
    new-instance v1, Lachu;

    .line 61
    .line 62
    const/16 v2, 0x11

    .line 63
    .line 64
    invoke-direct {v1, p0, p1, v2}, Lachu;-><init>(Lacnh;Lacca;I)V

    .line 65
    .line 66
    .line 67
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 68
    .line 69
    .line 70
    :cond_2
    return-void
.end method

.method public final d(Lacoe;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lacnh;->b:Lacnk;

    .line 2
    .line 3
    iget-object v1, v0, Lacnk;->r:Lacng;

    .line 4
    .line 5
    iget-object v1, v1, Lacng;->f:Lacni;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v2, 0x0

    .line 12
    :goto_0
    const-string v3, "Headers should be received prior to messages."

    .line 13
    .line 14
    invoke-static {v2, v3}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iget-object v2, p0, Lacnh;->a:Lacni;

    .line 18
    .line 19
    if-eq v1, v2, :cond_1

    .line 20
    .line 21
    invoke-static {p1}, Lacjc;->g(Lacoe;)V

    .line 22
    .line 23
    .line 24
    goto :goto_1

    .line 25
    :cond_1
    iget-object v0, v0, Lacnk;->h:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    new-instance v1, Lachu;

    .line 28
    .line 29
    const/16 v2, 0x14

    .line 30
    .line 31
    invoke-direct {v1, p0, p1, v2}, Lachu;-><init>(Lacnh;Lacoe;I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 35
    .line 36
    .line 37
    :goto_1
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Lacnh;->b:Lacnk;

    .line 2
    .line 3
    invoke-virtual {v0}, Lacnk;->o()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v0, v0, Lacnk;->h:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    new-instance v1, Lackb;

    .line 12
    .line 13
    const/16 v2, 0xf

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-direct {v1, p0, v2, v3}, Lackb;-><init>(Lacnh;I[B)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method
