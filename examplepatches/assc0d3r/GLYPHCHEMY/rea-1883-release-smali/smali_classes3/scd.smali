.class public Lscd;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Lmph;

.field private final b:Lrea;


# direct methods
.method public constructor <init>(Lmph;)V
    .locals 1

    .line 9
    sget-object v0, Lrea;->c:Lrea;

    invoke-direct {p0, p1, v0}, Lscd;-><init>(Lmph;Lrea;)V

    return-void
.end method

.method public constructor <init>(Lmph;Lrea;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lscd;->a:Lmph;

    .line 5
    .line 6
    iput-object p2, p0, Lscd;->b:Lrea;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lznh;Lwze;)Lrea;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    invoke-virtual {v0}, Lscd;->b()Lrxn;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    new-instance v4, Lscc;

    .line 12
    .line 13
    invoke-direct {v4, v3, v2}, Lscc;-><init>(Lrxn;Lwze;)V

    .line 14
    .line 15
    .line 16
    iget v3, v1, Lznh;->b:I

    .line 17
    .line 18
    const/4 v5, 0x1

    .line 19
    and-int/2addr v3, v5

    .line 20
    if-eqz v3, :cond_1

    .line 21
    .line 22
    iget-object v3, v1, Lznh;->c:Lznj;

    .line 23
    .line 24
    if-nez v3, :cond_0

    .line 25
    .line 26
    sget-object v3, Lznj;->a:Lznj;

    .line 27
    .line 28
    :cond_0
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    new-instance v6, Lacjv;

    .line 32
    .line 33
    invoke-direct {v6, v2}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v3, v4, v6}, Lrxo;->a(Lznj;Lrxn;Lacjv;)Lrea;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    iget-object v3, v2, Lrea;->d:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v4, v2, Lrea;->e:[Ljava/lang/String;

    .line 43
    .line 44
    new-instance v6, Laalq;

    .line 45
    .line 46
    invoke-direct {v6, v3, v4}, Laalq;-><init>(Ljava/lang/String;[Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    iget-object v3, v2, Lrea;->f:Ljava/lang/String;

    .line 50
    .line 51
    iput-object v3, v6, Laalq;->d:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v3, v2, Lrea;->g:Ljava/lang/String;

    .line 54
    .line 55
    iput-object v3, v6, Laalq;->b:Ljava/lang/Object;

    .line 56
    .line 57
    iget-object v2, v2, Lrea;->h:Lrdy;

    .line 58
    .line 59
    iput-object v2, v6, Laalq;->a:Ljava/lang/Object;

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_1
    invoke-static {}, Lrea;->a()Laalq;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    :goto_0
    iget-object v2, v0, Lscd;->b:Lrea;

    .line 67
    .line 68
    iget-object v3, v2, Lrea;->d:Ljava/lang/String;

    .line 69
    .line 70
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    const/4 v4, 0x0

    .line 75
    if-nez v3, :cond_2

    .line 76
    .line 77
    new-array v3, v5, [Lrea;

    .line 78
    .line 79
    aput-object v2, v3, v4

    .line 80
    .line 81
    invoke-virtual {v6, v3}, Laalq;->h([Lrea;)V

    .line 82
    .line 83
    .line 84
    :cond_2
    iget-wide v2, v1, Lznh;->d:J

    .line 85
    .line 86
    const-wide/16 v7, 0x0

    .line 87
    .line 88
    cmp-long v2, v2, v7

    .line 89
    .line 90
    const-string v3, "_timestamp_"

    .line 91
    .line 92
    if-lez v2, :cond_3

    .line 93
    .line 94
    sget-object v2, Lrdz;->d:Lrdz;

    .line 95
    .line 96
    iget-object v9, v0, Lscd;->a:Lmph;

    .line 97
    .line 98
    invoke-interface {v9}, Lmph;->e()Lj$/time/Instant;

    .line 99
    .line 100
    .line 101
    move-result-object v9

    .line 102
    invoke-virtual {v9}, Lj$/time/Instant;->toEpochMilli()J

    .line 103
    .line 104
    .line 105
    move-result-wide v9

    .line 106
    iget-wide v11, v1, Lznh;->d:J

    .line 107
    .line 108
    sub-long/2addr v9, v11

    .line 109
    invoke-static {v9, v10}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v9

    .line 113
    filled-new-array {v9}, [Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v9

    .line 117
    invoke-virtual {v6, v3, v2, v9}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    :cond_3
    iget v2, v1, Lznh;->b:I

    .line 121
    .line 122
    const/4 v9, 0x4

    .line 123
    and-int/2addr v2, v9

    .line 124
    if-eqz v2, :cond_6

    .line 125
    .line 126
    iget-object v2, v1, Lznh;->e:Lzng;

    .line 127
    .line 128
    if-nez v2, :cond_4

    .line 129
    .line 130
    sget-object v2, Lzng;->a:Lzng;

    .line 131
    .line 132
    :cond_4
    iget-object v0, v0, Lscd;->a:Lmph;

    .line 133
    .line 134
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 139
    .line 140
    .line 141
    move-result-wide v10

    .line 142
    iget-wide v12, v2, Lzng;->b:J

    .line 143
    .line 144
    cmp-long v0, v12, v7

    .line 145
    .line 146
    if-lez v0, :cond_5

    .line 147
    .line 148
    sget-object v0, Lrdz;->f:Lrdz;

    .line 149
    .line 150
    iget-wide v12, v2, Lzng;->b:J

    .line 151
    .line 152
    sub-long v12, v10, v12

    .line 153
    .line 154
    invoke-static {v12, v13}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v12

    .line 158
    filled-new-array {v12}, [Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v12

    .line 162
    invoke-virtual {v6, v3, v0, v12}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    :cond_5
    iget-wide v12, v2, Lzng;->c:J

    .line 166
    .line 167
    cmp-long v0, v12, v7

    .line 168
    .line 169
    if-lez v0, :cond_6

    .line 170
    .line 171
    sget-object v0, Lrdz;->d:Lrdz;

    .line 172
    .line 173
    iget-wide v7, v2, Lzng;->c:J

    .line 174
    .line 175
    sub-long/2addr v10, v7

    .line 176
    invoke-static {v10, v11}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    filled-new-array {v2}, [Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v2

    .line 184
    invoke-virtual {v6, v3, v0, v2}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    :cond_6
    iget-boolean v0, v1, Lznh;->f:Z

    .line 188
    .line 189
    if-eqz v0, :cond_7

    .line 190
    .line 191
    invoke-virtual {v6, v5}, Laalq;->j(Z)V

    .line 192
    .line 193
    .line 194
    goto :goto_1

    .line 195
    :cond_7
    invoke-virtual {v6, v4}, Laalq;->j(Z)V

    .line 196
    .line 197
    .line 198
    :goto_1
    iget v0, v1, Lznh;->g:I

    .line 199
    .line 200
    if-lez v0, :cond_8

    .line 201
    .line 202
    invoke-virtual {v6, v0}, Laalq;->i(I)V

    .line 203
    .line 204
    .line 205
    :cond_8
    new-instance v0, Lrdw;

    .line 206
    .line 207
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 208
    .line 209
    .line 210
    sget-object v2, Lrdx;->a:Lrdx;

    .line 211
    .line 212
    iput-object v2, v0, Lrdw;->a:Lrdx;

    .line 213
    .line 214
    iget-byte v2, v0, Lrdw;->f:B

    .line 215
    .line 216
    or-int/2addr v2, v5

    .line 217
    int-to-byte v2, v2

    .line 218
    iput-byte v2, v0, Lrdw;->f:B

    .line 219
    .line 220
    invoke-virtual {v0, v4}, Lrdw;->a(I)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v0, v4, v4}, Lrdw;->c(II)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v0, v4}, Lrdw;->b(Z)V

    .line 227
    .line 228
    .line 229
    iget-boolean v2, v1, Lznh;->i:Z

    .line 230
    .line 231
    invoke-virtual {v0, v2}, Lrdw;->b(Z)V

    .line 232
    .line 233
    .line 234
    iget-object v1, v1, Lznh;->h:Lznf;

    .line 235
    .line 236
    if-nez v1, :cond_9

    .line 237
    .line 238
    sget-object v1, Lznf;->a:Lznf;

    .line 239
    .line 240
    :cond_9
    iget v2, v1, Lznf;->d:I

    .line 241
    .line 242
    iget v3, v1, Lznf;->c:I

    .line 243
    .line 244
    iget v7, v1, Lznf;->e:I

    .line 245
    .line 246
    iget v8, v1, Lznf;->f:I

    .line 247
    .line 248
    iget v10, v1, Lznf;->b:I

    .line 249
    .line 250
    invoke-static {v10}, La;->at(I)I

    .line 251
    .line 252
    .line 253
    move-result v11

    .line 254
    const/4 v12, 0x2

    .line 255
    if-eqz v11, :cond_c

    .line 256
    .line 257
    if-eq v11, v5, :cond_c

    .line 258
    .line 259
    if-ltz v3, :cond_a

    .line 260
    .line 261
    if-ltz v7, :cond_a

    .line 262
    .line 263
    if-gt v8, v2, :cond_a

    .line 264
    .line 265
    if-lt v7, v8, :cond_c

    .line 266
    .line 267
    :cond_a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 268
    .line 269
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 270
    .line 271
    .line 272
    move-result-object v6

    .line 273
    iget v1, v1, Lznf;->b:I

    .line 274
    .line 275
    invoke-static {v1}, La;->at(I)I

    .line 276
    .line 277
    .line 278
    move-result v1

    .line 279
    if-nez v1, :cond_b

    .line 280
    .line 281
    move v1, v5

    .line 282
    :cond_b
    add-int/lit8 v1, v1, -0x1

    .line 283
    .line 284
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    const/4 v10, 0x5

    .line 289
    new-array v10, v10, [Ljava/lang/Object;

    .line 290
    .line 291
    aput-object v1, v10, v4

    .line 292
    .line 293
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 294
    .line 295
    .line 296
    move-result-object v1

    .line 297
    aput-object v1, v10, v5

    .line 298
    .line 299
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 300
    .line 301
    .line 302
    move-result-object v1

    .line 303
    aput-object v1, v10, v12

    .line 304
    .line 305
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    const/4 v2, 0x3

    .line 310
    aput-object v1, v10, v2

    .line 311
    .line 312
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 313
    .line 314
    .line 315
    move-result-object v1

    .line 316
    aput-object v1, v10, v9

    .line 317
    .line 318
    const-string v1, "Illegal parameters for the slicing strategy %d. NumberOfSlices: %d, modDelta: %d, rangeBegin: %d, rangeEnd: %d"

    .line 319
    .line 320
    invoke-static {v6, v1, v10}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    throw v0

    .line 328
    :cond_c
    invoke-static {v10}, La;->at(I)I

    .line 329
    .line 330
    .line 331
    move-result v1

    .line 332
    if-nez v1, :cond_d

    .line 333
    .line 334
    move v1, v5

    .line 335
    :cond_d
    add-int/lit8 v1, v1, -0x1

    .line 336
    .line 337
    if-eq v1, v5, :cond_e

    .line 338
    .line 339
    if-ne v1, v12, :cond_f

    .line 340
    .line 341
    sget-object v1, Lrdx;->c:Lrdx;

    .line 342
    .line 343
    iput-object v1, v0, Lrdw;->a:Lrdx;

    .line 344
    .line 345
    invoke-virtual {v0, v2}, Lrdw;->a(I)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {v0, v7, v8}, Lrdw;->c(II)V

    .line 349
    .line 350
    .line 351
    goto :goto_2

    .line 352
    :cond_e
    sget-object v1, Lrdz;->p:Lrdz;

    .line 353
    .line 354
    invoke-static {v3}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    invoke-static {v2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    invoke-static {v7}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 363
    .line 364
    .line 365
    move-result-object v4

    .line 366
    add-int/lit8 v8, v8, -0x1

    .line 367
    .line 368
    invoke-static {v8}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 369
    .line 370
    .line 371
    move-result-object v7

    .line 372
    filled-new-array {v3, v2, v4, v7}, [Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    move-result-object v2

    .line 376
    const-string v3, "_id_"

    .line 377
    .line 378
    invoke-virtual {v6, v3, v1, v2}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    :cond_f
    :goto_2
    iget-byte v1, v0, Lrdw;->f:B

    .line 382
    .line 383
    const/16 v2, 0x1f

    .line 384
    .line 385
    if-ne v1, v2, :cond_10

    .line 386
    .line 387
    iget-object v14, v0, Lrdw;->a:Lrdx;

    .line 388
    .line 389
    if-eqz v14, :cond_10

    .line 390
    .line 391
    new-instance v13, Lrdy;

    .line 392
    .line 393
    iget v15, v0, Lrdw;->b:I

    .line 394
    .line 395
    iget v1, v0, Lrdw;->c:I

    .line 396
    .line 397
    iget v2, v0, Lrdw;->d:I

    .line 398
    .line 399
    iget-boolean v0, v0, Lrdw;->e:Z

    .line 400
    .line 401
    move/from16 v18, v0

    .line 402
    .line 403
    move/from16 v16, v1

    .line 404
    .line 405
    move/from16 v17, v2

    .line 406
    .line 407
    invoke-direct/range {v13 .. v18}, Lrdy;-><init>(Lrdx;IIIZ)V

    .line 408
    .line 409
    .line 410
    iput-object v13, v6, Laalq;->a:Ljava/lang/Object;

    .line 411
    .line 412
    new-instance v0, Lrea;

    .line 413
    .line 414
    invoke-direct {v0, v6}, Lrea;-><init>(Laalq;)V

    .line 415
    .line 416
    .line 417
    return-object v0

    .line 418
    :cond_10
    new-instance v1, Ljava/lang/StringBuilder;

    .line 419
    .line 420
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 421
    .line 422
    .line 423
    iget-object v2, v0, Lrdw;->a:Lrdx;

    .line 424
    .line 425
    if-nez v2, :cond_11

    .line 426
    .line 427
    const-string v2, " slicingType"

    .line 428
    .line 429
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 430
    .line 431
    .line 432
    :cond_11
    iget-byte v2, v0, Lrdw;->f:B

    .line 433
    .line 434
    and-int/2addr v2, v5

    .line 435
    if-nez v2, :cond_12

    .line 436
    .line 437
    const-string v2, " modDelta"

    .line 438
    .line 439
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 440
    .line 441
    .line 442
    :cond_12
    iget-byte v2, v0, Lrdw;->f:B

    .line 443
    .line 444
    and-int/2addr v2, v12

    .line 445
    if-nez v2, :cond_13

    .line 446
    .line 447
    const-string v2, " numberOfSlices"

    .line 448
    .line 449
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 450
    .line 451
    .line 452
    :cond_13
    iget-byte v2, v0, Lrdw;->f:B

    .line 453
    .line 454
    and-int/2addr v2, v9

    .line 455
    if-nez v2, :cond_14

    .line 456
    .line 457
    const-string v2, " sliceRangeBegin"

    .line 458
    .line 459
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 460
    .line 461
    .line 462
    :cond_14
    iget-byte v2, v0, Lrdw;->f:B

    .line 463
    .line 464
    and-int/lit8 v2, v2, 0x8

    .line 465
    .line 466
    if-nez v2, :cond_15

    .line 467
    .line 468
    const-string v2, " sliceRangeEnd"

    .line 469
    .line 470
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 471
    .line 472
    .line 473
    :cond_15
    iget-byte v0, v0, Lrdw;->f:B

    .line 474
    .line 475
    and-int/lit8 v0, v0, 0x10

    .line 476
    .line 477
    if-nez v0, :cond_16

    .line 478
    .line 479
    const-string v0, " random"

    .line 480
    .line 481
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 482
    .line 483
    .line 484
    :cond_16
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 485
    .line 486
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 487
    .line 488
    .line 489
    move-result-object v1

    .line 490
    const-string v2, "Missing required properties:"

    .line 491
    .line 492
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v1

    .line 496
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    throw v0
.end method

.method public b()Lrxn;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method
