.class final Lagd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labug;


# instance fields
.field private final a:Lagg;

.field private final b:Lage;

.field private final c:I


# direct methods
.method public constructor <init>(Lagg;Lage;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lagd;->a:Lagg;

    .line 5
    .line 6
    iput-object p2, p0, Lagd;->b:Lage;

    .line 7
    .line 8
    iput p3, p0, Lagd;->c:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lagd;->c:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v1, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    new-instance v1, Lsl;

    .line 11
    .line 12
    invoke-direct {v1, v2}, Lsl;-><init>([C)V

    .line 13
    .line 14
    .line 15
    return-object v1

    .line 16
    :pswitch_0
    iget-object v0, v0, Lagd;->b:Lage;

    .line 17
    .line 18
    new-instance v1, Lahj;

    .line 19
    .line 20
    iget-object v2, v0, Lage;->f:Labug;

    .line 21
    .line 22
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lahy;

    .line 27
    .line 28
    iget-object v3, v0, Lage;->c:Labug;

    .line 29
    .line 30
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lzk;

    .line 35
    .line 36
    iget-object v4, v0, Lage;->s:Labug;

    .line 37
    .line 38
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    check-cast v4, Lsl;

    .line 43
    .line 44
    iget-object v0, v0, Lage;->d:Labug;

    .line 45
    .line 46
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Laib;

    .line 51
    .line 52
    invoke-direct {v1, v2, v3, v4, v0}, Lahj;-><init>(Lahy;Lzk;Lsl;Laib;)V

    .line 53
    .line 54
    .line 55
    return-object v1

    .line 56
    :pswitch_1
    iget-object v0, v0, Lagd;->b:Lage;

    .line 57
    .line 58
    new-instance v1, Lya;

    .line 59
    .line 60
    iget-object v2, v0, Lage;->o:Labug;

    .line 61
    .line 62
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    check-cast v2, Lya;

    .line 67
    .line 68
    iget-object v3, v0, Lage;->f:Labug;

    .line 69
    .line 70
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    check-cast v3, Lahy;

    .line 75
    .line 76
    iget-object v0, v0, Lage;->p:Labug;

    .line 77
    .line 78
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    check-cast v0, Ladci;

    .line 83
    .line 84
    invoke-direct {v1, v2, v3, v0}, Lya;-><init>(Lya;Lahy;Ladci;)V

    .line 85
    .line 86
    .line 87
    return-object v1

    .line 88
    :pswitch_2
    iget-object v0, v0, Lagd;->a:Lagg;

    .line 89
    .line 90
    iget-object v1, v0, Lagg;->d:Labug;

    .line 91
    .line 92
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    check-cast v1, Lzpm;

    .line 97
    .line 98
    iget-object v0, v0, Lagg;->b:Labug;

    .line 99
    .line 100
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    check-cast v0, Ladds;

    .line 105
    .line 106
    const-string v2, "threads"

    .line 107
    .line 108
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    const-string v2, "cameraPipeJob"

    .line 112
    .line 113
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    new-instance v2, Ladfb;

    .line 117
    .line 118
    invoke-direct {v2, v0}, Laddu;-><init>(Ladds;)V

    .line 119
    .line 120
    .line 121
    iget-object v0, v1, Lzpm;->f:Ljava/lang/Object;

    .line 122
    .line 123
    new-instance v1, Ladch;

    .line 124
    .line 125
    const-string v3, "CXCP-Graph"

    .line 126
    .line 127
    invoke-direct {v1, v3}, Ladch;-><init>(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    check-cast v0, Lacvs;

    .line 131
    .line 132
    invoke-virtual {v0, v1}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-static {v2, v0}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    return-object v1

    .line 145
    :pswitch_3
    new-instance v1, Lya;

    .line 146
    .line 147
    invoke-direct {v1, v2}, Lya;-><init>([B)V

    .line 148
    .line 149
    .line 150
    return-object v1

    .line 151
    :pswitch_4
    iget-object v0, v0, Lagd;->b:Lage;

    .line 152
    .line 153
    new-instance v1, Lya;

    .line 154
    .line 155
    iget-object v3, v0, Lage;->o:Labug;

    .line 156
    .line 157
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v3

    .line 161
    check-cast v3, Lya;

    .line 162
    .line 163
    iget-object v4, v0, Lage;->f:Labug;

    .line 164
    .line 165
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    check-cast v4, Lahy;

    .line 170
    .line 171
    iget-object v0, v0, Lage;->p:Labug;

    .line 172
    .line 173
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    check-cast v0, Ladci;

    .line 178
    .line 179
    invoke-direct {v1, v3, v4, v0, v2}, Lya;-><init>(Lya;Lahy;Ladci;[B)V

    .line 180
    .line 181
    .line 182
    return-object v1

    .line 183
    :pswitch_5
    iget-object v1, v0, Lagd;->b:Lage;

    .line 184
    .line 185
    new-instance v2, Laiu;

    .line 186
    .line 187
    iget-object v3, v1, Lage;->g:Labug;

    .line 188
    .line 189
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    check-cast v3, Labl;

    .line 194
    .line 195
    iget-object v4, v1, Lage;->j:Labug;

    .line 196
    .line 197
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v4

    .line 201
    check-cast v4, Lais;

    .line 202
    .line 203
    iget-object v0, v0, Lagd;->a:Lagg;

    .line 204
    .line 205
    iget-object v5, v0, Lagg;->B:Labug;

    .line 206
    .line 207
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v5

    .line 211
    check-cast v5, Lya;

    .line 212
    .line 213
    iget-object v0, v0, Lagg;->C:Labug;

    .line 214
    .line 215
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    move-object v6, v0

    .line 220
    check-cast v6, Laalt;

    .line 221
    .line 222
    iget-object v0, v1, Lage;->c:Labug;

    .line 223
    .line 224
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    move-object v7, v0

    .line 229
    check-cast v7, Lzk;

    .line 230
    .line 231
    invoke-direct/range {v2 .. v7}, Laiu;-><init>(Labl;Lais;Lya;Laalt;Lzk;)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_2

    .line 235
    .line 236
    :pswitch_6
    const-wide v0, 0x7fffffffffffffffL

    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    move-wide v4, v0

    .line 242
    move v2, v3

    .line 243
    :goto_0
    const/4 v6, 0x3

    .line 244
    if-ge v2, v6, :cond_1

    .line 245
    .line 246
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 247
    .line 248
    .line 249
    move-result-wide v6

    .line 250
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 251
    .line 252
    .line 253
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 254
    .line 255
    .line 256
    move-result-wide v8

    .line 257
    sub-long/2addr v8, v6

    .line 258
    cmp-long v6, v8, v4

    .line 259
    .line 260
    if-gez v6, :cond_0

    .line 261
    .line 262
    move-wide v4, v8

    .line 263
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 264
    .line 265
    goto :goto_0

    .line 266
    :cond_1
    const-wide/16 v4, 0x0

    .line 267
    .line 268
    :goto_1
    if-ge v3, v6, :cond_3

    .line 269
    .line 270
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 271
    .line 272
    .line 273
    move-result-wide v7

    .line 274
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 275
    .line 276
    .line 277
    move-result-wide v9

    .line 278
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 279
    .line 280
    .line 281
    move-result-wide v11

    .line 282
    sub-long v13, v11, v7

    .line 283
    .line 284
    cmp-long v2, v13, v0

    .line 285
    .line 286
    if-gez v2, :cond_2

    .line 287
    .line 288
    add-long/2addr v7, v11

    .line 289
    const-wide/16 v0, 0x2

    .line 290
    .line 291
    div-long/2addr v7, v0

    .line 292
    sub-long/2addr v7, v9

    .line 293
    move-wide v4, v7

    .line 294
    move-wide v0, v13

    .line 295
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 296
    .line 297
    goto :goto_1

    .line 298
    :cond_3
    new-instance v1, Ladnf;

    .line 299
    .line 300
    invoke-direct {v1, v4, v5}, Ladnf;-><init>(J)V

    .line 301
    .line 302
    .line 303
    return-object v1

    .line 304
    :pswitch_7
    new-instance v1, Lais;

    .line 305
    .line 306
    invoke-direct {v1}, Lais;-><init>()V

    .line 307
    .line 308
    .line 309
    return-object v1

    .line 310
    :pswitch_8
    iget-object v1, v0, Lagd;->b:Lage;

    .line 311
    .line 312
    iget-object v2, v1, Lage;->g:Labug;

    .line 313
    .line 314
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    check-cast v2, Laih;

    .line 319
    .line 320
    iget-object v0, v0, Lagd;->a:Lagg;

    .line 321
    .line 322
    iget-object v0, v0, Lagg;->z:Labug;

    .line 323
    .line 324
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    check-cast v0, Lzw;

    .line 329
    .line 330
    const-string v3, "streamGraphImpl"

    .line 331
    .line 332
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    const-string v3, "cameraSurfaceManager"

    .line 336
    .line 337
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    iget-object v3, v2, Laih;->k:Ljava/util/Map;

    .line 341
    .line 342
    iget-object v1, v1, Lage;->h:Labug;

    .line 343
    .line 344
    new-instance v4, Laii;

    .line 345
    .line 346
    invoke-direct {v4, v2, v1, v0, v3}, Laii;-><init>(Laih;Lactd;Lzw;Ljava/util/Map;)V

    .line 347
    .line 348
    .line 349
    move-object v1, v4

    .line 350
    return-object v1

    .line 351
    :pswitch_9
    iget-object v1, v0, Lagd;->b:Lage;

    .line 352
    .line 353
    iget-object v2, v1, Lage;->v:Lapc;

    .line 354
    .line 355
    invoke-static {v2}, Lsk;->d(Lapc;)Lzb;

    .line 356
    .line 357
    .line 358
    move-result-object v5

    .line 359
    iget-object v3, v1, Lage;->b:Labug;

    .line 360
    .line 361
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v3

    .line 365
    move-object v9, v3

    .line 366
    check-cast v9, Laalt;

    .line 367
    .line 368
    iget-object v0, v0, Lagd;->a:Lagg;

    .line 369
    .line 370
    iget-object v0, v0, Lagg;->y:Labug;

    .line 371
    .line 372
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    check-cast v0, Lyo;

    .line 377
    .line 378
    iget-object v3, v1, Lage;->f:Labug;

    .line 379
    .line 380
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v3

    .line 384
    move-object v6, v3

    .line 385
    check-cast v6, Lahy;

    .line 386
    .line 387
    iget-object v3, v1, Lage;->g:Labug;

    .line 388
    .line 389
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    check-cast v3, Labl;

    .line 394
    .line 395
    iget-object v1, v1, Lage;->i:Labug;

    .line 396
    .line 397
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    move-object v8, v1

    .line 402
    check-cast v8, Laii;

    .line 403
    .line 404
    const-string v1, "cameraBackend"

    .line 405
    .line 406
    invoke-static {v9, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    const-string v1, "cameraContext"

    .line 410
    .line 411
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    const-string v1, "graphProcessor"

    .line 415
    .line 416
    invoke-static {v6, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    const-string v1, "streamGraph"

    .line 420
    .line 421
    invoke-static {v3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 422
    .line 423
    .line 424
    const-string v1, "surfaceTracker"

    .line 425
    .line 426
    invoke-static {v8, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 427
    .line 428
    .line 429
    const-string v1, "cameraContext"

    .line 430
    .line 431
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    const-string v0, "graphListener"

    .line 435
    .line 436
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    const-string v0, "streamGraph"

    .line 440
    .line 441
    invoke-static {v3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 442
    .line 443
    .line 444
    const-string v0, "surfaceTracker"

    .line 445
    .line 446
    invoke-static {v8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    iget-object v0, v9, Laalt;->b:Ljava/lang/Object;

    .line 450
    .line 451
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    check-cast v0, Lbfo;

    .line 456
    .line 457
    move-object v1, v3

    .line 458
    new-instance v3, Lagb;

    .line 459
    .line 460
    move-object v7, v1

    .line 461
    check-cast v7, Laih;

    .line 462
    .line 463
    iget-object v1, v2, Lapc;->a:Ljava/lang/Object;

    .line 464
    .line 465
    move-object v4, v1

    .line 466
    check-cast v4, Lzf;

    .line 467
    .line 468
    invoke-direct/range {v3 .. v9}, Lagb;-><init>(Lzf;Lzb;Lahy;Labl;Laii;Laalt;)V

    .line 469
    .line 470
    .line 471
    iput-object v3, v0, Lbfo;->b:Ljava/lang/Object;

    .line 472
    .line 473
    iget-object v1, v0, Lbfo;->b:Ljava/lang/Object;

    .line 474
    .line 475
    const-class v2, Lagb;

    .line 476
    .line 477
    invoke-static {v1, v2}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 478
    .line 479
    .line 480
    new-instance v1, Lwhr;

    .line 481
    .line 482
    iget-object v2, v0, Lbfo;->b:Ljava/lang/Object;

    .line 483
    .line 484
    iget-object v0, v0, Lbfo;->c:Ljava/lang/Object;

    .line 485
    .line 486
    check-cast v0, Lagg;

    .line 487
    .line 488
    check-cast v2, Lagb;

    .line 489
    .line 490
    invoke-direct {v1, v0, v2}, Lwhr;-><init>(Lagg;Lagb;)V

    .line 491
    .line 492
    .line 493
    iget-object v0, v1, Lwhr;->c:Labug;

    .line 494
    .line 495
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    move-object v1, v0

    .line 500
    check-cast v1, Lyw;

    .line 501
    .line 502
    iget-object v2, v9, Laalt;->a:Ljava/lang/Object;

    .line 503
    .line 504
    monitor-enter v2

    .line 505
    :try_start_0
    iget-object v0, v9, Laalt;->c:Ljava/lang/Object;

    .line 506
    .line 507
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 508
    .line 509
    .line 510
    monitor-exit v2

    .line 511
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    return-object v1

    .line 515
    :catchall_0
    move-exception v0

    .line 516
    monitor-exit v2

    .line 517
    throw v0

    .line 518
    :pswitch_a
    iget-object v0, v0, Lagd;->b:Lage;

    .line 519
    .line 520
    new-instance v1, Laki;

    .line 521
    .line 522
    iget-object v2, v0, Lage;->a:Lagg;

    .line 523
    .line 524
    iget-object v3, v2, Lagg;->d:Labug;

    .line 525
    .line 526
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    move-result-object v3

    .line 530
    check-cast v3, Lzpm;

    .line 531
    .line 532
    iget-object v0, v0, Lage;->c:Labug;

    .line 533
    .line 534
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object v0

    .line 538
    check-cast v0, Lzk;

    .line 539
    .line 540
    iget-object v2, v2, Lagg;->B:Labug;

    .line 541
    .line 542
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    check-cast v2, Lya;

    .line 547
    .line 548
    invoke-direct {v1, v3, v0, v2}, Laki;-><init>(Lzpm;Lzk;Lya;)V

    .line 549
    .line 550
    .line 551
    return-object v1

    .line 552
    :pswitch_b
    iget-object v1, v0, Lagd;->b:Lage;

    .line 553
    .line 554
    new-instance v2, Laih;

    .line 555
    .line 556
    iget-object v3, v1, Lage;->c:Labug;

    .line 557
    .line 558
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 559
    .line 560
    .line 561
    move-result-object v3

    .line 562
    check-cast v3, Lzk;

    .line 563
    .line 564
    iget-object v4, v1, Lage;->v:Lapc;

    .line 565
    .line 566
    invoke-static {v4}, Lsk;->d(Lapc;)Lzb;

    .line 567
    .line 568
    .line 569
    move-result-object v4

    .line 570
    iget-object v1, v1, Lage;->e:Labug;

    .line 571
    .line 572
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 573
    .line 574
    .line 575
    move-result-object v1

    .line 576
    check-cast v1, Laki;

    .line 577
    .line 578
    iget-object v0, v0, Lagd;->a:Lagg;

    .line 579
    .line 580
    iget-object v0, v0, Lagg;->B:Labug;

    .line 581
    .line 582
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    check-cast v0, Lya;

    .line 587
    .line 588
    invoke-direct {v2, v3, v4, v1, v0}, Laih;-><init>(Lzk;Lzb;Laki;Lya;)V

    .line 589
    .line 590
    .line 591
    goto/16 :goto_2

    .line 592
    .line 593
    :pswitch_c
    iget-object v0, v0, Lagd;->b:Lage;

    .line 594
    .line 595
    iget-object v1, v0, Lage;->g:Labug;

    .line 596
    .line 597
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 598
    .line 599
    .line 600
    move-result-object v1

    .line 601
    check-cast v1, Laih;

    .line 602
    .line 603
    iget-object v2, v0, Lage;->j:Labug;

    .line 604
    .line 605
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 606
    .line 607
    .line 608
    move-result-object v2

    .line 609
    check-cast v2, Lais;

    .line 610
    .line 611
    iget-object v3, v0, Lage;->c:Labug;

    .line 612
    .line 613
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 614
    .line 615
    .line 616
    move-result-object v3

    .line 617
    check-cast v3, Lzk;

    .line 618
    .line 619
    iget-object v0, v0, Lage;->k:Labug;

    .line 620
    .line 621
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 622
    .line 623
    .line 624
    move-result-object v0

    .line 625
    check-cast v0, Ladnf;

    .line 626
    .line 627
    const-string v4, "streamGraphImpl"

    .line 628
    .line 629
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 630
    .line 631
    .line 632
    const-string v4, "frameCaptureQueue"

    .line 633
    .line 634
    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 635
    .line 636
    .line 637
    const-string v4, "cameraMetadata"

    .line 638
    .line 639
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 640
    .line 641
    .line 642
    const-string v4, "systemClockOffsets"

    .line 643
    .line 644
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 645
    .line 646
    .line 647
    sget-object v4, Landroid/hardware/camera2/CameraCharacteristics;->SENSOR_INFO_TIMESTAMP_SOURCE:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 648
    .line 649
    const-string v5, "SENSOR_INFO_TIMESTAMP_SOURCE"

    .line 650
    .line 651
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 652
    .line 653
    .line 654
    invoke-interface {v3, v4}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v3

    .line 658
    check-cast v3, Ljava/lang/Integer;

    .line 659
    .line 660
    if-eqz v3, :cond_4

    .line 661
    .line 662
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 663
    .line 664
    .line 665
    :cond_4
    iget-wide v3, v0, Ladnf;->a:J

    .line 666
    .line 667
    new-instance v0, Lait;

    .line 668
    .line 669
    invoke-direct {v0, v1, v2}, Lait;-><init>(Laih;Lais;)V

    .line 670
    .line 671
    .line 672
    move-object v1, v0

    .line 673
    return-object v1

    .line 674
    :pswitch_d
    iget-object v0, v0, Lagd;->b:Lage;

    .line 675
    .line 676
    iget-object v1, v0, Lage;->v:Lapc;

    .line 677
    .line 678
    invoke-static {v1}, Lsk;->d(Lapc;)Lzb;

    .line 679
    .line 680
    .line 681
    move-result-object v1

    .line 682
    iget-object v2, v0, Lage;->d:Labug;

    .line 683
    .line 684
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 685
    .line 686
    .line 687
    move-result-object v2

    .line 688
    check-cast v2, Laib;

    .line 689
    .line 690
    iget-object v4, v0, Lage;->l:Labug;

    .line 691
    .line 692
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 693
    .line 694
    .line 695
    move-result-object v4

    .line 696
    check-cast v4, Lait;

    .line 697
    .line 698
    iget-object v0, v0, Lage;->m:Labug;

    .line 699
    .line 700
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 701
    .line 702
    .line 703
    move-result-object v0

    .line 704
    check-cast v0, Laiu;

    .line 705
    .line 706
    const-string v5, "listener3A"

    .line 707
    .line 708
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 709
    .line 710
    .line 711
    const-string v5, "frameDistributor"

    .line 712
    .line 713
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 714
    .line 715
    .line 716
    const-string v5, "frameGraphResourceTrimmer"

    .line 717
    .line 718
    invoke-static {v0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 719
    .line 720
    .line 721
    const/4 v5, 0x1

    .line 722
    new-array v5, v5, [Labc;

    .line 723
    .line 724
    aput-object v2, v5, v3

    .line 725
    .line 726
    invoke-static {v5}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    .line 727
    .line 728
    .line 729
    move-result-object v3

    .line 730
    invoke-interface {v3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 731
    .line 732
    .line 733
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 734
    .line 735
    .line 736
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 737
    .line 738
    .line 739
    iget-object v0, v1, Lzb;->k:Ljava/util/List;

    .line 740
    .line 741
    invoke-interface {v3, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 742
    .line 743
    .line 744
    move-object v1, v3

    .line 745
    return-object v1

    .line 746
    :pswitch_e
    new-instance v1, Laib;

    .line 747
    .line 748
    invoke-direct {v1}, Laib;-><init>()V

    .line 749
    .line 750
    .line 751
    return-object v1

    .line 752
    :pswitch_f
    iget-object v1, v0, Lagd;->a:Lagg;

    .line 753
    .line 754
    new-instance v2, Lahy;

    .line 755
    .line 756
    iget-object v3, v1, Lagg;->d:Labug;

    .line 757
    .line 758
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 759
    .line 760
    .line 761
    move-result-object v3

    .line 762
    check-cast v3, Lzpm;

    .line 763
    .line 764
    iget-object v0, v0, Lagd;->b:Lage;

    .line 765
    .line 766
    iget-object v4, v0, Lage;->v:Lapc;

    .line 767
    .line 768
    invoke-static {v4}, Lsk;->d(Lapc;)Lzb;

    .line 769
    .line 770
    .line 771
    move-result-object v5

    .line 772
    iget-object v6, v0, Lage;->d:Labug;

    .line 773
    .line 774
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 775
    .line 776
    .line 777
    move-result-object v6

    .line 778
    check-cast v6, Laib;

    .line 779
    .line 780
    iget-object v0, v0, Lage;->n:Labug;

    .line 781
    .line 782
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 783
    .line 784
    .line 785
    move-result-object v0

    .line 786
    move-object v7, v0

    .line 787
    check-cast v7, Ljava/util/List;

    .line 788
    .line 789
    iget-object v0, v1, Lagg;->n:Labug;

    .line 790
    .line 791
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    move-result-object v0

    .line 795
    move-object v8, v0

    .line 796
    check-cast v8, Laef;

    .line 797
    .line 798
    iget-object v0, v4, Lapc;->a:Ljava/lang/Object;

    .line 799
    .line 800
    move-object v4, v0

    .line 801
    check-cast v4, Lzf;

    .line 802
    .line 803
    invoke-direct/range {v2 .. v8}, Lahy;-><init>(Lzpm;Lzf;Lzb;Laib;Ljava/util/List;Laef;)V

    .line 804
    .line 805
    .line 806
    goto/16 :goto_2

    .line 807
    .line 808
    :pswitch_10
    iget-object v1, v0, Lagd;->a:Lagg;

    .line 809
    .line 810
    iget-object v2, v1, Lagg;->w:Labug;

    .line 811
    .line 812
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 813
    .line 814
    .line 815
    move-result-object v2

    .line 816
    check-cast v2, Lmbk;

    .line 817
    .line 818
    iget-object v0, v0, Lagd;->b:Lage;

    .line 819
    .line 820
    iget-object v0, v0, Lage;->v:Lapc;

    .line 821
    .line 822
    invoke-static {v0}, Lsk;->d(Lapc;)Lzb;

    .line 823
    .line 824
    .line 825
    iget-object v0, v1, Lagg;->y:Labug;

    .line 826
    .line 827
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 828
    .line 829
    .line 830
    move-result-object v0

    .line 831
    check-cast v0, Lyo;

    .line 832
    .line 833
    const-string v1, "cameraBackends"

    .line 834
    .line 835
    invoke-static {v2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 836
    .line 837
    .line 838
    const-string v1, "cameraContext"

    .line 839
    .line 840
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 841
    .line 842
    .line 843
    iget-object v1, v2, Lmbk;->a:Ljava/lang/Object;

    .line 844
    .line 845
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 846
    .line 847
    .line 848
    return-object v1

    .line 849
    :pswitch_11
    iget-object v0, v0, Lagd;->b:Lage;

    .line 850
    .line 851
    iget-object v1, v0, Lage;->v:Lapc;

    .line 852
    .line 853
    invoke-static {v1}, Lsk;->d(Lapc;)Lzb;

    .line 854
    .line 855
    .line 856
    move-result-object v1

    .line 857
    iget-object v0, v0, Lage;->b:Labug;

    .line 858
    .line 859
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 860
    .line 861
    .line 862
    move-result-object v0

    .line 863
    check-cast v0, Laalt;

    .line 864
    .line 865
    const-string v2, "cameraBackend"

    .line 866
    .line 867
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 868
    .line 869
    .line 870
    iget-object v1, v1, Lzb;->a:Ljava/lang/String;

    .line 871
    .line 872
    invoke-virtual {v0, v1}, Laalt;->g(Ljava/lang/String;)Lzk;

    .line 873
    .line 874
    .line 875
    move-result-object v1

    .line 876
    return-object v1

    .line 877
    :pswitch_12
    iget-object v1, v0, Lagd;->b:Lage;

    .line 878
    .line 879
    new-instance v2, Lahd;

    .line 880
    .line 881
    iget-object v3, v1, Lage;->v:Lapc;

    .line 882
    .line 883
    invoke-static {v3}, Lsk;->d(Lapc;)Lzb;

    .line 884
    .line 885
    .line 886
    move-result-object v4

    .line 887
    iget-object v5, v1, Lage;->c:Labug;

    .line 888
    .line 889
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 890
    .line 891
    .line 892
    move-result-object v5

    .line 893
    check-cast v5, Lzk;

    .line 894
    .line 895
    iget-object v6, v1, Lage;->f:Labug;

    .line 896
    .line 897
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 898
    .line 899
    .line 900
    move-result-object v7

    .line 901
    check-cast v7, Lahy;

    .line 902
    .line 903
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 904
    .line 905
    .line 906
    move-result-object v6

    .line 907
    check-cast v6, Lahy;

    .line 908
    .line 909
    iget-object v8, v1, Lage;->g:Labug;

    .line 910
    .line 911
    invoke-interface {v8}, Labug;->get()Ljava/lang/Object;

    .line 912
    .line 913
    .line 914
    move-result-object v8

    .line 915
    check-cast v8, Laih;

    .line 916
    .line 917
    iget-object v9, v1, Lage;->i:Labug;

    .line 918
    .line 919
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 920
    .line 921
    .line 922
    move-result-object v9

    .line 923
    check-cast v9, Laii;

    .line 924
    .line 925
    iget-object v10, v1, Lage;->h:Labug;

    .line 926
    .line 927
    invoke-interface {v10}, Labug;->get()Ljava/lang/Object;

    .line 928
    .line 929
    .line 930
    move-result-object v10

    .line 931
    check-cast v10, Lyw;

    .line 932
    .line 933
    iget-object v11, v1, Lage;->l:Labug;

    .line 934
    .line 935
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 936
    .line 937
    .line 938
    move-result-object v11

    .line 939
    check-cast v11, Lait;

    .line 940
    .line 941
    iget-object v12, v1, Lage;->j:Labug;

    .line 942
    .line 943
    invoke-interface {v12}, Labug;->get()Ljava/lang/Object;

    .line 944
    .line 945
    .line 946
    move-result-object v12

    .line 947
    check-cast v12, Lais;

    .line 948
    .line 949
    iget-object v0, v0, Lagd;->a:Lagg;

    .line 950
    .line 951
    iget-object v0, v0, Lagg;->q:Labug;

    .line 952
    .line 953
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 954
    .line 955
    .line 956
    move-result-object v0

    .line 957
    check-cast v0, Lmbk;

    .line 958
    .line 959
    iget-object v13, v1, Lage;->q:Labug;

    .line 960
    .line 961
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 962
    .line 963
    .line 964
    move-result-object v13

    .line 965
    move-object v14, v13

    .line 966
    check-cast v14, Lya;

    .line 967
    .line 968
    iget-object v13, v1, Lage;->r:Labug;

    .line 969
    .line 970
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 971
    .line 972
    .line 973
    move-result-object v13

    .line 974
    move-object v15, v13

    .line 975
    check-cast v15, Lya;

    .line 976
    .line 977
    iget-object v13, v1, Lage;->o:Labug;

    .line 978
    .line 979
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 980
    .line 981
    .line 982
    move-result-object v13

    .line 983
    move-object/from16 v16, v13

    .line 984
    .line 985
    check-cast v16, Lya;

    .line 986
    .line 987
    iget-object v13, v1, Lage;->p:Labug;

    .line 988
    .line 989
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 990
    .line 991
    .line 992
    move-result-object v13

    .line 993
    move-object/from16 v17, v13

    .line 994
    .line 995
    check-cast v17, Ladci;

    .line 996
    .line 997
    iget-object v1, v1, Lage;->t:Labug;

    .line 998
    .line 999
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 1000
    .line 1001
    .line 1002
    move-result-object v1

    .line 1003
    move-object/from16 v18, v1

    .line 1004
    .line 1005
    check-cast v18, Lahj;

    .line 1006
    .line 1007
    iget-object v1, v3, Lapc;->a:Ljava/lang/Object;

    .line 1008
    .line 1009
    move-object v13, v1

    .line 1010
    check-cast v13, Lzf;

    .line 1011
    .line 1012
    move-object v3, v4

    .line 1013
    move-object v4, v5

    .line 1014
    move-object v5, v7

    .line 1015
    move-object v7, v8

    .line 1016
    move-object v8, v9

    .line 1017
    move-object v9, v10

    .line 1018
    move-object v10, v11

    .line 1019
    move-object v11, v12

    .line 1020
    move-object v12, v0

    .line 1021
    invoke-direct/range {v2 .. v18}, Lahd;-><init>(Lzb;Lzk;Lahy;Lahy;Laih;Laii;Lyw;Lait;Lais;Lmbk;Lzf;Lya;Lya;Lya;Ladci;Lahj;)V

    .line 1022
    .line 1023
    .line 1024
    :goto_2
    move-object v1, v2

    .line 1025
    return-object v1

    .line 1026
    nop

    .line 1027
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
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
