.class public final synthetic Luct;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lucv;

.field public final synthetic b:Ltxx;

.field public final synthetic c:I

.field public final synthetic d:J

.field public final synthetic e:Ljava/lang/String;

.field public final synthetic f:Landroid/net/Uri;

.field public final synthetic g:Ljava/lang/String;

.field public final synthetic h:J

.field public final synthetic i:Ltxs;

.field public final synthetic j:I

.field public final synthetic k:Ljava/util/List;

.field public final synthetic l:Laavs;


# direct methods
.method public synthetic constructor <init>(Lucv;Ltxx;IJLjava/lang/String;Landroid/net/Uri;Ljava/lang/String;JLtxs;ILjava/util/List;Laavs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luct;->a:Lucv;

    .line 5
    .line 6
    iput-object p2, p0, Luct;->b:Ltxx;

    .line 7
    .line 8
    iput p3, p0, Luct;->c:I

    .line 9
    .line 10
    iput-wide p4, p0, Luct;->d:J

    .line 11
    .line 12
    iput-object p6, p0, Luct;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p7, p0, Luct;->f:Landroid/net/Uri;

    .line 15
    .line 16
    iput-object p8, p0, Luct;->g:Ljava/lang/String;

    .line 17
    .line 18
    iput-wide p9, p0, Luct;->h:J

    .line 19
    .line 20
    iput-object p11, p0, Luct;->i:Ltxs;

    .line 21
    .line 22
    iput p12, p0, Luct;->j:I

    .line 23
    .line 24
    iput-object p13, p0, Luct;->k:Ljava/util/List;

    .line 25
    .line 26
    iput-object p14, p0, Luct;->l:Laavs;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Ljava/lang/Void;

    .line 6
    .line 7
    iget-object v1, v0, Luct;->f:Landroid/net/Uri;

    .line 8
    .line 9
    iget-object v2, v0, Luct;->a:Lucv;

    .line 10
    .line 11
    iget-object v3, v0, Luct;->g:Ljava/lang/String;

    .line 12
    .line 13
    const-string v4, "http"

    .line 14
    .line 15
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    const/4 v5, 0x2

    .line 20
    if-eqz v4, :cond_0

    .line 21
    .line 22
    iget-object v4, v2, Lucv;->i:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {v4}, Ltxg;->f()Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-eqz v4, :cond_0

    .line 29
    .line 30
    const-string v4, "https"

    .line 31
    .line 32
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    if-nez v4, :cond_0

    .line 37
    .line 38
    const-string v0, "%s: File url = %s is not secure"

    .line 39
    .line 40
    const-string v1, "MddFileDownloader"

    .line 41
    .line 42
    invoke-static {v0, v1, v3}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    new-instance v0, Ltxc;

    .line 46
    .line 47
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 48
    .line 49
    .line 50
    iput v5, v0, Ltxc;->d:I

    .line 51
    .line 52
    sget-object v1, Ltxd;->s:Ltxd;

    .line 53
    .line 54
    iput-object v1, v0, Ltxc;->a:Ltxd;

    .line 55
    .line 56
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    new-instance v1, Lyco;

    .line 61
    .line 62
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 63
    .line 64
    .line 65
    return-object v1

    .line 66
    :cond_0
    const-wide/16 v6, 0x0

    .line 67
    .line 68
    :try_start_0
    iget-object v4, v2, Lucv;->b:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast v4, Lysr;

    .line 71
    .line 72
    invoke-virtual {v4, v1}, Lysr;->g(Landroid/net/Uri;)J

    .line 73
    .line 74
    .line 75
    move-result-wide v8
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 76
    goto :goto_0

    .line 77
    :catch_0
    move-wide v8, v6

    .line 78
    :goto_0
    :try_start_1
    iget-object v4, v2, Lucv;->g:Ljava/lang/Object;
    :try_end_1
    .catch Ltxe; {:try_start_1 .. :try_end_1} :catch_1

    .line 79
    .line 80
    iget-wide v10, v0, Luct;->h:J

    .line 81
    .line 82
    sub-long/2addr v10, v8

    .line 83
    :try_start_2
    iget-object v8, v2, Lucv;->i:Ljava/lang/Object;

    .line 84
    .line 85
    invoke-interface {v8}, Ltxg;->o()V

    .line 86
    .line 87
    .line 88
    const-string v9, "inlinefile"

    .line 89
    .line 90
    new-instance v12, Lxev;

    .line 91
    .line 92
    invoke-direct {v12, v9}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    invoke-static {v3, v12}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    .line 96
    .line 97
    .line 98
    move-result v9
    :try_end_2
    .catch Ltxe; {:try_start_2 .. :try_end_2} :catch_1

    .line 99
    iget-object v12, v0, Luct;->i:Ltxs;

    .line 100
    .line 101
    const/4 v13, 0x1

    .line 102
    if-eqz v9, :cond_1

    .line 103
    .line 104
    cmp-long v6, v10, v6

    .line 105
    .line 106
    if-eqz v6, :cond_5

    .line 107
    .line 108
    :cond_1
    :try_start_3
    new-instance v6, Landroid/os/StatFs;

    .line 109
    .line 110
    check-cast v4, Landroid/content/Context;

    .line 111
    .line 112
    invoke-virtual {v4}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    invoke-direct {v6, v4}, Landroid/os/StatFs;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v6}, Landroid/os/StatFs;->getBlockCount()I

    .line 124
    .line 125
    .line 126
    move-result v4

    .line 127
    int-to-long v14, v4

    .line 128
    invoke-virtual {v6}, Landroid/os/StatFs;->getBlockSize()I

    .line 129
    .line 130
    .line 131
    move-result v4

    .line 132
    move-object v7, v6

    .line 133
    int-to-long v5, v4

    .line 134
    mul-long/2addr v14, v5

    .line 135
    invoke-virtual {v7}, Landroid/os/StatFs;->getAvailableBlocks()I

    .line 136
    .line 137
    .line 138
    move-result v4

    .line 139
    int-to-long v4, v4

    .line 140
    invoke-virtual {v7}, Landroid/os/StatFs;->getBlockSize()I

    .line 141
    .line 142
    .line 143
    move-result v6

    .line 144
    int-to-long v6, v6

    .line 145
    mul-long/2addr v4, v6

    .line 146
    sub-long/2addr v4, v10

    .line 147
    long-to-float v6, v14

    .line 148
    invoke-interface {v8}, Ltxg;->p()V

    .line 149
    .line 150
    .line 151
    const v7, 0x3dcccccd    # 0.1f

    .line 152
    .line 153
    .line 154
    mul-float/2addr v6, v7

    .line 155
    invoke-interface {v8}, Ltxg;->h()V

    .line 156
    .line 157
    .line 158
    const/high16 v7, 0x4dfa0000    # 5.24288E8f

    .line 159
    .line 160
    invoke-static {v6, v7}, Ljava/lang/Math;->min(FF)F

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    float-to-double v9, v7

    .line 165
    if-eqz v12, :cond_4

    .line 166
    .line 167
    iget v7, v12, Ltxs;->c:I

    .line 168
    .line 169
    invoke-static {v7}, La;->at(I)I

    .line 170
    .line 171
    .line 172
    move-result v7

    .line 173
    if-nez v7, :cond_2

    .line 174
    .line 175
    move v7, v13

    .line 176
    :cond_2
    add-int/lit8 v7, v7, -0x1

    .line 177
    .line 178
    if-eq v7, v13, :cond_3

    .line 179
    .line 180
    const/4 v11, 0x2

    .line 181
    if-ne v7, v11, :cond_4

    .line 182
    .line 183
    invoke-interface {v8}, Ltxg;->p()V

    .line 184
    .line 185
    .line 186
    invoke-interface {v8}, Ltxg;->i()V

    .line 187
    .line 188
    .line 189
    const/high16 v7, 0x4a000000    # 2097152.0f

    .line 190
    .line 191
    invoke-static {v6, v7}, Ljava/lang/Math;->min(FF)F

    .line 192
    .line 193
    .line 194
    move-result v6

    .line 195
    goto :goto_1

    .line 196
    :cond_3
    invoke-interface {v8}, Ltxg;->p()V

    .line 197
    .line 198
    .line 199
    invoke-interface {v8}, Ltxg;->j()V

    .line 200
    .line 201
    .line 202
    const/high16 v7, 0x4cc80000    # 1.048576E8f

    .line 203
    .line 204
    invoke-static {v6, v7}, Ljava/lang/Math;->min(FF)F

    .line 205
    .line 206
    .line 207
    move-result v6
    :try_end_3
    .catch Ltxe; {:try_start_3 .. :try_end_3} :catch_1

    .line 208
    :goto_1
    float-to-double v9, v6

    .line 209
    :cond_4
    long-to-double v4, v4

    .line 210
    cmpl-double v4, v4, v9

    .line 211
    .line 212
    if-lez v4, :cond_b

    .line 213
    .line 214
    :cond_5
    iget-object v4, v0, Luct;->e:Ljava/lang/String;

    .line 215
    .line 216
    iget-wide v5, v0, Luct;->d:J

    .line 217
    .line 218
    iget v7, v0, Luct;->c:I

    .line 219
    .line 220
    iget-object v9, v0, Luct;->b:Ltxx;

    .line 221
    .line 222
    invoke-interface {v8}, Ltxg;->B()V

    .line 223
    .line 224
    .line 225
    iget-object v8, v2, Lucv;->c:Ljava/lang/Object;

    .line 226
    .line 227
    iget-object v10, v2, Lucv;->e:Ljava/lang/Object;

    .line 228
    .line 229
    sget-object v11, Ltxu;->a:Ltxu;

    .line 230
    .line 231
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 232
    .line 233
    .line 234
    move-result-object v11

    .line 235
    invoke-virtual {v11}, Laawz;->O()V

    .line 236
    .line 237
    .line 238
    iget-object v14, v11, Laawz;->b:Laaxe;

    .line 239
    .line 240
    check-cast v14, Ltxu;

    .line 241
    .line 242
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    iput-object v9, v14, Ltxu;->c:Ltxx;

    .line 246
    .line 247
    iget v15, v14, Ltxu;->b:I

    .line 248
    .line 249
    or-int/2addr v15, v13

    .line 250
    iput v15, v14, Ltxu;->b:I

    .line 251
    .line 252
    invoke-virtual {v11}, Laawz;->O()V

    .line 253
    .line 254
    .line 255
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 256
    .line 257
    check-cast v13, Ltxu;

    .line 258
    .line 259
    iget v14, v13, Ltxu;->b:I

    .line 260
    .line 261
    const/4 v15, 0x2

    .line 262
    or-int/2addr v14, v15

    .line 263
    iput v14, v13, Ltxu;->b:I

    .line 264
    .line 265
    iput-wide v5, v13, Ltxu;->d:J

    .line 266
    .line 267
    invoke-virtual {v11}, Laawz;->O()V

    .line 268
    .line 269
    .line 270
    iget-object v5, v11, Laawz;->b:Laaxe;

    .line 271
    .line 272
    check-cast v5, Ltxu;

    .line 273
    .line 274
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    iget v6, v5, Ltxu;->b:I

    .line 278
    .line 279
    const/4 v13, 0x4

    .line 280
    or-int/2addr v6, v13

    .line 281
    iput v6, v5, Ltxu;->b:I

    .line 282
    .line 283
    iput-object v4, v5, Ltxu;->e:Ljava/lang/String;

    .line 284
    .line 285
    invoke-virtual {v11}, Laawz;->O()V

    .line 286
    .line 287
    .line 288
    iget-object v4, v11, Laawz;->b:Laaxe;

    .line 289
    .line 290
    check-cast v4, Ltxu;

    .line 291
    .line 292
    iget v5, v4, Ltxu;->b:I

    .line 293
    .line 294
    or-int/lit8 v5, v5, 0x8

    .line 295
    .line 296
    iput v5, v4, Ltxu;->b:I

    .line 297
    .line 298
    iput v7, v4, Ltxu;->f:I

    .line 299
    .line 300
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 301
    .line 302
    .line 303
    move-result-object v4

    .line 304
    check-cast v4, Ltxu;

    .line 305
    .line 306
    move-object v5, v8

    .line 307
    check-cast v5, Ludr;

    .line 308
    .line 309
    iget-object v5, v5, Ludr;->b:Ljava/lang/Object;

    .line 310
    .line 311
    monitor-enter v5

    .line 312
    :try_start_4
    move-object v6, v8

    .line 313
    check-cast v6, Ludr;

    .line 314
    .line 315
    iget-object v6, v6, Ludr;->c:Ljava/util/HashMap;

    .line 316
    .line 317
    invoke-virtual {v6, v4}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result v7

    .line 321
    if-nez v7, :cond_6

    .line 322
    .line 323
    new-instance v14, Lvnt;

    .line 324
    .line 325
    new-instance v15, Ludq;

    .line 326
    .line 327
    move-object v7, v8

    .line 328
    check-cast v7, Ludr;

    .line 329
    .line 330
    iget-object v7, v7, Ludr;->a:Landroid/content/Context;

    .line 331
    .line 332
    invoke-direct {v15, v7, v10, v4}, Ludq;-><init>(Landroid/content/Context;Lucz;Ltxu;)V

    .line 333
    .line 334
    .line 335
    move-object v7, v8

    .line 336
    check-cast v7, Ludr;

    .line 337
    .line 338
    iget-object v7, v7, Ludr;->e:Lucg;

    .line 339
    .line 340
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    new-instance v10, Ludp;

    .line 344
    .line 345
    invoke-direct {v10, v7}, Ludp;-><init>(Lucg;)V

    .line 346
    .line 347
    .line 348
    sget-object v19, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 349
    .line 350
    const-wide/16 v17, 0xa

    .line 351
    .line 352
    move-object/from16 v16, v10

    .line 353
    .line 354
    invoke-direct/range {v14 .. v19}, Lvnt;-><init>(Lvns;Lvnr;JLjava/util/concurrent/TimeUnit;)V

    .line 355
    .line 356
    .line 357
    invoke-virtual {v6, v4, v14}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    :cond_6
    check-cast v8, Ludr;

    .line 361
    .line 362
    iget-object v7, v8, Ludr;->d:Ljava/util/HashMap;

    .line 363
    .line 364
    invoke-virtual {v6, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v4

    .line 368
    check-cast v4, Lvnt;

    .line 369
    .line 370
    invoke-virtual {v7, v1, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    monitor-exit v5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 374
    iget-object v4, v2, Lucv;->d:Ljava/lang/Object;

    .line 375
    .line 376
    check-cast v4, Lwrk;

    .line 377
    .line 378
    invoke-virtual {v4}, Lwrk;->f()Z

    .line 379
    .line 380
    .line 381
    move-result v5

    .line 382
    if-eqz v5, :cond_7

    .line 383
    .line 384
    invoke-virtual {v4}, Lwrk;->b()Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object v4

    .line 388
    check-cast v4, Ludo;

    .line 389
    .line 390
    iget-object v5, v9, Ltxx;->c:Ljava/lang/String;

    .line 391
    .line 392
    const-class v6, Ludo;

    .line 393
    .line 394
    monitor-enter v6

    .line 395
    :try_start_5
    iget-object v4, v4, Ludo;->b:Ljava/util/HashMap;

    .line 396
    .line 397
    invoke-virtual {v4, v1, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 398
    .line 399
    .line 400
    monitor-exit v6

    .line 401
    goto :goto_3

    .line 402
    :goto_2
    monitor-exit v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 403
    throw v0

    .line 404
    :catchall_0
    move-exception v0

    .line 405
    goto :goto_2

    .line 406
    :cond_7
    :goto_3
    invoke-static {}, Ltzf;->a()Luhy;

    .line 407
    .line 408
    .line 409
    move-result-object v4

    .line 410
    invoke-virtual {v4, v1}, Luhy;->k(Landroid/net/Uri;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {v4, v3}, Luhy;->m(Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    if-eqz v12, :cond_8

    .line 417
    .line 418
    iget v1, v12, Ltxs;->d:I

    .line 419
    .line 420
    invoke-static {v1}, La;->at(I)I

    .line 421
    .line 422
    .line 423
    move-result v1

    .line 424
    if-eqz v1, :cond_8

    .line 425
    .line 426
    const/4 v15, 0x2

    .line 427
    if-ne v1, v15, :cond_8

    .line 428
    .line 429
    sget-object v1, Ltze;->c:Ltze;

    .line 430
    .line 431
    invoke-virtual {v4, v1}, Luhy;->i(Ltze;)V

    .line 432
    .line 433
    .line 434
    goto :goto_4

    .line 435
    :cond_8
    sget-object v1, Ltze;->b:Ltze;

    .line 436
    .line 437
    invoke-virtual {v4, v1}, Luhy;->i(Ltze;)V

    .line 438
    .line 439
    .line 440
    :goto_4
    iget v1, v0, Luct;->j:I

    .line 441
    .line 442
    if-lez v1, :cond_9

    .line 443
    .line 444
    invoke-virtual {v4, v1}, Luhy;->l(I)V

    .line 445
    .line 446
    .line 447
    :cond_9
    iget-object v1, v0, Luct;->k:Ljava/util/List;

    .line 448
    .line 449
    new-instance v3, Lwys;

    .line 450
    .line 451
    invoke-direct {v3, v13}, Lwym;-><init>(I)V

    .line 452
    .line 453
    .line 454
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 455
    .line 456
    .line 457
    move-result-object v1

    .line 458
    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 459
    .line 460
    .line 461
    move-result v5

    .line 462
    if-eqz v5, :cond_a

    .line 463
    .line 464
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    move-result-object v5

    .line 468
    check-cast v5, Ltxt;

    .line 469
    .line 470
    iget-object v6, v5, Ltxt;->b:Ljava/lang/String;

    .line 471
    .line 472
    iget-object v5, v5, Ltxt;->c:Ljava/lang/String;

    .line 473
    .line 474
    invoke-static {v6, v5}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 475
    .line 476
    .line 477
    move-result-object v5

    .line 478
    invoke-virtual {v3, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 479
    .line 480
    .line 481
    goto :goto_5

    .line 482
    :cond_a
    iget-object v0, v0, Luct;->l:Laavs;

    .line 483
    .line 484
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 485
    .line 486
    .line 487
    move-result-object v1

    .line 488
    invoke-virtual {v4, v1}, Luhy;->j(Lwyx;)V

    .line 489
    .line 490
    .line 491
    invoke-virtual {v4, v0}, Luhy;->h(Laavs;)V

    .line 492
    .line 493
    .line 494
    iget-object v0, v2, Lucv;->a:Ljava/lang/Object;

    .line 495
    .line 496
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    check-cast v0, Ltzg;

    .line 501
    .line 502
    invoke-virtual {v4}, Luhy;->g()Ltzf;

    .line 503
    .line 504
    .line 505
    move-result-object v1

    .line 506
    invoke-interface {v0, v1}, Ltzg;->a(Ltzf;)Lycb;

    .line 507
    .line 508
    .line 509
    move-result-object v0

    .line 510
    move-object v1, v0

    .line 511
    goto :goto_7

    .line 512
    :goto_6
    :try_start_6
    monitor-exit v5
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 513
    throw v0

    .line 514
    :catchall_1
    move-exception v0

    .line 515
    goto :goto_6

    .line 516
    :cond_b
    :try_start_7
    new-instance v0, Ltxc;

    .line 517
    .line 518
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 519
    .line 520
    .line 521
    const/4 v15, 0x2

    .line 522
    iput v15, v0, Ltxc;->d:I

    .line 523
    .line 524
    sget-object v1, Ltxd;->t:Ltxd;

    .line 525
    .line 526
    iput-object v1, v0, Ltxc;->a:Ltxd;

    .line 527
    .line 528
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    throw v0
    :try_end_7
    .catch Ltxe; {:try_start_7 .. :try_end_7} :catch_1

    .line 533
    :catch_1
    move-exception v0

    .line 534
    const-string v1, "%s: Not enough space to download file %s"

    .line 535
    .line 536
    const-string v2, "MddFileDownloader"

    .line 537
    .line 538
    invoke-static {v1, v2, v3}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 539
    .line 540
    .line 541
    new-instance v1, Lyco;

    .line 542
    .line 543
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 544
    .line 545
    .line 546
    :goto_7
    return-object v1
.end method
