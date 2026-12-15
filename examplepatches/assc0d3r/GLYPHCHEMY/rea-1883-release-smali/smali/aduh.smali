.class public final Laduh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladst;


# static fields
.field public static final a:Laduh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Laduh;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Laduh;->a:Laduh;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ladvu;)Ladtd;
    .locals 20

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    iget-object v2, v1, Ladvu;->a:Laduv;

    .line 4
    .line 5
    monitor-enter v2

    .line 6
    :try_start_0
    iget-boolean v0, v2, Laduv;->m:Z

    .line 7
    .line 8
    if-eqz v0, :cond_45

    .line 9
    .line 10
    iget-boolean v0, v2, Laduv;->j:Z

    .line 11
    .line 12
    if-nez v0, :cond_44

    .line 13
    .line 14
    iget-boolean v0, v2, Laduv;->i:Z

    .line 15
    .line 16
    if-nez v0, :cond_44

    .line 17
    .line 18
    iget-boolean v0, v2, Laduv;->l:Z

    .line 19
    .line 20
    if-nez v0, :cond_44

    .line 21
    .line 22
    iget-boolean v0, v2, Laduv;->k:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 23
    .line 24
    if-nez v0, :cond_44

    .line 25
    .line 26
    monitor-exit v2

    .line 27
    iget-object v3, v2, Laduv;->q:Ladur;

    .line 28
    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    invoke-static {}, Lacyo;->g()V

    .line 32
    .line 33
    .line 34
    :cond_0
    const/4 v4, 0x0

    .line 35
    move-object v5, v4

    .line 36
    :goto_0
    :try_start_1
    iget-object v0, v3, Ladur;->d:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 37
    .line 38
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 39
    .line 40
    .line 41
    move-result v6

    .line 42
    if-eqz v6, :cond_1

    .line 43
    .line 44
    iget-object v6, v3, Ladur;->f:Laduz;

    .line 45
    .line 46
    invoke-virtual {v6, v4}, Laduz;->c(Laduw;)Z

    .line 47
    .line 48
    .line 49
    move-result v6

    .line 50
    if-eqz v6, :cond_42

    .line 51
    .line 52
    :cond_1
    iget-object v6, v3, Ladur;->f:Laduz;

    .line 53
    .line 54
    invoke-virtual {v6}, Laduz;->d()Z

    .line 55
    .line 56
    .line 57
    move-result v7

    .line 58
    if-nez v7, :cond_41

    .line 59
    .line 60
    iget-object v7, v3, Ladur;->a:Laduf;

    .line 61
    .line 62
    iget-object v7, v7, Laduf;->d:Lzxb;

    .line 63
    .line 64
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 65
    .line 66
    .line 67
    move-result-wide v7

    .line 68
    iget-wide v9, v3, Ladur;->c:J

    .line 69
    .line 70
    sub-long/2addr v9, v7

    .line 71
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-nez v0, :cond_2

    .line 76
    .line 77
    const-wide/16 v12, 0x0

    .line 78
    .line 79
    cmp-long v0, v9, v12

    .line 80
    .line 81
    if-lez v0, :cond_2

    .line 82
    .line 83
    move-object/from16 v18, v5

    .line 84
    .line 85
    goto/16 :goto_1b

    .line 86
    .line 87
    :cond_2
    invoke-virtual {v6, v4}, Laduz;->c(Laduw;)Z

    .line 88
    .line 89
    .line 90
    move-result v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 91
    if-eqz v0, :cond_34

    .line 92
    .line 93
    :try_start_2
    iget-object v0, v6, Laduz;->b:Laduv;

    .line 94
    .line 95
    iget-object v9, v0, Laduv;->f:Laduw;

    .line 96
    .line 97
    if-eqz v9, :cond_8

    .line 98
    .line 99
    iget-boolean v10, v6, Laduz;->c:Z

    .line 100
    .line 101
    invoke-virtual {v9, v10}, Laduw;->d(Z)Z

    .line 102
    .line 103
    .line 104
    move-result v10

    .line 105
    monitor-enter v9
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 106
    if-nez v10, :cond_3

    .line 107
    .line 108
    :try_start_3
    iget-boolean v10, v9, Laduw;->h:Z

    .line 109
    .line 110
    invoke-virtual {v9}, Laduw;->i()V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v0}, Laduv;->f()Ljava/net/Socket;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    goto :goto_1

    .line 118
    :cond_3
    iget-boolean v10, v9, Laduw;->h:Z

    .line 119
    .line 120
    if-nez v10, :cond_4

    .line 121
    .line 122
    iget-object v10, v9, Laduw;->b:Ladtg;

    .line 123
    .line 124
    iget-object v10, v10, Ladtg;->a:Ladrp;

    .line 125
    .line 126
    iget-object v10, v10, Ladrp;->i:Ladss;

    .line 127
    .line 128
    invoke-virtual {v6, v10}, Laduz;->e(Ladss;)Z

    .line 129
    .line 130
    .line 131
    move-result v10

    .line 132
    if-eqz v10, :cond_4

    .line 133
    .line 134
    move-object v0, v4

    .line 135
    goto :goto_1

    .line 136
    :cond_4
    invoke-virtual {v0}, Laduv;->f()Ljava/net/Socket;

    .line 137
    .line 138
    .line 139
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 140
    :goto_1
    :try_start_4
    monitor-exit v9

    .line 141
    iget-object v10, v6, Laduz;->b:Laduv;

    .line 142
    .line 143
    iget-object v12, v10, Laduv;->f:Laduw;

    .line 144
    .line 145
    if-eqz v12, :cond_6

    .line 146
    .line 147
    if-nez v0, :cond_5

    .line 148
    .line 149
    new-instance v0, Ladva;

    .line 150
    .line 151
    invoke-direct {v0, v9}, Ladva;-><init>(Laduw;)V

    .line 152
    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_5
    const-string v0, "Check failed."

    .line 156
    .line 157
    new-instance v6, Ljava/lang/IllegalStateException;

    .line 158
    .line 159
    invoke-direct {v6, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw v6

    .line 163
    :cond_6
    if-eqz v0, :cond_7

    .line 164
    .line 165
    invoke-static {v0}, Ladtq;->i(Ljava/net/Socket;)V

    .line 166
    .line 167
    .line 168
    :cond_7
    iget-object v0, v10, Laduv;->c:Ladso;

    .line 169
    .line 170
    :cond_8
    move-object v0, v4

    .line 171
    :goto_2
    if-nez v0, :cond_30

    .line 172
    .line 173
    invoke-virtual {v6, v4, v4}, Laduz;->b(Laduj;Ljava/util/List;)Ladva;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    if-nez v0, :cond_30

    .line 178
    .line 179
    iget-object v0, v6, Laduz;->f:Lacul;

    .line 180
    .line 181
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 182
    .line 183
    .line 184
    move-result v9

    .line 185
    if-nez v9, :cond_9

    .line 186
    .line 187
    invoke-virtual {v0}, Lacul;->removeFirst()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    check-cast v0, Ladvc;

    .line 192
    .line 193
    goto/16 :goto_15

    .line 194
    .line 195
    :cond_9
    iget-object v0, v6, Laduz;->e:Ladtg;

    .line 196
    .line 197
    if-eqz v0, :cond_a

    .line 198
    .line 199
    iput-object v4, v6, Laduz;->e:Ladtg;

    .line 200
    .line 201
    invoke-virtual {v6, v0, v4}, Laduz;->a(Ladtg;Ljava/util/List;)Laduj;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    goto :goto_3

    .line 206
    :cond_a
    iget-object v0, v6, Laduz;->g:Llhm;

    .line 207
    .line 208
    if-eqz v0, :cond_b

    .line 209
    .line 210
    invoke-virtual {v0}, Llhm;->f()Z

    .line 211
    .line 212
    .line 213
    move-result v9

    .line 214
    if-eqz v9, :cond_b

    .line 215
    .line 216
    invoke-virtual {v0}, Llhm;->e()Ladtg;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    invoke-virtual {v6, v0, v4}, Laduz;->a(Ladtg;Ljava/util/List;)Laduj;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    :goto_3
    move-object/from16 v18, v5

    .line 225
    .line 226
    move-wide/from16 v16, v7

    .line 227
    .line 228
    goto/16 :goto_14

    .line 229
    .line 230
    :cond_b
    iget-object v0, v6, Laduz;->d:Ladvd;

    .line 231
    .line 232
    if-nez v0, :cond_c

    .line 233
    .line 234
    iget-object v0, v6, Laduz;->a:Ladrp;

    .line 235
    .line 236
    new-instance v9, Ladvd;

    .line 237
    .line 238
    iget-object v10, v6, Laduz;->h:Lzxb;

    .line 239
    .line 240
    iget-object v12, v6, Laduz;->b:Laduv;

    .line 241
    .line 242
    invoke-direct {v9, v0, v10, v12}, Ladvd;-><init>(Ladrp;Lzxb;Laduv;)V

    .line 243
    .line 244
    .line 245
    iput-object v9, v6, Laduz;->d:Ladvd;

    .line 246
    .line 247
    move-object v0, v9

    .line 248
    :cond_c
    invoke-virtual {v0}, Ladvd;->a()Z

    .line 249
    .line 250
    .line 251
    move-result v9

    .line 252
    if-eqz v9, :cond_2f

    .line 253
    .line 254
    invoke-virtual {v0}, Ladvd;->a()Z

    .line 255
    .line 256
    .line 257
    move-result v9

    .line 258
    if-eqz v9, :cond_2e

    .line 259
    .line 260
    new-instance v9, Ljava/util/ArrayList;

    .line 261
    .line 262
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 263
    .line 264
    .line 265
    :goto_4
    invoke-virtual {v0}, Ladvd;->b()Z

    .line 266
    .line 267
    .line 268
    move-result v10

    .line 269
    if-eqz v10, :cond_2a

    .line 270
    .line 271
    invoke-virtual {v0}, Ladvd;->b()Z

    .line 272
    .line 273
    .line 274
    move-result v10

    .line 275
    if-eqz v10, :cond_29

    .line 276
    .line 277
    iget-object v10, v0, Ladvd;->c:Ljava/util/List;

    .line 278
    .line 279
    iget v12, v0, Ladvd;->d:I

    .line 280
    .line 281
    add-int/lit8 v13, v12, 0x1

    .line 282
    .line 283
    iput v13, v0, Ladvd;->d:I

    .line 284
    .line 285
    invoke-interface {v10, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object v10

    .line 289
    check-cast v10, Ljava/net/Proxy;

    .line 290
    .line 291
    invoke-virtual {v10}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 292
    .line 293
    .line 294
    move-result-object v12

    .line 295
    sget-object v13, Ljava/net/Proxy$Type;->DIRECT:Ljava/net/Proxy$Type;

    .line 296
    .line 297
    if-eq v12, v13, :cond_10

    .line 298
    .line 299
    invoke-virtual {v10}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 300
    .line 301
    .line 302
    move-result-object v12

    .line 303
    sget-object v13, Ljava/net/Proxy$Type;->SOCKS:Ljava/net/Proxy$Type;

    .line 304
    .line 305
    if-eq v12, v13, :cond_10

    .line 306
    .line 307
    invoke-virtual {v10}, Ljava/net/Proxy;->address()Ljava/net/SocketAddress;

    .line 308
    .line 309
    .line 310
    move-result-object v12

    .line 311
    instance-of v13, v12, Ljava/net/InetSocketAddress;

    .line 312
    .line 313
    if-eqz v13, :cond_f

    .line 314
    .line 315
    check-cast v12, Ljava/net/InetSocketAddress;

    .line 316
    .line 317
    const-string v13, "<this>"

    .line 318
    .line 319
    if-nez v12, :cond_d

    .line 320
    .line 321
    invoke-static {v13}, Lacyo;->i(Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    :cond_d
    invoke-virtual {v12}, Ljava/net/InetSocketAddress;->getAddress()Ljava/net/InetAddress;

    .line 325
    .line 326
    .line 327
    move-result-object v13

    .line 328
    if-nez v13, :cond_e

    .line 329
    .line 330
    invoke-virtual {v12}, Ljava/net/InetSocketAddress;->getHostName()Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object v13

    .line 334
    const-string v14, "getHostName(...)"

    .line 335
    .line 336
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    goto :goto_5

    .line 340
    :cond_e
    const-string v14, "getHostAddress(...)"

    .line 341
    .line 342
    invoke-virtual {v13}, Ljava/net/InetAddress;->getHostAddress()Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v13

    .line 346
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    :goto_5
    invoke-virtual {v12}, Ljava/net/InetSocketAddress;->getPort()I

    .line 350
    .line 351
    .line 352
    move-result v12

    .line 353
    goto :goto_6

    .line 354
    :cond_f
    invoke-virtual {v12}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    const-string v6, "Proxy.address() is not an InetSocketAddress: "

    .line 359
    .line 360
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    new-instance v9, Ljava/lang/IllegalArgumentException;

    .line 368
    .line 369
    invoke-virtual {v6, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    invoke-direct {v9, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    throw v9

    .line 377
    :cond_10
    iget-object v12, v0, Ladvd;->a:Ladrp;

    .line 378
    .line 379
    iget-object v12, v12, Ladrp;->i:Ladss;

    .line 380
    .line 381
    iget-object v13, v12, Ladss;->b:Ljava/lang/String;

    .line 382
    .line 383
    iget v12, v12, Ladss;->c:I

    .line 384
    .line 385
    :goto_6
    if-lez v12, :cond_28

    .line 386
    .line 387
    const/high16 v14, 0x10000

    .line 388
    .line 389
    if-ge v12, v14, :cond_28

    .line 390
    .line 391
    invoke-virtual {v10}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 392
    .line 393
    .line 394
    move-result-object v14

    .line 395
    sget-object v15, Ljava/net/Proxy$Type;->SOCKS:Ljava/net/Proxy$Type;

    .line 396
    .line 397
    if-ne v14, v15, :cond_11

    .line 398
    .line 399
    new-instance v14, Ladtg;

    .line 400
    .line 401
    iget-object v15, v0, Ladvd;->a:Ladrp;

    .line 402
    .line 403
    invoke-static {v13, v12}, Ljava/net/InetSocketAddress;->createUnresolved(Ljava/lang/String;I)Ljava/net/InetSocketAddress;

    .line 404
    .line 405
    .line 406
    move-result-object v12

    .line 407
    const-string v13, "createUnresolved(...)"

    .line 408
    .line 409
    invoke-static {v12, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    invoke-direct {v14, v15, v10, v12}, Ladtg;-><init>(Ladrp;Ljava/net/Proxy;Ljava/net/InetSocketAddress;)V

    .line 413
    .line 414
    .line 415
    invoke-static {v14}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 416
    .line 417
    .line 418
    move-result-object v10

    .line 419
    const-string v12, "singletonList(...)"

    .line 420
    .line 421
    invoke-static {v10, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 422
    .line 423
    .line 424
    goto :goto_7

    .line 425
    :cond_11
    sget-object v14, Ladtn;->a:Laday;

    .line 426
    .line 427
    if-nez v13, :cond_12

    .line 428
    .line 429
    const-string v14, "<this>"

    .line 430
    .line 431
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    :cond_12
    sget-object v14, Ladtn;->a:Laday;

    .line 435
    .line 436
    invoke-virtual {v14, v13}, Laday;->e(Ljava/lang/CharSequence;)Z

    .line 437
    .line 438
    .line 439
    move-result v14

    .line 440
    if-eqz v14, :cond_13

    .line 441
    .line 442
    new-instance v14, Ladtg;

    .line 443
    .line 444
    iget-object v15, v0, Ladvd;->a:Ladrp;

    .line 445
    .line 446
    new-instance v4, Ljava/net/InetSocketAddress;

    .line 447
    .line 448
    invoke-static {v13}, Ljava/net/InetAddress;->getByName(Ljava/lang/String;)Ljava/net/InetAddress;

    .line 449
    .line 450
    .line 451
    move-result-object v13

    .line 452
    invoke-direct {v4, v13, v12}, Ljava/net/InetSocketAddress;-><init>(Ljava/net/InetAddress;I)V

    .line 453
    .line 454
    .line 455
    invoke-direct {v14, v15, v10, v4}, Ladtg;-><init>(Ladrp;Ljava/net/Proxy;Ljava/net/InetSocketAddress;)V

    .line 456
    .line 457
    .line 458
    invoke-static {v14}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 459
    .line 460
    .line 461
    move-result-object v10

    .line 462
    const-string v4, "singletonList(...)"

    .line 463
    .line 464
    invoke-static {v10, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    :goto_7
    move-object/from16 v18, v5

    .line 468
    .line 469
    move-wide/from16 v16, v7

    .line 470
    .line 471
    goto/16 :goto_11

    .line 472
    .line 473
    :cond_13
    iget-object v4, v0, Ladvd;->b:Laduv;

    .line 474
    .line 475
    iget-object v14, v4, Laduv;->c:Ladso;

    .line 476
    .line 477
    if-nez v13, :cond_14

    .line 478
    .line 479
    const-string v14, "domainName"

    .line 480
    .line 481
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V

    .line 482
    .line 483
    .line 484
    :cond_14
    iget-object v14, v0, Ladvd;->a:Ladrp;

    .line 485
    .line 486
    iget-object v15, v14, Ladrp;->i:Ladss;

    .line 487
    .line 488
    invoke-virtual {v15}, Ladss;->j()Z

    .line 489
    .line 490
    .line 491
    move-result v15

    .line 492
    if-nez v15, :cond_15

    .line 493
    .line 494
    const/16 v15, 0x50

    .line 495
    .line 496
    if-ne v12, v15, :cond_15

    .line 497
    .line 498
    const/4 v12, -0x1

    .line 499
    goto :goto_8

    .line 500
    :cond_15
    move v15, v12

    .line 501
    :goto_8
    new-instance v11, Ladsm;

    .line 502
    .line 503
    invoke-direct {v11, v13, v12}, Ladsm;-><init>(Ljava/lang/String;I)V

    .line 504
    .line 505
    .line 506
    iget-object v12, v14, Ladrp;->a:Ladsn;

    .line 507
    .line 508
    sget-object v16, Ladxs;->c:Ladxs;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 509
    .line 510
    move-wide/from16 v16, v7

    .line 511
    .line 512
    :try_start_5
    sget-object v7, Ladve;->b:Ladve;

    .line 513
    .line 514
    new-instance v8, Ladvj;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 515
    .line 516
    move-object/from16 v18, v5

    .line 517
    .line 518
    :try_start_6
    sget-object v5, Laduf;->a:Laduf;

    .line 519
    .line 520
    invoke-direct {v8, v5, v7, v11}, Ladvj;-><init>(Laduf;Ladsn;Ladsm;)V

    .line 521
    .line 522
    .line 523
    if-nez v13, :cond_16

    .line 524
    .line 525
    const-string v5, "hostname"

    .line 526
    .line 527
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    const/4 v5, 0x0

    .line 531
    goto :goto_9

    .line 532
    :cond_16
    move-object v5, v13

    .line 533
    :goto_9
    sget-object v8, Ladxs;->c:Ladxs;

    .line 534
    .line 535
    invoke-interface {v7, v5}, Ladsn;->a(Ljava/lang/String;)Ljava/util/List;

    .line 536
    .line 537
    .line 538
    move-result-object v5

    .line 539
    new-instance v7, Ljava/util/ArrayList;

    .line 540
    .line 541
    const/16 v8, 0xa

    .line 542
    .line 543
    invoke-static {v5, v8}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 544
    .line 545
    .line 546
    move-result v11

    .line 547
    invoke-direct {v7, v11}, Ljava/util/ArrayList;-><init>(I)V

    .line 548
    .line 549
    .line 550
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 551
    .line 552
    .line 553
    move-result-object v5

    .line 554
    :goto_a
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 555
    .line 556
    .line 557
    move-result v11

    .line 558
    if-eqz v11, :cond_17

    .line 559
    .line 560
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    move-result-object v11

    .line 564
    check-cast v11, Ljava/net/InetAddress;

    .line 565
    .line 566
    new-instance v8, Ladtg;

    .line 567
    .line 568
    move-object/from16 v19, v5

    .line 569
    .line 570
    new-instance v5, Ljava/net/InetSocketAddress;

    .line 571
    .line 572
    invoke-direct {v5, v11, v15}, Ljava/net/InetSocketAddress;-><init>(Ljava/net/InetAddress;I)V

    .line 573
    .line 574
    .line 575
    invoke-direct {v8, v14, v10, v5}, Ladtg;-><init>(Ladrp;Ljava/net/Proxy;Ljava/net/InetSocketAddress;)V

    .line 576
    .line 577
    .line 578
    invoke-interface {v7, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 579
    .line 580
    .line 581
    move-object/from16 v5, v19

    .line 582
    .line 583
    goto :goto_a

    .line 584
    :cond_17
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 585
    .line 586
    .line 587
    move-result v5

    .line 588
    if-nez v5, :cond_27

    .line 589
    .line 590
    iget-object v4, v4, Laduv;->c:Ladso;

    .line 591
    .line 592
    new-instance v4, Ljava/util/ArrayList;

    .line 593
    .line 594
    invoke-interface {v7}, Ljava/util/Collection;->size()I

    .line 595
    .line 596
    .line 597
    move-result v5

    .line 598
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 599
    .line 600
    .line 601
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 602
    .line 603
    .line 604
    move-result-object v5

    .line 605
    :goto_b
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 606
    .line 607
    .line 608
    move-result v8

    .line 609
    if-eqz v8, :cond_18

    .line 610
    .line 611
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 612
    .line 613
    .line 614
    move-result-object v8

    .line 615
    check-cast v8, Ladtg;

    .line 616
    .line 617
    iget-object v8, v8, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 618
    .line 619
    invoke-virtual {v8}, Ljava/net/InetSocketAddress;->getAddress()Ljava/net/InetAddress;

    .line 620
    .line 621
    .line 622
    move-result-object v8

    .line 623
    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 624
    .line 625
    .line 626
    goto :goto_b

    .line 627
    :cond_18
    if-nez v13, :cond_19

    .line 628
    .line 629
    const-string v4, "domainName"

    .line 630
    .line 631
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 632
    .line 633
    .line 634
    :cond_19
    new-instance v4, Ljava/util/ArrayList;

    .line 635
    .line 636
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 637
    .line 638
    .line 639
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 640
    .line 641
    .line 642
    move-result-object v5

    .line 643
    :goto_c
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 644
    .line 645
    .line 646
    move-result v8

    .line 647
    if-eqz v8, :cond_1b

    .line 648
    .line 649
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object v8

    .line 653
    move-object v10, v8

    .line 654
    check-cast v10, Ladtg;

    .line 655
    .line 656
    iget-object v10, v10, Ladtg;->d:Ladzj;

    .line 657
    .line 658
    if-eqz v10, :cond_1a

    .line 659
    .line 660
    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 661
    .line 662
    .line 663
    :cond_1a
    goto :goto_c

    .line 664
    :cond_1b
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 665
    .line 666
    .line 667
    move-result v5

    .line 668
    const/4 v8, 0x1

    .line 669
    if-ne v8, v5, :cond_1c

    .line 670
    .line 671
    move-object v10, v7

    .line 672
    goto :goto_d

    .line 673
    :cond_1c
    move-object v10, v4

    .line 674
    :goto_d
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 675
    .line 676
    .line 677
    move-result v4

    .line 678
    const/4 v5, 0x2

    .line 679
    if-lt v4, v5, :cond_24

    .line 680
    .line 681
    new-instance v4, Ljava/util/ArrayList;

    .line 682
    .line 683
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 684
    .line 685
    .line 686
    new-instance v5, Ljava/util/ArrayList;

    .line 687
    .line 688
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 689
    .line 690
    .line 691
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 692
    .line 693
    .line 694
    move-result-object v7

    .line 695
    :goto_e
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 696
    .line 697
    .line 698
    move-result v8

    .line 699
    if-eqz v8, :cond_1e

    .line 700
    .line 701
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 702
    .line 703
    .line 704
    move-result-object v8

    .line 705
    move-object v11, v8

    .line 706
    check-cast v11, Ladtg;

    .line 707
    .line 708
    iget-object v11, v11, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 709
    .line 710
    invoke-virtual {v11}, Ljava/net/InetSocketAddress;->getAddress()Ljava/net/InetAddress;

    .line 711
    .line 712
    .line 713
    move-result-object v11

    .line 714
    instance-of v11, v11, Ljava/net/Inet6Address;

    .line 715
    .line 716
    if-eqz v11, :cond_1d

    .line 717
    .line 718
    invoke-virtual {v4, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 719
    .line 720
    .line 721
    goto :goto_f

    .line 722
    :cond_1d
    invoke-virtual {v5, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 723
    .line 724
    .line 725
    :goto_f
    goto :goto_e

    .line 726
    :cond_1e
    new-instance v7, Lactk;

    .line 727
    .line 728
    invoke-direct {v7, v4, v5}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 729
    .line 730
    .line 731
    iget-object v4, v7, Lactk;->a:Ljava/lang/Object;

    .line 732
    .line 733
    iget-object v5, v7, Lactk;->b:Ljava/lang/Object;

    .line 734
    .line 735
    check-cast v4, Ljava/util/List;

    .line 736
    .line 737
    check-cast v5, Ljava/util/List;

    .line 738
    .line 739
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 740
    .line 741
    .line 742
    move-result v7

    .line 743
    if-nez v7, :cond_24

    .line 744
    .line 745
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 746
    .line 747
    .line 748
    move-result v7

    .line 749
    if-nez v7, :cond_24

    .line 750
    .line 751
    sget v7, Ladto;->a:I

    .line 752
    .line 753
    if-nez v4, :cond_1f

    .line 754
    .line 755
    const-string v7, "a"

    .line 756
    .line 757
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 758
    .line 759
    .line 760
    :cond_1f
    if-nez v5, :cond_20

    .line 761
    .line 762
    const-string v7, "b"

    .line 763
    .line 764
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 765
    .line 766
    .line 767
    :cond_20
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 768
    .line 769
    .line 770
    move-result-object v4

    .line 771
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 772
    .line 773
    .line 774
    move-result-object v5

    .line 775
    new-instance v7, Lacvd;

    .line 776
    .line 777
    const/16 v8, 0xa

    .line 778
    .line 779
    invoke-direct {v7, v8}, Lacvd;-><init>(I)V

    .line 780
    .line 781
    .line 782
    :goto_10
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 783
    .line 784
    .line 785
    move-result v8

    .line 786
    if-nez v8, :cond_21

    .line 787
    .line 788
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 789
    .line 790
    .line 791
    move-result v8

    .line 792
    if-nez v8, :cond_21

    .line 793
    .line 794
    invoke-virtual {v7}, Lacvd;->f()Ljava/util/List;

    .line 795
    .line 796
    .line 797
    move-result-object v10

    .line 798
    goto :goto_11

    .line 799
    :cond_21
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 800
    .line 801
    .line 802
    move-result v8

    .line 803
    if-eqz v8, :cond_22

    .line 804
    .line 805
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 806
    .line 807
    .line 808
    move-result-object v8

    .line 809
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 810
    .line 811
    .line 812
    :cond_22
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 813
    .line 814
    .line 815
    move-result v8

    .line 816
    if-eqz v8, :cond_23

    .line 817
    .line 818
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 819
    .line 820
    .line 821
    move-result-object v8

    .line 822
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 823
    .line 824
    .line 825
    :cond_23
    goto :goto_10

    .line 826
    :cond_24
    :goto_11
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 827
    .line 828
    .line 829
    move-result-object v4

    .line 830
    :goto_12
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 831
    .line 832
    .line 833
    move-result v5

    .line 834
    if-eqz v5, :cond_26

    .line 835
    .line 836
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 837
    .line 838
    .line 839
    move-result-object v5

    .line 840
    check-cast v5, Ladtg;

    .line 841
    .line 842
    iget-object v7, v0, Ladvd;->f:Lzxb;

    .line 843
    .line 844
    invoke-virtual {v7, v5}, Lzxb;->G(Ladtg;)Z

    .line 845
    .line 846
    .line 847
    move-result v7

    .line 848
    if-eqz v7, :cond_25

    .line 849
    .line 850
    iget-object v7, v0, Ladvd;->e:Ljava/util/List;

    .line 851
    .line 852
    invoke-interface {v7, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 853
    .line 854
    .line 855
    goto :goto_13

    .line 856
    :cond_25
    invoke-interface {v9, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 857
    .line 858
    .line 859
    :goto_13
    goto :goto_12

    .line 860
    :cond_26
    invoke-interface {v9}, Ljava/util/Collection;->isEmpty()Z

    .line 861
    .line 862
    .line 863
    move-result v4

    .line 864
    if-eqz v4, :cond_2b

    .line 865
    .line 866
    move-wide/from16 v7, v16

    .line 867
    .line 868
    move-object/from16 v5, v18

    .line 869
    .line 870
    goto/16 :goto_4

    .line 871
    .line 872
    :cond_27
    new-instance v0, Ljava/net/UnknownHostException;

    .line 873
    .line 874
    new-instance v4, Ljava/lang/StringBuilder;

    .line 875
    .line 876
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 877
    .line 878
    .line 879
    invoke-virtual {v4, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 880
    .line 881
    .line 882
    const-string v5, " returned no addresses for "

    .line 883
    .line 884
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 885
    .line 886
    .line 887
    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 888
    .line 889
    .line 890
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 891
    .line 892
    .line 893
    move-result-object v4

    .line 894
    invoke-direct {v0, v4}, Ljava/net/UnknownHostException;-><init>(Ljava/lang/String;)V

    .line 895
    .line 896
    .line 897
    throw v0

    .line 898
    :catchall_0
    move-exception v0

    .line 899
    move-object/from16 v18, v5

    .line 900
    .line 901
    goto/16 :goto_16

    .line 902
    .line 903
    :cond_28
    move-object/from16 v18, v5

    .line 904
    .line 905
    move-wide/from16 v16, v7

    .line 906
    .line 907
    new-instance v0, Ljava/net/SocketException;

    .line 908
    .line 909
    new-instance v4, Ljava/lang/StringBuilder;

    .line 910
    .line 911
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 912
    .line 913
    .line 914
    const-string v5, "No route to "

    .line 915
    .line 916
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 917
    .line 918
    .line 919
    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 920
    .line 921
    .line 922
    const/16 v5, 0x3a

    .line 923
    .line 924
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 925
    .line 926
    .line 927
    invoke-virtual {v4, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 928
    .line 929
    .line 930
    const-string v5, "; port is out of range"

    .line 931
    .line 932
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 933
    .line 934
    .line 935
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 936
    .line 937
    .line 938
    move-result-object v4

    .line 939
    invoke-direct {v0, v4}, Ljava/net/SocketException;-><init>(Ljava/lang/String;)V

    .line 940
    .line 941
    .line 942
    throw v0

    .line 943
    :cond_29
    move-object/from16 v18, v5

    .line 944
    .line 945
    move-wide/from16 v16, v7

    .line 946
    .line 947
    new-instance v4, Ljava/net/SocketException;

    .line 948
    .line 949
    iget-object v5, v0, Ladvd;->a:Ladrp;

    .line 950
    .line 951
    iget-object v5, v5, Ladrp;->i:Ladss;

    .line 952
    .line 953
    iget-object v5, v5, Ladss;->b:Ljava/lang/String;

    .line 954
    .line 955
    iget-object v0, v0, Ladvd;->c:Ljava/util/List;

    .line 956
    .line 957
    new-instance v6, Ljava/lang/StringBuilder;

    .line 958
    .line 959
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 960
    .line 961
    .line 962
    const-string v7, "No route to "

    .line 963
    .line 964
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 965
    .line 966
    .line 967
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 968
    .line 969
    .line 970
    const-string v5, "; exhausted proxy configurations: "

    .line 971
    .line 972
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 973
    .line 974
    .line 975
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 976
    .line 977
    .line 978
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 979
    .line 980
    .line 981
    move-result-object v0

    .line 982
    invoke-direct {v4, v0}, Ljava/net/SocketException;-><init>(Ljava/lang/String;)V

    .line 983
    .line 984
    .line 985
    throw v4

    .line 986
    :cond_2a
    move-object/from16 v18, v5

    .line 987
    .line 988
    move-wide/from16 v16, v7

    .line 989
    .line 990
    :cond_2b
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 991
    .line 992
    .line 993
    move-result v4

    .line 994
    if-eqz v4, :cond_2c

    .line 995
    .line 996
    iget-object v0, v0, Ladvd;->e:Ljava/util/List;

    .line 997
    .line 998
    invoke-static {v9, v0}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 999
    .line 1000
    .line 1001
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 1002
    .line 1003
    .line 1004
    :cond_2c
    new-instance v0, Llhm;

    .line 1005
    .line 1006
    invoke-direct {v0, v9}, Llhm;-><init>(Ljava/util/List;)V

    .line 1007
    .line 1008
    .line 1009
    iput-object v0, v6, Laduz;->g:Llhm;

    .line 1010
    .line 1011
    invoke-virtual {v6}, Laduz;->d()Z

    .line 1012
    .line 1013
    .line 1014
    move-result v4

    .line 1015
    if-nez v4, :cond_2d

    .line 1016
    .line 1017
    invoke-virtual {v0}, Llhm;->e()Ladtg;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v4

    .line 1021
    iget-object v0, v0, Llhm;->b:Ljava/lang/Object;

    .line 1022
    .line 1023
    invoke-virtual {v6, v4, v0}, Laduz;->a(Ladtg;Ljava/util/List;)Laduj;

    .line 1024
    .line 1025
    .line 1026
    move-result-object v0

    .line 1027
    :goto_14
    iget-object v4, v0, Laduj;->b:Ljava/util/List;

    .line 1028
    .line 1029
    invoke-virtual {v6, v0, v4}, Laduz;->b(Laduj;Ljava/util/List;)Ladva;

    .line 1030
    .line 1031
    .line 1032
    move-result-object v4

    .line 1033
    if-eqz v4, :cond_31

    .line 1034
    .line 1035
    goto :goto_17

    .line 1036
    :cond_2d
    const-string v0, "Canceled"

    .line 1037
    .line 1038
    new-instance v4, Ljava/io/IOException;

    .line 1039
    .line 1040
    invoke-direct {v4, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1041
    .line 1042
    .line 1043
    throw v4

    .line 1044
    :cond_2e
    move-object/from16 v18, v5

    .line 1045
    .line 1046
    move-wide/from16 v16, v7

    .line 1047
    .line 1048
    new-instance v0, Ljava/util/NoSuchElementException;

    .line 1049
    .line 1050
    invoke-direct {v0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 1051
    .line 1052
    .line 1053
    throw v0

    .line 1054
    :cond_2f
    move-object/from16 v18, v5

    .line 1055
    .line 1056
    move-wide/from16 v16, v7

    .line 1057
    .line 1058
    const-string v0, "exhausted all routes"

    .line 1059
    .line 1060
    new-instance v4, Ljava/io/IOException;

    .line 1061
    .line 1062
    invoke-direct {v4, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1063
    .line 1064
    .line 1065
    throw v4

    .line 1066
    :cond_30
    :goto_15
    move-object/from16 v18, v5

    .line 1067
    .line 1068
    move-wide/from16 v16, v7

    .line 1069
    .line 1070
    goto :goto_18

    .line 1071
    :catchall_1
    move-exception v0

    .line 1072
    move-object/from16 v18, v5

    .line 1073
    .line 1074
    move-wide/from16 v16, v7

    .line 1075
    .line 1076
    monitor-exit v9

    .line 1077
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 1078
    :catchall_2
    move-exception v0

    .line 1079
    goto :goto_16

    .line 1080
    :catchall_3
    move-exception v0

    .line 1081
    move-object/from16 v18, v5

    .line 1082
    .line 1083
    move-wide/from16 v16, v7

    .line 1084
    .line 1085
    :goto_16
    :try_start_7
    new-instance v4, Ladup;

    .line 1086
    .line 1087
    invoke-direct {v4, v0}, Ladup;-><init>(Ljava/lang/Throwable;)V

    .line 1088
    .line 1089
    .line 1090
    :goto_17
    move-object v0, v4

    .line 1091
    :cond_31
    :goto_18
    invoke-interface {v0}, Ladvc;->i()Z

    .line 1092
    .line 1093
    .line 1094
    move-result v4

    .line 1095
    if-eqz v4, :cond_32

    .line 1096
    .line 1097
    new-instance v4, Ladvb;

    .line 1098
    .line 1099
    const/4 v5, 0x0

    .line 1100
    invoke-direct {v4, v0, v5, v5}, Ladvb;-><init>(Ladvc;Ladvc;Ljava/lang/Throwable;)V

    .line 1101
    .line 1102
    .line 1103
    goto :goto_1a

    .line 1104
    :cond_32
    instance-of v4, v0, Ladup;

    .line 1105
    .line 1106
    if-eqz v4, :cond_33

    .line 1107
    .line 1108
    check-cast v0, Ladup;

    .line 1109
    .line 1110
    iget-object v4, v0, Ladup;->a:Ladvb;

    .line 1111
    .line 1112
    goto :goto_1a

    .line 1113
    :cond_33
    iget-object v4, v3, Ladur;->d:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 1114
    .line 1115
    invoke-interface {v4, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 1116
    .line 1117
    .line 1118
    sget-object v4, Ladtq;->b:Ljava/lang/String;

    .line 1119
    .line 1120
    iget-object v5, v3, Ladur;->f:Laduz;

    .line 1121
    .line 1122
    iget-object v5, v5, Laduz;->a:Ladrp;

    .line 1123
    .line 1124
    iget-object v5, v5, Ladrp;->i:Ladss;

    .line 1125
    .line 1126
    invoke-virtual {v5}, Ladss;->e()Ljava/lang/String;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v5

    .line 1130
    new-instance v6, Ljava/lang/StringBuilder;

    .line 1131
    .line 1132
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 1133
    .line 1134
    .line 1135
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1136
    .line 1137
    .line 1138
    const-string v4, " connect "

    .line 1139
    .line 1140
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1141
    .line 1142
    .line 1143
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1144
    .line 1145
    .line 1146
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v4

    .line 1150
    iget-object v5, v3, Ladur;->a:Laduf;

    .line 1151
    .line 1152
    invoke-virtual {v5}, Laduf;->b()Ladue;

    .line 1153
    .line 1154
    .line 1155
    move-result-object v5

    .line 1156
    new-instance v6, Laduq;

    .line 1157
    .line 1158
    invoke-direct {v6, v4, v0, v3}, Laduq;-><init>(Ljava/lang/String;Ladvc;Ladur;)V

    .line 1159
    .line 1160
    .line 1161
    invoke-virtual {v5, v6}, Ladue;->f(Laduc;)V

    .line 1162
    .line 1163
    .line 1164
    goto :goto_19

    .line 1165
    :cond_34
    move-object/from16 v18, v5

    .line 1166
    .line 1167
    move-wide/from16 v16, v7

    .line 1168
    .line 1169
    :goto_19
    const/4 v4, 0x0

    .line 1170
    :goto_1a
    iget-wide v9, v3, Ladur;->b:J

    .line 1171
    .line 1172
    add-long v7, v16, v9

    .line 1173
    .line 1174
    iput-wide v7, v3, Ladur;->c:J

    .line 1175
    .line 1176
    :goto_1b
    move-object v5, v4

    .line 1177
    if-nez v5, :cond_37

    .line 1178
    .line 1179
    sget-object v0, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1180
    .line 1181
    iget-object v4, v3, Ladur;->d:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 1182
    .line 1183
    invoke-virtual {v4}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 1184
    .line 1185
    .line 1186
    move-result v5

    .line 1187
    if-nez v5, :cond_35

    .line 1188
    .line 1189
    iget-object v5, v3, Ladur;->e:Ljava/util/concurrent/BlockingQueue;

    .line 1190
    .line 1191
    invoke-interface {v5, v9, v10, v0}, Ljava/util/concurrent/BlockingQueue;->poll(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 1192
    .line 1193
    .line 1194
    move-result-object v0

    .line 1195
    move-object v5, v0

    .line 1196
    check-cast v5, Ladvb;

    .line 1197
    .line 1198
    if-nez v5, :cond_36

    .line 1199
    .line 1200
    :cond_35
    const/4 v5, 0x0

    .line 1201
    goto :goto_1c

    .line 1202
    :cond_36
    iget-object v0, v5, Ladvb;->a:Ladvc;

    .line 1203
    .line 1204
    invoke-virtual {v4, v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 1205
    .line 1206
    .line 1207
    :goto_1c
    if-nez v5, :cond_37

    .line 1208
    .line 1209
    move-object/from16 v5, v18

    .line 1210
    .line 1211
    const/4 v4, 0x0

    .line 1212
    goto/16 :goto_1f

    .line 1213
    .line 1214
    :cond_37
    invoke-virtual {v5}, Ladvb;->a()Z

    .line 1215
    .line 1216
    .line 1217
    move-result v0

    .line 1218
    if-eqz v0, :cond_3b

    .line 1219
    .line 1220
    invoke-virtual {v3}, Ladur;->a()V

    .line 1221
    .line 1222
    .line 1223
    iget-object v0, v5, Ladvb;->a:Ladvc;

    .line 1224
    .line 1225
    invoke-interface {v0}, Ladvc;->i()Z

    .line 1226
    .line 1227
    .line 1228
    move-result v4

    .line 1229
    if-nez v4, :cond_38

    .line 1230
    .line 1231
    invoke-interface {v0}, Ladvc;->d()Ladvb;

    .line 1232
    .line 1233
    .line 1234
    move-result-object v5

    .line 1235
    :cond_38
    invoke-virtual {v5}, Ladvb;->a()Z

    .line 1236
    .line 1237
    .line 1238
    move-result v0

    .line 1239
    if-eqz v0, :cond_3b

    .line 1240
    .line 1241
    iget-object v0, v5, Ladvb;->a:Ladvc;

    .line 1242
    .line 1243
    invoke-interface {v0}, Ladvc;->b()Laduw;

    .line 1244
    .line 1245
    .line 1246
    move-result-object v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 1247
    invoke-virtual {v3}, Ladur;->a()V

    .line 1248
    .line 1249
    .line 1250
    iget-object v4, v2, Laduv;->a:Ladsw;

    .line 1251
    .line 1252
    iget-object v5, v0, Laduw;->o:Ladug;

    .line 1253
    .line 1254
    iget-object v6, v0, Laduw;->g:Ladwx;

    .line 1255
    .line 1256
    if-eqz v6, :cond_39

    .line 1257
    .line 1258
    new-instance v5, Ladwy;

    .line 1259
    .line 1260
    invoke-direct {v5, v4, v0, v1, v6}, Ladwy;-><init>(Ladsw;Ladvr;Ladvu;Ladwx;)V

    .line 1261
    .line 1262
    .line 1263
    goto :goto_1d

    .line 1264
    :cond_39
    iget-object v6, v0, Laduw;->c:Ljava/net/Socket;

    .line 1265
    .line 1266
    iget v7, v1, Ladvu;->e:I

    .line 1267
    .line 1268
    invoke-virtual {v6, v7}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 1269
    .line 1270
    .line 1271
    iget-object v6, v5, Ladug;->b:Ladzi;

    .line 1272
    .line 1273
    invoke-interface {v6}, Ladzi;->jV()Laeaq;

    .line 1274
    .line 1275
    .line 1276
    move-result-object v6

    .line 1277
    int-to-long v7, v7

    .line 1278
    sget-object v9, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1279
    .line 1280
    invoke-virtual {v6, v7, v8, v9}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 1281
    .line 1282
    .line 1283
    iget-object v6, v5, Ladug;->c:Ladzh;

    .line 1284
    .line 1285
    invoke-interface {v6}, Ladzh;->jV()Laeaq;

    .line 1286
    .line 1287
    .line 1288
    move-result-object v6

    .line 1289
    iget v7, v1, Ladvu;->f:I

    .line 1290
    .line 1291
    int-to-long v7, v7

    .line 1292
    sget-object v9, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1293
    .line 1294
    invoke-virtual {v6, v7, v8, v9}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 1295
    .line 1296
    .line 1297
    new-instance v6, Ladwf;

    .line 1298
    .line 1299
    invoke-direct {v6, v4, v0, v5}, Ladwf;-><init>(Ladsw;Ladvr;Ladug;)V

    .line 1300
    .line 1301
    .line 1302
    move-object v5, v6

    .line 1303
    :goto_1d
    new-instance v0, Laduo;

    .line 1304
    .line 1305
    invoke-direct {v0, v2, v3, v5}, Laduo;-><init>(Laduv;Ladur;Ladvs;)V

    .line 1306
    .line 1307
    .line 1308
    iput-object v0, v2, Laduv;->h:Laduo;

    .line 1309
    .line 1310
    iput-object v0, v2, Laduv;->o:Laduo;

    .line 1311
    .line 1312
    monitor-enter v2

    .line 1313
    const/4 v8, 0x1

    .line 1314
    :try_start_8
    iput-boolean v8, v2, Laduv;->i:Z

    .line 1315
    .line 1316
    iput-boolean v8, v2, Laduv;->j:Z
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 1317
    .line 1318
    monitor-exit v2

    .line 1319
    iget-boolean v2, v2, Laduv;->n:Z

    .line 1320
    .line 1321
    if-nez v2, :cond_3a

    .line 1322
    .line 1323
    const v2, 0x1ffffd

    .line 1324
    .line 1325
    .line 1326
    const/4 v3, 0x0

    .line 1327
    const/4 v4, 0x0

    .line 1328
    invoke-static {v1, v3, v0, v4, v2}, Ladvu;->c(Ladvu;ILaduo;Ladsz;I)Ladvu;

    .line 1329
    .line 1330
    .line 1331
    move-result-object v0

    .line 1332
    iget-object v1, v1, Ladvu;->c:Ladsz;

    .line 1333
    .line 1334
    invoke-virtual {v0, v1}, Ladvu;->a(Ladsz;)Ladtd;

    .line 1335
    .line 1336
    .line 1337
    move-result-object v0

    .line 1338
    return-object v0

    .line 1339
    :cond_3a
    new-instance v0, Ljava/io/IOException;

    .line 1340
    .line 1341
    const-string v1, "Canceled"

    .line 1342
    .line 1343
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1344
    .line 1345
    .line 1346
    throw v0

    .line 1347
    :catchall_4
    move-exception v0

    .line 1348
    monitor-exit v2

    .line 1349
    throw v0

    .line 1350
    :cond_3b
    const/4 v4, 0x0

    .line 1351
    :try_start_9
    iget-object v0, v5, Ladvb;->c:Ljava/lang/Throwable;

    .line 1352
    .line 1353
    if-eqz v0, :cond_3e

    .line 1354
    .line 1355
    instance-of v6, v0, Ljava/io/IOException;

    .line 1356
    .line 1357
    if-eqz v6, :cond_3d

    .line 1358
    .line 1359
    if-nez v18, :cond_3c

    .line 1360
    .line 1361
    move-object v6, v0

    .line 1362
    check-cast v6, Ljava/io/IOException;

    .line 1363
    .line 1364
    goto :goto_1e

    .line 1365
    :cond_3c
    move-object/from16 v6, v18

    .line 1366
    .line 1367
    invoke-static {v6, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 1368
    .line 1369
    .line 1370
    :goto_1e
    check-cast v0, Ljava/io/IOException;

    .line 1371
    .line 1372
    instance-of v0, v0, Ladvl;

    .line 1373
    .line 1374
    if-eqz v0, :cond_3f

    .line 1375
    .line 1376
    move-object v5, v6

    .line 1377
    goto :goto_20

    .line 1378
    :cond_3d
    throw v0

    .line 1379
    :cond_3e
    move-object/from16 v6, v18

    .line 1380
    .line 1381
    :cond_3f
    iget-object v0, v5, Ladvb;->b:Ladvc;

    .line 1382
    .line 1383
    if-eqz v0, :cond_40

    .line 1384
    .line 1385
    iget-object v5, v3, Ladur;->f:Laduz;

    .line 1386
    .line 1387
    iget-object v5, v5, Laduz;->f:Lacul;

    .line 1388
    .line 1389
    invoke-virtual {v5, v0}, Lacul;->addFirst(Ljava/lang/Object;)V

    .line 1390
    .line 1391
    .line 1392
    :cond_40
    move-object v5, v6

    .line 1393
    :goto_1f
    goto/16 :goto_0

    .line 1394
    .line 1395
    :cond_41
    new-instance v0, Ljava/io/IOException;

    .line 1396
    .line 1397
    const-string v1, "Canceled"

    .line 1398
    .line 1399
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1400
    .line 1401
    .line 1402
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 1403
    :cond_42
    :goto_20
    invoke-virtual {v3}, Ladur;->a()V

    .line 1404
    .line 1405
    .line 1406
    if-nez v5, :cond_43

    .line 1407
    .line 1408
    invoke-static {}, Lacyo;->g()V

    .line 1409
    .line 1410
    .line 1411
    :cond_43
    throw v5

    .line 1412
    :catchall_5
    move-exception v0

    .line 1413
    invoke-virtual {v3}, Ladur;->a()V

    .line 1414
    .line 1415
    .line 1416
    throw v0

    .line 1417
    :cond_44
    :try_start_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1418
    .line 1419
    const-string v1, "Check failed."

    .line 1420
    .line 1421
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1422
    .line 1423
    .line 1424
    throw v0

    .line 1425
    :cond_45
    const-string v0, "released"

    .line 1426
    .line 1427
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 1428
    .line 1429
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1430
    .line 1431
    .line 1432
    throw v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 1433
    :catchall_6
    move-exception v0

    .line 1434
    monitor-exit v2

    .line 1435
    throw v0
.end method
