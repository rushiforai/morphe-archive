.class public final Lbbb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbax;


# instance fields
.field private a:Legp;

.field private final b:Lya;


# direct methods
.method public constructor <init>(Lya;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbbb;->b:Lya;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(F)F
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    cmpg-float v3, v1, v2

    .line 7
    .line 8
    if-lez v3, :cond_2c

    .line 9
    .line 10
    const/high16 v3, 0x3f800000    # 1.0f

    .line 11
    .line 12
    cmpl-float v4, v1, v3

    .line 13
    .line 14
    if-ltz v4, :cond_0

    .line 15
    .line 16
    move v2, v3

    .line 17
    return v2

    .line 18
    :cond_0
    iget-object v4, v0, Lbbb;->a:Legp;

    .line 19
    .line 20
    const/4 v5, 0x7

    .line 21
    const/4 v6, 0x5

    .line 22
    const/4 v7, 0x6

    .line 23
    const/4 v9, 0x4

    .line 24
    const/4 v11, 0x2

    .line 25
    const/4 v12, 0x1

    .line 26
    const/4 v13, 0x0

    .line 27
    if-nez v4, :cond_16

    .line 28
    .line 29
    new-array v4, v6, [F

    .line 30
    .line 31
    new-instance v15, Legp;

    .line 32
    .line 33
    invoke-direct {v15}, Legp;-><init>()V

    .line 34
    .line 35
    .line 36
    iget-object v14, v0, Lbbb;->b:Lya;

    .line 37
    .line 38
    move/from16 v20, v6

    .line 39
    .line 40
    new-instance v6, Lbbu;

    .line 41
    .line 42
    invoke-direct {v6, v14}, Lbbu;-><init>(Lya;)V

    .line 43
    .line 44
    .line 45
    :goto_0
    invoke-virtual {v6}, Lbbu;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v14

    .line 49
    if-eqz v14, :cond_13

    .line 50
    .line 51
    invoke-virtual {v6}, Lbbu;->a()Lbcb;

    .line 52
    .line 53
    .line 54
    move-result-object v14

    .line 55
    const/high16 v21, 0x40400000    # 3.0f

    .line 56
    .line 57
    iget v8, v14, Lbcb;->b:I

    .line 58
    .line 59
    if-ne v8, v7, :cond_1

    .line 60
    .line 61
    const-string v8, "The path cannot contain a close() command."

    .line 62
    .line 63
    invoke-static {v8}, Lbbc;->b(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    move v8, v7

    .line 67
    :cond_1
    if-eq v8, v12, :cond_12

    .line 68
    .line 69
    if-eq v8, v5, :cond_12

    .line 70
    .line 71
    move/from16 v22, v5

    .line 72
    .line 73
    iget-object v5, v14, Lbcb;->a:[F

    .line 74
    .line 75
    add-int/lit8 v8, v8, -0x1

    .line 76
    .line 77
    if-eq v8, v11, :cond_3

    .line 78
    .line 79
    if-eq v8, v9, :cond_2

    .line 80
    .line 81
    move/from16 v23, v7

    .line 82
    .line 83
    move v2, v13

    .line 84
    goto :goto_1

    .line 85
    :cond_2
    aget v16, v5, v11

    .line 86
    .line 87
    aget v17, v5, v13

    .line 88
    .line 89
    sub-float v17, v16, v17

    .line 90
    .line 91
    move/from16 v23, v7

    .line 92
    .line 93
    mul-float v7, v17, v21

    .line 94
    .line 95
    aget v17, v5, v9

    .line 96
    .line 97
    sub-float v16, v17, v16

    .line 98
    .line 99
    mul-float v10, v16, v21

    .line 100
    .line 101
    aget v16, v5, v23

    .line 102
    .line 103
    sub-float v16, v16, v17

    .line 104
    .line 105
    mul-float v3, v16, v21

    .line 106
    .line 107
    invoke-static {v7, v10, v3, v4}, Lbjl;->F(FFF[F)I

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    sub-float/2addr v3, v10

    .line 112
    add-float/2addr v3, v3

    .line 113
    sub-float/2addr v10, v7

    .line 114
    add-float/2addr v10, v10

    .line 115
    neg-float v7, v10

    .line 116
    sub-float/2addr v3, v10

    .line 117
    div-float/2addr v7, v3

    .line 118
    invoke-static {v7, v4, v2}, Lbjl;->E(F[FI)I

    .line 119
    .line 120
    .line 121
    move-result v3

    .line 122
    add-int/2addr v2, v3

    .line 123
    goto :goto_1

    .line 124
    :cond_3
    move/from16 v23, v7

    .line 125
    .line 126
    aget v2, v5, v11

    .line 127
    .line 128
    aget v3, v5, v13

    .line 129
    .line 130
    sub-float v3, v2, v3

    .line 131
    .line 132
    aget v7, v5, v9

    .line 133
    .line 134
    sub-float/2addr v7, v2

    .line 135
    add-float/2addr v7, v7

    .line 136
    add-float/2addr v3, v3

    .line 137
    neg-float v2, v3

    .line 138
    sub-float/2addr v7, v3

    .line 139
    div-float/2addr v2, v7

    .line 140
    invoke-static {v2, v4, v13}, Lbjl;->E(F[FI)I

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    :goto_1
    aget v3, v5, v13

    .line 145
    .line 146
    invoke-static {v14}, Lbjl;->D(Lbcb;)F

    .line 147
    .line 148
    .line 149
    move-result v7

    .line 150
    invoke-static {v3, v7}, Ljava/lang/Math;->min(FF)F

    .line 151
    .line 152
    .line 153
    move-result v3

    .line 154
    aget v7, v5, v13

    .line 155
    .line 156
    invoke-static {v14}, Lbjl;->D(Lbcb;)F

    .line 157
    .line 158
    .line 159
    move-result v10

    .line 160
    invoke-static {v7, v10}, Ljava/lang/Math;->max(FF)F

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    move v10, v13

    .line 165
    :goto_2
    if-ge v10, v2, :cond_7

    .line 166
    .line 167
    aget v16, v4, v10

    .line 168
    .line 169
    if-eq v8, v12, :cond_6

    .line 170
    .line 171
    if-eq v8, v11, :cond_5

    .line 172
    .line 173
    if-eq v8, v9, :cond_4

    .line 174
    .line 175
    const/high16 v9, 0x7fc00000    # Float.NaN

    .line 176
    .line 177
    goto :goto_4

    .line 178
    :cond_4
    aget v17, v5, v13

    .line 179
    .line 180
    aget v18, v5, v11

    .line 181
    .line 182
    aget v19, v5, v9

    .line 183
    .line 184
    aget v26, v5, v23

    .line 185
    .line 186
    sub-float v27, v18, v19

    .line 187
    .line 188
    mul-float v27, v27, v21

    .line 189
    .line 190
    add-float v26, v26, v27

    .line 191
    .line 192
    sub-float v26, v26, v17

    .line 193
    .line 194
    add-float v27, v18, v18

    .line 195
    .line 196
    sub-float v19, v19, v27

    .line 197
    .line 198
    add-float v19, v19, v17

    .line 199
    .line 200
    sub-float v18, v18, v17

    .line 201
    .line 202
    mul-float v26, v26, v16

    .line 203
    .line 204
    mul-float v19, v19, v21

    .line 205
    .line 206
    add-float v26, v26, v19

    .line 207
    .line 208
    mul-float v26, v26, v16

    .line 209
    .line 210
    mul-float v18, v18, v21

    .line 211
    .line 212
    add-float v26, v26, v18

    .line 213
    .line 214
    mul-float v26, v26, v16

    .line 215
    .line 216
    add-float v26, v26, v17

    .line 217
    .line 218
    goto :goto_3

    .line 219
    :cond_5
    aget v17, v5, v13

    .line 220
    .line 221
    aget v18, v5, v11

    .line 222
    .line 223
    aget v19, v5, v9

    .line 224
    .line 225
    sub-float v26, v18, v17

    .line 226
    .line 227
    add-float v18, v18, v18

    .line 228
    .line 229
    sub-float v19, v19, v18

    .line 230
    .line 231
    add-float v19, v19, v17

    .line 232
    .line 233
    mul-float v19, v19, v16

    .line 234
    .line 235
    add-float v26, v26, v26

    .line 236
    .line 237
    add-float v19, v19, v26

    .line 238
    .line 239
    mul-float v19, v19, v16

    .line 240
    .line 241
    add-float v26, v19, v17

    .line 242
    .line 243
    goto :goto_3

    .line 244
    :cond_6
    aget v17, v5, v13

    .line 245
    .line 246
    aget v18, v5, v11

    .line 247
    .line 248
    sub-float v18, v18, v17

    .line 249
    .line 250
    mul-float v18, v18, v16

    .line 251
    .line 252
    add-float v26, v18, v17

    .line 253
    .line 254
    :goto_3
    move/from16 v9, v26

    .line 255
    .line 256
    :goto_4
    invoke-static {v3, v9}, Ljava/lang/Math;->min(FF)F

    .line 257
    .line 258
    .line 259
    move-result v3

    .line 260
    invoke-static {v7, v9}, Ljava/lang/Math;->max(FF)F

    .line 261
    .line 262
    .line 263
    move-result v7

    .line 264
    add-int/lit8 v10, v10, 0x1

    .line 265
    .line 266
    const/4 v9, 0x4

    .line 267
    goto :goto_2

    .line 268
    :cond_7
    invoke-static {v3, v7}, Lazs;->a(FF)J

    .line 269
    .line 270
    .line 271
    move-result-wide v2

    .line 272
    const/16 v5, 0x20

    .line 273
    .line 274
    shr-long v7, v2, v5

    .line 275
    .line 276
    const-wide v9, 0xffffffffL

    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    and-long/2addr v2, v9

    .line 282
    long-to-int v2, v2

    .line 283
    long-to-int v3, v7

    .line 284
    invoke-static {v3}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 285
    .line 286
    .line 287
    move-result v16

    .line 288
    invoke-static {v2}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 289
    .line 290
    .line 291
    move-result v17

    .line 292
    move-object/from16 v18, v14

    .line 293
    .line 294
    new-instance v14, Lbbz;

    .line 295
    .line 296
    const/16 v19, 0x0

    .line 297
    .line 298
    invoke-direct/range {v14 .. v19}, Lbbz;-><init>(Legp;FFLjava/lang/Object;I)V

    .line 299
    .line 300
    .line 301
    iget-object v2, v15, Legp;->d:Ljava/lang/Object;

    .line 302
    .line 303
    iget-object v3, v15, Legp;->c:Ljava/lang/Object;

    .line 304
    .line 305
    move-object v5, v3

    .line 306
    :goto_5
    if-eq v2, v3, :cond_9

    .line 307
    .line 308
    iget v5, v14, Lbby;->a:F

    .line 309
    .line 310
    move-object v7, v2

    .line 311
    check-cast v7, Lbby;

    .line 312
    .line 313
    iget v7, v7, Lbby;->a:F

    .line 314
    .line 315
    cmpg-float v5, v5, v7

    .line 316
    .line 317
    if-gtz v5, :cond_8

    .line 318
    .line 319
    move-object v5, v2

    .line 320
    check-cast v5, Lbbz;

    .line 321
    .line 322
    iget-object v5, v5, Lbbz;->g:Lbbz;

    .line 323
    .line 324
    goto :goto_6

    .line 325
    :cond_8
    move-object v5, v2

    .line 326
    check-cast v5, Lbbz;

    .line 327
    .line 328
    iget-object v5, v5, Lbbz;->h:Lbbz;

    .line 329
    .line 330
    :goto_6
    move-object/from16 v28, v5

    .line 331
    .line 332
    move-object v5, v2

    .line 333
    move-object/from16 v2, v28

    .line 334
    .line 335
    goto :goto_5

    .line 336
    :cond_9
    move-object v2, v5

    .line 337
    check-cast v2, Lbbz;

    .line 338
    .line 339
    iput-object v2, v14, Lbbz;->i:Lbbz;

    .line 340
    .line 341
    if-ne v5, v3, :cond_a

    .line 342
    .line 343
    iput-object v14, v15, Legp;->d:Ljava/lang/Object;

    .line 344
    .line 345
    goto :goto_7

    .line 346
    :cond_a
    iget v3, v14, Lbby;->a:F

    .line 347
    .line 348
    check-cast v5, Lbby;

    .line 349
    .line 350
    iget v5, v5, Lbby;->a:F

    .line 351
    .line 352
    cmpg-float v3, v3, v5

    .line 353
    .line 354
    if-gtz v3, :cond_b

    .line 355
    .line 356
    iput-object v14, v2, Lbbz;->g:Lbbz;

    .line 357
    .line 358
    goto :goto_7

    .line 359
    :cond_b
    iput-object v14, v2, Lbbz;->h:Lbbz;

    .line 360
    .line 361
    :goto_7
    invoke-virtual {v15, v14}, Legp;->h(Lbbz;)V

    .line 362
    .line 363
    .line 364
    :goto_8
    iget-object v2, v15, Legp;->d:Ljava/lang/Object;

    .line 365
    .line 366
    if-eq v14, v2, :cond_11

    .line 367
    .line 368
    iget-object v3, v14, Lbbz;->i:Lbbz;

    .line 369
    .line 370
    iget v5, v3, Lbbz;->d:I

    .line 371
    .line 372
    if-nez v5, :cond_11

    .line 373
    .line 374
    iget-object v2, v3, Lbbz;->i:Lbbz;

    .line 375
    .line 376
    iget-object v5, v2, Lbbz;->g:Lbbz;

    .line 377
    .line 378
    if-ne v3, v5, :cond_e

    .line 379
    .line 380
    iget-object v5, v2, Lbbz;->h:Lbbz;

    .line 381
    .line 382
    iget v7, v5, Lbbz;->d:I

    .line 383
    .line 384
    if-nez v7, :cond_c

    .line 385
    .line 386
    iput v12, v5, Lbbz;->d:I

    .line 387
    .line 388
    iput v12, v3, Lbbz;->d:I

    .line 389
    .line 390
    iput v13, v2, Lbbz;->d:I

    .line 391
    .line 392
    goto :goto_9

    .line 393
    :cond_c
    iget-object v5, v3, Lbbz;->h:Lbbz;

    .line 394
    .line 395
    if-ne v14, v5, :cond_d

    .line 396
    .line 397
    invoke-virtual {v15, v3}, Legp;->f(Lbbz;)V

    .line 398
    .line 399
    .line 400
    move-object v14, v3

    .line 401
    :cond_d
    iget-object v3, v14, Lbbz;->i:Lbbz;

    .line 402
    .line 403
    iput v12, v3, Lbbz;->d:I

    .line 404
    .line 405
    iput v13, v2, Lbbz;->d:I

    .line 406
    .line 407
    invoke-virtual {v15, v2}, Legp;->g(Lbbz;)V

    .line 408
    .line 409
    .line 410
    goto :goto_a

    .line 411
    :cond_e
    iget v7, v5, Lbbz;->d:I

    .line 412
    .line 413
    if-nez v7, :cond_f

    .line 414
    .line 415
    iput v12, v5, Lbbz;->d:I

    .line 416
    .line 417
    iput v12, v3, Lbbz;->d:I

    .line 418
    .line 419
    iput v13, v2, Lbbz;->d:I

    .line 420
    .line 421
    :goto_9
    move-object v14, v2

    .line 422
    goto :goto_a

    .line 423
    :cond_f
    iget-object v5, v3, Lbbz;->g:Lbbz;

    .line 424
    .line 425
    if-ne v14, v5, :cond_10

    .line 426
    .line 427
    invoke-virtual {v15, v3}, Legp;->g(Lbbz;)V

    .line 428
    .line 429
    .line 430
    move-object v14, v3

    .line 431
    :cond_10
    iget-object v3, v14, Lbbz;->i:Lbbz;

    .line 432
    .line 433
    iput v12, v3, Lbbz;->d:I

    .line 434
    .line 435
    iput v13, v2, Lbbz;->d:I

    .line 436
    .line 437
    invoke-virtual {v15, v2}, Legp;->f(Lbbz;)V

    .line 438
    .line 439
    .line 440
    :goto_a
    goto :goto_8

    .line 441
    :cond_11
    check-cast v2, Lbbz;

    .line 442
    .line 443
    iput v12, v2, Lbbz;->d:I

    .line 444
    .line 445
    goto :goto_b

    .line 446
    :cond_12
    move/from16 v22, v5

    .line 447
    .line 448
    move/from16 v23, v7

    .line 449
    .line 450
    :goto_b
    move/from16 v5, v22

    .line 451
    .line 452
    move/from16 v7, v23

    .line 453
    .line 454
    const/4 v2, 0x0

    .line 455
    const/4 v9, 0x4

    .line 456
    goto/16 :goto_0

    .line 457
    .line 458
    :cond_13
    move/from16 v22, v5

    .line 459
    .line 460
    move/from16 v23, v7

    .line 461
    .line 462
    const/high16 v21, 0x40400000    # 3.0f

    .line 463
    .line 464
    invoke-virtual {v15, v2}, Legp;->i(F)Z

    .line 465
    .line 466
    .line 467
    move-result v3

    .line 468
    if-eqz v3, :cond_14

    .line 469
    .line 470
    const/high16 v2, 0x3f800000    # 1.0f

    .line 471
    .line 472
    invoke-virtual {v15, v2}, Legp;->i(F)Z

    .line 473
    .line 474
    .line 475
    move-result v3

    .line 476
    if-nez v3, :cond_15

    .line 477
    .line 478
    :cond_14
    const-string v2, "The easing path must start at 0.0f and end at 1.0f."

    .line 479
    .line 480
    invoke-static {v2}, Lbbc;->b(Ljava/lang/String;)V

    .line 481
    .line 482
    .line 483
    :cond_15
    iput-object v15, v0, Lbbb;->a:Legp;

    .line 484
    .line 485
    move-object v4, v15

    .line 486
    goto :goto_c

    .line 487
    :cond_16
    move/from16 v22, v5

    .line 488
    .line 489
    move/from16 v20, v6

    .line 490
    .line 491
    move/from16 v23, v7

    .line 492
    .line 493
    const/high16 v21, 0x40400000    # 3.0f

    .line 494
    .line 495
    :goto_c
    if-nez v4, :cond_17

    .line 496
    .line 497
    const-string v0, "intervals"

    .line 498
    .line 499
    invoke-static {v0}, Lacyo;->j(Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    const/4 v4, 0x0

    .line 503
    :cond_17
    invoke-virtual {v4, v1, v1}, Legp;->e(FF)Lbby;

    .line 504
    .line 505
    .line 506
    move-result-object v0

    .line 507
    iget-object v0, v0, Lbby;->c:Ljava/lang/Object;

    .line 508
    .line 509
    if-eqz v0, :cond_2d

    .line 510
    .line 511
    check-cast v0, Lbcb;

    .line 512
    .line 513
    iget v2, v0, Lbcb;->b:I

    .line 514
    .line 515
    add-int/lit8 v2, v2, -0x1

    .line 516
    .line 517
    iget-object v0, v0, Lbcb;->a:[F

    .line 518
    .line 519
    const/4 v3, 0x3

    .line 520
    if-eqz v2, :cond_25

    .line 521
    .line 522
    const v4, 0x358cedba    # 1.05E-6f

    .line 523
    .line 524
    .line 525
    if-eq v2, v12, :cond_21

    .line 526
    .line 527
    if-eq v2, v11, :cond_18

    .line 528
    .line 529
    if-eq v2, v3, :cond_25

    .line 530
    .line 531
    const/4 v5, 0x4

    .line 532
    if-ne v2, v5, :cond_25

    .line 533
    .line 534
    aget v4, v0, v13

    .line 535
    .line 536
    sub-float/2addr v4, v1

    .line 537
    aget v6, v0, v11

    .line 538
    .line 539
    sub-float/2addr v6, v1

    .line 540
    aget v7, v0, v5

    .line 541
    .line 542
    sub-float/2addr v7, v1

    .line 543
    aget v8, v0, v23

    .line 544
    .line 545
    sub-float/2addr v8, v1

    .line 546
    invoke-static {v4, v6, v7, v8}, Lbjl;->C(FFFF)F

    .line 547
    .line 548
    .line 549
    move-result v1

    .line 550
    goto/16 :goto_14

    .line 551
    .line 552
    :cond_18
    const/4 v5, 0x4

    .line 553
    aget v6, v0, v13

    .line 554
    .line 555
    sub-float/2addr v6, v1

    .line 556
    aget v7, v0, v11

    .line 557
    .line 558
    sub-float/2addr v7, v1

    .line 559
    aget v8, v0, v5

    .line 560
    .line 561
    sub-float/2addr v8, v1

    .line 562
    float-to-double v9, v7

    .line 563
    float-to-double v5, v6

    .line 564
    add-double v13, v9, v9

    .line 565
    .line 566
    sub-double v15, v5, v13

    .line 567
    .line 568
    float-to-double v7, v8

    .line 569
    add-double/2addr v15, v7

    .line 570
    const-wide/16 v17, 0x0

    .line 571
    .line 572
    cmpg-double v1, v15, v17

    .line 573
    .line 574
    if-nez v1, :cond_1b

    .line 575
    .line 576
    cmpg-double v1, v9, v7

    .line 577
    .line 578
    if-eqz v1, :cond_25

    .line 579
    .line 580
    sub-double v5, v13, v7

    .line 581
    .line 582
    add-double/2addr v7, v7

    .line 583
    sub-double/2addr v13, v7

    .line 584
    div-double/2addr v5, v13

    .line 585
    double-to-float v1, v5

    .line 586
    const/16 v25, 0x0

    .line 587
    .line 588
    cmpg-float v5, v1, v25

    .line 589
    .line 590
    if-gez v5, :cond_19

    .line 591
    .line 592
    const/16 v25, 0x0

    .line 593
    .line 594
    goto :goto_d

    .line 595
    :cond_19
    move/from16 v25, v1

    .line 596
    .line 597
    :goto_d
    const/high16 v24, 0x3f800000    # 1.0f

    .line 598
    .line 599
    cmpl-float v5, v25, v24

    .line 600
    .line 601
    if-lez v5, :cond_1a

    .line 602
    .line 603
    const/high16 v24, 0x3f800000    # 1.0f

    .line 604
    .line 605
    goto :goto_e

    .line 606
    :cond_1a
    move/from16 v24, v25

    .line 607
    .line 608
    :goto_e
    sub-float v1, v24, v1

    .line 609
    .line 610
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 611
    .line 612
    .line 613
    move-result v1

    .line 614
    cmpl-float v1, v1, v4

    .line 615
    .line 616
    if-lez v1, :cond_24

    .line 617
    .line 618
    goto/16 :goto_13

    .line 619
    .line 620
    :cond_1b
    mul-double v13, v9, v9

    .line 621
    .line 622
    mul-double/2addr v7, v5

    .line 623
    sub-double/2addr v13, v7

    .line 624
    invoke-static {v13, v14}, Ljava/lang/Math;->sqrt(D)D

    .line 625
    .line 626
    .line 627
    move-result-wide v7

    .line 628
    neg-double v7, v7

    .line 629
    neg-double v5, v5

    .line 630
    add-double/2addr v5, v9

    .line 631
    add-double v9, v7, v5

    .line 632
    .line 633
    neg-double v9, v9

    .line 634
    div-double/2addr v9, v15

    .line 635
    double-to-float v1, v9

    .line 636
    const/16 v25, 0x0

    .line 637
    .line 638
    cmpg-float v9, v1, v25

    .line 639
    .line 640
    if-gez v9, :cond_1c

    .line 641
    .line 642
    const/4 v9, 0x0

    .line 643
    goto :goto_f

    .line 644
    :cond_1c
    move v9, v1

    .line 645
    :goto_f
    const/high16 v24, 0x3f800000    # 1.0f

    .line 646
    .line 647
    cmpl-float v10, v9, v24

    .line 648
    .line 649
    if-lez v10, :cond_1d

    .line 650
    .line 651
    const/high16 v9, 0x3f800000    # 1.0f

    .line 652
    .line 653
    :cond_1d
    sub-float v1, v9, v1

    .line 654
    .line 655
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 656
    .line 657
    .line 658
    move-result v1

    .line 659
    cmpl-float v1, v1, v4

    .line 660
    .line 661
    if-lez v1, :cond_1e

    .line 662
    .line 663
    const/high16 v1, 0x7fc00000    # Float.NaN

    .line 664
    .line 665
    goto :goto_10

    .line 666
    :cond_1e
    move v1, v9

    .line 667
    :goto_10
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 668
    .line 669
    .line 670
    move-result v9

    .line 671
    if-eqz v9, :cond_26

    .line 672
    .line 673
    sub-double/2addr v7, v5

    .line 674
    div-double/2addr v7, v15

    .line 675
    double-to-float v1, v7

    .line 676
    const/16 v25, 0x0

    .line 677
    .line 678
    cmpg-float v5, v1, v25

    .line 679
    .line 680
    if-gez v5, :cond_1f

    .line 681
    .line 682
    const/16 v25, 0x0

    .line 683
    .line 684
    goto :goto_11

    .line 685
    :cond_1f
    move/from16 v25, v1

    .line 686
    .line 687
    :goto_11
    const/high16 v24, 0x3f800000    # 1.0f

    .line 688
    .line 689
    cmpl-float v5, v25, v24

    .line 690
    .line 691
    if-lez v5, :cond_20

    .line 692
    .line 693
    const/high16 v24, 0x3f800000    # 1.0f

    .line 694
    .line 695
    goto :goto_12

    .line 696
    :cond_20
    move/from16 v24, v25

    .line 697
    .line 698
    :goto_12
    sub-float v1, v24, v1

    .line 699
    .line 700
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 701
    .line 702
    .line 703
    move-result v1

    .line 704
    cmpl-float v1, v1, v4

    .line 705
    .line 706
    if-lez v1, :cond_24

    .line 707
    .line 708
    goto :goto_13

    .line 709
    :cond_21
    aget v5, v0, v13

    .line 710
    .line 711
    sub-float/2addr v5, v1

    .line 712
    aget v6, v0, v11

    .line 713
    .line 714
    sub-float/2addr v6, v1

    .line 715
    neg-float v1, v5

    .line 716
    sub-float/2addr v6, v5

    .line 717
    div-float/2addr v1, v6

    .line 718
    const/16 v25, 0x0

    .line 719
    .line 720
    cmpg-float v5, v1, v25

    .line 721
    .line 722
    if-ltz v5, :cond_22

    .line 723
    .line 724
    move/from16 v25, v1

    .line 725
    .line 726
    :cond_22
    const/high16 v24, 0x3f800000    # 1.0f

    .line 727
    .line 728
    cmpl-float v5, v25, v24

    .line 729
    .line 730
    if-gtz v5, :cond_23

    .line 731
    .line 732
    move/from16 v24, v25

    .line 733
    .line 734
    :cond_23
    sub-float v1, v24, v1

    .line 735
    .line 736
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 737
    .line 738
    .line 739
    move-result v1

    .line 740
    cmpl-float v1, v1, v4

    .line 741
    .line 742
    if-gtz v1, :cond_25

    .line 743
    .line 744
    :cond_24
    move/from16 v1, v24

    .line 745
    .line 746
    goto :goto_14

    .line 747
    :cond_25
    :goto_13
    const/high16 v1, 0x7fc00000    # Float.NaN

    .line 748
    .line 749
    :cond_26
    :goto_14
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 750
    .line 751
    .line 752
    move-result v4

    .line 753
    if-eqz v4, :cond_27

    .line 754
    .line 755
    const-string v4, "The easing path is invalid. Make sure it does not contain NaN/Infinity values."

    .line 756
    .line 757
    invoke-static {v4}, Lbbc;->c(Ljava/lang/String;)V

    .line 758
    .line 759
    .line 760
    :cond_27
    if-eqz v2, :cond_2b

    .line 761
    .line 762
    if-eq v2, v12, :cond_2a

    .line 763
    .line 764
    if-eq v2, v11, :cond_29

    .line 765
    .line 766
    const/4 v5, 0x4

    .line 767
    if-eq v2, v5, :cond_28

    .line 768
    .line 769
    const/high16 v2, 0x7fc00000    # Float.NaN

    .line 770
    .line 771
    goto :goto_16

    .line 772
    :cond_28
    aget v2, v0, v12

    .line 773
    .line 774
    aget v3, v0, v3

    .line 775
    .line 776
    aget v4, v0, v20

    .line 777
    .line 778
    aget v0, v0, v22

    .line 779
    .line 780
    sub-float v5, v3, v4

    .line 781
    .line 782
    mul-float v5, v5, v21

    .line 783
    .line 784
    add-float/2addr v0, v5

    .line 785
    sub-float/2addr v0, v2

    .line 786
    add-float v5, v3, v3

    .line 787
    .line 788
    sub-float/2addr v4, v5

    .line 789
    add-float/2addr v4, v2

    .line 790
    sub-float/2addr v3, v2

    .line 791
    mul-float/2addr v0, v1

    .line 792
    mul-float v4, v4, v21

    .line 793
    .line 794
    add-float/2addr v0, v4

    .line 795
    mul-float/2addr v0, v1

    .line 796
    mul-float v3, v3, v21

    .line 797
    .line 798
    add-float/2addr v0, v3

    .line 799
    goto :goto_15

    .line 800
    :cond_29
    aget v2, v0, v12

    .line 801
    .line 802
    aget v3, v0, v3

    .line 803
    .line 804
    aget v0, v0, v20

    .line 805
    .line 806
    sub-float v4, v3, v2

    .line 807
    .line 808
    add-float/2addr v3, v3

    .line 809
    sub-float/2addr v0, v3

    .line 810
    add-float/2addr v0, v2

    .line 811
    mul-float/2addr v0, v1

    .line 812
    add-float/2addr v4, v4

    .line 813
    add-float/2addr v0, v4

    .line 814
    goto :goto_15

    .line 815
    :cond_2a
    aget v2, v0, v12

    .line 816
    .line 817
    aget v0, v0, v3

    .line 818
    .line 819
    sub-float/2addr v0, v2

    .line 820
    :goto_15
    mul-float/2addr v0, v1

    .line 821
    add-float/2addr v2, v0

    .line 822
    goto :goto_16

    .line 823
    :cond_2b
    aget v2, v0, v12

    .line 824
    .line 825
    :cond_2c
    :goto_16
    return v2

    .line 826
    :cond_2d
    const-string v0, "The easing path is invalid. Make sure it is continuous on the x axis."

    .line 827
    .line 828
    invoke-static {v0}, Lbbc;->a(Ljava/lang/String;)Ljava/lang/Void;

    .line 829
    .line 830
    .line 831
    new-instance v0, Lactg;

    .line 832
    .line 833
    invoke-direct {v0}, Lactg;-><init>()V

    .line 834
    .line 835
    .line 836
    throw v0
.end method
