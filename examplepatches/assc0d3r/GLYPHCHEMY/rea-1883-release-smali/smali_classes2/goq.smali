.class public final synthetic Lgoq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgoq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgoq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lgoq;->$cid:I

    .line 4
    .line 5
    const/high16 v2, 0x10000000

    .line 6
    .line 7
    const v3, 0x7fffffff

    .line 8
    .line 9
    .line 10
    const/4 v4, 0x6

    .line 11
    const-string v6, "android.intent.action.VIEW"

    .line 12
    .line 13
    const/4 v7, 0x5

    .line 14
    const-string v8, "handleHeaderClick"

    .line 15
    .line 16
    const-string v9, "UNKNOWN"

    .line 17
    .line 18
    const/4 v12, 0x3

    .line 19
    const/4 v13, 0x4

    .line 20
    const/4 v14, 0x0

    .line 21
    const/16 v16, 0x8

    .line 22
    .line 23
    const/16 v17, 0x2

    .line 24
    .line 25
    const/4 v15, 0x1

    .line 26
    packed-switch v1, :pswitch_data_0

    .line 27
    .line 28
    .line 29
    move-object/from16 v1, p1

    .line 30
    .line 31
    check-cast v1, Lozf;

    .line 32
    .line 33
    move-object/from16 v2, p2

    .line 34
    .line 35
    check-cast v2, Ljava/lang/Integer;

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v0, Ljmo;

    .line 44
    .line 45
    iput-boolean v15, v0, Ljmo;->p:Z

    .line 46
    .line 47
    iget-object v1, v1, Lozf;->j:Landroid/net/Uri;

    .line 48
    .line 49
    new-instance v3, Landroid/content/Intent;

    .line 50
    .line 51
    invoke-direct {v3, v6, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 52
    .line 53
    .line 54
    iget-object v4, v0, Ljmo;->b:Landroid/content/Context;

    .line 55
    .line 56
    invoke-static {v4, v3, v14}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, v2}, Ljmo;->e(I)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    iget-object v3, v0, Ljmo;->c:Lpnq;

    .line 64
    .line 65
    invoke-interface {v3}, Lpnq;->y()Lpho;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    if-eqz v3, :cond_22

    .line 70
    .line 71
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 72
    .line 73
    .line 74
    move-result-object v14

    .line 75
    goto/16 :goto_c

    .line 76
    .line 77
    :pswitch_0
    move-object/from16 v1, p1

    .line 78
    .line 79
    check-cast v1, Lozf;

    .line 80
    .line 81
    move-object/from16 v2, p2

    .line 82
    .line 83
    check-cast v2, Ljava/lang/Integer;

    .line 84
    .line 85
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast v0, Ljmo;

    .line 92
    .line 93
    iput-boolean v15, v0, Ljmo;->p:Z

    .line 94
    .line 95
    iget-object v3, v0, Ljmo;->x:Landroid/view/inputmethod/EditorInfo;

    .line 96
    .line 97
    if-nez v3, :cond_0

    .line 98
    .line 99
    new-instance v3, Landroid/view/inputmethod/EditorInfo;

    .line 100
    .line 101
    invoke-direct {v3}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 102
    .line 103
    .line 104
    :cond_0
    iget-object v4, v0, Ljmo;->u:Ljava/lang/String;

    .line 105
    .line 106
    invoke-virtual {v0, v2}, Ljmo;->e(I)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v19

    .line 110
    invoke-virtual {v0, v2}, Ljmo;->d(I)Lj$/util/Optional;

    .line 111
    .line 112
    .line 113
    move-result-object v21

    .line 114
    iget-boolean v6, v0, Ljmo;->v:Z

    .line 115
    .line 116
    if-eqz v6, :cond_1

    .line 117
    .line 118
    sget-object v6, Lxqk;->c:Lxqk;

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_1
    invoke-virtual/range {v21 .. v21}, Lj$/util/Optional;->isPresent()Z

    .line 122
    .line 123
    .line 124
    move-result v6

    .line 125
    if-eq v15, v6, :cond_2

    .line 126
    .line 127
    move-object/from16 v6, v21

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_2
    invoke-virtual/range {v21 .. v21}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    check-cast v6, Lgqs;

    .line 135
    .line 136
    iget-object v6, v6, Lgqs;->b:Lxqk;

    .line 137
    .line 138
    invoke-static {v6}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    :goto_0
    sget-object v7, Lxqk;->a:Lxqk;

    .line 143
    .line 144
    invoke-virtual {v6, v7}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v6

    .line 148
    check-cast v6, Lxqk;

    .line 149
    .line 150
    :goto_1
    move-object/from16 v20, v6

    .line 151
    .line 152
    iget-object v6, v0, Ljmo;->k:Lreh;

    .line 153
    .line 154
    invoke-virtual {v6}, Lreh;->gJ()I

    .line 155
    .line 156
    .line 157
    move-result v7

    .line 158
    invoke-virtual {v0}, Ljmo;->A()Z

    .line 159
    .line 160
    .line 161
    move-result v8

    .line 162
    if-nez v8, :cond_5

    .line 163
    .line 164
    iget-object v8, v0, Ljmo;->n:Lgzz;

    .line 165
    .line 166
    if-eqz v8, :cond_4

    .line 167
    .line 168
    if-ltz v2, :cond_4

    .line 169
    .line 170
    if-ge v2, v7, :cond_4

    .line 171
    .line 172
    invoke-virtual {v8, v2}, Lgzz;->a(I)I

    .line 173
    .line 174
    .line 175
    move-result v9

    .line 176
    invoke-virtual {v8, v9}, Lgzz;->c(I)I

    .line 177
    .line 178
    .line 179
    move-result v12

    .line 180
    if-ltz v9, :cond_3

    .line 181
    .line 182
    iget v14, v8, Lgzz;->b:I

    .line 183
    .line 184
    if-ge v9, v14, :cond_3

    .line 185
    .line 186
    iget-object v14, v8, Lgzz;->d:[I

    .line 187
    .line 188
    iget-object v8, v8, Lgzz;->c:[I

    .line 189
    .line 190
    aget v14, v14, v9

    .line 191
    .line 192
    aget v8, v8, v9

    .line 193
    .line 194
    add-int/2addr v14, v8

    .line 195
    const/16 v18, -0x1

    .line 196
    .line 197
    goto :goto_2

    .line 198
    :cond_3
    sget-object v14, Lgzz;->a:Lxhg;

    .line 199
    .line 200
    sget-object v15, Lood;->a:Lood;

    .line 201
    .line 202
    invoke-virtual {v14, v15}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 203
    .line 204
    .line 205
    move-result-object v14

    .line 206
    const/16 v15, 0x89

    .line 207
    .line 208
    const/16 v18, -0x1

    .line 209
    .line 210
    const-string v11, "CategoryPositionMapper.java"

    .line 211
    .line 212
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/shared/CategoryPositionMapper"

    .line 213
    .line 214
    const-string v10, "getCategoryEndPosition"

    .line 215
    .line 216
    invoke-interface {v14, v5, v10, v15, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    check-cast v5, Lxhd;

    .line 221
    .line 222
    iget v8, v8, Lgzz;->b:I

    .line 223
    .line 224
    const-string v10, "Invalid categoryIndex (%s vs %s)"

    .line 225
    .line 226
    invoke-interface {v5, v10, v9, v8}, Lxhd;->z(Ljava/lang/String;II)V

    .line 227
    .line 228
    .line 229
    move/from16 v14, v18

    .line 230
    .line 231
    :goto_2
    invoke-static {v7, v14}, Ljava/lang/Math;->min(II)I

    .line 232
    .line 233
    .line 234
    move-result v7

    .line 235
    goto :goto_3

    .line 236
    :cond_4
    const/16 v18, -0x1

    .line 237
    .line 238
    sget-object v5, Lxed;->a:Lwyx;

    .line 239
    .line 240
    goto :goto_5

    .line 241
    :cond_5
    const/16 v18, -0x1

    .line 242
    .line 243
    const/4 v12, 0x0

    .line 244
    :goto_3
    new-instance v5, Lwys;

    .line 245
    .line 246
    invoke-direct {v5, v13}, Lwym;-><init>(I)V

    .line 247
    .line 248
    .line 249
    :goto_4
    if-ge v12, v7, :cond_7

    .line 250
    .line 251
    const-class v8, Lozf;

    .line 252
    .line 253
    invoke-virtual {v6, v8, v12}, Lreh;->E(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v8

    .line 257
    check-cast v8, Lozf;

    .line 258
    .line 259
    if-eqz v8, :cond_6

    .line 260
    .line 261
    invoke-virtual {v5, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 262
    .line 263
    .line 264
    :cond_6
    add-int/lit8 v12, v12, 0x1

    .line 265
    .line 266
    goto :goto_4

    .line 267
    :cond_7
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    :goto_5
    iget-object v7, v0, Ljmo;->y:Lnyp;

    .line 272
    .line 273
    invoke-virtual {v7, v1}, Lnyp;->d(Lozf;)V

    .line 274
    .line 275
    .line 276
    iget-object v7, v0, Ljmo;->e:Lgto;

    .line 277
    .line 278
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 279
    .line 280
    .line 281
    move-result-object v8

    .line 282
    invoke-virtual {v8, v1}, Lgtj;->f(Lozf;)V

    .line 283
    .line 284
    .line 285
    iget-object v9, v0, Ljmo;->n:Lgzz;

    .line 286
    .line 287
    invoke-virtual {v0}, Ljmo;->A()Z

    .line 288
    .line 289
    .line 290
    move-result v10

    .line 291
    if-nez v10, :cond_8

    .line 292
    .line 293
    if-eqz v9, :cond_8

    .line 294
    .line 295
    if-ltz v2, :cond_8

    .line 296
    .line 297
    invoke-virtual {v6}, Lreh;->gJ()I

    .line 298
    .line 299
    .line 300
    move-result v6

    .line 301
    if-ge v2, v6, :cond_8

    .line 302
    .line 303
    invoke-virtual {v9, v2}, Lgzz;->b(I)I

    .line 304
    .line 305
    .line 306
    move-result v2

    .line 307
    add-int/lit8 v2, v2, -0x1

    .line 308
    .line 309
    const/4 v6, 0x0

    .line 310
    invoke-static {v6, v2}, Ljava/lang/Math;->max(II)I

    .line 311
    .line 312
    .line 313
    move-result v2

    .line 314
    :cond_8
    invoke-virtual {v8, v2}, Lgtj;->h(I)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v8, v3}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 318
    .line 319
    .line 320
    iget-object v2, v0, Ljmo;->h:Lgtt;

    .line 321
    .line 322
    invoke-virtual {v8, v2}, Lgtj;->i(Lgtt;)V

    .line 323
    .line 324
    .line 325
    iget-object v2, v0, Ljmo;->d:Lgzw;

    .line 326
    .line 327
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    new-instance v3, Ljfm;

    .line 331
    .line 332
    const/16 v6, 0x11

    .line 333
    .line 334
    invoke-direct {v3, v2, v6}, Ljfm;-><init>(Ljava/lang/Object;I)V

    .line 335
    .line 336
    .line 337
    invoke-virtual {v8, v3}, Lgtj;->k(Lwsj;)V

    .line 338
    .line 339
    .line 340
    const v2, 0x7f140426

    .line 341
    .line 342
    .line 343
    invoke-virtual {v8, v2}, Lgtj;->c(I)V

    .line 344
    .line 345
    .line 346
    iget-object v2, v0, Ljmo;->c:Lpnq;

    .line 347
    .line 348
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    new-instance v3, Ljht;

    .line 352
    .line 353
    const/16 v6, 0x13

    .line 354
    .line 355
    invoke-direct {v3, v2, v6}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 356
    .line 357
    .line 358
    iput-object v3, v8, Lgtj;->c:Ljava/util/function/Consumer;

    .line 359
    .line 360
    invoke-virtual {v8}, Lgtj;->a()Lgtk;

    .line 361
    .line 362
    .line 363
    move-result-object v2

    .line 364
    invoke-virtual {v7, v2}, Lgto;->a(Lgtk;)Lorm;

    .line 365
    .line 366
    .line 367
    move-result-object v2

    .line 368
    new-instance v3, Lorv;

    .line 369
    .line 370
    invoke-direct {v3}, Lorv;-><init>()V

    .line 371
    .line 372
    .line 373
    new-instance v16, Ljmj;

    .line 374
    .line 375
    const/16 v24, 0x0

    .line 376
    .line 377
    move-object/from16 v17, v0

    .line 378
    .line 379
    move-object/from16 v18, v1

    .line 380
    .line 381
    move-object/from16 v23, v4

    .line 382
    .line 383
    move-object/from16 v22, v5

    .line 384
    .line 385
    invoke-direct/range {v16 .. v24}, Ljmj;-><init>(Ljmo;Lozf;Ljava/lang/String;Lxqk;Lj$/util/Optional;Lwyx;Ljava/lang/String;I)V

    .line 386
    .line 387
    .line 388
    move-object/from16 v1, v16

    .line 389
    .line 390
    invoke-virtual {v3, v1}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 391
    .line 392
    .line 393
    iget-object v0, v0, Ljmo;->f:Ljava/util/concurrent/Executor;

    .line 394
    .line 395
    iput-object v0, v3, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 396
    .line 397
    invoke-virtual {v3}, Lorv;->a()Lorh;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    invoke-virtual {v2, v0}, Lorm;->E(Lorh;)V

    .line 402
    .line 403
    .line 404
    return-void

    .line 405
    :pswitch_1
    move-object/from16 v1, p1

    .line 406
    .line 407
    check-cast v1, Lgoz;

    .line 408
    .line 409
    move-object/from16 v2, p2

    .line 410
    .line 411
    check-cast v2, Ljava/lang/Integer;

    .line 412
    .line 413
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 414
    .line 415
    .line 416
    move-result v3

    .line 417
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 418
    .line 419
    check-cast v0, Ljmo;

    .line 420
    .line 421
    iget-object v4, v0, Ljmo;->n:Lgzz;

    .line 422
    .line 423
    const-string v5, "com/google/android/apps/inputmethod/libs/search/gif/GifSimplifiedKeyboardPeer"

    .line 424
    .line 425
    const-string v6, "GifSimplifiedKeyboardPeer.java"

    .line 426
    .line 427
    if-nez v4, :cond_9

    .line 428
    .line 429
    sget-object v0, Ljmo;->a:Lxhg;

    .line 430
    .line 431
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    check-cast v0, Lxhd;

    .line 436
    .line 437
    const/16 v1, 0x5ee

    .line 438
    .line 439
    invoke-interface {v0, v5, v8, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 440
    .line 441
    .line 442
    move-result-object v0

    .line 443
    check-cast v0, Lxhd;

    .line 444
    .line 445
    const-string v1, "handleHeaderClick: Position mapper not initialized"

    .line 446
    .line 447
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 448
    .line 449
    .line 450
    return-void

    .line 451
    :cond_9
    if-ltz v3, :cond_a

    .line 452
    .line 453
    iget-object v4, v0, Ljmo;->o:Lwyx;

    .line 454
    .line 455
    invoke-virtual {v4}, Lwyx;->size()I

    .line 456
    .line 457
    .line 458
    move-result v4

    .line 459
    if-ge v3, v4, :cond_a

    .line 460
    .line 461
    iget-object v1, v0, Ljmo;->o:Lwyx;

    .line 462
    .line 463
    invoke-virtual {v1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    move-result-object v1

    .line 467
    check-cast v1, Lgqs;

    .line 468
    .line 469
    iput-boolean v15, v0, Ljmo;->p:Z

    .line 470
    .line 471
    invoke-virtual {v0, v14}, Ljmo;->b(Ljava/lang/String;)V

    .line 472
    .line 473
    .line 474
    iget-object v2, v0, Ljmo;->i:Lgor;

    .line 475
    .line 476
    invoke-virtual {v2, v3}, Lgor;->e(I)V

    .line 477
    .line 478
    .line 479
    iput v3, v0, Ljmo;->r:I

    .line 480
    .line 481
    invoke-virtual {v0, v3}, Ljmo;->s(I)V

    .line 482
    .line 483
    .line 484
    invoke-virtual {v0, v1, v15}, Ljmo;->f(Lgqs;Z)V

    .line 485
    .line 486
    .line 487
    invoke-virtual {v0, v1, v3, v12}, Ljmo;->B(Lgqs;II)V

    .line 488
    .line 489
    .line 490
    return-void

    .line 491
    :cond_a
    sget-object v3, Ljmo;->a:Lxhg;

    .line 492
    .line 493
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 494
    .line 495
    .line 496
    move-result-object v3

    .line 497
    check-cast v3, Lxhd;

    .line 498
    .line 499
    const/16 v4, 0x5f3

    .line 500
    .line 501
    invoke-interface {v3, v5, v8, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 502
    .line 503
    .line 504
    move-result-object v3

    .line 505
    check-cast v3, Lxhd;

    .line 506
    .line 507
    iget-object v0, v0, Ljmo;->o:Lwyx;

    .line 508
    .line 509
    invoke-virtual {v0}, Lwyx;->size()I

    .line 510
    .line 511
    .line 512
    move-result v0

    .line 513
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 514
    .line 515
    .line 516
    move-result-object v0

    .line 517
    invoke-interface {v1}, Lgoz;->r()Ljava/lang/String;

    .line 518
    .line 519
    .line 520
    move-result-object v1

    .line 521
    const-string v4, "handleHeaderClick: Position out of bounds (%d, size: %d) for header item: %s"

    .line 522
    .line 523
    invoke-interface {v3, v4, v2, v0, v1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 524
    .line 525
    .line 526
    return-void

    .line 527
    :pswitch_2
    move-object/from16 v1, p1

    .line 528
    .line 529
    check-cast v1, Lozf;

    .line 530
    .line 531
    move-object/from16 v2, p2

    .line 532
    .line 533
    check-cast v2, Ljava/lang/Integer;

    .line 534
    .line 535
    iget-object v1, v1, Lozf;->j:Landroid/net/Uri;

    .line 536
    .line 537
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 538
    .line 539
    check-cast v0, Ljmc;

    .line 540
    .line 541
    iget-object v0, v0, Ljmc;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 542
    .line 543
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->y:Landroid/content/Context;

    .line 544
    .line 545
    invoke-static {v0, v1}, Lnrp;->ax(Landroid/content/Context;Landroid/net/Uri;)V

    .line 546
    .line 547
    .line 548
    return-void

    .line 549
    :pswitch_3
    move-object/from16 v1, p1

    .line 550
    .line 551
    check-cast v1, Lozf;

    .line 552
    .line 553
    move-object/from16 v3, p2

    .line 554
    .line 555
    check-cast v3, Ljava/lang/Integer;

    .line 556
    .line 557
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 558
    .line 559
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 560
    .line 561
    iput-boolean v15, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->o:Z

    .line 562
    .line 563
    iget-object v1, v1, Lozf;->j:Landroid/net/Uri;

    .line 564
    .line 565
    new-instance v3, Landroid/content/Intent;

    .line 566
    .line 567
    invoke-direct {v3, v6, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 568
    .line 569
    .line 570
    invoke-virtual {v3, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 571
    .line 572
    .line 573
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->y:Landroid/content/Context;

    .line 574
    .line 575
    invoke-virtual {v2, v3}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 576
    .line 577
    .line 578
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->F()Ljava/lang/String;

    .line 579
    .line 580
    .line 581
    move-result-object v2

    .line 582
    sget-object v3, Lgyn;->c:Lgyn;

    .line 583
    .line 584
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->G:Landroid/view/inputmethod/EditorInfo;

    .line 585
    .line 586
    if-eqz v4, :cond_b

    .line 587
    .line 588
    iget-object v9, v4, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 589
    .line 590
    :cond_b
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->b:Lqhw;

    .line 591
    .line 592
    invoke-virtual {v1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 593
    .line 594
    .line 595
    move-result-object v1

    .line 596
    new-array v5, v13, [Ljava/lang/Object;

    .line 597
    .line 598
    aput-object v1, v5, v17

    .line 599
    .line 600
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->c:Ljava/lang/String;

    .line 601
    .line 602
    const/16 v23, 0x0

    .line 603
    .line 604
    aput-object v2, v5, v23

    .line 605
    .line 606
    aput-object v9, v5, v15

    .line 607
    .line 608
    aput-object v0, v5, v12

    .line 609
    .line 610
    invoke-interface {v4, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 611
    .line 612
    .line 613
    return-void

    .line 614
    :pswitch_4
    move-object/from16 v2, p1

    .line 615
    .line 616
    check-cast v2, Lozf;

    .line 617
    .line 618
    move-object/from16 v1, p2

    .line 619
    .line 620
    check-cast v1, Ljava/lang/Integer;

    .line 621
    .line 622
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 623
    .line 624
    .line 625
    move-result v1

    .line 626
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 627
    .line 628
    check-cast v0, Ljmc;

    .line 629
    .line 630
    iget-object v0, v0, Ljmc;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 631
    .line 632
    iget-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->f:Z

    .line 633
    .line 634
    iput-boolean v15, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->o:Z

    .line 635
    .line 636
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->G:Landroid/view/inputmethod/EditorInfo;

    .line 637
    .line 638
    if-nez v4, :cond_c

    .line 639
    .line 640
    new-instance v4, Landroid/view/inputmethod/EditorInfo;

    .line 641
    .line 642
    invoke-direct {v4}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 643
    .line 644
    .line 645
    :cond_c
    move v5, v3

    .line 646
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 647
    .line 648
    .line 649
    move-result-object v3

    .line 650
    move v6, v5

    .line 651
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->F()Ljava/lang/String;

    .line 652
    .line 653
    .line 654
    move-result-object v5

    .line 655
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->E()Lj$/util/Optional;

    .line 656
    .line 657
    .line 658
    move-result-object v7

    .line 659
    if-eqz v6, :cond_d

    .line 660
    .line 661
    sget-object v6, Lxqk;->c:Lxqk;

    .line 662
    .line 663
    goto :goto_6

    .line 664
    :cond_d
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 665
    .line 666
    .line 667
    move-result v6

    .line 668
    if-eqz v6, :cond_e

    .line 669
    .line 670
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object v6

    .line 674
    check-cast v6, Lgqs;

    .line 675
    .line 676
    iget-object v6, v6, Lgqs;->b:Lxqk;

    .line 677
    .line 678
    goto :goto_6

    .line 679
    :cond_e
    sget-object v6, Lxqk;->a:Lxqk;

    .line 680
    .line 681
    :goto_6
    iget-object v8, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->d:Lgto;

    .line 682
    .line 683
    iget-object v9, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->p:Lnyp;

    .line 684
    .line 685
    invoke-virtual {v9, v2}, Lnyp;->d(Lozf;)V

    .line 686
    .line 687
    .line 688
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 689
    .line 690
    .line 691
    move-result-object v9

    .line 692
    invoke-virtual {v9, v2}, Lgtj;->f(Lozf;)V

    .line 693
    .line 694
    .line 695
    invoke-virtual {v9, v1}, Lgtj;->h(I)V

    .line 696
    .line 697
    .line 698
    invoke-virtual {v9, v4}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 699
    .line 700
    .line 701
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->g:Lgtt;

    .line 702
    .line 703
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 704
    .line 705
    .line 706
    move-result-object v1

    .line 707
    invoke-virtual {v9, v1}, Lgtj;->j(Lj$/util/Optional;)V

    .line 708
    .line 709
    .line 710
    new-instance v1, Ljfm;

    .line 711
    .line 712
    const/16 v4, 0xd

    .line 713
    .line 714
    invoke-direct {v1, v0, v4}, Ljfm;-><init>(Ljava/lang/Object;I)V

    .line 715
    .line 716
    .line 717
    invoke-virtual {v9, v1}, Lgtj;->k(Lwsj;)V

    .line 718
    .line 719
    .line 720
    const v1, 0x7f140426

    .line 721
    .line 722
    .line 723
    invoke-virtual {v9, v1}, Lgtj;->c(I)V

    .line 724
    .line 725
    .line 726
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->z:Lpnq;

    .line 727
    .line 728
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 729
    .line 730
    .line 731
    new-instance v10, Ljht;

    .line 732
    .line 733
    invoke-direct {v10, v1, v4}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 734
    .line 735
    .line 736
    iput-object v10, v9, Lgtj;->c:Ljava/util/function/Consumer;

    .line 737
    .line 738
    invoke-virtual {v9}, Lgtj;->a()Lgtk;

    .line 739
    .line 740
    .line 741
    move-result-object v1

    .line 742
    invoke-virtual {v8, v1}, Lgto;->a(Lgtk;)Lorm;

    .line 743
    .line 744
    .line 745
    move-result-object v8

    .line 746
    new-instance v9, Lorv;

    .line 747
    .line 748
    invoke-direct {v9}, Lorv;-><init>()V

    .line 749
    .line 750
    .line 751
    move-object v1, v0

    .line 752
    new-instance v0, Ljlz;

    .line 753
    .line 754
    move-object v4, v7

    .line 755
    const/4 v7, 0x0

    .line 756
    invoke-direct/range {v0 .. v7}, Ljlz;-><init>(Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;Lozf;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/String;Lxqk;I)V

    .line 757
    .line 758
    .line 759
    invoke-virtual {v9, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 760
    .line 761
    .line 762
    sget-object v0, Lnqi;->b:Lnqi;

    .line 763
    .line 764
    iput-object v0, v9, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 765
    .line 766
    invoke-virtual {v9}, Lorv;->a()Lorh;

    .line 767
    .line 768
    .line 769
    move-result-object v0

    .line 770
    invoke-virtual {v8, v0}, Lorm;->E(Lorh;)V

    .line 771
    .line 772
    .line 773
    return-void

    .line 774
    :pswitch_5
    const/16 v18, -0x1

    .line 775
    .line 776
    move-object/from16 v1, p1

    .line 777
    .line 778
    check-cast v1, Lgqs;

    .line 779
    .line 780
    move-object/from16 v1, p2

    .line 781
    .line 782
    check-cast v1, Ljava/lang/Integer;

    .line 783
    .line 784
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 785
    .line 786
    .line 787
    move-result v1

    .line 788
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 789
    .line 790
    move-object v2, v0

    .line 791
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 792
    .line 793
    iput-boolean v15, v2, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->o:Z

    .line 794
    .line 795
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->l:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 796
    .line 797
    if-eqz v3, :cond_f

    .line 798
    .line 799
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 800
    .line 801
    .line 802
    move-result-object v14

    .line 803
    :cond_f
    if-eqz v14, :cond_10

    .line 804
    .line 805
    iget v3, v2, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->m:I

    .line 806
    .line 807
    move/from16 v5, v18

    .line 808
    .line 809
    if-eq v3, v5, :cond_10

    .line 810
    .line 811
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 812
    .line 813
    invoke-virtual {v14, v3, v6}, Lreh;->M(ILjava/lang/Object;)V

    .line 814
    .line 815
    .line 816
    iput v5, v2, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->m:I

    .line 817
    .line 818
    :cond_10
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 819
    .line 820
    const-string v3, ""

    .line 821
    .line 822
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->D(Ljava/lang/String;)V

    .line 823
    .line 824
    .line 825
    iput v1, v2, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->m:I

    .line 826
    .line 827
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->K()V

    .line 828
    .line 829
    .line 830
    invoke-virtual {v2, v1, v4}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->O(II)V

    .line 831
    .line 832
    .line 833
    return-void

    .line 834
    :pswitch_6
    move-object/from16 v1, p1

    .line 835
    .line 836
    check-cast v1, Lozf;

    .line 837
    .line 838
    move-object/from16 v2, p2

    .line 839
    .line 840
    check-cast v2, Ljava/lang/Integer;

    .line 841
    .line 842
    iget-object v1, v1, Lozf;->j:Landroid/net/Uri;

    .line 843
    .line 844
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 845
    .line 846
    check-cast v0, Ljlu;

    .line 847
    .line 848
    iget-object v0, v0, Ljlu;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 849
    .line 850
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->y:Landroid/content/Context;

    .line 851
    .line 852
    invoke-static {v0, v1}, Lnrp;->ax(Landroid/content/Context;Landroid/net/Uri;)V

    .line 853
    .line 854
    .line 855
    return-void

    .line 856
    :pswitch_7
    move-object/from16 v1, p1

    .line 857
    .line 858
    check-cast v1, Lozf;

    .line 859
    .line 860
    move-object/from16 v3, p2

    .line 861
    .line 862
    check-cast v3, Ljava/lang/Integer;

    .line 863
    .line 864
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 865
    .line 866
    .line 867
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 868
    .line 869
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 870
    .line 871
    iput-boolean v15, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->p:Z

    .line 872
    .line 873
    iget-object v1, v1, Lozf;->j:Landroid/net/Uri;

    .line 874
    .line 875
    new-instance v3, Landroid/content/Intent;

    .line 876
    .line 877
    invoke-direct {v3, v6, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 878
    .line 879
    .line 880
    invoke-virtual {v3, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 881
    .line 882
    .line 883
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->y:Landroid/content/Context;

    .line 884
    .line 885
    invoke-virtual {v2, v3}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 886
    .line 887
    .line 888
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->G()Ljava/lang/String;

    .line 889
    .line 890
    .line 891
    move-result-object v2

    .line 892
    sget-object v3, Lgyn;->c:Lgyn;

    .line 893
    .line 894
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->G:Landroid/view/inputmethod/EditorInfo;

    .line 895
    .line 896
    if-eqz v4, :cond_11

    .line 897
    .line 898
    iget-object v9, v4, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 899
    .line 900
    :cond_11
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->b:Lqhw;

    .line 901
    .line 902
    invoke-virtual {v1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 903
    .line 904
    .line 905
    move-result-object v1

    .line 906
    new-array v5, v13, [Ljava/lang/Object;

    .line 907
    .line 908
    aput-object v1, v5, v17

    .line 909
    .line 910
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->c:Ljava/lang/String;

    .line 911
    .line 912
    const/16 v23, 0x0

    .line 913
    .line 914
    aput-object v2, v5, v23

    .line 915
    .line 916
    aput-object v9, v5, v15

    .line 917
    .line 918
    aput-object v0, v5, v12

    .line 919
    .line 920
    invoke-interface {v4, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 921
    .line 922
    .line 923
    return-void

    .line 924
    :pswitch_8
    move-object/from16 v2, p1

    .line 925
    .line 926
    check-cast v2, Lozf;

    .line 927
    .line 928
    move-object/from16 v1, p2

    .line 929
    .line 930
    check-cast v1, Ljava/lang/Integer;

    .line 931
    .line 932
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 933
    .line 934
    check-cast v0, Ljlu;

    .line 935
    .line 936
    iget-object v0, v0, Ljlu;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 937
    .line 938
    iput-boolean v15, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->p:Z

    .line 939
    .line 940
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 941
    .line 942
    .line 943
    move-result v1

    .line 944
    iget-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->h:Z

    .line 945
    .line 946
    iput-boolean v15, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->p:Z

    .line 947
    .line 948
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->G:Landroid/view/inputmethod/EditorInfo;

    .line 949
    .line 950
    if-nez v4, :cond_12

    .line 951
    .line 952
    new-instance v4, Landroid/view/inputmethod/EditorInfo;

    .line 953
    .line 954
    invoke-direct {v4}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 955
    .line 956
    .line 957
    :cond_12
    move v5, v3

    .line 958
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 959
    .line 960
    .line 961
    move-result-object v3

    .line 962
    move v6, v5

    .line 963
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->G()Ljava/lang/String;

    .line 964
    .line 965
    .line 966
    move-result-object v5

    .line 967
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->F()Lj$/util/Optional;

    .line 968
    .line 969
    .line 970
    move-result-object v7

    .line 971
    if-eqz v6, :cond_13

    .line 972
    .line 973
    sget-object v6, Lxqk;->c:Lxqk;

    .line 974
    .line 975
    goto :goto_7

    .line 976
    :cond_13
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 977
    .line 978
    .line 979
    move-result v6

    .line 980
    if-eqz v6, :cond_14

    .line 981
    .line 982
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 983
    .line 984
    .line 985
    move-result-object v6

    .line 986
    check-cast v6, Lgqs;

    .line 987
    .line 988
    iget-object v6, v6, Lgqs;->b:Lxqk;

    .line 989
    .line 990
    goto :goto_7

    .line 991
    :cond_14
    sget-object v6, Lxqk;->a:Lxqk;

    .line 992
    .line 993
    :goto_7
    iget-object v8, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->d:Lgto;

    .line 994
    .line 995
    iget-object v9, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->q:Lnyp;

    .line 996
    .line 997
    invoke-virtual {v9, v2}, Lnyp;->d(Lozf;)V

    .line 998
    .line 999
    .line 1000
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 1001
    .line 1002
    .line 1003
    move-result-object v9

    .line 1004
    invoke-virtual {v9, v2}, Lgtj;->f(Lozf;)V

    .line 1005
    .line 1006
    .line 1007
    invoke-virtual {v9, v1}, Lgtj;->h(I)V

    .line 1008
    .line 1009
    .line 1010
    invoke-virtual {v9, v4}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 1011
    .line 1012
    .line 1013
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->i:Lgtt;

    .line 1014
    .line 1015
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v1

    .line 1019
    invoke-virtual {v9, v1}, Lgtj;->j(Lj$/util/Optional;)V

    .line 1020
    .line 1021
    .line 1022
    new-instance v1, Ljfm;

    .line 1023
    .line 1024
    const/16 v4, 0xa

    .line 1025
    .line 1026
    invoke-direct {v1, v0, v4}, Ljfm;-><init>(Ljava/lang/Object;I)V

    .line 1027
    .line 1028
    .line 1029
    invoke-virtual {v9, v1}, Lgtj;->k(Lwsj;)V

    .line 1030
    .line 1031
    .line 1032
    const v1, 0x7f140426

    .line 1033
    .line 1034
    .line 1035
    invoke-virtual {v9, v1}, Lgtj;->c(I)V

    .line 1036
    .line 1037
    .line 1038
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->z:Lpnq;

    .line 1039
    .line 1040
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1041
    .line 1042
    .line 1043
    new-instance v4, Ljht;

    .line 1044
    .line 1045
    const/16 v10, 0xc

    .line 1046
    .line 1047
    invoke-direct {v4, v1, v10}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 1048
    .line 1049
    .line 1050
    iput-object v4, v9, Lgtj;->c:Ljava/util/function/Consumer;

    .line 1051
    .line 1052
    invoke-virtual {v9}, Lgtj;->a()Lgtk;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v1

    .line 1056
    invoke-virtual {v8, v1}, Lgto;->a(Lgtk;)Lorm;

    .line 1057
    .line 1058
    .line 1059
    move-result-object v8

    .line 1060
    new-instance v9, Lorv;

    .line 1061
    .line 1062
    invoke-direct {v9}, Lorv;-><init>()V

    .line 1063
    .line 1064
    .line 1065
    move-object v1, v0

    .line 1066
    new-instance v0, Ljlz;

    .line 1067
    .line 1068
    move-object v4, v7

    .line 1069
    const/4 v7, 0x1

    .line 1070
    invoke-direct/range {v0 .. v7}, Ljlz;-><init>(Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;Lozf;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/String;Lxqk;I)V

    .line 1071
    .line 1072
    .line 1073
    invoke-virtual {v9, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 1074
    .line 1075
    .line 1076
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->n:Ljava/util/concurrent/Executor;

    .line 1077
    .line 1078
    iput-object v0, v9, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 1079
    .line 1080
    invoke-virtual {v9}, Lorv;->a()Lorh;

    .line 1081
    .line 1082
    .line 1083
    move-result-object v0

    .line 1084
    invoke-virtual {v8, v0}, Lorm;->E(Lorh;)V

    .line 1085
    .line 1086
    .line 1087
    return-void

    .line 1088
    :pswitch_9
    move-object/from16 v1, p1

    .line 1089
    .line 1090
    check-cast v1, Lgoz;

    .line 1091
    .line 1092
    move-object/from16 v2, p2

    .line 1093
    .line 1094
    check-cast v2, Ljava/lang/Integer;

    .line 1095
    .line 1096
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 1097
    .line 1098
    .line 1099
    move-result v2

    .line 1100
    invoke-interface {v1}, Lgoz;->r()Ljava/lang/String;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v1

    .line 1104
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1105
    .line 1106
    .line 1107
    move-result v1

    .line 1108
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard"

    .line 1109
    .line 1110
    const-string v4, "EmoticonSimplifiedKeyboard.java"

    .line 1111
    .line 1112
    if-eqz v1, :cond_15

    .line 1113
    .line 1114
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->a:Lxhg;

    .line 1115
    .line 1116
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v0

    .line 1120
    check-cast v0, Lxhd;

    .line 1121
    .line 1122
    const/16 v1, 0x1e0

    .line 1123
    .line 1124
    invoke-interface {v0, v3, v8, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1125
    .line 1126
    .line 1127
    move-result-object v0

    .line 1128
    check-cast v0, Lxhd;

    .line 1129
    .line 1130
    const-string v1, "handleHeaderClick() : The selected emoticon category is empty"

    .line 1131
    .line 1132
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1133
    .line 1134
    .line 1135
    return-void

    .line 1136
    :cond_15
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1137
    .line 1138
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;

    .line 1139
    .line 1140
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->g:Lgor;

    .line 1141
    .line 1142
    if-eqz v1, :cond_19

    .line 1143
    .line 1144
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->j:Lgzz;

    .line 1145
    .line 1146
    if-eqz v1, :cond_17

    .line 1147
    .line 1148
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->i:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 1149
    .line 1150
    if-eqz v3, :cond_16

    .line 1151
    .line 1152
    invoke-virtual {v3}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 1153
    .line 1154
    .line 1155
    :cond_16
    invoke-virtual {v1, v2}, Lgzz;->c(I)I

    .line 1156
    .line 1157
    .line 1158
    move-result v1

    .line 1159
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->e:Landroid/support/v7/widget/GridLayoutManager;

    .line 1160
    .line 1161
    const/4 v6, 0x0

    .line 1162
    invoke-virtual {v3, v1, v6}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 1163
    .line 1164
    .line 1165
    :cond_17
    if-nez v2, :cond_18

    .line 1166
    .line 1167
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->F()V

    .line 1168
    .line 1169
    .line 1170
    const/4 v10, 0x0

    .line 1171
    goto :goto_8

    .line 1172
    :cond_18
    move v10, v2

    .line 1173
    :goto_8
    invoke-virtual {v0, v10, v12}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->H(II)V

    .line 1174
    .line 1175
    .line 1176
    return-void

    .line 1177
    :cond_19
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->a:Lxhg;

    .line 1178
    .line 1179
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v0

    .line 1183
    check-cast v0, Lxhd;

    .line 1184
    .line 1185
    const/16 v1, 0x1e6

    .line 1186
    .line 1187
    invoke-interface {v0, v3, v8, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1188
    .line 1189
    .line 1190
    move-result-object v0

    .line 1191
    check-cast v0, Lxhd;

    .line 1192
    .line 1193
    const-string v1, "handleHeaderClick() : View is null"

    .line 1194
    .line 1195
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1196
    .line 1197
    .line 1198
    return-void

    .line 1199
    :pswitch_a
    move-object/from16 v1, p1

    .line 1200
    .line 1201
    check-cast v1, Ljava/lang/Integer;

    .line 1202
    .line 1203
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 1204
    .line 1205
    .line 1206
    move-result v1

    .line 1207
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1208
    .line 1209
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;

    .line 1210
    .line 1211
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->z:Lpnq;

    .line 1212
    .line 1213
    move-object/from16 v4, p2

    .line 1214
    .line 1215
    check-cast v4, Ljava/lang/String;

    .line 1216
    .line 1217
    const/16 v5, -0x280a

    .line 1218
    .line 1219
    invoke-static {v5, v14}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1220
    .line 1221
    .line 1222
    move-result-object v5

    .line 1223
    invoke-interface {v2, v5}, Lpnq;->O(Lojj;)V

    .line 1224
    .line 1225
    .line 1226
    iget-object v5, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->h:Lorm;

    .line 1227
    .line 1228
    invoke-static {v5}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 1229
    .line 1230
    .line 1231
    iput-object v14, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->h:Lorm;

    .line 1232
    .line 1233
    new-instance v5, Lqey;

    .line 1234
    .line 1235
    const/16 v6, -0x272b

    .line 1236
    .line 1237
    sget-object v8, Lqex;->c:Lqex;

    .line 1238
    .line 1239
    invoke-direct {v5, v6, v8, v4, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1240
    .line 1241
    .line 1242
    invoke-static {v4}, Lkvl;->ak(Ljava/lang/String;)Ljava/lang/String;

    .line 1243
    .line 1244
    .line 1245
    move-result-object v3

    .line 1246
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->j:Lgzz;

    .line 1247
    .line 1248
    if-eqz v4, :cond_1a

    .line 1249
    .line 1250
    invoke-virtual {v4, v1}, Lgzz;->a(I)I

    .line 1251
    .line 1252
    .line 1253
    move-result v11

    .line 1254
    if-ltz v11, :cond_1b

    .line 1255
    .line 1256
    sget-object v1, Ljis;->a:Lwyx;

    .line 1257
    .line 1258
    check-cast v1, Lxed;

    .line 1259
    .line 1260
    iget v1, v1, Lxed;->d:I

    .line 1261
    .line 1262
    if-ge v11, v1, :cond_1b

    .line 1263
    .line 1264
    invoke-virtual {v0, v11}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->o(I)Ljava/lang/String;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v9

    .line 1268
    goto :goto_9

    .line 1269
    :cond_1a
    const/4 v11, -0x1

    .line 1270
    :cond_1b
    :goto_9
    invoke-interface {v2}, Lpnq;->D()Lqhw;

    .line 1271
    .line 1272
    .line 1273
    move-result-object v1

    .line 1274
    sget-object v4, Lojn;->a:Lojn;

    .line 1275
    .line 1276
    sget-object v6, Lxqp;->a:Lxqp;

    .line 1277
    .line 1278
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 1279
    .line 1280
    .line 1281
    move-result-object v6

    .line 1282
    invoke-virtual {v6}, Laawz;->O()V

    .line 1283
    .line 1284
    .line 1285
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 1286
    .line 1287
    check-cast v8, Lxqp;

    .line 1288
    .line 1289
    iput v7, v8, Lxqp;->c:I

    .line 1290
    .line 1291
    iget v7, v8, Lxqp;->b:I

    .line 1292
    .line 1293
    or-int/2addr v7, v15

    .line 1294
    iput v7, v8, Lxqp;->b:I

    .line 1295
    .line 1296
    sget-object v7, Lxqo;->b:Lxqo;

    .line 1297
    .line 1298
    invoke-virtual {v6}, Laawz;->O()V

    .line 1299
    .line 1300
    .line 1301
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 1302
    .line 1303
    check-cast v8, Lxqp;

    .line 1304
    .line 1305
    iget v7, v7, Lxqo;->w:I

    .line 1306
    .line 1307
    iput v7, v8, Lxqp;->d:I

    .line 1308
    .line 1309
    iget v7, v8, Lxqp;->b:I

    .line 1310
    .line 1311
    or-int/lit8 v7, v7, 0x2

    .line 1312
    .line 1313
    iput v7, v8, Lxqp;->b:I

    .line 1314
    .line 1315
    sget-object v7, Lxql;->a:Lxql;

    .line 1316
    .line 1317
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v7

    .line 1321
    invoke-virtual {v7}, Laawz;->O()V

    .line 1322
    .line 1323
    .line 1324
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1325
    .line 1326
    check-cast v8, Lxql;

    .line 1327
    .line 1328
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1329
    .line 1330
    .line 1331
    iget v10, v8, Lxql;->b:I

    .line 1332
    .line 1333
    or-int/2addr v10, v15

    .line 1334
    iput v10, v8, Lxql;->b:I

    .line 1335
    .line 1336
    iput-object v9, v8, Lxql;->c:Ljava/lang/String;

    .line 1337
    .line 1338
    invoke-virtual {v7}, Laawz;->O()V

    .line 1339
    .line 1340
    .line 1341
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1342
    .line 1343
    check-cast v8, Lxql;

    .line 1344
    .line 1345
    iget v10, v8, Lxql;->b:I

    .line 1346
    .line 1347
    or-int/2addr v10, v13

    .line 1348
    iput v10, v8, Lxql;->b:I

    .line 1349
    .line 1350
    iput v11, v8, Lxql;->e:I

    .line 1351
    .line 1352
    invoke-virtual {v0, v9}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->G(Ljava/lang/String;)Z

    .line 1353
    .line 1354
    .line 1355
    move-result v8

    .line 1356
    if-eqz v8, :cond_1c

    .line 1357
    .line 1358
    sget-object v8, Lxqk;->b:Lxqk;

    .line 1359
    .line 1360
    goto :goto_a

    .line 1361
    :cond_1c
    sget-object v8, Lxqk;->a:Lxqk;

    .line 1362
    .line 1363
    :goto_a
    invoke-virtual {v7}, Laawz;->O()V

    .line 1364
    .line 1365
    .line 1366
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 1367
    .line 1368
    check-cast v9, Lxql;

    .line 1369
    .line 1370
    iget v8, v8, Lxqk;->t:I

    .line 1371
    .line 1372
    iput v8, v9, Lxql;->f:I

    .line 1373
    .line 1374
    iget v8, v9, Lxql;->b:I

    .line 1375
    .line 1376
    or-int/lit8 v8, v8, 0x8

    .line 1377
    .line 1378
    iput v8, v9, Lxql;->b:I

    .line 1379
    .line 1380
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1381
    .line 1382
    .line 1383
    move-result-object v7

    .line 1384
    check-cast v7, Lxql;

    .line 1385
    .line 1386
    invoke-virtual {v6}, Laawz;->O()V

    .line 1387
    .line 1388
    .line 1389
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 1390
    .line 1391
    check-cast v8, Lxqp;

    .line 1392
    .line 1393
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1394
    .line 1395
    .line 1396
    iput-object v7, v8, Lxqp;->f:Lxql;

    .line 1397
    .line 1398
    iget v7, v8, Lxqp;->b:I

    .line 1399
    .line 1400
    or-int/lit8 v7, v7, 0x8

    .line 1401
    .line 1402
    iput v7, v8, Lxqp;->b:I

    .line 1403
    .line 1404
    sget-object v7, Lxui;->a:Lxui;

    .line 1405
    .line 1406
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 1407
    .line 1408
    .line 1409
    move-result-object v7

    .line 1410
    invoke-virtual {v7}, Laawz;->O()V

    .line 1411
    .line 1412
    .line 1413
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 1414
    .line 1415
    check-cast v8, Lxui;

    .line 1416
    .line 1417
    move/from16 v9, v17

    .line 1418
    .line 1419
    iput v9, v8, Lxui;->c:I

    .line 1420
    .line 1421
    iget v9, v8, Lxui;->b:I

    .line 1422
    .line 1423
    or-int/2addr v9, v15

    .line 1424
    iput v9, v8, Lxui;->b:I

    .line 1425
    .line 1426
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1427
    .line 1428
    .line 1429
    move-result-object v7

    .line 1430
    check-cast v7, Lxui;

    .line 1431
    .line 1432
    invoke-virtual {v6}, Laawz;->O()V

    .line 1433
    .line 1434
    .line 1435
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 1436
    .line 1437
    check-cast v8, Lxqp;

    .line 1438
    .line 1439
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1440
    .line 1441
    .line 1442
    iput-object v7, v8, Lxqp;->m:Lxui;

    .line 1443
    .line 1444
    iget v7, v8, Lxqp;->b:I

    .line 1445
    .line 1446
    or-int/lit16 v7, v7, 0x800

    .line 1447
    .line 1448
    iput v7, v8, Lxqp;->b:I

    .line 1449
    .line 1450
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 1451
    .line 1452
    .line 1453
    move-result-object v6

    .line 1454
    const/4 v9, 0x2

    .line 1455
    new-array v7, v9, [Ljava/lang/Object;

    .line 1456
    .line 1457
    const/16 v23, 0x0

    .line 1458
    .line 1459
    aput-object v3, v7, v23

    .line 1460
    .line 1461
    aput-object v6, v7, v15

    .line 1462
    .line 1463
    invoke-interface {v1, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1464
    .line 1465
    .line 1466
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->b:Lgsv;

    .line 1467
    .line 1468
    invoke-virtual {v0, v3}, Lgsv;->b(Ljava/lang/String;)V

    .line 1469
    .line 1470
    .line 1471
    invoke-static {}, Lojj;->b()Lojj;

    .line 1472
    .line 1473
    .line 1474
    move-result-object v0

    .line 1475
    sget-object v1, Lqdz;->a:Lqdz;

    .line 1476
    .line 1477
    iput-object v1, v0, Lojj;->a:Lqdz;

    .line 1478
    .line 1479
    invoke-virtual {v0, v5}, Lojj;->o(Lqey;)V

    .line 1480
    .line 1481
    .line 1482
    new-instance v3, Lqgs;

    .line 1483
    .line 1484
    invoke-direct {v3}, Lqgs;-><init>()V

    .line 1485
    .line 1486
    .line 1487
    new-instance v4, Lqea;

    .line 1488
    .line 1489
    invoke-direct {v4}, Lqea;-><init>()V

    .line 1490
    .line 1491
    .line 1492
    iput-object v1, v4, Lqea;->a:Lqdz;

    .line 1493
    .line 1494
    new-array v1, v15, [Lqey;

    .line 1495
    .line 1496
    const/16 v23, 0x0

    .line 1497
    .line 1498
    aput-object v5, v1, v23

    .line 1499
    .line 1500
    invoke-virtual {v4, v1}, Lqea;->q([Lqey;)V

    .line 1501
    .line 1502
    .line 1503
    invoke-virtual {v4}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 1504
    .line 1505
    .line 1506
    move-result-object v1

    .line 1507
    invoke-virtual {v3, v1}, Lqgs;->v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 1508
    .line 1509
    .line 1510
    invoke-virtual {v3}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 1511
    .line 1512
    .line 1513
    move-result-object v1

    .line 1514
    iput-object v1, v0, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 1515
    .line 1516
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 1517
    .line 1518
    .line 1519
    move-result-wide v3

    .line 1520
    iput-wide v3, v0, Lojj;->j:J

    .line 1521
    .line 1522
    invoke-interface {v2, v0}, Lpnq;->O(Lojj;)V

    .line 1523
    .line 1524
    .line 1525
    return-void

    .line 1526
    :pswitch_b
    move-object/from16 v1, p1

    .line 1527
    .line 1528
    check-cast v1, Ljin;

    .line 1529
    .line 1530
    move-object/from16 v1, p2

    .line 1531
    .line 1532
    check-cast v1, Ljava/lang/Integer;

    .line 1533
    .line 1534
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 1535
    .line 1536
    .line 1537
    move-result v1

    .line 1538
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1539
    .line 1540
    const/4 v5, -0x1

    .line 1541
    if-eq v1, v5, :cond_1f

    .line 1542
    .line 1543
    move-object v2, v0

    .line 1544
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;

    .line 1545
    .line 1546
    iget v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k:I

    .line 1547
    .line 1548
    if-eq v1, v3, :cond_1f

    .line 1549
    .line 1550
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 1551
    .line 1552
    if-eqz v3, :cond_1e

    .line 1553
    .line 1554
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 1555
    .line 1556
    .line 1557
    move-result-object v3

    .line 1558
    if-eqz v3, :cond_1d

    .line 1559
    .line 1560
    iget v4, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k:I

    .line 1561
    .line 1562
    sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1563
    .line 1564
    invoke-virtual {v3, v4, v5}, Lreh;->M(ILjava/lang/Object;)V

    .line 1565
    .line 1566
    .line 1567
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1568
    .line 1569
    invoke-virtual {v3, v1, v4}, Lreh;->M(ILjava/lang/Object;)V

    .line 1570
    .line 1571
    .line 1572
    :cond_1d
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 1573
    .line 1574
    if-eqz v3, :cond_1e

    .line 1575
    .line 1576
    invoke-virtual {v3, v1}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 1577
    .line 1578
    .line 1579
    :cond_1e
    iput v1, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k:I

    .line 1580
    .line 1581
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->g:Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 1582
    .line 1583
    if-eqz v3, :cond_1f

    .line 1584
    .line 1585
    invoke-virtual {v2, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->l(I)Ljava/lang/String;

    .line 1586
    .line 1587
    .line 1588
    move-result-object v1

    .line 1589
    invoke-virtual {v2, v3, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->E(Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;Ljava/lang/String;)V

    .line 1590
    .line 1591
    .line 1592
    :cond_1f
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;

    .line 1593
    .line 1594
    iget v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k:I

    .line 1595
    .line 1596
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->l(I)Ljava/lang/String;

    .line 1597
    .line 1598
    .line 1599
    move-result-object v2

    .line 1600
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->e:Lqzm;

    .line 1601
    .line 1602
    const-string v4, "pref_key_emoticon_last_category_opened"

    .line 1603
    .line 1604
    invoke-virtual {v3, v4, v2}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 1605
    .line 1606
    .line 1607
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->d:Lqhw;

    .line 1608
    .line 1609
    sget-object v4, Lgyn;->B:Lgyn;

    .line 1610
    .line 1611
    sget-object v5, Lxqp;->a:Lxqp;

    .line 1612
    .line 1613
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 1614
    .line 1615
    .line 1616
    move-result-object v5

    .line 1617
    invoke-virtual {v5}, Laawz;->O()V

    .line 1618
    .line 1619
    .line 1620
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 1621
    .line 1622
    check-cast v6, Lxqp;

    .line 1623
    .line 1624
    iput v7, v6, Lxqp;->c:I

    .line 1625
    .line 1626
    iget v7, v6, Lxqp;->b:I

    .line 1627
    .line 1628
    or-int/2addr v7, v15

    .line 1629
    iput v7, v6, Lxqp;->b:I

    .line 1630
    .line 1631
    sget-object v6, Lxqo;->b:Lxqo;

    .line 1632
    .line 1633
    invoke-virtual {v5}, Laawz;->O()V

    .line 1634
    .line 1635
    .line 1636
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 1637
    .line 1638
    check-cast v7, Lxqp;

    .line 1639
    .line 1640
    iget v6, v6, Lxqo;->w:I

    .line 1641
    .line 1642
    iput v6, v7, Lxqp;->d:I

    .line 1643
    .line 1644
    iget v6, v7, Lxqp;->b:I

    .line 1645
    .line 1646
    const/16 v17, 0x2

    .line 1647
    .line 1648
    or-int/lit8 v6, v6, 0x2

    .line 1649
    .line 1650
    iput v6, v7, Lxqp;->b:I

    .line 1651
    .line 1652
    sget-object v6, Lxql;->a:Lxql;

    .line 1653
    .line 1654
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 1655
    .line 1656
    .line 1657
    move-result-object v6

    .line 1658
    invoke-virtual {v6}, Laawz;->O()V

    .line 1659
    .line 1660
    .line 1661
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 1662
    .line 1663
    check-cast v7, Lxql;

    .line 1664
    .line 1665
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1666
    .line 1667
    .line 1668
    iget v8, v7, Lxql;->b:I

    .line 1669
    .line 1670
    or-int/2addr v8, v15

    .line 1671
    iput v8, v7, Lxql;->b:I

    .line 1672
    .line 1673
    iput-object v2, v7, Lxql;->c:Ljava/lang/String;

    .line 1674
    .line 1675
    invoke-virtual {v6}, Laawz;->O()V

    .line 1676
    .line 1677
    .line 1678
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 1679
    .line 1680
    check-cast v7, Lxql;

    .line 1681
    .line 1682
    const/4 v9, 0x2

    .line 1683
    iput v9, v7, Lxql;->d:I

    .line 1684
    .line 1685
    iget v8, v7, Lxql;->b:I

    .line 1686
    .line 1687
    or-int/2addr v8, v9

    .line 1688
    iput v8, v7, Lxql;->b:I

    .line 1689
    .line 1690
    invoke-virtual {v6}, Laawz;->O()V

    .line 1691
    .line 1692
    .line 1693
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 1694
    .line 1695
    check-cast v7, Lxql;

    .line 1696
    .line 1697
    iget v8, v7, Lxql;->b:I

    .line 1698
    .line 1699
    or-int/2addr v8, v13

    .line 1700
    iput v8, v7, Lxql;->b:I

    .line 1701
    .line 1702
    iput v1, v7, Lxql;->e:I

    .line 1703
    .line 1704
    invoke-virtual {v0, v2}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->F(Ljava/lang/String;)Z

    .line 1705
    .line 1706
    .line 1707
    move-result v0

    .line 1708
    if-eqz v0, :cond_20

    .line 1709
    .line 1710
    sget-object v0, Lxqk;->b:Lxqk;

    .line 1711
    .line 1712
    goto :goto_b

    .line 1713
    :cond_20
    sget-object v0, Lxqk;->a:Lxqk;

    .line 1714
    .line 1715
    :goto_b
    invoke-virtual {v6}, Laawz;->O()V

    .line 1716
    .line 1717
    .line 1718
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 1719
    .line 1720
    check-cast v1, Lxql;

    .line 1721
    .line 1722
    iget v0, v0, Lxqk;->t:I

    .line 1723
    .line 1724
    iput v0, v1, Lxql;->f:I

    .line 1725
    .line 1726
    iget v0, v1, Lxql;->b:I

    .line 1727
    .line 1728
    or-int/lit8 v0, v0, 0x8

    .line 1729
    .line 1730
    iput v0, v1, Lxql;->b:I

    .line 1731
    .line 1732
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 1733
    .line 1734
    .line 1735
    move-result-object v0

    .line 1736
    check-cast v0, Lxql;

    .line 1737
    .line 1738
    invoke-virtual {v5}, Laawz;->O()V

    .line 1739
    .line 1740
    .line 1741
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 1742
    .line 1743
    check-cast v1, Lxqp;

    .line 1744
    .line 1745
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1746
    .line 1747
    .line 1748
    iput-object v0, v1, Lxqp;->f:Lxql;

    .line 1749
    .line 1750
    iget v0, v1, Lxqp;->b:I

    .line 1751
    .line 1752
    or-int/lit8 v0, v0, 0x8

    .line 1753
    .line 1754
    iput v0, v1, Lxqp;->b:I

    .line 1755
    .line 1756
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 1757
    .line 1758
    .line 1759
    move-result-object v0

    .line 1760
    new-array v1, v15, [Ljava/lang/Object;

    .line 1761
    .line 1762
    const/16 v23, 0x0

    .line 1763
    .line 1764
    aput-object v0, v1, v23

    .line 1765
    .line 1766
    invoke-interface {v3, v4, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1767
    .line 1768
    .line 1769
    return-void

    .line 1770
    :pswitch_c
    move-object/from16 v1, p1

    .line 1771
    .line 1772
    check-cast v1, Lpnp;

    .line 1773
    .line 1774
    move-object/from16 v2, p2

    .line 1775
    .line 1776
    check-cast v2, Lqge;

    .line 1777
    .line 1778
    if-eqz v1, :cond_25

    .line 1779
    .line 1780
    sget-object v1, Lhab;->b:Lqge;

    .line 1781
    .line 1782
    if-ne v2, v1, :cond_25

    .line 1783
    .line 1784
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1785
    .line 1786
    move-object v1, v0

    .line 1787
    check-cast v1, Ljhc;

    .line 1788
    .line 1789
    iput-boolean v15, v1, Ljhc;->q:Z

    .line 1790
    .line 1791
    move-object v4, v0

    .line 1792
    check-cast v4, Lhec;

    .line 1793
    .line 1794
    iget-boolean v5, v4, Lhec;->k:Z

    .line 1795
    .line 1796
    if-eqz v5, :cond_25

    .line 1797
    .line 1798
    check-cast v0, Lizj;

    .line 1799
    .line 1800
    invoke-virtual {v0}, Lizj;->ap()V

    .line 1801
    .line 1802
    .line 1803
    iget-object v0, v1, Ljhc;->n:Ljava/lang/String;

    .line 1804
    .line 1805
    invoke-static {v0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 1806
    .line 1807
    .line 1808
    move-result-object v0

    .line 1809
    const-string v1, "query"

    .line 1810
    .line 1811
    sget-object v5, Lojw;->c:Lojw;

    .line 1812
    .line 1813
    const-string v6, "activation_source"

    .line 1814
    .line 1815
    invoke-static {v1, v0, v6, v5}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 1816
    .line 1817
    .line 1818
    move-result-object v0

    .line 1819
    invoke-virtual {v4}, Lhec;->E()Lpnq;

    .line 1820
    .line 1821
    .line 1822
    move-result-object v1

    .line 1823
    new-instance v4, Lqey;

    .line 1824
    .line 1825
    new-instance v5, Lqgf;

    .line 1826
    .line 1827
    invoke-direct {v5, v2, v0}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 1828
    .line 1829
    .line 1830
    const/16 v0, -0x2778

    .line 1831
    .line 1832
    invoke-direct {v4, v0, v14, v5, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1833
    .line 1834
    .line 1835
    invoke-static {v4}, Lojj;->d(Lqey;)Lojj;

    .line 1836
    .line 1837
    .line 1838
    move-result-object v0

    .line 1839
    invoke-interface {v1, v0}, Lpnq;->O(Lojj;)V

    .line 1840
    .line 1841
    .line 1842
    return-void

    .line 1843
    :pswitch_d
    move-object/from16 v1, p1

    .line 1844
    .line 1845
    check-cast v1, Lywt;

    .line 1846
    .line 1847
    move-object/from16 v2, p2

    .line 1848
    .line 1849
    check-cast v2, Lxad;

    .line 1850
    .line 1851
    invoke-virtual {v2}, Lxad;->g()Lxaf;

    .line 1852
    .line 1853
    .line 1854
    move-result-object v2

    .line 1855
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1856
    .line 1857
    check-cast v0, Lwza;

    .line 1858
    .line 1859
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1860
    .line 1861
    .line 1862
    return-void

    .line 1863
    :pswitch_e
    move-object/from16 v1, p1

    .line 1864
    .line 1865
    check-cast v1, Ljava/lang/Class;

    .line 1866
    .line 1867
    move-object/from16 v1, p2

    .line 1868
    .line 1869
    check-cast v1, Ljava/lang/Boolean;

    .line 1870
    .line 1871
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1872
    .line 1873
    .line 1874
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1875
    .line 1876
    check-cast v0, Lijd;

    .line 1877
    .line 1878
    iput-object v14, v0, Lijd;->a:Lijc;

    .line 1879
    .line 1880
    iget-object v0, v0, Lijd;->c:Lqkx;

    .line 1881
    .line 1882
    if-eqz v0, :cond_25

    .line 1883
    .line 1884
    invoke-virtual {v0}, Lqkx;->c()V

    .line 1885
    .line 1886
    .line 1887
    return-void

    .line 1888
    :pswitch_f
    move-object/from16 v1, p1

    .line 1889
    .line 1890
    check-cast v1, Lovd;

    .line 1891
    .line 1892
    move-object/from16 v2, p2

    .line 1893
    .line 1894
    check-cast v2, Ljava/lang/Integer;

    .line 1895
    .line 1896
    iget-boolean v3, v1, Lovd;->d:Z

    .line 1897
    .line 1898
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 1899
    .line 1900
    check-cast v0, Liaq;

    .line 1901
    .line 1902
    iput-object v2, v0, Liaq;->H:Ljava/lang/Integer;

    .line 1903
    .line 1904
    sget-object v5, Louz;->l:Louz;

    .line 1905
    .line 1906
    invoke-virtual {v0, v3, v15}, Liaq;->h(ZZ)Ljava/lang/String;

    .line 1907
    .line 1908
    .line 1909
    move-result-object v6

    .line 1910
    move/from16 v8, v16

    .line 1911
    .line 1912
    new-array v8, v8, [Ljava/lang/Object;

    .line 1913
    .line 1914
    aput-object v6, v8, v15

    .line 1915
    .line 1916
    invoke-virtual {v0}, Liaq;->b()Lrmc;

    .line 1917
    .line 1918
    .line 1919
    move-result-object v6

    .line 1920
    const/16 v17, 0x2

    .line 1921
    .line 1922
    aput-object v6, v8, v17

    .line 1923
    .line 1924
    invoke-virtual {v0}, Liaq;->L()Z

    .line 1925
    .line 1926
    .line 1927
    move-result v6

    .line 1928
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1929
    .line 1930
    .line 1931
    move-result-object v6

    .line 1932
    aput-object v6, v8, v12

    .line 1933
    .line 1934
    invoke-virtual {v0}, Liaq;->K()Z

    .line 1935
    .line 1936
    .line 1937
    move-result v6

    .line 1938
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1939
    .line 1940
    .line 1941
    move-result-object v6

    .line 1942
    aput-object v6, v8, v13

    .line 1943
    .line 1944
    invoke-virtual {v0}, Liaq;->e()Ljava/lang/String;

    .line 1945
    .line 1946
    .line 1947
    move-result-object v6

    .line 1948
    aput-object v6, v8, v7

    .line 1949
    .line 1950
    iget-object v6, v0, Liaq;->G:Lwyx;

    .line 1951
    .line 1952
    check-cast v6, Lxed;

    .line 1953
    .line 1954
    iget v6, v6, Lxed;->d:I

    .line 1955
    .line 1956
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1957
    .line 1958
    .line 1959
    move-result-object v6

    .line 1960
    const/16 v23, 0x0

    .line 1961
    .line 1962
    aput-object v1, v8, v23

    .line 1963
    .line 1964
    aput-object v2, v8, v4

    .line 1965
    .line 1966
    const/4 v2, 0x7

    .line 1967
    aput-object v6, v8, v2

    .line 1968
    .line 1969
    iget-object v2, v0, Liaq;->f:Lqhw;

    .line 1970
    .line 1971
    invoke-interface {v2, v5, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1972
    .line 1973
    .line 1974
    iget-object v2, v1, Lovd;->c:Lj$/util/Optional;

    .line 1975
    .line 1976
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 1977
    .line 1978
    .line 1979
    move-result v4

    .line 1980
    if-eqz v4, :cond_21

    .line 1981
    .line 1982
    iget-object v4, v0, Liaq;->W:Lycb;

    .line 1983
    .line 1984
    invoke-static {v4}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 1985
    .line 1986
    .line 1987
    iput-object v14, v0, Liaq;->W:Lycb;

    .line 1988
    .line 1989
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1990
    .line 1991
    .line 1992
    move-result-object v26

    .line 1993
    iget-object v2, v1, Lovd;->a:Ljava/lang/String;

    .line 1994
    .line 1995
    sget-object v27, Lian;->e:Lian;

    .line 1996
    .line 1997
    sget-object v31, Lxtv;->b:Lxtv;

    .line 1998
    .line 1999
    sget-object v33, Lxru;->b:Lxru;

    .line 2000
    .line 2001
    const/16 v29, 0x0

    .line 2002
    .line 2003
    const/16 v30, 0x0

    .line 2004
    .line 2005
    const-string v25, ""

    .line 2006
    .line 2007
    move-object/from16 v24, v0

    .line 2008
    .line 2009
    move-object/from16 v28, v2

    .line 2010
    .line 2011
    move/from16 v32, v3

    .line 2012
    .line 2013
    invoke-virtual/range {v24 .. v33}, Liaq;->H(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;)V

    .line 2014
    .line 2015
    .line 2016
    iget-object v0, v0, Liaq;->ac:Lhzh;

    .line 2017
    .line 2018
    if-eqz v0, :cond_25

    .line 2019
    .line 2020
    invoke-virtual {v0, v1}, Lhzh;->r(Lovd;)V

    .line 2021
    .line 2022
    .line 2023
    return-void

    .line 2024
    :cond_21
    move v2, v3

    .line 2025
    iget-object v3, v1, Lovd;->b:Lj$/util/Optional;

    .line 2026
    .line 2027
    iget-object v4, v1, Lovd;->a:Ljava/lang/String;

    .line 2028
    .line 2029
    invoke-virtual {v3, v4}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2030
    .line 2031
    .line 2032
    move-result-object v3

    .line 2033
    check-cast v3, Ljava/lang/String;

    .line 2034
    .line 2035
    invoke-virtual {v0, v3}, Liaq;->c(Ljava/lang/String;)Lycb;

    .line 2036
    .line 2037
    .line 2038
    move-result-object v3

    .line 2039
    new-instance v4, Lqxr;

    .line 2040
    .line 2041
    invoke-direct {v4, v0, v1, v2, v15}, Lqxr;-><init>(Liaq;Lovd;ZI)V

    .line 2042
    .line 2043
    .line 2044
    invoke-virtual {v0, v3, v4}, Liaq;->u(Lycb;Ljava/util/function/Consumer;)V

    .line 2045
    .line 2046
    .line 2047
    return-void

    .line 2048
    :pswitch_10
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 2049
    .line 2050
    check-cast v0, Lgor;

    .line 2051
    .line 2052
    iget-object v1, v0, Lgor;->a:Ljava/util/function/BiConsumer;

    .line 2053
    .line 2054
    move-object/from16 v2, p1

    .line 2055
    .line 2056
    check-cast v2, Lgou;

    .line 2057
    .line 2058
    move-object/from16 v3, p2

    .line 2059
    .line 2060
    check-cast v3, Ljava/lang/Integer;

    .line 2061
    .line 2062
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2063
    .line 2064
    .line 2065
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 2066
    .line 2067
    .line 2068
    move-result v1

    .line 2069
    invoke-virtual {v0, v1}, Lgor;->e(I)V

    .line 2070
    .line 2071
    .line 2072
    goto :goto_e

    .line 2073
    :pswitch_11
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 2074
    .line 2075
    check-cast v0, Lgor;

    .line 2076
    .line 2077
    iget-object v1, v0, Lgor;->a:Ljava/util/function/BiConsumer;

    .line 2078
    .line 2079
    move-object/from16 v2, p1

    .line 2080
    .line 2081
    check-cast v2, Lgow;

    .line 2082
    .line 2083
    move-object/from16 v3, p2

    .line 2084
    .line 2085
    check-cast v3, Ljava/lang/Integer;

    .line 2086
    .line 2087
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2088
    .line 2089
    .line 2090
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 2091
    .line 2092
    .line 2093
    move-result v1

    .line 2094
    invoke-virtual {v0, v1}, Lgor;->e(I)V

    .line 2095
    .line 2096
    .line 2097
    goto :goto_e

    .line 2098
    :pswitch_12
    move-object/from16 v1, p1

    .line 2099
    .line 2100
    check-cast v1, Ljava/lang/CharSequence;

    .line 2101
    .line 2102
    move-object/from16 v2, p2

    .line 2103
    .line 2104
    check-cast v2, Landroid/util/Range;

    .line 2105
    .line 2106
    sget-object v3, Lfgp;->a:Lxhg;

    .line 2107
    .line 2108
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 2109
    .line 2110
    if-eqz v0, :cond_25

    .line 2111
    .line 2112
    sget-object v3, Lfhh;->f:Lfhh;

    .line 2113
    .line 2114
    const/4 v9, 0x2

    .line 2115
    new-array v4, v9, [Ljava/lang/Object;

    .line 2116
    .line 2117
    const/16 v23, 0x0

    .line 2118
    .line 2119
    aput-object v1, v4, v23

    .line 2120
    .line 2121
    aput-object v2, v4, v15

    .line 2122
    .line 2123
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 2124
    .line 2125
    .line 2126
    goto :goto_e

    .line 2127
    :pswitch_13
    iget-object v0, v0, Lgoq;->a:Ljava/lang/Object;

    .line 2128
    .line 2129
    check-cast v0, Lgor;

    .line 2130
    .line 2131
    iget-object v1, v0, Lgor;->a:Ljava/util/function/BiConsumer;

    .line 2132
    .line 2133
    move-object/from16 v2, p1

    .line 2134
    .line 2135
    check-cast v2, Lgox;

    .line 2136
    .line 2137
    move-object/from16 v3, p2

    .line 2138
    .line 2139
    check-cast v3, Ljava/lang/Integer;

    .line 2140
    .line 2141
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2142
    .line 2143
    .line 2144
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 2145
    .line 2146
    .line 2147
    move-result v1

    .line 2148
    invoke-virtual {v0, v1}, Lgor;->e(I)V

    .line 2149
    .line 2150
    .line 2151
    goto :goto_e

    .line 2152
    :cond_22
    :goto_c
    iget-object v3, v0, Ljmo;->g:Lqhw;

    .line 2153
    .line 2154
    sget-object v4, Lgyn;->c:Lgyn;

    .line 2155
    .line 2156
    iget-object v0, v0, Ljmo;->x:Landroid/view/inputmethod/EditorInfo;

    .line 2157
    .line 2158
    if-nez v0, :cond_23

    .line 2159
    .line 2160
    move-object v0, v9

    .line 2161
    goto :goto_d

    .line 2162
    :cond_23
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 2163
    .line 2164
    :goto_d
    invoke-virtual {v1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 2165
    .line 2166
    .line 2167
    move-result-object v1

    .line 2168
    if-eqz v14, :cond_24

    .line 2169
    .line 2170
    iget-object v9, v14, Lskw;->n:Ljava/lang/String;

    .line 2171
    .line 2172
    :cond_24
    new-array v5, v13, [Ljava/lang/Object;

    .line 2173
    .line 2174
    const/16 v23, 0x0

    .line 2175
    .line 2176
    aput-object v2, v5, v23

    .line 2177
    .line 2178
    aput-object v0, v5, v15

    .line 2179
    .line 2180
    const/16 v17, 0x2

    .line 2181
    .line 2182
    aput-object v1, v5, v17

    .line 2183
    .line 2184
    aput-object v9, v5, v12

    .line 2185
    .line 2186
    invoke-interface {v3, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 2187
    .line 2188
    .line 2189
    :cond_25
    :goto_e
    return-void

    .line 2190
    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 1

    .line 1
    iget v0, p0, Lgoq;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
