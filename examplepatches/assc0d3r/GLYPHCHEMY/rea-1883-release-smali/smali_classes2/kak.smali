.class public final synthetic Lkak;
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
    iput p2, p0, Lkak;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkak;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 9

    .line 1
    iget v0, p0, Lkak;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Lojj;

    .line 10
    .line 11
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lkuc;

    .line 14
    .line 15
    iget-object v0, p0, Lkuc;->h:Loki;

    .line 16
    .line 17
    if-eqz v0, :cond_12

    .line 18
    .line 19
    iget-object p0, p0, Lkuc;->h:Loki;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    check-cast p1, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-nez p1, :cond_12

    .line 32
    .line 33
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object p1, Lsna;->P:Lsna;

    .line 36
    .line 37
    check-cast p0, Lkrx;

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lkrx;->r(Lsna;)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_1
    check-cast p1, Loyr;

    .line 44
    .line 45
    sget-object p1, Lkrd;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lxhd;

    .line 52
    .line 53
    const/16 v0, 0xe9

    .line 54
    .line 55
    const-string v1, "VoiceDonationPromoManager.java"

    .line 56
    .line 57
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceDonationPromoManager"

    .line 58
    .line 59
    const-string v4, "createBasicTooltipBuilder"

    .line 60
    .line 61
    invoke-interface {p1, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxhd;

    .line 66
    .line 67
    const-string v0, "voice donation banner dismissed"

    .line 68
    .line 69
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lkrd;

    .line 75
    .line 76
    iget-boolean p1, p0, Lkrd;->h:Z

    .line 77
    .line 78
    if-eqz p1, :cond_0

    .line 79
    .line 80
    iget-object p1, p0, Lkrd;->g:Lqib;

    .line 81
    .line 82
    invoke-interface {p1}, Lqib;->b()V

    .line 83
    .line 84
    .line 85
    iput-boolean v2, p0, Lkrd;->h:Z

    .line 86
    .line 87
    :cond_0
    invoke-virtual {p0}, Lkrd;->c()V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :pswitch_2
    check-cast p1, Lfyv;

    .line 92
    .line 93
    if-eqz p1, :cond_12

    .line 94
    .line 95
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-nez v0, :cond_12

    .line 100
    .line 101
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Lkpv;

    .line 104
    .line 105
    iget-object p0, p0, Lkpv;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 106
    .line 107
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    check-cast p0, Lfyv;

    .line 112
    .line 113
    invoke-virtual {p1, p0}, Lfyv;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    if-nez v0, :cond_1

    .line 118
    .line 119
    sput-boolean v3, Lkpv;->d:Z

    .line 120
    .line 121
    :cond_1
    if-eqz p0, :cond_2

    .line 122
    .line 123
    if-eq p0, p1, :cond_2

    .line 124
    .line 125
    invoke-virtual {p0}, Lfyv;->close()V

    .line 126
    .line 127
    .line 128
    :cond_2
    invoke-virtual {p1}, Lfyv;->h()Ljava/util/Set;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    if-eqz v0, :cond_12

    .line 141
    .line 142
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Ljava/lang/String;

    .line 147
    .line 148
    invoke-virtual {p1, v0}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    if-eqz v0, :cond_a

    .line 153
    .line 154
    invoke-virtual {v0}, Ljava/io/File;->isDirectory()Z

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    const-string v4, ".txt"

    .line 159
    .line 160
    const-string v5, ".smfb"

    .line 161
    .line 162
    if-eqz v3, :cond_4

    .line 163
    .line 164
    invoke-virtual {v0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    const/4 v3, 0x0

    .line 169
    if-eqz v0, :cond_5

    .line 170
    .line 171
    move v6, v2

    .line 172
    :goto_1
    array-length v7, v0

    .line 173
    if-ge v6, v7, :cond_5

    .line 174
    .line 175
    aget-object v7, v0, v6

    .line 176
    .line 177
    invoke-virtual {v7}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v7

    .line 181
    invoke-virtual {v7, v5}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 182
    .line 183
    .line 184
    move-result v8

    .line 185
    if-nez v8, :cond_3

    .line 186
    .line 187
    invoke-virtual {v7, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-nez v8, :cond_3

    .line 192
    .line 193
    add-int/lit8 v6, v6, 0x1

    .line 194
    .line 195
    goto :goto_1

    .line 196
    :cond_3
    move-object v3, v7

    .line 197
    goto :goto_2

    .line 198
    :cond_4
    invoke-virtual {v0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v3

    .line 202
    :cond_5
    :goto_2
    if-eqz v3, :cond_a

    .line 203
    .line 204
    invoke-virtual {v3, v5}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 205
    .line 206
    .line 207
    move-result v0

    .line 208
    const/4 v5, -0x1

    .line 209
    if-eqz v0, :cond_7

    .line 210
    .line 211
    const-string v0, "postags"

    .line 212
    .line 213
    invoke-virtual {v3, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    if-eqz v0, :cond_7

    .line 218
    .line 219
    const-string v0, "postags-"

    .line 220
    .line 221
    invoke-virtual {v3, v0}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 222
    .line 223
    .line 224
    move-result v0

    .line 225
    if-eq v0, v5, :cond_a

    .line 226
    .line 227
    add-int/lit8 v0, v0, 0x8

    .line 228
    .line 229
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 230
    .line 231
    .line 232
    move-result v4

    .line 233
    add-int/lit8 v4, v4, -0x5

    .line 234
    .line 235
    invoke-virtual {v3, v0, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 240
    .line 241
    .line 242
    move-result v4

    .line 243
    if-le v4, v1, :cond_6

    .line 244
    .line 245
    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    :cond_6
    const-string v4, "postags_"

    .line 250
    .line 251
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    invoke-static {v0, v3}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->n(Ljava/lang/String;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    goto :goto_4

    .line 263
    :cond_7
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    if-eqz v0, :cond_a

    .line 268
    .line 269
    const-string v0, "_biasing_dict"

    .line 270
    .line 271
    invoke-virtual {v3, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 272
    .line 273
    .line 274
    move-result v4

    .line 275
    if-eqz v4, :cond_a

    .line 276
    .line 277
    invoke-virtual {v3, v0}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 278
    .line 279
    .line 280
    move-result v0

    .line 281
    sget-object v4, Ljava/io/File;->separator:Ljava/lang/String;

    .line 282
    .line 283
    invoke-virtual {v3, v4}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 284
    .line 285
    .line 286
    move-result v4

    .line 287
    if-ne v4, v5, :cond_8

    .line 288
    .line 289
    move v4, v2

    .line 290
    goto :goto_3

    .line 291
    :cond_8
    add-int/lit8 v4, v4, 0x1

    .line 292
    .line 293
    :goto_3
    if-eq v0, v5, :cond_a

    .line 294
    .line 295
    if-le v0, v4, :cond_a

    .line 296
    .line 297
    invoke-virtual {v3, v4, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v0

    .line 301
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 302
    .line 303
    .line 304
    move-result v4

    .line 305
    if-le v4, v1, :cond_9

    .line 306
    .line 307
    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    :cond_9
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    const-string v4, "_dict"

    .line 316
    .line 317
    invoke-virtual {v0, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    invoke-static {v0, v3}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->n(Ljava/lang/String;Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    :cond_a
    :goto_4
    goto/16 :goto_0

    .line 325
    .line 326
    :pswitch_3
    check-cast p1, Loyr;

    .line 327
    .line 328
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 329
    .line 330
    check-cast p0, Lkpj;

    .line 331
    .line 332
    invoke-virtual {p0}, Lkpj;->a()V

    .line 333
    .line 334
    .line 335
    return-void

    .line 336
    :pswitch_4
    check-cast p1, Loyr;

    .line 337
    .line 338
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 339
    .line 340
    check-cast p0, Lrrg;

    .line 341
    .line 342
    iget-object p0, p0, Lrrg;->b:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast p0, Lpgl;

    .line 345
    .line 346
    invoke-virtual {p0}, Lpgl;->j()V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_5
    check-cast p1, Loyr;

    .line 351
    .line 352
    const-string v0, "it"

    .line 353
    .line 354
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    const-string p1, "access_points_menu_hint_ripple"

    .line 358
    .line 359
    invoke-static {p1, v3, v3}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 360
    .line 361
    .line 362
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 363
    .line 364
    check-cast p0, Lkmh;

    .line 365
    .line 366
    iget-object p0, p0, Lkmh;->b:Lkmf;

    .line 367
    .line 368
    invoke-virtual {p0}, Lmvl;->i()V

    .line 369
    .line 370
    .line 371
    return-void

    .line 372
    :pswitch_6
    check-cast p1, Landroid/text/Editable;

    .line 373
    .line 374
    if-eqz p1, :cond_12

    .line 375
    .line 376
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 377
    .line 378
    move-object v0, p0

    .line 379
    check-cast v0, Lkmb;

    .line 380
    .line 381
    iget v4, v0, Lkmb;->o:I

    .line 382
    .line 383
    invoke-static {v4}, Lkmb;->aq(I)Z

    .line 384
    .line 385
    .line 386
    move-result v4

    .line 387
    if-eqz v4, :cond_12

    .line 388
    .line 389
    iput-boolean v3, v0, Lkmb;->z:Z

    .line 390
    .line 391
    move-object v4, p0

    .line 392
    check-cast v4, Lhdy;

    .line 393
    .line 394
    iget-object v5, v4, Lhdy;->a:Ljava/lang/String;

    .line 395
    .line 396
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 397
    .line 398
    .line 399
    move-result-object p1

    .line 400
    iput-object p1, v4, Lhdy;->a:Ljava/lang/String;

    .line 401
    .line 402
    iget-object p1, v4, Lhdy;->a:Ljava/lang/String;

    .line 403
    .line 404
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 405
    .line 406
    .line 407
    move-result p1

    .line 408
    if-eqz p1, :cond_b

    .line 409
    .line 410
    iget p0, v0, Lkmb;->o:I

    .line 411
    .line 412
    if-ne p0, v1, :cond_12

    .line 413
    .line 414
    invoke-virtual {v0}, Lkmb;->H()V

    .line 415
    .line 416
    .line 417
    iput v3, v0, Lkmb;->o:I

    .line 418
    .line 419
    return-void

    .line 420
    :cond_b
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 421
    .line 422
    .line 423
    move-result p1

    .line 424
    if-eqz p1, :cond_c

    .line 425
    .line 426
    iget-object p1, v4, Lhdy;->a:Ljava/lang/String;

    .line 427
    .line 428
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 429
    .line 430
    .line 431
    move-result v5

    .line 432
    if-nez v5, :cond_c

    .line 433
    .line 434
    iget-object v5, v0, Lkmb;->q:Lklq;

    .line 435
    .line 436
    iget-object v5, v5, Lklq;->c:Lklp;

    .line 437
    .line 438
    iget-object v5, v5, Lkln;->d:Ljava/lang/String;

    .line 439
    .line 440
    invoke-static {v5}, Lskz;->c(Ljava/lang/String;)Ljava/util/Locale;

    .line 441
    .line 442
    .line 443
    move-result-object v5

    .line 444
    invoke-virtual {v5}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object v5

    .line 448
    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 449
    .line 450
    invoke-virtual {v5, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object v5

    .line 454
    const-string v6, "zh"

    .line 455
    .line 456
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 457
    .line 458
    .line 459
    move-result v6

    .line 460
    if-nez v6, :cond_c

    .line 461
    .line 462
    const-string v6, "ja"

    .line 463
    .line 464
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 465
    .line 466
    .line 467
    move-result v6

    .line 468
    if-nez v6, :cond_c

    .line 469
    .line 470
    const-string v6, "ko"

    .line 471
    .line 472
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 473
    .line 474
    .line 475
    move-result v6

    .line 476
    if-nez v6, :cond_c

    .line 477
    .line 478
    const-string v6, "th"

    .line 479
    .line 480
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 481
    .line 482
    .line 483
    move-result v5

    .line 484
    if-nez v5, :cond_c

    .line 485
    .line 486
    check-cast p0, Lhec;

    .line 487
    .line 488
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 489
    .line 490
    .line 491
    move-result-object p0

    .line 492
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 493
    .line 494
    .line 495
    move-result-object p0

    .line 496
    invoke-interface {p0, v3}, Lpfg;->L(I)Ljava/lang/CharSequence;

    .line 497
    .line 498
    .line 499
    move-result-object p0

    .line 500
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 501
    .line 502
    .line 503
    move-result v5

    .line 504
    if-nez v5, :cond_c

    .line 505
    .line 506
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 507
    .line 508
    .line 509
    move-result-object p0

    .line 510
    invoke-virtual {p0, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 511
    .line 512
    .line 513
    move-result p0

    .line 514
    invoke-static {p0}, Ljava/lang/Character;->isAlphabetic(I)Z

    .line 515
    .line 516
    .line 517
    move-result p0

    .line 518
    if-eqz p0, :cond_c

    .line 519
    .line 520
    invoke-virtual {p1, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 521
    .line 522
    .line 523
    move-result p0

    .line 524
    invoke-static {p0}, Ljava/lang/Character;->isAlphabetic(I)Z

    .line 525
    .line 526
    .line 527
    move-result p0

    .line 528
    if-eqz p0, :cond_c

    .line 529
    .line 530
    invoke-virtual {v0, v3}, Lkmb;->ah(Z)V

    .line 531
    .line 532
    .line 533
    const-string p0, " "

    .line 534
    .line 535
    invoke-virtual {v0, p0}, Lkmb;->K(Ljava/lang/CharSequence;)V

    .line 536
    .line 537
    .line 538
    :cond_c
    iget p0, v0, Lkmb;->o:I

    .line 539
    .line 540
    if-eq p0, v1, :cond_d

    .line 541
    .line 542
    iput v1, v0, Lkmb;->o:I

    .line 543
    .line 544
    :cond_d
    iget-object p0, v4, Lhdy;->a:Ljava/lang/String;

    .line 545
    .line 546
    invoke-virtual {v0, p0}, Lkmb;->an(Ljava/lang/String;)V

    .line 547
    .line 548
    .line 549
    return-void

    .line 550
    :pswitch_7
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/translation/TranslationResponse;

    .line 551
    .line 552
    .line 553
    move-result-object p1

    .line 554
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 555
    .line 556
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 557
    .line 558
    if-nez p1, :cond_e

    .line 559
    .line 560
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->f:Lacnx;

    .line 561
    .line 562
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e(Lkkp;Lacnx;)V

    .line 563
    .line 564
    .line 565
    return-void

    .line 566
    :cond_e
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationResponse;)Landroid/util/SparseArray;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationResponse;)I

    .line 571
    .line 572
    .line 573
    move-result p1

    .line 574
    if-nez p1, :cond_10

    .line 575
    .line 576
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 577
    .line 578
    .line 579
    move-result p1

    .line 580
    if-eqz p1, :cond_10

    .line 581
    .line 582
    invoke-virtual {v0, v2}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object p1

    .line 586
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/translation/TranslationResponseValue;

    .line 587
    .line 588
    .line 589
    move-result-object p1

    .line 590
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationResponseValue;)Ljava/lang/CharSequence;

    .line 591
    .line 592
    .line 593
    move-result-object p1

    .line 594
    if-nez p1, :cond_f

    .line 595
    .line 596
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->g:Lacnx;

    .line 597
    .line 598
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e(Lkkp;Lacnx;)V

    .line 599
    .line 600
    .line 601
    return-void

    .line 602
    :cond_f
    new-instance v0, Lacnx;

    .line 603
    .line 604
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 605
    .line 606
    .line 607
    move-result-object p1

    .line 608
    invoke-direct {v0, p1}, Lacnx;-><init>(Ljava/lang/String;)V

    .line 609
    .line 610
    .line 611
    invoke-static {p0, v0}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e(Lkkp;Lacnx;)V

    .line 612
    .line 613
    .line 614
    return-void

    .line 615
    :cond_10
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->g:Lacnx;

    .line 616
    .line 617
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e(Lkkp;Lacnx;)V

    .line 618
    .line 619
    .line 620
    return-void

    .line 621
    :pswitch_8
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/translation/Translator;

    .line 622
    .line 623
    .line 624
    move-result-object p1

    .line 625
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 626
    .line 627
    check-cast p0, Lbdi;

    .line 628
    .line 629
    invoke-virtual {p0, p1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 630
    .line 631
    .line 632
    return-void

    .line 633
    :pswitch_9
    check-cast p1, Ljava/lang/String;

    .line 634
    .line 635
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 636
    .line 637
    check-cast p0, Ljava/util/ArrayList;

    .line 638
    .line 639
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 640
    .line 641
    .line 642
    return-void

    .line 643
    :pswitch_a
    check-cast p1, Loyr;

    .line 644
    .line 645
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 646
    .line 647
    check-cast p0, Lkfb;

    .line 648
    .line 649
    iput-boolean v2, p0, Lkfb;->f:Z

    .line 650
    .line 651
    iget-object p0, p0, Lkfb;->e:Lifm;

    .line 652
    .line 653
    if-eqz p0, :cond_12

    .line 654
    .line 655
    invoke-virtual {p0}, Lifm;->e()V

    .line 656
    .line 657
    .line 658
    return-void

    .line 659
    :pswitch_b
    check-cast p1, Lkej;

    .line 660
    .line 661
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 662
    .line 663
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;

    .line 664
    .line 665
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->finishAndRemoveTask()V

    .line 666
    .line 667
    .line 668
    goto :goto_5

    .line 669
    :pswitch_c
    check-cast p1, Ljava/lang/Throwable;

    .line 670
    .line 671
    sget-object p1, Lnqi;->a:Lnqi;

    .line 672
    .line 673
    new-instance v0, Lkai;

    .line 674
    .line 675
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 676
    .line 677
    const/16 v1, 0x11

    .line 678
    .line 679
    invoke-direct {v0, p0, v1}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 680
    .line 681
    .line 682
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 683
    .line 684
    .line 685
    goto :goto_5

    .line 686
    :pswitch_d
    check-cast p1, Lwyx;

    .line 687
    .line 688
    sget-object v0, Lnqi;->a:Lnqi;

    .line 689
    .line 690
    new-instance v1, Ljxh;

    .line 691
    .line 692
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 693
    .line 694
    const/4 v2, 0x5

    .line 695
    invoke-direct {v1, p0, p1, v2}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 696
    .line 697
    .line 698
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 699
    .line 700
    .line 701
    goto :goto_5

    .line 702
    :pswitch_e
    check-cast p1, Lkbl;

    .line 703
    .line 704
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 705
    .line 706
    check-cast p0, Lkcy;

    .line 707
    .line 708
    invoke-virtual {p0, p1}, Lkcy;->f(Lkbl;)V

    .line 709
    .line 710
    .line 711
    goto :goto_5

    .line 712
    :pswitch_f
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 713
    .line 714
    check-cast p0, Lkcb;

    .line 715
    .line 716
    iget-object p0, p0, Lkcb;->m:Lkcy;

    .line 717
    .line 718
    check-cast p1, Ljava/lang/String;

    .line 719
    .line 720
    iget-object v0, p0, Lkcy;->c:Lkbl;

    .line 721
    .line 722
    if-eqz v0, :cond_11

    .line 723
    .line 724
    invoke-interface {v0}, Lkbl;->n()Z

    .line 725
    .line 726
    .line 727
    move-result v0

    .line 728
    if-nez v0, :cond_11

    .line 729
    .line 730
    invoke-virtual {p0}, Lkcy;->e()V

    .line 731
    .line 732
    .line 733
    :cond_11
    invoke-virtual {p0, p1}, Lkcy;->d(Ljava/lang/String;)V

    .line 734
    .line 735
    .line 736
    goto :goto_5

    .line 737
    :pswitch_10
    check-cast p1, Lojj;

    .line 738
    .line 739
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 740
    .line 741
    check-cast p0, Lhec;

    .line 742
    .line 743
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 744
    .line 745
    .line 746
    move-result-object p0

    .line 747
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 748
    .line 749
    .line 750
    goto :goto_5

    .line 751
    :pswitch_11
    check-cast p1, Ljava/lang/String;

    .line 752
    .line 753
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 754
    .line 755
    .line 756
    move-result-object p1

    .line 757
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 758
    .line 759
    check-cast p0, Lkbp;

    .line 760
    .line 761
    iget-object p0, p0, Lkbp;->d:Lqzm;

    .line 762
    .line 763
    const-string v0, "permission_requested_"

    .line 764
    .line 765
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 766
    .line 767
    .line 768
    move-result-object p1

    .line 769
    invoke-virtual {p0, p1, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 770
    .line 771
    .line 772
    goto :goto_5

    .line 773
    :pswitch_12
    check-cast p1, Loyr;

    .line 774
    .line 775
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 776
    .line 777
    check-cast p0, Ljzv;

    .line 778
    .line 779
    iget-object p0, p0, Ljzv;->b:Landroid/content/Context;

    .line 780
    .line 781
    invoke-static {p0}, Ljzy;->b(Landroid/content/Context;)V

    .line 782
    .line 783
    .line 784
    goto :goto_5

    .line 785
    :pswitch_13
    check-cast p1, Lojj;

    .line 786
    .line 787
    iget-object p0, p0, Lkak;->a:Ljava/lang/Object;

    .line 788
    .line 789
    check-cast p0, Lacjv;

    .line 790
    .line 791
    invoke-virtual {p0, p1}, Lacjv;->W(Lojj;)V

    .line 792
    .line 793
    .line 794
    :cond_12
    :goto_5
    return-void

    .line 795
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
    iget v0, p0, Lkak;->$cid:I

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
