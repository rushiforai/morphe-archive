.class public final synthetic Lviz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lall;


# instance fields
.field public final synthetic a:Lvjf;

.field public final synthetic b:[J


# direct methods
.method public synthetic constructor <init>(Lvjf;[J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lviz;->a:Lvjf;

    .line 5
    .line 6
    iput-object p2, p0, Lviz;->b:[J

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lamm;)V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 4
    .line 5
    const-string v2, "onFrame"

    .line 6
    .line 7
    iget-object v3, v0, Lviz;->a:Lvjf;

    .line 8
    .line 9
    iget-object v0, v0, Lviz;->b:[J

    .line 10
    .line 11
    :try_start_0
    move-object/from16 v4, p1

    .line 12
    .line 13
    check-cast v4, Lang;

    .line 14
    .line 15
    iget-object v4, v4, Lang;->b:Lamg;

    .line 16
    .line 17
    invoke-interface {v4}, Lamg;->c()J

    .line 18
    .line 19
    .line 20
    move-result-wide v5

    .line 21
    const/4 v7, 0x0

    .line 22
    aget-wide v8, v0, v7

    .line 23
    .line 24
    const-wide/16 v10, 0x0

    .line 25
    .line 26
    cmp-long v10, v8, v10

    .line 27
    .line 28
    if-eqz v10, :cond_0

    .line 29
    .line 30
    sub-long v8, v5, v8

    .line 31
    .line 32
    sget-object v10, Lvjf;->b:Lj$/time/Duration;

    .line 33
    .line 34
    invoke-virtual {v10}, Lj$/time/Duration;->toNanos()J

    .line 35
    .line 36
    .line 37
    move-result-wide v10

    .line 38
    cmp-long v8, v8, v10

    .line 39
    .line 40
    if-ltz v8, :cond_13

    .line 41
    .line 42
    :cond_0
    aput-wide v5, v0, v7

    .line 43
    .line 44
    invoke-interface/range {p1 .. p1}, Lamm;->h()[Laml;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    aget-object v0, v0, v7

    .line 49
    .line 50
    invoke-interface {v0}, Laml;->c()Ljava/nio/ByteBuffer;

    .line 51
    .line 52
    .line 53
    move-result-object v8

    .line 54
    move-object/from16 v9, p1

    .line 55
    .line 56
    check-cast v9, Lang;

    .line 57
    .line 58
    iget v9, v9, Lang;->c:I

    .line 59
    .line 60
    move-object/from16 v10, p1

    .line 61
    .line 62
    check-cast v10, Lang;

    .line 63
    .line 64
    iget v10, v10, Lang;->d:I

    .line 65
    .line 66
    invoke-interface {v0}, Laml;->b()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    invoke-interface {v4}, Lamg;->b()I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    iget-object v11, v3, Lvjf;->d:Ljava/nio/ByteBuffer;

    .line 75
    .line 76
    if-eqz v11, :cond_1

    .line 77
    .line 78
    invoke-virtual {v11}, Ljava/nio/ByteBuffer;->capacity()I

    .line 79
    .line 80
    .line 81
    move-result v11

    .line 82
    mul-int v12, v9, v10

    .line 83
    .line 84
    shl-int/lit8 v12, v12, 0x2

    .line 85
    .line 86
    if-ge v11, v12, :cond_2

    .line 87
    .line 88
    :cond_1
    mul-int v11, v9, v10

    .line 89
    .line 90
    shl-int/lit8 v12, v11, 0x2

    .line 91
    .line 92
    invoke-static {v12}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 93
    .line 94
    .line 95
    move-result-object v11

    .line 96
    iput-object v11, v3, Lvjf;->d:Ljava/nio/ByteBuffer;

    .line 97
    .line 98
    iget-object v11, v3, Lvjf;->d:Ljava/nio/ByteBuffer;

    .line 99
    .line 100
    invoke-static {}, Ljava/nio/ByteOrder;->nativeOrder()Ljava/nio/ByteOrder;

    .line 101
    .line 102
    .line 103
    move-result-object v13

    .line 104
    invoke-virtual {v11, v13}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 105
    .line 106
    .line 107
    :cond_2
    iget-object v11, v3, Lvjf;->d:Ljava/nio/ByteBuffer;

    .line 108
    .line 109
    invoke-virtual {v11}, Ljava/nio/ByteBuffer;->clear()Ljava/nio/Buffer;

    .line 110
    .line 111
    .line 112
    invoke-static {}, Ljava/nio/ByteOrder;->nativeOrder()Ljava/nio/ByteOrder;

    .line 113
    .line 114
    .line 115
    move-result-object v13

    .line 116
    invoke-virtual {v8, v13}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->position()I

    .line 120
    .line 121
    .line 122
    move-result v13

    .line 123
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->limit()I

    .line 124
    .line 125
    .line 126
    move-result v14

    .line 127
    if-nez v4, :cond_4

    .line 128
    .line 129
    const/4 v7, 0x0

    .line 130
    :goto_0
    if-ge v7, v10, :cond_3

    .line 131
    .line 132
    mul-int v16, v7, v0

    .line 133
    .line 134
    add-int v15, v13, v16

    .line 135
    .line 136
    invoke-virtual {v8, v15}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 137
    .line 138
    .line 139
    shl-int/lit8 v16, v9, 0x2

    .line 140
    .line 141
    add-int v15, v15, v16

    .line 142
    .line 143
    invoke-virtual {v8, v15}, Ljava/nio/ByteBuffer;->limit(I)Ljava/nio/Buffer;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v11, v8}, Ljava/nio/ByteBuffer;->put(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 147
    .line 148
    .line 149
    add-int/lit8 v7, v7, 0x1

    .line 150
    .line 151
    goto :goto_0

    .line 152
    :cond_3
    move-wide/from16 v17, v5

    .line 153
    .line 154
    goto/16 :goto_6

    .line 155
    .line 156
    :cond_4
    const/16 v7, 0x5a

    .line 157
    .line 158
    const/16 v15, 0x10e

    .line 159
    .line 160
    move-wide/from16 v17, v5

    .line 161
    .line 162
    if-eq v4, v7, :cond_6

    .line 163
    .line 164
    if-ne v4, v15, :cond_5

    .line 165
    .line 166
    move v5, v10

    .line 167
    move v4, v15

    .line 168
    goto :goto_1

    .line 169
    :cond_5
    move v5, v9

    .line 170
    goto :goto_1

    .line 171
    :cond_6
    move v4, v7

    .line 172
    move v5, v10

    .line 173
    :goto_1
    if-eq v4, v7, :cond_8

    .line 174
    .line 175
    if-ne v4, v15, :cond_7

    .line 176
    .line 177
    move v4, v9

    .line 178
    const/16 v15, 0x10e

    .line 179
    .line 180
    goto :goto_2

    .line 181
    :cond_7
    move v15, v4

    .line 182
    move v4, v10

    .line 183
    goto :goto_2

    .line 184
    :cond_8
    move v15, v4

    .line 185
    move v4, v9

    .line 186
    :goto_2
    if-ne v15, v7, :cond_9

    .line 187
    .line 188
    add-int/lit8 v7, v10, -0x1

    .line 189
    .line 190
    neg-int v6, v0

    .line 191
    mul-int/2addr v0, v7

    .line 192
    move/from16 v19, v6

    .line 193
    .line 194
    const/16 v16, 0x4

    .line 195
    .line 196
    goto :goto_3

    .line 197
    :cond_9
    const/16 v6, 0xb4

    .line 198
    .line 199
    if-ne v15, v6, :cond_a

    .line 200
    .line 201
    add-int/lit8 v6, v9, -0x1

    .line 202
    .line 203
    add-int/lit8 v16, v10, -0x1

    .line 204
    .line 205
    neg-int v7, v0

    .line 206
    shl-int/lit8 v6, v6, 0x2

    .line 207
    .line 208
    mul-int v16, v16, v0

    .line 209
    .line 210
    add-int v0, v16, v6

    .line 211
    .line 212
    move/from16 v16, v7

    .line 213
    .line 214
    const/16 v19, -0x4

    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_a
    const/16 v6, 0x10e

    .line 218
    .line 219
    if-ne v15, v6, :cond_b

    .line 220
    .line 221
    add-int/lit8 v6, v9, -0x1

    .line 222
    .line 223
    shl-int/lit8 v6, v6, 0x2

    .line 224
    .line 225
    move/from16 v19, v0

    .line 226
    .line 227
    move v0, v6

    .line 228
    const/16 v15, 0x10e

    .line 229
    .line 230
    const/16 v16, -0x4

    .line 231
    .line 232
    goto :goto_3

    .line 233
    :cond_b
    move/from16 v16, v0

    .line 234
    .line 235
    const/4 v0, 0x0

    .line 236
    const/16 v19, 0x4

    .line 237
    .line 238
    :goto_3
    const/4 v6, 0x0

    .line 239
    const/4 v7, 0x0

    .line 240
    :goto_4
    if-ge v6, v4, :cond_d

    .line 241
    .line 242
    add-int v20, v13, v0

    .line 243
    .line 244
    mul-int v21, v6, v16

    .line 245
    .line 246
    add-int v20, v20, v21

    .line 247
    .line 248
    move/from16 v21, v4

    .line 249
    .line 250
    move/from16 v4, v20

    .line 251
    .line 252
    move/from16 v20, v0

    .line 253
    .line 254
    move v0, v7

    .line 255
    const/4 v7, 0x0

    .line 256
    :goto_5
    if-ge v7, v5, :cond_c

    .line 257
    .line 258
    move/from16 v22, v5

    .line 259
    .line 260
    invoke-virtual {v8, v4}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 261
    .line 262
    .line 263
    move-result v5

    .line 264
    invoke-virtual {v11, v0, v5}, Ljava/nio/ByteBuffer;->putInt(II)Ljava/nio/ByteBuffer;

    .line 265
    .line 266
    .line 267
    add-int/lit8 v0, v0, 0x4

    .line 268
    .line 269
    add-int v4, v4, v19

    .line 270
    .line 271
    add-int/lit8 v7, v7, 0x1

    .line 272
    .line 273
    move/from16 v5, v22

    .line 274
    .line 275
    goto :goto_5

    .line 276
    :cond_c
    add-int/lit8 v6, v6, 0x1

    .line 277
    .line 278
    move v7, v0

    .line 279
    move/from16 v0, v20

    .line 280
    .line 281
    move/from16 v4, v21

    .line 282
    .line 283
    goto :goto_4

    .line 284
    :cond_d
    move v4, v15

    .line 285
    :goto_6
    invoke-virtual {v8, v14}, Ljava/nio/ByteBuffer;->limit(I)Ljava/nio/Buffer;

    .line 286
    .line 287
    .line 288
    invoke-virtual {v8, v13}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 289
    .line 290
    .line 291
    const/4 v0, 0x0

    .line 292
    invoke-virtual {v11, v0}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 293
    .line 294
    .line 295
    invoke-virtual {v11, v12}, Ljava/nio/ByteBuffer;->limit(I)Ljava/nio/Buffer;

    .line 296
    .line 297
    .line 298
    const/16 v7, 0x5a

    .line 299
    .line 300
    const/16 v15, 0x10e

    .line 301
    .line 302
    if-eq v4, v7, :cond_f

    .line 303
    .line 304
    if-ne v4, v15, :cond_e

    .line 305
    .line 306
    move/from16 v23, v10

    .line 307
    .line 308
    move v4, v15

    .line 309
    goto :goto_7

    .line 310
    :cond_e
    move/from16 v23, v9

    .line 311
    .line 312
    goto :goto_7

    .line 313
    :cond_f
    move v4, v7

    .line 314
    move/from16 v23, v10

    .line 315
    .line 316
    :goto_7
    if-eq v4, v7, :cond_10

    .line 317
    .line 318
    if-eq v4, v15, :cond_10

    .line 319
    .line 320
    move/from16 v24, v10

    .line 321
    .line 322
    goto :goto_8

    .line 323
    :cond_10
    move/from16 v24, v9

    .line 324
    .line 325
    :goto_8
    iget-object v0, v3, Lvjf;->g:Lvis;

    .line 326
    .line 327
    iget-object v3, v3, Lvjf;->d:Ljava/nio/ByteBuffer;

    .line 328
    .line 329
    invoke-static/range {v17 .. v18}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 330
    .line 331
    .line 332
    move-result-object v4

    .line 333
    iget-object v5, v0, Lvis;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 334
    .line 335
    const/4 v6, 0x1

    .line 336
    const/4 v7, 0x0

    .line 337
    invoke-virtual {v5, v7, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 338
    .line 339
    .line 340
    move-result v5

    .line 341
    if-eqz v5, :cond_12

    .line 342
    .line 343
    sget-object v5, Lvis;->a:Lxhg;

    .line 344
    .line 345
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 346
    .line 347
    .line 348
    move-result-object v7

    .line 349
    check-cast v7, Lxhd;

    .line 350
    .line 351
    const-string v8, "MediapipeRunner.java"

    .line 352
    .line 353
    const/16 v9, 0x95

    .line 354
    .line 355
    invoke-interface {v7, v1, v2, v9, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 356
    .line 357
    .line 358
    move-result-object v7

    .line 359
    check-cast v7, Lxhd;

    .line 360
    .line 361
    const-string v9, "Preheating graph on first frame..."

    .line 362
    .line 363
    invoke-interface {v7, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    iget-object v7, v0, Lvis;->g:Lzwi;

    .line 367
    .line 368
    iget-object v9, v7, Lzwi;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 369
    .line 370
    invoke-virtual {v9, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 371
    .line 372
    .line 373
    move-result v9

    .line 374
    if-nez v9, :cond_11

    .line 375
    .line 376
    invoke-virtual {v7}, Lzwi;->c()V

    .line 377
    .line 378
    .line 379
    :cond_11
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object v5

    .line 383
    check-cast v5, Lxhd;

    .line 384
    .line 385
    const/16 v7, 0x97

    .line 386
    .line 387
    invoke-interface {v5, v1, v2, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v1

    .line 391
    check-cast v1, Lxhd;

    .line 392
    .line 393
    const-string v2, "Graph preheated."

    .line 394
    .line 395
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    :cond_12
    iget-object v1, v0, Lvis;->g:Lzwi;

    .line 399
    .line 400
    iget-object v1, v1, Lzwi;->c:Lcom/google/mediapipe/framework/AndroidPacketCreator;

    .line 401
    .line 402
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->capacity()I

    .line 403
    .line 404
    .line 405
    move-result v2

    .line 406
    mul-int v5, v23, v24

    .line 407
    .line 408
    shl-int/lit8 v5, v5, 0x2

    .line 409
    .line 410
    if-ne v2, v5, :cond_14

    .line 411
    .line 412
    iget-object v2, v1, Lcom/google/mediapipe/framework/PacketCreator;->a:Lcom/google/mediapipe/framework/Graph;

    .line 413
    .line 414
    invoke-virtual {v2}, Lcom/google/mediapipe/framework/Graph;->a()J

    .line 415
    .line 416
    .line 417
    move-result-wide v20

    .line 418
    move-object/from16 v19, v1

    .line 419
    .line 420
    move-object/from16 v22, v3

    .line 421
    .line 422
    invoke-virtual/range {v19 .. v24}, Lcom/google/mediapipe/framework/PacketCreator;->nativeCreateRgbaImageFrame(JLjava/nio/ByteBuffer;II)J

    .line 423
    .line 424
    .line 425
    move-result-wide v1

    .line 426
    invoke-static {v1, v2}, Lcom/google/mediapipe/framework/Packet;->create(J)Lcom/google/mediapipe/framework/Packet;

    .line 427
    .line 428
    .line 429
    move-result-object v1

    .line 430
    const-string v2, "input_video"

    .line 431
    .line 432
    invoke-virtual {v0, v2, v1, v4}, Lvis;->d(Ljava/lang/String;Lcom/google/mediapipe/framework/Packet;Lj$/time/Duration;)V

    .line 433
    .line 434
    .line 435
    iget-boolean v1, v0, Lvis;->f:Z

    .line 436
    .line 437
    if-eqz v1, :cond_13

    .line 438
    .line 439
    iget-object v1, v0, Lvis;->g:Lzwi;

    .line 440
    .line 441
    iget-object v1, v1, Lzwi;->c:Lcom/google/mediapipe/framework/AndroidPacketCreator;

    .line 442
    .line 443
    iget-object v2, v1, Lcom/google/mediapipe/framework/PacketCreator;->a:Lcom/google/mediapipe/framework/Graph;

    .line 444
    .line 445
    invoke-virtual {v2}, Lcom/google/mediapipe/framework/Graph;->a()J

    .line 446
    .line 447
    .line 448
    move-result-wide v2

    .line 449
    invoke-virtual {v1, v2, v3, v6}, Lcom/google/mediapipe/framework/PacketCreator;->nativeCreateBool(JZ)J

    .line 450
    .line 451
    .line 452
    move-result-wide v1

    .line 453
    invoke-static {v1, v2}, Lcom/google/mediapipe/framework/Packet;->create(J)Lcom/google/mediapipe/framework/Packet;

    .line 454
    .line 455
    .line 456
    move-result-object v1

    .line 457
    const-string v2, "tick_signal"

    .line 458
    .line 459
    invoke-virtual {v0, v2, v1, v4}, Lvis;->d(Ljava/lang/String;Lcom/google/mediapipe/framework/Packet;Lj$/time/Duration;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 460
    .line 461
    .line 462
    :cond_13
    invoke-interface/range {p1 .. p1}, Lamm;->close()V

    .line 463
    .line 464
    .line 465
    return-void

    .line 466
    :cond_14
    move-object/from16 v22, v3

    .line 467
    .line 468
    :try_start_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 469
    .line 470
    invoke-virtual/range {v22 .. v22}, Ljava/nio/ByteBuffer;->capacity()I

    .line 471
    .line 472
    .line 473
    move-result v1

    .line 474
    new-instance v2, Ljava/lang/StringBuilder;

    .line 475
    .line 476
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 477
    .line 478
    .line 479
    const-string v3, "The size of the buffer should be: "

    .line 480
    .line 481
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 482
    .line 483
    .line 484
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 485
    .line 486
    .line 487
    const-string v3, " but is "

    .line 488
    .line 489
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 490
    .line 491
    .line 492
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 493
    .line 494
    .line 495
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 496
    .line 497
    .line 498
    move-result-object v1

    .line 499
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 503
    :catchall_0
    move-exception v0

    .line 504
    invoke-interface/range {p1 .. p1}, Lamm;->close()V

    .line 505
    .line 506
    .line 507
    throw v0
.end method
