.class public final synthetic Lhfn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lhfq;


# direct methods
.method public synthetic constructor <init>(Lhfq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhfn;->a:Lhfq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget-object v0, p0, Lhfn;->a:Lhfq;

    .line 2
    .line 3
    iget-boolean p0, v0, Lhfq;->n:Z

    .line 4
    .line 5
    if-eqz p0, :cond_1d

    .line 6
    .line 7
    sget-object p0, Lhfq;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lxhd;

    .line 14
    .line 15
    const/16 v2, 0x273

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector"

    .line 18
    .line 19
    const-string v4, "detectAndReportManualEdit"

    .line 20
    .line 21
    const-string v5, "ManualEditDetector.java"

    .line 22
    .line 23
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lxhd;

    .line 28
    .line 29
    const-string v2, "A manual edit is detected"

    .line 30
    .line 31
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    iget-object v6, v0, Lhfq;->r:Ljava/lang/String;

    .line 35
    .line 36
    iget-object v1, v0, Lhfq;->q:Ljava/lang/String;

    .line 37
    .line 38
    iget v2, v0, Lhfq;->o:I

    .line 39
    .line 40
    iget v7, v0, Lhfq;->p:I

    .line 41
    .line 42
    :goto_0
    const/16 v8, 0x20

    .line 43
    .line 44
    if-lez v2, :cond_0

    .line 45
    .line 46
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 47
    .line 48
    .line 49
    move-result v9

    .line 50
    if-ge v2, v9, :cond_0

    .line 51
    .line 52
    add-int/lit8 v9, v2, -0x1

    .line 53
    .line 54
    invoke-virtual {v1, v9}, Ljava/lang/String;->charAt(I)C

    .line 55
    .line 56
    .line 57
    move-result v10

    .line 58
    if-eq v10, v8, :cond_0

    .line 59
    .line 60
    move v2, v9

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    :goto_1
    if-ltz v7, :cond_1

    .line 63
    .line 64
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 65
    .line 66
    .line 67
    move-result v9

    .line 68
    if-ge v7, v9, :cond_1

    .line 69
    .line 70
    invoke-virtual {v1, v7}, Ljava/lang/String;->charAt(I)C

    .line 71
    .line 72
    .line 73
    move-result v9

    .line 74
    if-eq v9, v8, :cond_1

    .line 75
    .line 76
    add-int/lit8 v7, v7, 0x1

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_1
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 80
    .line 81
    .line 82
    move-result v8

    .line 83
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 84
    .line 85
    .line 86
    move-result v9

    .line 87
    sub-int/2addr v9, v7

    .line 88
    sub-int/2addr v8, v9

    .line 89
    const/4 v9, 0x0

    .line 90
    if-ltz v2, :cond_5

    .line 91
    .line 92
    if-lt v7, v2, :cond_5

    .line 93
    .line 94
    if-lt v8, v2, :cond_5

    .line 95
    .line 96
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 97
    .line 98
    .line 99
    move-result v10

    .line 100
    if-gt v7, v10, :cond_5

    .line 101
    .line 102
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 103
    .line 104
    .line 105
    move-result v10

    .line 106
    if-gt v8, v10, :cond_5

    .line 107
    .line 108
    invoke-virtual {v1, v2, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    invoke-virtual {v6, v2, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v8

    .line 116
    new-instance v10, Ljava/util/ArrayList;

    .line 117
    .line 118
    sget-object v11, Lhfq;->b:Ljava/util/regex/Pattern;

    .line 119
    .line 120
    invoke-virtual {v11, v1}, Ljava/util/regex/Pattern;->split(Ljava/lang/CharSequence;)[Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    invoke-direct {v10, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 129
    .line 130
    .line 131
    new-instance v1, Ljava/util/ArrayList;

    .line 132
    .line 133
    invoke-virtual {v11, v8}, Ljava/util/regex/Pattern;->split(Ljava/lang/CharSequence;)[Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v8

    .line 137
    invoke-static {v8}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 138
    .line 139
    .line 140
    move-result-object v8

    .line 141
    invoke-direct {v1, v8}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 142
    .line 143
    .line 144
    new-instance v8, Ljava/util/ArrayDeque;

    .line 145
    .line 146
    invoke-direct {v8, v10}, Ljava/util/ArrayDeque;-><init>(Ljava/util/Collection;)V

    .line 147
    .line 148
    .line 149
    new-instance v11, Ljava/util/ArrayDeque;

    .line 150
    .line 151
    invoke-direct {v11, v1}, Ljava/util/ArrayDeque;-><init>(Ljava/util/Collection;)V

    .line 152
    .line 153
    .line 154
    :goto_2
    invoke-interface {v8}, Ljava/util/Queue;->isEmpty()Z

    .line 155
    .line 156
    .line 157
    move-result v12

    .line 158
    if-nez v12, :cond_3

    .line 159
    .line 160
    invoke-interface {v11}, Ljava/util/Queue;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result v12

    .line 164
    if-nez v12, :cond_3

    .line 165
    .line 166
    invoke-interface {v8}, Ljava/util/Queue;->peek()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v12

    .line 170
    invoke-interface {v11}, Ljava/util/Queue;->peek()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v13

    .line 174
    invoke-static {v12, v13}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result v12

    .line 178
    if-eqz v12, :cond_3

    .line 179
    .line 180
    invoke-interface {v8}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v12

    .line 184
    check-cast v12, Ljava/lang/String;

    .line 185
    .line 186
    invoke-interface {v11}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    invoke-interface {v10, v9}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    invoke-interface {v1, v9}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    if-eqz v12, :cond_2

    .line 196
    .line 197
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 198
    .line 199
    .line 200
    move-result v12

    .line 201
    add-int/2addr v2, v12

    .line 202
    :cond_2
    goto :goto_2

    .line 203
    :cond_3
    new-instance v8, Ljava/util/ArrayDeque;

    .line 204
    .line 205
    invoke-direct {v8}, Ljava/util/ArrayDeque;-><init>()V

    .line 206
    .line 207
    .line 208
    invoke-interface {v8, v10}, Ljava/util/Deque;->addAll(Ljava/util/Collection;)Z

    .line 209
    .line 210
    .line 211
    new-instance v11, Ljava/util/ArrayDeque;

    .line 212
    .line 213
    invoke-direct {v11}, Ljava/util/ArrayDeque;-><init>()V

    .line 214
    .line 215
    .line 216
    invoke-interface {v11, v1}, Ljava/util/Deque;->addAll(Ljava/util/Collection;)Z

    .line 217
    .line 218
    .line 219
    :goto_3
    invoke-interface {v8}, Ljava/util/Deque;->isEmpty()Z

    .line 220
    .line 221
    .line 222
    move-result v12

    .line 223
    if-nez v12, :cond_6

    .line 224
    .line 225
    invoke-interface {v11}, Ljava/util/Deque;->isEmpty()Z

    .line 226
    .line 227
    .line 228
    move-result v12

    .line 229
    if-nez v12, :cond_6

    .line 230
    .line 231
    invoke-interface {v8}, Ljava/util/Deque;->peekLast()Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v12

    .line 235
    invoke-interface {v11}, Ljava/util/Deque;->peekLast()Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v13

    .line 239
    invoke-static {v12, v13}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v12

    .line 243
    if-eqz v12, :cond_6

    .line 244
    .line 245
    invoke-interface {v8}, Ljava/util/Deque;->removeLast()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v12

    .line 249
    check-cast v12, Ljava/lang/String;

    .line 250
    .line 251
    invoke-interface {v11}, Ljava/util/Deque;->removeLast()Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 255
    .line 256
    .line 257
    move-result v13

    .line 258
    add-int/lit8 v13, v13, -0x1

    .line 259
    .line 260
    invoke-interface {v10, v13}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 264
    .line 265
    .line 266
    move-result v13

    .line 267
    add-int/lit8 v13, v13, -0x1

    .line 268
    .line 269
    invoke-interface {v1, v13}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    if-eqz v12, :cond_4

    .line 273
    .line 274
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 275
    .line 276
    .line 277
    move-result v12

    .line 278
    sub-int/2addr v7, v12

    .line 279
    :cond_4
    goto :goto_3

    .line 280
    :cond_5
    move v2, v9

    .line 281
    move v7, v2

    .line 282
    :cond_6
    const-string v8, ""

    .line 283
    .line 284
    if-gt v7, v2, :cond_7

    .line 285
    .line 286
    move-object v1, v8

    .line 287
    goto :goto_4

    .line 288
    :cond_7
    iget-object v1, v0, Lhfq;->q:Ljava/lang/String;

    .line 289
    .line 290
    invoke-virtual {v1, v2, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object v1

    .line 294
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 295
    .line 296
    .line 297
    move-result-object v1

    .line 298
    :goto_4
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 299
    .line 300
    .line 301
    move-result v10

    .line 302
    iget-object v11, v0, Lhfq;->q:Ljava/lang/String;

    .line 303
    .line 304
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 305
    .line 306
    .line 307
    move-result v11

    .line 308
    sub-int/2addr v11, v7

    .line 309
    sub-int/2addr v10, v11

    .line 310
    if-gt v10, v2, :cond_8

    .line 311
    .line 312
    move-object v2, v8

    .line 313
    goto :goto_5

    .line 314
    :cond_8
    invoke-virtual {v6, v2, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object v2

    .line 322
    :goto_5
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 323
    .line 324
    .line 325
    move-result v7

    .line 326
    if-eqz v7, :cond_9

    .line 327
    .line 328
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 329
    .line 330
    .line 331
    move-result v7

    .line 332
    if-nez v7, :cond_1c

    .line 333
    .line 334
    :cond_9
    sget-object v7, Lhgc;->a:Lhgc;

    .line 335
    .line 336
    invoke-static {v1}, Lhfq;->f(Ljava/lang/String;)Z

    .line 337
    .line 338
    .line 339
    move-result v11

    .line 340
    if-eqz v11, :cond_b

    .line 341
    .line 342
    invoke-static {v2}, Lhfq;->f(Ljava/lang/String;)Z

    .line 343
    .line 344
    .line 345
    move-result v11

    .line 346
    if-eqz v11, :cond_b

    .line 347
    .line 348
    sget-object v11, Lhfq;->e:Ljava/util/regex/Pattern;

    .line 349
    .line 350
    invoke-static {v11}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 351
    .line 352
    .line 353
    move-result-object v12

    .line 354
    invoke-virtual {v12, v1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 355
    .line 356
    .line 357
    move-result-object v12

    .line 358
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 359
    .line 360
    .line 361
    move-result v12

    .line 362
    iget v13, v0, Lhfq;->k:I

    .line 363
    .line 364
    if-ge v12, v13, :cond_a

    .line 365
    .line 366
    invoke-static {v11}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 367
    .line 368
    .line 369
    move-result-object v11

    .line 370
    invoke-virtual {v11, v2}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 371
    .line 372
    .line 373
    move-result-object v11

    .line 374
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 375
    .line 376
    .line 377
    move-result v11

    .line 378
    if-lt v11, v13, :cond_b

    .line 379
    .line 380
    :cond_a
    sget-object p0, Lhgc;->i:Lhgc;

    .line 381
    .line 382
    goto/16 :goto_e

    .line 383
    .line 384
    :cond_b
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 385
    .line 386
    .line 387
    move-result v11

    .line 388
    if-eqz v11, :cond_c

    .line 389
    .line 390
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    check-cast p0, Lxhd;

    .line 395
    .line 396
    const/16 v2, 0x28c

    .line 397
    .line 398
    invoke-interface {p0, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    check-cast p0, Lxhd;

    .line 403
    .line 404
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 405
    .line 406
    .line 407
    move-result v2

    .line 408
    const-string v3, "Removed %d chars"

    .line 409
    .line 410
    invoke-interface {p0, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 411
    .line 412
    .line 413
    sget-object v4, Lhfz;->b:Lhfz;

    .line 414
    .line 415
    iget-object v2, v0, Lhfq;->q:Ljava/lang/String;

    .line 416
    .line 417
    const/4 v3, 0x1

    .line 418
    const/4 v5, 0x1

    .line 419
    invoke-virtual/range {v0 .. v5}, Lhfq;->g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z

    .line 420
    .line 421
    .line 422
    move-result p0

    .line 423
    if-eqz p0, :cond_1a

    .line 424
    .line 425
    sget-object p0, Lhgc;->c:Lhgc;

    .line 426
    .line 427
    goto/16 :goto_e

    .line 428
    .line 429
    :cond_c
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 430
    .line 431
    .line 432
    move-result v11

    .line 433
    if-eqz v11, :cond_16

    .line 434
    .line 435
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    check-cast p0, Lxhd;

    .line 440
    .line 441
    const/16 v1, 0x294

    .line 442
    .line 443
    invoke-interface {p0, v3, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 444
    .line 445
    .line 446
    move-result-object p0

    .line 447
    check-cast p0, Lxhd;

    .line 448
    .line 449
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 450
    .line 451
    .line 452
    move-result v1

    .line 453
    const-string v3, "Added %d chars"

    .line 454
    .line 455
    invoke-interface {p0, v3, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 456
    .line 457
    .line 458
    sget-object v4, Lhfz;->c:Lhfz;

    .line 459
    .line 460
    move-object v1, v2

    .line 461
    iget-object v2, v0, Lhfq;->q:Ljava/lang/String;

    .line 462
    .line 463
    const/4 v3, 0x0

    .line 464
    const/4 v5, 0x1

    .line 465
    invoke-virtual/range {v0 .. v5}, Lhfq;->g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z

    .line 466
    .line 467
    .line 468
    move-result p0

    .line 469
    move-object v11, v4

    .line 470
    if-eqz p0, :cond_1a

    .line 471
    .line 472
    if-lez v10, :cond_11

    .line 473
    .line 474
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 475
    .line 476
    .line 477
    move-result p0

    .line 478
    if-gt v10, p0, :cond_11

    .line 479
    .line 480
    add-int/lit8 p0, v10, -0x1

    .line 481
    .line 482
    :goto_6
    if-ltz p0, :cond_d

    .line 483
    .line 484
    invoke-virtual {v6, p0}, Ljava/lang/String;->charAt(I)C

    .line 485
    .line 486
    .line 487
    move-result v1

    .line 488
    invoke-static {v1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 489
    .line 490
    .line 491
    move-result v1

    .line 492
    if-eqz v1, :cond_d

    .line 493
    .line 494
    add-int/lit8 p0, p0, -0x1

    .line 495
    .line 496
    goto :goto_6

    .line 497
    :cond_d
    if-lez p0, :cond_11

    .line 498
    .line 499
    :goto_7
    if-ltz p0, :cond_e

    .line 500
    .line 501
    invoke-virtual {v6, p0}, Ljava/lang/String;->charAt(I)C

    .line 502
    .line 503
    .line 504
    move-result v1

    .line 505
    invoke-static {v1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 506
    .line 507
    .line 508
    move-result v1

    .line 509
    if-nez v1, :cond_e

    .line 510
    .line 511
    add-int/lit8 p0, p0, -0x1

    .line 512
    .line 513
    goto :goto_7

    .line 514
    :cond_e
    if-lez p0, :cond_11

    .line 515
    .line 516
    :goto_8
    if-ltz p0, :cond_f

    .line 517
    .line 518
    invoke-virtual {v6, p0}, Ljava/lang/String;->charAt(I)C

    .line 519
    .line 520
    .line 521
    move-result v1

    .line 522
    invoke-static {v1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 523
    .line 524
    .line 525
    move-result v1

    .line 526
    if-eqz v1, :cond_f

    .line 527
    .line 528
    add-int/lit8 p0, p0, -0x1

    .line 529
    .line 530
    goto :goto_8

    .line 531
    :cond_f
    move v1, p0

    .line 532
    :goto_9
    if-ltz v1, :cond_10

    .line 533
    .line 534
    invoke-virtual {v6, v1}, Ljava/lang/String;->charAt(I)C

    .line 535
    .line 536
    .line 537
    move-result v2

    .line 538
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 539
    .line 540
    .line 541
    move-result v2

    .line 542
    if-nez v2, :cond_10

    .line 543
    .line 544
    add-int/lit8 v1, v1, -0x1

    .line 545
    .line 546
    goto :goto_9

    .line 547
    :cond_10
    add-int/lit8 v1, v1, 0x1

    .line 548
    .line 549
    add-int/lit8 p0, p0, 0x1

    .line 550
    .line 551
    invoke-virtual {v6, v1, p0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 552
    .line 553
    .line 554
    move-result-object p0

    .line 555
    move-object v1, p0

    .line 556
    goto :goto_a

    .line 557
    :cond_11
    move-object v1, v8

    .line 558
    :goto_a
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 559
    .line 560
    .line 561
    move-result p0

    .line 562
    if-nez p0, :cond_12

    .line 563
    .line 564
    iget-object v2, v0, Lhfq;->q:Ljava/lang/String;

    .line 565
    .line 566
    sget-object v4, Lhfz;->a:Lhfz;

    .line 567
    .line 568
    const/4 v5, 0x0

    .line 569
    const/4 v3, 0x1

    .line 570
    invoke-virtual/range {v0 .. v5}, Lhfq;->g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z

    .line 571
    .line 572
    .line 573
    move-result p0

    .line 574
    if-eqz p0, :cond_12

    .line 575
    .line 576
    sget-object p0, Lhgc;->d:Lhgc;

    .line 577
    .line 578
    goto/16 :goto_e

    .line 579
    .line 580
    :cond_12
    if-lez v10, :cond_15

    .line 581
    .line 582
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 583
    .line 584
    .line 585
    move-result p0

    .line 586
    if-gt v10, p0, :cond_15

    .line 587
    .line 588
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 589
    .line 590
    .line 591
    move-result p0

    .line 592
    :goto_b
    if-ge v10, p0, :cond_15

    .line 593
    .line 594
    invoke-virtual {v6, v10}, Ljava/lang/String;->charAt(I)C

    .line 595
    .line 596
    .line 597
    move-result v1

    .line 598
    invoke-static {v1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 599
    .line 600
    .line 601
    move-result v1

    .line 602
    if-eqz v1, :cond_13

    .line 603
    .line 604
    add-int/lit8 v10, v10, 0x1

    .line 605
    .line 606
    goto :goto_b

    .line 607
    :cond_13
    move v1, v10

    .line 608
    :goto_c
    if-ge v1, p0, :cond_14

    .line 609
    .line 610
    invoke-virtual {v6, v1}, Ljava/lang/String;->charAt(I)C

    .line 611
    .line 612
    .line 613
    move-result v2

    .line 614
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 615
    .line 616
    .line 617
    move-result v2

    .line 618
    if-nez v2, :cond_14

    .line 619
    .line 620
    add-int/lit8 v1, v1, 0x1

    .line 621
    .line 622
    goto :goto_c

    .line 623
    :cond_14
    invoke-virtual {v6, v10, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 624
    .line 625
    .line 626
    move-result-object v8

    .line 627
    :cond_15
    move-object v1, v8

    .line 628
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 629
    .line 630
    .line 631
    move-result p0

    .line 632
    if-nez p0, :cond_1a

    .line 633
    .line 634
    iget-object v2, v0, Lhfq;->q:Ljava/lang/String;

    .line 635
    .line 636
    const/4 v3, 0x1

    .line 637
    const/4 v5, 0x1

    .line 638
    move-object v4, v11

    .line 639
    invoke-virtual/range {v0 .. v5}, Lhfq;->g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z

    .line 640
    .line 641
    .line 642
    move-result p0

    .line 643
    if-eqz p0, :cond_1a

    .line 644
    .line 645
    sget-object p0, Lhgc;->e:Lhgc;

    .line 646
    .line 647
    goto/16 :goto_e

    .line 648
    .line 649
    :cond_16
    move-object v8, v2

    .line 650
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 651
    .line 652
    .line 653
    move-result-object p0

    .line 654
    check-cast p0, Lxhd;

    .line 655
    .line 656
    const/16 v2, 0x2a7

    .line 657
    .line 658
    invoke-interface {p0, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 659
    .line 660
    .line 661
    move-result-object p0

    .line 662
    check-cast p0, Lxhd;

    .line 663
    .line 664
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 665
    .line 666
    .line 667
    move-result v2

    .line 668
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 669
    .line 670
    .line 671
    move-result v3

    .line 672
    const-string v4, "Replaced %d chars with %d chars"

    .line 673
    .line 674
    invoke-interface {p0, v4, v2, v3}, Lxhd;->z(Ljava/lang/String;II)V

    .line 675
    .line 676
    .line 677
    sget-object p0, Lhfq;->c:Ljava/util/regex/Pattern;

    .line 678
    .line 679
    invoke-virtual {p0, v1}, Ljava/util/regex/Pattern;->split(Ljava/lang/CharSequence;)[Ljava/lang/String;

    .line 680
    .line 681
    .line 682
    move-result-object p0

    .line 683
    invoke-static {p0}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 684
    .line 685
    .line 686
    move-result-object p0

    .line 687
    new-instance v2, Lhfo;

    .line 688
    .line 689
    invoke-direct {v2, v9}, Lhfo;-><init>(I)V

    .line 690
    .line 691
    .line 692
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 693
    .line 694
    .line 695
    move-result-object p0

    .line 696
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 697
    .line 698
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 699
    .line 700
    .line 701
    move-result-object p0

    .line 702
    check-cast p0, Lwyx;

    .line 703
    .line 704
    invoke-static {p0}, La;->c(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 705
    .line 706
    .line 707
    move-result-object p0

    .line 708
    invoke-virtual {p0, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 709
    .line 710
    .line 711
    move-result p0

    .line 712
    if-eqz p0, :cond_17

    .line 713
    .line 714
    sget-object p0, Lhgc;->f:Lhgc;

    .line 715
    .line 716
    goto :goto_d

    .line 717
    :cond_17
    iget-object p0, v0, Lhfq;->j:Ljava/util/Locale;

    .line 718
    .line 719
    invoke-virtual {v1, p0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 720
    .line 721
    .line 722
    move-result-object v2

    .line 723
    invoke-virtual {v2, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 724
    .line 725
    .line 726
    move-result v2

    .line 727
    if-eqz v2, :cond_18

    .line 728
    .line 729
    sget-object p0, Lhgc;->g:Lhgc;

    .line 730
    .line 731
    goto :goto_d

    .line 732
    :cond_18
    invoke-virtual {v1, p0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 733
    .line 734
    .line 735
    move-result-object v2

    .line 736
    invoke-virtual {v8, p0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 737
    .line 738
    .line 739
    move-result-object p0

    .line 740
    invoke-virtual {v2, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 741
    .line 742
    .line 743
    move-result p0

    .line 744
    if-eqz p0, :cond_19

    .line 745
    .line 746
    move-object p0, v7

    .line 747
    goto :goto_d

    .line 748
    :cond_19
    sget-object p0, Lhgc;->b:Lhgc;

    .line 749
    .line 750
    :goto_d
    invoke-static {p0}, Lgqi;->C(Lhgc;)Lhfz;

    .line 751
    .line 752
    .line 753
    move-result-object v4

    .line 754
    iget-object v2, v0, Lhfq;->q:Ljava/lang/String;

    .line 755
    .line 756
    const/4 v3, 0x1

    .line 757
    const/4 v5, 0x1

    .line 758
    invoke-virtual/range {v0 .. v5}, Lhfq;->g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z

    .line 759
    .line 760
    .line 761
    move-result v1

    .line 762
    if-eqz v1, :cond_1a

    .line 763
    .line 764
    iget-object v2, v0, Lhfq;->q:Ljava/lang/String;

    .line 765
    .line 766
    const/4 v3, 0x0

    .line 767
    const/4 v5, 0x1

    .line 768
    move-object v1, v8

    .line 769
    invoke-virtual/range {v0 .. v5}, Lhfq;->g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z

    .line 770
    .line 771
    .line 772
    move-result v1

    .line 773
    if-nez v1, :cond_1b

    .line 774
    .line 775
    :cond_1a
    move-object p0, v7

    .line 776
    :cond_1b
    :goto_e
    if-eq p0, v7, :cond_1c

    .line 777
    .line 778
    iget-object v1, v0, Lhfq;->s:Lacjv;

    .line 779
    .line 780
    if-eqz v1, :cond_1c

    .line 781
    .line 782
    const/4 v2, 0x3

    .line 783
    invoke-virtual {v1, p0, v2}, Lacjv;->al(Lhgc;I)V

    .line 784
    .line 785
    .line 786
    :cond_1c
    iput-boolean v9, v0, Lhfq;->n:Z

    .line 787
    .line 788
    :cond_1d
    return-void
.end method
