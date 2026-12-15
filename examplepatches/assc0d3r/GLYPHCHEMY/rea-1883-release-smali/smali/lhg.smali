.class final Llhg;
.super Llkl;
.source "PG"


# instance fields
.field final synthetic a:Llhh;

.field private final e:Llfx;

.field private final f:Llgz;


# direct methods
.method public constructor <init>(Llhh;Llfx;Lljp;Llgz;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llhg;->a:Llhh;

    .line 5
    .line 6
    sget-object p1, Llgb;->l:Lrig;

    .line 7
    .line 8
    invoke-direct {p0, p1, p3}, Llkl;-><init>(Lrig;Lljp;)V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Llhg;->e:Llfx;

    .line 12
    .line 13
    iput-object p4, p0, Llhg;->f:Llgz;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method protected final bridge synthetic a(Lcom/google/android/gms/common/api/Status;)Lljw;
    .locals 0

    .line 1
    return-object p1
.end method

.method protected final synthetic b(Lliy;)V
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    check-cast v2, Llhi;

    .line 6
    .line 7
    :try_start_0
    iget-object v0, v1, Llhg;->e:Llfx;

    .line 8
    .line 9
    invoke-virtual {v0}, Llfx;->a()Llfx;

    .line 10
    .line 11
    .line 12
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_4

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 16
    .line 17
    invoke-virtual {v1, v0}, Lcom/google/android/gms/common/api/internal/BasePendingResult;->j(Lljw;)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    iget-object v5, v0, Llfx;->m:Laaxb;

    .line 22
    .line 23
    iget-object v6, v0, Llfx;->h:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v5, v5, Laaxb;->b:Laaxe;

    .line 26
    .line 27
    check-cast v5, Labpv;

    .line 28
    .line 29
    iget v5, v5, Labpv;->e:I

    .line 30
    .line 31
    if-eqz v6, :cond_1

    .line 32
    .line 33
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v7

    .line 37
    if-eqz v7, :cond_2

    .line 38
    .line 39
    :cond_1
    const/4 v6, 0x0

    .line 40
    :cond_2
    iget-object v7, v0, Llfx;->a:Llfw;

    .line 41
    .line 42
    iget-object v7, v7, Llfw;->c:Llgx;

    .line 43
    .line 44
    const/4 v8, 0x1

    .line 45
    if-nez v6, :cond_3

    .line 46
    .line 47
    new-instance v5, Ljava/util/ArrayList;

    .line 48
    .line 49
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 50
    .line 51
    .line 52
    goto/16 :goto_3

    .line 53
    .line 54
    :cond_3
    move-object v9, v7

    .line 55
    check-cast v9, Llho;

    .line 56
    .line 57
    iget-object v9, v9, Llho;->d:Landroid/content/Context;

    .line 58
    .line 59
    if-nez v9, :cond_4

    .line 60
    .line 61
    sget-object v6, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_4
    sget-object v10, Llho;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 65
    .line 66
    invoke-virtual {v10, v6}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v11

    .line 70
    check-cast v11, Lvde;

    .line 71
    .line 72
    if-nez v11, :cond_5

    .line 73
    .line 74
    sget-object v11, Llho;->e:Lysr;

    .line 75
    .line 76
    sget-object v12, Labqb;->a:Labqb;

    .line 77
    .line 78
    sget v13, Lvde;->c:I

    .line 79
    .line 80
    new-instance v13, Lvdc;

    .line 81
    .line 82
    invoke-direct {v13, v11, v6, v12}, Lvde;-><init>(Lysr;Ljava/lang/String;Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v10, v6, v13}, Lj$/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    move-object v11, v6

    .line 90
    check-cast v11, Lvde;

    .line 91
    .line 92
    if-nez v11, :cond_5

    .line 93
    .line 94
    move-object v11, v13

    .line 95
    :cond_5
    invoke-virtual {v11}, Lvde;->b()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    check-cast v6, Labqb;

    .line 100
    .line 101
    iget-object v6, v6, Labqb;->b:Laaxu;

    .line 102
    .line 103
    :goto_0
    new-instance v10, Ljava/util/ArrayList;

    .line 104
    .line 105
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 106
    .line 107
    .line 108
    if-eqz v9, :cond_6

    .line 109
    .line 110
    invoke-virtual {v9}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v9

    .line 114
    goto :goto_1

    .line 115
    :cond_6
    const-string v9, ""

    .line 116
    .line 117
    :goto_1
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 118
    .line 119
    .line 120
    move-result-object v6

    .line 121
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 122
    .line 123
    .line 124
    move-result v11

    .line 125
    if-eqz v11, :cond_a

    .line 126
    .line 127
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v11

    .line 131
    check-cast v11, Labqa;

    .line 132
    .line 133
    iget-object v12, v11, Labqa;->g:Laaxu;

    .line 134
    .line 135
    invoke-interface {v12}, Laaxu;->size()I

    .line 136
    .line 137
    .line 138
    move-result v12

    .line 139
    if-lez v12, :cond_7

    .line 140
    .line 141
    iget-object v12, v11, Labqa;->g:Laaxu;

    .line 142
    .line 143
    invoke-interface {v12, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v12

    .line 147
    if-eqz v12, :cond_9

    .line 148
    .line 149
    :cond_7
    iget v12, v11, Labqa;->b:I

    .line 150
    .line 151
    and-int/2addr v12, v8

    .line 152
    if-eqz v12, :cond_8

    .line 153
    .line 154
    iget v12, v11, Labqa;->c:I

    .line 155
    .line 156
    if-eqz v12, :cond_8

    .line 157
    .line 158
    if-ne v12, v5, :cond_9

    .line 159
    .line 160
    :cond_8
    invoke-virtual {v10, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    :cond_9
    goto :goto_2

    .line 164
    :cond_a
    move-object v5, v10

    .line 165
    :goto_3
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 166
    .line 167
    .line 168
    move-result-object v5

    .line 169
    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 170
    .line 171
    .line 172
    move-result v6

    .line 173
    const/4 v9, 0x0

    .line 174
    if-eqz v6, :cond_16

    .line 175
    .line 176
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    check-cast v6, Labqa;

    .line 181
    .line 182
    iget-object v10, v6, Labqa;->d:Ljava/lang/String;

    .line 183
    .line 184
    move-object v11, v7

    .line 185
    check-cast v11, Llho;

    .line 186
    .line 187
    iget-object v11, v11, Llho;->d:Landroid/content/Context;

    .line 188
    .line 189
    invoke-static {v11}, Lmpr;->e(Landroid/content/Context;)Z

    .line 190
    .line 191
    .line 192
    move-result v12

    .line 193
    if-nez v12, :cond_b

    .line 194
    .line 195
    const-wide/16 v3, 0x0

    .line 196
    .line 197
    const-wide/16 v21, 0x0

    .line 198
    .line 199
    goto/16 :goto_8

    .line 200
    .line 201
    :cond_b
    sget-object v12, Llho;->c:Ljava/lang/Long;

    .line 202
    .line 203
    if-nez v12, :cond_12

    .line 204
    .line 205
    if-eqz v11, :cond_11

    .line 206
    .line 207
    sget-object v12, Llho;->b:Ljava/lang/Boolean;

    .line 208
    .line 209
    if-nez v12, :cond_d

    .line 210
    .line 211
    sget-object v12, Llqh;->a:Llqh;

    .line 212
    .line 213
    invoke-virtual {v12, v11}, Llqh;->a(Landroid/content/Context;)Llut;

    .line 214
    .line 215
    .line 216
    move-result-object v12

    .line 217
    iget-object v12, v12, Llut;->a:Ljava/lang/Object;

    .line 218
    .line 219
    check-cast v12, Landroid/content/Context;

    .line 220
    .line 221
    const-string v15, "com.google.android.providers.gsf.permission.READ_GSERVICES"

    .line 222
    .line 223
    invoke-virtual {v12, v15}, Landroid/content/Context;->checkCallingOrSelfPermission(Ljava/lang/String;)I

    .line 224
    .line 225
    .line 226
    move-result v12

    .line 227
    if-nez v12, :cond_c

    .line 228
    .line 229
    move v9, v8

    .line 230
    :cond_c
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 231
    .line 232
    .line 233
    move-result-object v9

    .line 234
    sput-object v9, Llho;->b:Ljava/lang/Boolean;

    .line 235
    .line 236
    :cond_d
    sget-object v9, Llho;->b:Ljava/lang/Boolean;

    .line 237
    .line 238
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 239
    .line 240
    .line 241
    move-result v9

    .line 242
    if-eqz v9, :cond_10

    .line 243
    .line 244
    invoke-virtual {v11}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 245
    .line 246
    .line 247
    move-result-object v9

    .line 248
    sget-object v11, Lmjy;->a:Lmka;

    .line 249
    .line 250
    move-object v15, v11

    .line 251
    check-cast v15, Lmke;

    .line 252
    .line 253
    invoke-virtual {v15, v9}, Lmke;->e(Landroid/content/ContentResolver;)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v15, v9}, Lmke;->c(Landroid/content/ContentResolver;)V

    .line 257
    .line 258
    .line 259
    iget-object v12, v15, Lmke;->e:Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 260
    .line 261
    invoke-virtual {v12}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 262
    .line 263
    .line 264
    const-wide/16 v21, 0x0

    .line 265
    .line 266
    const-string v13, "android_id"

    .line 267
    .line 268
    :try_start_1
    move-object v14, v11

    .line 269
    check-cast v14, Lmke;

    .line 270
    .line 271
    iget-object v14, v14, Lmke;->j:Ljava/lang/Object;

    .line 272
    .line 273
    move-object v3, v11

    .line 274
    check-cast v3, Lmke;

    .line 275
    .line 276
    iget-object v3, v3, Lmke;->i:Ljava/util/concurrent/ConcurrentMap;

    .line 277
    .line 278
    invoke-static/range {v21 .. v22}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 279
    .line 280
    .line 281
    move-result-object v4

    .line 282
    sget-object v8, Lmke;->c:Ljava/lang/Long;

    .line 283
    .line 284
    check-cast v11, Lmke;

    .line 285
    .line 286
    invoke-virtual {v11, v3, v13, v4, v8}, Lmke;->b(Ljava/util/Map;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    check-cast v3, Ljava/lang/Long;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 291
    .line 292
    invoke-virtual {v12}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 293
    .line 294
    .line 295
    if-eqz v3, :cond_e

    .line 296
    .line 297
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 298
    .line 299
    .line 300
    move-result-wide v3

    .line 301
    goto :goto_6

    .line 302
    :cond_e
    invoke-virtual {v15, v9, v13}, Lmke;->a(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v4

    .line 306
    if-eqz v4, :cond_f

    .line 307
    .line 308
    :try_start_2
    invoke-static {v4}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 309
    .line 310
    .line 311
    move-result-wide v8

    .line 312
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 313
    .line 314
    .line 315
    move-result-object v3
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_0

    .line 316
    move-object/from16 v19, v3

    .line 317
    .line 318
    move-wide v3, v8

    .line 319
    goto :goto_5

    .line 320
    :catch_0
    :cond_f
    move-object/from16 v19, v3

    .line 321
    .line 322
    move-wide/from16 v3, v21

    .line 323
    .line 324
    :goto_5
    iget-object v8, v15, Lmke;->i:Ljava/util/concurrent/ConcurrentMap;

    .line 325
    .line 326
    sget-object v20, Lmke;->c:Ljava/lang/Long;

    .line 327
    .line 328
    move-object/from16 v17, v8

    .line 329
    .line 330
    move-object/from16 v18, v13

    .line 331
    .line 332
    move-object/from16 v16, v14

    .line 333
    .line 334
    invoke-virtual/range {v15 .. v20}, Lmke;->d(Ljava/lang/Object;Ljava/util/Map;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 335
    .line 336
    .line 337
    :goto_6
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 338
    .line 339
    .line 340
    move-result-object v3

    .line 341
    sput-object v3, Llho;->c:Ljava/lang/Long;

    .line 342
    .line 343
    goto :goto_7

    .line 344
    :catchall_0
    move-exception v0

    .line 345
    iget-object v1, v15, Lmke;->e:Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 346
    .line 347
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 348
    .line 349
    .line 350
    throw v0

    .line 351
    :cond_10
    const-wide/16 v21, 0x0

    .line 352
    .line 353
    invoke-static/range {v21 .. v22}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 354
    .line 355
    .line 356
    move-result-object v3

    .line 357
    sput-object v3, Llho;->c:Ljava/lang/Long;

    .line 358
    .line 359
    goto :goto_7

    .line 360
    :cond_11
    const-wide/16 v21, 0x0

    .line 361
    .line 362
    move-wide/from16 v3, v21

    .line 363
    .line 364
    goto :goto_8

    .line 365
    :cond_12
    const-wide/16 v21, 0x0

    .line 366
    .line 367
    :goto_7
    sget-object v3, Llho;->c:Ljava/lang/Long;

    .line 368
    .line 369
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 370
    .line 371
    .line 372
    move-result-wide v3

    .line 373
    :goto_8
    const/16 v8, 0x8

    .line 374
    .line 375
    if-eqz v10, :cond_13

    .line 376
    .line 377
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 378
    .line 379
    .line 380
    move-result v9

    .line 381
    if-nez v9, :cond_13

    .line 382
    .line 383
    sget-object v9, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 384
    .line 385
    invoke-virtual {v10, v9}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 386
    .line 387
    .line 388
    move-result-object v9

    .line 389
    array-length v10, v9

    .line 390
    add-int/2addr v10, v8

    .line 391
    invoke-static {v10}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 392
    .line 393
    .line 394
    move-result-object v8

    .line 395
    invoke-virtual {v8, v9}, Ljava/nio/ByteBuffer;->put([B)Ljava/nio/ByteBuffer;

    .line 396
    .line 397
    .line 398
    invoke-virtual {v8, v3, v4}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 399
    .line 400
    .line 401
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->array()[B

    .line 402
    .line 403
    .line 404
    move-result-object v3

    .line 405
    invoke-static {v3}, Lotv;->y([B)J

    .line 406
    .line 407
    .line 408
    move-result-wide v3

    .line 409
    goto :goto_9

    .line 410
    :cond_13
    invoke-static {v8}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 411
    .line 412
    .line 413
    move-result-object v8

    .line 414
    invoke-virtual {v8, v3, v4}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 415
    .line 416
    .line 417
    move-result-object v3

    .line 418
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->array()[B

    .line 419
    .line 420
    .line 421
    move-result-object v3

    .line 422
    invoke-static {v3}, Lotv;->y([B)J

    .line 423
    .line 424
    .line 425
    move-result-wide v3

    .line 426
    :goto_9
    iget-wide v8, v6, Labqa;->e:J

    .line 427
    .line 428
    iget-wide v10, v6, Labqa;->f:J

    .line 429
    .line 430
    cmp-long v6, v8, v21

    .line 431
    .line 432
    if-ltz v6, :cond_15

    .line 433
    .line 434
    cmp-long v6, v10, v21

    .line 435
    .line 436
    if-lez v6, :cond_15

    .line 437
    .line 438
    cmp-long v6, v3, v21

    .line 439
    .line 440
    if-ltz v6, :cond_14

    .line 441
    .line 442
    rem-long/2addr v3, v10

    .line 443
    goto :goto_a

    .line 444
    :cond_14
    const-wide v12, 0x7fffffffffffffffL

    .line 445
    .line 446
    .line 447
    .line 448
    .line 449
    rem-long v14, v12, v10

    .line 450
    .line 451
    const-wide/16 v16, 0x1

    .line 452
    .line 453
    add-long v14, v14, v16

    .line 454
    .line 455
    and-long/2addr v3, v12

    .line 456
    rem-long/2addr v3, v10

    .line 457
    add-long/2addr v14, v3

    .line 458
    rem-long v3, v14, v10

    .line 459
    .line 460
    :goto_a
    cmp-long v3, v3, v8

    .line 461
    .line 462
    if-ltz v3, :cond_15

    .line 463
    .line 464
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 465
    .line 466
    invoke-virtual {v1, v0}, Lcom/google/android/gms/common/api/internal/BasePendingResult;->j(Lljw;)V

    .line 467
    .line 468
    .line 469
    return-void

    .line 470
    :cond_15
    const/4 v8, 0x1

    .line 471
    goto/16 :goto_4

    .line 472
    .line 473
    :cond_16
    iget-object v3, v1, Llhg;->f:Llgz;

    .line 474
    .line 475
    iget v4, v3, Llgz;->c:I

    .line 476
    .line 477
    const/4 v5, 0x1

    .line 478
    if-eq v4, v5, :cond_22

    .line 479
    .line 480
    iget-wide v3, v3, Llgz;->b:D

    .line 481
    .line 482
    const-wide/16 v5, 0x0

    .line 483
    .line 484
    cmpl-double v5, v3, v5

    .line 485
    .line 486
    if-eqz v5, :cond_17

    .line 487
    .line 488
    invoke-virtual {v0, v3, v4}, Llfx;->f(D)V

    .line 489
    .line 490
    .line 491
    :cond_17
    :try_start_3
    invoke-virtual {v0}, Llfx;->b()Llgy;

    .line 492
    .line 493
    .line 494
    move-result-object v0
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_1

    .line 495
    move-object v3, v0

    .line 496
    goto :goto_b

    .line 497
    :catch_1
    move-exception v0

    .line 498
    const-string v3, "ClearcutLoggerApiImpl"

    .line 499
    .line 500
    const-string v4, "Error building the LogEventParcelable."

    .line 501
    .line 502
    invoke-static {v3, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 503
    .line 504
    .line 505
    const/4 v3, 0x0

    .line 506
    :goto_b
    if-nez v3, :cond_18

    .line 507
    .line 508
    const-string v0, "MessageProducer"

    .line 509
    .line 510
    new-instance v2, Lcom/google/android/gms/common/api/Status;

    .line 511
    .line 512
    const/16 v3, 0xa

    .line 513
    .line 514
    const/4 v4, 0x0

    .line 515
    invoke-direct {v2, v3, v0, v4, v4}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v1, v2}, Llkl;->g(Lcom/google/android/gms/common/api/Status;)V

    .line 519
    .line 520
    .line 521
    return-void

    .line 522
    :cond_18
    iget-object v0, v2, Llmj;->a:Landroid/content/Context;

    .line 523
    .line 524
    sget v4, Llhu;->b:I

    .line 525
    .line 526
    sget-object v4, Labvq;->a:Labvq;

    .line 527
    .line 528
    iget-object v4, v4, Labvq;->b:Labvr;

    .line 529
    .line 530
    sget-object v4, Labvr;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 531
    .line 532
    const/4 v5, 0x4

    .line 533
    invoke-virtual {v4, v5}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object v4

    .line 537
    if-nez v4, :cond_19

    .line 538
    .line 539
    const-string v4, "45871118"

    .line 540
    .line 541
    sget-object v6, Labvr;->a:Lvfc;

    .line 542
    .line 543
    invoke-virtual {v6, v5, v4, v9}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 544
    .line 545
    .line 546
    move-result-object v4

    .line 547
    :cond_19
    check-cast v4, Lveg;

    .line 548
    .line 549
    invoke-virtual {v4, v0}, Lveg;->k(Landroid/content/Context;)Z

    .line 550
    .line 551
    .line 552
    move-result v0

    .line 553
    if-eqz v0, :cond_1f

    .line 554
    .line 555
    invoke-virtual {v2}, Llmj;->p()[Llhz;

    .line 556
    .line 557
    .line 558
    move-result-object v0

    .line 559
    if-eqz v0, :cond_1f

    .line 560
    .line 561
    move v4, v9

    .line 562
    :goto_c
    array-length v5, v0

    .line 563
    if-ge v4, v5, :cond_1f

    .line 564
    .line 565
    aget-object v5, v0, v4

    .line 566
    .line 567
    iget-object v6, v5, Llhz;->a:Ljava/lang/String;

    .line 568
    .line 569
    sget-object v7, Llgw;->b:Llhz;

    .line 570
    .line 571
    iget-object v8, v7, Llhz;->a:Ljava/lang/String;

    .line 572
    .line 573
    invoke-static {v6, v8}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 574
    .line 575
    .line 576
    move-result v6

    .line 577
    if-eqz v6, :cond_1e

    .line 578
    .line 579
    invoke-virtual {v5}, Llhz;->a()J

    .line 580
    .line 581
    .line 582
    move-result-wide v5

    .line 583
    invoke-virtual {v7}, Llhz;->a()J

    .line 584
    .line 585
    .line 586
    move-result-wide v7

    .line 587
    cmp-long v5, v5, v7

    .line 588
    .line 589
    if-ltz v5, :cond_1e

    .line 590
    .line 591
    sget-object v0, Llhh;->a:Llhu;

    .line 592
    .line 593
    new-instance v4, Llhr;

    .line 594
    .line 595
    invoke-direct {v4, v3, v1, v9, v9}, Llhr;-><init>(Llgy;Llkm;ZZ)V

    .line 596
    .line 597
    .line 598
    iget-object v1, v0, Llhu;->a:Llhq;

    .line 599
    .line 600
    iget-object v5, v2, Llmj;->a:Landroid/content/Context;

    .line 601
    .line 602
    sget-object v6, Labvq;->a:Labvq;

    .line 603
    .line 604
    iget-object v6, v6, Labvq;->b:Labvr;

    .line 605
    .line 606
    sget-object v6, Labvr;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 607
    .line 608
    const/4 v7, 0x2

    .line 609
    invoke-virtual {v6, v7}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 610
    .line 611
    .line 612
    move-result-object v6

    .line 613
    if-nez v6, :cond_1a

    .line 614
    .line 615
    const-string v6, "45821056"

    .line 616
    .line 617
    sget-object v8, Labvr;->a:Lvfc;

    .line 618
    .line 619
    const-wide/16 v9, 0x64

    .line 620
    .line 621
    invoke-virtual {v8, v7, v6, v9, v10}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 622
    .line 623
    .line 624
    move-result-object v6

    .line 625
    :cond_1a
    check-cast v6, Lvem;

    .line 626
    .line 627
    invoke-virtual {v6, v5}, Lvem;->k(Landroid/content/Context;)J

    .line 628
    .line 629
    .line 630
    move-result-wide v6

    .line 631
    iget-object v8, v4, Llhr;->a:Llgy;

    .line 632
    .line 633
    iget-object v10, v1, Llhq;->a:Ljava/lang/Object;

    .line 634
    .line 635
    iget-object v8, v8, Llgy;->a:Llhp;

    .line 636
    .line 637
    invoke-static {v8}, Lotv;->z(Llhp;)Ljava/lang/String;

    .line 638
    .line 639
    .line 640
    move-result-object v8

    .line 641
    monitor-enter v10

    .line 642
    :try_start_4
    iget-object v9, v1, Llhq;->b:Ljava/util/Queue;

    .line 643
    .line 644
    invoke-interface {v9, v4}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 645
    .line 646
    .line 647
    invoke-interface {v9}, Ljava/util/Queue;->size()I

    .line 648
    .line 649
    .line 650
    move-result v9

    .line 651
    iget-object v11, v1, Llhq;->c:Ljava/util/Queue;

    .line 652
    .line 653
    invoke-interface {v11}, Ljava/util/Queue;->size()I

    .line 654
    .line 655
    .line 656
    move-result v11

    .line 657
    add-int/2addr v9, v11

    .line 658
    iget-boolean v11, v1, Llhq;->d:Z

    .line 659
    .line 660
    const/4 v12, 0x1

    .line 661
    iput-boolean v12, v1, Llhq;->d:Z

    .line 662
    .line 663
    monitor-exit v10
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 664
    const/16 v1, 0x401

    .line 665
    .line 666
    invoke-static {v5, v8, v1}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 667
    .line 668
    .line 669
    iget-object v1, v4, Llhr;->a:Llgy;

    .line 670
    .line 671
    iget-object v1, v1, Llgy;->b:[B

    .line 672
    .line 673
    array-length v1, v1

    .line 674
    int-to-long v12, v1

    .line 675
    sget-object v1, Labvq;->a:Labvq;

    .line 676
    .line 677
    iget-object v1, v1, Labvq;->b:Labvr;

    .line 678
    .line 679
    sget-object v1, Labvr;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 680
    .line 681
    const/4 v4, 0x1

    .line 682
    invoke-virtual {v1, v4}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 683
    .line 684
    .line 685
    move-result-object v1

    .line 686
    if-nez v1, :cond_1b

    .line 687
    .line 688
    const-string v1, "45821055"

    .line 689
    .line 690
    sget-object v10, Labvr;->a:Lvfc;

    .line 691
    .line 692
    const-wide/32 v14, 0x19000

    .line 693
    .line 694
    .line 695
    invoke-virtual {v10, v4, v1, v14, v15}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 696
    .line 697
    .line 698
    move-result-object v1

    .line 699
    :cond_1b
    check-cast v1, Lvem;

    .line 700
    .line 701
    invoke-virtual {v1, v5}, Lvem;->k(Landroid/content/Context;)J

    .line 702
    .line 703
    .line 704
    move-result-wide v14

    .line 705
    cmp-long v1, v12, v14

    .line 706
    .line 707
    if-lez v1, :cond_1c

    .line 708
    .line 709
    const/16 v1, 0x40f

    .line 710
    .line 711
    invoke-static {v5, v8, v1}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 712
    .line 713
    .line 714
    :cond_1c
    int-to-long v9, v9

    .line 715
    cmp-long v1, v9, v6

    .line 716
    .line 717
    if-ltz v1, :cond_1d

    .line 718
    .line 719
    const/16 v1, 0x410

    .line 720
    .line 721
    invoke-static {v5, v8, v1}, Llhq;->a(Landroid/content/Context;Ljava/lang/String;I)V

    .line 722
    .line 723
    .line 724
    :cond_1d
    if-nez v11, :cond_23

    .line 725
    .line 726
    iget-object v1, v3, Llgy;->a:Llhp;

    .line 727
    .line 728
    invoke-static {v1}, Lotv;->z(Llhp;)Ljava/lang/String;

    .line 729
    .line 730
    .line 731
    move-result-object v1

    .line 732
    invoke-virtual {v0, v2, v1}, Llhu;->c(Llhi;Ljava/lang/String;)V

    .line 733
    .line 734
    .line 735
    return-void

    .line 736
    :goto_d
    :try_start_5
    monitor-exit v10
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 737
    throw v0

    .line 738
    :catchall_1
    move-exception v0

    .line 739
    goto :goto_d

    .line 740
    :cond_1e
    add-int/lit8 v4, v4, 0x1

    .line 741
    .line 742
    goto/16 :goto_c

    .line 743
    .line 744
    :cond_1f
    :try_start_6
    invoke-static {}, Llhm;->b()Llhm;

    .line 745
    .line 746
    .line 747
    move-result-object v0

    .line 748
    invoke-virtual {v0}, Llhm;->a()Llhe;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    iput-object v0, v3, Llgy;->k:Llhe;

    .line 753
    .line 754
    new-instance v0, Llhf;

    .line 755
    .line 756
    invoke-direct {v0, v1}, Llhf;-><init>(Llhg;)V

    .line 757
    .line 758
    .line 759
    invoke-virtual {v2}, Llmj;->u()Landroid/os/IInterface;

    .line 760
    .line 761
    .line 762
    move-result-object v2

    .line 763
    check-cast v2, Llhl;

    .line 764
    .line 765
    invoke-virtual {v2}, Lemk;->a()Landroid/os/Parcel;

    .line 766
    .line 767
    .line 768
    move-result-object v4

    .line 769
    sget v5, Lemm;->a:I

    .line 770
    .line 771
    invoke-virtual {v4, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 772
    .line 773
    .line 774
    invoke-static {v4, v3}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 775
    .line 776
    .line 777
    const/4 v5, 0x1

    .line 778
    invoke-virtual {v2, v5, v4}, Lemk;->D(ILandroid/os/Parcel;)V
    :try_end_6
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_2

    .line 779
    .line 780
    .line 781
    goto :goto_11

    .line 782
    :catch_2
    move-exception v0

    .line 783
    goto :goto_e

    .line 784
    :catch_3
    move-exception v0

    .line 785
    :goto_e
    const-string v2, "ClearcutLoggerApiImpl"

    .line 786
    .line 787
    const-string v4, "Failed to call logEvent"

    .line 788
    .line 789
    invoke-static {v2, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 790
    .line 791
    .line 792
    invoke-static {}, Llhm;->b()Llhm;

    .line 793
    .line 794
    .line 795
    move-result-object v2

    .line 796
    const-string v4, "UNKNOWN"

    .line 797
    .line 798
    const/16 v5, 0x3f1

    .line 799
    .line 800
    invoke-virtual {v2, v4, v5}, Llhm;->d(Ljava/lang/String;I)V

    .line 801
    .line 802
    .line 803
    iget-object v1, v1, Llhg;->a:Llhh;

    .line 804
    .line 805
    sget-object v2, Labvs;->a:Labvs;

    .line 806
    .line 807
    iget-object v2, v2, Labvs;->b:Labvt;

    .line 808
    .line 809
    sget-object v2, Labvt;->a:Lveg;

    .line 810
    .line 811
    iget-object v1, v1, Lljl;->b:Landroid/content/Context;

    .line 812
    .line 813
    invoke-virtual {v2, v1}, Lveg;->k(Landroid/content/Context;)Z

    .line 814
    .line 815
    .line 816
    move-result v1

    .line 817
    if-eqz v1, :cond_20

    .line 818
    .line 819
    iget-object v1, v3, Llgy;->a:Llhp;

    .line 820
    .line 821
    invoke-static {v1}, Lotv;->z(Llhp;)Ljava/lang/String;

    .line 822
    .line 823
    .line 824
    move-result-object v1

    .line 825
    goto :goto_f

    .line 826
    :cond_20
    iget-object v1, v3, Llgy;->a:Llhp;

    .line 827
    .line 828
    iget-object v1, v1, Llhp;->f:Ljava/lang/String;

    .line 829
    .line 830
    :goto_f
    instance-of v2, v0, Landroid/os/TransactionTooLargeException;

    .line 831
    .line 832
    if-eqz v2, :cond_21

    .line 833
    .line 834
    const-string v2, "ClearcutLoggerApiImpl"

    .line 835
    .line 836
    const-string v3, "Log event caused a TransactionTooLargeException"

    .line 837
    .line 838
    invoke-static {v2, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 839
    .line 840
    .line 841
    invoke-static {}, Llhm;->b()Llhm;

    .line 842
    .line 843
    .line 844
    move-result-object v2

    .line 845
    const/16 v3, 0x791c

    .line 846
    .line 847
    invoke-virtual {v2, v1, v3}, Llhm;->d(Ljava/lang/String;I)V

    .line 848
    .line 849
    .line 850
    goto :goto_10

    .line 851
    :cond_21
    invoke-static {}, Llhm;->b()Llhm;

    .line 852
    .line 853
    .line 854
    move-result-object v2

    .line 855
    const/16 v3, 0x3eb

    .line 856
    .line 857
    invoke-virtual {v2, v1, v3}, Llhm;->d(Ljava/lang/String;I)V

    .line 858
    .line 859
    .line 860
    :goto_10
    throw v0

    .line 861
    :cond_22
    const-string v2, "The event was not logged due to sampling."

    .line 862
    .line 863
    new-instance v3, Lcom/google/android/gms/common/api/Status;

    .line 864
    .line 865
    const/4 v4, 0x0

    .line 866
    invoke-direct {v3, v9, v2, v4, v4}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 867
    .line 868
    .line 869
    invoke-virtual {v1, v3}, Lcom/google/android/gms/common/api/internal/BasePendingResult;->j(Lljw;)V

    .line 870
    .line 871
    .line 872
    invoke-static {}, Llhm;->b()Llhm;

    .line 873
    .line 874
    .line 875
    move-result-object v1

    .line 876
    iget-object v0, v0, Llfx;->h:Ljava/lang/String;

    .line 877
    .line 878
    const/16 v2, 0x3ee

    .line 879
    .line 880
    invoke-virtual {v1, v0, v2}, Llhm;->d(Ljava/lang/String;I)V

    .line 881
    .line 882
    .line 883
    goto :goto_11

    .line 884
    :catch_4
    move-exception v0

    .line 885
    const-string v2, "ClearcutLoggerApiImpl"

    .line 886
    .line 887
    const-string v3, "derived ClearcutLogger.EventModifier "

    .line 888
    .line 889
    invoke-static {v2, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 890
    .line 891
    .line 892
    const-string v0, "EventModifier"

    .line 893
    .line 894
    new-instance v2, Lcom/google/android/gms/common/api/Status;

    .line 895
    .line 896
    const/16 v3, 0xa

    .line 897
    .line 898
    const/4 v4, 0x0

    .line 899
    invoke-direct {v2, v3, v0, v4, v4}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 900
    .line 901
    .line 902
    invoke-virtual {v1, v2}, Llkl;->g(Lcom/google/android/gms/common/api/Status;)V

    .line 903
    .line 904
    .line 905
    :cond_23
    :goto_11
    return-void
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Llkl;->j(Lljw;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
