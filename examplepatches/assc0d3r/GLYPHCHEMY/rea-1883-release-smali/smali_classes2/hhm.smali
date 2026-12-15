.class public final Lhhm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhhm;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhhm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lhhm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhhm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lhhm;->$cid:I

    .line 6
    .line 7
    const/16 v3, 0x3e

    .line 8
    .line 9
    const/16 v4, 0x42

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    const/16 v6, 0x43

    .line 13
    .line 14
    const/4 v7, 0x0

    .line 15
    const/4 v8, 0x1

    .line 16
    const/4 v9, 0x0

    .line 17
    if-eqz v2, :cond_12

    .line 18
    .line 19
    if-eq v2, v8, :cond_e

    .line 20
    .line 21
    if-eq v2, v5, :cond_d

    .line 22
    .line 23
    const/4 v3, 0x3

    .line 24
    if-eq v2, v3, :cond_c

    .line 25
    .line 26
    const/4 v3, 0x4

    .line 27
    if-eq v2, v3, :cond_3

    .line 28
    .line 29
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v0, Lqvd;

    .line 32
    .line 33
    iget-object v2, v0, Lqvd;->d:Lqve;

    .line 34
    .line 35
    if-eqz v2, :cond_22

    .line 36
    .line 37
    invoke-virtual {v1}, Lojj;->a()I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    sget-object v4, Lqvd;->a:Lxaf;

    .line 42
    .line 43
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    invoke-virtual {v4, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    if-nez v4, :cond_23

    .line 52
    .line 53
    const/16 v4, -0x2730

    .line 54
    .line 55
    if-eq v3, v4, :cond_23

    .line 56
    .line 57
    const/16 v4, -0x2731

    .line 58
    .line 59
    if-eq v3, v4, :cond_23

    .line 60
    .line 61
    invoke-virtual {v1}, Lojj;->k()Z

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    if-nez v4, :cond_22

    .line 66
    .line 67
    iget v4, v1, Lojj;->w:I

    .line 68
    .line 69
    if-eq v4, v8, :cond_22

    .line 70
    .line 71
    iget-object v4, v1, Lojj;->a:Lqdz;

    .line 72
    .line 73
    sget-object v5, Lqdz;->a:Lqdz;

    .line 74
    .line 75
    if-ne v4, v5, :cond_22

    .line 76
    .line 77
    sget-object v4, Lqfa;->a:Lqez;

    .line 78
    .line 79
    invoke-static {v3}, Lqez;->e(I)Z

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    if-nez v4, :cond_22

    .line 84
    .line 85
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 86
    .line 87
    .line 88
    move-result-object v4

    .line 89
    if-eqz v4, :cond_22

    .line 90
    .line 91
    iget v4, v1, Lojj;->h:I

    .line 92
    .line 93
    new-instance v5, Ljava/util/ArrayList;

    .line 94
    .line 95
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 96
    .line 97
    .line 98
    move v6, v9

    .line 99
    :goto_0
    sget-object v7, Lqvd;->b:Landroid/util/SparseLongArray;

    .line 100
    .line 101
    invoke-virtual {v7}, Landroid/util/SparseLongArray;->size()I

    .line 102
    .line 103
    .line 104
    move-result v10

    .line 105
    if-ge v6, v10, :cond_1

    .line 106
    .line 107
    invoke-virtual {v7, v6}, Landroid/util/SparseLongArray;->keyAt(I)I

    .line 108
    .line 109
    .line 110
    move-result v10

    .line 111
    invoke-virtual {v7, v6}, Landroid/util/SparseLongArray;->valueAt(I)J

    .line 112
    .line 113
    .line 114
    move-result-wide v11

    .line 115
    invoke-static {v11, v12}, Lqev;->r(J)I

    .line 116
    .line 117
    .line 118
    move-result v7

    .line 119
    and-int v11, v4, v7

    .line 120
    .line 121
    if-ne v11, v7, :cond_0

    .line 122
    .line 123
    iget-object v7, v0, Lqvd;->c:Lazq;

    .line 124
    .line 125
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 126
    .line 127
    .line 128
    move-result-object v10

    .line 129
    invoke-virtual {v7, v10}, Lazq;->contains(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    move-result v7

    .line 133
    if-nez v7, :cond_0

    .line 134
    .line 135
    invoke-interface {v5, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_1
    invoke-virtual {v0, v2, v5, v9}, Lqvd;->e(Lqve;Ljava/util/List;I)V

    .line 142
    .line 143
    .line 144
    iget-wide v6, v1, Lojj;->i:J

    .line 145
    .line 146
    invoke-static {v3}, Lqez;->f(I)Z

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    if-eqz v1, :cond_2

    .line 151
    .line 152
    invoke-virtual {v2, v9, v3, v6, v7}, Lqve;->a(IIJ)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v2, v8, v3, v6, v7}, Lqve;->a(IIJ)V

    .line 156
    .line 157
    .line 158
    :cond_2
    invoke-virtual {v0, v2, v5, v8}, Lqvd;->e(Lqve;Ljava/util/List;I)V

    .line 159
    .line 160
    .line 161
    return v8

    .line 162
    :cond_3
    if-nez v1, :cond_4

    .line 163
    .line 164
    const-string v2, "it"

    .line 165
    .line 166
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    :cond_4
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 170
    .line 171
    invoke-virtual {v1}, Lojj;->a()I

    .line 172
    .line 173
    .line 174
    move-result v2

    .line 175
    const/16 v3, -0x27d1

    .line 176
    .line 177
    if-eq v2, v3, :cond_b

    .line 178
    .line 179
    const/16 v3, -0x27cd

    .line 180
    .line 181
    if-eq v2, v3, :cond_6

    .line 182
    .line 183
    const/16 v1, -0x27cb

    .line 184
    .line 185
    if-ne v2, v1, :cond_22

    .line 186
    .line 187
    move-object v1, v0

    .line 188
    check-cast v1, Lkng;

    .line 189
    .line 190
    iget-boolean v2, v1, Lkng;->r:Z

    .line 191
    .line 192
    if-nez v2, :cond_23

    .line 193
    .line 194
    sget-object v2, Lkmz;->a:Lkmz;

    .line 195
    .line 196
    iput-object v2, v1, Lkng;->t:Lktq;

    .line 197
    .line 198
    invoke-virtual {v1}, Lkng;->w()Z

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    if-eqz v2, :cond_5

    .line 203
    .line 204
    iget-object v1, v1, Lkng;->h:Lqhw;

    .line 205
    .line 206
    sget-object v3, Lsez;->a:Lsez;

    .line 207
    .line 208
    new-array v4, v8, [Ljava/lang/Object;

    .line 209
    .line 210
    sget-object v5, Lxwj;->b:Lxwj;

    .line 211
    .line 212
    aput-object v5, v4, v9

    .line 213
    .line 214
    invoke-interface {v1, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    :cond_5
    check-cast v0, Lojv;

    .line 218
    .line 219
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    const/16 v1, -0x273d

    .line 224
    .line 225
    invoke-static {v1, v7}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 230
    .line 231
    .line 232
    move v8, v2

    .line 233
    return v8

    .line 234
    :cond_6
    check-cast v0, Lkng;

    .line 235
    .line 236
    iget-boolean v2, v0, Lkng;->r:Z

    .line 237
    .line 238
    if-nez v2, :cond_23

    .line 239
    .line 240
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    if-eqz v1, :cond_7

    .line 245
    .line 246
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 247
    .line 248
    goto :goto_1

    .line 249
    :cond_7
    move-object v1, v7

    .line 250
    :goto_1
    instance-of v2, v1, Lsdy;

    .line 251
    .line 252
    if-eqz v2, :cond_8

    .line 253
    .line 254
    move-object v7, v1

    .line 255
    check-cast v7, Lsdy;

    .line 256
    .line 257
    :cond_8
    if-nez v7, :cond_9

    .line 258
    .line 259
    sget-object v0, Lkng;->a:Lxhg;

    .line 260
    .line 261
    sget-object v1, Lood;->a:Lood;

    .line 262
    .line 263
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    sget-object v1, Lxii;->a:Lxii;

    .line 268
    .line 269
    invoke-interface {v0, v1}, Lxhd;->k(Lxii;)Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    const/16 v1, 0xce

    .line 274
    .line 275
    const-string v2, "UndoUiExtension.kt"

    .line 276
    .line 277
    const-string v3, "com/google/android/apps/inputmethod/libs/undo/ui/UndoUiExtension"

    .line 278
    .line 279
    const-string v4, "eventConsumer$<anonymous>"

    .line 280
    .line 281
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    check-cast v0, Lxhd;

    .line 286
    .line 287
    const-string v1, "SHOW_BISTATE_UNDO_CHIPS must have a BistateUndoChipsPayload as the payload"

    .line 288
    .line 289
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    goto/16 :goto_3

    .line 293
    .line 294
    :cond_9
    iget v11, v7, Lsdy;->a:I

    .line 295
    .line 296
    iget v12, v7, Lsdy;->b:I

    .line 297
    .line 298
    iget-object v13, v7, Lsdy;->c:Lxwj;

    .line 299
    .line 300
    iget-boolean v14, v7, Lsdy;->d:Z

    .line 301
    .line 302
    iget-object v15, v7, Lsdy;->e:Ljava/lang/Integer;

    .line 303
    .line 304
    iget v1, v7, Lsdy;->j:I

    .line 305
    .line 306
    iget-object v2, v7, Lsdy;->f:Lojj;

    .line 307
    .line 308
    iget-object v3, v7, Lsdy;->g:Ljava/lang/Integer;

    .line 309
    .line 310
    iget-object v4, v7, Lsdy;->h:Lsed;

    .line 311
    .line 312
    iget-boolean v5, v7, Lsdy;->i:Z

    .line 313
    .line 314
    new-instance v10, Lkmy;

    .line 315
    .line 316
    move/from16 v16, v1

    .line 317
    .line 318
    move-object/from16 v17, v2

    .line 319
    .line 320
    move-object/from16 v18, v3

    .line 321
    .line 322
    move-object/from16 v19, v4

    .line 323
    .line 324
    move/from16 v20, v5

    .line 325
    .line 326
    invoke-direct/range {v10 .. v20}, Lkmy;-><init>(IILxwj;ZLjava/lang/Integer;ILojj;Ljava/lang/Integer;Lsed;Z)V

    .line 327
    .line 328
    .line 329
    iput-object v10, v0, Lkng;->t:Lktq;

    .line 330
    .line 331
    invoke-virtual {v0}, Lkng;->w()Z

    .line 332
    .line 333
    .line 334
    move-result v1

    .line 335
    if-eqz v1, :cond_a

    .line 336
    .line 337
    iget-object v0, v0, Lkng;->h:Lqhw;

    .line 338
    .line 339
    sget-object v2, Lsez;->a:Lsez;

    .line 340
    .line 341
    new-array v3, v8, [Ljava/lang/Object;

    .line 342
    .line 343
    aput-object v13, v3, v9

    .line 344
    .line 345
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 346
    .line 347
    .line 348
    :cond_a
    move v8, v1

    .line 349
    return v8

    .line 350
    :cond_b
    check-cast v0, Lkng;

    .line 351
    .line 352
    invoke-virtual {v0}, Lkng;->e()V

    .line 353
    .line 354
    .line 355
    sget-object v1, Lkna;->a:Lkna;

    .line 356
    .line 357
    iput-object v1, v0, Lkng;->t:Lktq;

    .line 358
    .line 359
    return v8

    .line 360
    :cond_c
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast v0, Lhec;

    .line 363
    .line 364
    iget-object v0, v0, Lhec;->e:Lpnp;

    .line 365
    .line 366
    instance-of v2, v0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 367
    .line 368
    if-eqz v2, :cond_22

    .line 369
    .line 370
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 371
    .line 372
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->I(Lojj;)Z

    .line 373
    .line 374
    .line 375
    move-result v8

    .line 376
    return v8

    .line 377
    :cond_d
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast v0, Lhut;

    .line 380
    .line 381
    iget-object v0, v0, Lhut;->k:Lrmo;

    .line 382
    .line 383
    if-eqz v0, :cond_22

    .line 384
    .line 385
    invoke-virtual {v0, v1}, Lrmo;->i(Lojj;)V

    .line 386
    .line 387
    .line 388
    goto/16 :goto_3

    .line 389
    .line 390
    :cond_e
    const-string v2, "EmojiMistapModule.consumeEvent"

    .line 391
    .line 392
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 396
    .line 397
    :try_start_0
    invoke-virtual {v1}, Lojj;->a()I

    .line 398
    .line 399
    .line 400
    move-result v1

    .line 401
    move-object v2, v0

    .line 402
    check-cast v2, Lghv;

    .line 403
    .line 404
    iget-boolean v2, v2, Lghv;->h:Z

    .line 405
    .line 406
    if-eqz v2, :cond_11

    .line 407
    .line 408
    if-eq v1, v6, :cond_f

    .line 409
    .line 410
    if-eq v1, v4, :cond_f

    .line 411
    .line 412
    if-eq v1, v3, :cond_f

    .line 413
    .line 414
    sget-object v2, Lqfa;->a:Lqez;

    .line 415
    .line 416
    invoke-static {v1}, Lqez;->e(I)Z

    .line 417
    .line 418
    .line 419
    move-result v2

    .line 420
    if-nez v2, :cond_f

    .line 421
    .line 422
    const v2, -0x9c40

    .line 423
    .line 424
    .line 425
    if-eq v1, v2, :cond_f

    .line 426
    .line 427
    const v2, -0x9c45

    .line 428
    .line 429
    .line 430
    if-eq v1, v2, :cond_f

    .line 431
    .line 432
    const v2, -0x9c42

    .line 433
    .line 434
    .line 435
    if-ne v1, v2, :cond_11

    .line 436
    .line 437
    :cond_f
    move-object v1, v0

    .line 438
    check-cast v1, Lghv;

    .line 439
    .line 440
    iget-object v1, v1, Lghv;->l:Lnrb;

    .line 441
    .line 442
    if-eqz v1, :cond_10

    .line 443
    .line 444
    invoke-virtual {v1}, Lnrb;->b()V

    .line 445
    .line 446
    .line 447
    check-cast v0, Lghv;

    .line 448
    .line 449
    iput-object v7, v0, Lghv;->l:Lnrb;

    .line 450
    .line 451
    :cond_10
    const-string v0, "power_key_emoji_mistap_hint"

    .line 452
    .line 453
    invoke-static {v0, v9, v8}, Loyh;->a(Ljava/lang/String;ZZ)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 454
    .line 455
    .line 456
    :cond_11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 457
    .line 458
    .line 459
    goto/16 :goto_3

    .line 460
    .line 461
    :catchall_0
    move-exception v0

    .line 462
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 463
    .line 464
    .line 465
    throw v0

    .line 466
    :cond_12
    iget-object v2, v1, Lojj;->l:Ljava/lang/Object;

    .line 467
    .line 468
    if-eq v2, v0, :cond_22

    .line 469
    .line 470
    iget-object v2, v1, Lojj;->a:Lqdz;

    .line 471
    .line 472
    sget-object v10, Lqdz;->i:Lqdz;

    .line 473
    .line 474
    if-eq v2, v10, :cond_22

    .line 475
    .line 476
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 477
    .line 478
    .line 479
    move-result-object v1

    .line 480
    if-eqz v1, :cond_22

    .line 481
    .line 482
    iget v2, v1, Lqey;->c:I

    .line 483
    .line 484
    if-ne v2, v6, :cond_14

    .line 485
    .line 486
    iget-object v2, v0, Lhhm;->a:Ljava/lang/Object;

    .line 487
    .line 488
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 489
    .line 490
    iget-object v10, v2, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 491
    .line 492
    invoke-virtual {v10}, Lhhu;->d()Z

    .line 493
    .line 494
    .line 495
    move-result v10

    .line 496
    if-eqz v10, :cond_13

    .line 497
    .line 498
    iget-object v0, v2, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->n:Ljava/lang/Runnable;

    .line 499
    .line 500
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 501
    .line 502
    .line 503
    return v8

    .line 504
    :cond_13
    move v2, v6

    .line 505
    :cond_14
    if-eq v2, v6, :cond_15

    .line 506
    .line 507
    if-eq v2, v4, :cond_15

    .line 508
    .line 509
    if-ne v2, v3, :cond_16

    .line 510
    .line 511
    :cond_15
    iget-object v3, v0, Lhhm;->a:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 514
    .line 515
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->l()V

    .line 516
    .line 517
    .line 518
    :cond_16
    const/16 v3, -0x2737

    .line 519
    .line 520
    if-ne v2, v3, :cond_17

    .line 521
    .line 522
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 523
    .line 524
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 525
    .line 526
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 527
    .line 528
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 529
    .line 530
    check-cast v1, [I

    .line 531
    .line 532
    iget-object v2, v0, Lhhu;->g:Lhhs;

    .line 533
    .line 534
    iget-object v3, v0, Lhhu;->c:Ljava/util/ArrayList;

    .line 535
    .line 536
    invoke-static {v3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 537
    .line 538
    .line 539
    move-result-object v3

    .line 540
    iget-object v0, v0, Lhhu;->b:Lmqo;

    .line 541
    .line 542
    invoke-interface {v2, v1, v0, v3}, Lhhs;->j([ILmqo;Lwyx;)V

    .line 543
    .line 544
    .line 545
    return v8

    .line 546
    :cond_17
    const v3, -0xaae63

    .line 547
    .line 548
    .line 549
    if-ne v2, v3, :cond_18

    .line 550
    .line 551
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 552
    .line 553
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 554
    .line 555
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 556
    .line 557
    iget-object v1, v0, Lhhu;->g:Lhhs;

    .line 558
    .line 559
    instance-of v1, v1, Lhhy;

    .line 560
    .line 561
    if-eqz v1, :cond_23

    .line 562
    .line 563
    iget-object v1, v0, Lhhu;->d:Lmqn;

    .line 564
    .line 565
    invoke-virtual {v1}, Lmqn;->g()Z

    .line 566
    .line 567
    .line 568
    move-result v1

    .line 569
    if-eqz v1, :cond_23

    .line 570
    .line 571
    iget-object v1, v0, Lhhu;->b:Lmqo;

    .line 572
    .line 573
    invoke-virtual {v1}, Lmqo;->size()I

    .line 574
    .line 575
    .line 576
    move-result v1

    .line 577
    if-ne v1, v8, :cond_23

    .line 578
    .line 579
    iget-object v0, v0, Lhhu;->g:Lhhs;

    .line 580
    .line 581
    check-cast v0, Lhhy;

    .line 582
    .line 583
    iget-boolean v1, v0, Lhhw;->f:Z

    .line 584
    .line 585
    if-nez v1, :cond_23

    .line 586
    .line 587
    iget-object v1, v0, Lhhw;->e:Ljava/lang/Runnable;

    .line 588
    .line 589
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 590
    .line 591
    .line 592
    iget v2, v0, Lhhw;->a:I

    .line 593
    .line 594
    div-int/2addr v2, v5

    .line 595
    iget-wide v3, v0, Lhhw;->d:J

    .line 596
    .line 597
    int-to-long v5, v2

    .line 598
    add-long/2addr v5, v3

    .line 599
    iget-object v0, v0, Lhhw;->c:Lmph;

    .line 600
    .line 601
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 606
    .line 607
    .line 608
    move-result-wide v2

    .line 609
    sub-long/2addr v5, v2

    .line 610
    invoke-static {v1, v5, v6}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 611
    .line 612
    .line 613
    return v8

    .line 614
    :cond_18
    const/16 v3, -0x2712

    .line 615
    .line 616
    if-ne v2, v3, :cond_19

    .line 617
    .line 618
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 619
    .line 620
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 621
    .line 622
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->n:Ljava/lang/Runnable;

    .line 623
    .line 624
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 625
    .line 626
    .line 627
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->l()V

    .line 628
    .line 629
    .line 630
    goto/16 :goto_3

    .line 631
    .line 632
    :cond_19
    const/16 v3, -0x2762

    .line 633
    .line 634
    if-ne v2, v3, :cond_1a

    .line 635
    .line 636
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 637
    .line 638
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 639
    .line 640
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->n:Ljava/lang/Runnable;

    .line 641
    .line 642
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 643
    .line 644
    .line 645
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->d:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

    .line 646
    .line 647
    invoke-virtual {v0, v7}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->i(Landroid/graphics/Bitmap;)V

    .line 648
    .line 649
    .line 650
    goto/16 :goto_3

    .line 651
    .line 652
    :cond_1a
    const/16 v3, -0x2757

    .line 653
    .line 654
    if-ne v2, v3, :cond_1b

    .line 655
    .line 656
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 657
    .line 658
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 659
    .line 660
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->n:Ljava/lang/Runnable;

    .line 661
    .line 662
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 663
    .line 664
    .line 665
    goto/16 :goto_3

    .line 666
    .line 667
    :cond_1b
    const/16 v3, -0x276d

    .line 668
    .line 669
    if-ne v2, v3, :cond_1c

    .line 670
    .line 671
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->a:Lqey;

    .line 672
    .line 673
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 674
    .line 675
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 676
    .line 677
    iput-boolean v8, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->e:Z

    .line 678
    .line 679
    goto/16 :goto_3

    .line 680
    .line 681
    :cond_1c
    const/16 v3, -0x276e

    .line 682
    .line 683
    if-ne v2, v3, :cond_1d

    .line 684
    .line 685
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->a:Lqey;

    .line 686
    .line 687
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 688
    .line 689
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 690
    .line 691
    iput-boolean v9, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->e:Z

    .line 692
    .line 693
    goto/16 :goto_3

    .line 694
    .line 695
    :cond_1d
    const/16 v3, -0x27a1

    .line 696
    .line 697
    if-ne v2, v3, :cond_1e

    .line 698
    .line 699
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 700
    .line 701
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 702
    .line 703
    check-cast v1, Ljava/lang/Boolean;

    .line 704
    .line 705
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 706
    .line 707
    .line 708
    move-result v1

    .line 709
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 710
    .line 711
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 712
    .line 713
    iget-object v0, v0, Lhhu;->g:Lhhs;

    .line 714
    .line 715
    invoke-interface {v0, v1}, Lhhs;->i(Z)V

    .line 716
    .line 717
    .line 718
    goto :goto_4

    .line 719
    :cond_1e
    const v3, -0xaae60

    .line 720
    .line 721
    .line 722
    if-ne v2, v3, :cond_22

    .line 723
    .line 724
    iget-object v0, v0, Lhhm;->a:Ljava/lang/Object;

    .line 725
    .line 726
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 727
    .line 728
    check-cast v1, Ljava/lang/Integer;

    .line 729
    .line 730
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 731
    .line 732
    .line 733
    move-result v1

    .line 734
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 735
    .line 736
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 737
    .line 738
    iget-object v2, v0, Lhhu;->a:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

    .line 739
    .line 740
    if-eqz v2, :cond_1f

    .line 741
    .line 742
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->h:Lhhp;

    .line 743
    .line 744
    sget-object v3, Lhhp;->e:Lhhp;

    .line 745
    .line 746
    if-eq v2, v3, :cond_1f

    .line 747
    .line 748
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 749
    .line 750
    const-string v1, "Does not support partial commit "

    .line 751
    .line 752
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 753
    .line 754
    .line 755
    throw v0

    .line 756
    :cond_1f
    iget-object v2, v0, Lhhu;->b:Lmqo;

    .line 757
    .line 758
    invoke-virtual {v2}, Lmqo;->size()I

    .line 759
    .line 760
    .line 761
    move-result v3

    .line 762
    invoke-static {v1, v3}, Ljava/lang/Math;->min(II)I

    .line 763
    .line 764
    .line 765
    move-result v1

    .line 766
    if-eqz v1, :cond_23

    .line 767
    .line 768
    new-instance v3, Lmqo;

    .line 769
    .line 770
    invoke-direct {v3}, Lmqo;-><init>()V

    .line 771
    .line 772
    .line 773
    invoke-virtual {v2, v9, v1}, Lmqo;->subList(II)Ljava/util/List;

    .line 774
    .line 775
    .line 776
    move-result-object v4

    .line 777
    invoke-virtual {v3, v4}, Lmqo;->addAll(Ljava/util/Collection;)Z

    .line 778
    .line 779
    .line 780
    add-int/lit8 v1, v1, -0x1

    .line 781
    .line 782
    :goto_2
    if-ltz v1, :cond_20

    .line 783
    .line 784
    invoke-virtual {v2, v1}, Lmqo;->remove(I)Ljava/lang/Object;

    .line 785
    .line 786
    .line 787
    add-int/lit8 v1, v1, -0x1

    .line 788
    .line 789
    goto :goto_2

    .line 790
    :cond_20
    new-instance v1, Lhhy;

    .line 791
    .line 792
    iget-object v4, v0, Lhhu;->a:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

    .line 793
    .line 794
    invoke-direct {v1, v3, v2, v4}, Lhhy;-><init>(Lmqo;Lmqo;Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;)V

    .line 795
    .line 796
    .line 797
    iget v2, v0, Lhhu;->e:I

    .line 798
    .line 799
    if-ltz v2, :cond_21

    .line 800
    .line 801
    iget v0, v0, Lhhu;->f:I

    .line 802
    .line 803
    if-ltz v0, :cond_21

    .line 804
    .line 805
    new-instance v3, Landroid/graphics/Point;

    .line 806
    .line 807
    invoke-direct {v3, v2, v0}, Landroid/graphics/Point;-><init>(II)V

    .line 808
    .line 809
    .line 810
    iput-object v3, v1, Lhhy;->k:Landroid/graphics/Point;

    .line 811
    .line 812
    :cond_21
    invoke-virtual {v1}, Lhhw;->m()V

    .line 813
    .line 814
    .line 815
    goto :goto_4

    .line 816
    :cond_22
    :goto_3
    move v8, v9

    .line 817
    :cond_23
    :goto_4
    return v8
.end method
