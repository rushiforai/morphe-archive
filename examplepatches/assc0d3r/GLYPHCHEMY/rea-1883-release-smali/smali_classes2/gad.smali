.class public final synthetic Lgad;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lgaf;

.field public final synthetic b:Landroid/util/Printer;


# direct methods
.method public synthetic constructor <init>(Lgaf;Landroid/util/Printer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgad;->a:Lgaf;

    .line 5
    .line 6
    iput-object p2, p0, Lgad;->b:Landroid/util/Printer;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lgad;->b:Landroid/util/Printer;

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    check-cast v2, Ltwi;

    .line 8
    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    const-string v0, "  no data"

    .line 12
    .line 13
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    goto/16 :goto_f

    .line 17
    .line 18
    :cond_0
    iget-object v4, v2, Ltwi;->m:Laavs;

    .line 19
    .line 20
    if-nez v4, :cond_1

    .line 21
    .line 22
    sget-object v4, Laavs;->a:Laavs;

    .line 23
    .line 24
    :cond_1
    const-class v5, Lfzy;

    .line 25
    .line 26
    iget-object v6, v4, Laavs;->b:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v5}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    const/4 v6, 0x2

    .line 37
    const/4 v7, 0x3

    .line 38
    const/4 v8, 0x1

    .line 39
    const/4 v9, 0x0

    .line 40
    if-nez v5, :cond_2

    .line 41
    .line 42
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 43
    .line 44
    iget-object v5, v2, Ltwi;->c:Ljava/lang/String;

    .line 45
    .line 46
    iget v2, v2, Ltwi;->f:I

    .line 47
    .line 48
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    new-array v7, v7, [Ljava/lang/Object;

    .line 53
    .line 54
    aput-object v2, v7, v8

    .line 55
    .line 56
    iget-object v2, v4, Laavs;->b:Ljava/lang/String;

    .line 57
    .line 58
    aput-object v5, v7, v9

    .line 59
    .line 60
    aput-object v2, v7, v6

    .line 61
    .line 62
    const-string v2, "  filegroup: %s (version=%d), custom metadata type=%s"

    .line 63
    .line 64
    invoke-static {v0, v2, v7}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    goto/16 :goto_f

    .line 72
    .line 73
    :cond_2
    :try_start_0
    iget-object v4, v4, Laavs;->c:Laawg;

    .line 74
    .line 75
    invoke-static {}, Laawt;->a()Laawt;

    .line 76
    .line 77
    .line 78
    move-result-object v5

    .line 79
    sget-object v10, Lfzy;->a:Lfzy;

    .line 80
    .line 81
    invoke-static {v10, v4, v5}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    check-cast v4, Lfzy;

    .line 86
    .line 87
    iget-object v4, v4, Lfzy;->b:Laaxu;

    .line 88
    .line 89
    sget-object v5, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 90
    .line 91
    const-string v10, "  filegroup: %s (version=%d), packs on disk (%d):"

    .line 92
    .line 93
    iget-object v11, v2, Ltwi;->c:Ljava/lang/String;

    .line 94
    .line 95
    iget v12, v2, Ltwi;->f:I

    .line 96
    .line 97
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 98
    .line 99
    .line 100
    move-result-object v12

    .line 101
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 102
    .line 103
    .line 104
    move-result v13

    .line 105
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 106
    .line 107
    .line 108
    move-result-object v13

    .line 109
    new-array v14, v7, [Ljava/lang/Object;

    .line 110
    .line 111
    aput-object v11, v14, v9

    .line 112
    .line 113
    aput-object v12, v14, v8

    .line 114
    .line 115
    aput-object v13, v14, v6

    .line 116
    .line 117
    invoke-static {v5, v10, v14}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v5

    .line 121
    invoke-interface {v1, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    iget-object v5, v2, Ltwi;->h:Laaxu;

    .line 125
    .line 126
    invoke-interface {v5}, Laaxu;->size()I

    .line 127
    .line 128
    .line 129
    move-result v5
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_3

    .line 130
    iget-object v0, v0, Lgad;->a:Lgaf;

    .line 131
    .line 132
    if-lez v5, :cond_3

    .line 133
    .line 134
    :try_start_1
    iget-object v5, v0, Lgaf;->d:Lqbo;

    .line 135
    .line 136
    iget-object v2, v2, Ltwi;->h:Laaxu;

    .line 137
    .line 138
    invoke-interface {v2, v9}, Laaxu;->get(I)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    check-cast v2, Ltwh;

    .line 143
    .line 144
    invoke-virtual {v5, v2}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 145
    .line 146
    .line 147
    move-result-object v2

    .line 148
    goto :goto_0

    .line 149
    :cond_3
    const/4 v2, 0x0

    .line 150
    :goto_0
    if-eqz v2, :cond_4

    .line 151
    .line 152
    invoke-virtual {v0, v2}, Lgaf;->n(Ljava/io/File;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v0
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 156
    goto :goto_1

    .line 157
    :cond_4
    const/4 v0, 0x0

    .line 158
    :goto_1
    :try_start_2
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 163
    .line 164
    .line 165
    move-result v4

    .line 166
    if-eqz v4, :cond_1a

    .line 167
    .line 168
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v4

    .line 172
    check-cast v4, Lfzx;

    .line 173
    .line 174
    invoke-static {v4}, Lgqi;->ad(Lfzx;)Lulo;

    .line 175
    .line 176
    .line 177
    move-result-object v4
    :try_end_2
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_3

    .line 178
    if-eqz v0, :cond_5

    .line 179
    .line 180
    :try_start_3
    new-instance v5, Ljava/io/File;

    .line 181
    .line 182
    move-object v10, v4

    .line 183
    check-cast v10, Lulf;

    .line 184
    .line 185
    iget-object v10, v10, Lulf;->c:Ljava/lang/String;

    .line 186
    .line 187
    new-instance v11, Ljava/lang/StringBuilder;

    .line 188
    .line 189
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 190
    .line 191
    .line 192
    invoke-virtual {v11, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v10

    .line 202
    invoke-direct {v5, v10}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    goto :goto_3

    .line 206
    :cond_5
    const/4 v5, 0x0

    .line 207
    :goto_3
    if-eqz v5, :cond_6

    .line 208
    .line 209
    invoke-virtual {v5}, Ljava/io/File;->exists()Z

    .line 210
    .line 211
    .line 212
    move-result v10

    .line 213
    if-eqz v10, :cond_6

    .line 214
    .line 215
    move v10, v8

    .line 216
    goto :goto_4

    .line 217
    :cond_6
    move v10, v9

    .line 218
    :goto_4
    if-eqz v5, :cond_7

    .line 219
    .line 220
    invoke-virtual {v5}, Ljava/io/File;->isDirectory()Z

    .line 221
    .line 222
    .line 223
    move-result v11

    .line 224
    if-eqz v11, :cond_7

    .line 225
    .line 226
    move v11, v8

    .line 227
    goto :goto_5

    .line 228
    :cond_7
    move v11, v9

    .line 229
    :goto_5
    if-eqz v5, :cond_8

    .line 230
    .line 231
    if-eqz v11, :cond_8

    .line 232
    .line 233
    invoke-virtual {v5}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 234
    .line 235
    .line 236
    move-result-object v12

    .line 237
    goto :goto_6

    .line 238
    :cond_8
    const/4 v12, 0x0

    .line 239
    :goto_6
    if-eqz v11, :cond_9

    .line 240
    .line 241
    if-eqz v12, :cond_a

    .line 242
    .line 243
    array-length v13, v12

    .line 244
    goto :goto_7

    .line 245
    :cond_9
    if-eqz v10, :cond_a

    .line 246
    .line 247
    move v13, v8

    .line 248
    goto :goto_7

    .line 249
    :cond_a
    move v13, v9

    .line 250
    :goto_7
    if-nez v10, :cond_b

    .line 251
    .line 252
    const-string v14, "missing"
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0

    .line 253
    .line 254
    const/16 p1, 0x0

    .line 255
    .line 256
    goto :goto_8

    .line 257
    :catch_0
    move-exception v0

    .line 258
    move-object v8, v0

    .line 259
    const/16 p1, 0x0

    .line 260
    .line 261
    goto/16 :goto_11

    .line 262
    .line 263
    :cond_b
    if-eqz v11, :cond_c

    .line 264
    .line 265
    :try_start_4
    sget-object v14, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 266
    .line 267
    const-string v15, "dir, files=%d"

    .line 268
    .line 269
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 270
    .line 271
    .line 272
    move-result-object v16
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_3

    .line 273
    const/16 p1, 0x0

    .line 274
    .line 275
    :try_start_5
    new-array v3, v8, [Ljava/lang/Object;

    .line 276
    .line 277
    aput-object v16, v3, v9

    .line 278
    .line 279
    invoke-static {v14, v15, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 280
    .line 281
    .line 282
    move-result-object v14

    .line 283
    goto :goto_8

    .line 284
    :cond_c
    const/16 p1, 0x0

    .line 285
    .line 286
    const-string v14, "file"
    :try_end_5
    .catch Laaya; {:try_start_5 .. :try_end_5} :catch_2

    .line 287
    .line 288
    :goto_8
    const-string v3, ""

    .line 289
    .line 290
    if-eqz v5, :cond_e

    .line 291
    .line 292
    if-eqz v11, :cond_d

    .line 293
    .line 294
    if-eqz v12, :cond_d

    .line 295
    .line 296
    :try_start_6
    array-length v15, v12

    .line 297
    if-lez v15, :cond_d

    .line 298
    .line 299
    aget-object v12, v12, v9

    .line 300
    .line 301
    invoke-virtual {v12}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 302
    .line 303
    .line 304
    move-result-object v12

    .line 305
    invoke-virtual {v12}, Ljava/io/File;->getParent()Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v12

    .line 309
    if-nez v12, :cond_f

    .line 310
    .line 311
    invoke-virtual {v5}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v12

    .line 315
    goto :goto_9

    .line 316
    :cond_d
    invoke-virtual {v5}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v12
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Laaya; {:try_start_6 .. :try_end_6} :catch_2

    .line 320
    goto :goto_9

    .line 321
    :catch_1
    :try_start_7
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v12

    .line 325
    goto :goto_9

    .line 326
    :cond_e
    move-object v12, v3

    .line 327
    :cond_f
    :goto_9
    const-string v15, "/superpacks/"

    .line 328
    .line 329
    invoke-virtual {v12, v15}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 330
    .line 331
    .line 332
    move-result v15

    .line 333
    if-ltz v15, :cond_10

    .line 334
    .line 335
    const-string v16, "MIGRATED"

    .line 336
    .line 337
    add-int/lit8 v15, v15, 0x1

    .line 338
    .line 339
    invoke-virtual {v12, v15}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object v12

    .line 343
    goto :goto_a

    .line 344
    :cond_10
    const-string v15, "/datadownload/"

    .line 345
    .line 346
    invoke-virtual {v12, v15}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 347
    .line 348
    .line 349
    move-result v15

    .line 350
    if-eqz v15, :cond_11

    .line 351
    .line 352
    const-string v16, "NATIVE_MDD"

    .line 353
    .line 354
    new-instance v15, Ljava/io/File;

    .line 355
    .line 356
    invoke-direct {v15, v12}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v15}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object v12

    .line 363
    goto :goto_a

    .line 364
    :cond_11
    const-string v16, "OTHER"

    .line 365
    .line 366
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 367
    .line 368
    .line 369
    move-result v15

    .line 370
    if-eqz v15, :cond_12

    .line 371
    .line 372
    move-object v12, v3

    .line 373
    goto :goto_a

    .line 374
    :cond_12
    new-instance v15, Ljava/io/File;

    .line 375
    .line 376
    invoke-direct {v15, v12}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {v15}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v12

    .line 383
    :goto_a
    move-object/from16 v15, v16

    .line 384
    .line 385
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 386
    .line 387
    .line 388
    move-result v16

    .line 389
    if-nez v16, :cond_13

    .line 390
    .line 391
    move/from16 v16, v6

    .line 392
    .line 393
    new-instance v6, Ljava/lang/StringBuilder;

    .line 394
    .line 395
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 396
    .line 397
    .line 398
    invoke-virtual {v6, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 399
    .line 400
    .line 401
    const-string v15, " -> "

    .line 402
    .line 403
    invoke-virtual {v6, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 404
    .line 405
    .line 406
    invoke-virtual {v6, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 407
    .line 408
    .line 409
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 410
    .line 411
    .line 412
    move-result-object v15

    .line 413
    goto :goto_b

    .line 414
    :cond_13
    move/from16 v16, v6

    .line 415
    .line 416
    :goto_b
    const-wide/16 v17, 0x0

    .line 417
    .line 418
    if-eqz v5, :cond_14

    .line 419
    .line 420
    invoke-static {v5}, Lgaf;->a(Ljava/io/File;)J

    .line 421
    .line 422
    .line 423
    move-result-wide v5

    .line 424
    goto :goto_c

    .line 425
    :cond_14
    move-wide/from16 v5, v17

    .line 426
    .line 427
    :goto_c
    move-object v12, v4

    .line 428
    check-cast v12, Lulf;

    .line 429
    .line 430
    move/from16 v19, v7

    .line 431
    .line 432
    move/from16 v20, v8

    .line 433
    .line 434
    iget-wide v7, v12, Lulf;->d:J

    .line 435
    .line 436
    if-eqz v10, :cond_17

    .line 437
    .line 438
    if-eqz v11, :cond_15

    .line 439
    .line 440
    if-lez v13, :cond_17

    .line 441
    .line 442
    :cond_15
    cmp-long v10, v7, v17

    .line 443
    .line 444
    if-lez v10, :cond_16

    .line 445
    .line 446
    cmp-long v10, v5, v7

    .line 447
    .line 448
    if-ltz v10, :cond_17

    .line 449
    .line 450
    :cond_16
    move/from16 v10, v20

    .line 451
    .line 452
    goto :goto_d

    .line 453
    :cond_17
    move v10, v9

    .line 454
    :goto_d
    invoke-virtual {v4}, Lulo;->n()Lukc;

    .line 455
    .line 456
    .line 457
    move-result-object v11

    .line 458
    iget-object v11, v11, Lukc;->b:Lwze;

    .line 459
    .line 460
    invoke-virtual {v11}, Lwze;->isEmpty()Z

    .line 461
    .line 462
    .line 463
    move-result v11

    .line 464
    if-nez v11, :cond_18

    .line 465
    .line 466
    invoke-virtual {v4}, Lulo;->n()Lukc;

    .line 467
    .line 468
    .line 469
    move-result-object v3

    .line 470
    iget-object v3, v3, Lukc;->b:Lwze;

    .line 471
    .line 472
    const-string v11, " extras="

    .line 473
    .line 474
    invoke-static {v3, v11}, Ldkc;->f(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object v3

    .line 478
    :cond_18
    sget-object v11, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 479
    .line 480
    const-string v12, "    - %s: %s (%s, %d/%dB, %s)%s"

    .line 481
    .line 482
    check-cast v4, Lulf;

    .line 483
    .line 484
    iget-object v4, v4, Lulf;->c:Ljava/lang/String;

    .line 485
    .line 486
    if-eqz v10, :cond_19

    .line 487
    .line 488
    const-string v10, "VALID"

    .line 489
    .line 490
    goto :goto_e

    .line 491
    :cond_19
    const-string v10, "INVALID"

    .line 492
    .line 493
    :goto_e
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 494
    .line 495
    .line 496
    move-result-object v5

    .line 497
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 498
    .line 499
    .line 500
    move-result-object v6

    .line 501
    const/4 v7, 0x7

    .line 502
    new-array v7, v7, [Ljava/lang/Object;

    .line 503
    .line 504
    aput-object v4, v7, v9

    .line 505
    .line 506
    aput-object v10, v7, v20

    .line 507
    .line 508
    aput-object v14, v7, v16

    .line 509
    .line 510
    aput-object v5, v7, v19

    .line 511
    .line 512
    const/4 v4, 0x4

    .line 513
    aput-object v6, v7, v4

    .line 514
    .line 515
    const/4 v4, 0x5

    .line 516
    aput-object v15, v7, v4

    .line 517
    .line 518
    const/4 v4, 0x6

    .line 519
    aput-object v3, v7, v4

    .line 520
    .line 521
    invoke-static {v11, v12, v7}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 522
    .line 523
    .line 524
    move-result-object v3

    .line 525
    invoke-interface {v1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_7
    .catch Laaya; {:try_start_7 .. :try_end_7} :catch_2

    .line 526
    .line 527
    .line 528
    move/from16 v6, v16

    .line 529
    .line 530
    move/from16 v7, v19

    .line 531
    .line 532
    move/from16 v8, v20

    .line 533
    .line 534
    goto/16 :goto_2

    .line 535
    .line 536
    :catch_2
    move-exception v0

    .line 537
    goto :goto_10

    .line 538
    :cond_1a
    :goto_f
    const/16 p1, 0x0

    .line 539
    .line 540
    goto :goto_12

    .line 541
    :catch_3
    move-exception v0

    .line 542
    const/16 p1, 0x0

    .line 543
    .line 544
    :goto_10
    move-object v8, v0

    .line 545
    :goto_11
    sget-object v0, Lgaf;->a:Lxhg;

    .line 546
    .line 547
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 548
    .line 549
    .line 550
    move-result-object v2

    .line 551
    const/16 v6, 0x3d6

    .line 552
    .line 553
    const-string v7, "MddSuperpacks.java"

    .line 554
    .line 555
    const-string v3, "Error parsing metadata in dump"

    .line 556
    .line 557
    const-string v4, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 558
    .line 559
    const-string v5, "dumpPacksOnDisk"

    .line 560
    .line 561
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 562
    .line 563
    .line 564
    const-string v0, "  custom metadata: <parse error>"

    .line 565
    .line 566
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 567
    .line 568
    .line 569
    :goto_12
    return-object p1
.end method
