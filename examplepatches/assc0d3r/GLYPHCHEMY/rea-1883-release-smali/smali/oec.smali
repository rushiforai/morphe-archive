.class public final synthetic Loec;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Loee;

.field public final synthetic b:I


# direct methods
.method public synthetic constructor <init>(Loee;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loec;->a:Loee;

    .line 5
    .line 6
    iput p2, p0, Loec;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Loec;->a:Loee;

    .line 4
    .line 5
    iget-object v2, v1, Loee;->l:Ljava/lang/Object;

    .line 6
    .line 7
    move-object/from16 v3, p1

    .line 8
    .line 9
    check-cast v3, Lwyx;

    .line 10
    .line 11
    monitor-enter v2

    .line 12
    :try_start_0
    iget v4, v1, Loee;->m:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    iget v0, v0, Loec;->b:I

    .line 15
    .line 16
    if-ne v0, v4, :cond_16

    .line 17
    .line 18
    :try_start_1
    new-instance v0, Lwyy;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    new-instance v4, Lwza;

    .line 24
    .line 25
    const/4 v6, 0x4

    .line 26
    invoke-direct {v4, v6}, Lwza;-><init>(I)V

    .line 27
    .line 28
    .line 29
    new-instance v7, Lwza;

    .line 30
    .line 31
    invoke-direct {v7, v6}, Lwza;-><init>(I)V

    .line 32
    .line 33
    .line 34
    new-instance v8, Lwza;

    .line 35
    .line 36
    invoke-direct {v8, v6}, Lwza;-><init>(I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 40
    .line 41
    .line 42
    move-result v9

    .line 43
    const/4 v10, 0x0

    .line 44
    move v11, v10

    .line 45
    :goto_0
    const/4 v12, 0x1

    .line 46
    if-ge v11, v9, :cond_13

    .line 47
    .line 48
    invoke-interface {v3, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v13

    .line 52
    check-cast v13, Lwyx;

    .line 53
    .line 54
    invoke-virtual {v13}, Lwyx;->size()I

    .line 55
    .line 56
    .line 57
    move-result v14

    .line 58
    if-le v14, v12, :cond_12

    .line 59
    .line 60
    invoke-virtual {v13, v10}, Lwyx;->get(I)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v14

    .line 64
    check-cast v14, Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {v13}, Lwyx;->size()I

    .line 67
    .line 68
    .line 69
    move-result v15

    .line 70
    invoke-virtual {v13, v12, v15}, Lwyx;->c(II)Lwyx;

    .line 71
    .line 72
    .line 73
    move-result-object v15

    .line 74
    invoke-static {v15}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 75
    .line 76
    .line 77
    move-result-object v15

    .line 78
    invoke-virtual {v0, v14, v15}, Lwyy;->c(Ljava/lang/Object;Ljava/lang/Iterable;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v13}, Lwyx;->size()I

    .line 82
    .line 83
    .line 84
    move-result v13

    .line 85
    if-eq v13, v6, :cond_3

    .line 86
    .line 87
    const/16 p0, 0x0

    .line 88
    .line 89
    const/4 v5, 0x7

    .line 90
    if-eq v13, v5, :cond_2

    .line 91
    .line 92
    const/16 v5, 0x13

    .line 93
    .line 94
    if-eq v13, v5, :cond_1

    .line 95
    .line 96
    const/16 v5, 0x25

    .line 97
    .line 98
    if-eq v13, v5, :cond_0

    .line 99
    .line 100
    sget-object v5, Loel;->e:Loel;

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_0
    sget-object v5, Loel;->d:Loel;

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_1
    sget-object v5, Loel;->c:Loel;

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_2
    sget-object v5, Loel;->a:Loel;

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_3
    const/16 p0, 0x0

    .line 113
    .line 114
    sget-object v5, Loel;->b:Loel;

    .line 115
    .line 116
    :goto_1
    invoke-virtual {v4, v14, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    sget-object v13, Loel;->e:Loel;

    .line 120
    .line 121
    invoke-static {v5, v13}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    move-result v13

    .line 125
    if-nez v13, :cond_12

    .line 126
    .line 127
    new-instance v13, Lwza;

    .line 128
    .line 129
    invoke-direct {v13, v6}, Lwza;-><init>(I)V

    .line 130
    .line 131
    .line 132
    move v6, v10

    .line 133
    :goto_2
    invoke-virtual {v15}, Lwyx;->size()I

    .line 134
    .line 135
    .line 136
    move-result v10

    .line 137
    if-ge v6, v10, :cond_11

    .line 138
    .line 139
    sget-object v10, Loee;->e:Lwze;

    .line 140
    .line 141
    invoke-virtual {v10, v14}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v10

    .line 145
    check-cast v10, Lwyx;

    .line 146
    .line 147
    if-eqz v10, :cond_4

    .line 148
    .line 149
    invoke-virtual {v10}, Lwyx;->size()I

    .line 150
    .line 151
    .line 152
    move-result v12

    .line 153
    move-object/from16 v17, v0

    .line 154
    .line 155
    invoke-virtual {v15}, Lwyx;->size()I

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-ne v12, v0, :cond_5

    .line 160
    .line 161
    invoke-virtual {v10, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Loer;

    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_4
    move-object/from16 v17, v0

    .line 169
    .line 170
    :cond_5
    add-int/lit8 v0, v6, 0x1

    .line 171
    .line 172
    invoke-virtual {v5}, Loel;->ordinal()I

    .line 173
    .line 174
    .line 175
    move-result v10

    .line 176
    if-eqz v10, :cond_e

    .line 177
    .line 178
    const/4 v12, 0x1

    .line 179
    if-eq v10, v12, :cond_c

    .line 180
    .line 181
    const/16 v19, 0x6

    .line 182
    .line 183
    move/from16 v16, v12

    .line 184
    .line 185
    const/4 v12, 0x2

    .line 186
    if-eq v10, v12, :cond_9

    .line 187
    .line 188
    const/4 v12, 0x3

    .line 189
    if-eq v10, v12, :cond_6

    .line 190
    .line 191
    move-object/from16 v0, p0

    .line 192
    .line 193
    :goto_3
    move-object/from16 v23, v3

    .line 194
    .line 195
    goto/16 :goto_4

    .line 196
    .line 197
    :cond_6
    const-string v10, "EmojiVariantDataProvider.java"

    .line 198
    .line 199
    div-int/lit8 v20, v6, 0xc

    .line 200
    .line 201
    add-int/lit8 v20, v20, 0x1

    .line 202
    .line 203
    rem-int/lit8 v0, v0, 0x6

    .line 204
    .line 205
    if-eqz v0, :cond_7

    .line 206
    .line 207
    move/from16 v19, v0

    .line 208
    .line 209
    :cond_7
    div-int/lit8 v0, v6, 0x6

    .line 210
    .line 211
    const/16 v18, 0x2

    .line 212
    .line 213
    rem-int/lit8 v0, v0, 0x2

    .line 214
    .line 215
    const/16 v16, 0x1

    .line 216
    .line 217
    add-int/lit8 v0, v0, 0x1

    .line 218
    .line 219
    invoke-static/range {v19 .. v19}, La;->ay(I)I

    .line 220
    .line 221
    .line 222
    move-result v19

    .line 223
    invoke-static/range {v20 .. v20}, La;->av(I)I

    .line 224
    .line 225
    .line 226
    move-result v20

    .line 227
    invoke-static {v0}, La;->at(I)I

    .line 228
    .line 229
    .line 230
    move-result v0

    .line 231
    if-eqz v19, :cond_8

    .line 232
    .line 233
    if-eqz v20, :cond_8

    .line 234
    .line 235
    if-eqz v0, :cond_8

    .line 236
    .line 237
    sget-object v10, Loer;->a:Loer;

    .line 238
    .line 239
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 240
    .line 241
    .line 242
    move-result-object v10

    .line 243
    sget-object v21, Loeq;->a:Loeq;

    .line 244
    .line 245
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 246
    .line 247
    .line 248
    move-result-object v12

    .line 249
    invoke-virtual {v12}, Laawz;->O()V

    .line 250
    .line 251
    .line 252
    move/from16 v22, v0

    .line 253
    .line 254
    iget-object v0, v12, Laawz;->b:Laaxe;

    .line 255
    .line 256
    check-cast v0, Loeq;

    .line 257
    .line 258
    add-int/lit8 v19, v19, -0x1

    .line 259
    .line 260
    move-object/from16 v23, v3

    .line 261
    .line 262
    invoke-static/range {v19 .. v19}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    iput-object v3, v0, Loeq;->c:Ljava/lang/Object;

    .line 267
    .line 268
    const/4 v3, 0x1

    .line 269
    iput v3, v0, Loeq;->b:I

    .line 270
    .line 271
    invoke-virtual {v10, v12}, Laawz;->bT(Laawz;)V

    .line 272
    .line 273
    .line 274
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    invoke-virtual {v0}, Laawz;->O()V

    .line 279
    .line 280
    .line 281
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 282
    .line 283
    check-cast v3, Loeq;

    .line 284
    .line 285
    add-int/lit8 v20, v20, -0x1

    .line 286
    .line 287
    invoke-static/range {v20 .. v20}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 288
    .line 289
    .line 290
    move-result-object v12

    .line 291
    iput-object v12, v3, Loeq;->c:Ljava/lang/Object;

    .line 292
    .line 293
    const/4 v12, 0x2

    .line 294
    iput v12, v3, Loeq;->b:I

    .line 295
    .line 296
    invoke-virtual {v10, v0}, Laawz;->bT(Laawz;)V

    .line 297
    .line 298
    .line 299
    invoke-virtual/range {v21 .. v21}, Laaxe;->n()Laawz;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    invoke-virtual {v0}, Laawz;->O()V

    .line 304
    .line 305
    .line 306
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 307
    .line 308
    check-cast v3, Loeq;

    .line 309
    .line 310
    add-int/lit8 v12, v22, -0x1

    .line 311
    .line 312
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 313
    .line 314
    .line 315
    move-result-object v12

    .line 316
    iput-object v12, v3, Loeq;->c:Ljava/lang/Object;

    .line 317
    .line 318
    const/4 v12, 0x3

    .line 319
    iput v12, v3, Loeq;->b:I

    .line 320
    .line 321
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    check-cast v0, Loeq;

    .line 326
    .line 327
    invoke-virtual {v10, v0}, Laawz;->ax(Loeq;)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 331
    .line 332
    .line 333
    move-result-object v0

    .line 334
    check-cast v0, Loer;

    .line 335
    .line 336
    :goto_4
    move-object/from16 v20, v5

    .line 337
    .line 338
    goto/16 :goto_6

    .line 339
    .line 340
    :cond_8
    move-object/from16 v23, v3

    .line 341
    .line 342
    sget-object v0, Loee;->a:Lxhg;

    .line 343
    .line 344
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    check-cast v0, Lxhd;

    .line 349
    .line 350
    const-string v3, "com/google/android/libraries/inputmethod/emoji/data/EmojiVariantDataProvider"

    .line 351
    .line 352
    const-string v12, "getModifierSetsForSkintoneAndGenderDirectionalEmoji"

    .line 353
    .line 354
    move-object/from16 v20, v5

    .line 355
    .line 356
    const/16 v5, 0x207

    .line 357
    .line 358
    invoke-interface {v0, v3, v12, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    check-cast v0, Lxhd;

    .line 363
    .line 364
    const-string v3, "getModifierSetsForSkintoneAndGenderDirectionalEmoji(): modifier(s) not available."

    .line 365
    .line 366
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    goto/16 :goto_5

    .line 370
    .line 371
    :cond_9
    move-object/from16 v23, v3

    .line 372
    .line 373
    move-object/from16 v20, v5

    .line 374
    .line 375
    const-string v3, "EmojiVariantDataProvider.java"

    .line 376
    .line 377
    div-int/lit8 v5, v6, 0x6

    .line 378
    .line 379
    const/16 v16, 0x1

    .line 380
    .line 381
    add-int/lit8 v5, v5, 0x1

    .line 382
    .line 383
    rem-int/lit8 v0, v0, 0x6

    .line 384
    .line 385
    if-eqz v0, :cond_a

    .line 386
    .line 387
    move/from16 v19, v0

    .line 388
    .line 389
    :cond_a
    invoke-static/range {v19 .. v19}, La;->ay(I)I

    .line 390
    .line 391
    .line 392
    move-result v0

    .line 393
    invoke-static {v5}, La;->av(I)I

    .line 394
    .line 395
    .line 396
    move-result v5

    .line 397
    if-eqz v0, :cond_b

    .line 398
    .line 399
    if-eqz v5, :cond_b

    .line 400
    .line 401
    sget-object v3, Loer;->a:Loer;

    .line 402
    .line 403
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 404
    .line 405
    .line 406
    move-result-object v3

    .line 407
    sget-object v10, Loeq;->a:Loeq;

    .line 408
    .line 409
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 410
    .line 411
    .line 412
    move-result-object v12

    .line 413
    invoke-virtual {v12}, Laawz;->O()V

    .line 414
    .line 415
    .line 416
    move/from16 v19, v0

    .line 417
    .line 418
    iget-object v0, v12, Laawz;->b:Laaxe;

    .line 419
    .line 420
    check-cast v0, Loeq;

    .line 421
    .line 422
    add-int/lit8 v19, v19, -0x1

    .line 423
    .line 424
    move/from16 v21, v5

    .line 425
    .line 426
    invoke-static/range {v19 .. v19}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 427
    .line 428
    .line 429
    move-result-object v5

    .line 430
    iput-object v5, v0, Loeq;->c:Ljava/lang/Object;

    .line 431
    .line 432
    const/4 v5, 0x1

    .line 433
    iput v5, v0, Loeq;->b:I

    .line 434
    .line 435
    invoke-virtual {v3, v12}, Laawz;->bT(Laawz;)V

    .line 436
    .line 437
    .line 438
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 439
    .line 440
    .line 441
    move-result-object v0

    .line 442
    invoke-virtual {v0}, Laawz;->O()V

    .line 443
    .line 444
    .line 445
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 446
    .line 447
    check-cast v5, Loeq;

    .line 448
    .line 449
    add-int/lit8 v10, v21, -0x1

    .line 450
    .line 451
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 452
    .line 453
    .line 454
    move-result-object v10

    .line 455
    iput-object v10, v5, Loeq;->c:Ljava/lang/Object;

    .line 456
    .line 457
    const/4 v12, 0x2

    .line 458
    iput v12, v5, Loeq;->b:I

    .line 459
    .line 460
    invoke-virtual {v3, v0}, Laawz;->bT(Laawz;)V

    .line 461
    .line 462
    .line 463
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 464
    .line 465
    .line 466
    move-result-object v0

    .line 467
    check-cast v0, Loer;

    .line 468
    .line 469
    goto/16 :goto_6

    .line 470
    .line 471
    :cond_b
    sget-object v0, Loee;->a:Lxhg;

    .line 472
    .line 473
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 474
    .line 475
    .line 476
    move-result-object v0

    .line 477
    check-cast v0, Lxhd;

    .line 478
    .line 479
    const-string v5, "com/google/android/libraries/inputmethod/emoji/data/EmojiVariantDataProvider"

    .line 480
    .line 481
    const-string v10, "getModifierSetsForSkintoneAndGenderEmoji"

    .line 482
    .line 483
    const/16 v12, 0x1db

    .line 484
    .line 485
    invoke-interface {v0, v5, v10, v12, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 486
    .line 487
    .line 488
    move-result-object v0

    .line 489
    check-cast v0, Lxhd;

    .line 490
    .line 491
    const-string v3, "getModifierSetsForSkintoneAndGenderEmoji(): modifier(s) not available."

    .line 492
    .line 493
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    goto/16 :goto_5

    .line 497
    .line 498
    :cond_c
    move-object/from16 v23, v3

    .line 499
    .line 500
    move-object/from16 v20, v5

    .line 501
    .line 502
    const-string v3, "EmojiVariantDataProvider.java"

    .line 503
    .line 504
    invoke-static {v0}, La;->av(I)I

    .line 505
    .line 506
    .line 507
    move-result v0

    .line 508
    if-nez v0, :cond_d

    .line 509
    .line 510
    sget-object v0, Loee;->a:Lxhg;

    .line 511
    .line 512
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 513
    .line 514
    .line 515
    move-result-object v0

    .line 516
    check-cast v0, Lxhd;

    .line 517
    .line 518
    const-string v5, "com/google/android/libraries/inputmethod/emoji/data/EmojiVariantDataProvider"

    .line 519
    .line 520
    const-string v10, "getModifierSetsForGenderOnlyEmoji"

    .line 521
    .line 522
    const/16 v12, 0x1bc

    .line 523
    .line 524
    invoke-interface {v0, v5, v10, v12, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 525
    .line 526
    .line 527
    move-result-object v0

    .line 528
    check-cast v0, Lxhd;

    .line 529
    .line 530
    const-string v3, "getModifierSetsForGenderOnlyEmoji(): gender not available."

    .line 531
    .line 532
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    goto :goto_5

    .line 536
    :cond_d
    sget-object v3, Loer;->a:Loer;

    .line 537
    .line 538
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 539
    .line 540
    .line 541
    move-result-object v3

    .line 542
    sget-object v5, Loeq;->a:Loeq;

    .line 543
    .line 544
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 545
    .line 546
    .line 547
    move-result-object v5

    .line 548
    invoke-virtual {v5}, Laawz;->O()V

    .line 549
    .line 550
    .line 551
    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 552
    .line 553
    check-cast v10, Loeq;

    .line 554
    .line 555
    add-int/lit8 v0, v0, -0x1

    .line 556
    .line 557
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 558
    .line 559
    .line 560
    move-result-object v0

    .line 561
    iput-object v0, v10, Loeq;->c:Ljava/lang/Object;

    .line 562
    .line 563
    const/4 v12, 0x2

    .line 564
    iput v12, v10, Loeq;->b:I

    .line 565
    .line 566
    invoke-virtual {v3, v5}, Laawz;->bT(Laawz;)V

    .line 567
    .line 568
    .line 569
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    check-cast v0, Loer;

    .line 574
    .line 575
    goto :goto_6

    .line 576
    :cond_e
    move-object/from16 v23, v3

    .line 577
    .line 578
    move-object/from16 v20, v5

    .line 579
    .line 580
    const-string v3, "EmojiVariantDataProvider.java"

    .line 581
    .line 582
    invoke-static {v0}, La;->ay(I)I

    .line 583
    .line 584
    .line 585
    move-result v0

    .line 586
    if-nez v0, :cond_f

    .line 587
    .line 588
    sget-object v0, Loee;->a:Lxhg;

    .line 589
    .line 590
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    check-cast v0, Lxhd;

    .line 595
    .line 596
    const-string v5, "com/google/android/libraries/inputmethod/emoji/data/EmojiVariantDataProvider"

    .line 597
    .line 598
    const-string v10, "getModifierSetsForSkintoneOnlyEmoji"

    .line 599
    .line 600
    const/16 v12, 0x1b1

    .line 601
    .line 602
    invoke-interface {v0, v5, v10, v12, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    check-cast v0, Lxhd;

    .line 607
    .line 608
    const-string v3, "getModifierSetsForSkintoneOnlyEmoji(): skintone not available."

    .line 609
    .line 610
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 611
    .line 612
    .line 613
    :goto_5
    move-object/from16 v0, p0

    .line 614
    .line 615
    goto :goto_6

    .line 616
    :cond_f
    sget-object v3, Loer;->a:Loer;

    .line 617
    .line 618
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 619
    .line 620
    .line 621
    move-result-object v3

    .line 622
    sget-object v5, Loeq;->a:Loeq;

    .line 623
    .line 624
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 625
    .line 626
    .line 627
    move-result-object v5

    .line 628
    invoke-virtual {v5}, Laawz;->O()V

    .line 629
    .line 630
    .line 631
    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 632
    .line 633
    check-cast v10, Loeq;

    .line 634
    .line 635
    add-int/lit8 v0, v0, -0x1

    .line 636
    .line 637
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 638
    .line 639
    .line 640
    move-result-object v0

    .line 641
    iput-object v0, v10, Loeq;->c:Ljava/lang/Object;

    .line 642
    .line 643
    const/4 v12, 0x1

    .line 644
    iput v12, v10, Loeq;->b:I

    .line 645
    .line 646
    invoke-virtual {v3, v5}, Laawz;->bT(Laawz;)V

    .line 647
    .line 648
    .line 649
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 650
    .line 651
    .line 652
    move-result-object v0

    .line 653
    check-cast v0, Loer;

    .line 654
    .line 655
    :goto_6
    if-eqz v0, :cond_10

    .line 656
    .line 657
    invoke-virtual {v15, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    move-result-object v3

    .line 661
    check-cast v3, Ljava/lang/String;

    .line 662
    .line 663
    invoke-virtual {v7, v3, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 664
    .line 665
    .line 666
    invoke-virtual {v15, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    move-result-object v3

    .line 670
    check-cast v3, Ljava/lang/String;

    .line 671
    .line 672
    invoke-virtual {v13, v0, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 673
    .line 674
    .line 675
    :cond_10
    add-int/lit8 v6, v6, 0x1

    .line 676
    .line 677
    move-object/from16 v0, v17

    .line 678
    .line 679
    move-object/from16 v5, v20

    .line 680
    .line 681
    move-object/from16 v3, v23

    .line 682
    .line 683
    const/4 v12, 0x1

    .line 684
    goto/16 :goto_2

    .line 685
    .line 686
    :cond_11
    move-object/from16 v17, v0

    .line 687
    .line 688
    move-object/from16 v23, v3

    .line 689
    .line 690
    invoke-virtual {v13, v12}, Lwza;->f(Z)Lwze;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    new-instance v3, Loeb;

    .line 695
    .line 696
    invoke-direct {v3, v0}, Loeb;-><init>(Lwze;)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {v8, v14, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 700
    .line 701
    .line 702
    goto :goto_7

    .line 703
    :cond_12
    move-object/from16 v17, v0

    .line 704
    .line 705
    move-object/from16 v23, v3

    .line 706
    .line 707
    :goto_7
    add-int/lit8 v11, v11, 0x1

    .line 708
    .line 709
    move-object/from16 v0, v17

    .line 710
    .line 711
    move-object/from16 v3, v23

    .line 712
    .line 713
    const/4 v6, 0x4

    .line 714
    const/4 v10, 0x0

    .line 715
    goto/16 :goto_0

    .line 716
    .line 717
    :cond_13
    move-object/from16 v17, v0

    .line 718
    .line 719
    const/16 p0, 0x0

    .line 720
    .line 721
    invoke-virtual/range {v17 .. v17}, Lwyy;->a()Lwyz;

    .line 722
    .line 723
    .line 724
    move-result-object v0

    .line 725
    iget-object v3, v1, Loee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 726
    .line 727
    const/4 v12, 0x1

    .line 728
    invoke-virtual {v4, v12}, Lwza;->f(Z)Lwze;

    .line 729
    .line 730
    .line 731
    move-result-object v4

    .line 732
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 733
    .line 734
    .line 735
    iget-object v3, v1, Loee;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 736
    .line 737
    invoke-virtual {v3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 738
    .line 739
    .line 740
    iget-object v3, v0, Lwyz;->b:Lwyz;

    .line 741
    .line 742
    if-nez v3, :cond_15

    .line 743
    .line 744
    new-instance v3, Lwyy;

    .line 745
    .line 746
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 747
    .line 748
    .line 749
    invoke-virtual {v0}, Lwzu;->k()Lwyn;

    .line 750
    .line 751
    .line 752
    move-result-object v4

    .line 753
    invoke-virtual {v4}, Lwyn;->k()Lxfo;

    .line 754
    .line 755
    .line 756
    move-result-object v4

    .line 757
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 758
    .line 759
    .line 760
    move-result v5

    .line 761
    if-eqz v5, :cond_14

    .line 762
    .line 763
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 764
    .line 765
    .line 766
    move-result-object v5

    .line 767
    check-cast v5, Ljava/util/Map$Entry;

    .line 768
    .line 769
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 770
    .line 771
    .line 772
    move-result-object v6

    .line 773
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v5

    .line 777
    invoke-virtual {v3, v6, v5}, Lwyy;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 778
    .line 779
    .line 780
    goto :goto_8

    .line 781
    :cond_14
    invoke-virtual {v3}, Lwyy;->a()Lwyz;

    .line 782
    .line 783
    .line 784
    move-result-object v3

    .line 785
    iput-object v0, v3, Lwyz;->b:Lwyz;

    .line 786
    .line 787
    iput-object v3, v0, Lwyz;->b:Lwyz;

    .line 788
    .line 789
    :cond_15
    invoke-static {v3}, Lwyz;->g(Lxdk;)Lwyz;

    .line 790
    .line 791
    .line 792
    move-result-object v0

    .line 793
    iget-object v3, v1, Loee;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 794
    .line 795
    invoke-virtual {v3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 796
    .line 797
    .line 798
    iget-object v0, v1, Loee;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 799
    .line 800
    const/4 v12, 0x1

    .line 801
    invoke-virtual {v7, v12}, Lwza;->f(Z)Lwze;

    .line 802
    .line 803
    .line 804
    move-result-object v3

    .line 805
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 806
    .line 807
    .line 808
    iget-object v0, v1, Loee;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 809
    .line 810
    invoke-virtual {v8, v12}, Lwza;->f(Z)Lwze;

    .line 811
    .line 812
    .line 813
    move-result-object v1

    .line 814
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 815
    .line 816
    .line 817
    goto :goto_9

    .line 818
    :cond_16
    const/16 p0, 0x0

    .line 819
    .line 820
    :goto_9
    monitor-exit v2

    .line 821
    return-object p0

    .line 822
    :goto_a
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 823
    throw v0

    .line 824
    :catchall_0
    move-exception v0

    .line 825
    goto :goto_a
.end method
