.class public final Lqff;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# instance fields
.field private final synthetic $cid:I

.field private final a:Lslf;


# direct methods
.method public constructor <init>(Lslf;I)V
    .locals 0

    .line 1
    iput p2, p0, Lqff;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqff;->a:Lslf;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    .locals 32

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lqff;->$cid:I

    .line 6
    .line 7
    const-string v3, "source"

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, -0x1

    .line 11
    const/4 v6, 0x0

    .line 12
    if-eqz v2, :cond_36

    .line 13
    .line 14
    const-string v7, ""

    .line 15
    .line 16
    const-string v8, "build(...)"

    .line 17
    .line 18
    const-string v9, "of(...)"

    .line 19
    .line 20
    const/4 v10, 0x1

    .line 21
    if-eq v2, v10, :cond_1e

    .line 22
    .line 23
    const/4 v11, 0x2

    .line 24
    if-eq v2, v11, :cond_1b

    .line 25
    .line 26
    const/4 v11, 0x3

    .line 27
    if-eq v2, v11, :cond_13

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    iget-object v0, v0, Lqff;->a:Lslf;

    .line 35
    .line 36
    new-instance v11, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 37
    .line 38
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 39
    .line 40
    .line 41
    move-result v12

    .line 42
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 43
    .line 44
    .line 45
    move-result v13

    .line 46
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-gtz v2, :cond_1

    .line 51
    .line 52
    sget-object v0, Lxed;->a:Lwyx;

    .line 53
    .line 54
    invoke-static {v0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    if-ne v2, v10, :cond_3

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 65
    .line 66
    if-eqz v0, :cond_2

    .line 67
    .line 68
    new-array v2, v10, [Ljava/lang/Object;

    .line 69
    .line 70
    aput-object v0, v2, v6

    .line 71
    .line 72
    invoke-static {v2, v10}, Lxku;->y([Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    new-instance v0, Lxed;

    .line 76
    .line 77
    invoke-direct {v0, v2, v10}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_2
    sget-object v0, Lxed;->a:Lwyx;

    .line 82
    .line 83
    invoke-static {v0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_3
    new-instance v3, Lwys;

    .line 88
    .line 89
    invoke-direct {v3, v2}, Lwym;-><init>(I)V

    .line 90
    .line 91
    .line 92
    move v14, v6

    .line 93
    :goto_0
    if-ge v14, v2, :cond_5

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v15

    .line 99
    check-cast v15, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 100
    .line 101
    if-eqz v15, :cond_4

    .line 102
    .line 103
    invoke-virtual {v3, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    :cond_4
    add-int/lit8 v14, v14, 0x1

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_5
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-static {v0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    :goto_1
    move-object v14, v0

    .line 117
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    if-gtz v0, :cond_6

    .line 122
    .line 123
    sget-object v0, Lxed;->a:Lwyx;

    .line 124
    .line 125
    invoke-static {v0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    goto :goto_3

    .line 129
    :cond_6
    if-ne v0, v10, :cond_8

    .line 130
    .line 131
    sget-object v0, Landroid/text/TextUtils;->CHAR_SEQUENCE_CREATOR:Landroid/os/Parcelable$Creator;

    .line 132
    .line 133
    invoke-interface {v0, v1}, Landroid/os/Parcelable$Creator;->createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    check-cast v0, Ljava/lang/CharSequence;

    .line 138
    .line 139
    if-eqz v0, :cond_7

    .line 140
    .line 141
    move-object v7, v0

    .line 142
    :cond_7
    new-array v0, v10, [Ljava/lang/Object;

    .line 143
    .line 144
    aput-object v7, v0, v6

    .line 145
    .line 146
    invoke-static {v0, v10}, Lxku;->y([Ljava/lang/Object;I)V

    .line 147
    .line 148
    .line 149
    new-instance v2, Lxed;

    .line 150
    .line 151
    invoke-direct {v2, v0, v10}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    move-object v15, v2

    .line 155
    goto :goto_4

    .line 156
    :cond_8
    new-instance v2, Lwys;

    .line 157
    .line 158
    invoke-direct {v2, v0}, Lwym;-><init>(I)V

    .line 159
    .line 160
    .line 161
    move v3, v6

    .line 162
    :goto_2
    if-ge v3, v0, :cond_a

    .line 163
    .line 164
    sget-object v15, Landroid/text/TextUtils;->CHAR_SEQUENCE_CREATOR:Landroid/os/Parcelable$Creator;

    .line 165
    .line 166
    invoke-interface {v15, v1}, Landroid/os/Parcelable$Creator;->createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v15

    .line 170
    check-cast v15, Ljava/lang/CharSequence;

    .line 171
    .line 172
    if-nez v15, :cond_9

    .line 173
    .line 174
    move-object v15, v7

    .line 175
    :cond_9
    invoke-virtual {v2, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    add-int/lit8 v3, v3, 0x1

    .line 179
    .line 180
    goto :goto_2

    .line 181
    :cond_a
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    invoke-static {v0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    :goto_3
    move-object v15, v0

    .line 189
    :goto_4
    invoke-static {v1}, Lqev;->n(Landroid/os/Parcel;)[I

    .line 190
    .line 191
    .line 192
    move-result-object v16

    .line 193
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    if-gtz v0, :cond_b

    .line 198
    .line 199
    sget-object v0, Lxed;->a:Lwyx;

    .line 200
    .line 201
    invoke-static {v0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    goto :goto_6

    .line 205
    :cond_b
    if-ne v0, v10, :cond_c

    .line 206
    .line 207
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 208
    .line 209
    .line 210
    move-result v0

    .line 211
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    new-array v2, v10, [Ljava/lang/Object;

    .line 216
    .line 217
    aput-object v0, v2, v6

    .line 218
    .line 219
    invoke-static {v2, v10}, Lxku;->y([Ljava/lang/Object;I)V

    .line 220
    .line 221
    .line 222
    new-instance v0, Lxed;

    .line 223
    .line 224
    invoke-direct {v0, v2, v10}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 225
    .line 226
    .line 227
    goto :goto_6

    .line 228
    :cond_c
    new-instance v2, Lwys;

    .line 229
    .line 230
    invoke-direct {v2, v0}, Lwym;-><init>(I)V

    .line 231
    .line 232
    .line 233
    move v3, v6

    .line 234
    :goto_5
    if-ge v3, v0, :cond_d

    .line 235
    .line 236
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 237
    .line 238
    .line 239
    move-result v7

    .line 240
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 241
    .line 242
    .line 243
    move-result-object v7

    .line 244
    invoke-virtual {v2, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    add-int/lit8 v3, v3, 0x1

    .line 248
    .line 249
    goto :goto_5

    .line 250
    :cond_d
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    invoke-static {v0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 255
    .line 256
    .line 257
    :goto_6
    move-object/from16 v17, v0

    .line 258
    .line 259
    invoke-static {v1}, Lqev;->n(Landroid/os/Parcel;)[I

    .line 260
    .line 261
    .line 262
    move-result-object v18

    .line 263
    invoke-virtual {v1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v19

    .line 267
    invoke-virtual {v1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v20

    .line 271
    invoke-static {}, Lqgv;->values()[Lqgv;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    if-ne v2, v5, :cond_e

    .line 280
    .line 281
    move-object/from16 v21, v4

    .line 282
    .line 283
    goto :goto_7

    .line 284
    :cond_e
    aget-object v0, v0, v2

    .line 285
    .line 286
    move-object/from16 v21, v0

    .line 287
    .line 288
    :goto_7
    invoke-static {}, Lqgu;->values()[Lqgu;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 293
    .line 294
    .line 295
    move-result v2

    .line 296
    if-eq v2, v5, :cond_f

    .line 297
    .line 298
    aget-object v4, v0, v2

    .line 299
    .line 300
    :cond_f
    move-object/from16 v22, v4

    .line 301
    .line 302
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 303
    .line 304
    .line 305
    move-result v23

    .line 306
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 307
    .line 308
    .line 309
    move-result v24

    .line 310
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 311
    .line 312
    .line 313
    move-result v25

    .line 314
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 315
    .line 316
    .line 317
    move-result v0

    .line 318
    if-eqz v0, :cond_10

    .line 319
    .line 320
    move/from16 v26, v10

    .line 321
    .line 322
    goto :goto_8

    .line 323
    :cond_10
    move/from16 v26, v6

    .line 324
    .line 325
    :goto_8
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 326
    .line 327
    .line 328
    move-result v0

    .line 329
    if-eqz v0, :cond_11

    .line 330
    .line 331
    move/from16 v27, v10

    .line 332
    .line 333
    goto :goto_9

    .line 334
    :cond_11
    move/from16 v27, v6

    .line 335
    .line 336
    :goto_9
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 337
    .line 338
    .line 339
    move-result v0

    .line 340
    if-eqz v0, :cond_12

    .line 341
    .line 342
    move/from16 v28, v10

    .line 343
    .line 344
    goto :goto_a

    .line 345
    :cond_12
    move/from16 v28, v6

    .line 346
    .line 347
    :goto_a
    invoke-virtual {v1}, Landroid/os/Parcel;->readFloat()F

    .line 348
    .line 349
    .line 350
    move-result v29

    .line 351
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 352
    .line 353
    .line 354
    move-result v30

    .line 355
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 356
    .line 357
    .line 358
    move-result v31

    .line 359
    invoke-direct/range {v11 .. v31}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;-><init>(IILwyx;Lwyx;[ILwyx;[ILjava/lang/String;Ljava/lang/String;Lqgv;Lqgu;IIIZZZFII)V

    .line 360
    .line 361
    .line 362
    goto/16 :goto_1f

    .line 363
    .line 364
    :cond_13
    if-nez v1, :cond_14

    .line 365
    .line 366
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    :cond_14
    iget-object v0, v0, Lqff;->a:Lslf;

    .line 370
    .line 371
    new-instance v11, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 372
    .line 373
    if-nez v1, :cond_15

    .line 374
    .line 375
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 376
    .line 377
    .line 378
    :cond_15
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 379
    .line 380
    .line 381
    move-result v12

    .line 382
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 383
    .line 384
    .line 385
    move-result-object v2

    .line 386
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 387
    .line 388
    .line 389
    move-result v3

    .line 390
    if-ne v3, v5, :cond_16

    .line 391
    .line 392
    move-object v13, v4

    .line 393
    goto :goto_b

    .line 394
    :cond_16
    aget-object v2, v2, v3

    .line 395
    .line 396
    move-object v13, v2

    .line 397
    :goto_b
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 398
    .line 399
    .line 400
    move-result v2

    .line 401
    if-eqz v2, :cond_17

    .line 402
    .line 403
    move v14, v10

    .line 404
    goto :goto_c

    .line 405
    :cond_17
    move v14, v6

    .line 406
    :goto_c
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 407
    .line 408
    .line 409
    move-result v15

    .line 410
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 411
    .line 412
    .line 413
    move-result v2

    .line 414
    if-eqz v2, :cond_18

    .line 415
    .line 416
    move/from16 v16, v10

    .line 417
    .line 418
    goto :goto_d

    .line 419
    :cond_18
    move/from16 v16, v6

    .line 420
    .line 421
    :goto_d
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 422
    .line 423
    .line 424
    move-result v2

    .line 425
    if-eqz v2, :cond_19

    .line 426
    .line 427
    move/from16 v17, v10

    .line 428
    .line 429
    goto :goto_e

    .line 430
    :cond_19
    move/from16 v17, v6

    .line 431
    .line 432
    :goto_e
    invoke-static {}, Lqgh;->values()[Lqgh;

    .line 433
    .line 434
    .line 435
    move-result-object v2

    .line 436
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 437
    .line 438
    .line 439
    move-result v3

    .line 440
    if-eq v3, v5, :cond_1a

    .line 441
    .line 442
    aget-object v4, v2, v3

    .line 443
    .line 444
    :cond_1a
    move-object/from16 v18, v4

    .line 445
    .line 446
    new-instance v2, Lqfh;

    .line 447
    .line 448
    invoke-direct {v2, v0}, Lqfh;-><init>(Lslf;)V

    .line 449
    .line 450
    .line 451
    invoke-virtual {v2, v1}, Lqfh;->a(Landroid/os/Parcel;)Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 452
    .line 453
    .line 454
    move-result-object v19

    .line 455
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 456
    .line 457
    invoke-static {v1, v0}, Lvki;->bo(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    move-object/from16 v20, v0

    .line 462
    .line 463
    check-cast v20, [Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 464
    .line 465
    invoke-direct/range {v11 .. v20}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;-><init>(ILqgi;ZIZZLqgh;Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;)V

    .line 466
    .line 467
    .line 468
    goto/16 :goto_1f

    .line 469
    .line 470
    :cond_1b
    if-nez v1, :cond_1c

    .line 471
    .line 472
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 473
    .line 474
    .line 475
    :cond_1c
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 476
    .line 477
    .line 478
    move-result v2

    .line 479
    if-eq v2, v5, :cond_39

    .line 480
    .line 481
    new-array v3, v2, [J

    .line 482
    .line 483
    new-array v4, v2, [Lqfm;

    .line 484
    .line 485
    :goto_f
    if-ge v6, v2, :cond_1d

    .line 486
    .line 487
    invoke-virtual {v1}, Landroid/os/Parcel;->readLong()J

    .line 488
    .line 489
    .line 490
    move-result-wide v7

    .line 491
    aput-wide v7, v3, v6

    .line 492
    .line 493
    iget-object v5, v0, Lqff;->a:Lslf;

    .line 494
    .line 495
    invoke-static {v1, v5}, Lqev;->f(Landroid/os/Parcel;Lslf;)Lqfm;

    .line 496
    .line 497
    .line 498
    move-result-object v5

    .line 499
    aput-object v5, v4, v6

    .line 500
    .line 501
    add-int/lit8 v6, v6, 0x1

    .line 502
    .line 503
    goto :goto_f

    .line 504
    :cond_1d
    invoke-virtual {v1}, Landroid/os/Parcel;->readLong()J

    .line 505
    .line 506
    .line 507
    move-result-wide v0

    .line 508
    new-instance v2, Lqhc;

    .line 509
    .line 510
    invoke-direct {v2, v3, v4, v0, v1}, Lqhc;-><init>([J[Lqfm;J)V

    .line 511
    .line 512
    .line 513
    goto/16 :goto_21

    .line 514
    .line 515
    :cond_1e
    if-nez v1, :cond_1f

    .line 516
    .line 517
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    :cond_1f
    iget-object v0, v0, Lqff;->a:Lslf;

    .line 521
    .line 522
    new-instance v11, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 523
    .line 524
    invoke-static {}, Lqdz;->values()[Lqdz;

    .line 525
    .line 526
    .line 527
    move-result-object v2

    .line 528
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 529
    .line 530
    .line 531
    move-result v3

    .line 532
    if-eq v3, v5, :cond_20

    .line 533
    .line 534
    aget-object v4, v2, v3

    .line 535
    .line 536
    :cond_20
    if-nez v4, :cond_21

    .line 537
    .line 538
    sget-object v4, Lqdz;->a:Lqdz;

    .line 539
    .line 540
    :cond_21
    move-object v12, v4

    .line 541
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 542
    .line 543
    .line 544
    move-result v2

    .line 545
    if-gtz v2, :cond_22

    .line 546
    .line 547
    sget-object v0, Lxed;->a:Lwyx;

    .line 548
    .line 549
    invoke-static {v0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    goto :goto_11

    .line 553
    :cond_22
    if-ne v2, v10, :cond_24

    .line 554
    .line 555
    invoke-virtual {v0, v1}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 556
    .line 557
    .line 558
    move-result-object v0

    .line 559
    check-cast v0, Lqey;

    .line 560
    .line 561
    if-nez v0, :cond_23

    .line 562
    .line 563
    sget-object v0, Lqey;->a:Lqey;

    .line 564
    .line 565
    :cond_23
    new-array v2, v10, [Ljava/lang/Object;

    .line 566
    .line 567
    aput-object v0, v2, v6

    .line 568
    .line 569
    invoke-static {v2, v10}, Lxku;->y([Ljava/lang/Object;I)V

    .line 570
    .line 571
    .line 572
    new-instance v0, Lxed;

    .line 573
    .line 574
    invoke-direct {v0, v2, v10}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 575
    .line 576
    .line 577
    goto :goto_11

    .line 578
    :cond_24
    new-instance v3, Lwys;

    .line 579
    .line 580
    invoke-direct {v3, v2}, Lwym;-><init>(I)V

    .line 581
    .line 582
    .line 583
    move v4, v6

    .line 584
    :goto_10
    if-ge v4, v2, :cond_26

    .line 585
    .line 586
    invoke-virtual {v0, v1}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 587
    .line 588
    .line 589
    move-result-object v5

    .line 590
    check-cast v5, Lqey;

    .line 591
    .line 592
    if-nez v5, :cond_25

    .line 593
    .line 594
    sget-object v5, Lqey;->a:Lqey;

    .line 595
    .line 596
    :cond_25
    invoke-virtual {v3, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 597
    .line 598
    .line 599
    add-int/lit8 v4, v4, 0x1

    .line 600
    .line 601
    goto :goto_10

    .line 602
    :cond_26
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    invoke-static {v0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 607
    .line 608
    .line 609
    :goto_11
    move-object v13, v0

    .line 610
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 611
    .line 612
    .line 613
    move-result v0

    .line 614
    if-eqz v0, :cond_27

    .line 615
    .line 616
    move v14, v10

    .line 617
    goto :goto_12

    .line 618
    :cond_27
    move v14, v6

    .line 619
    :goto_12
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 620
    .line 621
    .line 622
    move-result v0

    .line 623
    if-eqz v0, :cond_28

    .line 624
    .line 625
    move v15, v10

    .line 626
    goto :goto_13

    .line 627
    :cond_28
    move v15, v6

    .line 628
    :goto_13
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    if-eqz v0, :cond_29

    .line 633
    .line 634
    move/from16 v17, v10

    .line 635
    .line 636
    goto :goto_14

    .line 637
    :cond_29
    move/from16 v17, v6

    .line 638
    .line 639
    :goto_14
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 640
    .line 641
    .line 642
    move-result v0

    .line 643
    if-eqz v0, :cond_2a

    .line 644
    .line 645
    move/from16 v18, v10

    .line 646
    .line 647
    goto :goto_15

    .line 648
    :cond_2a
    move/from16 v18, v6

    .line 649
    .line 650
    :goto_15
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 651
    .line 652
    .line 653
    move-result v0

    .line 654
    if-eqz v0, :cond_2b

    .line 655
    .line 656
    move/from16 v19, v10

    .line 657
    .line 658
    goto :goto_16

    .line 659
    :cond_2b
    move/from16 v19, v6

    .line 660
    .line 661
    :goto_16
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 662
    .line 663
    .line 664
    move-result v0

    .line 665
    if-eqz v0, :cond_2c

    .line 666
    .line 667
    move/from16 v25, v10

    .line 668
    .line 669
    goto :goto_17

    .line 670
    :cond_2c
    move/from16 v25, v6

    .line 671
    .line 672
    :goto_17
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 673
    .line 674
    .line 675
    move-result v16

    .line 676
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 677
    .line 678
    .line 679
    move-result v0

    .line 680
    if-gtz v0, :cond_2d

    .line 681
    .line 682
    sget-object v0, Lxed;->a:Lwyx;

    .line 683
    .line 684
    invoke-static {v0, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 685
    .line 686
    .line 687
    goto :goto_19

    .line 688
    :cond_2d
    if-ne v0, v10, :cond_2f

    .line 689
    .line 690
    invoke-virtual {v1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    if-eqz v0, :cond_2e

    .line 695
    .line 696
    move-object v7, v0

    .line 697
    :cond_2e
    new-array v0, v10, [Ljava/lang/Object;

    .line 698
    .line 699
    aput-object v7, v0, v6

    .line 700
    .line 701
    invoke-static {v0, v10}, Lxku;->y([Ljava/lang/Object;I)V

    .line 702
    .line 703
    .line 704
    new-instance v2, Lxed;

    .line 705
    .line 706
    invoke-direct {v2, v0, v10}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 707
    .line 708
    .line 709
    move-object/from16 v23, v2

    .line 710
    .line 711
    goto :goto_1a

    .line 712
    :cond_2f
    new-instance v2, Lwys;

    .line 713
    .line 714
    invoke-direct {v2, v0}, Lwym;-><init>(I)V

    .line 715
    .line 716
    .line 717
    move v3, v6

    .line 718
    :goto_18
    if-ge v3, v0, :cond_31

    .line 719
    .line 720
    invoke-virtual {v1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v4

    .line 724
    if-nez v4, :cond_30

    .line 725
    .line 726
    move-object v4, v7

    .line 727
    :cond_30
    invoke-virtual {v2, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 728
    .line 729
    .line 730
    add-int/lit8 v3, v3, 0x1

    .line 731
    .line 732
    goto :goto_18

    .line 733
    :cond_31
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    invoke-static {v0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 738
    .line 739
    .line 740
    :goto_19
    move-object/from16 v23, v0

    .line 741
    .line 742
    :goto_1a
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 743
    .line 744
    .line 745
    move-result v0

    .line 746
    if-gtz v0, :cond_32

    .line 747
    .line 748
    sget-object v0, Lnih;->b:[I

    .line 749
    .line 750
    goto :goto_1b

    .line 751
    :cond_32
    if-ne v0, v10, :cond_34

    .line 752
    .line 753
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 754
    .line 755
    .line 756
    move-result v0

    .line 757
    if-nez v0, :cond_33

    .line 758
    .line 759
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b:[I

    .line 760
    .line 761
    :goto_1b
    move-object/from16 v24, v0

    .line 762
    .line 763
    goto :goto_1e

    .line 764
    :cond_33
    new-array v2, v10, [I

    .line 765
    .line 766
    aput v0, v2, v6

    .line 767
    .line 768
    goto :goto_1d

    .line 769
    :cond_34
    new-array v2, v0, [I

    .line 770
    .line 771
    :goto_1c
    if-ge v6, v0, :cond_35

    .line 772
    .line 773
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 774
    .line 775
    .line 776
    move-result v3

    .line 777
    aput v3, v2, v6

    .line 778
    .line 779
    add-int/lit8 v6, v6, 0x1

    .line 780
    .line 781
    goto :goto_1c

    .line 782
    :cond_35
    :goto_1d
    move-object/from16 v24, v2

    .line 783
    .line 784
    :goto_1e
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 785
    .line 786
    .line 787
    move-result v20

    .line 788
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 789
    .line 790
    .line 791
    move-result v21

    .line 792
    invoke-virtual {v1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 793
    .line 794
    .line 795
    move-result-object v22

    .line 796
    invoke-direct/range {v11 .. v25}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;-><init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZ)V

    .line 797
    .line 798
    .line 799
    :goto_1f
    move-object v4, v11

    .line 800
    goto :goto_22

    .line 801
    :cond_36
    if-nez v1, :cond_37

    .line 802
    .line 803
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 804
    .line 805
    .line 806
    :cond_37
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 807
    .line 808
    .line 809
    move-result v2

    .line 810
    if-eq v2, v5, :cond_39

    .line 811
    .line 812
    new-array v3, v2, [J

    .line 813
    .line 814
    new-array v4, v2, [Lqfm;

    .line 815
    .line 816
    :goto_20
    if-ge v6, v2, :cond_38

    .line 817
    .line 818
    invoke-virtual {v1}, Landroid/os/Parcel;->readLong()J

    .line 819
    .line 820
    .line 821
    move-result-wide v7

    .line 822
    aput-wide v7, v3, v6

    .line 823
    .line 824
    iget-object v5, v0, Lqff;->a:Lslf;

    .line 825
    .line 826
    invoke-static {v1, v5}, Lqev;->f(Landroid/os/Parcel;Lslf;)Lqfm;

    .line 827
    .line 828
    .line 829
    move-result-object v5

    .line 830
    aput-object v5, v4, v6

    .line 831
    .line 832
    add-int/lit8 v6, v6, 0x1

    .line 833
    .line 834
    goto :goto_20

    .line 835
    :cond_38
    invoke-virtual {v1}, Landroid/os/Parcel;->readLong()J

    .line 836
    .line 837
    .line 838
    move-result-wide v0

    .line 839
    new-instance v2, Lqhc;

    .line 840
    .line 841
    invoke-direct {v2, v3, v4, v0, v1}, Lqhc;-><init>([J[Lqfm;J)V

    .line 842
    .line 843
    .line 844
    :goto_21
    move-object v4, v2

    .line 845
    :cond_39
    :goto_22
    return-object v4
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 1

    .line 1
    iget p0, p0, Lqff;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_2

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p0, v0, :cond_0

    .line 13
    .line 14
    new-array p0, p1, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 15
    .line 16
    return-object p0

    .line 17
    :cond_0
    new-array p0, p1, [Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 18
    .line 19
    return-object p0

    .line 20
    :cond_1
    new-array p0, p1, [Lqhc;

    .line 21
    .line 22
    return-object p0

    .line 23
    :cond_2
    new-array p0, p1, [Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 24
    .line 25
    return-object p0

    .line 26
    :cond_3
    new-array p0, p1, [Lqhc;

    .line 27
    .line 28
    return-object p0
.end method
