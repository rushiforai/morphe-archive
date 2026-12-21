.class public final Lhaodh/CommentText;
.super Ljava/lang/Object;

.method public static final U(Lgf0;)Ldne;
    .locals 22

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v2, v1, Lgf0;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v3, 0x0

    .line 10
    const-string v4, "androidx.compose.foundation.text.inlineContent"

    .line 11
    .line 12
    invoke-virtual {v1, v3, v0, v4}, Lgf0;->i(IILjava/lang/String;)Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v4, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    :cond_0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v5

    .line 29
    if-eqz v5, :cond_1

    .line 30
    .line 31
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    move-object v6, v5

    .line 36
    check-cast v6, Lff0;

    .line 37
    .line 38
    iget-object v6, v6, Lff0;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v6, Ljava/lang/String;

    .line 41
    .line 42
    const-string v7, "comment="

    .line 43
    .line 44
    invoke-static {v6, v7, v3}, Lm8j;->P(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    if-eqz v6, :cond_0

    .line 49
    .line 50
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    invoke-virtual {v4}, Ljava/util/ArrayList;->isEmpty()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_2

    .line 59
    .line 60
    new-instance v0, Ldne;

    .line 61
    .line 62
    sget-object v2, Lhr6;->a:Lhr6;

    .line 63
    .line 64
    invoke-direct {v0, v1, v2}, Ldne;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    return-object v0

    .line 68
    :cond_2
    invoke-static {v1}, Lmtc;->C(Lgf0;)Ljava/util/ArrayList;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    new-instance v6, Ljava/util/ArrayList;

    .line 73
    .line 74
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    invoke-direct {v6, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 79
    .line 80
    .line 81
    new-instance v7, Ljava/util/ArrayList;

    .line 82
    .line 83
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    invoke-direct {v7, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 88
    .line 89
    .line 90
    move v0, v3

    .line 91
    move v8, v0

    .line 92
    move v9, v8

    .line 93
    move v10, v9

    .line 94
    move v11, v10

    .line 95
    :goto_1
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 96
    .line 97
    .line 98
    move-result v12

    .line 99
    if-gt v8, v12, :cond_18

    .line 100
    .line 101
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 102
    .line 103
    .line 104
    move-result v12

    .line 105
    if-ge v0, v12, :cond_18

    .line 106
    .line 107
    const/16 v12, 0xa

    .line 108
    .line 109
    const/4 v14, 0x4

    .line 110
    invoke-static {v2, v12, v8, v3, v14}, Lf8j;->k0(Ljava/lang/CharSequence;CIZI)I

    .line 111
    .line 112
    .line 113
    move-result v12

    .line 114
    if-gez v12, :cond_3

    .line 115
    .line 116
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 117
    .line 118
    .line 119
    move-result v12

    .line 120
    :cond_3
    invoke-virtual {v2, v8, v12}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 121
    .line 122
    .line 123
    move-result-object v14

    .line 124
    invoke-static {v14}, Lmtc;->D(Ljava/lang/CharSequence;)Z

    .line 125
    .line 126
    .line 127
    move-result v14

    .line 128
    if-eqz v14, :cond_4

    .line 129
    .line 130
    add-int/lit8 v9, v9, 0x1

    .line 131
    .line 132
    move v11, v3

    .line 133
    :cond_4
    new-instance v14, Ljava/util/ArrayList;

    .line 134
    .line 135
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 136
    .line 137
    .line 138
    move/from16 v21, v10

    .line 139
    .line 140
    move v10, v0

    .line 141
    move/from16 v0, v21

    .line 142
    .line 143
    :goto_2
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 144
    .line 145
    .line 146
    move-result v15

    .line 147
    if-ge v10, v15, :cond_f

    .line 148
    .line 149
    invoke-virtual {v4, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v15

    .line 153
    check-cast v15, Lff0;

    .line 154
    .line 155
    iget v15, v15, Lff0;->b:I

    .line 156
    .line 157
    if-ge v15, v12, :cond_f

    .line 158
    .line 159
    invoke-virtual {v4, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v15

    .line 163
    check-cast v15, Lff0;

    .line 164
    .line 165
    move/from16 v21, v11

    .line 166
    .line 167
    move v11, v0

    .line 168
    move/from16 v0, v21

    .line 169
    .line 170
    :goto_3
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 171
    .line 172
    .line 173
    move-result v3

    .line 174
    if-ge v11, v3, :cond_5

    .line 175
    .line 176
    invoke-virtual {v5, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v3

    .line 180
    check-cast v3, Ljava/lang/Number;

    .line 181
    .line 182
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 183
    .line 184
    .line 185
    move-result v3

    .line 186
    iget v13, v15, Lff0;->b:I

    .line 187
    .line 188
    if-ge v3, v13, :cond_5

    .line 189
    .line 190
    add-int/lit8 v11, v11, 0x1

    .line 191
    .line 192
    const/4 v0, 0x1

    .line 193
    goto :goto_3

    .line 194
    :cond_5
    add-int/lit8 v3, v11, -0x1

    .line 195
    .line 196
    invoke-static {v3, v5}, Ljm3;->d1(ILjava/util/List;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v13

    .line 200
    check-cast v13, Ljava/lang/Integer;

    .line 201
    .line 202
    if-eqz v13, :cond_6

    .line 203
    .line 204
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 205
    .line 206
    .line 207
    move-result v13

    .line 208
    goto :goto_4

    .line 209
    :cond_6
    const/4 v13, -0x1

    .line 210
    :goto_4
    if-eqz v0, :cond_7

    .line 211
    .line 212
    if-lt v13, v8, :cond_7

    .line 213
    .line 214
    add-int/lit8 v13, v13, 0x1

    .line 215
    .line 216
    move/from16 v18, v0

    .line 217
    .line 218
    iget v0, v15, Lff0;->b:I

    .line 219
    .line 220
    invoke-virtual {v2, v13, v0}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-static {v0}, Lmtc;->D(Ljava/lang/CharSequence;)Z

    .line 225
    .line 226
    .line 227
    move-result v0

    .line 228
    if-eqz v0, :cond_8

    .line 229
    .line 230
    const/16 v18, 0x0

    .line 231
    .line 232
    goto :goto_5

    .line 233
    :cond_7
    move/from16 v18, v0

    .line 234
    .line 235
    :cond_8
    :goto_5
    iget v0, v15, Lff0;->b:I

    .line 236
    .line 237
    if-lt v0, v8, :cond_e

    .line 238
    .line 239
    iget-object v0, v15, Lff0;->a:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast v0, Ljava/lang/String;

    .line 242
    .line 243
    const/16 v13, 0x8

    .line 244
    .line 245
    invoke-virtual {v0, v13}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v13

    .line 249
    const/16 v19, 0x0

    .line 250
    .line 251
    :try_start_0
    sget-object v0, Lfba;->d:Leba;

    .line 252
    .line 253
    invoke-virtual {v0, v13}, Lfba;->d(Ljava/lang/String;)Lcca;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    invoke-static {v0}, Leca;->j(Lcca;)Lzca;

    .line 258
    .line 259
    .line 260
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 261
    move-object/from16 v20, v4

    .line 262
    .line 263
    :try_start_1
    const-string v4, "count"

    .line 264
    .line 265
    invoke-virtual {v0, v4}, Lzca;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    check-cast v0, Lcca;

    .line 270
    .line 271
    if-eqz v0, :cond_9

    .line 272
    .line 273
    invoke-static {v0}, Leca;->k(Lcca;)Lrda;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    invoke-static {v0}, Leca;->h(Lrda;)Ljava/lang/Integer;

    .line 278
    .line 279
    .line 280
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 281
    goto :goto_7

    .line 282
    :cond_9
    move-object/from16 v0, v19

    .line 283
    .line 284
    goto :goto_7

    .line 285
    :catchall_0
    move-exception v0

    .line 286
    goto :goto_6

    .line 287
    :catchall_1
    move-exception v0

    .line 288
    move-object/from16 v20, v4

    .line 289
    .line 290
    :goto_6
    new-instance v4, Lirg;

    .line 291
    .line 292
    invoke-direct {v4, v0}, Lirg;-><init>(Ljava/lang/Throwable;)V

    .line 293
    .line 294
    .line 295
    move-object v0, v4

    .line 296
    :goto_7
    nop

    .line 297
    instance-of v4, v0, Lirg;

    .line 298
    .line 299
    if-nez v4, :cond_a

    .line 300
    .line 301
    move-object/from16 v19, v0

    .line 302
    .line 303
    :cond_a
    check-cast v19, Ljava/lang/Integer;

    .line 304
    .line 305
    if-eqz v19, :cond_b

    .line 306
    .line 307
    invoke-virtual/range {v19 .. v19}, Ljava/lang/Integer;->intValue()I

    .line 308
    .line 309
    .line 310
    move-result v0

    .line 311
    goto :goto_8

    .line 312
    :cond_b
    const/4 v0, 0x0

    .line 313
    :goto_8
    if-eqz v18, :cond_c

    .line 314
    .line 315
    new-instance v4, Lsne;

    .line 316
    .line 317
    move/from16 v19, v9

    .line 318
    .line 319
    const/4 v9, 0x1

    .line 320
    invoke-direct {v4, v3, v0, v13, v9}, Lsne;-><init>(IILjava/lang/String;Z)V

    .line 321
    .line 322
    .line 323
    const/4 v3, 0x0

    .line 324
    goto :goto_9

    .line 325
    :cond_c
    move/from16 v19, v9

    .line 326
    .line 327
    new-instance v4, Lsne;

    .line 328
    .line 329
    add-int/lit8 v9, v19, -0x1

    .line 330
    .line 331
    if-gez v9, :cond_d

    .line 332
    .line 333
    const/4 v9, 0x0

    .line 334
    :cond_d
    const/4 v3, 0x0

    .line 335
    invoke-direct {v4, v9, v0, v13, v3}, Lsne;-><init>(IILjava/lang/String;Z)V

    .line 336
    .line 337
    .line 338
    :goto_9
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 339
    .line 340
    .line 341
    iget v0, v15, Lff0;->b:I

    .line 342
    .line 343
    iget v4, v15, Lff0;->c:I

    .line 344
    .line 345
    invoke-static {v0, v4}, Lpgd;->f1(II)La4a;

    .line 346
    .line 347
    .line 348
    move-result-object v0

    .line 349
    invoke-virtual {v14, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 350
    .line 351
    .line 352
    goto :goto_a

    .line 353
    :cond_e
    move-object/from16 v20, v4

    .line 354
    .line 355
    move/from16 v19, v9

    .line 356
    .line 357
    const/4 v3, 0x0

    .line 358
    :goto_a
    add-int/lit8 v10, v10, 0x1

    .line 359
    .line 360
    move v0, v11

    .line 361
    move/from16 v11, v18

    .line 362
    .line 363
    move/from16 v9, v19

    .line 364
    .line 365
    move-object/from16 v4, v20

    .line 366
    .line 367
    goto/16 :goto_2

    .line 368
    .line 369
    :cond_f
    move-object/from16 v20, v4

    .line 370
    .line 371
    move/from16 v19, v9

    .line 372
    .line 373
    :goto_b
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 374
    .line 375
    .line 376
    move-result v4

    .line 377
    if-ge v0, v4, :cond_10

    .line 378
    .line 379
    invoke-virtual {v5, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    move-result-object v4

    .line 383
    check-cast v4, Ljava/lang/Number;

    .line 384
    .line 385
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 386
    .line 387
    .line 388
    move-result v4

    .line 389
    if-ge v4, v12, :cond_10

    .line 390
    .line 391
    add-int/lit8 v4, v0, 0x1

    .line 392
    .line 393
    invoke-virtual {v5, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    check-cast v0, Ljava/lang/Number;

    .line 398
    .line 399
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 400
    .line 401
    .line 402
    move-result v0

    .line 403
    const/16 v17, 0x1

    .line 404
    .line 405
    add-int/lit8 v0, v0, 0x1

    .line 406
    .line 407
    invoke-virtual {v2, v0, v12}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    invoke-static {v0}, Lmtc;->D(Ljava/lang/CharSequence;)Z

    .line 412
    .line 413
    .line 414
    move-result v0

    .line 415
    xor-int/lit8 v11, v0, 0x1

    .line 416
    .line 417
    move v0, v4

    .line 418
    goto :goto_b

    .line 419
    :cond_10
    invoke-virtual {v14}, Ljava/util/ArrayList;->isEmpty()Z

    .line 420
    .line 421
    .line 422
    move-result v4

    .line 423
    if-nez v4, :cond_17

    .line 424
    .line 425
    invoke-static {v8, v12}, Lpgd;->f1(II)La4a;

    .line 426
    .line 427
    .line 428
    move-result-object v4

    .line 429
    instance-of v9, v4, Ljava/util/Collection;

    .line 430
    .line 431
    if-eqz v9, :cond_11

    .line 432
    .line 433
    move-object v9, v4

    .line 434
    check-cast v9, Ljava/util/Collection;

    .line 435
    .line 436
    invoke-interface {v9}, Ljava/util/Collection;->isEmpty()Z

    .line 437
    .line 438
    .line 439
    move-result v9

    .line 440
    if-nez v9, :cond_15

    .line 441
    .line 442
    :cond_11
    invoke-virtual {v4}, Lx3a;->iterator()Ljava/util/Iterator;

    .line 443
    .line 444
    .line 445
    move-result-object v4

    .line 446
    :goto_c
    move-object v9, v4

    .line 447
    check-cast v9, Ly3a;

    .line 448
    .line 449
    iget-boolean v9, v9, Ly3a;->c:Z

    .line 450
    .line 451
    if-eqz v9, :cond_15

    .line 452
    .line 453
    move-object v9, v4

    .line 454
    check-cast v9, Ll3a;

    .line 455
    .line 456
    invoke-virtual {v9}, Ll3a;->nextInt()I

    .line 457
    .line 458
    .line 459
    move-result v9

    .line 460
    invoke-virtual {v2, v9}, Ljava/lang/String;->charAt(I)C

    .line 461
    .line 462
    .line 463
    move-result v13

    .line 464
    invoke-static {v13}, Lpgd;->E0(C)Z

    .line 465
    .line 466
    .line 467
    move-result v13

    .line 468
    if-nez v13, :cond_13

    .line 469
    .line 470
    invoke-virtual {v14}, Ljava/util/ArrayList;->isEmpty()Z

    .line 471
    .line 472
    .line 473
    move-result v13

    .line 474
    if-nez v13, :cond_17

    .line 475
    .line 476
    invoke-virtual {v14}, Ljava/util/ArrayList;->size()I

    .line 477
    .line 478
    .line 479
    move-result v13

    .line 480
    move v15, v3

    .line 481
    :goto_d
    if-ge v15, v13, :cond_17

    .line 482
    .line 483
    invoke-virtual {v14, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    move-result-object v16

    .line 487
    add-int/lit8 v15, v15, 0x1

    .line 488
    .line 489
    move-object/from16 v3, v16

    .line 490
    .line 491
    check-cast v3, La4a;

    .line 492
    .line 493
    move/from16 v16, v0

    .line 494
    .line 495
    iget v0, v3, Lx3a;->a:I

    .line 496
    .line 497
    iget v3, v3, Lx3a;->b:I

    .line 498
    .line 499
    if-gt v9, v3, :cond_12

    .line 500
    .line 501
    if-le v0, v9, :cond_14

    .line 502
    .line 503
    :cond_12
    move/from16 v0, v16

    .line 504
    .line 505
    goto :goto_d

    .line 506
    :cond_13
    move/from16 v16, v0

    .line 507
    .line 508
    :cond_14
    move/from16 v0, v16

    .line 509
    .line 510
    const/4 v3, 0x0

    .line 511
    goto :goto_c

    .line 512
    :cond_15
    move/from16 v16, v0

    .line 513
    .line 514
    add-int/lit8 v0, v12, 0x1

    .line 515
    .line 516
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 517
    .line 518
    .line 519
    move-result v3

    .line 520
    if-le v0, v3, :cond_16

    .line 521
    .line 522
    move v0, v3

    .line 523
    :cond_16
    invoke-static {v8, v0}, Lpgd;->f1(II)La4a;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    invoke-virtual {v7, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 528
    .line 529
    .line 530
    goto :goto_e

    .line 531
    :cond_17
    move/from16 v16, v0

    .line 532
    .line 533
    invoke-static {v7, v14}, Lom3;->J0(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 534
    .line 535
    .line 536
    :goto_e
    add-int/lit8 v8, v12, 0x1

    .line 537
    .line 538
    move v0, v10

    .line 539
    move/from16 v10, v16

    .line 540
    .line 541
    move/from16 v9, v19

    .line 542
    .line 543
    move-object/from16 v4, v20

    .line 544
    .line 545
    const/4 v3, 0x0

    .line 546
    goto/16 :goto_1

    .line 547
    .line 548
    :cond_18
    new-instance v0, Lef0;

    .line 549
    .line 550
    invoke-direct {v0}, Lef0;-><init>()V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v7}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 554
    .line 555
    .line 556
    move-result-object v3

    .line 557
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 558
    .line 559
    .line 560
    const/4 v4, 0x0

    .line 561
    :goto_f
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 562
    .line 563
    .line 564
    move-result v5

    .line 565
    if-eqz v5, :cond_1a

    .line 566
    .line 567
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 568
    .line 569
    .line 570
    move-result-object v5

    .line 571
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 572
    .line 573
    .line 574
    check-cast v5, La4a;

    .line 575
    .line 576
    iget v7, v5, Lx3a;->a:I

    .line 577
    .line 578
    if-le v7, v4, :cond_19

    .line 579
    .line 580
    invoke-virtual {v1, v4, v7}, Lgf0;->j(II)Lgf0;

    .line 581
    .line 582
    .line 583
    move-result-object v7

    .line 584
    invoke-virtual {v0, v7}, Lef0;->f(Lgf0;)V

    .line 585
    .line 586
    .line 587
    :cond_19
    iget v5, v5, Lx3a;->b:I

    .line 588
    .line 589
    const/16 v17, 0x1

    .line 590
    .line 591
    add-int/lit8 v5, v5, 0x1

    .line 592
    .line 593
    invoke-static {v4, v5}, Ljava/lang/Math;->max(II)I

    .line 594
    .line 595
    .line 596
    move-result v4

    .line 597
    goto :goto_f

    .line 598
    :cond_1a
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 599
    .line 600
    .line 601
    move-result v3

    .line 602
    if-ge v4, v3, :cond_1b

    .line 603
    .line 604
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 605
    .line 606
    .line 607
    move-result v2

    .line 608
    invoke-virtual {v1, v4, v2}, Lgf0;->j(II)Lgf0;

    .line 609
    .line 610
    .line 611
    move-result-object v1

    .line 612
    invoke-virtual {v0, v1}, Lef0;->f(Lgf0;)V

    .line 613
    .line 614
    .line 615
    :cond_1b
    invoke-virtual {v0}, Lef0;->l()Lgf0;

    .line 616
    .line 617
    .line 618
    move-result-object v0

    .line 619
    new-instance v1, Ljava/util/HashSet;

    .line 620
    .line 621
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 622
    .line 623
    .line 624
    new-instance v2, Ljava/util/ArrayList;

    .line 625
    .line 626
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 627
    .line 628
    .line 629
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 630
    .line 631
    .line 632
    move-result v3

    .line 633
    const/4 v4, 0x0

    .line 634
    :cond_1c
    :goto_10
    if-ge v4, v3, :cond_1d

    .line 635
    .line 636
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v5

    .line 640
    add-int/lit8 v4, v4, 0x1

    .line 641
    .line 642
    move-object v7, v5

    .line 643
    check-cast v7, Lsne;

    .line 644
    .line 645
    iget-boolean v8, v7, Lsne;->d:Z

    .line 646
    .line 647
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 648
    .line 649
    .line 650
    move-result-object v8

    .line 651
    iget v7, v7, Lsne;->a:I

    .line 652
    .line 653
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 654
    .line 655
    .line 656
    move-result-object v7

    .line 657
    new-instance v9, Ldne;

    .line 658
    .line 659
    invoke-direct {v9, v8, v7}, Ldne;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 660
    .line 661
    .line 662
    invoke-virtual {v1, v9}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 663
    .line 664
    .line 665
    move-result v7

    .line 666
    if-eqz v7, :cond_1c

    .line 667
    .line 668
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 669
    .line 670
    .line 671
    goto :goto_10

    .line 672
    :cond_1d
    new-instance v1, Ldne;

    .line 673
    .line 674
    invoke-direct {v1, v0, v2}, Ldne;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 675
    .line 676
    .line 677
    return-object v1
.end method