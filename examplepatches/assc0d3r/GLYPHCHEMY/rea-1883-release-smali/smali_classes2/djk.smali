.class public final Ldjk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lgna;

.field private static final c:Lgna;

.field private static final d:Lgna;


# direct methods
.method static constructor <clinit>()V
    .locals 26

    .line 1
    const-string v24, "ao"

    .line 2
    .line 3
    const-string v25, "bm"

    .line 4
    .line 5
    const-string v1, "nm"

    .line 6
    .line 7
    const-string v2, "ind"

    .line 8
    .line 9
    const-string v3, "refId"

    .line 10
    .line 11
    const-string v4, "ty"

    .line 12
    .line 13
    const-string v5, "parent"

    .line 14
    .line 15
    const-string v6, "sw"

    .line 16
    .line 17
    const-string v7, "sh"

    .line 18
    .line 19
    const-string v8, "sc"

    .line 20
    .line 21
    const-string v9, "ks"

    .line 22
    .line 23
    const-string v10, "tt"

    .line 24
    .line 25
    const-string v11, "masksProperties"

    .line 26
    .line 27
    const-string v12, "shapes"

    .line 28
    .line 29
    const-string v13, "t"

    .line 30
    .line 31
    const-string v14, "ef"

    .line 32
    .line 33
    const-string v15, "sr"

    .line 34
    .line 35
    const-string v16, "st"

    .line 36
    .line 37
    const-string v17, "w"

    .line 38
    .line 39
    const-string v18, "h"

    .line 40
    .line 41
    const-string v19, "ip"

    .line 42
    .line 43
    const-string v20, "op"

    .line 44
    .line 45
    const-string v21, "tm"

    .line 46
    .line 47
    const-string v22, "cl"

    .line 48
    .line 49
    const-string v23, "hd"

    .line 50
    .line 51
    filled-new-array/range {v1 .. v25}, [Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Ldjk;->b:Lgna;

    .line 60
    .line 61
    const-string v0, "d"

    .line 62
    .line 63
    const-string v1, "a"

    .line 64
    .line 65
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    sput-object v0, Ldjk;->c:Lgna;

    .line 74
    .line 75
    const-string v0, "ty"

    .line 76
    .line 77
    const-string v1, "nm"

    .line 78
    .line 79
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    sput-object v0, Ldjk;->d:Lgna;

    .line 88
    .line 89
    return-void
.end method

.method public static a(Ldka;Ldec;)Ldii;
    .locals 54

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v10, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v7, Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0}, Ldka;->h()V

    .line 16
    .line 17
    .line 18
    const/4 v8, 0x1

    .line 19
    const/4 v3, 0x0

    .line 20
    const/4 v9, 0x0

    .line 21
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    const-wide/16 v5, -0x1

    .line 26
    .line 27
    const-wide/16 v12, 0x0

    .line 28
    .line 29
    const-string v14, "UNSET"

    .line 30
    .line 31
    move-wide/from16 v16, v5

    .line 32
    .line 33
    move-object v5, v14

    .line 34
    move-wide v14, v12

    .line 35
    move-wide/from16 v12, v16

    .line 36
    .line 37
    move/from16 v18, v3

    .line 38
    .line 39
    move/from16 v20, v18

    .line 40
    .line 41
    move/from16 v21, v20

    .line 42
    .line 43
    move/from16 v22, v21

    .line 44
    .line 45
    move/from16 v23, v22

    .line 46
    .line 47
    move/from16 v28, v23

    .line 48
    .line 49
    move/from16 v31, v8

    .line 50
    .line 51
    move/from16 v32, v31

    .line 52
    .line 53
    move/from16 v16, v9

    .line 54
    .line 55
    move/from16 v17, v16

    .line 56
    .line 57
    move/from16 v24, v17

    .line 58
    .line 59
    move/from16 v25, v24

    .line 60
    .line 61
    move/from16 v27, v25

    .line 62
    .line 63
    move/from16 v36, v27

    .line 64
    .line 65
    const/4 v6, 0x0

    .line 66
    const/4 v9, 0x0

    .line 67
    const/16 v19, 0x0

    .line 68
    .line 69
    const/high16 v26, 0x3f800000    # 1.0f

    .line 70
    .line 71
    const/16 v29, 0x0

    .line 72
    .line 73
    const/16 v30, 0x0

    .line 74
    .line 75
    const/16 v33, 0x0

    .line 76
    .line 77
    const/16 v34, 0x0

    .line 78
    .line 79
    const/16 v35, 0x0

    .line 80
    .line 81
    :goto_0
    invoke-virtual {v0}, Ldka;->n()Z

    .line 82
    .line 83
    .line 84
    move-result v37

    .line 85
    if-eqz v37, :cond_38

    .line 86
    .line 87
    sget-object v11, Ldjk;->b:Lgna;

    .line 88
    .line 89
    invoke-virtual {v0, v11}, Ldka;->q(Lgna;)I

    .line 90
    .line 91
    .line 92
    move-result v11

    .line 93
    const/4 v2, 0x3

    .line 94
    move-object/from16 v40, v4

    .line 95
    .line 96
    packed-switch v11, :pswitch_data_0

    .line 97
    .line 98
    .line 99
    move v11, v3

    .line 100
    move-object/from16 v40, v4

    .line 101
    .line 102
    move-wide/from16 v41, v12

    .line 103
    .line 104
    invoke-virtual {v0}, Ldka;->l()V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0}, Ldka;->m()V

    .line 108
    .line 109
    .line 110
    goto/16 :goto_1f

    .line 111
    .line 112
    :pswitch_0
    invoke-virtual {v0}, Ldka;->b()I

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    invoke-static {}, Lfhf;->au()[I

    .line 117
    .line 118
    .line 119
    const/16 v11, 0x12

    .line 120
    .line 121
    if-lt v2, v11, :cond_0

    .line 122
    .line 123
    const-string v11, "Unsupported Blend Mode: "

    .line 124
    .line 125
    invoke-static {v2, v11}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    invoke-virtual {v1, v2}, Ldec;->e(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    move v11, v3

    .line 133
    move-object/from16 v40, v4

    .line 134
    .line 135
    move/from16 v32, v8

    .line 136
    .line 137
    goto/16 :goto_20

    .line 138
    .line 139
    :cond_0
    invoke-static {}, Lfhf;->au()[I

    .line 140
    .line 141
    .line 142
    move-result-object v11

    .line 143
    aget v32, v11, v2

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :pswitch_1
    invoke-virtual {v0}, Ldka;->b()I

    .line 147
    .line 148
    .line 149
    move-result v2

    .line 150
    move v11, v3

    .line 151
    if-ne v2, v8, :cond_1

    .line 152
    .line 153
    move-object/from16 v40, v4

    .line 154
    .line 155
    move/from16 v18, v8

    .line 156
    .line 157
    goto/16 :goto_20

    .line 158
    .line 159
    :cond_1
    move/from16 v18, v11

    .line 160
    .line 161
    goto :goto_2

    .line 162
    :pswitch_2
    invoke-virtual {v0}, Ldka;->o()Z

    .line 163
    .line 164
    .line 165
    move-result v28

    .line 166
    goto :goto_1

    .line 167
    :pswitch_3
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v6

    .line 171
    goto :goto_1

    .line 172
    :pswitch_4
    invoke-static {v0, v1, v3}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 173
    .line 174
    .line 175
    move-result-object v35

    .line 176
    :goto_1
    move v11, v3

    .line 177
    :goto_2
    move-object/from16 v40, v4

    .line 178
    .line 179
    goto/16 :goto_20

    .line 180
    .line 181
    :pswitch_5
    invoke-virtual {v0}, Ldka;->a()D

    .line 182
    .line 183
    .line 184
    move-result-wide v3

    .line 185
    double-to-float v2, v3

    .line 186
    move/from16 v17, v2

    .line 187
    .line 188
    goto/16 :goto_19

    .line 189
    .line 190
    :pswitch_6
    invoke-virtual {v0}, Ldka;->a()D

    .line 191
    .line 192
    .line 193
    move-result-wide v2

    .line 194
    double-to-float v2, v2

    .line 195
    move/from16 v16, v2

    .line 196
    .line 197
    goto/16 :goto_19

    .line 198
    .line 199
    :pswitch_7
    invoke-virtual {v0}, Ldka;->a()D

    .line 200
    .line 201
    .line 202
    move-result-wide v2

    .line 203
    sget-object v4, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 204
    .line 205
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 206
    .line 207
    .line 208
    move-result-object v4

    .line 209
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 210
    .line 211
    .line 212
    move-result-object v4

    .line 213
    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    .line 214
    .line 215
    move-wide/from16 v41, v12

    .line 216
    .line 217
    float-to-double v11, v4

    .line 218
    mul-double/2addr v2, v11

    .line 219
    double-to-float v2, v2

    .line 220
    move/from16 v25, v2

    .line 221
    .line 222
    goto/16 :goto_18

    .line 223
    .line 224
    :pswitch_8
    move-wide/from16 v41, v12

    .line 225
    .line 226
    invoke-virtual {v0}, Ldka;->a()D

    .line 227
    .line 228
    .line 229
    move-result-wide v2

    .line 230
    sget-object v4, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 231
    .line 232
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 233
    .line 234
    .line 235
    move-result-object v4

    .line 236
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 237
    .line 238
    .line 239
    move-result-object v4

    .line 240
    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    .line 241
    .line 242
    float-to-double v11, v4

    .line 243
    mul-double/2addr v2, v11

    .line 244
    double-to-float v2, v2

    .line 245
    move/from16 v24, v2

    .line 246
    .line 247
    goto/16 :goto_18

    .line 248
    .line 249
    :pswitch_9
    invoke-virtual {v0}, Ldka;->a()D

    .line 250
    .line 251
    .line 252
    move-result-wide v2

    .line 253
    double-to-float v2, v2

    .line 254
    move/from16 v27, v2

    .line 255
    .line 256
    goto/16 :goto_19

    .line 257
    .line 258
    :pswitch_a
    invoke-virtual {v0}, Ldka;->a()D

    .line 259
    .line 260
    .line 261
    move-result-wide v2

    .line 262
    double-to-float v2, v2

    .line 263
    move/from16 v26, v2

    .line 264
    .line 265
    goto/16 :goto_19

    .line 266
    .line 267
    :pswitch_b
    move-wide/from16 v41, v12

    .line 268
    .line 269
    invoke-virtual {v0}, Ldka;->g()V

    .line 270
    .line 271
    .line 272
    new-instance v2, Ljava/util/ArrayList;

    .line 273
    .line 274
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 275
    .line 276
    .line 277
    :goto_3
    invoke-virtual {v0}, Ldka;->n()Z

    .line 278
    .line 279
    .line 280
    move-result v3

    .line 281
    if-eqz v3, :cond_18

    .line 282
    .line 283
    invoke-virtual {v0}, Ldka;->h()V

    .line 284
    .line 285
    .line 286
    :goto_4
    invoke-virtual {v0}, Ldka;->n()Z

    .line 287
    .line 288
    .line 289
    move-result v3

    .line 290
    if-eqz v3, :cond_17

    .line 291
    .line 292
    sget-object v3, Ldjk;->d:Lgna;

    .line 293
    .line 294
    invoke-virtual {v0, v3}, Ldka;->q(Lgna;)I

    .line 295
    .line 296
    .line 297
    move-result v3

    .line 298
    if-eqz v3, :cond_3

    .line 299
    .line 300
    if-eq v3, v8, :cond_2

    .line 301
    .line 302
    invoke-virtual {v0}, Ldka;->l()V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v0}, Ldka;->m()V

    .line 306
    .line 307
    .line 308
    goto/16 :goto_10

    .line 309
    .line 310
    :cond_2
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object v3

    .line 314
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 315
    .line 316
    .line 317
    goto/16 :goto_10

    .line 318
    .line 319
    :cond_3
    invoke-virtual {v0}, Ldka;->b()I

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    const/16 v4, 0x1d

    .line 324
    .line 325
    if-ne v3, v4, :cond_d

    .line 326
    .line 327
    sget-object v3, Ldiw;->a:Lgna;

    .line 328
    .line 329
    const/4 v3, 0x0

    .line 330
    :goto_5
    invoke-virtual {v0}, Ldka;->n()Z

    .line 331
    .line 332
    .line 333
    move-result v4

    .line 334
    if-eqz v4, :cond_c

    .line 335
    .line 336
    sget-object v4, Ldiw;->a:Lgna;

    .line 337
    .line 338
    invoke-virtual {v0, v4}, Ldka;->q(Lgna;)I

    .line 339
    .line 340
    .line 341
    move-result v4

    .line 342
    if-eqz v4, :cond_4

    .line 343
    .line 344
    invoke-virtual {v0}, Ldka;->l()V

    .line 345
    .line 346
    .line 347
    invoke-virtual {v0}, Ldka;->m()V

    .line 348
    .line 349
    .line 350
    goto :goto_9

    .line 351
    :cond_4
    invoke-virtual {v0}, Ldka;->g()V

    .line 352
    .line 353
    .line 354
    :goto_6
    invoke-virtual {v0}, Ldka;->n()Z

    .line 355
    .line 356
    .line 357
    move-result v4

    .line 358
    if-eqz v4, :cond_b

    .line 359
    .line 360
    invoke-virtual {v0}, Ldka;->h()V

    .line 361
    .line 362
    .line 363
    const/4 v4, 0x0

    .line 364
    const/4 v11, 0x0

    .line 365
    :goto_7
    invoke-virtual {v0}, Ldka;->n()Z

    .line 366
    .line 367
    .line 368
    move-result v12

    .line 369
    if-eqz v12, :cond_9

    .line 370
    .line 371
    sget-object v12, Ldiw;->b:Lgna;

    .line 372
    .line 373
    invoke-virtual {v0, v12}, Ldka;->q(Lgna;)I

    .line 374
    .line 375
    .line 376
    move-result v12

    .line 377
    if-eqz v12, :cond_7

    .line 378
    .line 379
    if-eq v12, v8, :cond_5

    .line 380
    .line 381
    invoke-virtual {v0}, Ldka;->l()V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0}, Ldka;->m()V

    .line 385
    .line 386
    .line 387
    goto :goto_8

    .line 388
    :cond_5
    if-eqz v11, :cond_6

    .line 389
    .line 390
    new-instance v4, Ldir;

    .line 391
    .line 392
    invoke-static {v0, v1, v8}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 393
    .line 394
    .line 395
    move-result-object v12

    .line 396
    const/4 v13, 0x0

    .line 397
    invoke-direct {v4, v12, v13}, Ldir;-><init>(Ljava/lang/Object;[B)V

    .line 398
    .line 399
    .line 400
    goto :goto_8

    .line 401
    :cond_6
    invoke-virtual {v0}, Ldka;->m()V

    .line 402
    .line 403
    .line 404
    goto :goto_8

    .line 405
    :cond_7
    invoke-virtual {v0}, Ldka;->b()I

    .line 406
    .line 407
    .line 408
    move-result v11

    .line 409
    if-nez v11, :cond_8

    .line 410
    .line 411
    move v11, v8

    .line 412
    goto :goto_8

    .line 413
    :cond_8
    const/4 v11, 0x0

    .line 414
    :goto_8
    goto :goto_7

    .line 415
    :cond_9
    invoke-virtual {v0}, Ldka;->j()V

    .line 416
    .line 417
    .line 418
    if-eqz v4, :cond_a

    .line 419
    .line 420
    move-object v3, v4

    .line 421
    :cond_a
    goto :goto_6

    .line 422
    :cond_b
    invoke-virtual {v0}, Ldka;->i()V

    .line 423
    .line 424
    .line 425
    :goto_9
    goto :goto_5

    .line 426
    :cond_c
    move-object/from16 v29, v3

    .line 427
    .line 428
    goto/16 :goto_10

    .line 429
    .line 430
    :cond_d
    const/16 v4, 0x19

    .line 431
    .line 432
    if-ne v3, v4, :cond_16

    .line 433
    .line 434
    sget-object v3, Ldja;->a:Lgna;

    .line 435
    .line 436
    const/16 v44, 0x0

    .line 437
    .line 438
    const/16 v45, 0x0

    .line 439
    .line 440
    const/16 v46, 0x0

    .line 441
    .line 442
    const/16 v47, 0x0

    .line 443
    .line 444
    const/16 v48, 0x0

    .line 445
    .line 446
    :goto_a
    invoke-virtual {v0}, Ldka;->n()Z

    .line 447
    .line 448
    .line 449
    move-result v3

    .line 450
    if-eqz v3, :cond_14

    .line 451
    .line 452
    sget-object v3, Ldja;->a:Lgna;

    .line 453
    .line 454
    invoke-virtual {v0, v3}, Ldka;->q(Lgna;)I

    .line 455
    .line 456
    .line 457
    move-result v3

    .line 458
    if-eqz v3, :cond_e

    .line 459
    .line 460
    invoke-virtual {v0}, Ldka;->l()V

    .line 461
    .line 462
    .line 463
    invoke-virtual {v0}, Ldka;->m()V

    .line 464
    .line 465
    .line 466
    goto/16 :goto_f

    .line 467
    .line 468
    :cond_e
    invoke-virtual {v0}, Ldka;->g()V

    .line 469
    .line 470
    .line 471
    :goto_b
    invoke-virtual {v0}, Ldka;->n()Z

    .line 472
    .line 473
    .line 474
    move-result v3

    .line 475
    if-eqz v3, :cond_13

    .line 476
    .line 477
    invoke-virtual {v0}, Ldka;->h()V

    .line 478
    .line 479
    .line 480
    const-string v3, ""

    .line 481
    .line 482
    :goto_c
    invoke-virtual {v0}, Ldka;->n()Z

    .line 483
    .line 484
    .line 485
    move-result v4

    .line 486
    if-eqz v4, :cond_12

    .line 487
    .line 488
    sget-object v4, Ldja;->b:Lgna;

    .line 489
    .line 490
    invoke-virtual {v0, v4}, Ldka;->q(Lgna;)I

    .line 491
    .line 492
    .line 493
    move-result v4

    .line 494
    if-eqz v4, :cond_11

    .line 495
    .line 496
    if-eq v4, v8, :cond_f

    .line 497
    .line 498
    invoke-virtual {v0}, Ldka;->l()V

    .line 499
    .line 500
    .line 501
    invoke-virtual {v0}, Ldka;->m()V

    .line 502
    .line 503
    .line 504
    goto :goto_e

    .line 505
    :cond_f
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 506
    .line 507
    .line 508
    move-result v4

    .line 509
    sparse-switch v4, :sswitch_data_0

    .line 510
    .line 511
    .line 512
    goto :goto_d

    .line 513
    :sswitch_0
    const-string v4, "Softness"

    .line 514
    .line 515
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    move-result v4

    .line 519
    if-eqz v4, :cond_10

    .line 520
    .line 521
    invoke-static {v0, v1, v8}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 522
    .line 523
    .line 524
    move-result-object v48

    .line 525
    goto :goto_e

    .line 526
    :sswitch_1
    const-string v4, "Shadow Color"

    .line 527
    .line 528
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 529
    .line 530
    .line 531
    move-result v4

    .line 532
    if-eqz v4, :cond_10

    .line 533
    .line 534
    invoke-static/range {p0 .. p1}, Lfhf;->an(Ldka;Ldec;)Ldha;

    .line 535
    .line 536
    .line 537
    move-result-object v44

    .line 538
    goto :goto_e

    .line 539
    :sswitch_2
    const-string v4, "Direction"

    .line 540
    .line 541
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 542
    .line 543
    .line 544
    move-result v4

    .line 545
    if-eqz v4, :cond_10

    .line 546
    .line 547
    const/4 v11, 0x0

    .line 548
    invoke-static {v0, v1, v11}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 549
    .line 550
    .line 551
    move-result-object v46

    .line 552
    goto :goto_e

    .line 553
    :sswitch_3
    const/4 v11, 0x0

    .line 554
    const-string v4, "Opacity"

    .line 555
    .line 556
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 557
    .line 558
    .line 559
    move-result v4

    .line 560
    if-eqz v4, :cond_10

    .line 561
    .line 562
    invoke-static {v0, v1, v11}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 563
    .line 564
    .line 565
    move-result-object v45

    .line 566
    goto :goto_e

    .line 567
    :sswitch_4
    const-string v4, "Distance"

    .line 568
    .line 569
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 570
    .line 571
    .line 572
    move-result v4

    .line 573
    if-eqz v4, :cond_10

    .line 574
    .line 575
    invoke-static {v0, v1, v8}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 576
    .line 577
    .line 578
    move-result-object v47

    .line 579
    goto :goto_e

    .line 580
    :cond_10
    :goto_d
    invoke-virtual {v0}, Ldka;->m()V

    .line 581
    .line 582
    .line 583
    goto :goto_e

    .line 584
    :cond_11
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 585
    .line 586
    .line 587
    move-result-object v3

    .line 588
    :goto_e
    goto :goto_c

    .line 589
    :cond_12
    invoke-virtual {v0}, Ldka;->j()V

    .line 590
    .line 591
    .line 592
    goto :goto_b

    .line 593
    :cond_13
    invoke-virtual {v0}, Ldka;->i()V

    .line 594
    .line 595
    .line 596
    :goto_f
    goto/16 :goto_a

    .line 597
    .line 598
    :cond_14
    if-eqz v44, :cond_15

    .line 599
    .line 600
    if-eqz v45, :cond_15

    .line 601
    .line 602
    if-eqz v46, :cond_15

    .line 603
    .line 604
    if-eqz v47, :cond_15

    .line 605
    .line 606
    if-eqz v48, :cond_15

    .line 607
    .line 608
    new-instance v43, Lmbk;

    .line 609
    .line 610
    invoke-direct/range {v43 .. v48}, Lmbk;-><init>(Ldha;Ldhb;Ldhb;Ldhb;Ldhb;)V

    .line 611
    .line 612
    .line 613
    move-object/from16 v30, v43

    .line 614
    .line 615
    goto :goto_10

    .line 616
    :cond_15
    const/16 v30, 0x0

    .line 617
    .line 618
    :cond_16
    :goto_10
    goto/16 :goto_4

    .line 619
    .line 620
    :cond_17
    invoke-virtual {v0}, Ldka;->j()V

    .line 621
    .line 622
    .line 623
    goto/16 :goto_3

    .line 624
    .line 625
    :cond_18
    invoke-virtual {v0}, Ldka;->i()V

    .line 626
    .line 627
    .line 628
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 629
    .line 630
    .line 631
    move-result-object v2

    .line 632
    const-string v3, "Lottie doesn\'t support layer effects. If you are using them for  fills, strokes, trim paths etc. then try adding them directly as contents  in your shape. Found: "

    .line 633
    .line 634
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 635
    .line 636
    .line 637
    move-result-object v2

    .line 638
    invoke-virtual {v1, v2}, Ldec;->e(Ljava/lang/String;)V

    .line 639
    .line 640
    .line 641
    goto/16 :goto_18

    .line 642
    .line 643
    :pswitch_c
    move-wide/from16 v41, v12

    .line 644
    .line 645
    invoke-virtual {v0}, Ldka;->h()V

    .line 646
    .line 647
    .line 648
    :goto_11
    invoke-virtual {v0}, Ldka;->n()Z

    .line 649
    .line 650
    .line 651
    move-result v3

    .line 652
    if-eqz v3, :cond_25

    .line 653
    .line 654
    sget-object v3, Ldjk;->c:Lgna;

    .line 655
    .line 656
    invoke-virtual {v0, v3}, Ldka;->q(Lgna;)I

    .line 657
    .line 658
    .line 659
    move-result v3

    .line 660
    if-eqz v3, :cond_24

    .line 661
    .line 662
    if-eq v3, v8, :cond_19

    .line 663
    .line 664
    invoke-virtual {v0}, Ldka;->l()V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v0}, Ldka;->m()V

    .line 668
    .line 669
    .line 670
    goto/16 :goto_17

    .line 671
    .line 672
    :cond_19
    invoke-virtual {v0}, Ldka;->g()V

    .line 673
    .line 674
    .line 675
    invoke-virtual {v0}, Ldka;->n()Z

    .line 676
    .line 677
    .line 678
    move-result v3

    .line 679
    if-eqz v3, :cond_22

    .line 680
    .line 681
    sget-object v3, Ldiu;->a:Lgna;

    .line 682
    .line 683
    invoke-virtual {v0}, Ldka;->h()V

    .line 684
    .line 685
    .line 686
    const/4 v13, 0x0

    .line 687
    :goto_12
    invoke-virtual {v0}, Ldka;->n()Z

    .line 688
    .line 689
    .line 690
    move-result v3

    .line 691
    if-eqz v3, :cond_20

    .line 692
    .line 693
    sget-object v3, Ldiu;->a:Lgna;

    .line 694
    .line 695
    invoke-virtual {v0, v3}, Ldka;->q(Lgna;)I

    .line 696
    .line 697
    .line 698
    move-result v3

    .line 699
    if-eqz v3, :cond_1a

    .line 700
    .line 701
    invoke-virtual {v0}, Ldka;->l()V

    .line 702
    .line 703
    .line 704
    invoke-virtual {v0}, Ldka;->m()V

    .line 705
    .line 706
    .line 707
    goto :goto_15

    .line 708
    :cond_1a
    invoke-virtual {v0}, Ldka;->h()V

    .line 709
    .line 710
    .line 711
    const/4 v3, 0x0

    .line 712
    const/4 v4, 0x0

    .line 713
    const/4 v12, 0x0

    .line 714
    const/4 v13, 0x0

    .line 715
    :goto_13
    invoke-virtual {v0}, Ldka;->n()Z

    .line 716
    .line 717
    .line 718
    move-result v34

    .line 719
    if-eqz v34, :cond_1f

    .line 720
    .line 721
    sget-object v11, Ldiu;->b:Lgna;

    .line 722
    .line 723
    invoke-virtual {v0, v11}, Ldka;->q(Lgna;)I

    .line 724
    .line 725
    .line 726
    move-result v11

    .line 727
    if-eqz v11, :cond_1e

    .line 728
    .line 729
    if-eq v11, v8, :cond_1d

    .line 730
    .line 731
    const/4 v8, 0x2

    .line 732
    if-eq v11, v8, :cond_1c

    .line 733
    .line 734
    if-eq v11, v2, :cond_1b

    .line 735
    .line 736
    invoke-virtual {v0}, Ldka;->l()V

    .line 737
    .line 738
    .line 739
    invoke-virtual {v0}, Ldka;->m()V

    .line 740
    .line 741
    .line 742
    goto :goto_14

    .line 743
    :cond_1b
    const/4 v11, 0x1

    .line 744
    invoke-static {v0, v1, v11}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 745
    .line 746
    .line 747
    move-result-object v13

    .line 748
    goto :goto_14

    .line 749
    :cond_1c
    const/4 v11, 0x1

    .line 750
    invoke-static {v0, v1, v11}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 751
    .line 752
    .line 753
    move-result-object v12

    .line 754
    goto :goto_14

    .line 755
    :cond_1d
    invoke-static/range {p0 .. p1}, Lfhf;->an(Ldka;Ldec;)Ldha;

    .line 756
    .line 757
    .line 758
    move-result-object v4

    .line 759
    goto :goto_14

    .line 760
    :cond_1e
    invoke-static/range {p0 .. p1}, Lfhf;->an(Ldka;Ldec;)Ldha;

    .line 761
    .line 762
    .line 763
    move-result-object v3

    .line 764
    :goto_14
    const/4 v8, 0x1

    .line 765
    goto :goto_13

    .line 766
    :cond_1f
    invoke-virtual {v0}, Ldka;->j()V

    .line 767
    .line 768
    .line 769
    new-instance v11, Lcsv;

    .line 770
    .line 771
    invoke-direct {v11, v3, v4, v12, v13}, Lcsv;-><init>(Ldha;Ldha;Ldhb;Ldhb;)V

    .line 772
    .line 773
    .line 774
    move-object v13, v11

    .line 775
    :goto_15
    const/4 v8, 0x1

    .line 776
    goto :goto_12

    .line 777
    :cond_20
    invoke-virtual {v0}, Ldka;->j()V

    .line 778
    .line 779
    .line 780
    if-nez v13, :cond_21

    .line 781
    .line 782
    new-instance v3, Lcsv;

    .line 783
    .line 784
    const/4 v13, 0x0

    .line 785
    invoke-direct {v3, v13, v13, v13, v13}, Lcsv;-><init>(Ldha;Ldha;Ldhb;Ldhb;)V

    .line 786
    .line 787
    .line 788
    move-object/from16 v34, v3

    .line 789
    .line 790
    goto :goto_16

    .line 791
    :cond_21
    move-object/from16 v34, v13

    .line 792
    .line 793
    :cond_22
    :goto_16
    invoke-virtual {v0}, Ldka;->n()Z

    .line 794
    .line 795
    .line 796
    move-result v3

    .line 797
    if-eqz v3, :cond_23

    .line 798
    .line 799
    invoke-virtual {v0}, Ldka;->m()V

    .line 800
    .line 801
    .line 802
    goto :goto_16

    .line 803
    :cond_23
    invoke-virtual {v0}, Ldka;->i()V

    .line 804
    .line 805
    .line 806
    goto :goto_17

    .line 807
    :cond_24
    new-instance v3, Ldhj;

    .line 808
    .line 809
    sget-object v4, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 810
    .line 811
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 812
    .line 813
    .line 814
    move-result-object v4

    .line 815
    invoke-virtual {v4}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 816
    .line 817
    .line 818
    move-result-object v4

    .line 819
    iget v4, v4, Landroid/util/DisplayMetrics;->density:F

    .line 820
    .line 821
    sget-object v11, Ldiz;->a:Ldiz;

    .line 822
    .line 823
    const/4 v13, 0x0

    .line 824
    invoke-static {v0, v1, v4, v11, v13}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 825
    .line 826
    .line 827
    move-result-object v4

    .line 828
    invoke-direct {v3, v4}, Ldhm;-><init>(Ljava/util/List;)V

    .line 829
    .line 830
    .line 831
    move-object/from16 v33, v3

    .line 832
    .line 833
    :goto_17
    const/4 v8, 0x1

    .line 834
    goto/16 :goto_11

    .line 835
    .line 836
    :cond_25
    invoke-virtual {v0}, Ldka;->j()V

    .line 837
    .line 838
    .line 839
    :goto_18
    move-wide/from16 v12, v41

    .line 840
    .line 841
    :goto_19
    const/4 v11, 0x0

    .line 842
    goto/16 :goto_20

    .line 843
    .line 844
    :pswitch_d
    move-wide/from16 v41, v12

    .line 845
    .line 846
    invoke-virtual {v0}, Ldka;->g()V

    .line 847
    .line 848
    .line 849
    :goto_1a
    invoke-virtual {v0}, Ldka;->n()Z

    .line 850
    .line 851
    .line 852
    move-result v2

    .line 853
    if-eqz v2, :cond_27

    .line 854
    .line 855
    invoke-static/range {p0 .. p1}, Ldiy;->a(Ldka;Ldec;)Ldho;

    .line 856
    .line 857
    .line 858
    move-result-object v2

    .line 859
    if-eqz v2, :cond_26

    .line 860
    .line 861
    invoke-interface {v7, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 862
    .line 863
    .line 864
    :cond_26
    goto :goto_1a

    .line 865
    :cond_27
    invoke-virtual {v0}, Ldka;->i()V

    .line 866
    .line 867
    .line 868
    const/4 v11, 0x0

    .line 869
    goto/16 :goto_1f

    .line 870
    .line 871
    :pswitch_e
    move-wide/from16 v41, v12

    .line 872
    .line 873
    invoke-virtual {v0}, Ldka;->g()V

    .line 874
    .line 875
    .line 876
    :goto_1b
    invoke-virtual {v0}, Ldka;->n()Z

    .line 877
    .line 878
    .line 879
    move-result v3

    .line 880
    if-eqz v3, :cond_32

    .line 881
    .line 882
    invoke-virtual {v0}, Ldka;->h()V

    .line 883
    .line 884
    .line 885
    const/4 v3, 0x0

    .line 886
    const/4 v4, 0x0

    .line 887
    const/4 v12, 0x0

    .line 888
    const/4 v13, 0x0

    .line 889
    :goto_1c
    invoke-virtual {v0}, Ldka;->n()Z

    .line 890
    .line 891
    .line 892
    move-result v39

    .line 893
    if-eqz v39, :cond_31

    .line 894
    .line 895
    invoke-virtual {v0}, Ldka;->e()Ljava/lang/String;

    .line 896
    .line 897
    .line 898
    move-result-object v8

    .line 899
    invoke-virtual {v8}, Ljava/lang/String;->hashCode()I

    .line 900
    .line 901
    .line 902
    move-result v11

    .line 903
    const/16 v2, 0x6f

    .line 904
    .line 905
    if-eq v11, v2, :cond_2f

    .line 906
    .line 907
    const/16 v2, 0xe04

    .line 908
    .line 909
    if-eq v11, v2, :cond_2e

    .line 910
    .line 911
    const v2, 0x197f1

    .line 912
    .line 913
    .line 914
    if-eq v11, v2, :cond_2d

    .line 915
    .line 916
    const v2, 0x3339a3

    .line 917
    .line 918
    .line 919
    if-ne v11, v2, :cond_30

    .line 920
    .line 921
    const-string v2, "mode"

    .line 922
    .line 923
    invoke-virtual {v8, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 924
    .line 925
    .line 926
    move-result v2

    .line 927
    if-eqz v2, :cond_30

    .line 928
    .line 929
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 930
    .line 931
    .line 932
    move-result-object v2

    .line 933
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 934
    .line 935
    .line 936
    move-result v11

    .line 937
    const/16 v13, 0x61

    .line 938
    .line 939
    if-eq v11, v13, :cond_2a

    .line 940
    .line 941
    const/16 v13, 0x69

    .line 942
    .line 943
    if-eq v11, v13, :cond_29

    .line 944
    .line 945
    const/16 v13, 0x6e

    .line 946
    .line 947
    if-eq v11, v13, :cond_28

    .line 948
    .line 949
    const/16 v13, 0x73

    .line 950
    .line 951
    if-ne v11, v13, :cond_2b

    .line 952
    .line 953
    const-string v11, "s"

    .line 954
    .line 955
    invoke-virtual {v2, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 956
    .line 957
    .line 958
    move-result v2

    .line 959
    if-eqz v2, :cond_2b

    .line 960
    .line 961
    const/4 v13, 0x2

    .line 962
    goto/16 :goto_1d

    .line 963
    .line 964
    :cond_28
    const-string v11, "n"

    .line 965
    .line 966
    invoke-virtual {v2, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 967
    .line 968
    .line 969
    move-result v2

    .line 970
    if-eqz v2, :cond_2b

    .line 971
    .line 972
    const/4 v13, 0x4

    .line 973
    goto :goto_1d

    .line 974
    :cond_29
    const-string v11, "i"

    .line 975
    .line 976
    invoke-virtual {v2, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 977
    .line 978
    .line 979
    move-result v2

    .line 980
    if-eqz v2, :cond_2b

    .line 981
    .line 982
    const-string v2, "Animation contains intersect masks. They are not supported but will be treated like add masks."

    .line 983
    .line 984
    invoke-virtual {v1, v2}, Ldec;->e(Ljava/lang/String;)V

    .line 985
    .line 986
    .line 987
    const/4 v13, 0x3

    .line 988
    goto :goto_1d

    .line 989
    :cond_2a
    const-string v11, "a"

    .line 990
    .line 991
    invoke-virtual {v2, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 992
    .line 993
    .line 994
    move-result v2

    .line 995
    if-nez v2, :cond_2c

    .line 996
    .line 997
    :cond_2b
    const-string v2, "Unknown mask mode "

    .line 998
    .line 999
    const-string v11, ". Defaulting to Add."

    .line 1000
    .line 1001
    invoke-static {v8, v2, v11}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v2

    .line 1005
    invoke-static {v2}, Ldkf;->a(Ljava/lang/String;)V

    .line 1006
    .line 1007
    .line 1008
    :cond_2c
    const/4 v13, 0x1

    .line 1009
    goto :goto_1d

    .line 1010
    :cond_2d
    const-string v2, "inv"

    .line 1011
    .line 1012
    invoke-virtual {v8, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1013
    .line 1014
    .line 1015
    move-result v2

    .line 1016
    if-eqz v2, :cond_30

    .line 1017
    .line 1018
    invoke-virtual {v0}, Ldka;->o()Z

    .line 1019
    .line 1020
    .line 1021
    move-result v2

    .line 1022
    move v12, v2

    .line 1023
    goto :goto_1d

    .line 1024
    :cond_2e
    const-string v2, "pt"

    .line 1025
    .line 1026
    invoke-virtual {v8, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1027
    .line 1028
    .line 1029
    move-result v2

    .line 1030
    if-eqz v2, :cond_30

    .line 1031
    .line 1032
    new-instance v2, Ldhh;

    .line 1033
    .line 1034
    sget-object v3, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 1035
    .line 1036
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v3

    .line 1040
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v3

    .line 1044
    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    .line 1045
    .line 1046
    sget-object v8, Ldjr;->a:Ldjr;

    .line 1047
    .line 1048
    const/4 v11, 0x0

    .line 1049
    invoke-static {v0, v1, v3, v8, v11}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v3

    .line 1053
    invoke-direct {v2, v3}, Ldhm;-><init>(Ljava/util/List;)V

    .line 1054
    .line 1055
    .line 1056
    move-object v3, v2

    .line 1057
    goto :goto_1d

    .line 1058
    :cond_2f
    const-string v2, "o"

    .line 1059
    .line 1060
    invoke-virtual {v8, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1061
    .line 1062
    .line 1063
    move-result v2

    .line 1064
    if-eqz v2, :cond_30

    .line 1065
    .line 1066
    invoke-static/range {p0 .. p1}, Lfhf;->aq(Ldka;Ldec;)Ldhd;

    .line 1067
    .line 1068
    .line 1069
    move-result-object v2

    .line 1070
    move-object v4, v2

    .line 1071
    goto :goto_1d

    .line 1072
    :cond_30
    invoke-virtual {v0}, Ldka;->m()V

    .line 1073
    .line 1074
    .line 1075
    :goto_1d
    goto/16 :goto_1c

    .line 1076
    .line 1077
    :cond_31
    invoke-virtual {v0}, Ldka;->j()V

    .line 1078
    .line 1079
    .line 1080
    new-instance v2, Ldhs;

    .line 1081
    .line 1082
    invoke-direct {v2, v13, v3, v4, v12}, Ldhs;-><init>(ILdhh;Ldhd;Z)V

    .line 1083
    .line 1084
    .line 1085
    invoke-interface {v10, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1086
    .line 1087
    .line 1088
    goto/16 :goto_1b

    .line 1089
    .line 1090
    :cond_32
    const/4 v11, 0x0

    .line 1091
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 1092
    .line 1093
    .line 1094
    move-result v2

    .line 1095
    invoke-virtual {v1, v2}, Ldec;->f(I)V

    .line 1096
    .line 1097
    .line 1098
    invoke-virtual {v0}, Ldka;->i()V

    .line 1099
    .line 1100
    .line 1101
    goto/16 :goto_1f

    .line 1102
    .line 1103
    :pswitch_f
    move v11, v3

    .line 1104
    move-object/from16 v40, v4

    .line 1105
    .line 1106
    move-wide/from16 v41, v12

    .line 1107
    .line 1108
    invoke-virtual {v0}, Ldka;->b()I

    .line 1109
    .line 1110
    .line 1111
    move-result v2

    .line 1112
    invoke-static {}, Laakf;->n()[I

    .line 1113
    .line 1114
    .line 1115
    const/4 v3, 0x6

    .line 1116
    if-lt v2, v3, :cond_33

    .line 1117
    .line 1118
    const-string v3, "Unsupported matte type: "

    .line 1119
    .line 1120
    invoke-static {v2, v3}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v2

    .line 1124
    invoke-virtual {v1, v2}, Ldec;->e(Ljava/lang/String;)V

    .line 1125
    .line 1126
    .line 1127
    goto/16 :goto_1f

    .line 1128
    .line 1129
    :cond_33
    invoke-static {}, Laakf;->n()[I

    .line 1130
    .line 1131
    .line 1132
    move-result-object v3

    .line 1133
    aget v31, v3, v2

    .line 1134
    .line 1135
    add-int/lit8 v2, v31, -0x1

    .line 1136
    .line 1137
    if-eqz v31, :cond_36

    .line 1138
    .line 1139
    const/4 v3, 0x3

    .line 1140
    if-eq v2, v3, :cond_34

    .line 1141
    .line 1142
    const/4 v3, 0x4

    .line 1143
    if-ne v2, v3, :cond_35

    .line 1144
    .line 1145
    const-string v2, "Unsupported matte type: Luma Inverted"

    .line 1146
    .line 1147
    invoke-virtual {v1, v2}, Ldec;->e(Ljava/lang/String;)V

    .line 1148
    .line 1149
    .line 1150
    goto :goto_1e

    .line 1151
    :cond_34
    const-string v2, "Unsupported matte type: Luma"

    .line 1152
    .line 1153
    invoke-virtual {v1, v2}, Ldec;->e(Ljava/lang/String;)V

    .line 1154
    .line 1155
    .line 1156
    :cond_35
    :goto_1e
    const/4 v2, 0x1

    .line 1157
    invoke-virtual {v1, v2}, Ldec;->f(I)V

    .line 1158
    .line 1159
    .line 1160
    goto/16 :goto_1f

    .line 1161
    .line 1162
    :cond_36
    const/16 v38, 0x0

    .line 1163
    .line 1164
    throw v38

    .line 1165
    :pswitch_10
    move v11, v3

    .line 1166
    move-object/from16 v40, v4

    .line 1167
    .line 1168
    invoke-static/range {p0 .. p1}, Ldiv;->a(Ldka;Ldec;)Ldhk;

    .line 1169
    .line 1170
    .line 1171
    move-result-object v19

    .line 1172
    goto/16 :goto_20

    .line 1173
    .line 1174
    :pswitch_11
    move v11, v3

    .line 1175
    move-object/from16 v40, v4

    .line 1176
    .line 1177
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 1178
    .line 1179
    .line 1180
    move-result-object v2

    .line 1181
    invoke-static {v2}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    .line 1182
    .line 1183
    .line 1184
    move-result v23

    .line 1185
    goto/16 :goto_20

    .line 1186
    .line 1187
    :pswitch_12
    move v11, v3

    .line 1188
    move-object/from16 v40, v4

    .line 1189
    .line 1190
    invoke-virtual {v0}, Ldka;->b()I

    .line 1191
    .line 1192
    .line 1193
    move-result v2

    .line 1194
    int-to-float v2, v2

    .line 1195
    sget-object v3, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 1196
    .line 1197
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 1198
    .line 1199
    .line 1200
    move-result-object v3

    .line 1201
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 1202
    .line 1203
    .line 1204
    move-result-object v3

    .line 1205
    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    .line 1206
    .line 1207
    mul-float/2addr v2, v3

    .line 1208
    float-to-int v2, v2

    .line 1209
    move/from16 v22, v2

    .line 1210
    .line 1211
    goto/16 :goto_20

    .line 1212
    .line 1213
    :pswitch_13
    move v11, v3

    .line 1214
    move-object/from16 v40, v4

    .line 1215
    .line 1216
    invoke-virtual {v0}, Ldka;->b()I

    .line 1217
    .line 1218
    .line 1219
    move-result v2

    .line 1220
    int-to-float v2, v2

    .line 1221
    sget-object v3, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 1222
    .line 1223
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 1224
    .line 1225
    .line 1226
    move-result-object v3

    .line 1227
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 1228
    .line 1229
    .line 1230
    move-result-object v3

    .line 1231
    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    .line 1232
    .line 1233
    mul-float/2addr v2, v3

    .line 1234
    float-to-int v2, v2

    .line 1235
    move/from16 v21, v2

    .line 1236
    .line 1237
    goto :goto_20

    .line 1238
    :pswitch_14
    move v11, v3

    .line 1239
    move-object/from16 v40, v4

    .line 1240
    .line 1241
    invoke-virtual {v0}, Ldka;->b()I

    .line 1242
    .line 1243
    .line 1244
    move-result v2

    .line 1245
    int-to-long v2, v2

    .line 1246
    move-wide v12, v2

    .line 1247
    goto :goto_20

    .line 1248
    :pswitch_15
    move v11, v3

    .line 1249
    move-object/from16 v40, v4

    .line 1250
    .line 1251
    move-wide/from16 v41, v12

    .line 1252
    .line 1253
    invoke-virtual {v0}, Ldka;->b()I

    .line 1254
    .line 1255
    .line 1256
    move-result v2

    .line 1257
    const/4 v3, 0x7

    .line 1258
    const/4 v4, 0x6

    .line 1259
    if-ge v2, v4, :cond_37

    .line 1260
    .line 1261
    new-array v3, v3, [I

    .line 1262
    .line 1263
    fill-array-data v3, :array_0

    .line 1264
    .line 1265
    .line 1266
    aget v20, v3, v2

    .line 1267
    .line 1268
    goto :goto_1f

    .line 1269
    :cond_37
    move/from16 v20, v3

    .line 1270
    .line 1271
    goto :goto_1f

    .line 1272
    :pswitch_16
    move v11, v3

    .line 1273
    move-object/from16 v40, v4

    .line 1274
    .line 1275
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 1276
    .line 1277
    .line 1278
    move-result-object v9

    .line 1279
    goto :goto_20

    .line 1280
    :pswitch_17
    move v11, v3

    .line 1281
    move-object/from16 v40, v4

    .line 1282
    .line 1283
    invoke-virtual {v0}, Ldka;->b()I

    .line 1284
    .line 1285
    .line 1286
    move-result v2

    .line 1287
    int-to-long v2, v2

    .line 1288
    move-wide v14, v2

    .line 1289
    goto :goto_20

    .line 1290
    :pswitch_18
    move v11, v3

    .line 1291
    move-object/from16 v40, v4

    .line 1292
    .line 1293
    invoke-virtual {v0}, Ldka;->f()Ljava/lang/String;

    .line 1294
    .line 1295
    .line 1296
    move-result-object v2

    .line 1297
    move-object v5, v2

    .line 1298
    goto :goto_20

    .line 1299
    :goto_1f
    move-wide/from16 v12, v41

    .line 1300
    .line 1301
    :goto_20
    move v3, v11

    .line 1302
    move-object/from16 v4, v40

    .line 1303
    .line 1304
    const/4 v8, 0x1

    .line 1305
    goto/16 :goto_0

    .line 1306
    .line 1307
    :cond_38
    move-object/from16 v40, v4

    .line 1308
    .line 1309
    move-wide/from16 v41, v12

    .line 1310
    .line 1311
    const/high16 v37, 0x3f800000    # 1.0f

    .line 1312
    .line 1313
    invoke-virtual {v0}, Ldka;->j()V

    .line 1314
    .line 1315
    .line 1316
    new-instance v8, Ljava/util/ArrayList;

    .line 1317
    .line 1318
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 1319
    .line 1320
    .line 1321
    cmpl-float v0, v16, v36

    .line 1322
    .line 1323
    if-lez v0, :cond_39

    .line 1324
    .line 1325
    new-instance v0, Ldko;

    .line 1326
    .line 1327
    move-object v3, v5

    .line 1328
    const/4 v5, 0x0

    .line 1329
    move-object v2, v6

    .line 1330
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1331
    .line 1332
    .line 1333
    move-result-object v6

    .line 1334
    const/4 v4, 0x0

    .line 1335
    move-object v11, v3

    .line 1336
    move-object/from16 v3, v40

    .line 1337
    .line 1338
    move-object v12, v2

    .line 1339
    move-object/from16 v2, v40

    .line 1340
    .line 1341
    invoke-direct/range {v0 .. v6}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 1342
    .line 1343
    .line 1344
    invoke-interface {v8, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1345
    .line 1346
    .line 1347
    goto :goto_21

    .line 1348
    :cond_39
    move-object v11, v5

    .line 1349
    move-object v12, v6

    .line 1350
    :goto_21
    cmpl-float v0, v17, v36

    .line 1351
    .line 1352
    if-gtz v0, :cond_3a

    .line 1353
    .line 1354
    iget v0, v1, Ldec;->k:F

    .line 1355
    .line 1356
    move/from16 v17, v0

    .line 1357
    .line 1358
    :cond_3a
    new-instance v0, Ldko;

    .line 1359
    .line 1360
    invoke-static/range {v37 .. v37}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1361
    .line 1362
    .line 1363
    move-result-object v2

    .line 1364
    const/4 v4, 0x0

    .line 1365
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v6

    .line 1369
    move-object v3, v2

    .line 1370
    move/from16 v5, v16

    .line 1371
    .line 1372
    invoke-direct/range {v0 .. v6}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 1373
    .line 1374
    .line 1375
    invoke-interface {v8, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1376
    .line 1377
    .line 1378
    new-instance v0, Ldko;

    .line 1379
    .line 1380
    const v1, 0x7f7fffff    # Float.MAX_VALUE

    .line 1381
    .line 1382
    .line 1383
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v6

    .line 1387
    move-object/from16 v3, v40

    .line 1388
    .line 1389
    move-object/from16 v1, p1

    .line 1390
    .line 1391
    move/from16 v5, v17

    .line 1392
    .line 1393
    move-object/from16 v2, v40

    .line 1394
    .line 1395
    invoke-direct/range {v0 .. v6}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 1396
    .line 1397
    .line 1398
    invoke-interface {v8, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1399
    .line 1400
    .line 1401
    const-string v0, ".ai"

    .line 1402
    .line 1403
    invoke-virtual {v11, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1404
    .line 1405
    .line 1406
    move-result v0

    .line 1407
    if-nez v0, :cond_3b

    .line 1408
    .line 1409
    const-string v0, "ai"

    .line 1410
    .line 1411
    invoke-virtual {v0, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1412
    .line 1413
    .line 1414
    move-result v0

    .line 1415
    if-eqz v0, :cond_3c

    .line 1416
    .line 1417
    :cond_3b
    const-string v0, "Convert your Illustrator layers to shape layers."

    .line 1418
    .line 1419
    invoke-virtual {v1, v0}, Ldec;->e(Ljava/lang/String;)V

    .line 1420
    .line 1421
    .line 1422
    :cond_3c
    if-eqz v18, :cond_3e

    .line 1423
    .line 1424
    if-nez v19, :cond_3d

    .line 1425
    .line 1426
    new-instance v44, Ldhk;

    .line 1427
    .line 1428
    const/16 v52, 0x0

    .line 1429
    .line 1430
    const/16 v53, 0x0

    .line 1431
    .line 1432
    const/16 v45, 0x0

    .line 1433
    .line 1434
    const/16 v46, 0x0

    .line 1435
    .line 1436
    const/16 v47, 0x0

    .line 1437
    .line 1438
    const/16 v48, 0x0

    .line 1439
    .line 1440
    const/16 v49, 0x0

    .line 1441
    .line 1442
    const/16 v50, 0x0

    .line 1443
    .line 1444
    const/16 v51, 0x0

    .line 1445
    .line 1446
    invoke-direct/range {v44 .. v53}, Ldhk;-><init>(Ldhe;Ldhl;Ldhg;Ldhb;Ldhd;Ldhb;Ldhb;Ldhb;Ldhb;)V

    .line 1447
    .line 1448
    .line 1449
    move-object/from16 v0, v44

    .line 1450
    .line 1451
    goto :goto_22

    .line 1452
    :cond_3d
    move-object/from16 v0, v19

    .line 1453
    .line 1454
    :goto_22
    const/4 v2, 0x1

    .line 1455
    iput-boolean v2, v0, Ldhk;->j:Z

    .line 1456
    .line 1457
    move-object/from16 v19, v0

    .line 1458
    .line 1459
    :cond_3e
    new-instance v0, Ldii;

    .line 1460
    .line 1461
    move-object v2, v1

    .line 1462
    move-object v1, v7

    .line 1463
    move-object v3, v11

    .line 1464
    move-wide v4, v14

    .line 1465
    move-object/from16 v11, v19

    .line 1466
    .line 1467
    move/from16 v6, v20

    .line 1468
    .line 1469
    move/from16 v12, v21

    .line 1470
    .line 1471
    move/from16 v13, v22

    .line 1472
    .line 1473
    move/from16 v14, v23

    .line 1474
    .line 1475
    move/from16 v17, v24

    .line 1476
    .line 1477
    move/from16 v18, v25

    .line 1478
    .line 1479
    move/from16 v15, v26

    .line 1480
    .line 1481
    move/from16 v16, v27

    .line 1482
    .line 1483
    move/from16 v24, v28

    .line 1484
    .line 1485
    move-object/from16 v25, v29

    .line 1486
    .line 1487
    move-object/from16 v26, v30

    .line 1488
    .line 1489
    move/from16 v22, v31

    .line 1490
    .line 1491
    move/from16 v27, v32

    .line 1492
    .line 1493
    move-object/from16 v19, v33

    .line 1494
    .line 1495
    move-object/from16 v20, v34

    .line 1496
    .line 1497
    move-object/from16 v23, v35

    .line 1498
    .line 1499
    move-object/from16 v21, v8

    .line 1500
    .line 1501
    move-wide/from16 v7, v41

    .line 1502
    .line 1503
    invoke-direct/range {v0 .. v27}, Ldii;-><init>(Ljava/util/List;Ldec;Ljava/lang/String;JIJLjava/lang/String;Ljava/util/List;Ldhk;IIIFFFFLdhj;Lcsv;Ljava/util/List;ILdhb;ZLdir;Lmbk;I)V

    .line 1504
    .line 1505
    .line 1506
    return-object v0

    .line 1507
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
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

    .line 1508
    .line 1509
    .line 1510
    .line 1511
    .line 1512
    .line 1513
    .line 1514
    .line 1515
    .line 1516
    .line 1517
    .line 1518
    .line 1519
    .line 1520
    .line 1521
    .line 1522
    .line 1523
    .line 1524
    .line 1525
    .line 1526
    .line 1527
    .line 1528
    .line 1529
    .line 1530
    .line 1531
    .line 1532
    .line 1533
    .line 1534
    .line 1535
    .line 1536
    .line 1537
    .line 1538
    .line 1539
    .line 1540
    .line 1541
    .line 1542
    .line 1543
    .line 1544
    .line 1545
    .line 1546
    .line 1547
    .line 1548
    .line 1549
    .line 1550
    .line 1551
    .line 1552
    .line 1553
    .line 1554
    .line 1555
    .line 1556
    .line 1557
    .line 1558
    .line 1559
    .line 1560
    .line 1561
    :sswitch_data_0
    .sparse-switch
        0x150bf015 -> :sswitch_4
        0x17b08feb -> :sswitch_3
        0x3e12275f -> :sswitch_2
        0x5237c863 -> :sswitch_1
        0x5279bda1 -> :sswitch_0
    .end sparse-switch

    .line 1562
    .line 1563
    .line 1564
    .line 1565
    .line 1566
    .line 1567
    .line 1568
    .line 1569
    .line 1570
    .line 1571
    .line 1572
    .line 1573
    .line 1574
    .line 1575
    .line 1576
    .line 1577
    .line 1578
    .line 1579
    .line 1580
    .line 1581
    .line 1582
    .line 1583
    :array_0
    .array-data 4
        0x1
        0x2
        0x3
        0x4
        0x5
        0x6
        0x7
    .end array-data
.end method
