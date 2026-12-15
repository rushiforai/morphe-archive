.class public final synthetic Ltgg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lspv;

.field public final synthetic b:Ljava/util/concurrent/Executor;


# direct methods
.method public synthetic constructor <init>(Lspv;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltgg;->a:Lspv;

    .line 5
    .line 6
    iput-object p2, p0, Ltgg;->b:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Ltgg;->a:Lspv;

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    check-cast v2, Ltgi;

    .line 8
    .line 9
    invoke-interface {v1}, Lspv;->a()Lspx;

    .line 10
    .line 11
    .line 12
    move-result-object v7

    .line 13
    if-eqz v7, :cond_1c

    .line 14
    .line 15
    iget-boolean v3, v2, Ltgi;->b:Z

    .line 16
    .line 17
    const/16 v4, 0x8

    .line 18
    .line 19
    if-eqz v3, :cond_0

    .line 20
    .line 21
    iget-object v3, v7, Lspx;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-eqz v3, :cond_0

    .line 28
    .line 29
    iget-object v3, v7, Lspx;->a:Lkxw;

    .line 30
    .line 31
    iget-object v3, v3, Lkxw;->c:Laaxu;

    .line 32
    .line 33
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    new-instance v5, Ltgc;

    .line 38
    .line 39
    invoke-direct {v5, v4}, Ltgc;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v3, v5}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-nez v3, :cond_1c

    .line 47
    .line 48
    :cond_0
    iget-object v2, v2, Ltgi;->a:Ltfz;

    .line 49
    .line 50
    iget-boolean v3, v2, Ltfz;->r:Z

    .line 51
    .line 52
    const/4 v9, 0x0

    .line 53
    if-eqz v3, :cond_1

    .line 54
    .line 55
    sget-object v2, Lybx;->a:Lycb;

    .line 56
    .line 57
    goto/16 :goto_d

    .line 58
    .line 59
    :cond_1
    iget-object v3, v2, Ltfz;->q:Lssm;

    .line 60
    .line 61
    const/4 v6, 0x3

    .line 62
    const/4 v8, 0x1

    .line 63
    if-nez v3, :cond_a

    .line 64
    .line 65
    iget-object v3, v2, Ltfz;->t:Lkyd;

    .line 66
    .line 67
    invoke-static {v3}, Lvki;->bf(Lkyd;)Z

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    if-eqz v3, :cond_3

    .line 72
    .line 73
    iget-object v3, v2, Ltfz;->d:Letd;

    .line 74
    .line 75
    iget-object v3, v3, Letd;->c:Lesx;

    .line 76
    .line 77
    if-nez v3, :cond_2

    .line 78
    .line 79
    sget-object v3, Lesx;->a:Lesx;

    .line 80
    .line 81
    :cond_2
    iget-boolean v3, v3, Lesx;->H:Z

    .line 82
    .line 83
    if-nez v3, :cond_3

    .line 84
    .line 85
    move v15, v9

    .line 86
    goto :goto_0

    .line 87
    :cond_3
    move v15, v8

    .line 88
    :goto_0
    iget-object v3, v2, Ltfz;->z:Llhc;

    .line 89
    .line 90
    iget-object v11, v2, Ltfz;->g:Ljava/util/Locale;

    .line 91
    .line 92
    iget-object v12, v2, Ltfz;->d:Letd;

    .line 93
    .line 94
    iget-object v13, v2, Ltfz;->f:Ltev;

    .line 95
    .line 96
    iget-object v10, v2, Ltfz;->h:Ltgk;

    .line 97
    .line 98
    const-string v14, "orationContext"

    .line 99
    .line 100
    invoke-static {v12, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    iget-object v14, v12, Letd;->c:Lesx;

    .line 104
    .line 105
    if-nez v14, :cond_4

    .line 106
    .line 107
    sget-object v14, Lesx;->a:Lesx;

    .line 108
    .line 109
    :cond_4
    iget-object v10, v10, Ltgk;->b:Llhc;

    .line 110
    .line 111
    iget v14, v14, Lesx;->g:I

    .line 112
    .line 113
    sget-object v16, Lszc;->a:Lszc;

    .line 114
    .line 115
    move/from16 p1, v4

    .line 116
    .line 117
    iget-object v4, v12, Letd;->c:Lesx;

    .line 118
    .line 119
    if-nez v4, :cond_5

    .line 120
    .line 121
    sget-object v4, Lesx;->a:Lesx;

    .line 122
    .line 123
    :cond_5
    const/16 v20, 0x6

    .line 124
    .line 125
    const-string v5, "getKeyboardConfiguration(...)"

    .line 126
    .line 127
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    invoke-static {v4}, Lvki;->aW(Lesx;)Lszc;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    invoke-virtual {v10, v4}, Llhc;->Q(Lszc;)Ltjz;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    invoke-virtual {v4}, Ltjz;->h()Z

    .line 139
    .line 140
    .line 141
    move-result v4

    .line 142
    iget v5, v12, Letd;->d:I

    .line 143
    .line 144
    invoke-static {v5}, La;->ba(I)I

    .line 145
    .line 146
    .line 147
    move-result v10

    .line 148
    if-eqz v10, :cond_6

    .line 149
    .line 150
    if-ne v10, v6, :cond_6

    .line 151
    .line 152
    move v14, v6

    .line 153
    goto :goto_1

    .line 154
    :cond_6
    if-eqz v4, :cond_8

    .line 155
    .line 156
    invoke-static {v14}, Lvki;->bd(I)Z

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    if-eqz v4, :cond_7

    .line 161
    .line 162
    move/from16 v14, v20

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_7
    invoke-static {v14}, Lvki;->bc(I)Z

    .line 166
    .line 167
    .line 168
    move-result v4

    .line 169
    if-eqz v4, :cond_8

    .line 170
    .line 171
    move/from16 v14, p1

    .line 172
    .line 173
    goto :goto_1

    .line 174
    :cond_8
    invoke-static {v5}, La;->ba(I)I

    .line 175
    .line 176
    .line 177
    move-result v4

    .line 178
    if-nez v4, :cond_9

    .line 179
    .line 180
    move v14, v8

    .line 181
    goto :goto_1

    .line 182
    :cond_9
    move v14, v4

    .line 183
    :goto_1
    iget-object v3, v3, Llhc;->a:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast v3, Luci;

    .line 186
    .line 187
    iget-object v4, v3, Luci;->a:Ljava/lang/Object;

    .line 188
    .line 189
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    move-object/from16 v16, v4

    .line 194
    .line 195
    check-cast v16, Lssp;

    .line 196
    .line 197
    iget-object v3, v3, Luci;->b:Ljava/lang/Object;

    .line 198
    .line 199
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    move-object/from16 v17, v3

    .line 204
    .line 205
    check-cast v17, Ltkn;

    .line 206
    .line 207
    new-instance v18, Lvki;

    .line 208
    .line 209
    invoke-direct/range {v18 .. v18}, Ljava/lang/Object;-><init>()V

    .line 210
    .line 211
    .line 212
    invoke-static {}, Lnqj;->c()Lycf;

    .line 213
    .line 214
    .line 215
    move-result-object v19

    .line 216
    new-instance v10, Lssm;

    .line 217
    .line 218
    invoke-direct/range {v10 .. v19}, Lssm;-><init>(Ljava/util/Locale;Letd;Ltev;IZLssp;Ltkn;Lvki;Ljava/util/concurrent/Executor;)V

    .line 219
    .line 220
    .line 221
    iput-object v10, v2, Ltfz;->q:Lssm;

    .line 222
    .line 223
    goto :goto_2

    .line 224
    :cond_a
    move/from16 p1, v4

    .line 225
    .line 226
    const/16 v20, 0x6

    .line 227
    .line 228
    :goto_2
    iget-object v3, v7, Lspx;->a:Lkxw;

    .line 229
    .line 230
    invoke-static {v3}, Lswf;->f(Lkxw;)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    iget-object v5, v3, Lkxw;->c:Laaxu;

    .line 235
    .line 236
    invoke-interface {v5}, Laaxu;->size()I

    .line 237
    .line 238
    .line 239
    move-result v5

    .line 240
    if-eq v5, v8, :cond_b

    .line 241
    .line 242
    sget-object v5, Ltfz;->a:Lxhg;

    .line 243
    .line 244
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object v5

    .line 248
    check-cast v5, Lxhd;

    .line 249
    .line 250
    const/16 v10, 0x391

    .line 251
    .line 252
    const-string v11, "OrationEventProcessor.java"

    .line 253
    .line 254
    const-string v12, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    .line 255
    .line 256
    const-string v13, "getResultAlternatives"

    .line 257
    .line 258
    invoke-interface {v5, v12, v13, v10, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 259
    .line 260
    .line 261
    move-result-object v5

    .line 262
    check-cast v5, Lxhd;

    .line 263
    .line 264
    iget-object v10, v3, Lkxw;->c:Laaxu;

    .line 265
    .line 266
    invoke-interface {v10}, Laaxu;->size()I

    .line 267
    .line 268
    .line 269
    move-result v10

    .line 270
    int-to-long v10, v10

    .line 271
    new-instance v12, Luug;

    .line 272
    .line 273
    invoke-direct {v12, v10, v11}, Luug;-><init>(J)V

    .line 274
    .line 275
    .line 276
    const-string v10, "#getResultAlternatives: there should be exactly one span in dictated text, but got %s [SD]"

    .line 277
    .line 278
    invoke-interface {v5, v10, v12}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 279
    .line 280
    .line 281
    sget-object v5, Lxed;->a:Lwyx;

    .line 282
    .line 283
    goto :goto_3

    .line 284
    :cond_b
    iget-object v5, v3, Lkxw;->c:Laaxu;

    .line 285
    .line 286
    invoke-interface {v5, v9}, Laaxu;->get(I)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    check-cast v5, Labib;

    .line 291
    .line 292
    iget v5, v5, Labib;->b:I

    .line 293
    .line 294
    and-int/lit8 v5, v5, 0x20

    .line 295
    .line 296
    if-eqz v5, :cond_d

    .line 297
    .line 298
    iget-object v5, v3, Lkxw;->c:Laaxu;

    .line 299
    .line 300
    invoke-interface {v5, v9}, Laaxu;->get(I)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v5

    .line 304
    check-cast v5, Labib;

    .line 305
    .line 306
    iget-object v5, v5, Labib;->i:Labhw;

    .line 307
    .line 308
    if-nez v5, :cond_c

    .line 309
    .line 310
    sget-object v5, Labhw;->a:Labhw;

    .line 311
    .line 312
    :cond_c
    iget-object v5, v5, Labhw;->c:Laaxu;

    .line 313
    .line 314
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 315
    .line 316
    .line 317
    move-result-object v5

    .line 318
    goto :goto_3

    .line 319
    :cond_d
    sget-object v5, Lxed;->a:Lwyx;

    .line 320
    .line 321
    :goto_3
    invoke-static {v3}, Lswf;->g(Lkxw;)Z

    .line 322
    .line 323
    .line 324
    move-result v3

    .line 325
    if-nez v3, :cond_f

    .line 326
    .line 327
    iget-object v10, v2, Ltfz;->o:Ltka;

    .line 328
    .line 329
    iget-object v11, v2, Ltfz;->e:Ltad;

    .line 330
    .line 331
    invoke-interface {v11}, Ltad;->a()Lkyi;

    .line 332
    .line 333
    .line 334
    move-result-object v11

    .line 335
    invoke-virtual {v10, v11}, Ltka;->a(Lkyi;)Z

    .line 336
    .line 337
    .line 338
    move-result v10

    .line 339
    if-eqz v10, :cond_f

    .line 340
    .line 341
    iget-object v10, v2, Ltfz;->g:Ljava/util/Locale;

    .line 342
    .line 343
    sget-object v11, Ltfq;->a:Lwze;

    .line 344
    .line 345
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 346
    .line 347
    .line 348
    move-result v11

    .line 349
    if-nez v11, :cond_f

    .line 350
    .line 351
    invoke-virtual {v4, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v11

    .line 355
    invoke-virtual {v11}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v11

    .line 359
    sget-object v12, Ltfq;->a:Lwze;

    .line 360
    .line 361
    invoke-virtual {v10}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object v10

    .line 365
    sget-object v13, Lxed;->a:Lwyx;

    .line 366
    .line 367
    invoke-virtual {v12, v10, v13}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object v10

    .line 371
    check-cast v10, Lwyx;

    .line 372
    .line 373
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 374
    .line 375
    .line 376
    move-result v12

    .line 377
    move v13, v9

    .line 378
    :goto_4
    if-ge v13, v12, :cond_f

    .line 379
    .line 380
    invoke-interface {v10, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v14

    .line 384
    check-cast v14, Ljava/lang/String;

    .line 385
    .line 386
    invoke-virtual {v14, v11}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 387
    .line 388
    .line 389
    move-result v14

    .line 390
    add-int/lit8 v13, v13, 0x1

    .line 391
    .line 392
    if-eqz v14, :cond_e

    .line 393
    .line 394
    sget-object v2, Lybx;->a:Lycb;

    .line 395
    .line 396
    goto/16 :goto_d

    .line 397
    .line 398
    :cond_e
    goto :goto_4

    .line 399
    :cond_f
    iget-object v10, v2, Ltfz;->g:Ljava/util/Locale;

    .line 400
    .line 401
    invoke-static {v10}, Lvki;->aS(Ljava/util/Locale;)Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v11

    .line 405
    const-string v12, "zh-TW"

    .line 406
    .line 407
    invoke-virtual {v11, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 408
    .line 409
    .line 410
    move-result v11

    .line 411
    const/16 v12, 0xb

    .line 412
    .line 413
    const-string v13, "<this>"

    .line 414
    .line 415
    const/16 v14, 0xc

    .line 416
    .line 417
    if-eqz v11, :cond_15

    .line 418
    .line 419
    invoke-static {v4, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    new-instance v6, Ljava/lang/StringBuilder;

    .line 423
    .line 424
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 425
    .line 426
    .line 427
    move-result v10

    .line 428
    invoke-direct {v6, v10}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 429
    .line 430
    .line 431
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 432
    .line 433
    .line 434
    move-result v10

    .line 435
    move v11, v9

    .line 436
    move v13, v11

    .line 437
    move v15, v13

    .line 438
    :goto_5
    if-ge v11, v10, :cond_14

    .line 439
    .line 440
    move/from16 v16, v8

    .line 441
    .line 442
    invoke-virtual {v4, v11}, Ljava/lang/String;->codePointAt(I)I

    .line 443
    .line 444
    .line 445
    move-result v8

    .line 446
    invoke-static {v8}, Ljava/lang/Character;->isSpaceChar(I)Z

    .line 447
    .line 448
    .line 449
    move-result v17

    .line 450
    if-eqz v17, :cond_10

    .line 451
    .line 452
    if-nez v13, :cond_13

    .line 453
    .line 454
    :cond_10
    invoke-static {v8}, Ljava/lang/Character;->isSpaceChar(I)Z

    .line 455
    .line 456
    .line 457
    move-result v17

    .line 458
    if-eqz v17, :cond_11

    .line 459
    .line 460
    if-nez v13, :cond_11

    .line 461
    .line 462
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->appendCodePoint(I)Ljava/lang/StringBuilder;

    .line 463
    .line 464
    .line 465
    add-int/lit8 v15, v15, 0x1

    .line 466
    .line 467
    goto :goto_6

    .line 468
    :cond_11
    invoke-static {v8}, Ljava/lang/Character;->isIdeographic(I)Z

    .line 469
    .line 470
    .line 471
    move-result v13

    .line 472
    if-eqz v13, :cond_12

    .line 473
    .line 474
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->length()I

    .line 475
    .line 476
    .line 477
    move-result v13

    .line 478
    sub-int/2addr v13, v15

    .line 479
    invoke-virtual {v6, v13}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 480
    .line 481
    .line 482
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->appendCodePoint(I)Ljava/lang/StringBuilder;

    .line 483
    .line 484
    .line 485
    move v15, v9

    .line 486
    move/from16 v13, v16

    .line 487
    .line 488
    goto :goto_6

    .line 489
    :cond_12
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->appendCodePoint(I)Ljava/lang/StringBuilder;

    .line 490
    .line 491
    .line 492
    move v13, v9

    .line 493
    move v15, v13

    .line 494
    :cond_13
    :goto_6
    add-int/lit8 v11, v11, 0x1

    .line 495
    .line 496
    move/from16 v8, v16

    .line 497
    .line 498
    goto :goto_5

    .line 499
    :cond_14
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 500
    .line 501
    .line 502
    move-result-object v4

    .line 503
    goto/16 :goto_b

    .line 504
    .line 505
    :cond_15
    move/from16 v16, v8

    .line 506
    .line 507
    invoke-static {v10}, Lvki;->aS(Ljava/util/Locale;)Ljava/lang/String;

    .line 508
    .line 509
    .line 510
    move-result-object v8

    .line 511
    const-string v10, "hi-IN"

    .line 512
    .line 513
    invoke-virtual {v8, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 514
    .line 515
    .line 516
    move-result v8

    .line 517
    if-eqz v8, :cond_19

    .line 518
    .line 519
    invoke-static {v4, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 520
    .line 521
    .line 522
    const/16 v8, 0xf

    .line 523
    .line 524
    new-array v8, v8, [Lactk;

    .line 525
    .line 526
    new-instance v10, Lactk;

    .line 527
    .line 528
    const-string v11, "\u090f\u092c\u0940"

    .line 529
    .line 530
    const-string v13, "\u0905\u092d\u0940"

    .line 531
    .line 532
    invoke-direct {v10, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 533
    .line 534
    .line 535
    aput-object v10, v8, v9

    .line 536
    .line 537
    new-instance v10, Lactk;

    .line 538
    .line 539
    const-string v11, "\u091a\u0939\u0924\u093e"

    .line 540
    .line 541
    const-string v13, "\u091a\u093e\u0939\u0924\u093e"

    .line 542
    .line 543
    invoke-direct {v10, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 544
    .line 545
    .line 546
    aput-object v10, v8, v16

    .line 547
    .line 548
    new-instance v10, Lactk;

    .line 549
    .line 550
    const-string v11, "\u091a\u0939\u0924\u0947"

    .line 551
    .line 552
    const-string v13, "\u091a\u093e\u0939\u0924\u0947"

    .line 553
    .line 554
    invoke-direct {v10, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 555
    .line 556
    .line 557
    const/4 v11, 0x2

    .line 558
    aput-object v10, v8, v11

    .line 559
    .line 560
    new-instance v10, Lactk;

    .line 561
    .line 562
    const-string v11, "\u091c\u0942\u0926\u0935"

    .line 563
    .line 564
    const-string v13, "\u091c\u0941\u095c\u093e\u0935"

    .line 565
    .line 566
    invoke-direct {v10, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 567
    .line 568
    .line 569
    aput-object v10, v8, v6

    .line 570
    .line 571
    new-instance v6, Lactk;

    .line 572
    .line 573
    const-string v10, "\u091f\u0947\u0930\u093e"

    .line 574
    .line 575
    const-string v11, "\u0924\u0947\u0930\u093e"

    .line 576
    .line 577
    invoke-direct {v6, v10, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 578
    .line 579
    .line 580
    const/4 v10, 0x4

    .line 581
    aput-object v6, v8, v10

    .line 582
    .line 583
    new-instance v6, Lactk;

    .line 584
    .line 585
    const-string v11, "\u091f\u094b"

    .line 586
    .line 587
    const-string v13, "\u0924\u094b"

    .line 588
    .line 589
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 590
    .line 591
    .line 592
    const/4 v11, 0x5

    .line 593
    aput-object v6, v8, v11

    .line 594
    .line 595
    new-instance v6, Lactk;

    .line 596
    .line 597
    const-string v11, "\u0924\u0928\u0926\u0941\u0930\u0941\u0938\u094d\u091f"

    .line 598
    .line 599
    const-string v13, "\u0924\u0902\u0926\u0941\u0930\u0941\u0938\u094d\u0924"

    .line 600
    .line 601
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 602
    .line 603
    .line 604
    aput-object v6, v8, v20

    .line 605
    .line 606
    new-instance v6, Lactk;

    .line 607
    .line 608
    const-string v11, "\u092a\u0947\u0921"

    .line 609
    .line 610
    const-string v13, "\u092a\u0947\u0921\u093c"

    .line 611
    .line 612
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 613
    .line 614
    .line 615
    const/4 v11, 0x7

    .line 616
    aput-object v6, v8, v11

    .line 617
    .line 618
    new-instance v6, Lactk;

    .line 619
    .line 620
    const-string v11, "\u092a\u094d\u0930\u0924\u092f\u0947\u0915"

    .line 621
    .line 622
    const-string v13, "\u092a\u094d\u0930\u0924\u094d\u092f\u0947\u0915"

    .line 623
    .line 624
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 625
    .line 626
    .line 627
    aput-object v6, v8, p1

    .line 628
    .line 629
    new-instance v6, Lactk;

    .line 630
    .line 631
    const-string v11, "\u092e\u0948\u0928"

    .line 632
    .line 633
    const-string v13, "\u092e\u0948\u0902"

    .line 634
    .line 635
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 636
    .line 637
    .line 638
    const/16 v11, 0x9

    .line 639
    .line 640
    aput-object v6, v8, v11

    .line 641
    .line 642
    new-instance v6, Lactk;

    .line 643
    .line 644
    const-string v11, "\u092f\u093e\u0939"

    .line 645
    .line 646
    const-string v13, "\u092f\u0939"

    .line 647
    .line 648
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 649
    .line 650
    .line 651
    const/16 v11, 0xa

    .line 652
    .line 653
    aput-object v6, v8, v11

    .line 654
    .line 655
    new-instance v6, Lactk;

    .line 656
    .line 657
    const-string v11, "\u092f\u093e\u0939\u0940\u0928"

    .line 658
    .line 659
    const-string v13, "\u092f\u0939\u0940\u0902"

    .line 660
    .line 661
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 662
    .line 663
    .line 664
    aput-object v6, v8, v12

    .line 665
    .line 666
    new-instance v6, Lactk;

    .line 667
    .line 668
    const-string v11, "\u0932\u0949\u0917"

    .line 669
    .line 670
    const-string v13, "\u0932\u094b\u0917"

    .line 671
    .line 672
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 673
    .line 674
    .line 675
    aput-object v6, v8, v14

    .line 676
    .line 677
    new-instance v6, Lactk;

    .line 678
    .line 679
    const-string v11, "\u0939\u0928"

    .line 680
    .line 681
    const-string v13, "\u0939\u093e\u0901"

    .line 682
    .line 683
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 684
    .line 685
    .line 686
    const/16 v11, 0xd

    .line 687
    .line 688
    aput-object v6, v8, v11

    .line 689
    .line 690
    new-instance v6, Lactk;

    .line 691
    .line 692
    const-string v11, "\u0939\u0941\u0902"

    .line 693
    .line 694
    const-string v13, "\u0939\u0942\u0901"

    .line 695
    .line 696
    invoke-direct {v6, v11, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 697
    .line 698
    .line 699
    const/16 v11, 0xe

    .line 700
    .line 701
    aput-object v6, v8, v11

    .line 702
    .line 703
    invoke-static {v8}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 704
    .line 705
    .line 706
    move-result-object v6

    .line 707
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 708
    .line 709
    .line 710
    move-result-object v6

    .line 711
    :goto_7
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 712
    .line 713
    .line 714
    move-result v8

    .line 715
    if-eqz v8, :cond_19

    .line 716
    .line 717
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 718
    .line 719
    .line 720
    move-result-object v8

    .line 721
    check-cast v8, Lactk;

    .line 722
    .line 723
    iget-object v11, v8, Lactk;->a:Ljava/lang/Object;

    .line 724
    .line 725
    check-cast v11, Ljava/lang/String;

    .line 726
    .line 727
    iget-object v8, v8, Lactk;->b:Ljava/lang/Object;

    .line 728
    .line 729
    check-cast v8, Ljava/lang/String;

    .line 730
    .line 731
    new-instance v13, Laday;

    .line 732
    .line 733
    const-string v15, "(?:(^|\\s))("

    .line 734
    .line 735
    const-string v9, ")(?:(\\s|$))"

    .line 736
    .line 737
    invoke-static {v11, v15, v9}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 738
    .line 739
    .line 740
    move-result-object v9

    .line 741
    invoke-direct {v13, v9}, Laday;-><init>(Ljava/lang/String;)V

    .line 742
    .line 743
    .line 744
    new-instance v9, Lrml;

    .line 745
    .line 746
    const/4 v15, 0x0

    .line 747
    invoke-direct {v9, v11, v8, v10, v15}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 748
    .line 749
    .line 750
    const-string v8, "input"

    .line 751
    .line 752
    invoke-static {v4, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 753
    .line 754
    .line 755
    invoke-virtual {v13, v4}, Laday;->f(Ljava/lang/CharSequence;)Ladas;

    .line 756
    .line 757
    .line 758
    move-result-object v8

    .line 759
    if-nez v8, :cond_16

    .line 760
    .line 761
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 762
    .line 763
    .line 764
    move-result-object v4

    .line 765
    goto :goto_a

    .line 766
    :cond_16
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 767
    .line 768
    .line 769
    move-result v11

    .line 770
    new-instance v13, Ljava/lang/StringBuilder;

    .line 771
    .line 772
    invoke-direct {v13, v11}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 773
    .line 774
    .line 775
    const/4 v15, 0x0

    .line 776
    :goto_8
    invoke-interface {v8}, Ladas;->c()Laczp;

    .line 777
    .line 778
    .line 779
    move-result-object v17

    .line 780
    invoke-virtual/range {v17 .. v17}, Laczp;->d()Ljava/lang/Integer;

    .line 781
    .line 782
    .line 783
    move-result-object v17

    .line 784
    invoke-virtual/range {v17 .. v17}, Ljava/lang/Integer;->intValue()I

    .line 785
    .line 786
    .line 787
    move-result v10

    .line 788
    invoke-virtual {v13, v4, v15, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 789
    .line 790
    .line 791
    invoke-interface {v9, v8}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    move-result-object v10

    .line 795
    invoke-virtual {v13, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 796
    .line 797
    .line 798
    invoke-interface {v8}, Ladas;->c()Laczp;

    .line 799
    .line 800
    .line 801
    move-result-object v10

    .line 802
    invoke-virtual {v10}, Laczp;->c()Ljava/lang/Integer;

    .line 803
    .line 804
    .line 805
    move-result-object v10

    .line 806
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 807
    .line 808
    .line 809
    move-result v10

    .line 810
    add-int/lit8 v15, v10, 0x1

    .line 811
    .line 812
    invoke-interface {v8}, Ladas;->d()Ladas;

    .line 813
    .line 814
    .line 815
    move-result-object v8

    .line 816
    if-ge v15, v11, :cond_18

    .line 817
    .line 818
    if-nez v8, :cond_17

    .line 819
    .line 820
    invoke-virtual {v13, v4, v15, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 821
    .line 822
    .line 823
    goto :goto_9

    .line 824
    :cond_17
    goto :goto_8

    .line 825
    :cond_18
    :goto_9
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 826
    .line 827
    .line 828
    move-result-object v4

    .line 829
    :goto_a
    const/4 v10, 0x4

    .line 830
    goto :goto_7

    .line 831
    :cond_19
    :goto_b
    iget-object v6, v2, Ltfz;->v:Lvon;

    .line 832
    .line 833
    invoke-virtual {v6}, Lvon;->g()Z

    .line 834
    .line 835
    .line 836
    move-result v6

    .line 837
    if-eqz v6, :cond_1a

    .line 838
    .line 839
    const-string v6, "[,.!?]"

    .line 840
    .line 841
    const-string v8, ""

    .line 842
    .line 843
    invoke-virtual {v4, v6, v8}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 844
    .line 845
    .line 846
    move-result-object v6

    .line 847
    goto :goto_c

    .line 848
    :cond_1a
    move-object v6, v4

    .line 849
    :goto_c
    iget-object v8, v2, Ltfz;->j:Lsta;

    .line 850
    .line 851
    invoke-virtual {v2}, Ltfz;->c()Lssy;

    .line 852
    .line 853
    .line 854
    move-result-object v9

    .line 855
    invoke-interface {v8, v6, v9, v3}, Lsta;->b(Ljava/lang/String;Lssy;Z)Lycb;

    .line 856
    .line 857
    .line 858
    move-result-object v6

    .line 859
    invoke-static {v6}, Lybv;->v(Lycb;)Lybv;

    .line 860
    .line 861
    .line 862
    move-result-object v9

    .line 863
    if-eqz v3, :cond_1b

    .line 864
    .line 865
    iget-object v3, v2, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 866
    .line 867
    sget-object v6, Ltfy;->c:Ltfy;

    .line 868
    .line 869
    invoke-virtual {v3, v6}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 870
    .line 871
    .line 872
    new-instance v3, Lgaa;

    .line 873
    .line 874
    const/16 v8, 0xb

    .line 875
    .line 876
    move-object v6, v5

    .line 877
    move-object v5, v4

    .line 878
    move-object v4, v2

    .line 879
    invoke-direct/range {v3 .. v8}, Lgaa;-><init>(Ltfz;Ljava/lang/String;Lwyx;Lspx;I)V

    .line 880
    .line 881
    .line 882
    iget-object v2, v4, Ltfz;->i:Lycf;

    .line 883
    .line 884
    invoke-virtual {v9, v3, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 885
    .line 886
    .line 887
    move-result-object v3

    .line 888
    new-instance v5, Lszs;

    .line 889
    .line 890
    invoke-direct {v5, v4, v12}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 891
    .line 892
    .line 893
    invoke-virtual {v3, v5, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 894
    .line 895
    .line 896
    move-result-object v3

    .line 897
    new-instance v5, Lszs;

    .line 898
    .line 899
    invoke-direct {v5, v4, v14}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 900
    .line 901
    .line 902
    invoke-virtual {v3, v5, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 903
    .line 904
    .line 905
    move-result-object v2

    .line 906
    goto :goto_d

    .line 907
    :cond_1b
    move-object v6, v5

    .line 908
    move-object v5, v4

    .line 909
    move-object v4, v2

    .line 910
    iget-object v2, v4, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 911
    .line 912
    sget-object v3, Ltfy;->d:Ltfy;

    .line 913
    .line 914
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 915
    .line 916
    .line 917
    new-instance v3, Lgaa;

    .line 918
    .line 919
    const/16 v8, 0xa

    .line 920
    .line 921
    invoke-direct/range {v3 .. v8}, Lgaa;-><init>(Ltfz;Ljava/lang/String;Lwyx;Lspx;I)V

    .line 922
    .line 923
    .line 924
    iget-object v2, v4, Ltfz;->i:Lycf;

    .line 925
    .line 926
    invoke-virtual {v9, v3, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 927
    .line 928
    .line 929
    move-result-object v3

    .line 930
    new-instance v5, Lszs;

    .line 931
    .line 932
    invoke-direct {v5, v4, v14}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 933
    .line 934
    .line 935
    invoke-virtual {v3, v5, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 936
    .line 937
    .line 938
    move-result-object v2

    .line 939
    :goto_d
    iget-object v0, v0, Ltgg;->b:Ljava/util/concurrent/Executor;

    .line 940
    .line 941
    new-instance v3, Ltgh;

    .line 942
    .line 943
    const/4 v4, 0x0

    .line 944
    invoke-direct {v3, v1, v4}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 945
    .line 946
    .line 947
    invoke-static {v2, v3, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 948
    .line 949
    .line 950
    move-result-object v0

    .line 951
    goto :goto_e

    .line 952
    :cond_1c
    sget-object v0, Ltgj;->a:Lxhg;

    .line 953
    .line 954
    sget-object v0, Lybx;->a:Lycb;

    .line 955
    .line 956
    :goto_e
    return-object v0
.end method
