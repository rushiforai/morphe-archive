.class final Lfgh;
.super Lpgl;
.source "PG"


# instance fields
.field final synthetic a:Lfgp;


# direct methods
.method public constructor <init>(Lfgp;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfgh;->a:Lfgp;

    .line 5
    .line 6
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method private final e(Lpfx;)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lfgh;->a:Lfgp;

    .line 6
    .line 7
    iget-object v3, v2, Lfgp;->K:Lfhg;

    .line 8
    .line 9
    iget-object v2, v1, Lpfx;->b:Lpgc;

    .line 10
    .line 11
    iget-object v8, v2, Lpgc;->i:Lpgb;

    .line 12
    .line 13
    sget-object v2, Lpgb;->f:Lpgb;

    .line 14
    .line 15
    if-ne v8, v2, :cond_0

    .line 16
    .line 17
    invoke-virtual {v1}, Lpfx;->n()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {v3}, Lfhg;->g()V

    .line 24
    .line 25
    .line 26
    :cond_0
    invoke-virtual {v1}, Lpfx;->e()I

    .line 27
    .line 28
    .line 29
    move-result v9

    .line 30
    invoke-virtual {v1}, Lpfx;->d()I

    .line 31
    .line 32
    .line 33
    move-result v10

    .line 34
    iget v11, v1, Lpfx;->d:I

    .line 35
    .line 36
    iget v12, v1, Lpfx;->e:I

    .line 37
    .line 38
    iget v2, v3, Lfhg;->d:I

    .line 39
    .line 40
    iget v4, v3, Lfhg;->c:I

    .line 41
    .line 42
    const/4 v13, 0x0

    .line 43
    :try_start_0
    iget v5, v3, Lfhg;->b:I

    .line 44
    .line 45
    invoke-virtual {v1}, Lpfx;->c()I

    .line 46
    .line 47
    .line 48
    move-result v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 49
    if-eq v5, v6, :cond_3

    .line 50
    .line 51
    iget-object v2, v3, Lfhg;->g:Landroid/text/SpannableStringBuilder;

    .line 52
    .line 53
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->clear()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->clearSpans()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-virtual {v2, v4}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 64
    .line 65
    .line 66
    if-ltz v11, :cond_1

    .line 67
    .line 68
    if-ltz v12, :cond_1

    .line 69
    .line 70
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    if-gt v11, v4, :cond_1

    .line 75
    .line 76
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    if-gt v12, v2, :cond_1

    .line 81
    .line 82
    if-ne v11, v12, :cond_2

    .line 83
    .line 84
    :cond_1
    move v11, v10

    .line 85
    move v12, v11

    .line 86
    :cond_2
    iget v2, v3, Lfhg;->d:I

    .line 87
    .line 88
    invoke-virtual {v1}, Lpfx;->c()I

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    iput v4, v3, Lfhg;->b:I

    .line 93
    .line 94
    iput v9, v3, Lfhg;->c:I

    .line 95
    .line 96
    iput v10, v3, Lfhg;->d:I

    .line 97
    .line 98
    iput v11, v3, Lfhg;->e:I

    .line 99
    .line 100
    iput v12, v3, Lfhg;->f:I

    .line 101
    .line 102
    if-ne v11, v12, :cond_26

    .line 103
    .line 104
    goto/16 :goto_2

    .line 105
    .line 106
    :cond_3
    :try_start_1
    invoke-virtual {v1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    iget-object v14, v3, Lfhg;->g:Landroid/text/SpannableStringBuilder;

    .line 111
    .line 112
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v6

    .line 116
    invoke-static {v5, v6}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 117
    .line 118
    .line 119
    move-result v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 120
    const/4 v6, 0x1

    .line 121
    if-eqz v5, :cond_8

    .line 122
    .line 123
    if-ltz v11, :cond_4

    .line 124
    .line 125
    if-ltz v12, :cond_4

    .line 126
    .line 127
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 128
    .line 129
    .line 130
    move-result v2

    .line 131
    if-gt v11, v2, :cond_4

    .line 132
    .line 133
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-gt v12, v2, :cond_4

    .line 138
    .line 139
    if-ne v11, v12, :cond_5

    .line 140
    .line 141
    :cond_4
    move v11, v10

    .line 142
    move v12, v11

    .line 143
    :cond_5
    iget v2, v3, Lfhg;->b:I

    .line 144
    .line 145
    invoke-virtual {v1}, Lpfx;->c()I

    .line 146
    .line 147
    .line 148
    move-result v4

    .line 149
    if-ne v2, v4, :cond_6

    .line 150
    .line 151
    iget v2, v3, Lfhg;->c:I

    .line 152
    .line 153
    if-ne v2, v9, :cond_6

    .line 154
    .line 155
    iget v2, v3, Lfhg;->d:I

    .line 156
    .line 157
    if-ne v2, v10, :cond_6

    .line 158
    .line 159
    move v6, v13

    .line 160
    :cond_6
    iget v2, v3, Lfhg;->d:I

    .line 161
    .line 162
    invoke-virtual {v1}, Lpfx;->c()I

    .line 163
    .line 164
    .line 165
    move-result v4

    .line 166
    iput v4, v3, Lfhg;->b:I

    .line 167
    .line 168
    iput v9, v3, Lfhg;->c:I

    .line 169
    .line 170
    iput v10, v3, Lfhg;->d:I

    .line 171
    .line 172
    iput v11, v3, Lfhg;->e:I

    .line 173
    .line 174
    iput v12, v3, Lfhg;->f:I

    .line 175
    .line 176
    if-ne v11, v12, :cond_7

    .line 177
    .line 178
    iput-boolean v13, v3, Lfhg;->k:Z

    .line 179
    .line 180
    :cond_7
    if-eqz v6, :cond_27

    .line 181
    .line 182
    goto/16 :goto_a

    .line 183
    .line 184
    :cond_8
    if-le v10, v9, :cond_b

    .line 185
    .line 186
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->clear()V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->clearSpans()V

    .line 190
    .line 191
    .line 192
    invoke-virtual {v1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    invoke-virtual {v14, v2}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 197
    .line 198
    .line 199
    if-ltz v11, :cond_9

    .line 200
    .line 201
    if-ltz v12, :cond_9

    .line 202
    .line 203
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    if-gt v11, v2, :cond_9

    .line 208
    .line 209
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 210
    .line 211
    .line 212
    move-result v2

    .line 213
    if-gt v12, v2, :cond_9

    .line 214
    .line 215
    if-ne v11, v12, :cond_a

    .line 216
    .line 217
    :cond_9
    move v11, v10

    .line 218
    move v12, v11

    .line 219
    :cond_a
    iget v2, v3, Lfhg;->d:I

    .line 220
    .line 221
    invoke-virtual {v1}, Lpfx;->c()I

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    iput v4, v3, Lfhg;->b:I

    .line 226
    .line 227
    iput v9, v3, Lfhg;->c:I

    .line 228
    .line 229
    iput v10, v3, Lfhg;->d:I

    .line 230
    .line 231
    iput v11, v3, Lfhg;->e:I

    .line 232
    .line 233
    iput v12, v3, Lfhg;->f:I

    .line 234
    .line 235
    if-ne v11, v12, :cond_26

    .line 236
    .line 237
    goto/16 :goto_2

    .line 238
    .line 239
    :cond_b
    :try_start_2
    iget v5, v3, Lfhg;->d:I

    .line 240
    .line 241
    if-ge v10, v5, :cond_12

    .line 242
    .line 243
    invoke-static {v14, v13, v10}, Lfhg;->b(Ljava/lang/CharSequence;II)Ljava/lang/CharSequence;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v2

    .line 251
    iget v4, v3, Lfhg;->d:I

    .line 252
    .line 253
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 254
    .line 255
    .line 256
    move-result v5

    .line 257
    invoke-static {v14, v4, v5}, Lfhg;->b(Ljava/lang/CharSequence;II)Ljava/lang/CharSequence;

    .line 258
    .line 259
    .line 260
    move-result-object v4

    .line 261
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object v4

    .line 265
    invoke-virtual {v1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 266
    .line 267
    .line 268
    move-result-object v5

    .line 269
    invoke-static {v5, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 270
    .line 271
    .line 272
    move-result v2

    .line 273
    if-eqz v2, :cond_d

    .line 274
    .line 275
    invoke-virtual {v1}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 276
    .line 277
    .line 278
    move-result-object v2

    .line 279
    invoke-static {v2, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 280
    .line 281
    .line 282
    move-result v2

    .line 283
    if-eqz v2, :cond_d

    .line 284
    .line 285
    iget-object v2, v3, Lfhg;->i:Landroid/text/SpannableString;

    .line 286
    .line 287
    if-nez v2, :cond_c

    .line 288
    .line 289
    new-instance v2, Landroid/text/SpannableString;

    .line 290
    .line 291
    invoke-direct {v2, v14}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 292
    .line 293
    .line 294
    iput-object v2, v3, Lfhg;->i:Landroid/text/SpannableString;

    .line 295
    .line 296
    iget v2, v3, Lfhg;->d:I

    .line 297
    .line 298
    iput v2, v3, Lfhg;->j:I

    .line 299
    .line 300
    :cond_c
    iget v2, v3, Lfhg;->d:I

    .line 301
    .line 302
    const-string v4, ""

    .line 303
    .line 304
    invoke-virtual {v3, v9, v2, v4}, Lfhg;->f(IILjava/lang/CharSequence;)V

    .line 305
    .line 306
    .line 307
    goto :goto_0

    .line 308
    :cond_d
    invoke-virtual {v3, v1}, Lfhg;->d(Lpfx;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 309
    .line 310
    .line 311
    move v6, v13

    .line 312
    :goto_0
    if-ltz v11, :cond_e

    .line 313
    .line 314
    if-ltz v12, :cond_e

    .line 315
    .line 316
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 317
    .line 318
    .line 319
    move-result v2

    .line 320
    if-gt v11, v2, :cond_e

    .line 321
    .line 322
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 323
    .line 324
    .line 325
    move-result v2

    .line 326
    if-gt v12, v2, :cond_e

    .line 327
    .line 328
    if-ne v11, v12, :cond_f

    .line 329
    .line 330
    :cond_e
    move v11, v10

    .line 331
    move v12, v11

    .line 332
    :cond_f
    iget v2, v3, Lfhg;->d:I

    .line 333
    .line 334
    invoke-virtual {v1}, Lpfx;->c()I

    .line 335
    .line 336
    .line 337
    move-result v4

    .line 338
    iput v4, v3, Lfhg;->b:I

    .line 339
    .line 340
    iput v9, v3, Lfhg;->c:I

    .line 341
    .line 342
    iput v10, v3, Lfhg;->d:I

    .line 343
    .line 344
    iput v11, v3, Lfhg;->e:I

    .line 345
    .line 346
    iput v12, v3, Lfhg;->f:I

    .line 347
    .line 348
    if-ne v11, v12, :cond_10

    .line 349
    .line 350
    iput-boolean v13, v3, Lfhg;->k:Z

    .line 351
    .line 352
    :cond_10
    if-eqz v6, :cond_11

    .line 353
    .line 354
    if-nez v10, :cond_27

    .line 355
    .line 356
    goto :goto_1

    .line 357
    :cond_11
    move v10, v2

    .line 358
    :goto_1
    invoke-virtual {v3, v10}, Lfhg;->e(I)V

    .line 359
    .line 360
    .line 361
    goto/16 :goto_b

    .line 362
    .line 363
    :cond_12
    if-le v2, v4, :cond_15

    .line 364
    .line 365
    if-ltz v11, :cond_13

    .line 366
    .line 367
    if-ltz v12, :cond_13

    .line 368
    .line 369
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 370
    .line 371
    .line 372
    move-result v2

    .line 373
    if-gt v11, v2, :cond_13

    .line 374
    .line 375
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 376
    .line 377
    .line 378
    move-result v2

    .line 379
    if-gt v12, v2, :cond_13

    .line 380
    .line 381
    if-ne v11, v12, :cond_14

    .line 382
    .line 383
    :cond_13
    move v11, v10

    .line 384
    move v12, v11

    .line 385
    :cond_14
    iget v2, v3, Lfhg;->d:I

    .line 386
    .line 387
    invoke-virtual {v1}, Lpfx;->c()I

    .line 388
    .line 389
    .line 390
    move-result v4

    .line 391
    iput v4, v3, Lfhg;->b:I

    .line 392
    .line 393
    iput v9, v3, Lfhg;->c:I

    .line 394
    .line 395
    iput v10, v3, Lfhg;->d:I

    .line 396
    .line 397
    iput v11, v3, Lfhg;->e:I

    .line 398
    .line 399
    iput v12, v3, Lfhg;->f:I

    .line 400
    .line 401
    if-ne v11, v12, :cond_26

    .line 402
    .line 403
    :goto_2
    iput-boolean v13, v3, Lfhg;->k:Z

    .line 404
    .line 405
    goto/16 :goto_a

    .line 406
    .line 407
    :cond_15
    :try_start_3
    iget v2, v3, Lfhg;->c:I

    .line 408
    .line 409
    if-le v9, v2, :cond_23

    .line 410
    .line 411
    iget v4, v3, Lfhg;->e:I

    .line 412
    .line 413
    iget v5, v3, Lfhg;->f:I

    .line 414
    .line 415
    if-ne v4, v5, :cond_23

    .line 416
    .line 417
    invoke-static {v14, v13, v2}, Lfhg;->b(Ljava/lang/CharSequence;II)Ljava/lang/CharSequence;

    .line 418
    .line 419
    .line 420
    move-result-object v2

    .line 421
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 422
    .line 423
    .line 424
    move-result-object v2

    .line 425
    iget v4, v3, Lfhg;->d:I

    .line 426
    .line 427
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 428
    .line 429
    .line 430
    move-result v5

    .line 431
    invoke-static {v14, v4, v5}, Lfhg;->b(Ljava/lang/CharSequence;II)Ljava/lang/CharSequence;

    .line 432
    .line 433
    .line 434
    move-result-object v4

    .line 435
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 436
    .line 437
    .line 438
    move-result-object v4

    .line 439
    invoke-virtual {v1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 440
    .line 441
    .line 442
    move-result-object v5

    .line 443
    iget v7, v3, Lfhg;->c:I

    .line 444
    .line 445
    invoke-static {v5, v13, v7}, Lfhg;->b(Ljava/lang/CharSequence;II)Ljava/lang/CharSequence;

    .line 446
    .line 447
    .line 448
    move-result-object v5

    .line 449
    invoke-interface {v5}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 450
    .line 451
    .line 452
    move-result-object v5

    .line 453
    invoke-static {v5, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 454
    .line 455
    .line 456
    move-result v2

    .line 457
    if-eqz v2, :cond_1f

    .line 458
    .line 459
    invoke-virtual {v1}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 460
    .line 461
    .line 462
    move-result-object v2

    .line 463
    invoke-static {v2, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 464
    .line 465
    .line 466
    move-result v2

    .line 467
    if-eqz v2, :cond_1f

    .line 468
    .line 469
    invoke-virtual {v1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 470
    .line 471
    .line 472
    move-result-object v2

    .line 473
    iget v4, v3, Lfhg;->c:I

    .line 474
    .line 475
    invoke-static {v2, v4, v9}, Lfhg;->b(Ljava/lang/CharSequence;II)Ljava/lang/CharSequence;

    .line 476
    .line 477
    .line 478
    move-result-object v15

    .line 479
    invoke-interface {v15}, Ljava/lang/CharSequence;->length()I

    .line 480
    .line 481
    .line 482
    move-result v16

    .line 483
    iget v2, v3, Lfhg;->c:I

    .line 484
    .line 485
    invoke-static {v14, v2}, Lfhg;->a(Ljava/lang/CharSequence;I)Landroid/util/Range;

    .line 486
    .line 487
    .line 488
    move-result-object v2

    .line 489
    if-eqz v2, :cond_16

    .line 490
    .line 491
    invoke-static {v14, v2}, Lfhg;->i(Landroid/text/Spanned;Landroid/util/Range;)Z

    .line 492
    .line 493
    .line 494
    move-result v4

    .line 495
    if-nez v4, :cond_19

    .line 496
    .line 497
    :cond_16
    iget v2, v3, Lfhg;->c:I

    .line 498
    .line 499
    const/4 v4, 0x0

    .line 500
    if-lez v2, :cond_17

    .line 501
    .line 502
    add-int/lit8 v2, v2, -0x1

    .line 503
    .line 504
    invoke-static {v14, v2}, Lfhg;->a(Ljava/lang/CharSequence;I)Landroid/util/Range;

    .line 505
    .line 506
    .line 507
    move-result-object v2

    .line 508
    if-eqz v2, :cond_17

    .line 509
    .line 510
    invoke-virtual {v2}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 511
    .line 512
    .line 513
    move-result-object v5

    .line 514
    check-cast v5, Ljava/lang/Integer;

    .line 515
    .line 516
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 517
    .line 518
    .line 519
    move-result v5

    .line 520
    iget v7, v3, Lfhg;->c:I

    .line 521
    .line 522
    if-ne v5, v7, :cond_17

    .line 523
    .line 524
    invoke-static {v14, v2}, Lfhg;->i(Landroid/text/Spanned;Landroid/util/Range;)Z

    .line 525
    .line 526
    .line 527
    move-result v5

    .line 528
    if-eqz v5, :cond_17

    .line 529
    .line 530
    if-lez v16, :cond_17

    .line 531
    .line 532
    invoke-interface {v15, v13}, Ljava/lang/CharSequence;->charAt(I)C

    .line 533
    .line 534
    .line 535
    move-result v5

    .line 536
    invoke-static {v5}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 537
    .line 538
    .line 539
    move-result v5

    .line 540
    if-nez v5, :cond_18

    .line 541
    .line 542
    :cond_17
    move-object v2, v4

    .line 543
    :cond_18
    if-nez v2, :cond_19

    .line 544
    .line 545
    iget v4, v3, Lfhg;->c:I

    .line 546
    .line 547
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 548
    .line 549
    .line 550
    move-result v5

    .line 551
    if-ge v4, v5, :cond_19

    .line 552
    .line 553
    iget v4, v3, Lfhg;->c:I

    .line 554
    .line 555
    add-int/2addr v4, v6

    .line 556
    invoke-static {v14, v4}, Lfhg;->a(Ljava/lang/CharSequence;I)Landroid/util/Range;

    .line 557
    .line 558
    .line 559
    move-result-object v4

    .line 560
    if-eqz v4, :cond_19

    .line 561
    .line 562
    invoke-virtual {v4}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 563
    .line 564
    .line 565
    move-result-object v5

    .line 566
    check-cast v5, Ljava/lang/Integer;

    .line 567
    .line 568
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 569
    .line 570
    .line 571
    move-result v5

    .line 572
    iget v6, v3, Lfhg;->c:I

    .line 573
    .line 574
    if-ne v5, v6, :cond_19

    .line 575
    .line 576
    invoke-static {v14, v4}, Lfhg;->i(Landroid/text/Spanned;Landroid/util/Range;)Z

    .line 577
    .line 578
    .line 579
    move-result v5

    .line 580
    if-eqz v5, :cond_19

    .line 581
    .line 582
    if-lez v16, :cond_19

    .line 583
    .line 584
    add-int/lit8 v5, v16, -0x1

    .line 585
    .line 586
    invoke-interface {v15, v5}, Ljava/lang/CharSequence;->charAt(I)C

    .line 587
    .line 588
    .line 589
    move-result v5

    .line 590
    invoke-static {v5}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 591
    .line 592
    .line 593
    move-result v5

    .line 594
    if-eqz v5, :cond_19

    .line 595
    .line 596
    move-object/from16 v17, v4

    .line 597
    .line 598
    goto :goto_3

    .line 599
    :cond_19
    move-object/from16 v17, v2

    .line 600
    .line 601
    :goto_3
    new-instance v2, Ljava/util/ArrayList;

    .line 602
    .line 603
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 604
    .line 605
    .line 606
    if-eqz v17, :cond_1c

    .line 607
    .line 608
    iget-object v4, v3, Lfhg;->h:Ljava/lang/Runnable;

    .line 609
    .line 610
    invoke-interface {v4}, Ljava/lang/Runnable;->run()V

    .line 611
    .line 612
    .line 613
    invoke-virtual/range {v17 .. v17}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 614
    .line 615
    .line 616
    move-result-object v4

    .line 617
    check-cast v4, Ljava/lang/Integer;

    .line 618
    .line 619
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 620
    .line 621
    .line 622
    move-result v4

    .line 623
    invoke-virtual/range {v17 .. v17}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 624
    .line 625
    .line 626
    move-result-object v5

    .line 627
    check-cast v5, Ljava/lang/Integer;

    .line 628
    .line 629
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 630
    .line 631
    .line 632
    move-result v5

    .line 633
    const-class v6, Lfhf;

    .line 634
    .line 635
    invoke-virtual {v14, v4, v5, v6}, Landroid/text/SpannableStringBuilder;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    move-result-object v6

    .line 639
    check-cast v6, [Lfhf;

    .line 640
    .line 641
    array-length v7, v6

    .line 642
    :goto_4
    if-ge v13, v7, :cond_1c

    .line 643
    .line 644
    move-object/from16 v18, v2

    .line 645
    .line 646
    aget-object v2, v6, v13
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 647
    .line 648
    move-object/from16 v19, v3

    .line 649
    .line 650
    :try_start_4
    invoke-virtual {v14, v2}, Landroid/text/SpannableStringBuilder;->getSpanStart(Ljava/lang/Object;)I

    .line 651
    .line 652
    .line 653
    move-result v3

    .line 654
    move-object/from16 v20, v6

    .line 655
    .line 656
    invoke-virtual {v14, v2}, Landroid/text/SpannableStringBuilder;->getSpanEnd(Ljava/lang/Object;)I

    .line 657
    .line 658
    .line 659
    move-result v6

    .line 660
    move/from16 v21, v7

    .line 661
    .line 662
    invoke-virtual {v14, v2}, Landroid/text/SpannableStringBuilder;->getSpanFlags(Ljava/lang/Object;)I

    .line 663
    .line 664
    .line 665
    move-result v7

    .line 666
    invoke-virtual {v14, v2}, Landroid/text/SpannableStringBuilder;->removeSpan(Ljava/lang/Object;)V

    .line 667
    .line 668
    .line 669
    if-ge v3, v4, :cond_1a

    .line 670
    .line 671
    new-instance v2, Lfhf;

    .line 672
    .line 673
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 674
    .line 675
    .line 676
    invoke-virtual {v14, v2, v3, v4, v7}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 677
    .line 678
    .line 679
    :cond_1a
    if-le v6, v5, :cond_1b

    .line 680
    .line 681
    move v2, v4

    .line 682
    add-int v4, v5, v16

    .line 683
    .line 684
    add-int v6, v6, v16

    .line 685
    .line 686
    move v3, v2

    .line 687
    new-instance v2, Lfhd;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 688
    .line 689
    move/from16 v22, v5

    .line 690
    .line 691
    move v5, v6

    .line 692
    move v6, v7

    .line 693
    const/4 v7, 0x1

    .line 694
    move/from16 v23, v13

    .line 695
    .line 696
    move-object/from16 v13, v18

    .line 697
    .line 698
    move/from16 v18, v3

    .line 699
    .line 700
    move-object/from16 v3, v19

    .line 701
    .line 702
    :try_start_5
    invoke-direct/range {v2 .. v7}, Lfhd;-><init>(Lfhg;IIII)V

    .line 703
    .line 704
    .line 705
    invoke-interface {v13, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 706
    .line 707
    .line 708
    goto :goto_5

    .line 709
    :cond_1b
    move/from16 v22, v5

    .line 710
    .line 711
    move/from16 v23, v13

    .line 712
    .line 713
    move-object/from16 v13, v18

    .line 714
    .line 715
    move-object/from16 v3, v19

    .line 716
    .line 717
    move/from16 v18, v4

    .line 718
    .line 719
    :goto_5
    add-int/lit8 v2, v23, 0x1

    .line 720
    .line 721
    move-object v4, v13

    .line 722
    move v13, v2

    .line 723
    move-object v2, v4

    .line 724
    move/from16 v4, v18

    .line 725
    .line 726
    move-object/from16 v6, v20

    .line 727
    .line 728
    move/from16 v7, v21

    .line 729
    .line 730
    move/from16 v5, v22

    .line 731
    .line 732
    goto :goto_4

    .line 733
    :catchall_0
    move-exception v0

    .line 734
    move-object/from16 v3, v19

    .line 735
    .line 736
    goto/16 :goto_c

    .line 737
    .line 738
    :cond_1c
    move-object v13, v2

    .line 739
    iget v2, v3, Lfhg;->c:I

    .line 740
    .line 741
    invoke-virtual {v14, v2, v15}, Landroid/text/SpannableStringBuilder;->insert(ILjava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 742
    .line 743
    .line 744
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 745
    .line 746
    .line 747
    move-result v2

    .line 748
    const/4 v4, 0x0

    .line 749
    :goto_6
    if-ge v4, v2, :cond_1d

    .line 750
    .line 751
    invoke-interface {v13, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 752
    .line 753
    .line 754
    move-result-object v5

    .line 755
    check-cast v5, Ljava/lang/Runnable;

    .line 756
    .line 757
    invoke-interface {v5}, Ljava/lang/Runnable;->run()V

    .line 758
    .line 759
    .line 760
    add-int/lit8 v4, v4, 0x1

    .line 761
    .line 762
    goto :goto_6

    .line 763
    :cond_1d
    if-nez v17, :cond_20

    .line 764
    .line 765
    iget v2, v3, Lfhg;->c:I

    .line 766
    .line 767
    if-lez v16, :cond_20

    .line 768
    .line 769
    add-int v4, v2, v16

    .line 770
    .line 771
    const-class v5, Lfhf;

    .line 772
    .line 773
    invoke-virtual {v14, v2, v4, v5}, Landroid/text/SpannableStringBuilder;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v5

    .line 777
    check-cast v5, [Lfhf;

    .line 778
    .line 779
    array-length v6, v5

    .line 780
    const/4 v7, 0x0

    .line 781
    :goto_7
    if-ge v7, v6, :cond_20

    .line 782
    .line 783
    aget-object v13, v5, v7

    .line 784
    .line 785
    invoke-virtual {v14, v13}, Landroid/text/SpannableStringBuilder;->getSpanStart(Ljava/lang/Object;)I

    .line 786
    .line 787
    .line 788
    move-result v15

    .line 789
    move-object/from16 v16, v5

    .line 790
    .line 791
    invoke-virtual {v14, v13}, Landroid/text/SpannableStringBuilder;->getSpanEnd(Ljava/lang/Object;)I

    .line 792
    .line 793
    .line 794
    move-result v5

    .line 795
    if-ge v15, v2, :cond_1e

    .line 796
    .line 797
    if-le v5, v4, :cond_1e

    .line 798
    .line 799
    move/from16 v17, v6

    .line 800
    .line 801
    invoke-virtual {v14, v13}, Landroid/text/SpannableStringBuilder;->getSpanFlags(Ljava/lang/Object;)I

    .line 802
    .line 803
    .line 804
    move-result v6

    .line 805
    invoke-virtual {v14, v13}, Landroid/text/SpannableStringBuilder;->removeSpan(Ljava/lang/Object;)V

    .line 806
    .line 807
    .line 808
    new-instance v13, Lfhf;

    .line 809
    .line 810
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 811
    .line 812
    .line 813
    invoke-virtual {v14, v13, v15, v2, v6}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 814
    .line 815
    .line 816
    new-instance v13, Lfhf;

    .line 817
    .line 818
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 819
    .line 820
    .line 821
    invoke-virtual {v14, v13, v4, v5, v6}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 822
    .line 823
    .line 824
    goto :goto_8

    .line 825
    :cond_1e
    move/from16 v17, v6

    .line 826
    .line 827
    :goto_8
    add-int/lit8 v7, v7, 0x1

    .line 828
    .line 829
    move-object/from16 v5, v16

    .line 830
    .line 831
    move/from16 v6, v17

    .line 832
    .line 833
    goto :goto_7

    .line 834
    :cond_1f
    invoke-virtual {v3, v1}, Lfhg;->d(Lpfx;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 835
    .line 836
    .line 837
    :cond_20
    if-ltz v11, :cond_21

    .line 838
    .line 839
    if-ltz v12, :cond_21

    .line 840
    .line 841
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 842
    .line 843
    .line 844
    move-result v2

    .line 845
    if-gt v11, v2, :cond_21

    .line 846
    .line 847
    invoke-virtual {v14}, Landroid/text/SpannableStringBuilder;->length()I

    .line 848
    .line 849
    .line 850
    move-result v2

    .line 851
    if-gt v12, v2, :cond_21

    .line 852
    .line 853
    if-ne v11, v12, :cond_22

    .line 854
    .line 855
    :cond_21
    move v11, v10

    .line 856
    move v12, v11

    .line 857
    :cond_22
    iget v2, v3, Lfhg;->d:I

    .line 858
    .line 859
    invoke-virtual {v1}, Lpfx;->c()I

    .line 860
    .line 861
    .line 862
    move-result v4

    .line 863
    iput v4, v3, Lfhg;->b:I

    .line 864
    .line 865
    iput v9, v3, Lfhg;->c:I

    .line 866
    .line 867
    iput v10, v3, Lfhg;->d:I

    .line 868
    .line 869
    iput v11, v3, Lfhg;->e:I

    .line 870
    .line 871
    iput v12, v3, Lfhg;->f:I

    .line 872
    .line 873
    if-ne v11, v12, :cond_26

    .line 874
    .line 875
    goto :goto_9

    .line 876
    :cond_23
    :try_start_6
    invoke-virtual {v3, v1}, Lfhg;->d(Lpfx;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 877
    .line 878
    .line 879
    if-ltz v11, :cond_24

    .line 880
    .line 881
    if-ltz v12, :cond_24

    .line 882
    .line 883
    iget-object v2, v3, Lfhg;->g:Landroid/text/SpannableStringBuilder;

    .line 884
    .line 885
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 886
    .line 887
    .line 888
    move-result v4

    .line 889
    if-gt v11, v4, :cond_24

    .line 890
    .line 891
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 892
    .line 893
    .line 894
    move-result v2

    .line 895
    if-gt v12, v2, :cond_24

    .line 896
    .line 897
    if-ne v11, v12, :cond_25

    .line 898
    .line 899
    :cond_24
    move v11, v10

    .line 900
    move v12, v11

    .line 901
    :cond_25
    iget v2, v3, Lfhg;->d:I

    .line 902
    .line 903
    invoke-virtual {v1}, Lpfx;->c()I

    .line 904
    .line 905
    .line 906
    move-result v4

    .line 907
    iput v4, v3, Lfhg;->b:I

    .line 908
    .line 909
    iput v9, v3, Lfhg;->c:I

    .line 910
    .line 911
    iput v10, v3, Lfhg;->d:I

    .line 912
    .line 913
    iput v11, v3, Lfhg;->e:I

    .line 914
    .line 915
    iput v12, v3, Lfhg;->f:I

    .line 916
    .line 917
    if-ne v11, v12, :cond_26

    .line 918
    .line 919
    :goto_9
    const/4 v4, 0x0

    .line 920
    iput-boolean v4, v3, Lfhg;->k:Z

    .line 921
    .line 922
    :cond_26
    :goto_a
    invoke-virtual {v3, v2}, Lfhg;->e(I)V

    .line 923
    .line 924
    .line 925
    :cond_27
    :goto_b
    sget-object v2, Lpgb;->f:Lpgb;

    .line 926
    .line 927
    if-eq v8, v2, :cond_2a

    .line 928
    .line 929
    sget-object v2, Lpgb;->h:Lpgb;

    .line 930
    .line 931
    if-eq v8, v2, :cond_2a

    .line 932
    .line 933
    iget-object v0, v0, Lfgh;->a:Lfgp;

    .line 934
    .line 935
    iget-object v2, v0, Lfgp;->m:Lffr;

    .line 936
    .line 937
    sget-object v3, Lpvy;->a:Lpvy;

    .line 938
    .line 939
    invoke-virtual {v2, v3}, Lffr;->A(Lpvy;)V

    .line 940
    .line 941
    .line 942
    sget-object v3, Lpgb;->b:Lpgb;

    .line 943
    .line 944
    if-eq v8, v3, :cond_28

    .line 945
    .line 946
    const/4 v4, 0x0

    .line 947
    iput-boolean v4, v2, Lffr;->t:Z

    .line 948
    .line 949
    :cond_28
    invoke-virtual {v1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 950
    .line 951
    .line 952
    move-result-object v2

    .line 953
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 954
    .line 955
    .line 956
    move-result-object v2

    .line 957
    iget-object v3, v0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 958
    .line 959
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 960
    .line 961
    .line 962
    iget-object v3, v0, Lfgp;->l:Lvjf;

    .line 963
    .line 964
    invoke-virtual {v3, v2}, Lvjf;->d(Ljava/lang/String;)V

    .line 965
    .line 966
    .line 967
    iget-object v3, v0, Lfgp;->V:Ljava/lang/String;

    .line 968
    .line 969
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 970
    .line 971
    .line 972
    move-result v3

    .line 973
    if-nez v3, :cond_29

    .line 974
    .line 975
    invoke-virtual {v1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 976
    .line 977
    .line 978
    move-result-object v1

    .line 979
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 980
    .line 981
    .line 982
    move-result-object v1

    .line 983
    iget-object v3, v0, Lfgp;->V:Ljava/lang/String;

    .line 984
    .line 985
    invoke-virtual {v1, v3}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 986
    .line 987
    .line 988
    move-result v1

    .line 989
    if-nez v1, :cond_2a

    .line 990
    .line 991
    :cond_29
    invoke-static {v2}, Lfgp;->C(Ljava/lang/String;)Z

    .line 992
    .line 993
    .line 994
    move-result v1

    .line 995
    iput-boolean v1, v0, Lfgp;->H:Z

    .line 996
    .line 997
    iget-object v1, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 998
    .line 999
    if-eqz v1, :cond_2a

    .line 1000
    .line 1001
    new-instance v2, Lffl;

    .line 1002
    .line 1003
    const/4 v3, 0x6

    .line 1004
    invoke-direct {v2, v0, v3}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 1005
    .line 1006
    .line 1007
    invoke-virtual {v1, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->post(Ljava/lang/Runnable;)Z

    .line 1008
    .line 1009
    .line 1010
    :cond_2a
    return-void

    .line 1011
    :catchall_1
    move-exception v0

    .line 1012
    :goto_c
    if-ltz v11, :cond_2b

    .line 1013
    .line 1014
    if-ltz v12, :cond_2b

    .line 1015
    .line 1016
    iget-object v2, v3, Lfhg;->g:Landroid/text/SpannableStringBuilder;

    .line 1017
    .line 1018
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 1019
    .line 1020
    .line 1021
    move-result v4

    .line 1022
    if-gt v11, v4, :cond_2b

    .line 1023
    .line 1024
    invoke-virtual {v2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 1025
    .line 1026
    .line 1027
    move-result v2

    .line 1028
    if-gt v12, v2, :cond_2b

    .line 1029
    .line 1030
    if-ne v11, v12, :cond_2c

    .line 1031
    .line 1032
    :cond_2b
    move v11, v10

    .line 1033
    move v12, v11

    .line 1034
    :cond_2c
    iget v2, v3, Lfhg;->d:I

    .line 1035
    .line 1036
    invoke-virtual {v1}, Lpfx;->c()I

    .line 1037
    .line 1038
    .line 1039
    move-result v1

    .line 1040
    iput v1, v3, Lfhg;->b:I

    .line 1041
    .line 1042
    iput v9, v3, Lfhg;->c:I

    .line 1043
    .line 1044
    iput v10, v3, Lfhg;->d:I

    .line 1045
    .line 1046
    iput v11, v3, Lfhg;->e:I

    .line 1047
    .line 1048
    iput v12, v3, Lfhg;->f:I

    .line 1049
    .line 1050
    if-ne v11, v12, :cond_2d

    .line 1051
    .line 1052
    const/4 v4, 0x0

    .line 1053
    iput-boolean v4, v3, Lfhg;->k:Z

    .line 1054
    .line 1055
    :cond_2d
    invoke-virtual {v3, v2}, Lfhg;->e(I)V

    .line 1056
    .line 1057
    .line 1058
    throw v0
.end method


# virtual methods
.method protected final a(Lpfx;)V
    .locals 1

    .line 1
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-direct {p0, p1}, Lfgh;->e(Lpfx;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method protected final b(Lpfx;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lfgh;->e(Lpfx;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
