.class public final synthetic Luih;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Luin;

.field public final synthetic b:J

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Luhz;

.field public final synthetic e:I


# direct methods
.method public synthetic constructor <init>(Luin;JLjava/lang/String;Luhz;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luih;->a:Luin;

    .line 5
    .line 6
    iput-wide p2, p0, Luih;->b:J

    .line 7
    .line 8
    iput-object p4, p0, Luih;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p5, p0, Luih;->d:Luhz;

    .line 11
    .line 12
    iput p6, p0, Luih;->e:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Luiu;

    .line 6
    .line 7
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 8
    .line 9
    .line 10
    move-result-wide v2

    .line 11
    iget-wide v4, v0, Luih;->b:J

    .line 12
    .line 13
    sub-long/2addr v2, v4

    .line 14
    sget-object v4, Lujt;->a:Lxin;

    .line 15
    .line 16
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    check-cast v4, Lxij;

    .line 21
    .line 22
    const/16 v5, 0x319

    .line 23
    .line 24
    const-string v6, "Superpacks.java"

    .line 25
    .line 26
    const-string v7, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 27
    .line 28
    const-string v8, "sync"

    .line 29
    .line 30
    invoke-interface {v4, v7, v8, v5, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, Lxij;

    .line 35
    .line 36
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v1}, Luiu;->a()Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-virtual {v1}, Luiu;->d()Lwyx;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    invoke-virtual {v1}, Luiu;->f()Z

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    const/4 v9, 0x1

    .line 60
    if-eqz v7, :cond_0

    .line 61
    .line 62
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v7

    .line 66
    if-eqz v7, :cond_0

    .line 67
    .line 68
    if-eqz v6, :cond_0

    .line 69
    .line 70
    const-string v3, "no changes"

    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_0
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v7

    .line 77
    const/16 v10, 0xc

    .line 78
    .line 79
    if-nez v7, :cond_1

    .line 80
    .line 81
    new-instance v7, Lrhm;

    .line 82
    .line 83
    invoke-direct {v7, v10}, Lrhm;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-static {v3, v7}, Lulc;->f(Ljava/util/Collection;Lwqz;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    const-string v7, "{added: "

    .line 91
    .line 92
    invoke-virtual {v7, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v3

    .line 96
    goto :goto_0

    .line 97
    :cond_1
    const-string v3, "{"

    .line 98
    .line 99
    :goto_0
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v7

    .line 103
    if-nez v7, :cond_3

    .line 104
    .line 105
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 106
    .line 107
    .line 108
    move-result v7

    .line 109
    if-le v7, v9, :cond_2

    .line 110
    .line 111
    const-string v7, ", "

    .line 112
    .line 113
    invoke-virtual {v3, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    :cond_2
    new-instance v7, Lrhm;

    .line 118
    .line 119
    invoke-direct {v7, v10}, Lrhm;-><init>(I)V

    .line 120
    .line 121
    .line 122
    invoke-static {v5, v7}, Lulc;->f(Ljava/util/Collection;Lwqz;)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    new-instance v7, Ljava/lang/StringBuilder;

    .line 127
    .line 128
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    const-string v3, "removed: "

    .line 135
    .line 136
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 137
    .line 138
    .line 139
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    :cond_3
    invoke-virtual {v1}, Luiu;->g()[B

    .line 147
    .line 148
    .line 149
    move-result-object v5

    .line 150
    if-eqz v5, :cond_4

    .line 151
    .line 152
    move v5, v9

    .line 153
    goto :goto_1

    .line 154
    :cond_4
    const/4 v5, 0x0

    .line 155
    :goto_1
    new-instance v7, Ljava/lang/StringBuilder;

    .line 156
    .line 157
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    const-string v3, ", metadata: "

    .line 164
    .line 165
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 169
    .line 170
    .line 171
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    if-nez v6, :cond_5

    .line 176
    .line 177
    const-string v5, ", not last batch"

    .line 178
    .line 179
    invoke-virtual {v3, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v3

    .line 183
    :cond_5
    :goto_2
    iget-object v5, v0, Luih;->d:Luhz;

    .line 184
    .line 185
    iget-object v6, v0, Luih;->c:Ljava/lang/String;

    .line 186
    .line 187
    const-string v7, "Sync for %s succeeded in %d ms: %s"

    .line 188
    .line 189
    invoke-interface {v4, v7, v6, v2, v3}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 193
    .line 194
    .line 195
    invoke-virtual {v5}, Luhz;->e()Luld;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    invoke-virtual {v1}, Luiu;->e()Z

    .line 200
    .line 201
    .line 202
    move-result v3

    .line 203
    const/4 v4, 0x3

    .line 204
    if-eqz v3, :cond_c

    .line 205
    .line 206
    invoke-virtual {v1}, Luiu;->c()Lwyx;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    sget-object v5, Lujt;->a:Lxin;

    .line 211
    .line 212
    move-object v5, v3

    .line 213
    check-cast v5, Lxed;

    .line 214
    .line 215
    iget v5, v5, Lxed;->d:I

    .line 216
    .line 217
    const/4 v7, 0x0

    .line 218
    :goto_3
    iget-object v10, v0, Luih;->a:Luin;

    .line 219
    .line 220
    if-ge v7, v5, :cond_6

    .line 221
    .line 222
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v11

    .line 226
    check-cast v11, Lulo;

    .line 227
    .line 228
    iget-object v12, v10, Luin;->f:Lunb;

    .line 229
    .line 230
    invoke-virtual {v11}, Lulo;->o()Lukd;

    .line 231
    .line 232
    .line 233
    move-result-object v11

    .line 234
    sget v13, Luju;->a:I

    .line 235
    .line 236
    iget-object v10, v10, Luin;->d:Luip;

    .line 237
    .line 238
    move-object v13, v2

    .line 239
    check-cast v13, Lujd;

    .line 240
    .line 241
    iget-object v13, v13, Lujd;->a:Ljava/lang/String;

    .line 242
    .line 243
    invoke-virtual {v10, v13}, Luip;->f(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v12, v11}, Lunb;->u(Lukd;)V

    .line 247
    .line 248
    .line 249
    add-int/lit8 v7, v7, 0x1

    .line 250
    .line 251
    goto :goto_3

    .line 252
    :cond_6
    invoke-virtual {v1}, Luiu;->b()Lwyx;

    .line 253
    .line 254
    .line 255
    move-result-object v3

    .line 256
    new-instance v5, Ljava/util/HashSet;

    .line 257
    .line 258
    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    .line 259
    .line 260
    .line 261
    move-object v7, v3

    .line 262
    check-cast v7, Lxed;

    .line 263
    .line 264
    iget v7, v7, Lxed;->d:I

    .line 265
    .line 266
    const/4 v11, 0x0

    .line 267
    :goto_4
    if-ge v11, v7, :cond_7

    .line 268
    .line 269
    invoke-interface {v3, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v12

    .line 273
    check-cast v12, Lulo;

    .line 274
    .line 275
    invoke-static {}, Lung;->g()Lunf;

    .line 276
    .line 277
    .line 278
    move-result-object v13

    .line 279
    invoke-virtual {v12}, Lulo;->b()I

    .line 280
    .line 281
    .line 282
    move-result v14

    .line 283
    invoke-virtual {v13, v14}, Lunf;->b(I)V

    .line 284
    .line 285
    .line 286
    iget-object v14, v10, Luin;->f:Lunb;

    .line 287
    .line 288
    invoke-virtual {v12}, Lulo;->o()Lukd;

    .line 289
    .line 290
    .line 291
    move-result-object v15

    .line 292
    check-cast v15, Luix;

    .line 293
    .line 294
    iget-object v15, v15, Luix;->a:Ljava/lang/String;

    .line 295
    .line 296
    invoke-virtual {v14, v15}, Lunb;->b(Ljava/lang/String;)Lujf;

    .line 297
    .line 298
    .line 299
    move-result-object v14

    .line 300
    iput-object v14, v13, Lunf;->a:Lujf;

    .line 301
    .line 302
    invoke-virtual {v12}, Lulo;->o()Lukd;

    .line 303
    .line 304
    .line 305
    move-result-object v14

    .line 306
    sget v15, Luju;->a:I

    .line 307
    .line 308
    invoke-virtual {v13, v14}, Lunf;->c(Lukd;)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v12}, Lulo;->d()J

    .line 312
    .line 313
    .line 314
    move-result-wide v14

    .line 315
    invoke-virtual {v13, v14, v15}, Lunf;->e(J)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v13, v9}, Lunf;->d(I)V

    .line 319
    .line 320
    .line 321
    invoke-virtual {v13}, Lunf;->a()Lung;

    .line 322
    .line 323
    .line 324
    move-result-object v12

    .line 325
    invoke-interface {v5, v12}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 326
    .line 327
    .line 328
    add-int/lit8 v11, v11, 0x1

    .line 329
    .line 330
    goto :goto_4

    .line 331
    :cond_7
    sget-object v3, Lujt;->a:Lxin;

    .line 332
    .line 333
    iget-object v3, v10, Luin;->f:Lunb;

    .line 334
    .line 335
    new-instance v7, Ljava/util/ArrayList;

    .line 336
    .line 337
    invoke-direct {v7, v5}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {v3, v7}, Lunb;->o(Ljava/util/List;)V

    .line 341
    .line 342
    .line 343
    invoke-virtual {v1}, Luiu;->b()Lwyx;

    .line 344
    .line 345
    .line 346
    move-result-object v3

    .line 347
    new-instance v5, Ljava/util/ArrayList;

    .line 348
    .line 349
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 350
    .line 351
    .line 352
    move-object v7, v3

    .line 353
    check-cast v7, Lxed;

    .line 354
    .line 355
    iget v7, v7, Lxed;->d:I

    .line 356
    .line 357
    const/4 v11, 0x0

    .line 358
    :goto_5
    if-ge v11, v7, :cond_8

    .line 359
    .line 360
    invoke-interface {v3, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v12

    .line 364
    check-cast v12, Lulo;

    .line 365
    .line 366
    invoke-virtual {v12}, Lulo;->o()Lukd;

    .line 367
    .line 368
    .line 369
    move-result-object v13

    .line 370
    invoke-virtual {v12}, Lulo;->e()Luld;

    .line 371
    .line 372
    .line 373
    move-result-object v12

    .line 374
    invoke-virtual {v12}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 375
    .line 376
    .line 377
    invoke-virtual {v12}, Luld;->a()I

    .line 378
    .line 379
    .line 380
    move-result v12

    .line 381
    sget-object v14, Luke;->a:Lwsg;

    .line 382
    .line 383
    new-instance v14, Luiy;

    .line 384
    .line 385
    invoke-direct {v14, v13, v12}, Luiy;-><init>(Lukd;I)V

    .line 386
    .line 387
    .line 388
    invoke-interface {v5, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 389
    .line 390
    .line 391
    add-int/lit8 v11, v11, 0x1

    .line 392
    .line 393
    goto :goto_5

    .line 394
    :cond_8
    iget-object v3, v10, Luin;->b:Lump;

    .line 395
    .line 396
    invoke-virtual {v1}, Luiu;->g()[B

    .line 397
    .line 398
    .line 399
    move-result-object v7

    .line 400
    :try_start_0
    move-object v11, v3

    .line 401
    check-cast v11, Lumu;

    .line 402
    .line 403
    iget-object v11, v11, Lumu;->a:Luly;

    .line 404
    .line 405
    invoke-interface {v11}, Luly;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 406
    .line 407
    .line 408
    move-result-object v12

    .line 409
    new-instance v13, Landroid/content/ContentValues;

    .line 410
    .line 411
    invoke-direct {v13, v4}, Landroid/content/ContentValues;-><init>(I)V

    .line 412
    .line 413
    .line 414
    const-string v14, "superpack_name"

    .line 415
    .line 416
    move-object v15, v2

    .line 417
    check-cast v15, Lujd;

    .line 418
    .line 419
    iget-object v15, v15, Lujd;->a:Ljava/lang/String;

    .line 420
    .line 421
    invoke-virtual {v13, v14, v15}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 422
    .line 423
    .line 424
    const-string v14, "superpack_version"

    .line 425
    .line 426
    move-object v15, v2

    .line 427
    check-cast v15, Lujd;

    .line 428
    .line 429
    iget v15, v15, Lujd;->b:I

    .line 430
    .line 431
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 432
    .line 433
    .line 434
    move-result-object v15

    .line 435
    invoke-virtual {v13, v14, v15}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 436
    .line 437
    .line 438
    const-string v14, "pack_list"

    .line 439
    .line 440
    sget-object v15, Lumf;->a:Lwsg;

    .line 441
    .line 442
    const-string v15, "1#"

    .line 443
    .line 444
    const/16 p1, 0x0

    .line 445
    .line 446
    new-instance v8, Ljava/lang/StringBuilder;

    .line 447
    .line 448
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 449
    .line 450
    .line 451
    invoke-virtual {v8, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 452
    .line 453
    .line 454
    invoke-interface {v5}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 455
    .line 456
    .line 457
    move-result-object v5

    .line 458
    move v15, v9

    .line 459
    :goto_6
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 460
    .line 461
    .line 462
    move-result v16

    .line 463
    if-eqz v16, :cond_a

    .line 464
    .line 465
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    move-result-object v16

    .line 469
    check-cast v16, Luke;

    .line 470
    .line 471
    if-nez v15, :cond_9

    .line 472
    .line 473
    const/16 v15, 0x2c

    .line 474
    .line 475
    invoke-virtual {v8, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 476
    .line 477
    .line 478
    :cond_9
    sget-object v15, Luke;->a:Lwsg;

    .line 479
    .line 480
    invoke-virtual/range {v16 .. v16}, Luke;->b()Lukd;

    .line 481
    .line 482
    .line 483
    move-result-object v15

    .line 484
    invoke-virtual {v15}, Lukd;->toString()Ljava/lang/String;

    .line 485
    .line 486
    .line 487
    move-result-object v15

    .line 488
    move/from16 v17, v9

    .line 489
    .line 490
    invoke-virtual/range {v16 .. v16}, Luke;->a()I

    .line 491
    .line 492
    .line 493
    move-result v9

    .line 494
    new-instance v4, Ljava/lang/StringBuilder;

    .line 495
    .line 496
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 497
    .line 498
    .line 499
    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 500
    .line 501
    .line 502
    const/16 v15, 0x3b

    .line 503
    .line 504
    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 505
    .line 506
    .line 507
    invoke-virtual {v4, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 508
    .line 509
    .line 510
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 511
    .line 512
    .line 513
    move-result-object v4

    .line 514
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 515
    .line 516
    .line 517
    move/from16 v15, p1

    .line 518
    .line 519
    move/from16 v9, v17

    .line 520
    .line 521
    goto :goto_6

    .line 522
    :cond_a
    move/from16 v17, v9

    .line 523
    .line 524
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object v4

    .line 528
    invoke-virtual {v13, v14, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 529
    .line 530
    .line 531
    const-string v4, "sync_metadata"

    .line 532
    .line 533
    invoke-virtual {v13, v4, v7}, Landroid/content/ContentValues;->put(Ljava/lang/String;[B)V

    .line 534
    .line 535
    .line 536
    const-string v4, "selected_packs"

    .line 537
    .line 538
    const/4 v5, 0x0

    .line 539
    invoke-virtual {v12, v4, v5, v13}, Landroid/database/sqlite/SQLiteDatabase;->replaceOrThrow(Ljava/lang/String;Ljava/lang/String;Landroid/content/ContentValues;)J

    .line 540
    .line 541
    .line 542
    move-result-wide v4
    :try_end_0
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 543
    const-wide/16 v7, 0x0

    .line 544
    .line 545
    cmp-long v7, v4, v7

    .line 546
    .line 547
    if-ltz v7, :cond_b

    .line 548
    .line 549
    invoke-virtual {v1}, Luiu;->c()Lwyx;

    .line 550
    .line 551
    .line 552
    move-result-object v2

    .line 553
    invoke-virtual {v1}, Luiu;->b()Lwyx;

    .line 554
    .line 555
    .line 556
    move-result-object v3

    .line 557
    new-instance v4, Luic;

    .line 558
    .line 559
    invoke-direct {v4, v10}, Luic;-><init>(Luin;)V

    .line 560
    .line 561
    .line 562
    new-instance v5, Llpe;

    .line 563
    .line 564
    const/4 v7, 0x4

    .line 565
    invoke-direct {v5, v7}, Llpe;-><init>(I)V

    .line 566
    .line 567
    .line 568
    invoke-static {v2, v3, v4, v5}, Lulc;->m(Ljava/util/Collection;Ljava/util/Collection;Lulb;Ljava/util/Comparator;)V

    .line 569
    .line 570
    .line 571
    goto :goto_7

    .line 572
    :cond_b
    :try_start_1
    new-instance v0, Ljava/io/IOException;

    .line 573
    .line 574
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 575
    .line 576
    .line 577
    move-result-object v1

    .line 578
    new-instance v6, Ljava/lang/StringBuilder;

    .line 579
    .line 580
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 581
    .line 582
    .line 583
    const-string v7, "SqliteSelectedPacks#write, SQL replace returned < 0, superpackName: "

    .line 584
    .line 585
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 586
    .line 587
    .line 588
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 589
    .line 590
    .line 591
    const-string v1, "rowId: "

    .line 592
    .line 593
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 594
    .line 595
    .line 596
    invoke-virtual {v6, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 597
    .line 598
    .line 599
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 600
    .line 601
    .line 602
    move-result-object v1

    .line 603
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 604
    .line 605
    .line 606
    invoke-interface {v11, v0}, Luly;->a(Ljava/io/IOException;)V

    .line 607
    .line 608
    .line 609
    throw v0
    :try_end_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 610
    :catch_0
    move-exception v0

    .line 611
    check-cast v3, Lumu;

    .line 612
    .line 613
    iget-object v1, v3, Lumu;->a:Luly;

    .line 614
    .line 615
    new-instance v3, Ljava/io/IOException;

    .line 616
    .line 617
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 618
    .line 619
    .line 620
    move-result-object v2

    .line 621
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 622
    .line 623
    .line 624
    move-result-object v2

    .line 625
    const-string v4, "SqliteSelectedPacks#write, SQL replace failed, superpackName: "

    .line 626
    .line 627
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 628
    .line 629
    .line 630
    move-result-object v2

    .line 631
    invoke-direct {v3, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 632
    .line 633
    .line 634
    invoke-interface {v1, v3}, Luly;->a(Ljava/io/IOException;)V

    .line 635
    .line 636
    .line 637
    throw v3

    .line 638
    :cond_c
    move/from16 v17, v9

    .line 639
    .line 640
    const/16 p1, 0x0

    .line 641
    .line 642
    :goto_7
    iget v0, v0, Luih;->e:I

    .line 643
    .line 644
    sget-object v2, Lujr;->a:Lujr;

    .line 645
    .line 646
    invoke-virtual {v2, v6}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 647
    .line 648
    .line 649
    move-result-object v2

    .line 650
    const/4 v3, 0x2

    .line 651
    invoke-interface {v2, v3}, Lujm;->f(I)V

    .line 652
    .line 653
    .line 654
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 655
    .line 656
    .line 657
    move-result-object v0

    .line 658
    const/4 v4, 0x3

    .line 659
    new-array v4, v4, [Ljava/lang/Object;

    .line 660
    .line 661
    aput-object v0, v4, p1

    .line 662
    .line 663
    invoke-virtual {v1}, Luiu;->e()Z

    .line 664
    .line 665
    .line 666
    move-result v0

    .line 667
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 668
    .line 669
    .line 670
    move-result-object v0

    .line 671
    aput-object v0, v4, v17

    .line 672
    .line 673
    invoke-virtual {v1}, Luiu;->b()Lwyx;

    .line 674
    .line 675
    .line 676
    move-result-object v0

    .line 677
    check-cast v0, Lxed;

    .line 678
    .line 679
    iget v0, v0, Lxed;->d:I

    .line 680
    .line 681
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 682
    .line 683
    .line 684
    move-result-object v0

    .line 685
    aput-object v0, v4, v3

    .line 686
    .line 687
    const-string v0, "api"

    .line 688
    .line 689
    const-string v3, "sync_succeeded"

    .line 690
    .line 691
    invoke-interface {v2, v0, v3, v4}, Lujm;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 692
    .line 693
    .line 694
    new-instance v0, Lybx;

    .line 695
    .line 696
    invoke-direct {v0, v1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 697
    .line 698
    .line 699
    return-object v0
.end method
