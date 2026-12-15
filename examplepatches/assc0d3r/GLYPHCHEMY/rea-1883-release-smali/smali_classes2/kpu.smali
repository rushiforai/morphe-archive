.class public final synthetic Lkpu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkpu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkpu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 8

    .line 1
    iget v0, p0, Lkpu;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/16 v3, 0x12

    .line 7
    .line 8
    const/4 v4, 0x2

    .line 9
    const/4 v5, 0x1

    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, 0x0

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    check-cast p1, Ljava/lang/Void;

    .line 16
    .line 17
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lsij;

    .line 20
    .line 21
    iget-object p0, p0, Lsij;->c:Lacjv;

    .line 22
    .line 23
    invoke-virtual {p0}, Lacjv;->G()Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0

    .line 28
    :pswitch_0
    check-cast p1, Lscn;

    .line 29
    .line 30
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lylb;

    .line 33
    .line 34
    iget-object p0, p0, Lylb;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Landroid/content/Context;

    .line 37
    .line 38
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    new-instance v0, Lwys;

    .line 43
    .line 44
    const/4 v1, 0x4

    .line 45
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 46
    .line 47
    .line 48
    const-class v1, Lsbk;

    .line 49
    .line 50
    invoke-virtual {p0, v1, v6}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_2

    .line 63
    .line 64
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    check-cast v2, Ljava/lang/Class;

    .line 69
    .line 70
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    instance-of v3, v2, Lsbk;

    .line 75
    .line 76
    if-eqz v3, :cond_0

    .line 77
    .line 78
    check-cast v2, Lsbk;

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_0
    move-object v2, v6

    .line 82
    :goto_1
    if-eqz v2, :cond_1

    .line 83
    .line 84
    invoke-interface {v2, p1}, Lsbk;->a(Lscn;)Ljava/util/concurrent/Callable;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    :cond_1
    goto :goto_0

    .line 92
    :cond_2
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    new-instance p1, Ljava/util/ArrayList;

    .line 97
    .line 98
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 99
    .line 100
    .line 101
    move-object v0, p0

    .line 102
    check-cast v0, Lxed;

    .line 103
    .line 104
    iget v0, v0, Lxed;->d:I

    .line 105
    .line 106
    :goto_2
    if-ge v7, v0, :cond_3

    .line 107
    .line 108
    invoke-interface {p0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    check-cast v1, Ljava/util/concurrent/Callable;

    .line 113
    .line 114
    invoke-interface {v1}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    check-cast v1, Lycb;

    .line 119
    .line 120
    invoke-interface {p1, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    add-int/lit8 v7, v7, 0x1

    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_3
    invoke-static {p1}, Lxku;->ae(Ljava/lang/Iterable;)Lycb;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    return-object p0

    .line 131
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 132
    .line 133
    iget-object v0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 134
    .line 135
    monitor-enter v0

    .line 136
    :try_start_0
    move-object p0, v0

    .line 137
    check-cast p0, Lrye;

    .line 138
    .line 139
    iget-object p0, p0, Lrye;->e:Lycb;

    .line 140
    .line 141
    if-nez p0, :cond_4

    .line 142
    .line 143
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 144
    .line 145
    const-string p1, "storageAdapterFuture is null, please call onCreate() first."

    .line 146
    .line 147
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    monitor-exit v0

    .line 155
    return-object p0

    .line 156
    :cond_4
    monitor-exit v0

    .line 157
    return-object p0

    .line 158
    :goto_3
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 159
    throw p0

    .line 160
    :catchall_0
    move-exception p0

    .line 161
    goto :goto_3

    .line 162
    :pswitch_2
    check-cast p1, Ljava/lang/Void;

    .line 163
    .line 164
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast p0, Lqrw;

    .line 167
    .line 168
    iget-object p0, p0, Lqrw;->e:Lqro;

    .line 169
    .line 170
    iget-object p1, p0, Lqro;->d:Lqrp;

    .line 171
    .line 172
    invoke-interface {p1}, Lqrp;->d()Ljava/io/File;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    if-nez p1, :cond_5

    .line 177
    .line 178
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 179
    .line 180
    const-string p1, "Config file is null."

    .line 181
    .line 182
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    return-object p0

    .line 190
    :cond_5
    iget-object p0, p0, Lqro;->b:Lycf;

    .line 191
    .line 192
    new-instance v0, Liuo;

    .line 193
    .line 194
    invoke-direct {v0, p1, v3}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 195
    .line 196
    .line 197
    invoke-static {v0, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    return-object p0

    .line 202
    :pswitch_3
    check-cast p1, Ljava/lang/Integer;

    .line 203
    .line 204
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 205
    .line 206
    .line 207
    move-result v0

    .line 208
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast p0, Lqro;

    .line 211
    .line 212
    invoke-virtual {p0, v0}, Lqro;->c(I)Lorm;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    iget-object p0, p0, Lqro;->f:Lqrz;

    .line 217
    .line 218
    sget-object v1, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 219
    .line 220
    iget-object p0, p0, Lqrz;->a:Ljava/lang/String;

    .line 221
    .line 222
    new-array v2, v4, [Ljava/lang/Object;

    .line 223
    .line 224
    aput-object p0, v2, v7

    .line 225
    .line 226
    aput-object p1, v2, v5

    .line 227
    .line 228
    const-string p0, "%s: Failed to load partition %d"

    .line 229
    .line 230
    invoke-virtual {v0, v1, p0, v2}, Lorm;->H(Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    move-object p0, v0

    .line 234
    return-object p0

    .line 235
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 236
    .line 237
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 238
    .line 239
    move-object p1, p0

    .line 240
    check-cast p1, Lqro;

    .line 241
    .line 242
    iget-object v0, p1, Lqro;->f:Lqrz;

    .line 243
    .line 244
    iget-boolean v1, v0, Lqrz;->d:Z

    .line 245
    .line 246
    const-string v2, "DelegatedPartitionLoader.java"

    .line 247
    .line 248
    if-eqz v1, :cond_6

    .line 249
    .line 250
    sget-object p0, Lqro;->a:Lxhg;

    .line 251
    .line 252
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    check-cast p0, Lxhd;

    .line 257
    .line 258
    const-string p1, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 259
    .line 260
    const-string v1, "maybePreloadPartitions"

    .line 261
    .line 262
    const/16 v3, 0xae

    .line 263
    .line 264
    invoke-interface {p0, p1, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    check-cast p0, Lxhd;

    .line 269
    .line 270
    iget-object p1, v0, Lqrz;->a:Ljava/lang/String;

    .line 271
    .line 272
    const-string v0, "%s: Skip loading partitions, partitions will be loaded on demand instead."

    .line 273
    .line 274
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 275
    .line 276
    .line 277
    invoke-static {v6}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    return-object p0

    .line 282
    :cond_6
    iget-boolean v1, v0, Lqrz;->b:Z

    .line 283
    .line 284
    if-nez v1, :cond_7

    .line 285
    .line 286
    sget-object p0, Lqro;->a:Lxhg;

    .line 287
    .line 288
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    check-cast p0, Lxhd;

    .line 293
    .line 294
    const-string p1, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 295
    .line 296
    const-string v1, "maybePreloadPartitions"

    .line 297
    .line 298
    const/16 v3, 0xb4

    .line 299
    .line 300
    invoke-interface {p0, p1, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    check-cast p0, Lxhd;

    .line 305
    .line 306
    iget-object p1, v0, Lqrz;->a:Ljava/lang/String;

    .line 307
    .line 308
    const-string v0, "%s: Skip loading partitions, partitions will not be kept in memory."

    .line 309
    .line 310
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    invoke-static {v6}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    return-object p0

    .line 318
    :cond_7
    iget v1, v0, Lqrz;->c:I

    .line 319
    .line 320
    if-gtz v1, :cond_8

    .line 321
    .line 322
    sget-object p0, Lqro;->a:Lxhg;

    .line 323
    .line 324
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    check-cast p0, Lxhd;

    .line 329
    .line 330
    const-string p1, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 331
    .line 332
    const-string v1, "maybePreloadPartitions"

    .line 333
    .line 334
    const/16 v3, 0xba

    .line 335
    .line 336
    invoke-interface {p0, p1, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    check-cast p0, Lxhd;

    .line 341
    .line 342
    iget-object p1, v0, Lqrz;->a:Ljava/lang/String;

    .line 343
    .line 344
    const-string v0, "%s: Skip loading partitions, maxNumPartitionsKeptInMemory is non-positive."

    .line 345
    .line 346
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 347
    .line 348
    .line 349
    invoke-static {v6}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    return-object p0

    .line 354
    :cond_8
    iget-object v2, p1, Lqro;->d:Lqrp;

    .line 355
    .line 356
    invoke-interface {v2}, Lqrp;->a()I

    .line 357
    .line 358
    .line 359
    move-result v2

    .line 360
    invoke-static {v2, v1}, Ljava/lang/Math;->min(II)I

    .line 361
    .line 362
    .line 363
    move-result v1

    .line 364
    iget-object v2, p1, Lqro;->c:Lmph;

    .line 365
    .line 366
    add-int/lit8 v1, v1, -0x1

    .line 367
    .line 368
    invoke-interface {v2}, Lmph;->e()Lj$/time/Instant;

    .line 369
    .line 370
    .line 371
    move-result-object v2

    .line 372
    invoke-static {v7, v1}, Lj$/util/stream/IntStream$-CC;->rangeClosed(II)Lj$/util/stream/IntStream;

    .line 373
    .line 374
    .line 375
    move-result-object v1

    .line 376
    invoke-interface {v1}, Lj$/util/stream/IntStream;->boxed()Lj$/util/stream/Stream;

    .line 377
    .line 378
    .line 379
    move-result-object v1

    .line 380
    sget-object v4, Lwwd;->b:Lj$/util/stream/Collector;

    .line 381
    .line 382
    invoke-interface {v1, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    move-result-object v1

    .line 386
    check-cast v1, Lxaf;

    .line 387
    .line 388
    iget-boolean v0, v0, Lqrz;->e:Z

    .line 389
    .line 390
    if-eqz v0, :cond_9

    .line 391
    .line 392
    invoke-virtual {p1, v1}, Lqro;->a(Lxaf;)Lorm;

    .line 393
    .line 394
    .line 395
    move-result-object p1

    .line 396
    goto :goto_4

    .line 397
    :cond_9
    invoke-virtual {p1, v1}, Lqro;->b(Lxaf;)Lorm;

    .line 398
    .line 399
    .line 400
    move-result-object p1

    .line 401
    :goto_4
    invoke-virtual {p1}, Lorm;->r()Lorm;

    .line 402
    .line 403
    .line 404
    move-result-object p1

    .line 405
    new-instance v0, Lnwe;

    .line 406
    .line 407
    invoke-direct {v0, p0, v2, v3, v6}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 408
    .line 409
    .line 410
    new-instance p0, Lmta;

    .line 411
    .line 412
    const/4 v1, 0x7

    .line 413
    invoke-direct {p0, v1}, Lmta;-><init>(I)V

    .line 414
    .line 415
    .line 416
    sget-object v1, Lyav;->a:Lyav;

    .line 417
    .line 418
    invoke-virtual {p1, v0, p0, v1}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 419
    .line 420
    .line 421
    move-object p0, p1

    .line 422
    return-object p0

    .line 423
    :pswitch_5
    check-cast p1, Lqne;

    .line 424
    .line 425
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 426
    .line 427
    if-eqz p1, :cond_a

    .line 428
    .line 429
    move-object v0, p0

    .line 430
    check-cast v0, Lqnf;

    .line 431
    .line 432
    iget-object v0, v0, Lqnf;->e:Lj$/time/Duration;

    .line 433
    .line 434
    invoke-virtual {p1, v0}, Lqne;->a(Lj$/time/Duration;)Z

    .line 435
    .line 436
    .line 437
    move-result v0

    .line 438
    if-nez v0, :cond_a

    .line 439
    .line 440
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 441
    .line 442
    .line 443
    move-result-object p0

    .line 444
    return-object p0

    .line 445
    :cond_a
    move-object v0, p0

    .line 446
    check-cast v0, Lqnf;

    .line 447
    .line 448
    iget-object v1, v0, Lqnf;->b:Lwsj;

    .line 449
    .line 450
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 455
    .line 456
    .line 457
    move-result-object v1

    .line 458
    new-instance v2, Loej;

    .line 459
    .line 460
    const/4 v3, 0x6

    .line 461
    invoke-direct {v2, v3}, Loej;-><init>(I)V

    .line 462
    .line 463
    .line 464
    iget-object v3, v0, Lqnf;->g:Lycf;

    .line 465
    .line 466
    invoke-virtual {v1, v2, v3}, Lorm;->g(Lwrm;Ljava/util/concurrent/Executor;)Lorm;

    .line 467
    .line 468
    .line 469
    move-result-object v1

    .line 470
    new-instance v2, Locl;

    .line 471
    .line 472
    const/16 v4, 0x11

    .line 473
    .line 474
    invoke-direct {v2, p0, v4}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 475
    .line 476
    .line 477
    invoke-virtual {v1, v2, v3}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 478
    .line 479
    .line 480
    move-result-object p0

    .line 481
    iput-object p0, v0, Lqnf;->i:Lorm;

    .line 482
    .line 483
    invoke-virtual {p0}, Lorm;->m()Lorm;

    .line 484
    .line 485
    .line 486
    move-result-object p0

    .line 487
    iget-object v0, v0, Lqnf;->f:Lj$/time/Duration;

    .line 488
    .line 489
    invoke-virtual {p0, v0, v3}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    if-eqz p1, :cond_14

    .line 494
    .line 495
    const-class v0, Ljava/lang/Throwable;

    .line 496
    .line 497
    invoke-virtual {p0, v0, p1}, Lorm;->a(Ljava/lang/Class;Ljava/lang/Object;)Lorm;

    .line 498
    .line 499
    .line 500
    move-result-object p0

    .line 501
    return-object p0

    .line 502
    :pswitch_6
    check-cast p1, Lwyx;

    .line 503
    .line 504
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 505
    .line 506
    .line 507
    move-result v0

    .line 508
    if-eqz v0, :cond_c

    .line 509
    .line 510
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 511
    .line 512
    check-cast p0, Lpiq;

    .line 513
    .line 514
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 515
    .line 516
    if-eqz v0, :cond_c

    .line 517
    .line 518
    sget-object p1, Lpiq;->a:Lxhg;

    .line 519
    .line 520
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 521
    .line 522
    .line 523
    move-result-object p1

    .line 524
    check-cast p1, Lxhd;

    .line 525
    .line 526
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 527
    .line 528
    const-string v3, "startLoadingInputMethodEntrySettings"

    .line 529
    .line 530
    const/16 v4, 0x350

    .line 531
    .line 532
    const-string v5, "InputMethodEntryManager.java"

    .line 533
    .line 534
    invoke-interface {p1, v0, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 535
    .line 536
    .line 537
    move-result-object p1

    .line 538
    check-cast p1, Lxhd;

    .line 539
    .line 540
    const-string v0, "The entries list is empty, start to load default entry"

    .line 541
    .line 542
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 543
    .line 544
    .line 545
    invoke-virtual {p0, v2}, Lpiq;->B(I)V

    .line 546
    .line 547
    .line 548
    iget-object p1, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 549
    .line 550
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c:Ljava/lang/String;

    .line 551
    .line 552
    if-eqz p1, :cond_b

    .line 553
    .line 554
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    invoke-virtual {p0, v0}, Lpiq;->f(Lskw;)Lycb;

    .line 559
    .line 560
    .line 561
    move-result-object p0

    .line 562
    new-instance v0, Lgeg;

    .line 563
    .line 564
    invoke-direct {v0, p1, v1}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 565
    .line 566
    .line 567
    sget-object p1, Lyav;->a:Lyav;

    .line 568
    .line 569
    invoke-static {p0, v0, p1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 570
    .line 571
    .line 572
    move-result-object p0

    .line 573
    return-object p0

    .line 574
    :cond_b
    new-instance p0, Ljava/lang/NullPointerException;

    .line 575
    .line 576
    const-string p1, "The default language is null"

    .line 577
    .line 578
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 579
    .line 580
    .line 581
    throw p0

    .line 582
    :cond_c
    if-nez p1, :cond_d

    .line 583
    .line 584
    sget-object p0, Lybx;->a:Lycb;

    .line 585
    .line 586
    return-object p0

    .line 587
    :cond_d
    new-instance p0, Lybx;

    .line 588
    .line 589
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 590
    .line 591
    .line 592
    return-object p0

    .line 593
    :pswitch_7
    check-cast p1, Lj$/util/Optional;

    .line 594
    .line 595
    sget-object p1, Losl;->i:Lomh;

    .line 596
    .line 597
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 598
    .line 599
    .line 600
    move-result-object p1

    .line 601
    check-cast p1, Ljava/lang/String;

    .line 602
    .line 603
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 604
    .line 605
    check-cast p0, Lotn;

    .line 606
    .line 607
    iget-object v0, p0, Lotn;->d:Ljava/lang/String;

    .line 608
    .line 609
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 610
    .line 611
    .line 612
    move-result p1

    .line 613
    if-nez p1, :cond_e

    .line 614
    .line 615
    invoke-virtual {p0}, Lotn;->a()Lorm;

    .line 616
    .line 617
    .line 618
    move-result-object p0

    .line 619
    return-object p0

    .line 620
    :cond_e
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 621
    .line 622
    .line 623
    move-result-object p0

    .line 624
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 625
    .line 626
    .line 627
    move-result-object p0

    .line 628
    return-object p0

    .line 629
    :pswitch_8
    check-cast p1, Lyxb;

    .line 630
    .line 631
    sget-object v0, Loso;->a:Locc;

    .line 632
    .line 633
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    move-result-object p1

    .line 637
    check-cast p1, Lyxb;

    .line 638
    .line 639
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 640
    .line 641
    check-cast p0, Lyxm;

    .line 642
    .line 643
    invoke-virtual {p1, p0}, Lyxb;->b(Lyxm;)Lycb;

    .line 644
    .line 645
    .line 646
    move-result-object p0

    .line 647
    return-object p0

    .line 648
    :pswitch_9
    check-cast p1, Lyxb;

    .line 649
    .line 650
    sget-object v0, Loso;->a:Locc;

    .line 651
    .line 652
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 653
    .line 654
    .line 655
    move-result-object p1

    .line 656
    check-cast p1, Lyxb;

    .line 657
    .line 658
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 659
    .line 660
    check-cast p0, Lyxm;

    .line 661
    .line 662
    invoke-virtual {p1, p0}, Lyxb;->b(Lyxm;)Lycb;

    .line 663
    .line 664
    .line 665
    move-result-object p0

    .line 666
    return-object p0

    .line 667
    :pswitch_a
    check-cast p1, Lyxb;

    .line 668
    .line 669
    sget-object v0, Loso;->a:Locc;

    .line 670
    .line 671
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 672
    .line 673
    .line 674
    move-result-object p1

    .line 675
    check-cast p1, Lyxb;

    .line 676
    .line 677
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 678
    .line 679
    check-cast p0, Laawz;

    .line 680
    .line 681
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 682
    .line 683
    .line 684
    move-result-object p0

    .line 685
    check-cast p0, Lyxg;

    .line 686
    .line 687
    iget-object v0, p1, Lacrs;->a:Labza;

    .line 688
    .line 689
    sget-object v1, Lyxc;->b:Lacce;

    .line 690
    .line 691
    if-nez v1, :cond_10

    .line 692
    .line 693
    const-class v2, Lyxc;

    .line 694
    .line 695
    monitor-enter v2

    .line 696
    :try_start_1
    sget-object v1, Lyxc;->b:Lacce;

    .line 697
    .line 698
    if-nez v1, :cond_f

    .line 699
    .line 700
    invoke-static {}, Lacce;->c()Laccb;

    .line 701
    .line 702
    .line 703
    move-result-object v1

    .line 704
    sget-object v3, Laccd;->a:Laccd;

    .line 705
    .line 706
    iput-object v3, v1, Laccb;->c:Laccd;

    .line 707
    .line 708
    const-string v3, "google.internal.gboard.imagen.v1.ImagenService"

    .line 709
    .line 710
    const-string v4, "ProofRead"

    .line 711
    .line 712
    invoke-static {v3, v4}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v3

    .line 716
    iput-object v3, v1, Laccb;->d:Ljava/lang/String;

    .line 717
    .line 718
    invoke-virtual {v1}, Laccb;->b()V

    .line 719
    .line 720
    .line 721
    sget-object v3, Lyxg;->a:Lyxg;

    .line 722
    .line 723
    sget-object v4, Lacro;->a:Laawt;

    .line 724
    .line 725
    new-instance v4, Lacrm;

    .line 726
    .line 727
    invoke-direct {v4, v3}, Lacrm;-><init>(Laayi;)V

    .line 728
    .line 729
    .line 730
    iput-object v4, v1, Laccb;->a:Laccc;

    .line 731
    .line 732
    sget-object v3, Lyxi;->a:Lyxi;

    .line 733
    .line 734
    new-instance v4, Lacrm;

    .line 735
    .line 736
    invoke-direct {v4, v3}, Lacrm;-><init>(Laayi;)V

    .line 737
    .line 738
    .line 739
    iput-object v4, v1, Laccb;->b:Laccc;

    .line 740
    .line 741
    invoke-virtual {v1}, Laccb;->a()Lacce;

    .line 742
    .line 743
    .line 744
    move-result-object v1

    .line 745
    sput-object v1, Lyxc;->b:Lacce;

    .line 746
    .line 747
    :cond_f
    monitor-exit v2

    .line 748
    goto :goto_6

    .line 749
    :goto_5
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 750
    throw p0

    .line 751
    :catchall_1
    move-exception p0

    .line 752
    goto :goto_5

    .line 753
    :cond_10
    :goto_6
    iget-object p1, p1, Lacrs;->b:Labyz;

    .line 754
    .line 755
    invoke-virtual {v0, v1, p1}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 756
    .line 757
    .line 758
    move-result-object p1

    .line 759
    invoke-static {p1, p0}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 760
    .line 761
    .line 762
    move-result-object p0

    .line 763
    return-object p0

    .line 764
    :pswitch_b
    check-cast p1, Lntb;

    .line 765
    .line 766
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 767
    .line 768
    check-cast p0, Ljava/lang/String;

    .line 769
    .line 770
    invoke-interface {p1, p0}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 771
    .line 772
    .line 773
    move-result-object p0

    .line 774
    return-object p0

    .line 775
    :pswitch_c
    check-cast p1, Lntb;

    .line 776
    .line 777
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 778
    .line 779
    check-cast p0, Ljava/lang/String;

    .line 780
    .line 781
    invoke-interface {p1, p0}, Lntb;->c(Ljava/lang/String;)Lorm;

    .line 782
    .line 783
    .line 784
    move-result-object p0

    .line 785
    return-object p0

    .line 786
    :pswitch_d
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 787
    .line 788
    check-cast p0, Lnsh;

    .line 789
    .line 790
    iget-object v0, p0, Lnsh;->d:Ljava/util/concurrent/Executor;

    .line 791
    .line 792
    iget-object p0, p0, Lnsh;->a:Landroid/content/Context;

    .line 793
    .line 794
    check-cast p1, Lwyx;

    .line 795
    .line 796
    invoke-static {p0, p1, v0}, Lnsx;->b(Landroid/content/Context;Lwyx;Ljava/util/concurrent/Executor;)Lorm;

    .line 797
    .line 798
    .line 799
    move-result-object p0

    .line 800
    return-object p0

    .line 801
    :pswitch_e
    check-cast p1, Ljava/lang/Long;

    .line 802
    .line 803
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 804
    .line 805
    .line 806
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast p0, Llba;

    .line 809
    .line 810
    iget-object v0, p0, Llba;->d:Llaw;

    .line 811
    .line 812
    iget-object v0, v0, Llaw;->a:Ljava/net/URI;

    .line 813
    .line 814
    new-array v1, v4, [Ljava/lang/Object;

    .line 815
    .line 816
    aput-object p1, v1, v7

    .line 817
    .line 818
    aput-object v0, v1, v5

    .line 819
    .line 820
    iget-object v2, p0, Llba;->j:Llbk;

    .line 821
    .line 822
    const-string v3, "Response body written. bytesWritten=%d, uri=%s"

    .line 823
    .line 824
    invoke-virtual {v2, v3, v1}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 825
    .line 826
    .line 827
    new-array v1, v5, [Ljava/lang/Object;

    .line 828
    .line 829
    aput-object v0, v1, v7

    .line 830
    .line 831
    const-string v0, "Request complete, closing. uri=%s"

    .line 832
    .line 833
    invoke-virtual {v2, v0, v1}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 834
    .line 835
    .line 836
    iget-object p0, p0, Llba;->g:Lxnu;

    .line 837
    .line 838
    invoke-virtual {p0}, Lxnu;->close()V

    .line 839
    .line 840
    .line 841
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 842
    .line 843
    .line 844
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 845
    .line 846
    .line 847
    move-result-wide p0

    .line 848
    new-instance v0, Llbb;

    .line 849
    .line 850
    invoke-direct {v0, p0, p1}, Llbb;-><init>(J)V

    .line 851
    .line 852
    .line 853
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 854
    .line 855
    .line 856
    move-result-object p0

    .line 857
    return-object p0

    .line 858
    :pswitch_f
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 859
    .line 860
    check-cast p0, Llba;

    .line 861
    .line 862
    iget-object p0, p0, Llba;->g:Lxnu;

    .line 863
    .line 864
    check-cast p1, Ljava/lang/Throwable;

    .line 865
    .line 866
    invoke-virtual {p0}, Lxnu;->close()V

    .line 867
    .line 868
    .line 869
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 870
    .line 871
    .line 872
    move-result-object p0

    .line 873
    return-object p0

    .line 874
    :pswitch_10
    check-cast p1, Llbt;

    .line 875
    .line 876
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 877
    .line 878
    .line 879
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 880
    .line 881
    move-object v0, p0

    .line 882
    check-cast v0, Llba;

    .line 883
    .line 884
    iget-object v3, v0, Llba;->g:Lxnu;

    .line 885
    .line 886
    invoke-virtual {v3, p1}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 887
    .line 888
    .line 889
    iget-object v3, v0, Llba;->d:Llaw;

    .line 890
    .line 891
    iget-object v4, v3, Llaw;->a:Ljava/net/URI;

    .line 892
    .line 893
    new-array v5, v5, [Ljava/lang/Object;

    .line 894
    .line 895
    aput-object v4, v5, v7

    .line 896
    .line 897
    iget-object v4, v0, Llba;->j:Llbk;

    .line 898
    .line 899
    const-string v6, "Got URL response, starting to read response body. uri=%s"

    .line 900
    .line 901
    invoke-virtual {v4, v6, v5}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 902
    .line 903
    .line 904
    iget-object v4, v3, Llaw;->f:Lvnn;

    .line 905
    .line 906
    sget-object v5, Lybx;->a:Lycb;

    .line 907
    .line 908
    iget-object v3, v3, Llaw;->b:Lwzu;

    .line 909
    .line 910
    const-string v6, "Range"

    .line 911
    .line 912
    invoke-virtual {v3, v6}, Lwzu;->s(Ljava/lang/Object;)Z

    .line 913
    .line 914
    .line 915
    move-result v3

    .line 916
    if-nez v3, :cond_11

    .line 917
    .line 918
    iget-object v3, v0, Llba;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 919
    .line 920
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 921
    .line 922
    .line 923
    move-result v3

    .line 924
    if-eqz v3, :cond_12

    .line 925
    .line 926
    :cond_11
    invoke-interface {p1}, Llbt;->a()I

    .line 927
    .line 928
    .line 929
    move-result v3

    .line 930
    const/16 v6, 0xce

    .line 931
    .line 932
    if-eq v3, v6, :cond_12

    .line 933
    .line 934
    invoke-virtual {v4}, Lvnn;->a()Lycb;

    .line 935
    .line 936
    .line 937
    move-result-object v5

    .line 938
    :cond_12
    invoke-static {v5}, Lybv;->v(Lycb;)Lybv;

    .line 939
    .line 940
    .line 941
    move-result-object v3

    .line 942
    new-instance v5, Livy;

    .line 943
    .line 944
    invoke-direct {v5, p1, v4, v1}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 945
    .line 946
    .line 947
    iget-object v0, v0, Llba;->e:Ljava/util/concurrent/Executor;

    .line 948
    .line 949
    invoke-virtual {v3, v5, v0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 950
    .line 951
    .line 952
    move-result-object v1

    .line 953
    new-instance v3, Livy;

    .line 954
    .line 955
    const/16 v4, 0x14

    .line 956
    .line 957
    invoke-direct {v3, p0, p1, v4}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 958
    .line 959
    .line 960
    invoke-virtual {v1, v3, v0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 961
    .line 962
    .line 963
    move-result-object p0

    .line 964
    new-instance p1, Llax;

    .line 965
    .line 966
    invoke-direct {p1, v2}, Llax;-><init>(I)V

    .line 967
    .line 968
    .line 969
    sget-object v0, Lyav;->a:Lyav;

    .line 970
    .line 971
    const-class v1, Ljava/io/IOException;

    .line 972
    .line 973
    invoke-virtual {p0, v1, p1, v0}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 974
    .line 975
    .line 976
    move-result-object p0

    .line 977
    goto :goto_7

    .line 978
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 979
    .line 980
    sget-object p1, Lkuq;->a:Lxhg;

    .line 981
    .line 982
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 983
    .line 984
    goto :goto_7

    .line 985
    :pswitch_12
    check-cast p1, Luiu;

    .line 986
    .line 987
    invoke-virtual {p1}, Luiu;->e()Z

    .line 988
    .line 989
    .line 990
    move-result p1

    .line 991
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 992
    .line 993
    if-nez p1, :cond_13

    .line 994
    .line 995
    move-object p1, p0

    .line 996
    check-cast p1, Lkpv;

    .line 997
    .line 998
    iget-object p1, p1, Lkpv;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 999
    .line 1000
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1001
    .line 1002
    .line 1003
    move-result-object p1

    .line 1004
    check-cast p1, Lfyv;

    .line 1005
    .line 1006
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 1007
    .line 1008
    .line 1009
    move-result p1

    .line 1010
    if-nez p1, :cond_13

    .line 1011
    .line 1012
    sget-object p0, Lfza;->a:Lfyv;

    .line 1013
    .line 1014
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1015
    .line 1016
    .line 1017
    move-result-object p0

    .line 1018
    goto :goto_7

    .line 1019
    :cond_13
    check-cast p0, Lkpv;

    .line 1020
    .line 1021
    iget-object p0, p0, Lkpv;->g:Lfza;

    .line 1022
    .line 1023
    const-string p1, "saft_model"

    .line 1024
    .line 1025
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 1026
    .line 1027
    .line 1028
    move-result-object p0

    .line 1029
    goto :goto_7

    .line 1030
    :pswitch_13
    check-cast p1, Luhz;

    .line 1031
    .line 1032
    iget-object p0, p0, Lkpu;->a:Ljava/lang/Object;

    .line 1033
    .line 1034
    new-instance p1, Lkpt;

    .line 1035
    .line 1036
    check-cast p0, Lkpv;

    .line 1037
    .line 1038
    iget-object p0, p0, Lkpv;->g:Lfza;

    .line 1039
    .line 1040
    invoke-interface {p0}, Lfza;->a()Lfyq;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v0

    .line 1044
    invoke-direct {p1, v0, v7}, Lkpt;-><init>(Lfyq;I)V

    .line 1045
    .line 1046
    .line 1047
    sget-object v0, Lukc;->a:Lukc;

    .line 1048
    .line 1049
    const-string v1, "saft_model"

    .line 1050
    .line 1051
    invoke-interface {p0, v1, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 1052
    .line 1053
    .line 1054
    move-result-object p0

    .line 1055
    :cond_14
    :goto_7
    return-object p0

    .line 1056
    nop

    .line 1057
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
