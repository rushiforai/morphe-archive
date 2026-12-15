.class public final synthetic Ltjq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltjq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltjq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Ltjq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lvov;

    .line 12
    .line 13
    iget-object v0, v0, Lvov;->b:Lvow;

    .line 14
    .line 15
    iget-object v0, v0, Lvow;->c:Ljava/lang/Object;

    .line 16
    .line 17
    monitor-enter v0

    .line 18
    goto/16 :goto_5

    .line 19
    .line 20
    :pswitch_0
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lvoq;

    .line 23
    .line 24
    iget-object v0, p0, Lvoq;->c:Ljava/lang/String;

    .line 25
    .line 26
    iget-object v2, p0, Lvoq;->a:Landroid/content/Context;

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    invoke-virtual {v2, v0, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iput-object v0, p0, Lvoq;->e:Landroid/content/SharedPreferences;

    .line 34
    .line 35
    iget-object p0, p0, Lvoq;->e:Landroid/content/SharedPreferences;

    .line 36
    .line 37
    invoke-interface {p0}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    xor-int/2addr p0, v1

    .line 46
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    return-object v2

    .line 51
    :pswitch_1
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Lusf;

    .line 54
    .line 55
    invoke-virtual {p0}, Lusf;->g()V

    .line 56
    .line 57
    .line 58
    return-object v2

    .line 59
    :pswitch_2
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 60
    .line 61
    move-object v0, p0

    .line 62
    check-cast v0, Luoe;

    .line 63
    .line 64
    iget-object v0, v0, Luoe;->h:Luof;

    .line 65
    .line 66
    monitor-enter v0

    .line 67
    :try_start_0
    iget-object v1, v0, Luof;->d:Ljava/util/Map;

    .line 68
    .line 69
    move-object v3, p0

    .line 70
    check-cast v3, Luoe;

    .line 71
    .line 72
    iget-object v3, v3, Luoe;->a:Lulo;

    .line 73
    .line 74
    invoke-virtual {v3}, Lulo;->o()Lukd;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    invoke-interface {v1, v3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    check-cast v1, Luoe;

    .line 83
    .line 84
    if-eqz v1, :cond_0

    .line 85
    .line 86
    invoke-virtual {v1}, Luoe;->close()V

    .line 87
    .line 88
    .line 89
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 90
    monitor-enter p0

    .line 91
    :try_start_1
    move-object v0, p0

    .line 92
    check-cast v0, Luoe;

    .line 93
    .line 94
    iget-object v0, v0, Luoe;->f:Lyco;

    .line 95
    .line 96
    if-eqz v0, :cond_1

    .line 97
    .line 98
    invoke-virtual {v0, v2}, Lyco;->n(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    :cond_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 102
    sget-object v2, Lybx;->a:Lycb;

    .line 103
    .line 104
    return-object v2

    .line 105
    :goto_0
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 106
    throw v0

    .line 107
    :catchall_0
    move-exception v0

    .line 108
    goto :goto_0

    .line 109
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 110
    throw p0

    .line 111
    :catchall_1
    move-exception p0

    .line 112
    goto :goto_1

    .line 113
    :pswitch_3
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-eqz v0, :cond_3

    .line 124
    .line 125
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lycb;

    .line 130
    .line 131
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 132
    .line 133
    .line 134
    move-result v1

    .line 135
    const-string v2, "Future was expected to be done: %s"

    .line 136
    .line 137
    invoke-static {v1, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    check-cast v0, Ltxw;

    .line 145
    .line 146
    sget-object v1, Ltxw;->a:Ltxw;

    .line 147
    .line 148
    if-eq v0, v1, :cond_2

    .line 149
    .line 150
    sget-object v1, Ltxw;->b:Ltxw;

    .line 151
    .line 152
    if-eq v0, v1, :cond_2

    .line 153
    .line 154
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 155
    .line 156
    return-object v2

    .line 157
    :cond_2
    goto :goto_2

    .line 158
    :cond_3
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 159
    .line 160
    return-object v2

    .line 161
    :pswitch_4
    sget-object v0, Lwpr;->a:Lwpr;

    .line 162
    .line 163
    new-instance v3, Ltyw;

    .line 164
    .line 165
    invoke-direct {v3, v0, v0}, Ltyw;-><init>(Lwrk;Lwrk;)V

    .line 166
    .line 167
    .line 168
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Ltyt;

    .line 171
    .line 172
    iget-object v0, p0, Ltyt;->b:Lwrk;

    .line 173
    .line 174
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 175
    .line 176
    .line 177
    move-result v4

    .line 178
    if-nez v4, :cond_4

    .line 179
    .line 180
    const-string p0, "%s: Called schedulePeriodicTasksInternal when taskScheduler is not provided."

    .line 181
    .line 182
    const-string v0, "MobileDataDownload"

    .line 183
    .line 184
    invoke-static {p0, v0}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    return-object v2

    .line 188
    :cond_4
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    new-instance v4, Lwza;

    .line 193
    .line 194
    const/4 v5, 0x4

    .line 195
    invoke-direct {v4, v5}, Lwza;-><init>(I)V

    .line 196
    .line 197
    .line 198
    iget-object p0, p0, Ltyt;->d:Ltxg;

    .line 199
    .line 200
    invoke-interface {p0}, Ltxg;->c()Ltwr;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    invoke-static {v5}, Lvki;->ax(Ltwr;)Ltyy;

    .line 205
    .line 206
    .line 207
    move-result-object v5

    .line 208
    const-string v6, "MDD.CHARGING.PERIODIC.TASK"

    .line 209
    .line 210
    invoke-virtual {v4, v6, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    invoke-interface {p0}, Ltxg;->b()Ltwr;

    .line 214
    .line 215
    .line 216
    move-result-object v5

    .line 217
    invoke-static {v5}, Lvki;->ax(Ltwr;)Ltyy;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    const-string v6, "MDD.MAINTENANCE.PERIODIC.GCM.TASK"

    .line 222
    .line 223
    invoke-virtual {v4, v6, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    invoke-interface {p0}, Ltxg;->a()Ltwr;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    invoke-static {v5}, Lvki;->ax(Ltwr;)Ltyy;

    .line 231
    .line 232
    .line 233
    move-result-object v5

    .line 234
    const-string v6, "MDD.CELLULAR.CHARGING.PERIODIC.TASK"

    .line 235
    .line 236
    invoke-virtual {v4, v6, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    invoke-interface {p0}, Ltxg;->d()Ltwr;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    invoke-static {p0}, Lvki;->ax(Ltwr;)Ltyy;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    const-string v5, "MDD.WIFI.CHARGING.PERIODIC.TASK"

    .line 248
    .line 249
    invoke-virtual {v4, v5, p0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v4, v1}, Lwza;->f(Z)Lwze;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    iget-object v3, v3, Ltyw;->b:Lwrk;

    .line 257
    .line 258
    invoke-static {}, Ltza;->a()Ltyz;

    .line 259
    .line 260
    .line 261
    move-result-object v4

    .line 262
    const-string v5, "MDD.CHARGING.PERIODIC.TASK"

    .line 263
    .line 264
    iput-object v5, v4, Ltyz;->a:Ljava/lang/String;

    .line 265
    .line 266
    const-wide/16 v5, 0x5460

    .line 267
    .line 268
    invoke-virtual {v4, v5, v6}, Ltyz;->c(J)V

    .line 269
    .line 270
    .line 271
    const/4 v7, 0x3

    .line 272
    iput v7, v4, Ltyz;->e:I

    .line 273
    .line 274
    const-string v8, "MDD.CHARGING.PERIODIC.TASK"

    .line 275
    .line 276
    invoke-static {p0, v8}, Ltyt;->k(Ljava/util/Map;Ljava/lang/String;)Lwrk;

    .line 277
    .line 278
    .line 279
    move-result-object v8

    .line 280
    iput-object v8, v4, Ltyz;->b:Lwrk;

    .line 281
    .line 282
    invoke-virtual {v4, v3}, Ltyz;->b(Lwrk;)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v4}, Ltyz;->a()Ltza;

    .line 286
    .line 287
    .line 288
    move-result-object v4

    .line 289
    check-cast v0, Lqbw;

    .line 290
    .line 291
    invoke-static {v0, v4}, Lvki;->ay(Lqbw;Ltza;)V

    .line 292
    .line 293
    .line 294
    invoke-static {}, Ltza;->a()Ltyz;

    .line 295
    .line 296
    .line 297
    move-result-object v4

    .line 298
    const-string v8, "MDD.MAINTENANCE.PERIODIC.GCM.TASK"

    .line 299
    .line 300
    iput-object v8, v4, Ltyz;->a:Ljava/lang/String;

    .line 301
    .line 302
    const-wide/32 v8, 0x15180

    .line 303
    .line 304
    .line 305
    invoke-virtual {v4, v8, v9}, Ltyz;->c(J)V

    .line 306
    .line 307
    .line 308
    iput v7, v4, Ltyz;->e:I

    .line 309
    .line 310
    const-string v7, "MDD.MAINTENANCE.PERIODIC.GCM.TASK"

    .line 311
    .line 312
    invoke-static {p0, v7}, Ltyt;->k(Ljava/util/Map;Ljava/lang/String;)Lwrk;

    .line 313
    .line 314
    .line 315
    move-result-object v7

    .line 316
    iput-object v7, v4, Ltyz;->b:Lwrk;

    .line 317
    .line 318
    invoke-virtual {v4, v3}, Ltyz;->b(Lwrk;)V

    .line 319
    .line 320
    .line 321
    invoke-virtual {v4}, Ltyz;->a()Ltza;

    .line 322
    .line 323
    .line 324
    move-result-object v4

    .line 325
    invoke-static {v0, v4}, Lvki;->ay(Lqbw;Ltza;)V

    .line 326
    .line 327
    .line 328
    invoke-static {}, Ltza;->a()Ltyz;

    .line 329
    .line 330
    .line 331
    move-result-object v4

    .line 332
    const-string v7, "MDD.CELLULAR.CHARGING.PERIODIC.TASK"

    .line 333
    .line 334
    iput-object v7, v4, Ltyz;->a:Ljava/lang/String;

    .line 335
    .line 336
    invoke-virtual {v4, v5, v6}, Ltyz;->c(J)V

    .line 337
    .line 338
    .line 339
    iput v1, v4, Ltyz;->e:I

    .line 340
    .line 341
    const-string v1, "MDD.CELLULAR.CHARGING.PERIODIC.TASK"

    .line 342
    .line 343
    invoke-static {p0, v1}, Ltyt;->k(Ljava/util/Map;Ljava/lang/String;)Lwrk;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    iput-object v1, v4, Ltyz;->b:Lwrk;

    .line 348
    .line 349
    invoke-virtual {v4, v3}, Ltyz;->b(Lwrk;)V

    .line 350
    .line 351
    .line 352
    invoke-virtual {v4}, Ltyz;->a()Ltza;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    invoke-static {v0, v1}, Lvki;->ay(Lqbw;Ltza;)V

    .line 357
    .line 358
    .line 359
    invoke-static {}, Ltza;->a()Ltyz;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    const-string v4, "MDD.WIFI.CHARGING.PERIODIC.TASK"

    .line 364
    .line 365
    iput-object v4, v1, Ltyz;->a:Ljava/lang/String;

    .line 366
    .line 367
    invoke-virtual {v1, v5, v6}, Ltyz;->c(J)V

    .line 368
    .line 369
    .line 370
    const/4 v4, 0x2

    .line 371
    iput v4, v1, Ltyz;->e:I

    .line 372
    .line 373
    const-string v4, "MDD.WIFI.CHARGING.PERIODIC.TASK"

    .line 374
    .line 375
    invoke-static {p0, v4}, Ltyt;->k(Ljava/util/Map;Ljava/lang/String;)Lwrk;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    iput-object p0, v1, Ltyz;->b:Lwrk;

    .line 380
    .line 381
    invoke-virtual {v1, v3}, Ltyz;->b(Lwrk;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v1}, Ltyz;->a()Ltza;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    invoke-static {v0, p0}, Lvki;->ay(Lqbw;Ltza;)V

    .line 389
    .line 390
    .line 391
    goto :goto_6

    .line 392
    :pswitch_5
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast p0, Ltsp;

    .line 395
    .line 396
    iget-object p0, p0, Ltsp;->c:Landroid/content/Context;

    .line 397
    .line 398
    invoke-static {p0}, Lbou;->V(Landroid/content/Context;)Lcwj;

    .line 399
    .line 400
    .line 401
    move-result-object v2

    .line 402
    goto :goto_6

    .line 403
    :pswitch_6
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 404
    .line 405
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    move-object v0, v2

    .line 410
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 411
    .line 412
    .line 413
    move-result v1

    .line 414
    if-eqz v1, :cond_7

    .line 415
    .line 416
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v1

    .line 420
    check-cast v1, Lycb;

    .line 421
    .line 422
    :try_start_4
    invoke-interface {v1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 423
    .line 424
    .line 425
    move-result v3

    .line 426
    const-string v4, "Future was expected to be done: %s"

    .line 427
    .line 428
    invoke-static {v3, v4, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_4
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_4 .. :try_end_4} :catch_0

    .line 432
    .line 433
    .line 434
    goto :goto_4

    .line 435
    :catch_0
    move-exception v1

    .line 436
    if-nez v0, :cond_5

    .line 437
    .line 438
    move-object v0, v1

    .line 439
    goto :goto_4

    .line 440
    :cond_5
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 441
    .line 442
    .line 443
    move-result-object v3

    .line 444
    if-eqz v3, :cond_6

    .line 445
    .line 446
    invoke-virtual {v1}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 447
    .line 448
    .line 449
    move-result-object v3

    .line 450
    if-eqz v3, :cond_6

    .line 451
    .line 452
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 453
    .line 454
    .line 455
    move-result-object v3

    .line 456
    invoke-virtual {v1}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 457
    .line 458
    .line 459
    move-result-object v1

    .line 460
    invoke-virtual {v3, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 461
    .line 462
    .line 463
    :cond_6
    :goto_4
    goto :goto_3

    .line 464
    :cond_7
    if-eqz v0, :cond_8

    .line 465
    .line 466
    throw v0

    .line 467
    :pswitch_7
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast p0, Lojv;

    .line 470
    .line 471
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 472
    .line 473
    .line 474
    move-result-object p0

    .line 475
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 476
    .line 477
    const/16 v0, -0x27d8

    .line 478
    .line 479
    invoke-static {v0, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 484
    .line 485
    .line 486
    goto :goto_6

    .line 487
    :pswitch_8
    iget-object p0, p0, Ltjq;->a:Ljava/lang/Object;

    .line 488
    .line 489
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 490
    .line 491
    .line 492
    goto :goto_6

    .line 493
    :goto_5
    :try_start_5
    check-cast p0, Lvov;

    .line 494
    .line 495
    iput-object v2, p0, Lvov;->a:Ljava/util/List;

    .line 496
    .line 497
    monitor-exit v0

    .line 498
    :cond_8
    :goto_6
    return-object v2

    .line 499
    :goto_7
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 500
    throw p0

    .line 501
    :catchall_2
    move-exception p0

    .line 502
    goto :goto_7

    .line 503
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
