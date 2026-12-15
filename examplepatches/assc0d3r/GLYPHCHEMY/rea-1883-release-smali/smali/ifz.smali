.class public final synthetic Lifz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lifz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lifz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 12

    .line 1
    iget v0, p0, Lifz;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_21

    .line 6
    .line 7
    if-eq v0, v2, :cond_25

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_1f

    .line 11
    .line 12
    const/4 v3, 0x3

    .line 13
    const/4 v4, 0x4

    .line 14
    if-eq v0, v3, :cond_1b

    .line 15
    .line 16
    if-eq v0, v4, :cond_15

    .line 17
    .line 18
    const/4 v3, 0x5

    .line 19
    const/4 v4, -0x1

    .line 20
    if-eq v0, v3, :cond_a

    .line 21
    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    const-string v0, "it"

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    const/4 v3, 0x0

    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    iget v0, v0, Lqey;->c:I

    .line 37
    .line 38
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    move-object v0, v3

    .line 44
    :goto_0
    iget-object p0, p0, Lifz;->a:Ljava/lang/Object;

    .line 45
    .line 46
    if-eqz v0, :cond_25

    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    const/16 v6, -0x273d

    .line 53
    .line 54
    if-ne v5, v6, :cond_4

    .line 55
    .line 56
    check-cast p0, Lseg;

    .line 57
    .line 58
    iget-boolean v0, p0, Lseg;->f:Z

    .line 59
    .line 60
    if-nez v0, :cond_20

    .line 61
    .line 62
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    if-eqz p1, :cond_2

    .line 67
    .line 68
    iget-object v3, p1, Lqey;->e:Ljava/lang/Object;

    .line 69
    .line 70
    :cond_2
    check-cast v3, Ljava/lang/Integer;

    .line 71
    .line 72
    if-eqz v3, :cond_3

    .line 73
    .line 74
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    invoke-virtual {p0, p1}, Lseg;->u(I)V

    .line 79
    .line 80
    .line 81
    goto/16 :goto_7

    .line 82
    .line 83
    :cond_3
    invoke-virtual {p0, v4}, Lseg;->v(I)V

    .line 84
    .line 85
    .line 86
    goto/16 :goto_7

    .line 87
    .line 88
    :cond_4
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    const/16 v5, -0x27a3

    .line 93
    .line 94
    if-ne v4, v5, :cond_7

    .line 95
    .line 96
    check-cast p0, Lseg;

    .line 97
    .line 98
    iget-boolean v0, p0, Lseg;->f:Z

    .line 99
    .line 100
    if-nez v0, :cond_20

    .line 101
    .line 102
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    if-eqz p1, :cond_5

    .line 107
    .line 108
    iget-object v3, p1, Lqey;->e:Ljava/lang/Object;

    .line 109
    .line 110
    :cond_5
    check-cast v3, Ljava/lang/Integer;

    .line 111
    .line 112
    if-eqz v3, :cond_6

    .line 113
    .line 114
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    invoke-virtual {p0, p1}, Lseg;->u(I)V

    .line 119
    .line 120
    .line 121
    goto/16 :goto_7

    .line 122
    .line 123
    :cond_6
    invoke-virtual {p0, v2}, Lseg;->v(I)V

    .line 124
    .line 125
    .line 126
    goto/16 :goto_7

    .line 127
    .line 128
    :cond_7
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 129
    .line 130
    .line 131
    move-result p1

    .line 132
    const/16 v4, -0x27e1

    .line 133
    .line 134
    if-ne p1, v4, :cond_8

    .line 135
    .line 136
    check-cast p0, Lseg;

    .line 137
    .line 138
    iput-object v3, p0, Lseg;->d:Lpfx;

    .line 139
    .line 140
    iget-object p0, p0, Lseg;->c:Lseu;

    .line 141
    .line 142
    invoke-virtual {p0}, Lseu;->a()Lsei;

    .line 143
    .line 144
    .line 145
    goto/16 :goto_7

    .line 146
    .line 147
    :cond_8
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 148
    .line 149
    .line 150
    move-result p1

    .line 151
    const/16 v3, -0x27d3

    .line 152
    .line 153
    if-eq p1, v3, :cond_9

    .line 154
    .line 155
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 156
    .line 157
    .line 158
    move-result p1

    .line 159
    const/16 v3, -0x27dd

    .line 160
    .line 161
    if-eq p1, v3, :cond_9

    .line 162
    .line 163
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 164
    .line 165
    .line 166
    move-result p1

    .line 167
    const/16 v0, -0x280a

    .line 168
    .line 169
    if-ne p1, v0, :cond_25

    .line 170
    .line 171
    check-cast p0, Lseg;

    .line 172
    .line 173
    iget-object p0, p0, Lseg;->c:Lseu;

    .line 174
    .line 175
    invoke-virtual {p0}, Lseu;->d()V

    .line 176
    .line 177
    .line 178
    goto/16 :goto_7

    .line 179
    .line 180
    :cond_9
    check-cast p0, Lseg;

    .line 181
    .line 182
    iget-object p0, p0, Lseg;->c:Lseu;

    .line 183
    .line 184
    invoke-virtual {p0}, Lseu;->d()V

    .line 185
    .line 186
    .line 187
    return v1

    .line 188
    :cond_a
    iget-object p0, p0, Lifz;->a:Ljava/lang/Object;

    .line 189
    .line 190
    move-object v0, p0

    .line 191
    check-cast v0, Lrhk;

    .line 192
    .line 193
    iget-boolean v3, v0, Lrhk;->f:Z

    .line 194
    .line 195
    if-eqz v3, :cond_25

    .line 196
    .line 197
    iget-boolean v3, v0, Lrhk;->g:Z

    .line 198
    .line 199
    if-eqz v3, :cond_25

    .line 200
    .line 201
    iget-boolean v3, v0, Lrhk;->h:Z

    .line 202
    .line 203
    if-nez v3, :cond_b

    .line 204
    .line 205
    invoke-virtual {p1}, Lojj;->k()Z

    .line 206
    .line 207
    .line 208
    move-result v3

    .line 209
    if-eqz v3, :cond_25

    .line 210
    .line 211
    :cond_b
    invoke-virtual {p1}, Lojj;->a()I

    .line 212
    .line 213
    .line 214
    move-result v3

    .line 215
    sget-object v5, Lqfa;->a:Lqez;

    .line 216
    .line 217
    invoke-static {v3}, Lqez;->f(I)Z

    .line 218
    .line 219
    .line 220
    move-result v3

    .line 221
    if-eqz v3, :cond_25

    .line 222
    .line 223
    iget-object v3, v0, Lrhk;->d:Ljava/util/List;

    .line 224
    .line 225
    monitor-enter v3

    .line 226
    :try_start_0
    move-object v0, p0

    .line 227
    check-cast v0, Lrhk;

    .line 228
    .line 229
    iget-object v5, v0, Lrhk;->e:Ljava/util/List;

    .line 230
    .line 231
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    move-object v6, p0

    .line 236
    check-cast v6, Lrhk;

    .line 237
    .line 238
    iget v6, v6, Lrhk;->c:I

    .line 239
    .line 240
    if-ne v0, v6, :cond_c

    .line 241
    .line 242
    add-int/2addr v6, v4

    .line 243
    invoke-interface {v5, v6}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    :cond_c
    invoke-interface {v5, v1, p1}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 247
    .line 248
    .line 249
    iget v0, p1, Lojj;->h:I

    .line 250
    .line 251
    and-int/lit8 v4, v0, 0x32

    .line 252
    .line 253
    if-nez v4, :cond_d

    .line 254
    .line 255
    and-int/lit16 v0, v0, 0x7000

    .line 256
    .line 257
    if-eqz v0, :cond_e

    .line 258
    .line 259
    :cond_d
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    if-eqz v0, :cond_e

    .line 264
    .line 265
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 266
    .line 267
    instance-of v0, v0, Ljava/lang/CharSequence;

    .line 268
    .line 269
    if-nez v0, :cond_14

    .line 270
    .line 271
    :cond_e
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 272
    .line 273
    .line 274
    move-result-object v4

    .line 275
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 276
    .line 277
    .line 278
    move-result v0

    .line 279
    if-eqz v0, :cond_14

    .line 280
    .line 281
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    check-cast v0, Lrhj;

    .line 286
    .line 287
    move-object v6, p0

    .line 288
    check-cast v6, Lrhk;

    .line 289
    .line 290
    invoke-virtual {v6, v0}, Lrhk;->e(Lrhj;)Z

    .line 291
    .line 292
    .line 293
    move-result v6

    .line 294
    if-eqz v6, :cond_13

    .line 295
    .line 296
    iget v6, v0, Lrhj;->g:I

    .line 297
    .line 298
    if-nez v6, :cond_f

    .line 299
    .line 300
    iget v6, p1, Lojj;->h:I

    .line 301
    .line 302
    invoke-static {v6}, Landroid/view/KeyEvent;->normalizeMetaState(I)I

    .line 303
    .line 304
    .line 305
    move-result v6

    .line 306
    const v7, 0x770f3

    .line 307
    .line 308
    .line 309
    and-int/2addr v6, v7

    .line 310
    move-object v7, p0

    .line 311
    check-cast v7, Lrhk;

    .line 312
    .line 313
    iget v7, v7, Lrhk;->i:I

    .line 314
    .line 315
    and-int/2addr v7, v6

    .line 316
    if-nez v7, :cond_13

    .line 317
    .line 318
    :cond_f
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 319
    .line 320
    .line 321
    move-result v6

    .line 322
    iget-object v7, v0, Lrhj;->d:Lxyw;

    .line 323
    .line 324
    iget v8, v7, Lxyw;->d:I

    .line 325
    .line 326
    if-lt v6, v8, :cond_13

    .line 327
    .line 328
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v6

    .line 332
    check-cast v6, Lojj;

    .line 333
    .line 334
    iget v6, v6, Lojj;->h:I

    .line 335
    .line 336
    iget v9, v0, Lrhj;->c:I

    .line 337
    .line 338
    invoke-static {v6, v9}, Lrhk;->t(II)Z

    .line 339
    .line 340
    .line 341
    move-result v6

    .line 342
    if-eqz v6, :cond_13

    .line 343
    .line 344
    move v6, v1

    .line 345
    :goto_2
    if-ge v6, v8, :cond_11

    .line 346
    .line 347
    invoke-interface {v5, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v9

    .line 351
    check-cast v9, Lojj;

    .line 352
    .line 353
    invoke-virtual {v9}, Lojj;->a()I

    .line 354
    .line 355
    .line 356
    move-result v10

    .line 357
    invoke-virtual {v7, v6}, Lxyw;->a(I)I

    .line 358
    .line 359
    .line 360
    move-result v11

    .line 361
    if-ne v10, v11, :cond_13

    .line 362
    .line 363
    iget-object v10, v0, Lrhj;->e:Lxyw;

    .line 364
    .line 365
    invoke-virtual {v10, v6}, Lxyw;->a(I)I

    .line 366
    .line 367
    .line 368
    move-result v10

    .line 369
    if-ne v10, v2, :cond_10

    .line 370
    .line 371
    sget-object v10, Lqdz;->i:Lqdz;

    .line 372
    .line 373
    goto :goto_3

    .line 374
    :cond_10
    sget-object v10, Lqdz;->a:Lqdz;

    .line 375
    .line 376
    :goto_3
    iget-object v9, v9, Lojj;->a:Lqdz;

    .line 377
    .line 378
    if-ne v9, v10, :cond_13

    .line 379
    .line 380
    add-int/lit8 v6, v6, 0x1

    .line 381
    .line 382
    goto :goto_2

    .line 383
    :cond_11
    const-string v10, "HardKeyTracker.java"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 384
    .line 385
    :try_start_1
    iget-object v0, v0, Lrhj;->b:Ljava/util/concurrent/Callable;

    .line 386
    .line 387
    if-eqz v0, :cond_12

    .line 388
    .line 389
    invoke-interface {v0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    check-cast v0, Ljava/lang/Boolean;

    .line 394
    .line 395
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 396
    .line 397
    .line 398
    move-result v0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 399
    goto :goto_4

    .line 400
    :catch_0
    move-exception v0

    .line 401
    move-object v11, v0

    .line 402
    :try_start_2
    sget-object v0, Lrhk;->a:Lxhg;

    .line 403
    .line 404
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object v6

    .line 408
    const-string v7, "com/google/android/libraries/inputmethod/shortcuts/module/HardKeyTracker$KeySequence"

    .line 409
    .line 410
    const-string v8, "execute"

    .line 411
    .line 412
    const/16 v9, 0x257

    .line 413
    .line 414
    invoke-static/range {v6 .. v11}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 415
    .line 416
    .line 417
    :cond_12
    move v0, v1

    .line 418
    :goto_4
    if-eqz v0, :cond_13

    .line 419
    .line 420
    monitor-exit v3

    .line 421
    goto/16 :goto_7

    .line 422
    .line 423
    :cond_13
    goto/16 :goto_1

    .line 424
    .line 425
    :cond_14
    monitor-exit v3

    .line 426
    return v1

    .line 427
    :goto_5
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 428
    throw p0

    .line 429
    :catchall_0
    move-exception v0

    .line 430
    move-object p0, v0

    .line 431
    goto :goto_5

    .line 432
    :cond_15
    invoke-virtual {p1}, Lojj;->a()I

    .line 433
    .line 434
    .line 435
    move-result v0

    .line 436
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    iget-object p0, p0, Lifz;->a:Ljava/lang/Object;

    .line 441
    .line 442
    const/16 v3, -0x27df

    .line 443
    .line 444
    if-eq v0, v3, :cond_25

    .line 445
    .line 446
    const/16 v3, -0x27b1

    .line 447
    .line 448
    if-eq v0, v3, :cond_1a

    .line 449
    .line 450
    const/16 v3, -0x2749

    .line 451
    .line 452
    if-eq v0, v3, :cond_18

    .line 453
    .line 454
    const/16 p1, -0x273a

    .line 455
    .line 456
    if-eq v0, p1, :cond_17

    .line 457
    .line 458
    const/16 p1, -0x27ae

    .line 459
    .line 460
    if-eq v0, p1, :cond_16

    .line 461
    .line 462
    const/16 p1, -0x27ad

    .line 463
    .line 464
    if-ne v0, p1, :cond_25

    .line 465
    .line 466
    check-cast p0, Lptv;

    .line 467
    .line 468
    invoke-virtual {p0}, Lptv;->X()V

    .line 469
    .line 470
    .line 471
    goto/16 :goto_7

    .line 472
    .line 473
    :cond_16
    check-cast p0, Lptv;

    .line 474
    .line 475
    invoke-virtual {p0}, Lptv;->Q()V

    .line 476
    .line 477
    .line 478
    goto/16 :goto_7

    .line 479
    .line 480
    :cond_17
    check-cast p0, Lptv;

    .line 481
    .line 482
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 483
    .line 484
    if-eqz p0, :cond_25

    .line 485
    .line 486
    invoke-interface {p0}, Lpsr;->N()V

    .line 487
    .line 488
    .line 489
    return v1

    .line 490
    :cond_18
    if-eqz p1, :cond_20

    .line 491
    .line 492
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 493
    .line 494
    instance-of v0, p1, Ljava/lang/String;

    .line 495
    .line 496
    if-eqz v0, :cond_19

    .line 497
    .line 498
    check-cast p1, Ljava/lang/String;

    .line 499
    .line 500
    move-object v0, p0

    .line 501
    check-cast v0, Lptv;

    .line 502
    .line 503
    iget-object v0, v0, Lptv;->c:Landroid/content/Context;

    .line 504
    .line 505
    invoke-static {v0, p1}, Lpvr;->l(Landroid/content/Context;Ljava/lang/String;)Lpvm;

    .line 506
    .line 507
    .line 508
    move-result-object p1

    .line 509
    goto :goto_6

    .line 510
    :cond_19
    sget-object p1, Lpvm;->a:Lpvm;

    .line 511
    .line 512
    :goto_6
    check-cast p0, Lptv;

    .line 513
    .line 514
    invoke-virtual {p0, p1}, Lptv;->aj(Lpvm;)Z

    .line 515
    .line 516
    .line 517
    goto/16 :goto_7

    .line 518
    .line 519
    :cond_1a
    check-cast p0, Lptv;

    .line 520
    .line 521
    invoke-virtual {p0}, Lptv;->ac()V

    .line 522
    .line 523
    .line 524
    goto/16 :goto_7

    .line 525
    .line 526
    :cond_1b
    iget-object p0, p0, Lifz;->a:Ljava/lang/Object;

    .line 527
    .line 528
    check-cast p0, Lngy;

    .line 529
    .line 530
    iget-object v0, p0, Lngy;->b:Ljava/util/ArrayDeque;

    .line 531
    .line 532
    invoke-virtual {p1}, Lojj;->a()I

    .line 533
    .line 534
    .line 535
    move-result v3

    .line 536
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->peekFirst()Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object v5

    .line 540
    check-cast v5, Lngx;

    .line 541
    .line 542
    const/16 v6, -0x2803

    .line 543
    .line 544
    if-ne v3, v6, :cond_1d

    .line 545
    .line 546
    if-eqz v5, :cond_1c

    .line 547
    .line 548
    iget-object p0, v5, Lngx;->a:Lngt;

    .line 549
    .line 550
    invoke-interface {p0}, Lngt;->a()V

    .line 551
    .line 552
    .line 553
    goto :goto_7

    .line 554
    :cond_1c
    invoke-static {}, Lplu;->a()V

    .line 555
    .line 556
    .line 557
    goto :goto_7

    .line 558
    :cond_1d
    if-eqz v5, :cond_25

    .line 559
    .line 560
    if-ne v3, v4, :cond_1e

    .line 561
    .line 562
    iget-object p0, p0, Lngy;->c:Landroid/window/OnBackInvokedCallback;

    .line 563
    .line 564
    if-nez p0, :cond_25

    .line 565
    .line 566
    iget-object p0, p1, Lojj;->a:Lqdz;

    .line 567
    .line 568
    sget-object p1, Lqdz;->i:Lqdz;

    .line 569
    .line 570
    if-ne p0, p1, :cond_20

    .line 571
    .line 572
    iget-object p0, v5, Lngx;->a:Lngt;

    .line 573
    .line 574
    invoke-interface {p0}, Lngt;->a()V

    .line 575
    .line 576
    .line 577
    goto :goto_7

    .line 578
    :cond_1e
    const/16 p0, 0x6f

    .line 579
    .line 580
    if-ne v3, p0, :cond_25

    .line 581
    .line 582
    iget-object p0, p1, Lojj;->a:Lqdz;

    .line 583
    .line 584
    sget-object p1, Lqdz;->a:Lqdz;

    .line 585
    .line 586
    if-ne p0, p1, :cond_25

    .line 587
    .line 588
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    .line 589
    .line 590
    .line 591
    move-result-object p0

    .line 592
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 593
    .line 594
    .line 595
    move-result p1

    .line 596
    if-eqz p1, :cond_25

    .line 597
    .line 598
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object p0

    .line 602
    check-cast p0, Lngx;

    .line 603
    .line 604
    iget-boolean p1, p0, Lngx;->b:Z

    .line 605
    .line 606
    iget-object p0, p0, Lngx;->a:Lngt;

    .line 607
    .line 608
    invoke-interface {p0}, Lngt;->a()V

    .line 609
    .line 610
    .line 611
    goto :goto_7

    .line 612
    :cond_1f
    iget-object p0, p0, Lifz;->a:Ljava/lang/Object;

    .line 613
    .line 614
    check-cast p0, Lmrr;

    .line 615
    .line 616
    iget-object v0, p0, Lmrr;->d:Lmsv;

    .line 617
    .line 618
    if-eqz v0, :cond_25

    .line 619
    .line 620
    iget-boolean p0, p0, Lmrr;->j:Z

    .line 621
    .line 622
    invoke-static {p0}, Lmsv;->j(Z)Z

    .line 623
    .line 624
    .line 625
    move-result v3

    .line 626
    if-nez v3, :cond_25

    .line 627
    .line 628
    invoke-virtual {v0, p1, p0}, Lmsv;->h(Lojj;Z)Z

    .line 629
    .line 630
    .line 631
    move-result p0

    .line 632
    if-eqz p0, :cond_25

    .line 633
    .line 634
    :cond_20
    :goto_7
    move v1, v2

    .line 635
    return v1

    .line 636
    :cond_21
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 637
    .line 638
    .line 639
    move-result-object p1

    .line 640
    if-eqz p1, :cond_25

    .line 641
    .line 642
    iget-object p0, p0, Lifz;->a:Ljava/lang/Object;

    .line 643
    .line 644
    check-cast p0, Ligb;

    .line 645
    .line 646
    iget-object v0, p0, Ligb;->d:Lqzm;

    .line 647
    .line 648
    const-string v3, "globe_key_motion_shown"

    .line 649
    .line 650
    invoke-virtual {v0, v3, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 651
    .line 652
    .line 653
    move-result v3

    .line 654
    const/16 v4, -0x2726

    .line 655
    .line 656
    const/16 v5, -0x271b

    .line 657
    .line 658
    if-eqz v3, :cond_23

    .line 659
    .line 660
    iget v3, p1, Lqey;->c:I

    .line 661
    .line 662
    if-eq v3, v5, :cond_22

    .line 663
    .line 664
    if-ne v3, v4, :cond_23

    .line 665
    .line 666
    iget-object v3, p1, Lqey;->e:Ljava/lang/Object;

    .line 667
    .line 668
    if-eqz v3, :cond_23

    .line 669
    .line 670
    const-string v6, "globe"

    .line 671
    .line 672
    invoke-virtual {v3, v6}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 673
    .line 674
    .line 675
    move-result v3

    .line 676
    if-eqz v3, :cond_23

    .line 677
    .line 678
    :cond_22
    const-string v3, "globe_key_tapped_after_prompt"

    .line 679
    .line 680
    invoke-virtual {v0, v3, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 681
    .line 682
    .line 683
    sget-object v0, Ligb;->a:Lxhg;

    .line 684
    .line 685
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 686
    .line 687
    .line 688
    move-result-object v0

    .line 689
    check-cast v0, Lxhd;

    .line 690
    .line 691
    const-string v3, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguagePromptExtension"

    .line 692
    .line 693
    const-string v6, "consumeEvent"

    .line 694
    .line 695
    const/16 v7, 0xe7

    .line 696
    .line 697
    const-string v8, "NewLanguagePromptExtension.java"

    .line 698
    .line 699
    invoke-interface {v0, v3, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 700
    .line 701
    .line 702
    move-result-object v0

    .line 703
    check-cast v0, Lxhd;

    .line 704
    .line 705
    const-string v3, "Received short-press / long-press on the globe key after the globe key motion is shown for at least once. "

    .line 706
    .line 707
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 708
    .line 709
    .line 710
    :cond_23
    iget-object p0, p0, Ligb;->g:Lj$/util/Optional;

    .line 711
    .line 712
    new-instance v0, Lgpw;

    .line 713
    .line 714
    const/16 v3, 0x12

    .line 715
    .line 716
    invoke-direct {v0, p1, v3}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 717
    .line 718
    .line 719
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 720
    .line 721
    .line 722
    move-result p1

    .line 723
    if-ne v2, p1, :cond_25

    .line 724
    .line 725
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 726
    .line 727
    .line 728
    move-result-object p0

    .line 729
    iget-object p1, v0, Lgpw;->a:Ljava/lang/Object;

    .line 730
    .line 731
    check-cast p1, Lqey;

    .line 732
    .line 733
    iget v0, p1, Lqey;->c:I

    .line 734
    .line 735
    const-string v3, "NewLanguageBanner.java"

    .line 736
    .line 737
    if-ne v0, v5, :cond_24

    .line 738
    .line 739
    sget-object p1, Lify;->a:Lxhg;

    .line 740
    .line 741
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 742
    .line 743
    .line 744
    move-result-object p1

    .line 745
    check-cast p1, Lxhd;

    .line 746
    .line 747
    const-string v0, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 748
    .line 749
    const-string v4, "onGlobePressed"

    .line 750
    .line 751
    const/16 v5, 0x87

    .line 752
    .line 753
    invoke-interface {p1, v0, v4, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 754
    .line 755
    .line 756
    move-result-object p1

    .line 757
    check-cast p1, Lxhd;

    .line 758
    .line 759
    const-string v0, "Dismiss the banner and the globe key motion because the globe key was short-pressed."

    .line 760
    .line 761
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 762
    .line 763
    .line 764
    check-cast p0, Lify;

    .line 765
    .line 766
    invoke-virtual {p0, v2}, Lify;->a(Z)V

    .line 767
    .line 768
    .line 769
    iget-object p0, p0, Lify;->c:Lqhw;

    .line 770
    .line 771
    sget-object p1, Lifu;->b:Lifu;

    .line 772
    .line 773
    new-array v0, v2, [Ljava/lang/Object;

    .line 774
    .line 775
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 776
    .line 777
    aput-object v2, v0, v1

    .line 778
    .line 779
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 780
    .line 781
    .line 782
    goto :goto_8

    .line 783
    :cond_24
    if-ne v0, v4, :cond_25

    .line 784
    .line 785
    sget-object v0, Lify;->a:Lxhg;

    .line 786
    .line 787
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 788
    .line 789
    .line 790
    move-result-object v0

    .line 791
    check-cast v0, Lxhd;

    .line 792
    .line 793
    const-string v4, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 794
    .line 795
    const-string v5, "onGlobePressed"

    .line 796
    .line 797
    const/16 v6, 0x8c

    .line 798
    .line 799
    invoke-interface {v0, v4, v5, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    check-cast v0, Lxhd;

    .line 804
    .line 805
    const-string v3, "Dismiss the banner and the globe key motion because the globe/space key was long-pressed."

    .line 806
    .line 807
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 808
    .line 809
    .line 810
    check-cast p0, Lify;

    .line 811
    .line 812
    invoke-virtual {p0, v2}, Lify;->a(Z)V

    .line 813
    .line 814
    .line 815
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 816
    .line 817
    if-eqz p1, :cond_25

    .line 818
    .line 819
    const-string v0, "globe"

    .line 820
    .line 821
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 822
    .line 823
    .line 824
    move-result p1

    .line 825
    if-eqz p1, :cond_25

    .line 826
    .line 827
    iget-object p0, p0, Lify;->c:Lqhw;

    .line 828
    .line 829
    sget-object p1, Lifu;->b:Lifu;

    .line 830
    .line 831
    new-array v0, v2, [Ljava/lang/Object;

    .line 832
    .line 833
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 834
    .line 835
    aput-object v2, v0, v1

    .line 836
    .line 837
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 838
    .line 839
    .line 840
    :cond_25
    :goto_8
    return v1
.end method
