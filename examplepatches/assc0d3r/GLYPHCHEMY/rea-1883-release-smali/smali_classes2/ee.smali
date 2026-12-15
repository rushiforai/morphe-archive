.class public final Lee;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Ljava/util/Comparator;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lix;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Lix;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lee;->a:Ljava/util/Comparator;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Ldz;)Lea;
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Ldz;->b()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Ldz;->a()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    new-instance v3, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance v4, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    new-instance v5, Lec;

    .line 22
    .line 23
    invoke-direct {v5, v1, v2}, Lec;-><init>(II)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    add-int/2addr v1, v2

    .line 30
    const/4 v2, 0x1

    .line 31
    add-int/2addr v1, v2

    .line 32
    div-int/lit8 v1, v1, 0x2

    .line 33
    .line 34
    shl-int/2addr v1, v2

    .line 35
    add-int/2addr v1, v2

    .line 36
    new-array v5, v1, [I

    .line 37
    .line 38
    new-array v6, v1, [I

    .line 39
    .line 40
    new-instance v7, Ljava/util/ArrayList;

    .line 41
    .line 42
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 43
    .line 44
    .line 45
    :goto_0
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 46
    .line 47
    .line 48
    move-result v8

    .line 49
    if-nez v8, :cond_19

    .line 50
    .line 51
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    add-int/lit8 v8, v8, -0x1

    .line 56
    .line 57
    invoke-interface {v4, v8}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v8

    .line 61
    check-cast v8, Lec;

    .line 62
    .line 63
    invoke-virtual {v8}, Lec;->b()I

    .line 64
    .line 65
    .line 66
    move-result v9

    .line 67
    if-lez v9, :cond_12

    .line 68
    .line 69
    invoke-virtual {v8}, Lec;->a()I

    .line 70
    .line 71
    .line 72
    move-result v9

    .line 73
    if-lez v9, :cond_12

    .line 74
    .line 75
    shr-int/lit8 v9, v1, 0x1

    .line 76
    .line 77
    invoke-virtual {v8}, Lec;->b()I

    .line 78
    .line 79
    .line 80
    move-result v11

    .line 81
    invoke-virtual {v8}, Lec;->a()I

    .line 82
    .line 83
    .line 84
    move-result v12

    .line 85
    add-int/2addr v11, v12

    .line 86
    add-int/2addr v11, v2

    .line 87
    div-int/lit8 v11, v11, 0x2

    .line 88
    .line 89
    iget v12, v8, Lec;->a:I

    .line 90
    .line 91
    add-int/lit8 v13, v9, 0x1

    .line 92
    .line 93
    aput v12, v5, v13

    .line 94
    .line 95
    iget v12, v8, Lec;->b:I

    .line 96
    .line 97
    aput v12, v6, v13

    .line 98
    .line 99
    const/4 v13, 0x0

    .line 100
    :goto_1
    if-ge v13, v11, :cond_12

    .line 101
    .line 102
    neg-int v14, v13

    .line 103
    invoke-virtual {v8}, Lec;->b()I

    .line 104
    .line 105
    .line 106
    move-result v15

    .line 107
    invoke-virtual {v8}, Lec;->a()I

    .line 108
    .line 109
    .line 110
    move-result v16

    .line 111
    sub-int v15, v15, v16

    .line 112
    .line 113
    invoke-static {v15}, Ljava/lang/Math;->abs(I)I

    .line 114
    .line 115
    .line 116
    move-result v15

    .line 117
    rem-int/lit8 v15, v15, 0x2

    .line 118
    .line 119
    invoke-virtual {v8}, Lec;->b()I

    .line 120
    .line 121
    .line 122
    move-result v16

    .line 123
    invoke-virtual {v8}, Lec;->a()I

    .line 124
    .line 125
    .line 126
    move-result v17

    .line 127
    sub-int v16, v16, v17

    .line 128
    .line 129
    move v10, v14

    .line 130
    :goto_2
    if-gt v10, v13, :cond_7

    .line 131
    .line 132
    if-eq v10, v14, :cond_1

    .line 133
    .line 134
    add-int/lit8 v18, v10, -0x1

    .line 135
    .line 136
    add-int v18, v18, v9

    .line 137
    .line 138
    if-eq v10, v13, :cond_0

    .line 139
    .line 140
    add-int/lit8 v19, v10, 0x1

    .line 141
    .line 142
    add-int v19, v19, v9

    .line 143
    .line 144
    aget v12, v5, v19

    .line 145
    .line 146
    aget v2, v5, v18

    .line 147
    .line 148
    if-gt v12, v2, :cond_1

    .line 149
    .line 150
    :cond_0
    aget v2, v5, v18

    .line 151
    .line 152
    add-int/lit8 v12, v2, 0x1

    .line 153
    .line 154
    goto :goto_3

    .line 155
    :cond_1
    add-int/lit8 v2, v10, 0x1

    .line 156
    .line 157
    add-int/2addr v2, v9

    .line 158
    aget v2, v5, v2

    .line 159
    .line 160
    move v12, v2

    .line 161
    :goto_3
    move/from16 v18, v1

    .line 162
    .line 163
    iget v1, v8, Lec;->c:I

    .line 164
    .line 165
    move/from16 v21, v1

    .line 166
    .line 167
    iget v1, v8, Lec;->a:I

    .line 168
    .line 169
    sub-int v1, v12, v1

    .line 170
    .line 171
    add-int v1, v21, v1

    .line 172
    .line 173
    sub-int/2addr v1, v10

    .line 174
    if-eqz v13, :cond_3

    .line 175
    .line 176
    if-eq v12, v2, :cond_2

    .line 177
    .line 178
    move/from16 v21, v9

    .line 179
    .line 180
    move/from16 v22, v10

    .line 181
    .line 182
    move/from16 v23, v11

    .line 183
    .line 184
    move v9, v12

    .line 185
    move v10, v13

    .line 186
    goto :goto_4

    .line 187
    :cond_2
    add-int/lit8 v21, v1, -0x1

    .line 188
    .line 189
    move/from16 v22, v21

    .line 190
    .line 191
    move/from16 v21, v9

    .line 192
    .line 193
    move v9, v12

    .line 194
    move/from16 v12, v22

    .line 195
    .line 196
    move/from16 v22, v10

    .line 197
    .line 198
    move/from16 v23, v11

    .line 199
    .line 200
    move v10, v13

    .line 201
    goto :goto_5

    .line 202
    :cond_3
    move/from16 v21, v9

    .line 203
    .line 204
    move/from16 v22, v10

    .line 205
    .line 206
    move/from16 v23, v11

    .line 207
    .line 208
    move v9, v12

    .line 209
    const/4 v10, 0x0

    .line 210
    :goto_4
    move v12, v1

    .line 211
    :goto_5
    iget v11, v8, Lec;->b:I

    .line 212
    .line 213
    if-ge v9, v11, :cond_4

    .line 214
    .line 215
    iget v11, v8, Lec;->d:I

    .line 216
    .line 217
    if-ge v1, v11, :cond_4

    .line 218
    .line 219
    invoke-virtual {v0, v9, v1}, Ldz;->e(II)Z

    .line 220
    .line 221
    .line 222
    move-result v11

    .line 223
    if-eqz v11, :cond_4

    .line 224
    .line 225
    add-int/lit8 v9, v9, 0x1

    .line 226
    .line 227
    add-int/lit8 v1, v1, 0x1

    .line 228
    .line 229
    goto :goto_5

    .line 230
    :cond_4
    add-int v11, v22, v21

    .line 231
    .line 232
    aput v9, v5, v11

    .line 233
    .line 234
    const/4 v11, 0x1

    .line 235
    if-ne v15, v11, :cond_5

    .line 236
    .line 237
    move/from16 v19, v11

    .line 238
    .line 239
    sub-int v11, v16, v22

    .line 240
    .line 241
    move/from16 v24, v15

    .line 242
    .line 243
    neg-int v15, v10

    .line 244
    add-int/lit8 v15, v15, 0x1

    .line 245
    .line 246
    if-lt v11, v15, :cond_6

    .line 247
    .line 248
    add-int/lit8 v10, v10, -0x1

    .line 249
    .line 250
    if-gt v11, v10, :cond_6

    .line 251
    .line 252
    add-int v11, v11, v21

    .line 253
    .line 254
    aget v10, v6, v11

    .line 255
    .line 256
    if-gt v10, v9, :cond_6

    .line 257
    .line 258
    new-instance v10, Led;

    .line 259
    .line 260
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 261
    .line 262
    .line 263
    iput v2, v10, Led;->a:I

    .line 264
    .line 265
    iput v12, v10, Led;->b:I

    .line 266
    .line 267
    iput v9, v10, Led;->c:I

    .line 268
    .line 269
    iput v1, v10, Led;->d:I

    .line 270
    .line 271
    const/4 v1, 0x0

    .line 272
    iput-boolean v1, v10, Led;->e:Z

    .line 273
    .line 274
    goto :goto_6

    .line 275
    :cond_5
    move/from16 v24, v15

    .line 276
    .line 277
    :cond_6
    add-int/lit8 v10, v22, 0x2

    .line 278
    .line 279
    move/from16 v1, v18

    .line 280
    .line 281
    move/from16 v9, v21

    .line 282
    .line 283
    move/from16 v11, v23

    .line 284
    .line 285
    move/from16 v15, v24

    .line 286
    .line 287
    goto/16 :goto_2

    .line 288
    .line 289
    :cond_7
    move/from16 v18, v1

    .line 290
    .line 291
    move/from16 v21, v9

    .line 292
    .line 293
    move/from16 v23, v11

    .line 294
    .line 295
    const/4 v10, 0x0

    .line 296
    :goto_6
    if-eqz v10, :cond_8

    .line 297
    .line 298
    const/4 v11, 0x1

    .line 299
    goto/16 :goto_b

    .line 300
    .line 301
    :cond_8
    invoke-virtual {v8}, Lec;->b()I

    .line 302
    .line 303
    .line 304
    move-result v2

    .line 305
    invoke-virtual {v8}, Lec;->a()I

    .line 306
    .line 307
    .line 308
    move-result v9

    .line 309
    sub-int/2addr v2, v9

    .line 310
    invoke-virtual {v8}, Lec;->b()I

    .line 311
    .line 312
    .line 313
    move-result v9

    .line 314
    invoke-virtual {v8}, Lec;->a()I

    .line 315
    .line 316
    .line 317
    move-result v10

    .line 318
    sub-int/2addr v9, v10

    .line 319
    move v10, v14

    .line 320
    :goto_7
    if-gt v10, v13, :cond_10

    .line 321
    .line 322
    if-eq v10, v14, :cond_a

    .line 323
    .line 324
    add-int/lit8 v11, v10, -0x1

    .line 325
    .line 326
    add-int v11, v11, v21

    .line 327
    .line 328
    if-eq v10, v13, :cond_9

    .line 329
    .line 330
    add-int/lit8 v12, v10, 0x1

    .line 331
    .line 332
    add-int v12, v12, v21

    .line 333
    .line 334
    aget v12, v6, v12

    .line 335
    .line 336
    aget v15, v6, v11

    .line 337
    .line 338
    if-lt v12, v15, :cond_a

    .line 339
    .line 340
    :cond_9
    aget v11, v6, v11

    .line 341
    .line 342
    add-int/lit8 v12, v11, -0x1

    .line 343
    .line 344
    goto :goto_8

    .line 345
    :cond_a
    add-int/lit8 v11, v10, 0x1

    .line 346
    .line 347
    add-int v11, v11, v21

    .line 348
    .line 349
    aget v11, v6, v11

    .line 350
    .line 351
    move v12, v11

    .line 352
    :goto_8
    iget v15, v8, Lec;->d:I

    .line 353
    .line 354
    iget v1, v8, Lec;->b:I

    .line 355
    .line 356
    sub-int/2addr v1, v12

    .line 357
    sub-int/2addr v1, v10

    .line 358
    sub-int/2addr v15, v1

    .line 359
    if-eqz v13, :cond_c

    .line 360
    .line 361
    if-eq v12, v11, :cond_b

    .line 362
    .line 363
    move/from16 v16, v2

    .line 364
    .line 365
    move/from16 v22, v9

    .line 366
    .line 367
    move v2, v13

    .line 368
    move v1, v15

    .line 369
    goto :goto_9

    .line 370
    :cond_b
    add-int/lit8 v1, v15, 0x1

    .line 371
    .line 372
    move/from16 v16, v2

    .line 373
    .line 374
    move/from16 v22, v9

    .line 375
    .line 376
    move v2, v13

    .line 377
    goto :goto_9

    .line 378
    :cond_c
    move/from16 v16, v2

    .line 379
    .line 380
    move/from16 v22, v9

    .line 381
    .line 382
    move v1, v15

    .line 383
    const/4 v2, 0x0

    .line 384
    :goto_9
    iget v9, v8, Lec;->a:I

    .line 385
    .line 386
    if-le v12, v9, :cond_d

    .line 387
    .line 388
    iget v9, v8, Lec;->c:I

    .line 389
    .line 390
    if-le v15, v9, :cond_d

    .line 391
    .line 392
    add-int/lit8 v9, v12, -0x1

    .line 393
    .line 394
    move/from16 v24, v10

    .line 395
    .line 396
    add-int/lit8 v10, v15, -0x1

    .line 397
    .line 398
    invoke-virtual {v0, v9, v10}, Ldz;->e(II)Z

    .line 399
    .line 400
    .line 401
    move-result v25

    .line 402
    if-eqz v25, :cond_e

    .line 403
    .line 404
    move v12, v9

    .line 405
    move v15, v10

    .line 406
    move/from16 v10, v24

    .line 407
    .line 408
    goto :goto_9

    .line 409
    :cond_d
    move/from16 v24, v10

    .line 410
    .line 411
    :cond_e
    rem-int/lit8 v9, v16, 0x2

    .line 412
    .line 413
    add-int v10, v24, v21

    .line 414
    .line 415
    aput v12, v6, v10

    .line 416
    .line 417
    if-nez v9, :cond_f

    .line 418
    .line 419
    sub-int v9, v22, v24

    .line 420
    .line 421
    neg-int v10, v2

    .line 422
    if-lt v9, v10, :cond_f

    .line 423
    .line 424
    if-gt v9, v2, :cond_f

    .line 425
    .line 426
    add-int v9, v9, v21

    .line 427
    .line 428
    aget v2, v5, v9

    .line 429
    .line 430
    if-lt v2, v12, :cond_f

    .line 431
    .line 432
    new-instance v2, Led;

    .line 433
    .line 434
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 435
    .line 436
    .line 437
    iput v12, v2, Led;->a:I

    .line 438
    .line 439
    iput v15, v2, Led;->b:I

    .line 440
    .line 441
    iput v11, v2, Led;->c:I

    .line 442
    .line 443
    iput v1, v2, Led;->d:I

    .line 444
    .line 445
    const/4 v11, 0x1

    .line 446
    iput-boolean v11, v2, Led;->e:Z

    .line 447
    .line 448
    goto :goto_a

    .line 449
    :cond_f
    add-int/lit8 v10, v24, 0x2

    .line 450
    .line 451
    move/from16 v2, v16

    .line 452
    .line 453
    move/from16 v9, v22

    .line 454
    .line 455
    goto/16 :goto_7

    .line 456
    .line 457
    :cond_10
    const/4 v11, 0x1

    .line 458
    const/4 v2, 0x0

    .line 459
    :goto_a
    if-eqz v2, :cond_11

    .line 460
    .line 461
    move-object v10, v2

    .line 462
    goto :goto_b

    .line 463
    :cond_11
    add-int/lit8 v13, v13, 0x1

    .line 464
    .line 465
    move v2, v11

    .line 466
    move/from16 v1, v18

    .line 467
    .line 468
    move/from16 v9, v21

    .line 469
    .line 470
    move/from16 v11, v23

    .line 471
    .line 472
    goto/16 :goto_1

    .line 473
    .line 474
    :cond_12
    move/from16 v18, v1

    .line 475
    .line 476
    move v11, v2

    .line 477
    const/4 v10, 0x0

    .line 478
    :goto_b
    if-eqz v10, :cond_18

    .line 479
    .line 480
    invoke-virtual {v10}, Led;->a()I

    .line 481
    .line 482
    .line 483
    move-result v1

    .line 484
    if-lez v1, :cond_16

    .line 485
    .line 486
    iget v1, v10, Led;->d:I

    .line 487
    .line 488
    iget v14, v10, Led;->b:I

    .line 489
    .line 490
    sub-int/2addr v1, v14

    .line 491
    iget v2, v10, Led;->c:I

    .line 492
    .line 493
    iget v13, v10, Led;->a:I

    .line 494
    .line 495
    sub-int v15, v2, v13

    .line 496
    .line 497
    if-eq v1, v15, :cond_15

    .line 498
    .line 499
    iget-boolean v2, v10, Led;->e:Z

    .line 500
    .line 501
    if-eqz v2, :cond_13

    .line 502
    .line 503
    new-instance v12, Lwnm;

    .line 504
    .line 505
    invoke-virtual {v10}, Led;->a()I

    .line 506
    .line 507
    .line 508
    move-result v15

    .line 509
    const/16 v16, 0x0

    .line 510
    .line 511
    const/16 v17, 0x0

    .line 512
    .line 513
    invoke-direct/range {v12 .. v17}, Lwnm;-><init>(III[B[B)V

    .line 514
    .line 515
    .line 516
    goto :goto_c

    .line 517
    :cond_13
    if-le v1, v15, :cond_14

    .line 518
    .line 519
    add-int/lit8 v21, v14, 0x1

    .line 520
    .line 521
    new-instance v19, Lwnm;

    .line 522
    .line 523
    invoke-virtual {v10}, Led;->a()I

    .line 524
    .line 525
    .line 526
    move-result v22

    .line 527
    const/16 v23, 0x0

    .line 528
    .line 529
    const/16 v24, 0x0

    .line 530
    .line 531
    move/from16 v20, v13

    .line 532
    .line 533
    invoke-direct/range {v19 .. v24}, Lwnm;-><init>(III[B[B)V

    .line 534
    .line 535
    .line 536
    move-object/from16 v12, v19

    .line 537
    .line 538
    goto :goto_c

    .line 539
    :cond_14
    add-int/lit8 v13, v13, 0x1

    .line 540
    .line 541
    new-instance v12, Lwnm;

    .line 542
    .line 543
    invoke-virtual {v10}, Led;->a()I

    .line 544
    .line 545
    .line 546
    move-result v15

    .line 547
    const/16 v16, 0x0

    .line 548
    .line 549
    const/16 v17, 0x0

    .line 550
    .line 551
    invoke-direct/range {v12 .. v17}, Lwnm;-><init>(III[B[B)V

    .line 552
    .line 553
    .line 554
    goto :goto_c

    .line 555
    :cond_15
    new-instance v12, Lwnm;

    .line 556
    .line 557
    const/16 v16, 0x0

    .line 558
    .line 559
    const/16 v17, 0x0

    .line 560
    .line 561
    invoke-direct/range {v12 .. v17}, Lwnm;-><init>(III[B[B)V

    .line 562
    .line 563
    .line 564
    :goto_c
    invoke-interface {v3, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 565
    .line 566
    .line 567
    :cond_16
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 568
    .line 569
    .line 570
    move-result v1

    .line 571
    if-eqz v1, :cond_17

    .line 572
    .line 573
    new-instance v1, Lec;

    .line 574
    .line 575
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 576
    .line 577
    .line 578
    goto :goto_d

    .line 579
    :cond_17
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 580
    .line 581
    .line 582
    move-result v1

    .line 583
    add-int/lit8 v1, v1, -0x1

    .line 584
    .line 585
    invoke-interface {v7, v1}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 586
    .line 587
    .line 588
    move-result-object v1

    .line 589
    check-cast v1, Lec;

    .line 590
    .line 591
    :goto_d
    iget v2, v8, Lec;->a:I

    .line 592
    .line 593
    iput v2, v1, Lec;->a:I

    .line 594
    .line 595
    iget v2, v8, Lec;->c:I

    .line 596
    .line 597
    iput v2, v1, Lec;->c:I

    .line 598
    .line 599
    iget v2, v10, Led;->a:I

    .line 600
    .line 601
    iput v2, v1, Lec;->b:I

    .line 602
    .line 603
    iget v2, v10, Led;->b:I

    .line 604
    .line 605
    iput v2, v1, Lec;->d:I

    .line 606
    .line 607
    invoke-interface {v4, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 608
    .line 609
    .line 610
    iget v1, v8, Lec;->b:I

    .line 611
    .line 612
    iget v1, v8, Lec;->d:I

    .line 613
    .line 614
    iget v1, v10, Led;->c:I

    .line 615
    .line 616
    iput v1, v8, Lec;->a:I

    .line 617
    .line 618
    iget v1, v10, Led;->d:I

    .line 619
    .line 620
    iput v1, v8, Lec;->c:I

    .line 621
    .line 622
    invoke-interface {v4, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 623
    .line 624
    .line 625
    goto :goto_e

    .line 626
    :cond_18
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 627
    .line 628
    .line 629
    :goto_e
    move v2, v11

    .line 630
    move/from16 v1, v18

    .line 631
    .line 632
    goto/16 :goto_0

    .line 633
    .line 634
    :cond_19
    sget-object v1, Lee;->a:Ljava/util/Comparator;

    .line 635
    .line 636
    invoke-static {v3, v1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 637
    .line 638
    .line 639
    new-instance v1, Lea;

    .line 640
    .line 641
    invoke-direct {v1, v0, v3, v5, v6}, Lea;-><init>(Ldz;Ljava/util/List;[I[I)V

    .line 642
    .line 643
    .line 644
    return-object v1
.end method
