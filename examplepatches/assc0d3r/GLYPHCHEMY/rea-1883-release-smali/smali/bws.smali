.class public final Lbws;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Landroid/os/Handler;

.field public c:Landroid/os/HandlerThread;

.field public d:Lbwt;

.field e:Ladxy;

.field private final f:Landroid/content/Context;

.field private final g:Lbma;

.field private h:Landroid/database/ContentObserver;

.field private i:Ljava/lang/Runnable;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lbma;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbws;->a:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz p2, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Lbws;->f:Landroid/content/Context;

    .line 18
    .line 19
    iput-object p2, p0, Lbws;->g:Lbma;

    .line 20
    .line 21
    return-void

    .line 22
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 23
    .line 24
    const-string p1, "FontRequest cannot be null"

    .line 25
    .line 26
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method private final b()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lbws;->e:Ladxy;

    .line 3
    .line 4
    iget-object v1, p0, Lbws;->h:Landroid/database/ContentObserver;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v2, p0, Lbws;->f:Landroid/content/Context;

    .line 9
    .line 10
    invoke-virtual {v2}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v2, v1}, Landroid/content/ContentResolver;->unregisterContentObserver(Landroid/database/ContentObserver;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lbws;->h:Landroid/database/ContentObserver;

    .line 18
    .line 19
    :cond_0
    iget-object v1, p0, Lbws;->a:Ljava/lang/Object;

    .line 20
    .line 21
    monitor-enter v1

    .line 22
    :try_start_0
    iget-object v2, p0, Lbws;->b:Landroid/os/Handler;

    .line 23
    .line 24
    iget-object v3, p0, Lbws;->i:Ljava/lang/Runnable;

    .line 25
    .line 26
    invoke-virtual {v2, v3}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 27
    .line 28
    .line 29
    iget-object v2, p0, Lbws;->c:Landroid/os/HandlerThread;

    .line 30
    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    invoke-virtual {v2}, Landroid/os/HandlerThread;->quit()Z

    .line 34
    .line 35
    .line 36
    :cond_1
    iput-object v0, p0, Lbws;->b:Landroid/os/Handler;

    .line 37
    .line 38
    iput-object v0, p0, Lbws;->c:Landroid/os/HandlerThread;

    .line 39
    .line 40
    monitor-exit v1

    .line 41
    return-void

    .line 42
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    throw p0

    .line 44
    :catchall_0
    move-exception p0

    .line 45
    goto :goto_0
.end method


# virtual methods
.method public final a()V
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "fetchFonts result is not OK. ("

    .line 4
    .line 5
    iget-object v2, v1, Lbws;->e:Ladxy;

    .line 6
    .line 7
    if-eqz v2, :cond_13

    .line 8
    .line 9
    :try_start_0
    iget-object v2, v1, Lbws;->f:Landroid/content/Context;

    .line 10
    .line 11
    iget-object v3, v1, Lbws;->g:Lbma;

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    new-array v5, v4, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v6, 0x0

    .line 17
    aput-object v3, v5, v6

    .line 18
    .line 19
    invoke-static {v5}, Lrfl;->aa([Ljava/lang/Object;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {v2, v3}, Lblz;->c(Landroid/content/Context;Ljava/util/List;)Lbmf;

    .line 24
    .line 25
    .line 26
    move-result-object v2
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 27
    :try_start_1
    iget v3, v2, Lbmf;->a:I

    .line 28
    .line 29
    if-nez v3, :cond_12

    .line 30
    .line 31
    invoke-virtual {v2}, Lbmf;->a()[Lbmg;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    if-eqz v2, :cond_11

    .line 36
    .line 37
    array-length v3, v2

    .line 38
    if-eqz v3, :cond_11

    .line 39
    .line 40
    aget-object v2, v2, v6

    .line 41
    .line 42
    iget v3, v2, Lbmg;->f:I

    .line 43
    .line 44
    const/4 v5, 0x2

    .line 45
    const/4 v7, 0x0

    .line 46
    if-ne v3, v5, :cond_6

    .line 47
    .line 48
    iget-object v3, v1, Lbws;->a:Ljava/lang/Object;

    .line 49
    .line 50
    monitor-enter v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 51
    :try_start_2
    iget-object v10, v1, Lbws;->d:Lbwt;

    .line 52
    .line 53
    if-eqz v10, :cond_4

    .line 54
    .line 55
    iget-wide v11, v10, Lbwt;->b:J

    .line 56
    .line 57
    const-wide/16 v13, 0x0

    .line 58
    .line 59
    cmp-long v11, v11, v13

    .line 60
    .line 61
    if-nez v11, :cond_0

    .line 62
    .line 63
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 64
    .line 65
    .line 66
    move-result-wide v11

    .line 67
    iput-wide v11, v10, Lbwt;->b:J

    .line 68
    .line 69
    move-wide v8, v13

    .line 70
    move-wide/from16 v17, v8

    .line 71
    .line 72
    const-wide/16 v15, -0x1

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 76
    .line 77
    .line 78
    move-result-wide v11

    .line 79
    const-wide/16 v15, -0x1

    .line 80
    .line 81
    iget-wide v8, v10, Lbwt;->b:J

    .line 82
    .line 83
    sub-long/2addr v11, v8

    .line 84
    iget-wide v8, v10, Lbwt;->a:J

    .line 85
    .line 86
    cmp-long v10, v11, v8

    .line 87
    .line 88
    if-lez v10, :cond_1

    .line 89
    .line 90
    move-wide/from16 v17, v13

    .line 91
    .line 92
    move-wide v8, v15

    .line 93
    goto :goto_0

    .line 94
    :cond_1
    move-wide/from16 v17, v13

    .line 95
    .line 96
    const-wide/16 v13, 0x3e8

    .line 97
    .line 98
    invoke-static {v11, v12, v13, v14}, Ljava/lang/Math;->max(JJ)J

    .line 99
    .line 100
    .line 101
    move-result-wide v13

    .line 102
    sub-long/2addr v8, v11

    .line 103
    invoke-static {v13, v14, v8, v9}, Ljava/lang/Math;->min(JJ)J

    .line 104
    .line 105
    .line 106
    move-result-wide v8

    .line 107
    :goto_0
    cmp-long v10, v8, v17

    .line 108
    .line 109
    if-ltz v10, :cond_5

    .line 110
    .line 111
    iget-object v0, v2, Lbmg;->a:Landroid/net/Uri;

    .line 112
    .line 113
    monitor-enter v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 114
    :try_start_3
    iget-object v2, v1, Lbws;->h:Landroid/database/ContentObserver;

    .line 115
    .line 116
    if-nez v2, :cond_2

    .line 117
    .line 118
    new-instance v2, Lbwr;

    .line 119
    .line 120
    iget-object v4, v1, Lbws;->b:Landroid/os/Handler;

    .line 121
    .line 122
    invoke-direct {v2, v1, v4}, Lbwr;-><init>(Lbws;Landroid/os/Handler;)V

    .line 123
    .line 124
    .line 125
    iput-object v2, v1, Lbws;->h:Landroid/database/ContentObserver;

    .line 126
    .line 127
    iget-object v4, v1, Lbws;->f:Landroid/content/Context;

    .line 128
    .line 129
    invoke-virtual {v4}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    invoke-virtual {v4, v0, v6, v2}, Landroid/content/ContentResolver;->registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V

    .line 134
    .line 135
    .line 136
    :cond_2
    iget-object v0, v1, Lbws;->i:Ljava/lang/Runnable;

    .line 137
    .line 138
    if-nez v0, :cond_3

    .line 139
    .line 140
    new-instance v0, Lawn;

    .line 141
    .line 142
    const/16 v2, 0x12

    .line 143
    .line 144
    invoke-direct {v0, v1, v2, v7}, Lawn;-><init>(Ljava/lang/Object;I[B)V

    .line 145
    .line 146
    .line 147
    iput-object v0, v1, Lbws;->i:Ljava/lang/Runnable;

    .line 148
    .line 149
    :cond_3
    iget-object v0, v1, Lbws;->b:Landroid/os/Handler;

    .line 150
    .line 151
    iget-object v2, v1, Lbws;->i:Ljava/lang/Runnable;

    .line 152
    .line 153
    invoke-virtual {v0, v2, v8, v9}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 154
    .line 155
    .line 156
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 157
    :try_start_4
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 158
    return-void

    .line 159
    :goto_1
    :try_start_5
    monitor-exit v3
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 160
    :try_start_6
    throw v0

    .line 161
    :catchall_0
    move-exception v0

    .line 162
    goto :goto_1

    .line 163
    :cond_4
    const-wide/16 v15, -0x1

    .line 164
    .line 165
    :cond_5
    monitor-exit v3

    .line 166
    move v3, v5

    .line 167
    goto :goto_3

    .line 168
    :goto_2
    monitor-exit v3
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 169
    :try_start_7
    throw v0

    .line 170
    :catchall_1
    move-exception v0

    .line 171
    goto :goto_2

    .line 172
    :cond_6
    const-wide/16 v15, -0x1

    .line 173
    .line 174
    :goto_3
    if-nez v3, :cond_10

    .line 175
    .line 176
    iget-object v0, v1, Lbws;->f:Landroid/content/Context;

    .line 177
    .line 178
    new-array v3, v4, [Lbmg;

    .line 179
    .line 180
    aput-object v2, v3, v6

    .line 181
    .line 182
    invoke-static {v0, v3, v6}, Lblc;->e(Landroid/content/Context;[Lbmg;I)Landroid/graphics/Typeface;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    iget-object v2, v2, Lbmg;->a:Landroid/net/Uri;

    .line 187
    .line 188
    invoke-static {v0, v2}, Lbou;->w(Landroid/content/Context;Landroid/net/Uri;)Ljava/nio/ByteBuffer;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    if-eqz v0, :cond_f

    .line 193
    .line 194
    iget-object v2, v1, Lbws;->e:Ladxy;

    .line 195
    .line 196
    new-instance v5, Lbwv;

    .line 197
    .line 198
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->duplicate()Ljava/nio/ByteBuffer;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    sget-object v8, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 203
    .line 204
    invoke-virtual {v0, v8}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 205
    .line 206
    .line 207
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 208
    .line 209
    .line 210
    move-result v8

    .line 211
    int-to-long v8, v8

    .line 212
    const-wide v10, 0xffffffffL

    .line 213
    .line 214
    .line 215
    .line 216
    .line 217
    and-long/2addr v8, v10

    .line 218
    const-wide/32 v12, 0x10000

    .line 219
    .line 220
    .line 221
    cmp-long v12, v8, v12

    .line 222
    .line 223
    if-eqz v12, :cond_7

    .line 224
    .line 225
    const-wide/32 v12, 0x4f54544f

    .line 226
    .line 227
    .line 228
    cmp-long v8, v8, v12

    .line 229
    .line 230
    if-eqz v8, :cond_7

    .line 231
    .line 232
    new-instance v0, Ljava/io/IOException;

    .line 233
    .line 234
    const-string v2, "Cannot read metadata."

    .line 235
    .line 236
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    throw v0

    .line 240
    :cond_7
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getShort()S

    .line 241
    .line 242
    .line 243
    move-result v8

    .line 244
    int-to-char v8, v8

    .line 245
    const/16 v9, 0x64

    .line 246
    .line 247
    if-gt v8, v9, :cond_e

    .line 248
    .line 249
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 250
    .line 251
    .line 252
    move-result v9

    .line 253
    add-int/lit8 v9, v9, 0x6

    .line 254
    .line 255
    invoke-virtual {v0, v9}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 256
    .line 257
    .line 258
    move v9, v6

    .line 259
    :goto_4
    if-ge v9, v8, :cond_8

    .line 260
    .line 261
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 262
    .line 263
    .line 264
    move-result v12

    .line 265
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 266
    .line 267
    .line 268
    move-result v13

    .line 269
    add-int/lit8 v13, v13, 0x4

    .line 270
    .line 271
    invoke-virtual {v0, v13}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 272
    .line 273
    .line 274
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 275
    .line 276
    .line 277
    move-result v13

    .line 278
    int-to-long v13, v13

    .line 279
    and-long/2addr v13, v10

    .line 280
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 281
    .line 282
    .line 283
    move-result v17

    .line 284
    add-int/lit8 v6, v17, 0x4

    .line 285
    .line 286
    invoke-virtual {v0, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 287
    .line 288
    .line 289
    const v6, 0x6d657461

    .line 290
    .line 291
    .line 292
    if-eq v12, v6, :cond_9

    .line 293
    .line 294
    add-int/lit8 v9, v9, 0x1

    .line 295
    .line 296
    goto :goto_4

    .line 297
    :cond_8
    move-wide v13, v15

    .line 298
    :cond_9
    cmp-long v6, v13, v15

    .line 299
    .line 300
    if-eqz v6, :cond_d

    .line 301
    .line 302
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 303
    .line 304
    .line 305
    move-result v6

    .line 306
    int-to-long v8, v6

    .line 307
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 308
    .line 309
    .line 310
    move-result v6

    .line 311
    sub-long v8, v13, v8

    .line 312
    .line 313
    long-to-int v8, v8

    .line 314
    add-int/2addr v6, v8

    .line 315
    invoke-virtual {v0, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 316
    .line 317
    .line 318
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 319
    .line 320
    .line 321
    move-result v6

    .line 322
    add-int/lit8 v6, v6, 0xc

    .line 323
    .line 324
    invoke-virtual {v0, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 325
    .line 326
    .line 327
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 328
    .line 329
    .line 330
    move-result v6

    .line 331
    int-to-long v8, v6

    .line 332
    and-long/2addr v8, v10

    .line 333
    const-wide/16 v15, 0x64

    .line 334
    .line 335
    cmp-long v6, v8, v15

    .line 336
    .line 337
    if-gtz v6, :cond_c

    .line 338
    .line 339
    move-wide v15, v10

    .line 340
    const/4 v6, 0x0

    .line 341
    :goto_5
    int-to-long v10, v6

    .line 342
    cmp-long v10, v10, v8

    .line 343
    .line 344
    if-gez v10, :cond_d

    .line 345
    .line 346
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 347
    .line 348
    .line 349
    move-result v10

    .line 350
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 351
    .line 352
    .line 353
    move-result v11

    .line 354
    int-to-long v11, v11

    .line 355
    and-long/2addr v11, v15

    .line 356
    move-wide/from16 v17, v15

    .line 357
    .line 358
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 359
    .line 360
    .line 361
    move-result v15

    .line 362
    move-wide/from16 v19, v8

    .line 363
    .line 364
    int-to-long v7, v15

    .line 365
    and-long v7, v7, v17

    .line 366
    .line 367
    const v9, 0x456d6a69

    .line 368
    .line 369
    .line 370
    if-eq v10, v9, :cond_a

    .line 371
    .line 372
    const v9, 0x656d6a69

    .line 373
    .line 374
    .line 375
    if-eq v10, v9, :cond_a

    .line 376
    .line 377
    add-int/lit8 v6, v6, 0x1

    .line 378
    .line 379
    move-wide/from16 v15, v17

    .line 380
    .line 381
    move-wide/from16 v8, v19

    .line 382
    .line 383
    goto :goto_5

    .line 384
    :cond_a
    add-long/2addr v11, v13

    .line 385
    const-wide/32 v9, 0xa00000

    .line 386
    .line 387
    .line 388
    cmp-long v6, v7, v9

    .line 389
    .line 390
    if-gtz v6, :cond_b

    .line 391
    .line 392
    long-to-int v6, v11

    .line 393
    invoke-virtual {v0, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 394
    .line 395
    .line 396
    new-instance v6, Lcmo;

    .line 397
    .line 398
    invoke-direct {v6}, Lcmo;-><init>()V

    .line 399
    .line 400
    .line 401
    sget-object v7, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 402
    .line 403
    invoke-virtual {v0, v7}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 404
    .line 405
    .line 406
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 407
    .line 408
    .line 409
    move-result v7

    .line 410
    invoke-virtual {v0, v7}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 411
    .line 412
    .line 413
    move-result v7

    .line 414
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 415
    .line 416
    .line 417
    move-result v8

    .line 418
    add-int/2addr v7, v8

    .line 419
    invoke-virtual {v6, v7, v0}, Lcmo;->d(ILjava/nio/ByteBuffer;)V

    .line 420
    .line 421
    .line 422
    invoke-direct {v5, v3, v6}, Lbwv;-><init>(Landroid/graphics/Typeface;Lcmo;)V

    .line 423
    .line 424
    .line 425
    iget-object v0, v2, Ladxy;->a:Ljava/lang/Object;

    .line 426
    .line 427
    move-object v2, v0

    .line 428
    check-cast v2, Lbwh;

    .line 429
    .line 430
    iput-object v5, v2, Lbwh;->a:Lbwv;

    .line 431
    .line 432
    new-instance v2, Ljcv;

    .line 433
    .line 434
    move-object v3, v0

    .line 435
    check-cast v3, Lbwh;

    .line 436
    .line 437
    iget-object v3, v3, Lbwh;->a:Lbwv;

    .line 438
    .line 439
    move-object v5, v0

    .line 440
    check-cast v5, Lbwh;

    .line 441
    .line 442
    iget-object v5, v5, Lbwh;->b:Lbwl;

    .line 443
    .line 444
    iget-object v6, v5, Lbwl;->i:Lbwj;

    .line 445
    .line 446
    const/4 v7, 0x0

    .line 447
    invoke-direct {v2, v3, v6, v7}, Ljcv;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 448
    .line 449
    .line 450
    check-cast v0, Lbwh;

    .line 451
    .line 452
    iput-object v2, v0, Lbwh;->c:Ljcv;

    .line 453
    .line 454
    new-instance v0, Ljava/util/ArrayList;

    .line 455
    .line 456
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 457
    .line 458
    .line 459
    iget-object v2, v5, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 460
    .line 461
    invoke-interface {v2}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 462
    .line 463
    .line 464
    move-result-object v2

    .line 465
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->lock()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 466
    .line 467
    .line 468
    :try_start_8
    iput v4, v5, Lbwl;->e:I

    .line 469
    .line 470
    iget-object v2, v5, Lbwl;->d:Ljava/util/Set;

    .line 471
    .line 472
    invoke-interface {v0, v2}, Ljava/util/Collection;->addAll(Ljava/util/Collection;)Z

    .line 473
    .line 474
    .line 475
    invoke-interface {v2}, Ljava/util/Set;->clear()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 476
    .line 477
    .line 478
    :try_start_9
    iget-object v2, v5, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 479
    .line 480
    invoke-interface {v2}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 481
    .line 482
    .line 483
    move-result-object v2

    .line 484
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 485
    .line 486
    .line 487
    iget-object v2, v5, Lbwl;->f:Landroid/os/Handler;

    .line 488
    .line 489
    new-instance v3, Lbwk;

    .line 490
    .line 491
    iget v4, v5, Lbwl;->e:I

    .line 492
    .line 493
    const/4 v7, 0x0

    .line 494
    invoke-direct {v3, v0, v4, v7}, Lbwk;-><init>(Ljava/util/Collection;ILjava/lang/Throwable;)V

    .line 495
    .line 496
    .line 497
    invoke-virtual {v2, v3}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 498
    .line 499
    .line 500
    invoke-direct {v1}, Lbws;->b()V

    .line 501
    .line 502
    .line 503
    goto :goto_6

    .line 504
    :catchall_2
    move-exception v0

    .line 505
    iget-object v2, v5, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 506
    .line 507
    invoke-interface {v2}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 508
    .line 509
    .line 510
    move-result-object v2

    .line 511
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 512
    .line 513
    .line 514
    throw v0

    .line 515
    :cond_b
    new-instance v0, Ljava/io/IOException;

    .line 516
    .line 517
    const-string v2, "Metadata length is too large."

    .line 518
    .line 519
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 520
    .line 521
    .line 522
    throw v0

    .line 523
    :cond_c
    new-instance v0, Ljava/io/IOException;

    .line 524
    .line 525
    const-string v2, "Cannot read metadata."

    .line 526
    .line 527
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    throw v0

    .line 531
    :cond_d
    new-instance v0, Ljava/io/IOException;

    .line 532
    .line 533
    const-string v2, "Cannot read metadata."

    .line 534
    .line 535
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 536
    .line 537
    .line 538
    throw v0

    .line 539
    :cond_e
    new-instance v0, Ljava/io/IOException;

    .line 540
    .line 541
    const-string v2, "Cannot read metadata."

    .line 542
    .line 543
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 544
    .line 545
    .line 546
    throw v0

    .line 547
    :cond_f
    new-instance v0, Ljava/lang/RuntimeException;

    .line 548
    .line 549
    const-string v2, "Unable to open file."

    .line 550
    .line 551
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    throw v0

    .line 555
    :cond_10
    new-instance v2, Ljava/lang/RuntimeException;

    .line 556
    .line 557
    new-instance v4, Ljava/lang/StringBuilder;

    .line 558
    .line 559
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 560
    .line 561
    .line 562
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 563
    .line 564
    .line 565
    const/16 v0, 0x29

    .line 566
    .line 567
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 568
    .line 569
    .line 570
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    invoke-direct {v2, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 575
    .line 576
    .line 577
    throw v2

    .line 578
    :cond_11
    new-instance v0, Ljava/lang/RuntimeException;

    .line 579
    .line 580
    const-string v2, "fetchFonts failed (empty result)"

    .line 581
    .line 582
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    throw v0

    .line 586
    :cond_12
    new-instance v0, Ljava/lang/RuntimeException;

    .line 587
    .line 588
    const-string v2, "fetchFonts failed (1)"

    .line 589
    .line 590
    invoke-direct {v0, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 591
    .line 592
    .line 593
    throw v0

    .line 594
    :catch_0
    move-exception v0

    .line 595
    new-instance v2, Ljava/lang/RuntimeException;

    .line 596
    .line 597
    const-string v3, "provider not found"

    .line 598
    .line 599
    invoke-direct {v2, v3, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 600
    .line 601
    .line 602
    throw v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 603
    :catchall_3
    move-exception v0

    .line 604
    iget-object v2, v1, Lbws;->e:Ladxy;

    .line 605
    .line 606
    iget-object v2, v2, Ladxy;->a:Ljava/lang/Object;

    .line 607
    .line 608
    check-cast v2, Lbwh;

    .line 609
    .line 610
    iget-object v2, v2, Lbwh;->b:Lbwl;

    .line 611
    .line 612
    invoke-virtual {v2, v0}, Lbwl;->d(Ljava/lang/Throwable;)V

    .line 613
    .line 614
    .line 615
    invoke-direct {v1}, Lbws;->b()V

    .line 616
    .line 617
    .line 618
    :cond_13
    :goto_6
    return-void
.end method
