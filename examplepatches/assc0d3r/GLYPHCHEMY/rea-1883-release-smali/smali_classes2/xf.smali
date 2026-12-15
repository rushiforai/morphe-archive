.class final Lxf;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Lxg;

.field final synthetic d:Ljava/util/Collection;

.field final synthetic e:Z


# direct methods
.method public constructor <init>(Lxg;Ljava/util/Collection;ZLacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxf;->c:Lxg;

    .line 2
    .line 3
    iput-object p2, p0, Lxf;->d:Ljava/util/Collection;

    .line 4
    .line 5
    iput-boolean p3, p0, Lxf;->e:Z

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lxf;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lxf;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lxf;->b:I

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    iget-object v0, v0, Lxf;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    move-object v1, v0

    .line 15
    goto/16 :goto_4

    .line 16
    .line 17
    :cond_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v2, "CXCP"

    .line 21
    .line 22
    const/4 v3, 0x3

    .line 23
    invoke-static {v2, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 24
    .line 25
    .line 26
    iget-object v2, v0, Lxf;->c:Lxg;

    .line 27
    .line 28
    iget-object v4, v2, Lxg;->g:Lactd;

    .line 29
    .line 30
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, Lql;

    .line 35
    .line 36
    if-eqz v4, :cond_1

    .line 37
    .line 38
    iget-object v4, v4, Lql;->c:Laqz;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    const/4 v4, 0x0

    .line 42
    :goto_0
    iget-object v6, v0, Lxf;->d:Ljava/util/Collection;

    .line 43
    .line 44
    iget-boolean v7, v0, Lxf;->e:Z

    .line 45
    .line 46
    new-instance v8, Lql;

    .line 47
    .line 48
    const/4 v9, 0x0

    .line 49
    invoke-direct {v8, v6, v7, v4, v9}, Lql;-><init>(Ljava/util/Collection;ZLaqz;Z)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v8}, Lql;->c()Lasu;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    const/4 v7, 0x1

    .line 57
    if-nez v6, :cond_2

    .line 58
    .line 59
    const-string v6, "CXCP"

    .line 60
    .line 61
    invoke-static {v6, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 62
    .line 63
    .line 64
    new-instance v6, Last;

    .line 65
    .line 66
    invoke-direct {v6}, Last;-><init>()V

    .line 67
    .line 68
    .line 69
    new-instance v8, Lasn;

    .line 70
    .line 71
    invoke-direct {v8}, Lasn;-><init>()V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v8, v7}, Lasn;->m(I)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v8}, Lasn;->a()Lasu;

    .line 78
    .line 79
    .line 80
    move-result-object v8

    .line 81
    invoke-virtual {v6, v8}, Last;->q(Lasu;)V

    .line 82
    .line 83
    .line 84
    invoke-static {v6, v4}, Ljz;->A(Last;Laqz;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v6}, Lasn;->a()Lasu;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    :cond_2
    const-string v4, "CXCP"

    .line 92
    .line 93
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 94
    .line 95
    .line 96
    iget-object v4, v2, Lxg;->d:Lsw;

    .line 97
    .line 98
    iget-object v8, v6, Lasu;->g:Laqv;

    .line 99
    .line 100
    invoke-virtual {v8}, Laqv;->d()Ljava/util/List;

    .line 101
    .line 102
    .line 103
    move-result-object v10

    .line 104
    const-string v11, "getSurfaces(...)"

    .line 105
    .line 106
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v4, v10}, Lsw;->c(Ljava/util/Collection;)Ljava/util/Set;

    .line 110
    .line 111
    .line 112
    move-result-object v13

    .line 113
    const-string v4, "CXCP"

    .line 114
    .line 115
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 116
    .line 117
    .line 118
    iget-boolean v3, v2, Lxg;->h:Z

    .line 119
    .line 120
    if-nez v3, :cond_b

    .line 121
    .line 122
    new-instance v3, Lacyx;

    .line 123
    .line 124
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 125
    .line 126
    .line 127
    new-instance v4, Lacyx;

    .line 128
    .line 129
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 130
    .line 131
    .line 132
    new-instance v10, Lacyx;

    .line 133
    .line 134
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 135
    .line 136
    .line 137
    iget-object v11, v2, Lxg;->i:Ljava/util/Map;

    .line 138
    .line 139
    monitor-enter v11

    .line 140
    :try_start_0
    sget-object v12, Lwt;->a:Lwt;

    .line 141
    .line 142
    iget-object v14, v2, Lxg;->m:Laalt;

    .line 143
    .line 144
    iget-object v14, v14, Laalt;->e:Ljava/lang/Object;

    .line 145
    .line 146
    new-instance v15, Lww;

    .line 147
    .line 148
    move/from16 p1, v9

    .line 149
    .line 150
    new-instance v9, Lsx;

    .line 151
    .line 152
    invoke-direct {v9}, Lsx;-><init>()V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v6}, Lasu;->c()Landroid/util/Range;

    .line 156
    .line 157
    .line 158
    move-result-object v5

    .line 159
    sget-object v7, Lasz;->a:Landroid/util/Range;

    .line 160
    .line 161
    invoke-static {v5, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    if-nez v5, :cond_3

    .line 166
    .line 167
    sget-object v5, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_TARGET_FPS_RANGE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 168
    .line 169
    const-string v7, "CONTROL_AE_TARGET_FPS_RANGE"

    .line 170
    .line 171
    invoke-static {v5, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v6}, Lasu;->c()Landroid/util/Range;

    .line 175
    .line 176
    .line 177
    move-result-object v7

    .line 178
    invoke-virtual {v9, v5, v7}, Lsx;->c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    :cond_3
    invoke-virtual {v6}, Lasu;->d()Laqz;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    const-string v7, "getImplementationOptions(...)"

    .line 186
    .line 187
    invoke-static {v5, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v9, v5}, Lsx;->b(Laqz;)V

    .line 191
    .line 192
    .line 193
    iget-object v5, v8, Laqv;->h:Latg;

    .line 194
    .line 195
    new-instance v7, Ljava/util/LinkedHashMap;

    .line 196
    .line 197
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v5}, Latg;->b()Ljava/util/Set;

    .line 201
    .line 202
    .line 203
    move-result-object v8

    .line 204
    move-object/from16 v16, v6

    .line 205
    .line 206
    const-string v6, "listKeys(...)"

    .line 207
    .line 208
    invoke-static {v8, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 216
    .line 217
    .line 218
    move-result v8

    .line 219
    if-eqz v8, :cond_4

    .line 220
    .line 221
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v8

    .line 225
    check-cast v8, Ljava/lang/String;

    .line 226
    .line 227
    move-object/from16 v18, v6

    .line 228
    .line 229
    invoke-virtual {v5, v8}, Latg;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v6

    .line 233
    move-object/from16 v19, v5

    .line 234
    .line 235
    const-string v5, "null cannot be cast to non-null type kotlin.Any"

    .line 236
    .line 237
    invoke-static {v6, v5}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    invoke-interface {v7, v8, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-object/from16 v6, v18

    .line 244
    .line 245
    move-object/from16 v5, v19

    .line 246
    .line 247
    goto :goto_1

    .line 248
    :cond_4
    invoke-static {v7}, Lzws;->ag(Ljava/util/Map;)Ljava/util/Map;

    .line 249
    .line 250
    .line 251
    move-result-object v5

    .line 252
    const-string v6, "callbackExecutor"

    .line 253
    .line 254
    invoke-static {v14, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 255
    .line 256
    .line 257
    const/4 v6, 0x1

    .line 258
    new-array v7, v6, [Labc;

    .line 259
    .line 260
    invoke-virtual/range {v16 .. v16}, Lasu;->f()Ljava/util/List;

    .line 261
    .line 262
    .line 263
    move-result-object v6

    .line 264
    const-string v8, "getRepeatingCameraCaptureCallbacks(...)"

    .line 265
    .line 266
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    invoke-static {v6, v14}, La;->bM(Ljava/util/Collection;Ljava/util/concurrent/Executor;)Lta;

    .line 270
    .line 271
    .line 272
    move-result-object v6

    .line 273
    aput-object v6, v7, p1

    .line 274
    .line 275
    const/16 v17, 0x1

    .line 276
    .line 277
    invoke-static/range {v17 .. v17}, Lzws;->Y(I)I

    .line 278
    .line 279
    .line 280
    move-result v6

    .line 281
    new-instance v8, Ljava/util/LinkedHashSet;

    .line 282
    .line 283
    invoke-direct {v8, v6}, Ljava/util/LinkedHashSet;-><init>(I)V

    .line 284
    .line 285
    .line 286
    invoke-static {v7, v8}, Lacsp;->G([Ljava/lang/Object;Ljava/util/Collection;)V

    .line 287
    .line 288
    .line 289
    invoke-virtual/range {v16 .. v16}, Lasu;->b()I

    .line 290
    .line 291
    .line 292
    move-result v6

    .line 293
    new-instance v7, Labh;

    .line 294
    .line 295
    invoke-direct {v7, v6}, Labh;-><init>(I)V

    .line 296
    .line 297
    .line 298
    invoke-direct {v15, v9, v5, v8, v7}, Lww;-><init>(Lsx;Ljava/util/Map;Ljava/util/Set;Labh;)V

    .line 299
    .line 300
    .line 301
    invoke-interface {v11, v12, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    invoke-static {v11}, Lxg;->r(Ljava/util/Map;)Lww;

    .line 305
    .line 306
    .line 307
    move-result-object v5

    .line 308
    iget-object v6, v5, Lww;->a:Lsx;

    .line 309
    .line 310
    invoke-virtual {v6}, Lsx;->a()Lsy;

    .line 311
    .line 312
    .line 313
    move-result-object v6

    .line 314
    invoke-static {v6}, La;->bO(Laqz;)Ljava/util/Map;

    .line 315
    .line 316
    .line 317
    move-result-object v6

    .line 318
    iput-object v6, v3, Lacyx;->a:Ljava/lang/Object;

    .line 319
    .line 320
    iget-object v6, v5, Lww;->d:Labh;

    .line 321
    .line 322
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 323
    .line 324
    .line 325
    iget v6, v6, Labh;->a:I

    .line 326
    .line 327
    const/4 v7, -0x1

    .line 328
    if-eq v6, v7, :cond_5

    .line 329
    .line 330
    iget-object v6, v5, Lww;->d:Labh;

    .line 331
    .line 332
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 333
    .line 334
    .line 335
    iget v6, v6, Labh;->a:I

    .line 336
    .line 337
    goto :goto_2

    .line 338
    :cond_5
    const/4 v6, 0x1

    .line 339
    :goto_2
    invoke-virtual {v2}, Lxg;->a()Lti;

    .line 340
    .line 341
    .line 342
    move-result-object v7

    .line 343
    invoke-interface {v7, v6}, Lti;->b(I)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v2}, Lxg;->n()Lwb;

    .line 347
    .line 348
    .line 349
    move-result-object v7

    .line 350
    if-eqz v7, :cond_6

    .line 351
    .line 352
    invoke-virtual {v7}, Lwb;->e()I

    .line 353
    .line 354
    .line 355
    move-result v7

    .line 356
    if-eq v7, v6, :cond_7

    .line 357
    .line 358
    :cond_6
    new-instance v7, Ljava/lang/Integer;

    .line 359
    .line 360
    invoke-direct {v7, v6}, Ljava/lang/Integer;-><init>(I)V

    .line 361
    .line 362
    .line 363
    iput-object v7, v10, Lacyx;->a:Ljava/lang/Object;

    .line 364
    .line 365
    :cond_7
    move-object v7, v10

    .line 366
    invoke-virtual {v2}, Lxg;->o()Lxk;

    .line 367
    .line 368
    .line 369
    move-result-object v10

    .line 370
    iget-object v8, v3, Lacyx;->a:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast v8, Ljava/util/Map;

    .line 373
    .line 374
    sget-object v9, Lwl;->a:Laka;

    .line 375
    .line 376
    invoke-static {v5}, Lxg;->s(Lww;)Latg;

    .line 377
    .line 378
    .line 379
    move-result-object v12

    .line 380
    new-instance v14, Lactk;

    .line 381
    .line 382
    invoke-direct {v14, v9, v12}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 383
    .line 384
    .line 385
    invoke-static {v14}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 386
    .line 387
    .line 388
    move-result-object v12

    .line 389
    new-instance v14, Labh;

    .line 390
    .line 391
    invoke-direct {v14, v6}, Labh;-><init>(I)V

    .line 392
    .line 393
    .line 394
    iget-object v15, v5, Lww;->c:Ljava/util/Set;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 395
    .line 396
    const/16 v16, 0x0

    .line 397
    .line 398
    move-object v5, v11

    .line 399
    move-object v11, v8

    .line 400
    :try_start_1
    invoke-virtual/range {v10 .. v16}, Lxk;->c(Ljava/util/Map;Ljava/util/Map;Ljava/util/Set;Labh;Ljava/util/Set;Lahe;)Lactk;

    .line 401
    .line 402
    .line 403
    move-result-object v6

    .line 404
    iput-object v6, v4, Lacyx;->a:Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 405
    .line 406
    monitor-exit v5

    .line 407
    iget-object v5, v7, Lacyx;->a:Ljava/lang/Object;

    .line 408
    .line 409
    if-eqz v5, :cond_8

    .line 410
    .line 411
    invoke-virtual {v2}, Lxg;->n()Lwb;

    .line 412
    .line 413
    .line 414
    move-result-object v5

    .line 415
    if-eqz v5, :cond_8

    .line 416
    .line 417
    iget-object v6, v7, Lacyx;->a:Ljava/lang/Object;

    .line 418
    .line 419
    check-cast v6, Ljava/lang/Number;

    .line 420
    .line 421
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 422
    .line 423
    .line 424
    move-result v6

    .line 425
    invoke-virtual {v5, v6}, Lwb;->j(I)V

    .line 426
    .line 427
    .line 428
    :cond_8
    iget-object v5, v2, Lxg;->f:Lalb;

    .line 429
    .line 430
    invoke-static {v5}, Lyc;->a(Lalb;)Lyb;

    .line 431
    .line 432
    .line 433
    move-result-object v5

    .line 434
    if-eqz v5, :cond_9

    .line 435
    .line 436
    iget-object v3, v3, Lacyx;->a:Ljava/lang/Object;

    .line 437
    .line 438
    check-cast v3, Ljava/util/Map;

    .line 439
    .line 440
    invoke-static {v3}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 441
    .line 442
    .line 443
    move-result-object v3

    .line 444
    invoke-static {v5, v3}, Lyc;->b(Lyb;Ljava/util/Map;)V

    .line 445
    .line 446
    .line 447
    :cond_9
    iget-object v3, v4, Lacyx;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast v3, Lactk;

    .line 450
    .line 451
    iget-object v4, v3, Lactk;->a:Ljava/lang/Object;

    .line 452
    .line 453
    check-cast v4, Ladco;

    .line 454
    .line 455
    iget-object v3, v3, Lactk;->b:Ljava/lang/Object;

    .line 456
    .line 457
    check-cast v3, Ljava/lang/Boolean;

    .line 458
    .line 459
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 460
    .line 461
    .line 462
    move-result v3

    .line 463
    if-eqz v3, :cond_a

    .line 464
    .line 465
    invoke-virtual {v2}, Lxg;->o()Lxk;

    .line 466
    .line 467
    .line 468
    move-result-object v2

    .line 469
    iput-object v4, v0, Lxf;->a:Ljava/lang/Object;

    .line 470
    .line 471
    const/4 v6, 0x1

    .line 472
    iput v6, v0, Lxf;->b:I

    .line 473
    .line 474
    const/4 v3, 0x0

    .line 475
    invoke-virtual {v2, v3, v0}, Lxk;->b(Lahe;Lacvx;)Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    if-eq v0, v1, :cond_c

    .line 480
    .line 481
    :cond_a
    move-object v1, v4

    .line 482
    goto :goto_4

    .line 483
    :catchall_0
    move-exception v0

    .line 484
    goto :goto_3

    .line 485
    :catchall_1
    move-exception v0

    .line 486
    move-object v5, v11

    .line 487
    :goto_3
    monitor-exit v5

    .line 488
    throw v0

    .line 489
    :cond_b
    const/4 v3, 0x0

    .line 490
    move-object v1, v3

    .line 491
    :goto_4
    if-nez v1, :cond_c

    .line 492
    .line 493
    sget-object v1, Lxg;->l:Ladby;

    .line 494
    .line 495
    :cond_c
    return-object v1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lxf;

    .line 2
    .line 3
    iget-object v1, p0, Lxf;->c:Lxg;

    .line 4
    .line 5
    iget-object v2, p0, Lxf;->d:Ljava/util/Collection;

    .line 6
    .line 7
    iget-boolean p0, p0, Lxf;->e:Z

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Lxf;-><init>(Lxg;Ljava/util/Collection;ZLacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
