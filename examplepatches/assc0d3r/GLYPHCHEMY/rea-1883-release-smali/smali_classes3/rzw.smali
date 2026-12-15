.class public final Lrzw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# instance fields
.field private final a:Landroid/content/Context;

.field private b:Ljava/lang/String;

.field private c:[B

.field private d:[B

.field private e:Lsbo;

.field private f:Z

.field private final g:Lscn;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lscn;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    new-array v1, v0, [B

    .line 6
    .line 7
    iput-object v1, p0, Lrzw;->c:[B

    .line 8
    .line 9
    new-array v1, v0, [B

    .line 10
    .line 11
    iput-object v1, p0, Lrzw;->d:[B

    .line 12
    .line 13
    iput-boolean v0, p0, Lrzw;->f:Z

    .line 14
    .line 15
    iput-object p1, p0, Lrzw;->a:Landroid/content/Context;

    .line 16
    .line 17
    iput-object p2, p0, Lrzw;->g:Lscn;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lrzw;->e:Lsbo;

    .line 4
    .line 5
    iget-object v2, v0, Lrzw;->b:Ljava/lang/String;

    .line 6
    .line 7
    iget-boolean v3, v0, Lrzw;->f:Z

    .line 8
    .line 9
    if-nez v3, :cond_11

    .line 10
    .line 11
    if-eqz v1, :cond_11

    .line 12
    .line 13
    if-eqz v2, :cond_11

    .line 14
    .line 15
    iget-object v3, v0, Lrzw;->a:Landroid/content/Context;

    .line 16
    .line 17
    if-eqz v3, :cond_11

    .line 18
    .line 19
    const/4 v4, 0x1

    .line 20
    iput-boolean v4, v0, Lrzw;->f:Z

    .line 21
    .line 22
    iget-object v5, v0, Lrzw;->c:[B

    .line 23
    .line 24
    iget-object v0, v0, Lrzw;->d:[B

    .line 25
    .line 26
    invoke-static {v5, v0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->j([B[B)Lzno;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    iget-object v5, v1, Lsbo;->b:Lwyx;

    .line 31
    .line 32
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    if-nez v6, :cond_f

    .line 37
    .line 38
    const-string v6, "activity"

    .line 39
    .line 40
    invoke-virtual {v3, v6}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    check-cast v6, Landroid/app/ActivityManager;

    .line 45
    .line 46
    const-wide/16 v9, 0x0

    .line 47
    .line 48
    if-eqz v6, :cond_0

    .line 49
    .line 50
    new-instance v11, Landroid/app/ActivityManager$MemoryInfo;

    .line 51
    .line 52
    invoke-direct {v11}, Landroid/app/ActivityManager$MemoryInfo;-><init>()V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v6, v11}, Landroid/app/ActivityManager;->getMemoryInfo(Landroid/app/ActivityManager$MemoryInfo;)V

    .line 56
    .line 57
    .line 58
    iget-wide v11, v11, Landroid/app/ActivityManager$MemoryInfo;->totalMem:J

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    move-wide v11, v9

    .line 62
    :goto_0
    sget-object v6, Lzis;->a:Lzis;

    .line 63
    .line 64
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    sget-object v13, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 69
    .line 70
    invoke-virtual {v6}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v14, v6, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v14, Lzis;

    .line 76
    .line 77
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iget v15, v14, Lzis;->b:I

    .line 81
    .line 82
    or-int/2addr v15, v4

    .line 83
    iput v15, v14, Lzis;->b:I

    .line 84
    .line 85
    iput-object v13, v14, Lzis;->c:Ljava/lang/String;

    .line 86
    .line 87
    sget-object v13, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 88
    .line 89
    invoke-virtual {v6}, Laawz;->O()V

    .line 90
    .line 91
    .line 92
    iget-object v14, v6, Laawz;->b:Laaxe;

    .line 93
    .line 94
    check-cast v14, Lzis;

    .line 95
    .line 96
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    iget v15, v14, Lzis;->b:I

    .line 100
    .line 101
    move/from16 v16, v4

    .line 102
    .line 103
    const/4 v4, 0x2

    .line 104
    or-int/2addr v15, v4

    .line 105
    iput v15, v14, Lzis;->b:I

    .line 106
    .line 107
    iput-object v13, v14, Lzis;->d:Ljava/lang/String;

    .line 108
    .line 109
    invoke-virtual {v6}, Laawz;->O()V

    .line 110
    .line 111
    .line 112
    iget-object v13, v6, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast v13, Lzis;

    .line 115
    .line 116
    iget v14, v13, Lzis;->b:I

    .line 117
    .line 118
    or-int/lit8 v14, v14, 0x4

    .line 119
    .line 120
    iput v14, v13, Lzis;->b:I

    .line 121
    .line 122
    iput-wide v11, v13, Lzis;->e:J

    .line 123
    .line 124
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    check-cast v6, Lzis;

    .line 129
    .line 130
    sget-object v11, Lzmg;->a:Lzmg;

    .line 131
    .line 132
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 133
    .line 134
    .line 135
    move-result-object v11

    .line 136
    invoke-virtual {v11}, Laawz;->O()V

    .line 137
    .line 138
    .line 139
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 140
    .line 141
    check-cast v12, Lzmg;

    .line 142
    .line 143
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    iget v13, v12, Lzmg;->b:I

    .line 147
    .line 148
    or-int/lit8 v13, v13, 0x1

    .line 149
    .line 150
    iput v13, v12, Lzmg;->b:I

    .line 151
    .line 152
    iput-object v2, v12, Lzmg;->c:Ljava/lang/String;

    .line 153
    .line 154
    iget-object v0, v0, Lzno;->d:Lzir;

    .line 155
    .line 156
    if-nez v0, :cond_1

    .line 157
    .line 158
    sget-object v0, Lzir;->a:Lzir;

    .line 159
    .line 160
    :cond_1
    invoke-virtual {v11}, Laawz;->O()V

    .line 161
    .line 162
    .line 163
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 164
    .line 165
    check-cast v12, Lzmg;

    .line 166
    .line 167
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    iput-object v0, v12, Lzmg;->d:Lzir;

    .line 171
    .line 172
    iget v0, v12, Lzmg;->b:I

    .line 173
    .line 174
    or-int/2addr v0, v4

    .line 175
    iput v0, v12, Lzmg;->b:I

    .line 176
    .line 177
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    check-cast v0, Lzmg;

    .line 182
    .line 183
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->g(Lzmg;)Lzmh;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    iget-wide v11, v0, Lzmh;->e:J

    .line 188
    .line 189
    cmp-long v9, v11, v9

    .line 190
    .line 191
    const-string v10, "materializeSessionSnapshot"

    .line 192
    .line 193
    const-string v13, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2"

    .line 194
    .line 195
    const-string v14, "NebulaeMaterializerV2.java"

    .line 196
    .line 197
    if-nez v9, :cond_2

    .line 198
    .line 199
    sget-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->a:Lxhg;

    .line 200
    .line 201
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    check-cast v0, Lxhd;

    .line 206
    .line 207
    const/16 v1, 0x417

    .line 208
    .line 209
    invoke-interface {v0, v13, v10, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    check-cast v0, Lxhd;

    .line 214
    .line 215
    const-string v1, "Failed to create native materializer for in-memory snapshot."

    .line 216
    .line 217
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    goto/16 :goto_4

    .line 221
    .line 222
    :cond_2
    new-instance v9, Laaxn;

    .line 223
    .line 224
    iget-object v15, v0, Lzmh;->f:Laaxl;

    .line 225
    .line 226
    sget-object v8, Lzmh;->a:Laaxm;

    .line 227
    .line 228
    invoke-direct {v9, v15, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 229
    .line 230
    .line 231
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 232
    .line 233
    .line 234
    move-result v8

    .line 235
    if-nez v8, :cond_8

    .line 236
    .line 237
    sget-object v8, Lzmj;->a:Lzmj;

    .line 238
    .line 239
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    invoke-virtual {v8}, Laawz;->O()V

    .line 244
    .line 245
    .line 246
    iget-object v15, v8, Laawz;->b:Laaxe;

    .line 247
    .line 248
    check-cast v15, Lzmj;

    .line 249
    .line 250
    iget v7, v15, Lzmj;->b:I

    .line 251
    .line 252
    or-int/lit8 v7, v7, 0x1

    .line 253
    .line 254
    iput v7, v15, Lzmj;->b:I

    .line 255
    .line 256
    iput-wide v11, v15, Lzmj;->c:J

    .line 257
    .line 258
    sget-object v7, Lzmi;->b:Lzmi;

    .line 259
    .line 260
    invoke-interface {v9, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 261
    .line 262
    .line 263
    move-result v7

    .line 264
    if-eqz v7, :cond_3

    .line 265
    .line 266
    invoke-virtual {v8}, Laawz;->O()V

    .line 267
    .line 268
    .line 269
    iget-object v7, v8, Laawz;->b:Laaxe;

    .line 270
    .line 271
    check-cast v7, Lzmj;

    .line 272
    .line 273
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    iput-object v6, v7, Lzmj;->d:Lzis;

    .line 277
    .line 278
    iget v6, v7, Lzmj;->b:I

    .line 279
    .line 280
    or-int/2addr v6, v4

    .line 281
    iput v6, v7, Lzmj;->b:I

    .line 282
    .line 283
    :cond_3
    sget-object v6, Lzmi;->e:Lzmi;

    .line 284
    .line 285
    invoke-interface {v9, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 286
    .line 287
    .line 288
    move-result v6

    .line 289
    if-eqz v6, :cond_4

    .line 290
    .line 291
    invoke-virtual {v3}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 292
    .line 293
    .line 294
    move-result-object v6

    .line 295
    invoke-virtual {v6}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 296
    .line 297
    .line 298
    move-result-object v6

    .line 299
    invoke-virtual {v8}, Laawz;->O()V

    .line 300
    .line 301
    .line 302
    iget-object v7, v8, Laawz;->b:Laaxe;

    .line 303
    .line 304
    check-cast v7, Lzmj;

    .line 305
    .line 306
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    iget v15, v7, Lzmj;->b:I

    .line 310
    .line 311
    or-int/lit8 v15, v15, 0x8

    .line 312
    .line 313
    iput v15, v7, Lzmj;->b:I

    .line 314
    .line 315
    iput-object v6, v7, Lzmj;->g:Ljava/lang/String;

    .line 316
    .line 317
    :cond_4
    sget-object v6, Lzmi;->f:Lzmi;

    .line 318
    .line 319
    invoke-interface {v9, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    move-result v6

    .line 323
    if-eqz v6, :cond_5

    .line 324
    .line 325
    invoke-virtual {v3}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 326
    .line 327
    .line 328
    move-result-object v3

    .line 329
    invoke-static {v3, v2}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->k(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    sget-object v3, Lskp;->b:Lskp;

    .line 334
    .line 335
    invoke-virtual {v3, v2}, Lskp;->g(Ljava/io/File;)Z

    .line 336
    .line 337
    .line 338
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object v2

    .line 342
    invoke-virtual {v8}, Laawz;->O()V

    .line 343
    .line 344
    .line 345
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 346
    .line 347
    check-cast v3, Lzmj;

    .line 348
    .line 349
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    iget v6, v3, Lzmj;->b:I

    .line 353
    .line 354
    or-int/lit8 v6, v6, 0x10

    .line 355
    .line 356
    iput v6, v3, Lzmj;->b:I

    .line 357
    .line 358
    iput-object v2, v3, Lzmj;->h:Ljava/lang/String;

    .line 359
    .line 360
    :cond_5
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 361
    .line 362
    .line 363
    move-result-object v2

    .line 364
    check-cast v2, Lzmj;

    .line 365
    .line 366
    invoke-static {v2}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->h(Lzmj;)Lzmk;

    .line 367
    .line 368
    .line 369
    move-result-object v2

    .line 370
    iget v3, v2, Lzmk;->b:I

    .line 371
    .line 372
    invoke-static {v3}, La;->aC(I)I

    .line 373
    .line 374
    .line 375
    move-result v3

    .line 376
    if-eqz v3, :cond_6

    .line 377
    .line 378
    if-eq v3, v4, :cond_8

    .line 379
    .line 380
    :cond_6
    sget-object v3, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->a:Lxhg;

    .line 381
    .line 382
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object v3

    .line 386
    check-cast v3, Lxhd;

    .line 387
    .line 388
    const/16 v6, 0x42d

    .line 389
    .line 390
    invoke-interface {v3, v13, v10, v6, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object v3

    .line 394
    check-cast v3, Lxhd;

    .line 395
    .line 396
    iget v2, v2, Lzmk;->b:I

    .line 397
    .line 398
    invoke-static {v2}, La;->aC(I)I

    .line 399
    .line 400
    .line 401
    move-result v2

    .line 402
    if-nez v2, :cond_7

    .line 403
    .line 404
    move/from16 v2, v16

    .line 405
    .line 406
    :cond_7
    add-int/lit8 v2, v2, -0x1

    .line 407
    .line 408
    const-string v6, "Failed to initialize global materials for in-memory snapshot with status: %d"

    .line 409
    .line 410
    invoke-interface {v3, v6, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 411
    .line 412
    .line 413
    :cond_8
    new-instance v2, Laaxn;

    .line 414
    .line 415
    iget-object v0, v0, Lzmh;->g:Laaxl;

    .line 416
    .line 417
    sget-object v3, Lzmh;->b:Laaxm;

    .line 418
    .line 419
    invoke-direct {v2, v0, v3}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 420
    .line 421
    .line 422
    :try_start_0
    sget-object v0, Lzmm;->a:Lzmm;

    .line 423
    .line 424
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 425
    .line 426
    .line 427
    move-result-object v0

    .line 428
    invoke-virtual {v0}, Laawz;->O()V

    .line 429
    .line 430
    .line 431
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 432
    .line 433
    check-cast v3, Lzmm;

    .line 434
    .line 435
    iget v6, v3, Lzmm;->b:I

    .line 436
    .line 437
    or-int/lit8 v6, v6, 0x1

    .line 438
    .line 439
    iput v6, v3, Lzmm;->b:I

    .line 440
    .line 441
    iput-wide v11, v3, Lzmm;->c:J

    .line 442
    .line 443
    sget-object v3, Lzml;->b:Lzml;

    .line 444
    .line 445
    invoke-interface {v2, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 446
    .line 447
    .line 448
    move-result v3

    .line 449
    if-eqz v3, :cond_9

    .line 450
    .line 451
    const/4 v3, 0x0

    .line 452
    invoke-virtual {v5, v3}, Lwyx;->E(I)Lxfp;

    .line 453
    .line 454
    .line 455
    move-result-object v5

    .line 456
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 457
    .line 458
    .line 459
    move-result v3

    .line 460
    if-eqz v3, :cond_9

    .line 461
    .line 462
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v3

    .line 466
    check-cast v3, Lzhy;

    .line 467
    .line 468
    iget-object v3, v3, Lzhy;->b:Laawg;

    .line 469
    .line 470
    invoke-virtual {v0}, Laawz;->O()V

    .line 471
    .line 472
    .line 473
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 474
    .line 475
    check-cast v6, Lzmm;

    .line 476
    .line 477
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 478
    .line 479
    .line 480
    invoke-virtual {v6}, Lzmm;->b()V

    .line 481
    .line 482
    .line 483
    iget-object v6, v6, Lzmm;->d:Laaxu;

    .line 484
    .line 485
    invoke-interface {v6, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 486
    .line 487
    .line 488
    goto :goto_1

    .line 489
    :cond_9
    sget-object v3, Lzml;->c:Lzml;

    .line 490
    .line 491
    invoke-interface {v2, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    move-result v3

    .line 495
    if-eqz v3, :cond_b

    .line 496
    .line 497
    iget-object v3, v1, Lsbo;->c:Lzdi;

    .line 498
    .line 499
    if-eqz v3, :cond_a

    .line 500
    .line 501
    invoke-virtual {v3}, Laavp;->h()Laawg;

    .line 502
    .line 503
    .line 504
    move-result-object v3

    .line 505
    invoke-virtual {v0}, Laawz;->O()V

    .line 506
    .line 507
    .line 508
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 509
    .line 510
    check-cast v5, Lzmm;

    .line 511
    .line 512
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    iget v6, v5, Lzmm;->b:I

    .line 516
    .line 517
    or-int/2addr v6, v4

    .line 518
    iput v6, v5, Lzmm;->b:I

    .line 519
    .line 520
    iput-object v3, v5, Lzmm;->e:Laawg;

    .line 521
    .line 522
    goto :goto_2

    .line 523
    :cond_a
    sget-object v3, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->a:Lxhg;

    .line 524
    .line 525
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object v3

    .line 529
    check-cast v3, Lxhd;

    .line 530
    .line 531
    const/16 v5, 0x445

    .line 532
    .line 533
    invoke-interface {v3, v13, v10, v5, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 534
    .line 535
    .line 536
    move-result-object v3

    .line 537
    check-cast v3, Lxhd;

    .line 538
    .line 539
    const-string v5, "Keyboard layout not found in snapshot."

    .line 540
    .line 541
    invoke-interface {v3, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 542
    .line 543
    .line 544
    :cond_b
    :goto_2
    sget-object v3, Lzml;->e:Lzml;

    .line 545
    .line 546
    invoke-interface {v2, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 547
    .line 548
    .line 549
    move-result v2

    .line 550
    if-eqz v2, :cond_d

    .line 551
    .line 552
    iget-object v1, v1, Lsbo;->d:Lzkd;

    .line 553
    .line 554
    if-eqz v1, :cond_c

    .line 555
    .line 556
    invoke-virtual {v1}, Laavp;->h()Laawg;

    .line 557
    .line 558
    .line 559
    move-result-object v1

    .line 560
    invoke-virtual {v0}, Laawz;->O()V

    .line 561
    .line 562
    .line 563
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 564
    .line 565
    check-cast v2, Lzmm;

    .line 566
    .line 567
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 568
    .line 569
    .line 570
    iget v3, v2, Lzmm;->b:I

    .line 571
    .line 572
    or-int/lit8 v3, v3, 0x10

    .line 573
    .line 574
    iput v3, v2, Lzmm;->b:I

    .line 575
    .line 576
    iput-object v1, v2, Lzmm;->h:Laawg;

    .line 577
    .line 578
    goto :goto_3

    .line 579
    :cond_c
    sget-object v1, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->a:Lxhg;

    .line 580
    .line 581
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 582
    .line 583
    .line 584
    move-result-object v1

    .line 585
    check-cast v1, Lxhd;

    .line 586
    .line 587
    const/16 v2, 0x44f

    .line 588
    .line 589
    invoke-interface {v1, v13, v10, v2, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 590
    .line 591
    .line 592
    move-result-object v1

    .line 593
    check-cast v1, Lxhd;

    .line 594
    .line 595
    const-string v2, "Unified params not found in snapshot."

    .line 596
    .line 597
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 598
    .line 599
    .line 600
    :cond_d
    :goto_3
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 601
    .line 602
    .line 603
    move-result-object v0

    .line 604
    check-cast v0, Lzmm;

    .line 605
    .line 606
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->i(Lzmm;)Lzmn;

    .line 607
    .line 608
    .line 609
    move-result-object v0

    .line 610
    iget v1, v0, Lzmn;->b:I

    .line 611
    .line 612
    invoke-static {v1}, La;->aC(I)I

    .line 613
    .line 614
    .line 615
    move-result v1

    .line 616
    if-eqz v1, :cond_e

    .line 617
    .line 618
    if-ne v1, v4, :cond_e

    .line 619
    .line 620
    iget-object v1, v0, Lzmn;->c:Laaxu;

    .line 621
    .line 622
    invoke-interface {v1}, Laaxu;->size()I

    .line 623
    .line 624
    .line 625
    move-result v1

    .line 626
    if-lez v1, :cond_e

    .line 627
    .line 628
    iget-object v0, v0, Lzmn;->c:Laaxu;

    .line 629
    .line 630
    const/4 v3, 0x0

    .line 631
    invoke-interface {v0, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    check-cast v0, Laawg;

    .line 636
    .line 637
    invoke-static {}, Laawt;->a()Laawt;

    .line 638
    .line 639
    .line 640
    move-result-object v1

    .line 641
    sget-object v2, Laeip;->a:Laeip;

    .line 642
    .line 643
    invoke-static {v2, v0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 644
    .line 645
    .line 646
    move-result-object v0

    .line 647
    check-cast v0, Laeip;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 648
    .line 649
    invoke-static {v11, v12}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->deleteNativeMaterializerNative(J)V

    .line 650
    .line 651
    .line 652
    move-object v8, v0

    .line 653
    goto :goto_5

    .line 654
    :catch_0
    move-exception v0

    .line 655
    :try_start_1
    sget-object v1, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->a:Lxhg;

    .line 656
    .line 657
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 658
    .line 659
    .line 660
    move-result-object v1

    .line 661
    check-cast v1, Lxhd;

    .line 662
    .line 663
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 664
    .line 665
    .line 666
    move-result-object v0

    .line 667
    check-cast v0, Lxhd;

    .line 668
    .line 669
    const/16 v1, 0x45a

    .line 670
    .line 671
    invoke-interface {v0, v13, v10, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 672
    .line 673
    .line 674
    move-result-object v0

    .line 675
    check-cast v0, Lxhd;

    .line 676
    .line 677
    const-string v1, "Failed to parse in-memory materialized example."

    .line 678
    .line 679
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 680
    .line 681
    .line 682
    :cond_e
    invoke-static {v11, v12}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->deleteNativeMaterializerNative(J)V

    .line 683
    .line 684
    .line 685
    :cond_f
    :goto_4
    const/4 v8, 0x0

    .line 686
    :goto_5
    if-nez v8, :cond_10

    .line 687
    .line 688
    sget-object v0, Lxed;->a:Lwyx;

    .line 689
    .line 690
    goto :goto_6

    .line 691
    :cond_10
    new-instance v0, Lryf;

    .line 692
    .line 693
    const/4 v3, 0x0

    .line 694
    new-array v1, v3, [B

    .line 695
    .line 696
    invoke-virtual {v8}, Laavp;->j()[B

    .line 697
    .line 698
    .line 699
    move-result-object v2

    .line 700
    invoke-direct {v0, v1, v2}, Lryf;-><init>([B[B)V

    .line 701
    .line 702
    .line 703
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 704
    .line 705
    .line 706
    move-result-object v0

    .line 707
    goto :goto_6

    .line 708
    :catchall_0
    move-exception v0

    .line 709
    invoke-static {v11, v12}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->deleteNativeMaterializerNative(J)V

    .line 710
    .line 711
    .line 712
    throw v0

    .line 713
    :cond_11
    sget-object v0, Lxed;->a:Lwyx;

    .line 714
    .line 715
    :goto_6
    return-object v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    const-string p1, "SessionSnapshotStateReportMaterializer requires MaterializerStartOptions, but none were provided."

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final close()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lrzw;->e:Lsbo;

    .line 3
    .line 4
    iput-object v0, p0, Lrzw;->b:Ljava/lang/String;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    new-array v1, v0, [B

    .line 8
    .line 9
    iput-object v1, p0, Lrzw;->c:[B

    .line 10
    .line 11
    new-array v1, v0, [B

    .line 12
    .line 13
    iput-object v1, p0, Lrzw;->d:[B

    .line 14
    .line 15
    iput-boolean v0, p0, Lrzw;->f:Z

    .line 16
    .line 17
    return-void
.end method

.method public final synthetic d()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrzw;->b:Ljava/lang/String;

    .line 2
    .line 3
    iput-object p2, p0, Lrzw;->c:[B

    .line 4
    .line 5
    iput-object p3, p0, Lrzw;->d:[B

    .line 6
    .line 7
    iput-object p4, p0, Lrzw;->e:Lsbo;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-boolean p1, p0, Lrzw;->f:Z

    .line 11
    .line 12
    return-void
.end method
