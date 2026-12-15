.class public final Laqj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lasa;


# instance fields
.field public final synthetic a:Laqk;


# direct methods
.method public constructor <init>(Laqk;)V
    .locals 0

    .line 1
    iput-object p1, p0, Laqj;->a:Laqk;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Laqj;->a:Laqk;

    .line 4
    .line 5
    iget-object v2, v0, Laqk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    move-object/from16 v3, p1

    .line 8
    .line 9
    check-cast v3, Ljava/util/List;

    .line 10
    .line 11
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_17

    .line 16
    .line 17
    iget-object v2, v0, Laqk;->k:Lpe;

    .line 18
    .line 19
    if-eqz v2, :cond_17

    .line 20
    .line 21
    iget-object v4, v0, Laqk;->d:Laqo;

    .line 22
    .line 23
    if-eqz v4, :cond_17

    .line 24
    .line 25
    iget-object v5, v0, Laqk;->l:Lkew;

    .line 26
    .line 27
    if-eqz v5, :cond_17

    .line 28
    .line 29
    const/16 v6, 0xa

    .line 30
    .line 31
    if-eqz v3, :cond_0

    .line 32
    .line 33
    new-instance v7, Ljava/util/ArrayList;

    .line 34
    .line 35
    invoke-static {v3, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 36
    .line 37
    .line 38
    move-result v8

    .line 39
    invoke-direct {v7, v8}, Ljava/util/ArrayList;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v8

    .line 50
    if-eqz v8, :cond_1

    .line 51
    .line 52
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    check-cast v8, Lakr;

    .line 57
    .line 58
    invoke-virtual {v8}, Lakr;->a()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v8

    .line 62
    invoke-interface {v7, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    sget-object v7, Lacuo;->a:Lacuo;

    .line 67
    .line 68
    :cond_1
    const/4 v8, 0x0

    .line 69
    :try_start_0
    iget-object v0, v0, Laqk;->g:Ljava/util/List;

    .line 70
    .line 71
    iget-object v9, v2, Lpe;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 72
    .line 73
    invoke-virtual {v9}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 74
    .line 75
    .line 76
    move-result v9

    .line 77
    if-eqz v9, :cond_2

    .line 78
    .line 79
    sget-object v9, Lacuo;->a:Lacuo;

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_2
    invoke-virtual {v2, v7}, Lpe;->b(Ljava/util/List;)Ljava/util/Set;

    .line 83
    .line 84
    .line 85
    move-result-object v9

    .line 86
    invoke-static {v9}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 87
    .line 88
    .line 89
    move-result-object v9

    .line 90
    :goto_1
    const-string v10, "getAvailableCameraIds(...)"

    .line 91
    .line 92
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    new-instance v10, Ljava/util/ArrayList;

    .line 96
    .line 97
    invoke-static {v9, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 98
    .line 99
    .line 100
    move-result v11

    .line 101
    invoke-direct {v10, v11}, Ljava/util/ArrayList;-><init>(I)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 105
    .line 106
    .line 107
    move-result-object v9

    .line 108
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 109
    .line 110
    .line 111
    move-result v11

    .line 112
    if-eqz v11, :cond_3

    .line 113
    .line 114
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v11

    .line 118
    check-cast v11, Ljava/lang/String;

    .line 119
    .line 120
    invoke-static {v11}, Lacyo;->c(Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    invoke-static {v11}, Laki;->g(Ljava/lang/String;)Lakr;

    .line 124
    .line 125
    .line 126
    move-result-object v11

    .line 127
    invoke-interface {v10, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    goto :goto_2

    .line 131
    :cond_3
    invoke-static {v0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-static {v10}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 136
    .line 137
    .line 138
    move-result-object v9

    .line 139
    invoke-static {v0, v9}, Lzws;->U(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 144
    .line 145
    .line 146
    move-result v9

    .line 147
    if-nez v9, :cond_b

    .line 148
    .line 149
    invoke-virtual {v4}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    const-string v9, "removedCameras"

    .line 154
    .line 155
    invoke-static {v0, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    iget-boolean v9, v5, Lkew;->a:Z

    .line 159
    .line 160
    if-nez v9, :cond_b

    .line 161
    .line 162
    iget-object v5, v5, Lkew;->c:Ljava/lang/Object;

    .line 163
    .line 164
    move-object v9, v5

    .line 165
    check-cast v9, Laqs;

    .line 166
    .line 167
    iget-boolean v9, v9, Laqs;->a:Z

    .line 168
    .line 169
    if-nez v9, :cond_4

    .line 170
    .line 171
    move-object v10, v5

    .line 172
    check-cast v10, Laqs;

    .line 173
    .line 174
    iget-boolean v10, v10, Laqs;->b:Z

    .line 175
    .line 176
    if-eqz v10, :cond_b

    .line 177
    .line 178
    :cond_4
    const-string v10, "DEFAULT_BACK_CAMERA"

    .line 179
    .line 180
    sget-object v11, Laku;->b:Laku;

    .line 181
    .line 182
    invoke-static {v11, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    invoke-static {v4, v11}, Lkew;->a(Ljava/util/Set;Laku;)Z

    .line 186
    .line 187
    .line 188
    move-result v10

    .line 189
    const-string v12, "DEFAULT_FRONT_CAMERA"

    .line 190
    .line 191
    sget-object v13, Laku;->a:Laku;

    .line 192
    .line 193
    invoke-static {v13, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    invoke-static {v4, v13}, Lkew;->a(Ljava/util/Set;Laku;)Z

    .line 197
    .line 198
    .line 199
    move-result v12

    .line 200
    new-instance v14, Ljava/util/ArrayList;

    .line 201
    .line 202
    invoke-static {v0, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 203
    .line 204
    .line 205
    move-result v15

    .line 206
    invoke-direct {v14, v15}, Ljava/util/ArrayList;-><init>(I)V

    .line 207
    .line 208
    .line 209
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v15

    .line 217
    if-eqz v15, :cond_5

    .line 218
    .line 219
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v15

    .line 223
    check-cast v15, Lakr;

    .line 224
    .line 225
    invoke-virtual {v15}, Lakr;->a()Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v15

    .line 229
    invoke-interface {v14, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 230
    .line 231
    .line 232
    goto :goto_3

    .line 233
    :cond_5
    invoke-static {v14}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    new-instance v14, Ljava/util/ArrayList;

    .line 238
    .line 239
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 240
    .line 241
    .line 242
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 243
    .line 244
    .line 245
    move-result-object v4

    .line 246
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 247
    .line 248
    .line 249
    move-result v15

    .line 250
    if-eqz v15, :cond_7

    .line 251
    .line 252
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v15

    .line 256
    move-object/from16 v16, v15

    .line 257
    .line 258
    check-cast v16, Laqf;

    .line 259
    .line 260
    invoke-interface/range {v16 .. v16}, Laqf;->d()Laqd;

    .line 261
    .line 262
    .line 263
    move-result-object v16

    .line 264
    invoke-interface/range {v16 .. v16}, Laqd;->l()Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v3

    .line 268
    invoke-interface {v0, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 269
    .line 270
    .line 271
    move-result v3

    .line 272
    if-nez v3, :cond_6

    .line 273
    .line 274
    invoke-interface {v14, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 275
    .line 276
    .line 277
    :cond_6
    goto :goto_4

    .line 278
    :cond_7
    invoke-static {v14}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    const-string v3, "DEFAULT_BACK_CAMERA"

    .line 283
    .line 284
    invoke-static {v11, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    invoke-static {v0, v11}, Lkew;->a(Ljava/util/Set;Laku;)Z

    .line 288
    .line 289
    .line 290
    move-result v3

    .line 291
    const-string v4, "DEFAULT_FRONT_CAMERA"

    .line 292
    .line 293
    invoke-static {v13, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    invoke-static {v0, v13}, Lkew;->a(Ljava/util/Set;Laku;)Z

    .line 297
    .line 298
    .line 299
    move-result v0

    .line 300
    if-eqz v9, :cond_8

    .line 301
    .line 302
    if-eqz v10, :cond_8

    .line 303
    .line 304
    if-nez v3, :cond_8

    .line 305
    .line 306
    const/4 v3, 0x1

    .line 307
    goto :goto_5

    .line 308
    :cond_8
    move v3, v8

    .line 309
    :goto_5
    check-cast v5, Laqs;

    .line 310
    .line 311
    iget-boolean v4, v5, Laqs;->b:Z

    .line 312
    .line 313
    if-eqz v4, :cond_9

    .line 314
    .line 315
    if-eqz v12, :cond_9

    .line 316
    .line 317
    if-nez v0, :cond_9

    .line 318
    .line 319
    const/4 v0, 0x1

    .line 320
    goto :goto_6

    .line 321
    :cond_9
    move v0, v8

    .line 322
    :goto_6
    if-nez v3, :cond_a

    .line 323
    .line 324
    if-eqz v0, :cond_b

    .line 325
    .line 326
    :cond_a
    const-string v0, "CameraPresencePrvdr"

    .line 327
    .line 328
    const-string v3, "Camera removal update invalid. Aborting."

    .line 329
    .line 330
    invoke-static {v0, v3}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 331
    .line 332
    .line 333
    return-void

    .line 334
    :catch_0
    move-exception v0

    .line 335
    const-string v3, "CameraPresencePrvdr"

    .line 336
    .line 337
    const-string v4, "Failed to interrogate camera factory. Falling back to full update."

    .line 338
    .line 339
    invoke-static {v3, v4, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 340
    .line 341
    .line 342
    :cond_b
    :try_start_1
    invoke-virtual {v2, v7}, Lpe;->e(Ljava/util/List;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_3

    .line 343
    .line 344
    .line 345
    invoke-virtual {v2}, Lpe;->c()Ljava/util/Set;

    .line 346
    .line 347
    .line 348
    move-result-object v0

    .line 349
    new-instance v2, Ljava/util/ArrayList;

    .line 350
    .line 351
    invoke-static {v0, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 352
    .line 353
    .line 354
    move-result v3

    .line 355
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 356
    .line 357
    .line 358
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 363
    .line 364
    .line 365
    move-result v3

    .line 366
    if-eqz v3, :cond_c

    .line 367
    .line 368
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    check-cast v3, Ljava/lang/String;

    .line 373
    .line 374
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 375
    .line 376
    .line 377
    invoke-static {v3}, Laki;->g(Ljava/lang/String;)Lakr;

    .line 378
    .line 379
    .line 380
    move-result-object v3

    .line 381
    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 382
    .line 383
    .line 384
    goto :goto_7

    .line 385
    :cond_c
    iget-object v1, v1, Laqj;->a:Laqk;

    .line 386
    .line 387
    iget-object v0, v1, Laqk;->g:Ljava/util/List;

    .line 388
    .line 389
    invoke-static {v2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 390
    .line 391
    .line 392
    move-result v0

    .line 393
    if-nez v0, :cond_17

    .line 394
    .line 395
    iget-object v0, v1, Laqk;->g:Ljava/util/List;

    .line 396
    .line 397
    invoke-static {v0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 398
    .line 399
    .line 400
    move-result-object v3

    .line 401
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 402
    .line 403
    .line 404
    move-result v0

    .line 405
    if-nez v0, :cond_17

    .line 406
    .line 407
    iget-object v4, v1, Laqk;->b:Ljava/lang/Object;

    .line 408
    .line 409
    monitor-enter v4

    .line 410
    :try_start_2
    iget-object v0, v1, Laqk;->c:Ljava/util/concurrent/ScheduledFuture;

    .line 411
    .line 412
    const/4 v5, 0x3

    .line 413
    if-eqz v0, :cond_d

    .line 414
    .line 415
    const-string v0, "CameraPresencePrvdr"

    .line 416
    .line 417
    invoke-static {v0, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 418
    .line 419
    .line 420
    iget-object v0, v1, Laqk;->c:Ljava/util/concurrent/ScheduledFuture;

    .line 421
    .line 422
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 423
    .line 424
    .line 425
    invoke-interface {v0, v8}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 426
    .line 427
    .line 428
    const/4 v0, 0x0

    .line 429
    iput-object v0, v1, Laqk;->c:Ljava/util/concurrent/ScheduledFuture;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 430
    .line 431
    :cond_d
    monitor-exit v4

    .line 432
    invoke-static {v3}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 433
    .line 434
    .line 435
    move-result-object v0

    .line 436
    invoke-static {v2}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 437
    .line 438
    .line 439
    move-result-object v4

    .line 440
    invoke-static {v4, v0}, Lzws;->U(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 441
    .line 442
    .line 443
    move-result-object v7

    .line 444
    invoke-static {v0, v4}, Lzws;->U(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 445
    .line 446
    .line 447
    move-result-object v4

    .line 448
    new-instance v9, Ljava/util/ArrayList;

    .line 449
    .line 450
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 451
    .line 452
    .line 453
    new-instance v0, Ljava/util/ArrayList;

    .line 454
    .line 455
    invoke-static {v2, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 456
    .line 457
    .line 458
    move-result v10

    .line 459
    invoke-direct {v0, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 460
    .line 461
    .line 462
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 463
    .line 464
    .line 465
    move-result-object v10

    .line 466
    :goto_8
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 467
    .line 468
    .line 469
    move-result v11

    .line 470
    if-eqz v11, :cond_e

    .line 471
    .line 472
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v11

    .line 476
    check-cast v11, Lakr;

    .line 477
    .line 478
    invoke-virtual {v11}, Lakr;->a()Ljava/lang/String;

    .line 479
    .line 480
    .line 481
    move-result-object v11

    .line 482
    invoke-interface {v0, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 483
    .line 484
    .line 485
    goto :goto_8

    .line 486
    :cond_e
    :try_start_3
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 487
    .line 488
    .line 489
    move-result-object v10

    .line 490
    :goto_9
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 491
    .line 492
    .line 493
    move-result v11

    .line 494
    if-eqz v11, :cond_f

    .line 495
    .line 496
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object v11

    .line 500
    check-cast v11, Lakr;

    .line 501
    .line 502
    invoke-virtual {v11}, Lakr;->a()Ljava/lang/String;

    .line 503
    .line 504
    .line 505
    move-result-object v11

    .line 506
    invoke-virtual {v1, v11}, Laqk;->c(Ljava/lang/String;)V

    .line 507
    .line 508
    .line 509
    goto :goto_9

    .line 510
    :cond_f
    iget-object v10, v1, Laqk;->d:Laqo;

    .line 511
    .line 512
    if-eqz v10, :cond_10

    .line 513
    .line 514
    const-string v11, "CameraPresencePrvdr"

    .line 515
    .line 516
    invoke-static {v11, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 517
    .line 518
    .line 519
    invoke-virtual {v10, v0}, Laqo;->a(Ljava/util/List;)V

    .line 520
    .line 521
    .line 522
    invoke-interface {v9, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 523
    .line 524
    .line 525
    const-string v10, "CameraPresencePrvdr"

    .line 526
    .line 527
    invoke-static {v10, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 528
    .line 529
    .line 530
    :cond_10
    iget-object v10, v1, Laqk;->i:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 531
    .line 532
    invoke-interface {v10}, Ljava/util/Collection;->isEmpty()Z

    .line 533
    .line 534
    .line 535
    move-result v11

    .line 536
    if-nez v11, :cond_11

    .line 537
    .line 538
    const-string v11, "CameraPresencePrvdr"

    .line 539
    .line 540
    invoke-virtual {v10}, Ljava/util/concurrent/CopyOnWriteArrayList;->size()I

    .line 541
    .line 542
    .line 543
    invoke-static {v11, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 544
    .line 545
    .line 546
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 547
    .line 548
    .line 549
    move-result-object v5

    .line 550
    :goto_a
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 551
    .line 552
    .line 553
    move-result v10

    .line 554
    if-eqz v10, :cond_11

    .line 555
    .line 556
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v10

    .line 560
    check-cast v10, Laru;

    .line 561
    .line 562
    invoke-interface {v10, v0}, Laru;->a(Ljava/util/List;)V

    .line 563
    .line 564
    .line 565
    invoke-static {v10}, Lacyo;->c(Ljava/lang/Object;)V

    .line 566
    .line 567
    .line 568
    invoke-interface {v9, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 569
    .line 570
    .line 571
    goto :goto_a

    .line 572
    :cond_11
    iput-object v2, v1, Laqk;->g:Ljava/util/List;

    .line 573
    .line 574
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 575
    .line 576
    .line 577
    move-result-object v0

    .line 578
    :goto_b
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 579
    .line 580
    .line 581
    move-result v2

    .line 582
    if-eqz v2, :cond_12

    .line 583
    .line 584
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object v2

    .line 588
    check-cast v2, Lakr;

    .line 589
    .line 590
    invoke-virtual {v2}, Lakr;->a()Ljava/lang/String;

    .line 591
    .line 592
    .line 593
    move-result-object v2

    .line 594
    invoke-virtual {v1, v2}, Laqk;->b(Ljava/lang/String;)V

    .line 595
    .line 596
    .line 597
    goto :goto_b

    .line 598
    :cond_12
    invoke-interface {v7}, Ljava/util/Collection;->isEmpty()Z

    .line 599
    .line 600
    .line 601
    move-result v0

    .line 602
    if-nez v0, :cond_13

    .line 603
    .line 604
    const-string v0, "CameraPresencePrvdr"

    .line 605
    .line 606
    invoke-interface {v7}, Ljava/util/Set;->size()I

    .line 607
    .line 608
    .line 609
    move-result v2

    .line 610
    new-instance v5, Ljava/lang/StringBuilder;

    .line 611
    .line 612
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 613
    .line 614
    .line 615
    const-string v10, "Notifying "

    .line 616
    .line 617
    invoke-virtual {v5, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 618
    .line 619
    .line 620
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 621
    .line 622
    .line 623
    const-string v2, " cameras added."

    .line 624
    .line 625
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 626
    .line 627
    .line 628
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 629
    .line 630
    .line 631
    move-result-object v2

    .line 632
    invoke-static {v0, v2}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 633
    .line 634
    .line 635
    iget-object v0, v1, Laqk;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 636
    .line 637
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 638
    .line 639
    .line 640
    move-result-object v0

    .line 641
    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 642
    .line 643
    .line 644
    move-result v2

    .line 645
    if-eqz v2, :cond_13

    .line 646
    .line 647
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v2

    .line 651
    check-cast v2, Laqi;

    .line 652
    .line 653
    iget-object v5, v2, Laqi;->a:Ljava/util/concurrent/Executor;

    .line 654
    .line 655
    new-instance v10, Laqg;

    .line 656
    .line 657
    invoke-direct {v10, v2, v7, v8}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 658
    .line 659
    .line 660
    invoke-interface {v5, v10}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 661
    .line 662
    .line 663
    goto :goto_c

    .line 664
    :cond_13
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 665
    .line 666
    .line 667
    move-result v0

    .line 668
    if-nez v0, :cond_17

    .line 669
    .line 670
    const-string v0, "CameraPresencePrvdr"

    .line 671
    .line 672
    invoke-interface {v4}, Ljava/util/Set;->size()I

    .line 673
    .line 674
    .line 675
    move-result v2

    .line 676
    new-instance v5, Ljava/lang/StringBuilder;

    .line 677
    .line 678
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 679
    .line 680
    .line 681
    const-string v10, "Notifying "

    .line 682
    .line 683
    invoke-virtual {v5, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 684
    .line 685
    .line 686
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 687
    .line 688
    .line 689
    const-string v2, " cameras removed."

    .line 690
    .line 691
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 692
    .line 693
    .line 694
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 695
    .line 696
    .line 697
    move-result-object v2

    .line 698
    invoke-static {v0, v2}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 699
    .line 700
    .line 701
    iget-object v0, v1, Laqk;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 702
    .line 703
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 704
    .line 705
    .line 706
    move-result-object v0

    .line 707
    :goto_d
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 708
    .line 709
    .line 710
    move-result v2

    .line 711
    if-eqz v2, :cond_17

    .line 712
    .line 713
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 714
    .line 715
    .line 716
    move-result-object v2

    .line 717
    check-cast v2, Laqi;

    .line 718
    .line 719
    iget-object v5, v2, Laqi;->a:Ljava/util/concurrent/Executor;

    .line 720
    .line 721
    new-instance v10, Laqg;

    .line 722
    .line 723
    const/4 v11, 0x1

    .line 724
    invoke-direct {v10, v2, v4, v11}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 725
    .line 726
    .line 727
    invoke-interface {v5, v10}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    .line 728
    .line 729
    .line 730
    goto :goto_d

    .line 731
    :catch_1
    move-exception v0

    .line 732
    const-string v2, "CameraPresencePrvdr"

    .line 733
    .line 734
    const-string v5, "A core module failed to update. Rolling back changes."

    .line 735
    .line 736
    invoke-static {v2, v5, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 737
    .line 738
    .line 739
    new-instance v2, Ljava/util/ArrayList;

    .line 740
    .line 741
    invoke-static {v3, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 742
    .line 743
    .line 744
    move-result v0

    .line 745
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 746
    .line 747
    .line 748
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    :goto_e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 753
    .line 754
    .line 755
    move-result v3

    .line 756
    if-eqz v3, :cond_14

    .line 757
    .line 758
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 759
    .line 760
    .line 761
    move-result-object v3

    .line 762
    check-cast v3, Lakr;

    .line 763
    .line 764
    invoke-virtual {v3}, Lakr;->a()Ljava/lang/String;

    .line 765
    .line 766
    .line 767
    move-result-object v3

    .line 768
    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 769
    .line 770
    .line 771
    goto :goto_e

    .line 772
    :cond_14
    new-instance v0, Lacuw;

    .line 773
    .line 774
    invoke-direct {v0, v9}, Lacuw;-><init>(Ljava/util/List;)V

    .line 775
    .line 776
    .line 777
    new-instance v3, Lacuv;

    .line 778
    .line 779
    invoke-direct {v3, v0, v8}, Lacuv;-><init>(Lacuw;I)V

    .line 780
    .line 781
    .line 782
    :goto_f
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 783
    .line 784
    .line 785
    move-result v0

    .line 786
    if-eqz v0, :cond_15

    .line 787
    .line 788
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 789
    .line 790
    .line 791
    move-result-object v0

    .line 792
    move-object v5, v0

    .line 793
    check-cast v5, Laru;

    .line 794
    .line 795
    :try_start_4
    invoke-interface {v5, v2}, Laru;->a(Ljava/util/List;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2

    .line 796
    .line 797
    .line 798
    goto :goto_10

    .line 799
    :catch_2
    move-exception v0

    .line 800
    const-string v6, "Failed to rollback listener: "

    .line 801
    .line 802
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 803
    .line 804
    .line 805
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 806
    .line 807
    .line 808
    move-result-object v5

    .line 809
    const-string v8, "CameraPresencePrvdr"

    .line 810
    .line 811
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 812
    .line 813
    .line 814
    move-result-object v5

    .line 815
    invoke-static {v8, v5, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 816
    .line 817
    .line 818
    :goto_10
    goto :goto_f

    .line 819
    :cond_15
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 820
    .line 821
    .line 822
    move-result-object v0

    .line 823
    :goto_11
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 824
    .line 825
    .line 826
    move-result v2

    .line 827
    if-eqz v2, :cond_16

    .line 828
    .line 829
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 830
    .line 831
    .line 832
    move-result-object v2

    .line 833
    check-cast v2, Lakr;

    .line 834
    .line 835
    invoke-virtual {v2}, Lakr;->a()Ljava/lang/String;

    .line 836
    .line 837
    .line 838
    move-result-object v2

    .line 839
    invoke-virtual {v1, v2}, Laqk;->b(Ljava/lang/String;)V

    .line 840
    .line 841
    .line 842
    goto :goto_11

    .line 843
    :cond_16
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 844
    .line 845
    .line 846
    move-result-object v0

    .line 847
    :goto_12
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 848
    .line 849
    .line 850
    move-result v2

    .line 851
    if-eqz v2, :cond_17

    .line 852
    .line 853
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 854
    .line 855
    .line 856
    move-result-object v2

    .line 857
    check-cast v2, Lakr;

    .line 858
    .line 859
    invoke-virtual {v2}, Lakr;->a()Ljava/lang/String;

    .line 860
    .line 861
    .line 862
    move-result-object v2

    .line 863
    invoke-virtual {v1, v2}, Laqk;->c(Ljava/lang/String;)V

    .line 864
    .line 865
    .line 866
    goto :goto_12

    .line 867
    :catchall_0
    move-exception v0

    .line 868
    monitor-exit v4

    .line 869
    throw v0

    .line 870
    :catch_3
    move-exception v0

    .line 871
    const-string v1, "CameraPresencePrvdr"

    .line 872
    .line 873
    const-string v2, "CameraFactory failed to update. The camera list may be stale until the next update."

    .line 874
    .line 875
    invoke-static {v1, v2, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 876
    .line 877
    .line 878
    :cond_17
    return-void
.end method
