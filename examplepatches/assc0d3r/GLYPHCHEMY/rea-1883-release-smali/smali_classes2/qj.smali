.class public final synthetic Lqj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field public final synthetic a:Lql;


# direct methods
.method public synthetic constructor <init>(Lql;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqj;->a:Lql;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 20

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    move-object/from16 v2, p0

    .line 12
    .line 13
    iget-object v2, v2, Lqj;->a:Lql;

    .line 14
    .line 15
    iget-object v3, v2, Lql;->a:Ljava/util/Collection;

    .line 16
    .line 17
    invoke-interface {v3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    if-eqz v4, :cond_0

    .line 26
    .line 27
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    check-cast v4, Lans;

    .line 32
    .line 33
    iget-boolean v5, v2, Lql;->b:Z

    .line 34
    .line 35
    invoke-static {v4, v5}, Ljz;->B(Lans;Z)Lasu;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    invoke-interface {v0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    iget-object v4, v4, Lans;->j:Latk;

    .line 43
    .line 44
    const-string v5, "getCurrentConfig(...)"

    .line 45
    .line 46
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iget-object v2, v2, Lql;->c:Laqz;

    .line 54
    .line 55
    const/4 v3, -0x1

    .line 56
    if-eqz v2, :cond_1

    .line 57
    .line 58
    new-instance v4, Lsy;

    .line 59
    .line 60
    invoke-direct {v4, v2}, Lsy;-><init>(Laqz;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v4, v3}, Lsy;->a(I)I

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    goto :goto_1

    .line 68
    :cond_1
    move v2, v3

    .line 69
    :goto_1
    const-wide/16 v4, 0x1

    .line 70
    .line 71
    const/4 v6, 0x6

    .line 72
    const/4 v7, 0x5

    .line 73
    const/4 v8, 0x0

    .line 74
    const/4 v9, 0x1

    .line 75
    const-string v10, "CXCP"

    .line 76
    .line 77
    if-eq v2, v7, :cond_8

    .line 78
    .line 79
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-nez v2, :cond_2

    .line 84
    .line 85
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 90
    .line 91
    .line 92
    move-result v11

    .line 93
    if-eqz v11, :cond_2

    .line 94
    .line 95
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v11

    .line 99
    check-cast v11, Lasu;

    .line 100
    .line 101
    invoke-virtual {v11}, Lasu;->b()I

    .line 102
    .line 103
    .line 104
    move-result v11

    .line 105
    if-eq v11, v7, :cond_8

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_2
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 109
    .line 110
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 111
    .line 112
    .line 113
    sget-object v7, Lxy;->a:Laqw;

    .line 114
    .line 115
    new-instance v7, Ljava/util/ArrayList;

    .line 116
    .line 117
    invoke-direct {v7, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 118
    .line 119
    .line 120
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 121
    .line 122
    .line 123
    move-result-object v11

    .line 124
    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 125
    .line 126
    .line 127
    move-result v12

    .line 128
    if-eqz v12, :cond_7

    .line 129
    .line 130
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v12

    .line 134
    check-cast v12, Lasu;

    .line 135
    .line 136
    invoke-virtual {v12}, Lasu;->d()Laqz;

    .line 137
    .line 138
    .line 139
    move-result-object v13

    .line 140
    sget-object v14, Lxy;->a:Laqw;

    .line 141
    .line 142
    invoke-interface {v13, v14}, Laqz;->v(Laqw;)Z

    .line 143
    .line 144
    .line 145
    move-result v13

    .line 146
    if-eqz v13, :cond_6

    .line 147
    .line 148
    invoke-virtual {v12}, Lasu;->g()Ljava/util/List;

    .line 149
    .line 150
    .line 151
    move-result-object v11

    .line 152
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 153
    .line 154
    .line 155
    move-result v11

    .line 156
    if-eq v11, v9, :cond_3

    .line 157
    .line 158
    invoke-static {v10, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 159
    .line 160
    .line 161
    move-result v6

    .line 162
    if-eqz v6, :cond_a

    .line 163
    .line 164
    invoke-virtual {v12}, Lasu;->g()Ljava/util/List;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 169
    .line 170
    .line 171
    move-result v6

    .line 172
    new-instance v7, Ljava/lang/StringBuilder;

    .line 173
    .line 174
    const-string v11, "StreamUseCaseUtil: SessionConfig has stream use case but also contains "

    .line 175
    .line 176
    invoke-direct {v7, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    const-string v6, " surfaces, abort populateSurfaceToStreamUseCaseMapping()."

    .line 183
    .line 184
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v6

    .line 191
    invoke-static {v10, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 192
    .line 193
    .line 194
    goto/16 :goto_6

    .line 195
    .line 196
    :cond_3
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 197
    .line 198
    .line 199
    move-result-object v6

    .line 200
    move v11, v8

    .line 201
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 202
    .line 203
    .line 204
    move-result v12

    .line 205
    if-eqz v12, :cond_7

    .line 206
    .line 207
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v12

    .line 211
    check-cast v12, Lasu;

    .line 212
    .line 213
    invoke-virtual {v7, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v13

    .line 217
    check-cast v13, Latk;

    .line 218
    .line 219
    invoke-interface {v13}, Latk;->l()Latm;

    .line 220
    .line 221
    .line 222
    move-result-object v13

    .line 223
    sget-object v14, Latm;->f:Latm;

    .line 224
    .line 225
    const-string v15, "getSurfaces(...)"

    .line 226
    .line 227
    if-ne v13, v14, :cond_4

    .line 228
    .line 229
    invoke-virtual {v12}, Lasu;->g()Ljava/util/List;

    .line 230
    .line 231
    .line 232
    move-result-object v13

    .line 233
    invoke-static {v13, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    invoke-interface {v13}, Ljava/util/Collection;->isEmpty()Z

    .line 237
    .line 238
    .line 239
    move-result v13

    .line 240
    xor-int/2addr v13, v9

    .line 241
    const-string v14, "MeteringRepeating should contain a surface"

    .line 242
    .line 243
    invoke-static {v13, v14}, Lbou;->i(ZLjava/lang/String;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v12}, Lasu;->g()Ljava/util/List;

    .line 247
    .line 248
    .line 249
    move-result-object v12

    .line 250
    invoke-interface {v12, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v12

    .line 254
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 255
    .line 256
    .line 257
    move-result-object v13

    .line 258
    invoke-interface {v2, v12, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    goto :goto_5

    .line 262
    :cond_4
    invoke-virtual {v12}, Lasu;->d()Laqz;

    .line 263
    .line 264
    .line 265
    move-result-object v13

    .line 266
    sget-object v14, Lxy;->a:Laqw;

    .line 267
    .line 268
    invoke-interface {v13, v14}, Laqz;->v(Laqw;)Z

    .line 269
    .line 270
    .line 271
    move-result v13

    .line 272
    if-eqz v13, :cond_5

    .line 273
    .line 274
    invoke-virtual {v12}, Lasu;->g()Ljava/util/List;

    .line 275
    .line 276
    .line 277
    move-result-object v13

    .line 278
    invoke-static {v13, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    invoke-interface {v13}, Ljava/util/Collection;->isEmpty()Z

    .line 282
    .line 283
    .line 284
    move-result v13

    .line 285
    if-nez v13, :cond_5

    .line 286
    .line 287
    invoke-virtual {v12}, Lasu;->g()Ljava/util/List;

    .line 288
    .line 289
    .line 290
    move-result-object v13

    .line 291
    invoke-interface {v13, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v13

    .line 295
    invoke-virtual {v12}, Lasu;->d()Laqz;

    .line 296
    .line 297
    .line 298
    move-result-object v12

    .line 299
    invoke-interface {v12, v14}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v12

    .line 303
    invoke-static {v12}, Lacyo;->c(Ljava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    invoke-interface {v2, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    :cond_5
    :goto_5
    add-int/lit8 v11, v11, 0x1

    .line 310
    .line 311
    goto :goto_4

    .line 312
    :cond_6
    goto/16 :goto_3

    .line 313
    .line 314
    :cond_7
    const/4 v6, 0x3

    .line 315
    invoke-static {v10, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 316
    .line 317
    .line 318
    move-result v6

    .line 319
    if-eqz v6, :cond_a

    .line 320
    .line 321
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    goto :goto_6

    .line 325
    :cond_8
    invoke-static {v10, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 326
    .line 327
    .line 328
    move-result v2

    .line 329
    if-eqz v2, :cond_9

    .line 330
    .line 331
    const-string v2, "ZSL in populateSurfaceToStreamUseCaseMapping()"

    .line 332
    .line 333
    invoke-static {v10, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 334
    .line 335
    .line 336
    :cond_9
    sget-object v2, Lacup;->a:Lacup;

    .line 337
    .line 338
    :cond_a
    :goto_6
    new-instance v6, Ljava/util/LinkedHashMap;

    .line 339
    .line 340
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    .line 341
    .line 342
    .line 343
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 344
    .line 345
    .line 346
    move-result-object v7

    .line 347
    :goto_7
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 348
    .line 349
    .line 350
    move-result v10

    .line 351
    const/4 v11, 0x0

    .line 352
    if-eqz v10, :cond_e

    .line 353
    .line 354
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v10

    .line 358
    check-cast v10, Lasu;

    .line 359
    .line 360
    invoke-virtual {v10}, Lasu;->g()Ljava/util/List;

    .line 361
    .line 362
    .line 363
    move-result-object v12

    .line 364
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 365
    .line 366
    .line 367
    move-result-object v12

    .line 368
    :goto_8
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 369
    .line 370
    .line 371
    move-result v13

    .line 372
    if-eqz v13, :cond_d

    .line 373
    .line 374
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    move-result-object v13

    .line 378
    check-cast v13, Lard;

    .line 379
    .line 380
    invoke-virtual {v10}, Lasu;->d()Laqz;

    .line 381
    .line 382
    .line 383
    move-result-object v14

    .line 384
    sget-object v15, Lsy;->g:Laqw;

    .line 385
    .line 386
    invoke-interface {v14, v15, v11}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    move-result-object v14

    .line 390
    check-cast v14, Ljava/lang/Long;

    .line 391
    .line 392
    if-eqz v14, :cond_b

    .line 393
    .line 394
    invoke-virtual {v14}, Ljava/lang/Long;->longValue()J

    .line 395
    .line 396
    .line 397
    move-result-wide v14

    .line 398
    goto :goto_9

    .line 399
    :cond_b
    iget-object v14, v13, Lard;->n:Ljava/lang/Class;

    .line 400
    .line 401
    const-class v15, Landroid/media/MediaCodec;

    .line 402
    .line 403
    invoke-static {v14, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 404
    .line 405
    .line 406
    move-result v14

    .line 407
    if-eq v9, v14, :cond_c

    .line 408
    .line 409
    const-wide/16 v14, 0x0

    .line 410
    .line 411
    goto :goto_9

    .line 412
    :cond_c
    move-wide v14, v4

    .line 413
    :goto_9
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 414
    .line 415
    .line 416
    move-result-object v14

    .line 417
    invoke-interface {v6, v13, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    goto :goto_8

    .line 421
    :cond_d
    goto :goto_7

    .line 422
    :cond_e
    new-instance v4, Ljava/util/LinkedHashMap;

    .line 423
    .line 424
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 425
    .line 426
    .line 427
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    .line 428
    .line 429
    .line 430
    move-result v5

    .line 431
    :goto_a
    if-ge v8, v5, :cond_14

    .line 432
    .line 433
    invoke-interface {v0, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 434
    .line 435
    .line 436
    move-result-object v7

    .line 437
    check-cast v7, Lasu;

    .line 438
    .line 439
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    move-result-object v9

    .line 443
    check-cast v9, Latk;

    .line 444
    .line 445
    new-instance v10, Lsy;

    .line 446
    .line 447
    invoke-direct {v10, v9}, Lsy;-><init>(Laqz;)V

    .line 448
    .line 449
    .line 450
    iget-object v9, v10, Lyf;->q:Laqz;

    .line 451
    .line 452
    sget-object v12, Lsy;->k:Laqw;

    .line 453
    .line 454
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 455
    .line 456
    .line 457
    move-result-object v13

    .line 458
    invoke-interface {v9, v12, v13}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 459
    .line 460
    .line 461
    move-result-object v12

    .line 462
    invoke-static {v12}, Lacyo;->c(Ljava/lang/Object;)V

    .line 463
    .line 464
    .line 465
    check-cast v12, Ljava/lang/Number;

    .line 466
    .line 467
    invoke-virtual {v12}, Ljava/lang/Number;->intValue()I

    .line 468
    .line 469
    .line 470
    move-result v12

    .line 471
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 472
    .line 473
    .line 474
    move-result-object v12

    .line 475
    invoke-virtual {v12}, Ljava/lang/Number;->intValue()I

    .line 476
    .line 477
    .line 478
    move-result v13

    .line 479
    if-ne v13, v3, :cond_f

    .line 480
    .line 481
    move-object v15, v11

    .line 482
    goto :goto_b

    .line 483
    :cond_f
    move-object v15, v12

    .line 484
    :goto_b
    sget-object v12, Lsy;->i:Laqw;

    .line 485
    .line 486
    invoke-interface {v9, v12, v11}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v12

    .line 490
    move-object/from16 v16, v12

    .line 491
    .line 492
    check-cast v16, Ljava/lang/Integer;

    .line 493
    .line 494
    sget-object v12, Lsy;->j:Laqw;

    .line 495
    .line 496
    invoke-interface {v9, v12, v11}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object v12

    .line 500
    move-object/from16 v17, v12

    .line 501
    .line 502
    check-cast v17, Ljava/lang/Long;

    .line 503
    .line 504
    sget-object v12, Lsy;->n:Laqw;

    .line 505
    .line 506
    invoke-interface {v9, v12, v11}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 507
    .line 508
    .line 509
    move-result-object v9

    .line 510
    move-object/from16 v18, v9

    .line 511
    .line 512
    check-cast v18, Ljava/lang/Integer;

    .line 513
    .line 514
    sget v9, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 515
    .line 516
    const/16 v12, 0x1f

    .line 517
    .line 518
    if-lt v9, v12, :cond_10

    .line 519
    .line 520
    invoke-virtual {v10}, Lsy;->g()Ljava/util/Set;

    .line 521
    .line 522
    .line 523
    move-result-object v9

    .line 524
    move-object/from16 v19, v9

    .line 525
    .line 526
    goto :goto_c

    .line 527
    :cond_10
    move-object/from16 v19, v11

    .line 528
    .line 529
    :goto_c
    invoke-virtual {v7}, Lasu;->g()Ljava/util/List;

    .line 530
    .line 531
    .line 532
    move-result-object v7

    .line 533
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 534
    .line 535
    .line 536
    move-result-object v7

    .line 537
    :goto_d
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 538
    .line 539
    .line 540
    move-result v9

    .line 541
    if-eqz v9, :cond_13

    .line 542
    .line 543
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 544
    .line 545
    .line 546
    move-result-object v9

    .line 547
    check-cast v9, Lard;

    .line 548
    .line 549
    invoke-interface {v2, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v10

    .line 553
    move-object v13, v10

    .line 554
    check-cast v13, Ljava/lang/Long;

    .line 555
    .line 556
    invoke-interface {v6, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v10

    .line 560
    move-object v14, v10

    .line 561
    check-cast v14, Ljava/lang/Long;

    .line 562
    .line 563
    if-nez v13, :cond_11

    .line 564
    .line 565
    if-nez v14, :cond_11

    .line 566
    .line 567
    if-nez v15, :cond_11

    .line 568
    .line 569
    if-nez v16, :cond_11

    .line 570
    .line 571
    if-nez v17, :cond_11

    .line 572
    .line 573
    if-nez v18, :cond_11

    .line 574
    .line 575
    if-eqz v19, :cond_12

    .line 576
    .line 577
    :cond_11
    new-instance v12, Lqs;

    .line 578
    .line 579
    invoke-direct/range {v12 .. v19}, Lqs;-><init>(Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Long;Ljava/lang/Integer;Ljava/util/Set;)V

    .line 580
    .line 581
    .line 582
    invoke-interface {v4, v9, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    :cond_12
    goto :goto_d

    .line 586
    :cond_13
    add-int/lit8 v8, v8, 0x1

    .line 587
    .line 588
    goto/16 :goto_a

    .line 589
    .line 590
    :cond_14
    return-object v4
.end method
