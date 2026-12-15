.class public final synthetic Lmrk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final synthetic a:Lmrr;


# direct methods
.method public synthetic constructor <init>(Lmrr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmrk;->a:Lmrr;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 8

    .line 1
    iget-object p0, p0, Lmrk;->a:Lmrr;

    .line 2
    .line 3
    iget-object v0, p0, Lmrr;->d:Lmsv;

    .line 4
    .line 5
    iget-boolean v1, p0, Lmrr;->j:Z

    .line 6
    .line 7
    invoke-virtual {p1}, Lojj;->a()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/16 v3, -0x280b

    .line 12
    .line 13
    const/16 v4, -0x280c

    .line 14
    .line 15
    const/4 v5, 0x0

    .line 16
    const/4 v6, 0x0

    .line 17
    const/4 v7, 0x1

    .line 18
    if-eq v2, v3, :cond_25

    .line 19
    .line 20
    if-eq v2, v4, :cond_25

    .line 21
    .line 22
    invoke-static {v1}, Lmsv;->j(Z)Z

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    if-eqz v3, :cond_0

    .line 27
    .line 28
    invoke-virtual {v0, p1, v1}, Lmsv;->h(Lojj;Z)Z

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-nez v3, :cond_2c

    .line 33
    .line 34
    :cond_0
    iget-boolean v3, v0, Lmsv;->i:Z

    .line 35
    .line 36
    if-eqz v3, :cond_3

    .line 37
    .line 38
    packed-switch v2, :pswitch_data_0

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1}, Lojj;->j()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-eqz v2, :cond_3

    .line 46
    .line 47
    iget-object v2, p1, Lojj;->a:Lqdz;

    .line 48
    .line 49
    sget-object v3, Lqdz;->a:Lqdz;

    .line 50
    .line 51
    if-ne v2, v3, :cond_3

    .line 52
    .line 53
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    if-eqz v2, :cond_3

    .line 58
    .line 59
    iget-object v3, v2, Lqey;->e:Ljava/lang/Object;

    .line 60
    .line 61
    if-eqz v3, :cond_3

    .line 62
    .line 63
    iget v2, v2, Lqey;->c:I

    .line 64
    .line 65
    iget v3, p1, Lojj;->h:I

    .line 66
    .line 67
    invoke-static {v2, v3}, Lmsv;->k(II)Z

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    if-nez v2, :cond_3

    .line 72
    .line 73
    if-eqz v1, :cond_2

    .line 74
    .line 75
    sget-object v0, Lmto;->f:Lmto;

    .line 76
    .line 77
    invoke-static {v0}, Lmtu;->a(Lmto;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :pswitch_0
    invoke-virtual {v0}, Lmsv;->m()Lmtg;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    if-eqz v0, :cond_1

    .line 86
    .line 87
    invoke-virtual {v0, p1}, Lmtg;->z(Lojj;)Z

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-eqz v0, :cond_3

    .line 92
    .line 93
    goto/16 :goto_d

    .line 94
    .line 95
    :cond_1
    const/16 v0, -0x2803

    .line 96
    .line 97
    if-eq v2, v0, :cond_3

    .line 98
    .line 99
    goto/16 :goto_d

    .line 100
    .line 101
    :cond_2
    iget-object v1, v0, Lmsv;->d:Ljava/util/List;

    .line 102
    .line 103
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 104
    .line 105
    .line 106
    move-result v2

    .line 107
    add-int/lit8 v2, v2, -0x1

    .line 108
    .line 109
    :goto_0
    if-ltz v2, :cond_3

    .line 110
    .line 111
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    check-cast v3, Lmtg;

    .line 116
    .line 117
    const/4 v4, -0x5

    .line 118
    invoke-virtual {v0, v3, v4, v5}, Lmsv;->o(Lmtg;ILandroid/graphics/Rect;)Z

    .line 119
    .line 120
    .line 121
    move-result v3

    .line 122
    if-nez v3, :cond_3

    .line 123
    .line 124
    add-int/lit8 v2, v2, -0x1

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_3
    :goto_1
    invoke-virtual {p1}, Lojj;->a()I

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    const/4 v1, 0x4

    .line 132
    if-eq v0, v1, :cond_2d

    .line 133
    .line 134
    const/16 v1, 0x6f

    .line 135
    .line 136
    if-eq v0, v1, :cond_2d

    .line 137
    .line 138
    invoke-virtual {p1}, Lojj;->k()Z

    .line 139
    .line 140
    .line 141
    move-result v0

    .line 142
    if-eqz v0, :cond_a

    .line 143
    .line 144
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    iget-object v1, p1, Lojj;->a:Lqdz;

    .line 149
    .line 150
    sget-object v2, Lqdz;->a:Lqdz;

    .line 151
    .line 152
    if-ne v1, v2, :cond_2d

    .line 153
    .line 154
    if-eqz v0, :cond_2d

    .line 155
    .line 156
    iget-object v1, v0, Lqey;->e:Ljava/lang/Object;

    .line 157
    .line 158
    if-eqz v1, :cond_2d

    .line 159
    .line 160
    iget v0, v0, Lqey;->c:I

    .line 161
    .line 162
    const/16 v1, 0x42

    .line 163
    .line 164
    if-eq v0, v1, :cond_2d

    .line 165
    .line 166
    const/16 v1, 0x3d

    .line 167
    .line 168
    if-eq v0, v1, :cond_2d

    .line 169
    .line 170
    const/16 v1, 0x3e

    .line 171
    .line 172
    if-eq v0, v1, :cond_2d

    .line 173
    .line 174
    iget p1, p1, Lojj;->r:I

    .line 175
    .line 176
    iget-object v0, p0, Lmrr;->e:Lmrz;

    .line 177
    .line 178
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    iget-object v1, v0, Lmrz;->c:Ljava/util/HashMap;

    .line 183
    .line 184
    invoke-virtual {v1, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    check-cast p1, Lpgt;

    .line 189
    .line 190
    if-eqz p1, :cond_9

    .line 191
    .line 192
    invoke-virtual {v0}, Lmrz;->h()Z

    .line 193
    .line 194
    .line 195
    move-result v1

    .line 196
    if-eqz v1, :cond_9

    .line 197
    .line 198
    iget-boolean v1, v0, Lmrz;->e:Z

    .line 199
    .line 200
    if-nez v1, :cond_4

    .line 201
    .line 202
    invoke-static {}, Lmtq;->y()Z

    .line 203
    .line 204
    .line 205
    move-result v1

    .line 206
    if-nez v1, :cond_9

    .line 207
    .line 208
    :cond_4
    invoke-static {}, Lmtq;->u()Z

    .line 209
    .line 210
    .line 211
    move-result v1

    .line 212
    if-eqz v1, :cond_5

    .line 213
    .line 214
    invoke-virtual {v0}, Lmrz;->c()V

    .line 215
    .line 216
    .line 217
    goto :goto_3

    .line 218
    :cond_5
    invoke-virtual {v0}, Lmrz;->g()Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    if-eqz v1, :cond_6

    .line 223
    .line 224
    sget-object v1, Lmsa;->b:Lmsa;

    .line 225
    .line 226
    goto :goto_2

    .line 227
    :cond_6
    sget-object v1, Lmsa;->g:Lmsa;

    .line 228
    .line 229
    :goto_2
    invoke-static {v1}, Lmtq;->s(Lmsa;)Z

    .line 230
    .line 231
    .line 232
    move-result v2

    .line 233
    if-eqz v2, :cond_8

    .line 234
    .line 235
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    const-class v3, Lmtq;

    .line 240
    .line 241
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 242
    .line 243
    .line 244
    move-result-object v2

    .line 245
    check-cast v2, Lmtq;

    .line 246
    .line 247
    if-eqz v2, :cond_7

    .line 248
    .line 249
    iget-object v2, v2, Lmtq;->a:Lwyx;

    .line 250
    .line 251
    invoke-virtual {v2}, Lwyx;->size()I

    .line 252
    .line 253
    .line 254
    move-result v3

    .line 255
    if-ne v3, v7, :cond_7

    .line 256
    .line 257
    invoke-virtual {v2, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v2

    .line 261
    if-eq v2, v1, :cond_8

    .line 262
    .line 263
    :cond_7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 264
    .line 265
    .line 266
    move-result-object v2

    .line 267
    new-instance v3, Lmtq;

    .line 268
    .line 269
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 270
    .line 271
    .line 272
    move-result-object v1

    .line 273
    invoke-direct {v3, v1}, Lmtq;-><init>(Lwyx;)V

    .line 274
    .line 275
    .line 276
    const-string v1, "AccessoryInputModeNotification.notifyStartModeExclusively->NotificationCenter.notify"

    .line 277
    .line 278
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    :try_start_0
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 282
    .line 283
    .line 284
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 285
    .line 286
    .line 287
    goto :goto_3

    .line 288
    :catchall_0
    move-exception p0

    .line 289
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 290
    .line 291
    .line 292
    throw p0

    .line 293
    :cond_8
    :goto_3
    iget-object v1, v0, Lmrz;->b:Lazq;

    .line 294
    .line 295
    iget-object p1, p1, Lpgt;->d:Ljava/lang/String;

    .line 296
    .line 297
    invoke-virtual {v1, p1}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    move-result p1

    .line 301
    if-eqz p1, :cond_9

    .line 302
    .line 303
    invoke-virtual {v0}, Lmrz;->b()V

    .line 304
    .line 305
    .line 306
    :cond_9
    iget-object p0, p0, Lmrr;->c:Lnls;

    .line 307
    .line 308
    invoke-virtual {p0}, Lnls;->c()V

    .line 309
    .line 310
    .line 311
    return v6

    .line 312
    :cond_a
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    if-eqz v0, :cond_2d

    .line 317
    .line 318
    iget v1, v0, Lqey;->c:I

    .line 319
    .line 320
    const v2, -0x927c7

    .line 321
    .line 322
    .line 323
    const/16 v3, -0x2714

    .line 324
    .line 325
    if-eq v1, v2, :cond_1f

    .line 326
    .line 327
    const v2, -0x927c0

    .line 328
    .line 329
    .line 330
    if-eq v1, v2, :cond_19

    .line 331
    .line 332
    const/16 v2, -0x27ef

    .line 333
    .line 334
    if-eq v1, v2, :cond_15

    .line 335
    .line 336
    const/16 v2, -0x27d6

    .line 337
    .line 338
    if-eq v1, v2, :cond_12

    .line 339
    .line 340
    const/16 v2, -0x27a7

    .line 341
    .line 342
    if-eq v1, v2, :cond_f

    .line 343
    .line 344
    const/16 v2, -0x2778

    .line 345
    .line 346
    if-eq v1, v2, :cond_12

    .line 347
    .line 348
    const/16 v2, -0x273a

    .line 349
    .line 350
    if-eq v1, v2, :cond_c

    .line 351
    .line 352
    if-ne v1, v3, :cond_18

    .line 353
    .line 354
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 355
    .line 356
    sget-object v1, Lqge;->a:Lxhg;

    .line 357
    .line 358
    invoke-static {v0}, Lqev;->q(Ljava/lang/Object;)Lqge;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    sget-object v1, Lqge;->b:Lqge;

    .line 363
    .line 364
    if-ne v0, v1, :cond_18

    .line 365
    .line 366
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    const-class v1, Lmtq;

    .line 371
    .line 372
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    check-cast v0, Lmtq;

    .line 377
    .line 378
    if-eqz v0, :cond_b

    .line 379
    .line 380
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 381
    .line 382
    .line 383
    move-result-object v5

    .line 384
    :cond_b
    invoke-static {v5}, Lmtq;->z(Lmsa;)Z

    .line 385
    .line 386
    .line 387
    move-result v0

    .line 388
    if-nez v0, :cond_18

    .line 389
    .line 390
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    sget-object v0, Lqge;->j:Lqge;

    .line 395
    .line 396
    invoke-virtual {p1, v0}, Loki;->av(Lqge;)Z

    .line 397
    .line 398
    .line 399
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    invoke-static {v3, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 404
    .line 405
    .line 406
    move-result-object p1

    .line 407
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 408
    .line 409
    .line 410
    goto/16 :goto_e

    .line 411
    .line 412
    :cond_c
    sget-object v0, Lsms;->a:Lomd;

    .line 413
    .line 414
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 415
    .line 416
    .line 417
    move-result-object v1

    .line 418
    invoke-virtual {v0, v1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    move-result-object v0

    .line 426
    check-cast v0, Ljava/lang/Boolean;

    .line 427
    .line 428
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 429
    .line 430
    .line 431
    move-result v0

    .line 432
    if-eqz v0, :cond_18

    .line 433
    .line 434
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    const-class v1, Lmtq;

    .line 439
    .line 440
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    check-cast v0, Lmtq;

    .line 445
    .line 446
    if-eqz v0, :cond_d

    .line 447
    .line 448
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 449
    .line 450
    .line 451
    move-result-object v5

    .line 452
    :cond_d
    if-eqz v5, :cond_18

    .line 453
    .line 454
    invoke-static {}, Lmtq;->B()Z

    .line 455
    .line 456
    .line 457
    move-result v0

    .line 458
    if-nez v0, :cond_18

    .line 459
    .line 460
    invoke-static {}, Lmtq;->u()Z

    .line 461
    .line 462
    .line 463
    move-result v0

    .line 464
    if-nez v0, :cond_18

    .line 465
    .line 466
    invoke-virtual {p0}, Lmrr;->w()V

    .line 467
    .line 468
    .line 469
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 470
    .line 471
    sget-object v1, Lqdz;->a:Lqdz;

    .line 472
    .line 473
    if-ne v0, v1, :cond_e

    .line 474
    .line 475
    iget-wide v0, p1, Lojj;->j:J

    .line 476
    .line 477
    const-wide/16 v2, 0x0

    .line 478
    .line 479
    cmp-long v0, v0, v2

    .line 480
    .line 481
    if-lez v0, :cond_e

    .line 482
    .line 483
    new-instance v0, Llkx;

    .line 484
    .line 485
    const/16 v1, 0x10

    .line 486
    .line 487
    invoke-direct {v0, p0, v1}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 488
    .line 489
    .line 490
    iput-object v0, p0, Lmrr;->m:Ljava/lang/Runnable;

    .line 491
    .line 492
    iget-object v0, p0, Lmrr;->m:Ljava/lang/Runnable;

    .line 493
    .line 494
    invoke-static {}, Landroid/view/ViewConfiguration;->getDoubleTapTimeout()I

    .line 495
    .line 496
    .line 497
    move-result v1

    .line 498
    int-to-long v1, v1

    .line 499
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 500
    .line 501
    .line 502
    move-result-object v3

    .line 503
    invoke-virtual {v3, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 504
    .line 505
    .line 506
    goto/16 :goto_7

    .line 507
    .line 508
    :cond_e
    invoke-virtual {p0}, Lmrr;->t()V

    .line 509
    .line 510
    .line 511
    goto/16 :goto_7

    .line 512
    .line 513
    :cond_f
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 514
    .line 515
    .line 516
    move-result-object v1

    .line 517
    const-class v2, Lmtq;

    .line 518
    .line 519
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 520
    .line 521
    .line 522
    move-result-object v1

    .line 523
    check-cast v1, Lmtq;

    .line 524
    .line 525
    if-nez v1, :cond_10

    .line 526
    .line 527
    move-object v1, v5

    .line 528
    goto :goto_4

    .line 529
    :cond_10
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 530
    .line 531
    .line 532
    move-result-object v1

    .line 533
    :goto_4
    invoke-static {v1}, Lmtq;->z(Lmsa;)Z

    .line 534
    .line 535
    .line 536
    move-result v1

    .line 537
    if-nez v1, :cond_2d

    .line 538
    .line 539
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 540
    .line 541
    instance-of v1, v0, Lqge;

    .line 542
    .line 543
    if-eqz v1, :cond_18

    .line 544
    .line 545
    check-cast v0, Lqge;

    .line 546
    .line 547
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 548
    .line 549
    .line 550
    move-result-object v1

    .line 551
    invoke-virtual {v1}, Loki;->B()Lqge;

    .line 552
    .line 553
    .line 554
    move-result-object v1

    .line 555
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 556
    .line 557
    .line 558
    move-result v0

    .line 559
    if-nez v0, :cond_18

    .line 560
    .line 561
    sget-object v0, Lpvf;->b:Lpvf;

    .line 562
    .line 563
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 564
    .line 565
    .line 566
    move-result-object v1

    .line 567
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 568
    .line 569
    .line 570
    move-result-object v1

    .line 571
    check-cast v1, Lmtq;

    .line 572
    .line 573
    if-eqz v1, :cond_11

    .line 574
    .line 575
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 576
    .line 577
    .line 578
    move-result-object v5

    .line 579
    :cond_11
    invoke-virtual {p0, v7, v0, v5}, Lmrr;->x(ZLpvf;Lmsa;)V

    .line 580
    .line 581
    .line 582
    goto/16 :goto_7

    .line 583
    .line 584
    :cond_12
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 585
    .line 586
    .line 587
    move-result-object v1

    .line 588
    const-class v2, Lmtq;

    .line 589
    .line 590
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 591
    .line 592
    .line 593
    move-result-object v1

    .line 594
    check-cast v1, Lmtq;

    .line 595
    .line 596
    if-nez v1, :cond_13

    .line 597
    .line 598
    move-object v1, v5

    .line 599
    goto :goto_5

    .line 600
    :cond_13
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 601
    .line 602
    .line 603
    move-result-object v1

    .line 604
    :goto_5
    invoke-static {v1}, Lmtq;->z(Lmsa;)Z

    .line 605
    .line 606
    .line 607
    move-result v1

    .line 608
    if-nez v1, :cond_2d

    .line 609
    .line 610
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 611
    .line 612
    instance-of v1, v0, Lqgf;

    .line 613
    .line 614
    if-eqz v1, :cond_18

    .line 615
    .line 616
    check-cast v0, Lqgf;

    .line 617
    .line 618
    iget-object v0, v0, Lqgf;->a:Lqge;

    .line 619
    .line 620
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 621
    .line 622
    .line 623
    move-result-object v1

    .line 624
    invoke-virtual {v1}, Loki;->B()Lqge;

    .line 625
    .line 626
    .line 627
    move-result-object v1

    .line 628
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    if-nez v0, :cond_18

    .line 633
    .line 634
    sget-object v0, Lpvf;->b:Lpvf;

    .line 635
    .line 636
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 637
    .line 638
    .line 639
    move-result-object v1

    .line 640
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 641
    .line 642
    .line 643
    move-result-object v1

    .line 644
    check-cast v1, Lmtq;

    .line 645
    .line 646
    if-eqz v1, :cond_14

    .line 647
    .line 648
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 649
    .line 650
    .line 651
    move-result-object v5

    .line 652
    :cond_14
    invoke-virtual {p0, v7, v0, v5}, Lmrr;->x(ZLpvf;Lmsa;)V

    .line 653
    .line 654
    .line 655
    goto :goto_7

    .line 656
    :cond_15
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 657
    .line 658
    .line 659
    move-result-object v0

    .line 660
    const-class v1, Lmtq;

    .line 661
    .line 662
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    check-cast v0, Lmtq;

    .line 667
    .line 668
    if-nez v0, :cond_16

    .line 669
    .line 670
    move-object v0, v5

    .line 671
    goto :goto_6

    .line 672
    :cond_16
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 673
    .line 674
    .line 675
    move-result-object v0

    .line 676
    :goto_6
    invoke-static {v0}, Lmtq;->z(Lmsa;)Z

    .line 677
    .line 678
    .line 679
    move-result v0

    .line 680
    if-nez v0, :cond_18

    .line 681
    .line 682
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    sget-object v2, Lqge;->j:Lqge;

    .line 687
    .line 688
    invoke-virtual {v0, v2}, Loki;->av(Lqge;)Z

    .line 689
    .line 690
    .line 691
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    invoke-static {v3, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 696
    .line 697
    .line 698
    move-result-object v2

    .line 699
    invoke-virtual {v0, v2}, Loki;->O(Lojj;)V

    .line 700
    .line 701
    .line 702
    sget-object v0, Lpvf;->b:Lpvf;

    .line 703
    .line 704
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 705
    .line 706
    .line 707
    move-result-object v2

    .line 708
    invoke-virtual {v2, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 709
    .line 710
    .line 711
    move-result-object v1

    .line 712
    check-cast v1, Lmtq;

    .line 713
    .line 714
    if-eqz v1, :cond_17

    .line 715
    .line 716
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 717
    .line 718
    .line 719
    move-result-object v5

    .line 720
    :cond_17
    invoke-virtual {p0, v7, v0, v5}, Lmrr;->x(ZLpvf;Lmsa;)V

    .line 721
    .line 722
    .line 723
    :cond_18
    :goto_7
    iget-object p0, p0, Lmrr;->c:Lnls;

    .line 724
    .line 725
    invoke-virtual {p0, p1}, Lnls;->m(Lojj;)Z

    .line 726
    .line 727
    .line 728
    move-result v6

    .line 729
    return v6

    .line 730
    :cond_19
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 731
    .line 732
    .line 733
    move-result-object p1

    .line 734
    const/16 v0, -0x274c

    .line 735
    .line 736
    invoke-static {v0, v5}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 737
    .line 738
    .line 739
    move-result-object v0

    .line 740
    invoke-virtual {p1, v0}, Loki;->O(Lojj;)V

    .line 741
    .line 742
    .line 743
    iget-object p1, p0, Lmrr;->g:Lmsa;

    .line 744
    .line 745
    if-eqz p1, :cond_1d

    .line 746
    .line 747
    sget-object v0, Lmrl;->a:[Lmsa;

    .line 748
    .line 749
    sget-object v1, Lmrl;->b:[Z

    .line 750
    .line 751
    const-string v2, "STYLUS"

    .line 752
    .line 753
    invoke-static {p1, v0, v1, v6, v2}, Lotv;->s(Lmsa;[Lmsa;[ZILjava/lang/String;)Z

    .line 754
    .line 755
    .line 756
    move-result v0

    .line 757
    if-eqz v0, :cond_1a

    .line 758
    .line 759
    sget-object p0, Lmsa;->f:Lmsa;

    .line 760
    .line 761
    invoke-static {p0, v6}, Lmtq;->l(Lmsa;Z)V

    .line 762
    .line 763
    .line 764
    goto/16 :goto_e

    .line 765
    .line 766
    :cond_1a
    const-string v0, "VK_OVER_STYLUS"

    .line 767
    .line 768
    sget-object v2, Lmrl;->a:[Lmsa;

    .line 769
    .line 770
    invoke-static {p1, v2, v1, v7, v0}, Lotv;->s(Lmsa;[Lmsa;[ZILjava/lang/String;)Z

    .line 771
    .line 772
    .line 773
    move-result v0

    .line 774
    if-eqz v0, :cond_1b

    .line 775
    .line 776
    invoke-static {}, Lmtq;->j()V

    .line 777
    .line 778
    .line 779
    goto/16 :goto_e

    .line 780
    .line 781
    :cond_1b
    sget-object v0, Lmrl;->a:[Lmsa;

    .line 782
    .line 783
    const/4 v2, 0x2

    .line 784
    const-string v3, "VOICE"

    .line 785
    .line 786
    invoke-static {p1, v0, v1, v2, v3}, Lotv;->s(Lmsa;[Lmsa;[ZILjava/lang/String;)Z

    .line 787
    .line 788
    .line 789
    move-result v0

    .line 790
    if-eqz v0, :cond_1c

    .line 791
    .line 792
    iget-object p1, p0, Lmrr;->b:Lqzm;

    .line 793
    .line 794
    const v0, 0x7f140a40

    .line 795
    .line 796
    .line 797
    invoke-virtual {p1, v0, v7}, Lcgm;->q(IZ)V

    .line 798
    .line 799
    .line 800
    goto :goto_8

    .line 801
    :cond_1c
    sget-object v0, Lmrl;->a:[Lmsa;

    .line 802
    .line 803
    const/4 v2, 0x3

    .line 804
    const-string v3, "STT"

    .line 805
    .line 806
    invoke-static {p1, v0, v1, v2, v3}, Lotv;->s(Lmsa;[Lmsa;[ZILjava/lang/String;)Z

    .line 807
    .line 808
    .line 809
    move-result p1

    .line 810
    if-eqz p1, :cond_1d

    .line 811
    .line 812
    iget-object p1, p0, Lmrr;->b:Lqzm;

    .line 813
    .line 814
    const v0, 0x7f140a3f

    .line 815
    .line 816
    .line 817
    invoke-virtual {p1, v0, v7}, Lcgm;->q(IZ)V

    .line 818
    .line 819
    .line 820
    :cond_1d
    :goto_8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 821
    .line 822
    .line 823
    move-result-object p1

    .line 824
    const/16 v0, -0x2785

    .line 825
    .line 826
    sget-object v1, Lqge;->j:Lqge;

    .line 827
    .line 828
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 829
    .line 830
    .line 831
    move-result-object v0

    .line 832
    invoke-virtual {p1, v0}, Loki;->O(Lojj;)V

    .line 833
    .line 834
    .line 835
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 836
    .line 837
    .line 838
    move-result-object p1

    .line 839
    const-class v0, Lmtq;

    .line 840
    .line 841
    invoke-virtual {p1, v0}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 842
    .line 843
    .line 844
    move-result-object p1

    .line 845
    check-cast p1, Lmtq;

    .line 846
    .line 847
    if-eqz p1, :cond_2c

    .line 848
    .line 849
    sget-object v0, Lmsa;->b:Lmsa;

    .line 850
    .line 851
    invoke-virtual {p1, v0}, Lmtq;->q(Lmsa;)Z

    .line 852
    .line 853
    .line 854
    move-result p1

    .line 855
    if-eqz p1, :cond_1e

    .line 856
    .line 857
    iget-object p0, p0, Lmrr;->e:Lmrz;

    .line 858
    .line 859
    invoke-virtual {p0}, Lmrz;->d()V

    .line 860
    .line 861
    .line 862
    :cond_1e
    invoke-static {}, Lmtq;->e()V

    .line 863
    .line 864
    .line 865
    goto/16 :goto_e

    .line 866
    .line 867
    :cond_1f
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 868
    .line 869
    .line 870
    move-result-object v1

    .line 871
    const-class v2, Lmtq;

    .line 872
    .line 873
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 874
    .line 875
    .line 876
    move-result-object v1

    .line 877
    check-cast v1, Lmtq;

    .line 878
    .line 879
    if-nez v1, :cond_20

    .line 880
    .line 881
    move-object v1, v5

    .line 882
    goto :goto_9

    .line 883
    :cond_20
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 884
    .line 885
    .line 886
    move-result-object v1

    .line 887
    :goto_9
    if-eqz v1, :cond_2d

    .line 888
    .line 889
    invoke-static {}, Lmtq;->A()Z

    .line 890
    .line 891
    .line 892
    move-result v1

    .line 893
    if-eqz v1, :cond_21

    .line 894
    .line 895
    invoke-static {}, Lmtq;->j()V

    .line 896
    .line 897
    .line 898
    :cond_21
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 899
    .line 900
    .line 901
    move-result-object v1

    .line 902
    sget-object v4, Lqge;->j:Lqge;

    .line 903
    .line 904
    invoke-virtual {v1, v4}, Loki;->av(Lqge;)Z

    .line 905
    .line 906
    .line 907
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 908
    .line 909
    .line 910
    move-result-object v1

    .line 911
    invoke-static {v3, v4}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 912
    .line 913
    .line 914
    move-result-object v3

    .line 915
    invoke-virtual {v1, v3}, Loki;->O(Lojj;)V

    .line 916
    .line 917
    .line 918
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 919
    .line 920
    instance-of v1, v0, Ljava/lang/Class;

    .line 921
    .line 922
    if-eqz v1, :cond_22

    .line 923
    .line 924
    move-object v3, v0

    .line 925
    check-cast v3, Ljava/lang/Class;

    .line 926
    .line 927
    const-class v4, Lmrw;

    .line 928
    .line 929
    invoke-virtual {v4, v3}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 930
    .line 931
    .line 932
    move-result v3

    .line 933
    if-eqz v3, :cond_22

    .line 934
    .line 935
    move v6, v7

    .line 936
    :cond_22
    sget-object v3, Lpvf;->b:Lpvf;

    .line 937
    .line 938
    if-eqz v1, :cond_23

    .line 939
    .line 940
    move-object v1, v0

    .line 941
    check-cast v1, Ljava/lang/Class;

    .line 942
    .line 943
    const-class v4, Lmrv;

    .line 944
    .line 945
    invoke-virtual {v4, v1}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 946
    .line 947
    .line 948
    move-result v4

    .line 949
    if-eqz v4, :cond_23

    .line 950
    .line 951
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 952
    .line 953
    .line 954
    move-result-object v4

    .line 955
    invoke-virtual {v4}, Loki;->j()Landroid/content/Context;

    .line 956
    .line 957
    .line 958
    move-result-object v4

    .line 959
    invoke-static {v4}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 960
    .line 961
    .line 962
    move-result-object v4

    .line 963
    invoke-virtual {v4, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 964
    .line 965
    .line 966
    move-result-object v1

    .line 967
    instance-of v4, v1, Lmrv;

    .line 968
    .line 969
    if-eqz v4, :cond_23

    .line 970
    .line 971
    check-cast v1, Lmrv;

    .line 972
    .line 973
    invoke-interface {v1}, Lmrv;->K()Lpvf;

    .line 974
    .line 975
    .line 976
    move-result-object v3

    .line 977
    :cond_23
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 978
    .line 979
    .line 980
    move-result-object v1

    .line 981
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 982
    .line 983
    .line 984
    move-result-object v1

    .line 985
    check-cast v1, Lmtq;

    .line 986
    .line 987
    if-nez v1, :cond_24

    .line 988
    .line 989
    move-object v1, v5

    .line 990
    goto :goto_a

    .line 991
    :cond_24
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 992
    .line 993
    .line 994
    move-result-object v1

    .line 995
    :goto_a
    invoke-virtual {p0, v6, v3, v1}, Lmrr;->x(ZLpvf;Lmsa;)V

    .line 996
    .line 997
    .line 998
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 999
    .line 1000
    .line 1001
    move-result-object p0

    .line 1002
    new-instance v1, Lqey;

    .line 1003
    .line 1004
    const/16 v2, -0x278c

    .line 1005
    .line 1006
    const v3, 0x7fffffff

    .line 1007
    .line 1008
    .line 1009
    invoke-direct {v1, v2, v5, v0, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1010
    .line 1011
    .line 1012
    new-instance v0, Lojj;

    .line 1013
    .line 1014
    invoke-direct {v0}, Lojj;-><init>()V

    .line 1015
    .line 1016
    .line 1017
    sget-object v2, Lqdz;->a:Lqdz;

    .line 1018
    .line 1019
    iput-object v2, v0, Lojj;->a:Lqdz;

    .line 1020
    .line 1021
    invoke-virtual {v0}, Lojj;->r()V

    .line 1022
    .line 1023
    .line 1024
    invoke-virtual {v0, v1}, Lojj;->o(Lqey;)V

    .line 1025
    .line 1026
    .line 1027
    iget-object p1, p1, Lojj;->l:Ljava/lang/Object;

    .line 1028
    .line 1029
    iput-object p1, v0, Lojj;->l:Ljava/lang/Object;

    .line 1030
    .line 1031
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 1032
    .line 1033
    .line 1034
    goto :goto_e

    .line 1035
    :cond_25
    iget-boolean p0, v0, Lmsv;->i:Z

    .line 1036
    .line 1037
    if-nez p0, :cond_26

    .line 1038
    .line 1039
    sget-object v1, Lmtn;->k:Lmtn;

    .line 1040
    .line 1041
    new-instance v2, Lmtu;

    .line 1042
    .line 1043
    invoke-direct {v2, v7, v6, v1, v5}, Lmtu;-><init>(ZZLmtn;Lmto;)V

    .line 1044
    .line 1045
    .line 1046
    invoke-static {v2}, Lmtu;->c(Lmtu;)V

    .line 1047
    .line 1048
    .line 1049
    iget-boolean v1, v0, Lmsv;->i:Z

    .line 1050
    .line 1051
    if-eqz v1, :cond_2c

    .line 1052
    .line 1053
    :cond_26
    invoke-virtual {p1}, Lojj;->a()I

    .line 1054
    .line 1055
    .line 1056
    move-result v1

    .line 1057
    if-ne v1, v4, :cond_27

    .line 1058
    .line 1059
    const/4 v1, -0x4

    .line 1060
    goto :goto_b

    .line 1061
    :cond_27
    const/4 v1, -0x3

    .line 1062
    :goto_b
    invoke-virtual {v0}, Lmsv;->m()Lmtg;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v2

    .line 1066
    iget-object v3, v0, Lmsv;->d:Ljava/util/List;

    .line 1067
    .line 1068
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 1069
    .line 1070
    .line 1071
    move-result v4

    .line 1072
    add-int/lit8 v4, v4, -0x1

    .line 1073
    .line 1074
    :goto_c
    if-ltz v4, :cond_2a

    .line 1075
    .line 1076
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v6

    .line 1080
    check-cast v6, Lmtg;

    .line 1081
    .line 1082
    if-ne v6, v2, :cond_28

    .line 1083
    .line 1084
    invoke-virtual {v6, p1}, Lmtg;->z(Lojj;)Z

    .line 1085
    .line 1086
    .line 1087
    move-result v6

    .line 1088
    if-eqz v6, :cond_29

    .line 1089
    .line 1090
    goto :goto_d

    .line 1091
    :cond_28
    invoke-virtual {v0, v6, v1, v5}, Lmsv;->o(Lmtg;ILandroid/graphics/Rect;)Z

    .line 1092
    .line 1093
    .line 1094
    move-result v6

    .line 1095
    if-nez v6, :cond_2c

    .line 1096
    .line 1097
    :cond_29
    add-int/lit8 v4, v4, -0x1

    .line 1098
    .line 1099
    goto :goto_c

    .line 1100
    :cond_2a
    if-eqz p0, :cond_2b

    .line 1101
    .line 1102
    :goto_d
    goto :goto_e

    .line 1103
    :cond_2b
    invoke-static {v5}, Lmtu;->a(Lmto;)V

    .line 1104
    .line 1105
    .line 1106
    :cond_2c
    :goto_e
    move v6, v7

    .line 1107
    :cond_2d
    return v6

    .line 1108
    nop

    .line 1109
    :pswitch_data_0
    .packed-switch -0x2809
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method
