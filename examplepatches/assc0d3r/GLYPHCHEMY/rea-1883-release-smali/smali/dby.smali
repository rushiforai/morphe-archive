.class public final Ldby;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "EnqueueRunnable"

    .line 2
    .line 3
    invoke-static {v0}, Lcvy;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ldby;->b:Ljava/lang/String;

    .line 8
    .line 9
    return-void
.end method

.method public static final a(Lcxo;)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Ljava/util/HashSet;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 6
    .line 7
    .line 8
    iget-object v2, v0, Lcxo;->d:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v1, v2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 11
    .line 12
    .line 13
    new-instance v3, Ljava/util/HashSet;

    .line 14
    .line 15
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    if-eqz v5, :cond_1

    .line 27
    .line 28
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    check-cast v5, Ljava/lang/String;

    .line 33
    .line 34
    invoke-interface {v3, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    if-nez v5, :cond_0

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/16 v1, 0x29

    .line 42
    .line 43
    const-string v2, "WorkContinuation has cycles ("

    .line 44
    .line 45
    invoke-static {v1, v0, v2}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 50
    .line 51
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw v1

    .line 55
    :cond_1
    invoke-interface {v1, v2}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 56
    .line 57
    .line 58
    iget-object v1, v0, Lcxo;->a:Lcyd;

    .line 59
    .line 60
    iget-object v2, v1, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 61
    .line 62
    const-string v3, "getWorkDatabase(...)"

    .line 63
    .line 64
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2}, Lcig;->o()V

    .line 68
    .line 69
    .line 70
    :try_start_0
    iget-object v4, v1, Lcyd;->c:Lcvf;

    .line 71
    .line 72
    const-string v5, "<get-configuration>(...)"

    .line 73
    .line 74
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    const-string v5, "workDatabase"

    .line 78
    .line 79
    if-nez v2, :cond_2

    .line 80
    .line 81
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    :cond_2
    const-string v5, "configuration"

    .line 85
    .line 86
    if-nez v4, :cond_3

    .line 87
    .line 88
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    :cond_3
    const/4 v5, 0x1

    .line 92
    new-array v6, v5, [Lcxo;

    .line 93
    .line 94
    const/4 v7, 0x0

    .line 95
    aput-object v0, v6, v7

    .line 96
    .line 97
    new-instance v8, Ljava/util/ArrayList;

    .line 98
    .line 99
    new-instance v9, Lacuk;

    .line 100
    .line 101
    invoke-direct {v9, v6, v5}, Lacuk;-><init>([Ljava/lang/Object;Z)V

    .line 102
    .line 103
    .line 104
    invoke-direct {v8, v9}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 105
    .line 106
    .line 107
    move v6, v7

    .line 108
    :goto_1
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    .line 109
    .line 110
    .line 111
    move-result v9
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 112
    const-string v10, "getWork(...)"

    .line 113
    .line 114
    if-nez v9, :cond_7

    .line 115
    .line 116
    :try_start_1
    invoke-static {v8}, Lzws;->ay(Ljava/util/List;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v9

    .line 120
    check-cast v9, Lcxo;

    .line 121
    .line 122
    iget-object v9, v9, Lcxo;->c:Ljava/util/List;

    .line 123
    .line 124
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    instance-of v10, v9, Ljava/util/Collection;

    .line 128
    .line 129
    if-eqz v10, :cond_4

    .line 130
    .line 131
    invoke-interface {v9}, Ljava/util/Collection;->isEmpty()Z

    .line 132
    .line 133
    .line 134
    move-result v10

    .line 135
    if-eqz v10, :cond_4

    .line 136
    .line 137
    move v10, v7

    .line 138
    goto :goto_3

    .line 139
    :cond_4
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 140
    .line 141
    .line 142
    move-result-object v9

    .line 143
    move v10, v7

    .line 144
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 145
    .line 146
    .line 147
    move-result v11

    .line 148
    if-eqz v11, :cond_6

    .line 149
    .line 150
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v11

    .line 154
    check-cast v11, Lluk;

    .line 155
    .line 156
    iget-object v11, v11, Lluk;->a:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v11, Ldbg;

    .line 159
    .line 160
    iget-object v11, v11, Ldbg;->k:Lcvj;

    .line 161
    .line 162
    invoke-virtual {v11}, Lcvj;->b()Z

    .line 163
    .line 164
    .line 165
    move-result v11

    .line 166
    if-eqz v11, :cond_5

    .line 167
    .line 168
    add-int/lit8 v10, v10, 0x1

    .line 169
    .line 170
    if-gez v10, :cond_5

    .line 171
    .line 172
    invoke-static {}, Lzws;->ar()V

    .line 173
    .line 174
    .line 175
    :cond_5
    goto :goto_2

    .line 176
    :cond_6
    :goto_3
    add-int/2addr v6, v10

    .line 177
    goto :goto_1

    .line 178
    :cond_7
    if-eqz v6, :cond_8

    .line 179
    .line 180
    invoke-virtual {v2}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 181
    .line 182
    .line 183
    move-result-object v8

    .line 184
    invoke-interface {v8}, Ldbh;->a()I

    .line 185
    .line 186
    .line 187
    move-result v8

    .line 188
    iget v4, v4, Lcvf;->l:I

    .line 189
    .line 190
    add-int v4, v8, v6

    .line 191
    .line 192
    const/16 v9, 0x8

    .line 193
    .line 194
    if-le v4, v9, :cond_8

    .line 195
    .line 196
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 197
    .line 198
    new-instance v1, Ljava/lang/StringBuilder;

    .line 199
    .line 200
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 201
    .line 202
    .line 203
    const-string v3, "Too many workers with contentUriTriggers are enqueued:\ncontentUriTrigger workers limit: "

    .line 204
    .line 205
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    invoke-virtual {v1, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    const-string v3, ";\nalready enqueued count: "

    .line 212
    .line 213
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    invoke-virtual {v1, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 217
    .line 218
    .line 219
    const-string v3, ";\ncurrent enqueue operation count: "

    .line 220
    .line 221
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 222
    .line 223
    .line 224
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 225
    .line 226
    .line 227
    const-string v3, ".\nTo address this issue you can: \n1. enqueue less workers or batch some of workers with content uri triggers together;\n2. increase limit via Configuration.Builder.setContentUriTriggerWorkersLimit;\nPlease beware that workers with content uri triggers immediately occupy slots in JobScheduler so no updates to content uris are missed."

    .line 228
    .line 229
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 230
    .line 231
    .line 232
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    throw v0

    .line 240
    :cond_8
    new-instance v4, Ljava/util/HashSet;

    .line 241
    .line 242
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 243
    .line 244
    .line 245
    iget-object v11, v0, Lcxo;->c:Ljava/util/List;

    .line 246
    .line 247
    invoke-static {v11, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    new-array v6, v7, [Ljava/lang/String;

    .line 251
    .line 252
    invoke-interface {v4, v6}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v4

    .line 256
    check-cast v4, [Ljava/lang/String;

    .line 257
    .line 258
    iget v6, v0, Lcxo;->f:I

    .line 259
    .line 260
    iget-object v8, v1, Lcyd;->c:Lcvf;

    .line 261
    .line 262
    iget-object v8, v8, Lcvf;->n:Lcwh;

    .line 263
    .line 264
    iget-object v8, v1, Lcyd;->i:Lvet;

    .line 265
    .line 266
    const-string v9, "getWorkTaskExecutor(...)"

    .line 267
    .line 268
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    iget-object v8, v1, Lcyd;->c:Lcvf;

    .line 272
    .line 273
    iget-object v8, v8, Lcvf;->q:Lbou;

    .line 274
    .line 275
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 276
    .line 277
    .line 278
    move-result-wide v8

    .line 279
    iget-object v10, v1, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 280
    .line 281
    invoke-static {v10, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    array-length v3, v4

    .line 285
    if-nez v3, :cond_9

    .line 286
    .line 287
    move v12, v7

    .line 288
    goto :goto_4

    .line 289
    :cond_9
    move v12, v5

    .line 290
    :goto_4
    if-eqz v3, :cond_f

    .line 291
    .line 292
    move v14, v5

    .line 293
    move v13, v7

    .line 294
    move v15, v13

    .line 295
    move/from16 v16, v15

    .line 296
    .line 297
    :goto_5
    if-ge v13, v3, :cond_e

    .line 298
    .line 299
    aget-object v7, v4, v13

    .line 300
    .line 301
    move/from16 v17, v5

    .line 302
    .line 303
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 304
    .line 305
    .line 306
    move-result-object v5

    .line 307
    invoke-interface {v5, v7}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 308
    .line 309
    .line 310
    move-result-object v5

    .line 311
    if-nez v5, :cond_a

    .line 312
    .line 313
    invoke-static {}, Lcvy;->b()V

    .line 314
    .line 315
    .line 316
    sget-object v3, Ldby;->b:Ljava/lang/String;

    .line 317
    .line 318
    const-string v4, "Prerequisite "

    .line 319
    .line 320
    const-string v5, " doesn\'t exist; not enqueuing"

    .line 321
    .line 322
    invoke-static {v7, v4, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object v4

    .line 326
    invoke-static {v3, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 327
    .line 328
    .line 329
    move-object/from16 v19, v2

    .line 330
    .line 331
    goto/16 :goto_a

    .line 332
    .line 333
    :cond_a
    iget-object v5, v5, Ldbg;->c:Lcwi;

    .line 334
    .line 335
    sget-object v7, Lcwi;->c:Lcwi;

    .line 336
    .line 337
    if-ne v5, v7, :cond_b

    .line 338
    .line 339
    move/from16 v7, v17

    .line 340
    .line 341
    goto :goto_6

    .line 342
    :cond_b
    const/4 v7, 0x0

    .line 343
    :goto_6
    and-int/2addr v14, v7

    .line 344
    sget-object v7, Lcwi;->d:Lcwi;

    .line 345
    .line 346
    if-ne v5, v7, :cond_c

    .line 347
    .line 348
    move/from16 v15, v17

    .line 349
    .line 350
    goto :goto_7

    .line 351
    :cond_c
    sget-object v7, Lcwi;->f:Lcwi;

    .line 352
    .line 353
    if-ne v5, v7, :cond_d

    .line 354
    .line 355
    move/from16 v16, v17

    .line 356
    .line 357
    :cond_d
    :goto_7
    add-int/lit8 v13, v13, 0x1

    .line 358
    .line 359
    move/from16 v5, v17

    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_e
    move/from16 v17, v5

    .line 363
    .line 364
    goto :goto_8

    .line 365
    :cond_f
    move/from16 v17, v5

    .line 366
    .line 367
    move/from16 v14, v17

    .line 368
    .line 369
    const/4 v15, 0x0

    .line 370
    const/16 v16, 0x0

    .line 371
    .line 372
    :goto_8
    iget-object v3, v0, Lcxo;->b:Ljava/lang/String;

    .line 373
    .line 374
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 375
    .line 376
    .line 377
    move-result v5

    .line 378
    if-nez v5, :cond_14

    .line 379
    .line 380
    if-nez v12, :cond_14

    .line 381
    .line 382
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 383
    .line 384
    .line 385
    move-result-object v7

    .line 386
    if-nez v3, :cond_10

    .line 387
    .line 388
    invoke-static {}, Lacyo;->g()V

    .line 389
    .line 390
    .line 391
    :cond_10
    invoke-interface {v7, v3}, Ldbh;->j(Ljava/lang/String;)Ljava/util/List;

    .line 392
    .line 393
    .line 394
    move-result-object v7

    .line 395
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 396
    .line 397
    .line 398
    move-result v13

    .line 399
    if-nez v13, :cond_14

    .line 400
    .line 401
    const/4 v13, 0x2

    .line 402
    if-ne v6, v13, :cond_12

    .line 403
    .line 404
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 405
    .line 406
    .line 407
    move-result-object v6

    .line 408
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 409
    .line 410
    .line 411
    move-result v13

    .line 412
    if-eqz v13, :cond_12

    .line 413
    .line 414
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    move-result-object v13

    .line 418
    check-cast v13, Ldbf;

    .line 419
    .line 420
    move/from16 v18, v12

    .line 421
    .line 422
    iget-object v12, v13, Ldbf;->b:Lcwi;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 423
    .line 424
    move-object/from16 v19, v2

    .line 425
    .line 426
    :try_start_2
    sget-object v2, Lcwi;->a:Lcwi;

    .line 427
    .line 428
    if-eq v12, v2, :cond_11

    .line 429
    .line 430
    sget-object v2, Lcwi;->b:Lcwi;

    .line 431
    .line 432
    if-eq v12, v2, :cond_11

    .line 433
    .line 434
    move/from16 v12, v18

    .line 435
    .line 436
    move-object/from16 v2, v19

    .line 437
    .line 438
    goto :goto_9

    .line 439
    :cond_11
    invoke-static {}, Lcvy;->b()V

    .line 440
    .line 441
    .line 442
    iget-object v2, v13, Ldbf;->a:Ljava/lang/String;

    .line 443
    .line 444
    new-instance v15, Lcir;

    .line 445
    .line 446
    const/4 v2, 0x4

    .line 447
    invoke-direct {v15, v2}, Lcir;-><init>(I)V

    .line 448
    .line 449
    .line 450
    const-string v14, "]"

    .line 451
    .line 452
    const-string v13, "["

    .line 453
    .line 454
    const/16 v16, 0x19

    .line 455
    .line 456
    move-object v2, v12

    .line 457
    const/4 v12, 0x0

    .line 458
    invoke-static/range {v11 .. v16}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 462
    .line 463
    .line 464
    :goto_a
    move/from16 v2, v17

    .line 465
    .line 466
    const/4 v7, 0x0

    .line 467
    goto/16 :goto_11

    .line 468
    .line 469
    :cond_12
    move-object/from16 v19, v2

    .line 470
    .line 471
    move/from16 v18, v12

    .line 472
    .line 473
    invoke-static {v3, v1}, Ldtk;->hs(Ljava/lang/String;Lcyd;)V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 477
    .line 478
    .line 479
    move-result-object v2

    .line 480
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 481
    .line 482
    .line 483
    move-result-object v6

    .line 484
    :goto_b
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 485
    .line 486
    .line 487
    move-result v7

    .line 488
    if-eqz v7, :cond_13

    .line 489
    .line 490
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 491
    .line 492
    .line 493
    move-result-object v7

    .line 494
    check-cast v7, Ldbf;

    .line 495
    .line 496
    iget-object v7, v7, Ldbf;->a:Ljava/lang/String;

    .line 497
    .line 498
    invoke-interface {v2, v7}, Ldbh;->l(Ljava/lang/String;)V

    .line 499
    .line 500
    .line 501
    goto :goto_b

    .line 502
    :cond_13
    move/from16 v2, v17

    .line 503
    .line 504
    goto :goto_c

    .line 505
    :cond_14
    move-object/from16 v19, v2

    .line 506
    .line 507
    move/from16 v18, v12

    .line 508
    .line 509
    const/4 v2, 0x0

    .line 510
    :goto_c
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 511
    .line 512
    .line 513
    move-result-object v6

    .line 514
    :goto_d
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 515
    .line 516
    .line 517
    move-result v7

    .line 518
    if-eqz v7, :cond_1e

    .line 519
    .line 520
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 521
    .line 522
    .line 523
    move-result-object v7

    .line 524
    check-cast v7, Lluk;

    .line 525
    .line 526
    iget-object v11, v7, Lluk;->a:Ljava/lang/Object;

    .line 527
    .line 528
    if-eqz v18, :cond_17

    .line 529
    .line 530
    if-nez v14, :cond_17

    .line 531
    .line 532
    if-eqz v15, :cond_15

    .line 533
    .line 534
    sget-object v12, Lcwi;->d:Lcwi;

    .line 535
    .line 536
    move-object v13, v11

    .line 537
    check-cast v13, Ldbg;

    .line 538
    .line 539
    iput-object v12, v13, Ldbg;->c:Lcwi;

    .line 540
    .line 541
    goto :goto_e

    .line 542
    :cond_15
    if-eqz v16, :cond_16

    .line 543
    .line 544
    sget-object v12, Lcwi;->f:Lcwi;

    .line 545
    .line 546
    move-object v13, v11

    .line 547
    check-cast v13, Ldbg;

    .line 548
    .line 549
    iput-object v12, v13, Ldbg;->c:Lcwi;

    .line 550
    .line 551
    goto :goto_e

    .line 552
    :cond_16
    sget-object v12, Lcwi;->e:Lcwi;

    .line 553
    .line 554
    move-object v13, v11

    .line 555
    check-cast v13, Ldbg;

    .line 556
    .line 557
    iput-object v12, v13, Ldbg;->c:Lcwi;

    .line 558
    .line 559
    goto :goto_e

    .line 560
    :cond_17
    move-object v12, v11

    .line 561
    check-cast v12, Ldbg;

    .line 562
    .line 563
    iput-wide v8, v12, Ldbg;->n:J

    .line 564
    .line 565
    :goto_e
    move-object v12, v11

    .line 566
    check-cast v12, Ldbg;

    .line 567
    .line 568
    iget-object v12, v12, Ldbg;->c:Lcwi;

    .line 569
    .line 570
    sget-object v13, Lcwi;->a:Lcwi;

    .line 571
    .line 572
    if-ne v12, v13, :cond_18

    .line 573
    .line 574
    const/4 v12, 0x0

    .line 575
    goto :goto_f

    .line 576
    :cond_18
    move/from16 v12, v17

    .line 577
    .line 578
    :goto_f
    xor-int/lit8 v12, v12, 0x1

    .line 579
    .line 580
    or-int/2addr v2, v12

    .line 581
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 582
    .line 583
    .line 584
    move-result-object v12

    .line 585
    iget-object v13, v1, Lcyd;->e:Ljava/util/List;

    .line 586
    .line 587
    move/from16 v20, v2

    .line 588
    .line 589
    const-string v2, "getSchedulers(...)"

    .line 590
    .line 591
    invoke-static {v13, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 592
    .line 593
    .line 594
    if-nez v13, :cond_19

    .line 595
    .line 596
    const-string v2, "schedulers"

    .line 597
    .line 598
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    :cond_19
    if-nez v11, :cond_1a

    .line 602
    .line 603
    const-string v2, "workSpec"

    .line 604
    .line 605
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 606
    .line 607
    .line 608
    :cond_1a
    check-cast v11, Ldbg;

    .line 609
    .line 610
    invoke-static {v11}, Ldtk;->hq(Ldbg;)Ldbg;

    .line 611
    .line 612
    .line 613
    move-result-object v2

    .line 614
    invoke-interface {v12, v2}, Ldbh;->n(Ldbg;)V

    .line 615
    .line 616
    .line 617
    if-eqz v18, :cond_1b

    .line 618
    .line 619
    array-length v2, v4

    .line 620
    const/4 v11, 0x0

    .line 621
    :goto_10
    if-ge v11, v2, :cond_1b

    .line 622
    .line 623
    aget-object v12, v4, v11

    .line 624
    .line 625
    new-instance v13, Lgna;

    .line 626
    .line 627
    move/from16 v21, v2

    .line 628
    .line 629
    invoke-virtual {v7}, Lluk;->b()Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v2

    .line 633
    invoke-direct {v13, v2, v12}, Lgna;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 634
    .line 635
    .line 636
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->z()Ldam;

    .line 637
    .line 638
    .line 639
    move-result-object v2

    .line 640
    invoke-interface {v2, v13}, Ldam;->c(Lgna;)V

    .line 641
    .line 642
    .line 643
    add-int/lit8 v11, v11, 0x1

    .line 644
    .line 645
    move/from16 v2, v21

    .line 646
    .line 647
    goto :goto_10

    .line 648
    :cond_1b
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->F()Ldbt;

    .line 649
    .line 650
    .line 651
    move-result-object v2

    .line 652
    invoke-virtual {v7}, Lluk;->b()Ljava/lang/String;

    .line 653
    .line 654
    .line 655
    move-result-object v11

    .line 656
    iget-object v12, v7, Lluk;->c:Ljava/lang/Object;

    .line 657
    .line 658
    invoke-interface {v2, v11, v12}, Ldbt;->c(Ljava/lang/String;Ljava/util/Set;)V

    .line 659
    .line 660
    .line 661
    if-nez v5, :cond_1d

    .line 662
    .line 663
    invoke-virtual {v10}, Landroidx/work/impl/WorkDatabase;->C()Ldba;

    .line 664
    .line 665
    .line 666
    move-result-object v2

    .line 667
    new-instance v11, Ljcv;

    .line 668
    .line 669
    if-nez v3, :cond_1c

    .line 670
    .line 671
    invoke-static {}, Lacyo;->g()V

    .line 672
    .line 673
    .line 674
    :cond_1c
    invoke-virtual {v7}, Lluk;->b()Ljava/lang/String;

    .line 675
    .line 676
    .line 677
    move-result-object v7

    .line 678
    const/4 v12, 0x0

    .line 679
    invoke-direct {v11, v3, v7, v12}, Ljcv;-><init>(Ljava/lang/String;Ljava/lang/String;[B)V

    .line 680
    .line 681
    .line 682
    invoke-interface {v2, v11}, Ldba;->b(Ljcv;)V

    .line 683
    .line 684
    .line 685
    :cond_1d
    move/from16 v2, v20

    .line 686
    .line 687
    goto/16 :goto_d

    .line 688
    .line 689
    :cond_1e
    move v7, v2

    .line 690
    move/from16 v2, v17

    .line 691
    .line 692
    :goto_11
    iput-boolean v2, v0, Lcxo;->e:Z

    .line 693
    .line 694
    invoke-virtual/range {v19 .. v19}, Lcig;->s()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 695
    .line 696
    .line 697
    invoke-virtual/range {v19 .. v19}, Lcig;->q()V

    .line 698
    .line 699
    .line 700
    if-eqz v7, :cond_1f

    .line 701
    .line 702
    iget-object v0, v1, Lcyd;->c:Lcvf;

    .line 703
    .line 704
    iget-object v2, v1, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 705
    .line 706
    iget-object v1, v1, Lcyd;->e:Ljava/util/List;

    .line 707
    .line 708
    invoke-static {v0, v2, v1}, Lcxh;->a(Lcvf;Landroidx/work/impl/WorkDatabase;Ljava/util/List;)V

    .line 709
    .line 710
    .line 711
    :cond_1f
    return-void

    .line 712
    :catchall_0
    move-exception v0

    .line 713
    goto :goto_12

    .line 714
    :catchall_1
    move-exception v0

    .line 715
    move-object/from16 v19, v2

    .line 716
    .line 717
    :goto_12
    invoke-virtual/range {v19 .. v19}, Lcig;->q()V

    .line 718
    .line 719
    .line 720
    throw v0
.end method
