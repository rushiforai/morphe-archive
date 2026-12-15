.class public final synthetic Ltim;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ltim;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltim;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ltim;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Ltim;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltim;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltim;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 13

    .line 1
    iget v0, p0, Ltim;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_a

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x1

    .line 8
    if-eq v0, v3, :cond_9

    .line 9
    .line 10
    const/4 v4, 0x5

    .line 11
    const/4 v5, 0x2

    .line 12
    if-eq v0, v5, :cond_8

    .line 13
    .line 14
    const/4 v1, 0x3

    .line 15
    if-eq v0, v1, :cond_7

    .line 16
    .line 17
    const/4 v6, 0x4

    .line 18
    if-eq v0, v6, :cond_3

    .line 19
    .line 20
    if-eq v0, v4, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Ltim;->a:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object p0, p0, Ltim;->b:Ljava/lang/Object;

    .line 25
    .line 26
    :try_start_0
    check-cast p0, Lysr;

    .line 27
    .line 28
    iget-object p0, p0, Lysr;->c:Ljava/lang/Object;

    .line 29
    .line 30
    invoke-interface {p0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Map;->size()I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    .line 35
    .line 36
    sget-object p0, Lybx;->a:Lycb;

    .line 37
    .line 38
    return-object p0

    .line 39
    :catch_0
    move-exception v0

    .line 40
    move-object p0, v0

    .line 41
    new-array v0, v5, [Ljava/lang/Object;

    .line 42
    .line 43
    const-string v4, "DownloadFutureMap"

    .line 44
    .line 45
    aput-object v4, v0, v2

    .line 46
    .line 47
    aput-object v1, v0, v3

    .line 48
    .line 49
    const-string v1, "%s: Failed to remove download future (%s) from map"

    .line 50
    .line 51
    invoke-static {p0, v1, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    new-instance v0, Lyco;

    .line 55
    .line 56
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_1

    .line 60
    .line 61
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 62
    .line 63
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 64
    .line 65
    .line 66
    :goto_0
    iget-object v1, p0, Ltim;->b:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    if-ge v2, v3, :cond_2

    .line 73
    .line 74
    iget-object v3, p0, Ltim;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    check-cast v1, Ltxx;

    .line 81
    .line 82
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    check-cast v3, Ljava/util/concurrent/Future;

    .line 87
    .line 88
    invoke-interface {v3}, Ljava/util/concurrent/Future;->isDone()Z

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    const-string v5, "Future was expected to be done: %s"

    .line 93
    .line 94
    invoke-static {v4, v5, v3}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    invoke-static {v3}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    check-cast v3, Ltxq;

    .line 102
    .line 103
    if-eqz v3, :cond_1

    .line 104
    .line 105
    new-instance v4, Luce;

    .line 106
    .line 107
    invoke-direct {v4, v1, v3}, Luce;-><init>(Ltxx;Ltxq;)V

    .line 108
    .line 109
    .line 110
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_2
    new-instance p0, Lybx;

    .line 117
    .line 118
    invoke-direct {p0, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    return-object p0

    .line 122
    :cond_3
    iget-object v0, p0, Ltim;->b:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast v0, Ltwn;

    .line 125
    .line 126
    iget-object v4, v0, Ltwn;->a:Ltwu;

    .line 127
    .line 128
    iget-object v7, v4, Ltwu;->c:Ljava/lang/String;

    .line 129
    .line 130
    iget-object v7, v4, Ltwu;->l:Ljava/lang/String;

    .line 131
    .line 132
    iget-wide v7, v4, Ltwu;->k:J

    .line 133
    .line 134
    iget-object v7, v0, Ltwn;->b:Lwrk;

    .line 135
    .line 136
    invoke-virtual {v7}, Lwrk;->e()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v8

    .line 140
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    iget-object v0, v0, Ltwn;->c:Lwrk;

    .line 144
    .line 145
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v8

    .line 149
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    sget v8, Lucy;->a:I

    .line 153
    .line 154
    iget v8, v4, Ltwu;->b:I

    .line 155
    .line 156
    and-int/2addr v8, v5

    .line 157
    iget-object p0, p0, Ltim;->a:Ljava/lang/Object;

    .line 158
    .line 159
    const-string v9, "MobileDataDownload"

    .line 160
    .line 161
    if-eqz v8, :cond_4

    .line 162
    .line 163
    move-object v8, p0

    .line 164
    check-cast v8, Ltyt;

    .line 165
    .line 166
    iget-object v8, v8, Ltyt;->a:Landroid/content/Context;

    .line 167
    .line 168
    invoke-virtual {v8}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v10

    .line 172
    iget-object v11, v4, Ltwu;->d:Ljava/lang/String;

    .line 173
    .line 174
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result v10

    .line 178
    if-nez v10, :cond_5

    .line 179
    .line 180
    iget-object p0, v4, Ltwu;->c:Ljava/lang/String;

    .line 181
    .line 182
    invoke-virtual {v8}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    new-array v6, v6, [Ljava/lang/Object;

    .line 187
    .line 188
    aput-object v0, v6, v5

    .line 189
    .line 190
    iget-object v0, v4, Ltwu;->d:Ljava/lang/String;

    .line 191
    .line 192
    aput-object v9, v6, v2

    .line 193
    .line 194
    aput-object p0, v6, v3

    .line 195
    .line 196
    aput-object v0, v6, v1

    .line 197
    .line 198
    const-string p0, "%s: Added group = \'%s\' with wrong owner package: \'%s\' v.s. \'%s\' "

    .line 199
    .line 200
    invoke-static {p0, v6}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 204
    .line 205
    new-instance v0, Lybx;

    .line 206
    .line 207
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    goto/16 :goto_1

    .line 211
    .line 212
    :cond_4
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 213
    .line 214
    .line 215
    move-result-object v4

    .line 216
    move-object v8, p0

    .line 217
    check-cast v8, Ltyt;

    .line 218
    .line 219
    iget-object v8, v8, Ltyt;->a:Landroid/content/Context;

    .line 220
    .line 221
    invoke-virtual {v8}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object v8

    .line 225
    invoke-virtual {v4}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v10, v4, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v10, Ltwu;

    .line 231
    .line 232
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    iget v11, v10, Ltwu;->b:I

    .line 236
    .line 237
    or-int/2addr v11, v5

    .line 238
    iput v11, v10, Ltwu;->b:I

    .line 239
    .line 240
    iput-object v8, v10, Ltwu;->d:Ljava/lang/String;

    .line 241
    .line 242
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 243
    .line 244
    .line 245
    move-result-object v4

    .line 246
    check-cast v4, Ltwu;

    .line 247
    .line 248
    :cond_5
    sget-object v8, Ltxx;->a:Ltxx;

    .line 249
    .line 250
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 251
    .line 252
    .line 253
    move-result-object v8

    .line 254
    iget-object v10, v4, Ltwu;->c:Ljava/lang/String;

    .line 255
    .line 256
    invoke-virtual {v8}, Laawz;->O()V

    .line 257
    .line 258
    .line 259
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 260
    .line 261
    check-cast v11, Ltxx;

    .line 262
    .line 263
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    iget v12, v11, Ltxx;->b:I

    .line 267
    .line 268
    or-int/2addr v12, v3

    .line 269
    iput v12, v11, Ltxx;->b:I

    .line 270
    .line 271
    iput-object v10, v11, Ltxx;->c:Ljava/lang/String;

    .line 272
    .line 273
    iget-object v10, v4, Ltwu;->d:Ljava/lang/String;

    .line 274
    .line 275
    invoke-virtual {v8}, Laawz;->O()V

    .line 276
    .line 277
    .line 278
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 279
    .line 280
    check-cast v11, Ltxx;

    .line 281
    .line 282
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    iget v12, v11, Ltxx;->b:I

    .line 286
    .line 287
    or-int/2addr v12, v5

    .line 288
    iput v12, v11, Ltxx;->b:I

    .line 289
    .line 290
    iput-object v10, v11, Ltxx;->d:Ljava/lang/String;

    .line 291
    .line 292
    invoke-virtual {v7}, Lwrk;->f()Z

    .line 293
    .line 294
    .line 295
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 296
    .line 297
    .line 298
    move-result v5

    .line 299
    if-eqz v5, :cond_6

    .line 300
    .line 301
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    invoke-virtual {v8}, Laawz;->O()V

    .line 306
    .line 307
    .line 308
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 309
    .line 310
    check-cast v5, Ltxx;

    .line 311
    .line 312
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    iget v7, v5, Ltxx;->b:I

    .line 316
    .line 317
    or-int/lit8 v7, v7, 0x10

    .line 318
    .line 319
    iput v7, v5, Ltxx;->b:I

    .line 320
    .line 321
    check-cast v0, Ljava/lang/String;

    .line 322
    .line 323
    iput-object v0, v5, Ltxx;->g:Ljava/lang/String;

    .line 324
    .line 325
    :cond_6
    :try_start_1
    invoke-virtual {v4}, Laavp;->j()[B

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    sget-object v5, Laawt;->a:Laawt;

    .line 330
    .line 331
    sget-object v7, Ltxq;->a:Ltxq;

    .line 332
    .line 333
    array-length v10, v0

    .line 334
    invoke-static {v7, v0, v2, v10, v5}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 339
    .line 340
    .line 341
    check-cast v0, Ltxq;

    .line 342
    .line 343
    iget-object v4, v4, Ltwu;->j:Laaxu;

    .line 344
    .line 345
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 346
    .line 347
    .line 348
    move-result-object v4

    .line 349
    new-instance v5, Lrsl;

    .line 350
    .line 351
    invoke-direct {v5, v0, v6}, Lrsl;-><init>(Ljava/lang/Object;I)V

    .line 352
    .line 353
    .line 354
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 355
    .line 356
    .line 357
    move-result-object v4

    .line 358
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 359
    .line 360
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v4

    .line 364
    check-cast v4, Lwyx;

    .line 365
    .line 366
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    invoke-virtual {v0}, Laawz;->O()V

    .line 371
    .line 372
    .line 373
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 374
    .line 375
    check-cast v5, Ltxq;

    .line 376
    .line 377
    sget-object v6, Laayr;->a:Laayr;

    .line 378
    .line 379
    iput-object v6, v5, Ltxq;->o:Laaxu;

    .line 380
    .line 381
    invoke-virtual {v0, v4}, Laawz;->aZ(Ljava/lang/Iterable;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    check-cast v0, Ltxq;

    .line 389
    .line 390
    move-object v4, p0

    .line 391
    check-cast v4, Ltyt;

    .line 392
    .line 393
    iget-object v4, v4, Ltyt;->c:Lubk;

    .line 394
    .line 395
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 396
    .line 397
    .line 398
    move-result-object v5

    .line 399
    check-cast v5, Ltxx;

    .line 400
    .line 401
    move-object v6, p0

    .line 402
    check-cast v6, Ltyt;

    .line 403
    .line 404
    iget-object v6, v6, Ltyt;->g:Lyah;

    .line 405
    .line 406
    iget-object v7, v5, Ltxx;->c:Ljava/lang/String;

    .line 407
    .line 408
    invoke-virtual {v4}, Lubk;->e()Lycb;

    .line 409
    .line 410
    .line 411
    move-result-object v7

    .line 412
    new-instance v8, Lubg;

    .line 413
    .line 414
    invoke-direct {v8, v4, v0, v5, v6}, Lubg;-><init>(Lubk;Ltxq;Ltxx;Lyah;)V

    .line 415
    .line 416
    .line 417
    iget-object v0, v4, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 418
    .line 419
    sget v4, Lwnx;->a:I

    .line 420
    .line 421
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 422
    .line 423
    .line 424
    move-result-object v4

    .line 425
    new-instance v5, Lyaj;

    .line 426
    .line 427
    invoke-direct {v5, v4, v8, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 428
    .line 429
    .line 430
    sget v4, Lyab;->c:I

    .line 431
    .line 432
    new-instance v4, Lxzz;

    .line 433
    .line 434
    invoke-direct {v4, v7, v5}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 435
    .line 436
    .line 437
    invoke-static {v0, v4}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 438
    .line 439
    .line 440
    move-result-object v0

    .line 441
    invoke-interface {v7, v4, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 442
    .line 443
    .line 444
    const-class v0, Ljava/io/IOException;

    .line 445
    .line 446
    new-instance v5, Lsdc;

    .line 447
    .line 448
    invoke-direct {v5, v1}, Lsdc;-><init>(I)V

    .line 449
    .line 450
    .line 451
    check-cast p0, Ltyt;

    .line 452
    .line 453
    iget-object p0, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 454
    .line 455
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 456
    .line 457
    .line 458
    move-result-object v1

    .line 459
    new-instance v6, Lyaj;

    .line 460
    .line 461
    invoke-direct {v6, v1, v5, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 462
    .line 463
    .line 464
    sget v1, Lxzi;->d:I

    .line 465
    .line 466
    new-instance v1, Lxzg;

    .line 467
    .line 468
    invoke-direct {v1, v4, v0, v6}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 469
    .line 470
    .line 471
    invoke-static {p0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 472
    .line 473
    .line 474
    move-result-object p0

    .line 475
    invoke-interface {v4, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1

    .line 476
    .line 477
    .line 478
    move-object p0, v1

    .line 479
    return-object p0

    .line 480
    :catch_1
    move-exception v0

    .line 481
    move-object p0, v0

    .line 482
    new-array v0, v3, [Ljava/lang/Object;

    .line 483
    .line 484
    aput-object v9, v0, v2

    .line 485
    .line 486
    const-string v1, "%s: Unable to convert from DataFileGroup to DataFileGroupInternal."

    .line 487
    .line 488
    invoke-static {p0, v1, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 489
    .line 490
    .line 491
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 492
    .line 493
    new-instance v0, Lybx;

    .line 494
    .line 495
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 496
    .line 497
    .line 498
    goto/16 :goto_1

    .line 499
    .line 500
    :cond_7
    sget-object v0, Ltxx;->a:Ltxx;

    .line 501
    .line 502
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    invoke-virtual {v0}, Laawz;->O()V

    .line 507
    .line 508
    .line 509
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 510
    .line 511
    check-cast v1, Ltxx;

    .line 512
    .line 513
    iget-object v2, p0, Ltim;->a:Ljava/lang/Object;

    .line 514
    .line 515
    check-cast v2, Ltyv;

    .line 516
    .line 517
    iget-object v4, v2, Ltyv;->a:Ljava/lang/String;

    .line 518
    .line 519
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    iget v6, v1, Ltxx;->b:I

    .line 523
    .line 524
    or-int/2addr v6, v3

    .line 525
    iput v6, v1, Ltxx;->b:I

    .line 526
    .line 527
    iput-object v4, v1, Ltxx;->c:Ljava/lang/String;

    .line 528
    .line 529
    iget-object p0, p0, Ltim;->b:Ljava/lang/Object;

    .line 530
    .line 531
    check-cast p0, Ltyt;

    .line 532
    .line 533
    iget-object v1, p0, Ltyt;->a:Landroid/content/Context;

    .line 534
    .line 535
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v1

    .line 539
    invoke-virtual {v0}, Laawz;->O()V

    .line 540
    .line 541
    .line 542
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 543
    .line 544
    check-cast v4, Ltxx;

    .line 545
    .line 546
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    iget v6, v4, Ltxx;->b:I

    .line 550
    .line 551
    or-int/2addr v6, v5

    .line 552
    iput v6, v4, Ltxx;->b:I

    .line 553
    .line 554
    iput-object v1, v4, Ltxx;->d:Ljava/lang/String;

    .line 555
    .line 556
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    check-cast v0, Ltxx;

    .line 561
    .line 562
    iget-object v1, v0, Ltxx;->c:Ljava/lang/String;

    .line 563
    .line 564
    sget v1, Lucy;->a:I

    .line 565
    .line 566
    iget-boolean v1, v2, Ltyv;->b:Z

    .line 567
    .line 568
    iget-object v2, p0, Ltyt;->c:Lubk;

    .line 569
    .line 570
    invoke-virtual {v2}, Lubk;->e()Lycb;

    .line 571
    .line 572
    .line 573
    move-result-object v4

    .line 574
    new-instance v5, Lsqd;

    .line 575
    .line 576
    const/4 v6, 0x6

    .line 577
    invoke-direct {v5, v2, v0, v1, v6}, Lsqd;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 578
    .line 579
    .line 580
    sget v0, Lwnx;->a:I

    .line 581
    .line 582
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    new-instance v1, Lyaj;

    .line 587
    .line 588
    invoke-direct {v1, v0, v5, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 589
    .line 590
    .line 591
    sget v0, Lyab;->c:I

    .line 592
    .line 593
    iget-object v0, v2, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 594
    .line 595
    new-instance v2, Lxzz;

    .line 596
    .line 597
    invoke-direct {v2, v4, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 598
    .line 599
    .line 600
    invoke-static {v0, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 601
    .line 602
    .line 603
    move-result-object v0

    .line 604
    invoke-interface {v4, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 605
    .line 606
    .line 607
    new-instance v0, Lspc;

    .line 608
    .line 609
    const/16 v1, 0x14

    .line 610
    .line 611
    invoke-direct {v0, v1}, Lspc;-><init>(I)V

    .line 612
    .line 613
    .line 614
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 615
    .line 616
    .line 617
    move-result-object v1

    .line 618
    new-instance v3, Lwnv;

    .line 619
    .line 620
    invoke-direct {v3, v1, v0}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 621
    .line 622
    .line 623
    new-instance v0, Lyaa;

    .line 624
    .line 625
    invoke-direct {v0, v2, v3}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 626
    .line 627
    .line 628
    iget-object p0, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 629
    .line 630
    invoke-static {p0, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 631
    .line 632
    .line 633
    move-result-object p0

    .line 634
    invoke-interface {v2, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 635
    .line 636
    .line 637
    :goto_1
    move-object p0, v0

    .line 638
    return-object p0

    .line 639
    :cond_8
    iget-object v0, p0, Ltim;->b:Ljava/lang/Object;

    .line 640
    .line 641
    move-object v11, v0

    .line 642
    check-cast v11, Ltxf;

    .line 643
    .line 644
    iget-object v12, v11, Ltxf;->a:Ljava/lang/String;

    .line 645
    .line 646
    invoke-static {v12}, Ltzv;->a(Ljava/lang/String;)Ltzv;

    .line 647
    .line 648
    .line 649
    move-result-object v8

    .line 650
    sget-object v2, Ltxx;->a:Ltxx;

    .line 651
    .line 652
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 653
    .line 654
    .line 655
    move-result-object v2

    .line 656
    invoke-virtual {v2}, Laawz;->O()V

    .line 657
    .line 658
    .line 659
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 660
    .line 661
    check-cast v6, Ltxx;

    .line 662
    .line 663
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    iget v7, v6, Ltxx;->b:I

    .line 667
    .line 668
    or-int/2addr v7, v3

    .line 669
    iput v7, v6, Ltxx;->b:I

    .line 670
    .line 671
    iput-object v12, v6, Ltxx;->c:Ljava/lang/String;

    .line 672
    .line 673
    iget-object p0, p0, Ltim;->a:Ljava/lang/Object;

    .line 674
    .line 675
    move-object v7, p0

    .line 676
    check-cast v7, Ltyt;

    .line 677
    .line 678
    iget-object v6, v7, Ltyt;->a:Landroid/content/Context;

    .line 679
    .line 680
    invoke-virtual {v6}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 681
    .line 682
    .line 683
    move-result-object v6

    .line 684
    invoke-virtual {v2}, Laawz;->O()V

    .line 685
    .line 686
    .line 687
    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 688
    .line 689
    check-cast v9, Ltxx;

    .line 690
    .line 691
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    iget v10, v9, Ltxx;->b:I

    .line 695
    .line 696
    or-int/2addr v10, v5

    .line 697
    iput v10, v9, Ltxx;->b:I

    .line 698
    .line 699
    iput-object v6, v9, Ltxx;->d:Ljava/lang/String;

    .line 700
    .line 701
    iget-object v5, v11, Ltxf;->e:Lwrk;

    .line 702
    .line 703
    invoke-virtual {v5}, Lwrk;->f()Z

    .line 704
    .line 705
    .line 706
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 707
    .line 708
    .line 709
    move-result-object v2

    .line 710
    move-object v9, v2

    .line 711
    check-cast v9, Ltxx;

    .line 712
    .line 713
    new-instance v6, Ltyj;

    .line 714
    .line 715
    const/4 v10, 0x1

    .line 716
    invoke-direct/range {v6 .. v12}, Ltyj;-><init>(Ltyt;Ltzv;Ltxx;ZLtxf;Ljava/lang/String;)V

    .line 717
    .line 718
    .line 719
    iget-object v2, v7, Ltyt;->h:Lucg;

    .line 720
    .line 721
    iget-object v5, v7, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 722
    .line 723
    invoke-virtual {v2, v6, v5}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 724
    .line 725
    .line 726
    move-result-object v2

    .line 727
    new-instance v6, Ltcc;

    .line 728
    .line 729
    invoke-direct {v6, p0, v0, v4, v1}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 730
    .line 731
    .line 732
    sget p0, Lwnx;->a:I

    .line 733
    .line 734
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 735
    .line 736
    .line 737
    move-result-object p0

    .line 738
    new-instance v0, Lyaj;

    .line 739
    .line 740
    invoke-direct {v0, p0, v6, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 741
    .line 742
    .line 743
    sget p0, Lyab;->c:I

    .line 744
    .line 745
    new-instance p0, Lxzz;

    .line 746
    .line 747
    invoke-direct {p0, v2, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 748
    .line 749
    .line 750
    invoke-static {v5, p0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    invoke-interface {v2, p0, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 755
    .line 756
    .line 757
    goto :goto_2

    .line 758
    :cond_9
    sget-object v0, Lbdr;->a:Ladcf;

    .line 759
    .line 760
    iget-object v0, p0, Ltim;->b:Ljava/lang/Object;

    .line 761
    .line 762
    iget-object p0, p0, Ltim;->a:Ljava/lang/Object;

    .line 763
    .line 764
    new-instance v3, Lbvc;

    .line 765
    .line 766
    check-cast p0, Lluk;

    .line 767
    .line 768
    invoke-direct {v3, p0, v0, v1, v2}, Lbvc;-><init>(Lluk;Lbms;Lacvx;I)V

    .line 769
    .line 770
    .line 771
    iget-object p0, p0, Lluk;->a:Ljava/lang/Object;

    .line 772
    .line 773
    invoke-static {p0, v3}, Lbdr;->a(Lacwc;Lacxw;)Lycb;

    .line 774
    .line 775
    .line 776
    move-result-object p0

    .line 777
    goto :goto_2

    .line 778
    :cond_a
    iget-object v0, p0, Ltim;->b:Ljava/lang/Object;

    .line 779
    .line 780
    iget-object p0, p0, Ltim;->a:Ljava/lang/Object;

    .line 781
    .line 782
    move-object v1, v0

    .line 783
    check-cast v1, Ltip;

    .line 784
    .line 785
    invoke-virtual {v1, p0}, Ltip;->i(Ljava/lang/Object;)V

    .line 786
    .line 787
    .line 788
    iget-object p0, v1, Ltip;->f:Labso;

    .line 789
    .line 790
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 791
    .line 792
    .line 793
    move-result-object p0

    .line 794
    check-cast p0, Lvkg;

    .line 795
    .line 796
    invoke-virtual {v1}, Ltip;->b()Lvko;

    .line 797
    .line 798
    .line 799
    move-result-object v2

    .line 800
    invoke-virtual {p0, v2}, Lvkg;->b(Lvko;)Lycb;

    .line 801
    .line 802
    .line 803
    move-result-object p0

    .line 804
    invoke-static {p0}, Lwoa;->c(Lycb;)Lwoa;

    .line 805
    .line 806
    .line 807
    move-result-object p0

    .line 808
    new-instance v2, Lszs;

    .line 809
    .line 810
    const/16 v3, 0xe

    .line 811
    .line 812
    invoke-direct {v2, v0, v3}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 813
    .line 814
    .line 815
    iget-object v0, v1, Ltip;->h:Ljava/util/concurrent/Executor;

    .line 816
    .line 817
    invoke-virtual {p0, v2, v0}, Lwoa;->d(Lwqz;Ljava/util/concurrent/Executor;)Lwoa;

    .line 818
    .line 819
    .line 820
    move-result-object p0

    .line 821
    sget-object v0, Ltip;->b:Lj$/time/Duration;

    .line 822
    .line 823
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 824
    .line 825
    .line 826
    move-result-wide v2

    .line 827
    iget-object v0, v1, Ltip;->g:Lycf;

    .line 828
    .line 829
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 830
    .line 831
    invoke-static {p0, v2, v3, v1, v0}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 832
    .line 833
    .line 834
    move-result-object p0

    .line 835
    :goto_2
    return-object p0
.end method
