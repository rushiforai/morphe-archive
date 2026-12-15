.class public final Ldgk;
.super Ldfy;
.source "PG"


# instance fields
.field public e:Ljava/util/List;

.field private final f:Ldhy;

.field private final g:Landroid/graphics/Path;

.field private h:Landroid/graphics/Path;

.field private i:Landroid/graphics/Path;


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Ldfy;-><init>(Ljava/util/List;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ldhy;

    .line 5
    .line 6
    invoke-direct {p1}, Ldhy;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Ldgk;->f:Ldhy;

    .line 10
    .line 11
    new-instance p1, Landroid/graphics/Path;

    .line 12
    .line 13
    invoke-direct {p1}, Landroid/graphics/Path;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Ldgk;->g:Landroid/graphics/Path;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final bridge synthetic f(Ldko;F)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v1, Ldko;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v2, Ldhy;

    .line 8
    .line 9
    iget-object v3, v1, Ldko;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v3, Ldhy;

    .line 12
    .line 13
    if-nez v3, :cond_0

    .line 14
    .line 15
    move-object v4, v2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move-object v4, v3

    .line 18
    :goto_0
    iget-object v5, v0, Ldgk;->f:Ldhy;

    .line 19
    .line 20
    iget-object v6, v5, Ldhy;->b:Landroid/graphics/PointF;

    .line 21
    .line 22
    if-nez v6, :cond_1

    .line 23
    .line 24
    new-instance v6, Landroid/graphics/PointF;

    .line 25
    .line 26
    invoke-direct {v6}, Landroid/graphics/PointF;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v6, v5, Ldhy;->b:Landroid/graphics/PointF;

    .line 30
    .line 31
    :cond_1
    iget-boolean v6, v2, Ldhy;->c:Z

    .line 32
    .line 33
    if-nez v6, :cond_2

    .line 34
    .line 35
    iget-boolean v6, v4, Ldhy;->c:Z

    .line 36
    .line 37
    if-nez v6, :cond_2

    .line 38
    .line 39
    const/4 v6, 0x0

    .line 40
    goto :goto_1

    .line 41
    :cond_2
    const/4 v6, 0x1

    .line 42
    :goto_1
    iput-boolean v6, v5, Ldhy;->c:Z

    .line 43
    .line 44
    iget-object v6, v2, Ldhy;->a:Ljava/util/List;

    .line 45
    .line 46
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 47
    .line 48
    .line 49
    move-result v9

    .line 50
    iget-object v10, v4, Ldhy;->a:Ljava/util/List;

    .line 51
    .line 52
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result v11

    .line 56
    if-eq v9, v11, :cond_3

    .line 57
    .line 58
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 59
    .line 60
    .line 61
    move-result v9

    .line 62
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 63
    .line 64
    .line 65
    move-result v11

    .line 66
    new-instance v12, Ljava/lang/StringBuilder;

    .line 67
    .line 68
    const-string v13, "Curves must have the same number of control points. Shape 1: "

    .line 69
    .line 70
    invoke-direct {v12, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v12, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    const-string v9, "\tShape 2: "

    .line 77
    .line 78
    invoke-virtual {v12, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v9

    .line 88
    invoke-static {v9}, Ldkf;->a(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    :cond_3
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 92
    .line 93
    .line 94
    move-result v9

    .line 95
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 96
    .line 97
    .line 98
    move-result v11

    .line 99
    invoke-static {v9, v11}, Ljava/lang/Math;->min(II)I

    .line 100
    .line 101
    .line 102
    move-result v9

    .line 103
    iget-object v11, v5, Ldhy;->a:Ljava/util/List;

    .line 104
    .line 105
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 106
    .line 107
    .line 108
    move-result v12

    .line 109
    if-ge v12, v9, :cond_4

    .line 110
    .line 111
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 112
    .line 113
    .line 114
    move-result v12

    .line 115
    :goto_2
    if-ge v12, v9, :cond_5

    .line 116
    .line 117
    new-instance v13, Ldgs;

    .line 118
    .line 119
    invoke-direct {v13}, Ldgs;-><init>()V

    .line 120
    .line 121
    .line 122
    invoke-interface {v11, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    add-int/lit8 v12, v12, 0x1

    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_4
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 129
    .line 130
    .line 131
    move-result v12

    .line 132
    if-le v12, v9, :cond_5

    .line 133
    .line 134
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 135
    .line 136
    .line 137
    move-result v12

    .line 138
    add-int/lit8 v12, v12, -0x1

    .line 139
    .line 140
    :goto_3
    if-lt v12, v9, :cond_5

    .line 141
    .line 142
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 143
    .line 144
    .line 145
    move-result v13

    .line 146
    add-int/lit8 v13, v13, -0x1

    .line 147
    .line 148
    invoke-interface {v11, v13}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    add-int/lit8 v12, v12, -0x1

    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_5
    iget-object v9, v2, Ldhy;->b:Landroid/graphics/PointF;

    .line 155
    .line 156
    iget-object v4, v4, Ldhy;->b:Landroid/graphics/PointF;

    .line 157
    .line 158
    iget v12, v9, Landroid/graphics/PointF;->x:F

    .line 159
    .line 160
    iget v13, v4, Landroid/graphics/PointF;->x:F

    .line 161
    .line 162
    sget v14, Ldki;->a:I

    .line 163
    .line 164
    sub-float/2addr v13, v12

    .line 165
    mul-float v13, v13, p2

    .line 166
    .line 167
    add-float/2addr v12, v13

    .line 168
    iget v9, v9, Landroid/graphics/PointF;->y:F

    .line 169
    .line 170
    iget v4, v4, Landroid/graphics/PointF;->y:F

    .line 171
    .line 172
    sub-float/2addr v4, v9

    .line 173
    mul-float v4, v4, p2

    .line 174
    .line 175
    add-float/2addr v9, v4

    .line 176
    invoke-virtual {v5, v12, v9}, Ldhy;->a(FF)V

    .line 177
    .line 178
    .line 179
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 180
    .line 181
    .line 182
    move-result v4

    .line 183
    add-int/lit8 v4, v4, -0x1

    .line 184
    .line 185
    :goto_4
    if-ltz v4, :cond_6

    .line 186
    .line 187
    invoke-interface {v6, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v9

    .line 191
    check-cast v9, Ldgs;

    .line 192
    .line 193
    invoke-interface {v10, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v12

    .line 197
    check-cast v12, Ldgs;

    .line 198
    .line 199
    iget-object v13, v9, Ldgs;->a:Landroid/graphics/PointF;

    .line 200
    .line 201
    iget-object v14, v9, Ldgs;->b:Landroid/graphics/PointF;

    .line 202
    .line 203
    iget-object v9, v9, Ldgs;->c:Landroid/graphics/PointF;

    .line 204
    .line 205
    iget-object v15, v12, Ldgs;->a:Landroid/graphics/PointF;

    .line 206
    .line 207
    iget-object v7, v12, Ldgs;->b:Landroid/graphics/PointF;

    .line 208
    .line 209
    iget-object v12, v12, Ldgs;->c:Landroid/graphics/PointF;

    .line 210
    .line 211
    invoke-interface {v11, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v16

    .line 215
    move-object/from16 v8, v16

    .line 216
    .line 217
    check-cast v8, Ldgs;

    .line 218
    .line 219
    move-object/from16 v16, v5

    .line 220
    .line 221
    iget v5, v13, Landroid/graphics/PointF;->x:F

    .line 222
    .line 223
    move/from16 v17, v5

    .line 224
    .line 225
    iget v5, v15, Landroid/graphics/PointF;->x:F

    .line 226
    .line 227
    sub-float v5, v5, v17

    .line 228
    .line 229
    mul-float v5, v5, p2

    .line 230
    .line 231
    add-float v5, v17, v5

    .line 232
    .line 233
    iget v13, v13, Landroid/graphics/PointF;->y:F

    .line 234
    .line 235
    iget v15, v15, Landroid/graphics/PointF;->y:F

    .line 236
    .line 237
    sub-float/2addr v15, v13

    .line 238
    mul-float v15, v15, p2

    .line 239
    .line 240
    add-float/2addr v13, v15

    .line 241
    invoke-virtual {v8, v5, v13}, Ldgs;->a(FF)V

    .line 242
    .line 243
    .line 244
    invoke-interface {v11, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v5

    .line 248
    check-cast v5, Ldgs;

    .line 249
    .line 250
    iget v8, v14, Landroid/graphics/PointF;->x:F

    .line 251
    .line 252
    iget v13, v7, Landroid/graphics/PointF;->x:F

    .line 253
    .line 254
    sub-float/2addr v13, v8

    .line 255
    mul-float v13, v13, p2

    .line 256
    .line 257
    add-float/2addr v8, v13

    .line 258
    iget v13, v14, Landroid/graphics/PointF;->y:F

    .line 259
    .line 260
    iget v7, v7, Landroid/graphics/PointF;->y:F

    .line 261
    .line 262
    sub-float/2addr v7, v13

    .line 263
    mul-float v7, v7, p2

    .line 264
    .line 265
    add-float/2addr v13, v7

    .line 266
    invoke-virtual {v5, v8, v13}, Ldgs;->b(FF)V

    .line 267
    .line 268
    .line 269
    invoke-interface {v11, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v5

    .line 273
    check-cast v5, Ldgs;

    .line 274
    .line 275
    iget v7, v9, Landroid/graphics/PointF;->x:F

    .line 276
    .line 277
    iget v8, v12, Landroid/graphics/PointF;->x:F

    .line 278
    .line 279
    sub-float/2addr v8, v7

    .line 280
    mul-float v8, v8, p2

    .line 281
    .line 282
    add-float/2addr v7, v8

    .line 283
    iget v8, v9, Landroid/graphics/PointF;->y:F

    .line 284
    .line 285
    iget v9, v12, Landroid/graphics/PointF;->y:F

    .line 286
    .line 287
    sub-float/2addr v9, v8

    .line 288
    mul-float v9, v9, p2

    .line 289
    .line 290
    add-float/2addr v8, v9

    .line 291
    invoke-virtual {v5, v7, v8}, Ldgs;->c(FF)V

    .line 292
    .line 293
    .line 294
    add-int/lit8 v4, v4, -0x1

    .line 295
    .line 296
    move-object/from16 v5, v16

    .line 297
    .line 298
    goto :goto_4

    .line 299
    :cond_6
    move-object/from16 v16, v5

    .line 300
    .line 301
    iget-object v4, v0, Ldgk;->e:Ljava/util/List;

    .line 302
    .line 303
    if-eqz v4, :cond_1a

    .line 304
    .line 305
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 306
    .line 307
    .line 308
    move-result v4

    .line 309
    add-int/lit8 v4, v4, -0x1

    .line 310
    .line 311
    move-object/from16 v5, v16

    .line 312
    .line 313
    :goto_5
    if-ltz v4, :cond_19

    .line 314
    .line 315
    iget-object v6, v0, Ldgk;->e:Ljava/util/List;

    .line 316
    .line 317
    invoke-interface {v6, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v6

    .line 321
    check-cast v6, Ldfp;

    .line 322
    .line 323
    iget-object v7, v5, Ldhy;->a:Ljava/util/List;

    .line 324
    .line 325
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 326
    .line 327
    .line 328
    move-result v8

    .line 329
    const/4 v9, 0x2

    .line 330
    if-le v8, v9, :cond_18

    .line 331
    .line 332
    iget-object v8, v6, Ldfp;->a:Ldfy;

    .line 333
    .line 334
    invoke-virtual {v8}, Ldfy;->e()Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    move-result-object v8

    .line 338
    check-cast v8, Ljava/lang/Float;

    .line 339
    .line 340
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 341
    .line 342
    .line 343
    move-result v8

    .line 344
    const/4 v9, 0x0

    .line 345
    cmpl-float v10, v8, v9

    .line 346
    .line 347
    if-eqz v10, :cond_18

    .line 348
    .line 349
    iget-boolean v10, v5, Ldhy;->c:Z

    .line 350
    .line 351
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 352
    .line 353
    .line 354
    move-result v11

    .line 355
    add-int/lit8 v11, v11, -0x1

    .line 356
    .line 357
    const/4 v12, 0x0

    .line 358
    :goto_6
    if-ltz v11, :cond_c

    .line 359
    .line 360
    invoke-interface {v7, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v13

    .line 364
    check-cast v13, Ldgs;

    .line 365
    .line 366
    add-int/lit8 v14, v11, -0x1

    .line 367
    .line 368
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 369
    .line 370
    .line 371
    move-result v15

    .line 372
    invoke-static {v14, v15}, Ldfp;->a(II)I

    .line 373
    .line 374
    .line 375
    move-result v16

    .line 376
    mul-int v16, v16, v15

    .line 377
    .line 378
    sub-int v15, v14, v16

    .line 379
    .line 380
    invoke-interface {v7, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v15

    .line 384
    check-cast v15, Ldgs;

    .line 385
    .line 386
    if-nez v11, :cond_7

    .line 387
    .line 388
    if-nez v10, :cond_7

    .line 389
    .line 390
    iget-object v9, v5, Ldhy;->b:Landroid/graphics/PointF;

    .line 391
    .line 392
    goto :goto_7

    .line 393
    :cond_7
    iget-object v9, v15, Ldgs;->c:Landroid/graphics/PointF;

    .line 394
    .line 395
    :goto_7
    if-nez v11, :cond_8

    .line 396
    .line 397
    if-nez v10, :cond_8

    .line 398
    .line 399
    move-object v15, v9

    .line 400
    goto :goto_8

    .line 401
    :cond_8
    iget-object v15, v15, Ldgs;->b:Landroid/graphics/PointF;

    .line 402
    .line 403
    :goto_8
    iget-object v13, v13, Ldgs;->a:Landroid/graphics/PointF;

    .line 404
    .line 405
    move/from16 v17, v4

    .line 406
    .line 407
    iget-boolean v4, v5, Ldhy;->c:Z

    .line 408
    .line 409
    if-nez v4, :cond_a

    .line 410
    .line 411
    if-eqz v11, :cond_9

    .line 412
    .line 413
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 414
    .line 415
    .line 416
    move-result v4

    .line 417
    add-int/lit8 v4, v4, -0x1

    .line 418
    .line 419
    if-ne v11, v4, :cond_a

    .line 420
    .line 421
    :cond_9
    const/4 v4, 0x1

    .line 422
    goto :goto_9

    .line 423
    :cond_a
    const/4 v4, 0x0

    .line 424
    :goto_9
    invoke-virtual {v15, v9}, Landroid/graphics/PointF;->equals(Ljava/lang/Object;)Z

    .line 425
    .line 426
    .line 427
    move-result v11

    .line 428
    if-eqz v11, :cond_b

    .line 429
    .line 430
    invoke-virtual {v13, v9}, Landroid/graphics/PointF;->equals(Ljava/lang/Object;)Z

    .line 431
    .line 432
    .line 433
    move-result v9

    .line 434
    if-eqz v9, :cond_b

    .line 435
    .line 436
    if-nez v4, :cond_b

    .line 437
    .line 438
    add-int/lit8 v12, v12, 0x2

    .line 439
    .line 440
    goto :goto_a

    .line 441
    :cond_b
    add-int/lit8 v12, v12, 0x1

    .line 442
    .line 443
    :goto_a
    move v11, v14

    .line 444
    move/from16 v4, v17

    .line 445
    .line 446
    goto :goto_6

    .line 447
    :cond_c
    move/from16 v17, v4

    .line 448
    .line 449
    iget-object v4, v6, Ldfp;->b:Ldhy;

    .line 450
    .line 451
    if-eqz v4, :cond_d

    .line 452
    .line 453
    iget-object v4, v4, Ldhy;->a:Ljava/util/List;

    .line 454
    .line 455
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 456
    .line 457
    .line 458
    move-result v4

    .line 459
    if-ne v4, v12, :cond_d

    .line 460
    .line 461
    const/4 v12, 0x0

    .line 462
    goto :goto_c

    .line 463
    :cond_d
    new-instance v4, Ljava/util/ArrayList;

    .line 464
    .line 465
    invoke-direct {v4, v12}, Ljava/util/ArrayList;-><init>(I)V

    .line 466
    .line 467
    .line 468
    const/4 v9, 0x0

    .line 469
    :goto_b
    if-ge v9, v12, :cond_e

    .line 470
    .line 471
    new-instance v11, Ldgs;

    .line 472
    .line 473
    invoke-direct {v11}, Ldgs;-><init>()V

    .line 474
    .line 475
    .line 476
    invoke-interface {v4, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 477
    .line 478
    .line 479
    add-int/lit8 v9, v9, 0x1

    .line 480
    .line 481
    goto :goto_b

    .line 482
    :cond_e
    new-instance v9, Ldhy;

    .line 483
    .line 484
    new-instance v11, Landroid/graphics/PointF;

    .line 485
    .line 486
    const/4 v12, 0x0

    .line 487
    invoke-direct {v11, v12, v12}, Landroid/graphics/PointF;-><init>(FF)V

    .line 488
    .line 489
    .line 490
    const/4 v12, 0x0

    .line 491
    invoke-direct {v9, v11, v12, v4}, Ldhy;-><init>(Landroid/graphics/PointF;ZLjava/util/List;)V

    .line 492
    .line 493
    .line 494
    iput-object v9, v6, Ldfp;->b:Ldhy;

    .line 495
    .line 496
    :goto_c
    iget-object v4, v6, Ldfp;->b:Ldhy;

    .line 497
    .line 498
    iput-boolean v10, v4, Ldhy;->c:Z

    .line 499
    .line 500
    iget-object v6, v5, Ldhy;->b:Landroid/graphics/PointF;

    .line 501
    .line 502
    iget v6, v6, Landroid/graphics/PointF;->x:F

    .line 503
    .line 504
    iget-object v9, v5, Ldhy;->b:Landroid/graphics/PointF;

    .line 505
    .line 506
    iget v9, v9, Landroid/graphics/PointF;->y:F

    .line 507
    .line 508
    invoke-virtual {v4, v6, v9}, Ldhy;->a(FF)V

    .line 509
    .line 510
    .line 511
    iget-object v6, v4, Ldhy;->a:Ljava/util/List;

    .line 512
    .line 513
    iget-boolean v9, v5, Ldhy;->c:Z

    .line 514
    .line 515
    move v10, v12

    .line 516
    move v11, v10

    .line 517
    :goto_d
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 518
    .line 519
    .line 520
    move-result v13

    .line 521
    if-ge v10, v13, :cond_17

    .line 522
    .line 523
    add-int/lit8 v13, v11, 0x1

    .line 524
    .line 525
    add-int/lit8 v14, v11, -0x1

    .line 526
    .line 527
    invoke-interface {v7, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 528
    .line 529
    .line 530
    move-result-object v15

    .line 531
    check-cast v15, Ldgs;

    .line 532
    .line 533
    add-int/lit8 v12, v10, -0x1

    .line 534
    .line 535
    move/from16 v16, v8

    .line 536
    .line 537
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 538
    .line 539
    .line 540
    move-result v8

    .line 541
    invoke-static {v12, v8}, Ldfp;->a(II)I

    .line 542
    .line 543
    .line 544
    move-result v18

    .line 545
    mul-int v18, v18, v8

    .line 546
    .line 547
    sub-int v12, v12, v18

    .line 548
    .line 549
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v8

    .line 553
    check-cast v8, Ldgs;

    .line 554
    .line 555
    add-int/lit8 v12, v10, -0x2

    .line 556
    .line 557
    move/from16 v18, v9

    .line 558
    .line 559
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 560
    .line 561
    .line 562
    move-result v9

    .line 563
    invoke-static {v12, v9}, Ldfp;->a(II)I

    .line 564
    .line 565
    .line 566
    move-result v19

    .line 567
    mul-int v19, v19, v9

    .line 568
    .line 569
    sub-int v12, v12, v19

    .line 570
    .line 571
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v9

    .line 575
    check-cast v9, Ldgs;

    .line 576
    .line 577
    if-nez v10, :cond_10

    .line 578
    .line 579
    if-nez v18, :cond_f

    .line 580
    .line 581
    iget-object v10, v5, Ldhy;->b:Landroid/graphics/PointF;

    .line 582
    .line 583
    move-object v12, v10

    .line 584
    const/4 v10, 0x0

    .line 585
    goto :goto_e

    .line 586
    :cond_f
    const/4 v10, 0x0

    .line 587
    :cond_10
    iget-object v12, v8, Ldgs;->c:Landroid/graphics/PointF;

    .line 588
    .line 589
    :goto_e
    if-nez v10, :cond_12

    .line 590
    .line 591
    if-nez v18, :cond_11

    .line 592
    .line 593
    move-object/from16 v19, v7

    .line 594
    .line 595
    move-object v7, v12

    .line 596
    const/4 v10, 0x0

    .line 597
    goto :goto_f

    .line 598
    :cond_11
    const/4 v10, 0x0

    .line 599
    :cond_12
    move-object/from16 v19, v7

    .line 600
    .line 601
    iget-object v7, v8, Ldgs;->b:Landroid/graphics/PointF;

    .line 602
    .line 603
    :goto_f
    iget-object v1, v15, Ldgs;->a:Landroid/graphics/PointF;

    .line 604
    .line 605
    iget-object v9, v9, Ldgs;->c:Landroid/graphics/PointF;

    .line 606
    .line 607
    iget-object v15, v15, Ldgs;->c:Landroid/graphics/PointF;

    .line 608
    .line 609
    move-object/from16 v20, v3

    .line 610
    .line 611
    iget-boolean v3, v5, Ldhy;->c:Z

    .line 612
    .line 613
    if-nez v3, :cond_14

    .line 614
    .line 615
    if-eqz v10, :cond_13

    .line 616
    .line 617
    invoke-interface/range {v19 .. v19}, Ljava/util/List;->size()I

    .line 618
    .line 619
    .line 620
    move-result v3

    .line 621
    add-int/lit8 v3, v3, -0x1

    .line 622
    .line 623
    if-ne v10, v3, :cond_14

    .line 624
    .line 625
    :cond_13
    const/4 v3, 0x1

    .line 626
    goto :goto_10

    .line 627
    :cond_14
    const/4 v3, 0x0

    .line 628
    :goto_10
    invoke-virtual {v7, v12}, Landroid/graphics/PointF;->equals(Ljava/lang/Object;)Z

    .line 629
    .line 630
    .line 631
    move-result v7

    .line 632
    if-eqz v7, :cond_16

    .line 633
    .line 634
    invoke-virtual {v1, v12}, Landroid/graphics/PointF;->equals(Ljava/lang/Object;)Z

    .line 635
    .line 636
    .line 637
    move-result v7

    .line 638
    if-eqz v7, :cond_16

    .line 639
    .line 640
    if-nez v3, :cond_16

    .line 641
    .line 642
    iget v1, v12, Landroid/graphics/PointF;->x:F

    .line 643
    .line 644
    iget v3, v9, Landroid/graphics/PointF;->x:F

    .line 645
    .line 646
    sub-float/2addr v1, v3

    .line 647
    iget v3, v12, Landroid/graphics/PointF;->y:F

    .line 648
    .line 649
    iget v7, v9, Landroid/graphics/PointF;->y:F

    .line 650
    .line 651
    sub-float/2addr v3, v7

    .line 652
    iget v7, v15, Landroid/graphics/PointF;->x:F

    .line 653
    .line 654
    iget v8, v12, Landroid/graphics/PointF;->x:F

    .line 655
    .line 656
    sub-float/2addr v7, v8

    .line 657
    iget v8, v15, Landroid/graphics/PointF;->y:F

    .line 658
    .line 659
    move-object/from16 v21, v5

    .line 660
    .line 661
    iget v5, v12, Landroid/graphics/PointF;->y:F

    .line 662
    .line 663
    sub-float/2addr v8, v5

    .line 664
    move-object v5, v2

    .line 665
    float-to-double v1, v1

    .line 666
    move-object/from16 v22, v4

    .line 667
    .line 668
    float-to-double v3, v3

    .line 669
    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->hypot(DD)D

    .line 670
    .line 671
    .line 672
    move-result-wide v1

    .line 673
    double-to-float v1, v1

    .line 674
    float-to-double v2, v7

    .line 675
    float-to-double v7, v8

    .line 676
    invoke-static {v2, v3, v7, v8}, Ljava/lang/Math;->hypot(DD)D

    .line 677
    .line 678
    .line 679
    move-result-wide v2

    .line 680
    double-to-float v2, v2

    .line 681
    div-float v8, v16, v1

    .line 682
    .line 683
    div-float v1, v16, v2

    .line 684
    .line 685
    const/high16 v2, 0x3f000000    # 0.5f

    .line 686
    .line 687
    invoke-static {v8, v2}, Ljava/lang/Math;->min(FF)F

    .line 688
    .line 689
    .line 690
    move-result v3

    .line 691
    invoke-static {v1, v2}, Ljava/lang/Math;->min(FF)F

    .line 692
    .line 693
    .line 694
    move-result v1

    .line 695
    iget v2, v12, Landroid/graphics/PointF;->x:F

    .line 696
    .line 697
    iget v4, v9, Landroid/graphics/PointF;->x:F

    .line 698
    .line 699
    iget v7, v12, Landroid/graphics/PointF;->x:F

    .line 700
    .line 701
    sub-float/2addr v4, v7

    .line 702
    mul-float/2addr v4, v3

    .line 703
    add-float/2addr v2, v4

    .line 704
    iget v4, v12, Landroid/graphics/PointF;->y:F

    .line 705
    .line 706
    iget v7, v9, Landroid/graphics/PointF;->y:F

    .line 707
    .line 708
    iget v8, v12, Landroid/graphics/PointF;->y:F

    .line 709
    .line 710
    sub-float/2addr v7, v8

    .line 711
    mul-float/2addr v7, v3

    .line 712
    add-float/2addr v4, v7

    .line 713
    iget v3, v12, Landroid/graphics/PointF;->x:F

    .line 714
    .line 715
    iget v7, v15, Landroid/graphics/PointF;->x:F

    .line 716
    .line 717
    iget v8, v12, Landroid/graphics/PointF;->x:F

    .line 718
    .line 719
    sub-float/2addr v7, v8

    .line 720
    mul-float/2addr v7, v1

    .line 721
    add-float/2addr v3, v7

    .line 722
    iget v7, v12, Landroid/graphics/PointF;->y:F

    .line 723
    .line 724
    iget v8, v15, Landroid/graphics/PointF;->y:F

    .line 725
    .line 726
    iget v9, v12, Landroid/graphics/PointF;->y:F

    .line 727
    .line 728
    sub-float/2addr v8, v9

    .line 729
    mul-float/2addr v8, v1

    .line 730
    add-float/2addr v7, v8

    .line 731
    iget v1, v12, Landroid/graphics/PointF;->x:F

    .line 732
    .line 733
    sub-float v1, v2, v1

    .line 734
    .line 735
    iget v8, v12, Landroid/graphics/PointF;->y:F

    .line 736
    .line 737
    sub-float v8, v4, v8

    .line 738
    .line 739
    iget v9, v12, Landroid/graphics/PointF;->x:F

    .line 740
    .line 741
    sub-float v9, v3, v9

    .line 742
    .line 743
    iget v12, v12, Landroid/graphics/PointF;->y:F

    .line 744
    .line 745
    sub-float v12, v7, v12

    .line 746
    .line 747
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 748
    .line 749
    .line 750
    move-result v15

    .line 751
    invoke-static {v14, v15}, Ldfp;->a(II)I

    .line 752
    .line 753
    .line 754
    move-result v23

    .line 755
    mul-int v23, v23, v15

    .line 756
    .line 757
    sub-int v14, v14, v23

    .line 758
    .line 759
    invoke-interface {v6, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 760
    .line 761
    .line 762
    move-result-object v14

    .line 763
    check-cast v14, Ldgs;

    .line 764
    .line 765
    invoke-interface {v6, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    move-result-object v15

    .line 769
    check-cast v15, Ldgs;

    .line 770
    .line 771
    invoke-virtual {v14, v2, v4}, Ldgs;->b(FF)V

    .line 772
    .line 773
    .line 774
    invoke-virtual {v14, v2, v4}, Ldgs;->c(FF)V

    .line 775
    .line 776
    .line 777
    move-object/from16 v14, v22

    .line 778
    .line 779
    if-nez v10, :cond_15

    .line 780
    .line 781
    invoke-virtual {v14, v2, v4}, Ldhy;->a(FF)V

    .line 782
    .line 783
    .line 784
    :cond_15
    const v22, 0x3f0d4952    # 0.5519f

    .line 785
    .line 786
    .line 787
    mul-float v12, v12, v22

    .line 788
    .line 789
    mul-float v9, v9, v22

    .line 790
    .line 791
    mul-float v8, v8, v22

    .line 792
    .line 793
    mul-float v1, v1, v22

    .line 794
    .line 795
    sub-float v12, v7, v12

    .line 796
    .line 797
    sub-float v9, v3, v9

    .line 798
    .line 799
    sub-float/2addr v4, v8

    .line 800
    sub-float/2addr v2, v1

    .line 801
    invoke-virtual {v15, v2, v4}, Ldgs;->a(FF)V

    .line 802
    .line 803
    .line 804
    invoke-interface {v6, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 805
    .line 806
    .line 807
    move-result-object v1

    .line 808
    check-cast v1, Ldgs;

    .line 809
    .line 810
    invoke-virtual {v15, v9, v12}, Ldgs;->b(FF)V

    .line 811
    .line 812
    .line 813
    invoke-virtual {v15, v3, v7}, Ldgs;->c(FF)V

    .line 814
    .line 815
    .line 816
    invoke-virtual {v1, v3, v7}, Ldgs;->a(FF)V

    .line 817
    .line 818
    .line 819
    add-int/lit8 v11, v11, 0x2

    .line 820
    .line 821
    move-object/from16 v22, v14

    .line 822
    .line 823
    goto :goto_11

    .line 824
    :cond_16
    move-object/from16 v22, v4

    .line 825
    .line 826
    move-object/from16 v21, v5

    .line 827
    .line 828
    move-object v5, v2

    .line 829
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 830
    .line 831
    .line 832
    move-result v2

    .line 833
    invoke-static {v14, v2}, Ldfp;->a(II)I

    .line 834
    .line 835
    .line 836
    move-result v3

    .line 837
    mul-int/2addr v3, v2

    .line 838
    sub-int/2addr v14, v3

    .line 839
    invoke-interface {v6, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 840
    .line 841
    .line 842
    move-result-object v2

    .line 843
    check-cast v2, Ldgs;

    .line 844
    .line 845
    invoke-interface {v6, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 846
    .line 847
    .line 848
    move-result-object v3

    .line 849
    check-cast v3, Ldgs;

    .line 850
    .line 851
    iget-object v4, v8, Ldgs;->b:Landroid/graphics/PointF;

    .line 852
    .line 853
    iget v7, v4, Landroid/graphics/PointF;->x:F

    .line 854
    .line 855
    iget v4, v4, Landroid/graphics/PointF;->y:F

    .line 856
    .line 857
    invoke-virtual {v2, v7, v4}, Ldgs;->b(FF)V

    .line 858
    .line 859
    .line 860
    iget-object v4, v8, Ldgs;->c:Landroid/graphics/PointF;

    .line 861
    .line 862
    iget v7, v4, Landroid/graphics/PointF;->x:F

    .line 863
    .line 864
    iget v4, v4, Landroid/graphics/PointF;->y:F

    .line 865
    .line 866
    invoke-virtual {v2, v7, v4}, Ldgs;->c(FF)V

    .line 867
    .line 868
    .line 869
    iget v2, v1, Landroid/graphics/PointF;->x:F

    .line 870
    .line 871
    iget v1, v1, Landroid/graphics/PointF;->y:F

    .line 872
    .line 873
    invoke-virtual {v3, v2, v1}, Ldgs;->a(FF)V

    .line 874
    .line 875
    .line 876
    move v11, v13

    .line 877
    :goto_11
    add-int/lit8 v10, v10, 0x1

    .line 878
    .line 879
    move-object v2, v5

    .line 880
    move/from16 v8, v16

    .line 881
    .line 882
    move/from16 v9, v18

    .line 883
    .line 884
    move-object/from16 v7, v19

    .line 885
    .line 886
    move-object/from16 v3, v20

    .line 887
    .line 888
    move-object/from16 v5, v21

    .line 889
    .line 890
    move-object/from16 v4, v22

    .line 891
    .line 892
    goto/16 :goto_d

    .line 893
    .line 894
    :cond_17
    move-object v5, v2

    .line 895
    move-object/from16 v20, v3

    .line 896
    .line 897
    move-object/from16 v22, v4

    .line 898
    .line 899
    move-object/from16 v21, v22

    .line 900
    .line 901
    goto :goto_12

    .line 902
    :cond_18
    move-object/from16 v20, v3

    .line 903
    .line 904
    move/from16 v17, v4

    .line 905
    .line 906
    move-object/from16 v21, v5

    .line 907
    .line 908
    move-object v5, v2

    .line 909
    :goto_12
    add-int/lit8 v4, v17, -0x1

    .line 910
    .line 911
    move-object v2, v5

    .line 912
    move-object/from16 v3, v20

    .line 913
    .line 914
    move-object/from16 v5, v21

    .line 915
    .line 916
    goto/16 :goto_5

    .line 917
    .line 918
    :cond_19
    move-object/from16 v21, v5

    .line 919
    .line 920
    move-object/from16 v1, v21

    .line 921
    .line 922
    move-object/from16 v20, v3

    .line 923
    .line 924
    move-object v5, v2

    .line 925
    goto :goto_13

    .line 926
    :cond_1a
    move-object/from16 v1, v16

    .line 927
    .line 928
    move-object v5, v2

    .line 929
    move-object/from16 v20, v3

    .line 930
    .line 931
    :goto_13
    iget-object v2, v0, Ldgk;->g:Landroid/graphics/Path;

    .line 932
    .line 933
    invoke-static {v1, v2}, Ldki;->c(Ldhy;Landroid/graphics/Path;)V

    .line 934
    .line 935
    .line 936
    iget-object v1, v0, Ldgk;->d:Ldkq;

    .line 937
    .line 938
    if-eqz v1, :cond_1e

    .line 939
    .line 940
    iget-object v1, v0, Ldgk;->h:Landroid/graphics/Path;

    .line 941
    .line 942
    if-nez v1, :cond_1b

    .line 943
    .line 944
    new-instance v1, Landroid/graphics/Path;

    .line 945
    .line 946
    invoke-direct {v1}, Landroid/graphics/Path;-><init>()V

    .line 947
    .line 948
    .line 949
    iput-object v1, v0, Ldgk;->h:Landroid/graphics/Path;

    .line 950
    .line 951
    new-instance v1, Landroid/graphics/Path;

    .line 952
    .line 953
    invoke-direct {v1}, Landroid/graphics/Path;-><init>()V

    .line 954
    .line 955
    .line 956
    iput-object v1, v0, Ldgk;->i:Landroid/graphics/Path;

    .line 957
    .line 958
    :cond_1b
    iget-object v1, v0, Ldgk;->h:Landroid/graphics/Path;

    .line 959
    .line 960
    invoke-static {v5, v1}, Ldki;->c(Ldhy;Landroid/graphics/Path;)V

    .line 961
    .line 962
    .line 963
    if-eqz v20, :cond_1c

    .line 964
    .line 965
    iget-object v1, v0, Ldgk;->i:Landroid/graphics/Path;

    .line 966
    .line 967
    move-object/from16 v3, v20

    .line 968
    .line 969
    invoke-static {v3, v1}, Ldki;->c(Ldhy;Landroid/graphics/Path;)V

    .line 970
    .line 971
    .line 972
    goto :goto_14

    .line 973
    :cond_1c
    move-object/from16 v3, v20

    .line 974
    .line 975
    :goto_14
    iget-object v4, v0, Ldgk;->d:Ldkq;

    .line 976
    .line 977
    move-object/from16 v1, p1

    .line 978
    .line 979
    iget v5, v1, Ldko;->g:F

    .line 980
    .line 981
    iget-object v1, v1, Ldko;->h:Ljava/lang/Float;

    .line 982
    .line 983
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 984
    .line 985
    .line 986
    move-result v6

    .line 987
    iget-object v7, v0, Ldgk;->h:Landroid/graphics/Path;

    .line 988
    .line 989
    if-nez v3, :cond_1d

    .line 990
    .line 991
    move-object v8, v7

    .line 992
    goto :goto_15

    .line 993
    :cond_1d
    iget-object v1, v0, Ldgk;->i:Landroid/graphics/Path;

    .line 994
    .line 995
    move-object v8, v1

    .line 996
    :goto_15
    invoke-virtual {v0}, Ldfy;->c()F

    .line 997
    .line 998
    .line 999
    move-result v10

    .line 1000
    iget v11, v0, Ldfy;->c:F

    .line 1001
    .line 1002
    move/from16 v9, p2

    .line 1003
    .line 1004
    invoke-virtual/range {v4 .. v11}, Ldkq;->b(FFLjava/lang/Object;Ljava/lang/Object;FFF)Ljava/lang/Object;

    .line 1005
    .line 1006
    .line 1007
    move-result-object v0

    .line 1008
    move-object v2, v0

    .line 1009
    check-cast v2, Landroid/graphics/Path;

    .line 1010
    .line 1011
    :cond_1e
    return-object v2
.end method
