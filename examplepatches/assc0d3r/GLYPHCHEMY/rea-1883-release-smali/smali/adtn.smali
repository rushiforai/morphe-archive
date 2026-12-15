.class public final Ladtn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Laday;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Laday;

    .line 2
    .line 3
    const-string v1, "([0-9a-fA-F]*:[0-9a-fA-F:.]*)|([\\d.]+)"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Laday;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Ladtn;->a:Laday;

    .line 9
    .line 10
    return-void
.end method

.method public static final a(Ljava/lang/String;)Ljava/lang/String;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string v1, "<this>"

    .line 6
    .line 7
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    const-string v1, ":"

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-static {v0, v1, v2}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/16 v3, 0xa

    .line 18
    .line 19
    const/16 v4, 0x3a

    .line 20
    .line 21
    const/4 v5, 0x4

    .line 22
    const/16 v6, 0x2e

    .line 23
    .line 24
    const/4 v7, 0x3

    .line 25
    const/4 v8, -0x1

    .line 26
    const/4 v10, 0x2

    .line 27
    const/4 v11, 0x1

    .line 28
    if-eqz v1, :cond_10

    .line 29
    .line 30
    const-string v1, "["

    .line 31
    .line 32
    invoke-static {v0, v1, v2}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_1

    .line 37
    .line 38
    const-string v1, "]"

    .line 39
    .line 40
    invoke-static {v0, v1, v2}, Lacyo;->W(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    add-int/2addr v1, v8

    .line 51
    invoke-static {v0, v11, v1}, Ladtn;->c(Ljava/lang/String;II)[B

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    invoke-static {v0, v2, v1}, Ladtn;->c(Ljava/lang/String;II)[B

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    :goto_0
    if-eqz v1, :cond_6c

    .line 65
    .line 66
    move v12, v2

    .line 67
    :goto_1
    if-ge v12, v3, :cond_2

    .line 68
    .line 69
    aget-byte v13, v1, v12

    .line 70
    .line 71
    if-nez v13, :cond_4

    .line 72
    .line 73
    add-int/lit8 v12, v12, 0x1

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_2
    aget-byte v3, v1, v3

    .line 77
    .line 78
    if-ne v3, v8, :cond_4

    .line 79
    .line 80
    const/16 v3, 0xb

    .line 81
    .line 82
    aget-byte v3, v1, v3

    .line 83
    .line 84
    if-ne v3, v8, :cond_4

    .line 85
    .line 86
    new-instance v3, Laczp;

    .line 87
    .line 88
    const/16 v12, 0xc

    .line 89
    .line 90
    const/16 v13, 0xf

    .line 91
    .line 92
    invoke-direct {v3, v12, v13}, Laczp;-><init>(II)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v3}, Laczn;->a()Z

    .line 96
    .line 97
    .line 98
    move-result v12

    .line 99
    if-eqz v12, :cond_3

    .line 100
    .line 101
    new-array v1, v2, [B

    .line 102
    .line 103
    goto :goto_2

    .line 104
    :cond_3
    invoke-virtual {v3}, Laczp;->d()Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object v12

    .line 108
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 109
    .line 110
    .line 111
    move-result v12

    .line 112
    invoke-virtual {v3}, Laczp;->c()Ljava/lang/Integer;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 117
    .line 118
    .line 119
    move-result v3

    .line 120
    add-int/2addr v3, v11

    .line 121
    invoke-static {v1, v12, v3}, Lacsp;->i([BII)[B

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    :cond_4
    :goto_2
    array-length v3, v1

    .line 126
    const/16 v12, 0x10

    .line 127
    .line 128
    if-ne v3, v12, :cond_d

    .line 129
    .line 130
    if-nez v1, :cond_5

    .line 131
    .line 132
    const-string v0, "address"

    .line 133
    .line 134
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    :cond_5
    move v0, v2

    .line 138
    move v6, v0

    .line 139
    :goto_3
    if-ge v0, v3, :cond_8

    .line 140
    .line 141
    move v7, v0

    .line 142
    :goto_4
    if-ge v7, v12, :cond_6

    .line 143
    .line 144
    aget-byte v9, v1, v7

    .line 145
    .line 146
    if-nez v9, :cond_6

    .line 147
    .line 148
    add-int/lit8 v9, v7, 0x1

    .line 149
    .line 150
    aget-byte v9, v1, v9

    .line 151
    .line 152
    if-nez v9, :cond_6

    .line 153
    .line 154
    add-int/lit8 v7, v7, 0x2

    .line 155
    .line 156
    goto :goto_4

    .line 157
    :cond_6
    sub-int v9, v7, v0

    .line 158
    .line 159
    if-le v9, v6, :cond_7

    .line 160
    .line 161
    if-lt v9, v5, :cond_7

    .line 162
    .line 163
    move v8, v0

    .line 164
    move v6, v9

    .line 165
    :cond_7
    add-int/lit8 v0, v7, 0x2

    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_8
    new-instance v0, Ladzg;

    .line 169
    .line 170
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 171
    .line 172
    .line 173
    :goto_5
    if-ge v2, v3, :cond_c

    .line 174
    .line 175
    if-ne v2, v8, :cond_9

    .line 176
    .line 177
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 178
    .line 179
    .line 180
    add-int/2addr v2, v6

    .line 181
    if-ne v2, v12, :cond_b

    .line 182
    .line 183
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 184
    .line 185
    .line 186
    goto :goto_6

    .line 187
    :cond_9
    if-lez v2, :cond_a

    .line 188
    .line 189
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 190
    .line 191
    .line 192
    :cond_a
    aget-byte v5, v1, v2

    .line 193
    .line 194
    sget v7, Ladto;->a:I

    .line 195
    .line 196
    and-int/lit16 v5, v5, 0xff

    .line 197
    .line 198
    add-int/lit8 v7, v2, 0x1

    .line 199
    .line 200
    aget-byte v7, v1, v7

    .line 201
    .line 202
    shl-int/lit8 v5, v5, 0x8

    .line 203
    .line 204
    and-int/lit16 v7, v7, 0xff

    .line 205
    .line 206
    or-int/2addr v5, v7

    .line 207
    int-to-long v9, v5

    .line 208
    invoke-virtual {v0, v9, v10}, Ladzg;->V(J)V

    .line 209
    .line 210
    .line 211
    add-int/lit8 v2, v2, 0x2

    .line 212
    .line 213
    :cond_b
    :goto_6
    goto :goto_5

    .line 214
    :cond_c
    invoke-virtual {v0}, Ladzg;->p()Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v9

    .line 218
    return-object v9

    .line 219
    :cond_d
    if-ne v3, v5, :cond_f

    .line 220
    .line 221
    if-nez v1, :cond_e

    .line 222
    .line 223
    const-string v0, "address"

    .line 224
    .line 225
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    const/4 v9, 0x0

    .line 229
    goto :goto_7

    .line 230
    :cond_e
    move-object v9, v1

    .line 231
    :goto_7
    new-instance v0, Ladzg;

    .line 232
    .line 233
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 234
    .line 235
    .line 236
    aget-byte v1, v9, v2

    .line 237
    .line 238
    sget v2, Ladto;->a:I

    .line 239
    .line 240
    and-int/lit16 v1, v1, 0xff

    .line 241
    .line 242
    int-to-long v1, v1

    .line 243
    invoke-virtual {v0, v1, v2}, Ladzg;->Y(J)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v0, v6}, Ladzg;->N(I)V

    .line 247
    .line 248
    .line 249
    aget-byte v1, v9, v11

    .line 250
    .line 251
    and-int/lit16 v1, v1, 0xff

    .line 252
    .line 253
    int-to-long v1, v1

    .line 254
    invoke-virtual {v0, v1, v2}, Ladzg;->Y(J)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v0, v6}, Ladzg;->N(I)V

    .line 258
    .line 259
    .line 260
    aget-byte v1, v9, v10

    .line 261
    .line 262
    and-int/lit16 v1, v1, 0xff

    .line 263
    .line 264
    int-to-long v1, v1

    .line 265
    invoke-virtual {v0, v1, v2}, Ladzg;->Y(J)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v0, v6}, Ladzg;->N(I)V

    .line 269
    .line 270
    .line 271
    aget-byte v1, v9, v7

    .line 272
    .line 273
    and-int/lit16 v1, v1, 0xff

    .line 274
    .line 275
    int-to-long v1, v1

    .line 276
    invoke-virtual {v0, v1, v2}, Ladzg;->Y(J)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v0}, Ladzg;->p()Ljava/lang/String;

    .line 280
    .line 281
    .line 282
    move-result-object v9

    .line 283
    return-object v9

    .line 284
    :cond_f
    new-instance v1, Ljava/lang/AssertionError;

    .line 285
    .line 286
    const/16 v2, 0x27

    .line 287
    .line 288
    const-string v3, "Invalid IPv6 address: \'"

    .line 289
    .line 290
    invoke-static {v2, v0, v3}, La;->ci(BLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    invoke-direct {v1, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 295
    .line 296
    .line 297
    throw v1

    .line 298
    :cond_10
    if-nez v0, :cond_11

    .line 299
    .line 300
    const-string v1, "host"

    .line 301
    .line 302
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    :cond_11
    new-instance v1, Ladzg;

    .line 306
    .line 307
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 308
    .line 309
    .line 310
    invoke-virtual {v1, v0}, Ladzg;->W(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    new-instance v0, Ladzg;

    .line 314
    .line 315
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 316
    .line 317
    .line 318
    :goto_8
    invoke-virtual {v1}, Ladzg;->C()Z

    .line 319
    .line 320
    .line 321
    move-result v12

    .line 322
    const/16 v13, 0x7f

    .line 323
    .line 324
    const/16 v14, 0x80

    .line 325
    .line 326
    if-nez v12, :cond_32

    .line 327
    .line 328
    move v15, v10

    .line 329
    iget-wide v9, v1, Ladzg;->b:J

    .line 330
    .line 331
    const-wide/16 v16, 0x0

    .line 332
    .line 333
    cmp-long v9, v9, v16

    .line 334
    .line 335
    if-eqz v9, :cond_31

    .line 336
    .line 337
    const-wide/16 v9, 0x0

    .line 338
    .line 339
    invoke-virtual {v1, v9, v10}, Ladzg;->c(J)B

    .line 340
    .line 341
    .line 342
    move-result v9

    .line 343
    and-int/lit16 v10, v9, 0x80

    .line 344
    .line 345
    const v16, 0xfffd

    .line 346
    .line 347
    .line 348
    if-nez v10, :cond_12

    .line 349
    .line 350
    and-int/lit8 v10, v9, 0x7f

    .line 351
    .line 352
    move/from16 v17, v3

    .line 353
    .line 354
    move v7, v11

    .line 355
    move/from16 v19, v7

    .line 356
    .line 357
    move v3, v2

    .line 358
    goto :goto_a

    .line 359
    :cond_12
    and-int/lit16 v10, v9, 0xe0

    .line 360
    .line 361
    move/from16 v17, v3

    .line 362
    .line 363
    const/16 v3, 0xc0

    .line 364
    .line 365
    if-ne v10, v3, :cond_13

    .line 366
    .line 367
    and-int/lit8 v10, v9, 0x1f

    .line 368
    .line 369
    move/from16 v19, v11

    .line 370
    .line 371
    move v3, v14

    .line 372
    move v7, v15

    .line 373
    goto :goto_a

    .line 374
    :cond_13
    and-int/lit16 v3, v9, 0xf0

    .line 375
    .line 376
    const/16 v10, 0xe0

    .line 377
    .line 378
    if-ne v3, v10, :cond_14

    .line 379
    .line 380
    and-int/lit8 v10, v9, 0xf

    .line 381
    .line 382
    const/16 v3, 0x800

    .line 383
    .line 384
    goto :goto_9

    .line 385
    :cond_14
    and-int/lit16 v3, v9, 0xf8

    .line 386
    .line 387
    const/16 v10, 0xf0

    .line 388
    .line 389
    if-ne v3, v10, :cond_19

    .line 390
    .line 391
    and-int/lit8 v10, v9, 0x7

    .line 392
    .line 393
    const/high16 v3, 0x10000

    .line 394
    .line 395
    move v7, v5

    .line 396
    :goto_9
    move/from16 v19, v11

    .line 397
    .line 398
    :goto_a
    iget-wide v11, v1, Ladzg;->b:J

    .line 399
    .line 400
    int-to-long v4, v7

    .line 401
    cmp-long v11, v11, v4

    .line 402
    .line 403
    if-ltz v11, :cond_18

    .line 404
    .line 405
    move/from16 v9, v19

    .line 406
    .line 407
    :goto_b
    if-ge v9, v7, :cond_16

    .line 408
    .line 409
    int-to-long v11, v9

    .line 410
    move/from16 v22, v15

    .line 411
    .line 412
    invoke-virtual {v1, v11, v12}, Ladzg;->c(J)B

    .line 413
    .line 414
    .line 415
    move-result v15

    .line 416
    and-int/lit16 v2, v15, 0xc0

    .line 417
    .line 418
    if-ne v2, v14, :cond_15

    .line 419
    .line 420
    shl-int/lit8 v10, v10, 0x6

    .line 421
    .line 422
    and-int/lit8 v15, v15, 0x3f

    .line 423
    .line 424
    or-int/2addr v10, v15

    .line 425
    add-int/lit8 v9, v9, 0x1

    .line 426
    .line 427
    move/from16 v15, v22

    .line 428
    .line 429
    goto :goto_b

    .line 430
    :cond_15
    invoke-virtual {v1, v11, v12}, Ladzg;->B(J)V

    .line 431
    .line 432
    .line 433
    goto :goto_c

    .line 434
    :cond_16
    move/from16 v22, v15

    .line 435
    .line 436
    invoke-virtual {v1, v4, v5}, Ladzg;->B(J)V

    .line 437
    .line 438
    .line 439
    const v2, 0x10ffff

    .line 440
    .line 441
    .line 442
    if-gt v10, v2, :cond_1a

    .line 443
    .line 444
    const v2, 0xd800

    .line 445
    .line 446
    .line 447
    if-lt v10, v2, :cond_17

    .line 448
    .line 449
    const v2, 0xe000

    .line 450
    .line 451
    .line 452
    if-lt v10, v2, :cond_1a

    .line 453
    .line 454
    :cond_17
    if-ge v10, v3, :cond_1b

    .line 455
    .line 456
    goto :goto_c

    .line 457
    :cond_18
    new-instance v0, Ljava/io/EOFException;

    .line 458
    .line 459
    iget-wide v1, v1, Ladzg;->b:J

    .line 460
    .line 461
    invoke-static {v9}, Ladzx;->i(B)Ljava/lang/String;

    .line 462
    .line 463
    .line 464
    move-result-object v3

    .line 465
    new-instance v4, Ljava/lang/StringBuilder;

    .line 466
    .line 467
    const-string v5, "size < "

    .line 468
    .line 469
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 473
    .line 474
    .line 475
    const-string v5, ": "

    .line 476
    .line 477
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 478
    .line 479
    .line 480
    invoke-virtual {v4, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 481
    .line 482
    .line 483
    const-string v1, " (to read code point prefixed 0x"

    .line 484
    .line 485
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 486
    .line 487
    .line 488
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 489
    .line 490
    .line 491
    const/16 v1, 0x29

    .line 492
    .line 493
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 494
    .line 495
    .line 496
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v1

    .line 500
    invoke-direct {v0, v1}, Ljava/io/EOFException;-><init>(Ljava/lang/String;)V

    .line 501
    .line 502
    .line 503
    throw v0

    .line 504
    :cond_19
    move/from16 v19, v11

    .line 505
    .line 506
    move/from16 v22, v15

    .line 507
    .line 508
    const-wide/16 v2, 0x1

    .line 509
    .line 510
    invoke-virtual {v1, v2, v3}, Ladzg;->B(J)V

    .line 511
    .line 512
    .line 513
    :cond_1a
    :goto_c
    move/from16 v10, v16

    .line 514
    .line 515
    :cond_1b
    sget-object v2, Ladxn;->a:Lysr;

    .line 516
    .line 517
    iget-object v3, v2, Lysr;->a:Ljava/lang/Object;

    .line 518
    .line 519
    check-cast v3, Ljava/lang/String;

    .line 520
    .line 521
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 522
    .line 523
    .line 524
    move-result v4

    .line 525
    shr-int/lit8 v4, v4, 0x2

    .line 526
    .line 527
    add-int/2addr v4, v8

    .line 528
    const/4 v5, 0x0

    .line 529
    :goto_d
    if-gt v5, v4, :cond_1d

    .line 530
    .line 531
    shr-int/lit8 v7, v10, 0x7

    .line 532
    .line 533
    add-int v9, v5, v4

    .line 534
    .line 535
    div-int/lit8 v9, v9, 0x2

    .line 536
    .line 537
    shl-int/lit8 v11, v9, 0x2

    .line 538
    .line 539
    invoke-virtual {v3, v11}, Ljava/lang/String;->charAt(I)C

    .line 540
    .line 541
    .line 542
    move-result v12

    .line 543
    shl-int/lit8 v12, v12, 0x7

    .line 544
    .line 545
    add-int/lit8 v11, v11, 0x1

    .line 546
    .line 547
    invoke-virtual {v3, v11}, Ljava/lang/String;->charAt(I)C

    .line 548
    .line 549
    .line 550
    move-result v11

    .line 551
    and-int/lit16 v7, v7, 0x3fff

    .line 552
    .line 553
    add-int/2addr v12, v11

    .line 554
    invoke-static {v7, v12}, Lacyo;->a(II)I

    .line 555
    .line 556
    .line 557
    move-result v7

    .line 558
    if-gez v7, :cond_1c

    .line 559
    .line 560
    add-int/lit8 v9, v9, -0x1

    .line 561
    .line 562
    move v4, v9

    .line 563
    goto :goto_e

    .line 564
    :cond_1c
    if-lez v7, :cond_1e

    .line 565
    .line 566
    add-int/lit8 v5, v9, 0x1

    .line 567
    .line 568
    :goto_e
    goto :goto_d

    .line 569
    :cond_1d
    neg-int v4, v5

    .line 570
    add-int/lit8 v9, v4, -0x1

    .line 571
    .line 572
    :cond_1e
    if-ltz v9, :cond_1f

    .line 573
    .line 574
    shl-int/lit8 v9, v9, 0x2

    .line 575
    .line 576
    goto :goto_f

    .line 577
    :cond_1f
    neg-int v4, v9

    .line 578
    add-int/lit8 v4, v4, -0x2

    .line 579
    .line 580
    shl-int/lit8 v9, v4, 0x2

    .line 581
    .line 582
    :goto_f
    add-int/lit8 v4, v9, 0x2

    .line 583
    .line 584
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 585
    .line 586
    .line 587
    move-result v4

    .line 588
    shl-int/lit8 v4, v4, 0x7

    .line 589
    .line 590
    add-int/lit8 v5, v9, 0x3

    .line 591
    .line 592
    invoke-virtual {v3, v5}, Ljava/lang/String;->charAt(I)C

    .line 593
    .line 594
    .line 595
    move-result v5

    .line 596
    add-int/2addr v4, v5

    .line 597
    add-int/lit8 v5, v9, 0x4

    .line 598
    .line 599
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 600
    .line 601
    .line 602
    move-result v7

    .line 603
    if-ge v5, v7, :cond_20

    .line 604
    .line 605
    add-int/lit8 v5, v9, 0x6

    .line 606
    .line 607
    invoke-virtual {v3, v5}, Ljava/lang/String;->charAt(I)C

    .line 608
    .line 609
    .line 610
    move-result v5

    .line 611
    shl-int/lit8 v5, v5, 0x7

    .line 612
    .line 613
    add-int/lit8 v9, v9, 0x7

    .line 614
    .line 615
    invoke-virtual {v3, v9}, Ljava/lang/String;->charAt(I)C

    .line 616
    .line 617
    .line 618
    move-result v3

    .line 619
    add-int/2addr v5, v3

    .line 620
    goto :goto_10

    .line 621
    :cond_20
    iget-object v3, v2, Lysr;->c:Ljava/lang/Object;

    .line 622
    .line 623
    check-cast v3, Ljava/lang/String;

    .line 624
    .line 625
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 626
    .line 627
    .line 628
    move-result v3

    .line 629
    shr-int/lit8 v5, v3, 0x2

    .line 630
    .line 631
    :goto_10
    and-int/lit8 v3, v10, 0x7f

    .line 632
    .line 633
    add-int/2addr v5, v8

    .line 634
    :goto_11
    if-gt v4, v5, :cond_22

    .line 635
    .line 636
    add-int v7, v4, v5

    .line 637
    .line 638
    div-int/lit8 v7, v7, 0x2

    .line 639
    .line 640
    shl-int/lit8 v9, v7, 0x2

    .line 641
    .line 642
    iget-object v11, v2, Lysr;->c:Ljava/lang/Object;

    .line 643
    .line 644
    check-cast v11, Ljava/lang/String;

    .line 645
    .line 646
    invoke-virtual {v11, v9}, Ljava/lang/String;->charAt(I)C

    .line 647
    .line 648
    .line 649
    move-result v9

    .line 650
    invoke-static {v3, v9}, Lacyo;->a(II)I

    .line 651
    .line 652
    .line 653
    move-result v9

    .line 654
    if-gez v9, :cond_21

    .line 655
    .line 656
    add-int/lit8 v7, v7, -0x1

    .line 657
    .line 658
    move v5, v7

    .line 659
    goto :goto_12

    .line 660
    :cond_21
    if-lez v9, :cond_23

    .line 661
    .line 662
    add-int/lit8 v7, v7, 0x1

    .line 663
    .line 664
    move v4, v7

    .line 665
    :goto_12
    goto :goto_11

    .line 666
    :cond_22
    neg-int v3, v4

    .line 667
    add-int/lit8 v7, v3, -0x1

    .line 668
    .line 669
    :cond_23
    if-ltz v7, :cond_24

    .line 670
    .line 671
    shl-int/lit8 v7, v7, 0x2

    .line 672
    .line 673
    goto :goto_13

    .line 674
    :cond_24
    neg-int v3, v7

    .line 675
    add-int/lit8 v3, v3, -0x2

    .line 676
    .line 677
    shl-int/lit8 v7, v3, 0x2

    .line 678
    .line 679
    :goto_13
    iget-object v3, v2, Lysr;->c:Ljava/lang/Object;

    .line 680
    .line 681
    add-int/lit8 v4, v7, 0x1

    .line 682
    .line 683
    check-cast v3, Ljava/lang/String;

    .line 684
    .line 685
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 686
    .line 687
    .line 688
    move-result v4

    .line 689
    const/16 v5, 0x40

    .line 690
    .line 691
    if-ge v4, v5, :cond_25

    .line 692
    .line 693
    add-int/lit8 v5, v7, 0x2

    .line 694
    .line 695
    invoke-virtual {v3, v5}, Ljava/lang/String;->charAt(I)C

    .line 696
    .line 697
    .line 698
    move-result v5

    .line 699
    shl-int/lit8 v5, v5, 0x7

    .line 700
    .line 701
    add-int/lit8 v7, v7, 0x3

    .line 702
    .line 703
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 704
    .line 705
    .line 706
    move-result v3

    .line 707
    add-int/2addr v5, v3

    .line 708
    iget-object v2, v2, Lysr;->b:Ljava/lang/Object;

    .line 709
    .line 710
    add-int/2addr v4, v5

    .line 711
    check-cast v2, Ljava/lang/String;

    .line 712
    .line 713
    invoke-virtual {v0, v2, v5, v4}, Ladzg;->S(Ljava/lang/String;II)V

    .line 714
    .line 715
    .line 716
    goto/16 :goto_14

    .line 717
    .line 718
    :cond_25
    const/16 v2, 0x50

    .line 719
    .line 720
    if-ge v4, v2, :cond_26

    .line 721
    .line 722
    add-int/lit8 v2, v7, 0x3

    .line 723
    .line 724
    add-int/lit8 v7, v7, 0x2

    .line 725
    .line 726
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 727
    .line 728
    .line 729
    move-result v5

    .line 730
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 731
    .line 732
    .line 733
    move-result v2

    .line 734
    and-int/lit8 v4, v4, 0xf

    .line 735
    .line 736
    shl-int/lit8 v4, v4, 0xe

    .line 737
    .line 738
    shl-int/lit8 v5, v5, 0x7

    .line 739
    .line 740
    or-int/2addr v4, v5

    .line 741
    or-int/2addr v4, v2

    .line 742
    sub-int/2addr v10, v4

    .line 743
    invoke-virtual {v0, v10}, Ladzg;->T(I)V

    .line 744
    .line 745
    .line 746
    goto/16 :goto_14

    .line 747
    .line 748
    :cond_26
    const/16 v2, 0x60

    .line 749
    .line 750
    if-ge v4, v2, :cond_27

    .line 751
    .line 752
    add-int/lit8 v2, v7, 0x3

    .line 753
    .line 754
    add-int/lit8 v7, v7, 0x2

    .line 755
    .line 756
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 757
    .line 758
    .line 759
    move-result v5

    .line 760
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 761
    .line 762
    .line 763
    move-result v2

    .line 764
    and-int/lit8 v4, v4, 0xf

    .line 765
    .line 766
    shl-int/lit8 v4, v4, 0xe

    .line 767
    .line 768
    shl-int/lit8 v5, v5, 0x7

    .line 769
    .line 770
    or-int/2addr v4, v5

    .line 771
    or-int/2addr v4, v2

    .line 772
    add-int/2addr v10, v4

    .line 773
    invoke-virtual {v0, v10}, Ladzg;->T(I)V

    .line 774
    .line 775
    .line 776
    goto/16 :goto_14

    .line 777
    .line 778
    :cond_27
    const/16 v2, 0x77

    .line 779
    .line 780
    if-eq v4, v2, :cond_2f

    .line 781
    .line 782
    const/16 v2, 0x78

    .line 783
    .line 784
    if-ne v4, v2, :cond_28

    .line 785
    .line 786
    invoke-virtual {v0, v10}, Ladzg;->T(I)V

    .line 787
    .line 788
    .line 789
    goto/16 :goto_14

    .line 790
    .line 791
    :cond_28
    const/16 v2, 0x79

    .line 792
    .line 793
    if-ne v4, v2, :cond_29

    .line 794
    .line 795
    invoke-virtual {v0, v10}, Ladzg;->T(I)V

    .line 796
    .line 797
    .line 798
    goto/16 :goto_2a

    .line 799
    .line 800
    :cond_29
    const/16 v2, 0x7a

    .line 801
    .line 802
    if-ne v4, v2, :cond_2a

    .line 803
    .line 804
    add-int/lit8 v7, v7, 0x2

    .line 805
    .line 806
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 807
    .line 808
    .line 809
    move-result v2

    .line 810
    invoke-virtual {v0, v2}, Ladzg;->N(I)V

    .line 811
    .line 812
    .line 813
    goto :goto_14

    .line 814
    :cond_2a
    const/16 v2, 0x7b

    .line 815
    .line 816
    if-ne v4, v2, :cond_2b

    .line 817
    .line 818
    add-int/lit8 v7, v7, 0x2

    .line 819
    .line 820
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 821
    .line 822
    .line 823
    move-result v2

    .line 824
    or-int/2addr v2, v14

    .line 825
    invoke-virtual {v0, v2}, Ladzg;->N(I)V

    .line 826
    .line 827
    .line 828
    goto :goto_14

    .line 829
    :cond_2b
    const/16 v2, 0x7c

    .line 830
    .line 831
    if-ne v4, v2, :cond_2c

    .line 832
    .line 833
    add-int/lit8 v2, v7, 0x3

    .line 834
    .line 835
    add-int/lit8 v7, v7, 0x2

    .line 836
    .line 837
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 838
    .line 839
    .line 840
    move-result v4

    .line 841
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 842
    .line 843
    .line 844
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 845
    .line 846
    .line 847
    move-result v2

    .line 848
    invoke-virtual {v0, v2}, Ladzg;->N(I)V

    .line 849
    .line 850
    .line 851
    goto :goto_14

    .line 852
    :cond_2c
    const/16 v2, 0x7d

    .line 853
    .line 854
    if-ne v4, v2, :cond_2d

    .line 855
    .line 856
    add-int/lit8 v2, v7, 0x3

    .line 857
    .line 858
    add-int/lit8 v7, v7, 0x2

    .line 859
    .line 860
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 861
    .line 862
    .line 863
    move-result v4

    .line 864
    or-int/2addr v4, v14

    .line 865
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 866
    .line 867
    .line 868
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 869
    .line 870
    .line 871
    move-result v2

    .line 872
    invoke-virtual {v0, v2}, Ladzg;->N(I)V

    .line 873
    .line 874
    .line 875
    goto :goto_14

    .line 876
    :cond_2d
    const/16 v2, 0x7e

    .line 877
    .line 878
    if-ne v4, v2, :cond_2e

    .line 879
    .line 880
    add-int/lit8 v2, v7, 0x3

    .line 881
    .line 882
    add-int/lit8 v7, v7, 0x2

    .line 883
    .line 884
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 885
    .line 886
    .line 887
    move-result v4

    .line 888
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 889
    .line 890
    .line 891
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 892
    .line 893
    .line 894
    move-result v2

    .line 895
    or-int/2addr v2, v14

    .line 896
    invoke-virtual {v0, v2}, Ladzg;->N(I)V

    .line 897
    .line 898
    .line 899
    goto :goto_14

    .line 900
    :cond_2e
    if-ne v4, v13, :cond_30

    .line 901
    .line 902
    add-int/lit8 v2, v7, 0x3

    .line 903
    .line 904
    add-int/lit8 v7, v7, 0x2

    .line 905
    .line 906
    invoke-virtual {v3, v7}, Ljava/lang/String;->charAt(I)C

    .line 907
    .line 908
    .line 909
    move-result v4

    .line 910
    or-int/2addr v4, v14

    .line 911
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 912
    .line 913
    .line 914
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 915
    .line 916
    .line 917
    move-result v2

    .line 918
    or-int/2addr v2, v14

    .line 919
    invoke-virtual {v0, v2}, Ladzg;->N(I)V

    .line 920
    .line 921
    .line 922
    :cond_2f
    :goto_14
    move/from16 v3, v17

    .line 923
    .line 924
    move/from16 v11, v19

    .line 925
    .line 926
    move/from16 v10, v22

    .line 927
    .line 928
    const/4 v2, 0x0

    .line 929
    const/4 v5, 0x4

    .line 930
    const/4 v7, 0x3

    .line 931
    goto/16 :goto_8

    .line 932
    .line 933
    :cond_30
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 934
    .line 935
    const-string v1, "unexpected rangesIndex for "

    .line 936
    .line 937
    invoke-static {v10, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 938
    .line 939
    .line 940
    move-result-object v1

    .line 941
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 942
    .line 943
    .line 944
    throw v0

    .line 945
    :cond_31
    new-instance v0, Ljava/io/EOFException;

    .line 946
    .line 947
    invoke-direct {v0}, Ljava/io/EOFException;-><init>()V

    .line 948
    .line 949
    .line 950
    throw v0

    .line 951
    :cond_32
    move/from16 v17, v3

    .line 952
    .line 953
    move/from16 v19, v11

    .line 954
    .line 955
    invoke-virtual {v0}, Ladzg;->p()Ljava/lang/String;

    .line 956
    .line 957
    .line 958
    move-result-object v0

    .line 959
    sget-object v2, Ljava/text/Normalizer$Form;->NFC:Ljava/text/Normalizer$Form;

    .line 960
    .line 961
    invoke-static {v0, v2}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    .line 962
    .line 963
    .line 964
    move-result-object v0

    .line 965
    const-string v2, "normalize(...)"

    .line 966
    .line 967
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 968
    .line 969
    .line 970
    invoke-virtual {v1, v0}, Ladzg;->W(Ljava/lang/String;)V

    .line 971
    .line 972
    .line 973
    sget-object v0, Ladxo;->a:Ljava/lang/String;

    .line 974
    .line 975
    invoke-virtual {v1}, Ladzg;->p()Ljava/lang/String;

    .line 976
    .line 977
    .line 978
    move-result-object v0

    .line 979
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 980
    .line 981
    .line 982
    move-result v7

    .line 983
    new-instance v9, Ladzg;

    .line 984
    .line 985
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 986
    .line 987
    .line 988
    const/4 v1, 0x0

    .line 989
    :goto_15
    const/16 v11, 0x2d

    .line 990
    .line 991
    const/16 v15, 0x24

    .line 992
    .line 993
    const v2, 0x7fffffff

    .line 994
    .line 995
    .line 996
    if-ge v1, v7, :cond_48

    .line 997
    .line 998
    invoke-static {v0, v6, v1}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 999
    .line 1000
    .line 1001
    move-result v3

    .line 1002
    if-ne v3, v8, :cond_33

    .line 1003
    .line 1004
    move v3, v7

    .line 1005
    :cond_33
    move v4, v2

    .line 1006
    sget-object v2, Ladxo;->a:Ljava/lang/String;

    .line 1007
    .line 1008
    move v5, v4

    .line 1009
    const/4 v4, 0x4

    .line 1010
    move/from16 v16, v5

    .line 1011
    .line 1012
    const/4 v5, 0x1

    .line 1013
    move/from16 v18, v3

    .line 1014
    .line 1015
    const/4 v3, 0x0

    .line 1016
    move/from16 v10, v16

    .line 1017
    .line 1018
    move/from16 v12, v18

    .line 1019
    .line 1020
    invoke-static/range {v0 .. v5}, Lacyo;->X(Ljava/lang/String;ILjava/lang/String;IIZ)Z

    .line 1021
    .line 1022
    .line 1023
    move-result v2

    .line 1024
    if-nez v2, :cond_34

    .line 1025
    .line 1026
    invoke-virtual {v9, v0, v1, v12}, Ladzg;->S(Ljava/lang/String;II)V

    .line 1027
    .line 1028
    .line 1029
    move/from16 v23, v10

    .line 1030
    .line 1031
    goto/16 :goto_1f

    .line 1032
    .line 1033
    :cond_34
    add-int/lit8 v1, v1, 0x4

    .line 1034
    .line 1035
    new-instance v2, Ljava/util/ArrayList;

    .line 1036
    .line 1037
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 1038
    .line 1039
    .line 1040
    const/4 v3, 0x4

    .line 1041
    invoke-static {v0, v11, v12, v3}, Lacyo;->at(Ljava/lang/CharSequence;CII)I

    .line 1042
    .line 1043
    .line 1044
    move-result v4

    .line 1045
    if-lt v4, v1, :cond_3a

    .line 1046
    .line 1047
    :goto_16
    if-ge v1, v4, :cond_39

    .line 1048
    .line 1049
    add-int/lit8 v5, v1, 0x1

    .line 1050
    .line 1051
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 1052
    .line 1053
    .line 1054
    move-result v1

    .line 1055
    const/16 v3, 0x61

    .line 1056
    .line 1057
    if-lt v1, v3, :cond_35

    .line 1058
    .line 1059
    const/16 v3, 0x7b

    .line 1060
    .line 1061
    if-lt v1, v3, :cond_38

    .line 1062
    .line 1063
    :cond_35
    const/16 v3, 0x41

    .line 1064
    .line 1065
    if-lt v1, v3, :cond_36

    .line 1066
    .line 1067
    const/16 v3, 0x5b

    .line 1068
    .line 1069
    if-lt v1, v3, :cond_38

    .line 1070
    .line 1071
    :cond_36
    const/16 v3, 0x30

    .line 1072
    .line 1073
    if-lt v1, v3, :cond_37

    .line 1074
    .line 1075
    const/16 v3, 0x3a

    .line 1076
    .line 1077
    if-lt v1, v3, :cond_38

    .line 1078
    .line 1079
    :cond_37
    if-eq v1, v11, :cond_38

    .line 1080
    .line 1081
    move/from16 v23, v10

    .line 1082
    .line 1083
    goto/16 :goto_1d

    .line 1084
    .line 1085
    :cond_38
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1086
    .line 1087
    .line 1088
    move-result-object v1

    .line 1089
    invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 1090
    .line 1091
    .line 1092
    move v1, v5

    .line 1093
    goto :goto_16

    .line 1094
    :cond_39
    add-int/lit8 v1, v1, 0x1

    .line 1095
    .line 1096
    :cond_3a
    move v4, v14

    .line 1097
    const/4 v3, 0x0

    .line 1098
    const/16 v5, 0x48

    .line 1099
    .line 1100
    :goto_17
    if-ge v1, v12, :cond_46

    .line 1101
    .line 1102
    new-instance v13, Laczp;

    .line 1103
    .line 1104
    move/from16 v23, v10

    .line 1105
    .line 1106
    const v10, 0x7ffffffe

    .line 1107
    .line 1108
    .line 1109
    invoke-direct {v13, v15, v10}, Laczp;-><init>(II)V

    .line 1110
    .line 1111
    .line 1112
    invoke-static {v13, v15}, Lacyo;->z(Laczn;I)Laczn;

    .line 1113
    .line 1114
    .line 1115
    move-result-object v10

    .line 1116
    iget v13, v10, Laczn;->a:I

    .line 1117
    .line 1118
    iget v15, v10, Laczn;->b:I

    .line 1119
    .line 1120
    iget v10, v10, Laczn;->c:I

    .line 1121
    .line 1122
    if-lez v10, :cond_3b

    .line 1123
    .line 1124
    if-le v13, v15, :cond_3c

    .line 1125
    .line 1126
    :cond_3b
    if-gez v10, :cond_42

    .line 1127
    .line 1128
    if-gt v15, v13, :cond_42

    .line 1129
    .line 1130
    :cond_3c
    move v11, v3

    .line 1131
    move/from16 v14, v19

    .line 1132
    .line 1133
    :goto_18
    if-eq v1, v12, :cond_44

    .line 1134
    .line 1135
    add-int/lit8 v24, v1, 0x1

    .line 1136
    .line 1137
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 1138
    .line 1139
    .line 1140
    move-result v1

    .line 1141
    const/16 v8, 0x61

    .line 1142
    .line 1143
    if-lt v1, v8, :cond_3d

    .line 1144
    .line 1145
    const/16 v8, 0x7b

    .line 1146
    .line 1147
    if-ge v1, v8, :cond_3d

    .line 1148
    .line 1149
    add-int/lit8 v1, v1, -0x61

    .line 1150
    .line 1151
    goto :goto_19

    .line 1152
    :cond_3d
    const/16 v8, 0x41

    .line 1153
    .line 1154
    if-lt v1, v8, :cond_3e

    .line 1155
    .line 1156
    const/16 v8, 0x5b

    .line 1157
    .line 1158
    if-ge v1, v8, :cond_3e

    .line 1159
    .line 1160
    add-int/lit8 v1, v1, -0x41

    .line 1161
    .line 1162
    goto :goto_19

    .line 1163
    :cond_3e
    const/16 v8, 0x30

    .line 1164
    .line 1165
    if-lt v1, v8, :cond_44

    .line 1166
    .line 1167
    const/16 v8, 0x3a

    .line 1168
    .line 1169
    if-ge v1, v8, :cond_44

    .line 1170
    .line 1171
    add-int/lit8 v1, v1, -0x16

    .line 1172
    .line 1173
    :goto_19
    mul-int v21, v1, v14

    .line 1174
    .line 1175
    sub-int v8, v23, v21

    .line 1176
    .line 1177
    if-gt v11, v8, :cond_44

    .line 1178
    .line 1179
    add-int v11, v11, v21

    .line 1180
    .line 1181
    if-gt v13, v5, :cond_3f

    .line 1182
    .line 1183
    move/from16 v8, v19

    .line 1184
    .line 1185
    goto :goto_1a

    .line 1186
    :cond_3f
    add-int/lit8 v8, v5, 0x1a

    .line 1187
    .line 1188
    if-lt v13, v8, :cond_40

    .line 1189
    .line 1190
    const/16 v8, 0x1a

    .line 1191
    .line 1192
    goto :goto_1a

    .line 1193
    :cond_40
    sub-int v8, v13, v5

    .line 1194
    .line 1195
    :goto_1a
    if-lt v1, v8, :cond_41

    .line 1196
    .line 1197
    rsub-int/lit8 v1, v8, 0x24

    .line 1198
    .line 1199
    div-int v8, v23, v1

    .line 1200
    .line 1201
    if-gt v14, v8, :cond_44

    .line 1202
    .line 1203
    mul-int/2addr v14, v1

    .line 1204
    if-eq v13, v15, :cond_41

    .line 1205
    .line 1206
    add-int/2addr v13, v10

    .line 1207
    move/from16 v1, v24

    .line 1208
    .line 1209
    goto :goto_18

    .line 1210
    :cond_41
    move/from16 v1, v24

    .line 1211
    .line 1212
    goto :goto_1b

    .line 1213
    :cond_42
    move v11, v3

    .line 1214
    :goto_1b
    sub-int v5, v11, v3

    .line 1215
    .line 1216
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1217
    .line 1218
    .line 1219
    move-result v8

    .line 1220
    add-int/lit8 v8, v8, 0x1

    .line 1221
    .line 1222
    if-nez v3, :cond_43

    .line 1223
    .line 1224
    move/from16 v3, v19

    .line 1225
    .line 1226
    goto :goto_1c

    .line 1227
    :cond_43
    const/4 v3, 0x0

    .line 1228
    :goto_1c
    invoke-static {v5, v8, v3}, Ladxo;->a(IIZ)I

    .line 1229
    .line 1230
    .line 1231
    move-result v5

    .line 1232
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1233
    .line 1234
    .line 1235
    move-result v3

    .line 1236
    add-int/lit8 v3, v3, 0x1

    .line 1237
    .line 1238
    div-int v3, v11, v3

    .line 1239
    .line 1240
    sub-int v8, v23, v3

    .line 1241
    .line 1242
    if-gt v4, v8, :cond_44

    .line 1243
    .line 1244
    add-int/2addr v4, v3

    .line 1245
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1246
    .line 1247
    .line 1248
    move-result v3

    .line 1249
    add-int/lit8 v3, v3, 0x1

    .line 1250
    .line 1251
    rem-int/2addr v11, v3

    .line 1252
    const v3, 0x10ffff

    .line 1253
    .line 1254
    .line 1255
    if-le v4, v3, :cond_45

    .line 1256
    .line 1257
    :cond_44
    :goto_1d
    const/4 v0, 0x0

    .line 1258
    goto :goto_20

    .line 1259
    :cond_45
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v3

    .line 1263
    invoke-interface {v2, v11, v3}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 1264
    .line 1265
    .line 1266
    add-int/lit8 v3, v11, 0x1

    .line 1267
    .line 1268
    move/from16 v10, v23

    .line 1269
    .line 1270
    const/16 v15, 0x24

    .line 1271
    .line 1272
    goto/16 :goto_17

    .line 1273
    .line 1274
    :cond_46
    move/from16 v23, v10

    .line 1275
    .line 1276
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1277
    .line 1278
    .line 1279
    move-result-object v1

    .line 1280
    :goto_1e
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 1281
    .line 1282
    .line 1283
    move-result v2

    .line 1284
    if-eqz v2, :cond_47

    .line 1285
    .line 1286
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1287
    .line 1288
    .line 1289
    move-result-object v2

    .line 1290
    check-cast v2, Ljava/lang/Number;

    .line 1291
    .line 1292
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 1293
    .line 1294
    .line 1295
    move-result v2

    .line 1296
    invoke-virtual {v9, v2}, Ladzg;->T(I)V

    .line 1297
    .line 1298
    .line 1299
    goto :goto_1e

    .line 1300
    :cond_47
    :goto_1f
    if-ge v12, v7, :cond_49

    .line 1301
    .line 1302
    invoke-virtual {v9, v6}, Ladzg;->N(I)V

    .line 1303
    .line 1304
    .line 1305
    add-int/lit8 v1, v12, 0x1

    .line 1306
    .line 1307
    const/4 v8, -0x1

    .line 1308
    const/16 v14, 0x80

    .line 1309
    .line 1310
    goto/16 :goto_15

    .line 1311
    .line 1312
    :cond_48
    move/from16 v23, v2

    .line 1313
    .line 1314
    :cond_49
    invoke-virtual {v9}, Ladzg;->p()Ljava/lang/String;

    .line 1315
    .line 1316
    .line 1317
    move-result-object v0

    .line 1318
    :goto_20
    if-eqz v0, :cond_57

    .line 1319
    .line 1320
    sget-object v1, Ljava/text/Normalizer$Form;->NFC:Ljava/text/Normalizer$Form;

    .line 1321
    .line 1322
    invoke-static {v0, v1}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    .line 1323
    .line 1324
    .line 1325
    move-result-object v1

    .line 1326
    const-string v2, "normalize(...)"

    .line 1327
    .line 1328
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1329
    .line 1330
    .line 1331
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1332
    .line 1333
    .line 1334
    move-result v1

    .line 1335
    if-eqz v1, :cond_57

    .line 1336
    .line 1337
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1338
    .line 1339
    .line 1340
    move-result v1

    .line 1341
    new-instance v2, Ladzg;

    .line 1342
    .line 1343
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 1344
    .line 1345
    .line 1346
    const/4 v3, 0x0

    .line 1347
    :goto_21
    if-ge v3, v1, :cond_68

    .line 1348
    .line 1349
    invoke-static {v0, v6, v3}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 1350
    .line 1351
    .line 1352
    move-result v4

    .line 1353
    const/4 v5, -0x1

    .line 1354
    if-ne v4, v5, :cond_4a

    .line 1355
    .line 1356
    move v4, v1

    .line 1357
    :cond_4a
    move v5, v3

    .line 1358
    :goto_22
    if-ge v5, v4, :cond_66

    .line 1359
    .line 1360
    invoke-virtual {v0, v5}, Ljava/lang/String;->charAt(I)C

    .line 1361
    .line 1362
    .line 1363
    move-result v7

    .line 1364
    const/16 v8, 0x80

    .line 1365
    .line 1366
    if-lt v7, v8, :cond_65

    .line 1367
    .line 1368
    sget-object v5, Ladxo;->b:Ladzj;

    .line 1369
    .line 1370
    invoke-virtual {v2, v5}, Ladzg;->J(Ladzj;)V

    .line 1371
    .line 1372
    .line 1373
    new-instance v5, Ljava/util/ArrayList;

    .line 1374
    .line 1375
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 1376
    .line 1377
    .line 1378
    :goto_23
    if-ge v3, v4, :cond_4e

    .line 1379
    .line 1380
    invoke-virtual {v0, v3}, Ljava/lang/String;->charAt(I)C

    .line 1381
    .line 1382
    .line 1383
    move-result v7

    .line 1384
    const v8, 0xd800

    .line 1385
    .line 1386
    .line 1387
    if-lt v7, v8, :cond_4d

    .line 1388
    .line 1389
    const v8, 0xe000

    .line 1390
    .line 1391
    .line 1392
    if-ge v7, v8, :cond_4d

    .line 1393
    .line 1394
    add-int/lit8 v8, v3, 0x1

    .line 1395
    .line 1396
    if-ge v8, v4, :cond_4b

    .line 1397
    .line 1398
    invoke-virtual {v0, v8}, Ljava/lang/String;->charAt(I)C

    .line 1399
    .line 1400
    .line 1401
    move-result v9

    .line 1402
    goto :goto_24

    .line 1403
    :cond_4b
    const/4 v9, 0x0

    .line 1404
    :goto_24
    invoke-static {v7}, Ljava/lang/Character;->isLowSurrogate(C)Z

    .line 1405
    .line 1406
    .line 1407
    move-result v10

    .line 1408
    if-nez v10, :cond_4c

    .line 1409
    .line 1410
    invoke-static {v9}, Ljava/lang/Character;->isLowSurrogate(C)Z

    .line 1411
    .line 1412
    .line 1413
    move-result v10

    .line 1414
    if-eqz v10, :cond_4c

    .line 1415
    .line 1416
    and-int/lit16 v7, v7, 0x3ff

    .line 1417
    .line 1418
    shl-int/lit8 v7, v7, 0xa

    .line 1419
    .line 1420
    and-int/lit16 v9, v9, 0x3ff

    .line 1421
    .line 1422
    or-int/2addr v7, v9

    .line 1423
    const/high16 v3, 0x10000

    .line 1424
    .line 1425
    add-int/2addr v7, v3

    .line 1426
    move v3, v8

    .line 1427
    goto :goto_25

    .line 1428
    :cond_4c
    const/16 v7, 0x3f

    .line 1429
    .line 1430
    :cond_4d
    :goto_25
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1431
    .line 1432
    .line 1433
    move-result-object v7

    .line 1434
    invoke-interface {v5, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 1435
    .line 1436
    .line 1437
    add-int/lit8 v3, v3, 0x1

    .line 1438
    .line 1439
    goto :goto_23

    .line 1440
    :cond_4e
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1441
    .line 1442
    .line 1443
    move-result-object v3

    .line 1444
    const/4 v7, 0x0

    .line 1445
    :goto_26
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1446
    .line 1447
    .line 1448
    move-result v8

    .line 1449
    if-eqz v8, :cond_50

    .line 1450
    .line 1451
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1452
    .line 1453
    .line 1454
    move-result-object v8

    .line 1455
    check-cast v8, Ljava/lang/Number;

    .line 1456
    .line 1457
    invoke-virtual {v8}, Ljava/lang/Number;->intValue()I

    .line 1458
    .line 1459
    .line 1460
    move-result v8

    .line 1461
    const/16 v9, 0x80

    .line 1462
    .line 1463
    if-ge v8, v9, :cond_4f

    .line 1464
    .line 1465
    invoke-virtual {v2, v8}, Ladzg;->N(I)V

    .line 1466
    .line 1467
    .line 1468
    add-int/lit8 v7, v7, 0x1

    .line 1469
    .line 1470
    :cond_4f
    goto :goto_26

    .line 1471
    :cond_50
    const/16 v9, 0x80

    .line 1472
    .line 1473
    if-lez v7, :cond_51

    .line 1474
    .line 1475
    const/16 v8, 0x2d

    .line 1476
    .line 1477
    invoke-virtual {v2, v8}, Ladzg;->N(I)V

    .line 1478
    .line 1479
    .line 1480
    :cond_51
    move v10, v7

    .line 1481
    move v3, v9

    .line 1482
    const/4 v11, 0x0

    .line 1483
    const/16 v12, 0x48

    .line 1484
    .line 1485
    :goto_27
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1486
    .line 1487
    .line 1488
    move-result v13

    .line 1489
    if-ge v10, v13, :cond_67

    .line 1490
    .line 1491
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 1492
    .line 1493
    .line 1494
    move-result-object v13

    .line 1495
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 1496
    .line 1497
    .line 1498
    move-result v14

    .line 1499
    if-eqz v14, :cond_64

    .line 1500
    .line 1501
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1502
    .line 1503
    .line 1504
    move-result-object v14

    .line 1505
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 1506
    .line 1507
    .line 1508
    move-result v15

    .line 1509
    if-eqz v15, :cond_56

    .line 1510
    .line 1511
    move-object v15, v14

    .line 1512
    check-cast v15, Ljava/lang/Number;

    .line 1513
    .line 1514
    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    .line 1515
    .line 1516
    .line 1517
    move-result v15

    .line 1518
    if-ge v15, v3, :cond_52

    .line 1519
    .line 1520
    move/from16 v15, v23

    .line 1521
    .line 1522
    :cond_52
    :goto_28
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1523
    .line 1524
    .line 1525
    move-result-object v20

    .line 1526
    move-object/from16 v21, v20

    .line 1527
    .line 1528
    check-cast v21, Ljava/lang/Number;

    .line 1529
    .line 1530
    invoke-virtual/range {v21 .. v21}, Ljava/lang/Number;->intValue()I

    .line 1531
    .line 1532
    .line 1533
    move-result v8

    .line 1534
    if-ge v8, v3, :cond_53

    .line 1535
    .line 1536
    move/from16 v8, v23

    .line 1537
    .line 1538
    :cond_53
    if-le v15, v8, :cond_54

    .line 1539
    .line 1540
    move-object/from16 v14, v20

    .line 1541
    .line 1542
    :cond_54
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 1543
    .line 1544
    .line 1545
    move-result v20

    .line 1546
    if-le v15, v8, :cond_55

    .line 1547
    .line 1548
    move v15, v8

    .line 1549
    :cond_55
    if-nez v20, :cond_63

    .line 1550
    .line 1551
    :cond_56
    check-cast v14, Ljava/lang/Number;

    .line 1552
    .line 1553
    invoke-virtual {v14}, Ljava/lang/Number;->intValue()I

    .line 1554
    .line 1555
    .line 1556
    move-result v8

    .line 1557
    sub-int v3, v8, v3

    .line 1558
    .line 1559
    add-int/lit8 v13, v10, 0x1

    .line 1560
    .line 1561
    mul-int/2addr v3, v13

    .line 1562
    sub-int v13, v23, v3

    .line 1563
    .line 1564
    if-gt v11, v13, :cond_57

    .line 1565
    .line 1566
    add-int/2addr v11, v3

    .line 1567
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1568
    .line 1569
    .line 1570
    move-result-object v3

    .line 1571
    :goto_29
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1572
    .line 1573
    .line 1574
    move-result v13

    .line 1575
    if-eqz v13, :cond_62

    .line 1576
    .line 1577
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1578
    .line 1579
    .line 1580
    move-result-object v13

    .line 1581
    check-cast v13, Ljava/lang/Number;

    .line 1582
    .line 1583
    invoke-virtual {v13}, Ljava/lang/Number;->intValue()I

    .line 1584
    .line 1585
    .line 1586
    move-result v13

    .line 1587
    if-ge v13, v8, :cond_59

    .line 1588
    .line 1589
    move/from16 v14, v23

    .line 1590
    .line 1591
    if-ne v11, v14, :cond_58

    .line 1592
    .line 1593
    :cond_57
    :goto_2a
    const/4 v0, 0x0

    .line 1594
    goto/16 :goto_2f

    .line 1595
    .line 1596
    :cond_58
    add-int/lit8 v11, v11, 0x1

    .line 1597
    .line 1598
    goto :goto_2e

    .line 1599
    :cond_59
    if-ne v13, v8, :cond_61

    .line 1600
    .line 1601
    new-instance v13, Laczp;

    .line 1602
    .line 1603
    const v15, 0x7ffffffe

    .line 1604
    .line 1605
    .line 1606
    const/16 v9, 0x24

    .line 1607
    .line 1608
    invoke-direct {v13, v9, v15}, Laczp;-><init>(II)V

    .line 1609
    .line 1610
    .line 1611
    invoke-static {v13, v9}, Lacyo;->z(Laczn;I)Laczn;

    .line 1612
    .line 1613
    .line 1614
    move-result-object v13

    .line 1615
    iget v15, v13, Laczn;->a:I

    .line 1616
    .line 1617
    iget v9, v13, Laczn;->b:I

    .line 1618
    .line 1619
    iget v13, v13, Laczn;->c:I

    .line 1620
    .line 1621
    if-lez v13, :cond_5a

    .line 1622
    .line 1623
    if-le v15, v9, :cond_5b

    .line 1624
    .line 1625
    :cond_5a
    if-gez v13, :cond_5e

    .line 1626
    .line 1627
    if-gt v9, v15, :cond_5e

    .line 1628
    .line 1629
    :cond_5b
    move v14, v11

    .line 1630
    :goto_2b
    if-gt v15, v12, :cond_5c

    .line 1631
    .line 1632
    move/from16 v6, v19

    .line 1633
    .line 1634
    goto :goto_2c

    .line 1635
    :cond_5c
    add-int/lit8 v6, v12, 0x1a

    .line 1636
    .line 1637
    if-lt v15, v6, :cond_5d

    .line 1638
    .line 1639
    const/16 v6, 0x1a

    .line 1640
    .line 1641
    goto :goto_2c

    .line 1642
    :cond_5d
    sub-int v6, v15, v12

    .line 1643
    .line 1644
    :goto_2c
    if-lt v14, v6, :cond_5f

    .line 1645
    .line 1646
    rsub-int/lit8 v21, v6, 0x24

    .line 1647
    .line 1648
    sub-int/2addr v14, v6

    .line 1649
    rem-int v24, v14, v21

    .line 1650
    .line 1651
    add-int v6, v6, v24

    .line 1652
    .line 1653
    invoke-static {v6}, Ladxo;->b(I)I

    .line 1654
    .line 1655
    .line 1656
    move-result v6

    .line 1657
    invoke-virtual {v2, v6}, Ladzg;->N(I)V

    .line 1658
    .line 1659
    .line 1660
    div-int v14, v14, v21

    .line 1661
    .line 1662
    if-eq v15, v9, :cond_5f

    .line 1663
    .line 1664
    add-int/2addr v15, v13

    .line 1665
    goto :goto_2b

    .line 1666
    :cond_5e
    move v14, v11

    .line 1667
    :cond_5f
    invoke-static {v14}, Ladxo;->b(I)I

    .line 1668
    .line 1669
    .line 1670
    move-result v6

    .line 1671
    invoke-virtual {v2, v6}, Ladzg;->N(I)V

    .line 1672
    .line 1673
    .line 1674
    add-int/lit8 v6, v10, 0x1

    .line 1675
    .line 1676
    if-ne v10, v7, :cond_60

    .line 1677
    .line 1678
    move/from16 v9, v19

    .line 1679
    .line 1680
    goto :goto_2d

    .line 1681
    :cond_60
    const/4 v9, 0x0

    .line 1682
    :goto_2d
    invoke-static {v11, v6, v9}, Ladxo;->a(IIZ)I

    .line 1683
    .line 1684
    .line 1685
    move-result v9

    .line 1686
    move v10, v6

    .line 1687
    move v12, v9

    .line 1688
    const/4 v11, 0x0

    .line 1689
    :cond_61
    :goto_2e
    const v23, 0x7fffffff

    .line 1690
    .line 1691
    .line 1692
    goto :goto_29

    .line 1693
    :cond_62
    add-int/lit8 v3, v8, 0x1

    .line 1694
    .line 1695
    add-int/lit8 v11, v11, 0x1

    .line 1696
    .line 1697
    const v23, 0x7fffffff

    .line 1698
    .line 1699
    .line 1700
    goto/16 :goto_27

    .line 1701
    .line 1702
    :cond_63
    goto/16 :goto_28

    .line 1703
    .line 1704
    :cond_64
    new-instance v0, Ljava/util/NoSuchElementException;

    .line 1705
    .line 1706
    invoke-direct {v0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 1707
    .line 1708
    .line 1709
    throw v0

    .line 1710
    :cond_65
    add-int/lit8 v5, v5, 0x1

    .line 1711
    .line 1712
    goto/16 :goto_22

    .line 1713
    .line 1714
    :cond_66
    invoke-virtual {v2, v0, v3, v4}, Ladzg;->S(Ljava/lang/String;II)V

    .line 1715
    .line 1716
    .line 1717
    :cond_67
    if-ge v4, v1, :cond_68

    .line 1718
    .line 1719
    const/16 v3, 0x2e

    .line 1720
    .line 1721
    invoke-virtual {v2, v3}, Ladzg;->N(I)V

    .line 1722
    .line 1723
    .line 1724
    add-int/lit8 v3, v4, 0x1

    .line 1725
    .line 1726
    const/16 v6, 0x2e

    .line 1727
    .line 1728
    goto/16 :goto_21

    .line 1729
    .line 1730
    :cond_68
    invoke-virtual {v2}, Ladzg;->p()Ljava/lang/String;

    .line 1731
    .line 1732
    .line 1733
    move-result-object v0

    .line 1734
    :goto_2f
    if-eqz v0, :cond_6c

    .line 1735
    .line 1736
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 1737
    .line 1738
    .line 1739
    move-result v1

    .line 1740
    if-eqz v1, :cond_6c

    .line 1741
    .line 1742
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1743
    .line 1744
    .line 1745
    move-result v1

    .line 1746
    const/4 v2, 0x0

    .line 1747
    :goto_30
    if-ge v2, v1, :cond_69

    .line 1748
    .line 1749
    invoke-virtual {v0, v2}, Ljava/lang/String;->charAt(I)C

    .line 1750
    .line 1751
    .line 1752
    move-result v3

    .line 1753
    const/16 v4, 0x1f

    .line 1754
    .line 1755
    if-le v3, v4, :cond_6c

    .line 1756
    .line 1757
    const/16 v4, 0x7f

    .line 1758
    .line 1759
    if-ge v3, v4, :cond_6c

    .line 1760
    .line 1761
    const-string v5, " #%/:?@[\\]"

    .line 1762
    .line 1763
    const/4 v6, 0x0

    .line 1764
    invoke-static {v5, v3, v6}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 1765
    .line 1766
    .line 1767
    move-result v3

    .line 1768
    const/4 v5, -0x1

    .line 1769
    if-ne v3, v5, :cond_6c

    .line 1770
    .line 1771
    add-int/lit8 v2, v2, 0x1

    .line 1772
    .line 1773
    goto :goto_30

    .line 1774
    :cond_69
    const/4 v6, 0x0

    .line 1775
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1776
    .line 1777
    .line 1778
    move-result v1

    .line 1779
    if-lez v1, :cond_6c

    .line 1780
    .line 1781
    const/16 v2, 0xfe

    .line 1782
    .line 1783
    if-ge v1, v2, :cond_6c

    .line 1784
    .line 1785
    move v2, v6

    .line 1786
    const/16 v3, 0x2e

    .line 1787
    .line 1788
    :goto_31
    invoke-static {v0, v3, v2}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 1789
    .line 1790
    .line 1791
    move-result v1

    .line 1792
    const/4 v5, -0x1

    .line 1793
    if-ne v1, v5, :cond_6a

    .line 1794
    .line 1795
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1796
    .line 1797
    .line 1798
    move-result v4

    .line 1799
    sub-int/2addr v4, v2

    .line 1800
    goto :goto_32

    .line 1801
    :cond_6a
    sub-int v4, v1, v2

    .line 1802
    .line 1803
    :goto_32
    if-lez v4, :cond_6c

    .line 1804
    .line 1805
    const/16 v2, 0x40

    .line 1806
    .line 1807
    if-ge v4, v2, :cond_6c

    .line 1808
    .line 1809
    if-eq v1, v5, :cond_6b

    .line 1810
    .line 1811
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1812
    .line 1813
    .line 1814
    move-result v2

    .line 1815
    add-int/2addr v2, v5

    .line 1816
    if-eq v1, v2, :cond_6b

    .line 1817
    .line 1818
    add-int/lit8 v2, v1, 0x1

    .line 1819
    .line 1820
    goto :goto_31

    .line 1821
    :cond_6b
    move-object v9, v0

    .line 1822
    goto :goto_33

    .line 1823
    :cond_6c
    const/4 v9, 0x0

    .line 1824
    :goto_33
    return-object v9
.end method

.method public static final b(Ljava/lang/String;)Z
    .locals 1

    .line 1
    sget-object v0, Ladtn;->a:Laday;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Laday;->e(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public static final c(Ljava/lang/String;II)[B
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    const-string v2, "input"

    .line 6
    .line 7
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/16 v3, 0x10

    .line 11
    .line 12
    new-array v4, v3, [B

    .line 13
    .line 14
    const/4 v5, -0x1

    .line 15
    const/4 v6, 0x0

    .line 16
    move/from16 v7, p1

    .line 17
    .line 18
    move v9, v5

    .line 19
    move v10, v9

    .line 20
    move v8, v6

    .line 21
    :goto_0
    if-ge v7, v1, :cond_a

    .line 22
    .line 23
    if-eq v8, v3, :cond_7

    .line 24
    .line 25
    add-int/lit8 v12, v7, 0x2

    .line 26
    .line 27
    const/16 v13, 0xff

    .line 28
    .line 29
    if-gt v12, v1, :cond_0

    .line 30
    .line 31
    const-string v14, "::"

    .line 32
    .line 33
    invoke-static {v0, v14, v7, v6}, Lacyo;->Z(Ljava/lang/String;Ljava/lang/String;IZ)Z

    .line 34
    .line 35
    .line 36
    move-result v14

    .line 37
    if-eqz v14, :cond_0

    .line 38
    .line 39
    if-ne v9, v5, :cond_7

    .line 40
    .line 41
    add-int/lit8 v8, v8, 0x2

    .line 42
    .line 43
    move v9, v8

    .line 44
    if-eq v12, v1, :cond_a

    .line 45
    .line 46
    move v10, v12

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    if-eqz v8, :cond_8

    .line 49
    .line 50
    const-string v12, ":"

    .line 51
    .line 52
    invoke-static {v0, v12, v7, v6}, Lacyo;->Z(Ljava/lang/String;Ljava/lang/String;IZ)Z

    .line 53
    .line 54
    .line 55
    move-result v12

    .line 56
    if-eqz v12, :cond_1

    .line 57
    .line 58
    add-int/lit8 v7, v7, 0x1

    .line 59
    .line 60
    move v10, v7

    .line 61
    :goto_1
    const/16 p1, 0x0

    .line 62
    .line 63
    goto/16 :goto_4

    .line 64
    .line 65
    :cond_1
    const-string v12, "."

    .line 66
    .line 67
    invoke-static {v0, v12, v7, v6}, Lacyo;->Z(Ljava/lang/String;Ljava/lang/String;IZ)Z

    .line 68
    .line 69
    .line 70
    move-result v7

    .line 71
    if-eqz v7, :cond_7

    .line 72
    .line 73
    add-int/lit8 v7, v8, -0x2

    .line 74
    .line 75
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    move v2, v7

    .line 79
    :goto_2
    if-ge v10, v1, :cond_6

    .line 80
    .line 81
    if-eq v2, v3, :cond_7

    .line 82
    .line 83
    if-eq v2, v7, :cond_2

    .line 84
    .line 85
    invoke-virtual {v0, v10}, Ljava/lang/String;->charAt(I)C

    .line 86
    .line 87
    .line 88
    move-result v12

    .line 89
    const/16 v14, 0x2e

    .line 90
    .line 91
    if-ne v12, v14, :cond_7

    .line 92
    .line 93
    add-int/lit8 v10, v10, 0x1

    .line 94
    .line 95
    :cond_2
    move v14, v6

    .line 96
    move v12, v10

    .line 97
    :goto_3
    if-ge v12, v1, :cond_4

    .line 98
    .line 99
    invoke-virtual {v0, v12}, Ljava/lang/String;->charAt(I)C

    .line 100
    .line 101
    .line 102
    move-result v15

    .line 103
    const/16 p1, 0x0

    .line 104
    .line 105
    const/16 v11, 0x30

    .line 106
    .line 107
    if-lt v15, v11, :cond_5

    .line 108
    .line 109
    const/16 v11, 0x39

    .line 110
    .line 111
    if-gt v15, v11, :cond_5

    .line 112
    .line 113
    if-nez v14, :cond_3

    .line 114
    .line 115
    if-ne v10, v12, :cond_b

    .line 116
    .line 117
    move v14, v6

    .line 118
    :cond_3
    mul-int/lit8 v14, v14, 0xa

    .line 119
    .line 120
    add-int/2addr v14, v15

    .line 121
    add-int/lit8 v14, v14, -0x30

    .line 122
    .line 123
    if-gt v14, v13, :cond_b

    .line 124
    .line 125
    add-int/lit8 v12, v12, 0x1

    .line 126
    .line 127
    goto :goto_3

    .line 128
    :cond_4
    const/16 p1, 0x0

    .line 129
    .line 130
    :cond_5
    sub-int v10, v12, v10

    .line 131
    .line 132
    if-eqz v10, :cond_b

    .line 133
    .line 134
    add-int/lit8 v10, v2, 0x1

    .line 135
    .line 136
    int-to-byte v11, v14

    .line 137
    aput-byte v11, v4, v2

    .line 138
    .line 139
    move v2, v10

    .line 140
    move v10, v12

    .line 141
    goto :goto_2

    .line 142
    :cond_6
    const/16 p1, 0x0

    .line 143
    .line 144
    add-int/lit8 v0, v8, 0x2

    .line 145
    .line 146
    if-ne v2, v0, :cond_b

    .line 147
    .line 148
    add-int/lit8 v8, v8, 0x2

    .line 149
    .line 150
    goto :goto_6

    .line 151
    :cond_7
    const/16 p1, 0x0

    .line 152
    .line 153
    goto :goto_7

    .line 154
    :cond_8
    const/16 p1, 0x0

    .line 155
    .line 156
    move v10, v7

    .line 157
    :goto_4
    move v11, v6

    .line 158
    move v7, v10

    .line 159
    :goto_5
    if-ge v7, v1, :cond_9

    .line 160
    .line 161
    invoke-virtual {v0, v7}, Ljava/lang/String;->charAt(I)C

    .line 162
    .line 163
    .line 164
    move-result v12

    .line 165
    invoke-static {v12}, Ladto;->f(C)I

    .line 166
    .line 167
    .line 168
    move-result v12

    .line 169
    if-eq v12, v5, :cond_9

    .line 170
    .line 171
    shl-int/lit8 v11, v11, 0x4

    .line 172
    .line 173
    add-int/lit8 v7, v7, 0x1

    .line 174
    .line 175
    add-int/2addr v11, v12

    .line 176
    goto :goto_5

    .line 177
    :cond_9
    sub-int v12, v7, v10

    .line 178
    .line 179
    if-eqz v12, :cond_b

    .line 180
    .line 181
    const/4 v14, 0x4

    .line 182
    if-gt v12, v14, :cond_b

    .line 183
    .line 184
    add-int/lit8 v12, v8, 0x1

    .line 185
    .line 186
    ushr-int/lit8 v14, v11, 0x8

    .line 187
    .line 188
    and-int/2addr v14, v13

    .line 189
    int-to-byte v13, v14

    .line 190
    aput-byte v13, v4, v8

    .line 191
    .line 192
    add-int/lit8 v8, v8, 0x2

    .line 193
    .line 194
    and-int/lit16 v11, v11, 0xff

    .line 195
    .line 196
    int-to-byte v11, v11

    .line 197
    aput-byte v11, v4, v12

    .line 198
    .line 199
    goto/16 :goto_0

    .line 200
    .line 201
    :cond_a
    const/16 p1, 0x0

    .line 202
    .line 203
    :goto_6
    if-eq v8, v3, :cond_d

    .line 204
    .line 205
    if-ne v9, v5, :cond_c

    .line 206
    .line 207
    :cond_b
    :goto_7
    return-object p1

    .line 208
    :cond_c
    sub-int v0, v8, v9

    .line 209
    .line 210
    rsub-int/lit8 v0, v0, 0x10

    .line 211
    .line 212
    invoke-static {v4, v4, v0, v9, v8}, Lacsp;->x([B[BIII)V

    .line 213
    .line 214
    .line 215
    sub-int/2addr v3, v8

    .line 216
    add-int/2addr v3, v9

    .line 217
    invoke-static {v4, v9, v3, v6}, Ljava/util/Arrays;->fill([BIIB)V

    .line 218
    .line 219
    .line 220
    :cond_d
    return-object v4
.end method
