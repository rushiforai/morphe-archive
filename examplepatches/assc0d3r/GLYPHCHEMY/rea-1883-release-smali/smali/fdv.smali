.class public final Lfdv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "disable_comma_period_key_for_ios_switcher"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lfdv;->b:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public static a(Landroid/content/Context;Lqzm;)V
    .locals 10

    .line 1
    invoke-virtual {p1}, Lqzm;->F()Lqyr;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0}, Lskm;->g(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const v1, 0x7f0300a0

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, v1}, Lqyr;->b(I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    const/16 v1, 0x11

    .line 18
    .line 19
    new-array v2, v1, [I

    .line 20
    .line 21
    fill-array-data v2, :array_0

    .line 22
    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    move v4, v3

    .line 26
    :goto_0
    if-ge v4, v1, :cond_1

    .line 27
    .line 28
    aget v5, v2, v4

    .line 29
    .line 30
    invoke-virtual {v0, v5}, Lqyr;->b(I)V

    .line 31
    .line 32
    .line 33
    add-int/lit8 v4, v4, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    const v1, 0x7f0300a3

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0, v1}, Lqyr;->b(I)V

    .line 40
    .line 41
    .line 42
    const v1, 0x7f0300a2

    .line 43
    .line 44
    .line 45
    filled-new-array {v1}, [I

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {v0, v1}, Lqyr;->c([I)V

    .line 50
    .line 51
    .line 52
    invoke-static {p0}, Lskm;->q(Landroid/content/Context;)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_2

    .line 57
    .line 58
    const v1, 0x7f140a83

    .line 59
    .line 60
    .line 61
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-virtual {v0, v1, v2}, Lqyr;->i(ILjava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    :cond_2
    new-instance v1, Levl;

    .line 67
    .line 68
    invoke-direct {v1, p0}, Levl;-><init>(Landroid/content/Context;)V

    .line 69
    .line 70
    .line 71
    const v2, 0x7f140a7f

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v2, v1}, Lqyr;->j(ILwsj;)V

    .line 75
    .line 76
    .line 77
    new-instance v1, Levq;

    .line 78
    .line 79
    invoke-direct {v1, p0}, Levq;-><init>(Landroid/content/Context;)V

    .line 80
    .line 81
    .line 82
    const v2, 0x7f140a82

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0, v2, v1}, Lqyr;->j(ILwsj;)V

    .line 86
    .line 87
    .line 88
    new-instance v1, Lfdr;

    .line 89
    .line 90
    invoke-direct {v1, p1, v3}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    const v2, 0x7f140941

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0, v2, v1}, Lqyr;->j(ILwsj;)V

    .line 97
    .line 98
    .line 99
    new-instance v1, Lqyx;

    .line 100
    .line 101
    sget-object v2, Lgnw;->p:Lomh;

    .line 102
    .line 103
    invoke-direct {v1, v2}, Lqyx;-><init>(Lomh;)V

    .line 104
    .line 105
    .line 106
    const v2, 0x7f14093b

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0, v2, v1}, Lqyr;->j(ILwsj;)V

    .line 110
    .line 111
    .line 112
    new-instance v1, Lfdr;

    .line 113
    .line 114
    const/4 v2, 0x2

    .line 115
    invoke-direct {v1, p0, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    const v4, 0x7f140960

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v4, v1}, Lqyr;->j(ILwsj;)V

    .line 122
    .line 123
    .line 124
    new-instance v1, Lfdr;

    .line 125
    .line 126
    const/4 v4, 0x3

    .line 127
    invoke-direct {v1, p0, v4}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    const v5, 0x7f140942

    .line 131
    .line 132
    .line 133
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 134
    .line 135
    .line 136
    const v1, 0x7f140a3d

    .line 137
    .line 138
    .line 139
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    new-instance v5, Lfdr;

    .line 144
    .line 145
    const/4 v6, 0x4

    .line 146
    invoke-direct {v5, p0, v6}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v0, v1, v5}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 150
    .line 151
    .line 152
    const v1, 0x7f140989

    .line 153
    .line 154
    .line 155
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    new-instance v5, Lfue;

    .line 160
    .line 161
    const/4 v7, 0x1

    .line 162
    invoke-direct {v5, p0, v7}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v0, v1, v5}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 166
    .line 167
    .line 168
    const v1, 0x7f140a9e

    .line 169
    .line 170
    .line 171
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    new-instance v5, Lfdr;

    .line 176
    .line 177
    const/4 v8, 0x5

    .line 178
    invoke-direct {v5, p0, v8}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v0, v1, v5}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 182
    .line 183
    .line 184
    new-instance v1, Lqyx;

    .line 185
    .line 186
    sget-object v5, Lihw;->cH:Lomh;

    .line 187
    .line 188
    invoke-direct {v1, v5}, Lqyx;-><init>(Lomh;)V

    .line 189
    .line 190
    .line 191
    const v5, 0x7f140a21

    .line 192
    .line 193
    .line 194
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 195
    .line 196
    .line 197
    const v1, 0x7f14092b

    .line 198
    .line 199
    .line 200
    invoke-virtual {p1, v1}, Lqzm;->ak(I)Z

    .line 201
    .line 202
    .line 203
    move-result v5

    .line 204
    if-eqz v5, :cond_3

    .line 205
    .line 206
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 207
    .line 208
    .line 209
    move-result-object v5

    .line 210
    const v9, 0x7f050037

    .line 211
    .line 212
    .line 213
    invoke-virtual {v5, v9}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    invoke-virtual {p1, v1, v5}, Lcgm;->x(IZ)Z

    .line 218
    .line 219
    .line 220
    move-result v1

    .line 221
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    const v5, 0x7f14092c

    .line 226
    .line 227
    .line 228
    invoke-virtual {v0, v5, v1}, Lqyr;->i(ILjava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    const v5, 0x7f14092f

    .line 232
    .line 233
    .line 234
    invoke-virtual {v0, v5, v1}, Lqyr;->i(ILjava/lang/Object;)V

    .line 235
    .line 236
    .line 237
    const v5, 0x7f140932

    .line 238
    .line 239
    .line 240
    invoke-virtual {v0, v5, v1}, Lqyr;->i(ILjava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    new-instance v1, Lfdr;

    .line 244
    .line 245
    const/4 v5, 0x6

    .line 246
    invoke-direct {v1, p0, v5}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 247
    .line 248
    .line 249
    const v5, 0x7f14093c

    .line 250
    .line 251
    .line 252
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 253
    .line 254
    .line 255
    :cond_3
    new-instance v1, Lqyx;

    .line 256
    .line 257
    sget-object v5, Lsnk;->s:Lomh;

    .line 258
    .line 259
    invoke-direct {v1, v5}, Lqyx;-><init>(Lomh;)V

    .line 260
    .line 261
    .line 262
    const v5, 0x7f14093f

    .line 263
    .line 264
    .line 265
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 266
    .line 267
    .line 268
    new-instance v1, Lfds;

    .line 269
    .line 270
    invoke-direct {v1, v7}, Lfds;-><init>(I)V

    .line 271
    .line 272
    .line 273
    const v5, 0x7f1408ea

    .line 274
    .line 275
    .line 276
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 277
    .line 278
    .line 279
    new-instance v1, Lfds;

    .line 280
    .line 281
    invoke-direct {v1, v3}, Lfds;-><init>(I)V

    .line 282
    .line 283
    .line 284
    const v5, 0x7f140987

    .line 285
    .line 286
    .line 287
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 288
    .line 289
    .line 290
    new-instance v1, Lqyx;

    .line 291
    .line 292
    sget-object v5, Lrjt;->f:Lomh;

    .line 293
    .line 294
    invoke-direct {v1, v5}, Lqyx;-><init>(Lomh;)V

    .line 295
    .line 296
    .line 297
    const v5, 0x7f140a60

    .line 298
    .line 299
    .line 300
    invoke-virtual {v0, v5, v1}, Lqyr;->j(ILwsj;)V

    .line 301
    .line 302
    .line 303
    sget-object v1, Lmsa;->b:Lmsa;

    .line 304
    .line 305
    invoke-static {v1}, Lpjh;->ae(Lmsa;)Lxaf;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 310
    .line 311
    .line 312
    move-result-object v1

    .line 313
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 314
    .line 315
    .line 316
    move-result v5

    .line 317
    if-eqz v5, :cond_4

    .line 318
    .line 319
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v5

    .line 323
    check-cast v5, Ljava/lang/String;

    .line 324
    .line 325
    new-instance v9, Lfds;

    .line 326
    .line 327
    invoke-direct {v9, v4}, Lfds;-><init>(I)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v0, v5, v9}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 331
    .line 332
    .line 333
    goto :goto_1

    .line 334
    :cond_4
    sget-object v1, Lmsa;->a:Lmsa;

    .line 335
    .line 336
    invoke-static {v1}, Lpjh;->ae(Lmsa;)Lxaf;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 341
    .line 342
    .line 343
    move-result-object v1

    .line 344
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 345
    .line 346
    .line 347
    move-result v4

    .line 348
    if-eqz v4, :cond_5

    .line 349
    .line 350
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v4

    .line 354
    check-cast v4, Ljava/lang/String;

    .line 355
    .line 356
    new-instance v5, Lfds;

    .line 357
    .line 358
    invoke-direct {v5, v2}, Lfds;-><init>(I)V

    .line 359
    .line 360
    .line 361
    invoke-virtual {v0, v4, v5}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 362
    .line 363
    .line 364
    goto :goto_2

    .line 365
    :cond_5
    sget-object v1, Lmsa;->c:Lmsa;

    .line 366
    .line 367
    invoke-static {v1}, Lpjh;->ae(Lmsa;)Lxaf;

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 372
    .line 373
    .line 374
    move-result-object v1

    .line 375
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 376
    .line 377
    .line 378
    move-result v4

    .line 379
    if-eqz v4, :cond_6

    .line 380
    .line 381
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v4

    .line 385
    check-cast v4, Ljava/lang/String;

    .line 386
    .line 387
    new-instance v5, Lfds;

    .line 388
    .line 389
    invoke-direct {v5, v6}, Lfds;-><init>(I)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v0, v4, v5}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 393
    .line 394
    .line 395
    goto :goto_3

    .line 396
    :cond_6
    sget-object v1, Lmsa;->e:Lmsa;

    .line 397
    .line 398
    invoke-static {v1}, Lpjh;->ae(Lmsa;)Lxaf;

    .line 399
    .line 400
    .line 401
    move-result-object v1

    .line 402
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 407
    .line 408
    .line 409
    move-result v4

    .line 410
    if-eqz v4, :cond_7

    .line 411
    .line 412
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v4

    .line 416
    check-cast v4, Ljava/lang/String;

    .line 417
    .line 418
    new-instance v5, Lfds;

    .line 419
    .line 420
    invoke-direct {v5, v8}, Lfds;-><init>(I)V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v0, v4, v5}, Lqyr;->k(Ljava/lang/String;Lwsj;)V

    .line 424
    .line 425
    .line 426
    goto :goto_4

    .line 427
    :cond_7
    new-instance v1, Lqyx;

    .line 428
    .line 429
    sget-object v4, Lpie;->g:Lomd;

    .line 430
    .line 431
    invoke-virtual {v4, p0}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 432
    .line 433
    .line 434
    move-result-object v4

    .line 435
    invoke-direct {v1, v4}, Lqyx;-><init>(Lomh;)V

    .line 436
    .line 437
    .line 438
    const v4, 0x7f14095d

    .line 439
    .line 440
    .line 441
    invoke-virtual {v0, v4, v1}, Lqyr;->j(ILwsj;)V

    .line 442
    .line 443
    .line 444
    new-instance v1, Lqyx;

    .line 445
    .line 446
    sget-object v4, Lrhi;->a:Lomh;

    .line 447
    .line 448
    invoke-direct {v1, v4}, Lqyx;-><init>(Lomh;)V

    .line 449
    .line 450
    .line 451
    const v4, 0x7f14096d

    .line 452
    .line 453
    .line 454
    invoke-virtual {v0, v4, v1}, Lqyr;->j(ILwsj;)V

    .line 455
    .line 456
    .line 457
    new-instance v1, Lqyv;

    .line 458
    .line 459
    sget-object v4, Lndf;->d:Lomh;

    .line 460
    .line 461
    new-instance v5, Lnzt;

    .line 462
    .line 463
    invoke-direct {v5, p0, v7}, Lnzt;-><init>(Ljava/lang/Object;I)V

    .line 464
    .line 465
    .line 466
    new-instance v6, Lqys;

    .line 467
    .line 468
    new-instance v8, Lfdt;

    .line 469
    .line 470
    invoke-direct {v8, v3}, Lfdt;-><init>(I)V

    .line 471
    .line 472
    .line 473
    const v9, 0x7f140957

    .line 474
    .line 475
    .line 476
    invoke-direct {v6, p1, v9, v8}, Lqys;-><init>(Lqzm;ILjava/util/function/Function;)V

    .line 477
    .line 478
    .line 479
    invoke-direct {v1, v4, v5, v6}, Lqyv;-><init>(Lomh;Ljava/util/function/BiFunction;Lwsj;)V

    .line 480
    .line 481
    .line 482
    const v4, 0x7f1409b5

    .line 483
    .line 484
    .line 485
    invoke-virtual {v0, v4, v1}, Lqyr;->j(ILwsj;)V

    .line 486
    .line 487
    .line 488
    new-instance v1, Lqyv;

    .line 489
    .line 490
    sget-object v4, Lfdv;->b:Lomh;

    .line 491
    .line 492
    new-instance v5, Lfdu;

    .line 493
    .line 494
    invoke-direct {v5, v3}, Lfdu;-><init>(I)V

    .line 495
    .line 496
    .line 497
    new-instance v3, Lqys;

    .line 498
    .line 499
    new-instance v6, Leqt;

    .line 500
    .line 501
    const/16 v8, 0x13

    .line 502
    .line 503
    invoke-direct {v6, v8}, Leqt;-><init>(I)V

    .line 504
    .line 505
    .line 506
    const v8, 0x7f1409a4

    .line 507
    .line 508
    .line 509
    invoke-direct {v3, p1, v8, v6}, Lqys;-><init>(Lqzm;ILjava/util/function/Function;)V

    .line 510
    .line 511
    .line 512
    invoke-direct {v1, v4, v5, v3}, Lqyv;-><init>(Lomh;Ljava/util/function/BiFunction;Lwsj;)V

    .line 513
    .line 514
    .line 515
    const v3, 0x7f140a7d

    .line 516
    .line 517
    .line 518
    invoke-virtual {v0, v3, v1}, Lqyr;->j(ILwsj;)V

    .line 519
    .line 520
    .line 521
    new-instance v1, Lqyv;

    .line 522
    .line 523
    new-instance v3, Lfdu;

    .line 524
    .line 525
    invoke-direct {v3, v2}, Lfdu;-><init>(I)V

    .line 526
    .line 527
    .line 528
    new-instance v2, Lqys;

    .line 529
    .line 530
    new-instance v5, Lfdt;

    .line 531
    .line 532
    invoke-direct {v5, v7}, Lfdt;-><init>(I)V

    .line 533
    .line 534
    .line 535
    invoke-direct {v2, p1, v8, v5}, Lqys;-><init>(Lqzm;ILjava/util/function/Function;)V

    .line 536
    .line 537
    .line 538
    invoke-direct {v1, v4, v3, v2}, Lqyv;-><init>(Lomh;Ljava/util/function/BiFunction;Lwsj;)V

    .line 539
    .line 540
    .line 541
    const v2, 0x7f140a84

    .line 542
    .line 543
    .line 544
    invoke-virtual {v0, v2, v1}, Lqyr;->j(ILwsj;)V

    .line 545
    .line 546
    .line 547
    if-nez p0, :cond_8

    .line 548
    .line 549
    const-string v1, "context"

    .line 550
    .line 551
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    :cond_8
    invoke-static {p0}, Lslh;->b(Landroid/content/Context;)Z

    .line 555
    .line 556
    .line 557
    move-result v1

    .line 558
    if-nez v1, :cond_9

    .line 559
    .line 560
    new-instance v1, Loqn;

    .line 561
    .line 562
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 563
    .line 564
    .line 565
    goto :goto_5

    .line 566
    :cond_9
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 567
    .line 568
    .line 569
    move-result-object v1

    .line 570
    const-string v2, "getApplicationContext(...)"

    .line 571
    .line 572
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 573
    .line 574
    .line 575
    const-class v2, Loqo;

    .line 576
    .line 577
    invoke-static {v1, v2}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    move-result-object v1

    .line 581
    check-cast v1, Loqo;

    .line 582
    .line 583
    invoke-interface {v1}, Loqo;->ae()Loqp;

    .line 584
    .line 585
    .line 586
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 587
    goto :goto_5

    .line 588
    :catch_0
    move-exception v1

    .line 589
    sget-object v2, Loqp;->a:Lxhg;

    .line 590
    .line 591
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 592
    .line 593
    .line 594
    move-result-object v2

    .line 595
    check-cast v2, Lxhd;

    .line 596
    .line 597
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 598
    .line 599
    .line 600
    move-result-object v1

    .line 601
    const/16 v2, 0x83

    .line 602
    .line 603
    const-string v3, "SpaceLongPressFreeCursorDefaultValueSupplier.kt"

    .line 604
    .line 605
    const-string v4, "com/google/android/libraries/inputmethod/freecursor/SpaceLongPressFreeCursorDefaultValueSupplier$Companion"

    .line 606
    .line 607
    const-string v5, "create"

    .line 608
    .line 609
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 610
    .line 611
    .line 612
    move-result-object v1

    .line 613
    check-cast v1, Lxhd;

    .line 614
    .line 615
    const-string v2, "Skipping UsageStore lookup for pref_key_enable_free_cursor_by_long_press_space because the Application context does not implement Hilt\'s GeneratedComponentManager. To test UsageStore-backed default values in Robolectric, annotate the test with @HiltAndroidTest and @Config(application = HiltTestApplication.class)."

    .line 616
    .line 617
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 618
    .line 619
    .line 620
    new-instance v1, Loqn;

    .line 621
    .line 622
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 623
    .line 624
    .line 625
    :goto_5
    const v2, 0x7f140943

    .line 626
    .line 627
    .line 628
    invoke-virtual {v0, v2, v1}, Lqyr;->j(ILwsj;)V

    .line 629
    .line 630
    .line 631
    new-instance v1, Lqyv;

    .line 632
    .line 633
    sget-object v2, Lqvr;->a:Lomd;

    .line 634
    .line 635
    invoke-virtual {v2, p0}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 636
    .line 637
    .line 638
    move-result-object p0

    .line 639
    new-instance v2, Lfdu;

    .line 640
    .line 641
    invoke-direct {v2, v7}, Lfdu;-><init>(I)V

    .line 642
    .line 643
    .line 644
    new-instance v3, Lqvu;

    .line 645
    .line 646
    invoke-direct {v3}, Lqvu;-><init>()V

    .line 647
    .line 648
    .line 649
    invoke-direct {v1, p0, v2, v3}, Lqyv;-><init>(Lomh;Ljava/util/function/BiFunction;Lwsj;)V

    .line 650
    .line 651
    .line 652
    const p0, 0x7f14095f

    .line 653
    .line 654
    .line 655
    invoke-virtual {v0, p0, v1}, Lqyr;->j(ILwsj;)V

    .line 656
    .line 657
    .line 658
    invoke-virtual {p1, v0}, Lqzm;->Q(Lqyr;)V

    .line 659
    .line 660
    .line 661
    return-void

    .line 662
    nop

    .line 663
    :array_0
    .array-data 4
        0x7f0300a9
        0x7f0300ad
        0x7f0300a4
        0x7f0300a5
        0x7f0300a6
        0x7f0300a7
        0x7f0300a8
        0x7f0300aa
        0x7f0300af
        0x7f0300ae
        0x7f0300b4
        0x7f0300ab
        0x7f0300ac
        0x7f0300a1
        0x7f0300b0
        0x7f0300b1
        0x7f0300b2
    .end array-data
.end method
