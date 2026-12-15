.class public final synthetic Lwko;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lwko;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwko;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lwko;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x5

    .line 6
    const/4 v3, 0x4

    .line 7
    const-string v5, "$this$energyShaderConfig"

    .line 8
    .line 9
    const/16 v6, 0xf

    .line 10
    .line 11
    const/4 v7, 0x7

    .line 12
    const/16 v8, 0x14

    .line 13
    .line 14
    const/16 v11, 0x13

    .line 15
    .line 16
    const/high16 v12, 0x3f000000    # 0.5f

    .line 17
    .line 18
    const v16, 0x3ecccccd    # 0.4f

    .line 19
    .line 20
    .line 21
    const/4 v13, 0x2

    .line 22
    const/high16 v14, 0x3f800000    # 1.0f

    .line 23
    .line 24
    const-string v15, "$this$copy"

    .line 25
    .line 26
    const/4 v4, 0x1

    .line 27
    const/4 v10, 0x0

    .line 28
    const-string v9, "$this$configKeyframeSequence"

    .line 29
    .line 30
    packed-switch v1, :pswitch_data_0

    .line 31
    .line 32
    .line 33
    const/high16 v2, 0x40c00000    # 6.0f

    .line 34
    .line 35
    const/high16 v3, 0x41200000    # 10.0f

    .line 36
    .line 37
    move-object/from16 v1, p1

    .line 38
    .line 39
    check-cast v1, Lwkm;

    .line 40
    .line 41
    invoke-static {v1, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iput v12, v1, Lwkm;->j:F

    .line 45
    .line 46
    const/high16 v4, 0x417c0000    # 15.75f

    .line 47
    .line 48
    iput v4, v1, Lwkm;->h:F

    .line 49
    .line 50
    const v4, 0x3ee66666    # 0.45f

    .line 51
    .line 52
    .line 53
    iput v4, v1, Lwkm;->f:F

    .line 54
    .line 55
    const v4, 0x3b5844d0    # 0.0033f

    .line 56
    .line 57
    .line 58
    iput v4, v1, Lwkm;->g:F

    .line 59
    .line 60
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 61
    .line 62
    sget-object v4, Lwkn;->b:Lwkn;

    .line 63
    .line 64
    check-cast v0, Lwkt;

    .line 65
    .line 66
    iget-object v0, v0, Lwkt;->c:Lwkn;

    .line 67
    .line 68
    if-ne v0, v4, :cond_b

    .line 69
    .line 70
    move/from16 v5, v16

    .line 71
    .line 72
    goto/16 :goto_5

    .line 73
    .line 74
    :pswitch_0
    move-object/from16 v1, p1

    .line 75
    .line 76
    check-cast v1, Lwky;

    .line 77
    .line 78
    invoke-static {v1, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1}, Lwky;->e()Lwjy;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    new-instance v3, Lwkr;

    .line 86
    .line 87
    invoke-direct {v3, v6}, Lwkr;-><init>(I)V

    .line 88
    .line 89
    .line 90
    invoke-static {v2, v3}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    iput-object v2, v1, Lwky;->b:Lwjy;

    .line 95
    .line 96
    invoke-virtual {v1}, Lwky;->g()Lwkd;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    new-instance v3, Lwkr;

    .line 101
    .line 102
    const/16 v4, 0x10

    .line 103
    .line 104
    invoke-direct {v3, v4}, Lwkr;-><init>(I)V

    .line 105
    .line 106
    .line 107
    invoke-static {v2, v3}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    iput-object v2, v1, Lwky;->e:Lwkd;

    .line 112
    .line 113
    invoke-virtual {v1}, Lwky;->a()Lwjj;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    new-instance v3, Lwko;

    .line 118
    .line 119
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 120
    .line 121
    invoke-direct {v3, v0, v8}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 122
    .line 123
    .line 124
    invoke-static {v2, v3}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    iput-object v0, v1, Lwky;->f:Lwjj;

    .line 129
    .line 130
    invoke-virtual {v1}, Lwky;->b()Lwjl;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    new-instance v2, Lwkr;

    .line 135
    .line 136
    const/16 v3, 0x11

    .line 137
    .line 138
    invoke-direct {v2, v3}, Lwkr;-><init>(I)V

    .line 139
    .line 140
    .line 141
    invoke-static {v0, v2}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    iput-object v0, v1, Lwky;->j:Lwjl;

    .line 146
    .line 147
    sget-object v0, Lactx;->a:Lactx;

    .line 148
    .line 149
    return-object v0

    .line 150
    :pswitch_1
    move-object/from16 v1, p1

    .line 151
    .line 152
    check-cast v1, Lwkm;

    .line 153
    .line 154
    invoke-static {v1, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    iput v12, v1, Lwkm;->j:F

    .line 158
    .line 159
    iput v14, v1, Lwkm;->e:F

    .line 160
    .line 161
    iput v10, v1, Lwkm;->h:F

    .line 162
    .line 163
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 164
    .line 165
    sget-object v2, Lwkn;->b:Lwkn;

    .line 166
    .line 167
    check-cast v0, Lwkt;

    .line 168
    .line 169
    iget-object v0, v0, Lwkt;->c:Lwkn;

    .line 170
    .line 171
    if-ne v0, v2, :cond_0

    .line 172
    .line 173
    move/from16 v3, v16

    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_0
    const v3, 0x3dcccccd    # 0.1f

    .line 177
    .line 178
    .line 179
    :goto_0
    iput v3, v1, Lwkm;->c:F

    .line 180
    .line 181
    if-ne v0, v2, :cond_1

    .line 182
    .line 183
    const v13, 0x3dcccccd    # 0.1f

    .line 184
    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_1
    move/from16 v13, v16

    .line 188
    .line 189
    :goto_1
    iput v13, v1, Lwkm;->d:F

    .line 190
    .line 191
    if-ne v0, v2, :cond_2

    .line 192
    .line 193
    const/high16 v3, 0x41800000    # 16.0f

    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_2
    const/high16 v3, 0x40a00000    # 5.0f

    .line 197
    .line 198
    :goto_2
    iput v3, v1, Lwkm;->a:F

    .line 199
    .line 200
    if-ne v0, v2, :cond_3

    .line 201
    .line 202
    const/high16 v0, 0x40a00000    # 5.0f

    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_3
    const/high16 v0, 0x41800000    # 16.0f

    .line 206
    .line 207
    :goto_3
    iput v0, v1, Lwkm;->b:F

    .line 208
    .line 209
    sget-object v0, Lactx;->a:Lactx;

    .line 210
    .line 211
    return-object v0

    .line 212
    :pswitch_2
    move-object/from16 v1, p1

    .line 213
    .line 214
    check-cast v1, Lwkh;

    .line 215
    .line 216
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 220
    .line 221
    check-cast v0, Lwkt;

    .line 222
    .line 223
    invoke-virtual {v0}, Lwkt;->c()Lwjn;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    new-instance v4, Lwkr;

    .line 228
    .line 229
    invoke-direct {v4, v2}, Lwkr;-><init>(I)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v1, v3, v4}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {v0}, Lwkt;->i()Lwjn;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    new-instance v2, Lwkr;

    .line 240
    .line 241
    invoke-direct {v2, v7}, Lwkr;-><init>(I)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 245
    .line 246
    .line 247
    sget-object v0, Lactx;->a:Lactx;

    .line 248
    .line 249
    return-object v0

    .line 250
    :pswitch_3
    move-object/from16 v1, p1

    .line 251
    .line 252
    check-cast v1, Lwkm;

    .line 253
    .line 254
    invoke-static {v1, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 255
    .line 256
    .line 257
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 258
    .line 259
    sget-object v2, Lwkn;->b:Lwkn;

    .line 260
    .line 261
    check-cast v0, Lwkt;

    .line 262
    .line 263
    iget-object v0, v0, Lwkt;->c:Lwkn;

    .line 264
    .line 265
    if-ne v0, v2, :cond_4

    .line 266
    .line 267
    const v0, 0x3e99999a    # 0.3f

    .line 268
    .line 269
    .line 270
    iput v0, v1, Lwkm;->d:F

    .line 271
    .line 272
    const/high16 v0, 0x41400000    # 12.0f

    .line 273
    .line 274
    iput v0, v1, Lwkm;->a:F

    .line 275
    .line 276
    goto :goto_4

    .line 277
    :cond_4
    const v0, 0x3e99999a    # 0.3f

    .line 278
    .line 279
    .line 280
    iput v0, v1, Lwkm;->c:F

    .line 281
    .line 282
    const/high16 v0, 0x41400000    # 12.0f

    .line 283
    .line 284
    iput v0, v1, Lwkm;->b:F

    .line 285
    .line 286
    :goto_4
    sget-object v0, Lactx;->a:Lactx;

    .line 287
    .line 288
    return-object v0

    .line 289
    :pswitch_4
    move-object/from16 v1, p1

    .line 290
    .line 291
    check-cast v1, Lwkh;

    .line 292
    .line 293
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    iput-boolean v4, v1, Lwkg;->a:Z

    .line 297
    .line 298
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast v0, Lwkt;

    .line 301
    .line 302
    invoke-virtual {v0}, Lwkt;->h()Lwjn;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    new-instance v2, Lwkr;

    .line 307
    .line 308
    invoke-direct {v2, v13}, Lwkr;-><init>(I)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 312
    .line 313
    .line 314
    sget-object v0, Lactx;->a:Lactx;

    .line 315
    .line 316
    return-object v0

    .line 317
    :pswitch_5
    move-object/from16 v1, p1

    .line 318
    .line 319
    check-cast v1, Lwkh;

    .line 320
    .line 321
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 325
    .line 326
    check-cast v0, Lwkt;

    .line 327
    .line 328
    invoke-virtual {v0}, Lwkt;->b()Lwjn;

    .line 329
    .line 330
    .line 331
    move-result-object v2

    .line 332
    new-instance v3, Lwkp;

    .line 333
    .line 334
    const/16 v4, 0x12

    .line 335
    .line 336
    invoke-direct {v3, v4}, Lwkp;-><init>(I)V

    .line 337
    .line 338
    .line 339
    invoke-virtual {v1, v2, v3}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v0}, Lwkt;->g()Lwjn;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    new-instance v2, Lwkp;

    .line 347
    .line 348
    invoke-direct {v2, v11}, Lwkp;-><init>(I)V

    .line 349
    .line 350
    .line 351
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 352
    .line 353
    .line 354
    sget-object v0, Lactx;->a:Lactx;

    .line 355
    .line 356
    return-object v0

    .line 357
    :pswitch_6
    move-object/from16 v1, p1

    .line 358
    .line 359
    check-cast v1, Lwkh;

    .line 360
    .line 361
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 365
    .line 366
    check-cast v0, Lwkt;

    .line 367
    .line 368
    invoke-virtual {v0}, Lwkt;->d()Lwjn;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    new-instance v2, Lwkr;

    .line 373
    .line 374
    invoke-direct {v2, v3}, Lwkr;-><init>(I)V

    .line 375
    .line 376
    .line 377
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 378
    .line 379
    .line 380
    sget-object v0, Lactx;->a:Lactx;

    .line 381
    .line 382
    return-object v0

    .line 383
    :pswitch_7
    move-object/from16 v1, p1

    .line 384
    .line 385
    check-cast v1, Lwky;

    .line 386
    .line 387
    invoke-static {v1, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v1}, Lwky;->e()Lwjy;

    .line 391
    .line 392
    .line 393
    move-result-object v2

    .line 394
    new-instance v3, Lwkp;

    .line 395
    .line 396
    const/16 v4, 0x11

    .line 397
    .line 398
    invoke-direct {v3, v4}, Lwkp;-><init>(I)V

    .line 399
    .line 400
    .line 401
    invoke-static {v2, v3}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 402
    .line 403
    .line 404
    move-result-object v2

    .line 405
    iput-object v2, v1, Lwky;->b:Lwjy;

    .line 406
    .line 407
    invoke-virtual {v1}, Lwky;->g()Lwkd;

    .line 408
    .line 409
    .line 410
    move-result-object v2

    .line 411
    new-instance v3, Lwkr;

    .line 412
    .line 413
    const/4 v4, 0x6

    .line 414
    invoke-direct {v3, v4}, Lwkr;-><init>(I)V

    .line 415
    .line 416
    .line 417
    invoke-static {v2, v3}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 418
    .line 419
    .line 420
    move-result-object v2

    .line 421
    iput-object v2, v1, Lwky;->e:Lwkd;

    .line 422
    .line 423
    invoke-virtual {v1}, Lwky;->a()Lwjj;

    .line 424
    .line 425
    .line 426
    move-result-object v2

    .line 427
    new-instance v3, Lwko;

    .line 428
    .line 429
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 430
    .line 431
    const/16 v4, 0x10

    .line 432
    .line 433
    invoke-direct {v3, v0, v4}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 434
    .line 435
    .line 436
    invoke-static {v2, v3}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    iput-object v0, v1, Lwky;->f:Lwjj;

    .line 441
    .line 442
    iget-object v0, v1, Lwky;->c:Lwjz;

    .line 443
    .line 444
    if-nez v0, :cond_5

    .line 445
    .line 446
    new-instance v0, Lwjz;

    .line 447
    .line 448
    const/4 v2, 0x0

    .line 449
    invoke-direct {v0, v2}, Lwjz;-><init>([B)V

    .line 450
    .line 451
    .line 452
    :cond_5
    new-instance v2, Lwkr;

    .line 453
    .line 454
    const/16 v3, 0x12

    .line 455
    .line 456
    invoke-direct {v2, v3}, Lwkr;-><init>(I)V

    .line 457
    .line 458
    .line 459
    invoke-static {v0, v2}, Lswn;->A(Lwjz;Lacxs;)Lwjz;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    iput-object v0, v1, Lwky;->c:Lwjz;

    .line 464
    .line 465
    sget-object v0, Lactx;->a:Lactx;

    .line 466
    .line 467
    return-object v0

    .line 468
    :pswitch_8
    move-object/from16 v1, p1

    .line 469
    .line 470
    check-cast v1, Lwky;

    .line 471
    .line 472
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 473
    .line 474
    .line 475
    new-instance v2, Lwkr;

    .line 476
    .line 477
    invoke-direct {v2, v11}, Lwkr;-><init>(I)V

    .line 478
    .line 479
    .line 480
    invoke-static {v2}, Lswn;->w(Lacxs;)Lwjw;

    .line 481
    .line 482
    .line 483
    move-result-object v2

    .line 484
    invoke-virtual {v1, v2}, Lwky;->i(Lwjw;)V

    .line 485
    .line 486
    .line 487
    new-instance v2, Lwks;

    .line 488
    .line 489
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 490
    .line 491
    invoke-direct {v2, v0, v4}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 492
    .line 493
    .line 494
    invoke-static {v2}, Lswn;->z(Lacxs;)Lwjy;

    .line 495
    .line 496
    .line 497
    move-result-object v2

    .line 498
    iput-object v2, v1, Lwky;->b:Lwjy;

    .line 499
    .line 500
    new-instance v2, Lwks;

    .line 501
    .line 502
    const/4 v3, 0x0

    .line 503
    invoke-direct {v2, v0, v3}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 504
    .line 505
    .line 506
    invoke-static {v2}, Lswn;->B(Lacxs;)Lwjz;

    .line 507
    .line 508
    .line 509
    move-result-object v2

    .line 510
    iput-object v2, v1, Lwky;->c:Lwjz;

    .line 511
    .line 512
    new-instance v2, Lwks;

    .line 513
    .line 514
    invoke-direct {v2, v0, v13}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 515
    .line 516
    .line 517
    invoke-static {v2}, Lswn;->p(Lacxs;)Lwjj;

    .line 518
    .line 519
    .line 520
    move-result-object v2

    .line 521
    iput-object v2, v1, Lwky;->f:Lwjj;

    .line 522
    .line 523
    new-instance v2, Lwks;

    .line 524
    .line 525
    const/4 v3, 0x3

    .line 526
    invoke-direct {v2, v0, v3}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 527
    .line 528
    .line 529
    invoke-static {v2}, Lswn;->s(Lacxs;)Lwjl;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    iput-object v0, v1, Lwky;->j:Lwjl;

    .line 534
    .line 535
    sget-object v0, Lactx;->a:Lactx;

    .line 536
    .line 537
    return-object v0

    .line 538
    :pswitch_9
    move-object/from16 v1, p1

    .line 539
    .line 540
    check-cast v1, Lwky;

    .line 541
    .line 542
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 543
    .line 544
    .line 545
    new-instance v5, Lwkp;

    .line 546
    .line 547
    invoke-direct {v5, v4}, Lwkp;-><init>(I)V

    .line 548
    .line 549
    .line 550
    invoke-static {v5}, Lswn;->w(Lacxs;)Lwjw;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    invoke-virtual {v1, v4}, Lwky;->i(Lwjw;)V

    .line 555
    .line 556
    .line 557
    new-instance v4, Lwko;

    .line 558
    .line 559
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 560
    .line 561
    const/4 v5, 0x0

    .line 562
    invoke-direct {v4, v0, v5}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 563
    .line 564
    .line 565
    invoke-static {v4}, Lswn;->z(Lacxs;)Lwjy;

    .line 566
    .line 567
    .line 568
    move-result-object v4

    .line 569
    iput-object v4, v1, Lwky;->b:Lwjy;

    .line 570
    .line 571
    new-instance v4, Lwko;

    .line 572
    .line 573
    invoke-direct {v4, v0, v13}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 574
    .line 575
    .line 576
    invoke-static {v4}, Lswn;->p(Lacxs;)Lwjj;

    .line 577
    .line 578
    .line 579
    move-result-object v4

    .line 580
    iput-object v4, v1, Lwky;->f:Lwjj;

    .line 581
    .line 582
    new-instance v4, Lwkp;

    .line 583
    .line 584
    invoke-direct {v4, v5}, Lwkp;-><init>(I)V

    .line 585
    .line 586
    .line 587
    new-instance v5, Lwli;

    .line 588
    .line 589
    const/4 v6, 0x0

    .line 590
    invoke-direct {v5, v6}, Lwli;-><init>([B)V

    .line 591
    .line 592
    .line 593
    invoke-interface {v4, v5}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 594
    .line 595
    .line 596
    invoke-virtual {v5}, Lwli;->a()Lwkd;

    .line 597
    .line 598
    .line 599
    move-result-object v4

    .line 600
    iput-object v4, v1, Lwky;->e:Lwkd;

    .line 601
    .line 602
    new-instance v4, Lwko;

    .line 603
    .line 604
    const/4 v5, 0x3

    .line 605
    invoke-direct {v4, v0, v5}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 606
    .line 607
    .line 608
    new-instance v5, Lwlh;

    .line 609
    .line 610
    invoke-direct {v5, v6}, Lwlh;-><init>([B)V

    .line 611
    .line 612
    .line 613
    invoke-interface {v4, v5}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 614
    .line 615
    .line 616
    invoke-virtual {v5}, Lwlh;->a()Lwkb;

    .line 617
    .line 618
    .line 619
    move-result-object v4

    .line 620
    iput-object v4, v1, Lwky;->h:Lwkb;

    .line 621
    .line 622
    new-instance v4, Lwko;

    .line 623
    .line 624
    invoke-direct {v4, v0, v3}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 625
    .line 626
    .line 627
    invoke-static {v4}, Lswn;->s(Lacxs;)Lwjl;

    .line 628
    .line 629
    .line 630
    move-result-object v3

    .line 631
    iput-object v3, v1, Lwky;->j:Lwjl;

    .line 632
    .line 633
    new-instance v3, Lwko;

    .line 634
    .line 635
    invoke-direct {v3, v0, v2}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 636
    .line 637
    .line 638
    invoke-static {v3}, Lswn;->B(Lacxs;)Lwjz;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    iput-object v0, v1, Lwky;->c:Lwjz;

    .line 643
    .line 644
    sget-object v0, Lactx;->a:Lactx;

    .line 645
    .line 646
    return-object v0

    .line 647
    :pswitch_a
    move-object/from16 v1, p1

    .line 648
    .line 649
    check-cast v1, Lwkh;

    .line 650
    .line 651
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 652
    .line 653
    .line 654
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 655
    .line 656
    check-cast v0, Lwkq;

    .line 657
    .line 658
    invoke-virtual {v0}, Lwkq;->d()Lwjn;

    .line 659
    .line 660
    .line 661
    move-result-object v0

    .line 662
    new-instance v2, Lsnq;

    .line 663
    .line 664
    invoke-direct {v2, v11}, Lsnq;-><init>(I)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 668
    .line 669
    .line 670
    sget-object v0, Lactx;->a:Lactx;

    .line 671
    .line 672
    return-object v0

    .line 673
    :pswitch_b
    move-object/from16 v1, p1

    .line 674
    .line 675
    check-cast v1, Lwkh;

    .line 676
    .line 677
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 678
    .line 679
    .line 680
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 681
    .line 682
    check-cast v0, Lwkq;

    .line 683
    .line 684
    invoke-virtual {v0}, Lwkq;->c()Lwjn;

    .line 685
    .line 686
    .line 687
    move-result-object v0

    .line 688
    new-instance v2, Lsnq;

    .line 689
    .line 690
    invoke-direct {v2, v6}, Lsnq;-><init>(I)V

    .line 691
    .line 692
    .line 693
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 694
    .line 695
    .line 696
    sget-object v0, Lactx;->a:Lactx;

    .line 697
    .line 698
    return-object v0

    .line 699
    :pswitch_c
    move-object/from16 v1, p1

    .line 700
    .line 701
    check-cast v1, Lwkh;

    .line 702
    .line 703
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 704
    .line 705
    .line 706
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 707
    .line 708
    check-cast v0, Lwkq;

    .line 709
    .line 710
    invoke-virtual {v0}, Lwkq;->d()Lwjn;

    .line 711
    .line 712
    .line 713
    move-result-object v2

    .line 714
    new-instance v3, Lwkp;

    .line 715
    .line 716
    invoke-direct {v3, v7}, Lwkp;-><init>(I)V

    .line 717
    .line 718
    .line 719
    invoke-virtual {v1, v2, v3}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 720
    .line 721
    .line 722
    invoke-virtual {v0}, Lwkq;->a()Lwjn;

    .line 723
    .line 724
    .line 725
    move-result-object v0

    .line 726
    new-instance v2, Lwkp;

    .line 727
    .line 728
    const/16 v3, 0xa

    .line 729
    .line 730
    invoke-direct {v2, v3}, Lwkp;-><init>(I)V

    .line 731
    .line 732
    .line 733
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 734
    .line 735
    .line 736
    sget-object v0, Lactx;->a:Lactx;

    .line 737
    .line 738
    return-object v0

    .line 739
    :pswitch_d
    move-object/from16 v1, p1

    .line 740
    .line 741
    check-cast v1, Lwkh;

    .line 742
    .line 743
    invoke-static {v1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 744
    .line 745
    .line 746
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 747
    .line 748
    check-cast v0, Lwku;

    .line 749
    .line 750
    invoke-virtual {v0}, Lwku;->e()Lwjn;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    new-instance v2, Lwkr;

    .line 755
    .line 756
    invoke-direct {v2, v8}, Lwkr;-><init>(I)V

    .line 757
    .line 758
    .line 759
    invoke-static {v0, v2}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 760
    .line 761
    .line 762
    move-result-object v0

    .line 763
    new-instance v2, Lwkp;

    .line 764
    .line 765
    invoke-direct {v2, v13}, Lwkp;-><init>(I)V

    .line 766
    .line 767
    .line 768
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 769
    .line 770
    .line 771
    sget-object v0, Lactx;->a:Lactx;

    .line 772
    .line 773
    return-object v0

    .line 774
    :pswitch_e
    move-object/from16 v1, p1

    .line 775
    .line 776
    check-cast v1, Lwlg;

    .line 777
    .line 778
    const-string v2, "$this$radialGradientConfig"

    .line 779
    .line 780
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 781
    .line 782
    .line 783
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 784
    .line 785
    check-cast v0, Lwku;

    .line 786
    .line 787
    iget-object v0, v0, Lwku;->e:Lwmj;

    .line 788
    .line 789
    if-eqz v0, :cond_6

    .line 790
    .line 791
    iget v2, v0, Lwmj;->a:I

    .line 792
    .line 793
    iput v2, v1, Lwlg;->c:I

    .line 794
    .line 795
    iget v0, v0, Lwmj;->b:I

    .line 796
    .line 797
    iput v0, v1, Lwlg;->d:I

    .line 798
    .line 799
    :cond_6
    iput v4, v1, Lwlg;->b:I

    .line 800
    .line 801
    sget-object v0, Lactx;->a:Lactx;

    .line 802
    .line 803
    return-object v0

    .line 804
    :pswitch_f
    move-object/from16 v1, p1

    .line 805
    .line 806
    check-cast v1, Lwkv;

    .line 807
    .line 808
    const-string v2, "$this$dotsConfig"

    .line 809
    .line 810
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 811
    .line 812
    .line 813
    const v2, 0x41d4cccd    # 26.6f

    .line 814
    .line 815
    .line 816
    iput v2, v1, Lwkv;->d:F

    .line 817
    .line 818
    iput v2, v1, Lwkv;->e:F

    .line 819
    .line 820
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 821
    .line 822
    check-cast v0, Lwku;

    .line 823
    .line 824
    iget-object v0, v0, Lwku;->e:Lwmj;

    .line 825
    .line 826
    if-eqz v0, :cond_7

    .line 827
    .line 828
    iget v0, v0, Lwmj;->c:I

    .line 829
    .line 830
    iput v0, v1, Lwkv;->b:I

    .line 831
    .line 832
    :cond_7
    sget-object v0, Lactx;->a:Lactx;

    .line 833
    .line 834
    return-object v0

    .line 835
    :pswitch_10
    move-object/from16 v1, p1

    .line 836
    .line 837
    check-cast v1, Lwlh;

    .line 838
    .line 839
    const-string v2, "$this$rippleLightConfig"

    .line 840
    .line 841
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 842
    .line 843
    .line 844
    iput v10, v1, Lwlh;->a:F

    .line 845
    .line 846
    const v2, 0x3c8f5c29    # 0.0175f

    .line 847
    .line 848
    .line 849
    iput v2, v1, Lwlh;->c:F

    .line 850
    .line 851
    iput v14, v1, Lwlh;->b:F

    .line 852
    .line 853
    const/high16 v2, 0x42480000    # 50.0f

    .line 854
    .line 855
    iput v2, v1, Lwlh;->d:F

    .line 856
    .line 857
    iput v14, v1, Lwlh;->e:F

    .line 858
    .line 859
    const/high16 v2, 0x40b00000    # 5.5f

    .line 860
    .line 861
    iput v2, v1, Lwlh;->f:F

    .line 862
    .line 863
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 864
    .line 865
    check-cast v0, Lwku;

    .line 866
    .line 867
    iget-object v0, v0, Lwku;->e:Lwmj;

    .line 868
    .line 869
    if-eqz v0, :cond_8

    .line 870
    .line 871
    iget v0, v0, Lwmj;->a:I

    .line 872
    .line 873
    iput v0, v1, Lwlh;->g:I

    .line 874
    .line 875
    :cond_8
    sget-object v0, Lactx;->a:Lactx;

    .line 876
    .line 877
    goto :goto_8

    .line 878
    :pswitch_11
    move-object/from16 v1, p1

    .line 879
    .line 880
    check-cast v1, Lwkm;

    .line 881
    .line 882
    const-string v2, "$this$borderLightConfig"

    .line 883
    .line 884
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 885
    .line 886
    .line 887
    const/high16 v2, 0x40c00000    # 6.0f

    .line 888
    .line 889
    iput v2, v1, Lwkm;->a:F

    .line 890
    .line 891
    const/high16 v3, 0x41200000    # 10.0f

    .line 892
    .line 893
    iput v3, v1, Lwkm;->b:F

    .line 894
    .line 895
    const v2, 0x3dcccccd    # 0.1f

    .line 896
    .line 897
    .line 898
    iput v2, v1, Lwkm;->c:F

    .line 899
    .line 900
    iput v12, v1, Lwkm;->d:F

    .line 901
    .line 902
    const/high16 v2, 0x3fc00000    # 1.5f

    .line 903
    .line 904
    iput v2, v1, Lwkm;->e:F

    .line 905
    .line 906
    iput v10, v1, Lwkm;->j:F

    .line 907
    .line 908
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 909
    .line 910
    check-cast v0, Lwku;

    .line 911
    .line 912
    iget-object v0, v0, Lwku;->e:Lwmj;

    .line 913
    .line 914
    if-eqz v0, :cond_9

    .line 915
    .line 916
    iget v0, v0, Lwmj;->b:I

    .line 917
    .line 918
    iput v0, v1, Lwkm;->i:I

    .line 919
    .line 920
    :cond_9
    sget-object v0, Lactx;->a:Lactx;

    .line 921
    .line 922
    goto :goto_8

    .line 923
    :pswitch_12
    move-object/from16 v1, p1

    .line 924
    .line 925
    check-cast v1, Ljava/lang/Boolean;

    .line 926
    .line 927
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 928
    .line 929
    .line 930
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 931
    .line 932
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 933
    .line 934
    iput-boolean v4, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 935
    .line 936
    sget-object v0, Lactx;->a:Lactx;

    .line 937
    .line 938
    goto :goto_8

    .line 939
    :pswitch_13
    move-object/from16 v1, p1

    .line 940
    .line 941
    check-cast v1, Lwlf;

    .line 942
    .line 943
    const-string v2, "$this$panelConfig"

    .line 944
    .line 945
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 946
    .line 947
    .line 948
    iput v10, v1, Lwlf;->a:F

    .line 949
    .line 950
    iput v10, v1, Lwlf;->b:F

    .line 951
    .line 952
    iput v14, v1, Lwlf;->d:F

    .line 953
    .line 954
    iget-object v0, v0, Lwko;->a:Ljava/lang/Object;

    .line 955
    .line 956
    check-cast v0, Lwku;

    .line 957
    .line 958
    iget-object v0, v0, Lwku;->d:Ljava/lang/Integer;

    .line 959
    .line 960
    if-eqz v0, :cond_a

    .line 961
    .line 962
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 963
    .line 964
    .line 965
    move-result v0

    .line 966
    iput v0, v1, Lwlf;->c:I

    .line 967
    .line 968
    :cond_a
    sget-object v0, Lactx;->a:Lactx;

    .line 969
    .line 970
    goto :goto_8

    .line 971
    :cond_b
    move v5, v10

    .line 972
    :goto_5
    iput v5, v1, Lwkm;->c:F

    .line 973
    .line 974
    if-eq v0, v4, :cond_c

    .line 975
    .line 976
    move/from16 v10, v16

    .line 977
    .line 978
    :cond_c
    iput v10, v1, Lwkm;->d:F

    .line 979
    .line 980
    if-ne v0, v4, :cond_d

    .line 981
    .line 982
    move v5, v3

    .line 983
    goto :goto_6

    .line 984
    :cond_d
    move v5, v2

    .line 985
    :goto_6
    iput v5, v1, Lwkm;->a:F

    .line 986
    .line 987
    if-ne v0, v4, :cond_e

    .line 988
    .line 989
    move v14, v2

    .line 990
    goto :goto_7

    .line 991
    :cond_e
    move v14, v3

    .line 992
    :goto_7
    iput v14, v1, Lwkm;->b:F

    .line 993
    .line 994
    sget-object v0, Lactx;->a:Lactx;

    .line 995
    .line 996
    :goto_8
    return-object v0

    .line 997
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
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
