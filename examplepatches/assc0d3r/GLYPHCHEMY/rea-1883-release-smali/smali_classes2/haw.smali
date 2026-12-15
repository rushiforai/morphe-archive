.class public final synthetic Lhaw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    check-cast p1, Ljava/util/List;

    .line 2
    .line 3
    new-instance p0, Lwys;

    .line 4
    .line 5
    const/4 v1, 0x4

    .line 6
    invoke-direct {p0, v1}, Lwym;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1e

    .line 18
    .line 19
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    move-object v2, v0

    .line 24
    check-cast v2, Lzvu;

    .line 25
    .line 26
    :try_start_0
    new-instance v3, Lhbi;

    .line 27
    .line 28
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    sget-object v0, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 32
    .line 33
    invoke-virtual {v3, v0}, Lhbi;->d(Landroid/net/Uri;)V

    .line 34
    .line 35
    .line 36
    const-string v0, ""

    .line 37
    .line 38
    invoke-virtual {v3, v0}, Lhbi;->c(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    sget-object v0, Lqnz;->a:Lqnz;

    .line 42
    .line 43
    iput-object v0, v3, Lhbi;->d:Lqnz;

    .line 44
    .line 45
    const-string v9, "StickerPack.java"

    .line 46
    .line 47
    iget-object v0, v2, Lzvu;->c:Ljava/lang/String;

    .line 48
    .line 49
    if-eqz v0, :cond_1d

    .line 50
    .line 51
    iput-object v0, v3, Lhbi;->a:Ljava/lang/String;

    .line 52
    .line 53
    iget-object v0, v2, Lzvu;->f:Ljava/lang/String;

    .line 54
    .line 55
    if-eqz v0, :cond_1c

    .line 56
    .line 57
    iput-object v0, v3, Lhbi;->i:Ljava/lang/String;

    .line 58
    .line 59
    iput-object v0, v3, Lhbi;->c:Ljava/lang/String;

    .line 60
    .line 61
    iget-object v0, v2, Lzvu;->g:Ljava/lang/String;

    .line 62
    .line 63
    invoke-virtual {v3, v0}, Lhbi;->c(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    sget-object v0, Lhbj;->a:Lhbj;

    .line 67
    .line 68
    iput-object v0, v3, Lhbi;->e:Lhbj;

    .line 69
    .line 70
    iget v0, v2, Lzvu;->d:I

    .line 71
    .line 72
    invoke-static {v0}, La;->au(I)I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    if-eqz v0, :cond_0

    .line 77
    .line 78
    if-eq v0, v1, :cond_1b

    .line 79
    .line 80
    :cond_0
    sget-object v11, Lqnz;->n:Lqnz;

    .line 81
    .line 82
    iput-object v11, v3, Lhbi;->d:Lqnz;

    .line 83
    .line 84
    iget v0, v2, Lzvu;->b:I

    .line 85
    .line 86
    and-int/lit8 v0, v0, 0x2

    .line 87
    .line 88
    if-eqz v0, :cond_2

    .line 89
    .line 90
    iget-object v0, v2, Lzvu;->e:Lzvm;

    .line 91
    .line 92
    if-nez v0, :cond_1

    .line 93
    .line 94
    sget-object v0, Lzvm;->a:Lzvm;

    .line 95
    .line 96
    :cond_1
    iget-object v0, v0, Lzvm;->b:Ljava/lang/String;

    .line 97
    .line 98
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-virtual {v3, v0}, Lhbi;->d(Landroid/net/Uri;)V

    .line 103
    .line 104
    .line 105
    :cond_2
    iget-object v0, v2, Lzvu;->h:Laaxu;

    .line 106
    .line 107
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 108
    .line 109
    .line 110
    move-result-object v12

    .line 111
    :goto_1
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    if-eqz v0, :cond_d

    .line 116
    .line 117
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v0, Lzvs;
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1

    .line 122
    .line 123
    :try_start_1
    invoke-static {}, Lhbe;->r()Lhbd;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    iget-object v5, v0, Lzvs;->c:Ljava/lang/String;

    .line 128
    .line 129
    invoke-virtual {v4, v5}, Lhbd;->c(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    const-string v5, "sticker"

    .line 133
    .line 134
    invoke-virtual {v4, v5}, Lhbd;->d(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    iget v5, v0, Lzvs;->d:I

    .line 138
    .line 139
    invoke-static {v5}, La;->au(I)I

    .line 140
    .line 141
    .line 142
    move-result v5

    .line 143
    if-eqz v5, :cond_3

    .line 144
    .line 145
    if-eq v5, v1, :cond_c

    .line 146
    .line 147
    :cond_3
    iget v5, v0, Lzvs;->b:I

    .line 148
    .line 149
    const/4 v6, 0x1

    .line 150
    and-int/2addr v5, v6

    .line 151
    if-eqz v5, :cond_5

    .line 152
    .line 153
    iget-object v5, v0, Lzvs;->e:Lzvm;

    .line 154
    .line 155
    if-nez v5, :cond_4

    .line 156
    .line 157
    sget-object v5, Lzvm;->a:Lzvm;

    .line 158
    .line 159
    :cond_4
    iget-object v5, v5, Lzvm;->b:Ljava/lang/String;

    .line 160
    .line 161
    invoke-static {v5}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    goto :goto_2

    .line 166
    :cond_5
    sget-object v5, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 167
    .line 168
    :goto_2
    invoke-virtual {v4, v5}, Lhbd;->e(Landroid/net/Uri;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v4, v11}, Lhbd;->f(Lqnz;)V

    .line 172
    .line 173
    .line 174
    sget-object v5, Lxri;->b:Lxri;

    .line 175
    .line 176
    invoke-virtual {v4, v5}, Lhbd;->b(Lxri;)V

    .line 177
    .line 178
    .line 179
    iget-object v5, v0, Lzvs;->f:Ljava/lang/String;

    .line 180
    .line 181
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 182
    .line 183
    .line 184
    move-result v7

    .line 185
    const/4 v8, 0x0

    .line 186
    if-ne v6, v7, :cond_6

    .line 187
    .line 188
    move-object v5, v8

    .line 189
    :cond_6
    iput-object v5, v4, Lhbd;->a:Ljava/lang/String;

    .line 190
    .line 191
    iget-object v0, v0, Lzvs;->g:Laaxu;

    .line 192
    .line 193
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 198
    .line 199
    .line 200
    move-result v5

    .line 201
    if-eqz v5, :cond_b

    .line 202
    .line 203
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    check-cast v5, Lzvo;

    .line 208
    .line 209
    iget-object v5, v5, Lzvo;->b:Laaxu;

    .line 210
    .line 211
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 212
    .line 213
    .line 214
    move-result-object v5

    .line 215
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 216
    .line 217
    .line 218
    move-result v6

    .line 219
    if-eqz v6, :cond_a

    .line 220
    .line 221
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v6

    .line 225
    check-cast v6, Ljava/lang/String;

    .line 226
    .line 227
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 228
    .line 229
    .line 230
    move-result v7

    .line 231
    if-nez v7, :cond_9

    .line 232
    .line 233
    iget-object v7, v4, Lhbd;->b:Lwys;

    .line 234
    .line 235
    if-nez v7, :cond_8

    .line 236
    .line 237
    iget-object v7, v4, Lhbd;->c:Lwyx;

    .line 238
    .line 239
    if-nez v7, :cond_7

    .line 240
    .line 241
    new-instance v7, Lwys;

    .line 242
    .line 243
    invoke-direct {v7, v1}, Lwym;-><init>(I)V

    .line 244
    .line 245
    .line 246
    iput-object v7, v4, Lhbd;->b:Lwys;

    .line 247
    .line 248
    goto :goto_5

    .line 249
    :cond_7
    new-instance v7, Lwys;

    .line 250
    .line 251
    invoke-direct {v7, v1}, Lwym;-><init>(I)V

    .line 252
    .line 253
    .line 254
    iput-object v7, v4, Lhbd;->b:Lwys;

    .line 255
    .line 256
    iget-object v7, v4, Lhbd;->b:Lwys;

    .line 257
    .line 258
    iget-object v10, v4, Lhbd;->c:Lwyx;

    .line 259
    .line 260
    invoke-virtual {v7, v10}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 261
    .line 262
    .line 263
    iput-object v8, v4, Lhbd;->c:Lwyx;

    .line 264
    .line 265
    :cond_8
    :goto_5
    iget-object v7, v4, Lhbd;->b:Lwys;

    .line 266
    .line 267
    invoke-virtual {v7, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    :cond_9
    goto :goto_4

    .line 271
    :cond_a
    goto :goto_3

    .line 272
    :cond_b
    invoke-virtual {v4}, Lhbd;->a()Lhbe;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    invoke-virtual {v3}, Lhbi;->b()Lwys;

    .line 277
    .line 278
    .line 279
    move-result-object v4

    .line 280
    invoke-virtual {v4, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 281
    .line 282
    .line 283
    goto :goto_6

    .line 284
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 285
    .line 286
    const-string v4, "avatar stickers are not supported any more."

    .line 287
    .line 288
    invoke-direct {v0, v4}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    throw v0
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_0

    .line 292
    :catch_0
    move-exception v0

    .line 293
    move-object v10, v0

    .line 294
    :try_start_2
    sget-object v0, Lhbk;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object v4

    .line 300
    const-string v6, "com/google/android/apps/inputmethod/libs/expression/sticker/StickerPack$Builder"

    .line 301
    .line 302
    const-string v7, "parseFrom"

    .line 303
    .line 304
    const-string v5, "parseFrom(): Failed to build sticker"

    .line 305
    .line 306
    const/16 v8, 0x67

    .line 307
    .line 308
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 309
    .line 310
    .line 311
    :goto_6
    goto/16 :goto_1

    .line 312
    .line 313
    :cond_d
    sget-object v0, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 314
    .line 315
    iget-object v4, v3, Lhbi;->b:Landroid/net/Uri;

    .line 316
    .line 317
    if-eqz v4, :cond_1a

    .line 318
    .line 319
    invoke-virtual {v0, v4}, Landroid/net/Uri;->equals(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    move-result v0

    .line 323
    if-eqz v0, :cond_e

    .line 324
    .line 325
    invoke-virtual {v3}, Lhbi;->b()Lwys;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 334
    .line 335
    .line 336
    move-result v4

    .line 337
    if-nez v4, :cond_e

    .line 338
    .line 339
    const/4 v4, 0x0

    .line 340
    invoke-virtual {v0, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    check-cast v0, Lhbe;

    .line 345
    .line 346
    iget-object v0, v0, Lhbe;->a:Landroid/net/Uri;

    .line 347
    .line 348
    invoke-virtual {v3, v0}, Lhbi;->d(Landroid/net/Uri;)V

    .line 349
    .line 350
    .line 351
    :cond_e
    iget-object v0, v3, Lhbi;->g:Lwys;

    .line 352
    .line 353
    if-eqz v0, :cond_f

    .line 354
    .line 355
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    iput-object v0, v3, Lhbi;->h:Lwyx;

    .line 360
    .line 361
    goto :goto_7

    .line 362
    :cond_f
    iget-object v0, v3, Lhbi;->h:Lwyx;

    .line 363
    .line 364
    if-nez v0, :cond_10

    .line 365
    .line 366
    sget-object v0, Lxed;->a:Lwyx;

    .line 367
    .line 368
    iput-object v0, v3, Lhbi;->h:Lwyx;

    .line 369
    .line 370
    :cond_10
    :goto_7
    iget-object v5, v3, Lhbi;->a:Ljava/lang/String;

    .line 371
    .line 372
    if-eqz v5, :cond_13

    .line 373
    .line 374
    iget-object v6, v3, Lhbi;->b:Landroid/net/Uri;

    .line 375
    .line 376
    if-eqz v6, :cond_13

    .line 377
    .line 378
    iget-object v8, v3, Lhbi;->d:Lqnz;

    .line 379
    .line 380
    if-eqz v8, :cond_13

    .line 381
    .line 382
    iget-object v9, v3, Lhbi;->e:Lhbj;

    .line 383
    .line 384
    if-eqz v9, :cond_13

    .line 385
    .line 386
    iget-object v10, v3, Lhbi;->f:Ljava/lang/String;

    .line 387
    .line 388
    if-eqz v10, :cond_13

    .line 389
    .line 390
    iget-object v12, v3, Lhbi;->i:Ljava/lang/String;

    .line 391
    .line 392
    if-eqz v12, :cond_13

    .line 393
    .line 394
    new-instance v4, Lhbk;

    .line 395
    .line 396
    iget-object v7, v3, Lhbi;->c:Ljava/lang/String;

    .line 397
    .line 398
    iget-object v11, v3, Lhbi;->h:Lwyx;

    .line 399
    .line 400
    invoke-direct/range {v4 .. v12}, Lhbk;-><init>(Ljava/lang/String;Landroid/net/Uri;Ljava/lang/String;Lqnz;Lhbj;Ljava/lang/String;Lwyx;Ljava/lang/String;)V

    .line 401
    .line 402
    .line 403
    iget-object v0, v4, Lhbk;->b:Ljava/lang/String;

    .line 404
    .line 405
    const-string v3, "id is empty"

    .line 406
    .line 407
    invoke-static {v0, v3}, Lhbi;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 408
    .line 409
    .line 410
    iget-object v0, v4, Lhbk;->c:Landroid/net/Uri;

    .line 411
    .line 412
    const-string v3, "imageUri is null or empty"

    .line 413
    .line 414
    sget-object v5, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 415
    .line 416
    invoke-virtual {v5, v0}, Landroid/net/Uri;->equals(Ljava/lang/Object;)Z

    .line 417
    .line 418
    .line 419
    move-result v0

    .line 420
    if-nez v0, :cond_12

    .line 421
    .line 422
    iget-object v0, v4, Lhbk;->h:Ljava/lang/String;

    .line 423
    .line 424
    const-string v3, "categoryName is empty"

    .line 425
    .line 426
    invoke-static {v0, v3}, Lhbi;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 427
    .line 428
    .line 429
    iget-object v0, v4, Lhbk;->g:Lwyx;

    .line 430
    .line 431
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 432
    .line 433
    .line 434
    move-result v0

    .line 435
    if-nez v0, :cond_11

    .line 436
    .line 437
    invoke-virtual {p0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 438
    .line 439
    .line 440
    goto/16 :goto_8

    .line 441
    .line 442
    :cond_11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 443
    .line 444
    const-string v3, "stickers is empty"

    .line 445
    .line 446
    invoke-direct {v0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    throw v0

    .line 450
    :cond_12
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 451
    .line 452
    invoke-direct {v0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 453
    .line 454
    .line 455
    throw v0

    .line 456
    :cond_13
    new-instance v0, Ljava/lang/StringBuilder;

    .line 457
    .line 458
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 459
    .line 460
    .line 461
    iget-object v4, v3, Lhbi;->a:Ljava/lang/String;

    .line 462
    .line 463
    if-nez v4, :cond_14

    .line 464
    .line 465
    const-string v4, " id"

    .line 466
    .line 467
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 468
    .line 469
    .line 470
    :cond_14
    iget-object v4, v3, Lhbi;->b:Landroid/net/Uri;

    .line 471
    .line 472
    if-nez v4, :cond_15

    .line 473
    .line 474
    const-string v4, " imageUri"

    .line 475
    .line 476
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 477
    .line 478
    .line 479
    :cond_15
    iget-object v4, v3, Lhbi;->d:Lqnz;

    .line 480
    .line 481
    if-nez v4, :cond_16

    .line 482
    .line 483
    const-string v4, " networkRequestFeature"

    .line 484
    .line 485
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 486
    .line 487
    .line 488
    :cond_16
    iget-object v4, v3, Lhbi;->e:Lhbj;

    .line 489
    .line 490
    if-nez v4, :cond_17

    .line 491
    .line 492
    const-string v4, " tab"

    .line 493
    .line 494
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 495
    .line 496
    .line 497
    :cond_17
    iget-object v4, v3, Lhbi;->f:Ljava/lang/String;

    .line 498
    .line 499
    if-nez v4, :cond_18

    .line 500
    .line 501
    const-string v4, " author"

    .line 502
    .line 503
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 504
    .line 505
    .line 506
    :cond_18
    iget-object v3, v3, Lhbi;->i:Ljava/lang/String;

    .line 507
    .line 508
    if-nez v3, :cond_19

    .line 509
    .line 510
    const-string v3, " categoryName"

    .line 511
    .line 512
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 513
    .line 514
    .line 515
    :cond_19
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 516
    .line 517
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 518
    .line 519
    .line 520
    move-result-object v0

    .line 521
    const-string v4, "Missing required properties:"

    .line 522
    .line 523
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    invoke-direct {v3, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    throw v3

    .line 531
    :cond_1a
    const-string v0, "Property \"imageUri\" has not been set"

    .line 532
    .line 533
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 534
    .line 535
    invoke-direct {v3, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 536
    .line 537
    .line 538
    throw v3

    .line 539
    :cond_1b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 540
    .line 541
    const-string v3, "Avatar sticker packs are not supported anymore."

    .line 542
    .line 543
    invoke-direct {v0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 544
    .line 545
    .line 546
    throw v0

    .line 547
    :cond_1c
    const-string v0, "Null categoryName"

    .line 548
    .line 549
    new-instance v3, Ljava/lang/NullPointerException;

    .line 550
    .line 551
    invoke-direct {v3, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    throw v3

    .line 555
    :cond_1d
    const-string v0, "Null id"

    .line 556
    .line 557
    new-instance v3, Ljava/lang/NullPointerException;

    .line 558
    .line 559
    invoke-direct {v3, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 560
    .line 561
    .line 562
    throw v3
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_1

    .line 563
    :catch_1
    move-exception v0

    .line 564
    sget-object v3, Lhax;->a:Lxhg;

    .line 565
    .line 566
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 567
    .line 568
    .line 569
    move-result-object v3

    .line 570
    check-cast v3, Lxhd;

    .line 571
    .line 572
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    check-cast v0, Lxhd;

    .line 577
    .line 578
    const/16 v3, 0x76

    .line 579
    .line 580
    const-string v4, "ExpressiveStickerFetcher.java"

    .line 581
    .line 582
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/sticker/ExpressiveStickerFetcher"

    .line 583
    .line 584
    const-string v6, "parseStickerPacks"

    .line 585
    .line 586
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    check-cast v0, Lxhd;

    .line 591
    .line 592
    iget-object v2, v2, Lzvu;->c:Ljava/lang/String;

    .line 593
    .line 594
    const-string v3, "getStickerPacks(): sticker pack %s isn\'t valid"

    .line 595
    .line 596
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 597
    .line 598
    .line 599
    :goto_8
    goto/16 :goto_0

    .line 600
    .line 601
    :cond_1e
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 602
    .line 603
    .line 604
    move-result-object p0

    .line 605
    return-object p0
.end method
