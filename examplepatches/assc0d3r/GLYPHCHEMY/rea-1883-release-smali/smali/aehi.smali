.class public final Laehi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Laehi;


# instance fields
.field private final b:Ljava/util/concurrent/ConcurrentMap;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Laehi;

    .line 2
    .line 3
    invoke-direct {v0}, Laehi;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Laehi;->a:Laehi;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Laehi;->b:Ljava/util/concurrent/ConcurrentMap;

    .line 10
    .line 11
    sget-object p0, Laegp;->a:[B

    .line 12
    .line 13
    return-void
.end method

.method private c(Ljava/lang/Class;)Laehl;
    .locals 38

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    sget-object v0, Laefn;->a:Ljava/lang/Class;

    .line 4
    .line 5
    const-class v0, Laegl;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_36

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-eqz v2, :cond_35

    .line 18
    .line 19
    :try_start_0
    invoke-virtual {v1, v0}, Ljava/lang/Class;->asSubclass(Ljava/lang/Class;)Ljava/lang/Class;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Laegl;->j(Ljava/lang/Class;)Laegl;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const/4 v2, 0x3

    .line 28
    invoke-virtual {v0, v2}, Laegl;->a(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Laeha;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    .line 34
    invoke-interface {v0}, Laeha;->b()Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    sget-object v2, Laehm;->a:Laehu;

    .line 41
    .line 42
    invoke-interface {v0}, Laeha;->a()Laehc;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    new-instance v3, Laehg;

    .line 47
    .line 48
    invoke-direct {v3, v2, v0}, Laehg;-><init>(Laehu;Laehc;)V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_26

    .line 52
    .line 53
    :cond_0
    sget-object v11, Laehm;->a:Laehu;

    .line 54
    .line 55
    invoke-interface {v0}, Laeha;->c()I

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    add-int/lit8 v2, v2, -0x1

    .line 60
    .line 61
    const/4 v3, 0x0

    .line 62
    const/4 v4, 0x1

    .line 63
    if-eq v2, v4, :cond_1

    .line 64
    .line 65
    sget-object v2, Laege;->a:Laegz;

    .line 66
    .line 67
    move-object v12, v2

    .line 68
    goto :goto_0

    .line 69
    :cond_1
    move-object v12, v3

    .line 70
    :goto_0
    sget-object v2, Laehf;->b:Lsun/misc/Unsafe;

    .line 71
    .line 72
    if-eqz v2, :cond_34

    .line 73
    .line 74
    instance-of v5, v0, Laehk;

    .line 75
    .line 76
    if-eqz v5, :cond_33

    .line 77
    .line 78
    check-cast v0, Laehk;

    .line 79
    .line 80
    iget-object v3, v0, Laehk;->b:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 83
    .line 84
    .line 85
    move-result v5

    .line 86
    const/4 v6, 0x0

    .line 87
    invoke-virtual {v3, v6}, Ljava/lang/String;->charAt(I)C

    .line 88
    .line 89
    .line 90
    move-result v7

    .line 91
    const v8, 0xd800

    .line 92
    .line 93
    .line 94
    if-lt v7, v8, :cond_2

    .line 95
    .line 96
    move v7, v4

    .line 97
    :goto_1
    add-int/lit8 v9, v7, 0x1

    .line 98
    .line 99
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 100
    .line 101
    .line 102
    move-result v7

    .line 103
    if-lt v7, v8, :cond_3

    .line 104
    .line 105
    move v7, v9

    .line 106
    goto :goto_1

    .line 107
    :cond_2
    move v9, v4

    .line 108
    :cond_3
    add-int/lit8 v7, v9, 0x1

    .line 109
    .line 110
    invoke-virtual {v3, v9}, Ljava/lang/String;->charAt(I)C

    .line 111
    .line 112
    .line 113
    move-result v9

    .line 114
    if-lt v9, v8, :cond_5

    .line 115
    .line 116
    and-int/lit16 v9, v9, 0x1fff

    .line 117
    .line 118
    const/16 v13, 0xd

    .line 119
    .line 120
    :goto_2
    add-int/lit8 v14, v7, 0x1

    .line 121
    .line 122
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 123
    .line 124
    .line 125
    move-result v7

    .line 126
    if-lt v7, v8, :cond_4

    .line 127
    .line 128
    and-int/lit16 v7, v7, 0x1fff

    .line 129
    .line 130
    shl-int/2addr v7, v13

    .line 131
    or-int/2addr v9, v7

    .line 132
    add-int/lit8 v13, v13, 0xd

    .line 133
    .line 134
    move v7, v14

    .line 135
    goto :goto_2

    .line 136
    :cond_4
    shl-int/2addr v7, v13

    .line 137
    or-int/2addr v9, v7

    .line 138
    move v7, v14

    .line 139
    :cond_5
    if-nez v9, :cond_6

    .line 140
    .line 141
    sget-object v9, Laehf;->a:[I

    .line 142
    .line 143
    move/from16 v19, v4

    .line 144
    .line 145
    move v4, v6

    .line 146
    move v10, v4

    .line 147
    move v13, v10

    .line 148
    move v14, v13

    .line 149
    move v15, v14

    .line 150
    move/from16 v20, v15

    .line 151
    .line 152
    goto/16 :goto_f

    .line 153
    .line 154
    :cond_6
    add-int/lit8 v9, v7, 0x1

    .line 155
    .line 156
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 157
    .line 158
    .line 159
    move-result v7

    .line 160
    if-lt v7, v8, :cond_8

    .line 161
    .line 162
    and-int/lit16 v7, v7, 0x1fff

    .line 163
    .line 164
    const/16 v13, 0xd

    .line 165
    .line 166
    :goto_3
    add-int/lit8 v14, v9, 0x1

    .line 167
    .line 168
    invoke-virtual {v3, v9}, Ljava/lang/String;->charAt(I)C

    .line 169
    .line 170
    .line 171
    move-result v9

    .line 172
    if-lt v9, v8, :cond_7

    .line 173
    .line 174
    and-int/lit16 v9, v9, 0x1fff

    .line 175
    .line 176
    shl-int/2addr v9, v13

    .line 177
    or-int/2addr v7, v9

    .line 178
    add-int/lit8 v13, v13, 0xd

    .line 179
    .line 180
    move v9, v14

    .line 181
    goto :goto_3

    .line 182
    :cond_7
    shl-int/2addr v9, v13

    .line 183
    or-int/2addr v7, v9

    .line 184
    move v9, v14

    .line 185
    :cond_8
    add-int/lit8 v13, v9, 0x1

    .line 186
    .line 187
    invoke-virtual {v3, v9}, Ljava/lang/String;->charAt(I)C

    .line 188
    .line 189
    .line 190
    move-result v9

    .line 191
    if-lt v9, v8, :cond_a

    .line 192
    .line 193
    and-int/lit16 v9, v9, 0x1fff

    .line 194
    .line 195
    const/16 v14, 0xd

    .line 196
    .line 197
    :goto_4
    add-int/lit8 v15, v13, 0x1

    .line 198
    .line 199
    invoke-virtual {v3, v13}, Ljava/lang/String;->charAt(I)C

    .line 200
    .line 201
    .line 202
    move-result v13

    .line 203
    if-lt v13, v8, :cond_9

    .line 204
    .line 205
    and-int/lit16 v13, v13, 0x1fff

    .line 206
    .line 207
    shl-int/2addr v13, v14

    .line 208
    or-int/2addr v9, v13

    .line 209
    add-int/lit8 v14, v14, 0xd

    .line 210
    .line 211
    move v13, v15

    .line 212
    goto :goto_4

    .line 213
    :cond_9
    shl-int/2addr v13, v14

    .line 214
    or-int/2addr v9, v13

    .line 215
    move v13, v15

    .line 216
    :cond_a
    add-int/lit8 v14, v13, 0x1

    .line 217
    .line 218
    invoke-virtual {v3, v13}, Ljava/lang/String;->charAt(I)C

    .line 219
    .line 220
    .line 221
    move-result v13

    .line 222
    if-lt v13, v8, :cond_c

    .line 223
    .line 224
    and-int/lit16 v13, v13, 0x1fff

    .line 225
    .line 226
    const/16 v15, 0xd

    .line 227
    .line 228
    :goto_5
    add-int/lit8 v16, v14, 0x1

    .line 229
    .line 230
    invoke-virtual {v3, v14}, Ljava/lang/String;->charAt(I)C

    .line 231
    .line 232
    .line 233
    move-result v14

    .line 234
    if-lt v14, v8, :cond_b

    .line 235
    .line 236
    and-int/lit16 v14, v14, 0x1fff

    .line 237
    .line 238
    shl-int/2addr v14, v15

    .line 239
    or-int/2addr v13, v14

    .line 240
    add-int/lit8 v15, v15, 0xd

    .line 241
    .line 242
    move/from16 v14, v16

    .line 243
    .line 244
    goto :goto_5

    .line 245
    :cond_b
    shl-int/2addr v14, v15

    .line 246
    or-int/2addr v13, v14

    .line 247
    move/from16 v14, v16

    .line 248
    .line 249
    :cond_c
    add-int/lit8 v15, v14, 0x1

    .line 250
    .line 251
    invoke-virtual {v3, v14}, Ljava/lang/String;->charAt(I)C

    .line 252
    .line 253
    .line 254
    move-result v14

    .line 255
    if-lt v14, v8, :cond_e

    .line 256
    .line 257
    and-int/lit16 v14, v14, 0x1fff

    .line 258
    .line 259
    const/16 v16, 0xd

    .line 260
    .line 261
    :goto_6
    add-int/lit8 v17, v15, 0x1

    .line 262
    .line 263
    invoke-virtual {v3, v15}, Ljava/lang/String;->charAt(I)C

    .line 264
    .line 265
    .line 266
    move-result v15

    .line 267
    if-lt v15, v8, :cond_d

    .line 268
    .line 269
    and-int/lit16 v15, v15, 0x1fff

    .line 270
    .line 271
    shl-int v15, v15, v16

    .line 272
    .line 273
    or-int/2addr v14, v15

    .line 274
    add-int/lit8 v16, v16, 0xd

    .line 275
    .line 276
    move/from16 v15, v17

    .line 277
    .line 278
    goto :goto_6

    .line 279
    :cond_d
    shl-int v15, v15, v16

    .line 280
    .line 281
    or-int/2addr v14, v15

    .line 282
    move/from16 v15, v17

    .line 283
    .line 284
    :cond_e
    add-int/lit8 v16, v15, 0x1

    .line 285
    .line 286
    invoke-virtual {v3, v15}, Ljava/lang/String;->charAt(I)C

    .line 287
    .line 288
    .line 289
    move-result v15

    .line 290
    if-lt v15, v8, :cond_10

    .line 291
    .line 292
    and-int/lit16 v15, v15, 0x1fff

    .line 293
    .line 294
    move/from16 v6, v16

    .line 295
    .line 296
    const/16 v16, 0xd

    .line 297
    .line 298
    :goto_7
    add-int/lit8 v18, v6, 0x1

    .line 299
    .line 300
    invoke-virtual {v3, v6}, Ljava/lang/String;->charAt(I)C

    .line 301
    .line 302
    .line 303
    move-result v6

    .line 304
    if-lt v6, v8, :cond_f

    .line 305
    .line 306
    and-int/lit16 v6, v6, 0x1fff

    .line 307
    .line 308
    shl-int v6, v6, v16

    .line 309
    .line 310
    or-int/2addr v15, v6

    .line 311
    add-int/lit8 v16, v16, 0xd

    .line 312
    .line 313
    move/from16 v6, v18

    .line 314
    .line 315
    goto :goto_7

    .line 316
    :cond_f
    shl-int v6, v6, v16

    .line 317
    .line 318
    or-int/2addr v15, v6

    .line 319
    move/from16 v6, v18

    .line 320
    .line 321
    goto :goto_8

    .line 322
    :cond_10
    move/from16 v6, v16

    .line 323
    .line 324
    :goto_8
    add-int/lit8 v16, v6, 0x1

    .line 325
    .line 326
    invoke-virtual {v3, v6}, Ljava/lang/String;->charAt(I)C

    .line 327
    .line 328
    .line 329
    move-result v6

    .line 330
    if-lt v6, v8, :cond_12

    .line 331
    .line 332
    and-int/lit16 v6, v6, 0x1fff

    .line 333
    .line 334
    move/from16 v10, v16

    .line 335
    .line 336
    const/16 v16, 0xd

    .line 337
    .line 338
    :goto_9
    add-int/lit8 v19, v10, 0x1

    .line 339
    .line 340
    invoke-virtual {v3, v10}, Ljava/lang/String;->charAt(I)C

    .line 341
    .line 342
    .line 343
    move-result v10

    .line 344
    if-lt v10, v8, :cond_11

    .line 345
    .line 346
    and-int/lit16 v10, v10, 0x1fff

    .line 347
    .line 348
    shl-int v10, v10, v16

    .line 349
    .line 350
    or-int/2addr v6, v10

    .line 351
    add-int/lit8 v16, v16, 0xd

    .line 352
    .line 353
    move/from16 v10, v19

    .line 354
    .line 355
    goto :goto_9

    .line 356
    :cond_11
    shl-int v10, v10, v16

    .line 357
    .line 358
    or-int/2addr v6, v10

    .line 359
    move/from16 v10, v19

    .line 360
    .line 361
    goto :goto_a

    .line 362
    :cond_12
    move/from16 v10, v16

    .line 363
    .line 364
    :goto_a
    add-int/lit8 v16, v10, 0x1

    .line 365
    .line 366
    invoke-virtual {v3, v10}, Ljava/lang/String;->charAt(I)C

    .line 367
    .line 368
    .line 369
    move-result v10

    .line 370
    if-lt v10, v8, :cond_13

    .line 371
    .line 372
    goto :goto_c

    .line 373
    :goto_b
    add-int/lit8 v16, v10, 0x1

    .line 374
    .line 375
    invoke-virtual {v3, v10}, Ljava/lang/String;->charAt(I)C

    .line 376
    .line 377
    .line 378
    move-result v10

    .line 379
    if-lt v10, v8, :cond_13

    .line 380
    .line 381
    :goto_c
    move/from16 v10, v16

    .line 382
    .line 383
    goto :goto_b

    .line 384
    :cond_13
    move/from16 v10, v16

    .line 385
    .line 386
    add-int/lit8 v16, v10, 0x1

    .line 387
    .line 388
    invoke-virtual {v3, v10}, Ljava/lang/String;->charAt(I)C

    .line 389
    .line 390
    .line 391
    move-result v10

    .line 392
    if-lt v10, v8, :cond_15

    .line 393
    .line 394
    and-int/lit16 v10, v10, 0x1fff

    .line 395
    .line 396
    move/from16 v19, v4

    .line 397
    .line 398
    move/from16 v4, v16

    .line 399
    .line 400
    const/16 v16, 0xd

    .line 401
    .line 402
    :goto_d
    add-int/lit8 v20, v4, 0x1

    .line 403
    .line 404
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 405
    .line 406
    .line 407
    move-result v4

    .line 408
    if-lt v4, v8, :cond_14

    .line 409
    .line 410
    and-int/lit16 v4, v4, 0x1fff

    .line 411
    .line 412
    shl-int v4, v4, v16

    .line 413
    .line 414
    or-int/2addr v10, v4

    .line 415
    add-int/lit8 v16, v16, 0xd

    .line 416
    .line 417
    move/from16 v4, v20

    .line 418
    .line 419
    goto :goto_d

    .line 420
    :cond_14
    shl-int v4, v4, v16

    .line 421
    .line 422
    or-int/2addr v10, v4

    .line 423
    move/from16 v16, v20

    .line 424
    .line 425
    goto :goto_e

    .line 426
    :cond_15
    move/from16 v19, v4

    .line 427
    .line 428
    :goto_e
    add-int v4, v10, v6

    .line 429
    .line 430
    add-int/2addr v4, v7

    .line 431
    shl-int/lit8 v20, v7, 0x1

    .line 432
    .line 433
    add-int v20, v20, v9

    .line 434
    .line 435
    new-array v9, v4, [I

    .line 436
    .line 437
    move v4, v7

    .line 438
    move/from16 v7, v16

    .line 439
    .line 440
    :goto_f
    iget-object v8, v0, Laehk;->c:[Ljava/lang/Object;

    .line 441
    .line 442
    move/from16 v21, v7

    .line 443
    .line 444
    iget-object v7, v0, Laehk;->a:Laehc;

    .line 445
    .line 446
    move-object/from16 v22, v0

    .line 447
    .line 448
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    move/from16 v23, v4

    .line 453
    .line 454
    mul-int/lit8 v4, v15, 0x3

    .line 455
    .line 456
    add-int/2addr v6, v10

    .line 457
    shl-int/lit8 v15, v15, 0x1

    .line 458
    .line 459
    new-array v4, v4, [I

    .line 460
    .line 461
    new-array v15, v15, [Ljava/lang/Object;

    .line 462
    .line 463
    move-object/from16 v24, v4

    .line 464
    .line 465
    move/from16 v26, v6

    .line 466
    .line 467
    move/from16 v27, v10

    .line 468
    .line 469
    move/from16 v4, v21

    .line 470
    .line 471
    const/16 v21, 0x0

    .line 472
    .line 473
    const/16 v25, 0x0

    .line 474
    .line 475
    :goto_10
    if-ge v4, v5, :cond_31

    .line 476
    .line 477
    add-int/lit8 v28, v4, 0x1

    .line 478
    .line 479
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 480
    .line 481
    .line 482
    move-result v4

    .line 483
    move/from16 v29, v5

    .line 484
    .line 485
    const v5, 0xd800

    .line 486
    .line 487
    .line 488
    if-lt v4, v5, :cond_17

    .line 489
    .line 490
    and-int/lit16 v4, v4, 0x1fff

    .line 491
    .line 492
    move/from16 v5, v28

    .line 493
    .line 494
    const/16 v28, 0xd

    .line 495
    .line 496
    :goto_11
    add-int/lit8 v30, v5, 0x1

    .line 497
    .line 498
    invoke-virtual {v3, v5}, Ljava/lang/String;->charAt(I)C

    .line 499
    .line 500
    .line 501
    move-result v5

    .line 502
    move/from16 v31, v4

    .line 503
    .line 504
    const v4, 0xd800

    .line 505
    .line 506
    .line 507
    if-lt v5, v4, :cond_16

    .line 508
    .line 509
    and-int/lit16 v5, v5, 0x1fff

    .line 510
    .line 511
    shl-int v5, v5, v28

    .line 512
    .line 513
    or-int v4, v31, v5

    .line 514
    .line 515
    add-int/lit8 v28, v28, 0xd

    .line 516
    .line 517
    move/from16 v5, v30

    .line 518
    .line 519
    goto :goto_11

    .line 520
    :cond_16
    shl-int v5, v5, v28

    .line 521
    .line 522
    or-int v4, v31, v5

    .line 523
    .line 524
    move/from16 v5, v30

    .line 525
    .line 526
    goto :goto_12

    .line 527
    :cond_17
    move/from16 v5, v28

    .line 528
    .line 529
    :goto_12
    add-int/lit8 v28, v5, 0x1

    .line 530
    .line 531
    invoke-virtual {v3, v5}, Ljava/lang/String;->charAt(I)C

    .line 532
    .line 533
    .line 534
    move-result v5

    .line 535
    move/from16 v30, v4

    .line 536
    .line 537
    const v4, 0xd800

    .line 538
    .line 539
    .line 540
    if-lt v5, v4, :cond_19

    .line 541
    .line 542
    and-int/lit16 v5, v5, 0x1fff

    .line 543
    .line 544
    move/from16 v4, v28

    .line 545
    .line 546
    const/16 v28, 0xd

    .line 547
    .line 548
    :goto_13
    add-int/lit8 v31, v4, 0x1

    .line 549
    .line 550
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 551
    .line 552
    .line 553
    move-result v4

    .line 554
    move/from16 v32, v5

    .line 555
    .line 556
    const v5, 0xd800

    .line 557
    .line 558
    .line 559
    if-lt v4, v5, :cond_18

    .line 560
    .line 561
    and-int/lit16 v4, v4, 0x1fff

    .line 562
    .line 563
    shl-int v4, v4, v28

    .line 564
    .line 565
    or-int v5, v32, v4

    .line 566
    .line 567
    add-int/lit8 v28, v28, 0xd

    .line 568
    .line 569
    move/from16 v4, v31

    .line 570
    .line 571
    goto :goto_13

    .line 572
    :cond_18
    shl-int v4, v4, v28

    .line 573
    .line 574
    or-int v5, v32, v4

    .line 575
    .line 576
    move/from16 v4, v31

    .line 577
    .line 578
    goto :goto_14

    .line 579
    :cond_19
    move/from16 v4, v28

    .line 580
    .line 581
    :goto_14
    move/from16 v28, v6

    .line 582
    .line 583
    and-int/lit16 v6, v5, 0x400

    .line 584
    .line 585
    if-eqz v6, :cond_1a

    .line 586
    .line 587
    add-int/lit8 v6, v21, 0x1

    .line 588
    .line 589
    aput v25, v9, v21

    .line 590
    .line 591
    move/from16 v21, v6

    .line 592
    .line 593
    :cond_1a
    and-int/lit16 v6, v5, 0xff

    .line 594
    .line 595
    move-object/from16 v31, v7

    .line 596
    .line 597
    and-int/lit16 v7, v5, 0x800

    .line 598
    .line 599
    move/from16 v32, v7

    .line 600
    .line 601
    const/16 v7, 0x33

    .line 602
    .line 603
    if-lt v6, v7, :cond_22

    .line 604
    .line 605
    add-int/lit8 v7, v4, 0x1

    .line 606
    .line 607
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 608
    .line 609
    .line 610
    move-result v4

    .line 611
    move/from16 v33, v7

    .line 612
    .line 613
    const v7, 0xd800

    .line 614
    .line 615
    .line 616
    if-lt v4, v7, :cond_1c

    .line 617
    .line 618
    and-int/lit16 v4, v4, 0x1fff

    .line 619
    .line 620
    move/from16 v7, v33

    .line 621
    .line 622
    const/16 v33, 0xd

    .line 623
    .line 624
    :goto_15
    add-int/lit8 v36, v7, 0x1

    .line 625
    .line 626
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 627
    .line 628
    .line 629
    move-result v7

    .line 630
    move/from16 v37, v4

    .line 631
    .line 632
    const v4, 0xd800

    .line 633
    .line 634
    .line 635
    if-lt v7, v4, :cond_1b

    .line 636
    .line 637
    and-int/lit16 v7, v7, 0x1fff

    .line 638
    .line 639
    shl-int v7, v7, v33

    .line 640
    .line 641
    or-int v4, v37, v7

    .line 642
    .line 643
    add-int/lit8 v33, v33, 0xd

    .line 644
    .line 645
    move/from16 v7, v36

    .line 646
    .line 647
    goto :goto_15

    .line 648
    :cond_1b
    shl-int v7, v7, v33

    .line 649
    .line 650
    or-int v4, v37, v7

    .line 651
    .line 652
    move/from16 v7, v36

    .line 653
    .line 654
    goto :goto_16

    .line 655
    :cond_1c
    move/from16 v7, v33

    .line 656
    .line 657
    :goto_16
    move/from16 v33, v4

    .line 658
    .line 659
    add-int/lit8 v4, v6, -0x33

    .line 660
    .line 661
    move/from16 v36, v7

    .line 662
    .line 663
    const/16 v7, 0x9

    .line 664
    .line 665
    if-eq v4, v7, :cond_1f

    .line 666
    .line 667
    const/16 v7, 0x11

    .line 668
    .line 669
    if-eq v4, v7, :cond_1f

    .line 670
    .line 671
    const/16 v7, 0xc

    .line 672
    .line 673
    if-ne v4, v7, :cond_1e

    .line 674
    .line 675
    invoke-virtual/range {v22 .. v22}, Laehk;->c()I

    .line 676
    .line 677
    .line 678
    move-result v4

    .line 679
    move/from16 v7, v19

    .line 680
    .line 681
    if-eq v4, v7, :cond_1d

    .line 682
    .line 683
    if-nez v32, :cond_1d

    .line 684
    .line 685
    const/16 v32, 0x0

    .line 686
    .line 687
    goto :goto_18

    .line 688
    :cond_1d
    add-int/lit8 v4, v20, 0x1

    .line 689
    .line 690
    div-int/lit8 v19, v25, 0x3

    .line 691
    .line 692
    shl-int/lit8 v19, v19, 0x1

    .line 693
    .line 694
    add-int/lit8 v19, v19, 0x1

    .line 695
    .line 696
    aget-object v20, v8, v20

    .line 697
    .line 698
    aput-object v20, v15, v19

    .line 699
    .line 700
    goto :goto_17

    .line 701
    :cond_1e
    move/from16 v7, v19

    .line 702
    .line 703
    goto :goto_18

    .line 704
    :cond_1f
    move/from16 v7, v19

    .line 705
    .line 706
    add-int/lit8 v4, v20, 0x1

    .line 707
    .line 708
    div-int/lit8 v19, v25, 0x3

    .line 709
    .line 710
    shl-int/lit8 v19, v19, 0x1

    .line 711
    .line 712
    add-int/lit8 v19, v19, 0x1

    .line 713
    .line 714
    aget-object v20, v8, v20

    .line 715
    .line 716
    aput-object v20, v15, v19

    .line 717
    .line 718
    :goto_17
    move/from16 v20, v4

    .line 719
    .line 720
    :goto_18
    shl-int/lit8 v4, v33, 0x1

    .line 721
    .line 722
    aget-object v7, v8, v4

    .line 723
    .line 724
    move/from16 v33, v4

    .line 725
    .line 726
    instance-of v4, v7, Ljava/lang/reflect/Field;

    .line 727
    .line 728
    if-eqz v4, :cond_20

    .line 729
    .line 730
    check-cast v7, Ljava/lang/reflect/Field;

    .line 731
    .line 732
    goto :goto_19

    .line 733
    :cond_20
    check-cast v7, Ljava/lang/String;

    .line 734
    .line 735
    invoke-static {v0, v7}, Laehf;->d(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 736
    .line 737
    .line 738
    move-result-object v7

    .line 739
    aput-object v7, v8, v33

    .line 740
    .line 741
    add-int/lit8 v4, v26, 0x1

    .line 742
    .line 743
    aput v25, v9, v26

    .line 744
    .line 745
    move/from16 v26, v4

    .line 746
    .line 747
    :goto_19
    move-object/from16 v37, v8

    .line 748
    .line 749
    invoke-virtual {v2, v7}, Lsun/misc/Unsafe;->objectFieldOffset(Ljava/lang/reflect/Field;)J

    .line 750
    .line 751
    .line 752
    move-result-wide v7

    .line 753
    long-to-int v4, v7

    .line 754
    add-int/lit8 v7, v33, 0x1

    .line 755
    .line 756
    aget-object v8, v37, v7

    .line 757
    .line 758
    move/from16 v33, v4

    .line 759
    .line 760
    instance-of v4, v8, Ljava/lang/reflect/Field;

    .line 761
    .line 762
    if-eqz v4, :cond_21

    .line 763
    .line 764
    check-cast v8, Ljava/lang/reflect/Field;

    .line 765
    .line 766
    goto :goto_1a

    .line 767
    :cond_21
    check-cast v8, Ljava/lang/String;

    .line 768
    .line 769
    invoke-static {v0, v8}, Laehf;->d(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 770
    .line 771
    .line 772
    move-result-object v8

    .line 773
    aput-object v8, v37, v7

    .line 774
    .line 775
    :goto_1a
    invoke-virtual {v2, v8}, Lsun/misc/Unsafe;->objectFieldOffset(Ljava/lang/reflect/Field;)J

    .line 776
    .line 777
    .line 778
    move-result-wide v7

    .line 779
    long-to-int v4, v7

    .line 780
    move-object/from16 v35, v3

    .line 781
    .line 782
    move-object/from16 v34, v9

    .line 783
    .line 784
    move/from16 v7, v32

    .line 785
    .line 786
    const/4 v3, 0x0

    .line 787
    const/16 v19, 0x1

    .line 788
    .line 789
    move/from16 v32, v4

    .line 790
    .line 791
    move/from16 v4, v33

    .line 792
    .line 793
    move/from16 v33, v6

    .line 794
    .line 795
    goto/16 :goto_22

    .line 796
    .line 797
    :cond_22
    move-object/from16 v37, v8

    .line 798
    .line 799
    add-int/lit8 v7, v20, 0x1

    .line 800
    .line 801
    aget-object v8, v37, v20

    .line 802
    .line 803
    check-cast v8, Ljava/lang/String;

    .line 804
    .line 805
    invoke-static {v0, v8}, Laehf;->d(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 806
    .line 807
    .line 808
    move-result-object v8

    .line 809
    move/from16 v33, v7

    .line 810
    .line 811
    const/16 v7, 0x9

    .line 812
    .line 813
    if-eq v6, v7, :cond_29

    .line 814
    .line 815
    const/16 v7, 0x11

    .line 816
    .line 817
    if-eq v6, v7, :cond_29

    .line 818
    .line 819
    const/16 v7, 0x1b

    .line 820
    .line 821
    if-eq v6, v7, :cond_28

    .line 822
    .line 823
    const/16 v7, 0x31

    .line 824
    .line 825
    if-ne v6, v7, :cond_23

    .line 826
    .line 827
    add-int/lit8 v20, v20, 0x2

    .line 828
    .line 829
    move-object/from16 v34, v9

    .line 830
    .line 831
    const/4 v9, 0x1

    .line 832
    goto :goto_1c

    .line 833
    :cond_23
    const/16 v7, 0xc

    .line 834
    .line 835
    if-eq v6, v7, :cond_26

    .line 836
    .line 837
    const/16 v7, 0x1e

    .line 838
    .line 839
    if-eq v6, v7, :cond_26

    .line 840
    .line 841
    const/16 v7, 0x2c

    .line 842
    .line 843
    if-eq v6, v7, :cond_26

    .line 844
    .line 845
    const/16 v7, 0x32

    .line 846
    .line 847
    if-ne v6, v7, :cond_25

    .line 848
    .line 849
    add-int/lit8 v7, v20, 0x2

    .line 850
    .line 851
    add-int/lit8 v34, v27, 0x1

    .line 852
    .line 853
    aput v25, v9, v27

    .line 854
    .line 855
    div-int/lit8 v27, v25, 0x3

    .line 856
    .line 857
    aget-object v33, v37, v33

    .line 858
    .line 859
    const/16 v19, 0x1

    .line 860
    .line 861
    shl-int/lit8 v27, v27, 0x1

    .line 862
    .line 863
    aput-object v33, v15, v27

    .line 864
    .line 865
    if-eqz v32, :cond_24

    .line 866
    .line 867
    add-int/lit8 v27, v27, 0x1

    .line 868
    .line 869
    add-int/lit8 v20, v20, 0x3

    .line 870
    .line 871
    aget-object v7, v37, v7

    .line 872
    .line 873
    aput-object v7, v15, v27

    .line 874
    .line 875
    move/from16 v7, v32

    .line 876
    .line 877
    move/from16 v27, v34

    .line 878
    .line 879
    goto :goto_1b

    .line 880
    :cond_24
    move/from16 v20, v7

    .line 881
    .line 882
    move/from16 v27, v34

    .line 883
    .line 884
    const/4 v7, 0x0

    .line 885
    :goto_1b
    move-object/from16 v34, v9

    .line 886
    .line 887
    goto :goto_1f

    .line 888
    :cond_25
    move-object/from16 v34, v9

    .line 889
    .line 890
    goto :goto_1e

    .line 891
    :cond_26
    invoke-virtual/range {v22 .. v22}, Laehk;->c()I

    .line 892
    .line 893
    .line 894
    move-result v7

    .line 895
    move-object/from16 v34, v9

    .line 896
    .line 897
    const/4 v9, 0x1

    .line 898
    if-eq v7, v9, :cond_27

    .line 899
    .line 900
    if-nez v32, :cond_27

    .line 901
    .line 902
    move/from16 v20, v33

    .line 903
    .line 904
    const/4 v7, 0x0

    .line 905
    goto :goto_1f

    .line 906
    :cond_27
    add-int/lit8 v20, v20, 0x2

    .line 907
    .line 908
    div-int/lit8 v7, v25, 0x3

    .line 909
    .line 910
    shl-int/2addr v7, v9

    .line 911
    add-int/2addr v7, v9

    .line 912
    aget-object v19, v37, v33

    .line 913
    .line 914
    aput-object v19, v15, v7

    .line 915
    .line 916
    goto :goto_1d

    .line 917
    :cond_28
    move-object/from16 v34, v9

    .line 918
    .line 919
    const/4 v9, 0x1

    .line 920
    add-int/lit8 v20, v20, 0x2

    .line 921
    .line 922
    :goto_1c
    div-int/lit8 v7, v25, 0x3

    .line 923
    .line 924
    shl-int/2addr v7, v9

    .line 925
    add-int/2addr v7, v9

    .line 926
    aget-object v19, v37, v33

    .line 927
    .line 928
    aput-object v19, v15, v7

    .line 929
    .line 930
    :goto_1d
    move/from16 v7, v32

    .line 931
    .line 932
    goto :goto_1f

    .line 933
    :cond_29
    move-object/from16 v34, v9

    .line 934
    .line 935
    const/4 v9, 0x1

    .line 936
    div-int/lit8 v7, v25, 0x3

    .line 937
    .line 938
    shl-int/2addr v7, v9

    .line 939
    add-int/2addr v7, v9

    .line 940
    invoke-virtual {v8}, Ljava/lang/reflect/Field;->getType()Ljava/lang/Class;

    .line 941
    .line 942
    .line 943
    move-result-object v9

    .line 944
    aput-object v9, v15, v7

    .line 945
    .line 946
    :goto_1e
    move/from16 v7, v32

    .line 947
    .line 948
    move/from16 v20, v33

    .line 949
    .line 950
    :goto_1f
    invoke-virtual {v2, v8}, Lsun/misc/Unsafe;->objectFieldOffset(Ljava/lang/reflect/Field;)J

    .line 951
    .line 952
    .line 953
    move-result-wide v8

    .line 954
    long-to-int v8, v8

    .line 955
    and-int/lit16 v9, v5, 0x1000

    .line 956
    .line 957
    const v32, 0xfffff

    .line 958
    .line 959
    .line 960
    if-eqz v9, :cond_2d

    .line 961
    .line 962
    const/16 v9, 0x11

    .line 963
    .line 964
    if-gt v6, v9, :cond_2d

    .line 965
    .line 966
    add-int/lit8 v9, v4, 0x1

    .line 967
    .line 968
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 969
    .line 970
    .line 971
    move-result v4

    .line 972
    move/from16 v33, v6

    .line 973
    .line 974
    const v6, 0xd800

    .line 975
    .line 976
    .line 977
    if-lt v4, v6, :cond_2b

    .line 978
    .line 979
    and-int/lit16 v4, v4, 0x1fff

    .line 980
    .line 981
    const/16 v16, 0xd

    .line 982
    .line 983
    :goto_20
    add-int/lit8 v32, v9, 0x1

    .line 984
    .line 985
    invoke-virtual {v3, v9}, Ljava/lang/String;->charAt(I)C

    .line 986
    .line 987
    .line 988
    move-result v9

    .line 989
    if-lt v9, v6, :cond_2a

    .line 990
    .line 991
    and-int/lit16 v9, v9, 0x1fff

    .line 992
    .line 993
    shl-int v9, v9, v16

    .line 994
    .line 995
    or-int/2addr v4, v9

    .line 996
    add-int/lit8 v16, v16, 0xd

    .line 997
    .line 998
    move/from16 v9, v32

    .line 999
    .line 1000
    goto :goto_20

    .line 1001
    :cond_2a
    shl-int v9, v9, v16

    .line 1002
    .line 1003
    or-int/2addr v4, v9

    .line 1004
    move/from16 v9, v32

    .line 1005
    .line 1006
    :cond_2b
    const/16 v19, 0x1

    .line 1007
    .line 1008
    shl-int/lit8 v16, v23, 0x1

    .line 1009
    .line 1010
    div-int/lit8 v32, v4, 0x20

    .line 1011
    .line 1012
    add-int v16, v16, v32

    .line 1013
    .line 1014
    aget-object v6, v37, v16

    .line 1015
    .line 1016
    move-object/from16 v35, v3

    .line 1017
    .line 1018
    instance-of v3, v6, Ljava/lang/reflect/Field;

    .line 1019
    .line 1020
    if-eqz v3, :cond_2c

    .line 1021
    .line 1022
    check-cast v6, Ljava/lang/reflect/Field;

    .line 1023
    .line 1024
    goto :goto_21

    .line 1025
    :cond_2c
    check-cast v6, Ljava/lang/String;

    .line 1026
    .line 1027
    invoke-static {v0, v6}, Laehf;->d(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 1028
    .line 1029
    .line 1030
    move-result-object v6

    .line 1031
    aput-object v6, v37, v16

    .line 1032
    .line 1033
    :goto_21
    move/from16 v16, v4

    .line 1034
    .line 1035
    invoke-virtual {v2, v6}, Lsun/misc/Unsafe;->objectFieldOffset(Ljava/lang/reflect/Field;)J

    .line 1036
    .line 1037
    .line 1038
    move-result-wide v3

    .line 1039
    long-to-int v4, v3

    .line 1040
    rem-int/lit8 v3, v16, 0x20

    .line 1041
    .line 1042
    move/from16 v32, v4

    .line 1043
    .line 1044
    move v4, v8

    .line 1045
    move/from16 v36, v9

    .line 1046
    .line 1047
    goto :goto_22

    .line 1048
    :cond_2d
    move-object/from16 v35, v3

    .line 1049
    .line 1050
    move/from16 v33, v6

    .line 1051
    .line 1052
    const/16 v19, 0x1

    .line 1053
    .line 1054
    move/from16 v36, v4

    .line 1055
    .line 1056
    move v4, v8

    .line 1057
    const/4 v3, 0x0

    .line 1058
    :goto_22
    add-int/lit8 v6, v25, 0x1

    .line 1059
    .line 1060
    aput v30, v24, v25

    .line 1061
    .line 1062
    add-int/lit8 v8, v25, 0x2

    .line 1063
    .line 1064
    and-int/lit16 v9, v5, 0x200

    .line 1065
    .line 1066
    if-eqz v9, :cond_2e

    .line 1067
    .line 1068
    const/high16 v9, 0x20000000

    .line 1069
    .line 1070
    goto :goto_23

    .line 1071
    :cond_2e
    const/4 v9, 0x0

    .line 1072
    :goto_23
    and-int/lit16 v5, v5, 0x100

    .line 1073
    .line 1074
    if-eqz v5, :cond_2f

    .line 1075
    .line 1076
    const/high16 v5, 0x10000000

    .line 1077
    .line 1078
    goto :goto_24

    .line 1079
    :cond_2f
    const/4 v5, 0x0

    .line 1080
    :goto_24
    if-eqz v7, :cond_30

    .line 1081
    .line 1082
    const/high16 v7, -0x80000000

    .line 1083
    .line 1084
    goto :goto_25

    .line 1085
    :cond_30
    const/4 v7, 0x0

    .line 1086
    :goto_25
    shl-int/lit8 v16, v33, 0x14

    .line 1087
    .line 1088
    or-int/2addr v9, v5

    .line 1089
    or-int/2addr v9, v7

    .line 1090
    or-int v9, v9, v16

    .line 1091
    .line 1092
    or-int/2addr v9, v4

    .line 1093
    aput v9, v24, v6

    .line 1094
    .line 1095
    add-int/lit8 v25, v25, 0x3

    .line 1096
    .line 1097
    shl-int/lit8 v3, v3, 0x14

    .line 1098
    .line 1099
    or-int v3, v3, v32

    .line 1100
    .line 1101
    aput v3, v24, v8

    .line 1102
    .line 1103
    move/from16 v6, v28

    .line 1104
    .line 1105
    move/from16 v5, v29

    .line 1106
    .line 1107
    move-object/from16 v7, v31

    .line 1108
    .line 1109
    move-object/from16 v9, v34

    .line 1110
    .line 1111
    move-object/from16 v3, v35

    .line 1112
    .line 1113
    move/from16 v4, v36

    .line 1114
    .line 1115
    move-object/from16 v8, v37

    .line 1116
    .line 1117
    goto/16 :goto_10

    .line 1118
    .line 1119
    :cond_31
    move/from16 v28, v6

    .line 1120
    .line 1121
    move-object/from16 v34, v9

    .line 1122
    .line 1123
    new-instance v2, Laehf;

    .line 1124
    .line 1125
    move v9, v10

    .line 1126
    move v5, v13

    .line 1127
    move v6, v14

    .line 1128
    move-object v4, v15

    .line 1129
    move-object/from16 v3, v24

    .line 1130
    .line 1131
    move/from16 v10, v28

    .line 1132
    .line 1133
    move-object/from16 v8, v34

    .line 1134
    .line 1135
    invoke-direct/range {v2 .. v12}, Laehf;-><init>([I[Ljava/lang/Object;IILaehc;[IIILaehu;Laegz;)V

    .line 1136
    .line 1137
    .line 1138
    move-object v3, v2

    .line 1139
    :goto_26
    sget-object v0, Laegp;->a:[B

    .line 1140
    .line 1141
    move-object/from16 v0, p0

    .line 1142
    .line 1143
    iget-object v0, v0, Laehi;->b:Ljava/util/concurrent/ConcurrentMap;

    .line 1144
    .line 1145
    invoke-interface {v0, v1, v3}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1146
    .line 1147
    .line 1148
    move-result-object v0

    .line 1149
    check-cast v0, Laehl;

    .line 1150
    .line 1151
    if-eqz v0, :cond_32

    .line 1152
    .line 1153
    move-object v3, v0

    .line 1154
    :cond_32
    return-object v3

    .line 1155
    :cond_33
    check-cast v0, Laehr;

    .line 1156
    .line 1157
    throw v3

    .line 1158
    :cond_34
    new-instance v0, Ljava/lang/RuntimeException;

    .line 1159
    .line 1160
    const-string v1, "Lite gencode is primarily intended for Android use and uses sun.misc.Unsafe which is not available in the current environment. To run in this environment, you may need to switch to standard gencode."

    .line 1161
    .line 1162
    invoke-direct {v0, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 1163
    .line 1164
    .line 1165
    throw v0

    .line 1166
    :catch_0
    move-exception v0

    .line 1167
    new-instance v2, Ljava/lang/RuntimeException;

    .line 1168
    .line 1169
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 1170
    .line 1171
    .line 1172
    move-result-object v1

    .line 1173
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1174
    .line 1175
    .line 1176
    move-result-object v1

    .line 1177
    const-string v3, "Unable to get message info for "

    .line 1178
    .line 1179
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v1

    .line 1183
    invoke-direct {v2, v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1184
    .line 1185
    .line 1186
    throw v2

    .line 1187
    :cond_35
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1188
    .line 1189
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 1190
    .line 1191
    .line 1192
    move-result-object v1

    .line 1193
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1194
    .line 1195
    .line 1196
    move-result-object v1

    .line 1197
    const-string v2, "Unsupported message type: "

    .line 1198
    .line 1199
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v1

    .line 1203
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1204
    .line 1205
    .line 1206
    throw v0

    .line 1207
    :cond_36
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1208
    .line 1209
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 1210
    .line 1211
    .line 1212
    move-result-object v1

    .line 1213
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1214
    .line 1215
    .line 1216
    move-result-object v1

    .line 1217
    const-string v2, "Full runtime messages are not supported by this schema factory: "

    .line 1218
    .line 1219
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1220
    .line 1221
    .line 1222
    move-result-object v1

    .line 1223
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1224
    .line 1225
    .line 1226
    throw v0
.end method


# virtual methods
.method final a(Ljava/lang/Class;)Laehl;
    .locals 1

    .line 1
    iget-object v0, p0, Laehi;->b:Ljava/util/concurrent/ConcurrentMap;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0, p1}, Laehi;->c(Ljava/lang/Class;)Laehl;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    move-object p0, v0

    .line 15
    check-cast p0, Laehl;

    .line 16
    .line 17
    :goto_0
    return-object p0
.end method

.method public final b(Laegl;)Laehl;
    .locals 0

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0, p1}, Laehi;->a(Ljava/lang/Class;)Laehl;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
