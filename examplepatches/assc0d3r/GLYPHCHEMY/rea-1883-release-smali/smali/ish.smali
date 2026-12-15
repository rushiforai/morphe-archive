.class final Lish;
.super Lpgl;
.source "PG"


# instance fields
.field final synthetic a:Lisk;


# direct methods
.method public constructor <init>(Lisk;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lish;->a:Lisk;

    .line 5
    .line 6
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Lpfx;)V
    .locals 11

    .line 1
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    sget-object v0, Lisk;->b:Ljava/util/Locale;

    .line 10
    .line 11
    invoke-virtual {p1, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object p0, p0, Lish;->a:Lisk;

    .line 16
    .line 17
    iget v1, p0, Lisk;->n:I

    .line 18
    .line 19
    const/16 v2, 0x14

    .line 20
    .line 21
    const-string v3, "SuffixDeletionLogger.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/logging/SuffixDeletionLogger"

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    const/4 v6, 0x1

    .line 27
    if-ne v1, v6, :cond_5

    .line 28
    .line 29
    iget-object v1, p0, Lisk;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 30
    .line 31
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_1d

    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    invoke-virtual {p0, v0, v1}, Lisk;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    if-eqz v1, :cond_4

    .line 43
    .line 44
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 45
    .line 46
    .line 47
    move-result v7

    .line 48
    iget-object v8, p0, Lisk;->h:Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 51
    .line 52
    .line 53
    move-result v8

    .line 54
    if-le v7, v8, :cond_4

    .line 55
    .line 56
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 61
    .line 62
    .line 63
    move-result v8

    .line 64
    sub-int/2addr v7, v8

    .line 65
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    iget-object v8, p0, Lisk;->m:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 70
    .line 71
    if-nez v8, :cond_0

    .line 72
    .line 73
    sget-object p1, Lisk;->a:Lxhg;

    .line 74
    .line 75
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    check-cast p1, Lxhd;

    .line 80
    .line 81
    const-string v1, "isCurrentRangeVoiceTyped"

    .line 82
    .line 83
    const/16 v2, 0x175

    .line 84
    .line 85
    invoke-interface {p1, v4, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    check-cast p1, Lxhd;

    .line 90
    .line 91
    const-string v1, "Cannot determine whether text range is voice-typed due to missing facilitator [SDG]"

    .line 92
    .line 93
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_0
    iget-object v3, v8, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 98
    .line 99
    invoke-virtual {v3}, Lgba;->i()Lzfa;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    iget-object v3, v3, Lzfa;->b:Laaxu;

    .line 104
    .line 105
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    if-eqz v4, :cond_3

    .line 114
    .line 115
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    check-cast v4, Lzez;

    .line 120
    .line 121
    iget v8, v4, Lzez;->b:I

    .line 122
    .line 123
    add-int/2addr v8, v5

    .line 124
    if-le p1, v5, :cond_3

    .line 125
    .line 126
    if-ge v7, v8, :cond_2

    .line 127
    .line 128
    iget v4, v4, Lzez;->c:I

    .line 129
    .line 130
    invoke-static {v4}, Lxku;->N(I)I

    .line 131
    .line 132
    .line 133
    move-result v4

    .line 134
    if-nez v4, :cond_1

    .line 135
    .line 136
    move v4, v6

    .line 137
    :cond_1
    const/16 v5, 0xf

    .line 138
    .line 139
    if-eq v4, v5, :cond_2

    .line 140
    .line 141
    if-ne v4, v2, :cond_4

    .line 142
    .line 143
    :cond_2
    move v5, v8

    .line 144
    goto :goto_0

    .line 145
    :cond_3
    invoke-virtual {p0, v1, v0}, Lisk;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    :cond_4
    :goto_1
    iput-object v0, p0, Lisk;->h:Ljava/lang/String;

    .line 149
    .line 150
    return-void

    .line 151
    :cond_5
    const/4 v7, 0x2

    .line 152
    if-ne v1, v7, :cond_6

    .line 153
    .line 154
    iget-object v1, p0, Lisk;->i:Ljava/lang/String;

    .line 155
    .line 156
    invoke-virtual {p0, v0, v1}, Lisk;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    if-eqz v1, :cond_6

    .line 161
    .line 162
    iget-object v8, p0, Lisk;->i:Ljava/lang/String;

    .line 163
    .line 164
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 165
    .line 166
    .line 167
    move-result v8

    .line 168
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 169
    .line 170
    .line 171
    move-result v9

    .line 172
    if-le v9, v8, :cond_6

    .line 173
    .line 174
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 175
    .line 176
    .line 177
    move-result v8

    .line 178
    iget-object v9, p0, Lisk;->h:Ljava/lang/String;

    .line 179
    .line 180
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 181
    .line 182
    .line 183
    move-result v9

    .line 184
    if-le v8, v9, :cond_6

    .line 185
    .line 186
    invoke-virtual {p0, v1, v0}, Lisk;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    iput-object v0, p0, Lisk;->h:Ljava/lang/String;

    .line 190
    .line 191
    return-void

    .line 192
    :cond_6
    iget v1, p0, Lisk;->n:I

    .line 193
    .line 194
    const/4 v8, 0x4

    .line 195
    const/4 v9, 0x3

    .line 196
    if-eq v1, v7, :cond_e

    .line 197
    .line 198
    if-eq v1, v9, :cond_e

    .line 199
    .line 200
    if-ne v1, v8, :cond_1d

    .line 201
    .line 202
    invoke-virtual {p0, v0, v5}, Lisk;->g(Ljava/lang/String;Z)Z

    .line 203
    .line 204
    .line 205
    move-result p1

    .line 206
    if-nez p1, :cond_1d

    .line 207
    .line 208
    iget-object p1, p0, Lisk;->i:Ljava/lang/String;

    .line 209
    .line 210
    invoke-virtual {p0, p1}, Lisk;->a(Ljava/lang/String;)Lisi;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    sget-object v1, Lisi;->b:Lisi;

    .line 215
    .line 216
    if-ne p1, v1, :cond_a

    .line 217
    .line 218
    iget-object p1, p0, Lisk;->l:Ljava/lang/String;

    .line 219
    .line 220
    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 221
    .line 222
    .line 223
    move-result p1

    .line 224
    if-eqz p1, :cond_9

    .line 225
    .line 226
    iget-object p1, p0, Lisk;->l:Ljava/lang/String;

    .line 227
    .line 228
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 229
    .line 230
    .line 231
    move-result v1

    .line 232
    invoke-virtual {p1, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object p1

    .line 236
    iget-object v1, p0, Lisk;->l:Ljava/lang/String;

    .line 237
    .line 238
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 239
    .line 240
    .line 241
    move-result v1

    .line 242
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 243
    .line 244
    .line 245
    move-result v2

    .line 246
    if-le v1, v2, :cond_1d

    .line 247
    .line 248
    const-string v1, " "

    .line 249
    .line 250
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 251
    .line 252
    .line 253
    move-result v1

    .line 254
    if-nez v1, :cond_7

    .line 255
    .line 256
    const-string v1, "."

    .line 257
    .line 258
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    if-nez v1, :cond_7

    .line 263
    .line 264
    const-string v1, "?"

    .line 265
    .line 266
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 267
    .line 268
    .line 269
    move-result p1

    .line 270
    if-nez p1, :cond_7

    .line 271
    .line 272
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 273
    .line 274
    .line 275
    move-result p1

    .line 276
    if-eqz p1, :cond_1d

    .line 277
    .line 278
    :cond_7
    invoke-virtual {p0}, Lisk;->f()Z

    .line 279
    .line 280
    .line 281
    move-result p1

    .line 282
    if-eqz p1, :cond_8

    .line 283
    .line 284
    iget-object p1, p0, Lisk;->f:Lqhw;

    .line 285
    .line 286
    sget-object v0, Lsni;->o:Lsni;

    .line 287
    .line 288
    iget-object v1, p0, Lisk;->j:Lkzn;

    .line 289
    .line 290
    iget-object v2, p0, Lisk;->i:Ljava/lang/String;

    .line 291
    .line 292
    new-array v3, v7, [Ljava/lang/Object;

    .line 293
    .line 294
    aput-object v1, v3, v5

    .line 295
    .line 296
    aput-object v2, v3, v6

    .line 297
    .line 298
    invoke-interface {p1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    :cond_8
    invoke-virtual {p0}, Lisk;->e()V

    .line 302
    .line 303
    .line 304
    return-void

    .line 305
    :cond_9
    invoke-virtual {p0}, Lisk;->e()V

    .line 306
    .line 307
    .line 308
    return-void

    .line 309
    :cond_a
    sget-object v1, Lisi;->c:Lisi;

    .line 310
    .line 311
    if-ne p1, v1, :cond_c

    .line 312
    .line 313
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 314
    .line 315
    .line 316
    move-result v2

    .line 317
    if-eqz v2, :cond_c

    .line 318
    .line 319
    invoke-virtual {p0}, Lisk;->f()Z

    .line 320
    .line 321
    .line 322
    move-result p1

    .line 323
    if-eqz p1, :cond_b

    .line 324
    .line 325
    iget-object p1, p0, Lisk;->f:Lqhw;

    .line 326
    .line 327
    sget-object v0, Lsni;->o:Lsni;

    .line 328
    .line 329
    iget-object v1, p0, Lisk;->j:Lkzn;

    .line 330
    .line 331
    iget-object v2, p0, Lisk;->i:Ljava/lang/String;

    .line 332
    .line 333
    new-array v3, v7, [Ljava/lang/Object;

    .line 334
    .line 335
    aput-object v1, v3, v5

    .line 336
    .line 337
    aput-object v2, v3, v6

    .line 338
    .line 339
    invoke-interface {p1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    :cond_b
    invoke-virtual {p0}, Lisk;->e()V

    .line 343
    .line 344
    .line 345
    return-void

    .line 346
    :cond_c
    sget-object v2, Lisi;->d:Lisi;

    .line 347
    .line 348
    if-eq p1, v2, :cond_d

    .line 349
    .line 350
    if-ne p1, v1, :cond_1d

    .line 351
    .line 352
    :cond_d
    iget-object p1, p0, Lisk;->l:Ljava/lang/String;

    .line 353
    .line 354
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 355
    .line 356
    .line 357
    move-result p1

    .line 358
    if-nez p1, :cond_1d

    .line 359
    .line 360
    invoke-virtual {p0}, Lisk;->e()V

    .line 361
    .line 362
    .line 363
    return-void

    .line 364
    :cond_e
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 365
    .line 366
    .line 367
    move-result p1

    .line 368
    add-int/lit8 p1, p1, -0x1

    .line 369
    .line 370
    iget-object v1, p0, Lisk;->m:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 371
    .line 372
    if-nez v1, :cond_f

    .line 373
    .line 374
    sget-object p1, Lisk;->a:Lxhg;

    .line 375
    .line 376
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 377
    .line 378
    .line 379
    move-result-object p1

    .line 380
    check-cast p1, Lxhd;

    .line 381
    .line 382
    const-string v1, "isCurrentCharVoiceAutoPunctuation"

    .line 383
    .line 384
    const/16 v2, 0x19d

    .line 385
    .line 386
    invoke-interface {p1, v4, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 387
    .line 388
    .line 389
    move-result-object p1

    .line 390
    check-cast p1, Lxhd;

    .line 391
    .line 392
    const-string v1, "Cannot determine whether text is auto-punctuation due to missing facilitator [SDG]"

    .line 393
    .line 394
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    goto :goto_4

    .line 398
    :cond_f
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 399
    .line 400
    invoke-virtual {v1}, Lgba;->i()Lzfa;

    .line 401
    .line 402
    .line 403
    move-result-object v1

    .line 404
    iget-object v1, v1, Lzfa;->b:Laaxu;

    .line 405
    .line 406
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    move v3, v5

    .line 411
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 412
    .line 413
    .line 414
    move-result v4

    .line 415
    if-eqz v4, :cond_12

    .line 416
    .line 417
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    check-cast v4, Lzez;

    .line 422
    .line 423
    iget v10, v4, Lzez;->b:I

    .line 424
    .line 425
    add-int/2addr v10, v3

    .line 426
    if-lt p1, v10, :cond_10

    .line 427
    .line 428
    move v3, v10

    .line 429
    goto :goto_3

    .line 430
    :cond_10
    if-ge p1, v10, :cond_11

    .line 431
    .line 432
    iget p1, v4, Lzez;->c:I

    .line 433
    .line 434
    invoke-static {p1}, Lxku;->N(I)I

    .line 435
    .line 436
    .line 437
    move-result p1

    .line 438
    if-eqz p1, :cond_12

    .line 439
    .line 440
    if-ne p1, v2, :cond_12

    .line 441
    .line 442
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 443
    .line 444
    .line 445
    move-result p1

    .line 446
    add-int/lit8 p1, p1, -0x1

    .line 447
    .line 448
    invoke-virtual {v0, v5, p1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object p1

    .line 452
    goto :goto_5

    .line 453
    :cond_11
    :goto_3
    goto :goto_2

    .line 454
    :cond_12
    :goto_4
    move-object p1, v0

    .line 455
    :goto_5
    iget-object v1, p0, Lisk;->l:Ljava/lang/String;

    .line 456
    .line 457
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 458
    .line 459
    .line 460
    move-result v1

    .line 461
    if-nez v1, :cond_13

    .line 462
    .line 463
    invoke-virtual {p0}, Lisk;->e()V

    .line 464
    .line 465
    .line 466
    return-void

    .line 467
    :cond_13
    invoke-virtual {p0, p1, v6}, Lisk;->g(Ljava/lang/String;Z)Z

    .line 468
    .line 469
    .line 470
    move-result v1

    .line 471
    if-nez v1, :cond_1d

    .line 472
    .line 473
    const-string v1, "\\s+$"

    .line 474
    .line 475
    const-string v2, ""

    .line 476
    .line 477
    invoke-virtual {v0, v1, v2}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 478
    .line 479
    .line 480
    move-result-object v1

    .line 481
    iget-object v2, p0, Lisk;->l:Ljava/lang/String;

    .line 482
    .line 483
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    move-result v1

    .line 487
    if-eqz v1, :cond_18

    .line 488
    .line 489
    iput v8, p0, Lisk;->n:I

    .line 490
    .line 491
    invoke-virtual {p0}, Lisk;->f()Z

    .line 492
    .line 493
    .line 494
    move-result p1

    .line 495
    if-eqz p1, :cond_14

    .line 496
    .line 497
    iget-object p1, p0, Lisk;->f:Lqhw;

    .line 498
    .line 499
    sget-object v1, Lsni;->n:Lsni;

    .line 500
    .line 501
    iget-object v2, p0, Lisk;->j:Lkzn;

    .line 502
    .line 503
    iget-object v3, p0, Lisk;->i:Ljava/lang/String;

    .line 504
    .line 505
    new-array v4, v7, [Ljava/lang/Object;

    .line 506
    .line 507
    aput-object v2, v4, v5

    .line 508
    .line 509
    aput-object v3, v4, v6

    .line 510
    .line 511
    invoke-interface {p1, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    :cond_14
    iget-object p1, p0, Lisk;->i:Ljava/lang/String;

    .line 515
    .line 516
    invoke-virtual {p0, p1}, Lisk;->a(Ljava/lang/String;)Lisi;

    .line 517
    .line 518
    .line 519
    move-result-object p1

    .line 520
    invoke-virtual {p1}, Lisi;->ordinal()I

    .line 521
    .line 522
    .line 523
    move-result p1

    .line 524
    if-eqz p1, :cond_16

    .line 525
    .line 526
    if-ne p1, v9, :cond_1c

    .line 527
    .line 528
    iget-object p1, p0, Lisk;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 529
    .line 530
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 531
    .line 532
    .line 533
    move-result p1

    .line 534
    if-nez p1, :cond_1c

    .line 535
    .line 536
    invoke-virtual {p0}, Lisk;->f()Z

    .line 537
    .line 538
    .line 539
    move-result p1

    .line 540
    if-eqz p1, :cond_15

    .line 541
    .line 542
    iget-object p1, p0, Lisk;->f:Lqhw;

    .line 543
    .line 544
    sget-object v1, Lsni;->o:Lsni;

    .line 545
    .line 546
    iget-object v2, p0, Lisk;->j:Lkzn;

    .line 547
    .line 548
    iget-object v3, p0, Lisk;->i:Ljava/lang/String;

    .line 549
    .line 550
    new-array v4, v7, [Ljava/lang/Object;

    .line 551
    .line 552
    aput-object v2, v4, v5

    .line 553
    .line 554
    aput-object v3, v4, v6

    .line 555
    .line 556
    invoke-interface {p1, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    :cond_15
    invoke-virtual {p0}, Lisk;->e()V

    .line 560
    .line 561
    .line 562
    goto :goto_7

    .line 563
    :cond_16
    invoke-virtual {p0}, Lisk;->f()Z

    .line 564
    .line 565
    .line 566
    move-result p1

    .line 567
    if-eqz p1, :cond_17

    .line 568
    .line 569
    iget-object p1, p0, Lisk;->f:Lqhw;

    .line 570
    .line 571
    sget-object v1, Lsni;->o:Lsni;

    .line 572
    .line 573
    iget-object v2, p0, Lisk;->j:Lkzn;

    .line 574
    .line 575
    iget-object v3, p0, Lisk;->i:Ljava/lang/String;

    .line 576
    .line 577
    new-array v4, v7, [Ljava/lang/Object;

    .line 578
    .line 579
    aput-object v2, v4, v5

    .line 580
    .line 581
    aput-object v3, v4, v6

    .line 582
    .line 583
    invoke-interface {p1, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 584
    .line 585
    .line 586
    :cond_17
    invoke-virtual {p0}, Lisk;->e()V

    .line 587
    .line 588
    .line 589
    goto :goto_7

    .line 590
    :cond_18
    iget-object v1, p0, Lisk;->l:Ljava/lang/String;

    .line 591
    .line 592
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 593
    .line 594
    .line 595
    move-result v1

    .line 596
    if-eqz v1, :cond_1b

    .line 597
    .line 598
    iget-object v1, p0, Lisk;->l:Ljava/lang/String;

    .line 599
    .line 600
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 601
    .line 602
    .line 603
    move-result v1

    .line 604
    if-eqz v1, :cond_19

    .line 605
    .line 606
    iget-object v1, p0, Lisk;->k:Ljava/lang/String;

    .line 607
    .line 608
    goto :goto_6

    .line 609
    :cond_19
    iget-object v1, p0, Lisk;->l:Ljava/lang/String;

    .line 610
    .line 611
    iget-object v2, p0, Lisk;->k:Ljava/lang/String;

    .line 612
    .line 613
    new-instance v3, Ljava/lang/StringBuilder;

    .line 614
    .line 615
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 616
    .line 617
    .line 618
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 619
    .line 620
    .line 621
    const/16 v1, 0x20

    .line 622
    .line 623
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 624
    .line 625
    .line 626
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 627
    .line 628
    .line 629
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v1

    .line 633
    :goto_6
    invoke-virtual {v1, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 634
    .line 635
    .line 636
    move-result v2

    .line 637
    if-eqz v2, :cond_1a

    .line 638
    .line 639
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 640
    .line 641
    .line 642
    move-result v1

    .line 643
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 644
    .line 645
    .line 646
    move-result p1

    .line 647
    if-le v1, p1, :cond_1c

    .line 648
    .line 649
    iput v9, p0, Lisk;->n:I

    .line 650
    .line 651
    goto :goto_7

    .line 652
    :cond_1a
    invoke-virtual {p0}, Lisk;->e()V

    .line 653
    .line 654
    .line 655
    goto :goto_7

    .line 656
    :cond_1b
    invoke-virtual {p0}, Lisk;->e()V

    .line 657
    .line 658
    .line 659
    :cond_1c
    :goto_7
    iput-object v0, p0, Lisk;->h:Ljava/lang/String;

    .line 660
    .line 661
    :cond_1d
    return-void
.end method

.method protected final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Lish;->a:Lisk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lisk;->e()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
