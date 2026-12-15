.class final Ladwb;
.super Ladvz;
.source "PG"


# instance fields
.field final synthetic c:Ladwf;

.field private d:J

.field private e:Z


# direct methods
.method public constructor <init>(Ladwf;Ladss;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladwb;->c:Ladwf;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Ladvz;-><init>(Ladwf;Ladss;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 p1, -0x1

    .line 7
    .line 8
    iput-wide p1, p0, Ladwb;->d:J

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    iput-boolean p1, p0, Ladwb;->e:Z

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final b(Ladzg;J)J
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Ladvz;->a:Z

    .line 4
    .line 5
    if-nez v1, :cond_17

    .line 6
    .line 7
    iget-boolean v1, v0, Ladwb;->e:Z

    .line 8
    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    move-wide/from16 p2, v2

    .line 14
    .line 15
    goto/16 :goto_8

    .line 16
    .line 17
    :cond_0
    iget-wide v4, v0, Ladwb;->d:J

    .line 18
    .line 19
    const-wide/16 v6, 0x0

    .line 20
    .line 21
    cmp-long v1, v4, v6

    .line 22
    .line 23
    if-eqz v1, :cond_2

    .line 24
    .line 25
    cmp-long v1, v4, v2

    .line 26
    .line 27
    if-nez v1, :cond_1

    .line 28
    .line 29
    move-wide v4, v2

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    move-wide/from16 p2, v2

    .line 32
    .line 33
    goto/16 :goto_7

    .line 34
    .line 35
    :cond_2
    :goto_0
    cmp-long v1, v4, v2

    .line 36
    .line 37
    const-wide v4, 0x7fffffffffffffffL

    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    if-eqz v1, :cond_3

    .line 43
    .line 44
    iget-object v1, v0, Ladwb;->c:Ladwf;

    .line 45
    .line 46
    iget-object v1, v1, Ladwf;->f:Ladug;

    .line 47
    .line 48
    iget-object v1, v1, Ladug;->b:Ladzi;

    .line 49
    .line 50
    check-cast v1, Laeai;

    .line 51
    .line 52
    invoke-virtual {v1, v4, v5}, Laeai;->r(J)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    :cond_3
    :try_start_0
    iget-object v1, v0, Ladwb;->c:Ladwf;

    .line 56
    .line 57
    iget-object v8, v1, Ladwf;->f:Ladug;

    .line 58
    .line 59
    iget-object v8, v8, Ladug;->b:Ladzi;

    .line 60
    .line 61
    move-object v9, v8

    .line 62
    check-cast v9, Laeai;

    .line 63
    .line 64
    const-wide/16 v10, 0x1

    .line 65
    .line 66
    invoke-virtual {v9, v10, v11}, Laeai;->A(J)V

    .line 67
    .line 68
    .line 69
    const/4 v10, 0x0

    .line 70
    :goto_1
    add-int/lit8 v11, v10, 0x1

    .line 71
    .line 72
    move-object v12, v8

    .line 73
    check-cast v12, Laeai;

    .line 74
    .line 75
    int-to-long v13, v11

    .line 76
    invoke-virtual {v12, v13, v14}, Laeai;->D(J)Z

    .line 77
    .line 78
    .line 79
    move-result v12
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 80
    const-string v13, "Expected leading [0-9a-fA-F] character but was 0x"

    .line 81
    .line 82
    const/16 v14, 0x46

    .line 83
    .line 84
    const/16 v15, 0x66

    .line 85
    .line 86
    move-wide/from16 p2, v2

    .line 87
    .line 88
    const/16 v2, 0x41

    .line 89
    .line 90
    const/16 v3, 0x39

    .line 91
    .line 92
    move-wide/from16 v16, v6

    .line 93
    .line 94
    const/16 v6, 0x61

    .line 95
    .line 96
    const/16 v7, 0x30

    .line 97
    .line 98
    if-eqz v12, :cond_8

    .line 99
    .line 100
    :try_start_1
    move-object v12, v8

    .line 101
    check-cast v12, Laeai;

    .line 102
    .line 103
    iget-object v12, v12, Laeai;->b:Ladzg;

    .line 104
    .line 105
    int-to-long v4, v10

    .line 106
    invoke-virtual {v12, v4, v5}, Ladzg;->c(J)B

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    if-lt v4, v7, :cond_4

    .line 111
    .line 112
    if-le v4, v3, :cond_6

    .line 113
    .line 114
    :cond_4
    if-lt v4, v6, :cond_5

    .line 115
    .line 116
    if-le v4, v15, :cond_6

    .line 117
    .line 118
    :cond_5
    if-lt v4, v2, :cond_7

    .line 119
    .line 120
    if-gt v4, v14, :cond_7

    .line 121
    .line 122
    :cond_6
    move-wide/from16 v2, p2

    .line 123
    .line 124
    move v10, v11

    .line 125
    move-wide/from16 v6, v16

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_7
    if-nez v10, :cond_8

    .line 129
    .line 130
    new-instance v0, Ljava/lang/NumberFormatException;

    .line 131
    .line 132
    const/16 v1, 0x10

    .line 133
    .line 134
    invoke-static {v4, v1}, Ljava/lang/Integer;->toString(II)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    const-string v2, "toString(...)"

    .line 139
    .line 140
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    invoke-virtual {v13, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    invoke-direct {v0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw v0

    .line 155
    :cond_8
    move-object v4, v8

    .line 156
    check-cast v4, Laeai;

    .line 157
    .line 158
    iget-object v4, v4, Laeai;->b:Ladzg;

    .line 159
    .line 160
    iget-wide v10, v4, Ladzg;->b:J

    .line 161
    .line 162
    cmp-long v5, v10, v16

    .line 163
    .line 164
    if-eqz v5, :cond_16

    .line 165
    .line 166
    move-wide/from16 v10, v16

    .line 167
    .line 168
    const/4 v5, 0x0

    .line 169
    const/4 v12, 0x0

    .line 170
    :goto_2
    iget-object v9, v4, Ladzg;->a:Laeaj;

    .line 171
    .line 172
    invoke-static {v9}, Lacyo;->c(Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    iget-object v14, v9, Laeaj;->a:[B

    .line 176
    .line 177
    iget v2, v9, Laeaj;->b:I

    .line 178
    .line 179
    iget v15, v9, Laeaj;->c:I

    .line 180
    .line 181
    :goto_3
    if-ge v2, v15, :cond_e

    .line 182
    .line 183
    aget-byte v6, v14, v2

    .line 184
    .line 185
    if-lt v6, v7, :cond_9

    .line 186
    .line 187
    if-gt v6, v3, :cond_9

    .line 188
    .line 189
    add-int/lit8 v20, v6, -0x30

    .line 190
    .line 191
    move/from16 v3, v20

    .line 192
    .line 193
    goto :goto_4

    .line 194
    :cond_9
    const/16 v3, 0x61

    .line 195
    .line 196
    if-lt v6, v3, :cond_a

    .line 197
    .line 198
    const/16 v3, 0x66

    .line 199
    .line 200
    if-gt v6, v3, :cond_a

    .line 201
    .line 202
    add-int/lit8 v19, v6, -0x57

    .line 203
    .line 204
    move/from16 v3, v19

    .line 205
    .line 206
    goto :goto_4

    .line 207
    :cond_a
    const/16 v3, 0x41

    .line 208
    .line 209
    if-lt v6, v3, :cond_c

    .line 210
    .line 211
    const/16 v3, 0x46

    .line 212
    .line 213
    if-gt v6, v3, :cond_c

    .line 214
    .line 215
    add-int/lit8 v18, v6, -0x37

    .line 216
    .line 217
    move/from16 v3, v18

    .line 218
    .line 219
    :goto_4
    const-wide/high16 v21, -0x1000000000000000L    # -3.105036184601418E231

    .line 220
    .line 221
    and-long v21, v10, v21

    .line 222
    .line 223
    cmp-long v18, v21, v16

    .line 224
    .line 225
    if-nez v18, :cond_b

    .line 226
    .line 227
    const/4 v6, 0x4

    .line 228
    shl-long/2addr v10, v6

    .line 229
    move-object/from16 v18, v8

    .line 230
    .line 231
    int-to-long v7, v3

    .line 232
    or-long/2addr v10, v7

    .line 233
    add-int/lit8 v5, v5, 0x1

    .line 234
    .line 235
    add-int/lit8 v2, v2, 0x1

    .line 236
    .line 237
    move-object/from16 v8, v18

    .line 238
    .line 239
    const/16 v3, 0x39

    .line 240
    .line 241
    const/16 v7, 0x30

    .line 242
    .line 243
    goto :goto_3

    .line 244
    :cond_b
    new-instance v0, Ladzg;

    .line 245
    .line 246
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 247
    .line 248
    .line 249
    invoke-virtual {v0, v10, v11}, Ladzg;->V(J)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v0, v6}, Ladzg;->N(I)V

    .line 253
    .line 254
    .line 255
    new-instance v1, Ljava/lang/NumberFormatException;

    .line 256
    .line 257
    invoke-virtual {v0}, Ladzg;->p()Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    const-string v2, "Number too large: "

    .line 262
    .line 263
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    invoke-direct {v1, v0}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 268
    .line 269
    .line 270
    throw v1

    .line 271
    :cond_c
    move-object/from16 v18, v8

    .line 272
    .line 273
    if-eqz v5, :cond_d

    .line 274
    .line 275
    const/4 v12, 0x1

    .line 276
    goto :goto_5

    .line 277
    :cond_d
    new-instance v0, Ljava/lang/NumberFormatException;

    .line 278
    .line 279
    invoke-static {v6}, Ladzx;->i(B)Ljava/lang/String;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    invoke-virtual {v13, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    invoke-direct {v0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    throw v0

    .line 291
    :cond_e
    move-object/from16 v18, v8

    .line 292
    .line 293
    :goto_5
    if-ne v2, v15, :cond_f

    .line 294
    .line 295
    invoke-virtual {v9}, Laeaj;->a()Laeaj;

    .line 296
    .line 297
    .line 298
    move-result-object v2

    .line 299
    iput-object v2, v4, Ladzg;->a:Laeaj;

    .line 300
    .line 301
    invoke-static {v9}, Laeak;->b(Laeaj;)V

    .line 302
    .line 303
    .line 304
    goto :goto_6

    .line 305
    :cond_f
    iput v2, v9, Laeaj;->b:I

    .line 306
    .line 307
    :goto_6
    if-nez v12, :cond_10

    .line 308
    .line 309
    iget-object v2, v4, Ladzg;->a:Laeaj;

    .line 310
    .line 311
    if-eqz v2, :cond_10

    .line 312
    .line 313
    move-object/from16 v8, v18

    .line 314
    .line 315
    const/16 v3, 0x39

    .line 316
    .line 317
    const/16 v7, 0x30

    .line 318
    .line 319
    goto/16 :goto_2

    .line 320
    .line 321
    :cond_10
    iget-wide v2, v4, Ladzg;->b:J

    .line 322
    .line 323
    int-to-long v5, v5

    .line 324
    sub-long/2addr v2, v5

    .line 325
    iput-wide v2, v4, Ladzg;->b:J

    .line 326
    .line 327
    iput-wide v10, v0, Ladwb;->d:J

    .line 328
    .line 329
    move-object/from16 v8, v18

    .line 330
    .line 331
    check-cast v8, Laeai;

    .line 332
    .line 333
    const-wide v2, 0x7fffffffffffffffL

    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    invoke-virtual {v8, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object v2

    .line 342
    invoke-static {v2}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    iget-wide v3, v0, Ladwb;->d:J

    .line 351
    .line 352
    cmp-long v3, v3, v16

    .line 353
    .line 354
    if-ltz v3, :cond_15

    .line 355
    .line 356
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 357
    .line 358
    .line 359
    move-result v3

    .line 360
    if-lez v3, :cond_11

    .line 361
    .line 362
    const-string v3, ";"

    .line 363
    .line 364
    const/4 v4, 0x0

    .line 365
    invoke-static {v2, v3, v4}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 366
    .line 367
    .line 368
    move-result v3
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0

    .line 369
    if-eqz v3, :cond_15

    .line 370
    .line 371
    :cond_11
    iget-wide v2, v0, Ladwb;->d:J

    .line 372
    .line 373
    cmp-long v2, v2, v16

    .line 374
    .line 375
    if-nez v2, :cond_12

    .line 376
    .line 377
    const/4 v4, 0x0

    .line 378
    iput-boolean v4, v0, Ladwb;->e:Z

    .line 379
    .line 380
    iget-object v1, v1, Ladwf;->e:Ladvy;

    .line 381
    .line 382
    invoke-virtual {v1}, Ladvy;->b()Ladsq;

    .line 383
    .line 384
    .line 385
    move-result-object v1

    .line 386
    invoke-virtual {v0, v1}, Ladvz;->c(Ladsq;)V

    .line 387
    .line 388
    .line 389
    :cond_12
    iget-boolean v1, v0, Ladwb;->e:Z

    .line 390
    .line 391
    if-eqz v1, :cond_14

    .line 392
    .line 393
    :goto_7
    const-wide/16 v1, 0x2000

    .line 394
    .line 395
    iget-wide v3, v0, Ladwb;->d:J

    .line 396
    .line 397
    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->min(JJ)J

    .line 398
    .line 399
    .line 400
    move-result-wide v1

    .line 401
    move-object/from16 v3, p1

    .line 402
    .line 403
    invoke-super {v0, v3, v1, v2}, Ladvz;->b(Ladzg;J)J

    .line 404
    .line 405
    .line 406
    move-result-wide v1

    .line 407
    cmp-long v3, v1, p2

    .line 408
    .line 409
    if-eqz v3, :cond_13

    .line 410
    .line 411
    iget-wide v3, v0, Ladwb;->d:J

    .line 412
    .line 413
    sub-long/2addr v3, v1

    .line 414
    iput-wide v3, v0, Ladwb;->d:J

    .line 415
    .line 416
    move-wide v2, v1

    .line 417
    goto :goto_9

    .line 418
    :cond_13
    iget-object v1, v0, Ladwb;->c:Ladwf;

    .line 419
    .line 420
    iget-object v1, v1, Ladwf;->c:Ladvr;

    .line 421
    .line 422
    invoke-interface {v1}, Ladvr;->g()V

    .line 423
    .line 424
    .line 425
    new-instance v1, Ljava/net/ProtocolException;

    .line 426
    .line 427
    const-string v2, "unexpected end of stream"

    .line 428
    .line 429
    invoke-direct {v1, v2}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 430
    .line 431
    .line 432
    sget-object v2, Ladwf;->a:Ladsq;

    .line 433
    .line 434
    invoke-virtual {v0, v2}, Ladvz;->c(Ladsq;)V

    .line 435
    .line 436
    .line 437
    throw v1

    .line 438
    :cond_14
    :goto_8
    move-wide/from16 v2, p2

    .line 439
    .line 440
    :goto_9
    return-wide v2

    .line 441
    :cond_15
    :try_start_2
    new-instance v1, Ljava/net/ProtocolException;

    .line 442
    .line 443
    iget-wide v3, v0, Ladwb;->d:J

    .line 444
    .line 445
    new-instance v0, Ljava/lang/StringBuilder;

    .line 446
    .line 447
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 448
    .line 449
    .line 450
    const-string v5, "expected chunk size and optional extensions but was \""

    .line 451
    .line 452
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 453
    .line 454
    .line 455
    invoke-virtual {v0, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 456
    .line 457
    .line 458
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 459
    .line 460
    .line 461
    const/16 v2, 0x22

    .line 462
    .line 463
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 464
    .line 465
    .line 466
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 467
    .line 468
    .line 469
    move-result-object v0

    .line 470
    invoke-direct {v1, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 471
    .line 472
    .line 473
    throw v1

    .line 474
    :cond_16
    new-instance v0, Ljava/io/EOFException;

    .line 475
    .line 476
    invoke-direct {v0}, Ljava/io/EOFException;-><init>()V

    .line 477
    .line 478
    .line 479
    throw v0
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_0

    .line 480
    :catch_0
    move-exception v0

    .line 481
    new-instance v1, Ljava/net/ProtocolException;

    .line 482
    .line 483
    invoke-virtual {v0}, Ljava/lang/NumberFormatException;->getMessage()Ljava/lang/String;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    invoke-direct {v1, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    throw v1

    .line 491
    :cond_17
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 492
    .line 493
    const-string v1, "closed"

    .line 494
    .line 495
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 496
    .line 497
    .line 498
    throw v0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladvz;->a:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Ladwb;->e:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    invoke-static {p0, v0}, Ladtq;->n(Laeao;Ljava/util/concurrent/TimeUnit;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Ladwb;->c:Ladwf;

    .line 18
    .line 19
    iget-object v0, v0, Ladwf;->c:Ladvr;

    .line 20
    .line 21
    invoke-interface {v0}, Ladvr;->g()V

    .line 22
    .line 23
    .line 24
    sget-object v0, Ladwf;->a:Ladsq;

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Ladvz;->c(Ladsq;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    invoke-virtual {p0}, Ladvz;->d()V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method
