.class public final synthetic Lrzm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrzm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v0, v0, Lrzm;->$cid:I

    .line 4
    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    move-object/from16 v0, p1

    .line 11
    .line 12
    check-cast v0, Labmw;

    .line 13
    .line 14
    goto/16 :goto_5

    .line 15
    .line 16
    :pswitch_0
    move-object/from16 v0, p1

    .line 17
    .line 18
    check-cast v0, Labmw;

    .line 19
    .line 20
    goto/16 :goto_5

    .line 21
    .line 22
    :pswitch_1
    move-object/from16 v0, p1

    .line 23
    .line 24
    check-cast v0, Landroid/text/style/URLSpan;

    .line 25
    .line 26
    new-instance v5, Lsls;

    .line 27
    .line 28
    invoke-direct {v5, v0, v4}, Lsls;-><init>(Landroid/text/style/URLSpan;Z)V

    .line 29
    .line 30
    .line 31
    return-object v5

    .line 32
    :pswitch_2
    new-instance v5, Lslr;

    .line 33
    .line 34
    move-object/from16 v0, p1

    .line 35
    .line 36
    check-cast v0, Landroid/text/style/ClickableSpan;

    .line 37
    .line 38
    invoke-direct {v5, v0}, Lslr;-><init>(Landroid/text/style/ClickableSpan;)V

    .line 39
    .line 40
    .line 41
    return-object v5

    .line 42
    :pswitch_3
    move-object/from16 v0, p1

    .line 43
    .line 44
    check-cast v0, Laayi;

    .line 45
    .line 46
    goto/16 :goto_5

    .line 47
    .line 48
    :pswitch_4
    move-object/from16 v0, p1

    .line 49
    .line 50
    check-cast v0, Ljava/lang/Exception;

    .line 51
    .line 52
    sget-object v1, Lshf;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lxhd;

    .line 59
    .line 60
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lxhd;

    .line 65
    .line 66
    const/16 v1, 0x17d

    .line 67
    .line 68
    const-string v2, "DeviceContextMuseStatsUpdater.java"

    .line 69
    .line 70
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater"

    .line 71
    .line 72
    const-string v4, "maybeRefreshAsync"

    .line 73
    .line 74
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    check-cast v0, Lxhd;

    .line 79
    .line 80
    const-string v1, "DeviceContextService AGGREGATED query failed"

    .line 81
    .line 82
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 86
    .line 87
    return-object v5

    .line 88
    :pswitch_5
    move-object/from16 v0, p1

    .line 89
    .line 90
    check-cast v0, Ljava/lang/String;

    .line 91
    .line 92
    invoke-static {v0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    return-object v5

    .line 97
    :pswitch_6
    move-object/from16 v0, p1

    .line 98
    .line 99
    check-cast v0, Ljava/lang/String;

    .line 100
    .line 101
    sget-object v1, Lsda;->a:Lznc;

    .line 102
    .line 103
    invoke-static {v0}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-virtual {v0}, Lskw;->t()Ljava/util/Locale;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-virtual {v0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v5

    .line 115
    return-object v5

    .line 116
    :pswitch_7
    move-object/from16 v0, p1

    .line 117
    .line 118
    check-cast v0, Lrdg;

    .line 119
    .line 120
    invoke-interface {v0}, Lrdg;->d()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v5

    .line 124
    return-object v5

    .line 125
    :pswitch_8
    move-object/from16 v0, p1

    .line 126
    .line 127
    check-cast v0, Lscn;

    .line 128
    .line 129
    iget-object v6, v0, Lscn;->b:Lqhw;

    .line 130
    .line 131
    sget-object v7, Lsbl;->t:Lsbl;

    .line 132
    .line 133
    iget-object v8, v0, Lscn;->a:Lsci;

    .line 134
    .line 135
    move-object v9, v8

    .line 136
    check-cast v9, Lscj;

    .line 137
    .line 138
    invoke-virtual {v9}, Lscj;->f()V

    .line 139
    .line 140
    .line 141
    iget-object v10, v9, Lscj;->c:Lrdf;

    .line 142
    .line 143
    check-cast v10, Lrdh;

    .line 144
    .line 145
    iget-wide v11, v10, Lrdh;->f:J

    .line 146
    .line 147
    const-wide/16 v13, 0x0

    .line 148
    .line 149
    cmp-long v15, v11, v13

    .line 150
    .line 151
    if-gez v15, :cond_0

    .line 152
    .line 153
    iget-object v11, v10, Lrdh;->e:Ljava/io/File;

    .line 154
    .line 155
    invoke-static {v11}, Lrdh;->f(Ljava/io/File;)J

    .line 156
    .line 157
    .line 158
    move-result-wide v11

    .line 159
    iput-wide v11, v10, Lrdh;->f:J

    .line 160
    .line 161
    :cond_0
    iget-object v15, v10, Lrdh;->d:Ljava/io/File;

    .line 162
    .line 163
    invoke-virtual {v15}, Ljava/io/File;->length()J

    .line 164
    .line 165
    .line 166
    move-result-wide v15

    .line 167
    add-long/2addr v15, v11

    .line 168
    const-wide/16 v11, 0x400

    .line 169
    .line 170
    div-long/2addr v15, v11

    .line 171
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 172
    .line 173
    .line 174
    move-result-object v11

    .line 175
    new-array v12, v3, [Ljava/lang/Object;

    .line 176
    .line 177
    aput-object v11, v12, v4

    .line 178
    .line 179
    invoke-interface {v6, v7, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    iget-object v7, v0, Lscn;->e:Llhc;

    .line 183
    .line 184
    iget-object v7, v7, Llhc;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v7, Lwze;

    .line 187
    .line 188
    invoke-virtual {v7}, Lwze;->f()Lxaf;

    .line 189
    .line 190
    .line 191
    move-result-object v7

    .line 192
    new-instance v11, Lrzm;

    .line 193
    .line 194
    const/16 v12, 0xc

    .line 195
    .line 196
    invoke-direct {v11, v12}, Lrzm;-><init>(I)V

    .line 197
    .line 198
    .line 199
    invoke-static {v7, v11}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 200
    .line 201
    .line 202
    move-result-object v7

    .line 203
    invoke-static {v7}, Lxaf;->j(Ljava/lang/Iterable;)Lxaf;

    .line 204
    .line 205
    .line 206
    move-result-object v7

    .line 207
    invoke-virtual {v7}, Lxaf;->k()Lxfo;

    .line 208
    .line 209
    .line 210
    move-result-object v7

    .line 211
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 212
    .line 213
    .line 214
    move-result v11

    .line 215
    if-eqz v11, :cond_4

    .line 216
    .line 217
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v11

    .line 221
    check-cast v11, Ljava/lang/String;

    .line 222
    .line 223
    invoke-virtual {v9}, Lscj;->f()V

    .line 224
    .line 225
    .line 226
    iget-object v12, v10, Lrdh;->b:Lwze;

    .line 227
    .line 228
    invoke-virtual {v12, v11}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v12

    .line 232
    check-cast v12, Lrdn;

    .line 233
    .line 234
    if-eqz v12, :cond_1

    .line 235
    .line 236
    iget-object v15, v12, Lrdn;->c:Ljava/lang/String;

    .line 237
    .line 238
    iget-object v12, v12, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 239
    .line 240
    invoke-static {v12, v15}, Landroid/database/DatabaseUtils;->queryNumEntries(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;)J

    .line 241
    .line 242
    .line 243
    move-result-wide v15

    .line 244
    move-wide v1, v15

    .line 245
    const/16 p0, 0x2

    .line 246
    .line 247
    goto :goto_1

    .line 248
    :cond_1
    sget-object v12, Lrdh;->a:Lxhg;

    .line 249
    .line 250
    invoke-virtual {v12}, Lxgw;->c()Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object v12

    .line 254
    check-cast v12, Lxhd;

    .line 255
    .line 256
    const/16 v15, 0x123

    .line 257
    .line 258
    const/16 p0, 0x2

    .line 259
    .line 260
    const-string v1, "ProtoxDb.java"

    .line 261
    .line 262
    const-string v5, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 263
    .line 264
    const-string v2, "getTableCount"

    .line 265
    .line 266
    invoke-interface {v12, v5, v2, v15, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    check-cast v1, Lxhd;

    .line 271
    .line 272
    const-string v2, "Failed to get table size because given table name [%s] not exists"

    .line 273
    .line 274
    invoke-interface {v1, v2, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 275
    .line 276
    .line 277
    move-wide v1, v13

    .line 278
    :goto_1
    invoke-static {}, Lrea;->a()Laalq;

    .line 279
    .line 280
    .line 281
    move-result-object v5

    .line 282
    invoke-virtual {v5, v4}, Laalq;->j(Z)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v5, v3}, Laalq;->i(I)V

    .line 286
    .line 287
    .line 288
    new-instance v12, Lrea;

    .line 289
    .line 290
    invoke-direct {v12, v5}, Lrea;-><init>(Laalq;)V

    .line 291
    .line 292
    .line 293
    invoke-interface {v8, v11, v12}, Lsci;->a(Ljava/lang/String;Lrea;)Lrdc;

    .line 294
    .line 295
    .line 296
    move-result-object v5

    .line 297
    :try_start_0
    invoke-interface {v5}, Lrdc;->hasNext()Z

    .line 298
    .line 299
    .line 300
    move-result v12

    .line 301
    const/4 v15, -0x1

    .line 302
    if-eqz v12, :cond_2

    .line 303
    .line 304
    invoke-interface {v5}, Lrdc;->next()Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v12

    .line 308
    check-cast v12, Lrcu;

    .line 309
    .line 310
    iget-object v12, v12, Lrcu;->b:Lrdp;

    .line 311
    .line 312
    move/from16 v17, v3

    .line 313
    .line 314
    const-string v3, "_timestamp_"

    .line 315
    .line 316
    invoke-virtual {v12, v3, v13, v14}, Lrdp;->a(Ljava/lang/String;J)J

    .line 317
    .line 318
    .line 319
    move-result-wide v18

    .line 320
    cmp-long v3, v18, v13

    .line 321
    .line 322
    if-eqz v3, :cond_3

    .line 323
    .line 324
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 325
    .line 326
    .line 327
    move-result-object v3

    .line 328
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 329
    .line 330
    .line 331
    move-result-wide v20

    .line 332
    sub-long v20, v20, v18

    .line 333
    .line 334
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 335
    .line 336
    const-wide/32 v18, 0x5265c00

    .line 337
    .line 338
    .line 339
    move v3, v4

    .line 340
    move-object/from16 p1, v5

    .line 341
    .line 342
    :try_start_1
    div-long v4, v20, v18
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 343
    .line 344
    long-to-int v15, v4

    .line 345
    goto :goto_2

    .line 346
    :catchall_0
    move-exception v0

    .line 347
    goto :goto_3

    .line 348
    :cond_2
    move/from16 v17, v3

    .line 349
    .line 350
    :cond_3
    move v3, v4

    .line 351
    move-object/from16 p1, v5

    .line 352
    .line 353
    :goto_2
    invoke-interface/range {p1 .. p1}, Lrdc;->close()V

    .line 354
    .line 355
    .line 356
    sget-object v4, Lsbl;->s:Lsbl;

    .line 357
    .line 358
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 359
    .line 360
    .line 361
    move-result-object v1

    .line 362
    const/4 v2, 0x3

    .line 363
    new-array v5, v2, [Ljava/lang/Object;

    .line 364
    .line 365
    aput-object v1, v5, v17

    .line 366
    .line 367
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    aput-object v11, v5, v3

    .line 372
    .line 373
    aput-object v1, v5, p0

    .line 374
    .line 375
    invoke-interface {v6, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 376
    .line 377
    .line 378
    move v4, v3

    .line 379
    move/from16 v3, v17

    .line 380
    .line 381
    goto/16 :goto_0

    .line 382
    .line 383
    :catchall_1
    move-exception v0

    .line 384
    move-object/from16 p1, v5

    .line 385
    .line 386
    :goto_3
    move-object v1, v0

    .line 387
    :try_start_2
    invoke-interface/range {p1 .. p1}, Lrdc;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 388
    .line 389
    .line 390
    goto :goto_4

    .line 391
    :catchall_2
    move-exception v0

    .line 392
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 393
    .line 394
    .line 395
    :goto_4
    throw v1

    .line 396
    :cond_4
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 397
    .line 398
    .line 399
    goto :goto_5

    .line 400
    :pswitch_9
    move-object/from16 v0, p1

    .line 401
    .line 402
    check-cast v0, Lscn;

    .line 403
    .line 404
    sget-object v1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->d:Lxhg;

    .line 405
    .line 406
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 411
    .line 412
    .line 413
    iget-object v1, v0, Lscn;->a:Lsci;

    .line 414
    .line 415
    check-cast v1, Lscj;

    .line 416
    .line 417
    invoke-virtual {v1}, Lscj;->f()V

    .line 418
    .line 419
    .line 420
    iget-object v1, v1, Lscj;->c:Lrdf;

    .line 421
    .line 422
    invoke-interface {v1}, Lrdf;->d()V

    .line 423
    .line 424
    .line 425
    iget-object v1, v0, Lscn;->d:Lscv;

    .line 426
    .line 427
    if-eqz v1, :cond_5

    .line 428
    .line 429
    invoke-interface {v1}, Lscv;->a()V

    .line 430
    .line 431
    .line 432
    :cond_5
    iget-object v1, v0, Lscn;->c:Landroid/util/LruCache;

    .line 433
    .line 434
    invoke-virtual {v1}, Landroid/util/LruCache;->evictAll()V

    .line 435
    .line 436
    .line 437
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 438
    .line 439
    .line 440
    move-result-object v1

    .line 441
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 442
    .line 443
    .line 444
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 445
    .line 446
    .line 447
    :goto_5
    const/4 v5, 0x0

    .line 448
    return-object v5

    .line 449
    :pswitch_a
    move-object/from16 v0, p1

    .line 450
    .line 451
    check-cast v0, Lzma;

    .line 452
    .line 453
    const-string v1, "nebulae-lc-artifacts"

    .line 454
    .line 455
    invoke-static {v0, v1}, Lsay;->a(Lzma;Ljava/lang/String;)Ltwu;

    .line 456
    .line 457
    .line 458
    move-result-object v5

    .line 459
    goto :goto_6

    .line 460
    :pswitch_b
    move/from16 v17, v3

    .line 461
    .line 462
    move v3, v4

    .line 463
    const/16 p0, 0x2

    .line 464
    .line 465
    move-object/from16 v0, p1

    .line 466
    .line 467
    check-cast v0, Lzin;

    .line 468
    .line 469
    sget-object v1, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->a:Lxhg;

    .line 470
    .line 471
    iget-object v1, v0, Lzin;->i:Ljava/lang/String;

    .line 472
    .line 473
    iget-object v2, v0, Lzin;->j:Ljava/lang/String;

    .line 474
    .line 475
    iget v0, v0, Lzin;->e:I

    .line 476
    .line 477
    invoke-static {v0}, Lzim;->b(I)Lzim;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    if-nez v0, :cond_6

    .line 482
    .line 483
    sget-object v0, Lzim;->a:Lzim;

    .line 484
    .line 485
    :cond_6
    const/4 v4, 0x3

    .line 486
    new-array v4, v4, [Ljava/lang/Object;

    .line 487
    .line 488
    aput-object v1, v4, v3

    .line 489
    .line 490
    aput-object v2, v4, v17

    .line 491
    .line 492
    aput-object v0, v4, p0

    .line 493
    .line 494
    const-string v0, "%s-%s, %s"

    .line 495
    .line 496
    invoke-static {v0, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v5

    .line 500
    goto :goto_6

    .line 501
    :pswitch_c
    move-object/from16 v0, p1

    .line 502
    .line 503
    check-cast v0, Lzcs;

    .line 504
    .line 505
    iget-object v5, v0, Lzcs;->c:Laawg;

    .line 506
    .line 507
    goto :goto_6

    .line 508
    :pswitch_d
    new-instance v5, Lrzg;

    .line 509
    .line 510
    move-object/from16 v0, p1

    .line 511
    .line 512
    check-cast v0, Lscn;

    .line 513
    .line 514
    invoke-direct {v5, v0}, Lrzg;-><init>(Lscn;)V

    .line 515
    .line 516
    .line 517
    goto :goto_6

    .line 518
    :pswitch_e
    new-instance v5, Lrzk;

    .line 519
    .line 520
    move-object/from16 v0, p1

    .line 521
    .line 522
    check-cast v0, Lscn;

    .line 523
    .line 524
    invoke-direct {v5, v0}, Lrzk;-><init>(Lscn;)V

    .line 525
    .line 526
    .line 527
    goto :goto_6

    .line 528
    :pswitch_f
    new-instance v5, Lrzy;

    .line 529
    .line 530
    move-object/from16 v0, p1

    .line 531
    .line 532
    check-cast v0, Lscn;

    .line 533
    .line 534
    invoke-direct {v5, v0}, Lrzy;-><init>(Lscn;)V

    .line 535
    .line 536
    .line 537
    goto :goto_6

    .line 538
    :pswitch_10
    new-instance v5, Lrzv;

    .line 539
    .line 540
    move-object/from16 v0, p1

    .line 541
    .line 542
    check-cast v0, Lscn;

    .line 543
    .line 544
    invoke-direct {v5, v0}, Lrzv;-><init>(Lscn;)V

    .line 545
    .line 546
    .line 547
    goto :goto_6

    .line 548
    :pswitch_11
    move-object/from16 v0, p1

    .line 549
    .line 550
    check-cast v0, Ljava/util/Locale;

    .line 551
    .line 552
    sget v1, Lrzn;->a:I

    .line 553
    .line 554
    invoke-virtual {v0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    invoke-static {v0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 559
    .line 560
    .line 561
    move-result-object v5

    .line 562
    goto :goto_6

    .line 563
    :pswitch_12
    move-object/from16 v0, p1

    .line 564
    .line 565
    check-cast v0, Lskw;

    .line 566
    .line 567
    invoke-virtual {v0}, Lskw;->t()Ljava/util/Locale;

    .line 568
    .line 569
    .line 570
    move-result-object v5

    .line 571
    goto :goto_6

    .line 572
    :pswitch_13
    move-object/from16 v0, p1

    .line 573
    .line 574
    check-cast v0, Lzin;

    .line 575
    .line 576
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 577
    .line 578
    .line 579
    move-result-object v5

    .line 580
    :goto_6
    return-object v5

    .line 581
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
