.class final Ldji;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lgna;

.field static final b:Lgna;

.field public static final synthetic c:I

.field private static final d:Landroid/view/animation/Interpolator;


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Landroid/view/animation/LinearInterpolator;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/view/animation/LinearInterpolator;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldji;->d:Landroid/view/animation/Interpolator;

    .line 7
    .line 8
    const-string v6, "to"

    .line 9
    .line 10
    const-string v7, "ti"

    .line 11
    .line 12
    const-string v0, "t"

    .line 13
    .line 14
    const-string v1, "s"

    .line 15
    .line 16
    const-string v2, "e"

    .line 17
    .line 18
    const-string v3, "o"

    .line 19
    .line 20
    const-string v4, "i"

    .line 21
    .line 22
    const-string v5, "h"

    .line 23
    .line 24
    filled-new-array/range {v0 .. v7}, [Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    sput-object v0, Ldji;->a:Lgna;

    .line 33
    .line 34
    const-string v0, "x"

    .line 35
    .line 36
    const-string v1, "y"

    .line 37
    .line 38
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Ldji;->b:Lgna;

    .line 47
    .line 48
    return-void
.end method

.method static a(Ldka;Ldec;FLdjx;ZZ)Ldko;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    if-eqz p4, :cond_1b

    .line 8
    .line 9
    if-eqz p5, :cond_16

    .line 10
    .line 11
    invoke-virtual {v0}, Ldka;->h()V

    .line 12
    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    const/4 v5, 0x0

    .line 16
    const/4 v7, 0x0

    .line 17
    const/4 v8, 0x0

    .line 18
    const/4 v9, 0x0

    .line 19
    const/4 v10, 0x0

    .line 20
    const/4 v11, 0x0

    .line 21
    const/4 v12, 0x0

    .line 22
    const/4 v13, 0x0

    .line 23
    const/4 v14, 0x0

    .line 24
    const/4 v15, 0x0

    .line 25
    const/16 v16, 0x0

    .line 26
    .line 27
    :goto_0
    invoke-virtual {v0}, Ldka;->n()Z

    .line 28
    .line 29
    .line 30
    move-result v17

    .line 31
    if-eqz v17, :cond_11

    .line 32
    .line 33
    sget-object v6, Ldji;->a:Lgna;

    .line 34
    .line 35
    invoke-virtual {v0, v6}, Ldka;->q(Lgna;)I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    packed-switch v6, :pswitch_data_0

    .line 40
    .line 41
    .line 42
    move/from16 v18, v7

    .line 43
    .line 44
    invoke-virtual {v0}, Ldka;->m()V

    .line 45
    .line 46
    .line 47
    goto/16 :goto_d

    .line 48
    .line 49
    :pswitch_0
    invoke-static {v0, v1}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    goto/16 :goto_e

    .line 54
    .line 55
    :pswitch_1
    invoke-static {v0, v1}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    goto/16 :goto_e

    .line 60
    .line 61
    :pswitch_2
    invoke-virtual {v0}, Ldka;->b()I

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    const/4 v6, 0x1

    .line 66
    if-ne v4, v6, :cond_0

    .line 67
    .line 68
    const/4 v7, 0x1

    .line 69
    goto/16 :goto_e

    .line 70
    .line 71
    :cond_0
    const/4 v7, 0x0

    .line 72
    goto/16 :goto_e

    .line 73
    .line 74
    :pswitch_3
    invoke-virtual {v0}, Ldka;->p()I

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    const/4 v4, 0x3

    .line 79
    if-ne v6, v4, :cond_8

    .line 80
    .line 81
    invoke-virtual {v0}, Ldka;->h()V

    .line 82
    .line 83
    .line 84
    const/4 v4, 0x0

    .line 85
    const/4 v6, 0x0

    .line 86
    const/4 v13, 0x0

    .line 87
    const/4 v14, 0x0

    .line 88
    :goto_1
    invoke-virtual {v0}, Ldka;->n()Z

    .line 89
    .line 90
    .line 91
    move-result v18

    .line 92
    if-eqz v18, :cond_7

    .line 93
    .line 94
    move/from16 v18, v7

    .line 95
    .line 96
    sget-object v7, Ldji;->b:Lgna;

    .line 97
    .line 98
    invoke-virtual {v0, v7}, Ldka;->q(Lgna;)I

    .line 99
    .line 100
    .line 101
    move-result v7

    .line 102
    if-eqz v7, :cond_4

    .line 103
    .line 104
    move-object/from16 v19, v11

    .line 105
    .line 106
    const/4 v11, 0x1

    .line 107
    if-eq v7, v11, :cond_1

    .line 108
    .line 109
    invoke-virtual {v0}, Ldka;->m()V

    .line 110
    .line 111
    .line 112
    move-object v11, v8

    .line 113
    goto :goto_2

    .line 114
    :cond_1
    invoke-virtual {v0}, Ldka;->p()I

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    const/4 v7, 0x7

    .line 119
    move-object v11, v8

    .line 120
    if-ne v6, v7, :cond_2

    .line 121
    .line 122
    invoke-virtual {v0}, Ldka;->a()D

    .line 123
    .line 124
    .line 125
    move-result-wide v7

    .line 126
    double-to-float v6, v7

    .line 127
    move v14, v6

    .line 128
    :goto_2
    move-object v7, v9

    .line 129
    goto :goto_5

    .line 130
    :cond_2
    invoke-virtual {v0}, Ldka;->g()V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v0}, Ldka;->a()D

    .line 134
    .line 135
    .line 136
    move-result-wide v6

    .line 137
    double-to-float v6, v6

    .line 138
    invoke-virtual {v0}, Ldka;->p()I

    .line 139
    .line 140
    .line 141
    move-result v7

    .line 142
    const/4 v8, 0x7

    .line 143
    if-ne v7, v8, :cond_3

    .line 144
    .line 145
    move-object v7, v9

    .line 146
    invoke-virtual {v0}, Ldka;->a()D

    .line 147
    .line 148
    .line 149
    move-result-wide v8

    .line 150
    double-to-float v8, v8

    .line 151
    move v14, v8

    .line 152
    goto :goto_3

    .line 153
    :cond_3
    move-object v7, v9

    .line 154
    move v14, v6

    .line 155
    :goto_3
    invoke-virtual {v0}, Ldka;->i()V

    .line 156
    .line 157
    .line 158
    goto :goto_5

    .line 159
    :cond_4
    move-object v7, v9

    .line 160
    move-object/from16 v19, v11

    .line 161
    .line 162
    move-object v11, v8

    .line 163
    invoke-virtual {v0}, Ldka;->p()I

    .line 164
    .line 165
    .line 166
    move-result v4

    .line 167
    const/4 v8, 0x7

    .line 168
    if-ne v4, v8, :cond_5

    .line 169
    .line 170
    invoke-virtual {v0}, Ldka;->a()D

    .line 171
    .line 172
    .line 173
    move-result-wide v8

    .line 174
    double-to-float v4, v8

    .line 175
    move v13, v4

    .line 176
    goto :goto_5

    .line 177
    :cond_5
    invoke-virtual {v0}, Ldka;->g()V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v0}, Ldka;->a()D

    .line 181
    .line 182
    .line 183
    move-result-wide v8

    .line 184
    double-to-float v4, v8

    .line 185
    invoke-virtual {v0}, Ldka;->p()I

    .line 186
    .line 187
    .line 188
    move-result v8

    .line 189
    const/4 v9, 0x7

    .line 190
    if-ne v8, v9, :cond_6

    .line 191
    .line 192
    invoke-virtual {v0}, Ldka;->a()D

    .line 193
    .line 194
    .line 195
    move-result-wide v8

    .line 196
    double-to-float v8, v8

    .line 197
    move v13, v8

    .line 198
    goto :goto_4

    .line 199
    :cond_6
    move v13, v4

    .line 200
    :goto_4
    invoke-virtual {v0}, Ldka;->i()V

    .line 201
    .line 202
    .line 203
    :goto_5
    move-object v9, v7

    .line 204
    move-object v8, v11

    .line 205
    move/from16 v7, v18

    .line 206
    .line 207
    move-object/from16 v11, v19

    .line 208
    .line 209
    goto :goto_1

    .line 210
    :cond_7
    move/from16 v18, v7

    .line 211
    .line 212
    move-object/from16 v19, v11

    .line 213
    .line 214
    move-object v11, v8

    .line 215
    new-instance v8, Landroid/graphics/PointF;

    .line 216
    .line 217
    invoke-direct {v8, v4, v6}, Landroid/graphics/PointF;-><init>(FF)V

    .line 218
    .line 219
    .line 220
    new-instance v4, Landroid/graphics/PointF;

    .line 221
    .line 222
    invoke-direct {v4, v13, v14}, Landroid/graphics/PointF;-><init>(FF)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v0}, Ldka;->j()V

    .line 226
    .line 227
    .line 228
    move-object v14, v4

    .line 229
    move-object v13, v8

    .line 230
    move-object v8, v11

    .line 231
    goto/16 :goto_b

    .line 232
    .line 233
    :cond_8
    move-object/from16 v19, v11

    .line 234
    .line 235
    invoke-static {v0, v1}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 236
    .line 237
    .line 238
    move-result-object v9

    .line 239
    goto/16 :goto_c

    .line 240
    .line 241
    :pswitch_4
    move/from16 v18, v7

    .line 242
    .line 243
    move-object v7, v9

    .line 244
    move-object/from16 v19, v11

    .line 245
    .line 246
    move-object v11, v8

    .line 247
    invoke-virtual {v0}, Ldka;->p()I

    .line 248
    .line 249
    .line 250
    move-result v4

    .line 251
    const/4 v6, 0x3

    .line 252
    if-ne v4, v6, :cond_10

    .line 253
    .line 254
    invoke-virtual {v0}, Ldka;->h()V

    .line 255
    .line 256
    .line 257
    const/4 v4, 0x0

    .line 258
    const/4 v6, 0x0

    .line 259
    const/4 v8, 0x0

    .line 260
    const/4 v9, 0x0

    .line 261
    :goto_6
    invoke-virtual {v0}, Ldka;->n()Z

    .line 262
    .line 263
    .line 264
    move-result v10

    .line 265
    if-eqz v10, :cond_f

    .line 266
    .line 267
    sget-object v10, Ldji;->b:Lgna;

    .line 268
    .line 269
    invoke-virtual {v0, v10}, Ldka;->q(Lgna;)I

    .line 270
    .line 271
    .line 272
    move-result v10

    .line 273
    if-eqz v10, :cond_c

    .line 274
    .line 275
    const/4 v12, 0x1

    .line 276
    if-eq v10, v12, :cond_9

    .line 277
    .line 278
    invoke-virtual {v0}, Ldka;->m()V

    .line 279
    .line 280
    .line 281
    move-object/from16 p5, v11

    .line 282
    .line 283
    goto :goto_9

    .line 284
    :cond_9
    invoke-virtual {v0}, Ldka;->p()I

    .line 285
    .line 286
    .line 287
    move-result v6

    .line 288
    const/4 v10, 0x7

    .line 289
    move-object/from16 p5, v11

    .line 290
    .line 291
    if-ne v6, v10, :cond_a

    .line 292
    .line 293
    invoke-virtual {v0}, Ldka;->a()D

    .line 294
    .line 295
    .line 296
    move-result-wide v10

    .line 297
    double-to-float v6, v10

    .line 298
    move v9, v6

    .line 299
    goto :goto_9

    .line 300
    :cond_a
    invoke-virtual {v0}, Ldka;->g()V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v0}, Ldka;->a()D

    .line 304
    .line 305
    .line 306
    move-result-wide v9

    .line 307
    double-to-float v6, v9

    .line 308
    invoke-virtual {v0}, Ldka;->p()I

    .line 309
    .line 310
    .line 311
    move-result v9

    .line 312
    const/4 v10, 0x7

    .line 313
    if-ne v9, v10, :cond_b

    .line 314
    .line 315
    invoke-virtual {v0}, Ldka;->a()D

    .line 316
    .line 317
    .line 318
    move-result-wide v11

    .line 319
    double-to-float v9, v11

    .line 320
    goto :goto_7

    .line 321
    :cond_b
    move v9, v6

    .line 322
    :goto_7
    invoke-virtual {v0}, Ldka;->i()V

    .line 323
    .line 324
    .line 325
    goto :goto_9

    .line 326
    :cond_c
    move-object/from16 p5, v11

    .line 327
    .line 328
    const/4 v10, 0x7

    .line 329
    invoke-virtual {v0}, Ldka;->p()I

    .line 330
    .line 331
    .line 332
    move-result v4

    .line 333
    if-ne v4, v10, :cond_d

    .line 334
    .line 335
    invoke-virtual {v0}, Ldka;->a()D

    .line 336
    .line 337
    .line 338
    move-result-wide v11

    .line 339
    double-to-float v4, v11

    .line 340
    move v8, v4

    .line 341
    goto :goto_9

    .line 342
    :cond_d
    invoke-virtual {v0}, Ldka;->g()V

    .line 343
    .line 344
    .line 345
    invoke-virtual {v0}, Ldka;->a()D

    .line 346
    .line 347
    .line 348
    move-result-wide v11

    .line 349
    double-to-float v4, v11

    .line 350
    invoke-virtual {v0}, Ldka;->p()I

    .line 351
    .line 352
    .line 353
    move-result v8

    .line 354
    if-ne v8, v10, :cond_e

    .line 355
    .line 356
    invoke-virtual {v0}, Ldka;->a()D

    .line 357
    .line 358
    .line 359
    move-result-wide v11

    .line 360
    double-to-float v8, v11

    .line 361
    goto :goto_8

    .line 362
    :cond_e
    move v8, v4

    .line 363
    :goto_8
    invoke-virtual {v0}, Ldka;->i()V

    .line 364
    .line 365
    .line 366
    :goto_9
    move-object/from16 v11, p5

    .line 367
    .line 368
    goto :goto_6

    .line 369
    :cond_f
    move-object/from16 p5, v11

    .line 370
    .line 371
    new-instance v10, Landroid/graphics/PointF;

    .line 372
    .line 373
    invoke-direct {v10, v4, v6}, Landroid/graphics/PointF;-><init>(FF)V

    .line 374
    .line 375
    .line 376
    new-instance v12, Landroid/graphics/PointF;

    .line 377
    .line 378
    invoke-direct {v12, v8, v9}, Landroid/graphics/PointF;-><init>(FF)V

    .line 379
    .line 380
    .line 381
    invoke-virtual {v0}, Ldka;->j()V

    .line 382
    .line 383
    .line 384
    move-object/from16 v8, p5

    .line 385
    .line 386
    goto :goto_a

    .line 387
    :cond_10
    invoke-static {v0, v1}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 388
    .line 389
    .line 390
    move-result-object v8

    .line 391
    :goto_a
    move-object v9, v7

    .line 392
    :goto_b
    move/from16 v7, v18

    .line 393
    .line 394
    :goto_c
    move-object/from16 v11, v19

    .line 395
    .line 396
    goto :goto_e

    .line 397
    :pswitch_5
    move/from16 v18, v7

    .line 398
    .line 399
    invoke-interface {v2, v0, v1}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 400
    .line 401
    .line 402
    move-result-object v16

    .line 403
    goto :goto_d

    .line 404
    :pswitch_6
    move/from16 v18, v7

    .line 405
    .line 406
    invoke-interface {v2, v0, v1}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v11

    .line 410
    goto :goto_d

    .line 411
    :pswitch_7
    move/from16 v18, v7

    .line 412
    .line 413
    move-object/from16 p5, v8

    .line 414
    .line 415
    move-object v7, v9

    .line 416
    invoke-virtual {v0}, Ldka;->a()D

    .line 417
    .line 418
    .line 419
    move-result-wide v8

    .line 420
    double-to-float v15, v8

    .line 421
    move-object/from16 v8, p5

    .line 422
    .line 423
    move-object v9, v7

    .line 424
    :goto_d
    move/from16 v7, v18

    .line 425
    .line 426
    :goto_e
    goto/16 :goto_0

    .line 427
    .line 428
    :cond_11
    move/from16 v18, v7

    .line 429
    .line 430
    move-object/from16 p5, v8

    .line 431
    .line 432
    move-object v7, v9

    .line 433
    move-object/from16 v19, v11

    .line 434
    .line 435
    invoke-virtual {v0}, Ldka;->j()V

    .line 436
    .line 437
    .line 438
    if-eqz v18, :cond_12

    .line 439
    .line 440
    sget-object v0, Ldji;->d:Landroid/view/animation/Interpolator;

    .line 441
    .line 442
    move-object v6, v0

    .line 443
    move-object/from16 v12, v19

    .line 444
    .line 445
    goto :goto_10

    .line 446
    :cond_12
    if-eqz p5, :cond_13

    .line 447
    .line 448
    if-eqz v7, :cond_13

    .line 449
    .line 450
    move-object/from16 v11, p5

    .line 451
    .line 452
    invoke-static {v11, v7}, Ldji;->b(Landroid/graphics/PointF;Landroid/graphics/PointF;)Landroid/view/animation/Interpolator;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    goto :goto_f

    .line 457
    :cond_13
    if-eqz v10, :cond_14

    .line 458
    .line 459
    if-eqz v12, :cond_14

    .line 460
    .line 461
    if-eqz v13, :cond_14

    .line 462
    .line 463
    if-eqz v14, :cond_14

    .line 464
    .line 465
    invoke-static {v10, v13}, Ldji;->b(Landroid/graphics/PointF;Landroid/graphics/PointF;)Landroid/view/animation/Interpolator;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    invoke-static {v12, v14}, Ldji;->b(Landroid/graphics/PointF;Landroid/graphics/PointF;)Landroid/view/animation/Interpolator;

    .line 470
    .line 471
    .line 472
    move-result-object v1

    .line 473
    move-object v13, v0

    .line 474
    move-object v14, v1

    .line 475
    move-object/from16 v12, v16

    .line 476
    .line 477
    const/4 v6, 0x0

    .line 478
    goto :goto_11

    .line 479
    :cond_14
    sget-object v0, Ldji;->d:Landroid/view/animation/Interpolator;

    .line 480
    .line 481
    :goto_f
    move-object v6, v0

    .line 482
    move-object/from16 v12, v16

    .line 483
    .line 484
    :goto_10
    const/4 v13, 0x0

    .line 485
    const/4 v14, 0x0

    .line 486
    :goto_11
    if-eqz v13, :cond_15

    .line 487
    .line 488
    new-instance v9, Ldko;

    .line 489
    .line 490
    move-object/from16 v10, p1

    .line 491
    .line 492
    move-object/from16 v11, v19

    .line 493
    .line 494
    invoke-direct/range {v9 .. v15}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;Landroid/view/animation/Interpolator;F)V

    .line 495
    .line 496
    .line 497
    goto :goto_12

    .line 498
    :cond_15
    move v14, v15

    .line 499
    move-object/from16 v11, v19

    .line 500
    .line 501
    new-instance v9, Ldko;

    .line 502
    .line 503
    const/4 v15, 0x0

    .line 504
    move-object/from16 v10, p1

    .line 505
    .line 506
    move-object v13, v6

    .line 507
    invoke-direct/range {v9 .. v15}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 508
    .line 509
    .line 510
    :goto_12
    iput-object v3, v9, Ldko;->l:Landroid/graphics/PointF;

    .line 511
    .line 512
    iput-object v5, v9, Ldko;->m:Landroid/graphics/PointF;

    .line 513
    .line 514
    return-object v9

    .line 515
    :cond_16
    invoke-virtual {v0}, Ldka;->h()V

    .line 516
    .line 517
    .line 518
    const/4 v3, 0x0

    .line 519
    const/4 v4, 0x0

    .line 520
    const/4 v5, 0x0

    .line 521
    const/4 v6, 0x0

    .line 522
    const/4 v9, 0x0

    .line 523
    const/4 v12, 0x0

    .line 524
    const/4 v14, 0x0

    .line 525
    const/16 v17, 0x0

    .line 526
    .line 527
    :goto_13
    invoke-virtual {v0}, Ldka;->n()Z

    .line 528
    .line 529
    .line 530
    move-result v7

    .line 531
    if-eqz v7, :cond_18

    .line 532
    .line 533
    sget-object v7, Ldji;->a:Lgna;

    .line 534
    .line 535
    invoke-virtual {v0, v7}, Ldka;->q(Lgna;)I

    .line 536
    .line 537
    .line 538
    move-result v7

    .line 539
    const/high16 v8, 0x3f800000    # 1.0f

    .line 540
    .line 541
    packed-switch v7, :pswitch_data_1

    .line 542
    .line 543
    .line 544
    invoke-virtual {v0}, Ldka;->m()V

    .line 545
    .line 546
    .line 547
    goto :goto_14

    .line 548
    :pswitch_8
    invoke-static {v0, v1}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 549
    .line 550
    .line 551
    move-result-object v7

    .line 552
    move-object v14, v7

    .line 553
    goto :goto_14

    .line 554
    :pswitch_9
    invoke-static {v0, v1}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 555
    .line 556
    .line 557
    move-result-object v5

    .line 558
    goto :goto_14

    .line 559
    :pswitch_a
    invoke-virtual {v0}, Ldka;->b()I

    .line 560
    .line 561
    .line 562
    move-result v6

    .line 563
    const/4 v11, 0x1

    .line 564
    if-ne v6, v11, :cond_17

    .line 565
    .line 566
    move v6, v11

    .line 567
    goto :goto_14

    .line 568
    :cond_17
    const/4 v6, 0x0

    .line 569
    goto :goto_14

    .line 570
    :pswitch_b
    invoke-static {v0, v8}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 571
    .line 572
    .line 573
    move-result-object v4

    .line 574
    goto :goto_14

    .line 575
    :pswitch_c
    invoke-static {v0, v8}, Ldjh;->c(Ldka;F)Landroid/graphics/PointF;

    .line 576
    .line 577
    .line 578
    move-result-object v3

    .line 579
    goto :goto_14

    .line 580
    :pswitch_d
    invoke-interface {v2, v0, v1}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 581
    .line 582
    .line 583
    move-result-object v7

    .line 584
    move-object/from16 v17, v7

    .line 585
    .line 586
    goto :goto_14

    .line 587
    :pswitch_e
    invoke-interface {v2, v0, v1}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 588
    .line 589
    .line 590
    move-result-object v7

    .line 591
    move-object v9, v7

    .line 592
    goto :goto_14

    .line 593
    :pswitch_f
    invoke-virtual {v0}, Ldka;->a()D

    .line 594
    .line 595
    .line 596
    move-result-wide v7

    .line 597
    double-to-float v7, v7

    .line 598
    move v12, v7

    .line 599
    :goto_14
    goto :goto_13

    .line 600
    :cond_18
    invoke-virtual {v0}, Ldka;->j()V

    .line 601
    .line 602
    .line 603
    if-eqz v6, :cond_19

    .line 604
    .line 605
    sget-object v0, Ldji;->d:Landroid/view/animation/Interpolator;

    .line 606
    .line 607
    move-object v11, v0

    .line 608
    move-object v10, v9

    .line 609
    goto :goto_16

    .line 610
    :cond_19
    if-eqz v3, :cond_1a

    .line 611
    .line 612
    if-eqz v4, :cond_1a

    .line 613
    .line 614
    invoke-static {v3, v4}, Ldji;->b(Landroid/graphics/PointF;Landroid/graphics/PointF;)Landroid/view/animation/Interpolator;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    goto :goto_15

    .line 619
    :cond_1a
    sget-object v0, Ldji;->d:Landroid/view/animation/Interpolator;

    .line 620
    .line 621
    :goto_15
    move-object v11, v0

    .line 622
    move-object/from16 v10, v17

    .line 623
    .line 624
    :goto_16
    new-instance v7, Ldko;

    .line 625
    .line 626
    const/4 v13, 0x0

    .line 627
    move-object/from16 v8, p1

    .line 628
    .line 629
    invoke-direct/range {v7 .. v13}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 630
    .line 631
    .line 632
    iput-object v5, v7, Ldko;->l:Landroid/graphics/PointF;

    .line 633
    .line 634
    iput-object v14, v7, Ldko;->m:Landroid/graphics/PointF;

    .line 635
    .line 636
    move-object v9, v7

    .line 637
    goto :goto_17

    .line 638
    :cond_1b
    invoke-interface {v2, v0, v1}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    new-instance v9, Ldko;

    .line 643
    .line 644
    invoke-direct {v9, v0}, Ldko;-><init>(Ljava/lang/Object;)V

    .line 645
    .line 646
    .line 647
    :goto_17
    return-object v9

    .line 648
    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
    .end packed-switch
.end method

.method private static b(Landroid/graphics/PointF;Landroid/graphics/PointF;)Landroid/view/animation/Interpolator;
    .locals 6

    .line 1
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 2
    .line 3
    sget v1, Ldki;->a:I

    .line 4
    .line 5
    const/high16 v1, 0x3f800000    # 1.0f

    .line 6
    .line 7
    invoke-static {v1, v0}, Ljava/lang/Math;->min(FF)F

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/high16 v2, -0x40800000    # -1.0f

    .line 12
    .line 13
    invoke-static {v2, v0}, Ljava/lang/Math;->max(FF)F

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iput v0, p0, Landroid/graphics/PointF;->x:F

    .line 18
    .line 19
    iget v0, p0, Landroid/graphics/PointF;->y:F

    .line 20
    .line 21
    const/high16 v3, 0x42c80000    # 100.0f

    .line 22
    .line 23
    invoke-static {v3, v0}, Ljava/lang/Math;->min(FF)F

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    const/high16 v4, -0x3d380000    # -100.0f

    .line 28
    .line 29
    invoke-static {v4, v0}, Ljava/lang/Math;->max(FF)F

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    iput v0, p0, Landroid/graphics/PointF;->y:F

    .line 34
    .line 35
    iget v0, p1, Landroid/graphics/PointF;->x:F

    .line 36
    .line 37
    invoke-static {v1, v0}, Ljava/lang/Math;->min(FF)F

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    invoke-static {v2, v0}, Ljava/lang/Math;->max(FF)F

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    iput v0, p1, Landroid/graphics/PointF;->x:F

    .line 46
    .line 47
    iget v0, p1, Landroid/graphics/PointF;->y:F

    .line 48
    .line 49
    invoke-static {v3, v0}, Ljava/lang/Math;->min(FF)F

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    invoke-static {v4, v0}, Ljava/lang/Math;->max(FF)F

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    iput v0, p1, Landroid/graphics/PointF;->y:F

    .line 58
    .line 59
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 60
    .line 61
    iget v0, p0, Landroid/graphics/PointF;->y:F

    .line 62
    .line 63
    iget v0, p1, Landroid/graphics/PointF;->x:F

    .line 64
    .line 65
    iget v0, p1, Landroid/graphics/PointF;->y:F

    .line 66
    .line 67
    sget-object v0, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 68
    .line 69
    :try_start_0
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 70
    .line 71
    iget v2, p0, Landroid/graphics/PointF;->y:F

    .line 72
    .line 73
    iget v3, p1, Landroid/graphics/PointF;->x:F

    .line 74
    .line 75
    iget v4, p1, Landroid/graphics/PointF;->y:F

    .line 76
    .line 77
    new-instance v5, Landroid/view/animation/PathInterpolator;

    .line 78
    .line 79
    invoke-direct {v5, v0, v2, v3, v4}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :catch_0
    move-exception v0

    .line 84
    const-string v2, "The Path cannot loop back on itself."

    .line 85
    .line 86
    invoke-virtual {v0}, Ljava/lang/IllegalArgumentException;->getMessage()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-eqz v0, :cond_0

    .line 95
    .line 96
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 97
    .line 98
    invoke-static {v0, v1}, Ljava/lang/Math;->min(FF)F

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    iget p0, p0, Landroid/graphics/PointF;->y:F

    .line 103
    .line 104
    iget v1, p1, Landroid/graphics/PointF;->x:F

    .line 105
    .line 106
    const/4 v2, 0x0

    .line 107
    invoke-static {v1, v2}, Ljava/lang/Math;->max(FF)F

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    iget p1, p1, Landroid/graphics/PointF;->y:F

    .line 112
    .line 113
    new-instance v2, Landroid/view/animation/PathInterpolator;

    .line 114
    .line 115
    invoke-direct {v2, v0, p0, v1, p1}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 116
    .line 117
    .line 118
    move-object v5, v2

    .line 119
    goto :goto_0

    .line 120
    :cond_0
    new-instance p0, Landroid/view/animation/LinearInterpolator;

    .line 121
    .line 122
    invoke-direct {p0}, Landroid/view/animation/LinearInterpolator;-><init>()V

    .line 123
    .line 124
    .line 125
    move-object v5, p0

    .line 126
    :goto_0
    return-object v5
.end method
