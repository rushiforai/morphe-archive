.class public final synthetic Linu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Linv;

.field public final synthetic b:Labjg;


# direct methods
.method public synthetic constructor <init>(Linv;Labjg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Linu;->a:Linv;

    .line 5
    .line 6
    iput-object p2, p0, Linu;->b:Labjg;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Linu;->a:Linv;

    .line 4
    .line 5
    iget v2, v1, Linv;->a:I

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    add-int/2addr v2, v3

    .line 9
    iput v2, v1, Linv;->a:I

    .line 10
    .line 11
    iget-object v0, v0, Linu;->b:Labjg;

    .line 12
    .line 13
    iget v2, v0, Labjg;->c:I

    .line 14
    .line 15
    invoke-static {v2}, La;->av(I)I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    const/4 v5, 0x2

    .line 20
    if-eqz v4, :cond_0

    .line 21
    .line 22
    if-ne v4, v5, :cond_0

    .line 23
    .line 24
    iget-object v0, v1, Linv;->c:Lino;

    .line 25
    .line 26
    invoke-interface {v0}, Lino;->g()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :cond_0
    invoke-static {v2}, La;->av(I)I

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    const/4 v6, 0x3

    .line 35
    if-eqz v4, :cond_2

    .line 36
    .line 37
    if-ne v4, v6, :cond_2

    .line 38
    .line 39
    iget-object v2, v1, Linv;->e:Liny;

    .line 40
    .line 41
    iget-object v2, v2, Liny;->g:Liom;

    .line 42
    .line 43
    iget-boolean v2, v2, Liom;->d:Z

    .line 44
    .line 45
    if-eqz v2, :cond_1

    .line 46
    .line 47
    sget-object v2, Lndf;->I:Lomh;

    .line 48
    .line 49
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Ljava/lang/Boolean;

    .line 54
    .line 55
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-eqz v2, :cond_1

    .line 60
    .line 61
    iget v2, v0, Labjg;->d:I

    .line 62
    .line 63
    sget-object v3, Lacdd;->i:Lacdd;

    .line 64
    .line 65
    iget v3, v3, Lacdd;->r:I

    .line 66
    .line 67
    if-ne v2, v3, :cond_1

    .line 68
    .line 69
    new-instance v2, Liog;

    .line 70
    .line 71
    iget v3, v0, Labjg;->d:I

    .line 72
    .line 73
    iget-object v0, v0, Labjg;->e:Ljava/lang/String;

    .line 74
    .line 75
    invoke-direct {v2, v3, v0}, Liog;-><init>(ILjava/lang/String;)V

    .line 76
    .line 77
    .line 78
    iput-object v2, v1, Linv;->b:Liog;

    .line 79
    .line 80
    return-void

    .line 81
    :cond_1
    new-instance v2, Liog;

    .line 82
    .line 83
    iget v3, v0, Labjg;->d:I

    .line 84
    .line 85
    iget-object v0, v0, Labjg;->e:Ljava/lang/String;

    .line 86
    .line 87
    invoke-direct {v2, v3, v0}, Liog;-><init>(ILjava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v1, v2}, Linv;->b(Ljava/lang/Throwable;)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :cond_2
    invoke-static {v2}, La;->av(I)I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    const/4 v4, 0x4

    .line 99
    if-eqz v2, :cond_3

    .line 100
    .line 101
    if-ne v2, v4, :cond_3

    .line 102
    .line 103
    sget-object v0, Liny;->a:Lxhg;

    .line 104
    .line 105
    sget-object v1, Lood;->a:Lood;

    .line 106
    .line 107
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    const/16 v1, 0x3e4

    .line 112
    .line 113
    const-string v2, "NetworkSpeechRecognizer.java"

    .line 114
    .line 115
    const-string v3, "com/google/android/apps/inputmethod/libs/news3/recognition/NetworkSpeechRecognizer$4"

    .line 116
    .line 117
    const-string v4, "processValue"

    .line 118
    .line 119
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Lxhd;

    .line 124
    .line 125
    const-string v1, "Unexpected S3Status.NOT_STARTED received."

    .line 126
    .line 127
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :cond_3
    iget-object v2, v1, Linv;->c:Lino;

    .line 132
    .line 133
    iget-object v7, v1, Linv;->f:Lkpp;

    .line 134
    .line 135
    sget-object v8, Labmi;->f:Laegx;

    .line 136
    .line 137
    invoke-virtual {v0, v8}, Laaxc;->d(Laegx;)V

    .line 138
    .line 139
    .line 140
    iget-object v9, v0, Laaxc;->w:Laawv;

    .line 141
    .line 142
    iget-object v10, v8, Laegx;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast v10, Laaxd;

    .line 145
    .line 146
    invoke-virtual {v9, v10}, Laawv;->l(Laaxd;)Z

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    const/4 v11, 0x0

    .line 151
    if-eqz v9, :cond_14

    .line 152
    .line 153
    invoke-virtual {v0, v8}, Laaxc;->d(Laegx;)V

    .line 154
    .line 155
    .line 156
    iget-object v9, v0, Laaxc;->w:Laawv;

    .line 157
    .line 158
    invoke-virtual {v9, v10}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v9

    .line 162
    if-nez v9, :cond_4

    .line 163
    .line 164
    iget-object v9, v8, Laegx;->d:Ljava/lang/Object;

    .line 165
    .line 166
    goto :goto_0

    .line 167
    :cond_4
    invoke-virtual {v8, v9}, Laegx;->b(Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    :goto_0
    check-cast v9, Labmi;

    .line 171
    .line 172
    iget v8, v9, Labmi;->b:I

    .line 173
    .line 174
    if-ne v8, v5, :cond_9

    .line 175
    .line 176
    if-ne v8, v5, :cond_5

    .line 177
    .line 178
    iget-object v8, v9, Labmi;->c:Ljava/lang/Object;

    .line 179
    .line 180
    check-cast v8, Labik;

    .line 181
    .line 182
    goto :goto_1

    .line 183
    :cond_5
    sget-object v8, Labik;->a:Labik;

    .line 184
    .line 185
    :goto_1
    iget v10, v8, Labik;->b:I

    .line 186
    .line 187
    and-int/2addr v10, v3

    .line 188
    if-eqz v10, :cond_9

    .line 189
    .line 190
    iget v8, v8, Labik;->c:I

    .line 191
    .line 192
    invoke-static {v8}, La;->av(I)I

    .line 193
    .line 194
    .line 195
    move-result v8

    .line 196
    if-nez v8, :cond_6

    .line 197
    .line 198
    move v8, v3

    .line 199
    :cond_6
    add-int/lit8 v8, v8, -0x1

    .line 200
    .line 201
    if-eqz v8, :cond_8

    .line 202
    .line 203
    if-eq v8, v3, :cond_7

    .line 204
    .line 205
    if-ne v8, v6, :cond_9

    .line 206
    .line 207
    invoke-interface {v2}, Lino;->c()V

    .line 208
    .line 209
    .line 210
    goto :goto_2

    .line 211
    :cond_7
    invoke-interface {v2}, Lino;->b()V

    .line 212
    .line 213
    .line 214
    goto :goto_2

    .line 215
    :cond_8
    invoke-interface {v2}, Lino;->k()V

    .line 216
    .line 217
    .line 218
    :cond_9
    :goto_2
    iget v6, v9, Labmi;->b:I

    .line 219
    .line 220
    if-ne v6, v3, :cond_10

    .line 221
    .line 222
    if-ne v6, v3, :cond_a

    .line 223
    .line 224
    iget-object v6, v9, Labmi;->c:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast v6, Labis;

    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_a
    sget-object v6, Labis;->a:Labis;

    .line 230
    .line 231
    :goto_3
    iget v8, v6, Labis;->c:I

    .line 232
    .line 233
    invoke-static {v8}, La;->av(I)I

    .line 234
    .line 235
    .line 236
    move-result v8

    .line 237
    if-eqz v8, :cond_b

    .line 238
    .line 239
    if-ne v8, v3, :cond_10

    .line 240
    .line 241
    :cond_b
    iget v8, v6, Labis;->b:I

    .line 242
    .line 243
    and-int/lit8 v8, v8, 0x8

    .line 244
    .line 245
    if-eqz v8, :cond_10

    .line 246
    .line 247
    iget-object v8, v9, Labmi;->d:Ljava/lang/String;

    .line 248
    .line 249
    new-instance v10, Ljava/lang/StringBuilder;

    .line 250
    .line 251
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 252
    .line 253
    .line 254
    new-instance v12, Ljava/lang/StringBuilder;

    .line 255
    .line 256
    invoke-direct {v12}, Ljava/lang/StringBuilder;-><init>()V

    .line 257
    .line 258
    .line 259
    iget-object v6, v6, Labis;->e:Labio;

    .line 260
    .line 261
    if-nez v6, :cond_c

    .line 262
    .line 263
    sget-object v6, Labio;->a:Labio;

    .line 264
    .line 265
    :cond_c
    iget-object v6, v6, Labio;->b:Laaxu;

    .line 266
    .line 267
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 268
    .line 269
    .line 270
    move-result-object v6

    .line 271
    move v13, v11

    .line 272
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 273
    .line 274
    .line 275
    move-result v14

    .line 276
    if-eqz v14, :cond_f

    .line 277
    .line 278
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v14

    .line 282
    check-cast v14, Labin;

    .line 283
    .line 284
    iget v15, v14, Labin;->b:I

    .line 285
    .line 286
    and-int/2addr v15, v3

    .line 287
    if-eqz v15, :cond_e

    .line 288
    .line 289
    move v15, v4

    .line 290
    move/from16 p0, v5

    .line 291
    .line 292
    if-nez v13, :cond_d

    .line 293
    .line 294
    iget-wide v4, v14, Labin;->d:D

    .line 295
    .line 296
    const-wide v16, 0x3feccccccccccccdL    # 0.9

    .line 297
    .line 298
    .line 299
    .line 300
    .line 301
    cmpl-double v4, v4, v16

    .line 302
    .line 303
    if-ltz v4, :cond_d

    .line 304
    .line 305
    iget-object v4, v14, Labin;->c:Ljava/lang/String;

    .line 306
    .line 307
    invoke-virtual {v12, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 308
    .line 309
    .line 310
    move v13, v11

    .line 311
    goto :goto_5

    .line 312
    :cond_d
    iget-object v4, v14, Labin;->c:Ljava/lang/String;

    .line 313
    .line 314
    invoke-virtual {v10, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 315
    .line 316
    .line 317
    move v13, v3

    .line 318
    goto :goto_5

    .line 319
    :cond_e
    move v15, v4

    .line 320
    move/from16 p0, v5

    .line 321
    .line 322
    :goto_5
    move/from16 v5, p0

    .line 323
    .line 324
    move v4, v15

    .line 325
    goto :goto_4

    .line 326
    :cond_f
    move v15, v4

    .line 327
    move/from16 p0, v5

    .line 328
    .line 329
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v4

    .line 333
    invoke-virtual {v10}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v5

    .line 337
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v4

    .line 341
    sget-object v5, Labib;->a:Labib;

    .line 342
    .line 343
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 344
    .line 345
    .line 346
    move-result-object v5

    .line 347
    invoke-virtual {v5}, Laawz;->O()V

    .line 348
    .line 349
    .line 350
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 351
    .line 352
    check-cast v6, Labib;

    .line 353
    .line 354
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    iget v10, v6, Labib;->b:I

    .line 358
    .line 359
    or-int/2addr v10, v3

    .line 360
    iput v10, v6, Labib;->b:I

    .line 361
    .line 362
    iput-object v4, v6, Labib;->c:Ljava/lang/String;

    .line 363
    .line 364
    invoke-virtual {v5}, Laawz;->O()V

    .line 365
    .line 366
    .line 367
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 368
    .line 369
    check-cast v4, Labib;

    .line 370
    .line 371
    iget v6, v4, Labib;->b:I

    .line 372
    .line 373
    or-int/lit8 v6, v6, 0x2

    .line 374
    .line 375
    iput v6, v4, Labib;->b:I

    .line 376
    .line 377
    iput-boolean v11, v4, Labib;->d:Z

    .line 378
    .line 379
    invoke-virtual {v5}, Laawz;->O()V

    .line 380
    .line 381
    .line 382
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 383
    .line 384
    check-cast v4, Labib;

    .line 385
    .line 386
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    iget v6, v4, Labib;->b:I

    .line 390
    .line 391
    or-int/lit8 v6, v6, 0x8

    .line 392
    .line 393
    iput v6, v4, Labib;->b:I

    .line 394
    .line 395
    iput-object v8, v4, Labib;->f:Ljava/lang/String;

    .line 396
    .line 397
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 398
    .line 399
    .line 400
    move-result-object v4

    .line 401
    check-cast v4, Labib;

    .line 402
    .line 403
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 404
    .line 405
    .line 406
    move-result-object v4

    .line 407
    invoke-interface {v2, v4}, Lino;->f(Lwyx;)V

    .line 408
    .line 409
    .line 410
    goto :goto_6

    .line 411
    :cond_10
    move v15, v4

    .line 412
    move/from16 p0, v5

    .line 413
    .line 414
    :goto_6
    iget v4, v9, Labmi;->b:I

    .line 415
    .line 416
    if-ne v4, v3, :cond_14

    .line 417
    .line 418
    if-ne v4, v3, :cond_11

    .line 419
    .line 420
    iget-object v4, v9, Labmi;->c:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast v4, Labis;

    .line 423
    .line 424
    goto :goto_7

    .line 425
    :cond_11
    sget-object v4, Labis;->a:Labis;

    .line 426
    .line 427
    :goto_7
    iget v5, v4, Labis;->b:I

    .line 428
    .line 429
    and-int/2addr v5, v15

    .line 430
    const-string v6, "processFinalRecognitionResults"

    .line 431
    .line 432
    const-string v8, "com/google/android/apps/inputmethod/libs/news3/recognition/S3ResponseProcessor"

    .line 433
    .line 434
    const-string v10, "S3ResponseProcessor.java"

    .line 435
    .line 436
    if-eqz v5, :cond_13

    .line 437
    .line 438
    sget-object v5, Lioi;->a:Lxhg;

    .line 439
    .line 440
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v5

    .line 444
    check-cast v5, Lxhd;

    .line 445
    .line 446
    const/16 v12, 0x83

    .line 447
    .line 448
    invoke-interface {v5, v8, v6, v12, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 449
    .line 450
    .line 451
    move-result-object v5

    .line 452
    check-cast v5, Lxhd;

    .line 453
    .line 454
    const-string v12, "Received a final result for a segment [news3]"

    .line 455
    .line 456
    invoke-interface {v5, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 457
    .line 458
    .line 459
    iget-object v5, v4, Labis;->d:Labiu;

    .line 460
    .line 461
    if-nez v5, :cond_12

    .line 462
    .line 463
    sget-object v5, Labiu;->a:Labiu;

    .line 464
    .line 465
    :cond_12
    iget-object v5, v5, Labiu;->c:Laaxu;

    .line 466
    .line 467
    iget-object v9, v9, Labmi;->d:Ljava/lang/String;

    .line 468
    .line 469
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 470
    .line 471
    .line 472
    move-result-object v5

    .line 473
    new-instance v12, Lipi;

    .line 474
    .line 475
    invoke-direct {v12, v3}, Lipi;-><init>(I)V

    .line 476
    .line 477
    .line 478
    invoke-interface {v5, v12}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 479
    .line 480
    .line 481
    move-result-object v5

    .line 482
    const-wide/16 v12, 0x1

    .line 483
    .line 484
    invoke-interface {v5, v12, v13}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 485
    .line 486
    .line 487
    move-result-object v5

    .line 488
    new-instance v12, Lioh;

    .line 489
    .line 490
    invoke-direct {v12, v9}, Lioh;-><init>(Ljava/lang/String;)V

    .line 491
    .line 492
    .line 493
    invoke-interface {v5, v12}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 494
    .line 495
    .line 496
    move-result-object v5

    .line 497
    sget-object v9, Lwwd;->a:Lj$/util/stream/Collector;

    .line 498
    .line 499
    invoke-interface {v5, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object v5

    .line 503
    check-cast v5, Lwyx;

    .line 504
    .line 505
    invoke-interface {v2, v5}, Lino;->i(Lwyx;)V

    .line 506
    .line 507
    .line 508
    :cond_13
    iget v4, v4, Labis;->c:I

    .line 509
    .line 510
    invoke-static {v4}, La;->av(I)I

    .line 511
    .line 512
    .line 513
    move-result v4

    .line 514
    if-eqz v4, :cond_14

    .line 515
    .line 516
    move/from16 v5, p0

    .line 517
    .line 518
    if-ne v4, v5, :cond_14

    .line 519
    .line 520
    sget-object v4, Lioi;->a:Lxhg;

    .line 521
    .line 522
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 523
    .line 524
    .line 525
    move-result-object v4

    .line 526
    check-cast v4, Lxhd;

    .line 527
    .line 528
    const/16 v5, 0x89

    .line 529
    .line 530
    invoke-interface {v4, v8, v6, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 531
    .line 532
    .line 533
    move-result-object v4

    .line 534
    check-cast v4, Lxhd;

    .line 535
    .line 536
    const-string v5, "Received the final result for the recognition [news3]"

    .line 537
    .line 538
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 539
    .line 540
    .line 541
    invoke-interface {v2}, Lino;->g()V

    .line 542
    .line 543
    .line 544
    :cond_14
    iget v4, v0, Labjg;->c:I

    .line 545
    .line 546
    invoke-static {v4}, La;->av(I)I

    .line 547
    .line 548
    .line 549
    move-result v4

    .line 550
    if-eqz v4, :cond_15

    .line 551
    .line 552
    if-ne v4, v3, :cond_16

    .line 553
    .line 554
    :cond_15
    sget-object v4, Labjn;->b:Laegx;

    .line 555
    .line 556
    invoke-virtual {v0, v4}, Laaxc;->d(Laegx;)V

    .line 557
    .line 558
    .line 559
    iget-object v5, v0, Laaxc;->w:Laawv;

    .line 560
    .line 561
    iget-object v4, v4, Laegx;->a:Ljava/lang/Object;

    .line 562
    .line 563
    check-cast v4, Laaxd;

    .line 564
    .line 565
    invoke-virtual {v5, v4}, Laawv;->l(Laaxd;)Z

    .line 566
    .line 567
    .line 568
    move-result v4

    .line 569
    if-eqz v4, :cond_16

    .line 570
    .line 571
    invoke-interface {v2}, Lino;->e()V

    .line 572
    .line 573
    .line 574
    :cond_16
    iget-object v2, v7, Lkpp;->a:Ljava/lang/Object;

    .line 575
    .line 576
    sget-object v4, Labjk;->c:Laegx;

    .line 577
    .line 578
    invoke-virtual {v0, v4}, Laaxc;->d(Laegx;)V

    .line 579
    .line 580
    .line 581
    iget-object v5, v0, Laaxc;->w:Laawv;

    .line 582
    .line 583
    iget-object v6, v4, Laegx;->a:Ljava/lang/Object;

    .line 584
    .line 585
    check-cast v6, Laaxd;

    .line 586
    .line 587
    invoke-virtual {v5, v6}, Laawv;->l(Laaxd;)Z

    .line 588
    .line 589
    .line 590
    move-result v5

    .line 591
    if-eqz v5, :cond_19

    .line 592
    .line 593
    invoke-virtual {v0, v4}, Laaxc;->d(Laegx;)V

    .line 594
    .line 595
    .line 596
    iget-object v5, v0, Laaxc;->w:Laawv;

    .line 597
    .line 598
    invoke-virtual {v5, v6}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object v5

    .line 602
    if-nez v5, :cond_17

    .line 603
    .line 604
    iget-object v5, v4, Laegx;->d:Ljava/lang/Object;

    .line 605
    .line 606
    goto :goto_8

    .line 607
    :cond_17
    invoke-virtual {v4, v5}, Laegx;->b(Ljava/lang/Object;)V

    .line 608
    .line 609
    .line 610
    :goto_8
    check-cast v5, Labjk;

    .line 611
    .line 612
    iget-boolean v4, v5, Labjk;->b:Z

    .line 613
    .line 614
    const/4 v6, 0x0

    .line 615
    const-string v7, "voice_donation_counter"

    .line 616
    .line 617
    if-nez v4, :cond_18

    .line 618
    .line 619
    move-object v4, v2

    .line 620
    check-cast v4, Lkur;

    .line 621
    .line 622
    iget-boolean v8, v4, Lkur;->a:Z

    .line 623
    .line 624
    if-eqz v8, :cond_18

    .line 625
    .line 626
    iget-object v8, v4, Lkur;->b:Ljava/lang/Object;

    .line 627
    .line 628
    check-cast v8, Landroid/content/Context;

    .line 629
    .line 630
    invoke-static {v8, v6}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 631
    .line 632
    .line 633
    move-result-object v8

    .line 634
    invoke-virtual {v8, v7, v11}, Lcgm;->b(Ljava/lang/String;I)I

    .line 635
    .line 636
    .line 637
    move-result v9

    .line 638
    add-int/lit8 v9, v9, -0x1

    .line 639
    .line 640
    invoke-virtual {v8, v7, v9}, Lcgm;->g(Ljava/lang/String;I)V

    .line 641
    .line 642
    .line 643
    iput-boolean v11, v4, Lkur;->a:Z

    .line 644
    .line 645
    :cond_18
    iget-boolean v4, v5, Labjk;->b:Z

    .line 646
    .line 647
    if-eqz v4, :cond_19

    .line 648
    .line 649
    check-cast v2, Lkur;

    .line 650
    .line 651
    iget-boolean v4, v2, Lkur;->a:Z

    .line 652
    .line 653
    if-nez v4, :cond_19

    .line 654
    .line 655
    iget-object v4, v2, Lkur;->b:Ljava/lang/Object;

    .line 656
    .line 657
    check-cast v4, Landroid/content/Context;

    .line 658
    .line 659
    invoke-static {v4, v6}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 660
    .line 661
    .line 662
    move-result-object v4

    .line 663
    invoke-virtual {v4, v7, v11}, Lcgm;->b(Ljava/lang/String;I)I

    .line 664
    .line 665
    .line 666
    move-result v5

    .line 667
    add-int/2addr v5, v3

    .line 668
    invoke-virtual {v4, v7, v5}, Lcgm;->g(Ljava/lang/String;I)V

    .line 669
    .line 670
    .line 671
    iput-boolean v3, v2, Lkur;->a:Z

    .line 672
    .line 673
    :cond_19
    sget-object v2, Labmj;->d:Laegx;

    .line 674
    .line 675
    invoke-virtual {v0, v2}, Laaxc;->d(Laegx;)V

    .line 676
    .line 677
    .line 678
    iget-object v4, v0, Laaxc;->w:Laawv;

    .line 679
    .line 680
    iget-object v5, v2, Laegx;->a:Ljava/lang/Object;

    .line 681
    .line 682
    check-cast v5, Laaxd;

    .line 683
    .line 684
    invoke-virtual {v4, v5}, Laawv;->l(Laaxd;)Z

    .line 685
    .line 686
    .line 687
    move-result v4

    .line 688
    if-eqz v4, :cond_1b

    .line 689
    .line 690
    invoke-virtual {v0, v2}, Laaxc;->d(Laegx;)V

    .line 691
    .line 692
    .line 693
    iget-object v0, v0, Laaxc;->w:Laawv;

    .line 694
    .line 695
    invoke-virtual {v0, v5}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    if-nez v0, :cond_1a

    .line 700
    .line 701
    iget-object v0, v2, Laegx;->d:Ljava/lang/Object;

    .line 702
    .line 703
    goto :goto_9

    .line 704
    :cond_1a
    invoke-virtual {v2, v0}, Laegx;->b(Ljava/lang/Object;)V

    .line 705
    .line 706
    .line 707
    :goto_9
    iget-object v1, v1, Linv;->e:Liny;

    .line 708
    .line 709
    check-cast v0, Labmj;

    .line 710
    .line 711
    sget-object v2, Lsnj;->c:Lsnj;

    .line 712
    .line 713
    iget-object v4, v0, Labmj;->b:Ljava/lang/String;

    .line 714
    .line 715
    iget-object v0, v0, Labmj;->c:Ljava/lang/String;

    .line 716
    .line 717
    const/4 v5, 0x2

    .line 718
    new-array v5, v5, [Ljava/lang/Object;

    .line 719
    .line 720
    aput-object v4, v5, v11

    .line 721
    .line 722
    aput-object v0, v5, v3

    .line 723
    .line 724
    iget-object v0, v1, Liny;->f:Lqhw;

    .line 725
    .line 726
    invoke-interface {v0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 727
    .line 728
    .line 729
    :cond_1b
    return-void
.end method
