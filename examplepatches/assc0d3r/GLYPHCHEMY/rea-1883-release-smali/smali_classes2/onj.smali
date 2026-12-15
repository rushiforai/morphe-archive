.class public final synthetic Lonj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbe;


# instance fields
.field public final synthetic a:Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lonj;->a:Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 13

    .line 1
    const-string p1, ","

    .line 2
    .line 3
    iget-object p0, p0, Lonj;->a:Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;

    .line 4
    .line 5
    const-string v0, "flagName"

    .line 6
    .line 7
    invoke-virtual {p2, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "Required value was null."

    .line 12
    .line 13
    if-eqz v0, :cond_29

    .line 14
    .line 15
    const-string v2, "flagValueType"

    .line 16
    .line 17
    invoke-virtual {p2, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    if-eqz v2, :cond_28

    .line 22
    .line 23
    const-string v3, "flagValue"

    .line 24
    .line 25
    invoke-virtual {p2, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    if-eqz v3, :cond_27

    .line 30
    .line 31
    const-string v1, "flagPriority"

    .line 32
    .line 33
    invoke-virtual {p2, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    if-nez p2, :cond_0

    .line 38
    .line 39
    const-string p2, "OVERRIDE"

    .line 40
    .line 41
    :cond_0
    :try_start_0
    const-class v1, Lonp;

    .line 42
    .line 43
    invoke-static {v1, p2}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    check-cast p2, Lonp;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :catch_0
    sget-object p2, Lonp;->f:Lonp;

    .line 51
    .line 52
    :goto_0
    invoke-static {}, Lomk;->i()Lxaf;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    const-string v4, "getAllFlags(...)"

    .line 57
    .line 58
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    const/4 v5, 0x0

    .line 70
    if-eqz v4, :cond_1

    .line 71
    .line 72
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    move-object v6, v4

    .line 77
    check-cast v6, Lomh;

    .line 78
    .line 79
    invoke-interface {v6}, Lomh;->h()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    invoke-static {v6, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v6

    .line 87
    if-nez v6, :cond_2

    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_1
    move-object v4, v5

    .line 91
    :cond_2
    check-cast v4, Lomh;

    .line 92
    .line 93
    if-eqz v4, :cond_26

    .line 94
    .line 95
    :try_start_1
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    const/4 v1, 0x0

    .line 100
    const/4 v6, 0x1

    .line 101
    sparse-switch v0, :sswitch_data_0

    .line 102
    .line 103
    .line 104
    goto/16 :goto_18

    .line 105
    .line 106
    :sswitch_0
    const-string v0, "bytes"

    .line 107
    .line 108
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    if-eqz v0, :cond_25

    .line 113
    .line 114
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    add-int/lit8 v0, v0, -0x1

    .line 119
    .line 120
    move v2, v1

    .line 121
    move v7, v2

    .line 122
    :goto_2
    if-gt v2, v0, :cond_7

    .line 123
    .line 124
    if-eq v6, v7, :cond_3

    .line 125
    .line 126
    move v8, v2

    .line 127
    goto :goto_3

    .line 128
    :cond_3
    move v8, v0

    .line 129
    :goto_3
    invoke-interface {v3, v8}, Ljava/lang/CharSequence;->charAt(I)C

    .line 130
    .line 131
    .line 132
    move-result v8

    .line 133
    invoke-static {v8}, Lacyz;->f(C)Z

    .line 134
    .line 135
    .line 136
    move-result v9

    .line 137
    if-nez v9, :cond_4

    .line 138
    .line 139
    const/16 v9, 0x5b

    .line 140
    .line 141
    if-eq v8, v9, :cond_4

    .line 142
    .line 143
    const/16 v9, 0x5d

    .line 144
    .line 145
    if-eq v8, v9, :cond_4

    .line 146
    .line 147
    move v8, v1

    .line 148
    goto :goto_4

    .line 149
    :cond_4
    move v8, v6

    .line 150
    :goto_4
    if-nez v7, :cond_6

    .line 151
    .line 152
    if-nez v8, :cond_5

    .line 153
    .line 154
    move v7, v6

    .line 155
    goto :goto_5

    .line 156
    :cond_5
    add-int/lit8 v2, v2, 0x1

    .line 157
    .line 158
    goto :goto_5

    .line 159
    :cond_6
    if-eqz v8, :cond_7

    .line 160
    .line 161
    add-int/lit8 v0, v0, -0x1

    .line 162
    .line 163
    :goto_5
    goto :goto_2

    .line 164
    :cond_7
    add-int/2addr v0, v6

    .line 165
    invoke-interface {v3, v2, v0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 174
    .line 175
    .line 176
    move-result v2

    .line 177
    if-nez v2, :cond_8

    .line 178
    .line 179
    new-array p1, v1, [B

    .line 180
    .line 181
    goto/16 :goto_15

    .line 182
    .line 183
    :cond_8
    sget-object v2, Lonn;->a:Lacwt;

    .line 184
    .line 185
    new-instance v7, Lacub;

    .line 186
    .line 187
    check-cast v2, Lacue;

    .line 188
    .line 189
    invoke-direct {v7, v2}, Lacub;-><init>(Lacue;)V

    .line 190
    .line 191
    .line 192
    :goto_6
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 193
    .line 194
    .line 195
    move-result v2

    .line 196
    const/4 v8, 0x2

    .line 197
    const/4 v9, 0x3

    .line 198
    const/4 v10, 0x4

    .line 199
    const/4 v11, 0x5

    .line 200
    if-eqz v2, :cond_e

    .line 201
    .line 202
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    check-cast v2, Lonp;

    .line 207
    .line 208
    invoke-interface {v4, v2, v1}, Lomh;->f(Lonp;Z)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    instance-of v12, v2, [B

    .line 213
    .line 214
    if-eqz v12, :cond_9

    .line 215
    .line 216
    check-cast v2, [B

    .line 217
    .line 218
    goto :goto_7

    .line 219
    :cond_9
    move-object v2, v5

    .line 220
    :goto_7
    if-eqz v2, :cond_d

    .line 221
    .line 222
    array-length v12, v2

    .line 223
    if-eqz v12, :cond_d

    .line 224
    .line 225
    invoke-static {v2}, Lkwf;->v([B)Labaq;

    .line 226
    .line 227
    .line 228
    move-result-object v5

    .line 229
    if-eqz v5, :cond_a

    .line 230
    .line 231
    move v2, v9

    .line 232
    goto :goto_8

    .line 233
    :cond_a
    invoke-static {v2}, Lkwf;->t([B)Labao;

    .line 234
    .line 235
    .line 236
    move-result-object v5

    .line 237
    if-eqz v5, :cond_b

    .line 238
    .line 239
    move v2, v6

    .line 240
    goto :goto_8

    .line 241
    :cond_b
    invoke-static {v2}, Lkwf;->u([B)Labap;

    .line 242
    .line 243
    .line 244
    move-result-object v2
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_3

    .line 245
    if-eqz v2, :cond_c

    .line 246
    .line 247
    move v2, v8

    .line 248
    goto :goto_8

    .line 249
    :cond_c
    move v2, v10

    .line 250
    goto :goto_8

    .line 251
    :cond_d
    goto :goto_6

    .line 252
    :cond_e
    move v2, v11

    .line 253
    :goto_8
    if-ne v2, v10, :cond_f

    .line 254
    .line 255
    :try_start_2
    sget-object p1, Lxnn;->d:Lxnn;

    .line 256
    .line 257
    invoke-virtual {p1, v0}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 258
    .line 259
    .line 260
    move-result-object p1
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1

    .line 261
    goto/16 :goto_15

    .line 262
    .line 263
    :catch_1
    move-exception p1

    .line 264
    :try_start_3
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 265
    .line 266
    const-string v0, "Failed to parse base64 flag value: "

    .line 267
    .line 268
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    invoke-direct {p2, v0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 273
    .line 274
    .line 275
    throw p2

    .line 276
    :cond_f
    invoke-static {v0, p1, v1}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 277
    .line 278
    .line 279
    move-result v5

    .line 280
    const/16 v7, 0xa

    .line 281
    .line 282
    if-eqz v5, :cond_12

    .line 283
    .line 284
    filled-new-array {p1}, [Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    move-result-object v5

    .line 288
    invoke-static {v0, v5, v1}, Lacyo;->ax(Ljava/lang/CharSequence;[Ljava/lang/String;I)Ljava/util/List;

    .line 289
    .line 290
    .line 291
    move-result-object v5

    .line 292
    new-instance v10, Ljava/util/ArrayList;

    .line 293
    .line 294
    invoke-static {v5, v7}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 295
    .line 296
    .line 297
    move-result v7

    .line 298
    invoke-direct {v10, v7}, Ljava/util/ArrayList;-><init>(I)V

    .line 299
    .line 300
    .line 301
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 302
    .line 303
    .line 304
    move-result-object v5

    .line 305
    :goto_9
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 306
    .line 307
    .line 308
    move-result v7

    .line 309
    if-eqz v7, :cond_10

    .line 310
    .line 311
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v7

    .line 315
    check-cast v7, Ljava/lang/String;

    .line 316
    .line 317
    invoke-static {v7}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 318
    .line 319
    .line 320
    move-result-object v7

    .line 321
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v7

    .line 325
    invoke-interface {v10, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 326
    .line 327
    .line 328
    goto :goto_9

    .line 329
    :cond_10
    new-instance v5, Ljava/util/ArrayList;

    .line 330
    .line 331
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 332
    .line 333
    .line 334
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 335
    .line 336
    .line 337
    move-result-object v7

    .line 338
    :goto_a
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 339
    .line 340
    .line 341
    move-result v10

    .line 342
    if-eqz v10, :cond_15

    .line 343
    .line 344
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object v10

    .line 348
    move-object v12, v10

    .line 349
    check-cast v12, Ljava/lang/String;

    .line 350
    .line 351
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 352
    .line 353
    .line 354
    move-result v12

    .line 355
    if-lez v12, :cond_11

    .line 356
    .line 357
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 358
    .line 359
    .line 360
    :cond_11
    goto :goto_a

    .line 361
    :cond_12
    new-instance v5, Laday;

    .line 362
    .line 363
    const-string v10, "\\s+"

    .line 364
    .line 365
    invoke-direct {v5, v10}, Laday;-><init>(Ljava/lang/String;)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {v5, v0}, Laday;->h(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 369
    .line 370
    .line 371
    move-result-object v5

    .line 372
    new-instance v10, Ljava/util/ArrayList;

    .line 373
    .line 374
    invoke-static {v5, v7}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 375
    .line 376
    .line 377
    move-result v7

    .line 378
    invoke-direct {v10, v7}, Ljava/util/ArrayList;-><init>(I)V

    .line 379
    .line 380
    .line 381
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 382
    .line 383
    .line 384
    move-result-object v5

    .line 385
    :goto_b
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 386
    .line 387
    .line 388
    move-result v7

    .line 389
    if-eqz v7, :cond_13

    .line 390
    .line 391
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v7

    .line 395
    check-cast v7, Ljava/lang/String;

    .line 396
    .line 397
    invoke-static {v7}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 398
    .line 399
    .line 400
    move-result-object v7

    .line 401
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v7

    .line 405
    invoke-interface {v10, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 406
    .line 407
    .line 408
    goto :goto_b

    .line 409
    :cond_13
    new-instance v5, Ljava/util/ArrayList;

    .line 410
    .line 411
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 412
    .line 413
    .line 414
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 415
    .line 416
    .line 417
    move-result-object v7

    .line 418
    :goto_c
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 419
    .line 420
    .line 421
    move-result v10

    .line 422
    if-eqz v10, :cond_15

    .line 423
    .line 424
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v10

    .line 428
    move-object v12, v10

    .line 429
    check-cast v12, Ljava/lang/String;

    .line 430
    .line 431
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 432
    .line 433
    .line 434
    move-result v12

    .line 435
    if-lez v12, :cond_14

    .line 436
    .line 437
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 438
    .line 439
    .line 440
    :cond_14
    goto :goto_c

    .line 441
    :cond_15
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 442
    .line 443
    .line 444
    move-result v7

    .line 445
    if-nez v7, :cond_17

    .line 446
    .line 447
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 448
    .line 449
    .line 450
    move-result-object v7

    .line 451
    :goto_d
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 452
    .line 453
    .line 454
    move-result v10

    .line 455
    if-eqz v10, :cond_17

    .line 456
    .line 457
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    move-result-object v10

    .line 461
    check-cast v10, Ljava/lang/String;

    .line 462
    .line 463
    invoke-static {v10}, Lacyo;->S(Ljava/lang/String;)Ljava/lang/Integer;

    .line 464
    .line 465
    .line 466
    move-result-object v10

    .line 467
    if-nez v10, :cond_16

    .line 468
    .line 469
    move v7, v1

    .line 470
    goto :goto_e

    .line 471
    :cond_16
    goto :goto_d

    .line 472
    :cond_17
    move v7, v6

    .line 473
    :goto_e
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 474
    .line 475
    .line 476
    move-result v10

    .line 477
    if-nez v10, :cond_19

    .line 478
    .line 479
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 480
    .line 481
    .line 482
    move-result-object v10

    .line 483
    :goto_f
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 484
    .line 485
    .line 486
    move-result v12

    .line 487
    if-eqz v12, :cond_19

    .line 488
    .line 489
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v12

    .line 493
    check-cast v12, Ljava/lang/String;

    .line 494
    .line 495
    invoke-static {v12}, Lacyo;->T(Ljava/lang/String;)Ljava/lang/Long;

    .line 496
    .line 497
    .line 498
    move-result-object v12
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_3

    .line 499
    if-nez v12, :cond_18

    .line 500
    .line 501
    move v10, v1

    .line 502
    goto :goto_10

    .line 503
    :cond_18
    goto :goto_f

    .line 504
    :cond_19
    move v10, v6

    .line 505
    :goto_10
    const-string v12, "newBuilder(...)"

    .line 506
    .line 507
    if-eqz v10, :cond_1c

    .line 508
    .line 509
    if-eq v2, v8, :cond_1a

    .line 510
    .line 511
    if-nez v7, :cond_1c

    .line 512
    .line 513
    if-ne v2, v6, :cond_1a

    .line 514
    .line 515
    move v2, v6

    .line 516
    goto :goto_12

    .line 517
    :cond_1a
    :try_start_4
    sget-object p1, Labap;->a:Labap;

    .line 518
    .line 519
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 520
    .line 521
    .line 522
    move-result-object p1

    .line 523
    invoke-static {p1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    :goto_11
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 531
    .line 532
    .line 533
    move-result v1

    .line 534
    if-eqz v1, :cond_1b

    .line 535
    .line 536
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    check-cast v1, Ljava/lang/String;

    .line 541
    .line 542
    invoke-static {v1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 543
    .line 544
    .line 545
    move-result-wide v1

    .line 546
    invoke-virtual {p1}, Laawz;->O()V

    .line 547
    .line 548
    .line 549
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 550
    .line 551
    check-cast v3, Labap;

    .line 552
    .line 553
    invoke-virtual {v3}, Labap;->b()V

    .line 554
    .line 555
    .line 556
    iget-object v3, v3, Labap;->b:Laaxo;

    .line 557
    .line 558
    invoke-interface {v3, v1, v2}, Laaxo;->f(J)V

    .line 559
    .line 560
    .line 561
    goto :goto_11

    .line 562
    :cond_1b
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 563
    .line 564
    .line 565
    move-result-object p1

    .line 566
    check-cast p1, Labap;

    .line 567
    .line 568
    invoke-virtual {p1}, Laavp;->j()[B

    .line 569
    .line 570
    .line 571
    move-result-object p1

    .line 572
    goto/16 :goto_15

    .line 573
    .line 574
    :cond_1c
    :goto_12
    if-eqz v7, :cond_1e

    .line 575
    .line 576
    sget-object p1, Labao;->a:Labao;

    .line 577
    .line 578
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 579
    .line 580
    .line 581
    move-result-object p1

    .line 582
    invoke-static {p1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 586
    .line 587
    .line 588
    move-result-object v0

    .line 589
    :goto_13
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 590
    .line 591
    .line 592
    move-result v1

    .line 593
    if-eqz v1, :cond_1d

    .line 594
    .line 595
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 596
    .line 597
    .line 598
    move-result-object v1

    .line 599
    check-cast v1, Ljava/lang/String;

    .line 600
    .line 601
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 602
    .line 603
    .line 604
    move-result v1

    .line 605
    invoke-virtual {p1, v1}, Laawz;->cD(I)V

    .line 606
    .line 607
    .line 608
    goto :goto_13

    .line 609
    :cond_1d
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 610
    .line 611
    .line 612
    move-result-object p1

    .line 613
    check-cast p1, Labao;

    .line 614
    .line 615
    invoke-virtual {p1}, Laavp;->j()[B

    .line 616
    .line 617
    .line 618
    move-result-object p1
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_3

    .line 619
    goto/16 :goto_15

    .line 620
    .line 621
    :cond_1e
    const-string v7, "\'"

    .line 622
    .line 623
    const-string v8, "\""

    .line 624
    .line 625
    if-eq v2, v9, :cond_21

    .line 626
    .line 627
    if-nez v10, :cond_1f

    .line 628
    .line 629
    :try_start_5
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 630
    .line 631
    .line 632
    move-result v9

    .line 633
    if-gt v9, v6, :cond_21

    .line 634
    .line 635
    invoke-static {v0, p1, v1}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 636
    .line 637
    .line 638
    move-result p1
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_3

    .line 639
    if-nez p1, :cond_21

    .line 640
    .line 641
    :cond_1f
    :try_start_6
    sget-object p1, Lxnn;->d:Lxnn;

    .line 642
    .line 643
    invoke-virtual {p1, v0}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 644
    .line 645
    .line 646
    move-result-object p1
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_2

    .line 647
    goto :goto_15

    .line 648
    :catch_2
    move-exception p1

    .line 649
    if-ne v2, v11, :cond_20

    .line 650
    .line 651
    :try_start_7
    invoke-static {v0, v8}, Lacyo;->af(Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 652
    .line 653
    .line 654
    move-result-object p1

    .line 655
    invoke-static {p1, v7}, Lacyo;->af(Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 656
    .line 657
    .line 658
    move-result-object p1

    .line 659
    sget-object v0, Labaq;->a:Labaq;

    .line 660
    .line 661
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 662
    .line 663
    .line 664
    move-result-object v0

    .line 665
    invoke-virtual {v0, p1}, Laawz;->cE(Ljava/lang/String;)V

    .line 666
    .line 667
    .line 668
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 669
    .line 670
    .line 671
    move-result-object p1

    .line 672
    check-cast p1, Labaq;

    .line 673
    .line 674
    invoke-virtual {p1}, Laavp;->j()[B

    .line 675
    .line 676
    .line 677
    move-result-object p1

    .line 678
    goto :goto_15

    .line 679
    :cond_20
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 680
    .line 681
    const-string v0, "Failed to parse byte flag value: "

    .line 682
    .line 683
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 684
    .line 685
    .line 686
    move-result-object v0

    .line 687
    invoke-direct {p2, v0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 688
    .line 689
    .line 690
    throw p2

    .line 691
    :cond_21
    sget-object p1, Labaq;->a:Labaq;

    .line 692
    .line 693
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 694
    .line 695
    .line 696
    move-result-object p1

    .line 697
    invoke-static {p1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 698
    .line 699
    .line 700
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 701
    .line 702
    .line 703
    move-result-object v0

    .line 704
    :goto_14
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 705
    .line 706
    .line 707
    move-result v1

    .line 708
    if-eqz v1, :cond_22

    .line 709
    .line 710
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 711
    .line 712
    .line 713
    move-result-object v1

    .line 714
    check-cast v1, Ljava/lang/String;

    .line 715
    .line 716
    invoke-static {v1, v8}, Lacyo;->af(Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 717
    .line 718
    .line 719
    move-result-object v1

    .line 720
    invoke-static {v1, v7}, Lacyo;->af(Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v1

    .line 724
    invoke-virtual {p1, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 725
    .line 726
    .line 727
    goto :goto_14

    .line 728
    :cond_22
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 729
    .line 730
    .line 731
    move-result-object p1

    .line 732
    check-cast p1, Labaq;

    .line 733
    .line 734
    invoke-virtual {p1}, Laavp;->j()[B

    .line 735
    .line 736
    .line 737
    move-result-object p1

    .line 738
    :goto_15
    move-object v3, p1

    .line 739
    check-cast v3, Ljava/io/Serializable;

    .line 740
    .line 741
    goto :goto_17

    .line 742
    :sswitch_1
    const-string p1, "boolean"

    .line 743
    .line 744
    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 745
    .line 746
    .line 747
    move-result p1

    .line 748
    if-eqz p1, :cond_25

    .line 749
    .line 750
    const-string p1, "true"

    .line 751
    .line 752
    invoke-static {v3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 753
    .line 754
    .line 755
    move-result p1

    .line 756
    if-eqz p1, :cond_23

    .line 757
    .line 758
    move v1, v6

    .line 759
    goto :goto_16

    .line 760
    :cond_23
    const-string p1, "false"

    .line 761
    .line 762
    invoke-static {v3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 763
    .line 764
    .line 765
    move-result p1

    .line 766
    if-eqz p1, :cond_24

    .line 767
    .line 768
    :goto_16
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 769
    .line 770
    .line 771
    move-result-object v3

    .line 772
    goto :goto_17

    .line 773
    :cond_24
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 774
    .line 775
    const-string p2, "The string doesn\'t represent a boolean value: "

    .line 776
    .line 777
    invoke-virtual {p2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 778
    .line 779
    .line 780
    move-result-object p2

    .line 781
    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 782
    .line 783
    .line 784
    throw p1

    .line 785
    :sswitch_2
    const-string p1, "long"

    .line 786
    .line 787
    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 788
    .line 789
    .line 790
    move-result p1

    .line 791
    if-eqz p1, :cond_25

    .line 792
    .line 793
    invoke-static {v3}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 794
    .line 795
    .line 796
    move-result-wide v0

    .line 797
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 798
    .line 799
    .line 800
    move-result-object v3

    .line 801
    goto :goto_17

    .line 802
    :sswitch_3
    const-string p1, "string"

    .line 803
    .line 804
    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 805
    .line 806
    .line 807
    move-result p1

    .line 808
    if-eqz p1, :cond_25

    .line 809
    .line 810
    goto :goto_17

    .line 811
    :sswitch_4
    const-string p1, "double"

    .line 812
    .line 813
    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 814
    .line 815
    .line 816
    move-result p1

    .line 817
    if-eqz p1, :cond_25

    .line 818
    .line 819
    invoke-static {v3}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 820
    .line 821
    .line 822
    move-result-wide v0

    .line 823
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 824
    .line 825
    .line 826
    move-result-object v3
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_3

    .line 827
    :goto_17
    invoke-static {p2}, Lomk;->g(Lonp;)Lomu;

    .line 828
    .line 829
    .line 830
    move-result-object p1

    .line 831
    invoke-interface {p1, v4, v3}, Lomu;->h(Lomh;Ljava/lang/Object;)V

    .line 832
    .line 833
    .line 834
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;->m()V

    .line 835
    .line 836
    .line 837
    goto :goto_19

    .line 838
    :cond_25
    :goto_18
    :try_start_8
    new-instance p1, Lactj;

    .line 839
    .line 840
    const-string p2, "unknown flag value type"

    .line 841
    .line 842
    new-instance v0, Ljava/lang/StringBuilder;

    .line 843
    .line 844
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 845
    .line 846
    .line 847
    const-string v1, "An operation is not implemented: "

    .line 848
    .line 849
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 850
    .line 851
    .line 852
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 853
    .line 854
    .line 855
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 856
    .line 857
    .line 858
    move-result-object p2

    .line 859
    invoke-direct {p1, p2}, Lactj;-><init>(Ljava/lang/String;)V

    .line 860
    .line 861
    .line 862
    throw p1
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_3

    .line 863
    :catch_3
    move-exception p1

    .line 864
    new-instance p2, Landroid/app/AlertDialog$Builder;

    .line 865
    .line 866
    invoke-virtual {p0}, Lac;->D()Laf;

    .line 867
    .line 868
    .line 869
    move-result-object p0

    .line 870
    invoke-direct {p2, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    .line 871
    .line 872
    .line 873
    invoke-interface {v4}, Lomh;->h()Ljava/lang/String;

    .line 874
    .line 875
    .line 876
    move-result-object p0

    .line 877
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 878
    .line 879
    .line 880
    move-result-object p0

    .line 881
    const-string v0, "Failed to override flag: "

    .line 882
    .line 883
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 884
    .line 885
    .line 886
    move-result-object p0

    .line 887
    invoke-virtual {p2, p0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    .line 888
    .line 889
    .line 890
    move-result-object p0

    .line 891
    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 892
    .line 893
    .line 894
    move-result-object p1

    .line 895
    invoke-virtual {p0, p1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    .line 896
    .line 897
    .line 898
    move-result-object p0

    .line 899
    new-instance p1, Lflm;

    .line 900
    .line 901
    const/4 p2, 0x6

    .line 902
    invoke-direct {p1, p2}, Lflm;-><init>(I)V

    .line 903
    .line 904
    .line 905
    const p2, 0x7f1404fb

    .line 906
    .line 907
    .line 908
    invoke-virtual {p0, p2, p1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(ILandroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    .line 909
    .line 910
    .line 911
    move-result-object p0

    .line 912
    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    .line 913
    .line 914
    .line 915
    move-result-object p0

    .line 916
    invoke-virtual {p0}, Landroid/app/AlertDialog;->show()V

    .line 917
    .line 918
    .line 919
    :cond_26
    :goto_19
    return-void

    .line 920
    :cond_27
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 921
    .line 922
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 923
    .line 924
    .line 925
    throw p0

    .line 926
    :cond_28
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 927
    .line 928
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 929
    .line 930
    .line 931
    throw p0

    .line 932
    :cond_29
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 933
    .line 934
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 935
    .line 936
    .line 937
    throw p0

    .line 938
    nop

    .line 939
    :sswitch_data_0
    .sparse-switch
        -0x4f08842f -> :sswitch_4
        -0x352a9fef -> :sswitch_3
        0x32c67c -> :sswitch_2
        0x3db6c28 -> :sswitch_1
        0x59dc06b -> :sswitch_0
    .end sparse-switch
.end method
