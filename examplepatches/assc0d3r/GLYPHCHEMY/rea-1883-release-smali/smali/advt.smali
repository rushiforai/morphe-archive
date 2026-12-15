.class public final Ladvt;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Ladzj;->a:Ladzj;

    .line 2
    .line 3
    const-string v0, "\"\\"

    .line 4
    .line 5
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 6
    .line 7
    .line 8
    const-string v0, "\t ,="

    .line 9
    .line 10
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public static final a(Ladsj;Ladss;Ladsq;)V
    .locals 46

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    const-string v1, "headers"

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    sget-object v2, Ladsj;->a:Ladsj;

    .line 11
    .line 12
    move-object/from16 v3, p0

    .line 13
    .line 14
    if-eq v3, v2, :cond_47

    .line 15
    .line 16
    sget-object v2, Ladsh;->a:Ljava/util/regex/Pattern;

    .line 17
    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    const-string v1, "Set-Cookie"

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ladsq;->c(Ljava/lang/String;)Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    const/4 v4, 0x0

    .line 34
    move v5, v4

    .line 35
    const/4 v6, 0x0

    .line 36
    :goto_0
    if-ge v5, v2, :cond_44

    .line 37
    .line 38
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    move-object v7, v0

    .line 43
    check-cast v7, Ljava/lang/String;

    .line 44
    .line 45
    const-string v0, "setCookie"

    .line 46
    .line 47
    invoke-static {v7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 51
    .line 52
    .line 53
    move-result-wide v8

    .line 54
    invoke-static {v7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const/16 v10, 0x3b

    .line 58
    .line 59
    const/4 v11, 0x6

    .line 60
    invoke-static {v7, v10, v4, v11}, Ladto;->p(Ljava/lang/String;CII)I

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    const/16 v12, 0x3d

    .line 65
    .line 66
    const/4 v13, 0x2

    .line 67
    invoke-static {v7, v12, v0, v13}, Ladto;->p(Ljava/lang/String;CII)I

    .line 68
    .line 69
    .line 70
    move-result v14

    .line 71
    if-eq v14, v0, :cond_2

    .line 72
    .line 73
    invoke-static {v7, v4, v14}, Ladto;->i(Ljava/lang/String;II)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v16

    .line 77
    invoke-interface/range {v16 .. v16}, Ljava/lang/CharSequence;->length()I

    .line 78
    .line 79
    .line 80
    move-result v15

    .line 81
    if-eqz v15, :cond_2

    .line 82
    .line 83
    invoke-static/range {v16 .. v16}, Ladto;->c(Ljava/lang/String;)I

    .line 84
    .line 85
    .line 86
    move-result v15

    .line 87
    const/4 v3, -0x1

    .line 88
    if-ne v15, v3, :cond_2

    .line 89
    .line 90
    add-int/lit8 v14, v14, 0x1

    .line 91
    .line 92
    invoke-static {v7, v14, v0}, Ladto;->i(Ljava/lang/String;II)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v17

    .line 96
    invoke-static/range {v17 .. v17}, Ladto;->c(Ljava/lang/String;)I

    .line 97
    .line 98
    .line 99
    move-result v14

    .line 100
    if-eq v14, v3, :cond_3

    .line 101
    .line 102
    :cond_2
    move-object/from16 v38, v1

    .line 103
    .line 104
    move/from16 v39, v2

    .line 105
    .line 106
    move v9, v4

    .line 107
    move/from16 v41, v5

    .line 108
    .line 109
    move-object/from16 v42, v6

    .line 110
    .line 111
    goto/16 :goto_12

    .line 112
    .line 113
    :cond_3
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 114
    .line 115
    .line 116
    move-result v14

    .line 117
    add-int/lit8 v0, v0, 0x1

    .line 118
    .line 119
    const-wide/16 v18, -0x1

    .line 120
    .line 121
    const-wide v20, 0xe677d21fdbffL

    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    move/from16 v26, v4

    .line 127
    .line 128
    move/from16 v28, v26

    .line 129
    .line 130
    move/from16 v30, v28

    .line 131
    .line 132
    move-wide/from16 v22, v18

    .line 133
    .line 134
    move-wide/from16 v24, v20

    .line 135
    .line 136
    const/4 v11, 0x0

    .line 137
    const/16 v27, 0x0

    .line 138
    .line 139
    const/16 v29, 0x1

    .line 140
    .line 141
    const/16 v31, 0x0

    .line 142
    .line 143
    :goto_1
    const-wide v32, 0x7fffffffffffffffL

    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    const-string v13, "."

    .line 149
    .line 150
    const-wide/high16 v34, -0x8000000000000000L

    .line 151
    .line 152
    if-ge v0, v14, :cond_22

    .line 153
    .line 154
    invoke-static {v7, v10, v0, v14}, Ladto;->a(Ljava/lang/String;CII)I

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    invoke-static {v7, v12, v0, v3}, Ladto;->a(Ljava/lang/String;CII)I

    .line 159
    .line 160
    .line 161
    move-result v10

    .line 162
    invoke-static {v7, v0, v10}, Ladto;->i(Ljava/lang/String;II)Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    if-ge v10, v3, :cond_4

    .line 167
    .line 168
    add-int/lit8 v10, v10, 0x1

    .line 169
    .line 170
    invoke-static {v7, v10, v3}, Ladto;->i(Ljava/lang/String;II)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v10

    .line 174
    goto :goto_2

    .line 175
    :cond_4
    const-string v10, ""

    .line 176
    .line 177
    :goto_2
    const-string v12, "expires"

    .line 178
    .line 179
    invoke-static {v0, v12}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 180
    .line 181
    .line 182
    move-result v12

    .line 183
    const-string v15, "Failed requirement."

    .line 184
    .line 185
    if-eqz v12, :cond_16

    .line 186
    .line 187
    :try_start_0
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    invoke-static {v10, v4, v0, v4}, Lzzj;->b(Ljava/lang/String;IIZ)I

    .line 192
    .line 193
    .line 194
    move-result v12

    .line 195
    sget-object v13, Ladsh;->d:Ljava/util/regex/Pattern;

    .line 196
    .line 197
    invoke-virtual {v13, v10}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 198
    .line 199
    .line 200
    move-result-object v4
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 201
    move-object/from16 v38, v1

    .line 202
    .line 203
    move/from16 v39, v2

    .line 204
    .line 205
    move/from16 v40, v3

    .line 206
    .line 207
    move/from16 v41, v5

    .line 208
    .line 209
    move-object/from16 v42, v6

    .line 210
    .line 211
    move-object/from16 v43, v7

    .line 212
    .line 213
    const/4 v1, -0x1

    .line 214
    const/4 v2, -0x1

    .line 215
    const/4 v3, -0x1

    .line 216
    const/4 v5, -0x1

    .line 217
    const/4 v6, -0x1

    .line 218
    const/4 v7, -0x1

    .line 219
    :goto_3
    if-ge v12, v0, :cond_d

    .line 220
    .line 221
    move-wide/from16 v44, v8

    .line 222
    .line 223
    add-int/lit8 v8, v12, 0x1

    .line 224
    .line 225
    const/4 v9, 0x1

    .line 226
    :try_start_1
    invoke-static {v10, v8, v0, v9}, Lzzj;->b(Ljava/lang/String;IIZ)I

    .line 227
    .line 228
    .line 229
    move-result v8

    .line 230
    invoke-virtual {v4, v12, v8}, Ljava/util/regex/Matcher;->region(II)Ljava/util/regex/Matcher;
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_2

    .line 231
    .line 232
    .line 233
    const-string v12, "group(...)"

    .line 234
    .line 235
    const/4 v9, -0x1

    .line 236
    if-ne v2, v9, :cond_6

    .line 237
    .line 238
    :try_start_2
    invoke-virtual {v4, v13}, Ljava/util/regex/Matcher;->usePattern(Ljava/util/regex/Pattern;)Ljava/util/regex/Matcher;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    invoke-virtual {v2}, Ljava/util/regex/Matcher;->matches()Z

    .line 243
    .line 244
    .line 245
    move-result v2

    .line 246
    if-eqz v2, :cond_5

    .line 247
    .line 248
    const/4 v9, 0x1

    .line 249
    invoke-virtual {v4, v9}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object v2

    .line 253
    invoke-static {v2, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 257
    .line 258
    .line 259
    move-result v2

    .line 260
    const/4 v6, 0x2

    .line 261
    invoke-virtual {v4, v6}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object v7

    .line 265
    invoke-static {v7, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    invoke-static {v7}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 269
    .line 270
    .line 271
    move-result v6

    .line 272
    const/4 v7, 0x3

    .line 273
    invoke-virtual {v4, v7}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v7

    .line 277
    invoke-static {v7, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    invoke-static {v7}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 281
    .line 282
    .line 283
    move-result v7

    .line 284
    goto/16 :goto_5

    .line 285
    .line 286
    :cond_5
    const/4 v2, -0x1

    .line 287
    const/4 v9, -0x1

    .line 288
    :cond_6
    if-ne v5, v9, :cond_8

    .line 289
    .line 290
    sget-object v5, Ladsh;->c:Ljava/util/regex/Pattern;

    .line 291
    .line 292
    invoke-virtual {v4, v5}, Ljava/util/regex/Matcher;->usePattern(Ljava/util/regex/Pattern;)Ljava/util/regex/Matcher;

    .line 293
    .line 294
    .line 295
    move-result-object v5

    .line 296
    invoke-virtual {v5}, Ljava/util/regex/Matcher;->matches()Z

    .line 297
    .line 298
    .line 299
    move-result v5

    .line 300
    if-eqz v5, :cond_7

    .line 301
    .line 302
    const/4 v9, 0x1

    .line 303
    invoke-virtual {v4, v9}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object v5

    .line 307
    invoke-static {v5, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 311
    .line 312
    .line 313
    move-result v5

    .line 314
    goto :goto_5

    .line 315
    :cond_7
    const/4 v5, -0x1

    .line 316
    const/4 v9, -0x1

    .line 317
    :cond_8
    if-ne v3, v9, :cond_a

    .line 318
    .line 319
    sget-object v3, Ladsh;->b:Ljava/util/regex/Pattern;

    .line 320
    .line 321
    invoke-virtual {v4, v3}, Ljava/util/regex/Matcher;->usePattern(Ljava/util/regex/Pattern;)Ljava/util/regex/Matcher;

    .line 322
    .line 323
    .line 324
    move-result-object v9

    .line 325
    invoke-virtual {v9}, Ljava/util/regex/Matcher;->matches()Z

    .line 326
    .line 327
    .line 328
    move-result v9

    .line 329
    if-eqz v9, :cond_9

    .line 330
    .line 331
    move/from16 v32, v2

    .line 332
    .line 333
    const/4 v9, 0x1

    .line 334
    invoke-virtual {v4, v9}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v2

    .line 338
    invoke-static {v2, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    sget-object v9, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 342
    .line 343
    const-string v12, "US"

    .line 344
    .line 345
    invoke-static {v9, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {v2, v9}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 349
    .line 350
    .line 351
    move-result-object v2

    .line 352
    const-string v9, "toLowerCase(...)"

    .line 353
    .line 354
    invoke-static {v2, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    invoke-virtual {v3}, Ljava/util/regex/Pattern;->pattern()Ljava/lang/String;

    .line 358
    .line 359
    .line 360
    move-result-object v3

    .line 361
    const-string v9, "pattern(...)"

    .line 362
    .line 363
    invoke-static {v3, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    const/4 v9, 0x0

    .line 367
    invoke-static {v3, v2, v9, v9}, Lacyo;->ab(Ljava/lang/CharSequence;Ljava/lang/String;IZ)I

    .line 368
    .line 369
    .line 370
    move-result v2

    .line 371
    div-int/lit8 v2, v2, 0x4

    .line 372
    .line 373
    move v3, v2

    .line 374
    goto :goto_4

    .line 375
    :cond_9
    const/4 v3, -0x1

    .line 376
    const/4 v9, -0x1

    .line 377
    :cond_a
    move/from16 v32, v2

    .line 378
    .line 379
    if-ne v1, v9, :cond_c

    .line 380
    .line 381
    sget-object v1, Ladsh;->a:Ljava/util/regex/Pattern;

    .line 382
    .line 383
    invoke-virtual {v4, v1}, Ljava/util/regex/Matcher;->usePattern(Ljava/util/regex/Pattern;)Ljava/util/regex/Matcher;

    .line 384
    .line 385
    .line 386
    move-result-object v1

    .line 387
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->matches()Z

    .line 388
    .line 389
    .line 390
    move-result v1

    .line 391
    if-eqz v1, :cond_b

    .line 392
    .line 393
    const/4 v9, 0x1

    .line 394
    invoke-virtual {v4, v9}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 395
    .line 396
    .line 397
    move-result-object v1

    .line 398
    invoke-static {v1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 402
    .line 403
    .line 404
    move-result v1

    .line 405
    goto :goto_4

    .line 406
    :cond_b
    move/from16 v2, v32

    .line 407
    .line 408
    const/4 v1, -0x1

    .line 409
    goto :goto_5

    .line 410
    :cond_c
    :goto_4
    move/from16 v2, v32

    .line 411
    .line 412
    :goto_5
    add-int/lit8 v8, v8, 0x1

    .line 413
    .line 414
    const/4 v9, 0x0

    .line 415
    invoke-static {v10, v8, v0, v9}, Lzzj;->b(Ljava/lang/String;IIZ)I

    .line 416
    .line 417
    .line 418
    move-result v12

    .line 419
    move-wide/from16 v8, v44

    .line 420
    .line 421
    goto/16 :goto_3

    .line 422
    .line 423
    :cond_d
    move-wide/from16 v44, v8

    .line 424
    .line 425
    const/16 v0, 0x46

    .line 426
    .line 427
    if-lt v1, v0, :cond_e

    .line 428
    .line 429
    const/16 v4, 0x64

    .line 430
    .line 431
    if-ge v1, v4, :cond_e

    .line 432
    .line 433
    add-int/lit16 v1, v1, 0x76c

    .line 434
    .line 435
    :cond_e
    if-ltz v1, :cond_f

    .line 436
    .line 437
    if-ge v1, v0, :cond_f

    .line 438
    .line 439
    add-int/lit16 v1, v1, 0x7d0

    .line 440
    .line 441
    :cond_f
    const/16 v0, 0x641

    .line 442
    .line 443
    if-lt v1, v0, :cond_15

    .line 444
    .line 445
    const/4 v9, -0x1

    .line 446
    if-eq v3, v9, :cond_14

    .line 447
    .line 448
    if-lez v5, :cond_13

    .line 449
    .line 450
    const/16 v0, 0x20

    .line 451
    .line 452
    if-ge v5, v0, :cond_13

    .line 453
    .line 454
    if-ltz v2, :cond_12

    .line 455
    .line 456
    const/16 v0, 0x18

    .line 457
    .line 458
    if-ge v2, v0, :cond_12

    .line 459
    .line 460
    if-ltz v6, :cond_11

    .line 461
    .line 462
    const/16 v0, 0x3c

    .line 463
    .line 464
    if-ge v6, v0, :cond_11

    .line 465
    .line 466
    if-ltz v7, :cond_10

    .line 467
    .line 468
    if-ge v7, v0, :cond_10

    .line 469
    .line 470
    new-instance v0, Ljava/util/GregorianCalendar;

    .line 471
    .line 472
    sget-object v4, Ladtq;->a:Ljava/util/TimeZone;

    .line 473
    .line 474
    invoke-direct {v0, v4}, Ljava/util/GregorianCalendar;-><init>(Ljava/util/TimeZone;)V

    .line 475
    .line 476
    .line 477
    const/4 v9, 0x0

    .line 478
    invoke-virtual {v0, v9}, Ljava/util/GregorianCalendar;->setLenient(Z)V

    .line 479
    .line 480
    .line 481
    const/4 v9, 0x1

    .line 482
    invoke-virtual {v0, v9, v1}, Ljava/util/GregorianCalendar;->set(II)V

    .line 483
    .line 484
    .line 485
    add-int/lit8 v3, v3, -0x1

    .line 486
    .line 487
    const/4 v1, 0x2

    .line 488
    invoke-virtual {v0, v1, v3}, Ljava/util/GregorianCalendar;->set(II)V

    .line 489
    .line 490
    .line 491
    const/4 v3, 0x5

    .line 492
    invoke-virtual {v0, v3, v5}, Ljava/util/GregorianCalendar;->set(II)V

    .line 493
    .line 494
    .line 495
    const/16 v3, 0xb

    .line 496
    .line 497
    invoke-virtual {v0, v3, v2}, Ljava/util/GregorianCalendar;->set(II)V

    .line 498
    .line 499
    .line 500
    const/16 v2, 0xc

    .line 501
    .line 502
    invoke-virtual {v0, v2, v6}, Ljava/util/GregorianCalendar;->set(II)V

    .line 503
    .line 504
    .line 505
    const/16 v2, 0xd

    .line 506
    .line 507
    invoke-virtual {v0, v2, v7}, Ljava/util/GregorianCalendar;->set(II)V

    .line 508
    .line 509
    .line 510
    const/16 v2, 0xe

    .line 511
    .line 512
    const/4 v9, 0x0

    .line 513
    invoke-virtual {v0, v2, v9}, Ljava/util/GregorianCalendar;->set(II)V

    .line 514
    .line 515
    .line 516
    invoke-virtual {v0}, Ljava/util/GregorianCalendar;->getTimeInMillis()J

    .line 517
    .line 518
    .line 519
    move-result-wide v24

    .line 520
    goto/16 :goto_6

    .line 521
    .line 522
    :cond_10
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 523
    .line 524
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 525
    .line 526
    .line 527
    throw v0

    .line 528
    :cond_11
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 529
    .line 530
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 531
    .line 532
    .line 533
    throw v0

    .line 534
    :cond_12
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 535
    .line 536
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 537
    .line 538
    .line 539
    throw v0

    .line 540
    :cond_13
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 541
    .line 542
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 543
    .line 544
    .line 545
    throw v0

    .line 546
    :cond_14
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 547
    .line 548
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 549
    .line 550
    .line 551
    throw v0

    .line 552
    :cond_15
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 553
    .line 554
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 555
    .line 556
    .line 557
    throw v0
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_2

    .line 558
    :catch_0
    move-object/from16 v38, v1

    .line 559
    .line 560
    move/from16 v39, v2

    .line 561
    .line 562
    move/from16 v40, v3

    .line 563
    .line 564
    move/from16 v41, v5

    .line 565
    .line 566
    move-object/from16 v42, v6

    .line 567
    .line 568
    move-object/from16 v43, v7

    .line 569
    .line 570
    move-wide/from16 v44, v8

    .line 571
    .line 572
    goto/16 :goto_7

    .line 573
    .line 574
    :cond_16
    move-object/from16 v38, v1

    .line 575
    .line 576
    move/from16 v39, v2

    .line 577
    .line 578
    move/from16 v40, v3

    .line 579
    .line 580
    move/from16 v41, v5

    .line 581
    .line 582
    move-object/from16 v42, v6

    .line 583
    .line 584
    move-object/from16 v43, v7

    .line 585
    .line 586
    move-wide/from16 v44, v8

    .line 587
    .line 588
    const-string v2, "max-age"

    .line 589
    .line 590
    invoke-static {v0, v2}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 591
    .line 592
    .line 593
    move-result v2

    .line 594
    if-eqz v2, :cond_1a

    .line 595
    .line 596
    :try_start_3
    invoke-static {v10}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 597
    .line 598
    .line 599
    move-result-wide v2
    :try_end_3
    .catch Ljava/lang/NumberFormatException; {:try_start_3 .. :try_end_3} :catch_1

    .line 600
    const-wide/16 v4, 0x0

    .line 601
    .line 602
    cmp-long v0, v2, v4

    .line 603
    .line 604
    if-lez v0, :cond_17

    .line 605
    .line 606
    move-wide/from16 v22, v2

    .line 607
    .line 608
    goto :goto_6

    .line 609
    :catch_1
    move-exception v0

    .line 610
    :try_start_4
    new-instance v2, Laday;

    .line 611
    .line 612
    const-string v3, "-?\\d+"

    .line 613
    .line 614
    invoke-direct {v2, v3}, Laday;-><init>(Ljava/lang/String;)V

    .line 615
    .line 616
    .line 617
    invoke-virtual {v2, v10}, Laday;->e(Ljava/lang/CharSequence;)Z

    .line 618
    .line 619
    .line 620
    move-result v2

    .line 621
    if-eqz v2, :cond_19

    .line 622
    .line 623
    const-string v0, "-"

    .line 624
    .line 625
    const/4 v9, 0x0

    .line 626
    invoke-static {v10, v0, v9}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 627
    .line 628
    .line 629
    move-result v0

    .line 630
    if-eqz v0, :cond_18

    .line 631
    .line 632
    :cond_17
    move-wide/from16 v22, v34

    .line 633
    .line 634
    goto :goto_6

    .line 635
    :cond_18
    move-wide/from16 v22, v32

    .line 636
    .line 637
    :goto_6
    const/16 v30, 0x1

    .line 638
    .line 639
    goto :goto_7

    .line 640
    :cond_19
    throw v0
    :try_end_4
    .catch Ljava/lang/NumberFormatException; {:try_start_4 .. :try_end_4} :catch_2

    .line 641
    :cond_1a
    const-string v2, "domain"

    .line 642
    .line 643
    invoke-static {v0, v2}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 644
    .line 645
    .line 646
    move-result v2

    .line 647
    if-eqz v2, :cond_1d

    .line 648
    .line 649
    const/4 v9, 0x0

    .line 650
    :try_start_5
    invoke-static {v10, v13, v9}, Lacyo;->W(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 651
    .line 652
    .line 653
    move-result v0

    .line 654
    if-nez v0, :cond_1c

    .line 655
    .line 656
    invoke-static {v10, v13}, Lacyo;->ae(Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 657
    .line 658
    .line 659
    move-result-object v0

    .line 660
    invoke-static {v0}, Ladtn;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 661
    .line 662
    .line 663
    move-result-object v0

    .line 664
    if-eqz v0, :cond_1b

    .line 665
    .line 666
    move-object v11, v0

    .line 667
    const/16 v29, 0x0

    .line 668
    .line 669
    goto :goto_7

    .line 670
    :cond_1b
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 671
    .line 672
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 673
    .line 674
    .line 675
    throw v0

    .line 676
    :cond_1c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 677
    .line 678
    invoke-direct {v0, v15}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 679
    .line 680
    .line 681
    throw v0
    :try_end_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_5 .. :try_end_5} :catch_2

    .line 682
    :cond_1d
    const-string v2, "path"

    .line 683
    .line 684
    invoke-static {v0, v2}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 685
    .line 686
    .line 687
    move-result v2

    .line 688
    if-eqz v2, :cond_1e

    .line 689
    .line 690
    move-object/from16 v27, v10

    .line 691
    .line 692
    goto :goto_7

    .line 693
    :cond_1e
    const-string v2, "secure"

    .line 694
    .line 695
    invoke-static {v0, v2}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 696
    .line 697
    .line 698
    move-result v2

    .line 699
    if-eqz v2, :cond_1f

    .line 700
    .line 701
    const/16 v26, 0x1

    .line 702
    .line 703
    goto :goto_7

    .line 704
    :cond_1f
    const-string v2, "httponly"

    .line 705
    .line 706
    invoke-static {v0, v2}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 707
    .line 708
    .line 709
    move-result v2

    .line 710
    if-eqz v2, :cond_20

    .line 711
    .line 712
    const/16 v28, 0x1

    .line 713
    .line 714
    goto :goto_7

    .line 715
    :cond_20
    const-string v2, "samesite"

    .line 716
    .line 717
    invoke-static {v0, v2}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 718
    .line 719
    .line 720
    move-result v0

    .line 721
    if-eqz v0, :cond_21

    .line 722
    .line 723
    move-object/from16 v31, v10

    .line 724
    .line 725
    :catch_2
    :cond_21
    :goto_7
    add-int/lit8 v0, v40, 0x1

    .line 726
    .line 727
    move-object/from16 v1, v38

    .line 728
    .line 729
    move/from16 v2, v39

    .line 730
    .line 731
    move/from16 v5, v41

    .line 732
    .line 733
    move-object/from16 v6, v42

    .line 734
    .line 735
    move-object/from16 v7, v43

    .line 736
    .line 737
    move-wide/from16 v8, v44

    .line 738
    .line 739
    const/4 v4, 0x0

    .line 740
    const/16 v10, 0x3b

    .line 741
    .line 742
    const/16 v12, 0x3d

    .line 743
    .line 744
    goto/16 :goto_1

    .line 745
    .line 746
    :cond_22
    move-object/from16 v38, v1

    .line 747
    .line 748
    move/from16 v39, v2

    .line 749
    .line 750
    move/from16 v41, v5

    .line 751
    .line 752
    move-object/from16 v42, v6

    .line 753
    .line 754
    move-wide/from16 v44, v8

    .line 755
    .line 756
    cmp-long v0, v22, v34

    .line 757
    .line 758
    if-nez v0, :cond_23

    .line 759
    .line 760
    move-object/from16 v1, p1

    .line 761
    .line 762
    move-wide/from16 v18, v34

    .line 763
    .line 764
    goto :goto_8

    .line 765
    :cond_23
    cmp-long v0, v22, v18

    .line 766
    .line 767
    if-eqz v0, :cond_26

    .line 768
    .line 769
    const-wide v0, 0x20c49ba5e353f7L

    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    cmp-long v0, v22, v0

    .line 775
    .line 776
    if-gtz v0, :cond_24

    .line 777
    .line 778
    const-wide/16 v0, 0x3e8

    .line 779
    .line 780
    mul-long v32, v22, v0

    .line 781
    .line 782
    :cond_24
    add-long v8, v44, v32

    .line 783
    .line 784
    cmp-long v0, v8, v44

    .line 785
    .line 786
    if-ltz v0, :cond_25

    .line 787
    .line 788
    cmp-long v0, v8, v20

    .line 789
    .line 790
    if-gtz v0, :cond_25

    .line 791
    .line 792
    move-object/from16 v1, p1

    .line 793
    .line 794
    move-wide/from16 v18, v8

    .line 795
    .line 796
    goto :goto_8

    .line 797
    :cond_25
    move-object/from16 v1, p1

    .line 798
    .line 799
    move-wide/from16 v18, v20

    .line 800
    .line 801
    goto :goto_8

    .line 802
    :cond_26
    move-object/from16 v1, p1

    .line 803
    .line 804
    move-wide/from16 v18, v24

    .line 805
    .line 806
    :goto_8
    iget-object v0, v1, Ladss;->b:Ljava/lang/String;

    .line 807
    .line 808
    const/16 v2, 0x2e

    .line 809
    .line 810
    if-nez v11, :cond_27

    .line 811
    .line 812
    move-object v11, v0

    .line 813
    goto :goto_9

    .line 814
    :cond_27
    invoke-static {v0, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 815
    .line 816
    .line 817
    move-result v3

    .line 818
    if-nez v3, :cond_28

    .line 819
    .line 820
    const/4 v9, 0x0

    .line 821
    invoke-static {v0, v11, v9}, Lacyo;->W(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 822
    .line 823
    .line 824
    move-result v3

    .line 825
    if-eqz v3, :cond_3c

    .line 826
    .line 827
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 828
    .line 829
    .line 830
    move-result v3

    .line 831
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 832
    .line 833
    .line 834
    move-result v4

    .line 835
    sub-int/2addr v3, v4

    .line 836
    const/16 v36, -0x1

    .line 837
    .line 838
    add-int/lit8 v3, v3, -0x1

    .line 839
    .line 840
    invoke-virtual {v0, v3}, Ljava/lang/String;->charAt(I)C

    .line 841
    .line 842
    .line 843
    move-result v3

    .line 844
    if-ne v3, v2, :cond_3c

    .line 845
    .line 846
    invoke-static {v0}, Ladtn;->b(Ljava/lang/String;)Z

    .line 847
    .line 848
    .line 849
    move-result v3

    .line 850
    if-nez v3, :cond_3c

    .line 851
    .line 852
    :cond_28
    :goto_9
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 853
    .line 854
    .line 855
    move-result v0

    .line 856
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 857
    .line 858
    .line 859
    move-result v3

    .line 860
    if-eq v0, v3, :cond_3f

    .line 861
    .line 862
    sget-object v0, Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;->c:Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;

    .line 863
    .line 864
    invoke-static {v11}, Ljava/net/IDN;->toUnicode(Ljava/lang/String;)Ljava/lang/String;

    .line 865
    .line 866
    .line 867
    move-result-object v3

    .line 868
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 869
    .line 870
    .line 871
    invoke-virtual {v0, v3}, Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;->a(Ljava/lang/String;)Ljava/util/List;

    .line 872
    .line 873
    .line 874
    move-result-object v3

    .line 875
    iget-object v4, v0, Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;->d:Ladyf;

    .line 876
    .line 877
    move-object v5, v4

    .line 878
    check-cast v5, Ladye;

    .line 879
    .line 880
    iget-object v6, v5, Ladye;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 881
    .line 882
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 883
    .line 884
    .line 885
    move-result v7

    .line 886
    if-nez v7, :cond_29

    .line 887
    .line 888
    const/4 v7, 0x0

    .line 889
    const/4 v9, 0x1

    .line 890
    invoke-virtual {v6, v7, v9}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 891
    .line 892
    .line 893
    move-result v6

    .line 894
    if-eqz v6, :cond_29

    .line 895
    .line 896
    invoke-virtual {v5}, Ladye;->c()V

    .line 897
    .line 898
    .line 899
    goto :goto_a

    .line 900
    :cond_29
    :try_start_6
    move-object v6, v4

    .line 901
    check-cast v6, Ladye;

    .line 902
    .line 903
    iget-object v6, v6, Ladye;->b:Ljava/util/concurrent/CountDownLatch;

    .line 904
    .line 905
    invoke-virtual {v6}, Ljava/util/concurrent/CountDownLatch;->await()V
    :try_end_6
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_3

    .line 906
    .line 907
    .line 908
    goto :goto_a

    .line 909
    :catch_3
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 910
    .line 911
    .line 912
    move-result-object v6

    .line 913
    invoke-virtual {v6}, Ljava/lang/Thread;->interrupt()V

    .line 914
    .line 915
    .line 916
    :goto_a
    iget-object v6, v5, Ladye;->c:Ladzj;

    .line 917
    .line 918
    if-eqz v6, :cond_3e

    .line 919
    .line 920
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 921
    .line 922
    .line 923
    move-result v6

    .line 924
    new-array v7, v6, [Ladzj;

    .line 925
    .line 926
    const/4 v8, 0x0

    .line 927
    :goto_b
    if-ge v8, v6, :cond_2a

    .line 928
    .line 929
    sget-object v9, Ladzj;->a:Ladzj;

    .line 930
    .line 931
    invoke-interface {v3, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 932
    .line 933
    .line 934
    move-result-object v9

    .line 935
    check-cast v9, Ljava/lang/String;

    .line 936
    .line 937
    invoke-static {v9}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 938
    .line 939
    .line 940
    move-result-object v9

    .line 941
    aput-object v9, v7, v8

    .line 942
    .line 943
    add-int/lit8 v8, v8, 0x1

    .line 944
    .line 945
    goto :goto_b

    .line 946
    :cond_2a
    const/4 v8, 0x0

    .line 947
    :goto_c
    if-ge v8, v6, :cond_2b

    .line 948
    .line 949
    invoke-interface {v4}, Ladyf;->a()Ladzj;

    .line 950
    .line 951
    .line 952
    move-result-object v9

    .line 953
    invoke-static {v9, v7, v8}, Lzzl;->c(Ladzj;[Ladzj;I)Ljava/lang/String;

    .line 954
    .line 955
    .line 956
    move-result-object v9

    .line 957
    if-nez v9, :cond_2c

    .line 958
    .line 959
    add-int/lit8 v8, v8, 0x1

    .line 960
    .line 961
    goto :goto_c

    .line 962
    :cond_2b
    const/4 v9, 0x0

    .line 963
    :cond_2c
    const/4 v8, 0x1

    .line 964
    if-le v6, v8, :cond_2d

    .line 965
    .line 966
    invoke-virtual {v7}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 967
    .line 968
    .line 969
    move-result-object v8

    .line 970
    check-cast v8, [Ladzj;

    .line 971
    .line 972
    array-length v10, v8

    .line 973
    const/16 v36, -0x1

    .line 974
    .line 975
    add-int/lit8 v10, v10, -0x1

    .line 976
    .line 977
    const/4 v12, 0x0

    .line 978
    :goto_d
    if-ge v12, v10, :cond_2d

    .line 979
    .line 980
    sget-object v14, Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;->a:Ladzj;

    .line 981
    .line 982
    aput-object v14, v8, v12

    .line 983
    .line 984
    invoke-interface {v4}, Ladyf;->a()Ladzj;

    .line 985
    .line 986
    .line 987
    move-result-object v14

    .line 988
    invoke-static {v14, v8, v12}, Lzzl;->c(Ladzj;[Ladzj;I)Ljava/lang/String;

    .line 989
    .line 990
    .line 991
    move-result-object v14

    .line 992
    if-nez v14, :cond_2e

    .line 993
    .line 994
    add-int/lit8 v12, v12, 0x1

    .line 995
    .line 996
    goto :goto_d

    .line 997
    :cond_2d
    const/4 v14, 0x0

    .line 998
    :cond_2e
    if-eqz v14, :cond_30

    .line 999
    .line 1000
    add-int/lit8 v6, v6, -0x1

    .line 1001
    .line 1002
    const/4 v4, 0x0

    .line 1003
    :goto_e
    if-ge v4, v6, :cond_30

    .line 1004
    .line 1005
    iget-object v8, v5, Ladye;->d:Ladzj;

    .line 1006
    .line 1007
    if-nez v8, :cond_2f

    .line 1008
    .line 1009
    const-string v8, "exceptionBytes"

    .line 1010
    .line 1011
    invoke-static {v8}, Lacyo;->j(Ljava/lang/String;)V

    .line 1012
    .line 1013
    .line 1014
    const/4 v8, 0x0

    .line 1015
    :cond_2f
    invoke-static {v8, v7, v4}, Lzzl;->c(Ladzj;[Ladzj;I)Ljava/lang/String;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v8

    .line 1019
    if-nez v8, :cond_31

    .line 1020
    .line 1021
    add-int/lit8 v4, v4, 0x1

    .line 1022
    .line 1023
    goto :goto_e

    .line 1024
    :cond_30
    const/4 v8, 0x0

    .line 1025
    :cond_31
    const/4 v4, 0x1

    .line 1026
    if-eqz v8, :cond_32

    .line 1027
    .line 1028
    new-array v5, v4, [C

    .line 1029
    .line 1030
    const/4 v7, 0x0

    .line 1031
    aput-char v2, v5, v7

    .line 1032
    .line 1033
    const-string v2, "!"

    .line 1034
    .line 1035
    invoke-virtual {v2, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1036
    .line 1037
    .line 1038
    move-result-object v2

    .line 1039
    invoke-static {v2, v5, v7}, Lacyo;->aw(Ljava/lang/CharSequence;[CI)Ljava/util/List;

    .line 1040
    .line 1041
    .line 1042
    move-result-object v2

    .line 1043
    goto :goto_f

    .line 1044
    :cond_32
    const/4 v7, 0x0

    .line 1045
    if-nez v9, :cond_33

    .line 1046
    .line 1047
    if-nez v14, :cond_34

    .line 1048
    .line 1049
    sget-object v2, Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;->b:Ljava/util/List;

    .line 1050
    .line 1051
    goto :goto_f

    .line 1052
    :cond_33
    new-array v5, v4, [C

    .line 1053
    .line 1054
    aput-char v2, v5, v7

    .line 1055
    .line 1056
    invoke-static {v9, v5, v7}, Lacyo;->aw(Ljava/lang/CharSequence;[CI)Ljava/util/List;

    .line 1057
    .line 1058
    .line 1059
    move-result-object v5

    .line 1060
    if-nez v5, :cond_35

    .line 1061
    .line 1062
    :cond_34
    sget-object v5, Lacuo;->a:Lacuo;

    .line 1063
    .line 1064
    :cond_35
    if-eqz v14, :cond_36

    .line 1065
    .line 1066
    new-array v6, v4, [C

    .line 1067
    .line 1068
    aput-char v2, v6, v7

    .line 1069
    .line 1070
    invoke-static {v14, v6, v7}, Lacyo;->aw(Ljava/lang/CharSequence;[CI)Ljava/util/List;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v2

    .line 1074
    if-nez v2, :cond_37

    .line 1075
    .line 1076
    :cond_36
    sget-object v2, Lacuo;->a:Lacuo;

    .line 1077
    .line 1078
    :cond_37
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1079
    .line 1080
    .line 1081
    move-result v4

    .line 1082
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1083
    .line 1084
    .line 1085
    move-result v6

    .line 1086
    if-le v4, v6, :cond_38

    .line 1087
    .line 1088
    move-object v2, v5

    .line 1089
    :cond_38
    :goto_f
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 1090
    .line 1091
    .line 1092
    move-result v4

    .line 1093
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1094
    .line 1095
    .line 1096
    move-result v5

    .line 1097
    const/16 v6, 0x21

    .line 1098
    .line 1099
    const/4 v9, 0x0

    .line 1100
    if-ne v4, v5, :cond_39

    .line 1101
    .line 1102
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v4

    .line 1106
    check-cast v4, Ljava/lang/String;

    .line 1107
    .line 1108
    invoke-virtual {v4, v9}, Ljava/lang/String;->charAt(I)C

    .line 1109
    .line 1110
    .line 1111
    move-result v4

    .line 1112
    if-eq v4, v6, :cond_39

    .line 1113
    .line 1114
    const/4 v0, 0x0

    .line 1115
    goto :goto_11

    .line 1116
    :cond_39
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v4

    .line 1120
    check-cast v4, Ljava/lang/String;

    .line 1121
    .line 1122
    invoke-virtual {v4, v9}, Ljava/lang/String;->charAt(I)C

    .line 1123
    .line 1124
    .line 1125
    move-result v4

    .line 1126
    if-ne v4, v6, :cond_3a

    .line 1127
    .line 1128
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 1129
    .line 1130
    .line 1131
    move-result v3

    .line 1132
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1133
    .line 1134
    .line 1135
    move-result v2

    .line 1136
    goto :goto_10

    .line 1137
    :cond_3a
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 1138
    .line 1139
    .line 1140
    move-result v3

    .line 1141
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1142
    .line 1143
    .line 1144
    move-result v2

    .line 1145
    const/16 v37, 0x1

    .line 1146
    .line 1147
    add-int/lit8 v2, v2, 0x1

    .line 1148
    .line 1149
    :goto_10
    sub-int/2addr v3, v2

    .line 1150
    invoke-virtual {v0, v11}, Lokhttp3/internal/publicsuffix/PublicSuffixDatabase;->a(Ljava/lang/String;)Ljava/util/List;

    .line 1151
    .line 1152
    .line 1153
    move-result-object v0

    .line 1154
    invoke-static {v0}, Lzws;->bk(Ljava/lang/Iterable;)Ladah;

    .line 1155
    .line 1156
    .line 1157
    move-result-object v0

    .line 1158
    if-ltz v3, :cond_3d

    .line 1159
    .line 1160
    if-eqz v3, :cond_3b

    .line 1161
    .line 1162
    new-instance v2, Ladaa;

    .line 1163
    .line 1164
    invoke-direct {v2, v0, v3}, Ladaa;-><init>(Ladah;I)V

    .line 1165
    .line 1166
    .line 1167
    move-object v0, v2

    .line 1168
    :cond_3b
    invoke-static {v0, v13}, Lzyr;->j(Ladah;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 1169
    .line 1170
    .line 1171
    move-result-object v0

    .line 1172
    :goto_11
    if-nez v0, :cond_3f

    .line 1173
    .line 1174
    :cond_3c
    const/4 v9, 0x0

    .line 1175
    :goto_12
    const/4 v15, 0x0

    .line 1176
    goto :goto_14

    .line 1177
    :cond_3d
    const-string v0, "Requested element count "

    .line 1178
    .line 1179
    const-string v1, " is less than zero."

    .line 1180
    .line 1181
    invoke-static {v3, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v0

    .line 1185
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 1186
    .line 1187
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1188
    .line 1189
    .line 1190
    throw v1

    .line 1191
    :cond_3e
    check-cast v4, Ladyg;

    .line 1192
    .line 1193
    iget-object v0, v4, Ladyg;->g:Laeaa;

    .line 1194
    .line 1195
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 1196
    .line 1197
    new-instance v2, Ljava/lang/StringBuilder;

    .line 1198
    .line 1199
    const-string v3, "Unable to load "

    .line 1200
    .line 1201
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1202
    .line 1203
    .line 1204
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 1205
    .line 1206
    .line 1207
    const-string v0, " resource."

    .line 1208
    .line 1209
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1210
    .line 1211
    .line 1212
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1213
    .line 1214
    .line 1215
    move-result-object v0

    .line 1216
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1217
    .line 1218
    .line 1219
    iget-object v0, v5, Ladye;->e:Ljava/io/IOException;

    .line 1220
    .line 1221
    invoke-virtual {v1, v0}, Ljava/lang/IllegalStateException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 1222
    .line 1223
    .line 1224
    throw v1

    .line 1225
    :cond_3f
    const-string v0, "/"

    .line 1226
    .line 1227
    move-object/from16 v2, v27

    .line 1228
    .line 1229
    const/4 v9, 0x0

    .line 1230
    if-eqz v2, :cond_40

    .line 1231
    .line 1232
    invoke-static {v2, v0, v9}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 1233
    .line 1234
    .line 1235
    move-result v3

    .line 1236
    if-eqz v3, :cond_40

    .line 1237
    .line 1238
    move-object/from16 v21, v2

    .line 1239
    .line 1240
    goto :goto_13

    .line 1241
    :cond_40
    invoke-virtual {v1}, Ladss;->b()Ljava/lang/String;

    .line 1242
    .line 1243
    .line 1244
    move-result-object v2

    .line 1245
    const/16 v3, 0x2f

    .line 1246
    .line 1247
    const/4 v4, 0x6

    .line 1248
    invoke-static {v2, v3, v9, v4}, Lacyo;->at(Ljava/lang/CharSequence;CII)I

    .line 1249
    .line 1250
    .line 1251
    move-result v3

    .line 1252
    if-eqz v3, :cond_41

    .line 1253
    .line 1254
    invoke-virtual {v2, v9, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v0

    .line 1258
    const-string v2, "substring(...)"

    .line 1259
    .line 1260
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1261
    .line 1262
    .line 1263
    :cond_41
    move-object/from16 v21, v0

    .line 1264
    .line 1265
    :goto_13
    new-instance v15, Ladsh;

    .line 1266
    .line 1267
    move-object/from16 v20, v11

    .line 1268
    .line 1269
    move/from16 v22, v26

    .line 1270
    .line 1271
    move/from16 v23, v28

    .line 1272
    .line 1273
    move/from16 v25, v29

    .line 1274
    .line 1275
    move/from16 v24, v30

    .line 1276
    .line 1277
    move-object/from16 v26, v31

    .line 1278
    .line 1279
    invoke-direct/range {v15 .. v26}, Ladsh;-><init>(Ljava/lang/String;Ljava/lang/String;JLjava/lang/String;Ljava/lang/String;ZZZZLjava/lang/String;)V

    .line 1280
    .line 1281
    .line 1282
    :goto_14
    if-nez v15, :cond_42

    .line 1283
    .line 1284
    move-object/from16 v6, v42

    .line 1285
    .line 1286
    goto :goto_16

    .line 1287
    :cond_42
    if-nez v42, :cond_43

    .line 1288
    .line 1289
    new-instance v0, Ljava/util/ArrayList;

    .line 1290
    .line 1291
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 1292
    .line 1293
    .line 1294
    move-object v6, v0

    .line 1295
    goto :goto_15

    .line 1296
    :cond_43
    move-object/from16 v6, v42

    .line 1297
    .line 1298
    :goto_15
    invoke-interface {v6, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1299
    .line 1300
    .line 1301
    :goto_16
    add-int/lit8 v5, v41, 0x1

    .line 1302
    .line 1303
    move v4, v9

    .line 1304
    move-object/from16 v1, v38

    .line 1305
    .line 1306
    move/from16 v2, v39

    .line 1307
    .line 1308
    goto/16 :goto_0

    .line 1309
    .line 1310
    :cond_44
    move-object/from16 v42, v6

    .line 1311
    .line 1312
    if-eqz v42, :cond_45

    .line 1313
    .line 1314
    invoke-static/range {v42 .. v42}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 1315
    .line 1316
    .line 1317
    move-result-object v3

    .line 1318
    const-string v0, "unmodifiableList(...)"

    .line 1319
    .line 1320
    invoke-static {v3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1321
    .line 1322
    .line 1323
    goto :goto_17

    .line 1324
    :cond_45
    const/4 v3, 0x0

    .line 1325
    :goto_17
    if-nez v3, :cond_46

    .line 1326
    .line 1327
    sget-object v3, Lacuo;->a:Lacuo;

    .line 1328
    .line 1329
    :cond_46
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 1330
    .line 1331
    .line 1332
    :cond_47
    return-void
.end method

.method public static final b(Ladtd;)Z
    .locals 8

    .line 1
    iget-object v0, p0, Ladtd;->a:Ladsz;

    .line 2
    .line 3
    iget-object v0, v0, Ladsz;->b:Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "HEAD"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-nez v0, :cond_3

    .line 13
    .line 14
    iget v0, p0, Ladtd;->d:I

    .line 15
    .line 16
    const/16 v2, 0x64

    .line 17
    .line 18
    const/4 v3, 0x1

    .line 19
    if-lt v0, v2, :cond_0

    .line 20
    .line 21
    const/16 v2, 0xc8

    .line 22
    .line 23
    if-lt v0, v2, :cond_1

    .line 24
    .line 25
    :cond_0
    const/16 v2, 0xcc

    .line 26
    .line 27
    if-eq v0, v2, :cond_1

    .line 28
    .line 29
    const/16 v2, 0x130

    .line 30
    .line 31
    if-ne v0, v2, :cond_2

    .line 32
    .line 33
    :cond_1
    invoke-static {p0}, Ladtq;->a(Ladtd;)J

    .line 34
    .line 35
    .line 36
    move-result-wide v4

    .line 37
    const-wide/16 v6, -0x1

    .line 38
    .line 39
    cmp-long v0, v4, v6

    .line 40
    .line 41
    if-nez v0, :cond_2

    .line 42
    .line 43
    const-string v0, "Transfer-Encoding"

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    const-string v0, "chunked"

    .line 50
    .line 51
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    if-eqz p0, :cond_3

    .line 56
    .line 57
    :cond_2
    move v1, v3

    .line 58
    :cond_3
    return v1
.end method
