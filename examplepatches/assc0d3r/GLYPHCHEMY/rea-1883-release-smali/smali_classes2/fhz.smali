.class public final Lfhz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Ljava/util/regex/Pattern;

.field private static final c:Ljava/util/regex/Pattern;

.field private static final d:Lwsg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/AgenticDictationSurroundingTextManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfhz;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "(?:\\r?\\n)+"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfhz;->b:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "^\u200b[^\\r\\n]*(?: \\u279E|\\u2190 )(?:\\r?\\n|$)"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfhz;->c:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    const/16 v0, 0x2c

    .line 26
    .line 27
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lfhz;->d:Lwsg;

    .line 40
    .line 41
    return-void
.end method

.method public static a(Lpfg;Z)Lpgo;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lpgo;->a:Lpgo;

    .line 8
    .line 9
    return-object v0

    .line 10
    :cond_0
    sget-object v2, Lndf;->V:Lomh;

    .line 11
    .line 12
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Ljava/lang/Long;

    .line 17
    .line 18
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 19
    .line 20
    .line 21
    move-result-wide v2

    .line 22
    invoke-static {v2, v3}, Lxku;->aE(J)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const/4 v3, 0x1

    .line 27
    const/4 v4, 0x0

    .line 28
    if-eq v3, v1, :cond_1

    .line 29
    .line 30
    move v5, v4

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    move v5, v2

    .line 33
    :goto_0
    invoke-interface {v0, v2, v5, v4}, Lpfg;->m(III)Lpgo;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-interface {v0}, Lpfg;->l()Landroid/view/inputmethod/EditorInfo;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    invoke-static {v5}, Lodi;->G(Landroid/view/inputmethod/EditorInfo;)Z

    .line 42
    .line 43
    .line 44
    move-result v6

    .line 45
    const-string v7, ""

    .line 46
    .line 47
    if-eqz v2, :cond_3

    .line 48
    .line 49
    if-eqz v1, :cond_3

    .line 50
    .line 51
    if-eqz v6, :cond_3

    .line 52
    .line 53
    invoke-virtual {v2}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 54
    .line 55
    .line 56
    move-result-object v8

    .line 57
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 58
    .line 59
    .line 60
    move-result v9

    .line 61
    if-nez v9, :cond_3

    .line 62
    .line 63
    sget-object v9, Lfhz;->c:Ljava/util/regex/Pattern;

    .line 64
    .line 65
    invoke-virtual {v9, v8}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 66
    .line 67
    .line 68
    move-result-object v9

    .line 69
    invoke-virtual {v9}, Ljava/util/regex/Matcher;->find()Z

    .line 70
    .line 71
    .line 72
    move-result v10

    .line 73
    if-eqz v10, :cond_3

    .line 74
    .line 75
    invoke-virtual {v2}, Lpgo;->o()Ljava/lang/CharSequence;

    .line 76
    .line 77
    .line 78
    move-result-object v10

    .line 79
    invoke-virtual {v2}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 80
    .line 81
    .line 82
    move-result-object v11

    .line 83
    iget v12, v2, Lpgo;->e:I

    .line 84
    .line 85
    iget-boolean v2, v2, Lpgo;->g:Z

    .line 86
    .line 87
    if-nez v2, :cond_2

    .line 88
    .line 89
    invoke-virtual {v9}, Ljava/util/regex/Matcher;->end()I

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    invoke-interface {v8}, Ljava/lang/CharSequence;->length()I

    .line 94
    .line 95
    .line 96
    move-result v8

    .line 97
    if-lt v2, v8, :cond_2

    .line 98
    .line 99
    move v2, v4

    .line 100
    goto :goto_1

    .line 101
    :cond_2
    move v2, v3

    .line 102
    :goto_1
    invoke-static {v10, v7, v11, v12, v2}, Lpgo;->g(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;IZ)Lpgo;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    :cond_3
    sget-object v8, Lndf;->W:Lomh;

    .line 107
    .line 108
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v8

    .line 112
    check-cast v8, Ljava/lang/Long;

    .line 113
    .line 114
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 115
    .line 116
    .line 117
    move-result-wide v8

    .line 118
    invoke-static {v8, v9}, Lxku;->aE(J)I

    .line 119
    .line 120
    .line 121
    move-result v8

    .line 122
    const/4 v9, -0x1

    .line 123
    if-eqz v1, :cond_4

    .line 124
    .line 125
    sget-object v10, Lndf;->X:Lomh;

    .line 126
    .line 127
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v10

    .line 131
    check-cast v10, Ljava/lang/Long;

    .line 132
    .line 133
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 134
    .line 135
    .line 136
    move-result-wide v10

    .line 137
    invoke-static {v10, v11}, Lxku;->aE(J)I

    .line 138
    .line 139
    .line 140
    move-result v10

    .line 141
    goto :goto_2

    .line 142
    :cond_4
    move v10, v9

    .line 143
    :goto_2
    if-eqz v2, :cond_2b

    .line 144
    .line 145
    invoke-virtual {v2}, Lpgo;->p()Z

    .line 146
    .line 147
    .line 148
    move-result v11

    .line 149
    if-eqz v11, :cond_a

    .line 150
    .line 151
    if-eqz v1, :cond_5

    .line 152
    .line 153
    iget-boolean v0, v2, Lpgo;->g:Z

    .line 154
    .line 155
    if-nez v0, :cond_7

    .line 156
    .line 157
    invoke-virtual {v2}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    if-nez v0, :cond_6

    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_5
    invoke-interface {v0, v4, v3, v4}, Lpfg;->m(III)Lpgo;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    if-eqz v0, :cond_6

    .line 173
    .line 174
    invoke-virtual {v0}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    if-eqz v0, :cond_7

    .line 183
    .line 184
    :cond_6
    move v3, v4

    .line 185
    :cond_7
    :goto_3
    sget-object v0, Lndf;->T:Lomh;

    .line 186
    .line 187
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    check-cast v0, Ljava/lang/Boolean;

    .line 192
    .line 193
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    if-eqz v0, :cond_9

    .line 198
    .line 199
    invoke-virtual {v2}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    iget v1, v2, Lpgo;->e:I

    .line 204
    .line 205
    if-ltz v1, :cond_8

    .line 206
    .line 207
    invoke-virtual {v2}, Lpgo;->c()I

    .line 208
    .line 209
    .line 210
    move-result v9

    .line 211
    :cond_8
    invoke-static {v7, v7, v0, v9, v3}, Lpgo;->g(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;IZ)Lpgo;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    return-object v0

    .line 216
    :cond_9
    move-object v0, v2

    .line 217
    return-object v0

    .line 218
    :cond_a
    invoke-virtual {v2}, Lpgo;->p()Z

    .line 219
    .line 220
    .line 221
    move-result v11

    .line 222
    if-nez v11, :cond_2b

    .line 223
    .line 224
    if-nez v1, :cond_f

    .line 225
    .line 226
    invoke-interface {v0, v4, v3, v4}, Lpfg;->m(III)Lpgo;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    if-eqz v0, :cond_f

    .line 231
    .line 232
    invoke-virtual {v0}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 237
    .line 238
    .line 239
    move-result v11

    .line 240
    if-nez v11, :cond_c

    .line 241
    .line 242
    if-eqz v6, :cond_b

    .line 243
    .line 244
    invoke-interface {v0, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 245
    .line 246
    .line 247
    move-result v6

    .line 248
    const/16 v11, 0x200b

    .line 249
    .line 250
    if-eq v6, v11, :cond_c

    .line 251
    .line 252
    :cond_b
    move v6, v3

    .line 253
    goto :goto_4

    .line 254
    :cond_c
    move v6, v4

    .line 255
    :goto_4
    if-eqz v6, :cond_d

    .line 256
    .line 257
    invoke-interface {v0, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 258
    .line 259
    .line 260
    move-result v0

    .line 261
    goto :goto_5

    .line 262
    :cond_d
    move v0, v4

    .line 263
    :goto_5
    if-eqz v6, :cond_e

    .line 264
    .line 265
    const/16 v11, 0xa

    .line 266
    .line 267
    if-eq v0, v11, :cond_e

    .line 268
    .line 269
    const/16 v11, 0xd

    .line 270
    .line 271
    if-eq v0, v11, :cond_e

    .line 272
    .line 273
    move v0, v3

    .line 274
    goto :goto_6

    .line 275
    :cond_e
    move v0, v4

    .line 276
    :goto_6
    invoke-virtual {v2}, Lpgo;->f()Lpgn;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    iput-boolean v6, v2, Lpgn;->f:Z

    .line 281
    .line 282
    new-instance v6, Lpgo;

    .line 283
    .line 284
    invoke-direct {v6, v2}, Lpgo;-><init>(Lpgn;)V

    .line 285
    .line 286
    .line 287
    move v2, v0

    .line 288
    move-object v0, v6

    .line 289
    goto :goto_7

    .line 290
    :cond_f
    move-object v0, v2

    .line 291
    move v2, v4

    .line 292
    :goto_7
    if-eqz v1, :cond_11

    .line 293
    .line 294
    if-eqz v5, :cond_10

    .line 295
    .line 296
    iget-object v1, v5, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 297
    .line 298
    goto :goto_8

    .line 299
    :cond_10
    const/4 v1, 0x0

    .line 300
    :goto_8
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 301
    .line 302
    .line 303
    move-result v5

    .line 304
    if-nez v5, :cond_11

    .line 305
    .line 306
    sget-object v5, Lfhz;->d:Lwsg;

    .line 307
    .line 308
    sget-object v6, Lndf;->Z:Lomh;

    .line 309
    .line 310
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v6

    .line 314
    check-cast v6, Ljava/lang/CharSequence;

    .line 315
    .line 316
    invoke-virtual {v5, v6}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 317
    .line 318
    .line 319
    move-result-object v5

    .line 320
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 321
    .line 322
    .line 323
    move-result-object v5

    .line 324
    invoke-static {v5, v1}, Lwcs;->aq(Ljava/util/Iterator;Ljava/lang/Object;)Z

    .line 325
    .line 326
    .line 327
    move-result v1

    .line 328
    if-eqz v1, :cond_11

    .line 329
    .line 330
    sget-object v1, Lfhz;->a:Lxhg;

    .line 331
    .line 332
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v1

    .line 336
    check-cast v1, Lxhd;

    .line 337
    .line 338
    const/16 v5, 0x78

    .line 339
    .line 340
    const-string v6, "AgenticDictationSurroundingTextManager.java"

    .line 341
    .line 342
    const-string v10, "com/google/android/apps/inputmethod/libs/agenticdictation/AgenticDictationSurroundingTextManager"

    .line 343
    .line 344
    const-string v11, "getSurroundingText"

    .line 345
    .line 346
    invoke-interface {v1, v10, v11, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 347
    .line 348
    .line 349
    move-result-object v1

    .line 350
    check-cast v1, Lxhd;

    .line 351
    .line 352
    const-string v5, "Force excluding after-cursor paragraphs for app"

    .line 353
    .line 354
    invoke-interface {v1, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    move v10, v4

    .line 358
    :cond_11
    if-gez v8, :cond_12

    .line 359
    .line 360
    if-ltz v10, :cond_2c

    .line 361
    .line 362
    :cond_12
    sget-object v1, Lndf;->Y:Lomh;

    .line 363
    .line 364
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v1

    .line 368
    check-cast v1, Ljava/lang/Long;

    .line 369
    .line 370
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 371
    .line 372
    .line 373
    move-result-wide v5

    .line 374
    invoke-static {v5, v6}, Lxku;->aE(J)I

    .line 375
    .line 376
    .line 377
    move-result v1

    .line 378
    invoke-virtual {v0}, Lpgo;->p()Z

    .line 379
    .line 380
    .line 381
    move-result v5

    .line 382
    if-nez v5, :cond_2d

    .line 383
    .line 384
    invoke-virtual {v0}, Lpgo;->o()Ljava/lang/CharSequence;

    .line 385
    .line 386
    .line 387
    move-result-object v5

    .line 388
    invoke-virtual {v0}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 389
    .line 390
    .line 391
    move-result-object v6

    .line 392
    invoke-static {v5}, Lfhz;->c(Ljava/lang/CharSequence;)Lwyx;

    .line 393
    .line 394
    .line 395
    move-result-object v11

    .line 396
    invoke-static {v6}, Lfhz;->c(Ljava/lang/CharSequence;)Lwyx;

    .line 397
    .line 398
    .line 399
    move-result-object v12

    .line 400
    invoke-virtual {v11}, Lwyx;->isEmpty()Z

    .line 401
    .line 402
    .line 403
    move-result v13

    .line 404
    if-eqz v13, :cond_13

    .line 405
    .line 406
    invoke-virtual {v12}, Lwyx;->isEmpty()Z

    .line 407
    .line 408
    .line 409
    move-result v13

    .line 410
    if-eqz v13, :cond_13

    .line 411
    .line 412
    iget v13, v0, Lpgo;->e:I

    .line 413
    .line 414
    if-nez v13, :cond_13

    .line 415
    .line 416
    iget-boolean v13, v0, Lpgo;->g:Z

    .line 417
    .line 418
    if-eqz v13, :cond_2d

    .line 419
    .line 420
    :cond_13
    invoke-virtual {v11}, Lwyx;->isEmpty()Z

    .line 421
    .line 422
    .line 423
    move-result v13

    .line 424
    if-nez v13, :cond_14

    .line 425
    .line 426
    invoke-static {v11}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v13

    .line 430
    check-cast v13, Lfhy;

    .line 431
    .line 432
    iget v13, v13, Lfhy;->b:I

    .line 433
    .line 434
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 435
    .line 436
    .line 437
    move-result v14

    .line 438
    if-ne v13, v14, :cond_14

    .line 439
    .line 440
    move v13, v3

    .line 441
    goto :goto_9

    .line 442
    :cond_14
    move v13, v4

    .line 443
    :goto_9
    invoke-virtual {v12}, Lwyx;->isEmpty()Z

    .line 444
    .line 445
    .line 446
    move-result v14

    .line 447
    if-nez v14, :cond_15

    .line 448
    .line 449
    invoke-virtual {v12, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v14

    .line 453
    check-cast v14, Lfhy;

    .line 454
    .line 455
    iget v14, v14, Lfhy;->a:I

    .line 456
    .line 457
    if-nez v14, :cond_15

    .line 458
    .line 459
    move v14, v3

    .line 460
    goto :goto_a

    .line 461
    :cond_15
    move v14, v4

    .line 462
    :goto_a
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 463
    .line 464
    .line 465
    move-result v15

    .line 466
    if-nez v15, :cond_16

    .line 467
    .line 468
    if-eqz v13, :cond_18

    .line 469
    .line 470
    :cond_16
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 471
    .line 472
    .line 473
    move-result v13

    .line 474
    if-nez v13, :cond_17

    .line 475
    .line 476
    if-eqz v14, :cond_18

    .line 477
    .line 478
    :cond_17
    if-nez v2, :cond_18

    .line 479
    .line 480
    move v2, v3

    .line 481
    goto :goto_b

    .line 482
    :cond_18
    move v2, v4

    .line 483
    :goto_b
    iget v13, v0, Lpgo;->e:I

    .line 484
    .line 485
    const/16 v14, 0x64

    .line 486
    .line 487
    if-ltz v8, :cond_1e

    .line 488
    .line 489
    move-object v15, v11

    .line 490
    check-cast v15, Lxed;

    .line 491
    .line 492
    iget v15, v15, Lxed;->d:I

    .line 493
    .line 494
    add-int/2addr v15, v9

    .line 495
    add-int/2addr v8, v2

    .line 496
    sub-int/2addr v15, v8

    .line 497
    if-ltz v15, :cond_19

    .line 498
    .line 499
    invoke-virtual {v11, v15}, Lwyx;->get(I)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object v2

    .line 503
    check-cast v2, Lfhy;

    .line 504
    .line 505
    iget v2, v2, Lfhy;->b:I

    .line 506
    .line 507
    goto :goto_c

    .line 508
    :cond_19
    move v2, v4

    .line 509
    :goto_c
    if-lez v1, :cond_1c

    .line 510
    .line 511
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 512
    .line 513
    .line 514
    move-result v8

    .line 515
    sub-int/2addr v8, v2

    .line 516
    if-ge v8, v1, :cond_1c

    .line 517
    .line 518
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 519
    .line 520
    .line 521
    move-result v2

    .line 522
    sub-int/2addr v2, v1

    .line 523
    if-lez v2, :cond_1b

    .line 524
    .line 525
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 526
    .line 527
    .line 528
    move-result v1

    .line 529
    if-nez v1, :cond_1b

    .line 530
    .line 531
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 532
    .line 533
    .line 534
    move-result v1

    .line 535
    add-int/2addr v1, v9

    .line 536
    invoke-static {v2, v1}, Ljava/lang/Math;->min(II)I

    .line 537
    .line 538
    .line 539
    move-result v1

    .line 540
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/util/ULocale;

    .line 541
    .line 542
    .line 543
    move-result-object v2

    .line 544
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/util/ULocale;)Landroid/icu/text/BreakIterator;

    .line 545
    .line 546
    .line 547
    move-result-object v2

    .line 548
    invoke-interface {v5}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 549
    .line 550
    .line 551
    move-result-object v8

    .line 552
    invoke-static {v2, v8}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 553
    .line 554
    .line 555
    invoke-static {v2, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;I)I

    .line 556
    .line 557
    .line 558
    move-result v1

    .line 559
    :goto_d
    if-eq v1, v9, :cond_1b

    .line 560
    .line 561
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$4(Landroid/icu/text/BreakIterator;)I

    .line 562
    .line 563
    .line 564
    move-result v1

    .line 565
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;)I

    .line 566
    .line 567
    .line 568
    move-result v8

    .line 569
    if-lez v8, :cond_1b

    .line 570
    .line 571
    if-lt v1, v14, :cond_1a

    .line 572
    .line 573
    invoke-static {v5, v8}, Lfhz;->b(Ljava/lang/CharSequence;I)I

    .line 574
    .line 575
    .line 576
    move-result v2

    .line 577
    goto :goto_e

    .line 578
    :cond_1a
    move v1, v8

    .line 579
    goto :goto_d

    .line 580
    :cond_1b
    move v2, v4

    .line 581
    :cond_1c
    :goto_e
    if-nez v2, :cond_1f

    .line 582
    .line 583
    if-lez v13, :cond_1e

    .line 584
    .line 585
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 586
    .line 587
    .line 588
    move-result v1

    .line 589
    if-nez v1, :cond_1e

    .line 590
    .line 591
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/util/ULocale;

    .line 592
    .line 593
    .line 594
    move-result-object v1

    .line 595
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/util/ULocale;)Landroid/icu/text/BreakIterator;

    .line 596
    .line 597
    .line 598
    move-result-object v1

    .line 599
    invoke-interface {v5}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 600
    .line 601
    .line 602
    move-result-object v2

    .line 603
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 604
    .line 605
    .line 606
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 607
    .line 608
    .line 609
    move-result v2

    .line 610
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 611
    .line 612
    .line 613
    move-result v8

    .line 614
    move/from16 v16, v8

    .line 615
    .line 616
    move v8, v2

    .line 617
    move/from16 v2, v16

    .line 618
    .line 619
    :goto_f
    if-eq v2, v9, :cond_1e

    .line 620
    .line 621
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$4(Landroid/icu/text/BreakIterator;)I

    .line 622
    .line 623
    .line 624
    move-result v11

    .line 625
    if-lt v11, v14, :cond_1d

    .line 626
    .line 627
    invoke-static {v5, v8}, Lfhz;->b(Ljava/lang/CharSequence;I)I

    .line 628
    .line 629
    .line 630
    move-result v2

    .line 631
    goto :goto_10

    .line 632
    :cond_1d
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 633
    .line 634
    .line 635
    move-result v8

    .line 636
    move/from16 v16, v8

    .line 637
    .line 638
    move v8, v2

    .line 639
    move/from16 v2, v16

    .line 640
    .line 641
    goto :goto_f

    .line 642
    :cond_1e
    move v2, v4

    .line 643
    :cond_1f
    :goto_10
    iget-boolean v1, v0, Lpgo;->g:Z

    .line 644
    .line 645
    if-gez v10, :cond_20

    .line 646
    .line 647
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 648
    .line 649
    .line 650
    move-result v8

    .line 651
    goto :goto_13

    .line 652
    :cond_20
    move-object v8, v12

    .line 653
    check-cast v8, Lxed;

    .line 654
    .line 655
    iget v8, v8, Lxed;->d:I

    .line 656
    .line 657
    if-ge v10, v8, :cond_21

    .line 658
    .line 659
    invoke-virtual {v12, v10}, Lwyx;->get(I)Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    move-result-object v8

    .line 663
    check-cast v8, Lfhy;

    .line 664
    .line 665
    iget v8, v8, Lfhy;->a:I

    .line 666
    .line 667
    goto :goto_13

    .line 668
    :cond_21
    if-eqz v1, :cond_24

    .line 669
    .line 670
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 671
    .line 672
    .line 673
    move-result v8

    .line 674
    if-nez v8, :cond_22

    .line 675
    .line 676
    move v8, v4

    .line 677
    goto :goto_13

    .line 678
    :cond_22
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/util/ULocale;

    .line 679
    .line 680
    .line 681
    move-result-object v9

    .line 682
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/util/ULocale;)Landroid/icu/text/BreakIterator;

    .line 683
    .line 684
    .line 685
    move-result-object v9

    .line 686
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 687
    .line 688
    .line 689
    move-result-object v11

    .line 690
    invoke-static {v9, v11}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 691
    .line 692
    .line 693
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;)I

    .line 694
    .line 695
    .line 696
    move-result v11

    .line 697
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m$4(Landroid/icu/text/BreakIterator;)I

    .line 698
    .line 699
    .line 700
    move-result v15

    .line 701
    if-lt v15, v14, :cond_23

    .line 702
    .line 703
    invoke-static {v9}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;)I

    .line 704
    .line 705
    .line 706
    move-result v9

    .line 707
    if-lez v9, :cond_25

    .line 708
    .line 709
    goto :goto_12

    .line 710
    :cond_23
    move v8, v11

    .line 711
    :goto_11
    if-lez v8, :cond_25

    .line 712
    .line 713
    add-int/lit8 v9, v8, -0x1

    .line 714
    .line 715
    sget-object v11, Lwqj;->b:Lwqk;

    .line 716
    .line 717
    invoke-interface {v6, v9}, Ljava/lang/CharSequence;->charAt(I)C

    .line 718
    .line 719
    .line 720
    move-result v14

    .line 721
    invoke-virtual {v11, v14}, Lwqk;->c(C)Z

    .line 722
    .line 723
    .line 724
    move-result v11

    .line 725
    if-eqz v11, :cond_25

    .line 726
    .line 727
    :goto_12
    move v8, v9

    .line 728
    goto :goto_11

    .line 729
    :cond_24
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 730
    .line 731
    .line 732
    move-result v8

    .line 733
    :cond_25
    :goto_13
    if-nez v2, :cond_26

    .line 734
    .line 735
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 736
    .line 737
    .line 738
    move-result v2

    .line 739
    if-eq v8, v2, :cond_2d

    .line 740
    .line 741
    move v2, v4

    .line 742
    :cond_26
    if-ltz v10, :cond_27

    .line 743
    .line 744
    check-cast v12, Lxed;

    .line 745
    .line 746
    iget v0, v12, Lxed;->d:I

    .line 747
    .line 748
    if-ge v10, v0, :cond_27

    .line 749
    .line 750
    move v0, v3

    .line 751
    goto :goto_14

    .line 752
    :cond_27
    move v0, v4

    .line 753
    :goto_14
    if-eqz v1, :cond_28

    .line 754
    .line 755
    if-eqz v0, :cond_29

    .line 756
    .line 757
    :cond_28
    move v3, v4

    .line 758
    :cond_29
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 759
    .line 760
    .line 761
    move-result v0

    .line 762
    invoke-interface {v5, v2, v0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 763
    .line 764
    .line 765
    move-result-object v0

    .line 766
    invoke-interface {v6, v4, v8}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 767
    .line 768
    .line 769
    move-result-object v1

    .line 770
    if-ltz v13, :cond_2a

    .line 771
    .line 772
    add-int/2addr v13, v2

    .line 773
    :cond_2a
    invoke-static {v0, v1, v7, v13, v3}, Lpgo;->g(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;IZ)Lpgo;

    .line 774
    .line 775
    .line 776
    move-result-object v0

    .line 777
    goto :goto_15

    .line 778
    :cond_2b
    move-object v0, v2

    .line 779
    :cond_2c
    if-nez v0, :cond_2d

    .line 780
    .line 781
    sget-object v0, Lpgo;->a:Lpgo;

    .line 782
    .line 783
    :cond_2d
    :goto_15
    return-object v0
.end method

.method private static b(Ljava/lang/CharSequence;I)I
    .locals 3

    .line 1
    add-int/lit8 v0, p1, -0x1

    .line 2
    .line 3
    :goto_0
    if-ltz v0, :cond_1

    .line 4
    .line 5
    sget-object v1, Lwqj;->b:Lwqk;

    .line 6
    .line 7
    invoke-interface {p0, v0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    invoke-virtual {v1, v2}, Lwqk;->c(C)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-interface {p0, v0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const/16 v2, 0xa

    .line 22
    .line 23
    if-eq v1, v2, :cond_0

    .line 24
    .line 25
    invoke-interface {p0, v0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    const/16 v2, 0xd

    .line 30
    .line 31
    if-eq v1, v2, :cond_0

    .line 32
    .line 33
    add-int/lit8 v0, v0, -0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    add-int/lit8 p1, v0, 0x1

    .line 37
    .line 38
    :cond_1
    return p1
.end method

.method private static c(Ljava/lang/CharSequence;)Lwyx;
    .locals 4

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sget-object v1, Lfhz;->b:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    invoke-virtual {v1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    new-instance v1, Lfhy;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->start()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->end()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    invoke-direct {v1, v2, v3}, Lfhy;-><init>(II)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method
