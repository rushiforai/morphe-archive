.class public Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public volatile a:Llgb;

.field public volatile b:Llgb;

.field private volatile c:Lvck;

.field private final d:Lwsj;

.field private volatile e:Lacbx;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lpse;

    .line 5
    .line 6
    const/16 v1, 0x12

    .line 7
    .line 8
    invoke-direct {v0, v1}, Lpse;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->d:Lwsj;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lvbz;)Lycb;
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    sget-object v2, Lvcf;->j:Laegx;

    .line 6
    .line 7
    invoke-virtual {v0, v2}, Laaxc;->d(Laegx;)V

    .line 8
    .line 9
    .line 10
    iget-object v3, v0, Laaxc;->w:Laawv;

    .line 11
    .line 12
    iget-object v2, v2, Laegx;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v2, Laaxd;

    .line 15
    .line 16
    invoke-virtual {v3, v2}, Laawv;->l(Laaxd;)Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const-string v3, "ClearcutMetricSnapshotTransmitter received a snapshot without the expected extension."

    .line 21
    .line 22
    invoke-static {v2, v3}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iget-object v2, v0, Lvbz;->c:Ladrf;

    .line 26
    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    sget-object v2, Ladrf;->a:Ladrf;

    .line 30
    .line 31
    :cond_0
    iget-object v3, v2, Ladrf;->e:Ljava/lang/String;

    .line 32
    .line 33
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-eqz v3, :cond_1

    .line 38
    .line 39
    iget-object v3, v2, Ladrf;->d:Ljava/lang/String;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    iget-object v3, v2, Ladrf;->e:Ljava/lang/String;

    .line 43
    .line 44
    :goto_0
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    const/16 v6, 0x80

    .line 49
    .line 50
    if-eqz v4, :cond_2

    .line 51
    .line 52
    const/4 v2, 0x0

    .line 53
    const/16 v21, 0x1

    .line 54
    .line 55
    goto/16 :goto_6

    .line 56
    .line 57
    :cond_2
    sget v4, Lxmf;->a:I

    .line 58
    .line 59
    sget-object v4, Lxmr;->a:Lxmc;

    .line 60
    .line 61
    iget v2, v2, Ladrf;->b:I

    .line 62
    .line 63
    const/high16 v9, 0x1000000

    .line 64
    .line 65
    and-int/2addr v9, v2

    .line 66
    if-eqz v9, :cond_3

    .line 67
    .line 68
    const-string v2, "PRIMES_STATS"

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_3
    and-int/lit8 v9, v2, 0x20

    .line 72
    .line 73
    if-eqz v9, :cond_4

    .line 74
    .line 75
    const-string v2, "NETWORK_USAGE"

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_4
    and-int/lit8 v9, v2, 0x10

    .line 79
    .line 80
    if-eqz v9, :cond_5

    .line 81
    .line 82
    const-string v2, "TIMER"

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_5
    and-int/lit8 v9, v2, 0x8

    .line 86
    .line 87
    if-eqz v9, :cond_6

    .line 88
    .line 89
    const-string v2, "MEMORY_USAGE"

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_6
    and-int/lit16 v9, v2, 0x100

    .line 93
    .line 94
    if-eqz v9, :cond_7

    .line 95
    .line 96
    const-string v2, "BATTERY_USAGE"

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_7
    and-int/lit8 v9, v2, 0x40

    .line 100
    .line 101
    if-eqz v9, :cond_8

    .line 102
    .line 103
    const-string v2, "CRASH"

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_8
    const/high16 v9, 0x80000

    .line 107
    .line 108
    and-int/2addr v9, v2

    .line 109
    if-eqz v9, :cond_9

    .line 110
    .line 111
    const-string v2, "CUI"

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_9
    and-int/lit16 v9, v2, 0x200

    .line 115
    .line 116
    if-eqz v9, :cond_a

    .line 117
    .line 118
    const-string v2, "JANK"

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_a
    and-int/lit16 v9, v2, 0x80

    .line 122
    .line 123
    if-eqz v9, :cond_b

    .line 124
    .line 125
    const-string v2, "PACKAGE"

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_b
    and-int/lit16 v2, v2, 0x400

    .line 129
    .line 130
    if-eqz v2, :cond_c

    .line 131
    .line 132
    const-string v2, "TRACE"

    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_c
    const-string v2, "UNKNOWN"

    .line 136
    .line 137
    :goto_1
    const/16 v9, 0x5f

    .line 138
    .line 139
    invoke-static {v3, v9, v2}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 144
    .line 145
    sget-object v9, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 146
    .line 147
    invoke-virtual {v3, v9}, Ljava/nio/charset/Charset;->equals(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result v9

    .line 151
    if-eqz v9, :cond_15

    .line 152
    .line 153
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 154
    .line 155
    .line 156
    move-result v9

    .line 157
    const/4 v10, 0x0

    .line 158
    const/4 v11, 0x0

    .line 159
    const/4 v12, 0x0

    .line 160
    :goto_2
    add-int/lit8 v13, v10, 0x4

    .line 161
    .line 162
    const v16, 0x1b873593

    .line 163
    .line 164
    .line 165
    const/16 v7, 0xf

    .line 166
    .line 167
    const v17, -0x3361d2af    # -8.293031E7f

    .line 168
    .line 169
    .line 170
    const-wide/16 v18, 0x0

    .line 171
    .line 172
    const v20, -0x19ab949c

    .line 173
    .line 174
    .line 175
    if-gt v13, v9, :cond_d

    .line 176
    .line 177
    invoke-interface {v2, v10}, Ljava/lang/CharSequence;->charAt(I)C

    .line 178
    .line 179
    .line 180
    move-result v14

    .line 181
    const/16 v21, 0x1

    .line 182
    .line 183
    add-int/lit8 v8, v10, 0x1

    .line 184
    .line 185
    invoke-interface {v2, v8}, Ljava/lang/CharSequence;->charAt(I)C

    .line 186
    .line 187
    .line 188
    move-result v8

    .line 189
    add-int/lit8 v5, v10, 0x2

    .line 190
    .line 191
    invoke-interface {v2, v5}, Ljava/lang/CharSequence;->charAt(I)C

    .line 192
    .line 193
    .line 194
    move-result v5

    .line 195
    add-int/lit8 v15, v10, 0x3

    .line 196
    .line 197
    invoke-interface {v2, v15}, Ljava/lang/CharSequence;->charAt(I)C

    .line 198
    .line 199
    .line 200
    move-result v15

    .line 201
    if-ge v14, v6, :cond_e

    .line 202
    .line 203
    if-ge v8, v6, :cond_e

    .line 204
    .line 205
    if-ge v5, v6, :cond_e

    .line 206
    .line 207
    if-ge v15, v6, :cond_e

    .line 208
    .line 209
    shl-int/lit8 v8, v8, 0x8

    .line 210
    .line 211
    shl-int/lit8 v5, v5, 0x10

    .line 212
    .line 213
    shl-int/lit8 v15, v15, 0x18

    .line 214
    .line 215
    or-int/2addr v14, v8

    .line 216
    or-int/2addr v14, v5

    .line 217
    or-int/2addr v14, v15

    .line 218
    mul-int v14, v14, v17

    .line 219
    .line 220
    invoke-static {v14, v7}, Ljava/lang/Integer;->rotateLeft(II)I

    .line 221
    .line 222
    .line 223
    move-result v5

    .line 224
    mul-int v5, v5, v16

    .line 225
    .line 226
    xor-int/2addr v11, v5

    .line 227
    const/16 v5, 0xd

    .line 228
    .line 229
    invoke-static {v11, v5}, Ljava/lang/Integer;->rotateLeft(II)I

    .line 230
    .line 231
    .line 232
    move-result v5

    .line 233
    mul-int/lit8 v5, v5, 0x5

    .line 234
    .line 235
    add-int v11, v5, v20

    .line 236
    .line 237
    add-int/lit8 v12, v12, 0x4

    .line 238
    .line 239
    move v10, v13

    .line 240
    goto :goto_2

    .line 241
    :cond_d
    const/16 v21, 0x1

    .line 242
    .line 243
    :cond_e
    move-wide/from16 v13, v18

    .line 244
    .line 245
    const/4 v5, 0x0

    .line 246
    :goto_3
    if-ge v10, v9, :cond_14

    .line 247
    .line 248
    invoke-interface {v2, v10}, Ljava/lang/CharSequence;->charAt(I)C

    .line 249
    .line 250
    .line 251
    move-result v8

    .line 252
    if-ge v8, v6, :cond_f

    .line 253
    .line 254
    int-to-long v6, v8

    .line 255
    shl-long/2addr v6, v5

    .line 256
    or-long/2addr v13, v6

    .line 257
    add-int/lit8 v12, v12, 0x1

    .line 258
    .line 259
    add-int/lit8 v5, v5, 0x8

    .line 260
    .line 261
    goto :goto_4

    .line 262
    :cond_f
    const/16 v6, 0x800

    .line 263
    .line 264
    if-ge v8, v6, :cond_10

    .line 265
    .line 266
    invoke-static {v8}, Lxmr;->h(C)J

    .line 267
    .line 268
    .line 269
    move-result-wide v6

    .line 270
    shl-long/2addr v6, v5

    .line 271
    or-long/2addr v13, v6

    .line 272
    add-int/lit8 v12, v12, 0x2

    .line 273
    .line 274
    add-int/lit8 v5, v5, 0x10

    .line 275
    .line 276
    goto :goto_4

    .line 277
    :cond_10
    const v6, 0xd800

    .line 278
    .line 279
    .line 280
    if-lt v8, v6, :cond_12

    .line 281
    .line 282
    const v6, 0xdfff

    .line 283
    .line 284
    .line 285
    if-gt v8, v6, :cond_12

    .line 286
    .line 287
    invoke-static {v2, v10}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 288
    .line 289
    .line 290
    move-result v6

    .line 291
    if-ne v6, v8, :cond_11

    .line 292
    .line 293
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v2

    .line 297
    invoke-virtual {v2, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    check-cast v4, Lxlt;

    .line 302
    .line 303
    invoke-virtual {v4, v2}, Lxlt;->a([B)Lxmb;

    .line 304
    .line 305
    .line 306
    move-result-object v2

    .line 307
    goto :goto_5

    .line 308
    :cond_11
    invoke-static {v6}, Lxmr;->i(I)J

    .line 309
    .line 310
    .line 311
    move-result-wide v6

    .line 312
    shl-long/2addr v6, v5

    .line 313
    or-long/2addr v13, v6

    .line 314
    add-int/lit8 v12, v12, 0x4

    .line 315
    .line 316
    add-int/lit8 v5, v5, 0x20

    .line 317
    .line 318
    add-int/lit8 v10, v10, 0x1

    .line 319
    .line 320
    goto :goto_4

    .line 321
    :cond_12
    invoke-static {v8}, Lxmr;->g(C)J

    .line 322
    .line 323
    .line 324
    move-result-wide v6

    .line 325
    shl-long/2addr v6, v5

    .line 326
    or-long/2addr v13, v6

    .line 327
    add-int/lit8 v12, v12, 0x3

    .line 328
    .line 329
    add-int/lit8 v5, v5, 0x18

    .line 330
    .line 331
    :goto_4
    const/16 v6, 0x20

    .line 332
    .line 333
    if-lt v5, v6, :cond_13

    .line 334
    .line 335
    long-to-int v7, v13

    .line 336
    mul-int v7, v7, v17

    .line 337
    .line 338
    const/16 v8, 0xf

    .line 339
    .line 340
    invoke-static {v7, v8}, Ljava/lang/Integer;->rotateLeft(II)I

    .line 341
    .line 342
    .line 343
    move-result v7

    .line 344
    mul-int v7, v7, v16

    .line 345
    .line 346
    xor-int/2addr v11, v7

    .line 347
    const/16 v7, 0xd

    .line 348
    .line 349
    invoke-static {v11, v7}, Ljava/lang/Integer;->rotateLeft(II)I

    .line 350
    .line 351
    .line 352
    move-result v8

    .line 353
    mul-int/lit8 v8, v8, 0x5

    .line 354
    .line 355
    ushr-long/2addr v13, v6

    .line 356
    add-int v8, v8, v20

    .line 357
    .line 358
    add-int/lit8 v5, v5, -0x20

    .line 359
    .line 360
    move v11, v8

    .line 361
    :cond_13
    add-int/lit8 v10, v10, 0x1

    .line 362
    .line 363
    const/16 v6, 0x80

    .line 364
    .line 365
    goto :goto_3

    .line 366
    :cond_14
    long-to-int v2, v13

    .line 367
    mul-int v2, v2, v17

    .line 368
    .line 369
    const/16 v8, 0xf

    .line 370
    .line 371
    invoke-static {v2, v8}, Ljava/lang/Integer;->rotateLeft(II)I

    .line 372
    .line 373
    .line 374
    move-result v2

    .line 375
    mul-int v2, v2, v16

    .line 376
    .line 377
    xor-int/2addr v11, v2

    .line 378
    invoke-static {v11, v12}, Lxmr;->j(II)Lxmb;

    .line 379
    .line 380
    .line 381
    move-result-object v2

    .line 382
    goto :goto_5

    .line 383
    :cond_15
    const/16 v21, 0x1

    .line 384
    .line 385
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v2

    .line 389
    invoke-virtual {v2, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 390
    .line 391
    .line 392
    move-result-object v2

    .line 393
    check-cast v4, Lxlt;

    .line 394
    .line 395
    invoke-virtual {v4, v2}, Lxlt;->a([B)Lxmb;

    .line 396
    .line 397
    .line 398
    move-result-object v2

    .line 399
    :goto_5
    invoke-virtual {v2}, Lxmb;->a()I

    .line 400
    .line 401
    .line 402
    move-result v2

    .line 403
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 404
    .line 405
    .line 406
    move-result-object v2

    .line 407
    :goto_6
    move-object v4, v2

    .line 408
    iget-object v2, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->c:Lvck;

    .line 409
    .line 410
    if-nez v2, :cond_17

    .line 411
    .line 412
    monitor-enter p0

    .line 413
    :try_start_0
    iget-object v2, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->c:Lvck;

    .line 414
    .line 415
    if-nez v2, :cond_16

    .line 416
    .line 417
    new-instance v2, Lvck;

    .line 418
    .line 419
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 420
    .line 421
    .line 422
    iput-object v2, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->c:Lvck;

    .line 423
    .line 424
    :cond_16
    monitor-exit p0

    .line 425
    goto :goto_8

    .line 426
    :goto_7
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 427
    throw v0

    .line 428
    :catchall_0
    move-exception v0

    .line 429
    goto :goto_7

    .line 430
    :cond_17
    :goto_8
    iget-object v2, v0, Lvbz;->c:Ladrf;

    .line 431
    .line 432
    if-nez v2, :cond_18

    .line 433
    .line 434
    sget-object v2, Ladrf;->a:Ladrf;

    .line 435
    .line 436
    :cond_18
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 437
    .line 438
    .line 439
    move-result-object v2

    .line 440
    sget-object v3, Lvck;->a:Lvcj;

    .line 441
    .line 442
    invoke-static {v3, v2}, Lvck;->b(Lvcj;Laayh;)V

    .line 443
    .line 444
    .line 445
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 446
    .line 447
    check-cast v3, Ladrf;

    .line 448
    .line 449
    iget-object v3, v3, Ladrf;->j:Ladpd;

    .line 450
    .line 451
    if-nez v3, :cond_19

    .line 452
    .line 453
    sget-object v3, Ladpd;->a:Ladpd;

    .line 454
    .line 455
    :cond_19
    iget v3, v3, Ladpd;->b:I

    .line 456
    .line 457
    and-int/lit8 v3, v3, 0x1

    .line 458
    .line 459
    if-eqz v3, :cond_1d

    .line 460
    .line 461
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 462
    .line 463
    check-cast v3, Ladrf;

    .line 464
    .line 465
    iget-object v3, v3, Ladrf;->j:Ladpd;

    .line 466
    .line 467
    if-nez v3, :cond_1a

    .line 468
    .line 469
    sget-object v3, Ladpd;->a:Ladpd;

    .line 470
    .line 471
    :cond_1a
    iget-object v3, v3, Ladpd;->c:Ladpc;

    .line 472
    .line 473
    if-nez v3, :cond_1b

    .line 474
    .line 475
    sget-object v3, Ladpc;->a:Ladpc;

    .line 476
    .line 477
    :cond_1b
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 478
    .line 479
    .line 480
    move-result-object v3

    .line 481
    sget-object v5, Lvck;->b:Lvcj;

    .line 482
    .line 483
    invoke-static {v5, v3}, Lvck;->b(Lvcj;Laayh;)V

    .line 484
    .line 485
    .line 486
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 487
    .line 488
    check-cast v5, Ladrf;

    .line 489
    .line 490
    iget-object v5, v5, Ladrf;->j:Ladpd;

    .line 491
    .line 492
    if-nez v5, :cond_1c

    .line 493
    .line 494
    sget-object v5, Ladpd;->a:Ladpd;

    .line 495
    .line 496
    :cond_1c
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 497
    .line 498
    .line 499
    move-result-object v5

    .line 500
    invoke-virtual {v5}, Laawz;->O()V

    .line 501
    .line 502
    .line 503
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 504
    .line 505
    check-cast v6, Ladpd;

    .line 506
    .line 507
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 508
    .line 509
    .line 510
    move-result-object v3

    .line 511
    check-cast v3, Ladpc;

    .line 512
    .line 513
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    iput-object v3, v6, Ladpd;->c:Ladpc;

    .line 517
    .line 518
    iget v3, v6, Ladpd;->b:I

    .line 519
    .line 520
    or-int/lit8 v3, v3, 0x1

    .line 521
    .line 522
    iput v3, v6, Ladpd;->b:I

    .line 523
    .line 524
    invoke-virtual {v2}, Laawz;->O()V

    .line 525
    .line 526
    .line 527
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 528
    .line 529
    check-cast v3, Ladrf;

    .line 530
    .line 531
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 532
    .line 533
    .line 534
    move-result-object v5

    .line 535
    check-cast v5, Ladpd;

    .line 536
    .line 537
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 538
    .line 539
    .line 540
    iput-object v5, v3, Ladrf;->j:Ladpd;

    .line 541
    .line 542
    iget v5, v3, Ladrf;->b:I

    .line 543
    .line 544
    or-int/lit16 v5, v5, 0x100

    .line 545
    .line 546
    iput v5, v3, Ladrf;->b:I

    .line 547
    .line 548
    :cond_1d
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 549
    .line 550
    check-cast v3, Ladrf;

    .line 551
    .line 552
    iget-object v3, v3, Ladrf;->h:Ladqt;

    .line 553
    .line 554
    if-nez v3, :cond_1e

    .line 555
    .line 556
    sget-object v3, Ladqt;->a:Ladqt;

    .line 557
    .line 558
    :cond_1e
    iget v3, v3, Ladqt;->b:I

    .line 559
    .line 560
    and-int/lit16 v3, v3, 0x100

    .line 561
    .line 562
    const/4 v5, 0x4

    .line 563
    if-eqz v3, :cond_28

    .line 564
    .line 565
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 566
    .line 567
    check-cast v3, Ladrf;

    .line 568
    .line 569
    iget-object v3, v3, Ladrf;->h:Ladqt;

    .line 570
    .line 571
    if-nez v3, :cond_1f

    .line 572
    .line 573
    sget-object v3, Ladqt;->a:Ladqt;

    .line 574
    .line 575
    :cond_1f
    iget-object v3, v3, Ladqt;->i:Lxyi;

    .line 576
    .line 577
    if-nez v3, :cond_20

    .line 578
    .line 579
    sget-object v3, Lxyi;->a:Lxyi;

    .line 580
    .line 581
    :cond_20
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 582
    .line 583
    .line 584
    move-result-object v3

    .line 585
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 586
    .line 587
    check-cast v6, Lxyi;

    .line 588
    .line 589
    iget-object v6, v6, Lxyi;->e:Lxyf;

    .line 590
    .line 591
    if-nez v6, :cond_21

    .line 592
    .line 593
    sget-object v6, Lxyf;->a:Lxyf;

    .line 594
    .line 595
    :cond_21
    invoke-static {v6}, Lvck;->c(Lxyf;)Lxyf;

    .line 596
    .line 597
    .line 598
    move-result-object v6

    .line 599
    invoke-virtual {v3}, Laawz;->O()V

    .line 600
    .line 601
    .line 602
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 603
    .line 604
    check-cast v7, Lxyi;

    .line 605
    .line 606
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 607
    .line 608
    .line 609
    iput-object v6, v7, Lxyi;->e:Lxyf;

    .line 610
    .line 611
    iget v6, v7, Lxyi;->b:I

    .line 612
    .line 613
    or-int/lit8 v6, v6, 0x1

    .line 614
    .line 615
    iput v6, v7, Lxyi;->b:I

    .line 616
    .line 617
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 618
    .line 619
    check-cast v6, Lxyi;

    .line 620
    .line 621
    iget-object v6, v6, Lxyi;->f:Laaxu;

    .line 622
    .line 623
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 624
    .line 625
    .line 626
    move-result-object v6

    .line 627
    invoke-virtual {v3}, Laawz;->O()V

    .line 628
    .line 629
    .line 630
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 631
    .line 632
    check-cast v7, Lxyi;

    .line 633
    .line 634
    sget-object v8, Laayr;->a:Laayr;

    .line 635
    .line 636
    iput-object v8, v7, Lxyi;->f:Laaxu;

    .line 637
    .line 638
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 639
    .line 640
    .line 641
    move-result-object v6

    .line 642
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 643
    .line 644
    .line 645
    move-result v7

    .line 646
    if-eqz v7, :cond_22

    .line 647
    .line 648
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 649
    .line 650
    .line 651
    move-result-object v7

    .line 652
    check-cast v7, Lxyf;

    .line 653
    .line 654
    invoke-static {v7}, Lvck;->c(Lxyf;)Lxyf;

    .line 655
    .line 656
    .line 657
    move-result-object v7

    .line 658
    invoke-virtual {v3}, Laawz;->O()V

    .line 659
    .line 660
    .line 661
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 662
    .line 663
    check-cast v8, Lxyi;

    .line 664
    .line 665
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    invoke-virtual {v8}, Lxyi;->b()V

    .line 669
    .line 670
    .line 671
    iget-object v8, v8, Lxyi;->f:Laaxu;

    .line 672
    .line 673
    invoke-interface {v8, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 674
    .line 675
    .line 676
    goto :goto_9

    .line 677
    :cond_22
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 678
    .line 679
    check-cast v6, Lxyi;

    .line 680
    .line 681
    iget v7, v6, Lxyi;->c:I

    .line 682
    .line 683
    if-ne v7, v5, :cond_23

    .line 684
    .line 685
    iget-object v6, v6, Lxyi;->d:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast v6, Lxyg;

    .line 688
    .line 689
    goto :goto_a

    .line 690
    :cond_23
    sget-object v6, Lxyg;->a:Lxyg;

    .line 691
    .line 692
    :goto_a
    iget-object v6, v6, Lxyg;->b:Laaxu;

    .line 693
    .line 694
    sget-object v7, Lxyg;->a:Lxyg;

    .line 695
    .line 696
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 697
    .line 698
    .line 699
    move-result-object v7

    .line 700
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 701
    .line 702
    .line 703
    move-result-object v6

    .line 704
    :goto_b
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 705
    .line 706
    .line 707
    move-result v8

    .line 708
    if-eqz v8, :cond_26

    .line 709
    .line 710
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 711
    .line 712
    .line 713
    move-result-object v8

    .line 714
    check-cast v8, Lxyh;

    .line 715
    .line 716
    iget-object v9, v8, Lxyh;->c:Lxyf;

    .line 717
    .line 718
    if-nez v9, :cond_24

    .line 719
    .line 720
    sget-object v9, Lxyf;->a:Lxyf;

    .line 721
    .line 722
    :cond_24
    iget v10, v9, Lxyf;->b:I

    .line 723
    .line 724
    and-int/lit8 v10, v10, 0x2

    .line 725
    .line 726
    if-eqz v10, :cond_25

    .line 727
    .line 728
    invoke-virtual {v8}, Laaxe;->q()Laawz;

    .line 729
    .line 730
    .line 731
    move-result-object v8

    .line 732
    invoke-static {v9}, Lvck;->c(Lxyf;)Lxyf;

    .line 733
    .line 734
    .line 735
    move-result-object v9

    .line 736
    invoke-virtual {v8}, Laawz;->O()V

    .line 737
    .line 738
    .line 739
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 740
    .line 741
    check-cast v10, Lxyh;

    .line 742
    .line 743
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 744
    .line 745
    .line 746
    iput-object v9, v10, Lxyh;->c:Lxyf;

    .line 747
    .line 748
    iget v9, v10, Lxyh;->b:I

    .line 749
    .line 750
    or-int/lit8 v9, v9, 0x1

    .line 751
    .line 752
    iput v9, v10, Lxyh;->b:I

    .line 753
    .line 754
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 755
    .line 756
    .line 757
    move-result-object v8

    .line 758
    check-cast v8, Lxyh;

    .line 759
    .line 760
    :cond_25
    invoke-virtual {v7}, Laawz;->O()V

    .line 761
    .line 762
    .line 763
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 764
    .line 765
    check-cast v9, Lxyg;

    .line 766
    .line 767
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    invoke-virtual {v9}, Lxyg;->b()V

    .line 771
    .line 772
    .line 773
    iget-object v9, v9, Lxyg;->b:Laaxu;

    .line 774
    .line 775
    invoke-interface {v9, v8}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 776
    .line 777
    .line 778
    goto :goto_b

    .line 779
    :cond_26
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 780
    .line 781
    .line 782
    move-result-object v6

    .line 783
    check-cast v6, Lxyg;

    .line 784
    .line 785
    invoke-virtual {v3}, Laawz;->O()V

    .line 786
    .line 787
    .line 788
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 789
    .line 790
    check-cast v7, Lxyi;

    .line 791
    .line 792
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 793
    .line 794
    .line 795
    iput-object v6, v7, Lxyi;->d:Ljava/lang/Object;

    .line 796
    .line 797
    iput v5, v7, Lxyi;->c:I

    .line 798
    .line 799
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 800
    .line 801
    check-cast v6, Ladrf;

    .line 802
    .line 803
    iget-object v6, v6, Ladrf;->h:Ladqt;

    .line 804
    .line 805
    if-nez v6, :cond_27

    .line 806
    .line 807
    sget-object v6, Ladqt;->a:Ladqt;

    .line 808
    .line 809
    :cond_27
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 810
    .line 811
    .line 812
    move-result-object v6

    .line 813
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 814
    .line 815
    .line 816
    move-result-object v3

    .line 817
    check-cast v3, Lxyi;

    .line 818
    .line 819
    invoke-virtual {v6}, Laawz;->O()V

    .line 820
    .line 821
    .line 822
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 823
    .line 824
    check-cast v7, Ladqt;

    .line 825
    .line 826
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    iput-object v3, v7, Ladqt;->i:Lxyi;

    .line 830
    .line 831
    iget v3, v7, Ladqt;->b:I

    .line 832
    .line 833
    or-int/lit16 v3, v3, 0x100

    .line 834
    .line 835
    iput v3, v7, Ladqt;->b:I

    .line 836
    .line 837
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 838
    .line 839
    .line 840
    move-result-object v3

    .line 841
    check-cast v3, Ladqt;

    .line 842
    .line 843
    invoke-virtual {v2}, Laawz;->O()V

    .line 844
    .line 845
    .line 846
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 847
    .line 848
    check-cast v6, Ladrf;

    .line 849
    .line 850
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 851
    .line 852
    .line 853
    iput-object v3, v6, Ladrf;->h:Ladqt;

    .line 854
    .line 855
    iget v3, v6, Ladrf;->b:I

    .line 856
    .line 857
    or-int/lit8 v3, v3, 0x40

    .line 858
    .line 859
    iput v3, v6, Ladrf;->b:I

    .line 860
    .line 861
    :cond_28
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 862
    .line 863
    check-cast v3, Ladrf;

    .line 864
    .line 865
    iget-object v3, v3, Ladrf;->i:Ladrb;

    .line 866
    .line 867
    if-nez v3, :cond_29

    .line 868
    .line 869
    sget-object v3, Ladrb;->a:Ladrb;

    .line 870
    .line 871
    :cond_29
    iget-object v3, v3, Ladrb;->k:Laaxu;

    .line 872
    .line 873
    invoke-interface {v3}, Laaxu;->size()I

    .line 874
    .line 875
    .line 876
    move-result v3

    .line 877
    if-eqz v3, :cond_2e

    .line 878
    .line 879
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 880
    .line 881
    check-cast v3, Ladrf;

    .line 882
    .line 883
    iget-object v3, v3, Ladrf;->i:Ladrb;

    .line 884
    .line 885
    if-nez v3, :cond_2a

    .line 886
    .line 887
    sget-object v3, Ladrb;->a:Ladrb;

    .line 888
    .line 889
    :cond_2a
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 890
    .line 891
    .line 892
    move-result-object v3

    .line 893
    const/4 v6, 0x0

    .line 894
    :goto_c
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 895
    .line 896
    check-cast v7, Ladrb;

    .line 897
    .line 898
    iget-object v7, v7, Ladrb;->k:Laaxu;

    .line 899
    .line 900
    invoke-interface {v7}, Laaxu;->size()I

    .line 901
    .line 902
    .line 903
    move-result v7

    .line 904
    if-ge v6, v7, :cond_2d

    .line 905
    .line 906
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 907
    .line 908
    check-cast v7, Ladrb;

    .line 909
    .line 910
    iget-object v7, v7, Ladrb;->k:Laaxu;

    .line 911
    .line 912
    invoke-interface {v7, v6}, Laaxu;->get(I)Ljava/lang/Object;

    .line 913
    .line 914
    .line 915
    move-result-object v7

    .line 916
    check-cast v7, Ladra;

    .line 917
    .line 918
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 919
    .line 920
    .line 921
    move-result-object v7

    .line 922
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 923
    .line 924
    check-cast v8, Ladra;

    .line 925
    .line 926
    iget-object v8, v8, Ladra;->c:Ljava/lang/String;

    .line 927
    .line 928
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 929
    .line 930
    .line 931
    move-result v8

    .line 932
    if-nez v8, :cond_2c

    .line 933
    .line 934
    invoke-virtual {v7}, Laawz;->O()V

    .line 935
    .line 936
    .line 937
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 938
    .line 939
    check-cast v8, Ladra;

    .line 940
    .line 941
    sget-object v9, Laaye;->a:Laaye;

    .line 942
    .line 943
    iput-object v9, v8, Ladra;->d:Laaxo;

    .line 944
    .line 945
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 946
    .line 947
    check-cast v8, Ladra;

    .line 948
    .line 949
    iget-object v8, v8, Ladra;->c:Ljava/lang/String;

    .line 950
    .line 951
    invoke-static {v8}, Lvck;->a(Ljava/lang/String;)Ljava/util/List;

    .line 952
    .line 953
    .line 954
    move-result-object v8

    .line 955
    invoke-virtual {v7}, Laawz;->O()V

    .line 956
    .line 957
    .line 958
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 959
    .line 960
    check-cast v9, Ladra;

    .line 961
    .line 962
    iget-object v10, v9, Ladra;->d:Laaxo;

    .line 963
    .line 964
    invoke-interface {v10}, Laaxo;->c()Z

    .line 965
    .line 966
    .line 967
    move-result v11

    .line 968
    if-nez v11, :cond_2b

    .line 969
    .line 970
    invoke-static {v10}, Laaxe;->D(Laaxo;)Laaxo;

    .line 971
    .line 972
    .line 973
    move-result-object v10

    .line 974
    iput-object v10, v9, Ladra;->d:Laaxo;

    .line 975
    .line 976
    :cond_2b
    iget-object v9, v9, Ladra;->d:Laaxo;

    .line 977
    .line 978
    invoke-static {v8, v9}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 979
    .line 980
    .line 981
    :cond_2c
    invoke-virtual {v7}, Laawz;->O()V

    .line 982
    .line 983
    .line 984
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 985
    .line 986
    check-cast v8, Ladra;

    .line 987
    .line 988
    iget v9, v8, Ladra;->b:I

    .line 989
    .line 990
    and-int/lit8 v9, v9, -0x2

    .line 991
    .line 992
    iput v9, v8, Ladra;->b:I

    .line 993
    .line 994
    sget-object v9, Ladra;->a:Ladra;

    .line 995
    .line 996
    iget-object v9, v9, Ladra;->c:Ljava/lang/String;

    .line 997
    .line 998
    iput-object v9, v8, Ladra;->c:Ljava/lang/String;

    .line 999
    .line 1000
    invoke-virtual {v3}, Laawz;->O()V

    .line 1001
    .line 1002
    .line 1003
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 1004
    .line 1005
    check-cast v8, Ladrb;

    .line 1006
    .line 1007
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v7

    .line 1011
    check-cast v7, Ladra;

    .line 1012
    .line 1013
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1014
    .line 1015
    .line 1016
    invoke-virtual {v8}, Ladrb;->b()V

    .line 1017
    .line 1018
    .line 1019
    iget-object v8, v8, Ladrb;->k:Laaxu;

    .line 1020
    .line 1021
    invoke-interface {v8, v6, v7}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 1022
    .line 1023
    .line 1024
    add-int/lit8 v6, v6, 0x1

    .line 1025
    .line 1026
    goto/16 :goto_c

    .line 1027
    .line 1028
    :cond_2d
    invoke-virtual {v2}, Laawz;->O()V

    .line 1029
    .line 1030
    .line 1031
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 1032
    .line 1033
    check-cast v6, Ladrf;

    .line 1034
    .line 1035
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1036
    .line 1037
    .line 1038
    move-result-object v3

    .line 1039
    check-cast v3, Ladrb;

    .line 1040
    .line 1041
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1042
    .line 1043
    .line 1044
    iput-object v3, v6, Ladrf;->i:Ladrb;

    .line 1045
    .line 1046
    iget v3, v6, Ladrf;->b:I

    .line 1047
    .line 1048
    const/16 v15, 0x80

    .line 1049
    .line 1050
    or-int/2addr v3, v15

    .line 1051
    iput v3, v6, Ladrf;->b:I

    .line 1052
    .line 1053
    :cond_2e
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1054
    .line 1055
    check-cast v3, Ladrf;

    .line 1056
    .line 1057
    iget-object v3, v3, Ladrf;->g:Ladpw;

    .line 1058
    .line 1059
    if-nez v3, :cond_2f

    .line 1060
    .line 1061
    sget-object v3, Ladpw;->a:Ladpw;

    .line 1062
    .line 1063
    :cond_2f
    iget-object v3, v3, Ladpw;->b:Laaxu;

    .line 1064
    .line 1065
    invoke-interface {v3}, Laaxu;->size()I

    .line 1066
    .line 1067
    .line 1068
    move-result v3

    .line 1069
    if-eqz v3, :cond_38

    .line 1070
    .line 1071
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1072
    .line 1073
    check-cast v3, Ladrf;

    .line 1074
    .line 1075
    iget-object v3, v3, Ladrf;->g:Ladpw;

    .line 1076
    .line 1077
    if-nez v3, :cond_30

    .line 1078
    .line 1079
    sget-object v3, Ladpw;->a:Ladpw;

    .line 1080
    .line 1081
    :cond_30
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v3

    .line 1085
    const/4 v6, 0x0

    .line 1086
    :goto_d
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 1087
    .line 1088
    check-cast v7, Ladpw;

    .line 1089
    .line 1090
    iget-object v7, v7, Ladpw;->b:Laaxu;

    .line 1091
    .line 1092
    invoke-interface {v7}, Laaxu;->size()I

    .line 1093
    .line 1094
    .line 1095
    move-result v7

    .line 1096
    if-ge v6, v7, :cond_33

    .line 1097
    .line 1098
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 1099
    .line 1100
    check-cast v7, Ladpw;

    .line 1101
    .line 1102
    iget-object v7, v7, Ladpw;->b:Laaxu;

    .line 1103
    .line 1104
    invoke-interface {v7, v6}, Laaxu;->get(I)Ljava/lang/Object;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v7

    .line 1108
    check-cast v7, Ladpv;

    .line 1109
    .line 1110
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v7

    .line 1114
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1115
    .line 1116
    check-cast v8, Ladpv;

    .line 1117
    .line 1118
    iget-object v8, v8, Ladpv;->s:Ljava/lang/String;

    .line 1119
    .line 1120
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 1121
    .line 1122
    .line 1123
    move-result v8

    .line 1124
    if-nez v8, :cond_32

    .line 1125
    .line 1126
    invoke-virtual {v7}, Laawz;->O()V

    .line 1127
    .line 1128
    .line 1129
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1130
    .line 1131
    check-cast v8, Ladpv;

    .line 1132
    .line 1133
    sget-object v9, Laaye;->a:Laaye;

    .line 1134
    .line 1135
    iput-object v9, v8, Ladpv;->t:Laaxo;

    .line 1136
    .line 1137
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1138
    .line 1139
    check-cast v8, Ladpv;

    .line 1140
    .line 1141
    iget-object v8, v8, Ladpv;->s:Ljava/lang/String;

    .line 1142
    .line 1143
    invoke-static {v8}, Lvck;->a(Ljava/lang/String;)Ljava/util/List;

    .line 1144
    .line 1145
    .line 1146
    move-result-object v8

    .line 1147
    invoke-virtual {v7}, Laawz;->O()V

    .line 1148
    .line 1149
    .line 1150
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 1151
    .line 1152
    check-cast v9, Ladpv;

    .line 1153
    .line 1154
    iget-object v10, v9, Ladpv;->t:Laaxo;

    .line 1155
    .line 1156
    invoke-interface {v10}, Laaxo;->c()Z

    .line 1157
    .line 1158
    .line 1159
    move-result v11

    .line 1160
    if-nez v11, :cond_31

    .line 1161
    .line 1162
    invoke-static {v10}, Laaxe;->D(Laaxo;)Laaxo;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v10

    .line 1166
    iput-object v10, v9, Ladpv;->t:Laaxo;

    .line 1167
    .line 1168
    :cond_31
    iget-object v9, v9, Ladpv;->t:Laaxo;

    .line 1169
    .line 1170
    invoke-static {v8, v9}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1171
    .line 1172
    .line 1173
    :cond_32
    invoke-virtual {v7}, Laawz;->O()V

    .line 1174
    .line 1175
    .line 1176
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1177
    .line 1178
    check-cast v8, Ladpv;

    .line 1179
    .line 1180
    iget v9, v8, Ladpv;->b:I

    .line 1181
    .line 1182
    const v10, -0x80001

    .line 1183
    .line 1184
    .line 1185
    and-int/2addr v9, v10

    .line 1186
    iput v9, v8, Ladpv;->b:I

    .line 1187
    .line 1188
    sget-object v9, Ladpv;->a:Ladpv;

    .line 1189
    .line 1190
    iget-object v9, v9, Ladpv;->s:Ljava/lang/String;

    .line 1191
    .line 1192
    iput-object v9, v8, Ladpv;->s:Ljava/lang/String;

    .line 1193
    .line 1194
    invoke-virtual {v3}, Laawz;->O()V

    .line 1195
    .line 1196
    .line 1197
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 1198
    .line 1199
    check-cast v8, Ladpw;

    .line 1200
    .line 1201
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1202
    .line 1203
    .line 1204
    move-result-object v7

    .line 1205
    check-cast v7, Ladpv;

    .line 1206
    .line 1207
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1208
    .line 1209
    .line 1210
    invoke-virtual {v8}, Ladpw;->b()V

    .line 1211
    .line 1212
    .line 1213
    iget-object v8, v8, Ladpw;->b:Laaxu;

    .line 1214
    .line 1215
    invoke-interface {v8, v6, v7}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 1216
    .line 1217
    .line 1218
    add-int/lit8 v6, v6, 0x1

    .line 1219
    .line 1220
    goto/16 :goto_d

    .line 1221
    .line 1222
    :cond_33
    const/4 v6, 0x0

    .line 1223
    :goto_e
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 1224
    .line 1225
    check-cast v7, Ladpw;

    .line 1226
    .line 1227
    iget-object v7, v7, Ladpw;->c:Laaxu;

    .line 1228
    .line 1229
    invoke-interface {v7}, Laaxu;->size()I

    .line 1230
    .line 1231
    .line 1232
    move-result v7

    .line 1233
    if-ge v6, v7, :cond_37

    .line 1234
    .line 1235
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 1236
    .line 1237
    check-cast v7, Ladpw;

    .line 1238
    .line 1239
    iget-object v7, v7, Ladpw;->c:Laaxu;

    .line 1240
    .line 1241
    invoke-interface {v7, v6}, Laaxu;->get(I)Ljava/lang/Object;

    .line 1242
    .line 1243
    .line 1244
    move-result-object v7

    .line 1245
    check-cast v7, Ladpy;

    .line 1246
    .line 1247
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 1248
    .line 1249
    .line 1250
    move-result-object v7

    .line 1251
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1252
    .line 1253
    check-cast v8, Ladpy;

    .line 1254
    .line 1255
    iget-object v8, v8, Ladpy;->c:Ljava/lang/String;

    .line 1256
    .line 1257
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 1258
    .line 1259
    .line 1260
    move-result v8

    .line 1261
    if-nez v8, :cond_35

    .line 1262
    .line 1263
    invoke-virtual {v7}, Laawz;->O()V

    .line 1264
    .line 1265
    .line 1266
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1267
    .line 1268
    check-cast v8, Ladpy;

    .line 1269
    .line 1270
    sget-object v9, Laaye;->a:Laaye;

    .line 1271
    .line 1272
    iput-object v9, v8, Ladpy;->d:Laaxo;

    .line 1273
    .line 1274
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1275
    .line 1276
    check-cast v8, Ladpy;

    .line 1277
    .line 1278
    iget-object v8, v8, Ladpy;->c:Ljava/lang/String;

    .line 1279
    .line 1280
    invoke-static {v8}, Lvck;->a(Ljava/lang/String;)Ljava/util/List;

    .line 1281
    .line 1282
    .line 1283
    move-result-object v8

    .line 1284
    invoke-virtual {v7}, Laawz;->O()V

    .line 1285
    .line 1286
    .line 1287
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 1288
    .line 1289
    check-cast v9, Ladpy;

    .line 1290
    .line 1291
    iget-object v10, v9, Ladpy;->d:Laaxo;

    .line 1292
    .line 1293
    invoke-interface {v10}, Laaxo;->c()Z

    .line 1294
    .line 1295
    .line 1296
    move-result v11

    .line 1297
    if-nez v11, :cond_34

    .line 1298
    .line 1299
    invoke-static {v10}, Laaxe;->D(Laaxo;)Laaxo;

    .line 1300
    .line 1301
    .line 1302
    move-result-object v10

    .line 1303
    iput-object v10, v9, Ladpy;->d:Laaxo;

    .line 1304
    .line 1305
    :cond_34
    iget-object v9, v9, Ladpy;->d:Laaxo;

    .line 1306
    .line 1307
    invoke-static {v8, v9}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1308
    .line 1309
    .line 1310
    :cond_35
    invoke-virtual {v7}, Laawz;->O()V

    .line 1311
    .line 1312
    .line 1313
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1314
    .line 1315
    check-cast v8, Ladpy;

    .line 1316
    .line 1317
    iget v9, v8, Ladpy;->b:I

    .line 1318
    .line 1319
    and-int/lit8 v9, v9, -0x2

    .line 1320
    .line 1321
    iput v9, v8, Ladpy;->b:I

    .line 1322
    .line 1323
    sget-object v9, Ladpy;->a:Ladpy;

    .line 1324
    .line 1325
    iget-object v9, v9, Ladpy;->c:Ljava/lang/String;

    .line 1326
    .line 1327
    iput-object v9, v8, Ladpy;->c:Ljava/lang/String;

    .line 1328
    .line 1329
    invoke-virtual {v3}, Laawz;->O()V

    .line 1330
    .line 1331
    .line 1332
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 1333
    .line 1334
    check-cast v8, Ladpw;

    .line 1335
    .line 1336
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1337
    .line 1338
    .line 1339
    move-result-object v7

    .line 1340
    check-cast v7, Ladpy;

    .line 1341
    .line 1342
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1343
    .line 1344
    .line 1345
    iget-object v9, v8, Ladpw;->c:Laaxu;

    .line 1346
    .line 1347
    invoke-interface {v9}, Laaxu;->c()Z

    .line 1348
    .line 1349
    .line 1350
    move-result v10

    .line 1351
    if-nez v10, :cond_36

    .line 1352
    .line 1353
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v9

    .line 1357
    iput-object v9, v8, Ladpw;->c:Laaxu;

    .line 1358
    .line 1359
    :cond_36
    iget-object v8, v8, Ladpw;->c:Laaxu;

    .line 1360
    .line 1361
    invoke-interface {v8, v6, v7}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 1362
    .line 1363
    .line 1364
    add-int/lit8 v6, v6, 0x1

    .line 1365
    .line 1366
    goto/16 :goto_e

    .line 1367
    .line 1368
    :cond_37
    invoke-virtual {v2}, Laawz;->O()V

    .line 1369
    .line 1370
    .line 1371
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 1372
    .line 1373
    check-cast v6, Ladrf;

    .line 1374
    .line 1375
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1376
    .line 1377
    .line 1378
    move-result-object v3

    .line 1379
    check-cast v3, Ladpw;

    .line 1380
    .line 1381
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1382
    .line 1383
    .line 1384
    iput-object v3, v6, Ladrf;->g:Ladpw;

    .line 1385
    .line 1386
    iget v3, v6, Ladrf;->b:I

    .line 1387
    .line 1388
    const/16 v22, 0x20

    .line 1389
    .line 1390
    or-int/lit8 v3, v3, 0x20

    .line 1391
    .line 1392
    iput v3, v6, Ladrf;->b:I

    .line 1393
    .line 1394
    :cond_38
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1395
    .line 1396
    check-cast v3, Ladrf;

    .line 1397
    .line 1398
    iget-object v3, v3, Ladrf;->l:Ladpz;

    .line 1399
    .line 1400
    if-nez v3, :cond_39

    .line 1401
    .line 1402
    sget-object v3, Ladpz;->a:Ladpz;

    .line 1403
    .line 1404
    :cond_39
    iget-object v3, v3, Ladpz;->c:Laaxu;

    .line 1405
    .line 1406
    invoke-interface {v3}, Laaxu;->size()I

    .line 1407
    .line 1408
    .line 1409
    move-result v3

    .line 1410
    if-eqz v3, :cond_3d

    .line 1411
    .line 1412
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1413
    .line 1414
    check-cast v3, Ladrf;

    .line 1415
    .line 1416
    iget-object v3, v3, Ladrf;->l:Ladpz;

    .line 1417
    .line 1418
    if-nez v3, :cond_3a

    .line 1419
    .line 1420
    sget-object v3, Ladpz;->a:Ladpz;

    .line 1421
    .line 1422
    :cond_3a
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 1423
    .line 1424
    .line 1425
    move-result-object v3

    .line 1426
    const/4 v6, 0x0

    .line 1427
    :goto_f
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 1428
    .line 1429
    check-cast v7, Ladpz;

    .line 1430
    .line 1431
    iget-object v7, v7, Ladpz;->c:Laaxu;

    .line 1432
    .line 1433
    invoke-interface {v7}, Laaxu;->size()I

    .line 1434
    .line 1435
    .line 1436
    move-result v7

    .line 1437
    if-ge v6, v7, :cond_3c

    .line 1438
    .line 1439
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 1440
    .line 1441
    check-cast v7, Ladpz;

    .line 1442
    .line 1443
    iget-object v7, v7, Ladpz;->c:Laaxu;

    .line 1444
    .line 1445
    invoke-interface {v7, v6}, Laaxu;->get(I)Ljava/lang/Object;

    .line 1446
    .line 1447
    .line 1448
    move-result-object v7

    .line 1449
    check-cast v7, Ladqa;

    .line 1450
    .line 1451
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 1452
    .line 1453
    .line 1454
    move-result-object v7

    .line 1455
    check-cast v7, Laaxb;

    .line 1456
    .line 1457
    sget-object v8, Lvck;->c:Lvcj;

    .line 1458
    .line 1459
    invoke-static {v8, v7}, Lvck;->b(Lvcj;Laayh;)V

    .line 1460
    .line 1461
    .line 1462
    invoke-virtual {v3}, Laawz;->O()V

    .line 1463
    .line 1464
    .line 1465
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 1466
    .line 1467
    check-cast v8, Ladpz;

    .line 1468
    .line 1469
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1470
    .line 1471
    .line 1472
    move-result-object v7

    .line 1473
    check-cast v7, Ladqa;

    .line 1474
    .line 1475
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1476
    .line 1477
    .line 1478
    iget-object v9, v8, Ladpz;->c:Laaxu;

    .line 1479
    .line 1480
    invoke-interface {v9}, Laaxu;->c()Z

    .line 1481
    .line 1482
    .line 1483
    move-result v10

    .line 1484
    if-nez v10, :cond_3b

    .line 1485
    .line 1486
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1487
    .line 1488
    .line 1489
    move-result-object v9

    .line 1490
    iput-object v9, v8, Ladpz;->c:Laaxu;

    .line 1491
    .line 1492
    :cond_3b
    iget-object v8, v8, Ladpz;->c:Laaxu;

    .line 1493
    .line 1494
    invoke-interface {v8, v6, v7}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 1495
    .line 1496
    .line 1497
    add-int/lit8 v6, v6, 0x1

    .line 1498
    .line 1499
    goto :goto_f

    .line 1500
    :cond_3c
    invoke-virtual {v2}, Laawz;->O()V

    .line 1501
    .line 1502
    .line 1503
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 1504
    .line 1505
    check-cast v6, Ladrf;

    .line 1506
    .line 1507
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1508
    .line 1509
    .line 1510
    move-result-object v3

    .line 1511
    check-cast v3, Ladpz;

    .line 1512
    .line 1513
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1514
    .line 1515
    .line 1516
    iput-object v3, v6, Ladrf;->l:Ladpz;

    .line 1517
    .line 1518
    iget v3, v6, Ladrf;->b:I

    .line 1519
    .line 1520
    or-int/lit16 v3, v3, 0x400

    .line 1521
    .line 1522
    iput v3, v6, Ladrf;->b:I

    .line 1523
    .line 1524
    :cond_3d
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1525
    .line 1526
    .line 1527
    move-result-object v2

    .line 1528
    move-object v3, v2

    .line 1529
    check-cast v3, Ladrf;

    .line 1530
    .line 1531
    iget-object v2, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->d:Lwsj;

    .line 1532
    .line 1533
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 1534
    .line 1535
    .line 1536
    move-result-object v2

    .line 1537
    check-cast v2, Ljava/lang/Boolean;

    .line 1538
    .line 1539
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1540
    .line 1541
    .line 1542
    move-result v2

    .line 1543
    if-eqz v2, :cond_3e

    .line 1544
    .line 1545
    sget-object v0, Lybx;->a:Lycb;

    .line 1546
    .line 1547
    return-object v0

    .line 1548
    :cond_3e
    sget-object v2, Lvcf;->j:Laegx;

    .line 1549
    .line 1550
    invoke-virtual {v0, v2}, Laaxc;->d(Laegx;)V

    .line 1551
    .line 1552
    .line 1553
    iget-object v0, v0, Laaxc;->w:Laawv;

    .line 1554
    .line 1555
    iget-object v6, v2, Laegx;->a:Ljava/lang/Object;

    .line 1556
    .line 1557
    check-cast v6, Laaxd;

    .line 1558
    .line 1559
    invoke-virtual {v0, v6}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 1560
    .line 1561
    .line 1562
    move-result-object v0

    .line 1563
    if-nez v0, :cond_3f

    .line 1564
    .line 1565
    iget-object v0, v2, Laegx;->d:Ljava/lang/Object;

    .line 1566
    .line 1567
    goto :goto_10

    .line 1568
    :cond_3f
    invoke-virtual {v2, v0}, Laegx;->b(Ljava/lang/Object;)V

    .line 1569
    .line 1570
    .line 1571
    :goto_10
    check-cast v0, Lvcf;

    .line 1572
    .line 1573
    iget-boolean v2, v0, Lvcf;->h:Z

    .line 1574
    .line 1575
    iget v6, v3, Ladrf;->b:I

    .line 1576
    .line 1577
    and-int/lit8 v6, v6, 0x40

    .line 1578
    .line 1579
    if-eqz v6, :cond_40

    .line 1580
    .line 1581
    move/from16 v7, v21

    .line 1582
    .line 1583
    goto :goto_11

    .line 1584
    :cond_40
    const/4 v7, 0x0

    .line 1585
    :goto_11
    iget-object v6, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->e:Lacbx;

    .line 1586
    .line 1587
    if-nez v6, :cond_42

    .line 1588
    .line 1589
    monitor-enter p0

    .line 1590
    :try_start_1
    iget-object v6, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->e:Lacbx;

    .line 1591
    .line 1592
    if-nez v6, :cond_41

    .line 1593
    .line 1594
    new-instance v6, Lacbx;

    .line 1595
    .line 1596
    invoke-direct {v6}, Lacbx;-><init>()V

    .line 1597
    .line 1598
    .line 1599
    iput-object v6, v1, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->e:Lacbx;

    .line 1600
    .line 1601
    :cond_41
    monitor-exit p0

    .line 1602
    goto :goto_13

    .line 1603
    :goto_12
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 1604
    throw v0

    .line 1605
    :catchall_1
    move-exception v0

    .line 1606
    goto :goto_12

    .line 1607
    :cond_42
    :goto_13
    if-nez v2, :cond_43

    .line 1608
    .line 1609
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1610
    .line 1611
    invoke-static {v2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1612
    .line 1613
    .line 1614
    move-result-object v2

    .line 1615
    goto :goto_14

    .line 1616
    :cond_43
    iget-object v2, v6, Lacbx;->b:Ljava/lang/Object;

    .line 1617
    .line 1618
    check-cast v2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 1619
    .line 1620
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1621
    .line 1622
    .line 1623
    move-result-object v2

    .line 1624
    check-cast v2, Ljava/lang/Boolean;

    .line 1625
    .line 1626
    if-eqz v2, :cond_44

    .line 1627
    .line 1628
    invoke-static {v2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1629
    .line 1630
    .line 1631
    move-result-object v2

    .line 1632
    :goto_14
    move-object/from16 v9, p1

    .line 1633
    .line 1634
    goto :goto_18

    .line 1635
    :cond_44
    iget-object v2, v6, Lacbx;->c:Ljava/lang/Object;

    .line 1636
    .line 1637
    if-nez v2, :cond_46

    .line 1638
    .line 1639
    monitor-enter v6

    .line 1640
    :try_start_2
    iget-object v2, v6, Lacbx;->c:Ljava/lang/Object;

    .line 1641
    .line 1642
    if-nez v2, :cond_45

    .line 1643
    .line 1644
    sget-object v2, Lmjf;->a:Lrig;

    .line 1645
    .line 1646
    new-instance v2, Lmja;

    .line 1647
    .line 1648
    new-instance v8, Lmje;

    .line 1649
    .line 1650
    invoke-direct {v8}, Lmje;-><init>()V

    .line 1651
    .line 1652
    .line 1653
    move-object/from16 v9, p1

    .line 1654
    .line 1655
    invoke-direct {v2, v9, v8}, Lmja;-><init>(Landroid/content/Context;Lmje;)V

    .line 1656
    .line 1657
    .line 1658
    iput-object v2, v6, Lacbx;->c:Ljava/lang/Object;

    .line 1659
    .line 1660
    goto :goto_15

    .line 1661
    :cond_45
    move-object/from16 v9, p1

    .line 1662
    .line 1663
    :goto_15
    monitor-exit v6

    .line 1664
    goto :goto_17

    .line 1665
    :goto_16
    monitor-exit v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 1666
    throw v0

    .line 1667
    :catchall_2
    move-exception v0

    .line 1668
    goto :goto_16

    .line 1669
    :cond_46
    move-object/from16 v9, p1

    .line 1670
    .line 1671
    :goto_17
    if-nez v7, :cond_47

    .line 1672
    .line 1673
    iget-object v7, v6, Lacbx;->a:Ljava/lang/Object;

    .line 1674
    .line 1675
    check-cast v7, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1676
    .line 1677
    move/from16 v8, v21

    .line 1678
    .line 1679
    invoke-virtual {v7, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 1680
    .line 1681
    .line 1682
    move-result v7

    .line 1683
    if-nez v7, :cond_47

    .line 1684
    .line 1685
    new-instance v7, Lvcc;

    .line 1686
    .line 1687
    invoke-direct {v7, v6}, Lvcc;-><init>(Lacbx;)V

    .line 1688
    .line 1689
    .line 1690
    move-object v8, v2

    .line 1691
    check-cast v8, Lmja;

    .line 1692
    .line 1693
    invoke-virtual {v8, v7}, Lmja;->b(Lmjg;)V

    .line 1694
    .line 1695
    .line 1696
    :cond_47
    check-cast v2, Lmja;

    .line 1697
    .line 1698
    invoke-virtual {v2}, Lmja;->a()Lmgt;

    .line 1699
    .line 1700
    .line 1701
    move-result-object v2

    .line 1702
    invoke-static {v2}, Lpjh;->bo(Lmgt;)Lycb;

    .line 1703
    .line 1704
    .line 1705
    move-result-object v2

    .line 1706
    invoke-static {v2}, Lybv;->v(Lycb;)Lybv;

    .line 1707
    .line 1708
    .line 1709
    move-result-object v2

    .line 1710
    new-instance v7, Lubq;

    .line 1711
    .line 1712
    const/16 v8, 0x8

    .line 1713
    .line 1714
    invoke-direct {v7, v6, v8}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 1715
    .line 1716
    .line 1717
    invoke-static {v7}, Lwnx;->a(Lwqz;)Lwqz;

    .line 1718
    .line 1719
    .line 1720
    move-result-object v6

    .line 1721
    sget-object v7, Lyav;->a:Lyav;

    .line 1722
    .line 1723
    invoke-virtual {v2, v6, v7}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1724
    .line 1725
    .line 1726
    move-result-object v2

    .line 1727
    new-instance v6, Lunm;

    .line 1728
    .line 1729
    invoke-direct {v6, v5}, Lunm;-><init>(I)V

    .line 1730
    .line 1731
    .line 1732
    const-class v5, Ljava/lang/Throwable;

    .line 1733
    .line 1734
    invoke-virtual {v2, v5, v6, v7}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1735
    .line 1736
    .line 1737
    move-result-object v2

    .line 1738
    :goto_18
    move-object v5, v0

    .line 1739
    move-object v7, v2

    .line 1740
    new-instance v0, Lhzd;

    .line 1741
    .line 1742
    const/16 v6, 0x10

    .line 1743
    .line 1744
    move-object v2, v9

    .line 1745
    invoke-direct/range {v0 .. v6}, Lhzd;-><init>(Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;Landroid/content/Context;Ladrf;Ljava/lang/Integer;Lvcf;I)V

    .line 1746
    .line 1747
    .line 1748
    sget-object v1, Lyav;->a:Lyav;

    .line 1749
    .line 1750
    invoke-static {v7, v0, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1751
    .line 1752
    .line 1753
    move-result-object v0

    .line 1754
    return-object v0
.end method
