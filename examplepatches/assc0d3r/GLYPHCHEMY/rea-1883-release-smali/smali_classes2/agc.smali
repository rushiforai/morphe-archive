.class public final Lagc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labug;


# instance fields
.field private final a:Lagg;

.field private final b:I

.field private final c:Lwhr;


# direct methods
.method public constructor <init>(Lagg;Lwhr;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lagc;->a:Lagg;

    .line 5
    .line 6
    iput-object p2, p0, Lagc;->c:Lwhr;

    .line 7
    .line 8
    iput p3, p0, Lagc;->b:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lagc;->b:I

    .line 4
    .line 5
    const-string v2, "cameraPipeJob"

    .line 6
    .line 7
    const-string v3, "threads"

    .line 8
    .line 9
    packed-switch v1, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object v1, v0, Lagc;->a:Lagg;

    .line 13
    .line 14
    new-instance v2, Lacb;

    .line 15
    .line 16
    iget-object v3, v1, Lagg;->d:Labug;

    .line 17
    .line 18
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    check-cast v3, Lzpm;

    .line 23
    .line 24
    iget-object v0, v0, Lagc;->c:Lwhr;

    .line 25
    .line 26
    iget-object v0, v0, Lwhr;->j:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Lagb;

    .line 29
    .line 30
    iget-object v4, v0, Lagb;->b:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-static {v0}, Lsk;->a(Lagb;)Laih;

    .line 33
    .line 34
    .line 35
    move-result-object v5

    .line 36
    iget-object v0, v1, Lagg;->h:Labug;

    .line 37
    .line 38
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    move-object v6, v0

    .line 43
    check-cast v6, Lzpm;

    .line 44
    .line 45
    iget-object v0, v1, Lagg;->m:Labug;

    .line 46
    .line 47
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    move-object v7, v0

    .line 52
    check-cast v7, Ljz;

    .line 53
    .line 54
    check-cast v4, Lzb;

    .line 55
    .line 56
    invoke-direct/range {v2 .. v7}, Lacb;-><init>(Lzpm;Lzb;Laih;Lzpm;Ljz;)V

    .line 57
    .line 58
    .line 59
    return-object v2

    .line 60
    :pswitch_0
    iget-object v1, v0, Lagc;->a:Lagg;

    .line 61
    .line 62
    new-instance v2, Laci;

    .line 63
    .line 64
    iget-object v1, v1, Lagg;->d:Labug;

    .line 65
    .line 66
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Lzpm;

    .line 71
    .line 72
    iget-object v0, v0, Lagc;->c:Lwhr;

    .line 73
    .line 74
    iget-object v0, v0, Lwhr;->j:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v0, Lagb;

    .line 77
    .line 78
    iget-object v3, v0, Lagb;->b:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-static {v0}, Lsk;->a(Lagb;)Laih;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v3, Lzb;

    .line 85
    .line 86
    invoke-direct {v2, v1, v3, v0}, Laci;-><init>(Lzpm;Lzb;Laih;)V

    .line 87
    .line 88
    .line 89
    return-object v2

    .line 90
    :pswitch_1
    iget-object v1, v0, Lagc;->a:Lagg;

    .line 91
    .line 92
    new-instance v2, Lacg;

    .line 93
    .line 94
    iget-object v1, v1, Lagg;->d:Labug;

    .line 95
    .line 96
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    check-cast v1, Lzpm;

    .line 101
    .line 102
    iget-object v0, v0, Lagc;->c:Lwhr;

    .line 103
    .line 104
    iget-object v0, v0, Lwhr;->j:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v0, Lagb;

    .line 107
    .line 108
    invoke-static {v0}, Lsk;->a(Lagb;)Laih;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    iget-object v0, v0, Lagb;->b:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v0, Lzb;

    .line 115
    .line 116
    invoke-direct {v2, v1, v3, v0}, Lacg;-><init>(Lzpm;Laih;Lzb;)V

    .line 117
    .line 118
    .line 119
    return-object v2

    .line 120
    :pswitch_2
    iget-object v1, v0, Lagc;->c:Lwhr;

    .line 121
    .line 122
    iget-object v0, v0, Lagc;->a:Lagg;

    .line 123
    .line 124
    new-instance v2, Lacf;

    .line 125
    .line 126
    iget-object v1, v1, Lwhr;->j:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v1, Lagb;

    .line 129
    .line 130
    invoke-static {v1}, Lsk;->a(Lagb;)Laih;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    iget-object v0, v0, Lagg;->d:Labug;

    .line 135
    .line 136
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    check-cast v0, Lzpm;

    .line 141
    .line 142
    invoke-direct {v2, v1, v0}, Lacf;-><init>(Laih;Lzpm;)V

    .line 143
    .line 144
    .line 145
    return-object v2

    .line 146
    :pswitch_3
    iget-object v0, v0, Lagc;->c:Lwhr;

    .line 147
    .line 148
    iget-object v1, v0, Lwhr;->j:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v1, Lagb;

    .line 151
    .line 152
    iget-object v1, v1, Lagb;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v1, Lzb;

    .line 155
    .line 156
    iget v1, v1, Lzb;->h:I

    .line 157
    .line 158
    const/4 v2, 0x2

    .line 159
    invoke-static {v1, v2}, Lrfl;->T(II)Z

    .line 160
    .line 161
    .line 162
    move-result v2

    .line 163
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 164
    .line 165
    if-eqz v2, :cond_1

    .line 166
    .line 167
    const/16 v1, 0x1f

    .line 168
    .line 169
    if-lt v3, v1, :cond_0

    .line 170
    .line 171
    iget-object v0, v0, Lwhr;->g:Labug;

    .line 172
    .line 173
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    move-object v2, v0

    .line 178
    check-cast v2, Laez;

    .line 179
    .line 180
    return-object v2

    .line 181
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 182
    .line 183
    const-string v1, "Cannot use Extension sessions below Android S"

    .line 184
    .line 185
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    throw v0

    .line 189
    :cond_1
    const/16 v2, 0x1c

    .line 190
    .line 191
    if-lt v3, v2, :cond_2

    .line 192
    .line 193
    iget-object v0, v0, Lwhr;->h:Labug;

    .line 194
    .line 195
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    move-object v2, v0

    .line 200
    check-cast v2, Laez;

    .line 201
    .line 202
    return-object v2

    .line 203
    :cond_2
    const/4 v2, 0x1

    .line 204
    invoke-static {v1, v2}, Lrfl;->T(II)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-eqz v1, :cond_3

    .line 209
    .line 210
    iget-object v0, v0, Lwhr;->f:Labug;

    .line 211
    .line 212
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    move-object v2, v0

    .line 217
    check-cast v2, Laez;

    .line 218
    .line 219
    return-object v2

    .line 220
    :cond_3
    iget-object v0, v0, Lwhr;->b:Labug;

    .line 221
    .line 222
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    move-object v2, v0

    .line 227
    check-cast v2, Laez;

    .line 228
    .line 229
    return-object v2

    .line 230
    :pswitch_4
    iget-object v1, v0, Lagc;->a:Lagg;

    .line 231
    .line 232
    iget-object v4, v1, Lagg;->d:Labug;

    .line 233
    .line 234
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v4

    .line 238
    check-cast v4, Lzpm;

    .line 239
    .line 240
    iget-object v0, v0, Lagc;->c:Lwhr;

    .line 241
    .line 242
    iget-object v0, v0, Lwhr;->j:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast v0, Lagb;

    .line 245
    .line 246
    iget-object v0, v0, Lagb;->b:Ljava/lang/Object;

    .line 247
    .line 248
    iget-object v5, v1, Lagg;->b:Labug;

    .line 249
    .line 250
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v5

    .line 254
    check-cast v5, Ladds;

    .line 255
    .line 256
    invoke-static {v4, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    invoke-static {v5, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    check-cast v0, Lzb;

    .line 263
    .line 264
    iget-object v0, v0, Lzb;->a:Ljava/lang/String;

    .line 265
    .line 266
    new-instance v2, Ladb;

    .line 267
    .line 268
    iget-object v1, v1, Lagg;->e:Labug;

    .line 269
    .line 270
    invoke-direct {v2, v1, v4, v0, v5}, Ladb;-><init>(Lactd;Lzpm;Ljava/lang/String;Ladds;)V

    .line 271
    .line 272
    .line 273
    return-object v2

    .line 274
    :pswitch_5
    iget-object v0, v0, Lagc;->a:Lagg;

    .line 275
    .line 276
    iget-object v1, v0, Lagg;->d:Labug;

    .line 277
    .line 278
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v1

    .line 282
    check-cast v1, Lzpm;

    .line 283
    .line 284
    iget-object v0, v0, Lagg;->b:Labug;

    .line 285
    .line 286
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    check-cast v0, Ladds;

    .line 291
    .line 292
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    new-instance v2, Ladfb;

    .line 299
    .line 300
    invoke-direct {v2, v0}, Laddu;-><init>(Ladds;)V

    .line 301
    .line 302
    .line 303
    iget-object v0, v1, Lzpm;->f:Ljava/lang/Object;

    .line 304
    .line 305
    new-instance v1, Ladch;

    .line 306
    .line 307
    const-string v3, "CXCP-Camera2Controller"

    .line 308
    .line 309
    invoke-direct {v1, v3}, Ladch;-><init>(Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    check-cast v0, Lacvs;

    .line 313
    .line 314
    invoke-virtual {v0, v1}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    invoke-static {v2, v0}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 319
    .line 320
    .line 321
    move-result-object v0

    .line 322
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    return-object v2

    .line 327
    :pswitch_6
    iget-object v1, v0, Lagc;->c:Lwhr;

    .line 328
    .line 329
    new-instance v2, Lacv;

    .line 330
    .line 331
    iget-object v3, v1, Lwhr;->j:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast v3, Lagb;

    .line 334
    .line 335
    iget-object v4, v3, Lagb;->a:Ljava/lang/Object;

    .line 336
    .line 337
    iget-object v5, v3, Lagb;->b:Ljava/lang/Object;

    .line 338
    .line 339
    iget-object v6, v1, Lwhr;->a:Labug;

    .line 340
    .line 341
    invoke-interface {v6}, Labug;->get()Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v6

    .line 345
    check-cast v6, Ladci;

    .line 346
    .line 347
    iget-object v0, v0, Lagc;->a:Lagg;

    .line 348
    .line 349
    iget-object v7, v0, Lagg;->d:Labug;

    .line 350
    .line 351
    invoke-interface {v7}, Labug;->get()Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v7

    .line 355
    check-cast v7, Lzpm;

    .line 356
    .line 357
    iget-object v8, v0, Lagg;->m:Labug;

    .line 358
    .line 359
    invoke-interface {v8}, Labug;->get()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v8

    .line 363
    check-cast v8, Ljz;

    .line 364
    .line 365
    iget-object v9, v0, Lagg;->g:Labug;

    .line 366
    .line 367
    invoke-interface {v9}, Labug;->get()Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object v9

    .line 371
    check-cast v9, Lagq;

    .line 372
    .line 373
    iget-object v10, v0, Lagg;->n:Labug;

    .line 374
    .line 375
    invoke-interface {v10}, Labug;->get()Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v10

    .line 379
    check-cast v10, Laef;

    .line 380
    .line 381
    iget-object v11, v0, Lagg;->t:Labug;

    .line 382
    .line 383
    invoke-interface {v11}, Labug;->get()Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-result-object v11

    .line 387
    check-cast v11, Laee;

    .line 388
    .line 389
    iget-object v12, v0, Lagg;->o:Labug;

    .line 390
    .line 391
    invoke-interface {v12}, Labug;->get()Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v12

    .line 395
    check-cast v12, Laeh;

    .line 396
    .line 397
    iget-object v13, v1, Lwhr;->e:Labug;

    .line 398
    .line 399
    invoke-interface {v13}, Labug;->get()Ljava/lang/Object;

    .line 400
    .line 401
    .line 402
    move-result-object v13

    .line 403
    check-cast v13, Ladb;

    .line 404
    .line 405
    iget-object v14, v0, Lagg;->A:Labug;

    .line 406
    .line 407
    invoke-interface {v14}, Labug;->get()Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    move-result-object v14

    .line 411
    check-cast v14, Lagq;

    .line 412
    .line 413
    move-object v15, v5

    .line 414
    move-object v5, v6

    .line 415
    move-object v6, v7

    .line 416
    move-object v7, v8

    .line 417
    move-object v8, v9

    .line 418
    move-object v9, v10

    .line 419
    move-object v10, v11

    .line 420
    move-object v11, v12

    .line 421
    move-object v12, v13

    .line 422
    move-object v13, v14

    .line 423
    invoke-static {v3}, Lsk;->a(Lagb;)Laih;

    .line 424
    .line 425
    .line 426
    move-result-object v14

    .line 427
    iget-object v0, v0, Lagg;->z:Labug;

    .line 428
    .line 429
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    check-cast v0, Lzw;

    .line 434
    .line 435
    move-object/from16 p0, v0

    .line 436
    .line 437
    iget-object v0, v3, Lagb;->e:Ljava/lang/Object;

    .line 438
    .line 439
    invoke-static {v0}, Lzws;->l(Ljava/lang/Object;)V

    .line 440
    .line 441
    .line 442
    move-object/from16 v16, v0

    .line 443
    .line 444
    iget-object v0, v1, Lwhr;->d:Labug;

    .line 445
    .line 446
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    move-object/from16 v17, v0

    .line 451
    .line 452
    check-cast v17, Laez;

    .line 453
    .line 454
    iget-object v0, v1, Lwhr;->i:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast v0, Lagg;

    .line 457
    .line 458
    iget-object v1, v0, Lagg;->d:Labug;

    .line 459
    .line 460
    new-instance v18, Lmbk;

    .line 461
    .line 462
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v1

    .line 466
    move-object/from16 v19, v1

    .line 467
    .line 468
    check-cast v19, Lzpm;

    .line 469
    .line 470
    iget-object v1, v0, Lagg;->n:Labug;

    .line 471
    .line 472
    invoke-static {v3}, Lsk;->a(Lagb;)Laih;

    .line 473
    .line 474
    .line 475
    move-result-object v21

    .line 476
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    move-result-object v1

    .line 480
    move-object/from16 v22, v1

    .line 481
    .line 482
    check-cast v22, Laef;

    .line 483
    .line 484
    iget-object v0, v0, Lagg;->m:Labug;

    .line 485
    .line 486
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v0

    .line 490
    move-object/from16 v23, v0

    .line 491
    .line 492
    check-cast v23, Ljz;

    .line 493
    .line 494
    move-object/from16 v20, v15

    .line 495
    .line 496
    check-cast v20, Lzb;

    .line 497
    .line 498
    invoke-direct/range {v18 .. v23}, Lmbk;-><init>(Lzpm;Lzb;Laih;Laef;Ljz;)V

    .line 499
    .line 500
    .line 501
    iget-object v0, v3, Lagb;->d:Ljava/lang/Object;

    .line 502
    .line 503
    invoke-static {v0}, Lzws;->l(Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    iget-object v1, v3, Lagb;->f:Ljava/lang/Object;

    .line 507
    .line 508
    check-cast v1, Laalt;

    .line 509
    .line 510
    move-object/from16 v19, v0

    .line 511
    .line 512
    check-cast v19, Lahy;

    .line 513
    .line 514
    check-cast v16, Laii;

    .line 515
    .line 516
    move-object v3, v4

    .line 517
    check-cast v3, Lzf;

    .line 518
    .line 519
    move-object/from16 v15, p0

    .line 520
    .line 521
    move-object/from16 v4, v20

    .line 522
    .line 523
    move-object/from16 v20, v1

    .line 524
    .line 525
    invoke-direct/range {v2 .. v20}, Lacv;-><init>(Lzf;Lzb;Ladci;Lzpm;Ljz;Lagq;Laef;Laee;Laeh;Ladb;Lagq;Laih;Lzw;Laii;Laez;Lmbk;Lahy;Laalt;)V

    .line 526
    .line 527
    .line 528
    return-object v2

    .line 529
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
