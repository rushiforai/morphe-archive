.class public final Ltgu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field final synthetic a:Ltgv;


# direct methods
.method public constructor <init>(Ltgv;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltgu;->a:Ltgv;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    check-cast v0, Labjg;

    .line 4
    .line 5
    const-string v1, "response"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    new-instance v1, Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 13
    .line 14
    .line 15
    new-instance v2, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 18
    .line 19
    .line 20
    sget-object v3, Labmi;->f:Laegx;

    .line 21
    .line 22
    invoke-virtual {v0, v3}, Laaxc;->d(Laegx;)V

    .line 23
    .line 24
    .line 25
    iget-object v4, v0, Laaxc;->w:Laawv;

    .line 26
    .line 27
    iget-object v5, v3, Laegx;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v5, Laaxd;

    .line 30
    .line 31
    invoke-virtual {v4, v5}, Laawv;->l(Laaxd;)Z

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    const/4 v6, 0x4

    .line 36
    const/4 v7, 0x3

    .line 37
    const/4 v8, 0x0

    .line 38
    const/4 v9, -0x1

    .line 39
    const/4 v10, 0x2

    .line 40
    const/4 v11, 0x0

    .line 41
    const/4 v12, 0x1

    .line 42
    if-eqz v4, :cond_16

    .line 43
    .line 44
    invoke-virtual {v0, v3}, Laaxc;->d(Laegx;)V

    .line 45
    .line 46
    .line 47
    iget-object v4, v0, Laaxc;->w:Laawv;

    .line 48
    .line 49
    invoke-virtual {v4, v5}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    if-nez v4, :cond_0

    .line 54
    .line 55
    iget-object v4, v3, Laegx;->d:Ljava/lang/Object;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    invoke-virtual {v3, v4}, Laegx;->b(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    :goto_0
    const-string v3, "getExtension(...)"

    .line 62
    .line 63
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    check-cast v4, Labmi;

    .line 67
    .line 68
    new-instance v3, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 71
    .line 72
    .line 73
    iget v5, v4, Labmi;->b:I

    .line 74
    .line 75
    const/4 v15, 0x6

    .line 76
    packed-switch v5, :pswitch_data_0

    .line 77
    .line 78
    .line 79
    :pswitch_0
    move/from16 v16, v11

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :pswitch_1
    const/16 v16, 0x11

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :pswitch_2
    const/16 v16, 0x10

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :pswitch_3
    const/16 v16, 0x9

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :pswitch_4
    const/16 v16, 0x8

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :pswitch_5
    const/16 v16, 0xf

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :pswitch_6
    const/16 v16, 0xb

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :pswitch_7
    const/16 v16, 0xe

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :pswitch_8
    const/16 v16, 0xd

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :pswitch_9
    const/16 v16, 0xc

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :pswitch_a
    const/16 v16, 0xa

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :pswitch_b
    const/16 v16, 0x7

    .line 113
    .line 114
    goto :goto_1

    .line 115
    :pswitch_c
    move/from16 v16, v15

    .line 116
    .line 117
    goto :goto_1

    .line 118
    :pswitch_d
    const/16 v16, 0x5

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :pswitch_e
    move/from16 v16, v6

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :pswitch_f
    move/from16 v16, v7

    .line 125
    .line 126
    goto :goto_1

    .line 127
    :pswitch_10
    move/from16 v16, v10

    .line 128
    .line 129
    goto :goto_1

    .line 130
    :pswitch_11
    move/from16 v16, v12

    .line 131
    .line 132
    goto :goto_1

    .line 133
    :pswitch_12
    const/16 v16, 0x12

    .line 134
    .line 135
    :goto_1
    const/16 p1, 0x10

    .line 136
    .line 137
    add-int/lit8 v13, v16, -0x1

    .line 138
    .line 139
    if-eqz v16, :cond_15

    .line 140
    .line 141
    if-eqz v13, :cond_7

    .line 142
    .line 143
    if-ne v13, v12, :cond_6

    .line 144
    .line 145
    if-ne v5, v10, :cond_1

    .line 146
    .line 147
    iget-object v4, v4, Labmi;->c:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast v4, Labik;

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_1
    sget-object v4, Labik;->a:Labik;

    .line 153
    .line 154
    :goto_2
    const-string v5, "getEndpointerEvent(...)"

    .line 155
    .line 156
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    iget v4, v4, Labik;->c:I

    .line 160
    .line 161
    invoke-static {v4}, La;->av(I)I

    .line 162
    .line 163
    .line 164
    move-result v4

    .line 165
    if-nez v4, :cond_2

    .line 166
    .line 167
    move v4, v12

    .line 168
    :cond_2
    add-int/2addr v4, v9

    .line 169
    if-eqz v4, :cond_5

    .line 170
    .line 171
    if-eq v4, v12, :cond_4

    .line 172
    .line 173
    if-eq v4, v7, :cond_3

    .line 174
    .line 175
    move-object v4, v8

    .line 176
    goto :goto_3

    .line 177
    :cond_3
    new-instance v4, Lthc;

    .line 178
    .line 179
    invoke-direct {v4, v6}, Lthc;-><init>(I)V

    .line 180
    .line 181
    .line 182
    goto :goto_3

    .line 183
    :cond_4
    new-instance v4, Lthc;

    .line 184
    .line 185
    invoke-direct {v4, v10}, Lthc;-><init>(I)V

    .line 186
    .line 187
    .line 188
    goto :goto_3

    .line 189
    :cond_5
    new-instance v4, Lthc;

    .line 190
    .line 191
    invoke-direct {v4, v12}, Lthc;-><init>(I)V

    .line 192
    .line 193
    .line 194
    :goto_3
    if-eqz v4, :cond_6

    .line 195
    .line 196
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    :cond_6
    move/from16 v16, v9

    .line 200
    .line 201
    goto/16 :goto_7

    .line 202
    .line 203
    :cond_7
    if-ne v5, v12, :cond_8

    .line 204
    .line 205
    iget-object v5, v4, Labmi;->c:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v5, Labis;

    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_8
    sget-object v5, Labis;->a:Labis;

    .line 211
    .line 212
    :goto_4
    const-string v13, "getRecognitionEvent(...)"

    .line 213
    .line 214
    invoke-static {v5, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    iget-object v13, v4, Labmi;->d:Ljava/lang/String;

    .line 218
    .line 219
    const/16 p2, 0x8

    .line 220
    .line 221
    const-string v14, "getLanguage(...)"

    .line 222
    .line 223
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    iget-object v4, v4, Labmi;->e:Ljava/lang/String;

    .line 227
    .line 228
    const-string v14, "getSpokenLanguage(...)"

    .line 229
    .line 230
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    new-instance v14, Ljava/util/ArrayList;

    .line 234
    .line 235
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 236
    .line 237
    .line 238
    move/from16 v16, v9

    .line 239
    .line 240
    iget v9, v5, Labis;->b:I

    .line 241
    .line 242
    and-int/lit8 v17, v9, 0x4

    .line 243
    .line 244
    const-string v6, "getHypothesisList(...)"

    .line 245
    .line 246
    const-string v7, "getText(...)"

    .line 247
    .line 248
    if-eqz v17, :cond_f

    .line 249
    .line 250
    iget-object v9, v5, Labis;->d:Labiu;

    .line 251
    .line 252
    if-nez v9, :cond_9

    .line 253
    .line 254
    sget-object v9, Labiu;->a:Labiu;

    .line 255
    .line 256
    :cond_9
    iget-object v9, v9, Labiu;->c:Laaxu;

    .line 257
    .line 258
    invoke-static {v9, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    invoke-static {v9}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v6

    .line 265
    check-cast v6, Labil;

    .line 266
    .line 267
    if-eqz v6, :cond_a

    .line 268
    .line 269
    new-instance v9, Lthb;

    .line 270
    .line 271
    iget-object v6, v6, Labil;->c:Ljava/lang/String;

    .line 272
    .line 273
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    invoke-direct {v9, v6, v13, v4, v12}, Lthb;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 277
    .line 278
    .line 279
    invoke-interface {v14, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 280
    .line 281
    .line 282
    goto/16 :goto_6

    .line 283
    .line 284
    :cond_a
    iget-object v6, v5, Labis;->d:Labiu;

    .line 285
    .line 286
    if-nez v6, :cond_b

    .line 287
    .line 288
    sget-object v9, Labiu;->a:Labiu;

    .line 289
    .line 290
    goto :goto_5

    .line 291
    :cond_b
    move-object v9, v6

    .line 292
    :goto_5
    iget v9, v9, Labiu;->b:I

    .line 293
    .line 294
    and-int/lit8 v9, v9, 0x10

    .line 295
    .line 296
    if-eqz v9, :cond_13

    .line 297
    .line 298
    new-instance v9, Lthb;

    .line 299
    .line 300
    if-nez v6, :cond_c

    .line 301
    .line 302
    sget-object v6, Labiu;->a:Labiu;

    .line 303
    .line 304
    :cond_c
    iget-object v6, v6, Labiu;->d:Labit;

    .line 305
    .line 306
    if-nez v6, :cond_d

    .line 307
    .line 308
    sget-object v6, Labit;->a:Labit;

    .line 309
    .line 310
    :cond_d
    iget-object v6, v6, Labit;->b:Labil;

    .line 311
    .line 312
    if-nez v6, :cond_e

    .line 313
    .line 314
    sget-object v6, Labil;->a:Labil;

    .line 315
    .line 316
    :cond_e
    iget-object v6, v6, Labil;->c:Ljava/lang/String;

    .line 317
    .line 318
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    invoke-direct {v9, v6, v13, v4, v12}, Lthb;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 322
    .line 323
    .line 324
    invoke-interface {v14, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 325
    .line 326
    .line 327
    goto :goto_6

    .line 328
    :cond_f
    and-int/lit8 v17, v9, 0x20

    .line 329
    .line 330
    if-eqz v17, :cond_11

    .line 331
    .line 332
    iget-object v9, v5, Labis;->f:Labiu;

    .line 333
    .line 334
    if-nez v9, :cond_10

    .line 335
    .line 336
    sget-object v9, Labiu;->a:Labiu;

    .line 337
    .line 338
    :cond_10
    iget-object v9, v9, Labiu;->c:Laaxu;

    .line 339
    .line 340
    invoke-static {v9, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    invoke-static {v9}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v6

    .line 347
    check-cast v6, Labil;

    .line 348
    .line 349
    if-eqz v6, :cond_13

    .line 350
    .line 351
    new-instance v9, Lthb;

    .line 352
    .line 353
    iget-object v6, v6, Labil;->c:Ljava/lang/String;

    .line 354
    .line 355
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    invoke-direct {v9, v6, v13, v4, v11}, Lthb;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 359
    .line 360
    .line 361
    invoke-interface {v14, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 362
    .line 363
    .line 364
    goto :goto_6

    .line 365
    :cond_11
    and-int/lit8 v9, v9, 0x8

    .line 366
    .line 367
    if-eqz v9, :cond_13

    .line 368
    .line 369
    new-instance v6, Lthb;

    .line 370
    .line 371
    iget-object v7, v5, Labis;->e:Labio;

    .line 372
    .line 373
    if-nez v7, :cond_12

    .line 374
    .line 375
    sget-object v7, Labio;->a:Labio;

    .line 376
    .line 377
    :cond_12
    iget-object v7, v7, Labio;->b:Laaxu;

    .line 378
    .line 379
    const-string v9, "getPartList(...)"

    .line 380
    .line 381
    invoke-static {v7, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    new-instance v9, Lsnq;

    .line 385
    .line 386
    invoke-direct {v9, v15}, Lsnq;-><init>(I)V

    .line 387
    .line 388
    .line 389
    const/16 v21, 0x0

    .line 390
    .line 391
    const/16 v23, 0x1e

    .line 392
    .line 393
    const-string v19, ""

    .line 394
    .line 395
    const/16 v20, 0x0

    .line 396
    .line 397
    move-object/from16 v18, v7

    .line 398
    .line 399
    move-object/from16 v22, v9

    .line 400
    .line 401
    invoke-static/range {v18 .. v23}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v7

    .line 405
    invoke-direct {v6, v7, v13, v4, v11}, Lthb;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 406
    .line 407
    .line 408
    invoke-interface {v14, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 409
    .line 410
    .line 411
    :cond_13
    :goto_6
    iget v4, v5, Labis;->c:I

    .line 412
    .line 413
    invoke-static {v4}, La;->av(I)I

    .line 414
    .line 415
    .line 416
    move-result v4

    .line 417
    if-eqz v4, :cond_14

    .line 418
    .line 419
    if-ne v4, v10, :cond_14

    .line 420
    .line 421
    sget-object v4, Ltha;->a:Ltha;

    .line 422
    .line 423
    invoke-interface {v14, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    :cond_14
    invoke-interface {v3, v14}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 427
    .line 428
    .line 429
    :goto_7
    invoke-interface {v2, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 430
    .line 431
    .line 432
    goto :goto_8

    .line 433
    :cond_15
    throw v8

    .line 434
    :cond_16
    move/from16 v16, v9

    .line 435
    .line 436
    :goto_8
    sget-object v3, Labjn;->b:Laegx;

    .line 437
    .line 438
    invoke-virtual {v0, v3}, Laaxc;->d(Laegx;)V

    .line 439
    .line 440
    .line 441
    iget-object v4, v0, Laaxc;->w:Laawv;

    .line 442
    .line 443
    iget-object v3, v3, Laegx;->a:Ljava/lang/Object;

    .line 444
    .line 445
    check-cast v3, Laaxd;

    .line 446
    .line 447
    invoke-virtual {v4, v3}, Laawv;->l(Laaxd;)Z

    .line 448
    .line 449
    .line 450
    move-result v3

    .line 451
    if-eqz v3, :cond_17

    .line 452
    .line 453
    sget-object v3, Ltgz;->a:Ltgz;

    .line 454
    .line 455
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 456
    .line 457
    .line 458
    :cond_17
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 459
    .line 460
    .line 461
    iget v2, v0, Labjg;->c:I

    .line 462
    .line 463
    invoke-static {v2}, La;->av(I)I

    .line 464
    .line 465
    .line 466
    move-result v2

    .line 467
    if-nez v2, :cond_18

    .line 468
    .line 469
    move v2, v12

    .line 470
    :cond_18
    add-int/lit8 v2, v2, -0x1

    .line 471
    .line 472
    if-eq v2, v12, :cond_19

    .line 473
    .line 474
    if-ne v2, v10, :cond_1a

    .line 475
    .line 476
    new-instance v2, Ltgy;

    .line 477
    .line 478
    iget v0, v0, Labjg;->d:I

    .line 479
    .line 480
    new-instance v3, Ljava/lang/StringBuilder;

    .line 481
    .line 482
    const-string v4, "S3ErrorCode="

    .line 483
    .line 484
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 485
    .line 486
    .line 487
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 488
    .line 489
    .line 490
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    invoke-direct {v2, v0}, Ltgy;-><init>(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 498
    .line 499
    .line 500
    goto :goto_9

    .line 501
    :cond_19
    new-instance v0, Ltgy;

    .line 502
    .line 503
    invoke-direct {v0, v8}, Ltgy;-><init>(Ljava/lang/String;)V

    .line 504
    .line 505
    .line 506
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 507
    .line 508
    .line 509
    :cond_1a
    :goto_9
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 510
    .line 511
    .line 512
    move-result-object v0

    .line 513
    :goto_a
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 514
    .line 515
    .line 516
    move-result v1

    .line 517
    if-eqz v1, :cond_2e

    .line 518
    .line 519
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object v1

    .line 523
    check-cast v1, Lthd;

    .line 524
    .line 525
    if-nez v1, :cond_1b

    .line 526
    .line 527
    move-object/from16 v3, p0

    .line 528
    .line 529
    move/from16 v2, v16

    .line 530
    .line 531
    goto :goto_c

    .line 532
    :cond_1b
    instance-of v2, v1, Lthb;

    .line 533
    .line 534
    if-eqz v2, :cond_1c

    .line 535
    .line 536
    move-object/from16 v3, p0

    .line 537
    .line 538
    move v2, v11

    .line 539
    goto :goto_c

    .line 540
    :cond_1c
    instance-of v2, v1, Ltgy;

    .line 541
    .line 542
    if-eqz v2, :cond_1d

    .line 543
    .line 544
    move-object/from16 v3, p0

    .line 545
    .line 546
    move v2, v12

    .line 547
    goto :goto_c

    .line 548
    :cond_1d
    instance-of v2, v1, Ltha;

    .line 549
    .line 550
    if-eqz v2, :cond_1e

    .line 551
    .line 552
    move-object/from16 v3, p0

    .line 553
    .line 554
    move v2, v10

    .line 555
    goto :goto_c

    .line 556
    :cond_1e
    instance-of v2, v1, Lthc;

    .line 557
    .line 558
    if-eqz v2, :cond_1f

    .line 559
    .line 560
    const/4 v2, 0x3

    .line 561
    goto :goto_b

    .line 562
    :cond_1f
    instance-of v2, v1, Ltgz;

    .line 563
    .line 564
    if-eqz v2, :cond_20

    .line 565
    .line 566
    const/4 v2, 0x4

    .line 567
    goto :goto_b

    .line 568
    :cond_20
    const/4 v2, -0x2

    .line 569
    :goto_b
    move-object/from16 v3, p0

    .line 570
    .line 571
    :goto_c
    iget-object v4, v3, Ltgu;->a:Ltgv;

    .line 572
    .line 573
    if-eqz v2, :cond_28

    .line 574
    .line 575
    const-string v5, "handleS3Response"

    .line 576
    .line 577
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/S3AsrClient"

    .line 578
    .line 579
    const-string v7, "S3AsrClient.kt"

    .line 580
    .line 581
    if-eq v2, v12, :cond_25

    .line 582
    .line 583
    if-eq v2, v10, :cond_24

    .line 584
    .line 585
    const/4 v9, 0x3

    .line 586
    if-eq v2, v9, :cond_22

    .line 587
    .line 588
    const/4 v9, 0x4

    .line 589
    if-ne v2, v9, :cond_2d

    .line 590
    .line 591
    iget-boolean v1, v4, Ltgv;->e:Z

    .line 592
    .line 593
    if-nez v1, :cond_2d

    .line 594
    .line 595
    iput-boolean v12, v4, Ltgv;->e:Z

    .line 596
    .line 597
    iget-object v1, v4, Ltgv;->f:Ladds;

    .line 598
    .line 599
    if-eqz v1, :cond_21

    .line 600
    .line 601
    invoke-interface {v1, v8}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 602
    .line 603
    .line 604
    :cond_21
    iget-object v1, v4, Ltgv;->j:Lacjv;

    .line 605
    .line 606
    iget-object v2, v1, Lacjv;->a:Ljava/lang/Object;

    .line 607
    .line 608
    check-cast v2, Ltfk;

    .line 609
    .line 610
    iget-object v2, v2, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 611
    .line 612
    new-instance v4, Ltfh;

    .line 613
    .line 614
    invoke-direct {v4, v1, v11}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 615
    .line 616
    .line 617
    invoke-interface {v2, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 618
    .line 619
    .line 620
    sget-object v2, Lxei;->b:Lwze;

    .line 621
    .line 622
    invoke-virtual {v1, v2}, Lacjv;->v(Lwze;)V

    .line 623
    .line 624
    .line 625
    goto/16 :goto_10

    .line 626
    .line 627
    :cond_22
    sget-object v2, Ltgv;->a:Lxhg;

    .line 628
    .line 629
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 630
    .line 631
    .line 632
    move-result-object v2

    .line 633
    const/16 v13, 0xb0

    .line 634
    .line 635
    invoke-interface {v2, v6, v5, v13, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 636
    .line 637
    .line 638
    move-result-object v2

    .line 639
    check-cast v2, Lxhd;

    .line 640
    .line 641
    const-string v5, "#onStatusUpdate [SD]"

    .line 642
    .line 643
    invoke-interface {v2, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 644
    .line 645
    .line 646
    check-cast v1, Lthc;

    .line 647
    .line 648
    iget v1, v1, Lthc;->a:I

    .line 649
    .line 650
    add-int/lit8 v1, v1, -0x1

    .line 651
    .line 652
    if-eqz v1, :cond_23

    .line 653
    .line 654
    if-ne v1, v12, :cond_2d

    .line 655
    .line 656
    iget-object v1, v4, Ltgv;->j:Lacjv;

    .line 657
    .line 658
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 659
    .line 660
    .line 661
    move-result-object v2

    .line 662
    invoke-virtual {v1, v12, v2}, Lacjv;->z(ZLj$/util/Optional;)V

    .line 663
    .line 664
    .line 665
    invoke-virtual {v1}, Lacjv;->w()V

    .line 666
    .line 667
    .line 668
    goto/16 :goto_10

    .line 669
    .line 670
    :cond_23
    iget-object v1, v4, Ltgv;->j:Lacjv;

    .line 671
    .line 672
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 673
    .line 674
    .line 675
    move-result-object v2

    .line 676
    invoke-virtual {v1, v11, v2}, Lacjv;->z(ZLj$/util/Optional;)V

    .line 677
    .line 678
    .line 679
    invoke-virtual {v1}, Lacjv;->x()V

    .line 680
    .line 681
    .line 682
    goto/16 :goto_10

    .line 683
    .line 684
    :cond_24
    sget-object v1, Ltgv;->a:Lxhg;

    .line 685
    .line 686
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 687
    .line 688
    .line 689
    move-result-object v1

    .line 690
    const/16 v2, 0xac

    .line 691
    .line 692
    invoke-interface {v1, v6, v5, v2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 693
    .line 694
    .line 695
    move-result-object v1

    .line 696
    check-cast v1, Lxhd;

    .line 697
    .line 698
    const-string v2, "#onRecognitionCompleted [SD]"

    .line 699
    .line 700
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 701
    .line 702
    .line 703
    iget-object v1, v4, Ltgv;->j:Lacjv;

    .line 704
    .line 705
    invoke-virtual {v1}, Lacjv;->t()V

    .line 706
    .line 707
    .line 708
    goto/16 :goto_10

    .line 709
    .line 710
    :cond_25
    sget-object v2, Ltgv;->a:Lxhg;

    .line 711
    .line 712
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 713
    .line 714
    .line 715
    move-result-object v13

    .line 716
    const/16 v14, 0xa1

    .line 717
    .line 718
    invoke-interface {v13, v6, v5, v14, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 719
    .line 720
    .line 721
    move-result-object v13

    .line 722
    check-cast v13, Lxhd;

    .line 723
    .line 724
    const-string v14, "#onConnectionClosed [SD]"

    .line 725
    .line 726
    invoke-interface {v13, v14}, Lxhd;->t(Ljava/lang/String;)V

    .line 727
    .line 728
    .line 729
    check-cast v1, Ltgy;

    .line 730
    .line 731
    iget-object v1, v1, Ltgy;->a:Ljava/lang/String;

    .line 732
    .line 733
    if-eqz v1, :cond_26

    .line 734
    .line 735
    new-instance v13, Ljava/lang/Throwable;

    .line 736
    .line 737
    invoke-direct {v13, v1}, Ljava/lang/Throwable;-><init>(Ljava/lang/String;)V

    .line 738
    .line 739
    .line 740
    goto :goto_d

    .line 741
    :cond_26
    move-object v13, v8

    .line 742
    :goto_d
    if-eqz v13, :cond_27

    .line 743
    .line 744
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 745
    .line 746
    .line 747
    move-result-object v1

    .line 748
    check-cast v1, Lxhd;

    .line 749
    .line 750
    invoke-interface {v1, v13}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 751
    .line 752
    .line 753
    move-result-object v1

    .line 754
    const/16 v2, 0xa4

    .line 755
    .line 756
    invoke-interface {v1, v6, v5, v2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 757
    .line 758
    .line 759
    move-result-object v1

    .line 760
    check-cast v1, Lxhd;

    .line 761
    .line 762
    const-string v2, "Connection closed with error [SD]"

    .line 763
    .line 764
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 765
    .line 766
    .line 767
    iget-object v1, v4, Ltgv;->j:Lacjv;

    .line 768
    .line 769
    invoke-virtual {v1, v13}, Lacjv;->s(Ljava/lang/Throwable;)V

    .line 770
    .line 771
    .line 772
    goto/16 :goto_10

    .line 773
    .line 774
    :cond_27
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 775
    .line 776
    .line 777
    move-result-object v1

    .line 778
    const/16 v2, 0xa7

    .line 779
    .line 780
    invoke-interface {v1, v6, v5, v2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 781
    .line 782
    .line 783
    move-result-object v1

    .line 784
    check-cast v1, Lxhd;

    .line 785
    .line 786
    const-string v2, "Connection closed successfully, completing recognition [SD]"

    .line 787
    .line 788
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 789
    .line 790
    .line 791
    iget-object v1, v4, Ltgv;->j:Lacjv;

    .line 792
    .line 793
    invoke-virtual {v1}, Lacjv;->t()V

    .line 794
    .line 795
    .line 796
    goto :goto_10

    .line 797
    :cond_28
    check-cast v1, Lthb;

    .line 798
    .line 799
    iget-boolean v2, v1, Lthb;->a:Z

    .line 800
    .line 801
    if-eqz v2, :cond_2b

    .line 802
    .line 803
    invoke-virtual {v1}, Lthb;->a()Lkxw;

    .line 804
    .line 805
    .line 806
    move-result-object v5

    .line 807
    iget-object v5, v5, Lkxw;->c:Laaxu;

    .line 808
    .line 809
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 810
    .line 811
    .line 812
    move-result v5

    .line 813
    if-eqz v5, :cond_29

    .line 814
    .line 815
    iget-boolean v5, v4, Ltgv;->g:Z

    .line 816
    .line 817
    if-nez v5, :cond_2a

    .line 818
    .line 819
    iget-object v5, v4, Ltgv;->c:Lqhw;

    .line 820
    .line 821
    sget-object v6, Lsni;->aH:Lsni;

    .line 822
    .line 823
    new-array v7, v12, [Ljava/lang/Object;

    .line 824
    .line 825
    sget-object v13, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 826
    .line 827
    aput-object v13, v7, v11

    .line 828
    .line 829
    invoke-interface {v5, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 830
    .line 831
    .line 832
    goto :goto_e

    .line 833
    :cond_29
    iget-object v5, v4, Ltgv;->c:Lqhw;

    .line 834
    .line 835
    sget-object v6, Lsni;->aH:Lsni;

    .line 836
    .line 837
    new-array v7, v12, [Ljava/lang/Object;

    .line 838
    .line 839
    sget-object v13, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 840
    .line 841
    aput-object v13, v7, v11

    .line 842
    .line 843
    invoke-interface {v5, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 844
    .line 845
    .line 846
    :cond_2a
    :goto_e
    iput-boolean v12, v4, Ltgv;->g:Z

    .line 847
    .line 848
    goto :goto_f

    .line 849
    :cond_2b
    invoke-virtual {v1}, Lthb;->a()Lkxw;

    .line 850
    .line 851
    .line 852
    move-result-object v5

    .line 853
    iget-object v5, v5, Lkxw;->c:Laaxu;

    .line 854
    .line 855
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 856
    .line 857
    .line 858
    move-result v5

    .line 859
    if-nez v5, :cond_2c

    .line 860
    .line 861
    iput-boolean v11, v4, Ltgv;->g:Z

    .line 862
    .line 863
    :cond_2c
    :goto_f
    iget-object v5, v4, Ltgv;->j:Lacjv;

    .line 864
    .line 865
    invoke-virtual {v1}, Lthb;->a()Lkxw;

    .line 866
    .line 867
    .line 868
    move-result-object v6

    .line 869
    invoke-virtual {v5, v6, v2}, Lacjv;->u(Lkxw;Z)V

    .line 870
    .line 871
    .line 872
    if-eqz v2, :cond_2d

    .line 873
    .line 874
    iget-object v2, v4, Ltgv;->b:Ltli;

    .line 875
    .line 876
    if-eqz v2, :cond_2d

    .line 877
    .line 878
    invoke-virtual {v1}, Lthb;->a()Lkxw;

    .line 879
    .line 880
    .line 881
    move-result-object v1

    .line 882
    iget-object v1, v1, Lkxw;->c:Laaxu;

    .line 883
    .line 884
    const-string v4, "getSpansList(...)"

    .line 885
    .line 886
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 887
    .line 888
    .line 889
    move/from16 v5, v16

    .line 890
    .line 891
    const/4 v4, 0x3

    .line 892
    invoke-virtual {v2, v1, v5, v4}, Ltli;->h(Ljava/util/List;II)V

    .line 893
    .line 894
    .line 895
    goto :goto_11

    .line 896
    :cond_2d
    :goto_10
    move/from16 v5, v16

    .line 897
    .line 898
    :goto_11
    move/from16 v16, v5

    .line 899
    .line 900
    goto/16 :goto_a

    .line 901
    .line 902
    :cond_2e
    sget-object v0, Lactx;->a:Lactx;

    .line 903
    .line 904
    return-object v0

    .line 905
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_0
        :pswitch_0
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_0
        :pswitch_6
        :pswitch_5
        :pswitch_0
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method
