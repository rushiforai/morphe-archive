.class final Lonw;
.super Ltml;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/flag/wdb/WebDebugBridgeFlagHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lonw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method private static f()Ljava/util/List;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lomk;->i()Lxaf;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Lomh;

    .line 25
    .line 26
    invoke-interface {v2}, Lomh;->b()Lonq;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    return-object v0
.end method


# virtual methods
.method protected final synthetic a(Laayi;)Laayi;
    .locals 19

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    check-cast v0, Ltmj;

    .line 4
    .line 5
    iget v1, v0, Ltmj;->b:I

    .line 6
    .line 7
    invoke-static {v1}, La;->aE(I)I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_28

    .line 12
    .line 13
    add-int/lit8 v2, v2, -0x1

    .line 14
    .line 15
    if-eqz v2, :cond_27

    .line 16
    .line 17
    const-string v4, "WebDebugBridgeFlagHandler"

    .line 18
    .line 19
    const/4 v5, 0x5

    .line 20
    const/4 v6, 0x0

    .line 21
    const/4 v7, 0x3

    .line 22
    const/4 v8, 0x1

    .line 23
    const/4 v9, 0x4

    .line 24
    const/4 v10, 0x2

    .line 25
    if-eq v2, v8, :cond_b

    .line 26
    .line 27
    if-eq v2, v10, :cond_a

    .line 28
    .line 29
    if-eq v2, v7, :cond_5

    .line 30
    .line 31
    invoke-static {v1}, La;->aE(I)I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 36
    .line 37
    if-eq v0, v8, :cond_4

    .line 38
    .line 39
    if-eq v0, v10, :cond_3

    .line 40
    .line 41
    if-eq v0, v7, :cond_2

    .line 42
    .line 43
    if-eq v0, v9, :cond_1

    .line 44
    .line 45
    if-eq v0, v5, :cond_0

    .line 46
    .line 47
    const-string v0, "null"

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const-string v0, "REQUESTONEOF_NOT_SET"

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    const-string v0, "FETCH_FLAG"

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    const-string v0, "CLEAR_OVERRIDES"

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_3
    const-string v0, "OVERRIDE_FLAGS"

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_4
    const-string v0, "FETCH_ALL"

    .line 63
    .line 64
    :goto_0
    const-string v2, "Unknown request type: "

    .line 65
    .line 66
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw v1

    .line 74
    :cond_5
    if-ne v1, v9, :cond_6

    .line 75
    .line 76
    iget-object v0, v0, Ltmj;->c:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v0, Ltmg;

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_6
    sget-object v0, Ltmg;->a:Ltmg;

    .line 82
    .line 83
    :goto_1
    iget-object v0, v0, Ltmg;->b:Ljava/lang/String;

    .line 84
    .line 85
    sget-object v1, Lomk;->a:Lomh;

    .line 86
    .line 87
    sget-object v1, Lomq;->a:Lomq;

    .line 88
    .line 89
    if-eqz v0, :cond_7

    .line 90
    .line 91
    iget-object v1, v1, Lomq;->b:Lj$/util/concurrent/ConcurrentHashMap;

    .line 92
    .line 93
    invoke-virtual {v1, v0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    move-object v3, v0

    .line 98
    check-cast v3, Lomh;

    .line 99
    .line 100
    goto :goto_2

    .line 101
    :cond_7
    const/4 v3, 0x0

    .line 102
    :goto_2
    if-eqz v3, :cond_8

    .line 103
    .line 104
    invoke-interface {v3}, Lomh;->b()Lonq;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    goto :goto_3

    .line 109
    :cond_8
    sget-object v0, Lonq;->a:Lonq;

    .line 110
    .line 111
    :goto_3
    sget-object v1, Lonq;->a:Lonq;

    .line 112
    .line 113
    invoke-virtual {v0, v1}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v1

    .line 117
    if-eqz v1, :cond_9

    .line 118
    .line 119
    sget-object v0, Ltmk;->a:Ltmk;

    .line 120
    .line 121
    return-object v0

    .line 122
    :cond_9
    sget-object v1, Ltmk;->a:Ltmk;

    .line 123
    .line 124
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    invoke-virtual {v1}, Laawz;->O()V

    .line 129
    .line 130
    .line 131
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 132
    .line 133
    check-cast v2, Ltmk;

    .line 134
    .line 135
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    invoke-virtual {v2}, Ltmk;->b()V

    .line 139
    .line 140
    .line 141
    iget-object v2, v2, Ltmk;->b:Laaxu;

    .line 142
    .line 143
    invoke-interface {v2, v0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    check-cast v0, Ltmk;

    .line 151
    .line 152
    return-object v0

    .line 153
    :cond_a
    sget-object v0, Ltmk;->a:Ltmk;

    .line 154
    .line 155
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    sget-object v1, Lonp;->f:Lonp;

    .line 160
    .line 161
    invoke-static {v1, v6, v4}, Lomk;->q(Lonp;ZLjava/lang/String;)Lomi;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    :try_start_0
    invoke-virtual {v1}, Lomi;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 166
    .line 167
    .line 168
    invoke-virtual {v1}, Lomi;->close()V

    .line 169
    .line 170
    .line 171
    invoke-static {}, Lonw;->f()Ljava/util/List;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    invoke-virtual {v0, v1}, Laawz;->aT(Ljava/lang/Iterable;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    check-cast v0, Ltmk;

    .line 183
    .line 184
    return-object v0

    .line 185
    :catchall_0
    move-exception v0

    .line 186
    move-object v2, v0

    .line 187
    :try_start_1
    invoke-virtual {v1}, Lomi;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 188
    .line 189
    .line 190
    goto :goto_4

    .line 191
    :catchall_1
    move-exception v0

    .line 192
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 193
    .line 194
    .line 195
    :goto_4
    throw v2

    .line 196
    :cond_b
    sget-object v1, Ltmk;->a:Ltmk;

    .line 197
    .line 198
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    iget v2, v0, Ltmj;->b:I

    .line 203
    .line 204
    if-ne v2, v10, :cond_c

    .line 205
    .line 206
    iget-object v0, v0, Ltmj;->c:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast v0, Ltmi;

    .line 209
    .line 210
    goto :goto_5

    .line 211
    :cond_c
    sget-object v0, Ltmi;->a:Ltmi;

    .line 212
    .line 213
    :goto_5
    iget-object v2, v0, Ltmi;->b:Laaxu;

    .line 214
    .line 215
    new-instance v11, Ljava/util/HashMap;

    .line 216
    .line 217
    invoke-direct {v11}, Ljava/util/HashMap;-><init>()V

    .line 218
    .line 219
    .line 220
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 225
    .line 226
    .line 227
    move-result v12

    .line 228
    const-string v13, "overrideFlags"

    .line 229
    .line 230
    const-string v14, "com/google/android/libraries/inputmethod/flag/wdb/WebDebugBridgeFlagHandler"

    .line 231
    .line 232
    const-string v15, "WebDebugBridgeFlagHandler.java"

    .line 233
    .line 234
    if-eqz v12, :cond_f

    .line 235
    .line 236
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v12

    .line 240
    check-cast v12, Ltmh;

    .line 241
    .line 242
    sget-object v16, Lonp;->f:Lonp;

    .line 243
    .line 244
    iget v3, v12, Ltmh;->b:I

    .line 245
    .line 246
    and-int/2addr v3, v9

    .line 247
    if-eqz v3, :cond_d

    .line 248
    .line 249
    iget v3, v12, Ltmh;->e:I

    .line 250
    .line 251
    invoke-static {v3}, Lonp;->b(I)Lonp;

    .line 252
    .line 253
    .line 254
    move-result-object v3

    .line 255
    if-nez v3, :cond_e

    .line 256
    .line 257
    sget-object v3, Lonw;->a:Lxhg;

    .line 258
    .line 259
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 260
    .line 261
    .line 262
    move-result-object v3

    .line 263
    check-cast v3, Lxhd;

    .line 264
    .line 265
    const/16 v5, 0x75

    .line 266
    .line 267
    invoke-interface {v3, v14, v13, v5, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 268
    .line 269
    .line 270
    move-result-object v3

    .line 271
    check-cast v3, Lxhd;

    .line 272
    .line 273
    iget v5, v12, Ltmh;->e:I

    .line 274
    .line 275
    const-string v13, "Invalid priority value: %d, using OVERRIDE"

    .line 276
    .line 277
    invoke-interface {v3, v13, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 278
    .line 279
    .line 280
    :cond_d
    move-object/from16 v3, v16

    .line 281
    .line 282
    :cond_e
    new-instance v5, Lnve;

    .line 283
    .line 284
    const/16 v13, 0xb

    .line 285
    .line 286
    invoke-direct {v5, v13}, Lnve;-><init>(I)V

    .line 287
    .line 288
    .line 289
    invoke-static {v11, v3, v5}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    move-result-object v3

    .line 293
    check-cast v3, Ljava/util/List;

    .line 294
    .line 295
    invoke-interface {v3, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 296
    .line 297
    .line 298
    goto :goto_6

    .line 299
    :cond_f
    const/16 p0, 0x0

    .line 300
    .line 301
    invoke-interface {v11}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 302
    .line 303
    .line 304
    move-result-object v2

    .line 305
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v3

    .line 313
    if-eqz v3, :cond_24

    .line 314
    .line 315
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v3

    .line 319
    check-cast v3, Ljava/util/Map$Entry;

    .line 320
    .line 321
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v5

    .line 325
    check-cast v5, Lonp;

    .line 326
    .line 327
    invoke-static {v5, v6, v4}, Lomk;->q(Lonp;ZLjava/lang/String;)Lomi;

    .line 328
    .line 329
    .line 330
    move-result-object v5

    .line 331
    :try_start_2
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v3

    .line 335
    check-cast v3, Ljava/util/List;

    .line 336
    .line 337
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 338
    .line 339
    .line 340
    move-result-object v3

    .line 341
    :goto_8
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 342
    .line 343
    .line 344
    move-result v11

    .line 345
    if-eqz v11, :cond_23

    .line 346
    .line 347
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v11

    .line 351
    check-cast v11, Ltmh;

    .line 352
    .line 353
    iget-object v12, v11, Ltmh;->c:Ljava/lang/String;

    .line 354
    .line 355
    iget v6, v11, Ltmh;->b:I

    .line 356
    .line 357
    and-int/2addr v6, v10

    .line 358
    if-eqz v6, :cond_22

    .line 359
    .line 360
    iget-object v6, v11, Ltmh;->d:Lonr;

    .line 361
    .line 362
    if-nez v6, :cond_10

    .line 363
    .line 364
    sget-object v6, Lonr;->a:Lonr;

    .line 365
    .line 366
    :cond_10
    iget v11, v6, Lonr;->b:I

    .line 367
    .line 368
    if-eqz v11, :cond_16

    .line 369
    .line 370
    if-eq v11, v8, :cond_15

    .line 371
    .line 372
    if-eq v11, v10, :cond_14

    .line 373
    .line 374
    if-eq v11, v7, :cond_13

    .line 375
    .line 376
    if-eq v11, v9, :cond_12

    .line 377
    .line 378
    const/4 v9, 0x5

    .line 379
    if-eq v11, v9, :cond_11

    .line 380
    .line 381
    const/4 v9, 0x0

    .line 382
    goto :goto_9

    .line 383
    :cond_11
    const/4 v9, 0x5

    .line 384
    goto :goto_9

    .line 385
    :cond_12
    const/4 v9, 0x4

    .line 386
    goto :goto_9

    .line 387
    :cond_13
    move v9, v7

    .line 388
    goto :goto_9

    .line 389
    :cond_14
    move v9, v10

    .line 390
    goto :goto_9

    .line 391
    :cond_15
    move v9, v8

    .line 392
    goto :goto_9

    .line 393
    :cond_16
    const/4 v9, 0x6

    .line 394
    :goto_9
    add-int/lit8 v7, v9, -0x1

    .line 395
    .line 396
    if-eqz v9, :cond_21

    .line 397
    .line 398
    if-eqz v7, :cond_1f

    .line 399
    .line 400
    if-eq v7, v8, :cond_1d

    .line 401
    .line 402
    if-eq v7, v10, :cond_1b

    .line 403
    .line 404
    const/4 v9, 0x3

    .line 405
    if-eq v7, v9, :cond_19

    .line 406
    .line 407
    const/4 v9, 0x4

    .line 408
    if-eq v7, v9, :cond_17

    .line 409
    .line 410
    sget-object v6, Lonw;->a:Lxhg;

    .line 411
    .line 412
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 413
    .line 414
    .line 415
    move-result-object v6

    .line 416
    check-cast v6, Lxhd;

    .line 417
    .line 418
    const/16 v7, 0x92

    .line 419
    .line 420
    invoke-interface {v6, v14, v13, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 421
    .line 422
    .line 423
    move-result-object v6

    .line 424
    check-cast v6, Lxhd;

    .line 425
    .line 426
    const-string v7, "Unknown override flag: %s"

    .line 427
    .line 428
    invoke-interface {v6, v7, v12}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    goto :goto_b

    .line 432
    :cond_17
    const/4 v9, 0x5

    .line 433
    if-ne v11, v9, :cond_18

    .line 434
    .line 435
    iget-object v6, v6, Lonr;->c:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast v6, Laawg;

    .line 438
    .line 439
    goto :goto_a

    .line 440
    :cond_18
    sget-object v6, Laawg;->d:Laawg;

    .line 441
    .line 442
    :goto_a
    invoke-virtual {v6}, Laawg;->A()[B

    .line 443
    .line 444
    .line 445
    move-result-object v6

    .line 446
    invoke-virtual {v5, v12, v6}, Lomi;->f(Ljava/lang/String;[B)V

    .line 447
    .line 448
    .line 449
    :goto_b
    move v7, v8

    .line 450
    const/4 v9, 0x4

    .line 451
    goto :goto_10

    .line 452
    :cond_19
    const-string v7, ""

    .line 453
    .line 454
    const/4 v9, 0x4

    .line 455
    if-ne v11, v9, :cond_1a

    .line 456
    .line 457
    iget-object v6, v6, Lonr;->c:Ljava/lang/Object;

    .line 458
    .line 459
    move-object v7, v6

    .line 460
    check-cast v7, Ljava/lang/String;

    .line 461
    .line 462
    :cond_1a
    invoke-virtual {v5, v12, v7}, Lomi;->j(Ljava/lang/String;Ljava/lang/String;)V

    .line 463
    .line 464
    .line 465
    move v7, v8

    .line 466
    goto :goto_10

    .line 467
    :cond_1b
    const/4 v7, 0x3

    .line 468
    const/4 v9, 0x4

    .line 469
    if-ne v11, v7, :cond_1c

    .line 470
    .line 471
    iget-object v6, v6, Lonr;->c:Ljava/lang/Object;

    .line 472
    .line 473
    check-cast v6, Ljava/lang/Double;

    .line 474
    .line 475
    invoke-virtual {v6}, Ljava/lang/Double;->doubleValue()D

    .line 476
    .line 477
    .line 478
    move-result-wide v17

    .line 479
    goto :goto_c

    .line 480
    :cond_1c
    const-wide/16 v17, 0x0

    .line 481
    .line 482
    :goto_c
    move-wide/from16 v7, v17

    .line 483
    .line 484
    invoke-virtual {v5, v12, v7, v8}, Lomi;->g(Ljava/lang/String;D)V

    .line 485
    .line 486
    .line 487
    goto :goto_e

    .line 488
    :cond_1d
    const/4 v9, 0x4

    .line 489
    if-ne v11, v10, :cond_1e

    .line 490
    .line 491
    iget-object v6, v6, Lonr;->c:Ljava/lang/Object;

    .line 492
    .line 493
    check-cast v6, Ljava/lang/Long;

    .line 494
    .line 495
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 496
    .line 497
    .line 498
    move-result-wide v6

    .line 499
    goto :goto_d

    .line 500
    :cond_1e
    const-wide/16 v6, 0x0

    .line 501
    .line 502
    :goto_d
    invoke-virtual {v5, v12, v6, v7}, Lomi;->i(Ljava/lang/String;J)V

    .line 503
    .line 504
    .line 505
    :goto_e
    const/4 v7, 0x1

    .line 506
    goto :goto_10

    .line 507
    :cond_1f
    move v7, v8

    .line 508
    const/4 v9, 0x4

    .line 509
    if-ne v11, v7, :cond_20

    .line 510
    .line 511
    iget-object v6, v6, Lonr;->c:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast v6, Ljava/lang/Boolean;

    .line 514
    .line 515
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 516
    .line 517
    .line 518
    move-result v6

    .line 519
    goto :goto_f

    .line 520
    :cond_20
    const/4 v6, 0x0

    .line 521
    :goto_f
    invoke-virtual {v5, v12, v6}, Lomi;->e(Ljava/lang/String;Z)V

    .line 522
    .line 523
    .line 524
    goto :goto_10

    .line 525
    :cond_21
    throw p0

    .line 526
    :cond_22
    move v7, v8

    .line 527
    invoke-virtual {v5, v12}, Lomi;->d(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 528
    .line 529
    .line 530
    :goto_10
    move v8, v7

    .line 531
    const/4 v7, 0x3

    .line 532
    goto/16 :goto_8

    .line 533
    .line 534
    :cond_23
    invoke-virtual {v5}, Lomi;->close()V

    .line 535
    .line 536
    .line 537
    const/4 v6, 0x0

    .line 538
    const/4 v7, 0x3

    .line 539
    goto/16 :goto_7

    .line 540
    .line 541
    :catchall_2
    move-exception v0

    .line 542
    move-object v1, v0

    .line 543
    :try_start_3
    invoke-virtual {v5}, Lomi;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 544
    .line 545
    .line 546
    goto :goto_11

    .line 547
    :catchall_3
    move-exception v0

    .line 548
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 549
    .line 550
    .line 551
    :goto_11
    throw v1

    .line 552
    :cond_24
    iget-object v0, v0, Ltmi;->b:Laaxu;

    .line 553
    .line 554
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    new-instance v2, Lnve;

    .line 559
    .line 560
    const/16 v3, 0xc

    .line 561
    .line 562
    invoke-direct {v2, v3}, Lnve;-><init>(I)V

    .line 563
    .line 564
    .line 565
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 566
    .line 567
    .line 568
    move-result-object v0

    .line 569
    new-instance v2, Lonv;

    .line 570
    .line 571
    const/4 v3, 0x0

    .line 572
    invoke-direct {v2, v3}, Lonv;-><init>(I)V

    .line 573
    .line 574
    .line 575
    invoke-static {v2}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 576
    .line 577
    .line 578
    move-result-object v2

    .line 579
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v0

    .line 583
    check-cast v0, Ljava/util/Set;

    .line 584
    .line 585
    new-instance v2, Ljava/util/ArrayList;

    .line 586
    .line 587
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 588
    .line 589
    .line 590
    invoke-static {}, Lomk;->i()Lxaf;

    .line 591
    .line 592
    .line 593
    move-result-object v3

    .line 594
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 595
    .line 596
    .line 597
    move-result-object v3

    .line 598
    :goto_12
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 599
    .line 600
    .line 601
    move-result v4

    .line 602
    if-eqz v4, :cond_26

    .line 603
    .line 604
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v4

    .line 608
    check-cast v4, Lomh;

    .line 609
    .line 610
    invoke-interface {v4}, Lomh;->h()Ljava/lang/String;

    .line 611
    .line 612
    .line 613
    move-result-object v5

    .line 614
    invoke-interface {v0, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 615
    .line 616
    .line 617
    move-result v5

    .line 618
    if-eqz v5, :cond_25

    .line 619
    .line 620
    invoke-interface {v4}, Lomh;->b()Lonq;

    .line 621
    .line 622
    .line 623
    move-result-object v4

    .line 624
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 625
    .line 626
    .line 627
    :cond_25
    goto :goto_12

    .line 628
    :cond_26
    invoke-virtual {v1, v2}, Laawz;->aT(Ljava/lang/Iterable;)V

    .line 629
    .line 630
    .line 631
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    check-cast v0, Ltmk;

    .line 636
    .line 637
    goto :goto_13

    .line 638
    :cond_27
    sget-object v0, Ltmk;->a:Ltmk;

    .line 639
    .line 640
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    invoke-static {}, Lonw;->f()Ljava/util/List;

    .line 645
    .line 646
    .line 647
    move-result-object v1

    .line 648
    invoke-virtual {v0, v1}, Laawz;->aT(Ljava/lang/Iterable;)V

    .line 649
    .line 650
    .line 651
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    check-cast v0, Ltmk;

    .line 656
    .line 657
    :goto_13
    return-object v0

    .line 658
    :cond_28
    const/16 p0, 0x0

    .line 659
    .line 660
    throw p0
.end method

.method protected final b()Laegx;
    .locals 0

    .line 1
    sget-object p0, Ltmj;->d:Laegx;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final c()Laegx;
    .locals 0

    .line 1
    sget-object p0, Ltmk;->c:Laegx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method
