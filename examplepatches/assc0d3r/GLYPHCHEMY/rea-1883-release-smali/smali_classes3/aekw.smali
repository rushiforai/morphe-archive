.class public final Laekw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeky;


# instance fields
.field private final synthetic $cid:I

.field private a:I


# direct methods
.method public constructor <init>(II)V
    .locals 0

    .line 1
    iput p2, p0, Laekw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    add-int/lit8 p1, p1, 0x8

    .line 7
    .line 8
    iput p1, p0, Laekw;->a:I

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(II[B)V
    .locals 0

    .line 11
    iput p2, p0, Laekw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Laekw;->a:I

    return-void
.end method

.method public constructor <init>(II[C)V
    .locals 0

    .line 12
    iput p2, p0, Laekw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    add-int/lit8 p1, p1, 0x4

    iput p1, p0, Laekw;->a:I

    return-void
.end method


# virtual methods
.method public final a([BII)I
    .locals 13

    .line 1
    iget v0, p0, Laekw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-eqz v0, :cond_14

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    const/4 v3, 0x3

    .line 8
    if-eq v0, v2, :cond_10

    .line 9
    .line 10
    const/16 v4, 0xf0

    .line 11
    .line 12
    if-eq v0, v1, :cond_d

    .line 13
    .line 14
    if-eq v0, v3, :cond_a

    .line 15
    .line 16
    const/16 v5, 0x7f

    .line 17
    .line 18
    const/4 v6, 0x4

    .line 19
    if-eq v0, v6, :cond_3

    .line 20
    .line 21
    move v0, p2

    .line 22
    :goto_0
    add-int v2, p2, p3

    .line 23
    .line 24
    add-int/lit8 v2, v2, -0x4

    .line 25
    .line 26
    if-gt v0, v2, :cond_2

    .line 27
    .line 28
    aget-byte v2, p1, v0

    .line 29
    .line 30
    const/16 v3, 0x40

    .line 31
    .line 32
    const/16 v4, 0xc0

    .line 33
    .line 34
    if-ne v2, v3, :cond_0

    .line 35
    .line 36
    add-int/lit8 v2, v0, 0x1

    .line 37
    .line 38
    aget-byte v2, p1, v2

    .line 39
    .line 40
    and-int/2addr v2, v4

    .line 41
    if-nez v2, :cond_1

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    if-ne v2, v5, :cond_1

    .line 45
    .line 46
    add-int/lit8 v2, v0, 0x1

    .line 47
    .line 48
    aget-byte v2, p1, v2

    .line 49
    .line 50
    and-int/2addr v2, v4

    .line 51
    if-ne v2, v4, :cond_1

    .line 52
    .line 53
    :goto_1
    invoke-static {p1, v0}, Laajx;->c([BI)I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    iget v3, p0, Laekw;->a:I

    .line 58
    .line 59
    add-int/2addr v3, v0

    .line 60
    sub-int/2addr v3, p2

    .line 61
    ushr-int/2addr v3, v1

    .line 62
    neg-int v3, v3

    .line 63
    add-int/2addr v2, v3

    .line 64
    shl-int/lit8 v2, v2, 0x9

    .line 65
    .line 66
    shr-int/lit8 v2, v2, 0x9

    .line 67
    .line 68
    const v3, 0x3fffffff    # 1.9999999f

    .line 69
    .line 70
    .line 71
    and-int/2addr v2, v3

    .line 72
    const/high16 v3, 0x40000000    # 2.0f

    .line 73
    .line 74
    or-int/2addr v2, v3

    .line 75
    invoke-static {p1, v0, v2}, Laajx;->e([BII)V

    .line 76
    .line 77
    .line 78
    :cond_1
    add-int/lit8 v0, v0, 0x4

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_2
    sub-int/2addr v0, p2

    .line 82
    iget p1, p0, Laekw;->a:I

    .line 83
    .line 84
    add-int/2addr p1, v0

    .line 85
    iput p1, p0, Laekw;->a:I

    .line 86
    .line 87
    return v0

    .line 88
    :cond_3
    move v0, p2

    .line 89
    :goto_2
    add-int v6, p2, p3

    .line 90
    .line 91
    add-int/lit8 v6, v6, -0x8

    .line 92
    .line 93
    if-gt v0, v6, :cond_9

    .line 94
    .line 95
    aget-byte v6, p1, v0

    .line 96
    .line 97
    and-int/lit16 v7, v6, 0xff

    .line 98
    .line 99
    const/16 v8, 0xef

    .line 100
    .line 101
    if-ne v7, v8, :cond_4

    .line 102
    .line 103
    add-int/lit8 v6, v0, 0x1

    .line 104
    .line 105
    aget-byte v7, p1, v6

    .line 106
    .line 107
    and-int/lit8 v8, v7, 0xd

    .line 108
    .line 109
    if-nez v8, :cond_8

    .line 110
    .line 111
    add-int/lit8 v8, v0, 0x3

    .line 112
    .line 113
    add-int/lit8 v9, v0, 0x2

    .line 114
    .line 115
    aget-byte v10, p1, v9

    .line 116
    .line 117
    and-int/lit16 v10, v10, 0xff

    .line 118
    .line 119
    aget-byte v11, p1, v8

    .line 120
    .line 121
    and-int/lit16 v11, v11, 0xff

    .line 122
    .line 123
    iget v12, p0, Laekw;->a:I

    .line 124
    .line 125
    add-int/2addr v12, v0

    .line 126
    sub-int/2addr v12, p2

    .line 127
    and-int/lit16 v0, v7, 0xf0

    .line 128
    .line 129
    shl-int/lit8 v0, v0, 0xd

    .line 130
    .line 131
    and-int/lit8 v7, v7, 0xf

    .line 132
    .line 133
    shl-int/lit8 v10, v10, 0x9

    .line 134
    .line 135
    or-int/2addr v0, v10

    .line 136
    shl-int/2addr v11, v2

    .line 137
    or-int/2addr v0, v11

    .line 138
    sub-int/2addr v0, v12

    .line 139
    ushr-int/lit8 v10, v0, 0x8

    .line 140
    .line 141
    and-int/2addr v10, v4

    .line 142
    or-int/2addr v7, v10

    .line 143
    int-to-byte v7, v7

    .line 144
    aput-byte v7, p1, v6

    .line 145
    .line 146
    ushr-int/lit8 v6, v0, 0x10

    .line 147
    .line 148
    ushr-int/lit8 v7, v0, 0x7

    .line 149
    .line 150
    and-int/lit8 v6, v6, 0xf

    .line 151
    .line 152
    and-int/lit8 v7, v7, 0x10

    .line 153
    .line 154
    shl-int/lit8 v10, v0, 0x4

    .line 155
    .line 156
    or-int/2addr v6, v7

    .line 157
    and-int/lit16 v10, v10, 0xe0

    .line 158
    .line 159
    or-int/2addr v6, v10

    .line 160
    int-to-byte v6, v6

    .line 161
    aput-byte v6, p1, v9

    .line 162
    .line 163
    ushr-int/lit8 v6, v0, 0x4

    .line 164
    .line 165
    and-int/2addr v6, v5

    .line 166
    ushr-int/lit8 v0, v0, 0xd

    .line 167
    .line 168
    and-int/lit16 v0, v0, 0x80

    .line 169
    .line 170
    or-int/2addr v6, v0

    .line 171
    int-to-byte v0, v6

    .line 172
    aput-byte v0, p1, v8

    .line 173
    .line 174
    goto :goto_3

    .line 175
    :cond_4
    and-int/lit8 v6, v6, 0x7f

    .line 176
    .line 177
    const/16 v8, 0x17

    .line 178
    .line 179
    if-ne v6, v8, :cond_8

    .line 180
    .line 181
    add-int/lit8 v6, v0, 0x3

    .line 182
    .line 183
    add-int/lit8 v9, v0, 0x2

    .line 184
    .line 185
    add-int/lit8 v10, v0, 0x1

    .line 186
    .line 187
    aget-byte v10, p1, v10

    .line 188
    .line 189
    and-int/lit16 v10, v10, 0xff

    .line 190
    .line 191
    shl-int/lit8 v10, v10, 0x8

    .line 192
    .line 193
    or-int/2addr v7, v10

    .line 194
    aget-byte v10, p1, v9

    .line 195
    .line 196
    and-int/lit16 v10, v10, 0xff

    .line 197
    .line 198
    shl-int/lit8 v10, v10, 0x10

    .line 199
    .line 200
    aget-byte v6, p1, v6

    .line 201
    .line 202
    and-int/lit16 v6, v6, 0xff

    .line 203
    .line 204
    or-int/2addr v7, v10

    .line 205
    shl-int/lit8 v6, v6, 0x18

    .line 206
    .line 207
    or-int/2addr v7, v6

    .line 208
    and-int/lit16 v6, v7, 0xe80

    .line 209
    .line 210
    if-eqz v6, :cond_6

    .line 211
    .line 212
    add-int/lit8 v6, v0, 0x4

    .line 213
    .line 214
    invoke-static {p1, v6}, Laajx;->d([BI)I

    .line 215
    .line 216
    .line 217
    move-result v8

    .line 218
    shl-int/lit8 v9, v7, 0x8

    .line 219
    .line 220
    xor-int/2addr v9, v8

    .line 221
    const v10, 0xf8003

    .line 222
    .line 223
    .line 224
    and-int/2addr v9, v10

    .line 225
    if-eq v9, v3, :cond_5

    .line 226
    .line 227
    move v0, v6

    .line 228
    goto :goto_5

    .line 229
    :cond_5
    and-int/lit16 v7, v7, -0x1000

    .line 230
    .line 231
    ushr-int/lit8 v9, v8, 0x14

    .line 232
    .line 233
    shl-int/lit8 v8, v8, 0xc

    .line 234
    .line 235
    add-int/2addr v7, v9

    .line 236
    or-int/lit16 v8, v8, 0x117

    .line 237
    .line 238
    goto :goto_4

    .line 239
    :cond_6
    ushr-int/lit8 v6, v7, 0x1b

    .line 240
    .line 241
    add-int/lit16 v10, v7, -0x3100

    .line 242
    .line 243
    and-int/lit16 v10, v10, 0x3f80

    .line 244
    .line 245
    and-int/lit8 v11, v6, 0x1d

    .line 246
    .line 247
    if-lt v10, v11, :cond_7

    .line 248
    .line 249
    :goto_3
    move v0, v9

    .line 250
    goto :goto_5

    .line 251
    :cond_7
    add-int/lit8 v9, v0, 0x4

    .line 252
    .line 253
    invoke-static {p1, v9}, Laajx;->c([BI)I

    .line 254
    .line 255
    .line 256
    move-result v10

    .line 257
    iget v11, p0, Laekw;->a:I

    .line 258
    .line 259
    add-int/2addr v11, v0

    .line 260
    sub-int/2addr v11, p2

    .line 261
    sub-int/2addr v10, v11

    .line 262
    ushr-int/lit8 v7, v7, 0xc

    .line 263
    .line 264
    shl-int/lit8 v11, v10, 0x14

    .line 265
    .line 266
    shl-int/lit8 v6, v6, 0x7

    .line 267
    .line 268
    or-int/2addr v6, v8

    .line 269
    add-int/lit16 v10, v10, 0x800

    .line 270
    .line 271
    and-int/lit16 v10, v10, -0x1000

    .line 272
    .line 273
    or-int v8, v6, v10

    .line 274
    .line 275
    or-int/2addr v7, v11

    .line 276
    move v6, v9

    .line 277
    :goto_4
    invoke-static {p1, v0, v8}, Laajx;->f([BII)V

    .line 278
    .line 279
    .line 280
    invoke-static {p1, v6, v7}, Laajx;->f([BII)V

    .line 281
    .line 282
    .line 283
    add-int/lit8 v0, v0, 0x6

    .line 284
    .line 285
    :cond_8
    :goto_5
    add-int/2addr v0, v1

    .line 286
    goto/16 :goto_2

    .line 287
    .line 288
    :cond_9
    sub-int/2addr v0, p2

    .line 289
    iget p1, p0, Laekw;->a:I

    .line 290
    .line 291
    add-int/2addr p1, v0

    .line 292
    iput p1, p0, Laekw;->a:I

    .line 293
    .line 294
    return v0

    .line 295
    :cond_a
    move v0, p2

    .line 296
    :goto_6
    add-int v1, p2, p3

    .line 297
    .line 298
    add-int/lit8 v1, v1, -0x4

    .line 299
    .line 300
    if-gt v0, v1, :cond_c

    .line 301
    .line 302
    aget-byte v1, p1, v0

    .line 303
    .line 304
    and-int/lit16 v1, v1, 0xfc

    .line 305
    .line 306
    const/16 v4, 0x48

    .line 307
    .line 308
    if-ne v1, v4, :cond_b

    .line 309
    .line 310
    add-int/lit8 v1, v0, 0x3

    .line 311
    .line 312
    aget-byte v1, p1, v1

    .line 313
    .line 314
    and-int/2addr v1, v3

    .line 315
    if-ne v1, v2, :cond_b

    .line 316
    .line 317
    invoke-static {p1, v0}, Laajx;->c([BI)I

    .line 318
    .line 319
    .line 320
    move-result v1

    .line 321
    iget v4, p0, Laekw;->a:I

    .line 322
    .line 323
    add-int/2addr v4, v0

    .line 324
    sub-int/2addr v4, p2

    .line 325
    neg-int v4, v4

    .line 326
    add-int/2addr v1, v4

    .line 327
    const v4, 0x3fffffc

    .line 328
    .line 329
    .line 330
    and-int/2addr v1, v4

    .line 331
    const v4, 0x48000001

    .line 332
    .line 333
    .line 334
    or-int/2addr v1, v4

    .line 335
    invoke-static {p1, v0, v1}, Laajx;->e([BII)V

    .line 336
    .line 337
    .line 338
    :cond_b
    add-int/lit8 v0, v0, 0x4

    .line 339
    .line 340
    goto :goto_6

    .line 341
    :cond_c
    sub-int/2addr v0, p2

    .line 342
    iget p1, p0, Laekw;->a:I

    .line 343
    .line 344
    add-int/2addr p1, v0

    .line 345
    iput p1, p0, Laekw;->a:I

    .line 346
    .line 347
    return v0

    .line 348
    :cond_d
    move v0, p2

    .line 349
    :goto_7
    add-int v3, p2, p3

    .line 350
    .line 351
    add-int/lit8 v3, v3, -0x4

    .line 352
    .line 353
    if-gt v0, v3, :cond_f

    .line 354
    .line 355
    add-int/lit8 v3, v0, 0x1

    .line 356
    .line 357
    aget-byte v5, p1, v3

    .line 358
    .line 359
    and-int/lit16 v6, v5, 0xf8

    .line 360
    .line 361
    if-ne v6, v4, :cond_e

    .line 362
    .line 363
    add-int/lit8 v6, v0, 0x3

    .line 364
    .line 365
    aget-byte v7, p1, v6

    .line 366
    .line 367
    and-int/lit16 v8, v7, 0xf8

    .line 368
    .line 369
    const/16 v9, 0xf8

    .line 370
    .line 371
    if-ne v8, v9, :cond_e

    .line 372
    .line 373
    and-int/lit8 v5, v5, 0x7

    .line 374
    .line 375
    aget-byte v8, p1, v0

    .line 376
    .line 377
    and-int/lit16 v8, v8, 0xff

    .line 378
    .line 379
    and-int/lit8 v7, v7, 0x7

    .line 380
    .line 381
    add-int/lit8 v10, v0, 0x2

    .line 382
    .line 383
    aget-byte v11, p1, v10

    .line 384
    .line 385
    and-int/lit16 v11, v11, 0xff

    .line 386
    .line 387
    iget v12, p0, Laekw;->a:I

    .line 388
    .line 389
    add-int/2addr v12, v0

    .line 390
    sub-int/2addr v12, p2

    .line 391
    shl-int/lit8 v5, v5, 0x13

    .line 392
    .line 393
    shl-int/lit8 v8, v8, 0xb

    .line 394
    .line 395
    or-int/2addr v5, v8

    .line 396
    shl-int/lit8 v7, v7, 0x8

    .line 397
    .line 398
    or-int/2addr v5, v7

    .line 399
    or-int/2addr v5, v11

    .line 400
    shl-int/2addr v5, v2

    .line 401
    sub-int/2addr v5, v12

    .line 402
    ushr-int/lit8 v7, v5, 0x1

    .line 403
    .line 404
    ushr-int/lit8 v8, v5, 0x14

    .line 405
    .line 406
    and-int/lit8 v8, v8, 0x7

    .line 407
    .line 408
    or-int/2addr v8, v4

    .line 409
    int-to-byte v8, v8

    .line 410
    aput-byte v8, p1, v3

    .line 411
    .line 412
    ushr-int/lit8 v3, v5, 0xc

    .line 413
    .line 414
    int-to-byte v3, v3

    .line 415
    aput-byte v3, p1, v0

    .line 416
    .line 417
    ushr-int/lit8 v5, v5, 0x9

    .line 418
    .line 419
    and-int/lit8 v5, v5, 0x7

    .line 420
    .line 421
    or-int/2addr v5, v9

    .line 422
    int-to-byte v0, v5

    .line 423
    aput-byte v0, p1, v6

    .line 424
    .line 425
    int-to-byte v0, v7

    .line 426
    aput-byte v0, p1, v10

    .line 427
    .line 428
    move v0, v10

    .line 429
    :cond_e
    add-int/2addr v0, v1

    .line 430
    goto :goto_7

    .line 431
    :cond_f
    sub-int/2addr v0, p2

    .line 432
    iget p1, p0, Laekw;->a:I

    .line 433
    .line 434
    add-int/2addr p1, v0

    .line 435
    iput p1, p0, Laekw;->a:I

    .line 436
    .line 437
    return v0

    .line 438
    :cond_10
    move v0, p2

    .line 439
    :goto_8
    add-int v2, p2, p3

    .line 440
    .line 441
    add-int/lit8 v2, v2, -0x4

    .line 442
    .line 443
    if-gt v0, v2, :cond_13

    .line 444
    .line 445
    add-int/lit8 v2, v0, 0x3

    .line 446
    .line 447
    aget-byte v2, p1, v2

    .line 448
    .line 449
    and-int/lit16 v4, v2, 0xfc

    .line 450
    .line 451
    const/16 v5, 0x94

    .line 452
    .line 453
    if-ne v4, v5, :cond_11

    .line 454
    .line 455
    invoke-static {p1, v0}, Laajx;->d([BI)I

    .line 456
    .line 457
    .line 458
    move-result v2

    .line 459
    iget v4, p0, Laekw;->a:I

    .line 460
    .line 461
    add-int/2addr v4, v0

    .line 462
    sub-int/2addr v4, p2

    .line 463
    ushr-int/2addr v4, v1

    .line 464
    neg-int v4, v4

    .line 465
    add-int/2addr v2, v4

    .line 466
    const v4, 0x3ffffff

    .line 467
    .line 468
    .line 469
    and-int/2addr v2, v4

    .line 470
    const/high16 v4, -0x6c000000

    .line 471
    .line 472
    or-int/2addr v2, v4

    .line 473
    invoke-static {p1, v0, v2}, Laajx;->f([BII)V

    .line 474
    .line 475
    .line 476
    goto :goto_9

    .line 477
    :cond_11
    and-int/lit16 v2, v2, 0x9f

    .line 478
    .line 479
    const/16 v4, 0x90

    .line 480
    .line 481
    if-ne v2, v4, :cond_12

    .line 482
    .line 483
    invoke-static {p1, v0}, Laajx;->d([BI)I

    .line 484
    .line 485
    .line 486
    move-result v2

    .line 487
    ushr-int/lit8 v4, v2, 0x1d

    .line 488
    .line 489
    and-int/2addr v4, v3

    .line 490
    ushr-int/lit8 v5, v2, 0x3

    .line 491
    .line 492
    const v6, 0x1ffffc

    .line 493
    .line 494
    .line 495
    and-int/2addr v5, v6

    .line 496
    or-int/2addr v4, v5

    .line 497
    const/high16 v5, 0x20000

    .line 498
    .line 499
    add-int v6, v4, v5

    .line 500
    .line 501
    const/high16 v7, 0x1c0000

    .line 502
    .line 503
    and-int/2addr v6, v7

    .line 504
    if-nez v6, :cond_12

    .line 505
    .line 506
    iget v6, p0, Laekw;->a:I

    .line 507
    .line 508
    add-int/2addr v6, v0

    .line 509
    sub-int/2addr v6, p2

    .line 510
    ushr-int/lit8 v6, v6, 0xc

    .line 511
    .line 512
    neg-int v6, v6

    .line 513
    add-int/2addr v4, v6

    .line 514
    const v6, -0x6fffffe1

    .line 515
    .line 516
    .line 517
    and-int/2addr v2, v6

    .line 518
    and-int/lit8 v6, v4, 0x3

    .line 519
    .line 520
    shl-int/lit8 v6, v6, 0x1d

    .line 521
    .line 522
    const v7, 0x3fffc

    .line 523
    .line 524
    .line 525
    and-int/2addr v7, v4

    .line 526
    shl-int/2addr v7, v3

    .line 527
    and-int/2addr v4, v5

    .line 528
    neg-int v4, v4

    .line 529
    or-int/2addr v2, v6

    .line 530
    or-int/2addr v2, v7

    .line 531
    const/high16 v5, 0xe00000

    .line 532
    .line 533
    and-int/2addr v4, v5

    .line 534
    or-int/2addr v2, v4

    .line 535
    invoke-static {p1, v0, v2}, Laajx;->f([BII)V

    .line 536
    .line 537
    .line 538
    :cond_12
    :goto_9
    add-int/lit8 v0, v0, 0x4

    .line 539
    .line 540
    goto :goto_8

    .line 541
    :cond_13
    sub-int/2addr v0, p2

    .line 542
    iget p1, p0, Laekw;->a:I

    .line 543
    .line 544
    add-int/2addr p1, v0

    .line 545
    iput p1, p0, Laekw;->a:I

    .line 546
    .line 547
    goto :goto_b

    .line 548
    :cond_14
    move v0, p2

    .line 549
    :goto_a
    add-int v2, p2, p3

    .line 550
    .line 551
    add-int/lit8 v2, v2, -0x4

    .line 552
    .line 553
    if-gt v0, v2, :cond_16

    .line 554
    .line 555
    add-int/lit8 v2, v0, 0x3

    .line 556
    .line 557
    aget-byte v2, p1, v2

    .line 558
    .line 559
    and-int/lit16 v2, v2, 0xff

    .line 560
    .line 561
    const/16 v3, 0xeb

    .line 562
    .line 563
    if-ne v2, v3, :cond_15

    .line 564
    .line 565
    add-int/lit8 v2, v0, 0x2

    .line 566
    .line 567
    aget-byte v3, p1, v2

    .line 568
    .line 569
    and-int/lit16 v3, v3, 0xff

    .line 570
    .line 571
    add-int/lit8 v4, v0, 0x1

    .line 572
    .line 573
    aget-byte v5, p1, v4

    .line 574
    .line 575
    and-int/lit16 v5, v5, 0xff

    .line 576
    .line 577
    aget-byte v6, p1, v0

    .line 578
    .line 579
    and-int/lit16 v6, v6, 0xff

    .line 580
    .line 581
    iget v7, p0, Laekw;->a:I

    .line 582
    .line 583
    add-int/2addr v7, v0

    .line 584
    shl-int/lit8 v3, v3, 0x10

    .line 585
    .line 586
    shl-int/lit8 v5, v5, 0x8

    .line 587
    .line 588
    or-int/2addr v3, v5

    .line 589
    or-int/2addr v3, v6

    .line 590
    shl-int/2addr v3, v1

    .line 591
    sub-int/2addr v7, p2

    .line 592
    sub-int/2addr v3, v7

    .line 593
    ushr-int/lit8 v5, v3, 0x2

    .line 594
    .line 595
    ushr-int/lit8 v6, v3, 0x12

    .line 596
    .line 597
    int-to-byte v6, v6

    .line 598
    aput-byte v6, p1, v2

    .line 599
    .line 600
    ushr-int/lit8 v3, v3, 0xa

    .line 601
    .line 602
    int-to-byte v2, v3

    .line 603
    aput-byte v2, p1, v4

    .line 604
    .line 605
    int-to-byte v2, v5

    .line 606
    aput-byte v2, p1, v0

    .line 607
    .line 608
    :cond_15
    add-int/lit8 v0, v0, 0x4

    .line 609
    .line 610
    goto :goto_a

    .line 611
    :cond_16
    sub-int/2addr v0, p2

    .line 612
    iget p1, p0, Laekw;->a:I

    .line 613
    .line 614
    add-int/2addr p1, v0

    .line 615
    iput p1, p0, Laekw;->a:I

    .line 616
    .line 617
    :goto_b
    return v0
.end method
