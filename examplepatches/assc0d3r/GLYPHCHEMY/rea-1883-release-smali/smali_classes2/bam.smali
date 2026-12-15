.class public final Lbam;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:[J

.field public b:[Ljava/lang/Object;

.field public c:[J

.field public d:I

.field public e:I

.field public f:I

.field public g:I

.field private h:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 27
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lbap;->a:[J

    iput-object v0, p0, Lbam;->a:[J

    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    iput-object v0, p0, Lbam;->b:[Ljava/lang/Object;

    sget-object v0, Lbaq;->a:[J

    iput-object v0, p0, Lbam;->c:[J

    const v0, 0x7fffffff

    iput v0, p0, Lbam;->d:I

    iput v0, p0, Lbam;->e:I

    return-void
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lbap;->a:[J

    .line 5
    .line 6
    iput-object v0, p0, Lbam;->a:[J

    .line 7
    .line 8
    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    .line 9
    .line 10
    iput-object v0, p0, Lbam;->b:[Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v0, Lbaq;->a:[J

    .line 13
    .line 14
    iput-object v0, p0, Lbam;->c:[J

    .line 15
    .line 16
    const v0, 0x7fffffff

    .line 17
    .line 18
    .line 19
    iput v0, p0, Lbam;->d:I

    .line 20
    .line 21
    iput v0, p0, Lbam;->e:I

    .line 22
    .line 23
    invoke-direct {p0, p1}, Lbam;->d(I)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method private final c()V
    .locals 2

    .line 1
    iget v0, p0, Lbam;->f:I

    .line 2
    .line 3
    invoke-static {v0}, Lbap;->a(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget v1, p0, Lbam;->g:I

    .line 8
    .line 9
    sub-int/2addr v0, v1

    .line 10
    iput v0, p0, Lbam;->h:I

    .line 11
    .line 12
    return-void
.end method

.method private final d(I)V
    .locals 11

    .line 1
    const/4 v0, 0x7

    .line 2
    const/4 v1, 0x0

    .line 3
    if-lez p1, :cond_0

    .line 4
    .line 5
    sget-object v2, Lbap;->a:[J

    .line 6
    .line 7
    const/4 v2, -0x1

    .line 8
    invoke-static {p1}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    ushr-int/2addr v2, p1

    .line 13
    invoke-static {v0, v2}, Ljava/lang/Math;->max(II)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move p1, v1

    .line 19
    :goto_0
    iput p1, p0, Lbam;->f:I

    .line 20
    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    sget-object v2, Lbap;->a:[J

    .line 24
    .line 25
    move v3, v1

    .line 26
    goto :goto_1

    .line 27
    :cond_1
    add-int/lit8 v2, p1, 0xf

    .line 28
    .line 29
    shr-int/lit8 v2, v2, 0x3

    .line 30
    .line 31
    new-array v2, v2, [J

    .line 32
    .line 33
    const-wide v3, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    invoke-static {v2, v3, v4}, Lacsp;->E([JJ)V

    .line 39
    .line 40
    .line 41
    move v3, p1

    .line 42
    :goto_1
    iput-object v2, p0, Lbam;->a:[J

    .line 43
    .line 44
    ushr-int/lit8 v4, v3, 0x3

    .line 45
    .line 46
    and-int/2addr v3, v0

    .line 47
    shl-int/lit8 v3, v3, 0x3

    .line 48
    .line 49
    aget-wide v5, v2, v4

    .line 50
    .line 51
    const-wide/16 v7, 0xff

    .line 52
    .line 53
    shl-long/2addr v7, v3

    .line 54
    not-long v9, v7

    .line 55
    and-long/2addr v5, v9

    .line 56
    or-long/2addr v5, v7

    .line 57
    aput-wide v5, v2, v4

    .line 58
    .line 59
    invoke-direct {p0}, Lbam;->c()V

    .line 60
    .line 61
    .line 62
    if-nez p1, :cond_2

    .line 63
    .line 64
    sget-object p1, Lbav;->c:[Ljava/lang/Object;

    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_2
    new-array v0, p1, [Ljava/lang/Object;

    .line 68
    .line 69
    move v1, p1

    .line 70
    move-object p1, v0

    .line 71
    :goto_2
    iput-object p1, p0, Lbam;->b:[Ljava/lang/Object;

    .line 72
    .line 73
    if-nez v1, :cond_3

    .line 74
    .line 75
    sget-object p1, Lbaq;->a:[J

    .line 76
    .line 77
    goto :goto_3

    .line 78
    :cond_3
    new-array p1, v1, [J

    .line 79
    .line 80
    const-wide v0, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    invoke-static {p1, v0, v1}, Lacsp;->E([JJ)V

    .line 86
    .line 87
    .line 88
    :goto_3
    iput-object p1, p0, Lbam;->c:[J

    .line 89
    .line 90
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)I
    .locals 49

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p1}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    ushr-int/lit8 v2, v1, 0x10

    .line 8
    .line 9
    xor-int/2addr v1, v2

    .line 10
    const v2, -0x3361d2af    # -8.293031E7f

    .line 11
    .line 12
    .line 13
    mul-int/2addr v1, v2

    .line 14
    ushr-int/lit8 v3, v1, 0x10

    .line 15
    .line 16
    xor-int/2addr v1, v3

    .line 17
    ushr-int/lit8 v3, v1, 0x7

    .line 18
    .line 19
    iget v4, v0, Lbam;->f:I

    .line 20
    .line 21
    and-int/2addr v3, v4

    .line 22
    const/4 v5, -0x1

    .line 23
    const/4 v6, 0x0

    .line 24
    move v7, v5

    .line 25
    move v8, v6

    .line 26
    :goto_0
    and-int/lit8 v9, v1, 0x7f

    .line 27
    .line 28
    iget-object v10, v0, Lbam;->a:[J

    .line 29
    .line 30
    and-int/lit8 v11, v3, 0x7

    .line 31
    .line 32
    ushr-int/lit8 v12, v3, 0x3

    .line 33
    .line 34
    aget-wide v13, v10, v12

    .line 35
    .line 36
    shl-int/lit8 v11, v11, 0x3

    .line 37
    .line 38
    ushr-long/2addr v13, v11

    .line 39
    const/4 v15, 0x1

    .line 40
    add-int/2addr v12, v15

    .line 41
    aget-wide v16, v10, v12

    .line 42
    .line 43
    shl-long v16, v16, v15

    .line 44
    .line 45
    not-int v10, v11

    .line 46
    int-to-long v11, v9

    .line 47
    shl-long v16, v16, v10

    .line 48
    .line 49
    or-long v13, v13, v16

    .line 50
    .line 51
    const-wide v9, 0x101010101010101L

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    mul-long/2addr v11, v9

    .line 57
    xor-long v9, v13, v11

    .line 58
    .line 59
    const-wide v16, -0x101010101010101L

    .line 60
    .line 61
    .line 62
    .line 63
    .line 64
    add-long v16, v9, v16

    .line 65
    .line 66
    not-long v9, v9

    .line 67
    and-long v16, v16, v9

    .line 68
    .line 69
    const-wide v9, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    and-long v16, v16, v9

    .line 75
    .line 76
    :goto_1
    const-wide/16 v18, 0x0

    .line 77
    .line 78
    cmp-long v20, v16, v18

    .line 79
    .line 80
    const-wide/16 v21, -0x1

    .line 81
    .line 82
    if-eqz v20, :cond_0

    .line 83
    .line 84
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 85
    .line 86
    .line 87
    move-result v18

    .line 88
    ushr-int/lit8 v18, v18, 0x3

    .line 89
    .line 90
    add-int v18, v3, v18

    .line 91
    .line 92
    and-int v18, v18, v4

    .line 93
    .line 94
    move/from16 v20, v2

    .line 95
    .line 96
    iget-object v2, v0, Lbam;->b:[Ljava/lang/Object;

    .line 97
    .line 98
    aget-object v2, v2, v18

    .line 99
    .line 100
    move/from16 v23, v15

    .line 101
    .line 102
    move-object/from16 v15, p1

    .line 103
    .line 104
    invoke-static {v2, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    if-nez v2, :cond_25

    .line 109
    .line 110
    add-long v21, v16, v21

    .line 111
    .line 112
    and-long v16, v16, v21

    .line 113
    .line 114
    move/from16 v2, v20

    .line 115
    .line 116
    move/from16 v15, v23

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_0
    move/from16 v20, v2

    .line 120
    .line 121
    move-wide/from16 v16, v9

    .line 122
    .line 123
    move/from16 v23, v15

    .line 124
    .line 125
    move-object/from16 v15, p1

    .line 126
    .line 127
    not-long v9, v13

    .line 128
    const/4 v2, 0x7

    .line 129
    shl-long v24, v9, v2

    .line 130
    .line 131
    and-long v24, v13, v24

    .line 132
    .line 133
    and-long v24, v24, v16

    .line 134
    .line 135
    cmp-long v26, v24, v18

    .line 136
    .line 137
    move/from16 v27, v2

    .line 138
    .line 139
    const/16 v2, 0x8

    .line 140
    .line 141
    if-eqz v26, :cond_26

    .line 142
    .line 143
    if-ne v7, v5, :cond_1

    .line 144
    .line 145
    invoke-static/range {v24 .. v25}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 146
    .line 147
    .line 148
    move-result v7

    .line 149
    ushr-int/lit8 v7, v7, 0x3

    .line 150
    .line 151
    add-int/2addr v7, v3

    .line 152
    and-int/2addr v7, v4

    .line 153
    :cond_1
    const/16 v24, 0x6

    .line 154
    .line 155
    shl-long v9, v9, v24

    .line 156
    .line 157
    and-long/2addr v13, v9

    .line 158
    and-long v13, v13, v16

    .line 159
    .line 160
    cmp-long v9, v13, v18

    .line 161
    .line 162
    if-eqz v9, :cond_26

    .line 163
    .line 164
    iget v1, v0, Lbam;->h:I

    .line 165
    .line 166
    iget-object v3, v0, Lbam;->a:[J

    .line 167
    .line 168
    shr-int/lit8 v4, v7, 0x3

    .line 169
    .line 170
    aget-wide v4, v3, v4

    .line 171
    .line 172
    and-int/lit8 v8, v7, 0x7

    .line 173
    .line 174
    shl-int/lit8 v8, v8, 0x3

    .line 175
    .line 176
    shr-long/2addr v4, v8

    .line 177
    const-wide/16 v9, 0xff

    .line 178
    .line 179
    and-long/2addr v4, v9

    .line 180
    const-wide/16 v13, 0xfe

    .line 181
    .line 182
    cmp-long v4, v4, v13

    .line 183
    .line 184
    if-nez v4, :cond_2

    .line 185
    .line 186
    move/from16 v4, v23

    .line 187
    .line 188
    goto :goto_2

    .line 189
    :cond_2
    move v4, v6

    .line 190
    :goto_2
    if-nez v1, :cond_24

    .line 191
    .line 192
    if-nez v4, :cond_23

    .line 193
    .line 194
    invoke-virtual {v15}, Ljava/lang/Object;->hashCode()I

    .line 195
    .line 196
    .line 197
    move-result v1

    .line 198
    ushr-int/lit8 v3, v1, 0x10

    .line 199
    .line 200
    xor-int/2addr v1, v3

    .line 201
    mul-int v1, v1, v20

    .line 202
    .line 203
    ushr-int/lit8 v3, v1, 0x10

    .line 204
    .line 205
    iget v4, v0, Lbam;->f:I

    .line 206
    .line 207
    const v11, 0x7fffffff

    .line 208
    .line 209
    .line 210
    if-le v4, v2, :cond_16

    .line 211
    .line 212
    iget v12, v0, Lbam;->g:I

    .line 213
    .line 214
    move/from16 v24, v2

    .line 215
    .line 216
    move/from16 p1, v3

    .line 217
    .line 218
    int-to-long v2, v12

    .line 219
    const-wide/32 v25, 0x7fffffff

    .line 220
    .line 221
    .line 222
    int-to-long v7, v4

    .line 223
    const/4 v15, 0x5

    .line 224
    shl-long/2addr v2, v15

    .line 225
    const-wide/16 v28, 0x19

    .line 226
    .line 227
    mul-long v7, v7, v28

    .line 228
    .line 229
    cmp-long v2, v2, v7

    .line 230
    .line 231
    if-gtz v2, :cond_17

    .line 232
    .line 233
    iget-object v2, v0, Lbam;->a:[J

    .line 234
    .line 235
    if-nez v12, :cond_3

    .line 236
    .line 237
    move-wide/from16 v7, v16

    .line 238
    .line 239
    invoke-static {v2, v7, v8}, Lacsp;->E([JJ)V

    .line 240
    .line 241
    .line 242
    iget-object v2, v0, Lbam;->a:[J

    .line 243
    .line 244
    iget v3, v0, Lbam;->f:I

    .line 245
    .line 246
    ushr-int/lit8 v4, v3, 0x3

    .line 247
    .line 248
    and-int/lit8 v3, v3, 0x7

    .line 249
    .line 250
    shl-int/lit8 v3, v3, 0x3

    .line 251
    .line 252
    aget-wide v7, v2, v4

    .line 253
    .line 254
    move-wide/from16 v28, v9

    .line 255
    .line 256
    shl-long v9, v28, v3

    .line 257
    .line 258
    move-wide/from16 v30, v13

    .line 259
    .line 260
    not-long v13, v9

    .line 261
    and-long/2addr v7, v13

    .line 262
    or-long/2addr v7, v9

    .line 263
    aput-wide v7, v2, v4

    .line 264
    .line 265
    iput v11, v0, Lbam;->d:I

    .line 266
    .line 267
    iput v11, v0, Lbam;->e:I

    .line 268
    .line 269
    invoke-direct {v0}, Lbam;->c()V

    .line 270
    .line 271
    .line 272
    goto/16 :goto_10

    .line 273
    .line 274
    :cond_3
    move-wide/from16 v28, v9

    .line 275
    .line 276
    move-wide/from16 v30, v13

    .line 277
    .line 278
    if-eqz v2, :cond_15

    .line 279
    .line 280
    iget-object v3, v0, Lbam;->b:[Ljava/lang/Object;

    .line 281
    .line 282
    iget-object v7, v0, Lbam;->c:[J

    .line 283
    .line 284
    new-array v8, v4, [J

    .line 285
    .line 286
    const-wide v9, 0x7fffffff7fffffffL

    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    invoke-static {v8, v6, v4, v9, v10}, Ljava/util/Arrays;->fill([JIIJ)V

    .line 292
    .line 293
    .line 294
    add-int/lit8 v9, v4, 0x7

    .line 295
    .line 296
    shr-int/lit8 v9, v9, 0x3

    .line 297
    .line 298
    move v10, v6

    .line 299
    :goto_3
    if-ge v10, v9, :cond_4

    .line 300
    .line 301
    aget-wide v12, v2, v10

    .line 302
    .line 303
    const-wide v16, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 304
    .line 305
    .line 306
    .line 307
    .line 308
    and-long v12, v12, v16

    .line 309
    .line 310
    not-long v14, v12

    .line 311
    ushr-long v12, v12, v27

    .line 312
    .line 313
    add-long/2addr v14, v12

    .line 314
    const-wide v12, -0x101010101010102L

    .line 315
    .line 316
    .line 317
    .line 318
    .line 319
    and-long/2addr v14, v12

    .line 320
    aput-wide v14, v2, v10

    .line 321
    .line 322
    add-int/lit8 v10, v10, 0x1

    .line 323
    .line 324
    goto :goto_3

    .line 325
    :cond_4
    invoke-static {v2}, Lacsp;->k([J)I

    .line 326
    .line 327
    .line 328
    move-result v9

    .line 329
    add-int/lit8 v10, v9, -0x1

    .line 330
    .line 331
    aget-wide v12, v2, v10

    .line 332
    .line 333
    const-wide v14, 0xffffffffffffffL

    .line 334
    .line 335
    .line 336
    .line 337
    .line 338
    and-long/2addr v12, v14

    .line 339
    const-wide/high16 v14, -0x100000000000000L

    .line 340
    .line 341
    or-long/2addr v12, v14

    .line 342
    aput-wide v12, v2, v10

    .line 343
    .line 344
    aget-wide v12, v2, v6

    .line 345
    .line 346
    aput-wide v12, v2, v9

    .line 347
    .line 348
    iget v9, v0, Lbam;->g:I

    .line 349
    .line 350
    move v10, v6

    .line 351
    :goto_4
    if-eq v10, v4, :cond_f

    .line 352
    .line 353
    shr-int/lit8 v14, v10, 0x3

    .line 354
    .line 355
    aget-wide v14, v2, v14

    .line 356
    .line 357
    and-int/lit8 v21, v10, 0x7

    .line 358
    .line 359
    shl-int/lit8 v21, v21, 0x3

    .line 360
    .line 361
    shr-long v14, v14, v21

    .line 362
    .line 363
    and-long v14, v14, v28

    .line 364
    .line 365
    const-wide/16 v32, 0x80

    .line 366
    .line 367
    cmp-long v22, v14, v32

    .line 368
    .line 369
    if-eqz v22, :cond_5

    .line 370
    .line 371
    cmp-long v14, v14, v30

    .line 372
    .line 373
    if-eqz v14, :cond_6

    .line 374
    .line 375
    :cond_5
    add-int/lit8 v10, v10, 0x1

    .line 376
    .line 377
    move/from16 v45, v1

    .line 378
    .line 379
    move-object/from16 v46, v2

    .line 380
    .line 381
    move/from16 v40, v6

    .line 382
    .line 383
    move-object v5, v7

    .line 384
    goto/16 :goto_7

    .line 385
    .line 386
    :cond_6
    add-int/lit8 v9, v9, -0x1

    .line 387
    .line 388
    aget-object v14, v3, v10

    .line 389
    .line 390
    if-eqz v14, :cond_7

    .line 391
    .line 392
    invoke-virtual {v14}, Ljava/lang/Object;->hashCode()I

    .line 393
    .line 394
    .line 395
    move-result v14

    .line 396
    goto :goto_5

    .line 397
    :cond_7
    move v14, v6

    .line 398
    :goto_5
    ushr-int/lit8 v15, v14, 0x10

    .line 399
    .line 400
    xor-int/2addr v14, v15

    .line 401
    mul-int v14, v14, v20

    .line 402
    .line 403
    ushr-int/lit8 v15, v14, 0x10

    .line 404
    .line 405
    xor-int/2addr v14, v15

    .line 406
    and-int/lit8 v15, v14, 0x7f

    .line 407
    .line 408
    ushr-int/lit8 v14, v14, 0x7

    .line 409
    .line 410
    and-int/2addr v14, v4

    .line 411
    move/from16 v34, v6

    .line 412
    .line 413
    move/from16 v22, v14

    .line 414
    .line 415
    :goto_6
    ushr-int/lit8 v35, v22, 0x3

    .line 416
    .line 417
    and-int/lit8 v36, v22, 0x7

    .line 418
    .line 419
    const/16 v37, 0x1f

    .line 420
    .line 421
    shl-int/lit8 v5, v36, 0x3

    .line 422
    .line 423
    aget-wide v38, v2, v35

    .line 424
    .line 425
    ushr-long v38, v38, v5

    .line 426
    .line 427
    add-int/lit8 v35, v35, 0x1

    .line 428
    .line 429
    aget-wide v35, v2, v35

    .line 430
    .line 431
    shl-long v35, v35, v23

    .line 432
    .line 433
    not-int v5, v5

    .line 434
    shl-long v35, v35, v5

    .line 435
    .line 436
    move/from16 v40, v6

    .line 437
    .line 438
    move-object v5, v7

    .line 439
    or-long v6, v38, v35

    .line 440
    .line 441
    const-wide v35, 0xffffffffL

    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    not-long v12, v6

    .line 447
    shl-long v12, v12, v27

    .line 448
    .line 449
    and-long/2addr v6, v12

    .line 450
    const-wide v16, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 451
    .line 452
    .line 453
    .line 454
    .line 455
    and-long v6, v6, v16

    .line 456
    .line 457
    cmp-long v12, v6, v18

    .line 458
    .line 459
    if-eqz v12, :cond_e

    .line 460
    .line 461
    int-to-long v12, v15

    .line 462
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 463
    .line 464
    .line 465
    move-result v6

    .line 466
    ushr-int/lit8 v6, v6, 0x3

    .line 467
    .line 468
    add-int v22, v22, v6

    .line 469
    .line 470
    and-int v6, v22, v4

    .line 471
    .line 472
    sub-int v7, v6, v14

    .line 473
    .line 474
    and-int/2addr v7, v4

    .line 475
    shr-int/lit8 v7, v7, 0x3

    .line 476
    .line 477
    sub-int v14, v10, v14

    .line 478
    .line 479
    and-int/2addr v14, v4

    .line 480
    shr-int/lit8 v14, v14, 0x3

    .line 481
    .line 482
    const/16 v15, 0x20

    .line 483
    .line 484
    if-ne v7, v14, :cond_a

    .line 485
    .line 486
    shl-long v6, v28, v21

    .line 487
    .line 488
    ushr-int/lit8 v14, v10, 0x3

    .line 489
    .line 490
    not-long v6, v6

    .line 491
    aget-wide v32, v2, v14

    .line 492
    .line 493
    and-long v32, v32, v6

    .line 494
    .line 495
    shl-long v12, v12, v21

    .line 496
    .line 497
    or-long v32, v32, v12

    .line 498
    .line 499
    aput-wide v32, v2, v14

    .line 500
    .line 501
    aget-wide v6, v8, v10

    .line 502
    .line 503
    const-wide v12, 0x7fffffff7fffffffL

    .line 504
    .line 505
    .line 506
    .line 507
    .line 508
    cmp-long v6, v6, v12

    .line 509
    .line 510
    if-nez v6, :cond_8

    .line 511
    .line 512
    int-to-long v6, v10

    .line 513
    shl-long v12, v6, v15

    .line 514
    .line 515
    or-long/2addr v12, v6

    .line 516
    aput-wide v12, v8, v10

    .line 517
    .line 518
    :cond_8
    invoke-static {v2}, Lacsp;->k([J)I

    .line 519
    .line 520
    .line 521
    move-result v6

    .line 522
    aget-wide v12, v2, v40

    .line 523
    .line 524
    aput-wide v12, v2, v6

    .line 525
    .line 526
    if-eqz v9, :cond_9

    .line 527
    .line 528
    add-int/lit8 v10, v10, 0x1

    .line 529
    .line 530
    move/from16 v45, v1

    .line 531
    .line 532
    move-object/from16 v46, v2

    .line 533
    .line 534
    :goto_7
    move-object/from16 v43, v8

    .line 535
    .line 536
    goto/16 :goto_b

    .line 537
    .line 538
    :cond_9
    move/from16 v45, v1

    .line 539
    .line 540
    move-object/from16 v43, v8

    .line 541
    .line 542
    goto/16 :goto_c

    .line 543
    .line 544
    :cond_a
    move-wide/from16 v38, v12

    .line 545
    .line 546
    int-to-long v11, v10

    .line 547
    int-to-long v13, v6

    .line 548
    ushr-int/lit8 v22, v6, 0x3

    .line 549
    .line 550
    shr-int/lit8 v34, v6, 0x3

    .line 551
    .line 552
    aget-wide v41, v2, v34

    .line 553
    .line 554
    and-int/lit8 v34, v6, 0x7

    .line 555
    .line 556
    shl-int/lit8 v34, v34, 0x3

    .line 557
    .line 558
    shl-long v38, v38, v34

    .line 559
    .line 560
    move-object/from16 v43, v8

    .line 561
    .line 562
    shl-long v7, v28, v34

    .line 563
    .line 564
    not-long v7, v7

    .line 565
    shr-long v41, v41, v34

    .line 566
    .line 567
    and-long v41, v41, v28

    .line 568
    .line 569
    cmp-long v34, v41, v32

    .line 570
    .line 571
    const-wide v41, -0x100000000L

    .line 572
    .line 573
    .line 574
    .line 575
    .line 576
    if-nez v34, :cond_c

    .line 577
    .line 578
    shl-long/2addr v11, v15

    .line 579
    move/from16 v45, v1

    .line 580
    .line 581
    move-object/from16 v46, v2

    .line 582
    .line 583
    shl-long v1, v28, v21

    .line 584
    .line 585
    ushr-int/lit8 v34, v10, 0x3

    .line 586
    .line 587
    not-long v1, v1

    .line 588
    aget-wide v47, v46, v22

    .line 589
    .line 590
    and-long v47, v47, v7

    .line 591
    .line 592
    or-long v47, v47, v38

    .line 593
    .line 594
    aput-wide v47, v46, v22

    .line 595
    .line 596
    aget-wide v7, v46, v34

    .line 597
    .line 598
    and-long/2addr v7, v1

    .line 599
    shl-long v32, v32, v21

    .line 600
    .line 601
    or-long v7, v7, v32

    .line 602
    .line 603
    aput-wide v7, v46, v34

    .line 604
    .line 605
    aget-object v1, v3, v10

    .line 606
    .line 607
    aput-object v1, v3, v6

    .line 608
    .line 609
    const/4 v1, 0x0

    .line 610
    aput-object v1, v3, v10

    .line 611
    .line 612
    aget-wide v1, v5, v10

    .line 613
    .line 614
    aput-wide v1, v5, v6

    .line 615
    .line 616
    const-wide v1, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    aput-wide v1, v5, v10

    .line 622
    .line 623
    aget-wide v1, v43, v10

    .line 624
    .line 625
    shr-long/2addr v1, v15

    .line 626
    and-long v1, v1, v35

    .line 627
    .line 628
    long-to-int v1, v1

    .line 629
    const v7, 0x7fffffff

    .line 630
    .line 631
    .line 632
    if-eq v1, v7, :cond_b

    .line 633
    .line 634
    aget-wide v21, v43, v1

    .line 635
    .line 636
    and-long v21, v21, v41

    .line 637
    .line 638
    or-long v21, v21, v13

    .line 639
    .line 640
    aput-wide v21, v43, v1

    .line 641
    .line 642
    aget-wide v1, v43, v10

    .line 643
    .line 644
    and-long v1, v1, v35

    .line 645
    .line 646
    or-long v1, v1, v41

    .line 647
    .line 648
    aput-wide v1, v43, v10

    .line 649
    .line 650
    goto :goto_8

    .line 651
    :cond_b
    const-wide v1, 0x7fffffff00000000L

    .line 652
    .line 653
    .line 654
    .line 655
    .line 656
    or-long/2addr v13, v1

    .line 657
    aput-wide v13, v43, v10

    .line 658
    .line 659
    :goto_8
    or-long v11, v11, v25

    .line 660
    .line 661
    aput-wide v11, v43, v6

    .line 662
    .line 663
    goto :goto_a

    .line 664
    :cond_c
    move/from16 v45, v1

    .line 665
    .line 666
    move-object/from16 v46, v2

    .line 667
    .line 668
    move-wide v1, v7

    .line 669
    shl-long v32, v13, v15

    .line 670
    .line 671
    aget-wide v47, v46, v22

    .line 672
    .line 673
    and-long v47, v47, v1

    .line 674
    .line 675
    or-long v47, v47, v38

    .line 676
    .line 677
    aput-wide v47, v46, v22

    .line 678
    .line 679
    aget-object v1, v3, v6

    .line 680
    .line 681
    aget-object v2, v3, v10

    .line 682
    .line 683
    aput-object v2, v3, v6

    .line 684
    .line 685
    aput-object v1, v3, v10

    .line 686
    .line 687
    aget-wide v1, v5, v6

    .line 688
    .line 689
    aget-wide v21, v5, v10

    .line 690
    .line 691
    aput-wide v21, v5, v6

    .line 692
    .line 693
    aput-wide v1, v5, v10

    .line 694
    .line 695
    aget-wide v1, v43, v10

    .line 696
    .line 697
    shr-long/2addr v1, v15

    .line 698
    and-long v1, v1, v35

    .line 699
    .line 700
    long-to-int v1, v1

    .line 701
    const v7, 0x7fffffff

    .line 702
    .line 703
    .line 704
    if-eq v1, v7, :cond_d

    .line 705
    .line 706
    aget-wide v21, v43, v1

    .line 707
    .line 708
    and-long v21, v21, v41

    .line 709
    .line 710
    or-long v21, v21, v13

    .line 711
    .line 712
    aput-wide v21, v43, v1

    .line 713
    .line 714
    aget-wide v13, v43, v10

    .line 715
    .line 716
    and-long v13, v13, v35

    .line 717
    .line 718
    or-long v32, v32, v13

    .line 719
    .line 720
    aput-wide v32, v43, v10

    .line 721
    .line 722
    goto :goto_9

    .line 723
    :cond_d
    or-long v32, v32, v13

    .line 724
    .line 725
    aput-wide v32, v43, v10

    .line 726
    .line 727
    move v1, v10

    .line 728
    :goto_9
    int-to-long v1, v1

    .line 729
    shl-long/2addr v1, v15

    .line 730
    or-long/2addr v1, v11

    .line 731
    aput-wide v1, v43, v6

    .line 732
    .line 733
    add-int/lit8 v10, v10, -0x1

    .line 734
    .line 735
    :goto_a
    invoke-static/range {v46 .. v46}, Lacsp;->k([J)I

    .line 736
    .line 737
    .line 738
    move-result v1

    .line 739
    aget-wide v11, v46, v40

    .line 740
    .line 741
    aput-wide v11, v46, v1

    .line 742
    .line 743
    if-eqz v9, :cond_10

    .line 744
    .line 745
    add-int/lit8 v10, v10, 0x1

    .line 746
    .line 747
    :goto_b
    move-object v7, v5

    .line 748
    move/from16 v6, v40

    .line 749
    .line 750
    move-object/from16 v8, v43

    .line 751
    .line 752
    move/from16 v1, v45

    .line 753
    .line 754
    move-object/from16 v2, v46

    .line 755
    .line 756
    goto/16 :goto_4

    .line 757
    .line 758
    :cond_e
    add-int/lit8 v34, v34, 0x8

    .line 759
    .line 760
    add-int v22, v22, v34

    .line 761
    .line 762
    and-int v22, v22, v4

    .line 763
    .line 764
    move-object v7, v5

    .line 765
    move/from16 v6, v40

    .line 766
    .line 767
    goto/16 :goto_6

    .line 768
    .line 769
    :cond_f
    move/from16 v45, v1

    .line 770
    .line 771
    move/from16 v40, v6

    .line 772
    .line 773
    move-object/from16 v43, v8

    .line 774
    .line 775
    const-wide v35, 0xffffffffL

    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    const/16 v37, 0x1f

    .line 781
    .line 782
    :cond_10
    :goto_c
    invoke-direct {v0}, Lbam;->c()V

    .line 783
    .line 784
    .line 785
    iget-object v1, v0, Lbam;->c:[J

    .line 786
    .line 787
    array-length v2, v1

    .line 788
    move/from16 v3, v40

    .line 789
    .line 790
    :goto_d
    if-ge v3, v2, :cond_13

    .line 791
    .line 792
    aget-wide v4, v1, v3

    .line 793
    .line 794
    shr-long v8, v4, v37

    .line 795
    .line 796
    and-long v8, v8, v25

    .line 797
    .line 798
    and-long v10, v4, v25

    .line 799
    .line 800
    const-wide/high16 v12, -0x4000000000000000L    # -2.0

    .line 801
    .line 802
    and-long/2addr v4, v12

    .line 803
    long-to-int v6, v8

    .line 804
    const v7, 0x7fffffff

    .line 805
    .line 806
    .line 807
    if-ne v6, v7, :cond_11

    .line 808
    .line 809
    move v6, v7

    .line 810
    goto :goto_e

    .line 811
    :cond_11
    aget-wide v8, v43, v6

    .line 812
    .line 813
    and-long v8, v8, v35

    .line 814
    .line 815
    long-to-int v6, v8

    .line 816
    :goto_e
    long-to-int v8, v10

    .line 817
    int-to-long v9, v6

    .line 818
    or-long/2addr v4, v9

    .line 819
    shl-long v4, v4, v37

    .line 820
    .line 821
    if-ne v8, v7, :cond_12

    .line 822
    .line 823
    const v6, 0x7fffffff

    .line 824
    .line 825
    .line 826
    goto :goto_f

    .line 827
    :cond_12
    aget-wide v8, v43, v8

    .line 828
    .line 829
    and-long v8, v8, v35

    .line 830
    .line 831
    long-to-int v6, v8

    .line 832
    :goto_f
    int-to-long v8, v6

    .line 833
    or-long/2addr v4, v8

    .line 834
    aput-wide v4, v1, v3

    .line 835
    .line 836
    add-int/lit8 v3, v3, 0x1

    .line 837
    .line 838
    goto :goto_d

    .line 839
    :cond_13
    iget v1, v0, Lbam;->d:I

    .line 840
    .line 841
    const v7, 0x7fffffff

    .line 842
    .line 843
    .line 844
    if-eq v1, v7, :cond_14

    .line 845
    .line 846
    aget-wide v1, v43, v1

    .line 847
    .line 848
    and-long v1, v1, v35

    .line 849
    .line 850
    long-to-int v1, v1

    .line 851
    iput v1, v0, Lbam;->d:I

    .line 852
    .line 853
    :cond_14
    iget v1, v0, Lbam;->e:I

    .line 854
    .line 855
    if-eq v1, v7, :cond_20

    .line 856
    .line 857
    aget-wide v1, v43, v1

    .line 858
    .line 859
    and-long v1, v1, v35

    .line 860
    .line 861
    long-to-int v1, v1

    .line 862
    iput v1, v0, Lbam;->e:I

    .line 863
    .line 864
    goto/16 :goto_18

    .line 865
    .line 866
    :cond_15
    :goto_10
    move/from16 v45, v1

    .line 867
    .line 868
    move/from16 v40, v6

    .line 869
    .line 870
    goto/16 :goto_18

    .line 871
    .line 872
    :cond_16
    move/from16 v24, v2

    .line 873
    .line 874
    move/from16 p1, v3

    .line 875
    .line 876
    const-wide/32 v25, 0x7fffffff

    .line 877
    .line 878
    .line 879
    :cond_17
    move/from16 v45, v1

    .line 880
    .line 881
    move/from16 v40, v6

    .line 882
    .line 883
    move-wide/from16 v28, v9

    .line 884
    .line 885
    move-wide/from16 v30, v13

    .line 886
    .line 887
    const/16 v37, 0x1f

    .line 888
    .line 889
    sget-object v1, Lbap;->a:[J

    .line 890
    .line 891
    iget-object v1, v0, Lbam;->a:[J

    .line 892
    .line 893
    iget-object v2, v0, Lbam;->b:[Ljava/lang/Object;

    .line 894
    .line 895
    iget-object v3, v0, Lbam;->c:[J

    .line 896
    .line 897
    iget v5, v0, Lbam;->f:I

    .line 898
    .line 899
    new-array v5, v5, [I

    .line 900
    .line 901
    invoke-static {v4}, Lbap;->b(I)I

    .line 902
    .line 903
    .line 904
    move-result v4

    .line 905
    invoke-direct {v0, v4}, Lbam;->d(I)V

    .line 906
    .line 907
    .line 908
    iget-object v4, v0, Lbam;->a:[J

    .line 909
    .line 910
    iget-object v6, v0, Lbam;->b:[Ljava/lang/Object;

    .line 911
    .line 912
    iget-object v8, v0, Lbam;->c:[J

    .line 913
    .line 914
    iget v9, v0, Lbam;->f:I

    .line 915
    .line 916
    array-length v10, v1

    .line 917
    add-int/lit8 v10, v10, -0x2

    .line 918
    .line 919
    move/from16 v11, v40

    .line 920
    .line 921
    :goto_11
    if-gt v11, v10, :cond_1b

    .line 922
    .line 923
    aget-wide v12, v1, v11

    .line 924
    .line 925
    not-long v12, v12

    .line 926
    const-wide v16, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    and-long v12, v12, v16

    .line 932
    .line 933
    :goto_12
    cmp-long v14, v12, v18

    .line 934
    .line 935
    if-eqz v14, :cond_1a

    .line 936
    .line 937
    shl-int/lit8 v14, v11, 0x3

    .line 938
    .line 939
    invoke-static {v12, v13}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 940
    .line 941
    .line 942
    move-result v15

    .line 943
    ushr-int/lit8 v15, v15, 0x3

    .line 944
    .line 945
    add-int/2addr v14, v15

    .line 946
    aget-object v15, v2, v14

    .line 947
    .line 948
    if-eqz v15, :cond_18

    .line 949
    .line 950
    invoke-virtual {v15}, Ljava/lang/Object;->hashCode()I

    .line 951
    .line 952
    .line 953
    move-result v32

    .line 954
    goto :goto_13

    .line 955
    :cond_18
    move/from16 v32, v40

    .line 956
    .line 957
    :goto_13
    ushr-int/lit8 v33, v32, 0x10

    .line 958
    .line 959
    xor-int v32, v32, v33

    .line 960
    .line 961
    mul-int v32, v32, v20

    .line 962
    .line 963
    ushr-int/lit8 v33, v32, 0x10

    .line 964
    .line 965
    xor-int v32, v32, v33

    .line 966
    .line 967
    ushr-int/lit8 v33, v32, 0x7

    .line 968
    .line 969
    and-int v33, v33, v9

    .line 970
    .line 971
    move/from16 v34, v40

    .line 972
    .line 973
    :goto_14
    ushr-int/lit8 v35, v33, 0x3

    .line 974
    .line 975
    and-int/lit8 v36, v33, 0x7

    .line 976
    .line 977
    shl-int/lit8 v7, v36, 0x3

    .line 978
    .line 979
    aget-wide v38, v4, v35

    .line 980
    .line 981
    ushr-long v38, v38, v7

    .line 982
    .line 983
    add-int/lit8 v35, v35, 0x1

    .line 984
    .line 985
    aget-wide v35, v4, v35

    .line 986
    .line 987
    shl-long v35, v35, v23

    .line 988
    .line 989
    not-int v7, v7

    .line 990
    shl-long v35, v35, v7

    .line 991
    .line 992
    move-object v7, v1

    .line 993
    move-object/from16 v41, v2

    .line 994
    .line 995
    or-long v1, v38, v35

    .line 996
    .line 997
    move-object/from16 v35, v3

    .line 998
    .line 999
    move-object/from16 v36, v4

    .line 1000
    .line 1001
    not-long v3, v1

    .line 1002
    shl-long v3, v3, v27

    .line 1003
    .line 1004
    and-long/2addr v1, v3

    .line 1005
    const-wide v16, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    and-long v1, v1, v16

    .line 1011
    .line 1012
    cmp-long v3, v1, v18

    .line 1013
    .line 1014
    if-eqz v3, :cond_19

    .line 1015
    .line 1016
    invoke-static {v1, v2}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 1017
    .line 1018
    .line 1019
    move-result v1

    .line 1020
    ushr-int/lit8 v1, v1, 0x3

    .line 1021
    .line 1022
    add-int v33, v33, v1

    .line 1023
    .line 1024
    and-int v33, v33, v9

    .line 1025
    .line 1026
    and-int/lit8 v1, v32, 0x7f

    .line 1027
    .line 1028
    ushr-int/lit8 v2, v33, 0x3

    .line 1029
    .line 1030
    and-int/lit8 v3, v33, 0x7

    .line 1031
    .line 1032
    shl-int/lit8 v3, v3, 0x3

    .line 1033
    .line 1034
    aget-wide v38, v36, v2

    .line 1035
    .line 1036
    move v4, v2

    .line 1037
    move/from16 v32, v3

    .line 1038
    .line 1039
    shl-long v2, v28, v32

    .line 1040
    .line 1041
    not-long v2, v2

    .line 1042
    and-long v38, v38, v2

    .line 1043
    .line 1044
    int-to-long v1, v1

    .line 1045
    shl-long v1, v1, v32

    .line 1046
    .line 1047
    or-long v38, v38, v1

    .line 1048
    .line 1049
    aput-wide v38, v36, v4

    .line 1050
    .line 1051
    add-int/lit8 v1, v33, -0x7

    .line 1052
    .line 1053
    and-int/2addr v1, v9

    .line 1054
    add-int/lit8 v1, v1, 0x7

    .line 1055
    .line 1056
    shr-int/lit8 v1, v1, 0x3

    .line 1057
    .line 1058
    aput-wide v38, v36, v1

    .line 1059
    .line 1060
    aput-object v15, v6, v33

    .line 1061
    .line 1062
    aget-wide v1, v35, v14

    .line 1063
    .line 1064
    aput-wide v1, v8, v33

    .line 1065
    .line 1066
    aput v33, v5, v14

    .line 1067
    .line 1068
    add-long v1, v12, v21

    .line 1069
    .line 1070
    and-long/2addr v12, v1

    .line 1071
    move-object v1, v7

    .line 1072
    move-object/from16 v3, v35

    .line 1073
    .line 1074
    move-object/from16 v4, v36

    .line 1075
    .line 1076
    move-object/from16 v2, v41

    .line 1077
    .line 1078
    goto/16 :goto_12

    .line 1079
    .line 1080
    :cond_19
    add-int/lit8 v34, v34, 0x8

    .line 1081
    .line 1082
    add-int v33, v33, v34

    .line 1083
    .line 1084
    and-int v33, v33, v9

    .line 1085
    .line 1086
    move-object v1, v7

    .line 1087
    move-object/from16 v3, v35

    .line 1088
    .line 1089
    move-object/from16 v4, v36

    .line 1090
    .line 1091
    move-object/from16 v2, v41

    .line 1092
    .line 1093
    goto :goto_14

    .line 1094
    :cond_1a
    add-int/lit8 v11, v11, 0x1

    .line 1095
    .line 1096
    goto/16 :goto_11

    .line 1097
    .line 1098
    :cond_1b
    iget-object v1, v0, Lbam;->c:[J

    .line 1099
    .line 1100
    array-length v2, v1

    .line 1101
    move/from16 v3, v40

    .line 1102
    .line 1103
    :goto_15
    if-ge v3, v2, :cond_1e

    .line 1104
    .line 1105
    aget-wide v6, v1, v3

    .line 1106
    .line 1107
    shr-long v8, v6, v37

    .line 1108
    .line 1109
    and-long v10, v6, v25

    .line 1110
    .line 1111
    const-wide/high16 v12, -0x4000000000000000L    # -2.0

    .line 1112
    .line 1113
    and-long/2addr v6, v12

    .line 1114
    and-long v8, v8, v25

    .line 1115
    .line 1116
    long-to-int v4, v8

    .line 1117
    const v8, 0x7fffffff

    .line 1118
    .line 1119
    .line 1120
    if-ne v4, v8, :cond_1c

    .line 1121
    .line 1122
    move v4, v8

    .line 1123
    goto :goto_16

    .line 1124
    :cond_1c
    aget v44, v5, v4

    .line 1125
    .line 1126
    move/from16 v4, v44

    .line 1127
    .line 1128
    :goto_16
    long-to-int v9, v10

    .line 1129
    int-to-long v10, v4

    .line 1130
    or-long/2addr v6, v10

    .line 1131
    shl-long v6, v6, v37

    .line 1132
    .line 1133
    if-ne v9, v8, :cond_1d

    .line 1134
    .line 1135
    move v4, v8

    .line 1136
    goto :goto_17

    .line 1137
    :cond_1d
    aget v44, v5, v9

    .line 1138
    .line 1139
    move/from16 v4, v44

    .line 1140
    .line 1141
    :goto_17
    int-to-long v9, v4

    .line 1142
    or-long/2addr v6, v9

    .line 1143
    aput-wide v6, v1, v3

    .line 1144
    .line 1145
    add-int/lit8 v3, v3, 0x1

    .line 1146
    .line 1147
    goto :goto_15

    .line 1148
    :cond_1e
    const v8, 0x7fffffff

    .line 1149
    .line 1150
    .line 1151
    iget v1, v0, Lbam;->d:I

    .line 1152
    .line 1153
    if-eq v1, v8, :cond_1f

    .line 1154
    .line 1155
    aget v1, v5, v1

    .line 1156
    .line 1157
    iput v1, v0, Lbam;->d:I

    .line 1158
    .line 1159
    :cond_1f
    iget v1, v0, Lbam;->e:I

    .line 1160
    .line 1161
    if-eq v1, v8, :cond_20

    .line 1162
    .line 1163
    aget v1, v5, v1

    .line 1164
    .line 1165
    iput v1, v0, Lbam;->e:I

    .line 1166
    .line 1167
    :cond_20
    :goto_18
    xor-int v1, v45, p1

    .line 1168
    .line 1169
    iget-object v2, v0, Lbam;->a:[J

    .line 1170
    .line 1171
    iget v4, v0, Lbam;->f:I

    .line 1172
    .line 1173
    ushr-int/lit8 v3, v1, 0x7

    .line 1174
    .line 1175
    and-int/2addr v3, v4

    .line 1176
    move/from16 v5, v40

    .line 1177
    .line 1178
    :goto_19
    ushr-int/lit8 v6, v3, 0x3

    .line 1179
    .line 1180
    and-int/lit8 v7, v3, 0x7

    .line 1181
    .line 1182
    shl-int/lit8 v7, v7, 0x3

    .line 1183
    .line 1184
    aget-wide v8, v2, v6

    .line 1185
    .line 1186
    ushr-long/2addr v8, v7

    .line 1187
    add-int/lit8 v6, v6, 0x1

    .line 1188
    .line 1189
    aget-wide v10, v2, v6

    .line 1190
    .line 1191
    shl-long v10, v10, v23

    .line 1192
    .line 1193
    not-int v6, v7

    .line 1194
    shl-long/2addr v10, v6

    .line 1195
    or-long/2addr v8, v10

    .line 1196
    not-long v6, v8

    .line 1197
    shl-long v6, v6, v27

    .line 1198
    .line 1199
    and-long/2addr v8, v6

    .line 1200
    const-wide v16, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 1201
    .line 1202
    .line 1203
    .line 1204
    .line 1205
    and-long v8, v8, v16

    .line 1206
    .line 1207
    cmp-long v6, v8, v18

    .line 1208
    .line 1209
    if-eqz v6, :cond_22

    .line 1210
    .line 1211
    invoke-static {v8, v9}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 1212
    .line 1213
    .line 1214
    move-result v5

    .line 1215
    ushr-int/lit8 v5, v5, 0x3

    .line 1216
    .line 1217
    add-int/2addr v3, v5

    .line 1218
    and-int v18, v3, v4

    .line 1219
    .line 1220
    shr-int/lit8 v3, v18, 0x3

    .line 1221
    .line 1222
    aget-wide v5, v2, v3

    .line 1223
    .line 1224
    and-int/lit8 v3, v18, 0x7

    .line 1225
    .line 1226
    shl-int/lit8 v3, v3, 0x3

    .line 1227
    .line 1228
    shr-long/2addr v5, v3

    .line 1229
    and-long v5, v5, v28

    .line 1230
    .line 1231
    cmp-long v5, v5, v30

    .line 1232
    .line 1233
    if-nez v5, :cond_21

    .line 1234
    .line 1235
    move/from16 v6, v40

    .line 1236
    .line 1237
    goto :goto_1a

    .line 1238
    :cond_21
    move/from16 v6, v23

    .line 1239
    .line 1240
    :goto_1a
    and-int/lit8 v1, v1, 0x7f

    .line 1241
    .line 1242
    ushr-int/lit8 v5, v18, 0x3

    .line 1243
    .line 1244
    aget-wide v7, v2, v5

    .line 1245
    .line 1246
    shl-long v9, v28, v3

    .line 1247
    .line 1248
    not-long v9, v9

    .line 1249
    and-long/2addr v7, v9

    .line 1250
    int-to-long v9, v1

    .line 1251
    shl-long/2addr v9, v3

    .line 1252
    or-long/2addr v7, v9

    .line 1253
    aput-wide v7, v2, v5

    .line 1254
    .line 1255
    add-int/lit8 v1, v18, -0x7

    .line 1256
    .line 1257
    and-int/2addr v1, v4

    .line 1258
    add-int/lit8 v1, v1, 0x7

    .line 1259
    .line 1260
    shr-int/lit8 v1, v1, 0x3

    .line 1261
    .line 1262
    aput-wide v7, v2, v1

    .line 1263
    .line 1264
    iget v1, v0, Lbam;->g:I

    .line 1265
    .line 1266
    add-int/lit8 v1, v1, 0x1

    .line 1267
    .line 1268
    iput v1, v0, Lbam;->g:I

    .line 1269
    .line 1270
    iget v1, v0, Lbam;->h:I

    .line 1271
    .line 1272
    sub-int/2addr v1, v6

    .line 1273
    iput v1, v0, Lbam;->h:I

    .line 1274
    .line 1275
    goto :goto_1c

    .line 1276
    :cond_22
    add-int/lit8 v5, v5, 0x8

    .line 1277
    .line 1278
    add-int/2addr v3, v5

    .line 1279
    and-int/2addr v3, v4

    .line 1280
    goto :goto_19

    .line 1281
    :cond_23
    move/from16 v4, v23

    .line 1282
    .line 1283
    goto :goto_1b

    .line 1284
    :cond_24
    move v6, v1

    .line 1285
    :goto_1b
    move-wide/from16 v28, v9

    .line 1286
    .line 1287
    iget v1, v0, Lbam;->f:I

    .line 1288
    .line 1289
    const-wide/16 v9, 0x7f

    .line 1290
    .line 1291
    and-long/2addr v11, v9

    .line 1292
    ushr-int/lit8 v2, v7, 0x3

    .line 1293
    .line 1294
    aget-wide v9, v3, v2

    .line 1295
    .line 1296
    shl-long v13, v28, v8

    .line 1297
    .line 1298
    not-long v13, v13

    .line 1299
    and-long/2addr v9, v13

    .line 1300
    shl-long/2addr v11, v8

    .line 1301
    or-long/2addr v9, v11

    .line 1302
    aput-wide v9, v3, v2

    .line 1303
    .line 1304
    add-int/lit8 v2, v7, -0x7

    .line 1305
    .line 1306
    and-int/2addr v2, v1

    .line 1307
    add-int/lit8 v2, v2, 0x7

    .line 1308
    .line 1309
    shr-int/lit8 v2, v2, 0x3

    .line 1310
    .line 1311
    aput-wide v9, v3, v2

    .line 1312
    .line 1313
    iget v1, v0, Lbam;->g:I

    .line 1314
    .line 1315
    add-int/lit8 v1, v1, 0x1

    .line 1316
    .line 1317
    iput v1, v0, Lbam;->g:I

    .line 1318
    .line 1319
    xor-int/lit8 v4, v4, 0x1

    .line 1320
    .line 1321
    sub-int/2addr v6, v4

    .line 1322
    iput v6, v0, Lbam;->h:I

    .line 1323
    .line 1324
    move/from16 v18, v7

    .line 1325
    .line 1326
    :cond_25
    :goto_1c
    return v18

    .line 1327
    :cond_26
    move/from16 v24, v2

    .line 1328
    .line 1329
    move/from16 v40, v6

    .line 1330
    .line 1331
    add-int/lit8 v8, v8, 0x8

    .line 1332
    .line 1333
    add-int/2addr v3, v8

    .line 1334
    and-int/2addr v3, v4

    .line 1335
    move/from16 v2, v20

    .line 1336
    .line 1337
    move/from16 v6, v40

    .line 1338
    .line 1339
    goto/16 :goto_0
.end method

.method public final b(Ljava/lang/Object;)Z
    .locals 11

    .line 1
    iget v0, p0, Lbam;->g:I

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbam;->a(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget-object v2, p0, Lbam;->b:[Ljava/lang/Object;

    .line 8
    .line 9
    aput-object p1, v2, v1

    .line 10
    .line 11
    iget-object p1, p0, Lbam;->c:[J

    .line 12
    .line 13
    iget v2, p0, Lbam;->d:I

    .line 14
    .line 15
    int-to-long v3, v2

    .line 16
    const-wide/32 v5, 0x7fffffff

    .line 17
    .line 18
    .line 19
    and-long/2addr v3, v5

    .line 20
    const-wide v7, 0x3fffffff80000000L    # 1.9999995231628418

    .line 21
    .line 22
    .line 23
    .line 24
    .line 25
    or-long/2addr v3, v7

    .line 26
    aput-wide v3, p1, v1

    .line 27
    .line 28
    const v3, 0x7fffffff

    .line 29
    .line 30
    .line 31
    if-eq v2, v3, :cond_0

    .line 32
    .line 33
    aget-wide v7, p1, v2

    .line 34
    .line 35
    const-wide v9, -0x3fffffff80000001L    # -2.000000953674316

    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    and-long/2addr v7, v9

    .line 41
    int-to-long v9, v1

    .line 42
    and-long/2addr v9, v5

    .line 43
    const/16 v4, 0x1f

    .line 44
    .line 45
    shl-long/2addr v9, v4

    .line 46
    or-long/2addr v7, v9

    .line 47
    aput-wide v7, p1, v2

    .line 48
    .line 49
    :cond_0
    iput v1, p0, Lbam;->d:I

    .line 50
    .line 51
    iget p1, p0, Lbam;->e:I

    .line 52
    .line 53
    if-ne p1, v3, :cond_1

    .line 54
    .line 55
    iput v1, p0, Lbam;->e:I

    .line 56
    .line 57
    :cond_1
    iget p0, p0, Lbam;->g:I

    .line 58
    .line 59
    if-eq p0, v0, :cond_2

    .line 60
    .line 61
    const/4 p0, 0x1

    .line 62
    goto :goto_0

    .line 63
    :cond_2
    const/4 p0, 0x0

    .line 64
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-ne v1, v0, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    return v2

    .line 9
    :cond_0
    instance-of v3, v1, Lbam;

    .line 10
    .line 11
    if-eqz v3, :cond_4

    .line 12
    .line 13
    check-cast v1, Lbam;

    .line 14
    .line 15
    iget v3, v1, Lbam;->g:I

    .line 16
    .line 17
    iget v5, v0, Lbam;->g:I

    .line 18
    .line 19
    if-ne v3, v5, :cond_4

    .line 20
    .line 21
    iget-object v3, v0, Lbam;->b:[Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v0, v0, Lbam;->a:[J

    .line 24
    .line 25
    array-length v5, v0

    .line 26
    add-int/lit8 v5, v5, -0x2

    .line 27
    .line 28
    const/4 v6, 0x0

    .line 29
    :goto_0
    if-gt v6, v5, :cond_6

    .line 30
    .line 31
    aget-wide v7, v0, v6

    .line 32
    .line 33
    not-long v7, v7

    .line 34
    const-wide v9, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    and-long/2addr v7, v9

    .line 40
    :goto_1
    const-wide/16 v11, 0x0

    .line 41
    .line 42
    cmp-long v13, v7, v11

    .line 43
    .line 44
    if-eqz v13, :cond_5

    .line 45
    .line 46
    shl-int/lit8 v13, v6, 0x3

    .line 47
    .line 48
    invoke-static {v7, v8}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 49
    .line 50
    .line 51
    move-result v14

    .line 52
    ushr-int/lit8 v14, v14, 0x3

    .line 53
    .line 54
    add-int/2addr v13, v14

    .line 55
    aget-object v13, v3, v13

    .line 56
    .line 57
    if-eqz v13, :cond_1

    .line 58
    .line 59
    invoke-virtual {v13}, Ljava/lang/Object;->hashCode()I

    .line 60
    .line 61
    .line 62
    move-result v14

    .line 63
    goto :goto_2

    .line 64
    :cond_1
    const/4 v14, 0x0

    .line 65
    :goto_2
    iget v15, v1, Lbam;->f:I

    .line 66
    .line 67
    ushr-int/lit8 v16, v14, 0x10

    .line 68
    .line 69
    xor-int v14, v14, v16

    .line 70
    .line 71
    const v16, -0x3361d2af    # -8.293031E7f

    .line 72
    .line 73
    .line 74
    mul-int v14, v14, v16

    .line 75
    .line 76
    ushr-int/lit8 v16, v14, 0x10

    .line 77
    .line 78
    xor-int v14, v14, v16

    .line 79
    .line 80
    ushr-int/lit8 v16, v14, 0x7

    .line 81
    .line 82
    and-int v16, v16, v15

    .line 83
    .line 84
    const/16 v17, 0x0

    .line 85
    .line 86
    :goto_3
    const/16 v18, 0x1

    .line 87
    .line 88
    and-int/lit8 v2, v14, 0x7f

    .line 89
    .line 90
    iget-object v4, v1, Lbam;->a:[J

    .line 91
    .line 92
    ushr-int/lit8 v19, v16, 0x3

    .line 93
    .line 94
    and-int/lit8 v20, v16, 0x7

    .line 95
    .line 96
    move-wide/from16 p0, v9

    .line 97
    .line 98
    shl-int/lit8 v9, v20, 0x3

    .line 99
    .line 100
    aget-wide v20, v4, v19

    .line 101
    .line 102
    ushr-long v20, v20, v9

    .line 103
    .line 104
    add-int/lit8 v19, v19, 0x1

    .line 105
    .line 106
    aget-wide v22, v4, v19

    .line 107
    .line 108
    shl-long v22, v22, v18

    .line 109
    .line 110
    move-wide/from16 v24, v11

    .line 111
    .line 112
    int-to-long v11, v2

    .line 113
    not-int v2, v9

    .line 114
    shl-long v22, v22, v2

    .line 115
    .line 116
    or-long v9, v20, v22

    .line 117
    .line 118
    const-wide v19, 0x101010101010101L

    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    mul-long v11, v11, v19

    .line 124
    .line 125
    xor-long/2addr v11, v9

    .line 126
    const-wide v19, -0x101010101010101L

    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    add-long v19, v11, v19

    .line 132
    .line 133
    not-long v11, v11

    .line 134
    and-long v19, v19, v11

    .line 135
    .line 136
    and-long v19, v19, p0

    .line 137
    .line 138
    :goto_4
    cmp-long v2, v19, v24

    .line 139
    .line 140
    if-eqz v2, :cond_3

    .line 141
    .line 142
    invoke-static/range {v19 .. v20}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 143
    .line 144
    .line 145
    move-result v2

    .line 146
    ushr-int/lit8 v2, v2, 0x3

    .line 147
    .line 148
    add-int v2, v16, v2

    .line 149
    .line 150
    and-int/2addr v2, v15

    .line 151
    iget-object v4, v1, Lbam;->b:[Ljava/lang/Object;

    .line 152
    .line 153
    aget-object v4, v4, v2

    .line 154
    .line 155
    invoke-static {v4, v13}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result v4

    .line 159
    const-wide/16 v11, -0x1

    .line 160
    .line 161
    if-eqz v4, :cond_2

    .line 162
    .line 163
    if-ltz v2, :cond_4

    .line 164
    .line 165
    add-long/2addr v11, v7

    .line 166
    and-long/2addr v7, v11

    .line 167
    move-wide/from16 v9, p0

    .line 168
    .line 169
    goto/16 :goto_1

    .line 170
    .line 171
    :cond_2
    add-long v11, v19, v11

    .line 172
    .line 173
    and-long v19, v19, v11

    .line 174
    .line 175
    goto :goto_4

    .line 176
    :cond_3
    not-long v11, v9

    .line 177
    const/4 v2, 0x6

    .line 178
    shl-long/2addr v11, v2

    .line 179
    and-long/2addr v9, v11

    .line 180
    and-long v9, v9, p0

    .line 181
    .line 182
    cmp-long v2, v9, v24

    .line 183
    .line 184
    if-nez v2, :cond_4

    .line 185
    .line 186
    add-int/lit8 v17, v17, 0x8

    .line 187
    .line 188
    add-int v16, v16, v17

    .line 189
    .line 190
    and-int v16, v16, v15

    .line 191
    .line 192
    move-wide/from16 v9, p0

    .line 193
    .line 194
    move-wide/from16 v11, v24

    .line 195
    .line 196
    goto :goto_3

    .line 197
    :cond_4
    const/4 v2, 0x0

    .line 198
    goto :goto_5

    .line 199
    :cond_5
    add-int/lit8 v6, v6, 0x1

    .line 200
    .line 201
    goto/16 :goto_0

    .line 202
    .line 203
    :cond_6
    const/16 v18, 0x1

    .line 204
    .line 205
    move/from16 v2, v18

    .line 206
    .line 207
    :goto_5
    return v2
.end method

.method public final hashCode()I
    .locals 10

    .line 1
    iget v0, p0, Lbam;->f:I

    .line 2
    .line 3
    mul-int/lit8 v0, v0, 0x1f

    .line 4
    .line 5
    iget v1, p0, Lbam;->g:I

    .line 6
    .line 7
    add-int/2addr v0, v1

    .line 8
    iget-object v1, p0, Lbam;->b:[Ljava/lang/Object;

    .line 9
    .line 10
    iget-object v2, p0, Lbam;->a:[J

    .line 11
    .line 12
    array-length v3, v2

    .line 13
    add-int/lit8 v3, v3, -0x2

    .line 14
    .line 15
    const/4 v4, 0x0

    .line 16
    move v5, v4

    .line 17
    :goto_0
    if-gt v5, v3, :cond_3

    .line 18
    .line 19
    aget-wide v6, v2, v5

    .line 20
    .line 21
    not-long v6, v6

    .line 22
    const-wide v8, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    and-long/2addr v6, v8

    .line 28
    :goto_1
    const-wide/16 v8, 0x0

    .line 29
    .line 30
    cmp-long v8, v6, v8

    .line 31
    .line 32
    if-eqz v8, :cond_2

    .line 33
    .line 34
    shl-int/lit8 v8, v5, 0x3

    .line 35
    .line 36
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 37
    .line 38
    .line 39
    move-result v9

    .line 40
    ushr-int/lit8 v9, v9, 0x3

    .line 41
    .line 42
    add-int/2addr v8, v9

    .line 43
    aget-object v8, v1, v8

    .line 44
    .line 45
    invoke-static {v8, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v9

    .line 49
    if-nez v9, :cond_1

    .line 50
    .line 51
    if-eqz v8, :cond_0

    .line 52
    .line 53
    invoke-virtual {v8}, Ljava/lang/Object;->hashCode()I

    .line 54
    .line 55
    .line 56
    move-result v8

    .line 57
    goto :goto_2

    .line 58
    :cond_0
    move v8, v4

    .line 59
    :goto_2
    add-int/2addr v0, v8

    .line 60
    :cond_1
    const-wide/16 v8, -0x1

    .line 61
    .line 62
    add-long/2addr v8, v6

    .line 63
    and-long/2addr v6, v8

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    add-int/lit8 v5, v5, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_3
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 9

    .line 1
    new-instance v0, Ladp;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Ljava/lang/StringBuilder;

    .line 9
    .line 10
    const-string v2, "["

    .line 11
    .line 12
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iget-object v2, p0, Lbam;->b:[Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v3, p0, Lbam;->c:[J

    .line 18
    .line 19
    iget p0, p0, Lbam;->e:I

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    :goto_0
    const v5, 0x7fffffff

    .line 23
    .line 24
    .line 25
    if-eq p0, v5, :cond_2

    .line 26
    .line 27
    aget-wide v5, v3, p0

    .line 28
    .line 29
    const/16 v7, 0x1f

    .line 30
    .line 31
    shr-long/2addr v5, v7

    .line 32
    aget-object p0, v2, p0

    .line 33
    .line 34
    if-eqz v4, :cond_0

    .line 35
    .line 36
    const-string v7, ", "

    .line 37
    .line 38
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    :cond_0
    const/4 v7, -0x1

    .line 42
    if-ne v4, v7, :cond_1

    .line 43
    .line 44
    const-string p0, "..."

    .line 45
    .line 46
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_1
    const-wide/32 v7, 0x7fffffff

    .line 51
    .line 52
    .line 53
    and-long/2addr v5, v7

    .line 54
    invoke-interface {v0, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    add-int/lit8 v4, v4, 0x1

    .line 62
    .line 63
    long-to-int p0, v5

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    :goto_1
    const-string p0, "]"

    .line 66
    .line 67
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    return-object p0
.end method
