.class public final Lumd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lukn;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lumd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lumd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lumd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final e(Ljava/io/PrintWriter;Z)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lumd;->$cid:I

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x3

    .line 9
    const/4 v5, 0x0

    .line 10
    const/16 v6, 0x7c

    .line 11
    .line 12
    const/4 v7, 0x0

    .line 13
    const/4 v8, 0x1

    .line 14
    if-eqz v2, :cond_4

    .line 15
    .line 16
    iget-object v2, v0, Lumd;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Ljava/io/File;

    .line 23
    .line 24
    const-string v9, "## File status report"

    .line 25
    .line 26
    invoke-virtual {v1, v9}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sget-object v9, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 30
    .line 31
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v10

    .line 35
    new-array v11, v8, [Ljava/lang/Object;

    .line 36
    .line 37
    aput-object v10, v11, v7

    .line 38
    .line 39
    const-string v10, "- root dir: %s\n"

    .line 40
    .line 41
    invoke-virtual {v1, v9, v10, v11}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 42
    .line 43
    .line 44
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 45
    .line 46
    .line 47
    move-result v9

    .line 48
    if-eqz v9, :cond_3

    .line 49
    .line 50
    iget-object v0, v0, Lumd;->b:Ljava/lang/Object;

    .line 51
    .line 52
    new-instance v9, Lujk;

    .line 53
    .line 54
    invoke-direct {v9, v7}, Lujk;-><init>(I)V

    .line 55
    .line 56
    .line 57
    invoke-static {v2, v9}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 66
    .line 67
    .line 68
    move-result v9

    .line 69
    if-eqz v9, :cond_c

    .line 70
    .line 71
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v9

    .line 75
    check-cast v9, Ljava/io/File;

    .line 76
    .line 77
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v9}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v10

    .line 84
    invoke-static {v10}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v11

    .line 88
    const-string v12, "### "

    .line 89
    .line 90
    invoke-virtual {v12, v11}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v11

    .line 94
    invoke-virtual {v1, v11}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    invoke-static {}, Luku;->a()Lukt;

    .line 98
    .line 99
    .line 100
    move-result-object v11

    .line 101
    invoke-virtual {v11, v6}, Lukt;->b(C)V

    .line 102
    .line 103
    .line 104
    invoke-static {}, Lulc;->a()Luks;

    .line 105
    .line 106
    .line 107
    move-result-object v12

    .line 108
    const-string v13, "file"

    .line 109
    .line 110
    iput-object v13, v11, Lukt;->a:Ljava/lang/String;

    .line 111
    .line 112
    invoke-virtual {v11}, Lukt;->a()Luku;

    .line 113
    .line 114
    .line 115
    move-result-object v13

    .line 116
    invoke-virtual {v12, v13}, Luks;->b(Luku;)V

    .line 117
    .line 118
    .line 119
    const-string v13, "last modified"

    .line 120
    .line 121
    iput-object v13, v11, Lukt;->a:Ljava/lang/String;

    .line 122
    .line 123
    invoke-virtual {v11}, Lukt;->a()Luku;

    .line 124
    .line 125
    .line 126
    move-result-object v13

    .line 127
    invoke-virtual {v12, v13}, Luks;->b(Luku;)V

    .line 128
    .line 129
    .line 130
    const-string v13, "size"

    .line 131
    .line 132
    iput-object v13, v11, Lukt;->a:Ljava/lang/String;

    .line 133
    .line 134
    invoke-virtual {v11}, Lukt;->a()Luku;

    .line 135
    .line 136
    .line 137
    move-result-object v11

    .line 138
    invoke-virtual {v12, v11}, Luks;->b(Luku;)V

    .line 139
    .line 140
    .line 141
    const-string v11, "-There are no files in this directory-"

    .line 142
    .line 143
    iput-object v11, v12, Luks;->b:Ljava/lang/String;

    .line 144
    .line 145
    invoke-static {v9, v5}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 146
    .line 147
    .line 148
    move-result-object v9

    .line 149
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 150
    .line 151
    .line 152
    move-result-object v9

    .line 153
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 154
    .line 155
    .line 156
    move-result v11

    .line 157
    if-eqz v11, :cond_2

    .line 158
    .line 159
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v11

    .line 163
    check-cast v11, Ljava/io/File;

    .line 164
    .line 165
    move-object v13, v0

    .line 166
    check-cast v13, Lujl;

    .line 167
    .line 168
    invoke-virtual {v13, v11}, Lujl;->a(Ljava/io/File;)J

    .line 169
    .line 170
    .line 171
    move-result-wide v13

    .line 172
    invoke-virtual {v11}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v15

    .line 176
    if-eqz p2, :cond_0

    .line 177
    .line 178
    invoke-static {v10, v15}, Lulc;->h(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v15

    .line 182
    :cond_0
    invoke-virtual {v11}, Ljava/io/File;->lastModified()J

    .line 183
    .line 184
    .line 185
    move-result-wide v16

    .line 186
    invoke-static/range {v16 .. v17}, Lulc;->d(J)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v11

    .line 190
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 191
    .line 192
    .line 193
    move-result-object v13

    .line 194
    if-eqz p2, :cond_1

    .line 195
    .line 196
    invoke-static {v10, v13}, Lulc;->g(Ljava/lang/String;Ljava/lang/Long;)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v13

    .line 200
    :cond_1
    new-array v14, v4, [Ljava/lang/Object;

    .line 201
    .line 202
    aput-object v15, v14, v7

    .line 203
    .line 204
    aput-object v11, v14, v8

    .line 205
    .line 206
    aput-object v13, v14, v3

    .line 207
    .line 208
    invoke-virtual {v12, v14}, Luks;->c([Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    goto :goto_1

    .line 212
    :cond_2
    invoke-virtual {v12}, Luks;->a()Lukx;

    .line 213
    .line 214
    .line 215
    move-result-object v9

    .line 216
    invoke-virtual {v9, v1}, Lukx;->m(Ljava/io/PrintWriter;)V

    .line 217
    .line 218
    .line 219
    goto/16 :goto_0

    .line 220
    .line 221
    :cond_3
    const-string v0, "<root dir does not exist>"

    .line 222
    .line 223
    invoke-virtual {v1, v0}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    return-void

    .line 227
    :cond_4
    const-string v2, "## File metadata table"

    .line 228
    .line 229
    invoke-virtual {v1, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    invoke-static {}, Luku;->a()Lukt;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    invoke-virtual {v2, v6}, Lukt;->b(C)V

    .line 237
    .line 238
    .line 239
    invoke-static {}, Lulc;->a()Luks;

    .line 240
    .line 241
    .line 242
    move-result-object v6

    .line 243
    const-string v9, "name"

    .line 244
    .line 245
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 246
    .line 247
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 248
    .line 249
    .line 250
    move-result-object v9

    .line 251
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 252
    .line 253
    .line 254
    const-string v9, "gcp"

    .line 255
    .line 256
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 257
    .line 258
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 259
    .line 260
    .line 261
    move-result-object v9

    .line 262
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 263
    .line 264
    .line 265
    const-string v9, "state"

    .line 266
    .line 267
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 268
    .line 269
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 270
    .line 271
    .line 272
    move-result-object v9

    .line 273
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 274
    .line 275
    .line 276
    const-string v9, "last"

    .line 277
    .line 278
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 279
    .line 280
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 281
    .line 282
    .line 283
    move-result-object v9

    .line 284
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 285
    .line 286
    .line 287
    const-string v9, "source"

    .line 288
    .line 289
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 290
    .line 291
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 292
    .line 293
    .line 294
    move-result-object v9

    .line 295
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 296
    .line 297
    .line 298
    const-string v9, "superpack"

    .line 299
    .line 300
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 301
    .line 302
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 303
    .line 304
    .line 305
    move-result-object v9

    .line 306
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 307
    .line 308
    .line 309
    const-string v9, "val"

    .line 310
    .line 311
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 312
    .line 313
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 314
    .line 315
    .line 316
    move-result-object v9

    .line 317
    invoke-virtual {v6, v9}, Luks;->b(Luku;)V

    .line 318
    .line 319
    .line 320
    const-string v9, "res"

    .line 321
    .line 322
    iput-object v9, v2, Lukt;->a:Ljava/lang/String;

    .line 323
    .line 324
    invoke-virtual {v2}, Lukt;->a()Luku;

    .line 325
    .line 326
    .line 327
    move-result-object v2

    .line 328
    invoke-virtual {v6, v2}, Luks;->b(Luku;)V

    .line 329
    .line 330
    .line 331
    const-string v2, "-There are no file metadata entries-"

    .line 332
    .line 333
    iput-object v2, v6, Luks;->b:Ljava/lang/String;

    .line 334
    .line 335
    :try_start_0
    iget-object v2, v0, Lumd;->a:Ljava/lang/Object;

    .line 336
    .line 337
    check-cast v2, Lumr;

    .line 338
    .line 339
    invoke-virtual {v2, v5}, Lumr;->d(Ljava/lang/String;)Ljava/util/List;

    .line 340
    .line 341
    .line 342
    move-result-object v2

    .line 343
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 344
    .line 345
    .line 346
    move-result-object v2

    .line 347
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 348
    .line 349
    .line 350
    move-result v5

    .line 351
    if-eqz v5, :cond_b

    .line 352
    .line 353
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    move-result-object v5

    .line 357
    check-cast v5, Lumb;

    .line 358
    .line 359
    invoke-virtual {v5}, Lumb;->e()J

    .line 360
    .line 361
    .line 362
    move-result-wide v9

    .line 363
    invoke-virtual {v5}, Lumb;->f()Lukd;

    .line 364
    .line 365
    .line 366
    move-result-object v11

    .line 367
    invoke-virtual {v11}, Lukd;->b()Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v11

    .line 371
    invoke-virtual {v5}, Lumb;->h()Ljava/lang/String;

    .line 372
    .line 373
    .line 374
    move-result-object v12
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 375
    const-string v13, ""

    .line 376
    .line 377
    if-nez v12, :cond_5

    .line 378
    .line 379
    move-object v12, v13

    .line 380
    :cond_5
    if-eqz p2, :cond_6

    .line 381
    .line 382
    :try_start_1
    invoke-virtual {v5}, Lumb;->f()Lukd;

    .line 383
    .line 384
    .line 385
    move-result-object v14

    .line 386
    invoke-virtual {v14, v8}, Lukd;->e(Z)Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v14

    .line 390
    goto :goto_3

    .line 391
    :cond_6
    invoke-virtual {v5}, Lumb;->f()Lukd;

    .line 392
    .line 393
    .line 394
    move-result-object v14

    .line 395
    invoke-virtual {v14}, Lukd;->toString()Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object v14

    .line 399
    :goto_3
    invoke-virtual {v5}, Lumb;->a()I

    .line 400
    .line 401
    .line 402
    move-result v15

    .line 403
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 404
    .line 405
    .line 406
    move-result-object v15

    .line 407
    move/from16 v16, v3

    .line 408
    .line 409
    iget-object v3, v0, Lumd;->b:Ljava/lang/Object;

    .line 410
    .line 411
    check-cast v3, Ladxy;

    .line 412
    .line 413
    iget-object v3, v3, Ladxy;->a:Ljava/lang/Object;

    .line 414
    .line 415
    check-cast v3, Luin;

    .line 416
    .line 417
    iget-object v3, v3, Luin;->f:Lunb;

    .line 418
    .line 419
    invoke-virtual {v5}, Lumb;->f()Lukd;

    .line 420
    .line 421
    .line 422
    move-result-object v17

    .line 423
    move/from16 v18, v4

    .line 424
    .line 425
    invoke-virtual/range {v17 .. v17}, Lukd;->b()Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    move-result-object v4

    .line 429
    invoke-virtual {v3, v4}, Lunb;->s(Ljava/lang/String;)Z

    .line 430
    .line 431
    .line 432
    move-result v3

    .line 433
    if-eqz v3, :cond_7

    .line 434
    .line 435
    move-object v3, v13

    .line 436
    goto :goto_4

    .line 437
    :cond_7
    invoke-virtual {v5}, Lumb;->b()I

    .line 438
    .line 439
    .line 440
    move-result v3

    .line 441
    invoke-static {v3}, Lulc;->i(I)Ljava/lang/String;

    .line 442
    .line 443
    .line 444
    move-result-object v3

    .line 445
    :goto_4
    invoke-virtual {v5}, Lumb;->d()J

    .line 446
    .line 447
    .line 448
    move-result-wide v19

    .line 449
    invoke-static/range {v19 .. v20}, Lulc;->d(J)Ljava/lang/String;

    .line 450
    .line 451
    .line 452
    move-result-object v4

    .line 453
    if-eqz p2, :cond_8

    .line 454
    .line 455
    invoke-static {v11, v12}, Lulc;->h(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 456
    .line 457
    .line 458
    move-result-object v12

    .line 459
    :cond_8
    invoke-virtual {v5}, Lumb;->c()I

    .line 460
    .line 461
    .line 462
    move-result v17

    .line 463
    if-eqz v17, :cond_9

    .line 464
    .line 465
    invoke-virtual {v5}, Lumb;->c()I

    .line 466
    .line 467
    .line 468
    move-result v5

    .line 469
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 470
    .line 471
    .line 472
    move-result-object v13

    .line 473
    :cond_9
    if-eqz p2, :cond_a

    .line 474
    .line 475
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 476
    .line 477
    .line 478
    move-result-object v5

    .line 479
    invoke-static {v11, v5}, Lulc;->g(Ljava/lang/String;Ljava/lang/Long;)Ljava/lang/String;

    .line 480
    .line 481
    .line 482
    move-result-object v5

    .line 483
    goto :goto_5

    .line 484
    :cond_a
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 485
    .line 486
    .line 487
    move-result-object v5

    .line 488
    :goto_5
    const/16 v9, 0x8

    .line 489
    .line 490
    new-array v9, v9, [Ljava/lang/Object;

    .line 491
    .line 492
    aput-object v14, v9, v7

    .line 493
    .line 494
    aput-object v15, v9, v8

    .line 495
    .line 496
    aput-object v3, v9, v16

    .line 497
    .line 498
    aput-object v4, v9, v18

    .line 499
    .line 500
    const/4 v3, 0x4

    .line 501
    aput-object v12, v9, v3

    .line 502
    .line 503
    const/4 v3, 0x5

    .line 504
    aput-object v11, v9, v3

    .line 505
    .line 506
    const/4 v3, 0x6

    .line 507
    aput-object v13, v9, v3

    .line 508
    .line 509
    const/4 v3, 0x7

    .line 510
    aput-object v5, v9, v3

    .line 511
    .line 512
    invoke-virtual {v6, v9}, Luks;->c([Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 513
    .line 514
    .line 515
    move/from16 v3, v16

    .line 516
    .line 517
    move/from16 v4, v18

    .line 518
    .line 519
    goto/16 :goto_2

    .line 520
    .line 521
    :catch_0
    move-exception v0

    .line 522
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 523
    .line 524
    new-array v3, v8, [Ljava/lang/Object;

    .line 525
    .line 526
    aput-object v0, v3, v7

    .line 527
    .line 528
    const-string v0, "Error reading metadata table: %s\n"

    .line 529
    .line 530
    invoke-virtual {v1, v2, v0, v3}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 531
    .line 532
    .line 533
    :cond_b
    invoke-virtual {v6}, Luks;->a()Lukx;

    .line 534
    .line 535
    .line 536
    move-result-object v0

    .line 537
    invoke-virtual {v0, v1}, Lukx;->m(Ljava/io/PrintWriter;)V

    .line 538
    .line 539
    .line 540
    :cond_c
    return-void
.end method
