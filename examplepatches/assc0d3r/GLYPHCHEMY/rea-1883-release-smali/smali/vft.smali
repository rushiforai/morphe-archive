.class public final Lvft;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Z

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Luoq;)V
    .locals 2

    .line 888
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lucg;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lucg;-><init>([C)V

    iput-object v0, p0, Lvft;->e:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v1, 0x0

    .line 889
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v0, p0, Lvft;->b:Ljava/lang/Object;

    iget-object v0, p1, Luoq;->c:Lurx;

    .line 890
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    iput-object v0, p0, Lvft;->c:Ljava/lang/Object;

    iget-boolean p1, p1, Luoq;->d:Z

    iput-boolean p1, p0, Lvft;->a:Z

    new-instance p1, Luos;

    .line 891
    invoke-direct {p1, p0}, Luos;-><init>(Lvft;)V

    iput-object p1, p0, Lvft;->d:Ljava/lang/Object;

    move-object p0, v0

    check-cast p0, Lurx;

    .line 892
    invoke-virtual {v0, p1}, Lurx;->h(Luru;)V

    return-void
.end method

.method public constructor <init>(Lvdv;Lvfs;)V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    iget-object v2, v1, Lvdv;->b:Lvdt;

    .line 9
    .line 10
    iget-object v2, v2, Lvdt;->b:Lxaq;

    .line 11
    .line 12
    invoke-virtual {v2}, Lxaq;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x1

    .line 17
    const/4 v4, 0x0

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    sget-object v2, Lvdo;->a:Lvdo;

    .line 21
    .line 22
    iget-object v5, v1, Lvdv;->c:Lvdo;

    .line 23
    .line 24
    invoke-virtual {v2, v5}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    move v2, v3

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move v2, v4

    .line 33
    :goto_0
    iput-boolean v2, v0, Lvft;->a:Z

    .line 34
    .line 35
    invoke-virtual {v1}, Lvdv;->c()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iput-object v2, v0, Lvft;->b:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v2, v1, Lvdv;->c:Lvdo;

    .line 42
    .line 43
    iget-object v2, v2, Lvdo;->c:Laawg;

    .line 44
    .line 45
    iput-object v2, v0, Lvft;->c:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-virtual {v1}, Lvdv;->b()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v1}, Lvdv;->a()J

    .line 51
    .line 52
    .line 53
    iget-object v2, v1, Lvdv;->c:Lvdo;

    .line 54
    .line 55
    iget-object v2, v2, Lvdo;->f:Laayf;

    .line 56
    .line 57
    invoke-virtual {v2}, Laayf;->size()I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    const/4 v5, 0x0

    .line 62
    if-nez v2, :cond_1

    .line 63
    .line 64
    move-object v2, v5

    .line 65
    goto :goto_1

    .line 66
    :cond_1
    iget-object v2, v1, Lvdv;->c:Lvdo;

    .line 67
    .line 68
    iget-object v2, v2, Lvdo;->f:Laayf;

    .line 69
    .line 70
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    :goto_1
    if-eqz v2, :cond_2

    .line 75
    .line 76
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 81
    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_2
    sget-object v2, Lxej;->a:Lxej;

    .line 85
    .line 86
    :goto_2
    iget-object v2, v1, Lvdv;->b:Lvdt;

    .line 87
    .line 88
    iget-object v6, v1, Lvdv;->c:Lvdo;

    .line 89
    .line 90
    iget-object v7, v6, Lvdo;->f:Laayf;

    .line 91
    .line 92
    invoke-virtual {v7}, Laayf;->size()I

    .line 93
    .line 94
    .line 95
    move-result v7

    .line 96
    const/4 v8, 0x3

    .line 97
    if-lez v7, :cond_21

    .line 98
    .line 99
    iget-object v6, v6, Lvdo;->f:Laayf;

    .line 100
    .line 101
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    invoke-interface {v6}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 106
    .line 107
    .line 108
    move-result-object v6

    .line 109
    if-nez v6, :cond_3

    .line 110
    .line 111
    sget-object v6, Lxei;->b:Lwze;

    .line 112
    .line 113
    goto/16 :goto_a

    .line 114
    .line 115
    :cond_3
    new-instance v7, Lwza;

    .line 116
    .line 117
    const/4 v11, 0x4

    .line 118
    invoke-direct {v7, v11}, Lwza;-><init>(I)V

    .line 119
    .line 120
    .line 121
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object v6

    .line 125
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result v12

    .line 129
    if-eqz v12, :cond_f

    .line 130
    .line 131
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v12

    .line 135
    check-cast v12, Lvdk;

    .line 136
    .line 137
    iget v13, v12, Lvdk;->c:I

    .line 138
    .line 139
    invoke-static {v13}, La;->aB(I)I

    .line 140
    .line 141
    .line 142
    move-result v14

    .line 143
    if-eqz v14, :cond_e

    .line 144
    .line 145
    add-int/lit8 v14, v14, -0x1

    .line 146
    .line 147
    if-eqz v14, :cond_c

    .line 148
    .line 149
    const/4 v15, 0x2

    .line 150
    if-eq v14, v3, :cond_a

    .line 151
    .line 152
    if-eq v14, v15, :cond_8

    .line 153
    .line 154
    if-eq v14, v8, :cond_6

    .line 155
    .line 156
    if-ne v14, v11, :cond_5

    .line 157
    .line 158
    iget-object v14, v12, Lvdk;->e:Ljava/lang/String;

    .line 159
    .line 160
    const/4 v15, 0x5

    .line 161
    if-ne v13, v15, :cond_4

    .line 162
    .line 163
    iget-object v12, v12, Lvdk;->d:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast v12, Laawg;

    .line 166
    .line 167
    goto :goto_4

    .line 168
    :cond_4
    sget-object v12, Laawg;->d:Laawg;

    .line 169
    .line 170
    :goto_4
    invoke-virtual {v12}, Laawg;->A()[B

    .line 171
    .line 172
    .line 173
    move-result-object v12

    .line 174
    invoke-virtual {v7, v14, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    goto :goto_9

    .line 178
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 179
    .line 180
    iget-object v1, v12, Lvdk;->e:Ljava/lang/String;

    .line 181
    .line 182
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    const-string v2, "Could not serialize Flag for override: "

    .line 187
    .line 188
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v1

    .line 192
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    throw v0

    .line 196
    :cond_6
    iget-object v14, v12, Lvdk;->e:Ljava/lang/String;

    .line 197
    .line 198
    if-ne v13, v11, :cond_7

    .line 199
    .line 200
    iget-object v12, v12, Lvdk;->d:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast v12, Ljava/lang/String;

    .line 203
    .line 204
    goto :goto_5

    .line 205
    :cond_7
    const-string v12, ""

    .line 206
    .line 207
    :goto_5
    invoke-virtual {v7, v14, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    goto :goto_9

    .line 211
    :cond_8
    iget-object v14, v12, Lvdk;->e:Ljava/lang/String;

    .line 212
    .line 213
    if-ne v13, v8, :cond_9

    .line 214
    .line 215
    iget-object v12, v12, Lvdk;->d:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast v12, Ljava/lang/Double;

    .line 218
    .line 219
    invoke-virtual {v12}, Ljava/lang/Double;->doubleValue()D

    .line 220
    .line 221
    .line 222
    move-result-wide v12

    .line 223
    goto :goto_6

    .line 224
    :cond_9
    const-wide/16 v12, 0x0

    .line 225
    .line 226
    :goto_6
    invoke-static {v12, v13}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 227
    .line 228
    .line 229
    move-result-object v12

    .line 230
    invoke-virtual {v7, v14, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    goto :goto_9

    .line 234
    :cond_a
    iget-object v14, v12, Lvdk;->e:Ljava/lang/String;

    .line 235
    .line 236
    if-ne v13, v15, :cond_b

    .line 237
    .line 238
    iget-object v12, v12, Lvdk;->d:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast v12, Ljava/lang/Boolean;

    .line 241
    .line 242
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 243
    .line 244
    .line 245
    move-result v12

    .line 246
    goto :goto_7

    .line 247
    :cond_b
    move v12, v4

    .line 248
    :goto_7
    invoke-static {v12}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 249
    .line 250
    .line 251
    move-result-object v12

    .line 252
    invoke-virtual {v7, v14, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 253
    .line 254
    .line 255
    goto :goto_9

    .line 256
    :cond_c
    iget-object v14, v12, Lvdk;->e:Ljava/lang/String;

    .line 257
    .line 258
    if-ne v13, v3, :cond_d

    .line 259
    .line 260
    iget-object v12, v12, Lvdk;->d:Ljava/lang/Object;

    .line 261
    .line 262
    check-cast v12, Ljava/lang/Long;

    .line 263
    .line 264
    invoke-virtual {v12}, Ljava/lang/Long;->longValue()J

    .line 265
    .line 266
    .line 267
    move-result-wide v12

    .line 268
    goto :goto_8

    .line 269
    :cond_d
    const-wide/16 v12, 0x0

    .line 270
    .line 271
    :goto_8
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 272
    .line 273
    .line 274
    move-result-object v12

    .line 275
    invoke-virtual {v7, v14, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    :goto_9
    goto/16 :goto_3

    .line 279
    .line 280
    :cond_e
    throw v5

    .line 281
    :cond_f
    invoke-virtual {v7, v4}, Lwza;->f(Z)Lwze;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    :goto_a
    invoke-virtual {v6}, Lwze;->isEmpty()Z

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    if-nez v7, :cond_21

    .line 290
    .line 291
    new-instance v7, Ljava/util/HashMap;

    .line 292
    .line 293
    invoke-direct {v7, v6}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 294
    .line 295
    .line 296
    new-instance v6, Lxao;

    .line 297
    .line 298
    sget-object v11, Lxdu;->a:Lxdu;

    .line 299
    .line 300
    invoke-direct {v6, v11}, Lxao;-><init>(Ljava/util/Comparator;)V

    .line 301
    .line 302
    .line 303
    iget-object v2, v2, Lvdt;->b:Lxaq;

    .line 304
    .line 305
    invoke-virtual {v2}, Lxaq;->k()Lxfo;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    :goto_b
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v11

    .line 313
    const-string v12, ": "

    .line 314
    .line 315
    if-eqz v11, :cond_16

    .line 316
    .line 317
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v11

    .line 321
    check-cast v11, Lvds;

    .line 322
    .line 323
    invoke-virtual {v11}, Lvds;->b()Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object v13

    .line 327
    invoke-interface {v7, v13}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v13

    .line 331
    if-nez v13, :cond_10

    .line 332
    .line 333
    invoke-virtual {v6, v11}, Lxao;->m(Ljava/lang/Object;)V

    .line 334
    .line 335
    .line 336
    goto :goto_c

    .line 337
    :cond_10
    instance-of v14, v13, Ljava/lang/String;

    .line 338
    .line 339
    if-eqz v14, :cond_11

    .line 340
    .line 341
    move-object/from16 v20, v13

    .line 342
    .line 343
    new-instance v13, Lvds;

    .line 344
    .line 345
    iget-wide v14, v11, Lvds;->a:J

    .line 346
    .line 347
    iget-object v11, v11, Lvds;->b:Ljava/lang/String;

    .line 348
    .line 349
    const/16 v17, 0x4

    .line 350
    .line 351
    const-wide/16 v18, 0x0

    .line 352
    .line 353
    move-object/from16 v16, v11

    .line 354
    .line 355
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 359
    .line 360
    .line 361
    goto :goto_c

    .line 362
    :cond_11
    instance-of v14, v13, [B

    .line 363
    .line 364
    if-eqz v14, :cond_12

    .line 365
    .line 366
    move-object/from16 v20, v13

    .line 367
    .line 368
    new-instance v13, Lvds;

    .line 369
    .line 370
    iget-wide v14, v11, Lvds;->a:J

    .line 371
    .line 372
    iget-object v11, v11, Lvds;->b:Ljava/lang/String;

    .line 373
    .line 374
    const/16 v17, 0x5

    .line 375
    .line 376
    const-wide/16 v18, 0x0

    .line 377
    .line 378
    move-object/from16 v16, v11

    .line 379
    .line 380
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 384
    .line 385
    .line 386
    :goto_c
    move/from16 v22, v8

    .line 387
    .line 388
    goto :goto_d

    .line 389
    :cond_12
    instance-of v14, v13, Ljava/lang/Boolean;

    .line 390
    .line 391
    if-eqz v14, :cond_13

    .line 392
    .line 393
    check-cast v13, Ljava/lang/Boolean;

    .line 394
    .line 395
    new-instance v14, Lvds;

    .line 396
    .line 397
    move/from16 v22, v8

    .line 398
    .line 399
    iget-wide v8, v11, Lvds;->a:J

    .line 400
    .line 401
    iget-object v10, v11, Lvds;->b:Ljava/lang/String;

    .line 402
    .line 403
    invoke-virtual {v13}, Ljava/lang/Boolean;->booleanValue()Z

    .line 404
    .line 405
    .line 406
    move-result v18

    .line 407
    const-wide/16 v19, 0x0

    .line 408
    .line 409
    const/16 v21, 0x0

    .line 410
    .line 411
    move-wide v15, v8

    .line 412
    move-object/from16 v17, v10

    .line 413
    .line 414
    invoke-direct/range {v14 .. v21}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 415
    .line 416
    .line 417
    invoke-virtual {v6, v14}, Lxao;->m(Ljava/lang/Object;)V

    .line 418
    .line 419
    .line 420
    goto :goto_d

    .line 421
    :cond_13
    move/from16 v22, v8

    .line 422
    .line 423
    instance-of v8, v13, Ljava/lang/Long;

    .line 424
    .line 425
    if-eqz v8, :cond_14

    .line 426
    .line 427
    new-instance v14, Lvds;

    .line 428
    .line 429
    iget-wide v8, v11, Lvds;->a:J

    .line 430
    .line 431
    iget-object v10, v11, Lvds;->b:Ljava/lang/String;

    .line 432
    .line 433
    check-cast v13, Ljava/lang/Long;

    .line 434
    .line 435
    invoke-virtual {v13}, Ljava/lang/Long;->longValue()J

    .line 436
    .line 437
    .line 438
    move-result-wide v19

    .line 439
    const/16 v21, 0x0

    .line 440
    .line 441
    const/16 v18, 0x2

    .line 442
    .line 443
    move-wide v15, v8

    .line 444
    move-object/from16 v17, v10

    .line 445
    .line 446
    invoke-direct/range {v14 .. v21}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 447
    .line 448
    .line 449
    invoke-virtual {v6, v14}, Lxao;->m(Ljava/lang/Object;)V

    .line 450
    .line 451
    .line 452
    goto :goto_d

    .line 453
    :cond_14
    instance-of v8, v13, Ljava/lang/Double;

    .line 454
    .line 455
    if-eqz v8, :cond_15

    .line 456
    .line 457
    check-cast v13, Ljava/lang/Double;

    .line 458
    .line 459
    new-instance v14, Lvds;

    .line 460
    .line 461
    iget-wide v8, v11, Lvds;->a:J

    .line 462
    .line 463
    iget-object v10, v11, Lvds;->b:Ljava/lang/String;

    .line 464
    .line 465
    invoke-virtual {v13}, Ljava/lang/Double;->doubleValue()D

    .line 466
    .line 467
    .line 468
    move-result-wide v11

    .line 469
    invoke-static {v11, v12}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 470
    .line 471
    .line 472
    move-result-wide v19

    .line 473
    const/16 v21, 0x0

    .line 474
    .line 475
    const/16 v18, 0x3

    .line 476
    .line 477
    move-wide v15, v8

    .line 478
    move-object/from16 v17, v10

    .line 479
    .line 480
    invoke-direct/range {v14 .. v21}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 481
    .line 482
    .line 483
    invoke-virtual {v6, v14}, Lxao;->m(Ljava/lang/Object;)V

    .line 484
    .line 485
    .line 486
    :goto_d
    move/from16 v8, v22

    .line 487
    .line 488
    goto/16 :goto_b

    .line 489
    .line 490
    :cond_15
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 491
    .line 492
    invoke-virtual {v11}, Lvds;->b()Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v1

    .line 496
    invoke-virtual {v13}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v2

    .line 500
    new-instance v3, Ljava/lang/StringBuilder;

    .line 501
    .line 502
    const-string v4, "Cannot serialize override for existing flag "

    .line 503
    .line 504
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 508
    .line 509
    .line 510
    invoke-virtual {v3, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 511
    .line 512
    .line 513
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 514
    .line 515
    .line 516
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 517
    .line 518
    .line 519
    move-result-object v1

    .line 520
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 521
    .line 522
    .line 523
    throw v0

    .line 524
    :cond_16
    move/from16 v22, v8

    .line 525
    .line 526
    const-wide/16 v23, 0x0

    .line 527
    .line 528
    invoke-interface {v7}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 529
    .line 530
    .line 531
    move-result-object v2

    .line 532
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 533
    .line 534
    .line 535
    move-result-object v2

    .line 536
    :goto_e
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 537
    .line 538
    .line 539
    move-result v8

    .line 540
    if-eqz v8, :cond_20

    .line 541
    .line 542
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v8

    .line 546
    check-cast v8, Ljava/lang/String;

    .line 547
    .line 548
    invoke-interface {v7, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 549
    .line 550
    .line 551
    move-result-object v9

    .line 552
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 553
    .line 554
    .line 555
    move-result v10

    .line 556
    const/16 v11, 0x13

    .line 557
    .line 558
    if-gt v10, v11, :cond_19

    .line 559
    .line 560
    if-eqz v10, :cond_19

    .line 561
    .line 562
    invoke-virtual {v8, v4}, Ljava/lang/String;->charAt(I)C

    .line 563
    .line 564
    .line 565
    move-result v11

    .line 566
    add-int/lit8 v11, v11, -0x30

    .line 567
    .line 568
    int-to-long v13, v11

    .line 569
    const-wide/16 v15, 0x1

    .line 570
    .line 571
    cmp-long v11, v13, v15

    .line 572
    .line 573
    if-ltz v11, :cond_19

    .line 574
    .line 575
    const-wide/16 v15, 0x9

    .line 576
    .line 577
    cmp-long v11, v13, v15

    .line 578
    .line 579
    if-gtz v11, :cond_19

    .line 580
    .line 581
    move v11, v3

    .line 582
    :goto_f
    if-ge v11, v10, :cond_18

    .line 583
    .line 584
    invoke-virtual {v8, v11}, Ljava/lang/String;->charAt(I)C

    .line 585
    .line 586
    .line 587
    move-result v15

    .line 588
    add-int/lit8 v15, v15, -0x30

    .line 589
    .line 590
    ushr-int/lit8 v16, v15, 0x1f

    .line 591
    .line 592
    const/16 v3, 0x9

    .line 593
    .line 594
    if-le v15, v3, :cond_17

    .line 595
    .line 596
    const/4 v3, 0x1

    .line 597
    goto :goto_10

    .line 598
    :cond_17
    move v3, v4

    .line 599
    :goto_10
    or-int v16, v16, v3

    .line 600
    .line 601
    if-nez v16, :cond_19

    .line 602
    .line 603
    const-wide/16 v16, 0xa

    .line 604
    .line 605
    mul-long v13, v13, v16

    .line 606
    .line 607
    int-to-long v4, v15

    .line 608
    add-long/2addr v13, v4

    .line 609
    add-int/lit8 v11, v11, 0x1

    .line 610
    .line 611
    const/4 v4, 0x0

    .line 612
    goto :goto_f

    .line 613
    :cond_18
    cmp-long v4, v13, v23

    .line 614
    .line 615
    if-ltz v4, :cond_19

    .line 616
    .line 617
    const-wide v4, 0x1fffffffffffffffL

    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    cmp-long v4, v13, v4

    .line 623
    .line 624
    if-gtz v4, :cond_19

    .line 625
    .line 626
    move-wide v14, v13

    .line 627
    goto :goto_11

    .line 628
    :cond_19
    move-wide/from16 v14, v23

    .line 629
    .line 630
    :goto_11
    cmp-long v4, v14, v23

    .line 631
    .line 632
    if-nez v4, :cond_1a

    .line 633
    .line 634
    move-object/from16 v16, v8

    .line 635
    .line 636
    goto :goto_12

    .line 637
    :cond_1a
    const/16 v16, 0x0

    .line 638
    .line 639
    :goto_12
    instance-of v4, v9, Ljava/lang/String;

    .line 640
    .line 641
    if-eqz v4, :cond_1b

    .line 642
    .line 643
    new-instance v13, Lvds;

    .line 644
    .line 645
    const/16 v17, 0x4

    .line 646
    .line 647
    const-wide/16 v18, 0x0

    .line 648
    .line 649
    move-object/from16 v20, v9

    .line 650
    .line 651
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 652
    .line 653
    .line 654
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 655
    .line 656
    .line 657
    goto :goto_13

    .line 658
    :cond_1b
    move-object v4, v9

    .line 659
    instance-of v5, v4, [B

    .line 660
    .line 661
    if-eqz v5, :cond_1c

    .line 662
    .line 663
    new-instance v13, Lvds;

    .line 664
    .line 665
    const/16 v17, 0x5

    .line 666
    .line 667
    const-wide/16 v18, 0x0

    .line 668
    .line 669
    move-object/from16 v20, v4

    .line 670
    .line 671
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 672
    .line 673
    .line 674
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 675
    .line 676
    .line 677
    goto :goto_13

    .line 678
    :cond_1c
    instance-of v5, v4, Ljava/lang/Boolean;

    .line 679
    .line 680
    if-eqz v5, :cond_1d

    .line 681
    .line 682
    move-object v9, v4

    .line 683
    check-cast v9, Ljava/lang/Boolean;

    .line 684
    .line 685
    new-instance v13, Lvds;

    .line 686
    .line 687
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 688
    .line 689
    .line 690
    move-result v17

    .line 691
    const-wide/16 v18, 0x0

    .line 692
    .line 693
    const/16 v20, 0x0

    .line 694
    .line 695
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 696
    .line 697
    .line 698
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 699
    .line 700
    .line 701
    goto :goto_13

    .line 702
    :cond_1d
    instance-of v5, v4, Ljava/lang/Long;

    .line 703
    .line 704
    if-eqz v5, :cond_1e

    .line 705
    .line 706
    new-instance v13, Lvds;

    .line 707
    .line 708
    move-object v9, v4

    .line 709
    check-cast v9, Ljava/lang/Long;

    .line 710
    .line 711
    invoke-virtual {v9}, Ljava/lang/Long;->longValue()J

    .line 712
    .line 713
    .line 714
    move-result-wide v18

    .line 715
    const/16 v20, 0x0

    .line 716
    .line 717
    const/16 v17, 0x2

    .line 718
    .line 719
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 720
    .line 721
    .line 722
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 723
    .line 724
    .line 725
    goto :goto_13

    .line 726
    :cond_1e
    instance-of v5, v4, Ljava/lang/Double;

    .line 727
    .line 728
    if-eqz v5, :cond_1f

    .line 729
    .line 730
    move-object v9, v4

    .line 731
    check-cast v9, Ljava/lang/Double;

    .line 732
    .line 733
    new-instance v13, Lvds;

    .line 734
    .line 735
    invoke-virtual {v9}, Ljava/lang/Double;->doubleValue()D

    .line 736
    .line 737
    .line 738
    move-result-wide v4

    .line 739
    invoke-static {v4, v5}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 740
    .line 741
    .line 742
    move-result-wide v18

    .line 743
    const/16 v20, 0x0

    .line 744
    .line 745
    const/16 v17, 0x3

    .line 746
    .line 747
    invoke-direct/range {v13 .. v20}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 748
    .line 749
    .line 750
    invoke-virtual {v6, v13}, Lxao;->m(Ljava/lang/Object;)V

    .line 751
    .line 752
    .line 753
    :goto_13
    const/4 v3, 0x1

    .line 754
    const/4 v4, 0x0

    .line 755
    goto/16 :goto_e

    .line 756
    .line 757
    :cond_1f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 758
    .line 759
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 760
    .line 761
    .line 762
    move-result-object v1

    .line 763
    new-instance v2, Ljava/lang/StringBuilder;

    .line 764
    .line 765
    const-string v3, "Cannot serialize override "

    .line 766
    .line 767
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 768
    .line 769
    .line 770
    invoke-virtual {v2, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 771
    .line 772
    .line 773
    invoke-virtual {v2, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 774
    .line 775
    .line 776
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 777
    .line 778
    .line 779
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 780
    .line 781
    .line 782
    move-result-object v1

    .line 783
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 784
    .line 785
    .line 786
    throw v0

    .line 787
    :cond_20
    new-instance v2, Lvdt;

    .line 788
    .line 789
    invoke-virtual {v6}, Lxao;->l()Lxaq;

    .line 790
    .line 791
    .line 792
    move-result-object v4

    .line 793
    invoke-direct {v2, v4}, Lvdt;-><init>(Lxaq;)V

    .line 794
    .line 795
    .line 796
    goto :goto_14

    .line 797
    :cond_21
    move/from16 v22, v8

    .line 798
    .line 799
    :goto_14
    iget-object v2, v2, Lvdt;->b:Lxaq;

    .line 800
    .line 801
    invoke-virtual {v2}, Lxaq;->size()I

    .line 802
    .line 803
    .line 804
    move-result v4

    .line 805
    add-int/lit8 v4, v4, 0x3

    .line 806
    .line 807
    const-string v5, "expectedSize"

    .line 808
    .line 809
    invoke-static {v4, v5}, Lwcs;->aY(ILjava/lang/String;)V

    .line 810
    .line 811
    .line 812
    new-instance v5, Lwza;

    .line 813
    .line 814
    invoke-direct {v5, v4}, Lwza;-><init>(I)V

    .line 815
    .line 816
    .line 817
    invoke-virtual {v2}, Lxaq;->k()Lxfo;

    .line 818
    .line 819
    .line 820
    move-result-object v2

    .line 821
    :goto_15
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 822
    .line 823
    .line 824
    move-result v4

    .line 825
    if-eqz v4, :cond_22

    .line 826
    .line 827
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 828
    .line 829
    .line 830
    move-result-object v4

    .line 831
    check-cast v4, Lvds;

    .line 832
    .line 833
    invoke-virtual {v4}, Lvds;->b()Ljava/lang/String;

    .line 834
    .line 835
    .line 836
    move-result-object v6

    .line 837
    invoke-virtual {v4}, Lvds;->a()Ljava/lang/Object;

    .line 838
    .line 839
    .line 840
    move-result-object v4

    .line 841
    invoke-virtual {v5, v6, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 842
    .line 843
    .line 844
    goto :goto_15

    .line 845
    :cond_22
    invoke-virtual {v1}, Lvdv;->b()Ljava/lang/String;

    .line 846
    .line 847
    .line 848
    move-result-object v2

    .line 849
    const-string v4, "__phenotype_server_token"

    .line 850
    .line 851
    invoke-virtual {v5, v4, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 852
    .line 853
    .line 854
    invoke-virtual {v1}, Lvdv;->c()Ljava/lang/String;

    .line 855
    .line 856
    .line 857
    move-result-object v2

    .line 858
    const-string v4, "__phenotype_snapshot_token"

    .line 859
    .line 860
    invoke-virtual {v5, v4, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 861
    .line 862
    .line 863
    invoke-virtual {v1}, Lvdv;->a()J

    .line 864
    .line 865
    .line 866
    move-result-wide v1

    .line 867
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 868
    .line 869
    .line 870
    move-result-object v1

    .line 871
    const-string v2, "__phenotype_configuration_version"

    .line 872
    .line 873
    invoke-virtual {v5, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 874
    .line 875
    .line 876
    const/4 v3, 0x0

    .line 877
    invoke-virtual {v5, v3}, Lwza;->f(Z)Lwze;

    .line 878
    .line 879
    .line 880
    move-result-object v1

    .line 881
    iput-object v1, v0, Lvft;->d:Ljava/lang/Object;

    .line 882
    .line 883
    move-object/from16 v1, p2

    .line 884
    .line 885
    iput-object v1, v0, Lvft;->e:Ljava/lang/Object;

    .line 886
    .line 887
    return-void
.end method

.method public constructor <init>(Lvfv;Lvfs;)V
    .locals 12

    .line 893
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lvfv;->a:Lvfv;

    invoke-virtual {v0, p1}, Laaxe;->equals(Ljava/lang/Object;)Z

    move-result v0

    iput-boolean v0, p0, Lvft;->a:Z

    iget-object v0, p1, Lvfv;->c:Ljava/lang/String;

    iput-object v0, p0, Lvft;->b:Ljava/lang/Object;

    iget-object v0, p1, Lvfv;->d:Laawg;

    iput-object v0, p0, Lvft;->c:Ljava/lang/Object;

    iget-object v0, p1, Lvfv;->e:Ljava/lang/String;

    iget-wide v0, p1, Lvfv;->f:J

    .line 894
    sget-object v0, Lxej;->a:Lxej;

    iget-object v0, p1, Lvfv;->g:Laaxu;

    .line 895
    invoke-interface {v0}, Laaxu;->size()I

    move-result v0

    const/4 v1, 0x3

    add-int/2addr v0, v1

    const-string v2, "expectedSize"

    .line 896
    invoke-static {v0, v2}, Lwcs;->aY(ILjava/lang/String;)V

    new-instance v2, Lwza;

    .line 897
    invoke-direct {v2, v0}, Lwza;-><init>(I)V

    iget-object v0, p1, Lvfv;->g:Laaxu;

    .line 898
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    const/4 v4, 0x0

    if-eqz v3, :cond_11

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lvfw;

    iget v5, v3, Lvfw;->c:I

    const/4 v6, 0x1

    const/4 v7, 0x6

    const/4 v8, 0x5

    const/4 v9, 0x4

    const/4 v10, 0x2

    if-eqz v5, :cond_5

    if-eq v5, v10, :cond_4

    if-eq v5, v1, :cond_3

    if-eq v5, v9, :cond_2

    if-eq v5, v8, :cond_1

    if-eq v5, v7, :cond_0

    move v11, v4

    goto :goto_1

    :cond_0
    move v11, v8

    goto :goto_1

    :cond_1
    move v11, v9

    goto :goto_1

    :cond_2
    move v11, v1

    goto :goto_1

    :cond_3
    move v11, v10

    goto :goto_1

    :cond_4
    move v11, v6

    goto :goto_1

    :cond_5
    move v11, v7

    :goto_1
    if-eqz v11, :cond_10

    add-int/lit8 v11, v11, -0x1

    if-eqz v11, :cond_d

    if-eq v11, v6, :cond_b

    if-eq v11, v10, :cond_9

    if-eq v11, v1, :cond_7

    if-ne v11, v9, :cond_f

    iget-object v4, v3, Lvfw;->e:Ljava/lang/String;

    if-ne v5, v7, :cond_6

    iget-object v3, v3, Lvfw;->d:Ljava/lang/Object;

    .line 899
    check-cast v3, Laawg;

    goto :goto_2

    .line 900
    :cond_6
    sget-object v3, Laawg;->d:Laawg;

    .line 901
    :goto_2
    invoke-virtual {v3}, Laawg;->A()[B

    move-result-object v3

    invoke-virtual {v2, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    goto :goto_6

    .line 902
    :cond_7
    iget-object v4, v3, Lvfw;->e:Ljava/lang/String;

    if-ne v5, v8, :cond_8

    iget-object v3, v3, Lvfw;->d:Ljava/lang/Object;

    .line 903
    check-cast v3, Ljava/lang/String;

    goto :goto_3

    .line 904
    :cond_8
    const-string v3, ""

    :goto_3
    invoke-virtual {v2, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    goto :goto_6

    .line 905
    :cond_9
    iget-object v4, v3, Lvfw;->e:Ljava/lang/String;

    if-ne v5, v9, :cond_a

    iget-object v3, v3, Lvfw;->d:Ljava/lang/Object;

    .line 906
    check-cast v3, Ljava/lang/Double;

    invoke-virtual {v3}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v5

    goto :goto_4

    :cond_a
    const-wide/16 v5, 0x0

    .line 907
    :goto_4
    invoke-static {v5, v6}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v3

    invoke-virtual {v2, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    goto :goto_6

    .line 908
    :cond_b
    iget-object v6, v3, Lvfw;->e:Ljava/lang/String;

    if-ne v5, v1, :cond_c

    iget-object v3, v3, Lvfw;->d:Ljava/lang/Object;

    .line 909
    check-cast v3, Ljava/lang/Boolean;

    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    .line 910
    :cond_c
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    invoke-virtual {v2, v6, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    goto :goto_6

    .line 911
    :cond_d
    iget-object v4, v3, Lvfw;->e:Ljava/lang/String;

    if-ne v5, v10, :cond_e

    iget-object v3, v3, Lvfw;->d:Ljava/lang/Object;

    .line 912
    check-cast v3, Ljava/lang/Long;

    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    move-result-wide v5

    goto :goto_5

    :cond_e
    const-wide/16 v5, 0x0

    .line 913
    :goto_5
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v3

    invoke-virtual {v2, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_f
    :goto_6
    goto/16 :goto_0

    :cond_10
    const/4 p0, 0x0

    .line 914
    throw p0

    :cond_11
    iget-object v0, p1, Lvfv;->e:Ljava/lang/String;

    const-string v1, "__phenotype_server_token"

    .line 915
    invoke-virtual {v2, v1, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    iget-object v0, p1, Lvfv;->c:Ljava/lang/String;

    const-string v1, "__phenotype_snapshot_token"

    .line 916
    invoke-virtual {v2, v1, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    iget-wide v0, p1, Lvfv;->f:J

    .line 917
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object p1

    const-string v0, "__phenotype_configuration_version"

    .line 918
    invoke-virtual {v2, v0, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 919
    invoke-virtual {v2, v4}, Lwza;->f(Z)Lwze;

    move-result-object p1

    iput-object p1, p0, Lvft;->d:Ljava/lang/Object;

    iput-object p2, p0, Lvft;->e:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lvft;->e:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lvfs;

    .line 4
    .line 5
    iget-boolean p0, p0, Lvfs;->a:Z

    .line 6
    .line 7
    return p0
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lvft;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method
