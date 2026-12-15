.class final synthetic Laec;
.super Lacyn;
.source "PG"

# interfaces
.implements Lacxw;


# direct methods
.method public constructor <init>(Ljava/lang/Object;)V
    .locals 7

    .line 1
    const-class v3, Laee;

    .line 2
    .line 3
    const-string v5, "prune$camera_camera2_pipe(Ljava/util/List;Landroidx/camera/camera2/pipe/compat/CameraRequest;)Z"

    .line 4
    .line 5
    const/4 v6, 0x0

    .line 6
    const/4 v1, 0x2

    .line 7
    const-string v4, "prune"

    .line 8
    .line 9
    move-object v0, p0

    .line 10
    move-object v2, p1

    .line 11
    invoke-direct/range {v0 .. v6}, Lacyn;-><init>(ILjava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    check-cast v0, Ljava/util/List;

    .line 4
    .line 5
    move-object/from16 v1, p2

    .line 6
    .line 7
    check-cast v1, Lagq;

    .line 8
    .line 9
    const-string v2, "p0"

    .line 10
    .line 11
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    move-object/from16 v2, p0

    .line 15
    .line 16
    iget-object v2, v2, Laec;->c:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v2, Laee;

    .line 19
    .line 20
    const-string v2, "requests"

    .line 21
    .line 22
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    new-instance v2, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-eqz v4, :cond_1

    .line 39
    .line 40
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    move-object v5, v4

    .line 45
    check-cast v5, Lagq;

    .line 46
    .line 47
    instance-of v5, v5, Lafo;

    .line 48
    .line 49
    if-eqz v5, :cond_0

    .line 50
    .line 51
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    :cond_0
    goto :goto_0

    .line 55
    :cond_1
    invoke-interface {v0, v2}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 56
    .line 57
    .line 58
    invoke-static {v2}, Lzws;->aY(Ljava/lang/Iterable;)Ljava/util/List;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    const/4 v4, 0x0

    .line 71
    if-eqz v3, :cond_2

    .line 72
    .line 73
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    check-cast v3, Lagq;

    .line 78
    .line 79
    invoke-interface {v0, v4, v3}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_2
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    invoke-interface {v0, v2}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    :goto_2
    invoke-interface {v2}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    if-eqz v3, :cond_4

    .line 96
    .line 97
    invoke-interface {v2}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    check-cast v3, Lagq;

    .line 102
    .line 103
    instance-of v3, v3, Lafp;

    .line 104
    .line 105
    if-eqz v3, :cond_3

    .line 106
    .line 107
    invoke-interface {v2}, Ljava/util/ListIterator;->nextIndex()I

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    goto :goto_3

    .line 112
    :cond_3
    goto :goto_2

    .line 113
    :cond_4
    const/4 v2, -0x1

    .line 114
    :goto_3
    const/4 v5, 0x1

    .line 115
    if-lez v2, :cond_8

    .line 116
    .line 117
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v6

    .line 121
    const-string v7, "null cannot be cast to non-null type androidx.camera.camera2.pipe.compat.RequestCloseAll"

    .line 122
    .line 123
    invoke-static {v6, v7}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    check-cast v6, Lafp;

    .line 127
    .line 128
    move v7, v4

    .line 129
    :goto_4
    if-ge v7, v2, :cond_8

    .line 130
    .line 131
    invoke-interface {v0, v4}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v8

    .line 135
    check-cast v8, Lagq;

    .line 136
    .line 137
    instance-of v9, v8, Lafq;

    .line 138
    .line 139
    if-eqz v9, :cond_5

    .line 140
    .line 141
    move-object v9, v8

    .line 142
    check-cast v9, Lafq;

    .line 143
    .line 144
    iget-object v9, v9, Lafq;->b:Ladby;

    .line 145
    .line 146
    goto :goto_5

    .line 147
    :cond_5
    instance-of v9, v8, Lafp;

    .line 148
    .line 149
    if-eqz v9, :cond_6

    .line 150
    .line 151
    move-object v9, v8

    .line 152
    check-cast v9, Lafp;

    .line 153
    .line 154
    iget-object v9, v9, Lafp;->a:Ladby;

    .line 155
    .line 156
    goto :goto_5

    .line 157
    :cond_6
    const/4 v9, 0x0

    .line 158
    :goto_5
    if-eqz v9, :cond_7

    .line 159
    .line 160
    iget-object v10, v6, Lafp;->a:Ladby;

    .line 161
    .line 162
    new-instance v11, Ladp;

    .line 163
    .line 164
    invoke-direct {v11, v9, v5}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v10, v11}, Ladef;->z(Lacxs;)V

    .line 168
    .line 169
    .line 170
    :cond_7
    invoke-static {v8}, Laee;->h(Lagq;)V

    .line 171
    .line 172
    .line 173
    add-int/lit8 v7, v7, 0x1

    .line 174
    .line 175
    goto :goto_4

    .line 176
    :cond_8
    new-instance v2, Ljava/util/LinkedHashSet;

    .line 177
    .line 178
    invoke-direct {v2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 179
    .line 180
    .line 181
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 182
    .line 183
    .line 184
    move-result-object v6

    .line 185
    move v7, v4

    .line 186
    :goto_6
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 187
    .line 188
    .line 189
    move-result v8

    .line 190
    if-eqz v8, :cond_10

    .line 191
    .line 192
    add-int/lit8 v8, v7, 0x1

    .line 193
    .line 194
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v9

    .line 198
    check-cast v9, Lagq;

    .line 199
    .line 200
    instance-of v10, v9, Lafr;

    .line 201
    .line 202
    if-eqz v10, :cond_c

    .line 203
    .line 204
    move-object v10, v9

    .line 205
    check-cast v10, Lafr;

    .line 206
    .line 207
    iget-object v11, v10, Lafr;->a:Laga;

    .line 208
    .line 209
    iget-object v11, v11, Laga;->a:Ljava/lang/String;

    .line 210
    .line 211
    iget-object v10, v10, Lafr;->b:Ljava/util/List;

    .line 212
    .line 213
    new-instance v12, Laju;

    .line 214
    .line 215
    invoke-direct {v12, v11}, Laju;-><init>(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    invoke-static {v10, v12}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 219
    .line 220
    .line 221
    move-result-object v10

    .line 222
    invoke-static {v10}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 223
    .line 224
    .line 225
    move-result-object v10

    .line 226
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 227
    .line 228
    .line 229
    move-result v12

    .line 230
    move v13, v8

    .line 231
    :goto_7
    if-ge v13, v12, :cond_e

    .line 232
    .line 233
    invoke-interface {v0, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v14

    .line 237
    check-cast v14, Lagq;

    .line 238
    .line 239
    instance-of v15, v14, Lafq;

    .line 240
    .line 241
    if-eqz v15, :cond_9

    .line 242
    .line 243
    check-cast v14, Lafq;

    .line 244
    .line 245
    iget-object v14, v14, Lafq;->a:Ljava/lang/String;

    .line 246
    .line 247
    new-instance v15, Laju;

    .line 248
    .line 249
    invoke-direct {v15, v14}, Laju;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    invoke-interface {v10, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v14

    .line 256
    if-eqz v14, :cond_b

    .line 257
    .line 258
    goto :goto_8

    .line 259
    :cond_9
    instance-of v15, v14, Lafr;

    .line 260
    .line 261
    if-eqz v15, :cond_b

    .line 262
    .line 263
    check-cast v14, Lafr;

    .line 264
    .line 265
    iget-object v15, v14, Lafr;->a:Laga;

    .line 266
    .line 267
    iget-object v15, v15, Laga;->a:Ljava/lang/String;

    .line 268
    .line 269
    iget-object v14, v14, Lafr;->b:Ljava/util/List;

    .line 270
    .line 271
    new-instance v3, Laju;

    .line 272
    .line 273
    invoke-direct {v3, v15}, Laju;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    invoke-static {v14, v3}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 277
    .line 278
    .line 279
    move-result-object v3

    .line 280
    invoke-static {v3}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 281
    .line 282
    .line 283
    move-result-object v3

    .line 284
    invoke-static {v11, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    move-result v14

    .line 288
    if-nez v14, :cond_a

    .line 289
    .line 290
    invoke-static {v10, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    if-nez v3, :cond_b

    .line 295
    .line 296
    :cond_a
    :goto_8
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 297
    .line 298
    .line 299
    move-result-object v3

    .line 300
    goto :goto_a

    .line 301
    :cond_b
    add-int/lit8 v13, v13, 0x1

    .line 302
    .line 303
    goto :goto_7

    .line 304
    :cond_c
    instance-of v3, v9, Lafq;

    .line 305
    .line 306
    if-eqz v3, :cond_e

    .line 307
    .line 308
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 309
    .line 310
    .line 311
    move-result v3

    .line 312
    move v10, v8

    .line 313
    :goto_9
    if-ge v10, v3, :cond_e

    .line 314
    .line 315
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v11

    .line 319
    check-cast v11, Lagq;

    .line 320
    .line 321
    instance-of v12, v11, Lafq;

    .line 322
    .line 323
    if-eqz v12, :cond_d

    .line 324
    .line 325
    check-cast v11, Lafq;

    .line 326
    .line 327
    iget-object v11, v11, Lafq;->a:Ljava/lang/String;

    .line 328
    .line 329
    move-object v12, v9

    .line 330
    check-cast v12, Lafq;

    .line 331
    .line 332
    iget-object v12, v12, Lafq;->a:Ljava/lang/String;

    .line 333
    .line 334
    invoke-static {v11, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 335
    .line 336
    .line 337
    move-result v11

    .line 338
    if-eqz v11, :cond_d

    .line 339
    .line 340
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 341
    .line 342
    .line 343
    move-result-object v3

    .line 344
    goto :goto_a

    .line 345
    :cond_d
    add-int/lit8 v10, v10, 0x1

    .line 346
    .line 347
    goto :goto_9

    .line 348
    :cond_e
    const/4 v3, 0x0

    .line 349
    :goto_a
    if-eqz v3, :cond_f

    .line 350
    .line 351
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 352
    .line 353
    .line 354
    move-result v3

    .line 355
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    move-result-object v3

    .line 359
    check-cast v3, Lagq;

    .line 360
    .line 361
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 368
    .line 369
    .line 370
    move-result-object v7

    .line 371
    invoke-interface {v2, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 372
    .line 373
    .line 374
    instance-of v7, v9, Lafq;

    .line 375
    .line 376
    if-eqz v7, :cond_f

    .line 377
    .line 378
    instance-of v7, v3, Lafq;

    .line 379
    .line 380
    if-eqz v7, :cond_f

    .line 381
    .line 382
    check-cast v3, Lafq;

    .line 383
    .line 384
    iget-object v3, v3, Lafq;->b:Ladby;

    .line 385
    .line 386
    new-instance v7, Ladp;

    .line 387
    .line 388
    invoke-direct {v7, v9, v4}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v3, v7}, Ladef;->z(Lacxs;)V

    .line 392
    .line 393
    .line 394
    :cond_f
    move v7, v8

    .line 395
    goto/16 :goto_6

    .line 396
    .line 397
    :cond_10
    new-instance v3, Ljava/util/ArrayList;

    .line 398
    .line 399
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 400
    .line 401
    .line 402
    invoke-static {v2}, Lzws;->aZ(Ljava/lang/Iterable;)Ljava/util/List;

    .line 403
    .line 404
    .line 405
    move-result-object v2

    .line 406
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 407
    .line 408
    .line 409
    move-result-object v2

    .line 410
    :goto_b
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 411
    .line 412
    .line 413
    move-result v6

    .line 414
    if-eqz v6, :cond_11

    .line 415
    .line 416
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v6

    .line 420
    check-cast v6, Ljava/lang/Number;

    .line 421
    .line 422
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 423
    .line 424
    .line 425
    move-result v6

    .line 426
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 427
    .line 428
    .line 429
    move-result v7

    .line 430
    sub-int/2addr v6, v7

    .line 431
    invoke-interface {v0, v6}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v6

    .line 435
    invoke-interface {v3, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    goto :goto_b

    .line 439
    :cond_11
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 440
    .line 441
    .line 442
    move-result-object v2

    .line 443
    :goto_c
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 444
    .line 445
    .line 446
    move-result v3

    .line 447
    if-eqz v3, :cond_12

    .line 448
    .line 449
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v3

    .line 453
    check-cast v3, Lagq;

    .line 454
    .line 455
    invoke-static {v3}, Laee;->h(Lagq;)V

    .line 456
    .line 457
    .line 458
    goto :goto_c

    .line 459
    :cond_12
    if-eqz v1, :cond_19

    .line 460
    .line 461
    instance-of v2, v1, Lafr;

    .line 462
    .line 463
    if-eqz v2, :cond_19

    .line 464
    .line 465
    check-cast v1, Lafr;

    .line 466
    .line 467
    iget-object v2, v1, Lafr;->a:Laga;

    .line 468
    .line 469
    iget-object v1, v1, Lafr;->b:Ljava/util/List;

    .line 470
    .line 471
    new-instance v3, Laju;

    .line 472
    .line 473
    iget-object v2, v2, Laga;->a:Ljava/lang/String;

    .line 474
    .line 475
    invoke-direct {v3, v2}, Laju;-><init>(Ljava/lang/String;)V

    .line 476
    .line 477
    .line 478
    invoke-static {v1, v3}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 479
    .line 480
    .line 481
    move-result-object v1

    .line 482
    invoke-static {v1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 483
    .line 484
    .line 485
    move-result-object v1

    .line 486
    instance-of v3, v0, Ljava/util/Collection;

    .line 487
    .line 488
    if-eqz v3, :cond_13

    .line 489
    .line 490
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 491
    .line 492
    .line 493
    move-result v3

    .line 494
    if-nez v3, :cond_19

    .line 495
    .line 496
    :cond_13
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    :goto_d
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 501
    .line 502
    .line 503
    move-result v3

    .line 504
    if-eqz v3, :cond_19

    .line 505
    .line 506
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 507
    .line 508
    .line 509
    move-result-object v3

    .line 510
    check-cast v3, Lagq;

    .line 511
    .line 512
    instance-of v6, v3, Lafp;

    .line 513
    .line 514
    if-nez v6, :cond_16

    .line 515
    .line 516
    instance-of v6, v3, Lafq;

    .line 517
    .line 518
    if-eqz v6, :cond_14

    .line 519
    .line 520
    check-cast v3, Lafq;

    .line 521
    .line 522
    iget-object v3, v3, Lafq;->a:Ljava/lang/String;

    .line 523
    .line 524
    new-instance v6, Laju;

    .line 525
    .line 526
    invoke-direct {v6, v3}, Laju;-><init>(Ljava/lang/String;)V

    .line 527
    .line 528
    .line 529
    invoke-interface {v1, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 530
    .line 531
    .line 532
    move-result v3

    .line 533
    goto :goto_f

    .line 534
    :cond_14
    instance-of v6, v3, Lafr;

    .line 535
    .line 536
    if-eqz v6, :cond_17

    .line 537
    .line 538
    check-cast v3, Lafr;

    .line 539
    .line 540
    iget-object v6, v3, Lafr;->b:Ljava/util/List;

    .line 541
    .line 542
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 543
    .line 544
    .line 545
    move-result v7

    .line 546
    if-eqz v7, :cond_15

    .line 547
    .line 548
    iget-object v3, v3, Lafr;->a:Laga;

    .line 549
    .line 550
    iget-object v3, v3, Laga;->a:Ljava/lang/String;

    .line 551
    .line 552
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 553
    .line 554
    .line 555
    move-result v3

    .line 556
    if-nez v3, :cond_17

    .line 557
    .line 558
    goto :goto_e

    .line 559
    :cond_15
    iget-object v3, v3, Lafr;->a:Laga;

    .line 560
    .line 561
    iget-object v3, v3, Laga;->a:Ljava/lang/String;

    .line 562
    .line 563
    new-instance v7, Laju;

    .line 564
    .line 565
    invoke-direct {v7, v3}, Laju;-><init>(Ljava/lang/String;)V

    .line 566
    .line 567
    .line 568
    invoke-static {v6, v7}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 569
    .line 570
    .line 571
    move-result-object v3

    .line 572
    invoke-static {v3}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 573
    .line 574
    .line 575
    move-result-object v3

    .line 576
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 577
    .line 578
    .line 579
    move-result v3

    .line 580
    if-nez v3, :cond_17

    .line 581
    .line 582
    :cond_16
    :goto_e
    move v3, v5

    .line 583
    goto :goto_f

    .line 584
    :cond_17
    move v3, v4

    .line 585
    :goto_f
    if-eqz v3, :cond_18

    .line 586
    .line 587
    move v4, v5

    .line 588
    goto :goto_10

    .line 589
    :cond_18
    goto :goto_d

    .line 590
    :cond_19
    :goto_10
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    return-object v0
.end method
