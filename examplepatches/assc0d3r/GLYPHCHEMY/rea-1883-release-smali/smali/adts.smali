.class public final Ladts;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladst;


# virtual methods
.method public final a(Ladvu;)Ladtd;
    .locals 33

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    iget-object v1, v0, Ladvu;->g:Ladrx;

    .line 4
    .line 5
    const-string v2, "GET"

    .line 6
    .line 7
    const-string v3, "Content-Type"

    .line 8
    .line 9
    const-string v4, "request"

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    if-eqz v1, :cond_a

    .line 13
    .line 14
    iget-object v7, v0, Ladvu;->c:Ladsz;

    .line 15
    .line 16
    iget-object v8, v7, Ladsz;->e:Ladss;

    .line 17
    .line 18
    if-nez v7, :cond_0

    .line 19
    .line 20
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    iget-object v8, v7, Ladsz;->a:Ladss;

    .line 24
    .line 25
    invoke-static {v8}, Lzzj;->c(Ladss;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v8

    .line 29
    :try_start_0
    iget-object v9, v1, Ladrx;->a:Ladua;

    .line 30
    .line 31
    invoke-virtual {v9, v8}, Ladua;->b(Ljava/lang/String;)Ladtx;

    .line 32
    .line 33
    .line 34
    move-result-object v8
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 35
    if-eqz v8, :cond_a

    .line 36
    .line 37
    :try_start_1
    new-instance v9, Ladru;

    .line 38
    .line 39
    invoke-virtual {v8, v5}, Ladtx;->a(I)Laeao;

    .line 40
    .line 41
    .line 42
    move-result-object v10

    .line 43
    invoke-direct {v9, v10}, Ladru;-><init>(Laeao;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 44
    .line 45
    .line 46
    iget-object v10, v9, Ladru;->g:Ladsq;

    .line 47
    .line 48
    iget-object v11, v9, Ladru;->a:Ladss;

    .line 49
    .line 50
    iget-object v12, v9, Ladru;->b:Ladsq;

    .line 51
    .line 52
    iget-object v13, v9, Ladru;->c:Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {v10, v3}, Ladsq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v14

    .line 58
    const-string v15, "Content-Length"

    .line 59
    .line 60
    invoke-virtual {v10, v15}, Ladsq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v15

    .line 64
    new-instance v5, Ladsz;

    .line 65
    .line 66
    if-nez v12, :cond_1

    .line 67
    .line 68
    const-string v16, "headers"

    .line 69
    .line 70
    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    if-nez v13, :cond_2

    .line 74
    .line 75
    const-string v16, "method"

    .line 76
    .line 77
    invoke-static/range {v16 .. v16}, Lacyo;->i(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    :cond_2
    new-instance v6, Ladsy;

    .line 81
    .line 82
    invoke-direct {v6}, Ladsy;-><init>()V

    .line 83
    .line 84
    .line 85
    iput-object v11, v6, Ladsy;->a:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-virtual {v6, v12}, Ladsy;->c(Ladsq;)V

    .line 88
    .line 89
    .line 90
    move-object/from16 v17, v4

    .line 91
    .line 92
    const-string v4, "\u0000"

    .line 93
    .line 94
    invoke-static {v13, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    move-object/from16 v18, v3

    .line 99
    .line 100
    const/4 v3, 0x1

    .line 101
    if-eq v3, v4, :cond_3

    .line 102
    .line 103
    move-object v3, v13

    .line 104
    goto :goto_0

    .line 105
    :cond_3
    move-object v3, v2

    .line 106
    :goto_0
    const/4 v4, 0x0

    .line 107
    invoke-virtual {v6, v3, v4}, Ladsy;->d(Ljava/lang/String;Ladtb;)V

    .line 108
    .line 109
    .line 110
    invoke-direct {v5, v6}, Ladsz;-><init>(Ladsy;)V

    .line 111
    .line 112
    .line 113
    new-instance v3, Ladtc;

    .line 114
    .line 115
    invoke-direct {v3}, Ladtc;-><init>()V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v3, v5}, Ladtc;->g(Ladsz;)V

    .line 119
    .line 120
    .line 121
    iget-object v4, v9, Ladru;->d:Ladsx;

    .line 122
    .line 123
    iput-object v4, v3, Ladtc;->a:Ladsx;

    .line 124
    .line 125
    iget v4, v9, Ladru;->e:I

    .line 126
    .line 127
    iput v4, v3, Ladtc;->b:I

    .line 128
    .line 129
    iget-object v4, v9, Ladru;->f:Ljava/lang/String;

    .line 130
    .line 131
    invoke-virtual {v3, v4}, Ladtc;->e(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v3, v10}, Ladtc;->d(Ladsq;)V

    .line 135
    .line 136
    .line 137
    new-instance v4, Ladrt;

    .line 138
    .line 139
    invoke-direct {v4, v8, v14, v15}, Ladrt;-><init>(Ladtx;Ljava/lang/String;Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    iput-object v4, v3, Ladtc;->d:Ladtf;

    .line 143
    .line 144
    iget-object v4, v9, Ladru;->h:Ladsp;

    .line 145
    .line 146
    iput-object v4, v3, Ladtc;->c:Ladsp;

    .line 147
    .line 148
    iget-wide v4, v9, Ladru;->i:J

    .line 149
    .line 150
    iput-wide v4, v3, Ladtc;->g:J

    .line 151
    .line 152
    iget-wide v4, v9, Ladru;->j:J

    .line 153
    .line 154
    iput-wide v4, v3, Ladtc;->h:J

    .line 155
    .line 156
    invoke-virtual {v3}, Ladtc;->a()Ladtd;

    .line 157
    .line 158
    .line 159
    move-result-object v3

    .line 160
    if-nez v7, :cond_4

    .line 161
    .line 162
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    :cond_4
    iget-object v4, v7, Ladsz;->a:Ladss;

    .line 166
    .line 167
    invoke-static {v11, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 168
    .line 169
    .line 170
    move-result v4

    .line 171
    if-eqz v4, :cond_9

    .line 172
    .line 173
    iget-object v4, v7, Ladsz;->b:Ljava/lang/String;

    .line 174
    .line 175
    invoke-static {v13, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 176
    .line 177
    .line 178
    move-result v4

    .line 179
    if-eqz v4, :cond_9

    .line 180
    .line 181
    if-nez v12, :cond_5

    .line 182
    .line 183
    const-string v4, "cachedRequest"

    .line 184
    .line 185
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    :cond_5
    if-nez v7, :cond_6

    .line 189
    .line 190
    const-string v4, "newRequest"

    .line 191
    .line 192
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    :cond_6
    iget-object v4, v3, Ladtd;->f:Ladsq;

    .line 196
    .line 197
    invoke-static {v4}, Lzzj;->e(Ladsq;)Ljava/util/Set;

    .line 198
    .line 199
    .line 200
    move-result-object v4

    .line 201
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 202
    .line 203
    .line 204
    move-result v5

    .line 205
    if-nez v5, :cond_8

    .line 206
    .line 207
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 208
    .line 209
    .line 210
    move-result-object v4

    .line 211
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 212
    .line 213
    .line 214
    move-result v5

    .line 215
    if-eqz v5, :cond_8

    .line 216
    .line 217
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    check-cast v5, Ljava/lang/String;

    .line 222
    .line 223
    invoke-virtual {v12, v5}, Ladsq;->c(Ljava/lang/String;)Ljava/util/List;

    .line 224
    .line 225
    .line 226
    move-result-object v6

    .line 227
    if-nez v5, :cond_7

    .line 228
    .line 229
    const-string v8, "name"

    .line 230
    .line 231
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    :cond_7
    iget-object v8, v7, Ladsz;->c:Ladsq;

    .line 235
    .line 236
    invoke-virtual {v8, v5}, Ladsq;->c(Ljava/lang/String;)Ljava/util/List;

    .line 237
    .line 238
    .line 239
    move-result-object v5

    .line 240
    invoke-static {v6, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result v5

    .line 244
    if-eqz v5, :cond_9

    .line 245
    .line 246
    goto :goto_1

    .line 247
    :cond_8
    move-object v4, v3

    .line 248
    goto :goto_3

    .line 249
    :cond_9
    iget-object v3, v3, Ladtd;->g:Ladtf;

    .line 250
    .line 251
    invoke-static {v3}, Ladto;->j(Ljava/io/Closeable;)V

    .line 252
    .line 253
    .line 254
    goto :goto_2

    .line 255
    :catch_0
    move-object/from16 v18, v3

    .line 256
    .line 257
    move-object/from16 v17, v4

    .line 258
    .line 259
    sget v3, Ladto;->a:I

    .line 260
    .line 261
    :try_start_2
    invoke-interface {v8}, Ljava/io/Closeable;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_3

    .line 262
    .line 263
    .line 264
    goto :goto_2

    .line 265
    :catch_1
    move-exception v0

    .line 266
    throw v0

    .line 267
    :catch_2
    :cond_a
    move-object/from16 v18, v3

    .line 268
    .line 269
    move-object/from16 v17, v4

    .line 270
    .line 271
    :catch_3
    :goto_2
    const/4 v4, 0x0

    .line 272
    :goto_3
    iget-object v3, v0, Ladvu;->c:Ladsz;

    .line 273
    .line 274
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 275
    .line 276
    .line 277
    move-result-wide v5

    .line 278
    if-nez v3, :cond_b

    .line 279
    .line 280
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    :cond_b
    if-eqz v4, :cond_11

    .line 284
    .line 285
    iget-object v10, v4, Ladtd;->f:Ladsq;

    .line 286
    .line 287
    invoke-virtual {v10}, Ladsq;->a()I

    .line 288
    .line 289
    .line 290
    move-result v11

    .line 291
    move-wide/from16 v22, v5

    .line 292
    .line 293
    const/4 v8, 0x0

    .line 294
    const/4 v9, -0x1

    .line 295
    const/4 v12, 0x0

    .line 296
    const/4 v13, 0x0

    .line 297
    const/4 v14, 0x0

    .line 298
    const/4 v15, 0x0

    .line 299
    const/16 v17, 0x0

    .line 300
    .line 301
    const/16 v19, 0x0

    .line 302
    .line 303
    :goto_4
    iget-wide v5, v4, Ladtd;->m:J

    .line 304
    .line 305
    move-wide/from16 v24, v5

    .line 306
    .line 307
    iget-wide v5, v4, Ladtd;->l:J

    .line 308
    .line 309
    if-ge v8, v11, :cond_12

    .line 310
    .line 311
    invoke-static {v10, v8}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v5

    .line 315
    invoke-static {v10, v8}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object v6

    .line 319
    const-string v7, "Date"

    .line 320
    .line 321
    invoke-virtual {v5, v7}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 322
    .line 323
    .line 324
    move-result v7

    .line 325
    if-eqz v7, :cond_c

    .line 326
    .line 327
    invoke-static {v6}, Ladvq;->a(Ljava/lang/String;)Ljava/util/Date;

    .line 328
    .line 329
    .line 330
    move-result-object v12

    .line 331
    move-object/from16 v19, v6

    .line 332
    .line 333
    goto :goto_5

    .line 334
    :cond_c
    const-string v7, "Expires"

    .line 335
    .line 336
    invoke-virtual {v5, v7}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 337
    .line 338
    .line 339
    move-result v7

    .line 340
    if-eqz v7, :cond_d

    .line 341
    .line 342
    invoke-static {v6}, Ladvq;->a(Ljava/lang/String;)Ljava/util/Date;

    .line 343
    .line 344
    .line 345
    move-result-object v13

    .line 346
    goto :goto_5

    .line 347
    :cond_d
    const-string v7, "Last-Modified"

    .line 348
    .line 349
    invoke-virtual {v5, v7}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 350
    .line 351
    .line 352
    move-result v7

    .line 353
    if-eqz v7, :cond_e

    .line 354
    .line 355
    invoke-static {v6}, Ladvq;->a(Ljava/lang/String;)Ljava/util/Date;

    .line 356
    .line 357
    .line 358
    move-result-object v14

    .line 359
    move-object/from16 v17, v6

    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_e
    const-string v7, "ETag"

    .line 363
    .line 364
    invoke-virtual {v5, v7}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 365
    .line 366
    .line 367
    move-result v7

    .line 368
    if-eqz v7, :cond_f

    .line 369
    .line 370
    move-object v15, v6

    .line 371
    goto :goto_5

    .line 372
    :cond_f
    const-string v7, "Age"

    .line 373
    .line 374
    invoke-virtual {v5, v7}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 375
    .line 376
    .line 377
    move-result v5

    .line 378
    if-eqz v5, :cond_10

    .line 379
    .line 380
    const/4 v5, -0x1

    .line 381
    invoke-static {v6, v5}, Ladto;->h(Ljava/lang/String;I)I

    .line 382
    .line 383
    .line 384
    move-result v9

    .line 385
    :cond_10
    :goto_5
    add-int/lit8 v8, v8, 0x1

    .line 386
    .line 387
    goto :goto_4

    .line 388
    :cond_11
    move-wide/from16 v22, v5

    .line 389
    .line 390
    const-wide/16 v5, 0x0

    .line 391
    .line 392
    const/4 v9, -0x1

    .line 393
    const/4 v12, 0x0

    .line 394
    const/4 v13, 0x0

    .line 395
    const/4 v14, 0x0

    .line 396
    const/4 v15, 0x0

    .line 397
    const/16 v17, 0x0

    .line 398
    .line 399
    const/16 v19, 0x0

    .line 400
    .line 401
    const-wide/16 v24, 0x0

    .line 402
    .line 403
    :cond_12
    if-nez v4, :cond_13

    .line 404
    .line 405
    new-instance v5, Lzwy;

    .line 406
    .line 407
    const/4 v7, 0x0

    .line 408
    invoke-direct {v5, v3, v7}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 409
    .line 410
    .line 411
    goto/16 :goto_f

    .line 412
    .line 413
    :cond_13
    const/4 v7, 0x0

    .line 414
    invoke-virtual {v3}, Ladsz;->c()Z

    .line 415
    .line 416
    .line 417
    move-result v8

    .line 418
    if-eqz v8, :cond_14

    .line 419
    .line 420
    iget-object v8, v4, Ladtd;->e:Ladsp;

    .line 421
    .line 422
    if-nez v8, :cond_14

    .line 423
    .line 424
    new-instance v5, Lzwy;

    .line 425
    .line 426
    invoke-direct {v5, v3, v7}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 427
    .line 428
    .line 429
    goto/16 :goto_f

    .line 430
    .line 431
    :cond_14
    invoke-static {v4, v3}, Ladcl;->z(Ladtd;Ladsz;)Z

    .line 432
    .line 433
    .line 434
    move-result v8

    .line 435
    if-nez v8, :cond_15

    .line 436
    .line 437
    new-instance v5, Lzwy;

    .line 438
    .line 439
    invoke-direct {v5, v3, v7}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 440
    .line 441
    .line 442
    goto/16 :goto_f

    .line 443
    .line 444
    :cond_15
    invoke-virtual {v3}, Ladsz;->b()Ladry;

    .line 445
    .line 446
    .line 447
    move-result-object v7

    .line 448
    iget-boolean v8, v7, Ladry;->a:Z

    .line 449
    .line 450
    if-nez v8, :cond_2a

    .line 451
    .line 452
    const-string v8, "If-Modified-Since"

    .line 453
    .line 454
    invoke-virtual {v3, v8}, Ladsz;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 455
    .line 456
    .line 457
    move-result-object v10

    .line 458
    if-nez v10, :cond_2a

    .line 459
    .line 460
    const-string v10, "If-None-Match"

    .line 461
    .line 462
    invoke-virtual {v3, v10}, Ladsz;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 463
    .line 464
    .line 465
    move-result-object v11

    .line 466
    if-nez v11, :cond_2a

    .line 467
    .line 468
    invoke-virtual {v4}, Ladtd;->a()Ladry;

    .line 469
    .line 470
    .line 471
    move-result-object v11

    .line 472
    if-eqz v12, :cond_16

    .line 473
    .line 474
    invoke-virtual {v12}, Ljava/util/Date;->getTime()J

    .line 475
    .line 476
    .line 477
    move-result-wide v26

    .line 478
    move-wide/from16 v28, v5

    .line 479
    .line 480
    sub-long v5, v24, v26

    .line 481
    .line 482
    move-object/from16 v26, v12

    .line 483
    .line 484
    move-object/from16 v27, v13

    .line 485
    .line 486
    const-wide/16 v12, 0x0

    .line 487
    .line 488
    invoke-static {v12, v13, v5, v6}, Ljava/lang/Math;->max(JJ)J

    .line 489
    .line 490
    .line 491
    move-result-wide v20

    .line 492
    move-wide/from16 v5, v20

    .line 493
    .line 494
    goto :goto_6

    .line 495
    :cond_16
    move-wide/from16 v28, v5

    .line 496
    .line 497
    move-object/from16 v26, v12

    .line 498
    .line 499
    move-object/from16 v27, v13

    .line 500
    .line 501
    const-wide/16 v12, 0x0

    .line 502
    .line 503
    move-wide v5, v12

    .line 504
    :goto_6
    const/4 v12, -0x1

    .line 505
    if-eq v9, v12, :cond_17

    .line 506
    .line 507
    int-to-long v12, v9

    .line 508
    sget-object v9, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 509
    .line 510
    invoke-virtual {v9, v12, v13}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 511
    .line 512
    .line 513
    move-result-wide v12

    .line 514
    invoke-static {v5, v6, v12, v13}, Ljava/lang/Math;->max(JJ)J

    .line 515
    .line 516
    .line 517
    move-result-wide v5

    .line 518
    :cond_17
    sub-long v12, v24, v28

    .line 519
    .line 520
    move-wide/from16 v30, v5

    .line 521
    .line 522
    const-wide/16 v5, 0x0

    .line 523
    .line 524
    invoke-static {v5, v6, v12, v13}, Ljava/lang/Math;->max(JJ)J

    .line 525
    .line 526
    .line 527
    move-result-wide v12

    .line 528
    move-object/from16 v32, v8

    .line 529
    .line 530
    sub-long v8, v22, v24

    .line 531
    .line 532
    invoke-static {v5, v6, v8, v9}, Ljava/lang/Math;->max(JJ)J

    .line 533
    .line 534
    .line 535
    move-result-wide v8

    .line 536
    add-long v5, v30, v12

    .line 537
    .line 538
    add-long/2addr v5, v8

    .line 539
    invoke-virtual {v4}, Ladtd;->a()Ladry;

    .line 540
    .line 541
    .line 542
    move-result-object v8

    .line 543
    iget v8, v8, Ladry;->c:I

    .line 544
    .line 545
    const/4 v12, -0x1

    .line 546
    if-eq v8, v12, :cond_18

    .line 547
    .line 548
    int-to-long v8, v8

    .line 549
    sget-object v12, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 550
    .line 551
    invoke-virtual {v12, v8, v9}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 552
    .line 553
    .line 554
    move-result-wide v8

    .line 555
    move-wide v12, v8

    .line 556
    goto :goto_7

    .line 557
    :cond_18
    if-eqz v27, :cond_1b

    .line 558
    .line 559
    if-eqz v26, :cond_19

    .line 560
    .line 561
    invoke-virtual/range {v26 .. v26}, Ljava/util/Date;->getTime()J

    .line 562
    .line 563
    .line 564
    move-result-wide v24

    .line 565
    :cond_19
    invoke-virtual/range {v27 .. v27}, Ljava/util/Date;->getTime()J

    .line 566
    .line 567
    .line 568
    move-result-wide v8

    .line 569
    sub-long v12, v8, v24

    .line 570
    .line 571
    const-wide/16 v20, 0x0

    .line 572
    .line 573
    cmp-long v8, v12, v20

    .line 574
    .line 575
    if-gtz v8, :cond_1a

    .line 576
    .line 577
    const-wide/16 v12, 0x0

    .line 578
    .line 579
    :cond_1a
    :goto_7
    const-wide/16 v20, 0x0

    .line 580
    .line 581
    goto :goto_a

    .line 582
    :cond_1b
    if-eqz v14, :cond_1e

    .line 583
    .line 584
    iget-object v8, v4, Ladtd;->a:Ladsz;

    .line 585
    .line 586
    iget-object v8, v8, Ladsz;->a:Ladss;

    .line 587
    .line 588
    iget-object v8, v8, Ladss;->d:Ljava/util/List;

    .line 589
    .line 590
    if-nez v8, :cond_1c

    .line 591
    .line 592
    const/4 v8, 0x0

    .line 593
    goto :goto_8

    .line 594
    :cond_1c
    new-instance v9, Ljava/lang/StringBuilder;

    .line 595
    .line 596
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 597
    .line 598
    .line 599
    invoke-static {v8, v9}, Laeib;->i(Ljava/util/List;Ljava/lang/StringBuilder;)V

    .line 600
    .line 601
    .line 602
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 603
    .line 604
    .line 605
    move-result-object v8

    .line 606
    :goto_8
    if-nez v8, :cond_1e

    .line 607
    .line 608
    if-eqz v26, :cond_1d

    .line 609
    .line 610
    invoke-virtual/range {v26 .. v26}, Ljava/util/Date;->getTime()J

    .line 611
    .line 612
    .line 613
    move-result-wide v8

    .line 614
    goto :goto_9

    .line 615
    :cond_1d
    move-wide/from16 v8, v28

    .line 616
    .line 617
    :goto_9
    invoke-virtual {v14}, Ljava/util/Date;->getTime()J

    .line 618
    .line 619
    .line 620
    move-result-wide v12

    .line 621
    sub-long/2addr v8, v12

    .line 622
    const-wide/16 v20, 0x0

    .line 623
    .line 624
    cmp-long v12, v8, v20

    .line 625
    .line 626
    if-lez v12, :cond_1f

    .line 627
    .line 628
    const-wide/16 v12, 0xa

    .line 629
    .line 630
    div-long v12, v8, v12

    .line 631
    .line 632
    goto :goto_a

    .line 633
    :cond_1e
    const-wide/16 v20, 0x0

    .line 634
    .line 635
    :cond_1f
    move-wide/from16 v12, v20

    .line 636
    .line 637
    :goto_a
    iget v8, v7, Ladry;->c:I

    .line 638
    .line 639
    const/4 v9, -0x1

    .line 640
    move-object/from16 v22, v10

    .line 641
    .line 642
    if-eq v8, v9, :cond_20

    .line 643
    .line 644
    int-to-long v9, v8

    .line 645
    sget-object v8, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 646
    .line 647
    invoke-virtual {v8, v9, v10}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 648
    .line 649
    .line 650
    move-result-wide v8

    .line 651
    invoke-static {v12, v13, v8, v9}, Ljava/lang/Math;->min(JJ)J

    .line 652
    .line 653
    .line 654
    move-result-wide v12

    .line 655
    :cond_20
    iget v8, v7, Ladry;->i:I

    .line 656
    .line 657
    const/4 v9, -0x1

    .line 658
    if-eq v8, v9, :cond_21

    .line 659
    .line 660
    int-to-long v9, v8

    .line 661
    sget-object v8, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 662
    .line 663
    invoke-virtual {v8, v9, v10}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 664
    .line 665
    .line 666
    move-result-wide v8

    .line 667
    goto :goto_b

    .line 668
    :cond_21
    move-wide/from16 v8, v20

    .line 669
    .line 670
    :goto_b
    iget-boolean v10, v11, Ladry;->g:Z

    .line 671
    .line 672
    if-nez v10, :cond_22

    .line 673
    .line 674
    iget v7, v7, Ladry;->h:I

    .line 675
    .line 676
    const/4 v10, -0x1

    .line 677
    if-eq v7, v10, :cond_22

    .line 678
    .line 679
    move-wide/from16 v23, v5

    .line 680
    .line 681
    int-to-long v5, v7

    .line 682
    sget-object v7, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 683
    .line 684
    invoke-virtual {v7, v5, v6}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 685
    .line 686
    .line 687
    move-result-wide v5

    .line 688
    move-wide/from16 v20, v5

    .line 689
    .line 690
    goto :goto_c

    .line 691
    :cond_22
    move-wide/from16 v23, v5

    .line 692
    .line 693
    :goto_c
    iget-boolean v5, v11, Ladry;->a:Z

    .line 694
    .line 695
    if-nez v5, :cond_25

    .line 696
    .line 697
    add-long v5, v23, v8

    .line 698
    .line 699
    add-long v20, v12, v20

    .line 700
    .line 701
    cmp-long v7, v5, v20

    .line 702
    .line 703
    if-gez v7, :cond_25

    .line 704
    .line 705
    new-instance v7, Ladtc;

    .line 706
    .line 707
    invoke-direct {v7, v4}, Ladtc;-><init>(Ladtd;)V

    .line 708
    .line 709
    .line 710
    cmp-long v5, v5, v12

    .line 711
    .line 712
    if-ltz v5, :cond_23

    .line 713
    .line 714
    const-string v5, "110 HttpURLConnection \"Response is stale\""

    .line 715
    .line 716
    invoke-virtual {v7, v5}, Ladtc;->b(Ljava/lang/String;)V

    .line 717
    .line 718
    .line 719
    :cond_23
    const-wide/32 v5, 0x5265c00

    .line 720
    .line 721
    .line 722
    cmp-long v5, v23, v5

    .line 723
    .line 724
    if-lez v5, :cond_24

    .line 725
    .line 726
    invoke-virtual {v4}, Ladtd;->a()Ladry;

    .line 727
    .line 728
    .line 729
    move-result-object v5

    .line 730
    iget v5, v5, Ladry;->c:I

    .line 731
    .line 732
    const/4 v9, -0x1

    .line 733
    if-ne v5, v9, :cond_24

    .line 734
    .line 735
    if-nez v27, :cond_24

    .line 736
    .line 737
    const-string v5, "113 HttpURLConnection \"Heuristic expiration\""

    .line 738
    .line 739
    invoke-virtual {v7, v5}, Ladtc;->b(Ljava/lang/String;)V

    .line 740
    .line 741
    .line 742
    :cond_24
    new-instance v5, Lzwy;

    .line 743
    .line 744
    invoke-virtual {v7}, Ladtc;->a()Ladtd;

    .line 745
    .line 746
    .line 747
    move-result-object v6

    .line 748
    const/4 v7, 0x0

    .line 749
    invoke-direct {v5, v7, v6}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 750
    .line 751
    .line 752
    goto :goto_f

    .line 753
    :cond_25
    if-eqz v15, :cond_26

    .line 754
    .line 755
    move-object/from16 v8, v22

    .line 756
    .line 757
    goto :goto_e

    .line 758
    :cond_26
    if-eqz v14, :cond_27

    .line 759
    .line 760
    move-object/from16 v15, v17

    .line 761
    .line 762
    goto :goto_d

    .line 763
    :cond_27
    if-eqz v26, :cond_29

    .line 764
    .line 765
    move-object/from16 v15, v19

    .line 766
    .line 767
    :goto_d
    move-object/from16 v8, v32

    .line 768
    .line 769
    :goto_e
    iget-object v5, v3, Ladsz;->c:Ladsq;

    .line 770
    .line 771
    new-instance v6, Lzxb;

    .line 772
    .line 773
    const/4 v7, 0x0

    .line 774
    invoke-direct {v6, v7, v7}, Lzxb;-><init>([B[B)V

    .line 775
    .line 776
    .line 777
    iget-object v7, v6, Lzxb;->a:Ljava/lang/Object;

    .line 778
    .line 779
    iget-object v5, v5, Ladsq;->b:[Ljava/lang/String;

    .line 780
    .line 781
    invoke-static {v7, v5}, Lzws;->aD(Ljava/util/Collection;[Ljava/lang/Object;)V

    .line 782
    .line 783
    .line 784
    if-nez v15, :cond_28

    .line 785
    .line 786
    invoke-static {}, Lacyo;->g()V

    .line 787
    .line 788
    .line 789
    :cond_28
    invoke-virtual {v6, v8, v15}, Lzxb;->J(Ljava/lang/String;Ljava/lang/String;)V

    .line 790
    .line 791
    .line 792
    new-instance v5, Ladsy;

    .line 793
    .line 794
    invoke-direct {v5, v3}, Ladsy;-><init>(Ladsz;)V

    .line 795
    .line 796
    .line 797
    invoke-static {v6}, Ladcl;->I(Lzxb;)Ladsq;

    .line 798
    .line 799
    .line 800
    move-result-object v6

    .line 801
    invoke-virtual {v5, v6}, Ladsy;->c(Ladsq;)V

    .line 802
    .line 803
    .line 804
    new-instance v6, Ladsz;

    .line 805
    .line 806
    invoke-direct {v6, v5}, Ladsz;-><init>(Ladsy;)V

    .line 807
    .line 808
    .line 809
    new-instance v5, Lzwy;

    .line 810
    .line 811
    invoke-direct {v5, v6, v4}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 812
    .line 813
    .line 814
    const/4 v7, 0x0

    .line 815
    goto :goto_f

    .line 816
    :cond_29
    new-instance v5, Lzwy;

    .line 817
    .line 818
    const/4 v7, 0x0

    .line 819
    invoke-direct {v5, v3, v7}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 820
    .line 821
    .line 822
    goto :goto_f

    .line 823
    :cond_2a
    const/4 v7, 0x0

    .line 824
    new-instance v5, Lzwy;

    .line 825
    .line 826
    invoke-direct {v5, v3, v7}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 827
    .line 828
    .line 829
    :goto_f
    iget-object v6, v5, Lzwy;->b:Ljava/lang/Object;

    .line 830
    .line 831
    if-eqz v6, :cond_2b

    .line 832
    .line 833
    invoke-virtual {v3}, Ladsz;->b()Ladry;

    .line 834
    .line 835
    .line 836
    move-result-object v3

    .line 837
    iget-boolean v3, v3, Ladry;->j:Z

    .line 838
    .line 839
    if-eqz v3, :cond_2b

    .line 840
    .line 841
    new-instance v5, Lzwy;

    .line 842
    .line 843
    invoke-direct {v5, v7, v7}, Lzwy;-><init>(Ladsz;Ladtd;)V

    .line 844
    .line 845
    .line 846
    :cond_2b
    if-eqz v1, :cond_2c

    .line 847
    .line 848
    invoke-virtual {v1, v5}, Ladrx;->d(Lzwy;)V

    .line 849
    .line 850
    .line 851
    :cond_2c
    iget-object v3, v5, Lzwy;->a:Ljava/lang/Object;

    .line 852
    .line 853
    if-eqz v4, :cond_2d

    .line 854
    .line 855
    if-nez v3, :cond_2d

    .line 856
    .line 857
    iget-object v6, v4, Ladtd;->g:Ladtf;

    .line 858
    .line 859
    invoke-static {v6}, Ladto;->j(Ljava/io/Closeable;)V

    .line 860
    .line 861
    .line 862
    :cond_2d
    iget-object v5, v5, Lzwy;->b:Ljava/lang/Object;

    .line 863
    .line 864
    if-nez v5, :cond_30

    .line 865
    .line 866
    if-eqz v3, :cond_2f

    .line 867
    .line 868
    if-nez v3, :cond_2e

    .line 869
    .line 870
    invoke-static {}, Lacyo;->g()V

    .line 871
    .line 872
    .line 873
    :cond_2e
    new-instance v1, Ladtc;

    .line 874
    .line 875
    check-cast v3, Ladtd;

    .line 876
    .line 877
    invoke-direct {v1, v3}, Ladtc;-><init>(Ladtd;)V

    .line 878
    .line 879
    .line 880
    invoke-static {v3}, Laeib;->d(Ladtd;)Ladtd;

    .line 881
    .line 882
    .line 883
    move-result-object v2

    .line 884
    invoke-virtual {v1, v2}, Ladtc;->c(Ladtd;)V

    .line 885
    .line 886
    .line 887
    invoke-virtual {v1}, Ladtc;->a()Ladtd;

    .line 888
    .line 889
    .line 890
    move-result-object v1

    .line 891
    invoke-virtual {v0}, Ladvu;->d()V

    .line 892
    .line 893
    .line 894
    return-object v1

    .line 895
    :cond_2f
    new-instance v1, Ladtc;

    .line 896
    .line 897
    invoke-direct {v1}, Ladtc;-><init>()V

    .line 898
    .line 899
    .line 900
    iget-object v2, v0, Ladvu;->c:Ladsz;

    .line 901
    .line 902
    invoke-virtual {v1, v2}, Ladtc;->g(Ladsz;)V

    .line 903
    .line 904
    .line 905
    sget-object v2, Ladsx;->b:Ladsx;

    .line 906
    .line 907
    iput-object v2, v1, Ladtc;->a:Ladsx;

    .line 908
    .line 909
    const/16 v2, 0x1f8

    .line 910
    .line 911
    iput v2, v1, Ladtc;->b:I

    .line 912
    .line 913
    const-string v2, "Unsatisfiable Request (only-if-cached)"

    .line 914
    .line 915
    invoke-virtual {v1, v2}, Ladtc;->e(Ljava/lang/String;)V

    .line 916
    .line 917
    .line 918
    const-wide/16 v2, -0x1

    .line 919
    .line 920
    iput-wide v2, v1, Ladtc;->g:J

    .line 921
    .line 922
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 923
    .line 924
    .line 925
    move-result-wide v2

    .line 926
    iput-wide v2, v1, Ladtc;->h:J

    .line 927
    .line 928
    invoke-virtual {v1}, Ladtc;->a()Ladtd;

    .line 929
    .line 930
    .line 931
    move-result-object v1

    .line 932
    invoke-virtual {v0}, Ladvu;->d()V

    .line 933
    .line 934
    .line 935
    return-object v1

    .line 936
    :cond_30
    if-eqz v3, :cond_31

    .line 937
    .line 938
    invoke-virtual {v0}, Ladvu;->d()V

    .line 939
    .line 940
    .line 941
    goto :goto_10

    .line 942
    :cond_31
    if-eqz v1, :cond_32

    .line 943
    .line 944
    invoke-virtual {v0}, Ladvu;->d()V

    .line 945
    .line 946
    .line 947
    :cond_32
    :goto_10
    :try_start_3
    move-object v6, v5

    .line 948
    check-cast v6, Ladsz;

    .line 949
    .line 950
    invoke-virtual {v0, v6}, Ladvu;->a(Ladsz;)Ladtd;

    .line 951
    .line 952
    .line 953
    move-result-object v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 954
    if-eqz v3, :cond_3d

    .line 955
    .line 956
    iget v6, v4, Ladtd;->d:I

    .line 957
    .line 958
    const/16 v7, 0x130

    .line 959
    .line 960
    if-ne v6, v7, :cond_3c

    .line 961
    .line 962
    new-instance v2, Ladtc;

    .line 963
    .line 964
    check-cast v3, Ladtd;

    .line 965
    .line 966
    invoke-direct {v2, v3}, Ladtc;-><init>(Ladtd;)V

    .line 967
    .line 968
    .line 969
    iget-object v5, v3, Ladtd;->f:Ladsq;

    .line 970
    .line 971
    iget-object v6, v4, Ladtd;->f:Ladsq;

    .line 972
    .line 973
    new-instance v7, Lzxb;

    .line 974
    .line 975
    const/4 v8, 0x0

    .line 976
    invoke-direct {v7, v8, v8}, Lzxb;-><init>([B[B)V

    .line 977
    .line 978
    .line 979
    invoke-virtual {v5}, Ladsq;->a()I

    .line 980
    .line 981
    .line 982
    move-result v9

    .line 983
    const/4 v10, 0x0

    .line 984
    :goto_11
    if-ge v10, v9, :cond_36

    .line 985
    .line 986
    invoke-static {v5, v10}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 987
    .line 988
    .line 989
    move-result-object v11

    .line 990
    invoke-static {v5, v10}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 991
    .line 992
    .line 993
    move-result-object v12

    .line 994
    const-string v13, "Warning"

    .line 995
    .line 996
    invoke-virtual {v13, v11}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 997
    .line 998
    .line 999
    move-result v13

    .line 1000
    if-eqz v13, :cond_33

    .line 1001
    .line 1002
    const-string v13, "1"

    .line 1003
    .line 1004
    const/4 v14, 0x0

    .line 1005
    invoke-static {v12, v13, v14}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 1006
    .line 1007
    .line 1008
    move-result v13

    .line 1009
    if-nez v13, :cond_35

    .line 1010
    .line 1011
    :cond_33
    invoke-static {v11}, Ladcl;->A(Ljava/lang/String;)Z

    .line 1012
    .line 1013
    .line 1014
    move-result v13

    .line 1015
    if-nez v13, :cond_34

    .line 1016
    .line 1017
    invoke-static {v11}, Ladcl;->B(Ljava/lang/String;)Z

    .line 1018
    .line 1019
    .line 1020
    move-result v13

    .line 1021
    if-eqz v13, :cond_34

    .line 1022
    .line 1023
    invoke-virtual {v6, v11}, Ladsq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 1024
    .line 1025
    .line 1026
    move-result-object v13

    .line 1027
    if-nez v13, :cond_35

    .line 1028
    .line 1029
    :cond_34
    invoke-virtual {v7, v11, v12}, Lzxb;->J(Ljava/lang/String;Ljava/lang/String;)V

    .line 1030
    .line 1031
    .line 1032
    :cond_35
    add-int/lit8 v10, v10, 0x1

    .line 1033
    .line 1034
    goto :goto_11

    .line 1035
    :cond_36
    const/4 v14, 0x0

    .line 1036
    invoke-virtual {v6}, Ladsq;->a()I

    .line 1037
    .line 1038
    .line 1039
    move-result v5

    .line 1040
    :goto_12
    if-ge v14, v5, :cond_38

    .line 1041
    .line 1042
    invoke-static {v6, v14}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v9

    .line 1046
    invoke-static {v9}, Ladcl;->A(Ljava/lang/String;)Z

    .line 1047
    .line 1048
    .line 1049
    move-result v10

    .line 1050
    if-nez v10, :cond_37

    .line 1051
    .line 1052
    invoke-static {v9}, Ladcl;->B(Ljava/lang/String;)Z

    .line 1053
    .line 1054
    .line 1055
    move-result v10

    .line 1056
    if-eqz v10, :cond_37

    .line 1057
    .line 1058
    invoke-static {v6, v14}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 1059
    .line 1060
    .line 1061
    move-result-object v10

    .line 1062
    invoke-virtual {v7, v9, v10}, Lzxb;->J(Ljava/lang/String;Ljava/lang/String;)V

    .line 1063
    .line 1064
    .line 1065
    :cond_37
    add-int/lit8 v14, v14, 0x1

    .line 1066
    .line 1067
    goto :goto_12

    .line 1068
    :cond_38
    invoke-static {v7}, Ladcl;->I(Lzxb;)Ladsq;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v5

    .line 1072
    invoke-virtual {v2, v5}, Ladtc;->d(Ladsq;)V

    .line 1073
    .line 1074
    .line 1075
    iget-wide v5, v4, Ladtd;->l:J

    .line 1076
    .line 1077
    iput-wide v5, v2, Ladtc;->g:J

    .line 1078
    .line 1079
    iget-wide v5, v4, Ladtd;->m:J

    .line 1080
    .line 1081
    iput-wide v5, v2, Ladtc;->h:J

    .line 1082
    .line 1083
    invoke-static {v3}, Laeib;->d(Ladtd;)Ladtd;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v5

    .line 1087
    invoke-virtual {v2, v5}, Ladtc;->c(Ladtd;)V

    .line 1088
    .line 1089
    .line 1090
    invoke-static {v4}, Laeib;->d(Ladtd;)Ladtd;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v5

    .line 1094
    invoke-virtual {v2, v5}, Ladtc;->f(Ladtd;)V

    .line 1095
    .line 1096
    .line 1097
    invoke-virtual {v2}, Ladtc;->a()Ladtd;

    .line 1098
    .line 1099
    .line 1100
    move-result-object v2

    .line 1101
    iget-object v4, v4, Ladtd;->g:Ladtf;

    .line 1102
    .line 1103
    invoke-virtual {v4}, Ladtf;->close()V

    .line 1104
    .line 1105
    .line 1106
    if-nez v1, :cond_39

    .line 1107
    .line 1108
    invoke-static {}, Lacyo;->g()V

    .line 1109
    .line 1110
    .line 1111
    :cond_39
    invoke-virtual {v1}, Ladrx;->c()V

    .line 1112
    .line 1113
    .line 1114
    new-instance v4, Ladru;

    .line 1115
    .line 1116
    invoke-direct {v4, v2}, Ladru;-><init>(Ladtd;)V

    .line 1117
    .line 1118
    .line 1119
    iget-object v3, v3, Ladtd;->g:Ladtf;

    .line 1120
    .line 1121
    if-nez v3, :cond_3a

    .line 1122
    .line 1123
    const-string v5, "null cannot be cast to non-null type okhttp3.Cache.CacheResponseBody"

    .line 1124
    .line 1125
    invoke-static {v5}, Lacyo;->h(Ljava/lang/String;)V

    .line 1126
    .line 1127
    .line 1128
    :cond_3a
    check-cast v3, Ladrt;

    .line 1129
    .line 1130
    iget-object v3, v3, Ladrt;->a:Ladtx;

    .line 1131
    .line 1132
    :try_start_4
    iget-object v5, v3, Ladtx;->c:Ladua;

    .line 1133
    .line 1134
    iget-object v6, v3, Ladtx;->a:Ljava/lang/String;

    .line 1135
    .line 1136
    iget-wide v9, v3, Ladtx;->b:J

    .line 1137
    .line 1138
    invoke-virtual {v5, v6, v9, v10}, Ladua;->a(Ljava/lang/String;J)Ladtu;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v6
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_4

    .line 1142
    if-eqz v6, :cond_3b

    .line 1143
    .line 1144
    :try_start_5
    invoke-virtual {v4, v6}, Ladru;->a(Ladtu;)V

    .line 1145
    .line 1146
    .line 1147
    invoke-virtual {v6}, Ladtu;->c()V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_5

    .line 1148
    .line 1149
    .line 1150
    goto :goto_13

    .line 1151
    :catch_4
    move-object v6, v8

    .line 1152
    :catch_5
    invoke-virtual {v1, v6}, Ladrx;->a(Ladtu;)V

    .line 1153
    .line 1154
    .line 1155
    :cond_3b
    :goto_13
    invoke-virtual {v0}, Ladvu;->d()V

    .line 1156
    .line 1157
    .line 1158
    move-object v1, v2

    .line 1159
    return-object v1

    .line 1160
    :cond_3c
    const/4 v8, 0x0

    .line 1161
    move-object v6, v3

    .line 1162
    check-cast v6, Ladtd;

    .line 1163
    .line 1164
    iget-object v6, v6, Ladtd;->g:Ladtf;

    .line 1165
    .line 1166
    invoke-static {v6}, Ladto;->j(Ljava/io/Closeable;)V

    .line 1167
    .line 1168
    .line 1169
    goto :goto_14

    .line 1170
    :cond_3d
    const/4 v8, 0x0

    .line 1171
    :goto_14
    new-instance v6, Ladtc;

    .line 1172
    .line 1173
    invoke-direct {v6, v4}, Ladtc;-><init>(Ladtd;)V

    .line 1174
    .line 1175
    .line 1176
    if-eqz v3, :cond_3e

    .line 1177
    .line 1178
    move-object v7, v3

    .line 1179
    check-cast v7, Ladtd;

    .line 1180
    .line 1181
    invoke-static {v7}, Laeib;->d(Ladtd;)Ladtd;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v7

    .line 1185
    goto :goto_15

    .line 1186
    :cond_3e
    move-object v7, v8

    .line 1187
    :goto_15
    invoke-virtual {v6, v7}, Ladtc;->c(Ladtd;)V

    .line 1188
    .line 1189
    .line 1190
    invoke-static {v4}, Laeib;->d(Ladtd;)Ladtd;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v4

    .line 1194
    invoke-virtual {v6, v4}, Ladtc;->f(Ladtd;)V

    .line 1195
    .line 1196
    .line 1197
    invoke-virtual {v6}, Ladtc;->a()Ladtd;

    .line 1198
    .line 1199
    .line 1200
    move-result-object v4

    .line 1201
    if-eqz v1, :cond_44

    .line 1202
    .line 1203
    invoke-static {v4}, Ladvt;->b(Ladtd;)Z

    .line 1204
    .line 1205
    .line 1206
    move-result v6

    .line 1207
    if-eqz v6, :cond_43

    .line 1208
    .line 1209
    move-object v6, v5

    .line 1210
    check-cast v6, Ladsz;

    .line 1211
    .line 1212
    invoke-static {v4, v6}, Ladcl;->z(Ladtd;Ladsz;)Z

    .line 1213
    .line 1214
    .line 1215
    move-result v7

    .line 1216
    if-eqz v7, :cond_43

    .line 1217
    .line 1218
    new-instance v5, Ladtc;

    .line 1219
    .line 1220
    invoke-direct {v5, v4}, Ladtc;-><init>(Ladtd;)V

    .line 1221
    .line 1222
    .line 1223
    invoke-virtual {v5, v6}, Ladtc;->g(Ladsz;)V

    .line 1224
    .line 1225
    .line 1226
    invoke-virtual {v5}, Ladtc;->a()Ladtd;

    .line 1227
    .line 1228
    .line 1229
    move-result-object v5

    .line 1230
    iget-object v6, v5, Ladtd;->a:Ladsz;

    .line 1231
    .line 1232
    iget-object v7, v6, Ladsz;->b:Ljava/lang/String;

    .line 1233
    .line 1234
    invoke-static {v7}, Ladcl;->x(Ljava/lang/String;)Z

    .line 1235
    .line 1236
    .line 1237
    move-result v9

    .line 1238
    if-eqz v9, :cond_3f

    .line 1239
    .line 1240
    :try_start_6
    invoke-virtual {v1, v6}, Ladrx;->b(Ladsz;)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_6

    .line 1241
    .line 1242
    .line 1243
    goto :goto_16

    .line 1244
    :cond_3f
    invoke-static {v7, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1245
    .line 1246
    .line 1247
    move-result v2

    .line 1248
    if-eqz v2, :cond_41

    .line 1249
    .line 1250
    iget-object v2, v5, Ladtd;->f:Ladsq;

    .line 1251
    .line 1252
    invoke-static {v2}, Lzzj;->e(Ladsq;)Ljava/util/Set;

    .line 1253
    .line 1254
    .line 1255
    move-result-object v2

    .line 1256
    const-string v6, "*"

    .line 1257
    .line 1258
    invoke-interface {v2, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 1259
    .line 1260
    .line 1261
    move-result v2

    .line 1262
    if-nez v2, :cond_41

    .line 1263
    .line 1264
    new-instance v2, Ladru;

    .line 1265
    .line 1266
    invoke-direct {v2, v5}, Ladru;-><init>(Ladtd;)V

    .line 1267
    .line 1268
    .line 1269
    :try_start_7
    iget-object v6, v1, Ladrx;->a:Ladua;

    .line 1270
    .line 1271
    iget-object v5, v5, Ladtd;->a:Ladsz;

    .line 1272
    .line 1273
    iget-object v5, v5, Ladsz;->a:Ladss;

    .line 1274
    .line 1275
    invoke-static {v5}, Lzzj;->c(Ladss;)Ljava/lang/String;

    .line 1276
    .line 1277
    .line 1278
    move-result-object v5

    .line 1279
    sget-wide v9, Ladua;->f:J

    .line 1280
    .line 1281
    invoke-virtual {v6, v5, v9, v10}, Ladua;->a(Ljava/lang/String;J)Ladtu;

    .line 1282
    .line 1283
    .line 1284
    move-result-object v5
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_7

    .line 1285
    if-nez v5, :cond_40

    .line 1286
    .line 1287
    :catch_6
    :goto_16
    goto :goto_17

    .line 1288
    :cond_40
    :try_start_8
    invoke-virtual {v2, v5}, Ladru;->a(Ladtu;)V

    .line 1289
    .line 1290
    .line 1291
    new-instance v2, Ladrw;

    .line 1292
    .line 1293
    invoke-direct {v2, v1, v5}, Ladrw;-><init>(Ladrx;Ladtu;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_8

    .line 1294
    .line 1295
    .line 1296
    move-object v6, v2

    .line 1297
    goto :goto_18

    .line 1298
    :catch_7
    move-object v5, v8

    .line 1299
    :catch_8
    invoke-virtual {v1, v5}, Ladrx;->a(Ladtu;)V

    .line 1300
    .line 1301
    .line 1302
    :cond_41
    :goto_17
    move-object v6, v8

    .line 1303
    :goto_18
    if-nez v6, :cond_42

    .line 1304
    .line 1305
    move-object v1, v4

    .line 1306
    goto :goto_19

    .line 1307
    :cond_42
    iget-object v1, v4, Ladtd;->g:Ladtf;

    .line 1308
    .line 1309
    iget-object v2, v6, Ladrw;->b:Laeam;

    .line 1310
    .line 1311
    invoke-virtual {v1}, Ladtf;->c()Ladzi;

    .line 1312
    .line 1313
    .line 1314
    move-result-object v5

    .line 1315
    invoke-static {v2}, Laegz;->n(Laeam;)Ladzh;

    .line 1316
    .line 1317
    .line 1318
    move-result-object v2

    .line 1319
    new-instance v7, Ladtr;

    .line 1320
    .line 1321
    invoke-direct {v7, v5, v6, v2}, Ladtr;-><init>(Ladzi;Ladrw;Ladzh;)V

    .line 1322
    .line 1323
    .line 1324
    move-object/from16 v2, v18

    .line 1325
    .line 1326
    invoke-virtual {v4, v2}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 1327
    .line 1328
    .line 1329
    move-result-object v2

    .line 1330
    invoke-virtual {v1}, Ladtf;->a()J

    .line 1331
    .line 1332
    .line 1333
    move-result-wide v5

    .line 1334
    new-instance v1, Ladtc;

    .line 1335
    .line 1336
    invoke-direct {v1, v4}, Ladtc;-><init>(Ladtd;)V

    .line 1337
    .line 1338
    .line 1339
    new-instance v4, Ladvv;

    .line 1340
    .line 1341
    new-instance v8, Laeai;

    .line 1342
    .line 1343
    invoke-direct {v8, v7}, Laeai;-><init>(Laeao;)V

    .line 1344
    .line 1345
    .line 1346
    invoke-direct {v4, v2, v5, v6, v8}, Ladvv;-><init>(Ljava/lang/String;JLadzi;)V

    .line 1347
    .line 1348
    .line 1349
    iput-object v4, v1, Ladtc;->d:Ladtf;

    .line 1350
    .line 1351
    invoke-virtual {v1}, Ladtc;->a()Ladtd;

    .line 1352
    .line 1353
    .line 1354
    move-result-object v1

    .line 1355
    :goto_19
    if-eqz v3, :cond_45

    .line 1356
    .line 1357
    invoke-virtual {v0}, Ladvu;->d()V

    .line 1358
    .line 1359
    .line 1360
    goto :goto_1a

    .line 1361
    :cond_43
    move-object v0, v5

    .line 1362
    check-cast v0, Ladsz;

    .line 1363
    .line 1364
    iget-object v0, v0, Ladsz;->b:Ljava/lang/String;

    .line 1365
    .line 1366
    invoke-static {v0}, Ladcl;->x(Ljava/lang/String;)Z

    .line 1367
    .line 1368
    .line 1369
    move-result v0

    .line 1370
    if-eqz v0, :cond_44

    .line 1371
    .line 1372
    :try_start_9
    check-cast v5, Ladsz;

    .line 1373
    .line 1374
    invoke-virtual {v1, v5}, Ladrx;->b(Ladsz;)V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_9

    .line 1375
    .line 1376
    .line 1377
    :catch_9
    :cond_44
    move-object v1, v4

    .line 1378
    :cond_45
    :goto_1a
    return-object v1

    .line 1379
    :catchall_0
    move-exception v0

    .line 1380
    if-eqz v4, :cond_46

    .line 1381
    .line 1382
    iget-object v1, v4, Ladtd;->g:Ladtf;

    .line 1383
    .line 1384
    invoke-static {v1}, Ladto;->j(Ljava/io/Closeable;)V

    .line 1385
    .line 1386
    .line 1387
    :cond_46
    throw v0
.end method
