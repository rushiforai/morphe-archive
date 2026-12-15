.class public final synthetic Litn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Litq;

.field public final synthetic b:Lkza;


# direct methods
.method public synthetic constructor <init>(Litq;Lkza;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Litn;->a:Litq;

    .line 5
    .line 6
    iput-object p2, p0, Litn;->b:Lkza;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Litn;->b:Lkza;

    .line 4
    .line 5
    iget v2, v1, Lkza;->c:I

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    if-ne v2, v3, :cond_0

    .line 9
    .line 10
    iget-object v2, v1, Lkza;->d:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v2, Lkxw;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object v2, Lkxw;->a:Lkxw;

    .line 16
    .line 17
    :goto_0
    iget-object v0, v0, Litn;->a:Litq;

    .line 18
    .line 19
    iget-object v4, v0, Litq;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 20
    .line 21
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    const-string v7, "OrationRequestObserver.java"

    .line 26
    .line 27
    const/16 v8, 0xc

    .line 28
    .line 29
    const-string v9, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 30
    .line 31
    const/4 v10, 0x6

    .line 32
    const/4 v11, 0x0

    .line 33
    if-eqz v5, :cond_1

    .line 34
    .line 35
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    if-eqz v5, :cond_1

    .line 40
    .line 41
    sget-object v12, Litq;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 42
    .line 43
    invoke-virtual {v12}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v12

    .line 47
    check-cast v12, Lkxw;

    .line 48
    .line 49
    iget-object v12, v12, Lkxw;->c:Laaxu;

    .line 50
    .line 51
    invoke-static {v12}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 52
    .line 53
    .line 54
    move-result-object v12

    .line 55
    new-instance v13, Ltgc;

    .line 56
    .line 57
    invoke-direct {v13, v10}, Ltgc;-><init>(I)V

    .line 58
    .line 59
    .line 60
    invoke-interface {v12, v13}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 61
    .line 62
    .line 63
    move-result-object v12

    .line 64
    new-instance v13, Ltcj;

    .line 65
    .line 66
    invoke-direct {v13, v8}, Ltcj;-><init>(I)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v12, v13}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 70
    .line 71
    .line 72
    move-result-object v12

    .line 73
    invoke-static {}, Lj$/util/stream/Collectors;->joining()Lj$/util/stream/Collector;

    .line 74
    .line 75
    .line 76
    move-result-object v13

    .line 77
    invoke-interface {v12, v13}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v12

    .line 81
    check-cast v12, Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 84
    .line 85
    .line 86
    move-result v12

    .line 87
    iget v13, v5, Lpfx;->e:I

    .line 88
    .line 89
    iget v5, v5, Lpfx;->d:I

    .line 90
    .line 91
    sub-int/2addr v13, v5

    .line 92
    if-eq v13, v12, :cond_1

    .line 93
    .line 94
    sget-object v5, Litq;->c:Lxhg;

    .line 95
    .line 96
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    check-cast v5, Lxhd;

    .line 101
    .line 102
    const-string v12, "maybeLogTextDuplicationWithinOration"

    .line 103
    .line 104
    const/16 v13, 0x110

    .line 105
    .line 106
    invoke-interface {v5, v9, v12, v13, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    check-cast v5, Lxhd;

    .line 111
    .line 112
    const-string v12, "Text is duplicated because non-voice interaction did not restart oration. [SDG]"

    .line 113
    .line 114
    invoke-interface {v5, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    iget-object v5, v0, Litq;->f:Lqhw;

    .line 118
    .line 119
    sget-object v12, Lsni;->ak:Lsni;

    .line 120
    .line 121
    sget-object v13, Ladoc;->a:Ladoc;

    .line 122
    .line 123
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 124
    .line 125
    .line 126
    move-result-object v13

    .line 127
    sget-object v14, Ladow;->a:Ladow;

    .line 128
    .line 129
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 130
    .line 131
    .line 132
    move-result-object v14

    .line 133
    invoke-virtual {v14}, Laawz;->O()V

    .line 134
    .line 135
    .line 136
    iget-object v15, v14, Laawz;->b:Laaxe;

    .line 137
    .line 138
    check-cast v15, Ladow;

    .line 139
    .line 140
    const/high16 p0, 0x2000000

    .line 141
    .line 142
    iget v6, v15, Ladow;->b:I

    .line 143
    .line 144
    or-int/lit8 v6, v6, 0x2

    .line 145
    .line 146
    iput v6, v15, Ladow;->b:I

    .line 147
    .line 148
    iput-boolean v3, v15, Ladow;->d:Z

    .line 149
    .line 150
    invoke-virtual {v13}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v6, v13, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v6, Ladoc;

    .line 156
    .line 157
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 158
    .line 159
    .line 160
    move-result-object v14

    .line 161
    check-cast v14, Ladow;

    .line 162
    .line 163
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    iput-object v14, v6, Ladoc;->t:Ladow;

    .line 167
    .line 168
    iget v14, v6, Ladoc;->b:I

    .line 169
    .line 170
    or-int v14, v14, p0

    .line 171
    .line 172
    iput v14, v6, Ladoc;->b:I

    .line 173
    .line 174
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    new-array v13, v3, [Ljava/lang/Object;

    .line 179
    .line 180
    aput-object v6, v13, v11

    .line 181
    .line 182
    invoke-interface {v5, v12, v13}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_1
    const/high16 p0, 0x2000000

    .line 187
    .line 188
    :goto_1
    sget-object v5, Litq;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 189
    .line 190
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v6

    .line 194
    check-cast v6, Lkxw;

    .line 195
    .line 196
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 197
    .line 198
    .line 199
    move-result v12

    .line 200
    if-nez v12, :cond_2

    .line 201
    .line 202
    sget-object v12, Lsnk;->g:Lomh;

    .line 203
    .line 204
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v12

    .line 208
    check-cast v12, Ljava/lang/Boolean;

    .line 209
    .line 210
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 211
    .line 212
    .line 213
    move-result v12

    .line 214
    invoke-static {v6}, Lswf;->f(Lkxw;)Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v6

    .line 218
    invoke-static {v6}, Lslv;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v6

    .line 222
    invoke-static {v2}, Lswf;->f(Lkxw;)Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object v13

    .line 226
    invoke-static {v13}, Lslv;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v13

    .line 230
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 231
    .line 232
    .line 233
    move-result v14

    .line 234
    if-nez v14, :cond_a

    .line 235
    .line 236
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 237
    .line 238
    .line 239
    move-result v14

    .line 240
    if-nez v14, :cond_a

    .line 241
    .line 242
    invoke-virtual {v13, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 243
    .line 244
    .line 245
    move-result v14

    .line 246
    if-nez v14, :cond_3

    .line 247
    .line 248
    invoke-virtual {v6, v13}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 249
    .line 250
    .line 251
    move-result v14

    .line 252
    if-nez v14, :cond_3

    .line 253
    .line 254
    :cond_2
    move v8, v3

    .line 255
    move/from16 v16, v11

    .line 256
    .line 257
    goto/16 :goto_4

    .line 258
    .line 259
    :cond_3
    invoke-virtual {v6, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    move-result v14

    .line 263
    if-eqz v14, :cond_4

    .line 264
    .line 265
    sget-object v14, Ladov;->b:Ladov;

    .line 266
    .line 267
    goto :goto_2

    .line 268
    :cond_4
    invoke-virtual {v6, v13}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 269
    .line 270
    .line 271
    move-result v14

    .line 272
    if-eqz v14, :cond_5

    .line 273
    .line 274
    sget-object v14, Ladov;->e:Ladov;

    .line 275
    .line 276
    goto :goto_2

    .line 277
    :cond_5
    invoke-virtual {v6, v13}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 278
    .line 279
    .line 280
    move-result v14

    .line 281
    if-eqz v14, :cond_6

    .line 282
    .line 283
    sget-object v14, Ladov;->f:Ladov;

    .line 284
    .line 285
    goto :goto_2

    .line 286
    :cond_6
    invoke-virtual {v13, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 287
    .line 288
    .line 289
    move-result v14

    .line 290
    if-eqz v14, :cond_7

    .line 291
    .line 292
    sget-object v14, Ladov;->c:Ladov;

    .line 293
    .line 294
    goto :goto_2

    .line 295
    :cond_7
    invoke-virtual {v13, v6}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 296
    .line 297
    .line 298
    move-result v14

    .line 299
    if-eqz v14, :cond_8

    .line 300
    .line 301
    sget-object v14, Ladov;->d:Ladov;

    .line 302
    .line 303
    goto :goto_2

    .line 304
    :cond_8
    sget-object v14, Ladov;->a:Ladov;

    .line 305
    .line 306
    :goto_2
    iget-object v15, v0, Litq;->f:Lqhw;

    .line 307
    .line 308
    move/from16 v16, v11

    .line 309
    .line 310
    sget-object v11, Lsni;->ak:Lsni;

    .line 311
    .line 312
    sget-object v17, Ladoc;->a:Ladoc;

    .line 313
    .line 314
    invoke-virtual/range {v17 .. v17}, Laaxe;->n()Laawz;

    .line 315
    .line 316
    .line 317
    move-result-object v10

    .line 318
    sget-object v17, Ladow;->a:Ladow;

    .line 319
    .line 320
    invoke-virtual/range {v17 .. v17}, Laaxe;->n()Laawz;

    .line 321
    .line 322
    .line 323
    move-result-object v8

    .line 324
    invoke-virtual {v8}, Laawz;->O()V

    .line 325
    .line 326
    .line 327
    move/from16 v17, v3

    .line 328
    .line 329
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 330
    .line 331
    check-cast v3, Ladow;

    .line 332
    .line 333
    move-object/from16 v20, v8

    .line 334
    .line 335
    iget v8, v14, Ladov;->g:I

    .line 336
    .line 337
    iput v8, v3, Ladow;->c:I

    .line 338
    .line 339
    iget v8, v3, Ladow;->b:I

    .line 340
    .line 341
    or-int/lit8 v8, v8, 0x1

    .line 342
    .line 343
    iput v8, v3, Ladow;->b:I

    .line 344
    .line 345
    invoke-virtual {v10}, Laawz;->O()V

    .line 346
    .line 347
    .line 348
    iget-object v3, v10, Laawz;->b:Laaxe;

    .line 349
    .line 350
    check-cast v3, Ladoc;

    .line 351
    .line 352
    invoke-virtual/range {v20 .. v20}, Laawz;->J()Laaxe;

    .line 353
    .line 354
    .line 355
    move-result-object v8

    .line 356
    check-cast v8, Ladow;

    .line 357
    .line 358
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    iput-object v8, v3, Ladoc;->t:Ladow;

    .line 362
    .line 363
    iget v8, v3, Ladoc;->b:I

    .line 364
    .line 365
    or-int v8, v8, p0

    .line 366
    .line 367
    iput v8, v3, Ladoc;->b:I

    .line 368
    .line 369
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 370
    .line 371
    .line 372
    move-result-object v3

    .line 373
    move/from16 v8, v17

    .line 374
    .line 375
    new-array v10, v8, [Ljava/lang/Object;

    .line 376
    .line 377
    aput-object v3, v10, v16

    .line 378
    .line 379
    invoke-interface {v15, v11, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 380
    .line 381
    .line 382
    const-string v3, "maybeLogTextDuplicationAcrossOrations"

    .line 383
    .line 384
    if-eqz v12, :cond_9

    .line 385
    .line 386
    sget-object v8, Litq;->c:Lxhg;

    .line 387
    .line 388
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object v8

    .line 392
    check-cast v8, Lxhd;

    .line 393
    .line 394
    const/16 v10, 0x133

    .line 395
    .line 396
    invoke-interface {v8, v9, v3, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 397
    .line 398
    .line 399
    move-result-object v3

    .line 400
    check-cast v3, Lxhd;

    .line 401
    .line 402
    const-string v7, "Text is potentially duplicated. previous=%s, current=%s, textDuplicationType=%s [SDG]"

    .line 403
    .line 404
    invoke-interface {v3, v7, v6, v13, v14}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 405
    .line 406
    .line 407
    goto :goto_3

    .line 408
    :cond_9
    sget-object v6, Litq;->c:Lxhg;

    .line 409
    .line 410
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 411
    .line 412
    .line 413
    move-result-object v6

    .line 414
    check-cast v6, Lxhd;

    .line 415
    .line 416
    const/16 v8, 0x137

    .line 417
    .line 418
    invoke-interface {v6, v9, v3, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 419
    .line 420
    .line 421
    move-result-object v3

    .line 422
    check-cast v3, Lxhd;

    .line 423
    .line 424
    const-string v6, "Text is potentially duplicated. textDuplicationType=%s [SDG]"

    .line 425
    .line 426
    invoke-interface {v3, v6, v14}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 427
    .line 428
    .line 429
    :goto_3
    const/4 v8, 0x1

    .line 430
    goto :goto_4

    .line 431
    :cond_a
    move/from16 v16, v11

    .line 432
    .line 433
    move v8, v3

    .line 434
    :goto_4
    invoke-virtual {v4, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 435
    .line 436
    .line 437
    iget-object v3, v0, Litq;->l:Liqf;

    .line 438
    .line 439
    invoke-virtual {v3}, Liqf;->a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 440
    .line 441
    .line 442
    move-result-object v4

    .line 443
    if-eqz v4, :cond_b

    .line 444
    .line 445
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->p()Z

    .line 446
    .line 447
    .line 448
    move-result v4

    .line 449
    if-nez v4, :cond_c

    .line 450
    .line 451
    :cond_b
    invoke-virtual {v5, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 452
    .line 453
    .line 454
    :cond_c
    iget-object v4, v3, Liqf;->d:Liqo;

    .line 455
    .line 456
    iget-object v5, v4, Liqo;->l:Lipm;

    .line 457
    .line 458
    iget-boolean v5, v5, Lipm;->d:Z

    .line 459
    .line 460
    const-string v6, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 461
    .line 462
    const-string v7, "updateDictatedText"

    .line 463
    .line 464
    const-string v8, "NgaExtension.java"

    .line 465
    .line 466
    if-nez v5, :cond_d

    .line 467
    .line 468
    sget-object v2, Liqf;->a:Lxhg;

    .line 469
    .line 470
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v2

    .line 474
    check-cast v2, Lxhd;

    .line 475
    .line 476
    const/16 v3, 0x3f4

    .line 477
    .line 478
    invoke-interface {v2, v6, v7, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 479
    .line 480
    .line 481
    move-result-object v2

    .line 482
    check-cast v2, Lxhd;

    .line 483
    .line 484
    iget-object v3, v4, Liqo;->l:Lipm;

    .line 485
    .line 486
    const-string v4, "cannot update dictated text in state %s [SDG]"

    .line 487
    .line 488
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 489
    .line 490
    .line 491
    move-object/from16 v26, v1

    .line 492
    .line 493
    move-object v1, v0

    .line 494
    move-object/from16 v0, v26

    .line 495
    .line 496
    goto/16 :goto_14

    .line 497
    .line 498
    :cond_d
    sget-object v4, Labna;->e:Labna;

    .line 499
    .line 500
    iget-object v5, v3, Liqf;->o:Ljava/lang/String;

    .line 501
    .line 502
    invoke-virtual {v3, v4, v5}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 503
    .line 504
    .line 505
    invoke-virtual {v3}, Liqf;->a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 506
    .line 507
    .line 508
    move-result-object v4

    .line 509
    if-eqz v4, :cond_25

    .line 510
    .line 511
    iget-object v5, v3, Liqf;->y:Ltlm;

    .line 512
    .line 513
    iget-object v6, v3, Liqf;->f:Landroid/content/Context;

    .line 514
    .line 515
    iget-object v8, v3, Liqf;->m:Landroid/view/inputmethod/EditorInfo;

    .line 516
    .line 517
    invoke-virtual {v5, v6, v8}, Ltlm;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)V

    .line 518
    .line 519
    .line 520
    iget-object v5, v2, Lkxw;->d:Laaxu;

    .line 521
    .line 522
    invoke-interface {v5}, Laaxu;->size()I

    .line 523
    .line 524
    .line 525
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->p()Z

    .line 526
    .line 527
    .line 528
    move-result v5

    .line 529
    const-string v6, "SmartEdit: Received update to dictated text during ongoing intent. Ignoring updates to dictated text. [SDG]"

    .line 530
    .line 531
    const-string v8, "NgaInputManager.java"

    .line 532
    .line 533
    const-string v9, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager"

    .line 534
    .line 535
    if-eqz v5, :cond_e

    .line 536
    .line 537
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a:Lxhg;

    .line 538
    .line 539
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 540
    .line 541
    .line 542
    move-result-object v2

    .line 543
    check-cast v2, Lxhd;

    .line 544
    .line 545
    const/16 v4, 0x164

    .line 546
    .line 547
    invoke-interface {v2, v9, v7, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 548
    .line 549
    .line 550
    move-result-object v2

    .line 551
    check-cast v2, Lxhd;

    .line 552
    .line 553
    invoke-interface {v2, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 554
    .line 555
    .line 556
    move-object/from16 v21, v0

    .line 557
    .line 558
    move-object/from16 v22, v1

    .line 559
    .line 560
    move-object v0, v3

    .line 561
    goto/16 :goto_12

    .line 562
    .line 563
    :cond_e
    const/4 v5, 0x1

    .line 564
    iput-boolean v5, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->o:Z

    .line 565
    .line 566
    new-instance v7, Liqs;

    .line 567
    .line 568
    const/16 v10, 0xc

    .line 569
    .line 570
    invoke-direct {v7, v10}, Liqs;-><init>(I)V

    .line 571
    .line 572
    .line 573
    invoke-static {v7}, Lipw;->c(Ljava/util/function/Function;)V

    .line 574
    .line 575
    .line 576
    invoke-static {}, Lipw;->a()Lipu;

    .line 577
    .line 578
    .line 579
    move-result-object v7

    .line 580
    iget-boolean v10, v7, Lipu;->i:Z

    .line 581
    .line 582
    if-eqz v10, :cond_f

    .line 583
    .line 584
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 585
    .line 586
    .line 587
    move-result-object v10

    .line 588
    iput-object v10, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->r:Lj$/time/Instant;

    .line 589
    .line 590
    iget-object v10, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->genAiVoiceEditManager:Liqr;

    .line 591
    .line 592
    if-eqz v10, :cond_f

    .line 593
    .line 594
    invoke-interface {v10, v5}, Liqr;->f(Z)V

    .line 595
    .line 596
    .line 597
    :cond_f
    iget-object v5, v2, Lkxw;->c:Laaxu;

    .line 598
    .line 599
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 600
    .line 601
    .line 602
    move-result-object v5

    .line 603
    new-instance v10, Lidn;

    .line 604
    .line 605
    const/16 v11, 0xd

    .line 606
    .line 607
    invoke-direct {v10, v11}, Lidn;-><init>(I)V

    .line 608
    .line 609
    .line 610
    invoke-interface {v5, v10}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 611
    .line 612
    .line 613
    move-result v5

    .line 614
    iget-boolean v7, v7, Lipu;->d:Z

    .line 615
    .line 616
    const/4 v10, 0x0

    .line 617
    if-eqz v7, :cond_10

    .line 618
    .line 619
    if-eqz v5, :cond_10

    .line 620
    .line 621
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->d:Lsmi;

    .line 622
    .line 623
    invoke-static {}, Lojj;->b()Lojj;

    .line 624
    .line 625
    .line 626
    move-result-object v7

    .line 627
    new-instance v11, Lqey;

    .line 628
    .line 629
    const/16 v12, -0x27b7

    .line 630
    .line 631
    const v13, 0x7fffffff

    .line 632
    .line 633
    .line 634
    invoke-direct {v11, v12, v10, v10, v13}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 635
    .line 636
    .line 637
    invoke-virtual {v7, v11}, Lojj;->o(Lqey;)V

    .line 638
    .line 639
    .line 640
    invoke-interface {v5, v7}, Lsmi;->f(Lojj;)V

    .line 641
    .line 642
    .line 643
    :cond_10
    sget-object v5, Lipk;->a:Lipk;

    .line 644
    .line 645
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 646
    .line 647
    .line 648
    move-result-wide v11

    .line 649
    iget-wide v13, v5, Lipk;->e:J

    .line 650
    .line 651
    const-wide/16 v19, 0x0

    .line 652
    .line 653
    cmp-long v7, v13, v19

    .line 654
    .line 655
    if-gtz v7, :cond_15

    .line 656
    .line 657
    iput-wide v11, v5, Lipk;->e:J

    .line 658
    .line 659
    iget-wide v13, v5, Lipk;->b:J

    .line 660
    .line 661
    cmp-long v7, v13, v19

    .line 662
    .line 663
    if-lez v7, :cond_12

    .line 664
    .line 665
    iget-wide v13, v5, Lipk;->b:J

    .line 666
    .line 667
    sub-long v13, v11, v13

    .line 668
    .line 669
    iget-object v7, v5, Lipk;->g:Lxwq;

    .line 670
    .line 671
    invoke-virtual {v7}, Lxwq;->ordinal()I

    .line 672
    .line 673
    .line 674
    move-result v7

    .line 675
    const/4 v15, 0x6

    .line 676
    if-eq v7, v15, :cond_11

    .line 677
    .line 678
    packed-switch v7, :pswitch_data_0

    .line 679
    .line 680
    .line 681
    move-object v7, v10

    .line 682
    goto :goto_5

    .line 683
    :pswitch_0
    sget-object v7, Lipp;->f:Lipp;

    .line 684
    .line 685
    goto :goto_5

    .line 686
    :pswitch_1
    sget-object v7, Lipp;->e:Lipp;

    .line 687
    .line 688
    goto :goto_5

    .line 689
    :pswitch_2
    sget-object v7, Lipp;->d:Lipp;

    .line 690
    .line 691
    goto :goto_5

    .line 692
    :cond_11
    sget-object v7, Lipp;->c:Lipp;

    .line 693
    .line 694
    :goto_5
    if-eqz v7, :cond_12

    .line 695
    .line 696
    iget-object v15, v5, Lipk;->f:Lqhw;

    .line 697
    .line 698
    invoke-interface {v15, v7, v13, v14}, Lqhw;->p(Lqif;J)V

    .line 699
    .line 700
    .line 701
    :cond_12
    iget-wide v13, v5, Lipk;->d:J

    .line 702
    .line 703
    cmp-long v7, v13, v19

    .line 704
    .line 705
    if-lez v7, :cond_15

    .line 706
    .line 707
    iget-wide v13, v5, Lipk;->d:J

    .line 708
    .line 709
    sub-long/2addr v11, v13

    .line 710
    iget-object v7, v5, Lipk;->g:Lxwq;

    .line 711
    .line 712
    invoke-virtual {v7}, Lxwq;->ordinal()I

    .line 713
    .line 714
    .line 715
    move-result v7

    .line 716
    const/4 v15, 0x6

    .line 717
    if-eq v7, v15, :cond_13

    .line 718
    .line 719
    const/16 v13, 0x9

    .line 720
    .line 721
    if-ne v7, v13, :cond_14

    .line 722
    .line 723
    sget-object v10, Lipp;->h:Lipp;

    .line 724
    .line 725
    goto :goto_6

    .line 726
    :cond_13
    sget-object v10, Lipp;->g:Lipp;

    .line 727
    .line 728
    :cond_14
    :goto_6
    if-eqz v10, :cond_15

    .line 729
    .line 730
    iget-object v5, v5, Lipk;->f:Lqhw;

    .line 731
    .line 732
    invoke-interface {v5, v10, v11, v12}, Lqhw;->p(Lqif;J)V

    .line 733
    .line 734
    .line 735
    :cond_15
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->f:Lhac;

    .line 736
    .line 737
    sget-object v7, Lits;->a:Ljava/util/regex/Pattern;

    .line 738
    .line 739
    if-nez v5, :cond_16

    .line 740
    .line 741
    sget-object v5, Labhx;->a:Labhx;

    .line 742
    .line 743
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 744
    .line 745
    .line 746
    move-result-object v5

    .line 747
    iget-object v7, v2, Lkxw;->c:Laaxu;

    .line 748
    .line 749
    invoke-virtual {v5, v7}, Laawz;->cK(Ljava/lang/Iterable;)V

    .line 750
    .line 751
    .line 752
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 753
    .line 754
    .line 755
    move-result-object v5

    .line 756
    check-cast v5, Labhx;

    .line 757
    .line 758
    move-object/from16 v21, v0

    .line 759
    .line 760
    move-object/from16 v22, v1

    .line 761
    .line 762
    move-object/from16 v24, v3

    .line 763
    .line 764
    goto/16 :goto_d

    .line 765
    .line 766
    :cond_16
    sget-object v7, Labhx;->a:Labhx;

    .line 767
    .line 768
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 769
    .line 770
    .line 771
    move-result-object v7

    .line 772
    iget-object v10, v2, Lkxw;->c:Laaxu;

    .line 773
    .line 774
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 775
    .line 776
    .line 777
    move-result-object v10

    .line 778
    :goto_7
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 779
    .line 780
    .line 781
    move-result v11

    .line 782
    if-eqz v11, :cond_1c

    .line 783
    .line 784
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 785
    .line 786
    .line 787
    move-result-object v11

    .line 788
    check-cast v11, Labib;

    .line 789
    .line 790
    sget-object v12, Labib;->a:Labib;

    .line 791
    .line 792
    invoke-virtual {v12, v11}, Laaxe;->o(Laaxe;)Laawz;

    .line 793
    .line 794
    .line 795
    move-result-object v12

    .line 796
    iget-object v13, v11, Labib;->c:Ljava/lang/String;

    .line 797
    .line 798
    invoke-virtual {v13}, Ljava/lang/String;->length()I

    .line 799
    .line 800
    .line 801
    move-result v14

    .line 802
    move/from16 v15, v16

    .line 803
    .line 804
    invoke-virtual {v13, v15, v14}, Ljava/lang/String;->codePointCount(II)I

    .line 805
    .line 806
    .line 807
    move-result v14

    .line 808
    const/16 v17, 0x1

    .line 809
    .line 810
    add-int/lit8 v14, v14, 0x1

    .line 811
    .line 812
    new-array v15, v14, [I

    .line 813
    .line 814
    move-object/from16 p0, v10

    .line 815
    .line 816
    new-instance v10, Ljava/lang/StringBuffer;

    .line 817
    .line 818
    invoke-direct {v10}, Ljava/lang/StringBuffer;-><init>()V

    .line 819
    .line 820
    .line 821
    move-object/from16 v18, v15

    .line 822
    .line 823
    sget-object v15, Lits;->a:Ljava/util/regex/Pattern;

    .line 824
    .line 825
    invoke-virtual {v15, v13}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 826
    .line 827
    .line 828
    move-result-object v15

    .line 829
    const/16 v19, 0x0

    .line 830
    .line 831
    const/16 v20, 0x0

    .line 832
    .line 833
    :goto_8
    invoke-virtual {v15}, Ljava/util/regex/Matcher;->find()Z

    .line 834
    .line 835
    .line 836
    move-result v21

    .line 837
    if-eqz v21, :cond_19

    .line 838
    .line 839
    move-object/from16 v21, v0

    .line 840
    .line 841
    invoke-virtual {v15}, Ljava/util/regex/Matcher;->group()Ljava/lang/String;

    .line 842
    .line 843
    .line 844
    move-result-object v0

    .line 845
    move-object/from16 v22, v1

    .line 846
    .line 847
    invoke-virtual {v5, v0}, Lhac;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 848
    .line 849
    .line 850
    move-result-object v1

    .line 851
    if-eqz v1, :cond_18

    .line 852
    .line 853
    invoke-virtual {v15, v10, v1}, Ljava/util/regex/Matcher;->appendReplacement(Ljava/lang/StringBuffer;Ljava/lang/String;)Ljava/util/regex/Matcher;

    .line 854
    .line 855
    .line 856
    move-object/from16 v23, v5

    .line 857
    .line 858
    invoke-virtual {v15}, Ljava/util/regex/Matcher;->end()I

    .line 859
    .line 860
    .line 861
    move-result v5

    .line 862
    move-object/from16 v24, v3

    .line 863
    .line 864
    const/4 v3, 0x0

    .line 865
    invoke-virtual {v13, v3, v5}, Ljava/lang/String;->codePointCount(II)I

    .line 866
    .line 867
    .line 868
    move-result v5

    .line 869
    move/from16 v3, v19

    .line 870
    .line 871
    :goto_9
    if-ge v3, v5, :cond_17

    .line 872
    .line 873
    aput v20, v18, v3

    .line 874
    .line 875
    add-int/lit8 v3, v3, 0x1

    .line 876
    .line 877
    goto :goto_9

    .line 878
    :cond_17
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 879
    .line 880
    .line 881
    move-result v3

    .line 882
    move/from16 v25, v5

    .line 883
    .line 884
    const/4 v5, 0x0

    .line 885
    invoke-virtual {v1, v5, v3}, Ljava/lang/String;->codePointCount(II)I

    .line 886
    .line 887
    .line 888
    move-result v1

    .line 889
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 890
    .line 891
    .line 892
    move-result v3

    .line 893
    invoke-virtual {v0, v5, v3}, Ljava/lang/String;->codePointCount(II)I

    .line 894
    .line 895
    .line 896
    move-result v0

    .line 897
    sub-int/2addr v1, v0

    .line 898
    add-int v20, v20, v1

    .line 899
    .line 900
    move/from16 v19, v25

    .line 901
    .line 902
    goto :goto_a

    .line 903
    :cond_18
    move-object/from16 v24, v3

    .line 904
    .line 905
    move-object/from16 v23, v5

    .line 906
    .line 907
    :goto_a
    move-object/from16 v0, v21

    .line 908
    .line 909
    move-object/from16 v1, v22

    .line 910
    .line 911
    move-object/from16 v5, v23

    .line 912
    .line 913
    move-object/from16 v3, v24

    .line 914
    .line 915
    goto :goto_8

    .line 916
    :cond_19
    move-object/from16 v21, v0

    .line 917
    .line 918
    move-object/from16 v22, v1

    .line 919
    .line 920
    move-object/from16 v24, v3

    .line 921
    .line 922
    move-object/from16 v23, v5

    .line 923
    .line 924
    const/4 v5, 0x0

    .line 925
    invoke-virtual {v15, v10}, Ljava/util/regex/Matcher;->appendTail(Ljava/lang/StringBuffer;)Ljava/lang/StringBuffer;

    .line 926
    .line 927
    .line 928
    move/from16 v0, v19

    .line 929
    .line 930
    :goto_b
    if-ge v0, v14, :cond_1a

    .line 931
    .line 932
    aput v20, v18, v0

    .line 933
    .line 934
    add-int/lit8 v0, v0, 0x1

    .line 935
    .line 936
    goto :goto_b

    .line 937
    :cond_1a
    invoke-virtual {v10}, Ljava/lang/StringBuffer;->toString()Ljava/lang/String;

    .line 938
    .line 939
    .line 940
    move-result-object v0

    .line 941
    invoke-virtual {v12}, Laawz;->O()V

    .line 942
    .line 943
    .line 944
    iget-object v1, v12, Laawz;->b:Laaxe;

    .line 945
    .line 946
    check-cast v1, Labib;

    .line 947
    .line 948
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 949
    .line 950
    .line 951
    iget v3, v1, Labib;->b:I

    .line 952
    .line 953
    const/16 v17, 0x1

    .line 954
    .line 955
    or-int/lit8 v3, v3, 0x1

    .line 956
    .line 957
    iput v3, v1, Labib;->b:I

    .line 958
    .line 959
    iput-object v0, v1, Labib;->c:Ljava/lang/String;

    .line 960
    .line 961
    if-lez v19, :cond_1b

    .line 962
    .line 963
    invoke-virtual {v12}, Laawz;->O()V

    .line 964
    .line 965
    .line 966
    iget-object v0, v12, Laawz;->b:Laaxe;

    .line 967
    .line 968
    check-cast v0, Labib;

    .line 969
    .line 970
    sget-object v1, Laayr;->a:Laayr;

    .line 971
    .line 972
    iput-object v1, v0, Labib;->h:Laaxu;

    .line 973
    .line 974
    iget-object v0, v11, Labib;->h:Laaxu;

    .line 975
    .line 976
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 977
    .line 978
    .line 979
    move-result-object v0

    .line 980
    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 981
    .line 982
    .line 983
    move-result v1

    .line 984
    if-eqz v1, :cond_1b

    .line 985
    .line 986
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 987
    .line 988
    .line 989
    move-result-object v1

    .line 990
    check-cast v1, Labhz;

    .line 991
    .line 992
    sget-object v3, Labhz;->a:Labhz;

    .line 993
    .line 994
    invoke-virtual {v3, v1}, Laaxe;->o(Laaxe;)Laawz;

    .line 995
    .line 996
    .line 997
    move-result-object v3

    .line 998
    iget v10, v1, Labhz;->c:I

    .line 999
    .line 1000
    aget v11, v18, v10

    .line 1001
    .line 1002
    add-int/2addr v10, v11

    .line 1003
    invoke-virtual {v3}, Laawz;->O()V

    .line 1004
    .line 1005
    .line 1006
    iget-object v11, v3, Laawz;->b:Laaxe;

    .line 1007
    .line 1008
    check-cast v11, Labhz;

    .line 1009
    .line 1010
    iget v13, v11, Labhz;->b:I

    .line 1011
    .line 1012
    const/16 v17, 0x1

    .line 1013
    .line 1014
    or-int/lit8 v13, v13, 0x1

    .line 1015
    .line 1016
    iput v13, v11, Labhz;->b:I

    .line 1017
    .line 1018
    iput v10, v11, Labhz;->c:I

    .line 1019
    .line 1020
    iget v1, v1, Labhz;->d:I

    .line 1021
    .line 1022
    aget v10, v18, v1

    .line 1023
    .line 1024
    add-int/2addr v1, v10

    .line 1025
    invoke-virtual {v3}, Laawz;->O()V

    .line 1026
    .line 1027
    .line 1028
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 1029
    .line 1030
    check-cast v10, Labhz;

    .line 1031
    .line 1032
    iget v11, v10, Labhz;->b:I

    .line 1033
    .line 1034
    or-int/lit8 v11, v11, 0x2

    .line 1035
    .line 1036
    iput v11, v10, Labhz;->b:I

    .line 1037
    .line 1038
    iput v1, v10, Labhz;->d:I

    .line 1039
    .line 1040
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v1

    .line 1044
    check-cast v1, Labhz;

    .line 1045
    .line 1046
    invoke-virtual {v12, v1}, Laawz;->cN(Labhz;)V

    .line 1047
    .line 1048
    .line 1049
    goto :goto_c

    .line 1050
    :cond_1b
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 1051
    .line 1052
    .line 1053
    move-result-object v0

    .line 1054
    check-cast v0, Labib;

    .line 1055
    .line 1056
    invoke-virtual {v7, v0}, Laawz;->cL(Labib;)V

    .line 1057
    .line 1058
    .line 1059
    move-object/from16 v10, p0

    .line 1060
    .line 1061
    move/from16 v16, v5

    .line 1062
    .line 1063
    move-object/from16 v0, v21

    .line 1064
    .line 1065
    move-object/from16 v1, v22

    .line 1066
    .line 1067
    move-object/from16 v5, v23

    .line 1068
    .line 1069
    move-object/from16 v3, v24

    .line 1070
    .line 1071
    goto/16 :goto_7

    .line 1072
    .line 1073
    :cond_1c
    move-object/from16 v21, v0

    .line 1074
    .line 1075
    move-object/from16 v22, v1

    .line 1076
    .line 1077
    move-object/from16 v24, v3

    .line 1078
    .line 1079
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1080
    .line 1081
    .line 1082
    move-result-object v0

    .line 1083
    move-object v5, v0

    .line 1084
    check-cast v5, Labhx;

    .line 1085
    .line 1086
    :goto_d
    iget-object v0, v2, Lkxw;->e:Ljava/lang/String;

    .line 1087
    .line 1088
    new-instance v1, Ljava/lang/StringBuilder;

    .line 1089
    .line 1090
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 1091
    .line 1092
    .line 1093
    iget-object v3, v5, Labhx;->b:Laaxu;

    .line 1094
    .line 1095
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v3

    .line 1099
    :goto_e
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1100
    .line 1101
    .line 1102
    move-result v7

    .line 1103
    if-eqz v7, :cond_1e

    .line 1104
    .line 1105
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v7

    .line 1109
    check-cast v7, Labib;

    .line 1110
    .line 1111
    iget-boolean v10, v7, Labib;->d:Z

    .line 1112
    .line 1113
    if-eqz v10, :cond_1d

    .line 1114
    .line 1115
    iget-object v7, v7, Labib;->c:Ljava/lang/String;

    .line 1116
    .line 1117
    invoke-virtual {v4, v7}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->b(Ljava/lang/String;)V

    .line 1118
    .line 1119
    .line 1120
    goto :goto_f

    .line 1121
    :cond_1d
    iget-object v7, v7, Labib;->c:Ljava/lang/String;

    .line 1122
    .line 1123
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1124
    .line 1125
    .line 1126
    :goto_f
    goto :goto_e

    .line 1127
    :cond_1e
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->j()V

    .line 1128
    .line 1129
    .line 1130
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v1

    .line 1134
    iput-object v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->q:Ljava/lang/String;

    .line 1135
    .line 1136
    iget-object v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->l:Lkrd;

    .line 1137
    .line 1138
    if-eqz v1, :cond_1f

    .line 1139
    .line 1140
    invoke-virtual {v1}, Lkrd;->j()V

    .line 1141
    .line 1142
    .line 1143
    :cond_1f
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a()Litu;

    .line 1144
    .line 1145
    .line 1146
    move-result-object v1

    .line 1147
    iget-boolean v1, v1, Litu;->e:Z

    .line 1148
    .line 1149
    new-instance v3, Lsmg;

    .line 1150
    .line 1151
    const/4 v7, 0x1

    .line 1152
    invoke-direct {v3, v7, v1}, Lsmg;-><init>(ZZ)V

    .line 1153
    .line 1154
    .line 1155
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a:Lxhg;

    .line 1156
    .line 1157
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1158
    .line 1159
    .line 1160
    move-result-object v1

    .line 1161
    check-cast v1, Lxhd;

    .line 1162
    .line 1163
    const/16 v7, 0x12c

    .line 1164
    .line 1165
    sget-object v10, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1166
    .line 1167
    invoke-interface {v1, v7, v10}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 1168
    .line 1169
    .line 1170
    move-result-object v1

    .line 1171
    check-cast v1, Lxhd;

    .line 1172
    .line 1173
    const-string v7, "updateDictatedTextThroughDecoder"

    .line 1174
    .line 1175
    const/16 v10, 0x1ab

    .line 1176
    .line 1177
    invoke-interface {v1, v9, v7, v10, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1178
    .line 1179
    .line 1180
    move-result-object v1

    .line 1181
    check-cast v1, Lxhd;

    .line 1182
    .line 1183
    const-string v7, "sending text to input field [SDG]"

    .line 1184
    .line 1185
    invoke-interface {v1, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 1186
    .line 1187
    .line 1188
    iget-object v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->e:Lsmh;

    .line 1189
    .line 1190
    invoke-interface {v1, v5, v3, v0}, Lsmh;->j(Labhx;Lsmg;Ljava/lang/String;)V

    .line 1191
    .line 1192
    .line 1193
    iget-object v0, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->c:Landroid/content/Context;

    .line 1194
    .line 1195
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 1196
    .line 1197
    .line 1198
    move-result-object v1

    .line 1199
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v0

    .line 1203
    sget-object v3, Lmsa;->c:Lmsa;

    .line 1204
    .line 1205
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1206
    .line 1207
    .line 1208
    move-result-object v5

    .line 1209
    invoke-virtual {v5}, Lj$/time/Instant;->toEpochMilli()J

    .line 1210
    .line 1211
    .line 1212
    move-result-wide v7

    .line 1213
    if-ne v1, v3, :cond_20

    .line 1214
    .line 1215
    const v1, 0x7f140a19

    .line 1216
    .line 1217
    .line 1218
    goto :goto_10

    .line 1219
    :cond_20
    const v1, 0x7f140a18

    .line 1220
    .line 1221
    .line 1222
    :goto_10
    invoke-virtual {v0, v1, v7, v8}, Lcgm;->s(IJ)V

    .line 1223
    .line 1224
    .line 1225
    sget-object v1, Lipj;->t:Lomh;

    .line 1226
    .line 1227
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 1228
    .line 1229
    .line 1230
    move-result-object v1

    .line 1231
    check-cast v1, Ljava/lang/Boolean;

    .line 1232
    .line 1233
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1234
    .line 1235
    .line 1236
    move-result v1

    .line 1237
    if-eqz v1, :cond_21

    .line 1238
    .line 1239
    iget-object v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->k:Lwsj;

    .line 1240
    .line 1241
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 1242
    .line 1243
    .line 1244
    move-result-object v1

    .line 1245
    check-cast v1, Lipm;

    .line 1246
    .line 1247
    iget-object v1, v1, Lipm;->j:Lkyd;

    .line 1248
    .line 1249
    invoke-static {v1}, Lvki;->bf(Lkyd;)Z

    .line 1250
    .line 1251
    .line 1252
    move-result v1

    .line 1253
    if-eqz v1, :cond_21

    .line 1254
    .line 1255
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1256
    .line 1257
    .line 1258
    move-result-object v1

    .line 1259
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 1260
    .line 1261
    .line 1262
    move-result-wide v7

    .line 1263
    const-string v1, "last_nga_voice_dictate_time"

    .line 1264
    .line 1265
    invoke-virtual {v0, v1, v7, v8}, Lcgm;->h(Ljava/lang/String;J)V

    .line 1266
    .line 1267
    .line 1268
    :cond_21
    iget-object v0, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->j:Lj$/util/Optional;

    .line 1269
    .line 1270
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 1271
    .line 1272
    .line 1273
    move-result v1

    .line 1274
    if-eqz v1, :cond_24

    .line 1275
    .line 1276
    invoke-static {}, Lhes;->d()Z

    .line 1277
    .line 1278
    .line 1279
    move-result v1

    .line 1280
    if-eqz v1, :cond_24

    .line 1281
    .line 1282
    invoke-static {}, Lojy;->a()Ljava/lang/Class;

    .line 1283
    .line 1284
    .line 1285
    move-result-object v1

    .line 1286
    if-eqz v1, :cond_22

    .line 1287
    .line 1288
    const-class v3, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/IJarvisPromptExtension;

    .line 1289
    .line 1290
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 1291
    .line 1292
    .line 1293
    move-result v1

    .line 1294
    if-nez v1, :cond_24

    .line 1295
    .line 1296
    :cond_22
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1297
    .line 1298
    .line 1299
    move-result-object v0

    .line 1300
    check-cast v0, Lhez;

    .line 1301
    .line 1302
    invoke-virtual {v0}, Lhez;->g()Z

    .line 1303
    .line 1304
    .line 1305
    move-result v1

    .line 1306
    if-eqz v1, :cond_23

    .line 1307
    .line 1308
    sget-object v0, Lhez;->a:Lxhg;

    .line 1309
    .line 1310
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1311
    .line 1312
    .line 1313
    move-result-object v0

    .line 1314
    check-cast v0, Lxhd;

    .line 1315
    .line 1316
    const/16 v1, 0xb7

    .line 1317
    .line 1318
    const-string v2, "SmartEdit.java"

    .line 1319
    .line 1320
    const-string v3, "com/google/android/apps/inputmethod/libs/genaivoice/SmartEdit"

    .line 1321
    .line 1322
    const-string v4, "registerDictatedText"

    .line 1323
    .line 1324
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1325
    .line 1326
    .line 1327
    move-result-object v0

    .line 1328
    check-cast v0, Lxhd;

    .line 1329
    .line 1330
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 1331
    .line 1332
    .line 1333
    goto :goto_11

    .line 1334
    :cond_23
    iget-object v0, v0, Lhez;->p:Lhew;

    .line 1335
    .line 1336
    invoke-virtual {v0, v2}, Lhew;->b(Lkxw;)V

    .line 1337
    .line 1338
    .line 1339
    :cond_24
    :goto_11
    move-object/from16 v0, v24

    .line 1340
    .line 1341
    :goto_12
    iget-object v1, v0, Liqf;->g:Lipq;

    .line 1342
    .line 1343
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->r()Z

    .line 1344
    .line 1345
    .line 1346
    move-result v2

    .line 1347
    iput-boolean v2, v1, Lipq;->g:Z

    .line 1348
    .line 1349
    goto :goto_13

    .line 1350
    :cond_25
    move-object/from16 v21, v0

    .line 1351
    .line 1352
    move-object/from16 v22, v1

    .line 1353
    .line 1354
    move-object v0, v3

    .line 1355
    sget-object v1, Liqf;->a:Lxhg;

    .line 1356
    .line 1357
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 1358
    .line 1359
    .line 1360
    move-result-object v1

    .line 1361
    check-cast v1, Lxhd;

    .line 1362
    .line 1363
    const/16 v2, 0x3ff

    .line 1364
    .line 1365
    invoke-interface {v1, v6, v7, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v1

    .line 1369
    check-cast v1, Lxhd;

    .line 1370
    .line 1371
    const-string v2, "cannot update text - no active input [SDG]"

    .line 1372
    .line 1373
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1374
    .line 1375
    .line 1376
    :goto_13
    iget-object v0, v0, Liqf;->C:Lity;

    .line 1377
    .line 1378
    const/16 v1, 0x64

    .line 1379
    .line 1380
    invoke-virtual {v0, v1}, Lity;->f(I)V

    .line 1381
    .line 1382
    .line 1383
    move-object/from16 v1, v21

    .line 1384
    .line 1385
    move-object/from16 v0, v22

    .line 1386
    .line 1387
    :goto_14
    invoke-virtual {v1, v0}, Litq;->g(Lkza;)V

    .line 1388
    .line 1389
    .line 1390
    return-void

    .line 1391
    :pswitch_data_0
    .packed-switch 0x9
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
