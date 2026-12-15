.class public final synthetic Lbxo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lbxq;


# direct methods
.method public synthetic constructor <init>(Lbxq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbxo;->a:Lbxq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    const-string v0, "fetchFonts result is not OK. ("

    .line 2
    .line 3
    move-object/from16 v1, p0

    .line 4
    .line 5
    iget-object v1, v1, Lbxo;->a:Lbxq;

    .line 6
    .line 7
    iget-object v2, v1, Lbxq;->c:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v2

    .line 10
    :try_start_0
    iget-object v3, v1, Lbxq;->i:Lacjv;

    .line 11
    .line 12
    if-nez v3, :cond_0

    .line 13
    .line 14
    monitor-exit v2

    .line 15
    return-void

    .line 16
    :cond_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_7

    .line 17
    :try_start_1
    iget-object v2, v1, Lbxq;->a:Landroid/content/Context;

    .line 18
    .line 19
    iget-object v3, v1, Lbxq;->b:Lbma;

    .line 20
    .line 21
    invoke-static {v3}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-static {v2, v3}, Lblz;->c(Landroid/content/Context;Ljava/util/List;)Lbmf;

    .line 26
    .line 27
    .line 28
    move-result-object v2
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 29
    :try_start_2
    iget v3, v2, Lbmf;->a:I

    .line 30
    .line 31
    if-nez v3, :cond_13

    .line 32
    .line 33
    invoke-virtual {v2}, Lbmf;->a()[Lbmg;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    if-eqz v2, :cond_12

    .line 38
    .line 39
    array-length v3, v2

    .line 40
    if-eqz v3, :cond_12

    .line 41
    .line 42
    const/4 v3, 0x0

    .line 43
    aget-object v2, v2, v3

    .line 44
    .line 45
    iget v4, v2, Lbmg;->f:I

    .line 46
    .line 47
    const/4 v5, 0x2

    .line 48
    if-ne v4, v5, :cond_8

    .line 49
    .line 50
    iget-object v4, v1, Lbxq;->c:Ljava/lang/Object;

    .line 51
    .line 52
    monitor-enter v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 53
    :try_start_3
    iget-object v8, v1, Lbxq;->f:Lbxr;

    .line 54
    .line 55
    if-eqz v8, :cond_6

    .line 56
    .line 57
    iget-wide v9, v8, Lbxr;->b:J

    .line 58
    .line 59
    const-wide/16 v11, 0x0

    .line 60
    .line 61
    cmp-long v9, v9, v11

    .line 62
    .line 63
    if-nez v9, :cond_1

    .line 64
    .line 65
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 66
    .line 67
    .line 68
    move-result-wide v9

    .line 69
    iput-wide v9, v8, Lbxr;->b:J

    .line 70
    .line 71
    move-wide v5, v11

    .line 72
    goto :goto_0

    .line 73
    :cond_1
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 74
    .line 75
    .line 76
    move-result-wide v9

    .line 77
    iget-wide v13, v8, Lbxr;->b:J

    .line 78
    .line 79
    sub-long/2addr v9, v13

    .line 80
    iget-wide v13, v8, Lbxr;->a:J

    .line 81
    .line 82
    cmp-long v8, v9, v13

    .line 83
    .line 84
    if-lez v8, :cond_2

    .line 85
    .line 86
    const-wide/16 v5, -0x1

    .line 87
    .line 88
    :goto_0
    const-wide/16 v15, -0x1

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_2
    const-wide/16 v15, -0x1

    .line 92
    .line 93
    const-wide/16 v5, 0x3e8

    .line 94
    .line 95
    invoke-static {v9, v10, v5, v6}, Ljava/lang/Math;->max(JJ)J

    .line 96
    .line 97
    .line 98
    move-result-wide v5

    .line 99
    sub-long/2addr v13, v9

    .line 100
    invoke-static {v5, v6, v13, v14}, Ljava/lang/Math;->min(JJ)J

    .line 101
    .line 102
    .line 103
    move-result-wide v5

    .line 104
    :goto_1
    cmp-long v7, v5, v11

    .line 105
    .line 106
    if-ltz v7, :cond_7

    .line 107
    .line 108
    iget-object v0, v2, Lbmg;->a:Landroid/net/Uri;

    .line 109
    .line 110
    monitor-enter v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 111
    :try_start_4
    iget-object v2, v1, Lbxq;->d:Landroid/os/Handler;

    .line 112
    .line 113
    if-nez v2, :cond_3

    .line 114
    .line 115
    invoke-static {}, Lbor;->e()Landroid/os/Handler;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    iput-object v2, v1, Lbxq;->d:Landroid/os/Handler;

    .line 120
    .line 121
    :cond_3
    iget-object v7, v1, Lbxq;->g:Landroid/database/ContentObserver;

    .line 122
    .line 123
    if-nez v7, :cond_4

    .line 124
    .line 125
    new-instance v7, Lbxp;

    .line 126
    .line 127
    invoke-direct {v7, v1, v2}, Lbxp;-><init>(Lbxq;Landroid/os/Handler;)V

    .line 128
    .line 129
    .line 130
    iput-object v7, v1, Lbxq;->g:Landroid/database/ContentObserver;

    .line 131
    .line 132
    iget-object v7, v1, Lbxq;->a:Landroid/content/Context;

    .line 133
    .line 134
    iget-object v8, v1, Lbxq;->g:Landroid/database/ContentObserver;

    .line 135
    .line 136
    invoke-virtual {v7}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    invoke-virtual {v7, v0, v3, v8}, Landroid/content/ContentResolver;->registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V

    .line 141
    .line 142
    .line 143
    :cond_4
    iget-object v0, v1, Lbxq;->h:Ljava/lang/Runnable;

    .line 144
    .line 145
    if-nez v0, :cond_5

    .line 146
    .line 147
    new-instance v0, Lawn;

    .line 148
    .line 149
    const/16 v3, 0x14

    .line 150
    .line 151
    invoke-direct {v0, v1, v3}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    iput-object v0, v1, Lbxq;->h:Ljava/lang/Runnable;

    .line 155
    .line 156
    :cond_5
    iget-object v0, v1, Lbxq;->h:Ljava/lang/Runnable;

    .line 157
    .line 158
    invoke-virtual {v2, v0, v5, v6}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 159
    .line 160
    .line 161
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 162
    :try_start_5
    monitor-exit v4
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 163
    return-void

    .line 164
    :goto_2
    :try_start_6
    monitor-exit v4
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 165
    :try_start_7
    throw v0

    .line 166
    :catchall_0
    move-exception v0

    .line 167
    goto :goto_2

    .line 168
    :cond_6
    const-wide/16 v15, -0x1

    .line 169
    .line 170
    :cond_7
    monitor-exit v4

    .line 171
    const/4 v4, 0x2

    .line 172
    goto :goto_4

    .line 173
    :goto_3
    monitor-exit v4
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 174
    :try_start_8
    throw v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 175
    :catchall_1
    move-exception v0

    .line 176
    goto :goto_3

    .line 177
    :cond_8
    const-wide/16 v15, -0x1

    .line 178
    .line 179
    :goto_4
    if-nez v4, :cond_11

    .line 180
    .line 181
    :try_start_9
    const-string v0, "EmojiCompat.FontRequestEmojiCompatConfig.buildTypeface"

    .line 182
    .line 183
    sget v4, Lblw;->a:I

    .line 184
    .line 185
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    iget-object v0, v1, Lbxq;->a:Landroid/content/Context;

    .line 189
    .line 190
    const/4 v4, 0x1

    .line 191
    new-array v4, v4, [Lbmg;

    .line 192
    .line 193
    aput-object v2, v4, v3

    .line 194
    .line 195
    invoke-static {v0, v4, v3}, Lblc;->e(Landroid/content/Context;[Lbmg;I)Landroid/graphics/Typeface;

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    iget-object v2, v2, Lbmg;->a:Landroid/net/Uri;

    .line 200
    .line 201
    invoke-static {v0, v2}, Lbou;->w(Landroid/content/Context;Landroid/net/Uri;)Ljava/nio/ByteBuffer;

    .line 202
    .line 203
    .line 204
    move-result-object v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 205
    if-eqz v0, :cond_10

    .line 206
    .line 207
    if-eqz v4, :cond_10

    .line 208
    .line 209
    :try_start_a
    const-string v2, "EmojiCompat.MetadataRepo.create"

    .line 210
    .line 211
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    new-instance v2, Lbxt;

    .line 215
    .line 216
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->duplicate()Ljava/nio/ByteBuffer;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    sget-object v5, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 221
    .line 222
    invoke-virtual {v0, v5}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 223
    .line 224
    .line 225
    const/4 v5, 0x4

    .line 226
    invoke-static {v5, v0}, Lbot;->l(ILjava/nio/ByteBuffer;)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getShort()S

    .line 230
    .line 231
    .line 232
    move-result v6

    .line 233
    int-to-char v6, v6

    .line 234
    const/16 v7, 0x64

    .line 235
    .line 236
    if-gt v6, v7, :cond_f

    .line 237
    .line 238
    const/4 v7, 0x6

    .line 239
    invoke-static {v7, v0}, Lbot;->l(ILjava/nio/ByteBuffer;)V

    .line 240
    .line 241
    .line 242
    move v7, v3

    .line 243
    :goto_5
    if-ge v7, v6, :cond_9

    .line 244
    .line 245
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 246
    .line 247
    .line 248
    move-result v8

    .line 249
    invoke-static {v5, v0}, Lbot;->l(ILjava/nio/ByteBuffer;)V

    .line 250
    .line 251
    .line 252
    invoke-static {v0}, Lbot;->k(Ljava/nio/ByteBuffer;)J

    .line 253
    .line 254
    .line 255
    move-result-wide v9

    .line 256
    invoke-static {v5, v0}, Lbot;->l(ILjava/nio/ByteBuffer;)V

    .line 257
    .line 258
    .line 259
    const v11, 0x6d657461

    .line 260
    .line 261
    .line 262
    if-eq v8, v11, :cond_a

    .line 263
    .line 264
    add-int/lit8 v7, v7, 0x1

    .line 265
    .line 266
    goto :goto_5

    .line 267
    :cond_9
    move-wide v9, v15

    .line 268
    :cond_a
    cmp-long v5, v9, v15

    .line 269
    .line 270
    if-eqz v5, :cond_e

    .line 271
    .line 272
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 273
    .line 274
    .line 275
    move-result v5

    .line 276
    int-to-long v5, v5

    .line 277
    sub-long v5, v9, v5

    .line 278
    .line 279
    long-to-int v5, v5

    .line 280
    invoke-static {v5, v0}, Lbot;->l(ILjava/nio/ByteBuffer;)V

    .line 281
    .line 282
    .line 283
    const/16 v5, 0xc

    .line 284
    .line 285
    invoke-static {v5, v0}, Lbot;->l(ILjava/nio/ByteBuffer;)V

    .line 286
    .line 287
    .line 288
    invoke-static {v0}, Lbot;->k(Ljava/nio/ByteBuffer;)J

    .line 289
    .line 290
    .line 291
    move-result-wide v5

    .line 292
    :goto_6
    int-to-long v7, v3

    .line 293
    cmp-long v7, v7, v5

    .line 294
    .line 295
    if-gez v7, :cond_e

    .line 296
    .line 297
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 298
    .line 299
    .line 300
    move-result v7

    .line 301
    invoke-static {v0}, Lbot;->k(Ljava/nio/ByteBuffer;)J

    .line 302
    .line 303
    .line 304
    move-result-wide v11

    .line 305
    invoke-static {v0}, Lbot;->k(Ljava/nio/ByteBuffer;)J

    .line 306
    .line 307
    .line 308
    const v8, 0x456d6a69

    .line 309
    .line 310
    .line 311
    if-eq v7, v8, :cond_b

    .line 312
    .line 313
    const v8, 0x656d6a69

    .line 314
    .line 315
    .line 316
    if-eq v7, v8, :cond_b

    .line 317
    .line 318
    add-int/lit8 v3, v3, 0x1

    .line 319
    .line 320
    goto :goto_6

    .line 321
    :cond_b
    add-long/2addr v11, v9

    .line 322
    long-to-int v3, v11

    .line 323
    invoke-virtual {v0, v3}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 324
    .line 325
    .line 326
    new-instance v3, Labqk;

    .line 327
    .line 328
    const/4 v5, 0x0

    .line 329
    invoke-direct {v3, v5}, Labqk;-><init>([B)V

    .line 330
    .line 331
    .line 332
    sget-object v5, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 333
    .line 334
    invoke-virtual {v0, v5}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 335
    .line 336
    .line 337
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 338
    .line 339
    .line 340
    move-result v5

    .line 341
    invoke-virtual {v0, v5}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 342
    .line 343
    .line 344
    move-result v5

    .line 345
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 346
    .line 347
    .line 348
    move-result v6

    .line 349
    add-int/2addr v5, v6

    .line 350
    invoke-virtual {v3, v5, v0}, Labqk;->g(ILjava/nio/ByteBuffer;)V

    .line 351
    .line 352
    .line 353
    invoke-direct {v2, v4, v3}, Lbxt;-><init>(Landroid/graphics/Typeface;Labqk;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 354
    .line 355
    .line 356
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 357
    .line 358
    .line 359
    :try_start_c
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 360
    .line 361
    .line 362
    iget-object v3, v1, Lbxq;->c:Ljava/lang/Object;

    .line 363
    .line 364
    monitor-enter v3
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 365
    :try_start_d
    iget-object v0, v1, Lbxq;->i:Lacjv;

    .line 366
    .line 367
    if-eqz v0, :cond_d

    .line 368
    .line 369
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 370
    .line 371
    move-object v4, v0

    .line 372
    check-cast v4, Lbxf;

    .line 373
    .line 374
    iput-object v2, v4, Lbxf;->b:Lbxt;

    .line 375
    .line 376
    new-instance v2, Lbxl;

    .line 377
    .line 378
    move-object v4, v0

    .line 379
    check-cast v4, Lbxf;

    .line 380
    .line 381
    iget-object v4, v4, Lbxf;->b:Lbxt;

    .line 382
    .line 383
    move-object v5, v0

    .line 384
    check-cast v5, Lbxf;

    .line 385
    .line 386
    iget-object v5, v5, Lbxf;->c:Lbxj;

    .line 387
    .line 388
    iget-object v6, v5, Lbxj;->h:Lbxh;

    .line 389
    .line 390
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 391
    .line 392
    const/16 v8, 0x22

    .line 393
    .line 394
    if-lt v7, v8, :cond_c

    .line 395
    .line 396
    invoke-static {}, Lbos;->d()Ljava/util/Set;

    .line 397
    .line 398
    .line 399
    move-result-object v7

    .line 400
    goto :goto_7

    .line 401
    :cond_c
    invoke-static {}, Lbos;->d()Ljava/util/Set;

    .line 402
    .line 403
    .line 404
    move-result-object v7

    .line 405
    :goto_7
    invoke-direct {v2, v4, v6, v7}, Lbxl;-><init>(Lbxt;Lbxh;Ljava/util/Set;)V

    .line 406
    .line 407
    .line 408
    check-cast v0, Lbxf;

    .line 409
    .line 410
    iput-object v2, v0, Lbxf;->a:Lbxl;

    .line 411
    .line 412
    invoke-virtual {v5}, Lbxj;->f()V

    .line 413
    .line 414
    .line 415
    :cond_d
    monitor-exit v3
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_2

    .line 416
    :try_start_e
    invoke-virtual {v1}, Lbxq;->a()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    .line 417
    .line 418
    .line 419
    goto :goto_9

    .line 420
    :goto_8
    :try_start_f
    monitor-exit v3
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_2

    .line 421
    :try_start_10
    throw v0
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_5

    .line 422
    :catchall_2
    move-exception v0

    .line 423
    goto :goto_8

    .line 424
    :cond_e
    :try_start_11
    new-instance v0, Ljava/io/IOException;

    .line 425
    .line 426
    const-string v2, "Cannot read metadata."

    .line 427
    .line 428
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    throw v0

    .line 432
    :cond_f
    new-instance v0, Ljava/io/IOException;

    .line 433
    .line 434
    const-string v2, "Cannot read metadata."

    .line 435
    .line 436
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    throw v0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    .line 440
    :catchall_3
    move-exception v0

    .line 441
    :try_start_12
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 442
    .line 443
    .line 444
    throw v0

    .line 445
    :cond_10
    new-instance v0, Ljava/lang/RuntimeException;

    .line 446
    .line 447
    const-string v2, "Unable to open file."

    .line 448
    .line 449
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 450
    .line 451
    .line 452
    throw v0
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_4

    .line 453
    :catchall_4
    move-exception v0

    .line 454
    :try_start_13
    sget v2, Lblw;->a:I

    .line 455
    .line 456
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 457
    .line 458
    .line 459
    throw v0

    .line 460
    :cond_11
    new-instance v2, Ljava/lang/RuntimeException;

    .line 461
    .line 462
    new-instance v3, Ljava/lang/StringBuilder;

    .line 463
    .line 464
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 468
    .line 469
    .line 470
    const/16 v0, 0x29

    .line 471
    .line 472
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 473
    .line 474
    .line 475
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    invoke-direct {v2, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 480
    .line 481
    .line 482
    throw v2

    .line 483
    :cond_12
    new-instance v0, Ljava/lang/RuntimeException;

    .line 484
    .line 485
    const-string v2, "fetchFonts failed (empty result)"

    .line 486
    .line 487
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    throw v0

    .line 491
    :cond_13
    new-instance v0, Ljava/lang/RuntimeException;

    .line 492
    .line 493
    const-string v2, "fetchFonts failed (1)"

    .line 494
    .line 495
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 496
    .line 497
    .line 498
    throw v0

    .line 499
    :catch_0
    move-exception v0

    .line 500
    new-instance v2, Ljava/lang/RuntimeException;

    .line 501
    .line 502
    const-string v3, "provider not found"

    .line 503
    .line 504
    invoke-direct {v2, v3, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 505
    .line 506
    .line 507
    throw v2
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_5

    .line 508
    :catchall_5
    move-exception v0

    .line 509
    iget-object v3, v1, Lbxq;->c:Ljava/lang/Object;

    .line 510
    .line 511
    monitor-enter v3

    .line 512
    :try_start_14
    iget-object v2, v1, Lbxq;->i:Lacjv;

    .line 513
    .line 514
    if-eqz v2, :cond_14

    .line 515
    .line 516
    iget-object v2, v2, Lacjv;->a:Ljava/lang/Object;

    .line 517
    .line 518
    check-cast v2, Lbxf;

    .line 519
    .line 520
    iget-object v2, v2, Lbxf;->c:Lbxj;

    .line 521
    .line 522
    invoke-virtual {v2, v0}, Lbxj;->e(Ljava/lang/Throwable;)V

    .line 523
    .line 524
    .line 525
    :cond_14
    monitor-exit v3
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_6

    .line 526
    invoke-virtual {v1}, Lbxq;->a()V

    .line 527
    .line 528
    .line 529
    :goto_9
    return-void

    .line 530
    :goto_a
    :try_start_15
    monitor-exit v3
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_6

    .line 531
    throw v0

    .line 532
    :catchall_6
    move-exception v0

    .line 533
    goto :goto_a

    .line 534
    :goto_b
    :try_start_16
    monitor-exit v2
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_7

    .line 535
    throw v0

    .line 536
    :catchall_7
    move-exception v0

    .line 537
    goto :goto_b
.end method
