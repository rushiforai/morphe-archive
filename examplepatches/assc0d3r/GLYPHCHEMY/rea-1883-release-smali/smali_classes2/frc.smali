.class public final synthetic Lfrc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lfrd;


# direct methods
.method public synthetic constructor <init>(Lfrd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfrc;->a:Lfrd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 23

    .line 1
    sget-object v0, Lftu;->d:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    move-object/from16 v1, p0

    .line 14
    .line 15
    iget-object v1, v1, Lfrc;->a:Lfrd;

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object v0, v1, Lfrd;->b:Landroid/content/Context;

    .line 21
    .line 22
    new-instance v3, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-static {v0, v2}, Lfsg;->k(Landroid/content/Context;Z)Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-direct {v3, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v3}, Lfrd;->c(Ljava/util/List;)V

    .line 32
    .line 33
    .line 34
    return-object v3

    .line 35
    :cond_0
    iget-object v0, v1, Lfrd;->b:Landroid/content/Context;

    .line 36
    .line 37
    const-wide/16 v3, -0x1

    .line 38
    .line 39
    const/4 v5, 0x2

    .line 40
    invoke-static {v0, v5, v3, v4}, Lfsg;->d(Landroid/content/Context;IJ)Landroid/net/Uri;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 45
    .line 46
    new-array v6, v5, [Ljava/lang/Object;

    .line 47
    .line 48
    const/4 v7, 0x0

    .line 49
    const-string v8, "item_type"

    .line 50
    .line 51
    aput-object v8, v6, v7

    .line 52
    .line 53
    aput-object v8, v6, v2

    .line 54
    .line 55
    const-string v8, "((%s | ?) - (%s & ?)) & ? = 0"

    .line 56
    .line 57
    invoke-static {v4, v8, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 62
    .line 63
    new-array v8, v5, [Ljava/lang/Object;

    .line 64
    .line 65
    aput-object v4, v8, v7

    .line 66
    .line 67
    const-string v9, "timestamp"

    .line 68
    .line 69
    aput-object v9, v8, v2

    .line 70
    .line 71
    const-string v10, "%s and %s >= ?"

    .line 72
    .line 73
    invoke-static {v6, v10, v8}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    sget-object v8, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 78
    .line 79
    new-array v5, v5, [Ljava/lang/Object;

    .line 80
    .line 81
    aput-object v4, v5, v7

    .line 82
    .line 83
    aput-object v9, v5, v2

    .line 84
    .line 85
    const-string v10, "%s and %s = ?"

    .line 86
    .line 87
    invoke-static {v8, v10, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 92
    .line 93
    .line 94
    move-result-object v8

    .line 95
    invoke-virtual {v8}, Lj$/time/Instant;->toEpochMilli()J

    .line 96
    .line 97
    .line 98
    move-result-wide v10

    .line 99
    invoke-static {v0}, Lfsg;->a(Landroid/content/Context;)J

    .line 100
    .line 101
    .line 102
    move-result-wide v12

    .line 103
    sub-long/2addr v10, v12

    .line 104
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 105
    .line 106
    .line 107
    move-result-object v8

    .line 108
    const v12, 0x7f140914

    .line 109
    .line 110
    .line 111
    const-wide/16 v13, 0x0

    .line 112
    .line 113
    move/from16 p0, v7

    .line 114
    .line 115
    invoke-virtual {v8, v12, v13, v14}, Lcgm;->m(IJ)J

    .line 116
    .line 117
    .line 118
    move-result-wide v7

    .line 119
    invoke-static {v10, v11, v7, v8}, Ljava/lang/Math;->max(JJ)J

    .line 120
    .line 121
    .line 122
    move-result-wide v7

    .line 123
    invoke-static {v0}, Lfsl;->a(Landroid/content/Context;)J

    .line 124
    .line 125
    .line 126
    move-result-wide v10

    .line 127
    invoke-static {v7, v8}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v15

    .line 131
    move-wide/from16 v16, v13

    .line 132
    .line 133
    const-string v13, "0"

    .line 134
    .line 135
    const-string v14, "3"

    .line 136
    .line 137
    filled-new-array {v13, v13, v14, v15}, [Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v15

    .line 141
    invoke-static {v10, v11}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v12

    .line 145
    filled-new-array {v13, v13, v14, v12}, [Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v12

    .line 149
    const-string v13, "1"

    .line 150
    .line 151
    filled-new-array {v13, v13, v13}, [Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v13

    .line 155
    const-string v2, "2"

    .line 156
    .line 157
    filled-new-array {v2, v2, v14}, [Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    sget-object v14, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 162
    .line 163
    move-wide/from16 v19, v7

    .line 164
    .line 165
    const/16 v7, 0x64

    .line 166
    .line 167
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 168
    .line 169
    .line 170
    move-result-object v8

    .line 171
    move-object/from16 v18, v8

    .line 172
    .line 173
    const/4 v7, 0x1

    .line 174
    new-array v8, v7, [Ljava/lang/Object;

    .line 175
    .line 176
    aput-object v18, v8, p0

    .line 177
    .line 178
    move-wide/from16 v21, v10

    .line 179
    .line 180
    new-array v10, v7, [Ljava/lang/Object;

    .line 181
    .line 182
    aput-object v18, v10, p0

    .line 183
    .line 184
    const-string v11, "timestamp DESC limit %d"

    .line 185
    .line 186
    invoke-static {v14, v11, v8}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v8

    .line 190
    sget-object v14, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 191
    .line 192
    invoke-static {v14, v11, v10}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v10

    .line 196
    invoke-virtual {v1, v3, v6, v15, v8}, Lfrd;->a(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 197
    .line 198
    .line 199
    move-result-object v6

    .line 200
    cmp-long v8, v21, v16

    .line 201
    .line 202
    const-string v11, "timestamp DESC"

    .line 203
    .line 204
    const/4 v14, 0x0

    .line 205
    if-lez v8, :cond_1

    .line 206
    .line 207
    cmp-long v8, v21, v19

    .line 208
    .line 209
    if-gez v8, :cond_1

    .line 210
    .line 211
    :try_start_0
    invoke-virtual {v1, v3, v5, v12, v11}, Lfrd;->a(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 212
    .line 213
    .line 214
    move-result-object v14
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 215
    :cond_1
    :try_start_1
    invoke-virtual {v1, v3, v4, v13, v10}, Lfrd;->a(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 216
    .line 217
    .line 218
    move-result-object v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 219
    :try_start_2
    invoke-virtual {v1, v3, v4, v2, v11}, Lfrd;->a(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 220
    .line 221
    .line 222
    move-result-object v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 223
    if-nez v6, :cond_2

    .line 224
    .line 225
    move/from16 v3, p0

    .line 226
    .line 227
    goto :goto_0

    .line 228
    :cond_2
    :try_start_3
    invoke-interface {v6}, Landroid/database/Cursor;->getCount()I

    .line 229
    .line 230
    .line 231
    move-result v3

    .line 232
    :goto_0
    if-nez v14, :cond_3

    .line 233
    .line 234
    move/from16 v4, p0

    .line 235
    .line 236
    goto :goto_1

    .line 237
    :cond_3
    invoke-interface {v14}, Landroid/database/Cursor;->getCount()I

    .line 238
    .line 239
    .line 240
    move-result v4

    .line 241
    :goto_1
    if-nez v5, :cond_4

    .line 242
    .line 243
    move/from16 v8, p0

    .line 244
    .line 245
    goto :goto_2

    .line 246
    :cond_4
    invoke-interface {v5}, Landroid/database/Cursor;->getCount()I

    .line 247
    .line 248
    .line 249
    move-result v8

    .line 250
    :goto_2
    if-nez v2, :cond_5

    .line 251
    .line 252
    move/from16 v10, p0

    .line 253
    .line 254
    goto :goto_3

    .line 255
    :cond_5
    invoke-interface {v2}, Landroid/database/Cursor;->getCount()I

    .line 256
    .line 257
    .line 258
    move-result v10

    .line 259
    :goto_3
    const/16 v11, 0x64

    .line 260
    .line 261
    if-lt v8, v11, :cond_7

    .line 262
    .line 263
    if-gtz v3, :cond_6

    .line 264
    .line 265
    move/from16 v7, p0

    .line 266
    .line 267
    :cond_6
    rsub-int/lit8 v8, v7, 0x64

    .line 268
    .line 269
    :cond_7
    rsub-int/lit8 v7, v8, 0x64

    .line 270
    .line 271
    invoke-static {v3, v7}, Ljava/lang/Math;->min(II)I

    .line 272
    .line 273
    .line 274
    move-result v3

    .line 275
    new-instance v7, Ljava/util/ArrayList;

    .line 276
    .line 277
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 278
    .line 279
    .line 280
    sget-object v11, Lfqz;->a:Lfqz;

    .line 281
    .line 282
    invoke-interface {v7, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    new-instance v11, Ljava/util/ArrayList;

    .line 286
    .line 287
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 288
    .line 289
    .line 290
    if-eqz v6, :cond_9

    .line 291
    .line 292
    invoke-interface {v6}, Landroid/database/Cursor;->isClosed()Z

    .line 293
    .line 294
    .line 295
    move-result v12

    .line 296
    if-nez v12, :cond_9

    .line 297
    .line 298
    if-eqz v3, :cond_9

    .line 299
    .line 300
    invoke-interface {v6}, Landroid/database/Cursor;->moveToFirst()Z

    .line 301
    .line 302
    .line 303
    new-instance v12, Ljava/util/HashSet;

    .line 304
    .line 305
    invoke-direct {v12}, Ljava/util/HashSet;-><init>()V

    .line 306
    .line 307
    .line 308
    move/from16 v13, p0

    .line 309
    .line 310
    :goto_4
    invoke-interface {v6}, Landroid/database/Cursor;->isAfterLast()Z

    .line 311
    .line 312
    .line 313
    move-result v15

    .line 314
    if-nez v15, :cond_9

    .line 315
    .line 316
    if-ge v13, v3, :cond_9

    .line 317
    .line 318
    invoke-static {v0, v6}, Lfsg;->e(Landroid/content/Context;Landroid/database/Cursor;)Lfqz;

    .line 319
    .line 320
    .line 321
    move-result-object v15

    .line 322
    if-eqz v15, :cond_8

    .line 323
    .line 324
    move-object/from16 v16, v0

    .line 325
    .line 326
    iget-object v0, v15, Lfqz;->e:Lj$/time/Instant;

    .line 327
    .line 328
    invoke-interface {v12, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    invoke-interface {v12}, Ljava/util/Set;->size()I

    .line 332
    .line 333
    .line 334
    move-result v0

    .line 335
    move/from16 p0, v3

    .line 336
    .line 337
    const/4 v3, 0x5

    .line 338
    if-gt v0, v3, :cond_a

    .line 339
    .line 340
    invoke-interface {v11, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 341
    .line 342
    .line 343
    goto :goto_5

    .line 344
    :cond_8
    move-object/from16 v16, v0

    .line 345
    .line 346
    move/from16 p0, v3

    .line 347
    .line 348
    :goto_5
    add-int/lit8 v13, v13, 0x1

    .line 349
    .line 350
    invoke-interface {v6}, Landroid/database/Cursor;->moveToNext()Z

    .line 351
    .line 352
    .line 353
    move/from16 v3, p0

    .line 354
    .line 355
    move-object/from16 v0, v16

    .line 356
    .line 357
    goto :goto_4

    .line 358
    :cond_9
    move-object/from16 v16, v0

    .line 359
    .line 360
    :cond_a
    invoke-interface {v7, v11}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 361
    .line 362
    .line 363
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 364
    .line 365
    .line 366
    move-result v0

    .line 367
    add-int/lit8 v3, v0, -0x1

    .line 368
    .line 369
    if-eqz v3, :cond_b

    .line 370
    .line 371
    if-eqz v6, :cond_b

    .line 372
    .line 373
    invoke-interface {v6}, Landroid/database/Cursor;->isClosed()Z

    .line 374
    .line 375
    .line 376
    move-result v3

    .line 377
    if-nez v3, :cond_b

    .line 378
    .line 379
    add-int/lit8 v0, v0, -0x2

    .line 380
    .line 381
    invoke-interface {v6, v0}, Landroid/database/Cursor;->moveToPosition(I)Z

    .line 382
    .line 383
    .line 384
    invoke-interface {v6, v9}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 385
    .line 386
    .line 387
    move-result v0

    .line 388
    invoke-interface {v6, v0}, Landroid/database/Cursor;->getLong(I)J

    .line 389
    .line 390
    .line 391
    move-result-wide v11

    .line 392
    invoke-static/range {v16 .. v16}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    const v3, 0x7f140914

    .line 397
    .line 398
    .line 399
    invoke-virtual {v0, v3, v11, v12}, Lcgm;->s(IJ)V

    .line 400
    .line 401
    .line 402
    :cond_b
    invoke-virtual {v1, v14, v4}, Lfrd;->b(Landroid/database/Cursor;I)Ljava/util/List;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    invoke-interface {v7, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 407
    .line 408
    .line 409
    sget-object v0, Lfqz;->b:Lfqz;

    .line 410
    .line 411
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 412
    .line 413
    .line 414
    invoke-virtual {v1, v5, v8}, Lfrd;->b(Landroid/database/Cursor;I)Ljava/util/List;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    invoke-interface {v7, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 419
    .line 420
    .line 421
    sget-object v0, Lfqz;->c:Lfqz;

    .line 422
    .line 423
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    invoke-virtual {v1, v2, v10}, Lfrd;->b(Landroid/database/Cursor;I)Ljava/util/List;

    .line 427
    .line 428
    .line 429
    move-result-object v0

    .line 430
    invoke-interface {v7, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 431
    .line 432
    .line 433
    invoke-virtual {v1, v7}, Lfrd;->c(Ljava/util/List;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 434
    .line 435
    .line 436
    if-eqz v2, :cond_c

    .line 437
    .line 438
    :try_start_4
    invoke-interface {v2}, Landroid/database/Cursor;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 439
    .line 440
    .line 441
    :cond_c
    if-eqz v5, :cond_d

    .line 442
    .line 443
    :try_start_5
    invoke-interface {v5}, Landroid/database/Cursor;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 444
    .line 445
    .line 446
    :cond_d
    if-eqz v14, :cond_e

    .line 447
    .line 448
    :try_start_6
    invoke-interface {v14}, Landroid/database/Cursor;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 449
    .line 450
    .line 451
    :cond_e
    if-eqz v6, :cond_f

    .line 452
    .line 453
    invoke-interface {v6}, Landroid/database/Cursor;->close()V

    .line 454
    .line 455
    .line 456
    :cond_f
    move-object v3, v7

    .line 457
    return-object v3

    .line 458
    :catchall_0
    move-exception v0

    .line 459
    move-object v1, v0

    .line 460
    if-eqz v2, :cond_10

    .line 461
    .line 462
    :try_start_7
    invoke-interface {v2}, Landroid/database/Cursor;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 463
    .line 464
    .line 465
    goto :goto_6

    .line 466
    :catchall_1
    move-exception v0

    .line 467
    :try_start_8
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 468
    .line 469
    .line 470
    :cond_10
    :goto_6
    throw v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 471
    :catchall_2
    move-exception v0

    .line 472
    move-object v1, v0

    .line 473
    if-eqz v5, :cond_11

    .line 474
    .line 475
    :try_start_9
    invoke-interface {v5}, Landroid/database/Cursor;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 476
    .line 477
    .line 478
    goto :goto_7

    .line 479
    :catchall_3
    move-exception v0

    .line 480
    :try_start_a
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 481
    .line 482
    .line 483
    :cond_11
    :goto_7
    throw v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 484
    :catchall_4
    move-exception v0

    .line 485
    move-object v1, v0

    .line 486
    if-eqz v14, :cond_12

    .line 487
    .line 488
    :try_start_b
    invoke-interface {v14}, Landroid/database/Cursor;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 489
    .line 490
    .line 491
    goto :goto_8

    .line 492
    :catchall_5
    move-exception v0

    .line 493
    :try_start_c
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 494
    .line 495
    .line 496
    :cond_12
    :goto_8
    throw v1
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 497
    :catchall_6
    move-exception v0

    .line 498
    move-object v1, v0

    .line 499
    if-eqz v6, :cond_13

    .line 500
    .line 501
    :try_start_d
    invoke-interface {v6}, Landroid/database/Cursor;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 502
    .line 503
    .line 504
    goto :goto_9

    .line 505
    :catchall_7
    move-exception v0

    .line 506
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 507
    .line 508
    .line 509
    :cond_13
    :goto_9
    throw v1
.end method
