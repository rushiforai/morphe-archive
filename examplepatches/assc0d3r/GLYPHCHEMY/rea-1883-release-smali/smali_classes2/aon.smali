.class public final Laon;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:I


# instance fields
.field public final b:Larn;

.field public final c:Laqv;

.field public final d:Laoi;

.field public final e:Ljava/lang/String;

.field public final f:Laaqb;

.field private final g:Laov;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>(Larn;Landroid/util/Size;Landroid/hardware/camera2/CameraCharacteristics;ZLaoq;Ljava/lang/String;)V
    .locals 14

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Laus;->h()V

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Laon;->b:Larn;

    .line 8
    .line 9
    sget-object v1, Latk;->r:Laqw;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-static {p1, v1, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Laqu;

    .line 17
    .line 18
    if-eqz v1, :cond_d

    .line 19
    .line 20
    new-instance v3, Lrdr;

    .line 21
    .line 22
    invoke-direct {v3, v2}, Lrdr;-><init>([B)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v1, p1, v3}, Laqu;->a(Latk;Lrdr;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v3}, Lrdr;->g()Laqv;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    iput-object v1, p0, Laon;->c:Laqv;

    .line 33
    .line 34
    move-object/from16 v1, p6

    .line 35
    .line 36
    iput-object v1, p0, Laon;->e:Ljava/lang/String;

    .line 37
    .line 38
    new-instance v1, Laaqb;

    .line 39
    .line 40
    invoke-direct {v1, v2, v2, v2}, Laaqb;-><init>([B[B[B)V

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Laon;->f:Laaqb;

    .line 44
    .line 45
    new-instance v3, Laov;

    .line 46
    .line 47
    invoke-static {}, Laur;->a()Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    sget-object v5, Larn;->S:Laqw;

    .line 52
    .line 53
    invoke-static {p1, v5, v4}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    check-cast v4, Ljava/util/concurrent/Executor;

    .line 58
    .line 59
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    check-cast v4, Ljava/util/concurrent/Executor;

    .line 64
    .line 65
    move-object/from16 v5, p3

    .line 66
    .line 67
    invoke-direct {v3, v4, v5}, Laov;-><init>(Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraCharacteristics;)V

    .line 68
    .line 69
    .line 70
    iput-object v3, p0, Laon;->g:Laov;

    .line 71
    .line 72
    new-instance v7, Ljava/util/ArrayList;

    .line 73
    .line 74
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 75
    .line 76
    .line 77
    invoke-static {p1}, Lauh;->K(Laro;)I

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    const/16 v5, 0x100

    .line 82
    .line 83
    const/16 v6, 0x20

    .line 84
    .line 85
    if-eqz v4, :cond_0

    .line 86
    .line 87
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    invoke-interface {v7, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-interface {v7, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_0
    sget-object v4, Larn;->d:Laqw;

    .line 103
    .line 104
    invoke-static {p1, v4, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v4

    .line 108
    check-cast v4, Ljava/lang/Integer;

    .line 109
    .line 110
    if-eqz v4, :cond_1

    .line 111
    .line 112
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    goto :goto_0

    .line 117
    :cond_1
    sget-object v4, Laro;->l:Laqw;

    .line 118
    .line 119
    invoke-static {p1, v4, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v4

    .line 123
    check-cast v4, Ljava/lang/Integer;

    .line 124
    .line 125
    if-eqz v4, :cond_3

    .line 126
    .line 127
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 128
    .line 129
    .line 130
    move-result v8

    .line 131
    const/16 v9, 0x1005

    .line 132
    .line 133
    if-ne v8, v9, :cond_2

    .line 134
    .line 135
    move v5, v9

    .line 136
    goto :goto_0

    .line 137
    :cond_2
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 138
    .line 139
    .line 140
    move-result v4

    .line 141
    if-ne v4, v6, :cond_3

    .line 142
    .line 143
    move v5, v6

    .line 144
    :cond_3
    :goto_0
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    invoke-interface {v7, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    :goto_1
    invoke-virtual {p1}, Larn;->b()I

    .line 152
    .line 153
    .line 154
    move-result v6

    .line 155
    sget-object v4, Larn;->f:Laqw;

    .line 156
    .line 157
    invoke-static {p1, v4, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    move-object v9, v0

    .line 162
    check-cast v9, Lamn;

    .line 163
    .line 164
    new-instance v4, Laoi;

    .line 165
    .line 166
    new-instance v11, Lawh;

    .line 167
    .line 168
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 169
    .line 170
    .line 171
    new-instance v12, Lawh;

    .line 172
    .line 173
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 174
    .line 175
    .line 176
    move-object/from16 v5, p2

    .line 177
    .line 178
    move/from16 v8, p4

    .line 179
    .line 180
    move-object/from16 v10, p5

    .line 181
    .line 182
    invoke-direct/range {v4 .. v12}, Laoi;-><init>(Landroid/util/Size;ILjava/util/List;ZLamn;Laoq;Lawh;Lawh;)V

    .line 183
    .line 184
    .line 185
    iput-object v4, p0, Laon;->d:Laoi;

    .line 186
    .line 187
    iget-object p0, v1, Laaqb;->f:Ljava/lang/Object;

    .line 188
    .line 189
    const/4 v0, 0x1

    .line 190
    const/4 v5, 0x0

    .line 191
    if-nez p0, :cond_4

    .line 192
    .line 193
    iget-object p0, v1, Laaqb;->d:Ljava/lang/Object;

    .line 194
    .line 195
    if-nez p0, :cond_4

    .line 196
    .line 197
    move p0, v0

    .line 198
    goto :goto_2

    .line 199
    :cond_4
    move p0, v5

    .line 200
    :goto_2
    const-string v6, "CaptureNode does not support recreation yet."

    .line 201
    .line 202
    invoke-static {p0, v6}, Lbou;->i(ZLjava/lang/String;)V

    .line 203
    .line 204
    .line 205
    iput-object v4, v1, Laaqb;->f:Ljava/lang/Object;

    .line 206
    .line 207
    iget-object p0, v4, Laoi;->d:Landroid/util/Size;

    .line 208
    .line 209
    iget v6, v4, Laoi;->e:I

    .line 210
    .line 211
    iget-boolean v7, v4, Laoi;->g:Z

    .line 212
    .line 213
    new-instance v8, Laoh;

    .line 214
    .line 215
    invoke-direct {v8, v1}, Laoh;-><init>(Laaqb;)V

    .line 216
    .line 217
    .line 218
    iget-object v9, v4, Laoi;->f:Ljava/util/List;

    .line 219
    .line 220
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 221
    .line 222
    .line 223
    move-result v9

    .line 224
    if-le v9, v0, :cond_5

    .line 225
    .line 226
    move v9, v0

    .line 227
    goto :goto_3

    .line 228
    :cond_5
    move v9, v5

    .line 229
    :goto_3
    const/4 v10, 0x4

    .line 230
    if-nez v7, :cond_7

    .line 231
    .line 232
    iget-object v7, v4, Laoi;->h:Lamn;

    .line 233
    .line 234
    if-nez v7, :cond_7

    .line 235
    .line 236
    const/4 v7, 0x2

    .line 237
    if-eqz v9, :cond_6

    .line 238
    .line 239
    new-instance v2, Lams;

    .line 240
    .line 241
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 242
    .line 243
    .line 244
    move-result v11

    .line 245
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 246
    .line 247
    .line 248
    move-result v12

    .line 249
    invoke-direct {v2, v11, v12, v6, v10}, Lams;-><init>(IIII)V

    .line 250
    .line 251
    .line 252
    new-array v6, v7, [Laki;

    .line 253
    .line 254
    aput-object v8, v6, v5

    .line 255
    .line 256
    iget-object v11, v2, Lams;->f:Laki;

    .line 257
    .line 258
    aput-object v11, v6, v0

    .line 259
    .line 260
    invoke-static {v6}, Lauh;->S([Laki;)Laki;

    .line 261
    .line 262
    .line 263
    move-result-object v6

    .line 264
    iget-object v11, v4, Laoi;->f:Ljava/util/List;

    .line 265
    .line 266
    invoke-interface {v11, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v11

    .line 270
    check-cast v11, Ljava/lang/Integer;

    .line 271
    .line 272
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 273
    .line 274
    .line 275
    move-result v11

    .line 276
    new-instance v12, Lams;

    .line 277
    .line 278
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 279
    .line 280
    .line 281
    move-result v13

    .line 282
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 283
    .line 284
    .line 285
    move-result p0

    .line 286
    invoke-direct {v12, v13, p0, v11, v10}, Lams;-><init>(IIII)V

    .line 287
    .line 288
    .line 289
    new-array p0, v7, [Laki;

    .line 290
    .line 291
    aput-object v8, p0, v5

    .line 292
    .line 293
    iget-object v8, v12, Lams;->f:Laki;

    .line 294
    .line 295
    aput-object v8, p0, v0

    .line 296
    .line 297
    invoke-static {p0}, Lauh;->S([Laki;)Laki;

    .line 298
    .line 299
    .line 300
    move-result-object p0

    .line 301
    move-object v11, v2

    .line 302
    move-object v8, v6

    .line 303
    move-object v2, p0

    .line 304
    goto :goto_4

    .line 305
    :cond_6
    new-instance v11, Lams;

    .line 306
    .line 307
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 308
    .line 309
    .line 310
    move-result v12

    .line 311
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 312
    .line 313
    .line 314
    move-result p0

    .line 315
    invoke-direct {v11, v12, p0, v6, v10}, Lams;-><init>(IIII)V

    .line 316
    .line 317
    .line 318
    new-array p0, v7, [Laki;

    .line 319
    .line 320
    aput-object v8, p0, v5

    .line 321
    .line 322
    iget-object v6, v11, Lams;->f:Laki;

    .line 323
    .line 324
    aput-object v6, p0, v0

    .line 325
    .line 326
    invoke-static {p0}, Lauh;->S([Laki;)Laki;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    move-object v8, p0

    .line 331
    move-object v12, v2

    .line 332
    :goto_4
    new-instance p0, Lgw;

    .line 333
    .line 334
    invoke-direct {p0, v1, v7}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 335
    .line 336
    .line 337
    goto :goto_5

    .line 338
    :cond_7
    new-instance v7, Laop;

    .line 339
    .line 340
    iget-object v11, v4, Laoi;->h:Lamn;

    .line 341
    .line 342
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 343
    .line 344
    .line 345
    move-result v12

    .line 346
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 347
    .line 348
    .line 349
    move-result p0

    .line 350
    invoke-static {v11, v12, p0, v6}, Laaqb;->i(Lamn;III)Lars;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    invoke-direct {v7, p0}, Laop;-><init>(Lars;)V

    .line 355
    .line 356
    .line 357
    iput-object v7, v1, Laaqb;->c:Ljava/lang/Object;

    .line 358
    .line 359
    iget-object v11, v1, Laaqb;->c:Ljava/lang/Object;

    .line 360
    .line 361
    new-instance p0, Lgw;

    .line 362
    .line 363
    const/4 v6, 0x3

    .line 364
    invoke-direct {p0, v1, v6}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 365
    .line 366
    .line 367
    move-object v12, v2

    .line 368
    :goto_5
    iput-object v8, v4, Laoi;->l:Laki;

    .line 369
    .line 370
    if-eqz v9, :cond_8

    .line 371
    .line 372
    if-eqz v2, :cond_8

    .line 373
    .line 374
    iput-object v2, v4, Laoi;->m:Laki;

    .line 375
    .line 376
    :cond_8
    invoke-interface {v11}, Lars;->e()Landroid/view/Surface;

    .line 377
    .line 378
    .line 379
    move-result-object v2

    .line 380
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v2

    .line 384
    check-cast v2, Landroid/view/Surface;

    .line 385
    .line 386
    iget-object v6, v4, Laoi;->a:Lard;

    .line 387
    .line 388
    if-nez v6, :cond_9

    .line 389
    .line 390
    move v6, v0

    .line 391
    goto :goto_6

    .line 392
    :cond_9
    move v6, v5

    .line 393
    :goto_6
    const-string v7, "The surface is already set."

    .line 394
    .line 395
    invoke-static {v6, v7}, Lbou;->i(ZLjava/lang/String;)V

    .line 396
    .line 397
    .line 398
    new-instance v6, Lart;

    .line 399
    .line 400
    iget-object v7, v4, Laoi;->d:Landroid/util/Size;

    .line 401
    .line 402
    iget v8, v4, Laoi;->e:I

    .line 403
    .line 404
    invoke-direct {v6, v2, v7, v8}, Lart;-><init>(Landroid/view/Surface;Landroid/util/Size;I)V

    .line 405
    .line 406
    .line 407
    iput-object v6, v4, Laoi;->a:Lard;

    .line 408
    .line 409
    new-instance v2, Lane;

    .line 410
    .line 411
    invoke-direct {v2, v11}, Lane;-><init>(Lars;)V

    .line 412
    .line 413
    .line 414
    iput-object v2, v1, Laaqb;->d:Ljava/lang/Object;

    .line 415
    .line 416
    iget-object v2, v1, Laaqb;->d:Ljava/lang/Object;

    .line 417
    .line 418
    invoke-virtual {v1, v2}, Laaqb;->l(Lars;)V

    .line 419
    .line 420
    .line 421
    iget-object v2, v4, Laoi;->i:Laoq;

    .line 422
    .line 423
    if-eqz v2, :cond_a

    .line 424
    .line 425
    iget-object v6, v4, Laoi;->h:Lamn;

    .line 426
    .line 427
    iget-object v7, v2, Laoq;->a:Landroid/util/Size;

    .line 428
    .line 429
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 430
    .line 431
    .line 432
    move-result v7

    .line 433
    iget-object v8, v2, Laoq;->a:Landroid/util/Size;

    .line 434
    .line 435
    invoke-virtual {v8}, Landroid/util/Size;->getHeight()I

    .line 436
    .line 437
    .line 438
    move-result v8

    .line 439
    iget v11, v2, Laoq;->b:I

    .line 440
    .line 441
    invoke-static {v6, v7, v8, v11}, Laaqb;->i(Lamn;III)Lars;

    .line 442
    .line 443
    .line 444
    move-result-object v6

    .line 445
    new-instance v7, Lane;

    .line 446
    .line 447
    invoke-direct {v7, v6}, Lane;-><init>(Lars;)V

    .line 448
    .line 449
    .line 450
    iput-object v7, v1, Laaqb;->b:Ljava/lang/Object;

    .line 451
    .line 452
    iget-object v7, v1, Laaqb;->b:Ljava/lang/Object;

    .line 453
    .line 454
    new-instance v8, Laog;

    .line 455
    .line 456
    invoke-direct {v8, v1, v5}, Laog;-><init>(Ljava/lang/Object;I)V

    .line 457
    .line 458
    .line 459
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 460
    .line 461
    .line 462
    move-result-object v11

    .line 463
    check-cast v7, Lane;

    .line 464
    .line 465
    invoke-virtual {v7, v8, v11}, Lane;->j(Larr;Ljava/util/concurrent/Executor;)V

    .line 466
    .line 467
    .line 468
    invoke-interface {v6}, Lars;->e()Landroid/view/Surface;

    .line 469
    .line 470
    .line 471
    move-result-object v6

    .line 472
    iget-object v7, v2, Laoq;->a:Landroid/util/Size;

    .line 473
    .line 474
    iget v2, v2, Laoq;->b:I

    .line 475
    .line 476
    new-instance v8, Lart;

    .line 477
    .line 478
    invoke-direct {v8, v6, v7, v2}, Lart;-><init>(Landroid/view/Surface;Landroid/util/Size;I)V

    .line 479
    .line 480
    .line 481
    iput-object v8, v4, Laoi;->c:Lard;

    .line 482
    .line 483
    :cond_a
    if-eqz v9, :cond_c

    .line 484
    .line 485
    if-eqz v12, :cond_c

    .line 486
    .line 487
    iget-object v2, v4, Laoi;->f:Ljava/util/List;

    .line 488
    .line 489
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v2

    .line 493
    check-cast v2, Ljava/lang/Integer;

    .line 494
    .line 495
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 496
    .line 497
    .line 498
    move-result v2

    .line 499
    invoke-interface {v12}, Lars;->e()Landroid/view/Surface;

    .line 500
    .line 501
    .line 502
    move-result-object v6

    .line 503
    iget-object v7, v4, Laoi;->b:Lard;

    .line 504
    .line 505
    if-eqz v7, :cond_b

    .line 506
    .line 507
    move v0, v5

    .line 508
    :cond_b
    const-string v7, "The secondary surface is already set."

    .line 509
    .line 510
    invoke-static {v0, v7}, Lbou;->i(ZLjava/lang/String;)V

    .line 511
    .line 512
    .line 513
    new-instance v0, Lart;

    .line 514
    .line 515
    iget-object v7, v4, Laoi;->d:Landroid/util/Size;

    .line 516
    .line 517
    invoke-direct {v0, v6, v7, v2}, Lart;-><init>(Landroid/view/Surface;Landroid/util/Size;I)V

    .line 518
    .line 519
    .line 520
    iput-object v0, v4, Laoi;->b:Lard;

    .line 521
    .line 522
    new-instance v0, Lane;

    .line 523
    .line 524
    invoke-direct {v0, v12}, Lane;-><init>(Lars;)V

    .line 525
    .line 526
    .line 527
    iput-object v0, v1, Laaqb;->e:Ljava/lang/Object;

    .line 528
    .line 529
    iget-object v0, v1, Laaqb;->e:Ljava/lang/Object;

    .line 530
    .line 531
    invoke-virtual {v1, v0}, Laaqb;->l(Lars;)V

    .line 532
    .line 533
    .line 534
    :cond_c
    iget-object v0, v4, Laoi;->j:Lawh;

    .line 535
    .line 536
    iput-object p0, v0, Lawh;->a:Lbmr;

    .line 537
    .line 538
    iget-object p0, v4, Laoi;->k:Lawh;

    .line 539
    .line 540
    new-instance v0, Lgw;

    .line 541
    .line 542
    invoke-direct {v0, v1, v10}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 543
    .line 544
    .line 545
    iput-object v0, p0, Lawh;->a:Lbmr;

    .line 546
    .line 547
    iget p0, v4, Laoi;->e:I

    .line 548
    .line 549
    iget-object v0, v4, Laoi;->f:Ljava/util/List;

    .line 550
    .line 551
    new-instance v2, Laot;

    .line 552
    .line 553
    new-instance v4, Lawh;

    .line 554
    .line 555
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 556
    .line 557
    .line 558
    new-instance v6, Lawh;

    .line 559
    .line 560
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 561
    .line 562
    .line 563
    invoke-direct {v2, v4, v6, p0, v0}, Laot;-><init>(Lawh;Lawh;ILjava/util/List;)V

    .line 564
    .line 565
    .line 566
    iput-object v2, v1, Laaqb;->a:Ljava/lang/Object;

    .line 567
    .line 568
    iget-object p0, v1, Laaqb;->a:Ljava/lang/Object;

    .line 569
    .line 570
    check-cast p0, Laot;

    .line 571
    .line 572
    iput-object p0, v3, Laov;->c:Laot;

    .line 573
    .line 574
    iget-object v0, p0, Laot;->a:Lawh;

    .line 575
    .line 576
    new-instance v1, Lgw;

    .line 577
    .line 578
    const/4 v2, 0x5

    .line 579
    invoke-direct {v1, v3, v2}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 580
    .line 581
    .line 582
    iput-object v1, v0, Lawh;->a:Lbmr;

    .line 583
    .line 584
    iget-object v0, p0, Laot;->b:Lawh;

    .line 585
    .line 586
    new-instance v1, Lgw;

    .line 587
    .line 588
    const/4 v2, 0x6

    .line 589
    invoke-direct {v1, v3, v2}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 590
    .line 591
    .line 592
    iput-object v1, v0, Lawh;->a:Lbmr;

    .line 593
    .line 594
    new-instance v0, Laor;

    .line 595
    .line 596
    invoke-direct {v0, v5}, Laor;-><init>(I)V

    .line 597
    .line 598
    .line 599
    iput-object v0, v3, Laov;->d:Lawj;

    .line 600
    .line 601
    new-instance v0, Laom;

    .line 602
    .line 603
    iget-object v1, v3, Laov;->g:Lya;

    .line 604
    .line 605
    invoke-direct {v0, v1}, Laom;-><init>(Lya;)V

    .line 606
    .line 607
    .line 608
    iput-object v0, v3, Laov;->e:Lawj;

    .line 609
    .line 610
    iget p0, p0, Laot;->c:I

    .line 611
    .line 612
    return-void

    .line 613
    :cond_d
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 614
    .line 615
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 616
    .line 617
    .line 618
    move-result-object v1

    .line 619
    invoke-static {p1, v1}, Laus;->m(Lavs;Ljava/lang/String;)Ljava/lang/String;

    .line 620
    .line 621
    .line 622
    move-result-object v0

    .line 623
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 624
    .line 625
    .line 626
    move-result-object v0

    .line 627
    const-string v1, "Implementation is missing option unpacker for "

    .line 628
    .line 629
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v0

    .line 633
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 634
    .line 635
    .line 636
    throw p0
.end method


# virtual methods
.method public final a()V
    .locals 6

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Laus;->h()V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Laon;->f:Laaqb;

    .line 8
    .line 9
    iget-object v0, p0, Laaqb;->f:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Laoi;

    .line 16
    .line 17
    iget-object v1, p0, Laaqb;->d:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lane;

    .line 24
    .line 25
    iget-object v2, p0, Laaqb;->e:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object p0, p0, Laaqb;->b:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-virtual {v0}, Laoi;->a()Lard;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    invoke-virtual {v3}, Lard;->d()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Laoi;->a()Lard;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-virtual {v3}, Lard;->c()Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    new-instance v4, Lms;

    .line 45
    .line 46
    const/16 v5, 0x12

    .line 47
    .line 48
    invoke-direct {v4, v1, v5}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-interface {v3, v4, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 56
    .line 57
    .line 58
    iget-object v1, v0, Laoi;->c:Lard;

    .line 59
    .line 60
    if-eqz v1, :cond_0

    .line 61
    .line 62
    invoke-virtual {v1}, Lard;->d()V

    .line 63
    .line 64
    .line 65
    iget-object v1, v0, Laoi;->c:Lard;

    .line 66
    .line 67
    invoke-virtual {v1}, Lard;->c()Lycb;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    new-instance v3, Lms;

    .line 72
    .line 73
    const/16 v4, 0x13

    .line 74
    .line 75
    invoke-direct {v3, p0, v4}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    invoke-interface {v1, v3, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 83
    .line 84
    .line 85
    :cond_0
    iget-object p0, v0, Laoi;->f:Ljava/util/List;

    .line 86
    .line 87
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    const/4 v1, 0x1

    .line 92
    if-le p0, v1, :cond_1

    .line 93
    .line 94
    iget-object p0, v0, Laoi;->b:Lard;

    .line 95
    .line 96
    if-eqz p0, :cond_1

    .line 97
    .line 98
    invoke-virtual {p0}, Lard;->d()V

    .line 99
    .line 100
    .line 101
    iget-object p0, v0, Laoi;->b:Lard;

    .line 102
    .line 103
    invoke-virtual {p0}, Lard;->c()Lycb;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    new-instance v0, Lms;

    .line 108
    .line 109
    const/16 v1, 0x14

    .line 110
    .line 111
    invoke-direct {v0, v2, v1}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-interface {p0, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 119
    .line 120
    .line 121
    :cond_1
    return-void
.end method

.method public final b(Laoy;)V
    .locals 0

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laon;->d:Laoi;

    .line 5
    .line 6
    iget-object p0, p0, Laoi;->k:Lawh;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lawh;->accept(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
