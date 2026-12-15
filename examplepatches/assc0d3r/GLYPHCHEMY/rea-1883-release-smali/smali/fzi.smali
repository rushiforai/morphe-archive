.class final Lfzi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:Lfzq;


# direct methods
.method public constructor <init>(Lfzq;Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfzi;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfzi;->b:Lfzq;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 13

    .line 1
    sget-object v0, Lfzq;->d:Lxhg;

    .line 2
    .line 3
    iget-object v0, p0, Lfzi;->b:Lfzq;

    .line 4
    .line 5
    iget-object v1, v0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x0

    .line 12
    if-nez v2, :cond_4

    .line 13
    .line 14
    const-string v2, "SuperpacksManagerImpl.initializeInternal"

    .line 15
    .line 16
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const-string v2, "SuperpacksManagerImpl.java"

    .line 20
    .line 21
    :try_start_0
    sget-object v4, Lfzq;->d:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    check-cast v4, Lxhd;

    .line 28
    .line 29
    const-string v5, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksManagerImpl"

    .line 30
    .line 31
    const-string v6, "initializeInternal"

    .line 32
    .line 33
    const/16 v7, 0x1c6

    .line 34
    .line 35
    invoke-interface {v4, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lxhd;

    .line 40
    .line 41
    const-string v5, "initializeInternal()"

    .line 42
    .line 43
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    new-instance v4, Lfyy;

    .line 47
    .line 48
    iget-object v5, v0, Lfzq;->h:Lqhw;

    .line 49
    .line 50
    invoke-direct {v4, v5}, Lfyy;-><init>(Lqhw;)V

    .line 51
    .line 52
    .line 53
    iget-object v5, v0, Lfzq;->g:Landroid/app/Application;

    .line 54
    .line 55
    invoke-virtual {v5}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    new-instance v7, Luim;

    .line 60
    .line 61
    invoke-direct {v7, v6}, Luim;-><init>(Landroid/content/Context;)V

    .line 62
    .line 63
    .line 64
    const-wide/32 v8, 0x3e800000

    .line 65
    .line 66
    .line 67
    iput-wide v8, v7, Luim;->g:J

    .line 68
    .line 69
    iput-object v4, v7, Luim;->h:Luiq;

    .line 70
    .line 71
    iget-object v4, v0, Lfzq;->i:Lyce;

    .line 72
    .line 73
    iput-object v4, v7, Luim;->f:Lyce;

    .line 74
    .line 75
    sget-object v4, Lulc;->a:Ljava/util/Set;

    .line 76
    .line 77
    const/4 v4, 0x2

    .line 78
    iput v4, v7, Luim;->j:I

    .line 79
    .line 80
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    const/16 v8, 0x9

    .line 85
    .line 86
    invoke-virtual {v6, v8}, Lnqa;->b(I)Lycf;

    .line 87
    .line 88
    .line 89
    move-result-object v6

    .line 90
    new-instance v8, Lupl;

    .line 91
    .line 92
    invoke-direct {v8, v6}, Lupl;-><init>(Lyce;)V

    .line 93
    .line 94
    .line 95
    iget-object v6, v7, Luim;->c:Luka;

    .line 96
    .line 97
    invoke-virtual {v6, v8, v3}, Luka;->a(Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 101
    .line 102
    .line 103
    move-result-object v6

    .line 104
    invoke-virtual {v6, v4}, Lnqa;->b(I)Lycf;

    .line 105
    .line 106
    .line 107
    move-result-object v4

    .line 108
    sget-object v6, Lunv;->a:Lvki;

    .line 109
    .line 110
    new-instance v8, Lunq;

    .line 111
    .line 112
    invoke-direct {v8, v4, v6}, Lunq;-><init>(Lyce;Lvki;)V

    .line 113
    .line 114
    .line 115
    iget-object v4, v7, Luim;->d:Luka;

    .line 116
    .line 117
    invoke-virtual {v4, v8, v3}, Luka;->a(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    invoke-static {}, Ldtk;->m()Z

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    invoke-static {v5}, Lfzq;->t(Landroid/content/Context;)Lurb;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    sget-wide v8, Luqs;->a:J

    .line 129
    .line 130
    new-instance v8, Luqr;

    .line 131
    .line 132
    invoke-direct {v8}, Luqr;-><init>()V

    .line 133
    .line 134
    .line 135
    iput-object v5, v8, Luqr;->a:Landroid/content/Context;

    .line 136
    .line 137
    const/4 v9, 0x1

    .line 138
    xor-int/2addr v4, v9

    .line 139
    iput-boolean v4, v8, Luqr;->c:Z

    .line 140
    .line 141
    iput-object v6, v8, Luqr;->b:Lurb;

    .line 142
    .line 143
    iget-object v4, v8, Luqr;->e:Lucj;

    .line 144
    .line 145
    if-nez v4, :cond_0

    .line 146
    .line 147
    iget-object v4, v8, Luqr;->a:Landroid/content/Context;

    .line 148
    .line 149
    invoke-static {v4}, Lumv;->b(Landroid/content/Context;)Lumv;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    new-instance v10, Lucj;

    .line 154
    .line 155
    invoke-direct {v10, v4}, Lucj;-><init>(Luly;)V

    .line 156
    .line 157
    .line 158
    iput-object v10, v8, Luqr;->e:Lucj;

    .line 159
    .line 160
    :cond_0
    iget-object v4, v8, Luqr;->b:Lurb;

    .line 161
    .line 162
    if-nez v4, :cond_1

    .line 163
    .line 164
    sget v4, Luqn;->a:I

    .line 165
    .line 166
    new-instance v4, Luqm;

    .line 167
    .line 168
    invoke-direct {v4}, Luqm;-><init>()V

    .line 169
    .line 170
    .line 171
    iget-object v10, v8, Luqr;->a:Landroid/content/Context;

    .line 172
    .line 173
    iput-object v10, v4, Luqm;->b:Landroid/content/Context;

    .line 174
    .line 175
    invoke-virtual {v4}, Luqm;->a()Luqn;

    .line 176
    .line 177
    .line 178
    move-result-object v4

    .line 179
    iput-object v4, v8, Luqr;->b:Lurb;

    .line 180
    .line 181
    :cond_1
    new-instance v4, Luqs;

    .line 182
    .line 183
    invoke-direct {v4, v8}, Luqs;-><init>(Luqr;)V

    .line 184
    .line 185
    .line 186
    new-instance v8, Lfyt;

    .line 187
    .line 188
    invoke-static {}, Lfzq;->v()Lycf;

    .line 189
    .line 190
    .line 191
    move-result-object v10

    .line 192
    invoke-static {}, Lfzq;->w()Lycf;

    .line 193
    .line 194
    .line 195
    move-result-object v11

    .line 196
    invoke-direct {v8, v5, v4, v10, v11}, Lfyt;-><init>(Landroid/content/Context;Lulk;Lycf;Ljava/util/concurrent/Executor;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v7, v8}, Luim;->a(Lulk;)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {v7, v4}, Luim;->a(Lulk;)V

    .line 203
    .line 204
    .line 205
    new-instance v4, Luin;

    .line 206
    .line 207
    invoke-direct {v4, v7}, Luin;-><init>(Luim;)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {v1, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    check-cast v1, Luin;

    .line 218
    .line 219
    const-string v4, "Superpacks.java"

    .line 220
    .line 221
    invoke-virtual {v1}, Luin;->c()Luqs;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    if-nez v1, :cond_2

    .line 226
    .line 227
    sget-object v1, Lujt;->a:Lxin;

    .line 228
    .line 229
    goto :goto_1

    .line 230
    :cond_2
    invoke-virtual {v1}, Luqs;->f()Lurb;

    .line 231
    .line 232
    .line 233
    move-result-object v5

    .line 234
    invoke-virtual {v5, v6}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    move-result v7

    .line 238
    if-eqz v7, :cond_3

    .line 239
    .line 240
    sget-object v1, Lujt;->a:Lxin;

    .line 241
    .line 242
    goto :goto_1

    .line 243
    :cond_3
    sget-object v7, Lujt;->a:Lxin;

    .line 244
    .line 245
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object v7

    .line 249
    check-cast v7, Lxij;

    .line 250
    .line 251
    const-string v8, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 252
    .line 253
    const-string v10, "switchBackgroundTaskScheduler"

    .line 254
    .line 255
    const/16 v11, 0x82f

    .line 256
    .line 257
    invoke-interface {v7, v8, v10, v11, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 258
    .line 259
    .line 260
    move-result-object v7

    .line 261
    check-cast v7, Lxij;

    .line 262
    .line 263
    const-string v8, "Switching the task scheduler from %s to %s"

    .line 264
    .line 265
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 266
    .line 267
    .line 268
    move-result-object v10

    .line 269
    invoke-virtual {v10}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v10

    .line 273
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 274
    .line 275
    .line 276
    move-result-object v11

    .line 277
    invoke-virtual {v11}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v11

    .line 281
    invoke-interface {v7, v8, v10, v11}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 282
    .line 283
    .line 284
    :try_start_1
    invoke-virtual {v1, v6}, Luqs;->g(Lurb;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Lura; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 285
    .line 286
    .line 287
    move v1, v9

    .line 288
    goto :goto_2

    .line 289
    :catch_0
    move-exception v1

    .line 290
    goto :goto_0

    .line 291
    :catch_1
    move-exception v1

    .line 292
    :goto_0
    :try_start_2
    sget-object v7, Lujt;->a:Lxin;

    .line 293
    .line 294
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v7

    .line 298
    check-cast v7, Lxij;

    .line 299
    .line 300
    invoke-interface {v7, v1}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    check-cast v1, Lxij;

    .line 305
    .line 306
    const-string v7, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 307
    .line 308
    const-string v8, "switchBackgroundTaskScheduler"

    .line 309
    .line 310
    const/16 v10, 0x83a

    .line 311
    .line 312
    invoke-interface {v1, v7, v8, v10, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 313
    .line 314
    .line 315
    move-result-object v1

    .line 316
    check-cast v1, Lxij;

    .line 317
    .line 318
    const-string v4, "Failed to switch the task scheduler from %s to %s"

    .line 319
    .line 320
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 321
    .line 322
    .line 323
    move-result-object v5

    .line 324
    invoke-virtual {v5}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v5

    .line 328
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 329
    .line 330
    .line 331
    move-result-object v6

    .line 332
    invoke-virtual {v6}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object v6

    .line 336
    invoke-interface {v1, v4, v5, v6}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 337
    .line 338
    .line 339
    :goto_1
    move v1, v3

    .line 340
    :goto_2
    sget-object v4, Lfzq;->d:Lxhg;

    .line 341
    .line 342
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 343
    .line 344
    .line 345
    move-result-object v4

    .line 346
    check-cast v4, Lxhd;

    .line 347
    .line 348
    const-string v5, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksManagerImpl"

    .line 349
    .line 350
    const-string v6, "initializeInternal"

    .line 351
    .line 352
    const/16 v7, 0x1ff

    .line 353
    .line 354
    invoke-interface {v4, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    check-cast v2, Lxhd;

    .line 359
    .line 360
    const-string v4, "Switched background task scheduler: %s"

    .line 361
    .line 362
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 363
    .line 364
    .line 365
    move-result-object v1

    .line 366
    invoke-interface {v2, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 367
    .line 368
    .line 369
    iget-object v1, v0, Lfzq;->g:Landroid/app/Application;

    .line 370
    .line 371
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;->d:Lxhg;

    .line 372
    .line 373
    invoke-static {v1}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 374
    .line 375
    .line 376
    move-result-object v1

    .line 377
    const-string v2, "superpacks_gc_work"

    .line 378
    .line 379
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;->h:Lluk;

    .line 380
    .line 381
    invoke-interface {v1, v2, v9, v4}, Ltsi;->c(Ljava/lang/String;ILluk;)Lycb;

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0}, Lfzq;->p()V

    .line 385
    .line 386
    .line 387
    iget-object v1, v0, Lfzq;->k:Lriv;

    .line 388
    .line 389
    iget-object v0, v0, Lfzq;->i:Lyce;

    .line 390
    .line 391
    invoke-virtual {v1, v0}, Lriv;->d(Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 392
    .line 393
    .line 394
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 395
    .line 396
    .line 397
    goto :goto_3

    .line 398
    :catchall_0
    move-exception p0

    .line 399
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 400
    .line 401
    .line 402
    throw p0

    .line 403
    :cond_4
    :goto_3
    iget-object v0, p0, Lfzi;->a:Ljava/lang/String;

    .line 404
    .line 405
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 406
    .line 407
    .line 408
    move-result v1

    .line 409
    if-eqz v1, :cond_5

    .line 410
    .line 411
    sget-object p0, Lybx;->a:Lycb;

    .line 412
    .line 413
    return-object p0

    .line 414
    :cond_5
    iget-object v1, p0, Lfzi;->b:Lfzq;

    .line 415
    .line 416
    iget-object v1, v1, Lfzq;->e:Ljava/util/Set;

    .line 417
    .line 418
    monitor-enter v1

    .line 419
    :try_start_3
    invoke-interface {v1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 420
    .line 421
    .line 422
    move-result v0

    .line 423
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_9

    .line 424
    if-eqz v0, :cond_6

    .line 425
    .line 426
    sget-object p0, Lybx;->a:Lycb;

    .line 427
    .line 428
    return-object p0

    .line 429
    :cond_6
    iget-object v0, p0, Lfzi;->b:Lfzq;

    .line 430
    .line 431
    iget-object v2, v0, Lfzq;->f:Ljava/util/Map;

    .line 432
    .line 433
    monitor-enter v2

    .line 434
    :try_start_4
    iget-object p0, p0, Lfzi;->a:Ljava/lang/String;

    .line 435
    .line 436
    invoke-interface {v2, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v1

    .line 440
    check-cast v1, Lfzt;

    .line 441
    .line 442
    if-nez v1, :cond_7

    .line 443
    .line 444
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 445
    .line 446
    const-string v1, "module `"

    .line 447
    .line 448
    const-string v3, "` didn\'t provide setup strategy"

    .line 449
    .line 450
    invoke-static {p0, v1, v3}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object p0

    .line 454
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 455
    .line 456
    .line 457
    new-instance p0, Lyco;

    .line 458
    .line 459
    invoke-direct {p0, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 460
    .line 461
    .line 462
    monitor-exit v2

    .line 463
    return-object p0

    .line 464
    :cond_7
    const-string p0, "SuperpacksManagerImpl.java"

    .line 465
    .line 466
    iget-object v4, v0, Lfzq;->e:Ljava/util/Set;

    .line 467
    .line 468
    monitor-enter v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_8

    .line 469
    :try_start_5
    iget-object v5, v1, Lfzt;->a:Ljava/lang/String;

    .line 470
    .line 471
    invoke-interface {v4, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 472
    .line 473
    .line 474
    move-result v6

    .line 475
    if-eqz v6, :cond_8

    .line 476
    .line 477
    sget-object v0, Lfzq;->d:Lxhg;

    .line 478
    .line 479
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    check-cast v0, Lxhd;

    .line 484
    .line 485
    const-string v1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksManagerImpl"

    .line 486
    .line 487
    const-string v3, "doRegisterSuperpacksStrategies"

    .line 488
    .line 489
    const/16 v6, 0x38d

    .line 490
    .line 491
    invoke-interface {v0, v1, v3, v6, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 492
    .line 493
    .line 494
    move-result-object p0

    .line 495
    check-cast p0, Lxhd;

    .line 496
    .line 497
    const-string v0, "superpack %s is already registered"

    .line 498
    .line 499
    invoke-interface {p0, v0, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 500
    .line 501
    .line 502
    monitor-exit v4

    .line 503
    goto/16 :goto_8

    .line 504
    .line 505
    :cond_8
    monitor-exit v4
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_7

    .line 506
    :try_start_6
    iget-object p0, v1, Lfzt;->c:Luho;

    .line 507
    .line 508
    if-eqz p0, :cond_9

    .line 509
    .line 510
    iget-object v4, v0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 511
    .line 512
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    move-result-object v4

    .line 516
    check-cast v4, Luin;

    .line 517
    .line 518
    iget-object v5, v1, Lfzt;->a:Ljava/lang/String;

    .line 519
    .line 520
    iget-object v4, v4, Luin;->l:Lugt;

    .line 521
    .line 522
    iget-object v4, v4, Lugt;->a:Luhk;

    .line 523
    .line 524
    monitor-enter v4
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_8

    .line 525
    :try_start_7
    invoke-virtual {v4, v5}, Luhk;->b(Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    iget-object v6, v4, Luhk;->b:Ljava/util/Map;

    .line 529
    .line 530
    invoke-interface {v6, v5, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 531
    .line 532
    .line 533
    monitor-exit v4

    .line 534
    goto :goto_5

    .line 535
    :goto_4
    monitor-exit v4
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 536
    :try_start_8
    throw p0

    .line 537
    :catchall_1
    move-exception p0

    .line 538
    goto :goto_4

    .line 539
    :cond_9
    :goto_5
    iget-object p0, v1, Lfzt;->b:Lult;

    .line 540
    .line 541
    if-eqz p0, :cond_a

    .line 542
    .line 543
    iget-object v4, v0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 544
    .line 545
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 546
    .line 547
    .line 548
    move-result-object v4

    .line 549
    check-cast v4, Luin;

    .line 550
    .line 551
    iget-object v4, v4, Luin;->e:Lupa;

    .line 552
    .line 553
    invoke-virtual {v4, p0}, Lupa;->h(Lult;)V

    .line 554
    .line 555
    .line 556
    :cond_a
    iget-object p0, v1, Lfzt;->d:Ljava/util/List;

    .line 557
    .line 558
    if-eqz p0, :cond_b

    .line 559
    .line 560
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 561
    .line 562
    .line 563
    move-result-object p0

    .line 564
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 565
    .line 566
    .line 567
    move-result v4

    .line 568
    if-eqz v4, :cond_b

    .line 569
    .line 570
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 571
    .line 572
    .line 573
    move-result-object v4

    .line 574
    check-cast v4, Lulk;

    .line 575
    .line 576
    iget-object v5, v0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 577
    .line 578
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 579
    .line 580
    .line 581
    move-result-object v5

    .line 582
    check-cast v5, Luin;

    .line 583
    .line 584
    iget-object v5, v5, Luin;->e:Lupa;

    .line 585
    .line 586
    invoke-virtual {v5, v4}, Lupa;->g(Lulk;)V

    .line 587
    .line 588
    .line 589
    goto :goto_6

    .line 590
    :cond_b
    iget-object p0, v1, Lfzt;->a:Ljava/lang/String;

    .line 591
    .line 592
    iget-object v4, v0, Lfzq;->e:Ljava/util/Set;

    .line 593
    .line 594
    monitor-enter v4
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_8

    .line 595
    :try_start_9
    invoke-interface {v4, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 596
    .line 597
    .line 598
    monitor-exit v4
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 599
    :try_start_a
    iget-object p0, v0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 600
    .line 601
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    move-result-object p0

    .line 605
    check-cast p0, Luin;

    .line 606
    .line 607
    iget-object v0, v0, Lfzq;->e:Ljava/util/Set;

    .line 608
    .line 609
    monitor-enter v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_8

    .line 610
    :try_start_b
    iget-object v4, v1, Lfzt;->a:Ljava/lang/String;

    .line 611
    .line 612
    sget-object v5, Lujt;->a:Lxin;

    .line 613
    .line 614
    sget-object v5, Lulc;->a:Ljava/util/Set;

    .line 615
    .line 616
    iget-object v5, p0, Luin;->f:Lunb;

    .line 617
    .line 618
    const-string v6, "FileManager.java"

    .line 619
    .line 620
    iget-object v7, v5, Lunb;->b:Ljava/lang/Object;

    .line 621
    .line 622
    monitor-enter v7
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 623
    :try_start_c
    iget-object v5, v5, Lunb;->d:Ljava/util/Map;

    .line 624
    .line 625
    invoke-interface {v5, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 626
    .line 627
    .line 628
    move-result v8

    .line 629
    const-wide v9, 0x7fffffffffffffffL

    .line 630
    .line 631
    .line 632
    .line 633
    .line 634
    if-eqz v8, :cond_d

    .line 635
    .line 636
    invoke-interface {v5, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v5

    .line 640
    check-cast v5, Lunk;

    .line 641
    .line 642
    iget-wide v11, v5, Lunk;->b:J

    .line 643
    .line 644
    cmp-long v5, v11, v9

    .line 645
    .line 646
    if-eqz v5, :cond_c

    .line 647
    .line 648
    sget-object v5, Lujt;->a:Lxin;

    .line 649
    .line 650
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 651
    .line 652
    .line 653
    move-result-object v5

    .line 654
    check-cast v5, Lxij;

    .line 655
    .line 656
    const-string v8, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 657
    .line 658
    const-string v9, "registerNamespace"

    .line 659
    .line 660
    const/16 v10, 0xef

    .line 661
    .line 662
    invoke-interface {v5, v8, v9, v10, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 663
    .line 664
    .line 665
    move-result-object v5

    .line 666
    check-cast v5, Lxij;

    .line 667
    .line 668
    const-string v6, "Namespace %s is already registered with different quota!(%s instead of the requested %s). The new quota will be ignored as this operation is not yet supported"

    .line 669
    .line 670
    invoke-static {v11, v12}, Lulc;->c(J)Ljava/lang/String;

    .line 671
    .line 672
    .line 673
    move-result-object v8

    .line 674
    const-string v9, "<unlimited>"

    .line 675
    .line 676
    invoke-interface {v5, v6, v4, v8, v9}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 677
    .line 678
    .line 679
    :cond_c
    monitor-exit v7

    .line 680
    goto :goto_7

    .line 681
    :cond_d
    new-instance v6, Lunk;

    .line 682
    .line 683
    invoke-direct {v6, v4, v9, v10, v3}, Lunk;-><init>(Ljava/lang/String;JZ)V

    .line 684
    .line 685
    .line 686
    invoke-interface {v5, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 687
    .line 688
    .line 689
    monitor-exit v7
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 690
    :goto_7
    :try_start_d
    iget-object v4, v1, Lfzt;->a:Ljava/lang/String;

    .line 691
    .line 692
    iget v5, v1, Lfzt;->e:I

    .line 693
    .line 694
    sget-object v6, Lujf;->a:Lujf;

    .line 695
    .line 696
    new-instance v6, Luiv;

    .line 697
    .line 698
    invoke-direct {v6, v5, v3}, Luiv;-><init>(II)V

    .line 699
    .line 700
    .line 701
    sget-object v5, Lujt;->a:Lxin;

    .line 702
    .line 703
    iget-object v5, p0, Luin;->e:Lupa;

    .line 704
    .line 705
    iget-object v5, v5, Lupa;->i:Ljava/util/Map;

    .line 706
    .line 707
    invoke-interface {v5, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 708
    .line 709
    .line 710
    iget v5, v1, Lfzt;->f:I

    .line 711
    .line 712
    new-instance v6, Luiv;

    .line 713
    .line 714
    invoke-direct {v6, v5, v3}, Luiv;-><init>(II)V

    .line 715
    .line 716
    .line 717
    sget-object v3, Lujt;->a:Lxin;

    .line 718
    .line 719
    iget-object p0, p0, Luin;->f:Lunb;

    .line 720
    .line 721
    iget-object v3, p0, Lunb;->b:Ljava/lang/Object;

    .line 722
    .line 723
    monitor-enter v3
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 724
    :try_start_e
    iget-object p0, p0, Lunb;->i:Ljava/util/Map;

    .line 725
    .line 726
    invoke-interface {p0, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 727
    .line 728
    .line 729
    monitor-exit v3
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 730
    :try_start_f
    iget-object p0, v1, Lfzt;->a:Ljava/lang/String;

    .line 731
    .line 732
    sget-object v1, Lulc;->b:Ljava/lang/Object;

    .line 733
    .line 734
    monitor-enter v1
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    .line 735
    :try_start_10
    sget-object v3, Lulc;->a:Ljava/util/Set;

    .line 736
    .line 737
    invoke-interface {v3, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 738
    .line 739
    .line 740
    monitor-exit v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_2

    .line 741
    :try_start_11
    monitor-exit v0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    .line 742
    :goto_8
    :try_start_12
    monitor-exit v2
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_8

    .line 743
    sget-object p0, Lybx;->a:Lycb;

    .line 744
    .line 745
    return-object p0

    .line 746
    :goto_9
    :try_start_13
    monitor-exit v1
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_2

    .line 747
    :try_start_14
    throw p0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_5

    .line 748
    :catchall_2
    move-exception p0

    .line 749
    goto :goto_9

    .line 750
    :goto_a
    :try_start_15
    monitor-exit v3
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_3

    .line 751
    :try_start_16
    throw p0
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_5

    .line 752
    :catchall_3
    move-exception p0

    .line 753
    goto :goto_a

    .line 754
    :goto_b
    :try_start_17
    monitor-exit v7
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_4

    .line 755
    :try_start_18
    throw p0

    .line 756
    :catchall_4
    move-exception p0

    .line 757
    goto :goto_b

    .line 758
    :goto_c
    monitor-exit v0
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_5

    .line 759
    :try_start_19
    throw p0
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 760
    :catchall_5
    move-exception p0

    .line 761
    goto :goto_c

    .line 762
    :goto_d
    :try_start_1a
    monitor-exit v4
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_6

    .line 763
    :try_start_1b
    throw p0
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_8

    .line 764
    :catchall_6
    move-exception p0

    .line 765
    goto :goto_d

    .line 766
    :goto_e
    :try_start_1c
    monitor-exit v4
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_7

    .line 767
    :try_start_1d
    throw p0

    .line 768
    :catchall_7
    move-exception p0

    .line 769
    goto :goto_e

    .line 770
    :goto_f
    monitor-exit v2
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_8

    .line 771
    throw p0

    .line 772
    :catchall_8
    move-exception p0

    .line 773
    goto :goto_f

    .line 774
    :goto_10
    :try_start_1e
    monitor-exit v1
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_9

    .line 775
    throw p0

    .line 776
    :catchall_9
    move-exception p0

    .line 777
    goto :goto_10
.end method
