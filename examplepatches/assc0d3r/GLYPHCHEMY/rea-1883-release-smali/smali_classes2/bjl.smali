.class public Lbjl;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 37
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 0

    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lbev;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p0, Ljava/lang/ref/WeakReference;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p1, Lbev;->M:Lbet;

    .line 10
    .line 11
    invoke-static {p0}, Lbdu;->o(Ljava/lang/Object;)I

    .line 12
    .line 13
    .line 14
    iget-object p0, p1, Lbev;->N:Lbet;

    .line 15
    .line 16
    invoke-static {p0}, Lbdu;->o(Ljava/lang/Object;)I

    .line 17
    .line 18
    .line 19
    iget-object p0, p1, Lbev;->O:Lbet;

    .line 20
    .line 21
    invoke-static {p0}, Lbdu;->o(Ljava/lang/Object;)I

    .line 22
    .line 23
    .line 24
    iget-object p0, p1, Lbev;->P:Lbet;

    .line 25
    .line 26
    invoke-static {p0}, Lbdu;->o(Ljava/lang/Object;)I

    .line 27
    .line 28
    .line 29
    iget-object p0, p1, Lbev;->Q:Lbet;

    .line 30
    .line 31
    invoke-static {p0}, Lbdu;->o(Ljava/lang/Object;)I

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A(I)J
    .locals 2

    .line 1
    int-to-long v0, p0

    .line 2
    const/16 p0, 0x20

    .line 3
    .line 4
    shl-long/2addr v0, p0

    .line 5
    return-wide v0
.end method

.method public static B(FFFFLbch;)J
    .locals 20

    .line 1
    move-object/from16 v0, p4

    .line 2
    .line 3
    invoke-virtual {v0}, Lbch;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/high16 v2, 0x3f000000    # 0.5f

    .line 8
    .line 9
    const/high16 v3, 0x3f800000    # 1.0f

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v1, :cond_8

    .line 13
    .line 14
    cmpg-float v0, p3, v4

    .line 15
    .line 16
    if-gez v0, :cond_0

    .line 17
    .line 18
    move v0, v4

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move/from16 v0, p3

    .line 21
    .line 22
    :goto_0
    cmpl-float v1, v0, v3

    .line 23
    .line 24
    if-lez v1, :cond_1

    .line 25
    .line 26
    move v0, v3

    .line 27
    :cond_1
    const/high16 v1, 0x437f0000    # 255.0f

    .line 28
    .line 29
    mul-float/2addr v0, v1

    .line 30
    add-float/2addr v0, v2

    .line 31
    cmpg-float v5, p0, v4

    .line 32
    .line 33
    if-gez v5, :cond_2

    .line 34
    .line 35
    move v5, v4

    .line 36
    goto :goto_1

    .line 37
    :cond_2
    move/from16 v5, p0

    .line 38
    .line 39
    :goto_1
    cmpl-float v6, v5, v3

    .line 40
    .line 41
    if-lez v6, :cond_3

    .line 42
    .line 43
    move v5, v3

    .line 44
    :cond_3
    mul-float/2addr v5, v1

    .line 45
    add-float/2addr v5, v2

    .line 46
    float-to-int v5, v5

    .line 47
    shl-int/lit8 v5, v5, 0x10

    .line 48
    .line 49
    cmpg-float v6, p1, v4

    .line 50
    .line 51
    if-gez v6, :cond_4

    .line 52
    .line 53
    move v6, v4

    .line 54
    goto :goto_2

    .line 55
    :cond_4
    move/from16 v6, p1

    .line 56
    .line 57
    :goto_2
    cmpl-float v7, v6, v3

    .line 58
    .line 59
    if-lez v7, :cond_5

    .line 60
    .line 61
    move v6, v3

    .line 62
    :cond_5
    mul-float/2addr v6, v1

    .line 63
    add-float/2addr v6, v2

    .line 64
    cmpg-float v7, p2, v4

    .line 65
    .line 66
    if-ltz v7, :cond_6

    .line 67
    .line 68
    move/from16 v4, p2

    .line 69
    .line 70
    :cond_6
    cmpl-float v7, v4, v3

    .line 71
    .line 72
    if-gtz v7, :cond_7

    .line 73
    .line 74
    move v3, v4

    .line 75
    :cond_7
    float-to-int v4, v6

    .line 76
    float-to-int v0, v0

    .line 77
    mul-float/2addr v3, v1

    .line 78
    add-float/2addr v3, v2

    .line 79
    shl-int/lit8 v0, v0, 0x18

    .line 80
    .line 81
    or-int/2addr v0, v5

    .line 82
    shl-int/lit8 v4, v4, 0x8

    .line 83
    .line 84
    or-int/2addr v0, v4

    .line 85
    float-to-int v1, v3

    .line 86
    or-int/2addr v0, v1

    .line 87
    int-to-long v0, v0

    .line 88
    const/16 v2, 0x20

    .line 89
    .line 90
    shl-long/2addr v0, v2

    .line 91
    return-wide v0

    .line 92
    :cond_8
    iget-wide v5, v0, Lbch;->b:J

    .line 93
    .line 94
    iget v1, v0, Lbch;->c:I

    .line 95
    .line 96
    const/4 v5, -0x1

    .line 97
    if-ne v1, v5, :cond_9

    .line 98
    .line 99
    const-string v5, "Unknown color space, please use a color space in ColorSpaces"

    .line 100
    .line 101
    invoke-static {v5}, Lbbx;->a(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    :cond_9
    const/4 v5, 0x0

    .line 105
    invoke-virtual {v0, v5}, Lbch;->b(I)F

    .line 106
    .line 107
    .line 108
    move-result v6

    .line 109
    invoke-virtual {v0, v5}, Lbch;->a(I)F

    .line 110
    .line 111
    .line 112
    move-result v7

    .line 113
    cmpg-float v8, p0, v6

    .line 114
    .line 115
    if-ltz v8, :cond_a

    .line 116
    .line 117
    move/from16 v6, p0

    .line 118
    .line 119
    :cond_a
    cmpl-float v8, v6, v7

    .line 120
    .line 121
    if-gtz v8, :cond_b

    .line 122
    .line 123
    move v7, v6

    .line 124
    :cond_b
    invoke-static {v7}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 125
    .line 126
    .line 127
    move-result v6

    .line 128
    ushr-int/lit8 v7, v6, 0x1f

    .line 129
    .line 130
    ushr-int/lit8 v8, v6, 0x17

    .line 131
    .line 132
    shr-int/lit8 v9, v6, 0xd

    .line 133
    .line 134
    const v10, 0x7fffff

    .line 135
    .line 136
    .line 137
    and-int v11, v6, v10

    .line 138
    .line 139
    const/16 v12, 0xff

    .line 140
    .line 141
    and-int/2addr v8, v12

    .line 142
    shl-int/lit8 v7, v7, 0xf

    .line 143
    .line 144
    const/high16 v13, 0x800000

    .line 145
    .line 146
    const/16 v14, -0xa

    .line 147
    .line 148
    const/16 v15, 0x200

    .line 149
    .line 150
    const/16 v16, 0x31

    .line 151
    .line 152
    move/from16 v17, v2

    .line 153
    .line 154
    const/4 v2, 0x1

    .line 155
    move/from16 v18, v3

    .line 156
    .line 157
    const/16 v3, 0x1f

    .line 158
    .line 159
    if-ne v8, v12, :cond_d

    .line 160
    .line 161
    if-eqz v11, :cond_c

    .line 162
    .line 163
    move v6, v15

    .line 164
    goto :goto_3

    .line 165
    :cond_c
    move v6, v5

    .line 166
    :goto_3
    move v8, v3

    .line 167
    goto :goto_4

    .line 168
    :cond_d
    add-int/lit8 v8, v8, -0x70

    .line 169
    .line 170
    if-lt v8, v3, :cond_e

    .line 171
    .line 172
    move v6, v5

    .line 173
    move/from16 v8, v16

    .line 174
    .line 175
    goto :goto_4

    .line 176
    :cond_e
    if-gtz v8, :cond_11

    .line 177
    .line 178
    if-lt v8, v14, :cond_10

    .line 179
    .line 180
    or-int/2addr v11, v13

    .line 181
    rsub-int/lit8 v6, v8, 0x1

    .line 182
    .line 183
    shr-int/2addr v11, v6

    .line 184
    and-int/lit16 v6, v11, 0x1000

    .line 185
    .line 186
    if-eqz v6, :cond_f

    .line 187
    .line 188
    add-int/lit16 v11, v11, 0x2000

    .line 189
    .line 190
    :cond_f
    shr-int/lit8 v6, v11, 0xd

    .line 191
    .line 192
    move v8, v5

    .line 193
    goto :goto_4

    .line 194
    :cond_10
    move v6, v5

    .line 195
    move v8, v6

    .line 196
    goto :goto_4

    .line 197
    :cond_11
    and-int/lit16 v9, v9, 0x3ff

    .line 198
    .line 199
    and-int/lit16 v6, v6, 0x1000

    .line 200
    .line 201
    if-eqz v6, :cond_12

    .line 202
    .line 203
    shl-int/lit8 v8, v8, 0xa

    .line 204
    .line 205
    or-int/2addr v8, v9

    .line 206
    add-int/2addr v8, v2

    .line 207
    or-int/2addr v8, v7

    .line 208
    int-to-short v6, v8

    .line 209
    goto :goto_5

    .line 210
    :cond_12
    move v6, v9

    .line 211
    :goto_4
    shl-int/lit8 v8, v8, 0xa

    .line 212
    .line 213
    or-int/2addr v7, v8

    .line 214
    or-int/2addr v7, v6

    .line 215
    int-to-short v6, v7

    .line 216
    :goto_5
    invoke-virtual {v0, v2}, Lbch;->b(I)F

    .line 217
    .line 218
    .line 219
    move-result v7

    .line 220
    invoke-virtual {v0, v2}, Lbch;->a(I)F

    .line 221
    .line 222
    .line 223
    move-result v8

    .line 224
    cmpg-float v9, p1, v7

    .line 225
    .line 226
    if-ltz v9, :cond_13

    .line 227
    .line 228
    move/from16 v7, p1

    .line 229
    .line 230
    :cond_13
    cmpl-float v9, v7, v8

    .line 231
    .line 232
    if-gtz v9, :cond_14

    .line 233
    .line 234
    move v8, v7

    .line 235
    :cond_14
    invoke-static {v8}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 236
    .line 237
    .line 238
    move-result v7

    .line 239
    ushr-int/lit8 v8, v7, 0x1f

    .line 240
    .line 241
    shl-int/lit8 v8, v8, 0xf

    .line 242
    .line 243
    ushr-int/lit8 v9, v7, 0x17

    .line 244
    .line 245
    and-int/2addr v9, v12

    .line 246
    shr-int/lit8 v11, v7, 0xd

    .line 247
    .line 248
    and-int v19, v7, v10

    .line 249
    .line 250
    if-ne v9, v12, :cond_16

    .line 251
    .line 252
    if-eqz v19, :cond_15

    .line 253
    .line 254
    move v7, v15

    .line 255
    goto :goto_6

    .line 256
    :cond_15
    move v7, v5

    .line 257
    :goto_6
    move v9, v3

    .line 258
    goto :goto_7

    .line 259
    :cond_16
    add-int/lit8 v9, v9, -0x70

    .line 260
    .line 261
    if-lt v9, v3, :cond_17

    .line 262
    .line 263
    move v7, v5

    .line 264
    move/from16 v9, v16

    .line 265
    .line 266
    goto :goto_7

    .line 267
    :cond_17
    if-gtz v9, :cond_1a

    .line 268
    .line 269
    if-lt v9, v14, :cond_19

    .line 270
    .line 271
    or-int v19, v19, v13

    .line 272
    .line 273
    rsub-int/lit8 v7, v9, 0x1

    .line 274
    .line 275
    shr-int v7, v19, v7

    .line 276
    .line 277
    and-int/lit16 v9, v7, 0x1000

    .line 278
    .line 279
    if-eqz v9, :cond_18

    .line 280
    .line 281
    add-int/lit16 v7, v7, 0x2000

    .line 282
    .line 283
    :cond_18
    shr-int/lit8 v7, v7, 0xd

    .line 284
    .line 285
    move v9, v5

    .line 286
    goto :goto_7

    .line 287
    :cond_19
    move v7, v5

    .line 288
    move v9, v7

    .line 289
    goto :goto_7

    .line 290
    :cond_1a
    and-int/lit16 v11, v11, 0x3ff

    .line 291
    .line 292
    and-int/lit16 v7, v7, 0x1000

    .line 293
    .line 294
    if-eqz v7, :cond_1b

    .line 295
    .line 296
    shl-int/lit8 v9, v9, 0xa

    .line 297
    .line 298
    or-int/2addr v9, v11

    .line 299
    add-int/2addr v9, v2

    .line 300
    or-int/2addr v9, v8

    .line 301
    int-to-short v7, v9

    .line 302
    goto :goto_8

    .line 303
    :cond_1b
    move v7, v11

    .line 304
    :goto_7
    shl-int/lit8 v9, v9, 0xa

    .line 305
    .line 306
    or-int/2addr v8, v9

    .line 307
    or-int/2addr v8, v7

    .line 308
    int-to-short v7, v8

    .line 309
    :goto_8
    const/4 v8, 0x2

    .line 310
    invoke-virtual {v0, v8}, Lbch;->b(I)F

    .line 311
    .line 312
    .line 313
    move-result v8

    .line 314
    const/4 v9, 0x2

    .line 315
    invoke-virtual {v0, v9}, Lbch;->a(I)F

    .line 316
    .line 317
    .line 318
    move-result v0

    .line 319
    cmpg-float v9, p2, v8

    .line 320
    .line 321
    if-ltz v9, :cond_1c

    .line 322
    .line 323
    move/from16 v8, p2

    .line 324
    .line 325
    :cond_1c
    cmpl-float v9, v8, v0

    .line 326
    .line 327
    if-gtz v9, :cond_1d

    .line 328
    .line 329
    move v0, v8

    .line 330
    :cond_1d
    invoke-static {v0}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 331
    .line 332
    .line 333
    move-result v0

    .line 334
    ushr-int/lit8 v8, v0, 0x1f

    .line 335
    .line 336
    shl-int/lit8 v8, v8, 0xf

    .line 337
    .line 338
    ushr-int/lit8 v9, v0, 0x17

    .line 339
    .line 340
    and-int/2addr v9, v12

    .line 341
    shr-int/lit8 v11, v0, 0xd

    .line 342
    .line 343
    and-int/2addr v10, v0

    .line 344
    if-ne v9, v12, :cond_1f

    .line 345
    .line 346
    if-eqz v10, :cond_1e

    .line 347
    .line 348
    move v5, v15

    .line 349
    :cond_1e
    move v10, v5

    .line 350
    move v5, v3

    .line 351
    goto :goto_9

    .line 352
    :cond_1f
    add-int/lit8 v9, v9, -0x70

    .line 353
    .line 354
    if-lt v9, v3, :cond_20

    .line 355
    .line 356
    move v10, v5

    .line 357
    move/from16 v5, v16

    .line 358
    .line 359
    goto :goto_9

    .line 360
    :cond_20
    if-gtz v9, :cond_23

    .line 361
    .line 362
    if-lt v9, v14, :cond_22

    .line 363
    .line 364
    or-int/2addr v10, v13

    .line 365
    rsub-int/lit8 v0, v9, 0x1

    .line 366
    .line 367
    shr-int/2addr v10, v0

    .line 368
    and-int/lit16 v0, v10, 0x1000

    .line 369
    .line 370
    if-eqz v0, :cond_21

    .line 371
    .line 372
    add-int/lit16 v10, v10, 0x2000

    .line 373
    .line 374
    :cond_21
    shr-int/lit8 v10, v10, 0xd

    .line 375
    .line 376
    goto :goto_9

    .line 377
    :cond_22
    move v10, v5

    .line 378
    goto :goto_9

    .line 379
    :cond_23
    and-int/lit16 v5, v11, 0x3ff

    .line 380
    .line 381
    and-int/lit16 v0, v0, 0x1000

    .line 382
    .line 383
    if-eqz v0, :cond_24

    .line 384
    .line 385
    shl-int/lit8 v9, v9, 0xa

    .line 386
    .line 387
    or-int/2addr v9, v5

    .line 388
    add-int/2addr v9, v2

    .line 389
    or-int/2addr v9, v8

    .line 390
    int-to-short v0, v9

    .line 391
    goto :goto_a

    .line 392
    :cond_24
    move v10, v5

    .line 393
    move v5, v9

    .line 394
    :goto_9
    shl-int/lit8 v5, v5, 0xa

    .line 395
    .line 396
    or-int/2addr v8, v5

    .line 397
    or-int/2addr v8, v10

    .line 398
    int-to-short v0, v8

    .line 399
    :goto_a
    cmpg-float v2, p3, v4

    .line 400
    .line 401
    if-ltz v2, :cond_25

    .line 402
    .line 403
    move/from16 v4, p3

    .line 404
    .line 405
    :cond_25
    cmpl-float v2, v4, v18

    .line 406
    .line 407
    if-lez v2, :cond_26

    .line 408
    .line 409
    move/from16 v3, v18

    .line 410
    .line 411
    goto :goto_b

    .line 412
    :cond_26
    move v3, v4

    .line 413
    :goto_b
    const v2, 0x447fc000    # 1023.0f

    .line 414
    .line 415
    .line 416
    mul-float/2addr v3, v2

    .line 417
    add-float v3, v3, v17

    .line 418
    .line 419
    int-to-long v4, v6

    .line 420
    int-to-long v6, v7

    .line 421
    const-wide/32 v8, 0xffff

    .line 422
    .line 423
    .line 424
    and-long/2addr v4, v8

    .line 425
    and-long/2addr v6, v8

    .line 426
    const/16 v2, 0x30

    .line 427
    .line 428
    shl-long/2addr v4, v2

    .line 429
    const/16 v2, 0x20

    .line 430
    .line 431
    shl-long/2addr v6, v2

    .line 432
    int-to-long v10, v0

    .line 433
    and-long/2addr v10, v8

    .line 434
    const/16 v0, 0x10

    .line 435
    .line 436
    shl-long/2addr v10, v0

    .line 437
    int-to-long v0, v1

    .line 438
    float-to-int v2, v3

    .line 439
    int-to-long v2, v2

    .line 440
    const-wide/16 v8, 0x3ff

    .line 441
    .line 442
    and-long/2addr v2, v8

    .line 443
    or-long/2addr v4, v6

    .line 444
    or-long/2addr v4, v10

    .line 445
    const/4 v6, 0x6

    .line 446
    shl-long/2addr v2, v6

    .line 447
    or-long/2addr v4, v2

    .line 448
    const-wide/16 v2, 0x3f

    .line 449
    .line 450
    and-long/2addr v0, v2

    .line 451
    or-long/2addr v0, v4

    .line 452
    return-wide v0
.end method

.method public static C(FFFF)F
    .locals 23

    .line 1
    move/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    sub-float v3, v1, v2

    .line 8
    .line 9
    float-to-double v3, v3

    .line 10
    neg-float v5, v0

    .line 11
    float-to-double v5, v5

    .line 12
    const-wide/high16 v7, 0x4008000000000000L    # 3.0

    .line 13
    .line 14
    mul-double/2addr v3, v7

    .line 15
    add-double/2addr v5, v3

    .line 16
    move/from16 v3, p3

    .line 17
    .line 18
    float-to-double v3, v3

    .line 19
    add-double/2addr v5, v3

    .line 20
    const-wide/16 v3, 0x0

    .line 21
    .line 22
    add-double v9, v5, v3

    .line 23
    .line 24
    invoke-static {v9, v10}, Ljava/lang/Math;->abs(D)D

    .line 25
    .line 26
    .line 27
    move-result-wide v9

    .line 28
    const-wide v11, 0x3e7ad7f29abcaf48L    # 1.0E-7

    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    cmpg-double v9, v9, v11

    .line 34
    .line 35
    float-to-double v13, v0

    .line 36
    sub-float v0, v1, v0

    .line 37
    .line 38
    move-wide v15, v3

    .line 39
    float-to-double v3, v0

    .line 40
    mul-double/2addr v3, v7

    .line 41
    float-to-double v0, v1

    .line 42
    add-double/2addr v0, v0

    .line 43
    sub-double v0, v13, v0

    .line 44
    .line 45
    move-wide/from16 v17, v7

    .line 46
    .line 47
    float-to-double v7, v2

    .line 48
    add-double/2addr v0, v7

    .line 49
    mul-double v0, v0, v17

    .line 50
    .line 51
    const v2, 0x358cedba    # 1.05E-6f

    .line 52
    .line 53
    .line 54
    const/high16 v7, 0x7fc00000    # Float.NaN

    .line 55
    .line 56
    const/high16 v8, 0x3f800000    # 1.0f

    .line 57
    .line 58
    const/4 v10, 0x0

    .line 59
    if-gez v9, :cond_9

    .line 60
    .line 61
    add-double v5, v0, v15

    .line 62
    .line 63
    invoke-static {v5, v6}, Ljava/lang/Math;->abs(D)D

    .line 64
    .line 65
    .line 66
    move-result-wide v5

    .line 67
    cmpg-double v5, v5, v11

    .line 68
    .line 69
    if-gez v5, :cond_2

    .line 70
    .line 71
    add-double v0, v3, v15

    .line 72
    .line 73
    invoke-static {v0, v1}, Ljava/lang/Math;->abs(D)D

    .line 74
    .line 75
    .line 76
    move-result-wide v0

    .line 77
    cmpg-double v0, v0, v11

    .line 78
    .line 79
    if-ltz v0, :cond_21

    .line 80
    .line 81
    neg-double v0, v13

    .line 82
    div-double/2addr v0, v3

    .line 83
    double-to-float v0, v0

    .line 84
    cmpg-float v1, v0, v10

    .line 85
    .line 86
    if-ltz v1, :cond_0

    .line 87
    .line 88
    move v10, v0

    .line 89
    :cond_0
    cmpl-float v1, v10, v8

    .line 90
    .line 91
    if-gtz v1, :cond_1

    .line 92
    .line 93
    move v8, v10

    .line 94
    :cond_1
    sub-float v0, v8, v0

    .line 95
    .line 96
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    cmpl-float v0, v0, v2

    .line 101
    .line 102
    if-lez v0, :cond_20

    .line 103
    .line 104
    return v7

    .line 105
    :cond_2
    mul-double v5, v3, v3

    .line 106
    .line 107
    const-wide/high16 v11, 0x4010000000000000L    # 4.0

    .line 108
    .line 109
    mul-double/2addr v11, v0

    .line 110
    mul-double/2addr v11, v13

    .line 111
    add-double/2addr v0, v0

    .line 112
    sub-double/2addr v5, v11

    .line 113
    invoke-static {v5, v6}, Ljava/lang/Math;->sqrt(D)D

    .line 114
    .line 115
    .line 116
    move-result-wide v5

    .line 117
    sub-double v11, v5, v3

    .line 118
    .line 119
    div-double/2addr v11, v0

    .line 120
    double-to-float v9, v11

    .line 121
    cmpg-float v11, v9, v10

    .line 122
    .line 123
    if-gez v11, :cond_3

    .line 124
    .line 125
    move v11, v10

    .line 126
    goto :goto_0

    .line 127
    :cond_3
    move v11, v9

    .line 128
    :goto_0
    cmpl-float v12, v11, v8

    .line 129
    .line 130
    if-lez v12, :cond_4

    .line 131
    .line 132
    move v11, v8

    .line 133
    :cond_4
    sub-float v9, v11, v9

    .line 134
    .line 135
    invoke-static {v9}, Ljava/lang/Math;->abs(F)F

    .line 136
    .line 137
    .line 138
    move-result v9

    .line 139
    cmpl-float v9, v9, v2

    .line 140
    .line 141
    if-lez v9, :cond_5

    .line 142
    .line 143
    move v11, v7

    .line 144
    :cond_5
    invoke-static {v11}, Ljava/lang/Float;->isNaN(F)Z

    .line 145
    .line 146
    .line 147
    move-result v9

    .line 148
    if-nez v9, :cond_6

    .line 149
    .line 150
    move v7, v11

    .line 151
    return v7

    .line 152
    :cond_6
    neg-double v3, v3

    .line 153
    sub-double/2addr v3, v5

    .line 154
    div-double/2addr v3, v0

    .line 155
    double-to-float v0, v3

    .line 156
    cmpg-float v1, v0, v10

    .line 157
    .line 158
    if-ltz v1, :cond_7

    .line 159
    .line 160
    move v10, v0

    .line 161
    :cond_7
    cmpl-float v1, v10, v8

    .line 162
    .line 163
    if-gtz v1, :cond_8

    .line 164
    .line 165
    move v8, v10

    .line 166
    :cond_8
    sub-float v0, v8, v0

    .line 167
    .line 168
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    cmpl-float v0, v0, v2

    .line 173
    .line 174
    if-lez v0, :cond_20

    .line 175
    .line 176
    return v7

    .line 177
    :cond_9
    div-double/2addr v0, v5

    .line 178
    div-double/2addr v3, v5

    .line 179
    div-double/2addr v13, v5

    .line 180
    mul-double v5, v3, v17

    .line 181
    .line 182
    div-double v11, v0, v17

    .line 183
    .line 184
    mul-double v19, v0, v0

    .line 185
    .line 186
    sub-double v5, v5, v19

    .line 187
    .line 188
    add-double v19, v0, v0

    .line 189
    .line 190
    mul-double v19, v19, v0

    .line 191
    .line 192
    mul-double v19, v19, v0

    .line 193
    .line 194
    const-wide/high16 v21, 0x4022000000000000L    # 9.0

    .line 195
    .line 196
    mul-double v0, v0, v21

    .line 197
    .line 198
    mul-double/2addr v0, v3

    .line 199
    sub-double v19, v19, v0

    .line 200
    .line 201
    const-wide/high16 v0, 0x403b000000000000L    # 27.0

    .line 202
    .line 203
    mul-double/2addr v13, v0

    .line 204
    add-double v19, v19, v13

    .line 205
    .line 206
    div-double v5, v5, v21

    .line 207
    .line 208
    mul-double v0, v5, v5

    .line 209
    .line 210
    const-wide/high16 v3, 0x404b000000000000L    # 54.0

    .line 211
    .line 212
    div-double v3, v19, v3

    .line 213
    .line 214
    mul-double v13, v3, v3

    .line 215
    .line 216
    mul-double/2addr v0, v5

    .line 217
    add-double/2addr v13, v0

    .line 218
    cmpg-double v5, v13, v15

    .line 219
    .line 220
    if-gez v5, :cond_16

    .line 221
    .line 222
    neg-double v3, v3

    .line 223
    neg-double v0, v0

    .line 224
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 225
    .line 226
    .line 227
    move-result-wide v0

    .line 228
    div-double/2addr v3, v0

    .line 229
    const-wide/high16 v5, -0x4010000000000000L    # -1.0

    .line 230
    .line 231
    cmpg-double v9, v3, v5

    .line 232
    .line 233
    if-gez v9, :cond_a

    .line 234
    .line 235
    move-wide v3, v5

    .line 236
    :cond_a
    const-wide/high16 v5, 0x3ff0000000000000L    # 1.0

    .line 237
    .line 238
    cmpl-double v9, v3, v5

    .line 239
    .line 240
    if-lez v9, :cond_b

    .line 241
    .line 242
    move-wide v3, v5

    .line 243
    :cond_b
    double-to-float v0, v0

    .line 244
    invoke-static {v3, v4}, Ljava/lang/Math;->acos(D)D

    .line 245
    .line 246
    .line 247
    move-result-wide v3

    .line 248
    invoke-static {v0}, Lbbc;->m(F)F

    .line 249
    .line 250
    .line 251
    move-result v0

    .line 252
    add-float/2addr v0, v0

    .line 253
    div-double v5, v3, v17

    .line 254
    .line 255
    float-to-double v0, v0

    .line 256
    invoke-static {v5, v6}, Ljava/lang/Math;->cos(D)D

    .line 257
    .line 258
    .line 259
    move-result-wide v5

    .line 260
    mul-double/2addr v5, v0

    .line 261
    sub-double/2addr v5, v11

    .line 262
    double-to-float v5, v5

    .line 263
    cmpg-float v6, v5, v10

    .line 264
    .line 265
    if-gez v6, :cond_c

    .line 266
    .line 267
    move v6, v10

    .line 268
    goto :goto_1

    .line 269
    :cond_c
    move v6, v5

    .line 270
    :goto_1
    cmpl-float v9, v6, v8

    .line 271
    .line 272
    if-lez v9, :cond_d

    .line 273
    .line 274
    move v6, v8

    .line 275
    :cond_d
    sub-float v5, v6, v5

    .line 276
    .line 277
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 278
    .line 279
    .line 280
    move-result v5

    .line 281
    cmpl-float v5, v5, v2

    .line 282
    .line 283
    if-lez v5, :cond_e

    .line 284
    .line 285
    move v6, v7

    .line 286
    :cond_e
    invoke-static {v6}, Ljava/lang/Float;->isNaN(F)Z

    .line 287
    .line 288
    .line 289
    move-result v5

    .line 290
    if-eqz v5, :cond_12

    .line 291
    .line 292
    const-wide v5, 0x401921fb54442d18L    # 6.283185307179586

    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    add-double/2addr v5, v3

    .line 298
    div-double v5, v5, v17

    .line 299
    .line 300
    invoke-static {v5, v6}, Ljava/lang/Math;->cos(D)D

    .line 301
    .line 302
    .line 303
    move-result-wide v5

    .line 304
    mul-double/2addr v5, v0

    .line 305
    sub-double/2addr v5, v11

    .line 306
    double-to-float v5, v5

    .line 307
    cmpg-float v6, v5, v10

    .line 308
    .line 309
    if-gez v6, :cond_f

    .line 310
    .line 311
    move v6, v10

    .line 312
    goto :goto_2

    .line 313
    :cond_f
    move v6, v5

    .line 314
    :goto_2
    cmpl-float v9, v6, v8

    .line 315
    .line 316
    if-lez v9, :cond_10

    .line 317
    .line 318
    move v6, v8

    .line 319
    :cond_10
    sub-float v5, v6, v5

    .line 320
    .line 321
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 322
    .line 323
    .line 324
    move-result v5

    .line 325
    cmpl-float v5, v5, v2

    .line 326
    .line 327
    if-lez v5, :cond_11

    .line 328
    .line 329
    move v6, v7

    .line 330
    :cond_11
    invoke-static {v6}, Ljava/lang/Float;->isNaN(F)Z

    .line 331
    .line 332
    .line 333
    move-result v5

    .line 334
    if-nez v5, :cond_13

    .line 335
    .line 336
    :cond_12
    move v7, v6

    .line 337
    return v7

    .line 338
    :cond_13
    const-wide v5, 0x402921fb54442d18L    # 12.566370614359172

    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    add-double/2addr v3, v5

    .line 344
    div-double v3, v3, v17

    .line 345
    .line 346
    invoke-static {v3, v4}, Ljava/lang/Math;->cos(D)D

    .line 347
    .line 348
    .line 349
    move-result-wide v3

    .line 350
    mul-double/2addr v0, v3

    .line 351
    sub-double/2addr v0, v11

    .line 352
    double-to-float v0, v0

    .line 353
    cmpg-float v1, v0, v10

    .line 354
    .line 355
    if-ltz v1, :cond_14

    .line 356
    .line 357
    move v10, v0

    .line 358
    :cond_14
    cmpl-float v1, v10, v8

    .line 359
    .line 360
    if-gtz v1, :cond_15

    .line 361
    .line 362
    move v8, v10

    .line 363
    :cond_15
    sub-float v0, v8, v0

    .line 364
    .line 365
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 366
    .line 367
    .line 368
    move-result v0

    .line 369
    cmpl-float v0, v0, v2

    .line 370
    .line 371
    if-lez v0, :cond_20

    .line 372
    .line 373
    goto :goto_4

    .line 374
    :cond_16
    if-nez v5, :cond_1d

    .line 375
    .line 376
    double-to-float v0, v3

    .line 377
    invoke-static {v0}, Lbbc;->m(F)F

    .line 378
    .line 379
    .line 380
    move-result v0

    .line 381
    neg-float v0, v0

    .line 382
    double-to-float v1, v11

    .line 383
    add-float v3, v0, v0

    .line 384
    .line 385
    sub-float/2addr v3, v1

    .line 386
    cmpg-float v4, v3, v10

    .line 387
    .line 388
    if-gez v4, :cond_17

    .line 389
    .line 390
    move v4, v10

    .line 391
    goto :goto_3

    .line 392
    :cond_17
    move v4, v3

    .line 393
    :goto_3
    cmpl-float v5, v4, v8

    .line 394
    .line 395
    if-lez v5, :cond_18

    .line 396
    .line 397
    move v4, v8

    .line 398
    :cond_18
    sub-float v3, v4, v3

    .line 399
    .line 400
    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    .line 401
    .line 402
    .line 403
    move-result v3

    .line 404
    cmpl-float v3, v3, v2

    .line 405
    .line 406
    if-lez v3, :cond_19

    .line 407
    .line 408
    move v4, v7

    .line 409
    :cond_19
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 410
    .line 411
    .line 412
    move-result v3

    .line 413
    if-nez v3, :cond_1a

    .line 414
    .line 415
    move v7, v4

    .line 416
    goto :goto_4

    .line 417
    :cond_1a
    neg-float v0, v0

    .line 418
    sub-float/2addr v0, v1

    .line 419
    cmpg-float v1, v0, v10

    .line 420
    .line 421
    if-ltz v1, :cond_1b

    .line 422
    .line 423
    move v10, v0

    .line 424
    :cond_1b
    cmpl-float v1, v10, v8

    .line 425
    .line 426
    if-gtz v1, :cond_1c

    .line 427
    .line 428
    move v8, v10

    .line 429
    :cond_1c
    sub-float v0, v8, v0

    .line 430
    .line 431
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 432
    .line 433
    .line 434
    move-result v0

    .line 435
    cmpl-float v0, v0, v2

    .line 436
    .line 437
    if-lez v0, :cond_20

    .line 438
    .line 439
    goto :goto_4

    .line 440
    :cond_1d
    neg-double v0, v3

    .line 441
    invoke-static {v13, v14}, Ljava/lang/Math;->sqrt(D)D

    .line 442
    .line 443
    .line 444
    move-result-wide v5

    .line 445
    add-double/2addr v0, v5

    .line 446
    add-double/2addr v3, v5

    .line 447
    double-to-float v3, v3

    .line 448
    double-to-float v0, v0

    .line 449
    invoke-static {v0}, Lbbc;->m(F)F

    .line 450
    .line 451
    .line 452
    move-result v0

    .line 453
    invoke-static {v3}, Lbbc;->m(F)F

    .line 454
    .line 455
    .line 456
    move-result v1

    .line 457
    sub-float/2addr v0, v1

    .line 458
    float-to-double v0, v0

    .line 459
    sub-double/2addr v0, v11

    .line 460
    double-to-float v0, v0

    .line 461
    cmpg-float v1, v0, v10

    .line 462
    .line 463
    if-ltz v1, :cond_1e

    .line 464
    .line 465
    move v10, v0

    .line 466
    :cond_1e
    cmpl-float v1, v10, v8

    .line 467
    .line 468
    if-gtz v1, :cond_1f

    .line 469
    .line 470
    move v8, v10

    .line 471
    :cond_1f
    sub-float v0, v8, v0

    .line 472
    .line 473
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 474
    .line 475
    .line 476
    move-result v0

    .line 477
    cmpl-float v0, v0, v2

    .line 478
    .line 479
    if-gtz v0, :cond_21

    .line 480
    .line 481
    :cond_20
    move v7, v8

    .line 482
    :cond_21
    :goto_4
    return v7
.end method

.method public static D(Lbcb;)F
    .locals 3

    .line 1
    iget v0, p0, Lbcb;->b:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, -0x1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x2

    .line 7
    if-eq v0, v1, :cond_2

    .line 8
    .line 9
    const/4 v1, 0x4

    .line 10
    if-eq v0, v2, :cond_1

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_1

    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 v2, 0x6

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    move v2, v1

    .line 22
    :cond_2
    :goto_0
    iget-object p0, p0, Lbcb;->a:[F

    .line 23
    .line 24
    aget p0, p0, v2

    .line 25
    .line 26
    return p0
.end method

.method public static E(F[FI)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v1, p0, v0

    .line 3
    .line 4
    if-ltz v1, :cond_0

    .line 5
    .line 6
    move v0, p0

    .line 7
    :cond_0
    const/high16 v1, 0x3f800000    # 1.0f

    .line 8
    .line 9
    cmpl-float v2, v0, v1

    .line 10
    .line 11
    if-lez v2, :cond_1

    .line 12
    .line 13
    move v0, v1

    .line 14
    :cond_1
    sub-float p0, v0, p0

    .line 15
    .line 16
    invoke-static {p0}, Ljava/lang/Math;->abs(F)F

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    const v1, 0x358cedba    # 1.05E-6f

    .line 21
    .line 22
    .line 23
    cmpl-float p0, p0, v1

    .line 24
    .line 25
    if-lez p0, :cond_2

    .line 26
    .line 27
    const/high16 v0, 0x7fc00000    # Float.NaN

    .line 28
    .line 29
    :cond_2
    aput v0, p1, p2

    .line 30
    .line 31
    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_3

    .line 36
    .line 37
    const/4 p0, 0x0

    .line 38
    goto :goto_0

    .line 39
    :cond_3
    const/4 p0, 0x1

    .line 40
    :goto_0
    return p0
.end method

.method public static F(FFF[F)I
    .locals 10

    .line 1
    float-to-double v0, p1

    .line 2
    float-to-double p0, p0

    .line 3
    add-double v2, v0, v0

    .line 4
    .line 5
    sub-double v4, p0, v2

    .line 6
    .line 7
    float-to-double v6, p2

    .line 8
    add-double/2addr v4, v6

    .line 9
    const-wide/16 v8, 0x0

    .line 10
    .line 11
    cmpg-double p2, v4, v8

    .line 12
    .line 13
    const/4 v8, 0x0

    .line 14
    if-nez p2, :cond_0

    .line 15
    .line 16
    cmpg-double p0, v0, v6

    .line 17
    .line 18
    if-eqz p0, :cond_3

    .line 19
    .line 20
    sub-double p0, v2, v6

    .line 21
    .line 22
    add-double/2addr v6, v6

    .line 23
    sub-double/2addr v2, v6

    .line 24
    div-double/2addr p0, v2

    .line 25
    double-to-float p0, p0

    .line 26
    invoke-static {p0, p3, v8}, Lbjl;->E(F[FI)I

    .line 27
    .line 28
    .line 29
    move-result v8

    .line 30
    goto :goto_1

    .line 31
    :cond_0
    mul-double v2, v0, v0

    .line 32
    .line 33
    mul-double/2addr v6, p0

    .line 34
    sub-double/2addr v2, v6

    .line 35
    invoke-static {v2, v3}, Ljava/lang/Math;->sqrt(D)D

    .line 36
    .line 37
    .line 38
    move-result-wide v2

    .line 39
    neg-double v2, v2

    .line 40
    neg-double p0, p0

    .line 41
    add-double/2addr p0, v0

    .line 42
    add-double v0, v2, p0

    .line 43
    .line 44
    neg-double v0, v0

    .line 45
    div-double/2addr v0, v4

    .line 46
    double-to-float p2, v0

    .line 47
    invoke-static {p2, p3, v8}, Lbjl;->E(F[FI)I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    sub-double/2addr v2, p0

    .line 52
    div-double/2addr v2, v4

    .line 53
    double-to-float p0, v2

    .line 54
    invoke-static {p0, p3, p2}, Lbjl;->E(F[FI)I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    add-int/2addr p2, p0

    .line 59
    const/4 p0, 0x1

    .line 60
    if-le p2, p0, :cond_2

    .line 61
    .line 62
    aget p1, p3, v8

    .line 63
    .line 64
    aget v0, p3, p0

    .line 65
    .line 66
    cmpl-float v1, p1, v0

    .line 67
    .line 68
    if-lez v1, :cond_1

    .line 69
    .line 70
    aput v0, p3, v8

    .line 71
    .line 72
    aput p1, p3, p0

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_1
    cmpg-float p1, p1, v0

    .line 76
    .line 77
    if-nez p1, :cond_2

    .line 78
    .line 79
    move v8, p0

    .line 80
    goto :goto_1

    .line 81
    :cond_2
    :goto_0
    move v8, p2

    .line 82
    :cond_3
    :goto_1
    return v8
.end method

.method public static G(Ljava/lang/String;)V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    throw v0
.end method

.method public static H(Ljava/lang/String;)V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    throw v0
.end method

.method public static I()V
    .locals 2

    .line 1
    new-instance v0, Ljava/util/NoSuchElementException;

    .line 2
    .line 3
    const-string v1, "FloatList is empty."

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw v0
.end method

.method public static s(Lbiq;Landroid/view/View;[F)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "CustomSupport"

    .line 6
    .line 7
    const-string v3, " on View \""

    .line 8
    .line 9
    const-string v4, "unable to interpolate strings "

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    iget-object v6, v0, Lbiq;->b:Ljava/lang/String;

    .line 16
    .line 17
    const-string v7, "set"

    .line 18
    .line 19
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v7

    .line 23
    :try_start_0
    iget v0, v0, Lbiq;->h:I

    .line 24
    .line 25
    add-int/lit8 v9, v0, -0x1

    .line 26
    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    const/4 v0, 0x3

    .line 30
    const/4 v10, 0x2

    .line 31
    const-wide v11, 0x3fdd1745d1745d17L    # 0.45454545454545453

    .line 32
    .line 33
    .line 34
    .line 35
    .line 36
    const/high16 v13, 0x437f0000    # 255.0f

    .line 37
    .line 38
    const/4 v14, 0x1

    .line 39
    const/4 v15, 0x0

    .line 40
    packed-switch v9, :pswitch_data_0

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :pswitch_0
    new-array v0, v14, [Ljava/lang/Class;

    .line 45
    .line 46
    sget-object v4, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 47
    .line 48
    aput-object v4, v0, v15

    .line 49
    .line 50
    invoke-virtual {v5, v7, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    aget v4, p2, v15

    .line 55
    .line 56
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    new-array v5, v14, [Ljava/lang/Object;

    .line 61
    .line 62
    aput-object v4, v5, v15

    .line 63
    .line 64
    invoke-virtual {v0, v1, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_1
    new-array v0, v14, [Ljava/lang/Class;

    .line 69
    .line 70
    sget-object v4, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 71
    .line 72
    aput-object v4, v0, v15

    .line 73
    .line 74
    invoke-virtual {v5, v7, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    aget v4, p2, v15

    .line 79
    .line 80
    const/high16 v5, 0x3f000000    # 0.5f

    .line 81
    .line 82
    cmpl-float v4, v4, v5

    .line 83
    .line 84
    if-lez v4, :cond_0

    .line 85
    .line 86
    move v4, v14

    .line 87
    goto :goto_0

    .line 88
    :cond_0
    move v4, v15

    .line 89
    :goto_0
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    new-array v5, v14, [Ljava/lang/Object;

    .line 94
    .line 95
    aput-object v4, v5, v15

    .line 96
    .line 97
    invoke-virtual {v0, v1, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :pswitch_2
    new-instance v0, Ljava/lang/RuntimeException;

    .line 102
    .line 103
    new-instance v5, Ljava/lang/StringBuilder;

    .line 104
    .line 105
    invoke-direct {v5, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    invoke-direct {v0, v4}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    throw v0

    .line 119
    :pswitch_3
    new-array v4, v14, [Ljava/lang/Class;

    .line 120
    .line 121
    const-class v6, Landroid/graphics/drawable/Drawable;

    .line 122
    .line 123
    aput-object v6, v4, v15

    .line 124
    .line 125
    invoke-virtual {v5, v7, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    aget v5, p2, v15

    .line 130
    .line 131
    float-to-double v5, v5

    .line 132
    invoke-static {v5, v6, v11, v12}, Ljava/lang/Math;->pow(DD)D

    .line 133
    .line 134
    .line 135
    move-result-wide v5

    .line 136
    double-to-float v5, v5

    .line 137
    mul-float/2addr v5, v13

    .line 138
    aget v6, p2, v14

    .line 139
    .line 140
    float-to-double v8, v6

    .line 141
    invoke-static {v8, v9, v11, v12}, Ljava/lang/Math;->pow(DD)D

    .line 142
    .line 143
    .line 144
    move-result-wide v8

    .line 145
    double-to-float v6, v8

    .line 146
    mul-float/2addr v6, v13

    .line 147
    aget v8, p2, v10

    .line 148
    .line 149
    float-to-double v8, v8

    .line 150
    invoke-static {v8, v9, v11, v12}, Ljava/lang/Math;->pow(DD)D

    .line 151
    .line 152
    .line 153
    move-result-wide v8

    .line 154
    double-to-float v8, v8

    .line 155
    mul-float/2addr v8, v13

    .line 156
    aget v0, p2, v0

    .line 157
    .line 158
    mul-float/2addr v0, v13

    .line 159
    float-to-int v0, v0

    .line 160
    float-to-int v8, v8

    .line 161
    float-to-int v6, v6

    .line 162
    float-to-int v5, v5

    .line 163
    shr-int/lit8 v9, v0, 0x1f

    .line 164
    .line 165
    shr-int/lit8 v10, v8, 0x1f

    .line 166
    .line 167
    shr-int/lit8 v11, v6, 0x1f

    .line 168
    .line 169
    shr-int/lit8 v12, v5, 0x1f

    .line 170
    .line 171
    not-int v9, v9

    .line 172
    not-int v10, v10

    .line 173
    not-int v11, v11

    .line 174
    not-int v12, v12

    .line 175
    and-int/2addr v0, v9

    .line 176
    and-int/2addr v6, v11

    .line 177
    and-int/2addr v5, v12

    .line 178
    add-int/lit16 v0, v0, -0xff

    .line 179
    .line 180
    add-int/lit16 v6, v6, -0xff

    .line 181
    .line 182
    add-int/lit16 v5, v5, -0xff

    .line 183
    .line 184
    shr-int/lit8 v9, v0, 0x1f

    .line 185
    .line 186
    shr-int/lit8 v11, v6, 0x1f

    .line 187
    .line 188
    shr-int/lit8 v12, v5, 0x1f

    .line 189
    .line 190
    and-int/2addr v0, v9

    .line 191
    and-int/2addr v6, v11

    .line 192
    and-int/2addr v5, v12

    .line 193
    add-int/lit16 v0, v0, 0xff

    .line 194
    .line 195
    add-int/lit16 v6, v6, 0xff

    .line 196
    .line 197
    add-int/lit16 v5, v5, 0xff

    .line 198
    .line 199
    shl-int/lit8 v0, v0, 0x18

    .line 200
    .line 201
    shl-int/lit8 v5, v5, 0x10

    .line 202
    .line 203
    shl-int/lit8 v6, v6, 0x8

    .line 204
    .line 205
    new-instance v9, Landroid/graphics/drawable/ColorDrawable;

    .line 206
    .line 207
    invoke-direct {v9}, Landroid/graphics/drawable/ColorDrawable;-><init>()V

    .line 208
    .line 209
    .line 210
    and-int/2addr v8, v10

    .line 211
    add-int/lit16 v8, v8, -0xff

    .line 212
    .line 213
    shr-int/lit8 v10, v8, 0x1f

    .line 214
    .line 215
    and-int/2addr v8, v10

    .line 216
    add-int/lit16 v8, v8, 0xff

    .line 217
    .line 218
    or-int/2addr v0, v5

    .line 219
    or-int/2addr v0, v6

    .line 220
    or-int/2addr v0, v8

    .line 221
    invoke-virtual {v9, v0}, Landroid/graphics/drawable/ColorDrawable;->setColor(I)V

    .line 222
    .line 223
    .line 224
    new-array v0, v14, [Ljava/lang/Object;

    .line 225
    .line 226
    aput-object v9, v0, v15

    .line 227
    .line 228
    invoke-virtual {v4, v1, v0}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_4
    new-array v4, v14, [Ljava/lang/Class;

    .line 233
    .line 234
    sget-object v6, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 235
    .line 236
    aput-object v6, v4, v15

    .line 237
    .line 238
    invoke-virtual {v5, v7, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 239
    .line 240
    .line 241
    move-result-object v4

    .line 242
    aget v5, p2, v15

    .line 243
    .line 244
    float-to-double v5, v5

    .line 245
    invoke-static {v5, v6, v11, v12}, Ljava/lang/Math;->pow(DD)D

    .line 246
    .line 247
    .line 248
    move-result-wide v5

    .line 249
    double-to-float v5, v5

    .line 250
    mul-float/2addr v5, v13

    .line 251
    aget v6, p2, v14

    .line 252
    .line 253
    float-to-double v8, v6

    .line 254
    invoke-static {v8, v9, v11, v12}, Ljava/lang/Math;->pow(DD)D

    .line 255
    .line 256
    .line 257
    move-result-wide v8

    .line 258
    double-to-float v6, v8

    .line 259
    mul-float/2addr v6, v13

    .line 260
    aget v8, p2, v10

    .line 261
    .line 262
    float-to-double v8, v8

    .line 263
    invoke-static {v8, v9, v11, v12}, Ljava/lang/Math;->pow(DD)D

    .line 264
    .line 265
    .line 266
    move-result-wide v8

    .line 267
    double-to-float v8, v8

    .line 268
    mul-float/2addr v8, v13

    .line 269
    aget v0, p2, v0

    .line 270
    .line 271
    mul-float/2addr v0, v13

    .line 272
    float-to-int v0, v0

    .line 273
    float-to-int v8, v8

    .line 274
    float-to-int v6, v6

    .line 275
    float-to-int v5, v5

    .line 276
    shr-int/lit8 v9, v0, 0x1f

    .line 277
    .line 278
    shr-int/lit8 v10, v8, 0x1f

    .line 279
    .line 280
    shr-int/lit8 v11, v6, 0x1f

    .line 281
    .line 282
    shr-int/lit8 v12, v5, 0x1f

    .line 283
    .line 284
    not-int v9, v9

    .line 285
    not-int v10, v10

    .line 286
    not-int v11, v11

    .line 287
    not-int v12, v12

    .line 288
    and-int/2addr v0, v9

    .line 289
    and-int/2addr v6, v11

    .line 290
    and-int/2addr v5, v12

    .line 291
    add-int/lit16 v0, v0, -0xff

    .line 292
    .line 293
    add-int/lit16 v6, v6, -0xff

    .line 294
    .line 295
    add-int/lit16 v5, v5, -0xff

    .line 296
    .line 297
    shr-int/lit8 v9, v0, 0x1f

    .line 298
    .line 299
    shr-int/lit8 v11, v6, 0x1f

    .line 300
    .line 301
    shr-int/lit8 v12, v5, 0x1f

    .line 302
    .line 303
    and-int/2addr v0, v9

    .line 304
    and-int/2addr v6, v11

    .line 305
    and-int/2addr v5, v12

    .line 306
    add-int/lit16 v0, v0, 0xff

    .line 307
    .line 308
    add-int/lit16 v6, v6, 0xff

    .line 309
    .line 310
    add-int/lit16 v5, v5, 0xff

    .line 311
    .line 312
    shl-int/lit8 v0, v0, 0x18

    .line 313
    .line 314
    shl-int/lit8 v5, v5, 0x10

    .line 315
    .line 316
    shl-int/lit8 v6, v6, 0x8

    .line 317
    .line 318
    and-int/2addr v8, v10

    .line 319
    add-int/lit16 v8, v8, -0xff

    .line 320
    .line 321
    shr-int/lit8 v9, v8, 0x1f

    .line 322
    .line 323
    and-int/2addr v8, v9

    .line 324
    add-int/lit16 v8, v8, 0xff

    .line 325
    .line 326
    or-int/2addr v0, v5

    .line 327
    or-int/2addr v0, v6

    .line 328
    or-int/2addr v0, v8

    .line 329
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    new-array v5, v14, [Ljava/lang/Object;

    .line 334
    .line 335
    aput-object v0, v5, v15

    .line 336
    .line 337
    invoke-virtual {v4, v1, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    return-void

    .line 341
    :pswitch_5
    new-array v0, v14, [Ljava/lang/Class;

    .line 342
    .line 343
    sget-object v4, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 344
    .line 345
    aput-object v4, v0, v15

    .line 346
    .line 347
    invoke-virtual {v5, v7, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    aget v4, p2, v15

    .line 352
    .line 353
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 354
    .line 355
    .line 356
    move-result-object v4

    .line 357
    new-array v5, v14, [Ljava/lang/Object;

    .line 358
    .line 359
    aput-object v4, v5, v15

    .line 360
    .line 361
    invoke-virtual {v0, v1, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    return-void

    .line 365
    :pswitch_6
    new-array v0, v14, [Ljava/lang/Class;

    .line 366
    .line 367
    sget-object v4, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 368
    .line 369
    aput-object v4, v0, v15

    .line 370
    .line 371
    invoke-virtual {v5, v7, v0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    aget v4, p2, v15

    .line 376
    .line 377
    float-to-int v4, v4

    .line 378
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 379
    .line 380
    .line 381
    move-result-object v4

    .line 382
    new-array v5, v14, [Ljava/lang/Object;

    .line 383
    .line 384
    aput-object v4, v5, v15

    .line 385
    .line 386
    invoke-virtual {v0, v1, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    goto :goto_1

    .line 390
    :cond_1
    const/4 v0, 0x0

    .line 391
    throw v0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_0

    .line 392
    :catch_0
    move-exception v0

    .line 393
    new-instance v4, Ljava/lang/StringBuilder;

    .line 394
    .line 395
    const-string v5, "Cannot invoke method "

    .line 396
    .line 397
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 398
    .line 399
    .line 400
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 401
    .line 402
    .line 403
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 404
    .line 405
    .line 406
    invoke-static {v1}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 411
    .line 412
    .line 413
    const/16 v1, 0x22

    .line 414
    .line 415
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 416
    .line 417
    .line 418
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 419
    .line 420
    .line 421
    move-result-object v1

    .line 422
    invoke-static {v2, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 423
    .line 424
    .line 425
    goto :goto_1

    .line 426
    :catch_1
    move-exception v0

    .line 427
    new-instance v4, Ljava/lang/StringBuilder;

    .line 428
    .line 429
    const-string v5, "Cannot access method "

    .line 430
    .line 431
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 435
    .line 436
    .line 437
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 438
    .line 439
    .line 440
    invoke-static {v1}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 445
    .line 446
    .line 447
    const/16 v1, 0x22

    .line 448
    .line 449
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 450
    .line 451
    .line 452
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 453
    .line 454
    .line 455
    move-result-object v1

    .line 456
    invoke-static {v2, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 457
    .line 458
    .line 459
    goto :goto_1

    .line 460
    :catch_2
    move-exception v0

    .line 461
    new-instance v4, Ljava/lang/StringBuilder;

    .line 462
    .line 463
    const-string v5, "No method "

    .line 464
    .line 465
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 469
    .line 470
    .line 471
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 472
    .line 473
    .line 474
    invoke-static {v1}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object v1

    .line 478
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 479
    .line 480
    .line 481
    const/16 v1, 0x22

    .line 482
    .line 483
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 484
    .line 485
    .line 486
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 487
    .line 488
    .line 489
    move-result-object v1

    .line 490
    invoke-static {v2, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 491
    .line 492
    .line 493
    :goto_1
    return-void

    .line 494
    nop

    .line 495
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

.method public static t(I)I
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    if-gt p0, v0, :cond_0

    .line 3
    .line 4
    const/16 p0, 0x8

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    shl-int/lit8 p0, p0, 0x1

    .line 8
    .line 9
    :goto_0
    return p0
.end method

.method public static u(I)Landroid/graphics/Shader$TileMode;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    sget-object p0, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method public static v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lbev;->aL:I

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iget v0, p0, Lbev;->aM:I

    .line 7
    .line 8
    :goto_0
    const/4 v1, -0x1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eq v0, v1, :cond_4

    .line 11
    .line 12
    if-eqz p3, :cond_1

    .line 13
    .line 14
    iget v3, p3, Lbfq;->c:I

    .line 15
    .line 16
    if-eq v0, v3, :cond_4

    .line 17
    .line 18
    :cond_1
    move v3, v2

    .line 19
    :goto_1
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-ge v3, v4, :cond_5

    .line 24
    .line 25
    invoke-virtual {p2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    check-cast v4, Lbfq;

    .line 30
    .line 31
    iget v5, v4, Lbfq;->c:I

    .line 32
    .line 33
    if-ne v5, v0, :cond_3

    .line 34
    .line 35
    if-eqz p3, :cond_2

    .line 36
    .line 37
    invoke-virtual {p3, p1, v4}, Lbfq;->c(ILbfq;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p2, p3}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    :cond_2
    move-object p3, v4

    .line 44
    goto :goto_2

    .line 45
    :cond_3
    add-int/lit8 v3, v3, 0x1

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_4
    if-ne v0, v1, :cond_11

    .line 49
    .line 50
    :cond_5
    :goto_2
    if-nez p3, :cond_d

    .line 51
    .line 52
    instance-of v0, p0, Lbez;

    .line 53
    .line 54
    if-eqz v0, :cond_b

    .line 55
    .line 56
    move-object v0, p0

    .line 57
    check-cast v0, Lbez;

    .line 58
    .line 59
    move v3, v2

    .line 60
    :goto_3
    iget v4, v0, Lbez;->aO:I

    .line 61
    .line 62
    if-ge v3, v4, :cond_8

    .line 63
    .line 64
    iget-object v4, v0, Lbez;->aN:[Lbev;

    .line 65
    .line 66
    aget-object v4, v4, v3

    .line 67
    .line 68
    if-nez p1, :cond_6

    .line 69
    .line 70
    iget v4, v4, Lbev;->aL:I

    .line 71
    .line 72
    if-eq v4, v1, :cond_7

    .line 73
    .line 74
    goto :goto_4

    .line 75
    :cond_6
    iget v4, v4, Lbev;->aM:I

    .line 76
    .line 77
    if-ne v4, v1, :cond_9

    .line 78
    .line 79
    :cond_7
    add-int/lit8 v3, v3, 0x1

    .line 80
    .line 81
    goto :goto_3

    .line 82
    :cond_8
    move v4, v1

    .line 83
    :cond_9
    :goto_4
    if-eq v4, v1, :cond_b

    .line 84
    .line 85
    move v0, v2

    .line 86
    :goto_5
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-ge v0, v1, :cond_b

    .line 91
    .line 92
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    check-cast v1, Lbfq;

    .line 97
    .line 98
    iget v3, v1, Lbfq;->c:I

    .line 99
    .line 100
    if-ne v3, v4, :cond_a

    .line 101
    .line 102
    move-object p3, v1

    .line 103
    goto :goto_6

    .line 104
    :cond_a
    add-int/lit8 v0, v0, 0x1

    .line 105
    .line 106
    goto :goto_5

    .line 107
    :cond_b
    :goto_6
    if-nez p3, :cond_c

    .line 108
    .line 109
    new-instance p3, Lbfq;

    .line 110
    .line 111
    invoke-direct {p3, p1}, Lbfq;-><init>(I)V

    .line 112
    .line 113
    .line 114
    :cond_c
    invoke-virtual {p2, p3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    :cond_d
    invoke-virtual {p3, p0}, Lbfq;->d(Lbev;)Z

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    if-eqz v0, :cond_11

    .line 122
    .line 123
    instance-of v0, p0, Lbey;

    .line 124
    .line 125
    const/4 v1, 0x1

    .line 126
    if-eqz v0, :cond_f

    .line 127
    .line 128
    move-object v0, p0

    .line 129
    check-cast v0, Lbey;

    .line 130
    .line 131
    iget-object v3, v0, Lbey;->aN:Lbet;

    .line 132
    .line 133
    iget v0, v0, Lbey;->aO:I

    .line 134
    .line 135
    if-nez v0, :cond_e

    .line 136
    .line 137
    move v0, v1

    .line 138
    goto :goto_7

    .line 139
    :cond_e
    move v0, v2

    .line 140
    :goto_7
    invoke-virtual {v3, v0, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 141
    .line 142
    .line 143
    :cond_f
    if-nez p1, :cond_10

    .line 144
    .line 145
    iget v0, p3, Lbfq;->c:I

    .line 146
    .line 147
    iput v0, p0, Lbev;->aL:I

    .line 148
    .line 149
    iget-object v0, p0, Lbev;->M:Lbet;

    .line 150
    .line 151
    invoke-virtual {v0, v2, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 152
    .line 153
    .line 154
    iget-object v0, p0, Lbev;->O:Lbet;

    .line 155
    .line 156
    invoke-virtual {v0, v2, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 157
    .line 158
    .line 159
    goto :goto_8

    .line 160
    :cond_10
    iget v0, p3, Lbfq;->c:I

    .line 161
    .line 162
    iput v0, p0, Lbev;->aM:I

    .line 163
    .line 164
    iget-object v0, p0, Lbev;->N:Lbet;

    .line 165
    .line 166
    invoke-virtual {v0, v1, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 167
    .line 168
    .line 169
    iget-object v0, p0, Lbev;->Q:Lbet;

    .line 170
    .line 171
    invoke-virtual {v0, v1, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 172
    .line 173
    .line 174
    iget-object v0, p0, Lbev;->P:Lbet;

    .line 175
    .line 176
    invoke-virtual {v0, v1, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 177
    .line 178
    .line 179
    :goto_8
    iget-object p0, p0, Lbev;->T:Lbet;

    .line 180
    .line 181
    invoke-virtual {p0, p1, p2, p3}, Lbet;->d(ILjava/util/ArrayList;Lbfq;)V

    .line 182
    .line 183
    .line 184
    :cond_11
    return-object p3
.end method

.method public static w(Ljava/util/ArrayList;I)Lbfq;
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    if-ge v1, v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    check-cast v2, Lbfq;

    .line 13
    .line 14
    iget v3, v2, Lbfq;->c:I

    .line 15
    .line 16
    if-eq p1, v3, :cond_1

    .line 17
    .line 18
    add-int/lit8 v1, v1, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v2, 0x0

    .line 22
    :cond_1
    return-object v2
.end method

.method public static x(Lbeu;Lbeu;Lbeu;Lbeu;)Z
    .locals 5

    .line 1
    sget-object v0, Lbeu;->a:Lbeu;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eq p2, v0, :cond_1

    .line 6
    .line 7
    sget-object v3, Lbeu;->b:Lbeu;

    .line 8
    .line 9
    if-eq p2, v3, :cond_1

    .line 10
    .line 11
    sget-object v4, Lbeu;->d:Lbeu;

    .line 12
    .line 13
    if-ne p2, v4, :cond_0

    .line 14
    .line 15
    if-ne p0, v3, :cond_1

    .line 16
    .line 17
    :cond_0
    move p0, v1

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    move p0, v2

    .line 20
    :goto_0
    if-eq p3, v0, :cond_3

    .line 21
    .line 22
    sget-object p2, Lbeu;->b:Lbeu;

    .line 23
    .line 24
    if-eq p3, p2, :cond_3

    .line 25
    .line 26
    sget-object v0, Lbeu;->d:Lbeu;

    .line 27
    .line 28
    if-ne p3, v0, :cond_2

    .line 29
    .line 30
    if-ne p1, p2, :cond_3

    .line 31
    .line 32
    :cond_2
    move p1, v1

    .line 33
    goto :goto_1

    .line 34
    :cond_3
    move p1, v2

    .line 35
    :goto_1
    if-nez p0, :cond_4

    .line 36
    .line 37
    if-eqz p1, :cond_5

    .line 38
    .line 39
    :cond_4
    move v1, v2

    .line 40
    :cond_5
    return v1
.end method

.method public static y(Lbew;Lbdu;Ljava/util/ArrayList;I)V
    .locals 38

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v10, p2

    if-nez p3, :cond_0

    .line 1
    iget v2, v0, Lbew;->aP:I

    .line 2
    iget-object v3, v0, Lbew;->aS:[Lbes;

    const/4 v15, 0x0

    goto :goto_0

    .line 3
    :cond_0
    iget v2, v0, Lbew;->aQ:I

    .line 4
    iget-object v3, v0, Lbew;->aR:[Lbes;

    const/4 v15, 0x2

    :goto_0
    move v13, v2

    move-object v14, v3

    const/4 v2, 0x0

    :goto_1
    if-ge v2, v13, :cond_6e

    .line 5
    aget-object v3, v14, v2

    iget-boolean v4, v3, Lbes;->t:Z

    const/16 v6, 0x8

    const/16 v16, 0x0

    if-nez v4, :cond_18

    iget v4, v3, Lbes;->o:I

    shl-int/lit8 v8, v4, 0x1

    iget-object v9, v3, Lbes;->a:Lbev;

    move-object v5, v9

    move-object v12, v5

    const/16 v17, 0x0

    const/16 v18, 0x0

    :goto_2
    if-nez v17, :cond_13

    add-int/lit8 v17, v8, 0x1

    const/16 v20, 0x1

    iget v7, v3, Lbes;->i:I

    add-int/lit8 v7, v7, 0x1

    iput v7, v3, Lbes;->i:I

    iget-object v7, v5, Lbev;->aI:[Lbev;

    .line 6
    aput-object v16, v7, v4

    iget-object v7, v5, Lbev;->aH:[Lbev;

    .line 7
    aput-object v16, v7, v4

    iget v7, v5, Lbev;->ap:I

    if-eq v7, v6, :cond_e

    iget v7, v3, Lbes;->l:I

    add-int/lit8 v7, v7, 0x1

    iput v7, v3, Lbes;->l:I

    .line 8
    invoke-virtual {v5, v4}, Lbev;->n(I)Lbeu;

    move-result-object v7

    sget-object v6, Lbeu;->c:Lbeu;

    if-eq v7, v6, :cond_2

    iget v7, v3, Lbes;->m:I

    if-nez v4, :cond_1

    invoke-virtual {v5}, Lbev;->k()I

    move-result v21

    move/from16 v22, v21

    const/16 v21, 0x0

    goto :goto_3

    .line 9
    :cond_1
    invoke-virtual {v5}, Lbev;->i()I

    move-result v21

    move/from16 v22, v21

    move/from16 v21, v20

    :goto_3
    add-int v7, v7, v22

    .line 10
    iput v7, v3, Lbes;->m:I

    goto :goto_4

    :cond_2
    move/from16 v21, v4

    :goto_4
    iget v7, v3, Lbes;->m:I

    iget-object v11, v5, Lbev;->U:[Lbet;

    .line 11
    aget-object v23, v11, v8

    invoke-virtual/range {v23 .. v23}, Lbet;->b()I

    move-result v23

    add-int v7, v7, v23

    iput v7, v3, Lbes;->m:I

    .line 12
    aget-object v23, v11, v17

    invoke-virtual/range {v23 .. v23}, Lbet;->b()I

    move-result v23

    add-int v7, v7, v23

    iput v7, v3, Lbes;->m:I

    iget v7, v3, Lbes;->n:I

    .line 13
    aget-object v23, v11, v8

    invoke-virtual/range {v23 .. v23}, Lbet;->b()I

    move-result v23

    add-int v7, v7, v23

    iput v7, v3, Lbes;->n:I

    .line 14
    aget-object v11, v11, v17

    invoke-virtual {v11}, Lbet;->b()I

    move-result v11

    add-int/2addr v7, v11

    iput v7, v3, Lbes;->n:I

    iget-object v7, v3, Lbes;->b:Lbev;

    if-nez v7, :cond_3

    iput-object v5, v3, Lbes;->b:Lbev;

    :cond_3
    iput-object v5, v3, Lbes;->d:Lbev;

    iget-object v7, v5, Lbev;->X:[Lbeu;

    .line 15
    aget-object v7, v7, v21

    if-ne v7, v6, :cond_c

    iget-object v11, v5, Lbev;->u:[I

    aget v11, v11, v21

    move/from16 v23, v2

    const/4 v2, 0x3

    if-eqz v11, :cond_4

    if-eq v11, v2, :cond_4

    const/4 v2, 0x2

    if-ne v11, v2, :cond_d

    const/4 v11, 0x2

    :cond_4
    iget v2, v3, Lbes;->j:I

    add-int/lit8 v2, v2, 0x1

    iput v2, v3, Lbes;->j:I

    iget-object v2, v5, Lbev;->aG:[F

    .line 16
    aget v2, v2, v21

    cmpl-float v25, v2, v18

    if-lez v25, :cond_5

    move/from16 v25, v2

    iget v2, v3, Lbes;->k:F

    add-float v2, v2, v25

    iput v2, v3, Lbes;->k:F

    goto :goto_5

    :cond_5
    move/from16 v25, v2

    :goto_5
    iget v2, v5, Lbev;->ap:I

    move/from16 v26, v4

    const/16 v4, 0x8

    if-eq v2, v4, :cond_9

    if-ne v7, v6, :cond_9

    if-eqz v11, :cond_6

    const/4 v2, 0x3

    if-ne v11, v2, :cond_9

    :cond_6
    cmpg-float v2, v25, v18

    if-gez v2, :cond_7

    move/from16 v2, v20

    iput-boolean v2, v3, Lbes;->q:Z

    goto :goto_6

    :cond_7
    move/from16 v2, v20

    .line 17
    iput-boolean v2, v3, Lbes;->r:Z

    .line 18
    :goto_6
    iget-object v2, v3, Lbes;->h:Ljava/util/ArrayList;

    if-nez v2, :cond_8

    new-instance v2, Ljava/util/ArrayList;

    .line 19
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    iput-object v2, v3, Lbes;->h:Ljava/util/ArrayList;

    :cond_8
    iget-object v2, v3, Lbes;->h:Ljava/util/ArrayList;

    .line 20
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_9
    iget-object v2, v3, Lbes;->f:Lbev;

    if-nez v2, :cond_a

    iput-object v5, v3, Lbes;->f:Lbev;

    :cond_a
    iget-object v2, v3, Lbes;->g:Lbev;

    if-eqz v2, :cond_b

    iget-object v2, v2, Lbev;->aH:[Lbev;

    .line 21
    aput-object v5, v2, v21

    :cond_b
    iput-object v5, v3, Lbes;->g:Lbev;

    goto :goto_7

    :cond_c
    move/from16 v23, v2

    :cond_d
    move/from16 v26, v4

    goto :goto_7

    :cond_e
    move/from16 v23, v2

    move/from16 v26, v4

    move/from16 v21, v26

    :goto_7
    if-eq v12, v5, :cond_f

    iget-object v2, v12, Lbev;->aI:[Lbev;

    .line 22
    aput-object v5, v2, v21

    :cond_f
    iget-object v2, v5, Lbev;->U:[Lbet;

    .line 23
    aget-object v2, v2, v17

    iget-object v2, v2, Lbet;->e:Lbet;

    if-eqz v2, :cond_10

    iget-object v2, v2, Lbet;->d:Lbev;

    iget-object v4, v2, Lbev;->U:[Lbet;

    .line 24
    aget-object v4, v4, v8

    iget-object v4, v4, Lbet;->e:Lbet;

    if-eqz v4, :cond_10

    iget-object v4, v4, Lbet;->d:Lbev;

    if-eq v4, v5, :cond_11

    :cond_10
    move-object/from16 v2, v16

    :cond_11
    if-eqz v2, :cond_12

    const/16 v17, 0x0

    goto :goto_8

    :cond_12
    move-object v2, v5

    const/16 v17, 0x1

    :goto_8
    move-object v12, v5

    move/from16 v4, v26

    const/16 v6, 0x8

    move-object v5, v2

    move/from16 v2, v23

    goto/16 :goto_2

    :cond_13
    move/from16 v23, v2

    move/from16 v26, v4

    iget-object v2, v3, Lbes;->b:Lbev;

    if-eqz v2, :cond_14

    iget v4, v3, Lbes;->m:I

    iget-object v2, v2, Lbev;->U:[Lbet;

    .line 25
    aget-object v2, v2, v8

    invoke-virtual {v2}, Lbet;->b()I

    move-result v2

    sub-int/2addr v4, v2

    iput v4, v3, Lbes;->m:I

    :cond_14
    iget-object v2, v3, Lbes;->d:Lbev;

    if-eqz v2, :cond_15

    add-int/lit8 v8, v8, 0x1

    iget v4, v3, Lbes;->m:I

    iget-object v2, v2, Lbev;->U:[Lbet;

    .line 26
    aget-object v2, v2, v8

    invoke-virtual {v2}, Lbet;->b()I

    move-result v2

    sub-int/2addr v4, v2

    iput v4, v3, Lbes;->m:I

    :cond_15
    iput-object v5, v3, Lbes;->c:Lbev;

    if-nez v26, :cond_16

    iget-boolean v2, v3, Lbes;->p:Z

    if-eqz v2, :cond_16

    iget-object v2, v3, Lbes;->c:Lbev;

    iput-object v2, v3, Lbes;->e:Lbev;

    goto :goto_9

    .line 27
    :cond_16
    iput-object v9, v3, Lbes;->e:Lbev;

    .line 28
    :goto_9
    iget-boolean v2, v3, Lbes;->r:Z

    if-eqz v2, :cond_17

    iget-boolean v2, v3, Lbes;->q:Z

    if-eqz v2, :cond_17

    const/4 v2, 0x1

    goto :goto_a

    :cond_17
    const/4 v2, 0x0

    :goto_a
    iput-boolean v2, v3, Lbes;->s:Z

    goto :goto_b

    :cond_18
    move/from16 v23, v2

    const/16 v18, 0x0

    :goto_b
    const/4 v2, 0x1

    iput-boolean v2, v3, Lbes;->t:Z

    if-eqz v10, :cond_19

    .line 29
    iget-object v2, v3, Lbes;->a:Lbev;

    invoke-virtual {v10, v2}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_19

    move/from16 v29, v13

    move-object/from16 v33, v14

    move/from16 v31, v15

    goto/16 :goto_3d

    .line 30
    :cond_19
    iget-object v11, v3, Lbes;->a:Lbev;

    .line 31
    iget-object v12, v3, Lbes;->c:Lbev;

    .line 32
    iget-object v2, v3, Lbes;->b:Lbev;

    .line 33
    iget-object v4, v3, Lbes;->d:Lbev;

    .line 34
    iget-object v5, v3, Lbes;->e:Lbev;

    .line 35
    iget v6, v3, Lbes;->k:F

    .line 36
    iget-object v7, v3, Lbes;->f:Lbev;

    .line 37
    iget-object v7, v3, Lbes;->g:Lbev;

    .line 38
    iget-object v7, v0, Lbew;->X:[Lbeu;

    aget-object v7, v7, p3

    sget-object v8, Lbeu;->b:Lbeu;

    if-nez p3, :cond_1d

    .line 39
    iget v9, v5, Lbev;->aC:I

    if-nez v9, :cond_1a

    const/16 v20, 0x1

    goto :goto_c

    :cond_1a
    const/16 v20, 0x0

    :goto_c
    move/from16 v17, v6

    const/4 v6, 0x1

    if-ne v9, v6, :cond_1b

    move/from16 v21, v6

    goto :goto_d

    :cond_1b
    const/16 v21, 0x0

    :goto_d
    const/4 v6, 0x2

    if-ne v9, v6, :cond_1c

    const/4 v9, 0x1

    goto :goto_e

    :cond_1c
    const/4 v9, 0x0

    :goto_e
    move-object v6, v11

    move/from16 v22, v20

    goto :goto_12

    :cond_1d
    move/from16 v17, v6

    .line 40
    iget v9, v5, Lbev;->aD:I

    if-nez v9, :cond_1e

    const/16 v22, 0x1

    goto :goto_f

    :cond_1e
    const/16 v22, 0x0

    :goto_f
    const/4 v6, 0x1

    if-ne v9, v6, :cond_1f

    const/16 v21, 0x1

    goto :goto_10

    :cond_1f
    const/16 v21, 0x0

    :goto_10
    const/4 v6, 0x2

    if-ne v9, v6, :cond_20

    const/4 v9, 0x1

    goto :goto_11

    :cond_20
    const/4 v9, 0x0

    :goto_11
    move-object v6, v11

    :goto_12
    move/from16 v24, v21

    const/16 v21, 0x0

    :goto_13
    if-nez v21, :cond_2e

    add-int/lit8 v21, v15, 0x1

    .line 41
    iget-object v10, v6, Lbev;->U:[Lbet;

    move-object/from16 v28, v10

    .line 42
    aget-object v10, v28, v15

    move/from16 v29, v13

    const/4 v13, 0x1

    if-eq v13, v9, :cond_21

    const/16 v27, 0x4

    goto :goto_14

    :cond_21
    const/16 v27, 0x1

    .line 43
    :goto_14
    invoke-virtual {v10}, Lbet;->b()I

    move-result v13

    move/from16 v30, v9

    iget-object v9, v6, Lbev;->X:[Lbeu;

    .line 44
    aget-object v9, v9, p3

    move/from16 v31, v13

    sget-object v13, Lbeu;->c:Lbeu;

    if-ne v9, v13, :cond_22

    iget-object v9, v6, Lbev;->u:[I

    aget v9, v9, p3

    if-nez v9, :cond_22

    const/16 v32, 0x1

    goto :goto_15

    :cond_22
    const/16 v32, 0x0

    .line 45
    :goto_15
    iget-object v9, v10, Lbet;->e:Lbet;

    if-eqz v9, :cond_23

    if-eq v6, v11, :cond_23

    invoke-virtual {v9}, Lbet;->b()I

    move-result v33

    add-int v31, v31, v33

    :cond_23
    move-object/from16 v33, v14

    move/from16 v14, v31

    if-eqz v30, :cond_24

    if-eq v6, v11, :cond_24

    if-eq v6, v2, :cond_24

    const/16 v27, 0x8

    :cond_24
    if-eqz v9, :cond_28

    if-ne v6, v2, :cond_25

    move/from16 v31, v15

    .line 46
    iget-object v15, v10, Lbet;->h:Lbdx;

    iget-object v9, v9, Lbet;->h:Lbdx;

    move-object/from16 v34, v5

    const/4 v5, 0x6

    invoke-virtual {v1, v15, v9, v14, v5}, Lbdu;->g(Lbdx;Lbdx;II)V

    goto :goto_16

    :cond_25
    move-object/from16 v34, v5

    move/from16 v31, v15

    .line 47
    iget-object v5, v10, Lbet;->h:Lbdx;

    iget-object v9, v9, Lbet;->h:Lbdx;

    const/16 v15, 0x8

    invoke-virtual {v1, v5, v9, v14, v15}, Lbdu;->g(Lbdx;Lbdx;II)V

    :goto_16
    if-eqz v32, :cond_26

    if-nez v30, :cond_26

    const/16 v27, 0x5

    :cond_26
    if-ne v6, v2, :cond_27

    if-eqz v30, :cond_27

    .line 48
    iget-object v5, v6, Lbev;->W:[Z

    .line 49
    aget-boolean v5, v5, p3

    if-eqz v5, :cond_27

    const/4 v5, 0x5

    goto :goto_17

    :cond_27
    move/from16 v5, v27

    .line 50
    :goto_17
    iget-object v9, v10, Lbet;->h:Lbdx;

    iget-object v10, v10, Lbet;->e:Lbet;

    iget-object v10, v10, Lbet;->h:Lbdx;

    invoke-virtual {v1, v9, v10, v14, v5}, Lbdu;->m(Lbdx;Lbdx;II)V

    goto :goto_18

    :cond_28
    move-object/from16 v34, v5

    move/from16 v31, v15

    :goto_18
    if-ne v7, v8, :cond_2a

    iget v5, v6, Lbev;->ap:I

    const/16 v15, 0x8

    if-eq v5, v15, :cond_29

    iget-object v5, v6, Lbev;->X:[Lbeu;

    .line 51
    aget-object v5, v5, p3

    if-ne v5, v13, :cond_29

    .line 52
    aget-object v5, v28, v21

    iget-object v5, v5, Lbet;->h:Lbdx;

    aget-object v9, v28, v31

    iget-object v9, v9, Lbet;->h:Lbdx;

    const/4 v10, 0x5

    const/4 v13, 0x0

    invoke-virtual {v1, v5, v9, v13, v10}, Lbdu;->g(Lbdx;Lbdx;II)V

    goto :goto_19

    :cond_29
    const/4 v13, 0x0

    .line 53
    :goto_19
    aget-object v5, v28, v31

    iget-object v5, v5, Lbet;->h:Lbdx;

    iget-object v9, v0, Lbew;->U:[Lbet;

    aget-object v9, v9, v31

    iget-object v9, v9, Lbet;->h:Lbdx;

    const/16 v15, 0x8

    invoke-virtual {v1, v5, v9, v13, v15}, Lbdu;->g(Lbdx;Lbdx;II)V

    .line 54
    :cond_2a
    aget-object v5, v28, v21

    iget-object v5, v5, Lbet;->e:Lbet;

    if-eqz v5, :cond_2b

    iget-object v5, v5, Lbet;->d:Lbev;

    iget-object v9, v5, Lbev;->U:[Lbet;

    .line 55
    aget-object v9, v9, v31

    iget-object v9, v9, Lbet;->e:Lbet;

    if-eqz v9, :cond_2b

    iget-object v9, v9, Lbet;->d:Lbev;

    if-eq v9, v6, :cond_2c

    :cond_2b
    move-object/from16 v5, v16

    :cond_2c
    if-eqz v5, :cond_2d

    move-object v6, v5

    const/16 v21, 0x0

    goto :goto_1a

    :cond_2d
    const/16 v21, 0x1

    :goto_1a
    move/from16 v13, v29

    move/from16 v9, v30

    move/from16 v15, v31

    move-object/from16 v14, v33

    move-object/from16 v5, v34

    goto/16 :goto_13

    :cond_2e
    move-object/from16 v34, v5

    move/from16 v30, v9

    move/from16 v29, v13

    move-object/from16 v33, v14

    move/from16 v31, v15

    if-eqz v4, :cond_31

    add-int/lit8 v15, v31, 0x1

    .line 56
    iget-object v5, v12, Lbev;->U:[Lbet;

    aget-object v6, v5, v15

    iget-object v6, v6, Lbet;->e:Lbet;

    if-eqz v6, :cond_31

    iget-object v6, v4, Lbev;->U:[Lbet;

    .line 57
    aget-object v6, v6, v15

    iget-object v9, v4, Lbev;->X:[Lbeu;

    .line 58
    aget-object v9, v9, p3

    sget-object v10, Lbeu;->c:Lbeu;

    if-ne v9, v10, :cond_2f

    iget-object v9, v4, Lbev;->u:[I

    aget v9, v9, p3

    if-nez v9, :cond_2f

    if-nez v30, :cond_2f

    .line 59
    iget-object v9, v6, Lbet;->e:Lbet;

    iget-object v10, v9, Lbet;->d:Lbev;

    if-ne v10, v0, :cond_2f

    .line 60
    iget-object v10, v6, Lbet;->h:Lbdx;

    iget-object v9, v9, Lbet;->h:Lbdx;

    .line 61
    invoke-virtual {v6}, Lbet;->b()I

    move-result v13

    neg-int v13, v13

    const/4 v14, 0x5

    .line 62
    invoke-virtual {v1, v10, v9, v13, v14}, Lbdu;->m(Lbdx;Lbdx;II)V

    goto :goto_1b

    :cond_2f
    if-eqz v30, :cond_30

    .line 63
    iget-object v9, v6, Lbet;->e:Lbet;

    iget-object v10, v9, Lbet;->d:Lbev;

    if-ne v10, v0, :cond_30

    .line 64
    iget-object v10, v6, Lbet;->h:Lbdx;

    iget-object v9, v9, Lbet;->h:Lbdx;

    .line 65
    invoke-virtual {v6}, Lbet;->b()I

    move-result v13

    neg-int v13, v13

    const/4 v14, 0x4

    .line 66
    invoke-virtual {v1, v10, v9, v13, v14}, Lbdu;->m(Lbdx;Lbdx;II)V

    .line 67
    :cond_30
    :goto_1b
    iget-object v9, v6, Lbet;->h:Lbdx;

    aget-object v5, v5, v15

    iget-object v5, v5, Lbet;->e:Lbet;

    iget-object v5, v5, Lbet;->h:Lbdx;

    .line 68
    invoke-virtual {v6}, Lbet;->b()I

    move-result v6

    neg-int v6, v6

    const/4 v10, 0x6

    .line 69
    invoke-virtual {v1, v9, v5, v6, v10}, Lbdu;->h(Lbdx;Lbdx;II)V

    :cond_31
    if-ne v7, v8, :cond_32

    add-int/lit8 v15, v31, 0x1

    .line 70
    iget-object v5, v0, Lbew;->U:[Lbet;

    aget-object v5, v5, v15

    iget-object v5, v5, Lbet;->h:Lbdx;

    iget-object v6, v12, Lbev;->U:[Lbet;

    aget-object v6, v6, v15

    iget-object v7, v6, Lbet;->h:Lbdx;

    .line 71
    invoke-virtual {v6}, Lbet;->b()I

    move-result v6

    const/16 v15, 0x8

    .line 72
    invoke-virtual {v1, v5, v7, v6, v15}, Lbdu;->g(Lbdx;Lbdx;II)V

    .line 73
    :cond_32
    iget-object v5, v3, Lbes;->h:Ljava/util/ArrayList;

    if-eqz v5, :cond_3b

    .line 74
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v6

    const/4 v13, 0x1

    if-le v6, v13, :cond_3b

    .line 75
    iget-boolean v7, v3, Lbes;->q:Z

    if-eqz v7, :cond_33

    iget-boolean v7, v3, Lbes;->s:Z

    if-nez v7, :cond_33

    .line 76
    iget v7, v3, Lbes;->j:I

    int-to-float v7, v7

    move/from16 v17, v7

    :cond_33
    move-object/from16 v7, v16

    move/from16 v8, v18

    const/4 v13, 0x0

    :goto_1c
    if-ge v13, v6, :cond_3b

    .line 77
    invoke-virtual {v5, v13}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lbev;

    .line 78
    iget-object v10, v9, Lbev;->aG:[F

    aget v10, v10, p3

    cmpg-float v14, v10, v18

    if-gez v14, :cond_35

    .line 79
    iget-boolean v10, v3, Lbes;->s:Z

    if-eqz v10, :cond_34

    add-int/lit8 v15, v31, 0x1

    .line 80
    iget-object v9, v9, Lbev;->U:[Lbet;

    aget-object v10, v9, v15

    iget-object v10, v10, Lbet;->h:Lbdx;

    aget-object v9, v9, v31

    iget-object v9, v9, Lbet;->h:Lbdx;

    const/4 v14, 0x4

    const/4 v15, 0x0

    invoke-virtual {v1, v10, v9, v15, v14}, Lbdu;->m(Lbdx;Lbdx;II)V

    goto :goto_1d

    :cond_34
    const/high16 v10, 0x3f800000    # 1.0f

    :cond_35
    cmpl-float v21, v10, v18

    if-nez v21, :cond_36

    add-int/lit8 v15, v31, 0x1

    .line 81
    iget-object v9, v9, Lbev;->U:[Lbet;

    aget-object v10, v9, v15

    iget-object v10, v10, Lbet;->h:Lbdx;

    aget-object v9, v9, v31

    iget-object v9, v9, Lbet;->h:Lbdx;

    const/16 v14, 0x8

    const/4 v15, 0x0

    invoke-virtual {v1, v10, v9, v15, v14}, Lbdu;->m(Lbdx;Lbdx;II)V

    :goto_1d
    move-object/from16 v28, v5

    move/from16 v32, v6

    move/from16 v35, v18

    goto/16 :goto_20

    :cond_36
    if-eqz v7, :cond_3a

    add-int/lit8 v14, v31, 0x1

    iget-object v7, v7, Lbev;->U:[Lbet;

    .line 82
    aget-object v15, v7, v31

    iget-object v15, v15, Lbet;->h:Lbdx;

    .line 83
    aget-object v7, v7, v14

    iget-object v7, v7, Lbet;->h:Lbdx;

    .line 84
    iget-object v0, v9, Lbev;->U:[Lbet;

    move-object/from16 v28, v0

    aget-object v0, v28, v31

    iget-object v0, v0, Lbet;->h:Lbdx;

    .line 85
    aget-object v14, v28, v14

    iget-object v14, v14, Lbet;->h:Lbdx;

    move-object/from16 v28, v5

    .line 86
    invoke-virtual {v1}, Lbdu;->a()Lbdt;

    move-result-object v5

    move/from16 v32, v6

    move/from16 v6, v18

    iput v6, v5, Lbdt;->b:F

    cmpl-float v18, v17, v6

    move/from16 v35, v6

    const/high16 v6, -0x40800000    # -1.0f

    if-eqz v18, :cond_39

    cmpl-float v18, v8, v10

    if-eqz v18, :cond_39

    cmpl-float v18, v8, v35

    if-nez v18, :cond_37

    .line 87
    iget-object v0, v5, Lbdt;->e:Lbds;

    const/high16 v8, 0x3f800000    # 1.0f

    .line 88
    invoke-virtual {v0, v15, v8}, Lbds;->g(Lbdx;F)V

    iget-object v0, v5, Lbdt;->e:Lbds;

    .line 89
    invoke-virtual {v0, v7, v6}, Lbds;->g(Lbdx;F)V

    goto :goto_1e

    :cond_37
    const/high16 v6, 0x3f800000    # 1.0f

    if-nez v21, :cond_38

    iget-object v7, v5, Lbdt;->e:Lbds;

    .line 90
    invoke-virtual {v7, v0, v6}, Lbds;->g(Lbdx;F)V

    iget-object v0, v5, Lbdt;->e:Lbds;

    const/high16 v6, -0x40800000    # -1.0f

    .line 91
    invoke-virtual {v0, v14, v6}, Lbds;->g(Lbdx;F)V

    goto :goto_1e

    :cond_38
    div-float v8, v8, v17

    div-float v18, v10, v17

    move/from16 v21, v8

    iget-object v8, v5, Lbdt;->e:Lbds;

    .line 92
    invoke-virtual {v8, v15, v6}, Lbds;->g(Lbdx;F)V

    iget-object v6, v5, Lbdt;->e:Lbds;

    const/high16 v8, -0x40800000    # -1.0f

    .line 93
    invoke-virtual {v6, v7, v8}, Lbds;->g(Lbdx;F)V

    iget-object v6, v5, Lbdt;->e:Lbds;

    div-float v8, v21, v18

    .line 94
    invoke-virtual {v6, v14, v8}, Lbds;->g(Lbdx;F)V

    iget-object v6, v5, Lbdt;->e:Lbds;

    neg-float v7, v8

    .line 95
    invoke-virtual {v6, v0, v7}, Lbds;->g(Lbdx;F)V

    goto :goto_1e

    .line 96
    :cond_39
    iget-object v6, v5, Lbdt;->e:Lbds;

    const/high16 v8, 0x3f800000    # 1.0f

    .line 97
    invoke-virtual {v6, v15, v8}, Lbds;->g(Lbdx;F)V

    iget-object v6, v5, Lbdt;->e:Lbds;

    const/high16 v15, -0x40800000    # -1.0f

    .line 98
    invoke-virtual {v6, v7, v15}, Lbds;->g(Lbdx;F)V

    iget-object v6, v5, Lbdt;->e:Lbds;

    .line 99
    invoke-virtual {v6, v14, v8}, Lbds;->g(Lbdx;F)V

    iget-object v6, v5, Lbdt;->e:Lbds;

    .line 100
    invoke-virtual {v6, v0, v15}, Lbds;->g(Lbdx;F)V

    .line 101
    :goto_1e
    invoke-virtual {v1, v5}, Lbdu;->e(Lbdt;)V

    goto :goto_1f

    :cond_3a
    move-object/from16 v28, v5

    move/from16 v32, v6

    move/from16 v35, v18

    :goto_1f
    move-object v7, v9

    move v8, v10

    :goto_20
    add-int/lit8 v13, v13, 0x1

    move-object/from16 v5, v28

    move/from16 v6, v32

    move/from16 v18, v35

    goto/16 :goto_1c

    :cond_3b
    const/16 v19, 0x0

    if-eqz v2, :cond_42

    if-eq v2, v4, :cond_3c

    if-eqz v30, :cond_42

    :cond_3c
    add-int/lit8 v15, v31, 0x1

    .line 102
    iget-object v0, v11, Lbev;->U:[Lbet;

    .line 103
    aget-object v0, v0, v31

    .line 104
    iget-object v3, v12, Lbev;->U:[Lbet;

    aget-object v3, v3, v15

    .line 105
    iget-object v0, v0, Lbet;->e:Lbet;

    if-eqz v0, :cond_3d

    iget-object v0, v0, Lbet;->h:Lbdx;

    goto :goto_21

    :cond_3d
    move-object/from16 v0, v16

    .line 106
    :goto_21
    iget-object v5, v3, Lbet;->e:Lbet;

    if-eqz v5, :cond_3e

    iget-object v5, v5, Lbet;->h:Lbdx;

    move-object v6, v5

    goto :goto_22

    :cond_3e
    move-object/from16 v6, v16

    :goto_22
    iget-object v5, v2, Lbev;->U:[Lbet;

    .line 107
    aget-object v5, v5, v31

    if-eqz v4, :cond_3f

    iget-object v3, v4, Lbev;->U:[Lbet;

    .line 108
    aget-object v3, v3, v15

    :cond_3f
    if-eqz v0, :cond_41

    if-eqz v6, :cond_41

    move-object/from16 v7, v34

    if-nez p3, :cond_40

    .line 109
    iget v7, v7, Lbev;->am:F

    goto :goto_23

    .line 110
    :cond_40
    iget v7, v7, Lbev;->an:F

    :goto_23
    move-object v8, v4

    .line 111
    invoke-virtual {v5}, Lbet;->b()I

    move-result v4

    move-object v9, v8

    .line 112
    invoke-virtual {v3}, Lbet;->b()I

    move-result v8

    .line 113
    iget-object v5, v5, Lbet;->h:Lbdx;

    iget-object v3, v3, Lbet;->h:Lbdx;

    move-object v10, v9

    const/4 v9, 0x7

    move-object/from16 v21, v3

    move-object v3, v0

    move-object v0, v2

    move-object v2, v5

    move v5, v7

    move-object/from16 v7, v21

    invoke-virtual/range {v1 .. v9}, Lbdu;->d(Lbdx;Lbdx;IFLbdx;Lbdx;II)V

    goto/16 :goto_2c

    :cond_41
    move-object v0, v2

    move-object v10, v4

    goto/16 :goto_2c

    :cond_42
    move-object v0, v2

    move-object v10, v4

    if-eqz v22, :cond_55

    if-eqz v0, :cond_54

    .line 114
    iget v1, v3, Lbes;->j:I

    if-lez v1, :cond_43

    iget v2, v3, Lbes;->i:I

    if-ne v2, v1, :cond_43

    const/4 v13, 0x1

    goto :goto_24

    :cond_43
    move/from16 v13, v19

    :goto_24
    move-object v14, v0

    move-object v15, v14

    :goto_25
    if-eqz v14, :cond_53

    iget-object v1, v14, Lbev;->aI:[Lbev;

    .line 115
    aget-object v1, v1, p3

    :goto_26
    if-eqz v1, :cond_44

    iget v2, v1, Lbev;->ap:I

    const/16 v4, 0x8

    if-ne v2, v4, :cond_45

    iget-object v1, v1, Lbev;->aI:[Lbev;

    .line 116
    aget-object v1, v1, p3

    goto :goto_26

    :cond_44
    const/16 v4, 0x8

    if-ne v14, v10, :cond_51

    :cond_45
    add-int/lit8 v2, v31, 0x1

    iget-object v3, v14, Lbev;->U:[Lbet;

    .line 117
    aget-object v5, v3, v31

    move v6, v2

    .line 118
    iget-object v2, v5, Lbet;->h:Lbdx;

    .line 119
    iget-object v7, v5, Lbet;->e:Lbet;

    if-eqz v7, :cond_46

    iget-object v7, v7, Lbet;->h:Lbdx;

    goto :goto_27

    :cond_46
    move-object/from16 v7, v16

    :goto_27
    if-eq v15, v14, :cond_47

    iget-object v7, v15, Lbev;->U:[Lbet;

    .line 120
    aget-object v7, v7, v6

    iget-object v7, v7, Lbet;->h:Lbdx;

    goto :goto_28

    :cond_47
    if-ne v14, v0, :cond_49

    .line 121
    iget-object v7, v11, Lbev;->U:[Lbet;

    .line 122
    aget-object v7, v7, v31

    iget-object v7, v7, Lbet;->e:Lbet;

    if-eqz v7, :cond_48

    iget-object v7, v7, Lbet;->h:Lbdx;

    goto :goto_28

    :cond_48
    move-object/from16 v7, v16

    .line 123
    :cond_49
    :goto_28
    invoke-virtual {v5}, Lbet;->b()I

    move-result v5

    .line 124
    aget-object v8, v3, v6

    invoke-virtual {v8}, Lbet;->b()I

    move-result v8

    if-eqz v1, :cond_4a

    iget-object v9, v1, Lbev;->U:[Lbet;

    .line 125
    aget-object v9, v9, v31

    .line 126
    iget-object v4, v9, Lbet;->h:Lbdx;

    goto :goto_29

    .line 127
    :cond_4a
    iget-object v4, v12, Lbev;->U:[Lbet;

    aget-object v4, v4, v6

    iget-object v9, v4, Lbet;->e:Lbet;

    if-eqz v9, :cond_4b

    iget-object v4, v9, Lbet;->h:Lbdx;

    goto :goto_29

    :cond_4b
    move-object/from16 v4, v16

    .line 128
    :goto_29
    aget-object v3, v3, v6

    iget-object v3, v3, Lbet;->h:Lbdx;

    if-eqz v9, :cond_4c

    invoke-virtual {v9}, Lbet;->b()I

    move-result v9

    add-int/2addr v8, v9

    :cond_4c
    iget-object v9, v15, Lbev;->U:[Lbet;

    .line 129
    aget-object v9, v9, v6

    invoke-virtual {v9}, Lbet;->b()I

    move-result v9

    add-int/2addr v5, v9

    if-eqz v2, :cond_50

    if-eqz v7, :cond_50

    if-eqz v4, :cond_50

    if-eqz v3, :cond_50

    if-ne v14, v0, :cond_4d

    iget-object v5, v0, Lbev;->U:[Lbet;

    .line 130
    aget-object v5, v5, v31

    invoke-virtual {v5}, Lbet;->b()I

    move-result v5

    :cond_4d
    if-ne v14, v10, :cond_4e

    .line 131
    iget-object v8, v10, Lbev;->U:[Lbet;

    aget-object v6, v8, v6

    invoke-virtual {v6}, Lbet;->b()I

    move-result v8

    :cond_4e
    const/4 v6, 0x1

    if-eq v6, v13, :cond_4f

    const/4 v9, 0x5

    goto :goto_2a

    :cond_4f
    const/16 v9, 0x8

    :goto_2a
    move-object v6, v4

    move v4, v5

    const/high16 v5, 0x3f000000    # 0.5f

    move-object/from16 v17, v7

    move-object v7, v3

    move-object/from16 v3, v17

    move-object/from16 v18, v1

    move/from16 v17, v13

    const/16 v13, 0x8

    move-object/from16 v1, p1

    .line 132
    invoke-virtual/range {v1 .. v9}, Lbdu;->d(Lbdx;Lbdx;IFLbdx;Lbdx;II)V

    goto :goto_2b

    :cond_50
    move-object/from16 v18, v1

    move/from16 v17, v13

    const/16 v13, 0x8

    goto :goto_2b

    :cond_51
    move-object/from16 v18, v1

    move/from16 v17, v13

    move v13, v4

    :goto_2b
    iget v1, v14, Lbev;->ap:I

    if-eq v1, v13, :cond_52

    move-object v15, v14

    :cond_52
    move/from16 v13, v17

    move-object/from16 v14, v18

    goto/16 :goto_25

    :cond_53
    :goto_2c
    move-object/from16 v1, p1

    move-object v2, v0

    goto/16 :goto_39

    :cond_54
    move-object/from16 v14, v16

    goto :goto_2d

    :cond_55
    move-object v14, v0

    :goto_2d
    const/16 v13, 0x8

    if-eqz v24, :cond_64

    if-eqz v0, :cond_64

    add-int/lit8 v15, v31, 0x1

    .line 133
    iget v1, v3, Lbes;->j:I

    if-lez v1, :cond_56

    iget v2, v3, Lbes;->i:I

    if-ne v2, v1, :cond_56

    const/4 v1, 0x1

    goto :goto_2e

    :cond_56
    move/from16 v1, v19

    :goto_2e
    move-object v2, v0

    move-object v3, v2

    :goto_2f
    if-eqz v2, :cond_61

    iget-object v4, v2, Lbev;->aI:[Lbev;

    .line 134
    aget-object v4, v4, p3

    :goto_30
    if-eqz v4, :cond_57

    iget v5, v4, Lbev;->ap:I

    if-ne v5, v13, :cond_57

    iget-object v4, v4, Lbev;->aI:[Lbev;

    .line 135
    aget-object v4, v4, p3

    goto :goto_30

    :cond_57
    if-eq v2, v0, :cond_5f

    if-eq v2, v10, :cond_5f

    if-eqz v4, :cond_5f

    if-ne v4, v10, :cond_58

    move-object/from16 v4, v16

    :cond_58
    iget-object v5, v2, Lbev;->U:[Lbet;

    .line 136
    aget-object v6, v5, v31

    move-object v7, v2

    .line 137
    iget-object v2, v6, Lbet;->h:Lbdx;

    .line 138
    iget-object v8, v6, Lbet;->e:Lbet;

    iget-object v8, v3, Lbev;->U:[Lbet;

    .line 139
    aget-object v9, v8, v15

    iget-object v9, v9, Lbet;->h:Lbdx;

    .line 140
    invoke-virtual {v6}, Lbet;->b()I

    move-result v6

    .line 141
    aget-object v17, v5, v15

    invoke-virtual/range {v17 .. v17}, Lbet;->b()I

    move-result v17

    if-eqz v4, :cond_5a

    iget-object v5, v4, Lbev;->U:[Lbet;

    .line 142
    aget-object v5, v5, v31

    .line 143
    iget-object v13, v5, Lbet;->h:Lbdx;

    move-object/from16 v18, v2

    .line 144
    iget-object v2, v5, Lbet;->e:Lbet;

    if-eqz v2, :cond_59

    iget-object v2, v2, Lbet;->h:Lbdx;

    goto :goto_32

    :cond_59
    move-object/from16 v2, v16

    goto :goto_32

    :cond_5a
    move-object/from16 v18, v2

    .line 145
    iget-object v2, v10, Lbev;->U:[Lbet;

    aget-object v2, v2, v31

    if-eqz v2, :cond_5b

    iget-object v13, v2, Lbet;->h:Lbdx;

    goto :goto_31

    :cond_5b
    move-object/from16 v13, v16

    .line 146
    :goto_31
    aget-object v5, v5, v15

    iget-object v5, v5, Lbet;->h:Lbdx;

    move-object/from16 v37, v5

    move-object v5, v2

    move-object/from16 v2, v37

    :goto_32
    if-eqz v5, :cond_5c

    .line 147
    invoke-virtual {v5}, Lbet;->b()I

    move-result v5

    add-int v17, v17, v5

    .line 148
    :cond_5c
    aget-object v5, v8, v15

    invoke-virtual {v5}, Lbet;->b()I

    move-result v5

    add-int/2addr v6, v5

    const/4 v5, 0x1

    move-object v8, v3

    move-object v3, v9

    if-eq v5, v1, :cond_5d

    const/4 v9, 0x4

    goto :goto_33

    :cond_5d
    const/16 v9, 0x8

    :goto_33
    if-eqz v18, :cond_5e

    if-eqz v3, :cond_5e

    if-eqz v13, :cond_5e

    if-eqz v2, :cond_5e

    const/high16 v5, 0x3f000000    # 0.5f

    move-object/from16 v36, v7

    move-object v7, v2

    move-object/from16 v2, v18

    move-object/from16 v18, v8

    move/from16 v8, v17

    move-object/from16 v17, v4

    move v4, v6

    move-object v6, v13

    move-object/from16 v13, v36

    move/from16 v36, v1

    move-object/from16 v1, p1

    .line 149
    invoke-virtual/range {v1 .. v9}, Lbdu;->d(Lbdx;Lbdx;IFLbdx;Lbdx;II)V

    goto :goto_34

    :cond_5e
    move/from16 v36, v1

    move-object/from16 v17, v4

    move-object v13, v7

    move-object/from16 v18, v8

    :goto_34
    move-object/from16 v2, v17

    goto :goto_35

    :cond_5f
    move/from16 v36, v1

    move-object v13, v2

    move-object/from16 v18, v3

    move-object v2, v4

    :goto_35
    iget v3, v13, Lbev;->ap:I

    const/16 v4, 0x8

    if-eq v3, v4, :cond_60

    move-object v3, v13

    goto :goto_36

    :cond_60
    move-object/from16 v3, v18

    :goto_36
    move v13, v4

    move/from16 v1, v36

    goto/16 :goto_2f

    :cond_61
    move-object/from16 v1, p1

    .line 150
    iget-object v2, v0, Lbev;->U:[Lbet;

    .line 151
    aget-object v2, v2, v31

    iget-object v3, v11, Lbev;->U:[Lbet;

    .line 152
    aget-object v3, v3, v31

    iget-object v3, v3, Lbet;->e:Lbet;

    .line 153
    iget-object v4, v10, Lbev;->U:[Lbet;

    aget-object v11, v4, v15

    .line 154
    iget-object v4, v12, Lbev;->U:[Lbet;

    aget-object v4, v4, v15

    iget-object v13, v4, Lbet;->e:Lbet;

    if-eqz v3, :cond_63

    if-eq v0, v10, :cond_62

    .line 155
    iget-object v4, v2, Lbet;->h:Lbdx;

    iget-object v3, v3, Lbet;->h:Lbdx;

    .line 156
    invoke-virtual {v2}, Lbet;->b()I

    move-result v2

    const/4 v5, 0x5

    .line 157
    invoke-virtual {v1, v4, v3, v2, v5}, Lbdu;->m(Lbdx;Lbdx;II)V

    goto :goto_37

    :cond_62
    if-eqz v13, :cond_63

    move-object v4, v2

    .line 158
    iget-object v2, v4, Lbet;->h:Lbdx;

    iget-object v3, v3, Lbet;->h:Lbdx;

    .line 159
    invoke-virtual {v4}, Lbet;->b()I

    move-result v4

    iget-object v6, v11, Lbet;->h:Lbdx;

    iget-object v7, v13, Lbet;->h:Lbdx;

    .line 160
    invoke-virtual {v11}, Lbet;->b()I

    move-result v8

    const/4 v9, 0x5

    const/high16 v5, 0x3f000000    # 0.5f

    .line 161
    invoke-virtual/range {v1 .. v9}, Lbdu;->d(Lbdx;Lbdx;IFLbdx;Lbdx;II)V

    :cond_63
    :goto_37
    if-eqz v13, :cond_65

    if-eq v0, v10, :cond_65

    .line 162
    iget-object v0, v11, Lbet;->h:Lbdx;

    iget-object v2, v13, Lbet;->h:Lbdx;

    .line 163
    invoke-virtual {v11}, Lbet;->b()I

    move-result v3

    neg-int v3, v3

    const/4 v5, 0x5

    .line 164
    invoke-virtual {v1, v0, v2, v3, v5}, Lbdu;->m(Lbdx;Lbdx;II)V

    goto :goto_38

    :cond_64
    move-object/from16 v1, p1

    :cond_65
    :goto_38
    move-object v2, v14

    :goto_39
    if-nez v22, :cond_66

    if-eqz v24, :cond_6d

    :cond_66
    if-eqz v2, :cond_6d

    if-eq v2, v10, :cond_6d

    add-int/lit8 v15, v31, 0x1

    .line 165
    iget-object v0, v2, Lbev;->U:[Lbet;

    .line 166
    aget-object v3, v0, v31

    if-nez v10, :cond_67

    move-object v4, v2

    goto :goto_3a

    :cond_67
    move-object v4, v10

    :goto_3a
    iget-object v5, v4, Lbev;->U:[Lbet;

    .line 167
    aget-object v6, v5, v15

    .line 168
    iget-object v7, v3, Lbet;->e:Lbet;

    if-eqz v7, :cond_68

    iget-object v7, v7, Lbet;->h:Lbdx;

    goto :goto_3b

    :cond_68
    move-object/from16 v7, v16

    .line 169
    :goto_3b
    iget-object v8, v6, Lbet;->e:Lbet;

    if-eqz v8, :cond_69

    iget-object v8, v8, Lbet;->h:Lbdx;

    goto :goto_3c

    :cond_69
    move-object/from16 v8, v16

    :goto_3c
    if-eq v12, v4, :cond_6a

    .line 170
    iget-object v8, v12, Lbev;->U:[Lbet;

    aget-object v8, v8, v15

    .line 171
    iget-object v8, v8, Lbet;->e:Lbet;

    if-eqz v8, :cond_6b

    iget-object v8, v8, Lbet;->h:Lbdx;

    :cond_6a
    move-object/from16 v16, v8

    :cond_6b
    if-ne v2, v4, :cond_6c

    .line 172
    aget-object v6, v0, v15

    :cond_6c
    if-eqz v7, :cond_6d

    if-eqz v16, :cond_6d

    .line 173
    invoke-virtual {v3}, Lbet;->b()I

    move-result v4

    .line 174
    aget-object v0, v5, v15

    invoke-virtual {v0}, Lbet;->b()I

    move-result v8

    .line 175
    iget-object v2, v3, Lbet;->h:Lbdx;

    iget-object v0, v6, Lbet;->h:Lbdx;

    const/4 v9, 0x5

    const/high16 v5, 0x3f000000    # 0.5f

    move-object v3, v7

    move-object/from16 v6, v16

    move-object v7, v0

    invoke-virtual/range {v1 .. v9}, Lbdu;->d(Lbdx;Lbdx;IFLbdx;Lbdx;II)V

    :cond_6d
    :goto_3d
    add-int/lit8 v2, v23, 0x1

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v10, p2

    move/from16 v13, v29

    move/from16 v15, v31

    move-object/from16 v14, v33

    goto/16 :goto_1

    :cond_6e
    return-void
.end method

.method public static z(J)I
    .locals 1

    .line 1
    sget-object v0, Lbcj;->a:[F

    .line 2
    .line 3
    sget-object v0, Lbcj;->e:Lbcu;

    .line 4
    .line 5
    invoke-static {p0, p1, v0}, Lbbv;->e(JLbch;)J

    .line 6
    .line 7
    .line 8
    move-result-wide p0

    .line 9
    const/16 v0, 0x20

    .line 10
    .line 11
    ushr-long/2addr p0, v0

    .line 12
    long-to-int p0, p0

    .line 13
    return p0
.end method


# virtual methods
.method public a(Lbjn;)V
    .locals 0

    .line 1
    return-void
.end method

.method public b()V
    .locals 0

    .line 1
    return-void
.end method

.method public c(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/View;II[II)V
    .locals 0

    .line 1
    return-void
.end method

.method public d(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/View;IIIII[I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    aget p1, p9, p0

    .line 3
    .line 4
    add-int/2addr p1, p6

    .line 5
    aput p1, p9, p0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    aget p1, p9, p0

    .line 9
    .line 10
    add-int/2addr p1, p7

    .line 11
    aput p1, p9, p0

    .line 12
    .line 13
    return-void
.end method

.method public e(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/View;I)V
    .locals 0

    .line 1
    return-void
.end method

.method public f(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/View;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public g(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public h(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;I)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public i(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/graphics/Rect;Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public j(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/View;Landroid/view/View;II)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public k(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public l(Landroid/view/View;Landroid/view/View;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public m(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public n(Landroidx/coordinatorlayout/widget/CoordinatorLayout;Landroid/view/View;III)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public o(Landroid/view/View;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public p(Landroid/view/View;Landroid/os/Parcelable;)V
    .locals 0

    .line 1
    return-void
.end method

.method public q(Landroid/view/View;)Landroid/os/Parcelable;
    .locals 0

    .line 1
    sget-object p0, Landroid/view/View$BaseSavedState;->EMPTY_STATE:Landroid/view/AbsSavedState;

    .line 2
    .line 3
    return-object p0
.end method

.method public r(Landroid/view/View;Landroid/graphics/Rect;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
