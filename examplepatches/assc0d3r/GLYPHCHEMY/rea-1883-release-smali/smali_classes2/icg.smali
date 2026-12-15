.class public final synthetic Licg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field public final synthetic a:Lich;

.field public final synthetic b:Lrco;


# direct methods
.method public synthetic constructor <init>(Lich;Lrco;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Licg;->a:Lich;

    .line 5
    .line 6
    iput-object p2, p0, Licg;->b:Lrco;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Lova;

    .line 6
    .line 7
    invoke-virtual {v1}, Lova;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_f

    .line 13
    .line 14
    const/4 v3, 0x1

    .line 15
    const/4 v4, 0x0

    .line 16
    if-ne v1, v3, :cond_e

    .line 17
    .line 18
    iget-object v1, v0, Licg;->b:Lrco;

    .line 19
    .line 20
    iget-object v0, v0, Licg;->a:Lich;

    .line 21
    .line 22
    iget-object v5, v0, Lich;->e:Lqhw;

    .line 23
    .line 24
    iget-object v7, v0, Lich;->i:Lick;

    .line 25
    .line 26
    iget-object v6, v7, Lick;->b:Landroid/content/Context;

    .line 27
    .line 28
    invoke-static {v6, v1}, Lick;->e(Landroid/content/Context;Lrco;)Z

    .line 29
    .line 30
    .line 31
    move-result v8

    .line 32
    if-nez v8, :cond_0

    .line 33
    .line 34
    sget-object v0, Louz;->m:Louz;

    .line 35
    .line 36
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    new-array v3, v3, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object v1, v3, v2

    .line 43
    .line 44
    invoke-interface {v5, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    sget-object v0, Lxed;->a:Lwyx;

    .line 48
    .line 49
    new-instance v1, Lovc;

    .line 50
    .line 51
    sget-object v3, Lovw;->a:Lovw;

    .line 52
    .line 53
    invoke-direct {v1, v0, v3, v2}, Lovc;-><init>(Lwyx;Lovw;Z)V

    .line 54
    .line 55
    .line 56
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    goto/16 :goto_6

    .line 61
    .line 62
    :cond_0
    const-string v8, "context"

    .line 63
    .line 64
    invoke-static {v6, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-static {v6}, Libz;->b(Landroid/content/Context;)Z

    .line 68
    .line 69
    .line 70
    move-result v8

    .line 71
    if-nez v8, :cond_1

    .line 72
    .line 73
    move-object v11, v4

    .line 74
    goto :goto_0

    .line 75
    :cond_1
    invoke-static {v1}, Libz;->d(Lrco;)Landroid/graphics/Bitmap;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    move-object v11, v8

    .line 80
    :goto_0
    invoke-static {v1}, Lick;->b(Lrco;)Lj$/util/Optional;

    .line 81
    .line 82
    .line 83
    move-result-object v8

    .line 84
    invoke-virtual {v8, v4}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    check-cast v8, Lrmc;

    .line 89
    .line 90
    if-eqz v8, :cond_2

    .line 91
    .line 92
    iget-object v4, v8, Lrmc;->a:Ljava/util/List;

    .line 93
    .line 94
    invoke-static {v4}, Lpjh;->aW(Ljava/util/List;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    check-cast v4, Lrmd;

    .line 99
    .line 100
    invoke-static {v8}, Lrfl;->d(Lrmc;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    move-object/from16 v16, v8

    .line 105
    .line 106
    move-object v8, v4

    .line 107
    move-object/from16 v4, v16

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_2
    move-object v8, v4

    .line 111
    :goto_1
    const-string v9, ""

    .line 112
    .line 113
    if-eqz v4, :cond_3

    .line 114
    .line 115
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    move-object v10, v4

    .line 120
    goto :goto_2

    .line 121
    :cond_3
    move-object v10, v9

    .line 122
    :goto_2
    const-string v4, "getSmartReplyZeroStateSuggestion"

    .line 123
    .line 124
    const-string v12, "com/google/android/apps/inputmethod/libs/jarvis/suggestions/impl/SmartReplySuggestionFetcher"

    .line 125
    .line 126
    const-string v13, "SmartReplySuggestionFetcher.java"

    .line 127
    .line 128
    if-eqz v11, :cond_4

    .line 129
    .line 130
    sget-object v14, Lick;->a:Lxhg;

    .line 131
    .line 132
    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v14

    .line 136
    check-cast v14, Lxhd;

    .line 137
    .line 138
    const/16 v15, 0x112

    .line 139
    .line 140
    invoke-interface {v14, v12, v4, v15, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v14

    .line 144
    check-cast v14, Lxhd;

    .line 145
    .line 146
    const-string v15, "Using screenshot context for smart reply conversation"

    .line 147
    .line 148
    invoke-interface {v14, v15}, Lxhd;->t(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    :cond_4
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 152
    .line 153
    .line 154
    move-result v14

    .line 155
    if-eqz v14, :cond_5

    .line 156
    .line 157
    if-nez v11, :cond_5

    .line 158
    .line 159
    sget-object v0, Lick;->a:Lxhg;

    .line 160
    .line 161
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Lxhd;

    .line 166
    .line 167
    const/16 v1, 0x116

    .line 168
    .line 169
    invoke-interface {v0, v12, v4, v1, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    check-cast v0, Lxhd;

    .line 174
    .line 175
    const-string v1, "Both conversation and screenshot are empty"

    .line 176
    .line 177
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    sget-object v0, Lxed;->a:Lwyx;

    .line 181
    .line 182
    new-instance v1, Lovc;

    .line 183
    .line 184
    sget-object v3, Lovw;->a:Lovw;

    .line 185
    .line 186
    invoke-direct {v1, v0, v3, v2}, Lovc;-><init>(Lwyx;Lovw;Z)V

    .line 187
    .line 188
    .line 189
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    goto/16 :goto_6

    .line 194
    .line 195
    :cond_5
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 196
    .line 197
    .line 198
    const/4 v14, 0x6

    .line 199
    invoke-static {v6, v14}, Losl;->b(Landroid/content/Context;I)Z

    .line 200
    .line 201
    .line 202
    move-result v6

    .line 203
    if-eqz v6, :cond_6

    .line 204
    .line 205
    iget-object v6, v7, Lick;->f:Lrfj;

    .line 206
    .line 207
    invoke-virtual {v6}, Lrfj;->m()Z

    .line 208
    .line 209
    .line 210
    move-result v6

    .line 211
    if-eqz v6, :cond_6

    .line 212
    .line 213
    if-eqz v1, :cond_6

    .line 214
    .line 215
    iget-object v1, v1, Lrco;->i:Lj$/util/Optional;

    .line 216
    .line 217
    invoke-virtual {v1, v9}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v1

    .line 221
    move-object v9, v1

    .line 222
    check-cast v9, Ljava/lang/String;

    .line 223
    .line 224
    :cond_6
    sget-object v1, Lick;->a:Lxhg;

    .line 225
    .line 226
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    check-cast v1, Lxhd;

    .line 231
    .line 232
    const/16 v6, 0x120

    .line 233
    .line 234
    invoke-interface {v1, v12, v4, v6, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    check-cast v1, Lxhd;

    .line 239
    .line 240
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 241
    .line 242
    .line 243
    move-result v4

    .line 244
    if-eq v3, v4, :cond_7

    .line 245
    .line 246
    const-string v4, "not empty"

    .line 247
    .line 248
    goto :goto_3

    .line 249
    :cond_7
    const-string v4, "empty"

    .line 250
    .line 251
    :goto_3
    const-string v6, "The history for p13n is %s"

    .line 252
    .line 253
    invoke-interface {v1, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 257
    .line 258
    .line 259
    move-result v1

    .line 260
    if-eqz v1, :cond_8

    .line 261
    .line 262
    if-eqz v11, :cond_8

    .line 263
    .line 264
    sget-object v1, Licl;->c:Licl;

    .line 265
    .line 266
    goto :goto_4

    .line 267
    :cond_8
    if-eqz v8, :cond_9

    .line 268
    .line 269
    iget-boolean v1, v8, Lrmd;->a:Z

    .line 270
    .line 271
    if-eqz v1, :cond_9

    .line 272
    .line 273
    sget-object v1, Licl;->b:Licl;

    .line 274
    .line 275
    goto :goto_4

    .line 276
    :cond_9
    sget-object v1, Licl;->a:Licl;

    .line 277
    .line 278
    :goto_4
    move-object v8, v1

    .line 279
    sget-object v1, Lota;->T:Lota;

    .line 280
    .line 281
    invoke-interface {v5, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 282
    .line 283
    .line 284
    move-result-object v1

    .line 285
    iget-object v4, v7, Lick;->c:Lj$/util/Optional;

    .line 286
    .line 287
    new-instance v6, Lici;

    .line 288
    .line 289
    invoke-direct {v6, v8, v2}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 293
    .line 294
    .line 295
    iget-object v2, v6, Lici;->a:Ljava/lang/Object;

    .line 296
    .line 297
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v4

    .line 301
    check-cast v2, Licl;

    .line 302
    .line 303
    invoke-virtual {v2}, Licl;->ordinal()I

    .line 304
    .line 305
    .line 306
    move-result v6

    .line 307
    const-string v12, "getValue(...)"

    .line 308
    .line 309
    if-eqz v6, :cond_c

    .line 310
    .line 311
    if-eq v6, v3, :cond_b

    .line 312
    .line 313
    const/4 v3, 0x2

    .line 314
    if-ne v6, v3, :cond_a

    .line 315
    .line 316
    sget-object v3, Loum;->n:Lomh;

    .line 317
    .line 318
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v3

    .line 322
    invoke-static {v3, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    check-cast v3, Ljava/lang/String;

    .line 326
    .line 327
    goto :goto_5

    .line 328
    :cond_a
    new-instance v0, Lacti;

    .line 329
    .line 330
    invoke-direct {v0}, Lacti;-><init>()V

    .line 331
    .line 332
    .line 333
    throw v0

    .line 334
    :cond_b
    sget-object v3, Loum;->m:Lomh;

    .line 335
    .line 336
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    invoke-static {v3, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    check-cast v3, Ljava/lang/String;

    .line 344
    .line 345
    goto :goto_5

    .line 346
    :cond_c
    sget-object v3, Loum;->l:Lomh;

    .line 347
    .line 348
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object v3

    .line 352
    invoke-static {v3, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    check-cast v3, Ljava/lang/String;

    .line 356
    .line 357
    :goto_5
    iget-object v12, v0, Lich;->f:Lotf;

    .line 358
    .line 359
    iget-object v0, v2, Licl;->d:Louq;

    .line 360
    .line 361
    invoke-interface {v4, v0, v3}, Lovj;->b(Louq;Ljava/lang/String;)Lycb;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 370
    .line 371
    .line 372
    move-result-object v2

    .line 373
    invoke-static {v2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 374
    .line 375
    .line 376
    move-result-object v2

    .line 377
    invoke-virtual {v0, v2}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    check-cast v0, Lycb;

    .line 382
    .line 383
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    new-instance v2, Lhyt;

    .line 388
    .line 389
    const/16 v3, 0x9

    .line 390
    .line 391
    invoke-direct {v2, v3}, Lhyt;-><init>(I)V

    .line 392
    .line 393
    .line 394
    iget-object v3, v7, Lick;->e:Lycf;

    .line 395
    .line 396
    const-class v4, Ljava/lang/Throwable;

    .line 397
    .line 398
    invoke-virtual {v0, v4, v2, v3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    new-instance v6, Ljab;

    .line 403
    .line 404
    const/4 v13, 0x1

    .line 405
    invoke-direct/range {v6 .. v13}, Ljab;-><init>(Lick;Licl;Ljava/lang/String;Ljava/lang/String;Landroid/graphics/Bitmap;Lotf;I)V

    .line 406
    .line 407
    .line 408
    iget-object v2, v7, Lick;->d:Lycf;

    .line 409
    .line 410
    invoke-virtual {v0, v6, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 411
    .line 412
    .line 413
    move-result-object v0

    .line 414
    new-instance v2, Lhaq;

    .line 415
    .line 416
    const/16 v4, 0xa

    .line 417
    .line 418
    invoke-direct {v2, v7, v1, v4}, Lhaq;-><init>(Lick;Lqib;I)V

    .line 419
    .line 420
    .line 421
    invoke-static {v0, v2, v3}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 422
    .line 423
    .line 424
    new-instance v1, Licj;

    .line 425
    .line 426
    invoke-direct {v1, v5, v9}, Licj;-><init>(Lqhw;Ljava/lang/String;)V

    .line 427
    .line 428
    .line 429
    invoke-virtual {v0, v1, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    new-instance v1, Lhyt;

    .line 434
    .line 435
    invoke-direct {v1, v4}, Lhyt;-><init>(I)V

    .line 436
    .line 437
    .line 438
    const-class v2, Ljava/lang/Exception;

    .line 439
    .line 440
    invoke-virtual {v0, v2, v1, v3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    sget-object v1, Licl;->c:Licl;

    .line 445
    .line 446
    if-ne v8, v1, :cond_d

    .line 447
    .line 448
    new-instance v1, Lhyt;

    .line 449
    .line 450
    const/16 v2, 0xb

    .line 451
    .line 452
    invoke-direct {v1, v2}, Lhyt;-><init>(I)V

    .line 453
    .line 454
    .line 455
    invoke-virtual {v0, v1, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 456
    .line 457
    .line 458
    move-result-object v0

    .line 459
    :cond_d
    :goto_6
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    goto :goto_7

    .line 464
    :cond_e
    new-instance v0, Ljava/lang/RuntimeException;

    .line 465
    .line 466
    invoke-direct {v0, v4, v4}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 467
    .line 468
    .line 469
    throw v0

    .line 470
    :cond_f
    sget-object v0, Lxed;->a:Lwyx;

    .line 471
    .line 472
    new-instance v1, Lovc;

    .line 473
    .line 474
    sget-object v3, Lovw;->a:Lovw;

    .line 475
    .line 476
    invoke-direct {v1, v0, v3, v2}, Lovc;-><init>(Lwyx;Lovw;Z)V

    .line 477
    .line 478
    .line 479
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    :goto_7
    return-object v0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
