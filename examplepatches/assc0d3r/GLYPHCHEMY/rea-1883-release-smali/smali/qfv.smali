.class public final synthetic Lqfv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lqfv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqfv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "Unable to clean up database %s"

    .line 4
    .line 5
    iget v2, v0, Lqfv;->$cid:I

    .line 6
    .line 7
    const-string v3, ""

    .line 8
    .line 9
    const/4 v4, 0x4

    .line 10
    const/4 v5, 0x0

    .line 11
    const/4 v6, 0x3

    .line 12
    const/4 v7, 0x1

    .line 13
    const/4 v8, 0x0

    .line 14
    packed-switch v2, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 18
    .line 19
    move-object v2, v0

    .line 20
    check-cast v2, Lvpn;

    .line 21
    .line 22
    iget-object v3, v2, Lvpn;->b:Landroid/content/Context;

    .line 23
    .line 24
    move-object/from16 v4, p1

    .line 25
    .line 26
    check-cast v4, Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v3, v4}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 29
    .line 30
    .line 31
    move-result-object v10

    .line 32
    iget-boolean v4, v2, Lvpn;->m:Z

    .line 33
    .line 34
    if-nez v4, :cond_12

    .line 35
    .line 36
    iget-object v4, v2, Lvpn;->p:Lzww;

    .line 37
    .line 38
    invoke-virtual {v10}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    iget-object v4, v4, Lzww;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-interface {v4, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-eqz v4, :cond_11

    .line 49
    .line 50
    iput-boolean v7, v2, Lvpn;->m:Z

    .line 51
    .line 52
    iget-object v4, v2, Lvpn;->f:Lvpr;

    .line 53
    .line 54
    invoke-static {v3, v4}, Lvpn;->f(Landroid/content/Context;Lvpr;)Z

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    iput-boolean v4, v2, Lvpn;->n:Z

    .line 59
    .line 60
    if-eqz v4, :cond_12

    .line 61
    .line 62
    :try_start_0
    invoke-virtual {v3}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 63
    .line 64
    .line 65
    move-result-object v3
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 66
    goto/16 :goto_7

    .line 67
    .line 68
    :pswitch_0
    move-object/from16 v1, p1

    .line 69
    .line 70
    check-cast v1, Ljava/lang/String;

    .line 71
    .line 72
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v0, Lvet;

    .line 75
    .line 76
    iget-object v0, v0, Lvet;->c:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-interface {v0, v1}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    check-cast v0, [B

    .line 83
    .line 84
    invoke-static {v3, v1, v0}, Lvet;->a(Ljava/lang/String;Ljava/lang/String;[B)Lver;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    return-object v5

    .line 89
    :pswitch_1
    move-object/from16 v1, p1

    .line 90
    .line 91
    check-cast v1, Lwze;

    .line 92
    .line 93
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 94
    .line 95
    invoke-virtual {v1, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    move-object v5, v0

    .line 100
    check-cast v5, Ltyb;

    .line 101
    .line 102
    return-object v5

    .line 103
    :pswitch_2
    move-object/from16 v0, p1

    .line 104
    .line 105
    check-cast v0, Ljava/util/List;

    .line 106
    .line 107
    new-instance v1, Ltyp;

    .line 108
    .line 109
    const/16 v2, 0xa

    .line 110
    .line 111
    invoke-direct {v1, v2}, Ltyp;-><init>(I)V

    .line 112
    .line 113
    .line 114
    invoke-static {v0, v1}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    return-object v5

    .line 119
    :pswitch_3
    move-object/from16 v1, p1

    .line 120
    .line 121
    check-cast v1, Ljava/lang/Boolean;

    .line 122
    .line 123
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 128
    .line 129
    move-object v2, v0

    .line 130
    check-cast v2, Ltxq;

    .line 131
    .line 132
    iget-object v2, v2, Ltxq;->c:Ltxo;

    .line 133
    .line 134
    if-nez v2, :cond_0

    .line 135
    .line 136
    sget-object v2, Ltxo;->a:Ltxo;

    .line 137
    .line 138
    :cond_0
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    invoke-virtual {v2}, Laawz;->O()V

    .line 143
    .line 144
    .line 145
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 146
    .line 147
    check-cast v3, Ltxo;

    .line 148
    .line 149
    iget v4, v3, Ltxo;->b:I

    .line 150
    .line 151
    or-int/lit8 v4, v4, 0x40

    .line 152
    .line 153
    iput v4, v3, Ltxo;->b:I

    .line 154
    .line 155
    iput-boolean v1, v3, Ltxo;->i:Z

    .line 156
    .line 157
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    check-cast v1, Ltxo;

    .line 162
    .line 163
    check-cast v0, Laaxe;

    .line 164
    .line 165
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    invoke-virtual {v0}, Laawz;->O()V

    .line 170
    .line 171
    .line 172
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast v2, Ltxq;

    .line 175
    .line 176
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    iput-object v1, v2, Ltxq;->c:Ltxo;

    .line 180
    .line 181
    iget v1, v2, Ltxq;->b:I

    .line 182
    .line 183
    or-int/2addr v1, v7

    .line 184
    iput v1, v2, Ltxq;->b:I

    .line 185
    .line 186
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    move-object v5, v0

    .line 191
    check-cast v5, Ltxq;

    .line 192
    .line 193
    return-object v5

    .line 194
    :pswitch_4
    move-object/from16 v1, p1

    .line 195
    .line 196
    check-cast v1, Ljava/lang/Void;

    .line 197
    .line 198
    iget-object v5, v0, Lqfv;->a:Ljava/lang/Object;

    .line 199
    .line 200
    return-object v5

    .line 201
    :pswitch_5
    move-object/from16 v1, p1

    .line 202
    .line 203
    check-cast v1, Ljava/lang/Void;

    .line 204
    .line 205
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v0, Laawz;

    .line 208
    .line 209
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    move-object v5, v0

    .line 214
    check-cast v5, Ltwi;

    .line 215
    .line 216
    return-object v5

    .line 217
    :pswitch_6
    move-object/from16 v1, p1

    .line 218
    .line 219
    check-cast v1, Ltwi;

    .line 220
    .line 221
    iget-object v5, v0, Lqfv;->a:Ljava/lang/Object;

    .line 222
    .line 223
    if-eqz v1, :cond_16

    .line 224
    .line 225
    move-object v0, v5

    .line 226
    check-cast v0, Lwys;

    .line 227
    .line 228
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    return-object v5

    .line 232
    :pswitch_7
    move-object/from16 v1, p1

    .line 233
    .line 234
    check-cast v1, Ljava/util/List;

    .line 235
    .line 236
    new-instance v2, Lwys;

    .line 237
    .line 238
    invoke-direct {v2, v4}, Lwym;-><init>(I)V

    .line 239
    .line 240
    .line 241
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v0, Ltxk;

    .line 244
    .line 245
    iget-boolean v0, v0, Ltxk;->a:Z

    .line 246
    .line 247
    if-eqz v0, :cond_1

    .line 248
    .line 249
    invoke-virtual {v2, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 253
    .line 254
    .line 255
    move-result-object v5

    .line 256
    return-object v5

    .line 257
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 262
    .line 263
    .line 264
    move-result v1

    .line 265
    if-eqz v1, :cond_2

    .line 266
    .line 267
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v1

    .line 271
    check-cast v1, Luce;

    .line 272
    .line 273
    iget-object v3, v1, Luce;->a:Ltxx;

    .line 274
    .line 275
    iget-object v3, v1, Luce;->b:Ltxq;

    .line 276
    .line 277
    invoke-virtual {v2, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    goto :goto_0

    .line 281
    :cond_2
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 282
    .line 283
    .line 284
    move-result-object v5

    .line 285
    return-object v5

    .line 286
    :pswitch_8
    move-object/from16 v15, p1

    .line 287
    .line 288
    check-cast v15, Ljava/lang/Throwable;

    .line 289
    .line 290
    sget-object v1, Ltip;->a:Lxhg;

    .line 291
    .line 292
    instance-of v1, v15, Ljava/util/concurrent/TimeoutException;

    .line 293
    .line 294
    const-string v14, "SbgChecker.java"

    .line 295
    .line 296
    if-eqz v1, :cond_3

    .line 297
    .line 298
    sget-object v1, Ltip;->a:Lxhg;

    .line 299
    .line 300
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object v9

    .line 304
    const-string v12, "wrapBatchInNonPropagatingTimeoutWithCatch"

    .line 305
    .line 306
    const/16 v13, 0x1f1

    .line 307
    .line 308
    const-string v10, "Wrapped SbG availability check timed out. [SD]"

    .line 309
    .line 310
    const-string v11, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 311
    .line 312
    invoke-static/range {v9 .. v15}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 313
    .line 314
    .line 315
    sget-object v1, Lkzh;->e:Lkzh;

    .line 316
    .line 317
    goto :goto_1

    .line 318
    :cond_3
    sget-object v1, Ltip;->a:Lxhg;

    .line 319
    .line 320
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 321
    .line 322
    .line 323
    move-result-object v9

    .line 324
    const-string v12, "wrapBatchInNonPropagatingTimeoutWithCatch"

    .line 325
    .line 326
    const/16 v13, 0x1f5

    .line 327
    .line 328
    const-string v10, "Wrapped SbG availability check failed. [SD]"

    .line 329
    .line 330
    const-string v11, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 331
    .line 332
    invoke-static/range {v9 .. v15}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 333
    .line 334
    .line 335
    sget-object v1, Lkzh;->g:Lkzh;

    .line 336
    .line 337
    :goto_1
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 338
    .line 339
    new-instance v2, Lwza;

    .line 340
    .line 341
    invoke-direct {v2, v4}, Lwza;-><init>(I)V

    .line 342
    .line 343
    .line 344
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 345
    .line 346
    .line 347
    move-result v3

    .line 348
    move v4, v8

    .line 349
    :goto_2
    if-ge v4, v3, :cond_4

    .line 350
    .line 351
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v5

    .line 355
    check-cast v5, Ljava/util/Locale;

    .line 356
    .line 357
    invoke-virtual {v2, v5, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 358
    .line 359
    .line 360
    add-int/lit8 v4, v4, 0x1

    .line 361
    .line 362
    goto :goto_2

    .line 363
    :cond_4
    invoke-virtual {v2, v8}, Lwza;->f(Z)Lwze;

    .line 364
    .line 365
    .line 366
    move-result-object v5

    .line 367
    return-object v5

    .line 368
    :pswitch_9
    move-object/from16 v1, p1

    .line 369
    .line 370
    check-cast v1, Lzma;

    .line 371
    .line 372
    invoke-static {v1}, Lsay;->b(Lzma;)Lwze;

    .line 373
    .line 374
    .line 375
    move-result-object v1

    .line 376
    invoke-static {}, Lsay;->d()Lzma;

    .line 377
    .line 378
    .line 379
    move-result-object v2

    .line 380
    invoke-static {v2}, Lsay;->b(Lzma;)Lwze;

    .line 381
    .line 382
    .line 383
    move-result-object v2

    .line 384
    invoke-virtual {v1}, Lwze;->f()Lxaf;

    .line 385
    .line 386
    .line 387
    move-result-object v3

    .line 388
    invoke-virtual {v2}, Lwze;->f()Lxaf;

    .line 389
    .line 390
    .line 391
    move-result-object v4

    .line 392
    invoke-static {v3, v4}, Lxku;->l(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 393
    .line 394
    .line 395
    move-result-object v3

    .line 396
    invoke-virtual {v3}, Lxeu;->c()Lxfo;

    .line 397
    .line 398
    .line 399
    move-result-object v3

    .line 400
    :goto_3
    iget-object v4, v0, Lqfv;->a:Ljava/lang/Object;

    .line 401
    .line 402
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 403
    .line 404
    .line 405
    move-result v6

    .line 406
    if-eqz v6, :cond_6

    .line 407
    .line 408
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v6

    .line 412
    check-cast v6, Ljava/lang/String;

    .line 413
    .line 414
    invoke-virtual {v1, v6}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    move-result-object v6

    .line 418
    check-cast v6, Lzlz;

    .line 419
    .line 420
    if-eqz v6, :cond_5

    .line 421
    .line 422
    check-cast v4, Lsay;

    .line 423
    .line 424
    invoke-virtual {v4, v6}, Lsay;->e(Lzlz;)V

    .line 425
    .line 426
    .line 427
    iget-object v4, v4, Lsay;->e:Landroid/content/Context;

    .line 428
    .line 429
    iget-object v6, v6, Lzlz;->c:Ljava/lang/String;

    .line 430
    .line 431
    sget-object v9, Lskp;->b:Lskp;

    .line 432
    .line 433
    invoke-static {v4, v6}, Lnrp;->ae(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 434
    .line 435
    .line 436
    move-result-object v4

    .line 437
    invoke-virtual {v9, v4, v5}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 438
    .line 439
    .line 440
    :cond_5
    goto :goto_3

    .line 441
    :cond_6
    invoke-virtual {v2}, Lwze;->d()Lwyn;

    .line 442
    .line 443
    .line 444
    move-result-object v0

    .line 445
    invoke-virtual {v0}, Lwyn;->k()Lxfo;

    .line 446
    .line 447
    .line 448
    move-result-object v0

    .line 449
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 450
    .line 451
    .line 452
    move-result v1

    .line 453
    if-eqz v1, :cond_c

    .line 454
    .line 455
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 456
    .line 457
    .line 458
    move-result-object v1

    .line 459
    check-cast v1, Lzlz;

    .line 460
    .line 461
    move-object v3, v4

    .line 462
    check-cast v3, Lsay;

    .line 463
    .line 464
    iget-object v6, v3, Lsay;->e:Landroid/content/Context;

    .line 465
    .line 466
    iget-object v9, v1, Lzlz;->c:Ljava/lang/String;

    .line 467
    .line 468
    iget-object v10, v1, Lzlz;->f:Lzly;

    .line 469
    .line 470
    if-nez v10, :cond_7

    .line 471
    .line 472
    sget-object v10, Lzly;->a:Lzly;

    .line 473
    .line 474
    :cond_7
    iget-object v10, v10, Lzly;->c:Ljava/lang/String;

    .line 475
    .line 476
    invoke-static {v6, v9}, Lnrp;->ae(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 477
    .line 478
    .line 479
    move-result-object v6

    .line 480
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 481
    .line 482
    .line 483
    move-result v9

    .line 484
    if-eqz v9, :cond_a

    .line 485
    .line 486
    invoke-virtual {v6}, Ljava/io/File;->isDirectory()Z

    .line 487
    .line 488
    .line 489
    move-result v9

    .line 490
    if-eqz v9, :cond_a

    .line 491
    .line 492
    invoke-virtual {v6}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 493
    .line 494
    .line 495
    move-result-object v6

    .line 496
    if-eqz v6, :cond_a

    .line 497
    .line 498
    move v9, v8

    .line 499
    move v11, v9

    .line 500
    :goto_5
    array-length v12, v6

    .line 501
    if-ge v9, v12, :cond_9

    .line 502
    .line 503
    aget-object v12, v6, v9

    .line 504
    .line 505
    invoke-virtual {v12}, Ljava/io/File;->isDirectory()Z

    .line 506
    .line 507
    .line 508
    move-result v13

    .line 509
    if-eqz v13, :cond_8

    .line 510
    .line 511
    invoke-virtual {v12}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 512
    .line 513
    .line 514
    move-result-object v13

    .line 515
    invoke-virtual {v13, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    move-result v13

    .line 519
    if-nez v13, :cond_8

    .line 520
    .line 521
    sget-object v11, Lskp;->b:Lskp;

    .line 522
    .line 523
    invoke-virtual {v11, v12, v5}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 524
    .line 525
    .line 526
    move v11, v7

    .line 527
    :cond_8
    add-int/lit8 v9, v9, 0x1

    .line 528
    .line 529
    goto :goto_5

    .line 530
    :cond_9
    if-eqz v11, :cond_a

    .line 531
    .line 532
    sget-object v6, Lsay;->a:Lxhg;

    .line 533
    .line 534
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 535
    .line 536
    .line 537
    move-result-object v6

    .line 538
    check-cast v6, Lxhd;

    .line 539
    .line 540
    const/16 v9, 0x1b6

    .line 541
    .line 542
    const-string v10, "LocalComputationTaskManager.java"

    .line 543
    .line 544
    const-string v11, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager"

    .line 545
    .line 546
    const-string v12, "deleteObsoleteTaskWorkingDirs"

    .line 547
    .line 548
    invoke-interface {v6, v11, v12, v9, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 549
    .line 550
    .line 551
    move-result-object v6

    .line 552
    check-cast v6, Lxhd;

    .line 553
    .line 554
    iget-object v9, v1, Lzlz;->c:Ljava/lang/String;

    .line 555
    .line 556
    const-string v10, "Obsolete working directories and artifacts deleted for the task %s."

    .line 557
    .line 558
    invoke-interface {v6, v10, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 559
    .line 560
    .line 561
    :cond_a
    invoke-virtual {v3, v1}, Lsay;->k(Lzlz;)Z

    .line 562
    .line 563
    .line 564
    move-result v6

    .line 565
    if-eqz v6, :cond_b

    .line 566
    .line 567
    invoke-virtual {v3, v1}, Lsay;->h(Lzlz;)V

    .line 568
    .line 569
    .line 570
    invoke-virtual {v3, v1}, Lsay;->j(Lzlz;)V

    .line 571
    .line 572
    .line 573
    invoke-virtual {v3, v1}, Lsay;->g(Lzlz;)V

    .line 574
    .line 575
    .line 576
    goto :goto_6

    .line 577
    :cond_b
    invoke-virtual {v3, v1}, Lsay;->e(Lzlz;)V

    .line 578
    .line 579
    .line 580
    :goto_6
    goto/16 :goto_4

    .line 581
    .line 582
    :cond_c
    move-object v5, v2

    .line 583
    return-object v5

    .line 584
    :pswitch_a
    move-object/from16 v1, p1

    .line 585
    .line 586
    check-cast v1, Ljava/lang/Void;

    .line 587
    .line 588
    invoke-static {}, Lqbp;->r()Lqbd;

    .line 589
    .line 590
    .line 591
    move-result-object v1

    .line 592
    invoke-virtual {v1, v8}, Lqbd;->b(Z)V

    .line 593
    .line 594
    .line 595
    invoke-virtual {v1}, Lqbd;->a()Lqbp;

    .line 596
    .line 597
    .line 598
    move-result-object v11

    .line 599
    sget-object v8, Lsay;->b:Lona;

    .line 600
    .line 601
    new-instance v9, Lrzm;

    .line 602
    .line 603
    const/16 v1, 0x9

    .line 604
    .line 605
    invoke-direct {v9, v1}, Lrzm;-><init>(I)V

    .line 606
    .line 607
    .line 608
    new-instance v14, Lrvg;

    .line 609
    .line 610
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 611
    .line 612
    invoke-direct {v14, v0, v6}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 613
    .line 614
    .line 615
    move-object v1, v0

    .line 616
    check-cast v1, Lsay;

    .line 617
    .line 618
    iget-object v7, v1, Lsay;->g:Lqbu;

    .line 619
    .line 620
    const-string v10, "nebulae-lc-artifacts"

    .line 621
    .line 622
    const/4 v13, 0x0

    .line 623
    move-object v12, v11

    .line 624
    invoke-virtual/range {v7 .. v14}, Lqbu;->d(Lona;Lwqz;Ljava/lang/String;Lqbp;Lqbp;Lqbt;Ljava/util/function/Consumer;)V

    .line 625
    .line 626
    .line 627
    sget-object v8, Lsay;->c:Lona;

    .line 628
    .line 629
    new-instance v9, Lrhm;

    .line 630
    .line 631
    invoke-direct {v9, v6}, Lrhm;-><init>(I)V

    .line 632
    .line 633
    .line 634
    new-instance v14, Lrvg;

    .line 635
    .line 636
    invoke-direct {v14, v0, v6}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 637
    .line 638
    .line 639
    const-string v10, "nebulae-lc-sideloaded-artifacts"

    .line 640
    .line 641
    invoke-virtual/range {v7 .. v14}, Lqbu;->d(Lona;Lwqz;Ljava/lang/String;Lqbp;Lqbp;Lqbt;Ljava/util/function/Consumer;)V

    .line 642
    .line 643
    .line 644
    return-object v5

    .line 645
    :pswitch_b
    move-object/from16 v1, p1

    .line 646
    .line 647
    check-cast v1, Lqnx;

    .line 648
    .line 649
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 650
    .line 651
    invoke-interface {v0}, Lrpm;->e()Lwrk;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 656
    .line 657
    invoke-virtual {v0, v2}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    move-result-object v0

    .line 661
    check-cast v0, Ljava/lang/Boolean;

    .line 662
    .line 663
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 664
    .line 665
    .line 666
    move-result v0

    .line 667
    sget-object v2, Lrph;->a:Lrph;

    .line 668
    .line 669
    new-instance v2, Lrpg;

    .line 670
    .line 671
    invoke-direct {v2, v0}, Lrpg;-><init>(Z)V

    .line 672
    .line 673
    .line 674
    new-instance v0, Lqbv;

    .line 675
    .line 676
    const/16 v4, 0xd

    .line 677
    .line 678
    invoke-direct {v0, v4}, Lqbv;-><init>(I)V

    .line 679
    .line 680
    .line 681
    invoke-static {v1, v2, v0}, Lpjh;->ck(Lqnx;Lqnj;Lwqz;)Lqnk;

    .line 682
    .line 683
    .line 684
    move-result-object v0

    .line 685
    check-cast v0, Lrph;

    .line 686
    .line 687
    iget-object v1, v0, Lrph;->c:Lqnx;

    .line 688
    .line 689
    invoke-static {v1}, Lpjh;->cm(Lqnx;)Z

    .line 690
    .line 691
    .line 692
    move-result v2

    .line 693
    if-eqz v2, :cond_f

    .line 694
    .line 695
    invoke-static {v1}, Lpjh;->cm(Lqnx;)Z

    .line 696
    .line 697
    .line 698
    move-result v1

    .line 699
    if-eqz v1, :cond_d

    .line 700
    .line 701
    iget-object v1, v0, Lrph;->b:Ljava/lang/String;

    .line 702
    .line 703
    const-string v2, "0"

    .line 704
    .line 705
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 706
    .line 707
    .line 708
    move-result v2

    .line 709
    if-nez v2, :cond_d

    .line 710
    .line 711
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 712
    .line 713
    .line 714
    move-result v1

    .line 715
    if-eqz v1, :cond_e

    .line 716
    .line 717
    :cond_d
    move v7, v8

    .line 718
    :cond_e
    new-instance v5, Lorq;

    .line 719
    .line 720
    invoke-direct {v5, v0, v7}, Lorq;-><init>(Ljava/lang/Object;Z)V

    .line 721
    .line 722
    .line 723
    return-object v5

    .line 724
    :cond_f
    new-instance v1, Lqnl;

    .line 725
    .line 726
    invoke-direct {v1, v0}, Lqnl;-><init>(Lqnk;)V

    .line 727
    .line 728
    .line 729
    throw v1

    .line 730
    :pswitch_c
    move-object/from16 v1, p1

    .line 731
    .line 732
    check-cast v1, Lysr;

    .line 733
    .line 734
    new-instance v5, Lqob;

    .line 735
    .line 736
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 737
    .line 738
    .line 739
    move-result-object v2

    .line 740
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 741
    .line 742
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 743
    .line 744
    check-cast v0, Lqnq;

    .line 745
    .line 746
    invoke-direct {v5, v1, v0, v2}, Lqob;-><init>(Lysr;Lqnq;Ljava/util/concurrent/Executor;)V

    .line 747
    .line 748
    .line 749
    return-object v5

    .line 750
    :pswitch_d
    move-object/from16 v1, p1

    .line 751
    .line 752
    check-cast v1, Lwyx;

    .line 753
    .line 754
    sget-object v2, Lqbo;->a:Lxhg;

    .line 755
    .line 756
    if-eqz v1, :cond_16

    .line 757
    .line 758
    iget-object v0, v0, Lqfv;->a:Ljava/lang/Object;

    .line 759
    .line 760
    new-instance v2, Lpjz;

    .line 761
    .line 762
    invoke-direct {v2, v0, v6}, Lpjz;-><init>(Ljava/lang/Object;I)V

    .line 763
    .line 764
    .line 765
    invoke-static {v1, v2}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 766
    .line 767
    .line 768
    return-object v5

    .line 769
    :pswitch_e
    move-object/from16 v0, p1

    .line 770
    .line 771
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 772
    .line 773
    sget-object v1, Lqfy;->a:Lxhg;

    .line 774
    .line 775
    if-nez v0, :cond_10

    .line 776
    .line 777
    const-string v1, "p0"

    .line 778
    .line 779
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 780
    .line 781
    .line 782
    :cond_10
    new-instance v1, Lwza;

    .line 783
    .line 784
    invoke-direct {v1, v4}, Lwza;-><init>(I)V

    .line 785
    .line 786
    .line 787
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    .line 788
    .line 789
    invoke-virtual {v1, v2}, Lwza;->j(Ljava/util/Map;)V

    .line 790
    .line 791
    .line 792
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    .line 793
    .line 794
    invoke-virtual {v1, v0}, Lwza;->j(Ljava/util/Map;)V

    .line 795
    .line 796
    .line 797
    invoke-virtual {v1, v8}, Lwza;->f(Z)Lwze;

    .line 798
    .line 799
    .line 800
    move-result-object v5

    .line 801
    return-object v5

    .line 802
    :goto_7
    if-eqz v3, :cond_12

    .line 803
    .line 804
    :try_start_1
    invoke-virtual {v10}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 805
    .line 806
    .line 807
    move-result-object v4

    .line 808
    invoke-virtual {v3}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 809
    .line 810
    .line 811
    move-result-object v3

    .line 812
    invoke-virtual {v4, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 813
    .line 814
    .line 815
    move-result v3

    .line 816
    move-object v4, v0

    .line 817
    check-cast v4, Lvpn;

    .line 818
    .line 819
    iput-boolean v3, v4, Lvpn;->n:Z
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 820
    .line 821
    goto :goto_8

    .line 822
    :cond_11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 823
    .line 824
    const-string v1, "DB "

    .line 825
    .line 826
    const-string v2, " opened from different AsyncSQLiteOpenHelper. Are you missing a scope on your binding?"

    .line 827
    .line 828
    invoke-static {v5, v1, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 829
    .line 830
    .line 831
    move-result-object v1

    .line 832
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 833
    .line 834
    .line 835
    throw v0

    .line 836
    :catch_0
    :cond_12
    :goto_8
    iget-object v3, v2, Lvpn;->g:Ljava/util/Set;

    .line 837
    .line 838
    invoke-interface {v3}, Ljava/util/Set;->isEmpty()Z

    .line 839
    .line 840
    .line 841
    move-result v4

    .line 842
    if-nez v4, :cond_15

    .line 843
    .line 844
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 845
    .line 846
    .line 847
    move-result-object v3

    .line 848
    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 849
    .line 850
    .line 851
    move-result v4

    .line 852
    if-eqz v4, :cond_15

    .line 853
    .line 854
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 855
    .line 856
    .line 857
    move-result-object v4

    .line 858
    check-cast v4, Ljava/lang/ref/WeakReference;

    .line 859
    .line 860
    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 861
    .line 862
    .line 863
    move-result-object v4

    .line 864
    check-cast v4, Landroid/database/sqlite/SQLiteDatabase;

    .line 865
    .line 866
    if-eqz v4, :cond_13

    .line 867
    .line 868
    invoke-virtual {v4}, Landroid/database/sqlite/SQLiteDatabase;->isOpen()Z

    .line 869
    .line 870
    .line 871
    move-result v5

    .line 872
    if-eqz v5, :cond_14

    .line 873
    .line 874
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 875
    .line 876
    invoke-virtual {v4}, Landroid/database/sqlite/SQLiteDatabase;->getPath()Ljava/lang/String;

    .line 877
    .line 878
    .line 879
    move-result-object v1

    .line 880
    new-instance v2, Ljava/lang/StringBuilder;

    .line 881
    .line 882
    const-string v3, "Open database reference to "

    .line 883
    .line 884
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 885
    .line 886
    .line 887
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 888
    .line 889
    .line 890
    const-string v1, " already exists. Follow instructions in source to file a bug against TikTok."

    .line 891
    .line 892
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 893
    .line 894
    .line 895
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 896
    .line 897
    .line 898
    move-result-object v1

    .line 899
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 900
    .line 901
    .line 902
    throw v0

    .line 903
    :cond_13
    invoke-interface {v3}, Ljava/util/Iterator;->remove()V

    .line 904
    .line 905
    .line 906
    :cond_14
    goto :goto_9

    .line 907
    :cond_15
    :try_start_2
    move-object v3, v0

    .line 908
    check-cast v3, Lvpn;

    .line 909
    .line 910
    iget-object v9, v3, Lvpn;->b:Landroid/content/Context;

    .line 911
    .line 912
    move-object v3, v0

    .line 913
    check-cast v3, Lvpn;

    .line 914
    .line 915
    iget-object v11, v3, Lvpn;->f:Lvpr;

    .line 916
    .line 917
    move-object v3, v0

    .line 918
    check-cast v3, Lvpn;

    .line 919
    .line 920
    iget-object v12, v3, Lvpn;->c:Lwrk;

    .line 921
    .line 922
    move-object v3, v0

    .line 923
    check-cast v3, Lvpn;

    .line 924
    .line 925
    iget-object v13, v3, Lvpn;->d:Ljava/util/List;

    .line 926
    .line 927
    move-object v3, v0

    .line 928
    check-cast v3, Lvpn;

    .line 929
    .line 930
    iget-object v14, v3, Lvpn;->e:Ljava/util/List;

    .line 931
    .line 932
    invoke-static/range {v9 .. v14}, Lvpn;->a(Landroid/content/Context;Ljava/io/File;Lvpr;Lwrk;Ljava/util/List;Ljava/util/List;)Landroid/database/sqlite/SQLiteDatabase;

    .line 933
    .line 934
    .line 935
    move-result-object v1
    :try_end_2
    .catch Lvpj; {:try_start_2 .. :try_end_2} :catch_1
    .catch Lvpm; {:try_start_2 .. :try_end_2} :catch_1
    .catch Lvpl; {:try_start_2 .. :try_end_2} :catch_1

    .line 936
    goto :goto_a

    .line 937
    :catch_1
    :try_start_3
    move-object v3, v0

    .line 938
    check-cast v3, Lvpn;

    .line 939
    .line 940
    iget-object v9, v3, Lvpn;->b:Landroid/content/Context;

    .line 941
    .line 942
    move-object v3, v0

    .line 943
    check-cast v3, Lvpn;

    .line 944
    .line 945
    iget-object v11, v3, Lvpn;->f:Lvpr;

    .line 946
    .line 947
    move-object v3, v0

    .line 948
    check-cast v3, Lvpn;

    .line 949
    .line 950
    iget-object v12, v3, Lvpn;->c:Lwrk;

    .line 951
    .line 952
    move-object v3, v0

    .line 953
    check-cast v3, Lvpn;

    .line 954
    .line 955
    iget-object v13, v3, Lvpn;->d:Ljava/util/List;

    .line 956
    .line 957
    move-object v3, v0

    .line 958
    check-cast v3, Lvpn;

    .line 959
    .line 960
    iget-object v14, v3, Lvpn;->e:Ljava/util/List;

    .line 961
    .line 962
    invoke-static/range {v9 .. v14}, Lvpn;->a(Landroid/content/Context;Ljava/io/File;Lvpr;Lwrk;Ljava/util/List;Ljava/util/List;)Landroid/database/sqlite/SQLiteDatabase;

    .line 963
    .line 964
    .line 965
    move-result-object v1
    :try_end_3
    .catch Lvpm; {:try_start_3 .. :try_end_3} :catch_3
    .catch Lvpl; {:try_start_3 .. :try_end_3} :catch_2

    .line 966
    :goto_a
    move-object v5, v1

    .line 967
    iget-object v1, v2, Lvpn;->g:Ljava/util/Set;

    .line 968
    .line 969
    new-instance v3, Ljava/lang/ref/WeakReference;

    .line 970
    .line 971
    invoke-direct {v3, v5}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 972
    .line 973
    .line 974
    invoke-interface {v1, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 975
    .line 976
    .line 977
    iget-object v1, v2, Lvpn;->b:Landroid/content/Context;

    .line 978
    .line 979
    invoke-virtual {v1, v0}, Landroid/content/Context;->registerComponentCallbacks(Landroid/content/ComponentCallbacks;)V

    .line 980
    .line 981
    .line 982
    :cond_16
    return-object v5

    .line 983
    :catch_2
    move-exception v0

    .line 984
    move-object/from16 v17, v0

    .line 985
    .line 986
    sget-object v0, Lvpn;->a:Lxhg;

    .line 987
    .line 988
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 989
    .line 990
    .line 991
    move-result-object v11

    .line 992
    const/16 v15, 0x1d2

    .line 993
    .line 994
    const-string v16, "AsyncSQLiteOpenHelper.java"

    .line 995
    .line 996
    const-string v12, "Fatal Exception when trying to upgrade database. Proceeding to delete."

    .line 997
    .line 998
    const-string v13, "com/google/android/libraries/storage/sqlite/AsyncSQLiteOpenHelper"

    .line 999
    .line 1000
    const-string v14, "innerOpenDatabase"

    .line 1001
    .line 1002
    invoke-static/range {v11 .. v17}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1003
    .line 1004
    .line 1005
    move-object/from16 v0, v17

    .line 1006
    .line 1007
    :try_start_4
    new-instance v2, Ljava/io/File;

    .line 1008
    .line 1009
    invoke-virtual {v10}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1010
    .line 1011
    .line 1012
    move-result-object v3

    .line 1013
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v3

    .line 1017
    const-string v4, "-wal"

    .line 1018
    .line 1019
    invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v3

    .line 1023
    invoke-direct {v2, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 1024
    .line 1025
    .line 1026
    new-instance v3, Ljava/io/File;

    .line 1027
    .line 1028
    invoke-virtual {v10}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v4

    .line 1032
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v4

    .line 1036
    const-string v5, "-journal"

    .line 1037
    .line 1038
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v4

    .line 1042
    invoke-direct {v3, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 1043
    .line 1044
    .line 1045
    new-instance v4, Ljava/io/File;

    .line 1046
    .line 1047
    invoke-virtual {v10}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1048
    .line 1049
    .line 1050
    move-result-object v5

    .line 1051
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v5

    .line 1055
    const-string v6, "-shm"

    .line 1056
    .line 1057
    invoke-virtual {v5, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v5

    .line 1061
    invoke-direct {v4, v5}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 1062
    .line 1063
    .line 1064
    :try_start_5
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 1065
    .line 1066
    .line 1067
    move-result v5

    .line 1068
    if-eqz v5, :cond_17

    .line 1069
    .line 1070
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 1071
    .line 1072
    .line 1073
    move-result v2

    .line 1074
    if-eqz v2, :cond_1a

    .line 1075
    .line 1076
    :cond_17
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 1077
    .line 1078
    .line 1079
    move-result v2

    .line 1080
    if-eqz v2, :cond_18

    .line 1081
    .line 1082
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 1083
    .line 1084
    .line 1085
    move-result v2

    .line 1086
    if-eqz v2, :cond_1a

    .line 1087
    .line 1088
    :cond_18
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    .line 1089
    .line 1090
    .line 1091
    move-result v2

    .line 1092
    if-eqz v2, :cond_19

    .line 1093
    .line 1094
    invoke-virtual {v4}, Ljava/io/File;->delete()Z

    .line 1095
    .line 1096
    .line 1097
    move-result v2

    .line 1098
    if-eqz v2, :cond_1a

    .line 1099
    .line 1100
    :cond_19
    invoke-virtual {v10}, Ljava/io/File;->delete()Z

    .line 1101
    .line 1102
    .line 1103
    move-result v2

    .line 1104
    if-nez v2, :cond_1b

    .line 1105
    .line 1106
    :cond_1a
    new-instance v0, Lvpk;

    .line 1107
    .line 1108
    invoke-virtual {v10}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v2

    .line 1112
    new-array v3, v7, [Ljava/lang/Object;

    .line 1113
    .line 1114
    aput-object v2, v3, v8

    .line 1115
    .line 1116
    invoke-static {v1, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v2

    .line 1120
    invoke-direct {v0, v2}, Lvpk;-><init>(Ljava/lang/String;)V

    .line 1121
    .line 1122
    .line 1123
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 1124
    :cond_1b
    new-instance v1, Lvpj;

    .line 1125
    .line 1126
    const-string v2, "Failed to open the database with an unrecoverable Exception. Deleted its files so the next open attempt will create a new instance."

    .line 1127
    .line 1128
    invoke-direct {v1, v2, v0}, Lvpj;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1129
    .line 1130
    .line 1131
    throw v1

    .line 1132
    :catchall_0
    move-exception v0

    .line 1133
    :try_start_6
    new-instance v2, Lvpk;

    .line 1134
    .line 1135
    invoke-virtual {v10}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1136
    .line 1137
    .line 1138
    move-result-object v3

    .line 1139
    new-array v4, v7, [Ljava/lang/Object;

    .line 1140
    .line 1141
    aput-object v3, v4, v8

    .line 1142
    .line 1143
    invoke-static {v1, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1144
    .line 1145
    .line 1146
    move-result-object v1

    .line 1147
    invoke-direct {v2, v1, v0}, Lvpk;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1148
    .line 1149
    .line 1150
    throw v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 1151
    :catchall_1
    move-exception v0

    .line 1152
    new-instance v1, Lvpj;

    .line 1153
    .line 1154
    const-string v2, "Recovery by deletion failed."

    .line 1155
    .line 1156
    invoke-direct {v1, v2, v0}, Lvpj;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1157
    .line 1158
    .line 1159
    throw v1

    .line 1160
    :catch_3
    move-exception v0

    .line 1161
    new-instance v1, Lvpj;

    .line 1162
    .line 1163
    const-string v2, "Probably-recoverable database upgrade failure."

    .line 1164
    .line 1165
    invoke-direct {v1, v2, v0}, Lvpj;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1166
    .line 1167
    .line 1168
    throw v1

    .line 1169
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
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
