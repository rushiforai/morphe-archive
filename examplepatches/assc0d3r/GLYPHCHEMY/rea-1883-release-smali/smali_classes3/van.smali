.class public final synthetic Lvan;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Lvao;


# direct methods
.method public synthetic constructor <init>(Lvao;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvan;->a:Lvao;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lvan;->a:Lvao;

    .line 4
    .line 5
    iget-object v0, v1, Lvao;->d:Labso;

    .line 6
    .line 7
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lvam;

    .line 12
    .line 13
    iget-object v0, v1, Lvao;->c:Landroid/content/Context;

    .line 14
    .line 15
    invoke-static {v0}, Lmpr;->g(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-nez v2, :cond_0

    .line 20
    .line 21
    sget-object v0, Lybx;->a:Lycb;

    .line 22
    .line 23
    return-object v0

    .line 24
    :cond_0
    invoke-static {}, Lvmf;->b()V

    .line 25
    .line 26
    .line 27
    iget-object v2, v1, Lvao;->e:Lvbf;

    .line 28
    .line 29
    sget-wide v3, Lvao;->a:J

    .line 30
    .line 31
    invoke-static {}, Lvmf;->b()V

    .line 32
    .line 33
    .line 34
    iget-object v5, v2, Lvbf;->a:Landroid/content/Context;

    .line 35
    .line 36
    invoke-static {v5}, Lmpr;->g(Landroid/content/Context;)Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    const-string v7, "primes.packageMetric.lastSendTime"

    .line 41
    .line 42
    if-eqz v6, :cond_3

    .line 43
    .line 44
    invoke-static {v5}, Lmpr;->g(Landroid/content/Context;)Z

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    const-wide/16 v8, -0x1

    .line 49
    .line 50
    if-eqz v5, :cond_1

    .line 51
    .line 52
    iget-object v5, v2, Lvbf;->c:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-interface {v5}, Lactd;->get()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    check-cast v5, Landroid/content/SharedPreferences;

    .line 59
    .line 60
    invoke-interface {v5, v7, v8, v9}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 61
    .line 62
    .line 63
    move-result-wide v5

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    move-wide v5, v8

    .line 66
    :goto_0
    iget-object v10, v2, Lvbf;->b:Lmph;

    .line 67
    .line 68
    invoke-interface {v10}, Lmph;->a()J

    .line 69
    .line 70
    .line 71
    move-result-wide v10

    .line 72
    cmp-long v12, v10, v5

    .line 73
    .line 74
    if-gez v12, :cond_2

    .line 75
    .line 76
    iget-object v2, v2, Lvbf;->c:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    check-cast v2, Landroid/content/SharedPreferences;

    .line 83
    .line 84
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-interface {v2, v7}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 93
    .line 94
    .line 95
    move-wide v5, v8

    .line 96
    :cond_2
    cmp-long v2, v5, v8

    .line 97
    .line 98
    if-eqz v2, :cond_3

    .line 99
    .line 100
    add-long/2addr v5, v3

    .line 101
    cmp-long v2, v10, v5

    .line 102
    .line 103
    if-gtz v2, :cond_3

    .line 104
    .line 105
    sget-object v0, Lybx;->a:Lycb;

    .line 106
    .line 107
    return-object v0

    .line 108
    :cond_3
    iget-object v2, v1, Lvao;->b:Luwg;

    .line 109
    .line 110
    const/4 v3, 0x0

    .line 111
    invoke-virtual {v2, v3}, Luwg;->b(Ljava/lang/String;)Z

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    if-nez v2, :cond_4

    .line 116
    .line 117
    sget-object v0, Lybx;->a:Lycb;

    .line 118
    .line 119
    return-object v0

    .line 120
    :cond_4
    invoke-static {}, Lvmf;->b()V

    .line 121
    .line 122
    .line 123
    invoke-static {}, Lvmf;->b()V

    .line 124
    .line 125
    .line 126
    const-class v2, Landroid/os/storage/StorageManager;

    .line 127
    .line 128
    invoke-virtual {v0, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    check-cast v2, Landroid/os/storage/StorageManager;

    .line 133
    .line 134
    const-string v4, "getPackageStats"

    .line 135
    .line 136
    const-string v5, "com/google/android/libraries/performance/primes/metrics/storage/PackageStatsCaptureO"

    .line 137
    .line 138
    const-string v13, "PackageStatsCaptureO.java"

    .line 139
    .line 140
    if-nez v2, :cond_5

    .line 141
    .line 142
    sget-object v0, Lusp;->a:Lxhg;

    .line 143
    .line 144
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Lxhd;

    .line 149
    .line 150
    const/16 v2, 0x1e

    .line 151
    .line 152
    invoke-interface {v0, v5, v4, v2, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Lxhd;

    .line 157
    .line 158
    const-string v2, "StorageManager is not available"

    .line 159
    .line 160
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_5
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m$2()Ljava/lang/Class;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    invoke-virtual {v0, v6}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    invoke-static {v6}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/app/usage/StorageStatsManager;

    .line 173
    .line 174
    .line 175
    move-result-object v6

    .line 176
    if-nez v6, :cond_6

    .line 177
    .line 178
    sget-object v0, Lusp;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    check-cast v0, Lxhd;

    .line 185
    .line 186
    const/16 v2, 0x23

    .line 187
    .line 188
    invoke-interface {v0, v5, v4, v2, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    check-cast v0, Lxhd;

    .line 193
    .line 194
    const-string v2, "StorageStatsManager is not available"

    .line 195
    .line 196
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    :goto_1
    move-object v5, v3

    .line 200
    goto/16 :goto_6

    .line 201
    .line 202
    :cond_6
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v4

    .line 206
    new-instance v5, Landroid/content/pm/PackageStats;

    .line 207
    .line 208
    invoke-direct {v5, v4}, Landroid/content/pm/PackageStats;-><init>(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/storage/StorageManager;)Ljava/util/List;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 216
    .line 217
    .line 218
    move-result-object v2

    .line 219
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 220
    .line 221
    .line 222
    move-result v0

    .line 223
    if-eqz v0, :cond_b

    .line 224
    .line 225
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/os/storage/StorageVolume;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/storage/StorageVolume;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v8

    .line 237
    const-string v9, "mounted"

    .line 238
    .line 239
    invoke-virtual {v8, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v8

    .line 243
    if-eqz v8, :cond_a

    .line 244
    .line 245
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/os/storage/StorageVolume;)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v8

    .line 249
    const-string v0, "1AEF-1A1E"

    .line 250
    .line 251
    invoke-virtual {v0, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 252
    .line 253
    .line 254
    move-result v0

    .line 255
    if-nez v0, :cond_8

    .line 256
    .line 257
    if-nez v8, :cond_7

    .line 258
    .line 259
    :try_start_0
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()Ljava/util/UUID;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    goto :goto_3

    .line 264
    :cond_7
    invoke-static {v8}, Ljava/util/UUID;->fromString(Ljava/lang/String;)Ljava/util/UUID;

    .line 265
    .line 266
    .line 267
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 268
    goto :goto_3

    .line 269
    :catch_0
    move-exception v0

    .line 270
    move-object/from16 v21, v0

    .line 271
    .line 272
    sget-object v0, Lusp;->a:Lxhg;

    .line 273
    .line 274
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 275
    .line 276
    .line 277
    move-result-object v14

    .line 278
    const/16 v19, 0x4c

    .line 279
    .line 280
    const-string v20, "PackageStatsCaptureO.java"

    .line 281
    .line 282
    const-string v15, "Invalid UUID format: \'%s\'"

    .line 283
    .line 284
    const-string v17, "com/google/android/libraries/performance/primes/metrics/storage/PackageStatsCaptureO"

    .line 285
    .line 286
    const-string v18, "getUuid"

    .line 287
    .line 288
    move-object/from16 v16, v8

    .line 289
    .line 290
    invoke-static/range {v14 .. v21}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 291
    .line 292
    .line 293
    :cond_8
    move-object v0, v3

    .line 294
    :goto_3
    if-eqz v0, :cond_a

    .line 295
    .line 296
    :try_start_1
    invoke-static {}, Landroid/os/Process;->myUserHandle()Landroid/os/UserHandle;

    .line 297
    .line 298
    .line 299
    move-result-object v8

    .line 300
    invoke-static {v6, v0, v4, v8}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/usage/StorageStatsManager;Ljava/util/UUID;Ljava/lang/String;Landroid/os/UserHandle;)Landroid/app/usage/StorageStats;

    .line 301
    .line 302
    .line 303
    move-result-object v8

    .line 304
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()Ljava/util/UUID;

    .line 305
    .line 306
    .line 307
    move-result-object v9

    .line 308
    invoke-virtual {v9, v0}, Ljava/util/UUID;->equals(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    move-result v0

    .line 312
    if-eqz v0, :cond_9

    .line 313
    .line 314
    iget-wide v9, v5, Landroid/content/pm/PackageStats;->codeSize:J

    .line 315
    .line 316
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/usage/StorageStats;)J

    .line 317
    .line 318
    .line 319
    move-result-wide v11

    .line 320
    add-long/2addr v9, v11

    .line 321
    iput-wide v9, v5, Landroid/content/pm/PackageStats;->codeSize:J

    .line 322
    .line 323
    iget-wide v9, v5, Landroid/content/pm/PackageStats;->dataSize:J

    .line 324
    .line 325
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/app/usage/StorageStats;)J

    .line 326
    .line 327
    .line 328
    move-result-wide v11

    .line 329
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/app/usage/StorageStats;)J

    .line 330
    .line 331
    .line 332
    move-result-wide v14

    .line 333
    sub-long/2addr v11, v14

    .line 334
    add-long/2addr v9, v11

    .line 335
    iput-wide v9, v5, Landroid/content/pm/PackageStats;->dataSize:J

    .line 336
    .line 337
    iget-wide v9, v5, Landroid/content/pm/PackageStats;->cacheSize:J

    .line 338
    .line 339
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/app/usage/StorageStats;)J

    .line 340
    .line 341
    .line 342
    move-result-wide v11

    .line 343
    add-long/2addr v9, v11

    .line 344
    iput-wide v9, v5, Landroid/content/pm/PackageStats;->cacheSize:J

    .line 345
    .line 346
    goto :goto_5

    .line 347
    :cond_9
    iget-wide v9, v5, Landroid/content/pm/PackageStats;->externalCodeSize:J

    .line 348
    .line 349
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/usage/StorageStats;)J

    .line 350
    .line 351
    .line 352
    move-result-wide v11

    .line 353
    add-long/2addr v9, v11

    .line 354
    iput-wide v9, v5, Landroid/content/pm/PackageStats;->externalCodeSize:J

    .line 355
    .line 356
    iget-wide v9, v5, Landroid/content/pm/PackageStats;->externalDataSize:J

    .line 357
    .line 358
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/app/usage/StorageStats;)J

    .line 359
    .line 360
    .line 361
    move-result-wide v11

    .line 362
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/app/usage/StorageStats;)J

    .line 363
    .line 364
    .line 365
    move-result-wide v14

    .line 366
    sub-long/2addr v11, v14

    .line 367
    add-long/2addr v9, v11

    .line 368
    iput-wide v9, v5, Landroid/content/pm/PackageStats;->externalDataSize:J

    .line 369
    .line 370
    iget-wide v9, v5, Landroid/content/pm/PackageStats;->externalCacheSize:J

    .line 371
    .line 372
    invoke-static {v8}, Lk$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/app/usage/StorageStats;)J

    .line 373
    .line 374
    .line 375
    move-result-wide v11

    .line 376
    add-long/2addr v9, v11

    .line 377
    iput-wide v9, v5, Landroid/content/pm/PackageStats;->externalCacheSize:J
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 378
    .line 379
    goto :goto_5

    .line 380
    :catch_1
    move-exception v0

    .line 381
    goto :goto_4

    .line 382
    :catch_2
    move-exception v0

    .line 383
    goto :goto_4

    .line 384
    :catch_3
    move-exception v0

    .line 385
    :goto_4
    move-object v14, v0

    .line 386
    sget-object v0, Lusp;->a:Lxhg;

    .line 387
    .line 388
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object v8

    .line 392
    const-string v11, "getPackageStats"

    .line 393
    .line 394
    const/16 v12, 0x33

    .line 395
    .line 396
    const-string v9, "queryStatsForPackage() call failed"

    .line 397
    .line 398
    const-string v10, "com/google/android/libraries/performance/primes/metrics/storage/PackageStatsCaptureO"

    .line 399
    .line 400
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 401
    .line 402
    .line 403
    :cond_a
    :goto_5
    goto/16 :goto_2

    .line 404
    .line 405
    :cond_b
    :goto_6
    if-nez v5, :cond_c

    .line 406
    .line 407
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 408
    .line 409
    const-string v1, "PackageStats capture failed."

    .line 410
    .line 411
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    return-object v0

    .line 419
    :cond_c
    sget-object v0, Ladrf;->a:Ladrf;

    .line 420
    .line 421
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 422
    .line 423
    .line 424
    move-result-object v2

    .line 425
    sget-object v0, Ladrb;->a:Ladrb;

    .line 426
    .line 427
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->cacheSize:J

    .line 432
    .line 433
    invoke-virtual {v0}, Laawz;->O()V

    .line 434
    .line 435
    .line 436
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 437
    .line 438
    check-cast v4, Ladrb;

    .line 439
    .line 440
    iget v6, v4, Ladrb;->b:I

    .line 441
    .line 442
    const/4 v10, 0x1

    .line 443
    or-int/2addr v6, v10

    .line 444
    iput v6, v4, Ladrb;->b:I

    .line 445
    .line 446
    iput-wide v8, v4, Ladrb;->c:J

    .line 447
    .line 448
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->codeSize:J

    .line 449
    .line 450
    invoke-virtual {v0}, Laawz;->O()V

    .line 451
    .line 452
    .line 453
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 454
    .line 455
    check-cast v4, Ladrb;

    .line 456
    .line 457
    iget v6, v4, Ladrb;->b:I

    .line 458
    .line 459
    or-int/lit8 v6, v6, 0x2

    .line 460
    .line 461
    iput v6, v4, Ladrb;->b:I

    .line 462
    .line 463
    iput-wide v8, v4, Ladrb;->d:J

    .line 464
    .line 465
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->dataSize:J

    .line 466
    .line 467
    invoke-virtual {v0}, Laawz;->O()V

    .line 468
    .line 469
    .line 470
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 471
    .line 472
    check-cast v4, Ladrb;

    .line 473
    .line 474
    iget v6, v4, Ladrb;->b:I

    .line 475
    .line 476
    or-int/lit8 v6, v6, 0x4

    .line 477
    .line 478
    iput v6, v4, Ladrb;->b:I

    .line 479
    .line 480
    iput-wide v8, v4, Ladrb;->e:J

    .line 481
    .line 482
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->externalCacheSize:J

    .line 483
    .line 484
    invoke-virtual {v0}, Laawz;->O()V

    .line 485
    .line 486
    .line 487
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 488
    .line 489
    check-cast v4, Ladrb;

    .line 490
    .line 491
    iget v6, v4, Ladrb;->b:I

    .line 492
    .line 493
    or-int/lit8 v6, v6, 0x8

    .line 494
    .line 495
    iput v6, v4, Ladrb;->b:I

    .line 496
    .line 497
    iput-wide v8, v4, Ladrb;->f:J

    .line 498
    .line 499
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->externalCodeSize:J

    .line 500
    .line 501
    invoke-virtual {v0}, Laawz;->O()V

    .line 502
    .line 503
    .line 504
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 505
    .line 506
    check-cast v4, Ladrb;

    .line 507
    .line 508
    iget v6, v4, Ladrb;->b:I

    .line 509
    .line 510
    or-int/lit8 v6, v6, 0x10

    .line 511
    .line 512
    iput v6, v4, Ladrb;->b:I

    .line 513
    .line 514
    iput-wide v8, v4, Ladrb;->g:J

    .line 515
    .line 516
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->externalDataSize:J

    .line 517
    .line 518
    invoke-virtual {v0}, Laawz;->O()V

    .line 519
    .line 520
    .line 521
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 522
    .line 523
    check-cast v4, Ladrb;

    .line 524
    .line 525
    iget v6, v4, Ladrb;->b:I

    .line 526
    .line 527
    or-int/lit8 v6, v6, 0x20

    .line 528
    .line 529
    iput v6, v4, Ladrb;->b:I

    .line 530
    .line 531
    iput-wide v8, v4, Ladrb;->h:J

    .line 532
    .line 533
    iget-wide v8, v5, Landroid/content/pm/PackageStats;->externalMediaSize:J

    .line 534
    .line 535
    invoke-virtual {v0}, Laawz;->O()V

    .line 536
    .line 537
    .line 538
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 539
    .line 540
    check-cast v4, Ladrb;

    .line 541
    .line 542
    iget v6, v4, Ladrb;->b:I

    .line 543
    .line 544
    or-int/lit8 v6, v6, 0x40

    .line 545
    .line 546
    iput v6, v4, Ladrb;->b:I

    .line 547
    .line 548
    iput-wide v8, v4, Ladrb;->i:J

    .line 549
    .line 550
    iget-wide v4, v5, Landroid/content/pm/PackageStats;->externalObbSize:J

    .line 551
    .line 552
    invoke-virtual {v0}, Laawz;->O()V

    .line 553
    .line 554
    .line 555
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 556
    .line 557
    check-cast v6, Ladrb;

    .line 558
    .line 559
    iget v8, v6, Ladrb;->b:I

    .line 560
    .line 561
    or-int/lit16 v8, v8, 0x80

    .line 562
    .line 563
    iput v8, v6, Ladrb;->b:I

    .line 564
    .line 565
    iput-wide v4, v6, Ladrb;->j:J

    .line 566
    .line 567
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 568
    .line 569
    .line 570
    move-result-object v0

    .line 571
    check-cast v0, Ladrb;

    .line 572
    .line 573
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 574
    .line 575
    .line 576
    move-result-object v4

    .line 577
    iget-object v0, v1, Lvao;->d:Labso;

    .line 578
    .line 579
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v0

    .line 583
    check-cast v0, Lvam;

    .line 584
    .line 585
    iget-object v0, v0, Lvam;->a:Lwrk;

    .line 586
    .line 587
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 588
    .line 589
    .line 590
    move-result v5

    .line 591
    if-eqz v5, :cond_1d

    .line 592
    .line 593
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 594
    .line 595
    .line 596
    move-result-object v5

    .line 597
    check-cast v5, Lvaj;

    .line 598
    .line 599
    invoke-virtual {v5}, Lvaj;->b()Z

    .line 600
    .line 601
    .line 602
    move-result v5

    .line 603
    if-eqz v5, :cond_1d

    .line 604
    .line 605
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 606
    .line 607
    .line 608
    move-result-object v0

    .line 609
    invoke-virtual {v4}, Laawz;->O()V

    .line 610
    .line 611
    .line 612
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 613
    .line 614
    check-cast v5, Ladrb;

    .line 615
    .line 616
    sget-object v6, Laayr;->a:Laayr;

    .line 617
    .line 618
    iput-object v6, v5, Ladrb;->k:Laaxu;

    .line 619
    .line 620
    iget-object v5, v1, Lvao;->c:Landroid/content/Context;

    .line 621
    .line 622
    check-cast v0, Lvaj;

    .line 623
    .line 624
    iget v6, v0, Lvaj;->a:I

    .line 625
    .line 626
    iget-object v8, v0, Lvaj;->b:Lwyx;

    .line 627
    .line 628
    invoke-static {}, Lvmf;->b()V

    .line 629
    .line 630
    .line 631
    new-instance v9, Ljava/util/ArrayList;

    .line 632
    .line 633
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 634
    .line 635
    .line 636
    :try_start_2
    new-instance v0, Ljava/util/EnumMap;

    .line 637
    .line 638
    const-class v11, Ladqz;

    .line 639
    .line 640
    invoke-direct {v0, v11}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 641
    .line 642
    .line 643
    const-string v11, "DirStatsCapture.java"
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_a

    .line 644
    .line 645
    const/4 v12, 0x0

    .line 646
    :try_start_3
    invoke-virtual {v5}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 647
    .line 648
    .line 649
    move-result-object v13

    .line 650
    invoke-virtual {v5}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 651
    .line 652
    .line 653
    move-result-object v14

    .line 654
    invoke-virtual {v13, v14, v12}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;

    .line 655
    .line 656
    .line 657
    move-result-object v13

    .line 658
    new-instance v14, Ljava/io/File;

    .line 659
    .line 660
    iget-object v13, v13, Landroid/content/pm/ApplicationInfo;->dataDir:Ljava/lang/String;

    .line 661
    .line 662
    invoke-direct {v14, v13}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    :try_end_3
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_3 .. :try_end_3} :catch_4
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_a

    .line 663
    .line 664
    .line 665
    move-object v3, v14

    .line 666
    goto :goto_7

    .line 667
    :catch_4
    :try_start_4
    sget-object v13, Lusp;->a:Lxhg;

    .line 668
    .line 669
    invoke-virtual {v13}, Lxgw;->d()Lxhu;

    .line 670
    .line 671
    .line 672
    move-result-object v13

    .line 673
    check-cast v13, Lxhd;

    .line 674
    .line 675
    const-string v14, "com/google/android/libraries/performance/primes/metrics/storage/DirStatsCapture"

    .line 676
    .line 677
    const-string v15, "getDataDir"

    .line 678
    .line 679
    const/16 v3, 0x127

    .line 680
    .line 681
    invoke-interface {v13, v14, v15, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 682
    .line 683
    .line 684
    move-result-object v3

    .line 685
    check-cast v3, Lxhd;

    .line 686
    .line 687
    const-string v11, "Failed to use package manager getting data directory from context instead."

    .line 688
    .line 689
    invoke-interface {v3, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 690
    .line 691
    .line 692
    invoke-virtual {v5}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 693
    .line 694
    .line 695
    move-result-object v3

    .line 696
    if-eqz v3, :cond_d

    .line 697
    .line 698
    invoke-virtual {v3}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 699
    .line 700
    .line 701
    move-result-object v3

    .line 702
    goto :goto_7

    .line 703
    :cond_d
    const/4 v3, 0x0

    .line 704
    :goto_7
    if-eqz v3, :cond_e

    .line 705
    .line 706
    sget-object v5, Ladqz;->b:Ladqz;

    .line 707
    .line 708
    invoke-interface {v0, v5, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 709
    .line 710
    .line 711
    :cond_e
    const-string v3, "DirStatsCapture.java"

    .line 712
    .line 713
    new-instance v5, Ljava/util/ArrayList;

    .line 714
    .line 715
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 716
    .line 717
    .line 718
    new-instance v11, Ljava/util/PriorityQueue;

    .line 719
    .line 720
    invoke-direct {v11}, Ljava/util/PriorityQueue;-><init>()V

    .line 721
    .line 722
    .line 723
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 724
    .line 725
    .line 726
    move-result-object v0

    .line 727
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 728
    .line 729
    .line 730
    move-result-object v21

    .line 731
    :goto_8
    invoke-interface/range {v21 .. v21}, Ljava/util/Iterator;->hasNext()Z

    .line 732
    .line 733
    .line 734
    move-result v0

    .line 735
    if-nez v0, :cond_1c

    .line 736
    .line 737
    :goto_9
    invoke-virtual {v11}, Ljava/util/PriorityQueue;->poll()Ljava/lang/Object;

    .line 738
    .line 739
    .line 740
    move-result-object v0

    .line 741
    move-object v13, v0

    .line 742
    check-cast v13, Lvah;

    .line 743
    .line 744
    if-eqz v13, :cond_18

    .line 745
    .line 746
    invoke-interface {v5, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 747
    .line 748
    .line 749
    iget-boolean v14, v13, Lvah;->e:Z
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_a

    .line 750
    .line 751
    if-eqz v14, :cond_16

    .line 752
    .line 753
    :try_start_5
    iget-object v14, v13, Lvah;->b:Ljava/io/File;

    .line 754
    .line 755
    invoke-static {v14}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 756
    .line 757
    .line 758
    move-result-object v14

    .line 759
    iget-object v15, v13, Lvah;->f:Ljava/lang/String;

    .line 760
    .line 761
    invoke-interface {v14, v15}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 762
    .line 763
    .line 764
    move-result-object v14

    .line 765
    invoke-static {v14}, Lj$/nio/file/Files;->newDirectoryStream(Lj$/nio/file/Path;)Ljava/nio/file/DirectoryStream;

    .line 766
    .line 767
    .line 768
    move-result-object v14
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_8
    .catch Ljava/lang/SecurityException; {:try_start_5 .. :try_end_5} :catch_7
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_a

    .line 769
    :try_start_6
    invoke-static {v14}, Lck$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)Ljava/util/Iterator;

    .line 770
    .line 771
    .line 772
    move-result-object v15

    .line 773
    :goto_a
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 774
    .line 775
    .line 776
    move-result v16

    .line 777
    if-eqz v16, :cond_14

    .line 778
    .line 779
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 780
    .line 781
    .line 782
    move-result-object v16

    .line 783
    move/from16 p0, v12

    .line 784
    .line 785
    move-object/from16 v12, v16

    .line 786
    .line 787
    check-cast v12, Lj$/nio/file/Path;

    .line 788
    .line 789
    const-class v0, Lj$/nio/file/attribute/BasicFileAttributes;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 790
    .line 791
    move-object/from16 v17, v14

    .line 792
    .line 793
    :try_start_7
    new-array v14, v10, [Lj$/nio/file/LinkOption;

    .line 794
    .line 795
    sget-object v18, Lj$/nio/file/LinkOption;->NOFOLLOW_LINKS:Lj$/nio/file/LinkOption;

    .line 796
    .line 797
    aput-object v18, v14, p0

    .line 798
    .line 799
    invoke-static {v12, v0, v14}, Lj$/nio/file/Files;->readAttributes(Lj$/nio/file/Path;Ljava/lang/Class;[Lj$/nio/file/LinkOption;)Lj$/nio/file/attribute/BasicFileAttributes;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    invoke-interface {v0}, Lj$/nio/file/attribute/BasicFileAttributes;->isSymbolicLink()Z

    .line 804
    .line 805
    .line 806
    move-result v14

    .line 807
    if-nez v14, :cond_12

    .line 808
    .line 809
    invoke-interface {v0}, Lj$/nio/file/attribute/BasicFileAttributes;->isRegularFile()Z

    .line 810
    .line 811
    .line 812
    move-result v14
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 813
    if-eqz v14, :cond_11

    .line 814
    .line 815
    move-object/from16 v23, v11

    .line 816
    .line 817
    :try_start_8
    invoke-interface {v0}, Lj$/nio/file/attribute/BasicFileAttributes;->size()J

    .line 818
    .line 819
    .line 820
    move-result-wide v10

    .line 821
    move-object/from16 v18, v15

    .line 822
    .line 823
    iget-wide v14, v13, Lvah;->g:J

    .line 824
    .line 825
    add-long/2addr v14, v10

    .line 826
    iput-wide v14, v13, Lvah;->g:J

    .line 827
    .line 828
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 829
    .line 830
    .line 831
    move-result v0

    .line 832
    if-nez v0, :cond_10

    .line 833
    .line 834
    invoke-virtual/range {v23 .. v23}, Ljava/util/PriorityQueue;->size()I

    .line 835
    .line 836
    .line 837
    move-result v0

    .line 838
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 839
    .line 840
    .line 841
    move-result v14

    .line 842
    add-int/2addr v0, v14

    .line 843
    const/16 v14, 0x200

    .line 844
    .line 845
    if-gt v0, v14, :cond_10

    .line 846
    .line 847
    invoke-interface {v12}, Lj$/nio/file/Path;->getFileName()Lj$/nio/file/Path;

    .line 848
    .line 849
    .line 850
    move-result-object v0

    .line 851
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 852
    .line 853
    .line 854
    invoke-interface {v0}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 855
    .line 856
    .line 857
    move-result-object v0

    .line 858
    new-instance v12, Lvah;

    .line 859
    .line 860
    move/from16 v14, p0

    .line 861
    .line 862
    invoke-direct {v12, v13, v14, v0}, Lvah;-><init>(Lvah;ZLjava/lang/String;)V

    .line 863
    .line 864
    .line 865
    iget-object v0, v12, Lvah;->f:Ljava/lang/String;

    .line 866
    .line 867
    invoke-virtual {v8, v14}, Lwyx;->E(I)Lxfp;

    .line 868
    .line 869
    .line 870
    move-result-object v15

    .line 871
    :goto_b
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 872
    .line 873
    .line 874
    move-result v19

    .line 875
    if-eqz v19, :cond_10

    .line 876
    .line 877
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 878
    .line 879
    .line 880
    move-result-object v19

    .line 881
    move-object/from16 v14, v19

    .line 882
    .line 883
    check-cast v14, Lacjv;

    .line 884
    .line 885
    iget-object v14, v14, Lacjv;->a:Ljava/lang/Object;

    .line 886
    .line 887
    check-cast v14, Ljava/util/regex/Pattern;

    .line 888
    .line 889
    invoke-virtual {v14, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 890
    .line 891
    .line 892
    move-result-object v14

    .line 893
    invoke-virtual {v14}, Ljava/util/regex/Matcher;->matches()Z

    .line 894
    .line 895
    .line 896
    move-result v14

    .line 897
    if-eqz v14, :cond_f

    .line 898
    .line 899
    iput-wide v10, v12, Lvah;->g:J
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 900
    .line 901
    move-object/from16 v14, v23

    .line 902
    .line 903
    :try_start_9
    invoke-virtual {v14, v12}, Ljava/util/PriorityQueue;->add(Ljava/lang/Object;)Z

    .line 904
    .line 905
    .line 906
    goto :goto_c

    .line 907
    :cond_f
    goto :goto_b

    .line 908
    :cond_10
    move-object/from16 v14, v23

    .line 909
    .line 910
    goto :goto_c

    .line 911
    :catchall_0
    move-exception v0

    .line 912
    move-object/from16 v14, v23

    .line 913
    .line 914
    goto :goto_e

    .line 915
    :cond_11
    move-object v14, v11

    .line 916
    move-object/from16 v18, v15

    .line 917
    .line 918
    invoke-interface {v0}, Lj$/nio/file/attribute/BasicFileAttributes;->isDirectory()Z

    .line 919
    .line 920
    .line 921
    move-result v0

    .line 922
    if-eqz v0, :cond_13

    .line 923
    .line 924
    new-instance v0, Lvah;

    .line 925
    .line 926
    invoke-interface {v12}, Lj$/nio/file/Path;->getFileName()Lj$/nio/file/Path;

    .line 927
    .line 928
    .line 929
    move-result-object v10

    .line 930
    invoke-static {v10}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 931
    .line 932
    .line 933
    invoke-interface {v10}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 934
    .line 935
    .line 936
    move-result-object v10

    .line 937
    const/4 v11, 0x1

    .line 938
    invoke-direct {v0, v13, v11, v10}, Lvah;-><init>(Lvah;ZLjava/lang/String;)V

    .line 939
    .line 940
    .line 941
    invoke-virtual {v14, v0}, Ljava/util/PriorityQueue;->add(Ljava/lang/Object;)Z
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 942
    .line 943
    .line 944
    goto :goto_c

    .line 945
    :catchall_1
    move-exception v0

    .line 946
    goto :goto_e

    .line 947
    :cond_12
    move-object v14, v11

    .line 948
    move-object/from16 v18, v15

    .line 949
    .line 950
    :cond_13
    :goto_c
    move-object v11, v14

    .line 951
    move-object/from16 v14, v17

    .line 952
    .line 953
    move-object/from16 v15, v18

    .line 954
    .line 955
    const/4 v10, 0x1

    .line 956
    const/4 v12, 0x0

    .line 957
    goto/16 :goto_a

    .line 958
    .line 959
    :catchall_2
    move-exception v0

    .line 960
    goto :goto_d

    .line 961
    :cond_14
    move-object/from16 v17, v14

    .line 962
    .line 963
    move-object v14, v11

    .line 964
    if-eqz v17, :cond_17

    .line 965
    .line 966
    :try_start_a
    invoke-static/range {v17 .. v17}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_6
    .catch Ljava/lang/SecurityException; {:try_start_a .. :try_end_a} :catch_5
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_a

    .line 967
    .line 968
    .line 969
    goto :goto_12

    .line 970
    :catchall_3
    move-exception v0

    .line 971
    move-object/from16 v17, v14

    .line 972
    .line 973
    :goto_d
    move-object v14, v11

    .line 974
    :goto_e
    move-object v10, v0

    .line 975
    if-eqz v17, :cond_15

    .line 976
    .line 977
    :try_start_b
    invoke-static/range {v17 .. v17}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 978
    .line 979
    .line 980
    goto :goto_f

    .line 981
    :catchall_4
    move-exception v0

    .line 982
    :try_start_c
    invoke-virtual {v10, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 983
    .line 984
    .line 985
    :cond_15
    :goto_f
    throw v10
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_6
    .catch Ljava/lang/SecurityException; {:try_start_c .. :try_end_c} :catch_5
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_a

    .line 986
    :catch_5
    move-exception v0

    .line 987
    goto :goto_11

    .line 988
    :catch_6
    move-exception v0

    .line 989
    goto :goto_11

    .line 990
    :catch_7
    move-exception v0

    .line 991
    goto :goto_10

    .line 992
    :catch_8
    move-exception v0

    .line 993
    :goto_10
    move-object v14, v11

    .line 994
    :goto_11
    :try_start_d
    sget-object v10, Lusp;->a:Lxhg;

    .line 995
    .line 996
    invoke-virtual {v10}, Lxgw;->d()Lxhu;

    .line 997
    .line 998
    .line 999
    move-result-object v10

    .line 1000
    check-cast v10, Lxhd;

    .line 1001
    .line 1002
    invoke-interface {v10, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1003
    .line 1004
    .line 1005
    move-result-object v0

    .line 1006
    check-cast v0, Lxhd;

    .line 1007
    .line 1008
    const-string v10, "com/google/android/libraries/performance/primes/metrics/storage/DirStatsCapture$SinglePassTraversal"

    .line 1009
    .line 1010
    const-string v11, "scanDirectories"

    .line 1011
    .line 1012
    const/16 v12, 0xcf

    .line 1013
    .line 1014
    invoke-interface {v0, v10, v11, v12, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v0

    .line 1018
    check-cast v0, Lxhd;

    .line 1019
    .line 1020
    const-string v10, "exception while collecting DirStats for dir %s"

    .line 1021
    .line 1022
    iget-object v11, v13, Lvah;->f:Ljava/lang/String;

    .line 1023
    .line 1024
    invoke-interface {v0, v10, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1025
    .line 1026
    .line 1027
    goto :goto_12

    .line 1028
    :cond_16
    move-object v14, v11

    .line 1029
    :cond_17
    :goto_12
    move-object v11, v14

    .line 1030
    const/4 v10, 0x1

    .line 1031
    const/4 v12, 0x0

    .line 1032
    goto/16 :goto_9

    .line 1033
    .line 1034
    :cond_18
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1035
    .line 1036
    .line 1037
    move-result v0

    .line 1038
    goto :goto_14

    .line 1039
    :goto_13
    if-ltz v0, :cond_1a

    .line 1040
    .line 1041
    invoke-interface {v5, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1042
    .line 1043
    .line 1044
    move-result-object v3

    .line 1045
    check-cast v3, Lvah;

    .line 1046
    .line 1047
    iget-boolean v8, v3, Lvah;->e:Z

    .line 1048
    .line 1049
    if-eqz v8, :cond_19

    .line 1050
    .line 1051
    iget-object v8, v3, Lvah;->c:Lvah;

    .line 1052
    .line 1053
    if-eqz v8, :cond_19

    .line 1054
    .line 1055
    iget-wide v10, v8, Lvah;->g:J

    .line 1056
    .line 1057
    iget-wide v12, v3, Lvah;->g:J

    .line 1058
    .line 1059
    add-long/2addr v10, v12

    .line 1060
    iput-wide v10, v8, Lvah;->g:J

    .line 1061
    .line 1062
    :cond_19
    :goto_14
    add-int/lit8 v0, v0, -0x1

    .line 1063
    .line 1064
    goto :goto_13

    .line 1065
    :cond_1a
    new-instance v0, Ljava/util/ArrayList;

    .line 1066
    .line 1067
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 1068
    .line 1069
    .line 1070
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v3

    .line 1074
    :goto_15
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1075
    .line 1076
    .line 1077
    move-result v5

    .line 1078
    if-eqz v5, :cond_1b

    .line 1079
    .line 1080
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1081
    .line 1082
    .line 1083
    move-result-object v5

    .line 1084
    check-cast v5, Lvah;

    .line 1085
    .line 1086
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1087
    .line 1088
    .line 1089
    move-result v8

    .line 1090
    const/16 v14, 0x200

    .line 1091
    .line 1092
    if-ge v8, v14, :cond_1b

    .line 1093
    .line 1094
    iget v8, v5, Lvah;->d:I

    .line 1095
    .line 1096
    if-gt v8, v6, :cond_1b

    .line 1097
    .line 1098
    sget-object v8, Ladra;->a:Ladra;

    .line 1099
    .line 1100
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v8

    .line 1104
    iget-object v10, v5, Lvah;->a:Ladqz;

    .line 1105
    .line 1106
    invoke-virtual {v8}, Laawz;->O()V

    .line 1107
    .line 1108
    .line 1109
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 1110
    .line 1111
    check-cast v11, Ladra;

    .line 1112
    .line 1113
    iget v10, v10, Ladqz;->d:I

    .line 1114
    .line 1115
    iput v10, v11, Ladra;->f:I

    .line 1116
    .line 1117
    iget v10, v11, Ladra;->b:I

    .line 1118
    .line 1119
    or-int/lit8 v10, v10, 0x4

    .line 1120
    .line 1121
    iput v10, v11, Ladra;->b:I

    .line 1122
    .line 1123
    iget-object v10, v5, Lvah;->f:Ljava/lang/String;

    .line 1124
    .line 1125
    invoke-virtual {v8}, Laawz;->O()V

    .line 1126
    .line 1127
    .line 1128
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 1129
    .line 1130
    check-cast v11, Ladra;

    .line 1131
    .line 1132
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1133
    .line 1134
    .line 1135
    iget v12, v11, Ladra;->b:I

    .line 1136
    .line 1137
    const/16 v22, 0x1

    .line 1138
    .line 1139
    or-int/lit8 v12, v12, 0x1

    .line 1140
    .line 1141
    iput v12, v11, Ladra;->b:I

    .line 1142
    .line 1143
    iput-object v10, v11, Ladra;->c:Ljava/lang/String;

    .line 1144
    .line 1145
    iget-wide v10, v5, Lvah;->g:J

    .line 1146
    .line 1147
    invoke-virtual {v8}, Laawz;->O()V

    .line 1148
    .line 1149
    .line 1150
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 1151
    .line 1152
    check-cast v5, Ladra;

    .line 1153
    .line 1154
    iget v12, v5, Ladra;->b:I

    .line 1155
    .line 1156
    or-int/lit8 v12, v12, 0x2

    .line 1157
    .line 1158
    iput v12, v5, Ladra;->b:I

    .line 1159
    .line 1160
    iput-wide v10, v5, Ladra;->e:J

    .line 1161
    .line 1162
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v5

    .line 1166
    check-cast v5, Ladra;

    .line 1167
    .line 1168
    invoke-interface {v0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1169
    .line 1170
    .line 1171
    goto :goto_15

    .line 1172
    :cond_1b
    invoke-interface {v9, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_a

    .line 1173
    .line 1174
    .line 1175
    invoke-static {v9}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v0

    .line 1179
    goto :goto_17

    .line 1180
    :cond_1c
    move/from16 v22, v10

    .line 1181
    .line 1182
    move-object v14, v11

    .line 1183
    :try_start_e
    invoke-interface/range {v21 .. v21}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1184
    .line 1185
    .line 1186
    move-result-object v0

    .line 1187
    move-object v15, v0

    .line 1188
    check-cast v15, Ljava/util/Map$Entry;
    :try_end_e
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_a

    .line 1189
    .line 1190
    :try_start_f
    new-instance v0, Lvah;

    .line 1191
    .line 1192
    invoke-interface {v15}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1193
    .line 1194
    .line 1195
    move-result-object v10

    .line 1196
    check-cast v10, Ladqz;

    .line 1197
    .line 1198
    invoke-interface {v15}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1199
    .line 1200
    .line 1201
    move-result-object v11

    .line 1202
    check-cast v11, Ljava/io/File;

    .line 1203
    .line 1204
    invoke-virtual {v11}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v11

    .line 1208
    invoke-direct {v0, v10, v11}, Lvah;-><init>(Ladqz;Ljava/io/File;)V

    .line 1209
    .line 1210
    .line 1211
    invoke-virtual {v14, v0}, Ljava/util/PriorityQueue;->add(Ljava/lang/Object;)Z
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_9

    .line 1212
    .line 1213
    .line 1214
    move-object/from16 v19, v3

    .line 1215
    .line 1216
    move-object/from16 v23, v14

    .line 1217
    .line 1218
    const/4 v3, 0x0

    .line 1219
    goto :goto_16

    .line 1220
    :catch_9
    move-exception v0

    .line 1221
    move-object/from16 v20, v0

    .line 1222
    .line 1223
    :try_start_10
    sget-object v0, Lusp;->a:Lxhg;

    .line 1224
    .line 1225
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1226
    .line 1227
    .line 1228
    move-result-object v13

    .line 1229
    const-string v16, "com/google/android/libraries/performance/primes/metrics/storage/DirStatsCapture$SinglePassTraversal"

    .line 1230
    .line 1231
    const-string v17, "scanDirectories"

    .line 1232
    .line 1233
    move-object/from16 v23, v14

    .line 1234
    .line 1235
    const-string v14, "couldn\'t canonicalize %s, skipping"

    .line 1236
    .line 1237
    const/16 v18, 0x81

    .line 1238
    .line 1239
    move-object/from16 v19, v3

    .line 1240
    .line 1241
    const/4 v3, 0x0

    .line 1242
    invoke-static/range {v13 .. v20}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_10
    .catch Ljava/lang/Exception; {:try_start_10 .. :try_end_10} :catch_a

    .line 1243
    .line 1244
    .line 1245
    :goto_16
    move v12, v3

    .line 1246
    move-object/from16 v3, v19

    .line 1247
    .line 1248
    move/from16 v10, v22

    .line 1249
    .line 1250
    move-object/from16 v11, v23

    .line 1251
    .line 1252
    goto/16 :goto_8

    .line 1253
    .line 1254
    :catch_a
    move-exception v0

    .line 1255
    move-object v14, v0

    .line 1256
    sget-object v0, Lusp;->a:Lxhg;

    .line 1257
    .line 1258
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1259
    .line 1260
    .line 1261
    move-result-object v8

    .line 1262
    const/16 v12, 0x173

    .line 1263
    .line 1264
    const-string v13, "DirStatsCapture.java"

    .line 1265
    .line 1266
    const-string v9, "Failed to retrieve DirStats."

    .line 1267
    .line 1268
    const-string v10, "com/google/android/libraries/performance/primes/metrics/storage/DirStatsCapture"

    .line 1269
    .line 1270
    const-string v11, "getDirStats"

    .line 1271
    .line 1272
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1273
    .line 1274
    .line 1275
    sget-object v0, Lxed;->a:Lwyx;

    .line 1276
    .line 1277
    :goto_17
    invoke-virtual {v4}, Laawz;->O()V

    .line 1278
    .line 1279
    .line 1280
    iget-object v3, v4, Laawz;->b:Laaxe;

    .line 1281
    .line 1282
    check-cast v3, Ladrb;

    .line 1283
    .line 1284
    invoke-virtual {v3}, Ladrb;->b()V

    .line 1285
    .line 1286
    .line 1287
    iget-object v3, v3, Ladrb;->k:Laaxu;

    .line 1288
    .line 1289
    invoke-static {v0, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1290
    .line 1291
    .line 1292
    :cond_1d
    invoke-virtual {v2}, Laawz;->O()V

    .line 1293
    .line 1294
    .line 1295
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 1296
    .line 1297
    check-cast v0, Ladrf;

    .line 1298
    .line 1299
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 1300
    .line 1301
    .line 1302
    move-result-object v3

    .line 1303
    check-cast v3, Ladrb;

    .line 1304
    .line 1305
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1306
    .line 1307
    .line 1308
    iput-object v3, v0, Ladrf;->i:Ladrb;

    .line 1309
    .line 1310
    iget v3, v0, Ladrf;->b:I

    .line 1311
    .line 1312
    or-int/lit16 v3, v3, 0x80

    .line 1313
    .line 1314
    iput v3, v0, Ladrf;->b:I

    .line 1315
    .line 1316
    iget-object v0, v1, Lvao;->e:Lvbf;

    .line 1317
    .line 1318
    iget-object v3, v0, Lvbf;->a:Landroid/content/Context;

    .line 1319
    .line 1320
    invoke-static {v3}, Lmpr;->g(Landroid/content/Context;)Z

    .line 1321
    .line 1322
    .line 1323
    move-result v3

    .line 1324
    if-eqz v3, :cond_1e

    .line 1325
    .line 1326
    iget-object v3, v0, Lvbf;->c:Ljava/lang/Object;

    .line 1327
    .line 1328
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 1329
    .line 1330
    .line 1331
    move-result-object v3

    .line 1332
    check-cast v3, Landroid/content/SharedPreferences;

    .line 1333
    .line 1334
    invoke-interface {v3}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 1335
    .line 1336
    .line 1337
    move-result-object v3

    .line 1338
    iget-object v0, v0, Lvbf;->b:Lmph;

    .line 1339
    .line 1340
    invoke-interface {v0}, Lmph;->a()J

    .line 1341
    .line 1342
    .line 1343
    move-result-wide v4

    .line 1344
    invoke-interface {v3, v7, v4, v5}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 1345
    .line 1346
    .line 1347
    move-result-object v0

    .line 1348
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 1349
    .line 1350
    .line 1351
    :cond_1e
    iget-object v0, v1, Lvao;->b:Luwg;

    .line 1352
    .line 1353
    invoke-static {}, Luwd;->a()Luwc;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v1

    .line 1357
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1358
    .line 1359
    .line 1360
    move-result-object v2

    .line 1361
    check-cast v2, Ladrf;

    .line 1362
    .line 1363
    invoke-virtual {v1, v2}, Luwc;->g(Ladrf;)V

    .line 1364
    .line 1365
    .line 1366
    invoke-virtual {v1}, Luwc;->a()Luwd;

    .line 1367
    .line 1368
    .line 1369
    move-result-object v1

    .line 1370
    invoke-virtual {v0, v1}, Luwg;->a(Luwd;)Lycb;

    .line 1371
    .line 1372
    .line 1373
    move-result-object v0

    .line 1374
    return-object v0
.end method
