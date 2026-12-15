.class public final synthetic Lhqt;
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
    iput p2, p0, Lhqt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhqt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 38

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lhqt;->$cid:I

    .line 4
    .line 5
    const-string v3, "size"

    .line 6
    .line 7
    const-string v4, "height"

    .line 8
    .line 9
    const-string v5, "width"

    .line 10
    .line 11
    const-string v6, "url"

    .line 12
    .line 13
    const-string v7, "value"

    .line 14
    .line 15
    const/4 v9, 0x2

    .line 16
    const-string v10, "getValue(...)"

    .line 17
    .line 18
    const-string v11, "it"

    .line 19
    .line 20
    const-string v12, "$this$configKeyframeSequence"

    .line 21
    .line 22
    const-string v13, "$this$copy"

    .line 23
    .line 24
    const/4 v15, 0x0

    .line 25
    const/16 v16, 0x8

    .line 26
    .line 27
    const/4 v8, 0x1

    .line 28
    packed-switch v1, :pswitch_data_0

    .line 29
    .line 30
    .line 31
    move v5, v15

    .line 32
    move-object/from16 v1, p1

    .line 33
    .line 34
    check-cast v1, Landroid/view/MotionEvent;

    .line 35
    .line 36
    const-string v2, "motionEvent"

    .line 37
    .line 38
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 46
    .line 47
    const/4 v3, 0x1

    .line 48
    if-eq v2, v3, :cond_1a

    .line 49
    .line 50
    if-eq v2, v9, :cond_16

    .line 51
    .line 52
    const/4 v1, 0x3

    .line 53
    if-eq v2, v1, :cond_1a

    .line 54
    .line 55
    return-object v0

    .line 56
    :pswitch_0
    move-object/from16 v1, p1

    .line 57
    .line 58
    check-cast v1, Lj$/time/Duration;

    .line 59
    .line 60
    sget-object v2, Loot;->a:Lj$/time/Duration;

    .line 61
    .line 62
    invoke-static {v1, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    sget-object v2, Loou;->Q:Lomh;

    .line 66
    .line 67
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    invoke-static {v2, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    check-cast v2, Ljava/lang/Number;

    .line 75
    .line 76
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 77
    .line 78
    .line 79
    move-result-wide v2

    .line 80
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v0, Lj$/time/Duration;

    .line 83
    .line 84
    invoke-virtual {v0, v2, v3}, Lj$/time/Duration;->minusMillis(J)Lj$/time/Duration;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-virtual {v1, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    ushr-int/lit8 v0, v0, 0x1f

    .line 93
    .line 94
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    return-object v0

    .line 99
    :pswitch_1
    move-object/from16 v1, p1

    .line 100
    .line 101
    check-cast v1, Lonp;

    .line 102
    .line 103
    const-string v2, "priority"

    .line 104
    .line 105
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-interface {v0, v1, v15}, Lomh;->f(Lonp;Z)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    return-object v0

    .line 115
    :pswitch_2
    move-object/from16 v1, p1

    .line 116
    .line 117
    check-cast v1, Ljava/lang/Throwable;

    .line 118
    .line 119
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v0, Landroid/os/CancellationSignal;

    .line 122
    .line 123
    invoke-virtual {v0}, Landroid/os/CancellationSignal;->cancel()V

    .line 124
    .line 125
    .line 126
    sget-object v0, Lactx;->a:Lactx;

    .line 127
    .line 128
    return-object v0

    .line 129
    :pswitch_3
    move-object/from16 v1, p1

    .line 130
    .line 131
    check-cast v1, Lclq;

    .line 132
    .line 133
    const-string v7, "SELECT * FROM emoji_kitchen_images WHERE emoji_1 = ? OR emoji_2 = ?"

    .line 134
    .line 135
    invoke-virtual {v1, v7}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 140
    .line 141
    if-nez v0, :cond_0

    .line 142
    .line 143
    :try_start_0
    invoke-interface {v1, v8}, Lckx;->i(I)V

    .line 144
    .line 145
    .line 146
    invoke-interface {v1, v9}, Lckx;->i(I)V

    .line 147
    .line 148
    .line 149
    goto :goto_0

    .line 150
    :cond_0
    move-object v7, v0

    .line 151
    check-cast v7, Ljava/lang/String;

    .line 152
    .line 153
    invoke-interface {v1, v8, v7}, Lckx;->j(ILjava/lang/String;)V

    .line 154
    .line 155
    .line 156
    check-cast v0, Ljava/lang/String;

    .line 157
    .line 158
    invoke-interface {v1, v9, v0}, Lckx;->j(ILjava/lang/String;)V

    .line 159
    .line 160
    .line 161
    :goto_0
    const-string v0, "emoji_1"

    .line 162
    .line 163
    invoke-static {v1, v0}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 164
    .line 165
    .line 166
    move-result v0

    .line 167
    const-string v7, "emoji_2"

    .line 168
    .line 169
    invoke-static {v1, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 170
    .line 171
    .line 172
    move-result v7

    .line 173
    invoke-static {v1, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    invoke-static {v1, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 178
    .line 179
    .line 180
    move-result v5

    .line 181
    invoke-static {v1, v4}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 182
    .line 183
    .line 184
    move-result v4

    .line 185
    invoke-static {v1, v3}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 186
    .line 187
    .line 188
    move-result v3

    .line 189
    const-string v9, "is_home_feed"

    .line 190
    .line 191
    invoke-static {v1, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 192
    .line 193
    .line 194
    move-result v9

    .line 195
    const-string v10, "is_primary_for_emoji_1"

    .line 196
    .line 197
    invoke-static {v1, v10}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 198
    .line 199
    .line 200
    move-result v10

    .line 201
    const-string v11, "is_primary_for_emoji_2"

    .line 202
    .line 203
    invoke-static {v1, v11}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 204
    .line 205
    .line 206
    move-result v11

    .line 207
    const-string v12, "is_curated"

    .line 208
    .line 209
    invoke-static {v1, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 210
    .line 211
    .line 212
    move-result v12

    .line 213
    const-string v13, "popularity"

    .line 214
    .line 215
    invoke-static {v1, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 216
    .line 217
    .line 218
    move-result v13

    .line 219
    const-string v15, "emotion_count"

    .line 220
    .line 221
    invoke-static {v1, v15}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 222
    .line 223
    .line 224
    move-result v15

    .line 225
    const-string v14, "animal_count"

    .line 226
    .line 227
    invoke-static {v1, v14}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 228
    .line 229
    .line 230
    move-result v14

    .line 231
    const-string v8, "object_count"

    .line 232
    .line 233
    invoke-static {v1, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 234
    .line 235
    .line 236
    move-result v8

    .line 237
    const-string v2, "visual_appeal"

    .line 238
    .line 239
    invoke-static {v1, v2}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 240
    .line 241
    .line 242
    move-result v2

    .line 243
    move/from16 p0, v2

    .line 244
    .line 245
    const-string v2, "inappropriate_score"

    .line 246
    .line 247
    invoke-static {v1, v2}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 248
    .line 249
    .line 250
    move-result v2

    .line 251
    move/from16 p1, v2

    .line 252
    .line 253
    new-instance v2, Lwys;

    .line 254
    .line 255
    move/from16 v16, v8

    .line 256
    .line 257
    const/4 v8, 0x4

    .line 258
    invoke-direct {v2, v8}, Lwym;-><init>(I)V

    .line 259
    .line 260
    .line 261
    :goto_1
    invoke-interface {v1}, Lckx;->m()Z

    .line 262
    .line 263
    .line 264
    move-result v8

    .line 265
    if-eqz v8, :cond_8

    .line 266
    .line 267
    invoke-interface {v1, v0}, Lckx;->l(I)Z

    .line 268
    .line 269
    .line 270
    move-result v8

    .line 271
    if-eqz v8, :cond_1

    .line 272
    .line 273
    const/16 v20, 0x0

    .line 274
    .line 275
    goto :goto_2

    .line 276
    :cond_1
    invoke-interface {v1, v0}, Lckx;->e(I)Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v8

    .line 280
    move-object/from16 v20, v8

    .line 281
    .line 282
    :goto_2
    invoke-interface {v1, v7}, Lckx;->l(I)Z

    .line 283
    .line 284
    .line 285
    move-result v8

    .line 286
    if-eqz v8, :cond_2

    .line 287
    .line 288
    const/16 v21, 0x0

    .line 289
    .line 290
    goto :goto_3

    .line 291
    :cond_2
    invoke-interface {v1, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v8

    .line 295
    move-object/from16 v21, v8

    .line 296
    .line 297
    :goto_3
    invoke-interface {v1, v6}, Lckx;->l(I)Z

    .line 298
    .line 299
    .line 300
    move-result v8

    .line 301
    if-eqz v8, :cond_3

    .line 302
    .line 303
    const/16 v22, 0x0

    .line 304
    .line 305
    goto :goto_4

    .line 306
    :cond_3
    invoke-interface {v1, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object v8

    .line 310
    move-object/from16 v22, v8

    .line 311
    .line 312
    :goto_4
    move/from16 v36, v6

    .line 313
    .line 314
    move v8, v7

    .line 315
    invoke-interface {v1, v5}, Lckx;->c(I)J

    .line 316
    .line 317
    .line 318
    move-result-wide v6

    .line 319
    long-to-int v6, v6

    .line 320
    move v7, v5

    .line 321
    move/from16 v23, v6

    .line 322
    .line 323
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 324
    .line 325
    .line 326
    move-result-wide v5

    .line 327
    long-to-int v5, v5

    .line 328
    move v6, v4

    .line 329
    move/from16 v24, v5

    .line 330
    .line 331
    invoke-interface {v1, v3}, Lckx;->c(I)J

    .line 332
    .line 333
    .line 334
    move-result-wide v4

    .line 335
    long-to-int v4, v4

    .line 336
    move v5, v3

    .line 337
    move/from16 v25, v4

    .line 338
    .line 339
    invoke-interface {v1, v9}, Lckx;->c(I)J

    .line 340
    .line 341
    .line 342
    move-result-wide v3

    .line 343
    long-to-int v3, v3

    .line 344
    if-eqz v3, :cond_4

    .line 345
    .line 346
    const/16 v26, 0x1

    .line 347
    .line 348
    goto :goto_5

    .line 349
    :cond_4
    const/16 v26, 0x0

    .line 350
    .line 351
    :goto_5
    invoke-interface {v1, v10}, Lckx;->c(I)J

    .line 352
    .line 353
    .line 354
    move-result-wide v3

    .line 355
    long-to-int v3, v3

    .line 356
    if-eqz v3, :cond_5

    .line 357
    .line 358
    const/16 v27, 0x1

    .line 359
    .line 360
    goto :goto_6

    .line 361
    :cond_5
    const/16 v27, 0x0

    .line 362
    .line 363
    :goto_6
    invoke-interface {v1, v11}, Lckx;->c(I)J

    .line 364
    .line 365
    .line 366
    move-result-wide v3

    .line 367
    long-to-int v3, v3

    .line 368
    if-eqz v3, :cond_6

    .line 369
    .line 370
    const/16 v28, 0x1

    .line 371
    .line 372
    goto :goto_7

    .line 373
    :cond_6
    const/16 v28, 0x0

    .line 374
    .line 375
    :goto_7
    invoke-interface {v1, v12}, Lckx;->c(I)J

    .line 376
    .line 377
    .line 378
    move-result-wide v3

    .line 379
    long-to-int v3, v3

    .line 380
    if-eqz v3, :cond_7

    .line 381
    .line 382
    const/16 v29, 0x1

    .line 383
    .line 384
    goto :goto_8

    .line 385
    :cond_7
    const/16 v29, 0x0

    .line 386
    .line 387
    :goto_8
    invoke-interface {v1, v13}, Lckx;->a(I)D

    .line 388
    .line 389
    .line 390
    move-result-wide v3

    .line 391
    double-to-float v3, v3

    .line 392
    move/from16 v30, v3

    .line 393
    .line 394
    invoke-interface {v1, v15}, Lckx;->c(I)J

    .line 395
    .line 396
    .line 397
    move-result-wide v3

    .line 398
    long-to-int v3, v3

    .line 399
    move/from16 v31, v3

    .line 400
    .line 401
    invoke-interface {v1, v14}, Lckx;->c(I)J

    .line 402
    .line 403
    .line 404
    move-result-wide v3

    .line 405
    long-to-int v3, v3

    .line 406
    move/from16 v37, v5

    .line 407
    .line 408
    move/from16 v4, v16

    .line 409
    .line 410
    move/from16 v16, v6

    .line 411
    .line 412
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 413
    .line 414
    .line 415
    move-result-wide v5

    .line 416
    long-to-int v5, v5

    .line 417
    move/from16 v6, p0

    .line 418
    .line 419
    move/from16 v32, v3

    .line 420
    .line 421
    move/from16 p0, v4

    .line 422
    .line 423
    invoke-interface {v1, v6}, Lckx;->a(I)D

    .line 424
    .line 425
    .line 426
    move-result-wide v3

    .line 427
    double-to-float v3, v3

    .line 428
    move/from16 v4, p1

    .line 429
    .line 430
    move/from16 v33, v5

    .line 431
    .line 432
    move/from16 p1, v6

    .line 433
    .line 434
    invoke-interface {v1, v4}, Lckx;->a(I)D

    .line 435
    .line 436
    .line 437
    move-result-wide v5

    .line 438
    double-to-float v5, v5

    .line 439
    new-instance v19, Lnur;

    .line 440
    .line 441
    move/from16 v34, v3

    .line 442
    .line 443
    move/from16 v35, v5

    .line 444
    .line 445
    invoke-direct/range {v19 .. v35}, Lnur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIZZZZFIIIFF)V

    .line 446
    .line 447
    .line 448
    move-object/from16 v3, v19

    .line 449
    .line 450
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 451
    .line 452
    .line 453
    move/from16 v3, v16

    .line 454
    .line 455
    move/from16 v16, p0

    .line 456
    .line 457
    move/from16 p0, p1

    .line 458
    .line 459
    move/from16 p1, v4

    .line 460
    .line 461
    move v4, v3

    .line 462
    move v5, v7

    .line 463
    move v7, v8

    .line 464
    move/from16 v6, v36

    .line 465
    .line 466
    move/from16 v3, v37

    .line 467
    .line 468
    goto/16 :goto_1

    .line 469
    .line 470
    :cond_8
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 471
    .line 472
    .line 473
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 474
    invoke-interface {v1}, Lckx;->close()V

    .line 475
    .line 476
    .line 477
    return-object v0

    .line 478
    :catchall_0
    move-exception v0

    .line 479
    invoke-interface {v1}, Lckx;->close()V

    .line 480
    .line 481
    .line 482
    throw v0

    .line 483
    :pswitch_4
    move-object/from16 v1, p1

    .line 484
    .line 485
    check-cast v1, Lclq;

    .line 486
    .line 487
    const-string v2, "SELECT * FROM animated_emoji_images WHERE id = ?"

    .line 488
    .line 489
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 490
    .line 491
    .line 492
    move-result-object v1

    .line 493
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 494
    .line 495
    const/4 v2, 0x1

    .line 496
    if-nez v0, :cond_9

    .line 497
    .line 498
    :try_start_1
    invoke-interface {v1, v2}, Lckx;->i(I)V

    .line 499
    .line 500
    .line 501
    goto :goto_9

    .line 502
    :cond_9
    check-cast v0, Ljava/lang/String;

    .line 503
    .line 504
    invoke-interface {v1, v2, v0}, Lckx;->j(ILjava/lang/String;)V

    .line 505
    .line 506
    .line 507
    :goto_9
    const-string v0, "id"

    .line 508
    .line 509
    invoke-static {v1, v0}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 510
    .line 511
    .line 512
    move-result v0

    .line 513
    invoke-static {v1, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 514
    .line 515
    .line 516
    move-result v2

    .line 517
    invoke-static {v1, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 518
    .line 519
    .line 520
    move-result v5

    .line 521
    invoke-static {v1, v4}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 522
    .line 523
    .line 524
    move-result v4

    .line 525
    invoke-static {v1, v3}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 526
    .line 527
    .line 528
    move-result v3

    .line 529
    new-instance v6, Lwys;

    .line 530
    .line 531
    const/4 v8, 0x4

    .line 532
    invoke-direct {v6, v8}, Lwym;-><init>(I)V

    .line 533
    .line 534
    .line 535
    :goto_a
    invoke-interface {v1}, Lckx;->m()Z

    .line 536
    .line 537
    .line 538
    move-result v7

    .line 539
    if-eqz v7, :cond_c

    .line 540
    .line 541
    invoke-interface {v1, v0}, Lckx;->l(I)Z

    .line 542
    .line 543
    .line 544
    move-result v7

    .line 545
    if-eqz v7, :cond_a

    .line 546
    .line 547
    const/4 v8, 0x0

    .line 548
    goto :goto_b

    .line 549
    :cond_a
    invoke-interface {v1, v0}, Lckx;->e(I)Ljava/lang/String;

    .line 550
    .line 551
    .line 552
    move-result-object v7

    .line 553
    move-object v8, v7

    .line 554
    :goto_b
    invoke-interface {v1, v2}, Lckx;->l(I)Z

    .line 555
    .line 556
    .line 557
    move-result v7

    .line 558
    if-eqz v7, :cond_b

    .line 559
    .line 560
    const/4 v9, 0x0

    .line 561
    goto :goto_c

    .line 562
    :cond_b
    invoke-interface {v1, v2}, Lckx;->e(I)Ljava/lang/String;

    .line 563
    .line 564
    .line 565
    move-result-object v7

    .line 566
    move-object v9, v7

    .line 567
    :goto_c
    invoke-interface {v1, v5}, Lckx;->c(I)J

    .line 568
    .line 569
    .line 570
    move-result-wide v10

    .line 571
    long-to-int v10, v10

    .line 572
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 573
    .line 574
    .line 575
    move-result-wide v11

    .line 576
    long-to-int v11, v11

    .line 577
    invoke-interface {v1, v3}, Lckx;->c(I)J

    .line 578
    .line 579
    .line 580
    move-result-wide v12

    .line 581
    long-to-int v12, v12

    .line 582
    new-instance v7, Lntx;

    .line 583
    .line 584
    invoke-direct/range {v7 .. v12}, Lntx;-><init>(Ljava/lang/String;Ljava/lang/String;III)V

    .line 585
    .line 586
    .line 587
    invoke-virtual {v6, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 588
    .line 589
    .line 590
    goto :goto_a

    .line 591
    :cond_c
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 592
    .line 593
    .line 594
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 595
    invoke-interface {v1}, Lckx;->close()V

    .line 596
    .line 597
    .line 598
    return-object v0

    .line 599
    :catchall_1
    move-exception v0

    .line 600
    invoke-interface {v1}, Lckx;->close()V

    .line 601
    .line 602
    .line 603
    throw v0

    .line 604
    :pswitch_5
    move-object/from16 v1, p1

    .line 605
    .line 606
    check-cast v1, Ljava/lang/Boolean;

    .line 607
    .line 608
    invoke-static {v1, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 609
    .line 610
    .line 611
    sget-object v2, Lzux;->a:Lzux;

    .line 612
    .line 613
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 614
    .line 615
    .line 616
    move-result-object v2

    .line 617
    const-string v3, "builder"

    .line 618
    .line 619
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 620
    .line 621
    .line 622
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 623
    .line 624
    .line 625
    move-result v1

    .line 626
    invoke-virtual {v2}, Laawz;->O()V

    .line 627
    .line 628
    .line 629
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 630
    .line 631
    check-cast v3, Lzux;

    .line 632
    .line 633
    iput-boolean v1, v3, Lzux;->b:Z

    .line 634
    .line 635
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 636
    .line 637
    .line 638
    move-result-object v1

    .line 639
    const-string v2, "build(...)"

    .line 640
    .line 641
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 642
    .line 643
    .line 644
    check-cast v1, Lzux;

    .line 645
    .line 646
    invoke-static {v1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 650
    .line 651
    check-cast v0, Lyum;

    .line 652
    .line 653
    iget-object v0, v0, Lyum;->b:Ljava/lang/Object;

    .line 654
    .line 655
    check-cast v0, Laawz;

    .line 656
    .line 657
    invoke-virtual {v0}, Laawz;->O()V

    .line 658
    .line 659
    .line 660
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 661
    .line 662
    check-cast v0, Lzus;

    .line 663
    .line 664
    sget-object v2, Lzus;->a:Lzus;

    .line 665
    .line 666
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    iput-object v1, v0, Lzus;->f:Lzux;

    .line 670
    .line 671
    iget v1, v0, Lzus;->b:I

    .line 672
    .line 673
    or-int/lit8 v1, v1, 0x8

    .line 674
    .line 675
    iput v1, v0, Lzus;->b:I

    .line 676
    .line 677
    sget-object v0, Lactx;->a:Lactx;

    .line 678
    .line 679
    return-object v0

    .line 680
    :pswitch_6
    move-object/from16 v1, p1

    .line 681
    .line 682
    check-cast v1, Ljava/lang/Integer;

    .line 683
    .line 684
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 685
    .line 686
    .line 687
    move-result v1

    .line 688
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 689
    .line 690
    check-cast v0, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;

    .line 691
    .line 692
    invoke-virtual {v0}, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->getVisibility()I

    .line 693
    .line 694
    .line 695
    move-result v2

    .line 696
    if-eq v1, v2, :cond_e

    .line 697
    .line 698
    if-nez v1, :cond_d

    .line 699
    .line 700
    invoke-virtual {v0}, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->c()V

    .line 701
    .line 702
    .line 703
    goto :goto_d

    .line 704
    :cond_d
    invoke-virtual {v0}, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->a()V

    .line 705
    .line 706
    .line 707
    :goto_d
    invoke-virtual {v0, v1}, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->setVisibility(I)V

    .line 708
    .line 709
    .line 710
    :cond_e
    sget-object v0, Lactx;->a:Lactx;

    .line 711
    .line 712
    return-object v0

    .line 713
    :pswitch_7
    move-object/from16 v1, p1

    .line 714
    .line 715
    check-cast v1, Ljava/lang/Throwable;

    .line 716
    .line 717
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 718
    .line 719
    check-cast v0, Lkxb;

    .line 720
    .line 721
    iget-object v0, v0, Lkxb;->c:Ladci;

    .line 722
    .line 723
    check-cast v0, Ladlb;

    .line 724
    .line 725
    iget-object v0, v0, Ladlb;->a:Lacwc;

    .line 726
    .line 727
    sget-object v1, Ladds;->d:Lcin;

    .line 728
    .line 729
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 730
    .line 731
    .line 732
    move-result-object v0

    .line 733
    check-cast v0, Ladds;

    .line 734
    .line 735
    if-eqz v0, :cond_f

    .line 736
    .line 737
    const/4 v1, 0x0

    .line 738
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 739
    .line 740
    .line 741
    :cond_f
    sget-object v0, Lactx;->a:Lactx;

    .line 742
    .line 743
    return-object v0

    .line 744
    :pswitch_8
    move-object/from16 v1, p1

    .line 745
    .line 746
    check-cast v1, Lweu;

    .line 747
    .line 748
    const-string v2, "$this$showSnackbar"

    .line 749
    .line 750
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 751
    .line 752
    .line 753
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 754
    .line 755
    new-instance v2, Lhrb;

    .line 756
    .line 757
    const/16 v3, 0x14

    .line 758
    .line 759
    invoke-direct {v2, v1, v0, v3}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 760
    .line 761
    .line 762
    const v0, 0x7f1404fd

    .line 763
    .line 764
    .line 765
    invoke-static {v1, v0, v2}, Lkvl;->av(Lweu;ILandroid/view/View$OnClickListener;)V

    .line 766
    .line 767
    .line 768
    sget-object v0, Lactx;->a:Lactx;

    .line 769
    .line 770
    return-object v0

    .line 771
    :pswitch_9
    move-object/from16 v1, p1

    .line 772
    .line 773
    check-cast v1, Ljava/util/EnumMap;

    .line 774
    .line 775
    invoke-static {v1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 776
    .line 777
    .line 778
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 779
    .line 780
    invoke-virtual {v1, v0}, Ljava/util/EnumMap;->containsKey(Ljava/lang/Object;)Z

    .line 781
    .line 782
    .line 783
    move-result v0

    .line 784
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 785
    .line 786
    .line 787
    move-result-object v0

    .line 788
    return-object v0

    .line 789
    :pswitch_a
    move-object/from16 v1, p1

    .line 790
    .line 791
    check-cast v1, Lizg;

    .line 792
    .line 793
    invoke-static {v1, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 794
    .line 795
    .line 796
    invoke-virtual {v1}, Lizg;->a()Lrbl;

    .line 797
    .line 798
    .line 799
    move-result-object v2

    .line 800
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 801
    .line 802
    check-cast v0, Liyx;

    .line 803
    .line 804
    iget-object v3, v0, Liyx;->c:Lqgi;

    .line 805
    .line 806
    iget-object v0, v0, Liyx;->b:Landroid/content/Context;

    .line 807
    .line 808
    invoke-static {v0, v2, v3}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 809
    .line 810
    .line 811
    move-result v0

    .line 812
    if-eqz v0, :cond_10

    .line 813
    .line 814
    iget-object v0, v1, Lizg;->b:Lrbk;

    .line 815
    .line 816
    iget-object v0, v0, Lrbk;->j:Lacxh;

    .line 817
    .line 818
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 819
    .line 820
    .line 821
    move-result-object v0

    .line 822
    check-cast v0, Ljava/lang/Boolean;

    .line 823
    .line 824
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 825
    .line 826
    .line 827
    move-result v0

    .line 828
    if-nez v0, :cond_10

    .line 829
    .line 830
    invoke-virtual {v1}, Lizg;->g()V

    .line 831
    .line 832
    .line 833
    const/4 v15, 0x1

    .line 834
    goto :goto_e

    .line 835
    :cond_10
    const/4 v15, 0x0

    .line 836
    :goto_e
    invoke-static {v15}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 837
    .line 838
    .line 839
    move-result-object v0

    .line 840
    return-object v0

    .line 841
    :pswitch_b
    move-object/from16 v1, p1

    .line 842
    .line 843
    check-cast v1, Lrmc;

    .line 844
    .line 845
    const-string v2, "data"

    .line 846
    .line 847
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 848
    .line 849
    .line 850
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 851
    .line 852
    check-cast v0, Landroid/content/Context;

    .line 853
    .line 854
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 855
    .line 856
    .line 857
    move-result-object v0

    .line 858
    const-class v2, Lhwe;

    .line 859
    .line 860
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 861
    .line 862
    .line 863
    move-result-object v0

    .line 864
    check-cast v0, Lhwe;

    .line 865
    .line 866
    if-eqz v0, :cond_11

    .line 867
    .line 868
    invoke-interface {v0, v1}, Lhwe;->W(Lrmc;)V

    .line 869
    .line 870
    .line 871
    :cond_11
    sget-object v0, Lactx;->a:Lactx;

    .line 872
    .line 873
    return-object v0

    .line 874
    :pswitch_c
    move-object/from16 v1, p1

    .line 875
    .line 876
    check-cast v1, Lwkl;

    .line 877
    .line 878
    const-string v2, "$this$transition"

    .line 879
    .line 880
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 881
    .line 882
    .line 883
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 884
    .line 885
    check-cast v0, Lhuf;

    .line 886
    .line 887
    iget-wide v2, v0, Lhuf;->a:J

    .line 888
    .line 889
    iput-wide v2, v1, Lwkj;->b:J

    .line 890
    .line 891
    sget-object v0, Lactx;->a:Lactx;

    .line 892
    .line 893
    return-object v0

    .line 894
    :pswitch_d
    move-object/from16 v1, p1

    .line 895
    .line 896
    check-cast v1, Lwkh;

    .line 897
    .line 898
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 899
    .line 900
    .line 901
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 902
    .line 903
    check-cast v0, Lwkq;

    .line 904
    .line 905
    invoke-virtual {v0}, Lwkq;->d()Lwjn;

    .line 906
    .line 907
    .line 908
    move-result-object v0

    .line 909
    new-instance v2, Lext;

    .line 910
    .line 911
    const/16 v3, 0xa

    .line 912
    .line 913
    invoke-direct {v2, v3}, Lext;-><init>(I)V

    .line 914
    .line 915
    .line 916
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 917
    .line 918
    .line 919
    sget-object v0, Lactx;->a:Lactx;

    .line 920
    .line 921
    return-object v0

    .line 922
    :pswitch_e
    move-object/from16 v1, p1

    .line 923
    .line 924
    check-cast v1, Lwkh;

    .line 925
    .line 926
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 927
    .line 928
    .line 929
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 930
    .line 931
    check-cast v0, Lwkq;

    .line 932
    .line 933
    invoke-virtual {v0}, Lwkq;->c()Lwjn;

    .line 934
    .line 935
    .line 936
    move-result-object v0

    .line 937
    new-instance v2, Lext;

    .line 938
    .line 939
    const/16 v3, 0xd

    .line 940
    .line 941
    invoke-direct {v2, v3}, Lext;-><init>(I)V

    .line 942
    .line 943
    .line 944
    invoke-virtual {v1, v0, v2}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 945
    .line 946
    .line 947
    sget-object v0, Lactx;->a:Lactx;

    .line 948
    .line 949
    return-object v0

    .line 950
    :pswitch_f
    move-object/from16 v1, p1

    .line 951
    .line 952
    check-cast v1, Lwkh;

    .line 953
    .line 954
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 955
    .line 956
    .line 957
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 958
    .line 959
    move-object v2, v0

    .line 960
    check-cast v2, Lwkq;

    .line 961
    .line 962
    invoke-virtual {v2}, Lwkq;->d()Lwjn;

    .line 963
    .line 964
    .line 965
    move-result-object v3

    .line 966
    new-instance v4, Lext;

    .line 967
    .line 968
    const/16 v5, 0xb

    .line 969
    .line 970
    invoke-direct {v4, v5}, Lext;-><init>(I)V

    .line 971
    .line 972
    .line 973
    invoke-virtual {v1, v3, v4}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 974
    .line 975
    .line 976
    invoke-virtual {v2}, Lwkq;->b()Lwjn;

    .line 977
    .line 978
    .line 979
    move-result-object v3

    .line 980
    new-instance v4, Lext;

    .line 981
    .line 982
    const/16 v5, 0xc

    .line 983
    .line 984
    invoke-direct {v4, v5}, Lext;-><init>(I)V

    .line 985
    .line 986
    .line 987
    invoke-virtual {v1, v3, v4}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 988
    .line 989
    .line 990
    invoke-virtual {v2}, Lwkq;->b()Lwjn;

    .line 991
    .line 992
    .line 993
    move-result-object v2

    .line 994
    new-instance v3, Lhqt;

    .line 995
    .line 996
    const/4 v4, 0x7

    .line 997
    invoke-direct {v3, v0, v4}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 998
    .line 999
    .line 1000
    invoke-virtual {v1, v2, v3}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 1001
    .line 1002
    .line 1003
    sget-object v0, Lactx;->a:Lactx;

    .line 1004
    .line 1005
    return-object v0

    .line 1006
    :pswitch_10
    move-object/from16 v1, p1

    .line 1007
    .line 1008
    check-cast v1, Lwky;

    .line 1009
    .line 1010
    invoke-static {v1, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1011
    .line 1012
    .line 1013
    invoke-virtual {v1}, Lwky;->e()Lwjy;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v2

    .line 1017
    new-instance v3, Lhqt;

    .line 1018
    .line 1019
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 1020
    .line 1021
    const/4 v4, 0x0

    .line 1022
    invoke-direct {v3, v0, v4}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 1023
    .line 1024
    .line 1025
    invoke-static {v2, v3}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v0

    .line 1029
    iput-object v0, v1, Lwky;->b:Lwjy;

    .line 1030
    .line 1031
    invoke-virtual {v1}, Lwky;->a()Lwjj;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v0

    .line 1035
    new-instance v2, Lext;

    .line 1036
    .line 1037
    move/from16 v3, v16

    .line 1038
    .line 1039
    invoke-direct {v2, v3}, Lext;-><init>(I)V

    .line 1040
    .line 1041
    .line 1042
    invoke-static {v0, v2}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    iput-object v0, v1, Lwky;->f:Lwjj;

    .line 1047
    .line 1048
    invoke-virtual {v1}, Lwky;->b()Lwjl;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v0

    .line 1052
    new-instance v2, Lext;

    .line 1053
    .line 1054
    const/16 v3, 0x9

    .line 1055
    .line 1056
    invoke-direct {v2, v3}, Lext;-><init>(I)V

    .line 1057
    .line 1058
    .line 1059
    invoke-static {v0, v2}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v0

    .line 1063
    iput-object v0, v1, Lwky;->j:Lwjl;

    .line 1064
    .line 1065
    sget-object v0, Lactx;->a:Lactx;

    .line 1066
    .line 1067
    return-object v0

    .line 1068
    :pswitch_11
    move-object/from16 v1, p1

    .line 1069
    .line 1070
    check-cast v1, Lwky;

    .line 1071
    .line 1072
    invoke-static {v1, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1073
    .line 1074
    .line 1075
    invoke-virtual {v1}, Lwky;->h()V

    .line 1076
    .line 1077
    .line 1078
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 1079
    .line 1080
    check-cast v0, Lwjw;

    .line 1081
    .line 1082
    invoke-virtual {v1, v0}, Lwky;->i(Lwjw;)V

    .line 1083
    .line 1084
    .line 1085
    sget-object v0, Lactx;->a:Lactx;

    .line 1086
    .line 1087
    return-object v0

    .line 1088
    :pswitch_12
    move-object/from16 v1, p1

    .line 1089
    .line 1090
    check-cast v1, Lwjm;

    .line 1091
    .line 1092
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 1093
    .line 1094
    sget-object v2, Lwjm;->b:Lwjm;

    .line 1095
    .line 1096
    if-eq v1, v2, :cond_12

    .line 1097
    .line 1098
    sget-object v2, Lwjm;->d:Lwjm;

    .line 1099
    .line 1100
    if-ne v1, v2, :cond_14

    .line 1101
    .line 1102
    :cond_12
    move-object v2, v0

    .line 1103
    check-cast v2, Lhqs;

    .line 1104
    .line 1105
    iget-object v3, v2, Lhqs;->c:Lwmh;

    .line 1106
    .line 1107
    if-eqz v3, :cond_13

    .line 1108
    .line 1109
    sget-object v4, Lwjm;->c:Lwjm;

    .line 1110
    .line 1111
    const/4 v5, 0x0

    .line 1112
    invoke-virtual {v3, v4, v5}, Lwmh;->h(Lwjm;Z)V

    .line 1113
    .line 1114
    .line 1115
    :cond_13
    iget-object v2, v2, Lhqs;->h:Landroid/view/View;

    .line 1116
    .line 1117
    const v3, 0x7f0b2a22

    .line 1118
    .line 1119
    .line 1120
    const/4 v4, 0x0

    .line 1121
    invoke-virtual {v2, v3, v4}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 1122
    .line 1123
    .line 1124
    :cond_14
    sget-object v2, Lwjm;->d:Lwjm;

    .line 1125
    .line 1126
    if-ne v1, v2, :cond_15

    .line 1127
    .line 1128
    check-cast v0, Lhqs;

    .line 1129
    .line 1130
    invoke-virtual {v0}, Lhqs;->c()V

    .line 1131
    .line 1132
    .line 1133
    :cond_15
    sget-object v0, Lactx;->a:Lactx;

    .line 1134
    .line 1135
    return-object v0

    .line 1136
    :pswitch_13
    move-object/from16 v1, p1

    .line 1137
    .line 1138
    check-cast v1, Lwlf;

    .line 1139
    .line 1140
    invoke-static {v1, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1141
    .line 1142
    .line 1143
    iget-object v0, v0, Lhqt;->a:Ljava/lang/Object;

    .line 1144
    .line 1145
    check-cast v0, Lhqv;

    .line 1146
    .line 1147
    iget v0, v0, Lhqv;->b:F

    .line 1148
    .line 1149
    iput v0, v1, Lwlf;->d:F

    .line 1150
    .line 1151
    sget-object v0, Lactx;->a:Lactx;

    .line 1152
    .line 1153
    return-object v0

    .line 1154
    :cond_16
    check-cast v0, Loqs;

    .line 1155
    .line 1156
    iget-object v2, v0, Loqs;->g:Lsl;

    .line 1157
    .line 1158
    iget-object v3, v0, Loqs;->c:Landroid/graphics/PointF;

    .line 1159
    .line 1160
    iget-object v4, v0, Loqs;->d:Landroid/graphics/PointF;

    .line 1161
    .line 1162
    iget-object v6, v0, Loqs;->b:Lj$/time/Duration;

    .line 1163
    .line 1164
    invoke-virtual {v2, v1, v3, v4, v6}, Lsl;->k(Landroid/view/MotionEvent;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;)Loqr;

    .line 1165
    .line 1166
    .line 1167
    move-result-object v1

    .line 1168
    iget-boolean v2, v1, Loqr;->c:Z

    .line 1169
    .line 1170
    if-eqz v2, :cond_17

    .line 1171
    .line 1172
    iget v2, v0, Loqs;->f:I

    .line 1173
    .line 1174
    const/16 v18, 0x1

    .line 1175
    .line 1176
    add-int/lit8 v4, v2, 0x1

    .line 1177
    .line 1178
    goto :goto_f

    .line 1179
    :cond_17
    const/16 v18, 0x1

    .line 1180
    .line 1181
    move v4, v5

    .line 1182
    :goto_f
    sget-object v2, Loou;->n:Lomh;

    .line 1183
    .line 1184
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 1185
    .line 1186
    .line 1187
    move-result-object v2

    .line 1188
    invoke-static {v2, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1189
    .line 1190
    .line 1191
    check-cast v2, Ljava/lang/Number;

    .line 1192
    .line 1193
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 1194
    .line 1195
    .line 1196
    move-result-wide v2

    .line 1197
    const-wide/16 v6, 0x1

    .line 1198
    .line 1199
    invoke-static {v2, v3, v6, v7}, Lacyo;->v(JJ)J

    .line 1200
    .line 1201
    .line 1202
    move-result-wide v2

    .line 1203
    sget-object v6, Loou;->o:Lomh;

    .line 1204
    .line 1205
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 1206
    .line 1207
    .line 1208
    move-result-object v6

    .line 1209
    invoke-static {v6, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1210
    .line 1211
    .line 1212
    check-cast v6, Ljava/lang/Number;

    .line 1213
    .line 1214
    invoke-virtual {v6}, Ljava/lang/Number;->longValue()J

    .line 1215
    .line 1216
    .line 1217
    move-result-wide v6

    .line 1218
    iget-object v12, v1, Loqr;->d:Lj$/time/Duration;

    .line 1219
    .line 1220
    iget-object v8, v0, Loqs;->e:Lj$/time/Duration;

    .line 1221
    .line 1222
    invoke-virtual {v12, v8}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 1223
    .line 1224
    .line 1225
    move-result-object v9

    .line 1226
    const-string v10, "minus(...)"

    .line 1227
    .line 1228
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1229
    .line 1230
    .line 1231
    const-wide/16 v10, 0x0

    .line 1232
    .line 1233
    cmp-long v10, v6, v10

    .line 1234
    .line 1235
    if-lez v10, :cond_18

    .line 1236
    .line 1237
    invoke-virtual {v9}, Lj$/time/Duration;->toMillis()J

    .line 1238
    .line 1239
    .line 1240
    move-result-wide v9

    .line 1241
    cmp-long v6, v9, v6

    .line 1242
    .line 1243
    if-gez v6, :cond_18

    .line 1244
    .line 1245
    move v15, v5

    .line 1246
    goto :goto_10

    .line 1247
    :cond_18
    move/from16 v15, v18

    .line 1248
    .line 1249
    :goto_10
    int-to-long v5, v4

    .line 1250
    cmp-long v2, v5, v2

    .line 1251
    .line 1252
    if-ltz v2, :cond_19

    .line 1253
    .line 1254
    if-eqz v15, :cond_19

    .line 1255
    .line 1256
    iget-object v9, v0, Loqs;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 1257
    .line 1258
    iget-object v10, v1, Loqr;->a:Landroid/graphics/PointF;

    .line 1259
    .line 1260
    iget-object v11, v1, Loqr;->b:Landroid/graphics/PointF;

    .line 1261
    .line 1262
    new-instance v8, Loqt;

    .line 1263
    .line 1264
    const/16 v13, 0x10

    .line 1265
    .line 1266
    invoke-direct/range {v8 .. v13}, Loqt;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;I)V

    .line 1267
    .line 1268
    .line 1269
    invoke-virtual {v8}, Loqt;->e()V

    .line 1270
    .line 1271
    .line 1272
    move-object v0, v8

    .line 1273
    goto :goto_11

    .line 1274
    :cond_19
    iget-object v0, v0, Loqs;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 1275
    .line 1276
    iget-object v14, v1, Loqr;->a:Landroid/graphics/PointF;

    .line 1277
    .line 1278
    iget-object v15, v1, Loqr;->b:Landroid/graphics/PointF;

    .line 1279
    .line 1280
    new-instance v11, Loqs;

    .line 1281
    .line 1282
    move/from16 v17, v4

    .line 1283
    .line 1284
    move-object/from16 v16, v8

    .line 1285
    .line 1286
    move-object v13, v12

    .line 1287
    move-object v12, v0

    .line 1288
    invoke-direct/range {v11 .. v17}, Loqs;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Lj$/time/Duration;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;I)V

    .line 1289
    .line 1290
    .line 1291
    move-object v0, v11

    .line 1292
    goto :goto_11

    .line 1293
    :cond_1a
    check-cast v0, Loqs;

    .line 1294
    .line 1295
    iget-object v1, v0, Loqs;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 1296
    .line 1297
    new-instance v0, Loqt;

    .line 1298
    .line 1299
    const/4 v4, 0x0

    .line 1300
    const/16 v5, 0x1e

    .line 1301
    .line 1302
    const/4 v2, 0x0

    .line 1303
    const/4 v3, 0x0

    .line 1304
    invoke-direct/range {v0 .. v5}, Loqt;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;I)V

    .line 1305
    .line 1306
    .line 1307
    :goto_11
    return-object v0

    .line 1308
    nop

    .line 1309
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
