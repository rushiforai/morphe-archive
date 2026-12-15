.class public final synthetic Ljht;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljht;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljht;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ljht;->$cid:I

    .line 4
    .line 5
    const v2, 0x7fffffff

    .line 6
    .line 7
    .line 8
    const/16 v3, -0x272b

    .line 9
    .line 10
    const-string v4, "onActivate"

    .line 11
    .line 12
    const/4 v5, -0x1

    .line 13
    const/16 v6, -0x280a

    .line 14
    .line 15
    const/16 v7, 0x1c

    .line 16
    .line 17
    const/4 v8, 0x5

    .line 18
    const/16 v9, 0x8

    .line 19
    .line 20
    const/4 v10, 0x0

    .line 21
    const/4 v11, 0x4

    .line 22
    const/4 v12, 0x2

    .line 23
    const/4 v13, 0x0

    .line 24
    const/4 v14, 0x1

    .line 25
    packed-switch v1, :pswitch_data_0

    .line 26
    .line 27
    .line 28
    move-object/from16 v1, p1

    .line 29
    .line 30
    check-cast v1, Lojj;

    .line 31
    .line 32
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 35
    .line 36
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->hj(Lojj;)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_0
    move-object/from16 v1, p1

    .line 41
    .line 42
    check-cast v1, Lojj;

    .line 43
    .line 44
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_1
    move-object/from16 v1, p1

    .line 51
    .line 52
    check-cast v1, Lwyx;

    .line 53
    .line 54
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Ljmo;

    .line 57
    .line 58
    iput-object v1, v0, Ljmo;->o:Lwyx;

    .line 59
    .line 60
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    new-instance v3, Lipi;

    .line 65
    .line 66
    const/16 v4, 0x12

    .line 67
    .line 68
    invoke-direct {v3, v4}, Lipi;-><init>(I)V

    .line 69
    .line 70
    .line 71
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    if-eqz v2, :cond_0

    .line 76
    .line 77
    iget-object v2, v0, Ljmo;->g:Lqhw;

    .line 78
    .line 79
    sget-object v3, Lgyn;->b:Lgyn;

    .line 80
    .line 81
    new-array v4, v13, [Ljava/lang/Object;

    .line 82
    .line 83
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    :cond_0
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    new-instance v2, Lipi;

    .line 91
    .line 92
    const/16 v3, 0x13

    .line 93
    .line 94
    invoke-direct {v2, v3}, Lipi;-><init>(I)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    if-eqz v1, :cond_1

    .line 102
    .line 103
    iget-object v1, v0, Ljmo;->g:Lqhw;

    .line 104
    .line 105
    sget-object v2, Lgyn;->C:Lgyn;

    .line 106
    .line 107
    sget-object v3, Lxqp;->a:Lxqp;

    .line 108
    .line 109
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    invoke-virtual {v3}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast v4, Lxqp;

    .line 119
    .line 120
    iput v12, v4, Lxqp;->c:I

    .line 121
    .line 122
    iget v5, v4, Lxqp;->b:I

    .line 123
    .line 124
    or-int/2addr v5, v14

    .line 125
    iput v5, v4, Lxqp;->b:I

    .line 126
    .line 127
    sget-object v4, Lxrk;->a:Lxrk;

    .line 128
    .line 129
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    invoke-virtual {v4}, Laawz;->O()V

    .line 134
    .line 135
    .line 136
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 137
    .line 138
    check-cast v5, Lxrk;

    .line 139
    .line 140
    iput v7, v5, Lxrk;->d:I

    .line 141
    .line 142
    iget v6, v5, Lxrk;->b:I

    .line 143
    .line 144
    or-int/2addr v6, v12

    .line 145
    iput v6, v5, Lxrk;->b:I

    .line 146
    .line 147
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    check-cast v4, Lxrk;

    .line 152
    .line 153
    invoke-virtual {v3, v4}, Laawz;->bm(Lxrk;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 157
    .line 158
    .line 159
    move-result-object v3

    .line 160
    new-array v4, v14, [Ljava/lang/Object;

    .line 161
    .line 162
    aput-object v3, v4, v13

    .line 163
    .line 164
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    :cond_1
    invoke-virtual {v0}, Ljmo;->j()V

    .line 168
    .line 169
    .line 170
    sget-object v1, Lnev;->a:Lnev;

    .line 171
    .line 172
    invoke-virtual {v0, v1}, Ljmo;->u(Lnev;)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v0}, Ljmo;->A()Z

    .line 176
    .line 177
    .line 178
    move-result v1

    .line 179
    if-eqz v1, :cond_2

    .line 180
    .line 181
    iget-object v1, v0, Ljmo;->u:Ljava/lang/String;

    .line 182
    .line 183
    iget-object v2, v0, Ljmo;->t:Lgqs;

    .line 184
    .line 185
    invoke-virtual {v0, v1, v2, v14}, Ljmo;->y(Ljava/lang/String;Lgqs;Z)V

    .line 186
    .line 187
    .line 188
    return-void

    .line 189
    :cond_2
    invoke-virtual {v0}, Ljmo;->x()V

    .line 190
    .line 191
    .line 192
    return-void

    .line 193
    :pswitch_2
    move-object/from16 v1, p1

    .line 194
    .line 195
    check-cast v1, Lojj;

    .line 196
    .line 197
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 198
    .line 199
    check-cast v0, Ljmo;

    .line 200
    .line 201
    iput-boolean v14, v0, Ljmo;->p:Z

    .line 202
    .line 203
    iget-object v0, v0, Ljmo;->c:Lpnq;

    .line 204
    .line 205
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_3
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard;->a:Lxhg;

    .line 210
    .line 211
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    const/16 v6, 0xf7

    .line 216
    .line 217
    const-string v7, "GifSearchKeyboard.java"

    .line 218
    .line 219
    const-string v3, "Error getting Tenor trending search terms."

    .line 220
    .line 221
    const-string v4, "com/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard"

    .line 222
    .line 223
    const-string v5, "fetchTrendingSearchTerm"

    .line 224
    .line 225
    move-object/from16 v2, p1

    .line 226
    .line 227
    invoke-static/range {v1 .. v7}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 228
    .line 229
    .line 230
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 231
    .line 232
    sget-object v1, Lxed;->a:Lwyx;

    .line 233
    .line 234
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard;

    .line 235
    .line 236
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard;->T(Ljava/util/List;)V

    .line 237
    .line 238
    .line 239
    return-void

    .line 240
    :pswitch_4
    move-object/from16 v1, p1

    .line 241
    .line 242
    check-cast v1, Lwyx;

    .line 243
    .line 244
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 245
    .line 246
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard;

    .line 247
    .line 248
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifSearchKeyboard;->T(Ljava/util/List;)V

    .line 249
    .line 250
    .line 251
    return-void

    .line 252
    :pswitch_5
    move-object/from16 v1, p1

    .line 253
    .line 254
    check-cast v1, Lwyx;

    .line 255
    .line 256
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 259
    .line 260
    iput-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->i:Lwyx;

    .line 261
    .line 262
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 263
    .line 264
    .line 265
    move-result v2

    .line 266
    move v3, v13

    .line 267
    move v4, v3

    .line 268
    move v5, v4

    .line 269
    :goto_0
    if-ge v3, v2, :cond_5

    .line 270
    .line 271
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v6

    .line 275
    check-cast v6, Lgqs;

    .line 276
    .line 277
    iget-object v6, v6, Lgqs;->b:Lxqk;

    .line 278
    .line 279
    sget-object v8, Lxqk;->c:Lxqk;

    .line 280
    .line 281
    if-ne v6, v8, :cond_3

    .line 282
    .line 283
    move v4, v14

    .line 284
    goto :goto_1

    .line 285
    :cond_3
    sget-object v8, Lxqk;->l:Lxqk;

    .line 286
    .line 287
    if-ne v6, v8, :cond_4

    .line 288
    .line 289
    move v5, v14

    .line 290
    :cond_4
    :goto_1
    add-int/lit8 v3, v3, 0x1

    .line 291
    .line 292
    goto :goto_0

    .line 293
    :cond_5
    if-eqz v4, :cond_6

    .line 294
    .line 295
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->b:Lqhw;

    .line 296
    .line 297
    sget-object v2, Lgyn;->b:Lgyn;

    .line 298
    .line 299
    new-array v3, v13, [Ljava/lang/Object;

    .line 300
    .line 301
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 302
    .line 303
    .line 304
    :cond_6
    if-eqz v5, :cond_7

    .line 305
    .line 306
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->b:Lqhw;

    .line 307
    .line 308
    sget-object v2, Lgyn;->C:Lgyn;

    .line 309
    .line 310
    sget-object v3, Lxqp;->a:Lxqp;

    .line 311
    .line 312
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 313
    .line 314
    .line 315
    move-result-object v3

    .line 316
    invoke-virtual {v3}, Laawz;->O()V

    .line 317
    .line 318
    .line 319
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 320
    .line 321
    check-cast v4, Lxqp;

    .line 322
    .line 323
    iput v12, v4, Lxqp;->c:I

    .line 324
    .line 325
    iget v5, v4, Lxqp;->b:I

    .line 326
    .line 327
    or-int/2addr v5, v14

    .line 328
    iput v5, v4, Lxqp;->b:I

    .line 329
    .line 330
    sget-object v4, Lxrk;->a:Lxrk;

    .line 331
    .line 332
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 333
    .line 334
    .line 335
    move-result-object v4

    .line 336
    invoke-virtual {v4}, Laawz;->O()V

    .line 337
    .line 338
    .line 339
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 340
    .line 341
    check-cast v5, Lxrk;

    .line 342
    .line 343
    iput v7, v5, Lxrk;->d:I

    .line 344
    .line 345
    iget v6, v5, Lxrk;->b:I

    .line 346
    .line 347
    or-int/2addr v6, v12

    .line 348
    iput v6, v5, Lxrk;->b:I

    .line 349
    .line 350
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 351
    .line 352
    .line 353
    move-result-object v4

    .line 354
    check-cast v4, Lxrk;

    .line 355
    .line 356
    invoke-virtual {v3, v4}, Laawz;->bm(Lxrk;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 360
    .line 361
    .line 362
    move-result-object v3

    .line 363
    new-array v4, v14, [Ljava/lang/Object;

    .line 364
    .line 365
    aput-object v3, v4, v13

    .line 366
    .line 367
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 368
    .line 369
    .line 370
    :cond_7
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->k()I

    .line 371
    .line 372
    .line 373
    move-result v1

    .line 374
    invoke-virtual {v0, v1, v12}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->O(II)V

    .line 375
    .line 376
    .line 377
    return-void

    .line 378
    :pswitch_6
    move-object/from16 v1, p1

    .line 379
    .line 380
    check-cast v1, Lojj;

    .line 381
    .line 382
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 383
    .line 384
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 385
    .line 386
    .line 387
    return-void

    .line 388
    :pswitch_7
    move-object/from16 v1, p1

    .line 389
    .line 390
    check-cast v1, Lojj;

    .line 391
    .line 392
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 393
    .line 394
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 395
    .line 396
    .line 397
    return-void

    .line 398
    :pswitch_8
    move-object/from16 v1, p1

    .line 399
    .line 400
    check-cast v1, Lwyx;

    .line 401
    .line 402
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 403
    .line 404
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 405
    .line 406
    iput-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->k:Lwyx;

    .line 407
    .line 408
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 409
    .line 410
    .line 411
    move-result-object v2

    .line 412
    new-instance v3, Lipi;

    .line 413
    .line 414
    const/16 v4, 0x10

    .line 415
    .line 416
    invoke-direct {v3, v4}, Lipi;-><init>(I)V

    .line 417
    .line 418
    .line 419
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 420
    .line 421
    .line 422
    move-result v2

    .line 423
    if-eqz v2, :cond_8

    .line 424
    .line 425
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->b:Lqhw;

    .line 426
    .line 427
    sget-object v3, Lgyn;->b:Lgyn;

    .line 428
    .line 429
    new-array v4, v13, [Ljava/lang/Object;

    .line 430
    .line 431
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 432
    .line 433
    .line 434
    :cond_8
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 435
    .line 436
    .line 437
    move-result-object v1

    .line 438
    new-instance v2, Lipi;

    .line 439
    .line 440
    const/16 v3, 0x11

    .line 441
    .line 442
    invoke-direct {v2, v3}, Lipi;-><init>(I)V

    .line 443
    .line 444
    .line 445
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 446
    .line 447
    .line 448
    move-result v1

    .line 449
    if-eqz v1, :cond_9

    .line 450
    .line 451
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->b:Lqhw;

    .line 452
    .line 453
    sget-object v2, Lgyn;->C:Lgyn;

    .line 454
    .line 455
    sget-object v3, Lxqp;->a:Lxqp;

    .line 456
    .line 457
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 458
    .line 459
    .line 460
    move-result-object v3

    .line 461
    invoke-virtual {v3}, Laawz;->O()V

    .line 462
    .line 463
    .line 464
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 465
    .line 466
    check-cast v4, Lxqp;

    .line 467
    .line 468
    iput v12, v4, Lxqp;->c:I

    .line 469
    .line 470
    iget v5, v4, Lxqp;->b:I

    .line 471
    .line 472
    or-int/2addr v5, v14

    .line 473
    iput v5, v4, Lxqp;->b:I

    .line 474
    .line 475
    sget-object v4, Lxrk;->a:Lxrk;

    .line 476
    .line 477
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 478
    .line 479
    .line 480
    move-result-object v4

    .line 481
    invoke-virtual {v4}, Laawz;->O()V

    .line 482
    .line 483
    .line 484
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 485
    .line 486
    check-cast v5, Lxrk;

    .line 487
    .line 488
    iput v7, v5, Lxrk;->d:I

    .line 489
    .line 490
    iget v6, v5, Lxrk;->b:I

    .line 491
    .line 492
    or-int/2addr v6, v12

    .line 493
    iput v6, v5, Lxrk;->b:I

    .line 494
    .line 495
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 496
    .line 497
    .line 498
    move-result-object v4

    .line 499
    check-cast v4, Lxrk;

    .line 500
    .line 501
    invoke-virtual {v3, v4}, Laawz;->bm(Lxrk;)V

    .line 502
    .line 503
    .line 504
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 505
    .line 506
    .line 507
    move-result-object v3

    .line 508
    new-array v4, v14, [Ljava/lang/Object;

    .line 509
    .line 510
    aput-object v3, v4, v13

    .line 511
    .line 512
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 513
    .line 514
    .line 515
    :cond_9
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->l()I

    .line 516
    .line 517
    .line 518
    move-result v1

    .line 519
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->P(I)V

    .line 520
    .line 521
    .line 522
    return-void

    .line 523
    :pswitch_9
    move-object/from16 v1, p1

    .line 524
    .line 525
    check-cast v1, Ljava/lang/Throwable;

    .line 526
    .line 527
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 528
    .line 529
    check-cast v0, Ljls;

    .line 530
    .line 531
    invoke-virtual {v0, v1}, Ljls;->g(Ljava/lang/Throwable;)V

    .line 532
    .line 533
    .line 534
    return-void

    .line 535
    :pswitch_a
    move-object/from16 v1, p1

    .line 536
    .line 537
    check-cast v1, Lwyx;

    .line 538
    .line 539
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 540
    .line 541
    check-cast v0, Ljls;

    .line 542
    .line 543
    iput-object v10, v0, Ljls;->b:Lorh;

    .line 544
    .line 545
    iget-object v2, v0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 546
    .line 547
    if-eqz v2, :cond_a

    .line 548
    .line 549
    invoke-virtual {v0, v2}, Ljls;->h(Landroid/support/v7/widget/RecyclerView;)Z

    .line 550
    .line 551
    .line 552
    move-result v2

    .line 553
    if-eqz v2, :cond_a

    .line 554
    .line 555
    move v13, v14

    .line 556
    :cond_a
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 557
    .line 558
    .line 559
    move-result v2

    .line 560
    if-eqz v2, :cond_c

    .line 561
    .line 562
    if-eqz v13, :cond_b

    .line 563
    .line 564
    invoke-virtual {v0}, Ljls;->f()V

    .line 565
    .line 566
    .line 567
    return-void

    .line 568
    :cond_b
    new-instance v1, Ljava/util/NoSuchElementException;

    .line 569
    .line 570
    invoke-direct {v1}, Ljava/util/NoSuchElementException;-><init>()V

    .line 571
    .line 572
    .line 573
    invoke-virtual {v0, v1}, Ljls;->g(Ljava/lang/Throwable;)V

    .line 574
    .line 575
    .line 576
    return-void

    .line 577
    :cond_c
    sget-object v2, Ljls;->a:Lxhg;

    .line 578
    .line 579
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 580
    .line 581
    .line 582
    move-result-object v2

    .line 583
    check-cast v2, Lxhd;

    .line 584
    .line 585
    const/16 v3, 0x9b

    .line 586
    .line 587
    const-string v4, "GifInfiniteScrollFetcher.java"

    .line 588
    .line 589
    const-string v5, "com/google/android/apps/inputmethod/libs/search/gif/GifInfiniteScrollFetcher"

    .line 590
    .line 591
    const-string v6, "onData"

    .line 592
    .line 593
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 594
    .line 595
    .line 596
    move-result-object v2

    .line 597
    check-cast v2, Lxhd;

    .line 598
    .line 599
    invoke-virtual {v1}, Lwyx;->size()I

    .line 600
    .line 601
    .line 602
    move-result v3

    .line 603
    const-string v4, "Fetched %d images"

    .line 604
    .line 605
    invoke-interface {v2, v4, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 606
    .line 607
    .line 608
    iget-object v2, v0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 609
    .line 610
    if-eqz v2, :cond_d

    .line 611
    .line 612
    iget-object v3, v0, Ljls;->e:Landroid/view/ViewGroup;

    .line 613
    .line 614
    if-eqz v3, :cond_d

    .line 615
    .line 616
    iget-object v4, v0, Ljls;->c:Ljlq;

    .line 617
    .line 618
    if-eqz v4, :cond_d

    .line 619
    .line 620
    invoke-interface {v4, v2, v3, v1}, Ljlq;->c(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;Lwyx;)V

    .line 621
    .line 622
    .line 623
    :cond_d
    invoke-virtual {v1}, Lwyx;->size()I

    .line 624
    .line 625
    .line 626
    move-result v1

    .line 627
    if-gt v1, v8, :cond_1e

    .line 628
    .line 629
    if-eqz v13, :cond_1e

    .line 630
    .line 631
    invoke-virtual {v0}, Ljls;->f()V

    .line 632
    .line 633
    .line 634
    return-void

    .line 635
    :pswitch_b
    move-object/from16 v1, p1

    .line 636
    .line 637
    check-cast v1, Lwyx;

    .line 638
    .line 639
    invoke-static {v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->k(Lwyx;)I

    .line 640
    .line 641
    .line 642
    move-result v2

    .line 643
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 644
    .line 645
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;

    .line 646
    .line 647
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->g:Lgor;

    .line 648
    .line 649
    const-string v5, "EmoticonSimplifiedKeyboard.java"

    .line 650
    .line 651
    const-string v6, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard"

    .line 652
    .line 653
    if-eqz v3, :cond_13

    .line 654
    .line 655
    iget-object v7, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->i:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 656
    .line 657
    if-eqz v7, :cond_13

    .line 658
    .line 659
    new-instance v4, Lwys;

    .line 660
    .line 661
    invoke-direct {v4, v11}, Lwym;-><init>(I)V

    .line 662
    .line 663
    .line 664
    new-instance v15, Lgow;

    .line 665
    .line 666
    invoke-virtual {v0, v13}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->o(I)Ljava/lang/String;

    .line 667
    .line 668
    .line 669
    move-result-object v16

    .line 670
    sget-object v17, Lgoy;->b:Lgoy;

    .line 671
    .line 672
    const/16 v19, 0x0

    .line 673
    .line 674
    const v20, 0x7f1404ff

    .line 675
    .line 676
    .line 677
    const v18, 0x7f0804ca

    .line 678
    .line 679
    .line 680
    invoke-direct/range {v15 .. v20}, Lgow;-><init>(Ljava/lang/String;Lgoy;ILjava/lang/String;I)V

    .line 681
    .line 682
    .line 683
    invoke-virtual {v4, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 684
    .line 685
    .line 686
    move v7, v14

    .line 687
    :goto_2
    sget-object v8, Ljis;->a:Lwyx;

    .line 688
    .line 689
    move-object v9, v8

    .line 690
    check-cast v9, Lxed;

    .line 691
    .line 692
    iget v9, v9, Lxed;->d:I

    .line 693
    .line 694
    if-ge v7, v9, :cond_e

    .line 695
    .line 696
    iget-object v9, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->y:Landroid/content/Context;

    .line 697
    .line 698
    invoke-virtual {v8, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 699
    .line 700
    .line 701
    move-result-object v8

    .line 702
    check-cast v8, Ljava/lang/Integer;

    .line 703
    .line 704
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 705
    .line 706
    .line 707
    move-result v8

    .line 708
    invoke-virtual {v9, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 709
    .line 710
    .line 711
    move-result-object v8

    .line 712
    iget-object v9, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->c:Ljava/util/Locale;

    .line 713
    .line 714
    invoke-virtual {v8, v9}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 715
    .line 716
    .line 717
    move-result-object v9

    .line 718
    invoke-virtual {v0, v8}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->E(Ljava/lang/String;)Ljava/lang/String;

    .line 719
    .line 720
    .line 721
    move-result-object v8

    .line 722
    new-instance v10, Lgox;

    .line 723
    .line 724
    invoke-virtual {v0, v7}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->o(I)Ljava/lang/String;

    .line 725
    .line 726
    .line 727
    move-result-object v15

    .line 728
    invoke-direct {v10, v15, v8, v9, v13}, Lgox;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 729
    .line 730
    .line 731
    invoke-virtual {v4, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 732
    .line 733
    .line 734
    add-int/lit8 v7, v7, 0x1

    .line 735
    .line 736
    goto :goto_2

    .line 737
    :cond_e
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 738
    .line 739
    .line 740
    move-result-object v4

    .line 741
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 742
    .line 743
    .line 744
    move-result-object v7

    .line 745
    sget-object v10, Lgpk;->b:Lgpk;

    .line 746
    .line 747
    invoke-virtual {v3, v4, v2, v7, v10}, Lgor;->f(Lwyx;ILj$/util/Optional;Lgpk;)V

    .line 748
    .line 749
    .line 750
    new-array v3, v9, [I

    .line 751
    .line 752
    new-instance v4, Lwys;

    .line 753
    .line 754
    invoke-direct {v4, v11}, Lwym;-><init>(I)V

    .line 755
    .line 756
    .line 757
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->l(Lwyx;)Lwyx;

    .line 758
    .line 759
    .line 760
    move-result-object v1

    .line 761
    invoke-virtual {v4, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 762
    .line 763
    .line 764
    check-cast v1, Lxed;

    .line 765
    .line 766
    iget v1, v1, Lxed;->d:I

    .line 767
    .line 768
    aput v1, v3, v13

    .line 769
    .line 770
    :goto_3
    if-ge v14, v9, :cond_11

    .line 771
    .line 772
    invoke-virtual {v0, v14}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->o(I)Ljava/lang/String;

    .line 773
    .line 774
    .line 775
    move-result-object v1

    .line 776
    new-instance v7, Lwys;

    .line 777
    .line 778
    invoke-direct {v7, v11}, Lwym;-><init>(I)V

    .line 779
    .line 780
    .line 781
    iget-object v10, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->y:Landroid/content/Context;

    .line 782
    .line 783
    new-instance v15, Ljiv;

    .line 784
    .line 785
    invoke-virtual {v8, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 786
    .line 787
    .line 788
    move-result-object v16

    .line 789
    check-cast v16, Ljava/lang/Integer;

    .line 790
    .line 791
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Integer;->intValue()I

    .line 792
    .line 793
    .line 794
    move-result v11

    .line 795
    invoke-virtual {v10, v11}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 796
    .line 797
    .line 798
    move-result-object v10

    .line 799
    invoke-virtual {v0, v10}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->E(Ljava/lang/String;)Ljava/lang/String;

    .line 800
    .line 801
    .line 802
    move-result-object v10

    .line 803
    invoke-direct {v15, v10}, Ljiv;-><init>(Ljava/lang/String;)V

    .line 804
    .line 805
    .line 806
    invoke-virtual {v7, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 807
    .line 808
    .line 809
    iget-object v10, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->f:Lwze;

    .line 810
    .line 811
    invoke-virtual {v10, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 812
    .line 813
    .line 814
    move-result-object v10

    .line 815
    check-cast v10, Lwyx;

    .line 816
    .line 817
    if-eqz v10, :cond_f

    .line 818
    .line 819
    invoke-virtual {v10}, Lwyx;->isEmpty()Z

    .line 820
    .line 821
    .line 822
    move-result v11

    .line 823
    if-nez v11, :cond_f

    .line 824
    .line 825
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 826
    .line 827
    .line 828
    move-result v1

    .line 829
    move v11, v13

    .line 830
    :goto_4
    if-ge v11, v1, :cond_10

    .line 831
    .line 832
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 833
    .line 834
    .line 835
    move-result-object v15

    .line 836
    check-cast v15, Ljava/lang/String;

    .line 837
    .line 838
    new-instance v12, Ljiw;

    .line 839
    .line 840
    invoke-direct {v12, v15}, Ljiw;-><init>(Ljava/lang/String;)V

    .line 841
    .line 842
    .line 843
    invoke-virtual {v7, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 844
    .line 845
    .line 846
    add-int/lit8 v11, v11, 0x1

    .line 847
    .line 848
    goto :goto_4

    .line 849
    :cond_f
    sget-object v10, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->a:Lxhg;

    .line 850
    .line 851
    invoke-virtual {v10}, Lxgw;->d()Lxhu;

    .line 852
    .line 853
    .line 854
    move-result-object v10

    .line 855
    check-cast v10, Lxhd;

    .line 856
    .line 857
    const-string v11, "buildCategoryItems"

    .line 858
    .line 859
    const/16 v12, 0x24c

    .line 860
    .line 861
    invoke-interface {v10, v6, v11, v12, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 862
    .line 863
    .line 864
    move-result-object v10

    .line 865
    check-cast v10, Lxhd;

    .line 866
    .line 867
    const-string v11, "Get empty content for category :%s"

    .line 868
    .line 869
    invoke-interface {v10, v11, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 870
    .line 871
    .line 872
    new-instance v1, Ljix;

    .line 873
    .line 874
    const-string v10, ""

    .line 875
    .line 876
    invoke-direct {v1, v10}, Ljix;-><init>(Ljava/lang/String;)V

    .line 877
    .line 878
    .line 879
    invoke-virtual {v7, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 880
    .line 881
    .line 882
    :cond_10
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 883
    .line 884
    .line 885
    move-result-object v1

    .line 886
    invoke-virtual {v4, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 887
    .line 888
    .line 889
    check-cast v1, Lxed;

    .line 890
    .line 891
    iget v1, v1, Lxed;->d:I

    .line 892
    .line 893
    aput v1, v3, v14

    .line 894
    .line 895
    add-int/lit8 v14, v14, 0x1

    .line 896
    .line 897
    const/4 v11, 0x4

    .line 898
    goto :goto_3

    .line 899
    :cond_11
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->d:Lreh;

    .line 900
    .line 901
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 902
    .line 903
    .line 904
    move-result-object v4

    .line 905
    invoke-virtual {v1, v4}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 906
    .line 907
    .line 908
    new-instance v1, Lgzz;

    .line 909
    .line 910
    invoke-direct {v1, v3}, Lgzz;-><init>([I)V

    .line 911
    .line 912
    .line 913
    iput-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->j:Lgzz;

    .line 914
    .line 915
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->j:Lgzz;

    .line 916
    .line 917
    if-eqz v1, :cond_12

    .line 918
    .line 919
    invoke-virtual {v1, v2}, Lgzz;->c(I)I

    .line 920
    .line 921
    .line 922
    move-result v1

    .line 923
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->e:Landroid/support/v7/widget/GridLayoutManager;

    .line 924
    .line 925
    invoke-virtual {v3, v1, v13}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 926
    .line 927
    .line 928
    :cond_12
    const/4 v1, 0x2

    .line 929
    invoke-virtual {v0, v2, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->H(II)V

    .line 930
    .line 931
    .line 932
    return-void

    .line 933
    :cond_13
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->a:Lxhg;

    .line 934
    .line 935
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 936
    .line 937
    .line 938
    move-result-object v0

    .line 939
    check-cast v0, Lxhd;

    .line 940
    .line 941
    const/16 v1, 0x120

    .line 942
    .line 943
    invoke-interface {v0, v6, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 944
    .line 945
    .line 946
    move-result-object v0

    .line 947
    check-cast v0, Lxhd;

    .line 948
    .line 949
    const-string v1, "Couldn\'t display emoticons because headerController or recyclerView was null."

    .line 950
    .line 951
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 952
    .line 953
    .line 954
    return-void

    .line 955
    :pswitch_c
    move-object/from16 v1, p1

    .line 956
    .line 957
    check-cast v1, Lojj;

    .line 958
    .line 959
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 960
    .line 961
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 962
    .line 963
    .line 964
    return-void

    .line 965
    :pswitch_d
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 966
    .line 967
    move-object/from16 v1, p1

    .line 968
    .line 969
    check-cast v1, Lwyx;

    .line 970
    .line 971
    move-object v2, v0

    .line 972
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;

    .line 973
    .line 974
    invoke-virtual {v2, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k(Lwyx;)I

    .line 975
    .line 976
    .line 977
    move-result v1

    .line 978
    iput v1, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k:I

    .line 979
    .line 980
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 981
    .line 982
    if-eqz v3, :cond_16

    .line 983
    .line 984
    new-instance v3, Lwys;

    .line 985
    .line 986
    const/4 v4, 0x4

    .line 987
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 988
    .line 989
    .line 990
    iget-object v4, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->y:Landroid/content/Context;

    .line 991
    .line 992
    sget-object v6, Ljis;->a:Lwyx;

    .line 993
    .line 994
    invoke-virtual {v6, v13}, Lwyx;->get(I)Ljava/lang/Object;

    .line 995
    .line 996
    .line 997
    move-result-object v7

    .line 998
    check-cast v7, Ljava/lang/Integer;

    .line 999
    .line 1000
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 1001
    .line 1002
    .line 1003
    move-result v7

    .line 1004
    invoke-virtual {v4, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1005
    .line 1006
    .line 1007
    move-result-object v7

    .line 1008
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1009
    .line 1010
    .line 1011
    new-instance v8, Ljij;

    .line 1012
    .line 1013
    invoke-direct {v8, v7}, Ljij;-><init>(Ljava/lang/String;)V

    .line 1014
    .line 1015
    .line 1016
    invoke-virtual {v3, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 1017
    .line 1018
    .line 1019
    move v7, v14

    .line 1020
    :goto_5
    move-object v8, v6

    .line 1021
    check-cast v8, Lxed;

    .line 1022
    .line 1023
    iget v8, v8, Lxed;->d:I

    .line 1024
    .line 1025
    if-ge v7, v8, :cond_14

    .line 1026
    .line 1027
    invoke-virtual {v6, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1028
    .line 1029
    .line 1030
    move-result-object v8

    .line 1031
    check-cast v8, Ljava/lang/Integer;

    .line 1032
    .line 1033
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 1034
    .line 1035
    .line 1036
    move-result v8

    .line 1037
    invoke-virtual {v4, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v8

    .line 1041
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1042
    .line 1043
    .line 1044
    new-instance v11, Ljii;

    .line 1045
    .line 1046
    invoke-direct {v11, v8}, Ljii;-><init>(Ljava/lang/String;)V

    .line 1047
    .line 1048
    .line 1049
    invoke-virtual {v3, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 1050
    .line 1051
    .line 1052
    add-int/lit8 v7, v7, 0x1

    .line 1053
    .line 1054
    goto :goto_5

    .line 1055
    :cond_14
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 1056
    .line 1057
    .line 1058
    move-result-object v3

    .line 1059
    iget-object v6, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 1060
    .line 1061
    if-eqz v6, :cond_15

    .line 1062
    .line 1063
    new-instance v7, Landroid/support/v7/widget/GridLayoutManager;

    .line 1064
    .line 1065
    invoke-direct {v7, v14, v10}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I[B)V

    .line 1066
    .line 1067
    .line 1068
    invoke-virtual {v6, v7}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 1069
    .line 1070
    .line 1071
    new-instance v7, Lwza;

    .line 1072
    .line 1073
    const/4 v8, 0x4

    .line 1074
    invoke-direct {v7, v8}, Lwza;-><init>(I)V

    .line 1075
    .line 1076
    .line 1077
    new-instance v8, Lgoq;

    .line 1078
    .line 1079
    invoke-direct {v8, v0, v9}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 1080
    .line 1081
    .line 1082
    new-instance v9, Ljje;

    .line 1083
    .line 1084
    invoke-direct {v9, v4, v8}, Ljje;-><init>(Landroid/content/Context;Ljava/util/function/BiConsumer;)V

    .line 1085
    .line 1086
    .line 1087
    new-instance v8, Lpqu;

    .line 1088
    .line 1089
    invoke-direct {v8}, Lpqu;-><init>()V

    .line 1090
    .line 1091
    .line 1092
    invoke-virtual {v8, v5}, Lpqu;->d(I)V

    .line 1093
    .line 1094
    .line 1095
    new-instance v5, Ljhi;

    .line 1096
    .line 1097
    const/16 v11, 0xc

    .line 1098
    .line 1099
    invoke-direct {v5, v11}, Ljhi;-><init>(I)V

    .line 1100
    .line 1101
    .line 1102
    invoke-virtual {v8, v5}, Lpqu;->g(Lwqz;)V

    .line 1103
    .line 1104
    .line 1105
    sget-object v5, Ljim;->b:Ljim;

    .line 1106
    .line 1107
    const v11, 0x7f0e0054

    .line 1108
    .line 1109
    .line 1110
    invoke-virtual {v8, v5, v11, v9}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 1111
    .line 1112
    .line 1113
    sget-object v5, Ljim;->a:Ljim;

    .line 1114
    .line 1115
    const v11, 0x7f0e0057

    .line 1116
    .line 1117
    .line 1118
    invoke-virtual {v8, v5, v11, v9}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 1119
    .line 1120
    .line 1121
    invoke-virtual {v8}, Lpqu;->b()Lrfc;

    .line 1122
    .line 1123
    .line 1124
    move-result-object v5

    .line 1125
    const-class v8, Ljin;

    .line 1126
    .line 1127
    invoke-virtual {v7, v8, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1128
    .line 1129
    .line 1130
    invoke-static {v7, v4, v10}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v4

    .line 1134
    invoke-virtual {v6, v4}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 1135
    .line 1136
    .line 1137
    iget-object v4, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 1138
    .line 1139
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 1140
    .line 1141
    .line 1142
    move-result-object v4

    .line 1143
    if-eqz v4, :cond_15

    .line 1144
    .line 1145
    invoke-virtual {v4, v3}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 1146
    .line 1147
    .line 1148
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1149
    .line 1150
    invoke-virtual {v4, v1, v3}, Lreh;->M(ILjava/lang/Object;)V

    .line 1151
    .line 1152
    .line 1153
    :cond_15
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 1154
    .line 1155
    if-eqz v3, :cond_17

    .line 1156
    .line 1157
    invoke-virtual {v3, v1}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 1158
    .line 1159
    .line 1160
    goto :goto_6

    .line 1161
    :cond_16
    sget-object v3, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->a:Lxhg;

    .line 1162
    .line 1163
    sget-object v5, Lood;->a:Lood;

    .line 1164
    .line 1165
    invoke-virtual {v3, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1166
    .line 1167
    .line 1168
    move-result-object v3

    .line 1169
    const/16 v5, 0x13a

    .line 1170
    .line 1171
    const-string v6, "EmoticonKeyboardTablet.java"

    .line 1172
    .line 1173
    const-string v7, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet"

    .line 1174
    .line 1175
    invoke-interface {v3, v7, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v3

    .line 1179
    check-cast v3, Lxhd;

    .line 1180
    .line 1181
    const-string v4, "Couldn\'t display header elements because controller was null."

    .line 1182
    .line 1183
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1184
    .line 1185
    .line 1186
    :cond_17
    :goto_6
    iget-object v3, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->g:Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 1187
    .line 1188
    if-eqz v3, :cond_1e

    .line 1189
    .line 1190
    iget-object v4, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 1191
    .line 1192
    if-eqz v4, :cond_1e

    .line 1193
    .line 1194
    iget-object v4, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->c:Ljjm;

    .line 1195
    .line 1196
    new-instance v5, Ljht;

    .line 1197
    .line 1198
    const/4 v8, 0x4

    .line 1199
    invoke-direct {v5, v0, v8}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 1200
    .line 1201
    .line 1202
    invoke-virtual {v3, v4, v5}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;->aK(Ljjm;Ljava/util/function/Consumer;)V

    .line 1203
    .line 1204
    .line 1205
    iget-object v0, v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->g:Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 1206
    .line 1207
    invoke-virtual {v2, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->l(I)Ljava/lang/String;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v1

    .line 1211
    invoke-virtual {v2, v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->E(Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;Ljava/lang/String;)V

    .line 1212
    .line 1213
    .line 1214
    return-void

    .line 1215
    :pswitch_e
    move-object/from16 v1, p1

    .line 1216
    .line 1217
    check-cast v1, Lojj;

    .line 1218
    .line 1219
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 1220
    .line 1221
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 1222
    .line 1223
    .line 1224
    return-void

    .line 1225
    :pswitch_f
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 1226
    .line 1227
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;

    .line 1228
    .line 1229
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->z:Lpnq;

    .line 1230
    .line 1231
    move-object/from16 v4, p1

    .line 1232
    .line 1233
    check-cast v4, Ljava/lang/String;

    .line 1234
    .line 1235
    invoke-static {v6, v10}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1236
    .line 1237
    .line 1238
    move-result-object v5

    .line 1239
    invoke-interface {v1, v5}, Lpnq;->O(Lojj;)V

    .line 1240
    .line 1241
    .line 1242
    iput-object v10, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->j:Lorm;

    .line 1243
    .line 1244
    invoke-static {v4}, Lkvl;->ak(Ljava/lang/String;)Ljava/lang/String;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v5

    .line 1248
    iget v6, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->k:I

    .line 1249
    .line 1250
    invoke-virtual {v0, v6}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->l(I)Ljava/lang/String;

    .line 1251
    .line 1252
    .line 1253
    move-result-object v7

    .line 1254
    invoke-interface {v1}, Lpnq;->D()Lqhw;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v10

    .line 1258
    sget-object v11, Lojn;->a:Lojn;

    .line 1259
    .line 1260
    sget-object v12, Lxqp;->a:Lxqp;

    .line 1261
    .line 1262
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 1263
    .line 1264
    .line 1265
    move-result-object v12

    .line 1266
    invoke-virtual {v12}, Laawz;->O()V

    .line 1267
    .line 1268
    .line 1269
    iget-object v15, v12, Laawz;->b:Laaxe;

    .line 1270
    .line 1271
    check-cast v15, Lxqp;

    .line 1272
    .line 1273
    iput v8, v15, Lxqp;->c:I

    .line 1274
    .line 1275
    iget v8, v15, Lxqp;->b:I

    .line 1276
    .line 1277
    or-int/2addr v8, v14

    .line 1278
    iput v8, v15, Lxqp;->b:I

    .line 1279
    .line 1280
    sget-object v8, Lxqo;->b:Lxqo;

    .line 1281
    .line 1282
    invoke-virtual {v12}, Laawz;->O()V

    .line 1283
    .line 1284
    .line 1285
    iget-object v15, v12, Laawz;->b:Laaxe;

    .line 1286
    .line 1287
    check-cast v15, Lxqp;

    .line 1288
    .line 1289
    iget v8, v8, Lxqo;->w:I

    .line 1290
    .line 1291
    iput v8, v15, Lxqp;->d:I

    .line 1292
    .line 1293
    iget v8, v15, Lxqp;->b:I

    .line 1294
    .line 1295
    const/16 v16, 0x2

    .line 1296
    .line 1297
    or-int/lit8 v8, v8, 0x2

    .line 1298
    .line 1299
    iput v8, v15, Lxqp;->b:I

    .line 1300
    .line 1301
    sget-object v8, Lxql;->a:Lxql;

    .line 1302
    .line 1303
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 1304
    .line 1305
    .line 1306
    move-result-object v8

    .line 1307
    invoke-virtual {v8}, Laawz;->O()V

    .line 1308
    .line 1309
    .line 1310
    iget-object v15, v8, Laawz;->b:Laaxe;

    .line 1311
    .line 1312
    check-cast v15, Lxql;

    .line 1313
    .line 1314
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1315
    .line 1316
    .line 1317
    move/from16 v18, v9

    .line 1318
    .line 1319
    iget v9, v15, Lxql;->b:I

    .line 1320
    .line 1321
    or-int/2addr v9, v14

    .line 1322
    iput v9, v15, Lxql;->b:I

    .line 1323
    .line 1324
    iput-object v7, v15, Lxql;->c:Ljava/lang/String;

    .line 1325
    .line 1326
    invoke-virtual {v8}, Laawz;->O()V

    .line 1327
    .line 1328
    .line 1329
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 1330
    .line 1331
    check-cast v9, Lxql;

    .line 1332
    .line 1333
    iget v15, v9, Lxql;->b:I

    .line 1334
    .line 1335
    const/16 v17, 0x4

    .line 1336
    .line 1337
    or-int/lit8 v15, v15, 0x4

    .line 1338
    .line 1339
    iput v15, v9, Lxql;->b:I

    .line 1340
    .line 1341
    iput v6, v9, Lxql;->e:I

    .line 1342
    .line 1343
    invoke-virtual {v0, v7}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->F(Ljava/lang/String;)Z

    .line 1344
    .line 1345
    .line 1346
    move-result v6

    .line 1347
    if-eqz v6, :cond_18

    .line 1348
    .line 1349
    sget-object v6, Lxqk;->b:Lxqk;

    .line 1350
    .line 1351
    goto :goto_7

    .line 1352
    :cond_18
    sget-object v6, Lxqk;->a:Lxqk;

    .line 1353
    .line 1354
    :goto_7
    invoke-virtual {v8}, Laawz;->O()V

    .line 1355
    .line 1356
    .line 1357
    iget-object v7, v8, Laawz;->b:Laaxe;

    .line 1358
    .line 1359
    check-cast v7, Lxql;

    .line 1360
    .line 1361
    iget v6, v6, Lxqk;->t:I

    .line 1362
    .line 1363
    iput v6, v7, Lxql;->f:I

    .line 1364
    .line 1365
    iget v6, v7, Lxql;->b:I

    .line 1366
    .line 1367
    or-int/lit8 v6, v6, 0x8

    .line 1368
    .line 1369
    iput v6, v7, Lxql;->b:I

    .line 1370
    .line 1371
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 1372
    .line 1373
    .line 1374
    move-result-object v6

    .line 1375
    check-cast v6, Lxql;

    .line 1376
    .line 1377
    invoke-virtual {v12}, Laawz;->O()V

    .line 1378
    .line 1379
    .line 1380
    iget-object v7, v12, Laawz;->b:Laaxe;

    .line 1381
    .line 1382
    check-cast v7, Lxqp;

    .line 1383
    .line 1384
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1385
    .line 1386
    .line 1387
    iput-object v6, v7, Lxqp;->f:Lxql;

    .line 1388
    .line 1389
    iget v6, v7, Lxqp;->b:I

    .line 1390
    .line 1391
    or-int/lit8 v6, v6, 0x8

    .line 1392
    .line 1393
    iput v6, v7, Lxqp;->b:I

    .line 1394
    .line 1395
    sget-object v6, Lxui;->a:Lxui;

    .line 1396
    .line 1397
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 1398
    .line 1399
    .line 1400
    move-result-object v6

    .line 1401
    invoke-virtual {v6}, Laawz;->O()V

    .line 1402
    .line 1403
    .line 1404
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 1405
    .line 1406
    check-cast v7, Lxui;

    .line 1407
    .line 1408
    const/4 v8, 0x2

    .line 1409
    iput v8, v7, Lxui;->c:I

    .line 1410
    .line 1411
    iget v8, v7, Lxui;->b:I

    .line 1412
    .line 1413
    or-int/2addr v8, v14

    .line 1414
    iput v8, v7, Lxui;->b:I

    .line 1415
    .line 1416
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 1417
    .line 1418
    .line 1419
    move-result-object v6

    .line 1420
    check-cast v6, Lxui;

    .line 1421
    .line 1422
    invoke-virtual {v12}, Laawz;->O()V

    .line 1423
    .line 1424
    .line 1425
    iget-object v7, v12, Laawz;->b:Laaxe;

    .line 1426
    .line 1427
    check-cast v7, Lxqp;

    .line 1428
    .line 1429
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1430
    .line 1431
    .line 1432
    iput-object v6, v7, Lxqp;->m:Lxui;

    .line 1433
    .line 1434
    iget v6, v7, Lxqp;->b:I

    .line 1435
    .line 1436
    or-int/lit16 v6, v6, 0x800

    .line 1437
    .line 1438
    iput v6, v7, Lxqp;->b:I

    .line 1439
    .line 1440
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 1441
    .line 1442
    .line 1443
    move-result-object v6

    .line 1444
    const/4 v8, 0x2

    .line 1445
    new-array v7, v8, [Ljava/lang/Object;

    .line 1446
    .line 1447
    aput-object v5, v7, v13

    .line 1448
    .line 1449
    aput-object v6, v7, v14

    .line 1450
    .line 1451
    invoke-interface {v10, v11, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1452
    .line 1453
    .line 1454
    iget-object v6, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->b:Lgsv;

    .line 1455
    .line 1456
    invoke-virtual {v6, v5}, Lgsv;->b(Ljava/lang/String;)V

    .line 1457
    .line 1458
    .line 1459
    new-instance v5, Lqey;

    .line 1460
    .line 1461
    sget-object v6, Lqex;->c:Lqex;

    .line 1462
    .line 1463
    invoke-direct {v5, v3, v6, v4, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1464
    .line 1465
    .line 1466
    invoke-static {}, Lojj;->b()Lojj;

    .line 1467
    .line 1468
    .line 1469
    move-result-object v2

    .line 1470
    sget-object v3, Lqdz;->a:Lqdz;

    .line 1471
    .line 1472
    iput-object v3, v2, Lojj;->a:Lqdz;

    .line 1473
    .line 1474
    invoke-virtual {v2, v5}, Lojj;->o(Lqey;)V

    .line 1475
    .line 1476
    .line 1477
    new-instance v6, Lqgs;

    .line 1478
    .line 1479
    invoke-direct {v6}, Lqgs;-><init>()V

    .line 1480
    .line 1481
    .line 1482
    new-instance v7, Lqea;

    .line 1483
    .line 1484
    invoke-direct {v7}, Lqea;-><init>()V

    .line 1485
    .line 1486
    .line 1487
    iput-object v3, v7, Lqea;->a:Lqdz;

    .line 1488
    .line 1489
    new-array v3, v14, [Lqey;

    .line 1490
    .line 1491
    aput-object v5, v3, v13

    .line 1492
    .line 1493
    invoke-virtual {v7, v3}, Lqea;->q([Lqey;)V

    .line 1494
    .line 1495
    .line 1496
    invoke-virtual {v7}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 1497
    .line 1498
    .line 1499
    move-result-object v3

    .line 1500
    invoke-virtual {v6, v3}, Lqgs;->v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 1501
    .line 1502
    .line 1503
    invoke-virtual {v6}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 1504
    .line 1505
    .line 1506
    move-result-object v3

    .line 1507
    iput-object v3, v2, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 1508
    .line 1509
    sget-object v3, Ljir;->a:Lomh;

    .line 1510
    .line 1511
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 1512
    .line 1513
    .line 1514
    move-result-object v3

    .line 1515
    check-cast v3, Ljava/lang/Boolean;

    .line 1516
    .line 1517
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1518
    .line 1519
    .line 1520
    move-result v3

    .line 1521
    if-eqz v3, :cond_19

    .line 1522
    .line 1523
    invoke-static {v4}, Lkvl;->al(Ljava/lang/String;)Z

    .line 1524
    .line 1525
    .line 1526
    move-result v3

    .line 1527
    if-nez v3, :cond_19

    .line 1528
    .line 1529
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->i:Landroid/icu/text/BreakIterator;

    .line 1530
    .line 1531
    invoke-static {v0, v2}, Lkvl;->aj(Landroid/icu/text/BreakIterator;Lojj;)Lojj;

    .line 1532
    .line 1533
    .line 1534
    move-result-object v0

    .line 1535
    if-eqz v0, :cond_19

    .line 1536
    .line 1537
    move-object v2, v0

    .line 1538
    :cond_19
    invoke-interface {v1, v2}, Lpnq;->O(Lojj;)V

    .line 1539
    .line 1540
    .line 1541
    return-void

    .line 1542
    :pswitch_10
    move-object/from16 v1, p1

    .line 1543
    .line 1544
    check-cast v1, Lojj;

    .line 1545
    .line 1546
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 1547
    .line 1548
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 1549
    .line 1550
    .line 1551
    return-void

    .line 1552
    :pswitch_11
    move/from16 v18, v9

    .line 1553
    .line 1554
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 1555
    .line 1556
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;

    .line 1557
    .line 1558
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->z:Lpnq;

    .line 1559
    .line 1560
    move-object/from16 v4, p1

    .line 1561
    .line 1562
    check-cast v4, Ljava/lang/String;

    .line 1563
    .line 1564
    invoke-static {v6, v10}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1565
    .line 1566
    .line 1567
    move-result-object v6

    .line 1568
    invoke-interface {v1, v6}, Lpnq;->O(Lojj;)V

    .line 1569
    .line 1570
    .line 1571
    iget-object v6, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->i:Lorm;

    .line 1572
    .line 1573
    invoke-static {v6}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 1574
    .line 1575
    .line 1576
    iput-object v10, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->i:Lorm;

    .line 1577
    .line 1578
    invoke-static {v4}, Lkvl;->ak(Ljava/lang/String;)Ljava/lang/String;

    .line 1579
    .line 1580
    .line 1581
    move-result-object v6

    .line 1582
    iget-object v7, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->f:Lgrm;

    .line 1583
    .line 1584
    const-string v9, "UNKNOWN"

    .line 1585
    .line 1586
    if-eqz v7, :cond_1b

    .line 1587
    .line 1588
    invoke-virtual {v7}, Lgrm;->g()Lgrp;

    .line 1589
    .line 1590
    .line 1591
    move-result-object v5

    .line 1592
    iget v7, v5, Lgrp;->c:I

    .line 1593
    .line 1594
    iget-object v10, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->f:Lgrm;

    .line 1595
    .line 1596
    invoke-virtual {v10, v5}, Lgrm;->a(Lgrp;)Lgrj;

    .line 1597
    .line 1598
    .line 1599
    move-result-object v5

    .line 1600
    if-eqz v5, :cond_1a

    .line 1601
    .line 1602
    iget-object v5, v5, Lgrj;->e:Lgrc;

    .line 1603
    .line 1604
    iget-object v9, v5, Lgrc;->b:Ljava/lang/String;

    .line 1605
    .line 1606
    :cond_1a
    move v5, v7

    .line 1607
    :cond_1b
    invoke-interface {v1}, Lpnq;->D()Lqhw;

    .line 1608
    .line 1609
    .line 1610
    move-result-object v7

    .line 1611
    sget-object v10, Lojn;->a:Lojn;

    .line 1612
    .line 1613
    sget-object v11, Lxqp;->a:Lxqp;

    .line 1614
    .line 1615
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 1616
    .line 1617
    .line 1618
    move-result-object v11

    .line 1619
    invoke-virtual {v11}, Laawz;->O()V

    .line 1620
    .line 1621
    .line 1622
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 1623
    .line 1624
    check-cast v12, Lxqp;

    .line 1625
    .line 1626
    iput v8, v12, Lxqp;->c:I

    .line 1627
    .line 1628
    iget v8, v12, Lxqp;->b:I

    .line 1629
    .line 1630
    or-int/2addr v8, v14

    .line 1631
    iput v8, v12, Lxqp;->b:I

    .line 1632
    .line 1633
    sget-object v8, Lxqo;->b:Lxqo;

    .line 1634
    .line 1635
    invoke-virtual {v11}, Laawz;->O()V

    .line 1636
    .line 1637
    .line 1638
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 1639
    .line 1640
    check-cast v12, Lxqp;

    .line 1641
    .line 1642
    iget v8, v8, Lxqo;->w:I

    .line 1643
    .line 1644
    iput v8, v12, Lxqp;->d:I

    .line 1645
    .line 1646
    iget v8, v12, Lxqp;->b:I

    .line 1647
    .line 1648
    const/16 v16, 0x2

    .line 1649
    .line 1650
    or-int/lit8 v8, v8, 0x2

    .line 1651
    .line 1652
    iput v8, v12, Lxqp;->b:I

    .line 1653
    .line 1654
    sget-object v8, Lxql;->a:Lxql;

    .line 1655
    .line 1656
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 1657
    .line 1658
    .line 1659
    move-result-object v8

    .line 1660
    invoke-virtual {v8}, Laawz;->O()V

    .line 1661
    .line 1662
    .line 1663
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 1664
    .line 1665
    check-cast v12, Lxql;

    .line 1666
    .line 1667
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1668
    .line 1669
    .line 1670
    iget v15, v12, Lxql;->b:I

    .line 1671
    .line 1672
    or-int/2addr v15, v14

    .line 1673
    iput v15, v12, Lxql;->b:I

    .line 1674
    .line 1675
    iput-object v9, v12, Lxql;->c:Ljava/lang/String;

    .line 1676
    .line 1677
    invoke-virtual {v8}, Laawz;->O()V

    .line 1678
    .line 1679
    .line 1680
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 1681
    .line 1682
    check-cast v12, Lxql;

    .line 1683
    .line 1684
    iget v15, v12, Lxql;->b:I

    .line 1685
    .line 1686
    const/16 v17, 0x4

    .line 1687
    .line 1688
    or-int/lit8 v15, v15, 0x4

    .line 1689
    .line 1690
    iput v15, v12, Lxql;->b:I

    .line 1691
    .line 1692
    iput v5, v12, Lxql;->e:I

    .line 1693
    .line 1694
    invoke-virtual {v0, v9}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->F(Ljava/lang/String;)Z

    .line 1695
    .line 1696
    .line 1697
    move-result v5

    .line 1698
    if-eqz v5, :cond_1c

    .line 1699
    .line 1700
    sget-object v5, Lxqk;->b:Lxqk;

    .line 1701
    .line 1702
    goto :goto_8

    .line 1703
    :cond_1c
    sget-object v5, Lxqk;->a:Lxqk;

    .line 1704
    .line 1705
    :goto_8
    invoke-virtual {v8}, Laawz;->O()V

    .line 1706
    .line 1707
    .line 1708
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 1709
    .line 1710
    check-cast v9, Lxql;

    .line 1711
    .line 1712
    iget v5, v5, Lxqk;->t:I

    .line 1713
    .line 1714
    iput v5, v9, Lxql;->f:I

    .line 1715
    .line 1716
    iget v5, v9, Lxql;->b:I

    .line 1717
    .line 1718
    or-int/lit8 v5, v5, 0x8

    .line 1719
    .line 1720
    iput v5, v9, Lxql;->b:I

    .line 1721
    .line 1722
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 1723
    .line 1724
    .line 1725
    move-result-object v5

    .line 1726
    check-cast v5, Lxql;

    .line 1727
    .line 1728
    invoke-virtual {v11}, Laawz;->O()V

    .line 1729
    .line 1730
    .line 1731
    iget-object v8, v11, Laawz;->b:Laaxe;

    .line 1732
    .line 1733
    check-cast v8, Lxqp;

    .line 1734
    .line 1735
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1736
    .line 1737
    .line 1738
    iput-object v5, v8, Lxqp;->f:Lxql;

    .line 1739
    .line 1740
    iget v5, v8, Lxqp;->b:I

    .line 1741
    .line 1742
    or-int/lit8 v5, v5, 0x8

    .line 1743
    .line 1744
    iput v5, v8, Lxqp;->b:I

    .line 1745
    .line 1746
    sget-object v5, Lxui;->a:Lxui;

    .line 1747
    .line 1748
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 1749
    .line 1750
    .line 1751
    move-result-object v5

    .line 1752
    invoke-virtual {v5}, Laawz;->O()V

    .line 1753
    .line 1754
    .line 1755
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 1756
    .line 1757
    check-cast v8, Lxui;

    .line 1758
    .line 1759
    const/4 v9, 0x2

    .line 1760
    iput v9, v8, Lxui;->c:I

    .line 1761
    .line 1762
    iget v9, v8, Lxui;->b:I

    .line 1763
    .line 1764
    or-int/2addr v9, v14

    .line 1765
    iput v9, v8, Lxui;->b:I

    .line 1766
    .line 1767
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 1768
    .line 1769
    .line 1770
    move-result-object v5

    .line 1771
    check-cast v5, Lxui;

    .line 1772
    .line 1773
    invoke-virtual {v11}, Laawz;->O()V

    .line 1774
    .line 1775
    .line 1776
    iget-object v8, v11, Laawz;->b:Laaxe;

    .line 1777
    .line 1778
    check-cast v8, Lxqp;

    .line 1779
    .line 1780
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1781
    .line 1782
    .line 1783
    iput-object v5, v8, Lxqp;->m:Lxui;

    .line 1784
    .line 1785
    iget v5, v8, Lxqp;->b:I

    .line 1786
    .line 1787
    or-int/lit16 v5, v5, 0x800

    .line 1788
    .line 1789
    iput v5, v8, Lxqp;->b:I

    .line 1790
    .line 1791
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 1792
    .line 1793
    .line 1794
    move-result-object v5

    .line 1795
    const/4 v8, 0x2

    .line 1796
    new-array v8, v8, [Ljava/lang/Object;

    .line 1797
    .line 1798
    aput-object v6, v8, v13

    .line 1799
    .line 1800
    aput-object v5, v8, v14

    .line 1801
    .line 1802
    invoke-interface {v7, v10, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1803
    .line 1804
    .line 1805
    iget-object v5, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->b:Lgsv;

    .line 1806
    .line 1807
    invoke-virtual {v5, v6}, Lgsv;->b(Ljava/lang/String;)V

    .line 1808
    .line 1809
    .line 1810
    new-instance v5, Lqey;

    .line 1811
    .line 1812
    sget-object v6, Lqex;->c:Lqex;

    .line 1813
    .line 1814
    invoke-direct {v5, v3, v6, v4, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1815
    .line 1816
    .line 1817
    invoke-static {}, Lojj;->b()Lojj;

    .line 1818
    .line 1819
    .line 1820
    move-result-object v2

    .line 1821
    sget-object v3, Lqdz;->a:Lqdz;

    .line 1822
    .line 1823
    iput-object v3, v2, Lojj;->a:Lqdz;

    .line 1824
    .line 1825
    invoke-virtual {v2, v5}, Lojj;->o(Lqey;)V

    .line 1826
    .line 1827
    .line 1828
    new-instance v6, Lqgs;

    .line 1829
    .line 1830
    invoke-direct {v6}, Lqgs;-><init>()V

    .line 1831
    .line 1832
    .line 1833
    new-instance v7, Lqea;

    .line 1834
    .line 1835
    invoke-direct {v7}, Lqea;-><init>()V

    .line 1836
    .line 1837
    .line 1838
    iput-object v3, v7, Lqea;->a:Lqdz;

    .line 1839
    .line 1840
    new-array v3, v14, [Lqey;

    .line 1841
    .line 1842
    aput-object v5, v3, v13

    .line 1843
    .line 1844
    invoke-virtual {v7, v3}, Lqea;->q([Lqey;)V

    .line 1845
    .line 1846
    .line 1847
    invoke-virtual {v7}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 1848
    .line 1849
    .line 1850
    move-result-object v3

    .line 1851
    invoke-virtual {v6, v3}, Lqgs;->v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 1852
    .line 1853
    .line 1854
    invoke-virtual {v6}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 1855
    .line 1856
    .line 1857
    move-result-object v3

    .line 1858
    iput-object v3, v2, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 1859
    .line 1860
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 1861
    .line 1862
    .line 1863
    move-result-wide v5

    .line 1864
    iput-wide v5, v2, Lojj;->j:J

    .line 1865
    .line 1866
    sget-object v3, Ljir;->a:Lomh;

    .line 1867
    .line 1868
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 1869
    .line 1870
    .line 1871
    move-result-object v3

    .line 1872
    check-cast v3, Ljava/lang/Boolean;

    .line 1873
    .line 1874
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1875
    .line 1876
    .line 1877
    move-result v3

    .line 1878
    if-eqz v3, :cond_1d

    .line 1879
    .line 1880
    invoke-static {v4}, Lkvl;->al(Ljava/lang/String;)Z

    .line 1881
    .line 1882
    .line 1883
    move-result v3

    .line 1884
    if-nez v3, :cond_1d

    .line 1885
    .line 1886
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->h:Landroid/icu/text/BreakIterator;

    .line 1887
    .line 1888
    invoke-static {v0, v2}, Lkvl;->aj(Landroid/icu/text/BreakIterator;Lojj;)Lojj;

    .line 1889
    .line 1890
    .line 1891
    move-result-object v0

    .line 1892
    if-eqz v0, :cond_1d

    .line 1893
    .line 1894
    move-object v2, v0

    .line 1895
    :cond_1d
    invoke-interface {v1, v2}, Lpnq;->O(Lojj;)V

    .line 1896
    .line 1897
    .line 1898
    goto :goto_9

    .line 1899
    :pswitch_12
    move-object/from16 v1, p1

    .line 1900
    .line 1901
    check-cast v1, Ljava/lang/Boolean;

    .line 1902
    .line 1903
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1904
    .line 1905
    .line 1906
    move-result v1

    .line 1907
    if-eqz v1, :cond_1e

    .line 1908
    .line 1909
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 1910
    .line 1911
    check-cast v0, Ljhq;

    .line 1912
    .line 1913
    iget-object v0, v0, Ljhq;->h:Lnrc;

    .line 1914
    .line 1915
    if-eqz v0, :cond_1e

    .line 1916
    .line 1917
    invoke-virtual {v0}, Lnrc;->e()V

    .line 1918
    .line 1919
    .line 1920
    goto :goto_9

    .line 1921
    :pswitch_13
    move-object/from16 v1, p1

    .line 1922
    .line 1923
    check-cast v1, Lojj;

    .line 1924
    .line 1925
    iget-object v0, v0, Ljht;->a:Ljava/lang/Object;

    .line 1926
    .line 1927
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 1928
    .line 1929
    .line 1930
    :cond_1e
    :goto_9
    return-void

    .line 1931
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Ljht;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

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
