.class public final synthetic Lwme;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field public final synthetic a:Lwmh;

.field public final synthetic b:Lwke;

.field public final synthetic c:Lbax;

.field public final synthetic d:Landroid/animation/ValueAnimator;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lwmh;Lwke;Lbax;Landroid/animation/ValueAnimator;Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwme;->a:Lwmh;

    .line 5
    .line 6
    iput-object p2, p0, Lwme;->b:Lwke;

    .line 7
    .line 8
    iput-object p3, p0, Lwme;->c:Lbax;

    .line 9
    .line 10
    iput-object p4, p0, Lwme;->d:Landroid/animation/ValueAnimator;

    .line 11
    .line 12
    iput-object p5, p0, Lwme;->e:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "it"

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    invoke-static {v2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lwme;->b:Lwke;

    .line 11
    .line 12
    iget-object v2, v1, Lwke;->c:Lbax;

    .line 13
    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    iget-object v2, v0, Lwme;->c:Lbax;

    .line 17
    .line 18
    :cond_0
    iget-object v3, v0, Lwme;->d:Landroid/animation/ValueAnimator;

    .line 19
    .line 20
    invoke-virtual {v3}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    invoke-interface {v2, v3}, Lbax;->a(F)F

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    iget-object v3, v1, Lwke;->a:Lwma;

    .line 29
    .line 30
    iget-object v1, v1, Lwke;->b:Ljava/lang/Object;

    .line 31
    .line 32
    const-string v4, "null cannot be cast to non-null type kotlin.Any"

    .line 33
    .line 34
    invoke-static {v1, v4}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    const-string v4, "uniform"

    .line 38
    .line 39
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    const-string v4, "end"

    .line 43
    .line 44
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    if-eqz v3, :cond_26

    .line 48
    .line 49
    iget-object v4, v0, Lwme;->e:Ljava/lang/Object;

    .line 50
    .line 51
    instance-of v5, v3, Lwlp;

    .line 52
    .line 53
    const/high16 v6, 0x3f800000    # 1.0f

    .line 54
    .line 55
    if-eqz v5, :cond_1

    .line 56
    .line 57
    sub-float/2addr v6, v2

    .line 58
    check-cast v4, Ljava/lang/Float;

    .line 59
    .line 60
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    check-cast v1, Ljava/lang/Float;

    .line 65
    .line 66
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    mul-float/2addr v6, v4

    .line 71
    mul-float/2addr v2, v1

    .line 72
    add-float/2addr v6, v2

    .line 73
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    goto/16 :goto_11

    .line 78
    .line 79
    :cond_1
    instance-of v5, v3, Lwlt;

    .line 80
    .line 81
    const/16 v7, 0x20

    .line 82
    .line 83
    if-eqz v5, :cond_2

    .line 84
    .line 85
    sub-float/2addr v6, v2

    .line 86
    check-cast v4, Lbbt;

    .line 87
    .line 88
    iget-wide v4, v4, Lbbt;->a:J

    .line 89
    .line 90
    check-cast v1, Lbbt;

    .line 91
    .line 92
    iget-wide v8, v1, Lbbt;->a:J

    .line 93
    .line 94
    shr-long v10, v8, v7

    .line 95
    .line 96
    shr-long v12, v4, v7

    .line 97
    .line 98
    long-to-int v1, v12

    .line 99
    invoke-static {v1}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    mul-float/2addr v1, v6

    .line 104
    long-to-int v10, v10

    .line 105
    invoke-static {v10}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 106
    .line 107
    .line 108
    move-result v10

    .line 109
    mul-float/2addr v10, v2

    .line 110
    const-wide v11, 0xffffffffL

    .line 111
    .line 112
    .line 113
    .line 114
    .line 115
    and-long/2addr v8, v11

    .line 116
    and-long/2addr v4, v11

    .line 117
    long-to-int v4, v4

    .line 118
    invoke-static {v4}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 119
    .line 120
    .line 121
    move-result v4

    .line 122
    mul-float/2addr v6, v4

    .line 123
    long-to-int v4, v8

    .line 124
    invoke-static {v4}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    mul-float/2addr v2, v4

    .line 129
    add-float/2addr v1, v10

    .line 130
    invoke-static {v1}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    int-to-long v4, v1

    .line 135
    add-float/2addr v6, v2

    .line 136
    invoke-static {v6}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    int-to-long v1, v1

    .line 141
    new-instance v6, Lbbt;

    .line 142
    .line 143
    shl-long/2addr v4, v7

    .line 144
    and-long/2addr v1, v11

    .line 145
    or-long/2addr v4, v1

    .line 146
    invoke-direct {v6, v4, v5}, Lbbt;-><init>(J)V

    .line 147
    .line 148
    .line 149
    goto/16 :goto_10

    .line 150
    .line 151
    :cond_2
    instance-of v5, v3, Lwlk;

    .line 152
    .line 153
    const/4 v8, 0x0

    .line 154
    if-eqz v5, :cond_21

    .line 155
    .line 156
    invoke-static {v4}, Lswn;->i(Ljava/lang/Object;)I

    .line 157
    .line 158
    .line 159
    move-result v5

    .line 160
    const/4 v9, 0x1

    .line 161
    if-eqz v5, :cond_4

    .line 162
    .line 163
    if-ne v5, v9, :cond_3

    .line 164
    .line 165
    check-cast v4, Ljava/lang/Number;

    .line 166
    .line 167
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 168
    .line 169
    .line 170
    move-result v4

    .line 171
    invoke-static {v4}, Lbjl;->A(I)J

    .line 172
    .line 173
    .line 174
    move-result-wide v4

    .line 175
    goto :goto_0

    .line 176
    :cond_3
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 181
    .line 182
    sget v2, Lacyy;->a:I

    .line 183
    .line 184
    new-instance v2, Lacyj;

    .line 185
    .line 186
    invoke-direct {v2, v0}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 187
    .line 188
    .line 189
    invoke-interface {v2}, Laczr;->c()Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    const-string v2, "Unsupported start color type: "

    .line 198
    .line 199
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    throw v1

    .line 207
    :cond_4
    check-cast v4, Lbbv;

    .line 208
    .line 209
    iget-wide v4, v4, Lbbv;->a:J

    .line 210
    .line 211
    :goto_0
    invoke-static {v1}, Lswn;->i(Ljava/lang/Object;)I

    .line 212
    .line 213
    .line 214
    move-result v10

    .line 215
    if-eqz v10, :cond_6

    .line 216
    .line 217
    if-ne v10, v9, :cond_5

    .line 218
    .line 219
    check-cast v1, Ljava/lang/Number;

    .line 220
    .line 221
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 222
    .line 223
    .line 224
    move-result v1

    .line 225
    invoke-static {v1}, Lbjl;->A(I)J

    .line 226
    .line 227
    .line 228
    move-result-wide v10

    .line 229
    goto :goto_1

    .line 230
    :cond_5
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 231
    .line 232
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    sget v2, Lacyy;->a:I

    .line 237
    .line 238
    new-instance v2, Lacyj;

    .line 239
    .line 240
    invoke-direct {v2, v1}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 241
    .line 242
    .line 243
    invoke-interface {v2}, Laczr;->c()Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object v1

    .line 247
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v1

    .line 251
    const-string v2, "Unsupported end color type: "

    .line 252
    .line 253
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    throw v0

    .line 261
    :cond_6
    check-cast v1, Lbbv;

    .line 262
    .line 263
    iget-wide v10, v1, Lbbv;->a:J

    .line 264
    .line 265
    :goto_1
    invoke-static {v4, v5}, Lbbv;->a(J)F

    .line 266
    .line 267
    .line 268
    move-result v1

    .line 269
    const/4 v12, 0x0

    .line 270
    cmpg-float v13, v1, v12

    .line 271
    .line 272
    invoke-static {v10, v11}, Lbbv;->a(J)F

    .line 273
    .line 274
    .line 275
    move-result v14

    .line 276
    if-nez v13, :cond_7

    .line 277
    .line 278
    cmpg-float v15, v14, v12

    .line 279
    .line 280
    if-nez v15, :cond_7

    .line 281
    .line 282
    invoke-static {v8}, Lbjl;->A(I)J

    .line 283
    .line 284
    .line 285
    move-result-wide v1

    .line 286
    goto/16 :goto_e

    .line 287
    .line 288
    :cond_7
    if-nez v13, :cond_8

    .line 289
    .line 290
    mul-float/2addr v14, v2

    .line 291
    invoke-static {v10, v11, v14}, Lbbv;->f(JF)J

    .line 292
    .line 293
    .line 294
    move-result-wide v1

    .line 295
    goto/16 :goto_e

    .line 296
    .line 297
    :cond_8
    cmpg-float v13, v14, v12

    .line 298
    .line 299
    if-nez v13, :cond_9

    .line 300
    .line 301
    sub-float/2addr v6, v2

    .line 302
    mul-float/2addr v1, v6

    .line 303
    invoke-static {v4, v5, v1}, Lbbv;->f(JF)J

    .line 304
    .line 305
    .line 306
    move-result-wide v1

    .line 307
    goto/16 :goto_e

    .line 308
    .line 309
    :cond_9
    sget-object v1, Lbcj;->a:[F

    .line 310
    .line 311
    sget-object v1, Lbcj;->f:Lbch;

    .line 312
    .line 313
    invoke-static {v4, v5, v1}, Lbbv;->e(JLbch;)J

    .line 314
    .line 315
    .line 316
    move-result-wide v4

    .line 317
    invoke-static {v10, v11, v1}, Lbbv;->e(JLbch;)J

    .line 318
    .line 319
    .line 320
    move-result-wide v13

    .line 321
    invoke-static {v4, v5}, Lbbv;->a(J)F

    .line 322
    .line 323
    .line 324
    move-result v15

    .line 325
    invoke-static {v4, v5}, Lbbv;->d(J)F

    .line 326
    .line 327
    .line 328
    move-result v16

    .line 329
    invoke-static {v4, v5}, Lbbv;->c(J)F

    .line 330
    .line 331
    .line 332
    move-result v17

    .line 333
    invoke-static {v4, v5}, Lbbv;->b(J)F

    .line 334
    .line 335
    .line 336
    move-result v4

    .line 337
    invoke-static {v13, v14}, Lbbv;->a(J)F

    .line 338
    .line 339
    .line 340
    move-result v5

    .line 341
    invoke-static {v13, v14}, Lbbv;->d(J)F

    .line 342
    .line 343
    .line 344
    move-result v18

    .line 345
    invoke-static {v13, v14}, Lbbv;->c(J)F

    .line 346
    .line 347
    .line 348
    move-result v19

    .line 349
    invoke-static {v13, v14}, Lbbv;->b(J)F

    .line 350
    .line 351
    .line 352
    move-result v13

    .line 353
    cmpg-float v14, v2, v12

    .line 354
    .line 355
    if-gez v14, :cond_a

    .line 356
    .line 357
    move v2, v12

    .line 358
    :cond_a
    cmpl-float v14, v2, v6

    .line 359
    .line 360
    if-lez v14, :cond_b

    .line 361
    .line 362
    move v2, v6

    .line 363
    :cond_b
    sub-float v14, v6, v2

    .line 364
    .line 365
    mul-float v16, v16, v14

    .line 366
    .line 367
    mul-float v18, v18, v2

    .line 368
    .line 369
    mul-float v17, v17, v14

    .line 370
    .line 371
    mul-float v19, v19, v2

    .line 372
    .line 373
    mul-float/2addr v4, v14

    .line 374
    mul-float/2addr v13, v2

    .line 375
    add-float v16, v16, v18

    .line 376
    .line 377
    move/from16 p1, v7

    .line 378
    .line 379
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 380
    .line 381
    .line 382
    move-result v7

    .line 383
    ushr-int/lit8 v16, v7, 0x1f

    .line 384
    .line 385
    ushr-int/lit8 v8, v7, 0x17

    .line 386
    .line 387
    move/from16 v20, v9

    .line 388
    .line 389
    shr-int/lit8 v9, v7, 0xd

    .line 390
    .line 391
    const v21, 0x7fffff

    .line 392
    .line 393
    .line 394
    and-int v22, v7, v21

    .line 395
    .line 396
    const/16 v12, 0xff

    .line 397
    .line 398
    and-int/2addr v8, v12

    .line 399
    shl-int/lit8 v16, v16, 0xf

    .line 400
    .line 401
    const/high16 v23, 0x800000

    .line 402
    .line 403
    const/16 v25, 0x200

    .line 404
    .line 405
    const/16 v26, 0x31

    .line 406
    .line 407
    const/16 v6, 0x1f

    .line 408
    .line 409
    if-ne v8, v12, :cond_d

    .line 410
    .line 411
    if-eqz v22, :cond_c

    .line 412
    .line 413
    move/from16 v7, v25

    .line 414
    .line 415
    goto :goto_2

    .line 416
    :cond_c
    const/4 v7, 0x0

    .line 417
    :goto_2
    move v8, v6

    .line 418
    goto :goto_4

    .line 419
    :cond_d
    add-int/lit8 v8, v8, -0x70

    .line 420
    .line 421
    if-lt v8, v6, :cond_e

    .line 422
    .line 423
    move/from16 v8, v26

    .line 424
    .line 425
    const/4 v7, 0x0

    .line 426
    goto :goto_4

    .line 427
    :cond_e
    if-gtz v8, :cond_11

    .line 428
    .line 429
    const/16 v6, -0xa

    .line 430
    .line 431
    if-lt v8, v6, :cond_10

    .line 432
    .line 433
    or-int v22, v22, v23

    .line 434
    .line 435
    rsub-int/lit8 v6, v8, 0x1

    .line 436
    .line 437
    shr-int v6, v22, v6

    .line 438
    .line 439
    and-int/lit16 v7, v6, 0x1000

    .line 440
    .line 441
    if-eqz v7, :cond_f

    .line 442
    .line 443
    add-int/lit16 v6, v6, 0x2000

    .line 444
    .line 445
    :cond_f
    shr-int/lit8 v7, v6, 0xd

    .line 446
    .line 447
    goto :goto_3

    .line 448
    :cond_10
    const/4 v7, 0x0

    .line 449
    :goto_3
    const/4 v8, 0x0

    .line 450
    goto :goto_4

    .line 451
    :cond_11
    and-int/lit16 v6, v9, 0x3ff

    .line 452
    .line 453
    and-int/lit16 v7, v7, 0x1000

    .line 454
    .line 455
    if-eqz v7, :cond_12

    .line 456
    .line 457
    shl-int/lit8 v8, v8, 0xa

    .line 458
    .line 459
    or-int/2addr v8, v6

    .line 460
    add-int/lit8 v8, v8, 0x1

    .line 461
    .line 462
    or-int v8, v8, v16

    .line 463
    .line 464
    int-to-short v6, v8

    .line 465
    goto :goto_5

    .line 466
    :cond_12
    move v7, v6

    .line 467
    :goto_4
    shl-int/lit8 v8, v8, 0xa

    .line 468
    .line 469
    or-int v16, v16, v8

    .line 470
    .line 471
    or-int v6, v16, v7

    .line 472
    .line 473
    int-to-short v6, v6

    .line 474
    :goto_5
    add-float v17, v17, v19

    .line 475
    .line 476
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 477
    .line 478
    .line 479
    move-result v7

    .line 480
    ushr-int/lit8 v8, v7, 0x1f

    .line 481
    .line 482
    shl-int/lit8 v8, v8, 0xf

    .line 483
    .line 484
    ushr-int/lit8 v9, v7, 0x17

    .line 485
    .line 486
    and-int/2addr v9, v12

    .line 487
    move/from16 v16, v2

    .line 488
    .line 489
    shr-int/lit8 v2, v7, 0xd

    .line 490
    .line 491
    and-int v17, v7, v21

    .line 492
    .line 493
    if-ne v9, v12, :cond_14

    .line 494
    .line 495
    if-eqz v17, :cond_13

    .line 496
    .line 497
    move/from16 v2, v25

    .line 498
    .line 499
    goto :goto_6

    .line 500
    :cond_13
    const/4 v2, 0x0

    .line 501
    :goto_6
    const/16 v9, 0x1f

    .line 502
    .line 503
    goto :goto_8

    .line 504
    :cond_14
    add-int/lit8 v9, v9, -0x70

    .line 505
    .line 506
    const/16 v12, 0x1f

    .line 507
    .line 508
    if-lt v9, v12, :cond_15

    .line 509
    .line 510
    move/from16 v9, v26

    .line 511
    .line 512
    const/4 v2, 0x0

    .line 513
    goto :goto_8

    .line 514
    :cond_15
    if-gtz v9, :cond_18

    .line 515
    .line 516
    const/16 v12, -0xa

    .line 517
    .line 518
    if-lt v9, v12, :cond_17

    .line 519
    .line 520
    or-int v17, v17, v23

    .line 521
    .line 522
    rsub-int/lit8 v2, v9, 0x1

    .line 523
    .line 524
    shr-int v2, v17, v2

    .line 525
    .line 526
    and-int/lit16 v7, v2, 0x1000

    .line 527
    .line 528
    if-eqz v7, :cond_16

    .line 529
    .line 530
    add-int/lit16 v2, v2, 0x2000

    .line 531
    .line 532
    :cond_16
    shr-int/lit8 v2, v2, 0xd

    .line 533
    .line 534
    goto :goto_7

    .line 535
    :cond_17
    const/4 v2, 0x0

    .line 536
    :goto_7
    const/4 v9, 0x0

    .line 537
    goto :goto_8

    .line 538
    :cond_18
    and-int/lit16 v2, v2, 0x3ff

    .line 539
    .line 540
    and-int/lit16 v7, v7, 0x1000

    .line 541
    .line 542
    if-eqz v7, :cond_19

    .line 543
    .line 544
    shl-int/lit8 v9, v9, 0xa

    .line 545
    .line 546
    or-int/2addr v9, v2

    .line 547
    add-int/lit8 v9, v9, 0x1

    .line 548
    .line 549
    or-int/2addr v9, v8

    .line 550
    int-to-short v2, v9

    .line 551
    goto :goto_9

    .line 552
    :cond_19
    :goto_8
    shl-int/lit8 v9, v9, 0xa

    .line 553
    .line 554
    or-int/2addr v8, v9

    .line 555
    or-int/2addr v8, v2

    .line 556
    int-to-short v2, v8

    .line 557
    :goto_9
    add-float/2addr v4, v13

    .line 558
    invoke-static {v4}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 559
    .line 560
    .line 561
    move-result v4

    .line 562
    ushr-int/lit8 v7, v4, 0x1f

    .line 563
    .line 564
    shl-int/lit8 v7, v7, 0xf

    .line 565
    .line 566
    ushr-int/lit8 v8, v4, 0x17

    .line 567
    .line 568
    const/16 v9, 0xff

    .line 569
    .line 570
    and-int/2addr v8, v9

    .line 571
    shr-int/lit8 v12, v4, 0xd

    .line 572
    .line 573
    and-int v21, v4, v21

    .line 574
    .line 575
    if-ne v8, v9, :cond_1b

    .line 576
    .line 577
    if-eqz v21, :cond_1a

    .line 578
    .line 579
    move/from16 v8, v25

    .line 580
    .line 581
    goto :goto_a

    .line 582
    :cond_1a
    const/4 v8, 0x0

    .line 583
    :goto_a
    move/from16 v18, v8

    .line 584
    .line 585
    const/16 v8, 0x1f

    .line 586
    .line 587
    goto :goto_c

    .line 588
    :cond_1b
    add-int/lit8 v8, v8, -0x70

    .line 589
    .line 590
    const/16 v9, 0x1f

    .line 591
    .line 592
    if-lt v8, v9, :cond_1c

    .line 593
    .line 594
    move/from16 v8, v26

    .line 595
    .line 596
    goto :goto_b

    .line 597
    :cond_1c
    if-gtz v8, :cond_1f

    .line 598
    .line 599
    const/16 v9, -0xa

    .line 600
    .line 601
    if-lt v8, v9, :cond_1e

    .line 602
    .line 603
    or-int v21, v21, v23

    .line 604
    .line 605
    rsub-int/lit8 v4, v8, 0x1

    .line 606
    .line 607
    shr-int v4, v21, v4

    .line 608
    .line 609
    and-int/lit16 v8, v4, 0x1000

    .line 610
    .line 611
    if-eqz v8, :cond_1d

    .line 612
    .line 613
    add-int/lit16 v4, v4, 0x2000

    .line 614
    .line 615
    :cond_1d
    shr-int/lit8 v4, v4, 0xd

    .line 616
    .line 617
    move/from16 v18, v4

    .line 618
    .line 619
    const/4 v8, 0x0

    .line 620
    goto :goto_c

    .line 621
    :cond_1e
    const/4 v8, 0x0

    .line 622
    :goto_b
    const/16 v18, 0x0

    .line 623
    .line 624
    goto :goto_c

    .line 625
    :cond_1f
    and-int/lit16 v9, v12, 0x3ff

    .line 626
    .line 627
    and-int/lit16 v4, v4, 0x1000

    .line 628
    .line 629
    if-eqz v4, :cond_20

    .line 630
    .line 631
    shl-int/lit8 v8, v8, 0xa

    .line 632
    .line 633
    or-int/2addr v8, v9

    .line 634
    add-int/lit8 v8, v8, 0x1

    .line 635
    .line 636
    or-int/2addr v8, v7

    .line 637
    int-to-short v4, v8

    .line 638
    goto :goto_d

    .line 639
    :cond_20
    move/from16 v18, v9

    .line 640
    .line 641
    :goto_c
    shl-int/lit8 v8, v8, 0xa

    .line 642
    .line 643
    or-int/2addr v7, v8

    .line 644
    or-int v7, v7, v18

    .line 645
    .line 646
    int-to-short v4, v7

    .line 647
    :goto_d
    mul-float/2addr v14, v15

    .line 648
    mul-float v5, v5, v16

    .line 649
    .line 650
    add-float/2addr v14, v5

    .line 651
    const/high16 v5, 0x3f800000    # 1.0f

    .line 652
    .line 653
    invoke-static {v14, v5}, Ljava/lang/Math;->min(FF)F

    .line 654
    .line 655
    .line 656
    move-result v5

    .line 657
    const/4 v7, 0x0

    .line 658
    invoke-static {v7, v5}, Ljava/lang/Math;->max(FF)F

    .line 659
    .line 660
    .line 661
    move-result v5

    .line 662
    const v7, 0x447fc000    # 1023.0f

    .line 663
    .line 664
    .line 665
    mul-float/2addr v5, v7

    .line 666
    iget v1, v1, Lbch;->c:I

    .line 667
    .line 668
    int-to-long v6, v6

    .line 669
    int-to-long v8, v2

    .line 670
    int-to-long v1, v1

    .line 671
    const-wide/16 v12, 0x3f

    .line 672
    .line 673
    and-long/2addr v10, v12

    .line 674
    sget-object v12, Lbcj;->g:[Lbch;

    .line 675
    .line 676
    long-to-int v10, v10

    .line 677
    aget-object v10, v12, v10

    .line 678
    .line 679
    const-wide/32 v11, 0xffff

    .line 680
    .line 681
    .line 682
    and-long/2addr v6, v11

    .line 683
    and-long/2addr v8, v11

    .line 684
    const/high16 v13, 0x3f000000    # 0.5f

    .line 685
    .line 686
    add-float/2addr v5, v13

    .line 687
    float-to-int v5, v5

    .line 688
    int-to-long v13, v5

    .line 689
    int-to-long v4, v4

    .line 690
    and-long/2addr v4, v11

    .line 691
    const/16 v11, 0x30

    .line 692
    .line 693
    shl-long/2addr v6, v11

    .line 694
    shl-long v8, v8, p1

    .line 695
    .line 696
    or-long/2addr v6, v8

    .line 697
    const-wide/16 v8, 0x3ff

    .line 698
    .line 699
    and-long/2addr v13, v8

    .line 700
    const/16 v8, 0x10

    .line 701
    .line 702
    shl-long/2addr v4, v8

    .line 703
    or-long/2addr v6, v4

    .line 704
    const/4 v4, 0x6

    .line 705
    shl-long/2addr v13, v4

    .line 706
    or-long/2addr v6, v13

    .line 707
    const-wide/16 v4, 0x3f

    .line 708
    .line 709
    and-long/2addr v1, v4

    .line 710
    or-long/2addr v6, v1

    .line 711
    invoke-static {v6, v7, v10}, Lbbv;->e(JLbch;)J

    .line 712
    .line 713
    .line 714
    move-result-wide v1

    .line 715
    :goto_e
    new-instance v4, Lbbv;

    .line 716
    .line 717
    invoke-direct {v4, v1, v2}, Lbbv;-><init>(J)V

    .line 718
    .line 719
    .line 720
    move-object v1, v4

    .line 721
    goto :goto_11

    .line 722
    :cond_21
    instance-of v5, v3, Lwlo;

    .line 723
    .line 724
    if-eqz v5, :cond_24

    .line 725
    .line 726
    check-cast v4, [F

    .line 727
    .line 728
    check-cast v1, [F

    .line 729
    .line 730
    const-string v5, "end"

    .line 731
    .line 732
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 733
    .line 734
    .line 735
    array-length v5, v4

    .line 736
    array-length v6, v1

    .line 737
    if-ne v5, v6, :cond_23

    .line 738
    .line 739
    new-array v6, v5, [F

    .line 740
    .line 741
    const/4 v8, 0x0

    .line 742
    :goto_f
    if-ge v8, v5, :cond_22

    .line 743
    .line 744
    const/high16 v24, 0x3f800000    # 1.0f

    .line 745
    .line 746
    sub-float v7, v24, v2

    .line 747
    .line 748
    aget v9, v4, v8

    .line 749
    .line 750
    aget v10, v1, v8

    .line 751
    .line 752
    mul-float/2addr v7, v9

    .line 753
    mul-float/2addr v10, v2

    .line 754
    add-float/2addr v7, v10

    .line 755
    aput v7, v6, v8

    .line 756
    .line 757
    add-int/lit8 v8, v8, 0x1

    .line 758
    .line 759
    goto :goto_f

    .line 760
    :cond_22
    :goto_10
    move-object v1, v6

    .line 761
    :goto_11
    iget-object v0, v0, Lwme;->a:Lwmh;

    .line 762
    .line 763
    iget-object v0, v0, Lwmh;->i:Lwmd;

    .line 764
    .line 765
    invoke-interface {v0, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    return-void

    .line 769
    :cond_23
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 770
    .line 771
    const-string v1, "FloatArray sizes must match"

    .line 772
    .line 773
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 774
    .line 775
    .line 776
    throw v0

    .line 777
    :cond_24
    instance-of v0, v3, Lwlj;

    .line 778
    .line 779
    if-nez v0, :cond_25

    .line 780
    .line 781
    instance-of v0, v3, Lwlr;

    .line 782
    .line 783
    if-nez v0, :cond_25

    .line 784
    .line 785
    instance-of v0, v3, Lwlq;

    .line 786
    .line 787
    if-nez v0, :cond_25

    .line 788
    .line 789
    instance-of v0, v3, Lwls;

    .line 790
    .line 791
    if-nez v0, :cond_25

    .line 792
    .line 793
    instance-of v0, v3, Lwlv;

    .line 794
    .line 795
    if-nez v0, :cond_25

    .line 796
    .line 797
    instance-of v0, v3, Lwlw;

    .line 798
    .line 799
    if-nez v0, :cond_25

    .line 800
    .line 801
    instance-of v0, v3, Lwlz;

    .line 802
    .line 803
    if-eqz v0, :cond_26

    .line 804
    .line 805
    :cond_25
    invoke-interface {v3}, Lwma;->a()Ljava/lang/String;

    .line 806
    .line 807
    .line 808
    move-result-object v0

    .line 809
    const-string v1, "Linear interpolation (lerp) is not supported for IntUniforms. Uniform name: "

    .line 810
    .line 811
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 812
    .line 813
    .line 814
    move-result-object v0

    .line 815
    const-string v1, "UniformInterpolators"

    .line 816
    .line 817
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 818
    .line 819
    .line 820
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 821
    .line 822
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 823
    .line 824
    .line 825
    throw v1

    .line 826
    :cond_26
    new-instance v0, Lacti;

    .line 827
    .line 828
    invoke-direct {v0}, Lacti;-><init>()V

    .line 829
    .line 830
    .line 831
    throw v0
.end method
