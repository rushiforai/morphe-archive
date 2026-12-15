.class public final synthetic Ldnh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ldnh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldnh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ldnh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Ldnh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ldnh;->b:Ljava/lang/Object;

    iput-object p2, p0, Ldnh;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 38

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ldnh;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v5, 0x0

    .line 7
    packed-switch v1, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    const/4 v4, 0x1

    .line 11
    move-object/from16 v1, p1

    .line 12
    .line 13
    check-cast v1, Ljava/lang/Integer;

    .line 14
    .line 15
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-ne v1, v2, :cond_23

    .line 20
    .line 21
    goto/16 :goto_1a

    .line 22
    .line 23
    :pswitch_0
    move-object/from16 v1, p1

    .line 24
    .line 25
    check-cast v1, Ljava/lang/Integer;

    .line 26
    .line 27
    iget-object v1, v0, Ldnh;->b:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v3, Lnqi;->b:Lnqi;

    .line 30
    .line 31
    new-instance v4, Logt;

    .line 32
    .line 33
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-direct {v4, v0, v1, v2, v5}, Logt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 36
    .line 37
    .line 38
    invoke-interface {v3, v4}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    sget-object v0, Lactx;->a:Lactx;

    .line 42
    .line 43
    return-object v0

    .line 44
    :pswitch_1
    move-object/from16 v1, p1

    .line 45
    .line 46
    check-cast v1, Lclq;

    .line 47
    .line 48
    iget-object v2, v0, Ldnh;->a:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast v2, Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 57
    .line 58
    :try_start_0
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const/4 v2, 0x1

    .line 63
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 64
    .line 65
    .line 66
    move-result v6

    .line 67
    if-eqz v6, :cond_1

    .line 68
    .line 69
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v6

    .line 73
    check-cast v6, Ljava/lang/Integer;

    .line 74
    .line 75
    if-nez v6, :cond_0

    .line 76
    .line 77
    invoke-interface {v1, v2}, Lckx;->i(I)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_0
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 82
    .line 83
    .line 84
    move-result v6

    .line 85
    int-to-long v6, v6

    .line 86
    invoke-interface {v1, v2, v6, v7}, Lckx;->h(IJ)V

    .line 87
    .line 88
    .line 89
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_1
    const-string v0, "emoji_1"

    .line 93
    .line 94
    invoke-static {v1, v0}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    const-string v2, "emoji_2"

    .line 99
    .line 100
    invoke-static {v1, v2}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    const-string v6, "url"

    .line 105
    .line 106
    invoke-static {v1, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    const-string v7, "width"

    .line 111
    .line 112
    invoke-static {v1, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 113
    .line 114
    .line 115
    move-result v7

    .line 116
    const-string v8, "height"

    .line 117
    .line 118
    invoke-static {v1, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 119
    .line 120
    .line 121
    move-result v8

    .line 122
    const-string v9, "size"

    .line 123
    .line 124
    invoke-static {v1, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 125
    .line 126
    .line 127
    move-result v9

    .line 128
    const-string v10, "is_home_feed"

    .line 129
    .line 130
    invoke-static {v1, v10}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 131
    .line 132
    .line 133
    move-result v10

    .line 134
    const-string v11, "is_primary_for_emoji_1"

    .line 135
    .line 136
    invoke-static {v1, v11}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 137
    .line 138
    .line 139
    move-result v11

    .line 140
    const-string v12, "is_primary_for_emoji_2"

    .line 141
    .line 142
    invoke-static {v1, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 143
    .line 144
    .line 145
    move-result v12

    .line 146
    const-string v13, "is_curated"

    .line 147
    .line 148
    invoke-static {v1, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 149
    .line 150
    .line 151
    move-result v13

    .line 152
    const-string v14, "popularity"

    .line 153
    .line 154
    invoke-static {v1, v14}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 155
    .line 156
    .line 157
    move-result v14

    .line 158
    const-string v15, "emotion_count"

    .line 159
    .line 160
    invoke-static {v1, v15}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 161
    .line 162
    .line 163
    move-result v15

    .line 164
    const-string v3, "animal_count"

    .line 165
    .line 166
    invoke-static {v1, v3}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    const-string v4, "object_count"

    .line 171
    .line 172
    invoke-static {v1, v4}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 173
    .line 174
    .line 175
    move-result v4

    .line 176
    const-string v5, "visual_appeal"

    .line 177
    .line 178
    invoke-static {v1, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    move/from16 p0, v5

    .line 183
    .line 184
    const-string v5, "inappropriate_score"

    .line 185
    .line 186
    invoke-static {v1, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 187
    .line 188
    .line 189
    move-result v5

    .line 190
    move/from16 p1, v5

    .line 191
    .line 192
    new-instance v5, Lwys;

    .line 193
    .line 194
    move/from16 v18, v4

    .line 195
    .line 196
    const/4 v4, 0x4

    .line 197
    invoke-direct {v5, v4}, Lwym;-><init>(I)V

    .line 198
    .line 199
    .line 200
    :goto_2
    invoke-interface {v1}, Lckx;->m()Z

    .line 201
    .line 202
    .line 203
    move-result v4

    .line 204
    if-eqz v4, :cond_9

    .line 205
    .line 206
    invoke-interface {v1, v0}, Lckx;->l(I)Z

    .line 207
    .line 208
    .line 209
    move-result v4

    .line 210
    if-eqz v4, :cond_2

    .line 211
    .line 212
    const/16 v20, 0x0

    .line 213
    .line 214
    goto :goto_3

    .line 215
    :cond_2
    invoke-interface {v1, v0}, Lckx;->e(I)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    move-object/from16 v20, v4

    .line 220
    .line 221
    :goto_3
    invoke-interface {v1, v2}, Lckx;->l(I)Z

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    if-eqz v4, :cond_3

    .line 226
    .line 227
    const/16 v21, 0x0

    .line 228
    .line 229
    goto :goto_4

    .line 230
    :cond_3
    invoke-interface {v1, v2}, Lckx;->e(I)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    move-object/from16 v21, v4

    .line 235
    .line 236
    :goto_4
    invoke-interface {v1, v6}, Lckx;->l(I)Z

    .line 237
    .line 238
    .line 239
    move-result v4

    .line 240
    if-eqz v4, :cond_4

    .line 241
    .line 242
    const/16 v22, 0x0

    .line 243
    .line 244
    goto :goto_5

    .line 245
    :cond_4
    invoke-interface {v1, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v4

    .line 249
    move-object/from16 v22, v4

    .line 250
    .line 251
    :goto_5
    move-object/from16 v36, v5

    .line 252
    .line 253
    invoke-interface {v1, v7}, Lckx;->c(I)J

    .line 254
    .line 255
    .line 256
    move-result-wide v4

    .line 257
    long-to-int v4, v4

    .line 258
    move/from16 v23, v4

    .line 259
    .line 260
    invoke-interface {v1, v8}, Lckx;->c(I)J

    .line 261
    .line 262
    .line 263
    move-result-wide v4

    .line 264
    long-to-int v4, v4

    .line 265
    move/from16 v24, v4

    .line 266
    .line 267
    invoke-interface {v1, v9}, Lckx;->c(I)J

    .line 268
    .line 269
    .line 270
    move-result-wide v4

    .line 271
    long-to-int v4, v4

    .line 272
    move/from16 v25, v4

    .line 273
    .line 274
    invoke-interface {v1, v10}, Lckx;->c(I)J

    .line 275
    .line 276
    .line 277
    move-result-wide v4

    .line 278
    long-to-int v4, v4

    .line 279
    if-eqz v4, :cond_5

    .line 280
    .line 281
    const/16 v26, 0x1

    .line 282
    .line 283
    goto :goto_6

    .line 284
    :cond_5
    const/16 v26, 0x0

    .line 285
    .line 286
    :goto_6
    invoke-interface {v1, v11}, Lckx;->c(I)J

    .line 287
    .line 288
    .line 289
    move-result-wide v4

    .line 290
    long-to-int v4, v4

    .line 291
    if-eqz v4, :cond_6

    .line 292
    .line 293
    const/16 v27, 0x1

    .line 294
    .line 295
    goto :goto_7

    .line 296
    :cond_6
    const/16 v27, 0x0

    .line 297
    .line 298
    :goto_7
    invoke-interface {v1, v12}, Lckx;->c(I)J

    .line 299
    .line 300
    .line 301
    move-result-wide v4

    .line 302
    long-to-int v4, v4

    .line 303
    if-eqz v4, :cond_7

    .line 304
    .line 305
    const/16 v28, 0x1

    .line 306
    .line 307
    goto :goto_8

    .line 308
    :cond_7
    const/16 v28, 0x0

    .line 309
    .line 310
    :goto_8
    invoke-interface {v1, v13}, Lckx;->c(I)J

    .line 311
    .line 312
    .line 313
    move-result-wide v4

    .line 314
    long-to-int v4, v4

    .line 315
    if-eqz v4, :cond_8

    .line 316
    .line 317
    const/16 v29, 0x1

    .line 318
    .line 319
    goto :goto_9

    .line 320
    :cond_8
    const/16 v29, 0x0

    .line 321
    .line 322
    :goto_9
    invoke-interface {v1, v14}, Lckx;->a(I)D

    .line 323
    .line 324
    .line 325
    move-result-wide v4

    .line 326
    double-to-float v4, v4

    .line 327
    move/from16 v30, v4

    .line 328
    .line 329
    invoke-interface {v1, v15}, Lckx;->c(I)J

    .line 330
    .line 331
    .line 332
    move-result-wide v4

    .line 333
    long-to-int v4, v4

    .line 334
    move/from16 v31, v4

    .line 335
    .line 336
    invoke-interface {v1, v3}, Lckx;->c(I)J

    .line 337
    .line 338
    .line 339
    move-result-wide v4

    .line 340
    long-to-int v4, v4

    .line 341
    move/from16 v37, v3

    .line 342
    .line 343
    move/from16 v5, v18

    .line 344
    .line 345
    move/from16 v18, v2

    .line 346
    .line 347
    invoke-interface {v1, v5}, Lckx;->c(I)J

    .line 348
    .line 349
    .line 350
    move-result-wide v2

    .line 351
    long-to-int v2, v2

    .line 352
    move/from16 v3, p0

    .line 353
    .line 354
    move/from16 v32, v4

    .line 355
    .line 356
    move/from16 p0, v5

    .line 357
    .line 358
    invoke-interface {v1, v3}, Lckx;->a(I)D

    .line 359
    .line 360
    .line 361
    move-result-wide v4

    .line 362
    double-to-float v4, v4

    .line 363
    move/from16 v5, p1

    .line 364
    .line 365
    move/from16 v33, v2

    .line 366
    .line 367
    move/from16 p1, v3

    .line 368
    .line 369
    invoke-interface {v1, v5}, Lckx;->a(I)D

    .line 370
    .line 371
    .line 372
    move-result-wide v2

    .line 373
    double-to-float v2, v2

    .line 374
    new-instance v19, Lnur;

    .line 375
    .line 376
    move/from16 v35, v2

    .line 377
    .line 378
    move/from16 v34, v4

    .line 379
    .line 380
    invoke-direct/range {v19 .. v35}, Lnur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIZZZZFIIIFF)V

    .line 381
    .line 382
    .line 383
    move-object/from16 v2, v19

    .line 384
    .line 385
    move-object/from16 v3, v36

    .line 386
    .line 387
    invoke-virtual {v3, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    move/from16 v2, v18

    .line 391
    .line 392
    move/from16 v18, p0

    .line 393
    .line 394
    move/from16 p0, p1

    .line 395
    .line 396
    move/from16 p1, v5

    .line 397
    .line 398
    move-object v5, v3

    .line 399
    move/from16 v3, v37

    .line 400
    .line 401
    goto/16 :goto_2

    .line 402
    .line 403
    :cond_9
    move-object v3, v5

    .line 404
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 405
    .line 406
    .line 407
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 408
    invoke-interface {v1}, Lckx;->close()V

    .line 409
    .line 410
    .line 411
    return-object v0

    .line 412
    :catchall_0
    move-exception v0

    .line 413
    invoke-interface {v1}, Lckx;->close()V

    .line 414
    .line 415
    .line 416
    throw v0

    .line 417
    :pswitch_2
    move-object/from16 v1, p1

    .line 418
    .line 419
    check-cast v1, Lweu;

    .line 420
    .line 421
    const-string v2, "$this$showSnackbar"

    .line 422
    .line 423
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 424
    .line 425
    .line 426
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 427
    .line 428
    new-instance v3, Ljdi;

    .line 429
    .line 430
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 431
    .line 432
    const/4 v4, 0x1

    .line 433
    const/4 v5, 0x0

    .line 434
    invoke-direct {v3, v0, v2, v4, v5}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 435
    .line 436
    .line 437
    const v0, 0x7f140509

    .line 438
    .line 439
    .line 440
    invoke-static {v1, v0, v3}, Lkvl;->av(Lweu;ILandroid/view/View$OnClickListener;)V

    .line 441
    .line 442
    .line 443
    sget-object v0, Lactx;->a:Lactx;

    .line 444
    .line 445
    return-object v0

    .line 446
    :pswitch_3
    move-object/from16 v1, p1

    .line 447
    .line 448
    check-cast v1, Ljava/lang/Throwable;

    .line 449
    .line 450
    iget-object v1, v0, Ldnh;->a:Ljava/lang/Object;

    .line 451
    .line 452
    check-cast v1, Lhtb;

    .line 453
    .line 454
    iget-object v2, v1, Lhtb;->b:Ladds;

    .line 455
    .line 456
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 457
    .line 458
    if-ne v2, v0, :cond_a

    .line 459
    .line 460
    iput-object v5, v1, Lhtb;->b:Ladds;

    .line 461
    .line 462
    :cond_a
    sget-object v0, Lactx;->a:Lactx;

    .line 463
    .line 464
    return-object v0

    .line 465
    :pswitch_4
    move-object/from16 v1, p1

    .line 466
    .line 467
    check-cast v1, Lclq;

    .line 468
    .line 469
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 470
    .line 471
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 472
    .line 473
    check-cast v0, Ljava/lang/String;

    .line 474
    .line 475
    invoke-static {v0, v2, v1}, Lgug;->h(Ljava/lang/String;Ljava/util/List;Lclq;)Ljava/lang/Integer;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    return-object v0

    .line 480
    :pswitch_5
    move-object/from16 v1, p1

    .line 481
    .line 482
    check-cast v1, Lclq;

    .line 483
    .line 484
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 485
    .line 486
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 487
    .line 488
    check-cast v0, Lgvf;

    .line 489
    .line 490
    iget-object v0, v0, Lgvf;->d:Ljava/lang/Object;

    .line 491
    .line 492
    check-cast v0, Lchm;

    .line 493
    .line 494
    invoke-virtual {v0, v1, v2}, Lchm;->a(Lclq;Ljava/util/Collection;)Ljava/util/List;

    .line 495
    .line 496
    .line 497
    move-result-object v0

    .line 498
    return-object v0

    .line 499
    :pswitch_6
    move-object/from16 v1, p1

    .line 500
    .line 501
    check-cast v1, Lclq;

    .line 502
    .line 503
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 504
    .line 505
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 506
    .line 507
    check-cast v0, Lgvf;

    .line 508
    .line 509
    iget-object v0, v0, Lgvf;->b:Ljava/lang/Object;

    .line 510
    .line 511
    check-cast v0, Lchl;

    .line 512
    .line 513
    invoke-virtual {v0, v1, v2}, Lchl;->c(Lclq;Ljava/lang/Iterable;)V

    .line 514
    .line 515
    .line 516
    sget-object v0, Lactx;->a:Lactx;

    .line 517
    .line 518
    return-object v0

    .line 519
    :pswitch_7
    move-object/from16 v1, p1

    .line 520
    .line 521
    check-cast v1, Lacvx;

    .line 522
    .line 523
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 524
    .line 525
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 526
    .line 527
    check-cast v0, Lgug;

    .line 528
    .line 529
    invoke-static {v0, v2, v1}, Lgug;->e(Lgug;Ljava/util/List;Lacvx;)Ljava/lang/Object;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    return-object v0

    .line 534
    :pswitch_8
    move-object/from16 v1, p1

    .line 535
    .line 536
    check-cast v1, Ljava/util/HashMap;

    .line 537
    .line 538
    iget-object v2, v0, Ldnh;->a:Ljava/lang/Object;

    .line 539
    .line 540
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 541
    .line 542
    check-cast v0, Lguw;

    .line 543
    .line 544
    check-cast v2, Lclq;

    .line 545
    .line 546
    invoke-virtual {v0, v2, v1}, Lguw;->j(Lclq;Ljava/util/HashMap;)V

    .line 547
    .line 548
    .line 549
    sget-object v0, Lactx;->a:Lactx;

    .line 550
    .line 551
    return-object v0

    .line 552
    :pswitch_9
    move-object/from16 v1, p1

    .line 553
    .line 554
    check-cast v1, Lclq;

    .line 555
    .line 556
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 557
    .line 558
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 559
    .line 560
    check-cast v0, Lguw;

    .line 561
    .line 562
    iget-object v0, v0, Lguw;->c:Lchl;

    .line 563
    .line 564
    invoke-virtual {v0, v1, v2}, Lchl;->c(Lclq;Ljava/lang/Iterable;)V

    .line 565
    .line 566
    .line 567
    sget-object v0, Lactx;->a:Lactx;

    .line 568
    .line 569
    return-object v0

    .line 570
    :pswitch_a
    move-object/from16 v1, p1

    .line 571
    .line 572
    check-cast v1, Lclq;

    .line 573
    .line 574
    const-string v2, "connection"

    .line 575
    .line 576
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 577
    .line 578
    .line 579
    new-instance v2, Lacvd;

    .line 580
    .line 581
    const/16 v3, 0xa

    .line 582
    .line 583
    invoke-direct {v2, v3}, Lacvd;-><init>(I)V

    .line 584
    .line 585
    .line 586
    const-string v3, "INSERT OR ABORT INTO `image_files` (`id`,`createdAt`,`path`,`contentUri`,`mimeType`,`width`,`height`,`backup`,`parentCustomSticker`,`parentExternalImage`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

    .line 587
    .line 588
    invoke-virtual {v1, v3}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 589
    .line 590
    .line 591
    move-result-object v3

    .line 592
    iget-object v4, v0, Ldnh;->b:Ljava/lang/Object;

    .line 593
    .line 594
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 595
    .line 596
    check-cast v0, Lguw;

    .line 597
    .line 598
    iget-object v0, v0, Lguw;->b:Lchl;

    .line 599
    .line 600
    :try_start_1
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 601
    .line 602
    .line 603
    move-result-object v4

    .line 604
    :goto_a
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 605
    .line 606
    .line 607
    move-result v5

    .line 608
    if-eqz v5, :cond_c

    .line 609
    .line 610
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    move-result-object v5

    .line 614
    if-eqz v5, :cond_b

    .line 615
    .line 616
    invoke-virtual {v0, v3, v5}, Lchl;->b(Lckx;Ljava/lang/Object;)V

    .line 617
    .line 618
    .line 619
    invoke-interface {v3}, Lckx;->m()Z

    .line 620
    .line 621
    .line 622
    invoke-interface {v3}, Lckx;->k()V

    .line 623
    .line 624
    .line 625
    invoke-static {v1}, Lccz;->s(Lclq;)J

    .line 626
    .line 627
    .line 628
    move-result-wide v5

    .line 629
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 630
    .line 631
    .line 632
    move-result-object v5

    .line 633
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 634
    .line 635
    .line 636
    goto :goto_b

    .line 637
    :cond_b
    const-wide/16 v5, -0x1

    .line 638
    .line 639
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 640
    .line 641
    .line 642
    move-result-object v5

    .line 643
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 644
    .line 645
    .line 646
    :goto_b
    goto :goto_a

    .line 647
    :cond_c
    const/4 v5, 0x0

    .line 648
    invoke-static {v3, v5}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 649
    .line 650
    .line 651
    invoke-virtual {v2}, Lacvd;->f()Ljava/util/List;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    return-object v0

    .line 656
    :catchall_1
    move-exception v0

    .line 657
    move-object v1, v0

    .line 658
    :try_start_2
    throw v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 659
    :catchall_2
    move-exception v0

    .line 660
    invoke-static {v3, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 661
    .line 662
    .line 663
    throw v0

    .line 664
    :pswitch_b
    move-object/from16 v1, p1

    .line 665
    .line 666
    check-cast v1, Lacvx;

    .line 667
    .line 668
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 669
    .line 670
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 671
    .line 672
    check-cast v0, Lgug;

    .line 673
    .line 674
    invoke-static {v0, v2, v1}, Lgug;->f(Lgug;Lgxd;Lacvx;)Ljava/lang/Object;

    .line 675
    .line 676
    .line 677
    move-result-object v0

    .line 678
    return-object v0

    .line 679
    :pswitch_c
    move-object/from16 v1, p1

    .line 680
    .line 681
    check-cast v1, Lclq;

    .line 682
    .line 683
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 684
    .line 685
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast v0, Lguw;

    .line 688
    .line 689
    iget-object v0, v0, Lguw;->d:Lchm;

    .line 690
    .line 691
    invoke-virtual {v0, v1, v2}, Lchm;->b(Lclq;Ljava/lang/Iterable;)V

    .line 692
    .line 693
    .line 694
    sget-object v0, Lactx;->a:Lactx;

    .line 695
    .line 696
    return-object v0

    .line 697
    :pswitch_d
    move-object/from16 v1, p1

    .line 698
    .line 699
    check-cast v1, Lclq;

    .line 700
    .line 701
    const-string v2, "SELECT * FROM external_image_metadata WHERE contentType = ? and deleted = 0"

    .line 702
    .line 703
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 704
    .line 705
    .line 706
    move-result-object v2

    .line 707
    iget-object v3, v0, Ldnh;->b:Ljava/lang/Object;

    .line 708
    .line 709
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 710
    .line 711
    :try_start_3
    move-object v4, v0

    .line 712
    check-cast v4, Lguw;

    .line 713
    .line 714
    invoke-virtual {v4}, Lguw;->i()Lgui;

    .line 715
    .line 716
    .line 717
    move-result-object v4

    .line 718
    check-cast v3, Lxri;

    .line 719
    .line 720
    invoke-virtual {v4, v3}, Lgui;->e(Lxri;)Ljava/lang/Integer;

    .line 721
    .line 722
    .line 723
    move-result-object v3

    .line 724
    const/4 v4, 0x1

    .line 725
    if-nez v3, :cond_d

    .line 726
    .line 727
    invoke-interface {v2, v4}, Lckx;->i(I)V

    .line 728
    .line 729
    .line 730
    goto :goto_c

    .line 731
    :cond_d
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 732
    .line 733
    .line 734
    move-result v3

    .line 735
    int-to-long v6, v3

    .line 736
    invoke-interface {v2, v4, v6, v7}, Lckx;->h(IJ)V

    .line 737
    .line 738
    .line 739
    :goto_c
    const-string v3, "uri"

    .line 740
    .line 741
    invoke-static {v2, v3}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 742
    .line 743
    .line 744
    move-result v3

    .line 745
    const-string v6, "deleted"

    .line 746
    .line 747
    invoke-static {v2, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 748
    .line 749
    .line 750
    move-result v6

    .line 751
    const-string v7, "createdAt"

    .line 752
    .line 753
    invoke-static {v2, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 754
    .line 755
    .line 756
    move-result v7

    .line 757
    const-string v8, "contentType"

    .line 758
    .line 759
    invoke-static {v2, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 760
    .line 761
    .line 762
    move-result v8

    .line 763
    const-string v9, "contentDescription"

    .line 764
    .line 765
    invoke-static {v2, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 766
    .line 767
    .line 768
    move-result v9

    .line 769
    new-instance v10, Ljava/util/HashMap;

    .line 770
    .line 771
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 772
    .line 773
    .line 774
    :goto_d
    invoke-interface {v2}, Lckx;->m()Z

    .line 775
    .line 776
    .line 777
    move-result v11

    .line 778
    if-eqz v11, :cond_f

    .line 779
    .line 780
    invoke-interface {v2, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 781
    .line 782
    .line 783
    move-result-object v11

    .line 784
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 785
    .line 786
    .line 787
    move-result v12

    .line 788
    if-nez v12, :cond_e

    .line 789
    .line 790
    new-instance v12, Ljava/util/ArrayList;

    .line 791
    .line 792
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 793
    .line 794
    .line 795
    invoke-virtual {v10, v11, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    :cond_e
    goto :goto_d

    .line 799
    :cond_f
    invoke-interface {v2}, Lckx;->k()V

    .line 800
    .line 801
    .line 802
    move-object v11, v0

    .line 803
    check-cast v11, Lguw;

    .line 804
    .line 805
    invoke-virtual {v11, v1, v10}, Lguw;->j(Lclq;Ljava/util/HashMap;)V

    .line 806
    .line 807
    .line 808
    new-instance v1, Ljava/util/ArrayList;

    .line 809
    .line 810
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 811
    .line 812
    .line 813
    :goto_e
    invoke-interface {v2}, Lckx;->m()Z

    .line 814
    .line 815
    .line 816
    move-result v11

    .line 817
    if-eqz v11, :cond_18

    .line 818
    .line 819
    invoke-interface {v2, v3}, Lckx;->l(I)Z

    .line 820
    .line 821
    .line 822
    move-result v11

    .line 823
    if-eqz v11, :cond_10

    .line 824
    .line 825
    move-object v11, v5

    .line 826
    goto :goto_f

    .line 827
    :cond_10
    invoke-interface {v2, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 828
    .line 829
    .line 830
    move-result-object v11

    .line 831
    :goto_f
    move-object v12, v0

    .line 832
    check-cast v12, Lguw;

    .line 833
    .line 834
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 835
    .line 836
    .line 837
    move-result-object v12

    .line 838
    invoke-virtual {v12, v11}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 839
    .line 840
    .line 841
    move-result-object v17

    .line 842
    if-eqz v17, :cond_17

    .line 843
    .line 844
    invoke-interface {v2, v6}, Lckx;->c(I)J

    .line 845
    .line 846
    .line 847
    move-result-wide v11

    .line 848
    long-to-int v11, v11

    .line 849
    if-eqz v11, :cond_11

    .line 850
    .line 851
    move/from16 v18, v4

    .line 852
    .line 853
    goto :goto_10

    .line 854
    :cond_11
    const/16 v18, 0x0

    .line 855
    .line 856
    :goto_10
    invoke-interface {v2, v7}, Lckx;->l(I)Z

    .line 857
    .line 858
    .line 859
    move-result v11

    .line 860
    if-eqz v11, :cond_12

    .line 861
    .line 862
    move-object v11, v5

    .line 863
    goto :goto_11

    .line 864
    :cond_12
    invoke-interface {v2, v7}, Lckx;->c(I)J

    .line 865
    .line 866
    .line 867
    move-result-wide v11

    .line 868
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 869
    .line 870
    .line 871
    move-result-object v11

    .line 872
    :goto_11
    move-object v12, v0

    .line 873
    check-cast v12, Lguw;

    .line 874
    .line 875
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 876
    .line 877
    .line 878
    move-result-object v12

    .line 879
    invoke-virtual {v12, v11}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 880
    .line 881
    .line 882
    move-result-object v19

    .line 883
    if-eqz v19, :cond_16

    .line 884
    .line 885
    invoke-interface {v2, v8}, Lckx;->l(I)Z

    .line 886
    .line 887
    .line 888
    move-result v11

    .line 889
    if-eqz v11, :cond_13

    .line 890
    .line 891
    move-object v11, v5

    .line 892
    goto :goto_12

    .line 893
    :cond_13
    invoke-interface {v2, v8}, Lckx;->c(I)J

    .line 894
    .line 895
    .line 896
    move-result-wide v11

    .line 897
    long-to-int v11, v11

    .line 898
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 899
    .line 900
    .line 901
    move-result-object v11

    .line 902
    :goto_12
    move-object v12, v0

    .line 903
    check-cast v12, Lguw;

    .line 904
    .line 905
    invoke-virtual {v12}, Lguw;->i()Lgui;

    .line 906
    .line 907
    .line 908
    move-result-object v12

    .line 909
    invoke-virtual {v12, v11}, Lgui;->b(Ljava/lang/Integer;)Lxri;

    .line 910
    .line 911
    .line 912
    move-result-object v20

    .line 913
    if-eqz v20, :cond_15

    .line 914
    .line 915
    invoke-interface {v2, v9}, Lckx;->l(I)Z

    .line 916
    .line 917
    .line 918
    move-result v11

    .line 919
    if-eqz v11, :cond_14

    .line 920
    .line 921
    move-object/from16 v21, v5

    .line 922
    .line 923
    goto :goto_13

    .line 924
    :cond_14
    invoke-interface {v2, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 925
    .line 926
    .line 927
    move-result-object v11

    .line 928
    move-object/from16 v21, v11

    .line 929
    .line 930
    :goto_13
    new-instance v16, Lgvd;

    .line 931
    .line 932
    invoke-direct/range {v16 .. v21}, Lgvd;-><init>(Landroid/net/Uri;ZLj$/time/Instant;Lxri;Ljava/lang/String;)V

    .line 933
    .line 934
    .line 935
    move-object/from16 v11, v16

    .line 936
    .line 937
    invoke-interface {v2, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 938
    .line 939
    .line 940
    move-result-object v12

    .line 941
    invoke-virtual {v10, v12}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 942
    .line 943
    .line 944
    move-result-object v12

    .line 945
    check-cast v12, Ljava/util/ArrayList;

    .line 946
    .line 947
    new-instance v13, Lgve;

    .line 948
    .line 949
    invoke-direct {v13, v11, v12}, Lgve;-><init>(Lgvd;Ljava/util/List;)V

    .line 950
    .line 951
    .line 952
    invoke-interface {v1, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 953
    .line 954
    .line 955
    goto/16 :goto_e

    .line 956
    .line 957
    :cond_15
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 958
    .line 959
    const-string v1, "Expected NON-NULL \'com.google.common.logging.GoogleKeyboardProto.ImageShareMetadata.ContentType\', but it was NULL."

    .line 960
    .line 961
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 962
    .line 963
    .line 964
    throw v0

    .line 965
    :cond_16
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 966
    .line 967
    const-string v1, "Expected NON-NULL \'java.time.Instant\', but it was NULL."

    .line 968
    .line 969
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 970
    .line 971
    .line 972
    throw v0

    .line 973
    :cond_17
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 974
    .line 975
    const-string v1, "Expected NON-NULL \'android.net.Uri\', but it was NULL."

    .line 976
    .line 977
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 978
    .line 979
    .line 980
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 981
    :cond_18
    invoke-interface {v2}, Lckx;->close()V

    .line 982
    .line 983
    .line 984
    goto/16 :goto_19

    .line 985
    .line 986
    :catchall_3
    move-exception v0

    .line 987
    invoke-interface {v2}, Lckx;->close()V

    .line 988
    .line 989
    .line 990
    throw v0

    .line 991
    :pswitch_e
    move-object/from16 v1, p1

    .line 992
    .line 993
    check-cast v1, Lclq;

    .line 994
    .line 995
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 996
    .line 997
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 998
    .line 999
    check-cast v0, Lguw;

    .line 1000
    .line 1001
    iget-object v0, v0, Lguw;->e:Lchm;

    .line 1002
    .line 1003
    invoke-virtual {v0, v1, v2}, Lchm;->c(Lclq;Ljava/lang/Object;)V

    .line 1004
    .line 1005
    .line 1006
    sget-object v0, Lactx;->a:Lactx;

    .line 1007
    .line 1008
    return-object v0

    .line 1009
    :pswitch_f
    move-object/from16 v1, p1

    .line 1010
    .line 1011
    check-cast v1, Ljava/util/HashMap;

    .line 1012
    .line 1013
    iget-object v2, v0, Ldnh;->a:Ljava/lang/Object;

    .line 1014
    .line 1015
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 1016
    .line 1017
    check-cast v0, Lguk;

    .line 1018
    .line 1019
    check-cast v2, Lclq;

    .line 1020
    .line 1021
    invoke-virtual {v0, v2, v1}, Lguk;->j(Lclq;Ljava/util/HashMap;)V

    .line 1022
    .line 1023
    .line 1024
    sget-object v0, Lactx;->a:Lactx;

    .line 1025
    .line 1026
    return-object v0

    .line 1027
    :pswitch_10
    const/4 v4, 0x1

    .line 1028
    move-object/from16 v1, p1

    .line 1029
    .line 1030
    check-cast v1, Lclq;

    .line 1031
    .line 1032
    iget-object v2, v0, Ldnh;->a:Ljava/lang/Object;

    .line 1033
    .line 1034
    check-cast v2, Ljava/lang/String;

    .line 1035
    .line 1036
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v1

    .line 1040
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 1041
    .line 1042
    :try_start_4
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    :goto_14
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1047
    .line 1048
    .line 1049
    move-result v2

    .line 1050
    if-eqz v2, :cond_19

    .line 1051
    .line 1052
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v2

    .line 1056
    check-cast v2, Ljava/lang/String;

    .line 1057
    .line 1058
    invoke-interface {v1, v4, v2}, Lckx;->j(ILjava/lang/String;)V

    .line 1059
    .line 1060
    .line 1061
    add-int/lit8 v4, v4, 0x1

    .line 1062
    .line 1063
    goto :goto_14

    .line 1064
    :cond_19
    invoke-interface {v1}, Lckx;->m()Z

    .line 1065
    .line 1066
    .line 1067
    sget-object v0, Lactx;->a:Lactx;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 1068
    .line 1069
    invoke-interface {v1}, Lckx;->close()V

    .line 1070
    .line 1071
    .line 1072
    return-object v0

    .line 1073
    :catchall_4
    move-exception v0

    .line 1074
    invoke-interface {v1}, Lckx;->close()V

    .line 1075
    .line 1076
    .line 1077
    throw v0

    .line 1078
    :pswitch_11
    move-object/from16 v1, p1

    .line 1079
    .line 1080
    check-cast v1, Lclq;

    .line 1081
    .line 1082
    iget-object v2, v0, Ldnh;->b:Ljava/lang/Object;

    .line 1083
    .line 1084
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 1085
    .line 1086
    check-cast v0, Ljava/lang/String;

    .line 1087
    .line 1088
    invoke-static {v0, v2, v1}, Lgug;->h(Ljava/lang/String;Ljava/util/List;Lclq;)Ljava/lang/Integer;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v0

    .line 1092
    return-object v0

    .line 1093
    :pswitch_12
    move-object/from16 v1, p1

    .line 1094
    .line 1095
    check-cast v1, Lnk;

    .line 1096
    .line 1097
    const-string v2, "result"

    .line 1098
    .line 1099
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1100
    .line 1101
    .line 1102
    iget-object v3, v0, Ldnh;->a:Ljava/lang/Object;

    .line 1103
    .line 1104
    check-cast v3, Limy;

    .line 1105
    .line 1106
    iget-object v4, v3, Limy;->c:Ljava/lang/Object;

    .line 1107
    .line 1108
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 1109
    .line 1110
    check-cast v4, Lj$/util/concurrent/ConcurrentHashMap;

    .line 1111
    .line 1112
    invoke-virtual {v4, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1113
    .line 1114
    .line 1115
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1116
    .line 1117
    .line 1118
    iget-object v0, v1, Lnk;->b:Landroid/content/Intent;

    .line 1119
    .line 1120
    if-eqz v0, :cond_1a

    .line 1121
    .line 1122
    invoke-virtual {v0}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v2

    .line 1126
    goto :goto_15

    .line 1127
    :cond_1a
    move-object v2, v5

    .line 1128
    :goto_15
    const-string v4, ", data extras: "

    .line 1129
    .line 1130
    const-string v6, " [AceEmbeddedLifecycle]"

    .line 1131
    .line 1132
    const-string v7, "Client-sdk on activity result: "

    .line 1133
    .line 1134
    invoke-static {v2, v1, v7, v4, v6}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1135
    .line 1136
    .line 1137
    move-result-object v2

    .line 1138
    const-string v4, "AceEmbeddedEgressedInsightHandler"

    .line 1139
    .line 1140
    invoke-static {v4, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 1141
    .line 1142
    .line 1143
    if-eqz v0, :cond_1b

    .line 1144
    .line 1145
    invoke-virtual {v0}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 1146
    .line 1147
    .line 1148
    move-result-object v2

    .line 1149
    goto :goto_16

    .line 1150
    :cond_1b
    move-object v2, v5

    .line 1151
    :goto_16
    if-eqz v2, :cond_22

    .line 1152
    .line 1153
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 1154
    .line 1155
    .line 1156
    move-result v6

    .line 1157
    const v7, -0x75494cf4

    .line 1158
    .line 1159
    .line 1160
    if-eq v6, v7, :cond_1c

    .line 1161
    .line 1162
    const v0, 0x73784cfb

    .line 1163
    .line 1164
    .line 1165
    if-ne v6, v0, :cond_22

    .line 1166
    .line 1167
    const-string v0, "com.android.personalcontext.ace.action.ACE_EXTRAS_EGRESS_ACTIVITY"

    .line 1168
    .line 1169
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1170
    .line 1171
    .line 1172
    move-result v0

    .line 1173
    if-eqz v0, :cond_22

    .line 1174
    .line 1175
    const-string v0, "Client-sdk ignoring extras egress result; opt in via SessionModifier.handleExtrasEgress() [AceEmbeddedLifecycle]"

    .line 1176
    .line 1177
    invoke-static {v4, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 1178
    .line 1179
    .line 1180
    goto :goto_18

    .line 1181
    :cond_1c
    const-string v4, "com.android.personalcontext.ace.action.ACE_PROMPT_ACTIVITY"

    .line 1182
    .line 1183
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1184
    .line 1185
    .line 1186
    move-result v2

    .line 1187
    if-eqz v2, :cond_22

    .line 1188
    .line 1189
    const-string v2, "<this>"

    .line 1190
    .line 1191
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1192
    .line 1193
    .line 1194
    iget v1, v1, Lnk;->a:I

    .line 1195
    .line 1196
    const/4 v2, -0x1

    .line 1197
    if-ne v1, v2, :cond_1d

    .line 1198
    .line 1199
    invoke-virtual {v0}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v1

    .line 1203
    invoke-static {v1, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1204
    .line 1205
    .line 1206
    move-result v1

    .line 1207
    if-nez v1, :cond_1e

    .line 1208
    .line 1209
    :cond_1d
    move-object v0, v5

    .line 1210
    :cond_1e
    if-eqz v0, :cond_21

    .line 1211
    .line 1212
    const-string v1, "com.android.personalcontext.ace.extra.PROMPT_RESULT_INSIGHT_ACTION_DETAILS"

    .line 1213
    .line 1214
    const-class v2, Landroid/service/personalcontext/insight/InsightActionDetails;

    .line 1215
    .line 1216
    invoke-static {v0, v1, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 1217
    .line 1218
    .line 1219
    move-result-object v1

    .line 1220
    check-cast v1, Landroid/service/personalcontext/insight/InsightActionDetails;

    .line 1221
    .line 1222
    const-string v2, "com.android.personalcontext.ace.extra.PROMPT_RESULT_INSIGHT_DISPLAY_DETAILS"

    .line 1223
    .line 1224
    const-class v4, Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 1225
    .line 1226
    invoke-static {v0, v2, v4}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 1227
    .line 1228
    .line 1229
    move-result-object v0

    .line 1230
    check-cast v0, Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 1231
    .line 1232
    if-eqz v1, :cond_20

    .line 1233
    .line 1234
    new-instance v2, Landroid/service/personalcontext/insight/ActionableInsight$Builder;

    .line 1235
    .line 1236
    if-nez v0, :cond_1f

    .line 1237
    .line 1238
    new-instance v0, Landroid/service/personalcontext/insight/InsightDisplayDetails$Builder;

    .line 1239
    .line 1240
    const-string v4, ""

    .line 1241
    .line 1242
    invoke-direct {v0, v4}, Landroid/service/personalcontext/insight/InsightDisplayDetails$Builder;-><init>(Ljava/lang/CharSequence;)V

    .line 1243
    .line 1244
    .line 1245
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/InsightDisplayDetails$Builder;->build()Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 1246
    .line 1247
    .line 1248
    move-result-object v0

    .line 1249
    const-string v4, "build(...)"

    .line 1250
    .line 1251
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1252
    .line 1253
    .line 1254
    :cond_1f
    invoke-direct {v2, v1, v0}, Landroid/service/personalcontext/insight/ActionableInsight$Builder;-><init>(Landroid/service/personalcontext/insight/InsightActionDetails;Landroid/service/personalcontext/insight/InsightDisplayDetails;)V

    .line 1255
    .line 1256
    .line 1257
    invoke-virtual {v2}, Landroid/service/personalcontext/insight/ActionableInsight$Builder;->build()Landroid/service/personalcontext/insight/ActionableInsight;

    .line 1258
    .line 1259
    .line 1260
    move-result-object v5

    .line 1261
    goto :goto_17

    .line 1262
    :cond_20
    if-eqz v0, :cond_21

    .line 1263
    .line 1264
    new-instance v1, Landroid/service/personalcontext/insight/DisplayInsight$Builder;

    .line 1265
    .line 1266
    invoke-direct {v1, v0}, Landroid/service/personalcontext/insight/DisplayInsight$Builder;-><init>(Landroid/service/personalcontext/insight/InsightDisplayDetails;)V

    .line 1267
    .line 1268
    .line 1269
    invoke-virtual {v1}, Landroid/service/personalcontext/insight/DisplayInsight$Builder;->build()Landroid/service/personalcontext/insight/DisplayInsight;

    .line 1270
    .line 1271
    .line 1272
    move-result-object v5

    .line 1273
    :cond_21
    :goto_17
    if-eqz v5, :cond_22

    .line 1274
    .line 1275
    iget-object v0, v3, Limy;->a:Ljava/lang/Object;

    .line 1276
    .line 1277
    invoke-interface {v0, v5}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1278
    .line 1279
    .line 1280
    :cond_22
    :goto_18
    sget-object v0, Lactx;->a:Lactx;

    .line 1281
    .line 1282
    goto :goto_1c

    .line 1283
    :pswitch_13
    move-object/from16 v1, p1

    .line 1284
    .line 1285
    check-cast v1, Ldmg;

    .line 1286
    .line 1287
    iget-object v2, v0, Ldnh;->a:Ljava/lang/Object;

    .line 1288
    .line 1289
    check-cast v2, Ldnk;

    .line 1290
    .line 1291
    invoke-virtual {v2, v1}, Ldnk;->c(Ldmg;)V

    .line 1292
    .line 1293
    .line 1294
    iget-object v0, v0, Ldnh;->b:Ljava/lang/Object;

    .line 1295
    .line 1296
    sget-object v1, Lactx;->a:Lactx;

    .line 1297
    .line 1298
    check-cast v0, Ladef;

    .line 1299
    .line 1300
    invoke-virtual {v0, v1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 1301
    .line 1302
    .line 1303
    :goto_19
    move-object v0, v1

    .line 1304
    goto :goto_1c

    .line 1305
    :cond_23
    iget-object v1, v0, Ldnh;->b:Ljava/lang/Object;

    .line 1306
    .line 1307
    check-cast v1, Lrhw;

    .line 1308
    .line 1309
    iget-object v2, v1, Lrhw;->g:Lacjv;

    .line 1310
    .line 1311
    iget-object v2, v2, Lacjv;->a:Ljava/lang/Object;

    .line 1312
    .line 1313
    check-cast v2, Lojv;

    .line 1314
    .line 1315
    invoke-virtual {v2}, Lojv;->ai()Z

    .line 1316
    .line 1317
    .line 1318
    move-result v2

    .line 1319
    if-eqz v2, :cond_24

    .line 1320
    .line 1321
    iget-object v0, v0, Ldnh;->a:Ljava/lang/Object;

    .line 1322
    .line 1323
    iget-object v1, v1, Lrhw;->f:Landroid/view/View;

    .line 1324
    .line 1325
    if-ne v1, v0, :cond_24

    .line 1326
    .line 1327
    :goto_1a
    move v3, v4

    .line 1328
    goto :goto_1b

    .line 1329
    :cond_24
    const/4 v3, 0x0

    .line 1330
    :goto_1b
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1331
    .line 1332
    .line 1333
    move-result-object v0

    .line 1334
    :goto_1c
    return-object v0

    .line 1335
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
