.class public final synthetic Lrse;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lrwu;


# direct methods
.method public synthetic constructor <init>(Lrwu;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrse;->a:Lrwu;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 22

    .line 1
    sget-object v0, Lrsf;->a:Lnik;

    .line 2
    .line 3
    const-string v0, "StyleSheetShrinker.shrinkStyleSheet"

    .line 4
    .line 5
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    move-object/from16 v0, p0

    .line 9
    .line 10
    iget-object v0, v0, Lrse;->a:Lrwu;

    .line 11
    .line 12
    :try_start_0
    iget-object v1, v0, Lrwu;->b:Laaxu;

    .line 13
    .line 14
    invoke-interface {v1}, Laaxu;->size()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_f

    .line 19
    .line 20
    new-instance v2, Ljava/util/EnumMap;

    .line 21
    .line 22
    const-class v3, Lrws;

    .line 23
    .line 24
    invoke-direct {v2, v3}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 25
    .line 26
    .line 27
    new-instance v3, Ljava/util/HashMap;

    .line 28
    .line 29
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 30
    .line 31
    .line 32
    new-array v4, v1, [[Z

    .line 33
    .line 34
    const/4 v5, 0x0

    .line 35
    move v6, v5

    .line 36
    move v7, v6

    .line 37
    :goto_0
    const/4 v8, 0x1

    .line 38
    if-ge v7, v1, :cond_7

    .line 39
    .line 40
    iget-object v9, v0, Lrwu;->b:Laaxu;

    .line 41
    .line 42
    invoke-interface {v9, v7}, Laaxu;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v9

    .line 46
    move-object v12, v9

    .line 47
    check-cast v12, Lrwt;

    .line 48
    .line 49
    iget-object v9, v12, Lrwt;->d:Laaxu;

    .line 50
    .line 51
    invoke-interface {v9}, Laaxu;->size()I

    .line 52
    .line 53
    .line 54
    move-result v13

    .line 55
    new-array v9, v13, [Z

    .line 56
    .line 57
    aput-object v9, v4, v7

    .line 58
    .line 59
    iget v9, v12, Lrwt;->c:I

    .line 60
    .line 61
    and-int/2addr v9, v8

    .line 62
    if-eqz v9, :cond_6

    .line 63
    .line 64
    if-eqz v13, :cond_6

    .line 65
    .line 66
    iget v8, v12, Lrwt;->e:I

    .line 67
    .line 68
    invoke-static {v8}, Lrws;->b(I)Lrws;

    .line 69
    .line 70
    .line 71
    move-result-object v8

    .line 72
    if-nez v8, :cond_0

    .line 73
    .line 74
    sget-object v8, Lrws;->a:Lrws;

    .line 75
    .line 76
    :cond_0
    new-instance v9, Laaxn;

    .line 77
    .line 78
    iget-object v10, v12, Lrwt;->h:Laaxl;

    .line 79
    .line 80
    sget-object v11, Lrwt;->a:Laaxm;

    .line 81
    .line 82
    invoke-direct {v9, v10, v11}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 83
    .line 84
    .line 85
    invoke-static {v9}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 86
    .line 87
    .line 88
    move-result-object v11

    .line 89
    new-instance v9, Lrrf;

    .line 90
    .line 91
    const/4 v10, 0x5

    .line 92
    invoke-direct {v9, v10}, Lrrf;-><init>(I)V

    .line 93
    .line 94
    .line 95
    invoke-static {v2, v8, v9}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v8

    .line 99
    move-object v14, v8

    .line 100
    check-cast v14, Ljava/util/List;

    .line 101
    .line 102
    move v8, v5

    .line 103
    move v9, v6

    .line 104
    :goto_1
    if-ge v8, v13, :cond_5

    .line 105
    .line 106
    iget-object v6, v12, Lrwt;->d:Laaxu;

    .line 107
    .line 108
    invoke-interface {v6, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    check-cast v6, Ljava/lang/String;

    .line 113
    .line 114
    add-int/lit8 v15, v9, 0x1

    .line 115
    .line 116
    invoke-interface {v3, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v10

    .line 120
    check-cast v10, Lrsi;

    .line 121
    .line 122
    if-nez v10, :cond_3

    .line 123
    .line 124
    sget-object v10, Lrws;->a:Lrws;

    .line 125
    .line 126
    move-object/from16 p0, v2

    .line 127
    .line 128
    sget-object v2, Lrwr;->c:Lrwr;

    .line 129
    .line 130
    invoke-static {v6, v10, v2, v5}, Lrsc;->a(Ljava/lang/String;Lrws;Lrwr;I)Lrsa;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    if-nez v2, :cond_1

    .line 135
    .line 136
    const/4 v2, 0x0

    .line 137
    move-object v10, v2

    .line 138
    goto :goto_3

    .line 139
    :cond_1
    iget-object v10, v2, Lrsa;->a:Lrru;

    .line 140
    .line 141
    iget-object v5, v10, Lrru;->a:Lwyx;

    .line 142
    .line 143
    invoke-static {v5}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 144
    .line 145
    .line 146
    move-result-object v20

    .line 147
    iget-object v5, v2, Lrsa;->b:Lrru;

    .line 148
    .line 149
    if-nez v5, :cond_2

    .line 150
    .line 151
    sget-object v5, Lxej;->a:Lxej;

    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_2
    iget-object v5, v5, Lrru;->a:Lwyx;

    .line 155
    .line 156
    invoke-static {v5}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    :goto_2
    move-object/from16 v21, v5

    .line 161
    .line 162
    invoke-virtual {v10}, Lrru;->b()Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object v19

    .line 166
    new-instance v16, Lrsi;

    .line 167
    .line 168
    iget v2, v2, Lrsa;->f:I

    .line 169
    .line 170
    move/from16 v17, v2

    .line 171
    .line 172
    move-object/from16 v18, v10

    .line 173
    .line 174
    invoke-direct/range {v16 .. v21}, Lrsi;-><init>(ILrru;Ljava/lang/String;Lxaf;Lxaf;)V

    .line 175
    .line 176
    .line 177
    move-object/from16 v10, v16

    .line 178
    .line 179
    :goto_3
    if-eqz v10, :cond_4

    .line 180
    .line 181
    invoke-interface {v3, v6, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    goto :goto_4

    .line 185
    :cond_3
    move-object/from16 p0, v2

    .line 186
    .line 187
    :goto_4
    new-instance v6, Lrsj;

    .line 188
    .line 189
    invoke-direct/range {v6 .. v11}, Lrsj;-><init>(IIILrsi;Lxaf;)V

    .line 190
    .line 191
    .line 192
    invoke-interface {v14, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    :cond_4
    add-int/lit8 v8, v8, 0x1

    .line 196
    .line 197
    move-object/from16 v2, p0

    .line 198
    .line 199
    move v9, v15

    .line 200
    const/4 v5, 0x0

    .line 201
    goto :goto_1

    .line 202
    :cond_5
    move-object/from16 p0, v2

    .line 203
    .line 204
    move v6, v9

    .line 205
    goto :goto_5

    .line 206
    :cond_6
    move-object/from16 p0, v2

    .line 207
    .line 208
    :goto_5
    add-int/lit8 v7, v7, 0x1

    .line 209
    .line 210
    move-object/from16 v2, p0

    .line 211
    .line 212
    const/4 v5, 0x0

    .line 213
    goto/16 :goto_0

    .line 214
    .line 215
    :cond_7
    move-object/from16 p0, v2

    .line 216
    .line 217
    invoke-virtual/range {p0 .. p0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    const/4 v3, 0x0

    .line 226
    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 227
    .line 228
    .line 229
    move-result v5

    .line 230
    if-eqz v5, :cond_b

    .line 231
    .line 232
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v5

    .line 236
    check-cast v5, Ljava/util/List;

    .line 237
    .line 238
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 239
    .line 240
    .line 241
    move-result v6

    .line 242
    if-le v6, v8, :cond_a

    .line 243
    .line 244
    new-instance v6, Llpe;

    .line 245
    .line 246
    const/4 v7, 0x3

    .line 247
    invoke-direct {v6, v7}, Llpe;-><init>(I)V

    .line 248
    .line 249
    .line 250
    invoke-static {v5, v6}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 251
    .line 252
    .line 253
    new-instance v6, Ljava/util/HashMap;

    .line 254
    .line 255
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 256
    .line 257
    .line 258
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 259
    .line 260
    .line 261
    move-result-object v5

    .line 262
    :goto_7
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 263
    .line 264
    .line 265
    move-result v7

    .line 266
    if-eqz v7, :cond_a

    .line 267
    .line 268
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object v7

    .line 272
    check-cast v7, Lrsj;

    .line 273
    .line 274
    iget-object v9, v7, Lrsj;->d:Lrsi;

    .line 275
    .line 276
    iget-object v10, v9, Lrsi;->d:Lxaf;

    .line 277
    .line 278
    invoke-virtual {v10}, Lxaf;->k()Lxfo;

    .line 279
    .line 280
    .line 281
    move-result-object v10

    .line 282
    :goto_8
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 283
    .line 284
    .line 285
    move-result v11

    .line 286
    if-eqz v11, :cond_9

    .line 287
    .line 288
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v11

    .line 292
    check-cast v11, Ljava/lang/String;

    .line 293
    .line 294
    invoke-interface {v6, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v11

    .line 298
    check-cast v11, Ljava/util/List;

    .line 299
    .line 300
    if-eqz v11, :cond_8

    .line 301
    .line 302
    invoke-static {v11}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 303
    .line 304
    .line 305
    move-result-object v11

    .line 306
    new-instance v12, Lglg;

    .line 307
    .line 308
    const/16 v13, 0x11

    .line 309
    .line 310
    invoke-direct {v12, v7, v13}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 311
    .line 312
    .line 313
    invoke-interface {v11, v12}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 314
    .line 315
    .line 316
    move-result v11

    .line 317
    if-eqz v11, :cond_8

    .line 318
    .line 319
    iget v3, v7, Lrsj;->a:I

    .line 320
    .line 321
    aget-object v3, v4, v3

    .line 322
    .line 323
    iget v7, v7, Lrsj;->b:I

    .line 324
    .line 325
    aput-boolean v8, v3, v7

    .line 326
    .line 327
    move v3, v8

    .line 328
    goto :goto_9

    .line 329
    :cond_8
    goto :goto_8

    .line 330
    :cond_9
    iget-object v9, v9, Lrsi;->c:Ljava/lang/String;

    .line 331
    .line 332
    new-instance v10, Lrrf;

    .line 333
    .line 334
    const/4 v11, 0x6

    .line 335
    invoke-direct {v10, v11}, Lrrf;-><init>(I)V

    .line 336
    .line 337
    .line 338
    invoke-static {v6, v9, v10}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v9

    .line 342
    check-cast v9, Ljava/util/List;

    .line 343
    .line 344
    invoke-interface {v9, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 345
    .line 346
    .line 347
    :goto_9
    goto :goto_7

    .line 348
    :cond_a
    goto :goto_6

    .line 349
    :cond_b
    if-eqz v3, :cond_f

    .line 350
    .line 351
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    invoke-virtual {v2}, Laawz;->O()V

    .line 356
    .line 357
    .line 358
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 359
    .line 360
    check-cast v3, Lrwu;

    .line 361
    .line 362
    sget-object v5, Laayr;->a:Laayr;

    .line 363
    .line 364
    iput-object v5, v3, Lrwu;->b:Laaxu;

    .line 365
    .line 366
    const/4 v3, 0x0

    .line 367
    :goto_a
    if-ge v3, v1, :cond_e

    .line 368
    .line 369
    iget-object v6, v0, Lrwu;->b:Laaxu;

    .line 370
    .line 371
    invoke-interface {v6, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object v6

    .line 375
    check-cast v6, Lrwt;

    .line 376
    .line 377
    aget-object v7, v4, v3

    .line 378
    .line 379
    iget-object v8, v6, Lrwt;->d:Laaxu;

    .line 380
    .line 381
    invoke-interface {v8}, Laaxu;->size()I

    .line 382
    .line 383
    .line 384
    move-result v8

    .line 385
    const/4 v9, 0x0

    .line 386
    invoke-static {v9, v8}, Lj$/util/stream/IntStream$-CC;->range(II)Lj$/util/stream/IntStream;

    .line 387
    .line 388
    .line 389
    move-result-object v8

    .line 390
    new-instance v10, Lrsg;

    .line 391
    .line 392
    invoke-direct {v10, v7}, Lrsg;-><init>([Z)V

    .line 393
    .line 394
    .line 395
    invoke-interface {v8, v10}, Lj$/util/stream/IntStream;->filter(Ljava/util/function/IntPredicate;)Lj$/util/stream/IntStream;

    .line 396
    .line 397
    .line 398
    move-result-object v7

    .line 399
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 400
    .line 401
    .line 402
    new-instance v8, Lrsh;

    .line 403
    .line 404
    invoke-direct {v8, v6}, Lrsh;-><init>(Lrwt;)V

    .line 405
    .line 406
    .line 407
    invoke-interface {v7, v8}, Lj$/util/stream/IntStream;->mapToObj(Ljava/util/function/IntFunction;)Lj$/util/stream/Stream;

    .line 408
    .line 409
    .line 410
    move-result-object v7

    .line 411
    sget-object v8, Lwwd;->a:Lj$/util/stream/Collector;

    .line 412
    .line 413
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object v7

    .line 417
    check-cast v7, Lwyx;

    .line 418
    .line 419
    invoke-virtual {v7}, Lwyx;->size()I

    .line 420
    .line 421
    .line 422
    move-result v8

    .line 423
    iget-object v10, v6, Lrwt;->d:Laaxu;

    .line 424
    .line 425
    invoke-interface {v10}, Laaxu;->size()I

    .line 426
    .line 427
    .line 428
    move-result v10

    .line 429
    if-ne v8, v10, :cond_c

    .line 430
    .line 431
    invoke-virtual {v2, v6}, Laawz;->aG(Lrwt;)V

    .line 432
    .line 433
    .line 434
    goto :goto_b

    .line 435
    :cond_c
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 436
    .line 437
    .line 438
    move-result v8

    .line 439
    if-nez v8, :cond_d

    .line 440
    .line 441
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 442
    .line 443
    .line 444
    move-result-object v6

    .line 445
    invoke-virtual {v6}, Laawz;->O()V

    .line 446
    .line 447
    .line 448
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 449
    .line 450
    check-cast v8, Lrwt;

    .line 451
    .line 452
    iput-object v5, v8, Lrwt;->d:Laaxu;

    .line 453
    .line 454
    invoke-virtual {v6, v7}, Laawz;->aE(Ljava/lang/Iterable;)V

    .line 455
    .line 456
    .line 457
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 458
    .line 459
    .line 460
    move-result-object v6

    .line 461
    check-cast v6, Lrwt;

    .line 462
    .line 463
    invoke-virtual {v2, v6}, Laawz;->aG(Lrwt;)V

    .line 464
    .line 465
    .line 466
    :cond_d
    :goto_b
    add-int/lit8 v3, v3, 0x1

    .line 467
    .line 468
    goto :goto_a

    .line 469
    :cond_e
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 470
    .line 471
    .line 472
    move-result-object v0

    .line 473
    check-cast v0, Lrwu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 474
    .line 475
    :cond_f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 476
    .line 477
    .line 478
    return-object v0

    .line 479
    :catchall_0
    move-exception v0

    .line 480
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 481
    .line 482
    .line 483
    throw v0
.end method
