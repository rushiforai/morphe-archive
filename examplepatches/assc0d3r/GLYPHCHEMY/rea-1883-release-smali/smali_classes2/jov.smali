.class public final Ljov;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final d:Lxhg;


# instance fields
.field public final a:Landroid/util/SparseArray;

.field public final b:Ljava/util/List;

.field public final c:Lwyx;

.field private final e:Ljava/util/HashMap;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/ocr/VisionTextProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljov;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Laaqf;)V
    .locals 31

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Landroid/util/SparseArray;

    .line 7
    .line 8
    invoke-direct {v1}, Landroid/util/SparseArray;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object v1, v0, Ljov;->a:Landroid/util/SparseArray;

    .line 12
    .line 13
    new-instance v1, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v1, v0, Ljov;->b:Ljava/util/List;

    .line 19
    .line 20
    new-instance v1, Ljava/util/HashMap;

    .line 21
    .line 22
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v1, v0, Ljov;->e:Ljava/util/HashMap;

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    move v2, v1

    .line 29
    move v3, v2

    .line 30
    :goto_0
    invoke-virtual/range {p1 .. p1}, Laaqf;->a()Ljava/util/List;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    const/4 v5, 0x1

    .line 39
    if-ge v2, v4, :cond_13

    .line 40
    .line 41
    invoke-virtual/range {p1 .. p1}, Laaqf;->a()Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    check-cast v4, Laatv;

    .line 50
    .line 51
    iget-object v6, v0, Ljov;->b:Ljava/util/List;

    .line 52
    .line 53
    iget-object v7, v4, Laatu;->b:Landroid/graphics/Rect;

    .line 54
    .line 55
    invoke-virtual {v4}, Laatu;->b()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v8

    .line 59
    new-instance v9, Ljos;

    .line 60
    .line 61
    invoke-direct {v9, v2, v7, v8}, Ljos;-><init>(ILandroid/graphics/Rect;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    invoke-interface {v6, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move v6, v1

    .line 68
    :goto_1
    invoke-virtual {v4}, Laatv;->a()Ljava/util/List;

    .line 69
    .line 70
    .line 71
    move-result-object v7

    .line 72
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 73
    .line 74
    .line 75
    move-result v7

    .line 76
    if-ge v6, v7, :cond_12

    .line 77
    .line 78
    invoke-virtual {v4}, Laatv;->a()Ljava/util/List;

    .line 79
    .line 80
    .line 81
    move-result-object v7

    .line 82
    invoke-interface {v7, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v7

    .line 86
    check-cast v7, Laatt;

    .line 87
    .line 88
    iget v8, v7, Laatt;->a:F

    .line 89
    .line 90
    iget-object v9, v7, Laatu;->d:Ljava/lang/String;

    .line 91
    .line 92
    iget-object v10, v0, Ljov;->e:Ljava/util/HashMap;

    .line 93
    .line 94
    invoke-virtual {v10, v9}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    check-cast v10, Ljava/lang/Integer;

    .line 99
    .line 100
    iget-object v11, v0, Ljov;->e:Ljava/util/HashMap;

    .line 101
    .line 102
    if-eqz v10, :cond_0

    .line 103
    .line 104
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 105
    .line 106
    .line 107
    move-result v10

    .line 108
    add-int/2addr v10, v5

    .line 109
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 110
    .line 111
    .line 112
    move-result-object v10

    .line 113
    invoke-virtual {v11, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_0
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 118
    .line 119
    .line 120
    move-result-object v10

    .line 121
    invoke-virtual {v11, v9, v10}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    :goto_2
    invoke-virtual {v7}, Laatt;->a()Ljava/util/List;

    .line 125
    .line 126
    .line 127
    move-result-object v7

    .line 128
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 129
    .line 130
    .line 131
    move-result-object v7

    .line 132
    :goto_3
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 133
    .line 134
    .line 135
    move-result v9

    .line 136
    if-eqz v9, :cond_11

    .line 137
    .line 138
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v9

    .line 142
    check-cast v9, Laatu;

    .line 143
    .line 144
    iget-object v10, v9, Laatu;->c:[Landroid/graphics/Point;

    .line 145
    .line 146
    invoke-static {v10}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    invoke-virtual {v9}, Laatu;->b()Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v9

    .line 154
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 155
    .line 156
    .line 157
    move-result v11

    .line 158
    const-string v13, "create"

    .line 159
    .line 160
    const-string v14, "com/google/android/apps/inputmethod/libs/search/ocr/TextSelectionWordDataHelper"

    .line 161
    .line 162
    const/4 v15, 0x4

    .line 163
    const-string v12, "TextSelectionWordDataHelper.java"

    .line 164
    .line 165
    if-eq v11, v15, :cond_1

    .line 166
    .line 167
    sget-object v9, Ljou;->a:Lxhg;

    .line 168
    .line 169
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    check-cast v9, Lxhd;

    .line 174
    .line 175
    const/16 v11, 0x1b

    .line 176
    .line 177
    invoke-interface {v9, v14, v13, v11, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v9

    .line 181
    check-cast v9, Lxhd;

    .line 182
    .line 183
    const-string v11, "Corner points does not equal to 4. cornerPoints: %s"

    .line 184
    .line 185
    invoke-interface {v9, v11, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    move v5, v6

    .line 189
    goto/16 :goto_7

    .line 190
    .line 191
    :cond_1
    invoke-interface {v10, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v11

    .line 195
    check-cast v11, Landroid/graphics/Point;

    .line 196
    .line 197
    invoke-interface {v10, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v17

    .line 201
    move/from16 v18, v15

    .line 202
    .line 203
    move-object/from16 v15, v17

    .line 204
    .line 205
    check-cast v15, Landroid/graphics/Point;

    .line 206
    .line 207
    const/4 v1, 0x2

    .line 208
    invoke-interface {v10, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v19

    .line 212
    move-object/from16 v1, v19

    .line 213
    .line 214
    check-cast v1, Landroid/graphics/Point;

    .line 215
    .line 216
    const/4 v5, 0x3

    .line 217
    invoke-interface {v10, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v21

    .line 221
    move-object/from16 v5, v21

    .line 222
    .line 223
    check-cast v5, Landroid/graphics/Point;

    .line 224
    .line 225
    invoke-static {v11, v15}, Ljou;->a(Landroid/graphics/Point;Landroid/graphics/Point;)D

    .line 226
    .line 227
    .line 228
    move-result-wide v23

    .line 229
    invoke-static {v15, v1}, Ljou;->a(Landroid/graphics/Point;Landroid/graphics/Point;)D

    .line 230
    .line 231
    .line 232
    move-result-wide v25

    .line 233
    invoke-static {v1, v5}, Ljou;->a(Landroid/graphics/Point;Landroid/graphics/Point;)D

    .line 234
    .line 235
    .line 236
    move-result-wide v27

    .line 237
    invoke-static {v5, v11}, Ljou;->a(Landroid/graphics/Point;Landroid/graphics/Point;)D

    .line 238
    .line 239
    .line 240
    move-result-wide v29

    .line 241
    cmpl-double v21, v23, v27

    .line 242
    .line 243
    if-nez v21, :cond_f

    .line 244
    .line 245
    cmpl-double v21, v25, v29

    .line 246
    .line 247
    if-nez v21, :cond_f

    .line 248
    .line 249
    invoke-static {v11, v15, v1}, Ljou;->b(Landroid/graphics/Point;Landroid/graphics/Point;Landroid/graphics/Point;)V

    .line 250
    .line 251
    .line 252
    invoke-static {v15, v1, v5}, Ljou;->b(Landroid/graphics/Point;Landroid/graphics/Point;Landroid/graphics/Point;)V

    .line 253
    .line 254
    .line 255
    invoke-static {v1, v5, v11}, Ljou;->b(Landroid/graphics/Point;Landroid/graphics/Point;Landroid/graphics/Point;)V

    .line 256
    .line 257
    .line 258
    invoke-static {v5, v11, v15}, Ljou;->b(Landroid/graphics/Point;Landroid/graphics/Point;Landroid/graphics/Point;)V

    .line 259
    .line 260
    .line 261
    new-instance v1, Lpzg;

    .line 262
    .line 263
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 264
    .line 265
    .line 266
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 267
    .line 268
    .line 269
    move-result-object v5

    .line 270
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object v5

    .line 274
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    const-string v11, "R"

    .line 279
    .line 280
    invoke-virtual {v11, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object v5

    .line 284
    invoke-virtual {v1, v5}, Lpzg;->b(Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    const-string v5, ""

    .line 288
    .line 289
    iput-object v5, v1, Lpzg;->b:Ljava/lang/String;

    .line 290
    .line 291
    iput-object v5, v1, Lpzg;->c:Ljava/lang/String;

    .line 292
    .line 293
    const/4 v5, 0x0

    .line 294
    invoke-virtual {v1, v5}, Lpzg;->a(F)V

    .line 295
    .line 296
    .line 297
    const/4 v5, -0x1

    .line 298
    invoke-virtual {v1, v5}, Lpzg;->e(I)V

    .line 299
    .line 300
    .line 301
    invoke-virtual {v1, v5}, Lpzg;->c(I)V

    .line 302
    .line 303
    .line 304
    invoke-virtual {v1, v5}, Lpzg;->d(I)V

    .line 305
    .line 306
    .line 307
    const/4 v11, 0x1

    .line 308
    iput v11, v1, Lpzg;->j:I

    .line 309
    .line 310
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object v12

    .line 314
    invoke-virtual {v1, v12}, Lpzg;->b(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v1, v3}, Lpzg;->e(I)V

    .line 318
    .line 319
    .line 320
    iput-object v9, v1, Lpzg;->b:Ljava/lang/String;

    .line 321
    .line 322
    const-string v9, " "

    .line 323
    .line 324
    iput-object v9, v1, Lpzg;->c:Ljava/lang/String;

    .line 325
    .line 326
    invoke-virtual {v1, v8}, Lpzg;->a(F)V

    .line 327
    .line 328
    .line 329
    const/4 v9, 0x0

    .line 330
    invoke-interface {v10, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object v12

    .line 334
    check-cast v12, Landroid/graphics/Point;

    .line 335
    .line 336
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v13

    .line 340
    check-cast v13, Landroid/graphics/Point;

    .line 341
    .line 342
    const/4 v11, 0x2

    .line 343
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v14

    .line 347
    check-cast v14, Landroid/graphics/Point;

    .line 348
    .line 349
    const/4 v11, 0x3

    .line 350
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v10

    .line 354
    check-cast v10, Landroid/graphics/Point;

    .line 355
    .line 356
    invoke-static {v12, v13}, Ljou;->a(Landroid/graphics/Point;Landroid/graphics/Point;)D

    .line 357
    .line 358
    .line 359
    move-result-wide v15

    .line 360
    invoke-static {v13, v14}, Ljou;->a(Landroid/graphics/Point;Landroid/graphics/Point;)D

    .line 361
    .line 362
    .line 363
    move-result-wide v21

    .line 364
    iget v11, v12, Landroid/graphics/Point;->x:I

    .line 365
    .line 366
    iget v12, v14, Landroid/graphics/Point;->x:I

    .line 367
    .line 368
    add-int/2addr v11, v12

    .line 369
    iget v12, v13, Landroid/graphics/Point;->y:I

    .line 370
    .line 371
    iget v10, v10, Landroid/graphics/Point;->y:I

    .line 372
    .line 373
    add-int/2addr v12, v10

    .line 374
    const-wide/high16 v13, 0x4000000000000000L    # 2.0

    .line 375
    .line 376
    div-double/2addr v15, v13

    .line 377
    int-to-float v10, v11

    .line 378
    const/high16 v11, 0x40000000    # 2.0f

    .line 379
    .line 380
    div-float/2addr v10, v11

    .line 381
    float-to-double v9, v10

    .line 382
    sub-double v23, v9, v15

    .line 383
    .line 384
    move-wide/from16 v25, v13

    .line 385
    .line 386
    invoke-static/range {v23 .. v24}, Ljava/lang/Math;->floor(D)D

    .line 387
    .line 388
    .line 389
    move-result-wide v13

    .line 390
    double-to-int v13, v13

    .line 391
    div-double v21, v21, v25

    .line 392
    .line 393
    int-to-float v12, v12

    .line 394
    div-float/2addr v12, v11

    .line 395
    float-to-double v11, v12

    .line 396
    sub-double v23, v11, v21

    .line 397
    .line 398
    move/from16 v25, v6

    .line 399
    .line 400
    invoke-static/range {v23 .. v24}, Ljava/lang/Math;->floor(D)D

    .line 401
    .line 402
    .line 403
    move-result-wide v5

    .line 404
    double-to-int v5, v5

    .line 405
    add-double/2addr v9, v15

    .line 406
    invoke-static {v9, v10}, Ljava/lang/Math;->ceil(D)D

    .line 407
    .line 408
    .line 409
    move-result-wide v9

    .line 410
    double-to-int v6, v9

    .line 411
    add-double v11, v11, v21

    .line 412
    .line 413
    invoke-static {v11, v12}, Ljava/lang/Math;->ceil(D)D

    .line 414
    .line 415
    .line 416
    move-result-wide v9

    .line 417
    double-to-int v9, v9

    .line 418
    new-instance v10, Landroid/graphics/Rect;

    .line 419
    .line 420
    invoke-direct {v10, v13, v5, v6, v9}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 421
    .line 422
    .line 423
    iput-object v10, v1, Lpzg;->d:Landroid/graphics/Rect;

    .line 424
    .line 425
    move/from16 v5, v25

    .line 426
    .line 427
    invoke-virtual {v1, v5}, Lpzg;->c(I)V

    .line 428
    .line 429
    .line 430
    invoke-virtual {v1, v2}, Lpzg;->d(I)V

    .line 431
    .line 432
    .line 433
    const/4 v11, 0x2

    .line 434
    iput v11, v1, Lpzg;->j:I

    .line 435
    .line 436
    iget-byte v6, v1, Lpzg;->i:B

    .line 437
    .line 438
    const/16 v9, 0xf

    .line 439
    .line 440
    if-ne v6, v9, :cond_5

    .line 441
    .line 442
    iget-object v6, v1, Lpzg;->a:Ljava/lang/String;

    .line 443
    .line 444
    if-eqz v6, :cond_5

    .line 445
    .line 446
    iget-object v9, v1, Lpzg;->b:Ljava/lang/String;

    .line 447
    .line 448
    if-eqz v9, :cond_5

    .line 449
    .line 450
    iget-object v10, v1, Lpzg;->c:Ljava/lang/String;

    .line 451
    .line 452
    if-eqz v10, :cond_5

    .line 453
    .line 454
    iget-object v11, v1, Lpzg;->d:Landroid/graphics/Rect;

    .line 455
    .line 456
    if-eqz v11, :cond_5

    .line 457
    .line 458
    new-instance v21, Lpzh;

    .line 459
    .line 460
    iget v12, v1, Lpzg;->e:F

    .line 461
    .line 462
    iget v13, v1, Lpzg;->f:I

    .line 463
    .line 464
    iget v15, v1, Lpzg;->g:I

    .line 465
    .line 466
    iget v1, v1, Lpzg;->h:I

    .line 467
    .line 468
    move/from16 v29, v1

    .line 469
    .line 470
    move-object/from16 v22, v6

    .line 471
    .line 472
    move-object/from16 v23, v9

    .line 473
    .line 474
    move-object/from16 v24, v10

    .line 475
    .line 476
    move-object/from16 v25, v11

    .line 477
    .line 478
    move/from16 v26, v12

    .line 479
    .line 480
    move/from16 v27, v13

    .line 481
    .line 482
    move/from16 v28, v15

    .line 483
    .line 484
    invoke-direct/range {v21 .. v29}, Lpzh;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/graphics/Rect;FIII)V

    .line 485
    .line 486
    .line 487
    move-object/from16 v12, v21

    .line 488
    .line 489
    iget-object v1, v12, Lpzh;->a:Ljava/lang/String;

    .line 490
    .line 491
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 492
    .line 493
    .line 494
    move-result v1

    .line 495
    const/16 v19, 0x1

    .line 496
    .line 497
    xor-int/lit8 v1, v1, 0x1

    .line 498
    .line 499
    invoke-static {v1}, Lwcs;->bt(Z)V

    .line 500
    .line 501
    .line 502
    iget v1, v12, Lpzh;->f:I

    .line 503
    .line 504
    const/4 v14, -0x1

    .line 505
    if-eq v1, v14, :cond_2

    .line 506
    .line 507
    const/4 v1, 0x1

    .line 508
    goto :goto_4

    .line 509
    :cond_2
    const/4 v1, 0x0

    .line 510
    :goto_4
    invoke-static {v1}, Lwcs;->bt(Z)V

    .line 511
    .line 512
    .line 513
    iget v1, v12, Lpzh;->g:I

    .line 514
    .line 515
    if-eq v1, v14, :cond_3

    .line 516
    .line 517
    const/4 v1, 0x1

    .line 518
    goto :goto_5

    .line 519
    :cond_3
    const/4 v1, 0x0

    .line 520
    :goto_5
    invoke-static {v1}, Lwcs;->bt(Z)V

    .line 521
    .line 522
    .line 523
    iget v1, v12, Lpzh;->h:I

    .line 524
    .line 525
    if-eq v1, v14, :cond_4

    .line 526
    .line 527
    const/4 v1, 0x1

    .line 528
    goto :goto_6

    .line 529
    :cond_4
    const/4 v1, 0x0

    .line 530
    :goto_6
    invoke-static {v1}, Lwcs;->bt(Z)V

    .line 531
    .line 532
    .line 533
    goto/16 :goto_8

    .line 534
    .line 535
    :cond_5
    new-instance v0, Ljava/lang/StringBuilder;

    .line 536
    .line 537
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 538
    .line 539
    .line 540
    iget-object v2, v1, Lpzg;->a:Ljava/lang/String;

    .line 541
    .line 542
    if-nez v2, :cond_6

    .line 543
    .line 544
    const-string v2, " id"

    .line 545
    .line 546
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 547
    .line 548
    .line 549
    :cond_6
    iget-object v2, v1, Lpzg;->b:Ljava/lang/String;

    .line 550
    .line 551
    if-nez v2, :cond_7

    .line 552
    .line 553
    const-string v2, " text"

    .line 554
    .line 555
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 556
    .line 557
    .line 558
    :cond_7
    iget-object v2, v1, Lpzg;->c:Ljava/lang/String;

    .line 559
    .line 560
    if-nez v2, :cond_8

    .line 561
    .line 562
    const-string v2, " textSeparator"

    .line 563
    .line 564
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 565
    .line 566
    .line 567
    :cond_8
    iget-object v2, v1, Lpzg;->d:Landroid/graphics/Rect;

    .line 568
    .line 569
    if-nez v2, :cond_9

    .line 570
    .line 571
    const-string v2, " boundingBox"

    .line 572
    .line 573
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 574
    .line 575
    .line 576
    :cond_9
    iget-byte v2, v1, Lpzg;->i:B

    .line 577
    .line 578
    const/16 v19, 0x1

    .line 579
    .line 580
    and-int/lit8 v2, v2, 0x1

    .line 581
    .line 582
    if-nez v2, :cond_a

    .line 583
    .line 584
    const-string v2, " angle"

    .line 585
    .line 586
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 587
    .line 588
    .line 589
    :cond_a
    iget-byte v2, v1, Lpzg;->i:B

    .line 590
    .line 591
    const/16 v20, 0x2

    .line 592
    .line 593
    and-int/lit8 v2, v2, 0x2

    .line 594
    .line 595
    if-nez v2, :cond_b

    .line 596
    .line 597
    const-string v2, " selectionOrder"

    .line 598
    .line 599
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 600
    .line 601
    .line 602
    :cond_b
    iget-byte v2, v1, Lpzg;->i:B

    .line 603
    .line 604
    and-int/lit8 v2, v2, 0x4

    .line 605
    .line 606
    if-nez v2, :cond_c

    .line 607
    .line 608
    const-string v2, " lineIndex"

    .line 609
    .line 610
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 611
    .line 612
    .line 613
    :cond_c
    iget-byte v2, v1, Lpzg;->i:B

    .line 614
    .line 615
    and-int/lit8 v2, v2, 0x8

    .line 616
    .line 617
    if-nez v2, :cond_d

    .line 618
    .line 619
    const-string v2, " paragraphIndex"

    .line 620
    .line 621
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 622
    .line 623
    .line 624
    :cond_d
    iget v1, v1, Lpzg;->j:I

    .line 625
    .line 626
    if-nez v1, :cond_e

    .line 627
    .line 628
    const-string v1, " paragraphWritingDirection"

    .line 629
    .line 630
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 631
    .line 632
    .line 633
    :cond_e
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 634
    .line 635
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    const-string v2, "Missing required properties:"

    .line 640
    .line 641
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 642
    .line 643
    .line 644
    move-result-object v0

    .line 645
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 646
    .line 647
    .line 648
    throw v1

    .line 649
    :cond_f
    move v5, v6

    .line 650
    sget-object v1, Ljou;->a:Lxhg;

    .line 651
    .line 652
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 653
    .line 654
    .line 655
    move-result-object v1

    .line 656
    check-cast v1, Lxhd;

    .line 657
    .line 658
    const/16 v6, 0x20

    .line 659
    .line 660
    invoke-interface {v1, v14, v13, v6, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 661
    .line 662
    .line 663
    move-result-object v1

    .line 664
    check-cast v1, Lxhd;

    .line 665
    .line 666
    const-string v6, "It\'s not a rectangle. cornerPoints: %s"

    .line 667
    .line 668
    invoke-interface {v1, v6, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 669
    .line 670
    .line 671
    :goto_7
    const/4 v12, 0x0

    .line 672
    :goto_8
    if-nez v12, :cond_10

    .line 673
    .line 674
    sget-object v1, Ljov;->d:Lxhg;

    .line 675
    .line 676
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 677
    .line 678
    .line 679
    move-result-object v1

    .line 680
    check-cast v1, Lxhd;

    .line 681
    .line 682
    const/16 v6, 0x43

    .line 683
    .line 684
    const-string v9, "VisionTextProcessor.java"

    .line 685
    .line 686
    const-string v10, "com/google/android/apps/inputmethod/libs/search/ocr/VisionTextProcessor"

    .line 687
    .line 688
    const-string v11, "<init>"

    .line 689
    .line 690
    invoke-interface {v1, v10, v11, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 691
    .line 692
    .line 693
    move-result-object v1

    .line 694
    check-cast v1, Lxhd;

    .line 695
    .line 696
    const-string v6, "Cannot create TextSelectionData structure."

    .line 697
    .line 698
    invoke-interface {v1, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 699
    .line 700
    .line 701
    goto :goto_9

    .line 702
    :cond_10
    iget-object v1, v0, Ljov;->a:Landroid/util/SparseArray;

    .line 703
    .line 704
    invoke-virtual {v1, v3, v12}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 705
    .line 706
    .line 707
    add-int/lit8 v3, v3, 0x1

    .line 708
    .line 709
    :goto_9
    move v6, v5

    .line 710
    const/4 v1, 0x0

    .line 711
    const/4 v5, 0x1

    .line 712
    goto/16 :goto_3

    .line 713
    .line 714
    :cond_11
    move v5, v6

    .line 715
    add-int/lit8 v6, v5, 0x1

    .line 716
    .line 717
    const/4 v1, 0x0

    .line 718
    const/4 v5, 0x1

    .line 719
    goto/16 :goto_1

    .line 720
    .line 721
    :cond_12
    add-int/lit8 v2, v2, 0x1

    .line 722
    .line 723
    const/4 v1, 0x0

    .line 724
    goto/16 :goto_0

    .line 725
    .line 726
    :cond_13
    iget-object v1, v0, Ljov;->e:Ljava/util/HashMap;

    .line 727
    .line 728
    invoke-virtual {v1}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 729
    .line 730
    .line 731
    move-result-object v1

    .line 732
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 733
    .line 734
    .line 735
    move-result-object v1

    .line 736
    invoke-static {}, Lj$/util/Comparator$-CC;->reverseOrder()Ljava/util/Comparator;

    .line 737
    .line 738
    .line 739
    move-result-object v2

    .line 740
    invoke-static {v2}, Lj$/util/Map$Entry$-CC;->comparingByValue(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 741
    .line 742
    .line 743
    move-result-object v2

    .line 744
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 745
    .line 746
    .line 747
    move-result-object v1

    .line 748
    new-instance v2, Ljqh;

    .line 749
    .line 750
    const/4 v11, 0x1

    .line 751
    invoke-direct {v2, v11}, Ljqh;-><init>(I)V

    .line 752
    .line 753
    .line 754
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 755
    .line 756
    .line 757
    move-result-object v1

    .line 758
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 759
    .line 760
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 761
    .line 762
    .line 763
    move-result-object v1

    .line 764
    check-cast v1, Lwyx;

    .line 765
    .line 766
    iput-object v1, v0, Ljov;->c:Lwyx;

    .line 767
    .line 768
    return-void
.end method
