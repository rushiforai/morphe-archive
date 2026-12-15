.class public Lcng;
.super Lcnh;
.source "PG"


# instance fields
.field public volatile a:Lcni;

.field public volatile b:Lcni;

.field private final d:Lbad;


# direct methods
.method public constructor <init>(Lcnj;)V
    .locals 2

    .line 1
    sget-object v0, Lcnb;->a:Ljava/util/concurrent/atomic/AtomicLong;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1}, Lcnh;-><init>(Lcnj;)V

    .line 7
    .line 8
    .line 9
    sget v0, Lbae;->a:I

    .line 10
    .line 11
    new-instance v0, Lbad;

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    invoke-direct {v0, v1}, Lbad;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lcng;->d:Lbad;

    .line 18
    .line 19
    sget-object p0, Lbap;->a:[J

    .line 20
    .line 21
    new-instance p0, Lbao;

    .line 22
    .line 23
    invoke-direct {p0, v1}, Lbao;-><init>(I)V

    .line 24
    .line 25
    .line 26
    iget-boolean p0, p1, Lcnj;->e:Z

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public a(J)Lcni;
    .locals 46

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-wide/from16 v1, p1

    .line 4
    .line 5
    iget-object v3, v0, Lcng;->d:Lbad;

    .line 6
    .line 7
    monitor-enter v3

    .line 8
    :try_start_0
    invoke-static {v1, v2}, La;->j(J)I

    .line 9
    .line 10
    .line 11
    move-result v4

    .line 12
    ushr-int/lit8 v5, v4, 0x10

    .line 13
    .line 14
    xor-int/2addr v4, v5

    .line 15
    const v5, -0x3361d2af    # -8.293031E7f

    .line 16
    .line 17
    .line 18
    mul-int/2addr v4, v5

    .line 19
    ushr-int/lit8 v6, v4, 0x10

    .line 20
    .line 21
    xor-int/2addr v4, v6

    .line 22
    iget v6, v3, Lbad;->d:I

    .line 23
    .line 24
    and-int/lit8 v7, v4, 0x7f

    .line 25
    .line 26
    const/4 v8, 0x7

    .line 27
    ushr-int/2addr v4, v8

    .line 28
    and-int/2addr v4, v6

    .line 29
    int-to-long v9, v7

    .line 30
    const/4 v7, -0x1

    .line 31
    move v13, v7

    .line 32
    const/4 v12, 0x0

    .line 33
    :goto_0
    iget-object v14, v3, Lbad;->a:[J

    .line 34
    .line 35
    ushr-int/lit8 v15, v4, 0x3

    .line 36
    .line 37
    and-int/lit8 v16, v4, 0x7

    .line 38
    .line 39
    aget-wide v17, v14, v15

    .line 40
    .line 41
    move/from16 v19, v5

    .line 42
    .line 43
    shl-int/lit8 v5, v16, 0x3

    .line 44
    .line 45
    ushr-long v17, v17, v5

    .line 46
    .line 47
    add-int/lit8 v15, v15, 0x1

    .line 48
    .line 49
    aget-wide v15, v14, v15

    .line 50
    .line 51
    const-wide v20, 0x101010101010101L

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    mul-long v20, v20, v9

    .line 57
    .line 58
    const/4 v14, 0x1

    .line 59
    shl-long/2addr v15, v14

    .line 60
    not-int v5, v5

    .line 61
    shl-long/2addr v15, v5

    .line 62
    move v5, v8

    .line 63
    move-wide/from16 v22, v9

    .line 64
    .line 65
    or-long v8, v17, v15

    .line 66
    .line 67
    move v15, v5

    .line 68
    move v10, v6

    .line 69
    xor-long v5, v8, v20

    .line 70
    .line 71
    const-wide v16, -0x101010101010101L

    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    add-long v16, v5, v16

    .line 77
    .line 78
    not-long v5, v5

    .line 79
    and-long v16, v16, v5

    .line 80
    .line 81
    const-wide v5, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    and-long v16, v16, v5

    .line 87
    .line 88
    :goto_1
    const-wide/16 v24, 0x0

    .line 89
    .line 90
    cmp-long v18, v16, v24

    .line 91
    .line 92
    const-wide/16 v26, -0x1

    .line 93
    .line 94
    if-eqz v18, :cond_1

    .line 95
    .line 96
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 97
    .line 98
    .line 99
    move-result v18

    .line 100
    ushr-int/lit8 v18, v18, 0x3

    .line 101
    .line 102
    add-int v18, v4, v18

    .line 103
    .line 104
    and-int v18, v18, v10

    .line 105
    .line 106
    iget-object v11, v3, Lbad;->b:[J

    .line 107
    .line 108
    aget-wide v24, v11, v18

    .line 109
    .line 110
    cmp-long v11, v24, v1

    .line 111
    .line 112
    if-nez v11, :cond_0

    .line 113
    .line 114
    move/from16 v4, v18

    .line 115
    .line 116
    goto/16 :goto_f

    .line 117
    .line 118
    :cond_0
    add-long v26, v16, v26

    .line 119
    .line 120
    and-long v16, v16, v26

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_1
    move v11, v14

    .line 124
    move/from16 v16, v15

    .line 125
    .line 126
    const/16 v28, 0x0

    .line 127
    .line 128
    not-long v14, v8

    .line 129
    shl-long v17, v14, v16

    .line 130
    .line 131
    and-long v17, v8, v17

    .line 132
    .line 133
    and-long v17, v17, v5

    .line 134
    .line 135
    cmp-long v29, v17, v24

    .line 136
    .line 137
    move/from16 v30, v11

    .line 138
    .line 139
    const/16 v11, 0x8

    .line 140
    .line 141
    if-eqz v29, :cond_18

    .line 142
    .line 143
    if-ne v13, v7, :cond_2

    .line 144
    .line 145
    invoke-static/range {v17 .. v18}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 146
    .line 147
    .line 148
    move-result v13

    .line 149
    ushr-int/lit8 v13, v13, 0x3

    .line 150
    .line 151
    add-int/2addr v13, v4

    .line 152
    and-int/2addr v13, v10

    .line 153
    :cond_2
    const/16 v17, 0x6

    .line 154
    .line 155
    shl-long v14, v14, v17

    .line 156
    .line 157
    and-long/2addr v8, v14

    .line 158
    and-long/2addr v8, v5

    .line 159
    cmp-long v8, v8, v24

    .line 160
    .line 161
    if-eqz v8, :cond_18

    .line 162
    .line 163
    iget v4, v3, Lbad;->f:I

    .line 164
    .line 165
    iget-object v7, v3, Lbad;->a:[J

    .line 166
    .line 167
    shr-int/lit8 v8, v13, 0x3

    .line 168
    .line 169
    aget-wide v8, v7, v8

    .line 170
    .line 171
    and-int/lit8 v10, v13, 0x7

    .line 172
    .line 173
    shl-int/lit8 v10, v10, 0x3

    .line 174
    .line 175
    shr-long/2addr v8, v10

    .line 176
    const-wide/16 v14, 0xff

    .line 177
    .line 178
    and-long/2addr v8, v14

    .line 179
    const-wide/16 v17, 0xfe

    .line 180
    .line 181
    cmp-long v8, v8, v17

    .line 182
    .line 183
    if-nez v8, :cond_3

    .line 184
    .line 185
    move/from16 v8, v30

    .line 186
    .line 187
    goto :goto_2

    .line 188
    :cond_3
    move/from16 v8, v28

    .line 189
    .line 190
    :goto_2
    if-nez v4, :cond_15

    .line 191
    .line 192
    if-nez v8, :cond_14

    .line 193
    .line 194
    invoke-static {v1, v2}, La;->j(J)I

    .line 195
    .line 196
    .line 197
    move-result v4

    .line 198
    ushr-int/lit8 v8, v4, 0x10

    .line 199
    .line 200
    xor-int/2addr v4, v8

    .line 201
    mul-int v4, v4, v19

    .line 202
    .line 203
    ushr-int/lit8 v8, v4, 0x10

    .line 204
    .line 205
    iget v9, v3, Lbad;->d:I

    .line 206
    .line 207
    if-le v9, v11, :cond_d

    .line 208
    .line 209
    iget v10, v3, Lbad;->e:I

    .line 210
    .line 211
    int-to-long v12, v10

    .line 212
    move/from16 v29, v11

    .line 213
    .line 214
    move-wide/from16 v20, v12

    .line 215
    .line 216
    int-to-long v11, v9

    .line 217
    const/4 v13, 0x5

    .line 218
    shl-long v20, v20, v13

    .line 219
    .line 220
    const-wide/16 v22, 0x19

    .line 221
    .line 222
    mul-long v11, v11, v22

    .line 223
    .line 224
    cmp-long v11, v20, v11

    .line 225
    .line 226
    if-gtz v11, :cond_e

    .line 227
    .line 228
    if-nez v10, :cond_4

    .line 229
    .line 230
    invoke-static {v7, v5, v6}, Lacsp;->E([JJ)V

    .line 231
    .line 232
    .line 233
    iget-object v7, v3, Lbad;->a:[J

    .line 234
    .line 235
    iget v9, v3, Lbad;->d:I

    .line 236
    .line 237
    ushr-int/lit8 v10, v9, 0x3

    .line 238
    .line 239
    and-int/lit8 v9, v9, 0x7

    .line 240
    .line 241
    shl-int/lit8 v9, v9, 0x3

    .line 242
    .line 243
    aget-wide v11, v7, v10

    .line 244
    .line 245
    move-wide/from16 v31, v5

    .line 246
    .line 247
    shl-long v5, v14, v9

    .line 248
    .line 249
    move-wide/from16 v22, v14

    .line 250
    .line 251
    not-long v14, v5

    .line 252
    and-long/2addr v11, v14

    .line 253
    or-long/2addr v11, v5

    .line 254
    aput-wide v11, v7, v10

    .line 255
    .line 256
    invoke-virtual {v3}, Lbad;->b()V

    .line 257
    .line 258
    .line 259
    move/from16 v34, v4

    .line 260
    .line 261
    goto/16 :goto_b

    .line 262
    .line 263
    :cond_4
    move-wide/from16 v31, v5

    .line 264
    .line 265
    move-wide/from16 v22, v14

    .line 266
    .line 267
    iget-object v5, v3, Lbad;->b:[J

    .line 268
    .line 269
    iget-object v6, v3, Lbad;->c:[Ljava/lang/Object;

    .line 270
    .line 271
    add-int/lit8 v10, v9, 0x7

    .line 272
    .line 273
    shr-int/lit8 v10, v10, 0x3

    .line 274
    .line 275
    move/from16 v11, v28

    .line 276
    .line 277
    :goto_3
    if-ge v11, v10, :cond_5

    .line 278
    .line 279
    aget-wide v12, v7, v11

    .line 280
    .line 281
    and-long v12, v12, v31

    .line 282
    .line 283
    not-long v14, v12

    .line 284
    ushr-long v12, v12, v16

    .line 285
    .line 286
    add-long/2addr v14, v12

    .line 287
    const-wide v12, -0x101010101010102L

    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    and-long/2addr v14, v12

    .line 293
    aput-wide v14, v7, v11

    .line 294
    .line 295
    add-int/lit8 v11, v11, 0x1

    .line 296
    .line 297
    goto :goto_3

    .line 298
    :cond_5
    invoke-static {v7}, Lacsp;->k([J)I

    .line 299
    .line 300
    .line 301
    move-result v10

    .line 302
    add-int/lit8 v11, v10, -0x1

    .line 303
    .line 304
    aget-wide v12, v7, v11

    .line 305
    .line 306
    const-wide v14, 0xffffffffffffffL

    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    and-long/2addr v12, v14

    .line 312
    const-wide/high16 v14, -0x100000000000000L

    .line 313
    .line 314
    or-long/2addr v12, v14

    .line 315
    aput-wide v12, v7, v11

    .line 316
    .line 317
    aget-wide v11, v7, v28

    .line 318
    .line 319
    aput-wide v11, v7, v10

    .line 320
    .line 321
    iget v10, v3, Lbad;->e:I

    .line 322
    .line 323
    move/from16 v11, v28

    .line 324
    .line 325
    :goto_4
    if-eq v11, v9, :cond_b

    .line 326
    .line 327
    shr-int/lit8 v12, v11, 0x3

    .line 328
    .line 329
    aget-wide v12, v7, v12

    .line 330
    .line 331
    and-int/lit8 v14, v11, 0x7

    .line 332
    .line 333
    shl-int/lit8 v14, v14, 0x3

    .line 334
    .line 335
    shr-long/2addr v12, v14

    .line 336
    and-long v12, v12, v22

    .line 337
    .line 338
    const-wide/16 v20, 0x80

    .line 339
    .line 340
    cmp-long v15, v12, v20

    .line 341
    .line 342
    if-eqz v15, :cond_6

    .line 343
    .line 344
    cmp-long v12, v12, v17

    .line 345
    .line 346
    if-eqz v12, :cond_7

    .line 347
    .line 348
    :cond_6
    add-int/lit8 v11, v11, 0x1

    .line 349
    .line 350
    move/from16 v34, v4

    .line 351
    .line 352
    move-object/from16 v27, v5

    .line 353
    .line 354
    move-object/from16 v35, v6

    .line 355
    .line 356
    move-object/from16 v33, v7

    .line 357
    .line 358
    goto/16 :goto_7

    .line 359
    .line 360
    :cond_7
    aget-wide v12, v5, v11

    .line 361
    .line 362
    invoke-static {v12, v13}, La;->j(J)I

    .line 363
    .line 364
    .line 365
    move-result v12

    .line 366
    ushr-int/lit8 v13, v12, 0x10

    .line 367
    .line 368
    xor-int/2addr v12, v13

    .line 369
    mul-int v12, v12, v19

    .line 370
    .line 371
    ushr-int/lit8 v13, v12, 0x10

    .line 372
    .line 373
    xor-int/2addr v12, v13

    .line 374
    ushr-int/lit8 v13, v12, 0x7

    .line 375
    .line 376
    and-int/2addr v13, v9

    .line 377
    move v15, v13

    .line 378
    move/from16 v26, v28

    .line 379
    .line 380
    :goto_5
    ushr-int/lit8 v27, v15, 0x3

    .line 381
    .line 382
    and-int/lit8 v33, v15, 0x7

    .line 383
    .line 384
    move/from16 v34, v4

    .line 385
    .line 386
    shl-int/lit8 v4, v33, 0x3

    .line 387
    .line 388
    aget-wide v35, v7, v27

    .line 389
    .line 390
    ushr-long v35, v35, v4

    .line 391
    .line 392
    add-int/lit8 v27, v27, 0x1

    .line 393
    .line 394
    aget-wide v37, v7, v27

    .line 395
    .line 396
    shl-long v37, v37, v30

    .line 397
    .line 398
    not-int v4, v4

    .line 399
    shl-long v37, v37, v4

    .line 400
    .line 401
    move-object/from16 v27, v5

    .line 402
    .line 403
    or-long v4, v35, v37

    .line 404
    .line 405
    move-object/from16 v35, v6

    .line 406
    .line 407
    move-object/from16 v33, v7

    .line 408
    .line 409
    not-long v6, v4

    .line 410
    shl-long v6, v6, v16

    .line 411
    .line 412
    and-long/2addr v4, v6

    .line 413
    and-long v4, v4, v31

    .line 414
    .line 415
    cmp-long v6, v4, v24

    .line 416
    .line 417
    if-eqz v6, :cond_a

    .line 418
    .line 419
    invoke-static {v4, v5}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 420
    .line 421
    .line 422
    move-result v4

    .line 423
    ushr-int/lit8 v4, v4, 0x3

    .line 424
    .line 425
    add-int/2addr v15, v4

    .line 426
    and-int/2addr v15, v9

    .line 427
    sub-int v4, v15, v13

    .line 428
    .line 429
    and-int/2addr v4, v9

    .line 430
    shr-int/lit8 v4, v4, 0x3

    .line 431
    .line 432
    sub-int v5, v11, v13

    .line 433
    .line 434
    and-int/2addr v5, v9

    .line 435
    shr-int/lit8 v5, v5, 0x3

    .line 436
    .line 437
    if-ne v4, v5, :cond_8

    .line 438
    .line 439
    and-int/lit8 v12, v12, 0x7f

    .line 440
    .line 441
    ushr-int/lit8 v4, v11, 0x3

    .line 442
    .line 443
    aget-wide v5, v33, v4

    .line 444
    .line 445
    int-to-long v12, v12

    .line 446
    move v7, v4

    .line 447
    move-wide/from16 v20, v5

    .line 448
    .line 449
    shl-long v4, v22, v14

    .line 450
    .line 451
    not-long v4, v4

    .line 452
    and-long v4, v20, v4

    .line 453
    .line 454
    shl-long/2addr v12, v14

    .line 455
    or-long/2addr v4, v12

    .line 456
    aput-wide v4, v33, v7

    .line 457
    .line 458
    invoke-static/range {v33 .. v33}, Lacsp;->k([J)I

    .line 459
    .line 460
    .line 461
    move-result v4

    .line 462
    aget-wide v5, v33, v28

    .line 463
    .line 464
    aput-wide v5, v33, v4

    .line 465
    .line 466
    add-int/lit8 v10, v10, -0x1

    .line 467
    .line 468
    if-eqz v10, :cond_c

    .line 469
    .line 470
    add-int/lit8 v11, v11, 0x1

    .line 471
    .line 472
    goto :goto_7

    .line 473
    :cond_8
    shr-int/lit8 v4, v15, 0x3

    .line 474
    .line 475
    aget-wide v4, v33, v4

    .line 476
    .line 477
    and-int/lit8 v12, v12, 0x7f

    .line 478
    .line 479
    ushr-int/lit8 v6, v15, 0x3

    .line 480
    .line 481
    and-int/lit8 v7, v15, 0x7

    .line 482
    .line 483
    shl-int/lit8 v7, v7, 0x3

    .line 484
    .line 485
    shr-long/2addr v4, v7

    .line 486
    and-long v4, v4, v22

    .line 487
    .line 488
    cmp-long v4, v4, v20

    .line 489
    .line 490
    if-nez v4, :cond_9

    .line 491
    .line 492
    aget-wide v4, v33, v6

    .line 493
    .line 494
    move-wide/from16 v36, v4

    .line 495
    .line 496
    shl-long v4, v22, v7

    .line 497
    .line 498
    int-to-long v12, v12

    .line 499
    not-long v4, v4

    .line 500
    shl-long/2addr v12, v7

    .line 501
    and-long v4, v36, v4

    .line 502
    .line 503
    or-long/2addr v4, v12

    .line 504
    aput-wide v4, v33, v6

    .line 505
    .line 506
    ushr-int/lit8 v4, v11, 0x3

    .line 507
    .line 508
    aget-wide v5, v33, v4

    .line 509
    .line 510
    shl-long v12, v22, v14

    .line 511
    .line 512
    not-long v12, v12

    .line 513
    and-long/2addr v5, v12

    .line 514
    shl-long v20, v20, v14

    .line 515
    .line 516
    or-long v5, v5, v20

    .line 517
    .line 518
    aput-wide v5, v33, v4

    .line 519
    .line 520
    aget-wide v4, v27, v11

    .line 521
    .line 522
    aput-wide v4, v27, v15

    .line 523
    .line 524
    aput-wide v24, v27, v11

    .line 525
    .line 526
    aget-object v4, v35, v11

    .line 527
    .line 528
    aput-object v4, v35, v15

    .line 529
    .line 530
    const/4 v4, 0x0

    .line 531
    aput-object v4, v35, v11

    .line 532
    .line 533
    goto :goto_6

    .line 534
    :cond_9
    aget-wide v4, v33, v6

    .line 535
    .line 536
    shl-long v13, v22, v7

    .line 537
    .line 538
    move-wide/from16 v20, v4

    .line 539
    .line 540
    int-to-long v4, v12

    .line 541
    not-long v12, v13

    .line 542
    shl-long/2addr v4, v7

    .line 543
    and-long v12, v20, v12

    .line 544
    .line 545
    or-long/2addr v12, v4

    .line 546
    aput-wide v12, v33, v6

    .line 547
    .line 548
    aget-wide v4, v27, v15

    .line 549
    .line 550
    aget-wide v6, v27, v11

    .line 551
    .line 552
    aput-wide v6, v27, v15

    .line 553
    .line 554
    aput-wide v4, v27, v11

    .line 555
    .line 556
    aget-object v4, v35, v15

    .line 557
    .line 558
    aget-object v5, v35, v11

    .line 559
    .line 560
    aput-object v5, v35, v15

    .line 561
    .line 562
    aput-object v4, v35, v11

    .line 563
    .line 564
    add-int/lit8 v11, v11, -0x1

    .line 565
    .line 566
    :goto_6
    invoke-static/range {v33 .. v33}, Lacsp;->k([J)I

    .line 567
    .line 568
    .line 569
    move-result v4

    .line 570
    aget-wide v5, v33, v28

    .line 571
    .line 572
    aput-wide v5, v33, v4

    .line 573
    .line 574
    add-int/lit8 v10, v10, -0x1

    .line 575
    .line 576
    if-eqz v10, :cond_c

    .line 577
    .line 578
    add-int/lit8 v11, v11, 0x1

    .line 579
    .line 580
    :goto_7
    move-object/from16 v5, v27

    .line 581
    .line 582
    move-object/from16 v7, v33

    .line 583
    .line 584
    move/from16 v4, v34

    .line 585
    .line 586
    move-object/from16 v6, v35

    .line 587
    .line 588
    goto/16 :goto_4

    .line 589
    .line 590
    :cond_a
    add-int/lit8 v26, v26, 0x8

    .line 591
    .line 592
    add-int v15, v15, v26

    .line 593
    .line 594
    and-int/2addr v15, v9

    .line 595
    move-object/from16 v5, v27

    .line 596
    .line 597
    move-object/from16 v7, v33

    .line 598
    .line 599
    move/from16 v4, v34

    .line 600
    .line 601
    move-object/from16 v6, v35

    .line 602
    .line 603
    goto/16 :goto_5

    .line 604
    .line 605
    :cond_b
    move/from16 v34, v4

    .line 606
    .line 607
    :cond_c
    invoke-virtual {v3}, Lbad;->b()V

    .line 608
    .line 609
    .line 610
    goto/16 :goto_b

    .line 611
    .line 612
    :cond_d
    move/from16 v29, v11

    .line 613
    .line 614
    :cond_e
    move/from16 v34, v4

    .line 615
    .line 616
    move-wide/from16 v31, v5

    .line 617
    .line 618
    move-wide/from16 v22, v14

    .line 619
    .line 620
    invoke-static {v9}, Lbap;->b(I)I

    .line 621
    .line 622
    .line 623
    move-result v4

    .line 624
    iget-object v5, v3, Lbad;->a:[J

    .line 625
    .line 626
    iget-object v6, v3, Lbad;->b:[J

    .line 627
    .line 628
    iget-object v7, v3, Lbad;->c:[Ljava/lang/Object;

    .line 629
    .line 630
    invoke-virtual {v3, v4}, Lbad;->c(I)V

    .line 631
    .line 632
    .line 633
    iget-object v4, v3, Lbad;->a:[J

    .line 634
    .line 635
    iget-object v9, v3, Lbad;->b:[J

    .line 636
    .line 637
    iget-object v10, v3, Lbad;->c:[Ljava/lang/Object;

    .line 638
    .line 639
    iget v11, v3, Lbad;->d:I

    .line 640
    .line 641
    array-length v12, v5

    .line 642
    add-int/lit8 v12, v12, -0x2

    .line 643
    .line 644
    move/from16 v13, v28

    .line 645
    .line 646
    :goto_8
    if-gt v13, v12, :cond_11

    .line 647
    .line 648
    aget-wide v14, v5, v13

    .line 649
    .line 650
    not-long v14, v14

    .line 651
    and-long v14, v14, v31

    .line 652
    .line 653
    :goto_9
    cmp-long v20, v14, v24

    .line 654
    .line 655
    if-eqz v20, :cond_10

    .line 656
    .line 657
    shl-int/lit8 v20, v13, 0x3

    .line 658
    .line 659
    invoke-static {v14, v15}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 660
    .line 661
    .line 662
    move-result v21

    .line 663
    ushr-int/lit8 v21, v21, 0x3

    .line 664
    .line 665
    add-int v20, v20, v21

    .line 666
    .line 667
    aget-wide v35, v6, v20

    .line 668
    .line 669
    invoke-static/range {v35 .. v36}, La;->j(J)I

    .line 670
    .line 671
    .line 672
    move-result v21

    .line 673
    ushr-int/lit8 v33, v21, 0x10

    .line 674
    .line 675
    xor-int v21, v21, v33

    .line 676
    .line 677
    mul-int v21, v21, v19

    .line 678
    .line 679
    ushr-int/lit8 v33, v21, 0x10

    .line 680
    .line 681
    xor-int v21, v21, v33

    .line 682
    .line 683
    ushr-int/lit8 v33, v21, 0x7

    .line 684
    .line 685
    and-int v33, v33, v11

    .line 686
    .line 687
    move/from16 v37, v28

    .line 688
    .line 689
    :goto_a
    ushr-int/lit8 v38, v33, 0x3

    .line 690
    .line 691
    and-int/lit8 v39, v33, 0x7

    .line 692
    .line 693
    move-object/from16 v40, v4

    .line 694
    .line 695
    shl-int/lit8 v4, v39, 0x3

    .line 696
    .line 697
    aget-wide v41, v40, v38

    .line 698
    .line 699
    ushr-long v41, v41, v4

    .line 700
    .line 701
    add-int/lit8 v38, v38, 0x1

    .line 702
    .line 703
    aget-wide v38, v40, v38

    .line 704
    .line 705
    shl-long v38, v38, v30

    .line 706
    .line 707
    not-int v4, v4

    .line 708
    shl-long v38, v38, v4

    .line 709
    .line 710
    move-object/from16 v43, v5

    .line 711
    .line 712
    or-long v4, v41, v38

    .line 713
    .line 714
    move-object/from16 v38, v6

    .line 715
    .line 716
    move-object/from16 v39, v7

    .line 717
    .line 718
    not-long v6, v4

    .line 719
    shl-long v6, v6, v16

    .line 720
    .line 721
    and-long/2addr v4, v6

    .line 722
    and-long v4, v4, v31

    .line 723
    .line 724
    cmp-long v6, v4, v24

    .line 725
    .line 726
    if-eqz v6, :cond_f

    .line 727
    .line 728
    invoke-static {v4, v5}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 729
    .line 730
    .line 731
    move-result v4

    .line 732
    ushr-int/lit8 v4, v4, 0x3

    .line 733
    .line 734
    add-int v33, v33, v4

    .line 735
    .line 736
    and-int v33, v33, v11

    .line 737
    .line 738
    and-int/lit8 v4, v21, 0x7f

    .line 739
    .line 740
    ushr-int/lit8 v5, v33, 0x3

    .line 741
    .line 742
    and-int/lit8 v6, v33, 0x7

    .line 743
    .line 744
    shl-int/lit8 v6, v6, 0x3

    .line 745
    .line 746
    aget-wide v41, v40, v5

    .line 747
    .line 748
    move v7, v5

    .line 749
    int-to-long v4, v4

    .line 750
    move-wide/from16 v44, v4

    .line 751
    .line 752
    shl-long v4, v22, v6

    .line 753
    .line 754
    not-long v4, v4

    .line 755
    and-long v41, v41, v4

    .line 756
    .line 757
    shl-long v4, v44, v6

    .line 758
    .line 759
    or-long v41, v41, v4

    .line 760
    .line 761
    aput-wide v41, v40, v7

    .line 762
    .line 763
    add-int/lit8 v4, v33, -0x7

    .line 764
    .line 765
    and-int/2addr v4, v11

    .line 766
    add-int/lit8 v4, v4, 0x7

    .line 767
    .line 768
    shr-int/lit8 v4, v4, 0x3

    .line 769
    .line 770
    aput-wide v41, v40, v4

    .line 771
    .line 772
    aput-wide v35, v9, v33

    .line 773
    .line 774
    aget-object v4, v39, v20

    .line 775
    .line 776
    aput-object v4, v10, v33

    .line 777
    .line 778
    add-long v4, v14, v26

    .line 779
    .line 780
    and-long/2addr v14, v4

    .line 781
    move-object/from16 v6, v38

    .line 782
    .line 783
    move-object/from16 v7, v39

    .line 784
    .line 785
    move-object/from16 v4, v40

    .line 786
    .line 787
    move-object/from16 v5, v43

    .line 788
    .line 789
    goto/16 :goto_9

    .line 790
    .line 791
    :cond_f
    add-int/lit8 v37, v37, 0x8

    .line 792
    .line 793
    add-int v33, v33, v37

    .line 794
    .line 795
    and-int v33, v33, v11

    .line 796
    .line 797
    move-object/from16 v6, v38

    .line 798
    .line 799
    move-object/from16 v7, v39

    .line 800
    .line 801
    move-object/from16 v4, v40

    .line 802
    .line 803
    move-object/from16 v5, v43

    .line 804
    .line 805
    goto :goto_a

    .line 806
    :cond_10
    add-int/lit8 v13, v13, 0x1

    .line 807
    .line 808
    goto/16 :goto_8

    .line 809
    .line 810
    :cond_11
    :goto_b
    iget-object v4, v3, Lbad;->a:[J

    .line 811
    .line 812
    iget v5, v3, Lbad;->d:I

    .line 813
    .line 814
    xor-int v6, v34, v8

    .line 815
    .line 816
    ushr-int/lit8 v7, v6, 0x7

    .line 817
    .line 818
    and-int/2addr v7, v5

    .line 819
    move/from16 v8, v28

    .line 820
    .line 821
    :goto_c
    ushr-int/lit8 v9, v7, 0x3

    .line 822
    .line 823
    and-int/lit8 v10, v7, 0x7

    .line 824
    .line 825
    shl-int/lit8 v10, v10, 0x3

    .line 826
    .line 827
    aget-wide v11, v4, v9

    .line 828
    .line 829
    ushr-long/2addr v11, v10

    .line 830
    add-int/lit8 v9, v9, 0x1

    .line 831
    .line 832
    aget-wide v13, v4, v9

    .line 833
    .line 834
    shl-long v13, v13, v30

    .line 835
    .line 836
    not-int v9, v10

    .line 837
    shl-long/2addr v13, v9

    .line 838
    or-long/2addr v11, v13

    .line 839
    not-long v9, v11

    .line 840
    shl-long v9, v9, v16

    .line 841
    .line 842
    and-long/2addr v11, v9

    .line 843
    and-long v11, v11, v31

    .line 844
    .line 845
    cmp-long v9, v11, v24

    .line 846
    .line 847
    if-eqz v9, :cond_13

    .line 848
    .line 849
    invoke-static {v11, v12}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 850
    .line 851
    .line 852
    move-result v8

    .line 853
    ushr-int/lit8 v8, v8, 0x3

    .line 854
    .line 855
    add-int/2addr v7, v8

    .line 856
    and-int/2addr v7, v5

    .line 857
    shr-int/lit8 v8, v7, 0x3

    .line 858
    .line 859
    aget-wide v8, v4, v8

    .line 860
    .line 861
    and-int/lit8 v10, v7, 0x7

    .line 862
    .line 863
    shl-int/lit8 v10, v10, 0x3

    .line 864
    .line 865
    shr-long/2addr v8, v10

    .line 866
    and-long v8, v8, v22

    .line 867
    .line 868
    cmp-long v8, v8, v17

    .line 869
    .line 870
    if-nez v8, :cond_12

    .line 871
    .line 872
    move/from16 v11, v28

    .line 873
    .line 874
    goto :goto_d

    .line 875
    :cond_12
    move/from16 v11, v30

    .line 876
    .line 877
    :goto_d
    and-int/lit8 v6, v6, 0x7f

    .line 878
    .line 879
    ushr-int/lit8 v8, v7, 0x3

    .line 880
    .line 881
    aget-wide v12, v4, v8

    .line 882
    .line 883
    int-to-long v14, v6

    .line 884
    move-object v9, v4

    .line 885
    move/from16 v19, v5

    .line 886
    .line 887
    shl-long v4, v22, v10

    .line 888
    .line 889
    not-long v4, v4

    .line 890
    and-long/2addr v12, v4

    .line 891
    shl-long/2addr v14, v10

    .line 892
    or-long/2addr v12, v14

    .line 893
    aput-wide v12, v9, v8

    .line 894
    .line 895
    add-int/lit8 v4, v7, -0x7

    .line 896
    .line 897
    and-int v4, v4, v19

    .line 898
    .line 899
    add-int/lit8 v4, v4, 0x7

    .line 900
    .line 901
    shr-int/lit8 v4, v4, 0x3

    .line 902
    .line 903
    aput-wide v12, v9, v4

    .line 904
    .line 905
    iget v4, v3, Lbad;->e:I

    .line 906
    .line 907
    add-int/lit8 v4, v4, 0x1

    .line 908
    .line 909
    iput v4, v3, Lbad;->e:I

    .line 910
    .line 911
    iget v4, v3, Lbad;->f:I

    .line 912
    .line 913
    sub-int/2addr v4, v11

    .line 914
    iput v4, v3, Lbad;->f:I

    .line 915
    .line 916
    not-int v4, v7

    .line 917
    goto :goto_f

    .line 918
    :cond_13
    move/from16 v19, v5

    .line 919
    .line 920
    add-int/lit8 v8, v8, 0x8

    .line 921
    .line 922
    add-int/2addr v7, v8

    .line 923
    and-int v7, v7, v19

    .line 924
    .line 925
    goto :goto_c

    .line 926
    :cond_14
    move/from16 v11, v28

    .line 927
    .line 928
    move/from16 v8, v30

    .line 929
    .line 930
    goto :goto_e

    .line 931
    :cond_15
    move v11, v4

    .line 932
    :goto_e
    move-object/from16 v33, v7

    .line 933
    .line 934
    move-wide/from16 v22, v14

    .line 935
    .line 936
    iget v4, v3, Lbad;->d:I

    .line 937
    .line 938
    const-wide/16 v5, 0x7f

    .line 939
    .line 940
    and-long v20, v20, v5

    .line 941
    .line 942
    ushr-int/lit8 v5, v13, 0x3

    .line 943
    .line 944
    aget-wide v6, v33, v5

    .line 945
    .line 946
    shl-long v14, v22, v10

    .line 947
    .line 948
    not-long v14, v14

    .line 949
    and-long/2addr v6, v14

    .line 950
    shl-long v20, v20, v10

    .line 951
    .line 952
    or-long v6, v6, v20

    .line 953
    .line 954
    aput-wide v6, v33, v5

    .line 955
    .line 956
    add-int/lit8 v5, v13, -0x7

    .line 957
    .line 958
    and-int/2addr v5, v4

    .line 959
    add-int/lit8 v5, v5, 0x7

    .line 960
    .line 961
    shr-int/lit8 v5, v5, 0x3

    .line 962
    .line 963
    aput-wide v6, v33, v5

    .line 964
    .line 965
    iget v4, v3, Lbad;->e:I

    .line 966
    .line 967
    add-int/lit8 v4, v4, 0x1

    .line 968
    .line 969
    iput v4, v3, Lbad;->e:I

    .line 970
    .line 971
    xor-int/lit8 v8, v8, 0x1

    .line 972
    .line 973
    sub-int/2addr v11, v8

    .line 974
    iput v11, v3, Lbad;->f:I

    .line 975
    .line 976
    not-int v4, v13

    .line 977
    :goto_f
    if-gez v4, :cond_16

    .line 978
    .line 979
    new-instance v5, Lcni;

    .line 980
    .line 981
    invoke-direct {v5, v1, v2, v0}, Lcni;-><init>(JLcng;)V

    .line 982
    .line 983
    .line 984
    not-int v0, v4

    .line 985
    iget-object v4, v3, Lbad;->b:[J

    .line 986
    .line 987
    aput-wide v1, v4, v0

    .line 988
    .line 989
    iget-object v1, v3, Lbad;->c:[Ljava/lang/Object;

    .line 990
    .line 991
    aput-object v5, v1, v0

    .line 992
    .line 993
    goto :goto_10

    .line 994
    :cond_16
    iget-object v5, v3, Lbad;->c:[Ljava/lang/Object;

    .line 995
    .line 996
    aget-object v5, v5, v4

    .line 997
    .line 998
    if-nez v5, :cond_17

    .line 999
    .line 1000
    new-instance v5, Lcni;

    .line 1001
    .line 1002
    invoke-direct {v5, v1, v2, v0}, Lcni;-><init>(JLcng;)V

    .line 1003
    .line 1004
    .line 1005
    iget-object v0, v3, Lbad;->b:[J

    .line 1006
    .line 1007
    aput-wide v1, v0, v4

    .line 1008
    .line 1009
    iget-object v0, v3, Lbad;->c:[Ljava/lang/Object;

    .line 1010
    .line 1011
    aput-object v5, v0, v4

    .line 1012
    .line 1013
    :cond_17
    :goto_10
    check-cast v5, Lcni;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1014
    .line 1015
    monitor-exit v3

    .line 1016
    return-object v5

    .line 1017
    :cond_18
    move/from16 v29, v11

    .line 1018
    .line 1019
    add-int/lit8 v12, v12, 0x8

    .line 1020
    .line 1021
    add-int/2addr v4, v12

    .line 1022
    and-int/2addr v4, v10

    .line 1023
    move v6, v10

    .line 1024
    move/from16 v8, v16

    .line 1025
    .line 1026
    move/from16 v5, v19

    .line 1027
    .line 1028
    move-wide/from16 v9, v22

    .line 1029
    .line 1030
    goto/16 :goto_0

    .line 1031
    .line 1032
    :catchall_0
    move-exception v0

    .line 1033
    monitor-exit v3

    .line 1034
    throw v0
.end method
