.class public final synthetic Luqx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Luqy;

.field public final synthetic b:Lycb;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Lumg;


# direct methods
.method public synthetic constructor <init>(Luqy;Lycb;Ljava/lang/String;Lumg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luqx;->a:Luqy;

    .line 5
    .line 6
    iput-object p2, p0, Luqx;->b:Lycb;

    .line 7
    .line 8
    iput-object p3, p0, Luqx;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Luqx;->d:Lumg;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 37

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v2, v1, Luqx;->c:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v0, v1, Luqx;->b:Lycb;

    .line 6
    .line 7
    const/4 v4, 0x1

    .line 8
    :try_start_0
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 9
    .line 10
    .line 11
    move-result v5

    .line 12
    const-string v6, "Future was expected to be done: %s"

    .line 13
    .line 14
    invoke-static {v5, v6, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    move-object v5, v0

    .line 22
    check-cast v5, Lulj;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 23
    .line 24
    :try_start_1
    sget-object v0, Lujt;->a:Lxin;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    goto :goto_1

    .line 28
    :catchall_0
    move-exception v0

    .line 29
    goto :goto_0

    .line 30
    :catchall_1
    move-exception v0

    .line 31
    const/4 v5, 0x0

    .line 32
    :goto_0
    iget-object v6, v1, Luqx;->d:Lumg;

    .line 33
    .line 34
    invoke-static {v0}, Lswy;->f(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    instance-of v7, v0, Luoa;

    .line 39
    .line 40
    const-string v8, "PackUtil.java"

    .line 41
    .line 42
    invoke-virtual {v6}, Lumg;->f()Lukd;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    if-eqz v7, :cond_0

    .line 47
    .line 48
    move-object v7, v0

    .line 49
    check-cast v7, Luoa;

    .line 50
    .line 51
    invoke-virtual {v7}, Luoa;->a()Z

    .line 52
    .line 53
    .line 54
    move-result v7

    .line 55
    if-eqz v7, :cond_0

    .line 56
    .line 57
    sget-object v7, Lujt;->a:Lxin;

    .line 58
    .line 59
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    check-cast v7, Lxij;

    .line 64
    .line 65
    const-string v9, "com/google/android/libraries/micore/superpacks/packs/PackUtil"

    .line 66
    .line 67
    const-string v10, "logDownloadError"

    .line 68
    .line 69
    const/16 v11, 0x36

    .line 70
    .line 71
    invoke-interface {v7, v9, v10, v11, v8}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    check-cast v7, Lxij;

    .line 76
    .line 77
    invoke-virtual {v6, v4}, Lukd;->e(Z)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v6

    .line 81
    const-string v8, "Download for %s was canceled"

    .line 82
    .line 83
    invoke-interface {v7, v8, v6}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_0
    sget-object v7, Lujt;->a:Lxin;

    .line 88
    .line 89
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    check-cast v7, Lxij;

    .line 94
    .line 95
    invoke-interface {v7, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v7

    .line 99
    check-cast v7, Lxij;

    .line 100
    .line 101
    const-string v9, "com/google/android/libraries/micore/superpacks/packs/PackUtil"

    .line 102
    .line 103
    const-string v10, "logDownloadError"

    .line 104
    .line 105
    const/16 v11, 0x38

    .line 106
    .line 107
    invoke-interface {v7, v9, v10, v11, v8}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v7

    .line 111
    check-cast v7, Lxij;

    .line 112
    .line 113
    invoke-virtual {v6, v4}, Lukd;->e(Z)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    const-string v8, "Error downloading: %s"

    .line 118
    .line 119
    invoke-interface {v7, v8, v6}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    :goto_1
    iget-object v1, v1, Luqx;->a:Luqy;

    .line 123
    .line 124
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 125
    .line 126
    .line 127
    move-result-wide v9

    .line 128
    sget-object v6, Luqw;->a:Ljava/lang/Object;

    .line 129
    .line 130
    const-string v6, "ScheduledDownloadManager.java"

    .line 131
    .line 132
    if-eqz v0, :cond_1

    .line 133
    .line 134
    const/4 v8, 0x0

    .line 135
    goto :goto_2

    .line 136
    :cond_1
    move v8, v4

    .line 137
    :goto_2
    if-eqz v5, :cond_2

    .line 138
    .line 139
    const/4 v11, 0x0

    .line 140
    goto :goto_3

    .line 141
    :cond_2
    move v11, v4

    .line 142
    :goto_3
    if-eq v8, v11, :cond_21

    .line 143
    .line 144
    const-wide/16 v11, 0x0

    .line 145
    .line 146
    cmp-long v8, v9, v11

    .line 147
    .line 148
    if-lez v8, :cond_20

    .line 149
    .line 150
    sget-object v8, Luqw;->a:Ljava/lang/Object;

    .line 151
    .line 152
    monitor-enter v8

    .line 153
    :try_start_2
    sget-object v13, Luqw;->e:Lvpu;

    .line 154
    .line 155
    iget-object v14, v13, Lvpu;->b:Ljava/lang/Object;

    .line 156
    .line 157
    invoke-interface {v14, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v14

    .line 161
    check-cast v14, Lupr;

    .line 162
    .line 163
    if-eqz v14, :cond_3

    .line 164
    .line 165
    iget-object v15, v14, Lupr;->b:Lukl;

    .line 166
    .line 167
    const/16 p0, 0x0

    .line 168
    .line 169
    iget-object v7, v13, Lvpu;->c:Ljava/lang/Object;

    .line 170
    .line 171
    invoke-interface {v7, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v7

    .line 175
    check-cast v7, Luqy;

    .line 176
    .line 177
    if-eqz v7, :cond_4

    .line 178
    .line 179
    invoke-virtual {v13, v7}, Lvpu;->b(Luqy;)V

    .line 180
    .line 181
    .line 182
    goto :goto_4

    .line 183
    :cond_3
    const/16 p0, 0x0

    .line 184
    .line 185
    :cond_4
    :goto_4
    if-eqz v14, :cond_1f

    .line 186
    .line 187
    iget-object v7, v14, Lupr;->a:Lumg;

    .line 188
    .line 189
    if-nez v0, :cond_5

    .line 190
    .line 191
    move v13, v4

    .line 192
    goto :goto_5

    .line 193
    :cond_5
    move/from16 v13, p0

    .line 194
    .line 195
    :goto_5
    sget-object v15, Luqw;->c:Ljava/util/Map;

    .line 196
    .line 197
    invoke-interface {v15, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v16

    .line 201
    invoke-virtual {v14}, Lupr;->a()Z

    .line 202
    .line 203
    .line 204
    move-result v17
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 205
    move-wide/from16 v18, v11

    .line 206
    .line 207
    iget-object v11, v1, Luqy;->d:Luqp;

    .line 208
    .line 209
    if-eqz v0, :cond_9

    .line 210
    .line 211
    if-eqz v11, :cond_8

    .line 212
    .line 213
    move-object v12, v0

    .line 214
    :goto_6
    if-eqz v12, :cond_7

    .line 215
    .line 216
    :try_start_3
    instance-of v3, v12, Luoa;

    .line 217
    .line 218
    if-eqz v3, :cond_6

    .line 219
    .line 220
    move-object v3, v12

    .line 221
    check-cast v3, Luoa;

    .line 222
    .line 223
    invoke-virtual {v3}, Luoa;->b()Z

    .line 224
    .line 225
    .line 226
    move-result v3

    .line 227
    if-eqz v3, :cond_6

    .line 228
    .line 229
    sget-object v3, Lujt;->a:Lxin;

    .line 230
    .line 231
    goto :goto_7

    .line 232
    :cond_6
    invoke-virtual {v12}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 233
    .line 234
    .line 235
    move-result-object v12

    .line 236
    goto :goto_6

    .line 237
    :cond_7
    sget-object v3, Lujt;->a:Lxin;

    .line 238
    .line 239
    goto :goto_8

    .line 240
    :cond_8
    :goto_7
    move v3, v4

    .line 241
    goto :goto_9

    .line 242
    :cond_9
    const/4 v0, 0x0

    .line 243
    :goto_8
    move/from16 v3, p0

    .line 244
    .line 245
    :goto_9
    iget-object v12, v7, Lumg;->b:Lumi;

    .line 246
    .line 247
    move/from16 v21, v4

    .line 248
    .line 249
    move-object v4, v12

    .line 250
    check-cast v4, Lulv;

    .line 251
    .line 252
    move/from16 v22, v3

    .line 253
    .line 254
    iget-wide v3, v4, Lulv;->l:J

    .line 255
    .line 256
    cmp-long v23, v3, v18

    .line 257
    .line 258
    if-lez v23, :cond_a

    .line 259
    .line 260
    check-cast v12, Lulv;

    .line 261
    .line 262
    move-wide/from16 v23, v3

    .line 263
    .line 264
    iget-wide v3, v12, Lulv;->e:J

    .line 265
    .line 266
    add-long v3, v3, v23

    .line 267
    .line 268
    cmp-long v3, v9, v3

    .line 269
    .line 270
    if-lez v3, :cond_a

    .line 271
    .line 272
    move/from16 v3, v21

    .line 273
    .line 274
    goto :goto_a

    .line 275
    :cond_a
    move/from16 v3, p0

    .line 276
    .line 277
    :goto_a
    invoke-virtual {v7}, Lumg;->b()I

    .line 278
    .line 279
    .line 280
    move-result v4

    .line 281
    sget-object v12, Lulc;->a:Ljava/util/Set;

    .line 282
    .line 283
    and-int/lit8 v4, v4, 0x1

    .line 284
    .line 285
    iget-object v12, v14, Lupr;->c:Lupm;

    .line 286
    .line 287
    sget-object v14, Lupm;->c:Lupm;

    .line 288
    .line 289
    sget-object v23, Lujt;->a:Lxin;

    .line 290
    .line 291
    invoke-virtual/range {v23 .. v23}, Lxgw;->b()Lxhu;

    .line 292
    .line 293
    .line 294
    move-result-object v23

    .line 295
    move/from16 v24, v3

    .line 296
    .line 297
    move-object/from16 v3, v23

    .line 298
    .line 299
    check-cast v3, Lxij;

    .line 300
    .line 301
    move/from16 v23, v4

    .line 302
    .line 303
    const-string v4, "com/google/android/libraries/micore/superpacks/scheduling/ScheduledDownloadManager"

    .line 304
    .line 305
    move-wide/from16 v25, v9

    .line 306
    .line 307
    const-string v9, "onStopped"

    .line 308
    .line 309
    const/16 v10, 0x159

    .line 310
    .line 311
    invoke-interface {v3, v4, v9, v10, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 312
    .line 313
    .line 314
    move-result-object v3

    .line 315
    move-object/from16 v27, v3

    .line 316
    .line 317
    check-cast v27, Lxij;

    .line 318
    .line 319
    const-string v28, "Download stopped: %s, %s%s%s%s%s%s, size: %s"

    .line 320
    .line 321
    invoke-virtual {v7}, Lumg;->f()Lukd;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    move/from16 v4, v21

    .line 326
    .line 327
    invoke-virtual {v3, v4}, Lukd;->e(Z)Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object v29

    .line 331
    if-eqz v13, :cond_b

    .line 332
    .line 333
    const-string v3, "succeeded"

    .line 334
    .line 335
    goto :goto_b

    .line 336
    :cond_b
    const-string v3, "failed"

    .line 337
    .line 338
    :goto_b
    move-object/from16 v30, v3

    .line 339
    .line 340
    if-nez v13, :cond_d

    .line 341
    .line 342
    if-eqz v22, :cond_c

    .line 343
    .line 344
    const-string v3, " (permanent)"

    .line 345
    .line 346
    goto :goto_c

    .line 347
    :cond_c
    const-string v3, " (retriable)"

    .line 348
    .line 349
    goto :goto_c

    .line 350
    :cond_d
    const-string v3, ""

    .line 351
    .line 352
    :goto_c
    move-object/from16 v31, v3

    .line 353
    .line 354
    if-eqz v16, :cond_e

    .line 355
    .line 356
    const-string v3, " cancelled"

    .line 357
    .line 358
    goto :goto_d

    .line 359
    :cond_e
    const-string v3, ""

    .line 360
    .line 361
    :goto_d
    move-object/from16 v32, v3

    .line 362
    .line 363
    if-eqz v17, :cond_f

    .line 364
    .line 365
    const-string v3, " paused"

    .line 366
    .line 367
    goto :goto_e

    .line 368
    :cond_f
    const-string v3, ""

    .line 369
    .line 370
    :goto_e
    move-object/from16 v33, v3

    .line 371
    .line 372
    if-eqz v24, :cond_10

    .line 373
    .line 374
    const-string v3, " expired"

    .line 375
    .line 376
    goto :goto_f

    .line 377
    :cond_10
    const-string v3, ""

    .line 378
    .line 379
    :goto_f
    move-object/from16 v34, v3

    .line 380
    .line 381
    if-eqz v23, :cond_11

    .line 382
    .line 383
    const-string v3, " foreground"

    .line 384
    .line 385
    goto :goto_10

    .line 386
    :cond_11
    const-string v3, ""

    .line 387
    .line 388
    :goto_10
    move-object/from16 v35, v3

    .line 389
    .line 390
    invoke-virtual {v7}, Lumg;->f()Lukd;

    .line 391
    .line 392
    .line 393
    move-result-object v3

    .line 394
    check-cast v3, Luix;

    .line 395
    .line 396
    iget-object v3, v3, Luix;->a:Ljava/lang/String;

    .line 397
    .line 398
    invoke-virtual {v7}, Lumg;->j()Ljava/io/File;

    .line 399
    .line 400
    .line 401
    move-result-object v4

    .line 402
    invoke-virtual {v4}, Ljava/io/File;->length()J

    .line 403
    .line 404
    .line 405
    move-result-wide v9

    .line 406
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 407
    .line 408
    .line 409
    move-result-object v4

    .line 410
    invoke-static {v3, v4}, Lulc;->g(Ljava/lang/String;Ljava/lang/Long;)Ljava/lang/String;

    .line 411
    .line 412
    .line 413
    move-result-object v36

    .line 414
    invoke-interface/range {v27 .. v36}, Lxij;->T(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 415
    .line 416
    .line 417
    if-nez v13, :cond_14

    .line 418
    .line 419
    if-nez v16, :cond_14

    .line 420
    .line 421
    if-nez v24, :cond_14

    .line 422
    .line 423
    if-eqz v22, :cond_12

    .line 424
    .line 425
    if-eqz v17, :cond_14

    .line 426
    .line 427
    :cond_12
    if-eqz v23, :cond_13

    .line 428
    .line 429
    if-eq v12, v14, :cond_14

    .line 430
    .line 431
    :cond_13
    move/from16 v3, p0

    .line 432
    .line 433
    goto :goto_11

    .line 434
    :cond_14
    const/4 v3, 0x1

    .line 435
    :goto_11
    if-nez v3, :cond_15

    .line 436
    .line 437
    if-nez v17, :cond_15

    .line 438
    .line 439
    const/4 v4, 0x1

    .line 440
    goto :goto_12

    .line 441
    :cond_15
    move/from16 v4, p0

    .line 442
    .line 443
    :goto_12
    iget-object v6, v1, Luqy;->g:Lucj;

    .line 444
    .line 445
    if-eqz v3, :cond_1a

    .line 446
    .line 447
    :try_start_4
    sget-object v3, Luqw;->b:Ljava/util/Map;

    .line 448
    .line 449
    invoke-interface {v3, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v3

    .line 453
    check-cast v3, Lyco;

    .line 454
    .line 455
    if-eqz v3, :cond_17

    .line 456
    .line 457
    if-eqz v0, :cond_16

    .line 458
    .line 459
    invoke-virtual {v3, v0}, Lyco;->o(Ljava/lang/Throwable;)Z

    .line 460
    .line 461
    .line 462
    goto :goto_13

    .line 463
    :cond_16
    invoke-virtual {v3, v5}, Lyco;->n(Ljava/lang/Object;)Z

    .line 464
    .line 465
    .line 466
    :cond_17
    :goto_13
    invoke-interface {v15, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    move-result-object v4

    .line 470
    check-cast v4, Lyco;

    .line 471
    .line 472
    if-eqz v4, :cond_18

    .line 473
    .line 474
    const/4 v7, 0x0

    .line 475
    invoke-virtual {v4, v7}, Lyco;->n(Ljava/lang/Object;)Z

    .line 476
    .line 477
    .line 478
    :cond_18
    if-nez v3, :cond_19

    .line 479
    .line 480
    if-nez v4, :cond_19

    .line 481
    .line 482
    invoke-static {v0}, Luqw;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 483
    .line 484
    .line 485
    move-result-object v0

    .line 486
    new-instance v3, Landroid/content/ContentValues;

    .line 487
    .line 488
    const/4 v4, 0x2

    .line 489
    invoke-direct {v3, v4}, Landroid/content/ContentValues;-><init>(I)V

    .line 490
    .line 491
    .line 492
    const/16 v21, 0x1

    .line 493
    .line 494
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 495
    .line 496
    .line 497
    move-result-object v4

    .line 498
    const-string v7, "completed"

    .line 499
    .line 500
    invoke-virtual {v3, v7, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 501
    .line 502
    .line 503
    const-string v4, "failure"

    .line 504
    .line 505
    invoke-virtual {v3, v4, v0}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 506
    .line 507
    .line 508
    :try_start_5
    iget-object v0, v6, Lucj;->a:Ljava/lang/Object;

    .line 509
    .line 510
    invoke-interface {v0}, Luly;->getReadableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 511
    .line 512
    .line 513
    move-result-object v4

    .line 514
    const-string v7, "pending_downloads"

    .line 515
    .line 516
    const-string v9, "download_id=?"

    .line 517
    .line 518
    filled-new-array {v2}, [Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object v10

    .line 522
    invoke-virtual {v4, v7, v3, v9, v10}, Landroid/database/sqlite/SQLiteDatabase;->update(Ljava/lang/String;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I

    .line 523
    .line 524
    .line 525
    move-result v3

    .line 526
    const/4 v4, 0x1

    .line 527
    if-eq v3, v4, :cond_1e

    .line 528
    .line 529
    new-instance v1, Ljava/io/IOException;

    .line 530
    .line 531
    const-string v4, "SqlitePendingDownloadQueue#setCompleted, SQL update failed, download: "

    .line 532
    .line 533
    const-string v5, ", updated: "

    .line 534
    .line 535
    invoke-static {v3, v2, v4, v5}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v3

    .line 539
    invoke-direct {v1, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 540
    .line 541
    .line 542
    invoke-interface {v0, v1}, Luly;->a(Ljava/io/IOException;)V

    .line 543
    .line 544
    .line 545
    throw v1
    :try_end_5
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 546
    :catch_0
    move-exception v0

    .line 547
    :try_start_6
    iget-object v1, v6, Lucj;->a:Ljava/lang/Object;

    .line 548
    .line 549
    new-instance v3, Ljava/io/IOException;

    .line 550
    .line 551
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 552
    .line 553
    const/4 v5, 0x1

    .line 554
    new-array v5, v5, [Ljava/lang/Object;

    .line 555
    .line 556
    aput-object v2, v5, p0

    .line 557
    .line 558
    const-string v2, "SqlitePendingDownloadQueue#setCompleted, SQL update failed, download: %s."

    .line 559
    .line 560
    invoke-static {v4, v2, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 561
    .line 562
    .line 563
    move-result-object v2

    .line 564
    invoke-direct {v3, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 565
    .line 566
    .line 567
    invoke-interface {v1, v3}, Luly;->a(Ljava/io/IOException;)V

    .line 568
    .line 569
    .line 570
    throw v3

    .line 571
    :cond_19
    invoke-virtual {v6, v2}, Lucj;->c(Ljava/lang/String;)V

    .line 572
    .line 573
    .line 574
    goto :goto_15

    .line 575
    :cond_1a
    if-eqz v4, :cond_1e

    .line 576
    .line 577
    if-eqz v11, :cond_1d

    .line 578
    .line 579
    const-string v2, "ScheduledDownloadManager.java"

    .line 580
    .line 581
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 582
    .line 583
    iget-wide v9, v7, Lumg;->f:J

    .line 584
    .line 585
    iget-wide v11, v11, Luqp;->c:J

    .line 586
    .line 587
    const-wide/16 v13, 0x1e

    .line 588
    .line 589
    :goto_14
    cmp-long v4, v9, v18

    .line 590
    .line 591
    if-lez v4, :cond_1b

    .line 592
    .line 593
    const/16 v21, 0x1

    .line 594
    .line 595
    shl-long v13, v13, v21

    .line 596
    .line 597
    cmp-long v4, v13, v11

    .line 598
    .line 599
    if-gez v4, :cond_1c

    .line 600
    .line 601
    const-wide/16 v15, -0x1

    .line 602
    .line 603
    add-long/2addr v9, v15

    .line 604
    goto :goto_14

    .line 605
    :cond_1b
    move-wide v11, v13

    .line 606
    :cond_1c
    sget-object v4, Luqp;->b:Ljava/util/Random;

    .line 607
    .line 608
    const/16 v9, 0xa

    .line 609
    .line 610
    invoke-virtual {v4, v9}, Ljava/util/Random;->nextInt(I)I

    .line 611
    .line 612
    .line 613
    move-result v4

    .line 614
    int-to-long v9, v4

    .line 615
    add-long/2addr v11, v9

    .line 616
    invoke-virtual {v3, v11, v12}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 617
    .line 618
    .line 619
    move-result-wide v3

    .line 620
    iget-wide v9, v7, Lumg;->f:J

    .line 621
    .line 622
    const-wide/16 v11, 0x1

    .line 623
    .line 624
    add-long/2addr v9, v11

    .line 625
    iput-wide v9, v7, Lumg;->f:J

    .line 626
    .line 627
    add-long v9, v25, v3

    .line 628
    .line 629
    invoke-virtual {v7, v9, v10}, Lumg;->m(J)V

    .line 630
    .line 631
    .line 632
    sget-object v11, Lujt;->a:Lxin;

    .line 633
    .line 634
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 635
    .line 636
    .line 637
    move-result-object v11

    .line 638
    check-cast v11, Lxij;

    .line 639
    .line 640
    const-string v12, "com/google/android/libraries/micore/superpacks/scheduling/ScheduledDownloadManager"

    .line 641
    .line 642
    const-string v13, "updateDownloadRetry"

    .line 643
    .line 644
    const/16 v14, 0x38b

    .line 645
    .line 646
    invoke-interface {v11, v12, v13, v14, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 647
    .line 648
    .line 649
    move-result-object v2

    .line 650
    check-cast v2, Lxij;

    .line 651
    .line 652
    const-string v11, "Setting next retry time for %s to %s (%d ms from now)"

    .line 653
    .line 654
    invoke-virtual {v7}, Lumg;->f()Lukd;

    .line 655
    .line 656
    .line 657
    move-result-object v12

    .line 658
    const/4 v13, 0x1

    .line 659
    invoke-virtual {v12, v13}, Lukd;->e(Z)Ljava/lang/String;

    .line 660
    .line 661
    .line 662
    move-result-object v12

    .line 663
    invoke-static {v9, v10}, Lulc;->d(J)Ljava/lang/String;

    .line 664
    .line 665
    .line 666
    move-result-object v9

    .line 667
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 668
    .line 669
    .line 670
    move-result-object v3

    .line 671
    invoke-interface {v2, v11, v12, v9, v3}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 672
    .line 673
    .line 674
    invoke-static {v0}, Luqw;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 675
    .line 676
    .line 677
    move-result-object v0

    .line 678
    iput-object v0, v7, Lumg;->d:Ljava/lang/String;

    .line 679
    .line 680
    invoke-virtual {v6, v7}, Lucj;->d(Lumg;)V

    .line 681
    .line 682
    .line 683
    goto :goto_15

    .line 684
    :cond_1d
    const/16 v20, 0x0

    .line 685
    .line 686
    throw v20

    .line 687
    :cond_1e
    :goto_15
    monitor-exit v8
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 688
    iget-object v0, v1, Luqy;->b:Lurb;

    .line 689
    .line 690
    const/4 v8, 0x0

    .line 691
    const-string v11, "download stopped"

    .line 692
    .line 693
    move-object v7, v6

    .line 694
    move-wide/from16 v9, v25

    .line 695
    .line 696
    move-object v6, v0

    .line 697
    invoke-static/range {v6 .. v11}, Luqw;->b(Lurb;Lucj;Luqy;JLjava/lang/String;)V

    .line 698
    .line 699
    .line 700
    return-object v5

    .line 701
    :cond_1f
    const/16 v20, 0x0

    .line 702
    .line 703
    :try_start_7
    throw v20

    .line 704
    :goto_16
    monitor-exit v8
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 705
    throw v0

    .line 706
    :catchall_2
    move-exception v0

    .line 707
    goto :goto_16

    .line 708
    :cond_20
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 709
    .line 710
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 711
    .line 712
    .line 713
    throw v0

    .line 714
    :cond_21
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 715
    .line 716
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 717
    .line 718
    .line 719
    throw v0
.end method
