.class public final synthetic Lubg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lubk;

.field public final synthetic b:Ltxq;

.field public final synthetic c:Ltxx;

.field public final synthetic d:Lyah;


# direct methods
.method public synthetic constructor <init>(Lubk;Ltxq;Ltxx;Lyah;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubg;->a:Lubk;

    .line 5
    .line 6
    iput-object p2, p0, Lubg;->b:Ltxq;

    .line 7
    .line 8
    iput-object p3, p0, Lubg;->c:Ltxx;

    .line 9
    .line 10
    iput-object p4, p0, Lubg;->d:Lyah;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "%s %s"

    .line 4
    .line 5
    const-string v2, "MDDManager"

    .line 6
    .line 7
    move-object/from16 v3, p1

    .line 8
    .line 9
    check-cast v3, Ljava/lang/Void;

    .line 10
    .line 11
    iget-object v3, v0, Lubg;->b:Ltxq;

    .line 12
    .line 13
    iget-object v4, v3, Ltxq;->d:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    iget-object v5, v0, Lubg;->d:Lyah;

    .line 20
    .line 21
    const-string v6, "DataFileGroupValidator"

    .line 22
    .line 23
    if-eqz v4, :cond_0

    .line 24
    .line 25
    const-string v0, "%s Group name missing in added group"

    .line 26
    .line 27
    invoke-static {v0, v6}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    goto/16 :goto_a

    .line 31
    .line 32
    :cond_0
    iget-object v4, v3, Ltxq;->d:Ljava/lang/String;

    .line 33
    .line 34
    const-string v7, "|"

    .line 35
    .line 36
    invoke-virtual {v4, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    if-eqz v4, :cond_1

    .line 41
    .line 42
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 43
    .line 44
    const-string v1, "%s Group name = %s contains \'|\'"

    .line 45
    .line 46
    invoke-static {v1, v6, v0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto/16 :goto_a

    .line 50
    .line 51
    :cond_1
    iget-object v4, v0, Lubg;->a:Lubk;

    .line 52
    .line 53
    iget-object v8, v4, Lubk;->i:Ltxg;

    .line 54
    .line 55
    invoke-interface {v8}, Ltxg;->x()V

    .line 56
    .line 57
    .line 58
    iget-object v9, v3, Ltxq;->e:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {v9, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 61
    .line 62
    .line 63
    move-result v9

    .line 64
    if-eqz v9, :cond_2

    .line 65
    .line 66
    iget-object v0, v3, Ltxq;->e:Ljava/lang/String;

    .line 67
    .line 68
    const-string v1, "%s Owner package = %s contains \'|\'"

    .line 69
    .line 70
    invoke-static {v1, v6, v0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    goto/16 :goto_a

    .line 74
    .line 75
    :cond_2
    iget-object v9, v3, Ltxq;->o:Laaxu;

    .line 76
    .line 77
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v9

    .line 81
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v10

    .line 85
    const/4 v15, 0x2

    .line 86
    const-wide/16 v16, 0x0

    .line 87
    .line 88
    if-eqz v10, :cond_1b

    .line 89
    .line 90
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v10

    .line 94
    check-cast v10, Ltxn;

    .line 95
    .line 96
    const/16 p1, 0x10

    .line 97
    .line 98
    iget-object v13, v10, Ltxn;->c:Ljava/lang/String;

    .line 99
    .line 100
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 101
    .line 102
    .line 103
    move-result v13

    .line 104
    if-nez v13, :cond_19

    .line 105
    .line 106
    iget-object v13, v10, Ltxn;->c:Ljava/lang/String;

    .line 107
    .line 108
    invoke-virtual {v13, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 109
    .line 110
    .line 111
    move-result v13

    .line 112
    if-nez v13, :cond_19

    .line 113
    .line 114
    invoke-static {v10}, Lvki;->Z(Ltxn;)Z

    .line 115
    .line 116
    .line 117
    move-result v13

    .line 118
    if-eqz v13, :cond_3

    .line 119
    .line 120
    iget v13, v10, Ltxn;->b:I

    .line 121
    .line 122
    and-int/lit8 v13, v13, 0x40

    .line 123
    .line 124
    if-eqz v13, :cond_4

    .line 125
    .line 126
    iget-object v13, v10, Ltxn;->i:Ljava/lang/String;

    .line 127
    .line 128
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 129
    .line 130
    .line 131
    move-result v13

    .line 132
    if-nez v13, :cond_4

    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_3
    iget v13, v10, Ltxn;->b:I

    .line 136
    .line 137
    and-int/lit8 v13, v13, 0x10

    .line 138
    .line 139
    if-eqz v13, :cond_4

    .line 140
    .line 141
    iget-object v13, v10, Ltxn;->g:Ljava/lang/String;

    .line 142
    .line 143
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 144
    .line 145
    .line 146
    move-result v13

    .line 147
    if-nez v13, :cond_4

    .line 148
    .line 149
    :goto_1
    const/4 v13, 0x1

    .line 150
    goto :goto_2

    .line 151
    :cond_4
    const/4 v13, 0x0

    .line 152
    :goto_2
    const/16 v18, 0x3

    .line 153
    .line 154
    iget v14, v10, Ltxn;->f:I

    .line 155
    .line 156
    invoke-static {v14}, La;->aH(I)I

    .line 157
    .line 158
    .line 159
    move-result v14

    .line 160
    if-nez v14, :cond_5

    .line 161
    .line 162
    const/4 v14, 0x1

    .line 163
    :cond_5
    add-int/lit8 v14, v14, -0x1

    .line 164
    .line 165
    if-eqz v14, :cond_7

    .line 166
    .line 167
    if-nez v13, :cond_6

    .line 168
    .line 169
    const/4 v14, 0x1

    .line 170
    goto :goto_3

    .line 171
    :cond_6
    const/4 v14, 0x0

    .line 172
    goto :goto_3

    .line 173
    :cond_7
    move v14, v13

    .line 174
    :goto_3
    invoke-static {v10}, Lvki;->Z(Ltxn;)Z

    .line 175
    .line 176
    .line 177
    move-result v19

    .line 178
    if-eqz v19, :cond_8

    .line 179
    .line 180
    if-nez v13, :cond_8

    .line 181
    .line 182
    const/4 v13, 0x1

    .line 183
    goto :goto_4

    .line 184
    :cond_8
    const/4 v13, 0x0

    .line 185
    :goto_4
    or-int/2addr v14, v13

    .line 186
    iget v13, v10, Ltxn;->n:I

    .line 187
    .line 188
    invoke-static {v13}, La;->aH(I)I

    .line 189
    .line 190
    .line 191
    move-result v13

    .line 192
    if-eqz v13, :cond_9

    .line 193
    .line 194
    if-ne v13, v15, :cond_9

    .line 195
    .line 196
    iget-object v13, v10, Ltxn;->o:Ljava/lang/String;

    .line 197
    .line 198
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 199
    .line 200
    .line 201
    move-result v13

    .line 202
    if-eqz v13, :cond_9

    .line 203
    .line 204
    const/4 v13, 0x0

    .line 205
    goto :goto_5

    .line 206
    :cond_9
    const/4 v13, 0x1

    .line 207
    :goto_5
    iget-object v15, v10, Ltxn;->d:Ljava/lang/String;

    .line 208
    .line 209
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    .line 210
    .line 211
    .line 212
    move-result v15

    .line 213
    if-nez v15, :cond_1a

    .line 214
    .line 215
    iget-object v15, v10, Ltxn;->d:Ljava/lang/String;

    .line 216
    .line 217
    invoke-virtual {v15, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 218
    .line 219
    .line 220
    move-result v15

    .line 221
    if-nez v15, :cond_1a

    .line 222
    .line 223
    iget-wide v11, v10, Ltxn;->e:J

    .line 224
    .line 225
    cmp-long v11, v11, v16

    .line 226
    .line 227
    if-ltz v11, :cond_1a

    .line 228
    .line 229
    if-eqz v14, :cond_1a

    .line 230
    .line 231
    if-eqz v13, :cond_1a

    .line 232
    .line 233
    invoke-static {v10}, Lvki;->Y(Ltxn;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v11

    .line 237
    invoke-virtual {v11, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 238
    .line 239
    .line 240
    move-result v11

    .line 241
    if-nez v11, :cond_1a

    .line 242
    .line 243
    iget v11, v10, Ltxn;->b:I

    .line 244
    .line 245
    and-int/lit8 v11, v11, 0x20

    .line 246
    .line 247
    const/4 v12, 0x4

    .line 248
    if-eqz v11, :cond_11

    .line 249
    .line 250
    iget-object v11, v10, Ltxn;->h:Labnr;

    .line 251
    .line 252
    if-nez v11, :cond_a

    .line 253
    .line 254
    sget-object v11, Labnr;->a:Labnr;

    .line 255
    .line 256
    :cond_a
    invoke-static {v11}, Lvki;->aw(Labnr;)Z

    .line 257
    .line 258
    .line 259
    move-result v11

    .line 260
    if-eqz v11, :cond_22

    .line 261
    .line 262
    iget-object v11, v3, Ltxq;->d:Ljava/lang/String;

    .line 263
    .line 264
    invoke-static {v10}, Lvki;->Z(Ltxn;)Z

    .line 265
    .line 266
    .line 267
    move-result v13

    .line 268
    if-eqz v13, :cond_f

    .line 269
    .line 270
    invoke-interface {v8}, Ltxg;->n()V

    .line 271
    .line 272
    .line 273
    iget-object v13, v10, Ltxn;->h:Labnr;

    .line 274
    .line 275
    if-nez v13, :cond_b

    .line 276
    .line 277
    sget-object v13, Labnr;->a:Labnr;

    .line 278
    .line 279
    :cond_b
    iget-object v13, v13, Labnr;->b:Laaxu;

    .line 280
    .line 281
    invoke-interface {v13}, Laaxu;->size()I

    .line 282
    .line 283
    .line 284
    move-result v13

    .line 285
    const/4 v14, 0x1

    .line 286
    if-le v13, v14, :cond_c

    .line 287
    .line 288
    iget-object v0, v10, Ltxn;->c:Ljava/lang/String;

    .line 289
    .line 290
    const-string v1, "Download zip folder transform cannot not be applied with other transforms. Group = %s, file id = %s"

    .line 291
    .line 292
    invoke-static {v1, v11, v0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 293
    .line 294
    .line 295
    goto/16 :goto_a

    .line 296
    .line 297
    :cond_c
    iget-object v13, v10, Ltxn;->h:Labnr;

    .line 298
    .line 299
    if-nez v13, :cond_d

    .line 300
    .line 301
    sget-object v13, Labnr;->a:Labnr;

    .line 302
    .line 303
    :cond_d
    iget-object v13, v13, Labnr;->b:Laaxu;

    .line 304
    .line 305
    const/4 v15, 0x0

    .line 306
    invoke-interface {v13, v15}, Laaxu;->get(I)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v13

    .line 310
    check-cast v13, Labnq;

    .line 311
    .line 312
    iget v14, v13, Labnq;->b:I

    .line 313
    .line 314
    if-ne v14, v12, :cond_e

    .line 315
    .line 316
    iget-object v13, v13, Labnq;->c:Ljava/lang/Object;

    .line 317
    .line 318
    check-cast v13, Labns;

    .line 319
    .line 320
    goto :goto_6

    .line 321
    :cond_e
    sget-object v13, Labns;->a:Labns;

    .line 322
    .line 323
    :goto_6
    const-string v14, "*"

    .line 324
    .line 325
    iget-object v13, v13, Labns;->c:Ljava/lang/String;

    .line 326
    .line 327
    invoke-virtual {v14, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 328
    .line 329
    .line 330
    move-result v13

    .line 331
    if-nez v13, :cond_f

    .line 332
    .line 333
    iget-object v0, v10, Ltxn;->c:Ljava/lang/String;

    .line 334
    .line 335
    const-string v1, "Download zip folder transform can only have * as target. Group = %s, file id = %s"

    .line 336
    .line 337
    invoke-static {v1, v11, v0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 338
    .line 339
    .line 340
    goto/16 :goto_a

    .line 341
    .line 342
    :cond_f
    iget v11, v10, Ltxn;->f:I

    .line 343
    .line 344
    invoke-static {v11}, La;->aH(I)I

    .line 345
    .line 346
    .line 347
    move-result v11

    .line 348
    if-eqz v11, :cond_10

    .line 349
    .line 350
    const/4 v13, 0x2

    .line 351
    if-eq v11, v13, :cond_11

    .line 352
    .line 353
    :cond_10
    iget v11, v10, Ltxn;->b:I

    .line 354
    .line 355
    and-int/lit8 v11, v11, 0x40

    .line 356
    .line 357
    if-nez v11, :cond_11

    .line 358
    .line 359
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 360
    .line 361
    iget-object v1, v10, Ltxn;->c:Ljava/lang/String;

    .line 362
    .line 363
    const-string v2, "Download checksum must be provided. Group = %s, file id = %s"

    .line 364
    .line 365
    invoke-static {v2, v0, v1}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 366
    .line 367
    .line 368
    goto/16 :goto_a

    .line 369
    .line 370
    :cond_11
    iget v11, v10, Ltxn;->b:I

    .line 371
    .line 372
    and-int/lit16 v11, v11, 0x100

    .line 373
    .line 374
    if-eqz v11, :cond_13

    .line 375
    .line 376
    iget-object v11, v10, Ltxn;->k:Labnr;

    .line 377
    .line 378
    if-nez v11, :cond_12

    .line 379
    .line 380
    sget-object v11, Labnr;->a:Labnr;

    .line 381
    .line 382
    :cond_12
    invoke-static {v11}, Lvki;->aw(Labnr;)Z

    .line 383
    .line 384
    .line 385
    move-result v11

    .line 386
    if-eqz v11, :cond_22

    .line 387
    .line 388
    :cond_13
    iget-object v11, v3, Ltxq;->d:Ljava/lang/String;

    .line 389
    .line 390
    iget-object v13, v10, Ltxn;->l:Laaxu;

    .line 391
    .line 392
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 393
    .line 394
    .line 395
    move-result-object v13

    .line 396
    :goto_7
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 397
    .line 398
    .line 399
    move-result v14

    .line 400
    if-eqz v14, :cond_17

    .line 401
    .line 402
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v14

    .line 406
    check-cast v14, Ltxr;

    .line 407
    .line 408
    iget-object v15, v14, Ltxr;->c:Ljava/lang/String;

    .line 409
    .line 410
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    .line 411
    .line 412
    .line 413
    move-result v15

    .line 414
    if-nez v15, :cond_16

    .line 415
    .line 416
    iget-object v15, v14, Ltxr;->c:Ljava/lang/String;

    .line 417
    .line 418
    invoke-virtual {v15, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 419
    .line 420
    .line 421
    move-result v15

    .line 422
    if-nez v15, :cond_16

    .line 423
    .line 424
    iget v15, v14, Ltxr;->b:I

    .line 425
    .line 426
    const/16 v19, 0x2

    .line 427
    .line 428
    and-int/lit8 v15, v15, 0x2

    .line 429
    .line 430
    if-eqz v15, :cond_16

    .line 431
    .line 432
    move-object v15, v13

    .line 433
    iget-wide v12, v14, Ltxr;->d:J

    .line 434
    .line 435
    cmp-long v12, v12, v16

    .line 436
    .line 437
    if-ltz v12, :cond_16

    .line 438
    .line 439
    iget-object v12, v14, Ltxr;->e:Ljava/lang/String;

    .line 440
    .line 441
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 442
    .line 443
    .line 444
    move-result v12

    .line 445
    if-nez v12, :cond_16

    .line 446
    .line 447
    iget-object v12, v14, Ltxr;->e:Ljava/lang/String;

    .line 448
    .line 449
    invoke-virtual {v12, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 450
    .line 451
    .line 452
    move-result v12

    .line 453
    if-nez v12, :cond_16

    .line 454
    .line 455
    iget v12, v14, Ltxr;->b:I

    .line 456
    .line 457
    and-int/lit8 v13, v12, 0x8

    .line 458
    .line 459
    if-eqz v13, :cond_16

    .line 460
    .line 461
    iget v13, v14, Ltxr;->f:I

    .line 462
    .line 463
    invoke-static {v13}, La;->aH(I)I

    .line 464
    .line 465
    .line 466
    move-result v13

    .line 467
    if-eqz v13, :cond_16

    .line 468
    .line 469
    move-object/from16 v21, v8

    .line 470
    .line 471
    const/4 v8, 0x1

    .line 472
    if-eq v13, v8, :cond_16

    .line 473
    .line 474
    and-int/lit8 v12, v12, 0x10

    .line 475
    .line 476
    if-eqz v12, :cond_16

    .line 477
    .line 478
    iget-object v8, v14, Ltxr;->g:Ltxm;

    .line 479
    .line 480
    if-nez v8, :cond_14

    .line 481
    .line 482
    sget-object v8, Ltxm;->a:Ltxm;

    .line 483
    .line 484
    :cond_14
    iget-object v8, v8, Ltxm;->b:Ljava/lang/String;

    .line 485
    .line 486
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 487
    .line 488
    .line 489
    move-result v8

    .line 490
    if-nez v8, :cond_16

    .line 491
    .line 492
    iget-object v8, v14, Ltxr;->g:Ltxm;

    .line 493
    .line 494
    if-nez v8, :cond_15

    .line 495
    .line 496
    sget-object v8, Ltxm;->a:Ltxm;

    .line 497
    .line 498
    :cond_15
    iget-object v8, v8, Ltxm;->b:Ljava/lang/String;

    .line 499
    .line 500
    invoke-virtual {v8, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 501
    .line 502
    .line 503
    move-result v8

    .line 504
    if-nez v8, :cond_16

    .line 505
    .line 506
    move-object v13, v15

    .line 507
    move-object/from16 v8, v21

    .line 508
    .line 509
    goto :goto_7

    .line 510
    :cond_16
    iget-object v0, v10, Ltxn;->c:Ljava/lang/String;

    .line 511
    .line 512
    iget-object v1, v14, Ltxr;->c:Ljava/lang/String;

    .line 513
    .line 514
    const/4 v2, 0x4

    .line 515
    new-array v2, v2, [Ljava/lang/Object;

    .line 516
    .line 517
    const/4 v15, 0x0

    .line 518
    aput-object v6, v2, v15

    .line 519
    .line 520
    const/16 v20, 0x1

    .line 521
    .line 522
    aput-object v11, v2, v20

    .line 523
    .line 524
    const/16 v19, 0x2

    .line 525
    .line 526
    aput-object v0, v2, v19

    .line 527
    .line 528
    aput-object v1, v2, v18

    .line 529
    .line 530
    const-string v0, "%s Delta File of Datafile details missing in added group = %s, file id = %s, delta file UrlToDownload = %s."

    .line 531
    .line 532
    invoke-static {v0, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 533
    .line 534
    .line 535
    goto/16 :goto_a

    .line 536
    .line 537
    :cond_17
    move-object/from16 v21, v8

    .line 538
    .line 539
    iget-object v8, v10, Ltxn;->d:Ljava/lang/String;

    .line 540
    .line 541
    const-string v11, "file"

    .line 542
    .line 543
    const-string v12, "asset"

    .line 544
    .line 545
    invoke-static {v11, v12}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 546
    .line 547
    .line 548
    move-result-object v11

    .line 549
    invoke-static {v8, v11}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    .line 550
    .line 551
    .line 552
    move-result v8

    .line 553
    if-eqz v8, :cond_18

    .line 554
    .line 555
    invoke-interface/range {v21 .. v21}, Ltxg;->g()Z

    .line 556
    .line 557
    .line 558
    move-result v8

    .line 559
    if-nez v8, :cond_18

    .line 560
    .line 561
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 562
    .line 563
    iget-object v1, v10, Ltxn;->c:Ljava/lang/String;

    .line 564
    .line 565
    iget-object v2, v10, Ltxn;->d:Ljava/lang/String;

    .line 566
    .line 567
    const/4 v4, 0x4

    .line 568
    new-array v4, v4, [Ljava/lang/Object;

    .line 569
    .line 570
    const/4 v15, 0x0

    .line 571
    aput-object v6, v4, v15

    .line 572
    .line 573
    const/16 v20, 0x1

    .line 574
    .line 575
    aput-object v0, v4, v20

    .line 576
    .line 577
    const/16 v19, 0x2

    .line 578
    .line 579
    aput-object v1, v4, v19

    .line 580
    .line 581
    aput-object v2, v4, v18

    .line 582
    .line 583
    const-string v0, "%s File detected as sideloaded, but sideloading is not enabled. group = %s, file id = %s, file url = %s"

    .line 584
    .line 585
    invoke-static {v0, v4}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 586
    .line 587
    .line 588
    goto/16 :goto_a

    .line 589
    .line 590
    :cond_18
    move-object/from16 v8, v21

    .line 591
    .line 592
    goto/16 :goto_0

    .line 593
    .line 594
    :cond_19
    const/16 v18, 0x3

    .line 595
    .line 596
    :cond_1a
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 597
    .line 598
    iget-object v1, v10, Ltxn;->c:Ljava/lang/String;

    .line 599
    .line 600
    move/from16 v2, v18

    .line 601
    .line 602
    new-array v2, v2, [Ljava/lang/Object;

    .line 603
    .line 604
    const/4 v15, 0x0

    .line 605
    aput-object v6, v2, v15

    .line 606
    .line 607
    const/16 v20, 0x1

    .line 608
    .line 609
    aput-object v0, v2, v20

    .line 610
    .line 611
    const/16 v19, 0x2

    .line 612
    .line 613
    aput-object v1, v2, v19

    .line 614
    .line 615
    const-string v0, "%s File details missing in added group = %s, file id = %s"

    .line 616
    .line 617
    invoke-static {v0, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 618
    .line 619
    .line 620
    goto/16 :goto_a

    .line 621
    .line 622
    :cond_1b
    const/16 p1, 0x10

    .line 623
    .line 624
    const/4 v7, 0x0

    .line 625
    :goto_8
    iget-object v8, v3, Ltxq;->o:Laaxu;

    .line 626
    .line 627
    invoke-interface {v8}, Laaxu;->size()I

    .line 628
    .line 629
    .line 630
    move-result v8

    .line 631
    if-ge v7, v8, :cond_1e

    .line 632
    .line 633
    add-int/lit8 v8, v7, 0x1

    .line 634
    .line 635
    move v9, v8

    .line 636
    :goto_9
    iget-object v10, v3, Ltxq;->o:Laaxu;

    .line 637
    .line 638
    invoke-interface {v10}, Laaxu;->size()I

    .line 639
    .line 640
    .line 641
    move-result v10

    .line 642
    if-ge v9, v10, :cond_1d

    .line 643
    .line 644
    iget-object v10, v3, Ltxq;->o:Laaxu;

    .line 645
    .line 646
    invoke-interface {v10, v7}, Laaxu;->get(I)Ljava/lang/Object;

    .line 647
    .line 648
    .line 649
    move-result-object v10

    .line 650
    check-cast v10, Ltxn;

    .line 651
    .line 652
    iget-object v10, v10, Ltxn;->c:Ljava/lang/String;

    .line 653
    .line 654
    iget-object v11, v3, Ltxq;->o:Laaxu;

    .line 655
    .line 656
    invoke-interface {v11, v9}, Laaxu;->get(I)Ljava/lang/Object;

    .line 657
    .line 658
    .line 659
    move-result-object v11

    .line 660
    check-cast v11, Ltxn;

    .line 661
    .line 662
    iget-object v11, v11, Ltxn;->c:Ljava/lang/String;

    .line 663
    .line 664
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 665
    .line 666
    .line 667
    move-result v10

    .line 668
    if-eqz v10, :cond_1c

    .line 669
    .line 670
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 671
    .line 672
    iget-object v1, v3, Ltxq;->o:Laaxu;

    .line 673
    .line 674
    invoke-interface {v1, v7}, Laaxu;->get(I)Ljava/lang/Object;

    .line 675
    .line 676
    .line 677
    move-result-object v1

    .line 678
    check-cast v1, Ltxn;

    .line 679
    .line 680
    iget-object v1, v1, Ltxn;->c:Ljava/lang/String;

    .line 681
    .line 682
    const/4 v2, 0x3

    .line 683
    new-array v2, v2, [Ljava/lang/Object;

    .line 684
    .line 685
    const/4 v15, 0x0

    .line 686
    aput-object v6, v2, v15

    .line 687
    .line 688
    const/16 v20, 0x1

    .line 689
    .line 690
    aput-object v0, v2, v20

    .line 691
    .line 692
    const/16 v19, 0x2

    .line 693
    .line 694
    aput-object v1, v2, v19

    .line 695
    .line 696
    const-string v0, "%s Repeated file id in added group = %s, file id = %s"

    .line 697
    .line 698
    invoke-static {v0, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 699
    .line 700
    .line 701
    goto :goto_a

    .line 702
    :cond_1c
    add-int/lit8 v9, v9, 0x1

    .line 703
    .line 704
    goto :goto_9

    .line 705
    :cond_1d
    move v7, v8

    .line 706
    goto :goto_8

    .line 707
    :cond_1e
    iget-object v7, v3, Ltxq;->m:Ltxs;

    .line 708
    .line 709
    if-nez v7, :cond_1f

    .line 710
    .line 711
    sget-object v7, Ltxs;->a:Ltxs;

    .line 712
    .line 713
    :cond_1f
    iget v7, v7, Ltxs;->d:I

    .line 714
    .line 715
    invoke-static {v7}, La;->at(I)I

    .line 716
    .line 717
    .line 718
    move-result v7

    .line 719
    if-eqz v7, :cond_21

    .line 720
    .line 721
    const/4 v8, 0x3

    .line 722
    if-ne v7, v8, :cond_21

    .line 723
    .line 724
    iget-object v7, v3, Ltxq;->m:Ltxs;

    .line 725
    .line 726
    if-nez v7, :cond_20

    .line 727
    .line 728
    sget-object v7, Ltxs;->a:Ltxs;

    .line 729
    .line 730
    :cond_20
    iget-wide v7, v7, Ltxs;->e:J

    .line 731
    .line 732
    cmp-long v7, v7, v16

    .line 733
    .line 734
    if-gtz v7, :cond_21

    .line 735
    .line 736
    const-string v0, "%s For DOWNLOAD_FIRST_ON_WIFI_THEN_ON_ANY_NETWORK policy, the download_first_on_wifi_period_secs must be > 0"

    .line 737
    .line 738
    invoke-static {v0, v6}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 739
    .line 740
    .line 741
    goto :goto_a

    .line 742
    :cond_21
    iget-object v7, v4, Lubk;->b:Landroid/content/Context;

    .line 743
    .line 744
    invoke-static {v7}, Lvki;->ap(Landroid/content/Context;)Z

    .line 745
    .line 746
    .line 747
    move-result v7

    .line 748
    if-nez v7, :cond_23

    .line 749
    .line 750
    iget v7, v3, Ltxq;->j:I

    .line 751
    .line 752
    invoke-static {v7}, La;->at(I)I

    .line 753
    .line 754
    .line 755
    move-result v7

    .line 756
    if-eqz v7, :cond_23

    .line 757
    .line 758
    const/4 v8, 0x3

    .line 759
    if-ne v7, v8, :cond_23

    .line 760
    .line 761
    const-string v0, "%s For AllowedReaders ALL_APPS policy, the device should be migrated to new key"

    .line 762
    .line 763
    invoke-static {v0, v6}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 764
    .line 765
    .line 766
    :cond_22
    :goto_a
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 767
    .line 768
    iget v0, v3, Ltxq;->f:I

    .line 769
    .line 770
    iget-wide v0, v3, Ltxq;->s:J

    .line 771
    .line 772
    iget-object v0, v3, Ltxq;->t:Ljava/lang/String;

    .line 773
    .line 774
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 775
    .line 776
    new-instance v1, Lybx;

    .line 777
    .line 778
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 779
    .line 780
    .line 781
    return-object v1

    .line 782
    :cond_23
    iget-object v6, v3, Ltxq;->o:Laaxu;

    .line 783
    .line 784
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 785
    .line 786
    .line 787
    move-result-object v7

    .line 788
    :goto_b
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 789
    .line 790
    .line 791
    move-result v8

    .line 792
    if-eqz v8, :cond_2b

    .line 793
    .line 794
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 795
    .line 796
    .line 797
    move-result-object v8

    .line 798
    check-cast v8, Ltxn;

    .line 799
    .line 800
    iget v8, v8, Ltxn;->f:I

    .line 801
    .line 802
    invoke-static {v8}, La;->aH(I)I

    .line 803
    .line 804
    .line 805
    move-result v14

    .line 806
    if-nez v14, :cond_24

    .line 807
    .line 808
    const/4 v14, 0x1

    .line 809
    :cond_24
    const/4 v13, 0x2

    .line 810
    if-ne v14, v13, :cond_2a

    .line 811
    .line 812
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 813
    .line 814
    .line 815
    move-result v7

    .line 816
    const-string v8, "expectedSize"

    .line 817
    .line 818
    invoke-static {v7, v8}, Lwcs;->aY(ILjava/lang/String;)V

    .line 819
    .line 820
    .line 821
    new-instance v8, Lwys;

    .line 822
    .line 823
    invoke-direct {v8, v7}, Lwym;-><init>(I)V

    .line 824
    .line 825
    .line 826
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 827
    .line 828
    .line 829
    move-result-object v6

    .line 830
    :goto_c
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 831
    .line 832
    .line 833
    move-result v7

    .line 834
    if-eqz v7, :cond_29

    .line 835
    .line 836
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 837
    .line 838
    .line 839
    move-result-object v7

    .line 840
    check-cast v7, Ltxn;

    .line 841
    .line 842
    iget v9, v7, Ltxn;->f:I

    .line 843
    .line 844
    invoke-static {v9}, La;->aH(I)I

    .line 845
    .line 846
    .line 847
    move-result v14

    .line 848
    if-nez v14, :cond_25

    .line 849
    .line 850
    const/4 v14, 0x1

    .line 851
    :cond_25
    add-int/lit8 v14, v14, -0x1

    .line 852
    .line 853
    if-eqz v14, :cond_28

    .line 854
    .line 855
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 856
    .line 857
    .line 858
    move-result-object v9

    .line 859
    iget-object v10, v7, Ltxn;->d:Ljava/lang/String;

    .line 860
    .line 861
    invoke-static {}, Lucs;->b()Ljava/security/MessageDigest;

    .line 862
    .line 863
    .line 864
    move-result-object v11

    .line 865
    if-nez v11, :cond_26

    .line 866
    .line 867
    const-string v10, ""

    .line 868
    .line 869
    goto :goto_d

    .line 870
    :cond_26
    invoke-virtual {v10}, Ljava/lang/String;->getBytes()[B

    .line 871
    .line 872
    .line 873
    move-result-object v10

    .line 874
    array-length v12, v10

    .line 875
    const/4 v15, 0x0

    .line 876
    invoke-virtual {v11, v10, v15, v12}, Ljava/security/MessageDigest;->update([BII)V

    .line 877
    .line 878
    .line 879
    invoke-virtual {v11}, Ljava/security/MessageDigest;->digest()[B

    .line 880
    .line 881
    .line 882
    move-result-object v10

    .line 883
    invoke-static {v10}, Lucs;->a([B)Ljava/lang/String;

    .line 884
    .line 885
    .line 886
    move-result-object v10

    .line 887
    :goto_d
    invoke-static {v7}, Lvki;->Z(Ltxn;)Z

    .line 888
    .line 889
    .line 890
    move-result v7

    .line 891
    if-eqz v7, :cond_27

    .line 892
    .line 893
    invoke-virtual {v9}, Laawz;->O()V

    .line 894
    .line 895
    .line 896
    iget-object v7, v9, Laawz;->b:Laaxe;

    .line 897
    .line 898
    check-cast v7, Ltxn;

    .line 899
    .line 900
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 901
    .line 902
    .line 903
    iget v11, v7, Ltxn;->b:I

    .line 904
    .line 905
    or-int/lit8 v11, v11, 0x40

    .line 906
    .line 907
    iput v11, v7, Ltxn;->b:I

    .line 908
    .line 909
    iput-object v10, v7, Ltxn;->i:Ljava/lang/String;

    .line 910
    .line 911
    goto :goto_e

    .line 912
    :cond_27
    invoke-virtual {v9}, Laawz;->O()V

    .line 913
    .line 914
    .line 915
    iget-object v7, v9, Laawz;->b:Laaxe;

    .line 916
    .line 917
    check-cast v7, Ltxn;

    .line 918
    .line 919
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 920
    .line 921
    .line 922
    iget v11, v7, Ltxn;->b:I

    .line 923
    .line 924
    or-int/lit8 v11, v11, 0x10

    .line 925
    .line 926
    iput v11, v7, Ltxn;->b:I

    .line 927
    .line 928
    iput-object v10, v7, Ltxn;->g:Ljava/lang/String;

    .line 929
    .line 930
    :goto_e
    iget-object v7, v9, Laawz;->b:Laaxe;

    .line 931
    .line 932
    check-cast v7, Ltxn;

    .line 933
    .line 934
    iget-object v10, v7, Ltxn;->c:Ljava/lang/String;

    .line 935
    .line 936
    iget-object v7, v7, Ltxn;->g:Ljava/lang/String;

    .line 937
    .line 938
    sget v7, Lucy;->a:I

    .line 939
    .line 940
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 941
    .line 942
    .line 943
    move-result-object v7

    .line 944
    check-cast v7, Ltxn;

    .line 945
    .line 946
    invoke-virtual {v8, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 947
    .line 948
    .line 949
    goto :goto_f

    .line 950
    :cond_28
    invoke-virtual {v8, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 951
    .line 952
    .line 953
    :goto_f
    goto :goto_c

    .line 954
    :cond_29
    invoke-virtual {v8}, Lwys;->g()Lwyx;

    .line 955
    .line 956
    .line 957
    move-result-object v6

    .line 958
    goto :goto_10

    .line 959
    :cond_2a
    goto/16 :goto_b

    .line 960
    .line 961
    :cond_2b
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 962
    .line 963
    .line 964
    move-result-object v6

    .line 965
    :goto_10
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 966
    .line 967
    .line 968
    move-result-object v3

    .line 969
    invoke-virtual {v3}, Laawz;->O()V

    .line 970
    .line 971
    .line 972
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 973
    .line 974
    check-cast v7, Ltxq;

    .line 975
    .line 976
    sget-object v8, Laayr;->a:Laayr;

    .line 977
    .line 978
    iput-object v8, v7, Ltxq;->o:Laaxu;

    .line 979
    .line 980
    invoke-virtual {v3, v6}, Laawz;->aZ(Ljava/lang/Iterable;)V

    .line 981
    .line 982
    .line 983
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 984
    .line 985
    .line 986
    move-result-object v3

    .line 987
    check-cast v3, Ltxq;

    .line 988
    .line 989
    :try_start_0
    iget-object v6, v4, Lubk;->m:Lubv;

    .line 990
    .line 991
    iget-object v7, v6, Lubv;->i:Ljava/lang/Object;

    .line 992
    .line 993
    invoke-static {v3}, Lvki;->W(Ltxq;)J

    .line 994
    .line 995
    .line 996
    move-result-wide v8

    .line 997
    check-cast v7, Lucg;

    .line 998
    .line 999
    invoke-static {v8, v9, v7}, Lvki;->aj(JLucg;)Z

    .line 1000
    .line 1001
    .line 1002
    move-result v7
    :try_end_0
    .catch Luad; {:try_start_0 .. :try_end_0} :catch_3
    .catch Lucd; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ltzw; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 1003
    iget-object v0, v0, Lubg;->c:Ltxx;

    .line 1004
    .line 1005
    const-string v8, "FileGroupManager"

    .line 1006
    .line 1007
    if-nez v7, :cond_2f

    .line 1008
    .line 1009
    :try_start_1
    iget-object v7, v0, Ltxx;->d:Ljava/lang/String;

    .line 1010
    .line 1011
    invoke-virtual {v6, v7}, Lubv;->B(Ljava/lang/String;)Z

    .line 1012
    .line 1013
    .line 1014
    move-result v7

    .line 1015
    if-eqz v7, :cond_2e

    .line 1016
    .line 1017
    sget-object v7, Lybx;->a:Lycb;

    .line 1018
    .line 1019
    iget-object v8, v6, Lubv;->l:Ljava/lang/Object;

    .line 1020
    .line 1021
    invoke-interface {v8}, Ltxg;->v()V

    .line 1022
    .line 1023
    .line 1024
    iget-object v8, v3, Ltxq;->m:Ltxs;

    .line 1025
    .line 1026
    if-nez v8, :cond_2c

    .line 1027
    .line 1028
    sget-object v8, Ltxs;->a:Ltxs;

    .line 1029
    .line 1030
    :cond_2c
    iget v8, v8, Ltxs;->f:I

    .line 1031
    .line 1032
    invoke-static {v8}, La;->aH(I)I

    .line 1033
    .line 1034
    .line 1035
    move-result v8

    .line 1036
    if-eqz v8, :cond_2d

    .line 1037
    .line 1038
    const/4 v13, 0x2

    .line 1039
    if-ne v8, v13, :cond_2d

    .line 1040
    .line 1041
    iget-object v7, v6, Lubv;->j:Ljava/lang/Object;

    .line 1042
    .line 1043
    invoke-interface {v7, v0}, Luau;->h(Ltxx;)Lycb;

    .line 1044
    .line 1045
    .line 1046
    move-result-object v7

    .line 1047
    new-instance v8, Lqbl;

    .line 1048
    .line 1049
    const/16 v9, 0xa

    .line 1050
    .line 1051
    invoke-direct {v8, v6, v0, v3, v9}, Lqbl;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 1052
    .line 1053
    .line 1054
    invoke-virtual {v6, v7, v8}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v7

    .line 1058
    :cond_2d
    invoke-static {v7}, Luds;->d(Lycb;)Luds;

    .line 1059
    .line 1060
    .line 1061
    move-result-object v7

    .line 1062
    new-instance v8, Lqbl;

    .line 1063
    .line 1064
    const/16 v9, 0xb

    .line 1065
    .line 1066
    invoke-direct {v8, v6, v0, v3, v9}, Lqbl;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 1067
    .line 1068
    .line 1069
    iget-object v10, v6, Lubv;->e:Ljava/lang/Object;

    .line 1070
    .line 1071
    invoke-virtual {v7, v8, v10}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 1072
    .line 1073
    .line 1074
    move-result-object v7

    .line 1075
    new-instance v8, Lqbl;

    .line 1076
    .line 1077
    const/16 v11, 0xc

    .line 1078
    .line 1079
    invoke-direct {v8, v6, v0, v3, v11}, Lqbl;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 1080
    .line 1081
    .line 1082
    invoke-virtual {v7, v8, v10}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 1083
    .line 1084
    .line 1085
    move-result-object v3

    .line 1086
    invoke-static {v3}, Luds;->d(Lycb;)Luds;

    .line 1087
    .line 1088
    .line 1089
    move-result-object v3

    .line 1090
    new-instance v6, Lqbl;

    .line 1091
    .line 1092
    move/from16 v7, p1

    .line 1093
    .line 1094
    invoke-direct {v6, v4, v0, v5, v7}, Lqbl;-><init>(Ljava/lang/Object;Ltxx;Ljava/lang/Object;I)V

    .line 1095
    .line 1096
    .line 1097
    iget-object v0, v4, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 1098
    .line 1099
    invoke-virtual {v3, v6, v0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v3

    .line 1103
    new-instance v4, Lrhm;

    .line 1104
    .line 1105
    invoke-direct {v4, v9}, Lrhm;-><init>(I)V

    .line 1106
    .line 1107
    .line 1108
    invoke-virtual {v3, v4, v0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v1

    .line 1112
    goto :goto_12

    .line 1113
    :cond_2e
    const-string v4, "%s: Trying to add group %s for uninstalled app %s."

    .line 1114
    .line 1115
    iget-object v5, v0, Ltxx;->c:Ljava/lang/String;

    .line 1116
    .line 1117
    iget-object v0, v0, Ltxx;->d:Ljava/lang/String;

    .line 1118
    .line 1119
    const/4 v6, 0x3

    .line 1120
    new-array v6, v6, [Ljava/lang/Object;

    .line 1121
    .line 1122
    const/4 v15, 0x0

    .line 1123
    aput-object v8, v6, v15

    .line 1124
    .line 1125
    const/16 v20, 0x1

    .line 1126
    .line 1127
    aput-object v5, v6, v20

    .line 1128
    .line 1129
    const/16 v19, 0x2

    .line 1130
    .line 1131
    aput-object v0, v6, v19

    .line 1132
    .line 1133
    invoke-static {v4, v6}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 1134
    .line 1135
    .line 1136
    invoke-static {v3}, Lubv;->I(Ltxq;)V

    .line 1137
    .line 1138
    .line 1139
    new-instance v0, Lucd;

    .line 1140
    .line 1141
    invoke-direct {v0}, Lucd;-><init>()V

    .line 1142
    .line 1143
    .line 1144
    throw v0

    .line 1145
    :cond_2f
    const-string v4, "%s: Trying to add expired group %s."

    .line 1146
    .line 1147
    iget-object v0, v0, Ltxx;->c:Ljava/lang/String;

    .line 1148
    .line 1149
    invoke-static {v4, v8, v0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1150
    .line 1151
    .line 1152
    invoke-static {v3}, Lubv;->I(Ltxq;)V

    .line 1153
    .line 1154
    .line 1155
    new-instance v0, Luad;

    .line 1156
    .line 1157
    invoke-direct {v0}, Luad;-><init>()V

    .line 1158
    .line 1159
    .line 1160
    throw v0
    :try_end_1
    .catch Luad; {:try_start_1 .. :try_end_1} :catch_3
    .catch Lucd; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ltzw; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 1161
    :catch_0
    move-exception v0

    .line 1162
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v3

    .line 1166
    invoke-static {v1, v2, v3}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1167
    .line 1168
    .line 1169
    new-instance v1, Lyco;

    .line 1170
    .line 1171
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 1172
    .line 1173
    .line 1174
    goto :goto_12

    .line 1175
    :catch_1
    move-exception v0

    .line 1176
    goto :goto_11

    .line 1177
    :catch_2
    move-exception v0

    .line 1178
    goto :goto_11

    .line 1179
    :catch_3
    move-exception v0

    .line 1180
    :goto_11
    sget v3, Lucy;->a:I

    .line 1181
    .line 1182
    sget-object v3, Lucx;->a:Lxhg;

    .line 1183
    .line 1184
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 1185
    .line 1186
    .line 1187
    move-result-object v4

    .line 1188
    check-cast v4, Lxhd;

    .line 1189
    .line 1190
    const/16 v5, 0xab

    .line 1191
    .line 1192
    const-string v6, "LogUtil.java"

    .line 1193
    .line 1194
    const-string v7, "com/google/android/libraries/mdi/download/internal/logging/LogUtil"

    .line 1195
    .line 1196
    const-string v8, "w"

    .line 1197
    .line 1198
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1199
    .line 1200
    .line 1201
    move-result-object v4

    .line 1202
    check-cast v4, Lxhd;

    .line 1203
    .line 1204
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v5

    .line 1208
    invoke-interface {v4, v1, v2, v5}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1209
    .line 1210
    .line 1211
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 1212
    .line 1213
    .line 1214
    move-result-object v1

    .line 1215
    check-cast v1, Lxhd;

    .line 1216
    .line 1217
    invoke-interface {v1}, Lxhd;->X()Z

    .line 1218
    .line 1219
    .line 1220
    new-instance v1, Lyco;

    .line 1221
    .line 1222
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 1223
    .line 1224
    .line 1225
    :goto_12
    return-object v1
.end method
