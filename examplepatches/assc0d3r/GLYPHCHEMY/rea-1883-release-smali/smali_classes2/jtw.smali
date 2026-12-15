.class public final synthetic Ljtw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field public final synthetic a:Ljtx;


# direct methods
.method public synthetic constructor <init>(Ljtx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljtw;->a:Ljtx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 19

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    check-cast v0, Lhbm;

    .line 4
    .line 5
    move-object/from16 v1, p0

    .line 6
    .line 7
    iget-object v1, v1, Ljtw;->a:Ljtx;

    .line 8
    .line 9
    iget-object v2, v1, Ljtx;->f:Lhdw;

    .line 10
    .line 11
    const/4 v3, -0x1

    .line 12
    const/4 v4, 0x1

    .line 13
    if-eqz v2, :cond_1

    .line 14
    .line 15
    iget-object v5, v0, Lhbm;->d:Lwyx;

    .line 16
    .line 17
    new-instance v6, Lhdr;

    .line 18
    .line 19
    const/16 v7, 0x9

    .line 20
    .line 21
    invoke-direct {v6, v2, v7}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v5, v6}, Lwcs;->ar(Ljava/lang/Iterable;Lwrm;)I

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-eq v5, v3, :cond_0

    .line 29
    .line 30
    add-int/2addr v5, v4

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    sget-object v5, Ljtx;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    check-cast v5, Lxhd;

    .line 39
    .line 40
    const/16 v6, 0xf3

    .line 41
    .line 42
    const-string v7, "StickerSimplifiedKeyboardPeer.java"

    .line 43
    .line 44
    const-string v8, "com/google/android/apps/inputmethod/libs/search/sticker/StickerSimplifiedKeyboardPeer"

    .line 45
    .line 46
    const-string v9, "fetchPacksData"

    .line 47
    .line 48
    invoke-interface {v5, v8, v9, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    check-cast v5, Lxhd;

    .line 53
    .line 54
    iget-object v2, v2, Lhdw;->b:Ljava/lang/String;

    .line 55
    .line 56
    const-string v6, "Can\'t open to opened sticker pack id %s."

    .line 57
    .line 58
    invoke-interface {v5, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    move v5, v3

    .line 62
    :goto_0
    iget-object v1, v1, Ljtx;->c:Ljto;

    .line 63
    .line 64
    iput-object v0, v1, Ljto;->o:Lhbm;

    .line 65
    .line 66
    iget-object v2, v1, Ljto;->l:Lres;

    .line 67
    .line 68
    invoke-virtual {v2}, Lres;->e()V

    .line 69
    .line 70
    .line 71
    sget-object v2, Ljtn;->d:Ljtn;

    .line 72
    .line 73
    invoke-virtual {v1, v2}, Ljto;->i(Ljtn;)V

    .line 74
    .line 75
    .line 76
    iget-object v6, v1, Ljto;->d:Lgtt;

    .line 77
    .line 78
    invoke-virtual {v6, v4}, Lgtt;->e(Z)Ljava/util/List;

    .line 79
    .line 80
    .line 81
    move-result-object v6

    .line 82
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    const/4 v7, 0x0

    .line 87
    if-ne v5, v3, :cond_4

    .line 88
    .line 89
    if-eqz v6, :cond_2

    .line 90
    .line 91
    iget-object v5, v0, Lhbm;->d:Lwyx;

    .line 92
    .line 93
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 94
    .line 95
    .line 96
    move-result v5

    .line 97
    if-eqz v5, :cond_3

    .line 98
    .line 99
    :cond_2
    move v5, v7

    .line 100
    goto :goto_1

    .line 101
    :cond_3
    move v5, v4

    .line 102
    :cond_4
    :goto_1
    iput v3, v1, Ljto;->i:I

    .line 103
    .line 104
    new-instance v3, Lwys;

    .line 105
    .line 106
    const/4 v8, 0x4

    .line 107
    invoke-direct {v3, v8}, Lwym;-><init>(I)V

    .line 108
    .line 109
    .line 110
    new-instance v9, Lgow;

    .line 111
    .line 112
    sget-object v11, Lgoy;->b:Lgoy;

    .line 113
    .line 114
    const/4 v13, 0x0

    .line 115
    const v14, 0x7f1404ff

    .line 116
    .line 117
    .line 118
    const-string v10, "RECENTS"

    .line 119
    .line 120
    const v12, 0x7f0804ca

    .line 121
    .line 122
    .line 123
    invoke-direct/range {v9 .. v14}, Lgow;-><init>(Ljava/lang/String;Lgoy;ILjava/lang/String;I)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v3, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    iget-object v0, v0, Lhbm;->d:Lwyx;

    .line 130
    .line 131
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 132
    .line 133
    .line 134
    move-result v9

    .line 135
    move v10, v7

    .line 136
    :goto_2
    if-ge v10, v9, :cond_5

    .line 137
    .line 138
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v12

    .line 142
    check-cast v12, Lhbk;

    .line 143
    .line 144
    iget-object v14, v12, Lhbk;->b:Ljava/lang/String;

    .line 145
    .line 146
    iget-object v13, v12, Lhbk;->c:Landroid/net/Uri;

    .line 147
    .line 148
    iget-object v15, v12, Lhbk;->e:Lqnz;

    .line 149
    .line 150
    new-instance v16, Lgou;

    .line 151
    .line 152
    sget-object v17, Lgoy;->e:Lgoy;

    .line 153
    .line 154
    invoke-static {v13, v15}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v13

    .line 158
    iget v15, v1, Ljto;->m:I

    .line 159
    .line 160
    new-instance v8, Landroid/graphics/drawable/ColorDrawable;

    .line 161
    .line 162
    invoke-direct {v8, v15}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 163
    .line 164
    .line 165
    invoke-static {v12}, Lkvl;->ad(Lhbk;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v18

    .line 169
    move-object/from16 v15, v16

    .line 170
    .line 171
    move-object/from16 v16, v13

    .line 172
    .line 173
    move-object v13, v15

    .line 174
    move-object/from16 v15, v17

    .line 175
    .line 176
    move-object/from16 v17, v8

    .line 177
    .line 178
    invoke-direct/range {v13 .. v18}, Lgou;-><init>(Ljava/lang/String;Lgoy;Ljava/lang/Object;Landroid/graphics/drawable/Drawable;Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v3, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    add-int/lit8 v10, v10, 0x1

    .line 185
    .line 186
    goto :goto_2

    .line 187
    :cond_5
    new-instance v10, Lgow;

    .line 188
    .line 189
    const/4 v14, 0x0

    .line 190
    const v15, 0x7f140d9e

    .line 191
    .line 192
    .line 193
    move-object v12, v11

    .line 194
    const-string v11, "REORDER"

    .line 195
    .line 196
    const v13, 0x7f0803fc

    .line 197
    .line 198
    .line 199
    invoke-direct/range {v10 .. v15}, Lgow;-><init>(Ljava/lang/String;Lgoy;ILjava/lang/String;I)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {v3, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    iget-object v8, v1, Ljto;->e:Lgor;

    .line 206
    .line 207
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 208
    .line 209
    .line 210
    move-result-object v3

    .line 211
    invoke-virtual {v1}, Ljto;->b()Lgpn;

    .line 212
    .line 213
    .line 214
    move-result-object v9

    .line 215
    invoke-static {v9}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 216
    .line 217
    .line 218
    move-result-object v9

    .line 219
    invoke-virtual {v1}, Ljto;->a()Lgpk;

    .line 220
    .line 221
    .line 222
    move-result-object v10

    .line 223
    invoke-virtual {v8, v3, v5, v9, v10}, Lgor;->f(Lwyx;ILj$/util/Optional;Lgpk;)V

    .line 224
    .line 225
    .line 226
    iput v5, v1, Ljto;->i:I

    .line 227
    .line 228
    sget-boolean v3, Lmqs;->a:Z

    .line 229
    .line 230
    const/4 v8, 0x2

    .line 231
    if-nez v3, :cond_7

    .line 232
    .line 233
    invoke-virtual {v1, v5}, Ljto;->d(I)Ljry;

    .line 234
    .line 235
    .line 236
    move-result-object v3

    .line 237
    iget-object v9, v1, Ljto;->k:Lpnq;

    .line 238
    .line 239
    invoke-interface {v9}, Lpnq;->dB()Lmrd;

    .line 240
    .line 241
    .line 242
    move-result-object v9

    .line 243
    invoke-virtual {v3}, Ljry;->ordinal()I

    .line 244
    .line 245
    .line 246
    move-result v3

    .line 247
    if-eqz v3, :cond_6

    .line 248
    .line 249
    if-ne v3, v8, :cond_7

    .line 250
    .line 251
    const v3, 0x7f140448

    .line 252
    .line 253
    .line 254
    filled-new-array {v3}, [I

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    invoke-interface {v9, v3}, Lmrd;->z([I)V

    .line 259
    .line 260
    .line 261
    goto :goto_3

    .line 262
    :cond_6
    invoke-virtual {v1, v5}, Ljto;->c(I)Lhbk;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    invoke-static {v3}, Lkvl;->ad(Lhbk;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v3

    .line 270
    new-array v10, v4, [Ljava/lang/Object;

    .line 271
    .line 272
    aput-object v3, v10, v7

    .line 273
    .line 274
    const v3, 0x7f14043b

    .line 275
    .line 276
    .line 277
    invoke-interface {v9, v3, v10}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    :cond_7
    :goto_3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 281
    .line 282
    .line 283
    move-result v3

    .line 284
    if-nez v3, :cond_9

    .line 285
    .line 286
    if-eqz v6, :cond_8

    .line 287
    .line 288
    invoke-static {}, Lgol;->a()Lgok;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-virtual {v0, v7}, Lgok;->c(Z)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v0, v4}, Lgok;->f(I)V

    .line 296
    .line 297
    .line 298
    const v3, 0x7f0805fd

    .line 299
    .line 300
    .line 301
    invoke-virtual {v0, v3}, Lgok;->h(I)V

    .line 302
    .line 303
    .line 304
    const v3, 0x7f140da9

    .line 305
    .line 306
    .line 307
    invoke-virtual {v0, v3}, Lgok;->g(I)V

    .line 308
    .line 309
    .line 310
    const v3, 0x7f0803fc

    .line 311
    .line 312
    .line 313
    invoke-virtual {v0, v3}, Lgok;->d(I)V

    .line 314
    .line 315
    .line 316
    const v3, 0x7f140d9d

    .line 317
    .line 318
    .line 319
    invoke-virtual {v0, v3}, Lgok;->e(I)V

    .line 320
    .line 321
    .line 322
    new-instance v3, Ljnk;

    .line 323
    .line 324
    const/16 v4, 0x8

    .line 325
    .line 326
    invoke-direct {v3, v1, v4}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 327
    .line 328
    .line 329
    iput-object v3, v0, Lgok;->a:Ljava/lang/Runnable;

    .line 330
    .line 331
    invoke-virtual {v0}, Lgok;->a()Lgol;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    invoke-virtual {v1, v0, v2}, Ljto;->k(Lgol;Ljtn;)V

    .line 336
    .line 337
    .line 338
    goto/16 :goto_6

    .line 339
    .line 340
    :cond_8
    move v3, v7

    .line 341
    :cond_9
    const/4 v2, 0x0

    .line 342
    iput-object v2, v1, Ljto;->v:Lgzz;

    .line 343
    .line 344
    iget-object v2, v1, Ljto;->g:Lreh;

    .line 345
    .line 346
    invoke-virtual {v2}, Lreh;->J()V

    .line 347
    .line 348
    .line 349
    add-int/2addr v3, v8

    .line 350
    new-array v3, v3, [I

    .line 351
    .line 352
    invoke-virtual {v1}, Ljto;->e()Lwyx;

    .line 353
    .line 354
    .line 355
    move-result-object v6

    .line 356
    iput-object v6, v1, Ljto;->t:Lwyx;

    .line 357
    .line 358
    const-class v9, Ljtv;

    .line 359
    .line 360
    invoke-virtual {v2, v9, v6}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 361
    .line 362
    .line 363
    check-cast v6, Lxed;

    .line 364
    .line 365
    iget v6, v6, Lxed;->d:I

    .line 366
    .line 367
    aput v6, v3, v7

    .line 368
    .line 369
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 370
    .line 371
    .line 372
    move-result v6

    .line 373
    move v10, v4

    .line 374
    move v9, v7

    .line 375
    :goto_4
    if-ge v9, v6, :cond_b

    .line 376
    .line 377
    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v11

    .line 381
    check-cast v11, Lhbk;

    .line 382
    .line 383
    new-instance v12, Lwys;

    .line 384
    .line 385
    const/4 v13, 0x4

    .line 386
    invoke-direct {v12, v13}, Lwym;-><init>(I)V

    .line 387
    .line 388
    .line 389
    new-instance v14, Ljtp;

    .line 390
    .line 391
    invoke-virtual {v1, v10}, Ljto;->f(I)Ljava/lang/String;

    .line 392
    .line 393
    .line 394
    move-result-object v15

    .line 395
    invoke-direct {v14, v15}, Ljtp;-><init>(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    invoke-virtual {v12, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    iget-object v11, v11, Lhbk;->g:Lwyx;

    .line 402
    .line 403
    invoke-virtual {v11}, Lwyx;->isEmpty()Z

    .line 404
    .line 405
    .line 406
    move-result v14

    .line 407
    if-eqz v14, :cond_a

    .line 408
    .line 409
    iget-object v11, v1, Ljto;->b:Landroid/content/Context;

    .line 410
    .line 411
    new-instance v14, Ljtq;

    .line 412
    .line 413
    const v15, 0x7f140d9c

    .line 414
    .line 415
    .line 416
    invoke-virtual {v11, v15}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v11

    .line 420
    invoke-direct {v14, v11}, Ljtq;-><init>(Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v12, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 424
    .line 425
    .line 426
    goto :goto_5

    .line 427
    :cond_a
    new-instance v14, Ljpy;

    .line 428
    .line 429
    const/16 v15, 0xb

    .line 430
    .line 431
    invoke-direct {v14, v12, v15}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 432
    .line 433
    .line 434
    invoke-static {v11, v14}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 435
    .line 436
    .line 437
    :goto_5
    invoke-virtual {v12}, Lwys;->g()Lwyx;

    .line 438
    .line 439
    .line 440
    move-result-object v11

    .line 441
    const-class v12, Ljtv;

    .line 442
    .line 443
    invoke-virtual {v2, v12, v11}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 444
    .line 445
    .line 446
    check-cast v11, Lxed;

    .line 447
    .line 448
    iget v11, v11, Lxed;->d:I

    .line 449
    .line 450
    aput v11, v3, v10

    .line 451
    .line 452
    add-int/lit8 v9, v9, 0x1

    .line 453
    .line 454
    add-int/lit8 v10, v10, 0x1

    .line 455
    .line 456
    goto :goto_4

    .line 457
    :cond_b
    new-instance v0, Ljtt;

    .line 458
    .line 459
    invoke-direct {v0}, Ljtt;-><init>()V

    .line 460
    .line 461
    .line 462
    invoke-virtual {v2, v0}, Lreh;->F(Ljava/lang/Object;)V

    .line 463
    .line 464
    .line 465
    aput v4, v3, v10

    .line 466
    .line 467
    new-instance v0, Lgzz;

    .line 468
    .line 469
    invoke-direct {v0, v3}, Lgzz;-><init>([I)V

    .line 470
    .line 471
    .line 472
    iput-object v0, v1, Ljto;->v:Lgzz;

    .line 473
    .line 474
    iget-object v0, v1, Ljto;->v:Lgzz;

    .line 475
    .line 476
    if-eqz v0, :cond_c

    .line 477
    .line 478
    invoke-virtual {v0, v5}, Lgzz;->c(I)I

    .line 479
    .line 480
    .line 481
    move-result v0

    .line 482
    iget-object v2, v1, Ljto;->h:Landroid/support/v7/widget/GridLayoutManager;

    .line 483
    .line 484
    invoke-virtual {v2, v0, v7}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 485
    .line 486
    .line 487
    :cond_c
    :goto_6
    invoke-virtual {v1, v5}, Ljto;->d(I)Ljry;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    invoke-virtual {v1, v0, v5, v8}, Ljto;->r(Ljry;II)V

    .line 492
    .line 493
    .line 494
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
