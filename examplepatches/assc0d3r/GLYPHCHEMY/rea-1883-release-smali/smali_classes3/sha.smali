.class public final synthetic Lsha;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lwyx;

.field public final synthetic b:Lj$/time/Instant;

.field public final synthetic c:I

.field public final synthetic d:I


# direct methods
.method public synthetic constructor <init>(Lwyx;Lj$/time/Instant;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsha;->a:Lwyx;

    .line 5
    .line 6
    iput-object p2, p0, Lsha;->b:Lj$/time/Instant;

    .line 7
    .line 8
    iput p3, p0, Lsha;->c:I

    .line 9
    .line 10
    iput p4, p0, Lsha;->d:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Lsic;

    .line 6
    .line 7
    sget-object v2, Lshf;->a:Lxhg;

    .line 8
    .line 9
    iget-object v2, v0, Lsha;->b:Lj$/time/Instant;

    .line 10
    .line 11
    invoke-virtual {v2}, Lj$/time/Instant;->getEpochSecond()J

    .line 12
    .line 13
    .line 14
    move-result-wide v2

    .line 15
    iget-object v4, v0, Lsha;->a:Lwyx;

    .line 16
    .line 17
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    const-string v6, "DCONTEXT"

    .line 22
    .line 23
    if-eqz v5, :cond_1

    .line 24
    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object v5, v1, Lsic;->i:Laaxu;

    .line 28
    .line 29
    invoke-interface {v5}, Laaxu;->size()I

    .line 30
    .line 31
    .line 32
    move-result v5

    .line 33
    if-nez v5, :cond_1

    .line 34
    .line 35
    iget-object v5, v1, Lsic;->d:Laaxu;

    .line 36
    .line 37
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 42
    .line 43
    .line 44
    move-result v7

    .line 45
    if-eqz v7, :cond_0

    .line 46
    .line 47
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    check-cast v7, Lsib;

    .line 52
    .line 53
    iget-object v7, v7, Lsib;->d:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    if-nez v7, :cond_1

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    if-nez v1, :cond_1b

    .line 63
    .line 64
    sget-object v1, Lsic;->a:Lsic;

    .line 65
    .line 66
    return-object v1

    .line 67
    :cond_1
    if-eqz v1, :cond_2

    .line 68
    .line 69
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    goto :goto_1

    .line 74
    :cond_2
    sget-object v5, Lsic;->a:Lsic;

    .line 75
    .line 76
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    :goto_1
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast v7, Lsic;

    .line 83
    .line 84
    iget-wide v7, v7, Lsic;->c:J

    .line 85
    .line 86
    const-wide/16 v9, 0x1

    .line 87
    .line 88
    invoke-static {v9, v10, v2, v3}, Ljava/lang/Math;->max(JJ)J

    .line 89
    .line 90
    .line 91
    move-result-wide v2

    .line 92
    invoke-static {v7, v8, v2, v3}, Ljava/lang/Math;->max(JJ)J

    .line 93
    .line 94
    .line 95
    move-result-wide v2

    .line 96
    new-instance v7, Ljava/util/HashMap;

    .line 97
    .line 98
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    .line 99
    .line 100
    .line 101
    if-eqz v1, :cond_4

    .line 102
    .line 103
    iget-object v1, v1, Lsic;->i:Laaxu;

    .line 104
    .line 105
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result v8

    .line 113
    if-eqz v8, :cond_4

    .line 114
    .line 115
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v8

    .line 119
    check-cast v8, Lsib;

    .line 120
    .line 121
    if-eqz v8, :cond_3

    .line 122
    .line 123
    iget-object v11, v8, Lsib;->c:Ljava/lang/String;

    .line 124
    .line 125
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    .line 126
    .line 127
    .line 128
    move-result v11

    .line 129
    if-nez v11, :cond_3

    .line 130
    .line 131
    iget-object v11, v8, Lsib;->c:Ljava/lang/String;

    .line 132
    .line 133
    invoke-interface {v7, v11, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    :cond_3
    goto :goto_2

    .line 137
    :cond_4
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 138
    .line 139
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 140
    .line 141
    .line 142
    const/4 v8, 0x0

    .line 143
    invoke-virtual {v4, v8}, Lwyx;->E(I)Lxfp;

    .line 144
    .line 145
    .line 146
    move-result-object v11

    .line 147
    :goto_3
    iget v12, v0, Lsha;->d:I

    .line 148
    .line 149
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 150
    .line 151
    .line 152
    move-result v13

    .line 153
    const/16 v15, 0x20

    .line 154
    .line 155
    if-eqz v13, :cond_11

    .line 156
    .line 157
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v13

    .line 161
    check-cast v13, Labps;

    .line 162
    .line 163
    if-eqz v13, :cond_10

    .line 164
    .line 165
    iget-object v8, v13, Labps;->d:Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {v8}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v8

    .line 171
    sget-object v9, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 172
    .line 173
    invoke-virtual {v8, v9}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object v8

    .line 177
    sget-object v9, Lshf;->c:Lxaf;

    .line 178
    .line 179
    invoke-virtual {v9, v8}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v8

    .line 183
    if-nez v8, :cond_10

    .line 184
    .line 185
    iget-object v8, v13, Labps;->c:Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 188
    .line 189
    .line 190
    move-result v9

    .line 191
    const/16 v18, 0x0

    .line 192
    .line 193
    if-eqz v9, :cond_5

    .line 194
    .line 195
    move-object/from16 v8, v18

    .line 196
    .line 197
    const/16 v19, 0x1

    .line 198
    .line 199
    goto/16 :goto_6

    .line 200
    .line 201
    :cond_5
    new-instance v9, Ljava/lang/StringBuilder;

    .line 202
    .line 203
    const/16 v19, 0x1

    .line 204
    .line 205
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 206
    .line 207
    .line 208
    move-result v10

    .line 209
    invoke-direct {v9, v10}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 210
    .line 211
    .line 212
    move/from16 v20, v19

    .line 213
    .line 214
    const/4 v10, 0x0

    .line 215
    :goto_4
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 216
    .line 217
    .line 218
    move-result v14

    .line 219
    if-ge v10, v14, :cond_8

    .line 220
    .line 221
    invoke-virtual {v8, v10}, Ljava/lang/String;->codePointAt(I)I

    .line 222
    .line 223
    .line 224
    move-result v14

    .line 225
    invoke-static {v14}, Ljava/lang/Character;->charCount(I)I

    .line 226
    .line 227
    .line 228
    move-result v22

    .line 229
    add-int v10, v10, v22

    .line 230
    .line 231
    invoke-static {v14}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 232
    .line 233
    .line 234
    move-result v22

    .line 235
    if-eqz v22, :cond_7

    .line 236
    .line 237
    if-nez v20, :cond_6

    .line 238
    .line 239
    invoke-virtual {v9, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 240
    .line 241
    .line 242
    move/from16 v14, v19

    .line 243
    .line 244
    goto :goto_5

    .line 245
    :cond_6
    move/from16 v14, v20

    .line 246
    .line 247
    goto :goto_5

    .line 248
    :cond_7
    invoke-static {v14}, Ljava/lang/Character;->isISOControl(I)Z

    .line 249
    .line 250
    .line 251
    move-result v20

    .line 252
    if-nez v20, :cond_a

    .line 253
    .line 254
    const/16 v15, 0x3c

    .line 255
    .line 256
    if-eq v14, v15, :cond_a

    .line 257
    .line 258
    const/16 v15, 0x3e

    .line 259
    .line 260
    if-eq v14, v15, :cond_a

    .line 261
    .line 262
    const/16 v15, 0x2c

    .line 263
    .line 264
    if-eq v14, v15, :cond_a

    .line 265
    .line 266
    invoke-virtual {v9, v14}, Ljava/lang/StringBuilder;->appendCodePoint(I)Ljava/lang/StringBuilder;

    .line 267
    .line 268
    .line 269
    const/4 v14, 0x0

    .line 270
    :goto_5
    move/from16 v20, v14

    .line 271
    .line 272
    const/16 v15, 0x20

    .line 273
    .line 274
    goto :goto_4

    .line 275
    :cond_8
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->length()I

    .line 276
    .line 277
    .line 278
    move-result v8

    .line 279
    if-lez v8, :cond_9

    .line 280
    .line 281
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->length()I

    .line 282
    .line 283
    .line 284
    move-result v8

    .line 285
    add-int/lit8 v8, v8, -0x1

    .line 286
    .line 287
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 288
    .line 289
    .line 290
    move-result v8

    .line 291
    const/16 v10, 0x20

    .line 292
    .line 293
    if-ne v8, v10, :cond_9

    .line 294
    .line 295
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->length()I

    .line 296
    .line 297
    .line 298
    move-result v8

    .line 299
    add-int/lit8 v8, v8, -0x1

    .line 300
    .line 301
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 302
    .line 303
    .line 304
    :cond_9
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v8

    .line 308
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 309
    .line 310
    .line 311
    move-result v9

    .line 312
    if-nez v9, :cond_a

    .line 313
    .line 314
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 315
    .line 316
    .line 317
    move-result v9

    .line 318
    const/16 v10, 0x40

    .line 319
    .line 320
    if-gt v9, v10, :cond_a

    .line 321
    .line 322
    sget-object v9, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 323
    .line 324
    invoke-virtual {v8, v9}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 325
    .line 326
    .line 327
    move-result-object v9

    .line 328
    array-length v9, v9

    .line 329
    if-ge v9, v12, :cond_b

    .line 330
    .line 331
    :cond_a
    move-object/from16 v8, v18

    .line 332
    .line 333
    :cond_b
    :goto_6
    if-eqz v8, :cond_10

    .line 334
    .line 335
    iget v9, v13, Labps;->e:I

    .line 336
    .line 337
    int-to-long v9, v9

    .line 338
    const-wide/16 v14, 0x1

    .line 339
    .line 340
    invoke-static {v14, v15, v9, v10}, Ljava/lang/Math;->max(JJ)J

    .line 341
    .line 342
    .line 343
    move-result-wide v9

    .line 344
    iget v12, v13, Labps;->b:I

    .line 345
    .line 346
    and-int/lit8 v12, v12, 0x1

    .line 347
    .line 348
    if-eqz v12, :cond_e

    .line 349
    .line 350
    iget-object v12, v13, Labps;->f:Laazg;

    .line 351
    .line 352
    if-nez v12, :cond_c

    .line 353
    .line 354
    sget-object v12, Laazg;->a:Laazg;

    .line 355
    .line 356
    :cond_c
    iget-wide v14, v12, Laazg;->b:J

    .line 357
    .line 358
    const-wide/16 v22, 0x0

    .line 359
    .line 360
    cmp-long v12, v14, v22

    .line 361
    .line 362
    if-lez v12, :cond_e

    .line 363
    .line 364
    iget-object v12, v13, Labps;->f:Laazg;

    .line 365
    .line 366
    if-nez v12, :cond_d

    .line 367
    .line 368
    sget-object v12, Laazg;->a:Laazg;

    .line 369
    .line 370
    :cond_d
    iget-wide v12, v12, Laazg;->b:J

    .line 371
    .line 372
    goto :goto_7

    .line 373
    :cond_e
    move-wide v12, v2

    .line 374
    :goto_7
    invoke-interface {v1, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    move-result-object v14

    .line 378
    check-cast v14, Lsib;

    .line 379
    .line 380
    if-nez v14, :cond_f

    .line 381
    .line 382
    sget-object v14, Lsib;->a:Lsib;

    .line 383
    .line 384
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 385
    .line 386
    .line 387
    move-result-object v14

    .line 388
    invoke-virtual {v14}, Laawz;->O()V

    .line 389
    .line 390
    .line 391
    iget-object v15, v14, Laawz;->b:Laaxe;

    .line 392
    .line 393
    check-cast v15, Lsib;

    .line 394
    .line 395
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-wide/from16 v22, v2

    .line 399
    .line 400
    iget v2, v15, Lsib;->b:I

    .line 401
    .line 402
    or-int/lit8 v2, v2, 0x1

    .line 403
    .line 404
    iput v2, v15, Lsib;->b:I

    .line 405
    .line 406
    iput-object v8, v15, Lsib;->c:Ljava/lang/String;

    .line 407
    .line 408
    invoke-virtual {v14}, Laawz;->O()V

    .line 409
    .line 410
    .line 411
    iget-object v2, v14, Laawz;->b:Laaxe;

    .line 412
    .line 413
    check-cast v2, Lsib;

    .line 414
    .line 415
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    iget v3, v2, Lsib;->b:I

    .line 419
    .line 420
    or-int/lit8 v3, v3, 0x8

    .line 421
    .line 422
    iput v3, v2, Lsib;->b:I

    .line 423
    .line 424
    iput-object v6, v2, Lsib;->d:Ljava/lang/String;

    .line 425
    .line 426
    invoke-virtual {v14}, Laawz;->O()V

    .line 427
    .line 428
    .line 429
    iget-object v2, v14, Laawz;->b:Laaxe;

    .line 430
    .line 431
    check-cast v2, Lsib;

    .line 432
    .line 433
    iget v3, v2, Lsib;->b:I

    .line 434
    .line 435
    const/16 v21, 0x40

    .line 436
    .line 437
    or-int/lit8 v3, v3, 0x40

    .line 438
    .line 439
    iput v3, v2, Lsib;->b:I

    .line 440
    .line 441
    iput-wide v9, v2, Lsib;->f:J

    .line 442
    .line 443
    invoke-virtual {v14}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v2, v14, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v2, Lsib;

    .line 449
    .line 450
    iget v3, v2, Lsib;->b:I

    .line 451
    .line 452
    const/16 v20, 0x20

    .line 453
    .line 454
    or-int/lit8 v3, v3, 0x20

    .line 455
    .line 456
    iput v3, v2, Lsib;->b:I

    .line 457
    .line 458
    iput-wide v12, v2, Lsib;->e:J

    .line 459
    .line 460
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 461
    .line 462
    .line 463
    move-result-object v2

    .line 464
    check-cast v2, Lsib;

    .line 465
    .line 466
    invoke-interface {v1, v8, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    goto :goto_8

    .line 470
    :cond_f
    move-wide/from16 v22, v2

    .line 471
    .line 472
    invoke-virtual {v14}, Laaxe;->q()Laawz;

    .line 473
    .line 474
    .line 475
    move-result-object v2

    .line 476
    move-object v15, v4

    .line 477
    iget-wide v3, v14, Lsib;->f:J

    .line 478
    .line 479
    add-long/2addr v3, v9

    .line 480
    invoke-virtual {v2}, Laawz;->O()V

    .line 481
    .line 482
    .line 483
    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 484
    .line 485
    check-cast v9, Lsib;

    .line 486
    .line 487
    iget v10, v9, Lsib;->b:I

    .line 488
    .line 489
    const/16 v21, 0x40

    .line 490
    .line 491
    or-int/lit8 v10, v10, 0x40

    .line 492
    .line 493
    iput v10, v9, Lsib;->b:I

    .line 494
    .line 495
    iput-wide v3, v9, Lsib;->f:J

    .line 496
    .line 497
    iget-wide v3, v14, Lsib;->e:J

    .line 498
    .line 499
    invoke-static {v3, v4, v12, v13}, Ljava/lang/Math;->max(JJ)J

    .line 500
    .line 501
    .line 502
    move-result-wide v3

    .line 503
    invoke-virtual {v2}, Laawz;->O()V

    .line 504
    .line 505
    .line 506
    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 507
    .line 508
    check-cast v9, Lsib;

    .line 509
    .line 510
    iget v10, v9, Lsib;->b:I

    .line 511
    .line 512
    const/16 v20, 0x20

    .line 513
    .line 514
    or-int/lit8 v10, v10, 0x20

    .line 515
    .line 516
    iput v10, v9, Lsib;->b:I

    .line 517
    .line 518
    iput-wide v3, v9, Lsib;->e:J

    .line 519
    .line 520
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 521
    .line 522
    .line 523
    move-result-object v2

    .line 524
    check-cast v2, Lsib;

    .line 525
    .line 526
    invoke-interface {v1, v8, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    goto :goto_9

    .line 530
    :cond_10
    move-wide/from16 v22, v2

    .line 531
    .line 532
    :goto_8
    move-object v15, v4

    .line 533
    :goto_9
    move-object v4, v15

    .line 534
    move-wide/from16 v2, v22

    .line 535
    .line 536
    goto/16 :goto_3

    .line 537
    .line 538
    :cond_11
    move-object v15, v4

    .line 539
    sget-object v2, Lshf;->h:Lomh;

    .line 540
    .line 541
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 542
    .line 543
    .line 544
    move-result-object v2

    .line 545
    check-cast v2, Ljava/lang/Long;

    .line 546
    .line 547
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 548
    .line 549
    .line 550
    move-result-wide v3

    .line 551
    invoke-virtual {v5}, Laawz;->O()V

    .line 552
    .line 553
    .line 554
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 555
    .line 556
    check-cast v8, Lsic;

    .line 557
    .line 558
    sget-object v9, Laayr;->a:Laayr;

    .line 559
    .line 560
    iput-object v9, v8, Lsic;->i:Laaxu;

    .line 561
    .line 562
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 563
    .line 564
    .line 565
    move-result-object v1

    .line 566
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 567
    .line 568
    .line 569
    move-result-object v1

    .line 570
    :goto_a
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 571
    .line 572
    .line 573
    move-result v8

    .line 574
    if-eqz v8, :cond_14

    .line 575
    .line 576
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 577
    .line 578
    .line 579
    move-result-object v8

    .line 580
    check-cast v8, Ljava/util/Map$Entry;

    .line 581
    .line 582
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object v10

    .line 586
    check-cast v10, Ljava/lang/String;

    .line 587
    .line 588
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 589
    .line 590
    .line 591
    move-result-object v8

    .line 592
    check-cast v8, Lsib;

    .line 593
    .line 594
    iget-wide v13, v8, Lsib;->f:J

    .line 595
    .line 596
    cmp-long v11, v13, v3

    .line 597
    .line 598
    if-ltz v11, :cond_13

    .line 599
    .line 600
    invoke-interface {v7, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v10

    .line 604
    check-cast v10, Lsib;

    .line 605
    .line 606
    if-eqz v10, :cond_12

    .line 607
    .line 608
    invoke-virtual {v10}, Laaxe;->q()Laawz;

    .line 609
    .line 610
    .line 611
    move-result-object v11

    .line 612
    invoke-virtual {v11}, Laawz;->O()V

    .line 613
    .line 614
    .line 615
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 616
    .line 617
    check-cast v13, Lsib;

    .line 618
    .line 619
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    iget v14, v13, Lsib;->b:I

    .line 623
    .line 624
    or-int/lit8 v14, v14, 0x8

    .line 625
    .line 626
    iput v14, v13, Lsib;->b:I

    .line 627
    .line 628
    iput-object v6, v13, Lsib;->d:Ljava/lang/String;

    .line 629
    .line 630
    iget-wide v13, v10, Lsib;->f:J

    .line 631
    .line 632
    move-wide/from16 v16, v3

    .line 633
    .line 634
    iget-wide v3, v8, Lsib;->f:J

    .line 635
    .line 636
    invoke-static {v13, v14, v3, v4}, Ljava/lang/Math;->max(JJ)J

    .line 637
    .line 638
    .line 639
    move-result-wide v3

    .line 640
    invoke-virtual {v11}, Laawz;->O()V

    .line 641
    .line 642
    .line 643
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 644
    .line 645
    check-cast v13, Lsib;

    .line 646
    .line 647
    iget v14, v13, Lsib;->b:I

    .line 648
    .line 649
    const/16 v21, 0x40

    .line 650
    .line 651
    or-int/lit8 v14, v14, 0x40

    .line 652
    .line 653
    iput v14, v13, Lsib;->b:I

    .line 654
    .line 655
    iput-wide v3, v13, Lsib;->f:J

    .line 656
    .line 657
    iget-wide v3, v10, Lsib;->e:J

    .line 658
    .line 659
    iget-wide v13, v8, Lsib;->e:J

    .line 660
    .line 661
    invoke-static {v3, v4, v13, v14}, Ljava/lang/Math;->max(JJ)J

    .line 662
    .line 663
    .line 664
    move-result-wide v3

    .line 665
    invoke-virtual {v11}, Laawz;->O()V

    .line 666
    .line 667
    .line 668
    iget-object v8, v11, Laawz;->b:Laaxe;

    .line 669
    .line 670
    check-cast v8, Lsib;

    .line 671
    .line 672
    iget v10, v8, Lsib;->b:I

    .line 673
    .line 674
    const/16 v20, 0x20

    .line 675
    .line 676
    or-int/lit8 v10, v10, 0x20

    .line 677
    .line 678
    iput v10, v8, Lsib;->b:I

    .line 679
    .line 680
    iput-wide v3, v8, Lsib;->e:J

    .line 681
    .line 682
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 683
    .line 684
    .line 685
    move-result-object v3

    .line 686
    check-cast v3, Lsib;

    .line 687
    .line 688
    invoke-virtual {v5, v3}, Laawz;->aO(Lsib;)V

    .line 689
    .line 690
    .line 691
    goto :goto_b

    .line 692
    :cond_12
    move-wide/from16 v16, v3

    .line 693
    .line 694
    invoke-virtual {v5, v8}, Laawz;->aO(Lsib;)V

    .line 695
    .line 696
    .line 697
    goto :goto_b

    .line 698
    :cond_13
    move-wide/from16 v16, v3

    .line 699
    .line 700
    :goto_b
    move-wide/from16 v3, v16

    .line 701
    .line 702
    goto/16 :goto_a

    .line 703
    .line 704
    :cond_14
    new-instance v1, Ljava/util/ArrayList;

    .line 705
    .line 706
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 707
    .line 708
    .line 709
    new-instance v3, Ljava/util/HashSet;

    .line 710
    .line 711
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 712
    .line 713
    .line 714
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 715
    .line 716
    check-cast v4, Lsic;

    .line 717
    .line 718
    iget-object v4, v4, Lsic;->d:Laaxu;

    .line 719
    .line 720
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 721
    .line 722
    .line 723
    move-result-object v4

    .line 724
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 725
    .line 726
    .line 727
    move-result-object v4

    .line 728
    :goto_c
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 729
    .line 730
    .line 731
    move-result v7

    .line 732
    if-eqz v7, :cond_16

    .line 733
    .line 734
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    move-result-object v7

    .line 738
    check-cast v7, Lsib;

    .line 739
    .line 740
    iget-object v8, v7, Lsib;->d:Ljava/lang/String;

    .line 741
    .line 742
    invoke-virtual {v8, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 743
    .line 744
    .line 745
    move-result v8

    .line 746
    if-nez v8, :cond_15

    .line 747
    .line 748
    invoke-interface {v1, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 749
    .line 750
    .line 751
    iget-object v8, v7, Lsib;->c:Ljava/lang/String;

    .line 752
    .line 753
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 754
    .line 755
    .line 756
    move-result v8

    .line 757
    if-nez v8, :cond_15

    .line 758
    .line 759
    iget-object v7, v7, Lsib;->c:Ljava/lang/String;

    .line 760
    .line 761
    invoke-interface {v3, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 762
    .line 763
    .line 764
    :cond_15
    goto :goto_c

    .line 765
    :cond_16
    iget v0, v0, Lsha;->c:I

    .line 766
    .line 767
    if-lez v0, :cond_1a

    .line 768
    .line 769
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 770
    .line 771
    check-cast v4, Lsic;

    .line 772
    .line 773
    iget-object v4, v4, Lsic;->i:Laaxu;

    .line 774
    .line 775
    invoke-interface {v4}, Laaxu;->size()I

    .line 776
    .line 777
    .line 778
    move-result v4

    .line 779
    if-lez v4, :cond_1a

    .line 780
    .line 781
    new-instance v4, Ljava/util/ArrayList;

    .line 782
    .line 783
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 784
    .line 785
    .line 786
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 787
    .line 788
    check-cast v6, Lsic;

    .line 789
    .line 790
    iget-object v6, v6, Lsic;->i:Laaxu;

    .line 791
    .line 792
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 793
    .line 794
    .line 795
    move-result-object v6

    .line 796
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 797
    .line 798
    .line 799
    move-result-object v6

    .line 800
    :goto_d
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 801
    .line 802
    .line 803
    move-result v7

    .line 804
    if-eqz v7, :cond_18

    .line 805
    .line 806
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 807
    .line 808
    .line 809
    move-result-object v7

    .line 810
    check-cast v7, Lsib;

    .line 811
    .line 812
    iget-object v8, v7, Lsib;->c:Ljava/lang/String;

    .line 813
    .line 814
    sget-object v10, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 815
    .line 816
    invoke-virtual {v8, v10}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 817
    .line 818
    .line 819
    move-result-object v8

    .line 820
    array-length v8, v8

    .line 821
    if-lt v8, v12, :cond_17

    .line 822
    .line 823
    invoke-interface {v4, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 824
    .line 825
    .line 826
    :cond_17
    goto :goto_d

    .line 827
    :cond_18
    sget-object v6, Lshf;->d:Ljava/util/Comparator;

    .line 828
    .line 829
    invoke-static {v4, v6}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 830
    .line 831
    .line 832
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 833
    .line 834
    .line 835
    move-result v6

    .line 836
    const/4 v7, 0x0

    .line 837
    const/4 v8, 0x0

    .line 838
    :goto_e
    if-ge v8, v6, :cond_1a

    .line 839
    .line 840
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 841
    .line 842
    .line 843
    move-result-object v10

    .line 844
    check-cast v10, Lsib;

    .line 845
    .line 846
    if-ge v7, v0, :cond_1a

    .line 847
    .line 848
    iget-object v11, v10, Lsib;->c:Ljava/lang/String;

    .line 849
    .line 850
    invoke-interface {v3, v11}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 851
    .line 852
    .line 853
    move-result v11

    .line 854
    if-eqz v11, :cond_19

    .line 855
    .line 856
    invoke-interface {v1, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 857
    .line 858
    .line 859
    add-int/lit8 v7, v7, 0x1

    .line 860
    .line 861
    :cond_19
    add-int/lit8 v8, v8, 0x1

    .line 862
    .line 863
    goto :goto_e

    .line 864
    :cond_1a
    invoke-virtual {v5}, Laawz;->O()V

    .line 865
    .line 866
    .line 867
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 868
    .line 869
    check-cast v0, Lsic;

    .line 870
    .line 871
    iput-object v9, v0, Lsic;->d:Laaxu;

    .line 872
    .line 873
    invoke-virtual {v5, v1}, Laawz;->aN(Ljava/lang/Iterable;)V

    .line 874
    .line 875
    .line 876
    sget-object v0, Lshf;->a:Lxhg;

    .line 877
    .line 878
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 879
    .line 880
    .line 881
    move-result-object v0

    .line 882
    check-cast v0, Lxhd;

    .line 883
    .line 884
    const/16 v1, 0x24c

    .line 885
    .line 886
    const-string v3, "DeviceContextMuseStatsUpdater.java"

    .line 887
    .line 888
    const-string v4, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater"

    .line 889
    .line 890
    const-string v6, "applyEntitiesToMuseStats"

    .line 891
    .line 892
    invoke-interface {v0, v4, v6, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 893
    .line 894
    .line 895
    move-result-object v0

    .line 896
    check-cast v0, Lxhd;

    .line 897
    .line 898
    move-object v4, v15

    .line 899
    check-cast v4, Lxed;

    .line 900
    .line 901
    iget v1, v4, Lxed;->d:I

    .line 902
    .line 903
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 904
    .line 905
    .line 906
    move-result-object v1

    .line 907
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 908
    .line 909
    check-cast v3, Lsic;

    .line 910
    .line 911
    iget-object v3, v3, Lsic;->i:Laaxu;

    .line 912
    .line 913
    invoke-interface {v3}, Laaxu;->size()I

    .line 914
    .line 915
    .line 916
    move-result v3

    .line 917
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 918
    .line 919
    .line 920
    move-result-object v3

    .line 921
    const-string v4, "applyEntitiesToMuseStats: %d entities received -> %d dcontext words (minOccurrences=%d)"

    .line 922
    .line 923
    invoke-interface {v0, v4, v1, v3, v2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 924
    .line 925
    .line 926
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 927
    .line 928
    .line 929
    move-result-object v0

    .line 930
    move-object v1, v0

    .line 931
    check-cast v1, Lsic;

    .line 932
    .line 933
    :cond_1b
    return-object v1
.end method
