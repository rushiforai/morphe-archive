.class public final synthetic Lshc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Lshf;


# direct methods
.method public synthetic constructor <init>(Lshf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lshc;->a:Lshf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 12

    .line 1
    iget-object p0, p0, Lshc;->a:Lshf;

    .line 2
    .line 3
    iget-object v0, p0, Lshf;->p:Lacjv;

    .line 4
    .line 5
    invoke-virtual {v0}, Lacjv;->H()Lsjz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0

    .line 18
    :cond_0
    sget-object v1, Labpt;->a:Labpt;

    .line 19
    .line 20
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    sget-object v2, Labpp;->a:Labpp;

    .line 25
    .line 26
    invoke-virtual {v1}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast v3, Labpt;

    .line 32
    .line 33
    invoke-virtual {v2}, Labpp;->a()I

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    iput v4, v3, Labpt;->d:I

    .line 38
    .line 39
    sget-object v3, Laawq;->a:Laawq;

    .line 40
    .line 41
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    iget-object v4, p0, Lshf;->l:Lj$/time/Duration;

    .line 46
    .line 47
    invoke-virtual {v4}, Lj$/time/Duration;->getSeconds()J

    .line 48
    .line 49
    .line 50
    move-result-wide v5

    .line 51
    invoke-virtual {v3}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v7, Laawq;

    .line 57
    .line 58
    iput-wide v5, v7, Laawq;->b:J

    .line 59
    .line 60
    invoke-virtual {v4}, Lj$/time/Duration;->getNano()I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    invoke-virtual {v3}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v5, Laawq;

    .line 70
    .line 71
    iput v4, v5, Laawq;->c:I

    .line 72
    .line 73
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    check-cast v3, Laawq;

    .line 78
    .line 79
    invoke-virtual {v1}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast v4, Labpt;

    .line 85
    .line 86
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    iput-object v3, v4, Labpt;->c:Laawq;

    .line 90
    .line 91
    iget v3, v4, Labpt;->b:I

    .line 92
    .line 93
    const/4 v5, 0x1

    .line 94
    or-int/2addr v3, v5

    .line 95
    iput v3, v4, Labpt;->b:I

    .line 96
    .line 97
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    check-cast v1, Labpt;

    .line 102
    .line 103
    sget-object v3, Lshf;->a:Lxhg;

    .line 104
    .line 105
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    check-cast v3, Lxhd;

    .line 110
    .line 111
    const-string v4, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater"

    .line 112
    .line 113
    const-string v6, "executeRefreshOnBackgroundExecutor"

    .line 114
    .line 115
    const/16 v7, 0x1bf

    .line 116
    .line 117
    const-string v8, "DeviceContextMuseStatsUpdater.java"

    .line 118
    .line 119
    invoke-interface {v3, v4, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    check-cast v3, Lxhd;

    .line 124
    .line 125
    iget v4, v1, Labpt;->d:I

    .line 126
    .line 127
    const/4 v6, 0x0

    .line 128
    if-eqz v4, :cond_2

    .line 129
    .line 130
    if-eq v4, v5, :cond_1

    .line 131
    .line 132
    move-object v2, v6

    .line 133
    goto :goto_0

    .line 134
    :cond_1
    sget-object v2, Labpp;->b:Labpp;

    .line 135
    .line 136
    :cond_2
    :goto_0
    if-nez v2, :cond_3

    .line 137
    .line 138
    sget-object v2, Labpp;->c:Labpp;

    .line 139
    .line 140
    :cond_3
    const-string v4, "Querying DeviceContextService with scope=%s"

    .line 141
    .line 142
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    iget-object v2, p0, Lshf;->o:Lshe;

    .line 146
    .line 147
    iget-object v3, p0, Lshf;->m:Lj$/time/Duration;

    .line 148
    .line 149
    iget-object v4, v2, Lshe;->a:Landroid/content/Context;

    .line 150
    .line 151
    invoke-virtual {v4}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    if-eqz v4, :cond_b

    .line 156
    .line 157
    :try_start_0
    const-string v5, "com.google.android.apps.pixel.psi"

    .line 158
    .line 159
    const/4 v7, 0x0

    .line 160
    invoke-virtual {v4, v5, v7}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_1

    .line 161
    .line 162
    .line 163
    :try_start_1
    sget-object v4, Lshf;->i:Lomh;

    .line 164
    .line 165
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    check-cast v4, Ljava/lang/Boolean;

    .line 170
    .line 171
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 172
    .line 173
    .line 174
    move-result v4

    .line 175
    iget-object v5, v2, Lshe;->c:Ljava/lang/Object;

    .line 176
    .line 177
    monitor-enter v5
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 178
    :try_start_2
    iget-object v7, v2, Lshe;->d:Lacbh;

    .line 179
    .line 180
    if-eqz v7, :cond_4

    .line 181
    .line 182
    iget-boolean v8, v2, Lshe;->e:Z

    .line 183
    .line 184
    if-eq v8, v4, :cond_4

    .line 185
    .line 186
    iput-object v6, v2, Lshe;->d:Lacbh;

    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_4
    move-object v7, v6

    .line 190
    :goto_1
    iget-object v8, v2, Lshe;->d:Lacbh;

    .line 191
    .line 192
    if-eqz v8, :cond_5

    .line 193
    .line 194
    check-cast v8, Lacis;

    .line 195
    .line 196
    iget-object v8, v8, Lacis;->a:Lacbh;

    .line 197
    .line 198
    check-cast v8, Lacks;

    .line 199
    .line 200
    iget-object v8, v8, Lacks;->B:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 201
    .line 202
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 203
    .line 204
    .line 205
    move-result v8

    .line 206
    if-nez v8, :cond_5

    .line 207
    .line 208
    iget-object v8, v2, Lshe;->d:Lacbh;

    .line 209
    .line 210
    check-cast v8, Lacis;

    .line 211
    .line 212
    iget-object v8, v8, Lacis;->a:Lacbh;

    .line 213
    .line 214
    check-cast v8, Lacks;

    .line 215
    .line 216
    iget-boolean v8, v8, Lacks;->E:Z

    .line 217
    .line 218
    if-eqz v8, :cond_7

    .line 219
    .line 220
    :cond_5
    if-eqz v4, :cond_6

    .line 221
    .line 222
    iget-object v8, v2, Lshe;->a:Landroid/content/Context;

    .line 223
    .line 224
    const-string v9, "com.google.android.apps.pixel.psi"

    .line 225
    .line 226
    new-instance v10, Lxev;

    .line 227
    .line 228
    invoke-direct {v10, v9}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    iget-object v9, v2, Lshe;->b:Lycf;

    .line 232
    .line 233
    invoke-static {v8, v10, v9}, Lxku;->P(Landroid/content/Context;Lxaf;Ljava/util/concurrent/Executor;)Lacdx;

    .line 234
    .line 235
    .line 236
    move-result-object v8

    .line 237
    goto :goto_2

    .line 238
    :cond_6
    new-instance v8, Laced;

    .line 239
    .line 240
    invoke-direct {v8}, Laced;-><init>()V

    .line 241
    .line 242
    .line 243
    :goto_2
    const-string v9, "com.google.android.apps.pixel.psi"

    .line 244
    .line 245
    const-string v10, "com.google.android.apps.pixel.psi.app.tent.service.TentDeviceContextBoundService"

    .line 246
    .line 247
    invoke-static {v9, v10}, Lacdv;->b(Ljava/lang/String;Ljava/lang/String;)Lacdv;

    .line 248
    .line 249
    .line 250
    move-result-object v9

    .line 251
    iget-object v10, v2, Lshe;->a:Landroid/content/Context;

    .line 252
    .line 253
    invoke-static {v9, v10}, Labzy;->h(Lacdv;Landroid/content/Context;)Labzy;

    .line 254
    .line 255
    .line 256
    move-result-object v9

    .line 257
    iget-object v10, v2, Lshe;->b:Lycf;

    .line 258
    .line 259
    invoke-virtual {v9, v10}, Labzy;->l(Ljava/util/concurrent/Executor;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v9, v10}, Labzy;->j(Ljava/util/concurrent/ScheduledExecutorService;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v9, v8}, Labzy;->k(Lacec;)V

    .line 266
    .line 267
    .line 268
    sget-object v8, Lshf;->b:Lj$/time/Duration;

    .line 269
    .line 270
    invoke-virtual {v8}, Lj$/time/Duration;->toSeconds()J

    .line 271
    .line 272
    .line 273
    move-result-wide v10

    .line 274
    sget-object v8, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 275
    .line 276
    invoke-virtual {v9, v10, v11, v8}, Labzy;->i(JLjava/util/concurrent/TimeUnit;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v9}, Labzx;->a()Lacbh;

    .line 280
    .line 281
    .line 282
    move-result-object v8

    .line 283
    iput-object v8, v2, Lshe;->d:Lacbh;

    .line 284
    .line 285
    iput-boolean v4, v2, Lshe;->e:Z

    .line 286
    .line 287
    :cond_7
    iget-object v2, v2, Lshe;->d:Lacbh;

    .line 288
    .line 289
    monitor-exit v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 290
    if-eqz v7, :cond_8

    .line 291
    .line 292
    :try_start_3
    invoke-virtual {v7}, Lacbh;->f()V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 293
    .line 294
    .line 295
    :cond_8
    new-instance v4, Lkwd;

    .line 296
    .line 297
    const/4 v5, 0x6

    .line 298
    invoke-direct {v4, v5}, Lkwd;-><init>(I)V

    .line 299
    .line 300
    .line 301
    invoke-static {v4, v2}, Labpq;->c(Lacrr;Labza;)Lacrs;

    .line 302
    .line 303
    .line 304
    move-result-object v2

    .line 305
    check-cast v2, Labpq;

    .line 306
    .line 307
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    .line 308
    .line 309
    .line 310
    move-result-wide v3

    .line 311
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 312
    .line 313
    invoke-virtual {v2, v3, v4, v5}, Lacrs;->f(JLjava/util/concurrent/TimeUnit;)Lacrs;

    .line 314
    .line 315
    .line 316
    move-result-object v2

    .line 317
    check-cast v2, Labpq;

    .line 318
    .line 319
    iget-object v3, v2, Lacrs;->a:Labza;

    .line 320
    .line 321
    sget-object v4, Labpr;->a:Lacce;

    .line 322
    .line 323
    if-nez v4, :cond_a

    .line 324
    .line 325
    const-class v5, Labpr;

    .line 326
    .line 327
    monitor-enter v5

    .line 328
    :try_start_4
    sget-object v4, Labpr;->a:Lacce;

    .line 329
    .line 330
    if-nez v4, :cond_9

    .line 331
    .line 332
    invoke-static {}, Lacce;->c()Laccb;

    .line 333
    .line 334
    .line 335
    move-result-object v4

    .line 336
    sget-object v7, Laccd;->a:Laccd;

    .line 337
    .line 338
    iput-object v7, v4, Laccb;->c:Laccd;

    .line 339
    .line 340
    const-string v7, "wireless.android.device_context.gboard.DeviceContextService"

    .line 341
    .line 342
    const-string v8, "QueryDeviceContext"

    .line 343
    .line 344
    invoke-static {v7, v8}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v7

    .line 348
    iput-object v7, v4, Laccb;->d:Ljava/lang/String;

    .line 349
    .line 350
    invoke-virtual {v4}, Laccb;->b()V

    .line 351
    .line 352
    .line 353
    sget-object v7, Labpt;->a:Labpt;

    .line 354
    .line 355
    sget-object v8, Lacro;->a:Laawt;

    .line 356
    .line 357
    new-instance v8, Lacrm;

    .line 358
    .line 359
    invoke-direct {v8, v7}, Lacrm;-><init>(Laayi;)V

    .line 360
    .line 361
    .line 362
    iput-object v8, v4, Laccb;->a:Laccc;

    .line 363
    .line 364
    sget-object v7, Labpu;->a:Labpu;

    .line 365
    .line 366
    new-instance v8, Lacrm;

    .line 367
    .line 368
    invoke-direct {v8, v7}, Lacrm;-><init>(Laayi;)V

    .line 369
    .line 370
    .line 371
    iput-object v8, v4, Laccb;->b:Laccc;

    .line 372
    .line 373
    invoke-virtual {v4}, Laccb;->a()Lacce;

    .line 374
    .line 375
    .line 376
    move-result-object v4

    .line 377
    sput-object v4, Labpr;->a:Lacce;

    .line 378
    .line 379
    :cond_9
    monitor-exit v5

    .line 380
    goto :goto_4

    .line 381
    :goto_3
    monitor-exit v5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 382
    throw p0

    .line 383
    :catchall_0
    move-exception p0

    .line 384
    goto :goto_3

    .line 385
    :cond_a
    :goto_4
    iget-object v2, v2, Lacrs;->b:Labyz;

    .line 386
    .line 387
    invoke-virtual {v3, v4, v2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 388
    .line 389
    .line 390
    move-result-object v2

    .line 391
    invoke-static {v2, v1}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 392
    .line 393
    .line 394
    move-result-object v1

    .line 395
    goto :goto_6

    .line 396
    :goto_5
    :try_start_5
    monitor-exit v5
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 397
    :try_start_6
    throw v1
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_0

    .line 398
    :catchall_1
    move-exception v1

    .line 399
    goto :goto_5

    .line 400
    :catch_0
    move-exception v1

    .line 401
    invoke-static {v1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 402
    .line 403
    .line 404
    move-result-object v1

    .line 405
    goto :goto_6

    .line 406
    :catch_1
    sget-object v1, Lshf;->a:Lxhg;

    .line 407
    .line 408
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    check-cast v1, Lxhd;

    .line 413
    .line 414
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater$CachedBinderRpcClient"

    .line 415
    .line 416
    const-string v3, "isServiceAvailable"

    .line 417
    .line 418
    const/16 v4, 0x322

    .line 419
    .line 420
    const-string v5, "DeviceContextMuseStatsUpdater.java"

    .line 421
    .line 422
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 423
    .line 424
    .line 425
    move-result-object v1

    .line 426
    check-cast v1, Lxhd;

    .line 427
    .line 428
    const-string v2, "DeviceContextService package not found: %s"

    .line 429
    .line 430
    const-string v3, "com.google.android.apps.pixel.psi"

    .line 431
    .line 432
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    :cond_b
    invoke-static {v6}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 436
    .line 437
    .line 438
    move-result-object v1

    .line 439
    :goto_6
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 440
    .line 441
    .line 442
    move-result-object v1

    .line 443
    new-instance v2, Lnvh;

    .line 444
    .line 445
    const/16 v3, 0xc

    .line 446
    .line 447
    invoke-direct {v2, p0, v0, v3, v6}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 448
    .line 449
    .line 450
    iget-object p0, p0, Lshf;->k:Lyce;

    .line 451
    .line 452
    invoke-virtual {v1, v2, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    return-object p0
.end method
