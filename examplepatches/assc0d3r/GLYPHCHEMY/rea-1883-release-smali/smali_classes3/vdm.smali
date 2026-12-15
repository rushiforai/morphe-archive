.class public final synthetic Lvdm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgf;


# virtual methods
.method public final a(Lmgt;)Ljava/lang/Object;
    .locals 16

    .line 1
    invoke-virtual/range {p1 .. p1}, Lmgt;->e()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lmeh;

    .line 6
    .line 7
    sget-object v1, Lvdj;->a:Lvdj;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v2, v0, Lmeh;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v1}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v3, Lvdj;

    .line 21
    .line 22
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    iget v4, v3, Lvdj;->b:I

    .line 26
    .line 27
    const/4 v5, 0x1

    .line 28
    or-int/2addr v4, v5

    .line 29
    iput v4, v3, Lvdj;->b:I

    .line 30
    .line 31
    iput-object v2, v3, Lvdj;->c:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v2, v0, Lmeh;->c:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v1}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v3, Lvdj;

    .line 41
    .line 42
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    iget v4, v3, Lvdj;->b:I

    .line 46
    .line 47
    const/4 v6, 0x4

    .line 48
    or-int/2addr v4, v6

    .line 49
    iput v4, v3, Lvdj;->b:I

    .line 50
    .line 51
    iput-object v2, v3, Lvdj;->e:Ljava/lang/String;

    .line 52
    .line 53
    iget-boolean v2, v0, Lmeh;->f:Z

    .line 54
    .line 55
    invoke-virtual {v1}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast v3, Lvdj;

    .line 61
    .line 62
    iget v4, v3, Lvdj;->b:I

    .line 63
    .line 64
    or-int/lit8 v4, v4, 0x8

    .line 65
    .line 66
    iput v4, v3, Lvdj;->b:I

    .line 67
    .line 68
    iput-boolean v2, v3, Lvdj;->h:Z

    .line 69
    .line 70
    iget-wide v2, v0, Lmeh;->g:J

    .line 71
    .line 72
    invoke-virtual {v1}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast v4, Lvdj;

    .line 78
    .line 79
    iget v7, v4, Lvdj;->b:I

    .line 80
    .line 81
    or-int/lit8 v7, v7, 0x10

    .line 82
    .line 83
    iput v7, v4, Lvdj;->b:I

    .line 84
    .line 85
    iput-wide v2, v4, Lvdj;->i:J

    .line 86
    .line 87
    iget-object v2, v0, Lmeh;->b:[B

    .line 88
    .line 89
    const-string v3, "Expected no InvalidProtocolBufferException as data UTF8 validity is not checked."

    .line 90
    .line 91
    const/4 v4, 0x2

    .line 92
    const/4 v7, 0x0

    .line 93
    if-eqz v2, :cond_0

    .line 94
    .line 95
    array-length v8, v2

    .line 96
    sget-object v9, Laawg;->d:Laawg;

    .line 97
    .line 98
    :try_start_0
    invoke-static {v2, v7, v8}, Laawg;->B([BII)Laawg;

    .line 99
    .line 100
    .line 101
    move-result-object v2
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    invoke-virtual {v1}, Laawz;->O()V

    .line 103
    .line 104
    .line 105
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 106
    .line 107
    check-cast v8, Lvdj;

    .line 108
    .line 109
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iget v9, v8, Lvdj;->b:I

    .line 113
    .line 114
    or-int/2addr v9, v4

    .line 115
    iput v9, v8, Lvdj;->b:I

    .line 116
    .line 117
    iput-object v2, v8, Lvdj;->d:Laawg;

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :catch_0
    move-exception v0

    .line 121
    new-instance v1, Ljava/lang/AssertionError;

    .line 122
    .line 123
    invoke-direct {v1, v3, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 124
    .line 125
    .line 126
    throw v1

    .line 127
    :cond_0
    :goto_0
    iget-object v0, v0, Lmeh;->d:[Lmeg;

    .line 128
    .line 129
    array-length v2, v0

    .line 130
    move v8, v7

    .line 131
    :goto_1
    if-ge v8, v2, :cond_a

    .line 132
    .line 133
    aget-object v9, v0, v8

    .line 134
    .line 135
    iget-object v10, v9, Lmeg;->b:[Lmeo;

    .line 136
    .line 137
    array-length v11, v10

    .line 138
    move v12, v7

    .line 139
    :goto_2
    if-ge v12, v11, :cond_7

    .line 140
    .line 141
    aget-object v13, v10, v12

    .line 142
    .line 143
    iget v14, v13, Lmeo;->g:I

    .line 144
    .line 145
    if-eq v14, v5, :cond_5

    .line 146
    .line 147
    if-eq v14, v4, :cond_4

    .line 148
    .line 149
    const/4 v15, 0x3

    .line 150
    if-eq v14, v15, :cond_3

    .line 151
    .line 152
    if-eq v14, v6, :cond_2

    .line 153
    .line 154
    const/4 v15, 0x5

    .line 155
    if-ne v14, v15, :cond_1

    .line 156
    .line 157
    sget-object v14, Lvdk;->a:Lvdk;

    .line 158
    .line 159
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 160
    .line 161
    .line 162
    move-result-object v14

    .line 163
    move/from16 p0, v5

    .line 164
    .line 165
    iget-object v5, v13, Lmeo;->a:Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {v14}, Laawz;->O()V

    .line 168
    .line 169
    .line 170
    iget-object v4, v14, Laawz;->b:Laaxe;

    .line 171
    .line 172
    check-cast v4, Lvdk;

    .line 173
    .line 174
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    iget v6, v4, Lvdk;->b:I

    .line 178
    .line 179
    or-int/lit8 v6, v6, 0x1

    .line 180
    .line 181
    iput v6, v4, Lvdk;->b:I

    .line 182
    .line 183
    iput-object v5, v4, Lvdk;->e:Ljava/lang/String;

    .line 184
    .line 185
    invoke-virtual {v13}, Lmeo;->f()[B

    .line 186
    .line 187
    .line 188
    move-result-object v4

    .line 189
    array-length v5, v4

    .line 190
    sget-object v6, Laawg;->d:Laawg;

    .line 191
    .line 192
    :try_start_1
    invoke-static {v4, v7, v5}, Laawg;->B([BII)Laawg;

    .line 193
    .line 194
    .line 195
    move-result-object v4
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1

    .line 196
    invoke-virtual {v14}, Laawz;->O()V

    .line 197
    .line 198
    .line 199
    iget-object v5, v14, Laawz;->b:Laaxe;

    .line 200
    .line 201
    check-cast v5, Lvdk;

    .line 202
    .line 203
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    iput v15, v5, Lvdk;->c:I

    .line 207
    .line 208
    iput-object v4, v5, Lvdk;->d:Ljava/lang/Object;

    .line 209
    .line 210
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    check-cast v4, Lvdk;

    .line 215
    .line 216
    const/4 v7, 0x2

    .line 217
    const/4 v14, 0x4

    .line 218
    goto/16 :goto_4

    .line 219
    .line 220
    :catch_1
    move-exception v0

    .line 221
    new-instance v1, Ljava/lang/AssertionError;

    .line 222
    .line 223
    invoke-direct {v1, v3, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 224
    .line 225
    .line 226
    throw v1

    .line 227
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 228
    .line 229
    const-string v1, "Unrecognized flag type: "

    .line 230
    .line 231
    invoke-static {v14, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v1

    .line 235
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    throw v0

    .line 239
    :cond_2
    move/from16 p0, v5

    .line 240
    .line 241
    sget-object v4, Lvdk;->a:Lvdk;

    .line 242
    .line 243
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 244
    .line 245
    .line 246
    move-result-object v4

    .line 247
    iget-object v5, v13, Lmeo;->a:Ljava/lang/String;

    .line 248
    .line 249
    invoke-virtual {v4}, Laawz;->O()V

    .line 250
    .line 251
    .line 252
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 253
    .line 254
    check-cast v6, Lvdk;

    .line 255
    .line 256
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    iget v14, v6, Lvdk;->b:I

    .line 260
    .line 261
    or-int/lit8 v14, v14, 0x1

    .line 262
    .line 263
    iput v14, v6, Lvdk;->b:I

    .line 264
    .line 265
    iput-object v5, v6, Lvdk;->e:Ljava/lang/String;

    .line 266
    .line 267
    invoke-virtual {v13}, Lmeo;->c()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    invoke-virtual {v4}, Laawz;->O()V

    .line 272
    .line 273
    .line 274
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 275
    .line 276
    check-cast v6, Lvdk;

    .line 277
    .line 278
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    const/4 v14, 0x4

    .line 282
    iput v14, v6, Lvdk;->c:I

    .line 283
    .line 284
    iput-object v5, v6, Lvdk;->d:Ljava/lang/Object;

    .line 285
    .line 286
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 287
    .line 288
    .line 289
    move-result-object v4

    .line 290
    check-cast v4, Lvdk;

    .line 291
    .line 292
    goto :goto_3

    .line 293
    :cond_3
    move/from16 p0, v5

    .line 294
    .line 295
    move v14, v6

    .line 296
    sget-object v4, Lvdk;->a:Lvdk;

    .line 297
    .line 298
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 299
    .line 300
    .line 301
    move-result-object v4

    .line 302
    iget-object v5, v13, Lmeo;->a:Ljava/lang/String;

    .line 303
    .line 304
    invoke-virtual {v4}, Laawz;->O()V

    .line 305
    .line 306
    .line 307
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 308
    .line 309
    check-cast v6, Lvdk;

    .line 310
    .line 311
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    iget v7, v6, Lvdk;->b:I

    .line 315
    .line 316
    or-int/lit8 v7, v7, 0x1

    .line 317
    .line 318
    iput v7, v6, Lvdk;->b:I

    .line 319
    .line 320
    iput-object v5, v6, Lvdk;->e:Ljava/lang/String;

    .line 321
    .line 322
    invoke-virtual {v13}, Lmeo;->a()D

    .line 323
    .line 324
    .line 325
    move-result-wide v5

    .line 326
    invoke-virtual {v4}, Laawz;->O()V

    .line 327
    .line 328
    .line 329
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 330
    .line 331
    check-cast v7, Lvdk;

    .line 332
    .line 333
    iput v15, v7, Lvdk;->c:I

    .line 334
    .line 335
    invoke-static {v5, v6}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 336
    .line 337
    .line 338
    move-result-object v5

    .line 339
    iput-object v5, v7, Lvdk;->d:Ljava/lang/Object;

    .line 340
    .line 341
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 342
    .line 343
    .line 344
    move-result-object v4

    .line 345
    check-cast v4, Lvdk;

    .line 346
    .line 347
    :goto_3
    const/4 v7, 0x2

    .line 348
    goto :goto_4

    .line 349
    :cond_4
    move/from16 p0, v5

    .line 350
    .line 351
    move v14, v6

    .line 352
    sget-object v4, Lvdk;->a:Lvdk;

    .line 353
    .line 354
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 355
    .line 356
    .line 357
    move-result-object v4

    .line 358
    iget-object v5, v13, Lmeo;->a:Ljava/lang/String;

    .line 359
    .line 360
    invoke-virtual {v4}, Laawz;->O()V

    .line 361
    .line 362
    .line 363
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 364
    .line 365
    check-cast v6, Lvdk;

    .line 366
    .line 367
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    iget v7, v6, Lvdk;->b:I

    .line 371
    .line 372
    or-int/lit8 v7, v7, 0x1

    .line 373
    .line 374
    iput v7, v6, Lvdk;->b:I

    .line 375
    .line 376
    iput-object v5, v6, Lvdk;->e:Ljava/lang/String;

    .line 377
    .line 378
    invoke-virtual {v13}, Lmeo;->e()Z

    .line 379
    .line 380
    .line 381
    move-result v5

    .line 382
    invoke-virtual {v4}, Laawz;->O()V

    .line 383
    .line 384
    .line 385
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 386
    .line 387
    check-cast v6, Lvdk;

    .line 388
    .line 389
    const/4 v7, 0x2

    .line 390
    iput v7, v6, Lvdk;->c:I

    .line 391
    .line 392
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 393
    .line 394
    .line 395
    move-result-object v5

    .line 396
    iput-object v5, v6, Lvdk;->d:Ljava/lang/Object;

    .line 397
    .line 398
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 399
    .line 400
    .line 401
    move-result-object v4

    .line 402
    check-cast v4, Lvdk;

    .line 403
    .line 404
    goto :goto_4

    .line 405
    :cond_5
    move v7, v4

    .line 406
    move/from16 p0, v5

    .line 407
    .line 408
    move v14, v6

    .line 409
    sget-object v4, Lvdk;->a:Lvdk;

    .line 410
    .line 411
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 412
    .line 413
    .line 414
    move-result-object v4

    .line 415
    iget-object v5, v13, Lmeo;->a:Ljava/lang/String;

    .line 416
    .line 417
    invoke-virtual {v4}, Laawz;->O()V

    .line 418
    .line 419
    .line 420
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 421
    .line 422
    check-cast v6, Lvdk;

    .line 423
    .line 424
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    iget v15, v6, Lvdk;->b:I

    .line 428
    .line 429
    or-int/lit8 v15, v15, 0x1

    .line 430
    .line 431
    iput v15, v6, Lvdk;->b:I

    .line 432
    .line 433
    iput-object v5, v6, Lvdk;->e:Ljava/lang/String;

    .line 434
    .line 435
    invoke-virtual {v13}, Lmeo;->b()J

    .line 436
    .line 437
    .line 438
    move-result-wide v5

    .line 439
    invoke-virtual {v4}, Laawz;->O()V

    .line 440
    .line 441
    .line 442
    iget-object v13, v4, Laawz;->b:Laaxe;

    .line 443
    .line 444
    check-cast v13, Lvdk;

    .line 445
    .line 446
    move/from16 v15, p0

    .line 447
    .line 448
    iput v15, v13, Lvdk;->c:I

    .line 449
    .line 450
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 451
    .line 452
    .line 453
    move-result-object v5

    .line 454
    iput-object v5, v13, Lvdk;->d:Ljava/lang/Object;

    .line 455
    .line 456
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 457
    .line 458
    .line 459
    move-result-object v4

    .line 460
    check-cast v4, Lvdk;

    .line 461
    .line 462
    :goto_4
    invoke-virtual {v1}, Laawz;->O()V

    .line 463
    .line 464
    .line 465
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 466
    .line 467
    check-cast v5, Lvdj;

    .line 468
    .line 469
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    iget-object v6, v5, Lvdj;->f:Laaxu;

    .line 473
    .line 474
    invoke-interface {v6}, Laaxu;->c()Z

    .line 475
    .line 476
    .line 477
    move-result v13

    .line 478
    if-nez v13, :cond_6

    .line 479
    .line 480
    invoke-interface {v6}, Laaxu;->size()I

    .line 481
    .line 482
    .line 483
    move-result v13

    .line 484
    const/4 v15, 0x1

    .line 485
    shl-int/2addr v13, v15

    .line 486
    invoke-interface {v6, v13}, Laaxu;->e(I)Laaxu;

    .line 487
    .line 488
    .line 489
    move-result-object v6

    .line 490
    iput-object v6, v5, Lvdj;->f:Laaxu;

    .line 491
    .line 492
    :cond_6
    iget-object v5, v5, Lvdj;->f:Laaxu;

    .line 493
    .line 494
    invoke-interface {v5, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 495
    .line 496
    .line 497
    add-int/lit8 v12, v12, 0x1

    .line 498
    .line 499
    move v4, v7

    .line 500
    move v6, v14

    .line 501
    const/4 v5, 0x1

    .line 502
    const/4 v7, 0x0

    .line 503
    goto/16 :goto_2

    .line 504
    .line 505
    :cond_7
    move v7, v4

    .line 506
    move v14, v6

    .line 507
    iget-object v4, v9, Lmeg;->c:[Ljava/lang/String;

    .line 508
    .line 509
    if-eqz v4, :cond_9

    .line 510
    .line 511
    const/4 v5, 0x0

    .line 512
    :goto_5
    array-length v6, v4

    .line 513
    if-ge v5, v6, :cond_9

    .line 514
    .line 515
    aget-object v6, v4, v5

    .line 516
    .line 517
    invoke-virtual {v1}, Laawz;->O()V

    .line 518
    .line 519
    .line 520
    iget-object v9, v1, Laawz;->b:Laaxe;

    .line 521
    .line 522
    check-cast v9, Lvdj;

    .line 523
    .line 524
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    iget-object v10, v9, Lvdj;->g:Laaxu;

    .line 528
    .line 529
    invoke-interface {v10}, Laaxu;->c()Z

    .line 530
    .line 531
    .line 532
    move-result v11

    .line 533
    if-nez v11, :cond_8

    .line 534
    .line 535
    invoke-interface {v10}, Laaxu;->size()I

    .line 536
    .line 537
    .line 538
    move-result v11

    .line 539
    const/4 v15, 0x1

    .line 540
    shl-int/2addr v11, v15

    .line 541
    invoke-interface {v10, v11}, Laaxu;->e(I)Laaxu;

    .line 542
    .line 543
    .line 544
    move-result-object v10

    .line 545
    iput-object v10, v9, Lvdj;->g:Laaxu;

    .line 546
    .line 547
    :cond_8
    iget-object v9, v9, Lvdj;->g:Laaxu;

    .line 548
    .line 549
    invoke-interface {v9, v6}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 550
    .line 551
    .line 552
    add-int/lit8 v5, v5, 0x1

    .line 553
    .line 554
    goto :goto_5

    .line 555
    :cond_9
    const/4 v15, 0x1

    .line 556
    add-int/lit8 v8, v8, 0x1

    .line 557
    .line 558
    move v4, v7

    .line 559
    move v6, v14

    .line 560
    move v5, v15

    .line 561
    const/4 v7, 0x0

    .line 562
    goto/16 :goto_1

    .line 563
    .line 564
    :cond_a
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    check-cast v0, Lvdj;

    .line 569
    .line 570
    return-object v0
.end method
