.class public final synthetic Lhph;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lhpn;

.field public final synthetic b:Lovu;

.field public final synthetic c:Lpgo;


# direct methods
.method public synthetic constructor <init>(Lhpn;Lovu;Lpgo;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhph;->a:Lhpn;

    .line 5
    .line 6
    iput-object p2, p0, Lhph;->b:Lovu;

    .line 7
    .line 8
    iput-object p3, p0, Lhph;->c:Lpgo;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lhph;->a:Lhpn;

    .line 4
    .line 5
    iget-object v2, v0, Lhph;->c:Lpgo;

    .line 6
    .line 7
    move-object/from16 v3, p1

    .line 8
    .line 9
    check-cast v3, Lwyx;

    .line 10
    .line 11
    invoke-virtual {v2}, Lpgo;->toString()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v1}, Lhpn;->v()Lhpe;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    if-eqz v1, :cond_16

    .line 20
    .line 21
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    if-nez v4, :cond_17

    .line 26
    .line 27
    const/4 v4, 0x0

    .line 28
    invoke-virtual {v3, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    check-cast v5, Lovv;

    .line 33
    .line 34
    iget-object v5, v5, Lovv;->h:Lovw;

    .line 35
    .line 36
    sget-object v6, Lovw;->a:Lovw;

    .line 37
    .line 38
    if-ne v5, v6, :cond_17

    .line 39
    .line 40
    invoke-virtual {v3, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    check-cast v5, Lovv;

    .line 45
    .line 46
    iget-object v5, v5, Lovv;->k:Lovr;

    .line 47
    .line 48
    invoke-static {}, Livs;->a()Ljava/util/regex/Pattern;

    .line 49
    .line 50
    .line 51
    move-result-object v6

    .line 52
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    new-instance v7, Lfum;

    .line 57
    .line 58
    const/16 v8, 0x11

    .line 59
    .line 60
    invoke-direct {v7, v6, v8}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v3, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 68
    .line 69
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    check-cast v3, Lwyx;

    .line 74
    .line 75
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 76
    .line 77
    .line 78
    move-result v6

    .line 79
    if-eqz v6, :cond_0

    .line 80
    .line 81
    sget-object v0, Lovw;->s:Lovw;

    .line 82
    .line 83
    invoke-static {v0, v5}, Lotb;->b(Lovw;Lovr;)Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    return-object v3

    .line 88
    :cond_0
    iget-object v0, v0, Lhph;->b:Lovu;

    .line 89
    .line 90
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    sget-object v6, Lovu;->a:Lovu;

    .line 95
    .line 96
    invoke-virtual {v0}, Lovu;->ordinal()I

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    const/16 v7, 0x9

    .line 101
    .line 102
    const/16 v8, 0xa

    .line 103
    .line 104
    const/4 v9, 0x1

    .line 105
    if-eq v6, v7, :cond_1

    .line 106
    .line 107
    if-ne v6, v8, :cond_2

    .line 108
    .line 109
    invoke-static {v2}, Lhst;->a(Ljava/lang/String;)I

    .line 110
    .line 111
    .line 112
    move-result v6

    .line 113
    sget-object v7, Lhwk;->z:Lomh;

    .line 114
    .line 115
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v7

    .line 119
    check-cast v7, Ljava/lang/Long;

    .line 120
    .line 121
    invoke-virtual {v7}, Ljava/lang/Long;->intValue()I

    .line 122
    .line 123
    .line 124
    move-result v7

    .line 125
    sub-int/2addr v6, v7

    .line 126
    new-instance v7, Lhsq;

    .line 127
    .line 128
    int-to-float v6, v6

    .line 129
    invoke-direct {v7, v6, v9}, Lhsq;-><init>(FI)V

    .line 130
    .line 131
    .line 132
    invoke-interface {v3, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    goto :goto_0

    .line 137
    :cond_1
    invoke-static {v2}, Lhst;->a(Ljava/lang/String;)I

    .line 138
    .line 139
    .line 140
    move-result v6

    .line 141
    sget-object v7, Lhwk;->z:Lomh;

    .line 142
    .line 143
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v7

    .line 147
    check-cast v7, Ljava/lang/Long;

    .line 148
    .line 149
    invoke-virtual {v7}, Ljava/lang/Long;->intValue()I

    .line 150
    .line 151
    .line 152
    move-result v7

    .line 153
    add-int/2addr v6, v7

    .line 154
    new-instance v7, Lhsq;

    .line 155
    .line 156
    int-to-float v6, v6

    .line 157
    invoke-direct {v7, v6, v4}, Lhsq;-><init>(FI)V

    .line 158
    .line 159
    .line 160
    invoke-interface {v3, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 161
    .line 162
    .line 163
    move-result-object v3

    .line 164
    :cond_2
    :goto_0
    sget-object v6, Lhwk;->x:Lomh;

    .line 165
    .line 166
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v6

    .line 170
    check-cast v6, Ljava/lang/Double;

    .line 171
    .line 172
    invoke-virtual {v6}, Ljava/lang/Double;->doubleValue()D

    .line 173
    .line 174
    .line 175
    move-result-wide v6

    .line 176
    const-wide/16 v10, 0x0

    .line 177
    .line 178
    cmpg-double v6, v6, v10

    .line 179
    .line 180
    if-lez v6, :cond_5

    .line 181
    .line 182
    move-object v6, v1

    .line 183
    check-cast v6, Lhst;

    .line 184
    .line 185
    iget-object v7, v6, Lhst;->c:Lycb;

    .line 186
    .line 187
    invoke-interface {v7}, Lycb;->isDone()Z

    .line 188
    .line 189
    .line 190
    move-result v7

    .line 191
    if-eqz v7, :cond_5

    .line 192
    .line 193
    :try_start_0
    move-object v7, v1

    .line 194
    check-cast v7, Lhst;

    .line 195
    .line 196
    iget-object v7, v7, Lhst;->c:Lycb;

    .line 197
    .line 198
    invoke-static {v7}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v7

    .line 202
    check-cast v7, Ljava/lang/Boolean;

    .line 203
    .line 204
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 205
    .line 206
    .line 207
    move-result v7

    .line 208
    if-nez v7, :cond_3

    .line 209
    .line 210
    move-object v7, v1

    .line 211
    check-cast v7, Lhst;

    .line 212
    .line 213
    iget-object v7, v7, Lhst;->b:Lgdx;

    .line 214
    .line 215
    invoke-interface {v7}, Lgdx;->isLanguageIdentifierLoaded()Z

    .line 216
    .line 217
    .line 218
    move-result v7

    .line 219
    if-nez v7, :cond_3

    .line 220
    .line 221
    check-cast v1, Lhst;

    .line 222
    .line 223
    invoke-virtual {v1}, Lhst;->c()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 224
    .line 225
    .line 226
    goto :goto_1

    .line 227
    :cond_3
    invoke-virtual {v6, v2}, Lhst;->b(Ljava/lang/String;)Lwze;

    .line 228
    .line 229
    .line 230
    move-result-object v7

    .line 231
    invoke-virtual {v7}, Lwze;->isEmpty()Z

    .line 232
    .line 233
    .line 234
    move-result v12

    .line 235
    if-eqz v12, :cond_4

    .line 236
    .line 237
    iget-object v1, v6, Lhst;->b:Lgdx;

    .line 238
    .line 239
    invoke-interface {v1}, Lgdx;->isLanguageIdentifierLoaded()Z

    .line 240
    .line 241
    .line 242
    move-result v1

    .line 243
    if-nez v1, :cond_5

    .line 244
    .line 245
    invoke-virtual {v6}, Lhst;->c()V

    .line 246
    .line 247
    .line 248
    goto :goto_1

    .line 249
    :cond_4
    new-instance v6, Lhsr;

    .line 250
    .line 251
    invoke-direct {v6, v1, v7, v4}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 252
    .line 253
    .line 254
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    :catchall_0
    :cond_5
    :goto_1
    sget-object v1, Lovu;->e:Lovu;

    .line 259
    .line 260
    const/4 v6, 0x0

    .line 261
    if-eq v0, v1, :cond_7

    .line 262
    .line 263
    sget-object v1, Lhwk;->y:Lona;

    .line 264
    .line 265
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 266
    .line 267
    .line 268
    move-result-object v1

    .line 269
    check-cast v1, Lhwr;

    .line 270
    .line 271
    if-eqz v1, :cond_6

    .line 272
    .line 273
    iget-object v7, v1, Lhwr;->b:Laaxu;

    .line 274
    .line 275
    invoke-interface {v7}, Laaxu;->size()I

    .line 276
    .line 277
    .line 278
    move-result v7

    .line 279
    if-lez v7, :cond_6

    .line 280
    .line 281
    iget-object v1, v1, Lhwr;->b:Laaxu;

    .line 282
    .line 283
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    new-instance v7, Lfum;

    .line 288
    .line 289
    const/16 v12, 0x12

    .line 290
    .line 291
    invoke-direct {v7, v0, v12}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v1, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 295
    .line 296
    .line 297
    move-result-object v1

    .line 298
    invoke-interface {v1}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 299
    .line 300
    .line 301
    move-result-object v1

    .line 302
    invoke-virtual {v1, v6}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    check-cast v1, Lhwo;

    .line 307
    .line 308
    if-eqz v1, :cond_6

    .line 309
    .line 310
    iget v7, v1, Lhwo;->b:I

    .line 311
    .line 312
    and-int/lit8 v7, v7, 0x2

    .line 313
    .line 314
    if-eqz v7, :cond_6

    .line 315
    .line 316
    iget v1, v1, Lhwo;->d:F

    .line 317
    .line 318
    new-instance v7, Lhso;

    .line 319
    .line 320
    invoke-direct {v7, v1}, Lhso;-><init>(F)V

    .line 321
    .line 322
    .line 323
    goto :goto_2

    .line 324
    :cond_6
    new-instance v7, Lhsp;

    .line 325
    .line 326
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 327
    .line 328
    .line 329
    :goto_2
    sget-object v1, Lhst;->a:Ljava/util/regex/Pattern;

    .line 330
    .line 331
    invoke-virtual {v1, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    const-string v12, ""

    .line 336
    .line 337
    invoke-virtual {v1, v12}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    new-instance v12, Lhsr;

    .line 342
    .line 343
    invoke-direct {v12, v7, v1, v9}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 344
    .line 345
    .line 346
    invoke-interface {v3, v12}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 347
    .line 348
    .line 349
    move-result-object v3

    .line 350
    :cond_7
    sget-object v1, Lovu;->i:Lovu;

    .line 351
    .line 352
    const/4 v7, 0x3

    .line 353
    if-ne v0, v1, :cond_8

    .line 354
    .line 355
    invoke-static {v2}, Lrqg;->a(Ljava/lang/String;)Lrqf;

    .line 356
    .line 357
    .line 358
    move-result-object v2

    .line 359
    iget v2, v2, Lrqf;->a:I

    .line 360
    .line 361
    new-instance v12, Lfjn;

    .line 362
    .line 363
    invoke-direct {v12, v2, v7}, Lfjn;-><init>(II)V

    .line 364
    .line 365
    .line 366
    invoke-interface {v3, v12}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 367
    .line 368
    .line 369
    move-result-object v3

    .line 370
    :cond_8
    sget-object v2, Lhwk;->T:Lomh;

    .line 371
    .line 372
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v2

    .line 376
    check-cast v2, Ljava/lang/Boolean;

    .line 377
    .line 378
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 379
    .line 380
    .line 381
    move-result v2

    .line 382
    if-eqz v2, :cond_9

    .line 383
    .line 384
    new-instance v2, Lgts;

    .line 385
    .line 386
    invoke-direct {v2, v8}, Lgts;-><init>(I)V

    .line 387
    .line 388
    .line 389
    invoke-interface {v3, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    :cond_9
    sget-object v2, Lovv;->a:Ljava/util/Comparator;

    .line 394
    .line 395
    invoke-interface {v3, v2}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 396
    .line 397
    .line 398
    move-result-object v2

    .line 399
    const-wide/16 v12, 0x3

    .line 400
    .line 401
    invoke-interface {v2, v12, v13}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 402
    .line 403
    .line 404
    move-result-object v2

    .line 405
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 406
    .line 407
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    move-result-object v2

    .line 411
    check-cast v2, Lwyx;

    .line 412
    .line 413
    if-ne v0, v1, :cond_14

    .line 414
    .line 415
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 416
    .line 417
    .line 418
    move-result v0

    .line 419
    if-nez v0, :cond_14

    .line 420
    .line 421
    sget-object v0, Lhwk;->S:Lomh;

    .line 422
    .line 423
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    check-cast v0, Ljava/lang/Long;

    .line 428
    .line 429
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 430
    .line 431
    .line 432
    move-result v0

    .line 433
    if-ne v0, v7, :cond_14

    .line 434
    .line 435
    sget-object v0, Lhou;->a:Lxaf;

    .line 436
    .line 437
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 438
    .line 439
    .line 440
    move-result v0

    .line 441
    const/4 v3, -0x1

    .line 442
    move v7, v3

    .line 443
    move-object v13, v6

    .line 444
    move v6, v4

    .line 445
    :goto_3
    if-ge v6, v0, :cond_b

    .line 446
    .line 447
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 448
    .line 449
    .line 450
    move-result-object v8

    .line 451
    check-cast v8, Lovv;

    .line 452
    .line 453
    iget-object v12, v8, Lovv;->b:Ljava/lang/String;

    .line 454
    .line 455
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 456
    .line 457
    .line 458
    move-result v14

    .line 459
    invoke-virtual {v12, v4, v14}, Ljava/lang/String;->codePointCount(II)I

    .line 460
    .line 461
    .line 462
    move-result v12

    .line 463
    if-le v12, v7, :cond_a

    .line 464
    .line 465
    move-object v13, v8

    .line 466
    move v7, v12

    .line 467
    :cond_a
    add-int/lit8 v6, v6, 0x1

    .line 468
    .line 469
    goto :goto_3

    .line 470
    :cond_b
    if-eqz v13, :cond_14

    .line 471
    .line 472
    new-instance v16, Ljava/lang/StringBuilder;

    .line 473
    .line 474
    invoke-direct/range {v16 .. v16}, Ljava/lang/StringBuilder;-><init>()V

    .line 475
    .line 476
    .line 477
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 478
    .line 479
    invoke-direct {v0, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 480
    .line 481
    .line 482
    new-instance v14, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 483
    .line 484
    invoke-direct {v14, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 485
    .line 486
    .line 487
    new-instance v15, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 488
    .line 489
    invoke-direct {v15, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 490
    .line 491
    .line 492
    invoke-static {}, Laakf;->l()Lpho;

    .line 493
    .line 494
    .line 495
    move-result-object v6

    .line 496
    if-eqz v6, :cond_c

    .line 497
    .line 498
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 499
    .line 500
    .line 501
    move-result-object v6

    .line 502
    sget-object v7, Lhou;->a:Lxaf;

    .line 503
    .line 504
    iget-object v6, v6, Lskw;->g:Ljava/lang/String;

    .line 505
    .line 506
    invoke-virtual {v7, v6}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 507
    .line 508
    .line 509
    move-result v6

    .line 510
    if-nez v6, :cond_d

    .line 511
    .line 512
    :cond_c
    move/from16 v18, v9

    .line 513
    .line 514
    goto :goto_4

    .line 515
    :cond_d
    move/from16 v18, v4

    .line 516
    .line 517
    :goto_4
    new-instance v12, Lhot;

    .line 518
    .line 519
    move-object/from16 v17, v0

    .line 520
    .line 521
    invoke-direct/range {v12 .. v18}, Lhot;-><init>(Lovv;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/lang/StringBuilder;Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 522
    .line 523
    .line 524
    iget-object v0, v13, Lovv;->b:Ljava/lang/String;

    .line 525
    .line 526
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 527
    .line 528
    .line 529
    move-result v6

    .line 530
    if-nez v6, :cond_10

    .line 531
    .line 532
    new-instance v6, Ljava/lang/StringBuilder;

    .line 533
    .line 534
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 535
    .line 536
    .line 537
    new-instance v7, Ljava/util/HashMap;

    .line 538
    .line 539
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    .line 540
    .line 541
    .line 542
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 543
    .line 544
    .line 545
    move-result-object v4

    .line 546
    invoke-interface {v7, v4, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 550
    .line 551
    .line 552
    move-result-object v4

    .line 553
    invoke-static {v4, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 554
    .line 555
    .line 556
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 557
    .line 558
    .line 559
    move-result v8

    .line 560
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 561
    .line 562
    .line 563
    move-result v14

    .line 564
    move/from16 v19, v14

    .line 565
    .line 566
    move v14, v8

    .line 567
    move/from16 v8, v19

    .line 568
    .line 569
    :goto_5
    if-eq v8, v3, :cond_f

    .line 570
    .line 571
    invoke-virtual {v0, v14, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 572
    .line 573
    .line 574
    move-result-object v14

    .line 575
    invoke-static {v14}, Lrqg;->a(Ljava/lang/String;)Lrqf;

    .line 576
    .line 577
    .line 578
    move-result-object v15

    .line 579
    iget-boolean v15, v15, Lrqf;->b:Z

    .line 580
    .line 581
    if-eqz v15, :cond_e

    .line 582
    .line 583
    const/16 v14, 0x20

    .line 584
    .line 585
    invoke-virtual {v6, v14}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 586
    .line 587
    .line 588
    goto :goto_6

    .line 589
    :cond_e
    invoke-virtual {v6, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 590
    .line 591
    .line 592
    :goto_6
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->length()I

    .line 593
    .line 594
    .line 595
    move-result v14

    .line 596
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 597
    .line 598
    .line 599
    move-result-object v14

    .line 600
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 601
    .line 602
    .line 603
    move-result-object v15

    .line 604
    invoke-interface {v7, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 608
    .line 609
    .line 610
    move-result v14

    .line 611
    move/from16 v19, v14

    .line 612
    .line 613
    move v14, v8

    .line 614
    move/from16 v8, v19

    .line 615
    .line 616
    goto :goto_5

    .line 617
    :cond_f
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 618
    .line 619
    .line 620
    move-result-object v0

    .line 621
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$2()Landroid/icu/text/BreakIterator;

    .line 622
    .line 623
    .line 624
    move-result-object v4

    .line 625
    invoke-static {v4, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 626
    .line 627
    .line 628
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 633
    .line 634
    .line 635
    move-result v6

    .line 636
    move/from16 v19, v6

    .line 637
    .line 638
    move v6, v0

    .line 639
    move/from16 v0, v19

    .line 640
    .line 641
    :goto_7
    if-eq v0, v3, :cond_10

    .line 642
    .line 643
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 644
    .line 645
    .line 646
    move-result-object v6

    .line 647
    invoke-interface {v7, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v6

    .line 651
    check-cast v6, Ljava/lang/Integer;

    .line 652
    .line 653
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 654
    .line 655
    .line 656
    move-result-object v8

    .line 657
    invoke-interface {v7, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    move-result-object v8

    .line 661
    check-cast v8, Ljava/lang/Integer;

    .line 662
    .line 663
    invoke-static {v12, v6, v8}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 664
    .line 665
    .line 666
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 667
    .line 668
    .line 669
    move-result v6

    .line 670
    move/from16 v19, v6

    .line 671
    .line 672
    move v6, v0

    .line 673
    move/from16 v0, v19

    .line 674
    .line 675
    goto :goto_7

    .line 676
    :cond_10
    invoke-virtual/range {v17 .. v17}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 677
    .line 678
    .line 679
    move-result v0

    .line 680
    if-nez v0, :cond_11

    .line 681
    .line 682
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    goto :goto_8

    .line 687
    :cond_11
    invoke-virtual/range {v16 .. v16}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 688
    .line 689
    .line 690
    move-result-object v0

    .line 691
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    :goto_8
    invoke-virtual {v0}, Lj$/util/Optional;->isEmpty()Z

    .line 696
    .line 697
    .line 698
    move-result v3

    .line 699
    if-nez v3, :cond_14

    .line 700
    .line 701
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 702
    .line 703
    .line 704
    move-result-object v0

    .line 705
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 706
    .line 707
    .line 708
    move-result-object v3

    .line 709
    new-instance v4, Lfum;

    .line 710
    .line 711
    const/16 v6, 0x10

    .line 712
    .line 713
    invoke-direct {v4, v0, v6}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 714
    .line 715
    .line 716
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 717
    .line 718
    .line 719
    move-result v3

    .line 720
    if-nez v3, :cond_14

    .line 721
    .line 722
    invoke-static {}, Lovv;->a()Lovt;

    .line 723
    .line 724
    .line 725
    move-result-object v3

    .line 726
    check-cast v0, Ljava/lang/String;

    .line 727
    .line 728
    invoke-virtual {v3, v0}, Lovt;->i(Ljava/lang/String;)V

    .line 729
    .line 730
    .line 731
    invoke-virtual {v3, v9}, Lovt;->d(I)V

    .line 732
    .line 733
    .line 734
    invoke-virtual {v2}, Lwyx;->size()I

    .line 735
    .line 736
    .line 737
    move-result v0

    .line 738
    if-le v0, v9, :cond_12

    .line 739
    .line 740
    invoke-virtual {v2, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 741
    .line 742
    .line 743
    move-result-object v0

    .line 744
    check-cast v0, Lovv;

    .line 745
    .line 746
    iget-wide v6, v0, Lovv;->e:D

    .line 747
    .line 748
    const-wide/high16 v10, 0x3ff0000000000000L    # 1.0

    .line 749
    .line 750
    add-double/2addr v10, v6

    .line 751
    :cond_12
    invoke-virtual {v3, v10, v11}, Lovt;->g(D)V

    .line 752
    .line 753
    .line 754
    sget-object v0, Lovw;->a:Lovw;

    .line 755
    .line 756
    invoke-virtual {v3, v0}, Lovt;->c(Lovw;)V

    .line 757
    .line 758
    .line 759
    iget-object v0, v13, Lovv;->g:Ljava/lang/String;

    .line 760
    .line 761
    invoke-virtual {v3, v0}, Lovt;->h(Ljava/lang/String;)V

    .line 762
    .line 763
    .line 764
    iget-object v0, v13, Lovv;->i:Ljava/lang/String;

    .line 765
    .line 766
    invoke-virtual {v3, v0}, Lovt;->f(Ljava/lang/String;)V

    .line 767
    .line 768
    .line 769
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 770
    .line 771
    .line 772
    move-result-object v0

    .line 773
    invoke-virtual {v3, v0}, Lovt;->k(Lj$/util/Optional;)V

    .line 774
    .line 775
    .line 776
    iget-object v0, v13, Lovv;->k:Lovr;

    .line 777
    .line 778
    invoke-virtual {v3, v0}, Lovt;->b(Lovr;)V

    .line 779
    .line 780
    .line 781
    invoke-virtual {v3}, Lovt;->a()Lovv;

    .line 782
    .line 783
    .line 784
    move-result-object v0

    .line 785
    new-instance v1, Ljava/util/ArrayList;

    .line 786
    .line 787
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 788
    .line 789
    .line 790
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 791
    .line 792
    .line 793
    move-result v2

    .line 794
    if-lez v2, :cond_13

    .line 795
    .line 796
    invoke-virtual {v1, v9, v0}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 797
    .line 798
    .line 799
    :cond_13
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 800
    .line 801
    .line 802
    move-result-object v2

    .line 803
    :cond_14
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 804
    .line 805
    .line 806
    move-result v0

    .line 807
    if-eqz v0, :cond_15

    .line 808
    .line 809
    sget-object v0, Lovw;->i:Lovw;

    .line 810
    .line 811
    invoke-static {v0, v5}, Lotb;->b(Lovw;Lovr;)Lwyx;

    .line 812
    .line 813
    .line 814
    move-result-object v0

    .line 815
    move-object v3, v0

    .line 816
    goto :goto_9

    .line 817
    :cond_15
    move-object v3, v2

    .line 818
    goto :goto_9

    .line 819
    :cond_16
    sget-object v0, Lhpn;->a:Lxhg;

    .line 820
    .line 821
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 822
    .line 823
    .line 824
    move-result-object v0

    .line 825
    check-cast v0, Lxhd;

    .line 826
    .line 827
    const/16 v1, 0x3ae

    .line 828
    .line 829
    const-string v2, "JarvisExtension.java"

    .line 830
    .line 831
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 832
    .line 833
    const-string v5, "postProcess"

    .line 834
    .line 835
    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 836
    .line 837
    .line 838
    move-result-object v0

    .line 839
    check-cast v0, Lxhd;

    .line 840
    .line 841
    const-string v1, "Post processing is null"

    .line 842
    .line 843
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 844
    .line 845
    .line 846
    :cond_17
    :goto_9
    return-object v3
.end method
