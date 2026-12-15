.class final Laom;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lawj;


# instance fields
.field private final a:Lya;


# direct methods
.method public constructor <init>(Lya;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lya;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, p1, v1}, Lya;-><init>(Lya;[B)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Laom;->a:Lya;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 29

    .line 1
    const-string v0, "K"

    .line 2
    .line 3
    const-string v1, "72/1"

    .line 4
    .line 5
    const-string v2, "2"

    .line 6
    .line 7
    const-string v3, "1"

    .line 8
    .line 9
    const-string v4, "T"

    .line 10
    .line 11
    const-string v5, "Incorrect image format of the input image proxy: "

    .line 12
    .line 13
    :try_start_0
    move-object/from16 v6, p1

    .line 14
    .line 15
    check-cast v6, Laol;

    .line 16
    .line 17
    iget-object v6, v6, Laol;->a:Lawk;

    .line 18
    .line 19
    iget v10, v6, Lawk;->c:I

    .line 20
    .line 21
    const/16 v7, 0x23

    .line 22
    .line 23
    const/4 v8, 0x2

    .line 24
    const/4 v9, 0x0

    .line 25
    if-eq v10, v7, :cond_7

    .line 26
    .line 27
    const/16 v0, 0x100

    .line 28
    .line 29
    if-eq v10, v0, :cond_0

    .line 30
    .line 31
    const/16 v0, 0x1005

    .line 32
    .line 33
    if-eq v10, v0, :cond_0

    .line 34
    .line 35
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 36
    .line 37
    const-string v1, "Unexpected format: "

    .line 38
    .line 39
    invoke-static {v10, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    throw v0

    .line 47
    :cond_0
    move-object/from16 v0, p0

    .line 48
    .line 49
    iget-object v0, v0, Laom;->a:Lya;

    .line 50
    .line 51
    iget-object v1, v6, Lawk;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v1, Lamm;

    .line 54
    .line 55
    iget-object v0, v0, Lya;->a:Ljava/lang/Object;

    .line 56
    .line 57
    if-nez v0, :cond_1

    .line 58
    .line 59
    invoke-interface {v1}, Lamm;->h()[Laml;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    aget-object v0, v0, v9

    .line 64
    .line 65
    invoke-interface {v0}, Laml;->c()Ljava/nio/ByteBuffer;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 70
    .line 71
    .line 72
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    new-array v1, v1, [B

    .line 77
    .line 78
    invoke-virtual {v0, v1}, Ljava/nio/ByteBuffer;->get([B)Ljava/nio/ByteBuffer;

    .line 79
    .line 80
    .line 81
    goto :goto_3

    .line 82
    :cond_1
    invoke-interface {v1}, Lamm;->h()[Laml;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    aget-object v0, v0, v9

    .line 87
    .line 88
    invoke-interface {v0}, Laml;->c()Ljava/nio/ByteBuffer;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    new-array v2, v1, [B

    .line 100
    .line 101
    invoke-virtual {v0, v2}, Ljava/nio/ByteBuffer;->get([B)Ljava/nio/ByteBuffer;

    .line 102
    .line 103
    .line 104
    move v3, v8

    .line 105
    :goto_0
    add-int/lit8 v4, v3, 0x4

    .line 106
    .line 107
    const/4 v5, -0x1

    .line 108
    if-gt v4, v1, :cond_2

    .line 109
    .line 110
    aget-byte v4, v2, v3

    .line 111
    .line 112
    if-ne v4, v5, :cond_2

    .line 113
    .line 114
    add-int/lit8 v4, v3, 0x1

    .line 115
    .line 116
    aget-byte v4, v2, v4

    .line 117
    .line 118
    const/16 v5, -0x26

    .line 119
    .line 120
    if-eq v4, v5, :cond_4

    .line 121
    .line 122
    add-int/lit8 v4, v3, 0x2

    .line 123
    .line 124
    aget-byte v4, v2, v4

    .line 125
    .line 126
    and-int/lit16 v4, v4, 0xff

    .line 127
    .line 128
    add-int/lit8 v5, v3, 0x3

    .line 129
    .line 130
    aget-byte v5, v2, v5

    .line 131
    .line 132
    shl-int/lit8 v4, v4, 0x8

    .line 133
    .line 134
    and-int/lit16 v5, v5, 0xff

    .line 135
    .line 136
    or-int/2addr v4, v5

    .line 137
    add-int/2addr v4, v8

    .line 138
    add-int/2addr v3, v4

    .line 139
    goto :goto_0

    .line 140
    :cond_2
    :goto_1
    add-int/lit8 v3, v8, 0x1

    .line 141
    .line 142
    if-le v3, v1, :cond_3

    .line 143
    .line 144
    move v9, v5

    .line 145
    goto :goto_2

    .line 146
    :cond_3
    aget-byte v4, v2, v8

    .line 147
    .line 148
    if-ne v4, v5, :cond_6

    .line 149
    .line 150
    aget-byte v4, v2, v3

    .line 151
    .line 152
    const/16 v7, -0x28

    .line 153
    .line 154
    if-ne v4, v7, :cond_6

    .line 155
    .line 156
    move v9, v8

    .line 157
    :goto_2
    if-eq v9, v5, :cond_5

    .line 158
    .line 159
    :cond_4
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->limit()I

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    invoke-static {v2, v9, v0}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    :goto_3
    move-object v8, v1

    .line 168
    goto :goto_4

    .line 169
    :cond_5
    move-object v8, v2

    .line 170
    :goto_4
    iget-object v0, v6, Lawk;->b:Laty;

    .line 171
    .line 172
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    move-object v9, v0

    .line 177
    check-cast v9, Laty;

    .line 178
    .line 179
    iget-object v11, v6, Lawk;->d:Landroid/util/Size;

    .line 180
    .line 181
    iget-object v12, v6, Lawk;->e:Landroid/graphics/Rect;

    .line 182
    .line 183
    iget v13, v6, Lawk;->f:I

    .line 184
    .line 185
    iget-object v14, v6, Lawk;->g:Landroid/graphics/Matrix;

    .line 186
    .line 187
    iget-object v15, v6, Lawk;->h:Lapp;

    .line 188
    .line 189
    new-instance v7, Lawk;

    .line 190
    .line 191
    invoke-direct/range {v7 .. v15}, Lawk;-><init>(Ljava/lang/Object;Laty;ILandroid/util/Size;Landroid/graphics/Rect;ILandroid/graphics/Matrix;Lapp;)V

    .line 192
    .line 193
    .line 194
    goto/16 :goto_8

    .line 195
    .line 196
    :cond_6
    move v8, v3

    .line 197
    goto :goto_1

    .line 198
    :cond_7
    iget-object v10, v6, Lawk;->a:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast v10, Lamm;

    .line 201
    .line 202
    iget-object v11, v6, Lawk;->e:Landroid/graphics/Rect;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 203
    .line 204
    const/4 v12, 0x1

    .line 205
    :try_start_1
    move-object/from16 v13, p1

    .line 206
    .line 207
    check-cast v13, Laol;

    .line 208
    .line 209
    iget v13, v13, Laol;->b:I

    .line 210
    .line 211
    iget v14, v6, Lawk;->f:I

    .line 212
    .line 213
    invoke-interface {v10}, Lamm;->a()I

    .line 214
    .line 215
    .line 216
    move-result v15

    .line 217
    if-ne v15, v7, :cond_f

    .line 218
    .line 219
    invoke-interface {v10}, Lamm;->f()Ljava/util/List;

    .line 220
    .line 221
    .line 222
    move-result-object v5

    .line 223
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v7

    .line 227
    check-cast v7, Lajy;

    .line 228
    .line 229
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v15

    .line 233
    check-cast v15, Lajy;

    .line 234
    .line 235
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v5

    .line 239
    check-cast v5, Lajy;

    .line 240
    .line 241
    invoke-interface {v7}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 242
    .line 243
    .line 244
    move-result-object v16

    .line 245
    invoke-static/range {v16 .. v16}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v16

    .line 249
    move/from16 v17, v8

    .line 250
    .line 251
    move-object/from16 v8, v16

    .line 252
    .line 253
    check-cast v8, Ljava/nio/ByteBuffer;

    .line 254
    .line 255
    invoke-interface {v15}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 256
    .line 257
    .line 258
    move-result-object v16

    .line 259
    invoke-static/range {v16 .. v16}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v16

    .line 263
    move-object/from16 v12, v16

    .line 264
    .line 265
    check-cast v12, Ljava/nio/ByteBuffer;

    .line 266
    .line 267
    invoke-interface {v5}, Lajy;->c()Ljava/nio/ByteBuffer;

    .line 268
    .line 269
    .line 270
    move-result-object v16

    .line 271
    invoke-static/range {v16 .. v16}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v16

    .line 275
    move-object/from16 v9, v16

    .line 276
    .line 277
    check-cast v9, Ljava/nio/ByteBuffer;

    .line 278
    .line 279
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 280
    .line 281
    .line 282
    invoke-virtual {v12}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 283
    .line 284
    .line 285
    invoke-virtual {v9}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 286
    .line 287
    .line 288
    move-object/from16 v16, v5

    .line 289
    .line 290
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->remaining()I

    .line 291
    .line 292
    .line 293
    move-result v5

    .line 294
    invoke-interface {v10}, Lamm;->c()I

    .line 295
    .line 296
    .line 297
    move-result v18

    .line 298
    invoke-interface {v10}, Lamm;->b()I

    .line 299
    .line 300
    .line 301
    move-result v19

    .line 302
    mul-int v18, v18, v19

    .line 303
    .line 304
    div-int/lit8 v18, v18, 0x2

    .line 305
    .line 306
    move-object/from16 v19, v7

    .line 307
    .line 308
    add-int v7, v5, v18

    .line 309
    .line 310
    new-array v7, v7, [B

    .line 311
    .line 312
    move-object/from16 v26, v6

    .line 313
    .line 314
    move-object/from16 v18, v10

    .line 315
    .line 316
    move-object/from16 v20, v15

    .line 317
    .line 318
    const/4 v10, 0x0

    .line 319
    const/4 v15, 0x0

    .line 320
    :goto_5
    invoke-interface/range {v18 .. v18}, Lamm;->b()I

    .line 321
    .line 322
    .line 323
    move-result v6

    .line 324
    if-ge v10, v6, :cond_8

    .line 325
    .line 326
    invoke-interface/range {v18 .. v18}, Lamm;->c()I

    .line 327
    .line 328
    .line 329
    move-result v6

    .line 330
    invoke-virtual {v8, v7, v15, v6}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 331
    .line 332
    .line 333
    invoke-interface/range {v18 .. v18}, Lamm;->c()I

    .line 334
    .line 335
    .line 336
    move-result v6

    .line 337
    add-int/2addr v15, v6

    .line 338
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->position()I

    .line 339
    .line 340
    .line 341
    move-result v6

    .line 342
    invoke-interface/range {v18 .. v18}, Lamm;->c()I

    .line 343
    .line 344
    .line 345
    move-result v21

    .line 346
    sub-int v6, v6, v21

    .line 347
    .line 348
    invoke-interface/range {v19 .. v19}, Lajy;->b()I

    .line 349
    .line 350
    .line 351
    move-result v21

    .line 352
    add-int v6, v6, v21

    .line 353
    .line 354
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 355
    .line 356
    .line 357
    move-result v6

    .line 358
    invoke-virtual {v8, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 359
    .line 360
    .line 361
    add-int/lit8 v10, v10, 0x1

    .line 362
    .line 363
    goto :goto_5

    .line 364
    :cond_8
    invoke-interface/range {v18 .. v18}, Lamm;->b()I

    .line 365
    .line 366
    .line 367
    move-result v5

    .line 368
    div-int/lit8 v5, v5, 0x2

    .line 369
    .line 370
    invoke-interface/range {v18 .. v18}, Lamm;->c()I

    .line 371
    .line 372
    .line 373
    move-result v6

    .line 374
    div-int/lit8 v6, v6, 0x2

    .line 375
    .line 376
    invoke-interface/range {v16 .. v16}, Lajy;->b()I

    .line 377
    .line 378
    .line 379
    move-result v8

    .line 380
    invoke-interface/range {v20 .. v20}, Lajy;->b()I

    .line 381
    .line 382
    .line 383
    move-result v10

    .line 384
    invoke-interface/range {v16 .. v16}, Lajy;->a()I

    .line 385
    .line 386
    .line 387
    move-result v16

    .line 388
    invoke-interface/range {v20 .. v20}, Lajy;->a()I

    .line 389
    .line 390
    .line 391
    move-result v19

    .line 392
    move-object/from16 v21, v7

    .line 393
    .line 394
    new-array v7, v8, [B

    .line 395
    .line 396
    move/from16 v20, v15

    .line 397
    .line 398
    new-array v15, v10, [B

    .line 399
    .line 400
    move-object/from16 v27, v11

    .line 401
    .line 402
    const/4 v11, 0x0

    .line 403
    :goto_6
    if-ge v11, v5, :cond_a

    .line 404
    .line 405
    move/from16 v22, v5

    .line 406
    .line 407
    invoke-virtual {v9}, Ljava/nio/ByteBuffer;->remaining()I

    .line 408
    .line 409
    .line 410
    move-result v5

    .line 411
    invoke-static {v8, v5}, Ljava/lang/Math;->min(II)I

    .line 412
    .line 413
    .line 414
    move-result v5

    .line 415
    move/from16 v23, v8

    .line 416
    .line 417
    const/4 v8, 0x0

    .line 418
    invoke-virtual {v9, v7, v8, v5}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 419
    .line 420
    .line 421
    invoke-virtual {v12}, Ljava/nio/ByteBuffer;->remaining()I

    .line 422
    .line 423
    .line 424
    move-result v5

    .line 425
    invoke-static {v10, v5}, Ljava/lang/Math;->min(II)I

    .line 426
    .line 427
    .line 428
    move-result v5

    .line 429
    invoke-virtual {v12, v15, v8, v5}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 430
    .line 431
    .line 432
    move/from16 v24, v20

    .line 433
    .line 434
    const/4 v5, 0x0

    .line 435
    const/4 v8, 0x0

    .line 436
    const/16 v20, 0x0

    .line 437
    .line 438
    :goto_7
    if-ge v5, v6, :cond_9

    .line 439
    .line 440
    add-int/lit8 v25, v24, 0x1

    .line 441
    .line 442
    aget-byte v28, v7, v8

    .line 443
    .line 444
    aput-byte v28, v21, v24

    .line 445
    .line 446
    add-int/lit8 v24, v24, 0x2

    .line 447
    .line 448
    aget-byte v28, v15, v20

    .line 449
    .line 450
    aput-byte v28, v21, v25

    .line 451
    .line 452
    add-int v8, v8, v16

    .line 453
    .line 454
    add-int v20, v20, v19

    .line 455
    .line 456
    add-int/lit8 v5, v5, 0x1

    .line 457
    .line 458
    goto :goto_7

    .line 459
    :cond_9
    add-int/lit8 v11, v11, 0x1

    .line 460
    .line 461
    move/from16 v5, v22

    .line 462
    .line 463
    move/from16 v8, v23

    .line 464
    .line 465
    move/from16 v20, v24

    .line 466
    .line 467
    goto :goto_6

    .line 468
    :cond_a
    new-instance v20, Landroid/graphics/YuvImage;

    .line 469
    .line 470
    invoke-interface/range {v18 .. v18}, Lamm;->c()I

    .line 471
    .line 472
    .line 473
    move-result v23

    .line 474
    invoke-interface/range {v18 .. v18}, Lamm;->b()I

    .line 475
    .line 476
    .line 477
    move-result v24

    .line 478
    const/16 v25, 0x0

    .line 479
    .line 480
    const/16 v22, 0x11

    .line 481
    .line 482
    invoke-direct/range {v20 .. v25}, Landroid/graphics/YuvImage;-><init>([BIII[I)V

    .line 483
    .line 484
    .line 485
    move-object/from16 v5, v20

    .line 486
    .line 487
    new-instance v6, Ljava/io/ByteArrayOutputStream;

    .line 488
    .line 489
    invoke-direct {v6}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 490
    .line 491
    .line 492
    new-instance v7, Laue;

    .line 493
    .line 494
    sget-object v8, Laud;->b:Ljava/lang/String;

    .line 495
    .line 496
    new-instance v8, Lauc;

    .line 497
    .line 498
    sget-object v9, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 499
    .line 500
    invoke-direct {v8, v9}, Lauc;-><init>(Ljava/nio/ByteOrder;)V

    .line 501
    .line 502
    .line 503
    const-string v9, "Orientation"

    .line 504
    .line 505
    invoke-virtual {v8, v9, v3}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 506
    .line 507
    .line 508
    const-string v9, "XResolution"

    .line 509
    .line 510
    invoke-virtual {v8, v9, v1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    const-string v9, "YResolution"

    .line 514
    .line 515
    invoke-virtual {v8, v9, v1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 516
    .line 517
    .line 518
    const-string v1, "ResolutionUnit"

    .line 519
    .line 520
    invoke-virtual {v8, v1, v2}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 521
    .line 522
    .line 523
    const-string v1, "YCbCrPositioning"

    .line 524
    .line 525
    invoke-virtual {v8, v1, v3}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    const-string v1, "Make"

    .line 529
    .line 530
    sget-object v9, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 531
    .line 532
    invoke-virtual {v8, v1, v9}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    const-string v1, "Model"

    .line 536
    .line 537
    sget-object v9, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 538
    .line 539
    invoke-virtual {v8, v1, v9}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 540
    .line 541
    .line 542
    invoke-interface/range {v18 .. v18}, Lamm;->e()Lamg;

    .line 543
    .line 544
    .line 545
    move-result-object v1

    .line 546
    if-eqz v1, :cond_b

    .line 547
    .line 548
    invoke-interface/range {v18 .. v18}, Lamm;->e()Lamg;

    .line 549
    .line 550
    .line 551
    move-result-object v1

    .line 552
    invoke-interface {v1, v8}, Lamg;->e(Lauc;)V

    .line 553
    .line 554
    .line 555
    :cond_b
    invoke-virtual {v8, v14}, Lauc;->d(I)V

    .line 556
    .line 557
    .line 558
    invoke-interface/range {v18 .. v18}, Lamm;->c()I

    .line 559
    .line 560
    .line 561
    move-result v1

    .line 562
    const-string v9, "ImageWidth"

    .line 563
    .line 564
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 565
    .line 566
    .line 567
    move-result-object v1

    .line 568
    invoke-virtual {v8, v9, v1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 569
    .line 570
    .line 571
    invoke-interface/range {v18 .. v18}, Lamm;->b()I

    .line 572
    .line 573
    .line 574
    move-result v1

    .line 575
    const-string v9, "ImageLength"

    .line 576
    .line 577
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 578
    .line 579
    .line 580
    move-result-object v1

    .line 581
    invoke-virtual {v8, v9, v1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 582
    .line 583
    .line 584
    const-string v1, "0"

    .line 585
    .line 586
    const-string v9, "3"

    .line 587
    .line 588
    new-instance v10, Laub;

    .line 589
    .line 590
    invoke-direct {v10, v8}, Laub;-><init>(Lauc;)V

    .line 591
    .line 592
    .line 593
    invoke-static {v10}, Ljava/util/Collections;->list(Ljava/util/Enumeration;)Ljava/util/ArrayList;

    .line 594
    .line 595
    .line 596
    move-result-object v10

    .line 597
    const/4 v11, 0x1

    .line 598
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object v12

    .line 602
    check-cast v12, Ljava/util/Map;

    .line 603
    .line 604
    invoke-interface {v12}, Ljava/util/Map;->isEmpty()Z

    .line 605
    .line 606
    .line 607
    move-result v11

    .line 608
    if-nez v11, :cond_c

    .line 609
    .line 610
    const-string v11, "ExposureProgram"

    .line 611
    .line 612
    invoke-virtual {v8, v11, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 613
    .line 614
    .line 615
    const-string v11, "ExifVersion"

    .line 616
    .line 617
    const-string v12, "0230"

    .line 618
    .line 619
    invoke-virtual {v8, v11, v12, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 620
    .line 621
    .line 622
    const-string v11, "ComponentsConfiguration"

    .line 623
    .line 624
    sget-object v12, Laud;->b:Ljava/lang/String;

    .line 625
    .line 626
    invoke-virtual {v8, v11, v12, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 627
    .line 628
    .line 629
    const-string v11, "MeteringMode"

    .line 630
    .line 631
    invoke-virtual {v8, v11, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 632
    .line 633
    .line 634
    const-string v11, "LightSource"

    .line 635
    .line 636
    invoke-virtual {v8, v11, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 637
    .line 638
    .line 639
    const-string v11, "FlashpixVersion"

    .line 640
    .line 641
    const-string v12, "0100"

    .line 642
    .line 643
    invoke-virtual {v8, v11, v12, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 644
    .line 645
    .line 646
    const-string v11, "FocalPlaneResolutionUnit"

    .line 647
    .line 648
    invoke-virtual {v8, v11, v2, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 649
    .line 650
    .line 651
    const-string v2, "FileSource"

    .line 652
    .line 653
    invoke-virtual {v8, v2, v9, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 654
    .line 655
    .line 656
    const-string v2, "SceneType"

    .line 657
    .line 658
    invoke-virtual {v8, v2, v3, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 659
    .line 660
    .line 661
    const-string v2, "CustomRendered"

    .line 662
    .line 663
    invoke-virtual {v8, v2, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 664
    .line 665
    .line 666
    const-string v2, "SceneCaptureType"

    .line 667
    .line 668
    invoke-virtual {v8, v2, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 669
    .line 670
    .line 671
    const-string v2, "Contrast"

    .line 672
    .line 673
    invoke-virtual {v8, v2, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 674
    .line 675
    .line 676
    const-string v2, "Saturation"

    .line 677
    .line 678
    invoke-virtual {v8, v2, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 679
    .line 680
    .line 681
    const-string v2, "Sharpness"

    .line 682
    .line 683
    invoke-virtual {v8, v2, v1, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 684
    .line 685
    .line 686
    :cond_c
    move/from16 v1, v17

    .line 687
    .line 688
    invoke-interface {v10, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 689
    .line 690
    .line 691
    move-result-object v1

    .line 692
    check-cast v1, Ljava/util/Map;

    .line 693
    .line 694
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    .line 695
    .line 696
    .line 697
    move-result v1

    .line 698
    if-nez v1, :cond_d

    .line 699
    .line 700
    const-string v1, "GPSVersionID"

    .line 701
    .line 702
    const-string v2, "2300"

    .line 703
    .line 704
    invoke-virtual {v8, v1, v2, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 705
    .line 706
    .line 707
    const-string v1, "GPSSpeedRef"

    .line 708
    .line 709
    invoke-virtual {v8, v1, v0, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 710
    .line 711
    .line 712
    const-string v1, "GPSTrackRef"

    .line 713
    .line 714
    invoke-virtual {v8, v1, v4, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 715
    .line 716
    .line 717
    const-string v1, "GPSImgDirectionRef"

    .line 718
    .line 719
    invoke-virtual {v8, v1, v4, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 720
    .line 721
    .line 722
    const-string v1, "GPSDestBearingRef"

    .line 723
    .line 724
    invoke-virtual {v8, v1, v4, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 725
    .line 726
    .line 727
    const-string v1, "GPSDestDistanceRef"

    .line 728
    .line 729
    invoke-virtual {v8, v1, v0, v10}, Lauc;->a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 730
    .line 731
    .line 732
    :cond_d
    new-instance v0, Laud;

    .line 733
    .line 734
    iget-object v1, v8, Lauc;->c:Ljava/nio/ByteOrder;

    .line 735
    .line 736
    invoke-direct {v0, v1, v10}, Laud;-><init>(Ljava/nio/ByteOrder;Ljava/util/List;)V

    .line 737
    .line 738
    .line 739
    invoke-direct {v7, v6, v0}, Laue;-><init>(Ljava/io/OutputStream;Laud;)V

    .line 740
    .line 741
    .line 742
    move-object/from16 v0, v27

    .line 743
    .line 744
    invoke-virtual {v5, v0, v13, v7}, Landroid/graphics/YuvImage;->compressToJpeg(Landroid/graphics/Rect;ILjava/io/OutputStream;)Z

    .line 745
    .line 746
    .line 747
    move-result v1

    .line 748
    if-eqz v1, :cond_e

    .line 749
    .line 750
    invoke-virtual {v6}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 751
    .line 752
    .line 753
    move-result-object v2
    :try_end_1
    .catch Lavw; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 754
    :try_start_2
    new-instance v1, Ljava/io/ByteArrayInputStream;

    .line 755
    .line 756
    invoke-direct {v1, v2}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 757
    .line 758
    .line 759
    invoke-static {v1}, Laty;->c(Ljava/io/InputStream;)Laty;

    .line 760
    .line 761
    .line 762
    move-result-object v3
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 763
    :try_start_3
    new-instance v5, Landroid/util/Size;

    .line 764
    .line 765
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 766
    .line 767
    .line 768
    move-result v1

    .line 769
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 770
    .line 771
    .line 772
    move-result v4

    .line 773
    invoke-direct {v5, v1, v4}, Landroid/util/Size;-><init>(II)V

    .line 774
    .line 775
    .line 776
    new-instance v6, Landroid/graphics/Rect;

    .line 777
    .line 778
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 779
    .line 780
    .line 781
    move-result v1

    .line 782
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 783
    .line 784
    .line 785
    move-result v4

    .line 786
    const/4 v8, 0x0

    .line 787
    invoke-direct {v6, v8, v8, v1, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 788
    .line 789
    .line 790
    move-object/from16 v1, v26

    .line 791
    .line 792
    iget v7, v1, Lawk;->f:I

    .line 793
    .line 794
    iget-object v4, v1, Lawk;->g:Landroid/graphics/Matrix;

    .line 795
    .line 796
    invoke-static {v4, v0}, Lauk;->d(Landroid/graphics/Matrix;Landroid/graphics/Rect;)Landroid/graphics/Matrix;

    .line 797
    .line 798
    .line 799
    move-result-object v8

    .line 800
    iget-object v9, v1, Lawk;->h:Lapp;

    .line 801
    .line 802
    new-instance v1, Lawk;

    .line 803
    .line 804
    const/16 v4, 0x100

    .line 805
    .line 806
    invoke-direct/range {v1 .. v9}, Lawk;-><init>(Ljava/lang/Object;Laty;ILandroid/util/Size;Landroid/graphics/Rect;ILandroid/graphics/Matrix;Lapp;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 807
    .line 808
    .line 809
    move-object v7, v1

    .line 810
    :goto_8
    move-object/from16 v0, p1

    .line 811
    .line 812
    check-cast v0, Laol;

    .line 813
    .line 814
    iget-object v0, v0, Laol;->a:Lawk;

    .line 815
    .line 816
    iget-object v0, v0, Lawk;->a:Ljava/lang/Object;

    .line 817
    .line 818
    check-cast v0, Lamm;

    .line 819
    .line 820
    invoke-interface {v0}, Lamm;->close()V

    .line 821
    .line 822
    .line 823
    return-object v7

    .line 824
    :catch_0
    move-exception v0

    .line 825
    :try_start_4
    new-instance v1, Lamf;

    .line 826
    .line 827
    const-string v2, "Failed to extract Exif from YUV-generated JPEG"

    .line 828
    .line 829
    const/4 v8, 0x0

    .line 830
    invoke-direct {v1, v8, v2, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 831
    .line 832
    .line 833
    throw v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 834
    :cond_e
    :try_start_5
    new-instance v0, Lavw;

    .line 835
    .line 836
    invoke-direct {v0}, Lavw;-><init>()V

    .line 837
    .line 838
    .line 839
    throw v0

    .line 840
    :cond_f
    move-object/from16 v18, v10

    .line 841
    .line 842
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 843
    .line 844
    new-instance v1, Ljava/lang/StringBuilder;

    .line 845
    .line 846
    invoke-direct {v1, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 847
    .line 848
    .line 849
    invoke-interface/range {v18 .. v18}, Lamm;->a()I

    .line 850
    .line 851
    .line 852
    move-result v2

    .line 853
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 854
    .line 855
    .line 856
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 857
    .line 858
    .line 859
    move-result-object v1

    .line 860
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 861
    .line 862
    .line 863
    throw v0
    :try_end_5
    .catch Lavw; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 864
    :catch_1
    move-exception v0

    .line 865
    :try_start_6
    new-instance v1, Lamf;

    .line 866
    .line 867
    const-string v2, "Failed to encode the image to JPEG."

    .line 868
    .line 869
    const/4 v11, 0x1

    .line 870
    invoke-direct {v1, v11, v2, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 871
    .line 872
    .line 873
    throw v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 874
    :catchall_0
    move-exception v0

    .line 875
    move-object/from16 v1, p1

    .line 876
    .line 877
    check-cast v1, Laol;

    .line 878
    .line 879
    iget-object v1, v1, Laol;->a:Lawk;

    .line 880
    .line 881
    iget-object v1, v1, Lawk;->a:Ljava/lang/Object;

    .line 882
    .line 883
    check-cast v1, Lamm;

    .line 884
    .line 885
    invoke-interface {v1}, Lamm;->close()V

    .line 886
    .line 887
    .line 888
    throw v0
.end method
